# Les corbeaux pillards et le Fumecorbeau

- `fabriquer.py` : exporte modèles, textures, animations et icônes dans le mod (`python3 outils/corbeaux/fabriquer.py`, depuis la racine).
- `apercus.py` : planches (`python3 outils/corbeaux/apercus.py DOSSIER peuple`, `corbeau`, `cavaliers`, `rangs`, ou un geste : `anim:roi/attack`, `anim:fumecorbeau/vol`, `anim:selle:harponneur/tir`).
- `pillard.py` : les quatre rangs. `corbeau_geant.py` : le Fumecorbeau et son harnais. `poses.py` : poses de garde et en selle.
- `anim_corbeaux.py` : animations (classe `Rang` des pandas, l'arme garde son inclinaison). `matieres_corbeaux.py` : matières et plumages.

Code du jeu : `src/main/java/net/mcreator/lemopemod/corbeau/`. Les instants où les coups portent (`coups()`) suivent les animations.
