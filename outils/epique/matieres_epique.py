"""Matieres des grandes betes « epiques » (Polar Puffle, escargot polaire, cigogne-phenix).

Chaque matiere e_<nom> est decrite dans MATIERES par (type, couleurs...). Types :
- plume : vraie plume decoupee (rachis clair, barbes, bout d'une autre couleur) ; option lueur (bout lumineux)
  et ocelle (oeil de paon au bout) ;
- duvet : plumage du corps en ecailles ; metal ; corne (anneaux) ; bec ; peau (grain, veines) ;
- glace (facettes, coeur clair) ; lueur (lumineux) ; coquille (stries de croissance) ; rune (coquille gravee lumineuse) ;
- poche (membrane eclairee de l'interieur) ; bois ; cuir ; oeil.
"""
import numpy as np
import chemins_epique  # noqa: F401
import texture
from texture import noise2

MATIERES = {
    # ---------------------------------------------------------------- Polar Puffle
    'e_neige': ('duvet', (232, 240, 248), (178, 200, 224)),
    'e_neige2': ('duvet', (196, 214, 234), (138, 164, 200)),
    'e_nuit': ('duvet', (30, 44, 88), (16, 24, 54)),
    'e_pl_neige': ('plume', (240, 246, 252), (206, 222, 240), (120, 160, 210)),
    'e_pl_glace': ('plume', (150, 200, 236), (90, 150, 214), (236, 248, 255)),
    'e_pl_nuit': ('plume', (24, 34, 74), (34, 60, 122), (70, 200, 236)),
    'e_pl_crete': ('plume', (28, 40, 90), (40, 110, 190), (120, 240, 255), 'lueur'),
    'e_bec_or': ('bec', (236, 172, 52), (180, 96, 30)),
    'e_bec_fonce': ('bec', (120, 62, 34), (70, 34, 26)),
    'e_poche': ('poche', (22, 84, 136), (96, 206, 232)),
    'e_patte_nuit': ('peau', (52, 62, 92), (30, 36, 60)),
    # ---------------------------------------------------------------- escargot polaire
    'e_chair': ('peau', (92, 126, 160), (60, 86, 124)),
    'e_chair2': ('peau', (158, 190, 212), (112, 150, 184)),
    'e_manteau': ('manteau', (54, 74, 116), (110, 220, 240)),
    'e_coquille': ('coquille', (62, 72, 98), (36, 42, 64)),
    'e_coquille2': ('coquille', (104, 120, 150), (62, 74, 104)),
    'e_coquille3': ('coquille', (146, 172, 196), (92, 116, 148)),
    'e_rune': ('rune', (50, 58, 84), (110, 236, 255)),
    'e_os': ('corne', (222, 214, 190), (150, 136, 108)),
    'e_glace': ('glace', (150, 214, 244), (240, 252, 255)),
    'e_bois': ('bois', (104, 68, 42), (62, 38, 24)),
    'e_cuir': ('cuir', (120, 58, 40), (212, 170, 84)),
    'e_fer': ('metal', (92, 98, 112), (190, 198, 214)),
    'e_corde': ('bois', (168, 138, 90), (110, 84, 50)),
    # ---------------------------------------------------------------- cigogne-phenix
    'e_ivoire': ('duvet', (248, 240, 222), (226, 198, 146)),
    'e_or_duvet': ('duvet', (238, 186, 74), (176, 108, 30)),
    'e_or': ('metal', (222, 160, 48), (255, 236, 150)),
    'e_or2': ('metal', (150, 92, 30), (232, 176, 80)),
    'e_pl_ivoire': ('plume', (250, 240, 216), (244, 214, 140), (222, 150, 40)),
    'e_pl_or': ('plume', (196, 120, 30), (244, 190, 70), (255, 236, 150)),
    'e_pl_braise': ('plume', (34, 14, 20), (96, 18, 22), (255, 130, 30), 'lueur'),
    'e_pl_feu': ('plume', (170, 26, 20), (236, 84, 24), (255, 214, 90), 'lueur'),
    'e_pl_traine': ('plume', (150, 40, 22), (226, 140, 36), (255, 220, 110)),
    'e_pl_ocelle': ('plume', (206, 116, 28), (246, 196, 80), (255, 236, 160), 'ocelle'),
    'e_bec_rouge': ('bec', (206, 44, 30), (112, 16, 20)),
    'e_patte_rouge': ('peau', (196, 60, 40), (120, 26, 24)),
    'e_soleil': ('lueur', (255, 190, 60), (255, 250, 200)),
    # ---------------------------------------------------------------- communs
    'e_lueur': ('lueur', (90, 220, 255), (230, 255, 255)),
    'e_oeil_or': ('oeil', (255, 190, 40), (20, 12, 16)),
    'e_oeil_glace': ('oeil', (120, 240, 255), (10, 18, 34)),
    'e_noir': ('peau', (22, 20, 28), (12, 10, 16)),
    'e_griffe': ('corne', (54, 48, 58), (24, 20, 28)),
}
for _n, _d in MATIERES.items():
    texture.PAL[_n] = _d[1]
