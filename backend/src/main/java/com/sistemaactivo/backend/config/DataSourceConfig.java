package com.sistemaactivo.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import java.net.URI;

@Configuration
public class DataSourceConfig {
    @Bean
    @Primary
    DataSource dataSource(
            @Value("${DATABASE_URL:}") String databaseUrl,
            @Value("${spring.datasource.url:jdbc:postgresql://localhost:5432/sistema_activos}") String configuredUrl,
            @Value("${spring.datasource.username:sistema_app}") String username,
            @Value("${spring.datasource.password:}") String password) {
        HikariDataSource source = new HikariDataSource();
        if (!databaseUrl.isBlank()) {
            if (databaseUrl.startsWith("jdbc:")) {
                source.setJdbcUrl(databaseUrl);
            } else {
                URI uri = URI.create(databaseUrl);
                if (!"postgres".equals(uri.getScheme()) && !"postgresql".equals(uri.getScheme()))
                    throw new IllegalArgumentException("DATABASE_URL debe usar postgres:// o postgresql://.");
                String jdbcUrl = "jdbc:postgresql://" + uri.getHost()
                        + (uri.getPort() < 0 ? "" : ":" + uri.getPort())
                        + (uri.getRawPath() == null ? "" : uri.getRawPath())
                        + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
                source.setJdbcUrl(jdbcUrl);
                if (uri.getUserInfo() != null) {
                    String[] credentials = uri.getUserInfo().split(":", 2);
                    source.setUsername(credentials[0]);
                    if (credentials.length > 1) source.setPassword(credentials[1]);
                }
            }
        } else {
            source.setJdbcUrl(configuredUrl);
            source.setUsername(username);
            source.setPassword(password);
        }
        return source;
    }
}
