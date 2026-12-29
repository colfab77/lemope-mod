"""Le Comptoir caravanier des Fennecs : un etal sous des toiles rayees, une remise, et une cour pour la bete de bat.
Plans des niveaux 1 et 2, appeles par fabriquer.py et niveau2.py.

    python3 outils/village/fabriquer.py DOSSIER comptoir      (niveau 1, depuis la racine)
    python3 outils/village/niveau2.py DOSSIER comptoir        (niveau 2)

Les pieds de murs sont en gres et les toiles en laine : le style des Fennecs ; le bois reste celui que le joueur choisit.
"""
from plan import Plan

A, B = 'oak', 'spruce'
RAYURES = ('orange_wool', 'white_wool')


def toile(p, xs, rangs):
    """Un auvent raye. rangs : (z, y) du mur vers la rue."""
    for x in xs:
        for z, y in rangs:
            p.set(x, y, z, RAYURES[x % 2])


def gres(p, x, y, z):
    p.set(x, y, z, 'cut_sandstone' if (x * 3 + y * 5 + z * 7) % 5 < 2 else 'smooth_sandstone')


def salle(p, x0, z0, x1, z1, y, h, px=(), pz=(), pied=1, sol='smooth_sandstone'):
    """Sol, murs (gres jusqu'a « pied », puis planches), poteaux et ceinture."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            bx, bz = x in (x0, x1), z in (z0, z1)
            p.set(x, y, z, sol)
            if not bx and not bz:
                continue
            poteau = bx and bz or bx and z in pz or bz and x in px
            for k in range(1, h):
                if poteau:
                    p.set(x, y + k, z, A + '_log', axis='y')
                elif k <= pied:
                    gres(p, x, y + k, z)
                else:
                    p.set(x, y + k, z, A + '_planks')
            p.set(x, y + h, z, A + '_log', axis='y' if bx and bz else 'x' if bz else 'z')


def etal(p, x0, x1, z, produits):
    """Le comptoir ouvert dans la facade : une planche a hauteur de main, et la marchandise dans des caisses dessous."""
    for x in range(x0, x1 + 1):
        p.set(x, 1, z, 'barrel', facing='north', open=False)
        if x in produits:
            p.set(x, 2, z, produits[x])
        else:
            p.set(x, 2, z, B + '_slab', type='bottom')
        p.b.pop((x, 3, z), None)


def cour(p, x0, x1, z0, z1):
    """La place de la bete : du sable, une cloture ouverte devant, de l'eau et du foin."""
    p.boite(x0, 0, z0, x1, 0, z1, 'smooth_sandstone')
    p.boite(x0, 0, z0 + 1, x1 - 1, 0, z1 - 1, 'coarse_dirt')
    for z in range(z0, z1 + 1):
        p.set(x1, 1, z, A + '_fence')
    for x in range(x0, x1 + 1):
        p.set(x, 1, z1, A + '_fence')


def details(p, xs, z, dos):
    for i, x in enumerate(xs):
        p.set(x, 1, z, 'chest', facing=dos, type='single', waterlogged=False)


def lampe(p, x, y, z):
    p.set(x, y, z, 'lantern', hanging=True)


