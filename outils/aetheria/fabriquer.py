"""Fabrique Aetheria, l'Automate Royale : modele, textures (2 tenues + calques lumineux), animations.

    python3 outils/aetheria/fabriquer.py        (depuis la racine du depot)

Tenue 0 : atelier (celle du dessin de reference) ; tenue 1 : generale (combat, bleu nuit et or).
"""
import os
from PIL import Image
import chemins_aetheria
import matieres_aetheria as MA
import texture
import geo
import anims
import dense2
import aetheria
import anim_aetheria

dense2.FIN.update({'a_gear': 4, 'a_lace': 4, 'a_eye': 6, 'a_hair': 3})


def main():
    A = chemins_aetheria.ASSETS
    dt = os.path.join(A, 'textures/entities/aetheria')
    os.makedirs(dt, exist_ok=True)
    m = aetheria.build()
    W, H, pl = dense2.pack(m)
    for i, t in enumerate(MA.ORDRE):
        MA.variante(t)
        img, gl = texture.paint(m, W, H, pl)
        Image.fromarray(img, 'RGBA').save(os.path.join(dt, 'aetheria_%d.png' % i), optimize=True)
        Image.fromarray(gl, 'RGBA').save(os.path.join(dt, 'aetheria_%d_glow.png' % i), optimize=True)
    geo.export_geo(m, W, H, os.path.join(A, 'geo/aetheria.geo.json'), bounds=(3, 4))
    anims.export(anim_aetheria.build(), os.path.join(A, 'animations/aetheria.animation.json'))
    print('aetheria : %d os, %d cubes, texture %dx%d' % (len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))


if __name__ == '__main__':
    main()
