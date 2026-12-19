"""Chemins partages : on reprend la boite a outils des kobolds (fennecs + felins + dragon royal)."""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'kobolds'))
import chemins  # noqa: E402  (celui des kobolds : il ajoute fennecs, felins, dragon_royal...)
sys.path.insert(0, ICI)
RACINE = chemins.RACINE
ASSETS = chemins.ASSETS
