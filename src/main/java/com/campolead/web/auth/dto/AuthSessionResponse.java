package com.campolead.web.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthSessionResponse {

    @JsonProperty("access_token")
    String accessTokenSnake;

    /** Alias aceito pelo app Expo */
    String accessToken;

    UserDto user;
    TenantDto tenant;

    public static AuthSessionResponse of(String token, UserDto user, TenantDto tenant) {
        return AuthSessionResponse.builder()
                .accessTokenSnake(token)
                .accessToken(token)
                .user(user)
                .tenant(tenant)
                .build();
    }

    @Value
    @Builder
    public static class UserDto {
        String id;
        String name;
        String email;
        String role;
    }

    @Value
    @Builder
    public static class TenantDto {
        String id;
        String name;
    }
}
