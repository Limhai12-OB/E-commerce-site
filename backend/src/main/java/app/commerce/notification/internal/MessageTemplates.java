package app.commerce.notification.internal;

import java.util.Map;

/**
 * Plain-text message templates in Khmer and English. The Khmer text is a draft that needs review by a fluent speaker
 * before release (F-07); it is marked as such in docs/08-development/LOCALIZATION.md. The business name is not decided,
 * so messages do not name the shop.
 */
final class MessageTemplates {

    record Rendered(String subject, String body) {
    }

    private MessageTemplates() {
    }

    static Rendered render(String eventType, String locale, Map<String, Object> payload, String secret) {
        boolean km = "km".equals(locale);
        return switch (eventType) {
            case "CUSTOMER_RECOVERY" -> {
                String link = payload.get("linkBase") + secret;
                yield km
                        ? new Rendered("ការកំណត់ពាក្យសម្ងាត់ឡើងវិញ",
                                "មានការស្នើសុំកំណត់ពាក្យសម្ងាត់គណនីរបស់អ្នកឡើងវិញ។\n\n"
                                        + "បើកតំណនេះក្នុងរយៈពេល " + payload.get("validMinutes") + " នាទី៖\n" + link
                                        + "\n\nបើអ្នកមិនបានស្នើសុំទេ សូមកុំអើពើនឹងសារនេះ។ ពាក្យសម្ងាត់របស់អ្នកមិនបានផ្លាស់ប្តូរទេ។\n")
                        : new Rendered("Reset your password",
                                "Someone asked to reset the password of your account.\n\n"
                                        + "Open this link within " + payload.get("validMinutes") + " minutes:\n" + link
                                        + "\n\nIf you did not ask, ignore this message. Your password has not changed.\n");
            }
            case "CUSTOMER_PASSWORD_CHANGED" -> km
                    ? new Rendered("ពាក្យសម្ងាត់របស់អ្នកត្រូវបានផ្លាស់ប្តូរ",
                            "ពាក្យសម្ងាត់គណនីរបស់អ្នកទើបតែត្រូវបានផ្លាស់ប្តូរ ហើយការចូលផ្សេងទៀតត្រូវបានបញ្ចប់។\n"
                                    + "បើមិនមែនជាអ្នក សូមកំណត់ពាក្យសម្ងាត់ឡើងវិញភ្លាមៗ។\n")
                    : new Rendered("Your password was changed",
                            "The password of your account was just changed and other sign-ins were ended.\n"
                                    + "If this was not you, reset your password now.\n");
            case "CUSTOMER_REGISTRATION_ATTEMPT" -> km
                    ? new Rendered("មានការព្យាយាមចុះឈ្មោះដោយប្រើអាសយដ្ឋានអ៊ីមែលរបស់អ្នក",
                            "មាននរណាម្នាក់ព្យាយាមបង្កើតគណនីថ្មីដោយប្រើអាសយដ្ឋានអ៊ីមែលនេះ ដែលមានគណនីរួចហើយ។\n"
                                    + "បើជាអ្នក សូមចូលនៅទីនេះ៖ " + payload.get("signInUrl") + "\n"
                                    + "បើអ្នកភ្លេចពាក្យសម្ងាត់ សូមប្រើការកំណត់ពាក្យសម្ងាត់ឡើងវិញ។ បើមិនមែនជាអ្នកទេ មិនចាំបាច់ធ្វើអ្វីទេ។\n")
                    : new Rendered("Someone tried to register with your email address",
                            "Someone tried to create a new account with this email address, which already has an"
                                    + " account.\nIf this was you, sign in here: " + payload.get("signInUrl") + "\n"
                                    + "If you forgot your password, use password reset. If it was not you, you need"
                                    + " not do anything.\n");
            default -> throw new IllegalArgumentException("No template for " + eventType);
        };
    }
}
