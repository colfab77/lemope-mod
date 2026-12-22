"""Fabrique les deux hotesses (maitresse de la Grande Guilde, Veloria du village) : modeles, textures, animations.

    python3 outils/hotesses/fabriquer.py        (depuis la racine du depot)
"""
import os
from PIL import Image
import chemins_hotesses
import matieres_hotesses as MH
import texture
import geo
import anims
import dense2
import hotesses
import anim_hotesses

dense2.FIN.update({'a_lace': 4, 'a_eye': 6, 'a_hair': 3})


def main():
    A = chemins_hotesses.ASSETS
    dt = os.path.join(A, 'textures/entities/hotesses')
    os.makedirs(dt, exist_ok=True)
    for nom, f in (('maitresse_guilde', hotesses.maitresse), ('veloria', hotesses.veloria)):
        m = f()
        W, H, pl = dense2.pack(m)
        MH.variante(nom)
        img, gl = texture.paint(m, W, H, pl)
        Image.fromarray(img, 'RGBA').save(os.path.join(dt, nom + '.png'))
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=(3, 4))
        anims.export(anim_hotesses.build(m, nom), os.path.join(A, 'animations/%s.animation.json' % nom))
        print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))


if __name__ == '__main__':
    main()
