"""Matieres des gobelins (g_...).  Les genres deja connus (bois, corne, meche, poil, lueur, oeil...) viennent de
matieres_epique ; ici : peau verruqueuse, fer rouille, mailles, chiffon dechire, main rouge du clan, feu follet."""
import numpy as np
import chemins_gobelins  # noqa: F401
import matieres_epique as ME
import texture
from texture import noise2

# dos, ventre, ombre, oeil : la peau vire du vert au brique quand on monte dans les castes ; le roi est vert-noir
ROBES = {
    'larbin': ((142, 158, 62), (186, 184, 104), (84, 98, 40), (255, 214, 50)),
    'rodeur': ((98, 132, 58), (150, 166, 92), (54, 80, 38), (255, 190, 40)),
    'egorgeur': ((96, 122, 92), (142, 158, 122), (52, 72, 60), (255, 70, 40)),
    'chamane': ((106, 148, 116), (164, 190, 150), (56, 92, 80), (130, 255, 120)),
    'soldat': ((146, 128, 58), (182, 160, 92), (90, 74, 38), (255, 176, 40)),
    'broyeur': ((156, 100, 56), (190, 140, 92), (98, 56, 36), (255, 150, 40)),
    'capitaine': ((158, 70, 48), (190, 112, 80), (96, 36, 32), (255, 206, 70)),
    'roi': ((74, 98, 54), (124, 132, 82), (36, 52, 34), (255, 96, 30)),
}

M = {
    'g_griffe': ('corne', (70, 60, 50), (26, 22, 22)),
    'g_dent': ('corne', (232, 214, 160), (156, 122, 70)),
    'g_os': ('corne', (222, 212, 184), (160, 142, 108)),
    'g_crane': ('crane', (216, 204, 172), (132, 112, 82)),
    'g_gueule': ('peau', (120, 26, 32), (64, 12, 20)),
    'g_noir': ('peau', (24, 20, 22), (12, 10, 12)),
    'g_fer': ('rouille', (104, 106, 112), (122, 76, 48)),
    'g_fer2': ('rouille', (66, 66, 74), (92, 56, 40)),
    'g_lame': ('rouille', (164, 168, 174), (124, 84, 58)),
    'g_fil': ('metal', (196, 200, 206), (244, 246, 250)),
    'g_or': ('metal', (196, 140, 48), (250, 220, 130)),
    'g_maille': ('maille', (112, 112, 118), (48, 46, 52)),
    'g_cuir': ('cuir', (98, 64, 42), (60, 38, 28)),
    'g_cuir2': ('cuir', (58, 42, 36), (104, 74, 48)),
    'g_bois': ('bois', (112, 78, 48), (70, 46, 30)),
    'g_bois2': ('bois', (74, 54, 42), (44, 30, 26)),
    'g_corde': ('bois', (174, 144, 96), (116, 90, 56)),
    'g_sac': ('chiffon', (148, 118, 78), (100, 76, 50), 'plein'),
    'g_bande': ('chiffon', (190, 174, 140), (134, 114, 84), 'plein'),
    'g_haillon': ('chiffon', (112, 88, 62), (66, 50, 38)),
    'g_rouge': ('chiffon', (140, 30, 28), (76, 16, 20)),
    'g_rouge_main': ('chiffon', (120, 24, 24), (64, 14, 18), 'main', (232, 206, 160)),
    'g_nuit': ('chiffon', (56, 50, 66), (30, 26, 38)),
    'g_nuit_p': ('chiffon', (56, 50, 66), (30, 26, 38), 'uni'),
    'g_robe': ('chiffon', (84, 60, 92), (46, 32, 56)),
    'g_loup': ('poil', (104, 100, 98), (62, 58, 60)),
    'g_m_loup': ('meche', (74, 70, 70), (112, 106, 102), (164, 156, 146)),
    'g_ours': ('poil', (74, 50, 36), (42, 28, 24)),
    'g_m_ours': ('meche', (46, 30, 26), (80, 54, 38), (124, 88, 58)),
    'g_crin': ('meche', (26, 20, 24), (52, 34, 34), (120, 40, 30)),
    'g_pl_noire': ('plume', (26, 24, 34), (50, 48, 66), (96, 90, 116)),
    'g_pl_rouge': ('plume', (90, 18, 20), (160, 36, 28), (222, 120, 50)),
    'g_main': ('main', (176, 28, 24), (120, 14, 16)),
    'g_feu': ('feu', (40, 190, 70), (226, 255, 170)),
    'g_follet': ('lueur', (80, 230, 90), (230, 255, 190)),
    'g_venin': ('lueur', (130, 220, 40), (224, 255, 120)),
    'g_fiole': ('glace', (90, 180, 50), (210, 255, 140)),
    'g_braise': ('lueur', (255, 110, 30), (255, 220, 120)),
    'g_pierre': ('pierre', (112, 108, 104), (66, 62, 62)),
    'g_j_peau': ('peau', (200, 150, 120), (176, 128, 100)),
    'g_j_haut': ('peau', (60, 160, 160), (48, 132, 134)),
    'g_j_bas': ('peau', (62, 60, 124), (48, 46, 100)),
}
ME.MATIERES.update(M)


