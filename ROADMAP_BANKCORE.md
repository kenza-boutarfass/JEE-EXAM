# Roadmap complet du projet BankCore

> **But :** transformer le cahier des charges « Projet 4 : BankCore » (J2EE 2026) en plan de réalisation, avec critères de validation, commits suggérés, tâches manuelles et prompts Copilot. Le plan initial sur 8 semaines est conservé; un calendrier express sur 7 jours est ajouté ci-dessous sans supprimer d’exigence.
>
> **Important :** ce document organise le travail, mais ne garantit pas une note. La note dépend de la conformité au cahier des charges, de la qualité réelle, des consignes de l’enseignant et de ta capacité à expliquer et modifier le code pendant la soutenance. L’IA est autorisée par le sujet à condition de déclarer son usage et de comprendre tout le code rendu.

## 1. Comment utiliser ce roadmap

1. Commence par confirmer la taille du groupe, la variante métier attribuée et les règles de notation avec l’enseignant.
2. Crée une issue GitHub par fonctionnalité ou exigence importante et remplace `#<issue>` dans les exemples de commits par son vrai numéro.
3. Suis les étapes dans l’ordre, mais livre de petits changements testés : un commit par changement cohérent, pas un commit géant à la fin.
4. Copie le prompt de l’étape dans Copilot après avoir ouvert le dépôt. Demande-lui d’abord d’inspecter le code existant et de travailler uniquement sur l’étape courante.
5. Ne valide aucun code que tu n’as pas relu, testé et compris. Exécute les étapes manuelles toi-même.
6. Garde ce document comme checklist : demande à Copilot de mettre automatiquement à jour les statuts liés à l’étape qu’il vient de traiter, uniquement selon les preuves obtenues.
7. Pour le calendrier express, utilise l’IDE VS Code avec l’extension GitHub Copilot activée. Les noms et disponibilités des modes peuvent varier selon la version et le compte; n’achète rien si tu veux rester à coût nul.

### Calendrier express : tout le roadmap en 7 jours

**Le périmètre n’est pas réduit.** Les 31 étapes détaillées plus bas, les fonctionnalités du périmètre de ton groupe, les règles RM, les exigences techniques/sécurité/DevOps, les livrables et les fonctions enrichissantes restent listés. Ce calendrier les regroupe par journée; il ne transforme pas les exigences du cahier des charges en fonctions déjà réalisées.

**Avertissement honnête :** réaliser, intégrer, tester et documenter seul le périmètre complet de quatre étudiants en sept jours est extrêmement ambitieux et ne peut pas être garanti. Le calendrier est beaucoup plus plausible avec une équipe qui travaille en parallèle sur des blocs séparés, un environnement déjà opérationnel et une validation rapide de l’enseignant. Si tu es seul, prévois de longues journées, utilise les jalons comme ordre de priorité, et signale les éléments non vérifiés au lieu de les présenter comme terminés. Ne sacrifie jamais les tests de sécurité, l’intégrité des virements ni la compréhension du code pour cocher plus de cases.

**Statuts à utiliser partout dans le roadmap :** `À faire` (valeur initiale), `En cours`, `Terminé` ou `Bloqué`. Copilot doit modifier lui-même les statuts au début et à la fin de chaque demande de réalisation. `Terminé` et `[x]` ne sont permis que lorsque le travail correspondant est réalisé et les validations exigées ont réussi. Si une validation manuelle reste à faire, conserve `En cours`, laisse la case non cochée et indique précisément l’action requise. Pour `Bloqué`, conserve la case non cochée et indique brièvement le blocage. Ne change jamais les statuts des tâches non concernées.

#### Règle obligatoire de mise à jour automatique des statuts

Pour chaque tâche demandée à Copilot dans VS Code :

1. Avant de modifier le code, passe l’étape détaillée correspondante de `À faire` à `En cours`. Pour un sous-élément de checklist commencé, passe aussi son statut à `En cours` et laisse sa case `[ ]`.
2. À la fin, inspecte le diff et exécute les tests/commandes ciblés. Copilot met à jour le statut de l’étape, les checklists F/RM/S/D/livrables directement concernées et la ligne de journée si elle est entièrement terminée.
3. Passe à `Terminé` et coche `[x]` seulement si le code/documentation est présent, les vérifications attendues ont réellement réussi et aucune action manuelle obligatoire liée à cette tâche ne reste à faire.
4. Si le code est prêt mais qu’une démonstration navigateur, configuration GitHub/Keycloak, décision de l’enseignant ou autre action manuelle reste nécessaire, conserve `En cours` et écris dans le statut ce qui manque; ne marque pas artificiellement la tâche terminée.
5. Si un échec ou une dépendance empêche de poursuivre, utilise `Bloqué — <raison courte>`. Après résolution, repasse à `En cours`, puis à `Terminé` uniquement après validation.
6. Modifie dans `ROADMAP_BANKCORE.md` uniquement les statuts et cases des tâches concernées. Préserve intégralement le texte des exigences, des étapes, les autres statuts et le reste du document.

**Suffixe à ajouter à tout prompt d’étape si tu ne réutilises pas le prompt de démarrage :**

> Mets à jour automatiquement les statuts dans `ROADMAP_BANKCORE.md` pour cette étape et ses critères directement concernés. Passe-les à `En cours` avant l’implémentation. Après les changements, exécute les tests ciblés et lis leurs résultats. Passe à `Terminé` et coche `[x]` uniquement si les validations attendues ont réellement réussi et qu’aucune vérification manuelle ne reste; sinon conserve `En cours` et inscris précisément ce qui reste à faire. Si tu es bloqué, inscris `Bloqué — <raison>`. Ne touche à aucun autre statut et ne réécris/supprime aucune autre partie du roadmap. Rapporte les tests réellement lancés et les statuts modifiés.

| Jour | Étapes du présent document à réaliser | Résultat vérifiable avant de passer au jour suivant | Statut |
|---|---|---|---|
| **Jour 1 — cadrage et démarrage** | Étapes 1–4 : périmètre et backlog, architecture/ADR, dépôt et squelette Maven, premier Compose. Lire aussi le périmètre du groupe et configurer Copilot dans VS Code. | Le dépôt démarre ou échoue avec une erreur diagnostiquée; stack/périmètre confirmés; README, `.env.example`, `.gitignore`, branche unique `main` et backlog présents; première compilation lancée. | En cours |
| **Jour 2 — cœur et interface** | Étapes 5–7 : modèle JPA, F-01 à F-05, Servlet/JSP/JSTL/i18n/CSRF. Commencer les données de démonstration et écrire les tests métier au fil de l’eau. | Compilation du cœur, migrations applicables, parcours client/compte démontrable, recherche paginée et upload contrôlé; aucune entité JPA exposée. | À faire |
| **Jour 3 — virements et événements** | Étapes 8–10 : F-06 à F-10, RM-01/RM-06/RM-07, JMS, tests de concurrence/idempotence. | Tests nommés des règles concernées; cas de double débit reproductible; gestion de retry testée par horloge contrôlable; événements et DLQ vérifiés. | À faire |
| **Jour 4 — crédits et conformité** | Étapes 11–13 : F-11 à F-14, RM-02/RM-03, SOAP/WSDL, tests RM applicables, qualité et tag intermédiaire si réellement prêt. | Parcours crédit et refus/attente SOAP démontrés; `RM01Test`–`RM08Test` créés pour les règles applicables; résultats de tests et couverture réellement mesurés. | À faire |
| **Jour 5 — services et sécurité** | Étapes 14–20 : Gateway/Keycloak, cartes, fraude et notifications selon périmètre, rôles/audit, exigences S-01 à S-18, KYC/conformité. | Services accessibles derrière le Gateway; démonstration 401/403 et contrôle de propriété; événements et notifications simulées; audit non modifiable testé. | À faire |
| **Jour 6 — expérience, déploiement et CI** | Étapes 21–26 : revue, F-28 à F-32 selon périmètre, conteneurs et seed, observabilité D-12–D-14, CI/scans complets. Ajouter les enrichissements du §7 seulement après les exigences. | Compose complet démarre depuis un clone propre; données synthétiques chargées; CI/tests/scans exécutés; métriques, logs corrélés et dashboard vérifiés. | À faire |
| **Jour 7 — livraison et soutenance** | Étapes 27–31 : OpenAPI/WSDL/Postman, rapport 15–25 pages, déclaration IA, README, vidéo ≤5 min, release GHCR/Compose production, recette, répétition et tag final. Finir les fonctions enrichissantes/bonus planifiés seulement si elles sont réellement implémentées et testées. | Checklist finale renseignée avec preuves; application relancée depuis zéro; livrables présents; release/tag seulement si valide; chaque membre sait expliquer et modifier son code. | À faire |

#### Routine de travail dans Copilot pour chaque étape

1. **Avant de demander des modifications :** ouvre le dépôt dans VS Code, vérifie que tu es sur l’unique branche `main` et vérifie l’état Git; lis les fichiers concernés et les consignes du projet. Dans Copilot Chat, demande une inspection courte des fichiers et des tests existants.
2. **Demande une seule tranche cohérente :** donne le prompt de l’étape correspondante et demande d’abord quels fichiers il compte modifier. Évite « fais tout le projet » en une requête; ça augmente les erreurs et rend les changements difficiles à contrôler.
3. **Applique et inspecte :** utilise le mode d’édition/Agent disponible dans ta version de VS Code, examine les diffs fichier par fichier et refuse les changements hors périmètre. N’accepte pas automatiquement un ajout de dépendance, une migration, une suppression ou une modification de sécurité.
4. **Teste tout de suite :** demande à Copilot la commande ciblée, exécute-la dans le terminal intégré et lis la sortie complète. Si le test échoue, donne l’erreur exacte et demande un correctif minimal; ne lui demande pas de supprimer ou contourner le test.
5. **Valide manuellement :** démarre l’application et teste le flux concerné, notamment les rôles, les erreurs, les limites et les interactions Docker/JMS. Une génération de code ou un test unitaire isolé ne prouve pas qu’un parcours est complet.
6. **Committe petit :** inspecte `git diff`, lance `git status`, vérifie l’absence de secrets, puis crée toi-même un commit conventionnel qui correspond au changement vérifié. N’invente pas de numéro d’issue ni de preuve.
7. **Fin de chaque étape/journée :** demande à Copilot de mettre à jour les statuts conformément à la règle ci-dessus et de rapporter les preuves. Vérifie le diff du roadmap pour confirmer que seuls les statuts/cases concernés ont changé. Ne coche pas une exigence juste parce que Copilot a généré du code.

**Prompt de démarrage à coller dans Copilot Chat (une fois par dépôt) :**

