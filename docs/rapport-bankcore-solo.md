# Rapport Technique — Projet BankCore (Périmètre Solo)

**Établissement :** ENSAM Meknès / Université Privée de Fès  
**Module :** Projet JEE 2026 — Architecture distribuée Jakarta EE 10  
**Variante solo retenue :** *Opérations critiques, concurrence et conformité/audit*  
**Stack technique :** Java 21, Jakarta EE 10 (WildFly 33), PostgreSQL 16, Apache ActiveMQ Artemis 2.37, Keycloak 26.1, Docker Compose, JUnit 5, Mockito, H2, JaCoCo.

---

## 1. Contexte et périmètre solo

Conformément à la section 10 du cahier des charges (réalisation individuelle), le périmètre implémenté couvre :
- **Module 5.1 — Clients et comptes** (`F-01` à `F-05`) : gestion clients, comptes courant/épargne MAD/EUR, historique paginé et relevé mensuel, justificatifs PDF/JPG/PNG ≤ 10 Mo stockés hors base, recherche multicritère paginée (nom, CIN, compte, conseiller, segment).
- **Module 5.2 — Virements** (`F-06` à `F-10`) : bénéficiaires avec activation différée 24 h, parcours `@Stateful` multi-étapes avec code simulé, règles **`RM-06`** (plafond 20 000 MAD/j, double validation > 50 000 MAD, blocage 24 h après > 3 codes erronés), **`RM-07`** (débits concurrents sous verrou pessimiste), et **`RM-01`** (virements programmés/permanents, retry toutes les 2 h pendant 24 h, rejet + notification + exécution du suivant).
- **Module 5.3 — Crédits** (`F-11` à `F-14`, **`RM-02`**) : simulateur `BigDecimal`, contrôle d’endettement ≤ 40 %, dérogation directeur ≤ 45 % avec justification obligatoire et alerte JMS analyste, refus > 45 %, circuit ordonné conseiller → directeur → analyste sans auto-validation, tableau d’amortissement et contrat PDF 1.4.
- **Module 5.10 — Administration & Audit** (`F-33` à `F-35`, **`RM-08`**) : 7 rôles, agences, produits, utilisateurs, délégations temporaires 1–30 jours, contrôle portefeuille/propriété (`S-07`), filtrage comptable sans identité client (`S-08`), journal d’audit **append-only** non modifiable même par `ADMIN`, export CSV, intercepteur `@AroundInvoke`.
- **Messagerie JMS** (`F-25` sous-ensemble solo) : publication persistante (`DeliveryMode.PERSISTENT`, `JMSCorrelationID`) du cœur vers `notification-service` (`TransferNotificationMDB` idempotent sur `eventId` + rollback/DLQ).
- **Sécurité (`S-01` à `S-12`) & Portail Web (`portal-web`)** : Keycloak realm `bankcore`, validateur JWT RS256/HS256, `PasswordPolicy` (≥ 12 car., 5 échecs), 3 Filters Servlet (`SecurityHeadersFilter`, `CsrfFilter`, `RoleAccessFilter`), 1 Listener, 5 Servlets MVC + JSP/JSTL sans scriptlet + `.tag` + FR/EN.

> **Éléments explicitement hors périmètre solo** (non implémentés et non revendiqués) : cartes (`F-15`–`F-18`, `RM-04`), anti-fraude (`F-19`–`F-21`, `RM-05`), scoring SOAP Banque centrale (`F-22`–`F-24`, `RM-03`), conseil à distance WebSocket (`F-28`–`F-29`), BI/reporting (`F-30`–`F-32`) et API Gateway autonome.

---

## 2. Architecture globale

