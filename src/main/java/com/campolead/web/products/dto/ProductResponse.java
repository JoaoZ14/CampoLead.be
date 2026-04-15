package com.campolead.web.products.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ProductResponse {
    String id;
    String name;
    String category;
    String brand;
    String unit;
    BigDecimal defaultPrice;
    String sku;
    String ncm;
    String cest;
    String gtin;
    String defaultCfop;
    boolean active;
    String createdAt;
    String updatedAt;
}
