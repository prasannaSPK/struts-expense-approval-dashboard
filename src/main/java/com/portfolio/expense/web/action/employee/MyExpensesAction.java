package com.portfolio.expense.web.action.employee;

import com.portfolio.expense.config.ServiceRegistry;
import com.portfolio.expense.model.Expense;
import com.portfolio.expense.model.ExpenseFilter;
import com.portfolio.expense.model.PageResult;
import com.portfolio.expense.service.ExpenseService;
import com.portfolio.expense.web.BaseAction;
import org.apache.struts2.interceptor.parameter.StrutsParameter;

/** GET /employee/expenses?status=PENDING&page=2 - only ever lists the caller's own expenses. */
public class MyExpensesAction extends BaseAction {

    private final ExpenseService expenseService;
    private String status;
    private int page = 1;
    private PageResult<Expense> result;

    public MyExpensesAction() { this(ServiceRegistry.get().expenseService()); }

    public MyExpensesAction(ExpenseService expenseService) { this.expenseService = expenseService; }

    @Override
    public String execute() {
        ExpenseFilter filter = new ExpenseFilter().status(parseStatus(status)).page(page).pageSize(10);
        result = expenseService.listForEmployee(getCurrentUser(), filter);
        return SUCCESS;
    }

    public String getStatus() { return status; }

    @StrutsParameter
    public void setStatus(String status) { this.status = status; }

    public int getPage() { return page; }

    @StrutsParameter
    public void setPage(int page) { this.page = page; }

    public PageResult<Expense> getResult() { return result; }
}
