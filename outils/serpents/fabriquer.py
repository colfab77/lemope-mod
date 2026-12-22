"""Fabrique les grands serpents pour le jeu : modele, textures (+ lueur), animations.

    python3 outils/serpents/fabriquer.py            (tous)
    python3 outils/serpents/fabriquer.py basilic    (un seul)
"""
import importlib
import os
import sys
import chemins_serpents
from PIL import Image
import anims
import geo
import texture
from anim_serpents import animations

# module -> (gueule : ouverture dans le modele, vole, variantes de couleurs)
SERPENTS = {
    'sonnette': (26, False, ()),
    'quetzal': (24, True, ()),
    'basilic': (30, False, ()),
    'givre': (20, False, ('rouge',)),
    'givre_cobra': (22, False, ()),
}


def construire(nom, variante=None):
    mod = importlib.import_module(nom)
    m = mod.build(variante) if variante else mod.build()
    W, H, pl = texture.pack(m, 1024)
    return mod, m, W, H, pl


def fabriquer(nom):
    A = chemins_serpents.ASSETS
    gueule, vole, variantes = SERPENTS[nom]
    dossier = os.path.join(A, 'textures/entities/serpents')
    os.makedirs(dossier, exist_ok=True)
    for v in (None,) + variantes:
        mod, m, W, H, pl = construire(nom, v)
        img, glow = texture.paint(m, W, H, pl)
        f = mod.NOM + ('_' + v if v else '')
        Image.fromarray(img, 'RGBA').save(os.path.join(dossier, f + '.png'))
        Image.fromarray(glow, 'RGBA').save(os.path.join(dossier, f + '_glow.png'))
    geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % mod.NOM), bounds=(30, 16))
    anims.export(anims.lisser(animations(m, gueule, vole)), os.path.join(A, 'animations/%s.animation.json' % mod.NOM))
    print('%s : %d os, %d cubes, texture %dx%d' % (mod.NOM, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))


if __name__ == '__main__':
    for n in sys.argv[1:] or SERPENTS:
        fabriquer(n)
