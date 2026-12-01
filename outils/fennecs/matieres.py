"""Matieres du clan des fennecs et de leurs scorpions.

Peinture « douce » : pas de quadrillage ni de bruit grain par grain (l'aspect laine) ;
le pelage est un degrade dos -> ventre avec de longues meches dans le sens du poil,
les tissus ont des plis et un bas dechire, l'os a des sutures, la braise des fissures qui luisent.
On repeint la meme disposition de texture avec une autre palette pour chaque variante.
"""
import numpy as np
import commun  # noqa: F401
import texture
import peinture  # noqa: F401  (matieres des boss : doit etre importe avant les notres)
from texture import noise2

# ------------------------------------------------------------------ variantes
PELAGES = {
    # nom : (pelage, dos, ventre, oreille interieure, bout de queue)
    'sable': ((214, 178, 128), (170, 124, 78), (240, 228, 204), (214, 140, 130), (46, 34, 30)),
    'cendre': ((150, 140, 132), (98, 90, 86), (210, 204, 196), (196, 156, 150), (30, 26, 28)),
    'rouille': ((196, 118, 70), (132, 70, 42), (236, 210, 176), (220, 150, 130), (40, 26, 22)),
    'nuit': ((96, 76, 64), (56, 44, 40), (186, 168, 146), (170, 120, 112), (226, 214, 196)),
    'albinos': ((234, 226, 214), (206, 196, 182), (250, 246, 240), (238, 168, 170), (196, 184, 172)),
    'braise': ((74, 62, 60), (40, 34, 36), (160, 126, 104), (210, 96, 60), (236, 110, 40)),
}
TISSUS = {
    'indigo': (46, 52, 92),
    'sang': (104, 30, 34),
    'ocre': (170, 120, 60),
}
ORDRE_PELAGES = ['sable', 'cendre', 'rouille', 'nuit', 'albinos', 'braise']
ORDRE_TISSUS = ['indigo', 'sang', 'ocre']

NOUVEAU = {
    # fennec
    'f_fur': (214, 178, 128), 'f_fur_dark': (170, 124, 78), 'f_fur_light': (240, 228, 204),
    'f_ear_in': (222, 150, 140), 'f_ear_front': (222, 170, 150), 'f_ear_bloc': (214, 178, 128), 'f_ear_h': (214, 178, 128), 'f_ear_touffe': (240, 228, 204), 'f_ear_pointe': (46, 34, 30), 'f_ear_back': (214, 178, 128), 'f_tip': (46, 34, 30), 'f_mark': (70, 46, 34), 'f_nose': (24, 20, 22),
    'f_claw': (40, 34, 34), 'f_eye': (255, 176, 50),
    # equipement
    'f_cloth': (46, 52, 92), 'f_cloth_dark': (30, 34, 62), 'f_cloth_torn': (46, 52, 92), 'f_veil': (200, 180, 140),
    'f_wrap': (198, 182, 150), 'f_leather': (92, 60, 38), 'f_strap': (64, 42, 28), 'f_brass': (184, 140, 64),
    'f_bone': (222, 210, 180), 'f_wood': (110, 76, 46), 'f_rope': (164, 134, 90), 'f_iron': (66, 64, 70),
    'f_net': (150, 124, 84), 'f_glass': (140, 220, 230), 'f_ember': (255, 130, 40), 'f_bead': (40, 140, 130),
    'f_feather': (40, 34, 36),
    # scorpions
    's_shell': (226, 216, 190), 's_shell_dark': (160, 146, 118), 's_joint': (96, 82, 66), 's_belly': (196, 184, 156),
    's_sting': (60, 52, 46), 's_dard': (60, 52, 46), 's_eye': (120, 230, 255), 's_ember': (255, 120, 30),
    's_leather': (88, 56, 36), 's_strap': (60, 40, 28), 's_cloth': (104, 30, 34), 's_brass': (184, 140, 64), 's_bone': (222, 210, 180),
    's_wood': (100, 70, 44), 's_iron': (60, 58, 64),
}
texture.PAL.update(NOUVEAU)
texture.GLOW.update({'f_eye', 'f_ember', 'f_glass', 's_eye', 's_ember'})

ETAT = {'pelage': 'sable', 'tissu': 'indigo', 'carapace': 'os'}

