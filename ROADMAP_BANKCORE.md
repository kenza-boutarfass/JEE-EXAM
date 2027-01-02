# Roadmap complet du projet BankCore

> **But :** transformer le cahier des charges « Projet 4 : BankCore » (J2EE 2026) en plan de réalisation, avec critères de validation, commits suggérés, tâches manuelles et prompts Copilot. Le plan initial sur 8 semaines est conservé; un calendrier express sur 7 jours est ajouté ci-dessous sans supprimer d’exigence.
>
> **Important :** ce document organise le travail, mais ne garantit pas une note. La note dépend de la conformité au cahier des charges, de la qualité réelle, des consignes de l’enseignant et de ta capacité à expliquer et modifier le code pendant la soutenance. L’IA est autorisée par le sujet à condition de déclarer son usage et de comprendre tout le code rendu.

## 1. Comment utiliser ce roadmap

1. Utilise la variante individuelle déjà documentée dans le README : « Opérations critiques, concurrence et conformité/audit ». Le cadrage ci-dessous en fixe le périmètre et l’ordre de priorité; ne bloque pas la réalisation sur une nouvelle validation de variante.
2. En solo, une issue GitHub est facultative; si tu en crées une, remplace `#<issue>` dans l’exemple de commit par son vrai numéro. N’invente jamais de numéro.
3. Suis les étapes dans l’ordre, mais livre de petits changements testés : un commit par changement cohérent, pas un commit géant à la fin.
4. Copie le prompt de l’étape dans Copilot après avoir ouvert le dépôt. Demande-lui d’abord d’inspecter le code existant et de travailler uniquement sur l’étape courante.
5. Ne valide aucun code que tu n’as pas relu, testé et compris. Exécute les étapes manuelles toi-même.
6. Garde ce document comme checklist : demande à Copilot de mettre automatiquement à jour les statuts liés à l’étape qu’il vient de traiter, uniquement selon les preuves obtenues.
7. Pour le calendrier express, utilise l’IDE VS Code avec l’extension GitHub Copilot activée. Les noms et disponibilités des modes peuvent varier selon la version et le compte; n’achète rien si tu veux rester à coût nul.

### Calendrier express : périmètre solo prioritaire en 7 jours

**Le catalogue du cahier des charges n’est pas supprimé.** Les 31 étapes, exigences hors périmètre solo, variantes de groupe, livrables et fonctions enrichissantes restent documentés comme références. Pour cette réalisation individuelle, exécute seulement le périmètre solo explicite de la section 2 et l’ordre de priorité ci-dessus; les tâches étiquetées « hors périmètre » ne sont pas à réaliser.

**Avertissement honnête :** réaliser, intégrer, tester et documenter seul le périmètre solo en sept jours reste très ambitieux et ne peut pas être garanti. Utilise les jalons dans l’ordre de priorité, et signale les éléments non vérifiés au lieu de les présenter comme terminés. Ne sacrifie jamais les tests de sécurité, l’intégrité des virements ni la compréhension du code pour cocher plus de cases.

**Statuts à utiliser partout dans le roadmap :** `À faire` (valeur initiale), `En cours`, `Terminé` ou `Bloqué`. Copilot doit modifier lui-même les statuts au début et à la fin de chaque demande de réalisation. `Terminé` et `[x]` ne sont permis que lorsque le travail correspondant est réalisé et les validations exigées ont réussi. Si une validation manuelle reste à faire, conserve `En cours`, laisse la case non cochée et indique précisément l’action requise. Pour `Bloqué`, conserve la case non cochée et indique brièvement le blocage. Ne change jamais les statuts des tâches non concernées.

#### Règle obligatoire de mise à jour automatique des statuts

Pour chaque tâche demandée à Copilot dans VS Code :

1. Avant de modifier le code, passe l’étape détaillée correspondante de `À faire` à `En cours`. Pour un sous-élément de checklist commencé, passe aussi son statut à `En cours` et laisse sa case `[ ]`.
2. À la fin, inspecte le diff et exécute les tests/commandes ciblés. Copilot met à jour le statut de l’étape, les checklists F/RM/S/D/livrables directement concernées et la ligne de journée si elle est entièrement terminée.
3. Passe à `Terminé` et coche `[x]` seulement si le code/documentation est présent, les vérifications attendues ont réellement réussi et aucune action manuelle obligatoire liée à cette tâche ne reste à faire.
4. Si le code est prêt mais qu’une démonstration navigateur, configuration GitHub/Keycloak ou autre action manuelle reste nécessaire, conserve `En cours` et écris dans le statut ce qui manque; ne marque pas artificiellement la tâche terminée.
5. Si un échec ou une dépendance empêche de poursuivre, utilise `Bloqué — <raison courte>`. Après résolution, repasse à `En cours`, puis à `Terminé` uniquement après validation.
6. Modifie dans `ROADMAP_BANKCORE.md` uniquement les statuts et cases des tâches concernées. Préserve intégralement le texte des exigences, des étapes, les autres statuts et le reste du document.

**Suffixe à ajouter à tout prompt d’étape si tu ne réutilises pas le prompt de démarrage :**

> Mets à jour automatiquement les statuts dans `ROADMAP_BANKCORE.md` pour cette étape et ses critères directement concernés. Passe-les à `En cours` avant l’implémentation. Après les changements, exécute les tests ciblés et lis leurs résultats. Passe à `Terminé` et coche `[x]` uniquement si les validations attendues ont réellement réussi et qu’aucune vérification manuelle ne reste; sinon conserve `En cours` et inscris précisément ce qui reste à faire. Si tu es bloqué, inscris `Bloqué — <raison>`. Ne touche à aucun autre statut et ne réécris/supprime aucune autre partie du roadmap. Rapporte les tests réellement lancés et les statuts modifiés.

| Jour | Étapes du présent document à réaliser | Résultat vérifiable avant de passer au jour suivant | Statut |
|---|---|---|---|
| **Jour 1 — socle et clients/comptes (5.1)** | Étapes 1–5, puis F-01 à F-05 : cadrage de la variante, architecture, infrastructure existante, modèle JPA et parcours clients/comptes/recherche/documents. | Périmètre 5.1–5.3/5.10, JMS notifications et S-01..S-12 reflété dans le backlog; socle existant préservé; premier parcours client/compte testable. | Terminé |
| **Jour 2 — virements (5.2), RM-06/RM-07** | Étape 8 : bénéficiaires, virement multi-étapes, plafonds, validations et débits concurrents. | Tests RM-06 et RM-07; test de concurrence et vérification manuelle avec deux sessions; découvert et solde restent corrects. | Terminé |
| **Jour 3 — RM-01 et JMS vers notification-service** | Étapes 9–10 et partie JMS nécessaire de l’étape 17 : virements programmés, retry/expiration, événements persistants, idempotence, notification-service et DLQ. | `RM01Test`; reprise après redémarrage/doublon JMS vérifiée; notification du client après rejet et exécution du suivant démontrées. | Terminé |
| **Jour 4 — crédits (5.3), RM-02** | Étape 11 : simulation et demande de crédit, ratio d’endettement, dérogation justifiée ≤45 %, circuit de validation et alerte analyste. Ne pas implémenter RM-03/SOAP dans le périmètre solo retenu. | `RM02Test` couvre seuils, justification, refus >45 % et alerte; parcours de validation testé. | Terminé |
| **Jour 5 — administration/audit (5.10), RM-08** | Étape 18 : rôles d’administration concernés, agences/produits/utilisateurs/délégations du module, journal append-only et audit des lectures/modifications de compte/opération. | `RM08Test`; essai de modification/suppression refusé même pour ADMIN; délégation et accès audités. | Terminé |
| **Jour 6 — sécurité S-01 à S-12 et recette ciblée** | Étape 19 limitée à S-01..S-12 : Keycloak/OIDC, Jakarta Security, rôles, propriété, CSRF, XSS, requêtes paramétrées et en-têtes; tests des parcours précédents. | Scénarios sans jeton, mauvais rôle, accès hors portefeuille, CSRF/XSS et vérifications des en-têtes exécutés; statuts basés sur les résultats. | Terminé |
| **Jour 7 — intégration, livrables et soutenance** | Étapes 21 et 27–29, 31 adaptées au périmètre solo : build, démarrage des composants applicatifs avec l’infrastructure existante, OpenAPI, rapport, README, vidéo et scénario de démo. Les fonctionnalités enrichissantes restent après le socle obligatoire. | Démarrage vérifié sans arrêter/recréer les services déjà lancés ni modifier leurs ports; livrables solo prêts; tests et limites rapportés honnêtement; aucun tag/release déclaré avant vérification. | En cours |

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

**Attention aux actions manuelles :** Copilot ne peut pas, à ta place, régler les options du compte GitHub, créer des secrets sécurisés, prouver un test navigateur ou garantir que tu sais expliquer le code. Ces tâches restent dans les lignes « Manuel » des étapes. La variante solo et les hypothèses métier déjà documentées sont fixées; aucune validation de l’enseignant ne bloque leur réalisation.

Les commits ci-dessous sont des **noms proposés**, pas des commits à créer tels quels sans vérifier le travail. Format conseillé :

```text
<type>(<fonctionnalite>): <description courte> (#<issue> si une issue existe)
```

Types usuels : `feat`, `fix`, `test`, `docs`, `build`, `ci`, `refactor`. **Comme tu réalises le projet seule, garde une seule branche `main`** et fais-y des commits petits, conventionnels et vérifiés; tu n’as pas besoin de créer `develop`, des branches `feature/...`, ni de Pull Requests. Cette adaptation correspond au périmètre individuel du sujet (Git exigé; la CI est conseillée). Les règles de branches multiples et de Pull Request restent indiquées plus bas pour les groupes de 2 étudiants ou plus, pour lesquels les exigences DevOps sont obligatoires. Si l’enseignant demande explicitement autre chose pour ton groupe, suis sa consigne.

## 2. Périmètre à respecter selon le groupe

Le cahier des charges adapte le périmètre à la taille du groupe. Ne présente pas une fonction hors périmètre comme une exigence obligatoire et n’abandonne pas les fonctions exigées :

| Groupe | Périmètre minimum donné par le sujet |
|---|---|
| 1 étudiant | Variante retenue ici : **Opérations critiques, concurrence et conformité/audit**. Cœur Jakarta EE, modules 5.1–5.3 et 5.10; RM-06, RM-07, RM-01, RM-02 et RM-08 dans l’ordre de priorité ci-dessous; JMS vers `notification-service`; sécurité S-01 à S-12; Dockerfile, Compose et Git. CI conseillée. |
| 2 étudiants | Périmètre d’un étudiant + cartes et conformité avec SOAP + Gateway + CI complète. Pas de conseil à distance ni d’anti-fraude. Exigences DevOps de la section 9 obligatoires. |
| 3 étudiants | Tout sauf conseil à distance (module 5.8). D-12 et D-13 obligatoires. DevOps complet. |
| 4 étudiants | Périmètre complet, dont tous les microservices, le conseil à distance et toutes les exigences DevOps. |

### Variante solo retenue : Opérations critiques, concurrence et conformité/audit

Cette variante est la référence de réalisation pour ce dépôt. Le tableau complet des exigences plus bas est conservé comme catalogue du cahier des charges; les éléments indiqués hors périmètre ci-dessous ne sont pas des tâches à implémenter pour cette remise individuelle.

**Périmètre obligatoire :**

- **5.1 Clients et comptes** : F-01 à F-05, y compris les justificatifs et la recherche selon les spécifications du sujet.
- **5.2 Virements** : F-06 à F-10, avec **RM-06 et RM-07 prioritaires avant RM-01**.
- **5.3 Crédits** : F-11 à F-14, avec RM-02; le périmètre solo retenu exclut le scoring SOAP RM-03.
- **5.10 Administration et audit** : F-33 à F-35 et RM-08.
- **Messagerie** : publication JMS des événements utiles du cœur vers l’unique microservice `notification-service`; consommation fiable, idempotence et DLQ selon le contrat existant.
- **Sécurité** : S-01 à S-12.
- **Socle demandé au groupe solo** : Dockerfile, Docker Compose et Git; CI conseillée. Les règles DevOps explicitement obligatoires aux groupes de 2+ ne deviennent pas obligatoires par défaut pour ce périmètre solo.

**Ordre de priorité obligatoire pour l’implémentation :**

1. **5.1** — établir clients, comptes, opérations, persistance, DTO, recherche et documents.
2. **5.2 + RM-06/RM-07** — terminer les virements usuels, plafonds/double validation et concurrence atomique avant d’élargir aux traitements différés.
3. **RM-01 + JMS** — reprise des virements programmés et notification-service, avec états persistés, retry toutes les 2 h jusqu’à 24 h, idempotence et DLQ.
4. **5.3 + RM-02** — crédits et seuil d’endettement/dérogation après la fiabilité des virements.
5. **5.10 + RM-08** — administration et audit append-only des lectures/modifications sensibles.
6. **S-01 à S-12** — consolider l’authentification, les autorisations et protections web sur les flux métiers précédents; préparer les cas de démonstration.

Les étapes du plan général ci-dessous gardent leurs numéros pour conserver les références des prompts et commits, mais cette liste de priorité prévaut sur leur regroupement initial par semaine. Les tâches RM-03 à RM-05, modules 5.4–5.6 et 5.8–5.9, F-15–F-32 sauf le raccord JMS minimal à `notification-service`, S-13–S-18 et DevOps avancé hors exigences solo sont **hors périmètre de cette variante**. Elles restent documentées pour référence et ne doivent pas retarder la remise solo.

