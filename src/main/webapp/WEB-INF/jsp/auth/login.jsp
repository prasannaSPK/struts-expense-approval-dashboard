<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<s:set var="pageTitle" value="'Sign in'"/>
<%@ include file="../common/header.jspf" %>
<div class="row justify-content-center">
    <div class="col-md-6 col-lg-5">
        <div class="card shadow-sm">
            <div class="card-body p-4">
                <h1 class="h4 mb-1">Sign in</h1>
                <p class="text-muted mb-4">Submit, track and approve team expenses.</p>
                <s:if test="loggedOut">
                    <div class="alert alert-info py-2"><i class="bi bi-info-circle me-1"></i>You have been logged out.</div>
                </s:if>
                <s:form action="authenticate" namespace="/auth" method="post" novalidate="novalidate">
                    <div class="mb-3">
                        <label for="username" class="form-label">Username</label>
                        <s:textfield id="username" name="username" cssClass="form-control" cssErrorClass="form-control is-invalid" autocomplete="username" autofocus="autofocus"/>
                        <s:fielderror fieldName="username" cssClass="invalid-feedback d-block list-unstyled"/>
                    </div>
                    <div class="mb-3">
                        <label for="password" class="form-label">Password</label>
                        <s:password id="password" name="password" cssClass="form-control" cssErrorClass="form-control is-invalid" autocomplete="current-password"/>
                        <s:fielderror fieldName="password" cssClass="invalid-feedback d-block list-unstyled"/>
                    </div>
                    <button type="submit" class="btn btn-primary w-100"><i class="bi bi-box-arrow-in-right me-1"></i>Sign in</button>
                </s:form>
            </div>
        </div>
        <div class="card border-warning mt-3 shadow-sm">
            <div class="card-body small">
                <div class="fw-semibold mb-2"><i class="bi bi-cone-striped me-1"></i>Demo accounts &mdash; <span class="text-danger">demo only, synthetic data</span></div>
                <table class="table table-sm mb-0">
                    <thead><tr><th>Role</th><th>Username</th><th>Password</th></tr></thead>
                    <tbody>
                    <tr><td><span class="badge text-bg-light border">EMPLOYEE</span></td><td><code>alice</code></td><td><code>Alice@2026</code></td></tr>
                    <tr><td><span class="badge text-bg-light border">EMPLOYEE</span></td><td><code>bob</code></td><td><code>Bob@2026</code></td></tr>
                    <tr><td><span class="badge text-bg-warning">MANAGER</span></td><td><code>maria</code></td><td><code>Maria@2026</code></td></tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>
<%@ include file="../common/footer.jspf" %>
