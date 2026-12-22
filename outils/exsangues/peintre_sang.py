"""Matieres des Exsangues, ajoutees au peintre du bestiaire :
livide (peau morte, veines), aile (membrane decoupee), linceul (drap decoupe), outre (poche de sang eclairee), pieu (bois ensanglante)."""
import numpy as np
import formes_sang  # noqa: F401
import peintre
from texture import noise2

_face = peintre.face


def _bord(poly, X, Z):
    """(dedans, distances a chaque arete)"""
    dedans = np.zeros(X.shape, bool)
    ds = []
    n = len(poly)
    for i in range(n):
        (xa, za), (xb, zb) = poly[i], poly[(i + 1) % n]
        with np.errstate(divide='ignore', invalid='ignore'):
            c = ((za > Z) != (zb > Z)) & (X < (xb - xa) * (Z - za) / ((zb - za) or 1e-9) + xa)
        dedans ^= c
        L2 = (xb - xa) ** 2 + (zb - za) ** 2 or 1e-9
        t = np.clip(((X - xa) * (xb - xa) + (Z - za) * (zb - za)) / L2, 0, 1)
        ds.append(np.hypot(X - xa - t * (xb - xa), Z - za - t * (zb - za)))
    return dedans, ds


def face(c, f, w, h, pal, D):
    genre, base, opt = (tuple(pal[c.mat]) + ({},))[:3]
    if genre not in ('livide', 'aile', 'linceul', 'outre'):
        return _face(c, f, w, h, pal, D)
    base = np.array(base, float)
    c2 = np.array(opt.get('ton2', base * 0.65), float)
    veine = np.array(opt.get('veine', (120, 30, 40)), float)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = (yy + 0.5) / h
    cote = f in peintre.COTES
    alpha = np.full((h, w), 255.0)
    lum = np.zeros((h, w), bool)
    n = noise2(w, h, (c.seed * 13 + len(f)) % 2**31, 3.0 * D)
    n2 = noise2(w, h, (c.seed * 17 + 5) % 2**31, 1.2 * D)
    fil = np.abs(noise2(w, h, (c.seed * 23 + 3) % 2**31, 4.0 * D) - 0.5)
    if genre == 'livide':
        fil = np.abs(noise2(w, h, (c.seed * 23 + 3) % 2**31, 7.0 * D) - 0.5)
        val = (n - 0.5) * 0.24 + ((0.12 - gy * 0.26) if cote else (0.10 if f == 'up' else -0.2))
        col = np.repeat(base[None, None], h, 0).repeat(w, 1)
        m = noise2(w, h, (c.seed * 7) % 2**31, 3.5 * D)
        col = np.where((m > 0.62)[..., None], c2, col)
        if min(w, h) >= 3 * D:                                       # veines sous la peau, plis
            col = np.where(((fil < 0.016) & (n > 0.35))[..., None], col * 0.6 + veine * 0.4, col)
            val -= (np.sin(yy * 1.2 / D + n * 7) > 0.88) * 0.12
        if cote and h >= 4 * D:
            val += (yy < D) * 0.08 - (yy >= h - D) * 0.10
    elif genre == 'outre':
        r = np.hypot((xx + 0.5) / w * 2 - 1, (yy + 0.5) / h * 2 - 1)
        k = np.clip(1.15 - r * 0.8 + (n - 0.5) * 0.5, 0, 1)
        k = np.round(k * 6) / 6
        col = c2 * (1 - k[..., None]) + base * k[..., None]
        v = fil < 0.03
        col = np.where(v[..., None], c2 * 0.6, col)
        val = np.where((yy < D) & (n2 > 0.4), 0.25, 0.0)
        lum = (k > 0.45) & ~v
    else:
        X = (1 - (xx + 0.5) / w) * c.dims[0]
        Z = ((1 - (yy + 0.5) / h) if f == 'up' else (yy + 0.5) / h) * c.dims[1]
        dedans, ds = _bord(c.poly, X, Z)
        libre = np.full((h, w), 1e9)
        for i in c.libre:
            libre = np.minimum(libre, ds[i])
        g = noise2(w, h, (c.seed * 5 + 1) % 2**31, 1.6 * D)          # memes dechirures des deux faces
        g2 = noise2(w, h, (c.seed * 9 + 2) % 2**31, 4.0 * D)
        if f == 'down':
            g, g2 = g[::-1], g2[::-1]
        ech = float(opt.get('dechire', 2.4))
        dx, dz = X - c.veines[0], Z - c.veines[1]
        r = np.hypot(dx, dz)
        if genre == 'aile':
            ok = dedans & (libre > g * ech) & ~((g2 > 0.80) & (libre < 9 * ech) & (g > 0.35))
            t = np.clip(1 - libre / 10.0, 0, 1)                      # plus sombre et sanglant vers le bord
            col = base * (1 - t[..., None] * 0.75) + c2 * t[..., None] * 0.75
            ang = np.degrees(np.arctan2(dz, dx)) + (g2 - 0.5) * 9
            pas = float(opt.get('pas', 9))
            nerv = (np.abs((ang % pas) - pas / 2) * np.radians(1) * np.maximum(r, 1) < 0.34) & (r > 3)
            fin = (np.abs(noise2(w, h, (c.seed * 23 + 3) % 2**31, 3.0 * D) - 0.5) < 0.03)
            col = np.where(fin[..., None], col * 0.6 + veine * 0.4, col)
            col = np.where(nerv[..., None], col * 0.35 + veine * 0.65, col)
            val = (g2 - 0.5) * 0.3 + (np.sin(r * 0.5 + g2 * 5) * 0.05)
            val = val + ((libre < g * ech + 0.9) * 0.0 - (libre < g * ech + 0.6) * 0.25)
            if f == 'down':
                val = val - 0.06
        else:                                                        # drap : plis qui filent vers le bas
            ax = opt.get('plis', 1.0)
            dents = noise2(max(w, 2), max(h, 2), (c.seed * 3 + 7) % 2**31, 0.9 * D)[:h, :w]
            ok = dedans & (libre > (g * 0.6 + dents * 0.7) * ech * 1.8) & ~((g2 > 0.82) & (libre < 6 * ech))
            ang = np.arctan2(dz, dx)
            pli = np.sin(ang * max(6.0, 0.9 * max(c.dims)) * ax + g2 * 2.4)
            val = pli * 0.15 + (g - 0.5) * 0.12
            t = np.clip(1.1 - libre / float(opt.get('tache', 9)), 0, 1) * (0.55 + g2 * 0.9)
            t = np.round(np.clip(t, 0, 1) * 5) / 5
            col = base * (1 - t[..., None]) + c2 * t[..., None]
            trame = ((xx + yy) % 4 == 0)
            val = val - trame * 0.04
        alpha = np.where(ok, 255.0, 0.0)
        val = val + 0.02
    val = np.round(np.clip(val, -0.5, 0.45) / 0.05) * 0.05
    rgb = col * (1 + np.asarray(val)[..., None])
    rgb = rgb + np.clip(-val, 0, .5)[..., None] * np.array([4, -4, 22.0]) + np.clip(val, 0, .5)[..., None] * np.array([24, 12, -6.0])
    return np.clip(rgb, 0, 255), alpha, lum & (alpha > 0)


