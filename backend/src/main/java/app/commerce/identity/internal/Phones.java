package app.commerce.identity.internal;

/**
 * Cambodian mobile and landline numbers (FR-LOC-008): accepted as typed with spaces, hyphens, or dots, in national
 * form ({@code 012 345 678}) or international form ({@code +855 12 345 678}); stored as E.164 ({@code +85512345678}).
 */
final class Phones {

    private Phones() {
    }

    static String normalize(String field, String input) {
        return app.commerce.shared.text.CambodianPhones.normalize(field, input);
    }
}
