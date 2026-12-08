package app.commerce.shared.text;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import app.commerce.shared.ProblemException;

import org.junit.jupiter.api.Test;

/** Unit tests of the Cambodian address rules shared by saved addresses and order snapshots (Task 16A). */
class CambodianAddressTest {

    @Test
    void aValidAddressIsCleanedAndThePhoneNormalized() {
        CambodianAddress a = CambodianAddress.validated("address", new CambodianAddress(" Sok Dara ", "097 123 4567",
                "House 12, Street 271", "Tuek L'ak I", "Tuol Kouk", "Phnom Penh", null));
        assertThat(a.recipientName()).isEqualTo("Sok Dara");
        assertThat(a.recipientPhone()).isEqualTo("+855971234567");
        assertThat(a.landmark()).isNull();
    }

    @Test
    void requiredFieldsAndLimitsAreEnforced() {
        assertThatThrownBy(() -> CambodianAddress.validated("address", null)).isInstanceOf(ProblemException.class);
        assertThatThrownBy(() -> CambodianAddress.validated("address", new CambodianAddress("Dara", "012345678",
                "Street", null, null, " ", null))).isInstanceOf(ProblemException.class);
        assertThatThrownBy(() -> CambodianAddress.validated("address", new CambodianAddress("Dara", "012345678",
                "x".repeat(301), null, null, "Phnom Penh", null))).isInstanceOf(ProblemException.class);
        assertThatThrownBy(() -> CambodianAddress.validated("address", new CambodianAddress("Dara", "12",
                "Street", null, null, "Phnom Penh", null))).isInstanceOf(ProblemException.class);
    }
}
