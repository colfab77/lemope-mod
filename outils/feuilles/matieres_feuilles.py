"""Matieres du peuple des feuilles et du clan des champignons (v_...).

Genres ajoutes a matieres_epique : feuille et petale (decoupes, nervures), seve (peau vegetale), chapeau, lamelles, pied et
eponge (champignons), chiffon, rouille, chitine (scolopendre), irise (colibri), crane."""
import numpy as np
import chemins_feuilles  # noqa: F401
import matieres_epique as ME
import dense2
import texture
from texture import noise2

M = {
    # ---------------------------------------------------------------- peuple des feuilles
    'v_nerf': ('corne', (206, 220, 140), (150, 178, 84)),
    'v_tige': ('seve', (112, 146, 62), (72, 104, 46)),
    'v_liane': ('seve', (86, 116, 52), (54, 78, 38)),
    'v_bois': ('bois', (126, 92, 58), (82, 56, 38)),
    'v_bouleau': ('bouleau', (232, 226, 208), (70, 62, 58)),
    'v_bambou': ('bambou', (190, 176, 92), (112, 118, 50)),
    'v_or': ('metal', (206, 158, 58), (255, 232, 150)),
    'v_oeil': ('oeil_plein', (255, 214, 90), (255, 246, 190)),
    'v_oeil_vie': ('oeil_plein', (150, 255, 150), (236, 255, 220)),
    'v_oeil_rose': ('oeil_plein', (255, 120, 190), (255, 226, 240)),
    'v_seve': ('lueur', (120, 240, 110), (240, 255, 200)),
    'v_pollen': ('lueur', (255, 210, 80), (255, 250, 200)),
    'v_noir': ('peau', (26, 24, 20), (14, 12, 12)),
    'v_levre': ('peau', (120, 84, 62), (96, 66, 50)),
    'v_levre_rose': ('peau', (206, 70, 116), (170, 44, 92)),
    'v_f_hetre': ('feuille', (58, 112, 44), (112, 164, 62), (182, 208, 104), 'dentee'),
    'v_f_sombre': ('feuille', (30, 74, 44), (58, 112, 58), (128, 170, 88), 'dentee'),
    'v_f_lance': ('feuille', (72, 128, 50), (132, 180, 72), (206, 222, 126), 'lance'),
    'v_f_lame': ('feuille', (96, 158, 74), (170, 212, 110), (238, 248, 186), 'lame'),
    'v_f_iris': ('feuille', (120, 34, 30), (214, 96, 36), (255, 214, 110), 'lame'),
    'v_f_lierre': ('feuille', (36, 84, 48), (74, 128, 62), (200, 212, 146), 'lierre'),
    'v_f_erable': ('feuille', (140, 30, 26), (206, 72, 30), (246, 172, 62), 'erable'),
    'v_f_automne': ('feuille', (150, 44, 28), (212, 106, 36), (250, 198, 88), 'dentee'),
    'v_f_or': ('feuille', (178, 118, 32), (228, 178, 64), (255, 232, 140), 'dentee'),
    'v_f_brune': ('feuille', (84, 40, 30), (132, 64, 38), (188, 112, 56), 'chene'),
    'v_f_fougere': ('feuille', (42, 86, 38), (86, 134, 54), (148, 182, 80), 'fougere'),
    'v_f_chene': ('feuille', (62, 88, 40), (104, 128, 52), (166, 176, 88), 'chene'),
    'v_f_saule': ('feuille', (110, 150, 92), (170, 200, 128), (226, 238, 176), 'lance'),
    'v_f_saule2': ('feuille', (78, 122, 86), (132, 174, 116), (196, 222, 156), 'lance'),
    'v_p_blanc': ('petale', (250, 214, 226), (255, 246, 244), (255, 255, 250)),
    'v_p_rose': ('petale', (214, 70, 134), (246, 150, 190), (255, 224, 234)),
    'v_p_magenta': ('petale', (120, 20, 84), (196, 44, 122), (250, 140, 180)),
    'v_p_or': ('petale', (214, 120, 40), (250, 196, 90), (255, 240, 176)),
    # ---------------------------------------------------------------- montures
    'v_moineau': ('duvet', (206, 190, 166), (160, 140, 118)),
    'v_moineau_brun': ('duvet', (138, 84, 48), (84, 48, 30)),
    'v_moineau_gris': ('duvet', (132, 126, 122), (92, 88, 88)),
    'v_moineau_noir': ('duvet', (44, 36, 34), (24, 20, 20)),
    'v_moineau_joue': ('duvet', (226, 216, 200), (184, 170, 152)),
    'v_pl_brun': ('plume', (52, 32, 24), (150, 92, 50), (214, 164, 104)),
    'v_pl_noir': ('plume', (34, 26, 24), (78, 54, 40), (190, 150, 108)),
    'v_pl_clair': ('plume', (170, 140, 106), (222, 204, 176), (244, 234, 214)),
    'v_pl_bavette': ('plume', (28, 22, 22), (52, 42, 40), (110, 94, 84)),
    'v_bec_gris': ('bec', (104, 88, 72), (52, 42, 40)),
    'v_patte': ('peau', (190, 134, 100), (138, 90, 68)),
    'v_griffe': ('corne', (64, 52, 46), (26, 22, 22)),
    'v_perle': ('perle', (18, 14, 16), (120, 110, 120)),
    'v_perle_ambre': ('oeil_plein', (190, 255, 120), (244, 255, 210)),
    'v_iris_vert': ('irise', (18, 128, 92), (60, 220, 130), (40, 130, 220)),
    'v_iris_bleu': ('irise', (24, 70, 160), (60, 170, 240), (130, 90, 230)),
    'v_iris_rubis': ('irise', (170, 16, 62), (255, 70, 90), (255, 160, 60)),
    'v_iris_blanc': ('duvet', (232, 238, 232), (176, 198, 192)),
    'v_pl_vert': ('plume', (12, 92, 74), (40, 180, 110), (150, 250, 160)),
    'v_pl_rubis': ('plume', (120, 8, 50), (224, 36, 78), (255, 170, 90), 'lueur'),
    'v_pl_bleu': ('plume', (20, 40, 110), (40, 110, 210), (120, 230, 255)),
    'v_pl_queue': ('plume', (24, 30, 100), (60, 60, 200), (90, 255, 220), 'lueur'),
    'v_chitine': ('chitine', (74, 30, 24), (166, 74, 34)),
    'v_chitine2': ('chitine', (44, 22, 26), (120, 48, 34)),
    'v_chitine_or': ('chitine', (206, 120, 30), (255, 206, 90)),
    'v_antenne': ('corne', (226, 140, 44), (150, 60, 30)),
    'v_loup': ('poil', (136, 112, 84), (84, 66, 54)),
    'v_loup2': ('poil', (60, 48, 42), (36, 28, 28)),
    'v_loup3': ('poil', (206, 186, 150), (156, 134, 104)),
    'v_m_loup': ('meche', (64, 52, 46), (122, 104, 84), (204, 186, 154)),
    'v_m_loup2': ('meche', (40, 32, 30), (78, 62, 52), (140, 118, 94)),
    # ---------------------------------------------------------------- champignons
    'v_cap_rouge': ('chapeau', (164, 36, 26), (92, 16, 20), (228, 214, 184)),
    'v_cap_brun': ('chapeau', (128, 78, 42), (72, 42, 28), (176, 128, 76)),
    'v_cap_encre': ('chapeau', (206, 196, 172), (44, 36, 46), (150, 134, 112)),
    'v_cap_bleu': ('chapeau_lueur', (30, 70, 98), (18, 34, 62), (90, 240, 230)),
    'v_cap_poudre': ('chapeau', (190, 172, 134), (128, 106, 78), (232, 220, 188)),
    'v_cap_roi': ('chapeau', (104, 20, 30), (46, 10, 22), (214, 196, 150)),
    'v_cap_gren': ('chapeau', (96, 78, 82), (52, 40, 52), (190, 176, 140)),
    'v_vesse': ('chapeau_lueur', (198, 184, 140), (130, 114, 78), (196, 226, 70)),
    'v_polypore': ('console', (150, 104, 64), (74, 46, 36), (226, 206, 164), 'rond'),
    'v_verrue': ('peau', (228, 214, 180), (176, 154, 118)),
    'v_lamelles': ('lamelles', (206, 190, 156), (110, 90, 72)),
    'v_lamelles_sombre': ('lamelles', (92, 72, 70), (36, 26, 32)),
    'v_lamelles_bleu': ('lamelles', (90, 230, 220), (24, 80, 104), 'lueur'),
    'v_eponge': ('eponge', (186, 168, 84), (112, 96, 46)),
    'v_console': ('console', (150, 104, 64), (74, 46, 36), (226, 206, 164)),
    'v_jupon': ('jupon', (204, 190, 156), (120, 100, 76)),
    'v_encre': ('goutte', (26, 20, 34), (70, 54, 84)),
    'v_mousse': ('peau', (92, 104, 50), (56, 66, 34)),
    'v_spore': ('lueur', (190, 214, 60), (246, 255, 170)),
    'v_spore_bleu': ('lueur', (70, 220, 220), (220, 255, 250)),
    'v_oeil_spore': ('oeil_plein', (236, 190, 50), (255, 244, 170)),
    'v_oeil_rouge': ('oeil_plein', (255, 70, 30), (255, 190, 110)),
    'v_oeil_bleu': ('oeil_plein', (90, 250, 240), (230, 255, 255)),
    'v_gueule': ('peau', (70, 30, 34), (36, 14, 20)),
    'v_dent': ('corne', (214, 196, 148), (130, 102, 66)),
    'v_crane': ('crane', (208, 196, 164), (126, 108, 80)),
    'v_fer': ('rouille', (108, 106, 104), (128, 76, 44)),
    'v_fer2': ('rouille', (68, 64, 68), (98, 56, 38)),
    'v_lame': ('rouille', (158, 160, 160), (128, 80, 50)),
    'v_corde': ('bois', (166, 138, 92), (108, 84, 54)),
    'v_souche': ('bois', (92, 66, 46), (54, 36, 28)),
    'v_souche2': ('bois', (190, 150, 100), (140, 100, 62)),
    'v_cuir': ('cuir', (88, 60, 42), (52, 34, 28)),
    'v_bande': ('chiffon', (180, 164, 126), (120, 100, 72), 'plein'),
    'v_haillon': ('chiffon', (112, 94, 58), (62, 50, 34)),
    'v_haillon2': ('chiffon', (84, 40, 40), (44, 22, 28)),
    'v_haillon3': ('chiffon', (48, 62, 74), (26, 32, 46)),
    # ---------------------------------------------------------------- joueur temoin
    'v_j_peau': ('peau', (200, 150, 120), (176, 128, 100)),
    'v_j_haut': ('peau', (60, 160, 160), (48, 132, 134)),
    'v_j_bas': ('peau', (62, 60, 124), (48, 46, 100)),
}
ME.MATIERES.update(M)

