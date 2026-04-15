package com.campolead.web.products;

import com.campolead.domain.Product;
import jakarta.persistence.criteria.Join;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class ProductSpecs {

    private ProductSpecs() {}

    public static Specification<Product> tenantIs(UUID tenantId) {
        return (root, q, cb) -> {
            Join<?, ?> t = root.join("tenant");
            return cb.equal(t.get("id"), tenantId);
        };
    }

    public static Specification<Product> nameContains(String name) {
        if (!StringUtils.hasText(name)) {
            return null;
        }
        String n = "%" + name.trim().toLowerCase() + "%";
        return (root, q, cb) -> cb.like(cb.lower(root.get("name")), n);
    }

    public static Specification<Product> categoryEquals(String category) {
        if (!StringUtils.hasText(category)) {
            return null;
        }
        String c = category.trim().toUpperCase();
        return (root, q, cb) -> cb.equal(root.get("category"), c);
    }
}
