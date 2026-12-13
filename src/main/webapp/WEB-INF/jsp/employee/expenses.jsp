<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<s:set var="pageTitle" value="'My expenses'"/>
<%@ include file="../common/header.jspf" %>
<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
    <h1 class="h3 m-0">My expenses</h1>
    <a class="btn btn-primary" href="<s:url action='expense-new'/>"><i class="bi bi-plus-lg me-1"></i>Submit expense</a>
</div>

<s:form action="expenses" method="get" cssClass="row g-2 align-items-end mb-3">
    <div class="col-sm-4 col-md-3">
        <label class="form-label small text-muted" for="statusFilter">Status</label>
        <s:select id="statusFilter" name="status" list="statuses" listKey="name" listValue="label"
                  headerKey="" headerValue="All statuses" cssClass="form-select"/>
    </div>
    <div class="col-auto">
        <button type="submit" class="btn btn-outline-primary"><i class="bi bi-funnel me-1"></i>Filter</button>
    </div>
</s:form>

<div class="card shadow-sm">
    <s:if test="result.empty">
        <div class="card-body text-center text-muted py-5"><i class="bi bi-inbox fs-1 d-block mb-2"></i>No expenses match this filter.</div>
    </s:if>
    <s:else>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light"><tr><th>#</th><th>Title</th><th>Category</th><th class="text-end">Amount</th><th>Expense date</th><th>Submitted</th><th>Status</th></tr></thead>
                <tbody>
                <s:iterator value="result.items">
                    <tr>
                        <td class="text-muted"><s:property value="id"/></td>
                        <td><a href="<s:url action='expense'><s:param name='id' value='id'/></s:url>"><s:property value="title"/></a></td>
                        <td><s:property value="categoryLabel"/></td>
                        <td class="text-end"><s:property value="amountDisplay"/></td>
                        <td><s:property value="expenseDateDisplay"/></td>
                        <td class="small text-muted"><s:property value="submittedAtDisplay"/></td>
                        <td><%@ include file="../common/status-badge.jspf" %></td>
                    </tr>
                </s:iterator>
                </tbody>
            </table>
        </div>
        <div class="card-footer bg-white d-flex justify-content-between align-items-center">
            <span class="small text-muted">Showing <s:property value="result.firstItemNumber"/>&ndash;<s:property value="result.lastItemNumber"/> of <s:property value="result.totalItems"/></span>
            <nav><ul class="pagination pagination-sm m-0">
                <li class="page-item <s:if test='!result.hasPrevious'>disabled</s:if>">
                    <a class="page-link" href="<s:url action='expenses'><s:param name='status' value='status'/><s:param name='page' value='result.previousPage'/></s:url>">Previous</a></li>
                <li class="page-item disabled"><span class="page-link">Page <s:property value="result.page"/> / <s:property value="result.totalPages"/></span></li>
                <li class="page-item <s:if test='!result.hasNext'>disabled</s:if>">
                    <a class="page-link" href="<s:url action='expenses'><s:param name='status' value='status'/><s:param name='page' value='result.nextPage'/></s:url>">Next</a></li>
            </ul></nav>
        </div>
    </s:else>
</div>
<%@ include file="../common/footer.jspf" %>
