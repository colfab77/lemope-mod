# Gobelins et hobgobelins (clan de la Main Rouge)

Modèles validés par le propriétaire le 22 décembre 2026, en jeu (code : paquet `gobelin/`).

- `fabriquer.py` : refait tout (geo, textures, lueurs, animations, oreille et icône), depuis la racine du dépôt.
- `gobelins.py` : les 8 castes (`RANGS`) ; `corps_gobelins.py`, `formes_gobelins.py` : corps et pièces ;
  `matieres_gobelins.py` : textures et teintes de peau (`ROBES`) ; `anim_gobelins.py` : animations.
- Aperçus : `python3 outils/gobelins/voir.py DOSSIER clan portraits vues:roi anim:larbin/walk,attack`.
- Le moment de l'impact de chaque coup est recopié dans `Gobelin.java` et `RoiGobelin.java` (`delaiCoup`, `preparer`) :
  à corriger aussi si une animation change de rythme.
