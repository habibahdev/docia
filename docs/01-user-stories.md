# User stories

## 01 : Poser une question

En tant que **développeur**, je veux **poser une question en langage naturel** afin de **comprendre un concept rapidement**.

**Critères d'acceptation**
- La réponse contient une définition puis ua moins un exemple
- Les sources (section, fichier, version) sont affichées
- La langue de la réponse est celle de la question

**Cas passant** : étant donné que le corpus 6.1.x est indexé, quand je demande "comment fonctionne l'injection de dépendance ?", alors je reçois définition, exemple et sources.

**Cas non passant** : étant donné que le champ est vide, quand je valide, alors l'envoi est bloqué.

**Cas non passant** : étant donné que la question dépasse 1000 caractères, quand je valide, alors je reçois une erreur 400 lisible.

## 02 : Chercher par mot ou par annotation

En tant que **développeur**, je veux **demander l'explication d'un mot ou d'une annotation** afin de **obtenir sa définition sans rédiger de question**.

**Critères d'acceptation**
- Même format que 01 : définition puis exemple
- `service`, `@Service` et "annotation service" mènent au même sujet
- La recherche combine vecteurs et mots exacts

**Cas passant** : étant donné que le corpus est indexé, quand j'écris "explique l'annotation service", alors je reçois la définition de @Serice et un exemple.

**Cas non passant** : étant donné que le terme n'existe pas dans la documentation, quand je le cherche, alors le chat indique qu'il n'a rien trouvé, sans inventer.

## 03 : Ne jamais inventer

En tant que **développeur**, je veux **obtenir des réponses fondées sur la documentation** afin de **pouvoir leur faire confiance**.

**Critères d'acceptation**
- Si aucun passage ne dépasse le seuil de similarité, Gemini n'est pas appelé
- Un exemple absent dans la documentation est marqué "exemple généré"

**Cas passant** : étant donné que des passages pertinents existent, quand je pose ma question, alors chaque réponse cite ses sources.

**Cas non passant** : étant donné que ma question est hors sujet, quand je l'envoie, alors je reçois "information absente de la documentation".

## 04 : Poser une question de suivi
En tant que **développeur**, je veux **enchaîner sans répéter le contexte** afin de **approfondir un sujet**.

**Critères d’acceptation**
- Les derniers messages de la conversation sont transmis au modèle
- La question est reformulée avant la recherche

**Cas passant** : étant donné que j’ai demandé ce qu’est @Service, quand je demande « et avec l’injection par constructeur ? », alors la réponse porte toujours sur @Service.

**Cas non passant** : étant donné que la conversation n’existe plus, quand j’envoie un message, alors je reçois une erreur 404 et on me propose une nouvelle conversation.

## 05 : Gérer la conversation
En tant que **développeur**, je veux **démarrer, retrouver et effacer une conversation** afin de **garder un chat propre sans compte**.

**Critères d’acceptation**
- La conversation a un identifiant UUID conservé par le navigateur
- « Nouvelle conversation » repart sans contexte

**Cas passant** : étant donné que une conversation existe, quand je recharge la page, alors les messages réapparaissent.

**Cas non passant** : étant donné que je supprime la conversation, quand je la redemande, alors je reçois une erreur 404.

## 06 : Lire et copier la réponse
En tant que **développeur**, je veux **lire une réponse formatée et copier le code** afin de **réutiliser l’exemple**.

**Critères d’acceptation**
- Markdown et coloration syntaxique
- Bouton « Copier » sur chaque bloc de code
- Indicateur de chargement

**Cas passant** : étant donné que une réponse contient du code, quand je clique sur Copier, alors le code est dans le presse-papiers.

**Cas non passant** : étant donné que la réponse contient du HTML ou un script, quand elle s’affiche, alors rien n’est exécuté.

## 07 : Comprendre une erreur
En tant que **développeur**, je veux **voir un message clair quand le service échoue** afin de **savoir quoi faire**.

**Critères d’acceptation**
- Quota Gemini dépassé : 429
- IA indisponible : 503
- Le message saisi est conservé

**Cas passant** : étant donné que Gemini répond, quand j’envoie ma question, alors la réponse s’affiche.

**Cas non passant** : étant donné que le quota gratuit est épuisé, quand j’envoie ma question, alors je vois « réessayez plus tard » et ma question reste saisie.

## 08 : Indexer la documentation
En tant que **mainteneur**, je veux **importer les fichiers AsciiDoc par une commande** afin de **alimenter la recherche**.

**Critères d’acceptation**
- Découpage par section avec fichier et version
- Les exemples Java inclus (`include::`, `include-code::`) sont résolus ; Kotlin est ignoré
- Blocs de code non coupés
- Relancer l’import ne crée pas de doublon

**Cas passant** : étant donné que les sources AsciiDoc 6.1.x sont présentes, quand je lance l’import, alors les chunks et embeddings sont enregistrés.

**Cas non passant** : étant donné que un fichier ou une inclusion est introuvable, quand je lance l’import, alors il échoue avec un message et rien n’est enregistré à moitié.