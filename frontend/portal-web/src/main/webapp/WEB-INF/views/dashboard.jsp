<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Dashboard">
    <h1><fmt:message key="dashboard.welcome" /></h1>
    <p><fmt:message key="dashboard.subtitle" /></p>
    <c:if test="${not empty sessionScope.AUTH_USER}">
        <p>Utilisateur : <c:out value="${sessionScope.AUTH_USER}" /> (<c:out value="${sessionScope.AUTH_ROLE}" />)</p>
    </c:if>
</t:layout>
