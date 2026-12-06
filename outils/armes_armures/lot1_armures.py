"""Lot 1 : nouvelles textures des armures squelettiques et du guerrier necromancien.

On garde les modeles Java. Chaque texel est repeint selon :
- la classe de couleur d'origine (os clair, ombre, noir, or, rouge, turquoise) qui garde le dessin ;
- sa position 3D sur le joueur (bruit, usure, fissures, runes coherentes d'une piece a l'autre).
La texture passe en 256x256 (le double) : le modele normalise les UV, rien a changer dans le Java.
Usage : python3 outils/armes_armures/lot1_armures.py [--ecrire]
"""
import os
import re
import sys

import numpy as np
from PIL import Image

import apercus as A
import peinture as P
from peinture import os_, fer_noir, cuir, rune, melange, bruit, fbm

ENT = os.path.join(P.ASSETS, 'textures/entities')
X = 2  # facteur d'agrandissement


def quads_par_texture(fichier):
    """{texture: quads} pour une armure, UV a l'echelle de la texture agrandie."""
    src = open(os.path.join(A.ITEMS_JAVA, fichier + '.java')).read()
    out = {}
    for bloc in re.split(r'getArmorModel\(', src)[1:]:
        bloc = bloc[:bloc.find('setRegistryName')]
        tx = re.search(r'"lemopemodv2:textures/entities/([^"]+)\.png"', bloc).group(1)
        img = Image.open(os.path.join(ENT, tx + '.png'))
        taille = (img.size[0] * X, img.size[1] * X)
        parts = re.findall(r'armorModel\.biped\w+ = new (Model\w+)\(\)\.(\w+);', bloc)
        par_modele = {}
        for m, p in parts:
            par_modele.setdefault(m, []).append(p)
        q = out.setdefault(tx, [])
        cles = set()
        for m, ps in par_modele.items():
            for quad in A.modele_java(src, m, ps, 0, taille):
                k = (tuple(map(tuple, np.round(quad[0], 3))), tuple(map(tuple, np.round(quad[1], 3))))
                if k not in cles:  # les bottes reprennent le modele des jambieres
                    cles.add(k)
                    q.append(quad)
    return out


def classes(orig):
    """Classe de chaque texel d'origine."""
    r, g, b, a = [orig[..., i].astype(float) for i in range(4)]
    lum = (r + g + b) / 3
    sat = np.max(orig[..., :3], -1).astype(float) - np.min(orig[..., :3], -1)
    c = np.full(r.shape, 'vide', object)
    vis = a > 20
    c[vis] = 'os'
    c[vis & (lum < 150)] = 'ombre'
    c[vis & (lum < 48)] = 'noir'
    c[vis & (r > 130) & (g > 100) & (b < 80)] = 'or'
    c[vis & (r > 120) & (g < 70) & (b < 80)] = 'rouge'
    c[vis & (g > r + 20) & (b > r + 20)] = 'turquoise'
    return c


def peindre_armure(fichier, matiere, dossier):
    imgs = {}
    for tx, quads in quads_par_texture(fichier).items():
        orig = np.array(Image.open(os.path.join(ENT, tx + '.png')).convert('RGBA'))
        orig = orig.repeat(X, 0).repeat(X, 1)
        cls = classes(orig)
        H, W = orig.shape[:2]
        img = orig.copy()
        img[..., :3] = 0
        fait = np.zeros((H, W), bool)
        for verts, uv, _ in quads:
            V = np.array(verts, float)
            (ua, va), (ub, _v), _, (_u, vb) = uv
            x0, x1 = int(round(min(ua, ub))), int(round(max(ua, ub)))
            y0, y1 = int(round(min(va, vb))), int(round(max(va, vb)))
            x0, y0 = max(x0, 0), max(y0, 0)
            x1, y1 = min(x1, W), min(y1, H)
            if x1 <= x0 or y1 <= y0:
                continue
            ys, xs = np.mgrid[y0:y1, x0:x1]
            ys, xs = ys.ravel(), xs.ravel()
            s = (xs + 0.5 - ua) / (ub - ua) if ub != ua else np.zeros(len(xs))
            t = (ys + 0.5 - va) / (vb - va) if vb != va else np.zeros(len(xs))
            Pp = ((1 - s)[:, None] * (1 - t)[:, None] * V[0] + s[:, None] * (1 - t)[:, None] * V[1]
                  + s[:, None] * t[:, None] * V[2] + (1 - s)[:, None] * t[:, None] * V[3])
            c = cls[ys, xs]
            rgb = matiere(Pp, c, orig[ys, xs])
            bord = np.zeros(len(xs), bool)
            if x1 - x0 >= 4 and y1 - y0 >= 4:
                bord = (xs == x0) | (xs == x1 - 1) | (ys == y0) | (ys == y1 - 1)
            rgb = np.where(bord[:, None], rgb * 0.84, rgb)
            img[ys, xs, :3] = np.clip(rgb, 0, 255).astype(np.uint8)
            fait[ys, xs] = True
        # texels hors des faces connues : on garde une teinte coherente
        reste = ~fait & (orig[..., 3] > 0)
        img[reste, :3] = (orig[reste, :3] * 0.5).astype(np.uint8)
        im = Image.fromarray(img, 'RGBA')
        im.save(os.path.join(dossier, tx + '.png'))
        imgs[tx] = im
    return imgs


