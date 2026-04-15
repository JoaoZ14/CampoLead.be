package com.campolead.supabase;

import com.campolead.config.SupabaseProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Component
@RequiredArgsConstructor
public class SupabaseAuthClient {

    private final RestClient supabaseRestClient;
    private final SupabaseProperties supabaseProperties;
    private final ObjectMapper objectMapper;

    public SupabaseAuthResult signUp(String email, String password, String name) {
        requireConfigured();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("email", email);
        body.put("password", password);
        if (name != null && !name.isBlank()) {
            body.put("data", Map.of("name", name));
        }
        return postAuth("/auth/v1/signup", body);
    }

    public SupabaseAuthResult signInWithPassword(String email, String password) {
        requireConfigured();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("email", email);
        body.put("password", password);
        return postAuth("/auth/v1/token?grant_type=password", body);
    }

    private void requireConfigured() {
        if (!supabaseProperties.isConfigured()) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,
                    "Supabase não configurado (SUPABASE_URL, SUPABASE_ANON_KEY, SUPABASE_JWT_SECRET)");
        }
    }

    private SupabaseAuthResult postAuth(String uri, Map<String, Object> body) {
        ResponseEntity<JsonNode> entity = supabaseRestClient
                .post()
                .uri(uri)
                .headers(h -> {
                    h.setContentType(MediaType.APPLICATION_JSON);
                    h.set("apikey", supabaseProperties.getAnonKey());
                    h.setBearerAuth(supabaseProperties.getAnonKey());
                })
                .body(body)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, res) -> {
                    try {
                        JsonNode err = objectMapper.readTree(res.getBody());
                        String msg = err.path("error_description").asText(null);
                        if (msg == null || msg.isBlank()) {
                            msg = err.path("msg").asText(err.path("error").asText(res.getStatusText()));
                        }
                        throw new ResponseStatusException(res.getStatusCode(), msg);
                    } catch (ResponseStatusException e) {
                        throw e;
                    } catch (Exception e) {
                        throw new ResponseStatusException(res.getStatusCode(), res.getStatusText());
                    }
                })
                .toEntity(JsonNode.class);

        JsonNode root = entity.getBody();
        if (root == null) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_GATEWAY, "Resposta vazia do Supabase");
        }
        return parseAuthResult(root);
    }

    private SupabaseAuthResult parseAuthResult(JsonNode root) {
        JsonNode session = root.get("session");
        String accessToken = null;
        if (session != null && !session.isNull()) {
            accessToken = textOrNull(session.get("access_token"));
        }
        if (accessToken == null) {
            accessToken = textOrNull(root.get("access_token"));
        }
        JsonNode userNode = root.get("user");
        if (userNode == null || userNode.isNull()) {
            userNode = session != null ? session.get("user") : null;
        }
        if (userNode == null || userNode.isNull()) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Cadastro/login sem dados de usuário. Se o Supabase exige confirmação de e-mail, desative-a para testes ou confirme o e-mail.");
        }
        String idStr = textOrNull(userNode.get("id"));
        String email = textOrNull(userNode.get("email"));
        String name = textOrNull(userNode.path("user_metadata").get("name"));
        if (name == null) {
            name = textOrNull(userNode.get("name"));
        }
        if (accessToken == null || idStr == null) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Sem access_token na resposta do Supabase (verifique confirmação de e-mail / políticas de Auth).");
        }
        return new SupabaseAuthResult(java.util.UUID.fromString(idStr), email, name, accessToken);
    }

    private static String textOrNull(JsonNode n) {
        if (n == null || n.isNull() || n.isMissingNode()) {
            return null;
        }
        String t = n.asText();
        return t.isBlank() ? null : t;
    }

    public record SupabaseAuthResult(java.util.UUID userId, String email, String name, String accessToken) {}
}
