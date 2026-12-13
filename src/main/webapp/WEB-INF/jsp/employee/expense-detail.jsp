<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<s:set var="pageTitle" value="'Expense details'"/>
<%@ include file="../common/header.jspf" %>
<nav aria-label="breadcrumb"><ol class="breadcrumb">
    <li class="breadcrumb-item"><a href="<s:url action='expenses'/>">My expenses</a></li>
    <li class="breadcrumb-item active">#<s:property value="expense.id"/></li>
</ol></nav>
<%@ include file="../common/expense-body.jspf" %>
<%@ include file="../common/footer.jspf" %>