def comptoir_1():
    from fabriquer import fenetre, pignon, poutres, toit
    p = Plan('comptoir', (13, 15, 13))
    # la maison, a gauche
    salle(p, 1, 4, 7, 11, 0, 4, px=(4,), pz=(7,))
    h = toit(p, 0, 8, 3, 12, 4, (1, 2, 2, 2), cotes=(7,))
    for z in (4, 11):
        pignon(p, 0, 8, z, h, 5, bloc=B + '_planks')
        p.boite(4, 5, z, 4, 9, z, A + '_log', axis='y')
    fenetre(p, 4, 7, 11, 'south', False)
    # la facade : l'etal, sa toile, et la porte sur le cote de la cour
    p.set(4, 1, 4, 'smooth_sandstone')
    etal(p, 2, 6, 4, {3: 'white_wool', 5: 'hay_block'})
    for x in range(2, 7):
        p.set(x, 4, 4, A + '_log', axis='x')
        p.set(x, 0, 4, 'smooth_sandstone')
    toile(p, range(1, 8), ((3, 3), (2, 3), (1, 2)))
    for x in (1, 7):
        p.set(x, 1, 1, A + '_fence')
    for x in (2, 6):
        lampe(p, x, 2, 3)
    for x in range(1, 8):
        for z in (1, 2, 3):
            p.set(x, 0, z, 'smooth_sandstone' if (x + z) % 3 else 'cut_sandstone')
    p.porte(7, 1, 9, B, 'west')
    p.set(7, 3, 9, A + '_planks')
    fenetre(p, 1, 2, 6, 'west')
    fenetre(p, 1, 2, 9, 'west')
    # la cour, sous une grande toile
    cour(p, 8, 12, 4, 11)
    for z in (4, 11):
        p.boite(12, 1, z, 12, 4, z, A + '_log', axis='y')
    for x in range(9, 13):  # assez haut pour la bete et son pavillon
        for z in range(4, 12):
            p.set(x, 5, z, RAYURES[z % 2])
    for x in range(9, 13):
        p.set(x, 0, 3, 'smooth_sandstone')
    p.set(11, 1, 10, 'hay_block', axis='y')
    p.set(10, 1, 10, 'hay_block', axis='x')
    p.set(11, 2, 10, 'hay_block', axis='x')
    p.set(9, 1, 10, 'cauldron', level=3)
    lampe(p, 11, 4, 9)
    # dedans : la caisse, la carte des routes, les coffres du depart
    p.set(2, 1, 10, 'cartography_table')
    details(p, (4, 5), 10, 'north')
    p.set(3, 1, 10, 'barrel', facing='up', open=False)
    p.set(3, 2, 10, 'orange_carpet')
    p.set(6, 1, 10, 'lectern', facing='north', has_book=False, powered=False)
    p.boite(2, 4, 7, 6, 4, 7, A + '_log', axis='x')
    lampe(p, 4, 3, 7)
    p.set(4, 1, 7, 'orange_carpet')
    p.set(3, 1, 7, 'white_carpet')
    p.set(5, 1, 7, 'white_carpet')
    return p


