"""Matieres du peuple des grenouilles et crapauds, et de la libellule geante.  Toutes commencent par g_.

- g_peau (dos et flancs a motif), g_ventre, g_doigt, g_masque (bande sombre de l'oeil) : changent avec la robe (ROBES) ;
- g_palme : membrane entre les doigts ; g_oeil : oeil a pupille couchee ; g_gorge : sac vocal eclaire ;
- g_nenu : feuille de nenuphar ronde a nervures ; g_petale* : petales de lotus ; g_feuille : longue feuille de roseau ;
- g_jonc (vannerie), g_corde, g_bois (bois flotte), g_massette (epi de roseau), g_mousse ;
- g_bronze (vert-de-gris a volutes d'eau), g_nacre (irisee), g_coquille (spire d'escargot), g_lame (nacre tranchante) ;
- g_tissu : etoffe indigo a vagues et lunes ; g_soie : etoffe unie ;
- g_champi / g_lamelle : chapeau et dessous de champignon ; g_lueur, g_poison, g_coeur : parties lumineuses ;
- g_chitine, g_anneau, g_facette, g_aile : la libellule.
"""
import numpy as np
import chemins_grenouilles  # noqa: F401
import texture
import dense2
from texture import noise2

SIDE = ('north', 'south', 'east', 'west')
#           peau, dos, ventre, motif, style, doigts, iris, etoffe, lueur
ROBES = {
    'rainette': ((104, 176, 58), (58, 128, 48), (238, 236, 196), (40, 92, 168), 'raies', (240, 126, 40), (232, 44, 34), (150, 64, 40), (216, 255, 110)),
    'azur': ((46, 128, 240), (28, 88, 214), (104, 190, 250), (16, 16, 38), 'taches', (34, 40, 92), (255, 214, 70), (74, 30, 88), (90, 255, 170)),
    'or': ((246, 184, 34), (222, 134, 20), (252, 222, 120), (26, 20, 24), 'bandes', (30, 24, 28), (190, 240, 255), (24, 92, 104), (130, 230, 255)),
    'vase': ((142, 132, 62), (92, 96, 48), (236, 196, 120), (70, 62, 34), 'verrues', (176, 112, 44), (255, 160, 40), (60, 76, 48), (255, 190, 90)),
    'mauve': ((138, 98, 150), (88, 62, 112), (218, 196, 206), (48, 34, 64), 'verrues', (92, 68, 106), (150, 255, 190), (40, 46, 96), (170, 255, 140)),
    'verre': ((168, 224, 178), (104, 184, 150), (232, 252, 226), (246, 250, 170), 'perles', (206, 244, 190), (255, 206, 80), (46, 52, 124), (255, 210, 110)),
    'fraise': ((214, 46, 36), (156, 24, 32), (240, 110, 70), (20, 20, 44), 'points', (30, 50, 130), (240, 240, 255), (28, 40, 82), (255, 150, 90)),
}
LIBELLULES = {
    'jade': ((28, 132, 112), (12, 58, 74), (170, 240, 120), (120, 235, 210), (110, 255, 220), (54, 214, 160)),
    'rubis': ((168, 30, 44), (74, 12, 34), (255, 176, 60), (255, 176, 130), (255, 150, 70), (255, 110, 60)),
    'azur': ((36, 92, 196), (18, 28, 84), (120, 220, 255), (140, 200, 255), (120, 220, 255), (90, 170, 255)),
    'nuit': ((62, 48, 92), (24, 18, 42), (214, 130, 255), (190, 150, 245), (210, 140, 255), (190, 90, 255)),
}
FIXE = {
    'g_noir': (20, 18, 26), 'g_bouche': (148, 52, 70), 'g_langue': (226, 104, 116), 'g_nenu': (74, 140, 62), 'g_nenu2': (150, 58, 74), 'g_feuille': (120, 148, 60),
    'g_petale': (250, 232, 240), 'g_petale2': (236, 130, 176), 'g_petale3': (150, 120, 226), 'g_jonc': (196, 164, 96), 'g_corde': (166, 136, 88),
    'g_bois': (112, 94, 78), 'g_massette': (110, 62, 36), 'g_mousse': (92, 128, 56), 'g_bronze': (62, 142, 124), 'g_cuivre': (190, 112, 62),
    'g_nacre': (224, 226, 236), 'g_coquille': (150, 104, 70), 'g_coquille2': (206, 176, 132), 'g_lame': (206, 226, 238), 'g_os': (232, 224, 196),
    'g_champi': (176, 52, 70), 'g_champi2': (92, 62, 148), 'g_lamelle': (236, 214, 190), 'g_pied': (232, 220, 200), 'g_cuir': (86, 58, 48), 'g_soie': (40, 44, 92),
    'g_perle': (240, 236, 246), 'g_verre': (150, 200, 190),
}
P = {k: v for k, v in FIXE.items()}
STYLE = ['raies']
LUMI = {'g_lueur', 'g_poison', 'g_coeur', 'g_facette', 'g_oeil', 'g_gorge'}
MOBILES = ('g_peau', 'g_dos', 'g_ventre', 'g_motif', 'g_doigt', 'g_oeil', 'g_tissu', 'g_lueur')
dense2.FIN.update({k: 4 for k in ('g_nenu', 'g_nenu2', 'g_petale', 'g_petale2', 'g_petale3', 'g_feuille', 'g_palme', 'g_tissu', 'g_oeil', 'g_disque')})
dense2.FIN.update({'g_aile': 3, 'g_facette': 3, 'g_bronze': 3, 'g_nacre': 3, 'g_spire': 5, 'g_croissant': 4})


