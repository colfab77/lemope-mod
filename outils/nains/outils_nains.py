"""Chemins partages : on reutilise la boite a outils du clan porcin (felins, fennecs, rats, Dragon Royal)."""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'porcins'))
import outils_porcins  # noqa: E402  (ajoute felins, fennecs, dragon_royal, boss_squelettes, rats)
sys.path.insert(0, ICI)
RACINE = outils_porcins.RACINE
ASSETS = outils_porcins.ASSETS
