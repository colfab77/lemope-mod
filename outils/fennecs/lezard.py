"""Lezard a collerette : gibier du desert (viande, cuir), et future monture des hommes-lezards.

Grand lezard bas sur pattes (pattes ecartees, coudes en dehors), corps fusele, longue queue qui s'affine,
tete en coin, et la collerette : un eventail de rayons tendus d'une membrane, replie le long du cou au repos
et deploye en grand quand il menace (animation). Deux modeles : nu (sauvage) et selle.
Unites : pixels, sol a y = 0, l'avant vers -Z.
"""
import math
import commun  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, ovoide

SIEGE_Y = 14.5
SIEGE_Z = 2.0
SKINS = ['dune', 'turquoise', 'cendre', 'braise']


def cote(s):
    return 'l' if s > 0 else 'r'


def lezard(m, niveau=0):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 8, 2])
    c = 'corps'
    ovoide(m, c, [0, 9.6, -10.0], [0, 8.6, 14.0], 7.4, 'l_scale', n=6, ep=0.78, oeuf=0.1)
    ovoide(m, c, [0, 6.4, -8.0], [0, 6.0, 12.0], 5.0, 'l_belly', n=4, ep=0.5)
    # crete de petites epines sur l'echine
    for k in range(8):
        m.horn(c, [0, 14.6 - abs(k - 3) * 0.25, -7.0 + k * 2.6], [0, 1, 0.4], 1.8 - abs(k - 3) * 0.12, 1.1, 'l_scale_dark', parts=1)
    # ---------------------------------------------------------------- cou et tete en coin
    m.bone('cou', c, [0, 12.0, -10.0])
    ovoide(m, 'cou', [0, 12.4, -8.0], [0, 13.6, -15.0], 4.6, 'l_scale', n=3, ep=0.9, bouts=0.7)
    m.bone('tete', 'cou', [0, 14.0, -15.0])
    h = 'tete'
    ovoide(m, h, [0, 15.0, -14.0], [0, 13.4, -25.0], 4.4, 'l_scale', n=4, ep=0.8, bouts=0.55, oeuf=-0.5)
    m.cube(h, [-2.6, 16.4, -19.0], [5.2, 1.0, 4.0], 'l_scale_dark')
    for s in (1, -1):
        box(m, h, s, 3.0, 15.0, -19.6, 0.8, 1.6, 2.0, 'l_eye')
        box(m, h, s, 2.9, 16.4, -20.0, 1.0, 0.7, 2.8, 'l_scale_dark')                     # arcade
    m.bone('machoire', h, [0, 13.4, -16.0])
    ovoide(m, 'machoire', [0, 12.8, -15.0], [0, 12.4, -24.4], 3.2, 'l_belly', n=3, ep=0.5, bouts=0.6, oeuf=-0.4)
    m.cube('machoire', [-2.4, 13.0, -24.0], [4.8, 0.6, 8.0], 'l_mouth')
    # ---------------------------------------------------------------- collerette : eventail replie autour du cou
    for s in (1, -1):
        cl = 'collerette_' + cote(s)
        piv = P(s, 1.0, 13.6, -14.4)
        m.bone(cl, 'cou', piv)
        for ang in (96, 74, 52, 30, 8, -14, -36):
            a = math.radians(ang)
            p = [s * math.cos(a) * 4.0, 13.6 + math.sin(a) * 4.0, -14.4]
            L = 8.4 - abs(ang - 30) * 0.02
            m.segment(cl, p, [s * math.cos(a) * 0.38, math.sin(a) * 0.38, 1], L, 3.8, 0.5, 'l_frill', roll=-s * (90 - ang))
            m.segment(cl, p, [s * math.cos(a) * 0.4, math.sin(a) * 0.4, 1], L + 0.6, 0.6, 0.8, 'l_frill_edge')
    # ---------------------------------------------------------------- pattes ecartees (bras puis avant-bras vers le sol)
    for i, (z, av) in enumerate(((-6.0, -1), (9.0, 1))):
        for s in (1, -1):
            f, t = 'patte%d_%s' % (i + 1, cote(s)), 'pattebas%d_%s' % (i + 1, cote(s))
            hanche = P(s, 5.4, 8.0, z)
            m.bone(f, c, hanche)
            _, coude = m.segment(f, hanche, [s * 1, 0.12, av * 0.3], 6.4, 3.6, 3.2, 'l_scale')
            m.bone(t, f, coude)
            _, poignet = m.segment(t, coude, [s * 0.25, -1, av * -0.15], 7.4, 2.8, 2.6, 'l_scale')
            _, main = m.segment(t, [poignet[0], 1.0, poignet[2]], [s * 0.15, 0, -1], 3.4, 3.0, 1.2, 'l_scale_dark')
            for dx in (-1.0, 0.0, 1.0):
                m.horn(t, [main[0] + dx, 1.0, main[2]], [s * dx * 0.3, -0.3, -1], 2.6, 0.7, 'l_claw', parts=2)
    # ---------------------------------------------------------------- longue queue
    par, p = c, [0, 8.6, 13.0]
    for k, (L, r) in enumerate(((9.0, 4.4), (9.0, 3.2), (9.0, 2.2), (8.0, 1.4))):
        nom = 'queue%d' % (k + 1)
        m.bone(nom, par, p)
        q = [p[0], p[1] - (1.6 if k < 2 else 0.8), p[2] + L]
        ovoide(m, nom, p, q, r, 'l_scale', n=2, ep=0.85, bouts=0.85)
        par, p = nom, q
    if niveau:
        harnais(m)
    return m


def harnais(m):
    m.bone('selle', 'corps', [0, SIEGE_Y, SIEGE_Z])
    s_ = 'selle'
    z0, y0 = SIEGE_Z, 13.6
    m.cube(s_, [-5.0, y0, z0 - 4.4], [10.0, 1.0, 8.8], 's_cloth')
    m.cube(s_, [-3.6, y0 + 1.0, z0 - 3.6], [7.2, 1.4, 7.2], 's_leather')
    lame(m, s_, [0, y0 + 2.2, z0 + 3.4], 6.0, 2.6, 1.0, 's_leather', rot=(-16, 0, 0))
    m.horn(s_, [0, y0 + 2.4, z0 - 3.4], [0, 1, -0.3], 2.6, 1.2, 's_bone', bend=(0, -0.2, -0.3), parts=2)
    for s in (1, -1):
        box(m, s_, s, 6.6, 4.0, z0 - 0.6, 0.5, 10.0, 1.2, 's_strap', pivot=P(s, 6.8, 13.0, z0), rotation=[0, 0, s * -14])
        box(m, s_, s, 7.6, 6.0, z0 - 1.4, 0.9, 0.5, 2.8, 's_iron')
        lame(m, s_, P(s, 5.0, y0 - 3.2, z0), 4.6, 3.6, 0.3, 's_cloth', rot=(0, 90, s * 24))
        box(m, s_, s, 6.2, 6.8, z0 + 3.4, 2.4, 3.6, 4.0, 's_leather')                       # sacoche
    # bride
    m.cube(s_, [-2.9, 13.4, -22.0], [5.8, 0.5, 0.6], 's_strap')
    for s in (1, -1):
        m.segment(s_, P(s, 2.8, 14.0, -21.6), [s * 0.08, 0.1, 1], 19.0, 0.3, 0.3, 's_strap')


def build(niveau=0):
    m = Model('lezard_collerette')
    lezard(m, niveau)
    chanfrein(m, seuil=1.6, frac=0.22, maxi=1.2)
    return m