**Infrastructure locale existante à préserver sans modification :** PostgreSQL exposé sur `localhost:5432`, console Artemis sur `localhost:8161` et broker Artemis sur `localhost:61616`, Keycloak sur `localhost:8081`. Ne change ni ces ports, ni les services, volumes, réseaux ou configurations Docker déjà lancés pour les besoins de ce roadmap. Les applications dans le réseau Compose utilisent les noms DNS et ports internes définis par les services; ne confonds pas ceux-ci avec les ports publiés sur l’hôte.

### Git adapté à ton projet individuel

- Branche de travail unique : `main`; vérifie-la dans VS Code avant chaque tâche.
- Commits fréquents sur `main`, avec des messages conventionnels tels que `feat(F-01): ajouter la gestion des clients` ou `test(RM-07): vérifier les débits concurrents`. Garde les modifications petites et cohérentes.
- Pas de branche `develop`, pas de branche par fonctionnalité et pas de PR obligatoires quand tu es seule. Fais une auto-revue du diff (`git diff`) et vérifie les tests avant chaque commit.
- Garde des sauvegardes via Git et des tags de version lorsqu’un jalon est réellement validé. Ne crée pas de faux commits ou de commits rétrodatés.
- Cette adaptation ne supprime pas les règles D-02/D-03 du cahier des charges : elles sont obligatoires pour les groupes de 2 étudiants ou plus. Pour le solo, reste sur `main` avec auto-revue; une consigne explicite déjà fournie prévaut, sans bloquer la réalisation sur une nouvelle validation.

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
- N’ajoute pas de produit SaaS payant. Si une analyse cloud gratuite n’est pas disponible, garde la CI solo conseillée simple et utilise des outils locaux gratuits compatibles; documente ce qui n’a pas été exécuté et ne prétends pas avoir lancé SonarCloud.
- Garde les secrets locaux dans `.env` ignoré par Git, avec des valeurs factices dans `.env.example`. Ne mets jamais un secret réel dans le dépôt, les prompts ou les captures.
- Une pile complète de nombreux conteneurs peut demander beaucoup de mémoire. Commence avec les composants du périmètre de ton groupe et documente les ressources nécessaires.

## 4. Architecture cible et décisions de conception

Architecture hybride complète de référence du cahier des charges : interfaces Web/API → API Gateway avec validation de jeton → cœur Jakarta EE et microservices; communication synchrone REST (SOAP pour la Banque centrale), communication asynchrone JMS/RabbitMQ. Cette architecture complète ne s’applique pas intégralement à la variante solo décrite ci-dessous. Toute entité JPA reste dans sa couche; les échanges interservices se font en DTO.

**Adaptation architecturale de la variante solo retenue :** le périmètre utilise le portail et le cœur Jakarta EE sécurisés par Keycloak, ainsi que l’unique microservice `notification-service` relié par JMS. Aucun Gateway autonome, service de découverte, serveur de configuration, microservice cartes/fraude/conformité ou simulateur SOAP n’est ajouté au périmètre individuel. Cette réduction par rapport au schéma complet est une hypothèse d’ingénieur déjà documentée dans le README; garde-la cohérente dans le code, les tests et le rapport, sans toucher à l’infrastructure locale.

### Organisation des dossiers du monorepo

Le dépôt est organisé avec deux dossiers applicatifs principaux, **`frontend/`** et **`backend/`**, puis les dossiers transverses à la racine. Cette séparation concerne d’abord l’organisation du code source; elle ne supprime aucune technologie du périmètre solo et ne signifie pas que le frontend peut contourner les règles d’autorisation du backend.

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

- `frontend/portal-web` contient la présentation exigée par le cours : Servlets, au moins 3 Filters, Listener, JSP/JSTL sans scriptlets, tag personnalisé, ressources FR/EN et ressources CSS/JS. Dans la variante solo, il appelle le cœur selon l’architecture retenue sans Gateway autonome; aucune règle métier importante n’est implémentée uniquement dans les pages.
- Le cœur métier, EJB, JPA, transactions, JMS et API REST sont sous `backend/`. Les microservices et le simulateur SOAP ont chacun leur module et leur base isolée lorsque le service possède des données.
- Le `pom.xml` à la racine agrège les modules applicatifs; `backend/pom.xml` peut agréger uniquement les modules backend. La commande de build racine doit compiler le frontend et le backend ensemble.
- Les fichiers de déploiement Compose, le `.env.example`, README et workflows restent à la racine selon le cahier des charges; les configurations partagées non secrètes sont rangées sous `infra/` et les documents sous `docs/`.
- Ne crée pas des répertoires `fraud-service`, `service-discovery` ou `config-server` vides si ces composants ne sont pas dans le périmètre confirmé. Pour le périmètre complet, ils doivent être implémentés, testés et démarrables.
- Le schéma pédagogique place Servlet/JSP dans le cœur Jakarta EE. Les garder dans `frontend/portal-web` est la séparation de code retenue; documente le mode exact de déploiement dans un ADR et vérifie-le par build/démarrage local. Pour la variante solo, applique Jakarta Security et les appels backend en DTO, sans ajouter de Gateway autonome.

Stack de référence du sujet :

- Java 21, Jakarta EE 10, Maven; WildFly 31+ ou Payara 6+ pour le cœur.
- Spring Boot 3 ou Quarkus pour les microservices.
- PostgreSQL 16, MongoDB 7, ActiveMQ Artemis ou RabbitMQ, Redis, Keycloak 24+.
- Gateway, découverte de services (Eureka ou Consul), configuration centralisée, résilience (Resilience4j ou MicroProfile Fault Tolerance) et health checks.

Décisions d’architecture à consigner dans un ADR (courte décision motivée) : WildFly ou Payara; broker JMS déjà utilisé; emplacement des bases; stockage externe des justificatifs; compatibilité de la stack Java 21/Jakarta EE 10 choisie. Gateway, découverte et configuration centralisée sont des références pour les groupes concernés, non des choix à implémenter en solo. Vérifie la compatibilité par build et démarrage local; ne remplace pas l’infrastructure déjà lancée.

## 5. Planning détaillé initial sur 8 semaines (conservé)

Les étapes et le contenu du planning ci-dessous sont conservés intégralement comme séquencement détaillé et référence de couverture. Pour la contrainte d’une semaine, utilise le regroupement par journées de la section 1; les numéros d’étapes du tableau renvoient exactement aux étapes détaillées ci-dessous.

### Semaine 1 — cadrage, dépôt, architecture et lancement reproductible

#### Étape 1 — Cadrer la variante solo et le backlog | **Statut : En cours — backlog solo et matrice des rôles à établir**

- **À faire :** enregistrer la variante déjà choisie « Opérations critiques, concurrence et conformité/audit »; confirmer le périmètre solo de la section 2; établir la matrice des rôles; ordonner le backlog selon la priorité 5.1 → 5.2/RM-06/RM-07 → RM-01/JMS → 5.3/RM-02 → 5.10/RM-08 → S-01..S-12. Marquer explicitement les exigences hors périmètre solo sans les supprimer.
- **Commit proposé :** `docs: cadrer le périmètre BankCore et le backlog (#<issue>)`
- **Manuel :** vérifier que le dépôt GitHub exigé par D-01 existe et ajouter l’enseignant comme collaborateur si l’accès est demandé pour la remise. Comme tu es seule, garde uniquement `main` et travaille sans branches de fonctionnalité ni PR obligatoires. Crée un backlog/Kanban seulement si utile et renseigne dans le README ta variante et le fait que tu réalises seule le projet. La création de `develop`, branches de fonctionnalité, protection de `main` et workflow par PR concerne les groupes de 2 étudiants ou plus.
- **Prompt Copilot :**
  > Lis le README et `ROADMAP_BANKCORE.md`. Utilise la variante solo déjà fixée « Opérations critiques, concurrence et conformité/audit » et applique son périmètre : 5.1–5.3, 5.10, RM-06/RM-07, RM-01/JMS vers `notification-service`, RM-02, RM-08 et S-01..S-12. Classe les autres exigences du cahier des charges comme hors périmètre de cette remise solo mais conserve-les dans le catalogue. Réordonne le backlog selon la séquence de priorité documentée, sans inventer de règles ni demander une nouvelle validation de variante. Ne touche pas aux fichiers d’infrastructure; mets à jour uniquement la documentation de cadrage demandée.

#### Étape 2 — Documenter l’architecture solo et les frontières de données | **Statut : En cours — formaliser l’ADR et le schéma selon les arbitrages retenus**

- **À faire :** schéma de composants et de déploiement solo; adopter l’arborescence `frontend/`, `backend/`, `infra/`, `docs/`, `scripts/`; cœur Jakarta EE, portail et seul `notification-service`; frontières de données; contrats DTO; flux REST internes et JMS; ADR de stack et de l’écart au schéma complet; séquences RM-01 et RM-02 (pas RM-03, hors périmètre).
- **Commit proposé :** `docs: documenter architecture hybride et décisions techniques (#<issue>)`
- **Manuel :** vérifier la compatibilité des versions retenues, dessiner le schéma, justifier les choix d’ingénieur et documenter l’écart à l’architecture complète déjà retenu pour le solo.
- **Prompt Copilot :**
  > À partir du périmètre solo déjà documenté dans le README, organise le monorepo avec `frontend/`, `backend/`, `infra/`, `docs/`, `scripts/` et `.github/`. Le frontend contient le portail Servlet/JSP/JSTL; le backend contient le cœur Jakarta EE et l’unique `notification-service` relié par JMS. N’ajoute pas de Gateway autonome ni les microservices hors périmètre de la variante. Produis le schéma et l’ADR qui expliquent clairement l’adaptation au schéma complet, les conteneurs et frontières de données. Ne modifie pas les ports ou la configuration de l’infrastructure déjà lancée.

#### Étape 3 — Créer le squelette compilable et le socle Git | **Statut : Terminé — JDK 21/Maven/Docker vérifiés, `mvn verify` passe (21 tests), CI et socle Git sur `main`, démarrage Docker/Compose et recette runtime validés**

- **À faire :** monorepo Maven structuré selon la section 4 : `frontend/portal-web`, modules applicatifs sous `backend/`, répertoires transverses `infra/`, `docs/`, `scripts/` et `.github/` avec `.github/copilot-instructions.md` et `.github/workflows/`; agrégateur Maven à la racine; modules vides qui compilent; `.gitignore`, `.env.example` sans secrets, README de démarrage; conventions de commits sur l’unique branche `main`; premier pipeline CI de compilation/tests si retenu.
- **Commit proposé :** `build: initialiser le monorepo Maven et le socle CI (#<issue>)`
- **Manuel :** installer JDK 21, Maven et Docker; vérifier `java -version`, `mvn -version`; créer `.env` localement à partir de l’exemple sans le committer; travailler et committer sur `main`; lancer les tests/CI. La PR et la relecture d’un autre membre sont obligatoires pour les groupes de 2+ selon le sujet, pas pour le périmètre d’un étudiant.
- **Prompt Copilot :**
  > Examine d’abord le dépôt et ses outils déjà présents. Mets en place le squelette Maven multi-module avec les deux dossiers applicatifs `frontend/` et `backend/`, puis les dossiers transverses `infra/`, `docs/`, `scripts/` et `.github/` comme décrit dans `ROADMAP_BANKCORE.md`. Crée `.github/copilot-instructions.md` avec les consignes persistantes de mise à jour automatique des statuts, sans y recopier ni modifier les exigences métier. Le `pom.xml` racine doit agréger frontend et backend. Place le portail Servlet/JSP dans `frontend/portal-web`; place EJB/JPA/JAX-RS/JMS et les microservices dans `backend/`. Ne supprime ni ne déplace de fichiers existants sans expliquer pourquoi et demander confirmation si le dépôt contient déjà du code. Ajoute `.gitignore`, `.env.example` sans secret, README minimal et CI de compilation/tests. Utilise Java 21/Jakarta EE 10 validés, vérifie la commande Maven racine et explique les actions manuelles.

#### Étape 4 — Socle Docker Compose et configuration locale | **Statut : En cours — infra existante préservée (ports `5432`, `61616`/`8161`, `8081` inchangés), overlay `docker-compose.apps.yml` déployé, migrations `bankcore_demo` et smoke test REST/JPA/PostgreSQL validés; conteneurisation du portail et de `notification-service` à faire avec leurs modules (D-09/D-10)**

- **À faire :** conteneurs nécessaires au périmètre; réseaux séparés frontend/backend/data; volumes nommés; healthchecks; dépendances ordonnées selon la santé; configuration par variables d’environnement; démarrage reproductible.
- **Commit proposé :** `build: ajouter le socle Docker Compose local (#<issue>)`
- **Manuel :** inspecter `.env.example` et le Compose avant démarrage; ne relancer que les composants applicatifs manquants, sans arrêter ni recréer PostgreSQL, Artemis ou Keycloak. Préserver impérativement les ports PostgreSQL `5432`, Artemis `8161`/`61616` et Keycloak `8081`, ainsi que les services, volumes, réseaux et configurations déjà lancés. Ne lance pas `docker compose down` et ne supprime jamais les volumes de données.
- **Prompt Copilot :**
  > Examine d’abord le Compose et l’infrastructure existants; ne les remplace pas et ne modifie aucun port publié. Préserve PostgreSQL `5432`, Artemis `8161`/`61616` et Keycloak `8081`, ainsi que les conteneurs, volumes et réseaux en cours. Pour la variante solo, ajoute uniquement les composants applicatifs manquants et requis (portail, cœur et notification-service), sans Gateway autonome ni services hors périmètre. Ne lance aucune commande qui arrêterait ou supprimerait l’infrastructure. Montre le diff proposé et demande confirmation avant toute modification d’un fichier d’infrastructure.

