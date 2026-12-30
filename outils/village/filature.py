"""La Filature des Arachnes : une araignee geante accroupie, on entre entre ses pattes ; au niveau 2, elle garde une tour de soie.
Plans des niveaux 1 et 2, appeles par fabriquer.py et niveau2.py.

    python3 outils/village/fabriquer.py DOSSIER filature      (niveau 1, depuis la racine)
    python3 outils/village/niveau2.py DOSSIER filature        (niveau 2)
"""
from plan import Plan
from relais import lampe

A, B = 'oak', 'spruce'
NOIR, GRIS, ROUGE, SOIE = 'black_concrete', 'black_terracotta', 'red_concrete', 'white_wool'
CX = 6


def bulbe(p, cx, cy, cz, rx, ry, rz, bloc, bas=0):
    """Une coque creuse ; bloc(x, y, z) choisit la matiere."""
    def dans(x, y, z):
        return (x / (rx + 0.3)) ** 2 + (y / (ry + 0.3)) ** 2 + (z / (rz + 0.3)) ** 2 <= 1
    vus = []
    for x in range(-int(rx) - 1, int(rx) + 2):
        for y in range(-int(ry) - 1, int(ry) + 2):
            for z in range(-int(rz) - 1, int(rz) + 2):
                if cy + y < bas or not dans(x, y, z):
                    continue
                if all(dans(x + a, y + b, z + c) for a, b, c in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, 0, 1), (0, 0, -1))) and cy + y > bas:
                    vus.append((cx + x, cy + y, cz + z))
                    continue
                p.set(cx + x, cy + y, cz + z, bloc(x, y, z))
    for q in vus:
        p.b.pop(q, None)


def patte(p, points):
    """Une patte, d'un point a l'autre."""
    for (x0, y0, z0), (x1, y1, z1) in zip(points, points[1:]):
        n = max(abs(x1 - x0), abs(y1 - y0), abs(z1 - z0))
        for i in range(n + 1):
            q = tuple(round(a + (b - a) * i / n) for a, b in ((x0, x1), (y0, y1), (z0, z1)))
            if q not in p.b:
                p.set(q[0], q[1], q[2], GRIS)


def pattes(p, y):
    for s in (-1, 1):
        for dep, genou, pied in (((2, 3), (4, 1), (4, 0)), ((3, 4), (5, 3), (6, 2)), ((3, 7), (5, 7), (6, 7)), ((3, 9), (5, 10), (6, 11))):
            patte(p, [(CX + s * dep[0], y, dep[1]), (CX + s * genou[0], y + 2, genou[1]), (CX + s * pied[0], 1, pied[1])])


def tete(p, y):
    """La tete et ses huit yeux, au-dessus de la porte."""
    p.boite(4, y, 2, 8, y + 2, 4, NOIR)
    p.boite(5, y, 1, 7, y + 1, 1, NOIR)
    for x in (4, 8):
        p.b.pop((x, y + 2, 2), None)
    for x in (5, 7):
        p.set(x, y + 1, 1, ROUGE)
        p.set(x, y + 2, 2, ROUGE)
    for x in (4, 8):
        p.set(x, y + 1, 2, ROUGE)
    p.set(6, y + 2, 2, NOIR)
    for x in (5, 7):  # les crochets
        p.set(x, y - 1, 1, 'bone_block', axis='y')


def entree(p):
    for x in (4, 5, 7, 8):
        p.boite(x, 1, 3, x, 3, 3, A + '_log', axis='y')
    p.set(CX, 3, 3, A + '_planks')
    p.porte(CX, 1, 3, B, 'south')
    for x in (5, 6, 7):
        for z in (0, 1, 2):
            p.set(x, 0, z, 'polished_andesite' if (x + z) % 2 else 'andesite')
        p.set(x, 0, 3, B + '_planks')


def sol(p, z0, z1, r):
    for z in range(z0, z1 + 1):
        for x in range(CX - r, CX + r + 1):
            if (x, 0, z) not in p.b or p.nom_en((x, 0, z)) in (NOIR, GRIS, ROUGE):
                if (x - CX) ** 2 + (z - 8) ** 2 <= (r + 0.4) ** 2 or z < 6 and abs(x - CX) <= 2:
                    p.set(x, 0, z, B + '_planks')


def robe(x, y, z):
    """Le noir de la Veuve, et le sablier rouge sur le dos."""
    if y >= 2 and abs(x) <= max(0, 2 - abs(abs(z) - 2)) and abs(z) <= 3:
        return ROUGE
    return GRIS if (x * 3 + y * 5 + z * 7) % 5 == 0 else NOIR


def salle(p):
    for x in (4, 8):
        p.set(x, 1, 11, 'loom', facing='north')
    p.set(5, 1, 11, 'chest', facing='north', type='single', waterlogged=False)
    p.set(7, 1, 11, 'chest', facing='north', type='single', waterlogged=False)
    p.set(6, 1, 11, 'barrel', facing='up', open=False)
    for x in (5, 6, 7):
        for z in (6, 7, 8, 9):
            p.set(x, 1, z, 'red_carpet' if x == 6 or z in (6, 9) else 'white_carpet')


