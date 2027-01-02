<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="currentLang" value="${empty sessionScope.lang ? 'fr' : sessionScope.lang}" />
<t:layout title="Connexion" mode="guest">
    <div class="auth-screen">
        <!-- Colonne gauche (42%) : atmosphère institutionnelle + éclairage architectural -->
        <section class="auth-visual" aria-label="<fmt:message key='login.editorialAria' />">
            <svg class="auth-visual-art" viewBox="0 0 600 900" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
                <defs>
                    <linearGradient id="bc-beam" x1="0" y1="0" x2="1" y2="1">
                        <stop offset="0%" stop-color="#A98E5C" stop-opacity="0.16" />
                        <stop offset="100%" stop-color="#A98E5C" stop-opacity="0" />
                    </linearGradient>
                </defs>
                <polygon points="340,0 600,0 600,520 180,900 40,900" fill="url(#bc-beam)" />
                <line x1="48" y1="0" x2="48" y2="900" stroke="#F8FAFC" stroke-opacity="0.06" stroke-width="1" />
                <line x1="552" y1="0" x2="552" y2="900" stroke="#F8FAFC" stroke-opacity="0.05" stroke-width="1" />
                <circle cx="520" cy="140" r="220" fill="none" stroke="#A98E5C" stroke-opacity="0.14" stroke-width="1" />
                <circle cx="520" cy="140" r="320" fill="none" stroke="#F8FAFC" stroke-opacity="0.05" stroke-width="1" />
            </svg>

            <div class="auth-visual-top">
                <a class="auth-brand" href="<c:url value='/login'/>">
                    <span class="auth-monogram" aria-hidden="true">B</span>
                    <span>
                        <span class="auth-brand-name">BankCore</span>
                        <span class="auth-brand-sub"><fmt:message key="app.privateBanking" /></span>
                    </span>
                </a>
            </div>

            <div class="auth-visual-center">
                <h1 class="auth-visual-title"><fmt:message key="login.heroTitle" /></h1>
                <p class="auth-visual-subtitle"><fmt:message key="login.heroSubtitle" /></p>
            </div>

            <div class="auth-visual-bottom">
                <span><fmt:message key="login.institutionalRef" /></span>
                <span>&copy; 2027</span>
            </div>
        </section>

        <!-- Colonne droite (58%) : barre supérieure 56px ancrée + colonne 380px -->
        <section class="auth-workspace" aria-label="<fmt:message key='login.formTitle' />">
            <header class="auth-bar">
                <a class="auth-bar-mobile-brand" href="<c:url value='/login'/>">
                    <span class="auth-monogram" aria-hidden="true">B</span>
                    <span>
                        <span class="auth-brand-name">BankCore</span>
                        <span class="auth-brand-sub"><fmt:message key="app.privateBanking" /></span>
                    </span>
                </a>

                <div class="auth-bar-controls">
                    <div class="auth-lang" role="group" aria-label="<fmt:message key='nav.language' />">
                        <a class="${currentLang == 'fr' ? 'is-active' : ''}" href="<c:url value='/lang?code=fr&next=/login'/>">FR</a>
                        <a class="${currentLang == 'en' ? 'is-active' : ''}" href="<c:url value='/lang?code=en&next=/login'/>">EN</a>
                    </div>
                    <button type="button"
                            data-theme-toggle="true"
                            class="auth-theme-btn"
                            aria-pressed="false"
                            aria-label="<fmt:message key='nav.toggleTheme' />"
                            title="<fmt:message key='nav.toggleTheme' />">
                        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>
                    </button>
                </div>
            </header>

            <div class="auth-body">
                <div class="auth-column">
                    <div class="auth-heading">
                        <h2><fmt:message key="login.formTitle" /></h2>
                        <p><fmt:message key="login.formSubtitle" /></p>
                    </div>

                    <c:if test="${not empty requestScope.flashMessage}">
                        <div class="notice notice-error" role="alert">
                            <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>
                            <span><c:out value="${requestScope.flashMessage}" /></span>
                        </div>
                    </c:if>

                    <form class="auth-form" method="post" action="<c:url value='/login'/>" data-loading-form="true">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>" />

                        <div class="field">
                            <label class="field-label" for="login-username"><fmt:message key="login.usernameLabel" /></label>
                            <input id="login-username"
                                   class="input"
                                   type="text"
                                   name="username"
                                   required="required"
                                   maxlength="80"
                                   autocomplete="username"
                                   placeholder="<fmt:message key='login.usernamePlaceholder' />" />
                        </div>

                        <div class="field">
                            <div class="field-row">
                                <label class="field-label" for="login-password"><fmt:message key="login.passwordLabel" /></label>
                                <button type="button" class="link-discreet" data-modal-open="bc-help-modal">
                                    <fmt:message key="login.helpLink" />
                                </button>
                            </div>
                            <div class="input-wrap">
                                <input id="login-password"
                                       class="input"
                                       type="password"
                                       name="password"
                                       required="required"
                                       minlength="12"
                                       autocomplete="current-password"
                                       placeholder="••••••••••••" />
                                <button type="button"
                                        class="input-toggle"
                                        data-password-toggle="login-password"
                                        aria-pressed="false"
                                        aria-label="<fmt:message key='login.togglePassword' />">
                                    <svg data-eye-open="true" class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M1 12s4-7 11-7 11 7 11 7-4 7-11 7-11-7-11-7z"/><circle cx="12" cy="12" r="3"/></svg>
                                    <svg data-eye-closed="true" class="icon is-hidden" viewBox="0 0 24 24" aria-hidden="true"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94"/><path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19"/><line x1="1" y1="1" x2="23" y2="23"/></svg>
                                </button>
                            </div>
                        </div>

                        <button type="submit" class="auth-cta" aria-busy="false">
                            <span><fmt:message key="login.submit" /></span>
                        </button>
                    </form>

                    <footer class="auth-legal-footer">
                        <span><fmt:message key="login.legalNote" /></span>
                        <span><fmt:message key="login.securityLine" /></span>
                    </footer>
                </div>
            </div>
        </section>
    </div>

    <!-- Modale Assistance / Accès oublié -->
    <div id="bc-help-modal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="bc-help-title">
        <div class="modal">
            <h2 id="bc-help-title"><fmt:message key="login.helpModalTitle" /></h2>
            <p class="text-14 text-muted"><fmt:message key="login.helpModalBody" /></p>
            <div class="modal-footer">
                <button type="button" class="btn btn-primary" data-modal-close="true"><fmt:message key="common.close" /></button>
            </div>
        </div>
    </div>
</t:layout>
