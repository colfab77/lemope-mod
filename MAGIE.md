# La magie du mod : audit et idées

Fichier de travail : où en est la magie, ce qui existe, et les idées de colfab77 pour la suite (à ne pas coder tout de suite).

## 1. Les modes de magie qui existent

- **Magie élémentaire** (Grimoire des Arcanes) : 9 éléments (Eau, Air, Terre, Feu, Obscur, Lumière, Plante, Foudre, Glace), 10 sorts chacun, 4 rangs (Novice, Adepte, Maître, Ultime). Mana stocké dans le grimoire, roue de 10 sorts (touche Z), lancer (C), sort précédent/suivant (X / V).
  - Apprentissage : parchemins (Novice), parchemins anciens (Adepte, Maître, il faut 2 sorts du rang d'avant), pages légendaires sur les grands boss (Ultime).
  - Affinité : chaque élément pratiqué réduit son coût en mana (maîtrise).
  - Puissance selon le lieu : ex. le feu plus fort au soleil, au désert et au Nether, plus faible sous la pluie.
  - Depuis les tests en jeu : **plus de recharge** (seulement ½ s pour ne pas lancer deux fois d'un coup) et **plus de réactif** (essence, cristal). Le mana seul limite. Les anciennes valeurs sont gardées dans le code (`rechargeOrigine`, `reactifOrigine`) et dans le tableau ci-dessous.
- **Nécromancie** (bâton nécromancien) : livres de sorts rangés dans une roue de 4 emplacements (touche R) + un sort fixe au maj + clic droit. **Forge des sorts** à l'autel (bouton Forger) : 1 forme + 1 ou 2 effets + des rites, sur 5 cases, gravés dans un Grimoire forgé.
  - Code : `sort/forge/`. `GlypheNecro` (les glyphes, leurs prix), `Recette` (règles, mana, recharge), `SortsNecro` (le moteur), `client/SortNecroRendu` (le dessin).
  - Ajouter un glyphe : une ligne **à la fin** de `GlypheNecro` (l'ordre est sauvegardé), son effet dans `SortsNecro`, son symbole dans `outils/necromancie/fabriquer.py`.
  - Les 6 livres de combat utilisent le même moteur (`SortsNecro.ANCIENS`). Les livres d'invocation gardent leur code.
  - Essai visuel : `essai-visuel.yml` avec `sorts=necro`.

## 2. Types de sorts

| Type | Nombre |
|---|---|
| Attaque | 25 |
| Mobilité / vision | 15 |
| Météo / temps | 13 |
| Défense | 12 |
| Invocation | 10 |
| Utilitaire | 8 |
| Soin / soutien | 7 |

Le type est classé d'après le nom et la description (approximatif).

## 3. Formes d'effets (comment un sort se montre)

Rayon, orbe (projectile), cercle au sol, colonne, nappe (vague, mur de flammes), bulle, aura, souffle (cône), ailes, créature en blocs (golem, titan, ent, double), blocs temporaires (murs, piliers, glace, ronces) qui reviennent à l'état d'origine, effets de potion, météo et heure, secousse de caméra, sons.

## 4. Tous les sorts

### Eau

| # | Sort | Rang | Mana | Recharge d'origine | Réactif d'origine | Type | Effet |
|---|---|---|---|---|---|---|---|
| 1 | Fouet d'eau | Novice | 10 | 1.5 s | - | Météo / temps | Repousse le monstre visé (accroupi : l'attire). Il faut de l'eau à 5 blocs, ou la pluie. |
| 2 | Source vive | Novice | 8 | 1 s | - | Utilitaire | Arrose la terre labourée en 5x5, remplit un chaudron, éteint le feu visé. |
| 3 | Bulle d'air | Novice | 15 | 20 s | - | Défense | Respirer et voir clair sous l'eau pendant 1 minute. |
| 4 | Vague | Adepte | 40 | 8 s | - | Attaque | Une vague roule devant toi, emporte les monstres et éteint les flammes. La lave touchée devient pierre. |
| 5 | Marche sur les flots | Adepte | 35 | 10 s | - | Mobilité / vision | Marcher sur l'eau et nager vite pendant 30 secondes. |
| 6 | Appel de la pluie | Adepte | 60 | 2 min | essence | Météo / temps | Fait pleuvoir 5 minutes (les cultures aiment, la foudre aussi). S'il pleut déjà, chasse les nuages et ramène le beau temps. |
| 7 | Geyser | Maître | 75 | 25 s | - | Mobilité / vision | Une colonne d'eau projette les monstres en l'air. Accroupi : c'est toi qui t'envoles. |
| 8 | Bulle-prison | Maître | 90 | 40 s | essence | Défense | Enferme le monstre visé dans une bulle qui flotte : il se noie. |
| 9 | Marée de soin | Maître | 100 | 50 s | essence | Soin / soutien | Soigne toi et tes alliés autour, retire le feu et le poison. |
| 10 | Grande Marée | Ultime | 180 | 20 min | cristal | Attaque | ULTIME : une vague géante inonde 20 blocs autour de toi, puis l'eau se retire. |

### Air

| # | Sort | Rang | Mana | Recharge d'origine | Réactif d'origine | Type | Effet |
|---|---|---|---|---|---|---|---|
| 1 | Bond du vent | Novice | 10 | 2 s | - | Mobilité / vision | Un grand saut porté par le vent, sans dégâts de chute. |
| 2 | Bourrasque | Novice | 15 | 3 s | - | Utilitaire | Un cône de vent repousse les monstres et renvoie les flèches. |
| 3 | Plume | Novice | 10 | 10 s | - | Attaque | Tu tombes doucement pendant 30 secondes. |
| 4 | Manteau de vent | Adepte | 40 | 20 s | - | Attaque | Pendant 12 secondes, le vent dévie les flèches et projectiles. |
| 5 | Course du zéphyr | Adepte | 35 | 30 s | - | Mobilité / vision | Grande vitesse et sauts plus hauts pendant 30 secondes. |
| 6 | Tourbillon | Adepte | 55 | 25 s | essence | Attaque | Un tourbillon avance, aspire les monstres légers et te ramène les objets au sol (récoltes !). |
| 7 | Ailes du vent | Maître | 80 | 40 s | - | Mobilité / vision | Vol plané pendant 30 secondes : regarde où tu veux aller. |
| 8 | Vide d'air | Maître | 90 | 40 s | essence | Mobilité / vision | Retire l'air autour du monstre visé : il étouffe, et s'il vole, il tombe. |
| 9 | Courant ascendant | Maître | 70 | 1 min | - | Mobilité / vision | Une colonne de vent d'une minute fait monter ce qui y entre. |
| 10 | Ouragan du Simoun | Ultime | 180 | 20 min | cristal | Mobilité / vision | ULTIME : un ouragan t'entoure, soulève les monstres, bloque les flèches, et tu voles librement 20 secondes. |

### Terre

| # | Sort | Rang | Mana | Recharge d'origine | Réactif d'origine | Type | Effet |
|---|---|---|---|---|---|---|---|
| 1 | Muraille | Novice | 15 | 4 s | - | Défense | Un mur jaillit du sol (fait de sable, pierre, neige... selon le sol), puis s'effondre. |
| 2 | Sillons | Novice | 10 | 1 s | - | Attaque | Laboure la terre en 5x5 d'un coup. |
| 3 | Sens de la pierre | Novice | 20 | 20 s | - | Attaque | Voir les minerais à travers 10 blocs pendant 20 secondes. |
| 4 | Poing de roche | Adepte | 30 | 3 s | - | Attaque | Lance un rocher arraché au sol. |
| 5 | Pilier | Adepte | 30 | 8 s | - | Défense | Un pilier te soulève (jusqu'à 10 blocs), puis s'effondre. |
| 6 | Sables mouvants | Adepte | 50 | 20 s | essence | Attaque | Une zone qui enlise et blesse les monstres. |
| 7 | Peau de pierre | Maître | 75 | 45 s | - | Défense | Grosse résistance pendant 20 secondes, mais tu es plus lent. |
| 8 | Séisme | Maître | 100 | 45 s | essence | Mobilité / vision | Une onde de choc fait sauter et étourdit les monstres autour. |
| 9 | Gardien de terre | Maître | 110 | 1.5 min | essence | Invocation | Un golem fait du sol se lève et combat pour toi pendant 1 minute. |
| 10 | Réveil du Titan | Ultime | 200 | 20 min | cristal | Invocation | ULTIME : un golem géant de 7 blocs sort de terre et écrase tes ennemis. |

### Feu

| # | Sort | Rang | Mana | Recharge d'origine | Réactif d'origine | Type | Effet |
|---|---|---|---|---|---|---|---|
| 1 | Étincelle | Novice | 5 | 0.5 s | - | Attaque | Allume à distance : feu de camp, TNT, portail du Nether. Brûle un peu le monstre visé. |
| 2 | Trait de flamme | Novice | 12 | 1 s | - | Attaque | Une boule de feu. |
| 3 | Chaleur intérieure | Novice | 15 | 30 s | - | Attaque | Une aura de braises : la neige et la glace fondent, et les créatures qui t'approchent prennent feu (3 minutes). |
| 4 | Mur de flammes | Adepte | 35 | 12 s | - | Défense | Une ligne de feu brûle ce qui la traverse (ne brûle pas les blocs). |
| 5 | Forge ardente | Adepte | 30 | 5 s | essence | Utilitaire | Cuit d'un coup ce que tu tiens en main (8 aliments ou minerais). |
| 6 | Peau de braise | Adepte | 45 | 40 s | - | Défense | 30 s : tu ne crains pas le feu et ceux qui te frappent brûlent. |
| 7 | Souffle du dragon | Maître | 70 | 20 s | - | Attaque | Tu craches un torrent de flammes pendant 3 secondes. |
| 8 | Météore | Maître | 100 | 30 s | essence | Attaque | Une boule de feu tombe du ciel sur le bloc visé (ciel ouvert). |
| 9 | Renaissance du phénix | Maître | 110 | 20 min | essence | Invocation | Pendant 5 minutes, si tu meurs, tu renais dans les flammes. |
| 10 | Cœur du volcan | Ultime | 200 | 20 min | cristal | Météo / temps | ULTIME : une pluie de météores, le sol devient magma (puis redevient normal). |

### Obscur

| # | Sort | Rang | Mana | Recharge d'origine | Réactif d'origine | Type | Effet |
|---|---|---|---|---|---|---|---|
| 1 | Voile d'ombre | Novice | 10 | 10 s | - | Défense | Invisible 15 s, les monstres te perdent. Seulement dans l'ombre (lumière 7 ou moins). |
| 2 | Souffle-torche | Novice | 8 | 10 s | - | Utilitaire | Éteint torches, lanternes et feux de camp autour pendant 30 secondes. |
| 3 | Yeux de la nuit | Novice | 15 | 20 s | - | Météo / temps | Vision de nuit, et les monstres proches brillent à travers les murs. |
| 4 | Pas de l'ombre | Adepte | 30 | 6 s | - | Mobilité / vision | Te téléporte derrière le monstre visé. Seulement dans le noir. |
| 5 | Mains d'ombre | Adepte | 40 | 15 s | - | Attaque | Des mains d'ombre sortent du sol et retiennent les monstres. Plus il fait noir, plus elles serrent. |
| 6 | Nuit noire | Adepte | 55 | 25 s | essence | Météo / temps | Aveugle les monstres autour : ils perdent leur cible. |
| 7 | Double d'ombre | Maître | 70 | 40 s | - | Invocation | Un double de toi attire les monstres 15 s, pendant que tu disparais. |
| 8 | Drain d'ombre | Maître | 85 | 30 s | essence | Mobilité / vision | Vole la vie du monstre visé pendant 3 secondes. Deux fois plus fort dans le noir complet. |
| 9 | Appel de la nuit | Maître | 100 | 2 min | essence | Météo / temps | Rituel de 8 secondes (reste dans le cercle) : la nuit tombe. |
| 10 | Éclipse | Ultime | 180 | 20 min | cristal | Météo / temps | ULTIME : 60 s d'éclipse : les monstres ne te voient plus et tes sorts d'ombre sont gratuits. |

### Lumiere

| # | Sort | Rang | Mana | Recharge d'origine | Réactif d'origine | Type | Effet |
|---|---|---|---|---|---|---|---|
| 1 | Lueur | Novice | 8 | 5 s | - | Météo / temps | Un feu follet t'éclaire 5 minutes (accroupi : il reste sur place, pour un champ la nuit). |
| 2 | Soin mineur | Novice | 12 | 4 s | - | Soin / soutien | Soigne un peu toi, ou l'allié que tu vises. |
| 3 | Éclat aveuglant | Novice | 15 | 10 s | - | Attaque | Un flash aveugle les monstres proches et les fait fuir. |
| 4 | Lance solaire | Adepte | 30 | 3 s | - | Invocation | Un rayon de lumière. Double dégâts aux morts-vivants. |
| 5 | Purification | Adepte | 40 | 20 s | essence | Soin / soutien | Retire les mauvais effets à toi et tes alliés, et brûle les morts-vivants autour. |
| 6 | Égide | Adepte | 45 | 30 s | - | Défense | Un bouclier doré absorbe les coups pendant 20 secondes. |
| 7 | Sanctuaire | Maître | 80 | 1 min | - | Soin / soutien | Une zone qui soigne tes alliés et brûle les morts-vivants pendant 15 secondes. |
| 8 | Appel de l'aube | Maître | 100 | 2 min | essence | Météo / temps | Rituel de 8 secondes (reste dans le cercle) : le jour se lève. |
| 9 | Ailes de lumière | Maître | 100 | 1 min | essence | Mobilité / vision | Des ailes de lumière : tu voles librement pendant 12 secondes. |
| 10 | Jugement solaire | Ultime | 200 | 20 min | cristal | Soin / soutien | ULTIME : une colonne de lumière tombe du ciel, détruit les morts-vivants et soigne les alliés. De jour. |

### Plante

| # | Sort | Rang | Mana | Recharge d'origine | Réactif d'origine | Type | Effet |
|---|---|---|---|---|---|---|---|
| 1 | Croissance | Novice | 10 | 2 s | - | Utilitaire | Les cultures en 5x5 poussent d'un stade. |
| 2 | Lianes | Novice | 12 | 4 s | - | Attaque | Des lianes immobilisent le monstre visé (2 fois plus longtemps sur l'herbe). |
| 3 | Floraison | Novice | 10 | 5 s | - | Utilitaire | Fleurs et herbes poussent autour, avec une chance de graines du mod. |
| 4 | Sève de soin | Adepte | 35 | 15 s | - | Soin / soutien | Un soin lent qui nourrit aussi. |
| 5 | Pousse d'arbre | Adepte | 30 | 10 s | essence | Utilitaire | La pousse visée devient un arbre adulte d'un coup (arbres fruitiers aussi). |
| 6 | Spores | Adepte | 45 | 20 s | - | Attaque | Des champignons sortent du sol et empoisonnent les monstres. |
| 7 | Mur de ronces | Maître | 75 | 30 s | - | Défense | Un mur d'épines qui blesse et ralentit, puis se fane. |
| 8 | Bénédiction des moissons | Maître | 100 | 2 min | essence | Soin / soutien | 30 min : ton champ (15x15) pousse 2 fois plus vite et ses plantes gagnent +1 en récolte. |
| 9 | Plante carnivore | Maître | 100 | 45 s | essence | Invocation | Une plante carnivore géante pousse et dévore les monstres pendant 1 minute. |
| 10 | Éveil de la forêt | Ultime | 200 | 20 min | cristal | Invocation | ULTIME : un ent, arbre vivant, sort de terre et combat ; fleurs et herbes couvrent la zone. |

### Foudre

| # | Sort | Rang | Mana | Recharge d'origine | Réactif d'origine | Type | Effet |
|---|---|---|---|---|---|---|---|
| 1 | Décharge | Novice | 8 | 1 s | - | Invocation | Choc au contact qui étourdit. Double sur une cible mouillée. |
| 2 | Courant | Novice | 5 | 1 s | - | Utilitaire | Actionne à distance le levier, bouton, porte ou trappe visé. |
| 3 | Trait d'éclair | Novice | 15 | 1.5 s | - | Attaque | Un éclair rapide en ligne droite. |
| 4 | Survolté | Adepte | 35 | 30 s | - | Météo / temps | Vitesse et attaque rapide pendant 20 s (40 s sous l'orage). |
| 5 | Chaîne d'éclairs | Adepte | 45 | 8 s | - | Météo / temps | Saute de monstre en monstre (4 cibles, 8 sous l'orage). |
| 6 | Champ statique | Adepte | 55 | 25 s | essence | Attaque | 15 s : les monstres qui t'approchent prennent un choc. Plus fort dans l'eau. |
| 7 | Éclair appelé | Maître | 80 | 20 s | - | Attaque | Un vrai éclair tombe sur le bloc visé (creeper chargé, cochon changé...). |
| 8 | Boule de foudre | Maître | 90 | 30 s | essence | Attaque | Une boule lente électrise tout sur son passage. |
| 9 | Pas de l'éclair | Maître | 70 | 15 s | - | Mobilité / vision | Un bond de 15 blocs à la vitesse de l'éclair, qui électrise sur le chemin. |
| 10 | Colère du Dieu-Dragon | Ultime | 200 | 20 min | cristal | Météo / temps | ULTIME : l'orage éclate et la foudre frappe tes ennemis autour. |

### Glace

| # | Sort | Rang | Mana | Recharge d'origine | Réactif d'origine | Type | Effet |
|---|---|---|---|---|---|---|---|
| 1 | Éclat de givre | Novice | 10 | 1 s | - | Attaque | Un éclat de glace qui blesse et ralentit. |
| 2 | Pas gelé | Novice | 15 | 20 s | - | Mobilité / vision | 30 s : l'eau gèle sous tes pieds. |
| 3 | Patinoire | Novice | 12 | 8 s | - | Mobilité / vision | Le sol visé devient de la glace glissante pendant 10 secondes. |
| 4 | Prison de givre | Adepte | 40 | 15 s | - | Défense | Enferme le monstre visé dans la glace (2 fois plus longtemps s'il est mouillé). |
| 5 | Pluie de stalactites | Adepte | 50 | 15 s | - | Météo / temps | Des pics de glace tombent du ciel sur la zone visée. |
| 6 | Armure de givre | Adepte | 50 | 40 s | essence | Défense | 30 s : absorbe les coups, et ceux qui te frappent sont gelés. |
| 7 | Blizzard | Maître | 85 | 45 s | - | Attaque | Une tempête de neige : dégâts, lenteur, on n'y voit plus rien. |
| 8 | Sentinelle de givre | Maître | 100 | 1 min | essence | Invocation | Un golem de neige renforcé tire des éclats de glace pendant 1 minute. |
| 9 | Souffle glacial | Maître | 110 | 45 s | essence | Attaque | Un cône de froid gèle l'eau, change la lave en obsidienne et fige les monstres. |
| 10 | Ère glaciaire | Ultime | 200 | 20 min | cristal | Invocation | ULTIME : 60 s d'hiver autour de toi, puis l'esprit du Grand Yéti frappe le sol. |

## 5. Constat après les tests (décembre 2026)

- Comparé aux mods de référence (Electroblob's Wizardry, Iron's Spells 'n Spellbooks, Astral Sorcery), les sorts sont **trop gentils** : beaucoup de sorts Adepte ont une puissance de Novice, et les Ultimes ne sont pas assez spectaculaires.
- La recharge faisait doublon avec le mana : retirée. Le cristal des Ultimes aussi.

## 6. Idées pour plus tard (ne pas coder maintenant)

- **Sorts ultra puissants et cinématiques**, comme les mods de magie actuels : caméra, longues animations, destruction à grande échelle, vrais moments « boss ».
- **Revoir la puissance vers le haut**, rang par rang, en comparant avec les références.
- **Beaucoup plus de sorts** : à terme plus de 400. Le grimoire tourne déjà les pages quand un élément a plus de 10 sorts.
- **Équipement de mage** : tenues, artefacts, objets, améliorations du livre (plus de sorts dedans, plus de mana stocké, meilleure régénération).
- **Nécromancie** : la forge est faite ; il reste les livres d'invocation à rendre plus spectaculaires.
- **Gardiens, plante carnivore, éveil de la forêt** : de vrais modèles (golems) au lieu des créatures en blocs.
- **Sorts des peuples** : nains (terre, runes, forge, bière), elfes (élémentaires, forêt, se cacher en bloc de forêt, invoquer des montures).
