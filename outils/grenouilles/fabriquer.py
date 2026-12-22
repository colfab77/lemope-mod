"""Fabrique le peuple des grenouilles : modeles, textures (robes et lueurs), animations.

    python3 outils/grenouilles/fabriquer.py        (depuis la racine du depot)

Hommes-grenouilles : un modele, trois robes et un fichier d'animations par rang (les jambes n'ont pas la meme longueur).
Libellule des Brumes : modele nu, « _selle » et « _selle_coffre » (harnais de guerre), meme texture, quatre robes.
Harpon : la texture de fleche du Saute-Joncs.
"""
import os
import copy
from concurrent.futures import ProcessPoolExecutor
from PIL import Image
import chemins_grenouilles
import matieres_grenouilles as MG
import texture
import geo
import anims
import dense2
import homme_grenouille
import libellule
import anim_grenouilles

A = chemins_grenouilles.ASSETS
SORTIE = os.path.join(A, 'textures/entities/grenouilles')
# robe de peau (et couleurs de libellule pour les ailes du chevalier)
ROBES_RANGS = {'sauteur': ('rainette', 'fraise', 'azur'), 'lame': ('azur', 'fraise', 'or'), 'chevalier': (('or', 'jade'), ('azur', 'rubis'), ('rainette', 'azur')),
               'rempart': ('vase', 'mauve', 'fraise'), 'chamane': ('mauve', 'vase', 'azur'), 'reine': ('verre', 'mauve', 'or')}


def tailler(full, partiel):
    """Modele complet ou chaque os ne garde que les cubes du modele partiel : meme texture pour toutes les configurations."""
    m = copy.deepcopy(full)
    noms = {b.name: b for b in partiel.bones}
    m.bones = [b for b in m.bones if b.name in noms]
    for b in m.bones:
        b.cubes = b.cubes[:len(noms[b.name].cubes)]
    m.by_name = {b.name: b for b in m.bones}
    return m


def ecrire(nom, full, configs, robes, D, bornes):
    W, H, pl = dense2.pack(full, W=1024, D=D)
    for i, r in enumerate(robes):
        r()
        for suffixe, img in zip(('', '_glow'), texture.paint(full, W, H, pl)):
            Image.fromarray(img, 'RGBA').save(os.path.join(SORTIE, '%s_%d%s.png' % (nom, i, suffixe)), optimize=True)
    for suffixe, partiel in configs:
        geo.export_geo(tailler(full, partiel), W, H, os.path.join(A, 'geo/%s%s.geo.json' % (nom, suffixe)), bounds=bornes)
    return '%s : %d os, %d cubes, texture %dx%d' % (nom, len(full.bones), sum(len(b.cubes) for b in full.bones), W, H)


def rang(r):
    m = homme_grenouille.build(r)

    def peindre(x):
        def f():
            MG.robe(x if isinstance(x, str) else x[0])
            MG.robe_libellule('jade' if isinstance(x, str) else x[1])
        return f
    t = ecrire('grenouille_' + r, m, [('', m)], [peindre(x) for x in ROBES_RANGS[r]], 2, (5, 5))
    anims.export(anim_grenouilles.hommes(r), os.path.join(A, 'animations/grenouille_%s.animation.json' % r))
    return t


def monture(_):
    t = ecrire('libellule_des_brumes', libellule.build(3), [('', libellule.build(0)), ('_selle', libellule.build(1)), ('_selle_coffre', libellule.build(2))],
               [lambda x=x: MG.robe_libellule(x) for x in MG.LIBELLULES], 2, (12, 6))
    anims.export(anim_grenouilles.libellule(libellule.K), os.path.join(A, 'animations/libellule_des_brumes.animation.json'))
    return t


def harpon():
    """Meme decoupe qu'une fleche du jeu : 16 x 5 pixels de profil, puis 5 x 5 pour l'arriere."""
    im = Image.new('RGBA', (32, 32))
    bois, os_, corde = [(92, 66, 44), (116, 86, 56)], [(236, 230, 208), (198, 188, 160)], [(170, 146, 96), (140, 116, 74)]
    for x in range(11):
        im.putpixel((x, 2), bois[x % 2] + (255,))
    for x in (1, 6):
        for y in (1, 2, 3):
            im.putpixel((x, y), corde[y % 2] + (255,))
    for x in range(11, 16):
        im.putpixel((x, 2), os_[x % 2] + (255,))
    for x, y in ((12, 1), (12, 3), (11, 0), (11, 4), (13, 1), (13, 3)):
        im.putpixel((x, y), os_[1] + (255,))
    for x in range(1, 4):
        for y in range(6, 9):
            im.putpixel((x, y), corde[(x + y) % 2] + (255,))
    im.save(os.path.join(SORTIE, 'harpon.png'), optimize=True)


ICONE = """
................
..####....####..
.#LLLL#..#LLLL#.
#LRRRRL##LRRRRL#
#LRWNNLGGLRWNNL#
#LRNNNLGGLRNNNL#
#GLRRLGGGGLRRLG#
#GGGGGGGGGGGGGG#
#GGGGG#GG#GGGGG#
#DGGGGGGGGGGGGD#
#CDDGGGGGGGGDDC#
#CCCDDDDDDDDCCC#
.#CCCCCCCCCCCC#.
..#CCJJCCJJCC#..
...##########...
................
"""


def icone():
    """Tete de rainette de l'onglet creatif et du guide."""
    c = {'#': (28, 24, 30), 'L': (140, 206, 78), 'G': (104, 176, 58), 'D': (62, 124, 44), 'R': (232, 52, 38), 'N': (30, 14, 18), 'W': (255, 236, 220),
         'C': (240, 232, 196), 'J': (214, 196, 150)}
    im = Image.new('RGBA', (16, 16))
    for y, l in enumerate(ICONE.split()):
        for x, k in enumerate(l):
            if k in c:
                im.putpixel((x, y), c[k] + (255,))
    im.save(os.path.join(A, 'textures/items/icone_hommes_grenouilles.png'), optimize=True)


def main():
    os.makedirs(SORTIE, exist_ok=True)
    harpon()
    icone()
    with ProcessPoolExecutor(4) as ex:
        for f in [ex.submit(monture, 0)] + [ex.submit(rang, r) for r in homme_grenouille.CLASSES]:
            print(f.result())


if __name__ == '__main__':
    main()
