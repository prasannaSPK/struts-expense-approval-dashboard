<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<% response.setStatus(403); %>
<s:set var="pageTitle" value="'Access denied'"/>
<%@ include file="../common/header.jspf" %>
<div class="text-center py-5">
    <i class="bi bi-shield-lock display-1 text-secondary"></i>
    <h1 class="h3 mt-3">Access denied</h1>
    <p class="text-muted">You do not have permission to view or change this resource. The attempt has been logged.</p>
    <a class="btn btn-primary" href="<s:url value='/'/>"><i class="bi bi-house me-1"></i>Back to dashboard</a>
</div>
<%@ include file="../common/footer.jspf" %>
