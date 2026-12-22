# Recette d'un beau dragon

Pour le prochain fil qui crée ou refait un dragon, un serpent ou une grande monture. C'est la méthode des modèles que le propriétaire a
validés (terre, lumière, fleur, tarasque, nocturne, long, phénix, cocatrix, serpents, Sombrevol).

## 1. Le goût à viser
- « Hard fantasy, heroic fantasy, épique ». **Anguleux**, pas arrondi : arêtes, plaques, épines, griffes nettes. Référence du mod : Aetheria.
- Une idée forte par bête, lisible en ombre chinoise (la collerette du fleur, les oreilles du Sombrevol). Le reste la sert.
- Partir de l'animal réel : comment il s'appuie, où sont ses coudes, comment il replie ses ailes. Le vieux Sombrevol était raté parce que ses
  ailes repliées ne posaient nulle part.
- Pas un énième dragon : une chouette a des gestes, des sons et des effets de chouette.
- Taille juste : dragons montables 2,5 à 4 blocs au dos ; un petit compagnon reste plus petit que le joueur.

## 2. Les fichiers
| Quoi | Où |
|---|---|
| Un modèle par fichier (`NOM`, `construire()`) | `terre.py`, `fleur.py`, `sombrevol.py`… |
| Formes communes (corps, pattes, cou, ailes, selle) | `formes_quadrupedes.py`, `formes_serpents.py` |
| Matières (écailles, poil, cuir, os, feuille) | `matieres_serpents.py` |
| Animations | `anim_quadrupedes.py`, `anim_volants.py`, `anim_sombrevol.py`, `anim_serpents.py` |
| Aperçus | `voir.py`, `voir_poses.py`, `voir_poses_dragons.py` |
| Fabrication dans le mod | `python3 outils/serpents/fabriquer_dragons.py <nom>` |

Partir du modèle validé le plus proche et changer la silhouette, pas seulement les couleurs. `sombrevol.py` et `anim_sombrevol.py` sont les
meilleurs exemples pour une bête à ailes, `fleur.py` et `terre.py` pour un quadrupède.

## 3. Le modèle, dans l'ordre
1. **Silhouette** : colonne en 5 à 8 tronçons qui changent de largeur, cou courbé, poitrail large, taille fine, cuisses fortes.
2. **Os** : un os par partie qui bouge. Ailes en 3 segments, un os par doigt et par membrane. Mâchoire, langue, oreilles, queue (5 os ou plus).
3. **Tête** : c'est là qu'on regarde. Museau en plusieurs volumes, arcade qui couvre l'œil, dents séparées, intérieur de gueule, yeux lumineux.
4. **Détail en couches** : volume, puis plaques ou poils inclinés, puis épines et bijoux. De 500 à 1 200 cubes.
5. **Matières** : 3 à 5 tons par matière, plus sombre dessous, usure, une couleur d'accent rare. Jamais d'aplat ni de bruit uniforme.
6. **Selle** : ajustée au dos, sangles qui font le tour du ventre, assise de la largeur du joueur. Os `selle`, retiré du modèle `_sauvage`.
7. **Robes** : 5 variantes au plus (`ROBES`), vraiment différentes.

## 4. Les animations
- Noms attendus : ceux que fabrique `anim_quadrupedes.py` (`idle`, `walk`, `run`, `sit`, `fly`, `hover`, `glide`, `breath`, `buffet`, morsure,
  mort…). Copier la liste d'un dragon voisin et n'en oublier aucun.
- **Les pieds restent plantés** : cinématique inverse (on donne le point au sol, le calcul trouve les angles). En marche, le pied posé recule
  à la vitesse du corps.
- Rien ne bouge en même temps : la queue, le cou et le bout des ailes suivent avec un retard (décalage de phase).
- Un coup : préparation lente, frappe rapide, léger dépassement, retour. Une mort dure moins d'une seconde (0,95 s) et finit à plat ; mettre
  alors `getDeathMaxRotation` à 0 dans le rendu.
- Pistes échantillonnées (8 clés et plus) en **linéaire** (`anims.lisser`), sinon la bête avance par saccades.
- Sens des angles : +Y vers le haut, avant vers −Z, rotation Rz·Ry·Rx, rx > 0 redresse le corps.
- Ailes membranées repliées : resserrer les doigts et réduire l'os de membrane (piste `ech`), sinon elle traverse le sol.

## 5. Regarder avant de montrer
- Rendre repos, marche (4 temps), assis, vol (haut et bas du battement), sur place, attaque, mort ; de face, de profil et de trois quarts.
- Vérifier : point le plus bas entre 0 et −5 pixels au repos, rien qui traverse le corps, œil visible, selle posée.
- Placer un **joueur assis** dans l'aperçu. Hauteur de ses hanches en jeu ≈ `hauteurSelle()` + 0,35 bloc, donc
  `hauteurSelle()` = dessus de l'assise − 0,35.
- Corriger 3 ou 4 fois avant de montrer. Montrer une planche PNG au propriétaire et attendre son accord avant la mise en jeu.

## 6. La mise en jeu
- Classe dans `legendes/`, qui étend `DragonFeu` (souffle, vol) ou `DragonPattes` (terrestre, peut voler avec `peutVoler()`).
- À régler : `hauteurSelle`, `avantSelle`, `bouche`, `vitesseSol`, `vitesseVol`, nourriture, sons (`sonElan`, `sonFrappe`, cris), particules.
- Taille de la zone touchable (`DragonsLegendaires`) : proche du corps du modèle, sans les ailes.
- Œuf : une ligne dans `OeufsDragons.Espece` et dans `outils/oeufs_dragons/fabriquer.py`.
- **Rare** : un repaire par grande zone (`DragonPattes.repaire`), jamais une apparition libre.
- `lang/en_us.json`, page du guide, `CHANGEMENTS.md`. Puis compilation, test serveur, et essai visuel `dragons` si l'aspect en jeu est douteux.
