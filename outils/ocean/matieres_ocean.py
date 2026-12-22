"""Matieres du peuple de l'ocean (kraken, sirenes), ajoutees a celles des betes epiques.

Types propres a l'ocean : chair (peau tachetee, points lumineux), ventouse, ecailles, voile (nageoire a rayons,
bord dechiquete), cheveu, nacre (coquillage cotele), visage (peint d'un bloc).
Une robe change toute la palette : kraken('abysse'), sirene('lagon')...
"""
import numpy as np
import chemins_ocean  # noqa: F401
import matieres_epique as ME
import texture
from texture import noise2

M = {}
_suivant = texture.paint_face

KRAKENS = {
    #            dos, ventre, extremite, ventouse (chair, creux), lueur, voile
    'abysse': ((46, 30, 74), (104, 48, 96), (168, 52, 74), (236, 200, 178), (150, 74, 92), (70, 240, 226), (96, 28, 70)),
    'corail': ((122, 32, 26), (190, 78, 48), (236, 142, 74), (250, 226, 190), (186, 96, 70), (255, 214, 90), (150, 36, 40)),
    'spectral': ((44, 74, 92), (112, 152, 162), (188, 216, 212), (240, 246, 236), (120, 150, 156), (150, 255, 190), (62, 112, 124)),
}
SIRENES = {
    #        peau, cheveux (racine, bout), ecailles (dos, clair), voile (base, milieu, bord), tenue, metal (deux tons), lueur
    'lagon': ((236, 206, 184), (150, 34, 40), (240, 104, 62), (14, 92, 110), (72, 206, 186), (20, 120, 136), (70, 208, 196), (130, 246, 226), (240, 232, 214), (214, 154, 56), (255, 236, 160), (110, 255, 236)),
    'abysses': ((174, 186, 214), (28, 26, 62), (92, 70, 190), (30, 26, 72), (98, 84, 200), (36, 26, 92), (112, 70, 214), (120, 236, 255), (92, 84, 128), (120, 132, 164), (226, 236, 255), (110, 190, 255)),
    'nacre': ((250, 226, 214), (214, 176, 116), (255, 244, 214), (206, 128, 158), (255, 214, 214), (226, 146, 176), (250, 200, 204), (255, 250, 226), (252, 244, 236), (222, 170, 90), (255, 244, 190), (255, 214, 240)),
}


def fonce(c, k):
    return tuple(min(255, int(x * k)) for x in c)


