<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<s:set var="pageTitle" value="'Submit expense'"/>
<%@ include file="../common/header.jspf" %>
<div class="row justify-content-center">
<div class="col-lg-8">
<div class="card shadow-sm">
    <div class="card-header bg-white"><h1 class="h5 m-0"><i class="bi bi-plus-circle me-2"></i>Submit a new expense</h1></div>
    <div class="card-body">
        <s:if test="hasFieldErrors()">
            <div class="alert alert-warning py-2"><i class="bi bi-exclamation-circle me-1"></i>Please fix the highlighted fields.</div>
        </s:if>
        <%-- novalidate: browser checks are disabled on purpose so server-side Struts validation is the source of truth --%>
        <s:form action="expense-submit" namespace="/employee" method="post" novalidate="novalidate" cssClass="js-once">
            <s:token/>
            <div class="mb-3">
                <label for="title" class="form-label">Title <span class="text-danger">*</span></label>
                <s:textfield id="title" name="title" cssClass="form-control" cssErrorClass="form-control is-invalid" maxlength="120" placeholder="e.g. Flight to client workshop"/>
                <s:fielderror fieldName="title" cssClass="invalid-feedback d-block list-unstyled"/>
            </div>
            <div class="row">
                <div class="col-md-6 mb-3">
                    <label for="category" class="form-label">Category <span class="text-danger">*</span></label>
                    <s:select id="category" name="category" list="categories" listKey="name" listValue="label"
                              headerKey="" headerValue="Choose a category..." cssClass="form-select" cssErrorClass="form-select is-invalid"/>
                    <s:fielderror fieldName="category" cssClass="invalid-feedback d-block list-unstyled"/>
                </div>
                <div class="col-md-6 mb-3">
                    <label for="amount" class="form-label">Amount (USD) <span class="text-danger">*</span></label>
                    <div class="input-group has-validation">
                        <span class="input-group-text">$</span>
                        <s:textfield id="amount" name="amount" cssClass="form-control" cssErrorClass="form-control is-invalid" inputmode="decimal" placeholder="0.00"/>
                    </div>
                    <s:fielderror fieldName="amount" cssClass="invalid-feedback d-block list-unstyled"/>
                </div>
            </div>
            <div class="mb-3">
                <label for="expenseDate" class="form-label">Expense date <span class="text-danger">*</span></label>
                <s:textfield id="expenseDate" name="expenseDate" type="date" cssClass="form-control" cssErrorClass="form-control is-invalid"/>
                <s:fielderror fieldName="expenseDate" cssClass="invalid-feedback d-block list-unstyled"/>
            </div>
            <div class="mb-3">
                <label for="description" class="form-label">Description</label>
                <s:textarea id="description" name="description" rows="3" cssClass="form-control" cssErrorClass="form-control is-invalid" placeholder="Business purpose, attendees, etc."/>
                <s:fielderror fieldName="description" cssClass="invalid-feedback d-block list-unstyled"/>
            </div>
            <div class="small text-muted mb-3">
                <i class="bi bi-info-circle me-1"></i>Policy limits per claim:
                <s:iterator value="categories" status="st"><s:property value="label"/> $<s:property value="limit"/><s:if test="!#st.last">, </s:if></s:iterator>.
                Claims must be dated within the last 90 days.
            </div>
            <div class="d-flex gap-2">
                <button type="submit" class="btn btn-primary"><i class="bi bi-send me-1"></i>Submit for approval</button>
                <a class="btn btn-outline-secondary" href="<s:url action='dashboard'/>">Cancel</a>
            </div>
        </s:form>
    </div>
</div>
</div>
</div>
<%@ include file="../common/footer.jspf" %>
