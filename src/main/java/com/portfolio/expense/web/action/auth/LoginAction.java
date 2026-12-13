package com.portfolio.expense.web.action.auth;

import com.portfolio.expense.config.ServiceRegistry;
import com.portfolio.expense.model.SessionUser;
import com.portfolio.expense.service.AuthService;
import com.portfolio.expense.web.BaseAction;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.dispatcher.SessionMap;
import org.apache.struts2.interceptor.httpmethod.HttpPost;
import org.apache.struts2.interceptor.parameter.StrutsParameter;

import java.util.Optional;

/**
 * Login form (input) and credential check (execute).
 * Required-field checks come from LoginAction-validation.xml; the credential check is in execute().
 */
public class LoginAction extends BaseAction {

    private static final Logger LOG = LogManager.getLogger(LoginAction.class);

    private final AuthService authService;
    private String username;
    private String password;
    private boolean loggedOut;

    public LoginAction() {
        this(ServiceRegistry.get().authService());
    }

    public LoginAction(AuthService authService) {
        this.authService = authService;
    }

    /** GET /auth/login - shows the form, or skips it if already logged in. */
    @Override
    public String input() {
        SessionUser user = getCurrentUser();
        if (user != null) {
            return user.isManager() ? "manager" : "employee";
        }
        return INPUT;
    }

    /** POST /auth/authenticate */
    @Override
    @HttpPost
    public String execute() {
        Optional<SessionUser> user = authService.authenticate(username, password);
        if (user.isEmpty()) {
            LOG.info("Failed login for username={}", username);
            addActionError(getText("login.failed"));
            password = null;
            return INPUT;
        }
        // Prevent session fixation: discard the pre-login session and start a fresh one.
        if (session instanceof SessionMap sm) {
            sm.invalidate();
        }
        session.put(SessionUser.SESSION_KEY, user.get());
        LOG.info("User {} logged in as {}", user.get().getUsername(), user.get().getRole());
        return user.get().isManager() ? "manager" : "employee";
    }

    public String getUsername() { return username; }

    public boolean isLoggedOut() { return loggedOut; }

    @StrutsParameter
    public void setLoggedOut(boolean loggedOut) { this.loggedOut = loggedOut; }

    @StrutsParameter
    public void setUsername(String username) { this.username = username; }

    /** Needed by the requiredstring validator; s:password never renders it back (showPassword=false). */
    public String getPassword() { return password; }

    @StrutsParameter
    public void setPassword(String password) { this.password = password; }
}
