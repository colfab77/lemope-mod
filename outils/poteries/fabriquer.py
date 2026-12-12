"""Lanternes, vases et poterie des tortues : modeles + textures, refaits de zero.

Usage (depuis la racine) :
    python3 outils/poteries/fabriquer.py            # ecrit les modeles et textures du mod
    python3 outils/poteries/fabriquer.py --apercu   # n'ecrit rien, fait juste /tmp/poteries/*.png
"""
import math
import os
import sys

import numpy as np

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
from atelier import Boite, octo, fabriquer, affichage, melange, couleur, cylindre, bruit, fbm  # noqa: E402

# ---------------------------------------------------------------- couleurs
TERRE = (186, 100, 64)
TERRE_SOMBRE = (150, 74, 46)
PEINT = (58, 34, 28)
CREME = (232, 210, 166)
TURQ = (46, 150, 142)
TURQ_CLAIR = (120, 210, 196)
OR = (222, 178, 70)
OR_SOMBRE = (156, 112, 40)
BOIS = (96, 64, 40)
BOIS_SOMBRE = (62, 40, 26)
PAPIER = (255, 216, 138)
PEAU = (104, 158, 72)
PEAU_SOMBRE = (64, 108, 46)
ECAILLE = (82, 126, 56)
ECAILLE_BORD = (44, 72, 32)
ECAILLE_CLAIR = (168, 176, 84)


def terre(P, graine=0):
    n = fbm(P, 0.35, graine)
    fin = bruit(P, 3.0, graine + 4)
    base = melange(TERRE, TERRE_SOMBRE, (n - 0.35) * 1.6)
    tour = 0.97 + 0.03 * np.sin(P[:, 1] * 2 * math.pi * 1.5)  # traces du tour de potier
    return base * (tour * (0.95 + 0.08 * fin))[:, None]


def glacure(P, c1=TURQ, c2=TURQ_CLAIR, graine=0):
    n = fbm(P, 0.5, graine + 11)
    base = melange(c1, c2, (n - 0.45) * 1.8)
    point = bruit(P, 4.0, graine + 21) > 0.86
    base[point] = base[point] * 0.8 + np.array(CREME) * 0.2
    return base


def bois(P, n, graine=0):
    ax = 0 if abs(n[0, 1]) > 0.5 else 1  # fil vertical sur les cotes, en long sur dessus/dessous
    q = P.copy()
    q[:, ax] *= 0.12
    v = fbm(q, 1.2, graine + 3)
    return melange(BOIS_SOMBRE, BOIS, 0.35 + v * 0.9)


def _ellipse(u, v, cx, cy, a, b, ang):
    c, s_ = math.cos(math.radians(ang)), math.sin(math.radians(ang))
    x, y = u - cx, v - cy
    return ((x * c + y * s_) / a) ** 2 + ((-x * s_ + y * c) / b) ** 2 < 1


def tortue_2d(u, v):
    """Silhouette de tortue vue de dessus (unites de bloc), tete vers +v.
    Renvoie 0 vide, 1 corps (tete, nageoires), 2 carapace, 3 bord de carapace, 4 ecaille centrale."""
    out = np.zeros(u.shape, int)
    corps = np.zeros(u.shape, bool)
    for sx in (-1, 1):
        corps |= _ellipse(u, v, sx * 1.25, 0.55, 0.78, 0.4, sx * 30)
        corps |= _ellipse(u, v, sx * 0.95, -0.9, 0.52, 0.34, -sx * 35)
    corps |= _ellipse(u, v, 0, 1.45, 0.42, 0.5, 0)
    corps |= (np.abs(u) < 0.18) & (v < -1.0) & (v > -1.6)
    out[corps] = 1
    r = (u / 1.15) ** 2 + (v / 1.05) ** 2
    out[r < 1] = 3
    out[r < 0.62] = 2
    centre = np.maximum(np.abs(u) * 0.87 + np.abs(v) * 0.5, np.abs(v)) < 0.36
    out[(r < 0.62) & centre] = 4
    return out


def motif_tortues(P, rayon, y0, nb=4, decal=0.0, taille=1.0):
    """Tortues peintes tout autour d'un pot (coordonnees deroulees)."""
    th, _ = cylindre(P)
    pas = 2 * math.pi / nb
    k = np.round((th - decal) / pas)
    u = (th - decal - k * pas) * rayon / taille
    v = (P[:, 1] - y0) / taille
    return tortue_2d(u, v)


