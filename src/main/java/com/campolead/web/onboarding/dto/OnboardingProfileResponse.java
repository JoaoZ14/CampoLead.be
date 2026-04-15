package com.campolead.web.onboarding.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OnboardingProfileResponse {
    String name;
    String phone;
    String regionStateUf;
    String regionCity;
    String regionMacro;
    String documentCpf;
    String tenantMode;
    String tenantType;
    String inviteCode;
    String tenantName;
    boolean onboardingCompleted;
    String tenantId;
    String tenantDisplayName;
}