> Tu m’aides à réaliser BankCore dans ce dépôt VS Code. Le cahier des charges et `ROADMAP_BANKCORE.md` sont la source de vérité. Je réalise le projet seule : reste sur la branche unique `main`, ne crée ni branche `develop`/`feature`, ni Pull Request; propose de petits commits conventionnels, mais ne committe rien sans ma demande. Respecte l’arborescence : portail Servlet/JSP sous `frontend/portal-web`, cœur Jakarta EE et microservices sous `backend/`, infrastructure sous `infra/`, documentation sous `docs/`, scripts sous `scripts/`, workflows sous `.github/workflows/`, avec un agrégateur Maven à la racine. Ne supprime, ne remplace et ne contourne aucune exigence ou fonctionnalité listée. Travaille uniquement sur l’étape que je vais nommer et conserve les conventions existantes. Avant d’éditer, inspecte les fichiers concernés, résume les changements proposés et les tests pertinents. N’invente ni règle métier manquante, ni résultat de test, ni secret. Modifie automatiquement dans `ROADMAP_BANKCORE.md` le statut de l’étape et des critères directement concernés : passe à `En cours` au démarrage, puis à `Terminé`/`[x]` seulement après validations réussies et actions manuelles terminées; sinon garde `En cours` avec ce qui manque ou `Bloqué — raison`. Ne touche à aucun autre statut ni au texte du roadmap. N’édite pas d’autres fichiers hors scope. Après édition, explique les changements, les tests réellement lancés, les statuts mis à jour et les actions manuelles restantes.

**Attention aux actions manuelles :** Copilot ne peut pas, à ta place, inviter l’enseignant, obtenir sa variante métier ou son barème, régler les options du compte GitHub, créer des secrets sécurisés, fournir un accord académique, prouver un test navigateur ou garantir que l’équipe sait expliquer le code. Ces tâches restent dans les lignes « Manuel » des étapes.

Les commits ci-dessous sont des **noms proposés**, pas des commits à créer tels quels sans vérifier le travail. Format conseillé :

```text
<type>(<fonctionnalite>): <description courte> (#<issue>)
```

Types usuels : `feat`, `fix`, `test`, `docs`, `build`, `ci`, `refactor`. **Comme tu réalises le projet seule, garde une seule branche `main`** et fais-y des commits petits, conventionnels et vérifiés; tu n’as pas besoin de créer `develop`, des branches `feature/...`, ni de Pull Requests. Cette adaptation correspond au périmètre individuel du sujet (Git exigé; la CI est conseillée). Les règles de branches multiples et de Pull Request restent indiquées plus bas pour les groupes de 2 étudiants ou plus, pour lesquels les exigences DevOps sont obligatoires. Si l’enseignant demande explicitement autre chose pour ton groupe, suis sa consigne.

## 2. Périmètre à respecter selon le groupe

Le cahier des charges adapte le périmètre à la taille du groupe. Ne présente pas une fonction hors périmètre comme une exigence obligatoire et n’abandonne pas les fonctions exigées :

| Groupe | Périmètre minimum donné par le sujet |
|---|---|
| 1 étudiant | Cœur Jakarta EE : clients, comptes, virements, crédits et administration/audit (modules 5.1 à 5.3 et 5.10), JMS vers le microservice de notifications, sécurité S-01 à S-12, Dockerfile et Compose. Git exigé, CI conseillée. |
| 2 étudiants | Périmètre d’un étudiant + cartes et conformité avec SOAP + Gateway + CI complète. Pas de conseil à distance ni d’anti-fraude. Exigences DevOps de la section 9 obligatoires. |
| 3 étudiants | Tout sauf conseil à distance (module 5.8). D-12 et D-13 obligatoires. DevOps complet. |
| 4 étudiants | Périmètre complet, dont tous les microservices, le conseil à distance et toutes les exigences DevOps. |

### Git adapté à ton projet individuel

- Branche de travail unique : `main`; vérifie-la dans VS Code avant chaque tâche.
- Commits fréquents sur `main`, avec des messages conventionnels tels que `feat(F-01): ajouter la gestion des clients` ou `test(RM-07): vérifier les débits concurrents`. Garde les modifications petites et cohérentes.
- Pas de branche `develop`, pas de branche par fonctionnalité et pas de PR obligatoires quand tu es seule. Fais une auto-revue du diff (`git diff`) et vérifie les tests avant chaque commit.
- Garde des sauvegardes via Git et des tags de version lorsqu’un jalon est réellement validé. Ne crée pas de faux commits ou de commits rétrodatés.
- Cette adaptation ne supprime pas les règles D-02/D-03 du cahier des charges : elles sont obligatoires dans le sujet pour les groupes de 2 étudiants ou plus. Si l’enseignant exige ces règles aussi pour une personne seule, demande-lui comment appliquer la revue indépendante sans inventer une seconde personne.

## 3. Réalisation gratuite à 100 % : stratégie réaliste

La cible de ce plan est un projet réalisable **localement**, sans compte cloud payant, carte bancaire, API commerciale, SMS réel ni transaction financière réelle. Les outils proposés sont open source ou ont une utilisation locale gratuite. Les quotas, conditions de licence et offres gratuites des plateformes peuvent changer : vérifie-les avant de t’y inscrire.

| Besoin | Option sans coût pour le projet |
|---|---|
| IDE et Java | VS Code ou IntelliJ Community, JDK 21, Maven |
| Cœur et microservices | WildFly/Payara + Jakarta EE 10 pour le cœur; Spring Boot 3 pour les services, selon la stack validée |
| Données et messagerie | PostgreSQL, ActiveMQ Artemis, MongoDB si utile; Redis seulement si réellement utilisé |
| Identité | Keycloak en conteneur local |
| Simulation SOAP et email | Simulateur Banque centrale local + MailHog local; SMS affiché comme simulé |
| Conteneurs | Docker Compose local. Docker Desktop est gratuit sous certaines conditions d’utilisation; vérifie la licence applicable à ton cas. Une installation Docker Engine compatible est une alternative quand disponible. |
| Qualité et tests | JUnit 5, Mockito, JaCoCo, Testcontainers; OWASP Dependency-Check et Trivy selon disponibilité locale |
| Observabilité | Prometheus + Grafana en local |
| Versionnement et CI | Git local. GitHub Free peut suffire pour le dépôt et une CI limitée par quotas; les étapes locales restent possibles si les quotas sont atteints. |
| Documentation API | OpenAPI/Swagger, WSDL et collection Postman ou outil équivalent gratuit |
| Rapport et présentation | Markdown/LibreOffice, diagrammes Mermaid/PlantUML, capture d’écran et enregistrement local |

**Pour garder le coût nul :**

- Ne déploie pas sur une VM ou un cloud payant. Le déploiement cloud est un bonus, pas une condition nécessaire au périmètre standard.
- N’intègre aucune passerelle de paiement, aucun vrai SMS et aucun service bancaire externe : tout est simulé.
- N’ajoute pas de produit SaaS payant. Le sujet cite SonarCloud dans son pipeline CI; si son usage gratuit n’est pas disponible pour ton dépôt, demande à l’enseignant si une analyse gratuite locale (par exemple SonarQube Community) est acceptée. Ne prétends pas avoir exécuté SonarCloud si ce n’est pas le cas.
- Garde les secrets locaux dans `.env` ignoré par Git, avec des valeurs factices dans `.env.example`. Ne mets jamais un secret réel dans le dépôt, les prompts ou les captures.
- Une pile complète de nombreux conteneurs peut demander beaucoup de mémoire. Commence avec les composants du périmètre de ton groupe et documente les ressources nécessaires.

## 4. Architecture cible et décisions à faire valider

Architecture hybride imposée : interfaces Web/API → API Gateway avec validation de jeton → cœur Jakarta EE et microservices; communication synchrone REST (SOAP pour la Banque centrale), communication asynchrone JMS/RabbitMQ. Chaque composant s’exécute dans son propre conteneur. Chaque microservice possède sa base et aucune table n’est partagée entre services. Toute entité JPA reste dans sa couche : échanges interservices en DTO.

### Organisation des dossiers du monorepo

Le dépôt est organisé avec deux dossiers applicatifs principaux, **`frontend/`** et **`backend/`**, puis les dossiers transverses à la racine. Cette séparation concerne d’abord l’organisation du code source; elle ne supprime aucune technologie du sujet et ne signifie pas que le frontend peut contourner le Gateway ou les règles d’autorisation du backend.

```text
bankcore/
├── frontend/
│   └── portal-web/                 # WAR Jakarta EE : Servlets, Filters, JSP/JSTL, tags, CSS/JS, i18n
│       ├── src/main/java/
│       ├── src/main/webapp/        # JSP, WEB-INF, ressources statiques
│       ├── src/test/
│       └── pom.xml
├── backend/
│   ├── bankcore-ear/               # assemblage/déploiement du cœur si l’option EAR est retenue
│   ├── bankcore-ejb/               # EJB, règles métier, timers, transactions et audit
│   ├── bankcore-persistence/       # entités JPA, repositories, migrations, DTO internes
│   ├── bankcore-api/               # JAX-RS, contrats REST, DTO publics, ExceptionMapper
│   ├── card-service/               # microservice + base dédiée
│   ├── fraud-service/              # microservice + base dédiée si dans le périmètre
│   ├── compliance-service/         # microservice + client SOAP + base dédiée
│   ├── notification-service/       # microservice + base dédiée
│   ├── api-gateway/                # Gateway; toutes les routes externes y passent
│   ├── service-discovery/          # Eureka/Consul, si retenu et validé
│   ├── config-server/              # configuration centralisée, si retenue et validée
│   ├── central-bank-simulator/     # simulateur SOAP/JAX-WS et WSDL, conteneur séparé
│   └── pom.xml                     # agrégateur Maven du backend
├── infra/
│   ├── keycloak/                   # configuration non secrète du realm
│   ├── messaging/                  # configuration broker, queues/topics/DLQ
│   ├── observability/              # Prometheus, Grafana et dashboards
│   └── docker/                     # scripts/configurations de conteneurs partagés
├── docs/                           # ADR, schémas, API, rapport et procédures
├── scripts/                        # scripts locaux de démarrage, seed et vérification
├── .github/
│   ├── copilot-instructions.md     # consignes persistantes pour la mise à jour des statuts
│   └── workflows/                 # CI et release
├── .env.example                    # noms et valeurs factices uniquement
├── .gitignore
├── docker-compose.yml              # Compose de développement à la racine
├── docker-compose.prod.yml         # Compose d’images publiées, sans build
├── pom.xml                         # agrégateur Maven racine : backend + frontend
└── README.md
```

