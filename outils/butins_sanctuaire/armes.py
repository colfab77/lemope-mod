"""Griffes d'Igrogne et Aiguillon de Beezdardar, en volume (meme methode que le baton du necromancien).

Usage (depuis la racine) :
    python3 outils/butins_sanctuaire/armes.py                 ecrit les deux armes dans le mod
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
            'b_noir': (40, 28, 20), 'b_jaune': (240, 176, 30), 'b_dard': (70, 40, 20), 'b_venin': (130, 230, 60), 'b_aile': (190, 226, 236)}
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
        if cote and w >= 5:
            veine = np.abs(xx - w // 2) < 1
            col[veine] = COULEURS['b_venin']
            lum |= veine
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
    """L'abdomen du Beezdardar en garde, son dard en lame, une poche de venin au milieu."""
    a = armes.Forge('aiguillon')
    a.axe(-3.4, 6.2, 0.95, 'b_noir')
    for i in range(5):
        a.bloc(-3.0 + i * 1.1, 0.55, 1.14, 't_racine')
    a.bloc(-4.3, 1.1, 1.5, 't_or')
    a.bloc(-5.0, 0.8, 0.95, 'b_venin')
    # abdomen raye
    for i, (y, s, h) in enumerate(((2.8, 2.6, 0.9), (3.6, 3.5, 1.0), (4.5, 4.0, 1.1), (5.5, 3.8, 1.0), (6.4, 3.1, 1.0), (7.3, 2.3, 0.9))):
        a.cube(-s * 0.4, y, -s / 2, s * 0.8, h, s, ('b_noir', 'b_jaune')[i % 2])
        a.cube(-s * 0.29, y + 0.05, -s * 0.6, s * 0.58, h - 0.1, s * 1.2, ('b_noir', 'b_jaune')[i % 2])
    for s in (-1, 1):
        a.cube(s * 1.6 - 0.3, 4.6, -0.75, 0.6, 1.5, 1.5, 'b_venin', rot=(45, 0, 0))
        # ailes en garde
        for ang, L, y in ((62, 6.4, 4.6), (92, 4.8, 3.6)):
            pointe(a, (y, s * 1.7), s * ang, L, 2.3, 'b_aile', n=4, plat=0.12, fin=0.5)
            a.cube(-0.2, y, s * 1.8 - 0.16, 0.4, L * 0.92, 0.32, 'b_noir', rot=(s * ang, 0, 0), piv=(0, y, s * 1.8))
        # crochets autour du dard
        pointe(a, (7.9, s * 0.9), s * 36, 4.0, 0.75, 'b_noir', n=5, courbe=-s * 60, plat=0.8, fin=0.2)
    # le dard, avec ses barbes
    pointe(a, (8.0, 0), 4, 14.5, 1.9, 'b_dard', n=12, courbe=-16, plat=0.5, fin=0.08)
    for i in range(4):
        y = 10.6 + i * 2.1
        for s in (-1, 1):
            pointe(a, (y, s * (0.72 - i * 0.12) + 0.25), s * 142, 1.5 - i * 0.18, 0.5, 'b_dard', n=2, courbe=s * 20, plat=0.6, fin=0.4)
    return a.m


ARMES = {'griffes_igrogne': (griffes, (0, 0.8, 0.46)), 'aiguillon_beezdardar': (aiguillon, (0, 0.8, 0.46))}


def ecrire():
    for nom, (f, main) in ARMES.items():
        m = f()
        C.piece(nom, m, C.en_main)
        C.modele_objet(nom, m, main)
        chemin = os.path.join(C.A, 'models/item/%s.json' % nom)
        with open(chemin, encoding='utf-8') as fh:
            d = json.load(fh)
        C.ecrire('models/item/%s.json' % nom, d, indent=1)


def planche(sortie):
    from PIL import Image, ImageDraw
    import planche as P
    out = Image.new('RGB', (1800, 900), P.FOND)
    d = ImageDraw.Draw(out)
    for j, (f, t) in enumerate(((griffes, "Griffes d'Igrogne"), (aiguillon, 'Aiguillon de Beezdardar'))):
        m = f()
        img, gl = P.voir.peint(m, 4)
        q = P.voir.quads(m)
        print(t, sum(len(b.cubes) for b in m.bones), 'cubes')
        for i, yaw in enumerate((90, 40)):
            out.paste(P.render(q, [img], (440, 780), yaw, -6, glow_textures=[gl], bg=P.FOND)[0], (j * 900 + i * 445, 100))
        d.text((j * 900 + 30, 26), t, fill=P.TITRE, font=P.A.police(36))
    out.save(sortie)


if __name__ == '__main__':
    if '--planche' in sys.argv:
        planche(sys.argv[sys.argv.index('--planche') + 1])
    else:
        ecrire()
