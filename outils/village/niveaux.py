"""Propositions de niveaux 3 (Bourg), 4 (Ville) et 5 (Royaume) : meme terrain que le niveau 1, de plus en plus haut et riche.

    python3 outils/village/niveaux.py [dossier] [batiment...]      (depuis la racine)

Seulement des plans a montrer (exterieurs et planchers, pas encore meubles) : rien n'est ecrit dans le mod tant que colfab77 n'a pas valide.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fabriquer import A, B, BATIMENTS, MOD, cheminee, fenetre, lanterne, pignon, planche, toit, tonneau  # noqa: E402
from niveau2 import bois, console, lucarne  # noqa: E402
from plan import DIRS, Plan  # noqa: E402

CHAUX = 'mushroom_stem'  # un enduit clair


def pose(p, x, y, z, bloc, **e):
    if p.dedans((x, y, z)):
        p.set(x, y, z, bloc, **e)


def mur(p, x, y, z, style):
    if style == 'pierre':
        p.set(x, y, z, 'stone_bricks' if (x * 3 + y * 5 + z * 7) % 5 < 2 else 'cobblestone')
    elif style == 'briques':
        k = (x * 5 + y * 3 + z * 11) % 13
        p.set(x, y, z, 'cracked_stone_bricks' if k == 0 else 'mossy_stone_bricks' if k == 5 and y < 6 else 'stone_bricks')
    elif style == 'chaux':
        p.set(x, y, z, CHAUX, **{f: True for f in ('up', 'down', 'north', 'south', 'east', 'west')})
    else:
        p.set(x, y, z, A + '_planks')


def travees(a, b):
    """Les poteaux entre deux coins, tous les 3 ou 4 blocs."""
    n = b - a
    pas = 4 if n % 4 == 0 else 3 if n % 3 == 0 else None
    if pas:
        return list(range(a + pas, b, pas))
    return [a + n // 2] if n % 2 == 0 else [a + n // 2, a + n // 2 + 1]


def niveau(p, x0, z0, x1, z1, y, h, style, fen=True):
    """Un etage plein : plancher, poteaux, murs, poutres en haut. Les fenetres sont percees a la fin."""
    px, pz = travees(x0, x1), travees(z0, z1)
    pil = 'briques' if style == 'briques' else None
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            bx, bz = x in (x0, x1), z in (z0, z1)
            if not bx and not bz:
                for k in range(1, h):
                    p.b.pop((x, y + k, z), None)
                p.set(x, y, z, A + '_planks')
                p.set(x, y + h, z, A + '_planks')
                continue
            coin = bx and bz
            poteau = coin or bx and z in pz or bz and x in px
            if y > p.sol:
                bois(p, x, y, z, 'y' if coin else 'x' if bz else 'z')
            else:
                p.set(x, y, z, 'cobblestone')
            for k in range(1, h):
                if poteau and not pil:
                    bois(p, x, y + k, z)
                elif pil and poteau:
                    p.set(x, y + k, z, 'polished_andesite')
                else:
                    mur(p, x, y + k, z, style)
            bois(p, x, y + h, z, 'y' if coin else 'x' if bz else 'z')
    if not fen:
        return
    for cote, vals, bords in (('north', px, (x0, x1)), ('south', px, (x0, x1)), ('west', pz, (z0, z1)), ('east', pz, (z0, z1))):
        l = [bords[0]] + vals + [bords[1]]
        for a, b in zip(l, l[1:]):
            if b - a < 2:
                continue
            for m in ([(a + b) // 2] if (b - a) % 2 == 0 else [a + (b - a) // 2, b - (b - a) // 2]):
                x, z = (m, z0 if cote == 'north' else z1) if cote in ('north', 'south') else (x0 if cote == 'west' else x1, m)
                p.fen.append((x, y + 2, z, cote, 2 if h >= 4 and style != 'pierre' or h >= 5 else 1))


def percer(p):
    """Une fenetre partout ou il y a du vide dehors et dedans."""
    for x, y, z, c, n in p.fen:
        d = DIRS[c]
        for k in range(n):
            q = (x, y + k, z)
            if q in p.b and (x + d[0], y + k, z + d[2]) not in p.b and (x - d[0], y + k, z - d[2]) not in p.b \
                    and 'log' not in p.nom_en(q) and 'door' not in p.nom_en(q):
                p.set(*q, 'glass_pane')


def pentes(n, raide=False):
    return tuple([1] * (1 if n < 6 else 2 if n < 8 else 3) + [2] * (n - (1 if n < 6 else 2 if n < 8 else 3))) if not raide else tuple([1] + [2] * (n - 1))


def corps(p, x0, z0, x1, z1, y, etages, axe='z', lucs=(), cotes=None, style='chaux', pas=None, fait=True):
    """Un volume : des etages (hauteur, mur, avancee devant) puis son toit a deux pentes et ses pignons. Rend (hauteur du toit, hauts)."""
    zz0, zz1, xx0, xx1 = z0, z1, x0, x1
    for h, s, av in etages:
        if av:
            if axe == 'z':
                zz0 -= av
                console(p, [x for x in {xx0, xx1, *travees(xx0, xx1)}], y - 1, zz0, 'south')
            else:
                zz0 -= av
                console(p, [x for x in {xx0, xx1, *travees(xx0, xx1)}], y - 1, zz0, 'south')
        niveau(p, xx0, zz0, xx1, zz1, y, h, s)
        y += h
    if not fait:
        return y, None
    if axe == 'z':
        a0, a1, l0, l1, t = xx0 - 1, xx1 + 1, zz0 - 1, zz1 + 1, (zz0, zz1)
    else:
        a0, a1, l0, l1, t = zz0 - 1, zz1 + 1, xx0 - 1, xx1 + 1, (xx0, xx1)
    lim = p.taille[2 if axe == 'z' else 0] - 1
    l0, l1 = max(0, l0), min(lim, l1)
    n = (a1 - a0) // 2
    h = toit(p, a0, a1, l0, l1, y, pas or pentes(n), axe=axe, cotes=cotes if cotes is not None else [k for k in travees(l0, l1)])
    for l in t:
        pignon(p, a0, a1, l, h, y + 1, axe=axe, bloc='CHAUX' if style == 'chaux' else 'stone_bricks' if style == 'briques' else None)
        c = {('z', 0): 'north', ('z', 1): 'south', ('x', 0): 'west', ('x', 1): 'east'}[(axe, t.index(l))]
        m = (a0 + a1) / 2
        pos = (lambda a: (a, l)) if axe == 'z' else (lambda a: (l, a))
        etage2 = y + 4
        for a in range(a0 + 1, a1):  # un entrait et un poincon
            x, z = pos(a)
            if h[min(a - a0, a1 - a, n) - 1] >= etage2 and p.nom_en((x, etage2, z)) not in ('air',) and 'stairs' not in p.nom_en((x, etage2, z)):
                bois(p, x, etage2, z, 'x' if axe == 'z' else 'z')
        for yy in range(y + 1, h[-1]):
            for a in {int(m), int(m + .5)}:
                x, z = pos(a)
                if yy in (y + 2, y + 3) or yy in (y + 6, y + 7) and n >= 5:
                    p.fen.append((x, yy, z, c, 1))
                elif (a1 - a0) % 2 == 0:
                    bois(p, x, yy, z)
        for a in (int(m) - 3, int(m + .5) + 3):
            if n >= 6:
                x, z = pos(a)
                p.fen.append((x, y + 2, z, c, 2))
    for cote, l in lucs:
        lucarne(p, h, a0, a1, cote, l, 2, axe)
    return y, h


def anneau(cx, cz, r, coins=True):
    """Un octogone (coins coupes) de rayon r : { (x, z): bord ? }."""
    k = {0: 0, 1: 1 if not coins else 2, 2: 3, 3: 4, 4: 6, 5: 7}.get(r, r + r // 2)
    dedans = lambda a, b: max(abs(a), abs(b)) <= r and abs(a) + abs(b) <= k
    s = {}
    for a in range(-r, r + 1):
        for b in range(-r, r + 1):
            if dedans(a, b):
                s[(cx + a, cz + b)] = not all(dedans(a + i, b + j) for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))
    return s


def tour(p, cx, cz, r, y0, y1, style, carree=False, bandes=5, fen=True):
    """Une tour (octogone ou carree) : murs, ceintures de poutres, planchers, meurtrieres."""
    s = {(cx + a, cz + b): max(abs(a), abs(b)) == r for a in range(-r, r + 1) for b in range(-r, r + 1)} if carree else anneau(cx, cz, r)
    for y in range(y0, y1 + 1):
        for (x, z), bord in s.items():
            ceinture = (y - y0) % bandes == 0 or y == y1
            st = style(y) if callable(style) else style
            if not bord:
                if ceinture:
                    p.set(x, y, z, A + '_planks')
                else:
                    p.b.pop((x, y, z), None)
            elif y == y0:
                p.set(x, y, z, 'cobblestone')
            elif ceinture and st != 'briques':
                bois(p, x, y, z, 'x' if abs(z - cz) >= abs(x - cx) else 'z')
            elif ceinture:
                p.set(x, y, z, 'chiseled_stone_bricks' if (x + z) % 2 == 0 else 'polished_andesite')
            elif carree and abs(x - cx) == r and abs(z - cz) == r and st != 'briques':
                bois(p, x, y, z)
            else:
                mur(p, x, y, z, st)
    if fen:
        for y in range(y0 + 2, y1 - 1, bandes):
            for c, d in DIRS.items():
                p.fen.append((cx + d[0] * r, y, cz + d[2] * r, c, 2))
    return s


def chapeau(p, cx, cz, r, y, montees, carre=False, bout=2, or_=False):
    """Toit pointu : octogone (ou carre) qui retrecit d'un bloc par rang."""
    for k, monte in enumerate(montees):
        q = r - k
        if q < 0:
            break
        s = {(cx + a, cz + b): max(abs(a), abs(b)) == q for a in range(-q, q + 1) for b in range(-q, q + 1)} if carre else anneau(cx, cz, q)
        for m in range(monte):
            for (x, z), bord in s.items():
                if not bord and not (k == 0 and m == 0):
                    continue
                if m < monte - 1 or q == 0 or not bord:
                    pose(p, x, y, z, B + '_planks')
                else:
                    a, b = x - cx, z - cz
                    f = ('east' if a < 0 else 'west') if abs(a) > abs(b) or abs(a) == abs(b) and carre else ('south' if b < 0 else 'north')
                    pose(p, x, y, z, B + '_stairs', facing=f)
            y += 1
    for i in range(bout):
        pose(p, cx, y + i, cz, 'gold_block' if or_ and i == 0 else A + '_fence')
    return y + bout


