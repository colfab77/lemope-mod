"""Chemins partages : cactus et plantes carnivores reprennent la boite a outils des grandes betes (outils/epique)."""
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'epique'))
import chemins_epique  # noqa: E402,F401