**Règles pour garder cette structure cohérente :**

- `frontend/portal-web` contient la présentation exigée par le cours : Servlets, au moins 3 Filters, Listener, JSP/JSTL sans scriptlets, tag personnalisé, ressources FR/EN et ressources CSS/JS. Il appelle les API par le Gateway; aucune règle métier importante n’est implémentée uniquement dans les pages.
- Le cœur métier, EJB, JPA, transactions, JMS et API REST sont sous `backend/`. Les microservices et le simulateur SOAP ont chacun leur module et leur base isolée lorsque le service possède des données.
- Le `pom.xml` à la racine agrège les modules applicatifs; `backend/pom.xml` peut agréger uniquement les modules backend. La commande de build racine doit compiler le frontend et le backend ensemble.
- Les fichiers de déploiement Compose, le `.env.example`, README et workflows restent à la racine selon le cahier des charges; les configurations partagées non secrètes sont rangées sous `infra/` et les documents sous `docs/`.
- Ne crée pas des répertoires `fraud-service`, `service-discovery` ou `config-server` vides si ces composants ne sont pas dans le périmètre confirmé. Pour le périmètre complet, ils doivent être implémentés, testés et démarrables.
- Le schéma pédagogique place Servlet/JSP dans le cœur Jakarta EE. Les garder dans `frontend/portal-web` est une séparation de code valide à discuter, mais le mode exact de déploiement (WAR autonome dans son conteneur Jakarta EE ou WAR assemblé avec le cœur) doit être confirmé avec l’enseignant avant de figer l’architecture. Dans les deux options, respecte les conteneurs requis, le Gateway, Jakarta Security et les appels backend en DTO.

Stack de référence du sujet :

- Java 21, Jakarta EE 10, Maven; WildFly 31+ ou Payara 6+ pour le cœur.
- Spring Boot 3 ou Quarkus pour les microservices.
- PostgreSQL 16, MongoDB 7, ActiveMQ Artemis ou RabbitMQ, Redis, Keycloak 24+.
- Gateway, découverte de services (Eureka ou Consul), configuration centralisée, résilience (Resilience4j ou MicroProfile Fault Tolerance) et health checks.

Décisions d’architecture à consigner dans un ADR (courte décision motivée) et à faire valider en semaine 1 : WildFly ou Payara; broker JMS; technologie de Gateway; mode de découverte/configuration; nombre et emplacement des bases; stockage externe des justificatifs; compatibilité de la stack Java 21/Jakarta EE 10 choisie. Ne remplace pas une technologie évaluée par un simple substitut sans accord.

## 5. Planning détaillé initial sur 8 semaines (conservé)

Les étapes et le contenu du planning ci-dessous sont conservés intégralement comme séquencement détaillé et référence de couverture. Pour la contrainte d’une semaine, utilise le regroupement par journées de la section 1; les numéros d’étapes du tableau renvoient exactement aux étapes détaillées ci-dessous.

### Semaine 1 — cadrage, dépôt, architecture et lancement reproductible

#### Étape 1 — Cadrer le sujet, le groupe et le backlog | **Statut : En cours — variante d’ingénieur documentée; confirmation de l’enseignant restante**

- **À faire :** obtenir la variante métier; confirmer le nombre de membres et les fonctionnalités exigées; établir la matrice des rôles et les responsables; créer les issues F-01 à F-35 applicables, RM-01 à RM-08, S-01 à S-18 et D-01 à D-14. Les IDs hors périmètre peuvent être marqués « hors périmètre selon le sujet ».
- **Commit proposé :** `docs: cadrer le périmètre BankCore et le backlog (#<issue>)`
- **Manuel :** créer le dépôt GitHub et ajouter l’enseignant comme collaborateur dès la semaine 1. Comme tu es seule, garde uniquement `main` et travaille sans branches de fonctionnalité ni PR obligatoires. Crée le backlog/projet Kanban selon les consignes, et renseigne dans le README ta variante et le fait que tu réalises seule le projet. La création de `develop`, branches de fonctionnalité, protection de `main` et workflow par PR concerne le périmètre obligatoire des groupes de 2 étudiants ou plus.
- **Prompt Copilot :**
  > Lis le cahier des charges BankCore et le README existant. Prépare une checklist traçable des exigences F-01 à F-35, RM-01 à RM-08, S-01 à S-18, D-01 à D-14 et livrables, sans inventer de règles. Signale les éléments qui varient selon une équipe de 1, 2, 3 ou 4 étudiants et les informations que seul l’enseignant peut fournir. Mets à jour uniquement la documentation de cadrage demandée; n’implémente pas encore les fonctions.

#### Étape 2 — Choisir et documenter l’architecture | **Statut : En cours — valider avec l’enseignant l’exigence de Gateway pour le périmètre individuel**

- **À faire :** schéma de composants et de déploiement; adopter l’arborescence `frontend/`, `backend/`, `infra/`, `docs/`, `scripts/` décrite à la section 4; responsabilités de chaque service; frontières de données; contrats DTO; flux synchrones et JMS; ADR de stack; séquences préliminaires RM-01 et RM-03.
- **Commit proposé :** `docs: documenter architecture hybride et décisions techniques (#<issue>)`
- **Manuel :** vérifier la compatibilité des versions retenues, dessiner le schéma, justifier les choix et demander l’accord de l’enseignant pour toute déviation de la stack de référence.
- **Prompt Copilot :**
  > À partir du périmètre confirmé, propose une architecture hybride conforme au cahier des charges BankCore et organise le monorepo avec `frontend/`, `backend/`, puis `infra/`, `docs/`, `scripts/` et `.github/`. Le frontend contient le portail Jakarta EE Servlet/JSP/JSTL; le backend contient le cœur EJB/JPA/JAX-RS/JMS et les microservices applicables; toutes les requêtes externes passent par le Gateway. Produis une arborescence, un schéma et des ADR sur les conteneurs/frontières de données. Le sujet place Servlet/JSP dans le cœur : signale que le choix WAR autonome ou assemblé doit être validé par l’enseignant. N’invente pas la variante métier et ne retire aucune technologie obligatoire.

#### Étape 3 — Créer le squelette compilable et le socle Git | **Statut : Bloqué — JDK 21 absent, JDK 17 détecté**

- **À faire :** monorepo Maven structuré selon la section 4 : `frontend/portal-web`, modules applicatifs sous `backend/`, répertoires transverses `infra/`, `docs/`, `scripts/` et `.github/` avec `.github/copilot-instructions.md` et `.github/workflows/`; agrégateur Maven à la racine; modules vides qui compilent; `.gitignore`, `.env.example` sans secrets, README de démarrage; conventions de commits sur l’unique branche `main`; premier pipeline CI de compilation/tests si retenu.
- **Commit proposé :** `build: initialiser le monorepo Maven et le socle CI (#<issue>)`
- **Manuel :** installer JDK 21, Maven et Docker; vérifier `java -version`, `mvn -version`; créer `.env` localement à partir de l’exemple sans le committer; travailler et committer sur `main`; lancer les tests/CI. La PR et la relecture d’un autre membre sont obligatoires pour les groupes de 2+ selon le sujet, pas pour le périmètre d’un étudiant.
- **Prompt Copilot :**
  > Examine d’abord le dépôt et ses outils déjà présents. Mets en place le squelette Maven multi-module avec les deux dossiers applicatifs `frontend/` et `backend/`, puis les dossiers transverses `infra/`, `docs/`, `scripts/` et `.github/` comme décrit dans `ROADMAP_BANKCORE.md`. Crée `.github/copilot-instructions.md` avec les consignes persistantes de mise à jour automatique des statuts, sans y recopier ni modifier les exigences métier. Le `pom.xml` racine doit agréger frontend et backend. Place le portail Servlet/JSP dans `frontend/portal-web`; place EJB/JPA/JAX-RS/JMS et les microservices dans `backend/`. Ne supprime ni ne déplace de fichiers existants sans expliquer pourquoi et demander confirmation si le dépôt contient déjà du code. Ajoute `.gitignore`, `.env.example` sans secret, README minimal et CI de compilation/tests. Utilise Java 21/Jakarta EE 10 validés, vérifie la commande Maven racine et explique les actions manuelles.

#### Étape 4 — Socle Docker Compose et configuration locale | **Statut : En cours**

- **À faire :** conteneurs nécessaires au périmètre; réseaux séparés frontend/backend/data; volumes nommés; healthchecks; dépendances ordonnées selon la santé; configuration par variables d’environnement; démarrage reproductible.
- **Commit proposé :** `build: ajouter le socle Docker Compose local (#<issue>)`
- **Manuel :** copier `.env.example` en `.env`; lancer `docker compose up -d`; contrôler les logs, healthchecks, ports et volumes; arrêter proprement avec `docker compose down` (ne pas supprimer les volumes qui contiennent des données utiles).
- **Prompt Copilot :**
  > À partir des modules situés sous `frontend/` et `backend/`, ajoute le Compose de développement à la racine pour le périmètre validé. Chaque composant applicatif déployé a son conteneur; définis des healthchecks réalistes, réseaux frontend/backend/data et volumes nommés pour les données persistantes. Le frontend ne doit appeler le backend qu’à travers le Gateway selon l’architecture retenue. Lis les ports et versions dans les fichiers du projet, ne les devine pas, ne mets aucun secret dans le YAML et documente les variables requises. N’ajoute pas les services hors périmètre confirmé.

### Semaine 2 — modèle métier, clients, comptes et interface de base

#### Étape 5 — Modèle JPA et persistance du cœur | **Statut : À faire**

- **À faire :** au moins 15 entités JPA pour le périmètre complet; relations 1–1, 1–N et N–N; héritage d’entité (ex. `Compte` → `CompteCourant`, `CompteEpargne`); `@Embeddable`; requêtes nommées; `@PrePersist`; `@Version`; DTO séparés; migrations et données de test.
- **Commit proposé :** `feat(F-01,F-02): créer le modèle JPA clients et comptes (#<issue>)`
- **Manuel :** valider le modèle et les cardinalités; vérifier migrations sur une base vide; décider comment mesurer les 15 entités sans créer des entités artificielles. Chaque microservice doit garder ses propres tables.
- **Prompt Copilot :**
  > Inspecte le modèle existant et les exigences F-01/F-02 ainsi que les exigences JPA du sujet. Implémente les entités, validations, relations, héritage, `@Embeddable`, callbacks et versionnement qui ont un vrai sens métier. Garde les entités dans leur module, expose seulement des DTO, utilise les migrations du projet et ajoute des tests de persistance ciblés. N’invente pas de tables partagées entre services et ne compte pas une classe technique comme entité métier sans justification.

