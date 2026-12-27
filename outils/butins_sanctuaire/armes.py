"""Griffes d'Igrogne, Aiguillon de Beezdardar et arc du Geant, en volume (meme methode que le baton du necromancien).

Usage (depuis la racine) :
    python3 outils/butins_sanctuaire/armes.py                 ecrit les trois armes dans le mod
    python3 outils/butins_sanctuaire/armes.py --planche X.png planche a montrer
"""
import importlib.util
import json
import math
import os
import sys

import numpy as np

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path = [p for p in sys.path if os.path.abspath(p or '.') != ICI]
_s = importlib.util.spec_from_file_location('baton_necro', os.path.join(ICI, '..', 'necromancie', 'baton.py'))
B = importlib.util.module_from_spec(_s)
_s.loader.exec_module(B)
C, armes, texture, dense2, pointe = B.C, B.armes, B.texture, B.dense2, B.pointe
noise2 = texture.noise2

_avant = texture.paint_face
COULEURS = {'t_pelage': (218, 128, 24), 't_creme': (232, 206, 142), 't_raye': (44, 26, 16), 't_croc': (240, 230, 202), 't_gencive': (160, 54, 46),
            't_or': (226, 172, 48), 't_racine': (168, 112, 32), 't_oeil': (150, 255, 90),
            'b_noir': (40, 28, 20), 'b_jaune': (240, 176, 30), 'b_dard': (70, 40, 20), 'b_venin': (130, 230, 60), 'b_aile': (190, 226, 236), 'b_barbe': (206, 160, 84)}
for _n, _c in COULEURS.items():
    texture.PAL[_n] = _c
    dense2.FIN[_n] = 4


