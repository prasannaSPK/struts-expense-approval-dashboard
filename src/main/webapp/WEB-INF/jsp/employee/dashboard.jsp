<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<s:set var="pageTitle" value="'My dashboard'"/>
<%@ include file="../common/header.jspf" %>
<div class="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">
    <div>
        <h1 class="h3 mb-0">Welcome, <s:property value="currentUser.fullName"/></h1>
        <p class="text-muted mb-0">Your expense claims at a glance.</p>
    </div>
    <a class="btn btn-primary" href="<s:url action='expense-new'/>"><i class="bi bi-plus-lg me-1"></i>Submit expense</a>
</div>

<div class="row g-3 mb-4">
    <div class="col-md-4">
        <a class="text-decoration-none" href="<s:url action='expenses'><s:param name='status' value="'PENDING'"/></s:url>">
        <div class="card kpi-card border-start border-4 border-warning shadow-sm h-100"><div class="card-body">
            <div class="text-muted small text-uppercase">Pending</div>
            <div class="display-6 fw-semibold"><s:property value="stats.pending.count"/></div>
            <div class="text-muted"><s:property value="stats.pending.totalDisplay"/></div>
        </div></div></a>
    </div>
    <div class="col-md-4">
        <a class="text-decoration-none" href="<s:url action='expenses'><s:param name='status' value="'APPROVED'"/></s:url>">
        <div class="card kpi-card border-start border-4 border-success shadow-sm h-100"><div class="card-body">
            <div class="text-muted small text-uppercase">Approved</div>
            <div class="display-6 fw-semibold"><s:property value="stats.approved.count"/></div>
            <div class="text-muted"><s:property value="stats.approved.totalDisplay"/></div>
        </div></div></a>
    </div>
    <div class="col-md-4">
        <a class="text-decoration-none" href="<s:url action='expenses'><s:param name='status' value="'REJECTED'"/></s:url>">
        <div class="card kpi-card border-start border-4 border-danger shadow-sm h-100"><div class="card-body">
            <div class="text-muted small text-uppercase">Rejected</div>
            <div class="display-6 fw-semibold"><s:property value="stats.rejected.count"/></div>
            <div class="text-muted"><s:property value="stats.rejected.totalDisplay"/></div>
        </div></div></a>
    </div>
</div>

<div class="card shadow-sm">
    <div class="card-header bg-white d-flex justify-content-between align-items-center">
        <h2 class="h6 m-0">Recent expenses</h2>
        <a class="small" href="<s:url action='expenses'/>">View all</a>
    </div>
    <s:if test="recentEmpty">
        <div class="card-body text-center text-muted py-5">
            <i class="bi bi-inbox fs-1 d-block mb-2"></i>No expenses yet. <a href="<s:url action='expense-new'/>">Submit your first one</a>.
        </div>
    </s:if>
    <s:else>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light"><tr><th>#</th><th>Title</th><th>Category</th><th class="text-end">Amount</th><th>Date</th><th>Status</th></tr></thead>
                <tbody>
                <s:iterator value="recent">
                    <tr>
                        <td class="text-muted"><s:property value="id"/></td>
                        <td><a href="<s:url action='expense'><s:param name='id' value='id'/></s:url>"><s:property value="title"/></a></td>
                        <td><s:property value="categoryLabel"/></td>
                        <td class="text-end"><s:property value="amountDisplay"/></td>
                        <td><s:property value="expenseDateDisplay"/></td>
                        <td><%@ include file="../common/status-badge.jspf" %></td>
                    </tr>
                </s:iterator>
                </tbody>
            </table>
        </div>
    </s:else>
</div>
<%@ include file="../common/footer.jspf" %>
