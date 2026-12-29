"""Porcin de la cite : le Maitre fumeur, boucher et sonneur d'alarme (Fumoir et halle de guerre)."""
import math
import os
import sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'porcins'))
import outils_porcins  # noqa: E402,F401
import matieres_porcins as MP  # noqa: E402
import dense2  # noqa: E402
import porcin as C  # noqa: E402
from dragon import box, P  # noqa: E402
from formes import chanfrein  # noqa: E402
from geo import Model  # noqa: E402

VARIANTES = ['brun', 'gris', 'roux', 'suie']
pack = dense2.pack
POSE = {'bras_r': (6, 0, 0, 0, 0, 0), 'avbras_r': (20, 0, 0, 0, 0, 0), 'arme': (-30, 0, 0, 0, 0, 0), 'bras_l': (10, 0, 0, 0, 0, 0), 'avbras_l': (18, 0, 0, 0, 0, 0), 'arme_g': (-46, 0, 0, 0, 0, 0)}


def jambon(m, b, p, e=1.0, os_=True):
    x, y, z = p
    m.segment(b, [x, y, z], [0, -1, 0], 2 * e, .5, .5, 'f_rope')
    if os_:
        m.segment(b, [x, y - 1.4 * e, z], [0, -1, 0], 2 * e, .9 * e, .9 * e, 'f_bone')
    m.segment(b, [x, y - 3 * e, z], [0, -1, .05], 2 * e, 2.0 * e, 1.8 * e, 'p_flesh'); m.segment(b, [x, y - 4.6 * e, z], [0, -1, .05], 3.4 * e, 3.4 * e, 2.6 * e, 'p_flesh'); m.segment(b, [x, y - 7.8 * e, z], [0, -1, .05], 1 * e, 2.4 * e, 1.8 * e, 'p_flesh')


def chapelet(m, b, p, n, d, e=1.0):
    x, y, z = p
    for k in range(n):
        u = (k + .5) / n * 2 - 1
        m.segment(b, [x + u * d - .9 * e, y - (1 - u * u) * 3.4, z], [1, -u * -3.4 / d * 1.0, 0], 2.1 * e, 1.3 * e, 1.3 * e, 'p_flesh')