def drapeau(p, x, y, z, couleur, sens=1):
    for i in range(4):
        pose(p, x, y + i, z, A + '_fence')
    for i in range(1, 4):
        for k in (2, 3):
            if i < 3 or k == 3:
                pose(p, x + sens * i, y + k, z, couleur + '_wool')


def creneaux(p, s, y, bloc='stone_bricks'):
    """Un chemin de ronde : le bord s, un creneau sur deux."""
    for (x, z), bord in s.items():
        if bord:
            pose(p, x, y, z, bloc)
            if (x + z) % 2 == 0:
                pose(p, x, y + 1, z, bloc)
        else:
            pose(p, x, y - 1, z, A + '_planks')


def corbeaux(p, cx, cz, r, y, bloc='stone_brick_stairs'):
    """Des escaliers a l'envers qui portent une couronne de rayon r (carree)."""
    for a in range(-r, r + 1):
        for x, z, f in ((cx + a, cz - r, 'south'), (cx + a, cz + r, 'north'), (cx - r, cz + a, 'east'), (cx + r, cz + a, 'west')):
            pose(p, x, y, z, bloc, facing=f, half='top')


def entree(p, x, z, y, double=False, haut=2, porche=True):
    """La porte, face au nord, avec un petit porche."""
    xs = (x, x + 1) if double else (x,)
    for i, a in enumerate(xs):
        p.porte(a, y + 1, z, B, 'south', 'right' if i else 'left')
        p.set(a, y, z, 'cobblestone')
        pose(p, a, y, z - 1, 'stone_bricks')
        p.set(a, y + 3, z, 'polished_andesite')
        for k in (1, 2, 3):
            if (a, y + k, z - 1) in p.b and k < 3:
                p.b.pop((a, y + k, z - 1))
    if porche and z > 0:
        for a in (xs[0] - 1, xs[-1] + 1):
            if (a, y + 2, z - 1) not in p.b:
                lanterne(p, a, y + 3, z - 1) if (a, y + 4, z - 1) in p.b else pose(p, a, y + 3, z - 1, B + '_stairs', facing='south')
        for a in xs:
            if (a, y + 4, z - 1) not in p.b and (a, y + 3, z - 1) not in p.b:
                pose(p, a, y + 3, z - 1, B + '_slab', type='top')


def plan(nom, n, haut):
    t = BATIMENTS[nom][2]
    p = Plan(nom, (t[0], haut, t[1]), sol={'mineur': 1, 'pecheur': 3}.get(nom, 0))
    p.fen, p.n = [], n
    return p


# -------------------------------------------------------------------- les batiments : n = 3, 4 ou 5

