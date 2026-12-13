package com.spk.expense.service;

import com.spk.expense.model.ExpenseCategory;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Command object passed from SubmitExpenseAction to ExpenseService. */
public record NewExpenseRequest(String title, ExpenseCategory category, BigDecimal amount,
                                LocalDate expenseDate, String description) {
}
