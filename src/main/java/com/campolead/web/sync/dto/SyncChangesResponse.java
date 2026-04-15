package com.campolead.web.sync.dto;

import com.campolead.web.producers.dto.ProducerResponse;
import com.campolead.web.products.dto.ProductResponse;
import com.campolead.web.sales.dto.SaleResponse;
import com.campolead.web.visits.dto.VisitResponse;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SyncChangesResponse {
    String serverTime;
    List<ProducerResponse> producers;
    List<ProductResponse> products;
    List<SaleResponse> sales;
    List<VisitResponse> visits;
}
