"""Les batiments de niveau 2 : meme terrain que le niveau 1, rez-de-chaussee en pierre, etages en bois, lucarnes et cheminees.

    python3 outils/village/niveau2.py [dossier] [batiment...]      (depuis la racine)

Valide par colfab77 : les plans vont dans le mod, a cote de ceux du niveau 1.
L'hotel de ville garde son bloc, et le mineur son puits, a la meme place sur le terrain qu'au niveau 1.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fabriquer import (A, B, BATIMENTS, MOD, cheminee, coffre, fenetre, lanterne, pignon, planche, poutres, toit,  # noqa: E402
                       tonneau, torche, verifie)
from plan import DIRS, Plan  # noqa: E402
import atelier_terrier  # noqa: E402
import comptoir  # noqa: E402
import relais  # noqa: E402
import bibliotheque
import filature
import fumoir
import infirmerie
import laboratoire
import tour_lanterne  # noqa: E402


# -------------------------------------------------------------------- morceaux du niveau 2

def pierre(p, x, y, z):
    p.set(x, y, z, 'stone_bricks' if (x * 3 + y * 5 + z * 7) % 5 < 2 else 'cobblestone')


def bois(p, x, y, z, axe='y'):
    p.set(x, y, z, A + '_log', axis=axe)


def etage(p, x0, z0, x1, z1, y, h, px=(), pz=(), mur='planches', sol=None):
    """Un etage : sol a la hauteur y (cadre de poutres si c'est en hauteur), murs, poteaux et poutres en haut (y + h)."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            bx, bz = x in (x0, x1), z in (z0, z1)
            if not bx and not bz:
                p.set(x, y, z, sol or A + '_planks')
                continue
            if y > p.sol:
                bois(p, x, y, z, 'y' if bx and bz else 'x' if bz else 'z')
            else:
                p.set(x, y, z, 'cobblestone')
            poteau = bx and bz or bx and z in pz or bz and x in px
            for k in range(1, h):
                if poteau:
                    bois(p, x, y + k, z)
                elif mur == 'pierre':
                    pierre(p, x, y + k, z)
                else:
                    p.set(x, y + k, z, A + '_planks')
            bois(p, x, y + h, z, 'y' if bx and bz else 'x' if bz else 'z')


def escalier(p, x, z, vers, y, n, bloc=None):
    """n marches qui montent du sol y au sol y + n ; le plancher au-dessus est ouvert."""
    d = DIRS[vers]
    for i in range(n):
        a, b = x + d[0] * i, z + d[2] * i
        p.set(a, y + 1 + i, b, (bloc or B) + '_stairs', facing=vers)
        if i < n - 1:
            p.b.pop((a, y + n, b), None)


def lucarne(p, hauts, a0, a1, cote, l, i, axe='z'):
    """Une petite fenetre a pignon qui sort du toit. cote : -1 ou 1 ; l : sa place le long du toit ; i : a combien de colonnes du bord."""
    n = (a1 - a0) // 2
    y = hauts[i] + 1
    pos = lambda k, m: ((a0 + k if cote < 0 else a1 - k, l + m) if axe == 'z' else (l + m, a0 + k if cote < 0 else a1 - k))
    vers = {('z', -1): 'west', ('z', 1): 'east', ('x', -1): 'north', ('x', 1): 'south'}[(axe, cote)]
    lat = ('south', 'north') if axe == 'z' else ('east', 'west')
    for k in range(i - 1, n + 1):
        for m in range(-2, 3):
            x, z = pos(k, m)
            pente = {2: (y + 1, 'esc'), 1: (y + 2, 'esc'), 0: (y + 3, 'dalle')}[abs(m)]
            if pente[0] > hauts[k]:
                if pente[1] == 'esc':
                    p.set(x, pente[0], z, B + '_stairs', facing=lat[0] if m < 0 else lat[1])
                    if abs(m) == 1 and k >= i:
                        p.set(x, pente[0] - 1, z, A + '_planks')
                else:
                    p.set(x, pente[0], z, (A if k == i - 1 else B) + '_slab')
                    p.set(x, pente[0] - 1, z, (A if k == i - 1 else B) + '_planks')
    for m in (-1, 0, 1):
        x, z = pos(i, m)
        for h in range(hauts[i - 1] + 1, y + 2):
            if m:
                bois(p, x, h, z)
            else:
                p.set(x, h, z, 'glass_pane' if h >= y else A + '_planks')
    x, z = pos(i, 0)
    p.set(x, y + 2, z, A + '_planks')
    return vers


def pointe(p, cx, cz, r, y, montees):
    """Toit pointu a quatre pentes, de rayon r ; montees : de combien il monte a chaque rang."""
    for k, monte in enumerate(montees):
        q = r - k
        for m in range(monte):
            for x in range(cx - q, cx + q + 1):
                for z in range(cz - q, cz + q + 1):
                    if max(abs(x - cx), abs(z - cz)) != q:
                        continue
                    if m < monte - 1 or q == 0:
                        p.set(x, y, z, B + '_planks')
                    else:
                        f = 'east' if x == cx - q else 'west' if x == cx + q else 'south' if z == cz - q else 'north'
                        p.set(x, y, z, B + '_stairs', facing=f)
            y += 1
    p.set(cx, y, cz, A + '_fence')
    p.set(cx, y + 1, cz, A + '_fence')
    return y + 1


def console(p, xs, y, z, vers):
    """Les corbeaux qui portent un etage en avancee."""
    for x in xs:
        p.set(x, y, z, A + '_stairs', facing=vers, half='top')


# -------------------------------------------------------------------- les batiments

def maison_a():
    """Rez-de-chaussee en pierre, etage en avancee sur la rue, une chambre de parents et deux lits d'enfants."""
    p = Plan('maison_a', (11, 18, 11))
    etage(p, 2, 2, 8, 8, 0, 4, pz=(5,), mur='pierre', sol=A + '_planks')
    etage(p, 2, 1, 8, 9, 4, 3, px=(4, 6), pz=(5,))
    h = toit(p, 1, 9, 0, 10, 7, (1, 2, 2, 2), cotes=(5,))
    for z, c in ((1, 'north'), (9, 'south')):
        pignon(p, 1, 9, z, h, 8)
        for x in (4, 6):
            bois(p, x, 8, z)
            bois(p, x, 9, z)
        for x in (3, 4, 5, 6, 7):
            bois(p, x, 10, z, 'x')
        fenetre(p, 5, 9, z, c, False)
        p.set(5, 8, z, 'glass_pane')
        fenetre(p, 5, 6, z, c)
    p.porte(5, 1, 2, B, 'south')
    p.set(5, 0, 1, 'cobblestone')
    p.set(5, 0, 0, 'cobblestone')
    for x in (4, 6):
        for y in (1, 2, 3):
            bois(p, x, y, 2)
    p.set(5, 3, 2, A + '_planks')
    console(p, (2, 4, 6, 8), 3, 1, 'south')
    console(p, (2, 8), 3, 9, 'north')
    lanterne(p, 3, 3, 1)
    lanterne(p, 7, 3, 1)
    for x, c in ((2, 'west'), (8, 'east')):
        fenetre(p, x, 2, 3, c)
        fenetre(p, x, 6, 3, c, False)
        fenetre(p, x, 6, 7, c, False)
    fenetre(p, 2, 2, 7, 'west')
    # la cheminee, contre le mur est
    p.boite(9, 0, 4, 9, 2, 6, 'cobblestone')
    for z, f in ((4, 'south'), (6, 'north')):
        p.set(9, 3, z, 'cobblestone_stairs', facing=f)
    cheminee(p, 9, 5, 0, 14)
    p.set(8, 1, 5, 'furnace', facing='west', lit=False)
    p.set(8, 2, 5, 'stone_bricks')
    p.set(8, 3, 5, 'stone_bricks')
    # en bas : la table et l'escalier
    escalier(p, 3, 4, 'south', 0, 4)
    p.set(7, 1, 3, 'crafting_table')
    coffre(p, 7, 1, 7, 'west')
    tonneau(p, 6, 1, 7)
    p.set(5, 1, 7, A + '_fence')
    p.set(5, 2, 7, 'red_carpet')
    lanterne(p, 5, 3, 5)
    p.boite(5, 1, 4, 5, 1, 5, 'red_carpet')
    # en haut
    p.lit(6, 5, 3, 'north')
    p.lit(7, 5, 3, 'north')
    p.lit(7, 5, 7, 'south', 'blue')
    p.lit(5, 5, 7, 'south', 'blue')
    for z in (4, 5, 6):
        p.set(4, 5, z, A + '_fence')
    p.set(3, 5, 3, A + '_fence')
    coffre(p, 3, 5, 2, 'east')
    p.set(6, 5, 8, 'bookshelf')
    for z in (5,):
        for x in range(3, 8):
            bois(p, x, 8, z, 'x')
        lanterne(p, 5, 7, z)
    lucarne(p, h, 1, 9, -1, 5, 2)
    return p


def maison_b():
    """Le faitage dans l'autre sens, une galerie couverte devant, deux lucarnes et la grande cheminee."""
    p = Plan('maison_b', (11, 18, 11))
    etage(p, 1, 3, 8, 9, 0, 4, px=(3, 6), mur='pierre', sol=A + '_planks')
    etage(p, 1, 3, 8, 9, 4, 3, px=(3, 6))
    h = toit(p, 2, 10, 0, 9, 7, (1, 2, 2, 2), axe='x', cotes=(3, 6))
    for x, c in ((1, 'west'), (8, 'east')):
        pignon(p, 2, 10, x, h, 8, axe='x')
        bois(p, x, 8, 6)
        for z in range(4, 9):
            bois(p, x, 10, z, 'z')
    fenetre(p, 1, 9, 6, 'west')
    p.set(1, 8, 6, 'glass_pane')
    # la galerie : balcon a l'etage, marche couverte en bas
    p.boite(1, 0, 1, 8, 0, 2, 'cobblestone')
    p.boite(4, 0, 0, 5, 0, 0, 'cobblestone')
    for x in (1, 3, 6, 8):
        for y in (1, 2, 3):
            bois(p, x, y, 1)
    for x in range(1, 9):
        p.set(x, 4, 1, A + '_log', axis='x')
        p.set(x, 4, 2, A + '_planks')
        p.set(x, 5, 1, A + '_fence')
    for x in (1, 8):
        p.set(x, 5, 2, A + '_fence')
    for x in (3, 6):
        p.set(x, 6, 1, 'lantern', hanging=False, waterlogged=False)
    p.porte(4, 1, 3, B, 'south', 'right')
    p.porte(5, 1, 3, B, 'south')
    p.porte(4, 5, 3, B, 'south')
    p.set(4, 7, 3, A + '_log', axis='x')
    lanterne(p, 2, 3, 2)
    lanterne(p, 7, 3, 2)
    fenetre(p, 2, 2, 3, 'north', False)
    fenetre(p, 7, 2, 3, 'north', False)
    fenetre(p, 7, 6, 3, 'north', False)
    for x in (2, 7):
        fenetre(p, x, 6, 9, 'south')
    fenetre(p, 4, 2, 9, 'south', False)
    fenetre(p, 1, 2, 6, 'west')
    fenetre(p, 1, 6, 6, 'west', False)
    # la cheminee, plus large qu'au niveau 1
    p.boite(9, 0, 5, 9, 4, 7, 'cobblestone')
    for z, f in ((5, 'south'), (7, 'north')):
        p.set(9, 5, z, 'cobblestone_stairs', facing=f)
    cheminee(p, 9, 6, 0, 15)
    p.set(8, 1, 6, 'furnace', facing='west', lit=False)
    p.set(8, 2, 6, 'stone_bricks')
    p.set(8, 3, 6, 'stone_bricks')
    escalier(p, 6, 8, 'west', 0, 4)
    coffre(p, 7, 1, 4, 'west')
    p.set(2, 1, 4, 'crafting_table')
    tonneau(p, 2, 1, 5)
    p.set(4, 1, 6, A + '_fence')
    p.set(4, 2, 6, 'blue_carpet')
    lanterne(p, 5, 3, 6)
    # les chambres
    p.lit(6, 5, 6, 'east', 'blue')
    p.lit(6, 5, 7, 'east', 'blue')
    p.lit(3, 5, 5, 'west', 'red')
    p.lit(3, 5, 6, 'west', 'red')
    for x in (4, 5, 6):
        p.set(x, 5, 7, A + '_fence') if x != 6 else None
    coffre(p, 2, 5, 4, 'south')
    p.set(7, 5, 5, 'bookshelf')
    for z in range(4, 9):
        bois(p, 5, 8, z, 'z')
    lanterne(p, 5, 7, 5)
    lanterne(p, 3, 7, 7)
    p.set(3, 8, 7, A + '_log', axis='x')
    for l in (2, 7):
        lucarne(p, h, 2, 10, -1, l, 2, 'x')
    return p


def hotel_de_ville():
    """Grande salle entre deux ailes, et le beffroi au-dessus de l'entree."""
    p = Plan('hotel_de_ville', (23, 39, 21))
    # les ailes
    for x0, x1, l0, l1 in ((1, 5, 0, 6), (17, 21, 16, 22)):
        etage(p, x0, 7, x1, 15, 0, 5, pz=(11,), mur='pierre', sol=A + '_planks')
        hw = toit(p, 6, 16, l0, l1, 5, (1, 1, 2, 2, 2), axe='x', cotes=(2, 20))
        x, c = (1, 'west') if x0 == 1 else (21, 'east')
        pignon(p, 6, 16, x, hw, 6, axe='x')
        for y in range(6, 12):
            bois(p, x, y, 11)
        for z in range(8, 15):
            bois(p, x, 8, z, 'z')
        for z in (9, 13):
            fenetre(p, x, 3, z, c)
            fenetre(p, x, 7, z, c, False)
        for x in ((3,) if x0 == 1 else (19,)):
            fenetre(p, x, 3, 7, 'north')
            fenetre(p, x, 3, 15, 'south')
    # la grande salle
    p.vide(5, 1, 4, 17, 38, 18)
    etage(p, 5, 4, 17, 18, 0, 7, px=(8, 14), pz=(8, 11, 14), sol=A + '_planks')
    for x in range(5, 18):
        for z in range(4, 19):
            for y in (1, 2):
                if (x in (5, 17) or z in (4, 18)) and p.nom_en((x, y, z)) == A + '_planks':
                    pierre(p, x, y, z)
    h = toit(p, 4, 18, 3, 19, 7, (1, 1, 2, 2, 2, 2, 1), cotes=(8, 14))
    for z, c in ((4, 'north'), (18, 'south')):
        pignon(p, 4, 18, z, h, 8)
        for x in range(7, 16):
            bois(p, x, 11, z, 'x')
        for x in (8, 14):
            for y in (8, 9, 10):
                bois(p, x, y, z)
        for x in ((7, 15) if z == 4 else (9, 11, 13)):
            for y in (3, 4, 5):
                fenetre(p, x, y, z, c, False)
        for x in (9, 11, 13):
            if z == 18:
                fenetre(p, x, 9, z, c, False)
    for z in (6, 16):
        for x, c in ((5, 'west'), (17, 'east')):
            for y in (3, 4, 5):
                fenetre(p, x, y, z, c, False)
    # les passages vers les ailes
    for x in (5, 17):
        p.vide(x, 1, 10, x, 3, 12)
        for z, f in ((10, 'north'), (12, 'south')):
            p.set(x, 3, z, A + '_stairs', facing=f, half='top')
        bois(p, x, 4, 11, 'z')
        for y in (5, 6):
            p.set(x, y, 11, A + '_planks')
        for z in (9, 13):
            for y in (1, 2, 3):
                bois(p, x, y, z)
    # le beffroi : 5 x 5, porche ouvert en bas
    for x in range(9, 14):
        for z in range(0, 5):
            bord = x in (9, 13) or z in (0, 4)
            p.set(x, 0, z, 'stone_bricks')
            coin = x in (9, 13) and z in (0, 4)
            for y in range(1, 22):
                q = (x, y, z)
                if not bord:
                    if y in (5, 12, 18):
                        p.set(x, y, z, A + '_planks')
                    elif q in p.b:
                        del p.b[q]
                elif coin:
                    pierre(p, x, y, z) if y < 5 else bois(p, x, y, z)
                elif y < 5:
                    if q in p.b and z != 4:
                        del p.b[q]
                    if z == 4:
                        pierre(p, x, y, z)
                elif y in (5, 12, 18):
                    bois(p, x, y, z, 'x' if z in (0, 4) else 'z')
                elif y < 18:
                    p.set(x, y, z, A + '_planks')
                elif q in p.b:
                    del p.b[q]
    for x, z in ((10, 0), (12, 0)):
        p.set(x, 4, z, A + '_stairs', facing='west' if x == 10 else 'east', half='top')
    for x in (9, 13):
        for z in (1, 3):
            p.set(x, 4, z, A + '_stairs', facing='north' if z == 1 else 'south', half='top')
            p.set(x, 1, z, 'cobblestone_wall', up=True, north='low', south='low', east='none', west='none', waterlogged=False)
        p.set(x, 1, 2, 'cobblestone_wall', up=False, north='low', south='low', east='none', west='none', waterlogged=False)
    for x, c in ((11, 'north'),):
        fenetre(p, x, 7, 0, c, False)
        p.set(x, 8, 0, 'glass_pane')
        fenetre(p, x, 9, 0, c, False)
    # l'horloge
    for x in (10, 11, 12):
        for y in (14, 15, 16):
            p.set(x, y, 0, 'stone_bricks')
    p.set(11, 15, 0, 'gold_block')
    for x, c in ((9, 'west'), (13, 'east')):
        fenetre(p, x, 15, 2, c)
    # la chambre des cloches
    for x in range(9, 14):
        for z in range(0, 5):
            if (x in (9, 13)) != (z in (0, 4)):
                p.set(x, 19, z, A + '_fence')
    for x in (10, 12):
        for z in (0, 4):
            p.set(x, 21, z, A + '_stairs', facing='west' if x == 10 else 'east', half='top')
    for z in (1, 3):
        for x in (9, 13):
            p.set(x, 21, z, A + '_stairs', facing='north' if z == 1 else 'south', half='top')
    p.boite(9, 22, 0, 13, 22, 4, A + '_planks')
    p.set(11, 21, 2, 'bell', attachment='ceiling', facing='north', powered=False)
    lanterne(p, 10, 21, 2)
    lanterne(p, 12, 21, 2)
    pointe(p, 11, 2, 2, 23, (2, 3, 3))
    for x in range(8, 15):  # le debord sous la fleche
        for z in range(0, 5):
            if x in (8, 14):
                p.set(x, 22, z, B + '_stairs', facing='east' if x == 8 else 'west')
    # l'entree
    p.vide(10, 1, 4, 12, 3, 4)
    p.porte(10, 1, 4, B, 'south')
    p.porte(12, 1, 4, B, 'south', 'right')
    for y in (1, 2, 3):
        bois(p, 11, y, 4)
    p.set(10, 3, 4, 'stone_bricks')
    p.set(12, 3, 4, 'stone_bricks')
    lanterne(p, 11, 4, 2)
    # la charpente et les lumieres
    for z in (8, 14):
        for x in range(6, 17):
            bois(p, x, 7, z, 'x')
        for x in (8, 14):
            for y in range(1, 7):
                bois(p, x, y, z)
            torche(p, x + (1 if x == 8 else -1), 4, z, 'east' if x == 8 else 'west')
            torche(p, x + (-1 if x == 8 else 1), 4, z, 'west' if x == 8 else 'east')
        p.set(11, 6, z, 'chain', axis='y')
        lanterne(p, 11, 5, z)
    for z in range(5, 18):
        bois(p, 11, 7, z, 'z')
    p.set(11, 6, 11, 'chain', axis='y')
    lanterne(p, 11, 5, 11)
    for x in (6, 16):
        torche(p, x, 4, 17, 'north')
        torche(p, x, 4, 5, 'south')
    # le bloc de la cite, son estrade, le foyer
    p.boite(9, 0, 14, 13, 0, 17, 'stone_bricks')
    p.set(11, 1, 15, MOD + 'hotel_de_ville')
    p.boite(10, 0, 9, 12, 0, 11, 'cobblestone')
    p.set(11, 1, 10, 'campfire', facing='north', lit=True, signal_fire=False, waterlogged=False)
    p.boite(11, 1, 5, 11, 1, 8, 'red_carpet')
    p.boite(11, 1, 12, 11, 1, 14, 'red_carpet')
    for x in (10, 12):
        p.set(x, 1, 17, B + '_stairs', facing='south')
    p.set(9, 1, 15, 'lectern', facing='north', has_book=False, powered=False)
    for x in (7, 15):
        for z in (6, 16):
            p.set(x, 1, z, B + '_stairs', facing='west' if x == 7 else 'east')
    # aile ouest : les archives ; aile est : les cartes et l'impot
    for z in (8, 14):
        for y in (1, 2):
            p.boite(2, y, z, 4, y, z, 'bookshelf')
    for x in (3, 19):
        for z in (9, 13):
            bois(p, x, 5, z, 'x')
            bois(p, x - 1, 5, z, 'x')
            bois(p, x + 1, 5, z, 'x')
            lanterne(p, x, 4, z)
    p.set(2, 1, 11, 'cartography_table')
    p.set(2, 1, 12, A + '_fence')
    p.set(2, 2, 12, 'red_carpet')
    for z in (8, 9):
        coffre(p, 20, 1, z, 'west')
    for z in (13, 14):
        tonneau(p, 20, 1, z)
    p.set(20, 1, 11, A + '_fence')
    p.set(20, 2, 11, 'red_carpet')
    return p


def builder():
    """Atelier ferme sur deux etages au fond, cour a materiaux et vraie grue devant."""
    p = Plan('builder', (13, 20, 13))
    p.boite(1, 0, 0, 11, 0, 4, 'cobblestone')
    etage(p, 1, 5, 11, 11, 0, 4, px=(4, 8), mur='pierre')
    p.boite(2, 0, 6, 10, 0, 10, 'cobblestone')
    etage(p, 1, 4, 11, 11, 4, 3, px=(4, 8))
    h = toit(p, 3, 12, 0, 12, 7, (1, 2, 2, 2), axe='x', cotes=(4, 8))
    for x, c in ((1, 'west'), (11, 'east')):
        pignon(p, 3, 12, x, h, 8, axe='x')
        for z in range(5, 11):
            bois(p, x, 10, z, 'z')
        fenetre(p, x, 8, 7, c, False)
        fenetre(p, x, 8, 8, c, False)
        fenetre(p, x, 2, 8, c)
        fenetre(p, x, 6, 8, c, False)
    # la grande baie de l'atelier
    p.vide(5, 1, 5, 7, 3, 5)
    for x, f in ((5, 'west'), (7, 'east')):
        p.set(x, 3, 5, A + '_stairs', facing=f, half='top')
    console(p, (1, 4, 8, 11), 3, 4, 'south')
    lanterne(p, 3, 3, 4)
    lanterne(p, 9, 3, 4)
    for x in (2, 6, 10):
        fenetre(p, x, 6, 4, 'north', x == 6)
    for x in (3, 9):
        fenetre(p, x, 2, 11, 'south')
        fenetre(p, x, 6, 11, 'south')
    # la cour : murets, piles et grue
    for z in range(0, 5):
        for x in (1, 11):
            if z != 4:
                p.set(x, 1, z, A + '_fence')
    for x in (1, 11):
        for y in (1, 2):
            bois(p, x, y, 0)
        p.set(x, 3, 0, 'lantern', hanging=False, waterlogged=False)
    for y in range(1, 14):
        bois(p, 3, y, 1)
    p.boite(2, 1, 1, 2, 1, 1, 'cobblestone')
    p.set(4, 1, 1, 'cobblestone')
    p.set(3, 1, 0, 'cobblestone')
    p.set(3, 1, 2, 'cobblestone')
    for x in range(1, 10):
        bois(p, x, 12, 1, 'x')
    for x, y in ((4, 11), (5, 13), (4, 13)):
        p.set(x, y, 1, A + '_stairs', facing='west', half='top' if y == 11 else 'bottom') if x != 5 else p.set(x, y, 1, A + '_slab')
    p.set(1, 11, 1, 'cobblestone')
    p.set(1, 13, 1, 'cobblestone_slab')
    for y in (11, 10, 9, 8, 7):
        p.set(8, y, 1, 'chain', axis='y')
    p.boite(8, 6, 1, 8, 6, 1, 'stone_bricks')
    for x, y, z in ((9, 1, 1), (9, 1, 2), (10, 1, 1), (10, 1, 2), (10, 2, 1), (10, 2, 2)):
        p.set(x, y, z, 'stone_bricks')
    p.set(9, 2, 2, 'stone_brick_slab')
    p.set(10, 3, 1, 'lantern', hanging=False, waterlogged=False)
    for x, y in ((2, 1), (2, 2)):
        for z in (3, 4):
            p.set(x, y, z, B + '_planks') if z == 3 else None
    p.set(4, 1, 3, A + '_planks')
    p.set(3, 1, 3, A + '_planks')
    p.set(3, 2, 3, A + '_slab')
    # dedans
    escalier(p, 9, 10, 'west', 0, 4)
    p.set(2, 1, 6, 'crafting_table')
    p.set(2, 1, 7, 'stonecutter', facing='east')
    p.set(2, 1, 9, 'smithing_table')
    p.set(10, 1, 6, 'anvil', facing='north')
    for z in (7, 8, 9):
        coffre(p, 10, 1, z, 'west')
    lanterne(p, 4, 3, 7)
    lanterne(p, 8, 3, 7)
    # en haut : le bureau des plans
    for x in (7, 8, 9):
        p.set(x, 5, 9, A + '_fence')
    p.set(10, 5, 10, A + '_fence')
    p.set(3, 5, 6, 'cartography_table')
    p.set(4, 5, 6, 'lectern', facing='north', has_book=False, powered=False)
    p.set(2, 5, 9, 'bookshelf')
    p.set(2, 6, 9, 'bookshelf')
    coffre(p, 2, 5, 10, 'east')
    coffre(p, 10, 5, 5, 'west')
    for x in (4, 8):
        for z in range(5, 11):
            bois(p, x, 8, z, 'z')
        lanterne(p, x, 7, 7)
    lucarne(p, h, 3, 12, -1, 6, 2, 'x')
    return p


def entrepot():
    """La grande halle : mezzanine des deux cotes, quai de chargement et lucarnes."""
    p = Plan('entrepot', (15, 25, 17))
    etage(p, 1, 1, 13, 15, 0, 5, px=(4, 10), pz=(5, 8, 11), mur='pierre', sol='cobblestone')
    etage(p, 1, 1, 13, 15, 5, 4, px=(4, 10), pz=(5, 8, 11))
    p.vide(5, 5, 2, 9, 5, 11)
    h = toit(p, 0, 14, 0, 16, 9, (1, 1, 2, 2, 2, 2, 1), cotes=(5, 11))
    for z, c in ((1, 'north'), (15, 'south')):
        pignon(p, 0, 14, z, h, 10)
        for x in range(3, 12):
            bois(p, x, 13, z, 'x')
        for x in (4, 10):
            for y in (10, 11, 12):
                bois(p, x, y, z)
        for x in (3, 11):
            fenetre(p, x, 7, z, c)
        fenetre(p, 7, 15, z, c, False)
    fenetre(p, 7, 7, 15, 'south')
    # la porte des charrettes : 5 de large, 4 de haut
    p.vide(5, 1, 1, 9, 4, 1)
    p.boite(4, 0, 0, 10, 0, 0, 'cobblestone')
    for x, f in ((5, 'west'), (9, 'east')):
        p.set(x, 4, 1, A + '_stairs', facing=f, half='top')
    for x in (4, 10):
        lanterne(p, x, 4, 0)
        bois(p, x, 5, 0, 'z')
    for x in (2, 3, 11, 12):
        for y in (1, 2, 3):
            p.set(x, y, 0, B + '_trapdoor', facing='north', half='bottom', open=True, powered=False, waterlogged=False)
    # la porte du haut et son palan
    p.vide(6, 7, 1, 8, 9, 1)
    for x, f in ((6, 'west'), (8, 'east')):
        p.set(x, 9, 1, A + '_stairs', facing=f, half='top')
        p.set(x, 7, 1, A + '_fence')
    p.set(7, 7, 1, A + '_fence')
    p.set(7, 9, 1, A + '_planks')
    bois(p, 7, 11, 0, 'z')
    bois(p, 7, 11, 1, 'z')
    p.set(7, 10, 0, 'chain', axis='y')
    p.set(7, 9, 0, 'chain', axis='y')
    p.set(7, 8, 0, 'hay_block', axis='y')
    for z in (3, 7, 9, 13):
        for x, c in ((1, 'west'), (13, 'east')):
            fenetre(p, x, 3, z, c, False)
            fenetre(p, x, 7, z, c, False)
    # la mezzanine : bords en poutres et garde-corps
    for x in (4, 10):
        for z in range(2, 12):
            bois(p, x, 5, z, 'z')
            p.set(x, 6, z, A + '_fence')
        for z in (5, 8, 11):
            for y in range(1, 5):
                bois(p, x, y, z)
            torche(p, x + (1 if x == 4 else -1), 3, z, 'east' if x == 4 else 'west')
            torche(p, x + (-1 if x == 4 else 1), 3, z, 'west' if x == 4 else 'east')
    for x in range(5, 10):
        bois(p, x, 5, 12, 'x')
        p.set(x, 6, 12, A + '_fence')
    for z in (5, 11):
        for x in range(2, 13):
            bois(p, x, 9, z, 'x')
        lanterne(p, 7, 8, z)
        lanterne(p, 3, 8, z)
        lanterne(p, 11, 8, z)
    escalier(p, 5, 14, 'east', 0, 5)
    lanterne(p, 7, 4, 3)
    lanterne(p, 7, 4, 12)
    bois(p, 7, 5, 3, 'x')
    for x in (5, 6, 8, 9):
        bois(p, x, 5, 3, 'x')
    # les rangements
    for z in (2, 3, 6, 7, 9, 10):
        coffre(p, 2, 1, z, 'east')
        coffre(p, 12, 1, z, 'west')
        coffre(p, 2, 6, z, 'east')
        coffre(p, 12, 6, z, 'west')
    for z in (13,):
        for x in (2, 3):
            tonneau(p, x, 1, 14)
            tonneau(p, x, 6, 14)
    for x in (10, 11, 12):
        for y in (1, 2):
            p.set(x, y, 14, MOD + 'tiroir_simple', facing='north')
    p.set(9, 1, 14, MOD + 'controleur_tiroirs', facing='north')
    p.set(12, 1, 12, MOD + 'garde_manger', facing='west')
    p.set(12, 1, 13, 'crafting_table')
    p.set(11, 6, 14, 'hay_block', axis='y')
    p.set(12, 6, 14, 'hay_block', axis='x')
    p.set(12, 7, 14, 'hay_block', axis='y')
    for z in (4, 12):
        lucarne(p, h, 0, 14, -1, z, 3)
        lucarne(p, h, 0, 14, 1, z, 3)
    return p


def bucheron():
    """Le logis monte d'un etage, et l'auvent devient une scierie avec sa grande scie."""
    p = Plan('bucheron', (13, 18, 13))
    # la scierie
    p.boite(0, 0, 1, 5, 0, 11, 'coarse_dirt')
    for z in (1, 6, 11):
        for y in (1, 2, 3):
            bois(p, 1, y, z)
        p.set(2, 3, z, A + '_stairs', facing='west', half='top')
    for z in range(1, 12):
        bois(p, 1, 4, z, 'z')
    for z in range(0, 13):
        b = A if z in (0, 6, 12) else B
        p.set(0, 4, z, b + '_slab')
        p.set(1, 5, z, b + '_slab')
        p.set(2, 5, z, b + '_stairs', facing='east')
        p.set(3, 6, z, b + '_slab')
        p.set(4, 6, z, b + '_stairs', facing='east')
        p.set(5, 6, z, b + '_planks')
    etage(p, 5, 1, 11, 9, 0, 4, pz=(5,), mur='pierre', sol=A + '_planks')
    etage(p, 5, 1, 11, 10, 4, 3, px=(8,), pz=(5,))
    h = toit(p, 4, 12, 0, 11, 7, (1, 2, 2, 2), cotes=(5,))
    for z, c in ((1, 'north'), (10, 'south')):
        pignon(p, 4, 12, z, h, 8)
        for y in (8, 9, 10, 11):
            bois(p, 8, y, z)
        for x in (7, 9):
            fenetre(p, x, 9, z, c, False)
            fenetre(p, x, 6, z, c, False)
    for x in (4, 12):
        p.b.pop((x, 6, 12), None) if x == 12 else None
    p.porte(8, 1, 1, B, 'south')
    p.set(8, 3, 1, A + '_planks')
    p.set(8, 0, 0, 'cobblestone')
    for x in (7, 9):
        for y in (1, 2, 3):
            bois(p, x, y, 1)
    bois(p, 7, 4, 0, 'z')
    bois(p, 9, 4, 0, 'z')
    lanterne(p, 7, 3, 0)
    lanterne(p, 9, 3, 0)
    fenetre(p, 6, 2, 1, 'north', False)
    fenetre(p, 10, 2, 1, 'north', False)
    for z in (3, 7):
        fenetre(p, 11, 2, z, 'east')
        fenetre(p, 11, 6, z, 'east', False)
    p.porte(5, 1, 3, B, 'east')
    console(p, (5, 8, 11), 3, 10, 'north')
    torche(p, 6, 3, 10, 'south')
    # la grande scie : un banc et ses lames
    for z in range(3, 10):
        p.set(3, 1, z, 'stonecutter' if z in (6,) else B + '_planks', **({'facing': 'west'} if z == 6 else {}))
    for z in (7, 8, 9):
        bois(p, 3, 2, z, 'z')
    p.set(3, 2, 4, A + '_slab')
    p.set(3, 2, 3, A + '_slab')
    for z in range(8, 12):
        for x, y in ((4, 1), (4, 2)):
            p.set(x, y, z, (B if (y + z // 2) % 2 else A) + '_log', axis='z')
    p.set(4, 3, 9, A + '_log', axis='z')
    p.set(4, 3, 10, A + '_log', axis='z')
    for x in (2, 3):
        p.set(x, 1, 1, A + '_planks')
        p.set(x, 2, 1, B + '_slab')
    for z in (3, 7, 10):
        lanterne(p, 2, 4, z)
    # dedans
    escalier(p, 6, 4, 'south', 0, 4)
    p.set(6, 1, 2, 'crafting_table')
    coffre(p, 10, 1, 8, 'north')
    coffre(p, 9, 1, 8, 'north')
    tonneau(p, 10, 1, 7)
    p.set(10, 1, 5, 'furnace', facing='west', lit=False)
    lanterne(p, 9, 3, 5)
    lanterne(p, 7, 3, 8)
    for z in (4, 5, 6):
        p.set(7, 5, z, A + '_fence')
    p.set(6, 5, 3, A + '_fence')
    coffre(p, 10, 5, 9, 'west')
    tonneau(p, 10, 5, 2)
    tonneau(p, 10, 5, 3)
    for x in range(6, 11):
        bois(p, x, 8, 5, 'x')
    lanterne(p, 8, 7, 5)
    cheminee(p, 11, 5, 1, 13)
    lucarne(p, h, 4, 12, 1, 8, 2)
    return p


def fermier():
    """Une vraie ferme : grange a foin dessus, et le silo a grain a cote."""
    p = Plan('fermier', (13, 20, 13))
    etage(p, 5, 3, 11, 11, 0, 4, pz=(7,), mur='pierre', sol='coarse_dirt')
    etage(p, 5, 3, 11, 11, 4, 3, px=(8,), pz=(7,))
    h = toit(p, 4, 12, 2, 12, 7, (1, 2, 2, 2), cotes=(7,))
    for z, c in ((3, 'north'), (11, 'south')):
        pignon(p, 4, 12, z, h, 8, bloc=B + '_planks')
        for y in (8, 9, 10, 11):
            bois(p, 8, y, z)
        for x in range(6, 11):
            bois(p, x, 10, z, 'x')
        for x in (7, 9):
            fenetre(p, x, 9, z, c, False)
    # la porte double et la trappe a foin
    p.vide(7, 1, 3, 9, 3, 3)
    for x, f in ((7, 'west'), (9, 'east')):
        p.set(x, 3, 3, A + '_stairs', facing=f, half='top')
    p.boite(7, 0, 2, 9, 0, 3, 'grass_path')
    p.boite(7, 0, 0, 9, 0, 1, 'grass_path')
    p.vide(7, 5, 3, 9, 6, 3)
    for x in (7, 8, 9):
        p.set(x, 5, 3, A + '_fence')
    bois(p, 8, 8, 2, 'z')
    p.set(8, 7, 2, 'chain', axis='y')
    p.set(8, 6, 2, 'hay_block', axis='y')
    bois(p, 6, 4, 2, 'z')
    bois(p, 10, 4, 2, 'z')
    lanterne(p, 6, 3, 2)
    lanterne(p, 10, 3, 2)
    for z in (5, 9):
        fenetre(p, 11, 2, z, 'east')
        fenetre(p, 11, 6, z, 'east', False)
    fenetre(p, 8, 2, 11, 'south')
    # le silo : une tour octogonale cerclee
    for x in range(0, 5):
        for z in range(4, 9):
            if x in (0, 4) and z in (4, 8):
                continue
            bord = x in (0, 4) or z in (4, 8)
            p.set(x, 0, z, 'cobblestone')
            for y in range(1, 12):
                if bord:
                    if y == 1:
                        pierre(p, x, y, z)
                    elif y in (4, 8):
                        bois(p, x, y, z, 'x' if z in (4, 8) else 'z')
                    else:
                        p.set(x, y, z, B + '_planks')
                elif y <= 7:
                    p.set(x, y, z, 'hay_block', axis='y')
    pointe(p, 2, 6, 2, 12, (2, 2, 1))
    for y in range(2, 11):
        p.set(1, y, 3, 'ladder', facing='north', waterlogged=False)
    p.set(2, 10, 4, B + '_trapdoor', facing='north', half='bottom', open=False, powered=False, waterlogged=False)
    p.set(2, 2, 4, 'glass_pane')
    torche(p, 4, 2, 9, 'west')
    # la cour : epouvantail, foin, charrette
    p.boite(0, 0, 10, 4, 0, 12, 'coarse_dirt')
    p.set(2, 1, 11, A + '_fence')
    p.set(2, 2, 11, 'hay_block', axis='y')
    p.set(2, 3, 11, 'carved_pumpkin', facing='south')
    for x, z in ((1, 1), (2, 1), (1, 2)):
        p.set(x, 1, z, 'hay_block', axis='x')
    p.set(1, 2, 1, 'hay_block', axis='y')
    p.set(4, 1, 1, 'composter', level=0)
    for x in range(0, 5):
        p.set(x, 1, 0, A + '_fence')
    # dedans
    escalier(p, 6, 6, 'south', 0, 4)
    for z in (6, 7, 8):
        p.set(7, 5, z, A + '_fence')
    p.set(6, 5, 5, A + '_fence')
    coffre(p, 10, 1, 10, 'north')
    coffre(p, 9, 1, 10, 'north')
    tonneau(p, 8, 1, 10)
    p.set(10, 1, 4, 'crafting_table')
    tonneau(p, 10, 1, 7)
    tonneau(p, 10, 2, 7)
    for x in range(6, 11):
        bois(p, x, 8, 7, 'x')
    lanterne(p, 8, 3, 5)
    lanterne(p, 8, 3, 9)
    lanterne(p, 9, 7, 7)
    for x, y, z in ((10, 5, 8), (10, 5, 9), (10, 5, 10), (9, 5, 10), (10, 6, 10), (10, 6, 9), (8, 5, 10)):
        p.set(x, y, z, 'hay_block', axis='y' if (x + z) % 2 else 'x')
    coffre(p, 10, 5, 4, 'west')
    return p


def eleveur():
    """La grande etable au toit brise, avec son fenil et son lanterneau."""
    p = Plan('eleveur', (13, 24, 13))
    etage(p, 1, 1, 11, 11, 0, 5, pz=(4, 8), sol='coarse_dirt')
    for x in range(1, 12):
        for z in range(1, 12):
            if p.nom_en((x, 1, z)) == A + '_planks':
                for y in (1, 2):
                    pierre(p, x, y, z)
    h = toit(p, 0, 12, 0, 12, 5, (3, 3, 2, 1, 1, 1), cotes=(4, 8))
    for z, c in ((1, 'north'), (11, 'south')):
        pignon(p, 0, 12, z, h, 6, bloc=B + '_planks')
        for x in range(2, 11):
            bois(p, x, 10, z, 'x')
        for x in (3, 9):
            for y in range(6, 10):
                bois(p, x, y, z)
        if z == 11:
            fenetre(p, 6, 12, z, c, False)
    # la croix de la grange, au-dessus de la porte
    for y in range(6, 14):
        bois(p, 6, y, 1)
    for x in range(4, 9):
        bois(p, x, 8, 1, 'x')
    for x in (5, 7):
        p.set(x, 7, 1, A + '_planks')
        p.set(x, 9, 1, A + '_planks')
    p.set(4, 7, 1, 'glass_pane')
    p.set(8, 7, 1, 'glass_pane')
    p.set(4, 8, 11, 'glass_pane')
    p.set(8, 8, 11, 'glass_pane')
    # la porte : 5 de large, 4 de haut, pour l'Abominotouffe
    p.vide(4, 1, 1, 8, 4, 1)
    p.boite(4, 0, 0, 8, 0, 1, 'coarse_dirt')
    for x, f in ((4, 'west'), (8, 'east')):
        p.set(x, 4, 1, A + '_stairs', facing=f, half='top')
    for x in (3, 9):
        for y in range(1, 5):
            bois(p, x, y, 1)
        bois(p, x, 5, 0, 'z')
        lanterne(p, x, 4, 0)
    for x in (1, 2, 10, 11):
        for y in (1, 2, 3):
            p.set(x, y, 0, B + '_trapdoor', facing='north', half='bottom', open=True, powered=False, waterlogged=False)
    for z in (3, 6, 10):
        for x, c in ((1, 'west'), (11, 'east')):
            fenetre(p, x, 3, z, c, False)
    for x in (2, 10):
        torche(p, x, 4, 2, 'south')
    # le fenil, au fond, et son echelle
    for x in range(2, 11):
        for z in range(7, 11):
            p.set(x, 5, z, A + '_planks')
        bois(p, x, 5, 7, 'x')
        if x != 6:
            p.set(x, 6, 7, A + '_fence')
    for y in range(1, 6):
        p.set(6, y, 6, 'ladder', facing='north', waterlogged=False)
    for x in (4, 8):
        for y in range(1, 5):
            bois(p, x, y, 7)
    for x, y, z in ((2, 6, 10), (3, 6, 10), (4, 6, 10), (3, 7, 10), (2, 6, 9), (8, 6, 10), (9, 6, 10), (10, 6, 10), (9, 7, 10), (10, 6, 9)):
        p.set(x, y, z, 'hay_block', axis='y' if (x + z) % 2 else 'x')
    # les stalles, l'eau, la laine
    for x in (2, 3, 9, 10):
        p.set(x, 1, 4, A + '_fence')
    for y in range(1, 5):
        if y < 3:
            p.set(4, y, 4, A + '_fence')
            p.set(8, y, 4, A + '_fence')
    p.set(10, 1, 3, 'cauldron', level=3)
    p.set(2, 1, 3, 'cauldron', level=3)
    p.set(2, 1, 6, 'hay_block', axis='y')
    p.set(10, 1, 6, 'hay_block', axis='y')
    p.set(2, 1, 10, 'loom', facing='north')
    coffre(p, 3, 1, 10, 'north')
    coffre(p, 4, 1, 10, 'north')
    p.set(8, 1, 10, 'white_wool')
    p.set(9, 1, 10, 'white_wool')
    p.set(9, 2, 10, 'green_wool')
    tonneau(p, 10, 1, 10)
    lanterne(p, 3, 4, 9)
    lanterne(p, 6, 4, 9)
    lanterne(p, 9, 4, 9)
    for x in range(2, 11):
        bois(p, x, 9, 3, 'x')
        bois(p, x, 9, 8, 'x')
    for x in (4, 8):
        p.set(x, 8, 3, 'chain', axis='y')
        p.set(x, 7, 3, 'chain', axis='y')
        p.set(x, 6, 3, 'chain', axis='y')
        lanterne(p, x, 5, 3)
        lanterne(p, x, 8, 8)
    # le lanterneau
    s = h[-1]
    for x in range(5, 8):
        for z in range(5, 8):
            p.set(x, s, z, A + '_planks')
            if x != 6 and z != 6:
                p.set(x, s + 1, z, A + '_fence')
                p.set(x, s + 2, z, A + '_fence')
    p.set(6, s + 1, 6, 'lantern', hanging=False, waterlogged=False)
    pointe(p, 6, 6, 1, s + 3, (1, 1))
    return p


def mineur():
    """Le grand chevalement sort du toit, avec sa roue. Le puits ne bouge pas."""
    s = 1
    p = Plan('mineur', (13, 22, 13), sol=s)
    for x in range(1, 12):
        for z in range(1, 12):
            p.set(x, s, z, 'stone_bricks' if (x + z) % 4 == 0 else 'cobblestone')
    etage(p, 1, 1, 11, 11, s, 5, pz=(4, 8), mur='pierre', sol='cobblestone')
    h = toit(p, 0, 12, 0, 12, s + 5, (1, 1, 1, 1, 2, 1), cotes=(3, 9))
    for z, c in ((1, 'north'), (11, 'south')):
        pignon(p, 0, 12, z, h, s + 6)
        for y in range(s + 6, h[5]):
            bois(p, 6, y, z)
        for x in (4, 8):
            fenetre(p, x, s + 7, z, c, False)
    # l'entree etayee
    p.vide(4, s + 1, 1, 8, s + 4, 1)
    p.boite(4, s, 0, 8, s, 0, 'cobblestone')
    for x in (3, 9):
        for y in range(1, 5):
            bois(p, x, s + y, 1)
        bois(p, x, s + 5, 0, 'z')
        lanterne(p, x, s + 4, 0)
    for x, f in ((4, 'west'), (8, 'east')):
        p.set(x, s + 4, 1, A + '_stairs', facing=f, half='top')
    for z in (3, 6, 10):
        for x, c in ((1, 'west'), (11, 'east')):
            fenetre(p, x, s + 3, z, c, False)
    # le puits de 3 x 3, a la meme place qu'au niveau 1
    p.boite(5, 0, 5, 7, 1, 7, 'air')
    for y in (0, 1):
        for x in range(4, 9):
            for z in range(4, 9):
                if x in (4, 8) or z in (4, 8):
                    p.set(x, y, z, 'cobblestone')
    for x in (4, 8):
        for z in range(5, 8):
            p.set(x, s + 1, z, A + '_fence')
    for x in range(5, 8):
        p.set(x, s + 1, 8, A + '_fence')
    for y in (0, 1):
        p.set(5, y, 5, 'ladder', facing='south', waterlogged=False)
    # le chevalement : quatre grands poteaux, des croisillons, un petit toit
    haut = 17
    for x in (4, 8):
        for z in (4, 8):
            for y in range(s + 1, haut + 1):
                bois(p, x, y, z)
    p.vide(5, s + 6, 5, 7, haut, 7)
    for y in (11, 14, haut):
        for k in range(5, 8):
            for q, axe in (((k, 4), 'x'), ((k, 8), 'x'), ((4, k), 'z'), ((8, k), 'z')):
                bois(p, q[0], y, q[1], axe)
    for y in (12, 13):
        for k in range(5, 8):
            for q in ((k, 8), (4, k), (8, k)):
                p.set(q[0], y, q[1], A + '_planks' if k == 6 or y == 12 else B + '_planks')
    for k in (5, 7):
        p.set(k, 12, 4, A + '_planks')
        p.set(k, 13, 4, A + '_planks')
    p.set(6, 12, 4, 'glass_pane')
    p.set(6, 13, 4, 'glass_pane')
    ht = toit(p, 3, 9, 3, 9, haut, (1, 1, 1))
    for z in (4, 8):
        pignon(p, 3, 9, z, ht, haut + 1)
    # la roue, dans l'ouverture du haut
    for y, z in ((15, 6),):
        bois(p, 5, 16, 6, 'x')
        bois(p, 7, 16, 6, 'x')
        p.set(6, 16, 6, 'stone_bricks')
        p.set(6, 16, 5, B + '_trapdoor', facing='north', half='bottom', open=True, powered=False, waterlogged=False)
        p.set(6, 16, 7, B + '_trapdoor', facing='south', half='bottom', open=True, powered=False, waterlogged=False)
        p.set(6, 17, 6, B + '_trapdoor', facing='north', half='bottom', open=False, powered=False, waterlogged=False)
    for x in (4, 8):
        bois(p, x, 16, 6, 'x')
    for y in range(5, 16):
        p.set(6, y, 6, 'chain', axis='y')
    p.set(6, 4, 6, B + '_planks')
    lanterne(p, 6, 3, 6)
    torche(p, 4, s + 3, 2, 'south')
    torche(p, 8, s + 3, 2, 'south')
    # le coin des fours et du minerai
    for x in (2, 3):
        p.set(x, s + 1, 10, 'blast_furnace', facing='north', lit=False)
    p.set(4, s + 1, 10, 'furnace', facing='north', lit=False)
    cheminee(p, 2, 10, s + 2, 12)
    p.boite(3, s + 2, 10, 3, s + 2, 10, 'cobblestone_slab')
    coffre(p, 10, s + 1, 10, 'north')
    coffre(p, 9, s + 1, 10, 'north')
    tonneau(p, 8, s + 1, 10)
    p.set(10, s + 1, 2, 'cobblestone')
    p.set(10, s + 1, 3, 'stone')
    p.set(10, s + 2, 2, 'cobblestone_slab')
    p.set(2, s + 1, 2, 'grindstone', face='floor', facing='north')
    p.set(2, s + 1, 6, 'rail', shape='north_south')
    p.set(2, s + 1, 5, 'rail', shape='north_south')
    for x, f in ((3, 'west'), (9, 'east')):
        for z in (4, 8):
            torche(p, x, s + 3, z, f)
    lanterne(p, 6, s + 4, 9)
    bois(p, 6, s + 5, 9, 'z')
    bois(p, 6, s + 5, 10, 'z')
    return p


def pecheur():
    """Maison sur pilotis avec un etage, un fumoir et deux pontons."""
    s = 3
    p = Plan('pecheur', (11, 22, 17), sol=s)
    p.eau = lambda x, z: z >= 3
    p.boite(0, s, 0, 10, s, 10, B + '_planks')
    for x0 in (0, 8):
        p.boite(x0, s, 11, x0 + 2, s, 16 if x0 == 0 else 14, B + '_planks')
    for x, z in ((0, 3), (10, 3), (0, 7), (10, 7), (0, 10), (10, 10), (5, 10), (2, 13), (0, 16), (2, 16), (8, 14), (10, 14)):
        p.boite(x, 0, z, x, s, z, A + '_log', axis='y')
    etage(p, 1, 1, 7, 7, s, 4, pz=(4,), sol=B + '_planks')
    for x in range(1, 8):
        for z in range(1, 8):
            if p.nom_en((x, s + 1, z)) == A + '_planks':
                pierre(p, x, s + 1, z)
    etage(p, 1, 1, 7, 8, s + 4, 3, pz=(4,))
    h = toit(p, 0, 8, 0, 9, s + 7, (1, 2, 2, 2), cotes=(4,))
    for z, c in ((1, 'north'), (8, 'south')):
        pignon(p, 0, 8, z, h, s + 8)
        for y in (s + 8, s + 9, s + 10, s + 11):
            bois(p, 4, y, z)
        for x in (3, 5):
            fenetre(p, x, s + 9, z, c, False)
        fenetre(p, 4, s + 6, z, c)
    console(p, (1, 4, 7), s + 3, 8, 'north')
    p.porte(4, s + 1, 1, B, 'south')
    p.porte(4, s + 1, 7, B, 'north')
    p.set(4, s + 3, 1, A + '_planks')
    fenetre(p, 2, s + 2, 1, 'north', False)
    fenetre(p, 6, s + 2, 1, 'north', False)
    lanterne(p, 3, s + 3, 0)
    lanterne(p, 5, s + 3, 0)
    bois(p, 3, s + 4, 0, 'z')
    bois(p, 5, s + 4, 0, 'z')
    for z in (3, 5):
        fenetre(p, 1, s + 2, z, 'west', False)
        fenetre(p, 1, s + 6, z, 'west', False)
    fenetre(p, 7, s + 6, 3, 'east', False)
    torche(p, 0, s + 3, 4, 'west')
    # le fumoir, contre le mur est
    for x in (8, 9, 10):
        for z in (4, 5, 6):
            for y in (1, 2):
                if x == 8 and z == 5:
                    continue
                if (x, z) != (9, 5):
                    pierre(p, x, s + y, z)
            p.set(x, s + 3, z, 'cobblestone')
    p.b.pop((9, s + 1, 4), None)
    p.b.pop((9, s + 2, 4), None)
    p.set(9, s, 5, 'cobblestone')
    p.set(9, s + 1, 5, 'campfire', facing='north', lit=True, signal_fire=False, waterlogged=False)
    p.set(9, s + 2, 5, 'chain', axis='y')
    p.set(8, s + 1, 5, 'smoker', facing='west', lit=False)
    p.set(8, s + 2, 5, 'cobblestone')
    for x in (8, 10):
        for z in (4, 5, 6):
            p.set(x, s + 4, z, 'cobblestone_stairs', facing='east' if x == 8 else 'west')
    for z in (4, 6):
        p.set(9, s + 4, z, 'cobblestone')
    cheminee(p, 9, 5, s + 3, s + 7)
    # la terrasse, les barrieres et les pontons
    for z in range(7, 11):
        p.set(10, s + 1, z, A + '_fence')
        p.set(0, s + 1, z, A + '_fence')
    for x in range(3, 8):
        p.set(x, s + 1, 10, A + '_fence')
    for x, z in ((2, 13), (0, 16), (2, 16), (8, 14), (10, 14)):
        p.set(x, s + 1, z, A + '_fence')
    for x, z in ((0, 16), (10, 14), (5, 10)):
        p.set(x, s + 2, z, 'lantern', hanging=False, waterlogged=False)
    tonneau(p, 0, s + 1, 13)
    tonneau(p, 10, s + 1, 12)
    tonneau(p, 10, s + 2, 12)
    # le sechoir a poisson
    for x in (6, 8):
        p.set(x, s + 1, 9, A + '_fence') if x == 6 else None
    # dedans
    escalier(p, 2, 3, 'south', s, 4)
    for z in (3, 4, 5):
        p.set(3, s + 5, z, A + '_fence')
    p.set(2, s + 5, 2, A + '_fence')
    p.set(2, s + 1, 2, 'crafting_table')
    coffre(p, 6, s + 1, 2, 'west')
    coffre(p, 6, s + 1, 6, 'west')
    tonneau(p, 6, s + 1, 3)
    lanterne(p, 4, s + 3, 4)
    tonneau(p, 6, s + 5, 2)
    tonneau(p, 6, s + 5, 3)
    coffre(p, 6, s + 5, 7, 'west')
    for x in range(2, 7):
        bois(p, x, s + 8, 4, 'x')
    lanterne(p, 4, s + 7, 4)
    return p


def garde():
    """La tour prend du poids : deux etages de pierre, un etage en bois en avancee, un chemin de ronde et une fleche."""
    p = Plan('garde', (9, 34, 9))
    c = 4
    for x in range(1, 8):
        for z in range(1, 8):
            bord = x in (1, 7) or z in (1, 7)
            coin = x in (1, 7) and z in (1, 7)
            p.set(x, 0, z, 'cobblestone')
            for y in range(1, 16):
                if not bord:
                    if y in (5, 10):
                        p.set(x, y, z, A + '_planks')
                elif y < 10:
                    p.set(x, y, z, 'stone_bricks') if coin else pierre(p, x, y, z)
                elif coin:
                    bois(p, x, y, z)
                elif y in (10, 15):
                    bois(p, x, y, z, 'x' if z in (1, 7) else 'z')
                else:
                    p.set(x, y, z, A + '_planks')
    # contreforts et corbeaux
    for x in (0, 8):
        for z in (2, 6):
            for y in (1, 2, 3):
                p.set(x, y, z, 'cobblestone')
            p.set(x, 4, z, 'cobblestone_stairs', facing='east' if x == 0 else 'west')
    for k in (1, 4, 7):
        bois(p, k, 10, 0, 'z')
        bois(p, k, 10, 8, 'z')
        bois(p, 0, 10, k, 'x')
        bois(p, 8, 10, k, 'x')
        p.set(k, 15, 0, A + '_stairs', facing='south', half='top')
        p.set(k, 15, 8, A + '_stairs', facing='north', half='top')
        p.set(0, 15, k, A + '_stairs', facing='east', half='top')
        p.set(8, 15, k, A + '_stairs', facing='west', half='top')
    # un petit auvent tout autour, entre la pierre et le bois
    for k in range(0, 9):
        for x, z, f in ((k, 0, 'south'), (k, 8, 'north'), (0, k, 'east'), (8, k, 'west')):
            if (x, 11, z) not in p.b:
                p.set(x, 11, z, B + '_stairs', facing=f)
    # le chemin de ronde
    p.boite(0, 16, 0, 8, 16, 8, A + '_planks')
    for x in range(0, 9):
        for z in range(0, 9):
            if x in (0, 8) or z in (0, 8):
                if (x + z) % 2 == 0:
                    p.set(x, 17, z, 'stone_bricks')
                else:
                    p.set(x, 17, z, 'cobblestone_wall', up=True, north='none', south='none', east='none', west='none', waterlogged=False)
    for x in (1, 7):
        for z in (1, 7):
            for y in (17, 18, 19, 20):
                bois(p, x, y, z)
    for k in range(2, 7):
        for q, axe in (((k, 1), 'x'), ((k, 7), 'x'), ((1, k), 'z'), ((7, k), 'z')):
            bois(p, q[0], 20, q[1], axe)
    for x, z, f in ((2, 1, 'west'), (6, 1, 'east'), (2, 7, 'west'), (6, 7, 'east'), (1, 2, 'north'), (7, 2, 'north'), (1, 6, 'south'), (7, 6, 'south')):
        p.set(x, 19, z, A + '_stairs', facing=f, half='top')
    pointe(p, 4, 4, 4, 21, (1, 1, 2, 2, 3))
    for x in range(2, 7):
        bois(p, x, 20, 4, 'x')
    p.set(4, 19, 4, 'bell', attachment='ceiling', facing='north', powered=False)
    lanterne(p, 2, 19, 4)
    lanterne(p, 6, 19, 4)
    # l'entree
    p.porte(4, 1, 1, B, 'south')
    p.set(4, 3, 1, 'stone_bricks')
    p.set(4, 0, 0, 'cobblestone')
    for x in (3, 5):
        for y in (1, 2, 3):
            bois(p, x, y, 1)
        bois(p, x, 4, 0, 'z')
        lanterne(p, x, 3, 0)
    # les meurtrieres et les fenetres
    for y in (3, 7):
        for x, z, co in ((1, 4, 'west'), (7, 4, 'east'), (4, 7, 'south')) + (((4, 1, 'north'),) if y == 7 else ()):
            fenetre(p, x, y, z, co, False)
    for x, z, co in ((1, 4, 'west'), (7, 4, 'east'), (4, 1, 'north'), (4, 7, 'south')):
        fenetre(p, x, 13, z, co)
    # l'echelle monte dans un coin, jusqu'en haut
    for y in range(1, 17):
        p.set(2, y, 6, 'ladder', facing='north', waterlogged=False)
    coffre(p, 6, 1, 6, 'west')
    p.set(6, 1, 2, 'smithing_table')
    p.set(6, 1, 3, 'grindstone', face='floor', facing='north')
    tonneau(p, 6, 6, 6)
    tonneau(p, 6, 6, 5)
    coffre(p, 6, 6, 2, 'west')
    p.set(6, 11, 6, A + '_fence')
    p.set(6, 12, 6, 'red_carpet')
    p.set(5, 11, 6, B + '_stairs', facing='west')
    for y in (4, 9, 14):
        lanterne(p, 4, y, 4)
    for x in range(2, 7):
        bois(p, x, 15, 4, 'x')
    p.set(6, 1, 4, 'target', power=0)
    return p


PLUS = {
    'maison_a': (maison_a, {'chest': 1, 'furnace': 1}, 4),
    'maison_b': (maison_b, {'chest': 1, 'furnace': 1}, 4),
    'hotel_de_ville': (hotel_de_ville, {'hotel_de_ville': 1, 'cartography_table': 1, 'lectern': 1, 'chest': 2}, 0),
    'builder': (builder, {'crafting_table': 1, 'stonecutter': 1, 'chest': 4}, 0),
    'entrepot': (entrepot, {'chest': 16, 'controleur_tiroirs': 1, 'garde_manger': 1}, 0),
    'bucheron': (bucheron, {'crafting_table': 1, 'chest': 2, 'barrel': 1, 'stonecutter': 1}, 0),
    'fermier': (fermier, {'composter': 1, 'chest': 2, 'barrel': 1}, 0),
    'eleveur': (eleveur, {'loom': 1, 'cauldron': 2, 'chest': 2, 'hay_block': 8}, 0),
    'mineur': (mineur, {'blast_furnace': 2, 'chest': 2, 'ladder': 1}, 0),
    'pecheur': (pecheur, {'barrel': 4, 'chest': 2, 'campfire': 1, 'smoker': 1}, 0),
    'garde': (garde, {'bell': 1, 'target': 1, 'chest': 2, 'ladder': 14}, 0),
    'tour_lanterne': (tour_lanterne.tour_2, {'campfire': 1, 'chest': 2, 'barrel': 3, 'crafting_table': 1, 'cartography_table': 1, 'ladder': 24, 'bell': 1}, 0),
    'comptoir': (comptoir.comptoir_2, {'chest': 4, 'barrel': 5, 'cartography_table': 1, 'lectern': 1, 'cauldron': 1, 'hay_block': 3}, 0),
    'atelier': (atelier_terrier.atelier_2, {'barrel': 4, 'chest': 3, 'grindstone': 1, 'blast_furnace': 1, 'caisse_poudre': 6}, 0),
    'laboratoire': (laboratoire.laboratoire_2, {'chest': 3, 'barrel': 2, 'brewing_stand': 2, 'cauldron': 2, 'lectern': 1}, 0),
    'fumoir': (fumoir.fumoir_2, {'chest': 4, 'barrel': 3, 'smoker': 2, 'campfire': 3}, 0),
    'infirmerie': (infirmerie.infirmerie_2, {'chest': 3, 'barrel': 2, 'brewing_stand': 1, 'cauldron': 1, 'lectern': 1}, 8),
    'filature': (filature.filature_2, {'chest': 3, 'barrel': 2, 'loom': 4}, 0),
    'bibliotheque': (bibliotheque.bibliotheque_2, {'chest': 5, 'barrel': 4, 'cartography_table': 2, 'lectern': 2, 'enchanting_table': 1}, 0),
    'relais': (relais.relais_2, {'chest': 4, 'barrel': 6, 'cartography_table': 1, 'lectern': 1, 'borne_relais': 1}, 0),
}


def main():
    sortie = sys.argv[1] if len(sys.argv) > 1 else '/mnt/project-files/village/niveau2/'
    choix = sys.argv[2:] or list(PLUS)
    os.makedirs(sortie, exist_ok=True)
    plans, erreurs = [], 0
    for cle in choix:
        f, besoins, lits = PLUS[cle]
        p = f().raccords()
        pb = verifie(p, BATIMENTS[cle][2], besoins, lits)
        erreurs += len(pb)
        print('%-15s %-14s %4d blocs  %s' % (cle, p.taille, len(p.b), ' ; '.join(pb) or 'ok'))
        p.ecrire(os.path.join(sortie, cle + '_2.nbt'))
        p.ecrire(os.path.join('src/main/resources/data/lemopemodv2/structures/village', cle + '_2.nbt'))
        plans.append((BATIMENTS[cle][1], p))
    planche(plans, os.path.join(sortie, 'planche_dehors.png'), 4, 16, [{'az': 38}])
    planche(plans, os.path.join(sortie, 'planche_dedans.png'), 4, 18, [{'az': 38, 'el': 52, 'coupe': 3}])
    return erreurs


if __name__ == '__main__':
    sys.exit(1 if main() else 0)
