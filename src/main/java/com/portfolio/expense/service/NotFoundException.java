package com.portfolio.expense.service;

/** Thrown when a requested entity does not exist. Mapped to a 404 page in struts.xml. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
