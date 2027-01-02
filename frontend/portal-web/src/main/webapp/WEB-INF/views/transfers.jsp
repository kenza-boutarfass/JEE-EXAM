<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Virements">
    <div class="stack-3">
        <div>
            <h1><fmt:message key="transfers.title" /></h1>
            <p class="text-muted">Exécution atomique sécurisée par verrou pessimiste et contrôle des plafonds.</p>
        </div>

        <!-- Stepper visuel 2 étapes -->
        <ol class="stepper" aria-label="Étapes du virement">
            <li id="bc-step-ind-1" class="step is-active">
                <span class="step-num">1</span>
                <span>Saisie des coordonnées</span>
            </li>
            <li class="step-divider" aria-hidden="true"></li>
            <li id="bc-step-ind-2" class="step">
                <span class="step-num">2</span>
                <span>Récapitulatif &amp; confirmation</span>
            </li>
        </ol>

        <div class="grid-2">
            <section class="card">
                <form id="bc-transfer-form" method="post" action="<c:url value='/transfers'/>">
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>" />

                    <!-- Étape 1 : Saisie -->
                    <div id="bc-transfer-step-1">
                        <div class="field">
                            <label class="field-label" for="tx-beneficiary"><fmt:message key="transfers.beneficiary" /></label>
                            <input id="tx-beneficiary" class="input" type="text" name="beneficiary" required maxlength="80" placeholder="Nom ou RIB du bénéficiaire" />
                            <span class="field-hint">Bénéficiaire activé après délai serveur de 24 h (F-06).</span>
                        </div>

                        <div class="field">
                            <label class="field-label" for="tx-amount"><fmt:message key="transfers.amount" /></label>
                            <input id="tx-amount" class="input" type="number" name="amount" step="0.01" min="0.01" required placeholder="0.00" />
                            <span class="field-hint">Plafond externe : 20 000 MAD/jour &middot; Double validation &gt; 50 000 MAD (RM-06).</span>
                        </div>

                        <button type="button" id="bc-transfer-next" class="btn btn-primary">
                            <span>Vérifier le récapitulatif &rarr;</span>
                        </button>
                    </div>

                    <!-- Étape 2 : Récapitulatif -->
                    <div id="bc-transfer-step-2" class="is-hidden stack-2">
                        <h2>Récapitulatif du virement</h2>
                        <div class="summary-list">
                            <div class="summary-row">
                                <span class="text-muted"><fmt:message key="transfers.beneficiary" /></span>
                                <strong id="bc-summary-beneficiary">&mdash;</strong>
                            </div>
                            <div class="summary-row">
                                <span class="text-muted"><fmt:message key="transfers.amount" /></span>
                                <strong id="bc-summary-amount" class="amount amount-debit" data-maskable="true">&mdash;</strong>
                            </div>
                        </div>

                        <div class="topbar-actions">
                            <button type="button" id="bc-transfer-back" class="btn btn-ghost">&larr; Modifier</button>
                            <button type="button" id="bc-transfer-open-modal" class="btn btn-gold">
                                <fmt:message key="transfers.submit" />
                            </button>
                        </div>
                    </div>
                </form>
            </section>

            <!-- Encart règles de sécurité -->
            <aside class="card stack-2" aria-label="Règles de sécurité des virements">
                <h3>Contrôles actifs</h3>
                <div class="summary-list">
                    <div class="summary-row">
                        <span class="text-muted">Plafond externe (RM-06)</span>
                        <span class="badge badge-gold">20 000 MAD / jour</span>
                    </div>
                    <div class="summary-row">
                        <span class="text-muted">Double validation</span>
                        <span class="badge badge-neutral">&gt; 50 000 MAD</span>
                    </div>
                    <div class="summary-row">
                        <span class="text-muted">Concurrence (RM-07)</span>
                        <span class="badge badge-credit">Verrou pessimiste</span>
                    </div>
                    <div class="summary-row">
                        <span class="text-muted">Traçabilité (RM-08)</span>
                        <span class="badge badge-neutral">Audit immuable</span>
                    </div>
                </div>
            </aside>
        </div>
    </div>

    <!-- Modale de confirmation finale -->
    <div id="bc-transfer-modal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="bc-modal-title">
        <div class="modal">
            <h2 id="bc-modal-title">Confirmer l'ordre de virement</h2>
            <p class="text-muted">Veuillez confirmer l'exécution définitive de cette opération :</p>
            <div class="summary-list">
                <div class="summary-row">
                    <span class="text-muted"><fmt:message key="transfers.beneficiary" /></span>
                    <strong id="bc-modal-beneficiary">&mdash;</strong>
                </div>
                <div class="summary-row">
                    <span class="text-muted"><fmt:message key="transfers.amount" /></span>
                    <strong id="bc-modal-amount" class="amount amount-debit">&mdash;</strong>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" id="bc-modal-cancel" class="btn btn-ghost">Annuler</button>
                <button type="button" id="bc-modal-confirm" class="btn btn-primary">Confirmer et exécuter</button>
            </div>
        </div>
    </div>
</t:layout>
