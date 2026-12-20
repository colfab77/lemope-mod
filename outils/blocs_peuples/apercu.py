"""Planche avant/apres des blocs des peuples : le dessin envoye, la texture du jeu, le bloc pose et ses variantes.

    python3 outils/blocs_peuples/apercu.py [sortie.png]   (depuis la racine)
"""
import os
import sys

from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fabriquer import BLOCS, variantes, VARIANTES  # noqa: E402
from tuiles import _X0, _PAS, _COTE, PLANCHE, SOURCES, A_PART  # noqa: E402

T = 'src/main/resources/assets/lemopemodv2/textures/blocks/'
FOND = (34, 36, 42)
TEXTE = (230, 230, 230)
GRIS = (150, 154, 162)


def police(t):
    for p in ('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', '/usr/share/fonts/truetype/liberation/LiberationSans-Regular.ttf'):
        if os.path.exists(p):
            return ImageFont.truetype(p, t)
    return ImageFont.load_default()


def tex(n):
    return Image.open(T + n + '.png').convert('RGBA')


def ombre(im, k):
    px = im.load()
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            r, g, b, a = px[x, y]
            px[x, y] = (int(r * k), int(g * k), int(b * k), a)
    return im


def cube(dessus, cote, s=6, hauteur=16):
    """Bloc en perspective isometrique : dessus, face gauche, face droite (pixels nets). hauteur < 16 : dalle."""
    W = 32 * s
    out = Image.new('RGBA', (W, W + 2), (0, 0, 0, 0))
    d = dessus.load()
    c = cote.load()
    h = hauteur
    dy = (16 - h) * s  # une dalle descend le dessus
    # dessus : losange
    for y in range(16):
        for x in range(16):
            col = d[x, y]
            if col[3] == 0:
                continue
            cx = (x - y) * s + 16 * s
            cy = (x + y) * s // 2 + dy
            ImageDraw.Draw(out).polygon([(cx, cy), (cx + s, cy + s // 2), (cx, cy + s), (cx - s, cy + s // 2)], fill=col)
    for y in range(16 - h, 16):
        for x in range(16):
            col = c[x, y]
            if col[3] == 0:
                continue
            # face gauche
            g = tuple(int(v * 0.78) for v in col[:3]) + (255,)
            x0 = x * s
            y0 = 8 * s + x * s // 2 + y * s
            ImageDraw.Draw(out).polygon([(x0, y0), (x0 + s, y0 + s // 2), (x0 + s, y0 + s + s // 2), (x0, y0 + s)], fill=g)
            # face droite
            dcol = tuple(int(v * 0.62) for v in col[:3]) + (255,)
            x1 = 16 * s + x * s
            y1 = 16 * s - x * s // 2 + y * s
            ImageDraw.Draw(out).polygon([(x1, y1), (x1 + s, y1 - s // 2), (x1 + s, y1 + s // 2), (x1, y1 + s)], fill=dcol)
    return out


def dessin(nom):
    """La case du dessin envoye, telle quelle (agrandie)."""
    if nom in A_PART:
        return Image.open(os.path.join(SOURCES, nom + '.png')).convert('RGBA').resize((139, 139), Image.NEAREST)
    planche = Image.open(os.path.join(SOURCES, 'planche_gemini.jpeg')).convert('RGBA')
    for l, rang in enumerate(PLANCHE):
        if nom in rang:
            c = rang.index(nom)
            x0, y0 = int(_X0 + c * _PAS), int(_X0 + l * _PAS)
            return planche.crop((x0, y0, x0 + _COTE, y0 + _COTE))
    return None


def tuiles3(im):
    out = Image.new('RGBA', (48, 48))
    for i in range(3):
        for j in range(3):
            out.paste(im, (i * 16, j * 16))
    return out.resize((139, 139), Image.NEAREST)


def ligne(b):
    """Une rangee : dessin | texture | mosaique 3x3 | bloc | variantes."""
    t = b[6]
    cote_n, dessus_n = (t[0], t[1]) if isinstance(t, tuple) else (t, t)
    src = cote_n if not cote_n.startswith('ecailles_dragon_') else None
    if b[0] == 'bois_sylve':
        src = None
    H = 170
    im = Image.new('RGBA', (1500, H), FOND)
    dr = ImageDraw.Draw(im)
    f, fp = police(20), police(15)
    dr.text((10, 8), b[7], fill=TEXTE, font=f)
    dr.text((10, 34), b[0], fill=GRIS, font=fp)
    x = 10
    y = 26
    d = dessin(src) if src else None
    if d is not None:
        im.paste(d, (x + 210, y))
    else:
        dr.text((x + 230, y + 60), '(couleur tirée\n des écailles)', fill=GRIS, font=fp)
    cote, dessus = tex(cote_n), tex(dessus_n)
    im.paste(cote.resize((139, 139), Image.NEAREST), (x + 370, y), cote.resize((139, 139), Image.NEAREST))
    im.paste(tuiles3(cote), (x + 525, y))
    blocs = [cube(dessus, cote, 4)]
    for v in variantes(b):
        if v == 'dalle':
            blocs.append(cube(dessus, cote, 4, 8))
        elif v == 'tapis':
            blocs.append(cube(dessus, cote, 4, 1))
    xx = x + 690
    for c in blocs:
        im.paste(c, (xx, y + 4), c)
        xx += 140
    noms = [VARIANTES[v][1].lower() for v in variantes(b)]
    if noms:
        dr.text((xx + 10, y + 50), 'Variantes :\n' + ', '.join(noms), fill=TEXTE, font=fp)
    return im


def main(sortie):
    lignes = [ligne(b) for b in BLOCS if not b[0].startswith('bois_')]
    # le cercle eveille des elfes, qui reprend trois dessins
    cercle = [('pierre_sylve', 'cube', '', '', 0, [], 'pierre_sylve', 'Pierre de sylve (cercle éveillé)', None),
              ('bois_sylve', 'buche', '', '', 0, [], ('bois_sylve', 'bois_sylve_dessus'), 'Bois blanchi au glyphe (cercle éveillé)', None),
              ('minerais_givrelithe', 'cube', '', '', 0, [], 'minerais_givrelithe', 'Givrelithe (minerai, texture remplacée)', None)]
    for c in cercle:
        l = ligne(c)
        nom = {'pierre_sylve': 'pierre_sylve', 'bois_sylve': 'bois_blanchi_glyphe', 'minerais_givrelithe': 'givrelithe'}[c[0]]
        l.paste(dessin(nom), (220, 26))
        lignes.append(l)
    tete = Image.new('RGBA', (1500, 50), FOND)
    dr = ImageDraw.Draw(tete)
    f = police(17)
    for x, t in ((220, 'Ton dessin'), (380, 'Texture du jeu'), (535, 'Posé en mur 3×3'), (700, 'Bloc, dalle, tapis')):
        dr.text((x, 16), t, fill=TEXTE, font=f)
    H = 50 + sum(l.size[1] for l in lignes)
    out = Image.new('RGB', (1500, H), FOND)
    out.paste(tete, (0, 0))
    y = 50
    for l in lignes:
        out.paste(l, (0, y))
        y += l.size[1]
    out.save(sortie)
    print(sortie, out.size)


if __name__ == '__main__':
    main(sys.argv[1] if len(sys.argv) > 1 else 'apercu_blocs_peuples.png')
