"""Les batiments de niveau 1 du village du joueur, dans le style des grandes constructions de colfab77 (toits raides, poutres, pied en pierre).

    python3 outils/village/fabriquer.py [dossier]      (depuis la racine)

Ecrit un fichier .nbt par batiment, les verifie (passages, blocs obligatoires, lumiere, terrain) et dessine les planches.
Deux bois seulement : A (murs et poutres) et B (toits et portes), pour que le joueur puisse les remplacer par les siens.
La facade regarde le nord. Le premier etage du plan (y = plan.sol) remplace l'herbe.
"""
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from plan import DIRS, OPPOSE, Plan  # noqa: E402
from rendu import CIEL, dessine  # noqa: E402
import atelier_terrier  # noqa: E402
import comptoir  # noqa: E402
import relais  # noqa: E402
import bibliotheque
import filature
import fumoir
import infirmerie
import laboratoire
import tour_lanterne  # noqa: E402

A, B = 'oak', 'spruce'
MOD = 'lemopemodv2:'


# -------------------------------------------------------------------- morceaux communs

def toit(p, a0, a1, l0, l1, y, pas, axe='z', cotes=(), bout=(True, True)):
    """Toit raide. a0..a1 : les colonnes en travers (debords compris) ; l0..l1 : la longueur. y : hauteur du debord.
    pas : de combien le toit monte a chaque colonne, du bord vers le milieu. cotes : les rangs en bois clair. bout : pointes relevees."""
    pos = (lambda a, l: (a, l)) if axe == 'z' else (lambda a, l: (l, a))
    monte = ('east', 'west') if axe == 'z' else ('south', 'north')
    n = (a1 - a0) // 2
    hauts = [y]
    for v in pas:
        hauts.append(hauts[-1] + v)
    assert len(hauts) == n + 1, (p.nom, len(hauts), n + 1)
    pair = (a1 - a0) % 2
    for l in range(l0, l1 + 1):
        clair = l in cotes or l in (l0, l1)
        bois = A if clair else B
        for i in range(n + 1):
            bas = y if i == 0 else hauts[i - 1] + 1
            for a, f in {(a0 + i, monte[0]), (a1 - i, monte[1])}:
                x, z = pos(a, l)
                milieu = i == n and not pair
                for h in range(bas, hauts[i]):
                    p.set(x, h, z, bois + '_planks')
                if milieu:
                    p.set(x, hauts[i], z, bois + '_planks')
                    p.set(x, hauts[i] + 1, z, bois + '_slab')
                else:
                    p.set(x, hauts[i], z, bois + '_stairs', facing=f)
                if i == 0:
                    p.set(x, y - 1, z, bois + '_stairs', facing=f, half='top')
    for ok, l, f in ((bout[0], l0, 'north' if axe == 'z' else 'west'), (bout[1], l1, 'south' if axe == 'z' else 'east')):
        if ok:
            for a in {a0 + n, a1 - n}:
                x, z = pos(a, l)
                p.set(x, hauts[-1] + 1, z, A + '_stairs', facing=f)
    return hauts


def pignon(p, a0, a1, l, hauts, y, axe='z', bloc=None):
    """Remplit le triangle du mur sous le toit. y : la premiere rangee."""
    n = (a1 - a0) // 2
    for a in range(a0 + 1, a1):
        i = min(a - a0, a1 - a)
        i = min(i, n)
        for h in range(y, hauts[i - 1] + 1):
            x, z = (a, l) if axe == 'z' else (l, a)
            if (x, h, z) not in p.b:
                p.set(x, h, z, bloc or A + '_planks')


def murs(p, x0, z0, x1, z1, h, poteaux_x=(), poteaux_z=(), sol='cobblestone', pied='cobblestone'):
    """Sol, pied en pierre (y+1), planches, poteaux en buches et ceinture de poutres en haut (y+h)."""
    s = p.sol
    p.boite(x0, s, z0, x1, s, z1, sol)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if x0 < x < x1 and z0 < z < z1:
                continue
            coin = x in (x0, x1) and z in (z0, z1)
            pot = coin or x in (x0, x1) and z in poteaux_z or z in (z0, z1) and x in poteaux_x
            for y in range(1, h):
                if pot:
                    p.set(x, s + y, z, A + '_log', axis='y')
                else:
                    p.set(x, s + y, z, pied if y == 1 else A + '_planks')
            p.set(x, s + h, z, A + '_log', axis='y' if coin else 'x' if z in (z0, z1) else 'z')


def fenetre(p, x, y, z, cote, volets=True):
    """Une vitre et ses deux volets, poses dehors."""
    p.set(x, y, z, 'glass_pane')
    d = DIRS[cote]
    if volets:
        for k in (-1, 1):
            q = (x + d[0] + (k if d[2] else 0), y, z + d[2] + (k if d[0] else 0))
            if q not in p.b:
                p.set(*q, B + '_trapdoor', facing=cote, half='bottom', open=True, powered=False, waterlogged=False)


def lanterne(p, x, y, z, pendue=True):
    p.set(x, y, z, 'lantern', hanging=pendue, waterlogged=False)


def torche(p, x, y, z, vers):
    p.set(x, y, z, 'wall_torch', facing=vers)


def coffre(p, x, y, z, facing):
    p.set(x, y, z, 'chest', facing=facing, type='single', waterlogged=False)


def tonneau(p, x, y, z, facing='up'):
    p.set(x, y, z, 'barrel', facing=facing, open=False)


def poutres(p, xs, y, z, dehors):
    """Des bouts de poutre qui depassent de la facade."""
    for x in xs:
        p.set(x, y, z + dehors, A + '_log', axis='z')


def cheminee(p, x, z, y0, y1):
    p.boite(x, y0, z, x, y1, z, 'cobblestone')
    p.set(x, y1 + 1, z, 'cobblestone_wall', up=True, north='none', south='none', east='none', west='none', waterlogged=False)
    p.set(x, y1 + 2, z, 'cobblestone_slab')


# -------------------------------------------------------------------- les batiments

