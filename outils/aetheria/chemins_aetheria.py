"""Chemins partages : on reprend la boite a outils des elfes (elle-meme branchee sur fennecs, felins, kobolds)."""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'elfes'))
import chemins  # noqa: E402  (celui des elfes)
sys.path.insert(0, ICI)
RACINE = chemins.RACINE
ASSETS = chemins.ASSETS
