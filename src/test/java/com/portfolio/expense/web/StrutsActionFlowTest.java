package com.portfolio.expense.web;

import com.portfolio.expense.TestUsers;
import com.portfolio.expense.config.ServiceRegistry;
import com.portfolio.expense.model.Expense;
import com.portfolio.expense.model.ExpenseCategory;
import com.portfolio.expense.model.ExpenseStatus;
import com.portfolio.expense.model.SessionUser;
import com.portfolio.expense.service.AuthService;
import com.portfolio.expense.service.ExpenseService;
import com.portfolio.expense.web.action.employee.SubmitExpenseAction;
import org.apache.struts2.dispatcher.Dispatcher;
import org.apache.struts2.dispatcher.mapper.ActionMapping;
import org.apache.struts2.junit.StrutsJUnit4TestCase;
import org.apache.struts2.util.TokenHelper;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Integration tests through the REAL Struts configuration: struts.xml, custom interceptor stacks,
 * token interceptor, XML validation (SubmitExpenseAction-validation.xml), validate(), workflow and results.
 * Uses struts2-junit-plugin (JUnit 4 API, run by the JUnit Platform vintage engine). The service layer is mocked.
 */
public class StrutsActionFlowTest extends StrutsJUnit4TestCase<Object> {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 13);
    private static final String TOKEN = "test-token-123";

    private ExpenseService expenseService;

    /** The Struts test helper disables the OGNL allowlist by default; run with production settings instead. */
    @Override
    protected void initDispatcherParams() {
        super.initDispatcherParams();
        if (dispatcherInitParams == null) {
            dispatcherInitParams = new java.util.HashMap<>();
        }
        dispatcherInitParams.put("struts.allowlist.enable", "true");
        dispatcherInitParams.put("struts.devMode", "false");
    }

    @Before
    public void installMocks() {
        expenseService = mock(ExpenseService.class);
        when(expenseService.today()).thenReturn(TODAY);
        ServiceRegistry.install(new ServiceRegistry(null, mock(AuthService.class), expenseService));
    }

    private void loginAs(SessionUser user) {
        request.getSession().setAttribute(SessionUser.SESSION_KEY, user);
    }

    private void withValidToken() {
        request.getSession().setAttribute(TokenHelper.buildTokenSessionAttributeName("token"), TOKEN);
        request.setParameter("struts.token.name", "token");
        request.setParameter("token", TOKEN);
    }

    /** Runs the full Dispatcher pipeline; returns nothing, inspect response afterwards. */
    private void post(String uri, Map<String, String> params) throws Exception {
        request.setMethod("POST");
        params.forEach(request::setParameter);
        request.setRequestURI(uri);
        request.setServletPath(uri);
        ActionMapping mapping = getActionMapping(request);
        assertNotNull("No mapping for " + uri, mapping);
        Dispatcher.getInstance().serviceAction(request, response, mapping);
    }

    private Map<String, String> validExpense() {
        return Map.of("title", "Taxi to airport", "category", "TRAVEL", "amount", "45.20",
                "expenseDate", TODAY.minusDays(1).toString(), "description", "Early flight");
    }

    @Test
    public void anonymousUserIsRedirectedToLogin() throws Exception {
        post("/employee/expense-submit", validExpense());
        assertTrue(response.getRedirectedUrl(), response.getRedirectedUrl().contains("/auth/login"));
        verify(expenseService, never()).submit(any(), any());
    }

    @Test
    public void managerCannotUseEmployeeNamespace() throws Exception {
        loginAs(TestUsers.MARIA);
        withValidToken();
        post("/employee/expense-submit", validExpense());
        assertEquals("/WEB-INF/jsp/error/403.jsp", response.getForwardedUrl());
    }

    @Test
    public void submissionWithoutTokenIsRejected() throws Exception {
        loginAs(TestUsers.ALICE);
        post("/employee/expense-submit", validExpense());
        assertEquals("/WEB-INF/jsp/error/invalid-token.jsp", response.getForwardedUrl());
        verify(expenseService, never()).submit(any(), any());
    }

    @Test
    public void invalidExpenseReturnsFormWithFieldErrors() throws Exception {
        loginAs(TestUsers.ALICE);
        withValidToken();
        post("/employee/expense-submit", Map.of(
                "title", "",                                      // XML: requiredstring
                "category", "MEALS",
                "amount", "500.00",                               // validate(): over MEALS limit
                "expenseDate", TODAY.plusDays(3).toString()));    // validate(): future date

        assertEquals("/WEB-INF/jsp/employee/expense-form.jsp", response.getForwardedUrl());
        SubmitExpenseAction action = (SubmitExpenseAction) findValueAfterExecute("action");
        Map<String, List<String>> errors = action.getFieldErrors();
        assertEquals(List.of("Title is required."), errors.get("title"));
        assertTrue(errors.get("amount").get(0).contains("policy limit"));
        assertTrue(errors.get("expenseDate").get(0).contains("future"));
        verify(expenseService, never()).submit(any(), any());
    }

    @Test
    public void nonNumericAmountProducesSingleConversionError() throws Exception {
        loginAs(TestUsers.ALICE);
        withValidToken();
        post("/employee/expense-submit", Map.of("title", "Lunch", "category", "MEALS", "amount", "abc",
                "expenseDate", TODAY.toString()));

        SubmitExpenseAction action = (SubmitExpenseAction) findValueAfterExecute("action");
        assertEquals(List.of("Amount must be a number, e.g. 125.50."), action.getFieldErrors().get("amount"));
    }

    @Test
    public void validExpenseIsSubmittedAndRedirects() throws Exception {
        loginAs(TestUsers.ALICE);
        withValidToken();
        when(expenseService.submit(eq(TestUsers.ALICE), any())).thenReturn(77L);

        post("/employee/expense-submit", validExpense());

        assertTrue(response.getRedirectedUrl(), response.getRedirectedUrl().contains("expenses"));
        verify(expenseService).submit(eq(TestUsers.ALICE), any());
    }

    @Test
    public void unannotatedPropertiesCannotBeInjected() throws Exception {
        // "currentUser" has no @StrutsParameter setter: the request must not be able to touch it.
        loginAs(TestUsers.ALICE);
        withValidToken();
        request.setParameter("currentUser.id", "999");
        when(expenseService.submit(eq(TestUsers.ALICE), any())).thenReturn(1L);

        post("/employee/expense-submit", validExpense());

        verify(expenseService).submit(eq(TestUsers.ALICE), any());
    }

    @Test
    public void rejectWithoutCommentFailsValidation() throws Exception {
        loginAs(TestUsers.MARIA);
        withValidToken();
        Expense pending = new Expense();
        pending.setId(5);
        pending.setStatus(ExpenseStatus.PENDING);
        pending.setCategory(ExpenseCategory.TRAVEL);
        pending.setAmount(BigDecimal.TEN);
        when(expenseService.getForManager(TestUsers.MARIA, 5)).thenReturn(pending);

        post("/manager/reject", Map.of("id", "5", "comment", " "));

        assertEquals("/WEB-INF/jsp/manager/expense-detail.jsp", response.getForwardedUrl());
        verify(expenseService, never()).reject(any(), anyLong(), any());
    }

    @Test
    public void approveRedirectsBackToDetail() throws Exception {
        loginAs(TestUsers.MARIA);
        withValidToken();
        Expense pending = new Expense();
        pending.setId(5);
        pending.setStatus(ExpenseStatus.PENDING);
        when(expenseService.getForManager(TestUsers.MARIA, 5)).thenReturn(pending);

        post("/manager/approve", Map.of("id", "5", "comment", "OK"));

        assertTrue(response.getRedirectedUrl(), response.getRedirectedUrl().contains("expense.action?id=5"));
        verify(expenseService).approve(TestUsers.MARIA, 5, "OK");
    }

    @Test
    public void reviewIsPostOnly() throws Exception {
        loginAs(TestUsers.MARIA);
        withValidToken();
        post("/manager/approve", Map.of("id", "5"));   // sets POST...
        verify(expenseService).approve(TestUsers.MARIA, 5, null);

        // ...now the same request as GET: @HttpPost -> httpMethod interceptor -> "bad-request" result
        finishExecution();
        loginAs(TestUsers.MARIA);
        withValidToken();
        request.setMethod("GET");
        request.setParameter("id", "6");
        request.setRequestURI("/manager/approve");
        request.setServletPath("/manager/approve");
        Dispatcher.getInstance().serviceAction(request, response, getActionMapping(request));

        assertEquals("/WEB-INF/jsp/error/400.jsp", response.getForwardedUrl());
        verify(expenseService, never()).approve(TestUsers.MARIA, 6, null);
    }
}
