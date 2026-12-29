"""La Tour-lanterne des Veilleurs : un phare au milieu de la cite. Plans des niveaux 1 et 2, appeles par fabriquer.py et niveau2.py.

    python3 outils/village/fabriquer.py DOSSIER tour_lanterne      (niveau 1, depuis la racine)
    python3 outils/village/niveau2.py DOSSIER tour_lanterne        (niveau 2)

Tour ronde : un pied en pierre, un fut en bois, une galerie, et la chambre du feu toute vitree sous un toit pointu.
"""
from plan import Plan

A, B = 'oak', 'spruce'
C = 4  # le milieu du terrain de 9 sur 9
# demi-largeur de chaque rangee : la tour est ronde
RONDS = {1: {0: 1, 1: 1}, 2: {0: 2, 1: 2, 2: 1}, 3: {0: 3, 1: 3, 2: 2, 3: 1}, 4: {0: 4, 1: 4, 2: 4, 3: 3, 4: 2}}


def dans(r, x, z):
    return abs(x - C) <= RONDS[r].get(abs(z - C), -1)


def cases(r):
    return [(x, z) for x in range(9) for z in range(9) if dans(r, x, z)]


def bord(r):
    return [(x, z) for x, z in cases(r) if not all(dans(r, x + a, z + b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))]


def vers(x, z):
    """Le cote qui regarde le milieu."""
    a, b = x - C, z - C
    return ('west' if a > 0 else 'east') if abs(a) >= abs(b) else ('north' if b > 0 else 'south')


def pierre(p, x, y, z):
    p.set(x, y, z, 'stone_bricks' if (x * 3 + y * 5 + z * 7) % 5 < 2 else 'cobblestone')


def sol(p, r, y, bloc):
    for x, z in cases(r):
        p.set(x, y, z, bloc)


def ceinture(p, r, y):
    for x, z in bord(r):
        p.set(x, y, z, A + '_log', axis='z' if abs(x - C) > abs(z - C) else 'x')


def pied(p, r, y0, y1):
    for x, z in bord(r):
        for y in range(y0, y1 + 1):
            pierre(p, x, y, z)


def fut(p, r, y0, y1):
    """Des planches entre des poteaux."""
    for x, z in bord(r):
        for y in range(y0, y1 + 1):
            if min(abs(x - C), abs(z - C)) == 1 or abs(x - C) == abs(z - C):
                p.set(x, y, z, A + '_log', axis='y')
            else:
                p.set(x, y, z, A + '_planks')


def auvent(p, r, dedans, y):
    for x, z in cases(r):
        if not dans(dedans, x, z):
            p.set(x, y, z, B + '_stairs', facing=vers(x, z))


def corbeaux(p, r, y):
    """Ce qui porte la galerie."""
    for x, z in bord(r):
        if min(abs(x - C), abs(z - C)) != 1:
            p.set(x, y, z, A + '_stairs', facing=vers(x, z), half='top')


def chambre(p, y, haut):
    """La galerie et la chambre du feu : y = le plancher, haut = la hauteur des vitres."""
    sol(p, 4, y, A + '_planks')
    ceinture(p, 4, y)
    for x, z in bord(4):
        p.set(x, y + 1, z, A + '_fence')
    for x in range(C - 2, C + 3):
        for z in range(C - 2, C + 3):
            bx, bz = abs(x - C) == 2, abs(z - C) == 2
            if not bx and not bz:
                continue
            for k in range(1, haut + 1):
                if bx and bz:
                    p.set(x, y + k, z, A + '_log', axis='y')
                else:
                    p.set(x, y + k, z, 'glass')
            p.set(x, y + haut + 1, z, A + '_log', axis='y' if bx and bz else 'x' if bz else 'z')
    # le feu, sur son socle
    p.set(C, y + 1, C, 'stone_bricks')
    p.set(C, y + 2, C, 'campfire', facing='north', lit=True, signal_fire=False, waterlogged=False)
    for x in (C - 1, C + 1):
        p.set(x, y + haut, C, 'lantern', hanging=True)
        p.set(x, y + haut + 1, C, A + '_planks')
    p.porte(C, y + 1, C - 2, B, 'south')
    # quatre reverberes toujours allumes sur la rambarde : la tour se voit de loin
    for x in (C - 3, C + 3):
        for z in (C - 3, C + 3):
            p.set(x, y + 2, z, 'lemopemodv2:reverbere', lit=True)
    return y + haut + 2


def fleche(p, y, montees):
    """Le toit : il deborde sur la galerie, puis monte en pointe."""
    for k, monte in enumerate(montees):
        q = len(montees) - 1 - k
        for m in range(monte):
            for x in range(C - q, C + q + 1):
                for z in range(C - q, C + q + 1):
                    if max(abs(x - C), abs(z - C)) != q or q == 3 and abs(x - C) == abs(z - C):
                        continue
                    if m < monte - 1 or q == 0:
                        p.set(x, y, z, B + '_planks')
                    else:
                        p.set(x, y, z, B + '_stairs', facing=vers(x, z) if abs(x - C) != abs(z - C) else ('south' if z < C else 'north'))
            y += 1
    p.set(C, y, C, A + '_fence')
    p.set(C, y + 1, C, A + '_fence')
    return y + 1


def entree(p, r):
    z = C - r
    p.porte(C, 1, z, B, 'south')
    p.set(C, 0, z - 1, 'cobblestone')
    p.set(C, 3, z, A + '_log', axis='x')


def echelle(p, z, y0, y1):
    for y in range(y0, y1 + 1):
        p.set(C, y, z, 'ladder', facing='north', waterlogged=False)