#### Étape 6 — F-01 à F-05 : clients, comptes, documents et recherche | **Statut : À faire**

- **À faire :** créer/modifier/clôturer un client (identité, CIN, revenus, situation familiale, segment); comptes courant/épargne en MAD/EUR, RIB simulé, découvert et statut; historique chronologique et relevé mensuel; justificatifs PDF/JPG/PNG jusqu’à 10 Mo stockés hors base avec contrôle du MIME réel, nom aléatoire et stockage hors racine Web; recherche multicritère paginée (nom, CIN, compte, conseiller, segment) via Criteria API.
- **Commit proposé :** `feat(F-01-F-05): gérer clients comptes documents et recherche paginée (#<issue>)`
- **Manuel :** tester les limites de fichier (taille, extensions trompeuses, mauvais MIME), les accès à un client non autorisé, la pagination et le relevé mensuel; choisir et vérifier le répertoire de stockage local.
- **Prompt Copilot :**
  > Implémente F-01 à F-05 dans les couches et conventions déjà établies. Respecte Bean Validation, DTO, pagination et Criteria API pour la recherche. Les pièces doivent être validées par type réel et taille maximale de 10 Mo, renommées de façon imprévisible et stockées hors de la racine publique; ne fais pas confiance au nom ou au Content-Type envoyé par le navigateur. Ajoute des tests des cas valides, limites, erreurs et autorisations. N’expose jamais une entité JPA dans une réponse REST.

#### Étape 7 — Servlet/JSP, filtres, internationalisation et navigation par rôle (`frontend/portal-web`) | **Statut : À faire**

- **À faire :** dans `frontend/portal-web`, MVC avec Servlets; au moins 3 Filters (sécurité/en-têtes, journalisation, encodage); 1 Listener; JSP/JSTL/EL sans scriptlets; `c:`, `fmt:`, échappement `c:out`; tag `.tag`; layout commun et menu conditionné par rôle; français et anglais; formulaires avec CSRF. Les appels métier utilisent les DTO et passent par le Gateway. Le contrôle final des autorisations reste côté serveur.
- **Commit proposé :** `feat(web): créer le socle MVC JSP JSTL et i18n (#<issue>)`
- **Manuel :** parcourir les pages avec chaque rôle; vérifier les textes FR/EN, le rendu des erreurs, la présence du token CSRF et l’absence de scriptlets; ne pas considérer un menu masqué comme une autorisation côté serveur.
- **Prompt Copilot :**
  > Travaille uniquement dans `frontend/portal-web` (et ses tests/configurations directement nécessaires) pour le MVC Servlet/JSP. Respecte le cahier des charges : aucun scriptlet, EL/JSTL, `c:out` ou échappement équivalent, tag personnalisé, layout commun, ressources françaises et anglaises, formulaires protégés CSRF, au moins 3 Filters et 1 Listener. Utilise les DTO et appelle le backend via le Gateway; ne déplace pas les EJB/JPA dans le frontend et ne considère pas l’affichage conditionnel des boutons comme une autorisation. N’écrase aucun fichier existant; inspecte avant modification et demande confirmation avant toute suppression ou réorganisation. Ajoute des tests ou une checklist vérifiable et n’introduis pas de framework payant.

### Semaine 3 — virements sûrs, planifiés et testés

#### Étape 8 — F-06 à F-08 : bénéficiaires et parcours de virement | **Statut : À faire**

- **À faire :** bénéficiaire activé après 24 h; parcours multi-étapes compte source → bénéficiaire → montant → récapitulatif → code simulé avec EJB `@Stateful`; contrôle atomique du solde, découvert et plafond; transaction JTA explicite; règles RM-06 (plafond externe de 20 000 MAD/jour, double validation au-delà de 50 000 MAD, blocage 24 h après plus de 3 codes erronés) et RM-07 (deux débits simultanés).
- **Commit proposé :** `feat(F-06-F-08): sécuriser les bénéficiaires et virements atomiques (#<issue>)`
- **Manuel :** tester avec deux navigateurs/deux sessions et deux débits concurrents sur le même compte; vérifier qu’un seul passe si le solde ne couvre pas les deux; vérifier le découvert, les erreurs de code et le blocage en temps réel.
- **Prompt Copilot :**
  > Implémente F-06 à F-08 et RM-06/RM-07 dans le cœur Jakarta EE existant. Utilise le parcours EJB Stateful demandé, les transactions JTA et le mécanisme de verrouillage JPA déjà choisi (`@Version` ou verrou pessimiste). L’activation d’un bénéficiaire doit respecter les 24 h côté serveur. Préviens les doubles soumissions et applique atomiquement solde, découvert, plafonds, double validation et blocage après erreurs de code. Ajoute des tests concurrents/intégration nommés et des messages d’erreur compréhensibles; ne simule pas la concurrence uniquement par un test séquentiel.

#### Étape 9 — F-09/F-10 et RM-01 : exécution différée et rappels | **Statut : À faire**

- **À faire :** virements programmés et permanents; file d’exécution; Timer EJB `@Schedule`; manque de solde → attente et nouvelle tentative toutes les 2 h jusqu’à 24 h; expiration → rejet, notification, lancement du virement suivant; rappels d’échéance et alertes de solde bas; JMS, transaction JTA et idempotence.
- **Commit proposé :** `feat(F-09,F-10): ajouter la file de virements planifiés et RM-01 (#<issue>)`
- **Manuel :** tester l’horloge avec une horloge contrôlable ou une configuration de test, sans attendre 24 h réelles; vérifier reprise après redémarrage, doublons JMS, file d’attente et notification finale.
- **Prompt Copilot :**
  > Implémente F-09/F-10 et RM-01 avec Timer EJB, JMS et transactions JTA. Un manque de fonds doit programmer des tentatives espacées de 2 heures pendant 24 heures; après échéance, le virement est rejeté, le client est notifié et le suivant de la file peut s’exécuter. Rends le traitement idempotent et résistant à un redémarrage ou à la livraison répétée d’un message. Ajoute `RM01Test` avec une horloge injectable/contrôlable plutôt qu’une attente réelle, plus des tests de succès, nouvelle tentative, expiration et ordre de file. N’ajoute pas de délai arbitraire non testable.

#### Étape 10 — JMS fiable et contrat d’événements métier | **Statut : À faire**

- **À faire :** au moins une queue d’opérations à analyser, un topic d’événements métier, MDB consommateurs, messages persistants et DLQ; DTO d’événements versionnés; correlation ID; idempotence; erreurs visibles et reprises bornées.
- **Commit proposé :** `feat(messaging): ajouter les événements JMS persistants et la DLQ (#<issue>)`
- **Manuel :** couper le consommateur, publier puis le redémarrer; contrôler la persistance, la DLQ, les logs de corrélation et l’absence de perte ou double effet métier.
- **Prompt Copilot :**
  > Examine le broker et les contrats déjà présents. Mets en place une queue d’analyse, un topic d’événements métier, des consommateurs MDB, des messages persistants et une DLQ conformément au cahier des charges. Définis des DTO versionnés, un identifiant de corrélation et un traitement idempotent. Les erreurs ne doivent pas être avalées : journalise-les avec contexte non sensible et route les échecs selon une politique documentée. Ajoute des tests de livraison, répétition et échec/DLQ.

### Semaine 4 — crédits, conformité SOAP, tests de règles et première version

#### Étape 11 — F-11 à F-14 et RM-02 : crédits et validation | **Statut : À faire**

- **À faire :** simulateur (montant, durée, taux, mensualité); demande avec taux d’endettement ≤ 40 %; forçage directeur jusqu’à 45 % avec justification obligatoire et alerte analyste risque; circuit conseiller → directeur → analyste; tableau d’amortissement et contrat PDF.
- **Commit proposé :** `feat(F-11-F-14): ajouter le parcours de crédit et RM-02 (#<issue>)`
- **Manuel :** vérifier les formules avec des exemples calculés indépendamment; obtenir du sujet ou de l’enseignant les barèmes manquants; démontrer qu’un directeur ne peut pas valider sa propre demande; vérifier le PDF produit.
- **Prompt Copilot :**
  > Implémente F-11 à F-14 et RM-02 avec les règles exactes du sujet. Calcule et teste mensualité, taux d’endettement et échéancier avec `BigDecimal` et des règles d’arrondi explicites. Bloque au-dessus de 40 %; un directeur peut forcer seulement jusqu’à 45 % avec justification obligatoire, sans auto-validation, et l’analyste reçoit un événement/une alerte. Implémente le circuit dans l’ordre demandé et la génération PDF. Ajoute `RM02Test` pour seuils, justification absente, dépassement de 45 % et alerte. N’invente pas le barème Banque centrale.

#### Étape 12 — F-22/F-23, simulateur SOAP et RM-03 | **Statut : À faire**

- **À faire :** service SOAP Banque centrale dans un conteneur séparé avec WSDL livré; client JAX-WS depuis `compliance-service`; scoring, liste noire et plafond d’encours; circuit breaker et réévaluation planifiée; indisponibilité → statut `EN_ATTENTE_BANQUE_CENTRALE`.
- **Commit proposé :** `feat(F-22,F-23): intégrer le scoring SOAP et RM-03 (#<issue>)`
- **Manuel :** importer/consulter le WSDL; fournir ou faire confirmer le barème par l’enseignant; provoquer une indisponibilité du simulateur; vérifier le statut en attente, le circuit breaker puis la réévaluation, sans octroyer le crédit par défaut.
- **Prompt Copilot :**
  > Implémente F-22/F-23 et RM-03 en utilisant le contrat SOAP/WSDL réellement présent. Le service Banque centrale reste un simulateur local séparé; ne crée pas de connexion bancaire réelle et ne fabrique pas un barème prétendument fourni par l’enseignant. Applique liste noire, score et plafond d’encours selon les règles confirmées. En cas d’indisponibilité, mets la demande en `EN_ATTENTE_BANQUE_CENTRALE`, applique le circuit breaker et prévois une réévaluation planifiée. Ajoute `RM03Test` pour score accepté/refusé, liste noire, plafond et indisponibilité.

#### Étape 13 — Tests de règles métier et tag de semaine 4 | **Statut : À faire**

