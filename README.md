# BankCore

BankCore is a distributed banking exam project for JEE 2026. It follows the
ENSAM Meknes / Universite Privee de Fes specification and uses Jakarta EE 10,
Java 21, Docker, PostgreSQL, ActiveMQ Artemis and Keycloak.

## Repository layout

- `frontend/portal-web`: Servlet/JSP/JSTL portal (`:8083`)
- `backend/bankcore-core`: Jakarta EE 10 core — Clients/Comptes, Virements, Crédits, Conseil à distance WebSocket, Dashboard/Exports, Admin & Audit (`:8082`)
- `backend/notification-service`: JMS Queue/Topic MDB, MailHog SMTP, MongoDB history & WebSocket notifications
- `backend/card-service`: Spring Boot 3.3.6 — Module 5.4 Cartes & `RM-04` (`:8084`, DB `bankcore_cards`)
- `backend/fraud-service`: Spring Boot 3.3.6 — Module 5.5 Anti-fraude JMS & `RM-05` (`:8085`, DB `bankcore_fraud`)
- `backend/central-bank-soap`: JAX-WS SOAP simulator (`:8086`, WSDL `docs/central-bank.wsdl`)
- `backend/compliance-service`: Spring Boot 3.3.6 — Module 5.6 KYC, Scoring SOAP `RM-03` & PDF (`:8087`, DB `bankcore_compliance`)
- `backend/api-gateway`: Spring Boot 3.3.6 — API Gateway HTTPS (`:8443`), `X-Correlation-ID`, Redis Rate Limiting `100 req/min` (`S-13`, `S-14`)
- `infra/`: Docker, WildFly & Prometheus/Grafana observability configuration
- `docs/`: architecture decisions, OpenAPI 3.0, Postman collection & Central Bank WSDL
- `scripts/`: local migrations, D-11 seed data, Keycloak provisioning & operations scripts
- `.github/workflows/`: CI (`mvn verify`, JaCoCo ≥ 60%, Trivy, OWASP) & GHCR Release (`v*`)

## Local prerequisites

- JDK 21
- Maven 3.9+
- Docker Desktop or Docker Engine

## Start local infrastructure

```bash
copy .env.example .env
docker compose up -d
docker compose ps
```

PostgreSQL (`5432`), ActiveMQ Artemis (`61616`/`8161`) and Keycloak (`8081`) are
the existing infrastructure services. Never run `docker compose down` or change
their published ports, networks or volumes.

## Deploy the Jakarta EE core (WildFly 33, PostgreSQL demo database)

The core runs in WildFly 33 (Jakarta EE 10, Java 21, non-root uid 1000) with a
PostgreSQL JDBC module and datasource configured offline at container startup by
`infra/wildfly/entrypoint.sh`. That script sets the EE default binding
`java:comp/DefaultDataSource` to `java:jboss/datasources/BankCoreDS`, so
`META-INF/persistence.xml` stays unchanged.

1. Apply V1-V3 migrations only to the isolated demonstration database
   `bankcore_demo` (override with `$env:BANKCORE_DEMO_DB` if needed):

   ```powershell
   .\scripts\apply-migrations.ps1
   ```

2. Build and start **only** `bankcore-core`, without recreating the running
   infrastructure services:

   ```bash
   docker compose -f docker-compose.yml -f docker-compose.apps.yml up -d --no-deps --no-recreate bankcore-core
   docker compose -f docker-compose.yml -f docker-compose.apps.yml ps
   ```

   The core is bound to `127.0.0.1:8082` (container `8080`). Documents are
   written to the named volume `bankcore-documents` at
   `BANKCORE_DOCUMENT_STORAGE=/opt/jboss/bankcore-documents`, outside the WAR
   and public web root.

3. Check REST + JPA + PostgreSQL end to end:

   ```powershell
   .\scripts\smoke-test.ps1
   ```

**Security limitation (roadmap step 19):** the REST resources declare
`@RolesAllowed("BANKCORE_API_USER")`, but Keycloak OIDC authentication is not
wired yet. Keep the core bound to localhost only until S-01/S-02 are
implemented and verified.

## Build status

The repository currently requires JDK 21. Verify the configured runtime before
building:

```bash
java -version
mvn -version
mvn verify
```

## Core persistence setup

