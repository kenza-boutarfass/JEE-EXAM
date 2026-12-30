<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Transfers">
    <h1><fmt:message key="transfers.title" /></h1>
    <form method="post" action="<c:url value='/transfers'/>">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>" />
        <label><fmt:message key="transfers.beneficiary" />:
            <input type="text" name="beneficiary" required maxlength="80" />
        </label>
        <label><fmt:message key="transfers.amount" />:
            <input type="number" name="amount" step="0.01" min="0.01" required />
        </label>
        <button type="submit"><fmt:message key="transfers.submit" /></button>
    </form>
</t:layout>
