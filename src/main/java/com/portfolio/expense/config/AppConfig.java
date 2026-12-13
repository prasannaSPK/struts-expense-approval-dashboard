package com.portfolio.expense.config;

/**
 * Reads configuration from environment variables (12-factor style), with JVM system properties
 * as a fallback for local runs. No secrets are hard-coded or committed.
 */
public final class AppConfig {
    private AppConfig() { }

    public static String get(String key, String defaultValue) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            value = System.getProperty(key);
        }
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    public static String dbUrl() { return get("DB_URL", "jdbc:postgresql://localhost:5432/expense_db"); }
    public static String dbUser() { return get("DB_USER", "expense"); }
    public static String dbPassword() { return get("DB_PASSWORD", ""); }
    public static int dbPoolSize() { return Integer.parseInt(get("DB_POOL_SIZE", "10")); }
    public static boolean runMigrations() { return Boolean.parseBoolean(get("DB_MIGRATE", "true")); }
    public static boolean strutsDevMode() { return Boolean.parseBoolean(get("STRUTS_DEV_MODE", "false")); }
}
