package com.portfolio.expense.service;

import com.portfolio.expense.model.ExpenseCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ExpensePolicyTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 13);

    @ParameterizedTest(name = "{0} {1} -> valid={2}")
    @CsvSource({
            "MEALS, 250.00, true",
            "MEALS, 250.01, false",
            "TRAVEL, 5000.00, true",
            "TRAVEL, 5000.01, false",
            "OTHER, 0.01, true",
            "OTHER, 0.00, false",
            "OTHER, -5, false",
            "TRAINING, 10000.01, false"
    })
    void amountRules(ExpenseCategory category, BigDecimal amount, boolean valid) {
        assertThat(ExpensePolicy.check(category, amount, TODAY, TODAY).containsKey("amount")).isEqualTo(!valid);
    }

    @Test
    void dateCannotBeInTheFuture() {
        assertThat(ExpensePolicy.check(null, null, TODAY.plusDays(1), TODAY)).containsKey("expenseDate");
    }

    @Test
    void dateCannotBeOlderThan90Days() {
        assertThat(ExpensePolicy.check(null, null, TODAY.minusDays(91), TODAY)).containsKey("expenseDate");
        assertThat(ExpensePolicy.check(null, null, TODAY.minusDays(90), TODAY)).isEmpty();
    }

    @Test
    void moreThanTwoDecimalsIsRejected() {
        assertThat(ExpensePolicy.check(ExpenseCategory.OTHER, new BigDecimal("10.005"), TODAY, TODAY)).containsKey("amount");
        assertThat(ExpensePolicy.check(ExpenseCategory.OTHER, new BigDecimal("10.500"), TODAY, TODAY)).isEmpty();
    }
}
