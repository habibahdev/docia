# language: fr
Fonctionnalité: Indexation de la documentation

  Scénario: US08 passant - relancer sans doublon
    Étant donné des sources AsciiDoc lisibles
    Quand je lance l'import
    Et je lance l'import
    Alors la version est "READY" avec 1 chunk

  Scénario: US08 non passant - sources illisibles
    Étant donné des sources AsciiDoc illisibles
    Quand je lance l'import
    Alors la version est "FAILED" avec 0 chunk