package com.campolead.web.products;

import com.campolead.common.PageResponse;
import com.campolead.domain.Product;
import com.campolead.domain.Tenant;
import com.campolead.repo.ProductRepository;
import com.campolead.repo.TenantRepository;
import com.campolead.security.AccessContext;
import com.campolead.web.products.dto.ProductRequest;
import com.campolead.web.products.dto.ProductResponse;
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
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final TenantRepository tenantRepository;

    @Transactional
    public ProductResponse create(AccessContext ctx, ProductRequest req) {
        try {
            Tenant tenant = tenantRepository.getReferenceById(ctx.getTenantId());
            Product p = ProductMapper.newEntity(tenant, req);
            p = productRepository.save(p);
            return ProductMapper.toResponse(p);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage() + " é obrigatório");
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> list(AccessContext ctx, int page, int size, String name, String category) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(500, Math.max(1, size)));
        Specification<Product> spec = Specification.where(ProductSpecs.tenantIs(ctx.getTenantId()));
        var n = ProductSpecs.nameContains(name);
        if (n != null) {
            spec = spec.and(n);
        }
        var c = ProductSpecs.categoryEquals(category);
        if (c != null) {
            spec = spec.and(c);
        }
        Page<Product> result = productRepository.findAll(spec, pageable);
        return PageResponse.of(result.map(ProductMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public Optional<ProductResponse> get(AccessContext ctx, UUID id) {
        return productRepository.findById(id).filter(p -> p.getTenant().getId().equals(ctx.getTenantId())).map(ProductMapper::toResponse);
    }

    @Transactional
    public ProductResponse replace(AccessContext ctx, UUID id, ProductRequest req) {
        Product p = productRepository
                .findById(id)
                .filter(x -> x.getTenant().getId().equals(ctx.getTenantId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));
        try {
            ProductMapper.apply(p, req, false);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        p = productRepository.save(p);
        return ProductMapper.toResponse(p);
    }
}
