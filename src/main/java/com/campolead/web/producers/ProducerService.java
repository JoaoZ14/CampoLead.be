package com.campolead.web.producers;

import com.campolead.common.PageResponse;
import com.campolead.domain.Producer;
import com.campolead.domain.Tenant;
import com.campolead.repo.ProducerRepository;
import com.campolead.repo.TenantRepository;
import com.campolead.security.AccessContext;
import com.campolead.web.producers.dto.ProducerRequest;
import com.campolead.web.producers.dto.ProducerResponse;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ProducerService {

    private final ProducerRepository producerRepository;
    private final TenantRepository tenantRepository;

    @Transactional
    public ProducerResponse create(AccessContext ctx, ProducerRequest req) {
        if (!StringUtils.hasText(req.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name é obrigatório");
        }
        Tenant tenant = tenantRepository.getReferenceById(ctx.getTenantId());
        Producer p = ProducerMapper.newEntity(tenant, req);
        p = producerRepository.save(p);
        return ProducerMapper.toResponse(p);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProducerResponse> list(AccessContext ctx, int page, int size, String name, String city) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(500, Math.max(1, size)));
        Specification<Producer> spec = Specification.where(ProducerSpecs.tenantIs(ctx.getTenantId()));
        Specification<Producer> n = ProducerSpecs.nameContains(name);
        if (n != null) {
            spec = spec.and(n);
        }
        Specification<Producer> c = ProducerSpecs.cityContains(city);
        if (c != null) {
            spec = spec.and(c);
        }
        Page<Producer> result = producerRepository.findAll(spec, pageable);
        return PageResponse.of(result.map(ProducerMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public Optional<ProducerResponse> get(AccessContext ctx, UUID id) {
        return producerRepository.findById(id).filter(p -> p.getTenant().getId().equals(ctx.getTenantId())).map(ProducerMapper::toResponse);
    }

    @Transactional
    public ProducerResponse replace(AccessContext ctx, UUID id, ProducerRequest req) {
        Producer p = producerRepository
                .findById(id)
                .filter(x -> x.getTenant().getId().equals(ctx.getTenantId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produtor não encontrado"));
        if (!StringUtils.hasText(req.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name é obrigatório");
        }
        ProducerMapper.apply(p, req);
        p = producerRepository.save(p);
        return ProducerMapper.toResponse(p);
    }
}
