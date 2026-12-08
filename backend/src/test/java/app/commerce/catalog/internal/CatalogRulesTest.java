package app.commerce.catalog.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import app.commerce.shared.ProblemException;

import org.junit.jupiter.api.Test;

/** Approved catalog rules: UBD-06 (SKU format), UBD-41 (publication conditions), slugs and labels. */
class CatalogRulesTest {

    @Test
    void skuCodesFollowTheApprovedFormat() {
        assertThat(SkuCodes.normalize("skuCode", " tsh-blu-m ")).isEqualTo("TSH-BLU-M");
        assertThat(SkuCodes.valid("A1")).isTrue();
        for (String bad : new String[] {"A--B", "-AB", "AB-", "A B", "A_B", "ÄB", "A.B"}) {
            assertThatThrownBy(() -> SkuCodes.normalize("skuCode", bad)).as(bad).isInstanceOf(ProblemException.class);
        }
        assertThatThrownBy(() -> SkuCodes.normalize("skuCode", "A".repeat(65))).isInstanceOf(ProblemException.class);
        assertThatThrownBy(() -> SkuCodes.normalize("skuCode", null)).isInstanceOf(ProblemException.class);
    }

    @Test
    void generatedCodesAreValidAndVaried() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 200; i++) {
            String code = SkuCodes.generate();
            assertThat(code).matches("[0-9A-HJKMNP-TV-Z]{5}-[0-9A-HJKMNP-TV-Z]{5}");
            assertThat(SkuCodes.valid(code)).isTrue();
            codes.add(code);
        }
        assertThat(codes).hasSize(200);
    }

    @Test
    void publicationNeedsContentInBothLanguagesAndASellableSku() {
        var complete = new PublicationRules.Facts(true, true, true, true, 1, 1, 1, 0);
        assertThat(PublicationRules.missing(complete)).isEmpty();
        var empty = new PublicationRules.Facts(false, false, false, false, 0, 0, 0, 0);
        assertThat(PublicationRules.missing(empty)).containsExactly("NAME_KM", "NAME_EN", "DESCRIPTION_KM",
                "DESCRIPTION_EN", "CATEGORY", "IMAGE", "ACTIVE_SKU");
        var unpriced = new PublicationRules.Facts(true, true, true, true, 1, 1, 2, 1);
        assertThat(PublicationRules.missing(unpriced)).containsExactly("SKU_PRICE");
        assertThat(PublicationRules.missingContent(new PublicationRules.Facts(true, false, true, false, 0, 0, 0, 0)))
            .containsExactly("NAME_EN", "DESCRIPTION_EN");
    }

    @Test
    void slugsAreLowerCaseLatinWithSingleHyphens() {
        assertThat(CatalogText.slug("slug", "Cotton-Shirt", 120)).isEqualTo("cotton-shirt");
        for (String bad : new String[] {"a--b", "-a", "a b", "a/b", "../x", "ខ្មែរ"}) {
            assertThatThrownBy(() -> CatalogText.slug("slug", bad, 120)).as(bad).isInstanceOf(ProblemException.class);
        }
        assertThat(CatalogText.deriveSlug("Café Crème, 250 g!", 120)).isEqualTo("cafe-creme-250-g");
        assertThat(CatalogText.deriveSlug("អាវយឺត", 120)).isEmpty();
    }

    @Test
    void labelsNeedBothLanguages() {
        assertThat(CatalogText.label("name", Map.of("km", "ពណ៌", "en", "Colour"))).containsEntry("en", "Colour");
        assertThatThrownBy(() -> CatalogText.label("name", Map.of("en", "Colour")))
            .isInstanceOf(ProblemException.class);
        assertThatThrownBy(() -> CatalogText.label("name", Map.of("km", "x", "en", "y", "fr", "z")))
            .isInstanceOf(ProblemException.class);
    }
}
