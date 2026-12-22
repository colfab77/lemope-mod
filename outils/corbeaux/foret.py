"""La Foret de Cendre, biome des corbeaux pillards : textures des blocs (16x16) et formes (arbre calcine, nid, sol).

Les formes sont ecrites en blocs, dans un dictionnaire {(x, y, z): bloc}, pour pouvoir etre reprises telles quelles par le code du jeu."""
import math
import random
import numpy as np

T = 16


def bruit(g, n, lisse=1):
    a = g.random((n, n))
    for _ in range(lisse):
        a = (a + np.roll(a, 1, 0) + np.roll(a, -1, 0) + np.roll(a, 1, 1) + np.roll(a, -1, 1)) / 5
    a -= a.min()
    return a / max(a.max(), 1e-6)


def degrade(v, couleurs):
    """v (0..1) vers une palette, sans fondu : aplats de pixels comme dans le jeu."""
    c = np.array(couleurs, float)
    return c[np.clip((v * len(c)).astype(int), 0, len(c) - 1)]


CENDRE = [(84, 82, 90), (104, 101, 108), (122, 119, 126), (140, 137, 143), (160, 157, 162)]
TERRE = [(38, 32, 34), (48, 40, 41), (58, 48, 47), (68, 56, 54)]
CHARBON = [(16, 15, 20), (24, 22, 28), (33, 30, 38), (44, 40, 50), (58, 53, 64)]
FEU = [(116, 28, 14), (178, 52, 14), (232, 92, 22), (255, 150, 44)]


