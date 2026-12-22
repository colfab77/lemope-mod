"""Fabrique le clan de Noel : modeles, textures (+ calques lumineux), animations, icones.

    python3 outils/noel/fabriquer.py        (depuis la racine du depot)
"""
import os
import chemins_noel
import matieres_noel as MN
import texture
import geo
import anims
import dense2
import noel
import anim_noel
from PIL import Image


def icone(papier, clair, grand):
    """Paquet 16 x 16 : vue de face, couvercle, ruban d'or et noeud."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = im.load()
    x0, x1, y0 = (1, 14, 5) if grand else (3, 12, 7)
    bord = tuple(int(c * 0.45) for c in papier) + (255,)
    O, OC, OS = (232, 184, 76, 255), (255, 228, 140, 255), (150, 104, 36, 255)
    for y in range(y0, 16):
        for x in range(x0, x1 + 1):
            c = papier if (x * 3 + y * 5) % 7 else clair
            f = 1.0 - (x - x0) / (x1 - x0) * 0.25 - (0.18 if y == y0 + 3 else 0)
            px[x, y] = tuple(int(v * f) for v in c) + (255,)
            if x in (x0, x1) or y in (y0, 15):
                px[x, y] = bord
    m = (x0 + x1) // 2
    for y in range(y0, 16):
        px[m, y], px[m + 1, y] = OC, O
    for x in range(x0, x1 + 1):
        px[x, y0 + 6 - (0 if grand else 1)] = O if x % 5 else OC
    for x, y, c in ((m, y0 - 1, OS), (m + 1, y0 - 1, OS), (m - 1, y0 - 2, O), (m - 2, y0 - 3, OC), (m - 3, y0 - 2, O), (m - 2, y0 - 1, OS),
                    (m + 2, y0 - 2, O), (m + 3, y0 - 3, OC), (m + 4, y0 - 2, O), (m + 3, y0 - 1, OS)):
        px[x, y] = c
    if grand:
        for x, y in ((3, 8), (11, 13), (12, 7), (4, 13)):
            px[x, y] = (255, 244, 200, 255)
    return im


def grelot():
    """Grelot d'or sur un noeud rouge, entoure d'un brin de houx."""
    dessin = ['................', '.....rr..rr.....', '....rRRrrRRr....', '....rRrrrrRr....', '.....r.oo.r.....', '......oCCo......', '.....oCCGGo.....',
              '....oCCGGGGo....', '....oCGGGGGo....', '....oGGGGGSo....', '.v..oooooooo..v.', 'vVv.oGGkkGSo.vVv', '.vVv.oGkkSo.vVv.', '..vb..oooo..bv..', '......b..b......', '................']
    P = {'r': (120, 16, 24), 'R': (206, 36, 44), 'o': (112, 74, 24), 'C': (255, 236, 160), 'G': (232, 184, 76), 'S': (176, 126, 44), 'k': (44, 28, 14),
         'v': (18, 66, 34), 'V': (40, 122, 62), 'b': (206, 30, 36)}
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, l in enumerate(dessin):
        for x, c in enumerate(l):
            if c in P:
                im.putpixel((x, y), P[c] + (255,))
    return im


def main():
    A = chemins_noel.ASSETS
    dt = os.path.join(A, 'textures/entities/noel')
    os.makedirs(dt, exist_ok=True)

    def peindre(m, pack, nom):
        img, gl = texture.paint(m, *pack)
        Image.fromarray(img, 'RGBA').save(os.path.join(dt, nom + '.png'), optimize=True)
        Image.fromarray(gl, 'RGBA').save(os.path.join(dt, nom + '_glow.png'), optimize=True)

    for n, faire in noel.MODELES.items():
        m = faire()
        pack = dense2.pack(m, W=1024 if n == 'traineau' else 512)
        if n in ('garde', 'artificier', 'archer'):
            for i, t in enumerate(MN.LUTINS):
                MN.variante(t)
                peindre(m, pack, 'noel_%s_%d' % (n, i))
        else:
            MN.variante()
            peindre(m, pack, 'noel_' + n)
        geo.export_geo(m, pack[0], pack[1], os.path.join(A, 'geo/noel_%s.geo.json' % n), bounds=(9, 5) if n == 'traineau' else (4, 5))
        print(n, len(m.bones), 'os', sum(len(b.cubes) for b in m.bones), 'cubes', pack[:2])
    for n, f in anim_noel.TOUT.items():
        anims.export(f(), os.path.join(A, 'animations/noel_%s.animation.json' % n))
    di = os.path.join(A, 'textures/items')
    icone((170, 28, 38), (224, 90, 92), False).save(os.path.join(di, 'cadeau_noel.png'))
    icone((28, 92, 60), (92, 170, 120), True).save(os.path.join(di, 'grand_cadeau_noel.png'))
    grelot().save(os.path.join(di, 'grelot_traineau.png'))


if __name__ == '__main__':
    main()
