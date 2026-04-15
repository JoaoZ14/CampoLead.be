package com.campolead.web.sales;

import com.campolead.domain.Sale;
import com.campolead.domain.SaleItem;
import com.campolead.web.sales.dto.SaleItemResponse;
import com.campolead.web.sales.dto.SaleResponse;
import java.time.format.DateTimeFormatter;

public final class SaleMapper {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_INSTANT;

    private SaleMapper() {}

    public static SaleResponse toResponse(Sale s) {
        return SaleResponse.builder()
                .id(s.getId().toString())
                .producerId(s.getProducer().getId().toString())
                .producerName(s.getProducerName())
                .occurredAt(ISO.format(s.getOccurredAt()))
                .totalValue(s.getTotalValue())
                .discountValue(s.getDiscountValue())
                .notes(s.getNotes())
                .items(s.getItems().stream().map(SaleMapper::item).toList())
                .createdAt(ISO.format(s.getCreatedAt()))
                .updatedAt(ISO.format(s.getUpdatedAt()))
                .build();
    }

    private static SaleItemResponse item(SaleItem i) {
        return SaleItemResponse.builder()
                .id(i.getId().toString())
                .productId(i.getProduct() == null ? null : i.getProduct().getId().toString())
                .nameSnapshot(i.getNameSnapshot())
                .unitSnapshot(i.getUnitSnapshot())
                .qty(i.getQty())
                .unitPrice(i.getUnitPrice())
                .subtotal(i.getSubtotal())
                .build();
    }
}
