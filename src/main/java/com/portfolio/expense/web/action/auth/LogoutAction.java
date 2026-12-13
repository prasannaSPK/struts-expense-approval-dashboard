package com.portfolio.expense.web.action.auth;

import com.portfolio.expense.web.BaseAction;
import org.apache.struts2.dispatcher.SessionMap;
import org.apache.struts2.interceptor.httpmethod.HttpPost;

/** POST-only logout (a GET logout link could be triggered cross-site). */
@HttpPost
public class LogoutAction extends BaseAction {

    @Override
    public String execute() {
        if (session instanceof SessionMap sm) {
            sm.invalidate();
        }
        return SUCCESS;
    }
}
