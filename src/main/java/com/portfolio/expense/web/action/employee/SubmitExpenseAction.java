package com.portfolio.expense.web.action.employee;

import com.portfolio.expense.config.ServiceRegistry;
import com.portfolio.expense.model.ExpenseCategory;
import com.portfolio.expense.service.BusinessRuleException;
import com.portfolio.expense.service.ExpensePolicy;
import com.portfolio.expense.service.ExpenseService;
import com.portfolio.expense.service.NewExpenseRequest;
import com.portfolio.expense.web.BaseAction;
import org.apache.struts2.interceptor.httpmethod.HttpGetOrPost;
import org.apache.struts2.interceptor.httpmethod.HttpPost;
import org.apache.struts2.interceptor.parameter.StrutsParameter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * Submit-expense form. Two-layer validation:
 * <ol>
 *   <li>Declarative: SubmitExpenseAction-validation.xml (required fields, lengths, formats).</li>
 *   <li>Programmatic: {@link #validate()} for cross-field / business rules
 *       (amount vs category limit, date not in the future, max age).</li>
 * </ol>
 * The validation + workflow interceptors run both and return INPUT on any error, re-rendering the
 * form with field errors - execute() only runs on valid input.
 * Uses plain action properties (not ModelDriven): each bindable field is explicitly allowlisted
 * with {@code @StrutsParameter}, which avoids mass-assignment of e.g. status or employeeId.
 */
public class SubmitExpenseAction extends BaseAction {

    private final ExpenseService expenseService;

    private String title;
    private String category;
    private BigDecimal amount;
    private String expenseDate;
    private String description;

    public SubmitExpenseAction() { this(ServiceRegistry.get().expenseService()); }

    public SubmitExpenseAction(ExpenseService expenseService) { this.expenseService = expenseService; }

    /** GET /employee/expense-new - blank form (validation is skipped for the "input" method). */
    @Override
    @HttpGetOrPost
    public String input() {
        if (expenseDate == null) {
            expenseDate = expenseService.today().toString();
        }
        return INPUT;
    }

    /** Cross-field rules; runs after XML validators, before execute(). */
    @Override
    public void validate() {
        ExpenseCategory cat = null;
        if (category != null && !category.isBlank()) {
            cat = ExpenseCategory.fromString(category);
            if (cat == null) {
                addFieldError("category", getText("expense.category.invalid"));
            }
        }
        if (amount == null && !hasFieldErrors("amount")) {
            // Not in the XML file: a non-numeric value already produced a conversion error for this field.
            addFieldError("amount", getText("expense.amount.required"));
        }
        LocalDate date = parseDate();
        if (date == null && expenseDate != null && !expenseDate.isBlank() && !hasFieldErrors("expenseDate")) {
            addFieldError("expenseDate", getText("expense.date.invalid"));
        }
        Map<String, String> violations = ExpensePolicy.check(cat, amount, date, expenseService.today());
        violations.forEach((field, msg) -> {
            if (!hasFieldErrors(field)) {
                addFieldError(field, msg);
            }
        });
    }

    /** POST /employee/expense-submit */
    @Override
    @HttpPost
    public String execute() {
        try {
            long id = expenseService.submit(getCurrentUser(), new NewExpenseRequest(
                    title, ExpenseCategory.fromString(category), amount, parseDate(), description));
            addActionMessage(getText("expense.submitted", new String[]{String.valueOf(id)}));
            return SUCCESS;
        } catch (BusinessRuleException e) {
            addActionError(e.getMessage());
            return INPUT;
        }
    }

    private boolean hasFieldErrors(String field) {
        return getFieldErrors().containsKey(field);
    }

    private LocalDate parseDate() {
        if (expenseDate == null || expenseDate.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(expenseDate.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public String getToday() { return expenseService.today().toString(); }

    public String getTitle() { return title; }
    @StrutsParameter public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    @StrutsParameter public void setCategory(String category) { this.category = category; }

    public BigDecimal getAmount() { return amount; }
    @StrutsParameter public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getExpenseDate() { return expenseDate; }
    @StrutsParameter public void setExpenseDate(String expenseDate) { this.expenseDate = expenseDate; }

    public String getDescription() { return description; }
    @StrutsParameter public void setDescription(String description) { this.description = description; }
}
