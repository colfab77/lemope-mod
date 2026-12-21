"""Fabrique la Cour vampire (9 nobles), le Chuchoteur des Ombres et Sombrevol : modeles, textures (+ lueurs), animations.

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
import chuchoteur
import anim_chuchoteur
import sombrevol
import anim_sombrevol

# pelages de Sombrevol (le moteur des dragons en tire un au hasard) : couleur de la fourrure et des ailes
PELAGES_SOMBREVOL = [dict(robe=(66, 48, 38), robe2=(90, 68, 54), cape_in=(52, 36, 30)),
                     dict(robe=(84, 84, 92), robe2=(110, 110, 120), cape_in=(60, 60, 68)),
                     dict(robe=(30, 26, 30), robe2=(44, 40, 46), cape_in=(70, 14, 24)),
                     dict(robe=(196, 190, 192), robe2=(226, 220, 222), cape_in=(150, 130, 136))]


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

    # Chuchoteur des Ombres
    m = chuchoteur.build()
    W, H, pl = dense2.pack(m)
    MV.variante('chuchoteur')
    img, gl = texture.paint(m, W, H, pl)
    Image.fromarray(img, 'RGBA').save(os.path.join(dt, 'chuchoteur_ombres.png'), optimize=True)
    Image.fromarray(gl, 'RGBA').save(os.path.join(dt, 'chuchoteur_ombres_glow.png'), optimize=True)
    geo.export_geo(m, W, H, os.path.join(A, 'geo/chuchoteur_ombres.geo.json'), bounds=(2, 2))
    anims.export(anim_chuchoteur.build(), os.path.join(A, 'animations/chuchoteur_ombres.animation.json'))

    # Sombrevol : rendu par le moteur des dragons (monture volante), d'ou ses fichiers dans dragons/
    dd = os.path.join(A, 'textures/entities/dragons')
    m = sombrevol.build()
    W, H, pl = dense2.pack(m)
    base = dict(MV.PALETTES['sombrevol'])
    for i, change in enumerate([{}] + PELAGES_SOMBREVOL):
        MV.PALETTES['sombrevol'] = dict(base, **change)
        MV.variante('sombrevol')
        img, gl = texture.paint(m, W, H, pl)
        suf = '' if i == 0 else '_p%d' % i
        Image.fromarray(img, 'RGBA').save(os.path.join(dd, '%s%s.png' % (sombrevol.NOM, suf)), optimize=True)
        Image.fromarray(gl, 'RGBA').save(os.path.join(dd, '%s%s_glow.png' % (sombrevol.NOM, suf)), optimize=True)
    MV.PALETTES['sombrevol'] = base
    geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % sombrevol.NOM), bounds=(8, 4))
    garde = m.bones
    m.bones = [b for b in garde if b.name != 'selle' and b.parent != 'selle']
    geo.export_geo(m, W, H, os.path.join(A, 'geo/%s_sauvage.geo.json' % sombrevol.NOM), bounds=(8, 4))
    m.bones = garde
    anims.export(anim_sombrevol.build(), os.path.join(A, 'animations/%s.animation.json' % sombrevol.NOM))
    print('chuchoteur et sombrevol : ok')


if __name__ == '__main__':
    main()
