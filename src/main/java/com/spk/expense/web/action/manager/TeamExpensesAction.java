package com.spk.expense.web.action.manager;

import com.spk.expense.config.ServiceRegistry;
import com.spk.expense.model.Expense;
import com.spk.expense.model.ExpenseCategory;
import com.spk.expense.model.ExpenseFilter;
import com.spk.expense.model.PageResult;
import com.spk.expense.service.ExpenseService;
import com.spk.expense.web.BaseAction;
import org.apache.struts2.interceptor.parameter.StrutsParameter;

/** GET /manager/expenses?status=&category=&q=&page= - filterable, paginated team list. */
public class TeamExpensesAction extends BaseAction {

    private final ExpenseService expenseService;
    private String status;
    private String category;
    private String q;
    private int page = 1;
    private PageResult<Expense> result;

    public TeamExpensesAction() { this(ServiceRegistry.get().expenseService()); }

    public TeamExpensesAction(ExpenseService expenseService) { this.expenseService = expenseService; }

    @Override
    public String execute() {
        ExpenseFilter filter = new ExpenseFilter()
                .status(parseStatus(status))
                .category(ExpenseCategory.fromString(category))
                .search(q != null && q.length() > 100 ? q.substring(0, 100) : q)
                .page(page).pageSize(10);
        result = expenseService.listAll(getCurrentUser(), filter);
        return SUCCESS;
    }

    public String getStatus() { return status; }
    @StrutsParameter public void setStatus(String status) { this.status = status; }

    public String getCategory() { return category; }
    @StrutsParameter public void setCategory(String category) { this.category = category; }

    public String getQ() { return q; }
    @StrutsParameter public void setQ(String q) { this.q = q; }

    public int getPage() { return page; }
    @StrutsParameter public void setPage(int page) { this.page = page; }

    public PageResult<Expense> getResult() { return result; }
}
