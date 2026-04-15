package com.campolead.web.products;

import com.campolead.domain.Product;
import com.campolead.domain.Tenant;
import com.campolead.web.products.dto.ProductRequest;
import com.campolead.web.products.dto.ProductResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import org.springframework.util.StringUtils;

public final class ProductMapper {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_INSTANT;

    private ProductMapper() {}

    public static Product newEntity(Tenant tenant, ProductRequest r) {
        Product p = new Product();
        p.setTenant(tenant);
        apply(p, r, true);
        return p;
    }

    public static void apply(Product p, ProductRequest r, boolean creating) {
        if (StringUtils.hasText(r.getName())) {
            p.setName(r.getName().trim());
        } else if (creating) {
            throw new IllegalArgumentException("name");
        }
        if (StringUtils.hasText(r.getCategory())) {
            p.setCategory(r.getCategory().trim().toUpperCase());
        } else if (creating) {
            throw new IllegalArgumentException("category");
        }
        p.setBrand(blankToNull(r.getBrand()));
        if (StringUtils.hasText(r.getUnit())) {
            p.setUnit(r.getUnit().trim().toUpperCase());
        } else if (creating) {
            throw new IllegalArgumentException("unit");
        }
        if (r.getDefaultPrice() != null) {
            p.setDefaultPrice(r.getDefaultPrice());
        } else if (creating) {
            p.setDefaultPrice(BigDecimal.ZERO);
        }
        p.setSku(blankToNull(r.getSku()));
        p.setNcm(blankToNull(r.getNcm()));
        p.setCest(blankToNull(r.getCest()));
        p.setGtin(blankToNull(r.getGtin()));
        p.setDefaultCfop(blankToNull(r.getDefaultCfop()));
        if (r.getActive() != null) {
            p.setActive(r.getActive());
        } else if (creating) {
            p.setActive(true);
        }
    }

    public static ProductResponse toResponse(Product p) {
        return ProductResponse.builder()
                .id(p.getId().toString())
                .name(p.getName())
                .category(p.getCategory())
                .brand(p.getBrand())
                .unit(p.getUnit())
                .defaultPrice(p.getDefaultPrice())
                .sku(p.getSku())
                .ncm(p.getNcm())
                .cest(p.getCest())
                .gtin(p.getGtin())
                .defaultCfop(p.getDefaultCfop())
                .active(p.isActive())
                .createdAt(ISO.format(p.getCreatedAt()))
                .updatedAt(ISO.format(p.getUpdatedAt()))
                .build();
    }

    private static String blankToNull(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        return s.trim();
    }
}
