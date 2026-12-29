"""Propositions des niveaux 6 a 10 de l'hotel de ville : royal, imperial, magique, puis divin. De nouveaux materiaux a chaque niveau.

    python3 outils/village/stades_epiques.py [dossier] [niveaux...]      (depuis la racine)

Seulement des exterieurs a montrer : rien n'est ecrit dans le mod tant que colfab77 n'a pas valide.
"""
import math
import os
import sys

from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from plan import Plan  # noqa: E402
import rendu  # noqa: E402

TAILLE = {6: 45, 7: 53, 8: 65, 9: 77, 10: 93}
NOMS = {6: 'Palais royal', 7: 'Palais impérial', 8: 'Cité des arcanes', 9: 'Trône céleste', 10: 'Cité divine'}


def pose(p, x, y, z, bloc, **e):
    if y >= 0:
        if bloc == 'mushroom_stem':
            e = {f: True for f in ('up', 'down', 'north', 'south', 'east', 'west')}
        p.b.pop((x, y, z), None)
        p.b[(x, y, z)] = ('minecraft:' + bloc, tuple(sorted((k, str(v).lower()) for k, v in e.items())))


def vers(a, b):
    """La face qui regarde le centre quand on est a (a, b) de lui."""
    return ('west' if a > 0 else 'east') if abs(a) >= abs(b) else ('north' if b > 0 else 'south')


def rond(r):
    return [(a, b) for a in range(-int(r) - 1, int(r) + 2) for b in range(-int(r) - 1, int(r) + 2) if a * a + b * b <= (r + .4) ** 2]


def bord(r):
    s = set(rond(r))
    return [(a, b) for a, b in s if any((a + i, b + j) not in s for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))]


class Style:
    """Les materiaux d'un niveau. bas : trois pierres melangees du socle ; toit2 : les filets du toit ; ram : la pierre des remparts."""

    def __init__(self, bas, mur, trait, bande, toit, toit2, vitre, lampe, rampe, marche, dalle, corbeau, pilier, creneau, drap, tapis, pointe='gold_block', etat=None):
        self.bas, self.mur, self.trait, self.bande, self.toit, self.toit2, self.vitre, self.lampe = bas, mur, trait, bande, toit, toit2, vitre, lampe
        self.rampe, self.marche, self.dalle, self.corbeau, self.pilier, self.creneau = rampe, marche, dalle, corbeau, pilier, creneau
        self.drap, self.tapis, self.pointe = drap, tapis, pointe

    def pierre(self, x, y, z):
        k = (x * 5 + y * 3 + z * 11) % 17
        return {0: self.bas[1], 5: self.bas[2]}.get(k, self.bas[0])


NOIRE = ('polished_blackstone_bricks', 'cracked_polished_blackstone_bricks', 'polished_blackstone')
STYLES = {
    # pierre taillee, enduit clair, ardoise verte
    6: Style(('stone_bricks', 'cracked_stone_bricks', 'andesite'), 'mushroom_stem', 'polished_andesite', 'gold_block', 'dark_prismarine', 'dark_oak_planks',
             'light_blue_stained_glass', 'lantern', 'stone_brick_wall', 'stone_brick_stairs', 'stone_brick_slab', 'stone_brick_stairs', 'stripped_dark_oak_log', 'stone_bricks', 'green_wool', None),
    # marbre blanc, granit poli, lapis et or
    7: Style(('polished_diorite', 'polished_diorite', 'diorite'), 'quartz_bricks', 'polished_granite', 'gold_block', 'lapis_block', 'gold_block',
             'light_blue_stained_glass', 'lantern', 'diorite_wall', 'quartz_stairs', 'quartz_slab', 'polished_granite_stairs', 'quartz_pillar', 'polished_granite', 'red_wool', 'red_nether_brick_stairs'),
    # pierre noire, marbre, purpur et cristaux
    8: Style(NOIRE, 'quartz_bricks', 'purpur_block', 'gold_block', 'purple_concrete', 'purpur_block',
             'magenta_stained_glass', 'soul_lantern', 'polished_blackstone_wall', 'purpur_stairs', 'purpur_slab', 'polished_blackstone_brick_stairs', 'purpur_pillar', 'polished_blackstone_bricks', 'magenta_wool', 'prismarine_brick_stairs'),
    # quartz lisse, or, toits de diamant
    9: Style(('smooth_quartz', 'chiseled_quartz_block', 'quartz_bricks'), 'smooth_quartz', 'prismarine_bricks', 'gold_block', 'diamond_block', 'gold_block',
             'light_blue_stained_glass', 'sea_lantern', 'end_stone_brick_wall', 'quartz_stairs', 'quartz_slab', 'prismarine_brick_stairs', 'quartz_pillar', 'prismarine_bricks', 'light_blue_wool', 'prismarine_brick_stairs'),
    # lumiere, or massif et marbre
    10: Style(('smooth_quartz', 'chiseled_quartz_block', 'quartz_bricks'), 'smooth_quartz', 'gold_block', 'sea_lantern', 'gold_block', 'sea_lantern',
              'yellow_stained_glass', 'sea_lantern', 'end_stone_brick_wall', 'quartz_stairs', 'quartz_slab', 'quartz_stairs', 'quartz_pillar', 'gold_block', 'white_wool', 'prismarine_brick_stairs', 'diamond_block'),
}


