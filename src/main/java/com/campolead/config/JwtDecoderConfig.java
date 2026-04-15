package com.campolead.config;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

@Configuration
@RequiredArgsConstructor
public class JwtDecoderConfig {

    private final SupabaseProperties supabaseProperties;

    @Bean
    public JwtDecoder jwtDecoder() {
        if (!supabaseProperties.isConfigured()) {
            byte[] secret = "dev-placeholder-not-for-production-use-32b".getBytes(StandardCharsets.UTF_8);
            SecretKey key = new SecretKeySpec(secret, MacAlgorithm.HS256.getName());
            return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        }
        byte[] secret = supabaseProperties.getJwtSecret().getBytes(StandardCharsets.UTF_8);
        SecretKey key = new SecretKeySpec(secret, MacAlgorithm.HS256.getName());
        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
