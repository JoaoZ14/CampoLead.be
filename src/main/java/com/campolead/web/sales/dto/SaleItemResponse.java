package com.campolead.web.sales.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SaleItemResponse {
    String id;
    String productId;
    String nameSnapshot;
    String unitSnapshot;
    BigDecimal qty;
    BigDecimal unitPrice;
    BigDecimal subtotal;
}
