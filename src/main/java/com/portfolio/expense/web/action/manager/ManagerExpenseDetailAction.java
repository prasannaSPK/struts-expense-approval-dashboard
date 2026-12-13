package com.portfolio.expense.web.action.manager;

import com.portfolio.expense.config.ServiceRegistry;
import com.portfolio.expense.model.Expense;
import com.portfolio.expense.service.ExpenseService;
import com.portfolio.expense.web.BaseAction;
import org.apache.struts2.interceptor.parameter.StrutsParameter;

/** GET /manager/expense?id=42 - detail + audit trail + approve/reject form (when pending). */
public class ManagerExpenseDetailAction extends BaseAction {

    private final ExpenseService expenseService;
    private long id;
    private Expense expense;

    public ManagerExpenseDetailAction() { this(ServiceRegistry.get().expenseService()); }

    public ManagerExpenseDetailAction(ExpenseService expenseService) { this.expenseService = expenseService; }

    @Override
    public String execute() {
        expense = expenseService.getForManager(getCurrentUser(), id);
        return SUCCESS;
    }

    public long getId() { return id; }
    @StrutsParameter public void setId(long id) { this.id = id; }

    public Expense getExpense() { return expense; }
}
