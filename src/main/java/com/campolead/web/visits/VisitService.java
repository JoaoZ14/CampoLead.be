package com.campolead.web.visits;

import com.campolead.domain.Producer;
import com.campolead.domain.Tenant;
import com.campolead.domain.Visit;
import com.campolead.repo.ProducerRepository;
import com.campolead.repo.TenantRepository;
import com.campolead.repo.VisitRepository;
import com.campolead.security.AccessContext;
import com.campolead.web.visits.dto.VisitCreateRequest;
import com.campolead.web.visits.dto.VisitResponse;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class VisitService {

    private final VisitRepository visitRepository;
    private final ProducerRepository producerRepository;
    private final TenantRepository tenantRepository;

    @Transactional
    public VisitResponse create(AccessContext ctx, VisitCreateRequest req) {
        Producer producer = producerRepository
                .findById(req.getProducerId())
                .filter(p -> p.getTenant().getId().equals(ctx.getTenantId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produtor não encontrado"));
        Tenant tenant = tenantRepository.getReferenceById(ctx.getTenantId());
        Visit v = new Visit();
        v.setTenant(tenant);
        v.setProducer(producer);
        v.setProducerName(producer.getName());
        v.setOccurredAt(req.getOccurredAt());
        v.setType(req.getType().trim());
        v.setOutcome(req.getOutcome().trim());
        v.setNotes(blankToNull(req.getNotes()));
        v.setPhotoUrl(blankToNull(req.getPhotoUrl()));
        v.setNextActionType(req.getNextActionType().trim());
        v.setNextActionDueAt(parseDate(req.getNextActionDueAt()));
        v = visitRepository.save(v);
        return VisitMapper.toResponse(v);
    }

    @Transactional(readOnly = true)
    public List<VisitResponse> listByProducer(AccessContext ctx, UUID producerId, Integer limit) {
        verifyProducer(ctx, producerId);
        int lim = limit == null || limit < 1 ? 100 : Math.min(limit, 500);
        var pageable = PageRequest.of(0, lim, Sort.by(Sort.Direction.DESC, "occurredAt"));
        return visitRepository.findByTenant_IdAndProducer_IdOrderByOccurredAtDesc(ctx.getTenantId(), producerId, pageable).stream()
                .map(VisitMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VisitResponse> recent(AccessContext ctx, Integer limit) {
        int lim = limit == null || limit < 1 ? 50 : Math.min(limit, 200);
        var pageable = PageRequest.of(0, lim);
        return visitRepository.findRecentByTenant(ctx.getTenantId(), pageable).stream()
                .map(VisitMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VisitResponse get(AccessContext ctx, UUID id) {
        Visit v = visitRepository
                .findById(id)
                .filter(x -> x.getTenant().getId().equals(ctx.getTenantId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Visita não encontrada"));
        return VisitMapper.toResponse(v);
    }

    private void verifyProducer(AccessContext ctx, UUID producerId) {
        producerRepository
                .findById(producerId)
                .filter(p -> p.getTenant().getId().equals(ctx.getTenantId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produtor não encontrado"));
    }

    private static String blankToNull(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        return s.trim();
    }

    private static LocalDate parseDate(String s) {
        if (!StringUtils.hasText(s)) {
            return null;
        }
        try {
            return LocalDate.parse(s.trim());
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "nextActionDueAt deve ser YYYY-MM-DD");
        }
    }
}
