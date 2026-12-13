package com.portfolio.expense.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/** Builds the HikariCP connection pool from environment configuration. */
public final class DataSourceFactory {
    private DataSourceFactory() { }

    public static HikariDataSource create(String url, String user, String password, int poolSize) {
        HikariConfig cfg = new HikariConfig();
        cfg.setPoolName("expense-pool");
        cfg.setDriverClassName("org.postgresql.Driver");
        cfg.setJdbcUrl(url);
        cfg.setUsername(user);
        cfg.setPassword(password);
        cfg.setMaximumPoolSize(poolSize);
        cfg.setMinimumIdle(Math.min(2, poolSize));
        cfg.setConnectionTimeout(10_000);
        // Fail fast on startup if the DB is unreachable, but retry for a while (docker-compose start order)
        cfg.setInitializationFailTimeout(60_000);
        return new HikariDataSource(cfg);
    }
}
