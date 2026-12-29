"""Chemins partages : boite a outils des corbeaux (scene, matieres tissu/lame/plume) et des grandes betes epiques."""
import os
import sys
ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'corbeaux'))
import chemins_corbeaux  # noqa: E402,F401
import matieres_corbeaux  # noqa: E402,F401
sys.path.insert(0, ICI)
