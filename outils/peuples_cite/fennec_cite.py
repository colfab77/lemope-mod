"""Fennec de la cite : le Maitre de caravane, marchand et changeur (Comptoir caravanier)."""
import math
import os
import sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'fennecs'))
import commun  # noqa: E402,F401
import matieres  # noqa: E402
import dense2  # noqa: E402
import fennec as F  # noqa: E402
from dragon import box, P  # noqa: E402
from formes import chanfrein, lame  # noqa: E402
from geo import Model  # noqa: E402

VARIANTES = [('sable', 'indigo'), ('rouille', 'ocre'), ('nuit', 'sang'), ('albinos', 'indigo')]
pack = dense2.pack
POSE = {'bras_r': (30, 0, 0, 0, 0, 0), 'avbras_r': (34, 0, 0, 0, 0, 0), 'arme': (-60, 0, 0, 0, 0, 0), 'bras_l': (-6, 0, 0, 0, 0, 0), 'avbras_l': (10, 0, 0, 0, 0, 0), 'torse': (6, 0, 0, 0, 0, 0), 'arme_g': (-25, 0, 0, 0, 0, 0)}


def piece(m, b, x, y, z, e=.9):
    m.cube(b, [x - e / 2, y - e / 2, z], [e, e, .25], 'f_brass', pivot=[x, y, z], rotation=[0, 0, 45])