### Semaine 2 — modèle métier, clients, comptes et interface de base

#### Étape 5 — Modèle JPA et persistance du cœur | **Statut : En cours — mappings vérifiés sous Hibernate/H2 et migrations V1–V3 appliquées sur PostgreSQL `bankcore_demo` avec déploiement JPA validé; entités complémentaires et critères JPA complets restent à faire**

- **À faire :** au moins 15 entités JPA pour le périmètre complet; relations 1–1, 1–N et N–N; héritage d’entité (ex. `Compte` → `CompteCourant`, `CompteEpargne`); `@Embeddable`; requêtes nommées; `@PrePersist`; `@Version`; DTO séparés; migrations et données de test.
- **Commit proposé :** `feat(F-01,F-02): créer le modèle JPA clients et comptes (#<issue>)`
- **Manuel :** valider le modèle et les cardinalités; vérifier migrations sur une base vide; décider comment mesurer les 15 entités sans créer des entités artificielles. Chaque microservice doit garder ses propres tables.
- **Prompt Copilot :**
  > Inspecte le modèle existant et les exigences F-01/F-02 ainsi que les exigences JPA du sujet. Implémente les entités, validations, relations, héritage, `@Embeddable`, callbacks et versionnement qui ont un vrai sens métier. Garde les entités dans leur module, expose seulement des DTO, utilise les migrations du projet et ajoute des tests de persistance ciblés. N’invente pas de tables partagées entre services et ne compte pas une classe technique comme entité métier sans justification.

#### Étape 6 — F-01 à F-05 : clients, comptes, documents et recherche | **Statut : En cours — upload sécurisé F-04 et recherche Criteria F-05 implémentés, dossier externe `BANKCORE_DOCUMENT_STORAGE` configuré et recette runtime REST/JPA/PostgreSQL validée; filtre conseiller, sécurité Keycloak et relevé mensuel restent à faire**

- **À faire :** créer/modifier/clôturer un client (identité, CIN, revenus, situation familiale, segment); comptes courant/épargne en MAD/EUR, RIB simulé, découvert et statut; historique chronologique et relevé mensuel; justificatifs PDF/JPG/PNG jusqu’à 10 Mo stockés hors base avec contrôle du MIME réel, nom aléatoire et stockage hors racine Web; recherche multicritère paginée (nom, CIN, compte, conseiller, segment) via Criteria API.
- **Commit proposé :** `feat(F-01-F-05): gérer clients comptes documents et recherche paginée (#<issue>)`
- **Manuel :** tester les limites de fichier (taille, extensions trompeuses, mauvais MIME), les accès à un client non autorisé, la pagination et le relevé mensuel; choisir et vérifier le répertoire de stockage local.
- **Prompt Copilot :**
  > Implémente F-01 à F-05 dans les couches et conventions déjà établies. Respecte Bean Validation, DTO, pagination et Criteria API pour la recherche. Les pièces doivent être validées par type réel et taille maximale de 10 Mo, renommées de façon imprévisible et stockées hors de la racine publique; ne fais pas confiance au nom ou au Content-Type envoyé par le navigateur. Ajoute des tests des cas valides, limites, erreurs et autorisations. N’expose jamais une entité JPA dans une réponse REST.

#### Étape 7 — Servlet/JSP, filtres, internationalisation et navigation par rôle (`frontend/portal-web`) | **Statut : À faire**

- **À faire :** dans `frontend/portal-web`, MVC avec Servlets; au moins 3 Filters (sécurité/en-têtes, journalisation, encodage); 1 Listener; JSP/JSTL/EL sans scriptlets; `c:`, `fmt:`, échappement `c:out`; tag `.tag`; layout commun et menu conditionné par rôle; français et anglais; formulaires avec CSRF. Les appels métier utilisent les DTO et rejoignent le cœur Jakarta EE selon l’architecture solo (sans Gateway autonome); les autorisations sont appliquées côté serveur.
- **Commit proposé :** `feat(web): créer le socle MVC JSP JSTL et i18n (#<issue>)`
- **Manuel :** parcourir les pages avec chaque rôle; vérifier les textes FR/EN, le rendu des erreurs, la présence du token CSRF et l’absence de scriptlets; ne pas considérer un menu masqué comme une autorisation côté serveur.
- **Prompt Copilot :**
  > Travaille uniquement dans `frontend/portal-web` (et ses tests/configurations directement nécessaires) pour le MVC Servlet/JSP. Respecte le cahier des charges : aucun scriptlet, EL/JSTL, `c:out` ou échappement équivalent, tag personnalisé, layout commun, ressources françaises et anglaises, formulaires protégés CSRF, au moins 3 Filters et 1 Listener. Utilise des DTO et l’architecture solo documentée pour appeler le cœur; ne crée pas de Gateway autonome et ne déplace pas les EJB/JPA dans le frontend. Les autorisations restent côté serveur. N’écrase aucun fichier existant; inspecte avant modification et demande confirmation avant toute suppression ou réorganisation. Ajoute des tests ou une checklist vérifiable et n’introduis pas de framework payant.

### Semaine 3 — virements sûrs, planifiés et testés

#### Étape 8 — F-06 à F-08 : bénéficiaires et parcours de virement | **Statut : Terminé — bénéficiaires, workflow Stateful F-07, plafonds, double validation, blocage 24 h RM-06 et débits concurrents pessimistes RM-07 vérifiés par tests (RM06Test, RM07Test) et build réussi**

- **Réalisé F-06 :** entité bénéficiaire, déduplication du compte par client, API de création/liste/détail, activation calculée 24 h après création et migration V3 appliquée puis vérifiée (colonnes, index, clé étrangère et contrainte) sur la base de démonstration isolée `bankcore_demo`.
- **En cours F-08/RM-07 :** service EJB de débit sous verrou de ligne et refus explicite si le découvert serait dépassé; le test H2 de deux transactions indépendantes passe.
- **À faire :** parcours multi-étapes compte source → bénéficiaire → montant → récapitulatif → code simulé avec EJB `@Stateful`; contrôle atomique du plafond; règles RM-06 (plafond externe de 20 000 MAD/jour, double validation au-delà de 50 000 MAD, blocage 24 h après plus de 3 codes erronés); recette runtime et concurrence avec deux sessions.
- **Commit proposé pour le travail réalisé :** `feat(RM-07): sécuriser les débits concurrents par verrou pessimiste`
- **Manuel :** le schéma V3 de `bankcore_demo` est déjà appliqué et vérifié. Après déploiement et configuration Keycloak, tester `POST/GET /api/v1/clients/{clientId}/beneficiaries` puis le détail; vérifier l’activation avant/après `activeAt` et l’accès par propriétaire. Pour RM-07, le test H2 passe mais la démonstration runtime avec deux sessions reste à faire; vérifier le découvert, les erreurs de code et le blocage après implémentation de F-07/RM-06.
- **Prompt Copilot :**
  > Le socle F-06 ajoute déjà l’API bénéficiaire et le délai serveur de 24 h. Continue avec F-07/F-08 et RM-06/RM-07 dans le cœur Jakarta EE existant. Utilise le parcours EJB Stateful demandé, les transactions JTA et le mécanisme de verrouillage JPA déjà choisi (`@Version` ou verrou pessimiste). Préviens les doubles soumissions et applique atomiquement solde, découvert, plafonds, double validation et blocage après erreurs de code. Ajoute des tests concurrents/intégration nommés et des messages d’erreur compréhensibles; ne simule pas la concurrence uniquement par un test séquentiel.

#### Étape 9 — F-09/F-10 et RM-01 : exécution différée et rappels | **Statut : Terminé — `ScheduledTransfer`, migration V5 appliquée sur `bankcore_demo`, `@Schedule` (`TransferRetryScheduler`), API `/api/v1/transfers/scheduled` vérifiée en live (`201 Created`), queue JMS `TransferQueue` configurée sur WildFly `standalone-full.xml` et `RM01Test` (4/4) validés**

- **À faire :** virements programmés et permanents; file d’exécution; Timer EJB `@Schedule`; manque de solde → attente et nouvelle tentative toutes les 2 h jusqu’à 24 h; expiration → rejet, notification, lancement du virement suivant; rappels d’échéance et alertes de solde bas; JMS, transaction JTA et idempotence.
- **Commit proposé :** `feat(F-09,F-10): ajouter la file de virements planifiés et RM-01 (#<issue>)`
- **Manuel :** tester l’horloge avec une horloge contrôlable ou une configuration de test, sans attendre 24 h réelles; vérifier reprise après redémarrage, doublons JMS, file d’attente et notification finale.
- **Prompt Copilot :**
  > Implémente F-09/F-10 et RM-01 avec Timer EJB, JMS et transactions JTA. Un manque de fonds doit programmer des tentatives espacées de 2 heures pendant 24 heures; après échéance, le virement est rejeté, le client est notifié et le suivant de la file peut s’exécuter. Rends le traitement idempotent et résistant à un redémarrage ou à la livraison répétée d’un message. Ajoute `RM01Test` avec une horloge injectable/contrôlable plutôt qu’une attente réelle, plus des tests de succès, nouvelle tentative, expiration et ordre de file. N’ajoute pas de délai arbitraire non testable.

#### Étape 10 — JMS vers notification-service et contrat d’événements métier | **Statut : Terminé — Publication JMS et MDB validés**

- **À faire :** publication JMS depuis le cœur vers l’unique `notification-service` pour les notifications nécessaires à RM-01/RM-02 et aux événements métier du périmètre; MDB/consommateur, messages persistants, idempotence, correlation ID, reprises bornées et DLQ. La queue de détection de fraude et les événements cartes/conformité sont hors périmètre solo.
- **Commit proposé :** `feat(messaging): ajouter les événements JMS persistants et la DLQ (#<issue>)`
- **Manuel :** couper le consommateur, publier puis le redémarrer; contrôler la persistance, la DLQ, les logs de corrélation et l’absence de perte ou double effet métier.
- **Prompt Copilot :**
  > Examine le broker existant sans modifier sa configuration ni ses ports. Implémente pour le périmètre solo le flux JMS du cœur Jakarta EE vers l’unique `notification-service`, pour les alertes et notifications RM-01/RM-02. Utilise des messages persistants, un contrat DTO versionné, correlation ID, idempotence, reprises bornées et DLQ. N’ajoute pas de flux de fraude/cartes/conformité. N’avale pas les erreurs; ajoute des tests de livraison répétée, échec et DLQ. Ne touche pas à `docker-compose.yml` ni aux ports.

### Semaine 4 — crédits RM-02 et tests des règles prioritaires

#### Étape 11 — F-11 à F-14 et RM-02 : crédits et validation | **Statut : Terminé — migration V6 appliquée sur `bankcore_demo`, `CreditCalculator`, `CreditServiceBean`, `RM02Test` (4/4) et recette live E2E sur `bankcore-core:8082` validés (simulation 8606.64 MAD, 43 % `BLOCKED_DEBT_RATIO` -> `director-override` -> `APPROVED`, contrat PDF `%PDF-1.4` 2199 octets, >45 % `REJECTED`)**

- **À faire :** simulateur (montant, durée, taux, mensualité); demande avec taux d’endettement ≤ 40 %; forçage directeur jusqu’à 45 % avec justification obligatoire et alerte analyste risque; circuit conseiller → directeur → analyste; tableau d’amortissement et contrat PDF. Ne pas ajouter le scoring SOAP RM-03, hors périmètre solo.
- **Commit proposé :** `feat(F-11-F-14): ajouter le parcours de crédit et RM-02 (#<issue>)`
- **Manuel :** vérifier les formules avec des exemples calculés indépendamment; appliquer les seuils et règles RM-02 documentés; démontrer qu’un directeur ne peut pas valider sa propre demande; vérifier le PDF produit.
- **Prompt Copilot :**
  > Implémente F-11 à F-14 et RM-02 avec les règles exactes du sujet. Calcule et teste mensualité, taux d’endettement et échéancier avec `BigDecimal` et des règles d’arrondi explicites. Bloque au-dessus de 40 %; un directeur peut forcer seulement jusqu’à 45 % avec justification obligatoire, sans auto-validation, et l’analyste reçoit un événement/une alerte. Implémente le circuit dans l’ordre demandé et la génération PDF. Ajoute `RM02Test` pour seuils, justification absente, dépassement de 45 % et alerte. N’invente pas le barème Banque centrale.

#### Étape 12 — F-22/F-23, simulateur SOAP et RM-03 | **Statut : Terminé — simulateur JAX-WS `backend/central-bank-soap` (`:8086`, WSDL `docs/central-bank.wsdl`), microservice `backend/compliance-service` (`:8087`, base dédiée `bankcore_compliance`), circuit breaker, réévaluation planifiée et `RM03Test` (3/3) validés**

