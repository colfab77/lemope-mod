"""Dessins 16x16 de la cuisine : plantes-racines (4 stades), champignons, aliments seches, plats, buche, sechoir."""
import os
import sys
import random

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'agriculture'))
from pixel import Toile, ramp, ellipse, hx, mix  # noqa: E402
from plantes import toile, tige, feuille, tampon, lame, pousse, VERT_JEUNE  # noqa: E402
from objets import ascii, fini, graines, fiole, bol  # noqa: E402


# =============================================================================
# PLANTES-RACINES : 4 stades. La racine affleure au sol aux stades 2 et 3.
# =============================================================================

def _collet(t, x, r, rp):
    """Haut de la racine qui sort de terre (en bas de la texture)."""
    t.forme(ellipse(x, 15, r, 1.6), rp)
    t.put(x - 1, 14, rp[4])


def panais(s):
    """Panais : feuillage decoupe vert franc, collet creme."""
    t = toile()
    V = ramp('#4f9a3a')
    if s == 0:
        pousse(t, 8, VERT_JEUNE, 2)
        return t
    h = {1: 5, 2: 8, 3: 10}[s]
    for x, c in ((5, -2), (8, 0), (11, 2)):
        p = tige(t, x, h - abs(x - 8) // 2, c, V)
        for i in range(2, len(p), 2):
            d = -1 if i % 4 == 0 else 1
            tampon(t, p[i][0] + d, p[i][1], 'dentelee' if s == 3 else 'petite', d, V)
    if s >= 2:
        _collet(t, 8, 2.0 if s == 2 else 2.6, ramp('#e8dcae'))
    return t


def betterave_sucriere(s):
    """Betterave sucriere : grandes feuilles lisses aux nervures claires, collet blanc-creme."""
    t = toile()
    V = ramp('#3f8a34')
    if s == 0:
        pousse(t, 8, VERT_JEUNE, 2)
        return t
    taille = {1: 'moyenne', 2: 'grande', 3: 'grande'}[s]
    for x, d, y in ((7, -1, 13), (9, 1, 13), (8, -1, 10 if s == 3 else 12), (8, 1, 9 if s == 3 else 12)):
        pts = tampon(t, x, y, taille, d, V)
        if s > 1:
            t.put(x + d, y - 1, ramp('#cfe0a0')[3])
    if s >= 2:
        _collet(t, 8, 2.2 if s == 2 else 3.0, ramp('#efe6cc'))
    return t


def navet(s):
    """Navet : rosette de feuilles rugueuses, collet violet sur blanc."""
    t = toile()
    V = ramp('#5aa040')
    if s == 0:
        pousse(t, 8, VERT_JEUNE, 2)
        return t
    for x, d in ((7, -1), (9, 1)):
        tampon(t, x, 13, 'ovale' if s > 1 else 'petite', d, V)
        if s > 1:
            tampon(t, x - d, 10, 'moyenne', d, V)
    t.ligne([(8, 14), (8, 10 if s > 1 else 12)], V[2])
    if s >= 2:
        r = 2.2 if s == 2 else 3.0
        t.forme(ellipse(8, 15, r, 1.8), ramp('#f2eef0'))
        for x in range(int(8 - r), int(8 + r) + 1):
            t.put(x, 14, ramp('#9a3a9a')[2 if x % 2 else 3])
    return t


def topinambour(s):
    """Topinambour : grande tige raide, feuilles rugueuses, et au dernier stade de petits soleils jaunes."""
    t = toile()
    V = ramp('#4a8a2a')
    if s == 0:
        pousse(t, 8, VERT_JEUNE, 3)
        return t
    h = {1: 7, 2: 12, 3: 14}[s]
    for x, c in ((6, -1), (10, 1)):
        p = tige(t, x, h - (2 if x == 10 else 0), c, ramp('#5a7a2a'))
        for i in range(2, len(p) - 1, 3):
            d = -1 if i % 2 else 1
            tampon(t, p[i][0] + d, p[i][1], 'ovale' if s > 1 else 'petite', d, V)
        if s == 3:
            hx_, hy = p[-1]
            for dx, dy in ((0, -1), (-1, 0), (1, 0), (0, 1), (-1, -1), (1, 1), (1, -1), (-1, 1)):
                t.put(hx_ + dx, hy + dy, ramp('#f2c020')[3 if dy < 0 else 2])
            t.put(hx_, hy, ramp('#7a4a1a')[2])
    return t


def raifort(s):
    """Raifort : grandes feuilles ondulees dressees, presque comme une salade sauvage."""
    t = toile()
    V = ramp('#3f8f3a')
    if s == 0:
        pousse(t, 8, VERT_JEUNE, 2)
        return t
    h = {1: 6, 2: 10, 3: 12}[s]
    for x, c in ((6, -2.5), (8, 0.5), (10, 2.5)):
        p = lame(t, x, h - abs(x - 8), c, V)
        for i in range(1, len(p) - 1):
            if i % 2:
                t.put(p[i][0] - 1, p[i][1], V[2])
                t.put(p[i][0] + 1, p[i][1], V[3])
    if s >= 2:
        _collet(t, 8, 1.6 if s == 2 else 2.0, ramp('#d8c8a0'))
    return t


RACINES = {'panais': panais, 'betterave_sucriere': betterave_sucriere, 'navet': navet, 'topinambour': topinambour, 'raifort': raifort}


def racine_longue(couleur, feuilles='#4f9a3a', larg=2.6, pointe=(13, 14)):
    """Racine conique en diagonale (panais, raifort, betterave)."""
    t = Toile()
    R = ramp(couleur, ecart=0.16)
    pts = []
    for i in range(11):
        f = i / 10
        r = larg * (1 - f) + 0.4
        cx, cy = 4 + i * 0.9, 4 + i * 0.9
        pts += ellipse(cx, cy, r, r)
    t.forme(pts, R)
    for i in (3, 6, 8):
        t.put(4 + i * 0.9 + 1, 4 + i * 0.9 - 1, R[1])
    V = ramp(feuilles)
    ascii(t, ["v.v", ".vV", "vV."], {'v': V[2], 'V': V[3]}, dx=1, dy=0)
    return fini(t)


def o_navet():
    t = Toile()
    t.forme(ellipse(8, 10, 4.5, 4.2), ramp('#f2eef0'))
    t.forme(ellipse(8, 8, 4.3, 2.4), ramp('#9a3a9a', ecart=0.2))
    t.ligne([(8, 14), (8, 15)], ramp('#e8e0d0')[2])
    V = ramp('#5aa040')
    ascii(t, ["v...v", ".v.v.", "..V.."], {'v': V[2], 'V': V[3]}, dx=6, dy=1)
    t.put(6, 7, (230, 170, 230))
    return fini(t)


def o_topinambour():
    t = Toile()
    R = ramp('#c89a7a', ecart=0.18)
    t.forme(ellipse(7, 9, 4, 3.2) + ellipse(11, 7, 2.2, 2) + ellipse(5, 12, 2, 1.6) + ellipse(10, 11, 2, 2), R)
    for p in ((6, 8), (9, 10), (11, 6), (5, 12)):
        t.put(p[0], p[1], R[0])
    t.put(5, 7, R[4])
    return fini(t)


# =============================================================================
# CHAMPIGNONS
# =============================================================================
# id -> (chapeau, pied, forme)
CHAMPIGNONS = {
    'cepe': ('#8a5228', '#efe2c0', 'bolet'),
    'faux_cepe': ('#86502a', '#e4b49a', 'bolet'),  # le pied est rosé-rougeatre : seul indice
    'girolle': ('#f0a830', '#f0b840', 'entonnoir'),
    'morille': ('#a88a5a', '#efe6d0', 'morille'),
    'pied_mouton': ('#e8d2a8', '#f2e6cc', 'pied'),
    'champignon_profondeurs': ('#40e0d8', '#bff4ee', 'lumineux'),
    'trompette_mort': ('#2a2628', '#4a4248', 'trompette'),
}


def champignon(t, x, y, cid, echelle=1.0, sec=False):
    """Dessine un champignon dont le pied touche (x, y)."""
    chap, pied, forme = CHAMPIGNONS[cid]
    if sec:
        chap, pied = mix(chap, '#5a3a20', 0.35), mix(pied, '#8a6a40', 0.4)
    C = ramp(chap if isinstance(chap, str) else '#%02x%02x%02x' % chap, ecart=0.2)
    P = ramp(pied if isinstance(pied, str) else '#%02x%02x%02x' % pied, ecart=0.14)
    e = echelle
    if forme in ('bolet', 'pied', 'lumineux'):
        hp = max(2, round(4 * e))
        lp = 1.2 * e if forme != 'bolet' else 1.6 * e
        t.forme([(xx, yy) for yy in range(y - hp, y + 1) for xx in range(round(x - lp), round(x + lp) + 1)], P)
        if cid == 'faux_cepe':
            for yy in range(y - hp + 1, y + 1, 2):
                t.put(x, yy, ramp('#c04030')[2])
        rx, ry = (4.2 * e, 2.6 * e) if forme == 'bolet' else (3.4 * e, 2.0 * e)
        cy = y - hp - ry * 0.4
        t.forme([p for p in ellipse(x, cy, rx, ry) if p[1] <= cy + 0.6], C)
        t.put(round(x - rx * 0.5), round(cy - ry * 0.5), C[4])
        if forme == 'lumineux':
            for p in ((x - 2, cy - 1), (x + 1, cy - 1), (x + 2, cy)):
                t.put(p[0], p[1], (230, 255, 250))
        if forme == 'pied':
            t.put(round(x + rx * 0.4), round(cy), C[1])
    elif forme == 'entonnoir':  # girolle, trompette : evasee vers le haut
        h = max(4, round(7 * e))
        for i in range(h):
            r = 0.6 + (i / (h - 1)) ** 1.5 * 3.2 * e
            yy = y - i
            for xx in range(round(x - r), round(x + r) + 1):
                t.put(xx, yy, C[1] if xx == round(x + r) else C[2] if i < h - 1 else C[3])
        t.put(round(x - 2 * e), y - h + 1, C[4])
    elif forme == 'trompette':
        h = max(4, round(8 * e))
        for i in range(h):
            r = 0.6 + (i / (h - 1)) ** 2 * 2.8 * e
            yy = y - i
            for xx in range(round(x - r), round(x + r) + 1):
                t.put(xx, yy, C[1] if abs(xx - x) < r - 1 and i == h - 1 else C[2] if xx < x else C[3])
        t.put(x, y - h + 1, (20, 16, 18))
    elif forme == 'morille':
        hp = max(2, round(3 * e))
        t.forme([(xx, yy) for yy in range(y - hp, y + 1) for xx in range(x - 1, x + 2)], P)
        hc = max(4, round(7 * e))
        pts = []
        for i in range(hc):
            r = 2.6 * e * (1 - (i / hc) ** 1.6) + 0.5
            for xx in range(round(x - r), round(x + r) + 1):
                pts.append((xx, y - hp - i))
        t.forme(pts, C)
        for (xx, yy) in pts:
            if (xx + yy * 2) % 3 == 0:
                t.put(xx, yy, C[0])
    return t


def o_champignon(cid, sec=False):
    t = Toile()
    if sec:  # tranches sechees en tas
        champignon(t, 6, 13, cid, 0.8, sec=True)
        champignon(t, 11, 12, cid, 0.7, sec=True)
    else:
        champignon(t, 8, 14, cid, 1.3)
    return fini(t)


def b_champignon(cid):
    t = Toile()
    champignon(t, 5, 15, cid, 0.9)
    champignon(t, 11, 15, cid, 1.1)
    champignon(t, 8, 15, cid, 0.6)
    return t


# =============================================================================
# AUTRES OBJETS
# =============================================================================

def o_raisins_secs():
    t = Toile()
    R = ramp('#5a2a4a', ecart=0.2)
    for (x, y) in ((5, 7), (8, 6), (11, 8), (6, 10), (9, 10), (12, 11), (7, 13), (10, 13)):
        t.forme([(x, y), (x + 1, y), (x, y + 1)], R)
        t.put(x, y, R[3])
    return fini(t)


def o_tomate_sechee():
    t = Toile()
    R = ramp('#a02a1a', ecart=0.2)
    for (cx, cy) in ((6, 7), (10, 10), (6, 12)):
        t.forme(ellipse(cx, cy, 2.8, 1.6), R)
        t.put(cx - 1, cy, R[1])
        t.put(cx + 1, cy - 1, R[4])
    return fini(t)


def o_viande_sechee():
    t = Toile()
    R = ramp('#7a3420', ecart=0.2)
    for i, (x, y) in enumerate(((3, 4), (6, 7), (9, 10))):
        pts = [(x + k, y + k + j) for k in range(6) for j in range(2)]
        t.forme(pts, R)
        t.put(x + 1, y + 1, ramp('#e8c8b0')[2])
    return fini(t)


def o_poisson_seche():
    t = Toile()
    R = ramp('#b09060', ecart=0.2)
    t.forme(ellipse(8, 8, 5.5, 2.2), R)
    t.forme([(13, 6), (14, 5), (14, 6), (14, 7), (14, 10), (14, 11), (13, 10), (14, 8), (14, 9)], R)
    for x in range(4, 12, 2):
        t.put(x, 8, R[1])
    t.put(4, 7, (30, 20, 10))
    return fini(t)


def o_omelette():
    t = Toile()
    t.forme(ellipse(8, 11, 6.5, 2.4), ramp('#e8e8e0'))
    t.forme(ellipse(8, 10, 5, 2.4), ramp('#f2c84a', ecart=0.15))
    for p in ((6, 9), (9, 10), (11, 9)):
        t.put(p[0], p[1], ramp('#8a5228')[2])
    return fini(t)


def sechoir_grille():
    """Dessus du sechoir : cadre de bois et grille de ficelle (les trous sont transparents)."""
    t = Toile()
    B = ramp('#9a7040')
    F = ramp('#d8d0b8')
    for x in range(16):
        for y in range(16):
            if x in (0, 15) or y in (0, 15):
                t.put(x, y, B[2] if (x + y) % 3 else B[1])
            elif x % 3 == 0 or y % 3 == 0:
                t.put(x, y, F[2] if (x * y) % 2 else F[3])
    return t


def bois(base, graine, anneaux=False):
    r = random.Random(graine)
    t = Toile()
    R = ramp(base, ecart=0.14)
    for x in range(16):
        for y in range(16):
            if anneaux:
                d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
                c = R[1] if d > 7 else R[3] if int(d) % 3 == 0 else R[2]
            else:
                c = R[1 + ((x * 7 + r.randint(0, 2)) % 3)] if x % 4 else R[0]
            t.put(x, y, c)
    if not anneaux:  # mousse et fumier sur l'ecorce
        M = ramp('#5a8a2a')
        for _ in range(14):
            x, y = r.randint(0, 15), r.randint(0, 15)
            t.put(x, y, M[r.randint(1, 3)])
    return t


def uni(couleur, graine=3):
    r = random.Random(graine)
    t = Toile()
    R = ramp(couleur, ecart=0.12)
    for x in range(16):
        for y in range(16):
            t.put(x, y, R[r.choice((1, 2, 2, 3))])
    return t


# =============================================================================
# LOT 2 : FUMOIR ET ALIMENTS FUMES
# =============================================================================

def fume(t, fonce=0.25):
    """Assombrit et dore un dessin (aspect fume)."""
    for k, c in list(t.px.items()):
        t.px[k] = mix(c, (90, 50, 20), fonce)
    return t


def o_jambon():
    t = Toile()
    R = ramp('#b04a3a', ecart=0.18)
    t.forme(ellipse(7, 9, 5, 4.4), R)
    t.forme(ellipse(7, 9, 2.2, 1.8), ramp('#f0e0d0'))
    t.ligne([(11, 6), (14, 3)], ramp('#f2ead8')[3])
    t.put(14, 2, (240, 236, 220)); t.put(15, 3, (240, 236, 220))
    return fini(fume(t))


def o_saumon():
    t = Toile()
    R = ramp('#f08a50', ecart=0.18)
    pts = [(x, y) for x in range(3, 14) for y in range(6, 11) if not (x > 11 and y in (6, 10))]
    t.forme(pts, R)
    for x in range(4, 13, 3):
        t.ligne([(x, 6), (x + 1, 10)], ramp('#ffd8b8')[3])
    return fini(fume(t, 0.15))


def o_poisson_fume():
    t = o_poisson_seche()
    return fume(t, 0.3)


def o_saucisse():
    t = Toile()
    R = ramp('#8a3a2a', ecart=0.2)
    pts = []
    for i in range(10):
        pts += ellipse(3 + i, 12 - i * 0.8, 1.6, 1.6)
    t.forme(pts, R)
    for i in (2, 5, 8):
        t.put(3 + i, round(12 - i * 0.8) - 1, ramp('#f0d8c0')[2])
    t.put(2, 14, ramp('#d8c8a0')[2]); t.put(14, 3, ramp('#d8c8a0')[2])
    return fini(t)


def o_poulet():
    t = Toile()
    R = ramp('#c8803a', ecart=0.2)
    t.forme(ellipse(8, 9, 5, 4), R)
    t.forme(ellipse(4, 12, 2, 1.6) + ellipse(12, 12, 2, 1.6), R)
    t.put(2, 13, (240, 236, 220)); t.put(14, 13, (240, 236, 220))
    t.put(6, 7, R[4])
    return fini(fume(t, 0.2))


def o_boeuf():
    t = Toile()
    R = ramp('#9a3a2a', ecart=0.2)
    t.forme(ellipse(8, 8, 6, 4.5), R)
    for (x, y) in ((5, 7), (9, 9), (10, 6)):
        t.put(x, y, ramp('#f0d8c8')[2])
    return fini(fume(t, 0.3))


def o_champignons_fumes():
    t = Toile()
    champignon(t, 5, 13, 'cepe', 0.8)
    champignon(t, 11, 13, 'girolle', 0.7)
    champignon(t, 8, 9, 'pied_mouton', 0.6)
    return fini(fume(t, 0.35))


def _ellipse_penchee(cx, cy, rx, ry, angle):
    """Ellipse tournee (angle en degres, sens des aiguilles d'une montre a l'ecran)."""
    import math
    ca, sa = math.cos(math.radians(angle)), math.sin(math.radians(angle))
    pts = []
    for y in range(16):
        for x in range(16):
            u = (x - cx) * ca + (y - cy) * sa
            v = -(x - cx) * sa + (y - cy) * ca
            if (u / rx) ** 2 + (v / ry) ** 2 <= 1.0:
                pts.append((x, y))
    return pts


def o_viande_dragon(cuit=False):
    """Cuissot de dragon : gros morceau en biais, os qui depasse en haut a droite,
    peau a ecailles sur le dessus, chair marbree. (L'ancien dessin rond ressemblait a un emoji.)"""
    t = Toile()
    # os : tige blanche + deux noeuds au bout
    O = ramp('#efe6cf' if not cuit else '#d8c49a')
    t.ligne([(9, 6), (12, 3)], O[3])
    t.ligne([(10, 6), (13, 3)], O[2])
    for (x, y) in ((12, 1), (13, 2), (14, 2), (14, 3), (13, 1)):
        t.put(x, y, O[3] if y < 2 else O[2])
    # chair
    R = ramp('#a8283e' if not cuit else '#7a3a26', ecart=0.22)
    chair = t.forme(_ellipse_penchee(6.8, 9.6, 6.2, 3.9, -45), R)
    # peau a ecailles sur le bord haut-gauche (rangees en quinconce)
    E = ramp('#2e8a72' if not cuit else '#4a5a3e', ecart=0.25)
    for (x, y) in sorted(chair):
        if (x - 1, y) not in chair or (x, y - 1) not in chair:
            if x + y <= 15:
                t.put(x, y, E[3] if (x + y) % 2 == 0 else E[1])
    # gras marbre en traits fins
    G = ramp('#f2c8b8' if not cuit else '#c89a6a')
    for pts in (((4, 11), (6, 9)), ((7, 12), (9, 10)), ((5, 8), (6, 7))):
        t.ligne(list(pts), G[2])
    # face coupee en bas a gauche : anneau clair + coeur de l'os
    t.put(3, 13, G[3])
    t.put(2, 12, G[3])
    t.put(3, 12, O[3])
    if cuit:
        fume(t, 0.2)
        for (x, y) in ((6, 11), (8, 9), (4, 10)):
            t.put(x, y, (70, 30, 15))
    return fini(t)


def o_ration():
    t = Toile()
    T = ramp('#c8a870')
    t.forme([(x, y) for x in range(2, 14) for y in range(5, 13)], T)
    F = ramp('#8a5a32')
    for x in range(2, 14):
        t.put(x, 8, F[2])
    for y in range(5, 13):
        t.put(7, y, F[2])
    t.put(7, 8, ramp('#d02a2a')[3])
    return fini(t)


def fumoir_face(allume):
    t = Toile()
    B = ramp('#9a4a3a', ecart=0.15)
    for x in range(16):
        for y in range(16):
            mortier = y % 4 == 3 or (x + (4 if (y // 4) % 2 else 0)) % 8 == 7
            t.put(x, y, (170, 160, 150) if mortier else B[1 + (x * 3 + y) % 3])
    # porte de fer a grille
    for x in range(3, 13):
        for y in range(4, 14):
            bord = x in (3, 12) or y in (4, 13)
            if bord:
                t.put(x, y, (60, 58, 62))
            elif x % 3 == 0:
                t.put(x, y, (90, 88, 92))
            else:
                t.put(x, y, (255, 150, 50) if allume and y > 8 else (255, 200, 90) if allume else (30, 24, 22))
    return t


# =============================================================================
# LOT 4 : FROMAGES
# =============================================================================

def o_roue(couleur, croute, veines=None, taches=None, coin=True):
    """Fromage : roue entiere ou entamee (une part en moins)."""
    t = Toile()
    C = ramp(couleur, ecart=0.12)
    K = ramp(croute, ecart=0.15)
    t.forme(ellipse(8, 11, 6.5, 3), K)
    pts = [p for p in ellipse(8, 9, 6.5, 3)]
    t.forme(pts, C)
    for x in range(2, 15):
        t.put(x, 11 + (1 if 4 < x < 12 else 0), K[1])
    if coin:
        for (x, y) in [(x, y) for x in range(9, 15) for y in range(6, 10) if y - 6 < (x - 8) * 0.7]:
            t.efface(x, y)
        for y in range(8, 12):
            t.put(9, y, C[3])
    if veines:
        for (x, y) in veines:
            t.put(x, y, hx(veines_c) if False else ramp('#3a6aa8')[2])
    if taches:
        for (x, y) in taches:
            t.put(x, y, ramp(taches[0] if isinstance(taches[0], str) else '#ffffff')[3] if False else (250, 250, 245))
    return fini(t)


def o_part(couleur, croute, veines=(), points=()):
    """Une part triangulaire de fromage."""
    t = Toile()
    C = ramp(couleur, ecart=0.12)
    K = ramp(croute, ecart=0.15)
    pts = [(x, y) for y in range(5, 13) for x in range(2, 15) if x - 2 <= (y - 5) * 1.7]
    t.forme(pts, C)
    for y in range(5, 13):
        t.put(2, y, K[2])
    for x in range(2, 15):
        if x - 2 <= 7 * 1.7:
            t.put(x, 12, K[1])
    for (x, y) in veines:
        t.put(x, y, ramp('#3a6aa8')[2])
    for (x, y) in points:
        t.put(x, y, C[1])
    return fini(t)


def o_disque(couleur, contour='#d8d8d0', points=(), pc=(240, 240, 235)):
    t = Toile()
    t.forme(ellipse(8, 9, 5.5, 4.5), ramp(couleur, ecart=0.1))
    for (x, y) in points:
        t.put(x, y, pc)
    return fini(t)


def o_grumeaux(couleur):
    t = Toile()
    C = ramp(couleur, ecart=0.12)
    for (cx, cy, r) in ((6, 9, 2.4), (10, 8, 2.2), (8, 11, 2.6), (11, 12, 1.8), (5, 12, 1.6)):
        t.forme(ellipse(cx, cy, r, r * 0.8), C)
    return fini(t)


def o_moule():
    t = Toile()
    B = ramp('#a07848')
    for (x, y) in ellipse(8, 9, 6, 4.5):
        d = ((x - 8) / 6) ** 2 + ((y - 9) / 4.5) ** 2
        if d > 0.55:
            t.put(x, y, B[2] if (x + y) % 3 else B[1])
    for (x, y) in ((6, 8), (9, 7), (10, 10), (7, 11)):
        t.put(x, y, B[0])
    return fini(t)


def o_seau(lait):
    t = Toile()
    M = ramp('#b8b8be')
    for y in range(5, 14):
        r = 4.5 - (y - 5) * 0.12
        for x in range(round(8 - r), round(8 + r) + 1):
            t.put(x, y, M[1] if x <= 8 - r + 0.5 else M[3] if x >= 8 + r - 0.5 else M[2])
    for x in range(4, 13):
        t.put(x, 5, ramp(lait)[3])
    t.ligne([(3, 5), (5, 2), (11, 2), (13, 5)], M[0])
    return fini(t)


def baratte_tex():
    t = Toile()
    B = ramp('#9a7040')
    for x in range(16):
        for y in range(16):
            t.put(x, y, (110, 110, 118) if y in (3, 12) else B[1 + (x % 4 == 0) + (y % 5 == 0)])
    return t


# =============================================================================
# LOT 5 : BOISSONS
# =============================================================================

def chope(biere, mousse='#f8f4e8'):
    """Chope de biere en bois cercle de fer, mousse au-dessus."""
    t = Toile()
    B = ramp('#9a6a3a')
    L = ramp(biere, ecart=0.2)
    for y in range(5, 15):
        for x in range(3, 11):
            t.put(x, y, B[1] if x == 3 else B[3] if x == 10 else B[2])
    for x in range(3, 11):
        t.put(x, 7, (120, 120, 128)); t.put(x, 12, (120, 120, 128))
    for x in range(4, 10):
        t.put(x, 5, L[3])
    M = ramp(mousse, ecart=0.1)
    t.forme(ellipse(6.5, 4, 4, 1.6), M)
    t.ligne([(11, 7), (13, 7), (13, 11), (11, 11)], B[1])
    return fini(t)


def bouteille(liquide, verre='#3a6a3a', etiquette=None, bouchon='#8a5a32'):
    t = Toile()
    V = ramp(verre, ecart=0.2)
    L = ramp(liquide, ecart=0.2)
    t.forme([(x, y) for x in range(5, 11) for y in range(7, 15)], V)
    t.forme([(x, y) for x in range(5, 11) for y in range(9, 15)], L)
    t.forme([(x, y) for x in range(7, 9) for y in range(3, 7)], V)
    t.put(7, 2, ramp(bouchon)[2]); t.put(8, 2, ramp(bouchon)[3])
    t.put(6, 8, (230, 240, 240))
    if etiquette:
        E = ramp(etiquette)
        for x in range(5, 11):
            for y in range(10, 13):
                t.put(x, y, E[2] if y != 11 else E[3])
    return fini(t)


def tonneau_face():
    t = Toile()
    B = ramp('#7a5030')
    for x in range(16):
        for y in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            t.put(x, y, (90, 90, 96) if 6.5 < d < 7.6 else B[2] if int(d) % 3 else B[1])
    t.put(7, 9, (60, 60, 66)); t.put(8, 9, (60, 60, 66)); t.put(7, 10, (40, 40, 44)); t.put(8, 10, (40, 40, 44))
    return t


def cuve_cote():
    t = Toile()
    B = ramp('#8a6038')
    for x in range(16):
        for y in range(16):
            t.put(x, y, (100, 100, 108) if y in (2, 13) else B[1] if x % 4 == 0 else B[2 + (y % 3 == 0)])
    return t
