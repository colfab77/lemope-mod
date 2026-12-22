"""Chemins partages : la boite a outils des lezards (qui reprend celle des fennecs)."""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'lezards'))
import chemins  # noqa: E402,F401
sys.path.insert(1, ICI)
RACINE = chemins.RACINE
ASSETS = chemins.ASSETS
