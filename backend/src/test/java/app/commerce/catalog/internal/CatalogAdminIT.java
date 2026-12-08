package app.commerce.catalog.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import app.commerce.Browser;
import app.commerce.CatalogFixture;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

/** Categories, products, options, SKUs, prices, and the product lifecycle through the admin API (Task 15A). */
class CatalogAdminIT extends PostgresIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    StaffLogin.Signed admin;
    Browser browser;
    CatalogFixture catalog;

    @BeforeEach
    void signIn() throws Exception {
        admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR");
        browser = admin.browser();
        catalog = new CatalogFixture(browser);
    }

    // ---- categories --------------------------------------------------------------------------------------------

    @Test
    void categoriesFormATreeWithoutCycles() throws Exception {
        String root = catalog.category();
        String child = catalog.category(CatalogFixture.unique("child"), root);
        String grandchild = catalog.category(CatalogFixture.unique("grand"), child);
        browser.get("/api/v1/admin/categories/" + child).andExpect(status().isOk())
            .andExpect(jsonPath("$.parentId").value(root)).andExpect(jsonPath("$.childCount").value(1))
            .andExpect(header().string("ETag", "\"v0\""));

        String etag = browser.get("/api/v1/admin/categories/" + root).andReturn().getResponse().getHeader("ETag");
        browser.put("/api/v1/admin/categories/" + root, etag, """
                {"parentId":"%s","translations":{"km":{"name":"ក"},"en":{"name":"Root"}}}""".formatted(grandchild))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CATEGORY_CYCLE"));
        browser.put("/api/v1/admin/categories/" + root, etag, """
                {"parentId":"%s","translations":{"km":{"name":"ក"},"en":{"name":"Root"}}}""".formatted(root))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CATEGORY_CYCLE"));
        browser.put("/api/v1/admin/categories/" + root, null, "{}")
            .andExpect(status().isPreconditionRequired());

        browser.get("/api/v1/admin/categories").andExpect(status().isOk());
        browser.get("/api/v1/admin/categories/search?q=child&size=5").andExpect(status().isOk())
            .andExpect(jsonPath("$.page.size").value(5));
    }

    @Test
    void categoryValidationAndUniqueness() throws Exception {
        String slug = CatalogFixture.unique("dup");
        catalog.category(slug, null);
        browser.post("/api/v1/admin/categories", """
                {"slug":"%s","translations":{"km":{"name":"ក"},"en":{"name":"Again"}}}""".formatted(slug))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("SLUG_IN_USE"));
        browser.post("/api/v1/admin/categories", """
                {"slug":"Bad Slug!","translations":{"km":{"name":"ក"},"en":{"name":"x"}}}""")
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].field").value("slug"));
        browser.post("/api/v1/admin/categories", """
                {"slug":"%s","translations":{"en":{"name":"English only"}}}""".formatted(CatalogFixture.unique("x")))
            .andExpect(status().isBadRequest());
    }

    @Test
    void aCategoryInUseCannotBeDeletedOrRetiredFromUnderAPublishedProduct() throws Exception {
        CatalogFixture.Published p = catalog.published();
        browser.delete("/api/v1/admin/categories/" + p.categoryId()).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("CATEGORY_IN_USE"));
        String etag = browser.get("/api/v1/admin/categories/" + p.categoryId()).andReturn().getResponse()
            .getHeader("ETag");
        browser.put("/api/v1/admin/categories/" + p.categoryId(), etag, """
                {"active":false,"translations":{"km":{"name":"ក"},"en":{"name":"Retired"}}}""")
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CATEGORY_IN_USE"));

        String empty = catalog.category();
        browser.delete("/api/v1/admin/categories/" + empty).andExpect(status().isNoContent());
        assertThat(accounts.auditActions(UUID.fromString(empty))).containsExactly("CATEGORY_CREATED",
            "CATEGORY_DELETED");
    }

    // ---- products and lifecycle --------------------------------------------------------------------------------

    @Test
    void publicationRequiresTheApprovedConditions() throws Exception {
        String category = catalog.category();
        String body = browser.post("/api/v1/admin/products", """
                {"translations":{"en":{"name":"Linen Trousers"}},"categoryIds":["%s"]}""".formatted(category))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.state").value("DRAFT"))
            .andExpect(jsonPath("$.missingContent", contains("NAME_KM", "DESCRIPTION_KM", "DESCRIPTION_EN")))
            .andReturn().getResponse().getContentAsString();
        String id = CatalogFixture.id(body);
        assertThat((String) JsonPath.read(body, "$.slug")).startsWith("linen-trousers");

        browser.postWithIfMatch("/api/v1/admin/products/" + id + "/publication", catalog.etag(id), null)
            .andExpect(status().isUnprocessableContent())
            .andExpect(jsonPath("$.code").value("PUBLICATION_REQUIREMENTS_NOT_MET"))
            .andExpect(jsonPath("$.missing", contains("NAME_KM", "DESCRIPTION_KM", "DESCRIPTION_EN", "IMAGE",
                "ACTIVE_SKU")));

        browser.put("/api/v1/admin/products/" + id, catalog.etag(id), """
                {"categoryIds":["%s"],"translations":{"km":{"name":"ខោ","description":"ខោក្រណាត់"},
                 "en":{"name":"Linen Trousers","description":"Light trousers"}}}""".formatted(category))
            .andExpect(status().isOk()).andExpect(jsonPath("$.missingContent").isEmpty());
        String sku = catalog.sku(id, CatalogFixture.unique("LT").toUpperCase(Locale.ROOT), null);
        catalog.image(id);
        browser.postWithIfMatch("/api/v1/admin/products/" + id + "/publication", catalog.etag(id), null)
            .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.missing", contains("SKU_PRICE")));

        String skuEtag = "\"v" + jdbc.sql("select version from sku where id = :id").param("id", UUID.fromString(sku))
            .query(Long.class).single() + "\"";
        browser.postWithIfMatch("/api/v1/admin/skus/" + sku + "/price-changes", skuEtag, "{\"amount\":\"19.90\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.price.amount").value("19.90"))
            .andExpect(jsonPath("$.price.currency").value("USD"));
        browser.postWithIfMatch("/api/v1/admin/products/" + id + "/publication", catalog.etag(id), null)
            .andExpect(status().isOk()).andExpect(jsonPath("$.state").value("PUBLISHED"))
            .andExpect(jsonPath("$.publishedAt").isNotEmpty());
        assertThat(accounts.auditActions(UUID.fromString(id))).contains("PRODUCT_CREATED", "PRODUCT_UPDATED",
            "PRODUCT_PUBLISHED");
    }

    @Test
    void lifecycleFollowsSm01AndArchivedIsFinal() throws Exception {
        CatalogFixture.Published p = catalog.published();
        String id = p.productId();
        browser.postWithIfMatch("/api/v1/admin/products/" + id + "/publication", catalog.etag(id), null)
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("INVALID_STATE"));
        browser.postWithIfMatch("/api/v1/admin/products/" + id + "/withdrawal", catalog.etag(id),
            "{\"reason\":\"Supplier recall\"}").andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("WITHDRAWN"));
        browser.postWithIfMatch("/api/v1/admin/products/" + id + "/publication", catalog.etag(id), null)
            .andExpect(status().isOk()).andExpect(jsonPath("$.state").value("PUBLISHED"));
        browser.postWithIfMatch("/api/v1/admin/products/" + id + "/archival", "\"v0\"", null)
            .andExpect(status().isPreconditionFailed()).andExpect(jsonPath("$.code").value("VERSION_CONFLICT"));
        browser.postWithIfMatch("/api/v1/admin/products/" + id + "/archival", catalog.etag(id), null)
            .andExpect(status().isOk()).andExpect(jsonPath("$.state").value("ARCHIVED"))
            .andExpect(jsonPath("$.archivedAt").isNotEmpty());
        browser.put("/api/v1/admin/products/" + id, catalog.etag(id), """
                {"translations":{"en":{"name":"x"}},"categoryIds":[]}""")
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("INVALID_STATE"));
        browser.postWithIfMatch("/api/v1/admin/products/" + id + "/publication", catalog.etag(id), null)
            .andExpect(status().isConflict());

        // A draft is not archived (SM-01): it is deleted, which this release does not offer.
        String draft = catalog.product(CatalogFixture.unique("draft"), p.categoryId());
        browser.postWithIfMatch("/api/v1/admin/products/" + draft + "/archival", catalog.etag(draft), null)
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("INVALID_STATE"));
        assertThat(mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .delete("/api/v1/admin/products/" + draft)).andReturn().getResponse().getStatus()).isIn(401, 403, 404, 405);
    }

    @Test
    void aPublishedProductKeepsMeetingTheConditions() throws Exception {
        CatalogFixture.Published p = catalog.published();
        String skuEtag = "\"v" + version("sku", p.skuId()) + "\"";
        browser.patch("/api/v1/admin/skus/" + p.skuId(), skuEtag, "{\"active\":false}")
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("LAST_ACTIVE_SKU"));
        browser.delete("/api/v1/admin/media/" + p.mediaId()).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("LAST_IMAGE"));
        browser.put("/api/v1/admin/products/" + p.productId(), catalog.etag(p.productId()), """
                {"categoryIds":["%s"],"translations":{"en":{"name":"English only","description":"x"}}}"""
            .formatted(p.categoryId())).andExpect(status().isUnprocessableContent())
            .andExpect(jsonPath("$.missing", hasItem("NAME_KM")));
        browser.post("/api/v1/admin/products/" + p.productId() + "/skus", """
                {"generateCode":true,"optionValueIds":[]}""").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("DUPLICATE_VARIANT"));
    }

    // ---- options, variants, codes, prices ----------------------------------------------------------------------

    @Test
    void variantsTakeExactlyOneValuePerOptionAndAreUnique() throws Exception {
        String product = catalog.product(CatalogFixture.unique("tee"), catalog.category());
        String body = browser.put("/api/v1/admin/products/" + product + "/options", catalog.etag(product), """
                {"options":[
                  {"name":{"km":"ទំហំ","en":"Size"},"values":[{"value":{"km":"តូច","en":"S"}},{"value":{"km":"ធំ","en":"L"}}]},
                  {"name":{"km":"ពណ៌","en":"Colour"},"values":[{"value":{"km":"ខៀវ","en":"Blue"}}]}]}""")
            .andExpect(status().isOk()).andExpect(jsonPath("$.options.length()").value(2))
            .andReturn().getResponse().getContentAsString();
        String small = JsonPath.read(body, "$.options[0].values[0].id");
        String large = JsonPath.read(body, "$.options[0].values[1].id");
        String blue = JsonPath.read(body, "$.options[1].values[0].id");

        browser.post("/api/v1/admin/products/" + product + "/skus", """
                {"skuCode":"%s","optionValueIds":["%s"]}""".formatted(CatalogFixture.unique("T").toUpperCase(Locale.ROOT),
            small)).andExpect(status().isUnprocessableContent())
            .andExpect(jsonPath("$.code").value("INVALID_OPTION_COMBINATION"));
        browser.post("/api/v1/admin/products/" + product + "/skus", """
                {"skuCode":"%s","optionValueIds":["%s","%s","%s"]}""".formatted(
            CatalogFixture.unique("T").toUpperCase(Locale.ROOT), small, large, blue))
            .andExpect(status().isUnprocessableContent());
        String code = CatalogFixture.unique("TS").toUpperCase(Locale.ROOT);
        browser.post("/api/v1/admin/products/" + product + "/skus", """
                {"skuCode":"%s","optionValueIds":["%s","%s"]}""".formatted(code.toLowerCase(Locale.ROOT), small, blue))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.skuCode").value(code));
        browser.post("/api/v1/admin/products/" + product + "/skus", """
                {"generateCode":true,"optionValueIds":["%s","%s"]}""".formatted(blue, small))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("DUPLICATE_VARIANT"));
        browser.post("/api/v1/admin/products/" + product + "/skus", """
                {"generateCode":true,"optionValueIds":["%s","%s"]}""".formatted(large, blue))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.skuCode").value(org.hamcrest.Matchers.matchesPattern("[0-9A-Z]{5}-[0-9A-Z]{5}")));

        // Options cannot be removed, and used values cannot be dropped, once SKUs exist.
        browser.put("/api/v1/admin/products/" + product + "/options", catalog.etag(product), "{\"options\":[]}")
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("OPTIONS_IN_USE"));
    }

    @Test
    void skuCodesAreGloballyUniqueIncludingArchivedProducts() throws Exception {
        CatalogFixture.Published p = catalog.published();
        String code = jdbc.sql("select sku_code from sku where id = :id").param("id", UUID.fromString(p.skuId()))
            .query(String.class).single();
        browser.postWithIfMatch("/api/v1/admin/products/" + p.productId() + "/archival", catalog.etag(p.productId()),
            null).andExpect(status().isOk());
        String other = catalog.product(CatalogFixture.unique("other"), p.categoryId());
        browser.post("/api/v1/admin/products/" + other + "/skus", """
                {"skuCode":"%s","optionValueIds":[]}""".formatted(code)).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("SKU_CODE_IN_USE"));
        browser.post("/api/v1/admin/products/" + other + "/skus", "{\"skuCode\":\"BAD__CODE\"}")
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].code").value("INVALID_SKU_CODE"));
    }

    @Test
    void codeCorrectionNeedsAReasonAndKeepsTheOldCodeInTheAuditLog() throws Exception {
        String product = catalog.product(CatalogFixture.unique("cc"), catalog.category());
        String oldCode = CatalogFixture.unique("OLD").toUpperCase(Locale.ROOT);
        String sku = catalog.sku(product, oldCode, null);
        String newCode = CatalogFixture.unique("NEW").toUpperCase(Locale.ROOT);
        browser.postWithIfMatch("/api/v1/admin/skus/" + sku + "/code-corrections", "\"v0\"",
            "{\"newCode\":\"" + newCode + "\"}").andExpect(status().isBadRequest());
        browser.postWithIfMatch("/api/v1/admin/skus/" + sku + "/code-corrections", "\"v0\"",
            "{\"newCode\":\"" + newCode + "\",\"reason\":\"Typo on the label\"}").andExpect(status().isOk())
            .andExpect(jsonPath("$.skuCode").value(newCode));
        String previous = jdbc.sql("""
                select previous_values ->> 'skuCode' from audit_record
                where resource_id = :id and action = 'SKU_CODE_CORRECTED'""").param("id", sku).query(String.class)
            .single();
        assertThat(previous).isEqualTo(oldCode);
    }

    @Test
    void pricesAreDecimalUsdWithHistoryAndNeedPriceChange() throws Exception {
        String product = catalog.product(CatalogFixture.unique("pr"), catalog.category());
        String sku = catalog.sku(product, CatalogFixture.unique("PR").toUpperCase(Locale.ROOT), "10.00");
        browser.postWithIfMatch("/api/v1/admin/skus/" + sku + "/price-changes", "\"v" + version("sku", sku) + "\"",
            "{\"amount\":\"-1\"}").andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[0].code").value("INVALID_AMOUNT"));
        browser.postWithIfMatch("/api/v1/admin/skus/" + sku + "/price-changes", "\"v" + version("sku", sku) + "\"",
            "{\"amount\":\"12.345\"}").andExpect(status().isBadRequest());
        browser.postWithIfMatch("/api/v1/admin/skus/" + sku + "/price-changes", "\"v" + version("sku", sku) + "\"",
            "{\"amount\":\"12.5\",\"reason\":\"New season\"}").andExpect(status().isOk())
            .andExpect(jsonPath("$.price.amount").value("12.50"));
        browser.get("/api/v1/admin/skus/" + sku + "/price-changes").andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].price.amount").value("12.50"))
            .andExpect(jsonPath("$.items[0].previous.amount").value("10.00"))
            .andExpect(jsonPath("$.items[1].previous").doesNotExist())
            .andExpect(jsonPath("$.page.totalElements").value(2));

        // A catalog editor without PRICE_CHANGE can edit but not price.
        UUID editorRole = accounts.role("CATALOG_MANAGE");
        TestAccounts.Staff editor = accounts.staff();
        accounts.assignRole(editor.id(), editorRole);
        Browser editorBrowser = StaffLogin.full(mvc, accounts, editor, accounts.enrollSecondFactor(editor.id()));
        editorBrowser.postWithIfMatch("/api/v1/admin/skus/" + sku + "/price-changes",
            "\"v" + version("sku", sku) + "\"", "{\"amount\":\"1.00\"}").andExpect(status().isForbidden());
        editorBrowser.post("/api/v1/admin/products/" + product + "/skus", """
                {"generateCode":true,"price":"1.00"}""").andExpect(status().isForbidden());
    }

    // ---- access ------------------------------------------------------------------------------------------------

    @Test
    void catalogAdministrationNeedsCatalogManage() throws Exception {
        Browser inventory = StaffLogin.signedIn(mvc, accounts, "INVENTORY_MANAGER").browser();
        for (String path : List.of("/api/v1/admin/products", "/api/v1/admin/categories")) {
            inventory.get(path).andExpect(status().isForbidden());
            Browser.dashboard(mvc).get(path).andExpect(status().isUnauthorized());
        }
        inventory.post("/api/v1/admin/categories", "{\"slug\":\"x\"}").andExpect(status().isForbidden());
        Browser.storefront(mvc).get("/api/v1/admin/products").andExpect(status().isUnauthorized());
    }

    @Test
    void listsAreBoundedAndBatched() throws Exception {
        catalog.published();
        browser.get("/api/v1/admin/products?size=1000").andExpect(status().isBadRequest());
        browser.get("/api/v1/admin/products?size=100").andExpect(status().isOk())
            .andExpect(jsonPath("$.page.size").value(100));
        browser.get("/api/v1/admin/products?state=PUBLISHED&sort=name,asc").andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].priceFrom.currency").value("USD"));
        browser.get("/api/v1/admin/products?sort=price").andExpect(status().isBadRequest());
    }

    private long version(String table, String id) {
        return jdbc.sql("select version from " + table + " where id = :id").param("id", UUID.fromString(id))
            .query(Long.class).single();
    }
}
