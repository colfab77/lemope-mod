"""Chemins partages : on reprend la boite a outils d'Aetheria (elle-meme branchee sur celle des elfes)."""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'aetheria'))
import chemins_aetheria  # noqa: E402
sys.path.insert(0, ICI)
RACINE = chemins_aetheria.RACINE
ASSETS = chemins_aetheria.ASSETS
