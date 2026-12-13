package com.portfolio.expense.model;

import java.math.BigDecimal;

/** Count and total amount for one status (drives KPI cards and the status chart). */
public class StatusSummary {
    private final ExpenseStatus status;
    private final long count;
    private final BigDecimal total;

    public StatusSummary(ExpenseStatus status, long count, BigDecimal total) {
        this.status = status;
        this.count = count;
        this.total = total == null ? BigDecimal.ZERO : total;
    }

    public ExpenseStatus getStatus() { return status; }
    public long getCount() { return count; }
    public BigDecimal getTotal() { return total; }
    public String getTotalDisplay() { return Money.format(total); }
}
