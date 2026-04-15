package com.campolead.web.sync;

import com.campolead.domain.SyncEvent;
import com.campolead.domain.Tenant;
import com.campolead.repo.ProducerRepository;
import com.campolead.repo.ProductRepository;
import com.campolead.repo.SaleRepository;
import com.campolead.repo.SyncEventRepository;
import com.campolead.repo.TenantRepository;
import com.campolead.repo.VisitRepository;
import com.campolead.security.AccessContext;
import com.campolead.web.producers.ProducerMapper;
import com.campolead.web.producers.ProducerService;
import com.campolead.web.producers.dto.ProducerRequest;
import com.campolead.web.products.ProductMapper;
import com.campolead.web.products.ProductService;
import com.campolead.web.products.dto.ProductRequest;
import com.campolead.web.sales.SaleMapper;
import com.campolead.web.sales.SaleService;
import com.campolead.web.sales.dto.SaleCreateRequest;
import com.campolead.web.sales.dto.SaleItemRequest;
import com.campolead.web.sync.dto.SyncChangesResponse;
import com.campolead.web.sync.dto.SyncEventRequest;
import com.campolead.web.visits.VisitMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class SyncService {

    private final ObjectMapper objectMapper;
    private final SyncEventRepository syncEventRepository;
    private final TenantRepository tenantRepository;
    private final ProducerRepository producerRepository;
    private final ProductRepository productRepository;
    private final SaleRepository saleRepository;
    private final VisitRepository visitRepository;
    private final ProducerService producerService;
    private final ProductService productService;
    private final SaleService saleService;

    @Transactional
    public void ingestEvent(AccessContext ctx, SyncEventRequest req, String idempotencyKey) {
        if (StringUtils.hasText(idempotencyKey)
                && syncEventRepository.existsByTenantIdAndIdempotencyKey(ctx.getTenantId(), idempotencyKey.trim())) {
            return;
        }
        switch (req.getType().trim()) {
            case "CREATE_PRODUCER" -> {
                ProducerRequest pr = read(req.getPayload(), ProducerRequest.class);
                producerService.create(ctx, pr);
            }
            case "CREATE_PRODUCT" -> {
                ProductRequest pr = read(req.getPayload(), ProductRequest.class);
                productService.create(ctx, pr);
            }
            case "CREATE_SALE" -> {
                SaleCreateRequest saleReq = parseSaleBundle(req.getPayload());
                saleService.create(ctx, saleReq);
            }
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de evento não suportado: " + req.getType());
        }
        Tenant tenant = tenantRepository.getReferenceById(ctx.getTenantId());
        SyncEvent ev = new SyncEvent();
        ev.setTenant(tenant);
        ev.setIdempotencyKey(StringUtils.hasText(idempotencyKey) ? idempotencyKey.trim() : null);
        ev.setEventType(req.getType().trim());
        ev.setPayload(req.getPayload());
        syncEventRepository.save(ev);
    }

    private SaleCreateRequest parseSaleBundle(String payload) {
        try {
            JsonNode root = objectMapper.readTree(payload);
            JsonNode saleNode = root.has("sale") ? root.get("sale") : root;
            JsonNode itemsNode = root.has("items") ? root.get("items") : saleNode.get("items");
            if (itemsNode == null || !itemsNode.isArray()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payload CREATE_SALE precisa de items[]");
            }
            SaleCreateRequest req = objectMapper.treeToValue(saleNode, SaleCreateRequest.class);
            List<SaleItemRequest> items = new ArrayList<>();
            for (JsonNode n : itemsNode) {
                items.add(objectMapper.treeToValue(n, SaleItemRequest.class));
            }
            req.setItems(items);
            return req;
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payload CREATE_SALE inválido");
        }
    }

    private <T> T read(String json, Class<T> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "JSON inválido no payload");
        }
    }

    @Transactional(readOnly = true)
    public SyncChangesResponse changes(AccessContext ctx, String sinceParam) {
        Instant since;
        try {
            since = StringUtils.hasText(sinceParam) ? Instant.parse(sinceParam.trim()) : Instant.EPOCH;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "since deve ser ISO-8601");
        }
        Instant server = Instant.now();
        var producers = producerRepository.findByTenant_IdAndUpdatedAtAfterOrderByUpdatedAtAsc(ctx.getTenantId(), since).stream()
                .map(ProducerMapper::toResponse)
                .toList();
        var products = productRepository.findByTenant_IdAndUpdatedAtAfterOrderByUpdatedAtAsc(ctx.getTenantId(), since).stream()
                .map(ProductMapper::toResponse)
                .toList();
        var sales = saleRepository.findByTenant_IdAndUpdatedAtAfterOrderByUpdatedAtAsc(ctx.getTenantId(), since).stream()
                .map(s -> saleRepository.findByIdAndTenantIdWithItems(s.getId(), ctx.getTenantId()).orElse(s))
                .map(SaleMapper::toResponse)
                .toList();
        var visits = visitRepository.findByTenant_IdAndUpdatedAtAfterOrderByUpdatedAtAsc(ctx.getTenantId(), since).stream()
                .map(VisitMapper::toResponse)
                .toList();
        return SyncChangesResponse.builder()
                .serverTime(server.toString())
                .producers(producers)
                .products(products)
                .sales(sales)
                .visits(visits)
                .build();
    }
}
