<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Tableau de bord">
    <div class="stack-3">
        <!-- En-tête adapté au rôle réel connecté (1 info principale + 1 action principale) -->
        <section class="card">
            <div class="card-header">
                <div>
                    <c:choose>
                        <c:when test="${sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE'}">
                            <h3>Direction d'Agence</h3>
                            <h1>Pilotage &amp; validations</h1>
                            <p class="text-14 text-muted">Supervisez les dossiers crédit, les doubles validations et la conformité de votre agence.</p>
                        </c:when>
                        <c:when test="${sessionScope.AUTH_ROLE == 'ADMIN'}">
                            <h3>Administration Plateforme</h3>
                            <h1>Gouvernance &amp; référentiels</h1>
                            <p class="text-14 text-muted">Gérez les agences, produits bancaires, habilitations et journaux d'audit.</p>
                        </c:when>
                        <c:when test="${sessionScope.AUTH_ROLE == 'ANALYSTE_RISQUE'}">
                            <h3>Direction des Risques</h3>
                            <h1>Contrôle crédit &amp; audit</h1>
                            <p class="text-14 text-muted">Suivez les dossiers crédit escaladés et la traçabilité des opérations sensibles.</p>
                        </c:when>
                        <c:when test="${sessionScope.AUTH_ROLE == 'CONSEILLER'}">
                            <h3>Gestion de Portefeuille</h3>
                            <h1>Espace Conseiller</h1>
                            <p class="text-14 text-muted">Accompagnez vos clients sur leurs virements, financements et pièces justificatives.</p>
                        </c:when>
                        <c:when test="${sessionScope.AUTH_ROLE == 'CAISSIER'}">
                            <h3>Opérations Agence</h3>
                            <h1>Espace Guichet</h1>
                            <p class="text-14 text-muted">Exécutez les dépôts et retraits espèces clients avec contrôle de solde en temps réel.</p>
                        </c:when>
                        <c:when test="${sessionScope.AUTH_ROLE == 'COMPTABLE'}">
                            <h3>Comptabilité &amp; Reporting</h3>
                            <h1>Synthèse comptable</h1>
                            <p class="text-14 text-muted">Consultation des soldes et agrégats anonymisés dans le respect de la confidentialité.</p>
                        </c:when>
                        <c:otherwise>
                            <h3>Espace Personnel</h3>
                            <h1><fmt:message key="dashboard.welcome" /></h1>
                            <p class="text-14 text-muted">Consultez votre espace privé et initiez vos opérations en toute confidentialité.</p>
                        </c:otherwise>
                    </c:choose>
                </div>

                <c:choose>
                    <c:when test="${sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE'}">
                        <a class="btn btn-primary" href="<c:url value='/credits'/>">Décisions crédit</a>
                    </c:when>
                    <c:when test="${sessionScope.AUTH_ROLE == 'ADMIN'}">
                        <a class="btn btn-primary" href="<c:url value='/admin'/>">Consulter les agences</a>
                    </c:when>
                    <c:when test="${sessionScope.AUTH_ROLE == 'ANALYSTE_RISQUE'}">
                        <a class="btn btn-primary" href="<c:url value='/audit'/>">Consulter le journal d'audit</a>
                    </c:when>
                    <c:when test="${sessionScope.AUTH_ROLE == 'CAISSIER'}">
                        <a class="btn btn-primary" href="<c:url value='/transfers'/>">Nouvelle opération guichet</a>
                    </c:when>
                    <c:when test="${sessionScope.AUTH_ROLE == 'COMPTABLE'}">
                        <span class="badge badge-neutral">Accès lecture anonymisée</span>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn-primary" href="<c:url value='/transfers'/>"><fmt:message key="dashboard.actionTransfer" /></a>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>

        <!-- Accès rapides pertinents selon le rôle (aucune fausse statistique, aucun lien mort) -->
        <section class="grid-3" aria-label="Modules autorisés">
            <c:if test="${sessionScope.AUTH_ROLE == 'CLIENT' or sessionScope.AUTH_ROLE == 'CONSEILLER'}">
                <article class="card stack-1">
                    <h3>Virements</h3>
                    <p class="text-14 text-muted">Initier un virement avec récapitulatif et confirmation.</p>
                    <div><a class="btn btn-ghost btn-sm" href="<c:url value='/transfers'/>">Ouvrir &rarr;</a></div>
                </article>
                <article class="card stack-1">
                    <h3>Crédits &amp; simulation</h3>
                    <p class="text-14 text-muted">Simuler une mensualité et soumettre une demande de financement.</p>
                    <div><a class="btn btn-ghost btn-sm" href="<c:url value='/credits'/>">Simuler un crédit &rarr;</a></div>
                </article>
            </c:if>

            <c:if test="${sessionScope.AUTH_ROLE == 'CLIENT'}">
                <article class="card stack-1">
                    <h3>Justificatifs</h3>
                    <p class="text-14 text-muted">Déposer une pièce PDF, JPG ou PNG (10 Mo max) dans votre dossier.</p>
                    <form method="post" action="<c:url value='/documents'/>" enctype="multipart/form-data" class="stack-1">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>" />
                        <input type="file" name="document" accept=".pdf,.jpg,.jpeg,.png" required="required" class="text-12" />
                        <div><button type="submit" class="btn btn-ghost btn-sm">Envoyer le document</button></div>
                    </form>
                </article>
            </c:if>

            <c:if test="${sessionScope.AUTH_ROLE == 'CAISSIER'}">
                <article class="card stack-1">
                    <h3>Guichet espèces</h3>
                    <p class="text-14 text-muted">Dépôts et retraits en agence sécurisés.</p>
                    <div><a class="btn btn-ghost btn-sm" href="<c:url value='/transfers'/>">Ouvrir le guichet &rarr;</a></div>
                </article>
            </c:if>

            <c:if test="${sessionScope.AUTH_ROLE == 'DIRECTEUR_AGENCE'}">
                <article class="card stack-1">
                    <h3>Double validation</h3>
                    <p class="text-14 text-muted">Co-signer les virements supérieurs à 50 000 MAD.</p>
                    <div><a class="btn btn-ghost btn-sm" href="<c:url value='/transfers'/>">Voir la file &rarr;</a></div>
                </article>
                <article class="card stack-1">
                    <h3>Administration agence</h3>
                    <p class="text-14 text-muted">Consulter le référentiel des agences et délégations.</p>
                    <div><a class="btn btn-ghost btn-sm" href="<c:url value='/admin'/>">Ouvrir &rarr;</a></div>
                </article>
                <article class="card stack-1">
                    <h3>Journal d'audit</h3>
                    <p class="text-14 text-muted">Consulter l'historique immuable des opérations.</p>
                    <div><a class="btn btn-ghost btn-sm" href="<c:url value='/audit'/>">Consulter &rarr;</a></div>
                </article>
            </c:if>

            <c:if test="${sessionScope.AUTH_ROLE == 'ANALYSTE_RISQUE'}">
                <article class="card stack-1">
                    <h3>Analyse risque crédit</h3>
                    <p class="text-14 text-muted">Examiner les dossiers escaladés et alertes d'exception.</p>
                    <div><a class="btn btn-ghost btn-sm" href="<c:url value='/credits'/>">Voir les dossiers &rarr;</a></div>
                </article>
                <article class="card stack-1">
                    <h3>Journal d'audit</h3>
                    <p class="text-14 text-muted">Traçabilité complète des lectures et modifications.</p>
                    <div><a class="btn btn-ghost btn-sm" href="<c:url value='/audit'/>">Consulter &rarr;</a></div>
                </article>
            </c:if>

            <c:if test="${sessionScope.AUTH_ROLE == 'ADMIN'}">
                <article class="card stack-1">
                    <h3>Référentiel agences</h3>
                    <p class="text-14 text-muted">Consulter les agences, produits et utilisateurs.</p>
                    <div><a class="btn btn-ghost btn-sm" href="<c:url value='/admin'/>">Charger les agences &rarr;</a></div>
                </article>
                <article class="card stack-1">
                    <h3>Journal d'audit</h3>
                    <p class="text-14 text-muted">Consultation seule du journal append-only.</p>
                    <div><a class="btn btn-ghost btn-sm" href="<c:url value='/audit'/>">Charger l'audit &rarr;</a></div>
                </article>
            </c:if>

            <c:if test="${sessionScope.AUTH_ROLE == 'COMPTABLE'}">
                <article class="card stack-1">
                    <h3>Conformité comptable</h3>
                    <p class="text-14 text-muted">Votre profil dispose d'un accès strictement anonymisé sans opérations nominatives clients.</p>
                </article>
            </c:if>
        </section>
    </div>
</t:layout>