def maison_a():
    p = Plan('maison_a', (9, 14, 9))
    murs(p, 1, 1, 7, 7, 4, poteaux_z=(4,), sol=A + '_planks')
    h = toit(p, 0, 8, 0, 8, 4, (1, 2, 2, 2))
    for z in (1, 7):
        pignon(p, 0, 8, z, h, 5)
    p.porte(4, 1, 1, B, 'south')
    p.set(4, 0, 0, 'cobblestone')
    for x in (3, 5):
        p.set(x, 1, 1, A + '_log', axis='y')
        p.set(x, 2, 1, A + '_log', axis='y')
        p.set(x, 3, 1, A + '_log', axis='y')
    p.set(4, 3, 1, A + '_planks')
    fenetre(p, 4, 6, 1, 'north')
    fenetre(p, 4, 6, 7, 'south')
    fenetre(p, 1, 2, 3, 'west', False)
    fenetre(p, 7, 2, 3, 'east', False)
    fenetre(p, 1, 2, 5, 'west', False)
    fenetre(p, 7, 2, 5, 'east', False)
    poutres(p, (2, 6), 4, 1, -1)
    lanterne(p, 2, 3, 0)
    lanterne(p, 6, 3, 0)
    # dedans : un lit de chaque cote, le coin feu au fond
    p.lit(2, 1, 5, 'south')
    p.lit(6, 1, 5, 'south')
    coffre(p, 2, 1, 2, 'east')
    p.set(4, 1, 6, 'furnace', facing='north', lit=False)
    p.set(4, 2, 6, 'cobblestone')
    p.set(4, 3, 6, 'cobblestone')
    p.set(6, 1, 2, 'crafting_table')
    p.boite(1, 4, 4, 7, 4, 4, A + '_log', axis='x')
    lanterne(p, 4, 3, 4)
    p.boite(4, 1, 3, 4, 1, 5, 'red_carpet')
    return p


def maison_b():
    """Le faitage dans l'autre sens, un auvent sur la porte et une cheminee dehors."""
    p = Plan('maison_b', (10, 14, 10))
    murs(p, 1, 2, 7, 8, 4, poteaux_x=(3, 5), sol=A + '_planks')
    h = toit(p, 1, 9, 0, 8, 4, (1, 2, 2, 2), axe='x')
    for x in (1, 7):
        pignon(p, 1, 9, x, h, 5, axe='x')
    p.porte(4, 1, 2, B, 'south')
    p.set(4, 3, 2, A + '_planks')
    p.set(4, 0, 1, 'cobblestone')
    p.set(4, 0, 0, 'cobblestone')
    # petit auvent pointu sur la porte
    for x in (3, 5):
        p.set(x, 1, 0, A + '_fence')
        p.set(x, 2, 0, A + '_fence')
        p.set(x, 3, 0, A + '_log', axis='z')
        p.set(x, 3, 1, A + '_log', axis='z')
    for z in (0, 1):
        p.set(3, 4, z, B + '_stairs', facing='east')
        p.set(5, 4, z, B + '_stairs', facing='west')
        p.set(4, 4, z, B + '_planks')
        p.set(4, 5, z, B + '_slab')
    lanterne(p, 4, 3, 0)
    fenetre(p, 2, 2, 2, 'north', False)
    fenetre(p, 6, 2, 2, 'north', False)
    fenetre(p, 4, 2, 8, 'south')
    fenetre(p, 1, 2, 5, 'west')
    fenetre(p, 1, 6, 5, 'west')
    fenetre(p, 7, 6, 5, 'east')
    cheminee(p, 8, 5, 0, 11)
    p.boite(8, 0, 4, 8, 2, 6, 'cobblestone')
    for z, f in ((4, 'south'), (6, 'north')):
        p.set(8, 3, z, 'cobblestone_stairs', facing=f)
    p.set(7, 1, 5, 'furnace', facing='west', lit=False)
    p.set(7, 2, 5, 'cobblestone')
    p.lit(3, 1, 7, 'west', 'blue')
    p.lit(5, 1, 7, 'east', 'blue')
    coffre(p, 4, 1, 7, 'north')
    p.set(2, 1, 3, 'crafting_table')
    tonneau(p, 6, 1, 3)
    p.boite(4, 4, 3, 4, 4, 7, A + '_log', axis='z')
    lanterne(p, 4, 3, 5)
    p.boite(3, 1, 5, 5, 1, 5, 'blue_carpet')
    return p


def hotel_de_ville():
    """Grande salle, foyer au milieu, porche et petit clocheton."""
    p = Plan('hotel_de_ville', (15, 25, 15))
    murs(p, 1, 3, 13, 13, 5, poteaux_x=(4, 10), poteaux_z=(6, 10), sol=A + '_planks')
    h = toit(p, 0, 14, 2, 14, 5, (1, 1, 2, 2, 2, 2, 1), cotes=(6, 10))
    for z in (3, 13):
        pignon(p, 0, 14, z, h, 6)
    # poutres de la facade
    for z, d in ((3, -1), (13, 1)):
        for x in (4, 10):
            for y in range(6, h[3 if x == 4 else 3] + 1):
                p.set(x, y, z, A + '_log', axis='y')
        for y in range(6, h[6]):
            p.set(7, y, z, A + '_log', axis='y')
        p.boite(4, 9, z, 10, 9, z, A + '_log', axis='x')
        for x in (5, 9):
            fenetre(p, x, 7, z, 'north' if d < 0 else 'south', False)
        poutres(p, (2, 12), 5, z, d)
        lanterne(p, 2, 4, z + d)
        lanterne(p, 12, 4, z + d)
    # porche
    p.boite(5, 0, 0, 9, 0, 2, 'cobblestone')
    for x in (5, 9):
        p.boite(x, 1, 0, x, 3, 0, A + '_log', axis='y')
        p.boite(x, 4, 0, x, 4, 2, A + '_log', axis='z')
        p.set(x, 1, 1, A + '_fence')
        p.set(x, 1, 2, A + '_fence')
    toit(p, 4, 10, 0, 1, 5, (1, 1, 1), bout=(True, False))
    p.boite(6, 5, 1, 8, 5, 1, A + '_planks')
    p.set(7, 6, 1, A + '_planks')
    lanterne(p, 7, 4, 1)
    p.porte(6, 1, 3, B, 'south')
    p.porte(7, 1, 3, B, 'south')
    p.porte(8, 1, 3, B, 'south', 'right')
    p.set(7, 1, 3, A + '_log', axis='y')
    p.set(7, 2, 3, A + '_log', axis='y')
    p.boite(6, 3, 3, 8, 3, 3, A + '_planks')
    for z in (4, 8, 12):
        for x, c in ((1, 'west'), (13, 'east')):
            fenetre(p, x, 3, z, c)
            p.set(x, 2, z, 'cobblestone')
    fenetre(p, 5, 3, 13, 'south')
    fenetre(p, 9, 3, 13, 'south')
    # charpente
    for z in (6, 10):
        p.boite(2, 5, z, 12, 5, z, A + '_log', axis='x')
        for x in (4, 10):
            p.boite(x, 1, z, x, 4, z, A + '_log', axis='y')
            for y, k in ((3, -1), (3, 1)):
                torche(p, x + k, y, z, 'west' if k < 0 else 'east')
        lanterne(p, 7, 4, z)
    # le bloc de la cite au fond, sur une estrade ; le foyer au milieu
    p.boite(6, 0, 7, 8, 0, 9, 'cobblestone')
    p.set(7, 1, 8, 'campfire', facing='north', lit=True, signal_fire=False, waterlogged=False)
    p.set(7, 1, 12, MOD + 'hotel_de_ville')
    p.set(6, 1, 12, 'red_carpet')
    p.set(8, 1, 12, 'red_carpet')
    p.boite(7, 1, 10, 7, 1, 11, 'red_carpet')
    p.set(11, 1, 12, 'cartography_table')
    p.set(9, 1, 12, 'lectern', facing='north', has_book=False, powered=False)
    for z in (8,):
        for x, f in ((3, 'west'), (11, 'east')):
            p.set(x, 1, z, A + '_stairs', facing=f)
    p.set(3, 1, 12, 'bookshelf')
    p.set(2, 1, 12, 'bookshelf')
    p.set(2, 2, 12, 'bookshelf')
    # clocheton
    s = h[-1]
    p.boite(6, s, 7, 8, s + 1, 9, A + '_planks')
    for x in (6, 8):
        for z in (7, 9):
            p.set(x, s + 2, z, A + '_fence')
            p.set(x, s + 1, z, A + '_log', axis='y')
    lanterne(p, 7, s + 2, 8, False)
    t = s + 3
    for k, (r, y) in enumerate(((1, t), (0, t + 1))):
        if r:
            for x in range(6, 9):
                p.set(x, y, 7, B + '_stairs', facing='south')
                p.set(x, y, 9, B + '_stairs', facing='north')
            p.set(6, y, 8, B + '_stairs', facing='east')
            p.set(8, y, 8, B + '_stairs', facing='west')
        p.set(7, y, 8, B + '_planks')
    p.set(7, t + 2, 8, B + '_fence')
    p.set(7, t + 3, 8, B + '_fence')
    return p


