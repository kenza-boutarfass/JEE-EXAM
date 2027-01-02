<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Opérations">
    <div class="stack-3">
        <c:choose>
            <%-- DIRECTEUR D'AGENCE : double validation des virements > 50 000 MAD --%>
            <c:when test="${sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE'}">
                <div>
                    <h1>Double validation des virements</h1>
                    <p class="text-14 text-muted">Co-signature des ordres de virement supérieurs à 50 000,00 MAD initiés dans votre agence.</p>
                </div>

                <section class="card">
                    <div class="card-header">
                        <h2>Ordres en attente de co-signature</h2>
                        <span class="badge badge-gold">Seuil &gt; 50 000 MAD</span>
                    </div>
                    <div class="empty-state">
                        <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M9 11l3 3L22 4"/><path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"/></svg>
                        <p>Aucun virement en attente de double validation actuellement.</p>
                    </div>
                </section>
            </c:when>

            <%-- CAISSIER : guichet espèces (dépôt / retrait) --%>
            <c:when test="${sessionScope.AUTH_ROLE == 'CAISSIER'}">
                <div>
                    <h1>Guichet espèces</h1>
                    <p class="text-14 text-muted">Enregistrement sécurisé des dépôts et retraits en agence.</p>
                </div>

                <div class="grid-12">
                    <section class="card col-span-7">
                        <form method="post" action="<c:url value='/transfers'/>" data-loading-form="true">
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>" />

                            <div class="field">
                                <label class="field-label" for="cash-account">Numéro de compte ou RIB client</label>
                                <input id="cash-account" class="input" type="text" name="beneficiary" required="required" maxlength="80" placeholder="Ex. ACC-000124" />
                            </div>

                            <div class="field">
                                <label class="field-label" for="cash-amount">Montant de l'opération (MAD)</label>
                                <input id="cash-amount" class="input" type="number" name="amount" step="0.01" min="0.01" required="required" placeholder="0.00" />
                            </div>

                            <button type="submit" class="btn btn-primary" aria-busy="false">
                                <span>Enregistrer l'opération guichet</span>
                            </button>
                        </form>
                    </section>

                    <aside class="card col-span-5 stack-2">
                        <h3>Contrôles guichet</h3>
                        <div class="summary-list">
                            <div class="summary-row">
                                <span class="text-muted">Vérification solde</span>
                                <span class="badge badge-credit">Temps réel</span>
                            </div>
                            <div class="summary-row">
                                <span class="text-muted">Journalisation</span>
                                <span class="badge badge-neutral">Automatique</span>
                            </div>
                        </div>
                    </aside>
                </div>
            </c:when>

            <%-- CLIENT & CONSEILLER : parcours virement en 2 étapes + modale de confirmation --%>
            <c:otherwise>
                <div>
                    <h1><fmt:message key="transfers.title" /></h1>
                    <p class="text-14 text-muted">Saisissez les coordonnées du bénéficiaire puis vérifiez le récapitulatif avant exécution.</p>
                </div>

                <ol class="stepper" aria-label="Étapes du virement">
                    <li id="bc-step-ind-1" class="step is-active">
                        <span class="step-num">1</span>
                        <span>Coordonnées</span>
                    </li>
                    <li class="step-divider" aria-hidden="true"></li>
                    <li id="bc-step-ind-2" class="step">
                        <span class="step-num">2</span>
                        <span>Récapitulatif &amp; confirmation</span>
                    </li>
                </ol>

                <div class="grid-12">
                    <section class="card col-span-7">
                        <form id="bc-transfer-form" method="post" action="<c:url value='/transfers'/>">
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>" />

                            <div id="bc-transfer-step-1">
                                <div class="field">
                                    <label class="field-label" for="tx-beneficiary"><fmt:message key="transfers.beneficiary" /></label>
                                    <input id="tx-beneficiary" class="input" type="text" name="beneficiary" required="required" maxlength="80" placeholder="Nom ou RIB du bénéficiaire" />
                                </div>

                                <div class="field">
                                    <label class="field-label" for="tx-amount"><fmt:message key="transfers.amount" /></label>
                                    <input id="tx-amount" class="input" type="number" name="amount" step="0.01" min="0.01" required="required" placeholder="0.00" />
                                </div>

                                <button type="button" id="bc-transfer-next" class="btn btn-primary">
                                    <span>Vérifier le récapitulatif &rarr;</span>
                                </button>
                            </div>

                            <div id="bc-transfer-step-2" class="is-hidden stack-2">
                                <h2>Récapitulatif</h2>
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
                                    <button type="button" id="bc-transfer-open-modal" class="btn btn-primary">
                                        <fmt:message key="transfers.submit" />
                                    </button>
                                </div>
                            </div>
                        </form>
                    </section>

                    <aside class="card col-span-5 stack-2">
                        <h3>Conditions d'exécution</h3>
                        <div class="summary-list">
                            <div class="summary-row">
                                <span class="text-muted">Plafond externe</span>
                                <span class="amount" data-maskable="true">20 000,00 MAD / jour</span>
                            </div>
                            <div class="summary-row">
                                <span class="text-muted">Validation direction</span>
                                <span class="amount" data-maskable="true">&gt; 50 000,00 MAD</span>
                            </div>
                            <div class="summary-row">
                                <span class="text-muted">Activation bénéficiaire</span>
                                <span class="badge badge-neutral">24 h</span>
                            </div>
                        </div>
                    </aside>
                </div>

                <div id="bc-transfer-modal" class="modal-backdrop is-hidden" role="dialog" aria-modal="true" aria-labelledby="bc-modal-title">
                    <div class="modal">
                        <h2 id="bc-modal-title">Confirmer l'ordre de virement</h2>
                        <p class="text-14 text-muted">Veuillez vérifier les informations ci-dessous avant exécution définitive :</p>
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
            </c:otherwise>
        </c:choose>
    </div>
</t:layout>
