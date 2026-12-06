"""Fabrique les elfes de la Sylve et leurs biches : modeles, textures, calques lumineux, animations.

    python3 outils/elfes/fabriquer.py        (depuis la racine du depot)

Elfes : un modele par rang, 4 pelages = les 4 saisons (printemps, ete, automne, hiver) + un calque lumineux.
Biche des Sylves : trois modeles qui partagent la texture (sauvage, selle, caparacon + sacoches),
4 robes (fauve, rousse, cendree, blanche) et leurs calques lumineux.
"""
import os
from PIL import Image
import chemins
import matieres_elfes as ME
import texture
import geo
import anims
import dense2
import elfe
import biche
import anim_elfe

dense2.FIN.update({'e_leaf': 3, 'e_leaf2': 3, 'e_flower': 3, 'e_hair': 3, 'c_ear': 5})


def main():
    A = chemins.ASSETS
    dt = os.path.join(A, 'textures/entities/elfes')
    os.makedirs(dt, exist_ok=True)
    for rang in elfe.CLASSES:
        m = elfe.build(rang)
        nom = 'elfe_' + rang
        W, H, pl = dense2.pack(m)
        glow = None
        for i, s in enumerate(ME.ORDRE):
            ME.variante(s)
            img, gl = texture.paint(m, W, H, pl)
            Image.fromarray(img, 'RGBA').save(os.path.join(dt, '%s_%d.png' % (nom, i)), optimize=True)
            Image.fromarray(gl, 'RGBA').save(os.path.join(dt, '%s_%d_glow.png' % (nom, i)), optimize=True)
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=(4, 5))
        print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    anims.export(anim_elfe.build(), os.path.join(A, 'animations/elfe_sylve.animation.json'))

    full = biche.build(2)
    W, H, pl = dense2.pack(full, D=2)
    for i, r in enumerate(ME.ORDRE_BICHE):
        ME.variante_biche(r)
        img, gl = texture.paint(full, W, H, pl)
        Image.fromarray(img, 'RGBA').save(os.path.join(dt, 'biche_sylve_%d.png' % i), optimize=True)
        Image.fromarray(gl, 'RGBA').save(os.path.join(dt, 'biche_sylve_%d_glow.png' % i), optimize=True)
    for suffixe, niv in (('', 0), ('_selle', 1), ('_selle_coffre', 2)):
        geo.export_geo(biche.tailler(full, biche.build(niv)), W, H, os.path.join(A, 'geo/biche_sylve%s.geo.json' % suffixe), bounds=(4, 4))
    anims.export(anim_elfe.build_biche(), os.path.join(A, 'animations/biche_sylve.animation.json'))
    print('biche : %d os, %d cubes, texture %dx%d' % (len(full.bones), sum(len(b.cubes) for b in full.bones), W, H))


if __name__ == '__main__':
    main()
