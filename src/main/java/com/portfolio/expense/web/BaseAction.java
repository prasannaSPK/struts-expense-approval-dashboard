package com.portfolio.expense.web;

import com.portfolio.expense.model.ExpenseCategory;
import com.portfolio.expense.model.ExpenseStatus;
import com.portfolio.expense.model.SessionUser;
import org.apache.struts2.ActionSupport;
import org.apache.struts2.action.SessionAware;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Common base for all actions. Implements SessionAware so the servletConfig interceptor injects
 * the session map (no static ServletActionContext lookups -> easy to unit test).
 */
public abstract class BaseAction extends ActionSupport implements SessionAware {

    protected Map<String, Object> session;

    @Override
    public void withSession(Map<String, Object> session) {
        this.session = session;
    }

    /** Logged-in user, exposed to JSPs as "currentUser" (navbar name + role badge). */
    public SessionUser getCurrentUser() {
        return session == null ? null : (SessionUser) session.get(SessionUser.SESSION_KEY);
    }

    public List<ExpenseStatus> getStatuses() {
        return Arrays.asList(ExpenseStatus.values());
    }

    public List<ExpenseCategory> getCategories() {
        return Arrays.asList(ExpenseCategory.values());
    }

    /** Parses a request value into a status; unknown values are treated as "no filter". */
    protected static ExpenseStatus parseStatus(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return ExpenseStatus.valueOf(value.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
