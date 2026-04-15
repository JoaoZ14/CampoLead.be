package com.campolead.repo;

import com.campolead.domain.Product;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {

    List<Product> findByTenant_IdAndUpdatedAtAfterOrderByUpdatedAtAsc(UUID tenantId, Instant since);
}
