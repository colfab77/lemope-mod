"""Matieres des armes et outils de givrelithe (prefixe 'g_'), assorties a l'armure :
acier noir gele a liseres d'argent, glace claire, veine en zigzag qui luit (celle de l'epee d'origine)."""
import os
import sys

import numpy as np

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'chevaliers'))
import matieres_chevaliers  # noqa: E402,F401  (branche les peintres precedents)
import dense2  # noqa: E402
import texture  # noqa: E402
from texture import noise2  # noqa: E402

_avant = texture.paint_face
COULEURS = {'g_acier': (44, 56, 82), 'g_argent': (168, 186, 206), 'g_borde': (38, 48, 72), 'g_lame': (112, 184, 226),
            'g_coeur': (26, 74, 140), 'g_cristal': (86, 176, 232), 'g_gemme': (120, 214, 255), 'g_bois': (54, 48, 58),
            'g_cuir': (40, 52, 84), 'g_poil': (214, 222, 232)}
for _n, _c in COULEURS.items():
    texture.PAL[_n] = _c
    dense2.FIN[_n] = 4
LUEUR = np.array((150, 232, 255), float)
CLAIR = np.array((232, 250, 255), float)
PROFOND = np.array((24, 72, 138), float)
ARGENT = np.array(COULEURS['g_argent'], float)


def paint_face(img, glow, c, f, u, v, w, h):
    if c.mat not in COULEURS:
        return _avant(img, glow, c, f, u, v, w, h)
    mat, base = c.mat, np.array(COULEURS[c.mat], float)
    rng = np.random.RandomState((c.seed * 11 + sum(ord(x) for x in f) * 17) % 2 ** 31)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    n1, n2 = noise2(w, h, c.seed * 13 + 1, 5), rng.rand(h, w)
    cote = f not in ('up', 'down')
    plat = f in ('east', 'west')
    col = np.repeat(base[None, None], h, 0).repeat(w, 1)
    ombre = 1 + (n1 - 0.5) * 0.14 + (n2 - 0.5) * 0.05
    lum = np.zeros((h, w), bool)
    petit = min(w, h)
    if mat in ('g_acier', 'g_borde'):
        ombre = ombre + ((0.22 - gy * 0.4) if cote else 0.2 if f == 'up' else -0.3)
        if petit >= 3:
            ombre = ombre + (yy == 0) * 0.4 - (yy == h - 1) * 0.25
        if mat == 'g_borde' and petit >= 6:
            col[e == 0] = ARGENT
            col[e == 1] = base * 0.5
            if plat and petit >= 14:        # une rune de givre gravee
                cx, cy = (w - 1) / 2, (h - 1) / 2
                a, b = np.abs(xx - cx), yy - cy
                r = min(w, h) * 0.26
                rune = (a < 0.8) & (np.abs(b) <= r) | (np.abs(a + b * 0.9) < 0.75) & (b < 0) & (a <= r)
                col[rune] = LUEUR
                ombre = np.where(rune, 1, ombre)
                lum |= rune
        givre = (noise2(w, h, c.seed * 5 + 2, 3) + gy * 0.22 > 0.90) & (e > 0) & (petit >= 10) & ~lum
        col[givre] = col[givre] * 0.35 + np.array((190, 220, 240)) * 0.65
    elif mat == 'g_argent':
        ombre = ombre + ((0.2 - gy * 0.5) if cote else 0.15 if f == 'up' else -0.3) + (yy == 0) * 0.15
    elif mat == 'g_lame':
        if plat:
            # d : distance au tranchant ; du fil blanc vers le bleu profond
            d = {'av': xx if f == 'west' else w - 1 - xx, 'ar': w - 1 - xx if f == 'west' else xx,
                 'deux': np.minimum(xx, w - 1 - xx), 'ame': xx, 'bas': h - 1 - yy, 'haut': yy}[getattr(c, 'fil', 'av')]
            larg = {'deux': w / 2, 'bas': h, 'haut': h}.get(getattr(c, 'fil', 'av'), w)
            ame = getattr(c, 'fil', 'av') == 'ame'
            if ame:
                d = np.full((h, w), 99)
            t = np.clip(d / max(1, larg - 1), 0, 1)
            col = base * (1 - 0.55 * t[..., None]) + PROFOND * 0.55 * t[..., None]
            # facettes de glace : grands plans obliques, pas de points
            fac = np.floor((yy + d * 1.7 + c.seed * 3) / 9) % 3
            ombre = 1 + (fac - 1) * 0.075 + (n1 - 0.5) * 0.08
            fil = d < 1
            biseau = (d >= 1) & (d < max(2, int(larg * 0.22)))
            col[biseau] = col[biseau] * 0.45 + CLAIR * 0.55
            col[fil] = CLAIR
            ombre = np.where(fil, 1, ombre)
        else:
            col = np.repeat((base * 0.45 + CLAIR * 0.55)[None, None], h, 0).repeat(w, 1)
    elif mat == 'g_coeur':
        ombre = ombre + 0.05 - gy * 0.1
        if plat and w >= 4 and h >= 8:       # zigzag continu, comme sur l'epee d'origine
            p = 2 * (w - 3)
            k = (yy // 2 + c.seed) % p
            z = 1 + np.where(k < p / 2, k, p - k)
            zig = np.abs(xx - z) < 0.6
            pres = (np.abs(xx - z) < 1.6) & ~zig
            col[pres] = (60, 140, 210)
            col[zig] = LUEUR
            ombre = np.where(zig, 1, ombre)
            lum |= zig
    elif mat in ('g_cristal', 'g_gemme'):
        k, n = getattr(c, 'etage', (0, 1))   # morceau k sur n, de la base a la pointe
        t = (k + (1 - gy if cote else 1.0 if f == 'up' else 0.0)) / n
        t = np.clip(t + (n1 - 0.5) * 0.12, 0, 1)
        t = np.floor(t * 7) / 6
        col = PROFOND + (base - PROFOND) * np.clip(t * 1.7, 0, 1)[..., None]
        col = col + (CLAIR - col) * np.clip(t * 1.6 - 0.75, 0, 1)[..., None]
        ombre = {'up': 1.1, 'east': 1.06, 'north': 1.0, 'south': 0.88, 'west': 0.82, 'down': 0.7}[f] * np.ones((h, w))
        if mat == 'g_gemme':
            lum |= t >= 0.5
    elif mat == 'g_bois':
        ombre = ombre + np.sin(xx * 1.9 + n1 * 4) * 0.10 + (xx == 0) * 0.14 - (xx == w - 1) * 0.1
    elif mat == 'g_cuir':
        tour = (yy + (xx if f in ('north', 'east') else w - 1 - xx)) % 5
        ombre = ombre + np.where(tour == 0, -0.45, np.where(tour == 1, 0.25, 0))
    elif mat == 'g_poil':
        m = noise2(w, h, c.seed, 2)
        ombre = 0.80 + 0.3 * (((xx * 3 + c.seed + (yy // 4)) % 4) < 2) * m + 0.15 - gy * 0.35
    col = np.clip(col * ombre[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = 255
    if mat == 'g_poil' and cote and h >= 6:      # bas en meches
        dent = noise2(w, 1, c.seed + 41, 1.2)[0][None, :] * h * 0.45
        img[v:v + h, u:u + w, 3] = np.where(h - 1 - yy < dent, 0, 255)
    if lum.any():
        g = glow[v:v + h, u:u + w]
        g[..., :3] = np.where(lum[..., None], col, g[..., :3])
        g[..., 3] = np.where(lum, 255, g[..., 3])


texture.paint_face = paint_face
