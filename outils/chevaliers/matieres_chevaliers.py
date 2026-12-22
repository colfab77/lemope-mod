"""Matieres des Chevaliers corrompus (prefixe 'k_') et de l'armure du guerrier necromancien (prefixe 'n_').

Chevaliers : acier noirci cabosse, or terni, mailles, etoffe violette dechiree, corruption violette qui brille.
Guerrier necromancien : plaques d'os ivoire, or, cuir noir, ames vertes.
"""
import numpy as np
import chemins_chevaliers  # noqa: F401
import texture
import matieres_aetheria  # noqa: F401  (branche le peintre precedent)
import dense2
from texture import noise2

_avant = texture.paint_face
SIDE = ('north', 'south', 'east', 'west')

COULEURS = {
    'k_acier': (86, 88, 104), 'k_sombre': (50, 50, 62), 'k_borde': (74, 75, 92), 'k_fele': (62, 60, 76),
    'k_or': (186, 142, 62), 'k_maille': (66, 66, 76), 'k_cuir': (62, 42, 36), 'k_tissu': (66, 30, 84),
    'k_cape': (44, 24, 60), 'k_tabard': (70, 30, 90), 'k_cristal': (176, 84, 255), 'k_vide': (12, 9, 16),
    'k_oeil': (226, 150, 255), 'k_lame': (150, 154, 172), 'k_noire': (64, 62, 80), 'k_chair': (72, 38, 78),
    'k_corne': (104, 90, 92), 'k_poil': (84, 74, 92), 'k_griffe': (30, 24, 34), 'k_bois': (52, 36, 34), 'k_plume': (96, 34, 124),
    'n_os': (222, 212, 188), 'n_vieil': (176, 160, 130), 'n_or': (206, 160, 60), 'n_cuir': (40, 34, 42),
    'n_ame': (110, 255, 170), 'n_tissu': (44, 32, 56), 'n_vide': (12, 14, 14), 'n_rune': (54, 48, 56),
    'p_peau': (150, 120, 104), 'p_tissu': (74, 78, 92),
}
LUMINEUX = {'k_cristal', 'k_oeil', 'n_ame'}
dense2.FIN.update({'k_oeil': 3, 'n_ame': 3, 'k_tabard': 3, 'k_borde': 3, 'k_lame': 3, 'k_noire': 3, 'n_os': 3, 'n_or': 3})
for _n, _c in COULEURS.items():
    texture.PAL[_n] = _c
VIOLET = np.array((190, 96, 255), float)
AME = np.array((120, 255, 180), float)


def _fissures(w, h, seed, larg=0.05):
    n = noise2(w, h, seed * 17 + 5, 5)
    n2 = noise2(w, h, seed * 23 + 9, 2.5)
    return np.abs(n * 0.75 + n2 * 0.25 - 0.5) < larg


