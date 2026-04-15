package com.campolead.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "campolead.supabase")
public class SupabaseProperties {

    private String url;
    private String anonKey = "";
    private String jwtSecret = "";

    public boolean isConfigured() {
        return url != null && !url.isBlank()
                && !anonKey.isBlank()
                && !jwtSecret.isBlank();
    }
}
