package com.portfolio.expense.model;

import java.math.BigDecimal;

/** Total amount per category (drives the category bar chart). */
public class CategoryTotal {
    private final ExpenseCategory category;
    private final long count;
    private final BigDecimal total;

    public CategoryTotal(ExpenseCategory category, long count, BigDecimal total) {
        this.category = category;
        this.count = count;
        this.total = total == null ? BigDecimal.ZERO : total;
    }

    public ExpenseCategory getCategory() { return category; }
    public long getCount() { return count; }
    public BigDecimal getTotal() { return total; }
}
