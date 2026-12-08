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

    private final JdbcClient jdbc;

    CatalogQueryService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SkuSummary> sku(UUID skuId) {
        return Optional.ofNullable(skus(java.util.List.of(skuId)).get(skuId));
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
