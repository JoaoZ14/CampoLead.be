package com.campolead.web.sales;

import com.campolead.domain.Sale;
import jakarta.persistence.criteria.Join;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class SaleSpecs {

    private SaleSpecs() {}

    public static Specification<Sale> tenantIs(UUID tenantId) {
        return (root, q, cb) -> {
            Join<?, ?> t = root.join("tenant");
            return cb.equal(t.get("id"), tenantId);
        };
    }

    public static Specification<Sale> producerIs(UUID producerId) {
        if (producerId == null) {
            return null;
        }
        return (root, q, cb) -> cb.equal(root.get("producer").get("id"), producerId);
    }

    public static Specification<Sale> occurredSince(String sinceIso) {
        if (!StringUtils.hasText(sinceIso)) {
            return null;
        }
        Instant since = Instant.parse(sinceIso.trim());
        return (root, q, cb) -> cb.greaterThanOrEqualTo(root.get("occurredAt"), since);
    }

    public static Specification<Sale> occurredUntil(String untilIso) {
        if (!StringUtils.hasText(untilIso)) {
            return null;
        }
        Instant until = Instant.parse(untilIso.trim());
        return (root, q, cb) -> cb.lessThanOrEqualTo(root.get("occurredAt"), until);
    }
}
