package com.portfolio.expense.model;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Aggregated numbers for a dashboard: always contains an entry for every status (zero-filled). */
public class DashboardStats {
    private final Map<ExpenseStatus, StatusSummary> byStatus = new EnumMap<>(ExpenseStatus.class);
    private final List<CategoryTotal> byCategory;

    public DashboardStats(List<StatusSummary> statusRows, List<CategoryTotal> byCategory) {
        for (ExpenseStatus s : ExpenseStatus.values()) {
            byStatus.put(s, new StatusSummary(s, 0, BigDecimal.ZERO));
        }
        for (StatusSummary row : statusRows) {
            byStatus.put(row.getStatus(), row);
        }
        this.byCategory = List.copyOf(byCategory);
    }

    public StatusSummary getPending() { return byStatus.get(ExpenseStatus.PENDING); }
    public StatusSummary getApproved() { return byStatus.get(ExpenseStatus.APPROVED); }
    public StatusSummary getRejected() { return byStatus.get(ExpenseStatus.REJECTED); }
    public List<CategoryTotal> getByCategory() { return byCategory; }

    public long getTotalCount() {
        return byStatus.values().stream().mapToLong(StatusSummary::getCount).sum();
    }

    public String getTotalAmountDisplay() {
        return Money.format(byStatus.values().stream().map(StatusSummary::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add));
    }
}
