"""L'Atelier-terrier des Rats : un hangar de tole a toits en dents de scie, sa butte de terre (la poudriere) et sa cour a ferraille.
Plans des niveaux 1 et 2, appeles par fabriquer.py et niveau2.py.

    python3 outils/village/fabriquer.py DOSSIER atelier      (niveau 1, depuis la racine)
    python3 outils/village/niveau2.py DOSSIER atelier        (niveau 2)

La tole, la ferraille et les briques viennent des Terres de Secheresse ; les poteaux et les planches restent au choix du joueur.
Les tonneaux recoivent ce que le joueur veut faire casser : ils sont pres de l'entree, les coffres au fond.
"""
from plan import Plan

A, B = 'oak', 'spruce'
M = 'lemopemodv2:'
TOLE, FER, ROUE = M + 'tole_rouillee', M + 'ferraille', M + 'engrenages_rouilles'
BRIQUE, SOL, POUDRE = M + 'briques_rouille', M + 'gres_rouille_poli', M + 'caisse_poudre'


def marche(p, x, y, z, bloc, facing, half='bottom'):
    p.set(x, y, z, bloc + '_escalier', facing=facing, half=half, shape='straight', waterlogged=False)


def lampe(p, x, y, z):
    p.set(x, y, z, 'lantern', hanging=True)


def caisson(p, x0, z0, x1, z1, y, h, px=(), pz=(), pied=1, sol=SOL):
    """Sol, pied en brique, tole rapiecee de planches, poteaux et ceinture."""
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
                    p.set(x, y + k, z, BRIQUE)
                else:
                    p.set(x, y + k, z, B + '_planks' if (x * 5 + z * 3 + k * 7) % 6 == 0 else TOLE)
            p.set(x, y + h, z, A + '_log', axis='y' if bx and bz else 'x' if bz else 'z')


def dent(p, x0, x1, z0, y, n=4):
    """Un toit d'atelier : une verriere a la facade (z0), puis la tole qui redescend vers le fond. n rangs."""
    for x in range(x0, x1 + 1):
        bord = x in (x0, x1)
        for i in range(n):
            z, haut = z0 + i, y + n - 1 - i
            marche(p, x, haut, z, TOLE, 'north')
            for k in range(y, haut):
                if bord:   # le pignon plein, en planches
                    p.set(x, k, z, B + '_planks')
        if not bord:
            for k in range(y, y + n - 1):
                p.set(x, k, z0, A + '_log' if (x - x0) % 4 == 0 else 'glass_pane', **({'axis': 'y'} if (x - x0) % 4 == 0 else {}))
        p.set(x, y + n - 1, z0, TOLE)


def tas(p, l):
    for x, y, z, b in l:
        p.set(x, y, z, {'f': FER, 'r': ROUE, 't': TOLE}[b])


def butte(p, x0, z0, x1, z1, hauts):
    """Une butte de terre et d'herbe : hauts[(x, z)] = sa hauteur."""
    for (x, z), h in hauts.items():
        if x0 <= x <= x1 and z0 <= z <= z1:
            for y in range(1, h + 1):
                p.set(x, y, z, 'grass_block' if y == h else 'dirt', **({'snowy': False} if y == h else {}))


def fumee(p, x, z, y0, y1):
    """Le conduit de la forge, en brique, avec son feu cache en haut."""
    p.boite(x, y0, z, x, y1, z, BRIQUE)
    p.set(x, y1 + 1, z, 'campfire', lit=True, facing='north', signal_fire=True, waterlogged=False)


def poudriere(p):
    """Contre le mur est : trois cases de couloir sous la terre, avec les caisses de poudre au fond."""
    hauts = {(10, 6): 2, (11, 6): 2, (12, 6): 1, (10, 7): 4, (11, 7): 4, (12, 7): 2, (10, 8): 4, (11, 8): 4, (12, 8): 3, (10, 9): 4, (11, 9): 4, (12, 9): 3,
             (10, 10): 4, (11, 10): 3, (12, 10): 2, (10, 11): 2, (11, 11): 2, (12, 11): 1}
    butte(p, 10, 5, 12, 12, hauts)
    for x in (10, 11):
        for y in (1, 2):
            p.b.pop((x, y, 8), None)
            p.b.pop((x, y, 9), None)
        p.set(x, 0, 8, SOL)
        p.set(x, 0, 9, SOL)
        p.set(x, 3, 8, A + '_planks')
        p.set(x, 3, 9, A + '_planks')
    p.set(11, 1, 8, POUDRE)
    p.set(11, 2, 8, POUDRE)
    p.set(11, 1, 9, POUDRE)
    p.set(11, 2, 9, 'lantern', hanging=True)
    # le passage dans le mur de l'atelier
    for z in (8, 9):
        p.set(9, 0, z, SOL)
        for y in (1, 2):
            p.b.pop((9, y, z), None)
        p.set(9, 3, z, A + '_log', axis='z')