def tour_1():
    p = Plan('tour_lanterne', (9, 29, 9))
    sol(p, 3, 0, 'cobblestone')
    pied(p, 3, 1, 4)
    ceinture(p, 3, 5)
    auvent(p, 3, 2, 6)
    fut(p, 2, 6, 14)
    corbeaux(p, 3, 14)
    haut = chambre(p, 15, 3)
    fleche(p, haut, (1, 2, 2, 2))
    # l'interieur : l'echelle monte derriere un pilier du fond
    p.boite(C - 1, 5, C + 1, C + 1, 5, C + 1, A + '_planks')
    p.set(C, 5, C + 2, A + '_planks')
    for y in range(1, 5):
        p.set(C, y, C + 2, A + '_log', axis='y')
    for y in range(1, 6):
        p.b.pop((C, y, C + 1), None)
    echelle(p, C + 1, 1, 15)
    entree(p, 3)
    for x, z in ((C - 3, C), (C + 3, C)):
        p.set(x, 2, z, 'glass_pane')
        p.set(x, 3, z, 'glass_pane')
    for x, z in ((C - 2, C), (C + 2, C), (C, C - 2)):
        for y in (8, 9, 12):
            p.set(x, y, z, 'glass_pane')
    p.set(C - 2, 1, C + 1, 'chest', facing='east', type='single', waterlogged=False)
    p.set(C + 2, 1, C + 1, 'barrel', facing='up', open=False)
    p.set(C + 2, 1, C - 1, 'crafting_table')
    p.set(C - 1, 3, C + 1, 'wall_torch', facing='north')
    p.set(C + 1, 3, C + 1, 'wall_torch', facing='north')
    p.set(C - 1, 3, C + 2, A + '_planks')
    p.set(C + 1, 3, C + 2, A + '_planks')
    p.set(C - 1, 11, C, 'wall_torch', facing='east')
    # deux lanternes a la porte
    for x in (C - 1, C + 1):
        p.set(x, 4, 0, A + '_log', axis='z')
        p.set(x, 3, 0, 'lantern', hanging=True)
    return p


def tour_2():
    """Un etage de pierre de plus, une galerie basse et un feu deux fois plus haut."""
    p = Plan('tour_lanterne', (9, 42, 9))
    sol(p, 4, 0, 'cobblestone')
    pied(p, 4, 1, 2)
    pied(p, 3, 1, 9)
    for x, z in bord(4):  # le grand socle finit en marches
        p.b.pop((x, 2, z), None)
        p.set(x, 1, z, 'stone_brick_stairs', facing=vers(x, z))
    ceinture(p, 3, 5)
    sol(p, 2, 5, A + '_planks')
    ceinture(p, 3, 10)
    sol(p, 2, 10, A + '_planks')
    auvent(p, 4, 3, 10)
    auvent(p, 3, 2, 11)
    fut(p, 2, 11, 23)
    ceinture(p, 2, 17)
    corbeaux(p, 3, 23)
    haut = chambre(p, 24, 5)
    fleche(p, haut, (1, 2, 3, 3))
    for y in list(range(1, 10)):
        p.set(C, y, C + 2, A + '_log', axis='y')
    echelle(p, C + 1, 1, 24)
    entree(p, 3)
    for x in (C - 1, C, C + 1):
        p.b.pop((x, 1, 0), None)
        p.set(x, 0, 0, 'cobblestone')
    for x, z in ((C - 3, C), (C + 3, C)):
        for y in (2, 3, 7, 8):
            p.set(x, y, z, 'glass_pane')
    for y in (7, 8):
        p.set(C, y, C - 3, 'glass_pane')
    for x, z in ((C - 2, C), (C + 2, C), (C, C - 2)):
        for y in (13, 14, 15, 19, 20, 21):
            p.set(x, y, z, 'glass_pane')
    # rez-de-chaussee : l'atelier ; premier etage : la reserve d'huile et la table de garde
    for y, blocs in ((1, (('chest', C - 2, C + 1), ('barrel', C + 2, C + 1), ('crafting_table', C + 2, C - 1), ('barrel', C - 2, C - 1))),
                     (6, (('chest', C - 2, C + 1), ('cartography_table', C + 2, C + 1), ('barrel', C + 2, C - 1), ('bookshelf', C - 2, C - 1)))):
        for n, x, z in blocs:
            etat = {'chest': dict(facing='east', type='single', waterlogged=False), 'barrel': dict(facing='up', open=False)}.get(n, {})
            p.set(x, y, z, n, **etat)
        for x in (C - 1, C + 1):
            p.set(x, y + 2, C + 2, A + '_planks')
            p.set(x, y + 2, C + 1, 'wall_torch', facing='north')
    p.set(C - 1, 13, C, 'wall_torch', facing='east')
    p.set(C - 1, 20, C, 'wall_torch', facing='east')
    # les lanternes de la porte, la cloche d'alerte pres du feu, des torches autour du pied
    for x in (C - 1, C + 1):
        p.set(x, 4, 0, A + '_log', axis='z')
        p.set(x, 3, 0, 'lantern', hanging=True)
    p.set(C - 1, 25, C + 1, 'bell', attachment='floor', facing='north', powered=False)
    for x, z, f in ((0, C - 1, 'west'), (0, C + 1, 'west'), (8, C - 1, 'east'), (8, C + 1, 'east'), (C - 1, 8, 'south'), (C + 1, 8, 'south')):
        p.set(x, 3, z, 'wall_torch', facing=f)
    return p
