<%@ tag pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="title" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="${empty sessionScope.lang ? 'fr' : sessionScope.lang}" scope="request" />
<fmt:setBundle basename="i18n.messages" scope="request" />
<c:set var="currentPath" value="${pageContext.request.servletPath}" />
<c:set var="currentLang" value="${empty sessionScope.lang ? 'fr' : sessionScope.lang}" />
<!DOCTYPE html>
<html lang="<c:out value='${currentLang}'/>">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title><c:out value="${title}" /> &mdash; <fmt:message key="app.title" /></title>
    <link rel="stylesheet" href="<c:url value='/assets/tokens.css'/>" />
    <link rel="stylesheet" href="<c:url value='/assets/components.css'/>" />
    <script src="<c:url value='/assets/portal.js'/>" defer="defer"></script>
</head>
<body>
<a class="skip-link" href="#main-content">Aller au contenu principal</a>

<div class="app-shell">
    <!-- Barre latérale (ordinateur & tablette) -->
    <aside class="sidebar" aria-label="Navigation principale">
        <a class="sidebar-brand" href="<c:url value='/dashboard'/>">
            <span class="brand-mark" aria-hidden="true">B</span>
            <span>
                <span class="brand-name">BankCore</span>
                <span class="brand-sub">Banque Privée</span>
            </span>
        </a>

        <nav class="sidebar-nav">
            <a class="nav-link ${currentPath == '/dashboard' ? 'is-active' : ''}" href="<c:url value='/dashboard'/>">
                <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="3" width="7" height="9" rx="1"/><rect x="14" y="3" width="7" height="5" rx="1"/><rect x="14" y="12" width="7" height="9" rx="1"/><rect x="3" y="16" width="7" height="5" rx="1"/></svg>
                <span><fmt:message key="nav.dashboard" /></span>
            </a>

            <c:if test="${sessionScope.AUTH_ROLE != 'COMPTABLE'}">
                <a class="nav-link ${currentPath == '/transfers' ? 'is-active' : ''}" href="<c:url value='/transfers'/>">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M17 3l4 4-4 4"/><path d="M3 7h18"/><path d="M7 21l-4-4 4-4"/><path d="M21 17H3"/></svg>
                    <span><fmt:message key="nav.transfers" /></span>
                </a>
            </c:if>

            <c:if test="${sessionScope.AUTH_ROLE == 'CONSEILLER' or sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE' or sessionScope.AUTH_ROLE == 'ANALYSTE_RISQUE' or sessionScope.AUTH_ROLE == 'ADMIN'}">
                <a class="nav-link ${currentPath == '/credits' ? 'is-active' : ''}" href="<c:url value='/credits'/>">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M3 21h18"/><path d="M5 21V7l7-4 7 4v14"/><path d="M9 21v-6h6v6"/></svg>
                    <span><fmt:message key="nav.credits" /></span>
                </a>
            </c:if>

            <c:if test="${sessionScope.AUTH_ROLE == 'ADMIN' or sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE'}">
                <a class="nav-link ${currentPath == '/admin' ? 'is-active' : ''}" href="<c:url value='/admin'/>">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09a1.65 1.65 0 0 0-1-1.51 1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09a1.65 1.65 0 0 0 1.51-1 1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33h.01a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82v.01a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg>
                    <span><fmt:message key="nav.admin" /></span>
                </a>
            </c:if>

            <c:if test="${sessionScope.AUTH_ROLE == 'ADMIN' or sessionScope.AUTH_ROLE == 'ANALYSTE_RISQUE' or sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE'}">
                <a class="nav-link ${currentPath == '/audit' ? 'is-active' : ''}" href="<c:url value='/audit'/>">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/><path d="M9 12l2 2 4-4"/></svg>
                    <span><fmt:message key="nav.audit" /></span>
                </a>
            </c:if>

            <a class="nav-link ${currentPath == '/login' ? 'is-active' : ''}" href="<c:url value='/login'/>">
                <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4"/><polyline points="10 17 15 12 10 7"/><line x1="15" y1="12" x2="3" y2="12"/></svg>
                <span><fmt:message key="nav.login" /></span>
            </a>
        </nav>

        <c:if test="${not empty sessionScope.AUTH_USER}">
            <div class="sidebar-footer">
                <div class="user-pill">
                    <span class="user-avatar" aria-hidden="true">BC</span>
                    <div class="user-meta">
                        <span class="user-name"><c:out value="${sessionScope.AUTH_USER}" /></span>
                        <span class="user-role"><c:out value="${sessionScope.AUTH_ROLE}" /></span>
                    </div>
                </div>
            </div>
        </c:if>
    </aside>

    <!-- Zone principale -->
    <div class="app-main">
        <header class="topbar">
            <span class="topbar-title"><c:out value="${title}" /></span>

            <div class="topbar-actions">
                <button type="button" id="bc-privacy-toggle" class="btn btn-ghost btn-sm" aria-pressed="false" title="Masquer ou afficher les montants">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M1 12s4-7 11-7 11 7 11 7-4 7-11 7-11-7-11-7z"/><circle cx="12" cy="12" r="3"/></svg>
                    <span><fmt:message key="nav.hideAmounts" /></span>
                </button>

                <button type="button" id="bc-theme-toggle" class="btn btn-ghost btn-icon" aria-pressed="false" aria-label="Basculer le mode sombre" title="Mode sombre / clair">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>
                </button>

                <div class="lang-switch" role="group" aria-label="Langue">
                    <a class="${currentLang == 'fr' ? 'is-active' : ''}" href="<c:url value='/lang?code=fr'/>">FR</a>
                    <a class="${currentLang == 'en' ? 'is-active' : ''}" href="<c:url value='/lang?code=en'/>">EN</a>
                </div>
            </div>
        </header>

        <main id="main-content" class="page-content">
            <c:if test="${not empty requestScope.flashMessage}">
                <div class="notice notice-info" role="status">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/></svg>
                    <span><c:out value="${requestScope.flashMessage}" /></span>
                </div>
            </c:if>
            <c:if test="${not empty requestScope.errorMessage}">
                <div class="notice notice-error" role="alert">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="10"/><line x1="15" y1="9" x2="9" y2="15"/><line x1="9" y1="9" x2="15" y2="15"/></svg>
                    <span><c:out value="${requestScope.errorMessage}" /></span>
                </div>
            </c:if>
            <jsp:doBody />
        </main>
    </div>
