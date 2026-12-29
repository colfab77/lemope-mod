"""Matieres des Aubains.  naissance(nom) change le trait du biome (bois, givre, ecaille, champignon, plume) et la tenue du metier.
Deux types de plus : 'fele' (pierre pale fendue, l'or lumineux coule dans les fentes) et 'trait' (visage peint)."""
import numpy as np
import chemins_aubains  # noqa: F401
import matieres_epique as ME
import texture
from texture import noise2

ME.MATIERES.update({
    'a_peau': ('peau', (206, 202, 204), (172, 168, 180)),
    'a_peau2': ('peau', (164, 158, 172), (126, 120, 138)),
    'a_ombre': ('peau', (30, 26, 36), (16, 13, 22)),
    'a_main': ('peau', (58, 52, 66), (36, 32, 44)),
    'a_sabot': ('corne', (70, 62, 72), (30, 26, 34)),
    'a_pierre': ('pierre', (196, 192, 190), (150, 146, 152)),
    'a_pierre2': ('pierre', (134, 130, 140), (96, 92, 106)),
    'a_fele': ('fele', (200, 196, 194), (255, 190, 70)),
    'k_acier': ('metal', (176, 184, 200), (246, 250, 255)),
    'a_marmite': ('metal', (48, 48, 58), (130, 132, 146)),
    'a_papier': ('tissu', (222, 204, 160), (176, 150, 104), (150, 40, 34), 'net'),
    'a_poil': ('poil', (74, 64, 72), (40, 34, 44)),
})
# trait principal, trait sombre, corne, lame, feuillage (pied, milieu, bout), lueur, cheveux (pied, milieu, bout), tissu, tissu 2, bande
NAISSANCES = {
    'foret': (('bois', (112, 78, 50), (62, 42, 30)), ('bois', (72, 50, 36), (40, 28, 22)), ((52, 84, 34), (104, 146, 46), (196, 200, 82)), (190, 255, 90),
              ((38, 30, 26), (84, 56, 36), (150, 98, 48)), (54, 74, 48), (92, 58, 36), (204, 160, 70)),
    'neige': (('glace', (112, 178, 222), (232, 248, 255)), ('glace', (54, 98, 158), (150, 206, 240)), ((120, 176, 220), (196, 226, 244), (250, 254, 255)), (110, 226, 255),
              ((150, 166, 196), (204, 216, 232), (248, 250, 255)), (42, 56, 92), (116, 126, 148), (196, 206, 222)),
    'desert': (('ecaille', (206, 158, 84), (134, 86, 46)), ('ecaille', (146, 88, 50), (84, 46, 34)), ((120, 52, 30), (206, 112, 44), (250, 206, 110)), (255, 190, 50),
               ((28, 22, 30), (58, 40, 46), (120, 66, 50)), (150, 54, 40), (212, 172, 110), (246, 200, 90)),
    'spores': (('peau', (212, 196, 176), (166, 140, 136)), ('peau', (150, 40, 70), (92, 20, 54)), ((90, 24, 66), (176, 50, 100), (246, 150, 170)), (255, 110, 210),
               ((50, 26, 60), (104, 50, 110), (190, 110, 176)), (78, 46, 88), (110, 104, 62), (206, 190, 120)),
    'cendre': (('fele', (78, 70, 82), (255, 112, 28)), ('fele', (52, 46, 58), (255, 84, 20)), ((44, 38, 58), (92, 74, 118), (168, 134, 196)), (255, 104, 24),
               ((18, 16, 22), (46, 34, 40), (150, 44, 26)), (52, 44, 50), (104, 62, 42), (214, 96, 40)),
}


