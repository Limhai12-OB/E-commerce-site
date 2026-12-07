import type { ApprovalState } from '@commerce/api-client';
import { Badge, type Tone } from '@commerce/ui';
import { useTranslations } from 'next-intl';

const TONES: Record<ApprovalState, Tone> = {
  PENDING: 'warning',
  APPROVED: 'info',
  EXECUTED: 'success',
  REJECTED: 'error',
  WITHDRAWN: 'neutral',
  EXPIRED: 'neutral',
};

export function ApprovalStateBadge({ state }: { state: ApprovalState }) {
  const t = useTranslations('Approvals');
  return <Badge tone={TONES[state]}>{t(`state.${state}`)}</Badge>;
}
