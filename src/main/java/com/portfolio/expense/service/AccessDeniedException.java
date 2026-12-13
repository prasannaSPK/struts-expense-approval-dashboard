package com.portfolio.expense.service;

/** Thrown when the current user may not see/act on a resource. Mapped to a 403 page in struts.xml. */
public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
