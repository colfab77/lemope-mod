"""Reprend les vues des planches epiques (outils/epique/voir.py), sans confusion de nom de module."""
import importlib.util
import os
import chemins_egypte

_s = importlib.util.spec_from_file_location('voir_epique', os.path.join(chemins_egypte.ICI, '..', 'epique', 'voir.py'))
_m = importlib.util.module_from_spec(_s)
_s.loader.exec_module(_m)
peint, vue, joueur, planche, sexe, FOND, POLICE = _m.peint, _m.vue, _m.joueur, _m.planche, _m.sexe, _m.FOND, _m.POLICE
