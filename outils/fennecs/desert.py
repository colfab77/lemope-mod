"""Matieres des nouvelles betes du desert (scarabee de bat, lezard a collerette, ver des sables, char a voile).

Meme principe que les fennecs : pas de grain pixel par pixel, des degrades, des plaques, des ecailles
et des plis lisibles. Chaque bete a 4 palettes (SKINS) : on repeint la meme disposition de texture.
"""
import numpy as np
import commun  # noqa: F401
import texture
import matieres  # noqa: F401  (installe la peinture des fennecs, on se branche par-dessus)
from texture import noise2

MATS = {
    # scarabee : chitine irisee (couleur, reflet, sombre), ventre, pattes, yeux
    'k_shell': (150, 110, 40), 'k_shell_dark': (70, 46, 20), 'k_belly': (60, 44, 30), 'k_leg': (40, 30, 24), 'k_eye': (20, 16, 14),
    'k_horn': (40, 30, 24),
    # lezard : ecailles, dos, ventre, collerette, veines de collerette, yeux, griffes
    'l_scale': (196, 150, 90), 'l_scale_dark': (130, 90, 50), 'l_belly': (226, 206, 160), 'l_frill': (220, 110, 50), 'l_frill_edge': (90, 40, 40),
    'l_eye': (250, 200, 60), 'l_claw': (40, 32, 28), 'l_mouth': (180, 70, 70),
    # ver des sables : peau annelee, plaques dorsales, ventre, gueule, crocs
    'w_skin': (180, 140, 100), 'w_plate': (120, 90, 64), 'w_belly': (214, 186, 150), 'w_mouth': (120, 30, 40), 'w_teeth': (232, 222, 196),
    'w_eye': (255, 170, 40), 'w_sand': (222, 196, 140),
    # char a voile et tentes : toile teinte, toile claire
    'c_sail': (176, 60, 44), 'c_sail_band': (230, 210, 170), 'c_canvas': (214, 196, 160), 'c_lamp': (255, 190, 90), 'c_patch': (150, 120, 84), 'c_rope': (150, 120, 80),
    'p_iron': (70, 64, 66), 'p_blade': (150, 146, 140), 'p_ember': (255, 120, 40), 'p_crane': (220, 210, 190), 'p_flag': (30, 26, 28),
    'p_gem': (60, 200, 110),
    # pavillon du marchand : soie pourpre rayee d'or, tapis a motifs, dorures
    'm_silk': (112, 36, 120), 'm_stripe': (226, 180, 76), 'm_carpet': (150, 34, 40), 'm_trim': (214, 168, 62),
}
GLOWS = {'k_eye', 'l_eye', 'w_eye', 'c_lamp', 'p_ember'}
texture.PAL.update(MATS)
texture.GLOW.update({'w_eye', 'c_lamp'})

