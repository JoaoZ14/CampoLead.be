package com.campolead.config;

import java.net.URI;

import javax.sql.DataSource;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import com.zaxxer.hikari.HikariDataSource;

/**
 * Quando {@code DATABASE_URL} existe (formato Supabase: {@code postgresql://user:pass@host:port/db}),
 * cria o {@link DataSource} de forma normal (bean Spring). O driver JDBC nao aceita user:senha na URL;
 * aqui converte-se para {@code jdbc:postgresql://host:port/db} e usa {@code DATABASE_USER} /
 * {@code DATABASE_PASSWORD} se estiverem definidos.
 */
@Configuration
@ConditionalOnProperty(name = "DATABASE_URL")
public class DatabaseUrlDataSourceConfiguration {

    @Bean
    @Primary
    public DataSource dataSource(Environment env) {
        String raw = stripQuotes(env.getProperty("DATABASE_URL", "").trim());
        if (!raw.startsWith("postgres://") && !raw.startsWith("postgresql://")) {
            throw new IllegalArgumentException("DATABASE_URL deve comecar com postgres:// ou postgresql://");
        }
        URI u = toHttpUri(raw);
        String host = u.getHost();
        if (!StringUtils.hasText(host)) {
            throw new IllegalArgumentException("DATABASE_URL invalida: host em falta");
        }
        int port = u.getPort() > 0 ? u.getPort() : 5432;
        String path = u.getPath();
        if (!StringUtils.hasText(path) || "/".equals(path)) {
            throw new IllegalArgumentException("DATABASE_URL invalida: falta o nome da base no path (ex. /postgres)");
        }
        String database = path.startsWith("/") ? path.substring(1) : path;

        StringBuilder jdbc = new StringBuilder();
        jdbc.append("jdbc:postgresql://").append(host).append(":").append(port).append("/").append(database);
        String query = u.getQuery();
        if (StringUtils.hasText(query)) {
            jdbc.append("?").append(query);
            if (!query.contains("sslmode=") && needsSsl(host)) {
                jdbc.append("&sslmode=require");
            }
        } else if (needsSsl(host)) {
            jdbc.append("?sslmode=require");
        }

        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(jdbc.toString());

        String envUser = env.getProperty("DATABASE_USER");
        String envPass = env.getProperty("DATABASE_PASSWORD");
        String userInfo = u.getUserInfo();
        if (StringUtils.hasText(envUser)) {
            ds.setUsername(envUser);
        } else if (StringUtils.hasText(userInfo)) {
            int colon = userInfo.indexOf(':');
            if (colon >= 0) {
                ds.setUsername(userInfo.substring(0, colon));
                ds.setPassword(userInfo.substring(colon + 1));
            } else {
                ds.setUsername(userInfo);
            }
        }
        if (StringUtils.hasText(envPass)) {
            ds.setPassword(envPass);
        } else if (!StringUtils.hasText(envUser) && StringUtils.hasText(userInfo)) {
            int colon = userInfo.indexOf(':');
            if (colon >= 0) {
                ds.setPassword(userInfo.substring(colon + 1));
            }
        }

        return ds;
    }

    private static URI toHttpUri(String databaseUrl) {
        if (databaseUrl.startsWith("postgres://")) {
            return URI.create("http://" + databaseUrl.substring("postgres://".length()));
        }
        return URI.create("http://" + databaseUrl.substring("postgresql://".length()));
    }

    private static boolean needsSsl(String host) {
        String h = host.toLowerCase();
        return !h.equals("localhost") && !h.equals("127.0.0.1") && !h.equals("::1");
    }

    private static String stripQuotes(String value) {
        if (value.length() >= 2
                && ((value.startsWith("\"") && value.endsWith("\"")) || (value.startsWith("'") && value.endsWith("'")))) {
            return value.substring(1, value.length() - 1).trim();
        }
        return value;
    }
}
