package com.portfolio.expense.model;

/** Lifecycle of an expense: PENDING -> APPROVED | REJECTED (terminal). */
public enum ExpenseStatus {
    PENDING("Pending", "warning"),
    APPROVED("Approved", "success"),
    REJECTED("Rejected", "danger");

    private final String label;
    private final String badgeClass;

    ExpenseStatus(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() { return label; }

    /** Bootstrap contextual colour used for status badges. */
    public String getBadgeClass() { return badgeClass; }

    public String getName() { return name(); }
}
