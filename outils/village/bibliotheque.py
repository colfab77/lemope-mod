"""La Bibliotheque des Encriers : un encrier geant en verre pourpre, sa plume plantee dedans ; au niveau 2, il est pose sur une pile de grands livres.
Plans des niveaux 1 et 2, appeles par fabriquer.py et niveau2.py.

    python3 outils/village/fabriquer.py DOSSIER bibliotheque      (niveau 1, depuis la racine)
    python3 outils/village/niveau2.py DOSSIER bibliotheque        (niveau 2)
"""
from plan import Plan
from relais import lampe

A, B = 'oak', 'spruce'
LAITON, VERRE, CORPS, ENCRE = 'yellow_terracotta', 'purple_stained_glass', 'purple_terracotta', 'black_concrete'


def disque(r):
    """Un octogone de rayon r."""
    return {(x, z) for x in range(-r, r + 1) for z in range(-r, r + 1) if abs(x) + abs(z) <= r + (r + 1) // 2}


def bord(r):
    d = disque(r)
    return {(x, z) for x, z in d if not all((x + a, z + b) in d for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))}


def encrier(p, cx, cz, r, y, h, plume):
    """Le flacon : socle de laiton en y, panse de verre sur h blocs, epaule, col et plume."""
    for x, z in disque(r):
        p.set(cx + x, y, cz + z, B + '_planks')
    coins = {(x, z) for x, z in bord(r) if abs(x) == r and abs(z) == max(b for a, b in bord(r) if a == r) or abs(z) == r and abs(x) == max(b for a, b in bord(r) if a == r)}
    for x, z in bord(r):
        for k in range(1, h + 1):
            if k == 1 or k == h:
                b = CORPS
            elif (x, z) in coins:
                b = LAITON if k == h - 1 else CORPS
            else:
                b = VERRE
            p.set(cx + x, y + k, cz + z, b)
    haut = y + h
    for k, q in enumerate(range(r, 1, -1)):  # l'epaule se resserre jusqu'au col
        for x, z in disque(q) - (disque(q - 1) - bord(q - 1)):
            p.set(cx + x, haut + 1 + k, cz + z, CORPS if (x, z) in bord(q) else VERRE)
        haut_col = haut + 1 + k
    for x, z in bord(2):
        p.set(cx + x, haut_col + 1, cz + z, VERRE)
        p.set(cx + x, haut_col + 2, cz + z, LAITON)
    for x, z in disque(2) - bord(2):
        p.set(cx + x, haut_col + 1, cz + z, ENCRE)
    # la plume, plantee dans l'encre, qui penche vers l'est
    x, yy = cx, haut_col + 2
    p.set(cx, yy, cz, 'smooth_quartz')
    for k in range(1, plume):
        yy += 1
        x = cx + k * 3 // 8
        p.set(x, yy, cz, 'smooth_quartz')
        t = (k - 2) / (plume - 2)  # le long de la barbe
        n = 0 if k < 3 else 1 if t < 0.25 or t > 0.85 else 2
        for j in range(1, n + 1):
            for sens in (-1, 1):
                if sens > 0 and k == plume - 1:
                    continue
                c = (x + sens * j, yy - (0 if j == 1 else 1), cz)
                if c not in p.b:
                    p.set(*c, 'purple_wool' if j == 2 and t > 0.55 else 'light_gray_wool' if (k + j) % 5 == 0 else 'white_wool')
    return haut


def rayons(p, cases, y0, y1):
    for x, z in cases:
        for y in range(y0, y1 + 1):
            p.set(x, y, z, 'bookshelf')


def bibliotheque_1():
    p = Plan('bibliotheque', (13, 25, 13))
    for x in range(3, 10):
        for z in (0, 1):
            p.set(x, 0, z, 'stone_bricks' if (x * 5 + z * 3) % 4 else 'cobblestone')
    encrier(p, 6, 6, 5, 0, 6, 11)
    # l'entree
    for x in (5, 6, 7):
        for y in (1, 2, 3):
            p.set(x, y, 1, LAITON)
    p.porte(6, 1, 1, B, 'south')
    for x in (4, 8):
        p.set(x, 1, 0, B + '_fence')
        p.set(x, 2, 0, 'lantern', hanging=False)
    # les livres tout autour
    rayons(p, [(4, 10), (5, 10), (7, 10), (8, 10)], 1, 3)
    rayons(p, [(2, 5), (2, 7), (10, 5), (10, 7)], 1, 2)
    p.set(6, 1, 10, 'enchanting_table')
    p.set(2, 1, 6, 'barrel', facing='up', open=False)
    p.set(10, 1, 6, 'barrel', facing='up', open=False)
    p.set(3, 1, 9, 'chest', facing='north', type='single', waterlogged=False)
    p.set(9, 1, 9, 'chest', facing='north', type='single', waterlogged=False)
    p.set(5, 1, 6, 'lectern', facing='north', has_book=False, powered=False)
    p.set(7, 1, 6, 'cartography_table')
    for x in range(4, 9):
        for z in (7, 8):
            p.set(x, 1, z, 'purple_carpet' if (x + z) % 2 else 'black_carpet')
    for y in (7, 6, 5):
        p.set(6, y, 6, 'chain', axis='y')
    p.set(6, 8, 6, B + '_planks')
    p.set(5, 8, 6, B + '_planks')
    p.set(7, 8, 6, B + '_planks')
    p.set(4, 8, 6, B + '_planks')
    p.set(8, 8, 6, B + '_planks')
    lampe(p, 6, 4, 6)
    lampe(p, 3, 1, 3, False)
    lampe(p, 9, 1, 3, False)
    return p