def faire(v):
    MP.variante(VARIANTES[v])
    ech, k, voute, ventre, defenses = 1.50, 1.36, -12, 1.5, 1.1
    m = Model('porcin_cite')
    d = C.corps(m, k, voute, ventre, defenses)
    ax = d['ax']
    b, t, h = 'bassin', 'torse', 'tete'
    # tablier de peau tachee, ceinture de couteaux
    C.ceinture(m, k); C.pagne(m, 11.6, 6.2, 7.4 * k); C.bottes(m, k); C.brassards(m, ax)
    m.cube(b, [-3.6, 3.4, -4.4], [7.2, 8.6, .6], 'p_hide'); m.cube(t, [-3.4, 12.4, -6.2], [6.8, 6.6, .6], 'p_hide'); m.cube(t, [-3.4, 11.4, -6.0], [6.8, 1.4, 2.2], 'p_hide')
    for s in (1, -1):
        m.segment(t, P(s, 2.8, 18.6, -5.8), [s * .18, 1, .7], 4.4, 1.2, .5, 'f_strap')
        C.epauliere(m, s, ax, 1.1, couches=1, fourrure=True)
    for x, L in ((-4.4, 3.6), (-3.2, 2.8), (3.6, 3.2)):
        m.cube(b, [x - .5, 9.6, -4.4], [1, 2, .8], 'f_wood'); m.cube(b, [x - .6, 9.6 - L, -4.2], [1.2, L, .3], 'c_metal')
    C.mantelet(m, k, 'f_fur_dark', 2.0)
    # bonnet de cuir a crochets, anneau de fer dans le groin
    m.cube(h, [-3.2, 23.4, -6.9], [6.4, 1.8, 6.4], 'f_leather'); m.cube(h, [-3.4, 23.0, -7.1], [6.8, .8, 6.8], 'c_metal2'); m.cube(h, [-2.4, 25, -6.2], [4.8, 1.2, 4.8], 'f_leather')
    for x in (-.9, .5):
        m.cube(h, [x, 18.9, -12.2], [.4, 1.4, .5], 'c_trim')
    m.cube(h, [-.9, 18.6, -12.2], [1.8, .4, .5], 'c_trim')
    m.segment('machoire', [-1.4, 19.0, -10.2], [-.7, .1, -1], 4, .5, .5, 'f_wood'); m.segment('machoire', [-3.5, 19.2, -13.0], [-.3, 1, -.3], 1.8, 1.3, 1.3, 'c_trim'); m.cube('machoire', [-4.5, 20.6, -14.0], [.9, .5, .9], 'p_ember')     # pipe
    chapelet(m, t, [0, 19.4, -6.8], 6, 5.4)
    # fumoir porte sur le dos : poele de fer, cheminee, portique de jambons
    m.bone('hotte', t, [0, 16, 4], [12, 0, 0]); q = 'hotte'
    m.cube(q, [-4.4, 11, 4.6], [8.8, 8.4, 6.2], 'c_metal'); m.cube(q, [-4.8, 10.4, 4.3], [9.6, 1.2, 6.9], 'c_metal2'); m.cube(q, [-4.8, 18.8, 4.3], [9.6, 1.2, 6.9], 'c_metal2')
    m.cube(q, [-2.6, 12.6, 10.5], [5.2, 4, .6], 'p_ember')
    for x in (-2.8, -1.2, .4, 2.0):
        m.cube(q, [x, 12.2, 10.9], [.7, 4.8, .5], 'c_metal2')
    m.segment(q, [0, 19.8, 8], [.06, 1, .08], 9, 2.6, 2.6, 'c_metal2'); m.segment(q, [.6, 28.4, 8.7], [.06, 1, .08], 1.4, 3.6, 3.6, 'c_trim'); m.cube(q, [-.3, 29.4, 7.9], [1.8, 1, 1.8], 'p_ember')
    for s in (1, -1):
        m.segment(q, P(s, 4.4, 12, 6.4), [s * .14, 1, 0], 15.4, 1.1, 1.1, 'f_wood'); m.horn(q, P(s, 6.6, 27, 6.4), [s * .5, 1, 0], 5, 1.5, 'p_tusk', bend=(-s * .5, 0, 0), parts=4)
    m.segment(q, [-10.6, 26.6, 6.4], [1, 0, 0], 21.2, 1.1, 1.1, 'f_wood')
    jambon(m, q, [-9.4, 26.4, 6.4], 1.15); jambon(m, q, [9.4, 26.4, 6.4], 1.15); jambon(m, q, [-3.4, 26.4, 5.8], .8); jambon(m, q, [4.0, 26.4, 5.8], .75)
    # hachoir geant a la main droite, cor d'alarme en defense a la gauche
    a, x = 'arme', -(ax + .4)
    m.segment(a, [x, 5, .2], [0, 1, 0], 12, 1.4, 1.4, 'f_wood'); m.cube(a, [x - .9, 8.2, -.7], [1.8, 3, 1.8], 'f_strap')
    m.cube(a, [x - .5, 15.6, -5.4], [1, 11, 6.6], 'c_metal'); m.cube(a, [x - .3, 15, -6.6], [.6, 12.2, 1.4], 'c_trim'); m.cube(a, [x - .7, 15.2, .6], [1.4, 11.8, 1.2], 'c_metal2'); m.cube(a, [x - .56, 23.4, -3.4], [1.12, 1.7, 1.7], 'p_ember')
    m.horn(a, [x, 26.8, -.4], [0, 1, .4], 3.4, 1.4, 'c_metal2', parts=2)
    g, x = 'arme_g', ax + .4
    m.horn(g, [x, 9.8, 4.4], [0, -.25, -1], 14, 1.0, 'p_tusk', bend=(0, .16, 0), parts=1)
    p, dd = [x, 8.6, 1], [0, -.35, -1]
    for j in range(5):
        w = 1.4 + j * .75
        _, f = m.segment(g, p, dd, 3, w, w, 'p_tusk' if j < 4 else 'c_trim'); p = f; dd = [0, dd[1] + .3, dd[2]]
    C.agrandir(m, ech)
    return chanfrein(m, sauf=C.VIVES)
