"""Smilodon des glaciers : le tigre a dents de sabre que montent les kobolds.

Grand felin trapu : avant-train enorme (epaules hautes, pattes avant massives), dos qui descend vers des hanches
plus basses, queue courte ; longue tete aux deux sabres qui depassent tres bas sous la machoire ;
epaisse fourrure d'hiver (collerette, franges sous le ventre et aux pattes).
Trois modeles (meme texture) : sauvage, selle (selle de peau, bride), harnais de guerre
(chanfrein de crane, plaques d'os, collier a pointes, sacoches, totem avec un crane).
Unites : pixels, sol a y = 0, l'avant vers -Z.
"""
import math
import chemins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, fuseau, ovoide

SIEGE_Y = 32.6   # dessus de la selle (px)
SIEGE_Z = -3.0


def cote(s):
    return 'l' if s > 0 else 'r'


def bete(m):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 23, 0])
    c = 'corps'
    # ---------------------------------------------------------------- tronc : avant-train haut et large, hanches plus basses
    ovoide(m, c, [0, 25.0, -17.0], [0, 22.0, 14.0], 7.2, 'f_fur', n=7, ep=1.15, oeuf=-0.35, bouts=0.55)
    ovoide(m, c, [0, 20.4, -13.0], [0, 19.0, 9.0], 5.0, 'f_fur_light', n=4, ep=0.8, oeuf=-0.2)   # ventre clair
    m.segment(c, [0, 31.4, -14.0], [0, -0.16, 1], 22.0, 5.0, 1.0, 'f_fur_dark')                 # echine sombre
    # bosse de garrot (muscles du cou et des epaules)
    ovoide(m, c, [0, 29.4, -16.0], [0, 29.0, -6.0], 4.6, 'f_fur', n=3, ep=0.9, bouts=0.7)
    # franges d'hiver sous le ventre
    for i in range(6):
        z = -12.0 + i * 3.6
        for s in (1, -1):
            lame(m, c, P(s, 3.4, 16.6 + i * 0.1, z), 3.0, 3.4, 0.6, 'f_fur_light', rot=(180, 0, s * 12))
    # ---------------------------------------------------------------- cou epais et collerette
    m.bone('cou', c, [0, 27.0, -16.0])
    ovoide(m, 'cou', [0, 26.6, -14.0], [0, 29.0, -23.0], 5.2, 'f_fur', n=3, ep=1.0, bouts=0.8)
    for i in range(9):
        a = -160 + i * 40
        x = -math.sin(math.radians(a)) * 5.4
        y = 27.6 + math.cos(math.radians(a)) * 5.0
        lame(m, 'cou', [x, y, -17.0], 3.4, 4.2, 0.8, 'c_mane_tuft', rot=(-70, 0, a))
    m.cube('cou', [-4.2, 22.0, -21.0], [8.4, 5.0, 6.0], 'c_mane')                              # fanon de fourrure
    # ---------------------------------------------------------------- tete longue, sabres
    m.bone('tete', 'cou', [0, 29.6, -22.0])
    h = 'tete'
    ovoide(m, h, [0, 31.6, -20.4], [0, 30.0, -29.0], 4.4, 'f_fur', n=4, ep=0.95, oeuf=-0.4, bouts=0.6)
    m.cube(h, [-3.0, 32.8, -27.0], [6.0, 1.2, 4.6], 'f_fur_dark')                             # front
    fuseau(m, h, [0, 30.0, -27.0], [0, 29.2, -32.6], 5.0, 3.6, 'f_fur_light', n=2, ep=0.7)    # museau
    m.cube(h, [-1.2, 30.2, -33.2], [2.4, 1.6, 1.0], 'f_nose')
    for s in (1, -1):
        box(m, h, s, 1.4, 31.4, -29.2, 1.6, 0.9, 0.3, 'f_eye', pivot=P(s, 2.2, 31.8, -29.0), rotation=[0, s * -18, s * 8])
        box(m, h, s, 1.2, 32.3, -29.4, 2.2, 0.6, 1.0, 'f_fur_dark')
        m.segment(h, P(s, 1.6, 31.2, -29.3), [s * 0.15, -0.7, -0.5], 2.4, 0.4, 0.25, 'f_mark')
        # joues touffues
        lame(m, h, P(s, 3.6, 28.6, -25.0), 2.6, 3.4, 1.0, 'f_fur_light', rot=(20, 0, s * -80))
        # les deux sabres : longs, plats, legerement courbes vers l'arriere
        m.horn(h, P(s, 1.6, 28.8, -30.4), [s * 0.04, -1, 0.14], 9.0, 1.5, 'k_tooth', bend=(0, 0, 0.1), parts=4)
        for k in range(2):
            m.segment(h, P(s, 1.4, 29.2 - k * 0.3, -31.8 + k * 0.4), [s * 1, -0.1 - k * 0.12, 0.3], 3.6, 0.2, 0.2, 'f_tip')
    m.bone('machoire', h, [0, 28.8, -22.0])
    ovoide(m, 'machoire', [0, 28.0, -22.0], [0, 27.4, -30.8], 2.6, 'f_fur_light', n=3, ep=0.6, bouts=0.6, oeuf=-0.3)
    m.cube('machoire', [-2.2, 25.6, -30.6], [4.4, 2.2, 1.6], 'f_fur_light')                  # menton (bride des sabres)
    # oreilles rondes et petites
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        px, py, pz = P(s, 2.8, 33.4, -23.0)
        m.bone(o, h, [px, py, pz], [-10, s * -14, s * -22])
        m.cube(o, [px - 1.4, py - 0.3, pz - 0.35], [2.8, 2.4, 0.7], 'c_ear')
    # ---------------------------------------------------------------- pattes avant massives
    for s in (1, -1):
        e, a, mn = 'epaule_' + cote(s), 'avpatte_' + cote(s), 'main_' + cote(s)
        m.bone(e, c, P(s, 5.6, 26.0, -12.0))
        ovoide(m, e, P(s, 5.8, 29.0, -13.0), P(s, 6.4, 14.0, -11.0), 4.2, 'f_fur', n=4, ep=1.15, oeuf=-0.3, bouts=0.6)
        m.bone(a, e, P(s, 6.4, 14.0, -11.0))
        ovoide(m, a, P(s, 6.4, 15.0, -11.0), P(s, 6.4, 2.6, -12.0), 3.1, 'f_fur', n=3, ep=1.1, bouts=0.8)
        lame(m, a, P(s, 6.4, 12.0, -9.4), 3.6, 4.4, 0.6, 'f_fur_light', rot=(160, 0, 0))     # frange du coude
        m.bone(mn, a, P(s, 6.4, 2.4, -12.0))
        box(m, mn, s, 4.0, 0.0, -16.6, 4.8, 2.8, 6.4, 'f_fur_dark')
        for dx in (-1.6, -0.5, 0.6, 1.6):
            m.horn(mn, P(s, 6.4 + dx, 0.8, -16.6), [0, -0.3, -1], 1.6, 0.7, 'f_claw', parts=1)
    # ---------------------------------------------------------------- pattes arriere
    for s in (1, -1):
        cu, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(cu, c, P(s, 5.0, 22.0, 9.0))
        ovoide(m, cu, P(s, 5.0, 25.4, 10.0), P(s, 5.6, 12.6, 6.4), 4.2, 'f_fur', n=4, ep=1.1, oeuf=-0.4, bouts=0.55)
        m.bone(ti, cu, P(s, 5.6, 12.6, 6.4))
        ovoide(m, ti, P(s, 5.6, 13.0, 6.0), P(s, 5.6, 6.4, 12.4), 2.4, 'f_fur', n=2, ep=1.0, bouts=0.8)
        m.bone(pi, ti, P(s, 5.6, 6.4, 12.4))
        ovoide(m, pi, P(s, 5.6, 7.0, 12.6), P(s, 5.6, 1.4, 10.6), 1.9, 'f_fur_dark', n=2, ep=1.0, bouts=0.9)
        box(m, pi, s, 3.6, 0.0, 7.0, 4.0, 2.2, 5.0, 'f_fur_dark')
        for dx in (-1.2, 0.0, 1.2):
            m.horn(pi, P(s, 5.6 + dx, 0.7, 7.0), [0, -0.3, -1], 1.3, 0.6, 'f_claw', parts=1)
    # ---------------------------------------------------------------- queue courte
    m.bone('queue1', c, [0, 25.0, 14.0])
    fuseau(m, 'queue1', [0, 25.0, 13.6], [0, 22.0, 19.0], 3.2, 2.4, 'f_fur', n=2, ep=1.0)
    m.bone('queue2', 'queue1', [0, 22.0, 19.0])
    fuseau(m, 'queue2', [0, 22.2, 18.8], [0, 19.6, 22.6], 2.4, 1.4, 'f_tip', n=2, ep=1.0)


