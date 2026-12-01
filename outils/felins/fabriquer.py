"""Fabrique les deux cours felines : modeles, textures (4 pelages par rang), calques lumineux, animations.

    python3 outils/felins/fabriquer.py        (depuis la racine du depot)

Cour d'Onyx : pelages jais, fume, charbon, mordore. Cour d'Albatre : neige, ivoire, perle, givre.
Animations : celles des fennecs (memes noms d'os), avec un repos plus lent et plus noble.
"""
import os
from PIL import Image
import chemins
import matieres_felins as MF
import texture
import geo
import anims
import dense2
import felin
import anim_fennec
from anim_rat import a

dense2.FIN.update({'c_ear': 5, 'c_mane': 3, 'c_mane_tuft': 4, 'c_lace': 3, 'c_feather': 3})


def animations():
    A = anim_fennec.build()
    # repos de cour : respiration lente, regard qui balaie, queue qui fouette doucement
    A['idle'] = a(5.0, True, {
        'bassin': {'pos': {0: (0, 0, 0), 2.5: (0, -0.2, 0), 5.0: (0, 0, 0)}},
        'torse': {'rot': {0: (2, 0, 0), 2.5: (-1, 0, 0), 5.0: (2, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.2: (-2, 12, 0), 2.2: (-2, 12, 0), 3.0: (0, -8, 0), 4.0: (0, -8, 0), 5.0: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 1.9: (0, 0, 0), 2.0: (-10, 0, 8), 2.2: (0, 0, 0), 5.0: (0, 0, 0)}},
        'bras': {'rot': {0: (2, 0, 2), 2.5: (0, 0, 3), 5.0: (2, 0, 2)}},
        'queue1': {'rot': {0: (-6, 8, 0), 2.5: (-8, -8, 0), 5.0: (-6, 8, 0)}},
        'queue2': {'rot': {0: (6, -8, 0), 2.5: (6, 10, 0), 5.0: (6, -8, 0)}},
        'queue3': {'rot': {0: (10, -12, 0), 2.5: (10, 14, 0), 5.0: (10, -12, 0)}},
    })
    return A


def main():
    A = chemins.ASSETS
    dt = os.path.join(A, 'textures/entities/felins')
    os.makedirs(dt, exist_ok=True)
    for rang in felin.CLASSES:
        cour = felin.RANGS[rang][0]
        m = felin.build(rang)
        MF.MOTIF['type'] = felin.motif_de(rang)
        nom = 'felin_' + rang
        W, H, pl = dense2.pack(m)
        glow = None
        for i, p in enumerate(MF.ONYX if cour == 'onyx' else MF.ALBATRE):
            MF.variante(cour, p)
            img, gl = texture.paint(m, W, H, pl)
            Image.fromarray(img, 'RGBA').save(os.path.join(dt, '%s_%d.png' % (nom, i)), optimize=True)
            if glow is None:
                glow = gl
        Image.fromarray(glow, 'RGBA').save(os.path.join(dt, '%s_glow.png' % nom), optimize=True)
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=(5, 5))
        print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    anims.export(animations(), os.path.join(A, 'animations/felin_cour.animation.json'))


if __name__ == '__main__':
    main()