def hexa(a, b, cote):
    """Grille hexagonale : (distance au bord de la cellule 0..1, identifiant de cellule)."""
    s3 = math.sqrt(3)
    q = (s3 / 3 * a - b / 3) / cote
    r = (2 / 3 * b) / cote
    x, z = q, r
    y = -x - z
    rx, ry, rz = np.round(x), np.round(y), np.round(z)
    dx, dy, dz = np.abs(rx - x), np.abs(ry - y), np.abs(rz - z)
    m1 = (dx > dy) & (dx > dz)
    rx = np.where(m1, -ry - rz, rx)
    m2 = ~m1 & (dy > dz)
    ry = np.where(m2, -rx - rz, ry)
    rz = np.where(~m1 & ~m2, -rx - ry, rz)
    fx, fz = x - rx, z - rz
    fy = -fx - fz
    d = np.maximum(np.maximum(np.abs(fx), np.abs(fy)), np.abs(fz)) * 2  # 0 au centre, 1 au bord
    return d, rx * 7 + rz * 13


# ================================================================ LANTERNE DE TORTUE
def lanterne_tortue():
    B = []
    # petites pattes de tortue aux quatre coins
    for x0 in (3.4, 11.1):
        for z0 in (3.4, 11.1):
            B.append(Boite((x0, 0, z0), (x0 + 1.5, 1.2, z0 + 1.5), 'peau'))
    B.append(Boite((4, 0.6, 4), (12, 1.8, 12), 'bois'))  # socle
    B.append(Boite((4.5, 1.8, 4.5), (11.5, 2.6, 11.5), 'bois'))
    for x0 in (4.5, 10.5):
        for z0 in (4.5, 10.5):
            B.append(Boite((x0, 2.6, z0), (x0 + 1, 10.4, z0 + 1), 'bois'))
    B.append(Boite((5.2, 2.6, 5.2), (10.8, 10.4, 10.8), 'papier', ombre=False))
    B.append(Boite((4.5, 10.4, 4.5), (11.5, 11.2, 11.5), 'bois'))
    # carapace en toit
    B.append(Boite((3.6, 11.2, 3.6), (12.4, 12.2, 12.4), 'carapace_bord'))
    B += octo(8, 8, 4.0, 3.2, 12.2, 13.4, 'carapace')
    B += octo(8, 8, 3.0, 2.2, 13.4, 14.4, 'carapace')
    B += octo(8, 8, 1.8, 1.2, 14.4, 15.0, 'carapace')
    # tete, queue et anneau
    B.append(Boite((7, 11.4, 2.4), (9, 13.2, 3.8), 'tete'))
    B.append(Boite((7.5, 11.6, 3.8), (8.5, 12.6, 4.4), 'peau'))
    B.append(Boite((7.6, 11.5, 12.4), (8.4, 12.1, 13.3), 'peau'))
    B.append(Boite((7.4, 15.0, 7.4), (8.6, 15.6, 8.6), 'bois'))
    B.append(Boite((7.7, 15.6, 7.0), (8.3, 16.0, 9.0), 'anneau'))

    def carapace(P, n, bt):
        d, cell = hexa(P[:, 0] - 8, P[:, 2] - 8, 1.9)
        h = (cell * 0.618) % 1
        base = melange(ECAILLE, ECAILLE_CLAIR, 0.1 + 0.15 * h + 0.4 * (1 - d) ** 2)
        base *= (0.94 + 0.08 * fbm(P, 1.2, 5))[:, None]
        base[d > 0.84] = np.array(ECAILLE_BORD)
        return base

    def carapace_bord(P, n, bt):
        th, _ = cylindre(P)
        k = np.floor((th + math.pi) / (2 * math.pi) * 16)
        base = np.where((k % 2 == 0)[:, None], couleur(ECAILLE, len(P)), couleur(ECAILLE_CLAIR, len(P)) * 0.85)
        sep = ((th + math.pi) / (2 * math.pi) * 16) % 1 < 0.12
        base[sep] = np.array(ECAILLE_BORD)
        return base * (0.92 + 0.12 * fbm(P, 1.4, 8))[:, None]

    def peau(P, n, bt):
        tache = bruit(P, 2.2, 31) > 0.62
        base = couleur(PEAU, len(P)) * (0.92 + 0.12 * bruit(P, 3.0, 4))[:, None]
        base[tache] = np.array(PEAU_SOMBRE)
        return base

    def tete(P, n, bt):
        base = peau(P, n, bt)
        oeil = (np.abs(P[:, 1] - 12.6) < 0.3) & (np.abs(np.abs(P[:, 0] - 8) - 0.75) < 0.3) & (P[:, 2] < 3.3)
        oeil |= (np.abs(P[:, 1] - 12.6) < 0.3) & (np.abs(P[:, 2] - 3.0) < 0.3) & (np.abs(np.abs(P[:, 0] - 8) - 1.0) < 0.02)
        base[oeil] = (20, 22, 16)
        bouche = (np.abs(P[:, 1] - 11.75) < 0.2) & (P[:, 2] < 2.45) & (np.abs(P[:, 0] - 8) < 0.8)
        base[bouche] = np.array(PEAU_SOMBRE) * 0.7
        return base

    def papier(P, n, bt):
        # papier qui brille, plus clair au centre, croisillons de bois
        ax = 0 if abs(n[0, 2]) > 0.5 else 2
        h = P[:, ax] - 8
        c = 1 - np.clip(np.hypot(h / 3.2, (P[:, 1] - 6.5) / 4.5), 0, 1) ** 2
        base = melange((236, 150, 62), PAPIER, 0.35 + 0.65 * c)
        base = base * (0.96 + 0.06 * fbm(P, 2.0, 2))[:, None]
        croix = (np.abs(h) < 0.25) | (np.abs(P[:, 1] - 6.5) < 0.25)
        if abs(n[0, 1]) > 0.5:
            croix = np.zeros(len(P), bool)
        base[croix] = np.array(BOIS_SOMBRE)
        # petite tortue en ombre chinoise sur la face avant et arriere
        if abs(n[0, 2]) > 0.5:
            t = tortue_2d((P[:, 0] - 8) * 1.0, (P[:, 1] - 4.3) * 1.0)
            t[t == 2] = 0
            base[(t > 0) & ~croix] = base[(t > 0) & ~croix] * 0.55 + np.array((120, 70, 30)) * 0.45
        return base

    def anneau(P, n, bt):
        return couleur((70, 70, 76), len(P)) * (0.9 + 0.2 * bruit(P, 4, 2))[:, None]

    mats = {'bois': lambda P, n, bt: bois(P, n), 'peau': peau, 'tete': tete, 'papier': papier,
            'carapace': carapace, 'carapace_bord': carapace_bord, 'anneau': anneau}
    return B, mats