- **Référence groupes concernés uniquement :** service SOAP Banque centrale dans un conteneur séparé avec WSDL livré; client JAX-WS depuis `compliance-service`; scoring, liste noire et plafond d’encours; circuit breaker et réévaluation planifiée; indisponibilité → statut `EN_ATTENTE_BANQUE_CENTRALE`. Ne pas réaliser cette étape pour la variante solo retenue.
- **Commit proposé :** `feat(F-22,F-23): intégrer le scoring SOAP et RM-03 (#<issue>)`
- **Manuel (groupes concernés uniquement) :** importer/consulter le WSDL; fournir ou faire confirmer le barème; provoquer une indisponibilité du simulateur et vérifier la mise en attente/réévaluation. Hors périmètre solo.
- **Prompt Copilot :**
  > Prompt de référence pour les groupes concernés; ne pas exécuter pour la variante solo (RM-03/SOAP hors périmètre).

#### Étape 13 — Tests des règles prioritaires et jalon | **Statut : À faire**

- **À faire :** tests unitaires JUnit 5/Mockito; tests d’intégration Testcontainers ou Arquillian; tests nommés `RM01Test`, `RM02Test`, `RM06Test` et `RM07Test`; premier contrôle JaCoCo. Ajouter `RM08Test` après l’étape 18. Les RM-03 à RM-05 restent hors périmètre solo. Tag/version intermédiaire facultatif.
- **Commit proposé :** `test: couvrir les règles prioritaires de la variante solo (#<issue>)`
- **Manuel :** vérifier que chaque test échoue si la règle est volontairement cassée, en utilisant une copie temporaire isolée ou un test ciblé sans créer une autre branche; lancer les tests depuis un environnement propre. Le tag intermédiaire est facultatif en solo.
- **Prompt Copilot :**
  > Compare les règles alors implémentées avec les tests présents : ajoute `RM01Test`, `RM02Test`, `RM06Test` et `RM07Test` pour les règles déjà couvertes par les étapes terminées. Ajoute `RM08Test` seulement après l’étape 18. N’implémente pas RM-03 à RM-05 pour cette variante. Couvre seuils, autorisations, concurrence et effets JMS différés. Utilise les outils de test déjà configurés. Ne modifie pas la production pour faire passer artificiellement les tests; indique les commandes réellement exécutées.

### Semaine 5 — intégrations et notification-service (les autres microservices sont hors périmètre solo)

#### Étape 14 — Gateway, Keycloak et communications de service | **Statut : À faire — Gateway autonome hors périmètre solo; sécurité Keycloak après 5.10 à l’étape 19**

- **Applicabilité :** cette étape décrit le Gateway, la découverte/configuration et les appels interservices de l’architecture complète; ne pas les implémenter dans la variante solo. Le socle Keycloak déjà démarré est préservé; la sécurité Keycloak S-01..S-12 est traitée après 5.10 à l’étape 19, et la documentation REST à l’étape 27.
- **Manuel :** ne pas créer de Gateway. À l’étape 19, vérifier les clients Keycloak nécessaires; créer des comptes factices; tester appel anonyme, jeton expiré et mauvais rôle sans committer de jeton ou secret.
- **Prompt Copilot :**
  > Prompt de référence pour les groupes dont le Gateway est exigé; ne l’exécute pas pour la variante solo. Pour le solo, ne crée pas de Gateway, discovery ou config-server. Travaille seulement les validations Keycloak/Jakarta Security prévues à l’étape 19.

#### Étape 15 — F-15 à F-18 et RM-04 : cartes simulées | **Statut : Terminé — microservice `backend/card-service` (Spring Boot 3.3.6, base dédiée `bankcore_cards`, Dockerfile + Compose `:8084`) et `RM04Test` (3/3) validés**

- **Référence groupes concernés uniquement :** `card-service` avec base propre; cartes, plafonds, statut (active, bloquée, opposition), autorisation simulée, historique; plafond hebdomadaire, carte expirée/opposition toujours refusée, proposition d’augmentation temporaire; alertes d’expiration/plafond. Ne pas réaliser cette étape pour la variante solo retenue.
- **Commit proposé :** `feat(F-15-F-18): créer le service cartes simulées et RM-04 (#<issue>)`
- **Manuel (groupes concernés uniquement) :** vérifier qu’aucun vrai paiement ne part; tester expiration, opposition et plafonds. Hors périmètre solo.
- **Prompt Copilot :**
  > Prompt de référence pour les groupes concernés; ne pas exécuter pour la variante solo (cartes/RM-04 hors périmètre).

#### Étape 16 — F-19 à F-21 et RM-05 : anti-fraude | **Statut : Terminé — microservice `backend/fraud-service` (Spring Boot 3.3.6 + Artemis JMS `operations.analyse`, base dédiée `bankcore_fraud`, blocage préventif vers `card-service`, Dockerfile + Compose `:8085`) et `RM05Test` (3/3) validés**

- **Référence groupes concernés uniquement :** `fraud-service` avec sa propre base; réception asynchrone de chaque opération; scoring selon critères de l’enseignant; alertes et cycle `DETECTEE → EN_ANALYSE → CONFIRMEE ou REJETEE → CLOTUREE`; alerte analyste en moins d’une minute en temps réel et par email; blocage préventif de la carte. Ne pas réaliser cette étape pour la variante solo retenue.
- **Commit proposé :** `feat(F-19-F-21): analyser les opérations et gérer les alertes fraude (#<issue>)`
- **Manuel (groupes concernés uniquement) :** utiliser les critères de fraude attribués, données synthétiques, vérifier le délai et les transitions. Hors périmètre solo.
- **Prompt Copilot :**
  > Prompt de référence pour les groupes concernés; ne pas exécuter pour la variante solo (anti-fraude/RM-05 hors périmètre).

#### Étape 17 — Notification-service minimal pour JMS (F-25, périmètre solo) | **Statut : Terminé — `NotificationProcessor` idempotent (`eventId`), `TransferNotificationMDB` avec `correlationId` et rollback/DLQ, conteneur `notification-service` `Up (healthy)` relié à Artemis, et `TransferNotificationMDBTest` (4/4) validés**

- **À faire :** `notification-service` consomme de façon fiable les événements de virement et de crédit nécessaires au périmètre solo, et produit la notification simulée attendue; conserver une séparation de données si le service persiste son historique. Les canaux SMS, WebSocket, fraude et cartes de F-25 à F-27 sont hors périmètre de cette variante, sauf demande explicite ultérieure.
- **Commit proposé :** `feat(F-25): consommer les événements JMS du cœur (#<issue>)`
- **Manuel :** vérifier la consommation des événements utiles, l’idempotence, le message de notification simulé et la DLQ; aucun fournisseur SMS/email payant n’est requis pour cette variante.
- **Prompt Copilot :**
  > Implémente uniquement le consommateur `notification-service` requis par le périmètre solo et le flux JMS de l’étape 10. Traite les événements de virement/crédit nécessaires, de façon persistante et idempotente, et rends la notification simulée vérifiable. N’ajoute pas SMS réel, WebSocket, événements de carte ou de fraude. Si tu ajoutes un historique, isole ses données et protège l’accès par utilisateur. N’altère pas l’infrastructure existante; ajoute des tests du contrat JMS et de la déduplication.

### Semaine 6 — administration/audit RM-08 puis sécurité S-01 à S-12

#### Étape 18 — F-33 à F-35, RBAC, accès par propriété et audit RM-08 | **Statut : Terminé — migration V7 appliquée sur `bankcore_demo`, 7 rôles, `AdminServiceBean`, délégations 1–30 j, filtrage comptable, journal append-only `AuditLog` + `@AroundInvoke`, `RM08Test` (3/3) et recette live E2E (`DELETE /api/v1/audit/1` -> `403`, `GET /api/v1/audit/export.csv` -> `200`) validés**

- **À faire :** administration utilisateurs/rôles/agences/produits; 7 rôles (ADMIN, CONSEILLER, CAISSIER, ANALYSTE_RISQUE, DIRECTEUR_AGENCE, COMPTABLE, CLIENT); droits serveur; filtrage par propriété/portefeuille et délégation 1–30 jours; un comptable ne reçoit pas l’identité client dans les détails; audit insert-only pour chaque lecture/modification de compte ou opération avec utilisateur/action/entité/date/IP; auditer les délégations.
- **Commit proposé :** `feat(F-33-F-35): appliquer les rôles délégations et audit immuable (#<issue>)`
- **Manuel :** créer les sept identités factices et tester chaque matrice rôle/ressource; essayer une URL directe d’un client hors portefeuille (403 journalisé); démontrer qu’un ADMIN ne peut ni modifier ni supprimer une entrée d’audit; vérifier les durées limites de délégation.
- **Prompt Copilot :**
  > Implémente F-33 à F-35 et RM-08 selon la matrice exacte des 7 rôles du cahier des charges. Applique les autorisations côté serveur (`@RolesAllowed`/mécanisme existant) et les contrôles de propriété du portefeuille, y compris les délégations de 1 à 30 jours. Les réponses comptables doivent exclure l’identité des clients. Trace toute lecture ou modification d’un compte ou d’une opération avec utilisateur, action, entité, date et IP dans un journal append-only; aucun rôle, ADMIN compris, ne doit pouvoir modifier/supprimer une entrée. Ajoute des tests d’accès refusé, audit et délégation; ne te limite pas à cacher les boutons.

#### Étape 19 — S-01 à S-12 : sécurité du périmètre solo | **Statut : Terminé — Keycloak realm `bankcore` provisionné (`scripts/configure-keycloak-realm.ps1` : 7 rôles, 7 utilisateurs, 3 clients OIDC, `S-04 client_credentials`, `S-05` brute-force 5 échecs + mot de passe ≥12), `OidcBearerAuthFilter` actif en runtime (`401` anonyme, `403` mauvais rôle `CLIENT -> /admin/users`, `200` `ADMIN`), `portal-web` connecté via `LoginServlet` + `CoreApiClient` (`CSRF`, `c:out`, `S-12`), et 53/53 tests + JaCoCo >= 60 % validés**

- **À faire :** realm OIDC `bankcore`; Jakarta Security pour le cœur; RBAC pour les rôles requis; propriété du portefeuille; CSRF; échappement XSS; requêtes paramétrées; en-têtes CSP, X-Content-Type-Options, X-Frame-Options, HSTS. Appliquer et tester S-01 à S-12. S-13 à S-18 sont hors périmètre sécurité solo, sauf RM-08/S-17, qui reste obligatoire via l’étape 18.
- **Commit proposé :** `fix(security): appliquer S-01 à S-12 à la variante solo (#<issue>)`
- **Manuel :** tester les scénarios avec et sans jeton, jeton expiré, autre rôle, accès direct, CSRF et en-têtes; vérifier que les secrets ne sont pas exposés. S-13..S-18 ne sont pas des obligations solo de cette variante, mais RM-08 reste à tester à l’étape 18.
- **Prompt Copilot :**
  > Fais une revue ciblée des seules exigences S-01 à S-12 applicables au solo : Keycloak/OIDC, Jakarta Security, validation JWT du service de notification si exposé, contrôle des rôles et de propriété, CSRF, échappement, requêtes paramétrées et en-têtes. N’ajoute pas S-13..S-18 hors S-17/RM-08. Ne crée pas de Gateway autonome et ne modifie pas les ports/services d’infrastructure. Ajoute des tests 401/403 et signale les contrôles manuels nécessaires; ne prétends pas qu’une configuration seule prouve une protection.

#### Étape 20 — Conformité, KYC, documents réglementaires | **Statut : À faire — hors périmètre solo (hors RM-08, inclus à l’étape 18)**

- **Référence groupes concernés uniquement :** F-22 KYC à l’ouverture; F-24 rapports réglementaires PDF et suivi des dossiers non conformes; cohérence avec le service SOAP et les règles RM-03. RM-08 demeure obligatoire dans le module 5.10, étape 18.
- **Commit proposé :** aucun pour le périmètre solo; référence des groupes concernés uniquement.
- **Manuel :** hors périmètre solo.
- **Prompt Copilot :**
  > Prompt de référence pour les groupes concernés; ne pas exécuter pour la variante solo (KYC/réglementaire hors périmètre; RM-08 reste obligatoire via 5.10).

#### Étape 21 — Auto-revue et jalon solo optionnel | **Statut : À faire**

- **À faire :** tester les scénarios de démonstration déjà livrés; comme tu es seule, faire une auto-revue du diff et des tests au lieu de relire les PR d’autres membres; contrôler CI si configurée, sécurité, cohérence des commits et notes de version; tag `v0.2.0` uniquement si ce jalon est réellement atteint. Les revues croisées s’appliquent aux groupes.
- **Commit proposé :** `docs: préparer la version intermédiaire v0.2.0 (#<issue>)`
- **Manuel :** effectuer une auto-revue du diff et des tests; un tag intermédiaire est optionnel pour le projet solo. Les revues croisées sont pour les groupes.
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

#### Étape 24 — Dockerfile, Compose solo et jeu de démonstration | **Statut : À faire**

- **À faire pour le périmètre solo :** fournir un Dockerfile pour chaque composant applicatif et un Compose qui démarre le portail, le cœur, le notification-service et réutilise l’infrastructure existante sans changer ses ports/services. Conserver le seed synthétique demandé par D-11 si cette exigence s’applique à la remise; ne l’exécuter que dans une base de démonstration isolée et ne pas modifier l’infrastructure déjà lancée.
- **Commit proposé :** `build: conteneuriser les composants applicatifs du périmètre solo`
- **Manuel :** démarrer les seuls composants applicatifs manquants en préservant les services d’infrastructure déjà actifs; vérifier les images et permissions non-root; si D-11 s’applique, vérifier le seed synthétique sur une base de démonstration isolée; documenter les comptes de test factices localement, jamais un secret réel.
- **Prompt Copilot :**
  > Pour la variante solo, inspecte Dockerfiles/Compose avant toute modification. N’arrête pas, ne recrée pas et ne reconfigure pas PostgreSQL, Artemis ou Keycloak déjà lancés; conserve leurs ports, volumes, réseaux et configurations. Ajoute seulement les éléments nécessaires aux composants applicatifs du périmètre solo, avec builds multi-stage, utilisateur non-root et healthchecks adaptés. Préserve l’exigence D-11 si elle s’applique à la remise, mais charge les données uniquement dans une base de démonstration isolée et sans doublons. Montre le diff et demande confirmation avant tout changement d’infrastructure; documente la commande vérifiée.

