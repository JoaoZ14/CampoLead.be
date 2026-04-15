package com.campolead.web.sales.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SaleCreateRequest {

    @NotNull
    private UUID producerId;

    @NotNull
    private Instant occurredAt;

    @NotNull
    private BigDecimal totalValue;

    @NotNull
    private BigDecimal discountValue;

    private String notes;

    @Valid
    @NotNull
    private List<SaleItemRequest> items;
}