- **À faire :** tests unitaires JUnit 5/Mockito; tests d’intégration Testcontainers ou Arquillian; un test nommé `RM01Test` à `RM08Test` pour chaque règle applicable; premier contrôle JaCoCo; version intermédiaire `v0.1.0` en semaine 4.
- **Commit proposé :** `test: couvrir les règles métier RM-01 à RM-08 applicables (#<issue>)`
- **Manuel :** vérifier que chaque test échoue si la règle est volontairement cassée, en utilisant une copie temporaire isolée ou un test ciblé sans créer une autre branche; lancer les tests depuis un environnement propre; taguer la version après vérification et publication des notes de version.
- **Prompt Copilot :**
  > Compare les règles RM-01 à RM-08 du sujet avec les tests existants. Ajoute seulement les cas manquants, avec des tests nommés `RM01Test`…`RM08Test` pour les règles applicables. Couvre les limites, autorisations, concurrence, indisponibilité et effets asynchrones. Utilise les outils de test déjà configurés (JUnit 5, Mockito, Testcontainers ou Arquillian). Ne modifie pas le code de production pour faire passer artificiellement les tests et indique exactement les commandes exécutées.

### Semaine 5 — microservices métier, fraude et notifications

#### Étape 14 — Gateway, Keycloak et communications de service | **Statut : En cours — vérifier le démarrage local des services**

- **À faire :** toutes les requêtes applicables passent par le Gateway; validation OIDC/JWT, routage, rate limiting, correlation ID; Keycloak realm `bankcore`; rôles; client credentials pour appels service-à-service; découverte et configuration centralisée; APIs `/api/v1`, OpenAPI, codes HTTP corrects, `ExceptionMapper`.
- **Commit proposé :** `feat(security): intégrer Keycloak Gateway et contrats API v1 (#<issue>)`
- **Manuel :** créer/configurer le realm et les clients dans Keycloak; créer des comptes de démonstration factices; obtenir des jetons sans les committer; tester appel anonyme, jeton expiré, audience invalide et mauvais rôle.
- **Prompt Copilot :**
  > Examine les versions et la sécurité déjà configurées. Intègre le Gateway avec Keycloak/OIDC selon le cahier des charges : validation JWT (signature, expiration, audience), routage, correlation ID, limite de 100 requêtes/minute/utilisateur pour les API publiques et client credentials avec rôle technique dédié. Ajoute découverte/configuration centralisée seulement selon l’ADR validé. Toutes les API sont versionnées `/api/v1`, documentées OpenAPI et renvoient des codes HTTP/erreurs cohérents via le mécanisme centralisé du framework. N’ajoute aucun secret réel; donne une checklist de configuration manuelle et des tests de jetons.

#### Étape 15 — F-15 à F-18 et RM-04 : cartes simulées | **Statut : À faire**

- **À faire :** `card-service` avec base propre; cartes, plafonds, statut (active, bloquée, opposition), autorisation simulée, historique; plafond hebdomadaire, carte expirée/opposition toujours refusée, proposition d’augmentation temporaire; alertes d’expiration/plafond.
- **Commit proposé :** `feat(F-15-F-18): créer le service cartes simulées et RM-04 (#<issue>)`
- **Manuel :** vérifier qu’aucun vrai paiement ne part; tester dates d’expiration, opposition, plafond au seuil et dépassement; vérifier stockage de données distinct du cœur.
- **Prompt Copilot :**
  > Implémente F-15 à F-18 et RM-04 dans le microservice cartes avec sa base indépendante et ses DTO/API documentés. Les paiements sont uniquement simulés. Une carte expirée, bloquée ou en opposition ne doit jamais être autorisée; le plafond hebdomadaire doit être calculé de façon cohérente et un dépassement refusé déclenche une proposition temporaire au client. Ajoute l’historique et les alertes, plus `RM04Test` couvrant les cas limites. Ne stocke ni ne journalise un numéro de carte réel.

#### Étape 16 — F-19 à F-21 et RM-05 : anti-fraude | **Statut : À faire**

- **À faire si le groupe l’exige :** `fraud-service` avec sa propre base; réception asynchrone de chaque opération; scoring selon critères de l’enseignant; alertes et cycle `DETECTEE → EN_ANALYSE → CONFIRMEE ou REJETEE → CLOTUREE`; alerte analyste en moins d’une minute en temps réel et par email; blocage préventif de la carte.
- **Commit proposé :** `feat(F-19-F-21): analyser les opérations et gérer les alertes fraude (#<issue>)`
- **Manuel :** demander les critères exacts de fraude à l’enseignant; les données de pays doivent être simulées; chronométrer de bout en bout moins d’une minute; vérifier les transitions légales et le blocage carte.
- **Prompt Copilot :**
  > Implémente F-19 à F-21 et RM-05 dans le périmètre fraude applicable, avec base propre, réception asynchrone et cycle d’état contrôlé. Les seuils doivent venir de la configuration/du barème confirmé par l’enseignant : opération > 10 fois la moyenne du client ou opérations dans 3 pays en 1 heure. En cas de suspicion, publie un événement idempotent, notifie l’analyste en temps réel et par email simulé en moins d’une minute, et demande le blocage préventif de la carte. Ajoute `RM05Test` et des tests des transitions invalides. N’invente pas les critères complémentaires.

#### Étape 17 — F-25 à F-27 : notifications et canaux gratuits | **Statut : À faire**

- **À faire :** `notification-service` consomme les événements virements/fraude/crédits/cartes; email via MailHog local; SMS simulé; notifications Web temps réel; historique par utilisateur, lu/non lu; stockage propre au service.
- **Commit proposé :** `feat(F-25-F-27): ajouter les notifications email simulées et temps réel (#<issue>)`
- **Manuel :** ouvrir MailHog local et vérifier les emails; vérifier les événements JMS consommés, les droits sur l’historique et le statut lu/non lu; confirmer qu’aucun SMS payant n’est envoyé.
- **Prompt Copilot :**
  > Implémente F-25 à F-27 dans le service notifications, avec une base isolée et les événements métier existants. Envoie les emails vers MailHog local, représente les SMS comme simulés et les notifications d’interface comme temps réel; ne branche aucun fournisseur payant ou réel. Conserve l’historique par utilisateur et le statut lu/non lu. Protège les données entre utilisateurs et rends la consommation idempotente. Ajoute tests de chaque type d’événement et des droits d’accès.

### Semaine 6 — sécurité, conformité, administration et deuxième version

#### Étape 18 — F-33 à F-35, RBAC, accès par propriété et audit RM-08 | **Statut : À faire**

- **À faire :** administration utilisateurs/rôles/agences/produits; 7 rôles (ADMIN, CONSEILLER, CAISSIER, ANALYSTE_RISQUE, DIRECTEUR_AGENCE, COMPTABLE, CLIENT); droits serveur; filtrage par propriété/portefeuille et délégation 1–30 jours; un comptable ne reçoit pas l’identité client dans les détails; audit insert-only pour chaque lecture/modification de compte ou opération avec utilisateur/action/entité/date/IP; auditer les délégations.
- **Commit proposé :** `feat(F-33-F-35): appliquer les rôles délégations et audit immuable (#<issue>)`
- **Manuel :** créer les sept identités factices et tester chaque matrice rôle/ressource; essayer une URL directe d’un client hors portefeuille (403 journalisé); démontrer qu’un ADMIN ne peut ni modifier ni supprimer une entrée d’audit; vérifier les durées limites de délégation.
- **Prompt Copilot :**
  > Implémente F-33 à F-35 et RM-08 selon la matrice exacte des 7 rôles du cahier des charges. Applique les autorisations côté serveur (`@RolesAllowed`/mécanisme existant) et les contrôles de propriété du portefeuille, y compris les délégations de 1 à 30 jours. Les réponses comptables doivent exclure l’identité des clients. Trace toute lecture ou modification d’un compte ou d’une opération avec utilisateur, action, entité, date et IP dans un journal append-only; aucun rôle, ADMIN compris, ne doit pouvoir modifier/supprimer une entrée. Ajoute des tests d’accès refusé, audit et délégation; ne te limite pas à cacher les boutons.

#### Étape 19 — S-01 à S-18 : durcissement de la sécurité | **Statut : À faire**

- **À faire :** realm OIDC `bankcore`; Jakarta Security pour le cœur; JWT pour les ressources; client credentials; politique de mot de passe 12 caractères et verrouillage après 5 échecs; RBAC et propriété de ressource; CSRF; échappement XSS; requêtes paramétrées; en-têtes CSP, X-Content-Type-Options, X-Frame-Options, HSTS; HTTPS au point d’entrée; cookies HttpOnly/Secure/SameSite; limitation de débit; upload vérifié; `.env` ignoré et GitHub Secrets en CI; scan dépendances sans vulnérabilité critique non justifiée.
- **Commit proposé :** `fix(security): compléter les contrôles S-01 à S-18 (#<issue>)`
- **Manuel :** tester les scénarios de soutenance avec et sans jeton, jeton expiré, autre rôle, accès direct; rechercher les secrets dans fichiers et historique Git sans afficher les valeurs; configurer certificats locaux et secrets GitHub; expliquer toute vulnérabilité acceptée.
- **Prompt Copilot :**
  > Fais une revue d’implémentation des exigences S-01 à S-18 contre le code présent, puis corrige uniquement les manques liés à ces exigences. Priorité : authentification et autorisation côté serveur, propriété des ressources, CSRF, échappement XSS, requêtes paramétrées, en-têtes, cookies, HTTPS d’entrée, rate limiting, validation réelle des uploads et absence de secrets. Ne révèle ni ne copie de valeur de secret. Ajoute des tests qui prouvent les refus 401/403 et les protections attendues. Signale explicitement les contrôles qui nécessitent une configuration manuelle ou un test navigateur; ne prétends pas qu’une configuration seule remplace une preuve.

#### Étape 20 — Conformité, KYC, documents réglementaires | **Statut : À faire**

- **À faire :** F-22 KYC à l’ouverture; F-24 rapports réglementaires PDF et suivi des dossiers non conformes; cohérence avec le service SOAP et les règles RM-03.
- **Commit proposé :** `feat(F-22,F-24): suivre le KYC et générer les états réglementaires (#<issue>)`
- **Manuel :** définir des scénarios KYC synthétiques non sensibles; vérifier l’accès restreint aux documents et rapports; faire confirmer les champs réglementaires attendus.
- **Prompt Copilot :**
  > Vérifie le périmètre conformité existant et complète F-22/F-24 sans dupliquer le client SOAP de F-23. Ajoute un statut KYC traçable à l’ouverture, le suivi des dossiers non conformes et un export PDF conforme aux champs validés par l’enseignant. Utilise uniquement des données fictives, protège les pièces et rapports par rôle, et ajoute des tests de dossier conforme/non conforme et de refus d’accès.

#### Étape 21 — Tag v0.2.0 et revue croisée | **Statut : À faire**

