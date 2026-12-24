# language: fr
Fonctionnalité: Chat sur la documentation
Contexte:
Étant donné la documentation indexée
Et une conversation

Scénario: US01 passant - poser une question
    Quand je demande "comment fonctionne l'injection de dépendance ?"
    Alors le statut est 200
    Et la réponse contient "Exemple"

  Scénario: US01 non passant - question trop longue
    Quand je demande une question de 1001 caractères
    Alors le statut est 400

  Scénario: US02 passant - chercher une annotation
    Quand je demande "explique l'annotation service"
    Alors le statut est 200
    Et la réponse cite la section "Beans"

  Scénario: US02 non passant - terme absent
    Étant donné un sujet absent de la documentation
    Quand je demande "explique l'annotation Foo"
    Alors la réponse contient "Information absente"

  Scénario: US03 passant - réponse sourcée
    Quand je demande "qu'est-ce qu'un bean ?"
    Alors la réponse cite la section "Beans"

  Scénario: US03 non passant - hors sujet
    Étant donné un sujet absent de la documentation
    Quand je demande "quelle est la météo ?"
    Alors la réponse contient "Information absente"
    Et aucune réponse n'est générée

  Scénario: US04 passant - question de suivi
    Quand je demande "explique l'annotation service"
    Et je demande "et avec un constructeur ?"
    Alors l'historique transmis contient "annotation service"

  Scénario: US04 non passant - conversation inconnue
    Étant donné une conversation inexistante
    Quand je demande "et avec un constructeur ?"
    Alors le statut est 404

  Scénario: US05 passant - retrouver la conversation
    Quand je demande "qu'est-ce qu'un bean ?"
    Et je relis la conversation
    Alors la conversation contient 2 messages

  Scénario: US05 non passant - conversation supprimée
    Quand je supprime la conversation
    Et je relis la conversation
    Alors le statut est 404

  Scénario: US07 passant - service disponible
    Quand je demande "qu'est-ce qu'un bean ?"
    Alors le statut est 200

  Scénario: US07 non passant - quota dépassé
    Étant donné un quota IA épuisé
    Quand je demande "qu'est-ce qu'un bean ?"
    Alors le statut est 429
    Et aucun message n'est enregistré