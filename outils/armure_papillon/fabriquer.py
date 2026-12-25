"""Armure papillon, refaite de zero : modele Java (ModelRenderer), texture et icones.

Le script decrit les pieces (boites, pivots, rotations), range leurs UV dans un atlas,
peint chaque texel selon sa position 3D, puis ecrit :
- src/main/java/.../item/ArmurepapillonItem.java (classe complete, stats inchangees) ;
- textures/entities/texture_armure_papillon.png (une seule texture pour les 4 pieces) ;
- textures/items/{tete,buste}_armure_papillon.png, armure_papillon_{jambes,bottes}.png.

Usage (depuis la racine) :
    python3 outils/armure_papillon/fabriquer.py            # ecrit dans le mod
    python3 outils/armure_papillon/fabriquer.py --apercu   # planches dans /tmp/armure_papillon
"""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ICI = os.path.dirname(os.path.abspath(__file__))
RACINE = os.path.abspath(os.path.join(ICI, '..', '..'))
ASSETS = os.path.join(RACINE, 'src/main/resources/assets/lemopemodv2')
JAVA = os.path.join(RACINE, 'src/main/java/net/mcreator/lemopemod/item/ArmurepapillonItem.java')
sys.path.insert(0, os.path.join(ICI, '..', 'dragon_royal'))
sys.path.insert(0, os.path.join(ICI, '..', 'armes_armures'))
from peinture import bruit, fbm  # noqa: E402

K = 2           # pixels d'image par unite de modele
TW, TH = 128, 64  # taille declaree dans le modele Java
SANS_TRAIT = set()  # matieres sans contour entre les boites (formes rondes, voir outils/samourai)

# ---------------------------------------------------------------- couleurs
CHITINE = (46, 30, 88)
CHITINE_CLAIR = (92, 66, 168)
IRIS = (44, 150, 186)
OR = (226, 186, 92)
OR_SOMBRE = (150, 108, 46)
CUIR = (58, 38, 70)
GEMME = (96, 236, 228)
AILE_RACINE = (40, 22, 84)
AILE_MILIEU = (60, 110, 220)
AILE_VIF = (96, 206, 246)
AILE_BORD = (16, 12, 28)
BLANC = (236, 240, 255)


# ---------------------------------------------------------------- description du modele
class Piece:
    def __init__(self, nom, pivot, rot=(0, 0, 0), boites=None, enfants=None):
        self.nom, self.pivot, self.rot = nom, pivot, rot
        self.boites = boites or []   # (x, y, z, w, h, d, matiere)
        self.enfants = enfants or []


def miroir(p, nom):
    """Copie gauche d'une piece droite (x inverse, UV partagees en miroir)."""
    q = Piece(nom, (-p.pivot[0], p.pivot[1], p.pivot[2]), (p.rot[0], -p.rot[1], -p.rot[2]))
    q.boites = [('miroir', b) for b in p.boites]
    q.source = p
    q.enfants = [miroir(e, e.nom[:-1] + 'G') for e in p.enfants]
    return q


