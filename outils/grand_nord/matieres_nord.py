"""Matieres des betes du Grand Nord (et de l'hippo des sables).

On garde le peintre des kobolds (fourrures f_fur..., k_horn, k_tooth, k_ice...) et on ajoute :
- g_bec : bec jaune (stries, bout plus clair) ; g_gueule : interieur de gueule rouge sang (plis) ;
- g_sang : taches de sang sur blanc ; g_plume : plumes serrees (ecailles en rangs) ;
- g_aile : grandes plumes d'aile (barbes, pointes dechirees) ; g_laine : laine longue et bouclee ;
- g_peau : peau epaisse et ridee (hippo) ; g_sable : sable colle a la peau.
"""
import numpy as np
import nord  # noqa: F401
import texture
import matieres_kobolds as MK
from texture import noise2

SIDE = ('north', 'south', 'east', 'west')
_suivant = texture.paint_face

NOUVEAU = {
    'g_bec': (236, 186, 40), 'g_gueule': (170, 26, 34), 'g_sang': (150, 20, 26), 'g_plume': (40, 40, 48),
    'g_aile': (70, 74, 86), 'g_laine': (236, 232, 222), 'g_peau': (186, 150, 104), 'g_sable': (220, 196, 140),
    'g_or': (246, 170, 40), 'g_turq': (40, 190, 200), 'g_crete': (214, 36, 40), 'g_crete2': (255, 120, 40),
    'g_bleu': (40, 80, 170), 'g_corne': (200, 186, 150), 'g_epine': (60, 70, 96),
}
texture.PAL.update(NOUVEAU)

#  fourrure, dos, ventre, bout, interieur d'oreille, yeux, truffe, griffes, motif, laine/criniere
ROBES = {
    'pingouin': ((34, 36, 44), (22, 22, 28), (238, 238, 232), (20, 20, 24), (170, 26, 34), (240, 40, 40), (236, 186, 40), (40, 30, 30), (16, 16, 20), (238, 238, 232)),
    'pingouin_bebe': ((150, 152, 160), (90, 92, 102), (236, 234, 226), (40, 40, 48), (170, 40, 44), (30, 30, 36), (236, 196, 70), (60, 50, 50), (70, 72, 80), (226, 226, 222)),
    'loup_licorne': ((214, 220, 228), (150, 160, 176), (244, 246, 248), (70, 80, 100), (150, 120, 130), (120, 230, 255), (40, 44, 54), (60, 64, 76), (120, 134, 156), (246, 248, 252)),
    'volf': ((70, 74, 88), (36, 38, 48), (150, 154, 166), (20, 20, 26), (110, 70, 80), (255, 70, 50), (20, 20, 24), (30, 30, 36), (26, 26, 34), (110, 116, 132)),
    'abominotouffe': ((120, 96, 76), (84, 64, 50), (170, 146, 120), (50, 36, 28), (150, 110, 100), (40, 30, 26), (60, 44, 40), (70, 60, 50), (80, 60, 46), (236, 232, 222)),
    'abominotouffe_tondu': ((176, 150, 128), (140, 116, 98), (204, 182, 160), (60, 44, 36), (160, 120, 110), (40, 30, 26), (70, 52, 48), (70, 60, 50), (130, 104, 86), (226, 220, 206)),
    'hippo': ((186, 150, 104), (150, 116, 76), (220, 196, 156), (90, 66, 46), (180, 110, 100), (255, 200, 40), (60, 40, 30), (230, 222, 196), (120, 90, 60), (220, 196, 140)),
}


def variante(robe):
    MK.variante('loup')        # remet les matieres communes (cuir, os, fer...)
    fur, dos, ventre, bout, oreille, yeux, nez, griffe, motif, laine = ROBES[robe]
    P = texture.PAL
    P['f_fur'], P['f_fur_dark'], P['f_fur_light'] = fur, dos, ventre
    P['f_tip'], P['f_ear_in'], P['f_eye'], P['f_nose'], P['f_claw'] = bout, oreille, yeux, nez, griffe
    P['f_mark'] = motif
    P['c_mane'] = P['c_mane_tuft'] = laine
    P['c_ear'] = fur
    P['g_laine'] = laine
    P['g_peau'] = fur if robe == 'hippo' else (186, 150, 104)
    P['g_plume'] = dos
    P['g_aile'] = fur
    P['g_bec'] = nez if robe.startswith('pingouin') else (236, 186, 40)