def cour(p, z1):
    """Devant : la terre tassee, les tas de ferraille, la roue de l'enseigne."""
    for x in range(1, 12):
        for z in range(0, z1 + 1):
            if (x * 7 + z * 11) % 5:
                p.set(x, 0, z, 'coarse_dirt')
            else:
                p.set(x, 0, z, M + 'gres_rouille')


def atelier_1():
    from fabriquer import fenetre
    p = Plan('atelier', (13, 15, 13))
    cour(p, 3)
    caisson(p, 1, 4, 9, 11, 0, 4, px=(5,), pz=(8,), pied=1)
    dent(p, 0, 10, 4, 5)
    dent(p, 0, 10, 8, 5)
    # une gouttiere entre les deux dents, et le debord du fond
    for x in range(0, 11):
        marche(p, x, 4, 12, TOLE, 'north', 'top')
    # la grande porte ouverte, sous un auvent de tole
    p.vide(3, 1, 4, 5, 3, 4)
    p.boite(3, 0, 4, 5, 0, 4, SOL)
    for x in (2, 6):
        p.boite(x, 1, 4, x, 3, 4, A + '_log', axis='y')
        p.boite(x, 1, 2, x, 2, 2, A + '_fence')
    for x in range(1, 8):
        p.set(x, 3, 3, TOLE + '_dalle', type='top', waterlogged=False)
        p.set(x, 3, 2, TOLE + '_dalle', type='bottom', waterlogged=False)
    lampe(p, 4, 2, 3)
    p.set(4, 5, 3, ROUE)   # l'enseigne : un engrenage
    fenetre(p, 8, 2, 4, 'north', False)
    fenetre(p, 1, 2, 6, 'west')
    fenetre(p, 1, 2, 10, 'west')
    # les tas de la cour
    tas(p, [(9, 1, 2, 'f'), (10, 1, 2, 'f'), (10, 1, 3, 'f'), (10, 2, 3, 'r'), (9, 1, 3, 't'), (11, 1, 3, 'f'), (11, 1, 4, 'r'), (10, 1, 4, 'f')])
    p.set(8, 1, 3, 'cauldron', level=2)
    poudriere(p)
    # dedans : les tonneaux « a casser » pres de l'entree, la meule et l'enclume, les coffres au fond
    p.set(2, 1, 5, 'barrel', facing='up', open=False)
    p.set(2, 1, 6, 'barrel', facing='up', open=False)
    p.set(2, 2, 6, FER)
    p.set(7, 1, 5, 'grindstone', face='floor', facing='west')
    p.set(8, 1, 6, 'smithing_table')
    p.set(8, 1, 5, 'stonecutter', facing='west')
    p.set(4, 1, 10, 'chest', facing='north', type='single', waterlogged=False)
    p.set(6, 1, 10, 'chest', facing='north', type='single', waterlogged=False)
    p.set(5, 1, 10, 'crafting_table')
    p.set(2, 1, 10, 'blast_furnace', facing='east', lit=False)
    p.boite(2, 2, 10, 2, 4, 10, BRIQUE)
    fumee(p, 2, 10, 5, 9)
    p.set(2, 1, 8, ROUE)
    p.set(2, 2, 8, ROUE)
    p.boite(2, 4, 8, 8, 4, 8, A + '_log', axis='x')
    lampe(p, 4, 3, 8)
    lampe(p, 7, 3, 8)
    return p


