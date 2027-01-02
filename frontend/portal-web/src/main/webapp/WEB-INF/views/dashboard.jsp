<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Tableau de bord">
    <div class="stack-3">
        <!-- Carte Patrimoine & Actions rapides -->
        <section class="card card-private" aria-label="Synthèse patrimoniale">
            <div class="card-header">
                <div>
                    <div class="balance-label"><fmt:message key="dashboard.balanceLabel" /></div>
                    <div class="balance-value" data-maskable="true">485 250,00 MAD</div>
                    <p class="text-muted"><fmt:message key="dashboard.welcome" /> &mdash; <fmt:message key="dashboard.subtitle" /></p>
                </div>
                <c:if test="${not empty sessionScope.AUTH_USER}">
                    <span class="badge badge-gold">
                        <c:out value="${sessionScope.AUTH_USER}" /> &middot; <c:out value="${sessionScope.AUTH_ROLE}" />
                    </span>
                </c:if>
            </div>

            <div class="topbar-actions">
                <c:if test="${sessionScope.AUTH_ROLE != 'COMPTABLE'}">
                    <a class="btn btn-gold" href="<c:url value='/transfers'/>">
                        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M17 3l4 4-4 4"/><path d="M3 7h18"/></svg>
                        <span><fmt:message key="dashboard.actionTransfer" /></span>
                    </a>
                </c:if>
                <c:if test="${sessionScope.AUTH_ROLE == 'CONSEILLER' or sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE' or sessionScope.AUTH_ROLE == 'ANALYSTE_RISQUE' or sessionScope.AUTH_ROLE == 'ADMIN'}">
                    <a class="btn btn-ghost" href="<c:url value='/credits'/>">
                        <span><fmt:message key="dashboard.actionCredit" /></span>
                    </a>
                </c:if>
                <c:if test="${sessionScope.AUTH_ROLE == 'ADMIN' or sessionScope.AUTH_ROLE == 'ANALYSTE_RISQUE' or sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE'}">
                    <a class="btn btn-ghost" href="<c:url value='/audit'/>">
                        <span><fmt:message key="dashboard.actionStatement" /></span>
                    </a>
                </c:if>
            </div>
        </section>

        <!-- Indicateurs clés -->
        <section class="grid-3" aria-label="Indicateurs de synthèse">
            <article class="card">
                <h3><fmt:message key="dashboard.kpiLimit" /></h3>
                <div class="amount" data-maskable="true">20 000,00 MAD / jour</div>
                <p class="field-hint">Double validation &gt; 50 000 MAD (RM-06)</p>
            </article>
            <article class="card">
                <h3><fmt:message key="dashboard.kpiCredit" /></h3>
                <div class="amount" data-maskable="true">40 % / 45 %</div>
                <p class="field-hint">Scoring SOAP Banque centrale (RM-02 / RM-03)</p>
            </article>
            <article class="card">
                <h3><fmt:message key="dashboard.kpiSecurity" /></h3>
                <div class="amount">Keycloak OIDC &middot; RM-08</div>
                <p class="field-hint">Journal append-only &amp; verrou pessimiste (RM-07)</p>
            </article>
        </section>

        <!-- Dernières transactions filtrables -->
        <section class="card" aria-label="Dernières transactions">
            <div class="card-header">
                <div>
                    <h2><fmt:message key="dashboard.recentTransactions" /></h2>
                    <p class="field-hint"><fmt:message key="dashboard.recentSubtitle" /></p>
                </div>
            </div>

            <div class="table-toolbar">
                <div class="search-box">
                    <label class="skip-link" for="bc-tx-search">Rechercher une transaction</label>
                    <input type="text" id="bc-tx-search" class="input" placeholder="Rechercher un libellé, bénéficiaire ou référence..." />
                </div>
                <div class="filter-pills" role="group" aria-label="Filtrer par type d'opération">
                    <button type="button" class="filter-pill is-active" data-tx-filter="ALL"><fmt:message key="dashboard.filterAll" /></button>
                    <button type="button" class="filter-pill" data-tx-filter="CREDIT"><fmt:message key="dashboard.filterCredit" /></button>
                    <button type="button" class="filter-pill" data-tx-filter="DEBIT"><fmt:message key="dashboard.filterDebit" /></button>
                </div>
            </div>

            <div class="table-wrap">
                <table class="table">
                    <thead>
                        <tr>
                            <th>Date</th>
                            <th>Libellé</th>
                            <th>Type</th>
                            <th class="col-right">Montant</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr data-tx-row="true" data-tx-type="CREDIT">
                            <td class="text-muted">02/01/2027</td>
                            <td><strong>Virement entrant &mdash; Salaire</strong><div class="field-hint">REF-2027-0102-A</div></td>
                            <td><span class="badge badge-credit">Crédit</span></td>
                            <td class="col-right amount amount-credit" data-maskable="true">+ 28 500,00 MAD</td>
                        </tr>
                        <tr data-tx-row="true" data-tx-type="DEBIT">
                            <td class="text-muted">01/01/2027</td>
                            <td><strong>Virement externe &mdash; Gestion Patrimoine</strong><div class="field-hint">RM-06 · Bénéficiaire vérifié</div></td>
                            <td><span class="badge badge-debit">Débit</span></td>
                            <td class="col-right amount amount-debit" data-maskable="true">&minus; 8 400,00 MAD</td>
                        </tr>
                        <tr data-tx-row="true" data-tx-type="DEBIT">
                            <td class="text-muted">29/12/2026</td>
                            <td><strong>Échéance crédit immobilier</strong><div class="field-hint">RM-02 · Prélèvement mensuel</div></td>
                            <td><span class="badge badge-debit">Débit</span></td>
                            <td class="col-right amount amount-debit" data-maskable="true">&minus; 6 120,00 MAD</td>
                        </tr>
                        <tr data-tx-row="true" data-tx-type="CREDIT">
                            <td class="text-muted">24/12/2026</td>
                            <td><strong>Coupons obligations d'État</strong><div class="field-hint">Portefeuille Épargne Privée</div></td>
                            <td><span class="badge badge-credit">Crédit</span></td>
                            <td class="col-right amount amount-credit" data-maskable="true">+ 4 250,00 MAD</td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <div id="bc-tx-empty" class="empty-state is-hidden" role="status">
                <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
                <p><fmt:message key="dashboard.emptyTransactions" /></p>
            </div>
        </section>
    </div>
</t:layout>
