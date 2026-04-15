package com.campolead.web.sync.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SyncEventRequest {

    @NotBlank
    private String type;

    /** JSON serializado como string (contrato do app) */
    @NotBlank
    private String payload;
}
