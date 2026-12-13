package com.portfolio.expense.web.interceptor;

import com.portfolio.expense.model.Role;
import com.portfolio.expense.model.SessionUser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ActionInvocation;
import org.apache.struts2.interceptor.AbstractInterceptor;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Role-based access control at the namespace level. Configured per stack in struts.xml, e.g.
 * <pre>&lt;interceptor-ref name="role"&gt;&lt;param name="allowedRoles"&gt;MANAGER&lt;/param&gt;&lt;/interceptor-ref&gt;</pre>
 * Returns the global "forbidden" result (HTTP 403 page) when the role does not match.
 * Must be placed after AuthenticationInterceptor.
 */
public class RoleInterceptor extends AbstractInterceptor {

    private static final Logger LOG = LogManager.getLogger(RoleInterceptor.class);
    public static final String FORBIDDEN_RESULT = "forbidden";

    private Set<Role> allowedRoles = EnumSet.noneOf(Role.class);

    /** Comma-separated list of roles, injected from the &lt;param&gt; in struts.xml. */
    public void setAllowedRoles(String roles) {
        this.allowedRoles = Arrays.stream(roles.split(","))
                .map(String::trim).filter(s -> !s.isEmpty())
                .map(Role::valueOf)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Role.class)));
    }

    public Set<Role> getAllowedRoles() { return allowedRoles; }

    @Override
    public String intercept(ActionInvocation invocation) throws Exception {
        Object user = invocation.getInvocationContext().getSession().get(SessionUser.SESSION_KEY);
        if (user instanceof SessionUser su && allowedRoles.contains(su.getRole())) {
            return invocation.invoke();
        }
        LOG.warn("Access denied: user={} action={} requiredRoles={}",
                user instanceof SessionUser su ? su.getUsername() : "anonymous",
                invocation.getProxy().getActionName(), allowedRoles);
        return FORBIDDEN_RESULT;
    }
}