# reflet irise de la chitine (couleur de bascule) : rempli par skin()
IRIS = {'k': (90, 160, 60)}
SKINS = {
    'scarabee': {
        'or': {'k_shell': (170, 120, 40), 'k_shell_dark': (80, 50, 20), 'k_belly': (70, 50, 30), 'k_leg': (46, 34, 24), 'iris': (120, 170, 60)},
        'jade': {'k_shell': (40, 130, 90), 'k_shell_dark': (16, 56, 44), 'k_belly': (30, 50, 40), 'k_leg': (24, 34, 30), 'iris': (60, 120, 200)},
        'obsidienne': {'k_shell': (36, 36, 54), 'k_shell_dark': (14, 14, 22), 'k_belly': (34, 30, 36), 'k_leg': (22, 20, 26), 'iris': (90, 70, 190)},
        'carmin': {'k_shell': (150, 30, 30), 'k_shell_dark': (60, 12, 16), 'k_belly': (50, 26, 24), 'k_leg': (34, 22, 22), 'iris': (220, 120, 40)},
    },
    'lezard': {
        'dune': {'l_scale': (204, 160, 100), 'l_scale_dark': (140, 96, 56), 'l_belly': (232, 212, 170), 'l_frill': (226, 120, 50), 'l_frill_edge': (110, 40, 30)},
        'turquoise': {'l_scale': (90, 150, 140), 'l_scale_dark': (44, 84, 86), 'l_belly': (200, 214, 190), 'l_frill': (240, 200, 60), 'l_frill_edge': (40, 70, 120)},
        'cendre': {'l_scale': (120, 116, 112), 'l_scale_dark': (64, 60, 62), 'l_belly': (196, 190, 180), 'l_frill': (200, 40, 50), 'l_frill_edge': (30, 24, 28)},
        'braise': {'l_scale': (70, 50, 44), 'l_scale_dark': (36, 26, 26), 'l_belly': (160, 110, 80), 'l_frill': (255, 120, 30), 'l_frill_edge': (255, 220, 90)},
    },
    'ver': {
        'dune': {'w_skin': (196, 154, 104), 'w_plate': (132, 96, 62), 'w_belly': (226, 200, 160), 'w_mouth': (130, 34, 44), 'w_eye': (255, 170, 40)},
        'os': {'w_skin': (210, 200, 180), 'w_plate': (150, 140, 122), 'w_belly': (232, 226, 210), 'w_mouth': (80, 40, 60), 'w_eye': (120, 230, 255)},
        'braise': {'w_skin': (66, 46, 42), 'w_plate': (34, 24, 24), 'w_belly': (120, 70, 50), 'w_mouth': (255, 110, 30), 'w_eye': (255, 140, 30)},
        'rouille': {'w_skin': (170, 90, 56), 'w_plate': (100, 46, 30), 'w_belly': (220, 170, 130), 'w_mouth': (90, 20, 30), 'w_eye': (200, 255, 120)},
    },
    'char': {
        'garance': {'c_sail': (160, 62, 46), 'c_sail_band': (214, 196, 160), 'c_patch': (132, 112, 78)},
        'indigo': {'c_sail': (58, 64, 104), 'c_sail_band': (196, 170, 104), 'c_patch': (150, 100, 62)},
        'safran': {'c_sail': (196, 146, 60), 'c_sail_band': (112, 46, 34), 'c_patch': (96, 84, 70)},
        'os': {'c_sail': (204, 192, 166), 'c_sail_band': (72, 58, 50), 'c_patch': (140, 70, 50)},
    },
    # voiles de pirates : sombres, sales, crane peint (p_crane prend la teinte de la bande)
    'char_pirate': {
        'noire': {'c_sail': (40, 36, 38), 'c_sail_band': (214, 204, 180), 'c_patch': (110, 40, 36), 'p_crane': (214, 204, 180), 'p_flag': (26, 22, 24)},
        'sang': {'c_sail': (110, 26, 28), 'c_sail_band': (30, 24, 24), 'c_patch': (70, 64, 60), 'p_crane': (226, 214, 190), 'p_flag': (110, 26, 28)},
        'rouille': {'c_sail': (140, 70, 36), 'c_sail_band': (36, 28, 26), 'c_patch': (60, 70, 90), 'p_crane': (30, 24, 24), 'p_flag': (196, 120, 64)},
        'os_sale': {'c_sail': (150, 140, 116), 'c_sail_band': (100, 24, 26), 'c_patch': (60, 50, 44), 'p_crane': (100, 24, 26), 'p_flag': (150, 140, 116)},
    },
}
ETAT = {'iris': (120, 170, 60), 'braise': False}


def skin(bete, nom):
    pal = dict(SKINS[bete][nom])
    ETAT['iris'] = pal.pop('iris', ETAT['iris'])
    ETAT['braise'] = nom == 'braise'
    texture.PAL.update(pal)