def kraken(nom):
    dos, ventre, bout, v1, v2, lueur, voile = KRAKENS[nom]
    M.update({
        'k_dos': ('chair', dos, fonce(dos, 0.55), lueur), 'k_flanc': ('chair', tuple((a + b) // 2 for a, b in zip(dos, ventre)), dos, lueur),
        'k_ventre': ('chair', ventre, fonce(ventre, 0.62), None), 'k_bout': ('chair', bout, ventre, None),
        'k_vent': ('ventouse', v1, v2), 'k_voile': ('voile', fonce(dos, 0.9), voile, lueur, 'lueur'), 'k_web': ('voile', dos, voile, bout),
        'k_lum': ('lueur', lueur, fonce(lueur, 1.3)), 'k_tuile': ('tuile', fonce(dos, 1.9), fonce(dos, 0.6), ventre, lueur), 'k_gueule': ('peau', (120, 18, 40), (60, 6, 24)),
    })


def sirene(nom):
    peau, ch1, ch2, e1, e2, v1, v2, v3, ten, or1, or2, lueur = SIRENES[nom]
    M.update({
        's_peau': ('teint', peau, e2), 's_visage': ('visage', peau, ch1, lueur, e2),
        's_cheveu': ('cheveu', ch1, ch2), 's_cheveu2': ('cheveu', fonce(ch1, 0.72), fonce(ch2, 0.85)), 's_ruban': ('meche_', ch1, ch2),
        's_ec': ('ecailles', e1, e2), 's_ec2': ('ecailles', tuple((a + b) // 2 for a, b in zip(e1, e2)), v3), 's_ec_s': ('ecailles', fonce(e1, 0.6), e1),
        's_voile': ('voile', v1, v2, v3, 'lueur'), 's_voile2': ('voile', fonce(v1, 0.75), v1, v2),
        's_nacre': ('nacre', ten, fonce(ten, 0.7), v2), 's_tissu': ('ecailles', fonce(e1, 0.45), fonce(e1, 0.95)),
        's_or': ('metal', or1, or2), 's_or2': ('metal', fonce(or1, 0.6), or1), 's_lum': ('lueur', lueur, (255, 255, 255)),
        's_perle': ('perle', (250, 244, 240), v2),
    })


M.update({
    'o_ancre': ('metal', (74, 78, 84), (150, 112, 76)), 'o_corail': ('corne', (226, 84, 62), (255, 196, 150)), 'o_algue': ('voile', (26, 66, 40), (58, 120, 56), (130, 180, 80)),
    'o_bernacle': ('corne', (196, 188, 170), (120, 112, 104)), 'o_plaque': ('carapace', (72, 62, 84), (30, 24, 44), (150, 190, 170)),
    'o_bec': ('bec', (112, 92, 84), (40, 30, 36)), 'o_dent': ('corne', (238, 226, 196), (170, 140, 104)), 'o_oeil': ('oeil_k', (255, 176, 40), (18, 8, 20)),
    'o_mat': ('bois', (92, 66, 46), (54, 38, 28)), 'o_toile': ('toile', (176, 164, 140), (112, 100, 86)),
})
kraken('abysse')
sirene('lagon')
PROPRES = ('chair', 'ventouse', 'ecailles', 'voile', 'cheveu', 'meche_', 'nacre', 'visage', 'teint', 'perle', 'oeil_k', 'toile', 'tuile')


def maj():
    for n, d in M.items():
        ME.MATIERES[n] = d
        texture.PAL[n] = d[1]


def mix(a, b, k):
    return a * (1 - k[..., None]) + b * k[..., None]


def visage(w, h, d):
    """Visage peint a la main sur la face avant, 20 x 22 texels."""
    peau, brun, lueur, ec = (np.array(x, float) for x in d[1:5])
    col = np.array(np.broadcast_to(peau, (h, w, 3)))
    lum = np.zeros((h, w), bool)
    yy, xx = np.mgrid[0:h, 0:w]
    col *= (1.04 - 0.12 * yy / h)[..., None]
    X = np.minimum(xx, w - 1 - xx)                                    # symetrie : 0 au bord, w/2 - 1 au milieu
    cx = w // 2 - 1

    def trait(m, c, k=1.0):
        col[m] = col[m] * (1 - k) + np.array(c, float) * k
    o = h // 2                                                       # ligne des yeux
    trait((yy == o + 2) & (X >= 2) & (X <= 6), peau * 0.84)          # sous les yeux
    trait((X >= 2) & (X <= 6) & (yy >= o - 1) & (yy <= o + 1), (222, 232, 236))
    iris = (X >= 3) & (X <= 5) & (yy >= o - 1) & (yy <= o + 1)
    trait(iris, lueur * 0.82)
    lum |= iris & (yy >= o)
    trait((X == 4) & (yy >= o - 1) & (yy <= o), lueur * 0.18)        # pupille
    trait((X >= 1) & (X <= 6) & (yy == o - 2), brun * 0.3)            # paupiere lourde
    trait((X == 1) & (yy == o - 1), brun * 0.3)                      # pointe du trait, vers la tempe
    trait((X == 0) & (yy == o - 3), brun * 0.3)
    trait((X >= 1) & (X <= 6) & (yy == o - 3), ec, 0.55)              # fard d'ecailles
    trait((X >= 2) & (X <= cx - 1) & (yy == o - 5 + (X > 5)), brun * 0.6)     # sourcils
    trait((X == cx) & (yy >= o + 3) & (yy <= o + 4), peau * 0.84)    # nez
    trait((X == cx - 1) & (yy == o + 4), peau * 0.76)
    trait((X >= cx - 2) & (yy == o + 7), (168, 58, 66))              # levres
    trait((X >= cx - 1) & (yy == o + 8), (206, 96, 94))
    trait((X <= 2) & (yy >= o + 4) & ((xx + yy) % 2 == 0), ec, 0.7)   # ecailles des joues
    trait((X == cx) & (yy >= 3) & (yy <= o - 5) & (yy % 2 == 0), ec, 0.8)
    trait((X == cx - 1) & (yy >= 3) & (yy <= o - 6) & (yy % 2 == 1), ec, 0.6)
    return col, lum


def paint_face(img, glow, c, f, u, v, w, h):
    d = M.get(c.mat)
    if d is None or d[0] not in PROPRES:
        return _suivant(img, glow, c, f, u, v, w, h)
    typ, a, b = d[0], np.array(d[1], float), np.array(d[2], float)
    rng = np.random.RandomState((c.seed * 31 + sum(ord(x) for x in f) * 7) % 2**31)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    side = f in ME.SIDE
    bord = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    grain = rng.rand(h, w) - 0.5
    n = noise2(w, h, c.seed * 13 + 1, 5)
    alpha = np.full((h, w), 255.0)
    lum = np.zeros((h, w), bool)
    t, s = ME._axe(f, w, h)
    A = np.array(np.broadcast_to(a, (h, w, 3)), float)
    if typ == 'chair':
        ta = noise2(w, h, c.seed * 3 + 2, 3.2)
        fi = noise2(w, h, c.seed * 7 + 5, 1.5)
        col = mix(A, b, np.clip((ta - 0.5) * 3.2, 0, 1) * 0.85)
        col = np.where(((ta < 0.36) & (fi > 0.45))[..., None], np.minimum(col * 1.28 + 10, 255), col)
        cerne = np.abs(ta - 0.5) < 0.035
        col = np.where(cerne[..., None], col * 0.74, col)
        if side:
            col = col * (1.12 - gy * 0.32)[..., None]
        if d[3] is not None and min(w, h) >= 9:                       # points et veines lumineuses des profondeurs
            g = np.array(d[3], float)
            veine = (np.abs(noise2(w, h, c.seed * 11 + 3, 7) - 0.5) < 0.012) & (bord > 1)
            pts = (rng.rand(h, w) > 0.994) & (bord > 1)
            halo = np.zeros((h, w), bool)
            halo[1:] |= pts[:-1]
            halo[:-1] |= pts[1:]
            halo[:, 1:] |= pts[:, :-1]
            halo[:, :-1] |= pts[:, 1:]
            col = np.where(halo[..., None], col * 0.4 + g * 0.5, col)
            lum = pts | veine
            col = np.where(lum[..., None], g, col)
    elif typ == 'ventouse':
        r = np.hypot((xx + 0.5) / w * 2 - 1, (yy + 0.5) / h * 2 - 1)
        col = A * (1.05 - 0.25 * gy)[..., None]
        if f in ('south', 'north'):
            col = np.where((r < 0.74)[..., None], b, A)
            col = np.where((r < 0.36)[..., None], b * 0.5, col)
    elif typ == 'ecailles':
        r = 4
        rang = yy // r
        dx = (xx + (rang % 2) * 2) % 4
        ry = yy % r
        k = np.clip(0.75 - t * 0.35 + (n - 0.5) * 0.7, 0, 1) if side else np.full((h, w), 0.35) + (n - 0.5) * 0.6
        col = mix(A, b, np.clip(k * 0.55, 0, 1))
        col = np.where(((ry == 3) | ((dx == 0) & (ry > 0)))[..., None], col * 0.72, col)
        col = np.where(((ry == 0) & ((dx == 2) | (dx == 1)))[..., None], col * 0.45 + b * 0.6, col)
        eclat = (ry == 1) & (dx == 2) & (rng.rand(h, w) > 0.72)
        col = np.where(eclat[..., None], np.minimum(b * 1.15 + 24, 255), col)
        if side:
            col = col * (1.06 - gy * 0.18)[..., None]
    elif typ == 'voile':
        bout, opt = np.array(d[3], float), d[4] if len(d) > 4 else ''
        long_, larg = max(w, h), min(w, h)
        dents = noise2(1, larg, c.seed * 5, 1.2)[:, 0]
        si = np.clip(((s + 1) * 0.5 * (larg - 1)).astype(int), 0, larg - 1)
        rayon = ((si + 1) % 4 == 0) | (np.abs(s) < 1.1 / max(larg, 2))
        lim = 0.90 + 0.10 * rayon - 0.14 * dents[si]
        prof = np.clip(0.62 + t * 1.5, 0, 1) * np.sqrt(np.clip((1.03 - t) * 5, 0, 1))
        trou = (noise2(w, h, c.seed * 9 + 1, 3) > 0.86) & (t > 0.55) & ~rayon
        alpha = np.where((np.abs(s) <= prof + 0.02) & (t <= lim) & ~trou, 255.0, 0.0)
        col = mix(A, b, np.clip(t * 1.6, 0, 1))
        col = mix(col, bout, np.clip((t - 0.62 + grain * 0.1) * 3.2, 0, 1))
        col = np.where(rayon[..., None], np.minimum(col * 1.22 + 16, 255), col)
        col = np.where((((t * long_).astype(int) % 6) == 0)[..., None], col * 0.88, col)
        if opt == 'lueur':
            lum = (t > 0.8) & (rayon | (t > lim - 2.0 / long_))
            lum |= rayon & (t > 0.35) & ((t * long_).astype(int) % 5 == 0)
            col = np.where(lum[..., None], bout, col)
    elif typ in ('cheveu', 'meche_'):
        larg = min(w, h)
        si = ((s + 1) * 0.5 * larg + np.sin(t * 7 + c.seed) * 1.1 + 40).astype(int)
        br = np.array([0.80, 1.0, 1.12, 0.92, 1.04])[(si * 3 + c.seed) % 5]
        col = mix(A, b, np.clip((t * 0.7 if typ == 'cheveu' else t) + (n - 0.5) * 0.3, 0, 1)) * br[..., None]
        if typ == 'cheveu' and side:
            col = np.where((np.abs(gy - 0.24 + (n - 0.5) * 0.14) < 0.07)[..., None], np.minimum(col * 1.22 + 14, 255), col)
        if typ == 'meche_':
            q = np.abs(s - np.sin(t * 5 + c.seed) * 0.16)
            prof = np.minimum(np.clip(0.7 + t, 0, 1), np.clip((1.04 - t) * 2.6, 0, 1))
            alpha = np.where(q <= prof, 255.0, 0.0)
    elif typ == 'nacre':
        dents = 0.5 + 0.5 * np.cos(np.arctan2(s, 1.15 - t) * 15)
        cerne = ((t * max(w, h)).astype(int) % 5) == 0
        iris = np.array(d[3], float)
        col = mix(A, b, 0.55 * (1 - dents))
        col = mix(col, iris, np.clip((n - 0.52) * 2.2, 0, 0.45))
        col = np.where(cerne[..., None], col * 0.9, col)
        col = np.where((bord == 0)[..., None], np.minimum(col * 1.1 + 10, 255), col)
        if side:
            col = col * (1.06 - gy * 0.2)[..., None]
    elif typ == 'visage' and f == 'north':
        col, lum = visage(w, h, d)
    elif typ in ('teint', 'visage'):
        col = A * (1.05 - 0.12 * gy + grain * 0.02)[..., None]
        if typ == 'teint':
            e_ = np.array(d[2], float)
            m = (noise2(w, h, c.seed * 3 + 7, 3) > 0.7) & ((xx + yy) % 2 == 0)
            col = np.where(m[..., None], col * 0.5 + e_ * 0.5, col)
    elif typ == 'perle':
        r = np.hypot((xx + 0.5) / w - 0.36, (yy + 0.5) / h - 0.3)
        col = mix(A, b, np.clip(r * 0.8 - 0.1, 0, 0.6))
        col = np.where((r < 0.16)[..., None], 255, col)
    elif typ == 'oeil_k':                                            # oeil de poulpe : fente horizontale en vague
        X, Y = (xx + 0.5) / w * 2 - 1, (yy + 0.5) / h * 2 - 1
        r = np.hypot(X, Y)
        col = mix(np.minimum(A * 1.2 + 20, 255), np.array([190, 40, 20.0]), np.clip(r * 1.1 - 0.35, 0, 1))
        col = np.where((((np.arctan2(Y, X) * 6).astype(int) % 2 == 0) & (r > 0.4))[..., None], col * 0.84, col)
        fente = np.abs(Y - 0.16 * np.sin(X * 4.2)) < 0.3 * np.sqrt(np.clip(1 - (X / 0.86) ** 2, 0, 1)) + 0.03
        fente &= np.abs(X) < 0.86
        col = np.where(fente[..., None], b, col)
        lum = ~fente
    elif typ == 'tuile':                                             # plaque de coquille en ogive : cernes de croissance, bord clair
        lim = np.sqrt(np.clip(1 - ((t - 0.45) / 0.58) ** 2, 0, 1)) if f in ('up', 'down') else np.ones((h, w))
        lim = np.where(t < 0.45, 1.0, lim)
        alpha = np.where((np.abs(s) <= lim) & ((f in ('up', 'down')) | (t < 0.5)), 255.0, 0.0)
        r = np.maximum(np.abs(s) / np.maximum(lim, 0.05), t)
        cerne = ((t * max(w, h) + np.abs(s) ** 2 * -5 + n * 2 + 40).astype(int) % 5) == 0
        col = mix(b[None, None, :] * np.ones((h, w, 1)), a, np.clip(t * 1.15 - 0.1 + (n - 0.5) * 0.4, 0, 1))
        col = np.where(cerne[..., None], col * 0.78, col)
        col = mix(col, np.array(d[3], float), np.clip((r - 0.84) * 6, 0, 0.75))
        depot = (noise2(w, h, c.seed * 9 + 5, 3) > 0.8) & (t < 0.8)
        col = np.where(depot[..., None], col * 0.5 + np.array([176, 184, 168.0]) * 0.5, col) * (1 + grain * 0.06)[..., None]
    elif typ == 'toile':
        trou = noise2(w, h, c.seed * 5 + 1, 4)
        alpha = np.where((trou > 0.74) | (gy > 0.72 + 0.5 * noise2(w, 1, c.seed, 2)[0][xx] * 0.9), 0.0, 255.0)
        col = mix(A, b, np.clip(n * 1.1 - 0.2, 0, 1)) * (1 - 0.1 * ((xx + yy) % 2))[..., None]
    col = np.clip(col, 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    lum = lum & (alpha > 0)
    if lum.any():
        glow[v:v + h, u:u + w, :3] = np.where(lum[..., None], col, 0)
        glow[v:v + h, u:u + w, 3] = np.where(lum, 255, 0)


maj()
texture.paint_face = paint_face
