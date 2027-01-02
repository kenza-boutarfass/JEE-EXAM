<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Crédits">
    <div class="stack-3">
        <c:choose>
            <%-- DIRECTEUR D'AGENCE : validation et dérogations (ne soumet jamais de demande pour lui-même) --%>
            <c:when test="${sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE'}">
                <div>
                    <h1>Décisions &amp; dérogations crédit</h1>
                    <p class="text-14 text-muted">Examinez les dossiers transmis par vos conseillers et statuez sur les demandes d'exception d'endettement (40 % à 45 %).</p>
                </div>

                <div class="grid-12">
                    <section class="card col-span-8">
                        <div class="card-header">
                            <h2>Dossiers en attente de décision</h2>
                            <span class="badge badge-gold">Circuit Direction d'Agence</span>
                        </div>
                        <div class="empty-state">
                            <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M9 11l3 3L22 4"/><path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"/></svg>
                            <p>Aucun dossier de crédit en attente de dérogation directeur pour le moment.</p>
                        </div>
                    </section>

                    <aside class="card col-span-4 stack-2">
                        <h3>Pouvoirs d'octroi</h3>
                        <div class="summary-list">
                            <div class="summary-row">
                                <span class="text-muted">Endettement &le; 40 %</span>
                                <span class="badge badge-credit">Validation standard</span>
                            </div>
                            <div class="summary-row">
                                <span class="text-muted">40 % &lt; Taux &le; 45 %</span>
                                <span class="badge badge-gold">Dérogation motivée</span>
                            </div>
                            <div class="summary-row">
                                <span class="text-muted">Auto-validation</span>
                                <span class="badge badge-debit">Interdite</span>
                            </div>
                        </div>
                    </aside>
                </div>
            </c:when>

            <%-- ANALYSTE RISQUE : analyse finale et contrôle des dérogations --%>
            <c:when test="${sessionScope.AUTH_ROLE == 'ANALYSTE_RISQUE'}">
                <div>
                    <h1>Analyse risque &amp; conformité crédit</h1>
                    <p class="text-14 text-muted">Supervision finale des dossiers validés par la direction d'agence et alertes d'exception d'endettement.</p>
                </div>

                <div class="grid-12">
                    <section class="card col-span-8">
                        <div class="card-header">
                            <h2>File d'analyse risque</h2>
                            <span class="badge badge-neutral">Contrôle final</span>
                        </div>
                        <div class="empty-state">
                            <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>
                            <p>Aucun dossier en attente d'avis risque.</p>
                        </div>
                    </section>

                    <aside class="card col-span-4 stack-2">
                        <h3>Contrôles conformité</h3>
                        <div class="summary-list">
                            <div class="summary-row">
                                <span class="text-muted">Scoring externe</span>
                                <span class="badge badge-neutral">Banque centrale</span>
                            </div>
                            <div class="summary-row">
                                <span class="text-muted">Alerte dérogation</span>
                                <span class="badge badge-gold">Automatique</span>
                            </div>
                        </div>
                    </aside>
                </div>
            </c:when>

            <%-- CONSEILLER : simulateur et montage de dossier pour un client --%>
            <c:otherwise>
                <div>
                    <h1><fmt:message key="credits.title" /></h1>
                    <p class="text-14 text-muted">Préparez une simulation de financement et initiez un dossier pour votre client.</p>
                </div>

                <div class="grid-12">
                    <section class="card col-span-7">
                        <form method="post" action="<c:url value='/credits'/>" data-loading-form="true">
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>" />

                            <div class="field">
                                <label class="field-label" for="cr-principal"><fmt:message key="credits.principal" /></label>
                                <input id="cr-principal" class="input" type="number" name="principal" step="0.01" min="100.00" required="required" placeholder="150000.00" />
                            </div>

                            <div class="field">
                                <label class="field-label" for="cr-months"><fmt:message key="credits.months" /></label>
                                <input id="cr-months" class="input" type="number" name="months" min="1" max="360" required="required" placeholder="60" />
                            </div>

                            <button type="submit" class="btn btn-primary" aria-busy="false">
                                <span><fmt:message key="credits.submit" /></span>
                            </button>
                        </form>
                    </section>

                    <aside class="card col-span-5 stack-2">
                        <h3>Barème d'éligibilité</h3>
                        <div class="summary-list">
                            <div class="summary-row">
                                <span class="text-muted">Endettement &le; 40 %</span>
                                <span class="badge badge-credit">Circuit standard</span>
                            </div>
                            <div class="summary-row">
                                <span class="text-muted">40 % &lt; Endettement &le; 45 %</span>
                                <span class="badge badge-gold">Avis direction requis</span>
                            </div>
                            <div class="summary-row">
                                <span class="text-muted">Endettement &gt; 45 %</span>
                                <span class="badge badge-debit">Non éligible</span>
                            </div>
                        </div>
                    </aside>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</t:layout>