def robe(nom):
    r = ROBES[nom]
    for k, c in zip(MOBILES, r[:4] + r[5:]):
        P[k] = c
    STYLE[0] = r[4]
    P['g_gorge'] = tuple(int(a * 0.55 + b * 0.45) for a, b in zip(r[2], r[8]))
    P['g_poison'] = r[8]
    P['g_coeur'] = r[8]
    P['g_palme'] = tuple(int(a * 0.5 + b * 0.5) for a, b in zip(r[0], r[5]))
    P['g_masque'] = r[3]
    P['g_soie'] = {'azur': (196, 44, 74), 'rainette': (150, 64, 40)}.get(nom, (40, 44, 92))


def robe_libellule(nom):
    a, b, c, d, e, f = LIBELLULES[nom]
    P.update({'g_chitine': a, 'g_chitine2': b, 'g_anneau': c, 'g_aile': d, 'g_facette': f, 'g_luciole': e})


P.update({'g_spire': (0, 0, 0), 'g_disque': (0, 0, 0), 'g_croissant': (0, 0, 0)})
robe('rainette')
robe_libellule('jade')
for _k, _c in P.items():
    texture.PAL[_k] = _c
_suivant = texture.paint_face


def _axe(f, w, h):
    """(t, s) : t de 0 (pied du segment, z0) a 1 (bout) ; s de -1 a 1 en travers."""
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
    return 1 - gy, gx * 2 - 1