def _veines(w, h, seed, nb=1):
    """Fentes continues : des eclairs qui descendent la plaque, avec une branche ; renvoie (fente, bord)."""
    rng = np.random.RandomState(seed * 31 + 7)
    m = np.zeros((h, w), bool)
    if w < 3 or h < 3:
        return m, m
    for _ in range(nb):
        x = rng.uniform(w * 0.2, w * 0.8)
        d = rng.choice((-1, 1))
        for y in range(h):
            if rng.rand() < 0.22:
                d = -d
            xi = int(np.clip(x, 0, w - 1))
            m[y, xi] = True
            if rng.rand() < 0.55:
                x += d
                m[y, int(np.clip(x, 0, w - 1))] = True
            if rng.rand() < 0.12:
                b, bd = x, -d
                for k in range(rng.randint(2, max(3, w // 3) + 1)):
                    b += bd
                    if 0 <= b < w and y + k // 2 < h:
                        m[y + k // 2, int(b)] = True
    g = m.copy()
    g[1:] |= m[:-1]
    g[:-1] |= m[1:]
    g[:, 1:] |= m[:, :-1]
    g[:, :-1] |= m[:, 1:]
    return m, g & ~m


def _pointe(c, f, w, h):
    """Avancee 0 -> 1 vers la pointe d'un cristal : le long de Z pour une poutre, sinon vers le haut."""
    yy, xx = np.mgrid[0:h, 0:w]
    gx, gy = (xx + 0.5) / w, (yy + 0.5) / h
    if c.size[2] > max(c.size[0], c.size[1]) * 1.2:
        return {'west': gx, 'east': 1 - gx, 'up': 1 - gy, 'down': gy, 'south': np.ones((h, w)), 'north': np.zeros((h, w))}[f]
    return np.ones((h, w)) if f == 'up' else np.zeros((h, w)) if f == 'down' else 1 - gy


def _embleme(w, h, img_col, or_, lum):
    """Le Serment Brise : une epee pointe en bas dans un anneau rompu."""
    yy, xx = np.mgrid[0:h, 0:w]
    cx, cy = (w - 1) / 2, min(h * 0.34, w * 0.8)
    R = w * 0.33
    r = np.hypot(xx - cx, yy - cy)
    a = np.arctan2(yy - cy, xx - cx)
    anneau = (np.abs(r - R) < 0.75) & ~((a > -1.3) & (a < -0.45)) & ~((a > 1.9) & (a < 2.4))
    epee = (np.abs(xx - cx) < 0.8) & (yy > cy - R * 1.25) & (yy < cy + R * 2.0)
    garde = (np.abs(yy - (cy - R * 0.55)) < 0.7) & (np.abs(xx - cx) < R * 0.62)
    m = anneau | epee | garde
    img_col[m] = or_
    lum |= epee & (yy > cy)
    return m


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat not in COULEURS:
        return _avant(img, glow, c, f, u, v, w, h)
    rng = np.random.RandomState((c.seed * 11 + sum(ord(x) for x in f) * 17) % 2 ** 31)
    base = np.array(texture.PAL[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    gx = xx / max(1, w - 1)
    e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    n1 = noise2(w, h, c.seed * 13 + 1, 4)
    n2 = rng.rand(h, w)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.16 + (n2 - 0.5) * 0.07
    side = f in SIDE
    lum = np.zeros((h, w), bool)
    cl = None
    petit = min(w, h)
    or_ = np.array(texture.PAL['n_or' if mat[0] == 'n' else 'k_or'], float)

    if mat in ('k_acier', 'k_sombre', 'k_borde', 'k_fele'):
        # plaque martelee : lumiere en haut, ombre en bas, aretes usees, rayures, un peu de rouille
        shade = shade + ((0.20 - gy * 0.42) if side else (0.2 if f == 'up' else -0.3))
        rouille = noise2(w, h, c.seed * 5 + 2, 2.2) > 0.80
        col = np.where(rouille[..., None], col * 0.55 + np.array((58, 34, 28)) * 0.7, col)
        ray = ((xx * 2 + yy + int(rng.randint(0, 9))) % 13 == 0) & (n1 > 0.52)
        shade = shade + ray * 0.28
        if petit >= 3:
            shade = shade + ((yy == 0) * 0.34 - (yy == h - 1) * 0.26 + (xx == 0) * 0.08 - (xx == w - 1) * 0.08)
            coup = (e == 0) & (n2 > 0.86)
            shade = shade - coup * 0.4
        if mat == 'k_borde' and petit >= 5:
            b = e == 0
            col = np.where(b[..., None], or_, col)
            col = np.where((e == 1)[..., None], base * 0.55, col)
            shade = np.where(b, 1.0 + (n2 - 0.5) * 0.3 + (yy == 0) * 0.25 - gy * 0.2, shade)
            if petit >= 10:   # filigrane grave
                fi = (np.abs(np.abs(gx - 0.5) * 2 - np.abs(np.sin(gy * np.pi * 2.0)) * 0.55 - 0.1) < 0.6 / (w / 2)) & (e > 1)
                col = np.where(fi[..., None], or_ * 0.72, col)
        elif mat == 'k_borde':
            col = np.where((e == 0)[..., None] & (petit >= 3), or_ * 0.95, col)
        if mat == 'k_fele' and petit >= 3:
            fis, autour = _veines(w, h, c.seed + sum(ord(x) for x in f), 1 + (w > 14))
            shade = np.where(autour, shade * 0.6, shade)
            col = np.where(fis[..., None], VIOLET, col)
            shade = np.where(fis, 1.0, shade)
            lum |= fis
    elif mat in ('k_or', 'n_or'):
        shade = shade + ((0.26 - gy * 0.5) if side else (0.2 if f == 'up' else -0.25))
        terni = noise2(w, h, c.seed * 3 + 4, 2) > 0.74
        shade = shade - terni * 0.3
        shade = shade + ((yy == 0) & (h > 2)) * 0.25
    elif mat == 'k_maille':
        m = ((xx + (yy // 2) % 2) % 2 == 0) ^ (yy % 2 == 0)
        shade = shade + m * 0.28 - 0.14 - gy * 0.12
    elif mat in ('k_cuir', 'n_cuir'):
        shade = shade - gy * 0.15
        if petit >= 4:
            pq = (e == 1) & ((xx + yy) % 2 == 0)
            col = np.where(pq[..., None], base * 1.7 + 14, col)
    elif mat == 'k_bois':
        sp = ((yy + xx) % 5 == 0)
        shade = shade - sp * 0.35 + (xx == 0) * 0.15
    elif mat in ('k_tissu', 'k_cape', 'k_tabard', 'n_tissu', 'k_plume'):
        plis = np.sin(xx * 1.05 + n1 * 3.5)
        shade = shade + plis * 0.20 - gy * 0.32 + 0.1
        if side:
            bas = h - 1 - yy
            if mat != 'k_plume' and w >= 5:
                galon = (xx == 0) | (xx == w - 1)
                col = np.where(galon[..., None], or_ * 0.8, col)
            if mat == 'k_tabard' and w >= 9 and h >= 16:
                m = _embleme(w, h, col, or_ * 1.12, lum)
                shade = np.where(m, 1.0, shade)
                lum &= m
                col = np.where(lum[..., None], VIOLET, col)
            # bord en lambeaux, trous
            dent = noise2(w, 1, c.seed + 41, 1.3)[0][None, :]
            tear = bas < dent * min(h * 0.38, 13) - 0.5
            trou = (noise2(w, h, c.seed * 31, 2.2) > 0.84) & (gy > 0.55)
            brule = (bas < dent * min(h * 0.38, 13) + 1.4) & ~tear
            col = np.where(brule[..., None], col * 0.45, col)
            if h >= 6:
                alpha = np.where(tear | trou, 0, 255)
                lum &= alpha > 0
    elif mat in ('k_cristal', 'n_ame'):
        clair = np.array((226, 176, 255) if mat[0] == 'k' else (196, 255, 222), float)
        prof = np.array((70, 20, 128) if mat[0] == 'k' else (24, 130, 96), float)
        t = np.clip(_pointe(c, f, w, h) * 0.85 + (n1 - 0.5) * 0.22 + 0.08, 0, 1)
        t = np.floor(t * 6) / 5.0
        col = prof + (base - prof) * np.clip(t * 1.5, 0, 1)[..., None]
        col = np.where((t >= 0.8)[..., None], clair, col)
        shade = {'up': 1.1, 'east': 1.05, 'north': 1.0, 'south': 0.9, 'west': 0.85, 'down': 0.7}[f] * np.ones((h, w))
        lum |= t >= 0.8
    elif mat == 'k_oeil':
        shade = np.ones((h, w))
        col = np.where((np.abs(gy - 0.5) < 0.3)[..., None], np.minimum(base + 26, 255), base)
        lum[:] = True
    elif mat in ('k_lame', 'k_noire'):
        # la lame est dans le plan (Y, Z) : le fil est du cote avant (-Z) ; sur 'east' z croit vers la droite
        L = yy / max(1, h - 1)
        shade = 1.06 - L * 0.12 + (n2 - 0.5) * 0.08
        if f in ('east', 'west') and w >= 3:
            q = xx if f == 'west' else w - 1 - xx
            if getattr(c, 'fil', 'av') == 'deux':
                d = np.minimum(xx, w - 1 - xx)
            else:
                d = w - 1 - q if getattr(c, 'fil', 'av') == 'ar' else q
            biseau = max(1, int(w * 0.24))
            acier = np.array((206, 210, 226) if mat == 'k_lame' else (168, 164, 190), float)
            col = np.where((d < biseau)[..., None], acier, col)
            shade = shade - (d == biseau) * 0.32
            breche = (d == 0) & (noise2(1, h, c.seed + 3, 1.5)[:, 0][:, None] > 0.72)
            alpha = np.where(breche, 0, 255)
            damas = np.sin(yy * 0.55 + np.sin(xx * 1.2) * 1.4 + n1 * 5) > 0.72
            shade = shade - (damas & (d > biseau)) * 0.16
            if getattr(c, 'rune', False):
                centre = (w - 1) // 2 if getattr(c, 'fil', 'av') == 'deux' else int(w * 0.62)
                k = (yy + c.seed) % 7
                g = np.abs(d - centre) if getattr(c, 'fil', 'av') != 'deux' else np.abs(xx - centre)
                run = ((g == 0) & (k < 5)) | ((g == 1) & ((k == 1) | (k == 4)))
                col = np.where(run[..., None], VIOLET, col)
                shade = np.where(run, 1.0, shade)
                lum |= run
        elif petit >= 1:
            col = col * 1.15
    elif mat == 'k_chair':
        fibres = np.sin(xx * 1.4 + n1 * 6) * 0.2
        shade = shade + fibres - gy * 0.15
        ve, bord = _veines(w, h, c.seed + sum(ord(x) for x in f), 1)
        shade = shade - bord * 0.3
        col = np.where(ve[..., None], VIOLET, col)
        shade = np.where(ve, 1.0, shade)
        lum |= ve
    elif mat == 'k_poil':
        shade = shade + ((xx * 3 + (yy // 3) * 2) % 5 < 2) * 0.3 - 0.15 - gy * 0.2
    elif mat in ('k_corne', 'k_griffe'):
        axe = yy if h >= w else xx
        shade = shade + ((axe % 3) == 0) * -0.22 + 0.08
    elif mat in ('n_os', 'n_vieil'):
        shade = shade + ((0.12 - gy * 0.28) if side else (0.1 if f == 'up' else -0.25))
        if petit >= 3:
            shade = shade - (e == 0) * 0.12 + (yy == 0) * 0.16
            grain = np.sin((xx if h >= w else yy) * 1.3 + n1 * 3) > 0.8
            shade = shade - grain * 0.07
            if petit >= 7:
                fi, _ = _veines(w, h, c.seed + sum(ord(x) for x in f), 1)
                fi &= noise2(w, h, c.seed + 8, 4) > 0.45
                col = np.where(fi[..., None], base * 0.62, col)
        tache = noise2(w, h, c.seed * 7, 3) > 0.74
        col = np.where(tache[..., None], col * 0.9 + np.array((10, 5, 0)), col)
    elif mat == 'n_rune':
        shade = shade + 0.1 - gy * 0.25
        k = yy % 6
        cx = (w - 1) // 2
        run = ((np.abs(xx - cx) == 0) & (k < 5)) | ((np.abs(xx - cx) == 1) & ((k == 0) | (k == 3)))
        col = np.where(run[..., None], AME, col)
        shade = np.where(run, 1, shade)
        lum |= run
    elif mat in ('k_vide', 'n_vide'):
        shade = np.ones((h, w))

    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum.any():
        g = glow[v:v + h, u:u + w]
        g[..., :3] = np.where(lum[..., None], col, g[..., :3])
        g[..., 3] = np.where(lum, 255, g[..., 3])


texture.paint_face = paint_face
