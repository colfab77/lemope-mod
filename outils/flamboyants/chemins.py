"""Chemins partages : on reutilise la boite a outils des fennecs et des felins."""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'fennecs'))
import commun  # noqa: E402,F401  (ajoute dragon_royal, boss_squelettes, rats)
sys.path.insert(1, os.path.join(ICI, '..', 'felins'))
sys.path.insert(1, ICI)
RACINE = commun.RACINE
ASSETS = commun.ASSETS
