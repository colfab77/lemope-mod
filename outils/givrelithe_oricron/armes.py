"""Lame et lance d'Oricron : metal rouge sang, ivoire et emeraude (couleurs d'origine), en plus massif.

Chaque arme est une carte de hauteur dessinee a plat (plan x, z ; la pointe vers -z) :
des formes empilees, chacune avec son epaisseur. La carte devient des boites (modele JSON)
et une seule image peinte a plat, que toutes les faces reprennent.
"""
import json
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'armes_armures'))
from peinture import ASSETS, bruit, fbm, melange  # noqa: E402

Z0 = -16.0  # limites d'un modele JSON : -16 a 32
LZ, LX = 48, 32
TAILLE = 256

ROUGE_FOND, ROUGE, ROUGE_VIF = (44, 8, 16), (128, 22, 30), (226, 66, 50)
IVOIRE_FOND, IVOIRE, IVOIRE_VIF = (126, 90, 60), (214, 178, 128), (255, 240, 204)
VERT_FOND, VERT, VERT_VIF = (6, 60, 40), (22, 160, 92), (170, 255, 200)
NOIR, NOIR_CLAIR = (24, 20, 26), (64, 54, 62)


class Arme:
    def __init__(self, axe, res=2):
        """res : cases par unite de modele (la texture garde 4 pixels par unite)."""
        self.axe, self.res, self.fin = axe, res, 4 // res
        self.nz, self.nx = LZ * res, LX * res
        NZ, NX = self.nz, self.nx
        self.h = np.zeros((NZ, NX))
        self.mat = np.full((NZ, NX), '', object)
        self.dist = np.zeros((NZ, NX))

    def forme(self, pts, epaisseur, mat, sym=True):
        """Polygone (x mesure depuis l'axe, z) ; sym : ajoute son reflet."""
        s = 8
        NZ, NX, RES = self.nz, self.nx, self.res
        img = Image.new('L', (NX * s, NZ * s), 0)
        d = ImageDraw.Draw(img)
        for sg in ((1, -1) if sym else (1,)):
            d.polygon([((sg * x + NX / RES / 2) * RES * s, (z - Z0) * RES * s) for x, z in pts], fill=255)
        m = np.array(img.resize((NX, NZ), Image.BOX)) > 127
        cur, dist = Image.fromarray((m * 255).astype(np.uint8)), np.zeros(m.shape)
        k = 0
        while np.array(cur).any():
            k += 1
            dist[np.array(cur) > 0] = k
            cur = cur.filter(ImageFilter.MinFilter(3))
        m &= epaisseur >= self.h
        self.h[m] = epaisseur
        self.mat[m] = mat
        self.dist[m] = dist[m]

    # ------------------------------------------------------------ modele
    def elements(self, y=1.0):
        NZ, NX = self.nz, self.nx
        out = []
        niveaux = sorted(set(self.h[self.h > 0].ravel()))
        for e in niveaux:
            reste = self.h >= e
            # une couche n'a besoin d'exister que sous les cases qui s'arretent la, et a cote d'elles
            for j in range(NZ):
                for i in range(NX):
                    if not reste[j, i]:
                        continue
                    i2 = i
                    while i2 < NX and reste[j, i2]:
                        i2 += 1
                    j2 = j + 1
                    while j2 < NZ and reste[j2, i:i2].all() and not (i > 0 and reste[j2, i - 1]) \
                            and not (i2 < NX and reste[j2, i2]):
                        j2 += 1
                    if (self.h[j:j2, i:i2] == e).any():
                        out.append(self.boite(i, i2, j, j2, y, e))
                    reste[j:j2, i:i2] = False
        return out

    def boite(self, i, i2, j, j2, y, e):
        NX, RES, FIN = self.nx, self.res, self.fin
        x1, x2 = self.axe + (i - NX / 2) / RES, self.axe + (i2 - NX / 2) / RES
        z1, z2 = Z0 + j / RES, Z0 + j2 / RES
        u = 16.0 * FIN / TAILLE
        a, b, c, d = i * u, i2 * u, j * u, j2 * u
        t = '#0'
        f = {'up': {'uv': [a, c, b, d], 'texture': t}, 'down': {'uv': [a, d, b, c], 'texture': t},
             'north': {'uv': [b, c, a, c + u], 'texture': t}, 'south': {'uv': [a, d - u, b, d], 'texture': t},
             'west': {'uv': [a, c, a + u, d], 'rotation': 90, 'texture': t},
             'east': {'uv': [b - u, c, b, d], 'rotation': 90, 'texture': t}}
        # west/east : la texture suit la longueur de l'arme
        return {'from': [round(x1, 3), round(y - e / 2, 3), z1], 'to': [round(x2, 3), round(y + e / 2, 3), z2], 'faces': f}

    # ------------------------------------------------------------ peinture
    def image(self):
        NZ, NX, RES, FIN = self.nz, self.nx, self.res, self.fin
        img = np.zeros((TAILLE, TAILLE, 4), np.uint8)
        H, W = NZ * FIN, NX * FIN
        jj, ii = np.mgrid[0:H, 0:W]
        J, I = jj // FIN, ii // FIN
        mat = self.mat[J, I]
        x = (ii + 0.5) / FIN / RES - NX / RES / 2
        z = Z0 + (jj + 0.5) / FIN / RES
        # distance fine au bord de la matiere
        P = np.stack([x.ravel(), z.ravel(), np.zeros(x.size)], 1)
        for m in set(self.mat.ravel()) - {''}:
            sel = (mat == m)
            cur = Image.fromarray((sel * 255).astype(np.uint8))
            d = np.zeros(sel.shape)
            for k in range(1, 40):
                a = np.array(cur) > 0
                if not a.any():
                    break
                d[a] = k
                cur = cur.filter(ImageFilter.MinFilter(3))
            s = sel.ravel()
            c = peindre(m, P[s], d.ravel()[s])
            img[jj[sel], ii[sel], :3] = np.clip(c, 0, 255).astype(np.uint8)
            img[jj[sel], ii[sel], 3] = 255
        return Image.fromarray(img, 'RGBA')


