package com.campolead.web.sales.dto;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SaleResponse {
    String id;
    String producerId;
    String producerName;
    String occurredAt;
    BigDecimal totalValue;
    BigDecimal discountValue;
    String notes;
    List<SaleItemResponse> items;
    String createdAt;
    String updatedAt;
}