def maison_a(n):
    p = plan('maison_a', n, 40)
    if n == 3:
        y, h = corps(p, 1, 2, 7, 9, 0, [(4, 'pierre', 0), (4, 'chaux', 1)], lucs=[(-1, 5)])
        corps(p, 7, 4, 9, 8, 0, [(4, 'pierre', 0)], 'x', pas=(1, 1, 1))
        cheminee(p, 8, 6, 0, 17)
        entree(p, 4, 2, 0)
    elif n == 4:
        corps(p, 1, 3, 9, 9, 0, [(5, 'briques', 0), (4, 'chaux', 1), (4, 'chaux', 1)], lucs=[(-1, 5), (1, 5)])
        cheminee(p, 10, 8, 0, 23)
        cheminee(p, 0, 8, 0, 23)
        entree(p, 5, 3, 0)
    else:
        corps(p, 1, 3, 7, 9, 0, [(5, 'briques', 0), (5, 'briques', 1), (4, 'chaux', 1)], lucs=[(-1, 6)])
        tour(p, 8, 7, 2, 0, 24, lambda y: 'briques' if y < 15 else 'chaux')
        chapeau(p, 8, 7, 2, 25, (2, 3, 3), or_=True)
        for x in (2, 6):
            pose(p, x, 9, 1, 'stone_brick_wall', up=True, north='none', south='none', east='none', west='none', waterlogged=False)
        cheminee(p, 0, 7, 0, 22)
        entree(p, 4, 3, 0)
    return p


def maison_b(n):
    p = plan('maison_b', n, 40)
    if n == 3:
        corps(p, 1, 3, 9, 9, 0, [(4, 'pierre', 0), (4, 'chaux', 1)], 'x', lucs=[(-1, 3), (-1, 7)])
        cheminee(p, 10, 6, 0, 17)
        entree(p, 5, 3, 0)
    elif n == 4:
        corps(p, 1, 4, 9, 9, 0, [(5, 'briques', 0), (4, 'chaux', 0), (4, 'chaux', 0)], 'x')
        corps(p, 3, 2, 7, 6, 0, [(5, 'briques', 0), (4, 'chaux', 1), (4, 'chaux', 0)], 'z')
        cheminee(p, 10, 7, 0, 21)
        cheminee(p, 0, 7, 0, 21)
        entree(p, 5, 2, 0)
    else:
        corps(p, 1, 3, 9, 9, 0, [(5, 'briques', 0), (5, 'chaux', 0), (4, 'chaux', 0)], 'x', lucs=[(-1, 5)])
        for x in (2, 8):
            tour(p, x, 3, 2, 0, 20, lambda y: 'briques' if y < 10 else 'chaux')
            chapeau(p, x, 3, 2, 21, (2, 3, 2), or_=True)
        for x in (4, 5, 6):  # le balcon entre les deux tours
            p.set(x, 5, 2, 'stone_brick_stairs', facing='south', half='top')
            p.set(x, 6, 2, A + '_fence')
        cheminee(p, 5, 10, 0, 23)
        entree(p, 5, 3, 0)
    return p


def hotel_de_ville(n):
    p = plan('hotel_de_ville', n, 80)
    bas = 'pierre' if n == 3 else 'briques'
    et = [(5, bas, 0), (5, 'chaux', 0)] if n == 3 else [(6, bas, 0), (5, 'chaux', 0)] if n == 4 else [(6, bas, 0), (5, bas, 0), (5, 'chaux', 0)]
    ha = sum(e[0] for e in et)
    # les ailes en travers, puis la grande nef
    corps(p, 1, 11, 23, 19, 0, et if n < 5 else et[:2], 'x', lucs=[(c, l) for c in (-1, 1) for l in ((3, 21) if n < 5 else (4, 20))])
    corps(p, 6, 5, 18, 23, 0, et, 'z', lucs=[(c, l) for c in (-1, 1) for l in (9, 21)])
    # le bloc de la cite, a la place de toujours
    for y in range(1, 4):
        p.b.pop((12, y, 17), None)
    p.set(12, 1, 17, MOD + 'hotel_de_ville')
    # le beffroi
    r = 2 if n == 3 else 3
    h = {3: 28, 4: 35, 5: 44}[n]
    cz = r + 1
    tour(p, 12, cz, r, 0, h, lambda y: bas if y < h * .45 or n == 5 and y > h * .8 else 'chaux', carree=True, bandes=6 if n == 3 else 7)
    for x in range(11, 14):  # l'horloge
        for y in range(h - 9, h - 6):
            p.set(x, y, 1, 'polished_andesite')
    p.set(12, h - 8, 1, 'gold_block')
    p.fen = [f for f in p.fen if not (f[2] == 1 and abs(f[0] - 12) <= 1 and h - 11 <= f[1] <= h - 5)]
    corbeaux(p, 12, cz, r + 1, h, 'stone_brick_stairs')
    # la chambre des cloches
    for y in range(h + 1, h + 5):
        for a in (-r, r):
            for b in (-r, r):
                p.set(12 + a, y, cz + b, A + '_log', axis='y') if n < 5 else p.set(12 + a, y, cz + b, 'stone_bricks')
    for a in range(-r - 1, r + 2):
        for b in range(-r - 1, r + 2):
            if max(abs(a), abs(b)) == r + 1:
                pose(p, 12 + a, h + 1, cz + b, A + '_fence' if n < 4 else 'stone_brick_wall', **({} if n < 4 else dict(up=(a + b) % 2 == 0, north='low', south='low', east='low', west='low', waterlogged=False)))
    p.set(12, h + 4, cz, 'bell', attachment='ceiling', facing='north', powered=False)
    for a in (-1, 1):
        lanterne(p, 12 + a, h + 4, cz)
    fin = chapeau(p, 12, cz, r + 1, h + 5, {3: (1, 2, 3, 3), 4: (1, 2, 3, 3, 3), 5: (1, 3, 3, 4, 4)}[n], carre=True, or_=n > 3)
    if n == 5:
        drapeau(p, 12, fin, cz, 'blue')
        # quatre clochetons aux coins du beffroi
        for a in (-r - 1, r + 1):
            for b in (-r - 1, r + 1):
                if p.dedans((12 + a, 0, cz + b)):
                    for y in range(h + 1, h + 7):
                        p.set(12 + a, y, cz + b, 'stone_bricks')
                    p.set(12 + a, h + 7, cz + b, B + '_planks')
                    p.set(12 + a, h + 8, cz + b, A + '_fence')
    if n >= 4:
        coins = [(2, 11), (22, 11), (2, 19), (22, 19)] if n == 4 else [(2, 10), (22, 10), (2, 20), (22, 20)]
        ht = 18 if n == 4 else 26
        for x, z in coins:
            tour(p, x, z, 2, 0, ht, lambda y: 'briques' if y < 12 or n == 5 else 'chaux')
            f = chapeau(p, x, z, 2, ht + 1, (2, 3, 3), or_=n == 5)
            if n == 5:
                drapeau(p, x, f, z, 'blue', 1 if x < 12 else -1) if z < 12 else None
    if n == 5:  # la fleche au milieu du toit
        yt = max(q[1] for q in p.b if q[0] == 12 and q[2] == 14)
        tour(p, 12, 14, 1, yt - 2, yt + 5, 'chaux', bandes=7, fen=False)
        chapeau(p, 12, 14, 2, yt + 6, (1, 2, 3), or_=True)
        for x in (7, 17):  # le parvis
            for z in (1, 3):
                for y in (1, 2, 3):
                    p.set(x, y, z, 'stone_brick_wall', up=True, north='none', south='none', east='none', west='none', waterlogged=False)
                p.set(x, 4, z, 'lantern', hanging=False, waterlogged=False)
    p.boite(9, 0, 0, 15, 0, 1, 'stone_bricks')
    p.vide(11, 1, 1, 13, 3, 1)
    p.porte(11, 1, 1, B, 'south')
    p.porte(13, 1, 1, B, 'south', 'right')
    for y in (1, 2, 3):
        bois(p, 12, y, 1)
        for x in (11, 13):
            if y == 3:
                p.set(x, y, 1, 'polished_andesite')
    return p