def selle(m):
    m.bone('selle', 'corps', [0, SIEGE_Y, SIEGE_Z])
    s_ = 'selle'
    z0, y0 = SIEGE_Z, SIEGE_Y - 2.4
    m.cube(s_, [-6.6, y0 - 0.6, z0 - 6.0], [13.2, 1.2, 12.0], 'k_pelt_dark')                   # tapis de peau
    m.cube(s_, [-4.0, y0 + 0.4, z0 - 4.0], [8.0, 1.4, 8.0], 'f_leather')
    lame(m, s_, [0, y0 + 1.6, z0 + 3.6], 7.0, 2.6, 1.0, 'f_leather', rot=(-16, 0, 0))         # troussequin
    m.horn(s_, [0, y0 + 1.8, z0 - 3.6], [0, 1, -0.4], 3.4, 1.2, 'f_bone', bend=(0, -0.3, -0.3), parts=3)
    for s in (1, -1):
        box(m, s_, s, 6.8, 18.0, z0 - 0.8, 0.5, 12.0, 1.4, 'f_strap', pivot=P(s, 7.0, 30.0, z0), rotation=[0, 0, s * -6])
        box(m, s_, s, 7.6, 21.0, z0 - 1.4, 1.0, 0.5, 2.8, 'f_bone')                         # etrier d'os
        lame(m, s_, P(s, 6.6, y0 - 4.6, z0), 6.0, 4.6, 0.3, 'k_pelt_dark', rot=(0, 90, s * 8))
    # bride : licol autour du museau, rennes
    m.cube(s_, [-3.0, 30.4, -31.0], [6.0, 0.5, 0.6], 'f_strap')
    for s in (1, -1):
        box(m, s_, s, 2.6, 28.0, -31.0, 0.5, 3.0, 0.6, 'f_strap')
        m.segment(s_, P(s, 2.9, 30.4, -30.6), [s * 0.06, 0.08, 1], 27.0, 0.3, 0.3, 'f_strap')


