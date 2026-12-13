package com.portfolio.expense.web.action.employee;

import com.portfolio.expense.config.ServiceRegistry;
import com.portfolio.expense.model.Expense;
import com.portfolio.expense.service.ExpenseService;
import com.portfolio.expense.web.BaseAction;
import org.apache.struts2.interceptor.parameter.StrutsParameter;

/**
 * GET /employee/expense?id=42. The service throws AccessDeniedException if the expense belongs to
 * someone else; struts.xml maps that exception to the 403 page (global-exception-mappings).
 */
public class EmployeeExpenseDetailAction extends BaseAction {

    private final ExpenseService expenseService;
    private long id;
    private Expense expense;

    public EmployeeExpenseDetailAction() { this(ServiceRegistry.get().expenseService()); }

    public EmployeeExpenseDetailAction(ExpenseService expenseService) { this.expenseService = expenseService; }

    @Override
    public String execute() {
        expense = expenseService.getForEmployee(getCurrentUser(), id);
        return SUCCESS;
    }

    public long getId() { return id; }
    @StrutsParameter public void setId(long id) { this.id = id; }

    public Expense getExpense() { return expense; }
}
