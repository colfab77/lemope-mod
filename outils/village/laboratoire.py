"""Le Laboratoire des Tortues : une tortue geante couchee entre deux bassins de lotus, on entre sous sa tete ; au niveau 2, elle porte une pagode.
Plans des niveaux 1 et 2, appeles par fabriquer.py et niveau2.py.

    python3 outils/village/fabriquer.py DOSSIER laboratoire      (niveau 1, depuis la racine)
    python3 outils/village/niveau2.py DOSSIER laboratoire        (niveau 2)
"""
import math

from plan import Plan
from relais import lampe

A, B = 'oak', 'spruce'
ECAILLE, JOINT, BORD, PEAU = 'prismarine_bricks', 'dark_prismarine', 'yellow_terracotta', 'lime_terracotta'


def carapace(p, cx, cz, rx, ry, rz, verre):
    """Un dome en ecailles ; verre : une ecaille sur deux laisse passer le jour."""
    def dans(x, y, z):
        return (x / (rx + 0.3)) ** 2 + (max(0, y) / (ry + 0.3)) ** 2 + (z / (rz + 0.3)) ** 2 <= 1
    centres = [(0, ry, 0)]
    for n, el, dec in ((6, 0.75, 0), (10, 0.22, 0.5)):
        for i in range(n):
            a = 2 * math.pi * (i + dec) / n
            centres.append((rx * math.cos(a) * math.cos(el), ry * math.sin(el), rz * math.sin(a) * math.cos(el)))
    R = int(max(rx, rz)) + 1
    for x in range(-R, R + 1):
        for z in range(-R, R + 1):
            for y in range(0, int(ry) + 1):
                if not dans(x, y, z):
                    continue
                if y == 0:
                    p.set(cx + x, 0, cz + z, B + '_planks')
                peau = not all(dans(x + a, y + b, z + c) for a, b, c in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, 0, 1), (0, 0, -1)))
                if not peau:
                    continue
                if y == 0:
                    p.set(cx + x, 0, cz + z, BORD)
                    continue
                d = sorted((math.dist((x, y, z), c), i) for i, c in enumerate(centres))
                if y == 1:
                    b = BORD
                elif d[1][0] - d[0][0] < 0.6:
                    b = JOINT
                elif verre and d[0][1] in verre and d[1][0] - d[0][0] > 1.4:
                    b = 'lime_stained_glass'
                else:
                    b = ECAILLE
                p.set(cx + x, y, cz + z, b)


def bassin(p, x0, z0, x1, z1):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            b = x in (x0, x1) or z in (z0, z1)
            p.set(x, 0, z, 'mossy_stone_bricks' if b and (x + z) % 2 else 'stone_bricks' if b else 'water', **({} if b else {'level': 0}))


def tete(p, x, y, z):
    """La tete, tournee vers la rue, au-dessus de la porte."""
    p.boite(x - 1, y, z, x + 1, y + 1, z + 2, PEAU)
    p.boite(x - 1, y + 2, z + 1, x + 1, y + 2, z + 2, PEAU)
    for s in (-1, 1):
        p.set(x + s, y + 1, z, 'black_concrete')
    p.set(x, y + 2, z, PEAU)
    p.set(x, y, z, 'yellow_terracotta')


def lotus(p, x, y, z, grand):
    """Une fleur de lotus ouverte, coeur de lumiere."""
    n = 3 if grand else 2
    for a in range(-n, n + 1):
        for b in range(-n, n + 1):
            d = max(abs(a), abs(b))
            if d <= 1:
                p.set(x + a, y, z + b, 'magenta_wool' if d else 'glowstone')
            elif d == 2 and (0 in (a, b) or abs(a) == abs(b)):
                p.set(x + a, y + 1, z + b, 'pink_wool')
            elif d == 2 and grand:
                p.set(x + a, y, z + b, 'pink_wool')
            elif d == 3 and 0 in (a, b):
                p.set(x + a, y + 2, z + b, 'white_wool')
    if grand:
        for a in (-2, 2):
            for b in (-2, 2):
                p.set(x + a, y + 2, z + b, 'white_wool')
    p.set(x, y + 1, z, 'glowstone')


def porche(p):
    for x in (5, 6, 7):
        for z in (0, 1, 2):
            p.set(x, 0, z, 'stone_bricks' if (x + z) % 3 else 'mossy_stone_bricks')
    bassin(p, 0, 0, 4, 2)
    bassin(p, 8, 0, 12, 2)
    for x, z in ((1, 1), (3, 1), (10, 1)):
        p.set(x, 1, z, 'lily_pad')


def entree(p, z):
    for x in (5, 6, 7):
        for y in (1, 2, 3):
            p.set(x, y, z, A + '_log', axis='y')
    p.porte(6, 1, z, B, 'south')


def pattes(p, zav, zar):
    for x, s in ((1, 1), (11, -1)):
        for z in (zav, zar):
            for dx in (0, s):
                for dz in (0, 1):
                    if (x + dx - s, 1, z + dz) not in p.b:
                        p.set(x + dx - s, 0, z + dz, PEAU)
                        p.set(x + dx - s, 1, z + dz, PEAU)