def livre(p, x0, z0, x1, z1, y, h, couleur, dos):
    """Un livre couche : deux plats qui depassent, le dos d'un cote, les pages en creux sur les trois autres."""
    for yy in (y, y + h):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                p.set(x, yy, z, couleur)
        for x in (x0, x1):
            for z in (z0, z1):
                p.set(x, yy, z, LAITON)
    for yy in range(y + 1, y + h):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if x == (x0 if dos == 'west' else x1):
                    p.set(x, yy, z, LAITON if (z - z0) in (2, z1 - z0 - 2) else couleur)
                elif x == (x1 - 1 if dos == 'west' else x0 + 1) or (z in (z0 + 1, z1 - 1) and (x < x1 if dos == 'west' else x > x0)):
                    p.set(x, yy, z, 'smooth_sandstone' if yy % 2 else 'cut_sandstone')


def echelle(p, x, y0, y1, z, facing):
    for y in range(y0, y1 + 1):
        p.set(x, y, z, 'ladder', facing=facing, waterlogged=False)


def bibliotheque_2():
    p = Plan('bibliotheque', (13, 31, 13))
    livre(p, 0, 1, 12, 12, 0, 5, 'red_concrete', 'west')
    livre(p, 0, 2, 11, 12, 5, 5, 'blue_concrete', 'east')
    encrier(p, 6, 7, 4, 10, 5, 9)
    for x in range(1, 11):
        for z in range(3, 11):
            p.set(x, 0, z, B + '_planks')
            if 2 <= x <= 9 and 4 <= z <= 10:
                p.set(x, 5, z, B + '_planks')
    # l'entree dans les pages
    for x in range(3, 10):
        p.set(x, 0, 0, 'stone_bricks' if x % 3 else 'cobblestone')
    for x in (5, 6, 7):
        for y in (1, 2, 3):
            p.set(x, y, 2, LAITON)
    p.porte(6, 1, 2, B, 'south')
    for x in (4, 8):
        lampe(p, x, 4, 1)
    for x in (3, 9):
        p.set(x, 2, 2, 'glass_pane')
        p.set(x, 3, 2, 'glass_pane')
    for x in (3, 5, 7, 9):
        p.set(x, 7, 3, 'glass_pane')
        p.set(x, 8, 3, 'glass_pane')
    for z in (5, 8):
        p.set(11, 2, z, 'glass_pane')
        p.set(11, 3, z, 'glass_pane')
        p.set(1, 7, z, 'glass_pane')
        p.set(1, 8, z, 'glass_pane')
    # en bas : les rayons, la table des copies
    rayons(p, [(2, 10), (3, 10), (4, 10), (6, 10), (7, 10), (8, 10)], 1, 4)
    rayons(p, [(1, 4), (1, 5), (1, 8), (1, 9)], 1, 3)
    p.set(1, 1, 6, 'chest', facing='east', type='single', waterlogged=False)
    p.set(1, 1, 7, 'chest', facing='east', type='single', waterlogged=False)
    p.set(10, 1, 9, 'barrel', facing='up', open=False)
    p.set(10, 1, 8, 'barrel', facing='up', open=False)
    p.set(10, 1, 7, 'barrel', facing='up', open=False)
    p.set(5, 1, 6, 'lectern', facing='north', has_book=False, powered=False)
    p.set(7, 1, 6, 'cartography_table')
    for x in range(4, 9):
        for z in (7, 8):
            p.set(x, 1, z, 'red_carpet' if (x + z) % 2 else 'black_carpet')
    for x, y, z in ((3, 4, 4), (3, 4, 7), (6, 4, 8), (8, 4, 5), (9, 4, 9), (2, 4, 9), (2, 4, 12), (6, 4, 12), (10, 4, 12), (12, 4, 3), (12, 4, 7), (12, 4, 11)):
        lampe(p, x, y, z)
    echelle(p, 10, 1, 5, 10, 'north')
    p.b.pop((10, 1, 10), None)
    echelle(p, 9, 1, 5, 10, 'north')
    # a l'etage : le bureau des recherches
    rayons(p, [(4, 10), (5, 10), (6, 10), (7, 10)], 6, 9)
    p.set(3, 6, 6, 'enchanting_table')
    p.set(8, 6, 5, 'lectern', facing='north', has_book=False, powered=False)
    p.set(6, 6, 5, 'cartography_table')
    p.set(2, 6, 9, 'chest', facing='east', type='single', waterlogged=False)
    p.set(2, 6, 8, 'chest', facing='east', type='single', waterlogged=False)
    for x, z in ((3, 5), (6, 5), (9, 5), (3, 9), (9, 8)):
        lampe(p, x, 9, z)
    echelle(p, 8, 6, 10, 10, 'north')
    # dans l'encrier : la reserve
    rayons(p, [(3, 6), (3, 8), (9, 6)], 11, 12)
    lampe(p, 6, 11, 5, False)
    lampe(p, 5, 11, 9, False)
    p.set(9, 11, 7, 'barrel', facing='up', open=False)
    p.set(3, 11, 7, 'chest', facing='east', type='single', waterlogged=False)
    return p