# ================================================================ PETITE LANTERNE (BOIS)
def lanterne_bois():
    B = []
    B.append(Boite((5, 0, 5), (11, 0.8, 11), 'bois'))
    for x0 in (5, 10.2):
        for z0 in (5, 10.2):
            B.append(Boite((x0, 0.8, z0), (x0 + 0.8, 8.4, z0 + 0.8), 'bois'))
    B.append(Boite((5.5, 0.8, 5.5), (10.5, 8.4, 10.5), 'papier', ombre=False))
    B.append(Boite((4.8, 8.4, 4.8), (11.2, 9.2, 11.2), 'bois'))
    # toit a pans de tuiles turquoise, bords releves
    B.append(Boite((4.2, 9.2, 4.2), (11.8, 9.8, 11.8), 'tuile'))
    B.append(Boite((5.4, 9.8, 5.4), (10.6, 10.4, 10.6), 'tuile'))
    B.append(Boite((6.6, 10.4, 6.6), (9.4, 10.9, 9.4), 'tuile'))
    B.append(Boite((7.5, 10.9, 7.5), (8.5, 11.6, 8.5), 'or'))

    def papier(P, n, bt):
        ax = 0 if abs(n[0, 2]) > 0.5 else 2
        h = P[:, ax] - 8
        c = 1 - np.clip(np.hypot(h / 2.6, (P[:, 1] - 4.6) / 3.8), 0, 1) ** 2
        base = melange((232, 140, 58), PAPIER, 0.3 + 0.7 * c)
        base = base * (0.96 + 0.06 * fbm(P, 2.0, 7))[:, None]
        if abs(n[0, 1]) > 0.5:
            return base
        traits = (np.abs(P[:, 1] - 2.4) < 0.22) | (np.abs(P[:, 1] - 6.9) < 0.22)
        base[traits] = np.array(BOIS_SOMBRE)
        t = tortue_2d(h * 1.15, (P[:, 1] - 4.6) * 1.15)
        m = ((t == 1) | (t == 3) | (t == 4)) & ~traits
        base[m] = base[m] * 0.5 + np.array((116, 64, 28)) * 0.5
        return base

    def tuile(P, n, bt):
        base = glacure(P, (38, 128, 122), (86, 186, 170), 3)
        if abs(n[0, 1]) > 0.5:
            r = np.maximum(np.abs(P[:, 0] - 8), np.abs(P[:, 2] - 8))
            base[(r * 2.5) % 1 < 0.22] *= 0.7
        return base

    def or_(P, n, bt):
        return melange(OR_SOMBRE, OR, 0.5 + 0.5 * bruit(P, 3, 1))

    mats = {'bois': lambda P, n, bt: bois(P, n, 4), 'papier': papier, 'tuile': tuile, 'or': or_}
    return B, mats


