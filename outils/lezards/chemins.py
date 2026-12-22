"""Chemins partages : la boite a outils des fennecs (geometrie, rendu, rangement de texture)."""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'fennecs'))
import commun  # noqa: E402,F401
sys.path.insert(1, ICI)
RACINE = commun.RACINE
ASSETS = commun.ASSETS