# peau, ombre, peau2 (plis, articulations)
ROBES = {
    'lancier': ((176, 200, 122), (116, 150, 74), (134, 168, 86)),
    'duelliste': ((224, 178, 112), (168, 108, 62), (188, 134, 78)),
    'tireur': ((142, 160, 92), (88, 108, 58), (108, 128, 68)),
    'mage': ((226, 232, 204), (164, 186, 142), (186, 204, 158)),
    'reine': ((246, 226, 214), (222, 158, 168), (228, 190, 188)),
    'trouffion': ((206, 188, 150), (134, 110, 80), (166, 144, 108)),
    'piquier': ((190, 180, 160), (92, 82, 88), (140, 130, 120)),
    'grenadier': ((178, 160, 118), (112, 92, 64), (142, 122, 84)),
    'brute': ((198, 172, 124), (124, 94, 60), (156, 128, 86)),
    'chamane': ((150, 172, 172), (70, 92, 112), (106, 130, 138)),
    'chef': ((190, 166, 134), (104, 72, 66), (142, 114, 94)),
}


def robe(nom):
    p, o, p2 = ROBES.get(nom, ROBES['lancier'])
    g = 'pied' if nom in ('trouffion', 'piquier', 'grenadier', 'brute', 'chamane', 'chef') else 'seve'
    ME.MATIERES.update({'v_peau': (g, p, o), 'v_peau2': (g, p2, o)})
    for n, d in ME.MATIERES.items():
        texture.PAL[n] = d[1]


