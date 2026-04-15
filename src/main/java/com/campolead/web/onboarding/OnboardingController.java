package com.campolead.web.onboarding;

import com.campolead.security.AccessContext;
import com.campolead.security.AccessContextService;
import com.campolead.web.onboarding.dto.OnboardingPatchRequest;
import com.campolead.web.onboarding.dto.OnboardingProfileResponse;
import com.campolead.web.onboarding.dto.OnboardingRegisterRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/onboarding")
@RequiredArgsConstructor
public class OnboardingController {

    private final OnboardingService onboardingService;
    private final AccessContextService accessContextService;

    @PostMapping("/register")
    public OnboardingProfileResponse register(@Valid @RequestBody OnboardingRegisterRequest body) {
        AccessContext ctx = accessContextService.require();
        return onboardingService.register(ctx, body);
    }

    @GetMapping("/me")
    public OnboardingProfileResponse me() {
        AccessContext ctx = accessContextService.require();
        return onboardingService.profile(ctx);
    }

    @PatchMapping("/me")
    public OnboardingProfileResponse patch(@RequestBody OnboardingPatchRequest body) {
        AccessContext ctx = accessContextService.require();
        return onboardingService.patch(ctx, body);
    }
}