</div>

<!-- Barre inférieure (mobile) -->
<nav class="mobile-nav" aria-label="Navigation mobile">
    <a class="${currentPath == '/dashboard' ? 'is-active' : ''}" href="<c:url value='/dashboard'/>">
        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="3" width="7" height="9" rx="1"/><rect x="14" y="3" width="7" height="5" rx="1"/><rect x="14" y="12" width="7" height="9" rx="1"/><rect x="3" y="16" width="7" height="5" rx="1"/></svg>
        <span><fmt:message key="nav.dashboard" /></span>
    </a>
    <c:if test="${sessionScope.AUTH_ROLE != 'COMPTABLE'}">
        <a class="${currentPath == '/transfers' ? 'is-active' : ''}" href="<c:url value='/transfers'/>">
            <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M17 3l4 4-4 4"/><path d="M3 7h18"/><path d="M7 21l-4-4 4-4"/><path d="M21 17H3"/></svg>
            <span><fmt:message key="nav.transfers" /></span>
        </a>
    </c:if>
    <c:if test="${sessionScope.AUTH_ROLE == 'CONSEILLER' or sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE' or sessionScope.AUTH_ROLE == 'ANALYSTE_RISQUE' or sessionScope.AUTH_ROLE == 'ADMIN'}">
        <a class="${currentPath == '/credits' ? 'is-active' : ''}" href="<c:url value='/credits'/>">
            <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M3 21h18"/><path d="M5 21V7l7-4 7 4v14"/></svg>
            <span><fmt:message key="nav.credits" /></span>
        </a>
    </c:if>
    <a class="${currentPath == '/login' ? 'is-active' : ''}" href="<c:url value='/login'/>">
        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4"/><polyline points="10 17 15 12 10 7"/><line x1="15" y1="12" x2="3" y2="12"/></svg>
        <span><fmt:message key="nav.login" /></span>
    </a>
</nav>
</body>
</html>
