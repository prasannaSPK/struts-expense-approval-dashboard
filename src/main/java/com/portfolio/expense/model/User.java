package com.portfolio.expense.model;

/** Persistent user row (includes the BCrypt hash; never put this object in the session). */
public class User {
    private long id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private Role role;

    public User() { }

    public User(long id, String username, String passwordHash, String fullName, String email, Role role) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
}
