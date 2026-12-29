#!/usr/bin/env python3
"""Panneau de guilde (bloc « tableau_quetes ») : un vrai modele 3D de 2 blocs de large sur 2 de haut.
Textures, quatre morceaux de modele, objet en main, etats de bloc et butin.
Usage (depuis la racine du depot) : python3 outils/guilde/panneau.py [apercu.png]

Le panneau se dessine en entier, vu de face : u de 0 (gauche) a 32 (droite), y de 0 (sol) a 32, z de 0 (devant) a 16 (mur).
Le script le coupe ensuite en quatre blocs. Deux pixels de texture par unite partout."""
import json
import math
import os
import random
import sys

from PIL import Image

A = 'src/main/resources/assets/lemopemodv2/'
D = 'src/main/resources/data/lemopemodv2/'
T = 'lemopemodv2:blocks/panneau_guilde/'
r = random.Random(77)


def hexa(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def ton(c, k):
    return tuple(max(0, min(255, int(round(v * k)))) for v in c[:3]) + (255,)


# ------------------------------------------------------------------ matieres (32 x 32 pixels pour un bloc)
def image(l=32, h=32):
    return Image.new('RGBA', (l, h), (0, 0, 0, 0))


def sauver(im, nom):
    d = A + 'textures/blocks/panneau_guilde/'
    os.makedirs(d, exist_ok=True)
    im.save(d + nom + '.png')


def bois(base, planche, vertical):
    """Des planches avec leurs veines, un joint sombre et une arete claire."""
    im = image()
    teinte = {}
    for y in range(32):
        for x in range(32):
            a, b = (y, x) if vertical else (x, y)  # a : le long du fil, b : en travers
            p, q = b // planche, b % planche
            k = teinte.setdefault(p, r.uniform(0.93, 1.06))
            veine = teinte.setdefault((b, (a + p * 11) // r.choice((7, 8))), r.uniform(0.9, 1.07))
            c = k * veine
            if q == planche - 1:
                c *= 0.66
            elif q == 0:
                c *= 1.12
            im.putpixel((x, y), ton(hexa(base), c))
    return im


def liege():
    im = image()
    for y in range(32):
        for x in range(32):
            im.putpixel((x, y), ton(hexa('#b98b56'), r.choice((0.9, 0.96, 1, 1, 1.04, 1.08))))
    for _ in range(38):
        x, y = r.randrange(32), r.randrange(32)
        for dx in range(r.choice((1, 2))):
            im.putpixel(((x + dx) % 32, y), ton(hexa('#8a5f34'), r.uniform(0.9, 1.1)))
    return im


def tuiles():
    """Bardeaux bleus de la guilde, en quinconce."""
    im = image()
    for y in range(32):
        for x in range(32):
            rang, q = x // 6, x % 6
            s = (y + (4 if rang % 2 else 0)) % 8
            k = (1.22, 1.08, 1.0, 0.95, 0.88, 0.62)[q]
            if s == 7:
                k *= 0.7
            random.seed(rang * 31 + (y + (4 if rang % 2 else 0)) // 8)
            k *= random.uniform(0.9, 1.1)
            im.putpixel((x, y), ton(hexa('#33559a'), k))
    return im


def uni(h, bruit):
    im = image()
    for y in range(32):
        for x in range(32):
            im.putpixel((x, y), ton(hexa(h), r.uniform(1 - bruit, 1 + bruit)))
    return im


def metal(h):
    im = image()
    for y in range(32):
        for x in range(32):
            im.putpixel((x, y), ton(hexa(h), 1.12 - 0.05 * ((x + y) % 6) + r.uniform(-0.03, 0.03)))
    return im


# ------------------------------------------------------------------ images : affiches, enseigne, blason, lanterne
LETTRES = {
    'F': '111 100 110 100 100', 'E': '111 100 110 100 111', 'D': '110 101 101 101 110', 'C': '111 100 100 100 111',
    'B': '110 101 110 101 110', 'A': '111 101 111 101 101', 'S': '111 100 111 001 111', '+': '000 010 111 010 000'}
GRANDES = {
    'G': '01110 10001 10000 10111 10001 10001 01110', 'U': '10001 10001 10001 10001 10001 10001 01110',
    'I': '111 010 010 010 010 010 111', 'L': '10000 10000 10000 10000 10000 10000 11111',
    'D': '11110 10001 10001 10001 10001 10001 11110', 'E': '11111 10000 10000 11110 10000 10000 11111'}
# les couleurs des rangs (Guilde.COULEURS), un peu foncees pour l'encre
RANGS = {'F': '#7c7c7c', 'E': '#5f9a3c', 'D': '#3a86b8', 'C': '#9550c4', 'B': '#c98618', 'A': '#cc4428', 'S': '#d9a81c', 'SS+': '#d62fb0'}
SUJETS = {
    'F': ('..g..', '.ggg.', 'g.g.g', '.ggg.', '..g..'),
    'E': ('.www.', 'wkwkw', 'wwwww', '.w.w.'),
    'D': ('k...k', '.k.k.', '..k..', '.o.o.', 'o...o'),
    'C': ('..r..', '.rrr.', 'rrrrr', '.rrr.', '..r..'),
    'B': ('.bbb.', 'bybyb', 'bbbbb', 'b.b.b'),
    'A': ('r...r', 'rr.rr', 'rrrrr', 'rkrkr', '.rrr.'),
    'S': ('y.y.y', 'yyyyy', 'yryry', 'yyyyy'),
    # une tete de dragon de profil, cornes et crocs
    'SS+': ('......kk.k', '.....rr.kk', '...rrrrrr.', '..rryrrrrr', 'rrrrrrrrr.', 'rrrrrrrrrr', '.w.w.rrrr.', '..rrrrrrrr', '...rrrrrr.',
            '....rrrrrr'),
}
ENCRES = {'g': '#4f8a34', 'w': '#8d8577', 'k': '#3b3029', 'o': '#8a5a2c', 'r': '#a8322a', 'b': '#4a5c8c', 'y': '#e0a828'}


def ecrire(im, x, y, lettre, police, c):
    lignes = police[lettre].split()
    for j, l in enumerate(lignes):
        for i, v in enumerate(l):
            if v == '1':
                im.putpixel((x + i, y + j), c)
    return len(lignes[0])


def affiche(rang, l, h, papier):
    """Une affiche : papier vieilli, rang en couleur, dessin de la cible, lignes d'ecriture et cachet de cire."""
    im = image(l, h)
    p = hexa(papier)
    for y in range(h):
        for x in range(l):
            k = r.uniform(0.97, 1.03)
            if x in (0, l - 1) or y in (0, h - 1):
                k *= 0.84
            im.putpixel((x, y), ton(p, k))
    c, grand = hexa(RANGS[rang]), len(rang) > 1
    if grand:  # la plus belle : un filet d'or tout autour
        for y in range(1, h - 1):
            for x in range(1, l - 1):
                if x in (1, l - 2) or y in (1, h - 2):
                    im.putpixel((x, y), hexa('#c9952a'))
    x = (l - (len(rang) * 4 - 1)) // 2 if grand else 1
    for lettre in rang:
        x += ecrire(im, x, 3 if grand else 1, lettre, LETTRES, c) + 1
    s = SUJETS[rang]
    sx, sy = (l - len(s[0])) // 2, 9 if grand else 7
    if not grand and l > 10:  # affiche en largeur : le dessin a cote du rang
        sx, sy = l - len(s[0]) - 1, 2
    for j, ligne in enumerate(s):
        for i, v in enumerate(ligne):
            if v != '.' and sy + j < h - 1:
                im.putpixel((sx + i, sy + j), hexa(ENCRES[v]))
    marge = 3 if grand else 1
    for y in range(sy + len(s) + 1, h - marge, 2):
        fin = l - marge - r.choice((0, 1, 2))
        for i in range(marge, fin):
            if r.random() < 0.88:
                im.putpixel((i, y), ton(p, 0.58))
    if not grand:
        bas = 2 if l <= 10 else h - 3  # en haut a droite, ou en bas si l'affiche est large
        for (i, j) in ((l - 3, bas), (l - 2, bas), (l - 3, bas + 1), (l - 2, bas + 1)):
            im.putpixel((i, j), ton(c, 1.1 if i + j == l - 3 + bas else 0.85))
    return im


# nom, u, haut, largeur, hauteur (unites), papier, z du papier, bas qui rebique
AFFICHES = [
    ('F', 4.0, 21.5, 4.5, 6.5, '#efe3c2', 12.8, True),
    ('E', 8.0, 20.5, 4.0, 6.0, '#f6eed8', 12.6, False),
    ('D', 4.5, 14.0, 7.0, 5.0, '#e9d9b0', 12.7, False),
    ('SS+', 12.5, 20.5, 7.0, 11.5, '#fbf3dc', 12.4, True),
    ('C', 20.0, 21.5, 4.5, 6.5, '#f1e4c6', 12.6, False),
    ('B', 24.0, 20.5, 4.0, 6.0, '#e8dcc0', 12.8, True),
    ('A', 20.5, 14.5, 4.0, 6.0, '#f5ead0', 12.8, True),
    ('S', 24.0, 14.0, 4.0, 5.5, '#fff2c4', 12.6, False),
]


def enseigne(l, h):
    im = image(l, h)
    for y in range(h):
        for x in range(l):
            bord = x in (0, l - 1) or y in (0, h - 1)
            im.putpixel((x, y), ton(hexa('#c9952a'), 1.15 if y == 0 or x == 0 else 0.85) if bord else ton(hexa('#24406f'), r.uniform(0.94, 1.06)))
    larg = sum(len(GRANDES[c].split()[0]) + 1 for c in 'GUILDE') - 1
    for ombre in (True, False):
        x = (l - larg) // 2
        for c in 'GUILDE':
            x += ecrire(im, x, (h - 7) // 2 + ombre, c, GRANDES, hexa('#14233f' if ombre else '#f6cf5a')) + 1
    return im


def blason():
    """L'ecu de la guilde : l'etoile d'or a quatre branches sur fond bleu."""
    im = image(12, 12)
    for y in range(12):
        demi = 6 if y < 7 else 12 - y
        for x in range(12):
            d, e = abs(x - 5.5), abs(y - 4.5)
            if d > demi:
                continue
            c = ton(hexa('#2c4f94'), 1.1 - y * 0.02)
            if d + e < 2.1 or (d < 1 and e < 3.6) or (e < 1 and d < 3.6):
                c = hexa('#fff3b0') if d + e < 1.1 else hexa('#f2c94a')
            if d > demi - 1 or y == 0:
                c = ton(hexa('#e0aa34'), 1.15 - y * 0.03)
            im.putpixel((x, y), c)
    return im


def verre():
    im = image(6, 7)
    for y in range(7):
        for x in range(6):
            d = abs(x - 2.5) + abs(y - 3.6)
            c = '#fff8d0' if d < 1.6 else '#ffd873' if d < 3 else '#f0a43c'
            if x in (0, 5) or y == 0 or y == 6:
                c = '#3a3630'
            im.putpixel((x, y), hexa(c))
    return im


# ------------------------------------------------------------------ planche des images : 128 x 128 pixels
PLACES = {}


def planche(images):
    out, x, y, haut = image(128, 128), 0, 0, 0
    for nom, im in images:
        if x + im.width > 128:
            x, y, haut = 0, y + haut + 1, 0
        out.paste(im, (x, y))
        PLACES[nom] = [x / 8, y / 8, (x + im.width) / 8, (y + im.height) / 8]
        x, haut = x + im.width + 1, max(haut, im.height)
    return out


# ------------------------------------------------------------------ volumes
PIECES = []  # (de, a, faces {nom: (texture, uv)}, rotation) dans le grand modele de 32 x 32, x = 32 - u
FACES = ('north', 'south', 'east', 'west', 'up', 'down')


def uv_fil(de, a, f, vertical):
    """La matiere suit la place dans le panneau (recalee dans les 16 unites de la texture)."""
    (x0, y0, z0), (x1, y1, z1) = de, a
    h = {'north': (32 - x1, 32 - x0), 'south': (x0, x1), 'east': (z0, z1), 'west': (z0, z1), 'up': (x0, x1), 'down': (x0, x1)}[f]
    v = (z0, z1) if f in ('up', 'down') else (32 - y1, 32 - y0)
    if vertical and f in ('up', 'down'):
        h = (h[0], h[1])

    def recale(p):
        base = 16 * math.floor((p[0] + 1e-6) / 16)
        q = (p[0] - base, p[1] - base)
        return q if q[1] <= 16.0001 else (max(0, 16 - (p[1] - p[0])), 16)
    h, v = recale(h), recale(v)
    return [h[0], v[0], h[1], v[1]]


def boite(u0, y0, z0, u1, y1, z1, mat, devant=None, rot=None, uv=None, sans=()):
    """Une boite ; `devant` : l'image de sa face avant ; `rot` : (axe, angle, origine en u, y, z)."""
    de, a = [32 - u1, y0, z0], [32 - u0, y1, z1]
    faces = {f: ('#' + mat, (uv or {}).get(f)) for f in FACES if f not in sans}
    if devant:
        faces['north'] = ('#images', PLACES[devant])
    PIECES.append((de, a, faces, rot and {'axis': rot[0], 'angle': rot[1], 'origin': [32 - rot[2][0], rot[2][1], rot[2][2]]}))


def couper(p):
    """Coupe une boite droite au milieu du panneau, avec les bons morceaux d'image."""
    de, a, faces, rot = p
    if rot:
        return [p]
    res = [(de, a, faces)]
    for axe in (0, 1):
        suite = []
        for d, e, f in res:
            if not d[axe] < 16 < e[axe]:
                suite.append((d, e, f))
                continue
            t = (16 - d[axe]) / (e[axe] - d[axe])  # part du cote bas (y) ou du cote droit a l'ecran (x)
            for bas in (True, False):
                d2, e2, f2 = list(d), list(e), {}
                (e2 if bas else d2)[axe] = 16
                for nom, (tex, uv) in f.items():
                    if uv:
                        uv = list(uv)
                        if nom != 'north':
                            raise ValueError('image sur une face coupee : ' + nom)
                        i, m = (0, uv[2] - (uv[2] - uv[0]) * t) if axe == 0 else (1, uv[3] - (uv[3] - uv[1]) * t)
                        uv[i if bas else i + 2] = m
                    f2[nom] = (tex, uv)
                f2.pop(('east', 'up')[axe] if bas else ('west', 'down')[axe], None)
                suite.append((d2, e2, f2))
        res = suite
    return [(d, e, f, None) for d, e, f in res]


def panneau():
    # pieds, traverses et planches du dos
    for u in (1, 28):
        boite(u, 0, 11.5, u + 3, 24, 15.5, 'poteau')
        boite(u - 0.5, 0, 11, u + 3.5, 2, 16, 'pierre')
    boite(4, 2.5, 13, 28, 4, 14.5, 'cadre')
    boite(4, 5.5, 14, 28, 24.5, 15.5, 'planches')
    boite(4, 24.5, 14, 28, 26, 15.5, 'planches')
    boite(6.5, 26, 14, 25.5, 27.5, 15.5, 'planches')
    boite(10, 27.5, 14, 22, 29, 15.5, 'planches')
    boite(13.5, 29, 14, 18.5, 30.5, 15.5, 'planches')
    # liege et son cadre
    boite(4, 8, 13, 28, 22, 14, 'liege', sans=('south',))
    boite(3.5, 6.5, 12, 28.5, 8, 14.5, 'cadre')
    # affiches, clous et cire
    for nom, u, haut, l, h, _, z, rebique in AFFICHES:
        x0, y0, x1, y1 = PLACES[nom]
        bas = 1.5 if rebique else 0
        coupe = y1 - (y1 - y0) * bas / h
        PLACES[nom + '_haut'], PLACES[nom + '_bas'] = [x0, y0, x1, coupe], [x0, coupe, x1, y1]
        boite(u, haut - h + bas, z, u + l, haut, z + 0.15, 'papier', nom + '_haut')
        if rebique:
            boite(u, haut - h, z, u + l, haut - h + bas, z + 0.15, 'papier', nom + '_bas', ('x', 22.5, (u, haut - h + bas, z)))
        if nom != 'SS+':
            boite(u + l / 2 - 0.4, haut - 1, z - 0.5, u + l / 2 + 0.4, haut - 0.2, z, 'or')
    # une dague plantee dans l'affiche du dragon
    boite(15.75, 19.1, 10.8, 16.25, 19.6, 12.4, 'fer')
    boite(14.75, 19.0, 10.3, 17.25, 19.7, 10.8, 'or')
    boite(15.7, 19.05, 8.6, 16.3, 19.65, 10.3, 'cuir')
    boite(15.5, 18.85, 8.1, 16.5, 19.85, 8.6, 'or')
    # tablette : parchemins roules, encrier et sa plume, feuilles, cachet
    boite(3, 5.5, 9, 29, 6.5, 13.9, 'cadre')
    for u in (6, 25):
        boite(u, 3.5, 11, u + 1, 5.5, 13, 'poteau')
    boite(5, 6.5, 9.6, 10, 7.9, 11, 'papier')
    boite(7, 6.4, 9.5, 8, 8, 11.1, 'cire')
    boite(5.6, 7.9, 10, 10.4, 9.1, 11.2, 'papier')
    boite(8.2, 7.8, 9.9, 9.0, 9.2, 11.3, 'ruban')
    boite(13, 6.5, 9.4, 17, 7, 11.9, 'papier')
    boite(13.4, 7, 9.6, 17.3, 7.3, 11.7, 'papier')
    boite(20, 6.5, 9.8, 22, 8.2, 11.8, 'encre')
    boite(20.5, 8.2, 10.3, 21.5, 8.7, 11.3, 'or')
    boite(20.8, 8.5, 10.7, 21.4, 12.5, 10.9, 'plume', rot=('z', -22.5, (21, 8.5, 10.8)))
    boite(24, 6.5, 9.8, 25.4, 7.1, 11.2, 'cire')
    boite(24.35, 7.1, 10.15, 25.05, 8.9, 10.85, 'poteau')
    # enseigne et toit a deux pentes
    boite(4.5, 21.5, 11, 27.5, 26, 12.5, 'cadre', 'enseigne')
    boite(6, 26, 11.6, 26, 26.2, 14, 'cadre')
    boite(9.5, 26.2, 12.5, 22.5, 27.8, 14, 'planches')
    boite(13, 27.8, 12.5, 19, 29, 14, 'planches')
    for cote in (-1, 1):
        # le toit part du bord et monte vers le milieu
        e = 0.65
        u0, u1 = (e, e + 16.6) if cote < 0 else (32 - e - 16.6, 32 - e)
        rot = ('z', -22.5 if cote < 0 else 22.5, (e if cote < 0 else 32 - e, 23.6, 12))
        boite(u0, 23.6, 8.5, u1, 24.5, 15.9, 'cadre', rot=rot, uv={f: [0, 0, 16, 1] for f in ('north', 'south')})
        boite(u0, 24.5, 8.2, u1, 25.1, 16, 'tuiles', rot=rot,
              uv={'up': [0, 0, 16, 7.8] if cote > 0 else [16, 0, 0, 7.8], 'north': [0, 0, 16, 0.6], 'south': [0, 0, 16, 0.6]})
    boite(15, 30.6, 8.4, 17, 31.7, 16, 'or')
    boite(13, 26, 7.4, 19, 32, 7.9, 'or', 'blason', sans=('south', 'east', 'west', 'up', 'down'))
    boite(14, 29, 7.9, 18, 31, 8.4, 'poteau')
    # deux lanternes au bout de leur potence
    for u in (2.5, 29.5):
        boite(u - 0.4, 21.6, 8, u + 0.4, 22.4, 11.5, 'fer')
        boite(u - 0.25, 20.3, 8.6, u + 0.25, 21.6, 9.1, 'fer')
        boite(u - 1, 19.6, 7.9, u + 1, 20.3, 9.9, 'fer')
        v = PLACES['verre']
        boite(u - 1.5, 16.2, 7.4, u + 1.5, 19.6, 10.4, 'fer', 'verre',
              uv={})
        for f in ('south', 'east', 'west'):
            PIECES[-1][2][f] = ('#images', v)
        boite(u - 1.8, 15.6 + 0.4, 7.1, u + 1.8, 16.4, 10.7, 'fer')


# ------------------------------------------------------------------ ecriture
MATIERES = ('poteau', 'cadre', 'planches', 'liege', 'tuiles', 'papier', 'or', 'fer', 'cire', 'ruban', 'cuir', 'encre', 'plume', 'pierre')


def arrondi(v):
    return [round(x, 4) for x in v]


def element(p, dx, dy, k=1.0, centre=None):
    de, a, faces, rot = p

    def place(q):
        return arrondi([(q[0] - dx) * k, (q[1] - dy) * k, q[2] if centre is None else (q[2] - centre) * k + 8])
    e = {'from': place(de), 'to': place(a)}
    if rot:
        e['rotation'] = dict(rot, origin=place(rot['origin']))
    e['faces'] = {}
    for f, (tex, uv) in faces.items():
        e['faces'][f] = {'uv': arrondi([max(0, min(16, c)) for c in (uv or uv_fil(de, a, f, False))]), 'texture': tex}
    return e


def json_ecrit(chemin, d):
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    with open(chemin, 'w') as f:
        if 'elements' not in d:
            json.dump(d, f, indent=2, ensure_ascii=False)
        else:  # une boite par ligne, sinon le fichier fait des milliers de lignes
            boites = ',\n'.join(json.dumps(e) for e in d['elements'])
            f.write(json.dumps(dict(d, elements=[]), indent=2).replace('"elements": []', '"elements": [\n' + boites + '\n]'))
        f.write('\n')


def morceau(p):
    """Le bloc qui porte cette boite : (droite, haut)."""
    de, a, _, _ = p
    return (de[0] + a[0]) / 2 < 16, (de[1] + a[1]) / 2 > 16


def ecrire_tout():
    textures = dict({'particle': T + 'cadre', 'images': T + 'images'}, **{m: T + m for m in MATIERES})
    pieces = [q for p in PIECES for q in couper(p)]
    for droite in (False, True):
        for haut in (False, True):
            miennes = [p for p in pieces if morceau(p) == (droite, haut)]
            elems = [element(p, 0 if droite else 16, 16 if haut else 0) for p in miennes]
            for e in elems:
                assert all(-16 <= c <= 32 for c in e['from'] + e['to']), e
            json_ecrit(A + 'models/block/panneau_guilde/%s_%s.json' % ('haut' if haut else 'bas', 'droite' if droite else 'gauche'),
                       {'parent': 'block/block', 'textures': textures, 'elements': elems})
    # l'objet : le panneau entier, a moitie de sa taille
    json_ecrit(A + 'models/item/tableau_quetes.json', {
        'parent': 'block/block', 'textures': textures, 'elements': [element(p, 0, 0, 0.5, 12) for p in PIECES],
        'display': {
            'gui': {'rotation': [5, 188, 0], 'translation': [0, 0, 0], 'scale': [1, 1, 1]},
            'ground': {'rotation': [0, 0, 0], 'translation': [0, 3, 0], 'scale': [0.5, 0.5, 0.5]},
            'fixed': {'rotation': [0, 0, 0], 'translation': [0, 0, -2], 'scale': [1, 1, 1]},
            'thirdperson_righthand': {'rotation': [75, 225, 0], 'translation': [0, 2.5, 0], 'scale': [0.5, 0.5, 0.5]},
            'firstperson_righthand': {'rotation': [0, 205, 0], 'translation': [0, 1, 0], 'scale': [0.5, 0.5, 0.5]},
            'firstperson_lefthand': {'rotation': [0, 155, 0], 'translation': [0, 1, 0], 'scale': [0.5, 0.5, 0.5]}}})
    variantes = {}
    for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
        for droite in (False, True):
            for haut in (False, True):
                m = {'model': 'lemopemodv2:block/panneau_guilde/%s_%s' % ('haut' if haut else 'bas', 'droite' if droite else 'gauche')}
                if y:
                    m['y'] = y
                variantes['droite=%s,facing=%s,haut=%s' % (str(droite).lower(), f, str(haut).lower())] = m
    json_ecrit(A + 'blockstates/tableau_quetes.json', {'variants': variantes})
    # un seul des quatre morceaux rend le panneau
    json_ecrit(D + 'loot_tables/blocks/tableau_quetes.json', {'type': 'minecraft:block', 'pools': [{
        'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'lemopemodv2:tableau_quetes'}],
        'conditions': [{'condition': 'minecraft:survives_explosion'},
                       {'condition': 'minecraft:block_state_property', 'block': 'lemopemodv2:tableau_quetes',
                        'properties': {'droite': 'false', 'haut': 'false'}}]}]})
    print(len(PIECES), 'boites')


def apercu(chemin):
    sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'aliments'))
    import rendu
    out = Image.new('RGB', (2700, 900), (52, 58, 70))
    for i, (yaw, pitch) in enumerate(((180, 4), (150, 18), (35, 18))):
        v = rendu.rendre(A, 'item/tableau_quetes', 1300, yaw, pitch).crop((200, 270, 1100, 1170))
        out.paste(v, (i * 900, 0), v)
    out.save(chemin)


if __name__ == '__main__':
    for nom, im in (('poteau', bois('#5b3c20', 8, True)), ('cadre', bois('#6f4a28', 8, False)), ('planches', bois('#7d5733', 8, False)),
                    ('liege', liege()), ('tuiles', tuiles()), ('papier', uni('#efe3c4', 0.04)), ('or', metal('#dba632')), ('fer', metal('#4a4a50')),
                    ('cire', uni('#b02c28', 0.08)), ('ruban', uni('#33559a', 0.08)), ('cuir', bois('#6a3a22', 4, False)),
                    ('encre', uni('#26304c', 0.08)), ('plume', uni('#f4f4f0', 0.05)), ('pierre', uni('#77797f', 0.1))):
        sauver(im, nom)
    images = [(a[0], affiche(a[0], int(a[3] * 2), int(a[4] * 2), a[5])) for a in AFFICHES]
    images += [('enseigne', enseigne(46, 9)), ('blason', blason()), ('verre', verre())]
    sauver(planche(images), 'images')
    panneau()
    ecrire_tout()
    if len(sys.argv) > 1:
        apercu(sys.argv[1])