def cone(p, s, cx, cz, r, y, h, drapeau=None):
    """Un toit en fleche, evase en bas, avec un filet clair et une pointe doree."""
    for i in range(h):
        t = i / h
        q = (r + 1) * (1 - t) ** 1.25
        for a, b in rond(q):
            pose(p, cx + a, y + i, cz + b, s.toit2 if i % 6 == 5 and q > 1 else s.toit)
        if q < 1.2 and i > h * .6:
            h = i + 1
            break
    for i in range(3 if r > 2 else 2):
        pose(p, cx, y + h + i, cz, s.pointe if i < 2 else 'end_rod', **({} if i < 2 else {'facing': 'up'}))
    y += h + 2
    if drapeau:
        for i in range(5):
            pose(p, cx, y + i, cz, 'dark_oak_fence')
        for i in range(1, 5):
            for j in (3, 4) if i == 4 else (2, 3, 4):
                pose(p, cx + i, y + j, cz, drapeau)
    return y


def tour(p, s, cx, cz, r, y0, y1, toit=None, bas=None, drapeau=None, fen=6):
    """Une tour ronde : socle evase, meurtrieres hautes, bandeaux, couronne en encorbellement, creneaux et fleche."""
    bas = y0 + (y1 - y0) // 3 if bas is None else bas
    for y in range(y0, y1 + 1):
        q = r + (1 if y - y0 < 2 or y > y1 - 4 else 0)
        for a, b in rond(q):
            f = s.pierre(cx + a, y, cz + b) if y < bas else s.mur
            if y == bas or y == y1 - 4:
                f = s.trait
            if y == y1 - 2:
                f = s.bande if (a + b) % 2 == 0 else s.trait
            pose(p, cx + a, y, cz + b, f)
        if y == y1 - 4:
            for a, b in bord(r + 1):
                pose(p, cx + a, y, cz + b, s.corbeau, facing=vers(a, b), half='top')
    for y in range(y0 + 4, y1 - 8, fen):  # les hautes fenetres
        for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for k in range(3):
                pose(p, cx + i * r, y + k, cz + j * r, s.vitre)
            pose(p, cx + i * (r + 1), y - 1, cz + j * (r + 1), s.dalle, type='top')
    for a, b in bord(r + 1):
        pose(p, cx + a, y1 + 1, cz + b, s.creneau)
        if (a + b) % 2 == 0:
            pose(p, cx + a, y1 + 2, cz + b, s.creneau)
    if toit:
        for y in range(y1 + 1, y1 + 5):  # la lanterne sous la fleche
            for a, b in rond(max(1, r - 1)):
                pose(p, cx + a, y, cz + b, s.vitre if y > y1 + 1 and (a == 0 or b == 0) else s.mur)
        return cone(p, s, cx, cz, r, y1 + 5, toit, drapeau)
    return y1


def bloc(p, s, x0, z0, x1, z1, y0, y1, bas=None, pas=4, creneau=False):
    """Un corps de batiment : pilastres, longues fenetres, corniche."""
    bas = y0 + 3 if bas is None else bas
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            for y in range(y0, y1 + 1):
                pose(p, x, y, z, s.pierre(x, y, z) if y < bas else s.trait if y in (bas, y1 - 1) else s.mur)
    m = (x0 + x1) // 2, (z0 + z1) // 2
    for x in range(x0, x1 + 1):
        for z, d in ((z0, -1), (z1, 1)):
            facade(p, s, x, z, 0, d, (x - m[0]) % pas, y0, y1, bas, pas)
    for z in range(z0, z1 + 1):
        for x, d in ((x0, -1), (x1, 1)):
            facade(p, s, x, z, d, 0, (z - m[1]) % pas, y0, y1, bas, pas)
    for x in range(x0 - 1, x1 + 2):
        for z in range(z0 - 1, z1 + 2):
            if x in (x0 - 1, x1 + 1) or z in (z0 - 1, z1 + 1):
                pose(p, x, y1, z, s.trait)
                if creneau:
                    pose(p, x, y1 + 1, z, s.trait)
                    if (x + z) % 2 == 0:
                        pose(p, x, y1 + 2, z, s.trait)


def facade(p, s, x, z, dx, dz, k, y0, y1, bas, pas):
    if k == pas // 2:  # le pilastre, avec son pied
        for y in range(y0, y1):
            pose(p, x + dx, y, z + dz, s.pierre(x, y, z) if y < bas else s.pilier, **({} if y < bas else {'axis': 'y'}))
        pose(p, x + 2 * dx, y0, z + 2 * dz, s.bas[0])
        pose(p, x + 2 * dx, y0 + 1, z + 2 * dz, s.bas[0])
    elif k == 0:
        for e in range(bas + 2, y1 - 4, 8):
            for y in range(e, min(e + 5, y1 - 3)):
                pose(p, x, y, z, s.vitre)
            pose(p, x + dx, e - 1, z + dz, s.dalle, type='top')
            pose(p, x + dx, min(e + 5, y1 - 3), z + dz, s.bande if e == bas + 2 else s.trait)