The core uses a JTA persistence unit bound to the Jakarta EE server's
`java:comp/DefaultDataSource`; in the WildFly container,
`infra/wildfly/entrypoint.sh` maps it to `java:jboss/datasources/BankCoreDS`
pointing at the isolated `bankcore_demo` database. Automatic schema generation is
disabled. The initial schema is described by
`backend/bankcore-core/src/main/resources/db/migration/V1__client_account_model.sql`;
the document metadata schema is in `V2__client_documents.sql`, and beneficiary
metadata is in `V3__beneficiaries.sql`. Apply migrations in order only to a
fresh or isolated demonstration database; for a database that already has V1
and V2, apply only V3. Never apply them to the already-running shared
infrastructure without an explicit backup and review.
Before accepting uploads, set `BANKCORE_DOCUMENT_STORAGE` to an absolute,
write-restricted directory outside the deployed application and its public web
root. The upload endpoint streams raw file bytes with an `X-File-Name` header;
it checks the file signature, extension and a strict 10,000,000-byte limit,
then writes file bytes outside the database and keeps metadata in PostgreSQL.
The REST API declares the `BANKCORE_API_USER` role on its resources, but its
Keycloak authentication and role mapping are not configured yet; do not expose
it on a public or shared network before those controls are verified.

## Variante métier & hypothèses d'ingénieur

**Nom : Opérations critiques, concurrence et conformité/audit.**

Cette variante constitue le fil métier du projet individuel : garantir que les
opérations bancaires simulées restent correctes malgré les reprises et les
concurrences, que les crédits suivent une décision explicable, et que les
actions sensibles laissent une trace append-only. Elle couvre exclusivement le
périmètre solo de la section 10 du cahier des charges : modules 5.1, 5.2, 5.3
et 5.10, JMS vers `notification-service`, exigences S-01 à S-12, Dockerfile et
Docker Compose. Aucun mouvement d'argent réel n'est effectué.

### Périmètre métier

- **Clients, comptes et opérations (5.1)** : créer et gérer les clients,
  comptes courants/épargne, soldes, découverts autorisés et opérations; consulter
  un historique chronologique et rechercher avec pagination. Les pièces et
  données sont synthétiques; les ressources REST exposent des DTO, jamais des
  entités JPA.
- **Bénéficiaires et virements (5.2)** : enregistrer un bénéficiaire via
  `GET/POST /clients/{clientId}/beneficiaries` et consulter son détail via
  `GET /clients/{clientId}/beneficiaries/{beneficiaryId}`; son activation est
  calculée côté serveur après 24 h. Le virement par étapes, les plafonds,
  approbations, virements programmés/permanents et rappels restent à réaliser.
- **Crédits (5.3)** : simuler mensualité et échéancier, instruire une demande
  selon l'endettement, faire suivre le circuit conseiller → directeur d'agence
  → analyste risque et produire le contrat simulé. Le scoring SOAP Banque
  centrale (RM-03) n'est pas ajouté à ce périmètre.
- **Administration et audit (5.10)** : administrer utilisateurs/rôles, agences
  et produits, gérer les délégations temporaires de portefeuille, consulter et
  exporter le journal d'audit. Les contrôles d'accès s'appliquent côté serveur.
- **Notifications** : publier les événements métier nécessaires sur JMS vers
  l'unique microservice `notification-service`; consommer les messages
  persistants, dédupliquer, corréler, reprendre les échecs et router les échecs
  définitifs vers une DLQ.
- **Sécurité** : appliquer S-01 à S-12, notamment OIDC avec Keycloak, sécurité
  Jakarta côté cœur, RBAC, contrôle de propriété, CSRF, échappement, requêtes
  paramétrées et en-têtes HTTP. RM-08 et l'audit du module 5.10 restent inclus
  comme exigences métier, même si S-17 est numéroté hors de S-01 à S-12.

### Règles métier prioritaires et arbitrages

- **RM-01 — virements programmés** : en cas de provision insuffisante, garder
  le virement en attente et retenter toutes les 2 h pendant au plus 24 h.
  Après expiration, le rejeter, notifier le client et déclencher l'élément
  suivant de la file. Les échéances sont persistées; les reprises après
  redémarrage et les livraisons JMS répétées ne doivent pas produire de double
  débit ni de double notification.
- **RM-02 — endettement** : calculer le ratio comme (charges mensuelles de
  crédit existantes + mensualité proposée) / revenus mensuels nets vérifiés.
  Refuser au-dessus de 40 %. Une dérogation du directeur est permise jusqu'à
  45 % inclusivement, avec justification obligatoire et alerte à l'analyste;
  l'auteur de la demande ne peut pas approuver sa propre dérogation.
