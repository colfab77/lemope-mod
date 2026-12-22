# Peuple des lézards

Modèles validés par le propriétaire le 22 décembre 2026, en jeu (code : paquet `lezard/`).

- `fabriquer.py` : refait tout (geo, textures, lueurs, animations), depuis la racine du dépôt.
- `homme_lezard.py` : les 6 rangs ; `crapaud.py` : le crapaud-tonnerre ; `hydre.py` : le boss à 5 têtes ;
  `monture_lezard.py` : le lézard de guerre, variante du lézard à collerette de `outils/fennecs/lezard.py` (mêmes os).
- Montures : niveau 0 nu, 1 selle, 2 harnais de guerre (« _selle_coffre » en jeu). Les pièces du harnais s'ajoutent
  toujours après le corps : les trois fichiers partagent la même texture.
- `matieres_lezards.py` : textures et robes (`ROBES`). `anim_lezards.py` : animations.
- Aperçus : `python3 outils/lezards/voir.py DOSSIER clan crapaud hydre hydre_vues monture vues:empereur
  anim_homme:jaguar/walk,run anim_monture:cri anim_crapaud:attack anim_hydre:morsure,souffle`.
- `SIEGE` (hauteur de l'assise) et la hauteur du bassin de chaque rang sont recopiées dans `MontureLezard.java` et
  `HommeLezard.java` : à corriger aussi si le modèle change de taille.
