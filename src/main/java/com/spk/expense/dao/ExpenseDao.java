package com.spk.expense.dao;

import com.spk.expense.model.CategoryTotal;
import com.spk.expense.model.Expense;
import com.spk.expense.model.ExpenseFilter;
import com.spk.expense.model.ExpenseStatus;
import com.spk.expense.model.StatusSummary;

import java.util.List;
import java.util.Optional;

public interface ExpenseDao {

    /** Inserts a new PENDING expense and returns its generated id. */
    long insert(Expense expense);

    Optional<Expense> findById(long id);

    List<Expense> find(ExpenseFilter filter);

    long count(ExpenseFilter filter);

    /** Status counts/totals; employeeId == null means whole team. */
    List<StatusSummary> summarizeByStatus(Long employeeId);

    /** Category totals; employeeId == null means whole team. */
    List<CategoryTotal> summarizeByCategory(Long employeeId);

    /**
     * Conditional update: only transitions an expense that is still PENDING.
     * Returns false if no row changed (already reviewed by someone else / does not exist).
     * This makes the "review once" rule safe under concurrent requests without explicit locks.
     */
    boolean review(long expenseId, ExpenseStatus newStatus, long reviewerId, String comment);
}
