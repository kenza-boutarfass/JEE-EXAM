# BankCore

BankCore is a distributed banking exam project for JEE 2026. It follows the
ENSAM Meknes / Universite Privee de Fes specification and uses Jakarta EE 10,
Java 21, Docker, PostgreSQL, ActiveMQ Artemis and Keycloak.

## Repository layout

- `frontend/portal-web`: Servlet/JSP/JSTL portal
- `backend/bankcore-core`: Jakarta EE core
- `backend/notification-service`: JMS notification microservice
- `infra/`: Docker and platform configuration
- `docs/`: architecture decisions and technical documentation
- `scripts/`: local data and operations scripts
- `.github/workflows/`: CI and release workflows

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

PostgreSQL, ActiveMQ Artemis and Keycloak are infrastructure-only skeleton
services. Application modules have not been implemented until their roadmap
steps are marked and validated.

## Build status

The repository currently requires JDK 21. Verify the configured runtime before
building:

```bash
java -version
mvn -version
mvn verify
```

## Variante métier & hypothèses d'ingénieur

Le cahier des charges `Projet_04_BankCore.pdf` indique qu'une variante métier
est attribuée à chaque groupe par l'enseignant, mais n'en décrit pas le contenu.
La variante ci-dessous est donc un **choix d'ingénieur provisoire**, pas une
attribution officielle : **« Opérations critiques, concurrence et
conformité/audit »**. Il reste à faire confirmer ce choix par l'enseignant.
Ce choix concentre les risques métier les plus démontrables (intégrité du solde,
reprise fiable et traçabilité) et correspond directement aux modules du cœur
prévus pour une personne seule, sans dépendre des domaines microservices exclus.

### Périmètre retenu pour une personne seule

Conformément à la section 10 du sujet, le périmètre de base couvre le cœur
Jakarta EE des modules 5.1 à 5.3 et 5.10, JMS vers un seul microservice de
notifications, les exigences de sécurité S-01 à S-12, Dockerfile et Docker
Compose. La variante met l'accent sur ces parcours et règles :

- **Clients et comptes (5.1)** : gestion des clients et comptes, opérations et
  recherche; les données et paiements restent simulés.
- **Virements (5.2)** : bénéficiaires, parcours multi-étapes, contrôles
  atomiques, virements programmés et rappels.
- **Crédits (5.3)** : instruction de crédit et règle **RM-02**; >40 % du taux
  d'endettement est bloqué, et un directeur peut forcer jusqu'à 45 % avec
  justification obligatoire et alerte à l'analyste risque.
- **Administration et audit (5.10)** : utilisateurs/rôles, agences, produits,
  délégations et journal append-only conforme à **RM-08**.
- **Règles prioritaires** : **RM-01** (retries planifiés et notification),
  **RM-06** (plafond externe quotidien, double validation au-delà de 50 000 MAD,
  blocage après plus de trois codes erronés), **RM-07** (concurrence et solde/
  découvert) et **RM-08** (audit des lectures et modifications).
- **Événements** : publier des événements JMS persistants, avec corrélation,
  idempotence et DLQ, consommés par `notification-service`. Celui-ci est le seul
  microservice métier ajouté au périmètre individuel.
- **Sécurité** : appliquer S-01 à S-12 côté serveur et dans le portail, pas
  seulement en masquant des boutons. RM-08 reste inclus comme règle métier et
  exigence d'audit même si S-17 ne fait pas partie du sous-ensemble S-01 à S-12.

Les cartes (5.4), l'anti-fraude (5.5), la conformité SOAP (5.6), le conseil à
distance (5.8), le reporting (5.9), ainsi que RM-03 à RM-05 ne sont pas inclus
dans ce périmètre individuel, sauf consigne contraire de l'enseignant. Le scoring
SOAP de RM-03 n'est donc pas ajouté au parcours de crédit RM-02. La CI complète
et les autres exigences DevOps de groupes de plusieurs personnes ne sont pas
présentées comme obligatoires ici.

Le sujet impose par ailleurs un Gateway dans son architecture générale, alors
que la ligne de périmètre pour une personne seule de la section 10 ne le cite
pas. L'hypothèse est de ne pas ajouter un service Gateway à ce périmètre sans
confirmation; faire valider par l'enseignant comment concilier ces deux passages.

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

Les 17 entités métier listées satisfont la cible JPA de 15 entités du sujet;
`CurrentAccount` et `SavingsAccount` spécialisent `BankAccount`. Elles restent
internes au cœur : les ressources REST ne renvoient que des DTO. L'identité et
les rôles sont fournis par Keycloak; le modèle métier ne stocke pas de mots de
passe. `@Version` sur les comptes (ou un verrou pessimiste validé) protège les
débits concurrents. Les écritures de solde et d'opération sont transactionnelles.
Prévoir aussi `@Embeddable` pour les valeurs répétées, des relations 1–1, 1–N et
N–N, des callbacks `@PrePersist`, des requêtes nommées et Criteria API paginée
pour F-05.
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
- **REST versionné `/api/v1`** : `GET/POST /clients`,
  `GET /clients/{clientId}/accounts`,
  `GET /accounts/{accountId}/operations`, `POST /beneficiaries`,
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