def builder(n):
    p = plan('builder', n, 48)
    bas = 'pierre' if n == 3 else 'briques'
    p.boite(0, 0, 0, 12, 0, 4, 'cobblestone')
    if n == 3:
        corps(p, 1, 5, 11, 11, 0, [(4, bas, 0), (4, 'chaux', 1)], 'x', lucs=[(-1, 6)])
    elif n == 4:
        corps(p, 1, 5, 9, 11, 0, [(5, bas, 0), (4, 'chaux', 1), (4, 'chaux', 0)], 'x', lucs=[(-1, 4)])
        tour(p, 10, 6, 2, 0, 20, lambda y: bas if y < 10 else 'chaux')
        chapeau(p, 10, 6, 2, 21, (2, 3, 2))
    else:
        corps(p, 1, 5, 9, 11, 0, [(5, bas, 0), (5, bas, 0), (4, 'chaux', 0)], 'x')
        tour(p, 9, 7, 3, 0, 25, 'briques')
        corbeaux(p, 9, 7, 3, 25)
        y = 26  # l'observatoire de l'architecte : une coupole de verre et de poutres
        for r in (3, 3, 2, 1):
            for (x, z), bord in anneau(9, 7, r).items():
                if bord or r == 1:
                    pose(p, x, y, z, B + '_planks' if x == 9 or z == 7 or r == 1 else 'light_blue_stained_glass')
            y += 1
        for i in range(3):
            pose(p, 9, y + i, 7, 'gold_block' if i == 0 else A + '_fence')
    # l'atelier ouvert
    p.vide(3, 1, 5, 6, 3, 5)
    for x, f in ((3, 'west'), (6, 'east')):
        p.set(x, 3, 5, A + '_stairs', facing=f, half='top')
    p.fen = [f for f in p.fen if not (f[2] == 5 and f[1] < 4 and 2 <= f[0] <= 7)]
    # la grue : de plus en plus haute, avec sa roue a marcher
    gx, gh, bras = 3, {3: 16, 4: 21, 5: 27}[n], {3: 7, 4: 8, 5: 9}[n]
    for y in range(1, gh + 1):
        for z in ((1,) if n == 3 else (1, 2)):
            bois(p, gx, y, z)
            if n > 3:
                bois(p, gx - 1, y, z) if y % 4 == 0 else p.set(gx - 1, y, z, A + '_fence')
    for a in range(-3, bras):
        if p.dedans((gx + a, 0, 1)):
            bois(p, gx + a, gh + 1, 1, 'x')
            if n > 3:
                bois(p, gx + a, gh + 1, 2, 'x')
    for i in range(1, 4):
        p.set(gx + i, gh + 1 - i if i < 3 else gh, 1, A + '_stairs', facing='west', half='top') if i < 3 else None
    p.set(gx, gh + 2, 1, A + '_planks')
    p.set(gx, gh + 3, 1, B + '_slab')
    p.boite(0, gh - 1, 1, 0, gh, 1, 'stone_bricks')
    bout = gx + bras - 1
    for y in range(gh - 5, gh + 1):
        p.set(bout, y, 1, 'chain', axis='y')
    p.set(bout, gh - 6, 1, 'stone_bricks')
    if n > 3:
        for a in range(-2, 3):  # la roue a marcher
            for b in range(-2, 3):
                if abs(a) + abs(b) == 2 or abs(a) + abs(b) == 3:
                    pose(p, 1, 4 + a, 2 + b, B + '_planks')
        bois(p, 1, 4, 2, 'x')
    for x, y, z in ((9, 1, 1), (9, 1, 2), (10, 1, 1), (10, 1, 2), (10, 2, 1), (9, 2, 2), (11, 1, 1)):
        p.set(x, y, z, 'stone_bricks')
    for x in (6, 7):
        p.set(x, 1, 1, B + '_log', axis='x')
    p.set(11, 2, 1, 'lantern', hanging=False, waterlogged=False)
    if n == 5:
        drapeau(p, gx, gh + 4, 1, 'orange')
    return p


def entrepot(n):
    p = plan('entrepot', n, 50)
    bas = 'pierre' if n == 3 else 'briques'
    et = {3: [(6, bas, 0), (5, 'planches', 0)], 4: [(6, bas, 0), (5, 'chaux', 0)], 5: [(6, bas, 0), (6, bas, 0), (5, 'chaux', 0)]}[n]
    y, h = corps(p, 2, 2, 14, 15, 0, et, lucs=[(c, l) for c in (-1, 1) for l in (5, 12)], style='planches' if n == 3 else 'chaux')
    if n == 3:
        for x0 in (0, 15):  # les appentis de chaque cote
            for z in range(3, 15):
                p.set(x0 if x0 == 0 else 16, 4, z, B + '_stairs', facing='east' if x0 == 0 else 'west')
                p.set(1 if x0 == 0 else 15, 5, z, B + '_stairs', facing='east' if x0 == 0 else 'west')
                if z % 4 == 3:
                    for k in (1, 2, 3):
                        bois(p, x0 if x0 == 0 else 16, k, z)
                elif z % 4 != 1:
                    tonneau(p, 1 if x0 == 0 else 15, 1, z)
    else:
        tours = [(2, 2), (14, 2)] + ([(2, 14), (14, 14)] if n == 5 else [])
        ht = 15 if n == 4 else 23
        for x, z in tours:
            tour(p, x, z, 2, 0, ht, 'briques')
            f = chapeau(p, x, z, 2, ht + 1, (2, 2, 3) if n == 4 else (2, 3, 3), or_=n == 5)
            if n == 5 and z == 2:
                drapeau(p, x, f, z, 'yellow', 1 if x < 8 else -1)
    if n == 5:
        yt = h[-1]
        tour(p, 8, 9, 2, yt - 2, yt + 5, 'chaux', bandes=7)
        chapeau(p, 8, 9, 3, yt + 6, (1, 2, 2, 3), or_=True)
    # la grande porte et le palan
    p.vide(6, 1, 2, 10, 4, 2)
    p.fen = [f for f in p.fen if not (f[2] == 2 and 5 <= f[0] <= 11 and (f[1] < 6 or 6 < f[1] < 10 and f[0] == 8))]
    for x, f in ((6, 'west'), (10, 'east')):
        p.set(x, 4, 2, A + '_stairs', facing=f, half='top')
    p.boite(5, 0, 0, 11, 0, 2, 'stone_bricks')
    yb = y + 2
    for z in (0, 1):
        bois(p, 8, yb, z, 'z')
    for k in range(1, 5):
        p.set(8, yb - k, 0, 'chain', axis='y')
    p.set(8, yb - 5, 0, 'barrel', facing='up', open=False)
    p.vide(8, y - 4, 2, 8, y - 3, 2)
    for x in (5, 11):
        for k in (1, 2, 3):
            p.set(x, k, 1, 'stone_brick_wall', up=True, north='none', south='none', east='none', west='none', waterlogged=False) if (x, k, 1) not in p.b else None
        p.set(x, 4, 1, 'lantern', hanging=False, waterlogged=False) if (x, 4, 1) not in p.b else None
    return p


