"""Matieres de la tribu des rats : pelage, peau rose, tissus uses, fer rouille, bois...

Les couleurs du pelage et des vetements changent selon la variante (voir VARIANTES) :
on repeint la meme disposition de texture avec une autre palette.
"""
import numpy as np
import commun  # noqa: F401
import peinture  # noqa: F401  (cuir, rouille, bois, fer noirci...)
import texture
from texture import noise2

# ------------------------------------------------------------------ variantes
FOURRURES = {
    # nom : (pelage, ombre, clair, peau, motif)
    'noir': ((46, 43, 48), (26, 24, 29), (92, 88, 92), (176, 128, 132), 'museau'),
    'gris': ((122, 118, 116), (84, 80, 80), (170, 164, 158), (196, 142, 146), 'raie'),
    'brun': ((116, 80, 52), (78, 52, 34), (168, 132, 96), (190, 136, 128), 'ventre'),
    'blanc': ((222, 216, 206), (180, 172, 162), (242, 238, 230), (222, 160, 168), 'taches'),
}
TISSUS = {
    'vert': (78, 96, 50),
    'rouge': (124, 40, 34),
    'sable': (178, 152, 104),
}
ORDRE_FOURRURES = ['noir', 'gris', 'brun', 'blanc']
ORDRE_TISSUS = ['vert', 'rouge', 'sable']
MOTIF = ['museau']

NOUVEAU = {
    'fur': (122, 118, 116), 'fur_dark': (84, 80, 80), 'fur_light': (170, 164, 158),
    'skin': (196, 142, 146), 'skin_dark': (150, 100, 106), 'nose': (120, 60, 70), 'ear': (196, 142, 146),
    'tail': (176, 130, 132), 'whisker': (40, 36, 38),
    'cloth': (78, 96, 50), 'cloth_dark': (58, 72, 38), 'cloth_torn': (78, 96, 50), 'cloth_patch': (120, 96, 70),
    'bandage': (196, 184, 156), 'rope': (150, 120, 78),
    'blade_rust': (120, 118, 116), 'wood_pole': (104, 72, 44), 'brass': (176, 136, 64),
    'bone_old': (206, 194, 160), 'feather': (40, 36, 40),
    'eye_red': (255, 40, 40), 'crystal': (90, 255, 110), 'rune_green': (120, 255, 120),
    'spark': (255, 190, 80),
}
texture.PAL.update(NOUVEAU)
texture.GLOW.update({'eye_red', 'crystal', 'rune_green', 'spark'})


def variante(fourrure, tissu):
    """Met la palette aux couleurs d'une variante."""
    fur, dark, light, peau, motif = FOURRURES[fourrure]
    P = texture.PAL
    P['fur'], P['fur_dark'], P['fur_light'] = fur, dark, light
    P['skin'] = peau
    P['skin_dark'] = tuple(int(x * 0.78) for x in peau)
    P['ear'] = peau
    P['tail'] = tuple(int(x * 0.92) for x in peau)
    P['nose'] = tuple(int(x * 0.62) for x in peau)
    t = TISSUS[tissu]
    P['cloth'] = P['cloth_torn'] = t
    P['cloth_dark'] = tuple(int(x * 0.72) for x in t)
    # rapiecages : une autre etoffe
    autre = TISSUS[ORDRE_TISSUS[(ORDRE_TISSUS.index(tissu) + 1) % 3]]
    P['cloth_patch'] = tuple(int(x * 0.85) for x in autre)
    MOTIF[0] = motif


_orig = texture.paint_face
FUR = ('fur', 'fur_dark', 'fur_light')
SIDE = ('north', 'south', 'east', 'west')