# ================================================================ PETIT VASE (AVEC TORTUE)
def vase_tortue():
    B = []
    B += octo(8, 8, 2.2, 1.6, 0, 1, 'terre')
    B += octo(8, 8, 3.2, 2.4, 1, 2.2, 'terre')
    B += octo(8, 8, 4.0, 3.0, 2.2, 7.4, 'corps')
    B += octo(8, 8, 3.2, 2.3, 7.4, 8.8, 'terre')
    B.append(Boite((6.4, 8.8, 6.4), (9.6, 10.8, 9.6), 'col'))
    B += octo(8, 8, 2.2, 1.6, 10.8, 11.8, 'levre')

    def corps(P, n, bt):
        base = terre(P, 2)
        y = P[:, 1]
        bande = (np.abs(y - 2.7) < 0.3) | (np.abs(y - 6.9) < 0.3)
        base[bande] = np.array(PEINT)
        t = motif_tortues(P, 4.0, 4.6, nb=4, taille=1.1)
        base[t == 1] = np.array(PEINT)
        base[t == 3] = np.array(PEINT)
        base[t == 2] = np.array(CREME)
        base[t == 4] = np.array((206, 124, 70))
        if abs(n[0, 1]) > 0.5:
            base = terre(P, 2)
        return base

    def terre_m(P, n, bt):
        base = terre(P, 1)
        if abs(n[0, 1]) < 0.5:
            th, _ = cylindre(P)
            pois = (np.abs(((th / (2 * math.pi) * 16) % 1) - 0.5) < 0.18) & (np.abs(P[:, 1] - 8.1) < 0.28)
            base[pois] = np.array(CREME)
        return base

    def col(P, n, bt):
        base = glacure(P, graine=4)
        if abs(n[0, 1]) > 0.5:
            base[:] = np.array((40, 26, 20))  # interieur sombre
        return base

    def levre(P, n, bt):
        base = glacure(P, graine=6)
        if n[0, 1] > 0.5:
            r = np.maximum(np.abs(P[:, 0] - 8), np.abs(P[:, 2] - 8))
            base[r < 1.4] = np.array((40, 26, 20))
        return base

    return B, {'terre': terre_m, 'corps': corps, 'col': col, 'levre': levre}


# ================================================================ PETIT VASE (SANS TORTUE) : jarre a anses
def vase_sans():
    B = []
    B += octo(8, 8, 2.6, 2.0, 0, 0.8, 'terre')
    B += octo(8, 8, 3.6, 2.8, 0.8, 2.0, 'glace_bas')
    B += octo(8, 8, 4.0, 3.2, 2.0, 6.6, 'glace')
    B += octo(8, 8, 3.4, 2.6, 6.6, 8.0, 'glace')
    B.append(Boite((6, 8.0, 6), (10, 9.4, 10), 'col'))
    B += octo(8, 8, 2.6, 2.0, 9.4, 10.4, 'levre')
    # deux petites anses
    for sx in (-1, 1):
        x0 = 8 + sx * 4.0
        xa, xb = (x0, x0 + 0.9) if sx > 0 else (x0 - 0.9, x0)
        B.append(Boite((xa, 5.0, 7.4), (xb, 8.6, 8.6), 'anse'))
        xa2, xb2 = (8 + 2.0, xa) if sx > 0 else (xb, 8 - 2.0)
        B.append(Boite((xa2, 8.6, 7.4), (xb2, 9.3, 8.6), 'anse'))

    def glace(P, n, bt):
        y = P[:, 1]
        base = glacure(P, (40, 96, 150), (96, 160, 206), 9)
        # coulures de la glacure sur la terre en bas
        limite = 2.6 + 0.9 * fbm(P * np.array([1, 0, 1]), 0.9, 12)
        base[y < limite] = terre(P[y < limite], 3)
        if abs(n[0, 1]) < 0.5:
            th, _ = cylindre(P)
            vague = np.abs(y - (5.0 + 0.45 * np.sin(th * 8))) < 0.28
            base[vague & (y >= limite)] = np.array(CREME)
            base[(np.abs(y - 3.6) < 0.18) & (y >= limite)] = np.array((24, 52, 92))
        return base

    def col(P, n, bt):
        if n[0, 1] > 0.5:
            return couleur((34, 24, 20), len(P))
        return glacure(P, (40, 96, 150), (96, 160, 206), 10)

    def levre(P, n, bt):
        base = melange(OR_SOMBRE, OR, 0.4 + 0.6 * bruit(P, 3, 7))
        if n[0, 1] > 0.5:
            r = np.maximum(np.abs(P[:, 0] - 8), np.abs(P[:, 2] - 8))
            base[r < 1.5] = np.array((34, 24, 20))
        return base

    mats = {'terre': lambda P, n, bt: terre(P, 5), 'glace_bas': glace, 'glace': glace, 'col': col,
            'levre': levre, 'anse': lambda P, n, bt: melange(OR_SOMBRE, OR, 0.4 + 0.6 * bruit(P, 3, 2))}
    return B, mats


