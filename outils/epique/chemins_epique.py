"""Chemins partages : on reprend la boite a outils du Dragon Royal et des fennecs (geo, texture, rendu, dense2)."""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'fennecs'))
import commun  # noqa: E402,F401
sys.path.insert(0, ICI)
RACINE = commun.RACINE
ASSETS = commun.ASSETS
