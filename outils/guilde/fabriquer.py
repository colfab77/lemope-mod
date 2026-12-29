#!/usr/bin/env python3
"""Textures de la Grande Guilde : pieces, carte d'aventurier, tableau des quetes, hotel de ville,
(la maitresse de guilde : voir outils/hotesses).
Usage (depuis la racine du depot) : python3 outils/guilde/fabriquer.py"""
import os, random
from PIL import Image

R = 'src/main/resources/assets/lemopemodv2/textures'
os.makedirs(R + '/entities/guilde', exist_ok=True)
rnd = random.Random(77)


def hexa(h, a=255):
    h = h.lstrip('#')
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def melange(c, d, t):
    return tuple(int(c[i] + (d[i] - c[i]) * t) for i in range(4))


def bruit(c, f=10):
    k = rnd.randint(-f, f)
    return (max(0, min(255, c[0] + k)), max(0, min(255, c[1] + k)), max(0, min(255, c[2] + k)), c[3])


def sauver(im, chemin):
    im.save(R + '/' + chemin)
    print('ecrit', chemin)


# ------------------------------------------------------------------ pieces
METAUX = {
    'piece_cuivre': ('#7a3b1c', '#b8643a', '#e3955f', '#ffd0a0'),
    'piece_argent': ('#5c6470', '#9aa3ad', '#d4dae0', '#ffffff'),
    'piece_or': ('#7a5310', '#c58f1c', '#f2c94a', '#fff3b0'),
    'piece_mithril': ('#2e5a78', '#5fa8c8', '#a8e4f4', '#f0ffff'),
}


def piece(nom, cols):
    sombre, moyen, clair, eclat = [hexa(c) for c in cols]
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = im.load()
    cx, cy = 7.5, 8.0
    for y in range(16):
        for x in range(16):
            dx, dy = x - cx, (y - cy) * 1.05
            d = (dx * dx + dy * dy) ** 0.5
            if d > 6.6:
                continue
            if d > 5.6:
                c = sombre
            elif d > 4.7:
                # tranche en relief : eclairee en haut a gauche
                c = clair if (dx + dy) < 0 else moyen
            else:
                c = melange(moyen, clair, max(0, min(1, 0.55 - (dx + dy) / 10)))
            px[x, y] = c
    # embleme de la guilde : une etoile a quatre branches
    for (x, y) in [(7, 5), (7, 6), (7, 9), (7, 10), (5, 8), (6, 8), (8, 8), (9, 8), (7, 7), (7, 8), (6, 7), (8, 7), (6, 9), (8, 9)]:
        px[x, y] = sombre if (x, y) not in [(7, 7), (7, 8)] else eclat
    px[5, 4] = eclat
    px[4, 5] = eclat
    sauver(im, 'items/%s.png' % nom)


for n, c in METAUX.items():
    piece(n, c)

# ------------------------------------------------------------------ carte d'aventurier
im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
px = im.load()
papier, papier2, bord = hexa('#efe2c0'), hexa('#d8c79c'), hexa('#5a4220')
bleu, bleu2, orc, ors = hexa('#2c4a86'), hexa('#1a2c54'), hexa('#f2c94a'), hexa('#9a7420')
for y in range(3, 14):
    for x in range(1, 15):
        bordure = x in (1, 14) or y in (3, 13)
        px[x, y] = bord if bordure else bruit(papier if (x + y) % 5 else papier2, 6)
for x in range(2, 14):
    px[x, 4] = bleu
    px[x, 5] = bleu2
# sceau du rang
for (x, y) in [(3, 7), (4, 7), (5, 7), (3, 8), (5, 8), (3, 9), (4, 9), (5, 9), (3, 10), (4, 10), (5, 10)]:
    px[x, y] = orc
px[4, 8] = ors
# lignes d'ecriture
for y in (7, 9, 11):
    for x in range(7, 13 if y != 11 else 11):
        px[x, y] = hexa('#7a6a4a')
sauver(im, 'items/carte_aventurier.png')

# ------------------------------------------------------------------ tableau des quetes
bois, bois2, bois3 = hexa('#5a3a1e'), hexa('#3e2612'), hexa('#7a5230')
liege, liege2 = hexa('#b88a54'), hexa('#9c7040')
im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
px = im.load()
for y in range(16):
    for x in range(16):
        if x in (0, 15) or y in (0, 15):
            px[x, y] = bois2
        elif x in (1, 14) or y in (1, 14):
            px[x, y] = bois3 if (x + y) % 3 else bois
        else:
            px[x, y] = bruit(liege if rnd.random() < 0.7 else liege2, 8)
