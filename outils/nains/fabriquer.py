"""Fabrique le peuple des nains (clan de Forge-Noire) : modeles, textures (4 pelages), calques lumineux, animations.

    python3 outils/nains/fabriquer.py        (depuis la racine du depot)

Un modele par rang ; pelages : roux, jais, acier, cendre (+ un calque lumineux : runes, braises, lanterne, gemmes).
Apercus : python3 outils/nains/voir.py DOSSIER clan vues:roi pelages:gardien anim:runiste/sort
"""
import os
from PIL import Image
import outils_nains
import matieres_nains as MN
import texture
import geo
import anims
import dense2
import nain
import anim_nain

dense2.FIN.update({'n_rune': 4, 'n_eye': 6, 'n_gold': 3, 'n_beard': 3, 'n_braid': 3})


def main():
    A = outils_nains.ASSETS
    dt = os.path.join(A, 'textures/entities/nains')
    os.makedirs(dt, exist_ok=True)
    noms_os = set()
    for rang in nain.CLASSES:
        m = nain.build(rang)
        noms_os |= {b.name for b in m.bones}
        nom = 'nain_' + rang
        W, H, pl = dense2.pack(m)
        glow = None
        for i, p in enumerate(MN.ORDRE):
            MN.variante(p)
            img, gl = texture.paint(m, W, H, pl)
            Image.fromarray(img, 'RGBA').save(os.path.join(dt, '%s_%d.png' % (nom, i)), optimize=True)
            glow = glow if glow is not None else gl
        Image.fromarray(glow, 'RGBA').save(os.path.join(dt, '%s_glow.png' % nom), optimize=True)
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=(4, 4))
        print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    anims.export(anim_nain.nettoyer(anim_nain.build(), noms_os), os.path.join(A, 'animations/nain_clan.animation.json'))


if __name__ == '__main__':
    main()
