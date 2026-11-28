# Historique des corrections

> Depuis la version 1.1.0, le mod est développé directement en code (plus de MCreator).
> Les lots 1 et 2 ci-dessous ont été reportés dans le code Java.

## Lot 1 : bugs graves

### 1. Chaque joueur a enfin ses propres valeurs
Ces 10 variables étaient « du monde » (partagées par tout le serveur). Elles sont maintenant « joueur, persistante » :
mana_necromancien, nv_tortue, afiliation_tortue, palier_prestige_tortue, procahin_palier_prestige_tortue,
spawn_necomancien, spawn_necomancien2, sacrifice_lance, timer_table_tortue_recompence, TickArmurePapillon.
- 79 fichiers de code utilisent maintenant les variables du joueur concerné (nouvelle « capability » PlayerVariables).
- Pour le commerce avec la tortue (Proceduretradetortue), c'est le joueur qui clique (« source ») qui est utilisé, pas la tortue.
- Les procédures de connexion / déconnexion (sauvegarde dans le NBT du joueur) sont gardées : elles récupèrent les anciennes valeurs des mondes déjà joués.
- Effet secondaire positif : les valeurs ne sont plus envoyées à tous les joueurs, seulement au joueur concerné.

### 2. Gros lag de la récompense de prestige tortue
« Procedurerecompencetributdestortue » tournait à chaque tick du monde et lançait un « attendre 500 ticks » NEUF à chaque tick
(jusqu'à 10 000 minuteurs en même temps). Elle tourne maintenant à chaque tick du joueur avec un simple compteur
(NBT « timer_prestige_tortue ») : après 500 ticks (25 secondes), le palier de prestige passe à vrai, comme avant.

### 3. GeckoLib obligatoire
GeckoLib est maintenant obligatoire dans mods.toml. Sans GeckoLib, Forge affiche maintenant un message clair au lieu de planter.

### Non touché (volontairement)
mob_accroupi, MoveX/Y/Z, et les deux variables du portail d'Arcanum Mortem (elles concernent le monde, pas un joueur).

## Lot 2

### Squelette avec bombe (crash)
« Procedureattaquemminisquelettebombe » tourne à chaque tick ET quand le mob est blessé. Tant qu'un joueur était proche,
elle relançait un nouveau compte à rebours à chaque tick : jusqu'à 10 explosions par squelette, et ils apparaissent par 4,
donc des explosions en chaîne. Maintenant le squelette est « amorcé » une seule fois (NBT « bombe_amorcee ») et n'explose qu'une fois.

### Alambic
- La soupe de pissenlit était impossible à faire : la recette demandait que la case 0 contienne en même temps
  deux objets différents (ET au lieu de OU). Corrigé.
- Avec un bol, l'alambic faisait du latex au lieu de la soupe, car la recette du latex était testée avant. L'ordre est inversé.

## Lot 3 : réputation de la Tribu des Tortues (refonte)
- 6 rangs : Ami des tortues (1 000), Allié (2 500), Gardien (5 000), Champion (10 000), Héros de la tribu (15 000), Élu de la Reine (20 000).
- La récompense de chaque rang est donnée **une seule fois**, automatiquement (message, son, particules). Avant, on pouvait la réclamer toutes les 25 secondes à l'infini.
- Commerce avec une tortue : +5 points. Offrandes à la tablette : mêmes valeurs qu'avant, mais toute la pile posée est offerte d'un coup.
- La tablette affiche le rang, les points et une barre de progression ; le bouton « mon rang » indique le prochain rang.
- Quitter la tribu remet toujours tout à zéro.
- Code : une seule classe `tortue/ReputationTortue.java`, plus de minuteur de prestige ni de fenêtres fermées/rouvertes.

## Lot 4 : crash de la fenêtre des récompenses tortue
- La fenêtre « ? » des récompenses lançait des dizaines de minuteurs (jusqu'à 35 secondes) qui continuaient après sa fermeture
  et écrivaient dans la fenêtre suivante : si cette case n'existait pas, le jeu plantait. Elle n'utilise plus aucun minuteur.
- Sécurité ajoutée partout (659 endroits) : si une procédure vise une case de fenêtre qui n'existe pas, elle ne fait plus planter le jeu.
