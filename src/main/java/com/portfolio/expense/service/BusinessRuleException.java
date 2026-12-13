package com.portfolio.expense.service;

/** A user-correctable business rule violation; actions show the message as an action error. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