robe('lancier')
# feuilles et petales : 4 texels par pixel, pour que la decoupe et les nervures soient nettes
dense2.FIN.update({n: 4 for n, d in M.items() if d[0] in ('feuille', 'petale')})
MIENS = ('feuille', 'petale', 'seve', 'bouleau', 'bambou', 'oeil_plein', 'perle', 'irise', 'chitine', 'chapeau', 'chapeau_lueur', 'lamelles',
         'eponge', 'console', 'jupon', 'goutte', 'pied', 'crane', 'rouille', 'chiffon')
_suivant = texture.paint_face


def contour(forme, t, s, L, l):
    """Demi-largeur (0 a 1) de la feuille a la hauteur t."""
    t = np.clip(t, 0, 1)
    base = np.sin(np.pi * np.clip(t, 0, 1) ** 0.72) ** 0.75
    if forme == 'lance':
        return np.sin(np.pi * (0.1 + 0.9 * t) ** 0.62) ** 0.85
    if forme == 'lame':                                                 # large pres de la garde, longue pointe
        return np.minimum(np.clip(0.5 + t * 4, 0, 1), np.clip((1.0 - t) * 1.7, 0, 1) ** 0.8)
    if forme == 'dentee':
        return base * (1 - 0.16 * ((t * L / 5.0) % 1.0))
    if forme == 'chene':
        return base * (0.66 + 0.34 * np.abs(np.sin(t * np.pi * 3.6)))
    if forme == 'erable':                                               # trois etages de pointes
        k = np.select([t < 0.12, t < 0.36, t < 0.66], [t * 2, (t - 0.12) / 0.24 * 0.75 + 0.25, (t - 0.36) / 0.3 * 0.62 + 0.42], (1 - t) / 0.34 * 0.62)
        return np.clip(k, 0, 1)
    if forme == 'lierre':
        return np.select([t < 0.08, t < 0.34], [0.35 + t * 5, np.full_like(t, 1.0)], np.clip((1 - t) / 0.66, 0, 1) ** 0.7 * 0.92 + 0.02)
    return base


