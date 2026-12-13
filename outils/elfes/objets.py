"""Icones 16x16 des objets des elfes : Arc de la Sylve (repos + 3 etapes de tension) et glyphes de la Sylve.

    python3 outils/elfes/objets.py [DOSSIER_APERCU]
"""
import os
import sys
import math
from PIL import Image

ICI = os.path.dirname(os.path.abspath(__file__))
TEX = os.path.join(ICI, '..', '..', 'src/main/resources/assets/lemopemodv2/textures/items')

BOIS, BOIS_C, BOIS_S = (196, 158, 104), (226, 196, 140), (112, 78, 44)
FEUILLE, FEUILLE_C, FEUILLE_S = (96, 170, 64), (150, 214, 96), (46, 96, 36)
CORDE = (236, 232, 214)
FLEUR = (190, 255, 190)
OR = (232, 196, 96)


def px(im, x, y, c):
    x, y = int(round(x)), int(round(y))
    if 0 <= x < 16 and 0 <= y < 16:
        im.putpixel((x, y), c + (255,) if len(c) == 3 else c)


def ligne(im, a, b, c):
    n = int(max(abs(b[0] - a[0]), abs(b[1] - a[1]))) + 1
    for i in range(n + 1):
        t = i / max(1, n)
        px(im, a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, c)