def modele():
    tete = Piece('armorHead', (0, 0, 0), boites=[
        (-4.5, -8.6, -4.5, 9, 3.2, 9, 'casque'),
        (-4.5, -5.4, 1.4, 9, 4.6, 3.1, 'casque'),
        (-4.6, -5.4, -3.4, 1.4, 4.0, 4.8, 'casque'),
        (3.2, -5.4, -3.4, 1.4, 4.0, 4.8, 'casque'),
        (-4.7, -6.3, -4.75, 9.4, 1.1, 1.2, 'or'),
        (-0.6, -9.4, -4.0, 1.2, 0.8, 8.0, 'crete'),
        (-0.8, -6.8, -5.05, 1.6, 1.6, 0.6, 'gemme'),
        (-4.3, -8.0, -4.9, 2.8, 1.7, 0.5, 'oeil'),
        (1.5, -8.0, -4.9, 2.8, 1.7, 0.5, 'oeil'),
    ])
    antenne = Piece('antenneD', (-1.4, -8.6, -3.2), (0.32, 0, -0.38), boites=[
        (-0.3, -6.0, -0.3, 0.6, 6.0, 0.6, 'antenne'),
        (-0.6, -7.2, -0.6, 1.2, 1.2, 1.2, 'or'),
    ])
    tempe = Piece('tempeD', (-4.6, -6.0, -0.5), (-0.45, -0.25, 0), boites=[
        (0, -5.0, 0, 0, 5.0, 4.5, 'aile_tempe'),
    ])
    tete.enfants = [antenne, miroir(antenne, 'antenneG'), tempe, miroir(tempe, 'tempeG')]

    corps = Piece('armorBody', (0, 0, 0), boites=[
        (-4.6, -0.4, -2.7, 9.2, 7.6, 5.4, 'plastron'),
        (-4.3, 7.2, -2.5, 8.6, 1.3, 5.0, 'segment'),
        (-4.0, 8.5, -2.4, 8.0, 1.2, 4.8, 'segment'),
        (-2.6, 0.8, 2.6, 5.2, 5.0, 0.8, 'dos'),
    ])
    aile_haut = Piece('aileHautD', (-1.0, 2.4, 3.3), (0, 0.42, 0.08), boites=[
        (-13, -9, 0, 13, 12, 0, 'aile_haut'),
    ])
    aile_bas = Piece('aileBasD', (-1.0, 4.9, 3.2), (0, 0.36, -0.12), boites=[
        (-9, -1, 0, 9, 9, 0, 'aile_bas'),
    ])
    corps.enfants = [aile_haut, miroir(aile_haut, 'aileHautG'), aile_bas, miroir(aile_bas, 'aileBasG')]

    bras = Piece('armorRightArm', (-5, 2, 0), boites=[
        (-4.0, -2.9, -2.9, 5.0, 3.2, 5.8, 'epaule'),
        (-4.6, -2.0, -2.5, 1.0, 4.2, 5.0, 'epaule_lame'),
        (-3.5, 5.6, -2.5, 4.9, 3.8, 5.0, 'bracelet'),
        (-3.7, 6.6, -2.7, 0.4, 1.8, 5.4, 'or'),
    ])
    ceinture = Piece('armorBelt', (0, 0, 0), boites=[
        (-4.7, 9.6, -2.8, 9.4, 1.8, 5.6, 'ceinture'),
        (-1.1, 9.3, -3.35, 2.2, 2.4, 0.6, 'gemme'),
        (-4.3, 11.4, -2.95, 3.4, 2.4, 0.5, 'tassette'),
        (0.9, 11.4, -2.95, 3.4, 2.4, 0.5, 'tassette'),
    ])
    jambe = Piece('armorRightLeg', (-1.9, 12, 0), boites=[
        (-2.45, -0.2, -2.45, 4.9, 5.6, 4.9, 'cuissard'),
        (-1.6, 4.5, -2.95, 3.2, 2.4, 0.7, 'genou'),
        (-2.35, 6.2, -2.35, 4.7, 2.2, 4.7, 'jambiere'),
    ])
    hanche = Piece('hancheD', (-2.45, 0.6, -1.4), (0, 0, 0.12), boites=[
        (0, 0, 0, 0, 4.2, 3.8, 'aile_hanche'),
    ])
    jambe.enfants = [hanche]
    botte = Piece('armorRightBoot', (-1.9, 12, 0), boites=[
        (-2.55, 8.0, -2.55, 5.1, 4.1, 5.1, 'botte'),
        (-2.75, 7.6, -2.75, 5.5, 1.0, 5.5, 'or'),
        (-2.3, 10.2, -3.45, 4.6, 1.9, 0.9, 'botte'),
    ])
    cheville = Piece('chevilleD', (-2.75, 8.8, 0.6), (0.55, -0.35, 0), boites=[
        (0, -3.6, 0, 0, 3.6, 3.4, 'aile_cheville'),
    ])
    botte.enfants = [cheville]
    return {'tete': [tete], 'corps': [corps, bras, miroir(bras, 'armorLeftArm')],
            'ceinture': [ceinture], 'jambes': [jambe, miroir(jambe, 'armorLeftLeg')],
            'bottes': [botte, miroir(botte, 'armorLeftBoot')]}


# ---------------------------------------------------------------- geometrie (boites a la Minecraft)
def rx(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])


def ry(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])


