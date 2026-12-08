package app.commerce;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Locale;
import java.util.UUID;

import app.commerce.catalog.internal.ImageFixtures;

import com.jayway.jsonpath.JsonPath;

import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/** Builds catalog data through the real admin API, as a catalog manager would. */
public final class CatalogFixture {

    private final Browser admin;

    /** {@code admin} must hold CATALOG_MANAGE and PRICE_CHANGE (the Administrator reference role). */
    public CatalogFixture(Browser admin) {
        this.admin = admin;
    }

    public record Published(String productId, String slug, String skuId, String categoryId, String categorySlug,
            String mediaId) {
    }

    public static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toLowerCase(Locale.ROOT);
    }

    public String category() throws Exception {
        return category(unique("cat"), null);
    }

    public String category(String slug, String parentId) throws Exception {
        String parent = parentId == null ? "null" : "\"" + parentId + "\"";
        return id(admin.post("/api/v1/admin/categories", """
                {"slug":"%s","parentId":%s,"translations":{"km":{"name":"ប្រភេទ %s"},"en":{"name":"Category %s"}}}"""
            .formatted(slug, parent, slug, slug)).andExpect(status().isCreated()).andReturn().getResponse()
            .getContentAsString());
    }

    public String product(String slug, String categoryId) throws Exception {
        return id(admin.post("/api/v1/admin/products", """
                {"slug":"%s","categoryIds":["%s"],"translations":{
                  "km":{"name":"អាវយឺត %s","description":"អាវកប្បាស","attributes":[{"name":"សម្ភារៈ","value":"កប្បាស"}]},
                  "en":{"name":"Cotton shirt %s","description":"A soft cotton shirt",
                        "attributes":[{"name":"Material","value":"Cotton"}]}}}"""
            .formatted(slug, categoryId, slug, slug)).andExpect(status().isCreated()).andReturn().getResponse()
            .getContentAsString());
    }

    public String sku(String productId, String code, String price) throws Exception {
        String priceJson = price == null ? "null" : "\"" + price + "\"";
        return id(admin.post("/api/v1/admin/products/" + productId + "/skus", """
                {"skuCode":"%s","optionValueIds":[],"price":%s}""".formatted(code, priceJson))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
    }

    public String image(String productId) throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "photo.png", "image/png", ImageFixtures.png(64, 48));
        return id(admin.perform(MockMvcRequestBuilders.multipart("/api/v1/admin/products/" + productId + "/media")
            .file(file).param("altTextEn", "Front view")).andExpect(status().isCreated()).andReturn().getResponse()
            .getContentAsString());
    }

    public String etag(String productId) throws Exception {
        return admin.get("/api/v1/admin/products/" + productId).andReturn().getResponse().getHeader("ETag");
    }

    public void publish(String productId) throws Exception {
        admin.postWithIfMatch("/api/v1/admin/products/" + productId + "/publication", etag(productId), null)
            .andExpect(status().isOk());
    }

    /** A published product with one category, one image, and one priced SKU. */
    public Published published() throws Exception {
        String categorySlug = unique("cat");
        String category = category(categorySlug, null);
        String slug = unique("shirt");
        String product = product(slug, category);
        String sku = sku(product, unique("SKU").toUpperCase(Locale.ROOT), "12.50");
        String media = image(product);
        publish(product);
        return new Published(product, slug, sku, category, categorySlug, media);
    }

    public static String id(String json) {
        return JsonPath.read(json, "$.id");
    }
}