def builder():
    """Hangar a moitie ouvert, avec ses piles de bois et de pierre."""
    p = Plan('builder', (11, 15, 11))
    p.boite(1, 0, 1, 9, 0, 9, 'cobblestone')
    for x in (1, 5, 9):
        for z in (1, 5, 9):
            if (x, z) not in ((5, 1), (5, 5)):
                p.boite(x, 1, z, x, 4, z, A + '_log', axis='y')
    # l'atelier ferme : la moitie du fond
    for x in range(2, 9):
        for y in (1, 2, 3):
            if x != 5:
                p.set(x, y, 9, 'cobblestone' if y == 1 else A + '_planks')
    for z in (6, 7, 8):
        for x in (1, 9):
            for y in (1, 2, 3):
                p.set(x, y, z, 'cobblestone' if y == 1 else A + '_planks')
    for x in (1, 9):
        p.boite(x, 4, 2, x, 4, 4, A + '_log', axis='z')
        p.boite(x, 4, 6, x, 4, 8, A + '_log', axis='z')
        for z in (2, 3, 4):
            p.set(x, 1, z, A + '_fence')
    for z in (1, 5, 9):
        p.boite(2, 4, z, 8, 4, z, A + '_log', axis='x')
    h = toit(p, 0, 10, 0, 10, 4, (1, 1, 2, 2, 2), cotes=(5,))
    pignon(p, 0, 10, 9, h, 5)
    pignon(p, 0, 10, 1, h, 7)
    fenetre(p, 3, 2, 9, 'south')
    fenetre(p, 7, 2, 9, 'south')
    fenetre(p, 5, 6, 9, 'south')
    for x in (3, 7):
        lanterne(p, x, 3, 1)
    lanterne(p, 5, 3, 5)
    p.set(2, 1, 8, 'crafting_table')
    p.set(3, 1, 8, 'stonecutter', facing='north')
    coffre(p, 7, 1, 8, 'north')
    coffre(p, 8, 1, 8, 'north')
    # les piles
    for x, y in ((2, 1), (3, 1), (2, 2)):
        p.set(x, y, 5, B + '_planks')
        p.set(x, y, 4, A + '_planks')
    p.set(3, 2, 4, A + '_slab')
    p.boite(8, 1, 4, 8, 2, 5, 'stone_bricks')
    p.set(7, 1, 5, 'cobblestone')
    p.set(7, 1, 4, 'cobblestone_slab')
    p.set(8, 3, 4, 'stone_brick_slab')
    # la grue du chantier : une poutre qui sort du pignon
    p.boite(5, 8, 0, 5, 8, 1, A + '_log', axis='z')
    p.set(5, 7, 0, 'chain', axis='y')
    p.set(5, 6, 0, 'chain', axis='y')
    p.set(5, 5, 0, A + '_planks')
    return p