def peindre(m, P, d):
    """d : distance au bord en pixels (1 = bord)."""
    x, z = P[:, 0], P[:, 1]
    b = bruit(P, 2.0, 3)[:, None]
    n = fbm(P, 0.6, 11)
    cote = (x < 0)  # une face eclairee, une face dans l'ombre : arete centrale
    if m == 'lame':
        damas = 0.5 + 0.5 * np.sin(z * 2.1 + np.abs(x) * 2.6 + 5 * n)   # acier plisse
        c = melange(ROUGE_FOND, ROUGE, 0.25 + 0.55 * damas) * np.where(cote, 1.12, 0.88)[:, None] * (0.94 + 0.12 * b)
        c = np.where((d <= 3)[:, None], melange(ROUGE, ROUGE_VIF, 0.30 + 0.35 * b[:, 0]), c)
        c = np.where((d <= 1)[:, None], melange((240, 120, 84), (255, 220, 180), b[:, 0]), c)
    elif m == 'coeur':  # gorge sombre avec veines d'emeraude
        c = melange(NOIR, (58, 14, 24), n) * (0.9 + 0.2 * b)
        r = (np.floor(z * 2).astype(int) % 7)
        u = np.floor(np.abs(x) * 2).astype(int)
        g = ((u == 0) & (r != 6)) | ((u == 1) & ((r == 1) | (r == 2) | (r == 4)))
        c = np.where(g[:, None], melange(VERT, VERT_VIF, np.where(u == 0, 0.55, 0.1) + 0.3 * b[:, 0]), c)
    elif m == 'ivoire':
        c = melange(IVOIRE_FOND, IVOIRE, 0.55 + 0.7 * n) * (0.94 + 0.1 * b)
        c = np.where((np.abs(fbm(P, 0.9, 31, 2) - 0.5) < 0.014)[:, None], c * 0.6, c)
        c = np.where((d <= 1)[:, None], np.where(cote[:, None], np.array(IVOIRE_VIF, float), np.array((160, 118, 80.0))), c)
    elif m == 'emeraude':
        c = melange(VERT_FOND, VERT, np.clip(d / 3.0, 0, 1))
        c = np.where(((d >= 2) & (x + z * 0.6 < np.median(x + z * 0.6)))[:, None], np.array(VERT_VIF, float) * 0.9, c)
    elif m == 'rouge':  # pieces de metal rouge de la garde et de la hampe
        c = melange(ROUGE_FOND, ROUGE, 0.5 + 0.6 * n) * (0.9 + 0.2 * b)
        c = np.where((d <= 1)[:, None], melange(ROUGE, ROUGE_VIF, np.full(len(x), 0.45)), c)
    elif m == 'cuir':
        t = (z * 1.0 + x * 0.9) % 1.5
        c = np.where((t < 0.5)[:, None], np.array((112, 28, 34.0)), np.array((40, 28, 32.0))) * (0.88 + 0.24 * b)
    elif m == 'fer':
        c = melange(NOIR, NOIR_CLAIR, 0.3 + 0.6 * n) * np.where(cote, 1.2, 0.85)[:, None] * (0.9 + 0.2 * b)
    elif m == 'crin':
        t = bruit(np.stack([x * 2.4, z * 0.25, 0 * x], 1), 1.0, 5)
        c = melange((58, 8, 16), (190, 36, 40), t)
    else:
        raise ValueError(m)
    return c


