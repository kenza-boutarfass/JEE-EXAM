<%@ tag pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="mode" required="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<fmt:setLocale value="${empty sessionScope.lang ? 'fr' : sessionScope.lang}" scope="request" />
<fmt:setBundle basename="i18n.messages" scope="request" />
<c:set var="currentPath" value="${pageContext.request.servletPath}" />
<c:set var="currentLang" value="${empty sessionScope.lang ? 'fr' : sessionScope.lang}" />
<c:set var="isAuthenticated" value="${not empty sessionScope.AUTH_USER and not empty sessionScope.AUTH_ROLE}" />
<c:set var="useGuestLayout" value="${mode == 'guest' or not isAuthenticated or currentPath == '/login'}" />
<!DOCTYPE html>
<html lang="<c:out value='${currentLang}'/>">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title><c:out value="${title}" /> &mdash; <fmt:message key="app.title" /></title>
    <link rel="stylesheet" href="<c:url value='/assets/tokens.css'/>" />
    <link rel="stylesheet" href="<c:url value='/assets/components.css'/>" />
    <c:if test="${useGuestLayout}">
        <link rel="stylesheet" href="<c:url value='/assets/auth.css'/>" />
    </c:if>
    <script src="<c:url value='/assets/portal.js'/>" defer="defer"></script>
</head>
<body>
<a class="skip-link" href="#main-content"><fmt:message key="nav.skipToContent" /></a>

