"""Chemins partages : on reprend geo/rendu du Dragon Royal, les animations des boss et le rangement dense des fennecs."""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'fennecs'))
import commun  # noqa: E402,F401
sys.path.insert(0, ICI)
RACINE = commun.RACINE
ASSETS = commun.ASSETS
