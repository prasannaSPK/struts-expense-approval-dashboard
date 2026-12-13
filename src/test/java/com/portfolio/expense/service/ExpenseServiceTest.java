package com.portfolio.expense.service;

import com.portfolio.expense.dao.ExpenseDao;
import com.portfolio.expense.model.Expense;
import com.portfolio.expense.model.ExpenseCategory;
import com.portfolio.expense.model.ExpenseFilter;
import com.portfolio.expense.model.ExpenseStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static com.portfolio.expense.TestUsers.ALICE;
import static com.portfolio.expense.TestUsers.BOB;
import static com.portfolio.expense.TestUsers.MARIA;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 13);

    @Mock
    private ExpenseDao dao;
    private ExpenseService service;

    @BeforeEach
    void setUp() {
        Clock fixed = Clock.fixed(Instant.parse("2026-12-13T12:00:00Z"), ZoneOffset.UTC);
        service = new ExpenseService(dao, fixed);
    }

    private static Expense expense(long id, long ownerId, ExpenseStatus status) {
        Expense e = new Expense();
        e.setId(id);
        e.setEmployeeId(ownerId);
        e.setStatus(status);
        e.setCategory(ExpenseCategory.TRAVEL);
        e.setAmount(new BigDecimal("100.00"));
        if (status != ExpenseStatus.PENDING) {
            e.setReviewedByName("Maria Chen");
        }
        return e;
    }

    @Nested
    @DisplayName("Review rules")
    class Review {

        @Test
        void managerCanApprovePendingExpense() {
            when(dao.findById(10)).thenReturn(Optional.of(expense(10, ALICE.getId(), ExpenseStatus.PENDING)));
            when(dao.review(10, ExpenseStatus.APPROVED, MARIA.getId(), null)).thenReturn(true);

            service.approve(MARIA, 10, "  ");

            verify(dao).review(10, ExpenseStatus.APPROVED, MARIA.getId(), null);
        }

        @Test
        void cannotApproveTwice() {
            when(dao.findById(10)).thenReturn(Optional.of(expense(10, ALICE.getId(), ExpenseStatus.APPROVED)));

            assertThatThrownBy(() -> service.approve(MARIA, 10, null))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("already approved")
                    .hasMessageContaining("cannot be reviewed again");
            verify(dao, never()).review(anyLong(), any(), anyLong(), any());
        }

        @Test
        void cannotRejectAnAlreadyRejectedExpense() {
            when(dao.findById(10)).thenReturn(Optional.of(expense(10, ALICE.getId(), ExpenseStatus.REJECTED)));

            assertThatThrownBy(() -> service.reject(MARIA, 10, "duplicate"))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("already rejected");
        }

        @Test
        void concurrentReviewIsDetectedByConditionalUpdate() {
            // First read says PENDING, but another manager wins the race: UPDATE ... WHERE status='PENDING' hits 0 rows.
            when(dao.findById(10))
                    .thenReturn(Optional.of(expense(10, ALICE.getId(), ExpenseStatus.PENDING)))
                    .thenReturn(Optional.of(expense(10, ALICE.getId(), ExpenseStatus.REJECTED)));
            when(dao.review(eq(10L), eq(ExpenseStatus.APPROVED), eq(MARIA.getId()), any())).thenReturn(false);

            assertThatThrownBy(() -> service.approve(MARIA, 10, "ok"))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("already rejected");
        }

        @Test
        void rejectRequiresComment() {
            assertThatThrownBy(() -> service.reject(MARIA, 10, "   "))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("comment is required");
            verify(dao, never()).review(anyLong(), any(), anyLong(), any());
        }

        @Test
        void rejectStoresTrimmedComment() {
            when(dao.findById(10)).thenReturn(Optional.of(expense(10, ALICE.getId(), ExpenseStatus.PENDING)));
            when(dao.review(10, ExpenseStatus.REJECTED, MARIA.getId(), "Missing receipt")).thenReturn(true);

            service.reject(MARIA, 10, "  Missing receipt  ");

            verify(dao).review(10, ExpenseStatus.REJECTED, MARIA.getId(), "Missing receipt");
        }

        @Test
        void employeeCannotReview() {
            assertThatThrownBy(() -> service.approve(ALICE, 10, null)).isInstanceOf(AccessDeniedException.class);
            verify(dao, never()).review(anyLong(), any(), anyLong(), any());
        }

        @Test
        void reviewingUnknownExpenseIsNotFound() {
            when(dao.findById(99)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> service.approve(MARIA, 99, null)).isInstanceOf(NotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Ownership / authorization")
    class Ownership {

        @Test
        void employeeCanViewOwnExpense() {
            when(dao.findById(5)).thenReturn(Optional.of(expense(5, ALICE.getId(), ExpenseStatus.PENDING)));
            assertThat(service.getForEmployee(ALICE, 5).getId()).isEqualTo(5);
        }

        @Test
        void employeeCannotViewSomeoneElsesExpense() {
            when(dao.findById(5)).thenReturn(Optional.of(expense(5, ALICE.getId(), ExpenseStatus.PENDING)));
            assertThatThrownBy(() -> service.getForEmployee(BOB, 5)).isInstanceOf(AccessDeniedException.class);
        }

        @Test
        void employeeListIsAlwaysScopedToCaller() {
            when(dao.count(any())).thenReturn(0L);
            when(dao.find(any())).thenReturn(List.of());
            ExpenseFilter tampered = new ExpenseFilter().employeeId(ALICE.getId());

            service.listForEmployee(BOB, tampered);

            ArgumentCaptor<ExpenseFilter> captor = ArgumentCaptor.forClass(ExpenseFilter.class);
            verify(dao).find(captor.capture());
            assertThat(captor.getValue().getEmployeeId()).isEqualTo(BOB.getId());
        }

        @Test
        void employeeCannotOpenTeamDashboard() {
            assertThatThrownBy(() -> service.teamDashboard(ALICE)).isInstanceOf(AccessDeniedException.class);
        }

        @Test
        void managerCannotSubmitExpenses() {
            NewExpenseRequest req = new NewExpenseRequest("Taxi", ExpenseCategory.TRAVEL, BigDecimal.TEN, TODAY, null);
            assertThatThrownBy(() -> service.submit(MARIA, req)).isInstanceOf(AccessDeniedException.class);
        }
    }

    @Nested
    @DisplayName("Submission rules")
    class Submission {

        @Test
        void validSubmissionIsInsertedAsPendingForCaller() {
            when(dao.insert(any())).thenReturn(42L);
            long id = service.submit(ALICE, new NewExpenseRequest("  Taxi to airport ", ExpenseCategory.TRAVEL,
                    new BigDecimal("45.20"), TODAY.minusDays(1), ""));

            assertThat(id).isEqualTo(42L);
            ArgumentCaptor<Expense> captor = ArgumentCaptor.forClass(Expense.class);
            verify(dao).insert(captor.capture());
            assertThat(captor.getValue().getEmployeeId()).isEqualTo(ALICE.getId());
            assertThat(captor.getValue().getTitle()).isEqualTo("Taxi to airport");
            assertThat(captor.getValue().getDescription()).isNull();
        }

        @Test
        void serviceRejectsFutureDateEvenIfWebValidationIsBypassed() {
            NewExpenseRequest req = new NewExpenseRequest("Taxi", ExpenseCategory.TRAVEL, BigDecimal.TEN, TODAY.plusDays(1), null);
            assertThatThrownBy(() -> service.submit(ALICE, req))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("future");
            verify(dao, never()).insert(any());
        }

        @Test
        void serviceRejectsAmountAboveCategoryLimit() {
            NewExpenseRequest req = new NewExpenseRequest("Dinner", ExpenseCategory.MEALS, new BigDecimal("250.01"), TODAY, null);
            assertThatThrownBy(() -> service.submit(ALICE, req))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("policy limit");
            verify(dao, never()).insert(any());
        }

        @Test
        void missingFieldsAreRejected() {
            NewExpenseRequest req = new NewExpenseRequest(" ", null, null, null, null);
            assertThatThrownBy(() -> service.submit(ALICE, req)).isInstanceOf(BusinessRuleException.class);
            verify(dao, never()).insert(any());
            verify(dao, never()).review(anyLong(), any(), anyLong(), anyString());
        }
    }
}