<c:choose>
    <%-- ================================================================
         INSTITUTIONAL AUTH LAYOUT : 100dvh, zéro sidebar, zéro élément privé
         ================================================================ --%>
    <c:when test="${useGuestLayout}">
        <main id="main-content">
            <jsp:doBody />
        </main>
    </c:when>

    <%-- ================================================================
         AUTHENTICATED APP LAYOUT : Sidebar + Topbar + Mobile Bottom Bar
         ================================================================ --%>
    <c:otherwise>
        <div class="app-shell">
            <aside class="sidebar" aria-label="<fmt:message key='nav.primaryAria' />">
                <a class="sidebar-brand" href="<c:url value='/dashboard'/>">
                    <svg width="36" height="36" viewBox="0 0 48 48" aria-hidden="true">
                        <rect x="8" y="8" width="32" height="32" fill="none" stroke="#C5A870" stroke-width="1.35" />
                        <rect x="8" y="8" width="32" height="32" fill="none" stroke="#C5A870" stroke-width="1.35" transform="rotate(45 24 24)" />
                        <text x="24" y="30" text-anchor="middle" fill="#C5A870" font-family="Cormorant Garamond, Playfair Display, Georgia, serif" font-size="20" font-weight="600">B</text>
                    </svg>
                    <span>
                        <span class="brand-wordmark">BankCore</span>
                        <span class="brand-division"><fmt:message key="app.privateBanking" /></span>
                    </span>
                </a>

                <nav class="sidebar-nav">
                    <a class="nav-link ${currentPath == '/dashboard' ? 'is-active' : ''}" href="<c:url value='/dashboard'/>">
                        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="3" width="7" height="9" rx="1"/><rect x="14" y="3" width="7" height="5" rx="1"/><rect x="14" y="12" width="7" height="9" rx="1"/><rect x="3" y="16" width="7" height="5" rx="1"/></svg>
                        <span><fmt:message key="nav.dashboard" /></span>
                    </a>

                    <c:if test="${sessionScope.AUTH_ROLE == 'CLIENT' or sessionScope.AUTH_ROLE == 'CONSEILLER' or sessionScope.AUTH_ROLE == 'CAISSIER' or sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE'}">
                        <a class="nav-link ${currentPath == '/transfers' ? 'is-active' : ''}" href="<c:url value='/transfers'/>">
                            <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M17 3l4 4-4 4"/><path d="M3 7h18"/><path d="M7 21l-4-4 4-4"/><path d="M21 17H3"/></svg>
                            <span>
                                <c:choose>
                                    <c:when test="${sessionScope.AUTH_ROLE == 'CAISSIER'}">Guichet espèces</c:when>
                                    <c:when test="${sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE'}">Double validation</c:when>
                                    <c:otherwise><fmt:message key="nav.transfers" /></c:otherwise>
                                </c:choose>
                            </span>
                        </a>
                    </c:if>

                    <c:if test="${sessionScope.AUTH_ROLE == 'CLIENT' or sessionScope.AUTH_ROLE == 'CONSEILLER' or sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE' or sessionScope.AUTH_ROLE == 'ANALYSTE_RISQUE'}">
                        <a class="nav-link ${currentPath == '/credits' ? 'is-active' : ''}" href="<c:url value='/credits'/>">
                            <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M3 21h18"/><path d="M5 21V7l7-4 7 4v14"/><path d="M9 21v-6h6v6"/></svg>
                            <span>
                                <c:choose>
                                    <c:when test="${sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE'}">Décisions crédit</c:when>
                                    <c:when test="${sessionScope.AUTH_ROLE == 'ANALYSTE_RISQUE'}">Analyse risque</c:when>
                                    <c:otherwise><fmt:message key="nav.credits" /></c:otherwise>
                                </c:choose>
                            </span>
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
                </nav>

                <div class="sidebar-footer">
                    <div class="user-pill">
                        <span class="user-avatar" aria-hidden="true"><c:out value="${fn:substring(sessionScope.AUTH_USER, 0, 2)}" /></span>
                        <div class="user-meta">
                            <span class="user-name"><c:out value="${sessionScope.AUTH_USER}" /></span>
                            <span class="user-role"><c:out value="${sessionScope.AUTH_ROLE}" /></span>
                        </div>
                    </div>
                    <a class="sidebar-logout" href="<c:url value='/login'/>" title="<fmt:message key='nav.switchAccount' />" aria-label="<fmt:message key='nav.switchAccount' />">
                        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/></svg>
                    </a>
                </div>
            </aside>

            <div class="app-main">
                <header class="topbar">
                    <span class="topbar-title"><c:out value="${title}" /></span>

                    <div class="topbar-actions">
                        <button type="button" id="bc-privacy-toggle" class="btn btn-ghost btn-sm" aria-pressed="false">
                            <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M1 12s4-7 11-7 11 7 11 7-4 7-11 7-11-7-11-7z"/><circle cx="12" cy="12" r="3"/></svg>
                            <span><fmt:message key="nav.hideAmounts" /></span>
                        </button>

                        <div class="segmented" role="group" aria-label="<fmt:message key='nav.language' />">
                            <a class="${currentLang == 'fr' ? 'is-active' : ''}" href="<c:url value='/lang?code=fr&next=${currentPath}'/>">FR</a>
                            <a class="${currentLang == 'en' ? 'is-active' : ''}" href="<c:url value='/lang?code=en&next=${currentPath}'/>">EN</a>
                        </div>

                        <button type="button" data-theme-toggle="true" class="icon-ghost" aria-pressed="false" aria-label="<fmt:message key='nav.toggleTheme' />" title="<fmt:message key='nav.toggleTheme' />">
                            <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>
                        </button>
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

        <nav class="mobile-nav" aria-label="<fmt:message key='nav.mobileAria' />">
            <a class="${currentPath == '/dashboard' ? 'is-active' : ''}" href="<c:url value='/dashboard'/>">
                <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="3" width="7" height="9" rx="1"/><rect x="14" y="3" width="7" height="5" rx="1"/><rect x="14" y="12" width="7" height="9" rx="1"/><rect x="3" y="16" width="7" height="5" rx="1"/></svg>
                <span><fmt:message key="nav.dashboard" /></span>
            </a>
            <c:if test="${sessionScope.AUTH_ROLE != 'COMPTABLE' and sessionScope.AUTH_ROLE != 'ANALYSTE_RISQUE'}">
                <a class="${currentPath == '/transfers' ? 'is-active' : ''}" href="<c:url value='/transfers'/>">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M17 3l4 4-4 4"/><path d="M3 7h18"/><path d="M7 21l-4-4 4-4"/><path d="M21 17H3"/></svg>
                    <span><fmt:message key="nav.transfers" /></span>
                </a>
            </c:if>
            <c:if test="${sessionScope.AUTH_ROLE == 'CLIENT' or sessionScope.AUTH_ROLE == 'CONSEILLER' or sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE' or sessionScope.AUTH_ROLE == 'ANALYSTE_RISQUE'}">
                <a class="${currentPath == '/credits' ? 'is-active' : ''}" href="<c:url value='/credits'/>">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M3 21h18"/><path d="M5 21V7l7-4 7 4v14"/></svg>
                    <span><fmt:message key="nav.credits" /></span>
                </a>
            </c:if>
            <c:if test="${sessionScope.AUTH_ROLE == 'ADMIN' or sessionScope.AUTH_ROLE == 'ANALYSTE_RISQUE' or sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE'}">
                <a class="${currentPath == '/audit' ? 'is-active' : ''}" href="<c:url value='/audit'/>">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>
                    <span><fmt:message key="nav.audit" /></span>
                </a>
            </c:if>
        </nav>
    </c:otherwise>
</c:choose>
</body>
</html>
