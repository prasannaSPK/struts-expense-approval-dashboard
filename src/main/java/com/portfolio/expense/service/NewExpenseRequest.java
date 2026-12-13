package com.portfolio.expense.service;

import com.portfolio.expense.model.ExpenseCategory;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Command object passed from SubmitExpenseAction to ExpenseService. */
public record NewExpenseRequest(String title, ExpenseCategory category, BigDecimal amount,
                                LocalDate expenseDate, String description) {
}