def robe(nom):
    dos, ventre, ombre, oeil = ROBES[nom]
    ME.MATIERES.update({
        'g_peau': ('verrue', dos, ombre), 'g_peau2': ('verrue', tuple(int(x * 0.8) for x in dos), ombre),
        'g_ventre': ('verrue', ventre, dos), 'g_conque': ('verrue', tuple(int(a * 0.55 + b * 0.45) for a, b in zip(ventre, (176, 84, 78))), ombre),
        'g_nez': ('verrue', tuple(int(a * 0.72 + b * 0.28) for a, b in zip(dos, (190, 84, 60))), ombre),
        'g_oeil': ('oeil', oeil, (20, 10, 8))})
    for n, d in ME.MATIERES.items():
        texture.PAL[n] = d[1]


robe('larbin')
MIENS = ('verrue', 'rouille', 'maille', 'chiffon', 'main', 'feu', 'crane')
_suivant = texture.paint_face

# la Main Rouge : quatre doigts crochus et un pouce (marque du clan)
MAIN = ['.#...#..#.',
        '.#...#..#.',
        '.##..#..#.',
        '..#.##.##.',
        '#.##.#.#..',
        '#.#######.',
        '#..######.',
        '##.######.',
        '.########.',
        '..#######.',
        '...#####..',
        '...####...']
MAIN = np.array([[c == '#' for c in l] for l in MAIN])


def main_masque(t, s, ratio):
    """Pochoir de la main centre sur la face ; t le long, s en travers ; ratio = longueur / largeur de la face."""
    H, W = MAIN.shape
    x = (s * 0.5 / 0.86 + 0.5) * W
    y = H / 2 + (0.5 - t) * ratio * W / 0.86
    ok = (x >= 0) & (x < W) & (y >= 0) & (y < H)
    return ok & MAIN[np.clip(y.astype(int), 0, H - 1), np.clip(x.astype(int), 0, W - 1)]


