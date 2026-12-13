package com.spk.expense.web.action.employee;

import com.spk.expense.config.ServiceRegistry;
import com.spk.expense.model.Expense;
import com.spk.expense.model.ExpenseFilter;
import com.spk.expense.model.PageResult;
import com.spk.expense.service.ExpenseService;
import com.spk.expense.web.BaseAction;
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