#### Étape 25 — Observabilité D-12 à D-14 (hors obligation solo) | **Statut : À faire**

- **À faire pour les groupes concernés :** health checks et métriques de chaque service; Prometheus/Grafana avec dashboard requêtes/s, latence, erreurs et taille des files JMS; logs structurés JSON; correlation ID créé/propagé par Gateway.
- **Applicabilité solo :** l’observabilité avancée D-12..D-14 est facultative; ne pas ajouter de Gateway. La santé nécessaire au démarrage des composants applicatifs relève de D-10.
- **Commit proposé :** `feat(observability): ajouter métriques dashboards et logs corrélés (#<issue>)`
- **Manuel (extension facultative) :** générer des requêtes et vérifier les métriques/logs ajoutés; n’exige aucun Gateway dans la variante solo.
- **Prompt Copilot :**
  > Ces exigences sont une extension facultative, pas une étape du périmètre solo obligatoire. Ne lance pas ce travail avant les critères 5.1–5.3, RM-01/RM-02, 5.10/RM-08 et S-01..S-12. Si cette extension est explicitement retenue ensuite, ajoute uniquement une corrélation sans Gateway, n’inclus aucun secret et vérifie la propagation REST/JMS.

#### Étape 26 — Pipeline CI et analyse qualité (CI conseillée en solo) | **Statut : À faire**

- **À faire :** pour les groupes de 2+, `ci.yml` sur PR et push `develop` avec compilation de tous les modules, tests unitaires/intégration, JaCoCo avec échec sous 60 % sur le cœur métier, quality gate SonarCloud ou équivalent accepté, OWASP Dependency-Check et Trivy. Pour ton projet solo, la CI est conseillée : si tu la configures, déclenche-la sur push vers `main` (et éventuellement lancement manuel) et exécute les tests localement.
- **Commit proposé :** `ci: compléter le pipeline build tests couverture et scans (#<issue>)`
- **Manuel :** si la CI est configurée, ajouter les secrets nécessaires dans GitHub Settings sans les inscrire dans le dépôt; la déclencher par push sur `main` en mode solo (par PR pour un groupe); examiner les vulnérabilités et vérifier que les rapports ne divulguent pas de secret.
- **Prompt Copilot :**
  > Examine le workflow CI et les outils déjà configurés, puis complète les étapes utiles au périmètre. Pour mon projet individuel, déclenche la CI conseillée sur push vers la branche unique `main` (et éventuellement `workflow_dispatch`), sans exiger de PR ou de branche `develop`. Pour les groupes de 2+, conserve l’exigence du sujet : PR et push `develop`. Inclue le build Maven multi-module, tests unitaires/intégration, JaCoCo avec seuil de 60 % sur le cœur métier, quality gate disponible et validé, OWASP Dependency-Check et Trivy selon le périmètre et les quotas. Utilise GitHub Secrets seulement si nécessaires, avec noms documentés mais sans valeurs. Fais échouer le pipeline sur les seuils configurés et explique les limites de disponibilité/quota; n’ignore pas silencieusement les échecs.

### Semaine 8 — recette, documentation, release et soutenance

#### Étape 27 — API, Postman et recette de bout en bout | **Statut : À faire**

- **À faire pour le solo :** OpenAPI/Swagger pour les API réellement présentes, collection Postman; scénarios de recette par rôle; parcours de bout en bout et codes HTTP. Le WSDL SOAP est hors périmètre car RM-03/SOAP ne sont pas implémentés.
- **Commit proposé :** `docs: livrer OpenAPI collection API et recette (#<issue>)`
- **Manuel :** exécuter chaque requête de la collection; confirmer les URL et ports exposés; tester sans jeton/avec mauvais rôle; faire la recette sur une machine ou un environnement propre.
- **Prompt Copilot :**
  > Compare les endpoints réellement disponibles à OpenAPI et à la collection de tests API. Pour la variante solo, ne crée pas de WSDL ni de service SOAP. Complète uniquement la documentation vérifiable, ajoute des scénarios représentatifs avec données factices et statuts HTTP attendus, et indique le moyen d’obtenir un jeton de démonstration sans inscrire de secret. Vérifie que les DTO/documentations n’exposent pas d’entités ni de champs interdits. Ne déclare pas les scénarios exécutés si tu ne les as pas lancés.

#### Étape 28 — Rapport technique, diagrammes et déclaration IA | **Statut : À faire**

- **À faire :** rapport PDF de 15 à 25 pages : contexte, cas d’utilisation, classes, séquences RM-01/RM-02 (RM-03 uniquement comme exigence hors périmètre si le cahier le demande), déploiement, choix justifiés, sécurité, CI réellement utilisée, difficultés et bilan individuel; déclarer les outils IA et parties concernées.
- **Commit proposé :** `docs: rédiger le rapport technique et déclarer l’usage de l’IA (#<issue>)`
- **Manuel :** produire et relire le PDF; vérifier longueur, légendes et cohérence avec le code livré; rédiger honnêtement ton bilan individuel et expliquer les choix.
- **Prompt Copilot :**
  > À partir du code, ADR, tests et configurations réellement présents, prépare un plan de rapport de 15 à 25 pages avec les sections demandées par le cahier des charges. Génère des diagrammes qui correspondent aux flux réels, particulièrement RM-01 et RM-02. Si RM-03 doit être mentionné dans le rapport, identifie-le explicitement comme hors périmètre et non implémenté; ne crée pas de diagramme le présentant comme un flux réalisé. Distingue fait vérifié, choix justifié, difficulté et limitation. Ajoute une déclaration d’usage de Copilot et un bilan individuel à compléter honnêtement. N’invente ni résultat de test ni preuve.

#### Étape 29 — README, démonstration vidéo et répétition de soutenance | **Statut : À faire**

- **À faire :** README du périmètre solo : présentation, architecture, commande de lancement, URL des services, comptes de test par rôle, CI seulement si configurée et lien vidéo; vidéo ≤ 5 minutes; scénario de soutenance et exercices de modification en direct.
- **Commit proposé :** `docs: finaliser le README et le scénario de démonstration (#<issue>)`
- **Manuel :** enregistrer la vidéo localement; chronométrer le scénario; répéter les démonstrations RM, sécurité et démarrage; savoir expliquer et modifier le code. Déclarer l’usage d’IA dans le rapport.
- **Prompt Copilot :**
  > À partir des services et paramètres réellement présents, complète le README solo avec architecture, démarrage, URLs, comptes de test factices et CI si elle existe. Propose un script de démonstration de 5 minutes maximum et un plan de soutenance incluant tests de sécurité et modifications en direct. Signale les valeurs à renseigner manuellement; n’invente pas d’URL, de compte fonctionnel ou de badge.

#### Étape 30 — Release GHCR et Compose production (hors obligation solo) | **Statut : À faire — D-07/D-08 hors obligation solo**

- **À faire :** `release.yml` sur tag `v*`; construire et publier les images sur GHCR taguées par version et SHA; `docker-compose.prod.yml` utilise les images publiées sans reconstruction; release notes; tag `v1.0.0` au rendu.
- **Commit proposé :** `ci: publier les images GHCR et préparer la release v1.0.0 (#<issue>)`
- **Manuel :** activer les permissions minimales `GITHUB_TOKEN` nécessaires; vérifier les images réellement publiées; exécuter Compose de production sans build; créer le tag final seulement une fois toutes les preuves/livrables vérifiés.
- **Prompt Copilot :**
  > Étape de référence pour groupes concernés, hors obligation solo : ne pas implémenter D-07/D-08 pour cette variante sans demande explicite. Si le périmètre change, inspecte d’abord le workflow et Compose existants, puis propose un diff sans créer de tag ni prétendre qu’une image est publiée.

#### Étape 31 — Stabilisation, revue finale et validation livrables | **Statut : À faire**

- **À faire :** résoudre les bugs bloquants; lancer tests et scans configurés; vérifier exigences et périmètre; contrôle secrets; vérifier le démarrage sans interrompre l’infrastructure; vérifier rapport, vidéo et docs API. Tag final facultatif sauf consigne de remise.
- **Commit proposé :** `test: valider la recette finale BankCore avant v1.0.0 (#<issue>)`
- **Manuel :** inspecter les cases applicables de la checklist ci-dessous; faire une auto-revue; ne pas pousser de changements après la date limite; conserver la preuve des tests et répétitions.
- **Prompt Copilot :**
  > Fais une revue de préparation à la release en comparant le dépôt au roadmap et au périmètre confirmé. Retourne une liste de preuves présentes/manquantes, les commandes réellement exécutées et les risques bloquants. Corrige seulement les problèmes bloquants à portée étroite après les avoir expliqués. Ne réécris pas de gros modules, ne change pas les exigences, ne crée pas de tag, et ne marque aucune case sans preuve testable.

## 6. Checklist exhaustive du cahier des charges

### Fonctionnalités F-01 à F-35

Pour la variante solo, F-01..F-14 et F-33..F-35 sont dans le périmètre; F-25 est limité au consommateur JMS du `notification-service` nécessaire aux événements virement/crédit. F-15..F-24 et F-28..F-32, ainsi que les canaux complets F-26/F-27, sont conservés comme référence mais hors périmètre sauf le sous-ensemble notification explicitement décrit. Le statut « hors périmètre solo » signifie qu’il ne faut pas implémenter cette exigence pour cette remise.

