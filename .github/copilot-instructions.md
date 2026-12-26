# Instructions Copilot — BankCore

Utilise `ROADMAP_BANKCORE.md` comme référence des exigences et de leurs statuts. Après chaque tâche demandée dans ce dépôt, tiens automatiquement à jour les statuts de l’étape et des critères directement concernés :

- Au démarrage, passe l’étape et le sous-critère traité à `En cours`.
- Après le travail, inspecte le diff et exécute les tests ou vérifications ciblés. Ne prétends jamais qu’un test a réussi s’il n’a pas été exécuté avec succès.
- Passe à `Terminé` et coche `[x]` uniquement si le travail est présent, les vérifications attendues ont réussi et aucune action manuelle obligatoire ne reste.
- Si une vérification manuelle reste à faire, conserve `En cours` et précise l’action restante. Si la tâche ne peut pas avancer, indique `Bloqué — <raison>` et laisse la case non cochée.
- Mets à jour le statut de la journée seulement lorsque toutes les étapes de cette journée sont terminées.
- Ne change aucun statut sans rapport avec la demande. Dans `ROADMAP_BANKCORE.md`, tu peux mettre à jour les libellés de statut, les cases et l’ordre/libellé des jalons pour refléter la variante métier retenue, sans supprimer d’exigences obligatoires du cahier des charges.

Respecte l’arborescence applicative `frontend/` et `backend/` ainsi que le périmètre et les technologies du cahier des charges. Ne modifie pas l’infrastructure Docker déjà lancée (`postgres:5432`, `artemis:8161/61616`, `keycloak:8081`) sauf demande explicite. Avant toute suppression, déplacement ou changement d’architecture, explique l’impact et demande confirmation.

En contexte d’examen en autonomie, la variante métier et les hypothèses d’ingénieur sont considérées comme tranchées par l’utilisatrice et documentées dans le dépôt : ne demande pas de validation à l’enseignant et ne bloque pas l’exécution sur ce point. Signale uniquement les vérifications manuelles techniques (ex. tests UI/navigateur ou secrets).

L’utilisatrice réalise le projet seule et souhaite conserver une seule branche Git. Reste sur `main`; ne crée pas et ne bascule pas vers `develop` ou une branche `feature/...`, et ne crée pas de Pull Request. Propose des commits conventionnels petits et vérifiés, mais ne crée pas de commit sans demande explicite.