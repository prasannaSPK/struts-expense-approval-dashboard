<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<s:set var="pageTitle" value="'Review expense'"/>
<%@ include file="../common/header.jspf" %>
<nav aria-label="breadcrumb"><ol class="breadcrumb">
    <li class="breadcrumb-item"><a href="<s:url action='expenses' namespace='/manager'/>">All expenses</a></li>
    <li class="breadcrumb-item active">#<s:property value="expense.id"/></li>
</ol></nav>
<div class="row g-4">
    <div class="col-lg-8">
        <%@ include file="../common/expense-body.jspf" %>
    </div>
    <div class="col-lg-4">
        <div class="card shadow-sm">
            <div class="card-header bg-white"><h2 class="h6 m-0"><i class="bi bi-clipboard-check me-2"></i>Decision</h2></div>
            <div class="card-body">
                <s:if test="expense.pending">
                    <%-- One form, one synchronizer token, two POST targets (HTML formaction). --%>
                    <s:form action="approve" namespace="/manager" method="post" novalidate="novalidate" cssClass="js-once">
                        <s:token/>
                        <s:hidden name="id" value="%{expense.id}"/>
                        <div class="mb-3">
                            <label for="comment" class="form-label">Comment <span class="text-muted small">(required to reject)</span></label>
                            <s:textarea id="comment" name="comment" rows="4" cssClass="form-control" cssErrorClass="form-control is-invalid" maxlength="500" placeholder="Reason / note for the employee"/>
                            <s:fielderror fieldName="comment" cssClass="invalid-feedback d-block list-unstyled"/>
                        </div>
                        <div class="d-grid gap-2">
                            <button type="submit" class="btn btn-success"><i class="bi bi-check-lg me-1"></i>Approve</button>
                            <button type="submit" class="btn btn-outline-danger" formaction="<s:url action='reject' namespace='/manager'/>"><i class="bi bi-x-lg me-1"></i>Reject</button>
                        </div>
                    </s:form>
                </s:if>
                <s:else>
                    <p class="mb-0 text-muted"><i class="bi bi-lock me-1"></i>This expense was <strong><s:property value="expense.statusLabel"/></strong> and is closed. Reviewed expenses cannot be changed.</p>
                </s:else>
            </div>
        </div>
    </div>
</div>
<%@ include file="../common/footer.jspf" %>