def feuillage(p, cx, cy, cz, r, ry):
    for x in range(cx - r, cx + r + 1):
        for z in range(cz - r, cz + r + 1):
            for y in range(cy - ry, cy + ry + 1):
                d = ((x - cx) / (r + .4)) ** 2 + ((z - cz) / (r + .4)) ** 2 + ((y - cy) / (ry + .4)) ** 2
                if d <= 1 - ((x * 7 + y * 13 + z * 5) % 11) * .02 and (x, y, z) not in p.b and p.dedans((x, y, z)):
                    p.set(x, y, z, 'oak_leaves', distance=1, persistent=True)


def bucheron(n):
    p = plan('bucheron', n, 46)
    if n < 5:
        bas = 'pierre' if n == 3 else 'briques'
        et = [(4, bas, 0), (4, 'planches', 1)] if n == 3 else [(5, bas, 0), (4, 'planches', 1), (4, 'planches', 0)]
        y, h = corps(p, 5, 3, 11, 10, 0, et, style='planches', lucs=[(1, 7)])
        entree(p, 8, 3, 0)
        cheminee(p, 12, 6, 0, y + 8)
        # la scierie, a cote
        ys = 5 if n == 3 else 7
        for z in (1, 6, 11):
            for k in range(1, ys):
                bois(p, 0, k, z)
        for z in range(0, 13):
            b = A if z in (0, 6, 12) else B
            for i in range(5):
                p.set(i, ys + i // 1 if n == 4 else ys + i // 2, z, b + ('_stairs' if n == 4 or i % 2 else '_slab'), **({'facing': 'east'} if n == 4 or i % 2 else {}))
            if n == 4 and z < 12:
                p.set(0, ys - 1, z, A + '_log', axis='z')
        # la grande scie ronde
        r = 2 if n == 3 else 3
        for a in range(-r, r + 1):
            for b in range(-r, r + 1):
                d = (a * a + b * b) ** .5
                if d <= r + .3 and 1 + r + b < ys + 1:
                    p.set(2, max(1, 1 + r + b - 1), 6 + a, 'stone_bricks' if d < 1.2 else 'polished_andesite' if d < r - .4 else 'smooth_stone')
        for z in range(1, 12):
            if p.nom_en((2, 1, z)) == 'air':
                p.set(2, 1, z, B + '_slab')
        for z in range(9, 12):
            for k in (1, 2):
                p.set(4, k, z, B + '_log', axis='z')
                p.set(3, k, z, A + '_log', axis='z') if k == 1 else None
        return p
    # niveau 5 : la maison enroulee autour d'un arbre geant
    corps(p, 4, 3, 11, 9, 0, [(5, 'briques', 0), (5, 'planches', 1)], style='planches', lucs=[(1, 6)])
    for y in range(0, 33):
        r = 3 if y < 3 else 2
        cx, cz = 3 + (1 if y > 16 else 0), 8 - (1 if y > 22 else 0)
        for (x, z), bord in anneau(cx, cz, r).items():
            if p.dedans((x, y, z)):
                p.set(x, y, z, 'oak_wood', axis='y')
    for dx, dz, y in ((1, 0, 22), (-1, 0, 25), (0, 1, 24), (0, -1, 27), (1, -1, 29)):
        for i in range(2, 6):
            if p.dedans((4 + dx * i, y + i // 2, 7 + dz * i)):
                p.set(4 + dx * i, y + i // 2, 7 + dz * i, 'oak_wood', axis='x' if dx else 'z')
    # la cabane dans l'arbre
    for x in range(0, 10):
        for z in range(3, 13):
            if (x, 17, z) not in p.b:
                p.set(x, 17, z, A + '_planks')
            if (x in (0, 9) or z in (3, 12)) and (x, 18, z) not in p.b:
                p.set(x, 18, z, A + '_fence')
    corps(p, 5, 5, 8, 9, 17, [(4, 'planches', 0)], 'x', style='planches')
    feuillage(p, 5, 33, 7, 6, 6)
    feuillage(p, 9, 29, 8, 3, 3)
    feuillage(p, 3, 28, 10, 3, 3)
    entree(p, 8, 3, 0)
    for z in (1, 2):
        for k in range(1, 4 - z + 1):
            p.set(2 + z, k, z, B + '_log', axis='x')
    p.boite(0, 1, 0, 2, 2, 1, A + '_log', axis='x')
    p.set(1, 3, 0, 'lantern', hanging=False, waterlogged=False)
    for x in (2, 8):
        p.set(x, 16, 4, 'lantern', hanging=True, waterlogged=False)
    return p


def fermier(n):
    p = plan('fermier', n, 48)
    bas = 'pierre' if n == 3 else 'briques'
    # la grange derriere, le moulin devant
    corps(p, 1, 7, 11, 11, 0, [(4, bas, 0)] if n == 3 else [(5, bas, 0), (4, 'chaux', 0)], 'x', lucs=[] if n == 3 else [(1, 3), (1, 9)])
    r, ht = {3: (2, 15), 4: (3, 20), 5: (3, 27)}[n]
    cz = r + 2
    tour(p, 6, cz, r, 0, ht, lambda y: bas if y < ht * .4 else 'chaux', bandes=5)
    fin = chapeau(p, 6, cz, r + (n > 3), ht + 1, {3: (2, 2, 2), 4: (1, 2, 2, 2, 1), 5: (1, 2, 3, 3, 2)}[n], or_=n == 5)
    p.fen = [f for f in p.fen if not (f[2] == 2 and f[1] > ht - 7)]
    # les ailes du moulin
    ya, l = ht - 2, {3: 5, 4: 6, 5: 6}[n]
    bois(p, 6, ya, 1, 'z')
    bois(p, 6, ya, 0, 'z')
    for i in range(1, l + 1):
        for dx, dy in ((1, 0), (0, 1), (-1, 0), (0, -1)):
            x, y = 6 + dx * i, ya + dy * i
            p.set(x, y, 0, A + '_log', axis='x' if dx else 'y') if i < 2 else p.set(x, y, 0, A + '_fence')
            if i >= 2:
                for k in ((1,) if n == 3 else (1, 2)):
                    X, Y = x - dy * k, y + dx * k
                    pose(p, X, Y, 0, 'white_wool' if n < 5 or i % 3 else 'yellow_wool')
    entree(p, 6, 2, 0, porche=False)
    if n >= 4:  # la galerie autour du moulin
        for a in range(-r - 1, r + 2):
            for b in range(-r - 1, r + 2):
                q = (6 + a, 9, cz + b)
                if max(abs(a), abs(b)) == r + 1 and abs(a) + abs(b) < 2 * r + 1 and q not in p.b and q[2] > 1:
                    p.set(*q, A + '_planks')
                    p.set(q[0], 10, q[2], A + '_fence') if (q[0], 10, q[2]) not in p.b else None
    for x0 in (0, 10):  # les champs devant
        for x in range(x0, x0 + 3):
            for z in range(1, 6):
                if (x, 0, z) not in p.b:
                    p.set(x, 0, z, 'farmland', moisture=7)
                    p.set(x, 1, z, 'wheat', age=7)
    if n == 5:  # les serres a la place des champs, et le silo
        for x0 in (0, 10):
            for x in range(x0, x0 + 3):
                for z in range(0, 7):
                    if (x, 1, z) in p.b and p.nom_en((x, 1, z)) != 'wheat':
                        continue
                    bord = x in (x0, x0 + 2) or z in (0, 6)
                    for y in range(1, 4):
                        if bord and (x, y, z) not in p.b or bord and p.nom_en((x, y, z)) == 'wheat':
                            p.set(x, y, z, 'stone_bricks' if y == 1 else 'glass')
                    pose(p, x, 4, z, 'glass') if (x, 4, z) not in p.b else None
        drapeau(p, 6, fin, cz, 'green')
    else:
        for x, z in ((2, 6), (10, 6)):
            if (x, 1, z) not in p.b:
                p.set(x, 1, z, 'hay_block', axis='y')
    return p


def eleveur(n):
    p = plan('eleveur', n, 44)
    bas = 'pierre' if n == 3 else 'briques'
    et = {3: [(5, bas, 0), (3, 'planches', 0)], 4: [(5, bas, 0), (4, 'planches', 1)], 5: [(6, bas, 0), (5, 'chaux', 1)]}[n]
    y, h = corps(p, 1, 5, 11 if n == 3 else 9, 11, 0, et, 'z' if n == 3 else 'x', style='planches' if n < 5 else 'chaux', lucs=[(-1, 5)] if n > 3 else [(1, 8), (-1, 8)])
    # le portail des betes
    c = 6 if n == 3 else 5
    p.vide(c - 1, 1, 5, c + 1, 3, 5)
    p.fen = [f for f in p.fen if not (f[2] == 5 and f[1] < 5 and abs(f[0] - c) < 3)]
    for x, f in ((c - 1, 'west'), (c + 1, 'east')):
        p.set(x, 3, 5, A + '_stairs', facing=f, half='top')
    if n >= 4:  # le pigeonnier
        ht = 17 if n == 4 else 24
        tour(p, 10, 6, 2, 0, ht, lambda y: bas if y < 9 else 'planches' if n == 4 else 'chaux')
        for y in range(11, ht - 1, 2):
            for x, z in ((10, 4), (12, 6)):
                p.fen = [f for f in p.fen if (f[0], f[2]) != (x, z) or f[1] < 10]
                p.set(x, y, z, 'black_concrete')
                d = (0, -1) if z == 4 else (1, 0)
                pose(p, x + d[0], y - 1, z + d[1], A + '_slab', type='top')
        f = chapeau(p, 10, 6, 2, ht + 1, (2, 2, 2) if n == 4 else (2, 3, 3), or_=n == 5)
        if n == 5:
            drapeau(p, 10, f, 6, 'red', -1)
            tour(p, 1, 6, 1, 0, 17, 'briques', bandes=6, fen=False)
            chapeau(p, 1, 6, 1, 18, (2, 3), or_=True)
    # l'enclos devant
    for x in range(0, 13):
        for z in (0, 4):
            if z == 0 or x in (0, 12):
                pose(p, x, 1, z, A + '_fence') if (x, 1, z) not in p.b else None
    for z in range(0, 5):
        for x in (0, 12):
            pose(p, x, 1, z, A + '_fence') if (x, 1, z) not in p.b else None
    for x in (0, 12):
        for k in (1, 2):
            p.set(x, k, 0, A + '_log', axis='y')
        p.set(x, 3, 0, 'lantern', hanging=False, waterlogged=False)
    for x in (c - 1, c, c + 1):
        p.b.pop((x, 1, 0), None)
    p.set(2, 1, 2, 'hay_block', axis='y')
    p.set(2, 1, 3, 'hay_block', axis='x')
    p.set(2, 2, 3, 'hay_block', axis='y')
    p.set(9, 1, 2, 'cauldron', level=3)
    for x, z, col in ((3, 1, 'white'), (8, 3, 'brown')):  # la laine qui seche
        p.set(x, 1, z, col + '_wool')
    return p


def mineur(n):
    s = 1
    p = plan('mineur', n, 50)
    bas = 'pierre' if n == 3 else 'briques'
    for x in range(0, 13):
        for z in range(0, 13):
            p.set(x, s, z, 'stone_bricks' if (x + z) % 4 == 0 else 'cobblestone')
    corps(p, 1, 2, 11, 11, s, {3: [(5, bas, 0)], 4: [(6, bas, 0)], 5: [(6, bas, 0), (5, bas, 0)]}[n], 'z', style=bas if n > 3 else 'planches', pas=(1, 1, 1, 2, 2, 1))
    haut = {3: 24, 4: 28, 5: 35}[n]
    p.fen = [f for f in p.fen if not (f[2] == 2 and 4 <= f[0] <= 8 and f[1] < 6)]
    if n < 5:  # le chevalement en charpente
        for y in range(s + 1, haut + 1):
            for x in range(4, 9):
                for z in range(4, 9):
                    coin = x in (4, 8) and z in (4, 8)
                    if coin:
                        bois(p, x, y, z)
                    elif 4 < x < 8 and 4 < z < 8:
                        p.b.pop((x, y, z), None)
                    elif y > 12 and (y - 13) % 4 == 0:
                        bois(p, x, y, z, 'x' if z in (4, 8) else 'z')
                    elif y > 12 and (x, y, z) in p.b:
                        p.b.pop((x, y, z))
        for y in range(13, haut, 4):  # les croix
            for i in range(1, 4):
                for (x, z) in ((4 + i, 4), (4 + i, 8), (4, 4 + i), (8, 4 + i)):
                    if y + i < haut:
                        p.set(x, y + i, z, A + '_fence')
    else:  # la tour de forge
        tour(p, 6, 6, 3, s, haut, 'briques', bandes=7)
        for y in range(s + 1, haut):
            for x in range(5, 8):
                for z in range(5, 8):
                    p.b.pop((x, y, z), None)
        corbeaux(p, 6, 6, 4, haut)
        creneaux(p, {(6 + a, 6 + b): max(abs(a), abs(b)) == 4 for a in range(-4, 5) for b in range(-4, 5)}, haut + 1)
        p.vide(5, haut, 5, 7, haut, 7)
        p.vide(5, haut + 1, 5, 7, haut + 1, 7)
    # la roue, tout en haut
    yr, r = haut + (3 if n < 5 else 6), {3: 2, 4: 3, 5: 3}[n]
    for x in (4, 8):
        for y in range(haut, yr + 1):
            bois(p, x, y, 6)
    for a in range(-r, r + 1):
        for b in range(-r, r + 1):
            d = (a * a + b * b) ** .5
            if r - .6 < d < r + .5:
                p.set(6, yr + b, 6 + a, B + '_planks' if n < 5 else 'gold_block' if (a, b) in ((0, r), (0, -r), (r, 0), (-r, 0)) else 'polished_blackstone')
            elif (a == 0) != (b == 0):
                p.set(6, yr + b, 6 + a, A + '_fence')
    for x in (4, 5, 6, 7, 8):
        bois(p, x, yr, 6, 'x')
    for y in range(6, haut - r):
        if (6, y, 6) not in p.b:
            p.set(6, y, 6, 'chain', axis='y')
    # les hauts fourneaux
    for x, z, hc in {3: [(11, 10, 16)], 4: [(11, 10, 20), (1, 10, 20)], 5: [(11, 10, 27), (1, 10, 27), (11, 3, 22), (1, 3, 22)]}[n]:
        for a in (-1, 0, 1):
            for b in (-1, 0, 1):
                for y in range(s, hc + 1):
                    if abs(a) + abs(b) == 2 and y > hc - 6 or not p.dedans((x + a, y, z + b)):
                        continue
                    if a == b == 0 and y > s + 1:
                        p.b.pop((x, y, z), None)
                        continue
                    p.set(x + a, y, z + b, 'bricks' if (y // 5) % 2 == 0 else 'stone_bricks')
        for a, b, f in ((1, 0, 'west'), (-1, 0, 'east'), (0, 1, 'north'), (0, -1, 'south')):
            pose(p, x + a, hc + 1, z + b, 'stone_brick_stairs', facing=f)
        p.set(x, hc, z, 'campfire', facing='north', lit=True, signal_fire=True, waterlogged=False)
        for y in (s + 2, s + 3):
            for a, b in ((0, -1), (0, 1), (-1, 0), (1, 0)):
                if p.dedans((x + a, y, z + b)) and p.dedans((x + 2 * a, y, z + 2 * b)) is False:
                    p.set(x + a, y, z + b, 'magma_block')
    # l'entree etayee et les rails
    p.vide(5, s + 1, 2, 7, s + 3, 4)
    for x in (4, 8):
        for y in range(s + 1, s + 4):
            bois(p, x, y, 1)
    for x in range(3, 10):
        bois(p, x, s + 4, 1, 'x')
    for z in range(0, 5):
        p.set(6, s + 1, z, 'rail', shape='north_south')
    lanterne(p, 5, s + 3, 1)
    lanterne(p, 7, s + 3, 1)
    p.boite(5, 0, 5, 7, 1, 7, 'air')  # le puits, a la place de toujours
    for q in ((9, s + 1, 0), (10, s + 1, 0), (10, s + 2, 0), (11, s + 1, 0)):
        p.set(*q, 'coal_ore' if q[0] == 10 else 'iron_ore' if q[0] == 9 else 'cobblestone')
    p.b = {q: v for q, v in p.b.items()}
    return p


def pecheur(n):
    s = 3
    p = plan('pecheur', n, 50)
    p.eau = lambda x, z: z >= 3
    bas = 'pierre' if n == 3 else 'briques'
    p.boite(0, s, 0, 10, s, 11, B + '_planks')
    for x in (0, 5, 10):
        for z in (3, 7, 11):
            p.boite(x, 0, z, x, s, z, A + '_log', axis='y')
    et = {3: [(4, bas, 0), (4, 'chaux', 0)], 4: [(5, bas, 0), (4, 'chaux', 0)], 5: [(5, bas, 0), (4, 'chaux', 0), (4, 'chaux', 0)]}[n]
    y, h = corps(p, 1, 1, 7, 8, s, et, 'z', lucs=[(-1, 5)] if n < 5 else [(-1, 5), (1, 5)])
    entree(p, 4, 1, s)
    cheminee(p, 8, 3, s, y + 7)
    # le phare
    r, ht = {3: (1, 11), 4: (2, 19), 5: (2, 29)}[n]
    cx, cz = (8, 13) if n > 3 else (9, 13)
    if n == 3:  # une simple vigie
        for x in (7, 10):
            for z in (12, 15):
                p.boite(x, 0, z, x, s + ht, z, A + '_log', axis='y')
        for x in range(7, 11):
            for z in range(12, 16):
                p.set(x, s, z, B + '_planks')
                p.set(x, s + ht - 3, z, B + '_planks')
                if (x in (7, 10) or z in (12, 15)) and (x, s + ht - 2, z) not in p.b:
                    p.set(x, s + ht - 2, z, A + '_fence')
        for k in range(1, ht - 2):
            p.set(8, s + k, 14, 'ladder', facing='north', waterlogged=False)
        toit(p, 6, 10, 11, 16, s + ht + 1, (1, 1), cotes=())
        lanterne(p, 9, s + ht - 1, 13) if (9, s + ht, 13) in p.b else p.set(9, s + ht - 2, 13, 'lantern', hanging=False, waterlogged=False)
    else:
        for x in range(cx - 2, cx + 3):
            for z in range(cz - 2, cz + 4):
                if p.dedans((x, 0, z)):
                    p.boite(x, 0, z, x, s, z, 'stone_bricks')
        q = (lambda y: 'briques' if y < s + 6 else 'chaux')
        tour(p, cx, cz, r, s, s + ht, q, bandes=5)
        for y in range(s + 6, s + ht):  # les bandes rouges
            if ((y - s) // 5) % 2 == 0 and (y - s) % 5:
                for (x, z), bord in anneau(cx, cz, r).items():
                    if bord and p.nom_en((x, y, z)) == CHAUX:
                        p.set(x, y, z, 'red_terracotta')
        yl = s + ht + 1  # la lanterne
        for a in range(-3, 4):
            for b in range(-3, 4):
                if max(abs(a), abs(b)) == 3 and abs(a) + abs(b) < 6:
                    pose(p, cx + a, yl - 1, cz + b, 'stone_brick_slab', type='top')
                    pose(p, cx + a, yl, cz + b, A + '_fence')
        for k in range(3 if n == 5 else 2):
            for (x, z), bord in anneau(cx, cz, 1).items():
                p.set(x, yl + k, z, 'glass' if bord and (x, z) != (cx, cz) else 'glowstone')
            p.set(cx, yl + k, cz, 'glowstone')
        yl += 3 if n == 5 else 2
        chapeau(p, cx, cz, 2, yl, (1, 2, 2), or_=n == 5)
    # le ponton, les tonneaux et la barque
    p.boite(0, s, 12, 2, s, 16, B + '_planks')
    for x, z in ((0, 16), (2, 16), (0, 13)):
        p.boite(x, 0, z, x, s + 1, z, A + '_log', axis='y')
    p.set(0, s + 2, 16, 'lantern', hanging=False, waterlogged=False)
    tonneau(p, 1, s + 1, 12)
    tonneau(p, 0, s + 1, 12)
    tonneau(p, 0, s + 2, 12)
    for z in range(9, 12):
        p.set(0, s + 1, z, A + '_fence') if z < 12 else None
    if n >= 4:
        for z in range(12, 17):
            pose(p, 4, s - 0, z, B + '_trapdoor', facing='east', half='bottom', open=False, powered=False, waterlogged=False)
        for k in range(1, 6):
            p.set(4, s + k, 14, A + '_fence')
        for k in range(2, 6):
            for z in (15, 16):
                if z - 15 < 6 - k:
                    p.set(4, s + k, z, 'white_wool')
    return p


def garde(n):
    p = plan('garde', n, 60)
    ht = {3: 17, 4: 22, 5: 30}[n]
    tour(p, 4, 4, 3, 0, ht, 'pierre' if n == 3 else 'briques', carree=True, bandes=6)
    p.fen = [(x, y, z, c, 1 if n == 3 else 2) for x, y, z, c, _ in p.fen]
    carre = lambda r: {(4 + a, 4 + b): max(abs(a), abs(b)) == r for a in range(-r, r + 1) for b in range(-r, r + 1)}
    for x, z in ((1, 1), (7, 1), (1, 7), (7, 7)):  # le pied elargi
        for y in range(1, 5):
            for a, b in ((-1, 0), (0, -1), (1, 0), (0, 1)):
                if not 1 <= x + a <= 7 or not 1 <= z + b <= 7:
                    pose(p, x + a, y, z + b, 'stone_bricks' if y < 4 else 'stone_brick_slab')
    entree(p, 4, 1, 0, porche=n < 5)
    corbeaux(p, 4, 4, 4, ht)
    if n == 3:  # le hourd en bois et son toit
        niveau(p, 0, 0, 8, 8, ht + 1, 5, 'planches')
        chapeau(p, 4, 4, 4, ht + 7, (1, 1, 2, 2, 2), carre=True)
        lanterne(p, 4, ht + 5, 4)
        return p
    creneaux(p, carre(4), ht + 1)
    if n == 4:
        tour(p, 4, 4, 2, ht + 1, ht + 9, 'briques', bandes=8)
        f = chapeau(p, 4, 4, 3, ht + 10, (1, 2, 2, 3))
        drapeau(p, 4, f, 4, 'red')
        for x in (0, 8):
            for z in (0, 8):
                p.set(x, ht + 3, z, 'lantern', hanging=False, waterlogged=False)
        return p
    for x in (1, 7):  # quatre echauguettes
        for z in (1, 7):
            tour(p, x, z, 1, ht - 3, ht + 7, 'briques', carree=True, bandes=15, fen=False)
            for a in (-1, 0, 1):
                for b in (-1, 0, 1):
                    if max(abs(a), abs(b)) == 1 and (p.nom_en((x + a, ht - 4, z + b)) == 'air'):
                        f = 'east' if x + a == 0 else 'west' if x + a == 8 else 'south' if z + b == 0 else 'north'
                        pose(p, x + a, ht - 4, z + b, 'stone_brick_stairs', facing=f, half='top')
            chapeau(p, x, z, 1, ht + 8, (3, 3), carre=True, or_=True)
            d = 0 if z == 1 else 8
            p.set(x, ht + 4, d, 'orange_stained_glass_pane')
    tour(p, 4, 4, 2, ht + 1, ht + 14, 'briques', carree=True, bandes=13)
    corbeaux(p, 4, 4, 3, ht + 14)
    creneaux(p, carre(3), ht + 15)
    p.set(4, ht + 15, 4, 'netherrack')  # le feu d'alarme
    p.set(4, ht + 16, 4, 'campfire', facing='north', lit=True, signal_fire=True, waterlogged=False)
    for x in (1, 7):
        drapeau(p, x, ht + 17, 1 if x == 1 else 7, 'blue', 1 if x == 1 else -1)
    return p


ORDRE = {'maison_a': maison_a, 'maison_b': maison_b, 'hotel_de_ville': hotel_de_ville, 'builder': builder, 'entrepot': entrepot, 'bucheron': bucheron,
         'fermier': fermier, 'eleveur': eleveur, 'mineur': mineur, 'pecheur': pecheur, 'garde': garde}
AGES = {3: 'Bourg', 4: 'Ville', 5: 'Royaume'}


def main():
    import plan as fichiers
    sortie = sys.argv[1] if len(sys.argv) > 1 else '/mnt/project-files/village/niveaux_3_4_5/'
    choix = sys.argv[2:] or list(ORDRE)
    os.makedirs(sortie, exist_ok=True)
    for cle in choix:
        cases = []
        d2 = fichiers.lire('src/main/resources/data/lemopemodv2/structures/village/%s_2.nbt' % cle)
        d2.sol = {'mineur': 1, 'pecheur': 3}.get(cle, 0)
        if cle == 'pecheur':
            d2.eau = lambda x, z: z >= 3
        cases.append(('Niveau 2 (déjà fait)', d2))
        for n in (3, 4, 5):
            p = ORDRE[cle](n)
            for q, v in list(p.b.items()):
                if v[0] == 'minecraft:CHAUX':
                    mur(p, *q, 'chaux')
            percer(p)
            p.taille = (p.taille[0], max(q[1] for q in p.b) + 1, p.taille[2])
            p.raccords()
            p.ecrire(os.path.join(sortie, '%s_%d.nbt' % (cle, n)))
            cases.append(('Niveau %d, %s' % (n, AGES[n]), p))
            print('%-15s %d  haut %d  %d blocs' % (cle, n, p.taille[1] - p.sol, len(p.b)))
        planche(cases, os.path.join(sortie, cle + '.png'), 4, 8 if cle == 'hotel_de_ville' else 11, [{'az': 38, 'el': 24}])


if __name__ == '__main__':
    main()
