package com.campolead.web.onboarding.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OnboardingPatchRequest {

    private String name;
    private String phone;
    private String regionStateUf;
    private String regionCity;
    private String regionMacro;
    private String documentCpf;
    private String tenantName;
}
