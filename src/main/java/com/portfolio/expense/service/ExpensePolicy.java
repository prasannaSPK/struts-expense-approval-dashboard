package com.portfolio.expense.service;

import com.portfolio.expense.model.ExpenseCategory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Company expense policy, shared by the Struts action (to show field errors) and the service
 * (to enforce the rules even if a caller bypasses the web layer).
 */
public final class ExpensePolicy {

    /** Claims older than this are rejected at submission time. */
    public static final int MAX_AGE_DAYS = 90;
    public static final int MAX_COMMENT_LENGTH = 500;

    private ExpensePolicy() { }

    /** Returns field name -> message for every violated rule (empty map = valid). */
    public static Map<String, String> check(ExpenseCategory category, BigDecimal amount, LocalDate expenseDate, LocalDate today) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (amount != null) {
            if (amount.signum() <= 0) {
                errors.put("amount", "Amount must be greater than $0.00.");
            } else if (amount.scale() > 2 && amount.stripTrailingZeros().scale() > 2) {
                errors.put("amount", "Amount can have at most 2 decimal places.");
            } else if (amount.compareTo(ExpenseCategory.MAX_CLAIM) > 0) {
                errors.put("amount", "A single claim cannot exceed $10,000.00.");
            } else if (category != null && amount.compareTo(category.getLimit()) > 0) {
                errors.put("amount", "Amount exceeds the " + category.getLabel() + " policy limit of $"
                        + category.getLimit().toPlainString() + ".");
            }
        }
        if (expenseDate != null) {
            if (expenseDate.isAfter(today)) {
                errors.put("expenseDate", "Expense date cannot be in the future.");
            } else if (expenseDate.isBefore(today.minusDays(MAX_AGE_DAYS))) {
                errors.put("expenseDate", "Expenses older than " + MAX_AGE_DAYS + " days cannot be submitted.");
            }
        }
        return errors;
    }
}
