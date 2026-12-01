"""Chemins et imports partages (boite a outils du Dragon Royal, des boss squelettes et des rats)."""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'dragon_royal'))
sys.path.insert(0, os.path.join(ICI, '..', 'boss_squelettes'))
sys.path.insert(0, os.path.join(ICI, '..', 'rats'))
sys.path.insert(0, ICI)
RACINE = os.path.abspath(os.path.join(ICI, '..', '..'))
ASSETS = os.path.join(RACINE, 'src/main/resources/assets/lemopemodv2')