CARAPACES = {
    # nom : (carapace, carapace sombre, jointures, ventre, dard, yeux, fissures lumineuses ?)
    'os': ((226, 216, 190), (164, 150, 122), (92, 78, 64), (200, 188, 160), (70, 60, 52), (120, 230, 255), False),
    'braise': ((46, 40, 42), (24, 20, 24), (70, 30, 20), (66, 46, 40), (30, 24, 26), (255, 150, 40), True),
    'sable': ((198, 158, 96), (134, 98, 56), (84, 60, 40), (220, 196, 150), (60, 40, 30), (255, 210, 90), False),
    # nuit : chitine bleu-noir, fissures et dard turquoise
    'nuit': ((40, 46, 70), (20, 22, 38), (36, 56, 76), (58, 64, 88), (20, 22, 30), (90, 255, 230), True, (60, 230, 220)),
}


def variante(pelage, tissu):
    fur, dos, ventre, oreille, bout = PELAGES[pelage]
    P = texture.PAL
    P['f_fur'], P['f_fur_dark'], P['f_fur_light'] = fur, dos, ventre
    P['f_ear_in'], P['f_tip'] = oreille, bout
    P['f_mark'] = tuple(int(x * 0.42) for x in dos)
    t = TISSUS[tissu]
    P['f_cloth'] = P['f_cloth_torn'] = t
    P['f_cloth_dark'] = tuple(int(x * 0.66) for x in t)
    ETAT['pelage'], ETAT['tissu'] = pelage, tissu


def carapace(nom):
    sh, dk, jt, be, st, ey = CARAPACES[nom][:6]
    P = texture.PAL
    P['s_ember'] = CARAPACES[nom][7] if len(CARAPACES[nom]) > 7 else (255, 120, 30)
    P['s_shell'], P['s_shell_dark'], P['s_joint'], P['s_belly'], P['s_sting'], P['s_eye'] = sh, dk, jt, be, st, ey
    P['s_dard'] = st
    ETAT['carapace'] = nom


SIDE = ('north', 'south', 'east', 'west')
_orig = texture.paint_face


def _seed(c, f):
    return (c.seed * 7 + sum(ord(x) for x in f) * 13) % 2**31


def _lisse(w, h, seed, echelle):
    return noise2(w, h, seed, echelle)


