"""Petit atelier commun : modeles de blocs JSON faits de boites + texture peinte en 3D.

Chaque modele est une liste de boites (from, to, matiere). Le script :
- retire les faces cachees (collees contre une autre boite) ;
- range toutes les faces visibles dans un atlas (S texels par unite de bloc) ;
- peint chaque texel selon sa position 3D (motifs continus d'une face a l'autre) ;
- ecrit le modele JSON (UV en espace 0-16) et la texture PNG.
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image

ICI = os.path.dirname(os.path.abspath(__file__))
RACINE = os.path.abspath(os.path.join(ICI, '..', '..'))
ASSETS = os.path.join(RACINE, 'src/main/resources/assets/lemopemodv2')
sys.path.insert(0, os.path.join(ICI, '..', 'dragon_royal'))
sys.path.insert(0, os.path.join(ICI, '..', 'armes_armures'))
from peinture import bruit, fbm  # noqa: E402,F401

# sommets de chaque face, dans l'ordre des UV (u1,v1) (u2,v1) (u2,v2) (u1,v2) comme Minecraft
DIRS = {
    'north': lambda a, b: [(b[0], b[1], a[2]), (a[0], b[1], a[2]), (a[0], a[1], a[2]), (b[0], a[1], a[2])],
    'south': lambda a, b: [(a[0], b[1], b[2]), (b[0], b[1], b[2]), (b[0], a[1], b[2]), (a[0], a[1], b[2])],
    'west': lambda a, b: [(a[0], b[1], a[2]), (a[0], b[1], b[2]), (a[0], a[1], b[2]), (a[0], a[1], a[2])],
    'east': lambda a, b: [(b[0], b[1], b[2]), (b[0], b[1], a[2]), (b[0], a[1], a[2]), (b[0], a[1], b[2])],
    'up': lambda a, b: [(a[0], b[1], a[2]), (b[0], b[1], a[2]), (b[0], b[1], b[2]), (a[0], b[1], b[2])],
    'down': lambda a, b: [(a[0], a[1], b[2]), (b[0], a[1], b[2]), (b[0], a[1], a[2]), (a[0], a[1], a[2])],
}
NORMALES = {'north': (0, 0, -1), 'south': (0, 0, 1), 'west': (-1, 0, 0), 'east': (1, 0, 0),
            'up': (0, 1, 0), 'down': (0, -1, 0)}


class Boite:
    def __init__(self, a, b, mat, ombre=True, faces=None, rot=None):
        self.a = [float(v) for v in a]
        self.b = [float(v) for v in b]
        self.mat = mat
        self.ombre = ombre
        self.faces = faces or list(DIRS)
        self.rot = rot  # (axe, angle, origine)

    def contient(self, p, eps=1e-3):
        return all(self.a[i] - eps <= p[i] <= self.b[i] + eps for i in range(3))


def octo(cx, cz, r, c, y0, y1, mat, **kw):
    """Section octogonale (deux boites croisees) centree en (cx, cz)."""
    return [Boite((cx - r, y0, cz - c), (cx + r, y1, cz + c), mat, **kw),
            Boite((cx - c, y0, cz - r), (cx + c, y1, cz + r), mat, **kw)]


def faces_visibles(boites):
    out = []
    for i, bt in enumerate(boites):
        for nom in bt.faces:
            V = np.array(DIRS[nom](bt.a, bt.b), float)
            n = np.array(NORMALES[nom], float)
            if bt.rot is None:
                c = V.mean(0)
                pts = [c + n * 0.01] + [c + (v - c) * 0.98 + n * 0.01 for v in V]
                cache = any(all(o.contient(p, 0) for p in pts) for j, o in enumerate(boites)
                            if j != i and o.rot is None)
                if cache:
                    continue
            larg = np.linalg.norm(V[1] - V[0])
            haut = np.linalg.norm(V[3] - V[0])
            if larg < 1e-6 or haut < 1e-6:
                continue
            out.append({'boite': i, 'nom': nom, 'V': V, 'n': n, 'l': larg, 'h': haut})
    return out


def ranger(faces, S, T):
    """Range les faces (rectangles l*S x h*S texels) dans une image T x T. Renvoie False si trop petit."""
    ordre = sorted(range(len(faces)), key=lambda k: -faces[k]['h'])
    x = y = rangee = 0
    for k in ordre:
        f = faces[k]
        w, h = int(math.ceil(f['l'] * S - 1e-6)), int(math.ceil(f['h'] * S - 1e-6))
        if x + w > T:
            x, y = 0, y + rangee
            rangee = 0
        if y + h > T:
            return False
        f['px'] = (x, y, w, h)
        x += w
        rangee = max(rangee, h)
    return True


def peindre(faces, boites, matieres, S, T, contour=0.10):
    img = np.zeros((T, T, 4), np.uint8)
    for f in faces:
        x, y, w, h = f['px']
        V = f['V']
        jj, ii = np.mgrid[0:h, 0:w]
        s = (ii + 0.5) / (f['l'] * S)
        t = (jj + 0.5) / (f['h'] * S)
        s, t = np.clip(s, 0, 1).ravel(), np.clip(t, 0, 1).ravel()
        P = V[0] + s[:, None] * (V[1] - V[0]) + t[:, None] * (V[3] - V[0])
        bt = boites[f['boite']]
        n = np.repeat(f['n'][None], len(P), 0)
        rgba = matieres[bt.mat](P, n, bt)
        if rgba.shape[1] == 3:
            rgba = np.concatenate([rgba, np.full((len(P), 1), 255.0)], 1)
        # leger assombrissement au bord de chaque face (lisibilite des aretes)
        bord = (np.minimum(np.minimum(s, 1 - s) * f['l'], np.minimum(t, 1 - t) * f['h']) < 0.5 / S + 1e-6)
        rgba[:, :3] *= np.where(bord, 1 - contour, 1.0)[:, None]
        img[y:y + h, x:x + w] = np.clip(rgba, 0, 255).reshape(h, w, 4).astype(np.uint8)
    return img


def affichage(gui_echelle=0.625, gui_y=0.0):
    """Positions en main / inventaire / au sol (valeurs du bloc vanilla, ajustees a la taille de l'objet)."""
    g = gui_echelle
    return {
        'gui': {'rotation': [30, 225, 0], 'translation': [0, gui_y, 0], 'scale': [g, g, g]},
        'ground': {'translation': [0, 3, 0], 'scale': [0.25, 0.25, 0.25]},
        'fixed': {'scale': [0.5, 0.5, 0.5]},
        'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.375, 0.375, 0.375]},
        'thirdperson_lefthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.375, 0.375, 0.375]},
        'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.4, 0.4, 0.4]},
        'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.4, 0.4, 0.4]},
    }


def fabriquer(nom_modele, nom_texture, boites, matieres, S=2, ecrire=True, dossier=None, display=None):
    """Ecrit models/custom/<nom_modele>.json et textures/blocks/<nom_texture>.png. Renvoie (quads, img)."""
    faces = faces_visibles(boites)
    T = 16
    while not ranger(faces, S, T):
        T *= 2
    img = peindre(faces, boites, matieres, S, T)
    elements = {}
    for f in faces:
        x, y, w, h = f['px']
        k = 16.0 / T
        bt = boites[f['boite']]
        el = elements.setdefault(f['boite'], {'from': bt.a, 'to': bt.b, 'faces': {}})
        if not bt.ombre:
            el['shade'] = False
        if bt.rot:
            ax, ang, o = bt.rot
            el['rotation'] = {'angle': ang, 'axis': ax, 'origin': list(o)}
        # la face peut etre plus petite que sa case (arrondi au texel) : on cale l'UV sur la taille exacte
        el['faces'][f['nom']] = {'uv': [round(x * k, 4), round(y * k, 4),
                                        round((x + f['l'] * S) * k, 4), round((y + f['h'] * S) * k, 4)],
                                 'texture': '#0'}
    modele = {'credit': 'outils/poteries (genere)', 'texture_size': [T, T],
              'textures': {'0': 'lemopemodv2:blocks/' + nom_texture,
                           'particle': 'lemopemodv2:blocks/' + nom_texture},
              'elements': [elements[k] for k in sorted(elements)],
              'display': display or affichage()}
    if ecrire:
        with open(os.path.join(ASSETS, 'models/custom', nom_modele + '.json'), 'w') as fo:
            json.dump(modele, fo, indent=1)
        Image.fromarray(img).save(os.path.join(ASSETS, 'textures/blocks', nom_texture + '.png'))
    if dossier:
        Image.fromarray(img).save(os.path.join(dossier, nom_texture + '.png'))
    return quads(modele, img), img


def quads(modele, img):
    """Quads pour le moteur d'apercu (meme convention que outils/armes_armures/apercus.py)."""
    T = img.shape[0]
    out = []
    for e in modele['elements']:
        a, b = e['from'], e['to']
        R, o = np.eye(3), np.zeros(3)
        if 'rotation' in e:
            r = e['rotation']
            ang = math.radians(r['angle'])
            c, s = math.cos(ang), math.sin(ang)
            R = {'x': np.array([[1, 0, 0], [0, c, -s], [0, s, c]]),
                 'y': np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]]),
                 'z': np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])}[r['axis']]
            o = np.array(r['origin'], float)
        for nom, f in e['faces'].items():
            u1, v1, u2, v2 = [q * T / 16.0 for q in f['uv']]
            UV = [(u1, v1), (u2, v1), (u2, v2), (u1, v2)]
            verts = [R @ (np.array(q, float) - o) + o for q in DIRS[nom](a, b)]
            out.append(([(-q[0], q[1], q[2]) for q in verts], UV, 0))
    return out


# ---------------------------------------------------------------- aides de peinture
def melange(a, b, m):
    m = np.clip(np.asarray(m, float), 0, 1)
    if m.ndim == 1:
        m = m[:, None]
    return np.asarray(a, float) * (1 - m) + np.asarray(b, float) * m


def couleur(c, n):
    return np.repeat(np.array(c, float)[None], n, 0)


def cylindre(P, cx=8.0, cz=8.0):
    """Angle (radians, 0 = face sud, croissant vers l'est) et rayon autour de l'axe vertical."""
    dx, dz = P[:, 0] - cx, P[:, 2] - cz
    return np.arctan2(dx, dz), np.hypot(dx, dz)
