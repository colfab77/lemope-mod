"""Matieres du clan de Noel. Chaque matiere = (sorte de peinture, couleur) ; les lutins changent de teinte.

Sortes : peau, poil (cheveux, barbe), fourrure, velours, brode (velours a rinceaux d'or), cuir, fer, or, bois,
oeil (iris allume), lueur (tout s'allume), sucre (sucre d'orge raye), papier (emballage), ruban, os, uni.
"""
import numpy as np
import chemins_noel  # noqa: F401
import texture
import dense2
from texture import noise2

BASE = {
    'n_peau': ('peau', (222, 176, 150)), 'n_peau_f': ('peau', (242, 222, 210)), 'n_peau_l': ('peau', (196, 164, 120)),
    'n_nez': ('peau', (204, 132, 112)), 'n_levre': ('uni', (158, 34, 44)), 'n_sourcil': ('uni', (206, 210, 218)),
    'n_barbe': ('poil', (224, 228, 236)), 'n_cheveux': ('poil', (222, 224, 232)),
    'n_fourrure': ('fourrure', (232, 226, 212)), 'n_poil_noir': ('fourrure', (64, 54, 54)), 'n_renne': ('fourrure', (122, 92, 70)),
    'n_renne_c': ('fourrure', (206, 192, 170)), 'n_renne_n': ('fourrure', (66, 50, 42)),
    'n_rouge': ('velours', (150, 22, 30)), 'n_brode': ('brode', (142, 20, 28)), 'n_sombre': ('velours', (74, 12, 20)),
    'n_noir': ('velours', (50, 44, 50)), 'n_haillon': ('haillon', (62, 52, 56)), 'n_doublure': ('haillon', (104, 20, 26)), 'n_cagoule': ('velours', (40, 34, 40)),
    'n_blanc': ('velours', (236, 232, 226)), 'n_tunique': ('velours', (36, 84, 52)), 'n_tunique2': ('velours', (138, 26, 32)),
    'n_cuir': ('cuir', (66, 42, 30)), 'n_cuir_n': ('cuir', (40, 32, 32)),
    'n_fer': ('fer', (74, 76, 88)), 'n_acier': ('fer', (178, 188, 202)), 'n_rouille': ('fer', (84, 66, 60)), 'n_or': ('or', (232, 184, 76)),
    'n_bois': ('bois', (92, 58, 36)), 'n_bois_r': ('bois', (124, 24, 28)), 'n_verge': ('bois', (120, 86, 54)), 'n_corne': ('os', (104, 88, 76)),
    'n_ramure': ('os', (204, 178, 134)), 'n_sabot': ('uni', (38, 32, 32)), 'n_dent': ('uni', (240, 234, 214)),
    'n_oeil_b': ('oeil', (120, 210, 255)), 'n_oeil_o': ('oeil', (255, 196, 40)), 'n_oeil_r': ('lueur', (255, 84, 30)), 'n_oeil_noir': ('uni', (20, 16, 18)),
    'n_glace': ('lueur', (150, 224, 255)), 'n_braise': ('lueur', (255, 122, 36)), 'n_etoile': ('lueur', (255, 226, 130)), 'n_nez_r': ('lueur', (255, 50, 40)),
    'n_givre': ('lueur', (84, 150, 200)), 'n_houx': ('velours', (28, 96, 48)), 'n_baie': ('uni', (200, 26, 34)),
    'n_sucre': ('sucre', (238, 234, 226)), 'n_papier': ('papier', (156, 26, 34)), 'n_papier2': ('papier', (30, 92, 62)), 'n_papier3': ('papier', (44, 60, 116)),
    'n_ruban': ('or', (232, 184, 76)), 'n_toile': ('velours', (122, 84, 58)), 'n_gueule': ('uni', (70, 8, 14)),
}
FINES = {'n_oeil_b': 6, 'n_oeil_o': 6, 'n_brode': 4, 'n_papier': 3, 'n_papier2': 3, 'n_papier3': 3, 'n_barbe': 3, 'n_cheveux': 3,
         'n_sucre': 3, 'n_fourrure': 3, 'n_levre': 4, 'n_sourcil': 4}
VIVES = tuple(k for k, (s, c) in BASE.items() if s in ('oeil', 'lueur', 'uni', 'or', 'peau', 'sucre', 'papier'))
dense2.FIN.update(FINES)
texture.PAL.update({k: c for k, (s, c) in BASE.items()})

# Lutins : (tunique, seconde teinte, peau)
LUTINS = {'sapin': ((36, 84, 52), (138, 26, 32), (204, 170, 124)), 'garance': ((142, 28, 34), (36, 70, 50), (214, 176, 140)),
          'nuit': ((40, 48, 88), (150, 168, 192), (168, 176, 160))}


def variante(nom=None):
    P = texture.PAL
    P.update({k: c for k, (s, c) in BASE.items()})
    if nom in LUTINS:
        P['n_tunique'], P['n_tunique2'], P['n_peau_l'] = LUTINS[nom]


_ancien = texture.paint_face


