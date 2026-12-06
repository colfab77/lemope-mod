"""Chemins partages : boite a outils des fennecs (Dragon Royal, rats) et matieres des felins (tissus, metaux, gemmes)."""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'fennecs'))
import commun  # noqa: E402,F401
sys.path.insert(1, os.path.join(ICI, '..', 'felins'))
sys.path.insert(0, ICI)
RACINE = commun.RACINE
ASSETS = commun.ASSETS