def comble(p, s, x0, z0, x1, z1, y, axe='z', raide=2):
    """Un toit raide a deux pentes, pignons vitres et crete doree."""
    n = (x1 - x0 if axe == 'z' else z1 - z0) // 2 + 1
    for i in range(n + 1):
        for m in range(raide):
            yy = y + i * raide + m
            if axe == 'z':
                xs, zs = range(x0 - 1 + i, x1 + 2 - i), range(z0 - 1, z1 + 2)
            else:
                xs, zs = range(x0 - 1, x1 + 2), range(z0 - 1 + i, z1 + 2 - i)
            for x in xs:
                for z in zs:
                    bout = (z in (z0 - 1, z1 + 1)) if axe == 'z' else (x in (x0 - 1, x1 + 1))
                    a = min(x - xs[0], xs[-1] - x) if axe == 'z' else min(z - zs[0], zs[-1] - z)
                    if bout and a > 0:
                        continue
                    face = (z in (z0, z1)) if axe == 'z' else (x in (x0, x1))
                    pose(p, x, yy, z, s.mur if face and a > 0 else s.bande if bout and i % 3 == 0 and m == 0 else s.toit2 if (yy - y) % 8 == 7 else s.toit)
    m = y + n * raide + raide - 1
    c = (x0 + x1) // 2 if axe == 'z' else (z0 + z1) // 2
    for l in range(z0 - 1, z1 + 2) if axe == 'z' else range(x0 - 1, x1 + 2):
        pose(p, *((c, m + 1, l) if axe == 'z' else (l, m + 1, c)), s.bande if l % 4 == 0 else s.trait)
    r = max(2, n // 3)
    for l in (z0, z1) if axe == 'z' else (x0, x1):  # la rosace
        for a, b in rond(r):
            q = (c + a, y + r + 2 + b, l) if axe == 'z' else (l, y + r + 2 + b, c + a)
            pose(p, *q, s.bande if (a, b) in bord(r) else 'blue_stained_glass' if (a + b) % 2 else s.vitre)
    return m


def terrasse(p, s, x0, z0, x1, z1, y0, y1, coupe=4, herbe=True):
    """Un grand socle aux coins coupes, contreforts et balustrade."""
    c = lambda x, z: min(x - x0, x1 - x) + min(z - z0, z1 - z) >= coupe and x0 <= x <= x1 and z0 <= z <= z1
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if not c(x, z):
                continue
            b = not (c(x - 1, z) and c(x + 1, z) and c(x, z - 1) and c(x, z + 1))
            for y in range(y0, y1 + 1):
                pose(p, x, y, z, s.trait if y == y1 and b else s.pierre(x, y, z) if y < y1 else 'grass_block' if herbe else s.bas[2],
                     **({'snowy': False} if y == y1 and herbe and not b else {}))
            if b:
                pose(p, x, y1 + 1, z, s.rampe, up=True)
                if (x + z) % 6 == 0:
                    pose(p, x, y1 + 2, z, s.lampe, **({} if s.lampe == 'sea_lantern' else {'hanging': False}))
                    for dx, dz in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                        if not c(x + dx, z + dz):
                            for y in range(y0, y1):
                                pose(p, x + dx, y, z + dz, s.bas[0])


def escalier(p, s, cx, demi, z0, y0, y1):
    """Le grand escalier vers le nord : la derniere marche touche la terrasse en z0."""
    for i in range(y1 - y0 + 1):
        z = z0 - (y1 - y0) + i
        for x in range(cx - demi, cx + demi + 1):
            b = abs(x - cx) == demi
            for y in range(y0, y0 + i):
                pose(p, x, y, z, s.pierre(x, y, z))
            pose(p, x, y0 + i, z, s.trait if b else s.marche, **({} if b else {'facing': 'south', 'half': 'bottom'}))
            if b:
                pose(p, x, y0 + i + 1, z, s.rampe, up=True)
            else:
                for y in range(y0 + i + 1, y0 + i + 4):
                    p.b.pop((x, y, z), None)
            if abs(x - cx) < 2 and s.tapis:
                pose(p, x, y0 + i, z, s.tapis, facing='south', half='bottom')


def arbre(p, x, y, z, h=4, feuille='oak'):
    for i in range(h):
        pose(p, x, y + i, z, feuille + '_log', axis='y')
    for a in range(-2, 3):
        for b in range(-2, 3):
            for c in range(-1, 3):
                if a * a + b * b + c * c * 1.5 <= 5.5 and (a or b or c > 0):
                    pose(p, x + a, y + h + c, z + b, feuille + '_leaves')


def cypres(p, x, y, z, h=7):
    for i in range(h):
        for a, b in rond(1 if 0 < i < h - 2 else 0):
            pose(p, x + a, y + i, z + b, 'spruce_leaves')


def porte(p, s, x, y, z, demi, h):
    """Un portail en arc, enfonce, avec son cadre dore."""
    for a in range(-demi - 1, demi + 2):
        for b in range(h + demi + 2):
            d = math.hypot(a, max(0, b - h))
            if d <= demi + 1.3:
                dans = d <= demi + .3
                for k in range(2):
                    if dans:
                        p.b.pop((x + a, y + b, z + k), None)
                    else:
                        pose(p, x + a, y + b, z + k, s.bande if k == 0 and (a + b) % 2 == 0 else s.trait)
                if dans:
                    pose(p, x + a, y + b, z + 2, 'dark_oak_planks' if a else 'gold_block' if b == 1 else 'stripped_dark_oak_log', **({} if a or b == 1 else {'axis': 'y'}))


def banniere(p, x, y, z, h, c1, c2='gold_block', l=1):
    for a in range(-l, l + 1):
        for b in range(h - (abs(a) if l else 0)):
            pose(p, x + a, y - b, z, c2 if b == 0 or a == 0 and b in (2, 3) else c1)


def pont(p, s, a, b, ya, yb, l=1, fleche=3):
    """Un pont en arc entre deux points."""
    n = int(max(abs(b[0] - a[0]), abs(b[1] - a[1])) * 1.6) + 1
    lx, lz = b[0] - a[0], b[1] - a[1]
    d = math.hypot(lx, lz) or 1
    for i in range(n + 1):
        t = i / n
        y = round(ya + (yb - ya) * t + fleche * math.sin(math.pi * t))
        for k in range(-l * 2 - 2, l * 2 + 3):
            x, z = round(a[0] + lx * t - lz / d * k / 2), round(a[1] + lz * t + lx / d * k / 2)
            b_ = abs(k) > l * 2
            if (x, y + 1, z) in p.b and p.b[(x, y + 1, z)][0].endswith('_wall') and not b_:
                p.b.pop((x, y + 1, z))
            pose(p, x, y, z, s.trait)
            pose(p, x, y - 1, z, s.bas[0])
            if b_ and (x, y + 1, z) not in p.b:
                pose(p, x, y + 1, z, s.rampe, up=True)


def arcboutant(p, s, x0, z0, x1, z1, y0, y1):
    """Un contrefort a pinacle et son arc jusqu'au mur."""
    for y in range(y0, y1 - 3):
        pose(p, x0, y, z0, s.bas[0] if y < y0 + 5 else s.mur)
    pose(p, x0, y1 - 3, z0, s.trait)
    pose(p, x0, y1 - 2, z0, s.toit)
    pose(p, x0, y1 - 1, z0, s.pointe)
    n = max(abs(x1 - x0), abs(z1 - z0))
    for i in range(1, n):
        t = i / n
        y = y1 - 5 + round(4 * math.sin(t * math.pi / 2))
        for k in (0, 1):
            pose(p, x0 + round((x1 - x0) * t), y + k, z0 + round((z1 - z0) * t), s.trait if k else s.mur)


# --------------------------------------------------------------------------- la magie : cristaux, anneaux, iles, ailes

COULEURS = (('magenta_stained_glass', 'purple_stained_glass'), ('light_blue_stained_glass', 'blue_stained_glass'), ('pink_stained_glass', 'magenta_stained_glass'))


def cristal(p, x, y, z, dx, dy, dz, l, r, c=0):
    """Un prisme de cristal penche, une pointe au bout, un coeur lumineux."""
    d = math.sqrt(dx * dx + dy * dy + dz * dz)
    u = dx / d, dy / d, dz / d
    clair, fonce = COULEURS[c % len(COULEURS)]
    m = int(l + r + 2)
    for a in range(-m, m + 1):
        for b in range(-m, m + 1):
            for e in range(-m, m + 1):
                t = a * u[0] + b * u[1] + e * u[2]
                if not -1 <= t <= l:
                    continue
                q = math.sqrt(max(0, a * a + b * b + e * e - t * t))
                lim = r if t < l - 2.2 * r else r * (l - t) / (2.2 * r)
                if q <= lim + .25:
                    pose(p, x + a, y + b, z + e, 'sea_lantern' if q < .6 and r >= 1.5 and t < l - 3 else clair if (a - e + b) % 3 else fonce)


def grand_cristal(p, x, y, z, r, h, c=0):
    """Un cristal a deux pointes qui flotte."""
    clair, fonce = COULEURS[c % len(COULEURS)]
    for b in range(-h, h + 1):
        q = r * (1 - abs(b) / (h + .5))
        for a, e in rond(q):
            k = math.hypot(a, e)
            pose(p, x + a, y + b, z + e, 'sea_lantern' if k < q * .45 else fonce if a == 0 or e == 0 or abs(a) == abs(e) else clair)


def anneau(p, x, y, z, r, pente, tour_, bloc_='gold_block', gemmes=8):
    """Un anneau d'or penche qui tourne autour du cristal."""
    n = int(r * 9)
    for i in range(n):
        a = 2 * math.pi * i / n
        X, Y, Z = r * math.cos(a), r * math.sin(a) * math.sin(pente), r * math.sin(a) * math.cos(pente)
        X, Z = X * math.cos(tour_) - Z * math.sin(tour_), X * math.sin(tour_) + Z * math.cos(tour_)
        q = (x + round(X), y + round(Y), z + round(Z))
        pose(p, *q, bloc_)
        if i % (n // gemmes) == 0:
            for d in ((0, 1, 0), (0, -1, 0), (0, 0, 0)):
                pose(p, q[0] + d[0], q[1] + d[1], q[2] + d[2], 'sea_lantern' if d == (0, 0, 0) else 'light_blue_stained_glass')


def ile(p, x, y, z, r, c=0, eau=None):
    """Une ile flottante : herbe, roche en pointe, cristaux dessous."""
    for i in range(int(r * 1.7) + 1):
        q = r * (1 - i / (r * 1.7 + 1)) ** .8
        for a, b in rond(q):
            f = math.sin(a * 1.7 + i) + math.cos(b * 1.3 - i) > 1.3 and i > 2 and (a, b) in bord(q)
            if f:
                continue
            pose(p, x + a, y - i, z + b, 'grass_block' if i == 0 else 'dirt' if i < 2 else 'andesite' if (a * 3 + b * 5 + i) % 4 == 0 else 'stone',
                 **({'snowy': False} if i == 0 else {}))
    b = y - int(r * 1.7)
    cristal(p, x, b + 3, z, 0, -1, 0, r + 2, max(1.2, r / 4), c)
    for i in range(4):
        a = i * math.pi / 2 + .6
        cristal(p, x + round(math.cos(a) * r * .5), b + int(r * .8), z + round(math.sin(a) * r * .5), math.cos(a) * .5, -1, math.sin(a) * .5, r * .7 + 1, 1, c + i)
    if eau:
        ex, ez = eau
        q = next(k for k in range(int(r) + 3, 0, -1) if (x + ex * k, y, z + ez * k) in p.b)
        for k in range(1, q + 2):
            for l in (-1, 0, 1):
                pose(p, x + ex * k + ez * l, y, z + ez * k + ex * l, 'water')
        for yy in range(max(1, y - 30), y):
            for l in (-1, 0, 1):
                if (yy + l) % 7 or yy > y - 14:
                    pose(p, x + ex * (q + 1) + ez * l, yy, z + ez * (q + 1) + ex * l, 'water')


def tourelle(p, s, x, y, z, r, h, toit, c=0):
    """Une petite tour de mage avec son cristal qui flotte au-dessus."""
    haut = tour(p, s, x, z, r, y, y + h, toit, bas=y + 2, fen=5)
    grand_cristal(p, x, haut + 5, z, 1.4, 4, c)
    return haut


def ailes(p, x, y, z, l, nb=11):
    """Deux grandes ailes de lumiere : des plumes en eventail, trois rangs."""
    for rang, (part, blocs) in enumerate(((1, ('smooth_quartz', 'light_blue_stained_glass')), (.68, ('quartz_bricks', 'white_stained_glass')), (.4, ('gold_block', 'sea_lantern')))):
        for i in range(nb):
            t = i / (nb - 1)
            an = math.radians(72 - 105 * t)
            long_ = l * part * (1 - .5 * t ** 1.5)
            for k in range(int(long_ * 2)):
                u = k / (long_ * 2)
                a2 = an + .35 * (1 - u) * (1 - t)   # la plume se courbe
                X, Y = math.cos(a2) * k / 2, math.sin(a2) * k / 2
                large = 1.5 * (1 - u ** 4)
                for e in range(-2, 3):
                    if abs(e) <= large:
                        XX, YY = 3 + X - math.sin(a2) * e, Y + math.cos(a2) * e
                        b = blocs[1] if u > .86 or e == 0 and rang < 2 and k % 6 == 0 else blocs[0]
                        for c in (-1, 1):
                            pose(p, x + c * round(XX), round(y + YY), z - rang + round(X * .28), b)


def soleil(p, x, y, z, r, rayons=16):
    """Un soleil d'or debout derriere la fleche."""
    for a in range(-r - 2, r + 3):
        for b in range(-r - 2, r + 3):
            d = math.hypot(a, b)
            if r - 2.6 <= d <= r + .6:
                for e in (0, 1):
                    pose(p, x + a, y + b, z + e, 'gold_block' if d > r - .5 or d < r - 1.6 else 'sea_lantern')
    for i in range(rayons):
        an = 2 * math.pi * i / rayons
        for k in range((11 if i % 2 == 0 else 6) * 2):
            q = r + 1 + k / 2
            for w in ((0, 0), (1, 0), (0, 1)) if k < 10 else ((0, 0),):
                pose(p, x + round(math.cos(an) * q) + w[0], y + round(math.sin(an) * q), z, 'glowstone' if k % 5 == 4 else 'gold_block')


def statue(p, s, x, y, z):
    """Un chevalier de marbre, l'epee plantee devant lui, sur son socle."""
    m, o = 'smooth_quartz', 'gold_block'
    for a in range(-2, 3):
        for b in range(-1, 3):
            for q in range(3):
                pose(p, x + a, y + q, z + b, s.trait if q == 1 else s.bas[0])
    y += 3
    for q in range(5):
        for a in (-1, 1):
            pose(p, x + a, y + q, z + 1, m)
    for q in range(4, 9):
        for a in (-1, 0, 1):
            pose(p, x + a, y + q, z + 1, o if q == 4 else m)
        for a in (-2, 2):
            pose(p, x + a, y + q, z + 1, o if q == 8 else m) if q > 5 else None
    for a in (-1, 0, 1):  # la cape et les bras joints
        for q in range(1, 9):
            pose(p, x + a, y + q, z + 2, s.drap)
        pose(p, x + a, y + 6, z, m)
    for q in (9, 10):
        pose(p, x, y + q, z + 1, m)
    pose(p, x, y + 11, z + 1, o)
    for q in range(8):
        pose(p, x, y + q, z - 1, o if q in (6, 7) else 'iron_block')
    for a in (-1, 1):
        pose(p, x + a, y + 6, z - 1, o)


RUNES = ('10101 01110 00100 01110 10101', '00100 01010 11011 01010 00100', '00100 01110 11011 00100 01110', '10001 11011 10101 10001 10001', '01110 10001 10101 10001 01110')


def rune(p, x, y, z, i, face='z', bloc_='sea_lantern'):
    """Un signe de lumiere incruste dans un mur."""
    for b, l in enumerate(RUNES[i % len(RUNES)].split()):
        for a, v in enumerate(l):
            if v == '1':
                q = (x + a - 2, y + 4 - b, z) if face == 'z' else (x, y + 4 - b, z + a - 2)
                pose(p, *q, bloc_)


def magie(p, s, k, t, c, cz, y, hn, y1, y2, haut, R, R2, px, la, sol):
    """Ce que les niveaux 8, 9 et 10 ajoutent au chateau."""
    m0, marches = sol
    x0, x1 = m0, t - 1 - m0
    for i, (z0, ya, yb) in enumerate(marches):  # les cristaux percent les terrasses
        a0, a1 = x0 + i * 5, x1 - i * 5
        for j, x in enumerate((a0 + 7, a0 + 12, a1 - 12, a1 - 7)):
            if abs(x - c) > 7:
                cristal(p, x, yb, z0 + 3, (x - c) / 40, 1, -.35, 6 + 2 * (k - 3) + j % 2 * 3, 1.4 + .3 * (k - 3), j + i)
        for j, z in enumerate((z0 + 9, z0 + 17, z0 + 26)):
            for x, d in ((a0 + 3, -.4), (a1 - 3, .4)):
                cristal(p, x, yb, z, d, 1, 0, 5 + 2 * (k - 3) + j % 2 * 3, 1.3 + .3 * (k - 3), j + i + 1)
    # le cristal du sommet et ses anneaux
    rc, hc = 1.6 + .5 * (k - 3), 5 + 2 * (k - 3)
    grand_cristal(p, c, haut + hc + 1, cz, rc, hc, 1 if k > 3 else 0)
    for i in range(k - 2):
        anneau(p, c, y2 + 12 + 2 * k, cz, R2 + 6 + 3 * i, (.3, -.35, .1)[i], (.4, 1.3, 2.2)[i], ('gold_block', 'gold_block', 'light_blue_stained_glass')[i], 8)
    # les iles volantes
    nb = {3: 3, 4: 5, 5: 7}[k]
    for i in range(nb):
        a = 2 * math.pi * i / nb + (math.pi / 2 if nb % 2 else .5)
        ri = 5 + (k > 3) + i % 2
        d = c - ri - 1
        yi = y + hn + (14 + 2 * k if k < 5 else 6) + (i * 5 % 4) * (4 + k if k < 5 else 7)
        x, z = c + round(math.cos(a) * d), c + round(math.sin(a) * d)
        axe = ((1, 0) if math.cos(a) > 0 else (-1, 0)) if abs(math.cos(a)) > abs(math.sin(a)) else ((0, 1) if math.sin(a) > 0 else (0, -1))
        ile(p, x, yi, z, ri, i, (-axe[0], -axe[1]) if i % 2 == 0 else None)
        tourelle(p, s, x, yi + 1, z, 2, 11 + k + (i % 3) * 2, 9 + 2 * k, i)
        t0, xx, zz = R, x - c, z - cz
        l = math.hypot(xx, zz)
        if yi < y1 - 18 and l > R + ri + 3:
            pont(p, s, (c + round(xx / l * t0), cz + round(zz / l * t0)), (x - round(xx / l * (ri - 1)), z - round(zz / l * (ri - 1))), yi - 2, yi, 1, 3)
    for i in range((t - 16) // 12 + 1):  # les runes des remparts et du donjon
        x = 11 + i * 12
        if x < t - 9:
            if abs(x - c) > 11:
                rune(p, x, 3, 0, i)
            for xx in (0, t - 1):
                rune(p, xx, 3, x, i + 2, 'x')
    if k >= 4:  # les petites tours des remparts portent un cristal
        for x, z in [(a, b) for a in (4, t - 5) for b in (4, t - 5)]:
            yy = max(q[1] for q in p.b if q[0] == x and q[2] == z)
            grand_cristal(p, x, yy + 6, z, 1.4, 4, 1)
    if k == 5:
        ailes(p, c, y1 + 10, cz + R2 + 2, 46)
        soleil(p, c, y2 + 6, cz + R2 + 4, 17)


# --------------------------------------------------------------------------- l'hotel de ville

def hotel(n):
    k, t = n - 5, TAILLE[n]
    p = Plan('hotel_de_ville_%d' % n, (t, 200, t), sol=0)
    s, c, e = STYLES[n], t // 2, t - 1
    drap = s.drap
    y = 0
    # les murailles
    m0 = 0
    if k >= 2:
        h = 6 + k
        w = 3
        for x in range(t):
            for z in range(t):
                b = min(x, z, e - x, e - z)
                if b <= w:
                    for yy in range(h + 1):
                        pose(p, x, yy, z, s.pierre(x, yy, z) if yy < h else s.trait)
                    if b in (0, w):
                        pose(p, x, h + 1, z, s.bas[0])
                        if (x + z) % 2 == 0:
                            pose(p, x, h + 2, z, s.bas[0])
        r = 3 if k < 4 else 4
        pos = [(r, r), (e - r, r), (r, e - r), (e - r, e - r)] + ([(2, c), (e - 2, c), (c, e - 2)] if k >= 3 else [])
        if k >= 4:
            pos += [(a, b) for a in (c - t // 4, c + t // 4) for b in (2, e - 2)] + [(b, a) for a in (c - t // 4, c + t // 4) for b in (2, e - 2)]
        for x, z in pos:
            coin = x != c and z != c and min(x, e - x) == r and min(z, e - z) == r
            tour(p, s, x, z, r if coin else 3, 0, h + (8 if coin else 5) + k, 9 + 2 * k if coin else 8 + k, bas=h, drapeau=drap if coin else None)
        for a in (-6, 6):  # le chatelet
            tour(p, s, c + a, 3, 3, 0, h + 8 + k, 10 + k, bas=h, drapeau=drap)
        for x in range(c - 4, c + 5):
            for z in range(0, 6):
                for yy in range(h + 5):
                    pose(p, x, yy, z, s.pierre(x, yy, z) if yy < h + 3 else s.trait)
                if (x + z) % 2 == 0:
                    pose(p, x, h + 5, z, s.trait)
        for z in range(0, 6):
            for a in range(-2, 3):
                for b in range(1, 7):
                    if math.hypot(a, max(0, b - 4)) <= 2.4:
                        p.b.pop((c + a, b, z), None)
                pose(p, c + a, 0, z, 'polished_andesite')
        banniere(p, c - 3, h + 2, -1, 6, s.drap, l=0)
        banniere(p, c + 3, h + 2, -1, 6, s.drap, l=0)
        m0 = w + 4
        for a in (-13, 13):
            statue(p, s, c + a, h + 1, 1)
    # les terrasses
    nt = {1: 1, 2: 1, 3: 2, 4: 3, 5: 4}[k]
    ht = 4 if k < 4 else 5
    x0, z0, x1, z1 = m0, m0 + 5 + (k > 1), e - m0, e - m0
    marches = []
    for i in range(nt):
        terrasse(p, s, x0, z0, x1, z1, y, y + ht, 5)
        marches.append((z0, y, y + ht))
        for x in range(x0 + 4, x1 - 3, 5):  # les jardins
            if abs(x - c) > (6 if k < 2 or i < nt - 1 else 11 + k // 2):
                cypres(p, x, y + ht + 1, z0 + 2, 5 + k // 2)
        for z in range(z0 + 7, z1 - 4, 6):
            arbre(p, x0 + 2, y + ht + 1, z, 3, 'birch' if i % 2 else 'oak')
            arbre(p, x1 - 2, y + ht + 1, z, 3, 'birch' if i % 2 else 'oak')
        if i >= 1 and k >= 3:  # les cascades
            for a in (-1, 1):
                x = c + a * ((x1 - x0) // 2 - 7)
                for b in range(3):
                    for yy in range(y, y + ht + 1):
                        pose(p, x + b, yy, z0 - 1, 'water')
                    pose(p, x + b, y + ht, z0, 'water')
                    pose(p, x + b, y + ht + 1, z0, 'water')
                    for zz in range(z0 - 4, z0 - 1):
                        pose(p, x + b, y, zz, 'water')
        y += ht
        d = 5
        if i < nt - 1:
            x0, z0, x1, z1 = x0 + d, z0 + d + 2, x1 - d, z1 - d + 1
    if k >= 2:  # les statues du parvis
        for a in (-1, 1):
            statue(p, s, c + a * (7 + k // 2), y + 1, z0 + 3)
    # le palais
    px, pz0, pz1 = (x1 - x0) // 2 - 5, z0 + 7, z1 - 5
    y += 1
    cz = (pz0 + pz1) // 2 + 1
    la, hn = 6 + k // 2, 16 + 3 * k   # demi-largeur et hauteur de la nef
    bloc(p, s, c - px, cz - 5, c + px, cz + 5, y, y + hn - 4)
    comble(p, s, c - px, cz - 5, c + px, cz + 5, y + hn - 3, 'x')
    bloc(p, s, c - la, pz0, c + la, pz1, y, y + hn)
    comble(p, s, c - la, pz0, c + la, pz1, y + hn + 1, 'z')
    for z in range(pz0 + 4, pz1 - 1, 5):
        if abs(z - cz) > 8:
            for a in (-1, 1):
                arcboutant(p, s, c + a * (la + 5), z, c + a * la, z, y, y + hn - 1)
    porte(p, s, c, y, pz0 - 1, 2 + k // 3, 4 + k // 2)
    for a in (-1, 1):
        banniere(p, c + a * (la - 2), y + hn - 3, pz0 - 2, 7 + k, s.drap)
    # les tours de la facade, celles du bout des ailes et l'abside
    r = 3 + (k >= 3) + (k >= 5)
    for a in (-1, 1):
        tour(p, s, c + a * (la + r - 1), pz0 + 1, r, y, y + hn + 12 + 3 * k, 14 + 4 * k, drapeau=drap)
        tour(p, s, c + a * px, cz, r, y, y + hn + 3 + 2 * k, 12 + 3 * k, drapeau=drap)
        tour(p, s, c + a * (la + 1), pz1 - 1, 3, y, y + hn + 6 + 2 * k, 11 + 3 * k)
    # le donjon : un fut, un etage plus fin, puis la grande fleche
    R = 5 + (k + 1) // 2
    y1 = y + hn + 18 + 6 * k
    tour(p, s, c, cz, R, y, y1, bas=y + 5)
    nb = 4 if k < 4 else 8
    for i in range(nb):
        an = math.pi * 2 * (i + .5) / nb
        x, z = c + round(math.cos(an) * (R + 1)), cz + round(math.sin(an) * (R + 1))
        tour(p, s, x, z, 2 if k < 5 else 3, y1 - 14 - 2 * k, y1 + 4, 9 + 2 * k, bas=0)
        for q in range(4 + (k > 3)):  # le cul-de-lampe
            for a, b in rond(max(0, 2 - q * .6)):
                if (x + a, y1 - 15 - 2 * k - q, z + b) not in p.b:
                    pose(p, x + a, y1 - 15 - 2 * k - q, z + b, s.trait if q % 2 else s.mur)
    R2 = R - 2
    vide = 9 if k >= 4 else 0   # aux niveaux 9 et 10, le haut du donjon flotte
    y2 = y1 + 10 + 3 * k + vide
    tour(p, s, c, cz, R2, y1 + 1 + vide, y2, bas=0)
    if vide:
        for q in range(4):
            for a, b in rond(R2 + 1 - q * 1.6):
                pose(p, c + a, y1 + vide - q, cz + b, s.trait if q % 2 else s.mur)
        cristal(p, c, y1 + vide - 3, cz, 0, -1, 0, 6, 1.6, 1)
        for i in range(8):
            a = math.pi * (i + .5) / 4
            grand_cristal(p, c + round(math.cos(a) * (R2 + 1)), y1 + 5, cz + round(math.sin(a) * (R2 + 1)), .8, 3, i % 2)
    if k >= 4:
        y3 = y2 + 8 + 2 * k
        tour(p, s, c, cz, R2 - 2, y2 + 1, y3, bas=0)
        for i in range(8):
            an = math.pi * 2 * i / 8
            x, z = c + round(math.cos(an) * (R2 + 1)), cz + round(math.sin(an) * (R2 + 1))
            for yy in range(y2 - 2, y2 + 8):
                pose(p, x, yy, z, s.mur if yy < y2 + 5 else s.toit)
            pose(p, x, y2 + 8, z, s.pointe)
        y2, R2 = y3, R2 - 2
    haut = cone(p, s, c, cz, R2, y2 + 1, 18 + 4 * k - (15 if k == 5 else 6 if k == 4 else 0), None if k >= 3 else drap)
    for x, z, f in ((c, cz - R - 1, 0), ):  # l'horloge
        yy = y1 - 9
        for a, b in rond(3):
            for q in (0, 1):
                pose(p, x + a, yy + b, z + q, s.bande if (a, b) in bord(3) else 'smooth_quartz')
        for a, b in ((0, 0), (0, 1), (0, 2), (1, 0)):
            pose(p, x + a, yy + b, z, 'black_concrete')
    if k >= 3:  # la magie
        magie(p, s, k, t, c, cz, y, hn, y1, y2, haut, R, R2, px, la, (m0, marches))
    for z, ya, yb in marches:
        escalier(p, s, c, 3 + k // 2, z, ya, yb)
    for z in range(6, marches[0][0] - ht):
        for a in range(-2, 3):
            pose(p, c + a, 0, z, 'polished_andesite')
    return p


# --------------------------------------------------------------------------- images

PLEINS = ('stairs', 'slab', 'wall', 'fence', 'glass', 'lantern', 'rod', 'leaves', 'water')


def allege(p):
    """Retire ce qu'on ne voit pas : le coeur plein des murs."""
    plein = {q for q, v in p.b.items() if v[0].endswith('sea_lantern') or not v[0].endswith(PLEINS)}
    for q in [q for q in p.b if all((q[0] + a, q[1] + b, q[2] + c) in plein or (q[1] + b < 0) for a, b, c in rendu.NORMALES.values())]:
        p.b[q] = ('minecraft:stone', ())
    cache = {q for q in p.b if p.b[q][0] == 'minecraft:stone' and all((q[0] + a, q[1] + b, q[2] + c) in plein or (q[1] + b < 0) for a, b, c in rendu.NORMALES.values())}
    return cache


def murets(p):
    """Les barrieres et les murets se touchent."""
    for q, (b, e) in list(p.b.items()):
        if b.endswith(('_wall', '_fence')):
            d = dict(e)
            for f, (a, _, c) in rendu.NORMALES.items():
                if f in ('up', 'down'):
                    continue
                v = p.b.get((q[0] + a, q[1], q[2] + c))
                oui = v is not None and not v[0].endswith(('lantern', 'water', 'leaves')) or v is not None and v[0].endswith('sea_lantern')
                d[f] = ('low' if oui else 'none') if b.endswith('_wall') else str(oui).lower()
            p.b[q] = (b, tuple(sorted(d.items())))


MATERIAUX = {2: 'Bois et pavés', 5: 'Pierre taillée, bois sombre', 6: 'Enduit clair, ardoise verte, or', 7: 'Marbre, granit, lapis, statues', 8: 'Pierre noire, cristaux, runes',
             9: 'Quartz, toits de diamant, îles', 10: 'Or massif, ailes et soleil de lumière'}
AVANT = {2: 'src/main/resources/data/lemopemodv2/structures/village/hotel_de_ville_2.nbt', 5: '/mnt/project-files/village/niveaux_3_4_5/hotel_de_ville_5.nbt'}
POLICE = '/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'


def police(t, gras=False):
    return ImageFont.truetype(POLICE % ('-Bold' if gras else ''), t)


def prepare(n):
    """Un niveau pret a dessiner : les blocs caches restent opaques, mais ne coutent rien."""
    if n in AVANT:
        import plan
        p = plan.lire(AVANT[n])
        p.sol = 0
        return p, max(q[1] for q in p.b) + 1
    p = hotel(n)
    haut = max(q[1] for q in p.b) + 1
    murets(p)
    for q in allege(p):
        p.b[q] = ('minecraft:void', ())
    p.plein = lambda q, b=p.b: q in b and (b[q][0].endswith('sea_lantern') or not b[q][0].endswith(PLEINS))
    return p, haut


def aligne(cases, chemin, titre):
    """Tous les niveaux a la meme echelle, poses sur la meme ligne."""
    larg = [max(im.width, 300) for _, im, _ in cases]
    W, H = sum(larg) + 40, max(im.height for _, im, _ in cases) + 220
    o = Image.new('RGB', (W, H), rendu.CIEL)
    d = ImageDraw.Draw(o)
    d.text((40, 30), titre, font=police(52, True), fill=(30, 40, 60))
    x = 20
    for (n, im, haut), l in zip(cases, larg):
        o.paste(im, (x + (l - im.width) // 2, H - 130 - im.height))
        nom = 'Niveau %d' % n + (' : ' + NOMS[n] if n in NOMS else '')
        for k, (txt, f, c) in enumerate(((nom, police(24, True), (30, 40, 60)), (MATERIAUX[n], police(17), (60, 70, 90)), ('%d blocs de haut' % haut, police(17), (60, 70, 90)))):
            d.text((x + l / 2, H - 112 + k * 32), txt, font=f, fill=c, anchor='mm')
        x += l
    o.save(chemin)
    print(chemin, o.size)


def main():
    sortie = sys.argv[1] if len(sys.argv) > 1 else '/mnt/project-files/village/stades_epiques/'
    ns = [int(a) for a in sys.argv[2:] if a.isdigit()] or [2, 5] + list(TAILLE)
    os.makedirs(sortie, exist_ok=True)
    biais, face = [], []
    for n in ns:
        p, haut = prepare(n)
        biais.append((n, rendu.dessine(p, az=33, el=20, ech=7, herbe=4), haut))
        face.append((n, rendu.dessine(p, az=0, el=8, ech=7, herbe=4), haut))
        print(n, 'haut', haut, 'large', TAILLE.get(n, 25), len(p.b), 'blocs', flush=True)
        if n in TAILLE:
            aligne([biais[-1], face[-1]], os.path.join(sortie, 'niveau_%d.png' % n), 'Hôtel de ville')
    aligne(biais, os.path.join(sortie, 'evolution.png'), "Hôtel de ville : l'évolution, à la même échelle")
    aligne(face, os.path.join(sortie, 'evolution_face.png'), "Hôtel de ville : l'évolution, vue de face")


if __name__ == '__main__':
    main()
