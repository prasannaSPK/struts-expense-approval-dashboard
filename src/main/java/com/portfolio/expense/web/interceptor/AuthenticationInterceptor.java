package com.portfolio.expense.web.interceptor;

import com.portfolio.expense.model.SessionUser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ActionInvocation;
import org.apache.struts2.interceptor.AbstractInterceptor;

import java.util.Map;

/**
 * Rejects requests without an authenticated user in the session by returning the global
 * "login" result (a redirectAction to /auth/login). Runs before params/validation so an
 * anonymous request never reaches the action.
 */
public class AuthenticationInterceptor extends AbstractInterceptor {

    private static final Logger LOG = LogManager.getLogger(AuthenticationInterceptor.class);
    public static final String LOGIN_RESULT = "login";

    @Override
    public String intercept(ActionInvocation invocation) throws Exception {
        Map<String, Object> session = invocation.getInvocationContext().getSession();
        Object user = session == null ? null : session.get(SessionUser.SESSION_KEY);
        if (!(user instanceof SessionUser)) {
            LOG.debug("Anonymous request to {} redirected to login", invocation.getProxy().getActionName());
            return LOGIN_RESULT;
        }
        return invocation.invoke();
    }
}
