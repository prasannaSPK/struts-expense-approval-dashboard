package com.portfolio.expense.service;

import com.portfolio.expense.dao.ExpenseDao;
import com.portfolio.expense.model.DashboardStats;
import com.portfolio.expense.model.Expense;
import com.portfolio.expense.model.ExpenseFilter;
import com.portfolio.expense.model.ExpenseStatus;
import com.portfolio.expense.model.PageResult;
import com.portfolio.expense.model.Role;
import com.portfolio.expense.model.SessionUser;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * All business rules live here (not in actions, not in JSPs):
 * ownership checks, role checks, the "review only once" rule and the "reject needs a comment" rule.
 */
public class ExpenseService {

    private final ExpenseDao expenseDao;
    private final Clock clock;

    public ExpenseService(ExpenseDao expenseDao, Clock clock) {
        this.expenseDao = expenseDao;
        this.clock = clock;
    }

    // ------------------------------------------------------------------ employee use cases

    public long submit(SessionUser employee, NewExpenseRequest req) {
        requireRole(employee, Role.EMPLOYEE);
        if (req.title() == null || req.title().isBlank() || req.category() == null
                || req.amount() == null || req.expenseDate() == null) {
            throw new BusinessRuleException("Title, category, amount and date are required.");
        }
        Map<String, String> violations = ExpensePolicy.check(req.category(), req.amount(), req.expenseDate(), today());
        if (!violations.isEmpty()) {
            throw new BusinessRuleException(String.join(" ", violations.values()));
        }
        Expense e = new Expense();
        e.setEmployeeId(employee.getId());
        e.setTitle(req.title().trim());
        e.setCategory(req.category());
        e.setAmount(req.amount());
        e.setExpenseDate(req.expenseDate());
        e.setDescription(req.description() == null || req.description().isBlank() ? null : req.description().trim());
        return expenseDao.insert(e);
    }

    public DashboardStats employeeDashboard(SessionUser employee) {
        requireRole(employee, Role.EMPLOYEE);
        return new DashboardStats(expenseDao.summarizeByStatus(employee.getId()),
                expenseDao.summarizeByCategory(employee.getId()));
    }

    /** The employeeId filter is forced from the session user, never taken from the request. */
    public PageResult<Expense> listForEmployee(SessionUser employee, ExpenseFilter filter) {
        requireRole(employee, Role.EMPLOYEE);
        filter.employeeId(employee.getId());
        return page(filter);
    }

    public Expense getForEmployee(SessionUser employee, long expenseId) {
        requireRole(employee, Role.EMPLOYEE);
        Expense expense = load(expenseId);
        if (expense.getEmployeeId() != employee.getId()) {
            // Ownership check: changing ?id= in the URL must not leak other people's data.
            throw new AccessDeniedException("Expense " + expenseId + " does not belong to user " + employee.getUsername());
        }
        return expense;
    }

    // ------------------------------------------------------------------ manager use cases

    public DashboardStats teamDashboard(SessionUser manager) {
        requireRole(manager, Role.MANAGER);
        return new DashboardStats(expenseDao.summarizeByStatus(null), expenseDao.summarizeByCategory(null));
    }

    public PageResult<Expense> listAll(SessionUser manager, ExpenseFilter filter) {
        requireRole(manager, Role.MANAGER);
        filter.employeeId(null);
        return page(filter);
    }

    public List<Expense> recentPending(SessionUser manager, int limit) {
        requireRole(manager, Role.MANAGER);
        return expenseDao.find(new ExpenseFilter().status(ExpenseStatus.PENDING).pageSize(limit));
    }

    public Expense getForManager(SessionUser manager, long expenseId) {
        requireRole(manager, Role.MANAGER);
        return load(expenseId);
    }

    public void approve(SessionUser manager, long expenseId, String comment) {
        review(manager, expenseId, ExpenseStatus.APPROVED, comment);
    }

    public void reject(SessionUser manager, long expenseId, String comment) {
        if (comment == null || comment.isBlank()) {
            throw new BusinessRuleException("A comment is required when rejecting an expense.");
        }
        review(manager, expenseId, ExpenseStatus.REJECTED, comment);
    }

    private void review(SessionUser manager, long expenseId, ExpenseStatus decision, String comment) {
        requireRole(manager, Role.MANAGER);
        String normalized = comment == null || comment.isBlank() ? null : comment.trim();
        if (normalized != null && normalized.length() > ExpensePolicy.MAX_COMMENT_LENGTH) {
            throw new BusinessRuleException("Comment must be at most " + ExpensePolicy.MAX_COMMENT_LENGTH + " characters.");
        }
        Expense current = load(expenseId);
        if (!current.isPending()) {
            throw alreadyReviewed(current);
        }
        // Conditional UPDATE ... WHERE status = 'PENDING' closes the race between the check above
        // and the write (two managers clicking at the same time, or a replayed request).
        if (!expenseDao.review(expenseId, decision, manager.getId(), normalized)) {
            throw alreadyReviewed(load(expenseId));
        }
    }

    private BusinessRuleException alreadyReviewed(Expense e) {
        String who = e.getReviewedByName() != null ? " by " + e.getReviewedByName() : "";
        return new BusinessRuleException("This expense was already " + e.getStatusLabel().toLowerCase()
                + who + ". A reviewed expense cannot be reviewed again.");
    }

    // ------------------------------------------------------------------ helpers

    private PageResult<Expense> page(ExpenseFilter filter) {
        long total = expenseDao.count(filter);
        int lastPage = (int) Math.max(1, (total + filter.getPageSize() - 1) / filter.getPageSize());
        if (filter.getPage() > lastPage) {
            filter.page(lastPage);
        }
        return new PageResult<>(expenseDao.find(filter), total, filter.getPage(), filter.getPageSize());
    }

    private Expense load(long id) {
        return expenseDao.findById(id).orElseThrow(() -> new NotFoundException("Expense " + id + " not found"));
    }

    private static void requireRole(SessionUser user, Role role) {
        if (user == null || user.getRole() != role) {
            throw new AccessDeniedException("Role " + role + " required");
        }
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }
}
