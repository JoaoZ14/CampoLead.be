package com.campolead.web.auth;

import com.campolead.domain.AppUser;
import com.campolead.domain.Tenant;
import com.campolead.repo.AppUserRepository;
import com.campolead.repo.TenantRepository;
import com.campolead.supabase.SupabaseAuthClient;
import com.campolead.supabase.SupabaseAuthClient.SupabaseAuthResult;
import com.campolead.web.auth.dto.AuthLoginRequest;
import com.campolead.web.auth.dto.AuthRegisterRequest;
import com.campolead.web.auth.dto.AuthSessionResponse;
import com.campolead.web.auth.dto.AuthSessionResponse.TenantDto;
import com.campolead.web.auth.dto.AuthSessionResponse.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SupabaseAuthClient supabaseAuthClient;
    private final AppUserRepository appUserRepository;
    private final TenantRepository tenantRepository;

    @Transactional
    public AuthSessionResponse register(AuthRegisterRequest req) {
        if (appUserRepository.findByEmailIgnoreCase(req.getEmail().trim()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }
        SupabaseAuthResult supa = supabaseAuthClient.signUp(
                req.getEmail().trim(), req.getPassword(), req.getName().trim());
        return persistLocalAndBuildSession(
                supa.userId(),
                supa.email() != null ? supa.email() : req.getEmail().trim(),
                firstNonBlank(supa.name(), req.getName().trim()),
                supa.accessToken());
    }

    @Transactional
    public AuthSessionResponse login(AuthLoginRequest req) {
        SupabaseAuthResult supa =
                supabaseAuthClient.signInWithPassword(req.getEmail().trim(), req.getPassword());
        AppUser existing = appUserRepository.findById(supa.userId()).orElse(null);
        if (existing != null) {
            return buildSession(supa.accessToken(), existing);
        }
        return persistLocalAndBuildSession(
                supa.userId(),
                supa.email() != null ? supa.email() : req.getEmail().trim(),
                firstNonBlank(supa.name(), shortNameFromEmail(req.getEmail())),
                supa.accessToken());
    }

    @Transactional(readOnly = true)
    public AuthSessionResponse me(java.util.UUID userId) {
        AppUser user = appUserRepository
                .findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));
        Tenant tenant = user.getTenant();
        return AuthSessionResponse.builder()
                .user(UserDto.builder()
                        .id(user.getId().toString())
                        .name(user.getName())
                        .email(user.getEmail())
                        .role(user.getRole())
                        .build())
                .tenant(TenantDto.builder()
                        .id(tenant.getId().toString())
                        .name(tenant.getName())
                        .build())
                .build();
    }

    private AuthSessionResponse persistLocalAndBuildSession(
            java.util.UUID userId, String email, String displayName, String accessToken) {
        Tenant tenant = new Tenant();
        tenant.setName(displayName + " — conta");
        tenant.setTenantType("INDIVIDUAL");
        tenant = tenantRepository.save(tenant);

        AppUser user = new AppUser();
        user.setId(userId);
        user.setTenant(tenant);
        user.setEmail(email);
        user.setName(displayName);
        user.setRole("SELLER");
        user.setOnboardingCompleted(false);
        user = appUserRepository.save(user);

        return buildSession(accessToken, user);
    }

    private AuthSessionResponse buildSession(String accessToken, AppUser user) {
        Tenant tenant = user.getTenant();
        return AuthSessionResponse.of(
                accessToken,
                UserDto.builder()
                        .id(user.getId().toString())
                        .name(user.getName())
                        .email(user.getEmail())
                        .role(user.getRole())
                        .build(),
                TenantDto.builder()
                        .id(tenant.getId().toString())
                        .name(tenant.getName())
                        .build());
    }

    private static String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) {
            return a.trim();
        }
        return b;
    }

    private static String shortNameFromEmail(String email) {
        int at = email.indexOf('@');
        return at > 0 ? email.substring(0, at) : email;
    }
}