- **À faire :** tester les scénarios de démonstration déjà livrés; comme tu es seule, faire une auto-revue du diff et des tests au lieu de relire les PR d’autres membres; contrôler CI si configurée, sécurité, cohérence des commits et notes de version; tag `v0.2.0` uniquement si ce jalon est réellement atteint. Les revues croisées s’appliquent aux groupes.
- **Commit proposé :** `docs: préparer la version intermédiaire v0.2.0 (#<issue>)`
- **Manuel :** demander la revue par un autre membre; corriger les remarques dans des commits séparés; créer le tag et notes de version uniquement sur un état testé; surveiller l’avancement afin de réserver du temps à l’intégration.
- **Prompt Copilot :**
  > Compare l’état du projet aux exigences déjà planifiées et aux tests/CI. Prépare une checklist de release v0.2.0 : fonctions incluses, tests réellement exécutés, problèmes connus, configuration locale et étapes de démonstration. Ne crée pas de tag, ne ferme pas d’issue et ne prétends pas qu’une exigence est terminée sans preuve. Propose uniquement des corrections bloquantes et localisées.

### Semaine 7 — interface temps réel, reporting, conteneurs complets et observabilité

#### Étape 22 — F-28/F-29 : file d’attente et chat WebSocket | **Statut : À faire**

- **À faire si le groupe l’exige :** file virtuelle de conseiller avec position et estimation; chat texte authentifié client-conseiller; historique lié au dossier; contrôle des rôles et de l’appartenance au portefeuille; WebSocket sécurisé.
- **Commit proposé :** `feat(F-28,F-29): ajouter la file conseiller et le chat authentifié (#<issue>)`
- **Manuel :** tester deux clients et plusieurs conseillers, l’ordre de file, la reconnexion, la déconnexion, l’accès à une conversation d’un autre client et la persistance d’historique.
- **Prompt Copilot :**
  > Implémente F-28/F-29 uniquement si exigés pour la taille du groupe. Réutilise l’authentification existante pour le handshake WebSocket et autorise seulement le client concerné et son conseiller (ou délégataire autorisé). La file doit fournir position et estimation sans exposer les autres clients. Persiste l’historique rattaché au dossier, traite reconnexion/déconnexion et ajoute des tests d’accès et de flux. N’ajoute pas de vidéo, pièce jointe ou fonctionnalité hors demande.

#### Étape 23 — F-30 à F-32 : tableau de bord, filtres et exports | **Statut : À faire**

- **À faire :** indicateurs encours crédit, dépôts, nombre d’opérations, fraude détectée, produit net bancaire simulé, segmentation; filtres agence/conseiller/segment/période; graphiques; export Excel et PDF; calculs cohérents et filtrés par rôle.
- **Commit proposé :** `feat(F-30-F-32): créer les indicateurs filtres graphiques et exports (#<issue>)`
- **Manuel :** calculer à la main des petits jeux de données pour vérifier les totaux; démontrer les filtres par agence/période; vérifier que les exports respectent les mêmes permissions et n’incluent pas d’identité interdite.
- **Prompt Copilot :**
  > Implémente F-30 à F-32 avec des agrégations définies et testables : encours, dépôts, opérations, fraude, produit net bancaire simulé et répartition par segment. Ajoute filtres agence/conseiller/segment/période, graphiques et exports Excel/PDF. Respecte les droits et la minimisation des données dans les exports. Ajoute des tests avec un jeu de données petit dont les résultats attendus sont calculables à la main. N’expose pas d’identité au rôle comptable.

#### Étape 24 — Docker de production locale et jeu de démonstration | **Statut : À faire**

- **À faire :** Dockerfile multi-stage par service (build Maven puis JRE léger), utilisateur non-root; Compose complet avec healthchecks, `depends_on` conditionné, volumes nommés, réseaux distincts; dataset au démarrage : 3 agences, 10 conseillers, 300 clients, 1 000 opérations, comptes de démo pour les rôles (sans mot de passe réel).
- **Commit proposé :** `build: conteneuriser les services et charger les données de démonstration (#<issue>)`
- **Manuel :** démarrer depuis un clone propre; vérifier les images et permissions non-root; mesurer les ressources; vérifier que le seed est déterministe/idempotent et ne crée pas de doublons; documenter les identifiants factices localement, jamais un secret de production.
- **Prompt Copilot :**
  > Compare les Dockerfiles et Compose aux exigences D-09 à D-11. Ajoute des builds multi-stage et utilisateurs non-root pour les services concernés, healthchecks fiables, dépendances liées à l’état de santé, réseaux frontend/backend/data et volumes nommés. Prépare des données synthétiques reproductibles (3 agences, 10 conseillers, 300 clients, 1 000 opérations et comptes de démonstration requis), chargées sans doublons. N’introduis aucune donnée personnelle réelle ou secret. Documente la commande de démarrage et les ressources attendues.

#### Étape 25 — D-12 à D-14 : santé, métriques, dashboards et logs corrélés | **Statut : À faire**

- **À faire :** health checks et métriques de chaque service; Prometheus/Grafana avec dashboard requêtes/s, latence, erreurs et taille des files JMS; logs structurés JSON; correlation ID créé/propagé par Gateway.
- **Commit proposé :** `feat(observability): ajouter métriques dashboards et logs corrélés (#<issue>)`
- **Manuel :** générer des requêtes, vérifier les séries Prometheus et panneaux Grafana; provoquer une erreur de test; suivre le même correlation ID entre Gateway, service et JMS; vérifier l’absence de mots de passe/tokens dans les logs.
- **Prompt Copilot :**
  > Implémente D-12 à D-14 avec les mécanismes de santé/métriques déjà compatibles avec chaque framework. Configure Prometheus et Grafana localement avec un dashboard qui montre requêtes par seconde, latence, erreurs et taille des files JMS. Les logs sont structurés JSON et propagent le correlation ID émis par le Gateway à travers REST et JMS. N’inclus aucun token, mot de passe ou donnée personnelle inutile. Ajoute des instructions de vérification manuelle et des tests de propagation.

#### Étape 26 — Pipeline CI complet et analyse qualité | **Statut : À faire**

- **À faire :** pour les groupes de 2+, `ci.yml` sur PR et push `develop` avec compilation de tous les modules, tests unitaires/intégration, JaCoCo avec échec sous 60 % sur le cœur métier, quality gate SonarCloud ou équivalent accepté, OWASP Dependency-Check et Trivy. Pour ton projet solo, la CI est conseillée : si tu la configures, déclenche-la sur push vers `main` (et éventuellement lancement manuel) et exécute les tests localement.
- **Commit proposé :** `ci: compléter le pipeline build tests couverture et scans (#<issue>)`
- **Manuel :** si la CI est configurée, ajouter les secrets nécessaires dans GitHub Settings sans les inscrire dans le dépôt; la déclencher par push sur `main` en mode solo (par PR pour un groupe); examiner les vulnérabilités, corriger ou justifier explicitement les exceptions; vérifier que les rapports ne divulguent pas de secret.
- **Prompt Copilot :**
  > Examine le workflow CI et les outils déjà configurés, puis complète les étapes utiles au périmètre. Pour mon projet individuel, déclenche la CI conseillée sur push vers la branche unique `main` (et éventuellement `workflow_dispatch`), sans exiger de PR ou de branche `develop`. Pour les groupes de 2+, conserve l’exigence du sujet : PR et push `develop`. Inclue le build Maven multi-module, tests unitaires/intégration, JaCoCo avec seuil de 60 % sur le cœur métier, quality gate disponible et validé, OWASP Dependency-Check et Trivy selon le périmètre et les quotas. Utilise GitHub Secrets seulement si nécessaires, avec noms documentés mais sans valeurs. Fais échouer le pipeline sur les seuils configurés et explique les limites de disponibilité/quota; n’ignore pas silencieusement les échecs.

### Semaine 8 — recette, documentation, release et soutenance

#### Étape 27 — API, WSDL, Postman et recette de bout en bout | **Statut : À faire**

- **À faire :** OpenAPI/Swagger par service, WSDL SOAP livré, collection Postman; scénarios de recette par rôle; parcours de bout en bout et codes HTTP; vérifier `docker compose up -d` depuis un clone propre.
- **Commit proposé :** `docs: livrer OpenAPI WSDL collection API et recette (#<issue>)`
- **Manuel :** exécuter chaque requête de la collection; confirmer les URL et ports exposés; tester sans jeton/avec mauvais rôle; faire la recette sur une machine ou un environnement propre.
- **Prompt Copilot :**
  > Compare les endpoints réellement disponibles à la documentation OpenAPI, au WSDL et à la collection de tests API. Complète uniquement la documentation vérifiable, ajoute des scénarios représentatifs avec données factices et statuts HTTP attendus, et indique le moyen d’obtenir un jeton de démonstration sans inscrire de secret. Vérifie que les DTO/documentations n’exposent pas d’entités ni de champs interdits. Ne déclare pas les scénarios exécutés si tu ne les as pas lancés.

#### Étape 28 — Rapport technique, diagrammes et déclaration IA | **Statut : À faire**

- **À faire :** rapport PDF de 15 à 25 pages : contexte, cas d’utilisation, classes, séquences RM-01/RM-03, déploiement, choix justifiés, sécurité, pipeline DevOps, difficultés, bilan individuel d’une demi-page par membre; déclarer les outils IA et parties concernées.
- **Commit proposé :** `docs: rédiger le rapport technique et déclarer l’usage de l’IA (#<issue>)`
- **Manuel :** produire et relire le PDF; vérifier longueur, légendes, cohérence avec le code livré; rédiger les bilans personnels honnêtement; faire confirmer que chaque membre sait expliquer son bloc.
- **Prompt Copilot :**
  > À partir du code, ADR, tests et configurations réellement présents, prépare un plan de rapport de 15 à 25 pages avec les sections demandées par le cahier des charges. Génère des diagrammes qui correspondent aux flux réels, particulièrement les séquences RM-01 et RM-03. Distingue clairement fait vérifié, choix justifié, difficulté et limitation. Ajoute une section de déclaration d’usage de Copilot à compléter honnêtement par l’équipe et des emplacements pour les bilans individuels écrits par leurs auteurs. N’invente ni résultat de test, ni contribution, ni preuve.

#### Étape 29 — README, démonstration vidéo et répétition de soutenance | **Statut : À faire**

