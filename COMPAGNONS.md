# Compagnons de la guilde : comment ça marche

Code : `src/main/java/net/mcreator/lemopemod/compagnon/`. Aetheria est le premier compagnon ; les suivants réutilisent tout.

## Les pièces
- `Compagnon.java` : le socle. États (désactivé, actif, hors service, en voyage), attitudes, tâches, sac, armure, niveaux, sauvegarde, animations, répliques, téléportation discrète.
- `Cerveau.java` : l'IA « à notes » (utility AI). 4 fois par seconde elle choisit la cible (chaque créature reçoit une note : menace sur le maître, ce que le maître frappe, distance, vie restante…), puis note chaque action de 0 à 1 et fait la meilleure. Anti-coincement : saut, puis téléportation près du but ou du maître. Intention synchronisée (icône au-dessus de la tête).
- `Actions.java` : les actions du socle. Réflexes (`Esquiver` un creeper, `Reculer` cassée + auto-réparation), `Combattre` (prise à revers quand le maître est au contact), `Suivre` (sur le côté, un peu en retrait), `Garder`, `Deposer`, `Travailler` (métiers), `Eclairer` (torches, en fabrique avec charbon + bâton), `Apporter` (les blocs que le maître pose), `Ramasser`, `Flaner`, `Repos`.
- Attitudes : Prudente (garde du corps), Équilibrée (s'adapte au maître), Autonome (travaille seule), Tenir. Tâches : montrées au Ligavox (arbre, filon, champ, coffre).
- `client/IntentionRendu.java` : l'icône d'intention, à appeler à la fin du `render()` de chaque rendu de compagnon.
- `Metier.java` : bûcheron, mineur, fermier. Un nouveau métier = une classe de plus dans `Metier.TOUS`.
- `Memoire.java` : ce que le compagnon apprend en regardant son maître (nourri par `CompagnonEvenements.java`).
- `Ligavox.java`, `CompagnonModule.java`, `client/CompagnonMenu.java` : le collier, les messages réseau et le menu.

## Faire un nouveau compagnon
1. Une classe qui hérite de `Compagnon` et donne : `nom()`, `replique(cle)`, `objetRecrutement`, `objetReparation`, `vieDeBase`, `degatsDeBase`, et si besoin `aiderMaitre` (son pouvoir de soutien), `combat` (attaques spéciales), `nbTenues`/`nomTenue`, `objetArmure` + bonus.
   Profil : `agressivite()` (0 prudent, 1 DPS), `cadence()` (ticks entre deux coups), `attaqueADistance()`. Actions en plus : `ajouterActions(liste)` avec des `Cerveau.Action`.
2. Son enregistrement (comme `entity/AetheriaEntity.java`) et son rendu (comme `AetheriaRendu.java`).
3. Ses animations doivent avoir : `idle`, `walk`, `run`, `attack`, `garde`, `faction`, `veille` (+ `analyse`, `salut`, `sort`, `fente` si utilisées).

## Pistes pour la suite
- Monter vraiment une monture ou un dragon à côté du joueur (pour l'instant elle se replie dans le Ligavox pendant le voyage).
- Lier les niveaux au rang de guilde / d'aventurier.
- Fabriquer (atelier de cuisine, établi), métiers de carrier, cueilleur, pêcheur.
