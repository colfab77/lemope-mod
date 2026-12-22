"""Matieres du peuple d'Egypte.  Les vivants portent le feu du soleil (or, orange), les morts la flamme des ames (turquoise).

Les matieres g_... simples reutilisent les types de matieres_epique ; types propres a ce fichier (table MES) :
- bandage : bandes de lin enroulees en travers de la piece (option ame : lueur entre les bandes) ;
- ecaille : losanges a arete claire ; ventre : larges plaques ventrales ;
- raye : rayures du nemes ; ousekh : rangs de perles du collier ; tissu : lin plisse, bas dechire ou ourle.
"""
import numpy as np
import chemins_egypte  # noqa: F401
import matieres_epique
import texture
from texture import noise2
from matieres_epique import _axe, _mix

SIMPLES = {
    'g_lapis': ('metal', (30, 60, 150), (96, 150, 240)),
    'g_turquoise': ('metal', (34, 146, 150), (150, 240, 228)),
    'g_cornaline': ('metal', (172, 46, 30), (244, 136, 84)),
    'g_bronze': ('metal', (140, 88, 44), (238, 190, 116)),
    'g_acier': ('metal', (196, 186, 164), (255, 250, 232)),
    'g_vert': ('metal', (76, 120, 100), (170, 206, 170)),
    'g_or_use': ('metal', (166, 116, 44), (226, 182, 96)),
    'g_os': ('peau', (224, 208, 172), (168, 138, 96)),
    'g_os2': ('corne', (232, 220, 188), (150, 118, 80)),
    'g_chair': ('peau', (84, 62, 48), (48, 34, 30)),
    'g_calcaire': ('pierre', (226, 210, 178), (176, 150, 108)),
    'g_calcaire2': ('pierre', (190, 166, 126), (136, 108, 72)),
    'g_calc_rune': ('pierre', (214, 196, 160), (70, 226, 206), 'rune'),
    'g_ame': ('lueur', (50, 214, 194), (222, 255, 246)),
    'g_soleil': ('lueur', (255, 160, 40), (255, 240, 160)),
    'g_oeil_soleil': ('oeil', (255, 190, 40), (40, 10, 6)),
    'g_oeil_ame': ('lueur', (90, 240, 220), (236, 255, 250)),
    'g_flamme': ('plume', (14, 92, 104), (40, 200, 186), (214, 255, 244), 'lueur'),
    'g_flamme_sol': ('plume', (180, 60, 20), (246, 150, 40), (255, 240, 160), 'lueur'),
    'g_pl_lapis': ('plume', (22, 40, 112), (44, 88, 190), (240, 190, 80)),
    'g_pl_turquoise': ('plume', (24, 110, 120), (60, 186, 180), (240, 200, 100)),
    'g_pl_cornaline': ('plume', (120, 28, 22), (196, 62, 38), (246, 196, 96)),
    'g_pl_or': ('plume', (170, 104, 30), (232, 176, 66), (255, 236, 160)),
    'g_noir': ('peau', (20, 16, 20), (10, 8, 12)),
    'g_gueule': ('peau', (140, 30, 40), (80, 12, 24)),
    'g_croc': ('corne', (248, 240, 216), (206, 180, 130)),
    'g_griffe': ('corne', (58, 40, 34), (24, 16, 16)),
    'g_cuir': ('cuir', (92, 48, 32), (196, 146, 62)),
    'g_ebene': ('bois', (56, 34, 26), (32, 18, 14)),
}
MES = {
    'g_bande': ('bandage', (222, 204, 164), (146, 116, 76), ''),
    'g_bande_sale': ('bandage', (188, 162, 118), (108, 82, 54), ''),
    'g_bande_ame': ('bandage', (214, 194, 152), (124, 96, 64), 'ame'),
    'g_ec_sable': ('ecaille', (178, 120, 50), (98, 56, 24), (236, 188, 100)),
    'g_ec_brun': ('ecaille', (104, 62, 32), (52, 28, 18), (170, 110, 54)),
    'g_ec_ivoire': ('ecaille', (232, 222, 200), (176, 154, 128), (255, 252, 240)),
    'g_ec_lapis': ('ecaille', (36, 70, 150), (18, 34, 88), (92, 146, 226)),
    'g_ventre': ('ventre', (236, 212, 160), (168, 122, 70)),
    'g_ventre_iv': ('ventre', (250, 236, 214), (206, 164, 148)),
    'g_nemes': ('raye', (232, 176, 56), (30, 58, 146)),
    'g_nemes_mort': ('raye', (190, 146, 70), (36, 84, 96)),
    'g_ousekh': ('ousekh', (228, 168, 52), (30, 60, 150)),
    'g_lin': ('tissu', (232, 216, 180), (170, 142, 100), 'dechire'),
    'g_lin_sale': ('tissu', (178, 150, 106), (104, 78, 52), 'dechire'),
    'g_lin_fin': ('tissu', (246, 238, 220), (232, 176, 60), 'ourlet'),
    'g_lin_bleu': ('tissu', (34, 62, 142), (236, 182, 62), 'ourlet'),
    'g_lin_nuit': ('tissu', (26, 44, 66), (60, 214, 196), 'ame'),
}
matieres_epique.MATIERES.update(SIMPLES)
for _n, _d in list(SIMPLES.items()) + list(MES.items()):
    texture.PAL[_n] = _d[1]
