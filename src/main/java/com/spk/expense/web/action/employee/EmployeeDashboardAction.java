package com.spk.expense.web.action.employee;

import com.spk.expense.config.ServiceRegistry;
import com.spk.expense.model.DashboardStats;
import com.spk.expense.model.Expense;
import com.spk.expense.model.ExpenseFilter;
import com.spk.expense.service.ExpenseService;
import com.spk.expense.web.BaseAction;

import java.util.List;

/** GET /employee/dashboard - the employee's own KPIs and most recent claims. */
public class EmployeeDashboardAction extends BaseAction {

    private final ExpenseService expenseService;
    private DashboardStats stats;
    private List<Expense> recent;

    public EmployeeDashboardAction() { this(ServiceRegistry.get().expenseService()); }

    public EmployeeDashboardAction(ExpenseService expenseService) { this.expenseService = expenseService; }

    @Override
    public String execute() {
        stats = expenseService.employeeDashboard(getCurrentUser());
        recent = expenseService.listForEmployee(getCurrentUser(), new ExpenseFilter().pageSize(5)).getItems();
        return SUCCESS;
    }

    public DashboardStats getStats() { return stats; }
    public List<Expense> getRecent() { return recent; }
    public boolean isRecentEmpty() { return recent == null || recent.isEmpty(); }
}
