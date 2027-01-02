"""L'Infirmerie : une longue maison blanche au pied de pierre, une croix rouge sur le pignon, des lits a rideaux et un jardin d'herbes.
Plans des niveaux 1 et 2, appeles par fabriquer.py et niveau2.py.

    python3 outils/village/fabriquer.py DOSSIER infirmerie      (niveau 1, depuis la racine)
    python3 outils/village/niveau2.py DOSSIER infirmerie        (niveau 2)
"""
from plan import Plan
from relais import lampe

A, B = 'oak', 'spruce'
BLANC, PIED, CROIX = 'white_concrete', 'cobblestone', 'red_wool'
X0, X1, Z0, Z1, CX = 1, 11, 3, 11, 6


def etage(p, y0, y1, pied):
    """Quatre murs blancs entre poteaux, de y0 a y1, avec leurs fenetres."""
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            bx, bz = x in (X0, X1), z in (Z0, Z1)
            if not bx and not bz:
                continue
            poteau = bx and z in (Z0, 7, Z1) or bz and x in (X0, 4, 8, X1)
            for y in range(y0, y1 + 1):
                if poteau:
                    p.set(x, y, z, A + '_log', axis='y')
                else:
                    p.set(x, y, z, PIED if pied and y == y0 else BLANC)
    for z in (4, 5, 9, 10):
        for x in (X0, X1):
            p.set(x, y0 + 1, z, 'glass_pane')
    p.set(CX, y0 + 1, Z1, 'glass_pane')


def toit(p, y0):
    """Faitage vers la rue, pignons blancs, et la croix rouge au-dessus de la porte."""
    for z in range(Z0 - 1, Z1 + 2):
        for k in range(6):
            for x, f in ((X0 - 1 + k, 'east'), (X1 + 1 - k, 'west')):
                p.set(x, y0 + k, z, B + '_stairs', facing=f)
                if k:
                    p.set(x, y0 + k - 1, z, B + '_stairs', facing='west' if f == 'east' else 'east', half='top')
        p.set(CX, y0 + 5, z, B + '_planks')
        p.set(CX, y0 + 6, z, B + '_slab', type='bottom')
    for z in (Z0, Z1):
        for y in range(y0, y0 + 5):
            for x in range(X0 + y - y0, X1 - (y - y0) + 1):
                if (x, y, z) not in p.b:
                    p.set(x, y, z, BLANC)
    for x, y in ((CX, 1), (CX, 2), (CX, 3), (CX - 1, 2), (CX + 1, 2)):
        p.set(x, y0 + y, Z0, CROIX)
        if y0 > 6:
            p.set(x, y0 + y, Z1, CROIX)


def porche(p):
    for x in (5, 6, 7):
        for z in (0, 1, 2):
            p.set(x, 0, z, 'stone_bricks' if (x + z) % 3 else 'mossy_stone_bricks')
    for x in (4, 8):
        p.set(x, 1, 1, A + '_fence')
        p.set(x, 2, 1, A + '_fence')
        p.set(x, 3, 1, A + '_fence')
    for x in range(4, 9):
        p.set(x, 4, 1, B + '_slab', type='bottom')
        p.set(x, 4, 2, B + '_slab', type='bottom')
    lampe(p, CX, 3, 1)
    # le jardin des simples, de chaque cote
    for x in (1, 2, 3, 9, 10, 11):
        p.set(x, 0, 1, 'coarse_dirt')
        p.set(x, 1, 1, ('cornflower', 'azure_bluet', 'dandelion', 'allium', 'oxeye_daisy', 'poppy')[x % 6])
    p.set(0, 1, 1, 'composter', level=4)
    p.set(12, 1, 1, 'barrel', facing='up', open=False)


def sol(p, y):
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            p.set(x, y, z, PIED if y == 0 and (x in (X0, X1) or z in (Z0, Z1)) else B + '_planks')