def entrepot():
    """Une grange : grande porte, allee large de 3, coffres et tiroirs de chaque cote."""
    p = Plan('entrepot', (13, 18, 13))
    murs(p, 1, 1, 11, 11, 5, poteaux_x=(4, 8), poteaux_z=(4, 8))
    h = toit(p, 0, 12, 0, 12, 5, (1, 1, 2, 2, 2, 2), cotes=(4, 8))
    for z in (1, 11):
        pignon(p, 0, 12, z, h, 6)
        for x in (4, 8):
            p.boite(x, 6, z, x, h[3], z, A + '_log', axis='y')
        p.boite(4, 9, z, 8, 9, z, A + '_log', axis='x')
    # la grande porte : 3 de large, 3 de haut, ouverte, avec ses deux battants contre le mur
    p.vide(5, 1, 1, 7, 3, 1)
    p.boite(5, 0, 0, 7, 0, 0, 'cobblestone')
    p.boite(5, 4, 1, 7, 4, 1, A + '_planks')
    for y in (1, 2, 3):
        for x in (3, 9):
            p.set(x, y, 0, B + '_trapdoor', facing='north', half='bottom', open=True, powered=False, waterlogged=False)
        for x in (2, 10):
            p.set(x, y, 0, B + '_trapdoor', facing='north', half='bottom', open=True, powered=False, waterlogged=False)
    # le fenil et sa poulie
    p.set(6, 7, 1, 'glass_pane')
    p.boite(6, 10, 0, 6, 10, 1, A + '_log', axis='z')
    p.set(6, 9, 0, 'chain', axis='y')
    p.set(6, 8, 0, 'hay_block', axis='y')
    fenetre(p, 6, 7, 11, 'south')
    for z in (3, 6, 9):
        for x, c in ((1, 'west'), (11, 'east')):
            fenetre(p, x, 4, z, c)
    for z in (4, 8):
        p.boite(2, 5, z, 10, 5, z, A + '_log', axis='x')
        for x in (3, 9):
            p.boite(x, 1, z, x, 4, z, A + '_log', axis='y')
        lanterne(p, 6, 4, z)
        torche(p, 4, 3, z, 'east')
        torche(p, 8, 3, z, 'west')
    # rangements : bois a gauche, pierre a droite, tiroirs et controleur au fond
    for z in (2, 3, 5, 6):
        coffre(p, 2, 1, z, 'east')
        coffre(p, 10, 1, z, 'west')
    for z in (3, 5):
        tonneau(p, 2, 3, z, 'east')
    for x in (4, 5, 7, 8):
        for y in (1, 2):
            p.set(x, y, 10, MOD + 'tiroir_simple', facing='north')
    p.set(6, 1, 10, MOD + 'controleur_tiroirs', facing='north')
    p.set(6, 2, 10, 'crafting_table')
    p.set(10, 1, 9, MOD + 'garde_manger', facing='west')
    p.set(2, 1, 9, 'hay_block', axis='y')
    p.set(2, 1, 10, 'hay_block', axis='x')
    p.set(2, 2, 10, 'hay_block', axis='y')
    tonneau(p, 10, 1, 10)
    poutres(p, (4, 8), 4, 1, -1)
    lanterne(p, 4, 3, 0)
    lanterne(p, 8, 3, 0)
    return p