def paint_face(img, glow, c, f, u, v, w, h):
    d = ME.MATIERES.get(c.mat)
    if d is None or d[0] not in MIENS:
        return _suivant(img, glow, c, f, u, v, w, h)
    typ, a, b = d[0], np.array(d[1], float), np.array(d[2], float)
    rng = np.random.RandomState((c.seed * 31 + sum(ord(x) for x in f) * 7) % 2**31)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    side = f in ME.SIDE
    bord = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    grain = rng.rand(h, w) - 0.5
    n = noise2(w, h, c.seed * 13 + 1, 4)
    n2 = noise2(w, h, c.seed * 17 + 5, 1.8)
    t, s = ME._axe(f, w, h)
    long_, trav = (w, h) if f in ('east', 'west') else (h, w)
    alpha = np.full((h, w), 255.0)
    lum = np.zeros((h, w), bool)
    A = np.array(np.broadcast_to(a, (h, w, 3)))
    if typ == 'verrue':
        col = A * (1 + (n - 0.5) * 0.18)[..., None]
        m = n2 > 0.7
        col = np.where(m[..., None], col * 0.7 + b * 0.3, col)
        col = np.where((n2 < 0.2)[..., None], np.minimum(col * 1.13 + 6, 255), col)
        pli = (np.sin(t * long_ * 0.95 + n * 5) > 0.88) & (min(w, h) >= 5)
        col = np.where(pli[..., None], col * 0.84, col)
        if min(w, h) >= 5:
            for _ in range(max(1, w * h // 70)):                      # verrues : point clair, ombre dessous
                x, y = rng.randint(1, w - 1), rng.randint(1, h - 1)
                col[y, x] = np.minimum(col[y, x] * 1.3 + 14, 255)
                col[y + 1 if y + 1 < h else y, x] = col[y, x] * 0.55
        if side:
            col = col * (1.12 - gy * 0.28)[..., None]
        elif f == 'down':
            col = col * 0.74
        if min(w, h) >= 4:
            col = np.where((bord == 0)[..., None], col * 0.88, col)
    elif typ == 'rouille':
        col = A * (1.08 - gy * 0.26 + grain * 0.10)[..., None]
        col = np.where((bord == 0)[..., None], np.minimum(col * 1.28 + 10, 255), col)
        if min(w, h) >= 5:
            col = np.where((bord == 1)[..., None], col * 0.72, col)
        r = n + n2 * 0.55
        col = np.where((r > 1.0)[..., None], b * (0.8 + 0.5 * n2)[..., None], col)
        col = np.where((r > 1.2)[..., None], b * 0.55, col)
        if min(w, h) >= 9:                                            # rivets
            for y, x in ((2, 2), (2, w - 3), (h - 3, 2), (h - 3, w - 3)):
                col[y, x] = np.minimum(a * 1.6, 255)
                col[min(h - 1, y + 1), x] = a * 0.4
        ray = ((xx * 2 + yy + c.seed) % 23 == 0) & (n2 > 0.4)
        col = np.where(ray[..., None], col * 0.7, col)
    elif typ == 'maille':
        k = (xx + (yy // 2) * 1) % 3
        col = np.where(((k == 0) | (yy % 2 == 1) & (k == 1))[..., None], b, A) * (1.1 - 0.25 * gy + (n - 0.5) * 0.2)[..., None]
        col = np.where((n > 0.72)[..., None], col * 0.6 + np.array([120, 62, 32]) * 0.4, col)
    elif typ == 'chiffon':
        opt = d[3] if len(d) > 3 else ''
        q = ((t * long_).astype(int) + ((s + 1) * trav).astype(int) % 2) % 3
        col = A * (0.96 + 0.05 * q + (n - 0.5) * 0.3)[..., None]
        plis = np.sin((s + 1) * trav * 0.55 + n * 3)
        col = np.where((plis > 0.7)[..., None], col * 0.6 + b * 0.4, col)
        if opt in ('plein', 'uni'):
            if side:
                col = col * (1.1 - gy * 0.3)[..., None]
            if min(w, h) >= 7 and opt == 'plein':                     # piece recousue
                x0, y0 = rng.randint(1, w - 5), rng.randint(1, h - 5)
                p = (xx >= x0) & (xx < x0 + 5) & (yy >= y0) & (yy < y0 + 5)
                e = p & ((xx == x0) | (xx == x0 + 4) | (yy == y0) | (yy == y0 + 4))
                col = np.where(p[..., None], col * 0.72 + 20, col)
                col = np.where((e & ((xx + yy) % 2 == 0))[..., None], np.array([206, 186, 140.0]), col)
        else:
            col = ME._mix(col, b, np.clip(t * 1.1 - 0.45, 0, 1))
            dent = noise2(max(trav, 2), 1, c.seed * 5 + 3, 1.3)[0]
            i = np.clip(((s + 1) / 2 * trav).astype(int), 0, trav - 1)
            fin = 1.0 - 0.34 * dent[i] - 0.05 * (i % 3 == 0)
            alpha = np.where(t <= fin, 255.0, 0.0)
            trous = (noise2(w, h, c.seed * 29, 2.2) > 0.80) & (t > 0.45)
            alpha = np.where(trous, 0.0, alpha)
            col = np.where(((fin - t) * long_ < 1.5)[..., None], col * 0.6, col)
            if opt == 'main':
                e = np.array(d[4], float)
                col = np.where(main_masque(0.92 - t, s * 1.25, long_ / trav * 1.25)[..., None], e * (0.86 + 0.2 * n)[..., None], col)
    elif typ == 'main':
        m = main_masque(t, s, long_ / trav)
        col = ME._mix(A, b, np.clip((n - 0.4) * 2, 0, 1))
        alpha = np.where(m & (n2 < 0.86), 255.0, 0.0)
    elif typ == 'feu':
        bosse = noise2(max(long_, 2), 1, c.seed * 7, 2.2)[0][np.clip((t * long_).astype(int), 0, long_ - 1)]
        prof = np.sin(np.clip(t * 0.9 + 0.12, 0, 1) * np.pi) ** 0.8 * (0.7 + 0.45 * bosse)
        alpha = np.where(np.abs(s) <= prof, 255.0, 0.0)
        col = ME._mix(A, b, np.clip(1.3 - np.abs(s) / np.maximum(prof, 0.05) - t * 0.6, 0, 1))
        lum[:] = True
    elif typ == 'crane':
        col = A * (1 + (n - 0.5) * 0.2 + grain * 0.06)[..., None]
        if side:
            col = col * (1.1 - gy * 0.28)[..., None]
        fi = np.abs(n - 0.52) < 0.025
        col = np.where((fi & (min(w, h) >= 5))[..., None], b * 0.75, col)
        col = np.where((n2 > 0.74)[..., None], col * 0.6 + b * 0.4, col)
    col = np.clip(col, 0, 255)
    lum &= alpha > 0
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum.any():
        glow[v:v + h, u:u + w, :3] = np.where(lum[..., None], col, 0)
        glow[v:v + h, u:u + w, 3] = np.where(lum, 255, 0)


texture.paint_face = paint_face
