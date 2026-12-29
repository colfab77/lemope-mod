"""Le Relais de poste des Lievres : guichet ouvert sur la rue, toit bleu canard et semaphore aux bras rouges et blancs.
Plans des niveaux 1 et 2, appeles par fabriquer.py et niveau2.py.

    python3 outils/village/fabriquer.py DOSSIER relais      (niveau 1, depuis la racine)
    python3 outils/village/niveau2.py DOSSIER relais        (niveau 2)
"""
from plan import Plan

A, B = 'oak', 'spruce'
TOIT, MUR = 'dark_prismarine', 'white_terracotta'
BORNE = 'lemopemodv2:borne_relais'


def lampe(p, x, y, z, pendue=True):
    p.set(x, y, z, 'lantern', hanging=pendue)


def salle(p, x0, z0, x1, z1, y, h, px=(), pz=(), pied=1, sol=B + '_planks', mur=MUR):
    """Sol, pied en pierre, murs blancs, poteaux et ceinture de bois."""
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
                    p.set(x, y + k, z, 'stone_bricks' if (x * 3 + k * 5 + z * 7) % 4 else 'mossy_stone_bricks')
                else:
                    p.set(x, y + k, z, mur)
            p.set(x, y + h, z, A + '_log', axis='y' if bx and bz else 'x' if bz else 'z')


def toit(p, a0, a1, l0, l1, y, pas, axe='z'):
    """Toit raide bleu canard, fait de bois sur les rives ; a = en travers, l = en long. Les pignons sont fermes par « pignon »."""
    pos = (lambda a, l: (a, l)) if axe == 'z' else (lambda a, l: (l, a))
    monte = ('east', 'west') if axe == 'z' else ('south', 'north')
    n = (a1 - a0) // 2
    hauts = [y]
    for v in pas:
        hauts.append(hauts[-1] + v)
    assert len(hauts) == n + 1, (len(hauts), n + 1)
    pair = (a1 - a0) % 2
    for l in range(l0, l1 + 1):
        rive = l in (l0, l1)
        for i in range(n + 1):
            bas = y if i == 0 else hauts[i - 1] + 1
            for a, f in {(a0 + i, monte[0]), (a1 - i, monte[1])}:
                x, z = pos(a, l)
                for h in range(bas, hauts[i]):
                    p.set(x, h, z, B + '_planks' if rive else TOIT)
                if i == n and not pair:
                    p.set(x, hauts[i], z, B + '_planks' if rive else TOIT)
                    p.set(x, hauts[i] + 1, z, (B if rive else TOIT) + '_slab')
                else:
                    p.set(x, hauts[i], z, (B if rive else TOIT) + '_stairs', facing=f)
                if i == 0:
                    p.set(x, y - 1, z, B + '_stairs', facing=f, half='top')
    return hauts


def pignon(p, a0, a1, l, hauts, y, axe='z', bloc=MUR):
    n = (a1 - a0) // 2
    for i in range(1, n + 1):
        for a in {a0 + i, a1 - i}:
            for h in range(y, hauts[i]):
                x, z = (a, l) if axe == 'z' else (l, a)
                if (x, h, z) not in p.b:
                    p.set(x, h, z, bloc)


def rayonnage(p, x, y0, y1, z, facing):
    """Le mur de tri : des casiers a courrier."""
    for y in range(y0, y1 + 1):
        p.set(x, y, z, 'bookshelf' if (x + y) % 3 == 0 else 'barrel', **({} if (x + y) % 3 == 0 else {'facing': facing, 'open': False}))


def piste(p, x0, x1, z0, z1):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            p.set(x, 0, z, 'stone_bricks' if (x * 5 + z * 3) % 4 else 'cobblestone')


