package com.portfolio.expense.web.action.ops;

import com.portfolio.expense.model.SessionUser;
import com.portfolio.expense.web.BaseAction;

/** "/" - routes the user to the right place based on session + role. */
public class HomeAction extends BaseAction {
    @Override
    public String execute() {
        SessionUser user = getCurrentUser();
        if (user == null) {
            return LOGIN;
        }
        return user.isManager() ? "manager" : "employee";
    }
}