def faire(v):
    matieres.variante(*VARIANTES[v])
    m = Model('fennec_cite')
    F.corps(m)
    b, t, h = 'bassin', 'torse', 'tete'
    # grand manteau de caravanier ouvert, plis et doublure, ceinture de pieces
    for k, a in enumerate((-150, -118, -86, -54, 54, 86, 118, 150, 180)):
        r = math.radians(a)
        m.segment(b, [math.sin(r) * 2.9, 12.8, .8 - math.cos(r) * 2.4], [math.sin(r) * .28, -1, -math.cos(r) * .28], 10.4 - (k % 2) * .8, 3.0, .5, 'f_cloth' if k % 2 else 'f_cloth_dark')
    m.cube(b, [-1.5, 3.6, -2.5], [3, 9, .4], 'f_veil'); piece(m, b, 0, 5.4, -2.8, 1.4)
    m.cube(b, [-3.4, 11.5, -2.2], [6.8, 1.8, 5.9], 'f_leather'); m.cube(b, [-1, 11.2, -2.6], [2, 2.3, .5], 'f_brass')
    for k in range(6):
        piece(m, b, -2.9 + k * 1.16, 10.9 - (k % 2) * .5, -2.6)
    m.cube(t, [-3.6, 11.8, -2.7], [7.2, 7.8, .7], 'f_cloth'); m.cube(t, [-3.6, 11.8, 2.7], [7.2, 7.8, .7], 'f_cloth'); m.cube(t, [-1.3, 11.8, -3.0], [2.6, 7.4, .5], 'f_veil')
    for k in range(5):
        a = -50 + k * 25
        piece(m, t, math.sin(math.radians(a)) * 2.9, 17.4 - math.cos(math.radians(a)) * 1.5, -3.4, 1.0)
        m.cube(t, [math.sin(math.radians(a)) * 3 - .35, 18.6 - math.cos(math.radians(a)) * .8, -3.2], [.7, .7, .5], 'f_bead')
    for s in (1, -1):
        n, f = 'bras_' + F.cote(s), 'avbras_' + F.cote(s)
        m.mirror_group('man')
        for k in range(3):
            m.segment(n, P(s, 2.4 + k * .5, 20.2 - k * .9, .3), [s, -.35 - k * .15, 0], 3.2, 4.6 - k * .3, .7, ('f_leather', 'f_cloth', 'f_brass')[k] if k < 2 else 'f_strap')
        box(m, f, s, 2.8, 11.6, -.95, 2.4, 3.0, 2.4, 'f_cloth')                         # manches qui s'evasent
        for i, j in ((-1, 0), (1, 0), (0, 1), (0, -1)):
            m.segment(f, P(s, 4 + i * .9, 12.2, .2 + j * .9), [s * i * .45, -1, j * .45], 3.2, 2.2 if j else .4, 2.2 if i else .4, 'f_cloth_dark')
        box(m, f, s, 3.05, 10.5, -.7, 1.9, .5, 1.8, 'f_brass')
        m.mirror_group(None)
        for k in range(3):                                                             # anneaux et pieces aux oreilles
            m.cube('oreille_' + F.cote(s), [s * (1.7 + 2.0 - k * .1) - .5, 25.4 + k * 1.8, -3.5], [1, .6, 1.2], 'f_brass')
    # turban haut a joyau, voile sur la nuque
    m.cube('cou', [-2.5, 19.1, -2.9], [5, 2.0, 4.8], 'f_veil')
    for k in range(4):
        m.cube(h, [-2.95 + k * .1, 24.2 + k * .85, -5.4 + k * .3], [5.9 - k * .5, 1.1, 5.2 - k * .4], ('f_veil', 'f_cloth')[k % 2], pivot=[0, 24.6 + k, -3], rotation=[0, 0, (-7, 7)[k % 2]])
    m.cube(h, [-.8, 25, -6.0], [1.6, 1.8, .6], 'f_brass', pivot=[0, 25.9, -5.7], rotation=[0, 0, 45]); m.cube(h, [-.45, 25.45, -6.3], [.9, .9, .5], 'f_ember')
    m.segment(h, [0, 26.6, -5.2], [.2, 1, .25], 5.4, 1.5, .2, 'f_feather'); F.plan(m, h, -2.8, 18.6, -.3, 5.6, 6.4, 'f_veil', 'south')
    m.segment(h, [1.95, 22.9, -5.3], [.35, 0, -1], .7, 2.2, 2.2, 'f_brass'); m.segment(h, [2.2, 22.9, -6.0], [.35, 0, -1], .3, 1.5, 1.5, 'f_glass')     # loupe d'orfevre
    # bat de caravane : coffre, tapis roules, jarres, tente et lanternes suspendues
    m.bone('hotte', t, [0, 16, 3.4], [12, 0, 0]); q = 'hotte'
    m.cube(q, [-4.6, 11.4, 3.6], [9.2, 5.6, 4.8], 'f_wood'); m.cube(q, [-4.9, 16.6, 3.3], [9.8, 1.4, 5.4], 'f_leather')
    for x in (-3.6, 2.6):
        m.cube(q, [x, 11, 3.4], [1, 7.2, 5.3], 'f_brass')
    m.cube(q, [-.9, 14.2, 8.2], [1.8, 2.2, .6], 'f_brass'); m.cube(q, [-.3, 14.6, 8.7], [.6, 1, .3], 'f_tip')
    for k, (y, z, L, w, mt) in enumerate(((19.1, 5.0, 13, 2.6, 'f_cloth'), (19.1, 7.5, 11, 2.3, 'f_veil'), (21.4, 6.1, 12, 2.5, 'f_leather'))):
        m.segment(q, [-L / 2, y, z], [1, .04 * (k - 1), 0], L, w, w, mt)
        for x in (-L * .3, L * .26):
            m.segment(q, [x, y, z], [1, 0, 0], .8, w + .3, w + .3, 'f_rope')
    for s in (1, -1):                                                                  # mats et lanternes
        m.segment(q, P(s, 4.6, 12, 6), [s * .16, 1, 0], 17, .7, .7, 'f_wood')
        m.segment(q, P(s, 7.2, 28.4, 6), [s, .12, -.2], 3.6, .6, .6, 'f_wood')
        x = s * 10.2
        m.segment(q, [x, 28.6, 5.4], [0, -1, 0], 2.4 + (s > 0) * 1.6, .25, .25, 'f_iron'); y = 26.2 - (s > 0) * 1.6
        m.cube(q, [x - 1.3, y - .6, 4.1], [2.6, .6, 2.6], 'f_brass'); m.cube(q, [x - .9, y - 3, 4.5], [1.8, 2.4, 1.8], 'f_ember'); m.cube(q, [x - 1.3, y - 3.5, 4.1], [2.6, .6, 2.6], 'f_brass')
        m.cube(q, [x - .4, y - 4.6, 5], [.8, 1.1, .8], 'f_bead')
    for x, y, e in ((-6.1, 11.2, 1), (5.9, 11.8, .85)):                                # jarres
        m.cube(q, [x - 1.5 * e, y, 4.6], [3 * e, 3.6 * e, 3 * e], 'f_bone'); m.cube(q, [x - .9 * e, y + 3.6 * e, 5.2], [1.8 * e, 1.1 * e, 1.8 * e], 'f_bone'); m.cube(q, [x - 1.2 * e, y + 4.6 * e, 4.9], [2.4 * e, .5, 2.4 * e], 'f_rope')
    m.segment(q, [-7.0, 27.4, 6], [1, -.0, 0], 14, .25, .25, 'f_rope')
    for k in range(7):
        m.segment(q, [-6 + k * 2, 27.3, 6], [.05, -1, .1], 2.6 - k % 2 * .7, 1.5, .15, ('f_cloth', 'f_veil', 'f_ember')[k % 3])
    # balance d'or (main droite), bourse qui deborde (main gauche)
    a, x = 'arme', -4.0
    m.segment(a, [x, 5, .2], [0, 1, 0], 15, .8, .8, 'f_brass'); m.cube(a, [x - .7, 19.4, -.5], [1.4, 1.4, 1.4], 'f_ember', pivot=[x, 20, .2], rotation=[45, 0, 45])
    for s in (1, -1):
        _, f = m.segment(a, [x, 18.6, .2], [s, .16 * s, 0], 4.6, .6, .6, 'f_brass')
        for i, j in ((-1, 0), (1, 0), (0, 1), (0, -1)):
            m.segment(a, f, [i * .3, -1, j * .3], 4.6, .18, .18, 'f_rope')
        m.cube(a, [f[0] - 1.8, f[1] - 5.0, f[2] - 1.8], [3.6, .6, 3.6], 'f_brass')
        for k in range(3 if s > 0 else 1):
            m.cube(a, [f[0] - .9 + k % 2 * .6, f[1] - 4.4 + k * .4, f[2] - .8 + k * .2], [1.3, .4, 1.3], 'f_brass') if s > 0 else m.cube(a, [f[0] - .7, f[1] - 4.4, f[2] - .7], [1.4, 1.4, 1.4], 'f_glass')
    g = 'arme_g'
    m.cube(g, [2.5, 5, -1.2], [3.0, 3.4, 3.0], 'f_leather'); m.cube(g, [2.9, 8.2, -.8], [2.2, .8, 2.2], 'f_rope')
    for k in range(4):
        m.cube(g, [2.9 + k % 2 * 1.1, 8.9 + k // 2 * .3, -.7 + k // 2 * 1.1], [1, .4, 1], 'f_brass')
    return chanfrein(m)
