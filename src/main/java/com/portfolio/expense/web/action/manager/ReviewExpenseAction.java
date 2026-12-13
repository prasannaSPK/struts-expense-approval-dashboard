package com.portfolio.expense.web.action.manager;

import com.portfolio.expense.config.ServiceRegistry;
import com.portfolio.expense.model.Expense;
import com.portfolio.expense.service.BusinessRuleException;
import com.portfolio.expense.service.ExpensePolicy;
import com.portfolio.expense.service.ExpenseService;
import com.portfolio.expense.web.BaseAction;
import org.apache.struts2.interceptor.httpmethod.HttpPost;
import org.apache.struts2.interceptor.parameter.StrutsParameter;

/**
 * POST /manager/approve and POST /manager/reject (two action mappings, one class, method="approve|reject").
 * <ul>
 *   <li>{@code @HttpPost}: the httpMethod interceptor rejects GET/PUT/etc. with 400.</li>
 *   <li>The token interceptor (configured in struts.xml) rejects replayed/double-clicked forms.</li>
 *   <li>{@link #validateReject()} is called automatically by the validation interceptor only for
 *       the reject method (Struts "validate{MethodName}" convention).</li>
 * </ul>
 * Success redirects to the detail page (Post-Redirect-Get; the "store" interceptor carries the flash
 * message across the redirect). Errors re-render the detail page directly with field/action errors.
 */
@HttpPost
public class ReviewExpenseAction extends BaseAction {

    private final ExpenseService expenseService;
    private long id;
    private String comment;
    private Expense expense;

    public ReviewExpenseAction() { this(ServiceRegistry.get().expenseService()); }

    public ReviewExpenseAction(ExpenseService expenseService) { this.expenseService = expenseService; }

    /**
     * Runs for both methods. Loads the expense first (so the "input" page can re-render it, and so an
     * unknown id becomes a 404 via the exception mapping), then checks the comment length.
     */
    @Override
    public void validate() {
        expense = expenseService.getForManager(getCurrentUser(), id);
        if (comment != null && comment.trim().length() > ExpensePolicy.MAX_COMMENT_LENGTH) {
            addFieldError("comment", getText("review.comment.tooLong"));
        }
    }

    /** Only runs for method="reject". */
    public void validateReject() {
        if (comment == null || comment.isBlank()) {
            addFieldError("comment", getText("review.comment.required"));
        }
    }

    public String approve() {
        try {
            expenseService.approve(getCurrentUser(), id, comment);
            addActionMessage(getText("review.approved", new String[]{String.valueOf(id)}));
            return SUCCESS;
        } catch (BusinessRuleException e) {
            addActionError(e.getMessage());
            expense = expenseService.getForManager(getCurrentUser(), id); // show the current (reviewed) state
            return INPUT;
        }
    }

    public String reject() {
        try {
            expenseService.reject(getCurrentUser(), id, comment);
            addActionMessage(getText("review.rejected", new String[]{String.valueOf(id)}));
            return SUCCESS;
        } catch (BusinessRuleException e) {
            addActionError(e.getMessage());
            expense = expenseService.getForManager(getCurrentUser(), id); // show the current (reviewed) state
            return INPUT;
        }
    }

    public long getId() { return id; }
    @StrutsParameter public void setId(long id) { this.id = id; }

    public Expense getExpense() { return expense; }

    public String getComment() { return comment; }
    @StrutsParameter public void setComment(String comment) { this.comment = comment; }
}
