package com.campolead.web.producers;

import com.campolead.domain.Producer;
import jakarta.persistence.criteria.Join;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class ProducerSpecs {

    private ProducerSpecs() {}

    public static Specification<Producer> tenantIs(UUID tenantId) {
        return (root, q, cb) -> {
            Join<?, ?> t = root.join("tenant");
            return cb.equal(t.get("id"), tenantId);
        };
    }

    public static Specification<Producer> nameContains(String name) {
        if (!StringUtils.hasText(name)) {
            return null;
        }
        String n = "%" + name.trim().toLowerCase() + "%";
        return (root, q, cb) -> cb.like(cb.lower(root.get("name")), n);
    }

    public static Specification<Producer> cityContains(String city) {
        if (!StringUtils.hasText(city)) {
            return null;
        }
        String c = "%" + city.trim().toLowerCase() + "%";
        return (root, q, cb) -> cb.like(cb.lower(root.get("city")), c);
    }
}
