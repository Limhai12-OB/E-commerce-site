package app.commerce.catalog.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Locale;

import app.commerce.Browser;
import app.commerce.CatalogFixture;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

/** The storefront's catalog: only published data, no staff-only fields, honest translations (FR-STO, FR-LOC-004). */
class PublicCatalogIT extends PostgresIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    TestAccounts accounts;

    Browser admin;
    Browser visitor;
    CatalogFixture catalog;

    @BeforeEach
    void setUp() throws Exception {
        admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR").browser();
        catalog = new CatalogFixture(admin);
        visitor = Browser.storefront(mvc);
    }

    static String token(String slug) {
        return slug.substring(slug.lastIndexOf('-') + 1);
    }

    @Test
    void onlyPublishedProductsAreVisible() throws Exception {
        CatalogFixture.Published p = catalog.published();
        String draftSlug = CatalogFixture.unique("draft");
        catalog.product(draftSlug, p.categoryId());

        visitor.get("/api/v1/public/products?q=" + token(p.slug())).andExpect(status().isOk())
            .andExpect(jsonPath("$.items.length()").value(1)).andExpect(jsonPath("$.items[0].slug").value(p.slug()))
            .andExpect(jsonPath("$.items[0].priceFrom.amount").value("12.50"))
            .andExpect(jsonPath("$.items[0].image.id").value(p.mediaId()));
        visitor.get("/api/v1/public/products?q=" + token(draftSlug)).andExpect(jsonPath("$.items.length()").value(0));
        visitor.get("/api/v1/public/products/" + draftSlug).andExpect(status().isNotFound());

        admin.postWithIfMatch("/api/v1/admin/products/" + p.productId() + "/withdrawal", catalog.etag(p.productId()),
            null).andExpect(status().isOk());
        visitor.get("/api/v1/public/products/" + p.slug()).andExpect(status().isNotFound());
    }

    @Test
    void productPagesCarryNoStaffOnlyData() throws Exception {
        CatalogFixture.Published p = catalog.published();
        String body = visitor.get("/api/v1/public/products/" + p.slug() + "?locale=en").andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value(org.hamcrest.Matchers.startsWith("Cotton shirt")))
            .andExpect(jsonPath("$.translationMissing").value(false))
            .andExpect(jsonPath("$.attributes[0].name").value("Material"))
            .andExpect(jsonPath("$.skus.length()").value(1))
            .andExpect(jsonPath("$.skus[0].price.amount").value("12.50"))
            .andExpect(jsonPath("$.skus[0].availability").value("OUT_OF_STOCK"))
            .andExpect(jsonPath("$.images[0].altText").value("Front view"))
            .andExpect(jsonPath("$.categories[0].slug").value(p.categorySlug()))
            .andReturn().getResponse().getContentAsString();
        String code = body.toLowerCase(Locale.ROOT);
        for (String hidden : new String[] {"skucode", "sku_code", "sellable", "reserved", "storagekey", "createdby",
                "version", "\"state\"", "audit"}) {
            assertThat(code).as(hidden).doesNotContain(hidden);
        }
        visitor.get("/api/v1/public/products/" + p.slug()).andExpect(jsonPath("$.locale").value("km"))
            .andExpect(jsonPath("$.name").value(org.hamcrest.Matchers.startsWith("អាវយឺត")));
        visitor.get("/api/v1/public/products/" + p.slug() + "?locale=fr").andExpect(status().isBadRequest());
    }

    @Test
    void searchFiltersAndSortingWork() throws Exception {
        String parentSlug = CatalogFixture.unique("clothes");
        String parent = catalog.category(parentSlug, null);
        String child = catalog.category(CatalogFixture.unique("shirts"), parent);
        String slug = CatalogFixture.unique("polo");
        String product = catalog.product(slug, child);
        catalog.sku(product, CatalogFixture.unique("PO").toUpperCase(Locale.ROOT), "30.00");
        catalog.image(product);
        catalog.publish(product);
        String t = token(slug);

        visitor.get("/api/v1/public/products?category=" + parentSlug).andExpect(status().isOk())
            .andExpect(jsonPath("$.items[*].slug").value(org.hamcrest.Matchers.hasItem(slug)));
        visitor.get("/api/v1/public/products?q=" + t + "&minPrice=31").andExpect(jsonPath("$.items.length()").value(0));
        visitor.get("/api/v1/public/products?q=" + t + "&maxPrice=30.00")
            .andExpect(jsonPath("$.items.length()").value(1));
        visitor.get("/api/v1/public/products?q=" + t + "&locale=en&attribute=Material:Cotton")
            .andExpect(jsonPath("$.items.length()").value(1));
        visitor.get("/api/v1/public/products?q=" + t + "&locale=en&attribute=Material:Silk")
            .andExpect(jsonPath("$.items.length()").value(0));
        visitor.get("/api/v1/public/products?q=" + t + "&locale=km&attribute=សម្ភារៈ:កប្បាស")
            .andExpect(jsonPath("$.items.length()").value(1));
        visitor.get("/api/v1/public/products?q=អាវយឺត%20" + t).andExpect(jsonPath("$.items.length()").value(1));
        visitor.get("/api/v1/public/products?sort=price,asc").andExpect(status().isOk());
        visitor.get("/api/v1/public/products?sort=sku").andExpect(status().isBadRequest());
        visitor.get("/api/v1/public/products?minPrice=-1").andExpect(status().isBadRequest());
        visitor.get("/api/v1/public/products?q=%25%27%3B--").andExpect(status().isOk());
    }

    @Test
    void categoriesShowOnlyVisibleActiveBranches() throws Exception {
        String slug = CatalogFixture.unique("hidden");
        String hidden = catalog.category(slug, null);
        String childSlug = CatalogFixture.unique("under");
        catalog.category(childSlug, hidden);
        String etag = admin.get("/api/v1/admin/categories/" + hidden).andReturn().getResponse().getHeader("ETag");
        admin.put("/api/v1/admin/categories/" + hidden, etag, """
                {"visible":false,"translations":{"km":{"name":"លាក់"},"en":{"name":"Hidden"}}}""")
            .andExpect(status().isOk());
        String body = visitor.get("/api/v1/public/categories?locale=en").andExpect(status().isOk()).andReturn()
            .getResponse().getContentAsString();
        assertThat(body).doesNotContain(slug).doesNotContain(childSlug);
    }

    @Test
    void thePublicCatalogIsReadOnly() throws Exception {
        int status = visitor.post("/api/v1/public/products", "{}").andReturn().getResponse().getStatus();
        assertThat(status).isIn(401, 403, 405);
    }
}
