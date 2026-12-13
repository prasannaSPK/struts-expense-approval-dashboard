package com.portfolio.expense.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

/** An expense claim plus its review audit trail (reviewed_by / reviewed_at / review_comment). */
public class Expense {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d, yyyy");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm 'UTC'");

    private long id;
    private long employeeId;
    private String employeeName;
    private String title;
    private ExpenseCategory category;
    private BigDecimal amount;
    private LocalDate expenseDate;
    private String description;
    private ExpenseStatus status;
    private OffsetDateTime submittedAt;
    private Long reviewedById;
    private String reviewedByName;
    private OffsetDateTime reviewedAt;
    private String reviewComment;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getEmployeeId() { return employeeId; }
    public void setEmployeeId(long employeeId) { this.employeeId = employeeId; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public ExpenseCategory getCategory() { return category; }
    public void setCategory(ExpenseCategory category) { this.category = category; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getExpenseDate() { return expenseDate; }
    public void setExpenseDate(LocalDate expenseDate) { this.expenseDate = expenseDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public ExpenseStatus getStatus() { return status; }
    public void setStatus(ExpenseStatus status) { this.status = status; }
    public OffsetDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(OffsetDateTime submittedAt) { this.submittedAt = submittedAt; }
    public Long getReviewedById() { return reviewedById; }
    public void setReviewedById(Long reviewedById) { this.reviewedById = reviewedById; }
    public String getReviewedByName() { return reviewedByName; }
    public void setReviewedByName(String reviewedByName) { this.reviewedByName = reviewedByName; }
    public OffsetDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(OffsetDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public String getReviewComment() { return reviewComment; }
    public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }

    // ---- view helpers (keep formatting out of JSPs) ----
    public boolean isPending() { return status == ExpenseStatus.PENDING; }
    public String getAmountDisplay() { return Money.format(amount); }
    public String getExpenseDateDisplay() { return expenseDate == null ? "" : DATE.format(expenseDate); }
    public String getSubmittedAtDisplay() { return submittedAt == null ? "" : DATE_TIME.format(submittedAt.toZonedDateTime().withZoneSameInstant(java.time.ZoneOffset.UTC)); }
    public String getReviewedAtDisplay() { return reviewedAt == null ? "" : DATE_TIME.format(reviewedAt.toZonedDateTime().withZoneSameInstant(java.time.ZoneOffset.UTC)); }
    public String getCategoryLabel() { return category == null ? "" : category.getLabel(); }
    public String getStatusLabel() { return status == null ? "" : status.getLabel(); }
    public String getStatusBadgeClass() { return status == null ? "secondary" : status.getBadgeClass(); }
}