# ================================================================ POTERIE DE LA REINE (grande amphore)
def poterie_reine():
    B = []
    B += octo(8, 8, 2.8, 2.0, 0, 1, 'or')
    B += octo(8, 8, 3.6, 2.6, 1, 2.4, 'turq')
    B += octo(8, 8, 4.8, 3.6, 2.4, 4.4, 'turq')
    B += octo(8, 8, 5.8, 4.4, 4.4, 13.0, 'ventre')
    B += octo(8, 8, 4.8, 3.6, 13.0, 15.0, 'epaule')
    B += octo(8, 8, 2.4, 1.8, 15.0, 19.0, 'col')
    B += octo(8, 8, 3.2, 2.4, 19.0, 20.4, 'or')
    B += octo(8, 8, 2.8, 2.0, 20.4, 21.4, 'turq')
    B += octo(8, 8, 1.8, 1.2, 21.4, 22.4, 'turq')
    # couronne sur le couvercle
    B.append(Boite((7.0, 22.4, 7.0), (9.0, 23.2, 9.0), 'or'))
    for dx, dz in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
        B.append(Boite((8 + dx * 0.75 - 0.25, 23.2, 8 + dz * 0.75 - 0.25),
                       (8 + dx * 0.75 + 0.25, 24.0, 8 + dz * 0.75 + 0.25), 'or'))
    B.append(Boite((7.6, 23.2, 7.6), (8.4, 23.8, 8.4), 'gemme'))
    # anses en tete de tortue
    for sx in (-1, 1):
        xo = 8 + sx * 5.8
        xa, xb = sorted((xo, xo + sx * 1.0))
        B.append(Boite((xa, 9.0, 7.3), (xb, 14.6, 8.7), 'anse'))
        xa2, xb2 = sorted((8 + sx * 2.4, xo + sx * 1.0))
        B.append(Boite((xa2, 14.6, 7.3), (xb2, 15.6, 8.7), 'anse'))
        xa3, xb3 = sorted((xo + sx * 1.0, xo + sx * 1.8))
        B.append(Boite((xa3, 14.4, 7.4), (xb3, 15.8, 8.6), 'tete'))

    def or_(P, n, bt):
        base = melange(OR_SOMBRE, OR, 0.45 + 0.6 * fbm(P, 1.5, 3))
        base[bruit(P, 5, 9) > 0.85] = (255, 232, 150)
        return base

    def turq(P, n, bt):
        return glacure(P, graine=1)

    def ventre(P, n, bt):
        y = P[:, 1]
        base = terre(P, 7)
        if abs(n[0, 1]) > 0.5:
            return glacure(P, graine=2)
        th, _ = cylindre(P)
        # bandes d'or
        for yb in (4.85, 12.3):
            base[np.abs(y - yb) < 0.32] = or_(P[np.abs(y - yb) < 0.32], n, bt)
        # frise de carapaces sous la bande haute
        dh, _ = hexa(th * 5.6, y - 11.2, 0.62)
        frise = (y > 10.4) & (y < 11.9)
        base[frise] = np.array(PEINT)
        m = frise & (dh < 0.62)
        base[m] = np.array(CREME)
        # grandes tortues couronnees sur le ventre
        t = motif_tortues(P, 5.6, 7.5, nb=4, decal=0.0, taille=1.5)
        base[(t == 1) | (t == 3)] = np.array(PEINT)
        base[t == 2] = np.array(TURQ)
        base[t == 4] = np.array(TURQ_CLAIR)
        # petites couronnes au-dessus des tortues
        k = np.round(th / (math.pi / 2))
        u = (th - k * math.pi / 2) * 5.6
        cour = (y > 9.55) & (y < 9.85) & (np.abs(u) < 0.6)
        cour |= (y >= 9.85) & (y < 10.3) & (np.abs(np.abs(u) - 0.5) < 0.12)
        cour |= (y >= 9.85) & (y < 10.3) & (np.abs(u) < 0.12)
        base[cour] = or_(P[cour], n, bt)
        # petits points creme entre les tortues
        u2 = (th - (k + 0.5) * math.pi / 2) * 5.6
        pts = (np.abs(u2) % 1.0 < 0.0) | ((np.abs(y - 7.2) < 0.3) & (np.abs(u2 - np.round(u2)) < 0.25) & (np.abs(u2) < 1.6))
        base[pts & (t == 0)] = np.array(CREME)
        return base

    def epaule(P, n, bt):
        y = P[:, 1]
        base = glacure(P, graine=3)
        limite = 13.0 + 0.7 * fbm(P * np.array([1, 0, 1]), 1.1, 14)  # coulures de glacure
        bas = y < limite
        base[bas] = terre(P[bas], 7)
        return base

    def col(P, n, bt):
        base = glacure(P, graine=5)
        y = P[:, 1]
        th, _ = cylindre(P)
        if abs(n[0, 1]) < 0.5:
            zig = np.abs(y - (17.0 + 0.6 * np.abs(((th * 6 / math.pi) % 2) - 1) * 2 - 0.6)) < 0.22
            base[zig] = or_(P[zig], n, bt)
        return base

    def anse(P, n, bt):
        return or_(P, n, bt)

    def tete(P, n, bt):
        base = couleur(PEAU, len(P)) * (0.9 + 0.15 * bruit(P, 3, 4))[:, None]
        oeil = (np.abs(P[:, 1] - 15.3) < 0.22) & (np.abs(np.abs(P[:, 2] - 8) - 0.6) < 0.05)
        base[oeil] = (18, 20, 14)
        return base

    def gemme(P, n, bt):
        return melange((150, 20, 50), (240, 80, 110), bruit(P, 4, 3))

    return B, {'or': or_, 'turq': turq, 'ventre': ventre, 'epaule': epaule, 'col': col, 'anse': anse,
               'tete': tete, 'gemme': gemme}


