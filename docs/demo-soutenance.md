# Scénario de démonstration — Soutenance & Vidéo (5 minutes max)

## 0:00 – 0:45 | Infrastructure & Architecture (Docker + D-11)
1. Montrer `docker compose -f docker-compose.yml -f docker-compose.apps.yml ps` : `postgres`, `artemis`, `keycloak`, `bankcore-core` (`8082`), `notification-service`, `portal-web` (`8083`) tous **`Up (healthy)`**.
2. Montrer les compteurs `D-11` dans `bankcore_demo` (`3` agences, `10` conseillers, `302` clients, `304` comptes, `1 000` opérations).

## 0:45 – 1:45 | Clients, comptes & virements RM-06 / RM-07
1. Dans Postman (`docs/bankcore.postman_collection.json`), exécuter `GET /clients?advisor=conseiller-01` (`F-05`) et `GET /accounts/1/operations/statement?year=2026&month=6` (`F-03`).
2. Montrer `RM06Test` (plafond 20k, double validation > 50k, blocage 24 h après > 3 codes) et `RM07Test` (deux débits concurrents sur un même solde : un seul passe, découvert jamais dépassé).

## 1:45 – 2:45 | RM-01 & JMS vers notification-service
1. Expliquer la file FIFO `ScheduledTransfer` + `TransferRetryScheduler` (`@Schedule` 2 h / 24 h) dans `RM01Test`.
2. Ouvrir la console Artemis (`http://localhost:8161/console/`) pour montrer `TransferQueue` et `DLQ`.
3. Montrer `TransferNotificationMDBTest` : déduplication idempotente sur `eventId` et rollback vers `DLQ` sur message invalide.

## 2:45 – 3:45 | Crédits RM-02 & Contrat PDF
1. Dans Postman : `POST /credits/simulations` (`100 000 MAD / 12 mois / 6 %` → `8 606.64 MAD`).
2. Soumettre un crédit à 43 % (`BLOCKED_DEBT_RATIO`), appliquer `POST /credits/applications/{id}/director-override` avec justification obligatoire → alerte JMS analyste, puis télécharger `GET .../contract.pdf` (contrat PDF 1.4 valide).
3. Montrer `RM02Test` (refus définitif > 45 % et interdiction d’auto-validation).

## 3:45 – 4:45 | Administration, Audit RM-08 & Sécurité S-01..S-12
1. Dans Postman : `GET /audit/export.csv` (qui, quoi, quand, IP), puis `DELETE /audit/1` → **`403 AUDIT_IMMUTABLE`** même pour `ADMIN` (et tentative journalisée).
2. Montrer `RM08Test` (délégation 1–30 j, refus 403 hors portefeuille, vue `COMPTABLE` sans identité client).
3. Montrer `PortalSecurityFiltersTest` & `SecurityS01ToS12Test` (JWT RS256, CSRF `403`, RBAC `401`/`403`, en-têtes CSP/HSTS/DENY, zéro scriptlet JSP).

## 4:45 – 5:00 | Bilan & Suite de tests
- Lancer `mvn verify` : **52/52 tests verts** + rapport JaCoCo ≥ 60 % sur le cœur métier.