def _bord(w, h):
    yy, xx = np.mgrid[0:h, 0:w]
    return np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat not in NOUVEAU:
        return _suivant(img, glow, c, f, u, v, w, h)
    P = texture.PAL
    rng = np.random.RandomState((c.seed * 17 + sum(ord(x) for x in f) * 5) % 2**31)
    base = np.array(P[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    n1 = noise2(w, h, c.seed * 13 + 1, 4)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.1
    side = f in SIDE
    e = _bord(w, h)
    if mat == 'g_bec':
        shade = shade + (0.1 - gy * 0.2 if side else 0.05)
        col = np.where(((yy % 3) == 0)[..., None] if side else False, col * 0.9, col)
        col = np.where((e == 0)[..., None], col * 0.82, col)
    elif mat == 'g_gueule':
        plis = (np.sin(xx * 1.6 + n1 * 5) > 0.55)
        col = np.where(plis[..., None], col * 0.7, col)
        tache = noise2(w, h, c.seed * 3 + 1, 2) > 0.7
        col = np.where(tache[..., None], np.array([200, 60, 70.0]), col)
    elif mat == 'g_sang':
        col = np.repeat(np.array(P['f_fur_light'], float)[None, None, :], h, 0).repeat(w, 1)
        t = noise2(w, h, c.seed * 7 + 2, 2.5)
        coule = side & (noise2(w, 1, c.seed * 5, 1.5)[0][xx] > 0.55) & (gy < 0.4 + rng.rand() * 0.5)
        m = (t > 0.62) | coule
        col = np.where(m[..., None], base * (0.8 + 0.4 * t[..., None]), col)
    elif mat in ('g_or', 'g_turq', 'g_bleu', 'g_crete', 'g_crete2'):
        rang = (yy + (xx // 2) % 2) % 3 == 0
        col = np.where(rang[..., None], col * 0.84, col * 1.05)
        if side:
            shade = shade + (0.08 - gy * 0.16)
        if mat in ('g_crete', 'g_crete2') and side and h >= 4:
            barbe = (xx % 2 == 0) & (gy > 0.5)
            col = np.where(barbe[..., None], col * 0.85, col)
    elif mat == 'g_corne':
        stries = (yy % 2 == 0) if side else (xx % 2 == 0)
        col = np.where(stries[..., None], col * 0.84, col)
        col = np.where((e == 0)[..., None], col * 0.9, col)
    elif mat == 'g_epine':
        if side:
            shade = shade + (gy * 0.0 + (1 - gy) * 0.35)
    elif mat == 'g_plume':
        rang = (yy + (xx // 2) % 2) % 3 == 0
        col = np.where(rang[..., None], col * 0.78, col * 1.08)
    elif mat == 'g_aile':
        barbe = (xx % 2 == 0) if side else (yy % 2 == 0)
        col = np.where(barbe[..., None], col * 0.9, col)
        shade = shade + (0.12 - gy * 0.24 if side else 0)
        if side and h >= 4:
            dech = (gy > 0.8) & (noise2(w, 1, c.seed * 3, 1.2)[0][xx] > 0.6)
            alpha = np.where(dech, 0, alpha)
        col = np.where((e == 0)[..., None], col * 0.8, col)
    elif mat == 'g_laine':
        bou = noise2(w, h, c.seed * 9 + 4, 1.6)
        col = col * (0.84 + 0.24 * bou[..., None])
        if side:
            shade = shade + (0.06 - gy * 0.14)
            if h >= 4:
                fr = noise2(w, 1, c.seed * 5 + 1, 1.3)[0][xx]
                alpha = np.where((gy > 0.82) & (fr > 0.5), 0, alpha)
    elif mat == 'g_peau':
        rides = (np.sin(yy * 1.4 + n1 * 4) > 0.7) if side else (np.sin(xx * 1.4 + n1 * 4) > 0.7)
        col = np.where(rides[..., None], col * 0.86, col)
        pores = noise2(w, h, c.seed * 3 + 8, 1.2) > 0.8
        col = np.where(pores[..., None], col * 0.9, col)
        if side:
            shade = shade + (0.06 - gy * 0.16)
    elif mat == 'g_sable':
        g = rng.rand(h, w)
        col = col * (0.88 + 0.2 * g[..., None])
    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col.astype(np.uint8)
    img[v:v + h, u:u + w, 3] = alpha.astype(np.uint8)


texture.paint_face = paint_face
