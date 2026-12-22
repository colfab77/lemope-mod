"""Matieres vegetales (p_...), en plus de celles de outils/epique/matieres_epique.py.

Types : cactus (cotes et aiguillons), feuille et petale (decoupes, nervures), interieur (chair luisante),
liane (tige rayee), urne (peau tachetee), tissu (poncho tisse), rosee (goutte lumineuse).
« p_nom@i/n » : morceau i sur n d'une feuille courbe, pour que le dessin continue d'un morceau a l'autre."""
import numpy as np
import chemins_plantes  # noqa: F401
import matieres_epique as ME
import texture
from texture import noise2

P = {
    # cactus : creux, cote, aiguillon
    'p_saguaro': ('cactus', (44, 92, 62), (104, 158, 92), (246, 232, 190)),
    'p_saguaro_vieux': ('cactus', (74, 84, 58), (134, 142, 92), (236, 220, 180)),
    'p_oursin': ('cactus', (34, 98, 74), (92, 172, 106), (255, 214, 96)),
    'p_figuier': ('raquette', (62, 128, 112), (122, 182, 146), (252, 236, 190)),
    'p_figuier2': ('raquette', (54, 104, 112), (104, 156, 152), (252, 236, 190)),
    # feuilles : pied, milieu, bout
    'p_f_dionee': ('feuille', (30, 74, 40), (70, 140, 52), (196, 226, 92), 'dents'),
    'p_f_criniere': ('feuille', (46, 20, 62), (120, 32, 104), (206, 255, 96), 'lueur'),
    'p_f_ebene': ('feuille', (30, 26, 52), (76, 46, 104), (178, 98, 170), ''),
    'p_f_urne': ('feuille', (28, 70, 58), (62, 132, 84), (232, 178, 70), ''),
    'p_f_aile': ('feuille', (96, 30, 58), (166, 54, 72), (255, 190, 80), 'dents'),
    'p_f_rossolis': ('feuille', (52, 82, 40), (120, 138, 58), (212, 78, 66), 'dents'),
    'p_f_raffle': ('feuille', (36, 46, 34), (70, 88, 50), (140, 130, 62), 'dents'),
    'p_f_agave': ('feuille', (52, 116, 116), (112, 178, 158), (120, 255, 214), 'lueur'),
    # petales : coeur, milieu, bord
    'p_p_rose': ('petale', (255, 214, 120), (242, 92, 142), (255, 176, 204), ''),
    'p_p_blanc': ('petale', (252, 214, 96), (250, 240, 214), (255, 255, 246), ''),
    'p_p_feu': ('petale', (255, 220, 96), (246, 108, 44), (222, 44, 60), ''),
    'p_p_rosee': ('petale', (112, 16, 70), (206, 74, 150), (250, 190, 226), ''),
    'p_raffle': ('verrue', (112, 18, 30), (190, 44, 40), (250, 206, 150)),
    'p_verrue': ('laque', (250, 212, 158), (214, 138, 96)),
    'p_raffle_dessous': ('liane', (116, 44, 40), (76, 26, 32)),
    # chairs
    'p_gueule': ('interieur', (112, 6, 34), (206, 32, 66), (255, 170, 130)),
    'p_gouffre': ('interieur', (58, 10, 30), (118, 22, 44), (255, 176, 60)),
    'p_gosier': ('interieur', (52, 8, 26), (110, 18, 46), (120, 226, 255)),
    'p_dos_dionee': ('urne', (40, 98, 50), (112, 166, 60), (120, 30, 60)),
    'p_levre': ('liane', (214, 226, 104), (160, 186, 66)),
    'p_levre_rouge': ('laque', (206, 34, 50), (120, 12, 36)),
    'p_levre_sombre': ('laque', (108, 14, 40), (56, 6, 26)),
    'p_urne': ('urne', (70, 122, 82), (140, 170, 88), (128, 28, 66)),
    'p_urne_bas': ('urne', (150, 112, 48), (222, 160, 60), (112, 26, 56), 'lueur'),
    'p_urne_mi': ('urne', (112, 122, 62), (186, 164, 72), (120, 28, 60), 'lueur'),
    'p_urne_col': ('urne', (120, 40, 70), (170, 62, 82), (60, 14, 40)),
    'p_liane': ('liane', (66, 116, 58), (38, 74, 44)),
    'p_liane_rouge': ('liane', (150, 60, 58), (92, 26, 44)),
    'p_racine': ('liane', (96, 70, 58), (54, 38, 42)),
    'p_poil': ('liane', (240, 44, 84), (190, 20, 66)),
    'p_rosee': ('rosee', (54, 190, 236), (190, 248, 255)),
    'p_nectar': ('rosee', (255, 176, 40), (255, 246, 190)),
    'p_seve': ('rosee', (190, 246, 80), (250, 255, 210)),
    'p_figue': ('rosee', (255, 60, 130), (255, 190, 214)),
    'p_epine': ('epine', (206, 160, 92), (255, 246, 216)),
    'p_epine_or': ('epine', (226, 150, 40), (255, 236, 150)),
    'p_poncho': ('tissu', (176, 48, 38), (240, 190, 84), (38, 110, 122)),
    'p_poncho2': ('tissu', (44, 66, 122), (240, 214, 150), (206, 70, 60)),
}
ME.MATIERES['p_barbe'] = ('meche', (190, 176, 140), (232, 222, 192), (255, 250, 234))
texture.PAL['p_barbe'] = (232, 222, 192)
for _n, _d in P.items():
    texture.PAL[_n] = _d[1]
