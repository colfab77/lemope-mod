"""Rat de la cite : le Recuperateur (Atelier-terrier). Corps du clan des rats, tenue nouvelle."""
import math
import os
import sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'rats'))
import commun  # noqa: E402,F401
import matieres  # noqa: E402
import dense  # noqa: E402
import rat as R  # noqa: E402
from dragon import box, P  # noqa: E402
from geo import Model  # noqa: E402

VARIANTES = [('brun', 'rouge'), ('gris', 'vert'), ('blanc', 'sable'), ('noir', 'rouge')]
pack = dense.pack
POSE = {'bras_r': (18, 0, 0, 0, 0, 0), 'avbras_r': (14, 0, 0, 0, 0, 0), 'bras_l': (28, 0, 0, 0, 0, 0), 'avbras_l': (26, 0, 0, 0, 0, 0), 'torse': (8, 0, 0, 0, 0, 0), 'arme': (-18, 0, 0, 0, 0, 0)}


def roue(m, b, c, r, mat='brass', ep=.9, dents=8, plan='xy', trou='iron_dark'):
    """Engrenage anguleux, a plat dans le plan donne."""
    for k in range(4):
        a = 45 * k
        rot = [0, 0, a] if plan == 'xy' else [a, 0, 0]
        s = [r * 2, r * .84, ep] if plan == 'xy' else [ep, r * .84, r * 2]
        m.cube(b, [c[i] - s[i] / 2 for i in range(3)], s, mat, pivot=c, rotation=rot)
    for k in range(dents):
        a = math.radians(360 / dents * k + 22.5)
        d = [math.cos(a), math.sin(a), 0] if plan == 'xy' else [0, math.sin(a), math.cos(a)]
        m.segment(b, [c[i] + d[i] * r * .9 for i in range(3)], d, r * .32, r * .3, ep, mat)
    s = [r * .7, r * .7, ep + .5]
    if plan != 'xy':
        s = s[::-1]
    m.cube(b, [c[i] - s[i] / 2 for i in range(3)], s, trou)


def bombe(m, b, c, e=1.0):
    x, y, z = c
    m.cube(b, [x - 1.1 * e, y - 1.1 * e, z - 1.1 * e], [2.2 * e, 2.2 * e, 2.2 * e], 'iron_dark'); m.cube(b, [x - 1.35 * e, y - .7 * e, z - .7 * e], [2.7 * e, 1.4 * e, 1.4 * e], 'iron_dark'); m.cube(b, [x - .7 * e, y - .7 * e, z - 1.35 * e], [1.4 * e, 1.4 * e, 2.7 * e], 'iron_dark')
    m.cube(b, [x - .5 * e, y + 1.1 * e, z - .5 * e], [e, .6 * e, e], 'brass'); m.segment(b, [x, y + 1.6 * e, z], [.4, 1, 0], 1.6 * e, .3, .3, 'rope'); m.cube(b, [x + .4 * e, y + 2.9 * e, z - .3 * e], [.6 * e, .6 * e, .6 * e], 'crystal')


