"""Chemins partages : on reprend la boite a outils des grandes betes epiques (outils/epique)."""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'epique'))
import chemins_epique  # noqa: E402,F401
sys.path.insert(0, ICI)
RACINE = chemins_epique.RACINE
ASSETS = chemins_epique.ASSETS