def arc(tension=-1):
    """tension -1 = repos ; 0..2 = de plus en plus tendu (une fleche encochee)."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    A, B = (2.0, 1.0), (14.0, 13.0)            # bouts de l'arc (la corde va de A a B au repos)
    M = (8.0, 7.0)
    nrm = (1 / math.sqrt(2), -1 / math.sqrt(2))  # le dos de l'arc regarde en haut a droite
    pts = []
    for i in range(41):
        t = i / 40
        x = A[0] + (B[0] - A[0]) * t
        y = A[1] + (B[1] - A[1]) * t
        b = math.sin(t * math.pi) * 5.2
        # les bouts se recourbent (arc recurve elfique)
        b -= (max(0, 0.12 - t) + max(0, t - 0.88)) * 14
        pts.append((x + nrm[0] * b, y + nrm[1] * b))
    # corde
    if tension < 0:
        ligne(im, pts[0], pts[-1], CORDE)
    else:
        d = 1.2 + tension * 1.1
        enc = (M[0] - nrm[0] * d, M[1] - nrm[1] * d)
        ligne(im, pts[0], enc, CORDE)
        ligne(im, enc, pts[-1], CORDE)
    # bois : ombre dessous, bois, reflet
    for (x, y) in pts:
        px(im, x - 0.5, y + 0.5, BOIS_S)
    for (x, y) in pts:
        px(im, x, y, BOIS)
    for (x, y) in pts[8:33:3]:
        px(im, x + 0.4, y - 0.4, BOIS_C)
    # poignee doree et fleur de lumiere
    g = pts[20]
    px(im, g[0], g[1], OR)
    px(im, g[0] - 0.7, g[1] + 0.7, OR)
    px(im, g[0] + 0.7, g[1] - 0.7, FLEUR)
    # feuilles aux bouts
    for (x, y), s in ((pts[2], 1), (pts[-3], -1)):
        px(im, x + 1, y, FEUILLE)
        px(im, x + 1, y + 1 * s, FEUILLE_C)
        px(im, x, y + 1 * s, FEUILLE_S)
    if tension >= 0:
        # fleche : de l'encoche vers le haut a droite, pointe d'argent, empennage de feuille
        d = 1.2 + tension * 1.1
        enc = (M[0] - nrm[0] * d, M[1] - nrm[1] * d)
        L = 9 + tension
        bout = (enc[0] + nrm[0] * L, enc[1] + nrm[1] * L)
        ligne(im, enc, bout, (150, 110, 64))
        px(im, bout[0], bout[1], (226, 232, 236))
        px(im, bout[0] - 1, bout[1], (180, 190, 200))
        px(im, bout[0], bout[1] + 1, (180, 190, 200))
        px(im, enc[0] - 1, enc[1], FEUILLE)
        px(im, enc[0], enc[1] + 1, FEUILLE_C)
    return im


# runes des glyphes : liste de segments (dans un carre 0..1) et couleur
RUNES = {
    'vierge': ([], (190, 200, 180)),
    'ronce': ([((0.5, 0.1), (0.5, 0.9)), ((0.5, 0.3), (0.25, 0.15)), ((0.5, 0.55), (0.78, 0.38)), ((0.5, 0.75), (0.25, 0.6))], (60, 150, 60)),
    'racines': ([((0.5, 0.1), (0.5, 0.55)), ((0.5, 0.55), (0.2, 0.9)), ((0.5, 0.55), (0.8, 0.9)), ((0.5, 0.55), (0.5, 0.9))], (214, 150, 60)),
    'floraison': ([((0.5, 0.15), (0.5, 0.85)), ((0.15, 0.5), (0.85, 0.5)), ((0.25, 0.25), (0.75, 0.75)), ((0.75, 0.25), (0.25, 0.75))], (240, 140, 200)),
    'eclat': ([((0.5, 0.1), (0.2, 0.85)), ((0.5, 0.1), (0.5, 0.9)), ((0.5, 0.1), (0.8, 0.85))], (236, 240, 250)),
    'luciole': ([((0.5, 0.2), (0.2, 0.5)), ((0.2, 0.5), (0.5, 0.8)), ((0.5, 0.8), (0.8, 0.5)), ((0.8, 0.5), (0.5, 0.2))], (255, 232, 90)),
    'bourrasque': ([((0.15, 0.3), (0.7, 0.3)), ((0.7, 0.3), (0.8, 0.45)), ((0.15, 0.55), (0.85, 0.55)), ((0.15, 0.8), (0.6, 0.8))], (120, 220, 240)),
    'seve': ([((0.5, 0.1), (0.25, 0.6)), ((0.25, 0.6), (0.5, 0.9)), ((0.5, 0.9), (0.75, 0.6)), ((0.75, 0.6), (0.5, 0.1))], (230, 70, 60)),
    'spores': ([((0.3, 0.3), (0.3, 0.3)), ((0.7, 0.25), (0.7, 0.25)), ((0.5, 0.55), (0.5, 0.55)), ((0.25, 0.75), (0.25, 0.75)), ((0.72, 0.75), (0.72, 0.75)), ((0.5, 0.15), (0.5, 0.15))], (170, 100, 210)),
    'grappin': ([((0.5, 0.9), (0.5, 0.25)), ((0.5, 0.25), (0.25, 0.1)), ((0.5, 0.25), (0.75, 0.1)), ((0.5, 0.25), (0.5, 0.05))], (150, 150, 160)),
    'passage': ([((0.2, 0.8), (0.5, 0.2)), ((0.5, 0.2), (0.8, 0.8)), ((0.35, 0.55), (0.65, 0.55))], (110, 230, 190)),
    'echange': ([((0.2, 0.3), (0.8, 0.3)), ((0.8, 0.3), (0.65, 0.15)), ((0.8, 0.7), (0.2, 0.7)), ((0.2, 0.7), (0.35, 0.85))], (90, 200, 120)),
    'puissance': ([((0.5, 0.1), (0.5, 0.9)), ((0.5, 0.1), (0.25, 0.4)), ((0.5, 0.1), (0.75, 0.4)), ((0.3, 0.65), (0.7, 0.65))], (250, 120, 40)),
    'chercheuse': ([((0.5, 0.15), (0.5, 0.85)), ((0.15, 0.5), (0.85, 0.5)), ((0.3, 0.3), (0.3, 0.3)), ((0.7, 0.7), (0.7, 0.7))], (255, 90, 120)),
}


def glyphe(nom):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    segs, col = RUNES[nom]
    cx, cy = 7.5, 8.0
    # galet de bois vivant en forme de feuille (ovale pointu), bord sombre, reflet
    for y in range(16):
        for x in range(16):
            dx, dy = (x - cx) / 5.6, (y - cy) / 6.8
            r = abs(dx) ** 1.6 + abs(dy) ** 1.6
            if r <= 1.0:
                c = BOIS if r < 0.72 else BOIS_S
                if dx < -0.2 and dy < -0.2 and r < 0.6:
                    c = BOIS_C
                px(im, x, y, c)
    # anneau de couleur du glyphe
    for a in range(48):
        t = a / 48 * 2 * math.pi
        px(im, cx + math.cos(t) * 4.2, cy + math.sin(t) * 5.2, tuple(int(v * 0.55 + 40) for v in col))
    # la rune
    for (a, b) in segs:
        A = (cx - 3 + a[0] * 6, cy - 3.6 + a[1] * 7.2)
        B = (cx - 3 + b[0] * 6, cy - 3.6 + b[1] * 7.2)
        ligne(im, A, B, col)
    # petite feuille au sommet
    px(im, cx, 0, FEUILLE)
    px(im, cx + 1, 0, FEUILLE_C)
    px(im, cx, 1, FEUILLE_S)
    return im


def main():
    os.makedirs(TEX, exist_ok=True)
    # miroir gauche-droite : Minecraft attend l'arc comme celui de base (dos en haut a gauche), sinon il est tenu de travers
    arc().transpose(Image.FLIP_LEFT_RIGHT).save(os.path.join(TEX, 'arc_sylve.png'))
    for i in range(3):
        arc(i).transpose(Image.FLIP_LEFT_RIGHT).save(os.path.join(TEX, 'arc_sylve_pulling_%d.png' % i))
    for n in RUNES:
        glyphe(n).save(os.path.join(TEX, 'glyphe_%s.png' % n))
    if len(sys.argv) > 1:
        noms = ['arc_sylve'] + ['arc_sylve_pulling_%d' % i for i in range(3)] + ['glyphe_' + n for n in RUNES]
        o = Image.new('RGBA', (len(noms) * 136, 136), (58, 66, 62, 255))
        for i, n in enumerate(noms):
            o.alpha_composite(Image.open(os.path.join(TEX, n + '.png')).resize((128, 128), Image.NEAREST), (i * 136 + 4, 4))
        f = os.path.join(sys.argv[1], 'arc_glyphes.png')
        o.save(f)
        print('->', f)


if __name__ == '__main__':
    main()
