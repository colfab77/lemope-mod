"""Fabrique la Cour vampire (7 nobles) : modeles, textures (+ calques lumineux) et animations.

    python3 outils/vampires/fabriquer.py        (depuis la racine du depot)
"""
import os
from PIL import Image
import chemins_vampires
import matieres_vampires as MV
import texture
import geo
import anims
import dense2
import vampire
import anim_vampire


def main():
    A = chemins_vampires.ASSETS
    dt = os.path.join(A, 'textures/entities/vampires')
    os.makedirs(dt, exist_ok=True)
    for qui in MV.ORDRE:
        m = vampire.build(qui)
        W, H, pl = dense2.pack(m)
        MV.variante(qui)
        img, gl = texture.paint(m, W, H, pl)
        Image.fromarray(img, 'RGBA').save(os.path.join(dt, 'vampire_%s.png' % qui), optimize=True)
        Image.fromarray(gl, 'RGBA').save(os.path.join(dt, 'vampire_%s_glow.png' % qui), optimize=True)
        geo.export_geo(m, W, H, os.path.join(A, 'geo/vampire_%s.geo.json' % qui), bounds=(3, 4))
        print('%s : %d os, %d cubes, texture %dx%d' % (qui, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    anims.export(anim_vampire.build(), os.path.join(A, 'animations/vampire.animation.json'))


if __name__ == '__main__':
    main()
