"""Fabrique le Dragon Squelette Royal : modele, textures, animations et apercus.

    python3 outils/dragon_royal/fabriquer.py            (depuis la racine du depot)
    python3 outils/dragon_royal/fabriquer.py --apercus DOSSIER
"""
import os
import sys
import numpy as np
from PIL import Image

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
import dragon
import texture
import geo
import animations

RACINE = os.path.abspath(os.path.join(ICI, '..', '..'))
ASSETS = os.path.join(RACINE, 'src/main/resources/assets/lemopemodv2')


def main():
    m = dragon.build()
    W, H, plist = texture.pack(m)
    img, glow = texture.paint(m, W, H, plist)
    Image.fromarray(img, 'RGBA').save(os.path.join(ASSETS, 'textures/entities/dragon_squelette_royal.png'))
    Image.fromarray(glow, 'RGBA').save(os.path.join(ASSETS, 'textures/entities/dragon_squelette_royal_glow.png'))
    geo.export_geo(m, W, H, os.path.join(ASSETS, 'geo/dragon_squelette_royal.geo.json'), bounds=(26, 14))
    animations.export(os.path.join(ASSETS, 'animations/dragon_squelette_royal.animation.json'))
    n = sum(len(b.cubes) for b in m.bones)
    print('modele : %d os, %d cubes, texture %dx%d' % (len(m.bones), n, W, H))
    if '--apercus' in sys.argv:
        import apercus
        apercus.faire(m, img, glow, sys.argv[sys.argv.index('--apercus') + 1])


if __name__ == '__main__':
    main()
