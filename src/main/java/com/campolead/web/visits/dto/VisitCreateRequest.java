package com.campolead.web.visits.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VisitCreateRequest {

    @NotNull
    private UUID producerId;

    @NotNull
    private Instant occurredAt;

    @NotBlank
    private String type;

    @NotBlank
    private String outcome;

    private String notes;
    private String photoUrl;

    @NotBlank
    private String nextActionType;

    /** Formato YYYY-MM-DD */
    private String nextActionDueAt;
}
