"""Peintre du bestiaire : aplats francs en quelques tons (ombres froides, lumieres chaudes), aretes marquees.

Une palette associe chaque nom de matiere a (genre, couleur, options). Une variante = une autre palette.
"""
import numpy as np
import chemins_bestiaire  # noqa: F401
from texture import noise2

COTES = ('north', 'south', 'east', 'west')
# genres dont la surface est lumineuse en entier
LUEURS = ('lueur', 'oeil')


def _taches(w, h, graine, ech):
    return noise2(w, h, graine % 2**31, ech)


def _fissures(w, h, rng, n, L):
    m = np.zeros((h, w), bool)
    for _ in range(n):
        x, y = rng.randint(0, w), rng.randint(0, h)
        dx = rng.choice((-1, 1))
        for _k in range(rng.randint(L // 2 + 1, L + 2)):
            if 0 <= x < w and 0 <= y < h:
                m[y, x] = True
            if rng.rand() < 0.5:
                x += dx
            else:
                y += 1
    return m


def face(c, f, w, h, pal, D):
    genre, base, opt = (tuple(pal[c.mat]) + ({},))[:3]
    rng = np.random.RandomState((c.seed * 31 + sum(ord(x) for x in f) * 7) % 2**31)
    base = np.array(base, float)
    yy, xx = np.mgrid[0:h, 0:w]
    cote = f in COTES
    gy = (yy + 0.5) / h
    n = _taches(w, h, c.seed * 13 + len(f), 3.0 * D)
    n2 = _taches(w, h, c.seed * 17 + 5, 1.5 * D)
    bord = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    # le long de la plus grande dimension (poils, plumes, stries)
    long_y = h >= w
    a_long, a_trav = (yy, xx) if long_y else (xx, yy)
    val = (n - 0.5) * 0.22
    val = val + ((0.09 - gy * 0.18) if cote else (0.08 if f == 'up' else -0.16))
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    lum = np.zeros((h, w), bool)
    franc = min(w, h) >= 3 * D
    c2 = np.array(opt.get('ton2', base * 0.72), float)

    if genre == 'pierre':
        # eclats plats, fissures, aretes claires ebrechees ; mousse ou sable sur le dessus
        ecl = _taches(w, h, c.seed * 5, 5 * D)
        val += np.where(ecl > 0.62, 0.10, np.where(ecl < 0.36, -0.12, 0))
        if franc:
            fi = _fissures(w, h, rng, max(1, w * h // (150 * D * D)), 7 * D)
            val -= fi * 0.30
            val += ((bord < D) & (n2 > 0.35)) * 0.16
            if opt.get('veine') is not None and w * h > 160 * D * D:
                ve = _fissures(w, h, rng, max(1, w * h // (420 * D * D)), 8 * D)
                col = np.where(ve[..., None], np.array(opt['veine'], float), col)
                val = np.where(ve, 0, val)
                lum |= ve
        if opt.get('dessus') is not None:
            m = (n2 + n * 0.6 > 0.62) if f == 'up' else (cote & (yy < (1 + _taches(w, 1, c.seed * 3, 1.6 * D)[0][xx] * 6 - 2) * D))
            col = np.where(m[..., None], np.array(opt['dessus'], float), col)
            val = np.where(m, (n2 - 0.5) * 0.35, val)
        if opt.get('strates') and cote:
            val += np.where((yy // (2 * D)) % 3 == 0, -0.10, 0.02)
    elif genre == 'poil':
        # meches franches : colonnes de longueurs inegales, pointes sombres
        lar = max(1, D)
        ph = rng.rand(max(w, h) // lar + 2)
        k = ph[a_trav // lar]
        L = (4 + 5 * k) * D
        t = ((a_long + k * 40) % L) / L
        val += np.where(t > 0.78, -0.17, np.where(t < 0.16, 0.12, 0)) + (k - 0.5) * 0.16
        m = _taches(w, h, c.seed * 7, 4 * D) > 0.64
        col = np.where(m[..., None], c2, col)
    elif genre == 'peau':
        ri = np.sin(yy * 1.5 / D + n * 6) > 0.8
        val -= ri * 0.12
        m = _taches(w, h, c.seed * 7, 3 * D) > 0.66
        col = np.where(m[..., None], c2, col)
        if franc:
            val -= (bord < 1) * 0.08
    elif genre == 'chitine':
        # carapace vernie : reflet franc en haut, bas sombre, lisere
        if cote:
            val += np.where(gy < 0.3, 0.20, np.where(gy > 0.75, -0.18, 0))
        refl = ((xx + yy) // D % 9 < 2) & (n > 0.48)
        val += refl * 0.14
        if franc:
            col = np.where((bord < D)[..., None], c2, col)
    elif genre == 'ecaille':
        r = 3 * D
        rang = yy // r
        dec = (xx + (rang % 2) * (2 * D)) % (4 * D)
        val += np.where(yy % r == r - 1, -0.20, 0) + np.where((yy % r == 0) & (dec < 2 * D), 0.14, 0)
        val -= (dec == 0) * 0.10
        m = _taches(w, h, c.seed * 7, 5 * D) > 0.62
        col = np.where(m[..., None], c2, col)
    elif genre == 'metal':
        val = (n - 0.5) * 0.14 + ((0.14 - gy * 0.26) if cote else (0.14 if f == 'up' else -0.18))
        if franc:
            val += np.where(bord < D, 0.20, np.where(bord < 2 * D, -0.20, 0))
        us = _taches(w, h, c.seed * 9, 2 * D) > 0.74
        col = np.where((us & (bord >= D))[..., None], c2, col)
        if opt.get('gemme') is not None and min(w, h) >= 7 * D:
            g = np.abs(xx + 0.5 - w / 2.0) + np.abs(yy + 0.5 - h / 2.0)
            col = np.where((g < 2.6 * D)[..., None], np.array(opt['gemme'], float), col)
            val = np.where(g < 2.6 * D, 0.15 - (yy > h / 2.0) * 0.3, np.where(g < 3.6 * D, -0.3, val))
    elif genre == 'os':
        val += (n2 - 0.5) * 0.12
        if franc:
            val -= _fissures(w, h, rng, max(1, w * h // (70 * D * D)), 5 * D) * 0.28
            val += (bord < 1) * 0.08
        m = _taches(w, h, c.seed * 7, 3 * D) > 0.68
        col = np.where(m[..., None], c2, col)
    elif genre == 'corne':
        val += np.where(a_long // D % 3 == 0, -0.14, 0.04)
    elif genre == 'plume':
        l = w if long_y else h
        mil = np.abs(a_trav + 0.5 - l / 2.0)
        val += np.where((a_long + (mil).astype(int)) // D % 3 == 0, -0.12, 0.03)
        val += np.where(mil < max(0.6, D * 0.5), 0.22, 0) if l >= 3 * D else 0
        val -= (mil > l / 2.0 - 1) * 0.12
    elif genre == 'glace':
        dia = (xx - yy) // D % 7
        val = np.where(dia < 2, 0.22, np.where(dia == 4, -0.12, 0)) + (n - 0.5) * 0.2
        val += (bord < 1) * 0.14
        m = n2 > 0.70
        col = np.where(m[..., None], c2, col)
    elif genre == 'tissu':
        val += np.sin(xx * 1.1 / D + n * 4) * 0.10
        if opt.get('galon') is not None and franc and cote:
            g = (h - 1 - yy >= D) & (h - 1 - yy < 2 * D)
            col = np.where(g[..., None], np.array(opt['galon'], float), col)
        if opt.get('dechire') and cote and h >= 3 * D:
            dent = _taches(w, 1, c.seed + 41, 1.5 * D)[0][xx]
            alpha = np.where((h - 1 - yy) < (dent - 0.3) * h * 0.6, 0, alpha)
    elif genre == 'paille':
        ph = rng.rand(max(w, h) + 1)
        k = ph[a_trav]
        val += (k - 0.5) * 0.42
        val -= (((a_long + (k * 9).astype(int)) % (6 * D)) == 0) * 0.16
        if opt.get('lien') and cote and h >= 5 * D:
            li = (yy >= h * 0.30) & (yy < h * 0.30 + D)
            col = np.where(li[..., None], np.array(opt['lien'], float), col)
        if opt.get('frange') and cote and h >= 3 * D:
            alpha = np.where((h - 1 - yy) < rng.rand(w)[xx] * 2.4 * D, 0, alpha)
    elif genre == 'bois':
        val += np.where(np.sin(a_trav * 1.9 / D + n * 5) > 0.55, -0.16, 0.04)
    elif genre == 'cuir':
        val += (n2 - 0.5) * 0.14
        if min(w, h) >= 5 * D:
            co = (bord >= D) & (bord < D + 1) & ((xx + yy) // D % 2 == 0)
            col = np.where(co[..., None], c2, col)
    elif genre == 'membrane':
        # nageoire : rayons, bord decoupe
        r = a_trav % (3 * D)
        val += np.where(r < 1, 0.22, -0.04) + (n - 0.5) * 0.1
        col = col * (1 - 0.45 * gy[..., None]) + c2 * 0.45 * gy[..., None] if cote else col
    elif genre == 'gueule':
        val -= (np.sin(xx * 1.8 / D + n * 5) > 0.5) * 0.22
    elif genre == 'lueur':
        val = (n2 - 0.4) * 0.45
        lum[:] = True
    elif genre == 'oeil':
        val = 0.12 - gy * 0.2
        lum[:] = True
        if opt.get('pupille') and w >= 3 and h >= 2 and f in ('north', 'east', 'west'):
            pu = np.abs(xx + 0.5 - w / 2.0) < max(0.5, w * 0.13)
            col = np.where(pu[..., None], np.array(opt['pupille'], float), col)
    elif genre == 'uni':
        val = val * 0.4

    # aretes : lumiere en haut, ombre en bas (volumes lisibles de loin)
    if genre in ('poil', 'peau', 'pierre', 'cuir', 'tissu', 'ecaille', 'bois', 'os') and cote and h >= 4 * D:
        val = val + (yy < D) * 0.08 - (yy >= h - D) * 0.12
    # tons francs + ombres froides / lumieres chaudes
    val = np.round(np.clip(val, -0.5, 0.45) / 0.055) * 0.055
    rgb = col * (1 + val[..., None])
    if genre not in LUEURS:
        froid = np.clip(-val, 0, 0.5)[..., None]
        chaud = np.clip(val, 0, 0.5)[..., None]
        rgb = rgb + froid * np.array([-10, -2, 26.0]) + chaud * np.array([26, 14, -8.0])
    return np.clip(rgb, 0, 255), alpha, lum


def peindre(m, W, H, liste, pal, D):
    img = np.zeros((H, W, 4), np.uint8)
    glow = np.zeros((H, W, 4), np.uint8)
    for c, f, u, v, w, h in liste:
        rgb, a, lum = face(c, f, w, h, pal, D)
        img[v:v + h, u:u + w, :3] = rgb
        img[v:v + h, u:u + w, 3] = a
        glow[v:v + h, u:u + w, :3] = np.where(lum[..., None], rgb, 0)
        glow[v:v + h, u:u + w, 3] = np.where(lum & (a > 0), 255, 0)
    img[H - 2:, W - 2:] = 0
    return img, glow
