package com.campolead.web.sales;

import com.campolead.common.PageResponse;
import com.campolead.security.AccessContextService;
import com.campolead.web.sales.dto.SaleCreateRequest;
import com.campolead.web.sales.dto.SaleResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;
    private final AccessContextService accessContextService;

    @PostMapping
    public SaleResponse create(@Valid @RequestBody SaleCreateRequest body) {
        return saleService.create(accessContextService.require(), body);
    }

    @GetMapping
    public PageResponse<SaleResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size,
            @RequestParam(required = false) UUID producerId,
            @RequestParam(required = false) String since,
            @RequestParam(required = false) String until) {
        return saleService.list(accessContextService.require(), page, size, producerId, since, until);
    }

    @GetMapping("/{id}")
    public SaleResponse get(@PathVariable UUID id) {
        return saleService
                .get(accessContextService.require(), id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Venda não encontrada"));
    }
}
