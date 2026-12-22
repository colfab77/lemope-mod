"""Fabrique le clan de la Main Rouge : modeles, textures (et lueurs), animations, oreille de gobelin, icone d'onglet.

    python3 outils/gobelins/fabriquer.py        (depuis la racine du depot)
"""
import os
from concurrent.futures import ProcessPoolExecutor
from PIL import Image
import chemins_gobelins as CH
import matieres_gobelins as MG
import dense2
import texture
import geo
import anims
import gobelins
import anim_gobelins

A = CH.ASSETS
TEX = os.path.join(A, 'textures/entities/gobelins')
BORNES = {'capitaine': (6, 6), 'broyeur': (6, 5), 'roi': (9, 7)}
NB_TEINTS = 3                                                      # nuances de peau par caste (Gobelin.NB_TEINTS), une seule pour le roi


def teint(rang, i):
    """Nuance i d'une caste : 0 normale, 1 plus sombre et froide, 2 plus claire et jaune."""
    dos, ventre, ombre, oeil = gobelins_robes[rang]
    k = ((1, 1, 1), (0.78, 0.82, 0.86), (1.16, 1.08, 0.94))[i]
    f = lambda c: tuple(min(255, int(x * y)) for x, y in zip(c, k))
    MG.ROBES['tmp'] = (f(dos), f(ventre), f(ombre), oeil)
    MG.robe('tmp')


gobelins_robes = dict(MG.ROBES)


def rang(r):
    m = gobelins.build(r)
    W, H, pl = dense2.pack(m, W=512, D=2)
    for i in range(1 if r == 'roi' else NB_TEINTS):
        teint(r, i)
        img, gl = texture.paint(m, W, H, pl)
        for suf, im in (('', img), ('_glow', gl)):
            Image.fromarray(im, 'RGBA').save(os.path.join(TEX, 'gobelin_%s_%d%s.png' % (r, i, suf)), optimize=True)
    geo.export_geo(m, W, H, os.path.join(A, 'geo/gobelin_%s.geo.json' % r), bounds=BORNES.get(r, (4, 4)))
    anims.export(anim_gobelins.animations(r), os.path.join(A, 'animations/gobelin_%s.animation.json' % r))
    return '%s : %d os, %d cubes, texture %dx%d' % (r, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H)


# oreille coupee, anneau d'or, bande de tissu (o contour, v vert, c clair, s ombre, r conque, n conque sombre, j or, b bandage)
OREILLE = ['................',
           '.............oo.',
           '...........oovo.',
           '.........oovvco.',
           '.......oovcvvo..',
           '.....oovcrrvo...',
           '...oovcrrnrvo...',
           '..ovvcrrnrvso...',
           '.ovcrrrnrrvo....',
           '.ovrrnnrrvso....',
           'obbrnnrrvso.....',
           'obwbrrrvsojj....',
           '.obwbvvso.j.j...',
           '..obwbso..jj....',
           '...obbo.........',
           '....oo..........']
COUL = {'o': (34, 44, 22), 'v': (112, 144, 56), 'c': (156, 184, 84), 's': (76, 102, 42), 'r': (186, 112, 92), 'n': (132, 66, 60),
        'j': (236, 184, 66), 'b': (150, 34, 30), 'w': (206, 70, 56)}


def objets():
    im = Image.new('RGBA', (16, 16))
    for y, l in enumerate(OREILLE):
        for x, c in enumerate(l):
            if c in COUL:
                im.putpixel((x, y), COUL[c] + (255,))
    im.save(os.path.join(A, 'textures/items/oreille_gobelin.png'))
    # icone d'onglet : la Main Rouge sur un ecu sombre
    ic = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            r = max(abs(x - 7.5), abs(y - 7.5))
            if r < 8 and not (x in (0, 15) and y in (0, 15)):
                ic.putpixel((x, y), ((92, 62, 40, 255) if r > 7 else (44, 34, 34, 255)))
    H, W = MG.MAIN.shape
    for y in range(H):
        for x in range(W):
            if MG.MAIN[y, x]:
                ic.putpixel((x + 3, y + 2), (206, 40, 32, 255) if y > 4 else (232, 70, 48, 255))
    ic.save(os.path.join(A, 'textures/items/icone_gobelins.png'))


def main():
    os.makedirs(TEX, exist_ok=True)
    objets()
    with ProcessPoolExecutor(4) as ex:
        for s in ex.map(rang, gobelins.CLASSES):
            print(s)


if __name__ == '__main__':
    main()