def naissance(nom):
    t, t2, f, lu, ch, ti, ti2, ba = NAISSANCES[nom]
    s = lambda c, k=.58: tuple(int(x * k) for x in c)
    cl = tuple(min(255, x + 90) for x in lu)
    ME.MATIERES.update({
        'a_trait': t, 'a_trait2': t2, 'a_feuille': ('plume',) + f, 'a_feuille2': ('plume', s(f[0], .8), f[0], f[1]),
        'a_flamme': ('braise',) + f + ((140, 142, 164), lu), 'a_lueur': ('lueur', lu, cl), 'a_cheveu': ('meche',) + ch, 'a_cheveu2': ('meche', s(ch[0], .8), ch[0], ch[1]),
        'a_calotte': ('poil', ch[1], ch[0]), 'a_tissu': ('tissu', ti, s(ti), ba), 'a_tissu_net': ('tissu', ti, s(ti), ba, 'net'),
        'a_tissu2': ('tissu', ti2, s(ti2), ba), 'a_tissu2_net': ('tissu', ti2, s(ti2), ba, 'net'), 'a_bande': ('tissu', ba, s(ba, .7), ba, 'net'),
        'a_visage': ('trait', (212, 207, 207), {'neige': (70, 120, 190), 'spores': (170, 50, 100), 'cendre': (190, 60, 30)}.get(nom, t[1])),
        'a_chapeau': ('chapeau', t2[1], (240, 226, 206)),
    })
    for n in ME.MATIERES:
        texture.PAL.setdefault(n, ME.MATIERES[n][1])


naissance('foret')
_suivant = texture.paint_face


def paint_face(img, glow, c, f, u, v, w, h):
    d = ME.MATIERES.get(c.mat)
    if d is None or d[0] not in ('fele', 'trait', 'chapeau'):
        return _suivant(img, glow, c, f, u, v, w, h)
    rng = np.random.RandomState((c.seed * 31 + sum(ord(x) for x in f) * 7) % 2**31)
    yy, xx = np.mgrid[0:h, 0:w]
    a, b = (np.array(x, float) for x in d[1:3])
    n = noise2(w, h, c.seed * 13 + 1, 5)
    bord = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    grain = rng.rand(h, w) - .5
    lum = np.zeros((h, w), bool)
    col = np.broadcast_to(a, (h, w, 3)) * (.88 + .2 * n + grain * .07)[..., None]
    if f not in ('up', 'down'):
        col = col * (1.08 - .3 * yy / max(1, h - 1))[..., None]
    if d[0] == 'fele':
        col = np.where((bord == 0)[..., None], col * .78, col)
        if min(w, h) >= 5:                                              # une ou deux fentes en zigzag, qui traversent la face
            for _ in range(1 + (w * h > 220)):
                x, y = rng.randint(1, w - 1), 0
                sens = rng.choice([-1, 1])
                fin = h if rng.rand() < .6 else int(h * .7)
                while y < fin and 0 <= x < w:
                    lum[y, x] = True
                    if rng.rand() < .55:
                        x += sens
                        if 0 <= x < w:
                            lum[y, x] = True
                        if rng.rand() < .3:
                            sens = -sens
                    y += 1
            pres = np.zeros_like(lum)
            pres[:, 1:] |= lum[:, :-1]; pres[:, :-1] |= lum[:, 1:]; pres[1:] |= lum[:-1]; pres[:-1] |= lum[1:]
            col = np.where((pres & ~lum)[..., None], col * .62, col)
            col = np.where(lum[..., None], b * (.8 + .35 * n)[..., None], col)
    elif d[0] == 'trait':                                               # deux larmes peintes sous les yeux, une bande au front
        if f == 'north' and w >= 8:
            m = (np.abs(np.abs(xx - (w - 1) / 2) - w * .29) < .8) & (yy > h * .5) & (yy < h * .86)
            m |= (np.abs(xx - (w - 1) / 2) < .8) & (yy < h * .36)
            col = np.where(m[..., None], b, col)
    else:                                                               # chapeau de champignon : taches claires
        t = noise2(w, h, c.seed * 5 + 2, 3.0) > .68
        col = np.where(t[..., None], b, col)
        col = np.where((bord == 0)[..., None], col * .75, col)
    col = np.clip(col, 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = 255
    if lum.any():
        glow[v:v + h, u:u + w, :3] = np.where(lum[..., None], col, 0)
        glow[v:v + h, u:u + w, 3] = np.where(lum, 255, 0)


texture.paint_face = paint_face
