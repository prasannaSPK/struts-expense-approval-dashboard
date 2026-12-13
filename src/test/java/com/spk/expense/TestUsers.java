package com.spk.expense;

import com.spk.expense.model.Role;
import com.spk.expense.model.SessionUser;

/** Shared test fixtures. */
public final class TestUsers {
    public static final SessionUser ALICE = new SessionUser(1, "alice", "Alice Johnson", Role.EMPLOYEE);
    public static final SessionUser BOB = new SessionUser(2, "bob", "Bob Martinez", Role.EMPLOYEE);
    public static final SessionUser MARIA = new SessionUser(3, "maria", "Maria Chen", Role.MANAGER);

    private TestUsers() { }
}