- **À faire :** README complet : présentation, architecture, commande de lancement, URL des services, comptes de test par rôle, répartition, badges CI, lien vidéo; vidéo ≤ 5 minutes; scénario de soutenance de 40 minutes et exercices de modification en direct.
- **Commit proposé :** `docs: finaliser le README et le scénario de démonstration (#<issue>)`
- **Manuel :** enregistrer la vidéo localement; chronométrer le scénario; répéter les démonstrations RM, sécurité et démarrage; chaque membre doit expliquer et modifier son code. Déclarer l’usage d’IA dans le rapport.
- **Prompt Copilot :**
  > À partir des services et paramètres réellement présents, complète le README avec les informations exigées : architecture, démarrage, URLs, comptes de test factices par rôle, répartition à confirmer par les membres et badges CI disponibles. Propose un script de démonstration de 5 minutes maximum et un plan de soutenance de 40 minutes incluant tests de sécurité et modifications en direct. Signale les valeurs à renseigner manuellement; n’invente pas d’URL, de compte fonctionnel ou de badge.

#### Étape 30 — Release GHCR, Compose production et tag final | **Statut : À faire**

- **À faire :** `release.yml` sur tag `v*`; construire et publier les images sur GHCR taguées par version et SHA; `docker-compose.prod.yml` utilise les images publiées sans reconstruction; release notes; tag `v1.0.0` au rendu.
- **Commit proposé :** `ci: publier les images GHCR et préparer la release v1.0.0 (#<issue>)`
- **Manuel :** activer les permissions minimales `GITHUB_TOKEN` nécessaires; vérifier les images réellement publiées; exécuter Compose de production sans build; créer le tag final seulement une fois toutes les preuves/livrables vérifiés.
- **Prompt Copilot :**
  > Complète la livraison continue D-07/D-08 : workflow déclenché par un tag `v*`, build des images applicables, publication GHCR avec version et SHA, et `docker-compose.prod.yml` qui utilise uniquement des images publiées sans reconstruire. Utilise les permissions minimales et `GITHUB_TOKEN` sans secret codé en dur. Ajoute des notes de release et une checklist de validation; ne crée pas le tag final et ne prétends pas qu’une image est publiée avant exécution réussie du workflow.

#### Étape 31 — Stabilisation, revue finale et validation livrables | **Statut : À faire**

- **À faire :** résoudre les bugs bloquants; lancer tests et scans; vérifier exigences et périmètre; contrôle secrets; vérifier la démarrage Compose; vérifier rapport, vidéo, docs API, images; version `v1.0.0`.
- **Commit proposé :** `test: valider la recette finale BankCore avant v1.0.0 (#<issue>)`
- **Manuel :** inspecter toutes les cases de la checklist ci-dessous; obtenir au moins une revue; ne pas pousser de changements après la date limite; conserver la preuve des tests et répétitions.
- **Prompt Copilot :**
  > Fais une revue de préparation à la release en comparant le dépôt au roadmap et au périmètre confirmé. Retourne une liste de preuves présentes/manquantes, les commandes réellement exécutées et les risques bloquants. Corrige seulement les problèmes bloquants à portée étroite après les avoir expliqués. Ne réécris pas de gros modules, ne change pas les exigences, ne crée pas de tag, et ne marque aucune case sans preuve testable.

## 6. Checklist exhaustive du cahier des charges

### Fonctionnalités F-01 à F-35

- [ ] **Statut : À faire** — **F-01** Créer, modifier et clôturer les clients : identité, CIN, revenus, situation familiale, segment.
- [ ] **Statut : À faire** — **F-02** Comptes courant/épargne; MAD/EUR; RIB simulé; découvert autorisé; statut.
- [ ] **Statut : À faire** — **F-03** Historique chronologique des opérations et relevé mensuel.
- [ ] **Statut : À faire** — **F-04** Justificatifs PDF/JPG/PNG, 10 Mo maximum, stockés hors base, type MIME contrôlé.
- [ ] **Statut : À faire** — **F-05** Recherche multicritère paginée : nom, CIN, compte, conseiller, segment.
- [ ] **Statut : À faire** — **F-06** Bénéficiaires activés 24 h après ajout.
- [ ] **Statut : À faire** — **F-07** Virement par étapes avec récapitulatif et code simulé.
- [ ] **Statut : À faire** — **F-08** Contrôle atomique du solde, découvert et plafonds.
- [ ] **Statut : À faire** — **F-09** Virements programmés et permanents avec file différée.
- [ ] **Statut : À faire** — **F-10** Rappels d’échéance et alertes de solde bas.
- [ ] **Statut : À faire** — **F-11** Simulation de crédit montant/durée/taux/mensualité.
- [ ] **Statut : À faire** — **F-12** Demande de crédit avec contrôle d’endettement RM-02.
- [ ] **Statut : À faire** — **F-13** Validation conseiller → directeur d’agence → analyste risque.
- [ ] **Statut : À faire** — **F-14** Tableau d’amortissement et contrat PDF.
- [ ] **Statut : À faire** — **F-15** Cartes, plafonds et statuts active/bloquée/opposition.
- [ ] **Statut : À faire** — **F-16** Autorisation de paiement simulée.
- [ ] **Statut : À faire** — **F-17** Alertes plafond et expiration RM-04.
- [ ] **Statut : À faire** — **F-18** Historique des transactions de carte.
- [ ] **Statut : À faire** — **F-19** Réception asynchrone des opérations à analyser.
- [ ] **Statut : À faire** — **F-20** Cycle DETECTEE → EN_ANALYSE → CONFIRMEE ou REJETEE → CLOTUREE.
- [ ] **Statut : À faire** — **F-21** Scoring et signalement suspect RM-05.
- [ ] **Statut : À faire** — **F-22** Vérification KYC à l’ouverture de compte.
- [ ] **Statut : À faire** — **F-23** Scoring crédit et liste noire par SOAP Banque centrale RM-03.
- [ ] **Statut : À faire** — **F-24** États réglementaires PDF et suivi non-conformité.
- [ ] **Statut : À faire** — **F-25** Consommation des événements virements/fraude/crédits/cartes.
- [ ] **Statut : À faire** — **F-26** Email MailHog, SMS simulé et notification temps réel.
- [ ] **Statut : À faire** — **F-27** Historique notifications par utilisateur, lu/non lu.
- [ ] **Statut : À faire** — **F-28** File d’attente virtuelle, position et attente estimée (hors périmètre groupes 1–3 selon section 10).
- [ ] **Statut : À faire** — **F-29** Chat texte temps réel authentifié avec historique dossier (hors périmètre groupes 1–3).
- [ ] **Statut : À faire** — **F-30** Indicateurs : encours, dépôts, opérations, fraude, produit net bancaire simulé, segments.
- [ ] **Statut : À faire** — **F-31** Filtres agence/conseiller/segment/période et graphiques.
- [ ] **Statut : À faire** — **F-32** Export Excel et PDF.
- [ ] **Statut : À faire** — **F-33** Gestion utilisateurs, rôles, agences et produits bancaires.
- [ ] **Statut : À faire** — **F-34** Audit consultable/exportable : qui, quoi, quand, IP.
- [ ] **Statut : À faire** — **F-35** Délégation temporaire entre conseillers, 1 à 30 jours, auditée.

### Règles métier RM-01 à RM-08

- [ ] **Statut : À faire** — **RM-01** Virement sans fonds : attente; retry toutes les 2 h pendant 24 h; ensuite rejet, notification et exécution du suivant; Timer EJB/JMS/JTA.
- [ ] **Statut : À faire** — **RM-02** Endettement >40 % bloqué; directeur peut forcer jusqu’à 45 % avec justification obligatoire; analyste alerté.
- [ ] **Statut : À faire** — **RM-03** Décision selon score SOAP, liste noire et encours maximal; indisponibilité → `EN_ATTENTE_BANQUE_CENTRALE` puis réévaluation.
- [ ] **Statut : À faire** — **RM-04** Carte au-dessus du plafond hebdomadaire refusée avec proposition temporaire; carte expirée/opposition jamais autorisée.
- [ ] **Statut : À faire** — **RM-05** Suspicion selon critères fournis; alerte temps réel et email en moins d’une minute; carte bloquée préventivement.
- [ ] **Statut : À faire** — **RM-06** Maximum 20 000 MAD/jour vers bénéficiaires externes; >50 000 MAD double validation; après plus de 3 codes erronés, blocage des virements en ligne pendant 24 h.
- [ ] **Statut : À faire** — **RM-07** Deux débits concurrents : au plus un réussi si le solde ne couvre pas les deux; message clair; découvert jamais dépassé; démo deux navigateurs.
- [ ] **Statut : À faire** — **RM-08** Toute lecture/modification de compte/opération auditée; journal insert-only, non modifiable même par ADMIN.
- [ ] **Statut : À faire** — Un test unitaire ou d’intégration nommé `RMxxTest` pour chaque règle applicable.

### Exigences techniques

- [ ] **Statut : À faire** — **Servlet** : MVC; au moins 3 Filters; 1 Listener; upload multipart.
- [ ] **Statut : À faire** — **JSP/JSTL** : aucun scriptlet; JSTL `c:` et `fmt:`/EL; tag `.tag`; layout commun et menu par rôle; FR/EN.
- [ ] **Statut : À faire** — **JPA** : 15+ entités dans le périmètre complet; relations 1–1, 1–N, N–N; héritage; `@Embeddable`; requêtes nommées; Criteria API F-05; pagination; `@Version`; `@PrePersist`.
- [ ] **Statut : À faire** — **EJB** : `@Stateless`; `@Stateful` F-07; `@Singleton @Startup` cache/référentiels et tableau de bord; `@Schedule` RM-01/rappels; `@Asynchronous`; `@AroundInvoke` audit; transactions `REQUIRED` et `REQUIRES_NEW`.
- [ ] **Statut : À faire** — **JMS** : queue + topic; MDB; persistance; DLQ.
- [ ] **Statut : À faire** — **JAX-RS** : OpenAPI; codes HTTP justes; DTO uniquement; `ExceptionMapper`; `/api/v1`.
- [ ] **Statut : À faire** — **JAX-WS** : simulateur SOAP conteneur séparé; client compliance; WSDL livré.
- [ ] **Statut : À faire** — **WebSocket** : notifications et conseil à distance dans le périmètre; connexions authentifiées.
- [ ] **Statut : À faire** — **Microservices** : 4 services métier ou plus pour le périmètre complet; une base par service; Gateway; découverte; configuration centralisée; circuit breaker/retry; health checks.
- [ ] **Statut : À faire** — **Tests** : JUnit 5/Mockito; Testcontainers ou Arquillian; tests RM; JaCoCo ≥60 % sur le cœur métier.

### Sécurité S-01 à S-18