def laboratoire_1():
    p = Plan('laboratoire', (13, 14, 13))
    carapace(p, 6, 7, 5, 7, 4.6, (1, 3, 5))
    porche(p)
    pattes(p, 3, 10)
    for y in (1, 2, 3):
        for x in (5, 6, 7):
            for z in (2, 3, 4):
                p.b.pop((x, y, z), None)
    entree(p, 3)
    tete(p, 6, 4, 1)
    p.set(6, 1, 12, PEAU)
    lotus(p, 6, 8, 7, False)
    # dedans : les alambics, l'herbier, le bassin d'essai
    for x in (4, 8):
        p.set(x, 1, 10, 'smooth_stone')
        p.set(x, 2, 10, 'brewing_stand', has_bottle_0=True, has_bottle_1=True, has_bottle_2=False)
    p.set(6, 1, 10, 'cauldron', level=3)
    p.set(5, 1, 10, 'chest', facing='north', type='single', waterlogged=False)
    p.set(7, 1, 10, 'chest', facing='north', type='single', waterlogged=False)
    p.set(3, 1, 9, 'barrel', facing='up', open=False)
    p.set(9, 1, 9, 'composter', level=5)
    p.set(3, 1, 6, 'bookshelf')
    p.set(3, 2, 6, 'potted_blue_orchid')
    p.set(9, 1, 6, 'bookshelf')
    p.set(9, 2, 6, 'potted_fern')
    p.set(9, 1, 7, 'lectern', facing='west', has_book=False, powered=False)
    for x in (5, 6, 7):
        for z in (6, 7):
            p.set(x, 1, z, 'lime_carpet' if (x + z) % 2 else 'pink_carpet')
    p.set(6, 6, 7, 'chain', axis='y')
    lampe(p, 6, 5, 7)
    lampe(p, 6, 3, 2)
    lampe(p, 3, 1, 8, False)
    lampe(p, 8, 1, 5, False)
    return p


def etage(p, x0, z0, x1, z1, y, h):
    """Un etage de pagode : poteaux, murs blancs, fenetres, et son toit releve aux coins."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            bx, bz = x in (x0, x1), z in (z0, z1)
            p.set(x, y, z, B + '_planks')
            if bx or bz:
                for k in range(1, h):
                    milieu = (x if bz else z) == ((x0 + x1) // 2 if bz else (z0 + z1) // 2)
                    p.set(x, y + k, z, A + '_log' if bx and bz else 'glass_pane' if milieu and k in (1, 2) else 'white_terracotta', **({'axis': 'y'} if bx and bz else {}))
    yy = y + h
    for x in range(x0 - 1, x1 + 2):
        for z in range(z0 - 1, z1 + 2):
            bx, bz = x in (x0 - 1, x1 + 1), z in (z0 - 1, z1 + 1)
            if bx and bz:
                p.set(x, yy, z, B + '_slab', type='top')
                p.set(x, yy + 1, z, 'pink_terracotta')
            elif bx or bz:
                p.set(x, yy, z, B + '_stairs', facing='east' if x == x0 - 1 else 'west' if bx else 'south' if z == z0 - 1 else 'north')
            else:
                p.set(x, yy, z, 'pink_terracotta')


def laboratoire_2():
    p = Plan('laboratoire', (13, 24, 13))
    carapace(p, 6, 7, 6, 6, 4.9, (1, 3, 5))
    porche(p)
    pattes(p, 3, 11)
    for y in (1, 2, 3):
        for x in (5, 6, 7):
            for z in (2, 3, 4):
                p.b.pop((x, y, z), None)
    entree(p, 3)
    tete(p, 6, 4, 1)
    p.set(6, 1, 12, PEAU)
    p.vide(3, 5, 5, 9, 7, 10)
    etage(p, 3, 4, 9, 10, 6, 5)
    etage(p, 4, 5, 8, 9, 12, 4)
    p.vide(5, 11, 6, 7, 11, 8)
    lotus(p, 6, 17, 7, True)
    # en bas
    for x in (3, 9):
        p.set(x, 1, 10, 'smooth_stone')
        p.set(x, 2, 10, 'brewing_stand', has_bottle_0=True, has_bottle_1=True, has_bottle_2=True)
    p.set(5, 1, 11, 'cauldron', level=3)
    p.set(7, 1, 11, 'cauldron', level=3)
    p.set(4, 1, 11, 'chest', facing='north', type='single', waterlogged=False)
    p.set(8, 1, 11, 'chest', facing='north', type='single', waterlogged=False)
    p.set(2, 1, 9, 'barrel', facing='up', open=False)
    p.set(2, 1, 8, 'barrel', facing='up', open=False)
    p.set(10, 1, 9, 'composter', level=5)
    p.set(10, 1, 8, 'composter', level=8)
    for x in (2, 10):
        p.set(x, 1, 6, 'bookshelf')
        p.set(x, 2, 6, 'potted_blue_orchid' if x == 2 else 'potted_fern')
    p.set(10, 1, 7, 'lectern', facing='west', has_book=False, powered=False)
    for x in (5, 6, 7):
        for z in (6, 7):
            p.set(x, 1, z, 'lime_carpet' if (x + z) % 2 else 'pink_carpet')
    for x, z in ((4, 7), (8, 7), (4, 10), (8, 10)):
        lampe(p, x, 5, z)
    lampe(p, 6, 3, 2)
    # l'echelle, puis la serre des graines rares
    p.boite(6, 1, 10, 6, 6, 10, A + '_log', axis='y')
    for y in range(1, 7):
        p.set(6, y, 9, 'ladder', facing='north', waterlogged=False)
    p.set(4, 7, 5, 'chest', facing='south', type='single', waterlogged=False)
    p.set(8, 7, 5, 'bookshelf')
    p.set(4, 7, 9, 'crafting_table')
    p.set(4, 8, 9, 'potted_pink_tulip')
    p.set(8, 7, 9, 'bookshelf')
    p.set(8, 8, 9, 'potted_azure_bluet')
    lampe(p, 5, 10, 5)
    lampe(p, 7, 10, 9)
    lampe(p, 2, 1, 5, False)
    lampe(p, 10, 1, 5, False)
    return p