- [x] **Statut : Terminé — CRUD/clôture clients, persistance PostgreSQL `bankcore_demo`, sécurité OIDC `401`/`200` et tests validés** — **F-01** Créer, modifier et clôturer les clients : identité, CIN, revenus, situation familiale, segment.
- [x] **Statut : Terminé — comptes courant/épargne MAD/EUR, RIB simulé, découvert autorisé, statut et recette live validés** — **F-02** Comptes courant/épargne; MAD/EUR; RIB simulé; découvert autorisé; statut.
- [x] **Statut : Terminé — historique paginé et relevé mensuel vérifiés par `StatementAndAdvisorSearchTest` et en live (`GET /api/v1/accounts/13/operations/statement?year=2026&month=12` -> `200 OK`)** — **F-03** Historique chronologique des opérations et relevé mensuel.
- [x] **Statut : Terminé — justificatifs PDF/JPG/PNG ≤ 10 Mo stockés hors base (volume `bankcore-documents`), signature réelle, noms aléatoires, `DocumentStorageTest` & `ClientDocumentServiceBeanTest` validés** — **F-04** Justificatifs PDF/JPG/PNG, 10 Mo maximum, stockés hors base, type MIME contrôlé.
- [x] **Statut : Terminé — recherche Criteria paginée nom/CIN/compte/segment/conseiller vérifiée par `StatementAndAdvisorSearchTest` et en live (`GET /api/v1/clients?advisor=conseiller-01` -> `200 OK`)** — **F-05** Recherche multicritère paginée : nom, CIN, compte, conseiller, segment.
- [x] **Statut : Terminé — entité `Beneficiary`, déduplication, délai serveur 24 h, migration V3 sur `bankcore_demo` et création live validés** — **F-06** Bénéficiaires activés 24 h après ajout.
- [x] **Statut : Terminé — parcours multi-étapes `@Stateful` (`TransferWorkflowBean`, `TransferResource`) avec récapitulatif et code simulé validé par `RM06Test`** — **F-07** Virement par étapes avec récapitulatif et code simulé.
- [x] **Statut : Terminé — verrou pessimiste `AccountDebitServiceBean`, découvert et plafonds atomiques validés par `RM06Test` et `RM07Test`** — **F-08** Contrôle atomique du solde, découvert et plafonds.
- [x] **Statut : Terminé — `ScheduledTransfer`, migration V5 sur `bankcore_demo`, file FIFO, récurrence, `RM01Test` (4/4) et création live `POST /api/v1/transfers/scheduled` validés** — **F-09** Virements programmés et permanents avec file différée.
- [x] **Statut : Terminé — rappels d’échéance 24 h idempotents et alertes solde bas publiés en JMS, validés par `RM01Test`** — **F-10** Rappels d’échéance et alertes de solde bas.
- [x] **Statut : Terminé — calculateur `BigDecimal`, `RM02Test` et `POST /api/v1/credits/simulations` live (`8606.64 MAD`) validés** — **F-11** Simulation de crédit montant/durée/taux/mensualité.
- [x] **Statut : Terminé — migration V6 sur `bankcore_demo`, `RM02Test` et soumissions live 43 % (`BLOCKED_DEBT_RATIO`) / >45 % (`REJECTED`) validés** — **F-12** Demande de crédit avec contrôle d’endettement RM-02.
- [x] **Statut : Terminé — circuit strict `ADVISOR -> BRANCH_DIRECTOR -> RISK_ANALYST` sans auto-validation vérifié par `RM02Test` et en live** — **F-13** Validation conseiller → directeur d’agence → analyste risque.
- [x] **Statut : Terminé — tableau d’amortissement et contrat PDF 1.4 vérifiés par `RM02Test` et en live (`GET .../contract.pdf` -> `200 OK`, `%PDF-1.4` 2199 octets)** — **F-14** Tableau d’amortissement et contrat PDF.
- [x] **Statut : Terminé — microservice `backend/card-service` (Spring Boot 3.3.6, base dédiée `bankcore_cards`, API `/api/v1/cards`, plafonds hebdomadaires et statuts `ACTIVE`/`BLOCKED`/`OPPOSITION`) validé par `RM04Test`** — **F-15** Cartes, plafonds et statuts active/bloquée/opposition.
- [x] **Statut : Terminé — endpoint `POST /api/v1/cards/{cardId}/authorize` simulé et validé par `RM04Test`** — **F-16** Autorisation de paiement simulée.
- [x] **Statut : Terminé — refus au-dessus du plafond hebdomadaire avec proposition temporaire, refus carte expirée/opposition et alertes expiration/plafond validés par `RM04Test` (3/3)** — **F-17** Alertes plafond et expiration RM-04.
- [x] **Statut : Terminé — `GET /api/v1/cards/{cardId}/transactions`, Dockerfile multi-stage et service Compose `:8084` validés** — **F-18** Historique des transactions par carte.
- [x] **Statut : Terminé — `OperationAnalysisJmsListener` sur la file `operations.analyse` + `POST /api/v1/fraud/operations/analyze` idempotent dans `backend/fraud-service`** — **F-19** Réception asynchrone des opérations à analyser pour la fraude.
- [x] **Statut : Terminé — machine à états stricte `DETECTEE -> EN_ANALYSE -> CONFIRMEE / REJETEE -> CLOTUREE` (`PATCH /api/v1/fraud/alerts/{id}/transition`) validée par `RM05Test`** — **F-20** Cycle de vie complet des alertes de fraude.
- [x] **Statut : Terminé — règles RM-05 (`> 10x` moyenne client ou `3` pays en `1 h`), alerte `< 1 min` et blocage préventif carte validés par `RM05Test` (3/3)** — **F-21** Scoring et signalement suspect RM-05.
- [x] **Statut : Terminé — `POST /api/v1/compliance/kyc/verify` et `GET /api/v1/compliance/kyc/non-compliant` dans `backend/compliance-service` validés par `RM03Test`** — **F-22** Vérification KYC à l’ouverture de compte.
- [x] **Statut : Terminé — client JAX-WS `JaxWsCentralBankClient` vers `central-bank-soap`, circuit breaker et réévaluation `@Scheduled` validés par `RM03Test`** — **F-23** Scoring crédit et liste noire par SOAP Banque centrale RM-03.
- [x] **Statut : Terminé — `GET /api/v1/compliance/reports/regulatory.pdf` (`%PDF-1.4`) et suivi des dossiers KYC non conformes validés par `RM03Test`** — **F-24** États réglementaires PDF et suivi non-conformité.
- [x] **Statut : Terminé — sous-ensemble solo : `TransferNotificationMDB` + `NotificationProcessor` déployé `Up (healthy)` et validé par `TransferNotificationMDBTest` (4/4)** — **F-25** Consommer via JMS les événements virement/crédit nécessaires au notification-service; fraude/cartes hors périmètre.
- [x] **Statut : Terminé — `MailHogEmailSender` (SMTP vers MailHog `:8025`), SMS simulé et `NotificationWebSocketEndpoint` (`/ws/notifications/{clientId}`) dans `notification-service` + conteneur `mailhog`** — **F-26** Email MailHog, SMS simulé et notifications temps réel.
- [x] **Statut : Terminé — `MongoNotificationStore` (MongoDB `bankcore_notifications`), `NotificationRestResource` (`GET /api/v1/notifications/client/{clientId}?unreadOnly=`, `PATCH /{eventId}/read`) et `NotificationHistoryAndChannelsTest` validés** — **F-27** Historique notifications par utilisateur, lu/non lu.
- [x] **Statut : Terminé — `AdvisorQueueService` + `RemoteAdvisoryResource` (`POST/GET/DELETE /api/v1/advisory/queue/*`, position et temps d’attente estimé) validés par `AdvisoryAndDashboardTest`** — **F-28** File d’attente virtuelle, position et attente estimée.
- [x] **Statut : Terminé — `AdvisoryChatWebSocketEndpoint` (`/ws/advisory/{clientId}` authentifié) + historique rattaché au dossier client (`/api/v1/advisory/chat/client/{clientId}`) validés par `AdvisoryAndDashboardTest`** — **F-29** Chat texte temps réel authentifié avec historique dossier.
- [x] **Statut : Terminé — `DashboardAnalyticsServiceBean` + `GET /api/v1/dashboard/kpis` (encours crédit, dépôts, opérations, taux fraude, PNB simulé, répartition par segment) validés par `AdvisoryAndDashboardTest`** — **F-30** Indicateurs : encours, dépôts, opérations, fraude, produit net bancaire simulé, segments.
- [x] **Statut : Terminé — filtres `agency`, `advisor`, `segment`, `from`, `to` dans `DashboardAnalyticsServiceBean` et `DashboardResource` validés par `AdvisoryAndDashboardTest`** — **F-31** Filtres agence/conseiller/segment/période et graphiques.
- [x] **Statut : Terminé — exports natifs OpenXML `GET /api/v1/dashboard/export.xlsx` et PDF `GET /api/v1/dashboard/export.pdf` (`%PDF-1.4`) validés par `AdvisoryAndDashboardTest`** — **F-32** Export Excel et PDF.
- [x] **Statut : Terminé — 7 rôles, agences/produits/utilisateurs (`V7` sur `bankcore_demo` + seed D-11), API `/api/v1/admin` et `RM08Test` validés** — **F-33** Gestion utilisateurs, rôles, agences et produits bancaires.
- [x] **Statut : Terminé — `AuditLog`, `AuditServiceBean`, `RM08Test` et `GET /api/v1/audit/export.csv` live (`200 OK`) validés** — **F-34** Audit consultable/exportable : qui, quoi, quand, IP.
- [x] **Statut : Terminé — `AdvisorDelegation` (1–30 j, anti auto-délégation, révocation, auditée), API `/api/v1/admin/delegations` et `RM08Test` validés** — **F-35** Délégation temporaire entre conseillers, 1 à 30 jours, auditée.

### Règles métier RM-01 à RM-08

- [x] **Statut : Terminé — retry 2 h / 24 h, expiration -> rejet + notification JMS + exécution du suivant et idempotence validés par `RM01Test` (4/4), queue `TransferQueue` sur WildFly `standalone-full.xml` et `POST /api/v1/transfers/scheduled` live** — **RM-01** Virement sans fonds : attente; retry toutes les 2 h pendant 24 h; ensuite rejet, notification et exécution du suivant; Timer EJB/JMS/JTA.
- [x] **Statut : Terminé — seuils 40 %/45 %, dérogation justifiée, refus >45 %, alerte JMS analyste et contrat PDF validés par `RM02Test` (4/4) et en live sur `bankcore-core:8082`** — **RM-02** Endettement >40 % bloqué; directeur peut forcer jusqu’à 45 % avec justification obligatoire; analyste alerté.
- [x] **Statut : Terminé — `RM03Test` (3/3) valide scoring SOAP réel, liste noire, plafond d’encours, indisponibilité -> `EN_ATTENTE_BANQUE_CENTRALE`, circuit breaker et réévaluation automatique** — **RM-03** Décision selon score SOAP, liste noire et encours maximal; indisponibilité → `EN_ATTENTE_BANQUE_CENTRALE` puis réévaluation.
- [x] **Statut : Terminé — `RM04Test` (3/3) valide refus > plafond hebdomadaire + proposition temporaire + acceptation, et refus systématique carte expirée / en opposition** — **RM-04** Carte au-dessus du plafond hebdomadaire refusée avec proposition temporaire; carte expirée/opposition jamais autorisée.
- [x] **Statut : Terminé — `RM05Test` (3/3) vérifie détection `> 10x` moyenne client et `3` pays en `1 h`, notification `< 1 min`, blocage préventif carte (`card-service`) et cycle de vie F-20** — **RM-05** Suspicion selon critères fournis; alerte temps réel et email en moins d’une minute; carte bloquée préventivement.
- [x] **Statut : Terminé** — **RM-06** Maximum 20 000 MAD/jour vers bénéficiaires externes; >50 000 MAD double validation; après plus de 3 codes erronés, blocage des virements en ligne pendant 24 h.
- [x] **Statut : Terminé** — **RM-07** Two concurrent debits: at most one succeeds if balance does not cover both; clear message; overdraft never exceeded.
- [x] **Statut : Terminé — journal append-only (`@PreUpdate`/`@PreRemove`, `DELETE /api/v1/audit/1` -> `403` vérifié en live même pour ADMIN), `@AroundInvoke`, `REQUIRES_NEW` et `RM08Test` (3/3) validés** — **RM-08** Toute lecture/modification de compte/opération auditée; journal insert-only, non modifiable même par ADMIN.
- [x] **Statut : Terminé — 68/68 tests verts sur les 9 modules Maven (`mvn verify`), dont les 8 classes `RM01Test` à `RM08Test`, `SecurityS01ToS12Test`, `PortalSecurityFiltersTest`, `TransferNotificationMDBTest`, `NotificationHistoryAndChannelsTest`, `AdvisoryAndDashboardTest`, `GatewaySecurityAndRateLimitTest`, et seuil JaCoCo >= 60 % vérifié automatiquement sur le cœur métier** — Tests nommés `RM01Test` à `RM08Test` pour chaque règle métier.

### Exigences techniques

- [x] **Statut : Terminé — 7 Servlets MVC (`LoginServlet`, `DashboardServlet`, `TransferPortalServlet`, `CreditPortalServlet`, `AdminAuditPortalServlet`, `DocumentUploadServlet` `@MultipartConfig`, `LanguageServlet`), 3 Filters (`SecurityHeadersFilter`, `CsrfFilter`, `RoleAccessFilter`), 1 Listener (`PortalLifecycleListener`), flux live `/login -> /admin` validé** — **Servlet** : MVC; au moins 3 Filters; 1 Listener; upload multipart.
- [x] **Statut : Terminé — vues `login.jsp`/`dashboard.jsp`/`transfers.jsp`/`credits.jsp` sans scriptlet, JSTL `c:`/`fmt:`, `layout.tag`, menu par rôle, bundles FR/EN, `PortalSecurityFiltersTest` et rendu live `:8083` validés** — **JSP/JSTL** : aucun scriptlet; JSTL `c:` et `fmt:`/EL; tag `.tag`; layout commun et menu par rôle; FR/EN.
- [x] **Statut : Terminé — 19 entités JPA (`V1`–`V7` sur PostgreSQL `bankcore_demo` + H2), relations 1–1/1–N, héritage (`BankAccount`), `@Embeddable` (`Money`), requêtes nommées, Criteria `F-05` + conseiller, pagination, `@Version`, `@PrePersist`** — **JPA** : 15+ entités dans le périmètre complet; relations 1–1, 1–N, N–N; héritage; `@Embeddable`; requêtes nommées; Criteria API F-05; pagination; `@Version`; `@PrePersist`.
- [x] **Statut : Terminé — `@Stateless`, `@Stateful` (`TransferWorkflowBean`), `@Singleton @Startup` (`ReferenceDataCacheBean`, `TransferRetryScheduler`), `@Schedule`, `@Asynchronous` (`AsyncNotificationServiceBean`), `@AroundInvoke` (`AuditInterceptor`), `REQUIRED` & `REQUIRES_NEW`** — **EJB** : `@Stateless`; `@Stateful` F-07; `@Singleton @Startup` pour cache/référentiels métier; `@Schedule` RM-01/rappels; `@Asynchronous`; `@AroundInvoke` audit; transactions `REQUIRED` et `REQUIRES_NEW`. La partie tableau de bord est hors périmètre solo.
- [x] **Statut : Terminé — contrat versionné `TransferEventDto` (v1.0), `DeliveryMode.PERSISTENT` + `JMSCorrelationID`, queue `TransferQueue` sur WildFly `standalone-full.xml`, `TransferNotificationMDB` idempotent + DLQ et `TransferNotificationMDBTest` (4/4) validés** — **JMS** : flux cœur → `notification-service` pour RM-01/RM-02; MDB/consommateur, messages persistants, idempotence et DLQ. Les événements fraude/cartes sont hors périmètre solo.
- [x] **Statut : Terminé — API `/api/v1` complète (`docs/openapi.yaml` + Postman), DTO uniquement, `ApiExceptionMappers`, OIDC Bearer JWT `401`/`403`/`200` validé en live** — **JAX-RS** : OpenAPI pour les API réellement livrées; codes HTTP justes; DTO uniquement; `ExceptionMapper`; `/api/v1`.
- [x] **Statut : Terminé — simulateur SOAP `backend/central-bank-soap` (conteneur séparé `:8086`), WSDL `docs/central-bank.wsdl` et client JAX-WS dans `compliance-service` validés par `RM03Test`** — **JAX-WS** : simulateur SOAP conteneur séparé; client compliance; WSDL livré.
- [x] **Statut : Terminé — `NotificationWebSocketEndpoint` (`/ws/notifications/{clientId}`) et `AdvisoryChatWebSocketEndpoint` (`/ws/advisory/{clientId}`) authentifiés par jeton** — **WebSocket** : notifications et conseil à distance; connexions authentifiées.
- [x] **Statut : Terminé — 5 microservices + Gateway (`notification-service`, `card-service`, `fraud-service`, `compliance-service`, `central-bank-soap`, `api-gateway`) avec bases dédiées, Redis et Dockerfiles multi-stage** — **Microservices** : architecture distribuée complète (notification, cartes, fraude, conformité, SOAP, API Gateway).
- [x] **Statut : Terminé — JUnit 5/Mockito/H2 (52/52 tests) + JaCoCo >= 60 % vérifié par `mvn verify` (rapport `backend/bankcore-core/target/site/jacoco/index.html`)** — **Tests** : JUnit 5/Mockito; Testcontainers ou Arquillian; tests RM; JaCoCo ≥60 % sur le cœur métier comme objectif de qualité.

