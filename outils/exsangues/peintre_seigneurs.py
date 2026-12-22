"""Etoffes des seigneurs vampires, ajoutees au peintre des Exsangues :
cape (drap decoupe a doublure et galon), dentelle (ajouree), brocart (damas ton sur ton), velours, cheveux, visage (peau lisse), laque (plates)."""
import numpy as np
import peintre_sang as PS
import peintre
from texture import noise2

_avant = peintre.face
GENRES = ('cape', 'dentelle', 'brocart', 'velours', 'cheveux', 'visage', 'laque', 'regard')


def _damas(xx, yy, D):
    """Palmettes en quinconce."""
    p = 5.0 * D
    j = np.floor(yy / p)
    x = (xx + (j % 2) * p / 2) % p / p * 2 - 1
    y = (yy % p) / p * 2 - 1
    r = np.abs(x) * 1.5 + np.abs(y)
    return (np.abs(r - 0.72) < 0.15) | ((np.abs(x) < 0.13) & (np.abs(y) < 0.38)) | (np.abs(np.abs(x) - 0.62) + np.abs(np.abs(y) - 0.78) < 0.18)


def face(c, f, w, h, pal, D):
    genre, base, opt = (tuple(pal[c.mat]) + ({},))[:3]
    if genre not in GENRES:
        return _avant(c, f, w, h, pal, D)
    base = np.array(base, float)
    c2 = np.array(opt.get('ton2', base * 0.65), float)
    fil = np.array(opt.get('fil', base * 1.4 + 14), float)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = (yy + 0.5) / h
    cote = f in peintre.COTES
    n = noise2(w, h, (c.seed * 13 + len(f)) % 2**31, 3.0 * D)
    bord = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    alpha = np.full((h, w), 255.0)
    lum = np.zeros((h, w), bool)
    col = np.repeat(base[None, None], h, 0).repeat(w, 1)
    if genre in ('cape', 'dentelle'):
        X = (1 - (xx + 0.5) / w) * c.dims[0]
        Z = ((1 - (yy + 0.5) / h) if f == 'up' else (yy + 0.5) / h) * c.dims[1]
        dedans, ds = PS._bord(c.poly, X, Z)
        libre = np.full((h, w), 1e9)
        for i in c.libre:
            libre = np.minimum(libre, ds[i])
        ang = np.arctan2(Z - c.veines[1], X - c.veines[0])
        r = np.hypot(X - c.veines[0], Z - c.veines[1])
        g = noise2(w, h, (c.seed * 9 + 2) % 2**31, 4.0 * D)
        if f == 'down':
            g = g[::-1]
        if genre == 'cape':
            dehors = f == 'down'
            col = np.where(dehors, 1, 0)[..., None] * base + (0 if dehors else 1) * c2
            pli = np.sin(ang * r.max() * float(opt.get('plis', 1.5)) + g * 1.6)
            val = pli * 0.17 + (g - 0.5) * 0.12
            ok = dedans
            if opt.get('use'):
                ok = ok & (libre > noise2(w, h, (c.seed * 5 + 1) % 2**31, 1.4 * D)[::1 if f == 'up' else -1] * float(opt['use']))
            if opt.get('fil') is not None:
                ga = (libre > 0.35) & (libre < 0.85) | (np.abs(libre - 1.6) < 0.3) & (np.sin(r * 2.2 + ang * 40) > 0)
                col = np.where(ga[..., None], fil, col)
        else:
            m = 1.5
            rx, rz = X % m / m * 2 - 1, (Z + (np.floor(X / m) % 2) * m / 2) % m / m * 2 - 1
            trou = (np.hypot(rx, rz) < 0.62) & ~((np.abs(rx) < 0.18) | (np.abs(rz) < 0.18))
            feston = libre < 0.55 + 0.4 * np.sin(ang * r.max() * 2.6)
            ok = dedans & ~(trou & (libre > 0.8)) & ~feston
            val = (g - 0.5) * 0.2 - (libre < 1.1) * -0.1
        alpha = np.where(ok, 255.0, 0.0)
    elif genre in ('brocart', 'velours'):
        val = np.sin(xx * 0.9 / D + n * 5) * 0.06 + ((0.08 - gy * 0.18) if cote else (0.08 if f == 'up' else -0.18)) + (n - 0.5) * 0.1
        if genre == 'brocart' and min(w, h) >= 3 * D:
            m = _damas(xx + c.seed % 7, yy, D)
            col = np.where(m[..., None], fil, col)
        elif min(w, h) >= 3 * D and opt.get('fil') is not None:
            g = bord < max(1, D // 3)
            col = np.where(g[..., None], fil, col)
    elif genre == 'cheveux':
        lg = h >= w if cote else (h >= w)
        tr, lo = (xx, yy) if lg else (yy, xx)
        ph = noise2(max(w, h), 1, (c.seed * 5 + 3) % 2**31, 1.3)[0]
        val = (ph[tr] - 0.5) * 0.55 + np.sin(tr * 2.1 + lo * 0.12) * 0.08
        bril = np.abs((lo + ph[tr] * 6) / max(w, h) - 0.32) < 0.09
        val = val + bril * 0.2 - (0.12 * gy if cote else 0)
        col = np.where((ph[tr] > 0.76)[..., None], c2, col)
    elif genre == 'visage':
        val = (n - 0.5) * 0.10 + ((0.07 - gy * 0.15) if cote else (0.05 if f == 'up' else -0.18))
    elif genre == 'laque':
        val = ((0.18 - gy * 0.36) if cote else (0.16 if f == 'up' else -0.22)) + (n - 0.5) * 0.1
        refl = np.abs((xx + yy * 0.5) / max(w, h) - 0.4) < 0.07
        val = val + refl * 0.22
        if min(w, h) >= 2 * D:
            b = bord < max(1, D // 2)
            col = np.where(b[..., None], fil, col)
    else:                                                          # regard : iris allume, pupille fendue, blanc rougi
        ix = np.abs((xx + 0.5) / w - 0.5)
        col = np.where((ix < 0.36)[..., None], base, np.array([214, 176, 170.0]))
        col = np.where((ix < 0.10)[..., None], np.array([24, 4, 8.0]), col)
        lum = (ix < 0.36) & (ix >= 0.10)
        val = 0.1 - gy * 0.2
    val = np.round(np.clip(val, -0.5, 0.45) / 0.05) * 0.05
    rgb = col * (1 + np.asarray(val)[..., None]) + np.clip(-val, 0, .5)[..., None] * np.array([0, -2, 20.0]) + np.clip(val, 0, .5)[..., None] * np.array([22, 12, 0.0])
    return np.clip(rgb, 0, 255), alpha, lum & (alpha > 0)


peintre.face = face
