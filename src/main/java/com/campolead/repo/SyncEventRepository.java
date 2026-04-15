package com.campolead.repo;

import com.campolead.domain.SyncEvent;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SyncEventRepository extends JpaRepository<SyncEvent, UUID> {

    boolean existsByTenantIdAndIdempotencyKey(UUID tenantId, String idempotencyKey);
}