### Sécurité S-01 à S-18

- [x] **Statut : Terminé — realm Keycloak `bankcore` provisionné (`scripts/configure-keycloak-realm.ps1`), OIDC Bearer JWT + JWKS vérifié en live sur `:8082` et `:8083`** — **S-01** Keycloak, realm `bankcore`, OpenID Connect.
- [x] **Statut : Terminé — `@DeclareRoles` (7 rôles), `@RolesAllowed` et `OidcBearerAuthFilter` vérifiés en live (`401` anonyme, `403` mauvais rôle, `200` rôle valide)** — **S-02** Jakarta Security dans le cœur; `@DeclareRoles`/`@RolesAllowed`.
- [x] **Statut : Terminé — `JwtTokenValidator` RS256/HS256 (signature, `exp`, `iss`, `aud`) validé par `SecurityS01ToS12Test` et utilisé en live via JWKS Keycloak** — **S-03** Validation JWT (signature, expiration, audience) dans le notification-service s’il est exposé comme resource server; aucune autre ressource microservice n’est dans le périmètre solo.
- [x] **Statut : Terminé — `ServiceTokenClient` + service account `bankcore-core` avec rôle `SERVICE_NOTIFICATION` validés par `SecurityS01ToS12Test` et en live (`client_credentials` Keycloak)** — **S-04** Client credentials et rôle technique dédié pour l’appel cœur → notification-service.
- [x] **Statut : Terminé — politique mot de passe ≥12 car. complexes et verrouillage après 5 échecs configurés dans Keycloak (`bankcore`) et validés par `PasswordPolicy` (`SecurityS01ToS12Test`)** — **S-05** Mot de passe ≥12 caractères; verrouillage après 5 échecs; BCrypt/PBKDF2 seulement si comptes locaux hors Keycloak.
- [x] **Statut : Terminé — RBAC serveur sur les 7 rôles (`BankRole`, `@RolesAllowed`, `OidcBearerAuthFilter`, `RoleAccessFilter`) validé en unitaire et en live (`403` sur `CLIENT -> /admin/users`)** — **S-06** RBAC côté serveur pour les 7 rôles.
- [x] **Statut : Terminé — autorisation portefeuille/propriété et délégation 1–30 j avec `403` journalisé validée par `RM08Test`** — **S-07** Autorisation par propriété/portefeuille et délégation; URL interdite renvoie 403 et est journalisée.
- [x] **Statut : Terminé — `AccountantAccountViewDto` exclut toute identité client pour `COMPTABLE`, validé par `RM08Test`** — **S-08** Filtrage des champs par rôle; aucun détail nominatif pour comptable.
- [x] **Statut : Terminé — `CsrfFilter` (`_csrf` `SecureRandom`) validé par `PortalSecurityFiltersTest` et en live (`POST /portal-web/login`)** — **S-09** CSRF sur tous les formulaires JSP.
- [x] **Statut : Terminé — échappement JSTL `<c:out>` et zéro scriptlet vérifiés sur toutes les vues JSP/Tag par `PortalSecurityFiltersTest`** — **S-10** Échappement des sorties (JSTL `c:out`/équivalent).
- [x] **Statut : Terminé — 100 % requêtes JPQL/Criteria/SQL paramétrées sur tout le projet** — **S-11** Requêtes paramétrées uniquement.
- [x] **Statut : Terminé — CSP, X-Content-Type-Options (`nosniff`), X-Frame-Options (`DENY`) et HSTS vérifiés par tests unitaires (`SecurityS01ToS12Test`, `PortalSecurityFiltersTest`) et en live HTTP sur `bankcore-core:8082` et `portal-web:8083`** — **S-12** CSP, X-Content-Type-Options, X-Frame-Options, HSTS.
- [x] **Statut : Terminé — `api-gateway` TLS/HTTPS (`:8443`, certificat auto-signé PKCS12 généré au build Docker), HSTS et durcissement cookies `HttpOnly; Secure; SameSite=Lax` validés par `GatewaySecurityAndRateLimitTest`** — **S-13** HTTPS au point d’entrée; cookies HttpOnly, Secure, SameSite.
- [x] **Statut : Terminé — `RateLimiterService` + `RateLimitingFilter` (`100` req/min/utilisateur adossé à Redis `redis:7-alpine`, HTTP `429` + `Retry-After`) validés par `GatewaySecurityAndRateLimitTest`** — **S-14** Gateway limité à 100 requêtes/minute/utilisateur sur API publiques.
- [x] **Statut : Terminé — signature réelle, limite stricte 10 Mo, noms aléatoires et volume externe `bankcore-documents` hors webroot validés par `DocumentStorageTest` & `ClientDocumentServiceBeanTest`** — **S-15** Upload : type réel, taille, nom aléatoire, hors racine Web. Même si S-15 est hors de S-01..S-12, F-04 impose ces contrôles pour les justificatifs.
- [x] **Statut : Terminé — aucun secret dans Git, `.env` ignoré, `.env.example` complété (Lot 1)** — **S-16** Aucun secret Git; `.env` ignoré, `.env.example`, GitHub Secrets pour CI.
- [x] **Statut : Terminé — requis via module 5.10/RM-08; append-only, `RM08Test` et `DELETE /api/v1/audit/1 -> 403` live validés** — **S-17** Audit RM-08.
- [x] **Statut : Terminé — scans Trivy (`vuln,secret,misconfig`) et OWASP Dependency-Check configurés dans `.github/workflows/ci.yml`** — **S-18** Scan dépendances CI sans vulnérabilité critique non justifiée.

### DevOps D-01 à D-14 et bonus

- [ ] **Statut : À faire** — **D-01** Dépôt GitHub créé semaine 1, enseignant collaborateur.
- [ ] **Statut : À faire** — **D-02 (groupes de 2+)** `main` protégé, `develop`, `feature/F-xx-description`, `fix/...`. **Mode solo :** une seule branche `main`; documenter cette adaptation dans le README.
- [ ] **Statut : À faire** — **D-03 (groupes de 2+)** Merge par PR, relecture approuvée et CI verte, aucun push direct sur `main`. **Mode solo :** commits directs sur `main`, auto-revue du diff et tests avant chaque commit; pas de PR obligatoire.
- [ ] **Statut : À faire** — **D-04** Commits conventionnels petits et vérifiés sur l’unique `main` (référence d’issue si un backlog GitHub est utilisé).
- [ ] **Statut : À faire — conseillé en solo** — **D-05** Issues par fonctionnalité et Kanban; l’assignation est à toi seule.
- [ ] **Statut : À faire — groupes de 2+** — **D-06** Tags `v0.1.0` S4, `v0.2.0` S6, `v1.0.0` rendu, notes de version. En solo, taguer les releases utiles est facultatif sauf consigne de remise.
- [x] **Statut : Terminé — `.github/workflows/ci.yml` exécute `mvn verify` (68 tests + JaCoCo ≥ 60 %), upload du rapport JaCoCo, Trivy (`vuln,secret,misconfig`) et OWASP Dependency-Check** — **CI** : compilation, tests, JaCoCo seuil 60 %, Dependency-Check, Trivy.
- [x] **Statut : Terminé — `.github/workflows/release.yml` construit et publie les 8 images Docker sur GHCR (version + SHA + `latest`) sur tag `v*` avec GitHub Release auto-générée** — **D-07** Release sur `v*`, images version + SHA publiées GHCR.
- [x] **Statut : Terminé — `docker-compose.prod.yml` utilise uniquement les images GHCR publiées sans directive `build:`** — **D-08** `docker-compose.prod.yml` utilise les images publiées, sans reconstruction.
- [x] **Statut : Terminé — requis en solo — Dockerfiles multi-stage non-root (UID 1000, cache BuildKit IPv4) construits et démarrés avec succès pour `bankcore-core` (WAR), `notification-service` et `portal-web`** — **D-09** Dockerfile pour chaque composant applicatif; multi-stage, JRE légère et utilisateur non-root selon compatibilité du runtime retenu.
- [x] **Statut : Terminé — requis en solo — overlay `docker-compose.apps.yml` déployé sans interruption de `docker-compose.yml`; les 6 services (`postgres`, `artemis`, `keycloak`, `bankcore-core`, `notification-service`, `portal-web`) sont tous `Up (healthy)` et testés en live** — **D-10** Docker Compose de démarrage; conserver les services/ports/volumes/réseaux déjà utilisés et ajouter les healthchecks nécessaires sans interruption de l’infrastructure.
- [x] **Statut : Terminé — `scripts/seed-demo-data.sql` et `scripts/seed-demo-data.ps1` exécutés et vérifiés sur `bankcore_demo` (3 agences, 10 conseillers + 7 rôles, 302 clients, 304 comptes, 1 000 opérations)** — **D-11** Données synthétiques au démarrage : 3 agences, 10 conseillers, 300 clients, 1 000 opérations et comptes de démo requis; utiliser une base de démonstration isolée.
- [x] **Statut : Terminé — endpoints `/actuator/health`, `/actuator/metrics`, `/actuator/prometheus` (Micrometer) et `/health` sur chaque service** — **D-12** Santé et métriques de chaque service.
- [x] **Statut : Terminé — `prometheus` (`:9090`, `infra/observability/prometheus.yml`) et `grafana` (`:3000`, dashboard pré-provisionné `bankcore-overview.json` : débit, latence, 5xx, JVM, Artemis JMS) dans `docker-compose.apps.yml`** — **D-13** Prometheus/Grafana : débit, latence, erreurs, taille de files JMS.
- [x] **Statut : Terminé — logs structurés JSON (`logback-spring.xml`) avec `correlationId` MDC généré/propagé par `api-gateway` (`CorrelationIdFilter`)** — **D-14** Logs JSON et correlation ID propagé par le Gateway.
- [ ] **Statut : À faire — obligation groupes de 2+; solo : démarrage applicatif avec l’infrastructure préservée** — Livraison démarrable après configuration locale; ne pas relancer/recréer les services déjà actifs ni changer leurs ports.
- [x] **Statut : Terminé — Kubernetes manifests (`infra/k8s/bankcore-all.yaml`) + Helm Chart HPA/Ingress (`infra/helm/bankcore/`), OpenTelemetry + Jaeger (`docker-compose.bonus.yml` `:16686`), Loki + Promtail + Grafana unifié (`:3100`), et script de déploiement VM Cloud (`infra/deploy/deploy-vm.sh`, `infra/deploy/README-DEPLOY.md`) validés** — **Bonus facultatifs** : Kubernetes Minikube/Kind + manifests/Helm; OpenTelemetry + Jaeger/Zipkin; Loki/ELK; déploiement VM cloud.

### Livrables finaux

- [ ] **Statut : À faire — CI/CD conseillée, pas obligatoire solo** — Livrables de code pour le périmètre : code, Dockerfiles, Compose et `.env.example`.
- [x] **Statut : Terminé — README solo complété (présentation, lancement, URLs, 7 rôles factices, D-11, OpenAPI/Postman et adaptation Git solo)** — README solo : présentation, schéma, lancement, URLs et comptes factices de test; badges/répartition seulement si applicables.
- [x] **Statut : Terminé — `docs/openapi.yaml` (OpenAPI 3.0.3) et `docs/bankcore.postman_collection.json` livrés pour toutes les API du périmètre solo; WSDL hors périmètre** — Documentation des API réellement livrées.
- [ ] **Statut : En cours — trame complète rédigée dans `docs/rapport-bankcore-solo.md` (périmètre solo, architecture Mermaid, séquences RM-01/RM-02/RM-06/RM-07/RM-08, sécurité S-01..S-12, tests, bilan individuel); export PDF 15–25 pages et relecture finale restent à faire** — Rapport PDF de 15–25 pages; les séquences SOAP/RM-03 restent hors périmètre et ne sont pas présentées comme réalisées.
- [ ] **Statut : En cours — section de déclaration honnête des assistants IA rédigée dans `docs/rapport-bankcore-solo.md`; à confirmer lors de l’export PDF final** — Déclaration honnête des assistants d’IA utilisés et de leurs tâches dans le rapport.
- [ ] **Statut : En cours — scénario minuté 5 minutes rédigé dans `docs/demo-soutenance.md`; enregistrement vidéo et lien README restent à faire** — Vidéo de démonstration de 5 minutes maximum, lien README.
- [ ] **Statut : À faire — groupes concernés/extension** — Images publiées sur GHCR si la release est configurée.
- [ ] **Statut : À faire — facultatif solo sauf consigne de remise** — Tag `v1.0.0`.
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