OBJETS = [
    # (nom du bloc, modele custom, texture, fonction, nom affiche)
    ('lantern', 'lantern_tortue', 'texture_lantern_tortue', lanterne_tortue, 'Lanterne de tortue', affichage(0.62)),
    ('lanternbois', 'lantern_bois', 'texture_lantern_bois', lanterne_bois, 'Petite lanterne de tortue',
     affichage(0.8, 1.2)),
    ('vasetortuepetit', 'vase_tortue_petit', 'texture_vase_tortue_petit', vase_tortue, 'Petit vase des tortues',
     affichage(0.8, 1.6)),
    ('vasepetitsanstortue', 'vase_petit_tortue', 'texture_vase_tortue_petit_sans', vase_sans, 'Jarre des tortues',
     affichage(0.8, 1.8)),
    ('poterietributtortuereine', 'poterie_des_tortues_reine', 'texture_poterie_des_tortues_reine', poterie_reine,
     'Poterie de la reine des tortues', affichage(0.42, -1.7)),
]


def tout(ecrire=True, dossier=None):
    res = []
    for bloc, modele, texture, f, nom, aff in OBJETS:
        B, mats = f()
        q, img = fabriquer(modele, texture, B, mats, S=4, ecrire=ecrire, dossier=dossier, display=aff)
        res.append((bloc, nom, q, img))
    return res


if __name__ == '__main__':
    apercu = '--apercu' in sys.argv
    os.makedirs('/tmp/poteries', exist_ok=True)
    tout(ecrire=not apercu, dossier='/tmp/poteries')
    print('ok')