def filature_1():
    p = Plan('filature', (13, 11, 13))
    bulbe(p, CX, 3, 8, 4, 5, 4, robe)
    sol(p, 4, 12, 4)
    p.vide(5, 1, 4, 7, 3, 5)
    for x in (4, 8):
        p.boite(x, 1, 4, x, 3, 4, GRIS)
    pattes(p, 4)
    entree(p)
    tete(p, 4)
    p.set(CX, 3, 2, 'lantern', hanging=True, waterlogged=False)
    salle(p)
    for x, s in ((2, 1), (10, -1)):  # deux fenetres de soie dans les flancs
        for z in (7, 8, 9):
            if (x, 2, z) in p.b:
                p.set(x, 2, z, 'white_stained_glass')
    p.set(3, 1, 10, SOIE)
    p.set(3, 1, 9, SOIE)
    p.set(3, 2, 10, SOIE)
    p.set(9, 1, 10, 'crafting_table')
    p.set(9, 1, 6, 'bookshelf')
    p.set(3, 1, 6, 'barrel', facing='up', open=False)
    p.set(CX, 7, 8, 'chain', axis='y')
    lampe(p, CX, 6, 8)
    lampe(p, 9, 1, 9, False)
    lampe(p, 4, 1, 5, False)
    lampe(p, 3, 3, 10, False)
    return p


def filature_2():
    p = Plan('filature', (13, 21, 13))
    # la tour de soie : un grand cocon cerne d'anneaux, plus fin vers le haut
    rayon = {0: 4, 6: 4, 7: 3, 13: 3, 14: 2, 18: 1}
    r = 4
    for y in range(0, 19):
        r = rayon.get(y, r)
        for x in range(-r - 1, r + 2):
            for z in range(-r - 1, r + 2):
                d = (x * x + z * z) ** 0.5
                if d > r + 0.45:
                    continue
                if y == 0 or y in (6, 13):
                    p.set(CX + x, y, 8 + z, B + '_planks' if d <= r - 0.6 else GRIS)
                elif d > r - 0.6 or y == 18:
                    p.set(CX + x, y, 8 + z, 'white_concrete' if (x + z + y) % 4 == 0 else 'white_wool' if y > 1 else 'polished_andesite')
    p.vide(5, 1, 4, 7, 3, 5)
    entree(p)
    # l'araignee est montee contre la tour, la tete au-dessus de la porte
    for x, y, z in ((4, 5, 3), (5, 5, 3), (6, 5, 3), (7, 5, 3), (8, 5, 3)):
        p.set(x, y, z, NOIR)
    tete(p, 5)
    for y, l in ((8, 1), (9, 2), (10, 2), (11, 2), (12, 1)):
        for x in range(CX - l, CX + l + 1):
            for z in (2, 3, 4) if 9 <= y <= 11 else (3, 4):
                p.set(x, y, z, ROUGE if z == 2 and x == CX or z == 2 and y in (9, 11) and abs(x - CX) == 1 else NOIR)
    for s in (-1, 1):
        for dep, genou, pied in (((2, 6, 3), (4, 5, 1), (5, 1, 0)), ((2, 7, 3), (5, 7, 3), (6, 1, 4)), ((2, 9, 3), (5, 10, 5), (4, 9, 8)), ((2, 11, 3), (4, 14, 5), (3, 13, 9))):
            patte(p, [(CX + s * q[0], q[1], q[2]) for q in (dep, genou, pied)])
    p.set(CX, 4, 2, 'chain', axis='y')
    p.set(CX, 3, 2, 'lantern', hanging=True, waterlogged=False)
    # la grande toile au sommet
    for i in range(-5, 6):
        for j in range(-4, 5):
            if i * i + j * j <= 22 and 16 + j <= 20 and (CX + i, 16 + j, 8) not in p.b and abs(i) >= 2 + (16 + j < 14):
                p.set(CX + i, 16 + j, 8, 'white_stained_glass_pane')
    salle(p)
    for x in (2, 10):
        for z in (7, 9):
            if (x, 2, z) in p.b:
                p.set(x, 2, z, 'white_stained_glass')
    for x in (3, 9):
        p.set(x, 8, 8, 'white_stained_glass')
        p.set(x, 9, 8, 'white_stained_glass')
    p.set(3, 1, 10, SOIE)
    p.set(9, 1, 10, 'crafting_table')
    p.set(9, 1, 6, 'bookshelf')
    p.set(3, 1, 6, 'barrel', facing='up', open=False)
    # l'echelle, l'atelier des tentures, puis le grenier a soie
    for y in range(1, 7):
        p.set(8, y, 8, 'ladder', facing='west', waterlogged=False)
        if y < 6:
            p.set(9, y, 8, B + '_log', axis='y')
    p.set(4, 7, 9, 'loom', facing='east')
    p.set(4, 7, 7, 'loom', facing='east')
    p.set(6, 7, 10, 'chest', facing='north', type='single', waterlogged=False)
    p.set(7, 7, 10, SOIE)
    p.set(5, 7, 10, 'red_wool')
    for x, y, z in ((6, 5, 6), (6, 5, 10), (6, 12, 8)):
        lampe(p, x, y, z)
    lampe(p, 4, 1, 5, False)
    lampe(p, 8, 1, 5, False)
    lampe(p, 6, 7, 6, False)
    return p