```mermaid
flowchart LR
    U[Navigateur / Postman] --> PW[portal-web :8083\nServlet/JSP/JSTL\nCSRF + CSP + RBAC]
    U --> KC[Keycloak :8081\nRealm bankcore OIDC]
    U --> CORE[bankcore-core :8082\nWildFly 33 Jakarta EE 10\nJAX-RS / EJB / JPA]
    PW --> CORE
    CORE --> PG[(PostgreSQL :5432\nbankcore_demo V1-V7)]
    CORE -->|JMS PERSISTENT\nTransferQueue| ART[ActiveMQ Artemis\n:61616 / :8161]
    ART -->|MDB + Idempotence| NOTIF[notification-service\nWildFly 33]
    ART -.->|max-delivery=3| DLQ[(DLQ)]
```

---

## 3. Séquences des règles métier critiques

### 3.1 RM-01 : Virement programmé sans provision, retry 2 h / 24 h et enchaînement

```mermaid
sequenceDiagram
    participant T as TransferRetryScheduler (@Schedule)
    participant S as ScheduledTransferServiceBean
    participant D as AccountDebitServiceBean (Lock)
    participant J as ActiveMQ Artemis (TransferQueue)
    participant N as TransferNotificationMDB

    T->>S: processDueTransfers() (t = 0h)
    S->>D: debit(account, 500 MAD)
    D-->>S: InsufficientFundsException
    S->>S: status = PENDING_RETRY, nextRetryAt = +2h
    Note over S: Virement #2 sur le même compte reste bloqué en file
    loop Toutes les 2 h (t = 2h .. 22h)
        T->>S: processDueTransfers()
        S->>D: debit(account, 500 MAD)
        D-->>S: InsufficientFundsException
    end
    T->>S: processDueTransfers() (t = 24h)
    S->>S: Expiration -> status = REJECTED
    S->>J: Publish TRANSFER_REJECTED_INSUFFICIENT_FUNDS (PERSISTENT)
    J->>N: onMessage() (déduplication eventId)
    S->>D: debit(account, Virement #2 = 200 MAD)
    D-->>S: OK (operationId)
    S->>J: Publish TRANSFER_EXECUTED
```

### 3.2 RM-02 : Demande de crédit, seuils 40 % / 45 % et dérogation directeur

```mermaid
sequenceDiagram
    participant C as Conseiller
    participant CS as CreditServiceBean
    participant DIR as Directeur d'agence
    participant J as Artemis JMS
    participant AN as Analyste Risque

    C->>CS: submitApplication(ratio = 43%)
    CS-->>C: status = BLOCKED_DEBT_RATIO (>40% et <=45%)
    DIR->>CS: directorOverride(justification obligatoire, != requester)
    CS->>CS: status = DIRECTOR_APPROVED, overrideApplied = true
    CS->>J: Publish CREDIT_DEBT_OVERRIDE_ALERT
    AN->>CS: analystDecision(approved = true)
    CS-->>AN: status = APPROVED + Contrat PDF 1.4
```

### 3.3 RM-06 & RM-07 : Double validation et concurrence atomique
- **RM-07** : `AccountDebitServiceBean` acquiert un verrou `LockModeType.PESSIMISTIC_WRITE` sur `BankAccount` dans la transaction JTA avant vérification `balance + overdraftLimit >= amount`. Deux transactions concurrentes ne peuvent jamais dépenser deux fois le même solde.
- **RM-06** : plafond externe cumulé de `20 000 MAD/jour`, double validation obligatoire par 2 approbateurs distincts (≠ demandeur) au-delà de `50 000 MAD`, blocage en ligne de 24 h (`TransferSecurityBlock`) persisté en `REQUIRES_NEW` après > 3 codes erronés.

### 3.4 RM-08 : Journal d’audit append-only
- Entité `AuditLog` (`updatable = false`, `@PreUpdate`/`@PreRemove` → `AuditImmutableException`).
- `AuditServiceBean.record(...)` en `REQUIRES_NEW` : garantit la traçabilité même lorsqu’un accès `403` ou un échec métier provoque un rollback.
- `PUT /api/v1/audit/{id}` et `DELETE /api/v1/audit/{id}` sont systématiquement refusés (`403`) même pour `ADMIN`, et la tentative est elle-même journalisée.