_suivant = texture.paint_face
mix = ME._mix


def paint_face(img, glow, c, f, u, v, w, h):
    nom, _, part = c.mat.partition('@')
    if nom not in P:
        return _suivant(img, glow, c, f, u, v, w, h)
    d = P[nom]
    typ, a, b = d[0], np.array(d[1], float), np.array(d[2], float)
    x3 = np.array(d[3], float) if len(d) > 3 else b
    opt = d[4] if len(d) > 4 else ''
    rng = np.random.RandomState((c.seed * 31 + sum(map(ord, f)) * 7) % 2**31)
    yy, xx = np.mgrid[0:h, 0:w]
    t, s = ME._axe(f, w, h)
    larg, long_ = (h, w) if f in ('east', 'west') else (w, h)
    if part:
        i, n_ = map(int, part.split('/'))
        t = (i + t) / n_
        long_ *= n_
    A = np.broadcast_to(a, (h, w, 3))
    grain = rng.rand(h, w) - 0.5
    n = noise2(w, h, c.seed * 13 + 1, 4)
    bord = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    alpha = np.full((h, w), 255.0)
    lum = np.zeros((h, w), bool)
    k = np.abs(s)
    if typ == 'cactus':
        col = mix(A, b, np.clip(1.05 - k * 1.15 + (n - 0.5) * 0.35, 0, 1))
        col = np.where((k > 1 - 2.2 / max(3, larg))[..., None], col * 0.78, col)
        tt = (t * long_).astype(int)
        cx = np.abs(xx - (w - 1) / 2) if larg == w else np.abs(yy - (h - 1) / 2)
        if larg >= 5:
            col = np.where(((cx < 1.1) & (tt % 6 == 2))[..., None], x3, col)
            col = np.where(((cx >= 1.1) & (cx < 2.6) & (tt % 6 == 3))[..., None], col * 0.4 + x3 * 0.6, col)
        cicatrice = (noise2(w, h, c.seed * 7, 5) > 0.8)
        col = np.where(cicatrice[..., None], col * 0.6 + np.array([150, 120, 76.0]) * 0.4, col)
    elif typ == 'raquette':
        r = np.maximum(k, np.abs(t * 2 - 1))
        col = mix(A, b, np.clip(1 - r * 0.8 + (n - 0.5) * 0.6, 0, 1))
        pt = ((xx + (yy // 5 % 2) * 3) % 6 == 2) & (yy % 5 == 2)
        col = np.where(pt[..., None], x3, col)
        pt2 = np.roll(pt, 1, 0)
        col = np.where(pt2[..., None], col * 0.72, col)
        col = np.where((k > 1 - 2.0 / max(3, larg))[..., None], col * 0.8, col)
    elif typ in ('feuille', 'petale'):
        if typ == 'feuille':
            prof = np.minimum(np.clip(0.42 + t * 1.9, 0, 1), np.clip((1.0 - t) * 1.9, 0, 1) ** 0.75)
        else:
            prof = np.minimum(np.clip(0.4 + t * 1.3, 0, 1), np.sqrt(np.clip((1.02 - t) * 3.4, 0, 1)))
        if opt == 'dents':
            prof = prof * (1 - 0.24 * (((t * long_).astype(int) % 5) / 4.0) * (t < 0.92))
        alpha = np.where(k <= prof + 0.06 * (t < 0.97), 255.0, 0.0)
        col = mix(A, b, np.clip(t * 1.7, 0, 1))
        col = mix(col, x3, np.clip((t - 0.6 + grain * 0.1) * 3.2, 0, 1))
        nerv = ((t * long_ - k * larg * 0.55).astype(int) % (6 if typ == 'feuille' else 5)) == 0
        col = np.where(nerv[..., None], np.minimum(col * (1.14 if typ == 'feuille' else 0.9) + 4, 255), col)
        mid = k < 1.3 / max(2, larg)
        col = np.where((mid & (t < 0.94))[..., None], np.minimum(col * 1.25 + 18, 255), col)
        lis = k > prof - 2.4 / max(3, larg)
        col = np.where((lis & (larg >= 5))[..., None], col * (0.72 if typ == 'feuille' else 1.08), col)
        if opt == 'lueur':
            lum = t > 0.8
        col = col * (1 + grain * 0.07)[..., None]
        if f == 'down':
            col = col * 0.86
    elif typ == 'verrue':                                            # petale epais, pustules claires cernees
        col = mix(A, b, np.clip(0.2 + n * 0.9, 0, 1))
        for _ in range(w * h // 260):
            x0, y0, r0 = rng.randint(0, w), rng.randint(0, h), rng.uniform(0.8, 1.6)
            r = np.hypot(xx - x0, yy - y0)
            col = np.where(((r < r0 + 1) & (r >= r0))[..., None], a * 0.62, col)
            col = np.where((r < r0)[..., None], x3 * (1 - 0.12 * r / r0)[..., None], col)
        col = col * (1 + grain * 0.08)[..., None]
    elif typ == 'interieur':
        plis = np.abs(np.sin(s * larg * 0.42 + n * 1.6))
        col = mix(A, b, np.clip(plis * 0.7 + n * 0.4, 0, 1))
        pts = (rng.rand(h, w) > 0.955) & (bord > 0)
        col = np.where(pts[..., None], x3, col)
        lum = pts
        glow[v:v + h, u:u + w, :3] = np.clip(col * 0.26, 0, 255)
        glow[v:v + h, u:u + w, 3] = 255
    elif typ == 'liane':
        ray = ((t * long_ + k * 1.5 + n * 0.8).astype(int) % 6) < 1
        col = np.where(ray[..., None], b * 0.7 + a * 0.3, A * (0.86 + 0.32 * n)[..., None])
        col = col * (1.1 - 0.3 * k)[..., None]
    elif typ == 'laque':
        col = mix(A, b, np.clip(k * 0.9, 0, 1))
        col = np.where(((s > -0.5) & (s < -0.15) & (np.abs(t - 0.5) < 0.38))[..., None], col * 0.45 + 140, col)
    elif typ == 'urne':
        col = mix(A, b, np.clip((n - 0.25) * 1.5, 0, 1))
        ti = np.clip((t * long_).astype(int), 0, long_ - 1) // 4            # coulures dans le sens de la longueur
        tache = noise2(larg, max(2, long_ // 4 + 1), c.seed * 5 + 3, 2.0)[ti, xx if larg == w else yy]
        col = np.where((tache > 0.72)[..., None], x3, col)
        col = np.where(((tache > 0.66) & (tache <= 0.72))[..., None], col * 0.7, col)
        col = np.where((k > 1 - 2.0 / max(3, larg))[..., None], col * 0.8, col)
        if opt == 'lueur':
            glow[v:v + h, u:u + w, :3] = np.clip(col * np.where(tache > 0.66, 0.1, 0.62)[..., None], 0, 255)
            glow[v:v + h, u:u + w, 3] = 255
        col = col * (1 + grain * 0.07)[..., None]
    elif typ == 'epine':
        col = mix(A, b, np.clip(t * 1.2, 0, 1)) * (1.06 - 0.2 * k)[..., None]
    elif typ == 'tissu':
        T = (t * long_).astype(int)
        L = xx if larg == w else yy
        bande = (T // 4) % 4
        zig = np.abs(L % 8 - 4) // 1 % 4
        col = np.where((bande == 1)[..., None], x3, A)
        col = np.where((bande == 3)[..., None], b * 0.5 + a * 0.2, col)
        col = np.where(((bande == 1) & (T % 4 == zig))[..., None], b, col)
        col = np.where(((bande == 2) & (T % 4 == 0))[..., None], b, col)
        col = np.where(((L + T) % 2 == 0)[..., None], col * 0.93, col)
        col = np.where((t > 1 - 1.5 / long_)[..., None], b, col)
    else:                                                            # rosee
        gx, gy = (xx + 0.5) / w * 2 - 1, (yy + 0.5) / h * 2 - 1
        col = mix(A, b, np.clip(1.1 - np.hypot(gx + 0.3, gy + 0.3), 0, 1))
        lum[:] = True
    col = np.clip(col, 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum.any():
        m = lum & (alpha > 0)
        g = glow[v:v + h, u:u + w]
        g[m, :3] = col[m] * (0.6 if typ == 'rosee' else 1.0)
        g[m, 3] = 255


texture.paint_face = paint_face
