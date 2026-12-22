"""Fabrique les dragons a pattes (terre, lumiere, fleur, Tarasque, nocturne, lent, dragonnet d'epaule), le dragon long, le phenix et le cocatrix pour le jeu : modele selle, modele sauvage, textures, animations.

    python3 outils/serpents/fabriquer_dragons.py            (tous)
    python3 outils/serpents/fabriquer_dragons.py terre      (un seul)
"""
import importlib
import os
import sys
import chemins_serpents
import matieres_serpents
from PIL import Image
import anims
import geo
import texture
import anim_quadrupedes
import anim_volants
import anim_cocatrix
import anim_sombrevol

DRAGONS = ('terre', 'lumiere', 'fleur', 'tarasque', 'nocturne', 'lent', 'epaule', 'longdragon', 'phenix', 'cocatrix', 'sombrevol')


def animations(m, nom):
    if nom == 'cocatrix':
        return anim_cocatrix.animations(m)
    if nom == 'sombrevol':
        return anim_sombrevol.animations(m)
    return (anim_volants if nom in anim_volants.ESPECES else anim_quadrupedes).animations(m, nom)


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
    dossier = os.path.join(A, 'textures/entities/dragons')
    # robes de couleurs differentes sur le meme modele : nom.png, nom_p1.png...
    for i in range(len(getattr(mod, 'ROBES', (None,)))):
        if i:
            matieres_serpents.palette(mod.robe(i))
        img, glow = texture.paint(m, W, H, pl)
        suf = '_p%d' % i if i else ''
        Image.fromarray(img, 'RGBA').save(os.path.join(dossier, mod.NOM + suf + '.png'))
        Image.fromarray(glow, 'RGBA').save(os.path.join(dossier, mod.NOM + suf + '_glow.png'))
    exporter(m, W, H, os.path.join(A, 'geo/%s.geo.json' % mod.NOM), 'sans_selle')
    exporter(m, W, H, os.path.join(A, 'geo/%s_sauvage.geo.json' % mod.NOM), 'selle')
    anims.export(anims.lisser(animations(m, nom)), os.path.join(A, 'animations/%s.animation.json' % mod.NOM))
    print('%s : %d os, %d cubes, texture %dx%d' % (mod.NOM, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))


if __name__ == '__main__':
    for n in sys.argv[1:] or DRAGONS:
        fabriquer(n)
