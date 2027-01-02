<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Dashboard">
    <div class="card hero">
        <h1><fmt:message key="dashboard.welcome" /></h1>
        <p><fmt:message key="dashboard.subtitle" /></p>
        <c:if test="${not empty sessionScope.AUTH_USER}">
            <p class="hero-session">
                Session active : <strong><c:out value="${sessionScope.AUTH_USER}" /></strong>
                (<c:out value="${sessionScope.AUTH_ROLE}" />) &mdash; Keycloak OIDC
            </p>
        </c:if>
    </div>

    <div class="grid">
        <div class="kpi-card">
            <h3>Virements &amp; RM-01 / RM-06 / RM-07</h3>
            <div class="kpi-val">Verrou pessimiste</div>
            <a href="<c:url value='/transfers'/>">Accéder aux virements &rarr;</a>
        </div>
        <div class="kpi-card">
            <h3>Crédits &amp; Scoring RM-02 / RM-03</h3>
            <div class="kpi-val">40% / 45% + SOAP</div>
            <a href="<c:url value='/credits'/>">Simuler / gérer les crédits &rarr;</a>
        </div>
        <div class="kpi-card">
            <h3>Administration &amp; Délégations</h3>
            <div class="kpi-val">7 rôles RBAC</div>
            <a href="<c:url value='/admin'/>">Ouvrir l'administration &rarr;</a>
        </div>
        <div class="kpi-card">
            <h3>Audit Immuable RM-08</h3>
            <div class="kpi-val">Append-Only</div>
            <a href="<c:url value='/audit'/>">Consulter le journal d'audit &rarr;</a>
        </div>
    </div>
</t:layout>
