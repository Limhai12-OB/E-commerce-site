'use client';

import { isApiError, type SettingView } from '@commerce/api-client';
import { Alert, Button, ConfirmDialog, Select, TextInput } from '@commerce/ui';
import { useRouter } from 'next/navigation';
import { useTranslations } from 'next-intl';
import { useState, type FormEvent } from 'react';

import { ProblemAlert } from '@/components/ProblemAlert';
import { admin } from '@/lib/api';
import { useProblemText, type ProblemText } from '@/lib/problems';
import {
  checkChannels,
  checkHours,
  checkLocalized,
  checkPolicyLinks,
  POLICY_KEYS,
  policyLinksValue,
  type Channel,
  type FieldErrors,
  type Localized,
  type PolicyLinks,
} from '@/lib/settings';

const EMPTY: Localized = { km: '', en: '' };

function asLocalized(value: unknown): Localized {
  const v = (value ?? {}) as Partial<Localized>;
  return { km: typeof v.km === 'string' ? v.km : '', en: typeof v.en === 'string' ? v.en : '' };
}

/** The form for one setting, chosen by its value format. The value is replaced as a whole; clearing asks first. */
export function SettingEditor({ setting }: { setting: SettingView }) {
  const t = useTranslations('Settings');
  const fieldText = useTranslations('Fields');
  const router = useRouter();
  const describe = useProblemText();
  const [text, setText] = useState<Localized>(() => asLocalized(setting.value));
  const [channels, setChannels] = useState<Channel[]>(() =>
    Array.isArray(setting.value)
      ? (setting.value as Channel[]).map((c) => ({
          type: c.type,
          value: c.value,
          label: asLocalized(c.label),
        }))
      : [{ type: 'PHONE', value: '', label: { ...EMPTY } }],
  );
  const [links, setLinks] = useState<PolicyLinks>(() => {
    const v = (setting.value ?? {}) as Record<string, unknown>;
    return Object.fromEntries(POLICY_KEYS.map((k) => [k, asLocalized(v[k])])) as PolicyLinks;
  });
  const [hours, setHours] = useState(
    typeof setting.value === 'number' ? String(setting.value) : '',
  );
  const [errors, setErrors] = useState<FieldErrors>({});
  const [problem, setProblem] = useState<ProblemText | null>(null);
  const [busy, setBusy] = useState(false);
  const [saved, setSaved] = useState(false);
  const [clearing, setClearing] = useState(false);

  const message = (field: string) => {
    const code = errors[field];
    if (!code) return undefined;
    return fieldText.has(code as 'INVALID') ? fieldText(code as 'INVALID') : fieldText('INVALID');
  };

  function build(): { value: unknown; errors: FieldErrors } {
    switch (setting.schema) {
      case 'localized-text-v1': {
        const e: FieldErrors = {};
        checkLocalized('value', text, 100, e);
        return { value: { km: text.km.trim(), en: text.en.trim() }, errors: e };
      }
      case 'contact-channels-v1':
        return {
          value: channels.map((c) => ({
            type: c.type,
            value: c.value.trim(),
            label: { km: c.label.km.trim(), en: c.label.en.trim() },
          })),
          errors: checkChannels(channels),
        };
      case 'policy-links-v1':
        return { value: policyLinksValue(links), errors: checkPolicyLinks(links) };
      case 'positive-hours-v1':
        return { value: Number(hours), errors: checkHours(hours) };
      default:
        return { value: null, errors: { value: 'NOT_EDITABLE' } };
    }
  }

  async function send(value: unknown) {
    setBusy(true);
    setProblem(null);
    setSaved(false);
    try {
      await admin.updateSetting(setting.key, setting.version, value);
      setSaved(true);
      setErrors({});
      setClearing(false);
      router.refresh();
    } catch (error) {
      const described = describe(error);
      if (isApiError(error) && error.status === 412) {
        setProblem({ ...described, message: t('changedMeanwhile') });
        router.refresh();
      } else {
        const fromServer: FieldErrors = {};
        if (isApiError(error)) {
          for (const fe of error.fieldErrors) fromServer[fe.field] = fe.code;
        }
        setErrors(fromServer);
        setProblem(described);
      }
    } finally {
      setBusy(false);
    }
  }

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const built = build();
    setErrors(built.errors);
    setSaved(false);
    if (Object.keys(built.errors).length > 0) {
      setProblem({
        message: t('fixErrors'),
        reference: undefined,
        fields: {},
        code: 'VALIDATION_FAILED',
        status: undefined,
      });
      return;
    }
    void send(built.value);
  }

  const localizedPair = (
    prefix: string,
    value: Localized,
    onChange: (v: Localized) => void,
    max: number,
    kind: 'text' | 'url' = 'text',
  ) => (
    <div className="grid gap-3 sm:grid-cols-2">
      <TextInput
        label={t('khmer')}
        lang="km"
        value={value.km}
        onChange={(e) => onChange({ ...value, km: e.target.value })}
        maxLength={kind === 'url' ? 2000 : max}
        type={kind}
        size="sm"
        error={message(`${prefix}.km`)}
      />
      <TextInput
        label={t('english')}
        lang="en"
        value={value.en}
        onChange={(e) => onChange({ ...value, en: e.target.value })}
        maxLength={kind === 'url' ? 2000 : max}
        type={kind}
        size="sm"
        error={message(`${prefix}.en`)}
      />
    </div>
  );

  return (
    <div className="flex flex-col gap-4">
      {saved ? <Alert tone="success">{t('saved')}</Alert> : null}
      <ProblemAlert problem={problem} />
      {setting.approvalRequired ? (
        <Alert tone="info" live="none">
          {t('approvalNote')}
        </Alert>
      ) : null}
      <form onSubmit={submit} noValidate className="flex flex-col gap-4">
        {setting.schema === 'localized-text-v1' ? localizedPair('value', text, setText, 100) : null}

        {setting.schema === 'positive-hours-v1' ? (
          <TextInput
            label={t('hours')}
            inputMode="numeric"
            value={hours}
            onChange={(e) => setHours(e.target.value)}
            hint={t('hoursHint')}
            size="sm"
            error={message('value')}
          />
        ) : null}

        {setting.schema === 'policy-links-v1'
          ? POLICY_KEYS.map((key) => (
              <fieldset
                key={key}
                className="flex flex-col gap-2 rounded-lg border border-border-default p-4"
              >
                <legend className="px-1 text-label">{t(`policies.${key}`)}</legend>
                {localizedPair(
                  `value.${key}`,
                  links[key] ?? { ...EMPTY },
                  (v) => setLinks((l) => ({ ...l, [key]: v })),
                  2000,
                  'url',
                )}
              </fieldset>
            ))
          : null}
        {setting.schema === 'policy-links-v1' && errors['value'] ? (
          <p className="text-small text-feedback-error-text">{message('value')}</p>
        ) : null}

        {setting.schema === 'contact-channels-v1' ? (
          <>
            {channels.map((channel, i) => (
              <fieldset
                key={i}
                className="flex flex-col gap-2 rounded-lg border border-border-default p-4"
              >
                <legend className="px-1 text-label">{t('channel', { n: i + 1 })}</legend>
                <div className="grid gap-3 sm:grid-cols-[10rem_1fr]">
                  <Select
                    label={t('channelType')}
                    value={channel.type}
                    size="sm"
                    onChange={(e) =>
                      setChannels((list) =>
                        list.map((c, j) =>
                          j === i ? { ...c, type: e.target.value as Channel['type'] } : c,
                        ),
                      )
                    }
                  >
                    <option value="PHONE">{t('channelTypes.PHONE')}</option>
                    <option value="EMAIL">{t('channelTypes.EMAIL')}</option>
                    <option value="URL">{t('channelTypes.URL')}</option>
                  </Select>
                  <TextInput
                    label={t('channelValue')}
                    value={channel.value}
                    size="sm"
                    type={
                      channel.type === 'EMAIL' ? 'email' : channel.type === 'URL' ? 'url' : 'tel'
                    }
                    onChange={(e) =>
                      setChannels((list) =>
                        list.map((c, j) => (j === i ? { ...c, value: e.target.value } : c)),
                      )
                    }
                    error={message(`value[${i}].value`)}
                  />
                </div>
                <p className="text-label">{t('channelLabel')}</p>
                {localizedPair(
                  `value[${i}].label`,
                  channel.label,
                  (v) =>
                    setChannels((list) => list.map((c, j) => (j === i ? { ...c, label: v } : c))),
                  60,
                )}
                {channels.length > 1 ? (
                  <Button
                    variant="tertiary"
                    size="sm"
                    className="self-start"
                    onClick={() => setChannels((list) => list.filter((_, j) => j !== i))}
                  >
                    {t('removeChannel')}
                  </Button>
                ) : null}
              </fieldset>
            ))}
            {errors['value'] ? (
              <p className="text-small text-feedback-error-text">{message('value')}</p>
            ) : null}
            {channels.length < 10 ? (
              <Button
                variant="secondary"
                size="sm"
                className="self-start"
                onClick={() =>
                  setChannels((list) => [
                    ...list,
                    { type: 'PHONE', value: '', label: { ...EMPTY } },
                  ])
                }
              >
                {t('addChannel')}
              </Button>
            ) : null}
          </>
        ) : null}

        <div className="flex flex-wrap gap-2">
          <Button type="submit" loading={busy && !clearing} loadingLabel={t('saving')}>
            {t('save')}
          </Button>
          {setting.status === 'SET' ? (
            <Button variant="secondary" onClick={() => setClearing(true)}>
              {t('clear')}
            </Button>
          ) : null}
        </div>
      </form>
      <ConfirmDialog
        open={clearing}
        title={t('clearTitle')}
        description={t('clearBody')}
        confirmLabel={t('clear')}
        cancelLabel={t('cancel')}
        tone="destructive"
        loading={busy}
        loadingLabel={t('saving')}
        error={clearing ? problem?.message : undefined}
        onConfirm={() => send(null)}
        onCancel={() => setClearing(false)}
      />
    </div>
  );
}
