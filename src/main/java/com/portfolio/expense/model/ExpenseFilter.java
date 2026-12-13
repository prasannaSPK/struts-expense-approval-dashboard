package com.portfolio.expense.model;

/**
 * Search criteria for expense lists. A null field means "no filter".
 * employeeId is set by the service layer (never from the request) to scope employee queries.
 */
public class ExpenseFilter {
    private Long employeeId;
    private ExpenseStatus status;
    private ExpenseCategory category;
    private String search;
    private int page = 1;
    private int pageSize = 10;

    public Long getEmployeeId() { return employeeId; }
    public ExpenseFilter employeeId(Long v) { this.employeeId = v; return this; }
    public ExpenseStatus getStatus() { return status; }
    public ExpenseFilter status(ExpenseStatus v) { this.status = v; return this; }
    public ExpenseCategory getCategory() { return category; }
    public ExpenseFilter category(ExpenseCategory v) { this.category = v; return this; }
    public String getSearch() { return search; }
    public ExpenseFilter search(String v) { this.search = (v == null || v.isBlank()) ? null : v.trim(); return this; }
    public int getPage() { return page; }
    public ExpenseFilter page(int v) { this.page = Math.max(1, v); return this; }
    public int getPageSize() { return pageSize; }
    public ExpenseFilter pageSize(int v) { this.pageSize = Math.min(100, Math.max(1, v)); return this; }
    public int getOffset() { return (page - 1) * pageSize; }
}