- **RM-06 — plafonds et double validation** : limiter à 20 000 MAD par jour le
  total des virements vers des bénéficiaires externes. Tout virement supérieur
  à 50 000 MAD exige deux validations distinctes; le demandeur ne compte pas
  comme l'un des validateurs. Après le quatrième code erroné (c'est-à-dire
  plus de trois erreurs), bloquer les virements en ligne pendant 24 h.
- **RM-07 — concurrence sur le solde** : verrouiller ou versionner le compte
  dans la transaction de débit. Si deux débits simultanés ne sont pas tous
  deux couverts, un seul au plus réussit; le solde ne descend jamais sous le
  découvert autorisé et l'opération refusée reçoit un motif explicite.
- **RM-08 — audit** : tracer chaque lecture ou modification d'un compte ou
  d'une opération avec acteur, action, entité, horodatage et adresse IP. Les
  entrées sont append-only; aucune fonction applicative, y compris ADMIN, ne
  peut les modifier ou les supprimer.

**Arbitrages d'ingénieur assumés :** le ratio RM-02 utilise les revenus mensuels
nets vérifiés et toutes les mensualités connues; 40 % est refusé strictement
au-dessus du seuil, tandis que 45 % est autorisé au seuil inclusif uniquement
avec dérogation tracée. RM-06 traite 20 000 MAD comme un plafond journalier
cumulé sur les virements externes et interprète « double validation » comme
deux approbateurs distincts du demandeur. Le quatrième code erroné déclenche
le blocage de 24 h. Les montants utilisent une représentation décimale exacte
et les transactions de compte/audit sont persistées avant accusé de succès.
Les événements sont au moins une fois livrés et idempotents, plutôt que de
prétendre à une livraison exactement une fois.

Le périmètre exclut cartes (5.4), anti-fraude (5.5), conformité SOAP (5.6),
conseil à distance (5.8), reporting (5.9), RM-03 à RM-05, ainsi que S-13 à
S-18 et les exigences DevOps réservées aux groupes plus nombreux. L'entrée
utilisateur s'appuie sur le portail et les API du cœur sécurisés par Keycloak;
aucun microservice métier supplémentaire ni Gateway autonome n'est ajouté au
périmètre solo.

Cette vision privilégie des garanties vérifiables plutôt que l'accumulation de
fonctionnalités : transaction JTA et concurrence maîtrisée pour l'intégrité,
état persistant et idempotence pour la résilience, approbation séparée pour les
opérations à risque, et audit append-only pour rendre les décisions
explicables. Les tests de règles et les scénarios de soutenance doivent
démontrer ces propriétés sur des données synthétiques.

### Proposition d'arborescence applicative

Cette arborescence décrit une cible de code, pas des classes déjà implémentées.
Elle conserve le module Maven `backend/bankcore-core` existant et sépare les
couches par packages, sans imposer une nouvelle découpe Maven :