- [ ] **Statut : À faire** — **S-01** Keycloak, realm `bankcore`, OpenID Connect.
- [ ] **Statut : À faire** — **S-02** Jakarta Security dans le cœur; `@DeclareRoles`/`@RolesAllowed`.
- [ ] **Statut : À faire** — **S-03** Validation JWT côté microservices : signature, expiration, audience.
- [ ] **Statut : À faire** — **S-04** Client credentials et rôle technique dédié entre services.
- [ ] **Statut : À faire** — **S-05** Mot de passe ≥12 caractères; verrouillage après 5 échecs; BCrypt/PBKDF2 seulement si comptes locaux hors Keycloak.
- [ ] **Statut : À faire** — **S-06** RBAC côté serveur pour les 7 rôles.
- [ ] **Statut : À faire** — **S-07** Autorisation par propriété/portefeuille et délégation; URL interdite renvoie 403 et est journalisée.
- [ ] **Statut : À faire** — **S-08** Filtrage des champs par rôle; aucun détail nominatif pour comptable.
- [ ] **Statut : À faire** — **S-09** CSRF sur tous les formulaires JSP.
- [ ] **Statut : À faire** — **S-10** Échappement des sorties (JSTL `c:out`/équivalent).
- [ ] **Statut : À faire** — **S-11** Requêtes paramétrées uniquement.
- [ ] **Statut : À faire** — **S-12** CSP, X-Content-Type-Options, X-Frame-Options, HSTS.
- [ ] **Statut : À faire** — **S-13** HTTPS au point d’entrée; cookies HttpOnly, Secure, SameSite.
- [ ] **Statut : À faire** — **S-14** Gateway limité à 100 requêtes/minute/utilisateur sur API publiques.
- [ ] **Statut : À faire** — **S-15** Upload : type réel, taille, nom aléatoire, hors racine Web.
- [ ] **Statut : À faire** — **S-16** Aucun secret Git; `.env` ignoré, `.env.example`, GitHub Secrets pour CI.
- [ ] **Statut : À faire** — **S-17** Audit RM-08.
- [ ] **Statut : À faire** — **S-18** Scan dépendances CI sans vulnérabilité critique non justifiée.

### DevOps D-01 à D-14 et bonus

- [ ] **Statut : À faire** — **D-01** Dépôt GitHub créé semaine 1, enseignant collaborateur.
- [ ] **Statut : À faire** — **D-02 (groupes de 2+)** `main` protégé, `develop`, `feature/F-xx-description`, `fix/...`. **Mode solo :** une seule branche `main`; documenter cette adaptation dans le README.
- [ ] **Statut : À faire** — **D-03 (groupes de 2+)** Merge par PR, relecture approuvée et CI verte, aucun push direct sur `main`. **Mode solo :** commits directs sur `main`, auto-revue du diff et tests avant chaque commit; pas de PR obligatoire.
- [ ] **Statut : À faire** — **D-04** Commits conventionnels qui référencent une issue réelle.
- [ ] **Statut : À faire** — **D-05** Issue par fonctionnalité F-xx, membre assigné, Kanban GitHub Projects.
- [ ] **Statut : À faire** — **D-06** Tags `v0.1.0` S4, `v0.2.0` S6, `v1.0.0` rendu, notes de version.
- [ ] **Statut : À faire** — **CI** (complète obligatoire pour groupes 2+; conseillée en solo) : compilation, tests, JaCoCo seuil 60 %, quality gate, Dependency-Check, Trivy. Pour le workflow solo, déclencher au minimum sur push `main`, sans exiger PR ni `develop`.
- [ ] **Statut : À faire** — **D-07** Release sur `v*`, images version + SHA publiées GHCR.
- [ ] **Statut : À faire** — **D-08** `docker-compose.prod.yml` utilise les images publiées, sans reconstruction.
- [ ] **Statut : À faire** — **D-09** Dockerfile multi-stage/service, JRE légère, utilisateur non-root.
- [ ] **Statut : À faire** — **D-10** Compose healthchecks, dépendances conditionnées, volumes nommés, réseaux frontend/backend/data.
- [ ] **Statut : À faire** — **D-11** Données synthétiques au démarrage : 3 agences, 10 conseillers, 300 clients, 1 000 opérations et comptes de démo requis.
- [ ] **Statut : À faire** — **D-12** Santé et métriques de chaque service.
- [ ] **Statut : À faire** — **D-13** Prometheus/Grafana : débit, latence, erreurs, taille de files JMS.
- [ ] **Statut : À faire** — **D-14** Logs JSON et correlation ID propagé par Gateway.
- [ ] **Statut : À faire** — Livraison complète démarrable par `docker compose up -d` après copie de `.env.example` vers `.env` (obligatoire dès 2 membres).
- [ ] **Statut : À faire** — **Bonus facultatifs** : Kubernetes Minikube/Kind + manifests/Helm; OpenTelemetry + Jaeger/Zipkin; Loki/ELK; déploiement VM cloud. À faire seulement après les exigences du périmètre; un cloud peut entraîner un coût et n’est pas nécessaire à l’objectif gratuit.

### Livrables finaux

- [ ] **Statut : À faire** — Dépôt complet : code, Dockerfiles, `docker-compose.yml`, `.env.example`, CI/CD.
- [ ] **Statut : À faire** — README : présentation, schéma, lancement, URLs, comptes de test par rôle, répartition, badges.
- [ ] **Statut : À faire** — OpenAPI/Swagger par service, WSDL SOAP et collection Postman.
- [ ] **Statut : À faire** — Rapport PDF de 15–25 pages, diagrammes UML et séquences RM-01/RM-03, décisions justifiées, sécurité, DevOps, difficultés et bilan individuel d’une demi-page par membre.
- [ ] **Statut : À faire** — Déclaration honnête des assistants d’IA utilisés et de leurs tâches dans le rapport.
- [ ] **Statut : À faire** — Vidéo de démonstration de 5 minutes maximum, lien README.
- [ ] **Statut : À faire** — Images publiées sur GHCR lorsque la CI/release est configurée.
- [ ] **Statut : À faire** — Tag `v1.0.0` avant l’échéance.
- [ ] **Statut : À faire** — **Mode solo :** tu sais expliquer et modifier le projet; tes commits sur la branche unique `main` montrent un avancement cohérent. Les PR et revues croisées s’appliquent aux groupes.

## 7. Fonctions enrichissantes (facultatives, gratuites et après le socle)

Ces ajouts peuvent améliorer le caractère « ingénieur » du projet, mais **ne remplacent aucune exigence évaluée**. Choisis au plus une ou deux extensions maîtrisables, documente leur valeur et teste-les.

1. **Idempotency key** sur les commandes de virement pour éviter un double débit après double clic/retry réseau. — **Statut : À faire**
2. **Transactional outbox** pour garantir la cohérence entre transaction métier en base et publication JMS. — **Statut : À faire**
3. **Relevé et export avec empreinte** (hash du fichier) et horodatage pour détecter les altérations de fichiers générés. — **Statut : À faire**
4. **Historique des changements métier** (qui a changé un plafond, un statut ou un rôle) avec justification et comparaison avant/après, en complément de RM-08. — **Statut : À faire**
5. **Accessibilité et ergonomie** : navigation clavier, labels accessibles, contraste, messages d’erreur clairs, interface responsive. — **Statut : À faire**
6. **Tests de charge locaux modestes** sur des données synthétiques, avec seuils mesurés et machine décrite; ne pas revendiquer 50 000 utilisateurs sur la base de tests non réalisés. — **Statut : À faire**
7. **Reprise après incident démontrable** : arrêt d’un consommateur, persistence JMS, redémarrage et absence de double effet. — **Statut : À faire**
8. **Runbooks opérationnels** : diagnostic d’un service unhealthy, DLQ, restauration d’une base de démonstration, rotation des secrets. — **Statut : À faire**
9. **Threat model court** : actifs, frontières de confiance, risques et mitigations, sans inventer de conformité réglementaire. — **Statut : À faire**
10. **OpenTelemetry/Jaeger local** ou logs centralisés Loki si l’équipe a fini D-01 à D-14 et dispose des ressources. — **Statut : À faire**

## 8. Vérifications rapides avant chaque commit (et chaque PR si applicable)

- [ ] **Statut : À faire** — Une issue correspond au changement et le commit la référence.
- [ ] **Statut : À faire** — Le code respecte les couches, DTO et frontières des bases.
- [ ] **Statut : À faire** — Les règles métier sont validées côté serveur et leurs cas limites testés.
- [ ] **Statut : À faire** — Aucun secret, jeton, identifiant personnel réel ou donnée bancaire réelle n’est ajouté.
- [ ] **Statut : À faire** — Les tests ciblés et la compilation concernés passent; le résultat est rapporté sans exagération.
- [ ] **Statut : À faire** — La documentation directement touchée est actualisée.
- [ ] **Statut : À faire** — Le changement est petit, relu et explicable par son auteur.
- [ ] **Statut : À faire** — **Mode solo :** auto-revue du diff et tests avant commit sur `main`; CI si configurée. **Groupes de 2+ :** PR avec revue approuvée et CI verte avant fusion.

## 9. Parcours de démonstration conseillé

Répète ces scénarios en local, avec des données synthétiques et un jeu de comptes séparé par rôle :

1. Démarrage depuis clone propre et vérification des healthchecks. — **Statut : À faire**
2. Connexion Keycloak et comparaison CLIENT/CONSEILLER/CAISSIER/ANALYSTE_RISQUE/DIRECTEUR_AGENCE/COMPTABLE/ADMIN. — **Statut : À faire**
3. Accès refusé sans jeton, jeton expiré, mauvais rôle et client hors portefeuille. — **Statut : À faire**
4. Ouverture client/compte, justificatif valide puis upload interdit, recherche paginée. — **Statut : À faire**
5. Virement normal, bénéficiaire encore inactif, code invalide et règle de limite applicable. — **Statut : À faire**
6. Deux opérations concurrentes sur le même compte avec deux navigateurs pour RM-07. — **Statut : À faire**
7. Virement planifié RM-01 avec tests de retry/expiration et notification. — **Statut : À faire**
8. Crédit RM-02, validation ordonnée, justification de forçage et réponse SOAP/indisponibilité RM-03. — **Statut : À faire**
9. Carte expirée/opposition/plafond RM-04 et alerte fraude RM-05 dans le périmètre. — **Statut : À faire**
10. Notification par email simulé MailHog et événement temps réel; audit RM-08 consultable mais immuable. — **Statut : À faire**
11. Tableau de bord filtré et exporté; vérification des données masquées pour COMPTABLE. — **Statut : À faire**
12. Montrer CI, tests RM, couverture réellement obtenue, docs API et limites connues. — **Statut : À faire**

**À garder en tête :** fais d’abord fonctionner proprement et de façon démontrable le périmètre obligatoire de ton groupe. Un petit système compris, testé, sécurisé et reproductible vaut mieux qu’une architecture énorme générée automatiquement que personne ne sait expliquer.