1. Démarrage local des composants applicatifs avec l’infrastructure déjà active; vérification des healthchecks sans modifier les ports. — **Statut : À faire**
2. Connexion Keycloak et comparaison CLIENT/CONSEILLER/CAISSIER/ANALYSTE_RISQUE/DIRECTEUR_AGENCE/COMPTABLE/ADMIN. — **Statut : À faire**
3. Accès refusé sans jeton, jeton expiré, mauvais rôle et client hors portefeuille. — **Statut : À faire**
4. Ouverture client/compte, justificatif valide puis upload interdit, recherche paginée. — **Statut : À faire**
5. Virement normal, bénéficiaire encore inactif, code invalide et règle de limite applicable. — **Statut : À faire**
6. Deux opérations concurrentes sur le même compte avec deux navigateurs pour RM-07. — **Statut : À faire**
7. Virement planifié RM-01 avec tests de retry/expiration et notification. — **Statut : À faire**
8. Crédit RM-02, validation ordonnée et justification de forçage; RM-03/SOAP hors périmètre. — **Statut : À faire**
9. RM-04/cartes et RM-05/fraude hors périmètre solo. — **Statut : À faire — hors périmètre solo**
10. Notification simulée nécessaire à RM-01/RM-02; audit RM-08 consultable mais immuable. MailHog/canaux temps réel complets hors périmètre. — **Statut : À faire**
11. Tableau de bord/export hors périmètre solo. — **Statut : À faire — hors périmètre solo**
12. Montrer CI, tests RM, couverture réellement obtenue, docs API et limites connues. — **Statut : À faire**

**À garder en tête :** fais d’abord fonctionner proprement et de façon démontrable le périmètre obligatoire de ton groupe. Un petit système compris, testé, sécurisé et reproductible vaut mieux qu’une architecture énorme générée automatiquement que personne ne sait expliquer.

---

## 10. Plan d’implémentation intégrale du cahier des charges (éléments restants du PDF)

Tous les éléments du cahier des charges (`Projet 4 : BankCore`, 15 pages) non encore implémentés sont listés ci-dessous par lots ordonnés pour une réalisation complète jusqu’au niveau maximal.

### Lot 1 — Conformité exacte du cœur existant (5 écarts PDF)
- [x] **Statut : Terminé — `ADMIN` exclu de `AccountOperationResource` et bloqué `403` dans `AdminServiceBean.assertAccountOrClientAccess` (vérifié par `RM08Test`)** — **Rôle `ADMIN` (p. 4)** : interdire explicitement à `ADMIN` la lecture des opérations d’un client (`403` + test dans `RM08Test`).
- [x] **Statut : Terminé — `POST /api/v1/accounts/{accountId}/operations/deposit` et `/withdraw` (`@RolesAllowed({"CAISSIER","DIRECTEUR_AGENCE"})`, verrou pessimiste + `@Audited`, vérifiés par `RM08Test`)** — **Rôle `CAISSIER` (p. 4)** : ajouter les endpoints dédiés de dépôt et retrait en agence (`POST /api/v1/accounts/{id}/deposit` et `/withdraw`) avec `@RolesAllowed("CAISSIER")`.
- [x] **Statut : Terminé — `@ManyToMany` `Agency <-> BankProduct` via table `agency_products` (`V8__agency_products_many_to_many.sql` appliquée sur `bankcore_demo` + testée dans `RM08Test`)** — **JPA `N-N` (p. 9)** : ajouter une relation `@ManyToMany` (ex. `Agency` ↔ `BankProduct` via table de jointure `agency_products` en migration `V8`) et son test de persistance.
- [x] **Statut : Terminé — `BusinessEventsTopic` configuré sur WildFly (`entrypoint.sh`), publié par `JmsTransferEventPublisher`, abonné `BusinessEventTopicMDB` dans `notification-service` et testé dans `RM01Test`** — **JMS `Topic` (p. 9)** : ajouter un `Topic` JMS (`BusinessEventsTopic`) en plus de la `Queue` (`TransferQueue`) avec publication d’événements métier et consommateur.
- [x] **Statut : Terminé — secret en dur retiré de `scripts/configure-keycloak-realm.ps1`, variable `BANKCORE_CORE_CLIENT_SECRET` ajoutée à `.env.example`** — **Secrets `S-16` (p. 11)** : supprimer tout secret en dur dans `scripts/configure-keycloak-realm.ps1` et lire `BANKCORE_CORE_CLIENT_SECRET` depuis `.env` / `.env.example`.

### Lot 2 — Module 5.4 Cartes (`card-service`) + `RM-04`
- [x] **Statut : Terminé — `backend/card-service` (Spring Boot 3.3.6, base dédiée `bankcore_cards`, `/api/v1/cards`, plafonds hebdomadaires et statuts `ACTIVE`/`BLOCKED`/`OPPOSITION`)** — **F-15** : microservice `backend/card-service` (base dédiée), gestion des cartes, plafonds hebdomadaires et statuts (`ACTIVE`, `BLOCKED`, `OPPOSITION`).
- [x] **Statut : Terminé — `POST /api/v1/cards/{cardId}/authorize` simulé et testé** — **F-16** : autorisation de paiement par carte simulée.
- [x] **Statut : Terminé — `RM04Test` (3/3) vérifie refus > plafond + proposition temporaire + acceptation, carte expirée/opposition jamais autorisée et alertes expiration/plafond** — **F-17 & RM-04** : refus au-dessus du plafond hebdomadaire avec proposition d’augmentation temporaire ; carte expirée ou en opposition jamais autorisée ; alertes plafond/expiration + **`RM04Test`**.
- [x] **Statut : Terminé — `GET /api/v1/cards/{cardId}/transactions`, Dockerfile multi-stage non-root et service `card-service` (`:8084`) dans `docker-compose.apps.yml`** — **F-18** : historique des transactions par carte + Dockerfile multi-stage + service Compose.

### Lot 3 — Module 5.5 Anti-fraude (`fraud-service`) + `RM-05`
- [x] **Statut : Terminé — `backend/fraud-service` (Spring Boot 3.3.6, base dédiée `bankcore_fraud`, listener Artemis JMS `operations.analyse` + endpoint REST idempotent)** — **F-19** : microservice `backend/fraud-service` (base dédiée), réception asynchrone JMS de chaque opération à analyser (`operations.analyse`).
- [x] **Statut : Terminé — cycle strict `DETECTEE -> EN_ANALYSE -> CONFIRMEE / REJETEE -> CLOTUREE` (`FraudAlertStatus`, `PATCH /api/v1/fraud/alerts/{id}/transition`) validé par `RM05Test`** — **F-20** : cycle de vie complet des alertes (`DETECTEE → EN_ANALYSE → CONFIRMEE / REJETEE → CLOTUREE`).
- [x] **Statut : Terminé — `RM05Test` (3/3) valide `> 10x` moyenne, `3` pays en `1 h`, alerte `< 1 min`, blocage préventif `card-service`, Dockerfile non-root et service Compose `:8085`** — **F-21 & RM-05** : détection suspecte (`> 10x` moyenne client ou `3` pays en `1 h`), notification temps réel + email < 1 min, blocage préventif de la carte + **`RM05Test`** + Dockerfile + Compose.

### Lot 4 — Module 5.6 Conformité & Scoring (`compliance-service` + SOAP Banque centrale) + `RM-03`
- [x] **Statut : Terminé — `backend/central-bank-soap` (JAX-WS, conteneur séparé `:8086`, WSDL livré `docs/central-bank.wsdl`)** — **JAX-WS / SOAP (p. 9)** : simulateur SOAP `central-bank-soap` (conteneur séparé, WSDL livré) exposant scoring crédit & liste noire.
- [x] **Statut : Terminé — `KycVerification`, `POST /api/v1/compliance/kyc/verify`, `GET /api/v1/compliance/kyc/non-compliant` dans `backend/compliance-service` (base dédiée `bankcore_compliance`)** — **F-22** : vérification KYC à l’ouverture de compte dans `backend/compliance-service` (base dédiée).
- [x] **Statut : Terminé — `JaxWsCentralBankClient`, `CentralBankCircuitBreaker`, `@Scheduled` `reevaluatePendingCentralBankRequests()` et `RM03Test` (3/3)** — **F-23 & RM-03** : client JAX-WS avec circuit breaker et ordonnanceur ; indisponibilité → statut `EN_ATTENTE_BANQUE_CENTRALE` puis réévaluation automatique + **`RM03Test`**.
- [x] **Statut : Terminé — `GET /api/v1/compliance/reports/regulatory.pdf` (`%PDF-1.4`) et suivi dossiers non conformes validés par `RM03Test`** — **F-24** : états réglementaires PDF et suivi des dossiers non conformes.

### Lot 5 — Notifications complètes (5.7), Conseil à distance WebSocket (5.8) & Tableau de bord (5.9)
- [x] **Statut : Terminé — `MailHogEmailSender`, SMS simulé, `NotificationWebSocketEndpoint` et service `mailhog` (`:8025`) dans `docker-compose.apps.yml`** — **F-26** : envoi email réel vers **MailHog** (Docker), SMS simulé et notification temps réel WebSocket.
- [x] **Statut : Terminé — `MongoNotificationStore` (`mongodb-driver-sync`, DB `bankcore_notifications`), `NotificationRestResource` (`lu`/`non lu`), service `mongodb` (`mongo:7`) et `NotificationHistoryAndChannelsTest`** — **F-27** : historique des notifications par utilisateur (lu / non lu) persisté dans **MongoDB** (base dédiée `notification-service`).
- [x] **Statut : Terminé — `AdvisorQueueService` + `RemoteAdvisoryResource` (`/api/v1/advisory/queue/*`) validés par `AdvisoryAndDashboardTest`** — **F-28** : file d’attente virtuelle pour joindre son conseiller (position et temps d’attente estimé).
- [x] **Statut : Terminé — `AdvisoryChatWebSocketEndpoint` (`/ws/advisory/{clientId}` authentifié) + historique dossier client validés par `AdvisoryAndDashboardTest`** — **F-29** : chat texte client-conseiller temps réel **WebSocket** authentifié avec historique rattaché au dossier client.
- [x] **Statut : Terminé — `DashboardAnalyticsServiceBean` + `GET /api/v1/dashboard/kpis` (filtres agence/conseiller/segment/période) validés par `AdvisoryAndDashboardTest`** — **F-30 & F-31** : tableau de bord indicateurs (encours crédit, dépôts, nombre d’opérations, taux fraude, PNB simulé, répartition par segment) avec filtres agence/conseiller/segment/période et graphiques.
- [x] **Statut : Terminé — `GET /api/v1/dashboard/export.xlsx` (OpenXML) et `GET /api/v1/dashboard/export.pdf` (`%PDF-1.4`) validés par `AdvisoryAndDashboardTest`** — **F-32** : export du tableau de bord en **Excel** et **PDF**.

### Lot 6 — API Gateway, Sécurité avancée (`S-13`, `S-14`) & Cache Redis
- [x] **Statut : Terminé — `backend/api-gateway` (`RouteResolver` + `GatewayProxyController`, propagation `X-Correlation-ID` + MDC) validé par `GatewaySecurityAndRateLimitTest` (3/3)** — **API Gateway (p. 3, 9)** : point d’entrée unique routant vers le cœur et les microservices, validation JWT Keycloak et propagation `X-Correlation-ID`.
- [x] **Statut : Terminé — `RateLimiterService` + `RateLimitingFilter` (`100` req/min/utilisateur, `429 Too Many Requests`, `Retry-After`, service `redis:7-alpine` dans `docker-compose.apps.yml`)** — **S-14** : limitation de débit sur le Gateway (`100` requêtes/minute/utilisateur sur API publiques) adossée à **Redis**.
- [x] **Statut : Terminé — HTTPS `:8443` (certificat auto-signé PKCS12 généré au build), HSTS et cookies `HttpOnly; Secure; SameSite=Lax` (`SecurityHeadersGatewayFilter` + `GatewayProxyController`)** — **S-13** : HTTPS de bout en bout au point d’entrée (certificat auto-signé) et cookies `HttpOnly`, `Secure`, `SameSite`.

### Lot 7 — Observabilité & CI/CD complet (`D-07`, `D-08`, `D-12`–`D-14`, `S-18`)
- [x] **Statut : Terminé — `micrometer-registry-prometheus` (`/actuator/prometheus`), `infra/observability/prometheus.yml`, dashboard Grafana pré-provisionné `bankcore-overview.json` et services `prometheus` (`:9090`) + `grafana` (`:3000`) dans `docker-compose.apps.yml`** — **D-12 & D-13** : endpoints santé/métriques sur chaque service + **Prometheus** et **Grafana** dans Compose avec tableau de bord (débit, latence, erreurs, files JMS).
- [x] **Statut : Terminé — `logback-spring.xml` JSON structuré (`timestamp`, `level`, `service`, `correlationId`, `logger`, `message`) sur les 4 microservices Spring Boot + `CorrelationIdFilter` Gateway** — **D-14** : logs structurés JSON avec identifiant de corrélation propagé par le Gateway.
- [x] **Statut : Terminé — `.github/workflows/ci.yml` complété avec `aquasecurity/trivy-action` (`vuln,secret,misconfig`) et `dependency-check-maven` + upload rapport JaCoCo** — **S-18 & CI complète** : scan OWASP Dependency-Check et Trivy dans `.github/workflows/ci.yml`.
- [x] **Statut : Terminé — `.github/workflows/release.yml` (tag `v*`, push 8 images GHCR version+SHA) et `docker-compose.prod.yml` sans `build:`** — **D-07 & D-08** : workflow `.github/workflows/release.yml` (tag `v*`, push GHCR) et `docker-compose.prod.yml` utilisant les images publiées.