```text
backend/
├── bankcore-core/
│   └── src/
│       ├── main/java/ma/ensam/bankcore/core/
│       │   ├── domain/
│       │   │   ├── entity/
│       │   │   │   ├── Client.java
│       │   │   │   ├── Agency.java
│       │   │   │   ├── BankAccount.java
│       │   │   │   ├── CurrentAccount.java
│       │   │   │   ├── SavingsAccount.java
│       │   │   │   ├── AccountOperation.java
│       │   │   │   ├── Beneficiary.java
│       │   │   │   ├── Transfer.java
│       │   │   │   ├── TransferDraft.java
│       │   │   │   ├── TransferApproval.java
│       │   │   │   ├── ScheduledTransfer.java
│       │   │   │   ├── TransferAttempt.java
│       │   │   │   ├── CreditApplication.java
│       │   │   │   ├── CreditInstallment.java
│       │   │   │   ├── BankProduct.java
│       │   │   │   ├── PortfolioDelegation.java
│       │   │   │   └── AuditEntry.java
│       │   │   └── value/
│       │   │       └── Money.java
│       │   ├── dto/
│       │   │   ├── client/
│       │   │   │   ├── ClientDto.java
│       │   │   │   └── ClientRequestDto.java
│       │   │   ├── account/
│       │   │   │   ├── AccountDto.java
│       │   │   │   └── OperationDto.java
│       │   │   ├── transfer/
│       │   │   │   ├── BeneficiaryDto.java
│       │   │   │   ├── TransferDraftDto.java
│       │   │   │   └── TransferRequestDto.java
│       │   │   ├── credit/
│       │   │   │   ├── CreditRequestDto.java
│       │   │   │   └── CreditDecisionDto.java
│       │   │   ├── administration/
│       │   │   │   ├── AgencyDto.java
│       │   │   │   ├── BankProductDto.java
│       │   │   │   └── DelegationDto.java
│       │   │   └── event/
│       │   │       └── BankEventV1.java
│       │   ├── persistence/
│       │   ├── ejb/
│       │   │   ├── ClientServiceBean.java
│       │   │   ├── AccountServiceBean.java
│       │   │   ├── TransferWorkflowBean.java
│       │   │   ├── TransferServiceBean.java
│       │   │   ├── ScheduledTransferBean.java
│       │   │   ├── CreditServiceBean.java
│       │   │   ├── AdministrationServiceBean.java
│       │   │   └── AuditInterceptor.java
│       │   ├── rest/v1/
│       │   │   ├── ClientResource.java
│       │   │   ├── AccountResource.java
│       │   │   ├── TransferResource.java
│       │   │   ├── ScheduledTransferResource.java
│       │   │   ├── CreditResource.java
│       │   │   ├── AdministrationResource.java
│       │   │   └── AuditResource.java
│       │   ├── security/
│       │   └── messaging/
│       │       └── BankEventPublisher.java
│       └── test/java/ma/ensam/bankcore/core/
│           └── rules/
│               ├── RM01Test.java
│               ├── RM02Test.java
│               ├── RM06Test.java
│               ├── RM07Test.java
│               └── RM08Test.java
└── notification-service/
    └── src/
        ├── main/java/ma/ensam/bankcore/notification/
        │   ├── messaging/jms/
        │   ├── application/
        │   ├── dto/event/
        │   ├── persistence/
        │   └── domain/NotificationRecord.java
        └── test/java/ma/ensam/bankcore/notification/
```

Les 18 entités métier listées satisfont la cible JPA de 15 entités du sujet;
`CurrentAccount` et `SavingsAccount` spécialisent `BankAccount`. Elles restent
internes au cœur : les ressources REST ne renvoient que des DTO. L'identité et
les rôles sont fournis par Keycloak; le modèle métier ne stocke pas de mots de
passe. `AccountDebitServiceBean` verrouille le compte avec `PESSIMISTIC_WRITE`
avant débit; `@Version` apporte une protection complémentaire. Les écritures de
solde et d'opération sont transactionnelles.
Prévoir aussi `@Embeddable` pour les valeurs répétées, des relations 1–1, 1–N et
N–N, des callbacks `@PrePersist`, des requêtes nommées et Criteria API paginée
pour F-05. Les opérations de crédit et de débit modifient le solde et créent
leur entrée d'historique ensemble; toute opération refusée laisse les deux
inchangés.
L'audit est strictement insert-only : pas d'endpoint ni de méthode repository
de modification/suppression; les permissions du stockage doivent aussi interdire
ces opérations, y compris pour ADMIN.

### Contrats et responsabilités proposés

- **EJB** : `ClientServiceBean`, `AccountServiceBean`,
  `BeneficiaryServiceBean`, `TransferServiceBean` (`@Stateless`),
  `TransferWorkflowBean` (`@Stateful` pour les étapes F-07),
  `ScheduledTransferBean` (`@Schedule` pour RM-01), `CreditServiceBean`,
  `AdministrationServiceBean`, `AuditInterceptor` (`@AroundInvoke`) et un
  publisher JMS. Utiliser JTA pour la mise à jour atomique des comptes et
  opérations; rendre les retries et publications idempotents.
- **REST versionné `/api/v1`** : `GET /clients` avec `name`, `cin`,
  `accountNumber`, `segment`, `page` et `size`; `POST /clients`,
  `GET/PUT /clients/{clientId}`, `POST /clients/{clientId}/close`,
  `POST/GET /clients/{clientId}/accounts`,
  `GET /clients/{clientId}/accounts/{accountId}`,
  `GET/POST /clients/{clientId}/beneficiaries`,
  `GET /clients/{clientId}/beneficiaries/{beneficiaryId}`,
  `POST /clients/{clientId}/documents` (binary body, `X-File-Name`),
  `GET /clients/{clientId}/documents/{documentId}`,
  `GET /accounts/{accountId}/operations`,
  `POST /transfers/drafts`, `PUT /transfers/drafts/{id}/beneficiary`,
  `PUT /transfers/drafts/{id}/amount`,
  `POST /transfers/drafts/{id}/confirm`,
  `POST /transfers/{id}/approvals`, `POST /scheduled-transfers`,
  `POST /credits/simulations`, `POST /credits`,
  `GET/POST /admin/agencies`, `GET/POST /admin/products`,
  `POST /admin/delegations` et `GET /admin/audit-events`.
  Les noms sont des propositions; chaque route doit appliquer l'autorisation
  et le contrôle de propriété côté serveur, une validation d'entrée, des codes
  HTTP cohérents et un `ExceptionMapper`.
