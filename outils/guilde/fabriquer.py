#!/usr/bin/env python3
"""Textures de la Grande Guilde : pieces, carte d'aventurier, tableau des quetes, hotel de ville,
et la tenue provisoire de la maitresse de guilde (peau de joueur 64x64, bras fins).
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
sauver(im, 'blocks/tableau_quetes.png')
im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
px = im.load()
for y in range(16):
    for x in range(16):
        px[x, y] = bruit(bois3 if (y // 2) % 2 else bois, 6)
sauver(im, 'blocks/tableau_quetes_cote.png')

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

# ------------------------------------------------------------------ maitresse de guilde (peau 64x64, bras fins)
S = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
P = S.load()
peau, peau2, peau3 = hexa('#f2d2b6'), hexa('#e0b898'), hexa('#c99878')
cheveux, cheveux2, cheveux3 = hexa('#8a3a22'), hexa('#6a2614'), hexa('#b0583a')
chemise, chemise2 = hexa('#f4f0e6'), hexa('#d8d2c4')
gilet, gilet2, gilet3 = hexa('#1e2a4a'), hexa('#141c34'), hexa('#2c3e6a')
jupe, jupe2 = hexa('#22305a'), hexa('#18223f')
bottes, bottes2 = hexa('#4a2e1a'), hexa('#341e10')
yeux, blanc, levres = hexa('#2e8b57'), hexa('#ffffff'), hexa('#c0605a')


def rect(x0, y0, x1, y1, c, f=0):
    for y in range(y0, y1):
        for x in range(x0, x1):
            P[x, y] = bruit(c, f) if f else c


def faces(x, y, w, h, d, c, f=6):
    """Les 6 faces d'une boite (largeur w, hauteur h, profondeur d) a partir du coin (x, y) de la peau."""
    rect(x + d, y, x + d + w, y + d, c, f)            # dessus
    rect(x + d + w, y, x + d + 2 * w, y + d, c, f)    # dessous
    rect(x, y + d, x + 2 * (d + w), y + d + h, c, f)  # cote droit, avant, cote gauche, arriere


# ---- tete (8x8x8 en 0,0)
faces(0, 0, 8, 8, 8, peau, 3)
# cheveux : dessus, arriere, cotes, frange
rect(8, 0, 16, 8, cheveux, 6)
rect(24, 8, 32, 16, cheveux, 6)
rect(0, 8, 8, 13, cheveux, 6)
rect(16, 8, 24, 13, cheveux, 6)
rect(0, 13, 3, 16, cheveux, 6)
rect(21, 13, 24, 16, cheveux, 6)
rect(8, 8, 16, 10, cheveux, 6)
P[8, 10] = cheveux
P[15, 10] = cheveux
P[9, 10] = cheveux2
P[14, 10] = cheveux2
# visage (avant : x 8..15, y 8..15)
for (x, y) in [(9, 11), (10, 11), (13, 11), (14, 11)]:
    P[x, y] = blanc
P[10, 11] = yeux
P[13, 11] = yeux
P[9, 10] = cheveux2
P[14, 10] = cheveux2
P[11, 13] = peau3
P[12, 13] = peau3
P[11, 14] = levres
P[12, 14] = levres
P[9, 13] = hexa('#f0b0a0')
P[14, 13] = hexa('#f0b0a0')
# calque des cheveux (chignon et meches) : tete +32
rect(40, 0, 48, 8, cheveux2, 6)
rect(56, 8, 64, 16, cheveux, 6)
rect(32, 8, 40, 16, (0, 0, 0, 0))
rect(48, 8, 56, 16, (0, 0, 0, 0))
for y in range(8, 16):
    P[32, y] = cheveux2
    P[33, y] = cheveux
    P[55, y] = cheveux2
    P[54, y] = cheveux
rect(40, 8, 48, 9, cheveux3, 4)
# chignon : une bosse sur l'arriere, avec une barrette d'or
rect(58, 9, 62, 13, cheveux3, 5)
P[59, 13] = hexa('#f2c94a')
P[60, 13] = hexa('#f2c94a')
# boucles d'oreilles (cotes de la tete)
P[3, 14] = hexa('#f2c94a')
P[20, 14] = hexa('#f2c94a')

# ---- corps (8x12x4 en 16,16)
faces(16, 16, 8, 12, 4, chemise, 4)
# gilet bleu nuit (avant x 20..27, y 20..31 ; arriere x 32..39)
rect(20, 23, 28, 30, gilet, 5)
rect(32, 23, 40, 30, gilet, 5)
rect(16, 23, 20, 30, gilet, 5)
rect(28, 23, 32, 30, gilet, 5)
for y in range(23, 30):
    P[23, y] = chemise2
    P[24, y] = chemise2
for y in (24, 26, 28):
    P[22, y] = hexa('#f2c94a')
    P[25, y] = hexa('#f2c94a')
# col et foulard
rect(22, 20, 26, 22, chemise, 2)
P[23, 22] = hexa('#c0392b')
P[24, 22] = hexa('#c0392b')
# ceinture d'or et broche de la guilde
for x in range(16, 40):
    P[x, 30] = hexa('#9a7420')
    P[x, 31] = jupe
P[23, 30] = hexa('#f2c94a')
P[24, 30] = hexa('#fff3b0')

# ---- bras fins (3x12x4) : droit en 40,16 ; gauche en 32,48
for (bx, by) in [(40, 16), (32, 48)]:
    rect(bx + 4, by, bx + 7, by + 4, chemise, 3)
    rect(bx + 7, by, bx + 10, by + 4, peau, 3)
    rect(bx, by + 4, bx + 14, by + 13, chemise, 4)
    rect(bx, by + 13, bx + 14, by + 14, gilet3, 0)
    rect(bx, by + 14, bx + 14, by + 16, peau, 3)

# ---- jambes : longue jupe bleu nuit puis bottes (droite en 0,16 ; gauche en 16,48)
for (jx, jy) in [(0, 16), (16, 48)]:
    rect(jx + 4, jy, jx + 8, jy + 4, jupe, 4)
    rect(jx + 8, jy, jx + 12, jy + 4, bottes2, 3)
    rect(jx, jy + 4, jx + 16, jy + 13, jupe, 5)
    rect(jx, jy + 13, jx + 16, jy + 16, bottes, 4)
    for x in range(jx, jx + 16):
        P[x, jy + 12] = jupe2
        P[x, jy + 15] = bottes2
# calque des jambes : bas de la jupe un peu plus large (0,32 et 0,48)
for (jx, jy) in [(0, 32), (0, 48)]:
    rect(jx, jy + 4, jx + 16, jy + 12, (0, 0, 0, 0))
    for x in range(jx, jx + 16):
        P[x, jy + 11] = gilet3
# calque du corps : gilet un peu en relief (16,32)
rect(16, 36, 40, 48, (0, 0, 0, 0))
for x in range(20, 28):
    P[x, 45] = hexa('#9a7420')

sauver(S, 'entities/guilde/maitresse_guilde.png')
