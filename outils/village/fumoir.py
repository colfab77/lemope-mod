"""Le Fumoir des Porcins : un sanglier geant couche, on entre sous son groin ; au niveau 2, sa hure garde la porte d'une halle de guerre.
Plans des niveaux 1 et 2, appeles par fabriquer.py et niveau2.py.

    python3 outils/village/fabriquer.py DOSSIER fumoir      (niveau 1, depuis la racine)
    python3 outils/village/niveau2.py DOSSIER fumoir        (niveau 2)
"""
from plan import Plan
from relais import lampe

A, B = 'oak', 'spruce'
POIL, POIL2, CRIN, GROIN = 'brown_terracotta', 'brown_wool', 'black_wool', 'pink_terracotta'
CX = 5


def hure(p):
    """La tete du sanglier : groin au-dessus de la porte, defenses, oreilles."""
    p.boite(2, 4, 3, 8, 8, 4, POIL)
    for x in (2, 8):
        for z in (3, 4):
            p.b.pop((x, 8, z), None)
    p.boite(3, 4, 2, 7, 7, 2, POIL)
    p.boite(3, 4, 1, 7, 6, 1, POIL2)
    p.boite(3, 4, 0, 7, 6, 0, GROIN)
    for x in (4, 6):
        p.set(x, 5, 0, 'black_concrete')
    for s in (-1, 1):
        x = CX + 3 * s
        p.set(x, 4, 2, 'bone_block', axis='z')
        p.set(x, 4, 1, 'bone_block', axis='z')
        p.set(x, 5, 1, 'bone_block', axis='y')
        p.set(x, 6, 1, 'quartz_pillar', axis='y')
        p.set(CX + 2 * s, 7, 2, 'black_concrete')
        p.set(CX + 3 * s, 7, 2, POIL)
        p.set(CX + 3 * s, 8, 3, POIL)
        p.set(CX + 3 * s, 9, 4, POIL)
        p.set(CX + 3 * s, 9, 3, GROIN)
    for y, z in ((8, 2), (9, 3), (9, 4)):
        p.set(CX, y, z, CRIN)
    # les joues descendent jusqu'au sol, de part et d'autre de la porte
    for x in (3, 4, 6, 7):
        p.boite(x, 1, 3, x, 3, 3, A + '_log', axis='y')
    p.set(CX, 3, 3, A + '_planks')
    p.porte(CX, 1, 3, B, 'south')
    for x in (4, 5, 6):
        for z in (0, 1, 2):
            p.set(x, 0, z, 'cobblestone' if (x + z) % 2 else 'mossy_cobblestone')
    p.boite(4, 0, 3, 6, 0, 3, B + '_planks')
    p.set(CX, 3, 1, 'chain', axis='y')
    p.set(CX, 2, 1, 'lantern', hanging=True, waterlogged=False)


def enclos(p, z1):
    """Le coin du sanglier de trait, ouvert vers la rue, et les jambons pendus."""
    for x in (10, 11, 12):
        for z in range(4, z1 + 1):
            p.set(x, 0, z, 'coarse_dirt')
    for z in range(4, z1 + 1):
        p.set(12, 1, z, A + '_fence')
    for x in (10, 11):
        p.set(x, 1, z1, A + '_fence')
    p.set(11, 1, z1 - 1, 'hay_block', axis='x')
    p.set(10, 1, z1 - 1, 'cauldron', level=3)
    # le sechoir, contre le flanc de l'autre cote de la porte
    for z in (0, 2):
        for y in (1, 2, 3):
            p.set(10, y, z, A + '_fence')
            p.set(12, y, z, A + '_fence')
    for z in (0, 1, 2):
        p.set(10, 4, z, B + '_slab', type='bottom')
        p.set(11, 4, z, B + '_planks')
        p.set(12, 4, z, B + '_slab', type='bottom')
    for z in (0, 2):
        p.set(11, 3, z, 'chain', axis='y')
        p.set(11, 2, z, 'red_nether_brick_wall')


def dedans(p, x):
    return 1 <= x <= 9


