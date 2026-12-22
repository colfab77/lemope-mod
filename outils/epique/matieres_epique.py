"""Matieres des grandes betes « epiques » (Polar Puffle, escargot polaire, cigogne-phenix).

Chaque matiere e_<nom> est decrite dans MATIERES par (type, couleurs...). Types :
- plume : vraie plume decoupee (rachis clair, barbes, bout d'une autre couleur) ; option lueur (bout lumineux)
  et ocelle (oeil de paon au bout) ;
- duvet : plumage du corps en ecailles ; metal ; corne (anneaux) ; bec ; peau (grain, veines) ;
- glace (facettes, coeur clair) ; lueur (lumineux) ; coquille (stries de croissance) ; rune (coquille gravee lumineuse) ;
- poil (fourrure en meches), meche (touffe decoupee en pointes), laine (boucles), glyphe (signe lumineux sur fond vide) ;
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
    # ---------------------------------------------------------------- hippo des sables
    'e_cuir_sable': ('peau', (164, 126, 84), (112, 80, 52)),
    'e_cuir_ventre': ('peau', (206, 172, 128), (166, 128, 88)),
    'e_cuir_dos': ('peau', (122, 88, 62), (82, 56, 42)),
    'e_plaque': ('carapace', (104, 84, 74), (56, 42, 42), (222, 186, 124)),
    'e_gres': ('pierre', (220, 186, 124), (166, 128, 78)),
    'e_gres_rune': ('pierre', (212, 176, 114), (255, 176, 50), 'rune'),
    'e_ivoire_dent': ('corne', (238, 228, 200), (166, 138, 96)),
    'e_gueule': ('peau', (150, 26, 34), (86, 10, 24)),
    'e_langue': ('peau', (206, 78, 84), (160, 44, 58)),
    'e_braise': ('lueur', (255, 130, 30), (255, 226, 120)),
    # ---------------------------------------------------------------- abominotouffe
    'e_laine': ('laine', (240, 240, 244), (184, 190, 208)),
    'e_meche_laine': ('meche', (246, 246, 250), (218, 222, 234), (172, 182, 206)),
    'e_frange': ('frange', (246, 246, 250), (180, 188, 208)),
    'e_tatouage': ('tatouage', (150, 40, 34), (150, 40, 34)),
    'e_oeil_braise': ('oeil', (255, 170, 30), (20, 8, 6)),
    'e_peau_rose': ('peau', (214, 178, 168), (180, 134, 130)),
    'e_laque': ('corne', (166, 48, 34), (92, 22, 24)),
    'e_laque_sombre': ('bois', (62, 26, 24), (36, 14, 16)),
    'e_vide': ('peau', (16, 12, 18), (6, 4, 8)),
    # ---------------------------------------------------------------- communs
    'e_lueur': ('lueur', (90, 220, 255), (230, 255, 255)),
    'e_oeil_or': ('oeil', (255, 190, 40), (20, 12, 16)),
    'e_oeil_glace': ('oeil', (120, 240, 255), (10, 18, 34)),
    'e_noir': ('peau', (22, 20, 28), (12, 10, 16)),
    'e_griffe': ('corne', (54, 48, 58), (24, 20, 28)),
}
# ------------------------------------------------------------------ robes des loups (matieres w_...), changees par robe()
#        dos, flanc, ventre, bout des meches, corne (deux tons), lueur des yeux et des signes
ROBES = {
    'licorne_neige': ((150, 166, 192), (212, 222, 234), (244, 247, 251), (255, 255, 255), (126, 196, 240), (226, 250, 255), (96, 226, 255)),
    'licorne_argent': ((62, 68, 82), (124, 132, 148), (206, 212, 222), (232, 236, 244), (150, 176, 220), (240, 246, 255), (170, 210, 255)),
    'licorne_creme': ((140, 98, 62), (206, 172, 124), (246, 232, 204), (255, 246, 226), (236, 170, 70), (255, 238, 170), (255, 196, 80)),
    'licorne_nuit': ((20, 24, 48), (44, 54, 92), (104, 122, 176), (150, 176, 232), (90, 90, 220), (190, 220, 255), (120, 150, 255)),
    'licorne_aurore': ((62, 34, 112), (52, 132, 150), (176, 244, 224), (255, 170, 236), (226, 90, 210), (255, 220, 250), (255, 110, 230)),
    'volf': ((24, 26, 36), (58, 62, 78), (124, 130, 150), (156, 164, 186), (70, 60, 66), (150, 130, 126), (255, 60, 40)),
    'volf_roux': ((66, 26, 16), (132, 62, 32), (206, 140, 84), (236, 182, 120), (60, 44, 40), (170, 140, 110), (255, 176, 40)),
    'volf_acier': ((60, 70, 88), (112, 124, 146), (184, 194, 212), (220, 228, 240), (54, 60, 74), (150, 166, 190), (90, 220, 255)),
    'volf_cendre': ((130, 126, 124), (198, 194, 190), (236, 232, 228), (252, 250, 248), (58, 50, 52), (140, 126, 122), (255, 90, 50)),
    'volf_sang': ((36, 4, 10), (104, 14, 24), (176, 44, 44), (240, 96, 60), (24, 16, 22), (110, 60, 60), (255, 220, 70)),
}


def _fonce(c, k):
    return tuple(int(x * k) for x in c)


def robe(nom):
    dos, flanc, ventre, bout, corne, corne2, lueur = ROBES[nom]
    MATIERES.update({
        'w_dos': ('poil', dos, _fonce(dos, 0.6)), 'w_flanc': ('poil', flanc, _fonce(flanc, 0.72)), 'w_ventre': ('poil', ventre, _fonce(ventre, 0.8)),
        'w_m_dos': ('meche', _fonce(dos, 0.85), dos, flanc), 'w_m_flanc': ('meche', dos, flanc, ventre), 'w_m_ventre': ('meche', flanc, ventre, bout),
        'w_pl_dos': ('plume', _fonce(dos, 0.8), dos, flanc), 'w_pl_flanc': ('plume', dos, flanc, ventre), 'w_pl_bout': ('plume', _fonce(dos, 0.5), _fonce(dos, 0.8), lueur),
        'w_corne': ('corne', corne2, corne), 'w_lame': ('glace', corne, corne2), 'w_lueur': ('lueur', lueur, tuple(min(255, x + 90) for x in lueur)),
        'w_glyphe': ('glyphe', lueur, tuple(min(255, x + 70) for x in lueur)), 'w_oeil': ('oeil', lueur, (12, 10, 18)),
        'w_nez': ('peau', (26, 24, 32), (14, 12, 18)), 'w_griffe': ('corne', (60, 56, 66), (22, 20, 28)), 'w_croc': ('corne', (244, 236, 214), (190, 170, 130)),
        'w_gueule': ('peau', (150, 34, 48), (92, 14, 30)),
    })


robe('licorne_neige')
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
    elif typ == 'poil':
        dec = noise2(w, 1, c.seed * 5 + 3, 1.2)[0]
        brin = (xx + (yy + (dec[xx] * 9).astype(int)) // 6) % 3
        col = np.broadcast_to(a, (h, w, 3)) * (0.95 + 0.035 * brin)[..., None] * (1 + (n - 0.5) * 0.07)[..., None]
        bas = ((yy + (dec[xx] * 9).astype(int)) % 6) == 5
        col = np.where(bas[..., None], col * 0.72 + b * 0.28, col)
        if side:
            col = _mix(col, b, np.clip(gy - 0.4, 0, 1) * 0.8)
        elif f == 'down':
            col = col * 0.85
    elif typ == 'meche':                                             # touffe : base pleine, trois pointes
        bout = np.array(d[3], float)
        mw, ml = (w, h) if f in ('up', 'down') else (h, w)
        k = rng.uniform(-0.25, 0.25)
        dents = np.max([1.0 - np.abs(s - q) * 2.3 * (0.8 + 0.4 * r_) for q, r_ in ((-0.62, 0.9), (k * 0.6, 0.0), (0.62, 0.7))], 0)
        lim = 0.52 + 0.5 * np.clip(dents, 0, 1) * (1 - 0.22 * np.abs(s))
        alpha = np.where((t <= lim) & (np.abs(s) <= 0.72 + t * 1.4), 255.0, 0.0)
        col = _mix(np.broadcast_to(a, (h, w, 3)), b, np.clip(t * 1.3, 0, 1))
        col = _mix(col, bout, np.clip((t - 0.62 + grain * 0.1) * 4, 0, 1))
        brin = ((s * mw * 0.5 + 40 + t * 2).astype(int) % 3) == 0
        col = np.where(brin[..., None], col * 0.87, col) * (1 + grain * 0.06)[..., None]
        col = np.where(((lim - t) * ml < 1.4)[..., None], col * 0.84, col)
    elif typ == 'frange':                                            # rideau de laine : meches verticales, bas dechiquete
        dec = noise2(w, 1, c.seed * 5 + 3, 1.6)[0]
        meche_ = (xx + c.seed) % 5
        long_ = 1.0 - 0.32 * dec[xx // 2 * 2 % w] - 0.12 * (meche_ == 4)
        alpha = np.where(gy <= long_, 255.0, 0.0)
        col = _mix(np.broadcast_to(a, (h, w, 3)), b, np.clip(gy * 1.2 - 0.3, 0, 1))
        col = np.where((meche_ == 4)[..., None], col * 0.84, col) * (1 + grain * 0.05)[..., None]
        col = np.where(((meche_ == 1) & (yy % 5 < 3))[..., None], np.minimum(col * 1.05, 255), col)
    elif typ == 'tatouage':                                          # spirale carree peinte, comme ses cornes
        X, Y = xx * 13 // w, yy * 13 // h
        r = np.maximum(np.abs(X - 6), np.abs(Y - 6))
        m = (r % 2 == 0) & ~((X == 6) & (Y > 6) & (r % 4 == 0)) | ((r % 2 == 1) & (X == 7) & (Y > 6))
        col = np.array(np.broadcast_to(a, (h, w, 3)), float)
        alpha = np.where(m, 255.0, 0.0)
    elif typ == 'laine':
        q = noise2(w, h, c.seed * 9 + 4, 2.4)
        boucle = (np.hypot((xx % 5) - 2, ((yy + (xx // 5) * 2) % 5) - 2) + q * 1.4).astype(int) % 3
        col = np.broadcast_to(a, (h, w, 3)) * (0.96 + 0.06 * q)[..., None]
        col = np.where((boucle == 2)[..., None], col * 0.8 + b * 0.2, col)
        if side:
            col = _mix(col, b, np.clip(gy - 0.5, 0, 1) * 0.7)
    elif typ == 'glyphe':                                            # signe grave : cercle, croissant ou eclair selon la graine
        X, Y = (xx + 0.5) / w * 2 - 1, (yy + 0.5) / h * 2 - 1
        r = np.hypot(X, Y)
        e_ = 2.2 / max(4, min(w, h))
        z = c.seed % 3 if c.uvkey is None else c.uvkey[1] % 3
        m = (np.abs(r - 0.8) < e_) & (Y < 0.55 if z != 1 else X > -0.4)
        m |= (np.abs(np.abs(X) + np.abs(Y) - 0.4) < e_) if z == 0 else ((np.abs(X) < e_ * 0.7) & (np.abs(Y) < 0.95)) if z == 1 else (np.abs(Y - np.abs(X) * 0.8) < e_)
        col = np.where((r < 0.5)[..., None], b, np.broadcast_to(a, (h, w, 3)))
        alpha = np.where(m, 255.0, 0.0)
        lum = m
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
    elif typ == 'carapace':                                          # plaque de corne : cernes concentriques, arete claire, sable incruste
        sable_ = np.array(d[3], float)
        r = np.maximum(np.abs((xx + 0.5) / w * 2 - 1), np.abs((yy + 0.5) / h * 2 - 1)) + (n - 0.5) * 0.35
        cerne = (r * min(w, h) * 0.5).astype(int) % 3 == 0
        col = _mix(np.broadcast_to(a, (h, w, 3)) * 1.18, b, np.clip(r, 0, 1) * 0.75)
        col = np.where(cerne[..., None], col * 0.84, col)
        col = np.where((bord == 0)[..., None], np.minimum(np.broadcast_to(a, (h, w, 3)) * 1.45, 255), col)
        depot = noise2(w, h, c.seed * 9 + 5, 4) > (0.62 if f == 'up' else 0.74)
        col = np.where(depot[..., None], col * 0.4 + sable_ * 0.6, col)
    elif typ == 'pierre':
        col = np.broadcast_to(a, (h, w, 3)) * (0.9 + 0.22 * n + grain * 0.08)[..., None]
        lit = ((yy + (n * 3).astype(int)) % 6) == 0
        sombre = b if len(d) < 4 else np.array([158, 120, 72.0])
        col = np.where((lit & side)[..., None], sombre, col)
        col = np.where((bord == 0)[..., None], col * 0.8, col)
        if len(d) > 3 and max(w, h) >= 10 and min(w, h) >= 6:                # hieroglyphes lumineux en colonne
            cx = w // 2
            m = np.zeros((h, w), bool)
            for y0 in range(3, h - 4, 6):
                g = rng.rand(4, 3) > 0.42
                g[:, 1] = True
                m[y0:y0 + 4, cx - 1:cx + 2] = g
            if w > h:                                                 # piece longue : la colonne suit la longueur
                m[:] = False
                cy = h // 2
                for x0 in range(3, w - 4, 6):
                    g = rng.rand(3, 4) > 0.42
                    g[1] = True
                    m[cy - 1:cy + 2, x0:x0 + 4] = g
            m &= bord > 0
            col = np.where(m[..., None], b, col)
            lum = m
    elif typ in ('bois', 'cuir'):
        col = np.broadcast_to(a, (h, w, 3)) * (1 + (n - 0.5) * 0.25)[..., None]
        if typ == 'bois':
            fil = (yy % 4 == 0) if w >= h else (xx % 4 == 0)
            col = np.where(fil[..., None], b, col)
        else:
            col = np.where((bord == 0)[..., None], b, col)
    elif typ == 'iris':                                              # grand oeil rond : cerne, fibres, pupille en amande, reflet
        fonce_ = np.array(d[3], float)
        X, Y = (xx + 0.5) / w * 2 - 1, (yy + 0.5) / h * 2 - 1
        r, ang = np.hypot(X, Y), np.arctan2(Y, X)
        fibre = 0.5 + 0.5 * np.sin(ang * 11 + c.seed)
        col = _mix(np.broadcast_to(b, (h, w, 3)), a, np.clip(r * 1.5 - 0.35 + fibre * 0.22, 0, 1))
        col = np.where((r > 0.84)[..., None], a * 0.45, col)
        pup = (X / 0.24) ** 2 + (Y / 0.70) ** 2 < 1
        col = np.where(pup[..., None], fonce_, col)
        reflet = (np.abs(X + 0.36) < 0.13) & (np.abs(Y + 0.40) < 0.13)
        col = np.where(reflet[..., None], 255.0, col)
        alpha = np.where(r <= 1.02, 255.0, 0.0)
        lum = (r <= 0.84) & ~pup
    elif typ == 'oeil':
        fente = np.abs(xx - (w - 1) / 2) < max(0.6, w * 0.13)
        col = np.array(np.broadcast_to(a, (h, w, 3)))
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