def _dechire(w, h, seed, part, yy):
    dents = noise2(w, 1, seed + 41, 1.6)[0] * part + ((np.arange(w) % 4) == 1) * 0.12
    return (h - 1 - yy) < (dents[None, :] * h)


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat not in NOUVEAU or mat in texture.GLOW:
        _orig(img, glow, c, f, u, v, w, h)
        if mat == 'crystal':
            r = img[v:v + h, u:u + w, :3].astype(float)
            yy, xx = np.mgrid[0:h, 0:w]
            fac = ((xx + yy) % 5 == 0)
            r[fac] = np.minimum(r[fac] * 1.4 + 40, 255)
            img[v:v + h, u:u + w, :3] = r
            glow[v:v + h, u:u + w, :3] = r
        return
    rng = np.random.RandomState(c.seed * 7 + hash(f) % 1000)
    base = np.array(texture.PAL[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    n1 = noise2(w, h, c.seed * 13 + 1, 4)
    n2 = rng.rand(h, w)
    edge = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.14 + (n2 - 0.5) * 0.06
    side = f in SIDE
    if mat in FUR:
        # motif de la variante, puis poils courts en traits
        mot = MOTIF[0]
        tache = noise2(w, h, c.seed * 3 + 5, 6)
        if mot == 'taches' and mat == 'fur':
            m = tache > 0.68
            col = np.where(m[..., None], np.array(texture.PAL['fur_dark'], float) * 0.75 + 30, col)
        elif mot == 'raie' and mat == 'fur' and f == 'up':
            m = np.abs(xx - w / 2) < max(1, w * 0.18)
            col = np.where(m[..., None], np.array(texture.PAL['fur_dark'], float), col)
        elif mot == 'museau' and mat == 'fur_light':
            col = col * 1.25
        elif mot == 'ventre' and mat == 'fur_light':
            col = col * 1.1 + 8
        ph = rng.rand(w + 1) * 6.28
        if side:
            poil = (np.sin(xx * 1.9 + ph[xx] * 0.7 + yy * 0.9) * 0.5 + 0.5) ** 4
            g = yy / max(1, h - 1)
            shade = shade - poil * 0.16 + (0.05 - g * 0.12)
        else:
            poil = (np.sin(xx * 1.4 + yy * 1.4 + ph[xx] * 0.5) * 0.5 + 0.5) ** 4
            shade = shade - poil * 0.14
        pointe = n2 > 0.96
        col = np.where(pointe[..., None], np.minimum(col * 1.18 + 6, 255), col)
        creux = n2 < 0.03
        col = np.where(creux[..., None], col * 0.7, col)
        # pelage pele, cicatrices
        if w > 3 and h > 3 and w * h > 60 and rng.rand() < 0.15:
            cx, cy = rng.randint(1, w - 1), rng.randint(1, h - 1)
            for k in range(rng.randint(3, 7)):
                x, y = cx + k, cy + (k * rng.randint(0, 2)) // 2
                if 0 <= x < w and 0 <= y < h:
                    col[y, x] = np.array(texture.PAL['skin'], float) * 0.85
        shade = shade - (edge == 0) * 0.06
    elif mat in ('skin', 'skin_dark', 'tail', 'ear', 'nose'):
        rides = np.sin(yy * 2.2 + n1 * 3) > 0.75
        col = col * (1 - rides[..., None] * 0.10)
        tache = noise2(w, h, c.seed * 5 + 1, 3) > 0.72
        col = np.where(tache[..., None], col * 0.86, col)
        if mat == 'tail':
            anneau = (yy % 2 == 0) if side and h > w else (xx % 2 == 0)
            col = col * (1 - anneau[..., None] * 0.12)
        if mat == 'ear':
            # bord de l'oreille en poils, interieur rose veine
            bord = edge <= 0
            col = np.where(bord[..., None], np.array(texture.PAL['fur'], float), col)
            veine = np.abs(xx - w / 2 + np.sin(yy * 0.8)) < 0.5
            col = np.where(veine[..., None] & ~bord[..., None], col * 0.82, col)
            dechir = (yy < 2) & (xx == w - 2) & (c.seed % 3 == 0)
            alpha = np.where(dechir, 0, 255)
        if mat == 'nose':
            shade = shade + (yy == 0) * 0.2
    elif mat == 'whisker':
        shade = 1 + (n2 - 0.5) * 0.1
    elif mat in ('cloth', 'cloth_dark', 'cloth_torn', 'cloth_patch'):
        # trame, taches de boue, trous, ourlets effiloches et rapiecages
        trame = ((xx + (yy % 2)) % 2 == 0)
        shade = shade - trame * 0.05 + np.sin(xx * 0.7 + n1 * 3) * 0.06
        boue = noise2(w, h, c.seed * 7 + 3, 5) > 0.66
        col = np.where(boue[..., None], col * np.array([0.72, 0.66, 0.58]), col)
        bas = yy / max(1, h - 1)
        col = col * (1 - bas[..., None] * 0.18)  # plus sale en bas
        if mat != 'cloth_patch' and w > 8 and h > 8 and rng.rand() < 0.6:
            px, py = rng.randint(1, w - 6), rng.randint(1, h - 6)
            pw, phh = rng.randint(4, 7), rng.randint(4, 7)
            zone = (xx >= px) & (xx < px + pw) & (yy >= py) & (yy < py + phh)
            col = np.where(zone[..., None], np.array(texture.PAL['cloth_patch'], float) * (0.9 + n1[..., None] * 0.2), col)
            point = zone & (((xx == px) | (xx == px + pw - 1) | (yy == py) | (yy == py + phh - 1)) & ((xx + yy) % 2 == 0))
            col = np.where(point[..., None], np.array([60, 50, 40.0]), col)
        if mat == 'cloth_patch':
            point = (edge == 0) & ((xx + yy) % 2 == 0)
            col = np.where(point[..., None], np.array([60, 50, 40.0]), col)
        if mat == 'cloth_torn':
            tear = _dechire(w, h, c.seed, 0.45, yy)
            trous = (noise2(w, h, c.seed * 31, 3) > 0.8) & (yy > h * 0.35)
            alpha = np.where(tear | trous, 0, 255)
            fil = (~tear) & _dechire(w, h, c.seed, 0.45, yy + 1)
            col = np.where(fil[..., None], col * 0.7, col)
        elif w > 4 and h > 4:
            ourlet = edge == 0
            col = np.where(ourlet[..., None], col * 0.8, col)
    elif mat == 'bandage':
        bande = ((yy + xx // 3) % 3 == 0)
        col = col * (1 - bande[..., None] * 0.16)
        sale = noise2(w, h, c.seed * 9, 3) > 0.6
        col = np.where(sale[..., None], col * np.array([0.8, 0.74, 0.62]), col)
        sang = noise2(w, h, c.seed * 17 + 2, 3) > 0.86
        col = np.where(sang[..., None], np.array([110, 36, 30.0]), col)
    elif mat == 'rope':
        tresse = ((xx + yy) % 3 == 0)
        col = col * (1 - tresse[..., None] * 0.25)
    elif mat == 'blade_rust':
        # lame ebrechee : fil clair, rouille en taches, entailles
        fil = (xx == 0) | (xx == w - 1) if not side or w <= h else (yy == 0)
        col = np.where(fil[..., None], np.array([196, 198, 200.0]), col)
        rouille = noise2(w, h, c.seed * 5 + 2, 3) > 0.55
        col = np.where(rouille[..., None], np.array([132, 74, 38.0]) * (0.8 + n1[..., None] * 0.4), col)
        if side:
            entaille = (n2 > 0.93) & (edge == 0)
            alpha = np.where(entaille, 0, 255)
        shade = 1 + (n2 - 0.5) * 0.12
    elif mat == 'wood_pole':
        grain = np.sin((yy if (side and h >= w) else xx) * 0.6 + n1 * 6) > 0.55
        col = col * (1 - grain[..., None] * 0.18)
        noeud = noise2(w, h, c.seed * 3, 2) > 0.85
        col = np.where(noeud[..., None], col * 0.65, col)
        shade = shade - (edge == 0) * 0.08
    elif mat == 'brass':
        col = col * (1 + (n1[..., None] - 0.5) * 0.3)
        vert = noise2(w, h, c.seed * 11, 2.5) > 0.74   # vert-de-gris
        col = np.where(vert[..., None], np.array([92, 140, 110.0]), col)
        shade = shade + (yy == 0) * 0.15 - (edge == 0) * 0.1
    elif mat == 'bone_old':
        shade = shade - (edge == 0) * 0.14
        crasse = noise2(w, h, c.seed * 5 + 9, 3) > 0.66
        col = np.where(crasse[..., None], col * np.array([0.78, 0.74, 0.62]), col)
        fissure = (np.abs(np.sin(xx * 0.9 + yy * 1.7 + n1 * 5)) < 0.06)
        col = np.where(fissure[..., None], col * 0.6, col)
    elif mat == 'feather':
        tige = np.abs(xx - w / 2) < 0.6
        barbe = ((yy + np.abs(xx - w / 2)) % 2 == 0)
        col = col * (1 + barbe[..., None] * 0.15) + tige[..., None] * 40
        tear = _dechire(w, h, c.seed, 0.25, yy)
        alpha = np.where(tear, 0, 255)
    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha


texture.paint_face = paint_face


# ------------------------------------------------------------------ vautour de guerre : plumes selon le pelage de la variante
PLUMES = {'noir': ((52, 44, 42), (30, 26, 26), (120, 108, 96)), 'gris': ((112, 104, 98), (74, 68, 64), (190, 182, 170)),
          'brun': ((104, 72, 46), (66, 44, 28), (196, 170, 130)), 'blanc': ((214, 206, 192), (168, 156, 140), (240, 236, 226))}
texture.PAL.update({'plume': (104, 72, 46), 'plume_dark': (66, 44, 28), 'plume_light': (196, 170, 130), 'plume_torn': (66, 44, 28),
                    'peau_vautour': (196, 96, 86), 'criniere': (196, 170, 130), 'bec': (214, 196, 150), 'bec_dark': (80, 70, 60)})
_variante_rat = variante


def variante(fourrure, tissu):
    _variante_rat(fourrure, tissu)
    p, d, l = PLUMES[fourrure]
    texture.PAL['plume'], texture.PAL['plume_dark'], texture.PAL['plume_light'], texture.PAL['plume_torn'] = p, d, l, d


_paint_rat = texture.paint_face


def paint_vautour(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat not in ('plume', 'plume_dark', 'plume_light', 'plume_torn', 'criniere', 'peau_vautour', 'bec', 'bec_dark'):
        return _paint_rat(img, glow, c, f, u, v, w, h)
    rng = np.random.RandomState(c.seed * 7 + hash(f) % 1000)
    base = np.array(texture.PAL[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    n1 = noise2(w, h, c.seed * 13 + 1, 4)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.12 + (rng.rand(h, w) - 0.5) * 0.05
    if mat.startswith('plume') or mat == 'criniere':
        # rangees de plumes en ecailles, tige claire, pointes sombres
        rang = (yy % 4)
        decal = ((yy // 4) % 2) * 2
        bord = ((xx + decal) % 4 == 0)
        shade = shade - (rang == 3) * 0.16 - bord * 0.08 + (rang == 0) * 0.06
        tige = ((xx + decal) % 4 == 2) & (rang < 2)
        col = np.where(tige[..., None], np.minimum(col * 1.25 + 10, 255), col)
        if mat in ('plume_torn', 'criniere'):
            # remiges : longues plumes aux bouts effiles et dechires
            dents = (np.abs(((xx % 4) - 1.5)) * 0.9 + noise2(w, 1, c.seed + 5, 1.2)[0][None, :] * 2.4)
            alpha = np.where((h - 1 - yy) < dents, 0, 255)
            tige = (xx % 4 == 2)
            col = np.where(tige[..., None], np.minimum(col * 1.3 + 12, 255), col)
            shade = 1 + (n1 - 0.5) * 0.12 - ((xx % 4) == 0) * 0.15 + (yy / max(1, h - 1)) * -0.12
    elif mat == 'peau_vautour':
        verrue = noise2(w, h, c.seed * 3 + 1, 2) > 0.7
        col = np.where(verrue[..., None], col * np.array([1.1, 0.8, 0.8]), col)
        rides = np.sin(yy * 2.0 + n1 * 4) > 0.7
        col = col * (1 - rides[..., None] * 0.12)
    else:
        g = yy / max(1, h - 1)
        col = col * (1.05 - 0.2 * g[..., None])
    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha


texture.paint_face = paint_vautour


# ------------------------------------------------------------------ general et grand vautour : acier propre, balafres, orbite vide
texture.PAL.update({'acier': (128, 132, 142), 'acier_sombre': (78, 82, 92), 'balafre': (176, 104, 104), 'orbite': (60, 28, 32),
                    'corne_gv': (64, 56, 50), 'peau_cou': (214, 180, 120)})
_paint_avant_acier = texture.paint_face


def paint_acier(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat not in ('acier', 'acier_sombre', 'balafre', 'orbite', 'corne_gv', 'peau_cou'):
        return _paint_avant_acier(img, glow, c, f, u, v, w, h)
    rng = np.random.RandomState(c.seed * 7 + hash(f) % 1000)
    base = np.array(texture.PAL[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    n1 = noise2(w, h, c.seed * 13 + 1, 4)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    edge = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    shade = 1.0 + (n1 - 0.5) * 0.08 + (rng.rand(h, w) - 0.5) * 0.04
    if mat in ('acier', 'acier_sombre'):
        # plaque polie : reflet en haut, bord ourle plus clair, rivets, quelques rayures
        g = yy / max(1, h - 1)
        shade = shade + 0.16 - g * 0.28
        bord = edge == 0
        col = np.where(bord[..., None], np.minimum(col * 1.25 + 14, 255), col)
        if w > 5 and h > 5:
            for (rx, ry) in ((1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2)):
                col[ry, rx] = np.array(texture.PAL['gold'], float)
        ray = (np.abs(np.sin(xx * 0.8 - yy * 1.3 + n1 * 3)) < 0.05)
        col = np.where(ray[..., None], col * 0.82, col)
    elif mat == 'balafre':
        # cicatrices : traits roses en diagonale, le reste transparent (pose par-dessus le pelage)
        trait = (np.abs((xx - yy * 0.8) % 6 - 3) < 0.6)
        alpha = np.where(trait, 255, 0)
        point = trait & ((yy % 2) == 0)
        col = np.where(point[..., None], col * 0.75, col)
    elif mat == 'orbite':
        # paupiere cousue
        col = col * (1 - (yy == h // 2)[..., None] * 0.4)
    elif mat == 'corne_gv':
        anneau = (yy % 3 == 0) if h >= w else (xx % 3 == 0)
        col = col * (1.15 - 0.25 * (yy / max(1, h - 1))[..., None]) * (1 - anneau[..., None] * 0.18)
    elif mat == 'peau_cou':
        rides = np.sin(yy * 1.8 + n1 * 4) > 0.65
        col = col * (1 - rides[..., None] * 0.14)
    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha


texture.paint_face = paint_acier
