package com.campolead.web.sales;

import com.campolead.common.PageResponse;
import com.campolead.domain.Producer;
import com.campolead.domain.Product;
import com.campolead.domain.Sale;
import com.campolead.domain.SaleItem;
import com.campolead.domain.Tenant;
import com.campolead.repo.ProducerRepository;
import com.campolead.repo.ProductRepository;
import com.campolead.repo.SaleRepository;
import com.campolead.repo.TenantRepository;
import com.campolead.security.AccessContext;
import com.campolead.web.sales.dto.SaleCreateRequest;
import com.campolead.web.sales.dto.SaleItemRequest;
import com.campolead.web.sales.dto.SaleResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProducerRepository producerRepository;
    private final ProductRepository productRepository;
    private final TenantRepository tenantRepository;

    @Transactional
    public SaleResponse create(AccessContext ctx, SaleCreateRequest req) {
        Producer producer = producerRepository
                .findById(req.getProducerId())
                .filter(p -> p.getTenant().getId().equals(ctx.getTenantId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produtor não encontrado"));
        Tenant tenant = tenantRepository.getReferenceById(ctx.getTenantId());
        Sale sale = new Sale();
        sale.setTenant(tenant);
        sale.setProducer(producer);
        sale.setProducerName(producer.getName());
        sale.setOccurredAt(req.getOccurredAt());
        sale.setTotalValue(req.getTotalValue());
        sale.setDiscountValue(req.getDiscountValue());
        sale.setNotes(blankToNull(req.getNotes()));
        List<SaleItem> items = new ArrayList<>();
        for (SaleItemRequest line : req.getItems()) {
            SaleItem si = new SaleItem();
            si.setSale(sale);
            if (line.getProductId() != null) {
                Product pr = productRepository
                        .findById(line.getProductId())
                        .filter(x -> x.getTenant().getId().equals(ctx.getTenantId()))
                        .orElse(null);
                si.setProduct(pr);
            }
            si.setNameSnapshot(line.getNameSnapshot().trim());
            si.setUnitSnapshot(line.getUnitSnapshot().trim().toUpperCase());
            si.setQty(line.getQty());
            si.setUnitPrice(line.getUnitPrice());
            si.setSubtotal(line.getSubtotal());
            items.add(si);
        }
        sale.setItems(items);
        sale = saleRepository.save(sale);
        sale = saleRepository.findByIdAndTenantIdWithItems(sale.getId(), ctx.getTenantId()).orElse(sale);
        return SaleMapper.toResponse(sale);
    }

    @Transactional(readOnly = true)
    public PageResponse<SaleResponse> list(
            AccessContext ctx, int page, int size, UUID producerId, String since, String until) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(200, Math.max(1, size)), Sort.by(Sort.Direction.DESC, "occurredAt"));
        Specification<Sale> spec = Specification.where(SaleSpecs.tenantIs(ctx.getTenantId()));
        var p = SaleSpecs.producerIs(producerId);
        if (p != null) {
            spec = spec.and(p);
        }
        var sinceSpec = SaleSpecs.occurredSince(since);
        if (sinceSpec != null) {
            spec = spec.and(sinceSpec);
        }
        var u = SaleSpecs.occurredUntil(until);
        if (u != null) {
            spec = spec.and(u);
        }
        Page<Sale> pageResult = saleRepository.findAll(spec, pageable);
        List<SaleResponse> mapped = new ArrayList<>();
        for (Sale row : pageResult.getContent()) {
            Sale full = saleRepository.findByIdAndTenantIdWithItems(row.getId(), ctx.getTenantId()).orElse(row);
            mapped.add(SaleMapper.toResponse(full));
        }
        return PageResponse.<SaleResponse>builder()
                .content(mapped)
                .page(pageResult.getNumber())
                .size(pageResult.getSize())
                .totalElements(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .first(pageResult.isFirst())
                .last(pageResult.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public Optional<SaleResponse> get(AccessContext ctx, UUID id) {
        return saleRepository
                .findByIdAndTenantIdWithItems(id, ctx.getTenantId())
                .map(SaleMapper::toResponse);
    }

    private static String blankToNull(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        return s.trim();
    }
}
