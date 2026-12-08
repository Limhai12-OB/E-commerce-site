package app.commerce.catalog.internal;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import app.commerce.catalog.CatalogQuery;
import app.commerce.catalog.SkuSummary;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** {@link CatalogQuery} for other modules: SKU facts in one query, whatever the number of SKUs. */
@Service
class CatalogQueryService implements CatalogQuery {

    private static final String SELECT = """
            select s.id, s.product_id, s.sku_code, p.state, s.is_active, s.price_amount, s.price_currency,
                   s.low_stock_level, km.name as name_km, en.name as name_en
            from sku s join product p on p.id = s.product_id
            left join product_translation km on km.product_id = p.id and km.locale = 'km'
            left join product_translation en on en.product_id = p.id and en.locale = 'en'
            where s.id = any(:ids)""";

    private static final tools.jackson.core.type.TypeReference<Map<String, String>> LABEL =
            new tools.jackson.core.type.TypeReference<>() {
            };

    private final JdbcClient jdbc;
    private final tools.jackson.databind.json.JsonMapper json;

    CatalogQueryService(JdbcClient jdbc, tools.jackson.databind.json.JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, app.commerce.catalog.SkuDisplay> display(Collection<UUID> skuIds) {
        Map<UUID, app.commerce.catalog.SkuDisplay> result = new HashMap<>();
        if (skuIds.isEmpty()) {
            return result;
        }
        UUID[] ids = skuIds.toArray(UUID[]::new);
        Map<UUID, java.util.List<app.commerce.catalog.SkuDisplay.OptionLabel>> options = new HashMap<>();
        jdbc.sql("""
                select sov.sku_id, o.name as option_name, v.value as option_value
                from sku_option_value sov
                join product_option_value v on v.id = sov.option_value_id
                join product_option o on o.id = v.option_id
                where sov.sku_id = any(:ids) order by sov.sku_id, o.position, o.id""").param("ids", ids)
            .query((rs, n) -> options.computeIfAbsent(rs.getObject("sku_id", UUID.class), k -> new java.util.ArrayList<>())
                .add(new app.commerce.catalog.SkuDisplay.OptionLabel(json.readValue(rs.getString("option_name"), LABEL),
                        json.readValue(rs.getString("option_value"), LABEL))))
            .list();
        jdbc.sql("""
                select s.id, p.slug,
                       (select m.id from product_media m where m.product_id = p.id
                        order by (m.sku_id = s.id) desc nulls last, (m.sku_id is null) desc, m.position, m.id
                        limit 1) as image_id
                from sku s join product p on p.id = s.product_id where s.id = any(:ids)""").param("ids", ids)
            .query((rs, n) -> {
                UUID id = rs.getObject("id", UUID.class);
                return result.put(id, new app.commerce.catalog.SkuDisplay(id, rs.getString("slug"),
                        java.util.List.copyOf(options.getOrDefault(id, java.util.List.of())),
                        rs.getObject("image_id", UUID.class)));
            })
            .list();
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SkuSummary> sku(UUID skuId) {
        return Optional.ofNullable(skus(java.util.List.of(skuId)).get(skuId));
    }

    @Override
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public void lockForSale(Collection<UUID> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) {
            return;
        }
        jdbc.sql("""
                select s.id from sku s join product p on p.id = s.product_id
                where s.id = any(:ids) order by s.id for share of s, p""")
            .param("ids", skuIds.toArray(UUID[]::new)).query(UUID.class).list();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, SkuSummary> skus(Collection<UUID> skuIds) {
        Map<UUID, SkuSummary> result = new HashMap<>();
        if (skuIds.isEmpty()) {
            return result;
        }
        jdbc.sql(SELECT).param("ids", skuIds.toArray(UUID[]::new))
            .query((rs, n) -> new SkuSummary(rs.getObject("id", UUID.class), rs.getObject("product_id", UUID.class),
                    rs.getString("sku_code"), rs.getString("state"), rs.getBoolean("is_active"),
                    rs.getBigDecimal("price_amount"), rs.getString("price_currency"),
                    (Integer) rs.getObject("low_stock_level"), rs.getString("name_km"), rs.getString("name_en")))
            .list().forEach(s -> result.put(s.id(), s));
        return result;
    }
}
