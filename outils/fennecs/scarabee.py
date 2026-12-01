"""Scarabee de bat : la bete de somme des caravanes fennecs.

Gros scarabee rhinoceros : elytres bombees en dome (couches emboitees puis biseautees), pronotum en bouclier,
grande corne recourbee, mandibules, antennes en massue, six pattes epineuses.
Trois modeles (GeckoLib ne cache pas les os en jeu) :
 - nu (sauvage) ;
 - selle : selle de monte sur l'avant des elytres ;
 - caravane : selle + tente de nomade sur le dos (armature d'os, toile, tapis roules, jarres, sacs, lanterne).
Unites : pixels, sol a y = 0, l'avant vers -Z.
"""
import math
import commun  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame

SIEGE_Y = 21.5
SIEGE_Z = -3.0
SKINS = ['or', 'jade', 'obsidienne', 'carmin']


def voute(m, bone, s, cx, cy, r, a0, a1, n, ep, z0, L, mat):
    """Demi-voute d'un cote (s) : n plaques tangentes a l'arc de rayon r autour de (cx, cy), de a0 (flanc) a a1 (90 = sommet)."""
    d = (a1 - a0) / n
    corde = 2 * r * math.sin(math.radians(d) / 2) + 0.7
    for i in range(n):
        am = a0 + d * (i + 0.5)
        px = cx + s * r * math.cos(math.radians(am))
        py = cy + r * math.sin(math.radians(am))
        m.cube(bone, [px - corde / 2, py - ep, z0], [corde, ep, L], mat, pivot=[px, py, z0], rotation=[0, 0, s * (am - 90)])


def cote(s):
    return 'l' if s > 0 else 'r'