_suivant = texture.paint_face
SIDE = ('north', 'south', 'east', 'west')


def _axe(f, w, h):
    """(t, s) : t de 0 (pied du segment, z0) a 1 (bout, z1) ; s de -1 a 1 en travers."""
    yy, xx = np.mgrid[0:h, 0:w]
    gx, gy = (xx + 0.5) / w, (yy + 0.5) / h
    if f == 'up':
        return 1 - gy, gx * 2 - 1
    if f == 'down':
        return gy, gx * 2 - 1
    if f == 'west':
        return gx, gy * 2 - 1
    if f == 'east':
        return 1 - gx, gy * 2 - 1
    return np.full((h, w), 0.5), gx * 2 - 1


def _mix(a, b, k):
    return a * (1 - k[..., None]) + b * k[..., None]


def paint_face(img, glow, c, f, u, v, w, h):
    if c.mat not in MATIERES:
        return _suivant(img, glow, c, f, u, v, w, h)
    d = MATIERES[c.mat]
    typ, a, b = d[0], np.array(d[1], float), np.array(d[2], float)
    rng = np.random.RandomState((c.seed * 31 + sum(ord(x) for x in f) * 7) % 2**31)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    side = f in SIDE
    bord = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    grain = (rng.rand(h, w) - 0.5)
    n = noise2(w, h, c.seed * 13 + 1, 5)
    alpha = np.full((h, w), 255.0)
    lum = np.zeros((h, w), bool)
    t, s = _axe(f, w, h)
    if typ == 'plume':
        opt = d[4] if len(d) > 4 else ''
        bout = np.array(d[3], float)
        long_ = max(w, h)
        if opt == 'ocelle':
            prof = np.where(t < 0.3, 0.25 + t * 1.6, np.sqrt(np.clip(1 - ((t - 0.58) / 0.44) ** 2, 0, 1)))
        else:
            prof = np.minimum(np.clip(0.45 + t * 2.2, 0, 1), np.sqrt(np.clip((1.02 - t) * 3.2, 0, 1)))
        dents = noise2(1, long_, c.seed * 5, 1.4)[:, 0]
        ti = np.clip((t * (long_ - 1)).astype(int), 0, long_ - 1)
        prof = prof * (1 - 0.22 * (dents[ti] > 0.72) * (np.abs(s) > 0.4))
        alpha = np.where(np.abs(s) <= prof + 0.02, 255.0, 0.0)
        col = _mix(np.broadcast_to(a, (h, w, 3)), b, np.clip(t * 1.5, 0, 1))
        col = _mix(col, bout, np.clip((t - 0.66 + grain * 0.12) * 5, 0, 1))
        barbe = ((t * long_ - np.abs(s) * min(w, h) * 0.5).astype(int) % 3) == 0     # barbes en chevron
        col = np.where(barbe[..., None], col * 0.86, col)
        lisere = (np.abs(s) > prof - 2.2 / max(2, min(w, h))) & (min(w, h) >= 5)
        col = np.where(lisere[..., None], col * 0.76, col)
        rach = np.abs(s) < 1.05 / min(w, h) if min(w, h) > 2 else np.zeros((h, w), bool)
        col = np.where((rach & (t < 0.9))[..., None], np.minimum(col * 1.2 + 26, 255), col)
        if opt == 'lueur':
            lum = t > 0.8
        if opt == 'ocelle':                                          # oeil de paon : anneaux or, rubis, nuit, coeur de feu
            r = np.hypot((t - 0.62) / 0.3, s / 0.78)
            for lim, cc in ((1.0, (120, 24, 20)), (0.84, (255, 200, 70)), (0.64, (170, 20, 30)), (0.46, (40, 12, 46)), (0.26, (255, 236, 150))):
                col = np.where((r < lim)[..., None], np.array(cc, float), col)
            lum = (r < 0.26) | ((r < 0.84) & (r >= 0.64))
        col = col * (1 + grain * 0.08)[..., None]
    elif typ == 'duvet':
        pas = 4
        rang = yy // pas
        cx = (xx + (rang % 2) * 2) % pas - 1.5
        ry = yy % pas
        col = np.broadcast_to(a, (h, w, 3)) * (1 + (n - 0.5) * 0.12)[..., None]
        ombre = (ry == pas - 1) & (np.abs(cx) < 1) | (ry == pas - 2) & (np.abs(cx) > 1)
        col = np.where(ombre[..., None], col * 0.4 + b * 0.6, col)
        col = np.where(((ry == 0) & (np.abs(cx) < 1))[..., None], np.minimum(col * 1.05 + 4, 255), col)
        if side:
            col = _mix(col, b, np.clip(gy - 0.45, 0, 1) * 0.7)
    elif typ == 'metal':
        diag = np.clip(1 - np.abs(((xx / max(1, w) + gy) * 0.8 - 0.55)) * 3.5, 0, 1)
        col = _mix(np.broadcast_to(a, (h, w, 3)) * (1.06 - gy * 0.3)[..., None], b, diag * 0.7)
        col = np.where((bord == 0)[..., None], col * 0.66, col)
        if min(w, h) >= 5:
            col = np.where(((bord == 1) & ((yy == 1) | (xx == 1)))[..., None], np.minimum(col * 1.15 + 22, 255), col)
        col = col * (1 + grain * 0.08)[..., None]
    elif typ in ('corne', 'bec'):
        col = _mix(np.broadcast_to(a, (h, w, 3)), b, np.clip(t * (0.9 if typ == 'corne' else 0.35), 0, 1))
        an = ((t * max(w, h) + n * 2).astype(int) % (3 if typ == 'corne' else 6)) == 0
        col = np.where(an[..., None], col * 0.85, col)
        if side:
            col = col * (1.12 - gy * 0.34)[..., None]
        if typ == 'bec':
            col = np.where(((yy == h - 1) & side)[..., None], b * 0.9, col)
        col = col * (1 + grain * 0.1)[..., None]
    elif typ in ('peau', 'manteau'):
        taches = noise2(w, h, c.seed * 3 + 2, 2.2)
        col = _mix(np.broadcast_to(a, (h, w, 3)), b, np.clip((taches - 0.45) * 2.4, 0, 1) * 0.8)
        col = np.where((taches < 0.2)[..., None], np.minimum(col * 1.12 + 8, 255), col)
        if side and typ == 'peau':
            col = col * (1.1 - gy * 0.3)[..., None]
        if typ == 'manteau':                                         # voile ondule, lisere lumineux au bord
            onde = np.sin(xx * 1.1 + c.seed) * 1.2
            basm = h - 2 + onde if f != 'down' else 99
            alpha = np.where(yy > basm, 0, 255)
            lum = (yy > basm - 1.4) & (yy <= basm)
            col = np.where((np.sin(xx * 1.1 + 1) > 0.75)[..., None], col * 0.78, col)
            col = np.where(lum[..., None], b, col)
    elif typ == 'glace':
        fac = ((xx * 0.8 + yy * 0.5 + c.seed) % 7) < 2.2
        col = _mix(np.broadcast_to(a, (h, w, 3)) * (1.05 - 0.35 * (1 - t))[..., None], b, np.clip(t * 0.7 + fac * 0.3, 0, 1))
        col = np.where((bord == 0)[..., None], np.minimum(col * 1.05 + 12, 255), col)
    elif typ == 'lueur':
        col = _mix(np.broadcast_to(a, (h, w, 3)), b, np.clip(1 - np.hypot(s, gy * 2 - 1), 0, 1))
        lum[:] = True
    elif typ in ('coquille', 'rune'):
        stries = ((t * max(w, h) * 1.0 + n * 3).astype(int) % 4) == 0
        if typ == 'coquille':
            col = _mix(np.broadcast_to(a, (h, w, 3)) * (1 + (n - 0.5) * 0.3)[..., None], b, stries * 0.7)
        else:
            col = np.broadcast_to(a, (h, w, 3)) * (1 + (n - 0.5) * 0.2)[..., None]
        givre = (noise2(w, h, c.seed * 9 + 5, 5) > 0.58) & (typ == 'coquille') & ((f == 'up') | (yy < 2) & side)
        col = np.where(givre[..., None], col * 0.45 + np.array([206, 232, 246.0]) * 0.55, col)
        col = np.where((bord == 0)[..., None], col * 0.68, col)
        if typ == 'rune' and min(w, h) >= 6:                         # glyphe grave : traits lumineux de 1 texel
            x0, y0 = w // 2, h // 2
            m = np.zeros((h, w), bool)
            for _ in range(3):
                k, L = rng.randint(-2, 3), 2
                if rng.rand() < 0.5:
                    m |= (xx == x0 + k) & (np.abs(yy - y0) <= L)
                else:
                    m |= (yy == y0 + k) & (np.abs(xx - x0) <= L)
            m |= (np.abs(xx - x0) + np.abs(yy - y0) == 2)
            m &= bord > 0
            col = np.where(m[..., None], b, col)
            lum = m
    elif typ == 'poche':
        veines = np.abs(noise2(w, h, c.seed * 3 + 1, 3.5) - 0.5) < 0.05
        k = np.clip(1.1 - gy * 0.9 if side else np.full((h, w), 0.6), 0, 1)
        col = _mix(np.broadcast_to(b, (h, w, 3)), a, 1 - np.clip(1 - k * 0.8 + (n - 0.5) * 0.5, 0, 1))
        col = np.where(veines[..., None], a * 0.55, col)
        glow[v:v + h, u:u + w, :3] = np.clip(col * 0.4, 0, 255)
        glow[v:v + h, u:u + w, 3] = 255
    elif typ in ('bois', 'cuir'):
        col = np.broadcast_to(a, (h, w, 3)) * (1 + (n - 0.5) * 0.25)[..., None]
        if typ == 'bois':
            fil = (yy % 4 == 0) if w >= h else (xx % 4 == 0)
            col = np.where(fil[..., None], b, col)
        else:
            col = np.where((bord == 0)[..., None], b, col)
    elif typ == 'oeil':
        col = np.array(np.broadcast_to(a, (h, w, 3)))
        fente = np.abs(xx - (w - 1) / 2) < max(0.6, w * 0.13)
        col = np.where(fente[..., None], b, col)
        lum = ~fente
    col = np.clip(col, 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum.any():
        lum = lum & (alpha > 0)
        glow[v:v + h, u:u + w, :3] = np.where(lum[..., None], col, 0)
        glow[v:v + h, u:u + w, 3] = np.where(lum, 255, 0)


texture.paint_face = paint_face