def foyer(p, z, deux):
    for x in (3, 7):
        p.set(x, 1, z, 'smoker', facing='north', lit=True)
        p.set(x, 2, z, 'bricks')
    p.set(4, 1, z, 'chest', facing='north', type='single', waterlogged=False)
    p.set(6, 1, z, 'chest', facing='north', type='single', waterlogged=False)


def cheminee(p, x, z, y0, y1):
    for y in range(y0, y1):
        p.set(x, y, z, 'bricks')
    p.set(x, y1, z, 'campfire', facing='north', lit=True, signal_fire=False, waterlogged=False)


def fumoir_1():
    p = Plan('fumoir', (13, 12, 13))
    haut = {0: 8, 1: 8, 2: 7, 3: 6, 4: 4}
    for z in range(4, 13):
        fin = 1 if z == 12 else 0
        for x in range(1, 10):
            d = abs(x - CX)
            h = haut[d] - fin
            p.set(x, 0, z, B + '_planks' if d < 4 and z < 12 else 'cobblestone')
            for y in range(1, h + 1):
                bord = d == 4 or z == 12 or y > (haut[d + 1] if d < 4 else 0) or y == h
                if z == 4 and y <= 3 and d <= 1 or not bord:
                    continue
                cote = d >= 3
                b = 'cobblestone' if y == 1 else A + '_log' if d == 4 and z in (4, 8, 12) else POIL2 if (x * 3 + y * 5 + z * 7) % 6 == 0 else POIL
                p.set(x, y, z, b, **({'axis': 'y'} if b.endswith('_log') else {}))
    # z = 4 : le mur derriere la tete est ouvert sur l'entree
    p.vide(2, 1, 4, 8, 3, 4)
    for x in (2, 8):
        p.boite(x, 1, 4, x, 3, 4, A + '_log', axis='y')
        p.boite(x, 1, 3, x, 3, 3, POIL)
    p.boite(1, 1, 4, 1, 1, 4, 'cobblestone')
    hure(p)
    for z in range(5, 12):
        p.set(CX, 9, z, CRIN if z % 2 else B + '_slab', **({} if z % 2 else {'type': 'bottom'}))
    for x in (1, 9):
        for z in (6, 10):
            p.set(x, 2, z, 'glass_pane')
    # la queue, puis la cheminee
    p.set(CX, 5, 12, GROIN)
    cheminee(p, 7, 10, 7, 10)
    enclos(p, 11)
    foyer(p, 11, False)
    p.set(5, 1, 11, 'barrel', facing='up', open=False)
    p.set(2, 1, 10, 'barrel', facing='up', open=False)
    p.set(8, 1, 10, A + '_log', axis='y')
    p.set(2, 1, 6, 'crafting_table')
    p.set(8, 1, 6, 'hay_block', axis='y')
    # les jambons
    for x, z in ((3, 7), (7, 7), (3, 9), (7, 9)):
        p.set(x, 5, z, 'chain', axis='y')
        p.set(x, 4, z, 'red_nether_brick_wall')
    p.set(CX, 1, 8, 'campfire', facing='north', lit=True, signal_fire=False, waterlogged=False)
    p.set(CX, 0, 8, 'cobblestone')
    p.set(CX, 7, 6, 'chain', axis='y')
    lampe(p, CX, 6, 6)
    lampe(p, 2, 1, 8, False)
    lampe(p, 8, 1, 8, False)
    lampe(p, 11, 1, 5, False)
    return p


