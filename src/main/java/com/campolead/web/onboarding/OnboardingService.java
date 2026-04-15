package com.campolead.web.onboarding;

import com.campolead.domain.AppUser;
import com.campolead.domain.Tenant;
import com.campolead.repo.AppUserRepository;
import com.campolead.repo.TenantRepository;
import com.campolead.security.AccessContext;
import com.campolead.web.onboarding.dto.OnboardingPatchRequest;
import com.campolead.web.onboarding.dto.OnboardingProfileResponse;
import com.campolead.web.onboarding.dto.OnboardingRegisterRequest;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class OnboardingService {

    private final AppUserRepository appUserRepository;
    private final TenantRepository tenantRepository;

    @Transactional
    public OnboardingProfileResponse register(AccessContext ctx, OnboardingRegisterRequest req) {
        if ("JOIN_TENANT".equalsIgnoreCase(req.getTenantMode())) {
            if (!StringUtils.hasText(req.getInviteCode())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "inviteCode é obrigatório para JOIN_TENANT");
            }
        }
        AppUser user = appUserRepository
                .findById(ctx.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));

        if (user.isOnboardingCompleted()) {
            return profile(ctx);
        }

        if ("JOIN_TENANT".equalsIgnoreCase(req.getTenantMode())) {
            Tenant target = tenantRepository
                    .findByInviteCodeIgnoreCase(req.getInviteCode().trim())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código de convite inválido"));
            user.setTenant(target);
        } else {
            Tenant tenant = user.getTenant();
            tenant.setTenantType(req.getTenantType().trim().toUpperCase(Locale.ROOT));
            if (StringUtils.hasText(req.getTenantName())) {
                tenant.setName(req.getTenantName().trim());
            } else if ("INDIVIDUAL".equalsIgnoreCase(req.getTenantType())) {
                tenant.setName(req.getName().trim());
            }
            if ("RESELLER".equalsIgnoreCase(req.getTenantType()) || "COOP".equalsIgnoreCase(req.getTenantType())) {
                if (!StringUtils.hasText(tenant.getInviteCode())) {
                    tenant.setInviteCode(randomInviteCode());
                }
            }
            tenantRepository.save(tenant);
        }

        user.setName(req.getName().trim());
        user.setPhone(digitsOnly(req.getPhone()));
        user.setRegionStateUf(req.getRegionStateUf().trim().toUpperCase(Locale.ROOT));
        user.setRegionCity(req.getRegionCity().trim());
        user.setRegionMacro(trimToNull(req.getRegionMacro()));
        user.setDocumentCpf(digitsOnlyNullable(req.getDocumentCpf()));
        user.setOnboardingCompleted(true);
        appUserRepository.save(user);

        return profile(ctx);
    }

    @Transactional(readOnly = true)
    public OnboardingProfileResponse profile(AccessContext ctx) {
        AppUser user = appUserRepository
                .findById(ctx.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));
        Tenant t = user.getTenant();
        return OnboardingProfileResponse.builder()
                .name(user.getName())
                .phone(user.getPhone())
                .regionStateUf(user.getRegionStateUf())
                .regionCity(user.getRegionCity())
                .regionMacro(user.getRegionMacro())
                .documentCpf(user.getDocumentCpf())
                .tenantMode(null)
                .tenantType(t.getTenantType())
                .inviteCode(t.getInviteCode())
                .tenantName(t.getName())
                .onboardingCompleted(user.isOnboardingCompleted())
                .tenantId(t.getId().toString())
                .tenantDisplayName(t.getName())
                .build();
    }

    @Transactional
    public OnboardingProfileResponse patch(AccessContext ctx, OnboardingPatchRequest req) {
        AppUser user = appUserRepository
                .findById(ctx.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));
        if (StringUtils.hasText(req.getName())) {
            user.setName(req.getName().trim());
        }
        if (StringUtils.hasText(req.getPhone())) {
            user.setPhone(digitsOnly(req.getPhone()));
        }
        if (StringUtils.hasText(req.getRegionStateUf())) {
            user.setRegionStateUf(req.getRegionStateUf().trim().toUpperCase(Locale.ROOT));
        }
        if (StringUtils.hasText(req.getRegionCity())) {
            user.setRegionCity(req.getRegionCity().trim());
        }
        if (req.getRegionMacro() != null) {
            user.setRegionMacro(trimToNull(req.getRegionMacro()));
        }
        if (req.getDocumentCpf() != null) {
            user.setDocumentCpf(digitsOnlyNullable(req.getDocumentCpf()));
        }
        if (StringUtils.hasText(req.getTenantName())) {
            Tenant tenant = user.getTenant();
            tenant.setName(req.getTenantName().trim());
            tenantRepository.save(tenant);
        }
        appUserRepository.save(user);
        return profile(ctx);
    }

    private static String randomInviteCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);
    }

    private static String digitsOnly(String s) {
        return s == null ? null : s.replaceAll("\\D", "");
    }

    private static String digitsOnlyNullable(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        return digitsOnly(s);
    }

    private static String trimToNull(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        return s.trim();
    }
}
