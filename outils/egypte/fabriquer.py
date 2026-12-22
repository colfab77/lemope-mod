"""Fabrique le peuple d'Egypte en jeu : modeles, textures (et lueurs), animations.
    python3 outils/egypte/fabriquer.py [noms]     (depuis la racine ; sans nom : tout)"""
import importlib.util
import os
import sys
import chemins_egypte
import formes_egypte  # noqa: F401
import hommes_serpents
import momies
import liche
import sphinx_scorpion
import anim_egypte as AE

_s = importlib.util.spec_from_file_location('fabriquer_epique', os.path.join(chemins_egypte.ICI, '..', 'epique', 'fabriquer.py'))
_m = importlib.util.module_from_spec(_s)
_s.loader.exec_module(_m)
# nom en jeu : (modele, echelle, animations, bornes)
PEUPLE = {
    'egypte_garde': (hommes_serpents.garde, 1.0, AE.garde, (7, 5)),
    'egypte_pretresse': (hommes_serpents.pretresse, 1.0, AE.pretresse, (7, 6)),
    'egypte_soldat': (momies.soldat, 0.82, AE.soldat, (5, 4)),
    'egypte_gardien': (momies.gardien, 1.0, AE.gardien, (7, 6)),
    'egypte_hierophante': (liche.build, 1.0, AE.hierophante, (7, 6)),
    'sphinx_scorpion': (sphinx_scorpion.build, 1.6, AE.sphinx, (18, 12)),
}

if __name__ == '__main__':
    for n in sys.argv[1:] or PEUPLE:
        f, e, an, b = PEUPLE[n]
        _m.exporter(f(), n, e, an(e), b)
