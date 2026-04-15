package com.campolead.web.visits.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class VisitResponse {
    String id;
    String producerId;
    String producerName;
    String type;
    String occurredAt;
    String notes;
    String outcome;
    String photoUrl;
    String nextActionType;
    String nextActionDueAt;
    String createdAt;
    String updatedAt;
}