def _cellules(w, h, pas, seed):
    """Diagramme de Voronoi : (distance au bord de cellule, numero de cellule)."""
    rng = np.random.RandomState(seed % 2**31)
    yy, xx = np.mgrid[0:h, 0:w]
    pts = [(i * pas + rng.uniform(0.15, 0.85) * pas, j * pas + rng.uniform(0.15, 0.85) * pas) for i in range(-1, int(w // pas) + 2) for j in range(-1, int(h // pas) + 2)]
    d = np.array([np.hypot(xx - a, yy - b) for a, b in pts])
    o = np.sort(d, 0)
    return o[1] - o[0], d.argmin(0), o[0]


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if not mat.startswith('g_') or mat not in P:
        return _suivant(img, glow, c, f, u, v, w, h)
    rng = np.random.RandomState((c.seed * 31 + sum(map(ord, f)) * 7) % 2**31)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    n = noise2(w, h, c.seed * 13 + 1, 4)
    col = np.empty((h, w, 3))
    col[:] = P[mat]
    alpha = np.full((h, w), 255.0)
    lum = np.zeros((h, w), bool)
    force = 0.8
    side = f in SIDE
    t, s = _axe(f, w, h)
    sh = 1 + (n - 0.5) * 0.10 + (0.06 - gy * 0.15 if side else -0.14 if f == 'down' else 0.03)
    X, Y = (xx + 0.5) / w * 2 - 1, (yy + 0.5) / h * 2 - 1

    def mix(m, coul, a=1.0):
        nonlocal col
        k = (np.clip(m, 0, 1) * a)[..., None]
        col = col * (1 - k) + np.array(coul, float) * k

    if mat in ('g_peau', 'g_dos'):
        style = STYLE[0]
        haut = np.clip(0.55 - gy, 0, 1) * 1.6 if side else np.full((h, w), 0.8 if f == 'up' else 0.0)
        if mat == 'g_peau':
            mix(haut, P['g_dos'], 0.75)
        if side and style in ('raies', 'verre', 'verrues', 'perles') and f != 'south':
            mix(np.clip(gy - 0.62, 0, 1) * 2.2, P['g_ventre'], 0.75)
        if style == 'taches':                                          # grandes taches noires bordees de clair
            b, k, r0 = _cellules(w, h, 9.0, c.seed * 7 + 3)
            m = (r0 + n * 1.2 < 3.6) & (k % 2 == 0)
            m2 = (r0 + n * 1.2 < 4.6) & (k % 2 == 0) & ~m
            mix(m2, np.minimum(np.array(P['g_peau']) * 1.35 + 20, 255), 0.6)
            mix(m, P['g_motif'])
            sh = np.where(m, 1 + (n - 0.5) * 0.3, sh)
        elif style == 'bandes':                                        # larges anneaux ondules
            q = (t * max(w, h) + np.sin(s * 2.4 + c.seed) * 1.8 + n * 3) % 13
            mix(q < 5.2, P['g_motif'])
            mix((q >= 5.2) & (q < 6.2), np.minimum(np.array(P['g_peau']) * 1.2 + 10, 255), 0.8)
        elif style == 'points':
            b, k, r0 = _cellules(w, h, 5.0, c.seed * 7 + 3)
            mix(r0 < 1.25, P['g_motif'], 0.9)
        elif style == 'raies':                                         # rainette : flanc bleu barre de creme
            if side and h >= 7:
                m = (gy > 0.5) & (gy < 0.86)
                mix(m, P['g_motif'], 0.8)
                mix(m & ((xx + (yy // 2)) % 6 < 2), (246, 222, 130), 0.95)
                mix((gy > 0.42) & (gy <= 0.5), (246, 236, 150), 0.7)
            for _ in range(w * h // 70):
                cx, cy = rng.randint(0, w), rng.randint(0, h)
                mix((np.hypot(xx - cx, yy - cy) < 1.2) & (gy < 0.45), (226, 246, 150), 0.6)
        elif style == 'perles':                                        # grenouille de verre : perles claires, veines d'or
            v_ = np.abs(noise2(w, h, c.seed * 3 + 1, 6) - 0.5) < 0.035
            mix(v_, (244, 206, 110), 0.55)
            for _ in range(w * h // 42):
                cx, cy = rng.randint(0, w), rng.randint(0, h)
                mix((xx == cx) & (yy == cy), P['g_motif'], 1.0)
                mix((xx == cx) & (yy == cy + 1), P['g_dos'], 0.7)
        elif style == 'verrues':
            q = noise2(w, h, c.seed * 17 + 5, 9)
            mix(np.clip((q - 0.55) * 5, 0, 1), P['g_motif'], 0.42)
            for _ in range(w * h // 48):                               # verrues : point clair, ombre dessous
                cx, cy = rng.randint(0, w), rng.randint(0, h)
                r = rng.choice([0.6, 1.2, 1.6])
                d = np.hypot(xx - cx, yy - cy)
                mix((np.hypot(xx - cx, yy - cy - 1) < r) & (d >= r), P['g_motif'], 0.55)
                mix(d < r, np.minimum(np.array(P['g_peau']) * 1.22 + 16, 255), 0.7)
        if style != 'verrues':                                         # reflet humide
            sh = sh + ((xx - yy + c.seed * 3) % 17 == 0) * (e > 0) * 0.10
    elif mat == 'g_ventre':
        q = noise2(w, h, c.seed * 5 + 2, 3)
        mix(np.abs(X) > 0.86, P['g_peau'], 0.4)
        sh = sh - ((yy + (np.abs(X) * 2).astype(int)) % 6 == 5) * 0.10 + (q > 0.7) * 0.05
        if STYLE[0] in ('taches', 'bandes', 'points'):
            mix(q > 0.68, P['g_motif'], 0.85)
        elif STYLE[0] == 'verrues':
            mix(q > 0.7, P['g_dos'], 0.45)
    elif mat == 'g_doigt':
        mix(np.clip(t - 0.4, 0, 1), np.minimum(np.array(P['g_doigt']) * 1.3 + 16, 255), 0.7)
        sh = sh + ((e == 0) & (min(w, h) > 3)) * -0.10
    elif mat == 'g_palme':
        demi = 0.30 + 0.70 * t
        bord = 1 - 0.20 * (1 - np.abs(np.sin(s * np.pi * 1.5)))
        alpha = np.where((np.abs(s) <= demi) & (t <= bord), 255, 0)
        sh = sh - (np.abs(np.abs(s / demi) - 0.34) < 0.05) * 0.25 - (1 - t) * 0.15
    elif mat == 'g_oeil':
        lum[:] = True
        force = 0.40
        if side:
            mix(np.hypot(X, Y) > 0.95, np.array(P['g_oeil']) * 0.55)
            mix((np.abs(Y) < 0.24) & (np.abs(X) < 0.72), (14, 8, 14))      # pupille couchee
            mix((np.abs(X + 0.45) < 0.17) & (np.abs(Y + 0.55) < 0.17), (255, 255, 245))
            lum = ~((np.abs(Y) < 0.24) & (np.abs(X) < 0.72))
            mix((noise2(w, h, 9, 1.5) > 0.7) & lum, np.minimum(np.array(P['g_oeil']) * 1.3 + 30, 255), 0.6)
        sh = np.ones((h, w))
    elif mat == 'g_gorge':
        v_ = np.abs(noise2(w, h, c.seed * 3 + 1, 5) - 0.5) < 0.045
        r = np.clip(np.hypot(X, Y), 0, 1.2)
        mix(1.1 - r, np.minimum(np.array(P['g_lueur']) * 1.05 + 20, 255), 0.55)
        mix(v_, np.array(P['g_peau']) * 0.8, 0.5)
        lum = ~v_
        force = 0.16
    elif mat in ('g_nenu', 'g_nenu2'):                                 # feuille ronde : encoche, nervures, revers pourpre
        r, a = np.hypot(X, Y), np.arctan2(X, -Y)
        alpha = np.where((r <= 0.985 + 0.03 * np.sin(a * 9)) & ~((np.abs(a) > np.pi - 0.17) & (r > 0.12)), 255, 0)
        if f == 'down' and mat == 'g_nenu':
            col[:] = (134, 62, 76)
        ner = np.abs(((a / (2 * np.pi) * 14) % 1) - 0.5) * r * w * 0.22 < 0.42
        mix(ner & (r < 0.92), np.array(col[0, 0]) * 1.42 + 14, 0.8)
        mix(r > 0.86, (168, 84, 60) if mat == 'g_nenu' else (222, 130, 96), 0.55)
        mix(noise2(w, h, c.seed * 9, 4) > 0.72, col[0, 0] * 0.66, 0.5)
        sh = sh + (0.10 - r * 0.12)
    elif mat.startswith('g_petale'):
        prof = np.where(t < 0.45, 0.46 + 1.15 * t, np.sqrt(np.clip(1 - np.clip((t - 0.45) / 0.56, 0, 1) ** 2.2, 0, 1)))
        alpha = np.where(np.abs(s) <= prof + 0.02, 255, 0)
        bout = {'g_petale': (240, 150, 190), 'g_petale2': (178, 44, 120), 'g_petale3': (72, 60, 178)}[mat]
        mix(np.clip((t - 0.45) * 1.9, 0, 1), bout, 0.95)
        mix(np.clip(0.22 - t, 0, 1) * 4, (250, 240, 170), 0.8)
        ner = np.abs((s / np.maximum(prof, 0.1) * 3.5) % 1 - 0.5) < 0.12
        sh = sh - ner * 0.10 + (np.abs(s) < 0.06) * 0.12
        if mat == 'g_petale3':                                         # le lotus de nuit luit a la pointe
            lum = (np.abs(s) > prof - 0.13) & (t > 0.55) & (alpha > 0)
            mix(lum, (196, 176, 255))
            force = 0.42
    elif mat == 'g_feuille':
        prof = np.minimum(0.55 + t, 1) * np.sqrt(np.clip((1.02 - t) * 1.7, 0, 1))
        alpha = np.where(np.abs(s) <= prof, 255, 0)
        mix(np.clip(t - 0.55, 0, 1) * 1.6, (176, 150, 72), 0.8)
        ty = np.floor(np.abs(s) * 4 + t * max(w, h) * 0.6).astype(int) % 3 == 0
        sh = sh - ty * 0.12 + (np.abs(s) < 1.2 / max(2, min(w, h))) * 0.22
    elif mat == 'g_jonc':                                              # vannerie : brins croises
        a, b = xx // 3, yy // 2
        dessus = (a + b) % 2 == 0
        sh = sh + np.where(dessus, 0.09 - (xx % 3 == 2) * 0.24, -0.13 - (yy % 2) * 0.10)
        mix((b % 5 == 2) & dessus, (92, 112, 58), 0.7)
    elif mat == 'g_corde':
        sh = sh - ((xx + yy) % 3 == 0) * 0.26
    elif mat == 'g_bois':
        L = t * max(w, h)
        fil = np.sin(s * 5 + n * 5 + np.sin(L * 0.25) * 1.2)
        sh = sh - (fil > 0.55) * 0.18 + (fil < -0.75) * 0.10
        mix(noise2(w, h, c.seed * 3, 4) > (0.5 if f == 'up' else 0.72), P['g_mousse'], 0.65)
    elif mat in ('g_massette', 'g_mousse'):
        sh = sh + (rng.rand(h, w) - 0.5) * 0.3
        if mat == 'g_mousse' and side and h > 3:
            alpha = np.where((h - 1 - yy) < rng.randint(0, max(2, h // 2), w)[None, :], 0, 255)
    elif mat in ('g_bronze', 'g_cuivre'):                              # vert-de-gris, volutes de vagues, usure cuivree
        q = noise2(w, h, c.seed * 9 + 5, 4)
        if mat == 'g_bronze':
            mix(q > 0.68, (112, 190, 164), 0.55)
            mix(q < 0.24, (150, 96, 58), 0.6)
        sh = sh + ((e == 0) & ((xx == 0) | (yy == 0))) * 0.10 - ((xx == w - 1) | (yy == h - 1)) * 0.26
        if min(w, h) >= 4:
            mix((e == 0) & ((yy == 0) | (xx == 0)), (214, 142, 84), 0.8)
        if side and min(w, h) >= 10:                                   # frise de vagues enroulees
            VAG = ('00111100', '01000010', '01011010', '01000110', '10000000', '01111111')
            y0 = (h - 6) // 2
            m = np.zeros((h, w), bool)
            for j, l in enumerate(VAG):
                for i in range(1, w - 1):
                    m[y0 + j, i] = l[(i - w // 2) % 8] == '1'
            mix(m, (224, 158, 96), 0.9)
            sh = sh - np.roll(m, 1, 0) * ~m * 0.22
    elif mat in ('g_nacre', 'g_perle', 'g_lame'):                      # irise : la teinte glisse du rose au vert d'eau
        ph = (xx * 0.6 + yy * 0.9) / 6.0 + n * 3 + c.seed
        iris = np.stack([np.sin(ph) * 22, np.sin(ph + 2.1) * 16, np.sin(ph + 4.2) * 20], -1)
        col = col + iris * (0.6 if mat == 'g_lame' else 1)
        if mat == 'g_nacre':
            sh = sh - ((yy + (n * 4).astype(int)) % 5 == 4) * 0.11
        if min(w, h) > 3:
            sh = sh - (e == 0) * 0.13 + ((e == 1) & (yy == 1)) * 0.1
    elif mat in ('g_coquille', 'g_coquille2'):
        L = t * max(w, h)
        q = ((L + n * 2).astype(int)) % 7
        mix(q < 2, P['g_coquille2' if mat == 'g_coquille' else 'g_coquille'], 0.75)
        mix(q == 3, (84, 52, 44), 0.6)
        sh = sh - (e == 0) * 0.14
        mix(noise2(w, h, c.seed * 3, 5) > (0.6 if f == 'up' else 0.8), P['g_mousse'], 0.75)
    elif mat == 'g_spire':                                             # face plate de la coquille : spirale
        r, a = np.hypot(X, Y), np.arctan2(Y, X)
        q = (r * 3.1 - a / (2 * np.pi)) % 1
        col[:] = (206, 176, 132)
        mix(q > 0.45, (156, 108, 72), 0.85)
        mix(q > 0.84, (78, 48, 42), 0.95)
        mix(((a * 9 + np.floor(r * 3.1 - a / (2 * np.pi)) * 2) % 1.6 < 0.35) & (q < 0.84), (238, 214, 170), 0.55)
        alpha = np.where(r <= 1.02, 255, 0)
        mix(noise2(w, h, c.seed, 5) > 0.74, P['g_mousse'], 0.7)
    elif mat == 'g_disque':                                            # pleine lune de nacre gravee d'une grenouille
        r = np.hypot(X, Y)
        col[:] = (228, 230, 240)
        alpha = np.where(r <= 1.0, 255, 0)
        mix((r > 0.8) & (r < 0.9), (62, 142, 124))
        for cx, cy, rr in ((-0.3, -0.25, 0.2), (0.32, 0.1, 0.26), (-0.12, 0.42, 0.16)):
            mix(np.hypot(X - cx, Y - cy) < rr, (190, 196, 220), 0.7)
        lum = (r < 0.8)
        force = 0.35
    elif mat == 'g_croissant':                                         # croissant de lune, pointes en haut
        r, r2 = np.hypot(X, Y), np.hypot(X, Y + 0.52)
        alpha = np.where((r <= 1.0) & (r2 > 0.80), 255, 0)
        col[:] = (232, 234, 246)
        ph = X * 4 + Y * 2
        col = col + np.stack([np.sin(ph) * 18, np.sin(ph + 2) * 14, np.sin(ph + 4) * 16], -1)
        lum = (alpha > 0) & (r2 < 0.94)
        mix(lum, (250, 246, 210))
        force = 0.4
        sh = sh * 0 + 1 - (r > 0.93) * 0.2
    elif mat == 'g_os':
        sh = sh + 0.08 - ((t * max(w, h)).astype(int) % 4 == 0) * 0.08
        mix(np.clip(0.3 - t, 0, 1) * 2.5, (150, 122, 88), 0.7)
    elif mat in ('g_tissu', 'g_soie'):
        sh = sh - ((xx + yy) % 2) * 0.06
        if mat == 'g_tissu' and side and h > 12 and w >= 9:
            base = np.array(P['g_tissu'], float)
            clair = (226, 214, 178)
            k = np.abs(((xx - w // 2) % 12) - 6)
            for y0 in (h - 7, h - 15):                                 # vagues brodees
                if y0 > 3:
                    mix((yy - (y0 + (k * 0.6).astype(int))) == 0, clair, 0.95)
                    mix((yy - (y0 + 2 + (k * 0.6).astype(int))) == 0, (92, 190, 178), 0.9)
            for j, y0 in enumerate(range(5, h - 19, 9)):               # semis de lunes
                a = (xx + j * 7) % 14 - 6.5
                mix((np.hypot(a, yy - y0) < 2.7) & (np.hypot(a - 1.3, yy - y0 + 0.5) > 2.1), clair, 0.95)
            mix((xx <= 1) | (xx >= w - 2), clair, 0.7)
            mix((xx == 2) | (xx == w - 3), base * 0.6, 0.8)
            alpha = np.where((yy >= h - 3) & (xx % 4 == 3), 0, alpha)
        elif mat == 'g_soie':
            sh = sh - (np.sin(xx * 0.9 + n * 3) > 0.6) * 0.12
    elif mat in ('g_champi', 'g_champi2'):
        for _ in range(max(1, w * h // 60)):
            cx, cy, r = rng.randint(0, w), rng.randint(0, h), rng.choice([0.7, 1.3, 2.0])
            d = np.hypot(xx - cx, yy - cy)
            m = d < r
            mix(m, (250, 236, 214) if mat == 'g_champi' else (170, 255, 214))
            if mat == 'g_champi2':
                lum |= m
        force = 0.3
        if side:
            mix(np.clip(gy - 0.6, 0, 1) * 2, np.array(P[mat]) * 0.55, 0.7)
    elif mat == 'g_lamelle':
        r = (np.arctan2(Y, X) * 10) if not side else xx * 0.5
        sh = sh - (np.sin(r * 2) > 0.2) * 0.24
    elif mat == 'g_pied':
        sh = sh - (xx % 3 == 0) * 0.10 - gy * 0.1
    elif mat in ('g_lueur', 'g_poison', 'g_coeur'):
        lum[:] = True
        mix(np.clip(1.1 - np.hypot(X, Y), 0, 1), (255, 255, 240), 0.8)
        sh = np.ones((h, w))
        force = 0.42
    elif mat == 'g_luciole':
        lum[:] = True
        force = 0.45
        mix(np.clip(1.1 - np.hypot(X, Y), 0, 1), (255, 255, 255), 0.7)
        sh = np.ones((h, w))
    elif mat in ('g_chitine', 'g_chitine2'):                           # carapace vernie : reflet, liseres, points
        mix(np.clip(gy - 0.45, 0, 1) if side else np.zeros((h, w)), P['g_chitine2'], 1.3)
        ref = np.abs((xx * 0.5 + yy) - (w * 0.18 + h * 0.3)) < 1.3
        mix(ref & (e > 0), np.minimum(np.array(P[mat]) * 1.6 + 46, 255), 0.65)
        sh = sh - (e == 0) * 0.22
        mix(noise2(w, h, c.seed * 7, 2) > 0.90, P['g_anneau'], 0.35)
    elif mat == 'g_anneau':
        sh = sh - (e == 0) * 0.12
        ph = (xx + yy) / 5.0 + c.seed
        col = col + np.stack([np.sin(ph) * 16, np.sin(ph + 2) * 12, np.sin(ph + 4) * 16], -1)
    elif mat == 'g_facette':                                           # oeil compose : alveoles
        r_ = yy // 3
        q = (xx + (r_ % 2) * 2) % 4
        bord = (yy % 3 == 2) | (q == 3)
        mix(np.clip(1.15 - np.hypot(X - 0.1, Y + 0.35), 0, 1), np.minimum(np.array(P['g_facette']) * 1.2 + 70, 255), 0.75)
        mix(np.clip(gy - 0.6, 0, 1) * 2, P['g_chitine2'], 0.8)
        mix(bord, np.array(P['g_chitine2']) * 0.9, 0.7)
        lum = ~bord
        force = 0.24
        sh = np.ones((h, w))
    elif mat == 'g_aile':
        # aile de libellule : longeron epais devant, nervures, cellules irisees, stigma lumineux
        av = -s * getattr(c, 'sens', 1) * (1 if f == 'up' else 1)      # 1 = bord d'attaque
        av = av * getattr(c, 'avant', 1)
        prof_ar = np.minimum(0.45 + 2.0 * t ** 0.8, 1) * np.sqrt(np.clip(1 - np.clip((t - 0.55) / 0.46, 0, 1) ** 2.4, 0, 1))
        prof_av = 0.80 + 0.2 * np.minimum(t * 3, 1) - np.clip(t - 0.86, 0, 1) ** 2 * 26
        alpha = np.where((av <= prof_av) & (av >= -prof_ar), 255, 0)
        b, k, r0 = _cellules(w, h, 6.0, c.seed * 0 + 77 + (w if w > h else h))
        lon = max(w, h)
        larg = min(w, h) / 2.0
        ner = b < 0.9
        cost = (prof_av - av) * larg < 2.2
        diag = np.abs(av - (0.55 - 0.5 * t)) * larg < 0.75
        diag |= np.abs(av - (0.30 - 1.15 * t)) * larg < 0.75
        bordar = (av + prof_ar) * larg < 1.2
        teinte = np.stack([np.sin(t * 7 + av * 2) * 34, np.sin(t * 7 + av * 2 + 2) * 26, np.sin(t * 7 + av * 2 + 4) * 34], -1)
        col = col + teinte
        mix(np.clip(0.25 - t, 0, 1) * 3, P['g_chitine'], 0.8)
        mix(np.clip(t - 0.7, 0, 1) * 1.6, P['g_chitine2'], 0.7)
        trou = (k % 3 != 0) & ~ner & (t > 0.14) & (r0 < 2.1)            # cellules ouvertes : on voit au travers
        alpha = np.where(trou & ~cost & ~diag & ~bordar, 0, alpha)
        mix(ner | diag | bordar, P['g_chitine2'], 0.85)
        mix(cost, P['g_chitine'], 1.0)
        st = (t > 0.80) & (t < 0.90) & (av > prof_av - 0.34) & (alpha > 0)
        mix(st, P['g_luciole'])
        lum = st
        force = 0.5
        sh = 1 + (n - 0.5) * 0.1
    elif mat == 'g_masque':
        sh = sh + ((xx - yy) % 9 == 0) * 0.3
    elif mat == 'g_bouche':
        sh = sh - gy * 0.2
    elif mat == 'g_cuir':
        sh = sh - (e == 0) * 0.2
        mix((e == 1) & ((xx + yy) % 3 == 0) & (min(w, h) > 6), (206, 176, 120), 0.8)
    elif mat == 'g_verre':
        alpha = np.where((e == 0) | ((xx + yy) % 7 == 0), 255, 0)
    col = np.clip(col * sh[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum.any():
        lum = lum & (alpha > 0)
        glow[v:v + h, u:u + w, :3] = np.where(lum[..., None], col * force, 0)
        glow[v:v + h, u:u + w, 3] = np.where(lum, 255, 0)


texture.paint_face = paint_face