---

## 4. Sécurité S-01 à S-12

| Exigence | Implémentation | Preuve / Test |
|---|---|---|
| `S-01`, `S-03` | Realm Keycloak `bankcore`, `JwtTokenValidator` (RS256/HS256, `exp`, `iss`, `aud`, rôles) | `SecurityS01ToS12Test` |
| `S-02`, `S-06` | `@DeclareRoles` (7 rôles), `@RolesAllowed`, `RoleAccessFilter` (401/403 serveur) | `PortalSecurityFiltersTest` |
| `S-05` | `PasswordPolicy` (≥ 12 car. complexes, verrouillage après 5 échecs) | `SecurityS01ToS12Test` |
| `S-07`, `S-08` | Contrôle portefeuille + délégations 1–30 j (403 journalisé), `AccountantAccountViewDto` | `RM08Test` |
| `S-09`, `S-10` | `CsrfFilter` (`_csrf`), JSTL `<c:out>`, zéro scriptlet dans JSP/Tag | `PortalSecurityFiltersTest` |
| `S-11` | Requêtes JPQL/Criteria strictement paramétrées partout | Revue statique + tests H2 |
| `S-12` | `CSP`, `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `HSTS` | `SecurityS01ToS12Test` & `PortalSecurityFiltersTest` |

---

## 5. Stratégie de tests, couverture et données `D-11`

- **52 tests automatisés verts** (`mvn verify`) :
  - `bankcore-core` : 44 tests (`RM01Test`, `RM02Test`, `RM06Test`, `RM07Test`, `RM08Test`, `SecurityS01ToS12Test`, `StatementAndAdvisorSearchTest`, `AccountServiceBeanTest`, `ClientDocumentServiceBeanTest`, `DocumentStorageTest`, `BankAccountPersistenceTest`, `BankAccountTest`, `ClientTest`, `MoneyTest`).
  - `portal-web` : 4 tests (`PortalSecurityFiltersTest`).
  - `notification-service` : 4 tests (`TransferNotificationMDBTest`).
- **Couverture JaCoCo** : rapport généré automatiquement lors de `mvn verify` (`backend/bankcore-core/target/site/jacoco/index.html`) avec contrôle de seuil ≥ 60 % sur le cœur métier.
- **Données synthétiques `D-11`** (`scripts/seed-demo-data.ps1`) vérifiées sur `bankcore_demo` : 3 agences, 10 conseillers + 6 comptes démo (7 rôles), 302 clients, 304 comptes, 1 000 opérations.

---

## 6. Bilan individuel et déclaration honnête des assistants IA

### Bilan personnel
- **Points forts :** maîtrise de la modélisation JPA/PostgreSQL (`V1`–`V7`), transactions JTA (`REQUIRED` / `REQUIRES_NEW`), verrous pessimistes, programmation différée avec horloge injectable (`MutableClock`), messagerie JMS persistante/DLQ et tests automatisés ciblés.
- **Limites assumées :** l’authentification OIDC complète entre Keycloak et le conteneur WildFly ainsi que la recette navigateur complète du portail restent à finaliser en environnement de déploiement ; les modules hors périmètre solo (cartes, fraude, SOAP, WebSocket) ont été volontairement exclus conformément à la variante individuelle.

### Déclaration d’utilisation des assistants IA
Des assistants IA (GitHub Copilot / Antigravity) ont été utilisés comme aide au développement pour :
- la génération initiale de classes répétitives (DTO, entités JPA, migrations SQL, tests JUnit/Mockito, documentation OpenAPI/Postman) ;
- le diagnostic d’erreurs d’environnement Docker (montage `broker.xml` Artemis, cache BuildKit Maven, doublon Compose).

L’ensemble du code, des tests (`mvn verify`), des migrations SQL et des résultats a été revu, exécuté et validé localement avant chaque commit sur la branche unique `main`.
