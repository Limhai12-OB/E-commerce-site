package app.commerce.configuration.internal;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

/** Value formats of business settings (SCR-A-028): only well-formed values in both languages are accepted. */
class SettingValidatorTest {

    static final JsonMapper JSON = JsonMapper.builder().build();

    static SettingValidator.Result check(SettingDefinition definition, String value) {
        return SettingValidator.validate(JSON, definition, JSON.readTree(value));
    }

    static SettingDefinition byKey(String key) {
        for (SettingDefinition d : SettingDefinition.values()) {
            if (d.key().equals(key)) {
                return d;
            }
        }
        throw new IllegalArgumentException(key);
    }

    @Test
    void localizedTextNeedsBothLanguagesAndIsTrimmed() {
        SettingDefinition name = byKey("business.display_name");
        SettingValidator.Result ok = check(name, "{\"km\":\"  ហាង  \",\"en\":\" Shop \"}");
        assertThat(ok.valid()).isTrue();
        assertThat(ok.value().get("en").asString()).isEqualTo("Shop");
        assertThat(check(name, "{\"km\":\"\",\"en\":\"Shop\"}").valid()).isFalse();
        assertThat(check(name, "{\"en\":\"Shop\"}").valid()).isFalse();
        assertThat(check(name, "\"Shop\"").valid()).isFalse();
        assertThat(check(name, "{\"km\":\"ក\",\"en\":\"" + "x".repeat(500) + "\"}").valid()).isFalse();
    }

    @Test
    void contactChannelsAreTypedAndLimited() {
        SettingDefinition contacts = byKey("business.contact_channels");
        assertThat(check(contacts, "[{\"type\":\"PHONE\",\"value\":\"012 345 678\",\"label\":{\"km\":\"ទូរស័ព្ទ\",\"en\":\"Phone\"}}]")
            .valid()).isTrue();
        assertThat(check(contacts, "[{\"type\":\"EMAIL\",\"value\":\"not-an-email\",\"label\":{\"km\":\"ក\",\"en\":\"E\"}}]")
            .valid()).isFalse();
        assertThat(check(contacts, "[{\"type\":\"URL\",\"value\":\"http://insecure.example\",\"label\":{\"km\":\"ក\",\"en\":\"W\"}}]")
            .valid()).isFalse();
        String one = "{\"type\":\"PHONE\",\"value\":\"012 345 678\",\"label\":{\"km\":\"ក\",\"en\":\"P\"}}";
        assertThat(check(contacts, "[" + String.join(",", java.util.Collections.nCopies(11, one)) + "]").valid()).isFalse();
    }

    @Test
    void policyLinksMustBeHttpsAndUseKnownKeys() {
        SettingDefinition links = byKey("customer.policy_links");
        assertThat(check(links, "{\"terms\":{\"km\":\"https://shop.example/km/terms\",\"en\":\"https://shop.example/en/terms\"}}")
            .valid()).isTrue();
        assertThat(check(links, "{\"terms\":{\"km\":\"javascript:alert(1)\",\"en\":\"https://x.example\"}}").valid())
            .isFalse();
        assertThat(check(links, "{\"other\":{\"km\":\"https://x.example\",\"en\":\"https://x.example\"}}").valid())
            .isFalse();
    }
}
