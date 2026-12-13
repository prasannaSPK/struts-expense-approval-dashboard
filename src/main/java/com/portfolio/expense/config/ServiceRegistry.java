package com.portfolio.expense.config;

import com.portfolio.expense.service.AuthService;
import com.portfolio.expense.service.ExpenseService;

import javax.sql.DataSource;

/**
 * Tiny hand-rolled composition root (no DI container on purpose, to keep the Struts wiring visible).
 * Populated once by AppBootstrapListener; actions read from it in their no-arg constructors and
 * accept explicit dependencies in a second constructor for unit tests.
 */
public final class ServiceRegistry {

    private static volatile ServiceRegistry instance;

    private final DataSource dataSource;
    private final AuthService authService;
    private final ExpenseService expenseService;

    public ServiceRegistry(DataSource dataSource, AuthService authService, ExpenseService expenseService) {
        this.dataSource = dataSource;
        this.authService = authService;
        this.expenseService = expenseService;
    }

    public static void install(ServiceRegistry registry) { instance = registry; }

    public static ServiceRegistry get() {
        ServiceRegistry r = instance;
        if (r == null) {
            throw new IllegalStateException("ServiceRegistry not initialised - is AppBootstrapListener registered?");
        }
        return r;
    }

    public DataSource dataSource() { return dataSource; }
    public AuthService authService() { return authService; }
    public ExpenseService expenseService() { return expenseService; }
}
