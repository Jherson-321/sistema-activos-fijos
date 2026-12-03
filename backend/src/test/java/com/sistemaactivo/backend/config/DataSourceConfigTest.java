package com.sistemaactivo.backend.config;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DataSourceConfigTest {
    @Test
    void convertsRenderPostgresUriAndSeparatesCredentials() {
        var dataSource = (HikariDataSource) new DataSourceConfig().dataSource(
                "postgresql://app:sample-pass@db.example:5432/sistema_activos?sslmode=require",
                "jdbc:postgresql://localhost:5432/sistema_activos", "fallback", "");

        try {
            assertEquals("jdbc:postgresql://db.example:5432/sistema_activos?sslmode=require", dataSource.getJdbcUrl());
            assertEquals("app", dataSource.getUsername());
            assertEquals("sample-pass", dataSource.getPassword());
        } finally {
            dataSource.close();
        }
    }
}