def relais_1():
    from fabriquer import fenetre
    p = Plan('relais', (13, 19, 13))
    piste(p, 1, 11, 0, 3)
    salle(p, 1, 4, 8, 11, 0, 4, pz=(8,), px=(5,))
    h = toit(p, 0, 9, 3, 12, 4, (1, 2, 1, 2))
    for z in (4, 11):
        pignon(p, 0, 9, z, h, 5)
        for y in range(5, 9):
            for x in (4, 5):
                p.set(x, y, z, A + '_log', axis='y')
        p.set(3, 6, z, 'glass_pane')
        p.set(6, 6, z, 'glass_pane')
    # le guichet : une tablette, un auvent rouge
    for x in (2, 3, 4):
        p.set(x, 1, 4, 'stone_bricks')
        p.set(x, 2, 4, B + '_slab', type='bottom')
        p.b.pop((x, 3, 4), None)
    for x in range(1, 6):
        p.set(x, 3, 3, 'red_wool' if x % 2 else 'white_wool')
        p.set(x, 4, 3, B + '_slab', type='bottom')
    p.porte(7, 1, 4, B, 'south')
    p.set(6, 1, 4, 'stone_bricks')
    lampe(p, 6, 2, 3, True)
    p.set(6, 3, 3, B + '_planks')
    p.set(7, 3, 3, B + '_slab', type='top')
    p.set(8, 3, 3, B + '_planks')
    lampe(p, 8, 2, 3, True)
    fenetre(p, 1, 2, 6, 'west')
    fenetre(p, 1, 2, 10, 'west')
    fenetre(p, 8, 2, 6, 'east')
    fenetre(p, 4, 2, 11, 'south', False)
    # la cour : le semaphore et la borne
    for z in range(4, 9):
        for x in (9, 10, 11):
            p.set(x, 0, z, 'stone_bricks' if (x + z) % 3 else 'cobblestone')
    p.boite(11, 0, 6, 11, 1, 6, 'stone_bricks')
    p.boite(11, 2, 6, 11, 14, 6, A + '_log', axis='y')
    for x, z, f in ((10, 6, 'east'), (12, 6, 'west'), (11, 5, 'south'), (11, 7, 'north')):
        p.set(x, 1, z, 'stone_brick_stairs', facing=f)
    for k, c in enumerate(('red_wool', 'white_wool', 'red_wool')):
        p.set(10 - k, 14 + k, 6, c)
    p.set(12, 13, 6, 'red_wool')
    p.set(11, 15, 6, 'yellow_terracotta')
    p.set(11, 16, 6, 'lantern', hanging=False)
    p.set(10, 1, 2, BORNE, facing='north')
    p.set(9, 1, 10, 'hay_block', axis='x')
    p.set(9, 1, 9, 'composter', level=0)
    # dedans : le tri, les sacs, la carte
    for x in (3, 4, 5, 6):
        rayonnage(p, x, 1, 2, 10, 'north')
    p.set(2, 1, 10, 'chest', facing='north', type='single', waterlogged=False)
    p.set(7, 1, 10, 'chest', facing='north', type='single', waterlogged=False)
    p.set(7, 1, 7, 'cartography_table')
    p.set(2, 1, 6, 'lectern', facing='east', has_book=False, powered=False)
    p.boite(2, 4, 8, 7, 4, 8, A + '_log', axis='x')
    lampe(p, 3, 3, 8)
    lampe(p, 6, 3, 8)
    for x in range(3, 7):
        for z in (7, 8):
            p.set(x, 1, z, 'cyan_carpet' if (x + z) % 2 else 'red_carpet')
    return p