- **DTO d'événements** : un contrat versionné, par exemple `BankEventV1`, porte
  l'identifiant d'événement, le type, l'identifiant métier, le destinataire,
  l'horodatage et le `correlationId`, sans données sensibles inutiles.
  `notification-service` consomme les messages persistants, déduplique les
  événements, persiste son résultat et laisse les échecs non récupérables aller
  en DLQ selon la politique de redelivery du broker.

### Couverture de tests proposée

- **RM01Test** : manque de fonds, attente, retry toutes les 2 h jusqu'à 24 h,
  rejet/notification à échéance et exécution du suivant; horloge contrôlable.
- **RM02Test** : blocage au-dessus de 40 %, dérogation autorisée jusqu'à 45 %
  seulement avec justification, et alerte à l'analyste.
- **RM06Test** : plafond externe de 20 000 MAD/jour, double validation au-dessus
  de 50 000 MAD et blocage de 24 h après plus de trois codes erronés.
- **RM07Test** : deux transactions concurrentes réellement séparées; au plus
  un débit accepté si le solde ne couvre pas les deux et le découvert autorisé
  n'est jamais dépassé.
- **RM08Test** : les lectures/modifications de compte et d'opération produisent
  une entrée avec utilisateur, action, entité, date et IP; toute tentative de
  modification/suppression, y compris par ADMIN, échoue.
- Un test d'intégration JMS distinct vérifie la persistance lorsqu'un
  consommateur est arrêté, la consommation après redémarrage, la déduplication
  et le routage en DLQ.

### Démonstration proposée pour la soutenance

1. Démarrer Compose et montrer les services requis en état sain; se connecter
   avec des identités de démonstration Keycloak aux rôles concernés.
2. Créer un client, un compte et un bénéficiaire; démontrer un virement simulé
   multi-étapes, le plafond et la double validation RM-06.
3. Créer un virement programmé sans provision suffisante; faire avancer une
   horloge de test pour montrer les retries RM-01, l'alerte JMS et le passage
   au virement suivant.
4. Lancer simultanément deux débits sur le même compte (deux sessions) et
   vérifier le résultat RM-07 et le solde.
5. Présenter deux demandes de crédit autour des seuils RM-02, dont une
   dérogation justifiée avec alerte à l'analyste.
6. Consulter le journal RM-08, vérifier les métadonnées et démontrer par les
   contrôles applicatifs qu'aucun rôle, ADMIN compris, ne peut altérer une
   entrée.
7. Arrêter le consommateur de notifications, publier un événement, le
   redémarrer et vérifier la reprise; montrer le chemin d'échec vers la DLQ.
8. Vérifier les contrôles S-01 à S-12 : refus sans session/jeton ou avec rôle
   insuffisant, accès interdit à la ressource d'un autre client, CSRF, sorties
   échappées, requêtes paramétrées et en-têtes de sécurité.

Cette démonstration reste un plan : les parcours, jeux de données synthétiques
et résultats doivent être implémentés et vérifiés avant de les présenter comme
preuves. Aucune modification de l'infrastructure Compose n'est incluse dans
cette proposition; les ports locaux restent PostgreSQL `5432`, Artemis
`61616`/console `8161` et Keycloak hôte `8081` vers conteneur `8080`.

---

## Guide d'exécution solo, URLs et livrables techniques

### Adaptation Git (projet individuel)
Ce dépôt est réalisé en mode **solo** sur une **branche unique `main`** avec
des commits conventionnels vérifiés avant push (sans branche `develop` ni Pull
Request, conformément au périmètre solo du cahier des charges).

