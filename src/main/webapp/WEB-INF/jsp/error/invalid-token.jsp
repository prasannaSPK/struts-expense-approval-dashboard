<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<% response.setStatus(409); %>
<s:set var="pageTitle" value="'Duplicate or expired form submission'"/>
<%@ include file="../common/header.jspf" %>
<div class="text-center py-5">
    <i class="bi bi-arrow-repeat display-1 text-secondary"></i>
    <h1 class="h3 mt-3">Duplicate or expired form submission</h1>
    <p class="text-muted">This form was already submitted or has expired, so it was ignored to prevent a duplicate action. Please reload the page and try again.</p>
    <a class="btn btn-primary" href="<s:url value='/'/>"><i class="bi bi-house me-1"></i>Back to dashboard</a>
</div>
<%@ include file="../common/footer.jspf" %>
