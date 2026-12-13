package com.portfolio.expense.model;

import java.io.Serializable;

/**
 * Minimal, serializable identity stored in the HTTP session after login.
 * Deliberately excludes the password hash.
 */
public final class SessionUser implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Session attribute key shared by LoginAction and the interceptors. */
    public static final String SESSION_KEY = "authUser";

    private final long id;
    private final String username;
    private final String fullName;
    private final Role role;

    public SessionUser(long id, String username, String fullName, Role role) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
    }

    public static SessionUser from(User user) {
        return new SessionUser(user.getId(), user.getUsername(), user.getFullName(), user.getRole());
    }

    public long getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
    public String getRoleName() { return role.name(); }
    public boolean isManager() { return role == Role.MANAGER; }
}
