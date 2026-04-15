package com.campolead.web.onboarding.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OnboardingRegisterRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String phone;

    @NotBlank
    private String regionStateUf;

    @NotBlank
    private String regionCity;

    @NotBlank
    private String tenantMode;

    @NotBlank
    private String tenantType;

    private String documentCpf;
    private String regionMacro;
    private String inviteCode;
    private String tenantName;
}
