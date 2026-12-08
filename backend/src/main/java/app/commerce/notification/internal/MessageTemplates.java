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
            case "ORDER_PLACED" -> {
                String method = "PICKUP".equals(payload.get("fulfillmentMethod"))
                        ? (km ? "បង់ប្រាក់ពេលមកយកទំនិញ" : "pay when you collect it")
                        : (km ? "បង់ប្រាក់ពេលទទួលទំនិញ" : "pay on delivery");
                yield km
                        ? new Rendered("យើងបានទទួលការបញ្ជាទិញ " + payload.get("reference"),
                                "សូមអរគុណ។ យើងបានទទួលការបញ្ជាទិញរបស់អ្នក " + payload.get("reference") + "។\n"
                                        + "សរុប៖ " + payload.get("total") + " " + payload.get("currency") + " (" + method
                                        + ")។\nបុគ្គលិករបស់យើងនឹងបញ្ជាក់ការបញ្ជាទិញនេះ។\n")
                        : new Rendered("We received order " + payload.get("reference"),
                                "Thank you. We received your order " + payload.get("reference") + ".\n"
                                        + "Total: " + payload.get("total") + " " + payload.get("currency") + " (" + method
                                        + ").\nOur staff will confirm the order.\n");
            }
            case "ORDER_CONFIRMED" -> km
                    ? new Rendered("ការបញ្ជាទិញ " + payload.get("reference") + " ត្រូវបានបញ្ជាក់",
                            "ការបញ្ជាទិញរបស់អ្នក " + payload.get("reference") + " ត្រូវបានបញ្ជាក់ ហើយកំពុងរៀបចំ។\n")
                    : new Rendered("Order " + payload.get("reference") + " is confirmed",
                            "Your order " + payload.get("reference") + " is confirmed and being prepared.\n");
            // Task 17A. The Khmer texts need review by a native speaker before launch.
            case "PAYMENT_RECORDED" -> km
                    ? new Rendered("យើងបានទទួលការបង់ប្រាក់សម្រាប់ " + payload.get("reference"),
                            "យើងបានកត់ត្រាការបង់ប្រាក់ " + payload.get("amount") + " " + payload.get("currency")
                                    + " សម្រាប់ការបញ្ជាទិញ " + payload.get("reference") + "។ សូមអរគុណ។\n")
                    : new Rendered("Payment received for order " + payload.get("reference"),
                            "We recorded your payment of " + payload.get("amount") + " " + payload.get("currency")
                                    + " for order " + payload.get("reference") + ". Thank you.\n");
            case "ORDER_DISPATCHED" -> km
                    ? new Rendered("ការបញ្ជាទិញ " + payload.get("reference") + " កំពុងដឹកជញ្ជូន",
                            "ការបញ្ជាទិញរបស់អ្នក " + payload.get("reference")
                                    + " កំពុងដឹកជញ្ជូនមកកាន់អ្នក។ សូមរៀបចំប្រាក់សម្រាប់បង់ពេលទទួលទំនិញ។\n")
                    : new Rendered("Order " + payload.get("reference") + " is out for delivery",
                            "Your order " + payload.get("reference") + " is on its way to you. Please have the"
                                    + " payment ready when it arrives.\n");
            case "ORDER_DELIVERED" -> km
                    ? new Rendered("ការបញ្ជាទិញ " + payload.get("reference") + " បានដឹកជញ្ជូនរួច",
                            "ការបញ្ជាទិញរបស់អ្នក " + payload.get("reference") + " បានដឹកជញ្ជូនដល់អ្នករួចហើយ។ សូមអរគុណ។\n")
                    : new Rendered("Order " + payload.get("reference") + " was delivered",
                            "Your order " + payload.get("reference") + " was delivered. Thank you.\n");
            case "ORDER_READY_FOR_PICKUP", "PICKUP_REMINDER" -> {
                boolean reminder = "PICKUP_REMINDER".equals(eventType);
                String where = payload.getOrDefault("location", "") + ", " + payload.getOrDefault("address", "");
                Object hours = payload.get("hours");
                yield km
                        ? new Rendered((reminder ? "រំលឹក៖ " : "") + "ការបញ្ជាទិញ " + payload.get("reference")
                                + " រួចរាល់សម្រាប់មកយក",
                                (reminder ? "នេះជាការរំលឹក។ " : "") + "ការបញ្ជាទិញរបស់អ្នក " + payload.get("reference")
                                        + " រួចរាល់សម្រាប់មកយកនៅ " + where
                                        + "។\n" + (hours == null ? "" : "ម៉ោងមកយក៖ " + hours + "\n")
                                        + "សូមចូលគណនីរបស់អ្នក បើកការបញ្ជាទិញ ហើយបង្ហាញលេខកូដមកយកទំនិញដល់បុគ្គលិក។"
                                        + " ការបង់ប្រាក់ធ្វើឡើងពេលមកយក។\n")
                        : new Rendered((reminder ? "Reminder: " : "") + "Order " + payload.get("reference")
                                + " is ready for pickup",
                                (reminder ? "This is a reminder. " : "") + "Your order " + payload.get("reference")
                                        + " is ready for pickup at " + where + ".\n"
                                        + (hours == null ? "" : "Collection hours: " + hours + "\n")
                                        + "Sign in, open the order, and show the pickup code to our staff."
                                        + " You pay when you collect.\n");
            }
            // Task 18A (FR-NOT-003): cancellation with the reason staff gave. Khmer needs native review before launch.
            case "ORDER_CANCELLED" -> km
                    ? new Rendered("ការបញ្ជាទិញ " + payload.get("reference") + " ត្រូវបានលុបចោល",
                            "ការបញ្ជាទិញរបស់អ្នក " + payload.get("reference") + " ត្រូវបានលុបចោល។\nមូលហេតុ៖ "
                                    + payload.get("reason") + "\nប្រសិនបើអ្នកមានសំណួរ សូមទាក់ទងមកយើង។\n")
                    : new Rendered("Order " + payload.get("reference") + " was cancelled",
                            "Your order " + payload.get("reference") + " was cancelled.\nReason: "
                                    + payload.get("reason") + "\nIf you have any questions, please contact us.\n");
            default -> throw new IllegalArgumentException("No template for " + eventType);
        };
    }
}
