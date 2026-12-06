"""Chemins partages : la boite a outils des fennecs (Dragon Royal, rats) et celle des cours felines."""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'fennecs'))
import commun  # noqa: E402,F401  (celui des fennecs : ajoute dragon_royal, boss_squelettes, rats)
sys.path.insert(1, os.path.join(ICI, '..', 'felins'))
sys.path.insert(1, os.path.join(ICI, '..', 'kobolds'))
sys.path.insert(1, ICI)
RACINE = commun.RACINE
ASSETS = commun.ASSETS