def scarabee(m, niveau=0):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 12, 0])
    c = 'corps'
    # ---------------------------------------------------------------- dessous et abdomen
    m.cube(c, [-8.5, 5.5, -9.0], [17.0, 4.0, 27.0], 'k_belly')
    for k in range(5):
        m.cube(c, [-7.6, 5.0, -6 + k * 5], [15.2, 0.8, 3.8], 'k_belly')          # sternites
    # ---------------------------------------------------------------- elytres : vraies voutes (plaques tangentes a un arc), qui plongent a l'arriere
    for s in (1, -1):
        e = 'elytre_' + cote(s)
        m.bone(e, c, P(s, 0.4, 17.0, -4.0))
        # (z debut, longueur, rayon, centre y)
        for z0, L, r, cy in ((-4.4, 4.2, 9.6, 8.4), (-0.6, 13.0, 11.0, 8.0), (12.0, 4.2, 10.0, 7.6), (15.8, 3.0, 8.4, 7.4), (18.4, 2.4, 6.4, 7.6)):
            voute(m, e, s, 0.0, cy, r, 4, 90, 5, 2.4, z0, L, 'k_shell')
        box(m, e, s, r * 0 + 10.6, 5.8, -2.4, 0.9, 2.4, 18.0, 'k_shell_dark')                   # rebord
        for am in (62, 34):                                                                       # cotes en relief
            voute(m, e, s, 0.0, 8.0, 11.3, am - 3, am + 3, 1, 0.6, -0.2, 12.0, 'k_shell_dark')
    m.cube(c, [-0.5, 18.8, -4.4], [1.0, 0.7, 20.0], 'k_shell_dark')
    m.cube(c, [-9.0, 6.0, -4.0], [18.0, 10.0, 23.0], 'k_belly')                                # interieur (cache)
    m.cube(c, [-6.4, 6.4, 19.8], [12.8, 7.0, 1.4], 'k_shell')                                  # arriere ferme
    m.cube(c, [-4.4, 4.8, 18.0], [8.8, 2.6, 3.0], 'k_belly')                             # suture mediane
    # ---------------------------------------------------------------- pronotum (bouclier) en voute, avec sa corne courte
    for z0, L, r, cy in ((-14.6, 3.2, 7.6, 8.4), (-11.6, 7.6, 9.0, 8.2)):
        for s in (1, -1):
            voute(m, c, s, 0.0, cy, r, 6, 90, 4, 2.4, z0, L, 'k_shell')
    m.cube(c, [-7.0, 6.6, -14.0], [14.0, 9.0, 10.0], 'k_belly')                                 # interieur
    m.horn(c, [0, 16.8, -12.0], [0, 0.4, -1], 6.0, 2.8, 'k_horn', bend=(0, 0.18, 0), parts=3)
    # ---------------------------------------------------------------- tete
    m.bone('tete', c, [0, 11.0, -14.0])
    t = 'tete'
    m.cube(t, [-6.0, 6.4, -20.4], [12.0, 7.4, 7.0], 'k_shell_dark')
    m.cube(t, [-4.4, 8.0, -22.2], [8.8, 4.4, 2.6], 'k_shell')                       # clypeus
    m.horn(t, [0, 11.6, -21.2], [0, 0.5, -1], 17.0, 4.6, 'k_horn', bend=(0, 0.36, 0.14), parts=6)   # grande corne
    for s in (1, -1):
        box(m, t, s, 4.6, 9.6, -19.4, 1.4, 2.0, 2.4, 'k_eye')
        md = 'mandibule_' + cote(s)
        m.bone(md, t, P(s, 3.0, 7.6, -21.6))
        m.horn(md, P(s, 3.0, 7.6, -21.6), [s * -0.35, -0.15, -1], 4.6, 2.0, 'k_horn', bend=(s * -0.2, 0, 0), parts=2)
        an = 'antenne_' + cote(s)
        m.bone(an, t, P(s, 4.2, 10.6, -20.6))
        _, p = m.segment(an, P(s, 4.2, 10.6, -20.6), [s * 0.8, 0.3, -0.6], 5.0, 0.7, 0.7, 'k_leg')
        m.segment(an, p, [s * 0.6, 0.1, -0.8], 3.0, 1.8, 1.4, 'k_leg')                 # massue (lamelles)
        box(m, an, s, abs(p[0]) - 0.2, p[1] + 0.9, p[2] - 2.4, 0.4, 0.8, 2.6, 'k_shell_dark')
    # ---------------------------------------------------------------- six pattes epineuses
    for i, (z, yaw) in enumerate(((-10.0, -30), (-1.0, 4), (9.0, 34))):
        for s in (1, -1):
            f, tb = 'patte%d_%s' % (i + 1, cote(s)), 'pattebas%d_%s' % (i + 1, cote(s))
            a = math.radians(yaw)
            dx, dz = math.cos(a), math.sin(a)
            hanche = P(s, 7.6, 8.0, z)
            m.bone(f, c, hanche)
            _, genou = m.segment(f, hanche, [s * dx, 0.42, dz], 9.0, 3.0, 2.6, 'k_leg')
            m.bone(tb, f, genou)
            _, cheville = m.segment(tb, genou, [s * dx * 0.55, -1.0, dz * 0.55], 13.0, 2.4, 2.0, 'k_leg')
            for k in range(3):                                                            # epines
                q = [genou[j] + (cheville[j] - genou[j]) * (0.3 + 0.25 * k) for j in range(3)]
                m.horn(tb, q, [s * 0.9, 0.2, 0], 1.6, 0.7, 'k_horn', parts=1)
            _, bout = m.segment(tb, cheville, [s * dx * 0.8, -0.35, dz * 0.8], 3.0, 1.4, 1.2, 'k_leg')
            for g in (-1, 1):
                m.horn(tb, bout, [s * dx * 0.6 + g * 0.3, -0.6, dz * 0.6], 1.6, 0.7, 'k_horn', parts=1)
    if niveau:
        harnais(m, niveau)
    return m


