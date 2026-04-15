package com.campolead.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.DefaultUriBuilderFactory;

@Configuration
@RequiredArgsConstructor
public class RestClientConfig {

    private final SupabaseProperties supabaseProperties;

    @Bean
    public RestClient supabaseRestClient(RestClient.Builder builder) {
        String base = supabaseProperties.getUrl() == null ? "http://localhost" : supabaseProperties.getUrl().trim();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        DefaultUriBuilderFactory factory = new DefaultUriBuilderFactory(base);
        factory.setEncodingMode(DefaultUriBuilderFactory.EncodingMode.NONE);
        return builder.uriBuilderFactory(factory).build();
    }
}
