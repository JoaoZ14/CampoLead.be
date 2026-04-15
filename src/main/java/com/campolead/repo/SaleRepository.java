package com.campolead.repo;

import com.campolead.domain.Sale;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SaleRepository extends JpaRepository<Sale, UUID>, JpaSpecificationExecutor<Sale> {

    @Query("select distinct s from Sale s left join fetch s.items where s.id = :id and s.tenant.id = :tenantId")
    java.util.Optional<Sale> findByIdAndTenantIdWithItems(@Param("id") UUID id, @Param("tenantId") UUID tenantId);

    java.util.List<Sale> findByTenant_IdAndUpdatedAtAfterOrderByUpdatedAtAsc(UUID tenantId, java.time.Instant since);
}
