# Compagnons de la guilde : comment ça marche

Code : `src/main/java/net/mcreator/lemopemod/compagnon/`. Aetheria est le premier compagnon ; les suivants réutilisent tout.

## Les pièces
- `Compagnon.java` : le socle. États (désactivé, actif, hors service, en voyage), ordres, sac, niveaux, sauvegarde, animations, répliques.
- `IA.java` : le cerveau, un petit « but » par comportement : `Menace` (choix des cibles), `Chasse`, `Reculer` (se replie blessé), `Poste`, `Ramasser`, `Deposer` (vide le sac dans un coffre), `Travail` (métiers de blocs).
- `Metier.java` : bûcheron, mineur, fermier. Un nouveau métier = une classe de plus dans `Metier.TOUS`.
- `Memoire.java` : ce que le compagnon apprend en regardant son maître (nourri par `CompagnonEvenements.java`).
- `Ligavox.java`, `CompagnonModule.java`, `client/CompagnonMenu.java` : le collier, les messages réseau et le menu.

## Faire un nouveau compagnon
1. Une classe qui hérite de `Compagnon` et donne : `nom()`, `replique(cle)`, `objetRecrutement`, `objetReparation`, `vieDeBase`, `degatsDeBase`, et si besoin `aiderMaitre` (son pouvoir de soutien), `combat` (attaques spéciales), `nbTenues`/`nomTenue`.
2. Son enregistrement (comme `entity/AetheriaEntity.java`) et son rendu (comme `AetheriaRendu.java`).
3. Ses animations doivent avoir : `idle`, `walk`, `run`, `attack`, `garde`, `faction`, `veille` (+ `analyse`, `salut`, `sort`, `fente` si utilisées).

## Pistes pour la suite
- Monter vraiment une monture ou un dragon à côté du joueur (pour l'instant elle se replie dans le Ligavox pendant le voyage).
- Lier les niveaux au rang de guilde / d'aventurier.
- Fabriquer (atelier de cuisine, établi), métiers de carrier, cueilleur, pêcheur.
