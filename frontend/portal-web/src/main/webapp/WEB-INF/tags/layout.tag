<%@ tag pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="title" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="${empty sessionScope.lang ? 'fr' : sessionScope.lang}" scope="request" />
<fmt:setBundle basename="i18n.messages" scope="request" />
<!DOCTYPE html>
<html lang="<c:out value='${empty sessionScope.lang ? "fr" : sessionScope.lang}'/>">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title><c:out value="${title}" /> - <fmt:message key="app.title" /></title>
    <link rel="stylesheet" href="<c:url value='/assets/portal.css'/>" />
</head>
<body>
<header>
    <nav>
        <a class="brand" href="<c:url value='/dashboard'/>">BankCore</a>
        <a href="<c:url value='/dashboard'/>"><fmt:message key="nav.dashboard" /></a>
        <c:if test="${sessionScope.AUTH_ROLE != 'COMPTABLE'}">
            <a href="<c:url value='/transfers'/>"><fmt:message key="nav.transfers" /></a>
        </c:if>
        <c:if test="${sessionScope.AUTH_ROLE == 'CONSEILLER' or sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE' or sessionScope.AUTH_ROLE == 'ANALYSTE_RISQUE' or sessionScope.AUTH_ROLE == 'ADMIN'}">
            <a href="<c:url value='/credits'/>"><fmt:message key="nav.credits" /></a>
        </c:if>
        <c:if test="${sessionScope.AUTH_ROLE == 'ADMIN' or sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE'}">
            <a href="<c:url value='/admin'/>"><fmt:message key="nav.admin" /></a>
        </c:if>
        <c:if test="${sessionScope.AUTH_ROLE == 'ADMIN' or sessionScope.AUTH_ROLE == 'ANALYSTE_RISQUE' or sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE'}">
            <a href="<c:url value='/audit'/>"><fmt:message key="nav.audit" /></a>
        </c:if>
        <span class="nav-right">
            <c:if test="${not empty sessionScope.AUTH_USER}">
                <span class="role-badge"><c:out value="${sessionScope.AUTH_USER}" /> &middot; <c:out value="${sessionScope.AUTH_ROLE}" /></span>
            </c:if>
            <a href="<c:url value='/login'/>">Connexion</a>
            <a href="<c:url value='/lang?code=fr'/>">FR</a>
            <a href="<c:url value='/lang?code=en'/>">EN</a>
        </span>
    </nav>
</header>
<main>
    <c:if test="${not empty requestScope.flashMessage}">
        <p role="status"><c:out value="${requestScope.flashMessage}" /></p>
    </c:if>
    <jsp:doBody />
</main>
</body>
</html>
