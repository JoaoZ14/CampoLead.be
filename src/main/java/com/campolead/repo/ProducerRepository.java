package com.campolead.repo;

import com.campolead.domain.Producer;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProducerRepository extends JpaRepository<Producer, UUID>, JpaSpecificationExecutor<Producer> {

    List<Producer> findByTenant_IdAndUpdatedAtAfterOrderByUpdatedAtAsc(UUID tenantId, Instant since);
}
