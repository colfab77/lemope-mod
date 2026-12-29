"""Propositions des niveaux 6 a 10 des dix autres batiments, avec les materiaux de l'hotel de ville (stades_epiques.py).

    python3 outils/village/stades_batiments.py [dossier] [batiment...] [niveaux...]      (depuis la racine)

Chaque batiment garde son signe : la grue du builder, l'arbre du bucheron, le moulin du fermier, le phare du pecheur...
Seulement des exterieurs a montrer : rien n'est ecrit dans le mod tant que colfab77 n'a pas valide.
"""
import math
import os
import sys

from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import plan  # noqa: E402
import rendu  # noqa: E402
from stades_epiques import (PLEINS, STYLES, ailes, allege, anneau, bloc, comble, cone, cristal, cypres, escalier, grand_cristal, ile, murets, police, porte, pose,  # noqa: E402
                            rond, rune, soleil, statue, terrasse, tour, tourelle)

BASE = {'maison_a': 11, 'maison_b': 11, 'builder': 13, 'entrepot': 17, 'bucheron': 13, 'fermier': 13, 'eleveur': 13, 'mineur': 13, 'pecheur': 13, 'garde': 9}
TITRES = {'maison_a': 'Maison, modèle A', 'maison_b': 'Maison, modèle B', 'builder': 'Builder', 'entrepot': 'Entrepôt', 'bucheron': 'Bûcheron', 'fermier': 'Fermier',
          'eleveur': 'Éleveur', 'mineur': 'Mineur', 'pecheur': 'Pêcheur', 'garde': 'Tour de garde'}
NOMS = {6: 'royal', 7: 'impérial', 8: 'magique', 9: 'céleste', 10: 'divin'}
COUL = (None, 1, 1, 0, 1, 2)


