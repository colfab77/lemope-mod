"""Chemins partages : on reutilise la boite a outils des felins (fennecs, rats, Dragon Royal)."""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'felins'))
import chemins  # noqa: E402  (celui des felins : ajoute fennecs, dragon_royal, boss_squelettes, rats)
sys.path.insert(0, ICI)
RACINE = chemins.RACINE
ASSETS = chemins.ASSETS
