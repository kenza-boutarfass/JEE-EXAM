<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Crédits">
    <div class="stack-3">
        <div>
            <h1><fmt:message key="credits.title" /></h1>
            <p class="text-muted">Calcul de mensualité en précision exacte, contrôle d'endettement RM-02 et scoring Banque centrale RM-03.</p>
        </div>

        <div class="grid-2">
            <section class="card">
                <form method="post" action="<c:url value='/credits'/>" data-loading-form="true">
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>" />

                    <div class="field">
                        <label class="field-label" for="cr-principal"><fmt:message key="credits.principal" /></label>
                        <input id="cr-principal" class="input" type="number" name="principal" step="0.01" min="100.00" required placeholder="150000.00" />
                        <span class="field-hint">Montant minimum : 100,00 MAD.</span>
                    </div>

                    <div class="field">
                        <label class="field-label" for="cr-months"><fmt:message key="credits.months" /></label>
                        <input id="cr-months" class="input" type="number" name="months" min="1" max="360" required placeholder="60" />
                        <span class="field-hint">Durée comprise entre 1 et 360 mois.</span>
                    </div>

                    <button type="submit" class="btn btn-primary">
                        <span><fmt:message key="credits.submit" /></span>
                    </button>
                </form>
            </section>

            <aside class="card stack-2" aria-label="Seuils réglementaires RM-02 et RM-03">
                <h3>Règles d'octroi</h3>
                <div class="summary-list">
                    <div class="summary-row">
                        <span class="text-muted">Endettement &le; 40 %</span>
                        <span class="badge badge-credit">Circuit standard</span>
                    </div>
                    <div class="summary-row">
                        <span class="text-muted">40 % &lt; Endettement &le; 45 %</span>
                        <span class="badge badge-gold">Dérogation directeur</span>
                    </div>
                    <div class="summary-row">
                        <span class="text-muted">Endettement &gt; 45 %</span>
                        <span class="badge badge-debit">Refus automatique</span>
                    </div>
                    <div class="summary-row">
                        <span class="text-muted">Scoring externe (RM-03)</span>
                        <span class="badge badge-neutral">SOAP Banque centrale</span>
                    </div>
                </div>
            </aside>
        </div>
    </div>
</t:layout>
