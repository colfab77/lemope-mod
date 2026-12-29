# Peuples de la cité : versions village des espèces du mod

- `rat_cite.py` (Récupérateur), `fennec_cite.py` (Maître de caravane), `porcin_cite.py` (Maître fumeur), `tortue_cite.py` (Alchimiste du lotus).
- Planches : `python3 outils/peuples_cite/planches.py DOSSIER [rat fennec porcin]`, tortue : `python3 outils/peuples_cite/tortue_cite.py sortie.png`. Chaque modèle est tiré dans son propre processus (`tirer.py`), car les boîtes à outils des espèces ont des modules du même nom.
- Les quatre nouvelles espèces (Arachnes, Encriers, Veilleurs, Lièvres) sont dans `outils/aubains/especes.py`, planches : `python3 outils/aubains/apercus3.py DOSSIER`.
- Rôles et bâtiments : `/mnt/project-files/a_faire/peuples_cite.md`.
- En jeu : `python3 outils/peuples_cite/fabriquer.py` écrit modèles, textures et animations (`anim_peuples.py`) des huit peuples, dans l'ordre de `village/Apparence.java`.
