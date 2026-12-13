package com.portfolio.expense.web.interceptor;

import com.portfolio.expense.TestUsers;
import com.portfolio.expense.model.Role;
import com.portfolio.expense.model.SessionUser;
import org.apache.struts2.ActionContext;
import org.apache.struts2.ActionInvocation;
import org.apache.struts2.ActionProxy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pure unit tests for the custom interceptors (Mockito ActionInvocation, no container). */
class SecurityInterceptorsTest {

    private final Map<String, Object> session = new HashMap<>();
    private ActionInvocation invocation;

    @BeforeEach
    void setUp() throws Exception {
        invocation = mock(ActionInvocation.class);
        ActionProxy proxy = mock(ActionProxy.class);
        when(proxy.getActionName()).thenReturn("dashboard");
        when(invocation.getProxy()).thenReturn(proxy);
        when(invocation.getInvocationContext()).thenReturn(ActionContext.of().withSession(session));
        when(invocation.invoke()).thenReturn("success");
    }

    @AfterEach
    void tearDown() {
        ActionContext.clear();
    }

    private void login(SessionUser user) {
        session.put(SessionUser.SESSION_KEY, user);
    }

    @Test
    void anonymousUserIsSentToLogin() throws Exception {
        String result = new AuthenticationInterceptor().intercept(invocation);

        assertThat(result).isEqualTo("login");
        verify(invocation, never()).invoke();
    }

    @Test
    void authenticatedUserProceeds() throws Exception {
        login(TestUsers.ALICE);
        assertThat(new AuthenticationInterceptor().intercept(invocation)).isEqualTo("success");
    }

    @Test
    void roleInterceptorParsesParam() {
        RoleInterceptor role = new RoleInterceptor();
        role.setAllowedRoles(" MANAGER , EMPLOYEE ");
        assertThat(role.getAllowedRoles()).containsExactlyInAnyOrder(Role.MANAGER, Role.EMPLOYEE);
    }

    @Test
    void employeeIsForbiddenFromManagerArea() throws Exception {
        login(TestUsers.ALICE);
        RoleInterceptor role = new RoleInterceptor();
        role.setAllowedRoles("MANAGER");

        assertThat(role.intercept(invocation)).isEqualTo("forbidden");
        verify(invocation, never()).invoke();
    }

    @Test
    void managerIsAllowedIntoManagerArea() throws Exception {
        login(TestUsers.MARIA);
        RoleInterceptor role = new RoleInterceptor();
        role.setAllowedRoles("MANAGER");

        assertThat(role.intercept(invocation)).isEqualTo("success");
    }

    @Test
    void roleInterceptorFailsClosedWithoutUser() throws Exception {
        RoleInterceptor role = new RoleInterceptor();
        role.setAllowedRoles("EMPLOYEE");
        assertThat(role.intercept(invocation)).isEqualTo("forbidden");
    }
}