def rect(x1, x2, z1, z2):
    return [(x1, z1), (x2, z1), (x2, z2), (x1, z2)]


def lame():
    a = Arme(7.5)
    # grande lame : base evasee, taille, ventre puis pointe ; ergots vers l'arriere
    a.forme([(0, -16), (0.7, -14.2), (1.9, -10.5), (2.9, -6.5), (3.1, -3.5), (2.7, -0.5), (2.4, 3), (2.6, 7), (3.0, 11), (0, 13)], 0.6, 'lame')
    a.forme([(2.5, -5.5), (4.4, -1.2), (4.0, -1.0), (2.2, -2.2)], 0.6, 'lame')
    a.forme([(2.0, 1.0), (4.1, 5.0), (3.7, 5.2), (1.9, 4.2)], 0.6, 'lame')
    a.forme([(2.2, 6.2), (5.2, 11.2), (4.8, 11.8), (2.2, 10.2)], 0.6, 'lame')
    # ame d'ivoire fendue sur une gorge d'emeraude
    a.forme([(0, -11.5), (0.9, -8.5), (1.6, -5), (1.5, -1), (1.5, 6), (2.0, 10), (0, 12)], 1.1, 'ivoire')
    a.forme([(0, -7.8), (0.95, -5.0), (0.95, 7.0), (0, 8.2)], 1.1, 'coeur')
    # garde : croissants d'ivoire (cornes) tournes vers la lame, sur un noyau rouge
    a.forme([(0, 9.6), (1.8, 10.6), (2.6, 13.2), (1.6, 16.6), (0, 17.2)], 1.8, 'rouge')
    a.forme([(1.8, 13.0), (4.2, 13.8), (5.6, 12.4), (6.1, 9.8), (5.6, 7.0), (7.0, 9.4), (7.2, 12.6), (5.8, 15.4), (3.6, 16.4), (1.4, 15.8)], 1.3, 'ivoire')
    a.forme([(3.2, 15.8), (4.8, 15.6), (5.6, 18.4), (4.2, 17.4)], 1.0, 'rouge')
    a.forme([(0, 11.0), (1.0, 12.0), (1.5, 13.4), (1.0, 14.8), (0, 15.8)], 2.2, 'ivoire')
    a.forme([(0, 11.9), (1.0, 13.4), (0, 14.9)], 2.7, 'emeraude')
    # poignee et pommeau
    a.forme(rect(0, 0.75, 17, 26), 1.3, 'cuir')
    a.forme(rect(0, 1.0, 17, 17.5), 1.6, 'ivoire')
    a.forme(rect(0, 1.0, 21.5, 22), 1.6, 'ivoire')
    a.forme([(0, 25.8), (1.2, 25.8), (2.1, 27.2), (1.6, 29.0), (0.6, 30.6), (0, 30.6)], 1.8, 'ivoire')
    a.forme([(0, 26.6), (0.9, 27.8), (0, 29.0)], 2.4, 'emeraude')
    return a


