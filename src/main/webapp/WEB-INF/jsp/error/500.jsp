<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<% response.setStatus(500); %>
<s:set var="pageTitle" value="'Something went wrong'"/>
<%@ include file="../common/header.jspf" %>
<div class="text-center py-5">
    <i class="bi bi-bug display-1 text-secondary"></i>
    <h1 class="h3 mt-3">Something went wrong</h1>
    <p class="text-muted">An unexpected error occurred. Please try again; if it persists, contact support.</p>
    <a class="btn btn-primary" href="<s:url value='/'/>"><i class="bi bi-house me-1"></i>Back to dashboard</a>
</div>
<%@ include file="../common/footer.jspf" %>