def relais_2():
    """La grande poste : une arche ou passent les coureurs, deux bureaux, un etage en avancee et la tour du semaphore."""
    from fabriquer import fenetre
    p = Plan('relais', (13, 25, 13))
    piste(p, 1, 11, 0, 3)
    salle(p, 0, 4, 4, 11, 0, 4, pz=(8,), pied=3)
    salle(p, 8, 4, 12, 11, 0, 4, pz=(8,), pied=3)
    piste(p, 5, 7, 4, 12)
    salle(p, 0, 3, 12, 11, 4, 4, px=(4, 8), pz=(7,), pied=0, sol=B + '_planks')
    for x in range(13):
        for z in (3, 11):
            p.set(x, 4, z, A + '_log', axis='x')
    # l'arche
    for z in range(4, 12):
        p.set(5, 3, z, 'stone_brick_stairs', facing='west', half='top')
        p.set(7, 3, z, 'stone_brick_stairs', facing='east', half='top')
    for z in (5, 10):
        lampe(p, 6, 3, z)
    # le toit, en travers, et la tour au milieu
    h = toit(p, 2, 12, 0, 12, 8, (1, 1, 2, 1, 2), axe='x')
    for x in (0, 12):
        for i in range(1, 6):
            for z in {2 + i, 12 - i}:
                for y in range(9, h[i]):
                    p.set(x, y, z, MUR)
        p.set(x, 11, 7, 'glass_pane')
        p.set(x, 6, 5, 'glass_pane')
        p.set(x, 6, 9, 'glass_pane')
    for x in (4, 5, 6, 7, 8):
        for z in (5, 6, 7, 8, 9):
            bx, bz = x in (4, 8), z in (5, 9)
            for y in range(8, 19):
                if bx and bz:
                    p.set(x, y, z, A + '_log', axis='y')
                elif bx or bz:
                    p.set(x, y, z, MUR if y not in (13, 17) else A + '_log', **({} if y not in (13, 17) else {'axis': 'x' if bz else 'z'}))
                else:
                    p.b.pop((x, y, z), None)
            p.set(x, 18, z, B + '_planks')
    p.set(6, 15, 5, 'yellow_terracotta')   # l'horloge
    for x, z in ((5, 5), (7, 5)):
        p.set(x, 15, z, 'glass_pane')
    for x in (4, 8):
        p.set(x, 15, 7, 'glass_pane')
    for i in range(3):                      # la fleche
        for x in range(4 + i, 9 - i):
            for z in range(5 + i, 10 - i):
                if x in (4 + i, 8 - i) or z in (5 + i, 9 - i):
                    p.set(x, 19 + i, z, TOIT)
    # les bras du semaphore, sur le devant de la tour
    p.set(6, 16, 4, A + '_log', axis='z')
    p.set(6, 17, 4, 'yellow_terracotta')
    for k, c in enumerate(('red_wool', 'white_wool', 'red_wool', 'white_wool')):
        p.set(5 - k, 17 + k, 4, c)
    for k, c in enumerate(('red_wool', 'white_wool', 'red_wool')):
        p.set(7 + k, 16 - k, 4, c)
    p.set(6, 22, 7, A + '_fence')
    p.set(6, 23, 7, 'lantern', hanging=False)
    # facades : les deux guichets, les portes sous l'arche
    for x0 in (1, 9):
        for x in range(x0, x0 + 3):
            p.set(x, 2, 4, B + '_slab', type='bottom')
            p.b.pop((x, 3, 4), None)
            p.set(x, 3, 3, 'red_wool' if x % 2 else 'white_wool')
    for x in (4, 8):
        lampe(p, x, 3, 3)
    p.porte(4, 1, 9, B, 'west')
    p.porte(8, 1, 9, B, 'east')
    fenetre(p, 0, 2, 6, 'west', False)
    fenetre(p, 12, 2, 6, 'east', False)
    for x in (2, 5, 6, 7, 10):
        p.set(x, 6, 3, 'glass_pane')
        p.set(x, 7, 3, 'glass_pane')
    for x in (2, 6, 10):
        p.set(x, 6, 11, 'glass_pane')
    p.set(10, 1, 2, BORNE, facing='north')
    p.set(2, 1, 1, 'composter', level=0)
    # bureau de gauche : l'escalier et la carte
    for i in range(4):
        z = 9 - i
        p.set(1, 1 + i, z, B + '_stairs', facing='north')
        for k in range(1, 1 + i):
            p.set(1, k, z, A + '_planks')
        if i < 3:
            p.b.pop((1, 4, z), None)
    p.set(3, 1, 5, 'cartography_table')
    p.set(2, 1, 5, 'lectern', facing='south', has_book=False, powered=False)
    p.set(3, 1, 10, 'chest', facing='north', type='single', waterlogged=False)
    lampe(p, 3, 3, 7)
    # bureau de droite : le tri
    for x in (9, 10, 11):
        rayonnage(p, x, 1, 2, 10, 'north')
    p.set(11, 1, 6, 'chest', facing='west', type='single', waterlogged=False)
    p.set(11, 1, 7, 'chest', facing='west', type='single', waterlogged=False)
    lampe(p, 10, 3, 7)
    # l'etage : la salle des sacs
    for x in (9, 10, 11):
        rayonnage(p, x, 5, 6, 10, 'north')
    p.set(11, 5, 5, 'chest', facing='west', type='single', waterlogged=False)
    p.set(10, 5, 4, 'crafting_table')
    p.set(9, 5, 4, 'hay_block', axis='y')
    for z in range(6, 10):
        p.set(2, 5, z, A + '_fence')
    for x in range(5, 9):
        for z in range(6, 9):
            p.set(x, 5, z, 'cyan_carpet' if (x + z) % 2 else 'red_carpet')
    for x in (3, 9):
        p.boite(x, 8, 4, x, 8, 10, A + '_log', axis='z')
        lampe(p, x, 7, 7)
    lampe(p, 6, 17, 7)
    p.boite(5, 8, 7, 7, 8, 7, A + '_log', axis='x')
    lampe(p, 6, 7, 7)
    return p