def textures():
    """{nom: (rgb 16x16x3, lueur 16x16 0..1, alpha 16x16)}"""
    g = np.random.default_rng(7)
    R, plein = {}, np.ones((T, T))
    rien = np.zeros((T, T))

    def braises(rgb, masque, force):
        lu = np.where(masque, force, 0.0)
        rgb[masque] = degrade(force, FEU)[masque]
        return lu
    c = degrade(bruit(g, T, 1), CENDRE)
    p = g.random((T, T)) > 0.995
    R['cendre'] = (c, braises(c, p, np.full((T, T), 0.6)), plein)
    t = degrade(bruit(g, T, 1), TERRE)
    R['terre'] = (t, rien, plein)
    cote, h = t.copy(), 3 + g.integers(0, 4, T)
    for x in range(T):
        cote[:h[x], x] = degrade(bruit(g, T, 1), CENDRE)[:h[x], x]
    R['cendre_cote'] = (cote, rien, plein)
    # ecorce : longues plaques verticales, fendues ; les fentes couvent encore
    for nom, feu in (('ecorce', False), ('ecorce_braise', True)):
        col = np.repeat(bruit(g, T, 0)[:1], T, 0) * 0.6 + bruit(g, T, 1) * 0.4
        e = degrade(col, CHARBON)
        fente = np.zeros((T, T), bool)
        for x0 in (2, 6, 11, 14):
            x = x0
            for y in range(T):
                if g.random() < 0.3:
                    x = (x + g.integers(-1, 2)) % T
                fente[y, x] = g.random() < 0.9
        e[fente] = (10, 9, 13)
        lu = rien
        if feu:
            f = bruit(g, T, 2) * 1.05
            lu = braises(e, fente & (f > 0.42), f)
        R[nom] = (e, lu, plein)
    yy, xx = np.mgrid[0:T, 0:T] - 7.5
    r = np.hypot(xx, yy) + bruit(g, T, 1) * 1.5
    b = degrade((r * 0.9 % 2) / 2, CHARBON[1:4])
    lu = braises(b, r < 4.2, np.clip(1.05 - r / 6, 0, 1))
    R['coeur'] = (b, lu, plein)
    # planches calcinees
    pl = degrade(bruit(g, T, 1) * 0.6 + np.repeat(bruit(g, T, 0)[:, :1], T, 1) * 0.4, [(46, 38, 42), (58, 48, 51), (70, 58, 60), (84, 70, 70)])
    pl[3::4] = (24, 20, 24)
    R['planche'] = (pl, rien, plein)
    # brindilles du nid
    n = degrade(bruit(g, T, 0), [(44, 32, 26), (58, 42, 32)])
    for _ in range(26):
        x, y, a, L = g.random() * T, g.random() * T, g.random() * math.pi, 5 + g.random() * 6
        k = [(74, 55, 40), (98, 74, 52), (124, 98, 70), (58, 52, 60)][g.integers(4)]
        for i in np.arange(0, L, 0.5):
            n[int(y + math.sin(a) * i) % T, int(x + math.cos(a) * i) % T] = k
    R['nid'] = (n, rien, plein)
    # sol de braises
    v = bruit(g, T, 1)
    m = degrade(v, CHARBON[:4])
    R['braise'] = (m, braises(m, np.abs(v - 0.5) < 0.10, 1 - np.abs(v - 0.5) * 8), plein)
    b = degrade(np.repeat(bruit(g, T, 0)[:1], T, 0) * 0.7 + bruit(g, T, 1) * 0.3, [(50, 50, 58), (62, 62, 70), (76, 75, 84), (88, 87, 96)])
    R['pierre'] = (b, rien, plein)
    # feuillage de cendre : touffes grises et violettes, bords qui rougeoient, tres ajoure
    v = bruit(g, T, 1)
    f = degrade(v, [(54, 48, 66), (74, 67, 88), (98, 91, 110), (126, 120, 136)])
    al = (v > 0.36).astype(float)
    bord = (al > 0) & ((np.roll(al, 1, 0) == 0) | (np.roll(al, 1, 1) == 0))
    R['feuilles'] = (f, braises(f, bord & (g.random((T, T)) > 0.8), np.full((T, T), 0.45)), al)
    o = degrade(bruit(g, T, 1), [(196, 140, 30), (226, 174, 48), (246, 206, 84), (255, 234, 140)])
    o[0], o[-1], o[:, 0], o[:, -1] = [(150, 98, 20)] * 4
    R['or'] = (o, rien, plein)
    k = pl.copy() * [1.5, 1.15, 0.8]
    k[0] = k[-1] = k[:, 0] = k[:, -1] = (40, 26, 18)
    k[6:10, 6:10] = (226, 182, 70)
    R['coffre'] = (k, rien, plein)
    for nom, a, bd in (('rouge', (142, 26, 30), (214, 164, 62)), ('violet', (88, 38, 116), (214, 164, 62))):
        l = np.full((T, T, 3), a, float) * (0.82 + 0.3 * bruit(g, T, 1))[..., None]
        l[:, ::5] *= 0.86
        R[nom] = (l.copy(), rien, plein)
        l[-4:-2] = bd
        R[nom + '_bord'] = (l, rien, plein)
    l = np.full((T, T, 3), (62, 48, 40), float)
    l[2:14, 2:14] = (255, 176, 66)
    l[7:9] = l[:, 7:9] = (62, 48, 40)
    R['lanterne'] = (l, (l[..., 0] > 200) * 0.8, plein)
    # plantes (croix) : herbe de cendre et fleur de braise
    for nom, fleur in (('herbe', False), ('fleur', True)):
        i, al, lu = np.zeros((T, T, 3)), np.zeros((T, T)), np.zeros((T, T))
        for b0 in range(3 if fleur else 8):
            x, dx = (7 + b0 * 0.9 if fleur else 2 + b0 * 1.6), (g.random() - 0.5) * (0.15 if fleur else 0.7)
            H = 8 if fleur else 6 + g.integers(0, 7)
            for y in range(H):
                X = int(np.clip(x + dx * y, 0, 15))
                i[15 - y, X], al[15 - y, X] = CENDRE[min(4, y // 2)] if not fleur else (58, 52, 60), 1
                if not fleur and y == H - 1 and g.random() < 0.5:
                    i[15 - y, X], lu[15 - y, X] = FEU[2], 0.8
        if fleur:
            d = np.hypot(xx, (yy + 3.2) * 1.15)
            p = (d < 4.4) & ((np.arctan2(yy + 3.2, xx) * 5 / math.pi % 2 < 1.35) | (d < 2.2))
            i[p], al[p], lu[p] = degrade(np.clip(1 - d / 4.6, 0, .99), FEU)[p], 1, np.clip(1.1 - d / 6, 0, 1)[p]
        R[nom] = (i, lu, al)
    return R


# ---------------------------------------------------------------------- formes
def boule(M, c, r, b, h, garde=1.0, seul=True):
    k = int(math.ceil(max(r)))
    for x in range(-k, k + 1):
        for y in range(-k, k + 1):
            for z in range(-k, k + 1):
                if (x / r[0]) ** 2 + (y / r[1]) ** 2 + (z / r[2]) ** 2 <= 1 and h.random() < garde:
                    p = (round(c[0]) + x, round(c[1]) + y, round(c[2]) + z)
                    if not seul or p not in M:
                        M[p] = b


def ecorce(h, chaud):
    return 'ecorce_braise' if h.random() < chaud else 'ecorce'


def branche(M, p, a, pente, L, h, ep=1.3, chaud=0.12, feuilles=True):
    x, y, z = p
    for i in range(L):
        x, z, y = x + math.cos(a), z + math.sin(a), y + pente + i * 0.03
        a += (h.random() - 0.5) * 0.35
        r = max(0.5, ep * (1 - i / L))
        boule(M, (x, y, z), (r, r, r), ecorce(h, chaud), h)
        if feuilles and i > L * 0.55 and h.random() < 0.45:
            boule(M, (x, y - 0.5, z), (2.2, 1.3, 2.2), 'feuilles', h, 0.5)
        if L > 7 and i == L // 2:
            branche(M, (x, y, z), a + h.choice((-1, 1)) * 0.9, pente + 0.25, L // 2, h, 0.8, chaud, feuilles)


def arbre(M, x0, y0, z0, h, H=None, nid=False, R=None):
    """Tronc geant creux et casse, evase au pied ; l'interieur couve encore.  Rend le sommet et la fumee."""
    H, R = H or h.randint(24, 38), R or h.uniform(2.2, 3.2)
    px, pz = h.uniform(-0.08, 0.08), h.uniform(-0.08, 0.08)
    for y in range(-3, H + 1):
        r = R * (1 - 0.35 * y / H) + 2.6 * math.exp(-max(0, y) / 2.4)
        cx, cz = x0 + px * y, z0 + pz * y
        k = int(r) + 2
        for x in range(-k, k + 1):
            for z in range(-k, k + 1):
                a = math.atan2(z, x)
                rr = r * (1 + 0.16 * math.sin(3 * a + x0) + 0.10 * math.sin(5 * a + y * 0.12))
                d = math.hypot(x, z)
                if d > rr or not nid and y > H - 6 + 4.5 * math.sin(a * 2 + x0) + h.random():
                    continue
                q = (round(cx) + x, y0 + y, round(cz) + z)
                if d < rr - 1.5 and y > 0:
                    if y > H - 9 and not nid:
                        M.pop(q, None)
                        continue
                    M[q] = 'coeur'
                else:
                    M[q] = ecorce(h, 0.30 - 0.22 * min(1, y / 12) + (0.35 if y > H - 9 else 0))
    for i in range(h.randint(5, 7)):                                   # racines qui courent sur la cendre
        a, x, y, z = i * 1.05 + h.random() * 0.6, x0, y0 + R * 0.9, z0
        x, z = x + math.cos(a) * R, z + math.sin(a) * R
        for k in range(h.randint(6, 10)):
            x, z, y, a = x + math.cos(a), z + math.sin(a), max(y0 - 1.5, y - 0.55), a + h.uniform(-0.25, 0.25)
            boule(M, (x, y, z), (max(0.7, 1.7 - k * 0.14),) * 3, ecorce(h, 0.2), h, 1, False)
    for i in range(6 if nid else h.randint(5, 8)):
        y = H * h.uniform(0.40, 0.80 if nid else 0.92)
        a = i * 2.4 + h.random()
        branche(M, (x0 + px * y + math.cos(a) * R * 0.6, y0 + y, z0 + pz * y + math.sin(a) * R * 0.6), a, h.uniform(0.15, 0.6), h.randint(6, 12), h)
    s = (round(x0 + px * H), y0 + H, round(z0 + pz * H))
    if nid:
        faire_nid(M, s, h)
    return s


def faire_nid(M, s, h, r=7):
    """Grand nid en coupe, plein d'objets voles ; perches avec tissus et lanternes."""
    x0, y0, z0 = s
    for y in range(-4, 4):                                             # coupe evasee : etroite dessous, large en haut
        ext, creux = r - 3.6 + 1.05 * (y + 4) ** 0.72, -1 if y < 1 else 3.6 + y * 0.8
        for x in range(-r - 3, r + 4):
            for z in range(-r - 3, r + 4):
                a = math.atan2(z, x)
                d = math.hypot(x, z) + 0.35 * math.sin(a * 7 + y) + h.uniform(-0.25, 0.25)
                if creux < d <= ext and not (y == 3 and h.random() < 0.45):
                    M[(x0 + x, y0 + y, z0 + z)] = 'nid' if h.random() < 0.94 else 'ecorce'
    for i in range(26):                                                # brindilles qui depassent
        a, y = h.random() * 6.28, h.randint(-2, 3)
        for k in range(h.randint(1, 4)):
            M[(round(x0 + math.cos(a) * (r + k - 0.5)), y0 + y + k // 2, round(z0 + math.sin(a) * (r + k - 0.5)))] = 'ecorce'
    for x, z, y, b in ((-1, 1, 1, 'or'), (0, 1, 1, 'or'), (-1, 2, 1, 'or'), (-1, 1, 2, 'or'), (1, 2, 1, 'coffre'), (-3, -1, 1, 'coffre'), (3, -1, 1, 'or'), (2, 3, 1, 'violet'), (-2, 3, 1, 'rouge')):
        M[(x0 + x, y0 + y, z0 + z)] = b
    for a, t in ((0.7, 'rouge'), (2.7, 'violet'), (4.6, 'rouge')):
        px, pz = round(x0 + math.cos(a) * (r - 1.0)), round(z0 + math.sin(a) * (r - 1.0))
        for y in range(2, 11):
            M[(px, y0 + y, pz)] = 'ecorce'
        dx, dz = (1, 0) if abs(math.cos(a)) < 0.7 else (0, 1)
        for k in range(1, 4):
            M[(px + dx * k, y0 + 10, pz + dz * k)] = 'ecorce'
            for y in range(6 + (k == 2) - (k == 1), 10):
                M[(px + dx * k, y0 + y, pz + dz * k)] = t + ('_bord' if y == 6 + (k == 2) - (k == 1) else '')
        M[(px - dx, y0 + 10, pz - dz)] = 'ecorce'
        M[(px - dx, y0 + 9, pz - dz)] = 'lanterne'
