<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Credits">
    <h1><fmt:message key="credits.title" /></h1>
    <form method="post" action="<c:url value='/credits'/>">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>" />
        <label><fmt:message key="credits.principal" />:
            <input type="number" name="principal" step="0.01" min="100.00" required />
        </label>
        <label><fmt:message key="credits.months" />:
            <input type="number" name="months" min="1" max="360" required />
        </label>
        <button type="submit"><fmt:message key="credits.submit" /></button>
    </form>
</t:layout>