def comptoir_2():
    """Une vraie maison de commerce : un etage en avancee, un balcon sous une toile, une tour d'angle a dome."""
    from fabriquer import fenetre, pignon, toit
    p = Plan('comptoir', (13, 21, 13))
    salle(p, 1, 4, 7, 11, 0, 4, px=(4,), pz=(7,), pied=3)
    salle(p, 0, 3, 8, 12, 4, 4, px=(4,), pz=(7,), pied=0, sol=A + '_planks')
    for x in range(0, 9):
        for z in range(3, 13):
            if x in (0, 8) or z in (3, 12):
                p.set(x, 4, z, A + '_log', axis='y' if x in (0, 8) and z in (3, 12) else 'x' if z in (3, 12) else 'z')
    h = toit(p, 0, 8, 2, 12, 8, (1, 2, 2, 2), cotes=(7,))
    for z in (3, 12):
        pignon(p, 0, 8, z, h, 9, bloc=B + '_planks')
        p.boite(4, 9, z, 4, 13, z, A + '_log', axis='y')
    p.set(4, 11, 12, 'glass_pane')
    p.set(4, 11, 3, 'glass_pane')
    # l'etal
    etal(p, 2, 6, 4, {3: 'white_wool', 5: 'hay_block'})
    toile(p, range(0, 9), ((2, 4), (1, 3), (0, 3)))
    for x in (0, 8):
        p.set(x, 1, 0, A + '_fence')
        p.set(x, 2, 0, A + '_fence')
    for x in range(0, 9):
        for z in range(0, 4):
            p.set(x, 0, z, 'smooth_sandstone' if (x + z) % 3 else 'cut_sandstone')
    # le balcon : trois fenetres hautes
    for x in (2, 6):
        for y in (6, 7):
            p.set(x, y, 3, 'glass_pane')
    for z in (5, 10):
        for x in (0, 8):
            p.set(x, 6, z, 'glass_pane')
    for x in (3, 5):
        p.set(x, 6, 12, 'glass_pane')
    p.porte(7, 1, 9, B, 'west')
    fenetre(p, 1, 2, 6, 'west', False)
    fenetre(p, 1, 2, 9, 'west', False)
    # la cour et sa toile
    cour(p, 8, 12, 3, 9)
    for x in range(9, 13):
        for z in range(3, 10):
            p.set(x, 5, z, RAYURES[z % 2])
    p.boite(12, 1, 3, 12, 4, 3, A + '_log', axis='y')
    p.boite(9, 0, 10, 9, 0, 12, 'smooth_sandstone')
    for x in range(8, 13):  # derriere, c'est la tour qui ferme
        p.b.pop((x, 1, 9), None)
    p.set(12, 1, 9, A + '_fence')
    # la tour du guet, derriere la cour : gres et dome de toile
    for y in range(1, 11):
        for x in (10, 11, 12):
            for z in (10, 11, 12):
                if (x, z) == (11, 11):
                    p.b.pop((x, y, z), None)
                elif x != 11 and z != 11:
                    p.set(x, y, z, 'cut_sandstone')
                elif y < 9:
                    gres(p, x, y, z)
    p.boite(10, 0, 10, 12, 0, 12, 'smooth_sandstone')
    for y in (4, 8):
        for x, z, a in ((11, 10, 'x'), (11, 12, 'x'), (10, 11, 'z'), (12, 11, 'z')):
            p.set(x, y, z, A + '_log', axis=a)
    for x in (10, 11, 12):
        for z in (10, 11, 12):
            p.set(x, 11, z, 'orange_wool')
            if x == 11 or z == 11:
                p.set(x, 12, z, 'white_wool')
    p.set(11, 13, 11, 'orange_wool')
    p.set(11, 14, 11, A + '_fence')
    lampe(p, 11, 10, 11)
    # le foin, l'eau
    p.set(9, 1, 10, 'hay_block', axis='y')
    p.set(9, 2, 10, 'hay_block', axis='x')
    p.set(9, 1, 11, 'hay_block', axis='x')
    p.set(9, 1, 12, 'cauldron', level=3)
    lampe(p, 12, 4, 6)
    lampe(p, 9, 4, 8)
    for x in (2, 6):
        lampe(p, x, 3, 2)
    # dedans
    for i in range(4):
        x = 6 - i
        p.set(x, 1 + i, 10, B + '_stairs', facing='west')
        if i < 3:
            for k in range(1, 1 + i):
                p.set(x, k, 10, A + '_planks')
        if i < 3:
            p.b.pop((x, 4, 10), None)
    p.set(2, 1, 6, 'cartography_table')
    details(p, (2,), 7, 'east')
    details(p, (2,), 8, 'east')
    p.set(2, 1, 9, 'barrel', facing='up', open=False)
    p.set(4, 1, 7, 'orange_carpet')
    p.set(3, 1, 7, 'white_carpet')
    p.set(5, 1, 7, 'white_carpet')
    lampe(p, 4, 3, 7)
    # l'etage : la reserve des marchandises rares
    details(p, (3, 5), 11, 'north')
    p.set(1, 5, 11, 'barrel', facing='up', open=False)
    p.set(7, 5, 11, 'bookshelf')
    p.set(7, 5, 4, 'lectern', facing='west', has_book=False, powered=False)
    for x in (3, 5):
        p.set(x, 5, 11, 'chest', facing='north', type='single', waterlogged=False)
        p.b.pop((x, 1, 11), None)
        gres(p, x, 1, 11)
    for x in range(3, 6):
        for z in range(5, 8):
            p.set(x, 5, z, 'orange_carpet' if (x + z) % 2 else 'white_carpet')
    for x, y in ((3, 5), (4, 5), (5, 5), (6, 5)):
        p.set(x, y, 9, A + '_fence')
    p.boite(1, 8, 7, 7, 8, 7, A + '_log', axis='x')
    lampe(p, 4, 7, 7)
    lampe(p, 2, 7, 7)
    lampe(p, 6, 7, 7)
    return p