_avant = texture.paint_face


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat not in MATS:
        return _avant(img, glow, c, f, u, v, w, h)
    P = texture.PAL
    base = np.array(P[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    gx = xx / max(1, w - 1)
    side = f not in ('up', 'down')
    n1 = noise2(w, h, c.seed * 13 + 1, 5)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    shade = 1.0 + (n1 - 0.5) * 0.10
    alpha = np.full((h, w), 255.0)
    lum = mat in GLOWS and mat != 'k_eye' and mat != 'l_eye'
    if mat in ('k_shell', 'k_shell_dark'):
        # chitine laquee : degrade vers le bas, reflet irise qui glisse, liseré sombre, stries fines
        iris = np.array(ETAT['iris'], float)
        t = np.clip((gy if side else gx) * 0.7 + n1 * 0.5, 0, 1)
        mix = np.clip(np.sin(t * 3.2) * 0.5, 0, 0.5)
        col = col * (1 - mix[..., None]) + iris * mix[..., None]
        if side:
            shade = shade + (0.16 - gy * 0.32)
        else:
            shade = shade + 0.12 - np.abs(gx - 0.5) * 0.3
        reflet = np.clip(1 - np.abs((gy if side else gx) - 0.25) / 0.18, 0, 1) * 0.22
        col = col * (1 - reflet[..., None]) + 255 * reflet[..., None]
        if min(w, h) >= 4:
            e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
            col = np.where((e == 0)[..., None], col * 0.84, col)
        points = noise2(w, h, c.seed * 9 + 4, 1.2) > 0.86
        col = np.where(points[..., None], col * 0.8, col)
    elif mat in ('k_belly', 'k_leg', 'k_horn'):
        anneaux = (yy % 3 == 2) if side else (xx % 3 == 2)
        col = np.where(anneaux[..., None], col * 0.7, col)
        shade = shade + (0.12 - (gy if side else gx) * 0.2)
        if mat == 'k_leg' and side and h >= 4:
            poils = (noise2(w, h, c.seed + 5, 1.5) > 0.8)
            col = np.where(poils[..., None], col * 1.5 + 20, col)
    elif mat in ('l_scale', 'l_scale_dark', 'l_belly'):
        # ecailles en quinconce : bord inferieur sombre, centre bombe
        ox = ((yy // 3) % 2) * 2
        cx = (xx + ox) % 4
        cy = yy % 3
        bombe = (cx >= 1) & (cx <= 2) & (cy == 0)
        bord = (cy == 2) & (cx != 0)
        col = np.where(bombe[..., None], col * 1.05 + 3, col)
        col = np.where(bord[..., None], col * 0.9, col)
        if mat == 'l_scale':
            dos = np.array(P['l_scale_dark'], float)
            taches = noise2(w, h, c.seed * 7 + 2, 4.5) > 0.7
            col = np.where(taches[..., None], dos * (1.0 + 0.1 * bombe[..., None]), col)
            if side:
                ventre = np.array(P['l_belly'], float)
                k = np.clip((gy - 0.65) / 0.35, 0, 1)
                col = col * (1 - k[..., None]) + ventre * k[..., None]
        if mat == 'l_belly':
            bandes = (yy % 2 == 1) if side else (xx % 2 == 1)
            col = np.where(bandes[..., None], col * 0.88, col)
    elif mat in ('l_frill', 'l_frill_edge'):
        bord = np.array(P['l_frill_edge'], float)
        if mat == 'l_frill' and side:
            veines = (xx % 3 == 0)
            col = np.where(veines[..., None], col * 0.72, col)
            k = np.clip((0.3 - gy) / 0.3, 0, 1)
            col = col * (1 - k[..., None]) + bord * k[..., None]
            ocelle = (np.abs(gx - 0.5) < 0.16) & (np.abs(gy - 0.45) < 0.12)
            col = np.where(ocelle[..., None], bord, col)
        if ETAT['braise'] and mat == 'l_frill':
            lum = True
    elif mat == 'l_mouth':
        shade = shade + gy * -0.2
    elif mat in ('w_skin', 'w_belly'):
        anneau = (yy % 4 == 3) if side else (xx % 4 == 3)
        pli = (yy % 4 == 0) if side else (xx % 4 == 0)
        col = np.where(anneau[..., None], col * 0.68, col)
        col = np.where(pli[..., None], col * 1.1 + 4, col)
        if mat == 'w_skin' and side:
            ventre = np.array(P['w_belly'], float)
            k = np.clip((gy - 0.7) / 0.3, 0, 1)
            col = col * (1 - k[..., None]) + ventre * k[..., None]
        cicat = noise2(w, h, c.seed * 5 + 9, 2.2) > 0.8
        col = np.where(cicat[..., None], col * 0.85, col)
        if ETAT['braise'] and w * h > 30:
            fis = matieres._fissures(w, h, np.random.RandomState(c.seed), max(1, w * h // 120))
            em = np.array((255, 120, 30), float)
            col = np.where(fis[..., None], em, col)
            glow[v:v + h, u:u + w, :3] = np.where(fis[..., None], em, glow[v:v + h, u:u + w, :3])
            glow[v:v + h, u:u + w, 3] = np.where(fis, 255, glow[v:v + h, u:u + w, 3])
    elif mat == 'w_plate':
        shade = shade + (0.14 - (gy if side else np.abs(gx - 0.5)) * 0.3)
        if min(w, h) >= 3:
            e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
            col = np.where((e == 0)[..., None], col * 0.8, col)
        bosse = noise2(w, h, c.seed * 11 + 3, 2.0) > 0.74
        col = np.where(bosse[..., None], col * 1.15 + 6, col)
    elif mat == 'w_mouth':
        shade = shade - 0.25 + 0.3 * (1 - gy)
        if ETAT['braise']:
            lum = True
    elif mat == 'w_sand':
        rides = np.sin((xx + yy * 0.6) * 0.9 + n1 * 5) * 0.07
        shade = shade + rides + (0.06 if not side else 0.1 - gy * 0.2)
        grains = noise2(w, h, c.seed * 3 + 1, 1.0) > 0.85
        col = np.where(grains[..., None], col * 0.9, col)
    elif mat == 'w_teeth':
        shade = shade + (0.15 - gy * 0.3)
    elif mat in ('c_sail', 'c_canvas', 'c_patch'):
        # vieille toile : trame grossiere, coutures irregulieres, delavee par le soleil en haut, crasse et
        # taches en bas, accrocs et effilochures (pixels transparents) sur le bord libre
        trame = ((xx + yy) % 2 == 0) * 0.04
        shade = shade + trame + np.sin(xx * 0.7 + n1 * 3) * 0.05
        cout = (yy % 6 == 5) if side else (xx % 6 == 5)
        cout = cout & (noise2(w, h, c.seed * 5 + 2, 2) > 0.25)
        col = np.where(cout[..., None], col * 0.78, col)
        if mat == 'c_sail':
            band = np.array(P['c_sail_band'], float)
            bande = ((gy > 0.70) & (gy < 0.82)) if side else ((gx > 0.70) & (gx < 0.82))
            bande = bande & (noise2(w, h, c.seed * 7 + 3, 3) > 0.3)          # bande ecaillee
            col = np.where(bande[..., None], band * 0.9, col)
            if side and w >= 24 and h >= 24:
                d = np.sqrt((gx - 0.5) ** 2 + ((gy - 0.42) * h / w) ** 2)
                soleil = (((d > 0.12) & (d < 0.17)) | (d < 0.06)) & (noise2(w, h, c.seed * 11, 2) > 0.35)
                col = np.where(soleil[..., None], band * 0.85, col)
        # delave en haut, sale en bas, taches
        if side:
            col = col * (1.0 - 0.18 * gy)[..., None] + np.array([210, 190, 150]) * (0.18 * (1 - gy))[..., None]
        taches = noise2(w, h, c.seed * 17 + 9, 3) > 0.78
        col = np.where(taches[..., None], col * 0.72, col)
        if mat == 'c_patch':
            e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
            col = np.where(((e == 1) & ((xx + yy) % 2 == 0))[..., None], col * 0.55, col)   # points de couture
        elif mat == 'c_sail' and side:
            bord = np.minimum(xx, w - 1 - xx)
            accroc = (bord <= 1) & (noise2(w, h, c.seed * 23 + 5, 1.2) > 0.55)
            trous = noise2(w, h, c.seed * 29 + 7, 1.5) > 0.93
            alpha = np.where(accroc | trous, 0.0, alpha)
    elif mat in ('p_crane', 'p_flag'):
        # crane et os croises peints a la va-vite (ecailles de peinture) ; p_crane : transparent autour (decal sur la voile)
        crane = np.array(P['p_crane'], float)
        def rond(x, y, r):
            return (gx - x) ** 2 + ((gy - y) * h / max(1, w)) ** 2 < r * r
        def trait(x0, y0, x1, y1, e):
            dx, dy = x1 - x0, y1 - y0
            t = np.clip(((gx - x0) * dx + (gy - y0) * dy) / (dx * dx + dy * dy), 0, 1)
            return (gx - x0 - t * dx) ** 2 + (gy - y0 - t * dy) ** 2 < e * e
        motif = rond(0.5, 0.36, 0.26) | ((gx > 0.37) & (gx < 0.63) & (gy > 0.5) & (gy < 0.7))
        motif = motif | trait(0.14, 0.66, 0.86, 0.94, 0.05) | trait(0.86, 0.66, 0.14, 0.94, 0.05)
        trous = rond(0.39, 0.38, 0.08) | rond(0.61, 0.38, 0.08) | ((np.abs(gx - 0.5) < 0.03) & (gy > 0.48) & (gy < 0.54))
        trous = trous | ((gy > 0.6) & (gy < 0.7) & (np.abs(gx - 0.5) < 0.12) & (xx % 2 == 0))
        motif = motif & ~trous & (noise2(w, h, c.seed * 31 + 3, 1.3) > 0.18)
        if side and w >= 12 and h >= 12:
            if mat == 'p_crane':
                col = np.where(motif[..., None], crane, col)
                alpha = np.where(motif, 255.0, 0.0)
            else:
                col = np.where(motif[..., None], crane, col)
                accroc = (np.minimum(xx, w - 1 - xx) <= 0) & (noise2(w, h, c.seed * 23 + 5, 1.2) > 0.5)
                alpha = np.where(accroc, 0.0, alpha)
        elif mat == 'p_crane':
            alpha = np.zeros((h, w))
    elif mat in ('p_iron', 'p_blade'):
        shade = shade + (0.12 - gy * 0.24 if side else 0.05)
        rouille = noise2(w, h, c.seed * 13 + 7, 2) > 0.62
        col = np.where(rouille[..., None], np.array([120, 66, 40], float), col)
        if mat == 'p_blade':
            fil = (np.minimum(yy, h - 1 - yy) == 0) if side else np.zeros((h, w), bool)
            col = np.where(fil[..., None], np.array([220, 220, 214], float), col)
    elif mat in ('m_silk', 'm_stripe'):
        # soie brillante : larges rayures verticales pourpre / or, reflet doux, ourlet dore en bas
        autre = np.array(P['m_stripe' if mat == 'm_silk' else 'm_silk'], float)
        rayure = ((xx // 2) % 2 == 1) if side else ((xx // 2 + yy // 2) % 2 == 1)
        if mat == 'm_silk':
            col = np.where(rayure[..., None], autre * 0.95, col)
        else:
            col = np.where(((xx % 3) == 1)[..., None], autre, col)
        shade = shade + 0.12 * np.sin(gx * 3.1) - (0.1 * gy if side else 0)
        if side and h >= 4:
            col = np.where((yy == h - 1)[..., None], np.array(P['m_trim'], float), col)
    elif mat == 'm_carpet':
        # tapis noue : bordure claire, losanges, franges en bas
        fond = col.copy()
        clair = np.array(P['m_stripe'], float)
        bleu = np.array((40, 60, 120), float)
        e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
        los = (np.abs(xx - (w - 1) / 2) / max(1, w / 2) + np.abs(yy - (h - 1) / 2) / max(1, h / 2))
        col = np.where(((los > 0.42) & (los < 0.56))[..., None], clair, fond)
        col = np.where((los < 0.2)[..., None], bleu, col)
        col = np.where((e == 1)[..., None], clair, col)
        col = np.where((e == 0)[..., None], fond * 0.6, col)
        col = np.where((((xx + yy) % 4 == 0) & (e > 1) & (los > 0.6))[..., None], bleu * 1.2, col)
    elif mat == 'm_trim':
        shade = shade + (0.25 - gy * 0.4 if side else 0.15)
        col = np.where(((xx + yy) % 5 == 0)[..., None], col * 1.2 + 20, col)
    elif mat == 'p_ember':
        lum = True
    elif mat == 'c_lamp':
        lum = True
        col = col * (0.85 + 0.3 * (1 - gy))[..., None]
    if mat in ('k_eye', 'l_eye'):
        shade = shade + 0.25 * (1 - gy)
        if mat == 'l_eye':
            pupille = np.abs(gx - 0.5) < 0.2
            col = np.where(pupille[..., None], col * 0.15, col)
    col = np.clip(col * shade[..., None] if np.ndim(shade) else col * shade, 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum:
        glow[v:v + h, u:u + w, :3] = col
        glow[v:v + h, u:u + w, 3] = 255


texture.paint_face = paint_face