_suivant = texture.paint_face


def _long(c, f, w, h):
    """Coordonnees en texels (le long de la piece, en travers) : la longueur est z pour un segment, y pour un bloc debout."""
    yy, xx = np.mgrid[0:h, 0:w]
    if c.size[2] >= c.size[1]:                                        # couche ou segment
        if f in ('up', 'down'):
            return (h - 1 - yy if f == 'up' else yy), xx
        if f in ('east', 'west'):
            return (w - 1 - xx if f == 'east' else xx), yy
    return yy, xx


def paint_face(img, glow, c, f, u, v, w, h):
    if c.mat not in MES:
        return _suivant(img, glow, c, f, u, v, w, h)
    d = MES[c.mat]
    typ, a, b = d[0], np.array(d[1], float), np.array(d[2], float)
    rng = np.random.RandomState((c.seed * 31 + sum(ord(x) for x in f) * 7) % 2**31)
    yy, xx = np.mgrid[0:h, 0:w]
    grain = rng.rand(h, w) - 0.5
    n = noise2(w, h, c.seed * 13 + 1, 5)
    bord = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    lo, tr = _long(c, f, w, h)
    alpha = np.full((h, w), 255.0)
    lum = np.zeros((h, w), bool)
    base = np.array(np.broadcast_to(a, (h, w, 3)), float)
    if typ == 'bandage':
        sens = 1 if (c.seed + len(f)) % 2 else -1
        p = lo + tr * 0.28 * sens + (n - 0.5) * 1.2 + 40
        k = (p // 4).astype(int)
        r = p - k * 4
        ton = 0.86 + 0.2 * ((k * 7 + c.seed) % 5) / 4
        col = base * ton[..., None] * (1 + grain * 0.07)[..., None]
        col = np.where((r < 1)[..., None], col * 0.35 + b * 0.55, col)
        col = np.where((r >= 3)[..., None], np.minimum(col * 1.07 + 6, 255), col)
        tache = noise2(w, h, c.seed * 7 + 3, 6) > 0.68
        col = np.where(tache[..., None], col * 0.62 + b * 0.38, col)
        if d[3] == 'ame':
            trou = (r < 1.5) & (noise2(w, h, c.seed * 3 + 9, 4) > 0.55)
            col = np.where(trou[..., None], np.array([70, 226, 206.0]), col)
            lum = trou
    elif typ == 'ecaille':
        X, Y = np.abs((tr + (lo // 4 % 2) * 2) % 4 - 1.5), lo % 4       # ecailles rondes, comme des tuiles
        haut = np.array(d[3], float)
        col = base * (0.94 + 0.16 * n)[..., None]
        motif = noise2(w, h, c.seed * 3 + 5, 7) > 0.6
        col = np.where(motif[..., None], col * 0.55 + b * 0.45, col)
        col = np.where((((Y == 3) & (X < 1)) | ((Y == 2) & (X > 1)))[..., None], col * 0.45 + b * 0.55, col)
        col = np.where(((Y == 1) & (X < 1))[..., None], col * 0.5 + haut * 0.5, col)
        if f == 'down':
            col = col * 0.85
    elif typ == 'ventre':
        r = lo % 4
        col = base * (1 + grain * 0.05)[..., None]
        col = np.where((r == 3)[..., None], b, col)
        col = np.where((r == 0)[..., None], np.minimum(col * 1.05 + 5, 255), col)
        col = np.where((bord == 0)[..., None], col * 0.86, col)
    elif typ == 'raye':
        r = (lo + (c.seed % 2) * 0) % 5
        col = np.where((r < 2)[..., None], b, base) * (1 + grain * 0.08)[..., None]
        col = np.where((r == 2)[..., None], np.minimum(a * 1.12 + 16, 255), col)
        col = np.where((bord == 0)[..., None], col * 0.8, col)
    elif typ == 'ousekh':
        rangs = [a, b, np.array([40, 170, 164.0]), a, np.array([190, 54, 34.0])]
        k = (lo // 2).astype(int)
        col = np.stack([np.stack([x[i] for x in rangs])[k % 5] for i in range(3)], -1)
        perle = (tr + k) % 3 == 0
        col = np.where((perle & (k % 5 != 0) & (k % 5 != 3))[..., None], col * 0.62, col)
        col = np.where(((lo % 2 == 0))[..., None], np.minimum(col * 1.12 + 8, 255), col)
    elif typ == 'tissu':
        t, s = _axe(f, w, h)
        lg = max(w, h)
        pli = np.sin((s * min(w, h) * 0.5) * 1.5 + c.seed)
        col = base * (0.93 + 0.1 * pli)[..., None] * (1 + grain * 0.05)[..., None]
        if d[3] == 'ourlet':
            fin = (1 - t) * lg
            col = np.where(((fin < 3) & (fin >= 1))[..., None], b, col)
            col = np.where(((np.abs(s) > 1 - 2.1 / max(2, min(w, h))) & (min(w, h) >= 6))[..., None], b * 0.92, col)
        else:
            dec = noise2(min(w, h), 1, c.seed * 5 + 3, 1.3)[0]
            i = np.clip(((s + 1) * 0.5 * min(w, h)).astype(int), 0, min(w, h) - 1)
            lim = 1.0 - 0.34 * dec[i]
            alpha = np.where(t <= lim, 255.0, 0.0)
            trou = (noise2(w, h, c.seed * 9 + 2, 3) > 0.84) & (t > 0.35)
            alpha = np.where(trou, 0.0, alpha)
            if min(w, h) <= 1 or min(c.size) < 0.7 and min(w, h) <= 2:       # tranche d'une bande : invisible
                alpha[:] = 0.0
            if d[3] == 'ame':
                br = (lim - t) * lg
                col = _mix(col, b, np.clip(1 - br / 6, 0, 1) * 0.8)
                lum = (br < 2.4) & (br >= 0)
            else:
                col = _mix(col, b, np.clip(t * 1.2 - 0.4, 0, 1) * 0.7)
    col = np.clip(col, 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum.any():
        lum = lum & (alpha > 0)
        glow[v:v + h, u:u + w, :3] = np.where(lum[..., None], col, 0)
        glow[v:v + h, u:u + w, 3] = np.where(lum, 255, 0)


texture.paint_face = paint_face