### URLs locales des services (plateforme complète)
| Composant | URL locale | Rôle |
|---|---|---|
| API Gateway HTTPS (`api-gateway`) | `https://127.0.0.1:8443/api/v1` | Point d'entrée unique TLS (`S-13`), Rate Limit Redis `100 req/min` (`S-14`), `X-Correlation-ID` |
| Cœur Jakarta EE (`bankcore-core`) | `http://127.0.0.1:8082/api/v1` | API REST & WebSocket (modules 5.1, 5.2, 5.3, 5.8, 5.9, 5.10) |
| Portail Web (`portal-web`) | `http://127.0.0.1:8083/portal-web/dashboard` | Interface Servlet/JSP/JSTL (CSRF, XSS, RBAC, FR/EN) |
| Cartes (`card-service`) | `http://127.0.0.1:8084/api/v1/cards` | Module 5.4 Cartes & `RM-04` (DB `bankcore_cards`) |
| Anti-fraude (`fraud-service`) | `http://127.0.0.1:8085/api/v1/fraud` | Module 5.5 Anti-fraude JMS `operations.analyse` & `RM-05` (DB `bankcore_fraud`) |
| Banque centrale SOAP (`central-bank-soap`) | `http://127.0.0.1:8086/ws/central-bank?wsdl` | Simulateur JAX-WS SOAP (scoring & liste noire) |
| Conformité (`compliance-service`) | `http://127.0.0.1:8087/api/v1/compliance` | Module 5.6 KYC, client JAX-WS `RM-03` & PDF (DB `bankcore_compliance`) |
| Keycloak (`bankcore` realm) | `http://localhost:8081` | Authentification OIDC / 7 rôles métiers (`S-01`–`S-06`) |
| ActiveMQ Artemis (console) | `http://localhost:8161/console/` | Supervision `TransferQueue`, `BusinessEventsTopic`, `operations.analyse`, `DLQ` (`61616`) |
| MailHog (Web UI) | `http://127.0.0.1:8025` | Boîte mail de test SMTP (`F-26`) |
| Prometheus | `http://127.0.0.1:9090/targets` | Collecte métriques `/actuator/prometheus` & Artemis (`D-12`/`D-13`) |
| Grafana | `http://127.0.0.1:3001` | Dashboard pré-provisionné BankCore (`admin` / `BankCore#2026!`) |
| PostgreSQL | `localhost:5432` | Bases isolées `bankcore_demo` (`V1`–`V8`), `bankcore_cards`, `bankcore_fraud`, `bankcore_compliance` |
| MongoDB / Redis | `127.0.0.1:27017` / `127.0.0.1:6379` | Historique notifications (`F-27`) & Rate Limiting Gateway (`S-14`) |

### Données synthétiques `D-11` et comptes de démonstration
Après application des migrations `V1`–`V8` (`.\scripts\apply-migrations.ps1`),
charger le jeu de données synthétiques idempotent dans `bankcore_demo` :

```powershell
.\scripts\seed-demo-data.ps1
```

Volumes vérifiés dans `bankcore_demo` : **3 agences** (`AG-MKN`, `AG-FES`,
`AG-RBT`), **10 conseillers** (`conseiller-01` à `conseiller-10`), **300+
clients** (`DEMO0001` à `DEMO0300`), **300+ comptes** et **1 000 opérations**,
ainsi que les 7 rôles factices dans `bank_users` : `admin-demo` (`ADMIN`),
`directeur-demo` (`DIRECTEUR_AGENCE`), `analyste-demo` (`ANALYSTE_RISQUE`),
`conseiller-01` (`CONSEILLER`), `caissier-demo` (`CAISSIER`),
`comptable-demo` (`COMPTABLE`) et `client-demo` (`CLIENT`).

### Documentation API & tests automatisés
- Spécification OpenAPI 3.0 : `docs/openapi.yaml`
- Contrat WSDL Banque centrale : `docs/central-bank.wsdl`
- Collection Postman : `docs/bankcore.postman_collection.json`
- Suite de tests complète (`mvn verify`) : **68/68 tests verts** sur les **9 modules** (`portal-web`: 4,
  `bankcore-core`: 47 dont `RM01Test`, `RM02Test`, `RM06Test`, `RM07Test`,
  `RM08Test`, `SecurityS01ToS12Test`, `AdvisoryAndDashboardTest`; `notification-service`: 5;
  `card-service`: 3 `RM04Test`; `fraud-service`: 3 `RM05Test`;
  `compliance-service`: 3 `RM03Test`; `api-gateway`: 3 `GatewaySecurityAndRateLimitTest`)
  + seuil **JaCoCo ≥ 60 %** validé automatiquement.

