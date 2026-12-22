"""Fabrique les dragons a pattes (terre, lumiere, fleur, Tarasque) pour le jeu : modele selle, modele sauvage, textures, animations.

    python3 outils/serpents/fabriquer_dragons.py            (tous)
    python3 outils/serpents/fabriquer_dragons.py terre      (un seul)
"""
import importlib
import os
import sys
import chemins_serpents
from PIL import Image
import anims
import geo
import texture
from anim_quadrupedes import animations

DRAGONS = ('terre', 'lumiere', 'fleur', 'tarasque')


def exporter(m, W, H, chemin, sans):
    """GeckoLib ne sait pas cacher un os en jeu : le modele selle et le modele sauvage sont deux fichiers."""
    tous = m.bones
    m.bones = [b for b in tous if b.name != sans]
    try:
        geo.export_geo(m, W, H, chemin, bounds=(30, 16))
    finally:
        m.bones = tous


def fabriquer(nom):
    A = chemins_serpents.ASSETS
    mod = importlib.import_module(nom)
    m = mod.build()
    W, H, pl = texture.pack(m, 1024)
    img, glow = texture.paint(m, W, H, pl)
    dossier = os.path.join(A, 'textures/entities/dragons')
    Image.fromarray(img, 'RGBA').save(os.path.join(dossier, mod.NOM + '.png'))
    Image.fromarray(glow, 'RGBA').save(os.path.join(dossier, mod.NOM + '_glow.png'))
    exporter(m, W, H, os.path.join(A, 'geo/%s.geo.json' % mod.NOM), 'sans_selle')
    exporter(m, W, H, os.path.join(A, 'geo/%s_sauvage.geo.json' % mod.NOM), 'selle')
    anims.export(animations(m, nom), os.path.join(A, 'animations/%s.animation.json' % mod.NOM))
    print('%s : %d os, %d cubes, texture %dx%d' % (mod.NOM, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))


if __name__ == '__main__':
    for n in sys.argv[1:] or DRAGONS:
        fabriquer(n)
