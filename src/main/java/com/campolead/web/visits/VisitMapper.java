package com.campolead.web.visits;

import com.campolead.domain.Visit;
import com.campolead.web.visits.dto.VisitResponse;
import java.time.format.DateTimeFormatter;

public final class VisitMapper {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_INSTANT;

    private VisitMapper() {}

    public static VisitResponse toResponse(Visit v) {
        return VisitResponse.builder()
                .id(v.getId().toString())
                .producerId(v.getProducer().getId().toString())
                .producerName(v.getProducerName())
                .type(v.getType())
                .occurredAt(ISO.format(v.getOccurredAt()))
                .notes(v.getNotes())
                .outcome(v.getOutcome())
                .photoUrl(v.getPhotoUrl())
                .nextActionType(v.getNextActionType())
                .nextActionDueAt(v.getNextActionDueAt() == null ? null : v.getNextActionDueAt().toString())
                .createdAt(ISO.format(v.getCreatedAt()))
                .updatedAt(ISO.format(v.getUpdatedAt()))
                .build();
    }
}
