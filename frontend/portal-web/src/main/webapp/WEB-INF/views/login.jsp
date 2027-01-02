<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Connexion" mode="guest">
    <div class="auth-split">
        <!-- Colonne éditoriale rassurante -->
        <section class="auth-editorial" aria-label="<fmt:message key='login.editorialAria' />">
            <div class="auth-editorial-inner">
                <div class="auth-kicker"><fmt:message key="app.privateBanking" /></div>
                <h1><fmt:message key="login.heroTitle" /></h1>
                <p class="auth-lead"><fmt:message key="login.heroSubtitle" /></p>

                <ul class="auth-pillars">
                    <li class="auth-pillar">
                        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/><path d="M9 12l2 2 4-4"/></svg>
                        <div>
                            <strong><fmt:message key="login.pillar1Title" /></strong>
                            <span><fmt:message key="login.pillar1Desc" /></span>
                        </div>
                    </li>
                    <li class="auth-pillar">
                        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                        <div>
                            <strong><fmt:message key="login.pillar2Title" /></strong>
                            <span><fmt:message key="login.pillar2Desc" /></span>
                        </div>
                    </li>
                    <li class="auth-pillar">
                        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
                        <div>
                            <strong><fmt:message key="login.pillar3Title" /></strong>
                            <span><fmt:message key="login.pillar3Desc" /></span>
                        </div>
                    </li>
                </ul>
            </div>
        </section>

        <!-- Colonne formulaire de connexion -->
        <section class="auth-panel" aria-label="<fmt:message key='login.formTitle' />">
            <div class="auth-card">
                <div class="auth-card-header">
                    <h2><fmt:message key="login.formTitle" /></h2>
                    <p class="text-14 text-muted"><fmt:message key="login.formSubtitle" /></p>
                </div>

                <c:if test="${not empty requestScope.flashMessage}">
                    <div class="notice notice-error" role="alert">
                        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>
                        <span><c:out value="${requestScope.flashMessage}" /></span>
                    </div>
                </c:if>

                <form method="post" action="<c:url value='/login'/>" data-loading-form="true" class="stack-2">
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
                            <button type="button" class="link-subtle text-12" data-modal-open="bc-help-modal">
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
                        <span class="field-hint"><fmt:message key="login.passwordRule" /></span>
                    </div>

                    <button type="submit" class="btn btn-primary btn-full">
                        <span><fmt:message key="login.submit" /></span>
                    </button>
                </form>

                <div class="auth-card-footer">
                    <span><fmt:message key="login.secureSession" /></span>
                    <span>BankCore</span>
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
