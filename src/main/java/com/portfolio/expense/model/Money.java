package com.portfolio.expense.model;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/** Formatting helper so JSPs never need OGNL access to java.text / java.math internals. */
public final class Money {
    private Money() { }

    public static String format(BigDecimal amount) {
        NumberFormat fmt = NumberFormat.getCurrencyInstance(Locale.US);
        return fmt.format(amount == null ? BigDecimal.ZERO : amount);
    }
}