def harnais(m):
    """Harnais de guerre des kobolds (+ sacoches : le joueur y met un coffre)."""
    s_ = 'selle'
    z0 = SIEGE_Z
    # plaques d'os lacees sur les flancs, peaux pendantes
    for s in (1, -1):
        for i in range(3):
            box(m, s_, s, 7.4, 21.0 + i * 0.2, -13.0 + i * 4.6, 0.6, 6.0, 4.0, 'f_bone', pivot=P(s, 7.6, 27.0, -11.0 + i * 4.6),
                rotation=[0, 0, s * -10])
        # sacoches de cuir derriere la selle
        box(m, s_, s, 6.8, 21.0, z0 + 5.4, 2.8, 4.6, 5.0, 'f_leather')
        box(m, s_, s, 6.7, 25.0, z0 + 5.2, 3.0, 0.6, 5.4, 'f_strap')
    # totem dans le dos : perche, crane de bouquetin, peau et cristal
    m.segment(s_, [3.0, 30.0, z0 + 6.6], [0.06, 1, 0.12], 18.0, 0.7, 0.7, 'f_wood')
    m.cube(s_, [2.0, 46.0, z0 + 7.6], [2.6, 2.4, 2.6], 'f_bone')
    for s in (1, -1):
        m.horn(s_, [3.3 + s * 1.0, 47.6, z0 + 8.6], [s * 0.6, 0.8, 0.4], 4.0, 0.8, 'k_horn', bend=(0, -0.3, 0.2), parts=3)
    lame(m, s_, [3.4, 37.0, z0 + 7.4], 0.4, 7.4, 4.0, 'k_pelt', rot=(0, 0, 0))
    m.cube(s_, [2.7, 44.0, z0 + 7.2], [1.2, 1.6, 1.2], 'k_ice_glow')
    # collier a pointes
    m.bone('armure_cou', 'cou', [0, 27.0, -18.0])
    m.cube('armure_cou', [-5.2, 24.0, -19.4], [10.4, 2.0, 1.2], 'f_iron', pivot=[0, 27, -19], rotation=[20, 0, 0])
    for i in range(5):
        a = -60 + i * 30
        x = math.sin(math.radians(a)) * 4.6
        m.horn('armure_cou', [x, 23.6, -19.8], [x * 0.2, -0.6, -1], 2.2, 0.8, 'f_iron', parts=2)
    # chanfrein : crane de bete sur le front, deux cornes
    m.bone('armure_tete', 'tete', [0, 32.0, -26.0])
    a = 'armure_tete'
    m.cube(a, [-2.6, 33.4, -30.0], [5.2, 1.0, 7.0], 'f_bone')
    fuseau(m, a, [0, 33.6, -29.4], [0, 32.2, -33.0], 3.6, 2.0, 'f_bone', n=2, ep=0.5)
    for s in (1, -1):
        m.horn(a, P(s, 2.0, 34.0, -25.0), [s * 0.8, 0.5, 0.6], 5.0, 1.2, 'k_horn', bend=(0, -0.4, 0.2), parts=4)


def build(niveau=0):
    m = Model('smilodon_kobold')
    bete(m)
    if niveau >= 1:
        selle(m)
    if niveau >= 2:
        harnais(m)
    chanfrein(m, seuil=1.6, frac=0.22, maxi=1.2, sauf=('f_eye', 'f_nose', 'c_mane', 'c_mane_tuft', 'c_ear', 'k_ice_glow'))
    return m