def choix(c, table, n):
    out = np.zeros((n, 3))
    for k, v in table.items():
        m = c == k
        if m.any():
            out[m] = v[m]
    return out


# ---------------------------------------------------------------- matieres par armure
def mat_squelette_base(Pp, c, orig):
    n = len(Pp)
    osv = os_(Pp, 61, vieux=0.15, fissures=False)
    ombre = osv * 0.86
    sangle = cuir(Pp, 1, 62)  # cuir sous les os, tresse en hauteur
    noir = np.array((28, 24, 30.0)) * (0.9 + 0.2 * bruit(Pp, 3, 63)[:, None])
    table = {'os': osv, 'ombre': ombre, 'noir': sangle, 'or': ombre, 'rouge': rune(Pp, 64),
             'turquoise': ombre, 'vide': noir}
    return choix(c, table, n)


def tissu_noir(Pp, graine):
    plis = np.sin(Pp[:, 0] * 2.2 + fbm(Pp, 0.7, graine) * 6) * 0.12
    base = np.array((30, 26, 34.0)) * (1 + plis[:, None]) * (0.92 + 0.16 * bruit(Pp, 3, graine + 1)[:, None])
    # liseré pourpre use sur le tissu
    lis = np.abs(fbm(Pp, 0.5, graine + 2, 2) - 0.5) < 0.02
    return np.where(lis[:, None], np.array([92, 18, 30.0]), base)


def mat_squelette(Pp, c, orig):
    n = len(Pp)
    osv = os_(Pp, 71, vieux=0.1, fissures=False)
    ombre = osv * 0.86
    table = {'os': osv, 'ombre': ombre, 'noir': tissu_noir(Pp, 72), 'or': ombre,
             'rouge': rune(Pp, 73), 'turquoise': fer_noir(Pp, 74, 0.3), 'vide': ombre}
    return choix(c, table, n)


def mat_guerrier(Pp, c, orig):
    """Plates de fer noirci, ornements d'os, runes pourpres : un guerrier mort-vivant."""
    n = len(Pp)
    fer = fer_noir(Pp, 81, rouille=0.06)
    clair = (orig[:, 0].astype(float) + orig[:, 1] + orig[:, 2]) / 3 > 205
    fer = np.where(clair[:, None], fer * 1.25, fer)  # reflets sur les aretes claires d'origine
    # rune verticale au centre du plastron et des jambieres
    ligne = (np.abs(Pp[:, 0]) < 0.45) & (Pp[:, 2] < -1.9) & (Pp[:, 1] > 13) & (Pp[:, 1] < 23)
    fer = np.where(ligne[:, None], rune(Pp, 83), fer)
    osv = os_(Pp, 84, vieux=0.25, fissures=False)
    ombre = fer * 0.8
    table = {'os': fer, 'ombre': ombre, 'noir': np.zeros((n, 3)) + 18, 'or': osv,
             'rouge': rune(Pp, 86), 'turquoise': rune(Pp, 87), 'vide': ombre}
    return choix(c, table, n)


ARMURES = [
    ('ArmuresquelettiquedebaseItem', mat_squelette_base),
    ('ArmuresqueletteItem', mat_squelette),
    ('ArmureguerriernecomancienItem', mat_guerrier),
]


def fabriquer(ecrire=False, dossier='/tmp/lot1_armures'):
    os.makedirs(dossier, exist_ok=True)
    out = {}
    for f, m in ARMURES:
        out[f] = peindre_armure(f, m, ENT if ecrire else dossier)
    return out


if __name__ == '__main__':
    fabriquer('--ecrire' in sys.argv)
