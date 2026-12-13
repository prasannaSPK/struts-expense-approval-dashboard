<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<s:set var="pageTitle" value="'Team dashboard'"/>
<%@ include file="../common/header.jspf" %>
<div class="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">
    <div>
        <h1 class="h3 mb-0">Team dashboard</h1>
        <p class="text-muted mb-0"><s:property value="stats.totalCount"/> claims &middot; <s:property value="stats.totalAmountDisplay"/> total</p>
    </div>
    <a class="btn btn-primary" href="<s:url action='expenses'><s:param name='status' value="'PENDING'"/></s:url>"><i class="bi bi-check2-square me-1"></i>Review pending</a>
</div>

<div class="row g-3 mb-4">
    <div class="col-md-4">
        <div class="card kpi-card border-start border-4 border-warning shadow-sm h-100"><div class="card-body">
            <div class="d-flex justify-content-between"><span class="text-muted small text-uppercase">Pending review</span><i class="bi bi-hourglass-split text-warning fs-4"></i></div>
            <div class="display-6 fw-semibold"><s:property value="stats.pending.count"/></div>
            <div class="text-muted"><s:property value="stats.pending.totalDisplay"/></div>
        </div></div>
    </div>
    <div class="col-md-4">
        <div class="card kpi-card border-start border-4 border-success shadow-sm h-100"><div class="card-body">
            <div class="d-flex justify-content-between"><span class="text-muted small text-uppercase">Approved</span><i class="bi bi-check-circle text-success fs-4"></i></div>
            <div class="display-6 fw-semibold"><s:property value="stats.approved.count"/></div>
            <div class="text-muted"><s:property value="stats.approved.totalDisplay"/></div>
        </div></div>
    </div>
    <div class="col-md-4">
        <div class="card kpi-card border-start border-4 border-danger shadow-sm h-100"><div class="card-body">
            <div class="d-flex justify-content-between"><span class="text-muted small text-uppercase">Rejected</span><i class="bi bi-x-circle text-danger fs-4"></i></div>
            <div class="display-6 fw-semibold"><s:property value="stats.rejected.count"/></div>
            <div class="text-muted"><s:property value="stats.rejected.totalDisplay"/></div>
        </div></div>
    </div>
</div>

<div class="row g-3 mb-4">
    <div class="col-lg-5">
        <div class="card shadow-sm h-100"><div class="card-header bg-white"><h2 class="h6 m-0">Claims by status</h2></div>
            <div class="card-body"><canvas id="statusChart" height="220"></canvas></div></div>
    </div>
    <div class="col-lg-7">
        <div class="card shadow-sm h-100"><div class="card-header bg-white"><h2 class="h6 m-0">Amount by category (USD)</h2></div>
            <div class="card-body"><canvas id="categoryChart" height="220"></canvas></div></div>
    </div>
</div>
<%-- Server-built JSON (enum labels + numbers only) consumed by assets/app.js --%>
<script type="application/json" id="chart-data"><s:property value="chartJson" escapeHtml="false"/></script>

<div class="card shadow-sm">
    <div class="card-header bg-white d-flex justify-content-between align-items-center">
        <h2 class="h6 m-0"><i class="bi bi-inbox me-2"></i>Review queue (latest pending claims)</h2>
        <a class="small" href="<s:url action='expenses'><s:param name='status' value="'PENDING'"/></s:url>">View all pending</a>
    </div>
    <s:if test="pendingQueueEmpty">
        <div class="card-body text-center text-muted py-5"><i class="bi bi-emoji-smile fs-1 d-block mb-2"></i>All caught up &mdash; nothing to review.</div>
    </s:if>
    <s:else>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light"><tr><th>#</th><th>Employee</th><th>Title</th><th>Category</th><th class="text-end">Amount</th><th>Submitted</th><th></th></tr></thead>
                <tbody>
                <s:iterator value="pendingQueue">
                    <tr>
                        <td class="text-muted"><s:property value="id"/></td>
                        <td><s:property value="employeeName"/></td>
                        <td><s:property value="title"/></td>
                        <td><s:property value="categoryLabel"/></td>
                        <td class="text-end"><s:property value="amountDisplay"/></td>
                        <td class="small text-muted"><s:property value="submittedAtDisplay"/></td>
                        <td class="text-end"><a class="btn btn-sm btn-outline-primary" href="<s:url action='expense'><s:param name='id' value='id'/></s:url>">Review</a></td>
                    </tr>
                </s:iterator>
                </tbody>
            </table>
        </div>
    </s:else>
</div>
<%@ include file="../common/footer.jspf" %>