peintre.face = face
peindre = peintre.peindre

# ------------------------------------------------------------------ teintes communes de l'espece
PAL = {
    'peau': ('livide', (186, 176, 170), {'ton2': (158, 144, 146), 'veine': (104, 40, 66)}),
    'peau_s': ('livide', (126, 110, 118), {'ton2': (96, 80, 92), 'veine': (84, 22, 44)}),
    'chair': ('livide', (118, 34, 40), {'ton2': (84, 20, 30), 'veine': (180, 80, 74)}),
    'muscle': ('gueule', (112, 24, 32)),
    'os': ('os', (226, 214, 184), {'ton2': (188, 168, 132)}),
    'os_s': ('os', (158, 138, 114), {'ton2': (118, 96, 80)}),
    'dent': ('corne', (240, 230, 204)),
    'griffe': ('corne', (46, 34, 40)),
    'griffe_r': ('corne', (128, 24, 30)),
    'vide': ('uni', (18, 8, 14)),
    'gueule': ('gueule', (132, 18, 28)),
    'membrane': ('aile', (92, 32, 44), {'ton2': (36, 13, 24), 'veine': (164, 60, 62), 'dechire': 2.6}),
    'membrane_c': ('aile', (158, 112, 112), {'ton2': (96, 26, 38), 'veine': (120, 34, 48), 'dechire': 1.6}),
    'linceul': ('linceul', (172, 162, 144), {'ton2': (92, 26, 28), 'dechire': 2.6}),
    'linceul_s': ('linceul', (104, 94, 90), {'ton2': (50, 18, 24), 'dechire': 2.8}),
    'bande': ('tissu', (150, 138, 118), {'dechire': False}),
    'outre': ('outre', (255, 54, 40), {'ton2': (112, 8, 22)}),
    'sang': ('lueur', (236, 28, 30)),
    'oeil': ('oeil', (255, 206, 90)),
    'oeil_r': ('oeil', (255, 60, 40)),
    'fer': ('metal', (92, 84, 88), {'ton2': (124, 66, 46)}),
    'bois': ('bois', (104, 74, 52)),
    'bois_s': ('bois', (62, 42, 38)),
    'poil': ('poil', (44, 34, 42), {'ton2': (64, 48, 56)}),
    'poil_g': ('poil', (120, 108, 112), {'ton2': (90, 78, 86)}),
    'pierre': ('pierre', (96, 92, 104)),
    'cire': ('uni', (222, 208, 170)),
    'flamme': ('lueur', (255, 70, 40)),
}