def bucheron():
    """Cabane et long auvent, avec les buches empilees dessous."""
    p = Plan('bucheron', (13, 14, 9))
    d = 4
    murs(p, d + 1, 1, d + 7, 7, 4, poteaux_z=(4,))
    h = toit(p, d, d + 8, 0, 8, 4, (1, 2, 2, 2))
    for z in (1, 7):
        pignon(p, d, d + 8, z, h, 5)
        p.boite(d + 4, 5, z, d + 4, 9, z, A + '_log', axis='y')
    p.porte(d + 4, 1, 1, B, 'south')
    p.set(d + 4, 3, 1, A + '_planks')
    p.set(d + 4, 0, 0, 'cobblestone')
    fenetre(p, d + 2, 2, 1, 'north', False)
    fenetre(p, d + 6, 2, 1, 'north', False)
    fenetre(p, d + 7, 2, 3, 'east', False)
    fenetre(p, d + 7, 2, 5, 'east', False)
    fenetre(p, d + 4, 2, 7, 'south')
    # auvent : il prolonge la pente du toit
    for z in range(0, 9):
        bois = A if z in (0, 8) else B
        for x, y in ((4, 3), (3, 3), (2, 3), (1, 2), (0, 2)):
            p.b.pop((x, y, z), None)
        p.set(4, 3, z, bois + '_planks')
        p.set(3, 3, z, bois + '_slab', type='top')
        p.set(2, 3, z, bois + '_slab', type='bottom')
        p.set(1, 3, z, bois + '_slab', type='bottom')
    for z in (1, 4, 7):
        p.boite(1, 1, z, 1, 2, z, A + '_log', axis='y')
    p.boite(1, 0, 1, 4, 0, 7, 'coarse_dirt')
    for z in range(4, 8):
        for x, y in ((3, 1), (4, 1), (4, 2)):
            p.set(x, y, z, (B if (x + y + z // 2) % 2 else A) + '_log', axis='z')
    p.set(3, 1, 2, A + '_log', axis='y')  # le billot
    poutres(p, (d + 2, d + 6), 4, 1, -1)
    lanterne(p, d + 2, 3, 0)
    lanterne(p, d + 6, 3, 0)
    p.boite(d + 2, 4, 4, d + 6, 4, 4, A + '_log', axis='x')
    lanterne(p, d + 4, 3, 4)
    p.set(d + 2, 1, 6, 'crafting_table')
    coffre(p, d + 6, 1, 6, 'north')
    tonneau(p, d + 6, 1, 5)
    p.set(d + 2, 1, 2, A + '_log', axis='x')
    lanterne(p, 2, 2, 4)
    return p


def fermier():
    """Remise a outils, foin et epouvantail."""
    p = Plan('fermier', (11, 14, 11))
    murs(p, 1, 1, 7, 7, 4, poteaux_x=(4,), sol='coarse_dirt')
    h = toit(p, 0, 8, 0, 8, 4, (1, 2, 2, 2), axe='x')
    for x in (1, 7):
        pignon(p, 0, 8, x, h, 5, axe='x', bloc=B + '_planks')
        p.boite(x, 5, 4, x, 9, 4, A + '_log', axis='y')
    p.porte(3, 1, 1, B, 'south')
    p.set(3, 3, 1, A + '_planks')
    p.set(3, 0, 0, 'grass_path')
    fenetre(p, 6, 2, 1, 'north', False)
    fenetre(p, 1, 2, 4, 'west', False)
    p.set(1, 3, 4, A + '_log', axis='y')
    fenetre(p, 3, 2, 7, 'south', False)
    fenetre(p, 5, 2, 7, 'south', False)
    # l'appentis a foin, cote est
    p.boite(8, 0, 1, 10, 0, 7, 'coarse_dirt')
    for z in (1, 7):
        p.boite(10, 1, z, 10, 2, z, A + '_fence')
    for z in range(0, 9):
        bois = A if z in (0, 8) else B
        p.set(8, 3, z, bois + '_planks')
        p.set(8, 4, z, bois + '_slab')
        p.set(9, 3, z, bois + '_slab', type='top')
        p.set(10, 3, z, bois + '_slab', type='bottom')
    for x, y, z in ((8, 1, 6), (9, 1, 6), (8, 2, 6), (8, 1, 5), (9, 1, 5), (8, 1, 4)):
        p.set(x, y, z, 'hay_block', axis='y' if (x + z) % 2 else 'z')
    # l'epouvantail
    p.set(9, 1, 9, A + '_fence')
    p.set(9, 2, 9, 'hay_block', axis='y')
    p.set(9, 3, 9, 'carved_pumpkin', facing='north')
    p.set(9, 0, 9, 'coarse_dirt')
    p.boite(2, 4, 4, 6, 4, 4, A + '_log', axis='x')
    lanterne(p, 4, 3, 4)
    lanterne(p, 6, 3, 0)
    p.set(2, 1, 2, 'composter', level=0)
    coffre(p, 6, 1, 6, 'north')
    tonneau(p, 5, 1, 6)
    p.set(2, 1, 6, 'crafting_table')
    p.set(6, 1, 2, 'hay_block', axis='y')
    lanterne(p, 10, 2, 4)
    return p


def eleveur():
    """Etable : une ouverture large de 5 et haute de 4, assez grande pour l'Abominotouffe."""
    p = Plan('eleveur', (11, 16, 11))
    murs(p, 1, 1, 9, 9, 5, poteaux_z=(5,), sol='coarse_dirt')
    h = toit(p, 0, 10, 0, 10, 5, (1, 1, 2, 2, 2), cotes=(5,))
    for z in (1, 9):
        pignon(p, 0, 10, z, h, 6, bloc=B + '_planks')
    p.vide(3, 1, 1, 7, 4, 1)
    p.boite(3, 0, 0, 7, 0, 0, 'coarse_dirt')
    for x in (2, 8):
        p.boite(x, 1, 1, x, 4, 1, A + '_log', axis='y')
    for x, f in ((3, 'west'), (7, 'east')):
        p.set(x, 4, 1, A + '_stairs', facing=f, half='top')
    # la croix de la grange et le fenil
    p.boite(5, 6, 1, 5, 10, 1, A + '_log', axis='y')
    p.boite(3, 8, 1, 7, 8, 1, A + '_log', axis='x')
    fenetre(p, 5, 7, 9, 'south')
    for z in (3, 7):
        for x, c in ((1, 'west'), (9, 'east')):
            fenetre(p, x, 3, z, c)
    p.boite(2, 5, 5, 8, 5, 5, A + '_log', axis='x')
    lanterne(p, 5, 4, 5)
    lanterne(p, 2, 4, 0)
    lanterne(p, 8, 4, 0)
    p.set(2, 5, 0, A + '_log', axis='z')
    p.set(8, 5, 0, A + '_log', axis='z')
    # dedans : deux stalles, l'eau, le foin, le coin de la laine
    for x in (2, 3):
        p.set(x, 1, 4, A + '_fence')
    for x in (7, 8):
        p.set(x, 1, 4, A + '_fence')
    p.set(2, 1, 8, 'loom', facing='north')
    coffre(p, 3, 1, 8, 'north')
    p.set(8, 1, 3, 'cauldron', level=3)
    for x, y, z in ((7, 1, 8), (8, 1, 8), (8, 2, 8), (8, 1, 7)):
        p.set(x, y, z, 'hay_block', axis='x' if y == 1 else 'y')
    p.set(2, 1, 3, 'hay_block', axis='y')
    p.set(5, 1, 8, 'white_wool')
    p.set(5, 2, 8, 'white_carpet')
    torche(p, 2, 3, 6, 'east')
    torche(p, 8, 3, 6, 'west')
    return p


def mineur():
    """Abri en pierre sur le puits, avec son chevalement et sa poulie."""
    p = Plan('mineur', (11, 17, 11), sol=1)
    s = 1
    p.boite(1, s, 1, 9, s, 9, 'cobblestone')
    for x in range(1, 10):
        for z in range(1, 10):
            if 1 < x < 9 and 1 < z < 9:
                continue
            coin = x in (1, 9) and z in (1, 9)
            for y in range(1, 4):
                p.set(x, s + y, z, A + '_log' if coin else 'stone_bricks' if (x * 3 + y * 5 + z * 7) % 6 == 0 else 'cobblestone',
                      **({'axis': 'y'} if coin else {}))
            p.set(x, s + 4, z, A + '_log', axis='y' if coin else 'x' if z in (1, 9) else 'z')
    h = toit(p, 0, 10, 0, 10, s + 4, (1, 1, 2, 2, 2), cotes=(5,))
    for z in (1, 9):
        pignon(p, 0, 10, z, h, s + 5)
        p.boite(5, s + 5, z, 5, s + 9, z, A + '_log', axis='y')
        fenetre(p, 3, s + 6, z, 'north' if z == 1 else 'south', False)
        fenetre(p, 7, s + 6, z, 'north' if z == 1 else 'south', False)
    # l'entree, large de 3, etayee comme une galerie
    p.vide(4, s + 1, 1, 6, s + 3, 1)
    p.boite(4, s, 0, 6, s, 0, 'cobblestone')
    for x in (3, 7):
        p.boite(x, s + 1, 1, x, s + 3, 1, A + '_log', axis='y')
        lanterne(p, x, s + 3, 0)
        p.set(x, s + 4, 0, A + '_log', axis='z')
    for x, f in ((4, 'west'), (6, 'east')):
        p.set(x, s + 3, 1, A + '_stairs', facing=f, half='top')
    # le puits de 3 x 3 et sa margelle
    p.boite(4, 0, 4, 6, 1, 6, 'air')
    for y in (0, 1):
        for x in range(3, 8):
            for z in range(3, 8):
                if x in (3, 7) or z in (3, 7):
                    p.set(x, y, z, 'cobblestone')
    for x in (3, 7):
        for z in (3, 5, 7):
            if (x, z) != (3, 5) and (x, z) != (7, 5):
                p.boite(x, s + 1, z, x, s + 4, z, A + '_log', axis='y')
        for z in (4, 5, 6):
            p.set(x, s + 1, z, A + '_fence')
            p.set(x, s + 4, z, A + '_log', axis='z')
    for x in (4, 5, 6):
        p.set(x, s + 1, 7, A + '_fence')
        p.set(x, s + 4, 3, A + '_log', axis='x')
        p.set(x, s + 4, 7, A + '_log', axis='x')
    p.boite(5, s + 4, 4, 5, s + 4, 6, A + '_log', axis='z')
    p.set(5, s + 3, 5, 'chain', axis='y')
    p.set(5, s + 2, 5, 'chain', axis='y')
    lanterne(p, 5, s + 1, 5)
    for y in (0, 1):
        p.set(4, y, 4, 'ladder', facing='south', waterlogged=False)
    p.set(2, s + 1, 8, 'blast_furnace', facing='north', lit=False)
    p.set(3, s + 1, 8, 'blast_furnace', facing='north', lit=False)
    coffre(p, 8, s + 1, 8, 'north')
    tonneau(p, 7, s + 1, 8)
    torche(p, 2, s + 3, 5, 'east')
    torche(p, 8, s + 3, 5, 'west')
    p.set(8, s + 1, 2, 'cobblestone')
    p.set(8, s + 2, 2, 'cobblestone_slab')
    return p


def pecheur():
    """Cabane sur pilotis et ponton. La rive est au nord, l'eau au sud."""
    s = 3
    p = Plan('pecheur', (9, 17, 16), sol=s)
    p.eau = lambda x, z: z >= 3
    p.boite(1, s, 0, 7, s, 8, B + '_planks')
    p.boite(3, s, 9, 5, s, 15, B + '_planks')
    for x, z in ((1, 3), (7, 3), (1, 8), (7, 8), (3, 11), (5, 11), (3, 15), (5, 15)):
        p.boite(x, 0, z, x, s, z, A + '_log', axis='y')
    # la cabane : 5 x 5 sur la plateforme
    for x in range(2, 7):
        for z in range(2, 7):
            if x in (2, 6) or z in (2, 6):
                coin = x in (2, 6) and z in (2, 6)
                for y in (1, 2, 3):
                    p.set(x, s + y, z, A + ('_log' if coin else '_planks'), **({'axis': 'y'} if coin else {}))
    h = toit(p, 1, 7, 1, 7, s + 4, (2, 2, 2))
    for x in (2, 6):
        p.boite(x, s + 4, 2, x, s + 4, 6, A + '_log', axis='z')
    for z in (2, 6):
        p.boite(2, s + 4, z, 6, s + 4, z, A + '_log', axis='x')
        pignon(p, 1, 7, z, h, s + 5)
    p.porte(4, s + 1, 2, B, 'south')
    p.porte(4, s + 1, 6, B, 'north')
    fenetre(p, 4, s + 6, 2, 'north', False)
    fenetre(p, 4, s + 6, 6, 'south', False)
    fenetre(p, 2, s + 2, 4, 'west')
    fenetre(p, 6, s + 2, 4, 'east')
    lanterne(p, 4, s + 4, 4)
    p.set(4, s + 5, 4, A + '_log', axis='x')
    p.set(3, s + 5, 4, A + '_log', axis='x')
    p.set(5, s + 5, 4, A + '_log', axis='x')
    coffre(p, 3, s + 1, 5, 'east')
    tonneau(p, 5, s + 1, 5)
    tonneau(p, 5, s + 1, 3)
    p.set(3, s + 1, 3, 'crafting_table')
    # la terrasse, le feu et le ponton
    p.set(1, s + 1, 8, A + '_fence')
    p.set(7, s + 1, 8, A + '_fence')
    p.set(1, s + 1, 7, A + '_fence')
    p.set(2, s + 1, 8, A + '_fence')
    p.set(7, s + 1, 7, A + '_fence')
    p.set(6, s, 8, 'cobblestone')
    p.set(6, s + 1, 8, 'campfire', facing='north', lit=True, signal_fire=False, waterlogged=False)
    for x, z in ((3, 11), (5, 11), (3, 15), (5, 15)):
        p.set(x, s + 1, z, A + '_fence')
    for x, z in ((3, 15), (5, 11)):
        lanterne(p, x, s + 2, z, False)
    tonneau(p, 5, s + 1, 13)
    poutres(p, (2, 6), s + 4, 2, -1)
    lanterne(p, 2, s + 3, 1)
    lanterne(p, 6, s + 3, 1)
    return p


def garde():
    """Petite tour : pied en pierre, plateforme avec la cloche, toit pointu."""
    p = Plan('garde', (9, 21, 9))
    p.boite(2, 0, 2, 6, 0, 6, 'cobblestone')
    for x in range(2, 7):
        for z in range(2, 7):
            if x in (2, 6) or z in (2, 6):
                coin = x in (2, 6) and z in (2, 6)
                for y in range(1, 9):
                    if coin:
                        p.set(x, y, z, A + '_log', axis='y')
                    elif y <= 3:
                        p.set(x, y, z, 'stone_bricks' if (x + y * 2 + z) % 5 == 0 else 'cobblestone')
                    elif y in (4, 8):
                        p.set(x, y, z, A + '_log', axis='x' if z in (2, 6) else 'z')
                    else:
                        p.set(x, y, z, A + '_planks')
    # contreforts du pied
    for x in (1, 7):
        for z in (2, 6):
            p.set(x, 1, z, 'cobblestone')
            p.set(x, 2, z, 'cobblestone_stairs', facing='east' if x == 1 else 'west')
    # la plateforme, portee par des poutres
    for x in (1, 7):
        for z in (2, 4, 6):
            p.set(x, 8, z, A + '_log', axis='x')
    for z in (1, 7):
        for x in (2, 4, 6):
            p.set(x, 8, z, A + '_log', axis='z')
    p.boite(1, 9, 1, 7, 9, 7, A + '_planks')
    for x in range(1, 8):
        for z in range(1, 8):
            if x in (1, 7) or z in (1, 7):
                p.set(x, 10, z, A + '_fence')
    for x in (1, 7):
        for z in (1, 7):
            p.boite(x, 10, z, x, 12, z, A + '_log', axis='y')
    # toit a quatre pentes
    y = 13
    for r, monte in ((4, 1), (3, 2), (2, 2), (1, 2)):
        for k in range(monte):
            esc = k == monte - 1
            for x in range(4 - r, 5 + r):
                for z in range(4 - r, 5 + r):
                    if max(abs(x - 4), abs(z - 4)) != r:
                        continue
                    if not esc:
                        p.set(x, y, z, B + '_planks')
                        continue
                    f = 'east' if x == 4 - r else 'west' if x == 4 + r else 'south' if z == 4 - r else 'north'
                    p.set(x, y, z, B + '_stairs', facing=f)
            y += 1
    p.set(4, y - 1, 4, B + '_planks')
    p.set(4, y, 4, A + '_fence')
    # l'interieur : porte, echelle jusqu'en haut, coffre, cible
    p.porte(4, 1, 2, B, 'south')
    p.set(4, 0, 1, 'cobblestone')
    for h in range(1, 10):
        p.set(4, h, 5, 'ladder', facing='north', waterlogged=False)
    coffre(p, 3, 1, 5, 'east')
    p.set(5, 1, 5, 'smithing_table')
    torche(p, 3, 3, 4, 'east')
    torche(p, 5, 7, 4, 'west')
    for x, z, c in ((4, 2, 'north'), (2, 4, 'west'), (6, 4, 'east')):
        fenetre(p, x, 6, z, c)
    p.set(3, 3, 1, A + '_log', axis='z')
    p.set(5, 3, 1, A + '_log', axis='z')
    lanterne(p, 3, 2, 1)
    lanterne(p, 5, 2, 1)
    p.boite(1, 13, 4, 7, 13, 4, A + '_log', axis='x')
    p.set(4, 12, 4, 'bell', attachment='ceiling', facing='north', powered=False)
    lanterne(p, 2, 12, 4)
    lanterne(p, 6, 12, 4)
    p.set(7, 1, 4, 'hay_block', axis='x')
    p.set(7, 2, 4, 'target', power=0)
    return p


# batiment -> (fonction, titre, terrain reserve, blocs obligatoires, lits)
BATIMENTS = {
    'maison_a': (maison_a, 'Maison, modèle A', (11, 11), {'chest': 1, 'furnace': 1}, 2),
    'maison_b': (maison_b, 'Maison, modèle B', (11, 11), {'chest': 1, 'furnace': 1}, 2),
    'hotel_de_ville': (hotel_de_ville, 'Hôtel de ville', (25, 25), {'hotel_de_ville': 1, 'cartography_table': 1, 'lectern': 1}, 0),
    'builder': (builder, 'Builder', (13, 13), {'crafting_table': 1, 'stonecutter': 1, 'chest': 2}, 0),
    'entrepot': (entrepot, 'Entrepôt', (17, 17), {'chest': 8, 'controleur_tiroirs': 1, 'garde_manger': 1}, 0),
    'bucheron': (bucheron, 'Bûcheron', (13, 13), {'crafting_table': 1, 'chest': 1, 'barrel': 1}, 0),
    'fermier': (fermier, 'Fermier', (13, 13), {'composter': 1, 'chest': 1, 'barrel': 1}, 0),
    'eleveur': (eleveur, 'Éleveur', (13, 13), {'loom': 1, 'cauldron': 1, 'chest': 1, 'hay_block': 4}, 0),
    'mineur': (mineur, 'Mineur', (13, 13), {'blast_furnace': 1, 'chest': 1, 'ladder': 1}, 0),
    'pecheur': (pecheur, 'Pêcheur', (11, 17), {'barrel': 2, 'chest': 1, 'campfire': 1}, 0),
    'garde': (garde, 'Garde', (9, 9), {'bell': 1, 'target': 1, 'chest': 1, 'ladder': 9}, 0),
    'tour_lanterne': (tour_lanterne.tour_1, 'Tour-lanterne', (9, 9), {'campfire': 1, 'chest': 1, 'barrel': 1, 'crafting_table': 1, 'ladder': 15}, 0),
    'comptoir': (comptoir.comptoir_1, 'Comptoir caravanier', (13, 13), {'chest': 2, 'barrel': 4, 'cartography_table': 1, 'lectern': 1, 'cauldron': 1, 'hay_block': 3}, 0),
    'atelier': (atelier_terrier.atelier_1, 'Atelier-terrier', (13, 13), {'barrel': 2, 'chest': 2, 'grindstone': 1, 'blast_furnace': 1, 'caisse_poudre': 3}, 0),
    'laboratoire': (laboratoire.laboratoire_1, 'Laboratoire du lotus', (13, 13), {'chest': 2, 'barrel': 1, 'brewing_stand': 2, 'cauldron': 1, 'lectern': 1}, 0),
    'fumoir': (fumoir.fumoir_1, 'Fumoir', (13, 13), {'chest': 2, 'barrel': 2, 'smoker': 2, 'campfire': 2}, 0),
    'infirmerie': (infirmerie.infirmerie_1, 'Infirmerie', (13, 13), {'chest': 2, 'barrel': 1, 'brewing_stand': 1, 'cauldron': 1}, 4),
    'filature': (filature.filature_1, 'Filature', (13, 13), {'chest': 2, 'barrel': 2, 'loom': 2}, 0),
    'bibliotheque': (bibliotheque.bibliotheque_1, 'Bibliothèque', (13, 13), {'chest': 2, 'barrel': 2, 'cartography_table': 1, 'lectern': 1, 'enchanting_table': 1}, 0),
    'relais': (relais.relais_1, 'Relais de poste', (13, 13), {'chest': 2, 'barrel': 5, 'cartography_table': 1, 'lectern': 1, 'borne_relais': 1}, 0),
}


# -------------------------------------------------------------------- verification

RESSOURCES = 'src/main/resources/'
LUMIERE = {'lantern': 15, 'wall_torch': 14, 'torch': 14, 'campfire': 15, 'hotel_de_ville': 9}


def parcours(p, echelles=True):
    """Partout ou l'on peut aller a pied depuis la rue : (les cases atteintes, « peut-on se tenir debout ici ? », « peut-on passer ici ? »)."""
    def passe(q):
        n = p.nom_en(q)
        if q[1] <= p.sol and q not in p.b:
            return False  # la terre
        return n in ('air', 'ladder', 'lantern', 'wall_torch', 'chain') and (echelles or n != 'ladder') or n.endswith(('_door', '_carpet'))

    def porte_pieds(q):
        d = (q[0], q[1] - 1, q[2])
        if p.nom_en(q) == 'ladder':
            return True
        if d not in p.b:
            return q[1] == p.sol + 1 and not (hasattr(p, 'eau') and p.eau(q[0], q[2]))
        n = p.nom_en(d)
        return n not in ('air', 'lantern', 'wall_torch', 'chain') and not n.endswith(('_fence', '_carpet', '_door', '_trapdoor', '_pane'))

    debout = lambda q: passe(q) and passe((q[0], q[1] + 1, q[2])) and porte_pieds(q)
    autour = lambda q: 0 <= q[1] <= p.taille[1] and all(-2 <= q[i] <= p.taille[i] + 1 for i in (0, 2))
    depart = next((q for q in ((x, p.sol + 1, -1) for x in range(p.taille[0])) if debout(q)), None)
    vus, file = {depart}, [depart]
    while file:
        x, y, z = file.pop()
        for dx, dy, dz in [(d[0], h, d[2]) for d in DIRS.values() for h in (-1, 0, 1)] + [(0, 1, 0), (0, -1, 0)]:
            q = (x + dx, y + dy, z + dz)
            if q in vus or not autour(q) or not debout(q):
                continue
            if dx == dz == 0 and 'ladder' not in (p.nom_en((x, y, z)), p.nom_en(q)):
                continue
            if dy == 1 and (dx or dz) and not passe((x, y + 2, z)):
                continue
            vus.add(q)
            file.append(q)
    return vus, debout, passe


def sombres(p, vus):
    """Les endroits couverts, atteints a pied, ou la lumiere est sous 8."""
    # la lumiere, comme dans le jeu : elle perd 1 par bloc
    lum, file = {}, []
    lampes = {}
    for k in p.b:
        lampes.setdefault(p.nom_en(k), []).append(k)
    for n, v in LUMIERE.items():
        for q in lampes.get(n, []):
            lum[q] = v
            file.append(q)
    while file:
        q = file.pop(0)
        for d in list(DIRS.values()) + [(0, 1, 0), (0, -1, 0)]:
            r = (q[0] + d[0], q[1] + d[1], q[2] + d[2])
            if p.dedans(r) and not p.plein(r) and lum.get(r, 0) < lum[q] - 1:
                lum[r] = lum[q] - 1
                file.append(r)
    couvert = lambda q: (q[0], p.sol, q[2]) in p.b and any((q[0], h, q[2]) in p.b for h in range(q[1] + 2, p.taille[1]))
    return [q for q in vus if couvert(q) and lum.get(q, 0) < 8]


def verifie(p, terrain, besoins, lits):
    """La liste des problemes : blocs qui manquent, postes hors d'atteinte, coins sombres, plan trop grand."""
    pb = []
    noms = {}
    for pos in p.b:
        noms.setdefault(p.nom_en(pos), []).append(pos)
    if p.taille[0] > terrain[0] or p.taille[2] > terrain[1]:
        pb.append('depasse du terrain : %s' % (p.taille,))
    for n, k in besoins.items():
        if len(noms.get(n, [])) < k:
            pb.append('il manque %s' % n)
    tetes = [q for n in noms if n.endswith('_bed') for q in noms[n] if p.etat_en(q)['part'] == 'head']
    if len(tetes) != lits:
        pb.append('%d lits au lieu de %d' % (len(tetes), lits))

    vus, _, _ = parcours(p)
    p.atteint = vus
    for n in list(besoins) + [m for m in noms if m.endswith('_bed')]:
        if n in ('hay_block', 'ladder', 'target', 'campfire'):
            continue
        for q in noms.get(n, []):
            if not any((q[0] + a, q[1] + c, q[2] + b) in vus for a in (-1, 0, 1) for b in (-1, 0, 1) for c in (-2, -1, 0, 1)):
                pb.append('%s hors d\'atteinte en %s' % (n, q))
    noirs = sombres(p, vus)
    if noirs:
        pb.append('%d endroits sombres, par exemple %s' % (len(noirs), noirs[0]))
    return pb


# -------------------------------------------------------------------- planches

def police(t):
    for f in ('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',):
        if os.path.exists(f):
            return ImageFont.truetype(f, t)
    return ImageFont.load_default()


def planche(plans, chemin, colonnes, ech, vues):
    """Une case par batiment, avec une ou plusieurs vues cote a cote."""
    cases = []
    for nom, p in plans:
        ims = [dessine(p, ech=ech, **dict(v, coupe=p.sol + v['coupe'] if 'coupe' in v else None)) for v in vues]
        w, h = sum(i.width for i in ims), max(i.height for i in ims)
        c = Image.new('RGB', (w, h), CIEL)
        x = 0
        for i in ims:
            c.paste(i, (x, h - i.height))
            x += i.width
        cases.append((nom, c))
    lignes = [cases[i:i + colonnes] for i in range(0, len(cases), colonnes)]
    W = max(sum(c.width + 24 for _, c in l) for l in lignes) + 24
    H = sum(max(c.height for _, c in l) + 62 for l in lignes) + 16
    im = Image.new('RGB', (W, H), CIEL)
    d = ImageDraw.Draw(im)
    y = 16
    for l in lignes:
        hl = max(c.height for _, c in l)
        libre = (W - sum(c.width for _, c in l)) // (len(l) + 1)
        x = libre
        for nom, c in l:
            im.paste(c, (x, y + hl - c.height))
            d.text((x + c.width // 2, y + hl + 8), nom, font=police(22), fill=(40, 45, 60), anchor='ma')
            x += c.width + libre
        y += hl + 62
    im.save(chemin)


def icone(p, chemin):
    """La vignette du batiment dans la vue du dessus (fond transparent)."""
    im = dessine(p, az=38, ech=12, herbe=0).convert('RGBA')
    a = np.array(im)
    vide = np.pad((a[..., :3] == CIEL).all(axis=2), 1, constant_values=True)
    # les pixels du contour sont melanges au ciel : on les enleve aussi, sinon ils font un lisere clair
    a[vide[1:-1, 1:-1] | vide[2:, 1:-1] | vide[:-2, 1:-1] | vide[1:-1, 2:] | vide[1:-1, :-2]] = 0
    im = Image.fromarray(a)
    im = im.crop(im.getbbox())
    k = 92 / max(im.size)
    im = im.resize((max(1, round(im.width * k)), max(1, round(im.height * k))), Image.LANCZOS)
    c = Image.new('RGBA', (96, 96))
    c.paste(im, ((96 - im.width) // 2, 94 - im.height))
    c.save(chemin)


def main():
    for d in ('data/lemopemodv2/structures/village', 'assets/lemopemodv2/textures/screens/village'):
        os.makedirs(os.path.join(RESSOURCES, d), exist_ok=True)
    sortie = sys.argv[1] if len(sys.argv) > 1 else '/mnt/project-files/village/niveau1/'
    choix = sys.argv[2:] or list(BATIMENTS)
    os.makedirs(sortie, exist_ok=True)
    plans, erreurs = [], 0
    for cle in choix:
        f, titre, terrain, besoins, lits = BATIMENTS[cle]
        p = f().raccords()
        pb = verifie(p, terrain, besoins, lits)
        erreurs += len(pb)
        print('%-15s %-14s %4d blocs  %s' % (cle, p.taille, len(p.b), ' ; '.join(pb) or 'ok'))
        p.ecrire(os.path.join(sortie, cle + '_1.nbt'))
        p.ecrire(os.path.join(RESSOURCES, 'data/lemopemodv2/structures/village', cle + '_1.nbt'))
        icone(p, os.path.join(RESSOURCES, 'assets/lemopemodv2/textures/screens/village', cle + '.png'))
        plans.append((titre, p))
    planche(plans, os.path.join(sortie, 'planche_dehors.png'), 4, 16, [{'az': 38}])
    planche(plans, os.path.join(sortie, 'planche_dedans.png'), 4, 18, [{'az': 38, 'el': 52, 'coupe': 3}])
    return erreurs


if __name__ == '__main__':
    sys.exit(1 if main() else 0)