def paint_face(img, glow, c, f, u, v, w, h):
    if c.mat not in COULEURS:
        return _avant(img, glow, c, f, u, v, w, h)
    mat = c.mat
    yy, xx = np.mgrid[0:h, 0:w]
    gy = yy / max(1, h - 1)
    cote = f not in ('up', 'down')
    n1, n2 = noise2(w, h, c.seed * 13 + 1, 5), noise2(w, h, c.seed * 7 + 3, 2)
    col = np.ones((h, w, 3)) * np.array(COULEURS[mat], float)
    ombre = np.ones((h, w)) * {'up': 1.12, 'down': 0.68}.get(f, 1.0) + (n1 - 0.5) * 0.16
    e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    lum = np.zeros((h, w), bool)
    k, n = getattr(c, 'etage', (0, 1))
    t = np.clip((k + (1 - gy if cote else 0.5)) / n, 0, 1)
    if mat == 't_pelage':
        # poils, et rayures de tigre qui s'effilent
        ombre += (n2 - 0.5) * 0.3 + (0.08 - 0.16 * gy) * cote
        ray = (np.sin(yy * 0.95 + np.sin(xx * 0.5 + c.seed) * 1.3 + c.seed) > 0.72)
        col[ray] = COULEURS['t_raye']
    elif mat == 't_creme':
        ombre += (n2 - 0.5) * 0.3
    elif mat == 't_croc':
        # ivoire jauni a la racine, blanc a la pointe, une fine cannelure
        a, b = np.array((206, 160, 96.)), np.array((255, 252, 240.))
        col = a + (b - a) * (np.clip(t * 2.2, 0, 1)[..., None])
        if cote and f in ('east', 'west') and w >= 5:
            ombre[:, w // 2] -= 0.16
        ombre[(n2 > 0.88) & (t < 0.5)] -= 0.25
    elif mat in ('t_or', 't_racine'):
        ombre += np.where((yy + xx) % 6 == 0, -0.25, np.where((yy + xx) % 6 == 1, 0.2, 0))
        ombre[e == 0] += 0.12
    elif mat == 'b_jaune':
        ombre += (n2 - 0.5) * 0.24
        ombre[e == 0] -= 0.12
    elif mat == 'b_noir':
        ombre += np.where(yy == 0, 0.7, 0) + (n2 - 0.5) * 0.3
    elif mat == 'b_dard':
        a, b = np.array((66, 34, 16.)), np.array((250, 214, 120.))
        col = a + (b - a) * (t ** 1.3)[..., None]
        ombre[e == 0] += 0.18
    elif mat == 'b_barbe':
        ombre += 0.15 - 0.3 * gy
    elif mat == 'b_venin':
        col = np.array((70, 180, 30.)) + (np.array((224, 255, 130.)) - np.array((70, 180, 30.))) * np.floor(n1[..., None] * 5) / 5
        ombre[:] = 1
        lum[:] = True
    elif mat == 't_oeil':
        ombre[:] = 1
        lum[:] = True
    elif mat == 'b_aile':
        ombre += np.where((xx + 2 * yy) % 7 == 0, -0.35, 0.05)
        ombre[e == 0] -= 0.4
    col = np.clip(col * ombre[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = 255
    if lum.any():
        glow[v:v + h, u:u + w][lum] = np.concatenate([col, np.full((h, w, 1), 255.)], 2)[lum]


texture.paint_face = paint_face


def griffes():
    """La patte de l'Igrogne montee en gantelet : une poignee, une patte de tigre, quatre crocs de sabre en eventail."""
    a = armes.Forge('griffes')
    # poignee en racine doree, queue de tigre au talon
    a.axe(-2.8, 5.6, 0.95, 't_raye')
    for i in range(5):
        a.bloc(-2.5 + i * 1.05, 0.55, 1.12, 't_racine')
    a.bloc(-3.3, 0.7, 1.6, 't_or')
    n0 = len(a.m.bones[0].cubes)
    pointe(a, (-3.2, 0), 190, 6.4, 1.05, 't_pelage', n=8, courbe=-100, plat=0.95, fin=0.8)
    for c in a.m.bones[0].cubes[n0 + 6:]:
        c.mat = 't_raye'
    # la patte : dos raye, coussinets creme, touffes
    a.cube(-1.7, 2.8, -2.7, 3.4, 1.5, 5.4, 't_pelage')
    a.cube(-2.0, 3.9, -3.4, 4.0, 3.0, 6.8, 't_pelage')
    a.cube(-1.6, 6.5, -3.0, 3.2, 0.9, 6.0, 't_pelage')
    for s in (-1, 1):
        for y, L in ((3.4, 1.7), (4.4, 2.0), (5.4, 1.6)):
            pointe(a, (y, s * 3.1), s * 128, L, 1.5, 't_creme', n=3, courbe=s * 26, plat=1.7, fin=0.3)
    for s in (-1, 1):
        a.cube(s * 2.02 - 0.2, 4.2, -1.3, 0.4, 1.7, 2.6, 't_or')
        a.cube(s * 2.2 - 0.18, 4.55, -0.65, 0.36, 1.0, 1.3, 't_oeil')
    a.cube(-2.15, 3.55, -3.55, 4.3, 0.5, 7.1, 't_or')
    # quatre doigts, chacun son croc, en eventail
    for i, (z, ang, L) in enumerate(((-2.75, -20, 8.6), (-0.95, -6, 10.8), (0.95, 8, 10.8), (2.75, 22, 8.8))):
        x = (-0.35, 0.35)[i % 2]
        a.cube(x - 1.15, 6.1, z - 0.88, 2.3, 2.2, 1.76, 't_pelage', rot=(ang, 0, 0), piv=(0, 6.4, z))
        a.cube(x - 0.95, 7.9, z - 0.74, 1.9, 0.6, 1.48, 't_gencive', rot=(ang, 0, 0), piv=(0, 6.4, z))
        r = math.radians(ang)
        n0 = len(a.m.bones[0].cubes)
        pointe(a, (6.4 + math.cos(r) * 1.7, z + math.sin(r) * 1.7), ang, L, 1.45, 't_croc', n=9, courbe=-46, plat=0.7, fin=0.1)
        for c in a.m.bones[0].cubes[n0:]:
            c.origin[0] += x
    return a.m


def aiguillon():
    """Le Beezdardar entier en epee : abdomen raye en garde, quatre ailes, mandibules, et le dard en grande lame barbelee."""
    a = armes.Forge('aiguillon')
    a.axe(-4.4, 7.2, 1.0, 'b_noir')
    for i in range(6):
        a.bloc(-4.0 + i * 1.1, 0.6, 1.2, 't_racine')
    # pommeau : une goutte de venin prise dans des griffes
    a.bloc(-5.3, 1.1, 1.7, 't_or')
    a.bloc(-7.0, 1.9, 1.35, 'b_venin')
    for s in (-1, 1):
        pointe(a, (-5.0, s * 0.9), s * 150, 3.4, 0.7, 't_or', n=5, courbe=s * 70, plat=0.8, fin=0.2)
    # abdomen raye, plus large au milieu
    for i, (y, s, h) in enumerate(((2.7, 3.0, 0.9), (3.5, 4.4, 1.1), (4.5, 5.4, 1.2), (5.6, 5.6, 1.2), (6.7, 4.9, 1.1), (7.7, 3.9, 1.0), (8.6, 2.9, 0.9))):
        m = ('b_noir', 'b_jaune')[i % 2]
        a.cube(-s * 0.36, y, -s / 2, s * 0.72, h, s, m)
        a.cube(-s * 0.25, y + 0.05, -s * 0.6, s * 0.5, h - 0.1, s * 1.2, m)
        a.cube(-s * 0.43, y + 0.1, -s * 0.3, s * 0.86, h - 0.2, s * 0.6, m)
    for s in (-1, 1):
        # la poche de venin, sertie d'or
        a.cube(s * 2.35 - 0.25, 5.0, -1.2, 0.5, 2.4, 2.4, 't_or', rot=(45, 0, 0))
        a.cube(s * 2.6 - 0.3, 5.4, -0.8, 0.6, 1.6, 1.6, 'b_venin', rot=(45, 0, 0))
        # deux paires d'ailes, nervurees
        for ang, L, y, l in ((50, 11.0, 6.4, 3.3), (82, 8.2, 4.6, 2.6)):
            pointe(a, (y, s * 2.2), s * ang, L, l, 'b_aile', n=7, courbe=s * -18, plat=0.09, fin=0.35)
            pointe(a, (y, s * 2.2), s * (ang - 6), L * 0.98, 0.5, 'b_noir', n=7, courbe=s * -18, plat=0.9, fin=0.4)
            pointe(a, (y, s * 2.4), s * (ang + 8), L * 0.7, 0.3, 'b_noir', n=5, courbe=s * -10, plat=1.3, fin=0.4)
        # mandibules autour de la lame
        pointe(a, (8.6, s * 1.5), s * 48, 7.0, 1.35, 'b_noir', n=8, courbe=-s * 82, plat=0.8, fin=0.14)
        pointe(a, (9.4, s * 2.4), s * 95, 1.7, 0.6, 'b_jaune', n=3, courbe=-s * 40, plat=0.8, fin=0.2)
    # la lame : un dard large, une arete au milieu, une veine de venin
    y, n, L = 9.0, 13, 21.0
    for k in range(n):
        t = k / (n - 1)
        l = (2.5 + 1.5 * math.sin(min(1, t * 2.6) * math.pi)) * (1 - t) ** 0.62 + 0.28
        h = L / n
        z = -1.5 * t ** 2
        a.cube(-0.36 * (1 - t * 0.6), y, z - l / 2, 0.72 * (1 - t * 0.6), h * 1.08, l, 'b_dard', etage=(k, n))
        a.cube(-0.62 * (1 - t * 0.7), y, z - l * 0.2, 1.24 * (1 - t * 0.7), h * 1.08, l * 0.4, 'b_venin' if k < 8 else 'b_dard', etage=(k, n))
        # barbes en dents de scie, tournees vers la garde
        if 1 < k < n - 2:
            for s in (-1, 1):
                pointe(a, (y + h * 0.8, z + s * l * 0.42), s * 138, 2.1 * (1 - t * 0.6), 0.95 * (1 - t * 0.5), 'b_barbe', n=3, courbe=s * -26, plat=0.5, fin=0.2)
        y += h
    return a.m


def lance():
    """Le Beezdardar en lance-dards : une hampe de racine doree, l'abdomen raye en tete, quatre ailes, et le dard pret a partir."""
    a = armes.Forge('lance')
    # hampe nervuree, ligaturee a la prise
    y, k = -17.0, 0
    while y < 9.5:
        e = 1.0 + 0.10 * math.sin(k * 1.3)
        a.cube(-e / 2, y, -e / 2, e, 1.6, e, 't_racine', rot=(0, 45 * (k % 2), 0), piv=(0, y, 0))
        y += 1.5
        k += 1
    for i in range(5):
        a.bloc(-2.6 + i * 1.1, 0.7, 1.35, 'b_noir')
    for y in (-3.4, 3.2, 8.2):
        a.bloc(y, 0.7, 1.75, 't_or')
    # talon : goutte de venin dans des griffes d'or
    a.bloc(-17.6, 0.9, 1.6, 't_or')
    a.bloc(-19.2, 1.8, 1.25, 'b_venin')
    for s in (-1, 1):
        pointe(a, (-17.4, s * 0.8), s * 152, 3.6, 0.7, 't_or', n=5, courbe=s * 70, plat=0.8, fin=0.2)
    # deux dards de rechange sangles sur la hampe
    for s in (-1, 1):
        pointe(a, (3.9, s * 1.15), s * 5, 4.8, 0.95, 'b_dard', n=5, courbe=-s * 8, plat=0.7, fin=0.12)
        a.cube(-0.6, 4.6, s * 1.0 - 0.6, 1.2, 0.5, 1.2, 'b_noir')
    # l'abdomen raye, en tete
    for i, (y, s, h) in enumerate(((9.0, 2.4, 0.8), (9.7, 3.4, 1.0), (10.6, 4.2, 1.1), (11.6, 4.3, 1.1), (12.6, 3.7, 1.0), (13.5, 2.8, 0.9))):
        m = ('b_noir', 'b_jaune')[i % 2]
        a.cube(-s * 0.36, y, -s / 2, s * 0.72, h, s, m)
        a.cube(-s * 0.25, y + 0.05, -s * 0.6, s * 0.5, h - 0.1, s * 1.2, m)
        a.cube(-s * 0.43, y + 0.1, -s * 0.3, s * 0.86, h - 0.2, s * 0.6, m)
    for s in (-1, 1):
        a.cube(s * 1.8 - 0.2, 10.6, -0.95, 0.4, 1.9, 1.9, 't_or', rot=(45, 0, 0))
        a.cube(s * 2.0 - 0.25, 10.9, -0.65, 0.5, 1.3, 1.3, 'b_venin', rot=(45, 0, 0))
        for ang, L, y, l in ((128, 8.6, 11.6, 2.6), (104, 6.6, 10.4, 2.0)):       # ailes rabattues vers la main, comme en vol
            pointe(a, (y, s * 1.8), s * ang, L, l, 'b_aile', n=6, courbe=s * 16, plat=0.09, fin=0.35)
            pointe(a, (y, s * 1.8), s * (ang + 6), L * 0.98, 0.42, 'b_noir', n=6, courbe=s * 16, plat=0.9, fin=0.4)
        # les mandibules tiennent le dard
        pointe(a, (13.6, s * 1.1), s * 46, 6.2, 1.1, 'b_noir', n=8, courbe=-s * 84, plat=0.8, fin=0.14)
    # le dard, large et barbele
    y, n, L = 14.0, 11, 15.0
    for k in range(n):
        t = k / (n - 1)
        l = (1.9 + 1.2 * math.sin(min(1, t * 2.4) * math.pi)) * (1 - t) ** 0.62 + 0.26
        h = L / n
        a.cube(-0.34 * (1 - t * 0.6), y, -l / 2, 0.68 * (1 - t * 0.6), h * 1.08, l, 'b_dard', etage=(k, n))
        a.cube(-0.55 * (1 - t * 0.7), y, -l * 0.2, 1.1 * (1 - t * 0.7), h * 1.08, l * 0.4, 'b_venin' if k < 7 else 'b_dard', etage=(k, n))
        if 1 < k < n - 2:
            for s in (-1, 1):
                pointe(a, (y + h * 0.8, s * l * 0.42), s * 138, 1.7 * (1 - t * 0.6), 0.8 * (1 - t * 0.5), 'b_barbe', n=3, courbe=s * -26, plat=0.5, fin=0.2)
        y += h
    return a.m


def dard():
    """Le dard lance : pointe vers le haut du dessin, deux petites ailes au bout."""
    a = armes.Forge('dard')
    n, L, y = 8, 9.0, -3.0
    for k in range(n):
        t = k / (n - 1)
        e = 1.5 * (1 - t) ** 0.7 + 0.2
        a.cube(-e / 2, y, -e / 2, e, L / n * 1.08, e, 'b_dard', etage=(k, n))
        a.cube(-e * 0.6, y, -e * 0.2, e * 1.2, L / n * 1.08, e * 0.4, 'b_venin' if k < 5 else 'b_dard', etage=(k, n))
        y += L / n
    a.bloc(-4.0, 1.1, 1.9, 'b_jaune')
    a.bloc(-4.9, 1.0, 1.4, 'b_noir')
    for s in (-1, 1):
        pointe(a, (-3.6, s * 0.7), s * 140, 4.2, 1.5, 'b_aile', n=4, plat=0.1, fin=0.4)
    return a.m


def chaine():
    """Un maillon des chaines de l'arc d'os : un petit os, centre, debout."""
    a = armes.Forge('chaine')
    a.bloc(-2.4, 4.8, 0.85, 'n_os')
    a.bloc(-0.4, 0.8, 1.15, 'n_vieux')
    for y in (-3.0, 2.0):
        for s in (-1, 1):
            a.cube(-0.6, y, s * 0.62 - 0.6, 1.2, 1.0, 1.2, 'n_os')
    return a.m


def pieu():
    """Le pieu qui retient une chaine : une griffe d'os sortie de terre, courbee vers la proie (+Z)."""
    a = armes.Forge('pieu')
    pointe(a, (-3.0, -1.6), -14, 15.0, 2.8, 'n_os', n=9, courbe=64, plat=0.8, fin=0.16)
    for y, e in ((0.6, 3.0), (3.4, 2.7)):
        a.cube(-e / 2, y, -1.9 - e / 2, e, 0.8, e, 'n_vieux')
    for s in (-1, 1):
        pointe(a, (-1.6, s * 1.4 - 1.4), s * 38, 5.0, 1.5, 'n_vieux', n=4, courbe=-s * 20, plat=0.8, fin=0.2)
    return a.m


IMAGES_ARC = 6


def arc(tension=0.0):
    """L'arc du Geant : son crane sur la poignee, deux cotes d'ogre pour branches, une corde de sang. L'avant est vers -Z."""
    a = armes.Forge('arc')
    AV = -3.2
    a.axe(-2.6, 5.2, 1.2, 'n_noir', prof=1.5)
    for c in a.m.bones[0].cubes:
        c.origin[2] += AV
    for i in range(5):
        a.cube(-0.72, -2.3 + i * 0.98, AV - 0.88, 1.44, 0.6, 1.76, 'n_cuir', rot=(6, 0, 0))
    # crane du Geant, de profil vers l'avant
    y0, z0 = 0.0, AV - 1.6
    a.cube(-1.55, y0 - 1.0, z0 - 1.9, 3.1, 3.3, 3.0, 'n_os')
    a.cube(-1.3, y0 + 2.0, z0 - 1.5, 2.6, 0.7, 2.3, 'n_vieux')
    a.cube(-1.15, y0 - 2.3, z0 - 2.3, 2.3, 1.5, 2.4, 'n_os')
    a.cube(-1.0, y0 - 3.1, z0 - 1.8, 2.0, 0.7, 1.9, 'n_vieux', rot=(-14, 0, 0))
    a.cube(-1.75, y0 + 1.15, z0 - 2.15, 3.5, 0.6, 1.5, 'n_vieux')
    for s in (-1, 1):
        a.cube(s * 1.42 - 0.28, y0 - 0.1, z0 - 1.6, 0.56, 1.2, 1.3, 'n_noir')
        a.cube(s * 1.6 - 0.2, y0 + 0.15, z0 - 1.35, 0.4, 0.7, 0.8, 'n_oeil')
        a.cube(s * 0.75 - 0.42, y0 - 0.1, z0 - 2.02, 0.84, 1.0, 0.3, 'n_noir')
        a.cube(s * 0.75 - 0.25, y0 + 0.1, z0 - 2.15, 0.5, 0.6, 0.3, 'n_oeil')
        for i in range(2):
            a.cube(s * (0.3 + 0.55 * i) - 0.17, y0 - 2.75, z0 - 2.42, 0.34, 0.62, 0.34, 'n_os')
    # branches : deux cotes qui se plient avec la tension
    bouts = []
    for s in (-1, 1):
        y, z, n, L = s * 2.2, AV, 13, 17.2
        ang, courbe = -30 + 6 * tension, 62 + 40 * tension
        for k in range(n):
            t = k / (n - 1)
            l = 2.5 * (1 - 0.66 * t)
            h = L / n
            # angle : 0 = le long de la branche, positif = vers la corde ; le bout repart vers l'avant
            g = ang + courbe * min(t, 0.72) / 0.72 - (90 * (t - 0.72) / 0.28 if t > 0.72 else 0)
            r = math.radians(g)
            rot = (g if s > 0 else 180 - g, 0, 0)
            a.cube(-l * 0.31, y, z - l / 2, l * 0.62, h * 1.15, l, 'n_os' if k % 3 else 'n_vieux', rot=rot, piv=(0, y, z))
            a.cube(-l * 0.4, y, z - l * 0.24, l * 0.8, h * 0.7, l * 0.48, 'n_vieux', rot=rot, piv=(0, y, z))
            if k in (1, 3, 5, 7):
                # eperons sur le dos de la branche
                pointe(a, (y + s * h * 0.5, z - l * 0.35), (g - 62) if s > 0 else 180 - (g - 62), 3.9 - 0.4 * k, 1.05 - 0.06 * k, 'n_eperon', n=4,
                       courbe=s * 40, plat=0.7, fin=0.15)
            if k in (2, 6):
                a.cube(-l * 0.5, y, z - l * 0.6, l, h * 0.75, l * 1.2, 'n_noir', rot=rot, piv=(0, y, z))
                a.cube(-l * 0.56, y + s * 0.0, z - l * 0.2, l * 1.12, h * 0.55, l * 0.4, 'n_orbe', rot=rot, piv=(0, y, z))
            if k == 9:
                bouts.append((y, z + l * 0.45))
            y, z = y + s * math.cos(r) * h, z + math.sin(r) * h
        pointe(a, (y, z), (-50 if s > 0 else 230), 3.0, 0.8, 'n_corne', n=4, courbe=s * -50, plat=0.7, fin=0.12)
    # la corde
    yb, zb = bouts[1]
    noeud = zb + 9.0 * tension
    for s in (-1, 1):
        L = math.hypot(yb, noeud - zb)
        g = math.degrees(math.atan2(noeud - zb, yb))
        y, z = s * yb, zb
        a.cube(-0.16, y, z - 0.16, 0.32, L, 0.32, 'n_orbe', rot=(180 - g if s > 0 else g, 0, 0), piv=(0, y, z))
    if tension > 0:
        # la fleche d'os
        a.cube(-0.25, -0.25 + 0.0, AV - 6.6 + 9.0 * tension, 0.5, 0.5, noeud - (AV - 6.6 + 9.0 * tension), 'n_os')
        t0 = AV - 6.6 + 9.0 * tension
        for r in (0, 90):
            a.cube(-0.16, -0.85, t0 - 1.0, 0.32, 1.7, 1.4, 'n_orbe', rot=(0, 0, r), piv=(0, 0, t0))
            a.cube(-0.12, -1.0, noeud - 2.6, 0.24, 2.0, 2.0, 'n_corne', rot=(0, 0, r), piv=(0, 0, noeud))
        a.cube(-0.3, -0.3, t0 - 1.9, 0.6, 0.6, 1.0, 'n_orbe', rot=(0, 0, 45), piv=(0, 0, t0))
    return a.m


ARMES = {'griffes_igrogne': (griffes, (0, 0.8, 0.46)), 'lance_beezdardar': (lance, (0, 0.8, 0.42)), 'aiguillon_beezdardar': (aiguillon, (0, 0.8, 0.46))}


def ecrire():
    for nom, (f, main) in ARMES.items():
        m = f()
        C.piece(nom, m, C.en_main)
        C.modele_objet(nom, m, main)
        chemin = os.path.join(C.A, 'models/item/%s.json' % nom)
        with open(chemin, encoding='utf-8') as fh:
            d = json.load(fh)
        C.ecrire('models/item/%s.json' % nom, d, indent=1)
    for nom, f in (('dard_lance', dard), ('chaine_os', chaine), ('pieu_os', pieu)):     # dessines par leurs entites
        C.piece(nom, f(), C.en_main)
    # l'arc : une piece par degre de tension (chevalier/client/RenduPiece choisit), tenu comme l'arc de Minecraft
    for i in range(IMAGES_ARC):
        m = arc(i / (IMAGES_ARC - 1))
        C.piece('arc_os' + ('_%d' % i if i else ''), m, C.en_main)
        if i == 0:
            C.modele_objet('arc_os', m, (0, 0.8, 0.42))
    with open(os.path.join(C.A, 'models/item/arc_os.json'), encoding='utf-8') as fh:
        d = json.load(fh)
    for vue, r, t, e in (('thirdperson_righthand', [-80, 260, -85], [-1, -2, 2.5], 0.62), ('thirdperson_lefthand', [-80, -280, 85], [-1, -2, 2.5], 0.62),
                         ('firstperson_righthand', [0, -90, -20], [1.13, 3.2, 1.13], 0.46), ('firstperson_lefthand', [0, 90, 20], [1.13, 3.2, 1.13], 0.46)):
        d['display'][vue] = {'rotation': r, 'translation': t, 'scale': [e] * 3}
    C.ecrire('models/item/arc_os.json', d, indent=1)


def planche(sortie):
    from PIL import Image, ImageDraw
    import planche as P
    vues = (("Lance-dard de Beezdardar", lance, ((90, 0), (45, 0))), ("Le dard tiré", dard, ((90, 0),)), ("Maillon", chaine, ((45, 0),)), ("Pieu", pieu, ((90, 0),)), ("L'épée validée", aiguillon, ((90, 0),)))
    vues = vues if '--lance' in sys.argv else (("Aiguillon de Beezdardar", aiguillon, ((90, 0), (40, 0))), ("Arc du Geant", arc, ((90, 0), (90, 1), (45, 0.6))),
            ("Griffes d'Igrogne", griffes, ((90, 0),)))
    out = Image.new('RGB', (440 * sum(len(v[2]) for v in vues), 1000), P.FOND)
    d = ImageDraw.Draw(out)
    x = 0
    for t, f, l in vues:
        d.text((x + 30, 26), t.replace('Geant', 'Géant'), fill=P.TITRE, font=P.A.police(36))
        for yaw, tension in l:
            m = f(tension) if f is arc else f()
            img, gl = P.voir.peint(m, 4)
            out.paste(P.render(P.voir.quads(m), [img], (430, 880), yaw, -6, glow_textures=[gl], bg=P.FOND)[0], (x + 5, 100))
            x += 440
        print(t, sum(len(b.cubes) for b in m.bones), 'cubes')
    out.save(sortie)


if __name__ == '__main__':
    if '--planche' in sys.argv:
        planche(sys.argv[sys.argv.index('--planche') + 1])
    else:
        ecrire()
