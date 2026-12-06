"""Repeint les textures des armes (modeles JSON Blockbench) comme une fonction 3D.

Les UV des modeles JSON sont dans l'espace 0-16, independant de la taille de l'image :
on peut donc agrandir la texture (64 -> 256) sans toucher au modele, et peindre
chaque texel selon sa position 3D sur l'arme (matiere, usure, fil de la lame, runes).
"""
import json
import math
import os

import numpy as np
from PIL import Image, ImageFilter

ICI = os.path.dirname(os.path.abspath(__file__))
RACINE = os.path.abspath(os.path.join(ICI, '..', '..'))
ASSETS = os.path.join(RACINE, 'src/main/resources/assets/lemopemodv2')


def rx(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])


def ry(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])


def rz(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


COINS = {
    'north': lambda a, b: [(b[0], b[1], a[2]), (a[0], b[1], a[2]), (a[0], a[1], a[2]), (b[0], a[1], a[2])],
    'south': lambda a, b: [(a[0], b[1], b[2]), (b[0], b[1], b[2]), (b[0], a[1], b[2]), (a[0], a[1], b[2])],
    'west': lambda a, b: [(a[0], b[1], a[2]), (a[0], b[1], b[2]), (a[0], a[1], b[2]), (a[0], a[1], a[2])],
    'east': lambda a, b: [(b[0], b[1], b[2]), (b[0], b[1], a[2]), (b[0], a[1], a[2]), (b[0], a[1], b[2])],
    'up': lambda a, b: [(a[0], b[1], a[2]), (b[0], b[1], a[2]), (b[0], b[1], b[2]), (a[0], b[1], b[2])],
    'down': lambda a, b: [(a[0], a[1], b[2]), (b[0], a[1], b[2]), (b[0], a[1], a[2]), (a[0], a[1], a[2])],
}


class Face:
    pass


def faces_modele(chemin):
    d = json.load(open(chemin))
    out = []
    for i, e in enumerate(d['elements']):
        a, b = e['from'], e['to']
        R, o = np.eye(3), np.zeros(3)
        if 'rotation' in e:
            r = e['rotation']
            R = {'x': rx, 'y': ry, 'z': rz}[r['axis']](math.radians(r['angle']))
            o = np.array(r['origin'], float)
        taille = np.array(b, float) - np.array(a, float)
        for nom, f in e.get('faces', {}).items():
            F = Face()
            F.elem, F.nom, F.taille = i, nom, taille
            F.coins = np.array([R @ (np.array(q, float) - o) + o for q in COINS[nom](a, b)])
            n = np.cross(F.coins[1] - F.coins[0], F.coins[3] - F.coins[0])
            F.normale = n / (np.linalg.norm(n) + 1e-9)
            F.uv = f['uv']
            F.rot = f.get('rotation', 0)
            F.centre_elem = R @ ((np.array(a) + np.array(b)) / 2 - o) + o
            out.append(F)
    return d, out


# ---------------------------------------------------------------- bruit
def _hash3(ix, iy, iz, graine):
    h = (ix * 374761393 + iy * 668265263 + iz * 2147483647 + graine * 144665) & 0xFFFFFFFF
    h = ((h ^ (h >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((h ^ (h >> 16)) & 0xFFFF) / 65535.0


def bruit(P, echelle, graine=0):
    """Bruit de valeur 3D (0..1) aux points P (N,3)."""
    Q = P * echelle
    i = np.floor(Q).astype(np.int64)
    f = Q - i
    f = f * f * (3 - 2 * f)
    tot = 0
    for dx in (0, 1):
        for dy in (0, 1):
            for dz in (0, 1):
                w = (f[:, 0] if dx else 1 - f[:, 0]) * (f[:, 1] if dy else 1 - f[:, 1]) * (f[:, 2] if dz else 1 - f[:, 2])
                tot = tot + w * _hash3(i[:, 0] + dx, i[:, 1] + dy, i[:, 2] + dz, graine)
    return tot


def fbm(P, echelle, graine=0, octaves=3):
    t, a, s = 0, 0.5, 0
    for k in range(octaves):
        t = t + a * bruit(P, echelle * (2 ** k), graine + k * 17)
        s += a
        a *= 0.5
    return t / s


# ---------------------------------------------------------------- silhouette (plan de l'arme)
class Silhouette:
    """Occupation de l'arme projetee sur un plan (axes a, b), et distance au bord."""

    def __init__(self, faces, axes=(0, 2), res=8, marge=4):
        self.axes, self.res = axes, res
        pts = np.concatenate([f.coins for f in faces])
        self.lo = pts[:, list(axes)].min(0) - marge / res
        hi = pts[:, list(axes)].max(0) + marge / res
        W, H = ((hi - self.lo) * res).astype(int) + 1
        img = Image.new('L', (int(W), int(H)), 0)
        from PIL import ImageDraw
        d = ImageDraw.Draw(img)
        for f in faces:
            q = [tuple((c[list(axes)] - self.lo) * res) for c in f.coins]
            d.polygon(q, fill=255)
        self.occ = img
        # distance au bord (en texels de la grille) par erosions successives
        dist = np.zeros((int(H), int(W)), float)
        cur = img
        for k in range(1, 40):
            arr = np.array(cur) > 0
            if not arr.any():
                break
            dist[arr] = k
            cur = cur.filter(ImageFilter.MinFilter(3))
        self.dist = dist / res

    def distance(self, P):
        a = ((P[:, self.axes[0]] - self.lo[0]) * self.res).astype(int)
        b = ((P[:, self.axes[1]] - self.lo[1]) * self.res).astype(int)
        a = np.clip(a, 0, self.dist.shape[1] - 1)
        b = np.clip(b, 0, self.dist.shape[0] - 1)
        return self.dist[b, a]


# ---------------------------------------------------------------- peinture
def peindre(chemin_modele, matiere, taille=256, contour=0.8):
    """matiere(P, N, F, s, t) -> (rgb (n,3), alpha (n,)) ; renvoie l'image RGBA."""
    d, faces = faces_modele(chemin_modele)
    img = np.zeros((taille, taille, 4), np.uint8)
    k = taille / 16.0
    for F in faces:
        u1, v1, u2, v2 = [c * k for c in F.uv]
        x0, x1 = int(round(min(u1, u2))), int(round(max(u1, u2)))
        y0, y1 = int(round(min(v1, v2))), int(round(max(v1, v2)))
        if x1 <= x0 or y1 <= y0:
            continue
        ys, xs = np.mgrid[y0:y1, x0:x1]
        u = xs.ravel() + 0.5
        v = ys.ravel() + 0.5
        s = (u - u1) / (u2 - u1) if u2 != u1 else np.zeros_like(u)
        t = (v - v1) / (v2 - v1) if v2 != v1 else np.zeros_like(v)
        r = (F.rot // 90) % 4
        for _ in range(r):  # rotation de la face : on tourne (s, t) dans l'autre sens
            s, t = t, 1 - s
        C = F.coins
        P = ((1 - s)[:, None] * (1 - t)[:, None] * C[0] + s[:, None] * (1 - t)[:, None] * C[1]
             + s[:, None] * t[:, None] * C[2] + (1 - s)[:, None] * t[:, None] * C[3])
        rgb, alpha = matiere(P, F.normale, F, s, t)
        # leger biseau : bord de chaque face un peu plus sombre (lisibilite des volumes)
        nx, ny = x1 - x0, y1 - y0
        bord = np.zeros(len(u), bool)
        if nx >= 3 and ny >= 3:
            bx = (xs.ravel() == x0) | (xs.ravel() == x1 - 1)
            by = (ys.ravel() == y0) | (ys.ravel() == y1 - 1)
            bord = bx | by
        rgb = np.where(bord[:, None], rgb * contour, rgb)
        img[ys.ravel(), xs.ravel(), :3] = np.clip(rgb, 0, 255).astype(np.uint8)
        img[ys.ravel(), xs.ravel(), 3] = alpha
    return Image.fromarray(img, 'RGBA'), faces


# ---------------------------------------------------------------- matieres
def melange(a, b, m):
    m = np.clip(m, 0, 1)[:, None]
    return np.array(a, float) * (1 - m) + np.array(b, float) * m


def os_(P, graine=0, vieux=0.0, fissures=True):
    n = fbm(P, 0.9, graine)
    fin = bruit(P, 6.0, graine + 3)
    base = melange((222, 212, 186), (168, 150, 112), np.clip((n - 0.35) * 2.2 + vieux, 0, 1))
    base = base * (0.96 + 0.08 * fin[:, None])
    fissure = (np.abs(fbm(P, 1.4, graine + 9, 2) - 0.5) < 0.012) & fissures
    base = np.where(fissure[:, None], base * 0.55, base)
    return base


def fer_noir(P, graine=0, rouille=0.25):
    n = fbm(P, 1.1, graine + 5)
    fin = bruit(P, 4.0, graine + 1)
    base = np.array((58, 56, 64), float) * (0.92 + 0.16 * fin[:, None])
    r = np.clip((n - (0.75 - rouille)) * 4, 0, 1)
    base = base * (1 - r[:, None]) + np.array((112, 62, 36), float) * r[:, None] * (0.8 + 0.4 * fin[:, None])
    rayure = (bruit(P * np.array([1, 1, 0.15]), 6.0, graine + 7) > 0.9)
    base = np.where(rayure[:, None], base * 1.35, base)
    return base


def acier_fil(base, dist, largeur=0.45, couleur=(196, 198, 208)):
    """Eclaircit le fil de la lame pres du bord de la silhouette."""
    m = np.clip(1 - dist / largeur, 0, 1) ** 0.7
    return melange(base, couleur, m * 0.9) if base.ndim == 2 else base


def cuir(P, axe=2, graine=0):
    tour = (P[:, axe] * 2.6 + (P[:, 0] + P[:, 1]) * 0.9) % 1.0
    base = np.array((70, 44, 30), float) * (0.92 + 0.16 * bruit(P, 3, graine)[:, None])
    sillon = tour < 0.22
    return np.where(sillon[:, None], base * 0.5, base)


def bois_sombre(P, axe=2, graine=0):
    g = np.sin(P[:, axe] * 0.6 + fbm(P * np.array([4, 4, 0.3]), 1.0, graine) * 12)
    base = np.array((64, 44, 32), float) * (0.85 + 0.12 * g[:, None])
    return base * (0.9 + 0.2 * bruit(P, 6, graine + 1)[:, None])


def rune(P, graine=0):
    f = bruit(P, 3.0, graine)
    return melange((176, 18, 34), (255, 120, 104), f)


def sang_seche(base, P, graine=0, dose=0.3):
    n = fbm(P, 1.6, graine + 21)
    m = np.clip((n - (0.72 - dose)) * 5, 0, 1) * 0.85
    return melange(base, (86, 14, 18), m)
