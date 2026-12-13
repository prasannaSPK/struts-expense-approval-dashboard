package com.portfolio.expense.model;

import java.math.BigDecimal;

/**
 * Expense categories with a per-claim policy limit (USD).
 * The limit is used by SubmitExpenseAction#validate() for a cross-field rule (amount vs category).
 */
public enum ExpenseCategory {
    TRAVEL("Travel", new BigDecimal("5000.00")),
    LODGING("Lodging", new BigDecimal("3000.00")),
    MEALS("Meals & Entertainment", new BigDecimal("250.00")),
    OFFICE_SUPPLIES("Office Supplies", new BigDecimal("500.00")),
    SOFTWARE("Software & Subscriptions", new BigDecimal("2000.00")),
    TRAINING("Training & Certifications", new BigDecimal("4000.00")),
    OTHER("Other", new BigDecimal("1000.00"));

    /** Absolute ceiling for any single claim, regardless of category. */
    public static final BigDecimal MAX_CLAIM = new BigDecimal("10000.00");

    private final String label;
    private final BigDecimal limit;

    ExpenseCategory(String label, BigDecimal limit) {
        this.label = label;
        this.limit = limit;
    }

    public String getLabel() { return label; }
    public BigDecimal getLimit() { return limit; }
    public String getName() { return name(); }

    /** Lenient lookup used when binding request values; returns null for unknown input. */
    public static ExpenseCategory fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return valueOf(value.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