def paint_face(img, glow, c, f, u, v, w, h):
    d = ME.MATIERES.get(c.mat)
    if d is None or d[0] not in MIENS:
        return _suivant(img, glow, c, f, u, v, w, h)
    typ, a, b = d[0], np.array(d[1], float), np.array(d[2], float)
    rng = np.random.RandomState((c.seed * 31 + (0 if typ in ('feuille', 'petale') else sum(ord(x) for x in f) * 7)) % 2**31)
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
    mix = ME._mix
    if typ in ('feuille', 'petale'):
        t0, t1, s0, s1 = c.mask or (0, 1, -1, 1)
        L, l = long_ / (t1 - t0), trav * 2 / (s1 - s0)
        t = t0 + (t1 - t0) * t
        s = s0 + (s1 - s0) * (s + 1) / 2
        e = np.array(d[3], float)
        if typ == 'feuille':
            forme = d[4]
            prof = contour(forme, t, s, L, l)
            ok = np.abs(s) <= np.maximum(prof, 1.1 / l)
            if forme == 'fougere':
                env = np.sin(np.pi * np.clip(t, 0, 1) ** 0.6) ** 0.9
                fol = ((t * L - np.abs(s) * l * 0.4) % 5.0) < 3.3
                ok = (np.abs(s) <= env) & (fol | (np.abs(s) < 1.6 / l))
                prof = env
            col = mix(A, b, np.clip(0.25 + t * 0.8 + (n - 0.5) * 0.5, 0, 1))
            nerv = ((t * L - np.abs(s) * l * 0.45 + 50) % 6.0) < 1.0
            col = np.where((nerv & (l >= 5))[..., None], col * 0.7 + e * 0.3, col)
            col = np.where((((t * L - np.abs(s) * l * 0.45 + 50) % 6.0) >= 5.0)[..., None], col * 0.9, col)
            lis = np.abs(s) > prof - 2.1 / l
            if l >= 6:
                col = np.where(lis[..., None], col * 0.45 + e * 0.55 if forme == 'lame' else col * 0.8, col)
            col = np.where((np.abs(s) < 1.05 / l)[..., None], col * 0.35 + e * 0.65, col)
        else:                                                           # petale : onglet fonce, coeur clair, bord ondule
            prof = np.minimum(np.clip(0.34 + t * 1.25, 0, 1), np.sqrt(np.clip((1.02 - t) * 3.6, 0, 1)))
            enc = 1 - 0.10 * np.clip(1 - np.abs(s) * 3.4, 0, 1)
            ok = (np.abs(s) <= prof) & (t <= enc)
            col = mix(A, b, np.clip(t * 1.7, 0, 1))
            col = mix(col, e, np.clip((t - 0.62) * 2.4 + (n - 0.5) * 0.3, 0, 1))
            st = (((s / np.maximum(prof, 0.2)) * l * 0.5 + 40).astype(int) % 3 == 0) & (t < 0.8)
            col = np.where(st[..., None], col * 0.93, col)
            col = np.where(((np.abs(s) > prof - 2.6 / l) & (l >= 6))[..., None], np.minimum(col * 1.05 + 6, 255), col)
        alpha = np.where(ok, 255.0, 0.0)
        col = col * (1 + grain * 0.06)[..., None]
    elif typ in ('seve', 'pied'):                                       # fibres dans le sens du membre
        fib = noise2(trav, 1, c.seed * 5 + 3, 1.3)[0][np.clip(((s + 1) / 2 * trav).astype(int), 0, trav - 1)]
        k = 0.13 if typ == 'seve' else 0.30
        col = A * (1 + (n - 0.5) * (0.08 if typ == 'seve' else 0.2) + (fib - 0.5) * k)[..., None]
        if typ == 'seve':
            nerv = (np.abs(((t * long_ - np.abs(s) * trav * 0.45 + 40) % 7.0) - 0.5) < 0.5) & (min(w, h) >= 5)
            col = np.where(nerv[..., None], col * 0.82 + b * 0.18, col)
        else:
            col = np.where((fib > 0.78)[..., None], col * 0.72 + b * 0.28, col)
            col = np.where((n2 > 0.80)[..., None], col * 0.5 + b * 0.5, col)
            sale = noise2(w, h, c.seed * 23 + 9, 3.2) > 0.74            # crasse et moisissure
            col = np.where(sale[..., None], col * 0.62 + np.array([74, 78, 46.0]) * 0.38, col)
        if side:
            col = mix(col * (1.07 - gy * 0.12)[..., None], b, np.clip(gy - 0.45, 0, 1) * 0.55)
        elif f == 'down':
            col = col * 0.8
        if min(w, h) >= 5:
            col = np.where((bord == 0)[..., None], col * 0.93, col)
    elif typ == 'bouleau':
        col = A * (0.94 + 0.1 * n)[..., None]
        m = (n2 > 0.70) & (noise2(1 if w < h else w, h if w < h else 1, c.seed, 1.2) > 0.5)
        col = np.where(m[..., None], b, col)
    elif typ == 'bambou':
        col = A * (1.12 - 0.3 * gy + (n - 0.5) * 0.1)[..., None] if side else A
        col = np.where(((t * long_ < 1.2) | (t * long_ > long_ - 1.2))[..., None], b, col)
    elif typ == 'oeil_plein':
        col = mix(A, b, np.clip(1.1 - np.hypot(s * 0.9, gy * 2 - 1), 0, 1))
        lum[:] = True
    elif typ == 'perle':
        col = A.copy()
        col[(xx < max(1, w // 3)) & (yy < max(1, h // 3))] = b * 1.6
        col = np.where(((bord == 0) & (gy > 0.6))[..., None], b * 0.5, col)
    elif typ == 'irise':
        e = np.array(d[3], float)
        rang = yy // 3
        cx = (xx + (rang % 2) * 2) % 4 - 1.5
        ry = yy % 3
        reflet = np.clip(np.sin(n * 7 + gy * 2.5) * 0.5 + 0.5, 0, 1)
        col = mix(A, b, reflet)
        col = np.where((n2 > 0.66)[..., None], mix(col, e, np.full((h, w), 0.6)), col)
        col = np.where(((ry == 2) & (np.abs(cx) < 1) | (ry == 1) & (np.abs(cx) > 1))[..., None], col * 0.62, col)
        col = np.where(((ry == 0) & (np.abs(cx) < 1))[..., None], np.minimum(col * 1.25 + 12, 255), col)
    elif typ == 'chitine':
        col = mix(A * (1.05 - 0.3 * gy)[..., None] if side else A, b, np.clip(1 - np.abs(s + 0.25) * 2.2, 0, 1) * (0.75 if f == 'up' else 0.3))
        col = np.where((t > 1 - 2.2 / long_)[..., None], b * 0.95, col)
        col = np.where((np.abs(n - 0.5) < 0.03)[..., None], col * 0.75, col)
        if f == 'up' and min(w, h) >= 6:                                # eclat de vernis
            ec = (np.abs(s + 0.42) < 0.10) & (np.abs(t - 0.5) < 0.24)
            col = np.where(ec[..., None], np.minimum(b * 1.2 + 60, 255), col)
        col = col * (1 + grain * 0.06)[..., None]
    elif typ in ('chapeau', 'chapeau_lueur'):
        e = np.array(d[3], float)
        col = A * (0.94 + 0.16 * n + grain * 0.05)[..., None]
        strie = noise2(trav, 1, c.seed * 3, 1.2)[0][np.clip(((s + 1) / 2 * trav).astype(int), 0, trav - 1)]
        col = np.where((strie > 0.72)[..., None], col * 0.86, col)
        if side:
            col = mix(col, b, np.clip(gy * 0.9 - 0.4, 0, 1) * 0.6)
        else:
            col = np.where((bord == 0)[..., None], np.minimum(col * 1.03 + 3, 255), col)
        tach = noise2(w, h, c.seed * 29 + 3, 2.4)
        m = tach > (0.87 if typ == 'chapeau' else 0.80)
        col = np.where(m[..., None], e * (0.86 + 0.2 * n2)[..., None], col)
        if typ == 'chapeau':                                            # rongee, moisie par endroits
            mo = noise2(w, h, c.seed * 37 + 3, 3.4) > 0.80
            col = np.where(mo[..., None], col * 0.5 + np.array([96, 100, 58.0]) * 0.5, col)
        else:
            lum = m
    elif typ == 'lamelles':
        k = ((s + 1) / 2 * trav).astype(int)
        col = np.where((k % 2 == 0)[..., None], A, b) * (0.72 + 0.28 * np.abs(t * 2 - 1) + grain * 0.06)[..., None]
        if len(d) > 3:
            lum = k % 2 == 0
    elif typ == 'eponge':
        col = A * (0.9 + 0.2 * n)[..., None]
        col = np.where(((xx + (yy // 2)) % 3 == 0)[..., None] & (yy % 2 == 0)[..., None], b, col)
    elif typ == 'console':                                              # polypore : cernes de croissance, lisere clair
        e = np.array(d[3], float)
        if len(d) > 4:
            t = np.abs(t * 2 - 1)
            long_ = long_ / 2.0
        z = t * long_ + n * 2.4
        q = (z.astype(int) % 5)
        col = mix(A, b, np.clip(0.9 - t, 0, 1) * 0.9)
        col = np.where((q == 0)[..., None], col * 0.68, col)
        col = np.where((q == 2)[..., None], np.minimum(col * 1.16 + 6, 255), col)
        col = np.where((t > 1 - (1.1 if len(d) > 4 else 2.6) / long_)[..., None], e, col)
        if f == 'down':
            col = np.array(np.broadcast_to(e, (h, w, 3))) * (0.72 + grain * 0.1)[..., None]
    elif typ in ('jupon', 'goutte'):                                    # voile pendant dechire / encre qui coule
        i = np.clip(((s + 1) / 2 * trav).astype(int), 0, trav - 1)
        dent = noise2(max(trav, 2), 1, c.seed * 5 + 3, 1.2)[0][i]
        fin = 1.0 - (0.45 if typ == 'jupon' else 0.75) * dent
        alpha = np.where(t <= fin, 255.0, 0.0)
        col = mix(A, b, np.clip(t * 1.1 - 0.2, 0, 1) if typ == 'jupon' else (n2 > 0.72) * 1.0)
        if typ == 'jupon':
            col = np.where((i % 3 == 0)[..., None], col * 0.84, col)
    elif typ == 'crane':
        col = A * (1 + (n - 0.5) * 0.2 + grain * 0.06)[..., None]
        if side:
            col = col * (1.1 - gy * 0.28)[..., None]
        col = np.where(((np.abs(n - 0.52) < 0.025) & (min(w, h) >= 5))[..., None], b * 0.75, col)
        col = np.where((n2 > 0.74)[..., None], col * 0.6 + b * 0.4, col)
    elif typ == 'rouille':
        col = A * (1.08 - gy * 0.26 + grain * 0.10)[..., None]
        col = np.where((bord == 0)[..., None], np.minimum(col * 1.28 + 10, 255), col)
        if min(w, h) >= 5:
            col = np.where((bord == 1)[..., None], col * 0.72, col)
        r = n + n2 * 0.55
        col = np.where((r > 0.96)[..., None], b * (0.8 + 0.5 * n2)[..., None], col)
        col = np.where((r > 1.18)[..., None], b * 0.55, col)
        if min(w, h) >= 9:
            for y, x in ((2, 2), (2, w - 3), (h - 3, 2), (h - 3, w - 3)):
                col[y, x] = np.minimum(a * 1.6, 255)
    elif typ == 'chiffon':
        q = ((t * long_).astype(int) + ((s + 1) * trav).astype(int) % 2) % 3
        col = A * (0.96 + 0.05 * q + (n - 0.5) * 0.3)[..., None]
        col = np.where((np.sin((s + 1) * trav * 0.55 + n * 3) > 0.7)[..., None], col * 0.6 + b * 0.4, col)
        if len(d) > 3:
            col = col * (1.1 - gy * 0.3)[..., None]
        else:
            col = mix(col, b, np.clip(t * 1.1 - 0.45, 0, 1))
            i = np.clip(((s + 1) / 2 * trav).astype(int), 0, trav - 1)
            fin = 1.0 - 0.36 * noise2(max(trav, 2), 1, c.seed * 5 + 3, 1.3)[0][i]
            alpha = np.where((t <= fin) & ~((noise2(w, h, c.seed * 29, 2.2) > 0.80) & (t > 0.45)), 255.0, 0.0)
            col = np.where(((fin - t) * long_ < 1.5)[..., None], col * 0.6, col)
    col = np.clip(col, 0, 255)
    lum = lum & (alpha > 0)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum.any():
        glow[v:v + h, u:u + w, :3] = np.where(lum[..., None], col, 0)
        glow[v:v + h, u:u + w, 3] = np.where(lum, 255, 0)


texture.paint_face = paint_face
