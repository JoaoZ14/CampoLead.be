package com.campolead.repo;

import com.campolead.domain.Visit;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VisitRepository extends JpaRepository<Visit, UUID> {

    List<Visit> findByTenant_IdAndProducer_IdOrderByOccurredAtDesc(
            UUID tenantId, UUID producerId, org.springframework.data.domain.Pageable pageable);

    @Query(
            """
            select v from Visit v join fetch v.producer p
            where v.tenant.id = :tenantId
            order by v.occurredAt desc
            """)
    List<Visit> findRecentByTenant(@Param("tenantId") UUID tenantId, org.springframework.data.domain.Pageable pageable);

    List<Visit> findByTenant_IdAndUpdatedAtAfterOrderByUpdatedAtAsc(UUID tenantId, Instant since);
}