def rz(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


def faces_boite(x1, y1, z1, w, h, d, u, v, mirror):
    """Comme ModelRenderer.ModelBox : 6 faces (sommets, rectangle UV en unites, normale)."""
    x2, y2, z2 = x1 + w, y1 + h, z1 + d
    if mirror:
        x1, x2 = x2, x1
    f4 = u; f5 = f4 + d; f6 = f5 + w; f7 = f6 + w; f8 = f6 + d; f9 = f8 + w
    f10 = v; f11 = f10 + d; f12 = f11 + h
    V = {0: (x1, y1, z1), 1: (x2, y1, z1), 2: (x2, y2, z1), 3: (x1, y2, z1),
         4: (x1, y1, z2), 5: (x2, y1, z2), 6: (x2, y2, z2), 7: (x1, y2, z2)}
    faces = [((5, 1, 2, 6), (f8, f6, f11, f12)), ((0, 4, 7, 3), (f5, f4, f11, f12)),
             ((5, 4, 0, 1), (f6, f5, f10, f11)), ((2, 3, 7, 6), (f7, f6, f11, f10)),
             ((1, 0, 3, 2), (f6, f5, f11, f12)), ((4, 5, 6, 7), (f9, f8, f11, f12))]
    out = []
    for idx, (ua, ub, va, vb) in faces:
        out.append(([V[k] for k in idx], (ua, ub, va, vb)))
    return out


def ranger(pieces):
    """Attribue un decalage de texture (u, v) entier a chaque boite non miroir."""
    boites = []
    for p in pieces:
        for b in p.boites:
            if b[0] != 'miroir':
                boites.append(b)
    taille = {}
    for b in boites:
        x, y, z, w, h, d, m = b
        taille[id(b)] = (int(math.ceil(2 * (d + w) - 1e-6)) + 1, int(math.ceil(d + h - 1e-6)) + 1)
    ordre = sorted(boites, key=lambda b: -taille[id(b)][1])
    pos, x0, y0, rang = {}, 0, 0, 0
    for b in ordre:
        w, h = taille[id(b)]
        if x0 + w > TW:
            x0, y0, rang = 0, y0 + rang, 0
        pos[id(b)] = (x0, y0)
        x0 += w
        rang = max(rang, h)
    assert y0 + rang <= TH, 'atlas trop petit (%d)' % (y0 + rang)
    return pos


def toutes(arbre):
    out = []
    for p in arbre:
        out.append(p)
        out += toutes(p.enfants)
    return out


# ---------------------------------------------------------------- formes des ailes
def polygone(pts, res=8, marge=1):
    """Masque et distance au bord (en unites) d'un polygone (a, b)."""
    P = np.array(pts, float)
    lo = P.min(0) - marge
    hi = P.max(0) + marge
    W, H = ((hi - lo) * res).astype(int) + 1
    img = Image.new('L', (W, H), 0)
    ImageDraw.Draw(img).polygon([tuple((p - lo) * res) for p in P], fill=255)
    dist = np.zeros((H, W))
    cur = img
    for k in range(1, 60):
        a = np.array(cur) > 0
        if not a.any():
            break
        dist[a] = k
        cur = cur.filter(ImageFilter.MinFilter(3))

    def f(a, b):
        i = np.clip(((a - lo[0]) * res).astype(int), 0, W - 1)
        j = np.clip(((b - lo[1]) * res).astype(int), 0, H - 1)
        return dist[j, i] / res
    return f


def courbe(pts, n=10):
    """Lisse une ligne brisee fermee (Chaikin)."""
    P = np.array(pts, float)
    for _ in range(3):
        Q = []
        for i in range(len(P)):
            a, b = P[i], P[(i + 1) % len(P)]
            Q += [a * 0.75 + b * 0.25, a * 0.25 + b * 0.75]
        P = np.array(Q)
    return P


# a = distance vers l'exterieur, b = hauteur (vers le haut)
AILE_HAUT = polygone(courbe([(0, -1.6), (0, 2.6), (3, 6.4), (7.5, 8.8), (11.6, 9.0), (12.9, 7.6),
                             (12.4, 4.0), (10.0, 0.6), (6.0, -2.2), (1.6, -2.6)]))
AILE_BAS = polygone(courbe([(0, -0.6), (5.0, -0.8), (8.6, 0.6), (8.8, 3.6), (7.2, 6.4), (5.2, 7.2),
                            (4.4, 8.9), (3.4, 7.4), (1.2, 5.0)]))
AILE_PETITE = polygone(courbe([(0, 0), (1.2, 4.9), (3.4, 4.0), (4.4, 1.6), (2.6, 0.2)]))


# ---------------------------------------------------------------- peinture
def melange(a, b, m):
    m = np.clip(np.asarray(m, float), 0, 1)
    if m.ndim == 1:
        m = m[:, None]
    return np.asarray(a, float) * (1 - m) + np.asarray(b, float) * m


def chitine(P, n, graine=0):
    """Carapace violette aux reflets bleu-vert (fausse irisation selon la position et la normale)."""
    f = fbm(P, 0.35, graine)
    irise = 0.5 + 0.5 * np.sin((P[:, 0] * 0.55 + P[:, 1] * 0.35 + P[:, 2] * 0.45) * 1.3 + n[:, 1] * 1.5 + f * 3)
    base = melange(CHITINE, CHITINE_CLAIR, 0.15 + 0.5 * f)
    base = melange(base, IRIS, 0.42 * irise ** 2)
    return base * (0.94 + 0.1 * bruit(P, 3.0, graine + 2))[:, None]


def or_(P, graine=0):
    base = melange(OR_SOMBRE, OR, 0.45 + 0.6 * fbm(P, 1.4, graine + 40))
    base[bruit(P, 5, graine + 41) > 0.86] = (255, 238, 170)
    return base


def papillon_2d(u, v):
    """Silhouette de papillon (embleme), centre (0, 0), v vers le haut, ~3 de large."""
    m = np.zeros(u.shape, bool)
    for s in (-1, 1):
        m |= ((u - s * 0.8) / 0.78) ** 2 + ((v - 0.35) / 0.62) ** 2 < 1
        m |= ((u - s * 0.55) / 0.5) ** 2 + ((v + 0.62) / 0.45) ** 2 < 1
    corps = (np.abs(u) < 0.16) & (np.abs(v) < 1.0)
    return m, corps


def aile(a, b, forme, oeil=None, graine=0):
    """Couleur et alpha d'une aile (a vers l'exterieur, b vers le haut)."""
    d = forme(a, b)
    rgba = np.zeros((len(a), 4))
    r = np.hypot(a, b * 0.9)
    base = melange(AILE_RACINE, AILE_MILIEU, np.clip(r / 6.0, 0, 1))
    base = melange(base, AILE_VIF, np.clip((r - 4) / 5.0, 0, 1) * 0.8)
    base *= (0.92 + 0.12 * fbm(np.stack([a, b, np.zeros_like(a)], 1), 0.9, graine))[:, None]
    # nervures rayonnantes depuis la racine
    ang = np.arctan2(b + 1.0, a + 0.8)
    ner = np.abs(((ang * 7.5 / math.pi) % 1) - 0.5) < 0.07
    ner &= r > 1.5
    base[ner] = base[ner] * 0.45 + np.array(AILE_BORD) * 0.55
    # bordure noire avec points blancs
    bord = d < 1.25
    base[bord] = np.array(AILE_BORD)
    t = np.arctan2(b - 2, a - 4) * 6
    pts = bord & (d > 0.45) & (d < 0.95) & (np.abs((t % 1) - 0.5) < 0.18)
    base[pts] = np.array(BLANC)
    # bord interieur un peu plus clair (eclat)
    eclat = (d >= 1.25) & (d < 1.75)
    base[eclat] = base[eclat] * 0.7 + np.array(AILE_VIF) * 0.3 + 18
    if oeil is not None:
        oa, ob, orr = oeil
        e = np.hypot(a - oa, b - ob) / orr
        base[(e < 1.0) & ~bord] = np.array(OR)
        base[e < 0.72] = np.array((20, 12, 30))
        base[e < 0.46] = np.array(AILE_VIF)
        base[(e < 0.2)] = np.array(BLANC)
    rgba[:, :3] = base
    rgba[:, 3] = np.where(d > 0, 255, 0)
    return rgba


def peindre_point(mat, P, n, Pg):
    """P : coordonnees locales de la piece (Y vers le bas), Pg : coordonnees du corps (pour la continuite)."""
    N = len(P)
    Q = Pg * np.array([1, -1, 1])  # Y vers le haut pour le bruit
    if mat in ('casque', 'plastron', 'segment', 'epaule', 'epaule_lame', 'cuissard', 'jambiere', 'botte',
               'bracelet', 'genou', 'dos', 'crete', 'tassette'):
        base = chitine(Q, n)
        if mat == 'casque':
            # yeux composes (deux grandes facettes devant) et filet d'or en bas du casque
            pass
        if mat == 'plastron':
            front = n[:, 2] < -0.5
            u, v = Pg[:, 0] / 2.3, -(Pg[:, 1] - 3.4) / 2.3
            m, c = papillon_2d(u, v)
            cont = m & ~papillon_2d(u * 1.22, v * 1.22)[0]
            base[front & m] = base[front & m] * 0.35 + np.array(AILE_VIF) * 0.65
            base[front & (cont | c)] = or_(Q[front & (cont | c)])
            # bord d'or du col
            col = Pg[:, 1] < 0.4
            base[col] = or_(Q[col])
        if mat == 'segment':
            base = base * 0.85
            bas = (Pg[:, 1] % 1.3) > 1.0
            base[bas] = base[bas] * 0.75
        if mat in ('epaule', 'epaule_lame', 'cuissard', 'botte'):
            # ecailles en rangees (comme les ecailles d'aile)
            yy = Pg[:, 1] * 1.4
            xx = (Pg[:, 0] + Pg[:, 2]) * 1.1 + (np.floor(yy) % 2) * 0.5
            fy, fx = yy % 1, (xx % 1) - 0.5
            arc = fy > 0.75 - 0.9 * fx ** 2
            base[arc] = base[arc] * 0.62
            if mat == 'epaule_lame':
                base[np.abs(Pg[:, 1] - Pg[:, 1].max() + 0.25) < 0.25] = or_(Q[np.abs(Pg[:, 1] - Pg[:, 1].max() + 0.25) < 0.25])
        if mat == 'crete':
            base = or_(Q)
        if mat == 'genou':
            base = or_(Q)
            c = np.hypot(P[:, 0] - P[:, 0].mean(), P[:, 1] - P[:, 1].mean()) < 0.6
            base[c] = base[c] * 0.3 + np.array(IRIS) * 0.7
        if mat == 'tassette':
            base[(P[:, 1] > P[:, 1].max() - 0.45)] = or_(Q[(P[:, 1] > P[:, 1].max() - 0.45)])
        rgba = np.concatenate([base, np.full((N, 1), 255.0)], 1)
    elif mat == 'oeil':
        # oeil compose : facettes sombres aux reflets bleus
        uu, vv = Pg[:, 0] * 2.2, Pg[:, 1] * 2.2
        fac = ((np.floor(uu) + np.floor(vv)) % 2) == 0
        base = melange((30, 16, 60), (80, 190, 230), 0.25 + 0.35 * fac + 0.3 * bruit(Q, 2, 3))
        rgba = np.concatenate([base, np.full((N, 1), 255.0)], 1)
    elif mat == 'or':
        rgba = np.concatenate([or_(Q), np.full((N, 1), 255.0)], 1)
    elif mat == 'gemme':
        g = melange((30, 140, 160), GEMME, 0.4 + 0.6 * bruit(Q, 3.0, 5))
        g[bruit(Q, 6, 9) > 0.8] = (230, 255, 255)
        rgba = np.concatenate([g, np.full((N, 1), 255.0)], 1)
    elif mat == 'antenne':
        base = melange((24, 16, 40), (70, 50, 120), 0.5 + 0.5 * np.sin(P[:, 1] * 4))
        rgba = np.concatenate([base, np.full((N, 1), 255.0)], 1)
    elif mat == 'ceinture':
        base = melange(CUIR, (90, 62, 100), fbm(Q * np.array([0.2, 1, 0.2]), 1.6, 3))
        bord = (np.abs(Pg[:, 1] - 9.75) < 0.25) | (np.abs(Pg[:, 1] - 11.25) < 0.25)
        base[bord] = or_(Q[bord])
        rgba = np.concatenate([base, np.full((N, 1), 255.0)], 1)
    elif mat == 'aile_haut':
        rgba = aile(-P[:, 0], -P[:, 1], AILE_HAUT, oeil=(9.2, 5.8, 1.15), graine=1)
    elif mat == 'aile_bas':
        # l'aile basse pend vers le bas : b = +y local
        rgba = aile(-P[:, 0], P[:, 1], AILE_BAS, oeil=(5.2, 3.0, 1.7), graine=2)
    elif mat in ('aile_tempe', 'aile_cheville', 'aile_hanche'):
        a, b = P[:, 2], -P[:, 1]
        if mat == 'aile_hanche':
            a, b = P[:, 2] * 1.15, 4.2 - P[:, 1]
        if mat == 'aile_cheville':
            a, b = P[:, 2] * 1.3, -P[:, 1] * 1.35
        rgba = aile(a, b, AILE_PETITE, graine=3)
    else:
        raise ValueError(mat)
    return rgba


def matrice(p, parent=None):
    M = parent[0] if parent else np.eye(3)
    T = parent[1] if parent else np.zeros(3)
    T2 = T + M @ np.array(p.pivot, float)
    M2 = M @ rz(p.rot[2]) @ ry(p.rot[1]) @ rx(p.rot[0])
    return M2, T2


def peindre(pieces_racines, pos):
    img = np.zeros((TH * K, TW * K, 4), np.uint8)

    def visite(p, parent):
        M, T = matrice(p, parent)
        if not hasattr(p, 'source'):
            for b in p.boites:
                x, y, z, w, h, d, mat = b
                u, v = pos[id(b)]
                for verts, (ua, ub, va, vb) in faces_boite(x, y, z, w, h, d, u, v, False):
                    x0, x1 = sorted((ua * K, ub * K))
                    y0, y1 = sorted((va * K, vb * K))
                    ix0, ix1, iy0, iy1 = int(math.floor(x0 + 1e-6)), int(math.ceil(x1 - 1e-6)), \
                        int(math.floor(y0 + 1e-6)), int(math.ceil(y1 - 1e-6))
                    if ix1 <= ix0 or iy1 <= iy0:
                        continue
                    jj, ii = np.mgrid[iy0:iy1, ix0:ix1]
                    s = np.clip((ii + 0.5 - ua * K) / ((ub - ua) * K), 0, 1).ravel()
                    t = np.clip((jj + 0.5 - va * K) / ((vb - va) * K), 0, 1).ravel()
                    V = np.array(verts, float)
                    Pl = V[0] + s[:, None] * (V[1] - V[0]) + t[:, None] * (V[3] - V[0])
                    nrm = np.cross(V[1] - V[0], V[3] - V[0])
                    nn = np.linalg.norm(nrm)
                    nrm = nrm / nn if nn > 1e-9 else np.array([0, 0, -1.0])
                    if np.dot(nrm, V.mean(0) - np.array([x + w / 2, y + h / 2, z + d / 2])) < 0:
                        nrm = -nrm
                    Pg = (M @ Pl.T).T + T
                    ng = np.repeat((M @ nrm)[None], len(Pl), 0) * np.array([1, -1, 1])
                    rgba = peindre_point(mat, Pl, ng, Pg)
                    # contour leger des faces des pieces pleines
                    if rgba[:, 3].min() > 0 and mat not in SANS_TRAIT:
                        lw, lh = abs(ub - ua), abs(vb - va)
                        bord = np.minimum(np.minimum(s, 1 - s) * lw, np.minimum(t, 1 - t) * lh) < 0.5 / K + 1e-6
                        rgba[bord, :3] *= 0.82
                    img[iy0:iy1, ix0:ix1] = np.clip(rgba, 0, 255).reshape(iy1 - iy0, ix1 - ix0, 4).astype(np.uint8)
        for e in p.enfants:
            visite(e, (M, T))

    for p in pieces_racines:
        visite(p, None)
    return img


# ---------------------------------------------------------------- apercu (meme moteur que les autres planches)
STANDARD = {'armorHead': (0, 0, 0), 'armorBody': (0, 0, 0), 'armorBelt': (0, 0, 0),
            'armorRightArm': (-5, 2, 0), 'armorLeftArm': (5, 2, 0),
            'armorRightLeg': (-1.9, 12, 0), 'armorLeftLeg': (1.9, 12, 0),
            'armorRightBoot': (-1.9, 12, 0), 'armorLeftBoot': (1.9, 12, 0)}


def quads(pieces_racines, pos, tid=0, battement=0.0):
    out = []

    def visite(p, parent, racine):
        rot = p.rot
        if p.nom.startswith('aile'):
            sgn = 1 if p.nom.endswith('D') else -1
            rot = (rot[0], rot[1] + sgn * battement, rot[2])
        q = Piece(p.nom, STANDARD.get(p.nom, p.pivot) if racine else p.pivot, rot)
        M, T = matrice(q, parent)
        src = p.source if hasattr(p, 'source') else p
        mir = hasattr(p, 'source')
        for b0 in (b[1] if isinstance(b[0], str) and b[0] == 'miroir' else b for b in p.boites):
            x, y, z, w, h, d, mat = b0
            u, v = pos[id(b0)]
            if mir:
                x = -(x + w)
            for verts, (ua, ub, va, vb) in faces_boite(x, y, z, w, h, d, u, v, mir):
                W = [T + M @ np.array(vv, float) for vv in verts]
                uv = [(ua * K, va * K), (ub * K, va * K), (ub * K, vb * K), (ua * K, vb * K)]
                out.append(([(-c[0], 24 - c[1], c[2]) for c in W], uv, tid))
        for e in p.enfants:
            visite(e, (M, T), False)

    for p in pieces_racines:
        visite(p, None, True)
    return out


# ---------------------------------------------------------------- Java
def f(x):
    s = ('%.4f' % x).rstrip('0').rstrip('.')
    if '.' not in s:
        s += '.0'
    return s + 'F'


def java_modele(arbre, pos):
    champs, corps = [], []

    def visite(p, parent):
        champs.append('\t\tprivate final ModelRenderer %s;' % p.nom)
        corps.append('\t\t\t%s = new ModelRenderer(this);' % p.nom)
        corps.append('\t\t\t%s.setRotationPoint(%s, %s, %s);' % (p.nom, f(p.pivot[0]), f(p.pivot[1]), f(p.pivot[2])))
        if parent:
            corps.append('\t\t\t%s.addChild(%s);' % (parent.nom, p.nom))
        if any(abs(a) > 1e-9 for a in p.rot):
            corps.append('\t\t\tsetRotationAngle(%s, %s, %s, %s);' % (p.nom, f(p.rot[0]), f(p.rot[1]), f(p.rot[2])))
        for b in p.boites:
            mir = isinstance(b[0], str) and b[0] == 'miroir'
            b0 = b[1] if mir else b
            x, y, z, w, h, d, mat = b0
            u, v = pos[id(b0)]
            if mir:
                x = -(x + w)
            corps.append('\t\t\t%s.setTextureOffset(%d, %d).addBox(%s, %s, %s, %s, %s, %s, 0.0F, %s);' % (
                p.nom, u, v, f(x), f(y), f(z), f(w), f(h), f(d), 'true' if mir else 'false'))
        for e in p.enfants:
            visite(e, p)

    for p in arbre:
        visite(p, None)
    return champs, corps


MODELE_JAVA = '''
	/**
	 * Modele de l'armure papillon (genere par outils/armure_papillon/fabriquer.py : ne pas retoucher a la main).
	 */
	public static class ModeleArmurePapillon extends EntityModel<Entity> {
%(champs)s
		final ModelRenderer vide;

		public ModeleArmurePapillon() {
			textureWidth = %(tw)d;
			textureHeight = %(th)d;
%(corps)s
			vide = new ModelRenderer(this);
		}

		/** Les ailes respirent doucement au repos et battent vite en vol. */
		void animer(LivingEntity entity) {
			float t = (System.currentTimeMillis() %% 1000000L) / 1000.0F + entity.getEntityId() * 0.37F;
			boolean vole = entity instanceof PlayerEntity && ((PlayerEntity) entity).abilities.isFlying;
			boolean enLAir = !entity.isOnGround();
			float amplitude = vole ? 0.55F : (enLAir ? 0.32F : 0.07F);
			float vitesse = vole ? 11.0F : (enLAir ? 7.0F : 1.8F);
			float a = MathHelper.sin(t * vitesse) * amplitude;
			float b = MathHelper.sin(t * vitesse - 0.5F) * amplitude * 0.85F;
			aileHautD.rotateAngleY = %(hy)s + a;
			aileHautG.rotateAngleY = -%(hy)s - a;
			aileBasD.rotateAngleY = %(by)s + b;
			aileBasG.rotateAngleY = -%(by)s - b;
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green,
				float blue, float alpha) {
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
		}
	}
'''


def ecrire_java(arbre_complet, pos, hy, by):
    champs, corps = java_modele(arbre_complet, pos)
    modele_txt = MODELE_JAVA % {'champs': '\n'.join(champs), 'corps': '\n'.join(corps), 'tw': TW, 'th': TH,
                                'hy': f(hy), 'by': f(by)}
    src = open(os.path.join(ICI, 'ArmurepapillonItem.java.modele')).read()
    src = src.replace('\t// MODELE\n', modele_txt)
    with open(JAVA, 'w') as fo:
        fo.write(src)


# ---------------------------------------------------------------- icones 16x16
PAL = {
    '.': None, 'k': (18, 12, 30), 'c': CHITINE, 'C': CHITINE_CLAIR, 'i': IRIS, 'o': OR, 'O': OR_SOMBRE,
    'g': GEMME, 'b': AILE_MILIEU, 'B': AILE_VIF, 'r': AILE_RACINE, 'w': BLANC, 'l': CUIR,
}
ICONES = {
    'tete_armure_papillon': [
        '................',
        '...k........k...',
        '...ok......ko...',
        '....k......k....',
        '.....k....k.....',
        '....kkkookkkk...',
        '...kCCCooCCCck..',
        '..kCCiCCCCiCcck.',
        '.BkCiCCCCCCiCckB',
        'BbkooooggoooookB',
        'bbkcCck..kcCcckb',
        '.bkcCk....kcCck.',
        '..kcck....kcck..',
        '..kcck....kcck..',
        '...kk......kk...',
        '................',
    ],
    'buste_armure_papillon': [
        '................',
        'kk...........kk.',
        'kBkkk.....kkkBk.',
        'kBbbCkkkkkCbbBk.',
        'kbbCCooooooCCbbk',
        '.kkCiCCooCCiCkk.',
        '..kCCiCooCiCCk..',
        '..kcCoiCCioCck..',
        '..kcCoiooioCck..',
        '..kccCoggoCcck..',
        '..kccCCooCCcck..',
        '..kkcCCCCCCckk..',
        '...kcccccccck...',
        '...kkcccccckk...',
        '....kkkkkkkk....',
        '................',
    ],
    'armure_papillon_jambes': [
        '................',
        '...kkkkkkkkkk...',
        '..kooooggoooook.',
        '..kllllllllllk..',
        '..kCCiCkkCiCCk..',
        '.BkCiCCkkCCiCkB.',
        'BbkcCCCkkCCCckbB',
        '.bkcCCCkkCCCck b',
        '..kgiCck.kCigk..',
        '..kcCCck.kcCCk..',
        '..kcCCck.kcCCk..',
        '..kcCick.kciCk..',
        '..kcCCck.kcCCk..',
        '..kcCCck.kcCCk..',
        '..kkkkk..kkkkk..',
        '................',
    ],
    'armure_papillon_bottes': [
        '................',
        '................',
        '................',
        '..kkkkk..kkkkk..',
        '.koooook.koooook',
        'BkCiCCk..kCCiCkB',
        'bkCCCCk..kCCCCkb',
        'BkcCiCk..kCiCckB',
        '.kcCCCk..kCCCck.',
        '.kcCCCk..kCCCck.',
        '.kcCCCkk.kCCCckk',
        '.kcCCCCck.kCCCCk',
        'kcccccccckcccccck',
        'kkkkkkkkk.kkkkkkk',
        '................',
        '................',
    ],
}


def icone(lignes):
    img = np.zeros((16, 16, 4), np.uint8)
    for y, l in enumerate(lignes):
        for x, ch in enumerate(l[:16]):
            c = PAL.get(ch)
            if c is not None:
                img[y, x] = (*c, 255)
    return Image.fromarray(img)


# ---------------------------------------------------------------- principal
def construire():
    m = modele()
    tout = [p for k in ('tete', 'corps', 'ceinture', 'jambes', 'bottes') for p in m[k]]
    pos = ranger(toutes(tout))
    img = peindre(tout, pos)
    return m, tout, pos, img


def main():
    apercu = '--apercu' in sys.argv
    m, tout, pos, img = construire()
    dossier = '/tmp/armure_papillon'
    os.makedirs(dossier, exist_ok=True)
    Image.fromarray(img).save(os.path.join(dossier, 'texture_armure_papillon.png'))
    for nom, l in ICONES.items():
        icone(l).save(os.path.join(dossier, nom + '.png'))
    if not apercu:
        Image.fromarray(img).save(os.path.join(ASSETS, 'textures/entities/texture_armure_papillon.png'))
        for nom, l in ICONES.items():
            icone(l).save(os.path.join(ASSETS, 'textures/items', nom + '.png'))
        haut = next(p for p in m['corps'][0].enfants if p.nom == 'aileHautD')
        bas = next(p for p in m['corps'][0].enfants if p.nom == 'aileBasD')
        ecrire_java(tout, pos, haut.rot[1], bas.rot[1])
    print('ok')


if __name__ == '__main__':
    main()