# affiches : (x0, y0, x1, y1, couleur du papier, couleur du sceau)
affiches = [(2, 2, 6, 7, '#f2e8cc', '#c0392b'), (8, 2, 13, 6, '#e8f0f8', '#2c4a86'), (3, 9, 7, 13, '#f8f0d8', '#2e8b57'),
            (9, 8, 13, 13, '#f2e0b8', '#d4a020')]
for (x0, y0, x1, y1, c, s) in affiches:
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px[x, y] = bruit(hexa(c), 5)
    for y in range(y0 + 2, y1, 2):
        for x in range(x0 + 1, x1):
            if rnd.random() < 0.8:
                px[x, y] = hexa('#6a5a48')
    px[(x0 + x1) // 2, y0] = hexa(s)
    px[x1 - 1, y1 - 1] = hexa(s)
# (plus enregistre : le panneau a son modele 3D dans panneau.py ; le dessin reste pour ne pas changer le hasard des textures suivantes)
im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
px = im.load()
for y in range(16):
    for x in range(16):
        px[x, y] = bruit(bois3 if (y // 2) % 2 else bois, 6)
# (plus enregistre : le panneau a son modele 3D dans panneau.py ; le dessin reste pour ne pas changer le hasard des textures suivantes)

# ------------------------------------------------------------------ hotel de ville (socle, colonne, plateau)
pierre, pierre2, pierre3 = hexa('#8c8f96'), hexa('#6c6f76'), hexa('#a9adb4')
im = Image.new('RGBA', (16, 16))
px = im.load()
for y in range(16):
    for x in range(16):
        c = pierre if (x // 8 + y // 4) % 2 else pierre3
        if y % 4 == 3 or (x + (4 if (y // 4) % 2 else 0)) % 8 == 7:
            c = pierre2
        px[x, y] = bruit(c, 6)
for x in range(16):
    px[x, 0] = orc if x % 2 else ors
sauver(im, 'blocks/hotel_de_ville_socle.png')
im = Image.new('RGBA', (16, 16))
px = im.load()
chene, chene2 = hexa('#4a3018'), hexa('#3a2410')
for y in range(16):
    for x in range(16):
        px[x, y] = bruit(chene if (x % 4) else chene2, 6)
# banniere bleue et or au milieu de la colonne
for y in range(1, 15):
    for x in range(5, 11):
        px[x, y] = bleu if y < 13 or (x in (5, 6, 9, 10)) else (0, 0, 0, 0)
        if y >= 13 and x in (7, 8):
            px[x, y] = chene
for y in range(1, 13):
    px[5, y] = bleu2
    px[10, y] = bleu2
for (x, y) in [(7, 4), (8, 4), (6, 5), (7, 5), (8, 5), (9, 5), (7, 6), (8, 6), (7, 7), (8, 7), (6, 8), (9, 8)]:
    px[x, y] = orc
px[7, 5] = hexa('#fff3b0')
sauver(im, 'blocks/hotel_de_ville_colonne.png')
im = Image.new('RGBA', (16, 16))
px = im.load()
# dessus : une carte de la cite (parchemin) dans un cadre d'or
for y in range(16):
    for x in range(16):
        if x in (0, 15) or y in (0, 15):
            px[x, y] = ors
        elif x in (1, 14) or y in (1, 14):
            px[x, y] = orc
        else:
            px[x, y] = bruit(papier if rnd.random() < 0.8 else papier2, 5)
for (x, y) in [(4, 4), (5, 4), (4, 5), (10, 4), (11, 4), (11, 5), (4, 10), (4, 11), (5, 11), (11, 10), (10, 11), (11, 11)]:
    px[x, y] = hexa('#7a6a4a')
for i in range(3, 13):
    px[i, 8] = hexa('#9c8a64')
    px[8, i] = hexa('#9c8a64')
for (x, y) in [(7, 7), (8, 7), (7, 8), (8, 8)]:
    px[x, y] = hexa('#c0392b')
sauver(im, 'blocks/hotel_de_ville_dessus.png')
im = Image.new('RGBA', (16, 16))
px = im.load()
for y in range(16):
    for x in range(16):
        px[x, y] = bruit(orc if y in (0, 15) else (ors if y in (1, 14) else chene), 5)
sauver(im, 'blocks/hotel_de_ville_plateau.png')

# (la maitresse de guilde a maintenant son modele GeckoLib : outils/hotesses/fabriquer.py)