def faire(v):
    matieres.variante(*VARIANTES[v])
    m = Model('rat_cite')
    R.corps(m, 'soldat')
    b, t, h = 'bassin', 'torse', 'tete'
    # tablier de cuir a poches, tournevis, gants epais
    m.cube(b, [-3.9, 10.8, -2.5], [7.8, 1.5, 6.9], 'leather'); m.cube(b, [-.9, 10.6, -2.9], [1.8, 1.8, .5], 'brass')
    m.cube(b, [-3.1, 4.6, -2.9], [6.2, 6.6, .5], 'leather'); m.cube(b, [-2.5, 7, -3.4], [2.2, 2.4, .6], 'leather'); m.cube(b, [.4, 7, -3.4], [2.2, 2.4, .6], 'leather')
    for x, mt in ((-2.1, 'brass'), (-1.2, 'wood'), (.8, 'iron_dark'), (1.8, 'rust')):
        m.segment(b, [x, 8.6, -3.1], [.1 * x, 1, -.1], 2.6, .5, .5, mt)
    R.plan(m, b, -3.4, 5, 4.5, 6.8, 6.4, 'cloth_torn', 'south')
    for s in (1, -1):
        R.plan(m, b, s * 3.8, 5.4, -1.8, 6, 6, 'cloth_torn', 'east' if s > 0 else 'west')
    m.cube(t, [-3.9, 12.6, -2.7], [7.8, 6.9, .7], 'cloth'); m.cube(t, [-3.9, 12.6, 3.7], [7.8, 7, .6], 'cloth'); m.cube(t, [-2.5, 11.6, -3.2], [5, 6, .5], 'leather')
    for s in (1, -1):
        m.segment(t, P(s, 2.2, 17.2, -3), [s * .25, 1, 0], 3.2, .9, .5, 'leather')
        a = 'avbras_' + R.cote(s)
        box(m, a, s, 3.35, 9.4, -.8, 2.7, 3.4, 2.8, 'leather'); box(m, a, s, 3.2, 12.4, -1, 3, .7, 3.2, 'brass')
        box(m, 'bras_' + R.cote(s), s, 3.1, 16.6, -1.1, 3, 2.6, 3.4, 'cloth_dark'); box(m, 'tibia_' + R.cote(s), s, 1.7, 2, -.9, 2.4, 2.6, 2.6, 'bandage')
    m.cube('bras_l', [3.0, 17.8, -1.5], [3.8, 1.7, 4.2], 'rust'); m.horn('bras_l', [5.6, 19.2, .6], [.5, 1, 0], 2.6, 1, 'iron_dark', parts=2)
    m.cube('cou', [-2.7, 18.8, -2.4], [5.4, 1.9, 5], 'cloth')
    # bonnet de cuir, grosses lunettes de laiton, bougie sur le crane
    m.cube(h, [-2.7, 22.8, -5.2], [5.4, 1.6, 5.4], 'leather'); m.cube(h, [-2.7, 20.2, -.5], [5.4, 3.4, .8], 'leather')
    for s in (1, -1):
        m.mirror_group('lun')
        box(m, h, s, .2, 21.5, -6.5, 2.3, 2.1, 1.5, 'brass'); box(m, h, s, .6, 21.9, -6.8, 1.5, 1.3, .4, 'crystal')
        m.mirror_group(None)
        box(m, h, s, 2.4, 22.1, -5, .5, .8, 5, 'leather')
    m.cube(h, [-3.0, 24.2, -3.8], [6, .6, .8], 'iron_dark'); m.cube(h, [-.8, 24.4, -4.6], [1.6, 1, 1.6], 'brass'); m.cube(h, [-.5, 25.2, -4.3], [1, 1.7, 1], 'bone_old'); m.cube(h, [-.3, 26.9, -4.1], [.6, .9, .6], 'crystal')
    # hotte de ferraille : caisse, engrenages, tuyau qui fume, tromblon, bombes
    m.bone('hotte', t, [0, 15, 4.6], [16, 0, 0]); q = 'hotte'
    m.cube(q, [-4.4, 11, 4.6], [8.8, 8.6, 5.4], 'wood')
    for y in (11.4, 17.8):
        m.cube(q, [-4.7, y, 4.4], [9.4, 1, 5.9], 'rust')
    for x in (-4.8, 4):
        m.cube(q, [x, 10.8, 9.6], [.8, 9.4, .8], 'iron_dark')
    roue(m, q, [-.6, 15, 10.5], 3.1); roue(m, q, [3.6, 18.2, 10.3], 2.0, 'rust', .8, 6)
    roue(m, q, [-2.4, 21.6, 7.4], 3.4, 'rust', 1.0, 8); roue(m, q, [5.0, 14.4, 7.4], 2.4, 'brass', .8, 7, 'yz')
    m.segment(q, [2.6, 18.6, 8.6], [.12, 1, .1], 8, 1.8, 1.8, 'rust'); m.segment(q, [3.5, 26.2, 9.4], [.9, .5, .1], 2.6, 2.2, 2.2, 'iron_dark'); m.cube(q, [4.9, 26.6, 8.7], [1.2, 1.4, 1.4], 'crystal')
    m.segment(q, [-4, 17, 6], [-.35, 1, 0], 10, 1.2, 1.2, 'wood'); m.segment(q, [-6.9, 25.2, 6], [-.35, 1, 0], 5, 1.4, 1.4, 'brass'); m.segment(q, [-8.4, 29.4, 6], [-.35, 1, 0], 1.6, 2.6, 2.6, 'brass')
    m.segment(q, [.6, 19, 6.2], [.05, 1, -.1], 5.4, .7, .7, 'iron_dark'); m.segment(q, [.6, 24, 5.8], [1, .25, 0], 2.6, .7, .7, 'iron_dark'); m.segment(q, [-.2, 19.4, 9], [-.15, 1, .1], 4.4, 1.6, .5, 'blade_rust')
    for x, y, z in ((-6.0, 12.4, 7), (-6, 15.6, 8.2)):
        bombe(m, q, [x, y, z], .95)
    bombe(m, b, [4.6, 8.4, .8], .9); bombe(m, b, [-4.7, 8.2, 2.4], .8)
    m.segment(q, [-4.4, 19.4, 4.5], [1, 0, 0], 8.8, 1, 1, 'rope')
    # cle-marteau geante, faite d'un engrenage, bombe allumee dans l'autre main
    a, x = 'arme', -4.6
    m.segment(a, [x, 8.4, 7], [0, 0, -1], 20, 1.1, 1.1, 'wood_pole'); m.cube(a, [x - .8, 7.6, -1], [1.6, 1.6, 3], 'leather'); m.cube(a, [x - 1.4, 5.4, -14.4], [2.8, 6.4, 3.4], 'iron_dark')
    m.cube(a, [x - 1.6, 3.8, -14.8], [3.2, 2.4, 4.2], 'rust'); roue(m, a, [x, 12, -12.7], 3.0, 'brass', 1.2, 8, 'yz')
    for d in (0, 1):
        m.segment(a, [x, 8.4, 6 + d * 0], [0, .7 if d else -.7, 1], 3.4, 1.2, 1.2, 'iron_dark'); m.segment(a, [x, 8.4 + (2 if d else -2), 8.6], [0, -.15 if d else .15, 1], 2.4, 1.2, 1.2, 'iron_dark')
    bombe(m, 'arme_g', [4.6, 7.2, -1.8], 1.25)
    R.scale_model(m, .92)
    return m
