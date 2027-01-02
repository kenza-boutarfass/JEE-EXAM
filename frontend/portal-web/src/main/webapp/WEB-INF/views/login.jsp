<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Connexion">
    <section class="card auth-card" aria-label="Authentification Keycloak">
        <div class="card-header">
            <span class="badge badge-gold">
                <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                <span>Keycloak OIDC &middot; Realm bankcore</span>
            </span>
        </div>

        <h1>Accès Banque Privée</h1>
        <p class="text-muted">Authentifiez-vous avec votre identifiant professionnel ou client.</p>

        <form method="post" action="<c:url value='/login'/>" data-loading-form="true" class="stack-2">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>" />

            <div class="field">
                <label class="field-label" for="login-username">Identifiant</label>
                <input id="login-username" class="input" type="text" name="username" required maxlength="80" autocomplete="username" placeholder="ex. directeur-demo" />
            </div>

            <div class="field">
                <label class="field-label" for="login-password">Mot de passe</label>
                <input id="login-password" class="input" type="password" name="password" required minlength="12" autocomplete="current-password" placeholder="••••••••••••" />
                <span class="field-hint">12 caractères minimum &middot; verrouillage automatique après 5 échecs (S-05)</span>
            </div>

            <button type="submit" class="btn btn-primary">
                <span>Se connecter</span>
            </button>
        </form>
    </section>
</t:layout>
