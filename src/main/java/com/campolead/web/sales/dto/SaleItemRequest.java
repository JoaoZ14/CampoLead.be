package com.campolead.web.sales.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SaleItemRequest {

    private UUID productId;

    @NotBlank
    private String nameSnapshot;

    @NotBlank
    private String unitSnapshot;

    @NotNull
    private BigDecimal qty;

    @NotNull
    private BigDecimal unitPrice;

    @NotNull
    private BigDecimal subtotal;
}