def chambree(p, y, zs):
    """Deux rangees de lits blancs, la tete au mur, un rideau et un chevet entre eux."""
    for z in zs:
        p.lit(X0 + 2, y, z, 'west', 'white')
        p.lit(X1 - 2, y, z, 'east', 'white')
    for x in (X0 + 1, X1 - 1):
        p.set(x, y, 7, 'bookshelf' if y > 2 else A + '_planks')
        p.set(x, y + 1, 7, 'potted_azure_bluet' if x < CX else 'potted_cornflower')
    for z in range(5, 10):
        for x in (5, 6, 7):
            p.set(x, y, z, 'red_carpet' if x == CX else 'white_carpet')


def soins(p):
    """Le fond de la salle : remedes, eau chaude et pansements."""
    p.set(4, 1, 10, 'chest', facing='north', type='single', waterlogged=False)
    p.set(5, 1, 10, 'smooth_stone')
    p.set(5, 2, 10, 'brewing_stand', has_bottle_0=True, has_bottle_1=True, has_bottle_2=True)
    p.set(6, 1, 10, 'cauldron', level=3)
    p.set(7, 1, 10, 'smooth_stone')
    p.set(7, 2, 10, 'potted_red_mushroom')
    p.set(8, 1, 10, 'chest', facing='north', type='single', waterlogged=False)
    p.set(4, 3, 10, B + '_slab', type='top')
    p.set(8, 3, 10, B + '_slab', type='top')


def entree(p):
    for y in (1, 2, 3):
        for x in (5, 6, 7):
            p.set(x, y, Z0, A + '_log' if x != CX else A + '_planks', **({'axis': 'y'} if x != CX else {}))
    p.porte(CX, 1, Z0, B, 'south')


def infirmerie_1():
    p = Plan('infirmerie', (13, 12, 13))
    sol(p, 0)
    etage(p, 1, 4, True)
    toit(p, 5)
    for x in range(X0 + 1, X1):  # les poutres
        for z in (5, 9):
            p.set(x, 5, z, A + '_log', axis='x')
    entree(p)
    porche(p)
    chambree(p, 1, (5, 9))
    soins(p)
    for x in (4, 8):
        for z in (5, 9):
            lampe(p, x, 4, z)
    lampe(p, 2, 1, 4, False)
    lampe(p, 10, 1, 4, False)
    return p


def infirmerie_2():
    p = Plan('infirmerie', (13, 17, 13))
    sol(p, 0)
    etage(p, 1, 4, True)
    sol(p, 5)
    for x in range(X0, X1 + 1):
        for z in (Z0, Z1):
            p.set(x, 5, z, A + '_log', axis='x')
    for z in range(Z0 + 1, Z1):
        for x in (X0, X1):
            p.set(x, 5, z, A + '_log', axis='z')
    etage(p, 6, 9, False)
    toit(p, 10)
    for x in range(X0 + 1, X1):
        for z in (5, 9):
            p.set(x, 10, z, A + '_log', axis='x')
    entree(p)
    porche(p)
    chambree(p, 1, (5, 9))
    chambree(p, 6, (5, 9))
    soins(p)
    for y in range(1, 6):  # l'echelle, dans le coin de l'entree
        p.set(8, y, 4, 'ladder', facing='south', waterlogged=False)
    p.set(4, 6, 10, 'chest', facing='north', type='single', waterlogged=False)
    p.set(8, 6, 10, 'barrel', facing='up', open=False)
    p.set(CX, 6, 10, 'lectern', facing='north', has_book=False, powered=False)
    for x in (5, 7):
        p.set(x, 6, 10, 'bookshelf')
        p.set(x, 7, 10, 'potted_allium')
    for y, zs in ((4, (5, 9)), (9, (5, 9))):
        for x in (4, 8):
            for z in zs:
                lampe(p, x, y, z)
    lampe(p, 2, 1, 4, False)
    lampe(p, 2, 6, 4, False)
    lampe(p, 10, 6, 4, False)
    return p
