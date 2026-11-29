"""Fabrique le Geant d'Os et la Reine des Squelettes : modeles, textures, animations, apercus.

    python3 outils/boss_squelettes/fabriquer.py                    (depuis la racine du depot)
    python3 outils/boss_squelettes/fabriquer.py --apercus DOSSIER
"""
import os
import sys
import commun
import peinture  # noqa: F401  (nouvelles matieres)
from PIL import Image
import texture
import geo
import anims
import geant
import reine
import anim_geant
import anim_reine

BOSS = [
    # (nom des fichiers, module modele, module animations, bornes visibles, ancien geo, ancienne texture)
    ('geant_os', geant, anim_geant, (6, 7), 'geant_squelette', 'texture_squelette_geant.png'),
    ('reine_squelettes', reine, anim_reine, (4, 5), 'reine_des_squelettes', 'texturereine_des_squelettes.png'),
]


def fabriquer(nom, mod, an, bornes):
    A = commun.ASSETS
    m = mod.build()
    W, H, plist = texture.pack(m)
    img, glow = texture.paint(m, W, H, plist)
    Image.fromarray(img, 'RGBA').save(os.path.join(A, 'textures/entities/%s.png' % nom))
    Image.fromarray(glow, 'RGBA').save(os.path.join(A, 'textures/entities/%s_glow.png' % nom))
    geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=bornes)
    anims.export(an.build(), os.path.join(A, 'animations/%s.animation.json' % nom))
    print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    return m, img, glow


def main():
    for nom, mod, an, bornes, ancien, ancienne_tex in BOSS:
        m, img, glow = fabriquer(nom, mod, an, bornes)
        if '--apercus' in sys.argv:
            import apercus
            apercus.faire(nom, m, img, glow, an.build(), ancien, ancienne_tex, sys.argv[sys.argv.index('--apercus') + 1])


if __name__ == '__main__':
    main()