def fumoir_2():
    p = Plan('fumoir', (13, 20, 13))
    # la halle : rez-de-chaussee en pierre et rondins, etage en planches, grand toit pointu
    for x in range(1, 10):
        for z in range(4, 13):
            bx, bz = x in (1, 9), z in (4, 12)
            p.set(x, 0, z, 'cobblestone' if bx or bz else B + '_planks')
            p.set(x, 5, z, B + '_planks')
            if not (bx or bz):
                continue
            for y in range(1, 10):
                if y == 5:
                    if bx and bz:
                        p.set(x, y, z, A + '_log', axis='y')
                    continue
                coin = bx and bz or bx and z == 8
                if coin:
                    p.set(x, y, z, A + '_log', axis='y')
                elif y < 5:
                    p.set(x, y, z, 'cobblestone' if y == 1 else POIL2 if (x + 2 * y + 3 * z) % 5 == 0 else POIL)
                else:
                    p.set(x, y, z, A + '_planks')
    p.vide(4, 1, 4, 6, 3, 4)
    for k in range(6):  # le toit, faitage vers la rue
        y = 9 + 2 * k - max(0, k - 4)
        for z in range(3, 13):
            for x, f in ((0 + k, 'east'), (10 - k, 'west')):
                if k == 5:
                    p.set(5, 18, z, B + '_slab', type='bottom')
                    continue
                p.set(x, y, z, B + '_stairs', facing=f)
                if k < 5 and y + 1 < 18:
                    p.set(x + (1 if f == 'east' else -1), y + 1, z, B + '_planks')
    for z in (4, 12):  # les pignons
        for y in range(10, 18):
            k = (y - 9) / 2
            for x in range(1, 10):
                if (x, y, z) not in p.b and k < min(x, 10 - x):
                    p.set(x, y, z, 'red_wool' if x == 5 and y < 15 else A + '_planks')
    hure(p)
    # les bannieres et la grande corne au-dessus de la hure
    for x in (3, 7):
        for y in (6, 7, 8):
            if (x, y, 12) in p.b:
                p.set(x, y, 12, 'red_wool')
    for x, y, axe in ((2, 11, 'x'), (3, 10, 'x'), (4, 10, 'x'), (5, 10, 'x'), (6, 11, 'x'), (7, 12, 'y')):
        p.set(x, y, 2, 'bone_block', axis=axe)
    for x in (6, 7, 8):
        p.set(x, 13, 2, 'yellow_terracotta')
    p.set(5, 10, 3, A + '_log', axis='z')
    p.set(5, 9, 2, A + '_log', axis='y')
    for x in (1, 9):
        for z in (6, 10):
            p.set(x, 2, z, 'glass_pane')
            p.set(x, 7, z, 'glass_pane')
    # deux cheminees
    for x in (3, 7):
        cheminee(p, x, 11, 6, 18)
    enclos(p, 11)
    foyer(p, 11, True)
    p.set(5, 1, 11, 'barrel', facing='up', open=False)
    p.set(2, 1, 11, 'barrel', facing='up', open=False)
    p.set(8, 1, 11, 'chest', facing='north', type='single', waterlogged=False)
    p.set(2, 1, 6, 'crafting_table')
    p.set(8, 1, 6, 'hay_block', axis='y')
    for x, z in ((3, 6), (7, 6), (3, 9), (7, 9)):
        p.set(x, 4, z, 'chain', axis='y')
        p.set(x, 3, z, 'red_nether_brick_wall')
    p.set(CX, 0, 8, 'cobblestone')
    p.set(CX, 1, 8, 'campfire', facing='north', lit=True, signal_fire=False, waterlogged=False)
    lampe(p, CX, 4, 6)
    lampe(p, 3, 4, 10)
    lampe(p, 8, 1, 5, False)
    lampe(p, 2, 1, 5, False)
    lampe(p, 11, 1, 5, False)
    # l'echelle, puis la halle : la grande table, les bancs, les trophees
    for y in range(1, 6):
        p.set(8, y, 9, 'ladder', facing='west', waterlogged=False)
    for z in (6, 7, 8, 9):
        p.set(5, 6, z, B + '_slab', type='top')
        p.set(3, 6, z, A + '_stairs', facing='west')
        if z < 8:
            p.set(7, 6, z, A + '_stairs', facing='east')
    p.set(5, 6, 11, 'chest', facing='north', type='single', waterlogged=False)
    p.set(2, 6, 5, 'grindstone', face='floor', facing='south')
    p.set(8, 6, 5, 'barrel', facing='up', open=False)
    p.set(4, 9, 11, 'bone_block', axis='x')
    p.set(6, 9, 11, 'bone_block', axis='x')
    for z in (5, 11):
        p.boite(1 + 1, 10, z, 8, 10, z, A + '_log', axis='x')
    lampe(p, 5, 9, 5)
    lampe(p, 5, 9, 11)
    lampe(p, 2, 6, 11, False)
    lampe(p, 8, 6, 11, False)
    return p
