package com.portfolio.expense.config;

import com.portfolio.expense.dao.JdbcExpenseDao;
import com.portfolio.expense.dao.JdbcUserDao;
import com.portfolio.expense.service.AuthService;
import com.portfolio.expense.service.ExpenseService;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.flywaydb.core.Flyway;

import java.time.Clock;

/** Creates the connection pool, runs Flyway migrations and wires services at startup. */
@WebListener
public class AppBootstrapListener implements ServletContextListener {

    private static final Logger LOG = LogManager.getLogger(AppBootstrapListener.class);
    private HikariDataSource dataSource;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        LOG.info("Starting Expense Approval Dashboard; DB_URL={}", AppConfig.dbUrl());
        dataSource = DataSourceFactory.create(AppConfig.dbUrl(), AppConfig.dbUser(), AppConfig.dbPassword(), AppConfig.dbPoolSize());

        if (AppConfig.runMigrations()) {
            var result = Flyway.configure().dataSource(dataSource).locations("classpath:db/migration").load().migrate();
            LOG.info("Flyway applied {} migration(s)", result.migrationsExecuted);
        }

        ServiceRegistry.install(new ServiceRegistry(
                dataSource,
                new AuthService(new JdbcUserDao(dataSource)),
                new ExpenseService(new JdbcExpenseDao(dataSource), Clock.systemUTC())));
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (dataSource != null) {
            dataSource.close();
        }
    }
}
