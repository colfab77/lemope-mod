"""Chemins partages : boite a outils des grandes betes « epiques » (matieres, plumes, rendu)."""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'epique'))
import chemins_epique  # noqa: E402,F401
sys.path.insert(0, ICI)
