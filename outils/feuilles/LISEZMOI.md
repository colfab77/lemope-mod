# Peuple des feuilles et clan des champignons

- `python3 outils/feuilles/fabriquer.py [NOM…] [objets]` : modèles, textures, animations et images des objets (depuis la racine).
- `python3 outils/feuilles/voir.py anim:NOM/idle,walk,attack` : planche d'aperçu des animations.
- `anim_feuilles.py` : les animations. Les instants d'impact sont repris en ticks dans le code (`feuille/`, méthodes `delaiCoup` et `preparer`) :
  si une animation change de rythme, changer les deux.
- `montures.py` : hauteur des selles, reprise dans `feuille/MontureFeuille.java` (`assise`, `recul`).
