<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Login">
    <h1>Connexion Keycloak (Realm bankcore)</h1>
    <form method="post" action="<c:url value='/login'/>">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>" />
        <label>Utilisateur :
            <input type="text" name="username" required maxlength="80" />
        </label>
        <label>Mot de passe :
            <input type="password" name="password" required minlength="12" />
        </label>
        <button type="submit">Se connecter</button>
    </form>
</t:layout>