def atelier_2():
    """Un etage de plus : la salle d'armes en encorbellement, la grue, une cheminee double et le nid du vautour sur son mat."""
    from fabriquer import fenetre
    p = Plan('atelier', (13, 24, 13))
    cour(p, 3)
    caisson(p, 1, 4, 9, 11, 0, 4, px=(5,), pz=(8,), pied=3)
    caisson(p, 0, 3, 9, 12, 4, 4, px=(3, 6), pz=(6, 9), pied=0, sol=A + '_planks')
    dent(p, 0, 9, 3, 9, 3)
    dent(p, 0, 9, 6, 9, 3)
    dent(p, 0, 9, 9, 9, 4)
    # la porte, large de 3, et le palan au-dessus
    p.vide(3, 1, 4, 5, 3, 4)
    p.boite(3, 0, 4, 5, 0, 4, SOL)
    for x in (2, 6):
        p.boite(x, 1, 4, x, 3, 4, A + '_log', axis='y')
    marche(p, 3, 3, 4, BRIQUE, 'west', 'top')
    marche(p, 5, 3, 4, BRIQUE, 'east', 'top')
    for x in range(0, 10):
        p.set(x, 4, 3, A + '_log', axis='y' if x in (0, 9) else 'x')
        marche(p, x, 4, 2, TOLE, 'south')
    lampe(p, 2, 3, 3)
    lampe(p, 6, 3, 3)
    p.set(4, 8, 2, A + '_log', axis='z')
    p.set(4, 8, 1, A + '_log', axis='z')
    p.boite(4, 6, 1, 4, 7, 1, 'chain', axis='y')
    p.set(4, 5, 1, ROUE)
    # les fenetres de l'etage : larges, comme un atelier
    for x in (1, 2, 4, 5, 7, 8):
        for y in (6, 7):
            p.set(x, y, 3, 'glass_pane')
    for z in (4, 5, 7, 8, 10, 11):
        for y in (6, 7):
            p.set(0, y, z, 'glass_pane')
    for x in (4, 5):
        p.set(x, 6, 12, 'glass_pane')
    fenetre(p, 1, 2, 6, 'west', False)
    fenetre(p, 1, 2, 10, 'west', False)
    fenetre(p, 8, 2, 4, 'north', False)
    # la cour
    tas(p, [(8, 1, 1, 'f'), (9, 1, 1, 'f'), (8, 1, 2, 'r'), (1, 1, 1, 'f'), (0, 1, 2, 'f'), (0, 1, 1, 'r'), (0, 2, 1, 'f')])
    p.set(8, 1, 3, 'cauldron', level=2)
    p.set(9, 2, 1, 'lantern', hanging=False)
    # le mat du vautour : quatre poteaux, une plateforme, le nid de branches et de foin
    for x in (10, 12):
        for z in (2, 4):
            p.boite(x, 0, z, x, 13, z, A + '_log', axis='y')
    for y in (4, 9):
        for x, z, a in ((11, 2, 'x'), (11, 4, 'x'), (10, 3, 'z'), (12, 3, 'z')):
            p.set(x, y, z, A + '_log', axis=a)
    p.boite(11, 1, 3, 11, 3, 3, FER)
    p.set(11, 0, 3, SOL)
    p.set(11, 4, 3, TOLE)
    for x in (9, 10, 11, 12):
        for z in (1, 2, 3, 4, 5):
            p.set(x, 14, z, A + '_planks')
            if x in (9, 12) or z in (1, 5):
                p.set(x, 15, z, 'hay_block', axis='x' if z in (1, 5) else 'z')
    p.set(10, 15, 3, 'hay_block', axis='y')
    p.b.pop((9, 15, 3), None)
    for y in range(1, 9):
        if y != 4:
            p.set(11, y, 2, TOLE if y < 4 else A + '_fence')
    p.boite(12, 15, 5, 12, 18, 5, A + '_fence')
    for y in (17, 18):
        p.set(12, y, 4, 'red_wool')
        if y == 18:
            p.set(12, y, 3, 'red_wool')
    lampe(p, 11, 13, 3)
    lampe(p, 11, 8, 3)
    p.set(11, 9, 3, A + '_planks')
    poudriere(p)
    # dedans, en bas : les tonneaux et les machines
    for z in (5, 6, 7):
        p.set(2, 1, z, 'barrel', facing='up', open=False)
    p.set(2, 2, 7, FER)
    p.set(8, 1, 5, 'grindstone', face='floor', facing='west')
    p.set(8, 1, 6, 'smithing_table')
    p.set(8, 1, 7, 'stonecutter', facing='west')
    p.set(2, 1, 10, 'blast_furnace', facing='east', lit=False)
    p.boite(2, 2, 10, 2, 8, 10, BRIQUE)
    fumee(p, 2, 10, 9, 14)
    p.boite(3, 9, 10, 3, 12, 10, BRIQUE)
    p.set(3, 13, 10, 'campfire', lit=True, facing='north', signal_fire=True, waterlogged=False)
    p.set(4, 1, 10, 'chest', facing='north', type='single', waterlogged=False)
    p.set(3, 1, 10, 'crafting_table')
    p.boite(2, 4, 8, 4, 4, 8, A + '_log', axis='x')
    lampe(p, 4, 3, 8)
    lampe(p, 7, 3, 6)
    # l'escalier, le long du mur du fond
    for i in range(4):
        x = 5 + i
        p.set(x, 1 + i, 10, B + '_stairs', facing='east')
        for k in range(1, 1 + i):
            p.set(x, k, 10, A + '_planks')
        if i < 3:
            p.b.pop((x, 4, 10), None)
    for x in (5, 6, 7):
        p.set(x, 5, 9, A + '_fence')
    p.set(7, 6, 9, 'lantern', hanging=False)
    # l'etage : la salle d'armes
    p.set(8, 5, 4, 'fletching_table')
    p.set(7, 5, 4, 'smithing_table')
    p.set(1, 5, 4, 'chest', facing='south', type='single', waterlogged=False)
    p.set(2, 5, 4, 'chest', facing='south', type='single', waterlogged=False)
    p.set(8, 5, 6, POUDRE)
    p.set(8, 5, 7, POUDRE)
    p.set(8, 6, 7, POUDRE)
    p.set(1, 5, 11, 'barrel', facing='up', open=False)
    p.set(1, 5, 8, 'anvil', facing='north')
    p.set(4, 5, 6, 'crafting_table')
    for z in (6, 9):
        p.boite(1, 8, z, 8, 8, z, A + '_log', axis='x')
    lampe(p, 3, 7, 6)
    lampe(p, 6, 7, 6)
    lampe(p, 4, 7, 9)
    return p