class Lieu:
    """Le terrain d'un batiment et ce qui sert a tous."""

    def __init__(self, nom, n):
        self.k, self.t = n - 5, BASE[nom] + 2 + 2 * (n - 5)
        self.p, self.s, self.c = plan.Plan('%s_%d' % (nom, n), (self.t, 150, self.t), sol=0), STYLES[n], self.t // 2
        self.y = 0

    def socle(self, eau=False):
        """Une terrasse, son perron, ses lampadaires ou ses cristaux aux coins."""
        k, t, p, s, c = self.k, self.t, self.p, self.s, self.c
        h = (1, 2, 2, 3, 3)[k - 1]
        self.z0 = h
        terrasse(p, s, 0, h, t - 1, t - 1, 0, h, 3)
        escalier(p, s, c, 2 if k < 3 else 3, h, 0, h)
        for a in range(-1, 2):   # l'allee
            for z in range(h, h + 5):
                pose(p, c + a, h, z, s.bas[2])
        for x, z in ((2, h + 2), (t - 3, h + 2), (2, t - 3), (t - 3, t - 3)):
            if k >= 3:
                cristal(p, x, h, z, (x - c) / 30, 1, (z - c) / 30, 4 + k // 2, 1.1 + .15 * (k - 3), x + z)
            elif not (eau and z > c):
                cypres(p, x, h + 1, z, 5)
        self.y = h + 1
        return h + 1

    def gloire(self, x, y, z, r=2):
        """Ce qui couronne le point le plus haut, du drapeau au halo."""
        k = self.k
        if k >= 3:
            grand_cristal(self.p, x, y + 4 + k // 2, z, 1.2 + .3 * (k - 3), 3 + (k - 3), COUL[k])
        if k >= 4:
            anneau(self.p, x, y - 4, z, r + 4, .25, .4, gemmes=6)
        if k == 5:
            anneau(self.p, x, y - 4, z, r + 6, -.4, 1.3, gemmes=6)

    def drap(self, haut=True):
        return self.s.drap if haut and self.k < 3 else None

    def ilot(self, x, y, z, r=3, c=0):
        """Une petite ile, toujours bien detachee du reste."""
        ile(self.p, x, y, z, r, c)


def maison_a(l):
    """Un manoir a pignon, sa tourelle d'angle, puis une aile et une deuxieme tour."""
    y = l.socle()
    p, s, c, k, t = l.p, l.s, l.c, l.k, l.t
    w, h = 3 + (k + 1) // 2, 8 + 2 * k
    z0, z1 = l.z0 + 4, t - 4
    if k >= 2:
        bloc(p, s, 2, z1 - 6, t - 3, z1 - 1, y, y + h - 3)
        comble(p, s, 2, z1 - 6, t - 3, z1 - 1, y + h - 2, 'x')
    bloc(p, s, c - w, z0, c + w, z1, y, y + h)
    m = comble(p, s, c - w, z0, c + w, z1, y + h + 1, 'z')
    porte(p, s, c, y, z0 - 1, 1, 3)
    r = 2 if k < 4 else 3
    f = tour(p, s, c - w, z0 + 1, r, y, y + h + 7 + 2 * k, 9 + 2 * k, drapeau=l.drap(), fen=7)
    if k >= 3:
        l.gloire(c - w, f, z0 + 1, r)
    if k >= 4:
        f2 = tour(p, s, c + w, z1 - 1, 2, y, y + h + 5 + k, 9 + k, fen=7)
        grand_cristal(p, c + w, f2 + 4, z1 - 1, 1, 3, 0)
    if k < 3:  # la cheminee
        for yy in range(y, m + 4):
            pose(p, c + w, yy, z1 - 4, s.pierre(c, yy, z1))
        pose(p, c + w, m + 4, z1 - 4, 'campfire', facing='north', lit=True, signal_fire=False, waterlogged=False)


def maison_b(l):
    """Une maison ronde a coupole, avec des tourelles collees autour."""
    y = l.socle()
    p, s, c, k, t = l.p, l.s, l.c, l.k, l.t
    r, h = 3 + (k + 1) // 2, 12 + 3 * k
    cz = l.z0 + 5 + r
    f = tour(p, s, c, cz, r, y, y + h, 11 + 3 * k, bas=y + 4, drapeau=l.drap(), fen=7)
    for i, a in enumerate((180, 0, 90, 215, 325)[:k + (k < 4)]):   # d'abord les deux cotes, puis l'arriere, puis la facade
        a = math.radians(a)
        q = r + (2 if i < 3 else 1)
        x, z = c + round(math.cos(a) * q), cz + round(math.sin(a) * q)
        g = tour(p, s, x, z, 2, y, y + h - 3 - (0, 5, -7, 9, 8)[i], 7 + k, bas=y + 4, fen=7)
        if k >= 4:
            grand_cristal(p, x, g + 3, z, 1, 3, i)
    porte(p, s, c, y, cz - r - 1, 1, 3)
    l.gloire(c, f, cz, r)


def builder(l):
    """L'atelier et sa grande grue ; plus tard, les blocs flottent tout seuls autour du mat."""
    y = l.socle()
    p, s, c, k, t = l.p, l.s, l.c, l.k, l.t
    h = 7 + 2 * k
    x0, x1, z0, z1 = 2, c + 1 + k // 2, l.z0 + 4, t - 4
    bloc(p, s, x0, z0, x1, z1, y, y + h)
    comble(p, s, x0, z0, x1, z1, y + h + 1, 'z')
    porte(p, s, (x0 + x1) // 2, y, z0 - 1, 2, 3)
    gx, gz, H = t - 4, c + 1, y + 20 + 8 * k   # le mat
    charpente = {1: 'stripped_dark_oak_log', 2: 'polished_granite', 3: 'polished_blackstone_bricks', 4: 'prismarine_bricks', 5: 'gold_block'}[k]
    for yy in range(y, H + 1):
        for a in (-1, 1):
            for b in (-1, 1):
                pose(p, gx + a, yy, gz + b, charpente, **({'axis': 'y'} if k == 1 else {}))
        q = (yy - y) % 4
        if q == 0:
            for a in range(-1, 2):
                for b in range(-1, 2):
                    pose(p, gx + a, yy, gz + b, s.trait if a or b else s.bas[0])
        elif q == 2 and k >= 3:
            pose(p, gx, yy, gz, 'sea_lantern')
    L = t - 5   # la fleche, vers l'atelier
    for i in range(-4, L + 1):
        for b in (-1, 1):
            pose(p, gx - i, H + 1, gz + b, s.bande if i % 4 == 0 else charpente, **({'axis': 'x'} if k == 1 and i % 4 else {}))
        yy = H + 2 + max(0, round(5 * (1 - abs(i) / (L if i > 0 else 5))))
        pose(p, gx - i, yy, gz, s.trait)
        if i % 3 == 0:
            for q in range(H + 1, yy):
                pose(p, gx - i, q, gz, s.trait)
    for b in range(-1, 2):   # le contrepoids
        for q in range(3):
            for i in (3, 4):
                pose(p, gx + i - 1, H + 1 - q, gz + b, s.bas[0])
    f = cone(p, s, gx, gz, 1, H + 7, 5, l.drap())
    lx = gx - L + 2
    hq = 5 if k < 3 else 0
    for q in range(hq):
        pose(p, lx, H - q, gz, 'chain', waterlogged=False, axis='y')
    top = H - 5 if k < 3 else H - 8
    for a in range(-1, 2):   # la charge
        for b in range(-1, 2):
            for q in range(3):
                pose(p, lx + a, top - q, gz + b, s.mur if (a + b + q) % 2 else s.bande)
    if k >= 3:   # la magie porte les blocs
        nb = 4 + 2 * (k - 3)
        for i in range(nb):
            an = 2 * math.pi * i / nb
            x, z, yy = gx + round(math.cos(an) * 5) - 1, gz + round(math.sin(an) * 5), y + h + 12 + (i * 5 % 4) * 4
            for a in (0, 1):
                for b in (0, 1):
                    for q in (0, 1):
                        pose(p, x + a, yy + q, z + b, (s.mur, s.toit, s.bande, s.trait)[i % 4])
        anneau(p, lx, top - 1, gz, 4, .3, 0, gemmes=4)
    l.gloire(gx, f, gz, 2)


def entrepot(l):
    """Une grande halle a coupole, quatre tours et des piles de caisses."""
    y = l.socle()
    p, s, c, k, t = l.p, l.s, l.c, l.k, l.t
    h, x0, x1, z0, z1 = 12 + 2 * k, 4, t - 5, l.z0 + 5, t - 5
    bloc(p, s, x0, z0, x1, z1, y, y + h, creneau=True)
    cz, r = (z0 + z1) // 2, min(x1 - x0, z1 - z0) // 2 - 1
    for yy in range(y + h + 1, y + h + 4 + k // 2):   # le tambour puis la coupole
        for a, b in rond(r):
            pose(p, c + a, yy, cz + b, s.vitre if (a + b) % 4 == 0 and yy > y + h + 1 else s.mur)
    yb = y + h + 4 + k // 2
    for i in range(int(r * 1.25)):
        q = r * math.sqrt(max(0, 1 - (i / (r * 1.25)) ** 2)) + .4
        for a, b in rond(q):
            an = math.atan2(b, a) / math.pi * 6
            pose(p, c + a, yb + i, cz + b, s.bande if abs(an - round(an)) < .12 else s.toit if i % 5 else s.toit2)
    f = tour(p, s, c, cz, 2, yb + int(r * 1.25) - 2, yb + int(r * 1.25) + 4, 7 + k, bas=0, drapeau=l.drap())
    for i, (x, z) in enumerate(((x0, z0), (x1, z0), (x0, z1), (x1, z1))):
        g = tour(p, s, x, z, 2 if k < 4 else 3, y, y + h + 6 + 2 * k, 8 + 2 * k, drapeau=l.drap(z == z0), fen=7)
        if k >= 4:
            grand_cristal(p, x, g + 3, z, 1, 3, i)
    porte(p, s, c, y, z0 - 1, 2 + k // 4, 4)
    for i, x in enumerate((x0 + 4, x1 - 4, x0 + 5, x1 - 5)):   # les caisses
        for q in range(3 - i // 2):
            pose(p, x, y + q, z0 - 3, 'barrel', facing='up', open=False)
            pose(p, x + (1 if x < c else -1), y + q, z0 - 3, 'barrel' if q == 0 else s.bande, **({'facing': 'north', 'open': False} if q == 0 else {}))
    if k >= 3:   # des caisses qui volent vers la reserve
        for i in range(3 + k):
            an = 2 * math.pi * i / (3 + k)
            x, z = c + round(math.cos(an) * (r + 2)), cz + round(math.sin(an) * (r + 2))
            for q in (0, 1):
                for a in (0, 1):
                    pose(p, x + a, yb + 5 + i % 3 * 3 + q, z, 'barrel', facing='up', open=False)
    l.gloire(c, f, cz, 3)


FEUILLES = {1: ('oak_log', 'oak_leaves', 'oak_leaves'), 2: ('dark_oak_log', 'birch_leaves', 'jungle_leaves'), 3: ('crimson_stem', 'magenta_wool', 'purple_wool'),
            4: ('birch_log', 'light_blue_wool', 'white_wool'), 5: ('stripped_birch_log', 'gold_block', 'yellow_wool')}


def grand_arbre(p, x, y, z, h, r, k):
    """Un arbre geant : racines, tronc, branches et boules de feuillage."""
    tronc, f1, f2 = FEUILLES[k]
    for i in range(h):
        q = r * (1.5 - .5 * min(1, i / 5)) * (1 - .35 * i / h)
        for a, b in rond(q):
            pose(p, x + a + round(math.sin(i * .16) * 1.5), y + i, z + b, tronc, axis='y')
    boules = [(0, h + 1, 0, r * 2.6)]
    for i in range(6):
        an = 2 * math.pi * i / 6 + .3
        L, yy = r * 2.6 + i % 2, h - 3 - (i % 3) * 3
        for j in range(int(L * 2)):
            u = j / 2
            for e in (0, 1):
                pose(p, x + round(math.cos(an) * u), y + yy + round(u * .5) + e, z + round(math.sin(an) * u), tronc, axis='y')
        boules.append((math.cos(an) * L, yy + L * .5 + 1, math.sin(an) * L, r * 1.6 + i % 2 * .5))
    for X, Y, Z, R in boules:
        m = int(R) + 1
        for a in range(-m, m + 1):
            for b in range(-m, m + 1):
                for c in range(-m, m + 1):
                    d = math.sqrt(a * a + (b * 1.4) ** 2 + c * c)
                    q = (x + round(X) + a, y + round(Y) + b, z + round(Z) + c)
                    if d <= R + .2 and q not in p.b:
                        bruit = (q[0] * 7 + q[1] * 13 + q[2] * 5) % 11
                        if d > R - .8 and bruit < 2:
                            continue
                        pose(p, *q, 'sea_lantern' if k >= 3 and bruit == 5 else f1 if bruit < 8 else f2)


def bucheron(l):
    """La scierie blottie contre un arbre geant, qui change d'essence a chaque niveau."""
    y = l.socle()
    p, s, c, k, t = l.p, l.s, l.c, l.k, l.t
    h, x0, x1, z0, z1 = 6 + 2 * k, 2, c + 1, l.z0 + 4, t - 4
    bloc(p, s, x0, z0, x1, z1, y, y + h)
    comble(p, s, x0, z0, x1, z1, y + h + 1, 'z')
    porte(p, s, (x0 + x1) // 2, y, z0 - 1, 1, 3)
    H = 24 + 6 * k
    r = 1.6 + .35 * k
    ax, az = t - 5 - k // 3, c + 2
    grand_arbre(p, ax, y, az, H, r, k)
    for i in range(3 + k // 2):   # les grumes
        for q in range(2):
            pose(p, t - 4 - (i % 2), y + q, l.z0 + 2 + i // 2 * 0 + q * 0 + i % 3, FEUILLES[k][0], axis='x')
    if k >= 2:   # la plateforme du guetteur, autour du tronc
        yy = y + H - 13
        for a, b in rond(r + 2.5):
            if (ax + a, yy, az + b) not in p.b:
                pose(p, ax + a, yy, az + b, s.trait)
                if a * a + b * b > (r + 1.8) ** 2:
                    pose(p, ax + a, yy + 1, az + b, s.rampe, up=True)
    if k >= 4:
        anneau(p, ax, y + H // 2, az, r * 3 + 2, .3, .5, gemmes=6)
    if k == 5:
        anneau(p, ax, y + H + 3, az, r * 3 + 5, -.2, 1.2, gemmes=8)


def fermier(l):
    """Le grand moulin, ses ailes, sa grange et son potager en terrasse."""
    y = l.socle()
    p, s, c, k, t = l.p, l.s, l.c, l.k, l.t
    H = 21 + 6 * k
    R = 4 + k // 2
    mx, mz = c, t - R - 4
    for yy in range(y, y + H + 1):   # le fut, plus fin en haut
        u = (yy - y) / H
        q = R + 1 - 2.4 * u
        for a, b in rond(q):
            pose(p, mx + a, yy, mz + b, s.pierre(a, yy, b) if u < .25 else s.trait if (yy - y) % 9 == 0 else s.mur)
        if (yy - y) % 9 in (3, 4, 5) and u < .85:
            for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                pose(p, mx + i * int(q + .4), yy, mz + j * int(q + .4), s.vitre)
    for a, b in rond(R - .5):
        pose(p, mx + a, y + H + 1, mz + b, s.trait)
    f = cone(p, s, mx, mz, R - 1, y + H + 2, 8 + 2 * k, l.drap())
    porte(p, s, mx, y, mz - R - 2, 1, 3)
    L, hy, hz = 8 + 2 * k, y + H - 2, mz - R - 1   # les ailes
    L = min(L, t // 2 + 2)
    toile = {1: 'white_wool', 2: 'red_wool', 3: 'magenta_stained_glass', 4: 'light_blue_stained_glass', 5: 'yellow_stained_glass'}[k]
    for z in range(hz, mz):
        pose(p, mx, hy, z, s.bande)
    for i in range(4):
        an = math.pi / 4 + i * math.pi / 2
        for j in range(2 * L):
            u = 1 + j / 2
            X, Y = math.cos(an) * u, math.sin(an) * u
            for w in range(4):
                xx, yy = mx + round(X - math.sin(an) * w), hy + round(Y + math.cos(an) * w)
                if w == 0:
                    pose(p, xx, yy, hz, 'dark_oak_planks' if k == 1 else s.trait if k != 2 else 'dark_oak_planks')
                elif u > 3 and (xx, yy, hz) not in p.b:
                    pose(p, xx, yy, hz, s.bande if k > 1 and w == 3 and j % 6 == 0 else toile)
    for a, b in rond(1):
        pose(p, mx + a, hy + b, hz - 1, s.bande)
    for x in [x for x in range(2, t - 2) if abs(x - c) > 2]:   # le potager
        for z in range(l.z0 + 3, mz - R - 3):
            q = (x * 2 + 1) % 5
            if q == 0:
                pose(p, x, y - 1, z, 'water')
            elif (x, y, z) not in p.b:
                pose(p, x, y - 1, z, 'farmland', moisture=7)
                pose(p, x, y, z, ('wheat', 'carrots', 'wheat')[x % 3], age=7)
    if k >= 4:   # des jardins suspendus
        for i in range(k - 2):
            x, z, yy = (3, t - 5) if i == 0 else (t - 4, t - 5) if i == 1 else (4, l.z0 + 4), 0, y + 13 + 6 * i
            l.ilot(x[0], yy, x[1], 3, i)
            for a, b in rond(2):
                pose(p, x[0] + a, yy, x[1] + b, 'farmland', moisture=7)
                pose(p, x[0] + a, yy + 1, x[1] + b, 'wheat', age=7)
    l.gloire(mx, f, mz, 2)


def mouton(p, s, x, y, z, laine, k, g=1):
    """Un grand belier dresse sur son socle."""
    for a in range(-2, 3):
        for b in range(-3, 4):
            pose(p, x + a, y, z + b, s.trait)
            pose(p, x + a, y + 1, z + b, s.bas[0] if abs(a) == 2 or abs(b) == 3 else s.bande)
    y += 2
    for a in (-1, 1):
        for b in (-2, 2):
            for q in range(2):
                pose(p, x + a, y + q, z + b, s.trait if k > 1 else 'stripped_dark_oak_log')
    for a in range(-2, 3):
        for b in range(-3, 4):
            for q in range(2, 7):
                if (a / 2.4) ** 2 + (b / 3.5) ** 2 + ((q - 4) / 2.6) ** 2 <= 1.15:
                    pose(p, x + a, y + q, z + b, laine)
    for a in range(-1, 2):   # la tete, vers le nord
        for q in range(5, 8):
            for b in (-5, -4):
                pose(p, x + a, y + q, z + b, s.mur if q < 7 or b == -5 else laine)
    for a in (-1, 1):
        pose(p, x + a, y + 6, z - 5, 'black_concrete')
        for q, b, e in ((7, -4, 2), (8, -4, 2), (8, -3, 2), (7, -3, 3), (6, -3, 3), (5, -4, 3), (6, -5, 3)):
            pose(p, x + a * e, y + q, z + b, 'gold_block')


def eleveur(l):
    """L'etable, son pigeonnier et la statue du belier."""
    y = l.socle()
    p, s, c, k, t = l.p, l.s, l.c, l.k, l.t
    h, z0, z1 = 7 + 2 * k, c + 1, t - 4
    bloc(p, s, 2, z0, t - 3, z1, y, y + h)
    comble(p, s, 2, z0, t - 3, z1, y + h + 1, 'x')
    r = 2 + k // 3
    f = tour(p, s, t - 5, z0, r, y, y + h + 8 + 3 * k, 9 + 2 * k, drapeau=l.drap(), fen=6)
    if k >= 2:
        g = tour(p, s, 4, z0, r, y, y + h + 3 + 2 * k, 8 + 2 * k, drapeau=l.drap(), fen=6)
        if k >= 4:
            grand_cristal(p, 4, g + 3, z0, 1, 3, 0)
    porte(p, s, c, y, z0 - 1, 1, 3)
    laine = {1: 'white_wool', 2: 'white_wool', 3: 'magenta_wool', 4: 'light_blue_wool', 5: 'gold_block'}[k]
    mouton(p, s, 4 if k < 4 else 5, y, l.z0 + 6, laine, k)
    for x in range(c + 2, t - 2):   # l'enclos
        for z in range(l.z0 + 2, z0 - 2):
            if x in (c + 2, t - 3) or z in (l.z0 + 2, z0 - 3):
                pose(p, x, y, z, s.rampe, up=True)
            elif (x + z) % 7 == 0:
                pose(p, x, y, z, 'hay_block', axis='y')
    if k >= 4:   # la prairie volante
        yy = y + h + 12 + 2 * k
        l.ilot(c - 3, yy, z1 - 1, 4 + k - 4, 1)
        for a, b in ((-1, 0), (2, 1), (0, -2)):
            for e in (0, 1):
                pose(p, c - 3 + a, yy + 1, z1 - 1 + b + e, 'white_wool')
            pose(p, c - 3 + a, yy + 2, z1 - 1 + b, 'black_wool')
    l.gloire(t - 5, f, z0, r)


def mineur(l):
    """Une montagne, son portail, sa grande roue et les filons qui percent la roche."""
    y = l.socle()
    p, s, c, k, t = l.p, l.s, l.c, l.k, l.t
    H, cz = 13 + 4 * k, c + 2
    roche = {1: ('stone', 'andesite', 'cobblestone'), 2: ('stone', 'diorite', 'granite'), 3: ('blackstone', 'basalt', 'gilded_blackstone'), 4: ('prismarine', 'stone', 'diorite'),
             5: ('smooth_quartz', 'diorite', 'gold_block')}[k]
    veine = {1: 'iron_ore', 2: 'gold_ore', 3: 'amethyst', 4: 'diamond_block', 5: 'sea_lantern'}[k]
    veine = 'purple_stained_glass' if veine == 'amethyst' else veine
    for i in range(H + 1):
        q = (c - 2) * (1 - (i / (H + 2)) ** 1.3)
        for a, b in rond(q + 1.5):
            an = math.atan2(b, a)
            lim = q + math.sin(an * 5 + i * .35) * 1.1 + math.sin(an * 3 - i * .2) * .7
            if math.hypot(a, b) <= lim and l.z0 + 2 < cz + b < t - 1 and 0 < c + a < t - 1:
                n = (a * 7 + i * 3 + b * 13 + a * b) % 23
                pose(p, c + a, y + i, cz + b, veine if n in (3, 4) else roche[2] if n == 9 else roche[1] if n % 4 == 0 else roche[0])
    zf = next(z for z in range(0, t) if (c, y + 3, z) in p.b) - 1   # le portail
    for a in range(-4, 5):
        for q in range(9 + k // 2):
            for b in range(0, 5):
                if abs(a) + max(0, q - 5) * 1.2 <= 5:
                    pose(p, c + a, y + q, zf + b, s.pierre(a, q, b) if abs(a) < 4 else s.trait)
    porte(p, s, c, y, zf, 2, 3)
    pose(p, c, y + 8, zf, s.bande)
    for x in (c - 1, c + 1):   # les rails et le wagonnet
        for z in range(l.z0 + 1, zf + 1):
            pose(p, x, y - 1, z, 'dark_oak_planks')
    for z in range(l.z0 + 1, zf + 2):
        pose(p, c, y, z, 'rail', shape='north_south')
    Y = y + H + 1   # le chevalement et sa roue
    bois_ = {1: 'stripped_dark_oak_log', 2: 'polished_granite', 3: 'polished_blackstone_bricks', 4: 'prismarine_bricks', 5: 'smooth_quartz'}[k]
    hc, R = 9 + 2 * k, 3 + (k + 1) // 2
    bas_ = int(H * .55)
    e0 = (c - 2) * (1 - ((H - bas_) / (H + 2)) ** 1.3) + 2
    for i in range(hc + bas_):   # les pieds partent du flanc de la montagne
        e = round(e0 + (1 - e0) * i / (hc + bas_))
        for a in (-1, 1):
            for b in (-1, 1):
                for w in (0, 1):
                    pose(p, c + a * e, Y - bas_ + i, cz + b * max(1, e - w), bois_, **({'axis': 'y'} if k == 1 else {}))
        if i % 6 == 5:
            for a in range(-e, e + 1):
                for q in ((c + a, cz - e), (c + a, cz + e), (c - e, cz + a), (c + e, cz + a)):
                    pose(p, q[0], Y - bas_ + i, q[1], s.trait)
    e = round(e0)
    for a in (-1, 1):   # les pieds descendent jusqu'au sol
        for b in (-1, 1):
            for q in range(Y - bas_ - 1, y - 1, -1):
                if (c + a * e, q, cz + b * e) in p.b:
                    break
                pose(p, c + a * e, q, cz + b * e, bois_, **({'axis': 'y'} if k == 1 else {}))
    yr = Y + hc + R - 1
    for i in range(R * 14):
        an = 2 * math.pi * i / (R * 14)
        pose(p, c + round(math.cos(an) * R), yr + round(math.sin(an) * R), cz, 'gold_block' if k > 1 else 'iron_block')
    for i in range(-R, R + 1):
        for a, b in ((i, 0), (0, i)):
            pose(p, c + a, yr + b, cz, s.trait)
    for q in range(yr - R - 1, Y, -1):
        pose(p, c, q, cz, 'chain', waterlogged=False, axis='y')
    if k >= 3:   # les grands cristaux de la montagne
        for i in range(5 + k):
            an = 2 * math.pi * i / (5 + k) + .3
            if math.sin(an) < -.75:
                continue
            q = (c - 2) * (.75 if i % 2 else .5)
            yy = y + (3 if i % 2 else int(H * .5))
            cristal(p, c + round(math.cos(an) * q), yy, cz + round(math.sin(an) * q * .9), math.cos(an) * .9, 1, math.sin(an) * .9, 6 + k + i % 3, 1.4 + .15 * k, i)
    l.gloire(c, yr + R + (5 if k > 3 else 0), cz, 2)


def poisson(p, x, y, z, k):
    """Un grand poisson dore qui saute hors de l'eau."""
    corps_, fil = ('orange_wool', 'white_wool') if k < 2 else ('gold_block', 'white_wool') if k == 2 else ('magenta_stained_glass', 'sea_lantern') if k == 3 else ('diamond_block', 'gold_block') if k == 4 else ('gold_block', 'sea_lantern')
    for i in range(40):
        u = i / 39
        an = math.pi * (.12 + .8 * u)
        X, Y = -math.cos(an) * 5, math.sin(an) * 7
        r = 1.9 * math.sin(math.pi * min(1, .18 + u * .82)) ** .7
        for a in range(-2, 3):
            for b in range(-2, 3):
                for c in range(-2, 3):
                    if a * a + b * b + c * c * 1.6 <= r * r:
                        pose(p, x + round(X) + a, y + round(Y) + b, z + c, fil if (i // 5) % 2 and abs(c) >= 1 else corps_)
    for a in range(5):   # la queue et la nageoire
        pose(p, x + 5 + a // 2, y + 2 - a // 2, z, corps_)
        pose(p, x + 5 + a // 2, y + 3 + a // 2, z, corps_)
        pose(p, x - 1 + a // 2, y + 9 + (1 if a in (1, 2) else 0), z, fil)
    pose(p, x - 4, y + 4, z - 2, 'black_concrete')
    pose(p, x - 4, y + 4, z + 2, 'black_concrete')


def pecheur(l):
    """Le phare, la maison sur le quai et le poisson qui saute."""
    p, s, c, k, t = l.p, l.s, l.c, l.k, l.t
    h = 2
    l.z0 = h
    fin = c + 1
    terrasse(p, s, 0, h, t - 1, fin, 0, h, 3)
    escalier(p, s, c, 2 if k < 3 else 3, h, 0, h)
    y = l.y = h + 1
    for x in range(-0, t):
        for z in range(fin + 1, t):
            pose(p, x, 0, z, 'water')
    r = 3 + k // 3
    H = 16 + 7 * k
    fx, fz = t - r - 3, h + r + 3
    for yy in range(y, y + H + 1):   # le phare raye
        u = (yy - y) / H
        for a, b in rond(r + 1 - 1.4 * u):
            pose(p, fx + a, yy, fz + b, s.pierre(a, yy, b) if yy < y + 3 else s.drap if (yy - y) // 5 % 2 and k < 3 else s.toit if (yy - y) // 5 % 2 else s.mur)
        if (yy - y) % 10 in (5, 6, 7):
            for i, j in ((-1, 0), (0, -1)):
                pose(p, fx + i * int(r + 1.4 - 1.4 * u), yy, fz + j * int(r + 1.4 - 1.4 * u), s.vitre)
    Y = y + H + 1
    for a, b in rond(r + 1.5):
        pose(p, fx + a, Y, fz + b, s.trait)
        if a * a + b * b > (r + .8) ** 2:
            pose(p, fx + a, Y + 1, fz + b, s.rampe, up=True)
    for q in range(1, 5 + k // 2):
        for a, b in rond(r - 1):
            pose(p, fx + a, Y + q, fz + b, 'sea_lantern' if abs(a) + abs(b) <= 1 else s.vitre if k > 2 else 'yellow_stained_glass')
    f = cone(p, s, fx, fz, r - 1, Y + 5 + k // 2, 5 + k, l.drap())
    if k >= 4:   # deux rayons de lumiere
        for d in (-1, 1):
            for i in range(r + 1, r + 8 + k):
                pose(p, fx + d * i, Y + 3, fz, 'white_stained_glass' if i % 3 else 'sea_lantern')
    hm, x1 = 6 + 2 * k, fx - r - 2   # la maison
    bloc(p, s, 2, h + 4, x1, fin - 1, y, y + hm)
    comble(p, s, 2, h + 4, x1, fin - 1, y + hm + 1, 'z' if x1 - 2 <= fin - h - 5 else 'x')
    porte(p, s, (2 + x1) // 2, y, h + 3, 1, 3)
    for z in range(fin + 1, t - 1):   # le ponton
        for a in (0, 1, 2):
            pose(p, 2 + a, h, z, 'dark_oak_planks' if k < 3 else s.trait)
        if (z - fin) % 3 == 0:
            for a in (0, 2):
                for q in range(h):
                    pose(p, 2 + a, q, z, 'dark_oak_log' if k < 3 else s.bas[0], **({'axis': 'y'} if k < 3 else {}))
            pose(p, 2, h + 1, z, s.rampe, up=True)
            pose(p, 2, h + 2, z, s.lampe, **({} if s.lampe == 'sea_lantern' else {'hanging': False}))
    if k >= 2:
        poisson(p, c + 3, 0 if k < 3 else 2, t - 4, k)
    if k == 5:
        poisson(p, c + 3, y + 18, t - 5, k)
        anneau(p, c + 3, y + 24, t - 5, 8, .5, 0, 'light_blue_stained_glass', 6)
    l.gloire(fx, f, fz, 2)
    l.eau = lambda x, z: z > fin


def garde(l):
    """La grande tour de guet : un feu, puis un oeil de cristal, puis des ailes."""
    y = l.socle()
    p, s, c, k, t = l.p, l.s, l.c, l.k, l.t
    r, H = 3 + (k + 1) // 2, 26 + 9 * k
    cz = l.z0 + 3 + r + 1
    cz = max(cz, c + 1)
    for i in range(4 if k > 1 else 2):   # les contreforts en tourelles
        a = math.pi * (.25 + .5 * i)
        x, z = c + round(math.cos(a) * (r + 1.5)), cz + round(math.sin(a) * (r + 1.5))
        g = tour(p, s, x, z, 1 if k < 3 else 2, y, y + H // 2 + (i % 2) * 5, 6 + k, fen=8)
        if k >= 4:
            grand_cristal(p, x, g + 3, z, .9, 2, i)
    tour(p, s, c, cz, r, y, y + H, bas=y + H // 4, fen=8)
    porte(p, s, c, y, cz - r - 1, 1, 3)
    if k >= 2:
        for a in (-1, 1):
            statue(p, s, c + a * (r + 1 if k < 4 else 7), y, l.z0 + 2)
    Y = y + H + 1
    tour(p, s, c, cz, r - 1, Y, Y + 8 + k, bas=0, fen=20)
    for i in range(8):   # la chambre du guetteur : arches ouvertes
        a = 2 * math.pi * i / 8
        for q in range(2, 5):
            pose(p, c + round(math.cos(a) * (r - 1)), Y + q, cz + round(math.sin(a) * (r - 1)), s.vitre)
    f = cone(p, s, c, cz, r, Y + 9 + k, 10 + 2 * k, l.drap())
    if k >= 3:   # les runes
        for i in range(k - 1):
            for b, lg in enumerate(('01110', '10101', '01110')):
                for a, v in enumerate(lg):
                    if v == '1':
                        q = next((z for z in range(cz - r - 2, cz) if (c + a - 2, y + 14 + 9 * i, z) in p.b), cz - r)
                        pose(p, c + a - 2, y + 15 + 9 * i - b, q, 'sea_lantern')
    if k == 5:
        ailes(p, c, Y - 2, cz + r + 1, 34, 10)
        soleil(p, c, Y + 17, cz + r + 2, 10, 12)
    l.gloire(c, f, cz, r)


FAIRE = {'maison_a': maison_a, 'maison_b': maison_b, 'builder': builder, 'entrepot': entrepot, 'bucheron': bucheron, 'fermier': fermier, 'eleveur': eleveur, 'mineur': mineur,
         'pecheur': pecheur, 'garde': garde}


def prepare(nom, n):
    if n == 5:
        p = plan.lire('/mnt/project-files/village/niveaux_3_4_5/%s_5.nbt' % nom)
        p.sol = {'mineur': 1, 'pecheur': 3}.get(nom, 0)
        if nom == 'pecheur':
            p.eau = lambda x, z: z >= 3
        return p, max(q[1] for q in p.b) + 1 - p.sol
    l = Lieu(nom, n)
    FAIRE[nom](l)
    p = l.p
    if hasattr(l, 'eau'):
        p.eau = l.eau
    haut = max(q[1] for q in p.b) + 1
    murets(p)
    for q in allege(p):
        p.b[q] = ('minecraft:void', ())
    transp = PLEINS + ('chain', 'rail', 'wheat', 'carrots', 'campfire', 'farmland')
    p.plein = lambda q, b=p.b: q in b and (b[q][0].endswith('sea_lantern') or not b[q][0].endswith(transp))
    return p, haut


def rangee(nom, ns, ech=9):
    """Un batiment, tous ses niveaux a la meme echelle."""
    cases = []
    for n in ns:
        p, haut = prepare(nom, n)
        cases.append((n, rendu.dessine(p, az=213 if nom == 'pecheur' and n > 5 else 33, el=20, ech=ech, herbe=2), haut, p.taille[0]))
        print(nom, n, 'haut', haut, 'large', p.taille[0], len(p.b), flush=True)
    W, H = sum(max(230, i.width) for _, i, _, _ in cases) + 40, max(i.height for _, i, _, _ in cases) + 150
    o = Image.new('RGB', (W, H), rendu.CIEL)
    d = ImageDraw.Draw(o)
    d.text((24, 16), TITRES[nom] + (' (vu du côté de l’eau)' if nom == 'pecheur' else ''), font=police(40, True), fill=(30, 40, 60))
    x = 20
    for n, im, haut, large in cases:
        w = max(230, im.width)
        o.paste(im, (x + (w - im.width) // 2, H - 76 - im.height))
        d.text((x + w / 2, H - 54), 'Niveau %d' % n + (' : ' + NOMS[n] if n in NOMS else ''), font=police(19, True), fill=(30, 40, 60), anchor='mm')
        d.text((x + w / 2, H - 26), '%d × %d, %d de haut' % (large, large, haut), font=police(16), fill=(60, 70, 90), anchor='mm')
        x += w
    return o


def main():
    sortie = sys.argv[1] if len(sys.argv) > 1 else '/mnt/project-files/village/stades_epiques/batiments/'
    noms = [a for a in sys.argv[2:] if a in FAIRE] or list(FAIRE)
    ns = [int(a) for a in sys.argv[2:] if a.isdigit()] or [5, 6, 7, 8, 9, 10]
    os.makedirs(sortie, exist_ok=True)
    for nom in noms:
        rangee(nom, ns).save(os.path.join(sortie, nom + '.png'))


if __name__ == '__main__':
    main()
