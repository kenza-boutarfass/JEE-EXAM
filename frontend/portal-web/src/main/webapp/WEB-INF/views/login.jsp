<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="currentLang" value="${empty sessionScope.lang ? 'fr' : sessionScope.lang}" />
<t:layout title="Espace Privé" mode="guest">
    <div class="auth-screen">
        <!-- Panneau gauche (42%) : Bleu Nuit Impérial & Courbes Orbitales -->
        <section class="auth-visual" aria-label="<fmt:message key='login.editorialAria' />">
            <svg class="auth-orbital-svg" viewBox="0 0 640 960" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
                <defs>
                    <linearGradient id="bc-gold-arc" x1="0%" y1="0%" x2="100%" y2="100%">
                        <stop offset="0%" stop-color="#C5A870" stop-opacity="0.28" />
                        <stop offset="60%" stop-color="#C5A870" stop-opacity="0.06" />
                        <stop offset="100%" stop-color="#C5A870" stop-opacity="0" />
                    </linearGradient>
                </defs>
                <circle cx="560" cy="180" r="240" fill="none" stroke="url(#bc-gold-arc)" stroke-width="1" />
                <circle cx="560" cy="180" r="360" fill="none" stroke="#C5A870" stroke-opacity="0.09" stroke-width="1" />
                <circle cx="560" cy="180" r="480" fill="none" stroke="#F8F5EE" stroke-opacity="0.04" stroke-width="1" />
                <ellipse cx="140" cy="780" rx="340" ry="210" fill="none" stroke="#C5A870" stroke-opacity="0.08" stroke-width="1" transform="rotate(-18 140 780)" />
                <line x1="48" y1="0" x2="48" y2="960" stroke="#F8F5EE" stroke-opacity="0.04" stroke-width="1" />
            </svg>

            <div class="auth-visual-top">
                <a class="auth-brand" href="<c:url value='/login'/>">
                    <svg class="auth-monogram-svg" viewBox="0 0 48 48" aria-hidden="true">
                        <rect x="8" y="8" width="32" height="32" fill="none" stroke="#C5A870" stroke-width="1.35" />
                        <rect x="8" y="8" width="32" height="32" fill="none" stroke="#C5A870" stroke-width="1.35" transform="rotate(45 24 24)" />
                        <text x="24" y="30" text-anchor="middle" fill="#C5A870" font-family="Cormorant Garamond, Playfair Display, Georgia, serif" font-size="20" font-weight="600">B</text>
                    </svg>
                    <span>
                        <span class="auth-brand-name">BankCore</span>
                        <span class="auth-brand-sub"><fmt:message key="app.privateBanking" /></span>
                    </span>
                </a>
            </div>

            <div class="auth-visual-center">
                <h1 class="auth-visual-title"><fmt:message key="login.heroTitle" /></h1>
                <hr class="auth-gold-rule" aria-hidden="true" />
                <p class="auth-visual-subtitle"><fmt:message key="login.heroSubtitle" /></p>
            </div>

            <div class="auth-visual-bottom">
                <div class="auth-inst-line">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/><path d="M9 12l2 2 4-4"/></svg>
                    <span><fmt:message key="login.institutionalRef" /></span>
                </div>
                <div class="auth-copyright"><fmt:message key="login.copyright" /></div>
            </div>
        </section>

        <!-- Panneau droit (58%) : Ivoire #FBFBFA + Topbar pill + Carte 420px -->
        <section class="auth-workspace" aria-label="<fmt:message key='login.formTitle' />">
            <header class="auth-bar">
                <a class="auth-bar-mobile-brand" href="<c:url value='/login'/>">
                    <svg class="auth-monogram-svg" viewBox="0 0 48 48" aria-hidden="true">
                        <rect x="8" y="8" width="32" height="32" fill="none" stroke="#B2955E" stroke-width="1.35" />
                        <rect x="8" y="8" width="32" height="32" fill="none" stroke="#B2955E" stroke-width="1.35" transform="rotate(45 24 24)" />
                        <text x="24" y="30" text-anchor="middle" fill="#B2955E" font-family="Cormorant Garamond, Playfair Display, Georgia, serif" font-size="20" font-weight="600">B</text>
                    </svg>
                    <span>
                        <span class="auth-brand-name">BankCore</span>
                        <span class="auth-brand-sub"><fmt:message key="app.privateBanking" /></span>
                    </span>
                </a>

                <div class="auth-bar-controls">
                    <div class="auth-lang-pill" role="group" aria-label="<fmt:message key='nav.language' />">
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
                <div class="auth-card-private">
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
                            <div class="auth-input-wrap">
                                <span class="auth-input-icon" aria-hidden="true">
                                    <svg class="icon" viewBox="0 0 24 24"><path d="M21 2l-2 2m-7.61 7.61a5.5 5.5 0 1 1-7.778 7.778 5.5 5.5 0 0 1 7.777-7.777zm0 0L15.5 7.5m0 0l3 3L22 7l-3-3m-3.5 3.5L19 4"/></svg>
                                </span>
                                <input id="login-username"
                                       class="input"
                                       type="text"
                                       name="username"
                                       required="required"
                                       maxlength="80"
                                       autocomplete="username"
                                       placeholder="<fmt:message key='login.usernamePlaceholder' />" />
                            </div>
                        </div>

                        <div class="field">
                            <div class="field-row">
                                <label class="field-label" for="login-password"><fmt:message key="login.passwordLabel" /></label>
                                <button type="button" class="auth-help-link" data-modal-open="bc-help-modal">
                                    <fmt:message key="login.helpLink" />
                                </button>
                            </div>
                            <div class="auth-input-wrap">
                                <input id="login-password"
                                       class="input input-password"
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

                        <button type="submit" class="auth-cta-btn" aria-busy="false">
                            <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                            <span><fmt:message key="login.submit" /></span>
                        </button>
                    </form>

                    <footer class="auth-card-bottom">
                        <div class="auth-tls-line"><fmt:message key="login.tlsCertified" /></div>
                        <div class="auth-micro-links">
                            <button type="button" data-modal-open="bc-help-modal"><fmt:message key="login.legalLink" /></button>
                            <span aria-hidden="true">&bull;</span>
                            <button type="button" data-modal-open="bc-help-modal"><fmt:message key="login.privacyLink" /></button>
                            <span aria-hidden="true">&bull;</span>
                            <button type="button" data-modal-open="bc-help-modal"><fmt:message key="login.clientSupportLink" /></button>
                        </div>
                    </footer>
                </div>
            </div>
        </section>
    </div>

    <!-- Modale Assistance & Informations réglementaires -->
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
