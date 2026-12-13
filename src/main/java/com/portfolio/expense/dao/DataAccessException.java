package com.portfolio.expense.dao;

/** Unchecked wrapper for SQLException so the service layer is not coupled to JDBC. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