def paint_face(img, glow, c, f, u, v, w, h):
    if c.mat not in BASE:
        return _ancien(img, glow, c, f, u, v, w, h)
    sorte = BASE[c.mat][0]
    P = texture.PAL
    base = np.array(P[c.mat], float)
    or_ = np.array(P['n_or'], float)
    rng = np.random.RandomState((c.seed * 11 + sum(map(ord, f)) * 17) % 2**31)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    n1 = noise2(w, h, c.seed * 13 + 1, 4)
    cote = f in ('north', 'south', 'east', 'west')
    col = np.repeat(base[None, None], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    s = 1.0 + (n1 - 0.5) * 0.06 + ((0.06 - gy * 0.14) if cote else (0.08 if f == 'up' else -0.18))
    lum = None

    if sorte == 'peau':
        s = 1.0 + (n1 - 0.5) * 0.04 + ((0.04 - gy * 0.07) if cote else (0 if f == 'up' else -0.1))
    elif sorte == 'uni':
        s = np.ones((h, w))
    elif sorte in ('poil', 'fourrure'):
        # meches : colonnes de clair et d'ombre de longueur variable
        long_ = h >= w or cote
        q, t, nq, nt = (xx, yy, w, h) if long_ else (yy, xx, h, w)
        m = rng.rand(nq + 1)[q] - 0.5
        deca = rng.randint(0, 5, nq + 1)[q]
        k = 1.0 if sorte == 'poil' else 0.6
        s = s + m * 0.24 * k
        s = s - 0.16 * k * (((t + deca) % 6) == 5) + 0.1 * k * (((t + deca) % 6) == 0)
        if sorte == 'fourrure' and cote and h >= 4:
            alpha = np.where((h - 1 - yy) < rng.randint(0, 2, w + 1)[xx], 0, 255)      # bas effiloche
    elif sorte in ('velours', 'brode', 'haillon'):
        s = s + np.sin(xx * 0.8 + n1 * 5) * 0.09
        if sorte == 'brode' and cote and min(w, h) >= 6:
            cx = np.abs(xx - (w - 1) / 2)
            vague = np.abs(cx - (w * 0.24 + np.sin(yy * 0.55 + (c.seed % 5)) * w * 0.14)) < 0.6
            bande = (h - 1 - yy) < max(3, h * 0.2)
            losange = ((cx + ((yy % 8) - 3.5).__abs__()) < 2.6) & ((cx + ((yy % 8) - 3.5).__abs__()) > 1.2) & bande
            fil = (vague & (gy > 0.35)) | losange | (e == 0) | (bande & ((h - 1 - yy) == int(max(3, h * 0.2)) - 1))
            col = np.where(fil[..., None], or_ * 0.92, col)
        if sorte == 'haillon' and cote and h >= 5:
            coupe = rng.randint(0, max(2, h // 4), w // 2 + 2)[xx // 2]
            alpha = np.where((h - 1 - yy) < coupe, 0, 255)
            s = s - 0.12 * (noise2(w, h, c.seed + 5, 2) > 0.7)
    elif sorte == 'cuir':
        s = s + (noise2(w, h, c.seed * 5 + 2, 1.2) - 0.5) * 0.16
        if min(w, h) >= 5:
            col = np.where(((e == 1) & ((xx + yy) % 2 == 0))[..., None], base * 1.5 + 26, col)
    elif sorte == 'fer':
        s = s + (0.12 - gy * 0.2 if cote else 0.06) + (noise2(w, h, c.seed + 9, 1.5) - 0.5) * 0.14
        if min(w, h) >= 4:
            col = np.where((e == 0)[..., None], np.minimum(base * 1.32 + 8, 255), col)
            raye = np.abs((xx + yy * 2 + c.seed) % 13) == 0
            col = np.where((raye & (e > 0))[..., None], base * 0.7, col)
    elif sorte == 'or':
        s = s + (0.16 - gy * 0.32 if cote else 0.12)
        col = np.where((noise2(w, h, c.seed + 6, 1.4) > 0.76)[..., None], np.minimum(base * 1.06 + (14, 22, 40), 255), col)
    elif sorte == 'bois':
        t = xx if h >= w else yy
        s = s + (rng.rand(max(w, h) + 1)[t] - 0.5) * 0.24
    elif sorte == 'os':
        t = yy if h >= w else xx
        s = s + (rng.rand(max(w, h) + 1)[t] - 0.5) * 0.22
    elif sorte == 'oeil':
        s = np.ones((h, w))
        col[:] = (244, 244, 240)
        if f == 'north' and w >= 3:
            m_ = w // 2
            iris = np.abs(xx - m_ + 0.5) <= max(0.8, w / 3.4)
            pup = iris & (np.abs(xx - m_ + 0.5) < 0.6) & (yy >= h // 3)
            col = np.where(iris[..., None], base, col)
            col = np.where(pup[..., None], (20, 26, 40), col)
            col = np.where((yy == 0)[..., None], (40, 32, 36), col)
            lum = iris & ~pup & (yy > 0)
    elif sorte == 'lueur':
        s = 0.88 + 0.24 * noise2(w, h, c.seed * 3 + 7, 2)
        lum = np.ones((h, w), bool)
    elif sorte == 'sucre':
        ray = ((xx + yy + c.seed) // 3) % 2 == 0
        col = np.where(ray[..., None], (176, 24, 34), col)
    elif sorte == 'papier':
        motif = ((xx % 8) + (yy % 8) == 7) | ((xx % 8) == (yy % 8))
        flocon = motif | ((xx % 8 == 3) & (yy % 8 > 0) & (yy % 8 < 7))
        col = np.where(flocon[..., None], base * 1.5 + 34, col)
        col = np.where((e == 0)[..., None], base * 0.62, col)

    col = np.clip(col * s[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum is not None:
        g = glow[v:v + h, u:u + w]
        g[..., :3] = np.where(lum[..., None], col, g[..., :3])
        g[..., 3] = np.where(lum, 255, g[..., 3])


texture.paint_face = paint_face
