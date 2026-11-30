"""Fabrique le Grand Yeti : modele, textures, animations (+ apercus).

    python3 outils/yeti/fabriquer.py                    (depuis la racine du depot)
    python3 outils/yeti/fabriquer.py --apercus DOSSIER
"""
import os
import sys
import commun
import matieres  # noqa: F401  (fourrure, glace...)
from PIL import Image
import texture
import geo
import anims
import yeti
import anim_yeti

NOM = 'grand_yeti'


def main():
    A = commun.ASSETS
    m = yeti.build()
    W, H, plist = texture.pack(m)
    img, glow = texture.paint(m, W, H, plist)
    Image.fromarray(img, 'RGBA').save(os.path.join(A, 'textures/entities/%s.png' % NOM))
    Image.fromarray(glow, 'RGBA').save(os.path.join(A, 'textures/entities/%s_glow.png' % NOM))
    geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % NOM), bounds=(7, 7))
    anims.export(anim_yeti.build(), os.path.join(A, 'animations/%s.animation.json' % NOM))
    print('%s : %d os, %d cubes, texture %dx%d' % (NOM, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    if '--apercus' in sys.argv:
        import apercus_yeti
        apercus_yeti.faire(m, img, glow, sys.argv[sys.argv.index('--apercus') + 1])


if __name__ == '__main__':
    main()
