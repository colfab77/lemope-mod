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

## Refonte des écrans et du HUD

### Une base commune pour tous les écrans
- Nouveau dossier `ui/` : `LemopeMenu` (logique d'une fenêtre), `LemopeUiNetwork` (un seul message réseau « bouton cliqué »),
  et côté joueur `LemopeScreen`, `LemopeButton`, `LemopeUI` (dessin) et `Theme` (couleurs de chaque univers).
- Chaque fenêtre ne contient plus que ses cases et ses boutons (avant : 400 à 1 100 lignes copiées par MCreator dans chacune).
- Les boutons ne s'exécutent plus que sur le serveur (avant : deux fois, une fois chez le joueur et une fois sur le serveur).
- Le maj + clic respecte les cases interdites ; une fenêtre liée à un bloc ou à une créature se ferme si on s'éloigne.
- Les objets posés dans une fenêtre sans inventaire propre sont rendus au joueur à la fermeture.
- Les fenêtres sont dessinées par le code (plus d'images de fond grises) : Nécromancie en os et lueur verte,
  Tortues en sable, jade et or, Alchimie en cuivre, Vide en ciel étoilé.

### Écrans
- **Alambic** : ingrédients à gauche, résultats à droite, bouton « Distiller » grisé tant qu'il n'y a pas de feu dessous.
- **Pierre du vide T1** : bouton rouge « Détruire » ; l'objet est rendu si on ferme sans détruire. **T2** : le vide avale tout, comme avant.
- **Autel / bâton du nécromancien** : « Grimoire du Bâton », sort du clic droit à gauche, sort du maj + clic à droite, bâton au centre.
- **Coffre d'invocation** : 18 cases alignées et centrées.
- **Commerce de l'Empereur des Squelettes** : réécrit. 3 onglets (Grimoires, Armures, Armes et trésors), on clique une offre
  et le prix est pris dans l'inventaire. Mêmes prix qu'avant. Corrigé au passage : 4 échanges de la page 1 étaient inutilisables
  (cases manquantes), la robe de la page 2 donnait un livre de char, des objets fantômes pouvaient apparaître chez le joueur,
  et les 3 procédures de 2 500 lignes qui tournaient à chaque tick sont supprimées.
- **Guide, chapitre Nécromancie** : les pages de l'Empereur montrent maintenant tout son catalogue, objet par objet avec
  son prix exact (grimoires, 4 armures, armes et trésors, change des pièces). L'ancien texte « contre livre vierge et sang » était faux.
- **Table diplomatique** : rang, points et barre dorée vers le rang suivant ; valeur de l'offrande affichée avant d'offrir ;
  « quitter la tribu » demande une confirmation. L'écran « pas encore membre » explique la tribu.
- **Récompenses de la tribu** : 6 cartes de rang (atteint, actuel, verrouillé) et la valeur des offrandes.

### HUD
- Un seul HUD nécromancien (remplace 2 overlays et 56 procédures) : à droite de la barre d'objets, mana exact (ex. 620/800)
  avec barre continue, les 2 sorts du bâton, les pièces d'armure squelettique portées, l'amulette de mana.
- Le compteur de la dague de sacrifice s'affiche sous le viseur.

## Lot 5 : réputation au combat
- Tuer une tortue (membre de la tribu) : -50 points de réputation.
- Tuer un Tribulon ou un Glacies : +10 points (seulement si on fait partie de la tribu).

## Système de quêtes avec PNJ
- **Accroupi + clic droit** sur un PNJ : boîte de dialogue façon RPG (portrait du mob, texte qui s'écrit, contrat de quête avec objectifs et récompenses, boutons Accepter / Rendre). Le clic droit normal ouvre toujours le commerce.
- **Touche J** : journal de quêtes (en cours / finies, barres de progression, récompenses, abandon).
- Couleurs selon l'univers : jade et or pour les tortues, os et lueur verte pour la nécromancie.
- Objectifs : tuer des mobs, apporter des objets, parler à un PNJ. Récompenses : objets, XP, réputation tortue.
- Quêtes en fichiers JSON (`data/lemopemodv2/quetes/`), et on peut ajouter les siennes dans `config/lemope_quetes/` sans recompiler. Mode d'emploi : `QUETES.md`.
- Premières chaînes : « La Tribu de Jade » (4 quêtes jusqu'à la Reine et les Glacies), la tortue marchande (répétable), et « L'Empereur des Squelettes » (3 quêtes jusqu'à l'amulette de mana).

## Lot 6 : l'Empereur des Squelettes marchand
- Il commerce avec tout le monde tant qu'on ne l'attaque pas.
- Avant, n'importe quel dégât (chute, flèche d'un squelette, zombie...) le transformait en boss. Maintenant, seul un joueur qui le frappe le met en colère.
- Le joueur qui l'a frappé : l'Empereur devient le boss et le vise, avec un cri, des flammes d'âmes et de la fumée. Ensuite, il refuse de commercer avec ce joueur pendant 3 jours de jeu.

## Nouveaux modèles de blocs
- **Alambic** : foyer en bois cerclé avec braises à l'avant, chaudière en cuivre martelé, dôme, col de cygne qui descend dans un récipient d'ambre, petite fiole à l'arrière.
- **Autel du nécromancien** : socle et table en pierre violette, frise de runes vertes, colonne de vertèbres, crâne aux yeux verts, 4 bougies à flamme verte.
- **Tablette ancienne des tortues sur support** : socle en grès, pied et chapiteau de jade cerclés d'or, tablette inclinée gravée d'une tortue dorée.
- Textures dans `textures/blocks/lemope_meubles/`, scripts de fabrication dans `outils/modeles_meubles/`.

## Lot 7 : squelette bombe
- La bombe explose de nouveau (avec son effet visuel) même si on tue le squelette pendant son compte à rebours.

## Retours du test (nécromancie)

- **Autel du nécromancien** : retour à l'ancien modèle et à l'ancienne texture, plus raccord avec les objets.
- **Couleurs nécromancie** : écrans du bâton, de l'ossuaire, du commerce de l'Empereur et HUD en noir, or et rouge sang,
  comme l'amulette de mana.
- **Mana** : la réserve affichée est maintenant la vraie. 800 de base, 1250 avec une armure de nécromancien complète,
  +250 avec l'amulette dans l'inventaire (elle augmente enfin la réserve, comme le dit le livre). Recharge : 1 par tick,
  3 avec l'armure, l'amulette ajoute 1 ou 2, accroupi +1. La bouteille ne dépasse plus la réserve. Le calcul tourne
  côté serveur seulement et n'envoie la valeur au client que quand elle change.
- **HUD** : l'amulette a sa propre case à droite de l'armure, elle ne chevauche plus le chiffre du mana.
- **Tablette des tortues** : le support seul et la tablette seule (l'objet) reprennent exactement les pièces du support
  assemblé (même socle de grès et jade, même tablette gravée). Corrigé aussi : certains côtés de la tablette assemblée
  avaient des coordonnées de texture hors limites, d'où un rendu bizarre.

## Portail d'Arcanum Mortem (cadre en blocs d'ortie)
- Chaque joueur a son propre compteur (avant : un seul compteur pour tout le serveur, que les mobs faisaient aussi avancer).
- Il faut rester 3 secondes dans le portail ; à l'arrivée il faut en sortir avant de pouvoir le reprendre (plus d'aller-retour en boucle).
- On revient à l'endroit d'où on est parti, au lieu du point d'apparition du monde.
- Un portail de retour est posé à l'arrivée s'il n'y en a pas déjà un tout près (avant : un seul pour tout le monde, une seule fois).

## Invocations plus malignes, carrosse et boss

### Commander ses invocations (accroupi + clic droit, main vide)
- **Squelette fermier** : fixe sa zone de travail là où il se trouve (12 × 12 blocs). Il récolte les cultures mûres,
  replante aussitôt, sème la terre labourée vide, laboure l'herbe et la terre près de l'eau, et range la récolte
  dans un coffre posé dans sa zone (sinon il la laisse par terre). S'il s'éloigne, il revient.
- **Squelettes soldats (I, II, III) et loups** : 3 modes, dans l'ordre :
  - *Escorte* : suit son maître et le protège (comme avant) ;
  - *Défense* : garde l'endroit où on l'a mis, chasse les monstres qui approchent, puis revient à son poste ;
  - *Attaque* : chasse tous les monstres autour de son maître.
  Ils n'attaquent jamais les autres invocations, ni les creepers, et ne poursuivent plus un ennemi trop loin.
- **Dragon compagnon** : 4 modes d'attaque : *Équilibré* (morsure + souffle), *Corps à corps*, *Souffle à distance*, *Passif*.
- Seul le maître peut changer le mode. Le mode est gardé à la sauvegarde.

### Apparition des invocations
- Elles sortent de terre devant le joueur (plus dans ses pieds) et lui sont liées tout de suite.

### Carrosse
- Clic droit à l'**arrière** du carrosse : ouvre son coffre (27 cases, sauvegardé). Clic ailleurs : on monte, comme avant.
- Si le carrosse est détruit, son contenu tombe par terre.

### Boss (fichier `LemopeBossIA`, en plus de leurs attaques spéciales)
- **Menace** : le boss frappe celui qui lui fait le plus mal. Une invocation peut donc tanker pour le joueur.
- **Territoire** : sans ennemi, il rentre chez lui et se soigne. On ne peut plus l'attirer loin pour tricher.
- **Anti-perchoir** : s'il est bloqué loin de sa cible pendant 6 secondes, il bondit jusqu'à elle (sauf boss volants).
- **Furie** à 25 % de vie : plus rapide, régénère un peu, message à l'écran.

### Roue des sorts du bâton nécromancien
- Le clic droit du bâton a **4 emplacements de sort**. **Maintenir R** (bâton en main) ouvre une roue de sélection :
  on vise un sort à la souris (haut, droite, bas, gauche) et on relâche R (ou on clique).
- Pour remplir un emplacement : le choisir dans la roue, puis lier un livre dans la case « clic droit » de l'autel, comme avant.
- Le maj + clic droit garde son sort fixe (sort rapide, sans ouvrir la roue) : on a donc 5 sorts sous la main.
- La roue est gardée même après la mort.

### Autel et sorts lancés
- Les sorts lancés à distance ne montrent plus un livre volant : c'est un orbe d'âme rouge sang et or, avec deux runes qui tournent autour.

## Tribu des Tortues : comportement revu
- Les gardes hostiles et la tortue géante n'attaquent plus d'eux-mêmes les **membres de la tribu**. Ils visent d'abord les Tribulons.
- Une tortue paisible ne devient hostile que si un être vivant (joueur, monstre) la frappe. Une chute, un cactus ou un Tribulon ne la change plus : elle se défend normalement.
- Elle garde sa vie et son nom en changeant, vise son agresseur et **appelle à l'aide** les tortues à 12 blocs autour.
- Plus de contagion : avant, une tortue paisible à 2 blocs d'un garde hostile devenait hostile, et tout le village finissait par l'être.
- **La Reine** passe en tenue de guerre seulement si on l'attaque. Elle garde sa vie (avant : vie remise au max) et appelle 2 gardes. Ensuite, elle appelle un garde toutes les 20 s au plus, seulement pendant le combat, avec 6 gardes au maximum autour d'elle. Avant : un garde toutes les ~65 s, pour toujours, sans limite.
- **Retour au calme** : une tortue fâchée par un coup redevient paisible après 1 minute sans cible.
- Le marchand apparaît seul ou à deux, comme une créature paisible, sur l'herbe (avant : par 4, comme un monstre).
- Les villages tortues sont 3 fois plus fréquents.

## Monde (Arcanum Mortem)
- Le village Flake et le Roi Flake apparaissent dans la neige (Froid Hiver), plus dans le Sanctuaire Verdoyant.
- L'Empereur, la Reine squelette et le Dragon squelette n'apparaissent plus au hasard dans la nature, seulement dans leurs arènes.
- Des papillons volent maintenant dans la forêt de cerisiers, la forêt de bambous et le Royaume du Dieu-Dragon, qui étaient vides.

## Quêtes : retours du premier test
- Marque dorée au-dessus des PNJ : « ! » quête à prendre, « ? » quête à rendre ou PNJ à qui parler.
- Une quête répétable ne revient plus tout de suite : il faut attendre un jour de jeu. Le PNJ ne repropose plus la même quête juste après qu'on l'a rendue.
- Chaque PNJ a ses quêtes : le Guerrier Tortue (la Tribu de Jade), le Guerrier vétéran (épreuve, puis ronde quotidienne contre les Tribulons), la Tortue Géante (l'histoire du monde), le Squelette pacifié (retrouver son nom auprès de l'Empereur).

## Monde : retours de test
- Arcanum Mortem : la carte des biomes est refaite. Chaque biome a sa propre place (froid, chaud, humide, sec, montagne, étrange), au lieu de grandes bandes alignées.
- Le Géant squelette n'apparaît plus au hasard (seulement dans son arène). Le T-Rex est 4 fois plus rare.
- Les arènes de boss (Géant, Empereur, Reine squelette, Dragon) sont 3 fois plus fréquentes.
- **Pierre de passage** refaite : elle ouvre un passage de 1 x 2 sur 9 blocs (devant, en haut ou en bas selon le regard) et remet **exactement les mêmes blocs** après 10 secondes. Elle ne touche plus à l'air, l'eau, la bedrock ni aux coffres. Avant : l'air et la bedrock étaient aussi remplacés, et tout redevenait de la pierre.
- **Pierre de téléportation** corrigée : Maj + clic droit retient la position, clic droit y ramène. Avant : un passage éclair en (0, 1, 0), et on pouvait changer de dimension. Elle refuse maintenant de traverser les dimensions.

## Tortues : retours du test
- **Récompenses de rang** : si un rang a été atteint sans recevoir sa récompense (ex. 20K à 64K points), elle est donnée
  automatiquement dans les 5 secondes, et aussi en appuyant sur « Mon rang ».
- **Tribulons et Glacies** : les tuer donne bien +10 réputation, avec un message (avant le gain était silencieux).
- **Reine tortue** : elle ne passe en tenue de guerre que si un joueur l'attaque. Si un monstre la frappe, elle reste
  calme et appelle un garde contre lui.
- **Coup de poing** : frapper une tortue à mains nues (coup léger) ne la fâche plus, elle proteste seulement.
  Avec une arme, elle se fâche et le membre de la tribu perd 25 points de réputation.

## Retours du test (2)

- **Couleurs nécromancie** : reprises pixel pour pixel de l'amulette de mana, des livres et du sang de terre :
  or #CCAA00 (et #7F6A00 en ombre), rouge sang #490000 / #270000, noir, texte couleur os. Barre de mana rouge sang.
- **Autel / bâton** : en fermant l'autel, le bâton revient tout seul dans la case d'où il venait (ou dans la main),
  au lieu de rester dans l'autel.

## Nouveau Dragon Squelette Royal (à comparer)
- Nouvelle créature « Dragon Squelette Royal » (œuf dans l'onglet squelettes) : modèle GeckoLib plus détaillé, couronne d'or, cornes, armure rituelle, étendards, ailes déchirées, cœur d'âmes qui brille.
- Animations : repos (ailes repliées), marche, vol, attaque, souffle, mort de 3 secondes.
- Il se bat exactement comme l'ancien dragon (même vie, mêmes attaques, même musique). L'ancien dragon ne change pas.
- Outils pour le refaire : `outils/dragon_royal/`.

## Quêtes : deuxième retour de test
- Chaque PNJ garde SA quête : on la rend au même PNJ (pas à n'importe quel marchand de la même espèce), et les autres marchands proposent leurs propres quêtes au lieu de dire « tu as déjà une quête ». Il n'y a aucune limite au nombre de quêtes.
- Boussole de quête au-dessus de la barre d'objets : flèche, nom du PNJ et distance. On choisit la quête suivie en cliquant dessus dans le journal (J).
- Si le PNJ qui a donné la quête meurt, la quête est retirée (message dans le chat).
- 15 quêtes tortues au lieu de 7, adaptées au Sanctuaire verdoyant : plus de noyés ni de zombies, mais Chompchomps, Arachnobulbes, Igrogne, Beezdardar, laine de mouton verdoyant, menthe, mandragore, salade, fleurs avalvivantes, hibiscus.

## Ton propre Dragon Royal (monture)
- Le Dragon Squelette (ancien et royal) laisse un « Œuf de Dragon Squelette Royal ». Posé au sol, il éclot : le dragon est à toi et ne disparaît jamais.
- Il grandit en 1 h de jeu, plus vite si on le nourrit (os, chair putride, bloc d'os).
- Accroupi + clic droit : il te suit, reste ici ou se promène. Il défend son maître et crache un souffle d'âmes (ne brûle pas les blocs).
- À 50 % de croissance : selle, puis on le chevauche. Espace = décoller/monter, Ctrl = descendre, R = souffle.
- Pages ajoutées dans le guide (Nécromancie).

## Sorts et invocations : 2e retour de test

### Autel du nécromancien refait pour la roue
- 4 cases en croix = les 4 emplacements de la roue (haut, droite, bas, gauche, comme en jeu), plus 1 case « sort rapide » (maj + clic droit).
- **Le bâton ne se pose plus dans l'autel** : les sorts sont liés au joueur. Plus de risque de perdre le bâton.
- Une case vide garde le sort déjà lié. Les livres sont rendus à la fermeture. Le sort actif de la roue est affiché.

### Soldats
- Le mode s'affiche au-dessus de la tête (ex. « Mini squelette [Défense] »). Accroupi + clic droit main vide **ou bâton en main**.
- En Défense, le poste de garde est marqué au sol par une petite flamme d'âme.

### Squelette fermier
- Le sort pose un **totem** (un crâne) : le fermier cultive autour (12 × 12 blocs). Casser le crâne libère le fermier de son champ.
- **3 fermiers au plus** par joueur (le sort est remboursé au-delà). Il ne disparaît plus, même en paisible.
- **Clic droit = son sac** (27 cases) : mets-y des graines (il ne sème plus de blé gratuit) et de la poudre d'os (il s'en sert sur les pousses).
- Il range la récolte dans un coffre du champ (ou dans son sac), reprend des graines dans le coffre quand il n'en a plus, et ramasse ce qui traîne par terre.
- Accroupi + clic droit : déplace le totem et le champ là où il est.

### Sorts de zone
- Zone de dégâts, emprisonnement et armée d'os : l'ancien modèle au sol est remplacé par un **cercle runique lumineux** qui s'ouvre, tourne en deux couches et respire (rouge et or, violet, turquoise). Une seule image : aucun lag.

## Tortues : colère « façon étoiles » et commerce
- **Plus de transformation** : une tortue frappée n'est plus remplacée par une autre créature hostile (c'est ce qui
  la faisait poursuivre le joueur sans fin et empêchait la réputation et le calme de marcher).
- **Colère progressive** (marchands, guerriers, Reine, toutes les tortues) : un coup de 1 dégât ou moins (poing) compte 1 et
  ne blesse pas, un coup d'arme compte 2. À 5 en moins de 10 secondes, la tortue et ses voisines contre-attaquent ; la Reine
  sonne du cor et appelle 2 gardes (4 au plus).
- **Calme** : 10 secondes sans frapper et tout le monde se calme, les gardes appelés repartent. Mais la tribu se méfie
  (méfiance 1 à 3, baisse de 1 toutes les 10 minutes) : il faut moins de coups pour la fâcher, chaque prix coûte
  1 pièce de plus par niveau, et la réputation gagnée baisse de 25 % par niveau. Chaque colère coûte 25 points.
- **Commerce** : clic droit sur un marchand tortue (main vide) ouvre son marché (sushis, saké, graines, fleurs, objets de la mer...),
  payé en pièces tortue. Pièce en main : l'ancien panier surprise. Clic droit sur la Reine : le marché, ses trésors
  (pierre de téléportation, pierre de respiration, trident, cœur de la mer, statues, élixir...) payés en pièces de la Reine
  (rang « Allié » requis), et un bureau de change.
- **Pièces** : leur description explique à quoi elles servent.
- **Récompenses** : le rang maximum s'affiche « rang maximum ! » en or, les rangs passés « obtenu », le rang actuel en vert.

## Géant d'Os et Reine des Squelettes refaits
- Nouveaux modèles, textures (avec lueur) et animations, faits par `outils/boss_squelettes/fabriquer.py`.
  Les anciens modèles restent dans le dossier `geo/` pour comparer.
- Géant d'Os (plus grand, massue d'os, barils de poudre sur le dos) : Écrasement (bande au sol), Balayage (arc devant lui),
  Séisme (onde à sauter), Barils de poudre (cercles au sol), Kamikazes en phase 2 (3 au maximum).
- Reine (3 blocs de haut, collerette d'or, glaive) : Danse des lames (ligne rouge puis elle fonce), Valse macabre
  (cercle rouge autour d'elle), Sentence de la Reine (cercles sous les joueurs), Crocs royaux, Garde d'honneur en phase 2 (2 au maximum).
- La Reine n'invoque plus un squelette à chaque coup reçu et ne fuit plus à 10 PV.

## Dragon : nouveau modèle partout, vrai combat de boss, monture améliorée
- L'ancien modèle de dragon est remplacé partout (boss et petit dragon invoqué). Easter egg : nommez le boss « Ancien » avec une étiquette pour revoir l'ancien.
- Le boss Dragon Squelette a son propre combat : il vole, tourne au-dessus du joueur, crache son souffle, plonge en piqué (le sol explose), se cache dans les nuages puis s'abat (une ombre d'âmes prévient), attrape le joueur pour le lâcher de haut, atterrit en écrasant le sol, mord et fouette de la queue. Il n'appelle plus de petits dragons.
- Monture : taille du boss une fois adulte, croissance en 4 h, Espace pour sauter puis voler, clic gauche morsure, clic droit souffle.
- Ordres : accroupi + clic droit (au sol, en vol, immobile, libre) ; bâton (passif, défense, monstres, agressif).
- Le dragon reste à son maître ; s'il meurt, son âme tombe dans un œuf qui le fait renaître.

## Quêtes : les compagnons comptent
- Dans les quêtes « vaincre », les mobs tués par tes compagnons, tes montures (ou un mob tué pendant que tu chevauches), tes invocations de nécromancie et leurs projectiles comptent pour toi.

## Pierres et dimension : 3e retours de test
- **Biomes d'Arcanum Mortem** environ 4 fois plus grands. Attention : Minecraft enregistre la génération d'une dimension dans le monde lors de sa création. Il faut **un nouveau monde** pour voir la nouvelle carte des biomes.
- **Pierre de passage** : clic droit pour l'activer 15 s (ou la couper). Tant qu'elle est en main, les blocs devant ton regard deviennent traversables : on avance, monte ou descend en continu, sans cliquer en boucle. Le sol sous tes pieds n'est pas creusé quand tu regardes devant toi. Les blocs reviennent à l'identique 6 s après ton passage.
- **Pierre de protection** refaite : une coque (sol, murs, plafond) se forme autour de toi pendant 12 s, se fissure, puis disparaît, plus Résistance II. Elle ne remplace que l'air et les herbes, jamais le terrain. Avant, le terrain était écrasé et le sol devenait de la pierre. Recharge : 1 minute.
- **Pierre du temps** : ouvre un cadran avec l'heure exacte et le jour, 8 moments de la journée, ± 1 h et ± 10 min. Elle marche aussi dans Arcanum Mortem (avant, rien ne s'y passait). Avant, cliquer sur un bloc avançait le temps 2 fois, et le compteur de jours repartait à zéro.
- **Pierre de téléportation** : elle voyage maintenant **d'un monde à l'autre**. Maj + clic droit retient l'endroit, clic droit t'y ramène. Maj + clic droit en regardant le ciel te ramène au **lieu de ta dernière mort**. La Reine tortue l'offre une fois aux membres de rang Gardien (5 000 points) ou plus.

## Sorts et invocations : 3e retour de test
- **Touche R réparée** : elle était partagée avec le souffle du dragon, et Minecraft ne la donnait qu'au dragon. Maintenant, bâton en main (hors monture), R ouvre la roue ; sur le dragon, R reste le souffle.
- **Un seul sort actif** : le maj + clic droit n'est plus un sort à part. Clic droit et maj + clic droit lancent le sort choisi dans la roue.
  L'autel n'a plus que les 4 cases de la roue, et n'accepte que des livres de sort (maj + clic sur le bâton ne le met plus dans une case de sort ; le bâton n'est pas nécessaire).
  Le HUD montre le sort actif et 4 petits points pour les emplacements de la roue (« R »), au lieu de « clic / maj ».
- **Squelette fermier** :
  - il ne disparaît plus au bout de 30 secondes (un vieux minuteur de l'époque MCreator le supprimait) ;
  - totem plus visible : un pilier d'os surmonté d'un crâne ;
  - champ plus petit (9 × 9) et travail plus rapide (il cherche du travail 2,5 fois plus souvent, marche plus vite, travaille de plus loin) ;
  - sac de **5 cases** (comme un entonnoir) ;
  - s'il est renvoyé ou disparaît, il lâche son sac et son totem s'éteint ;
  - il trouve le coffre dans son champ ou juste au bord (1 bloc de plus).

## Pierres et dimension : 3e retours de test
- **Biomes d'Arcanum Mortem** environ 4 fois plus grands. Attention : Minecraft enregistre la génération d'une dimension dans le monde lors de sa création. Il faut **un nouveau monde** pour voir la nouvelle carte des biomes.
- **Pierre de passage** : clic droit pour l'activer 15 s (ou la couper). Tant qu'elle est en main, les blocs devant ton regard deviennent traversables : on avance, monte ou descend en continu, sans cliquer en boucle. Le sol sous tes pieds n'est pas creusé quand tu regardes devant toi. Les blocs reviennent à l'identique 6 s après ton passage.
- **Pierre de protection** refaite : une coque (sol, murs, plafond) se forme autour de toi pendant 12 s, se fissure, puis disparaît, plus Résistance II. Elle ne remplace que l'air et les herbes, jamais le terrain. Avant, le terrain était écrasé et le sol devenait de la pierre. Recharge : 1 minute.
- **Pierre du temps** : ouvre un cadran avec l'heure exacte et le jour, 8 moments de la journée, ± 1 h et ± 10 min. Elle marche aussi dans Arcanum Mortem (avant, rien ne s'y passait). Avant, cliquer sur un bloc avançait le temps 2 fois, et le compteur de jours repartait à zéro.
- **Pierre de téléportation** : elle voyage maintenant **d'un monde à l'autre**. Maj + clic droit retient l'endroit, clic droit t'y ramène. Maj + clic droit en regardant le ciel te ramène au **lieu de ta dernière mort**. La Reine tortue l'offre une fois aux membres de rang Gardien (5 000 points) ou plus.

## Dragon : nouveau modèle partout, vrai combat de boss, monture améliorée
- L'ancien modèle de dragon est remplacé partout (boss et petit dragon invoqué). Easter egg : nommez le boss « Ancien » avec une étiquette pour revoir l'ancien.
- Le boss Dragon Squelette a son propre combat : il vole, tourne au-dessus du joueur, crache son souffle, plonge en piqué (le sol explose), se cache dans les nuages puis s'abat (une ombre d'âmes prévient), attrape le joueur pour le lâcher de haut, atterrit en écrasant le sol, mord et fouette de la queue. Il n'appelle plus de petits dragons.
- Monture : taille du boss une fois adulte, croissance en 4 h, Espace pour sauter puis voler, clic gauche morsure, clic droit souffle.
- Ordres : accroupi + clic droit (au sol, en vol, immobile, libre) ; bâton (passif, défense, monstres, agressif).
- Le dragon reste à son maître ; s'il meurt, son âme tombe dans un œuf qui le fait renaître.

## Biomes peuplés
- Forêt de bambous : pandas et lapins. Forêt de cerisiers : renards, lapins et abeilles. Royaume du Dieu-Dragon : perroquets, pandas et renards. Lacs volcaniques : cubes de magma. Dunes sans fin : zombies du désert et lapins.

## Dragon : corrections après les tests

- **Vrai boss** : le Dragon Squelette (œuf d'apparition rouge « BOSS ») est maintenant 1,7 fois plus grand qu'un dragon apprivoisé adulte, avec des os jaunis et des âmes rouges. Plus de confusion avec ton dragon. Il n'attaque pas les joueurs en créatif : teste-le en survie.
- **Bâton du Dompteur** (2 os + 1 diamant, en diagonale) : clic droit dans le vide ou sur ton dragon ouvre son menu, même s'il vole loin. Déplacement, combat et « Viens ici ! ».
- **Mode sol / mode vol** quand tu le montes : au sol il marche (comme dans l'eau). Espace le fait sauter ; garde Espace appuyé et il s'envole. Ctrl le fait descendre, il se pose et remarche.
- Il a l'animation de vol quand il te suit en volant.
- Il ne se téléporte vers toi qu'à plus de 48 blocs, et s'arrête plus loin de toi.
- En mode « rester ici », il se couche.
- **Friandises** : Biscuit d'os (5 min de croissance), Bonbon d'âme (20 min), Festin royal (1 h).

## Fermier et soldats : 4e retour de test
### Squelette fermier refait
- Le vrai problème : il ne bêchait que près de l'eau, donc sans eau il n'y avait jamais de terre où semer. Maintenant il bêche tout son champ.
- Il travaille **rang par rang, en zigzag, comme une imprimante**, et dans cet ordre :
  1. récolter ce qui est mûr et replanter aussitôt la même culture (une graine est prise dans la récolte) ;
  2. arracher herbes et fleurs, puis bêcher la terre et l'herbe ;
  3. semer les graines de son sac (ou du coffre du champ quand il n'en a plus) ;
  4. faire pousser ce qui n'est pas mûr : poudre d'os s'il en a, sinon il **arrose** (la terre reste humide, la plante pousse plus vite, petites gouttes d'eau).
- Il ne s'arrête jamais : quand tout est fait, il fait sa ronde dans le champ et repasse.
- Graines dans son sac ; récolte dans le coffre du champ, sinon dans son sac, sinon par terre.

### Soldats (Mini Squelettes I, II, III et loups) : menu des ordres
- **Accroupi + clic droit** sur un soldat (avec n'importe quoi en main) ouvre un **menu d'ordres** façon ARK : nom, vie, et 5 boutons.
  L'ordre actuel est encadré d'or, l'explication s'affiche en survolant un bouton.
  - **Escorte** : te suit et tue tout monstre qui t'attaque ou te vise.
  - **Défense** : garde l'endroit où il est (flamme bleue au sol), chasse les monstres qui approchent, puis revient.
  - **Attaque** : chasse tous les monstres dans un rayon de 18 blocs autour de toi.
  - **Reste ici** : ne bouge plus du tout, frappe seulement ce qui arrive à son contact.
  - **Passif** : te suit sans jamais attaquer.

## Gardes tortues et boussole des arènes
- **Gardes tortues** : une tortue (garde à lance compris) ne frappe plus jamais un membre de la tribu qui ne l'a pas provoquée. Si tu la frappes, la colère marche comme avant.
- **Boussole des arènes** : la Reine la vend dans « Trésors de la Reine » pour 3 pièces de la Reine. Clic droit : la plus proche arène connue de chaque boss (Empereur, Reine squelette, Géant, Dragon), avec la distance, la direction et une traînée de flammes vers celle suivie. Maj + clic droit change l'arène suivie. Les arènes sont retenues au moment où le monde les crée : il faut explorer des zones nouvelles (ou un nouveau monde) pour qu'elles apparaissent.
- **Valse macabre** : pas de changement. Les petites zones sont normales (le bruit du terrain touche juste le biome), il existe aussi de très grandes zones.

## Gardes tortues : plus d'attaque gratuite
- Les gardes tortues (et le Géant, la Reine en robe) n'attaquent plus **aucun joueur** sans provocation, même s'il n'est pas encore membre de la tribu. Rejoindre la tribu devient plus simple. Si tu frappes une tortue, la colère marche comme avant.

## Nouveaux modèles : Empereur, T-Rex, papillons géants, Reine des Tortues
Fabriqués par `outils/modeles_v3/fabriquer.py` (même boîte à outils que le Dragon, le Géant et la Reine). Les anciens modèles restent dans le dépôt pour comparer.
- **Empereur des Squelettes** (boss et marchand) : roi-mage qui flotte, robe noire et pourpre en lambeaux, haut col, couronne à pointes,
  sceptre à crâne et orbe, grimoire enchaîné, lueur violette. Chaque attaque a son animation : Sentence (sceptre levé),
  Lances d'os (sceptre pointé), Garde royale (bras ouverts), Royaume des morts (il s'élève, bras en croix). Les attaques ne changent pas.
- **T-Rex Squelettique** : os fossilisés, cœur de nécrose vert, gros crâne à double rangée de crocs, épines dorsales, chaînes brisées,
  lances plantées. Animations de rugissement et de charge jouées avec ses attaques, morsure, chute sur le côté à la mort.
- **Papillons géants** : chaque espèce a sa forme et son caractère (avant : 4 couleurs du même modèle).
  - Bleu, **Morpho de givre** : le plus rapide, 120 PV. Monté : aura de givre (monstres ralentis), pas de dégâts de chute. Frappé : gèle l'attaquant.
  - Vert, **Luna des prairies** : ailes à longues queues, 150 PV. Monté : régénération, fait fleurir le sol. Frappé : se soigne.
  - Violet, **Paon arcanique** : grands yeux de paon lumineux, 130 PV. Monté : vision de nuit, chute lente, monstres visibles à travers les murs. Frappé : peut se téléporter.
  - Noir, **Sphinx de la nuit** : ailes déchirées à bandes de braise, crâne sur le dos, 220 PV, armure 8, dégâts 8. Monté : force et résistance. Frappé : empoisonne.
  - Sur la monture, **touche R** = pouvoir de l'espèce (recharge 15 s) : Rafale de givre, Pollen de vie, Ruée arcanique, Nuée de cendres.
  - Le boss devient la **Reine des ailes** (monarque géant à runes d'or). Code : `papillon/PapillonPouvoirs.java`.
- **Reine des Tortues** (avec et sans robe) : passe en GeckoLib, grande carapace à écailles de jade, couronne à perles, sceptre à orbe de jade,
  robe de cérémonie jade et or. Plus grande (2 blocs). Accroupie, elle rentre la tête ; à sa mort elle se replie.
- **Bonus, plus jolis** : l'**Igrogne** devient un vrai tigre à dents de sabre (rayures, crinière de pics sur le dos, bond toutes griffes dehors),
  le **Beezdardar** une abeille géante (yeux rouges lumineux, 4 ailes qui vibrent, dard qui pique par-dessous),
  le **Mouton verdoyant** porte une toison de mousse fleurie et des cornes de bois (il broute ; tondu, il ne garde qu'un duvet de mousse).

## V2 fidèles : Empereur, Reine tortue, Igrogne, Beezdardar, Mouton verdoyant
Retour du joueur : les nouveaux designs s'éloignaient trop de ses modèles. On repart donc de **ses** modèles (mêmes cubes,
mêmes couleurs, mêmes noms d'os, ses animations gardées) et on les améliore seulement. Outil : `outils/modeles_v3/v2.py`
(+ `fidele.py`). Les anciens modèles Java de la Reine tortue et du Mouton sont gardés dans `outils/modeles_v3/anciens/`.
- Texture redessinée 2 à 4 fois plus fine à partir de la sienne : ombres douces, contours entre les couleurs, petit grain.
- **Empereur** : couronne d'or à pointes et trois rubis, yeux, rubis et bagues lumineux, côtes en relief, phalanges.
  Ses animations (repos, marche, attaque, invocation) sont gardées ; ajout de Sentence, Lances d'os, Garde royale,
  Royaume des morts et mort pour les attaques du boss.
- **Reine tortue** (avec et sans robe) : carapace bombée à écailles, bord écaillé, petite queue, bague d'or et rubis sur le marteau,
  gemmes de la couronne lumineuses. Passe en GeckoLib avec de vraies animations (repos, marche, course, coup de sceptre,
  cachée, nage, chute sur la carapace à la mort). Taille d'origine (hitbox 0,6 × 1,2).
- **Igrogne** : griffes, crocs, moustaches, yeux lumineux ; ses animations gardées, plus course et mort.
- **Beezdardar** : dard pointu, collerette de poils, griffes, yeux rouges lumineux ; ses animations gardées, plus course et mort.
- **Mouton verdoyant** (et tondu) : touffes de laine, anneaux sur les cornes ; animations (il broute, marche à 6 pattes, coup de cornes, mort).
- **Papillons géants** : à l'éclosion, la **couleur est tirée au hasard** (4 couleurs par espèce, gardée quand on met la selle).
  **Clic droit sur l'œuf avec un iris** bleu, vert ou violet pour choisir l'espèce (sinon elle est au hasard, le noir reste une surprise).
  Code : `papillon/PapillonEclosion.java`, `papillon/PapillonColore.java`, textures faites par `outils/modeles_v3/couleurs_papillons.py`.

## V3 : vraies améliorations (grandes lignes du joueur gardées)
Les V2 changeaient trop peu. La V3 garde ses modèles comme base (os, proportions, couleurs, ses animations)
et ajoute du vrai volume. Outils : `outils/modeles_v3/v3_empereur.py`, `v3_tortue.py`, `v3_bonus.py` (lancés par `v2.py`).
- **Empereur** : mélange de la 1re refonte et de son squelette : son crâne, ses bras à griffes et sa queue,
  habillés de la robe de roi-mage (robe noire et pourpre en lambeaux, haut col, cape, épaulières à crânes, manches,
  bracelets, couronne à pointes et rubis, grimoire, fumée d'âme rouge sous la queue).
- **Reine tortue** : carapace bombée à trois étages d'écailles et bord épais, bec, couronne à rubis, col et ceinture d'or,
  jupe évasée, manches bouffantes, marteau royal, bottes.
- **Igrogne** : crocs de sabre, crinière autour du visage, épines du dos, épaules et cuisses musclées, griffes recourbées,
  oreilles roses, touffe de queue fournie.
- **Beezdardar** : gros yeux rouges à facettes, collerette et dos poilus, anneaux en relief, dard en deux segments, pinces.
- **Mouton verdoyant** : toison bouclée (dos, flancs, avant, arrière), bonnet de laine, queue, sabots.

## Nouveau boss : le Grand Yéti (Grand Froid)
- **Le Grand Yéti** : colosse des neiges de plus de 4 blocs, fourrure blanche, cornes de glace recourbées, cristaux lumineux sur le dos,
  brassards de glace à runes, flocon de givre sur le poitrail. 600 PV, barre de vie bleue, sa propre musique (« boss_yeti », 2 min).
  Modèle, textures, animations, musique et arène faits par `outils/yeti/` (`fabriquer.py`, `arene.py`, `musique.py`). Code : `LemopeBossYeti.java`.
- **Attaques**, toutes annoncées au sol (avec une petite notification) et esquivables :
  - Martèlement : les deux poings tombent dans un cercle devant lui.
  - Onde de givre : des anneaux de glace partent de lui, il faut sauter quand ils arrivent.
  - Rocher de glace : il jette un bloc de glace, le cercle bleu montre où il tombe (3 en phase 2).
  - Souffle glacial : un cône devant lui, qui blesse et ralentit tant qu'on reste dedans.
  - Bond du Yéti : il saute et retombe dans le cercle marqué (onde de choc autour).
  - Phase 2 (mi-vie) : Pluie de stalactites (petits cercles), Petits yétis (2 par appel, **3 au maximum**).
  - Sous 40 % : **Tempête blanche** : 3 cercles bleus apparaissent, seuls eux protègent du blizzard. Fureur à 25 % comme les autres boss.
- **Antre du Grand Yéti** : arène ronde de glace (piliers couronnés de cristaux, anneau de runes en glace bleue, carcasse de mammouth au fond),
  dans Froidhiver, Givrelame, le Mont Blizzard et la Vallée du Blizzard. Le boss y attend. Il faut explorer des zones nouvelles.
- **Boussole des arènes** : elle retrouve aussi l'Antre du Grand Yéti (Maj + clic droit pour la suivre).
- **Butin** : Cœur du Grand Yéti (clic droit : Force et Résistance 90 s, enlève la lenteur, recharge 3 min), givrelithe, laine d'Abominotouffe,
  glace bleue, parfois diamants ou émeraudes. Pages ajoutées au livre (chapitre Grand Froid).

## Corrections après le test en jeu (novembre)
- **Œuf du Dragon boss** : œuf d'apparition réécrit (le dragon est posé au-dessus du sol, message si impossible) ; rendu du boss simplifié (même chemin que le dragon apprivoisé).
- **Squelette fermier** : il remplit son sac, puis marche jusqu'au coffre (jusqu'à 8 blocs du totem) pour le vider. Il reconnaît aussi les cultures du mod.
- **Commerce Reine tortue / Empereur** : la surtaxe de méfiance est maintenant connue de l'écran (avant, l'écran affichait un prix trop bas) ; le message « il te manque de quoi payer » s'écrit dans le chat avec le prix exact ; l'Empereur n'ouvre plus sa fenêtre deux fois (et respecte sa rancune).
- **Boussole des arènes** : une seule cible à la fois (moins de lag), nouvelle cible « Biome Valse macabre » (recherche en anneaux jusqu'à 4000 blocs). Maj + clic droit change de cible.
- **Reine des squelettes** : ses serviteurs ne se retournent plus contre elle (ni contre aucun boss) ; les attaques de zone d'un boss ne blessent plus ses serviteurs.
- **Empereur** : il ne recule plus que toutes les 10 s et seulement vers un endroit libre (plus de murs ni de sol).
- **Reine des papillons** : plus de barre de boss.
- **Tribulon** : sons de diablotin (vex).
- **Modèles** : Mouton verdoyant et Beezdardar reviennent à la première version (fichiers `*_v1`) ; la version améliorée reste dans `*_v2`. La Reine tortue (avec et sans robe) retrouve ses tout premiers modèles faits à la main ; la version Claude reste dans `TortuereineRendererV3` / `ReinetortueavecdressRendererV3`.
- **T-Rex** : nouvelle IA (`LemopeTrexIA`) : il flaire et piste, te contourne, prépare une charge (rugissement, 1 s) puis fonce tout droit (esquive de côté : il se cogne et s'assomme), peut t'attraper et te lancer en l'air. Plus costaud (1100 PV, armure 10, résistance au recul).
- **Cultures du mod** : poussent lentement (plus vite sur terre humide), la poudre d'os les fait avancer (`outils/Cultures`). Apparence non modifiée (à discuter).
- **Casque de laine verdoyante** : protège du hurlement de la mandragore et coupe tous les sons du jeu.
- **Livre** : sous-menu des variantes dans le chapitre Papillons (nouvelle option `sousmenu` dans les pages du guide).

## Familiers comme le dragon : invocations et papillons
### Invocations des livres de nécromancie (Nécro-Initié, Combattant, Maître)
- **Le vrai bug** : le menu d'ordres cherchait les noms `minisquelettephase1/2/3`, mais les vraies créatures s'appellent `minisquelettephase_1/2/3`. Les invocations des livres n'avaient donc jamais de menu, et seuls les loups squelettiques (ceux du T-Rex) l'avaient.
- Le menu ne s'ouvre plus que sur **tes** invocations (Maj + clic droit). Une créature sauvage n'ouvre plus rien.
- Menu refait dans le style de celui du dragon : 5 ordres (Escorte, Défense, Attaque, Reste ici, Passif), « Viens ici ! » et « Renvoyer ».
- **Plus de durée de vie** : les invocations restent jusqu'à ce que tu les renvoies (menu) ou qu'elles meurent.
### Papillons géants
- **Bâton du Papillonnier** (2 bâtons + 1 diamant, en diagonale) : clic droit sur un papillon ou dans le vide ouvre son menu. Ordres : Me suivre, Rester ici (vol stationnaire), Se promener, « Viens ici ! ». Les flèches du menu passent d'un papillon à l'autre.
- **Apprivoisement plus clair** : fleur d'iris en main, clic droit sur le papillon. Une chance sur trois par fleur, avec un message à chaque essai.
- **Monture plus claire** : selle en main sur ton papillon, puis clic droit à main vide pour monter. Seul le propriétaire peut monter. Les touches s'affichent à la montée.
- **Déplacement** : lâcher Espace fait flotter sur place (avant, il retombait sans fin) ; en avançant, regarder vers le haut ou le bas fait monter ou descendre.
- **Taille** : les papillons apprivoisés sont 30 % plus grands, la hitbox est plus haute (elle était trop basse), et le cavalier est assis sur la selle.

## Nouvelle tribu : les rats des Terres de Sécheresse
Modèles faits entièrement par Claude (`outils/rats/fabriquer.py`, aperçus avec `--apercus DOSSIER`).
Un même corps de rat bipède et voûté (1,3 à 1,4 bloc, le chef environ 1,6) ; il marche debout et **court à quatre pattes** quand il attaque.
12 variantes par rat : pelage noir, gris, brun ou blanc (chacun avec ses marques) × vêtements vert, rouge ou sable, usés et rapiécés. Yeux rouges.
- **Soldat** (épée ébréchée, bouclier rond) : pare 40 % des coups de face au bouclier, jamais ceux dans le dos.
- **Assassin** (deux dagues, capuche) : invisible quand il est loin de sa proie (petite fumée à ses pieds), la contourne et frappe dans le dos (dégâts × 2,5).
- **Chaman** (bâton à crâne et cristal vert) : lance des potions de poison, lenteur ou faiblesse, et soigne les rats blessés autour de lui.
- **Chef de guerre** (naginata, armure, casque à cornes) : arrive sur son **rat géant de monte**, frappe de loin, cri de guerre (Force et Vitesse à la tribu).
  Dans la nature, il vient avec un soldat et un chaman.
- **Mousquetaire** (essai, mousquet à poudre noire) : épaule, tire (fumée, flamme, détonation), puis longue recharge. Moins précis de loin.
- Toute la tribu se retourne contre celui qui frappe un des siens ; pas de tirs amis ; immunisés au poison.
- Apparition : Terres de Sécheresse (surtout la nuit, plus rarement le jour). Œufs dans l'onglet des biomes.

## Retour de test 2 : dragon, invocations, papillons
### Dragon apprivoisé
- **Plus de vie** : de 150 PV (bébé) à 800 PV (adulte) au lieu de 250 fixes. Il se soigne doucement quand il ne combat plus.
- **Lance-flammes** : le souffle est maintenant un long jet de flammes visible (flammes d'âmes), tenu environ 2,5 secondes, qui suit le regard du cavalier. Portée de 24 à 48 blocs, jet étroit donc facile à viser.
- **Piqué** : sans cavalier, un dragon assez grand (40 % de croissance) qui a une cible prend du recul en montant (environ 25 blocs, 12 de haut), pique sur elle en crachant tout le long, puis remonte et recommence.
### Invocations de nécromancie
- **Limite de 5 invocations en vie** par nécromancien : une 6e fait se dissiper la plus ancienne.
- **Ordres de groupe** : bâton de nécromancien en main, touche **G** (réglable) : liste de tes invocations avec cases à cocher, et le même ordre pour toutes celles qui sont cochées (Escorte, Défense, Attaque, Reste ici, Passif, Viens ici, Renvoyer).
### Papillons
- **Cavalier moins haut** : il est assis dans la selle (sa position suit la taille du papillon et le modèle de chaque espèce).
- **Sacoches de papillon** (cuir + coffre) : clic droit sur ton papillon sellé pour les poser (elles se voient sur le papillon), Maj + clic droit à main vide pour les ouvrir (27 cases), ou bouton « Ouvrir les sacoches » du Bâton du Papillonnier. Le contenu tombe si le papillon meurt.

## Rats : vautour de guerre, montures du joueur, livre
- **Vautour de guerre** (nouveau, sans zone d'apparition : œuf de créatif) : rapace géant au cou nu, casque et plaque de fer, selle et bannière de la tribu.
  Il vole, plane, monte au-dessus de sa proie puis **pique serres en avant**. Son œuf d'apparition le fait venir avec un rat tireur sur le dos (mousquetaire ou chaman).
- **Œuf de vautour de guerre** (7 % sur un vautour tué par un joueur) : posé au sol, il éclot en **ton** vautour. Clic droit pour le monter ;
  au sol il marche, Espace pour décoller et monter, Ctrl pour descendre, il va là où tu regardes (Sprint = plus vite).
- **Raton de monte** (12 % sur un rat géant tué par un joueur) : posé au sol, il devient **ton** rat géant. Clic droit pour le monter, Espace pour sauter.
- **Bâton du Dompteur** : il gère aussi ces montures, avec le même menu que le dragon (déplacement, combat, « Viens ici ! »).
  Nouvelle interface `FamilierGerable` (paquet dragon) pour les prochains familiers.
- Les montures apprivoisées ne sont plus attaquées par toi (sauf accroupi) ; les rats sauvages les attaquent, et elles se défendent.
- **Mousquetaire** : il épaule et **vise 1,6 s** avant de tirer (bruit de chien qu'on arme, la mèche fume puis crépite).
- **Livre** : nouveau chapitre « Le peuple des Rats » (chaque classe, la monture, le vautour, comment les obtenir).

## Le Belbe bleu d'origine, le Dromaxe et les Wylkroms
- **Belbe bleu** (œuf de la tribu des tortues, sanctuaire verdoyant) : ton modèle et ta texture violet et orange exacts (converti en GeckoLib, géométrie identique), avec marche, course, coup, cri et mort animés.
  8 couleurs tirées de ta texture, pensées pour se camoufler dans la prairie fleurie : violet/orange d'origine, vert prairie, vert tendre à fleurs roses, doré, blanc et rose, bleu ciel, herbe sèche, et la version os.
  `/summon lemopemodv2:monturesquelettiquenonsquelettique ~ ~ ~ {Variante:3}` choisit la couleur (0 à 5, 7 ; 6 = os).
- Apprivoisement : viande en main + clic droit (1 chance sur 3), puis Bâton du Dompteur. **Ni selle ni coffres** : il ne se monte pas.
- **Monture squelettique, chevalier squelettique et char squelettique** : remis à l'identique (modèles et textures d'origine).
- **Dromaxe** (œufs de créatif, sans zone d'apparition) : créature à part, coureur fin et aérodynamique des rivages et des dunes. Corps tendu vers l'avant, cou court presque horizontal, petite tête à une corne avec deux ailettes,
  longues ailes fines repliées qu'il déploie pour courir, pattes hautes et musclées à griffes, queue aussi longue que le corps. Couleurs d'écailles de poisson et de reptile (jade, argent, océan, corail, vase, or, nacre, os).
  Il se nourrit de viande et s'apprivoise ; **selle de course, pas de coffres**. Version squelettique et **Chevalier sur Dromaxe**.
- **Wylkroms** : le petit dragon quadrupède, gardé et renommé : Wylkroms, Wylkroms squelettique, Chevalier sur Wylkroms, **Char de Wylkroms** (œufs de créatif).
- Les tortues lancières à dos de Belbe et de Wylkroms sont supprimées.
- Modèles fabriqués par `outils/belbe/original.py` (Belbe d'origine) et `outils/belbe/fabriquer.py` ; fiches Java par `outils/belbe/generer_java.py`.

## Retour de test 3 : dragon, bâton, papillons
- Dragon : verrouillage automatique des ennemis (demi-sphère devant lui, sur les côtés et en dessous, jamais derrière) pour le souffle, en vol comme au sol quand la cible est loin.
- Dragon : en mode « Me suivre au sol » il se bat au corps à corps et ne s'envole plus ; le piqué ne se fait qu'en mode « Me suivre en volant ».
- Dragon : ses attaques épargnent tous les familiers du joueur (invocations, rats, papillons, chevaux).
- Bâton du Dompteur : boutons « < Précédent » / « Suivant > » dans le menu pour passer d'un familier à l'autre, même éloigné.
- Papillons : les sacoches (maintenant en bois) n'apparaissent sur le modèle que si le papillon en porte (deux modèles : `_selle` et `_selle_sac`).
- Œufs de papillons du menu créatif renommés.
- Livre d'invocation du dragon : retiré du menu créatif et de la boutique de l'Empereur (les exemplaires déjà possédés fonctionnent encore).

## Rats : grand vautour de guerre, général, vautour messager
- L'ancien vautour devient le **vautour messager** : il garde son modèle, et a maintenant un **vrai coffre** (9 cases) :
  accroupi + clic droit (son maître). Le coffre tombe à sa mort.
- **Grand vautour de guerre** (nouveau, œuf de créatif, sans zone d'apparition) : rapace du désert décharné façon percnoptère
  (côtes et brechet saillants, face nue jaune, bec fin crochu), **grandes cornes**, crête osseuse, crinière, **énormes serres**.
  4 plumages × 3 couleurs de tribu. Sur son dos, une plateforme en 4 versions, chacune avec son équipage :
  **tour d'observation** (guetteur qui repère de très loin + tireurs), **fortification** (le général et 2 tireurs),
  **logistique** (tonneaux, caisses, grue ; ses rats larguent des **barils de poudre** qui ne cassent pas le terrain),
  **militaire** (2 **balistes** à gros carreaux, 2 tireurs ; armure, casque, souvent balafré et borgne).
- IA : tant qu'il a un **pilote** et une cible, il **reste en l'air** et tourne au-dessus d'elle pendant que l'équipage tire ;
  de temps en temps il **pique, attrape sa proie dans ses serres** et l'emporte avant de la lâcher (accroupi pour se libérer).
  Sans pilote, il se pose et se bat au sol. Sans cible, il se pose.
- **Œuf de grand vautour** (6 % sur un grand vautour tué par un joueur) : **ton** grand vautour. Tu le pilotes depuis la selle ;
  planche en main + clic droit : change de plateforme ; accroupi + clic droit : coffre (3 rangées en logistique) ;
  tes amis peuvent monter sur la plateforme (clic droit).
- **Rat général** (nouveau, œuf de créatif) : armure lourde et propre, épaulières serrées par des serres de rapace,
  casque à cornes (crête balayée), **marteau de guerre** à deux mains qui étourdit et soulève. Cri de guerre (force, résistance).
  12 variantes, et au hasard des **balafres** et/ou un **œil en moins**.
- Livre : pages du général, du vautour messager et du grand vautour.

## Grand vautour : nacelles combinées
- Les vautours des rats portent maintenant **1 ou 2 nacelles** à la fois (10 combinaisons : tour + fort, logistique + militaire...),
  avec un équipage de 2 à 5 rats. **Chaque rat a sa propre place**, choisie pour qu'ils ne se superposent plus et ne rentrent pas dans les nacelles.
  Son rôle (guetteur, tireur, général, largueur de barils, artilleur de baliste) dépend de sa place.
- **Ton** grand vautour peut en plus avoir **toutes les nacelles réunies** (planche + clic droit pour passer d'une combinaison à l'autre).
- Les marques du vautour : intact, ou balafré et borgne (surtout les militaires).

## Grand vautour : lag corrigé
- Les rats de l'équipage faisaient calculer au vautour des trajets de vol vers leur propre cible plusieurs fois par seconde
  (très coûteux pour une bête de 3 x 4 blocs), et le tiraient contre son propre vol : lag et saccades. L'équipage ne
  déplace plus le vautour, et sa recherche de trajet est bornée. Mesuré sur serveur : l'équipage coûte 4 à 6 fois moins.
- Faire apparaître un grand vautour (ou un vautour messager) avec `/summon` marche maintenant : avant, la commande
  échouait et laissait l'équipage figé dans le vide.

## Grand vautour : chaque rat à son poste, raptors éclaireurs du T-Rex
- Les rats de l'équipage s'empilaient tous au même endroit **dans ton jeu** (côté serveur, ils étaient bien placés) :
  à chaque mise à jour de l'équipage, le jeu effaçait leur poste. Maintenant chacun garde le sien : le pilote sur la selle,
  la vigie en haut de la tour, les tireurs sur le pont, les largueurs à l'arrière, les artilleurs aux balistes.
- **Raptors** : un raptor qui te colle crie ta position au T-Rex de la bande (jusqu'à 64 blocs). S'il t'avait perdu, il te
  reprend pour cible, et s'il traîne loin il fonce vers toi (cri du raptor + rugissement).

## Belbe bleu monté à cru, Dromaxe refait en « chocobo du désert »
- **Belbe bleu** : il se monte **sans selle** (rien n'apparaît sur son modèle) et **sans l'apprivoiser** : clic droit à main vide.
  Un Belbe sauvage se laisse monter par tout le monde ; un Belbe apprivoisé (viande), seulement par son maître.
- **Dromaxe** entièrement refait : une flèche de **1,6 bloc de haut et 5 blocs de long**, dont plus de la moitié de queue.
  Bec fin, **deux défenses vers l'avant**, **deux cornes qui partent vers l'arrière**, aigrette, **collerette de plumes** qui s'ouvre quand il crie
  et se plaque quand il court, **ailes emplumées à doigts griffus** (géocoucou, archéoptéryx) repliées le long des flancs et ouvertes en flèche
  pendant la course, pattes de coureur à griffe en faucille, très longue queue à plumes avec un éventail au bout.
  8 pelages du désert : sable, dune, mirage, terre, sel, crépuscule, os, ombre.
- **Conduite du Dromaxe** : en sprint, il monte en vitesse pendant 2 s jusqu'à environ 2,4 fois sa vitesse de course et **tient la pointe 30 s**
  (jauge « Élan » au-dessus de la barre d'objets), puis se repose. Pas de côté plus vifs, bond allongé avec Espace, peu de dégâts de chute.
  Même conduite pour le Dromaxe squelettique. Le chevalier sur Dromaxe suit le nouveau modèle.

## Dragons légendaires : le Dragon de Feu
- Nouveau **Dragon de Feu** (œuf d'apparition, onglet des créatures), créé de zéro : un géant d'environ 6 blocs au garrot,
  ailes de près de 28 blocs d'envergure qui lui servent aussi de pattes avant (il marche sur ses poignets griffus),
  pattes arrière digitigrades, cou aussi long que le corps, grande tête à cornes balayées et lourde mâchoire,
  longue queue terminée par un éventail de plumes de braise. Écailles d'obsidienne rougie, plaques du ventre ambre,
  membranes veinées de lave qui brillent dans le noir.
- Sauvage, il est neutre. **Apprivoisement** : viande cuite (1), crème de magma ou poudre de blaze (2), bâton de blaze (4) ; il en faut 16.
  En créatif, une seule bouchée suffit.
- Apprivoisé : Bâton du Dompteur (mêmes ordres que le dragon royal), **selle** pour le monter (cisailles + accroupi pour la retirer).
  Monté : Espace saute, Espace gardé en l'air = il s'envole ; en vol, Espace monte, Ctrl descend.
  Clic gauche : morsure (au sol) ou **pluie de braises** sous lui (en vol). Clic droit ou R : **torrent de flammes** (28 blocs).
  Seul, il crache sur sa cible et balaie d'un **coup d'ailes enflammé** les ennemis collés à lui.
- Animations : repos, marche, course, vol, plané, vol sur place, morsure, souffle, coup d'ailes, rugissement, couché, mort.
- Outils : `outils/dragons/` (modèle, peinture, animations, aperçus) servira aussi aux autres dragons légendaires.

## Dragons légendaires : le Dragon de Glace
- Nouveau **Dragon de Glace** (œuf d'apparition), style plus sombre : écailles presque noires, masque d'os, bec crochu,
  **une seule grande corne** au bout du museau, cou plus court, crinière et collerette de plumes d'ardoise givrées,
  duvet sur le poitrail, bras des ailes emplumés, éclats de glace sur les épaules, queue encore plus longue bordée de plumes,
  runes de givre qui luisent entre les écailles.
- Apprivoisement : poisson cru (1), glace compactée (2), glace bleue (4) ; il en faut 16 (une bouchée en créatif).
- Pouvoirs : **souffle de givre** (ralentit, fatigue, gèle l'eau en glace qui fond), **onde de givre** au sol,
  **tempête de grêle** sous lui en vol. Plus rapide en vol que le Dragon de Feu, mais pas insensible au feu.
- Peinture des écailles revue pour tous les dragons légendaires : écailles plus grandes et plus nettes, moins de bruit (fini l'effet « laine »).

## Dragons légendaires : le Dragon d'Acier
- Nouveau **Dragon d'Acier** (œuf d'apparition) : rapace de guerre en fer noirci, ailes faites de lames d'acier qui se chevauchent,
  tête casquée avec un bec-poignard crochu et des yeux de forge, cou court cerclé d'anneaux d'armure, queue très courte en éventail de lames.
- Apprivoisement : viande crue, lingots de fer, blocs de fer. Monture très rapide au sol comme en vol.
- Pouvoirs : **charge tranchante** (R / clic droit) qui fauche tout sur son passage, **piqué** (clic gauche en vol) qui s'écrase
  au sol avec une onde de choc, et ses ailes-lames tranchent ce qui passe près de lui quand il vole vite. Pas de dégâts de chute.

## Dragons légendaires : moins « cubiques »
- Les gros volumes (corps, cou, tête, pattes, queue) ont maintenant leurs arêtes chanfreinées : chaque masse est faite de trois cubes emboîtés, elle paraît arrondie.
- Cous et queues s'affinent progressivement au lieu d'être des poutres droites ; plaques du ventre et du dos ne dépassent plus en marches d'escalier.
- Textures : écailles plus grandes et moins contrastées (plus de quadrillage noir qui souligne chaque cube), ombrage du haut vers le bas continu d'une pièce à l'autre, ventre du Dragon de Feu moins orange.

## Dragons légendaires : le Dragon de la Jungle
- Nouveau **Dragon de la Jungle** (œuf d'apparition) : prédateur des canopées sans ailes, à mi-chemin entre le dragon et le caméléon.
  Écailles en taches de camouflage, deux cornes jaunes, yeux en tourelles, collerette et crête de nageoires veinées de jaune,
  longue queue bordée de nageoires qui se termine en feuille. Longues griffes en crochets.
- Il grimpe aux murs (comme une araignée), saute très haut et très loin, ne prend pas de dégâts de chute, et ne vole pas.
- Camouflage : immobile 3 secondes, il devient invisible (son cavalier aussi). Attaquer depuis le camouflage fait une
  embuscade : gros dégâts qui ignorent l'armure, poison et lenteur.
- Coup de langue (R / clic droit) : sa langue fouette une proie jusqu'à 16 blocs, l'empoisonne et la ramène vers sa gueule.
  Seul, il bondit sur ses proies et balaie d'un coup de queue ce qui s'approche trop.
- Apprivoisement : tranches de melon, baies, poulet ou lapin cru, fèves de cacao, melon entier, et surtout la tranche de pastèque scintillante.

## Dragons légendaires : le Dragon de Sable
- Nouveau **Dragon de Sable** (renommé ensuite **Dragon des Dunes**) (œuf d'apparition) : seigneur des déserts sans pattes, porté par **quatre ailes** (une grande paire devant,
  une plus petite derrière, qui battent en décalé). Tête couronnée de cornes, très longue queue qui traîne au sol puis se dresse,
  terminée par une pointe en fer de lance. Bronze noirci et or terni, membranes ambre veinées d'or.
- Au sol il rampe comme un serpent, ailes repliées le long du dos comme une libellule ; il vole très bien.
- Pouvoirs : souffle de sable qui aveugle, ralentit et repousse ; onde de sable autour de lui ; en vol, une tornade qui soulève et aveugle tout ce qui est sous lui.
- Apprivoisement : lapin, pépites, lingots, blocs d'or, pomme d'or.

## Wylkroms moins cubique
- Le Wylkroms (et son chevalier, son squelettique et le Char de Wylkroms) reçoit la même retouche que les dragons légendaires :
  arêtes chanfreinées sur tout le corps, queue qui s'affine en pièces successives, peau sans quadrillage noir avec une ombre continue
  du dos (sombre) au ventre (clair) et des taches douces. Silhouette, couleurs et animations inchangées.

## Dragons légendaires : le Dragon d'Eau
- Nouveau **Dragon d'Eau** (œuf d'apparition) : léviathan des abysses entre la baleine et le mosasaure. Corps de cétacé massif,
  ventre plissé, bernacles, taches bioluminescentes, immenses nageoires de baleine à bosse (bordées de tubercules) qui lui servent d'ailes,
  tête de crocodile géant à la mâchoire très longue et très large hérissée de dents, queue de mosasaure et caudale en croissant.
- Lent à terre (il rampe sur ses nageoires), très rapide dans l'eau : sous l'eau on le pilote comme en vol (regard, Espace pour monter,
  Ctrl pour descendre) et le cavalier respire et voit sous l'eau. Il vole au ras des vagues en battant ses nageoires.
- Pouvoirs : trombe d'eau qui repousse et éteint les feux, coup de queue en raz-de-marée, déluge en vol.
- Apprivoisement : morue, saumon, algues, poissons tropicaux, poissons-globes, cristaux de prismarine, coquille de nautile, cœur de la mer.

## Dragons légendaires : la Vouivre
- Nouvelle **Vouivre** (œuf d'apparition) : serpent ailé des légendes, sans aucune patte. Long corps de serpent qui ondule au sol,
  avant du corps dressé comme un cobra avec un capuchon de membranes, deux grandes ailes, tête de vipère aux crochets venimeux,
  langue fourchue, et au front l'escarboucle, la gemme rouge des légendes. Écailles noires à reflets violets, membranes pourpres veinées de venin.
- Elle rampe vite au sol et vole très vite. Elle ne craint ni le poison ni le flétrissement.
- Pouvoirs : souffle de venin (poison et flétrissement) qui laisse des nappes toxiques au sol, coup de queue empoisonné, pluie de venin en vol.
- Apprivoisement : œil d'araignée, lapin, poulet, œil d'araignée fermenté, émeraude, diamant.

## Dragons légendaires : la Wyverne d'orage
- Nouvelle **Wyverne d'orage** (œuf d'apparition) : plus petite et bien plus vive que le Dragon de Feu, la plus rapide en vol.
  Tête longue coiffée d'une crête de lames de corne, cou fin, longue queue terminée par un dard barbelé en fer de flèche.
  Ardoise et fer noirci, membranes gris d'orage veinées d'éclairs bleu-blanc.
- Pouvoirs : souffle d'arcs électriques qui paralyse (lenteur, faiblesse, ennemis surlignés), coup d'ailes qui fait tomber la foudre
  autour d'elle, et en vol elle abat des éclairs sur les ennemis en dessous. La foudre ne lui fait rien.
- Apprivoisement : morue, saumon, poulet, lapin, redstone, poudre lumineuse, bloc de redstone, cristaux de prismarine.

## Dragons légendaires : nouveau Dragon de Sable et Simoun
- L'ancien Dragon de Sable s'appelle maintenant **Dragon des Dunes** (inchangé sinon).
- Nouveau **Dragon de Sable** (œuf d'apparition) : seigneur doré des déserts, long corps serpentin d'or vieilli tacheté de noir,
  quatre ailes aux membranes crème bordées de rouge, deux cornes de bélier rouge sang enroulées, bec crochu, collerette de nageoires,
  queue qui s'enroule au bout, bordée d'une frange. Mêmes pouvoirs de sable que le Dragon des Dunes, mais son souffle est un rayon d'or
  qui brûle. Il adore l'or (pépites, lingots, carottes et pastèques dorées, pommes d'or, blocs d'or).
- Nouveau **Simoun** (œuf d'apparition) : dragon-rapace des déserts couvert de plumes. Cuir brun, grandes ailes de plumes orange à pointe
  blanche au bord d'attaque d'or hérissé d'épines, crête de plumes sur le dos et la queue, tête de rapace casquée d'or au bec crochu,
  cornes d'or qui filent vers l'arrière, griffes d'or. Il ne craint pas le feu.
- Pouvoirs du Simoun : vent brûlant chargé de sable qui enflamme et repousse, bourrasque d'ailes qui projette tout en l'air,
  pluie de plumes tranchantes en vol. Apprivoisement : lapin, poulet, mouton, cactus, viande cuite, or.

## Dragon de Sable : ailes en X
- Les quatre ailes du Dragon de Sable sont maintenant des éventails frangés attachés bas sur les flancs, en X (deux vers l'avant,
  deux vers l'arrière), comme le Glaucus. Au sol elles lui servent de pattes : il marche dessus en diagonale comme un lézard ;
  couché, il les pose à plat. En vol elles s'ouvrent à plat et battent.

## Dragon de Sable : ailes géantes et queue travaillée
- Ses quatre ailes en X sont maintenant immenses (neuf rayons chacune) : il plane sur l'air chaud du désert.
  Au sol, celles de devant se rabattent un peu vers l'arrière et toutes prennent appui sur le sol.
- Queue retravaillée : une dorsale continue tout du long, trois collerettes de nageoires, des piquants rouges sur les flancs
  et un éventail de nageoires au bout.
- Il reste affiché même quand seul le bout de ses ailes est à l'écran.

## Dragon de Sable : ailes en voiles articulées
- Chaque aile est maintenant une vraie voile pleine et plus large (dix rayons, bord à peine festonné).
- Chaque rayon est articulé : au sol l'éventail se replie à moitié, couché il se replie davantage ; en vol il se déploie
  en entier et une ondulation court le long de la voile (plus douce quand il plane, plus forte sur place).

## Montures : plus de selle ni de coffres à l'état sauvage ; Dromaxe plus rapide
- **Correctif de fond** : en jeu, GeckoLib ne cachait pas la selle et les coffres. Le Belbe, le Dromaxe et le Wylkroms ont maintenant
  un modèle **nu** (à l'état sauvage), un modèle **avec selle**, et pour le Wylkroms un modèle **avec selle et coffres** : on passe de l'un
  à l'autre quand on lui pose une selle ou des coffres.
- **Belbe bleu** : son modèle n'a plus du tout de selle ni de coffres. Un Belbe sellé par une ancienne version rend sa selle et ses coffres
  (avec leur contenu) au sol.
- **Wylkroms** : le trou sur le flanc (entre le ventre et le corps) est bouché ; arrondis plus discrets.
- **Dromaxe** : sprint plus rapide dès le départ, puis la vitesse **grimpe de façon exponentielle pendant 20 s**, suivie de
  **5 s de pointe à pleine vitesse** (« POINTE ! » au-dessus de la barre d'objets), puis 6 s pour souffler.
  Nouvelles animations : **sprint** (tout en flèche, ailes plaquées) et **saut** (pattes repliées, ailes ouvertes).

## Retours des tests en jeu (dragons)
- Plus de crash avec le Bâton du Dompteur sur un dragon apprivoisé (déjà corrigé dans la version précédente).
- Selle invisible tant que le dragon n'est pas sellé : chaque dragon a maintenant deux modèles, un « sauvage » sans selle
  et un avec selle, choisi selon qu'on lui a mis une selle.
- Dragon de Sable : corps et queue plus larges, il ne se pose jamais (il vole sans arrêt, même sauvage ; sauvage il plane
  à quelques blocs au-dessus du sol ou tourne autour de sa cible).
- Simoun : il marche maintenant comme un oiseau, debout sur ses deux pattes, ailes repliées, avec le mouvement de tête.
- Dragon d'Acier : deux fois plus petit, à peu près la taille de la Wyverne.
- Dragon d'Eau : plus long et plus massif.
- Nouvel onglet créatif « Dragons » : œufs des dragons légendaires, Dromaxe, Wylkroms et le Bâton du Dompteur.
- Nouvel onglet créatif « Tribu des rats » : œufs des rats, raton de monte et œufs de vautours.

## Dragon de Sable : bras-ailes
- Les quatre ailes en éventail sont remplacées par quatre longs bras segmentés et tachetés (épaule en boule, coude à éperon rouge),
  terminés par des mains palmées en éventail : six doigts, toile au bord dentelé, griffes rouges.
- Au repos en l'air, la paire avant se lève en V vers le haut et l'extérieur, la paire arrière reste plus basse, mains pendantes.
  En vol les bras battent en coup de fouet (bras, puis avant-bras, puis main), les doigts se replient à la remontée ;
  en plané les bras sont à plat, mains grandes ouvertes.
- L'envergure reste la même.

## Retours des tests en jeu (2)
- Dragon de Sable : membranes des ailes bien plus grandes (doigts 1,5 fois plus longs) et une grande toile de fuite qui part
  de l'éperon rouge du coude jusqu'au dernier doigt.
- Dragon d'Acier : encore plus petit.
- Dragon d'Eau : le cavalier reste en selle sous l'eau (il respire et voit sous l'eau).
- Dragon de la Jungle :
  - apprivoisé, il ne se camoufle plus tout seul ; une fois sur son dos, la nouvelle touche **V** (« Capacité du dragon »,
    réglable dans les commandes) active ou coupe le camouflage. Sauvage, il se camoufle toujours en chasse ;
  - nouvelles membranes de flanc (côtes en éventail, comme un lézard volant) repliées le long du corps ;
  - en l'air, garder la touche de saut enfoncée : il écarte les pattes, déploie ses membranes et plane (nouvelle animation).

## Nouveau peuple : le clan des fennecs
- Nomades du désert (Désert de braises blanches et Dunes sans fin), **neutres** : ils n'attaquent que si on les frappe,
  mais certains tendent des **embuscades** (ils jaillissent des dunes) et peuvent **voler un objet** puis s'enfuir
  (on le récupère en les battant).
- Cinq métiers, chacun avec sa tenue et son arme : **éclaireur** (vue très longue), **pisteur**, **trappeur**, **marchand**
  et **chef** de caravane. 12 variantes de pelage et de tissu.
- **Scorpion géant** (variantes **d'os** et **de braise**, dard lumineux) : sauvage sans selle ; s'apprivoise à la viande,
  se selle, porte un coffre et deux cavaliers. Le chef peut apparaître monté dessus.
- **Cage de capture** : affaiblir un monstre (un tiers de sa vie), clic droit pour l'enfermer vivant, clic droit sur un bloc pour le relâcher.
- **Marchand fennec** : achète les bêtes en cage (émeraudes), vend des cages (3 émeraudes) et, accroupi, des œufs de scorpion (24 émeraudes).
- Nouvel onglet créatif **Clan des fennecs** avec tous les œufs.
- Modèles faits en code (outils/fennecs) : bords biseautés, pièces inclinées, oreilles à la manière de Hytale (pavé fin dont la
  texture découpe la forme + touffe de poils en feuille).

## Dragons : pelages
- Chaque dragon a maintenant 4 pelages (l'original + 3 variantes de couleurs), tiré au hasard quand il apparaît (œuf ou
  nature). Même modèle, seules les couleurs changent : écailles, membranes, cornes et lueurs.
- Les dragons déjà présents dans un monde gardent leur pelage d'origine.
- Feu : Charbon, Or rouge, Flamme bleue. Glace : Blanc polaire, Aurore, Améthyste. Acier : Bronze, Acier bleui, Fer noir et or.
  Jungle : Orchidée, Écorce, Lagon. Dunes : Grès rouge, Obsidienne, Os blanchi. Sable : Argent, Bronze sombre, Ivoire et jade.
  Simoun : Faucon gris, Rouge du désert, Nuit. Eau : Abysses, Corail, Lagon. Vouivre : Sang, Venin, Spectre.
  Wyverne : Tempête rouge, Ciel clair, Orage violet.

## Fennecs : retour de test et nouvelles bêtes du désert
- **Correctifs** : la queue du scorpion est reliée au corps ; cavaliers assis sur la selle (joueur et fennec) ; place en croupe
  sur le scorpion sans sacoches ; les fennecs se défendent en groupe (rayon 32 blocs, ils gardent l'agresseur en mémoire 20 s).
- **Allures propres aux fennecs** : repos, marche et course droites et légères (plus celles des rats).
- **Skins** : fennecs 6 pelages (18 textures par métier), scorpion 4 souches (os, braise, sable, nuit).
- **Scarabée de bât** : sauvage / sellé / caravane (tente de nomade, sacs, jarres, lanterne). 4 carapaces irisées (or, jade,
  obsidienne, carmin). Lent, très solide, les flèches ricochent. Le marchand fennec voyage souvent dessus.
- **Gerboise de course** : sauvage / sellée / messager (étuis, fanion). 4 pelages. Coureuse : sprint et grands bonds.
  L'éclaireur fennec la monte parfois.
- **Lézard à collerette** : sauvage / sellé. 4 peaux. Déploie sa collerette et siffle quand on s'approche ; donne cuir et viande.
- **Ver des sables géant** : enfoui sous la dune, il file vers sa proie, jaillit (gueule à quatre mâchoires), mord, rugit et replonge.
  Invulnérable sous le sable. Trois tailles (jeune, adulte, ancien), 4 peaux, barre de boss.
- **Char à voile des dunes** (recette : laine et os) : rapide sur le sable, lent ailleurs ; colorant pour la voile (4 couleurs),
  coffre pour la cargaison et une 2e place ; un coup à pied pour le replier.

## Dragons : apprivoisement et finitions des modèles

- **Apprivoisement** : un dragon sauvage à qui l'on tend un objet qu'il ne mange pas affiche maintenant dans le chat
  la liste de ce qu'il mange (les premiers aliments comptent plus).
- **« Trous » dans le corps** : c'étaient des zones presque noires de la texture (écailles sombres, taches, camouflage
  de la jungle, ventre dans l'ombre) qui se lisaient comme des trous. Le corps garde maintenant toujours un minimum de
  lumière, dans la teinte du dragon. Même disposition de texture : les pelages sont régénérés automatiquement.
- **Têtes** :
  - Jungle : la lame du casque, qui flottait au-dessus du crâne, est posée dessus.
  - Vouivre : la couronne de la gemme du front repose sur la tête (il y avait un vide dessous) ; le bout du museau rejoint l'arête.
  - Eau : le museau et la mâchoire s'affinent en 8 marches au lieu de 4 (plus de crans sombres) ; les bosses du museau sont en os clair au lieu de noir.

## Dromaxe : vitesse sans surchauffe, élan gardé en l'air
- En sprint, la vitesse grimpe de façon exponentielle (environ 15 s) jusqu'à sa vitesse maximale (3 fois sa vitesse de marche montée),
  puis il la **garde tant qu'on sprinte** : plus de pointe limitée, plus de temps de repos, plus de jauge affichée.
- **Saut ou trou** : il ne perd plus sa vitesse en l'air, il garde son élan (en suivant le regard du cavalier), et sa montée en vitesse
  n'est pas remise à zéro.

## Dragons : retour de test (vitesses, Jungle grimpeur, onglets)

- **Pour les tests** : tous les dragons s'apprivoisent aussi avec du poulet (cru ou cuit), comme leur meilleur aliment.
  C'est temporaire (`DragonLegendaire.POULET_POUR_TESTS`), en attendant un vrai système comme celui du dragon squelettique.
- **Acier** : un peu plus rapide (au sol et en vol).
- **Eau** : nage bien plus vite. Près de la surface, la touche de montée le fait jaillir hors de l'eau ; en la gardant
  enfoncée il vole un instant, jamais à plus de 4 blocs au-dessus de l'eau, puis replonge (comme un dauphin ou une orque).
  Il ne vole plus au-dessus de la terre.
- **Jungle** :
  - saut : il se cabre d'abord sur ses pattes arrière, puis pousse et bondit ; en l'air il reste dressé, pattes avant en avant ;
  - murs : il monte plus vite (avancer contre la paroi), descend avec la touche de descente, reste accroché sans rien toucher ;
    depuis le haut d'une falaise, avancer dans le vide en gardant la descente le fait descendre la paroi, tête en bas ;
  - son corps s'incline avec la pente du terrain.
- **Onglets créatifs** : icônes dessinées (tête de dragon, de rat, de fennec) ; œufs d'apparition aux couleurs plus
  différentes (dragons, et les fennecs ou rats qui se ressemblaient).

## Dragons : les vrais trous du buste

- La cause : l'outil qui « arrondit » les gros blocs du corps (trois blocs emboîtés par cube) creusait des chanfreins
  jusqu'à 6 pixels à chaque arête. Aux jonctions poitrail / ventre / hanches, et sur les crânes, ces encoches
  laissaient voir à travers le corps. Le chanfrein est maintenant léger (0,6 à 1,6 px) : même silhouette, corps plein.
- 5e pelage : la texture d'origine, plus contrastée, pour comparer en jeu.

## Fennecs : vie du clan, ver des sables géant, pirates des sables

- **Embuscades visibles** : les pisteurs, éclaireurs et chefs se tapissent dans le sable (seules les oreilles dépassent). Un voyageur qui porte des richesses (4 objets précieux : fer, or, diamants, émeraudes, lapis... ou une arme enchantée en main) les fait tous jaillir en même temps. Passer juste à côté d'un fennec caché le fait sortir du sable sans attaquer.
- **Vols** : le pisteur vole plus souvent, et toujours au premier coup d'une embuscade.
- **Montures et caravanes** : les éclaireurs montent souvent une gerboise et les marchands mènent une caravane (scarabée chargé, scarabée de bât qui suit, pisteur et éclaireur d'escorte) qui voyage de dune en dune. Fonctionne aussi avec les œufs d'apparition.
- **Vie du clan** : le pisteur flaire les bêtes sauvages (lézard, gerboise, scorpion, scarabée), les marque (elles brillent) et envoie un trappeur. Le trappeur les affaiblit sans les tuer, les met en cage et les rapporte au marchand. Les bêtes rapportées deviennent des montures sellées du clan : tout fennec peut les prendre au besoin (inventaire commun). Les lézards (et le surplus) vont dans l'enclos du marchand : accroupi + émeraudes pour acheter une bête capturée.
- **L'éclaireur veille** (rayon de 40 blocs) : il repère monstres, proies et voyageurs riches, les fait briller, glapit et appelle des renforts.
- **Ver des sables : ennemi juré**. Dès qu'il sort du sable, tous les fennecs autour (48 blocs) se jettent sur lui ensemble.
- **Ver des sables géant** : 14 anneaux, queue en pointe, épines latérales. Trois tailles : l'ancien « ancien » est maintenant le plus petit (×1,35), puis ×1,9 et ×2,6 (~30 blocs de long). Nouveau **bond** : il jaillit derrière, passe tout entier au-dessus du sable en un arc immense et replonge devant (le sable explose aux deux bouts). Sortie, rugissement, morsure, plongée et mort refaites. Plus de vie (273 / 541 / 1014).
- **Char à voile** moins moderne : voile usée, délavée, tachée, effilochée, pièces rapiécées, ligatures de corde.
- **Nouveau : pirates des sables** (fennecs à foulard, bandeau sur l'œil, sabre et harpon). Ils arrivent à deux sur un char à voile, te prennent en chasse et te harponnent pour te tirer vers le char. Ils volent aussi.

## Dragon d'Eau : vrai bond de dauphin

- Nouvelle animation « bond » hors de l'eau : dos en arc, nageoires plaquées en arrière, caudale qui bat de haut en bas.
- Pendant le bond, le corps suit sa trajectoire : nez vers le ciel en jaillissant, puis vers l'eau en replongeant
  (et sous l'eau, monté, il pique ou remonte avec son élan).

## Fennecs : le char à voile des pirates

- Nouveau **char pirate** : faux recourbées aux roues (elles tournent avec et blessent ceux qu'il frôle), éperon en côtes d'os et crâne de bête aux orbites qui luisent, pointes sur les flancs, grelots et petits crânes pendus à la bôme, totem d'os et pavillon à crâne en haut du mât, grand crâne peint en travers de la voile.
- Deux configurations : **pillard** (un pilote) et **baliste** (deuxième pirate, baliste à harpon géant, coffres de butin, sacs d'émeraudes et une cage avec un prisonnier). Quatre voiles : noire, sang, rouille, os sale.
- Pirates plus **déglingués** : lunettes de laiton relevées (un verre qui luit), collier de dents, épaulière de carapace hérissée, couteaux plantés dans la ceinture, gourde. La folie du désert : ils ricanent, sautent sur place, et lancent des jarres de braises depuis le char.

## Félins : les deux cours rivales (premiers modèles)

- **Deux cours ennemies**, ni gentilles ni méchantes, en guerre froide :
  - **Cour d'Onyx** (félins noirs, rouge sang et bronze, yeux de braise) : massifs, voûtés, armures noircies à pointes, capes en lambeaux.
    Garde de Suie (tigre noir, couperet), Rôdeuse d'Onyx (panthère noire, arbalète lourde), Augure des Cendres (lynx noir, manteau de plumes,
    encensoir de braises), Lame du Serment (lion noir, épée à deux mains), le Roi-Sombre (vieux lion noir, couronne d'épines de fer, manteau d'ours).
  - **Cour d'Albâtre** (félins blancs, blanc, bleu nuit et or pâle, yeux de givre) : grands, minces, droits, robes et tabards aux chevilles.
    Hallebardier (tigre blanc, casque pointu, hallebarde, écu), Archère de l'Aube (guépard blanc, grand arc), Oracle de Givre (panthère des neiges,
    voile de dentelle, encensoir de givre, soigne les siens), Paladin (lion blanc, armure d'argent, écu rond), la Reine-Pâle (lionne blanche, auréole d'argent).
- 4 pelages par modèle (Onyx : jais, fumé, charbon, mordoré ; Albâtre : neige, ivoire, perle, givre). Rayures et rosettes suivent le corps ; chez les noirs elles restent en reflet.
- Ils n'attaquent jamais les premiers. Frapper l'un d'eux met toute sa cour autour (20 blocs) contre toi, pas la cour rivale.
- Pour l'instant : œufs d'apparition dans l'onglet « Cours félines » (pas encore d'apparition naturelle). À venir : réputation par cour, grades, cités.
- Modèles faits par `outils/felins/fabriquer.py` (aperçus : `outils/felins/voir.py`).

## Kobolds : le clan des terres gelées et leurs smilodons (premiers modèles)

- **Six rangs** de petits canins voûtés au long museau de loup, collerette de fourrure, queue de chien de traîneau :
  Chasseur des neiges (capuche en tête de loup, javelots d'os qui ralentissent), Croc-de-Givre (crâne de bouquetin, plastron de côtes,
  hache-omoplate, bouclier de peau qui pare souvent), Chaman du Givre (crâne de cerf aux grands bois, bâton à cristal de glace qui luit :
  éclats de givre, soigne le clan), Maître-Crocs (dresseur, lunettes de neige en os, fouet, toujours en selle), Écraseur (brute en armure,
  massue en défense de mammouth qui envoie voler), Chef de Meute (crâne de smilodon en casque, manteau de yéti, hache double à lames de glace).
- 4 pelages : loup, neige, roux, suie. Ils courent à quatre pattes.
- **Smilodon des glaciers** (tigre à dents de sabre) : 3 modèles (sauvage, sellé, harnais de guerre avec crâne, collier à pointes, totem et
  sacoches), 4 robes (fauve, givre, blanc, suie). Animations : marche, trot, galop, bond, coup de sabres gueule grande ouverte, rugissement.
  Sauvage, il attaque. Monté : sprint = galop qui accélère, Espace = grand bond. Viande pour l'apprivoiser (difficile).
- **Ils servent le plus fort** : près du Grand Yéti, ils se jettent sur ce qu'il attaque et ne le frappent jamais. Celui qui porte le
  **Cœur du Grand Yéti** n'est jamais attaqué le premier ; clic droit avec le cœur sur un kobold (ou un de leurs smilodons) : tout le clan
  autour (32 blocs) lui jure fidélité (serviteurs, ordres au Bâton du Dompteur). Clic droit sur ton smilodon monté par un de tes kobolds : il te cède la place.
- Œufs dans l'onglet « Clan des kobolds » ; apparition rare dans les biomes de l'antre du Grand Yéti.
- Les œufs des félins avaient une icône manquante : corrigé.
- Modèles faits par `outils/kobolds/fabriquer.py` (aperçus : `outils/kobolds/voir.py`).

## Clan porcin : premiers modèles et comportement

- **Hommes-sangliers du grand froid** : massifs, voûtés, bosse d'épaules hérissée de soies, gros ventre, sabots fendus, défenses, petits yeux de braise. Tous poilus et couverts de fourrures.
  Chaque troupe a **deux configurations** (tirées au sort) et **4 pelages** (brun, gris, roux, suie) :
  - **Fendeur** : énorme hache de guerre à deux têtes ; casque à cornes de bélier, ou capuche en peau de loup.
  - **Harponneur des glaces** : parka à col de fourrure, lunettes de neige en os ; harpon barbelé (gros dégâts, ralentit fort) ou volée de 3 javelots et bouclier de peau.
  - **Groin-Sorcier du givre** : robe de peaux, givre sur les épaules, bâton-totem à cristal de glace ; masque de crâne de mammouth, ou bois de cerf et tambour. Éclats de glace (dégâts, lenteur, fatigue), soigne les siens.
  - **Sonneur de cor** : bannière de crânes ; grand cor en défense de mammouth ou tambour de guerre. Au combat il sonne toutes les 12 s : force et vitesse pour le clan autour.
  - **Général à pointes** : armure de fer hérissée, heaume à pointes ; traîne une masse cloutée et un boulet à chaîne, ou deux haches. Un coup sur trois fait une onde de choc.
  - **Le Grand Verrat** (chef) : énorme, manteau d'ours blanc, couronne de défenses ; tranchoir en mâchoire de mammouth et corne à boire, ou trône d'os porté sur le dos. Un coup sur deux fait une onde de choc.
- **Sanglier de guerre** : grand comme un rhinocéros, défenses d'éléphant. Sauvage, sellé pour la guerre (frontal à pointes, barde), ou sellé avec coffres et collier à pointes. Viande pour l'apprivoiser ; monté au galop, il embroche ce qui est devant.
- **Mastodonte de guerre** : mammouth à longue laine. Sauvage, cuirassé avec une **tour de guerre** (3 places), ou tour armée (tambours, brasero, bannières, cargaison). Il s'apprivoise au blé ou au foin (botte de foin : bien plus efficace).
- **Traîneau de guerre** : patins en côtes de mammouth, peaux cousues, quartiers de chair ficelés, proue en crâne de mammouth, tiré par deux sangliers de guerre. Tout le monde peut le conduire ; rapide sur la neige et la glace, lent ailleurs ; lancé, les sangliers embrochent. Traîneau seul (1 place), de raid (2 places, pointes, brasero) ou de butin (3 places, coffre).
- Comportement : territoriaux (ils chargent quand on approche à ~20 blocs). Frapper l'un d'eux met tout le clan autour contre toi, bêtes comprises.
- Pour l'instant : œufs d'apparition dans l'onglet « Clan porcin » (pas encore d'apparition naturelle ni de biome froid). Modèles : `outils/porcins/fabriquer.py`.

## Kobolds : le smilodon féroce (deuxième version, plus bestiale)

- Nouveau **smilodon féroce**, à côté du premier (gardé pour comparer) : silhouette d'ours-fauve, énorme avant-train bossu, pattes courtes et très épaisses,
  pattes avant gigantesques aux griffes sorties, tête large et lourde aux babines retroussées (gueule entrouverte au repos), sabres plus longs et épais,
  fourrure hirsute (crinière, crête hérissée sur l'échine, franges), balafres. Robes à grandes rosettes : fauve, givre, neige, cendre.
- Harnais de guerre : boucliers ronds de peau sur les flancs, chanfrein de crâne à corne, collier à pointes, médaillons d'os, totem.
- Démarche plus lourde, grondement au repos. Plus solide (85 PV) et plus fort.
- Les dresseurs et chefs kobolds arrivent sur l'un ou l'autre au hasard ; œuf à part dans l'onglet.

## Clan porcin v2 : les Hures (à côté de la v1, pour comparer)
- Nouvelle version **plus monstrueuse** (orc / ogre à tête de verrat), la v1 reste en jeu. Tout est marqué « (v2) » dans l'onglet « Clan porcin ».
- Les Hures : 3 à 3,8 blocs, voûtées, torse en tonneau, bras de gorille et gros poings, jambes arquées sur sabots, peau nue marbrée (cicatrices, griffes de peinture de guerre), crête de soies noires, gueule à dents, grandes défenses, yeux rouges. 4 peaux (rose, cendre, brun, noir), 2 configurations par troupe.
- **Brute** (hache à barbe / deux tranchoirs), **Traqueur** (javelots / haches de jet), **Sorcier du feu** (crâne et brasero / cornes et cage à braises ; brûle sa cible, soigne les siens), **Tambour de guerre** (cor et bannière / tambour ; force et vitesse au clan), **Massacreur** (armure à pointes, fléau et bouclier / masse géante ; onde de choc), **Seigneur Hure** (couronne de cornes et crâne, manteau d'ours ; tranchoir géant / hache double).
- **Verrat monstre** : gueule ouverte, défenses en crochet, cornes d'os sur le groin, plaques d'os sur l'échine. Sauvage, selle de guerre, ou barde lourde avec trophées.
- **Mammouth de guerre** : double défense (grandes en spirale + paire basse en lances), yeux rouges. Sauvage, ou **structure de guerre** (plateforme, toit de peaux en tente, bannières, échelle, boucliers, 3 places), ou avec tambours, brasero, cors et cargaison.
- Modèles : `python3 outils/porcins/fabriquer.py v2`.

## Retrait : plus de mini-squelette en marchant
- Supprimé : marcher sur du sable, de la terre, de la pierre ou de la neige ne fait plus apparaître de mini-squelette agressif au hasard (procédure « Procedureminioncachersousblock »).
- Les mini-squelettes eux-mêmes restent dans le jeu (invocations, boss, œufs).

## Kobolds : correctifs après les premiers tests
- Le **smilodon féroce** devient LA monture du clan (sauvage et sous les cavaliers). L'ancien smilodon des glaciers reste en easter egg : environ 1 apparition naturelle sur 10 par rapport à avant, et 1 cavalier sur 25.
- **Course** refaite : les kobolds courent sur deux pattes, penchés en avant (plus à quatre pattes comme les rats).
- **Arme en main pendant les coups** : au repos l'arme reste le long du bras, mais pendant l'attaque elle pivote dans la main ; hache, massue, hache double et fouet frappent devant eux (plus de coup de poing).
- **Chasseur des neiges** : vrai lancer de javelot (bras armé derrière l'épaule, le javelot quitte la main) ; le projectile part au moment du geste, plus avant.
- **Chaman du Givre** : il lève son bâton à deux mains, cristal au ciel, puis l'abat vers sa cible ; l'éclat de glace frappe à ce moment-là.
- **Hésitations** : un kobold en selle mène maintenant son smilodon vers sa cible (les tireurs s'arrêtent à distance de tir) ; le hurlement d'engagement ne revient plus à chaque reprise de cible. L'armure du roi squelette n'y était pour rien.

## Clan porcin : correctifs après les tests
- Les œufs du clan porcin (v1 et v2) n'avaient pas de texture : modèles d'objet ajoutés.
- Les troupes tiennent vraiment leur arme : la hache, la masse ou le tranchoir part du poing en avant et c'est la lame qui frappe, plus le poing (poignet qui casse à l'impact).

## Fennecs : retours de test (4e tour)
- **Version propre pour CurseForge** : plus de surbrillance sur les cibles, plus de messages de chat pour les actions des fennecs (on garde seulement ceux qui demandent une réponse du joueur : rançon, marchand, monture récupérée).
- **Petits groupes** : quand un éclaireur repère une cible, seuls les 3 fennecs libres les plus proches y vont. Tout le clan ne se lève que contre une vraie menace (le ver des sables).
- **Trappeur** : il affaiblit la bête sans jamais la tuer (coups non mortels, le filet l'affaiblit et la calme), puis la capture.
- **Monture relâchée** : c'est un fennec du clan qui vient la prendre et la monter (le scarabée ne reste plus sans conducteur).
- **Montures sans maître** : une gerboise, un scarabée ou un scorpion sellé dont tous les fennecs sont partis (plus aucun à 16 blocs) se prend à main nue (clic droit) : il devient à toi.
- **Embuscade plus calme** : les fennecs encerclent d'abord, un voleur tente sa chance sans blesser, et ils n'attaquent que si tu réagis. **Rançon** : 5 émeraudes (clic droit sur l'un d'eux) = trois jours de paix. **Réputation** par joueur (survit à la mort) : commerce +, tuer un fennec −. À partir de « Ami du clan », plus d'embuscade et de meilleurs prix.
- **Sacoche du contrebandier** (3 cuirs + ficelle + sable) : tant qu'elle est dans l'inventaire, les fennecs ne flairent plus tes richesses.
- **Marchand** : vraie fenêtre de commerce (thème désert). Son étal : les bêtes capturées par le clan, une cage vide, un oeuf de scorpion. Une case pour lui vendre tes bêtes en cage. **Cours du jour** par espèce qui bougent chaque jour et selon ce que tu achètes ou vends. Prix réduits pour les amis du clan.
- **Armes** : l'éclaireur (arc à gauche) et le marchand (lanterne à gauche) tapaient à mains nues. Ils ont maintenant une dague / un khanjar dans la main droite et une attaque à la dague.
- **Scarabée de caravane** : tente plus grande et plus haute (toit à deux pans, murs de toile, mât central et fanion). Le scarabée du **marchand** porte un **pavillon de soie pourpre et or** à toit en bulbe, tapis drapés, lanternes et bannière : on le reconnaît de loin.
- Modèles : `python3 outils/fennecs/fabriquer.py`.

## Félins : retour de test (Onyx)

- **Lame du Serment** refaite : une **tigresse noire, reine de guerre** (plus de confusion avec le roi). Couronne de lames de bronze,
  panache de crins rouges, une seule grande épaulière, demi-cape, cuirasse à lamelles, anneaux de bronze à la queue.
  Son sabre dort au fourreau sur sa hanche : elle le **dégaine** quand elle se bat (et le garde en main tant que le combat dure), puis le rengaine.
- **Roi-Sombre** vraiment royal : crinière grisonnante, grande couronne d'or noirci à fleurons et gemmes de braise, haut col de cour,
  manteau de velours rouge à traîne, col de fourrure mouchetée, chaîne d'office et sceptre à orbe de braise.
- **Armes en main** : le couperet du Garde, l'épée du Paladin et le sabre sont maintenant tenus lame en avant, et suivent le bras pendant
  l'attaque (avant, la lame longeait l'avant-bras et ils semblaient frapper à mains nues). Nouveau coup de sabre en diagonale.
- Nouveau **rugissement** quand un félin prend une cible.

## Retours du test du 2 décembre

- **Crash** du mini-squelette à bombe (près de la Salse macabre) : l'os de la tête s'appelle « Head » dans le modèle, le code cherchait « head ». Corrigé, avec une sécurité (même chose pour la Reine des squelettes).
- **Porcins v1 et v2** : les armes sont maintenant tenues lame / tête vers l'avant (vers la cible). Le lancer du harpon (Harponneur, Hure-Traqueur) est plus court, rejoué à chaque tir, et le projectile part quand le bras se détend.
- **Archère de l'Aube** : vraie animation de tir à l'arc (bras gauche tendu, arc vertical, corde tirée jusqu'à la joue) ; l'arc est droit au repos ; la flèche part au lâcher.
- **Dragon d'Eau** : ne vole plus et ne jaillit plus hors de l'eau (il peut toujours sortir sur la berge).
- **Dragon d'Acier** : vol bien plus rapide (2,6 au lieu de 1,85 ; charge et piqué aussi plus rapides).
- **Dragon de Sable** : mis « couché / rester ici », il descend se poser au sol ; il redécolle quand on le monte.
- **Rats** : un vautour avec un rat sur le dos vole et attaque en l'air (avant, Minecraft laissait le rat le piloter au sol).
- **Kobolds** : celui qui frappe le clan en porte la rancune une minute, même avec le Cœur du Grand Yéti (avant : 5 secondes, puis ils suivaient sans frapper).
- **Fennecs** :
  - le trappeur cherche plus souvent et plus loin, et capture toute bête sans surveillance : bêtes du désert, chevaux, Dromaxe, moutons verdoyants, bétail… Jamais les boss, les dragons, les peuples, une bête montée ou nommée, ni une bête apprivoisée si un joueur est à moins de 24 blocs ;
  - les montures en trop (plus que de fennecs à pied) sont mises en vente chez le marchand au lieu d'errer ; l'enclos garde 10 bêtes ;
  - le clan reste dans un rayon de 24 blocs autour du chef (ou du marchand), et le marchand suit le chef ;
  - les montures du clan ne se montent plus et ne s'apprivoisent plus : essayer, c'est un vol, le clan attaque. On les achète au marchand (une bête achetée est à toi en sortant de la cage) ;
  - rançon : effet « Paix des fennecs » qui montre les 3 jours de paix ; message plus clair (5 émeraudes en main, clic droit).
- GitHub : les .jar compilés ne sont plus gardés que 7 jours (l'espace était plein).

## Caméra des montures et poste du char

- **Caméra** : sur une grande monture (dragons, grand vautour, papillons géants, mammouths…), la vue F5 recule selon la taille de la bête (jusqu'à 14 blocs de plus, les murs l'arrêtent toujours). En 1re personne, la caméra monte un peu pour voir par-dessus la tête de la bête, sans bouger le modèle du joueur.
- **Char des sables** (et chars pirates) : le poste de pilotage est décalé à gauche, sur un plancher en débord ; la voile ne coupe plus la vue du pilote. Le passager reste au milieu.

## Dragon Squelette : nouvelles attaques

En plus du souffle, du piqué, de la cachette dans les nuages, de la saisie en vol, de la morsure et du coup de queue :
- **Coup de cornes** : il baisse la tête, gratte le sol (flammes d'âmes aux naseaux), puis charge tout droit. Ce qu'il touche est projeté loin. S'il percute un mur, il est **assommé** quelques secondes et prend 50 % de dégâts en plus : attire-le contre une paroi.
- **Le sol se fend** : il se cabre, abat ses pattes avant (petit cratère), puis une fissure court dans le sol jusqu'au joueur en cassant les blocs et en projetant en l'air. Écarte-toi de la ligne.
- **Rase-mottes** : en vol, il fond en biais sur le joueur, griffes en avant, puis remonte de l'autre côté. Il peut t'attraper au passage.
- **Saisie au sol** : de près, il peut aussi te happer au sol et t'emporter dans les airs (frappe-le pour qu'il lâche).
- Nouvelles animations « horns » (charge) et « stomp » (cabré) dans `outils/dragon_royal/animations.py`.
- Tout cela vaut aussi pour l'ancien nom « Dragon Squelette Royal ». La monture apprivoisée ne change pas.

## Agriculture façon Agricraft
- **10 nouvelles plantes** (4 stades chacune), onglet créatif « Agriculture » :
  - de base (graines en arrachant les herbes hautes, selon le biome) : avoine dorée, tomate rubis, lavande, piment de braise ;
  - hybrides (croisement) : courge lanterne (éclaire quand elle est mûre), sauge d'argent, belladone, lys de givre ;
  - rares (croisement d'hybrides) : orchidée arcanique, rose-dragon.
- **Graines à qualités** (Vigueur, Récolte, Résistance, de 1 à 10), visibles dans l'infobulle : pousse plus vite, récolte plus grosse, qualités mieux transmises.
- **Tuteur** (2 bâtons) : posé sur une terre labourée ; un 2e tuteur dessus le rend « croisé ». Entre deux plantes mûres, une pousse y naît :
  copie d'un parent (souvent meilleure) ou nouvelle espèce si le duo est une recette. Accroupi main vide : on retire la croix.
- **Loupe d'herboriste** : clic droit sur une plante (stade, qualités) ou sur un tuteur croisé (ce qu'il peut donner).
- Clic droit sur une plante mûre : on cueille, elle repart du premier stade. On la casse pour récupérer sa graine.
- Plats (pain et bouillie d'avoine, soupe de tomate, chili de braise, soupe de courge) et 6 tisanes/élixirs à boire.
- **Plantes déjà présentes redessinées** (mêmes blocs, rien ne se perd dans les mondes existants) : ortie, mandragore, chèvrefeuille,
  fleur de lune, fleur d'étoile, gingembre, menthe, pissenlit, plante du dragon, riz, tige d'or, salade, plantain, et leurs ~40 objets.
  Noms corrigés (« Fleur d'étoile », « Pissenlit »...).
- Le squelette fermier sait planter et récolter les nouvelles plantes.
- Nouveau chapitre « Agriculture » dans le guide (croisements, qualités, plats, élixirs).
- Outils : `outils/agriculture/` (dessins des plantes et objets, `fabriquer.py`, `apercus.py`).

## Agriculture, 2e partie : le potager et l'herboristerie
- **15 plantes du potager** (4 stades) : fraisier, myrtillier, oignon, ail, chou, maïs, haricot, radis, orge, cotonnier, lin, camomille,
  et par croisement théier (camomille + menthe), houblon (orge + chèvrefeuille), vigne (myrtille + fraise).
- **Cuisine** : confiture, tarte aux myrtilles, soupe à l'oignon, pain à l'ail, soupe au chou, pop-corn (four), pain de maïs, cassoulet,
  salade de radis, galette d'orge, riz sauté, tisane de camomille, thé, jus de raisin. Coton et lin : ficelle, laine, toile.
  Nouvelles recettes pour la bière (orge + houblon), la tarte aux fraises et le coq au vin (raisin).
- **Outils** : faucille (récolte 3x3), arrosoir (20 arrosages 3x3), sac de graines (range les graines avec leurs qualités, sème en 3x3),
  herbier (note les 39 plantes ramassées, par joueur).
- **Engrais des peuples** (un stade + une qualité, max 6) : fumier (montures, vaches, chevaux), cendre de dragon (dragons légendaires),
  compost verdoyant (feuilles + poudre d'os), guano de rat (rats).
- **Terreau fertile** : terre + compost ; à la houe, toujours humide, incassable en sautant, plantes du mod 1,5 fois plus rapides.
- **Ruche d'herboriste** : avec 3 fleurs/plantes autour, se remplit de miel (fleurs, lavande ou arcanique selon les plantes) et fait pousser les cultures voisines.
- **Alambic d'herboriste** (sur un feu) : distille les plantes en essences de vie, feu, givre, arcane, ombre (ingrédients de magie).
- **Chaudron d'herboriste** (sur un feu, rempli d'eau) : 3 ingrédients, 3 doses. Les élixirs (sauge, belladone, givre, arcanique, dragon)
  se font maintenant ici, plus le nouveau philtre de vie.
- Graines, engrais et récoltes dans les coffres des villages, donjons, mines, épaves, avant-postes et manoirs.

## Agriculture, 3e partie : grandes plantes et vergers
- Maïs, houblon, vigne, haricot et cotonnier montent sur 2 blocs à partir du 3e stade (il faut de l'air au-dessus).
  Le haut suit le bas : clic droit, faucille, engrais et loupe marchent sur les deux moitiés ; casser le haut casse la plante.
- 5 arbres fruitiers : cerisier, oranger, citronnier, pêcher, poirier. La pousse grandit (poudre d'os possible) en un petit arbre rond.
  Les feuilles fleurissent, portent des fruits verts puis mûrs : clic droit pour cueillir. Elles se fanent si on coupe le tronc.
- Pousses : 1 chance sur 150 en cassant des feuilles vanilla, 1 sur 20 en cassant les feuilles fruitières, et dans les coffres.
- Fruits : cerises, orange, citron, pêche, poire. Recettes : jus d'orange, limonade, tarte aux cerises, compote de poires,
  salade de fruits, pêches au miel, et une 2e recette de tarte au citron (avec un vrai citron).
- Les arbres entrent dans l'herbier ; leurs feuilles comptent comme des feuilles (compost verdoyant).

## Magie élémentaire : 9 éléments, 90 sorts
- Nouveau **Grimoire des Arcanes** (livre + essence d'arcane + lingot d'or) : il garde le mana de la magie élémentaire.
  Il faut l'avoir sur soi pour lancer un sort et pour que le mana remonte. La nécromancie garde son mana sur le bâton.
- 9 éléments : eau, air, terre, feu, obscur, lumière, plante, foudre, glace. 10 sorts chacun, en 4 rangs (Novice, Adepte, Maître, Ultime).
- **Apprendre** : le grimoire d'un élément (livre + cristal + essence) ouvre l'école. Le parchemin (papier + encre + essence)
  apprend le prochain sort Novice. Les parchemins anciens (élémentaires, peuples, coffres) apprennent un sort Adepte ou Maître.
  Les pages légendaires (boss) apprennent un sort précis, dont les Ultimes. Pour un rang, il faut connaître 2 sorts du rang d'avant.
- **Lancer** : Z (maintenir) ouvre la roue de 8 sorts, on relâche sur le sort voulu ; C lance. Clic droit sur le Grimoire des Arcanes :
  tous tes sorts, et tu ranges ceux de la roue (clic sur un sort puis une case, ou touches 1 à 8).
- **Réductions** : jusqu'à -35 % de mana selon la maîtrise (à force de lancer), le peuple (tortues pour l'eau, coeur des kobolds
  pour la glace, tenue de nécromancien pour l'obscur) et l'élément de coeur (le premier appris).
- Les sorts suivent Minecraft : le feu est plus fort dans le Nether, la foudre sous l'orage, la glace dans le froid,
  l'obscur la nuit, la lumière le jour, la plante sur l'herbe, l'eau sous la pluie ou dans l'eau.
- Effets visibles : cercles magiques, rayons, bulles, ailes, auras, souffles, tornades, et des créatures faites de blocs
  (golem, titan, ent, plante carnivore, sentinelle de givre, double d'ombre, esprit du yéti).
- Aucun sort n'abîme les constructions : murs, piliers, glace, lianes et cratères disparaissent tout seuls.
- Agriculture : Croissance, Floraison, Bénédiction (champ béni qui pousse plus vite), Appel de la pluie, Sillons (labour).
- 9 cristaux à trouver en minant selon le biome, ou sur les élémentaires. 4 nouvelles essences : rosée, brise, argile, solaire.
- Commande de test (op) : `/magie tout`, `/magie element <id>`, `/magie mana`, `/magie recharge`, `/magie oublier`.

## Tambour des tortues jouable
- Le clic droit ne lance plus la musique : il ouvre une interface en forme de carapace de tortue.
  7 écailles = 7 sons de percussion (Cœur, Tonnerre, Écaille, Coquille, Grelot, Souffle, Ressac).
  On joue à la souris ou avec les touches G S D F H J K (même place en AZERTY et QWERTY), ou 1 à 7, Espace = Cœur.
  Maj ou clic droit : la note plus aiguë. Les autres joueurs autour entendent ce qu'on joue.
- Carnet des chants (à droite) : jouer une suite de notes sans pause de plus de 2,5 s déclenche un chant.
  Carapace (résistance), Pas de la Tribu (vitesse + saut), Battement du Cœur (régénération), Tambour de Guerre
  (force + monstres qui brillent), Berceuse du Rivage (monstres lents et faibles), Danse de la Pluie (pluie ou soleil).
  Les effets touchent tous les joueurs à 16 blocs. Chaque chant a un temps de repos (1 à 5 min).
- Base réutilisable : `musique/Instruments.java` décrit les instruments ; un nouvel instrument = une nouvelle description.

## Armes et armures, lot 1 : squelettes et nécromancie (style dark fantasy)
- Nouvelles textures (256x256, modèles inchangés) pour 5 armes : Épée Squelettique (os vieilli, poignée en cuir, crâne aux yeux rouges),
  Charognarde (fer rouillé, fil ébréché, sang séché, garde en os), Hache Mortuaire (fer noirci, rune pourpre, épines d'os, manche en bois sombre),
  Galop macabre (hampe en vertèbres, rondelle de fer runique), Les Jumelles Trancheuses (lames d'obsidienne au fil incandescent, garde en or terni).
- Nouvelles textures pour 3 armures : squelettique de base, squelettique, guerrier nécromancien (fer noirci, ornements d'os, rune au plastron).
- Outils : `outils/armes_armures/` (aperçus, peinture 3D des textures, planches avant/après).

## Le peuple des Grues de lumière (les Gruidés)
Grands échassiers nobles, maîtres de la magie de lumière. Plumage blanc (rose pour le flamant), robes blanches brodées
d'un soleil, et des plumes de vol en métal précieux qui disent le rang. Œufs dans l'onglet « Grues de lumière ».
- **Cuivre (le peuple)** : Lancier de Cuivre (héron à aigrettes, longue lance), Scribe de Cuivre (ibis, trait de lumière, soigne les siens).
- **Argent (la noblesse)** : Gardien d'Argent (cigogne, écu au soleil et glaive), Oracle d'Argent (flamant, halo, lance solaire, égide dorée sur les siens).
- **Or (la haute cour)** : Paladin d'Or (grue royale couronnée, grande épée, éclat solaire à chaque coup),
  le Souverain de l'Aube (grande grue blanche, soleil d'or dans le dos, colonne de jugement, soigne la colonie).
- Neutres envers le joueur ; ils chassent les morts-vivants à vue (dégâts doublés, feu). Toute la colonie défend celui qu'on frappe.
- 4 plumages par rang (neige, ivoire, perle, aurore). Butin : essence solaire, et parfois un cristal d'aube pour la haute cour.
- Modèles, textures et animations : `python3 outils/grues/fabriquer.py` ; aperçus : `outils/grues/voir.py`.

## Nains : le clan de Forge-Noire (premiers modèles)
- **Six rangs** de nains dark fantasy : petits (1,4 à 1,8 bloc) mais très larges, grosse tête au nez fort, sourcils broussailleux, grande barbe (tresses à anneaux d'or), fer noirci à filets d'or, bordeaux, et des **runes de braise qui luisent** dans le noir.
  - **Fouisseur des profondeurs** : calotte à lanterne, tablier de cuir, pioche de guerre, sac de minerai luisant.
  - **Gardien de pierre** : armure de plaques runique, heaume à masque, grand bouclier rond (runes et umbo de pierre), marteau.
  - **Arbalétrier des remparts** : chapel de fer, lunettes de forge, brigandine, arbalète lourde (carreaux qui repoussent).
  - **Runiste de la terre** : robe lourde, couronne d'éclats de pierre, tablettes gravées, bâton au monolithe flottant. Il abat son bâton : des **crocs de pierre** jaillissent sous la cible (lenteur), et le clan autour gagne Résistance.
  - **Brasseur de guerre** : gros ventre, tonneau dans le dos, chope et maillet. Au combat il boit et fait boire : Force et Résistance au clan, il se soigne, la nausée pour l'ennemi proche.
  - **Le Thane de Forge-Noire** : couronne d'or et de fer, manteau de fourrure, cape bordeaux, grande hache runique. Un coup sur trois fait jaillir la pierre autour de sa cible.
- 4 pelages : roux, jais, acier, cendre.
- Ils n'attaquent jamais les premiers ; frapper l'un d'eux met tout le clan autour (20 blocs) contre toi.
- Pour l'instant : œufs dans l'onglet « Clan des nains » (pas encore d'apparition naturelle). À venir : forteresses, minerais vivants, bière, runes, maîtrise de la magie de terre.
- Modèles faits par `outils/nains/fabriquer.py` (aperçus : `outils/nains/voir.py`).

## Nouveau peuple : les Flamboyants (premiers modèles)

- **Une troupe de bal nomade d'oiseaux de feu**, à la manière du flamenco et du carnaval italien : grands, fins, cambrés, la poitrine
  en avant, de très longues rectrices qui traînent et ondulent derrière eux. Couleurs chaudes : rouge, orange, or, noir.
  - **Danseuse de Braise** (cardinal rouge) : masque noir, haute huppe, robe flamenca à volants à pois et petite traîne, châle à franges,
    peigne d'or, deux éventails à lames. Elle tourne sur elle-même et touche tout autour.
  - **Duelliste Coq-de-Roche** : grand disque de plumes orange sur la tête, boléro brodé d'or à épaulettes, ceinture de soie,
    cape sur le bras, rapière. Il se fend (gros dégâts, repousse).
  - **Ménestrel aux Six Brins** (paradisier) : velours noir, plastron chatoyant, six fils à médaillons sur la tête, tutu de plumes,
    mandoline. Sa musique donne force et vitesse à la troupe, et étourdit l'ennemi (nausée, faiblesse).
  - **Voltigeuse aux Rubans** (astrapie) : deux immenses rectrices blanches à bout de flamme, robe courte qui tourbillonne,
    bâtons à rubans de feu. Elle tourne et enflamme.
  - **Charmeuse Masquée** (paradisier superbe) : cape de velours noir dressée en éventail derrière la tête, sourire bleu
    chatoyant, loup vénitien d'or, robe fourreau, rose de braise. Pétales de feu, et son charme ralentit et aveugle.
  - **La Diva Écarlate** (paradisier rouge, cheffe) : tête d'or, gorge émeraude, diadème, peigne et mantille, cascade de plumes rouges
    des flancs, deux longs fils, robe à grande traîne, éventail d'or. Un coup sur trois : cercle de flammes autour d'elle.
- 4 plumages par caste. Ils dansent au repos (bras en couronne, hanches, demi-tours), marchent en chaloupant, ne craignent pas le feu.
- Ils n'attaquent jamais les premiers ; frapper l'un d'eux met toute la troupe autour (24 blocs) contre toi.
- Pour l'instant : œufs d'apparition dans l'onglet « Troupe flamboyante » (pas encore d'apparition naturelle).
- Modèles : `python3 outils/flamboyants/fabriquer.py` (aperçus : `outils/flamboyants/voir.py`).

## Peuple des elfes de la Sylve (1re étape)
- 5 rangs (onglet « Elfes de la Sylve ») : Sentinelle des Sylves (archère, arc de bois vivant), Gardien des Ronces (armure et écu d'écorce,
  lame-feuille, pare souvent, ronces qui empoisonnent), Semeuse (druidesse de la plante : racines qui clouent au sol, soigne les siens),
  Chevalier-Cerf (heaume à bois de cerf, lance, toujours sur sa biche), la Dame de la Sylve (souveraine, 200 PV, couronne de bois fleuris :
  à mi-vie, deux Gardiens sortent du sol).
- 4 pelages = les 4 saisons (printemps, été, automne, hiver) : tout un bois (région de 128 blocs) a la même saison.
- Neutres : ils n'attaquent jamais le joueur les premiers, mais chassent les monstres. Frapper un elfe met tous les elfes autour contre soi.
- Lien avec l'agriculture : hors combat, la Semeuse fait pousser les cultures, pousses et plantes du mod autour d'elle ; elle laisse des graines.
- Biche des Sylves : monture (4 robes, la blanche est rare). Apprivoisement avec des fruits (pomme, baies, carottes, fruits du mod), jamais de viande.
  Selle, puis coffre : caparaçon et sacoches. Sprint = galop. Une biche sellée appartient aux elfes.
- Apparition : forêts de fleurs (plus souvent), forêts de bouleaux, forêts et forêts sombres (rarement), de jour comme de nuit.
- Magie : les elfes donnent parfois un parchemin ancien de la plante ; la Dame donne la page « Éveil de la forêt ».
- Outils : `outils/elfes/` (modèles, textures, animations, aperçus).

## Magie élémentaire, 2e partie : corrections après les tests en jeu
- **Créatures, blocs et eau invisibles** derrière certains sorts (vague, tourbillon, sanctuaire...) : les voiles transparents
  des sorts cachaient ce qui était derrière. Ils ne cachent plus rien.
- Les sorts touchent maintenant **toutes les créatures** (animaux et créatures du mod compris), pas seulement les monstres.
  Restent protégés : les joueurs, les bêtes apprivoisées, les invocations, la monture, et les villageois et golems de fer
  tant qu'ils ne t'attaquent pas.
- **Pilier** : ne duplique plus les minerais (la matière vient toujours d'un bloc commun). Casser un bloc posé par un sort ne
  donne plus rien, pour tous les sorts.
- **Sables mouvants** : les créatures s'enfoncent vraiment dans le sol et étouffent. **Séisme** : une onde soulève le sol
  en anneau et la caméra tremble. **Poing de roc** et **Pluie de stalactites** : dégâts de zone à l'impact.
- **Courant** : vise enfin les leviers et boutons (petits blocs), et ouvre aussi les portes et trappes en fer.
- **Croissance** : marche sur les anciennes plantes du mod (menthe, riz, gingembre...). **Pousse d'arbre** : marche avec
  les pousses vanilla et celles du mod (la visée traversait les pousses).
- **Mur de ronces** : 2 rangs de 13 blocs, 2 de haut. **Décharge** : plus forte, portée 6, l'arc saute sur 2 créatures.
  **Champ statique** : zone bien plus grande. **Souffle du dragon** : plus de dégâts, et visible aussi en première personne.
- **Chaleur intérieure** : aura de braises visible ; les créatures qui t'approchent prennent feu.
- **Grande marée** : ne crée plus d'eau pour toujours (elle inondait le monde).
- Effets visibles : vague faite de vraie eau animée, mur de flammes et souffle du dragon en vraies flammes, mains d'ombre
  qui sortent du sol, feu follet et boule de foudre bien visibles en plein jour (avec des arcs électriques), ailes en plumes
  bien placées dans le dos.
- Plus épique : un cercle runique s'ouvre aux pieds à chaque sort, la caméra tremble pour les grands sorts, les météores et le titan.
- **Grimoire** refait comme un vrai livre ouvert : rubans des éléments, sorts sur la page de gauche, détail du sort sur la page de droite
  sous un cercle runique, roue sertie sous le livre. Molette ou flèches pour changer d'élément.
- Météo et heure : Appel de la pluie, Colère du dieu dragon, Appel de la nuit et de l'aube marchent aussi dans les dimensions
  du mod qui ont un ciel.
- Pour les développeurs : `gradle runClient -Pessai=1` lance un essai visuel (le jeu lance chaque sort et prend des captures),
  utilisé sur GitHub par « Essai visuel des sorts ».
- Pousse d'arbre et Courant : plus besoin de viser au pixel près, une pousse ou un levier à moins de 2,5 blocs du regard est pris.
- Double d'ombre : le double apparaît à côté de toi (il ne bouche plus la vue).
- Grimoire : le cercle runique est bien transparent derrière le texte, le filet qui barrait la ligne d'affinité est retiré.

## Dragons : retours de test du 7 décembre, et icônes des onglets
- **Dragon d'Eau** : la queue ondule maintenant de haut en bas (comme une baleine), à la nage, au repos, en rampant et en planant
  (avant : de gauche à droite comme un poisson). Généré par `outils/dragons/anim_eau.py`.
- **Dragon d'Acier, ailes-rasoirs** : en vol, le bord de ses ailes déployées (jusqu'à 6 blocs de chaque côté) tranche ce qu'il touche.
  Les dégâts suivent sa vitesse réelle (même quand c'est le cavalier qui pilote) : 3 au ralenti, jusqu'à 32 à pleine vitesse.
  La victime est projetée vers l'extérieur de l'aile ; étincelles au bout des ailes quand il va vite.
- **Crachats de tous les dragons** (Feu, Glace, Eau, Sable, Doré, Simoun, Vouivre, Wyverne, et le dragon royal monture) :
  le jet porte 15 blocs plus loin, et il est plus large (la zone touchée grandit plus vite avec la distance).
- **Onglets du mode créatif** : nouvelles icônes dessinées (têtes) pour Kobolds, Nains, Porcins, Cours félines, Elfes de la Sylve,
  Grues de lumière et Troupe flamboyante (avant : des objets de Minecraft).

## Elfes : œufs d'apparition et Arc de la Sylve à glyphes
- Les œufs d'apparition des elfes et de la biche ont maintenant leur texture (il manquait leurs modèles d'objet).
- Arc de la Sylve (onglet Elfes de la Sylve) : un arc dans lequel on grave jusqu'à 3 glyphes. Chaque flèche porte leurs effets.
  Graver : l'arc en main, un glyphe dans l'autre main, Maj + clic droit. Retirer le dernier : Maj + clic droit, autre main vide.
  Deux fois le même glyphe = effet plus fort.
- 8 glyphes : Ronce (poison, lenteur), Racines (cloue au sol), Floraison (fait pousser les plantes où la flèche tombe),
  Éclat (+2 flèches en éventail), Luciole (fait briller les créatures autour), Bourrasque (projette), Sève (te soigne), Spores (nuage empoisonné).
- Recettes : arc = arc + 2 feuilles + 3 ficelles ; glyphe vierge (x2) = émeraude + 4 feuilles ; chaque glyphe = glyphe vierge + baies sucrées,
  bûche de chêne, poudre d'os, silex, poudre de glowstone, plume, fiole de miel ou champignon brun.
- Les Sentinelles laissent parfois un glyphe ; la Dame de la Sylve laisse son arc et deux glyphes.

## Squelette fermier : totem fantôme, retour après la mort, plan du champ
- Le totem n'est plus un pilier d'os + crâne : c'est un crâne fantôme (hologramme d'âme bleu-vert) qui flotte au centre du champ,
  avec un cercle runique au sol et un fin rayon d'âme. Les anciens totems en blocs sont remplacés tout seuls.
- Si le fermier meurt, son âme retourne au totem : il réapparaît 5 secondes plus tard, avec son sac (rien ne tombe par terre).
- Clic droit sur le totem : le **plan du champ**, une grille 9 × 9 vue du dessus. Chaque case montre ce qui pousse (barre de pousse,
  point doré quand c'est mûr) et le plan choisi. Sélection : clic, glisser (rectangle), Ctrl ou clic droit (ajouter/retirer), Maj (étendre),
  Ctrl+A. Puis une graine ou un ordre : Libre (comme avant), Ne pas toucher, Laisser vide, Croisement. « Figer l'existant » garde ce qui pousse.
  Boutons Invoquer/Rappeler, Réserve, Renvoyer. La grille se met à jour toute seule.
- Le fermier suit le plan : il arrache ce qui n'est pas la bonne graine, sème la graine choisie (en gardant ses qualités),
  pose les tuteurs croisés et ne récolte pas les plantes parents tant que le croisement attend sa pousse ; il cueille la pousse quand elle est mûre.
- Accroupi + clic droit sur le totem : la **réserve** (18 cases) où il se sert : houe (il bêche plus vite selon la houe, à mains nues c'est lent),
  faucille (récolte en 3 × 3), arrosoir (arrose 3 × 3, la plante pousse bien plus ; il le remplit à l'eau près du champ),
  engrais du mod (améliore les qualités), poudre d'os, tuteurs, graines. Les outils s'usent.
- Les tuteurs ne se perdent plus à la récolte (ils restaient, ou tombaient dans le sac).
- Accroupi + coup sur le totem : le détruire (la réserve tombe, le fermier n'a plus de champ).

## Apiculture, herbier illustré et alambic réparé

- **Alambic d'herboriste** : il a enfin sa fenêtre (plantes, fioles vides, essences), une cuve visible et un voyant de chaleur.
  Chauffé par tout feu, feu de camp allumé, lave, magma ou four allumé (aussi à travers une dalle ou une grille).
  Toutes les fleurs (vanilla et du mod) donnent une essence. Les entonnoirs marchent.
- **Ruche d'herboriste** façon Forestry : reine + mâle attrapés au **filet à insectes**, 15 espèces selon la région
  (prés, forêt, neiges, désert, jungle, marais, sanctuaire verdoyant, Nether, bourdon, papillon, ver à soie, luciole...)
  et 3 croisements (arcanique, impériale, draconique). Climat, humidité, heure, pluie, entrée dégagée, fleurs (quantité et
  variété) et ruches voisines changent la production. Cadres, rayons, 7 miels, cire, gelée royale, soie, écailles, poussière de luciole.
  Les insectes pollinisent les cultures et ressèment les fleurs.
- Les fleurs du mod (iris, hibiscus, plumbago, aval vivant, fleurs du sanctuaire...) comptent comme fleurs pour les ruches
  du mod **et** pour les abeilles de Minecraft.
- **Herbier** : vrai livre illustré, onglets Plantes et Insectes, fiche de chaque découverte.

## Magie élémentaire, 3e partie : retours en jeu

- Grimoire : il se réduit pour tenir dans l'écran (rubans et roue toujours visibles), marges plus larges sur les pages, et il tourne les pages quand un élément aura plus de 10 sorts (flèches ◀ ▶, haut/bas ou page préc./suiv.).
- Plus de recharge (seulement ½ s entre deux lancers du même sort) et plus d'essence ni de cristal à consommer : le mana seul limite.
- Roue de 10 sorts (les anciennes roues gardent leurs sorts). Touches 1 à 9 et 0 dans le grimoire.
- Nouvelles touches X / V : sort précédent / suivant de la roue, sans l'ouvrir (réglables dans les contrôles).
- Mur de flammes, vague et les autres sorts orientés partent bien dans la direction du regard.
- Souffle du dragon : portée doublée (14 blocs), un peu plus de dégâts.
- Appel de la pluie : s'il pleut déjà, il chasse les nuages et ramène le beau temps.
- Nouveau fichier MAGIE.md : audit des sorts (types, effets, anciennes recharges) et idées pour la suite.

## Alambic, arc elfe, char des sables, chaudron, icône kobolds

- **Alambic d'herboriste** : la « Fiole vide » du mod est acceptée (avant, seule la bouteille en verre de Minecraft marchait, donc rien ne se remplissait). Les 4 nouvelles essences (rosée, brise, argile, solaire) s'affichent dans la cuve et dans l'herbier.
- **Arc de la Sylve** : texture retournée dans le bon sens ; il est tenu comme un arc normal (il ne pointe plus vers le ciel).
- **Char des sables** (et chars pirates) : le pilote est maintenant à l'avant, devant le mât ; la voile est derrière lui, la vue est libre. Le passager reste à l'arrière. En F5, la caméra recule et monte pour voir par-dessus la voile.
- **Chaudron d'herboriste** : clic droit main vide = explication dans le tchat (les 4 étapes, où il en est, et toutes les recettes). La fiole vide du mod marche aussi pour récupérer les potions.
- **Onglet des kobolds** : nouvelle icône tête de loup. L'ancienne icône lézard est gardée pour les futurs hommes-lézards.

## Plats posés : 4 parts, nouveaux modèles, crafts

- **19 plats posables refaits** (pain, brioche, croissants, pains au chocolat, éclairs, pizza, 3 tartes, poulet rôti, coq au vin, coupe de glace, donuts, crêpes, camembert, croque-monsieur, macarons, religieuses, sandwichs).
- **Ils se mangent en 4 parts** comme le gâteau : chaque clic droit mange une part et le modèle change (tranche coupée côté joueur, croissant ou macaron en moins, sauce qui baisse dans la cocotte…). Avant, un clic mangeait tout le plat pour presque rien (+2).
- Valeurs par part : de 2 (pâtisseries) à 5 (poulet, coq au vin). La coupe de glace éteint toujours le feu. La cocotte vide rend un bol.
- Un plat entier se ramasse en le cassant ; entamé, il est perdu. Il doit être posé sur un bloc solide. Empilables par 16.
- **Nouveaux modèles et textures** (assiettes en faïence, planche à pain avec couteau, pelle à pizza, cocotte en fonte, boîtes…), fabriqués par `outils/aliments/fabriquer.py`.
- **Crafts** : le pain de campagne n'en avait pas → 3 pains + 1 dalle en bois. Pizza à la tomate du potager (3 blé, 2 tomates, porc cuit, champignon). Les plateaux de croissants et pains au chocolat sont maintenant dans l'onglet créatif.
- Noms en français propre (Tarte aux fraises, Poulet rôti, Boîte de macarons…).

## Char des sables : siège à gauche, au centre ou à droite

- Clic droit sur le char avec un **bâton** : le siège du pilote passe au centre, à gauche puis à droite. Le joueur (et donc sa caméra) est toujours assis sur le siège. Le pont avant est plus large pour porter les trois places. Pareil pour les chars pirates.

## Nouvelles utilités pour des objets qui servaient peu (crafts)

- 4 guano de rat + 1 charbon de bois → 2 poudres à canon.
- Écailles de papillon → 2 colorants bleu clair ; pétale de givre → 2 colorants cyan ; pétale écarlate → 2 colorants rouges.
- Pollen arcanique → 3 poudres d'os (engrais).
- 2 cendres de dragon + 1 charbon → 3 boules de feu.
- 8 flèches autour d'une baie de belladone → 8 flèches de poison ; autour d'un pétale de givre → 8 flèches de lenteur.

## Char des sables : siège remis à l'arrière

- Le siège du pilote revient à l'arrière, près des roues arrière, comme dans la première version. Les 3 modes restent (bâton : centre, gauche, droite) ; le plancher déborde des deux côtés pour les sièges latéraux. Le joueur et sa caméra sont toujours sur le siège choisi.

## Cuisine (lot 1) : champignons, bûche de culture, plantes-racines, séchoir

- **7 champignons** qui poussent à l'ombre (lumière 12 ou moins) : cèpe et girolle (forêts, sapins), morille (rare, savanes et terres brûlées ; crue, elle rend malade), trompette de la mort (forêt sombre, terres du nécromancien), pied-de-mouton (grottes près de l'eau), champignon des profondeurs (lumineux, tout en bas des grottes : Vision nocturne).
- **Faux-cèpe** : il ressemble au cèpe (même nom), mais empoisonne. Avec une loupe d'herboriste sur soi, la bulle de l'objet dit si c'est un vrai ou un faux ; la loupe sur le bloc aussi. Indice : son pied est rosé.
- **Bûche de culture** (bûche + fumier) : clic droit avec un champignon, il repousse à l'ombre en 2 stades ; clic droit pour cueillir 2 à 4 champignons. Le fumier fait gagner un stade.
- **Séchoir** (3 bâtons + 2 planches) : 4 places. Champignons, raisin, tomate, viandes, poissons (et chair putréfiée → cuir). 2 minutes, plus vite au soleil ou sur un feu, rien sous la pluie.
- **5 plantes-racines** (graines dans les herbes hautes) : panais (lent, aime le froid), betterave sucrière (→ 2 sucres), navet (soigne les montures), topinambour (se répand tout seul), raifort (croisement radis + ail ; sauce au raifort = Force 30 s).
- **Plats** : poêlée de cèpes, omelette aux champignons, fricassée de girolles des elfes, soupe des nains au pied-de-mouton, morilles à la crème, plat noir du nécromancien (rend 400 de mana), soupe d'hiver, purée de topinambour.
- Guide : 8 nouvelles pages dans « Cuisine et plantes ». Dessins faits par `outils/cuisine/fabriquer.py`.

## Cuisine (lot 2) : fumoir, aliments fumés, ration de voyage, pourriture douce

- **Fumoir** (6 briques, 1 feu de camp, 3 bûches) : du bois dessous (bûches ou planches), jusqu'à 4 aliments. 2 minutes.
- **Aliments fumés** : jambon (porc), saumon, poisson (morue), saucisse (mouton, lapin), poulet, bœuf, champignons, viande de dragon (les dragons en laissent maintenant). Ils nourrissent plus et ne pourrissent pas.
- **Bonus du bois** : cerisier = Régénération courte ; cocotier = Respiration 1 min ; bois noir = Résistance 30 s mais petite nausée ; autres bois = rien.
- **Ration de voyage** : aliment fumé + pain + fromage (ou 2 fumés + pain). Nourrit à fond, ne pourrit pas.
- **Pourriture douce** : un aliment frais porté sur soi reçoit une date ; après 6 jours de jeu il devient « rassis » et ne nourrit plus que moitié. Il ne disparaît jamais et n'empoisonne pas. La bulle de l'objet indique « Frais (encore N j) » ou « Rassis ». Fumés, séchés, fromages affinés (tomme, bleu, meule), rations, miels et boissons ne bougent pas.

## Stockage (lot 3) : tiroirs, contrôleur, coffres améliorés, garde-manger

- **Nouvel onglet « Stockage »**.
- **Tiroirs** simple (8 piles), double (2 × 4 piles), quadruple (4 × 2 piles). Chaque case garde un seul type d'objet. La face avant montre l'objet et le nombre. Un seul bloc par taille : il **prend la couleur du bois** des planches utilisées (tous les bois de Minecraft, cerisier, cocotier, bois noir).
- Clic droit = ranger ce qu'on tient ; double clic droit = ranger tous les mêmes de l'inventaire ; clic gauche = prendre une pile (accroupi : un seul). Cassé, le tiroir garde son contenu. Pour casser un tiroir plein : frappe un côté, ou accroupi-toi.
- **Améliorations** (clic droit sur le tiroir) : capacité ×2 fer, ×4 or, ×8 diamant, ×16 mithril ; verrou ; vide-tout. Accroupi main vide : on les reprend.
- **Contrôleur de tiroirs** : relie tous les tiroirs collés (jusqu'à 64). Clic droit range l'objet tenu ; double clic vide l'inventaire dans les tiroirs qui gardent déjà ces objets. Les entonnoirs peuvent le remplir.
- **Coffres** de cuivre (36), fer (54), or (81), mithril (108, résiste aux explosions). **Kits** pour transformer un coffre sans le vider (coffre simple → cuivre → fer → or → mithril).
- **Coffre de guilde** : tous les coffres de guilde du monde partagent le même contenu (en attendant la vraie guilde).
- **Garde-manger** : la nourriture rangée dedans ne rassit jamais.
- Bouton **« Trier »** dans tous ces coffres. Dessins faits par `outils/stockage/fabriquer.py`.

## Cuisine (lot 4) : fromages et affinage en cave

- **Baratte** : seau de lait, puis 5 clics main vide → crème (à prendre avec une fiole) ; un clic de plus → beurre.
- **Lait de brebis** : clic droit sur une brebis adulte avec un seau.
- **Chaudron à fromage** (cuivre, sur un feu) : lait + **présure** → 2 caillés. Présure : les veaux en laissent, ou 2 feuilles d'ortie + une fiole.
- **Moule à fromage** : caillé + moule → fromage frais (le moule est rendu). Fromage frais + moisissure blanche (pied-de-mouton + pain) → camembert jeune ; + champignon des profondeurs → bleu jeune ; 4 fromages frais + cire → meule jeune.
- **Étagère d'affinage** : 4 fromages jeunes. En cave (sous terre, sombre, au frais) : tomme 2 jours, fromage de brebis 2 jours (Vitesse), camembert 3 jours (le camembert posable déjà existant), bleu des cavernes 5 jours (Vision nocturne), meule des nains 7 jours. Hors cave mais à l'ombre : 2 fois plus lent. Trop chaud ou au soleil pendant 1 minute : fromage moisi (→ poudre d'os).
- **Meule des nains** : grosse meule posable, 8 parts.
- Le fromage passe aussi au fumoir (fromage fumé), et sert pour la ration de voyage.

## Boissons (lot 5) : cuve, tonneau, alambic de cuivre, ivresse, vente aux nains

- **Cuve de brassage** : un seau d'eau, puis les ingrédients un par un (clic droit). Si le mélange forme une recette, il fermente 5 minutes, puis on remplit 3 fioles vides. Accroupi main vide : vider la cuve.
- Recettes : bière blonde (2 orge + houblon, Force), bière brune (2 orge grillée au four + houblon, Résistance), bière des profondeurs (2 orge + champignon lumineux, Vision nocturne), 7 hydromels (2 miels : fleurs, lavande, arcanique, givre, ambre, braise, sanctuaire ; l'effet du miel), cidre (3 pommes, Vitesse), cidre maudit (3 pommes macabres : Wither court mais Force), vin (3 raisins, Régénération), saké (3 riz), moût de racine (3 betteraves sucrières ou topinambours), liqueur de morille (2 morilles + sucre).
- **Tonneau de garde** : jusqu'à 16 bouteilles d'une même boisson. Vieille à 3 jours de jeu, légendaire à 10 : effet 1,5 fois puis 2 fois plus long (et plus fort au légendaire).
- **Alambic de cuivre** (grand, sur un feu) : vin ou cidre → eau-de-vie ; moût → alcool de racine (Résistance au feu) ; bière des profondeurs → whisky des profondeurs ; eau-de-vie + cendre de dragon → feu de dragon.
- **Ivresse** (vrai malus) : chaque verre +1, redescend de 1 toutes les 2 minutes. 3 : nausée ; 4 : nausée et lenteur ; 5 : ivre (nausée, lenteur, faiblesse, fatigue, la visée tremble). L'eau et le pain font redescendre. Au réveil après une soirée à 3 ou plus : gueule de bois (faiblesse, lenteur, faim). Le saké et la bière du mod comptent aussi.
- **Vente aux nains** : clic droit sur un nain avec un alcool, une meule des nains ou des morilles → il paie en or, plus cher si l'alcool est vieux (×1,75) ou légendaire (×3) et si le clan a confiance. Les raretés (liqueur de morille, hydromel du sanctuaire, whisky, feu de dragon, meule) font gagner 1 % de confiance, et les plus chères donnent en plus 1 lingot de mithril.

## Nains : enclume runique et runes

- **Enclume runique** (onglet du clan des nains) : enclume + 2 lingots de ferrocendre + 1 éclat runique. Clic droit : on pose une arme, un outil ou une armure et une rune.
- **Mini-jeu du marteau** : un curseur va et vient, on frappe (bouton « Frapper » ou barre d'espace) quand il passe dans la zone dorée. 3 coups par rune, chaque coup plus rapide. 3 coups parfaits = rune niveau III ; 3 points ou plus = niveau II ; sinon niveau I.
- **Emplacements** : 1 rune de base. Bouton « Renforcer » avec 2 lingots de ferrocendre = 2 runes, avec 2 lingots de mithril = 3 runes. « Retirer » rend la dernière rune (son niveau est perdu).
- **11 runes** (2 éclats runiques + 2 ingrédients) :
  - Arme : Tonnerre (foudre sur coup critique), Fracas (coup chargé = onde de choc sur les monstres autour), Braise (feu + use l'armure de la cible), Brise-bouclier (désarme un bouclier levé, perce l'armure).
  - Outil : Filon (mine toute la veine), Galerie (3×3, puis 3×3 sur 2 de fond, puis 5×5), Fonte (minerai déjà fondu), Écho (accroupi : nom, distance et direction du minerai le plus proche). Accroupi, Filon et Galerie ne s'activent pas.
  - Armure (les pièces s'additionnent) : Montagne (moins de dégâts, 45 % max), Racine-de-pierre (moins de recul, plus du tout à 3 niveaux), Ancêtres (sauve de la mort comme un totem, puis se recharge 1 jour, 3/4 ou 1/2 jour selon le niveau).
- **3 pierres runiques à poser** : garde (aucun monstre n'apparaît à 24 blocs, ceux qui approchent à 10 blocs sont repoussés), forge (fours allumés à 4 blocs 2 fois plus rapides), beau temps (arrête la pluie et l'orage).
- Nouveau chapitre « Runes des nains » dans le guide. Fichiers générés par `outils/nains/runes.py`.

## Cuivre : bronze, cuivre qui verdit, objets en cuivre, nouvel Alambic

- **Nouvelles textures** du minerai, du lingot et du bloc de cuivre (« Block de cuivre » devient « Bloc de cuivre »), et du cuivre martelé des alambics et du chaudron à fromage. Les trois passent dans l'onglet « Minerais et métaux ».
- **Bronze** : 3 lingots de cuivre + 1 lingot d'étain = 4 lingots de bronze (et bloc de bronze). Épée, pioche, hache, pelle, houe et armure complète : entre la pierre et le fer (extrait le fer, pas le diamant ; armure comme la cotte de mailles), s'enchante bien.
- **Cuivre taillé** (4 lingots) : verdit tout seul en 4 étapes (taillé, terni, oxydé, vert-de-gris), environ une demi-heure par étape, deux fois plus vite sous la pluie ou contre de l'eau. Cire d'abeille ou rayon de miel : il garde sa couleur. Hache : enlève la cire ou gratte une étape.
- **Lanterne de cuivre** : lumière 15, se pose ou se suspend.
- **Cloche de cuivre** : clic droit ou redstone, les monstres à 32 blocs brillent 15 secondes.
- **Paratonnerre** : la foudre à 48 blocs tombe dessus (pas celle des sorts). Il donne un signal de redstone d'une seconde et gratte une étape de vert sur le cuivre taillé à 3 blocs.
- **Gouttière de cuivre** : posée au-dessus d'un chaudron (normal ou d'herboriste) ou d'une cuve de brassage, elle les remplit d'eau quand il pleut.
- **Plaque de cuisson en cuivre** : entre le feu et l'alambic de cuivre, l'alambic d'herboriste ou le séchoir, la chaleur passe et la machine va deux fois plus vite.
- **Alambic (le premier, sakés/soupes/potions) refait** : fourneau de briques avec bouche de feu, grosse chaudière ronde, chapiteau en oignon, col de cygne qui descend dans un tonneau de refroidissement, bouteille au bec. Plus haut (1,6 bloc) et très différent des deux autres alambics.
- Correction : la recette du chaudron à fromage était mal écrite (ligne de 2 cases) et ne marchait pas.
- Nouvelles pages dans le chapitre « Minerais » du guide. Fichiers générés par `outils/cuivre/fabriquer.py`.

## Livre de cuisine

- **Nouveau livre en jeu : le Livre de cuisine** (onglet Agriculture). Craft sans forme : livre + pain + bol. Clic droit pour le lire, comme le Guide de Lemope (Maj + clic droit relit les pages).
- 7 chapitres : Ingrédients (où trouver champignons, racines, lait, céréales, fruits, miels), Machines (séchoir, fumoir, baratte, chaudron à fromage, moule, étagère d'affinage, cuve, tonneau, alambic de cuivre, alambic et chaudron d'herboriste, ancien alambic, garde-manger : le craft et le fonctionnement de chacune), Plats, Fromages (les 5 étapes), Boissons (toutes les recettes de la cuve et de l'alambic en images, ivresse, vente aux nains), Conserver.
- Le Guide de Lemope montre la recette du livre dans son chapitre « Cuisine et plantes ».
- Pages dans `guide/livre_cuisine.json` et `guide/cuisine_livre/`. L'écran du guide sait maintenant ouvrir plusieurs livres. Icône faite par `outils/cuisine/livre_cuisine.py`. `outils/verifier_guide.py` vérifie les deux livres.

## Retours du 12 décembre 2026

- **Champignons** : cassés en survie, ils tombent enfin (il leur manquait leur table de butin). Pareil pour les pousses d'arbres fruitiers et le contrôleur de tiroirs, qui avaient le même oubli.
- **Mini yéti** : n'apparaît plus tout seul dans le monde (il apparaissait dans tous les biomes). Il ne vient plus qu'avec le Grand Yéti.
- **Élémentaire de terre** : n'apparaît plus dans le Sanctuaire verdoyant. Aucun élémentaire n'apparaît plus naturellement.
- **Autel de la Sylve** (onglet des elfes, l'oubli du plan du 7 décembre) : glyphe vierge + 2 fleurs + os en poudre + 5 bûches. Clic droit : on pose l'arc de la Sylve au centre et les glyphes dans les 3 encoches. Reprendre un glyphe le retire de l'arc. Le Maj + clic droit sur l'arc est retiré. Nouveau chapitre « Elfes de la Sylve » dans le guide. Fichiers générés par `outils/elfes/autel.py`.
- **Onglets créatifs rangés** :
  - « Elementairetabs » est supprimé.
  - « Majbiome » devient « Blocs et décoration » (bois de cerisier, glace, neige, laines, zabutons, tables japonaises…).
  - Nouvel onglet « Créatures » : tous les œufs d'apparition qui étaient dans Majbiome et Elementairetabs, plus les nids et les œufs posables.
  - Nouvel onglet « Armes et armures » : oricron, givrelithe, papillon, épée d'argent éternel, Sombre Destinée, cœur de yéti…
  - Les plats posables (brioche, pizza, tartes…), le beurre, la bière et la tasse de café vont dans « Agriculture et cuisine » (nouveau nom de l'onglet Agriculture).
  - La givrelithe (bloc et objet) va dans « Minerais et métaux ».
- **Icônes d'inventaire** des machines : chaudron et alambic d'herboriste, bûche de culture, séchoir, étagère d'affinage, chaudron à fromage, baratte, cuve de brassage, alambic de cuivre. Avant, leur modèle 3D s'affichait de face et on ne les reconnaissait pas. Icônes générées par `outils/cuisine/icones_machines.py`.
- Le sommaire du guide se resserre tout seul quand il y a beaucoup de chapitres.

## Armure papillon, poteries des tortues et pousse de palmier refaites

- **Armure du papillon** refaite de zéro (modèle et texture) : carapace violette aux reflets bleu-vert, filets d'or, casque à yeux à facettes et antennes, papillon doré sur le plastron, ailes bleues à bord noir et points blancs (4 ailes au lieu de 2 géantes), petites ailes aux tempes, aux hanches et aux chevilles. Les ailes respirent doucement au repos, battent quand on saute et battent vite en vol. Une seule texture pour les 4 pièces, nouvelles icônes. Noms : Casque, Plastron, Jambières et Bottes du papillon. Les statistiques et le vol ne changent pas. Fichiers générés par `outils/armure_papillon/fabriquer.py`.
- **Lanterne de tortue** : lanterne en bois au papier lumineux, toit en carapace de tortue (tête, queue, pattes aux coins).
- **Petite lanterne de tortue** (ancienne « lanternbois », qui avait le même nom) : lanterne de papier avec une tortue peinte, toit de tuiles turquoise.
- **Petit vase des tortues** : terre cuite peinte de 4 tortues, col émaillé turquoise.
- **Jarre des tortues** (l'ancien vase « sans tortue ») : jarre émaillée bleue à vagues, bord et anses dorés.
- **Poterie de la reine des tortues** : grande amphore turquoise et or, tortues couronnées, frise de carapaces, couvercle à couronne, anses à tête de tortue.
- Ces blocs s'affichent maintenant en 3D dans l'inventaire et en main. Fichiers générés par `outils/poteries/fabriquer.py`.
- **Pousse de palmier** : nouvelle texture (noix de coco, petit tronc annelé, palmes), `outils/poteries/pousse_palmier.py`.

## Armure papillon : le vol s'arrête quand on l'enlève

- Avant, on gardait le vol même après avoir retiré l'armure papillon ou mis une autre armure. Maintenant, le vol disparaît dès que les 4 pièces ne sont plus portées (sauf en créatif). Les sorts de vol du grimoire ne sont pas touchés.

## Sèves des arbres et autel des offrandes des elfes

- **Collecteur de sève** (onglet des elfes) : pépite de fer + planche + bol. Se pose sur le flanc d'une bûche et se remplit tout seul (environ 7 minutes, 3 niveaux). Plein, il goutte : clic droit avec une fiole vide pour recueillir la sève.
- **8 sèves**, une par bois, à boire (la fiole revient) : chêne (régénération), sirop de bouleau (nourrit, célérité), résine de sapin (résistance), latex d'acajou (saut), gomme d'acacia (vitesse), chêne noir (vision nocturne), carmin (résistance au feu), biscornue (chute lente). Les bois du mod donnent de la sève de chêne.
- **Autel des offrandes** : 2 fleurs + émeraude + sève de chêne + 5 pierres taillées moussues. Clic droit avec une offrande (Maj + clic : toute la pile) : sève 4 points, miel 3, fruit doré 6, fleur, pousse, fruit ou récolte 1. À 32 points de faveur, les elfes donnent un trésor : émeraudes, diamants, lapis, fioles d'expérience, pommes dorées, glyphes de l'arc, rarement l'arc de la Sylve, une pomme enchantée ou un totem. Clic droit avec autre chose : affiche la faveur.
- 3 nouvelles pages dans le chapitre « Elfes de la Sylve » du guide. Fichiers générés par `outils/elfes/seves.py`.

## Retours du test du 12 décembre (bugs et petits correctifs)

- **Rats : entraide du clan** : quand un rat est attaqué (mousquetaire, chaman, n'importe quel rôle), tous les rats de la tribu à 32 blocs viennent l'aider (avant : 16 blocs, et seulement ceux qui n'avaient rien à faire). Ceux qui chassaient une bête lâchent tout si c'est un joueur qui attaque. Les autres peuples sauvages ne se mêlent plus des combats des rats.
- **Lances plus longues** : la Lance Oricron, la Reine des Os, le Galop macabre et le Fauchard touchent maintenant à **5 blocs** au lieu de 3.
- **Rune d'Écho** : accroupi avec l'outil, les **minerais proches brillent à travers la roche** pendant 4 secondes (4, 6 ou 8 blocs selon la rune), comme une petite version du sort « Sens de la pierre ».
- **Cuve de brassage** : elle remplit aussi la **Fiole vide** du mod (avant : seulement les bouteilles en verre de Minecraft).
- **Viande de dragon** (crue et fumée) : nouvelle icône, un cuissot avec son os et sa peau à écailles (l'ancienne ressemblait à un émoji à l'envers).
- **Orties** : elles piquent enfin correctement : en les traversant, le joueur prend 1 point de dégât et l'effet « Ortie » (5 s), puis plus rien tant que l'effet dure. Avant, ça ne marchait presque jamais (le test visait le coin du bloc), et quand ça marchait, un dégât tombait à chaque tick. Les bêtes ne sont plus touchées.
- **Fleur de l'oubli** : marcher dessus fait perdre ses repères : une seule téléportation à 6-15 blocs, **toujours sur un sol sûr**, avec une petite nausée. Avant, on était téléporté à la même hauteur (dans un mur ou au-dessus du vide), plusieurs fois de suite, et les mobs aussi.
- **Potion de la fleur de lune** : au soleil, elle affaiblit au lieu de remettre la vie à 10 à chaque instant (ce qui soignait ou bloquait la vie).

## Tiroirs : amélioration « Accès du fermier »

- Nouvelle amélioration de tiroir **Accès du fermier** (os + graines de blé + entonnoir). Posée sur un tiroir, elle laisse le **squelette fermier** y prendre ses graines, tuteurs et outils, comme dans la réserve de son totem, si le totem est à **12 blocs** ou moins. Les tiroirs restent remplissables par entonnoirs et contrôleur : l'automatisation continue.
- En échange, un tiroir avec l'accès du fermier ne peut pas avoir d'amélioration de capacité.
- Le plan du champ (totem) compte aussi les graines de ces tiroirs.

## Arc de la Sylve : flèches de lumière et 5 nouveaux glyphes

- **Plus besoin de flèches** : l'arc de la Sylve tire des **flèches de lumière** (traînée verte, on ne les ramasse pas). Chaque tir coûte de la **sève** (6, plus 3 par glyphe gravé). La sève (100 au plus) remonte toute seule, plus vite au soleil et en forêt ; la barre verte sous l'icône la montre. Les enchantements d'arc (puissance, frappe, flamme) marchent toujours. L'arc ne s'use plus.
- 5 nouveaux glyphes (les 8 anciens restent) :
  - **Grappin** (glyphe vierge + crochet + ficelle) : la flèche s'accroche, tu es tiré jusqu'à elle (chute ralentie à l'arrivée).
  - **Passage** (glyphe vierge + perle de l'Ender) : tu es téléporté là où la flèche tombe.
  - **Échange** (glyphe vierge + perle de l'Ender + pépite d'or) : tu échanges ta place avec la créature touchée (pas avec les boss).
  - **Puissance** (glyphe vierge + poudre de blaze) : +40 % de dégâts et plus de recul (deux fois = +80 %).
  - **Flèche chercheuse** (glyphe vierge + boussole) : la flèche tourne vers la créature la plus proche devant elle, de préférence un monstre.
- Le guide (chapitre « Elfes de la Sylve ») explique la sève et les nouveaux glyphes.

## Atelier de cuisine (retour du 12 décembre)

- **Atelier de cuisine** (onglet Agriculture) : lingot de cuivre + bol + lingot de cuivre / planche + établi + planche / 3 planches. Plan de travail avec planche à découper, ustensiles suspendus sur la face avant.
- **Tous les plats se préparent maintenant à l'atelier**, plus à l'établi (même grille 3 x 3) : pâtisseries, sushis, salades, soupes, tartes, pizzas, jus, tisanes, plats aux champignons, ration de voyage… Les ingrédients (beurre, fromages, farine, sucre, graines) restent à l'établi.
- Le guide « Cuisine et plantes » a une page pour l'atelier. Fichiers générés par `outils/cuisine/atelier.py` (la liste des plats est dans `outils/cuisine/plats.py`).

## Icônes des effets refaites (retour du 12 décembre)

- Les 10 anciennes icônes d'effets (MCreator) sont remplacées par des icônes 18 x 18 sur fond transparent, comme celles de Minecraft : bouclier aux os (armure de squelette), cage thoracique (armure squelettique), crâne couronné (armure du roi squelette), crâne violet aux yeux verts (nécromancien), épée violette (guerrier nécromancien), feuille d'ortie, fleur de l'oubli, croissant de lune, noix de coco à la paille (playa), pomme macabre.
- Fichiers générés par `outils/effets/fabriquer.py` (planche : `effets_avant_apres.png`).

## Onglet créatif « Grand Nord » (retour du 12 décembre)

- L'onglet « Clan des kobolds » devient **« Grand Nord »** : il garde les kobolds et réunit maintenant les œufs du grand yéti, du mini yéti, du loup licorne, du Volf, des abominotouffes, de l'escargot polaire, du Polar Puffle et du Glacies, le cœur de yéti, la laine d'abominotouffe et les blocs de neige et de glace (briques, dalles et escaliers de glace, neige gelée, neige poudreuse, pic de glace).
- Les porcins gardent leur onglet à part. Les Flakes restent dans les créatures (ce sont des créatures de plaine).

## Alambics et chaudrons refaits (retour du 12 décembre)

- **Alambic de cuivre** : nouveau modèle, grand (2 blocs de haut) : foyer en fonte avec son feu, grosse cuve de cuivre lisse, chapiteau, col de cygne qui descend dans un tonneau refroidisseur avec son robinet. Il faut 1 bloc libre au-dessus pour le poser.
- **Alambic d'herboriste** : complètement différent, façon laboratoire : ballon de verre vert sur un trépied de laiton, petit réchaud à flamme, ballon receveur, sur une planchette.
- **Chaudron d'herboriste** : fonte noire lisse, ventru, sur 3 pieds, avec un rebord riveté.
- **Chaudron à fromage** : cuivre lisse cerclé de laiton, avec 2 anses, sur un support de fer.
- Textures propres (fini le cuivre « cra-cra »). L'ancien alambic (briques) ne change pas.
- **Bulle d'aide** : en passant la souris sur un alambic, un chaudron, la baratte, la cuve, le tonneau de garde ou l'étagère d'affinage, appuie sur **Maj** : quelques lignes expliquent comment s'en servir.
- Fichiers générés par `outils/cuisine/machines.py` (planche : `machines_apres.png`).

## Aetheria refaite : premier compagnon (retour du 13 décembre)

- **Nouveau modèle** d'après le dessin du roman : automate aux cheveux d'argent en deux chignons cerclés de cuivre, iris d'or qui s'allument, haut col Ligavox, blouse blanche à manches bouffantes, plastron d'engrenages avec le **cœur de mana bleu sous verre**, corset et tablier de cuir, longue jupe blanche bordée de dentelle noire, mains à jointures de cuivre, deux rapières (lame blanche d'iridium et lame sombre) et un **sac lévitant** qui flotte derrière son épaule.
- **Deux tenues** : d'atelier (le dessin) et de générale (bleu nuit et or). Clic droit avec une teinture pour changer.
- Rapières au fourreau hors combat, en main en combat. Nouvelles animations : repos main sur la hanche, analyse, attente des ordres, salut à la rapière, garde à deux lames, attaque en deux temps, fente, mise en veille.
- **Compagnon** (base commune pour les futurs compagnons de la guilde) : on la réveille avec une pièce de l'Empereur des squelettes. Clic droit main vide : ordres (me suivre / tenir cette position / libre). Accroupi + clic droit : son sac (27 cases).
  - Combat : défend son maître, attaque ce qu'il frappe, nettoie les monstres autour, évite les creepers, ne touche jamais aux joueurs ni aux animaux apprivoisés, recule quand elle est blessée.
  - Chaque coup frappe deux fois (la seconde lame ignore l'armure). Elle analyse sa cible (la cible brille et prend plus de dégâts). Fente : bond sur une cible à 3-7 blocs.
  - Aide : ramasse le butin qui traîne et te le rend ; si tu tombes sous 35 % de vie, transfert de mana (Régénération II + Absorption), une fois par minute.
  - Elle ne meurt pas : à zéro vie elle tombe **hors service** (lueurs éteintes) et se relève seule au bout de 45 s, ou tout de suite avec un lingot de cuivre (ou d'or). Le cuivre la soigne aussi.
  - Elle parle (répliques pince-sans-rire dans la barre d'action).
- Fichiers générés par `outils/aetheria/fabriquer.py` (planches : `outils/aetheria/voir.py`).

## Arc de la Sylve : jauge de sève (retour du 13 décembre)

- Plus de gros message quand l'arc n'a plus de sève : une **fine jauge verte sous le viseur** apparaît quand on tient l'arc, avec un petit trait par tir possible. Elle pâlit quand l'arc est plein et devient rouge quand il ne reste plus de quoi tirer (petit bruit sec si on essaie).
- L'arc se décharge moins vite : 120 de sève (au lieu de 100), un tir coûte 4 + 2 par glyphe (au lieu de 6 + 3), un tir à moitié tendu coûte moins, et la sève remonte un peu plus vite.

## Saké refait (retour du 13 décembre)

- Le **saké** (ancien objet de la tribu des tortues) devient un **alcool comme les autres** : nouvelle bouteille blanche à étiquette rouge, se brasse à la cuve (3 riz), vieillit au tonneau de garde (vieux, légendaire), fait monter l'ivresse et rend une bouteille en verre. Effet : Respiration aquatique (2 min) et Célérité (1 min). Les tortues le vendent toujours, les nains le rachètent 3 pépites.
- La **cuve de brassage** remplit aussi la **Bouteille vide** du mod (en plus des bouteilles en verre et des fioles vides).

## Squelette fermier : tuteurs et croisement automatique (retour du 13 décembre)

- Nouveau bouton **« Sur tuteur »** dans le plan du champ : sur les cases qui ont une graine de plante nouvelle (tomate, lavande, piment…), le fermier pose d'abord un **tuteur simple**, puis sème dessus. Il récolte sans enlever le tuteur. Re-cliquer enlève le tuteur du plan. Bord vert d'eau dans la grille.
- Nouveau bouton **« Croisement auto »** : le fermier pose le tuteur croisé et **choisit lui-même les parents** à planter sur les cases **libres** autour (nord/sud : parent A, est/ouest : parent B), d'après les graines qu'il a en réserve. Il vise d'abord les plantes que tu n'as pas encore, garde la même recette jusqu'à obtenir la nouvelle plante, puis passe à la suivante. Bord rose dans la grille.
- Rappel : pour que le fermier prenne graines et tuteurs dans un tiroir, ce tiroir doit avoir l'amélioration **« Accès du fermier »** et être à 12 blocs du totem.

## Alambic de cuivre à serpentin (retour du 13 décembre)

- L'alambic de cuivre (celui des alcools forts) change encore pour ne plus ressembler au premier alambic : à gauche le foyer de fonte et la cuve de cuivre, à droite un **grand serpentin en spirale** qui descend autour d'une tige de fer jusqu'au robinet. Toujours 2 blocs de haut.

## Autel des offrandes : portail au sol (retour du 13 décembre)

- L'autel devient un **portail au sol** : un bassin plat de pierre moussue, à entourer de **4 briques de pierre moussues** (côtés, la pierre taillée ou la pierre moussue marchent aussi) et de **4 bûches** (coins). Tant qu'il n'est pas entier, il fume et dit ce qui manque ; entier, des lueurs montent.
- On peut maintenant **jeter les offrandes** dedans (touche Q) : la faveur va à celui qui les a jetées. Le clic droit marche toujours.
- **Toutes les plantes sont acceptées** (1 point) : lavande, sauge, ortie, mandragore, menthe… toutes les plantes et graines du mod et de Minecraft, les feuilles, les nénuphars, etc.
- 2 pages dans le chapitre « Elfes de la Sylve » du guide.

## Atelier de cuisine : grand meuble et liste des plats (retour du 13 décembre)

- L'atelier devient un **grand meuble de cuisine de 2 x 2 blocs** : en bas le meuble et le plan de travail (planche à découper à gauche, réchaud de fonte et marmite de cuivre à droite), en haut une étagère à épices et une barre d'ustensiles (louche, spatule, poêle). Il faut 2 x 2 blocs libres pour le poser ; casser un morceau casse tout et rend l'atelier.
- **Nouvelle fenêtre, comme sur la capture** : à gauche tous les plats (ceux qu'on peut faire d'abord, les autres grisés), à droite le plat choisi avec ses ingrédients (« en stock / il faut », vert ou rouge) et les boutons **Cuisiner**, **x10** et **Tout**. Plus besoin de poser les ingrédients dans une grille.
- Les ingrédients sont pris dans **l'inventaire, puis dans les coffres, tonneaux et tiroirs à 5 blocs** de l'atelier. Les restes (bols, seaux…) reviennent dans l'inventaire.

## Nettoyage du vieux code MCreator (audit du 13 décembre)

- **Fleurs de la mort** : réécrites (1 800 lignes → 80). Corrige un bug : si on cassait un bloc voisin pendant les 6 secondes d'attente, sa version noire réapparaissait quand même (bloc gratuit). Les minuteurs ne s'empilent plus.
- **Tige d'or** (pomme d'or sur bloc d'or) : il pouvait apparaître une fausse pousse, visible seulement par le joueur. Corrigé.
- **Effets d'armure complète** (squelettes, nécromancien), **armure de givrelithe**, **armure papillon**, **bonus près de l'abominotouffe** : calculés seulement par le serveur et moins souvent (même résultat en jeu, moins de calcul, plus d'effet « fantôme » côté joueur).
- Suppression de code mort, sans effet en jeu : 42 anciennes procédures jamais appelées, 48 fichiers vides, 2 écrans de commerce jamais ouverts (empereur squelette 2 et 3), 3 variables MoveX/Y/Z jamais lues.
- Nouvel outil `outils/Differe.java` pour lancer une action « dans N ticks » proprement (remplace l'astuce MCreator d'un écouteur par attente).
- Le rapport complet et les choix à faire sont dans `a_faire/audit_mcreator.md` (dossier du projet).

## Aetheria, deuxième passe : armure de cuivre et vrai compagnon (retour du 13 décembre, soir)

- **Nouvelle tenue par défaut : l'armure de « dame de cuivre »** (d'après le dessin) : épaulières ciselées à pointes et médaillons roses, cuirasse et gorgerin avec les tubes roses, canons d'avant-bras, tassettes sur la jupe, solerets. Les deux tenues d'avant restent en bonus.
- **La teinture marche** (n'importe quelle teinture, même celles des autres mods), avec un message qui dit la tenue choisie.
- **Désactivée** (avant d'être réveillée) ou **hors service** : à genoux, recroquevillée, les lueurs éteintes ; elle ne bouge plus, on ne peut plus la pousser, et un coup ne fait qu'un bruit de métal creux.
- **Tenir la position** : elle sort ses deux rapières et monte la garde.
- **Plus solide** : 200 PV (+10 par niveau), armure 14, et un seul coup ne lui prend jamais plus de 15 % de sa vie (fini les dragons qui la couchent en 2 secondes) ; le feu lui fait moitié moins mal.
- **Combat plus fiable** : toutes les demi-secondes elle cherche ce qui attaque son maître ou elle-même (boss compris, même sans le voir), puis les monstres autour. Elle ne s'en prend plus aux peuples amis (félins, grues, kobolds, elfes, nains, fennecs…) sauf s'ils t'attaquent. Elle abat les creepers de loin et touche ce qu'elle ne peut pas atteindre (en vol, perché) avec un **trait de mana**.
- **Collier Ligavox** (elle te le donne en se réveillant ; recette : 2 lingots de cuivre, 2 lingots d'or, 1 perle de l'Ender) : clic droit = menu avec 8 ordres (suivre, tenir, libre, bûcheronner, miner, chasser, récolter, initiative), « Viens ici ! », son sac, sa tenue. Clic droit sur une créature = elle l'attaque. Accroupi sur un bloc = elle y va et tient la place.
- **Métiers** : bûcheron (seulement les vrais arbres, elle replante), mineur (filons visibles), chasseur (laisse toujours 2 bêtes de chaque espèce), fermier (récolte ce qui est mûr et replante). Le butin va dans son sac ; plein aux deux tiers, elle va le vider dans le coffre ou le tonneau le plus proche.
- **Initiative : elle apprend de toi.** Elle regarde ce que tu fais (bois, mine, chasse, champs, combat, arc, prises de risque) et fait d'elle-même ton activité favorite. Si tu joues à l'arc, elle devient garde du corps ; si tu prends souvent des risques, elle te soigne plus tôt. Le menu affiche ce qu'elle a observé.
- **Niveaux** (jusqu'à 30) : elle gagne de l'expérience en combattant et en travaillant : plus de vie et de dégâts.
- **Voyage** : quand tu montes sur un dragon ou une monture, elle se replie dans le Ligavox et réapparaît quand tu poses le pied à terre.
- Tout le code est un socle commun (`compagnon/`) prévu pour les futurs compagnons de la guilde : voir `COMPAGNONS.md`.
## Arc de la Sylve : jauge en petit anneau (retour du 13 décembre au soir)

- La barre sous le viseur est remplacée par un **petit anneau** (11 pixels) placé **à droite de la barre d'objets**, loin de la visée. Il se remplit dans le sens des aiguilles d'une montre, pâlit quand l'arc est plein et devient rouge quand il ne reste plus de quoi tirer.
## Fermier squelette : croisement auto en damier (retour du 13 décembre au soir)

- **Croisement auto** fonctionne maintenant en damier : on choisit des cases et une graine, puis le bouton. Une case sur deux devient un **tuteur croisé (O, bord rose)**, les autres des **parents (X, bord orange)** : |O|X|O| / |X|O|X| / |O|X|O|.
- Les O donnent des pousses : le fermier les cueille entières (graines et qualités). Dès qu'il a une graine **meilleure** (vigueur + récolte + résistance) que la plante d'un X, il arrache ce X et le resème avec la meilleure graine. Le champ s'améliore tout seul.
- Quand il sème une graine choisie, le fermier prend toujours celle qui a les meilleures qualités. Un second clic sur Croisement auto remet la graine simple.
- Page « Croisement auto » ajoutée au guide (Compagnons).
## Elfes : le cercle des offrandes (retour du 13 décembre au soir)

- L'autel n'est plus un bassin au sol : c'est une **vasque sur une colonne** de pierre moussue, au centre d'une **structure à motif** (comme le portail de l'End). Vu de dessus : 8 fleurs autour de l'autel, une couronne de briques moussues avec une brique sculptée au milieu de chaque côté, et une colonne de 2 bûches dans chaque coin. Le guide montre le plan en image.
- Tant que le cercle n'est pas entier, l'autel fume et dit ce qui manque. Entier, des lueurs montent de la vasque.
- On peut toujours jeter les offrandes (touche Q) dans la vasque ou les poser au clic droit (Maj = toute la pile).
- Correction : le collecteur de sève avait perdu son clic droit (la fiole ne se remplissait plus). Il remarche.
## Textures refaites : laine verdoyante, portail d'ortie, bois de cerisier (retour du 13 décembre au soir)

- **Laine verdoyante** : une vraie laine bouclée vert mousse, avec quelques brins d'herbe, au lieu d'un aplat vert.
- **Portail d'Arcanum Mortem** : un tourbillon vert animé, un peu transparent, qui éclaire autour de lui.
- **Bois de cerisier** : écorce brun-rouge avec ses traits clairs, cœur et planches rose clair (avant : violet presque noir et rose terne). Les escaliers, dalles, barrières et boutons suivent.

## Aetheria, troisième passe : armure à fabriquer, lames au ciel, fin des attaques gratuites (retour du 16 décembre)

- **Tenir la position** : ses deux rapières pointent maintenant vers le ciel (avant : vers le sol).
- **Armure de dame de cuivre** : ce n'est plus une simple tenue. C'est un objet à fabriquer :
  `cuivre, or, cuivre / cuivre, diamant, cuivre / cuivre, cuivre, cuivre` (lingots de cuivre du mod).
  Clic droit sur Aetheria avec l'armure : elle l'enfile et gagne **+80 vie, +8 défense, +4 robustesse, +3 attaque**.
  Le bouton « Retirer son armure » du menu du Ligavox la rend au joueur. Sans armure, le colorant change sa tenue
  de tissu (atelier ou générale).
  Les Aetheria déjà réveillées qui portaient la tenue « dame de cuivre » gardent leur armure.
- **Elle n'attaque plus les créatures calmes du mod** (tortues, félins, kobolds, peuples…) : seulement si elles attaquent
  un joueur, elle ou un animal apprivoisé. Les monstres de Minecraft (zombies, squelettes…) restent des cibles ;
  les neutres (endermen, piglins zombifiés) seulement s'ils sont en colère.
- Elle défend aussi les animaux apprivoisés de son maître.

## Les arbres tombent quand on coupe le tronc (retour du 16 décembre)

- Quand on coupe une bûche et que le reste de l'arbre ne touche plus le sol, l'arbre se défait tout seul : les bûches cassent **de bas en haut**, puis les feuilles, avec un craquement et un bruit de chute. Tout ce qu'il donne (bûches, pousses, pommes, fruits) tombe **au pied de l'arbre**.
- La hache s'use d'un point par bûche, comme si on les coupait une à une. En créatif, rien ne tombe au sol.
- **Accroupi (Maj)**, on coupe une seule bûche comme avant (pratique pour sculpter un arbre).
- Les constructions ne sont pas touchées : il faut des feuilles poussées naturellement autour (pas posées à la main), donc les maisons en rondins et les colonnes de l'autel elfique restent debout.
- Les grands arbres 2×2 (chêne noir, sapin géant) tombent quand les 4 bûches de la base sont coupées. Couper une branche fait tomber seulement la branche.
- Les feuilles d'un arbre voisin qui se touchent restent en place. Marche aussi avec le cerisier, le cocotier, le bois de mort noire et les arbres fruitiers.
## Elfes : le cercle des offrandes s'éveille (retour du 16 décembre)

- Quand le cercle est posé **à 100 %**, il s'éveille : les briques moussues deviennent de la **pierre de la Sylve** (pierre claire veinée d'une liane lumineuse), les briques sculptées de la **pierre sculptée de la Sylve** (feuille gravée qui luit, cadre d'or), et les bûches du **bois d'argent** (écorce claire, liane en spirale, cercles d'or). La vasque de l'autel prend la même pierre. Son de balise, gerbe de lueurs et message « Le cercle des offrandes s'éveille ».
- Ces blocs luisent un peu, se récupèrent tels quels et comptent toujours dans le cercle. Si on casse un bloc, l'autel se rendort (il refume) ; il se réveille dès que le cercle est de nouveau entier.

## Fiole vide et bouteille vide du mod retirées (retour du 16 décembre)

- Elles doublaient la **fiole en verre** de Minecraft. Partout où elles servaient, c'est maintenant la fiole en verre : essence de plantain (recette et ancien alambic), saké de l'ancien alambic, cuve de brassage. L'essence de plantain bue rend une fiole en verre.
- Celles qui restaient dans un coffre disparaissent au chargement du monde.

## Compagnons : nouveau cerveau « second joueur » (réponse du 16 décembre)

Aetheria (et tous les futurs compagnons) a un nouveau cerveau, comme les coéquipiers des grands jeux :
une **IA à notes**. Quatre fois par seconde elle note chaque action possible et fait la meilleure.

- **3 attitudes au lieu de 8 modes** (+ Tenir la position) :
  **Prudente** (reste collée à toi, ne frappe que ce qui te menace), **Équilibrée** (par défaut : elle fait comme toi),
  **Autonome** (travaille seule autour de toi, chasse les monstres). Clic droit main vide : attitude suivante.
- **Rôle DPS** : elle frappe d'abord ce que **tu** frappes, puis ce qui t'attaque. Si tu es déjà au contact, elle prend
  l'ennemi **à revers**. Elle achève les cibles presque mortes et frappe plus vite.
- **Elle lit ce que tu fais** (attitude Équilibrée) : tu coupes du bois, elle aussi ; tu mines, elle mine les filons
  à côté et **pose des torches** quand il fait noir (elle en fabrique avec charbon + bâton) ; tu construis, elle
  **t'apporte les blocs** qu'elle a dans son sac.
- **Réflexes** : elle s'écarte d'un creeper allumé ; cassée (moins d'un quart de vie), elle se replie derrière toi
  et s'auto-répare 10 secondes.
- **Ne se perd plus** : coincée, elle saute, puis se téléporte discrètement (éclair de mana). Trop loin de toi, pareil.
  Elle te suit sur le côté, un peu en retrait (pas dans ton dos ni dans ton passage).
- **Icône au-dessus de sa tête** : ce qu'elle fait (épée, pioche, trèfle pour le bois, torche…). Collier en main :
  l'icône et le mot.
- **Ordres pointés au Ligavox** (jusqu'à 48 blocs) : vise un **arbre** (elle l'abat et ceux d'à côté), un **filon**
  (elle le mine en entier), un **champ** (elle récolte et replante), un **coffre** (elle y vide son sac et s'en
  souviendra), une **créature** (elle l'attaque), le **sol** (elle y va et tient). Accroupi ou vers le ciel : le menu.
  Quand la tâche est finie, elle revient.
- Le menu montre ce qu'elle fait en ce moment, sa tâche, et explique chaque attitude. Bouton « Annuler la tâche ».
- Les anciens mondes sont convertis : suivre → Équilibrée, métiers et libre → Autonome, initiative → Équilibrée.
## Disposition du HUD : chaque HUD du mod se déplace (retour du 16 décembre)

- Nouvelle touche **H** (réglable dans Options > Commandes) ou bouton **« HUD Lemope »** en haut à gauche du menu pause : ouvre l'écran « Disposition du HUD ».
- Chaque HUD du mod y apparaît en cadre : magie élémentaire, nécromancie (mana), compteur de sacrifices, anneau de sève de l'arc, boussole de quête.
- **Glisser** pour déplacer (il s'aimante aux bords et au milieu, Maj pour l'en empêcher), **molette** pour la taille (50 % à 200 %), **clic droit** pour le cacher, **Suppr** pour le remettre à sa place d'origine. Bouton « Tout remettre ».
- Un cadre **rouge** en chevauche un autre. La barre d'objets et le viseur sont tracés en pointillé pour se repérer.
- Les places sont gardées dans `config/lemopemodv2-hud.properties` et suivent la taille de la fenêtre.

## Papillons géants : pose de selle corrigée (audit du 16 décembre)

- Quand on met une selle, le papillon sellé revient toujours au bon joueur (avant, le jeu prenait « le papillon sellé le plus proche », qui pouvait être celui d'un autre).
- Il garde maintenant son nom et ses points de vie (la couleur était déjà gardée).

## Orbe des liens : emmener familiers et montures dans les autres dimensions (retour du 16 décembre)

- Nouvel objet **Orbe des liens** (onglet Créatures). Recette : une laisse en haut, verre + perle de l'Ender + verre au milieu, un lingot d'or en bas (donne 2 orbes).
- **Clic droit avec l'orbe vide sur un de tes familiers ou une de tes montures** (bête apprivoisée, cheval, dragon, monture de rat, papillon, invocation de nécromancie, Aetheria…) : il entre dans l'orbe. Il garde sa vie, son nom, sa selle, ses sacoches et son équipement.
- **Clic droit avec l'orbe habitée** sur un bloc : il ressort là, dans n'importe quelle dimension. En l'air, il sort à deux pas devant toi. L'orbe vide revient dans ta main.
- Une orbe habitée posée au sol ne disparaît jamais et ne brûle pas (lave, feu, cactus).
- Impossible de prendre le familier d'un autre joueur, ni une monture sur laquelle quelqu'un est assis.
- Livre : deux pages dans « Compagnons et montures ».

## Effets de potion revus, elfes et âmes retirés (retour du 16 décembre)

- **Plantage avec le lait** : boire du lait (ou `/effect clear`) en portant une armure de squelette complète, la robe ou l'armure du nécromancien, ou sous potion de lune, faisait planter le jeu. Les bonus donnés par ces effets sont maintenant retirés un tick plus tard, proprement.
- **Fin des effets** : à la fin d'un effet d'armure ou de la potion de lune, on ne retire plus que les bonus donnés par le mod (une vraie potion de vitesse, de résistance ou de vie bue à côté reste).
- **Robe du nécromancien** : ne donne plus **Mauvais présage** (il lançait un raid dans chaque village). Celui des anciennes versions est retiré.
- **Pomme macabre** : avant, vie instantanée IV à chaque tick et bonus renouvelés sans fin (presque immortel ~3 minutes). Maintenant : 4 cœurs soignés, puis 100 secondes de régénération II, force II, absorption III, résistance II, vie supplémentaire II, et protection contre faiblesse, wither, lenteur, poison et faim.
- **Lait de coco (effet Playa)** : la musique ne coupe plus les sons de **tous** les joueurs du serveur, seulement de celui qui boit.
- **Elfes de la Sylve** : ils n'apparaissent plus dans les forêts du monde normal (les créatures du mod vivent dans la dimension du mod). Les œufs d'apparition restent.
- **Âmes supprimées** : les 5 créatures « âmes » qui sortaient à la mort des mobs, leur capture à la fiole et la potion d'âmes. Celles déjà présentes disparaissent au chargement du monde.

## Œufs et croissance des dragons légendaires (retour du 16 décembre)

- **10 vrais œufs** (feu, glace, acier, jungle, dunes, eau, vouivre, wyverne, sable, simoun), dans l'onglet Dragons. Un dragon légendaire **sauvage adulte** vaincu laisse son œuf (les nids viendront avec les biomes).
- On **pose** l'œuf et on le **couve** : feu près de la lave ou du feu, glace dans la neige ou la glace, acier contre du fer ou une enclume, jungle sous des feuilles d'acajou ou des lianes, dunes sur du sable au soleil, eau au bord de l'eau, vouivre dans le noir, wyverne très haut ou sous l'orage, sable contre un bloc d'or, simoun dans un pays chaud et sec. Clic droit main vide sur l'œuf : il dit s'il est bien couvé et où il en est. Environ 10 minutes s'il est bien couvé.
- À l'éclosion, le bébé est au joueur le plus proche (16 blocs). Il grandit comme le dragon squelette royal : **bébé** (petit, pas de grand pouvoir), **jeune** à 40 % (selle et monture), **adulte** en 4 h de jeu. Sa nourriture préférée le fait grandir bien plus vite. Vie et force suivent sa taille.
- Les œufs du créatif s'appellent maintenant « Œuf d'apparition : … » pour ne pas les confondre. Les dragons déjà dans le monde restent adultes.
- Deux pages dans le guide (Compagnons et montures).

## Aetheria : boss, aptitudes, monture, portes, ponts, outils (retours du 16 décembre, après-midi)

- **Boss** : elle les attaque enfin (Reine des ailes, squelettes...). Le jeu la prenait pour un serviteur du boss
  et annulait sa cible ; un compagnon apprivoisé est maintenant toujours du côté du joueur.
- **Moins de dégâts au départ** : attaque de base 4 (avant 7), seconde lame 35 % (avant 50 %), trait de mana 70 %.
- **Aptitudes** : 1 point par niveau (le niveau donne aussi +5 vie). Les boss lâchent 1 ou 2 **noyaux d'aptitude** :
  clic droit près d'elle = +1 point. On place les points dans le Ligavox, bouton « Aptitudes » :
  Vigueur (+15 vie), Force (+0,5 dégât), Carapace (+1,5 défense), Vivacité (frappe et court plus vite), 10 rangs chacune.
  Les Aetheria déjà montées de niveau reçoivent leurs points.
- **Monture** : quand tu montes à cheval, elle monte sa propre monture et te suit en la dirigeant. Sa monture : celle que
  tu vises au Ligavox (ton cheval, ou une autre créature apprivoisée), sinon un de tes chevaux sellés libres à côté.
  Sans monture (ou si la monture ne se laisse pas diriger), elle se replie dans le Ligavox comme avant.
- **Portes et portillons** : elle ouvre les portes en bois et les portillons (et referme les portillons derrière elle).
- **Ponts et tunnels** : si le chemin est coupé, elle creuse la terre et la pierre du monde (jamais les blocs de
  construction : planches, briques, pierre taillée...) et pose des blocs pour traverser l'eau, la lave ou un trou.
  Elle prend la terre, la pierre ou les planches de son sac (elle garde un stack quand elle vide son sac au coffre).
- **Outils** : mets une pioche, une hache ou une pelle dans son sac : elle s'en sert (plus vite, enchantements compris)
  et l'use. Sans outil elle travaille comme avec un outil en bois (avant : plus lent). Elle garde outils et torches.
- **Elle continue de travailler 45 s** après que tu t'es arrêté (avant 15 s) en attitude Équilibrée.
- **Plus de clic sur elle** : tout passe par le collier. Le clic sert seulement à lui donner un objet
  (pièce pour la réveiller, cuivre pour la réparer, son armure).
## Plantes au contact vérifiées, nouvelle icône du bâton papillon (retour du 16 décembre)

- Plantes vérifiées : ortie (pique 1 fois toutes les 5 s, joueurs seulement), fleur de l'oubli (une téléportation + nausée), fleurs de la mort (déjà refaites) : elles marchent.
- **Pissenlit (2e stade)** : il ne poussait que quand on marchait dedans, presque à chaque pas, avec 150 aigrettes projetées partout. Il pousse maintenant tout seul comme les autres plantes, avec un petit nuage d'aigrettes.
- **Pic de glace** : ne détruit plus les objets posés dessus ; il ne blesse que les créatures.
- **Bâton papillon** : nouvelle icône (bois de chitine violet, bague d'or, papillon bleu aux ailes claires et gemme), aux couleurs de l'armure papillon.
## Cercle des offrandes : plus de farm, un portail, des textures plus douces (second retour du 16 décembre)

- **Plus de farm** : dès qu'il manque un bloc (ou qu'on casse l'autel), **tous** les blocs éveillés redeviennent ceux d'origine (même essence de bois, même fleur). Un bloc éveillé cassé rend le bloc d'origine, jamais lui-même. Ces blocs ne sont plus dans l'onglet des elfes.
- **Portail** : à l'éveil, les 8 fleurs deviennent un **portail de lumière** vert d'eau, animé, qu'on peut traverser. Pour l'instant il est décoratif.
- **Textures plus douces** : pierre claire avec biseaux et plaques de mousse, pierre sculptée d'un nœud celte cerclé d'or vieilli, bois blanchi avec une frise d'entrelacs. Fini le vert fluo.

## Œufs de dragons, deuxième version : œufs animés sans condition (retour du 16 décembre)

- Les œufs ne sont plus des blocs à couver. Comme les œufs de papillon, l'œuf posé se **balance doucement**, puis **tremble et sautille** dans sa dernière minute, et **éclot tout seul en 3 minutes**, sans condition.
- Le bébé appartient **toujours au joueur qui a posé l'œuf**, même s'il est loin ou déconnecté.
- Un coup sur l'œuf le ramasse. Nouvelle icône d'œuf simple, une couleur par dragon.
- Croissance plus rapide en nourrissant : chaque repas compte 3 fois plus (4 repas de sa nourriture préférée suffisent pour passer « jeune » et le monter).
- Les anciens œufs posés en bloc disparaissent.

## Char à voile des dunes : il ne roule plus tout seul (retour du 16 décembre)

- Le char n'a aucune intelligence : il bougeait parce que **chaque mob ou joueur qui le touchait le faisait glisser** (le jeu pousse les deux corps qui se frôlent). Garé, il ne recule plus : il écarte seulement celui qui le touche.
- Le courant de l'eau ne l'emporte plus non plus. Piloté, rien ne change.

## Cercle des offrandes, cuivre et entraide des clans (liste du 16 décembre, lancée le 19)

- **Portail du cercle** : il reçoit les offrandes comme la vasque. Une fleur ou une récolte qui tombe dessus compte (pratique en multi et avec un distributeur ou une trémie). Un objet sans lanceur compte pour le joueur le plus proche (24 blocs).
- **Bonnes fleurs rendues** : le cercle garde maintenant en mémoire le bloc exact que chaque bloc éveillé remplace (fleur, grande fleur, essence de bois). Quand le cercle redevient normal, ou quand on casse un bloc éveillé, c'est ce bloc-là qui revient.
- **Plaque de cuisson en cuivre retirée** (objet, recette, page du guide).
- **Gouttière** : un fin demi-tuyau le long du haut du bloc, avec un petit bec. Elle se pose dans l'axe du mur qu'on regarde. Même usage : sous la pluie, elle remplit le chaudron ou la cuve en dessous.
- **Cloche de cuivre** plus simple, à la façon de la cloche du jeu : deux poteaux de chêne noir, une poutre, une cloche de cuivre.
- **Entraide des clans** : la règle des rats s'applique maintenant aux elfes (et biches), kobolds (et smilodons), nains, porcins (et leurs bêtes), félins, grues et flamboyants. Tout membre du clan à 32 blocs vient aider, même s'il se battait contre une bête alors qu'un joueur attaque l'un des siens. Les fennecs gardent leur petite troupe de 3.

## Aetheria : montures volantes, minage organisé, tactique et tâches en chaîne (liste du 16 décembre, lancée le 19)

- **Montures** : elle monte toute monture que tu lui désignes au Ligavox (dragons, papillons, montures du mod), pas seulement les chevaux. Quand tu t'envoles, elle **mène sa monture en vol** à côté de toi, à ta hauteur, au lieu de disparaître. Si sa monture ne sait pas voler (cheval, sanglier...), elle en descend et se range dans le Ligavox comme avant. Trop loin (64 blocs), elle et sa monture reviennent près de toi.
- **Minage au barème** : chaque minerai a des points (débris antiques 120, adamantium 110, diamant 100, émeraude 90, mithril 95, or 50, fer 45, lapis 40, redstone 30, charbon 15...). Elle retire 3 points par bloc de distance et 5 par bloc de hauteur, et ajoute 40 au minerai qui touche le dernier cassé : elle finit la veine avant d'aller ailleurs.
- **Galeries propres** : sur un filon montré au Ligavox (ou en Autonome sous terre), quand il n'y a plus de minerai visible, elle creuse des couloirs de 2 de haut et 20 de long, dans la direction où tu regardes, puis des couloirs parallèles tous les 3 blocs. Elle prend les minerais des murs au passage et ne creuse jamais à côté de l'eau ou de la lave. Elle ne garde que 64 pierres (pour ses ponts).
- **Protéger ton dos** : un monstre qui t'attaque par-derrière (ou qui arrive dans ton dos) passe en priorité.
- **Couvrir ta fuite** : sous 35 % de vie, tout ce qui te poursuit se retourne contre elle (toutes les 2 secondes), et elle s'en charge.
- **Tâches en chaîne** : montre-lui plusieurs tâches au Ligavox (ce filon, cet arbre, ce coffre...). Si elle travaille déjà, la nouvelle attend son tour (5 au plus) et elle enchaîne. Le menu affiche « +N en attente ». « Annuler la tâche » vide aussi la liste.

## Nettoyage du vieux code MCreator : alambic, minuteurs, butin des chevaliers (audit, lancé le 19 décembre)

- **Alambic (l'ancien, saké, soupes, potions)** : ses 1 470 lignes générées sont remplacées par un fichier de recettes (`data/lemopemodv2/alambic/recettes.json`). Mêmes 10 recettes, mêmes bonus. On peut en ajouter sans recompiler dans `config/lemope_alambic/`. L'écran de l'alambic **affiche maintenant ce que donne l'ingrédient posé** (avec quel contenant). Deux vieux bugs corrigés : le café et l'essence de plantain écrasaient ce qui était déjà dans la case de sortie, et les sorties étaient bloquées à 5 objets.
- **Minuteurs** : les 22 « attendre N ticks » de MCreator (17 fichiers : sorts nécromanciens, œufs de papillon, dragon squelette, bombe du mini-squelette...) passent par l'outil propre `Differe`. Plus d'écouteur laissé en mémoire quand on quitte le monde. Rien ne change en jeu.
- **Butin des chevaliers** : les chevaliers à fauchard, à marteau et à épée lâchent parfois leur arme (8 %, plus avec Butin), un peu abîmée, et des pépites de fer. Le chevalier boss lâche toujours une des trois armes, du fer et des émeraudes.

## Les bêtes du Grand Nord refaites (liste du 16 décembre, lancée le 19)
Nouveaux modèles, textures et animations (générés par `outils/grand_nord/fabriquer.py` et `outils/yeti/mini_yeti.py`) :
- **Pingouin** : prédateur des mers, noir et blanc, plastron taché de sang, yeux rouges, bec jaune qui s'ouvre en **quatre**
  (dents sur chaque morceau, gueule rouge au fond). Se dandine, glisse sur le ventre quand il court, nage avec ses nageoires.
  Toujours passif envers le joueur. Taille 0,8 × 1,6.
- **Bébé pingouin** : boule de duvet gris, gros yeux, bec qui s'ouvre en deux ; maladroit (il trébuche et bat des ailes). 0,6 × 0,9.
- **Loup licorne** : grand loup blanc type Amarok, collerette épaisse, corne de glace torsadée qui luit. 1,3 × 1,6.
- **Volf** : même loup en plus grand et sombre, sans corne, yeux rouges, grandes ailes de plumes qui battent tout le temps.
  Il a sa propre texture (`texture_volf.png`). Devient un **boss de zone** : 80 PV, armure 6, 8 dégâts, 30 XP,
  apparaît seul et rarement (avant : par 4, 10 PV).
- **Abominotouffe** : grosse vache des neiges (1,6 × 1,9), toison qui pend jusqu'aux genoux, cornes recourbées.
  La version **tondue** a son propre modèle (on voit le corps) et sa texture (avant elle gardait la laine).
  Le **petit** : veau rond à grosse tête et bourgeons de cornes. Animation « eat » (broute).
- **Hippo des sables** : corps de tonneau couleur sable, énorme gueule à défenses, **yeux sur tiges**.
  Quand il attend sur du sable sans cible, il s'enfouit : seuls les yeux et les narines dépassent.
- **Mini yéti** : refait comme un petit du Grand Yéti (même fourrure, peau bleu nuit, petites cornes de glace, trois cristaux). 0,9 × 1,6.
Aperçus : `apercus/grand_nord/` dans les fichiers du projet.

## Pingouin, abominotouffe et mini yéti refaits d'après la description du propriétaire (20 décembre)
Après trois essais, versions validées (générées par `outils/grand_nord/fabriquer.py`) :
- **Pingouin** : grand comme un manchot empereur (0,8 × 1,9), élancé, très coloré (dos bleu nuit, bandes turquoise,
  gorge et joues dorées), énorme crête de plumes rouges en éventail, longues aigrettes dorées, collerette, cape de plumes
  et longue traîne jusqu'au sol. Gros bec qui s'ouvre en **4 pétales** pleins de dents quand il chasse ; nage en torpille.
- **Bébé pingouin** : duvet gris clair, masque blanc, gros yeux, petite houppe rouge (le propriétaire hésite à le garder).
- **Abominotouffe** : entre la vache laineuse et le bison, cubique et massive (1,7 × 2,3), tête basse sombre,
  **cornes de bélier enroulées**, longues franges. **Tondue** : coupe « caniche » (crinière gardée sur le garrot, le cou
  et la tête, corps en laine courte). **Petit** : veau rond aux bourgeons de cornes.
- **Mini yéti** : une autre espèce que le Grand Yéti. Petit cyclope à l'œil rouge, gueule presque toujours ouverte,
  très grandes oreilles de lapin, pas de bras, petites pattes, piquants de hérisson, longue queue-main à trois griffes
  qui frappe par-dessus sa tête (0,7 × 1,2).

## Audit des effets et des fleurs, minuteurs (liste du 12, points 1.3 et 1.6 ; 20 décembre)
- **Heure du jour** : plusieurs vieux codes lisaient l'heure « totale » du monde au lieu de l'heure de la journée.
  Après le premier jour, ils se croyaient toujours la nuit. Corrigé pour :
  - **Toucan, Polar Puffle** (et l'apprivoisement accroupi) : ils restaient endormis, collés au sol, jour et nuit.
    Ils ne dorment plus que la nuit.
  - **Potion de fleur de lune** : elle donnait toujours les bonus de nuit (vitesse, vision). Maintenant, au soleil
    le jour, elle ralentit et affaiblit comme prévu ; à l'ombre ou la nuit, elle donne vitesse et vision nocturne.
  - **Fleur étoile** : elle s'ouvre la nuit, les nuits de lune 1, 3 et 5 seulement (avant : n'importe quand).
- **Rocher médical de santé** : il donnait un « soin instantané » de 50 secondes, qui soigne à chaque tick
  (presque invincible). Maintenant : régénération II et 4 cœurs de soin, remis au plus toutes les 40 secondes.
- Vérifiés, rien à changer : ortie (1 dégât, puis 5 s de répit), fleur de l'oubli, fleurs de la mort, pic de glace,
  effets d'armures et de robe, pomme macabre, potion playa, autres rochers médicaux.
- **Elfes** : confirmé, ils n'apparaissent plus dans le monde normal depuis la PR #164.
- **Minuteurs MCreator** : vérifié, il n'en reste plus (les 22 derniers sont passés sur `Differe` le 19 décembre).
## Vampires (lot 1) : la cour d'Arkhangrad

- **7 nobles vampires** du roman de Brunelia, modelés d'après leurs portraits, aux tailles de leur fiche : **Sanguina** (Reine des Vampires et Régente), **Maximilien de Bloodworth** (chambellan), **Duchesse Vermilia Noctivagant** (Arts obscurs), **Lyssandra Voilesang** (Rituels et Sacrifices), **Comte Mordred Noir-de-Nocturn** (Finances sombres), **Comtesse Ravena Mortefaille**, **Lady Lilispera** (diplomate, avec son ombrelle). Yeux lumineux, robes et capes en cloche.
- Nouvel onglet « Cour d'Arkhangrad » avec leurs œufs. Pas encore d'apparition naturelle (ils auront leur château).
- **Nobles, pas sauvages** : ils ne lancent jamais le combat. Clic droit : révérence et une réplique dans le chat. Frapper l'un d'eux met toute la cour (32 blocs) contre toi.
- Leurs griffes volent un peu de vie. **Magie du sang** (toutes les 8 à 10 s en combat) : Sanguina, Marée de sang (saigne tout à 6 blocs, se soigne, régénère la cour) ; Maximilien, Ordre de la cour (force et résistance aux nobles) ; Vermilia relève 2 squelettes pour 30 s et aveugle ; Lyssandra, Saignée (flétrissure, elle boit) ; Mordred, Dette de sang (faim et faiblesse, absorption pour lui) ; Ravena se change en nuée de chauves-souris et réapparaît dans ton dos ; Lilispera, Charme (la cible titube, un monstre oublie sa cible).
- **Au soleil** à ciel ouvert, ils faiblissent (faiblesse et lenteur, petite fumée), sauf Lilispera sous son ombrelle.
- Guide : nouveau chapitre « Cour d'Arkhangrad ». Modèles : `outils/vampires/fabriquer.py`, aperçus : `outils/vampires/voir.py`.

## Blocs des peuples, d'après les textures dessinées par le propriétaire (20 décembre)
91 nouveaux blocs (36 blocs de base et 55 variantes), générés par `outils/blocs_peuples/fabriquer.py` à partir de la
planche envoyée (chaque case réduite en 16×16). Ils se fabriquent avec des matériaux du jeu de base.
- **Elfes** (onglet Elfes) : bûche, bois, planches et feuilles d'argentfeuille ; planches en escalier, dalle, barrière, portillon.
- **Nains** (onglet Nains) : briques de forteresse naine (escalier, dalle, muret), pierre runique gravée (lumineuse),
  bûche, bois et planches de pin de fer, dalle de forge (un peu lumineuse), plaque de fer rivetée.
- **Rats** (onglet Rats) : terre craquelée rouge, planches de récup, tôle rouillée, caisse de poudre.
- **Dragons** (onglet Dragons) : écailles de dragon en 5 couleurs (normale, feu, glace, eau, acier), roche de nid,
  os géant, paille de nid (amortit les chutes comme le foin).
- **Orient** (onglet Biomes) : bambou géant, planches de bambou, tuiles de temple, paroi et panneau shoji, gravier ratissé.
- **Grand Nord** (onglet Kobolds) : glace ancienne (glisse, ne fond pas), briques de neige, bûche et bois de sapin enneigé,
  fourrure de yéti (et son tapis).
- **Fennecs** (onglet Fennecs) : grès des dunes taillé, toile de tente fennec, tapis fennec.
- Le **cercle éveillé** des elfes reprend trois dessins : pierre de sylve, bois blanchi au glyphe, surface du portail
  (animée). Le **minerai de givrelithe** prend la nouvelle texture.
- Redessinés avec les couleurs du dessin, car ils perdaient leur forme en 16×16 : tuiles de temple, écailles,
  papier shoji, gravier ratissé.

## La Grande Guilde et la cité du joueur : première tranche (20 décembre)
- **Carte d'aventurier** (2 papiers, 1 cuir, 1 lingot de cuivre). Clic droit : ta carte (rang, points de guilde,
  quêtes faites, bourse, cité). Accroupi + clic droit : voyage vers la **Grande Guilde**, et retour à l'endroit de départ.
- **La Grande Guilde** : une nouvelle dimension de poche, « hors du temps » (toujours midi, aucun monstre, ni faim
  ni blessure qui dure, rien ne se casse). Une salle provisoire est construite au premier passage : comptoir de la
  **maîtresse de guilde**, **tableau des quêtes**, tables, coin des trophées, bibliothèque.
- **Rangs F, E, D, C, B, A, S, SS+** : on monte avec les points des quêtes de guilde (E à 60, D à 200). Les rangs
  au-dessus de D viendront plus tard (donjon, butin rapporté).
- **Tableau des quêtes** : 17 affiches classées par rang, des orties (F) au Dragon squelette royal (SS+). On prend
  celles de son rang et du rang au-dessus. Elles se rendent à la maîtresse de guilde (pièces, points, expérience).
- **Pièces** de cuivre, d'argent, d'or et de mithril (10 pour 1). Clic droit : échanger 10 pièces contre 1 du métal
  suivant ; accroupi : casser 1 pièce en 10.
- **Hôtel de ville et territoire** : au rang E, l'affiche « Fonder sa cité » donne l'hôtel de ville. Posé dans
  Arcanum Mortem, il fonde la cité (une par joueur) et un territoire carré où personne d'autre ne peut casser ni
  poser de blocs. Clic droit : la fenêtre de la cité, les frontières dorées, et le passage à l'âge suivant contre des
  pièces (6 âges : Fondation 65×65 blocs, Village, Bourg, Ville, Royaume, Empire 257×257).
- Nouveau chapitre « La Grande Guilde » dans le guide. Commandes (op) : `/guilde aller`, `/guilde points <n>`,
  `/guilde rang <0-7>`, `/guilde reset`, `/guilde reconstruire`.
- Provisoire : l'apparence de la maîtresse de guilde (corps de joueur) et la salle (construite par le code), en attendant
  le personnage et le bâtiment choisis par colfab77.

## Les grands menus refaits (21 décembre)
- **Nouvel habillage** : cadres ouvragés en métal avec gemmes, plaques de titre, icônes, propres à chaque univers
  (or et bleu pour la guilde, bronze à griffes pour les dragons, argent lilas pour les papillons, cuivre et rouages
  pour les compagnons). Image fabriquée par `outils/menus/fabriquer.py`, dessin commun dans `ui/client/Decor.java`.
- **Bâton du Dompteur, Bâton du Papillonnier et Ligavox** ont maintenant la même présentation : la créature en 3D, sa vie
  et son état à gauche, les ordres en cartes avec icône à droite, l'explication de la carte survolée en dessous. En bas,
  une vignette par créature : un clic passe de l'une à l'autre (molette ou flèches du clavier aussi).
- **Papillons** : le menu montre l'espèce, le bienfait en selle et le pouvoir (touche R). « Sacoches » est grisé s'il
  n'en porte pas.
- **Compagnons** : deux onglets, « Ordres » (attitude, ce qu'elle fait en ce moment, tâche à annuler, actions) et
  « Aptitudes » (points à placer). Jauges de vie et d'expérience.
- **Tableau des quêtes** : affiches de parchemin clouées sur du bois, avec un sceau de cire de la couleur du rang, l'objet
  demandé et l'état (en cours, faite, verrouillée). Filtre par rang en haut, progression vers le rang suivant, et
  l'affiche choisie en grand à droite.
- La carte d'aventurier et la fenêtre de la cité prennent le même cadre.
- Essai visuel : `sorts=menus` ouvre et photographie tous ces menus.

## Retours en jeu sur les créatures (21 décembre)
- **Volf** : les ailes étaient à l'envers (plumes devant) ; les plumes partent maintenant vers l'arrière.
- **Loup licorne et Volf** : bien plus gros (loup 1,7 × 2,1 ; Volf 2,2 × 2,4) et **5 pelages** chacun, choisis au hasard
  à l'apparition (toujours le même pour une bête) : loup neige, argent, crème, nuit et **aurore** (rare, environ 1 sur 25) ;
  Volf anthracite, roux, acier, cendre et **sang** (rare).
- **Hippo des sables** : refait en gros monstre anguleux (2,6 × 2,4, plus de 4 blocs de long) : blocs massifs, cuirasse de
  plaques osseuses et pointes sur le dos, énorme gueule carrée à défenses, pattes en piliers. Il s'enfouit toujours dans le sable.
- **Pingouin** : corps et tête en blocs anguleux au lieu de formes arrondies (plumes et bec en 4 pétales gardés).
- **Abominotouffe** : le modèle d'origine revient (avec ses textures et animations d'origine), agrandi 1,6 fois
  (le petit 1,4 fois). Le bug « l'œuf fait apparaître la version sans laine, la cisaille fait apparaître la laine » venait
  de l'inversion des deux modèles : il disparaît avec le retour du modèle d'origine.
- **Nouveau : le Yack** (ancienne version 3 de l'abominotouffe) : plus grand, poil long en plusieurs couches, cornes de
  bélier écartées en diagonale pour bien les voir. À la cisaille il donne 2 à 4 blocs de laine et passe en version tondue ;
  la toison repousse quand il broute (ou toute seule au bout d'un moment). Se reproduit avec la fleur de givre ou le blé ;
  le petit est un yack en miniature. Apparaît dans les biomes froids du mod ; œuf dans l'onglet du clan kobold.

## Aetheria : rayon d'autonomie triplé (retour du 21 décembre)

- En attitude **Autonome**, elle peut s'éloigner jusqu'à **60 blocs** de toi (avant 20) : elle cherche du travail
  autour d'elle, ramasse le butin et chasse dans cette zone. Au-delà, elle revient (et se téléporte au-delà de 72 blocs).
## Murets des blocs des peuples sans texture (21 décembre)
- Les 4 murets (briques naines, roche de nid, briques de neige, grès des dunes) s'affichaient sans texture : leur
  fichier d'état utilisait les noms de Minecraft 1.17 (`north_wall`) au lieu de ceux de la 1.16 (`north`). Corrigé dans
  `outils/blocs_peuples/fabriquer.py`. Escaliers, dalles, barrières, portillons, tapis et panneau shoji vérifiés.

## La forge des sorts de nécromancie (21 décembre)
- À l'**autel nécromancien**, nouveau bouton **Forger** : on compose son propre sort avec des **glyphes**, sur 5 cases.
  Un sort = 1 forme (Orbe, Toucher, Cercle, Soi) + 1 ou 2 effets (Os, Sang, Âme, Malédiction, Chaînes, Relève) + des rites
  (Puissance, Étendue, Durée, Écho, Fourche, Hâte). L'écran montre le prix en mana, la recharge et ce que fait le sort.
- Un livre vierge devient un **Grimoire forgé**, avec le nom qu'on lui donne. Il se lie à la roue (touche R) comme les autres.
  Remis dans la forge, il peut être regravé sans autre livre.
- **16 glyphes**. Orbe et Os sont connus dès le départ, 10 se fabriquent (cendre d'os, sang de terre, une pièce et un
  ingrédient), 4 tombent des boss : Chaînes (Reine), Relève (Géant), Écho (Empereur), Fourche (Dragon Squelette).
  Clic droit pour apprendre un glyphe. Il reste connu après la mort.
- **Recharge courte** après un sort de ce moteur : une demi-seconde, plus 1 seconde par tranche de 200 mana.
- Les **6 livres de combat** (malédiction, emprisonnement, armée d'os, drain de vie, zone de dégâts, transmutation) passent
  par le même moteur, au même prix en mana : cercles runiques, pics d'os, chaînes et rubans de sang à la place des anciens
  blocs à effet. Ils ne blessent plus le lanceur ni ses invocations. L'armée d'os se bat pour toi (avant, elle attaquait aussi
  le joueur). Accroupi, la transmutation change toujours le bloc visé.
- Les squelettes levés par un sort durent 30 secondes (50 avec Durée), 4 au plus, et ne comptent pas dans la limite de 5 invocations.
- Guide : 5 pages dans le chapitre Nécromancie. Commandes (op) : `/necro glyphes` (tout apprendre), `/necro oublier`.

## Bébé pingouin retiré (21 décembre)
- Le bébé pingouin n'apparaît plus : plus d'apparition naturelle, son œuf n'est plus dans l'onglet créatures, et les
  œufs de pingouin font maintenant éclore un **pingouin adulte**. La créature reste déclarée dans le code pour ne pas
  abîmer les mondes existants, ce qui permet de la remettre facilement si besoin.
## Cercle des offrandes : nouvelle pierre sculptée (retour du 21 décembre)

- La pierre sculptée du cercle éveillé (à la place des briques sculptées) n'a plus la tache sombre du nœud : c'est un panneau de pierre claire sculpté d'une **fougère elfique en relief**, avec un cadre à biseau, quatre clous d'or vieilli et un peu de mousse. Les cercles déjà construits prennent la nouvelle texture tout seuls.

## Aetheria : dromaxe, dragon en vol, parade et veille (retour du 21 décembre)

- **Dromaxe** : viser ton dromaxe (ou une autre monture du mod) au Ligavox en fait sa monture ; elle ne l'attaque plus.
  Plus généralement, elle ne frappe jamais une de tes créatures (dromaxes, rats, dragons, familiers, invocations), et
  le Ligavox dit « C'est une de tes créatures » si tu en vises une qui ne se monte pas.
- **Dragon** : quand elle monte un dragon légendaire et te suit en vol, le dragon passe vraiment en mode vol
  (animations de vol, il ne retombe plus) et se pose quand vous atterrissez.
- **Parade** : un coup porté de face a 30 % de chances d'être paré (plus avec la Vivacité) : étincelles, bruit de
  bouclier, aucun dégât, et riposte immédiate si l'ennemi est au contact. Jamais dans le dos.
- **Coupe les flèches** : une flèche ou un projectile qui file vers toi près d'elle est tranché en vol.
- **Veille** : un monstre qui arrive dans ton dos (ou un creeper) est marqué en surbrillance, avec un tintement et
  son nom dans la barre de message. Elle signale aussi les minerais précieux cachés près d'elle (diamant, émeraude,
  or, lapis, minerais du mod...), avec la distance et la direction (« 6 blocs sous toi, au nord-est ») et des
  étincelles vertes sur le bloc. Un même filon n'est signalé qu'une fois.

## Clan de Noël (22 décembre)
- Nouveau clan dans la neige d'Arcanum Mortem (Froid d'hiver, Mont Blizzard, Vallée du Blizzard) : **Père Noël** (boss,
  marteau-cloche, pluie de cadeaux piégés), **Mère Noël** (givre, soigne le clan), **Père Fouettard** (fouet qui ramène la
  cible), **lutins** garde, artificier et archer (3 teintes). Œufs dans l'onglet « Clan de Noël ».
- **Neutre toute l'année** : ils n'attaquent que si on frappe l'un des leurs, et alors tout le clan (28 blocs) réplique.
  Clic droit : ils parlent. En décembre, ils sortent aussi le jour.
- **Cadeaux piégés** : ils se promènent seuls ou font semblant d'être un vrai paquet. Ouverts ou frappés, ils courent et
  explosent (aucun bloc cassé). Détruits à temps, ils laissent parfois un vrai cadeau.
- **Cadeaux de décembre** (date réelle) : un cadeau par jour jusqu'au 31, un grand le 24 et le 25. Celui du 24 contient
  toujours le grelot du traîneau. Le Père Noël en donne un de plus par jour (clic droit).
- **Traîneau de guerre** à deux rennes, 2 places, rapide sur la neige, et il vole (Espace monte, Ctrl descend).
- Chapitre « Clan de Noël » dans le guide. Commandes (op) : `/noel cadeau`, `/noel grand`, `/noel fete oui|non|auto`.
- Fichiers : code dans `noel/`, modèles, textures et animations dans `outils/noel/fabriquer.py`, butin dans `loot_tables/noel/`.

## Polar Puffle, escargot polaire et cigogne-phénix (22 décembre)

- **Polar Puffle** refait : grand pélican des glaces (4 blocs de haut, 11 d'envergure). Il vole, marche, flotte, dort la
  nuit et chasse les poissons. 40 PV. Clic droit avec du poisson : il l'avale et rend parfois du fer ou un élixir.
- **Escargot polaire** refait de zéro : bête de bât paisible (60 PV). Fleur de givre pour l'apprivoiser, puis une selle et
  un coffre. Clic droit pour monter, accroupi + clic droit pour ouvrir le coffre (27 cases). Il monte les blocs.
  Sa bave couvre la glace sur 3 blocs de large : on n'y glisse plus, et la glace redevient normale après une minute.
  Blessé, il rentre dans sa coquille. Il est aussi plus rare qu'avant (1 ou 2 au lieu de 3 ou 4).
- **Cigogne-phénix d'or** (nouvelle, œuf dans l'onglet Grues de lumière) : environ 80 blocs d'envergure. Elle tourne dans
  le ciel, descend vers un joueur qui tient de la **poudre lumineuse**, et porte jusqu'à 4 joueurs. Le premier la guide du
  regard en avançant. Quand on descend, on tombe en plume. Pas encore de palais ni d'apparition naturelle.
- Modèles, textures, calques lumineux et animations : `outils/epique/fabriquer.py`.

## Loup à corne, Volf, hippo des sables et Abominotouffe refaits (22 décembre)

- **Loup à corne** : grand loup des neiges (dos à 2,6 blocs), 40 PV et 6 de dégâts, galope quand il chasse, se couche quand on lui
  dit de rester. Cinq pelages (neige, argent, crème, nuit, aurore rare). Meutes de 2 ou 3 au lieu de 4.
- **Volf** : même famille, bien plus gros, cornes, chaînes brisées et plumes vers l'arrière. Il devient un boss de zone :
  300 PV, 14 de dégâts, barre de vie. Cinq pelages, dont un rare. Butin : 6 à 12 givrelithes, des plumes, des bouts
  de chaîne, et des diamants ou des émeraudes.
- **Hippo des sables** : colosse de 9 blocs de long, 150 PV, 12 de dégâts, solitaire. Au calme sur du sable il s'enfouit : on ne
  voit que ses yeux, ses cornes et la ruine de son dos. À moins de 7 blocs il jaillit et projette le joueur en l'air.
- **Abominotouffe** : modèle d'origine embelli et agrandi (environ 3 blocs), version tondue avec un motif peint. 30 PV. Le petit compagnon a le même style, en bébé.
- Modèles, textures, lueurs et animations : `outils/epique/fabriquer.py betes`. Rendu commun : `nord/EpiqueRendu.java`.

## Cinq grands serpents (22 décembre)

Nouvelles créatures rares de la dimension du mod (jamais dans l'Overworld), avec leurs œufs d'apparition dans l'onglet
des dragons. Modèles et animations : `outils/serpents/`, code : paquet `serpent/`.
- **Serpent à sonnette d'Égypte** (Dunes sans fin, Désert de Braises Blanches) : souffle de sable brûlant qui aveugle, morsure venimeuse.
- **Serpent à plumes** (forêt de bambou, Sanctuaire Verdoyant) : il vole, paisible ; bourrasque qui repousse et soulève.
- **Basilic** (Terres de Sécheresse, Lac de la Désolation) : le seul qui attaque à vue. Son regard pétrifie ceux qui le
  regardent : il faut détourner les yeux.
- **Serpent des glaces** (Montblizard, Vallée du Blizzard, Givrelame), à plumes bleues ou rouges : souffle de givre qui ralentit.
- **Grand serpent des glaces à collerette** (Givrelame) : il ouvre sa collerette et lance une vague de froid autour de lui.
- Les serpents au sol non agressifs préviennent d'abord (ils se dressent et sifflent) ; ils attaquent si on reste collé
  à eux plus de quelques secondes, ou si on les frappe.

## Armure de givrelithe et Oricron (22 décembre)

- **Armure de givrelithe** : nouveau modèle (acier noir gelé, éclats de glace, fourrure de yéti, heaume à cornes, cape qui se
  soulève quand on court) et nouvelles icônes. Même protection. Le plastron demande un **cœur du Grand Yéti** au centre.
- **Oricron** : nouveau minerai rare, sous y 14, pioche en netherite. Oricron brut, lingot et bloc.
- **Lame et lance d'Oricron** : nouveaux modèles, la lance est bien plus longue en main. Mêmes dégâts. Elles se fabriquent
  enfin (lingots d'Oricron, émeraude, os) et se réparent au lingot.
- Les anciens modèles des deux armes sont gardés, visibles en jeu avec `{CustomModelData:1}` à la fin du `/give`. Pour y
  revenir : `python3 outils/givrelithe_oricron/fabriquer.py --anciennes-armes`.
- Étiquettes Forge communes (`forge:ingots`, `forge:ores`, `forge:gems`) : elles ne contenaient que le dernier minerai du
  mod, elles les contiennent maintenant tous.

## Aetheria : elle finit ce qu'elle commence (retour du 22 décembre, « elle décroche très vite »)

- **Plus de va-et-vient entre deux blocs** : avant, après chaque bloc cassé elle rendait la main pendant une seconde
  et repartait vers toi, puis revenait. Maintenant elle enchaîne directement sur le bloc suivant.
- **Chantier** : quand elle se met à miner, couper ou récolter parce que tu le fais, elle s'engage à finir la zone
  (« Je finis cette zone, même si vous partez »), même si tu passes à autre chose. Le chantier dure 2 minutes après
  son dernier bloc et s'arrête quand la zone est vide (« Zone terminée ») ou si tu pars à plus de 24 blocs.
- **Elle reprend après une interruption** : un combat, une esquive ou une réparation ne lui fait plus oublier son
  travail. Elle dit « Je reprends où j'en étais » et y retourne.
- **Moins distraite** : un bloc entamé passe avant le reste (sauf un danger ou un combat).

## L'Ordre du Serment Brisé : chevaliers corrompus (22 décembre)

- **Le Chevalier Maudit** (ancien « Chevalier boss ») et ses trois suivants, **le Faucheur**, **le Briseur** et **le Porte-Serment** :
  nouveaux modèles animés (marche, course, coups, chute), avec des parties qui brillent dans le noir.
- **Combat du boss** : en plus de sa charge, il abat Parjure au sol (un cercle violet montre la zone ; sauter évite l'onde),
  balaie avec sa serre (flétrit et le soigne) et, à mi-vie, repousse tout le monde et relève ses suivants tombés.
- **Leurs armes en main** : fauchard, marteau et épée ont le même modèle que ceux des chevaliers et se réparent au fer.
  Mêmes dégâts qu'avant. Nouveaux : **Parjure**, l'espadon du boss (rare), et l'**écu du serment brisé**, un vrai bouclier.
- **Quatre armures à porter** : Faucheur (rapidité), Briseur (force), Porte-Serment (résistance), Chevalier Maudit (force, et qui
  frappe le porteur se flétrit). Le pouvoir demande l'armure complète. Elles se réparent au fer.
- **Butin** : un suivant lâche parfois un morceau de son armure (12 %). Le boss lâche toujours un morceau de la sienne et un
  morceau de celle d'un suivant ; Parjure 20 %.
- **Armure du guerrier nécromancien** : nouveau modèle d'os et d'or, âmes vertes lumineuses. Même protection.
- Tout est écrit par `python3 outils/chevaliers/fabriquer.py`.
## Vampires (lot 2) : une cour plus sombre, ses espions et ses montures

- **Les 7 nobles enrichis**, dans un style plus « hard fantasy » : Sanguina porte un sceptre et des épaulières à pointes, Lyssandra une dague rituelle, Vermilia un grimoire qui flotte, Maximilien sa chaîne de chambellan et une rapière, Mordred sa bourse et sa chaîne de montre, Ravena des chauves-souris brodées sur la cape, Lilispera un éventail. Broderies en rinceaux, armures filigranées, runes qui luisent.
- **La canne de Mordred** est maintenant droite dans sa main.
- **Vladislav Sombreflamme** (ministre des Ombres et des Espions, 1,90 m) : *Voile d'ombre*, il disparaît dans une nuée de chauves-souris, t'aveugle et te fait briller (on te voit à travers les murs).
- **Varlock Cœur-de-Nuit** (maître vampire, 1,85 m, épée runique) : *Lame de sang*, il bondit sur toi, entaille et boit.
- **Le Chuchoteur des Ombres** : le grand-duc géant de Lilispera, une monture (onglet des dragons, trois blocs de haut). Hululement qui glace et fait briller, coup d'ailes qui aveugle, piqué serres en avant ; son cavalier voit la nuit.
- **Nocturn, le dragon de Sanguina** : grande wyverne noire aux membranes violettes déchirées. Monture (onglet des dragons) : brume de sang qui ronge et le soigne, coup d'ailes qui aveugle, pluie de sang en vol. Il se soigne la nuit et ne s'en prend pas aux vampires.
- **Sombrevol** : grande chauve-souris de monte à selle de cuir. Cri qui assourdit, morsure en piqué, et son cavalier voit dans le noir. Mange des fruits.
- Visages refaits sur le modèle d'Aetheria : grands yeux qui s'allument, fard sombre, menton, chevelures en volume. Tous les nobles ont maintenant la taille d'Aetheria ou un peu plus.
- Sombrevol agrandi (une vraie monture, environ 9 blocs d'envergure ailes ouvertes).
- Aucun bâtiment : le château viendra plus tard.

## Le peuple des lézards, ses montures et l'Hydre du Marais (22 décembre)

Nouveau peuple au look inca, maya et aztèque, dans la dimension du mod seulement (Lacs de cratère volcanique, Lac de la
Désolation). Pas de bâtiment ni de biome pour l'instant. Œufs dans le nouvel onglet « Peuple des lézards », chapitre dans
le guide. Modèles et animations : `outils/lezards/`, code : paquet `lezard/`.
- **Six rangs**, trois robes chacun : Œil-de-Liane (caméléon invisible, sarbacane empoisonnée), Guerrier-Jaguar (bond et
  bouclier), Guerrier-Aigle (longue lance), Gardien du Temple (caïman géant, massue), Prêtre du Soleil (rayon brûlant,
  soins), Empereur-Serpent (chef, son cri renforce les siens).
- Ils **préviennent d'abord** par un cri ; ils attaquent si on reste sur leur territoire ou si on frappe l'un d'eux.
- **Lézard de guerre** : la variante du lézard à collerette des fennecs, que ce peuple leur achète. Plus grand, quatre
  robes, selle tissée, puis harnais d'or, de plumes et d'obsidienne. On peut le récupérer quand ses maîtres ne sont plus là.
- **Crapaud-Tonnerre** : monture sauvage des lacs, grands bonds, onde de choc quand il retombe.
- **Hydre du Marais** (boss, 500 points de vie, quatre robes) : morsures en série, souffle d'acide, coup de queue, cri à
  mi-vie. Ses blessures se referment, sauf si on la brûle.

## Les deux hôtesses (22 décembre)
- **Maîtresse de la Grande Guilde** : nouveau modèle animé (comme Aetheria). C'est une bourgeoise victorienne en violet avec un corset noir à baleines d'or, un jabot de dentelle et une broche d'améthyste. Elle porte un haut chignon et un petit haut-de-forme à plumes, et tient le registre de la guilde.
- **Véloria**, l'hôtesse de ta cité (d'après son portrait) : robe bordeaux, longs cheveux auburn ondulés, yeux verts, clés et bourse à la ceinture.
  - Elle arrive quand tu poses ton hôtel de ville et se promène autour.
  - Clic droit sur elle : la fenêtre de ta cité.
  - Si elle disparaît, un clic droit sur l'hôtel de ville la fait revenir. Si l'hôtel de ville est cassé, elle s'en va.
  - On ne peut pas la blesser (sauf en créatif). Œuf dans l'onglet de la Grande Guilde.

## Le bestiaire : sept nouvelles créatures (22 décembre)
Toutes vivent dans la dimension du mod. Les boss naissent avec le terrain, dans les zones **jamais explorées** ; sinon, œufs dans l'onglet des créatures.
- **Fenrir** (boss, 650 PV, Givrelame) : crocs, griffes, souffle de givre, bond, ruée. Son hurlement affaiblit et appelle la meute.
- **Le Décharné** (180 PV, Mont Blizzard et Vallée du Blizzard, la nuit) : il s'enfonce dans la neige et ressort dans ton dos. Il craint le feu.
- **Le Taureau Céleste** (boss, 700 PV, Désert de Braises Blanches) : foudre, bourrasque, piqué. Si sa charge finit dans un mur, il est sonné 3 secondes.
- **Le Golem Ancien** (boss, 800 PV, 7 blocs, pierre ou sable) : il dort en rocher et se réveille quand on l'approche ou qu'on le frappe. La pioche le blesse mieux.
  - Il laisse son **cœur** : posé au sol, il devient un golem à toi en 30 minutes (la pierre et les minerais l'aident). Adulte, on monte sur ses épaules ; ses sauts ébranlent le sol.
- **La Matriarche** (boss, 550 PV, trois robes selon le lieu) : venin, toiles, bonds, couvée d'araignées.
  - Elle laisse son **œuf** : l'araignée grandit en 20 minutes (la viande l'aide). Sellée, elle grimpe aux murs et ne craint pas les chutes.
- **Hippocampe** (lacs et rivières, trois robes) : il s'apprivoise avec des algues, puis se selle. Son cavalier respire et voit sous l'eau.
- **Flakes** refaits (modèle et comportement) : ils ont quitté la neige pour la forêt des pétales. Ils fuient, se cachent sous leur chapeau, suivent leur chef, cultivent, et ne pensent qu'aux pommes.

## Quatre dragons à pattes (22 décembre)

Très rares, dans la dimension du mod. On les apprivoise, on les selle, on les monte et on les commande comme les autres dragons ;
vaincus, ils laissent leur œuf. Touche V en selle : leur capacité propre.

- **Dragon de Terre** (terres de sécheresse, cratères volcaniques) : il se dresse et retombe, une vague de terre projette tout devant
  lui ; sa queue fauche autour de lui. V : *Peau de pierre*. Mange des minerais (diamant, émeraude, lingots, charbon).
- **Dragon de Lumière** (royaume du Dieu Dragon, sanctuaire verdoyant) : vole, souffle un rayon de soleil terrible pour les
  morts-vivants, qu'il chasse de lui-même. V : *Aube*, soigne et purifie les alliés. Mange pommes et carottes dorées, pierre lumineuse.
- **Dragon Fleur** (forêt des pétales, sanctuaire verdoyant) : pollen toxique, tempête de pétales qui soigne ses amis, plane sur ses
  feuilles (garder Espace en l'air). V : *Floraison*, fait pousser les cultures. Mange miel, baies, fleurs.
- **Tarasque** (lac de désolation, cratères volcaniques) : elle attaque ceux qui approchent, sauf s'ils tiennent sa nourriture (viande, poisson, pain,
  pomme dorée). Haleine brûlante, dard venimeux. V : *Carapace*, blesse qui la frappe.
- **Grands serpents** : leur animation de mort va maintenant jusqu'au bout.

## Peuple des lézards : corrections après essai dans un vrai Minecraft (22 décembre)
- **Attaques bien visibles** : l'animation de repos écrasait celle d'attaque, les bras et les cous bougeaient à peine. Corrigé pour les
  lézards, l'Hydre et toutes les tribus bâties sur le même code (rats, fennecs, etc.), voir `outils/OrdreAnimations.java`.
- Le Gardien du Temple et l'Empereur-Serpent jouent leur coup de massue en entier.
- Essai visuel automatique : `essai-visuel.yml` avec `sorts=lezards`.

## Attaques visibles pour tous les mobs (22 décembre)
- Dans presque tout le mod (88 fichiers de créatures : yétis, loups, papillons, squelettes, tortues, vampires, clan de Noël, grands serpents, grandes
  bêtes…), l'animation de marche ou de repos écrasait celle de l'attaque. Les coups se voient maintenant en entier.
- Un mob qui meurt ne rejoue plus son attaque.
- Essai visuel : `essai-visuel.yml` avec `sorts=attaques` (22 mobs filmés en train de frapper).

## Toutes les autres fenêtres remises au goût du jour (retour du 22 décembre)

- **Sept nouveaux cadres ouvragés**, un par univers : nécromancie (os et or), tortues (jade), alchimie (cuivre), fennecs (laiton),
  Vide (nuit étoilée), Forge-Noire (bronze) et herboristerie (feuillage). Boutiques, coffres, alambics, ruche, fumoir, enclume,
  autels, pierres du Vide, journal de quêtes, dialogues et herbier les utilisent.
- **Menus des invocations refaits** : la créature en 3D, les cinq ordres en cartes avec leur explication, et pour la troupe
  des cartes à cocher. « Renvoyer » demande une confirmation.
- **L'inventaire** prend la couleur de la fenêtre au lieu d'un bloc gris.
- **Coffres d'or et de mithril** : plus larges et moins hauts, ils dépassaient de l'écran. Leur contenu ne bouge pas.
- **Plan du champ** et **marché des tortues** : plus compacts, le titre n'est plus coupé.
- Textes qui se chevauchaient corrigés (alambic, marchand fennec), offres trop chères plus lisibles.
- **Journal de quêtes** : les onglets ne cachent plus le titre de la quête, et les récompenses se lisent sur fond clair.

## Aetheria : « remplis ce coffre » et fabrication en chaîne (22 décembre)

- **Remplis ce coffre** : montre un coffre au Ligavox, puis un arbre ou un filon. Elle ne s'arrête plus à la fin
  du premier arbre : tant que le coffre a de la place, elle passe à l'arbre (ou au filon) suivant à moins de 24 blocs,
  vide son sac dans le coffre quand il est plein, et continue (20 minutes au plus). Son menu affiche « couper du bois
  jusqu'à remplir le coffre ».
- **Fabrication en chaîne** : pour faire des torches, si elle a du charbon mais pas de bâton, elle transforme une
  bûche en planches puis en bâtons, comme à l'établi.

## Six nouvelles créatures à apprivoiser (22 décembre)

Très rares, dans la dimension du mod. Vaincues, elles laissent leur œuf ; en créatif, leurs œufs d'apparition sont dans l'onglet Dragons.

- **Petit Dragon Nocturne** (bambous, sanctuaire verdoyant, lac de désolation, la nuit seulement) : dort le jour, très rapide en vol, surtout la nuit.
  Souffle d'étoiles qui aveugle. V : *Voile de nuit*, invisibles tous les deux. Mange membrane de fantôme, chorus, lapin, baies.
- **Dragon Long d'Orient** (royaume du Dieu Dragon, bambous) : nage dans le ciel, jet d'eau et de foudre. V : *Perle de pluie*, appelle ou chasse
  la pluie, éteint les feux, arrose les champs. Mange nautile, poissons, prismarine, lapis.
- **Petit Dragon Lent** (terres de sécheresse, sanctuaire, forêt des pétales) : ne vole pas, mais avec sa selle il porte 27 cases (V, ou accroupi
  + main vide). Vapeur brûlante, coup de queue. Mange foin, pain, pommes, légumes.
- **Phénix** (cratères volcaniques, désert de braises blanches) : toujours en vol, renaît de ses cendres une fois par jour. V : *Larmes*, soigne et
  protège du feu. Mange blaze, crème de magma, pomme dorée.
- **Dragonnet d'épaule** (forêt des pétales, bambous, sanctuaire) : clic main vide, il saute sur l'épaule ; V, il redescend. Il pique ceux qui
  t'attaquent, feule quand un monstre te vise, amortit les chutes. Mange émeraude, gâteau, cookies, baies.
- **Cocatrix** (terres de sécheresse, lac de désolation) : un peu plus petit que le joueur, compagnon sans selle. Regard qui pétrifie, queue
  venimeuse, chante au lever du jour. Mange graines, araignées, lapin, carotte dorée.
- Un dragon apprivoisé n'empêche plus les dragons sauvages d'apparaître autour de lui.

## Grimoire des Arcanes, Guide de Lemope et livre de cuisine refaits (22 décembre)

- **Trois vrais livres ouverts**, avec leur reliure : cuir vert et or pour le guide, cuir rouge et cuivre pour la cuisine, cuir violet
  et pages de nuit pour le grimoire. Les pages se tournent, avec le bruit du papier.
- **Une icône pour chacun des 90 sorts** et un blason par élément, dans le grimoire, la roue et le petit cadre de magie.
- **Grimoire** : page d'accueil avec les éléments en cercle et ta progression, le coût, la force du sort là où tu te trouves,
  et comment l'apprendre. On **glisse un sort** sur une case de la roue (cliquer puis cliquer marche toujours).
- **Guide** : six rubriques à gauche, leurs chapitres à droite, une **recherche** (nom d'objet, de créature ou de lieu),
  « Reprendre ma lecture », et une étoile sur les chapitres nouveaux ou agrandis.
- Les chapitres **« Autres terres » et « Élémentaires »** (39 pages) existaient mais ne s'ouvraient nulle part : ils sont dans le guide.
- **Prévu pour grandir** : un élément, un sort, un chapitre ou une rubrique de plus s'affiche tout seul (voir `CLAUDE.md`).

## L'océan : lagon, sirènes et kraken (22 décembre)

- **Lagon des sirènes**, nouveau biome de la dimension : eau turquoise, coraux, poissons tropicaux, pics de pierre qui percent la surface.
- **Fosse du kraken** : au milieu du lagon, l'eau devient bleu nuit et le fond tombe. Des noyés et des gardiennes y rôdent.
- **Sirènes chanteuses** (30 PV) et **gardiennes** (50 PV), trois couleurs dont une nacrée rare. Paisibles : en blesser une fâche les autres.
  Les gardiennes chassent les noyés. Une **fleur** offerte à une chanteuse : 8 minutes à respirer et voir sous l'eau, 2 minutes de nage rapide.
- **Le Kraken**, boss de 900 PV : fouet, étreinte (20 dégâts pour qu'il lâche), encre, et tourbillon sous la moitié de sa vie. Il coule les barques.
  Il ne quitte pas sa fosse, n'attaque que ceux qui sont dans l'eau ou en barque, et un kraken vaincu ne revient jamais dans la même fosse.
  Butin : cœur de la mer, trident, orichalque, diamants, nautiles, encre, prismarine.
- **Il nage vraiment** (retour de test) : des rondes au fond quand il est seul ; en combat il frappe trois fois, replonge et tourne autour de toi.
  Trop frappé de près, il crache son encre, te repousse et s'enfuit. Sa zone touchable a la taille de son corps, et ses coups bousculent aussi ta monture.
- L'océan n'apparaît que dans les zones de la dimension qui ne sont pas encore explorées.

## Le peuple des pandas et le grand tigre blanc (22 décembre)

Un nouveau peuple dans la forêt de bambou (Sōkōno Mori). Œufs dans l'onglet « Peuple des pandas », nouveau chapitre dans le guide.

- **Paisibles** : ils n'attaquent jamais un joueur les premiers et chassent les monstres autour d'eux. Si on en frappe un, tous ceux
  qui sont autour réagissent. On peut dormir près d'eux.
- **Sentinelle de bambou** : longue lance ; à plusieurs, elles se couvrent et encaissent 40 % de moins.
- **Lutteur de jade** : trois coups de suite, le dernier projette tous les ennemis autour.
- **Maître du thé** : soigne les siens, brûle et ralentit les ennemis. Clic droit à main vide : il offre un thé (régénération et cœurs
  en plus), une fois toutes les 5 minutes.
- **Éclaireuse rousse** : panda roux archère ; coup de pied si l'ennemi est trop près.
- **Général de la forêt** : toujours sur un tigre blanc harnaché, large coup de lame, cri qui donne force et vitesse aux siens.
- **Grand tigre blanc** : monture très rare. Sauvage, il s'apprivoise avec de la viande (une chance sur neuf par morceau), puis selle, puis
  coffre (harnais de guerre et 9 cases). Celui du général n'est prenable que lorsqu'il n'y a plus de panda autour.

## Le tigre aux ailes de feu (22 décembre)

Seconde monture du peuple des pandas, dans la forêt de bambou. Œuf dans l'onglet « Peuple des pandas ».

- **Il vole** : Espace pour décoller et monter, Ctrl pour descendre, et il va où tu regardes. Au sol, il court comme le tigre blanc.
- **Souffle de feu** : touche R sur son dos (toutes les 4 secondes). Il brûle les ennemis devant lui, jamais les blocs, ni tes familiers.
- **Il ne craint pas le feu**, et son cavalier non plus tant qu'il est sur son dos. Pas de dégâts de chute.
- **Encore plus rare** que le tigre blanc, et plus difficile à apprivoiser (une chance sur quinze par morceau de viande). Un général sur huit en monte un.
- **Vue du cavalier** : sur les deux tigres, la vue à la première personne est plus haute, comme sur les dragons, pour voir par-dessus leur tête.
  En vue extérieure (F5), la caméra recule plus sur le tigre aux ailes de feu, pour voir ses ailes.

## Géants vikings et trolls (22 décembre)

Six créatures nouvelles, dans la dimension du mod seulement. Œufs dans l'onglet des créatures, nouveau chapitre « Géants et trolls » dans le guide.

- **Géants vikings** (Montblizard, vallée du blizzard, Givrelame) : ils laissent les joueurs tranquilles et attaquent les trolls. Si on en
  frappe un, tous ceux du coin arrivent. On peut dormir près d'eux.
  - **Jarl** (400 points de vie, barre de vie en combat, rare) : coup de hache, balayage, onde runique qui projette et ralentit.
  - **Guerrière au bouclier** : charge à la lance ; de face, son bouclier arrête la moitié des dégâts quand elle n'attaque pas.
  - **Berserker à l'ancre** : sous 40 % de vie, il devient plus rapide, plus fort et plus résistant.
- **Trolls**, la nuit. Au soleil ils se changent en **pierre** (dégâts divisés par cinq, sauf à la pioche) et se réveillent à l'ombre ou à la nuit.
  - **Troll moussu** (Froidhiver, Sanctuaire verdoyant) : se soigne tout seul, sauf s'il brûle.
  - **Troll à deux têtes** (Givrelame, vallée du blizzard) : ses têtes se disputent ; son marteau projette tout le monde en l'air.
  - **Troll passeur** (lacs) : il réclame un péage. Clic droit avec une pièce, une pépite ou un lingot d'or, ou une émeraude : un jour de paix et
    un petit cadeau. Si on reste devant lui sans payer pendant 15 secondes, il attaque ; si on s'éloigne, il laisse partir.

## Roues des sorts refaites (22 décembre)

- **Roue de la magie (Z)** : cercles de runes à la couleur du sort visé, cases de métal, médaillon au centre avec le sort, son rang et son prix.
  Un sort trop cher pour ta réserve est grisé. Les touches 1 à 9 et 0 choisissent directement une case.
- **Roue du nécromancien (R)** : même style, en rouge sang, avec les noms à côté des cases.

## Les seigneurs vampires, maîtres des Exsangues (22 décembre)

Cinq vampires gothiques à l'ancienne, rivaux de la cour d'Arkhangrad (ils s'attaquent à vue). La nuit, dans la Valse Macabre et au Lac de
la Désolation, rares, avec un ou deux Rampants. Clic droit : une révérence et une réplique. Ils n'attaquent jamais un joueur en premier, et
tant qu'ils sont en paix leurs Exsangues non plus. Frapper le seigneur ou l'une de ses bêtes les lance tous. Le soleil les affaiblit.

- **Le Vicomte** (200 PV) : fente, moulinet, et un coup de chapeau pour réapparaître dans ton dos. Laisse parfois sa **canne-épée** (clic
  droit : une fente qui transperce).
- **Le Comte** (240 PV) : s'enfonce dans son ombre et ressort derrière toi, longues griffes, cercles de peste.
- **Le Duc** (320 PV) : ligne de pals qui jaillit du sol, charge, grand coup de lance, ordre qui renforce ses bêtes.
- **La Marquise** (220 PV) : baiser qui boit le sang à distance, valse funèbre, charme qui attire.
- **Boss : le Maître** (900 PV, naît avec le terrain) : piliers de sang, nuée de chauves-souris, disparition, et un regard qu'il ne faut pas
  croiser. Laisse toujours son **médaillon** (clic droit : tu files jusqu'à 12 blocs, invisible 4 secondes).

## Les Exsangues, la seconde espèce de vampires (22 décembre)

Des vampires bestiaux, à l'opposé de la cour d'Arkhangrad. Ils vivent dans la Valse Macabre, au Lac de la Désolation et (sauf la Pleureuse
et le boss) à Froidhiver. Chaque morsure les soigne, le feu les blesse davantage. Œufs dans l'onglet des créatures, chapitre dans le guide.

- **Le Rampant** : goule aveugle en meute. Il sent sa proie à travers les murs mais la perd dans l'eau. Affamé (ventre noir), il court et
  bondit ; après trois morsures (ventre rouge), il est soigné et lent pendant une minute. Le soleil le brûle.
- **Le Veilleur pendu** : dort au plafond, drapé dans ses ailes ; on passe dessous accroupi. Réveillé, il tourne en vol, pique sur sa proie
  (cercle au sol), puis se bat à terre : claquement d'ailes, cri qui aveugle. Un piqué raté le laisse sonné.
- **La Pleureuse** : prêtresse flottante à quatre bras. Sanglot qui attire, larmes de sang, et un rituel qui soigne les siens et appelle des
  Rampants : assez de dégâts pendant ce temps le brisent.
- **Boss : le Premier-Né** (850 PV) : griffes, écrasement, bond, ruée, flot de sang, lames de sang, appel des Rampants. À mi-vie, il
  s'arrache le pieu du cœur et ses ailes s'ouvrent. Il laisse toujours ce **pieu** : une arme qui rend de la vie et transperce les
  morts-vivants et les vampires.

## Un deuxième « Yéti », à un œil et une corne (22 décembre)

- Les aventuriers l'appellent Yéti comme l'autre, mais c'est une créature différente : debout, 4,5 blocs de haut (6 avec la corne), long poil
  sombre, un seul œil, une corne, des mains immenses. Quatre pelages : brun (le plus courant), nuit, cendre, roux.
- Rare et toujours seul, au **Mont Blizzard**, de jour comme de nuit. Il **observe le joueur de loin** et change de poste autour de lui.
  Il attaque à moins de 9 blocs (5 si on marche accroupi) ou si on le frappe ; il hurle d'abord. Il abandonne à 48 blocs.
- 160 PV. Coups de griffes à gauche et à droite, et **saisie** : il soulève sa proie et la jette (s'accroupir pour se dégager).
- Butin : fourrure de yéti, givrelithe, os, et les flèches plantées dans son dos. Œuf d'apparition dans l'onglet Créatures.
- Modèle : `outils/epique/yeti_corne.py`, planche : `outils/epique/voir_yeti.py`. Code : `nord/YetiCorneEntity.java`.

## Le peuple d'Égypte (22 décembre)

Six créatures nouvelles dans le Désert de braises blanches et les Dunes sans fin (dimension du mod). Deux camps se font la guerre :

- **Les vivants** (hommes-serpents) préviennent avant d'attaquer. **Garde naja** : khépesh, bouclier de face, morsure venimeuse.
  **Prêtresse du Soleil** : boules de feu, soigne les siens. Le serpent à sonnette est leur allié.
- **Les morts** attaquent à vue et craignent le feu. **Soldat momie** en troupe, **Gardien du Tombeau** derrière son sarcophage
  (le contourner, ou frapper pendant ses attaques), **Hiérophante des Âmes** (rare) : traits d'âme, appel des soldats, nova.
- **Sphinx-scorpion**, boss très rare du Désert de braises blanches (8 blocs) : pinces, dard, onde de sable à sauter, rayon d'âme.
- Œufs d'apparition dans l'onglet « Peuple d'Égypte », chapitre dans le guide, butin pour chacun.

## Cactus vivants et plantes carnivores (22 décembre)

Sept nouvelles créatures, seulement dans la dimension du mod. Œufs dans l'onglet des créatures, chapitre « Plantes vivantes » dans le guide.

- **Cactus** (Dunes sans fin, Terres de Sécheresse, Désert de Braises Blanches) : paisibles, ils chassent zombies et squelettes. En frapper un
  fait réagir tous les autres. Une fiole ou un seau d'eau : ils font un cadeau (toutes les 5 minutes).
  - **Guerrier** : coup de lance. **Chamane** : soigne les siens et fait sortir des épines du sol (le sol tremble avant).
  - **Colosse saguaro** : 180 points de vie, son bras s'abat devant lui.
- **Plantes carnivores** (Lac de la Désolation, Sanctuaire Verdoyant), enracinées :
  - **Dionée à trois gueules** : elle mord ce qui approche à moins de 5 blocs.
  - **Népenthès-gouffre** : ses vrilles tirent la proie, il l'avale et la digère. Le frapper de l'intérieur le force à recracher.
  - **Rossolis** : ses gouttes collent, elle s'enroule ; les flèches y restent prises.
  - **Rafflésia-leurre** : son fruit attire les animaux, ses pétales se referment sur qui marche dessus.
  - De la viande les calme deux minutes. Le feu et la hache leur font plus mal.

## Le peuple des grenouilles (22 décembre)

Peuple frère des lézards : eux ont le soleil, l'or et les plumes ; ici la lune, la nacre et les plantes d'eau. Surtout au Lac de la Désolation,
un peu aux Lacs de cratère volcanique (dimension du mod seulement). Ils préviennent avant d'attaquer, s'entraident, nagent vite et bondissent.
Lézards et grenouilles sont en paix et s'entraident : frapper l'un fait accourir les deux peuples, et leurs soins et cris profitent aux deux ; l'hydre épargne les deux. Trois robes par rang, nouvel onglet créatif, pages dans le guide.

- **Saute-Joncs** : harpon à corde qui attrape et tire vers lui, grands bonds.
- **Lame-Venin** : saute par-dessus toi et frappe dans le dos, deux serpes empoisonnées.
- **Chevalier-Libellule** : longue lance, bouclier de nacre, deux fois sur trois sur une libellule. Il plane.
- **Rempart** (crapaud) : protégé devant (bouclier) et derrière (coquille). On le frappe de côté, ou juste après son coup d'ancre.
- **Chamane des Brumes** (crapaud) : nuage qui empoisonne et ralentit ; il soigne les siens.
- **Reine-Lune** : le chef. Trident, pluie de rayons de lune (un cercle prévient au sol), cri qui protège les siens, garde appelée à la moitié de sa vie.
- **Libellule des Brumes** : monture volante, quatre robes. Viande, puis selle, puis coffre (harnais de guerre). Espace pour monter, Ctrl pour
  descendre, surplace quand on ne touche à rien. En combat elle plonge, mord et repart.
- Leurs coups de près partent après un petit élan : on peut reculer à temps.

## Gobelins, hobgobelins et Forêt des Spores (22 décembre)

- **Nouveau biome, la Forêt des Spores** (dimension du mod) : sol de mycélium, champignons géants jusqu'à 18 blocs, certains
  luisants, spores dans l'air. Dans un monde déjà joué, elle apparaît dans les zones pas encore visitées.
- **Le clan de la Main Rouge** : larbin (lâche seul, voleur), rôdeur (archer), égorgeur (bond et poison), chamane (boule verte qu'on
  esquive, soins), légionnaire hobgobelin (mur de boucliers), broyeur (marteau qui brise la garde), chef de guerre (cri qui enrage le clan).
- **Camps** : palissade, tentes, tour de guet, cage, et une tanière au trésor sous un tertre. Un camp sur quatre est royal.
- **Boss : le Roi des gobelins** (380 PV) : hachoir, balayage, bond et séisme à sauter, larbins en renfort.
- **Oreille de gobelin** : preuve de chasse pour trois nouvelles affiches de la guilde (rangs E, D et B).
- Un chapitre du guide et un onglet créatif. Un objet volé est toujours rendu à la mort du larbin ; `mobGriefing` coupe le vol.

## Le clan des Piquants (22 décembre)
Les cactus vivants forment maintenant un petit clan.
- **Amitié** : elle monte avec l'eau offerte et les quêtes, elle baisse si on les frappe. Un ami est défendu contre les monstres, un ennemi est attaqué à vue.
- **Troc** : clic droit sur le chamane, un objet contre un autre, sans monnaie. Certains échanges sont réservés aux amis.
- **Quêtes** : cinq quêtes qui se suivent (guerrier, chamane, colosse) et deux quêtes quotidiennes. Accroupi + clic droit pour parler.
- **Objets** : la fleur de saguaro (se mange et soigne) et la lance de piquant (ralentit la cible, se répare au cactus).
- Un cactus posé avec un œuf ou une structure reste à moins de 20 blocs de cet endroit, pour peupler un futur village.
- Guide : nouveau chapitre « Clan des Piquants » dans « Les peuples ».

## Griffon, loup-garou, minotaure et coffre qui mord (22 décembre)

Quatre créatures de légende, œufs d'apparition dans l'onglet Créatures, chacune avec quatre robes dont une rare.

- **Griffon** : monture volante. Rare au Sanctuaire verdoyant, au Mont Blizzard et au royaume du Dieu Dragon. Il s'apprivoise avec du lapin
  ou de la viande crue, se selle et obéit au Bâton du Dompteur comme les dragons. Bec au sol, serres en vol, cri qui repousse et
  affaiblit (clic droit ou R), bourrasque d'ailes (V).
- **Loup-garou** : de jour, un bûcheron solitaire (Sanctuaire verdoyant, forêt des pétales, Valse macabre) qui parle par énigmes. Les nuits de
  pleine lune il se transforme : course à quatre pattes, bonds, trois coups de griffes de suite, hurlement. L'argent et l'or lui font
  le double de dégâts. Il redevient homme au matin. Une pomme d'or donnée au bûcheron le guérit pour toujours.
- **Minotaure** : hache qui s'abat ou qui balaie, et charge annoncée (il gratte le sol). S'il percute un mur, il est assommé 3 secondes.
- **Mimique** : un vrai faux coffre, dur et aligné sur les blocs. Elle épie quand on lui tourne le dos ; elle se réveille si on l'ouvre, si
  on la frappe ou si on passe trop près debout. Elle mord, attire avec sa langue, et se referme si la proie s'enfuit.
- Le minotaure et la mimique n'apparaissent pas encore seuls : ils attendent leur donjon.
- Modèles et animations : `outils/fabuleux/` (`fabriquer.py`, planches `voir.py` et `voir_anim.py`). Code : `fabuleux/`.

## Les corbeaux pillards et le Fumecorbeau (22 décembre)

Un peuple de voleurs volants, dans Arcanum Mortem seulement. Œufs dans l'onglet « Corbeaux pillards », nouveau chapitre dans le guide.

- **Raids** : environ un par heure, seulement en surface. Trois à cinq pillards arrivent par le ciel sur leurs corbeaux géants. Après trois
  minutes, ceux qui restent repartent en fumée. La **plume d'augure** (Roi Charognard, parfois Fumecorbeau) en déclenche un tout de suite.
- **Rôdeur** : deux dagues. Il peut voler jusqu'à 16 objets d'une case du sac (ni la barre rapide, ni les objets enchantés), puis il s'enfuit,
  à dos de corbeau s'il en trouve un. Rien n'est perdu : le sac tombe à sa mort ou quand il s'évapore.
- **Harponneur** : il se bat en selle, son harpon tire la victime vers lui.
- **Enfumeuse** : nuage qui aveugle et ralentit, soigne les siens, s'évapore quand on la frappe de près.
- **Roi Charognard** : 170 PV, large coup de faux qui le soigne ; à la moitié de sa vie, il appelle deux harponneurs.
- **Fumecorbeau** : sans cavalier, il attend une minute puis s'efface. Pendant ce temps, s'il n'y a plus de pillard autour, il s'apprivoise à la
  viande (une chance sur six par morceau). Selle, coffre, vol libre. Trois plumages : noir, gris, blanc (très rare).
- Leur biome, la Forêt de Cendre, arrive dans une prochaine version ; en attendant ils viennent par les raids.

## Peuple des feuilles, clan des champignons et Jardin des Géants (22 décembre)

- **Nouveau biome, le Jardin des Géants** (dimension du mod) : marguerites hautes comme des arbres, tulipes et clochettes qui luisent,
  brins d'herbe, trèfles, fraises et pastèques géantes. Dans un monde déjà joué, il apparaît dans les zones pas encore visitées.
- **Le peuple des feuilles**, noble et paisible : garde-lance, duelliste, tireur à la sarbacane, mage de la vie. Ils chassent les
  monstres ; si on en frappe un, tous répondent. Le mage soigne les voyageurs et offre une sève de vie (toutes les 5 minutes).
- **La Reine-Fleur** (une cité sur trois) échange 8 chapeaux moisis contre un pétale royal. Attaquée, c'est un boss (360 PV).
- **Montures** : moineau géant (il vole), scolopendre (rapide, franchit deux blocs), araignée-loup (grimpe aux murs).
  Le **colibri géant**, libre, laisse une plume contre une fleur, du sucre ou du miel.
- **Le clan des champignons** (Forêt des Spores), hostile et ennemi des feuilles et des gobelins : trouffion, piquier, grenadier, brute,
  chamane. **Boss : le Maréchal des Moisissures** (420 PV), dans un bastion sur deux.
- Deux affiches de la guilde (rangs D et B), un chapitre du guide, un onglet créatif. Modèles : `outils/feuilles/`.

## Dragons sauvages beaucoup plus rares (22 décembre)

- Les dragons sauvages (terre, lumière, fleur, Tarasque, nocturne, long, lent, phénix, dragonnet, cocatrix) n'apparaissent plus que dans
  un « repaire » de 64 blocs par zone de 384 blocs, et jamais à moins de 192 blocs d'un autre dragon sauvage.
- Dans un monde déjà joué, ceux qui sont en trop s'en vont quand le joueur est à plus de 48 blocs. Restent : les apprivoisés, ceux qui ont
  un nom, ceux qu'on a commencé à nourrir, et ceux posés avec un œuf à partir de cette version.
- Même règle pour les grands serpents, avec leurs propres repaires.

## Pluie dans la dimension et lags (22 décembre)

- **Pluie** : dans Arcanum Mortem, `/weather clear` et dormir ne faisaient rien, sans le dire. Les deux marchent maintenant, et dormir fait
  aussi vraiment passer la nuit. Même correction pour la pierre runique de beau temps et la Danse de la Pluie.
- **Affichage** : 94 fichiers de créatures les faisaient dessiner et animer même derrière le joueur. Elles ne le sont plus que dans le champ de vision.
- **Apparitions sans limite** : les créatures qui ne disparaissent jamais (dragons, Reine tortue, T-Rex squelettique…) n'étaient pas comptées
  par Minecraft, qui en rajoutait toujours. Une nouvelle n'apparaît seule que s'il n'y en a pas déjà une de son espèce à 128 blocs.

## Colibri géant et araignée-loup (retour de test du 22 décembre)
- **Colibri géant** : une seule fleur, un sucre ou un miel suffit pour l'apprivoiser. Il ne disparaît plus, suit son maître en volant et
  donne une plume tout de suite, puis environ une friandise sur trois. L'attente de 10 minutes est supprimée.
- **Araignée-loup** : plus aucun dégât de chute, ni pour elle ni pour son cavalier.

## Dragons, chouette et serpents (retour de test du 22 décembre)
- **Sombrevol** entièrement refait : vraie chauve-souris géante, ailes repliées qui posent leurs poignets au sol, selle ajustée, nouvelles
  animations. Cinq pelages. Il pousse un cri strident au lieu d'un grondement de dragon.
- **Chuchoteur des ombres** : hululements de chouette (sons nouveaux), pouvoir en anneaux de son et plumes au lieu d'un souffle de dragon ;
  petite selle sur le dos, la chouette se penche quand on la monte.
- **Dragon fleur** : feuilles une fois et demie plus grandes, il vole vraiment, lentement.
- **Dragon de terre** : si son cavalier avance une pioche en main, il creuse un tunnel à sa taille (regarder en bas ou en haut pour descendre
  ou monter). Il avale la roche, les minerais vont au cavalier avec les enchantements de la pioche, qui s'use un peu.
- **Petit dragon lent** : ses petites ailes battent très vite en l'air, sans effet ; il se penche moins sur les marches.
- **Tous les dragons et serpents** : mouvements plus fluides (ils ralentissaient à chaque étape de l'animation).
- **Grands serpents** : zone touchable à la taille du modèle. Un sauvage vaincu laisse un œuf ; le petit grandit (20 minutes, moins avec de
  la viande), suit et défend son maître, attend sur ordre (clic main vide).

## Bêtes du Grand Nord, hippo, loups et œufs (retour de test du 22 décembre)
- **Pingouin** : il nage enfin sur le ventre, bec en avant (l'animation basculait à l'envers ; corrigé aussi pour l'attaque et le repas, et
  pour le bébé). Il plonge vraiment pour pêcher et mange sa prise. Avant, la balade passait toujours avant la chasse.
  Nourri de poisson, il adopte le joueur : toutes les 3 à 6 minutes, il lui rapporte dans son bec un poisson, un caillou ou un trésor de
  la mer (`loot_tables/gameplay/cadeau_pinguin.json`).
- **Hippo des sables** : il vire lentement et s'arrête face à sa proie, au lieu de tourner dans tous les sens.
- **Loup à corne** : une condition inversée n'attaquait les joueurs que s'il était apprivoisé, et se promener passait avant se battre.
  Sauvage, il attaque à vue ; un poisson tendu le calme. Les loups appelés par Fenrir se battent à ses côtés, ceux des environs accourent.
- **Kobolds** : une monture sur trois (hors harnais de guerre) est un loup à corne.
- **Œuf de la Matriarche et cœurs de golem** : le message dit clairement que la nourriture ne sert qu'après la naissance, et dans combien de temps.
- **Peuple serpent** et grand serpent à sonnette : vrai bruit de sonnette de crotale (`outils/egypte/sonnette_son.py`).

## Retours sur les Piquants (22 décembre)
- **Se faire pardonner** : un cactus en colère accepte enfin l'eau. Chaque fiole rend 2 points d'amitié et chaque seau 5, sans attente ; une fois pardonné, tous les cactus autour se calment.
- **Plus solides** : colosse 400 PV (avant 180), guerrier 80 (34), chamane 90 (40), avec plus d'armure et de dégâts. Les cactus déjà nés en profitent aussi.
- **Épines** : 40 % d'un coup au corps à corps revient à l'attaquant, à travers son armure. Les flèches ne craignent rien.
- **Cadeau** : toutes les 3 minutes pour chaque cactus ; s'il n'a plus soif, il te laisse ton eau et dit quand revenir.
- **Colosse saguaro** plus fréquent, y compris dans les terres déjà explorées (jamais deux à moins de 80 blocs).

## Puissance des boss et ordre du voyage (retour de test du 22 décembre)
- **Cinq étapes** : tortues, Valse Macabre, neiges, déserts, légendes. L'ordre se change en échangeant deux lignes de `equilibre/Etape.java` ;
  tous les chiffres sont dans `equilibre/Puissance.java`.
- **Vie** : Fenrir 650 → 1600, Grand Yéti 600 → 1500, Jarl 400 → 1500, Taureau céleste 700 → 1900, Golem 800 → 1500, Sphinx-scorpion 550 → 2200,
  Matriarche 550 → 1300, Basilic 260 → 1600, Kraken 900 → 2600, Minotaure 260 → 1300, loup-garou 130 → 420, momies environ × 2,5. Minecraft
  s'arrête à 1024 : au-delà, la créature encaisse mieux, et le compteur de vie d'un autre mod montre l'ancien chiffre.
- **Coups** : morsures et attaques spéciales montent aussi, et une part passe toujours à travers l'armure, plus grande si l'armure est d'une
  étape ancienne. Les compagnons ne prennent que la moitié de la hausse. Squelettes et vampires servent de référence : leur vie et leurs
  dégâts de base ne changent pas.
- **Légendes** : dragons et serpents sauvages 3 à 7 fois plus solides (phénix : un peu). Apprivoisés, ils gardent leurs valeurs.
- **Équipement** : armure de givrelithe 18 → 27 d'armure, épée 11 → 18 de dégâts, hache 5 → 18. L'armure d'oricron a enfin une recette.
- **Butin** : un boss vaincu donne aussi le matériau de l'étape suivante (givrelithe, puis oricron).
- **Barre de boss** : visible seulement si on a frappé le boss, elle s'efface après 30 secondes sans combat. L'annonce attend aussi le combat.
- **Musiques** : seuls les anciens boss gardent la leur (Mage sans musique, Chevalier maudit, Géant, T-Rex, Dragon, Reine, Empereur, Grand Yéti,
  Papillon géant). Les autres n'en ont plus.
- **Masque de clairvoyance** (3 or, 2 vitres, 1 œil de l'Ender) : ni cécité ni nausée. À l'établi avec un casque, il lui donne ce pouvoir.
- **Premier voyage** : le portail mène au Sanctuaire des tortues, à environ 140 blocs d'une grande Valse Macabre.

## Crashs pendant la création du terrain (22 décembre)
- **Pics du lagon des sirènes** : quand le sommet d'un pic tombait juste au niveau du fond, le calcul donnait un pic infini et le jeu
  plantait. Un pic fait maintenant toujours au moins 3 blocs de haut.
- **Plantes carnivores et Colosse saguaro** : en cherchant un sol plat, ils regardaient parfois le morceau de terrain voisin, pas encore
  créé, et le jeu plantait. Ils ne regardent plus que le leur.
- **Nouvel essai automatique** « terrain » : un vrai serveur crée du terrain dans tous les biomes de la dimension.

## Aetheria : retours du 22 décembre

- **Entité invisible qui pousse** : c'était bien elle, repliée pendant que tu étais sur une monture. Repliée, elle ne
  pousse plus personne, et elle revient même si tu descends dans l'eau ou en vol (2 secondes au plus).
- **Une tâche passe avant les monstres** : avec une tâche (bois, mine, coffre à remplir) ou un chantier en cours, elle
  ne part plus attaquer les monstres qui passent. Elle ne lâche son travail que pour ce qui l'attaque, ce qui t'attaque,
  un monstre à moins de 4 blocs, ou une cible que tu lui montres au Ligavox.
- **Sa réserve** : la première ligne de son sac (9 cases) est à elle. Outils, torches, blocs que tu y mets ne sont
  jamais rendus ni rangés au coffre ; elle s'en sert (le meilleur outil est pris d'office).
- **Minerais** : elle ne les signale plus qu'en grotte ou en mine (jamais à la surface), et seulement à 6 blocs autour d'elle.

## Loup à corne, Abominotouffe, mini yétis (retour de test du 23 décembre)
- **Loup à corne apprivoisé** : chaque clic droit, même le poisson qui l'apprivoisait, le couchait ou le relevait sans le dire ; couché, il ne
  faisait plus rien. Il suit maintenant son maître, le défend, attaque sa cible et les monstres qui le visent. 80 PV, 10 de dégâts, soigné
  par la viande et le poisson, et il guérit seul. Clic droit : couché ou debout, avec un message.
- **Abominotouffe** : vrai animal d'élevage. La fleur de givre l'apprivoise ; donnée à deux adultes, un petit naît, déjà au joueur. Six
  fleurs font grandir le petit. L'adulte se monte à main vide, saute haut et amortit les chutes. Tondu ou non, il garde son maître et son nom.
- **Mini yétis** : agressifs de base.

## Nouveau Yack de givre (23 décembre)
- **Nouveau modèle** à la place de l'ancien yack, d'après l'image du propriétaire : énorme bosse d'épaules, tête basse de grand félin à sabres,
  deux longues cornes de givre, griffes de givre, queue aussi longue que le corps. Version tondue et petit compris.
- **Il bluffe** : si un joueur approche debout, il se dresse, montre les crocs et rugit, puis s'enfuit si on ne recule pas. Il ne mord jamais.
  Accroupi, ou avec une fleur de givre, du blé ou une cisaille en main, on l'approche sans l'inquiéter. Les bêtes qui le chassent renoncent quand il rugit.
- La tonte, la repousse et l'élevage n'ont pas changé. Les petits des grandes bêtes du Nord sont enfin dessinés plus petits que les adultes.

## Menu créatif rangé (23 décembre)

- **20 onglets au lieu de 30**, sur deux pages pleines après celle de Minecraft.
- **Page 1, les objets** : Aventure et guilde, Blocs de construction, Décoration et rangement, Plantes et agriculture, Cuisine (avec boissons
  et remèdes), Minerais et matériaux, Armes et armures, Magie (avec glyphes et runes), Nécromancie, Pierres magiques et Aetheria.
- **Page 2, les peuples et les créatures** : Forêt, Eaux, Désert, Grand Nord, Royaumes et clans, Vampires, Squelettes et chevaliers, Dragons et
  serpents, Créatures sauvages, et **Tous les boss** (une copie de leurs œufs, dans l'ordre du voyage, pour les tester vite).
- Dans chaque onglet, les objets sont **triés par famille**. Les objets du mod perdus dans les onglets de Minecraft (sushis, pancartes,
  guide) ont rejoint les nôtres.
- Le guide n'est plus répété dans tous les onglets : il est le premier objet de « Aventure et guilde ».

## Lézards, pandas, gobelins, libellule, nécromancie (retours du 22 décembre)

- **Lézards** : environ 3 à 4 fois plus solides et 2 à 3 fois plus forts, au niveau des déserts comme leur hydre. Jaguar 34 → 130 PV
  et 7 → 17 de dégâts, Gardien 80 → 300 et 12 → 24, Empereur 130 → 480 et 12 → 25, montures sauvages comprises.
- **Grenouilles** : au même niveau que les lézards, leur peuple frère. Lame 34 → 120 PV et 6 → 16 de dégâts, Rempart 120 → 340 et 13 → 24,
  Reine 140 → 480 et 12 → 25, libellule sauvage comprise.
- **Pandas** : au niveau des neiges. Sentinelle 48 → 130 PV et 8 → 17 de dégâts, Lutteur 100 → 260 et 10 → 20, Général 130 → 480 et
  12 → 24, tigres sauvages compris. Ils n'attaquent toujours pas les premiers.
- Pour ces trois peuples, une part des coups traverse l'armure. Ceux déjà nés en profitent. Apprivoisées, leurs montures gardent leurs valeurs.
  Les chiffres sont dans `equilibre/Puissance.java`.
- **Gobelins contre champignons** : la garnison d'un camp garde son poste et les champignons ne la chassent plus. Dehors, les bandes se
  battent encore, mais un champignon blesse trois fois moins un gobelin, et son clan n'accourt plus pour un simple duel.
- **Libellule des Brumes** : 17 → 24 blocs par seconde, puis 34 en ligne droite. Elle tourne, freine, monte et descend plus vite.
- **Bâton de nécromancien** : le cadre de mana montre la touche des ordres de groupe (G, ou celle que tu as choisie).

## Fennecs : la chasse et le marchand (23 décembre)

- **Trappeurs** : leurs coups ne blessaient pas les bêtes sauvages du désert (le jeu les croyait du même camp), donc aucun
  lézard, gerboise, scorpion ou scarabée n'arrivait en cage. Ils les affaiblissent et les capturent maintenant pour de bon.
- **Yacks** : ils font partie des proies et se vendent chez le marchand. Pisteurs et éclaireurs signalent aussi le bétail.
- **La relève du marchand** : s'il meurt, le fennec le plus proche (64 blocs) devient marchand et garde ses bêtes et ses prix.
  S'il ne reste personne, ses bêtes tombent au sol dans leurs cages, pendant un jour de jeu.
- **Clan déjà sans marchand** : dès qu'un trappeur a une bête à vendre, un autre fennec du clan devient marchand.
## Vampires (lot 4) : la nouvelle cour d'Arkhangrad, à comparer
Les 9 nobles existent maintenant en **deux versions**, pour que tu puisses comparer en jeu. L'ancienne ne change pas.
La nouvelle a ses œufs juste après les anciens dans l'onglet « Vampires », avec « (nouvelle version) » dans le nom.
- **Plus grands**, à la taille des seigneurs vampires : 2,3 à 2,6 blocs, et Sanguina 3 blocs.
- **Robes et capes refaites** : velours, brocart, capes doublées avec un galon, dentelle, hauts cols. Couleurs de la cour :
  argent, blanc, violet et cramoisi, des gants au lieu de griffes, et le croissant d'argent comme emblème.
- L'ombrelle de Lilispera est plus grande que sur la planche : une vraie ombrelle au-dessus de sa tête.
- **Nouveaux pouvoirs** :
  - Sanguina, *Décret royal* : les ennemis à 8 blocs sont ralentis et affaiblis, la cour prend Force et Régénération, et deux gardes
    de la Légion des Ombres arrivent (squelettes en cotte de mailles, 30 secondes, ils ne laissent rien tomber).
  - Maximilien, *Protocole* : il se met en garde (Résistance III) et donne un bouclier d'Absorption à toute la cour.
  - Vermilia, *Grimoire* : une salve d'ombre violette (7 dégâts), puis un cercle runique qui cloue la cible sur place.
  - Lyssandra, *Rituel* : ses lames frappent la cible (7) et ceux autour (4), et le sang versé soigne la cour.
  - Mordred, *Dette de sang* : la cible perd ses effets positifs, il prend un bouclier, et ses coups de canne soignent davantage.
  - Ravena, *Nuée* : les chauves-souris aveuglent et mordent, puis elle reparaît dans le dos de sa cible.
  - Lilispera, *Charme* : tous les monstres à 10 blocs oublient le combat ; son ombrelle arrête 7 flèches sur 10.
  - Vladislav et Varlock gardent leurs pouvoirs, mais frappent plus fort et ont plus de vie.

## Lags dans la neige (23 décembre)

- **Dessin des créatures allégé** : leurs parties lumineuses faisaient redessiner toute la bête une deuxième fois. Seuls les morceaux qui
  brillent le sont maintenant, et de loin les détails trop petits pour se voir sont sautés. Vaut pour toutes les créatures GeckoLib du mod.
- **Moins d'hostiles à la fois** dans Arcanum Mortem : 45 autour du joueur au lieu de 70, et 12 au plus de la même espèce (il y avait plus de
  40 pingouins d'un coup dans la neige).
- Loups à corne, vautours et Apz sauvages disparaissent quand on est loin, comme les autres. Ceux du joueur restent.

## Menu créatif : retour au classement par biome et par peuple (23 décembre)

- **Un onglet par biome, avec tout ce qui en vient** : créatures, blocs, plantes, repas, armes et armures ensemble.
- **Page 1, dans l'ordre du voyage** : Tortues, Valse Macabre et nécromancie, Désert, Grand Nord, Rats, Marais et océan, Jardin des Géants et
  Spores, Elfes, Nains, Orient.
- **Page 2** : Peuples sans biome (félins, grues, flamboyants, porcins, corbeaux), Vampires, Dragons, Créatures et chevaliers, Tous les boss,
  puis ce qui est commun à tout le mod : Aventure et coffres, Agriculture, Cuisine, Minerais, Magie.

## Confort : pierre tombale, tri des coffres, portes doubles (24 décembre)

- **Pierre tombale** : à la mort, une tombe se dresse sur place et garde les objets et l'expérience, sans limite de temps. Le nom, les
  coordonnées et le jour sont gravés dessus. Au retour, le chat donne les coordonnées, le monde, la distance et la direction ; la
  commande `/tombe` les redonne pour toutes les tombes encore debout.
  - Clic droit sur sa tombe : chaque objet revient à sa place dans l'inventaire, armure comprise, puis la tombe s'efface. Ce qui ne tient
    pas reste dedans. Seul son propriétaire peut l'ouvrir, et rien ne la casse en survie.
  - Mort dans le vide ou dans la lave : la tombe va au dernier endroit où l'on a posé le pied. Dans l'eau ou en l'air, elle descend au sol.
- **Bouton « Trier »** dans tous les coffres : coffres simples et doubles, tonneaux, coffre de l'Ender, boîtes de Shulker, wagonnets,
  carrosses, coffre squelettique et sac du compagnon (dont la réserve reste à part), en plus des coffres du mod qui l'avaient déjà.
- **Portes doubles** : ouvrir ou fermer un battant à la main fait suivre l'autre, pour toutes les portes en bois. Les portes en fer et
  la redstone ne changent pas.

## Minerais réservés à la dimension, portail au cuivre (24 décembre)

- **Les minerais du mod quittent l'Overworld** : sang de terre, étain, argent, mithril et tous les autres ne se trouvent plus que dans
  Arcanum Mortem, dans les mêmes quantités. Ambrefeu et soufre restent au Nether, aetherium dans l'End.
- **Le cuivre reste aussi dans l'Overworld** : il faut en trouver avant d'entrer dans la dimension.
- **Portail** : le cadre de 6 blocs d'ortie ne change pas, il s'ouvre avec un clic droit du **lingot de cuivre** (avant : sang de terre).
  Les portails déjà ouverts marchent toujours.
- **Cristal d'ombre** : seulement en minant dans la dimension, et environ 3 fois plus rare (1 pierre sur 400 au lieu de 120). Les cristaux
  de nuée, de roche-mère et d'aube ne sortent plus non plus de la roche de l'Overworld. Les coffres et les créatures en donnent toujours.
- Les morceaux de monde déjà visités gardent leurs minerais.

## Vérification de tous les crafts (24 décembre)

- **Bloc d'ortie** : 4 fibres au lieu de 9, et l'ortie sauvage donne maintenant 1 ou 2 feuilles en plus de la graine (avant, seulement la
  graine : il fallait des heures de culture). 3 feuilles = 3 fibres, sans changement.
- **Bois du mod** : les planches, dalles, barrières et bûches de cerisier, de cocotier et de bois mort noir n'étaient pas reconnues comme du
  bois. Elles marchent maintenant partout où un craft demande du bois (moule à fromage, baratte, étagère, tiroirs, coffres, outils, bâtons...).
  Les anciennes recettes en double (outils et coffre en cocotier) sont donc retirées : celles de Minecraft suffisent.
- **Livre de recettes** de l'établi (le petit livre vert) : tous les crafts du mod y sont, dès la connexion. Avant, aucun n'y était.
- **Craft perdu retrouvé** : pousse de palmier (noix de coco ouverte + pousse de chêne). **Nouveau** : pousse du grand cerisier (feuilles de
  cerisier prises aux cisailles + pousse de chêne).
- **Crème** : elle sert enfin. Morilles à la crème (crème au lieu du lait), coupe de glace et religieuse (crème ou lait), beurre (1 crème).
  Pizza et croque-monsieur acceptent un fromage à la place du lait.
- **Crafts qui se gênaient** (un seul des deux marchait) : dalle de neige (3 blocs de neige, un au-dessus de l'autre), pierre de Sombreos
  compacte (4 pierres de Sombreos), sucre (2 betteraves sucrières donnent 4 sucres ; 1 seule donne des graines).
- **Dalle de Sombreos** : 6 par craft au lieu de 1. **Roue et lanterne en bois** : toutes les bûches, pas seulement le chêne.
- **Ancien alambic** : il accepte les mêmes sources de chaleur que les autres machines (feu, feu de camp allumé, lave, magma, four allumé).
  Le guide montrait la mauvaise recette du saké (c'est du riz, pas la graine).
- **Camembert** : le raccourci de l'établi (2 seaux de lait + champignon) est retiré. Il se fait comme les autres fromages : fromage frais +
  moisissure blanche, puis 3 jours en cave sur l'étagère d'affinage.
- Nouvel outil : `python3 outils/verifier_crafts.py` contrôle toutes les recettes d'un coup.

## Bestiaire à découvrir, livre de la guilde et guide allégé (24 décembre)

- **Bestiaire** (livre + cuir + plume) : 290 fiches, rangées en peuples, bêtes, morts et légendes. Au début, chaque créature n'est qu'une
  ombre « ? ? ? » avec l'endroit où la chercher. Regarde-la d'assez près, parle-lui ou affronte-la : sa fiche se remplit (portrait, vie,
  attaque, armure, points faibles, nourriture, butin) et une annonce s'affiche en haut à droite.
- La découverte marche **même sans le livre sur soi**, se garde après la mort, et chaque joueur a la sienne. La fiche compte aussi tes victoires
  (celles de tes bêtes apprivoisées comptent pour toi).
- Les créatures déguisées (mimique, hippo des sables, cadeau piégé) ne se dévoilent qu'une fois le piège déclenché.
- Environ 100 créatures n'avaient aucune page : fennecs, kobolds, nains, elfes, félins, grues, flamboyants, porcins, dragons, serpents...
  Les peuples qui n'apparaissent pas encore tout seuls restent cachés, et ne comptent pas dans le total, tant que tu n'en as pas croisé un.
- **Livre de la guilde** (livre + papier + lingot de cuivre) : la Grande Guilde, ses quêtes, ses rangs, ta cité.
- **Guide de Lemope allégé** : plus de fiches de créatures ni de recettes de cuisine en double. Nouveau chapitre « Les livres à fabriquer »,
  qui recommande les autres livres, et « Les peuples du monde », qui dit en quelques pages qui vit où. Les coffres et tiroirs ont leur chapitre.
- Pour les essais : `/bestiaire tout` remplit tout, `/bestiaire vider` recommence à zéro.

## Guide des crafts intégré (24 décembre)

- **Touche K** : un guide qui montre tous les objets, avec une recherche et des rayons (un par onglet du menu créatif, les machines, et
  « Faisable avec mon sac »). Il s'ouvre aussi avec le petit bouton de l'inventaire, de l'établi et des machines du mod.
- **Sur un objet survolé** dans un inventaire : **R** montre comment l'obtenir, **U** à quoi il sert.
- « Obtenir » : crafts, fours, toutes les machines du mod, cultures, croisements, marchands, butins (avec la chance), coffres, quêtes, et un
  conseil pour ce qui ne se fabrique pas. « Utiliser » : tous les crafts où il entre.
- **Bouton « Placer »** : depuis l'établi ou l'inventaire, il range les ingrédients dans la grille.
- Un mode d'emploi en images pour chaque machine, et 8 petits tutos (portail, fromage, bière, potion, abeilles, runes...).

## Veilleuse de cuivre : une cave sans monstres (24 décembre)

- **Nouveau bloc, la veilleuse de cuivre** : une lanterne de cuivre entourée de 4 feuilles d'ortie. Aucun monstre n'apparaît tout seul à
  16 blocs autour (dessus et dessous compris). Se pose ou se suspend ; pour une grande cave, en mettre plusieurs.
- **Faible lumière (5)** : les champignons (12 au plus) et le fromage (7 au plus) s'y plaisent.
- Les cages à monstres marchent toujours, et un monstre né plus loin peut entrer à pied : garder une porte.
- La pierre runique de garde (24 blocs) suit la même règle qu'avant. En solo, ses zones ne restent plus en mémoire en changeant de monde.
- **Guide de cuisine** : page « Une cave sans monstres », et la lumière exacte pour affiner le fromage (7 ou moins, sinon deux fois plus lent).

## Épée et outils de givrelithe (24 décembre)

- **Épée, hache, pioche, pelle et houe de givrelithe** : nouveaux modèles en acier sombre, argent et glace, avec une lueur qui se voit la nuit.
  Dégâts, solidité, pouvoirs et recettes ne changent pas.
- Elles ont enfin un nom français (« Épée de givrelithe » au lieu de « Givrelithethinks Sword »).
- Les anciens modèles restent dans le mod pour comparer : `/give @p lemopemodv2:givrelithethinks_sword{CustomModelData:1}`.
- **Minerai et cristal de givrelithe** redessinés : des prismes de glace pris dans la pierre, et un prisme taillé avec la veine lumineuse de l'épée.

## Étain dans l'Overworld et refonte du bronze (24 décembre)

- **L'étain revient dans l'Overworld**, à côté du cuivre, et reste dans la dimension. Le bronze se fait donc de nouveau avant le portail.
- **Refonte** : un outil, une arme ou une pièce d'armure en bronze, même usé, donne 1 **pépite de bronze** au four ou au haut fourneau
  (comme le fer de Minecraft). 9 pépites = 1 lingot. L'armure de dame de cuivre rend 1 lingot de cuivre.

## Tortues : villages vivants, nouvelles quêtes et lotus (25 décembre)

- **Plus de blocage** : quand un habitant d'un village tortue meurt, un autre arrive (un toutes les 5 minutes environ, la Reine d'abord), aussi dans
  les mondes déjà commencés. Une quête de tortue n'est plus perdue si son donneur meurt : une autre tortue du même métier la termine.
- **La Reine** ne peut plus être achevée par un monstre, seulement par un joueur. Les tortues se soignent seules hors combat.
- **Les tortues rentrent chez elles** : elles ne partent plus se promener dans la Valse Macabre.
- **Trois nouveaux habitants** : la jardinière, la chamane et la bergère.
- **21 nouvelles quêtes**, dont 12 qui reviennent. Les dialogues parlent de la plaine en fleurs, plus de plage. La Reine demande des Tribulons au lieu
  des Glacies ; les Glacies ne viennent que bien plus tard, après la Valse Macabre.
- **Dague des tortues** : les sacrifices sont gardés après la mort. À 100, elle devient toujours La Reine des Os.
- **Fleurs** : la poudre d'os fait pousser une fleur identique à côté ; sur l'herbe du Sanctuaire, des fleurs au hasard. Le lotus s'étend seul près de l'eau.
- **Lotus** : nouveau modèle en 3D et nouvelle icône. Il coûte 25 pièces chez la Reine (4 avant). **Salade** acceptée en offrande (2 points).
- **Dromaxe** apprivoisé et sellé chez la Reine : 6 pièces de la Reine, rang Gardien.

## Monstres, raids et boss : retour de la grande partie en survie (25 décembre)

- **Sanctuaire Verdoyant (tortues)** : plus de trolls, de griffons, de bûcheron, de serpents à plumes, de grandes plantes carnivores, ni d'autres
  dragons que le Dragon Fleur, qui n'attaque que si on le frappe.
- **Valse Macabre** : plus de vampires (ils restent au Lac de la Désolation et à Froidhiver). Les tortues en ont peur : elles n'y entrent plus et
  celles qui s'y trouvent rentrent chez elles (`tortue/PeurValse.java`).
- **Raid des corbeaux** : annoncé 15 secondes avant, avec un décompte. Sous un toit à la fin du décompte, on y échappe. Aucun raid avant d'avoir porté
  une armure meilleure que le fer (la Plume d'augure marche toujours).
- **Reine des papillons** : zone de touche de 2,6 × 2,2 blocs, à la hauteur de son corps (avant 1,5 × 1, sous elle). En fureur, son coup passait de 12 à
  36 : il passe maintenant à 16. Même correction pour les autres boss réglés dans `Puissance.java`.
- **Chompchomp et Arachnobulbe** : portée de 1,5 bloc au lieu de 2.
- **Igrogne** 25 → 140 PV et coup de 9, **Beezdardar** 30 → 110 PV et coup de 8, un peu plus rares.
- **Grand Yéti** 1500 → 1200 PV, coup 26 → 22. **Matriarche** 1300 → 900 PV, coup 22 → 17, venin moins fort.
- **Butins** : Igrogne (croc, cuir, bœuf), Beezdardar (dard, rayon de miel, slime), Reine des papillons (2 ou 3 ailes à chaque fois, os sanctifié à la place
  de la givrelithe, plus de pièces d'armure toutes faites). Squelettes de la Valse et mage : os, os sanctifié, sangtère, pièces de l'Empereur, expérience.
- **Noyaux d'aptitude** : un seul par boss, et une fois sur quatre pour le mage et la Reine des papillons.
- **Armure papillon** (choix du propriétaire) : le vol illimité reste, mais elle ne protège presque plus (10 points au lieu de 18, sans robustesse) et
  l'armure complète retire 3 cœurs. Faite pour explorer et construire, plus pour les boss.
- **Crafts** : l'armure papillon (13 ailes, et pour chaque pièce : croc, dard, fleur de lotus, racine de tige d'or) et l'**Aiguillon de Beezdardar**, une épée qui empoisonne.
  Icônes : `outils/butins_sanctuaire/fabriquer.py`.

## Nécromancie : transmutation, Fleur de la mort, Reine des Os et bâton
- **Sort de transmutation** : il ne faisait rien sur les blocs, sauf accroupi et tout près. Maintenant, sur un bloc, une vague change tout à 2 blocs (300 mana, rendu si rien ne change). Accroupi, il change le bloc visé (40 mana, pris seulement si le bloc change). Nouveaux blocs : planches, escaliers, dalles, barreaux, terre. Le cheval et le loup transmutés t'appartiennent ; les zombies deviennent des squelettes paisibles.
- **Fleur de la mort** : nouveau modèle en volume. Elle noircit toute seule les 8 blocs autour, un toutes les 2 secondes. Une mort à 4 blocs noircit tout d'un coup et laisse du sang de terre 1 fois sur 6 (avant 1 sur 10). Elle a maintenant un craft.
- **Liste des transformations** dans le guide des crafts (touche K) : « Fleur de la mort » et « Sort de transmutation ».
- **Sombreos** : 8 blocs par cendre d'os au lieu d'un ; 8 bois mort noir par os sanctifié, avec toutes les bûches de l'Overworld.
- **Reine des Os** : son clic droit lance une vague de pics d'os qui soigne le joueur.
- **Necro Stone** : clic droit simple (plus besoin de s'accroupir), épargne tes alliés, rend 50 de mana par ennemi.
- **Bâton nécromancien** : nouveau modèle et nouvelle texture.
- **Boss** : un boss attiré à plus de 64 blocs de chez lui se téléportait d'un coup à la fin du combat. Il ne le fait plus si un joueur est à moins de 64 blocs.

## Clé du portail, objets pratiques et lits de la dimension (25 décembre)

- **Clé d'Arcanum** : elle remplace le lingot de cuivre pour ouvrir le portail. 3 blocs de cuivre, 4 lingots d'étain, 1 bloc de fer et 1 bloc d'os.
  Clic droit sur n'importe quel bloc du cadre d'ortie ; un message dit ce qui manque. Elle ne s'use pas. Les portails déjà ouverts restent ouverts.
- **Grappin de remontée** (ortie + cuivre) : sous terre, 3 secondes de clic droit ramènent à l'entrée de la grotte. Un coup reçu la coupe. 24 usages.
- **Poseur de torches** (ortie + cuivre + torche) : en marche dans le sac, il éclaire tout seul sous terre. Il range jusqu'à 512 torches.
- **Lits de laine verdoyante et d'Abominotouffe** : les seuls où dormir en Arcanum Mortem. Les lits ordinaires n'y servent plus à rien.
- **Ancien alambic automatique** : il distille tout seul sur un feu, 10 secondes par objet, avec une barre d'avancement. Plus de bouton. Les
  entonnoirs peuvent le remplir et le vider.
- **Casque de laine verdoyante** : nouveau modèle (bonnet de laine fleurie, oreilles et cornes) au lieu du bloc blanc. Il se répare avec sa laine.
- **Recettes** : selle (5 cuirs, 1 fil, 2 fers), argile (4 terres, 4 sables, 1 seau d'eau rendu = 4 blocs), bloc d'argile en 4 boules.
- **Chair putréfiée** : au four, elle donne de la peau de lapin (4 = 1 cuir). Au séchoir, elle donnait déjà du cuir : c'est maintenant écrit.

## Confort, suite : boussole de la tombe, recherche et tri, aliments mieux rangés (25 décembre)

- **Boussole de la tombe** : une flèche, la distance et la hauteur mènent à la tombe la plus récente, tant qu'elle n'est pas vidée. Elle se
  déplace ou se cache comme les autres (touche H). `/tombe oublier` l'éteint pour les tombes actuelles.
- **Recherche dans les coffres** : on écrit un nom, tout ce qui ne correspond pas s'assombrit, dans le coffre et dans l'inventaire. Sans
  accents ni majuscules. Pour tous les coffres de Minecraft et du mod.
- **Trier l'inventaire du joueur** : « Trier ↓ » dans les coffres, « Trier » dans l'inventaire. La barre rapide ne bouge pas.
- **Aliments** : tous les rassis d'une même sorte s'empilent ensemble (avant, chaque ancienne date gardait sa pile), et ce qu'on ramasse rejoint
  tout de suite la pile du même moment. « Trier » réunit aussi les piles fraîches si cela libère une case : elles prennent alors la date de la plus
  ancienne (3 jours de moins au pire).

## Crash du maïs (25 décembre)
- Semer du maïs faisait disparaître la graine puis planter le jeu. Pareil pour toutes les grandes plantes : haricot, coton, houblon et vigne. C'est corrigé, et les mondes touchés se rouvrent normalement.

## Agriculture, animaux et ruches (25 décembre)

- **Toutes les graines vont sur le tuteur** : blé, carotte, patate, betterave, salade, menthe, ortie, riz, mandragore, gingembre, chèvrefeuille,
  pissenlit, fleurs de lune et d'étoile, plante du dragon. Elles gagnent des qualités, se croisent et se cueillent au clic droit.
  Une graine de Minecraft semée à plat reste une culture normale.
- **Graines toujours rendues** : une plante mûre du mod rend au moins 1 graine (parfois 2) et sa récolte. Avant, la salade et la menthe pouvaient n'en
  rendre aucune. Une graine du mod ne remplace plus le bloc posé au-dessus de la terre.
- **Temps de pousse remis au même niveau** : environ 14 minutes du semis à la récolte sur terre humide. Avec des qualités : de 15 à 8 minutes ;
  hybrides 19, rares 26. Fleurs de lune et d'étoile : la nuit seulement.
- **Mandragore** : un cri toutes les 5 secondes, de plus en plus fort. Sans protection, dégâts après 10 secondes (jamais mortels). Un casque de cuir ou
  de laine verdoyante protège.
- **Bûche de culture** : elle se couche dans le sens où on la pose. **Fumier** : nouveau craft (2 chairs putréfiées, blé, terre).
- **Animaux** : poules, vaches, moutons, cochons, lapins, chevaux, abeilles et yacks mangent les plantes du mod, les suivent et font des petits avec.
- **Élevage du mouton verdoyant** : salade, menthe, avoine, blé ou pissenlit. Deux adultes nourris font un petit.
- **Pissenlit** : nouveaux dessins (rosette, fleur jaune, boule de graines), graine enfin visible. Le premier stade pousse, et la fleur ne s'arrache plus
  toute seule quand un bloc bouge à côté.
- **Cocotier** : textures nettes, tronc penché sans trou, bien posé au sol. La hache abat l'arbre entier, noix comprises. Poudre d'os sur la pousse.
- **Ruches** : dans 5 blocs, elles font aussi pousser les plantes du mod et les fruits des vergers, et aident les tuteurs croisés.
  Nouveau **pollen de ruche** : clic droit sur une plante à qualités, une qualité peut monter.

## Rappeler les seigneurs des morts (25 décembre)

- **Trois offrandes** (Géant, Reine, Dragon squelette) : clic droit au sol, n'importe où à ciel ouvert, et le boss arrive après 5 secondes. Un seul de
  chaque espèce à 128 blocs. Code : `invocation/Offrandes.java`, icônes : `outils/offrandes/fabriquer.py`.
- **Géant squelette** : son arène a un autel qui demande 9 crânes de cristal, ce que rien n'expliquait, et seul l'Empereur les vendait. Ils se fabriquent
  maintenant (4 sangtère et un crâne de squelette en donnent 3), le mage en laisse un, les chevaliers parfois (15 %), une page du bestiaire montre comment faire, et cliquer un crâne dit
  combien il en manque.
- **Dragon squelette** : il reste plus longtemps au sol (19 s au lieu de 13) et moins en l'air (11 s au lieu de 16). Sa vie et ses coups ne changent pas.

## Givrelithe plus forte (25 décembre)

- **Outils de givrelithe** : solidité 2 800 (la pioche en avait 1 164, la netherite en a 2 031). Ils creusent 2,5 fois plus vite les blocs de
  Minecraft (pierre, fer, obsidienne...). Vitesse normale sur les blocs du mod, et 30 % de moins sur les minerais les plus durs
  (adamantium, oricron). L'épée passe aussi à 2 800.
- **Épée de givrelithe, clic droit** : le pic lancé est remplacé par une fracture. Une ligne de pics de glace jaillit du sol sur 10 blocs, blesse
  et ralentit tous les monstres touchés, puis fond. Recharge de 5 secondes. Les animaux et les tortues paisibles ne sont pas touchés.
- **Armure de givrelithe complète** : le cœur du yéti bat en permanence. Force, Résistance, 3 cœurs de plus, et plus jamais ralenti.
- **Arbres** : quand un arbre tombe, la hache ne s'use que pour les bûches coupées à la main.
- **Lame et lance d'Oricron** : les modèles d'origine reviennent, en attendant de nouveaux dessins.

## De quoi battre le Dragon squelette (25 décembre)

- **Arc d'os** : le Géant le laisse à chaque fois, avec des flèches. Plus fort qu'un arc ordinaire, et +30 % sur une créature en l'air.
- **Talisman contre la flétrissure** : dans le sac, il arrête l'effet (souffle du dragon, crânes du mage...) et s'use, 80 fois.
  Les deux sont dans `invocation/ArmesDesMorts.java`, talisman : `outils/offrandes/talisman.py`.
- **L'Empereur donne un conseil** quand on vient le voir (`invocation/ConseilsEmpereur.java`), dont la charge du dragon contre un mur.
- **Butin** pour les raptors, loups, dromaxes, wylkroms et chars squelettiques ; des flèches sur les squelettes ; des pièces de l'Empereur sur le Géant.
- **Ordre des boss** dans le guide et le bestiaire : Géant, Mage, T-Rex, Reine, Dragon, puis l'Empereur (choix du propriétaire ; le yéti vient après).

## Bestiaire : les secrets se gagnent (25 décembre)

- **Points faibles et butin** : ils ne s'affichent qu'après une première victoire, avec l'annonce « Bestiaire : secrets ! ». Approcher
  la créature remplit toujours le reste : portrait, vie, attaque, armure, et ses attaques à éviter.
- **Alliés, marchands et animaux** : rien n'est caché, leur fiche s'ouvre d'un coup (nourriture, monture, échanges).
- **À plusieurs** : la victoire compte pour tous ceux qui ont blessé la créature et sont encore près d'elle, pas seulement pour le dernier coup.

## Loups à corne sauvages : la nuit seulement (25 décembre)
- Ils n'attaquent plus les joueurs que la nuit ; au lever du jour, la meute abandonne la chasse. Frappés, ils se défendent à toute heure.
- Pas de changement pour ceux montés par un kobold sauvage, ni pour la meute appelée par Fenrir.

## Le cactus gardien (25 décembre)
- **Bouture de piquant** : le chamane en offre une, une seule fois, à 25 d'amitié. Les suivantes se troquent contre 4 diamants (l'échange poudre d'os contre cactus laisse sa place).
- **Plantée** sur un sol, elle devient un cactus gardien. Il grandit en un jour de jeu, ou plus vite avec de l'eau (12 fioles ou 4 seaux).
- **Il garde** 12 blocs autour de lui : monstres ordinaires, et créatures du mod qui attaquent un joueur. Il laisse les creepers, les peuples paisibles et les invocations.
- **Adulte** : 120 PV, une fleur de saguaro toutes les 10 minutes (3 au plus sur lui), à cueillir d'un clic droit.
- **Cisailles** : il redevient une bouture qui garde sa taille. S'il meurt, il laisse une bouture neuve.

## L'oricron, matériau légendaire de fin de jeu (25 décembre)

- **Menu créatif** : les armes et les armures d'oricron quittent l'onglet du Désert et rejoignent « Minerais », avec leur minerai et leur lingot.
- **Butin des boss** : les boss des neiges ne lâchent plus d'oricron, mais du mithril. Seuls les boss des déserts et les plus grandes légendes en lâchent.
- **Armure d'oricron** : elle compte maintenant comme une armure de la dernière étape, donc elle protège un peu mieux contre les plus grands boss.
- **Guide** : la page Oricron le présente comme le matériau de la fin du jeu.

## Premières musiques du propriétaire (25 décembre)

- **Six biomes ont leur musique** : Sanctuaire Verdoyant, Valse Macabre, Dunes Sans Fin, Désert de Braises Blanches, Froidhiver, Montblizard.
  Un morceau joue, puis 1 à 3 minutes de silence (au lieu de 10 à 20). Passer une frontière ne coupe pas le morceau en cours.
- **Reine des squelettes** (combat et disque) et **Papillon géant** : nouvelles musiques.
- **Grand Yéti** : sa musique existait mais n'était jamais déclarée, donc on n'entendait rien. Corrigé.
- La musique du biome ne se lance plus par-dessus celle d'un combat de boss.
- Un morceau pour Igrogne est prêt (`/playsound lemopemodv2:boss_igrogne record @s`), pas encore branché : ce n'est pas un boss dans le jeu.
- Morceaux créés par le propriétaire avec une IA (Google Flow Music), nettoyés par `outils/musiques/preparer.py`. Code : `musique/MusiquesMod.java`.

## Monter les grands serpents (25 décembre)

- **Un serpent né de son œuf se monte une fois adulte** : selle, puis clic main vide. On est assis sur sa nuque. Les sauvages restent des gardiens.
  Accroupi, main vide : il attend ou te suit. Cisailles accroupi : on reprend la selle.
- **Commandes** : clic gauche, morsure ; clic droit ou R, son pouvoir là où on regarde ; V, sa capacité, une par serpent :
  - **À sonnette** : il plonge sous le sable ou la terre avec toi. Rien ne vous voit ni ne vous touche, vous passez dans un trou d'un bloc, puis il
    surgit et projette les ennemis en l'air. Très rapide sur le sable.
  - **À plumes** : il vole. V : il pique du ciel comme la foudre ; plus il tombe de haut, plus le choc est fort.
  - **Basilic** : il grimpe aux parois. Son regard change une proie en pierre, sa morsure la brise (dégâts triples). V : il laisse sa mue, qui
    attire les ennemis puis éclate en venin ; il se soigne et vous perdez vos mauvais effets.
  - **Des glaces** : il gèle l'eau et la lave sous lui. V : une route de givre qui monte ou descend dans le vide, là où tu regardes.
  - **À collerette** : il gèle aussi l'eau et la lave. V : un blizzard tourne autour de lui et renvoie les projectiles à leur tireur.
- Les pouvoirs de zone épargnent les animaux tranquilles et les peuples paisibles.

## Insectarium (25 décembre)

- **Nouveau bloc, l'insectarium** (5 verres, une fleur, 3 planches) : la maison vitrée des papillons, vers à soie et lucioles. On les voit derrière la
  vitre, les lucioles éclairent, et la pluie ne les gêne pas.
- **La ruche est réservée aux abeilles et aux bourdons.** Un papillon, un ver à soie ou une luciole déjà dans une ruche s'arrête de travailler mais n'est
  pas perdu : la fenêtre dit de le changer de maison.

## Les trois enfants du chef (25 décembre)

- **Trois nouveaux cactus gardiens** remplacent le guerrier doré : le dauphin de laine, le prince de lune et l'infante de corail. Chacun change de modèle aux quatre âges : bouton fermé, première fleur, bijoux, puis couronne et arme d'adulte.
- **L'histoire** : à 25 d'amitié, le Vieux Géant (ou le chamane en son nom) confie son fils aîné, le dauphin de laine, à celui qui a apporté l'eau. Le troc à 4 diamants donne ensuite le prince de lune, puis l'infante de corail.
- **Chacun a son icône et son nom.** Coupé aux cisailles ou tué, il redonne sa propre bouture.
- Ils sautillent quand on les arrose ou qu'on cueille leurs fleurs.
- Les gardiens déjà plantés et les boutures déjà reçues deviennent des dauphins de laine.
- Force, vie et garde ne changent pas. Modèles : `outils/plantes/heritiers.py`.


## Tortues : un métier pour la jardinière, la chamane et la bergère (25 décembre)

- **Carapace orange** pour les trois, comme la marchande : c'est la couleur de l'espèce.
- Clic droit : leur boutique. Accroupi + clic droit : leurs quêtes, comme les autres habitants.
- **Jardinière** : fleurs, graines et poudre d'os. Elle plante aussi une fleur près d'elle toutes les 2 minutes environ (14 au plus autour d'elle).
- **Chamane** : soin complet pour 3 pièces (vie pleine, mauvais effets partis), avalvivants, roches de soin au rang Ami. Près d'elle, les blessés
  se soignent doucement hors combat.
- **Bergère** : vend un agneau verdoyant vivant (8 pièces) et de quoi monter un enclos, achète la laine verdoyante (8 pour 2 pièces). Près d'elle,
  les agneaux grandissent deux fois plus vite.


## Vampires (lot 5) : la nouvelle cour d'Arkhangrad remplace l'ancienne
- Il ne reste que les nouveaux nobles d'Arkhangrad (grands, robes et capes refaites, nouveaux pouvoirs). « (nouvelle version) » disparaît de leur nom.
- **Mondes existants** : un ancien noble déjà présent devient le nouveau dès qu'il est chargé, au même endroit, avec ses blessures et son nom.
  Rien ne plante, et un ancien œuf gardé dans un coffre fait maintenant apparaître le nouveau noble.
- Le bestiaire montre les nouveaux nobles et leurs nouveaux pouvoirs.


## Armure d'oricron 2 refaite (25 décembre)

- **Nouveau modèle**, validé par le propriétaire et peint avec les couleurs de son ancien modèle (rouge brique, ardoise, taupe, émeraude, mauve) :
  heaume fermé, haute crête en lame, longue crinière, épaulières relevées, mailles, cape qui se soulève en courant. Icônes refaites aussi.
  Les chiffres ne changent pas. Outil : `outils/oricron_armures/fabriquer.py`.

## Piles des aliments (25 décembre)

- **Plats en bol, soupes, salades, café et potions de fleurs** : ils s'empilent tous par 16 (avant : 1, 5 ou 10). On en mange un, le bol vide revient
  dans l'inventaire.
- Graines, récoltes, fruits et baies de goji étaient déjà à 64. Deux piles d'âges différents restent séparées, à cause de la fraîcheur.

## Griffes d'Igrogne et nouvel Aiguillon (25 décembre)

- **Griffes d'Igrogne** (4 crocs, 1 cuir, 1 racine de tige d'or) : au clic droit, un bond qui plaque la proie (6 secondes de repos). Une proie touchée
  brille à travers les murs, et la tuer rend le bond aussitôt. +50 % de dégâts dans le dos.
- **Aiguillon de Beezdardar** : nouveau modèle en volume. Au lieu d'empoisonner, chaque coup plante un dard (5 au plus) ; au clic droit, ils éclatent :
  3 dégâts par dard, moitié moins aux ennemis autour, à travers l'armure, squelettes compris. À 5 dards, la cible est paralysée 2 secondes (pas les boss).
- **Arc d'os du Géant** : arme en volume (le crâne du Géant, deux côtes, une corde de sang) qui se tend vraiment et montre sa flèche.
- Les Griffes et l'Aiguillon épargnent les tortues. Code : `tortue/ArmesSanctuaire.java`, modèles : `outils/butins_sanctuaire/armes.py`, essai : `sorts=sanctuaire`.
- **Pièces de l'Empereur** aussi sur le T-Rex, la Reine et le Dragon.

## Des objets plus solides (25 décembre)

Rien ne baisse. Repères de Minecraft : fer 250, diamant 1 561, netherite 2 031 ; une armure en netherite a un facteur de 37.
- **Tortues** : dague 250 → 1 200 (il faut 100 sacrifices pour l'éveiller, elle pouvait casser avant), armes du sanctuaire 500 → 1 000.
- **Valse Macabre** : épée squelettique 1 200 → 1 800, Charognarde 1 700 → 2 200, galop macabre 750 → 2 000,
  Jumelles 2 000 → 2 600, Reine des Os 3 000 → 4 000, arc d'os 600 → 1 000.
- **Chevaliers** : épée 500 → 1 800, fauchard 400 → 1 800, marteau 300 → 2 200, Parjure 1 800 → 3 000, écu 700 → 1 400.
- **Givrelithe** 2 800 → 3 500, **oricron** 3 000 → 5 000, lance de piquant 700 → 1 200, faucille 250 → 500, filet 96 → 200, bronze 200 → 240.
- **Armures** (facteur) : papillon 25 → 40, tête de dragon 30 → 50, os de base 40 → 45, Faucheur 26 → 45, Porte-Serment 30 → 50, Briseur 34 → 55,
  Chevalier Maudit 40 → 65, givrelithe 80 → 150, oricron 80 → 200, bronze 11 → 14.

## Tenue de berger en laine verdoyante (25 décembre)

- **Trois nouvelles pièces** à porter avec le casque de laine : pèlerine, pantalon et bottes-sabots (laine verdoyante, cuir, cuivre). Elles protègent peu.
- **La toison pousse** : 60 blocs de marche dans l'herbe donnent une couche (5 au plus), visible sur la tenue, avec des fleurs. Chaque couche absorbe un
  coup ou une chute, jusqu'à 5 cœurs. Le feu les brûle toutes. Accroupi + clic droit avec des cisailles : un bloc de laine par couche.
- **Le faux mouton** : accroupi sans bouger 2 secondes, on ressemble à un mouton verdoyant et les monstres nous oublient, sauf les boss.
- **Le berger** : les moutons verdoyants suivent celui qui porte la tenue. Complète, elle laisse de nouveau entendre les sons du jeu.

## Armure d'oricron 1 refaite (25 décembre)
- L'armure d'oricron 1 a son nouveau modèle, choisi par le propriétaire : ses deux grands ornements de heaume « à la chevalier teutonique », le plumet blanc et noir, le tissu blanc, et ses couleurs d'origine (rouge brique, sable, taupe, émeraude).
- Le plumet se couche un peu quand on court. Nouvelles icônes d'inventaire.
- L'armure d'oricron 2 se fabrique enfin en survie : la même forme que l'armure 1, avec une teinture noire dans la case vide du haut. Avant, elle n'existait qu'en créatif.
- Les deux armures ont chacune leur nom : « du croisé » (1) et « de la garde » (2). Avant, elles portaient le même. Nouvelle page « Armures d'oricron » dans le guide.
- Les chiffres (protection, solidité) ne changent pas.
- Fabrication : `python3 outils/oricron_armures/fabriquer.py` (écrit les deux armures).

## Épée et lance d'oricron refaites (25 décembre)
- Nouveaux modèles validés sur image par le propriétaire, dans ses couleurs : lame rouge et sable à gorge gravée, émeraudes à facettes, crochets d'os, crinière blanche et noire sur la lance. La garde de l'épée est courte pour ne pas remonter sur la lame.
- Vue à la première personne : les deux armes sont plus petites et mieux tournées, elles ne cachent plus le côté droit de l'écran.
- Seul l'aspect change. Les anciens modèles restent dans le mod : `/give @p lemopemodv2:lame_oricron{CustomModelData:1}`.
- Fabrication : `python3 outils/oricron_armures/armes.py`.

## Un pouvoir pour chaque enfant du chef (25 décembre)

- **Le choix** : à 25 d'amitié, un clic droit sur le Vieux Géant (ou le chamane) ouvre un écran avec les trois enfants. Tu choisis lequel tu emmènes ; les deux autres suivent par le troc. Fermer l'écran ne fait rien perdre.
- Les joueurs qui avaient déjà reçu une bouture ont droit au choix, eux aussi.
- **Dauphin de laine, soigneur** : rend un cœur toutes les 3 secondes aux joueurs, aux animaux apprivoisés et aux cactus. 160 PV au lieu de 120.
- **Prince de lune, veilleur de nuit** : éclaire comme une torche la nuit et sous un toit, et les monstres n'apparaissent plus autour de son poste. Ses coups ralentissent.
- **Infante de corail, jardinière** : les cultures poussent deux fois plus vite, la terre reste humide et ne se tasse plus sous les pas. Elle frappe à 18 au lieu de 12.
- **Le pouvoir grandit avec eux** : rien pour une pousse, puis 4, 8 et 12 blocs.

## Le samouraï des tortues (25 décembre)

- **Nouvelle tenue de cuivre et de lotus**, silhouette choisie par le propriétaire. Protection un peu au-dessus du fer, réparée avec des écailles de cuivre.
- **Deux pièces à préparer** : l'écaille de cuivre (4 lingots de cuivre, 1 pièce tortue) et le cœur de lotus (1 lotus, 2 avalvivants au choix,
  1 racine de tige d'or, 1 miel du sanctuaire ; ou 2 pièces de la Reine chez elle, au rang Allié). Tenue complète : 15 écailles, 4 cœurs, 6 laines verdoyantes.
- **La fleur qui veille** : le cimier du casque et un petit lotus près de la barre d'objets se ferment quand un mort est à moins de 16 blocs, même caché.
- **L'abri du lotus** : accroupi une seconde sans bouger près d'un ennemi, un lotus géant se referme 5 secondes au plus. Rien ne blesse, les flèches
  repartent vers le tireur, les monstres perdent la trace. Repos : 90 secondes. Avec un avalvivant en main gauche, il marche même sans ennemi.
- **Le jardin** : en s'ouvrant, le lotus repousse les ennemis et fait fleurir le sol 20 secondes. Les morts n'y entrent pas, les boss si. Aucun bloc n'est changé.
  Un avalvivant (main gauche ou barre d'objets) est dépensé pour changer le jardin : jaune soigne, bleu fait bondir, violet enracine, rouge brûle,
  blanc fait briller les morts à travers les murs, noir relève pour 20 secondes les morts tués tout près (4 au plus).
- Code : `tortue/Samourai.java`, `AbriLotus.java`, `LotusEntity.java` ; modèles et recettes : `outils/samourai/fabriquer.py` ; essai : `sorts=samourai`.

## Le Belbe bleu se montre en plein jour (25 décembre)

- Il n'apparaissait que dans le noir, comme un monstre : on pouvait ne jamais le croiser. Il apparaît maintenant de jour, sur l'herbe du Sanctuaire
  Verdoyant, trois au plus dans le même coin.
- En mode paisible, il ne disparaît plus, et les montures apprivoisées (Dromaxe, Wylkroms...) non plus.

## Griffes et Aiguillon à la hauteur, et des os sur tous les squelettes (25 décembre)

- **Griffes d'Igrogne** : 10 de dégâts au lieu de 6 (une épée en diamant fait 8), bond à 14 au lieu de 8. Chaque coup lacère aussi les ennemis
  à 2 blocs de la cible (60 % des dégâts) : les Chompchomps attaquent par quatre. Une proie tuée rend un cœur en plus du bond.
  Un coup bien chargé passe toujours : les griffes frappent plus vite que le répit que Minecraft laisse à une cible blessée.
- **Aiguillon de Beezdardar** : 10 de dégâts au lieu de 7, 5 par dard au lieu de 3 (25 pour cinq dards).
- **Chompchomp et Arachnobulbe** plus faciles à toucher : leur zone de touche suit enfin leur corps. Leurs coups et leur vie ne changent pas.
- **Des os sur les squelettes qui n'en donnaient pas** : Géant (8 à 16, et 3 à 6 os sanctifiés), Reine (6 à 12), T-Rex et dragons (10 à 20),
  Empereur (8 à 16, et 6 à 10 sanctifiés), Chevalier Maudit (4 à 8) ; au moins un os garanti sur les petits squelettes et les loups squelettes.
- **Monstres qui apparaissent sur le joueur** : mesuré avec et sans le mod, aucune différence (rien à moins de 24 blocs). Mesure : `sorts=apparitions`.
- Code : `tortue/ArmesSanctuaire.java` ; vrais combats de contrôle dans l'essai `sorts=sanctuaire`.

## Invocations de nécromancie plus libres (25 décembre)

- Soldats squelettes, loup squelettique, dragon et coffre : ils ne sont téléportés vers toi qu'à **44 blocs**, au lieu de 12.
- Les soldats, le loup et le dragon vont où ils veulent jusqu'à 24 blocs (10 avant, 15 pour le dragon), puis reviennent à pied. En mode Passif, un soldat reste près de toi.
- Ils se battent plus loin : le mode Attaque chasse à 32 blocs autour de toi (18 avant), le mode Escorte te défend à 24 blocs (16 avant).
- Un soldat en Défense ou en « Reste ici » n'est plus jamais téléporté vers son maître.
- Code : `invocation/GoalSuivre.java`.

## La découverte des lieux (25 décembre)

- **Première entrée dans Arcanum Mortem** : une scène de 9 secondes. Dans le noir, une éclipse s'embrase, le nom de la dimension apparaît, puis l'éclipse
  s'ouvre sur le monde. Le joueur est protégé pendant ce temps. S'accroupir : passer. Elle ne se joue qu'une fois par joueur.
- **Première fois dans un biome** : son blason, son nom lettre par lettre, une petite phrase et le compte des lieux découverts (19 en tout), avec un son.
- **Ensuite** : le nom seul, trois secondes, sans son, et pas plus d'une fois toutes les 2 minutes pour un même biome.
- **La musique** baisse pendant ces sons puis remonte, et celle du biome commence juste après. Rien ne s'affiche pendant un combat de boss.
- « Nom des lieux » se déplace, s'agrandit ou se cache avec la touche H. `/lieux vider` permet de tout redécouvrir.
- Code : `decouverte/` ; images et sons : `outils/lieux/` ; essai : `sorts=decouverte`.

## Tri plus discret (25 décembre)

- Les gros boutons « Trier » deviennent une petite icône de trois traits : une en haut du coffre, une au-dessus de l'inventaire.
- **Clic molette** : dans un coffre, il range la partie visée (coffre ou inventaire) ; dans l'inventaire, il range l'inventaire. La barre rapide
  ne bouge toujours pas. En créatif, sur un objet, il garde son rôle de copie.
- **Touche H, « Boutons des coffres »** : une page avec un coffre et un inventaire d'exemple pour déplacer, cacher ou remettre ces boutons et la
  recherche. Les places valent pour tous les coffres (config/lemopemodv2-boutons.properties).

## Le samouraï des tortues protège mieux (25 décembre)

- **Protection du diamant** (20 points, robustesse 3 par pièce) au lieu d'un peu plus que le fer.
- **Tenue complète** : régénération permanente (environ un cœur toutes les 5 secondes), un point de faim rendu toutes les 5 secondes,
  et les coups des morts-vivants réduits de 20 %. Réglages dans `tortue/AbriLotus.java`.

## Le sauf-conduit de la reine des tortues (25 décembre)

- **Nouvelle quête de la Reine** (après « Au-delà des fleurs » et la chasse à l'Igrogne) : porter son sceau à l'Empereur des Squelettes et rapporter
  sa lettre. On découvre ainsi que l'Empereur peut devenir un allié. Récompense : 3 pièces de la Reine, 1 cœur de lotus, 800 de réputation.
- **Une monture prêtée au choix**, Dromaxe ou Belbe bleu (clic droit avec le sceau). Revenue vivante près de la Reine, elle est au joueur. Morte, elle
  n'est pas remplacée. Quête abandonnée, elle rentre au village. Ensuite, le sceau indique le château de l'Empereur, ou la Valse Macabre.
- **L'Empereur reconnaît le sceau** : il oublie sa colère et donne 2 pièces à son effigie. Après la mission, le sceau rachète encore une colère, puis se brise.
- **Son char pour le retour** : la lettre, dehors, appelle une fois le char squelettique (120 points de vie). La monture prêtée monte à bord avec le
  joueur et ressort quand il descend. Le char repart, lettre rendue ; ce que contient son coffre tombe au sol.
- **Belbe bleu** : 60 points de vie, armure 8, il encaisse la moitié des coups de son cavalier et rien ne les bouscule. Les anciens Belbes aussi.
- Code : `tortue/SaufConduit.java`, `rat/CavalierDuBelbe.java` ; icônes : `outils/sauf_conduit/fabriquer.py` ; essai : `sorts=saufconduit`.

## La lance-dard et les chaînes d'os (27 décembre)

- **Lance-dard de Beezdardar**, en plus de l'Aiguillon (choix du propriétaire). Recette : 3 dards de Beezdardar et 2 racines de tige d'or.
  Coup de lance à 9. Clic droit : un dard à 7 de dégâts, qui reste planté (cinq au plus). Accroupi et clic droit : tous les dards éclatent
  (5 par dard, paralysie à cinq). Les dards de la lance et ceux de l'Aiguillon s'ajoutent. Pour les deux armes, l'éclat blesse maintenant
  les voisins aux trois quarts (la moitié avant). Les tirs passent à côté des tortues et des alliés.
- **Arc d'os du Géant** : trois flèches du même archer en 10 secondes sur une créature en vol font sortir de terre des chaînes d'os. Elles la tirent
  au sol, lui font 10 de dégâts et l'y retiennent 5 secondes (2 pour un boss), puis un répit de 10 secondes (25 pour un boss).
  Le Dragon squelette, lui, tombe assommé et subit moitié plus de dégâts. Sans effet sur l'Ender Dragon ni sur les bêtes apprivoisées.
- Code : `tortue/ArmesSanctuaire.java`, `DardEntity.java` ; `invocation/ArmesDesMorts.java`, `ChainesOs.java` ; modèles : `outils/butins_sanctuaire/armes.py`.

## Épée d'oricron : garde basse et étroite (27 décembre)
- La garde ne remonte plus le long de la lame et ne dépasse plus les barreaux : une simple traverse d'os, demi-largeur 4 au lieu de 6,5.

## Le voyageur au lotus, deuxième tenue des tortues (27 décembre)

- **Tenue légère d'exploration** (13 points de protection), silhouette choisie par le propriétaire. Chaque pièce a son pouvoir, même portée seule :
  - **Chapeau** : accroupi, le nez vers le ciel une seconde, un pétale s'envole vers la terre du mod la plus proche où l'on n'est jamais allé
    (direction, distance et une phrase en indice ; 5 000 blocs autour ; repos 20 secondes).
  - **Cape** : Espace gardé en tombant, elle s'ouvre en corolle et on plane. Sans dégât de chute.
  - **Jambières** : on monte un bloc sans sauter, et on ne piétine plus les cultures.
  - **Bottes** : des feuilles de lotus poussent sur l'eau sous les pas et fanent derrière. Accroupi, on plonge.
  - **Vitesse** (29 décembre) : 5 % par pièce, soit 20 % avec les quatre, comme une potion de Rapidité I.
  - **Les quatre** : un monstre ordinaire ne remarque le voyageur qu'à moins de 7 blocs, sauf s'il se fait frapper. Les boss voient tout.
- Code : `tortue/Voyageur.java`, `PasDuVoyageur.java`, `FeuilleVoyageuse.java`, `client/CapeDePetales.java` ; modèle et recettes :
  `outils/voyageur/fabriquer.py` ; essai : `sorts=voyageur`.

## Les blocs des biomes (27 décembre)
- **61 nouveaux blocs et 92 variantes** (escaliers, dalles, murets, barrières, portillons, vitres), rangés dans l'onglet de leur biome.
- **Terres de Sécheresse, Dunes Sans Fin et les cinq biomes de neige** : sols et roches de la dimension à la place des blocs de Minecraft.
  La pierre ordinaire ne revient qu'en profondeur (vers la hauteur 26 à 30). Les filons naissent aussi dans les nouvelles roches.
- **Décors** : buttes à couches, baobabs morts, tas de ferraille, arches, ruines, bouleaux d'hiver, sapins enneigés, grands cristaux, braises aux volcans.
- La neige de Minecraft ne recouvre plus la neige de la dimension. Les pics de glace et l'antre du Grand Yéti utilisent les nouveaux blocs.
- Seulement dans le terrain neuf : les endroits déjà visités ne changent pas.
- La bûche de sapin enneigé donne ses propres planches (avant : de l'épicéa).
- Code : `deco/SolsBiomes.java`, `deco/DecorsBiomes.java` ; textures et recettes : `outils/blocs_biomes/` ; essai : `sorts=blocs`.

## Outils de construction (29 décembre)
- **Baguettes de bâtisseur** (bois 9 blocs, cuivre 27, givrelithe 81, oricron 243) : clic droit sur une face, la surface se prolonge avec les mêmes
  blocs, pris dans le sac. Les blocs prévus sont encadrés. Accroupi + molette : surface, rangée ou colonne. Touche N : annuler, les blocs reviennent.
  Portes, lits, coffres et machines ne sont pas posés.
- **Bâton d'architecte** (créatif seulement) : sélection de deux coins, remplir, vider, remplacer, murs, coque, tour ronde, dôme, ligne, empiler,
  copier, couper, coller avec un fantôme, tourner, miroir, et des pinceaux à distance (boule, cube, disque, peindre, lisser, élever, creuser).
  Palette de 6 blocs mélangés. Annuler et refaire (50 travaux). Plans enregistrés en `.nbt`, au format du bloc de structure.
- Code : `batisseur/` ; images et recettes : `outils/batisseur/fabriquer.py` ; essai : `sorts=batisseur`.

## Le panneau de guilde en 3D (29 décembre)
- Le tableau des quêtes devient un **vrai meuble de 2 blocs de large sur 2 de haut** : toit de bardeaux bleus, enseigne, blason, une affiche par rang
  (F à SS+), deux lanternes qui éclairent, tablette avec parchemins et encrier. Clic droit n'importe où dessus.
- Il se pose au sol ou contre un mur, s'étend à droite (ou à gauche si la place manque), et rend un seul objet quand on le casse.
- Dans la Grande Guilde, il remplace tout seul les trois petits tableaux, sans reconstruire la salle.
- Code : `guilde/TableauQuetesBlock.java` ; modèle et textures : `outils/guilde/panneau.py` ; essai : `sorts=guilde`.

## Bâtir sa cité : la vue du dessus et les chantiers (29 décembre)
- **Hôtel de ville, bouton « Bâtir ma cité »** : la caméra monte au-dessus de la cité. On se déplace avec les touches de marche, molette pour le zoom,
  clic droit maintenu pour tourner. Le joueur reste où il est ; s'il se fait frapper, la vue se ferme.
- **11 bâtiments de niveau 1** (deux maisons, hôtel de ville, builder, entrepôt, bûcheron, fermier, éleveur, mineur, pêcheur, tour de garde), en bas de l'écran.
  Le bâtiment transparent suit la souris : R le tourne, clic le pose. Vert : bon, orange : terrain difficile, rouge : refusé.
- **Chantiers** : le terrain est aplani, puis le bâtiment monte bloc par bloc. Un chantier à la fois ; deux fois plus vite avec la maison du builder.
- **Matériaux simples** : bois, pierre, verre, laine. « Déposer du sac » ne prend que ce qui manque, jamais dans la barre rapide. Les arbres coupés
  sur le terrain comptent dans le stock.
- On choisit le **bois des murs et du toit** parmi 14, ceux du mod compris. Un bâtiment du plan se répare ou se retire.
- Casser l'hôtel de ville ne fait plus perdre le plan : il revient si on le repose au même endroit.
- La fenêtre de la cité se ferme bien après « Voir les frontières ».
- Pas encore là : les habitants, leurs métiers, les champs, les enclos et les routes.
- Code : `village/` ; plans et vignettes : `outils/village/fabriquer.py` ; essai : `sorts=village`.

## Les utilitaires de base (29 décembre)
- **Lanterne de veille** : aucun monstre n'apparaît à 48 blocs (la veilleuse de cuivre : 16, la pierre runique : 24). Clic droit : le bord de la zone.
- **Ancre de zone** : garde 1, 9 ou 25 tronçons en marche quand tout le monde est loin. Clic droit : taille, ou éteinte.
- **Coffre de tri** : range tout seul dans les coffres, tonneaux et tiroirs à 8 blocs (4 en hauteur) qui ont déjà le même objet. Boutons « Ranger » et
  « Vider mon sac » (jamais la barre rapide). Les entonnoirs peuvent le remplir. Ce qui n'a pas de place reste dedans.
- **Établi d'artisan** : sa grille garde les objets, visibles sur le plateau. Une seule grille pour tous les joueurs qui l'ouvrent.
- **Établi relié** : en plus, « Placer » dans le guide des crafts prend dans les coffres voisins, et la grille se remplit après chaque craft.
  Les outils usés, enchantés ou renommés ne servent jamais d'ingrédient.
- **Fenêtres du mod** : agrandir une pile déjà posée dans un coffre du mod demande maintenant toujours sa sauvegarde.
- Code : `utilitaires/` ; dessins et recettes : `outils/utilitaires/fabriquer.py` ; essai : `sorts=utilitaires`.

## Plans de construction et mini-carte (29 décembre)
- **Copier une construction** (vue du dessus) : deux coins, un nom, et la construction du joueur devient un plan que les chantiers savent refaire,
  dans l'onglet « Mes plans ». 48 blocs de côté, 72 de haut, 12 plans par cité, cave possible jusqu'à 8 blocs.
- Bois, pierre, verre et laine restent simples ; pour tout autre bloc, il faut fournir le bloc exact. Le contenu des coffres n'est jamais copié ;
  l'eau, les cultures et les machines du mod sont laissées de côté.
- **« Reprendre »** rend ce qui reste dans le stock des chantiers.
- **Mini-carte** en haut à droite : terrain, territoire (jaune), bâtiments (bleu), chantiers (orange), hôtel de ville. Elle se place avec la touche H.
- **Grande carte (touche M)** : glisser, molette, noms et avancement des bâtiments, accès direct à la vue du dessus. Elle garde les endroits vus
  pendant la partie en cours, puis les oublie quand on quitte le monde.
- Code : `village/PlanJoueur.java`, `carte/client/` ; essai : `sorts=village`.

## La cité prend vie : les habitants, et les bâtiments de niveau 2
- Chaque lit d'une maison finie attire un habitant, une fois l'hôtel de ville terminé. Il arrive à pied, a un nom et un caractère, mange, dort dans son lit, bavarde, se promène, regarde les chantiers et fuit les monstres.
- Ils se servent dans les coffres des maisons et de l'entrepôt (jamais dans la nourriture rare). Trois jours sans manger ou sans lit : ils partent. S'ils meurent, d'autres viendront.
- Vue du dessus : bouton « Habitants » avec la liste, leur ventre et leur moral. Ils sont aussi sur la mini-carte (points verts).
- Bouton « Améliorer » : les 11 bâtiments passent au niveau 2 (âge du Village). On paie la différence, le chantier attend que tout soit fourni, et le contenu des coffres est gardé. Maisons : 4 lits. Builder : chantiers 4 fois plus rapides. L'hôtel de ville demande aussi un bloc d'or, le builder une enclume.
- L'hôtel de ville et la maison du builder (niveau 1) coûtent deux fois moins cher.
- `/guilde batir` (opérateurs) finit tout de suite les chantiers de sa cité.

## Les Aubains, habitants de la cité
- Les habitants ont leurs vrais modèles animés : **23 visages**. Trois lignées (Cornus, Masqués, Fêlés) nées en forêt, neige, désert, spores ou cendre, quatre clans
  (corbeaux, sirènes, tortues, Arkhangrad) et quatre métiers (construction, champs, mine, élevage). Un nouveau venu prend un visage encore rare dans la cité.
- Gestes : repos, marche, course quand ils fuient, sommeil, repas, parole. Ceux qui aiment les chantiers y donnent un coup d'outil.
- Œuf « Aubain (pour regarder) », onglet Aventure : clic droit pour changer de geste, accroupi pour changer de visage. Il disparaît quand on quitte le monde.
- Fiche dans le bestiaire.
- Code : `village/Apparence.java`, `village/client/HabitantRendu.java` ; modèles : `outils/aubains/fabriquer.py` ; essai : `sorts=aubains`.

## Cité : les premiers métiers
- Huit métiers : fermier, bûcheron, builder, pêche, mine, entrepôt, élevage et garde. Chaque poste fini embauche tout seul ; le joueur peut choisir qui fait quoi dans la liste des habitants.
- Fermier : cultive les champs tracés dans la vue du dessus (9 blocs de côté, 15 au niveau 2) et fait du pain tant que la cité en manque.
- Élevage : clôture les enclos tracés, ramène ou achète des bêtes, les nourrit, les tond et garde le troupeau à la bonne taille. Moutons verdoyants et Abominotouffes compris (jamais abattus).
- Bûcheron : coupe les arbres sauvages du territoire et replante. Mine : une vraie mine avec puits, galeries et torches, qui rebouche l'eau, la lave et les grottes.
- Builder : prend les matériaux dans l'entrepôt, les porte au chantier et accélère les travaux. Entrepôt : quelqu'un rapporte la production de tous les postes.
- Garde : fait sa ronde et chasse les monstres, de jour comme de nuit.
- Bras droit : résumé et conseil chaque matin. Registre : production du jour, de la veille, et soucis.
- Quand le joueur est loin, la cité produit à moitié de sa vitesse, trois jours au plus.
- Les habitants tiennent leur outil en main, et leurs longues phrases passent à la ligne.

## Cité : les routes et l'économie
- Bouton « Routes » de la vue du dessus : terre battue (gratuite), gravier ou pavés, largeur 1, 3 ou 5, avec un coude si besoin et un pont sur l'eau. La route se pose toute seule. L'effacer remet le terrain comme avant et rend la pierre.
- Les habitants passent par les routes quand elles les arrangent et y marchent 25 à 60 % plus vite. Le joueur en profite aussi, à moitié.
- Trois rangs : nouveau venu, artisan, notable. Chaque rang a plus de besoins (lit, repas, métier, table variée, musique, livres) et paie plus d'impôt.
- Nourriture : le pain au minimum, puis de plus en plus de sortes (7 en tout) selon le rang et l'âge de la cité.
- Bouton « Cité » : bonheur, rangs, ce qui manque, trésor, impôt (aucun, doux, normal, lourd) et décrets.
- Décrets : double ration, travail de nuit, portes fermées, et la fête avec ses feux d'artifice. Chacun plaît à certains caractères et en agace d'autres.
- Le moral change la vitesse de travail et l'impôt payé. Le bras droit conseille aussi sur les besoins et les routes.
- Essai : `sorts=economie`.

## Cité : huit peuples de plus
- Dès que la cité compte trois habitants, environ un nouveau venu sur trois vient d'un autre peuple, en commençant par le moins présent.
- Quatre espèces nouvelles, trois variantes chacune : Arachnes (tisserandes), Encriers (savants), Veilleurs (lanternes vivantes), Lièvres (coursiers).
- Quatre peuples déjà connus en tenue de ville, quatre variantes chacun : rats, fennecs, porcins, et les tortues, qui gardent exactement leur corps du Sanctuaire Verdoyant.
- Chaque peuple a ses gestes : les Arachnes marchent à huit pattes, les Encriers glissent sur leurs tentacules, les Veilleurs flottent, les Lièvres bondissent quand ils fuient.
- Pour l'instant ils vivent et travaillent comme les Aubains : leurs bâtiments et leurs rôles viendront ensuite. L'œuf « Aubain (pour regarder) » les montre aussi.
- Un habitant pose son outil décoratif quand il tient un objet, et mange de la main droite.
- Code : `village/Apparence.java` ; modèles et animations : `outils/peuples_cite/fabriquer.py`.

## Bâtiments de la cité : niveaux 3, 4 et 5
- Les 11 bâtiments montent maintenant jusqu'au niveau 5, meublés et éclairés. Le niveau 3 demande l'âge du Bourg, le 4 la Ville, le 5 le Royaume.
- Maisons : 5, 6 puis 8 lits. Postes : 2, 3 puis 4 personnes, qui travaillent 20, 40 puis 60 % plus vite. Champs et enclos jusqu'à 24 de côté, troupeaux jusqu'à 26, 36 coffres à l'entrepôt.
- Les pierres taillées, l'enduit et les vitres de ces niveaux se paient en pierre et en verre ; les blocs d'or des toits demandent de vrais blocs d'or.

## Cité : la Tour-lanterne des Veilleurs
- Nouveau bâtiment (âge du Village, un seul par cité, deux niveaux) : un phare avec un feu dans une chambre vitrée. Seul un Veilleur peut y travailler ; dès qu'elle est finie, le prochain arrivant en est un.
- Le Veilleur pose des réverbères devant les bâtiments et le long des chemins (une bûche et un charbon chacun), les allume le soir, fait sa ronde la nuit et les éteint à l'aube. 12 réverbères au niveau 1, 30 au niveau 2.
- Un réverbère retiré par le joueur n'est pas remis au même endroit. Ceux que le joueur pose dans sa cité sont allumés aussi.
- Tant qu'un Veilleur garde la tour, aucun monstre n'apparaît tout seul sur le territoire. Au niveau 2, ceux qui entrent la nuit brillent et la cloche prévient le propriétaire.
- Nouveau bloc « Réverbère » (clic droit : allumer ou éteindre), fabricable.
- Code : `village/TourLanterne.java`, `TravailVeilleur.java`, `Reverberes.java`, `Reverbere.java` ; plans : `outils/village/tour_lanterne.py` ; essai : `sorts=tour`.

## Cité : le Comptoir caravanier des Fennecs
- Nouveau bâtiment (âge du Village, un seul par cité, deux niveaux) : un étal sous des toiles rayées, une remise et une cour avec un scarabée de bât. Seul un Fennec peut le tenir ; dès qu'il est fini, le prochain arrivant en est un.
- Une fenêtre (clic sur le Fennec, sur le scarabée, ou depuis la vue du dessus) règle ce qui se vend, famille par famille, et ce qui reste toujours dans l'entrepôt. Au départ, rien ne se vend. Pour la nourriture, la réserve vaut pour chaque sorte. Les objets précieux ou enchantés ne partent jamais.
- Le matin, le Fennec charge les surplus et quitte la cité avec sa bête ; il revient le lendemain matin. Les pièces vont au trésor, les marchandises rares dans les coffres du comptoir.
- Trois destinations (les Dunes, le Lagon, le Grand Nord) : chacune paie mieux deux familles et a ses propres marchandises. Vendre beaucoup d'une chose fait baisser son prix, qui remonte un peu chaque jour.
- 4 piles par voyage au niveau 1, 10 au niveau 2, où un deuxième Fennec tient l'étal et les prix montent de 10 %.
- Le comptoir change aussi les pièces du joueur contre de plus grosses.
- Code : `village/Caravane.java`, `TravailCaravanier.java`, `BeteCaravane.java`, `client/CaravaneScreen.java` ; plans : `outils/village/comptoir.py` ; essai : `sorts=caravane`.

## Cité : plantage d'un habitant, et peuples qui n'arrivaient pas
- Le jeu pouvait planter en dessinant un habitant qui changeait de visage (œuf « Aubain », accroupi et clic droit) : son animation repart maintenant de zéro.
- Relais, Bibliothèque, Laboratoire, Fumoir, Filature, et les autres bâtiments réservés à un peuple : leur ouvrier arrive maintenant même s'il n'y a plus de lit libre, en une minute environ, de jour. Il dort à son poste en attendant un vrai lit. Un aventurier du même peuple ne prend plus sa place.

## Cité : la Filature des Arachnes
- Nouveau bâtiment (âge du Village, un seul par cité, deux niveaux) : une araignée géante accroupie, on entre sous ses crochets. Au niveau 2, elle garde une haute tour de soie. Seule une Arachne peut le tenir ; dès qu'il est fini, le prochain arrivant en est une.
- L'Arachne file 24 ficelles par jour et tisse ce qu'on lui demande : laine, tapis, lits, bannières de la cité, tentures. On choisit la couleur de la cité et le motif de la bannière (araignée, crâne, fleur, losange, globe ou uni).
- Trois tentures de soie à poser contre un mur : la Veuve, l'Argiope et le Fantôme (niveau 2). L'une sous l'autre, elles n'en font qu'une, longue.
- Elle tend des filets sur les murs. Pendant un raid, ils tombent sur les gobelins qui s'en approchent : ils avancent au ralenti et ne cognent plus sur le mur pendant 8 secondes (12 au niveau 2). Les toiles disparaissent toutes seules. Sans mur, les filets protègent l'entrepôt. L'exercice n'en use aucun.
- Code : `village/Filature.java`, `TravailTisseuse.java`, `Tenture.java`, `client/FilatureScreen.java` ; plans : `outils/village/filature.py` ; essai : `sorts=filature`.

## Cité : le Fumoir et halle de guerre des Porcins
- Nouveau bâtiment (âge du Village, un seul par cité, deux niveaux) : un sanglier géant couché, on entre sous son groin. Au niveau 2, sa hure garde la porte d'une grande halle, avec son cor de guerre. Seul un Porcin peut le tenir ; dès qu'il est fini, le prochain arrivant en est un.
- Le Porcin fume la viande et le poisson de la cité : ils ne pourrissent plus. Pour chaque viande, on choisit d'en garder un peu de crue, de tout fumer ou de la laisser. Il brûle une bûche pour huit parts ; les bois de cerisier, de cocotier et le bois noir donnent leur bonus habituel.
- Son sanglier de trait l'accompagne pour ramasser la viande dans les autres postes.
- Pendant un raid, il sonne le cor : les défenseurs et les joueurs tout près vont plus vite et frappent plus fort, et les défenseurs blessés mangent de la viande fumée pour reprendre des forces. Il se bat ensuite à la hache, et son sanglier charge les gobelins.
- Niveau 2 : deux Porcins, une part de plus sur quatre, un cor deux fois plus fort.
- Code : `village/Fumoir.java`, `TravailFumeur.java`, `SanglierTrait.java`, `client/FumoirScreen.java` ; plans : `outils/village/fumoir.py` ; essai : `sorts=fumoir`.

## Cité : le Laboratoire du lotus des Tortues
- Nouveau bâtiment (âge du Village, un seul par cité, deux niveaux) : une tortue géante à carapace de jade, couchée entre deux bassins de nénuphars ; on entre sous sa tête. Au niveau 2, elle porte une pagode coiffée d'un lotus. Seule une Tortue peut le tenir ; dès qu'il est fini, le prochain arrivant en est une.
- La Tortue garde en réserve ce qu'on lui demande : potions de soin, vision nocturne, résistance au feu et respiration, puis force et régénération au niveau 2 (et des potions plus fortes ou plus longues), compost verdoyant. Pas besoin de verrue du Nether ni d'alambic.
- Chaque jour, elle peut tirer de une à quatre graines rares au hasard parmi les plantes du mod.
- Sur demande, elle épand son engrais sur les champs de la cité.
- Ses bassins donnent des nénuphars chaque jour et soignent doucement les joueurs et les habitants tout près.
- Code : `village/Laboratoire.java`, `TravailAlchimiste.java`, `client/LaboratoireScreen.java` ; plans : `outils/village/laboratoire.py` ; essai : `sorts=laboratoire`.

## Cité : la Bibliothèque des Encriers
- Nouveau bâtiment (âge du Village, un seul par cité, deux niveaux) : un encrier géant de verre pourpre avec sa plume ; au niveau 2, il est posé sur deux grands livres empilés où l'on entre par les pages. Seul un Encrier peut le tenir ; dès qu'il est fini, le prochain arrivant en est un.
- Six recherches de trois rangs, pour toute la cité et pour toujours : outils affûtés (travail plus rapide), grandes besaces (charge), bonne cuisine (faim), mortier royal (chantiers), livres de comptes (impôt), récits de voyage (arrivées). Chaque rang demande du papier, des livres et une matière pris dans l'entrepôt, puis une demi-journée à deux jours d'étude. Le troisième rang demande le niveau 2.
- Copies : un livre enchanté, un livre écrit ou un parchemin de sort mis dans ses tonneaux est copié (livre ou papier, encre, lapis). L'original et la copie finissent dans ses coffres. Les enchantements rares demandent le niveau 2 ; une page légendaire ne se copie jamais.
- Chaque jour, l'Encrier fait un peu d'encre. Une bibliothèque tenue comble le besoin de livres des Notables sans en consommer.
- Code : `village/Bibliotheque.java`, `TravailEncrier.java`, `client/BibliothequeScreen.java` ; plans : `outils/village/bibliotheque.py` ; essai : `sorts=bibliotheque`.

## Cité : le Relais de poste des Lièvres
- Nouveau bâtiment (âge du Village, un seul par cité, deux niveaux) : une maison à toit canard et auvent rayé, avec son mât à signaux ; au niveau 2, un porche, un étage et une haute tour. Seul un Lièvre peut le tenir ; dès qu'il est fini, le prochain arrivant en est un.
- Boîte du relais (nouveau bloc, à poser dans la cité) : cinq cases « à garder ici ». Le Lièvre y apporte ces objets depuis l'entrepôt et complète quand on en prend ; tout le reste de ce qu'on y met, il l'emporte à l'entrepôt.
- Borne de relais (nouveau bloc, à poser n'importe où) : voyage rapide entre le relais, ses bornes (3, puis 8 au niveau 2) et les relais des autres cités. La course coûte 1 à 12 pièces de cuivre selon la distance, 12 pour changer de monde. Il faut un Lièvre au relais. Une borne renommée à l'enclume garde ce nom, sinon elle prend celui du biome.
- Code : `village/Relais.java`, `BoiteRelais.java`, `BorneRelais.java`, `TravailCoursier.java`, `client/RelaisScreen.java` ; plans : `outils/village/relais.py` ; blocs : `outils/village/poste.py` ; essai : `sorts=relais`.

## Cité : l'Atelier-terrier des Rats
- Nouveau bâtiment (âge du Village, un seul par cité, deux niveaux) : un hangar de tôle à toits en dents de scie, une cour à ferraille et une poudrière sous sa butte de terre. Au niveau 2, une salle d'armes et un nid de vautour. Seul un Rat peut le tenir ; dès qu'il est fini, le prochain arrivant en est un.
- Les outils, armes et armures posés dans les tonneaux de l'atelier sont cassés : le Rat rend 50 % de la matière (75 % au niveau 2), moins si l'objet est usé, avec une ferraille, et une fiole d'expérience par enchantement. Les coffres ne sont jamais vidés, un objet renommé n'est jamais cassé. Les bouts trop petits sont gardés pour la fois suivante.
- Une fenêtre (clic sur le Rat, ou depuis la vue du dessus) règle combien garder en réserve : poudre à canon, cartouches, bombes, TNT, et mousquets au niveau 2. Il prend les ingrédients dans l'entrepôt.
- Chaque jour, il rapporte un peu de ferraille et de guano (qui remplace le soufre pour la poudre).
- Nouveaux objets : mousquet de rat (garder le clic droit pour viser, lâcher pour tirer), cartouches, bombe de rat (elle blesse sans abîmer les blocs).
- Code : `village/Atelier.java`, `TravailRecuperateur.java`, `client/AtelierTerrierScreen.java`, `rat/ArmesRats.java` ; plans : `outils/village/atelier_terrier.py` ; objets : `outils/village/armes_rats.py` ; essai : `sorts=atelier`.
## Cité : la taverne et la maison de guilde
- **Taverne** (âge du Village, niveaux 1 à 5) : un habitant la tient, prend à manger à l'entrepôt sans le vider, cuit ce qui est cru et sert le soir. Les habitants viennent y dîner : cela les rend heureux, et chaque plat rapporte une pièce de cuivre au trésor. Une soirée à la taverne devient un besoin des notables.
- **Voyageurs** : ils arrivent à pied, s'installent à la taverne trois jours, et repartent. On peut en engager un pour la guilde ou le loger en ville.
- **Maison de guilde** (âge du Bourg, niveaux 1 à 5) : 3 à 10 aventuriers y dorment, s'y entraînent, et prennent la meilleure arme et le meilleur plastron de ses coffres.
- **Aventuriers** : six arts, cinq forces, un caractère, dix niveaux.
- **Missions** : 4 à 6 par jour, six sortes, du rang F au rang S. On choisit une équipe de 1 à 4, les chances s'affichent, l'équipe quitte la cité à pied et revient avec un rapport, des pièces et du butin. Un échec blesse, et peut tuer à partir du rang D. La réputation ouvre les rangs suivants.
- La fenêtre s'ouvre depuis la vue du dessus, ou d'un clic droit sur un voyageur, un aventurier ou le tenancier.

## Cité : les raids des gobelins, les murs et la défense
- **Raids** : à partir du Village, avec 5 habitants et une tour de garde finie, une bande de la Main Rouge attaque la cité un soir sur cinq à sept. Elle grandit avec l'âge, la population et les victoires : une vague au Village, deux au Bourg avec un capitaine, trois à partir de la Ville.
- Ils ne détruisent aucun bâtiment. Ils visent l'entrepôt et le trésor : chacun prend une pile et quelques pièces, puis s'enfuit. En tuer un rend ce qu'il emportait.
- Un raid ne vient que si le propriétaire est dans sa cité, et jamais en mode paisible. Le bouton « Raids : non » les arrête.
- La bande est annoncée une minute environ avant l'assaut, ou dès le matin avec un Veilleur à la Tour-lanterne.
- **Défense** : les gardes et les aventuriers se battent chacun à leur façon (lame, arc, magie, soin), la tour de garde tire des flèches, les autres habitants se mettent à l'abri.
- **Murs** : la palissade (bois) et le rempart (pierre), à partir du Bourg, se tracent comme une route. Une porte s'ouvre là où passe une route, sinon au milieu. Les portes se ferment pendant l'attaque. Les gobelins peuvent les enfoncer, et tout est réparé après.
- **Fenêtre « Défense »** dans la vue du dessus : état, force de la bande, défenseurs, portes, dernier combat, et un **exercice d'attaque** sans aucune perte.
- Victoire : une prime au trésor et des habitants plus heureux. Défaite : ils sont tristes quelque temps.
- Code : `village/Raids.java`, `Combat.java`, `Murs.java`, `client/VueScreen.java` ; essai : `sorts=raids`.

## Retours de test : armes et créatures
- **Mousquet** : on garde le clic droit 2 secondes pour charger (geste à l'écran, bruits de poudre, de balle et de baguette) ; la balle reste dans le canon même rangé, et le clic suivant tire. Accroupi, le tir est précis.
- **Griffes d'Igrogne** : bond toutes les 4 secondes.
- **Lance-dard** : les dards suivent la cible visée, qui s'illumine ; le 5e dard fait tout éclater.
- **Arc d'os** : les chaînes viennent au bout de 3 flèches, sur toute créature, et tiennent 8 secondes (4 sur un boss).
- **Épée d'oricron** : chaque coup bien chargé allume un éclat (5 au plus), le clic droit les libère en croissant. **Lance d'oricron** : elle se lance, transperce et revient.
- **Tenue de berger** : accroupi 2 secondes, on devient vraiment un mouton.
- **Yack des neiges** : il s'apprivoise, suit, attend et se monte. **Loup à corne** et **colibri** : leur maître les monte à main nue.
- **Pingouins** : plus d'œufs en cadeau, mais des nouveautés (plume, varech, fleur de givre, bouteille à la mer avec un petit mot…). Rends-lui son **beau galet** : il devient ton ami, te suit et fait deux fois plus de cadeaux.
- **Serpents** : la touche V est expliquée en montant (pont de glace, etc.).
- **Piquants** : trois quêtes d'histoire de plus ; un enfant du chef se choisit à 20 d'amitié au lieu de 25.

## Bâton d'architecte : la roue rapide (30 décembre)
- **Alt gauche maintenu** : une roue s'ouvre sans quitter le jeu. On pointe, on relâche. Les 9 outils au milieu, les opérations sur la sélection autour.
- Molette dans la roue : où les blocs se posent. Clic droit : le menu complet. Une pression brève : retour à l'outil d'avant.
- La touche se change dans les options, même pour un bouton de souris. Code : `batisseur/client/RoueArchitecte.java`.

## Images d'objet des insectes (30 décembre)

- **Bourdon, papillon, ver à soie et luciole** ont chacun leur image d'objet, au lieu de celle de l'abeille. La femelle se reconnaît : couronne pour la
  reine bourdon, petits œufs à côté pour les autres.

## Établi relié : on voit et on prend dans ses coffres (30 décembre)
- À droite de la grille, **tout le contenu des coffres reliés**, avec recherche et molette. Clic : une pile ; clic droit : un seul ; Maj : dans le sac.
  Un objet tenu à la souris, posé sur la liste, repart dans un coffre qui en a déjà.
- Bouton **« Que fabriquer ? »** sur les deux établis : le guide des crafts s'ouvre sur ce qui est faisable tout de suite (coffres compris pour l'établi relié).

## Fennecs : chasse sans pertes (30 décembre)
- **Chef** : son glaive ne met plus le feu aux bêtes à capturer. Aucun fennec n'achève une bête quand un trappeur est à 32 blocs.
- **Tirs** : flèches, bolas, harpons et jarres de braises du clan traversent les fennecs et leurs montures. La jarre des pirates
  brûle toujours sa cible, mais ne laisse plus de feu au sol.
- **Lézard de guerre sauvage** (et crapaud-tonnerre, libellule) : le trappeur le garde sous son filet même au corps à corps et chaque
  coup l'affaiblit d'au moins un huitième de sa vie. Les fennecs reçoivent un tiers des dégâts des bêtes qu'ils chassent. Ces montures vont
  toujours chez le marchand. Les fennecs n'y touchent pas si des lézards ou des grenouilles sont à 24 blocs.

## Cité : départ, pancartes, réglages sur place, alerte (31 décembre)
- **Départ** : trois habitants arrivent dès la pose de l'hôtel de ville, aident à le bâtir et y dorment (4 lits).
- **Lits** : tous les bâtiments ont les lits de la dimension. Ceux des cités déjà bâties sont remplacés.
- **Pancartes** : une devant chaque bâtiment fini, avec son nom et qui y habite ou y travaille. Cassée, elle ne revient qu'avec « Réparer ».
- **Réglages d'un bâtiment sur place** : clic droit sur sa pancarte, ou accroupi et mains vides sur un de ses blocs. Embaucher, libérer, améliorer,
  déposer les matériaux, réparer, et le bouton propre au bâtiment.
- **Véloria** s'installe à la maison de guilde (plus à l'hôtel de ville) : quêtes et missions. L'hôtesse de la Grande Guilde propose elle-même les
  quêtes du tableau, dont « Fonder sa cité ».
- **Vue du dessus** : les nuages sont cachés.
- **Alerte générale** hors raid : la cité mesure la menace, prévient, envoie gardes et aventuriers ensemble, abrite les autres. Les habitants
  courageux aident en dernier recours.

## Cité : retours de test (2 janvier)
- **Améliorer un bâtiment** : à la fin du chantier, tout bloc qui n'est pas dans le nouveau plan est enlevé (passages, fenêtres, portes). « Réparer » fait le
  même ménage sur un bâtiment déjà amélioré. Le contenu des coffres et des tiroirs est gardé, et un meilleur coffre posé par le joueur reste.
- **Entrepôt** : le garde-manger ne prend que la nourriture, les objets en plusieurs piles vont dans les tiroirs, le reste dans les coffres. Le magasinier range
  quand il n'a rien à ramasser. Niveaux 2 à 5 : coffres en cuivre, fer, or, mithril, et de vrais tiroirs.
- **Gobelins** : ils arrivent toujours dehors. Ils cassent une porte ou un mur, et les plus agiles grimpent. Fouiller l'entrepôt leur prend 15 secondes, avec une
  alerte. Ils ressortent à pied : aucun ne disparaît dans l'enceinte avec le butin. Ils arrivent à la hauteur de la cité, jamais au pied d'une falaise
  ou en haut d'une montagne s'il y a une meilleure place.
- **Étouffement** : un mur, une herse ou un chantier pousse ceux qui sont à sa place. Un habitant pris dans un bloc se dégage.
- **Désert et neige** : fermier et bûcheron posent de la terre là où rien ne pousse. Le pêcheur pêche plus vite et se contente d'une eau peu profonde.
- **Éleveur** : il nourrit les petits Abominotouffes, qui restent dans l'enclos sans suivre le joueur (une caresse, et ils le suivent). Il abat les bêtes en trop.
- **Lits de la mairie** : à l'étage dès le niveau 3. **Relais** : le coursier ramasse aussi ce qu'on dépose dans les coffres du relais.
- **Portes doubles** : deux portes posées côte à côte avec les gonds du même côté se corrigent et s'ouvrent ensemble.

## Montures, lance, colibri, lueur, tri et mousquet (2 janvier 2027)
- Les montures montées flottent et nagent au lieu de couler.
- Les dragons (dragon royal compris) et le moineau géant redécollent de l'eau en gardant Espace.
- Les montures volantes penchent dans les virages.
- Lance d'oricron : en vue extérieure (F5), elle reste pointée devant pendant qu'on l'arme.
- Colibri géant (et dragons qui aiment le miel) : tous les miels du mod sont acceptés.
- La lueur des « monstres » (Tour-lanterne, cloche, Yeux de nuit, tambour, papillon violet) ne touche plus les montures, les bêtes apprivoisées ni les peuples tranquilles.
- Le tri de l'inventaire fonctionne aussi en créatif (onglet inventaire : bouton ou clic molette).
- Mousquet : recharge en 1,2 seconde au lieu de 2, avec un indicateur sous le viseur (déplaçable avec la touche H).

## Aetheria : des missions qu'elle finit (2 janvier 2027)
- **Ligavox, page « Missions »** : « Miner » (des galeries régulières vers tous les minerais du chunk, sur 1, 4 ou 9 chunks et à la hauteur choisie),
  « Couper » (tous les arbres de la zone, et elle replante), « Récolter » (tout ce qui est mûr, et elle replante). Pause, reprise au bloc exact, avancement et durée.
- **Elle continue sans toi** : loin, dans une autre dimension, ou après avoir relancé le jeu. Elle se défend, puis reprend.
- **Mine** : elle bouche l'eau et la lave, comble les trous, prend les filons en entier et contourne les constructions. Il lui faut une vraie pioche, qui s'use :
  plus de diamant à mains nues.
- **Réserve de pierre** : 4 096 blocs qui ne prennent aucune place. Près de toi, elle te débarrasse de ta pierre (jamais celle de la barre rapide).
- **Silence** : elle ne parle que pour un danger, un sac plein, un outil cassé, une mission finie ou bloquée, ou pour répondre à un ordre. Réglable.
- **Minerais** : un contour de couleur sur ceux que vous avez vus, sans message. Les minerais cachés ne sont plus annoncés.
- Elle garde son butin dans son sac au lieu de remplir ton inventaire. Un coffre double compte en entier.

## Menu du royaume et carnet de la cité (2 janvier)
- **Menu du royaume** : touche **B** dans sa cité, clic sur l'hôtel de ville, ou bouton de la vue du dessus. Sept pages.
  - Aperçu : cinq cadrans (lits, métiers, nourriture, bonheur, défense), ce qu'il y a à faire maintenant avec un bouton pour le faire, la production du jour,
    le prochain âge et le conseil du bras droit.
  - Habitants : portraits, filtres (sans métier, sans lit, mécontents), fiche avec ce qui manque. On change de métier dans une liste, on libère, et
    « Montrer » fait briller l'habitant à travers les murs.
  - Bâtiments : niveau, qui y travaille, places vides. Filtre « À améliorer », prix comparé à ce que la cité possède, embauche en deux clics.
  - Réserves : tous les coffres réunis, recherche sans souci des accents, où l'objet est rangé, production des sept derniers jours.
  - Carnet : tout ce que les chantiers et les réserves attendent, et qui s'en occupe. Défense et Lois : attaques, impôt, décrets, trésor.
- **Carnet partagé** : les métiers le lisent. Celui qui fabrique ce qui manque travaille plus vite, et le magasinier passe chez lui en premier.
- **Dans la rue** : une petite bande donne l'état de la cité et une alerte au plus (déplaçable et masquable avec la touche H).
- **Enseignes** : un médaillon avec un objet au-dessus de chaque pancarte. Un clic sur la pancarte ouvre la fiche du bâtiment.
- **Vue du dessus** : une flèche montre le côté de la porte de chaque bâtiment posé.
- **Frontières** : plus de particules ni de bouton. Le ruban doré n'apparaît que pendant qu'on pose ou trace.

## Armure de bronze antique et échelle des armures (2 janvier 2027)
- **Armure de bronze** : nouveau modèle d'aventurier antique (crête rouge, une épaulière, jupon de cuir) et nouvelles icônes. Même recette, mêmes points.
- **Cœurs en plus** : chaque pièce en porte un quart (l'infobulle les montre). Tenue complète : bronze, samouraï, os de base et Faucheur 2 ;
  robe de nécromancien, squelettique, Briseur, Porte-Serment et Chevalier Maudit 4 ; guerrier nécromancien et roi des squelettes 6 ; givrelithe 8 (avant 3) ; oricron 12 (avant 0).
- **Dégâts reçus en moins**, tenue complète : squelettique et Maudit 5 %, guerrier 10 %, roi 20 %, givrelithe 25 % (avant 20), oricron 50 % (avant 0).
- **Ce qui baisse** : les armures de la Valse donnaient des potions cachées qui les rendaient plus fortes que l'oricron. Le roi passe de 12 cœurs, 8 cœurs jaunes et -60 %
  à 6 cœurs et -20 % ; le guerrier de 12 cœurs, 6 jaunes et Régénération III à 6 cœurs et Régénération I ; la robe de 8 cœurs et 4 jaunes à 4 cœurs ;
  la squelettique de 6 cœurs et 8 jaunes à 4 cœurs ; l'os de base de 6 cœurs jaunes à 2 cœurs.
- Les armures des chevaliers comptent comme des armures de la Valse face aux boss. Les cœurs en plus ne se perdent plus à la reconnexion.
- Papillon inchangée : vol illimité, peu de protection, 3 cœurs en moins. Tout se règle dans `equilibre/Armures.java`.

## Gardes : infirmerie, niveaux et équipement (2 janvier 2027)
- **Infirmerie** (nouveau bâtiment, âge du Village, deux niveaux : quatre puis huit lits) : un habitant, un garde ou un aventurier qui devrait mourir est
  seulement assommé. Il se remet dans un lit en 15 minutes, plus vite avec un soigneur et des remèdes dans l'entrepôt (pomme dorée, miel, potion).
- **Niveaux** : un garde gagne de l'expérience en combattant, en repoussant un raid et un peu chaque jour (niveau 20 au plus). Plus de vie, des coups plus
  forts, et dès le niveau 10 un coup qui touche plusieurs ennemis.
- **Équipement** : les gardes portent vraiment les armures et les armes, celles du mod comprises, et cela se voit sur eux. Clic droit sur un garde : sa fenêtre.
  La tour prête une tenue de base selon son niveau. Un arc ou une arbalète en fait un tireur.
- **Combat** : les coups de plusieurs défenseurs sur le même ennemi comptent tous (avant, la plupart étaient perdus).