def _meches(w, h, rng, vertical=True, dens=0.22):
    """Longues meches dans le sens du poil (1 texel de large) : -1..1, 0 la ou il n'y a rien."""
    out = np.zeros((h, w))
    n = max(1, int(w * h * dens / max(2, (h if vertical else w))))
    for _ in range(n):
        if vertical:
            x = rng.randint(0, w)
            y0 = rng.randint(-2, h)
            L = rng.randint(2, max(3, h // 2 + 2))
            out[max(0, y0):max(0, min(h, y0 + L)), x] = rng.choice((-1, 1)) * (0.6 + rng.rand() * 0.4)
        else:
            y = rng.randint(0, h)
            x0 = rng.randint(-2, w)
            L = rng.randint(2, max(3, w // 2 + 2))
            out[y, max(0, x0):max(0, min(w, x0 + L))] = rng.choice((-1, 1)) * (0.6 + rng.rand() * 0.4)
    return out


def _fissures(w, h, rng, n):
    m = np.zeros((h, w), bool)
    for _ in range(n):
        cx, cy = rng.randint(0, w), rng.randint(0, h)
        for _k in range(rng.randint(3, 9)):
            if 0 <= cx < w and 0 <= cy < h:
                m[cy, cx] = True
            cx += rng.randint(-1, 2)
            cy += rng.choice((1, 1, 0))
    return m


def _flammes(w, h, seed, n, haut=0.55, larg=0.16):
    """Meches en forme de flamme qui montent du bas (fourrure peinte a la Hytale) : masque 0..1."""
    r = np.random.RandomState(seed)
    yy, xx = np.mgrid[0:h, 0:w]
    t = 1 - (yy + 0.5) / h                                   # 0 en bas, 1 en haut
    out = np.zeros((h, w))
    for _ in range(n):
        x0 = r.uniform(0.1, 0.9) * w
        H_ = r.uniform(haut * 0.6, haut) 
        L = r.uniform(larg * 0.7, larg) * w
        pench = r.uniform(-0.25, 0.25) * w
        prof = np.clip(1 - t / H_, 0, 1)                    # 1 en bas -> 0 a la pointe
        cx = x0 + pench * (t / H_)
        d = np.abs(xx + 0.5 - cx) / np.maximum(L * prof ** 0.7, 0.3)
        out = np.maximum(out, np.clip(1 - d, 0, 1) * (prof > 0))
    return out


def _oreille_peinte(mat, f, w, h, seed):
    P = texture.PAL
    fur = np.array(P['f_fur'], float)
    dos = np.array(P['f_fur_dark'], float)
    clair = np.array(P['f_fur_light'], float)
    rose = np.array(P['f_ear_in'], float)
    bout = np.array(P['f_tip'], float)
    yy, xx = np.mgrid[0:h, 0:w]
    t = (yy + 0.5) / h                                       # 0 en haut, 1 en bas
    if mat == 'f_ear_h':
        if f not in ('north', 'south'):
            return np.zeros((h, w, 3)), np.zeros((h, w))
        # feuille pointue, bord legerement bombe, base un peu resserree
        demi = (w / 2) * (np.clip(t, 0, 1) ** 0.62) * (1 - 0.12 * np.clip(t - 0.8, 0, 1) / 0.2)
        dx = np.abs(xx + 0.5 - w / 2)
        bord = np.clip((demi - dx) / np.maximum(demi, 0.5), 0, 1)   # 0 au bord, 1 au milieu
        dedans = dx <= demi
        if f == 'north':
            # devant : fourrure au bord, creux rose-orange au centre qui fonce vers le fond, flammes claires a la base
            inte = np.clip((bord - 0.22) * 2.4, 0, 1) * np.clip((t - 0.1) * 4, 0, 1)
            creux = rose * 0.78 + dos * 0.22
            col = fur[None, None] * (1 - inte[..., None]) + (creux * (0.85 + 0.25 * t[..., None])) * inte[..., None]
            fl = _flammes(w, h, seed, 7, haut=0.5, larg=0.14) * (bord > 0.15)
            col = col * (1 - fl[..., None] * 0.85) + clair * fl[..., None] * 0.85
            liser = np.clip(1 - bord / 0.12, 0, 1)
            col = col * (1 - liser[..., None] * 0.25)
        else:
            # dos : fourrure en degrade, plus sombre vers la pointe, quelques flammes claires
            col = fur[None, None] * (0.8 + 0.25 * t[..., None]) + dos * (1 - t[..., None]) * 0.2
            fl = _flammes(w, h, seed + 3, 5, haut=0.35, larg=0.12)
            col = col * (1 - fl[..., None] * 0.35) + clair * fl[..., None] * 0.35
            col = col * (1 - np.clip(1 - bord / 0.15, 0, 1)[..., None] * 0.18)
        pointe = np.clip((0.2 - t) / 0.14, 0, 1)
        col = col * (1 - pointe[..., None]) + bout * pointe[..., None]
        return col, np.where(dedans, 255, 0)
    if mat == 'f_ear_touffe':
        fl = _flammes(w, h, seed, 9, haut=0.95, larg=0.13)
        col = clair[None, None] * (0.9 + 0.12 * (1 - t[..., None]))
        col = col * (1 - (fl < 0.45)[..., None] * 0.1)
        return col, np.where(fl > 0.18, 255, 0)
    # pointe : une meche sombre effilee
    fl = _flammes(w, h, seed, 3, haut=1.0, larg=0.3)
    fl = fl[::-1]
    col = bout[None, None] * (1 + 0.3 * t[..., None])
    return col, np.where(fl > 0.2, 255, 0)


def paint_face(img, glow, c, f, u, v, w, h):
    mat = c.mat
    if mat not in NOUVEAU:
        return _orig(img, glow, c, f, u, v, w, h)
    rng = np.random.RandomState(_seed(c, f))
    P = texture.PAL
    base = np.array(P[mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    gx = xx / max(1, w - 1)
    n1 = _lisse(w, h, c.seed * 13 + 1, 5)
    col = np.repeat(base[None, None, :], h, 0).repeat(w, 1)
    alpha = np.full((h, w), 255.0)
    shade = 1.0 + (n1 - 0.5) * 0.10
    side = f in SIDE
    lum = False

    if mat in ('f_fur', 'f_fur_dark', 'f_fur_light'):
        # degrade : le haut des flancs prend la couleur du dos, le bas celle du ventre
        dos = np.array(P['f_fur_dark'], float)
        ventre = np.array(P['f_fur_light'], float)
        if mat == 'f_fur' and side and h >= 3:
            t = gy[..., None]
            col = np.where(t < 0.5, dos * (0.5 - t) * 2 * 0.55 + base * (1 - (0.5 - t) * 2 * 0.55),
                           base * (1 - (t - 0.5) * 2 * 0.35) + ventre * (t - 0.5) * 2 * 0.35)
        elif mat == 'f_fur' and f == 'up':
            col = col * 0.55 + dos * 0.45
        elif mat == 'f_fur' and f == 'down':
            col = col * 0.6 + ventre * 0.4
        me = _meches(w, h, rng, vertical=side or f == 'up')
        shade = shade + me * 0.07
        # quelques poils plus clairs aux pointes (bas des faces de cote)
        if side and h >= 4:
            pointe = (yy == h - 1) & (rng.rand(h, w) < 0.4)
            col = np.where(pointe[..., None], np.minimum(col * 1.08 + 8, 255), col)
    elif mat in ('f_ear_h', 'f_ear_touffe', 'f_ear_pointe'):
        col, alpha = _oreille_peinte(mat, f, w, h, c.seed)
        shade = np.ones((h, w))
    elif mat == 'f_ear_bloc':
        fur = np.array(P['f_fur'], float)
        if f == 'north':
            # devant : rose borde de fourrure, pointe sombre, poils blancs a la base
            rose = np.array(P['f_ear_in'], float)
            bordx = np.minimum(xx, w - 1 - xx) / max(1, w / 2)
            inte = np.clip((bordx - 0.25) * 3, 0, 1)[..., None] * np.clip((gy[..., None] - 0.1) * 5, 0, 1)
            col = fur * (1 - inte) + rose * inte
            rng2 = np.random.RandomState(c.seed)
            for _ in range(max(2, w // 3)):
                x0 = rng2.randint(1, max(2, w - 1))
                for k in range(int(h * rng2.uniform(0.2, 0.4))):
                    col[h - 1 - k, x0] = np.array(P['f_fur_light'], float)
        else:
            col = fur * (0.9 + 0.12 * gy[..., None]) if side else fur * 0.95
            shade = shade + _meches(w, h, rng, vertical=True, dens=0.3) * 0.06
        if side:
            tip = np.clip((0.18 - gy) / 0.12, 0, 1)[..., None]
            col = col * (1 - tip) + np.array(P['f_tip'], float) * tip
    elif mat in ('f_ear_front', 'f_ear_back'):
        # triangle a pointe arrondie (texture plus fine : le plan est peint en sur-echantillonnage)
        t = (yy + 0.5) / h                       # 0 en haut (pointe), 1 en bas (base)
        demi = (w / 2) * np.clip(t, 0, 1) ** 0.8
        dx = np.abs(xx + 0.5 - w / 2)
        dedans = dx <= demi + 0.25
        alpha = np.where(dedans, 255, 0)
        fur = np.array(P['f_fur'], float)
        bord = (demi - dx) / np.maximum(demi, 0.5)  # 0 au bord, 1 au milieu
        if mat == 'f_ear_front':
            rose = np.array(P['f_ear_in'], float)
            clair = np.array(P['f_fur_light'], float)
            interieur = np.clip((bord - 0.2) * 2.6, 0, 1)[..., None] * np.clip((t[..., None] - 0.12) * 4, 0, 1)
            col = fur * (1 - interieur) + rose * interieur
            col = col * (1 - 0.18 * np.clip(bord - 0.5, 0, 1)[..., None] * (t[..., None] < 0.7))   # creux d'ombre au centre
            # longs poils blancs qui montent de la base vers le centre (meches, pas de damier)
            rng2 = np.random.RandomState(c.seed)
            for _ in range(max(3, w // 4)):
                x0 = rng2.uniform(w * 0.2, w * 0.8)
                L = rng2.uniform(0.25, 0.45) * h
                pente = (w / 2 - x0) / h * 0.6
                for k in range(int(L)):
                    yk = h - 1 - k
                    xk = int(round(x0 + pente * k))
                    if 0 <= xk < w and dedans[yk, xk]:
                        col[yk, xk] = clair * (0.9 + 0.1 * rng2.rand())
        else:
            me = _meches(w, h, rng, vertical=True, dens=0.3)
            shade = shade + me * 0.06
            col = fur * (0.92 + 0.12 * t[..., None])
        pointe = np.clip((0.2 - t) / 0.12, 0, 1)[..., None]
        col = col * (1 - pointe) + np.array(P['f_tip'], float) * pointe
        liseré = (demi - dx < 0.9) & dedans
        col = np.where(liseré[..., None], col * 0.72, col)
    elif mat == 'f_ear_in':
        # interieur de l'oreille : veines, bord de fourrure
        veine = np.abs(xx - w / 2 + np.sin(yy * 0.6) * 0.8) < 0.6
        col = np.where(veine[..., None], col * 0.86, col)
        bord = (xx == 0) | (xx == w - 1)
        col = np.where(bord[..., None], np.array(P['f_fur_light'], float), col)
        shade = shade + (gy - 0.5) * -0.08 if side else shade
    elif mat == 'f_tip':
        me = _meches(w, h, rng, vertical=side or f == 'up')
        shade = shade + me * 0.12
    elif mat == 'f_mark':
        shade = 1 + (n1 - 0.5) * 0.06
    elif mat == 'f_nose':
        shade = 1 + gy * -0.2 + (n1 - 0.5) * 0.05
        if w >= 2 and h >= 2:
            col[0, :] = col[0, :] * 1.8 + 30
    elif mat == 'f_claw':
        col = col * (1.25 - 0.4 * (gy if side else gx))[..., None]
    elif mat in ('f_cloth', 'f_cloth_dark', 'f_cloth_torn', 'f_veil'):
        # plis verticaux, poussiere de sable vers le bas, ourlet effiloche
        plis = np.sin(xx * 0.9 + n1 * 4) * 0.08
        shade = shade + plis
        if side:
            sable = np.clip((gy - 0.55) * 1.6, 0, 1)
            col = col * (1 - sable[..., None] * 0.35) + np.array([196, 168, 120.0]) * sable[..., None] * 0.35
        if mat in ('f_cloth_torn', 'f_veil') and side and h >= 3:
            dents = noise2(w, 1, c.seed + 41, 1.4)[0] * (0.42 if mat == 'f_cloth_torn' else 0.25)
            alpha = np.where((h - 1 - yy) < dents[None, :] * h, 0, 255)
            trou = (noise2(w, h, c.seed * 9 + 2, 2.2) > 0.82) & (yy > 1)
            alpha = np.where(trou, 0, alpha)
        if mat == 'f_veil':
            # voile : rayures tissees discretes
            r = (yy % 4 == 1)
            col = np.where(r[..., None], np.array(P['f_cloth'], float) * 0.5 + col * 0.5, col)
    elif mat == 'f_wrap':
        bande = (yy % 3 == 0) if side else (xx % 3 == 0)
        col = np.where(bande[..., None], col * 0.84, col)
        tache = noise2(w, h, c.seed * 5 + 3, 3) > 0.74
        col = np.where(tache[..., None], col * 0.78 + np.array([10, 4, 0.0]), col)
    elif mat in ('f_leather', 'f_strap', 's_leather', 's_strap'):
        col = col * (1 + (n1[..., None] - 0.5) * 0.25)
        e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
        if min(w, h) > 4:
            couture = (e == 1) & ((xx + yy) % 2 == 0)
            col = np.where(couture[..., None], np.array([176, 146, 104.0]), col)
        use = noise2(w, h, c.seed * 7 + 5, 2.5) > 0.7
        col = np.where(use[..., None], col * 1.15, col)
    elif mat in ('f_brass', 's_brass'):
        col = col * (1 + (n1[..., None] - 0.5) * 0.3)
        vert = noise2(w, h, c.seed * 3 + 1, 2.5) > 0.76
        col = np.where(vert[..., None], np.array([70, 130, 110.0]), col)       # vert-de-gris
        shade = shade + (gy < 0.2) * 0.12
    elif mat in ('f_bone', 's_bone'):
        grime = noise2(w, h, c.seed * 5 + 9, 4) > 0.7
        col = col * (1 - grime[..., None] * 0.18)
        fis = _fissures(w, h, rng, max(1, (w * h) // 80)) if w > 3 and h > 3 else np.zeros((h, w), bool)
        col = np.where(fis[..., None], col * 0.6, col)
    elif mat in ('f_wood', 's_wood'):
        grain = np.sin((xx if not side else yy) * 0.3 + (yy if not side else xx) * 1.7 + n1 * 5) > 0.7
        col = col * (1 - grain[..., None] * 0.15)
    elif mat in ('f_rope', 'f_net'):
        torsade = ((xx + yy) % 3 == 0)
        col = col * (1 - torsade[..., None] * 0.2)
        if mat == 'f_net' and min(w, h) >= 4:
            maille = (xx % 3 == 0) | (yy % 3 == 0)
            alpha = np.where(maille, 255, 0)
    elif mat in ('f_iron', 's_iron'):
        rouille = noise2(w, h, c.seed * 5 + 2, 2.5) > 0.66
        col = np.where(rouille[..., None], np.array([110, 64, 40.0]), col)
    elif mat == 'f_bead':
        shade = 1 + (n1 - 0.5) * 0.2
    elif mat == 'f_feather':
        ax = (xx == w // 2) if not side else (yy == h // 2)
        col = np.where(ax[..., None], col * 1.8, col)
    elif mat in ('f_eye', 's_eye'):
        lum = True
        if w >= 2 and h >= 2:
            # pupille fendue verticale (renard), reflet en haut
            pup = (np.abs(xx - (w - 1) / 2) < 0.6) & (yy >= h * 0.15)
            col = np.where(pup[..., None], np.array([30, 16, 10.0]), col)
            col[0, 0] = np.minimum(col[0, 0] * 1.3 + 40, 255)
        shade = 1.0 + gy * -0.15 + 0 * shade
    elif mat in ('f_ember', 's_ember'):
        lum = True
        coeur = noise2(w, h, c.seed * 3 + 7, 2)
        col = col * (0.85 + 0.35 * coeur[..., None])
    elif mat == 'f_glass':
        lum = True
        col = col * (0.8 + 0.4 * (1 - gy))[..., None]
    # ------------------------------------------------------------------ scorpions
    elif mat in ('s_shell', 's_shell_dark', 's_belly'):
        bra = CARAPACES[ETAT['carapace']][6]
        # plaques : reflet le long du bord haut, sutures, petites bosses
        if side:
            shade = shade + (0.10 - gy * 0.22)
        else:
            shade = shade + (0.08 - np.abs(gx - 0.5) * 0.2)
        bosse = noise2(w, h, c.seed * 11 + 3, 2.5) > 0.78
        col = np.where(bosse[..., None], col * 1.1 + 6, col)
        if min(w, h) >= 4:
            e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
            col = np.where((e == 0)[..., None], col * 0.78, col)
        if mat == 's_belly':
            plaques = (yy % 4 == 3) if side else (xx % 4 == 3)
            col = np.where(plaques[..., None], col * 0.8, col)
        if ETAT['carapace'] == 'os' and w > 3 and h > 3:
            fis = _fissures(w, h, rng, max(1, (w * h) // 70))
            col = np.where(fis[..., None], col * 0.62, col)
        if bra and w > 2 and h > 2:
            fis = _fissures(w, h, rng, max(1, (w * h) // 110)) if w * h >= 40 and mat != 's_belly' else np.zeros((h, w), bool)
            braise = np.array(P['s_ember'], float)
            col = np.where(fis[..., None], braise, col)
            gl = fis
            glow[v:v + h, u:u + w, :3] = np.where(gl[..., None], braise, glow[v:v + h, u:u + w, :3])
            glow[v:v + h, u:u + w, 3] = np.where(gl, 255, glow[v:v + h, u:u + w, 3])
    elif mat == 's_joint':
        anneaux = (yy % 2 == 0) if side else (xx % 2 == 0)
        col = np.where(anneaux[..., None], col * 0.82, col)
    elif mat in ('s_sting', 's_dard'):
        col = col * (1.3 - 0.5 * (gy if side else gx))[..., None]
        if CARAPACES[ETAT['carapace']][6] and mat == 's_dard':
            pointe = (gy if side else gx) > 0.6
            col = np.where(pointe[..., None], np.array(P['s_ember'], float), col)
            glow[v:v + h, u:u + w, :3] = np.where(pointe[..., None], col, glow[v:v + h, u:u + w, :3])
            glow[v:v + h, u:u + w, 3] = np.where(pointe, 255, glow[v:v + h, u:u + w, 3])
    elif mat == 's_cloth':
        plis = np.sin(xx * 0.9 + n1 * 4) * 0.1
        shade = shade + plis
        if side and h >= 3:
            dents = noise2(w, 1, c.seed + 41, 1.4)[0] * 0.35
            alpha = np.where((h - 1 - yy) < dents[None, :] * h, 0, 255)

    col = np.clip(col * shade[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = alpha
    if lum:
        glow[v:v + h, u:u + w, :3] = col
        glow[v:v + h, u:u + w, 3] = 255


texture.paint_face = paint_face