def harnais(m, niveau):
    """1 : selle de monte ; 2 : selle + tente de caravane."""
    m.bone('selle', 'corps', [0, SIEGE_Y, SIEGE_Z])
    s_ = 'selle'
    z0 = SIEGE_Z
    y0 = 18.6
    m.cube(s_, [-5.6, y0, z0 - 4.6], [11.2, 1.2, 9.2], 's_cloth')                   # tapis
    m.cube(s_, [-4.0, y0 + 1.2, z0 - 3.8], [8.0, 1.6, 7.4], 's_leather')            # siege
    lame(m, s_, [0, y0 + 2.4, z0 + 3.4], 6.4, 2.8, 1.2, 's_leather', rot=(-16, 0, 0))
    m.horn(s_, [0, y0 + 2.6, z0 - 3.4], [0, 1, -0.3], 3.0, 1.4, 's_bone', bend=(0, -0.2, -0.3), parts=3)
    for s in (1, -1):
        box(m, s_, s, 9.2, 7.6, z0 - 0.8, 0.6, 11.6, 1.4, 's_strap', pivot=P(s, 9.5, 18.0, z0), rotation=[0, 0, s * -8])   # sangle
        box(m, s_, s, 5.0, y0 - 0.4, z0 - 1.0, 4.6, 0.6, 1.6, 's_strap')
        box(m, s_, s, 9.6, 9.4, z0 - 1.6, 1.0, 0.6, 3.0, 's_iron')                  # etrier
        lame(m, s_, P(s, 6.2, y0 - 3.6, z0), 5.0, 4.2, 0.4, 's_cloth', rot=(0, 90, s * 18))
    # rennes vers la corne
    m.segment(s_, [0, y0 + 3.0, z0 - 4.0], [0, -0.2, -1], 9.0, 0.4, 0.4, 's_strap')
    if niveau < 2:
        return
    # ---------------------------------------------------------------- tente de caravane
    zt0, zt1 = z0 + 5.0, z0 + 22.0
    yb = 18.0
    m.cube(s_, [-7.0, yb, zt0], [14.0, 1.0, zt1 - zt0], 's_wood')                  # plancher
    for z in (zt0 + 0.4, (zt0 + zt1) / 2, zt1 - 1.0):
        for s in (1, -1):
            box(m, s_, s, 6.2, yb + 1.0, z, 0.8, 9.0, 0.8, 's_bone')                # montants en os
        m.cube(s_, [-0.4, yb + 12.4, z], [0.8, 0.8, 0.8], 's_bone')
    m.cube(s_, [-0.5, yb + 12.6, zt0], [1.0, 1.0, zt1 - zt0], 's_bone')             # faitiere
    for s in (1, -1):
        # toit a deux pans : toile tendue, un peu bombee (deux plaques)
        zm = (zt0 + zt1) / 2
        m.segment(s_, P(s, 8.0, yb + 8.6, zm), [-s * 7.6, 4.8, 0], 9.6, zt1 - zt0 + 1.6, 0.5, 'c_canvas')
        m.segment(s_, P(s, 8.2, yb + 8.8, zm), [-s * 7.6, 4.8, 0], 2.6, zt1 - zt0 + 1.8, 0.3, 'c_sail')
        # pan de cote releve (rideau roule)
        box(m, s_, s, 6.0, yb + 8.4, zt0, 1.6, 1.6, zt1 - zt0, 'c_canvas')
        # sacs et jarres pendus aux flancs
        for k, z in enumerate((zt0 + 1.0, zt0 + 7.0, zt0 + 12.0)):
            if k == 1:
                box(m, s_, s, 9.0, 9.0, z, 3.2, 6.0, 3.6, 's_bone')                 # jarre
                box(m, s_, s, 9.6, 15.0, z + 0.6, 2.0, 1.4, 2.4, 's_bone')
            else:
                box(m, s_, s, 9.0, 9.6, z, 3.0, 5.6, 4.6, 's_leather')              # sacoche
                box(m, s_, s, 8.9, 13.4, z - 0.2, 3.2, 0.8, 5.0, 's_strap')
        box(m, s_, s, 7.4, yb + 1.0, zt1 - 4.0, 1.8, 1.8, 4.0, 'c_sail')           # ballot
    # tapis roules sur l'arriere et paniers
    m.segment(s_, [-7.6, yb + 2.6, zt1 + 1.2], [1, 0, 0], 15.2, 3.0, 3.0, 's_cloth')
    m.segment(s_, [-6.6, yb + 5.4, zt1 + 1.0], [1, 0, 0], 13.2, 2.4, 2.4, 'c_sail')
    # lanterne au bout d'une perche, devant la tente
    m.segment(s_, [5.6, yb + 9.0, zt0], [0.2, 0.6, -1], 7.0, 0.6, 0.6, 's_wood')
    m.cube(s_, [6.0, yb + 9.6, zt0 - 8.2], [1.8, 2.6, 1.8], 'c_lamp')
    m.cube(s_, [5.8, yb + 12.2, zt0 - 8.4], [2.2, 0.6, 2.2], 's_brass')
    # fanion
    m.segment(s_, [-0.2, yb + 13.4, zt1 - 0.6], [0, 1, 0.1], 6.0, 0.5, 0.5, 's_wood')
    lame(m, s_, [0, yb + 16.4, zt1 + 0.4], 0.3, 2.6, 4.2, 'c_sail', rot=(90, 0, 0))


def build(niveau=0):
    m = Model('scarabee_bat')
    scarabee(m, niveau)
    chanfrein(m, seuil=1.8, frac=0.22, maxi=1.4)
    return m
