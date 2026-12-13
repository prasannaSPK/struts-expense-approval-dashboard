<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<% response.setStatus(404); %>
<s:set var="pageTitle" value="'Not found'"/>
<%@ include file="../common/header.jspf" %>
<div class="text-center py-5">
    <i class="bi bi-question-circle display-1 text-secondary"></i>
    <h1 class="h3 mt-3">Not found</h1>
    <p class="text-muted">The page or expense you are looking for does not exist.</p>
    <a class="btn btn-primary" href="<s:url value='/'/>"><i class="bi bi-house me-1"></i>Back to dashboard</a>
</div>
<%@ include file="../common/footer.jspf" %>
