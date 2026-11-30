"""Matieres du Grand Yeti : fourrure, peau bleu nuit, glace et cristaux lumineux."""
import numpy as np
import commun  # noqa: F401
import peinture  # noqa: F401  (matieres des boss squelettes : cuir, fer...)
import texture
from texture import noise2

NOUVEAU = {
    'fur': (236, 241, 248),        # fourrure blanche
    'fur_dark': (196, 208, 226),   # fourrure a l'ombre (dessous, creux)
    'fur_torn': (226, 233, 244),   # franges de poils (plans)
    'fur_blue': (150, 176, 210),   # meches bleutees (dos, crete)
    'skin': (104, 124, 158),         # peau bleu nuit (visage, mains, pieds)
    'skin_dark': (58, 68, 96),
    'ice': (156, 214, 240),        # glace (cornes, brassards)
    'ice_dark': (96, 156, 200),
    'tusk': (230, 222, 198),       # defenses et dents
    'ice_glow': (120, 232, 255),   # cristaux lumineux
    'eye_ice': (190, 252, 255),    # yeux
    'rune_ice': (80, 200, 255),    # runes gravees
}
texture.PAL.update(NOUVEAU)
texture.GLOW.update({'ice_glow', 'eye_ice', 'rune_ice'})

_orig = texture.paint_face


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat not in NOUVEAU or mat in texture.GLOW:
        return _orig(img, glow, c, f, u, v, w, h)
    rng = np.random.RandomState(c.seed * 7 + hash(f) % 1000)
    base = np.array(texture.PAL[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    n1 = noise2(w, h, c.seed * 13 + 1, 3)
    n2 = rng.rand(h, w)
    edge = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.10 + (n2 - 0.5) * 0.04
    side = f in ('north', 'south', 'east', 'west')
    if mat in ('fur', 'fur_dark', 'fur_torn', 'fur_blue'):
        # meches : traits verticaux irreguliers, creux bleutes, pointes plus claires
        ph = rng.rand(w) * 6.28
        if side:
            meche = (np.sin(xx * 1.3 + ph[xx // 2 * 2] * 0.5 + yy * 0.18) * 0.5 + 0.5) ** 3
            g = yy / max(1, h - 1)
            shade = shade - meche * 0.10 + (0.05 - g * 0.10)
            creux = noise2(w, h, c.seed * 3 + 7, 3.5) > 0.74
            col = np.where(creux[..., None], col * np.array([0.82, 0.88, 0.97]), col)
            # pointes claires au bas de chaque meche
            pointe = ((yy + (ph[xx] * 3).astype(int)) % 5 == 0)
            col = np.where(pointe[..., None], np.minimum(col * 1.06, 255), col)
        else:
            boucle = noise2(w, h, c.seed * 5 + 3, 1.6)
            shade = shade - (boucle > 0.6) * 0.12
        if mat == 'fur_torn':
            # franges : bas en dents de scie irregulieres
            dents = noise2(w, 1, c.seed + 41, 1.1)[0] * 0.55 + ((np.arange(w) % 3) == 1) * 0.15
            tear = (h - 1 - yy) < (dents[None, :] * h)
            alpha = np.where(tear, 0, 255)
        if mat == 'fur_blue':
            col = col * (1 + (n1[..., None] - 0.5) * 0.25)
    elif mat in ('skin', 'skin_dark'):
        pores = n2 > 0.86
        col = col * (1 - pores[..., None] * 0.12)
        rides = (np.sin(yy * 1.6 + n1 * 4) > 0.82)
        col = col * (1 - rides[..., None] * 0.14)
        shade = shade - (edge == 0) * 0.12
    elif mat in ('ice', 'ice_dark'):
        # glace : reflets clairs en diagonale, fissures blanches, coeur plus profond
        reflet = ((xx - yy) % 7 == 0) | ((xx - yy) % 7 == 1) & (n1 > 0.5)
        col = np.where(reflet[..., None], np.minimum(col + np.array([50, 36, 14.0]), 255), col)
        fis = np.abs(np.sin(xx * 0.7 + yy * 1.3 + n1 * 6)) < 0.07
        col = np.where(fis[..., None], np.array([238, 250, 255.0]), col)
        prof = noise2(w, h, c.seed * 9 + 1, 2.5) > 0.66
        col = np.where(prof[..., None], col * np.array([0.78, 0.86, 0.95]), col)
        shade = 1 + (n1 - 0.5) * 0.1 + (edge == 0) * 0.08
    elif mat == 'tusk':
        g = (yy / max(1, h - 1)) if side else xx / max(1, w - 1)
        col = col * (1.04 - 0.16 * g[..., None])
        anneaux = (yy % 4 == 0) & side
        col = col * (1 - anneaux[..., None] * 0.08)
    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha


texture.paint_face = paint_face
