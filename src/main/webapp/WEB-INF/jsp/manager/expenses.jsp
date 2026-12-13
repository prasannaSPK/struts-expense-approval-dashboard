<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<s:set var="pageTitle" value="'All expenses'"/>
<%@ include file="../common/header.jspf" %>
<h1 class="h3 mb-3">All team expenses</h1>

<s:form action="expenses" namespace="/manager" method="get" cssClass="row g-2 align-items-end mb-3">
    <div class="col-md-4">
        <label class="form-label small text-muted" for="q">Search</label>
        <s:textfield id="q" name="q" cssClass="form-control" placeholder="Title or employee name" maxlength="100"/>
    </div>
    <div class="col-sm-6 col-md-3">
        <label class="form-label small text-muted" for="statusFilter">Status</label>
        <s:select id="statusFilter" name="status" list="statuses" listKey="name" listValue="label" headerKey="" headerValue="All statuses" cssClass="form-select"/>
    </div>
    <div class="col-sm-6 col-md-3">
        <label class="form-label small text-muted" for="categoryFilter">Category</label>
        <s:select id="categoryFilter" name="category" list="categories" listKey="name" listValue="label" headerKey="" headerValue="All categories" cssClass="form-select"/>
    </div>
    <div class="col-md-2 d-flex gap-2">
        <button type="submit" class="btn btn-primary flex-fill"><i class="bi bi-funnel me-1"></i>Filter</button>
        <a class="btn btn-outline-secondary" href="<s:url action='expenses' namespace='/manager'/>" title="Reset"><i class="bi bi-x-lg"></i></a>
    </div>
</s:form>

<div class="card shadow-sm">
    <s:if test="result.empty">
        <div class="card-body text-center text-muted py-5"><i class="bi bi-search fs-1 d-block mb-2"></i>No expenses match these filters.</div>
    </s:if>
    <s:else>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light"><tr><th>#</th><th>Employee</th><th>Title</th><th>Category</th><th class="text-end">Amount</th><th>Expense date</th><th>Status</th><th></th></tr></thead>
                <tbody>
                <s:iterator value="result.items">
                    <tr>
                        <td class="text-muted"><s:property value="id"/></td>
                        <td><s:property value="employeeName"/></td>
                        <td><s:property value="title"/></td>
                        <td><s:property value="categoryLabel"/></td>
                        <td class="text-end"><s:property value="amountDisplay"/></td>
                        <td><s:property value="expenseDateDisplay"/></td>
                        <td><%@ include file="../common/status-badge.jspf" %></td>
                        <td class="text-end">
                            <a class="btn btn-sm <s:if test='pending'>btn-outline-primary</s:if><s:else>btn-outline-secondary</s:else>"
                               href="<s:url action='expense' namespace='/manager'><s:param name='id' value='id'/></s:url>"><s:if test="pending">Review</s:if><s:else>View</s:else></a>
                        </td>
                    </tr>
                </s:iterator>
                </tbody>
            </table>
        </div>
        <div class="card-footer bg-white d-flex justify-content-between align-items-center">
            <span class="small text-muted">Showing <s:property value="result.firstItemNumber"/>&ndash;<s:property value="result.lastItemNumber"/> of <s:property value="result.totalItems"/></span>
            <nav><ul class="pagination pagination-sm m-0">
                <li class="page-item <s:if test='!result.hasPrevious'>disabled</s:if>">
                    <a class="page-link" href="<s:url action='expenses' namespace='/manager'><s:param name='q' value='q'/><s:param name='status' value='status'/><s:param name='category' value='category'/><s:param name='page' value='result.previousPage'/></s:url>">Previous</a></li>
                <li class="page-item disabled"><span class="page-link">Page <s:property value="result.page"/> / <s:property value="result.totalPages"/></span></li>
                <li class="page-item <s:if test='!result.hasNext'>disabled</s:if>">
                    <a class="page-link" href="<s:url action='expenses' namespace='/manager'><s:param name='q' value='q'/><s:param name='status' value='status'/><s:param name='category' value='category'/><s:param name='page' value='result.nextPage'/></s:url>">Next</a></li>
            </ul></nav>
        </div>
    </s:else>
</div>
<%@ include file="../common/footer.jspf" %>
