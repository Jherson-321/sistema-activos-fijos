package com.sistemaactivo.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;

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
            String jdbcUrl = databaseUrl.startsWith("jdbc:") ? databaseUrl : "jdbc:" + databaseUrl;
            source.setJdbcUrl(jdbcUrl);
        } else {
            source.setJdbcUrl(configuredUrl);
            source.setUsername(username);
            source.setPassword(password);
        }
        return source;
    }
}
