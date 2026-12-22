# Le peuple des pandas et le grand tigre blanc

- `fabriquer.py` : exporte modèles, textures, animations et icône dans le mod (`python3 outils/pandas/fabriquer.py`, depuis la racine).
- `voir.py` : planches d'aperçu (`python3 outils/pandas/voir.py DOSSIER peuple`, `tigre`, `cavalier`, un rang, ou `anim:sentinelle/attack_lance`).
- `panda.py` : les cinq rangs (forme, tenue, arme, pose de garde). `tigre.py` : le tigre (`feu` = version aux ailes de feu, pas encore en jeu)
  et son harnais : os `harnais` = selle seule, os `harnais_*` = harnais de guerre.
- `anim_pandas.py` : animations ; l'arme est réorientée à chaque clé pour rester dans la main avec la bonne inclinaison.
- `matieres_pandas.py` : matières (bambou, soie, laque, jade, robe du tigre).

Code du jeu : `src/main/java/net/mcreator/lemopemod/panda/`. Les instants où les coups portent (`coups()`) suivent les animations.
