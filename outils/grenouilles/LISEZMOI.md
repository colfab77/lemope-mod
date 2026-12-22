# Peuple des grenouilles et crapauds

Modèles validés par le propriétaire le 22 décembre 2026. En jeu : paquet `grenouille/`.

    python3 outils/grenouilles/fabriquer.py        (tout régénérer)

Peuple frère des lézards (`outils/lezards/`) : eux ont le soleil, l'or et les plumes ; ici la lune, la nacre,
le bronze vert-de-gris et les plantes d'eau.

- `homme_grenouille.py` : les 6 rangs (`RANGS`). Mêmes noms d'os que les lézards, sans la queue, plus `gorge` et `orteils`.
- `libellule.py` : la libellule géante. Niveau 0 nue, 1 selle, 2 harnais de guerre, 3 tout (pour la texture commune). `SIEGE` = place du cavalier.
- `matieres_grenouilles.py` : textures et robes (`ROBES`, `LIBELLULES` ; les robes de chaque rang sont dans `fabriquer.py`), toutes en découpe franche (pas de transparence partielle).
- Aperçus : `python3 outils/grenouilles/voir.py DOSSIER clan libellule libellule_vues freres vues:reine`.
- Planches montrées : `/mnt/project-files/grenouilles/v1/`.
- `anim_grenouilles.py` : un fichier d'animations par rang. On place le bassin et les pieds, les jambes sont calculées ;
  `arme()` garde l'arme dans la direction voulue. Chaque geste a une version `_haut` (haut du corps seul : en marchant ou en selle).
- Voir une animation : `python3 outils/grenouilles/voir.py DOSSIER gestes:reine/attack,sort,walk`.