def lance():
    """Longue et fine : le fer fait un tiers de la longueur, la hampe le reste."""
    a = Arme(8.34, 4)
    a.forme(rect(0, 0.3, -1, 31), 0.6, 'fer')
    # fer de lance : feuille rouge, ailes et crochets
    a.forme([(0, -16), (0.35, -14.4), (0.9, -11.4), (1.4, -8.6), (1.2, -6), (0.75, -3.4), (0.75, -1), (0, -1)], 0.35, 'lame')
    a.forme([(0.5, -4.6), (1.6, -4.4), (2.3, -5.8), (2.5, -8.0), (3.0, -5.4), (2.6, -3.0), (1.6, -1.6), (0.5, -1.2)], 0.4, 'lame')
    a.forme([(0.6, -1.6), (1.5, -1.0), (2.0, 0.8), (1.2, 0.2), (0.5, 0)], 0.4, 'rouge')
    # ame d'ivoire en Y (le dessin d'origine) et gorge d'emeraude
    a.forme([(0, -12.6), (0.5, -10), (0.75, -7.6), (0.6, -4.6), (1.0, -3), (1.6, -3.4), (2.0, -4.8), (2.2, -3.9), (1.6, -1.9), (0.8, -1.1), (0, -0.4)], 0.65, 'ivoire')
    a.forme([(0, -9.8), (0.5, -8.4), (0.5, -5.2), (0, -4.6)], 0.65, 'coeur')
    a.forme([(0, -4.0), (0.8, -2.7), (0, -1.4)], 1.1, 'emeraude')
    # douille, crin rouge, bagues
    a.forme(rect(0, 0.55, -0.6, 1.6), 0.95, 'rouge')
    a.forme([(0, 1.5), (0.9, 1.5), (1.15, 3.0), (0.9, 5.2), (0.6, 4.6), (0.3, 5.8), (0, 5.2)], 0.95, 'crin')
    a.forme(rect(0, 0.6, -0.5, -0.25), 1.15, 'ivoire')
    a.forme(rect(0, 0.6, 1.25, 1.75), 1.15, 'ivoire')
    a.forme(rect(0, 0.45, 7, 14), 0.8, 'cuir')
    for z in (6.75, 10.25, 14, 19.5, 20.25, 25):
        a.forme(rect(0, 0.6, z, z + 0.5), 1.0, 'ivoire')
    a.forme([(0, 27.2), (0.6, 27.2), (0.95, 28.2), (0.5, 29.4), (0.3, 32), (0, 32)], 0.9, 'ivoire')
    return a


ARMES = {'lame_oricron': (lame, 'lame_oricron', 'texture_lame_oricron'),
         'lanceoricron': (lance, 'lance_oricron', 'texture_lance_oricrons')}


def tenue(display):
    """Lance en main : agrandie dans la longueur (4,5 blocs au lieu de 3,2)."""
    d = json.loads(json.dumps(display))
    for v in d.values():
        if v.get('scale') == [1.5, 1.9, 1.3]:
            v['scale'] = [1.5, 1.9, 1.5]
    return d


def construire(item):
    f, custom, tex = ARMES[item]
    a = f()
    vieux = json.load(open(os.path.join(ASSETS, 'models/custom', custom + '_ancien.json')))
    modele = {'credit': 'outils/givrelithe_oricron/armes.py', 'parent': vieux.get('parent', 'block/block'),
              'texture_size': [TAILLE, TAILLE], 'textures': {'0': 'lemopemodv2:blocks/' + tex},
              'elements': a.elements(), 'display': tenue(vieux['display'])}
    return modele, a.image()


def quads(modele, tid=0):
    """Pour l'apercu : memes conventions que apercus.modele_json."""
    from apercus import DIRS
    out = []
    k = TAILLE / 16.0
    for e in modele['elements']:
        for nom, f in e['faces'].items():
            u1, v1, u2, v2 = [c * k for c in f['uv']]
            UV = [(u1, v1), (u2, v1), (u2, v2), (u1, v2)]
            r = (f.get('rotation', 0) // 90) % 4
            UV = UV[-r:] + UV[:-r] if r else UV
            out.append(([(-q[0], q[1], q[2]) for q in DIRS[nom](e['from'], e['to'])], UV, tid))
    return out
