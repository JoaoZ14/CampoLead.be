package com.campolead.web.products.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductRequest {

    private String name;
    private String category;
    private String brand;
    private String unit;
    private BigDecimal defaultPrice;
    private String sku;
    private String ncm;
    private String cest;
    private String gtin;
    private String defaultCfop;
    private Boolean active;
}
