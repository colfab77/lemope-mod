"""Smilodon feroce : deuxieme version du tigre a dents de sabre des kobolds, plus sauvage et bestiale.

(La premiere version, smilodon.py, reste en jeu pour comparer.)
Silhouette d'ours-fauve : enorme avant-train bossu, dos qui plonge vers des hanches basses, pattes courtes
et tres epaisses, pattes avant gigantesques aux griffes sorties ; tete large et lourde, arcades epaisses,
babines retroussees (gueule entrouverte au repos, crocs visibles), sabres longs et epais ; fourrure d'hiver
hirsute : criniere de meches sur la nuque, crete herissee le long de l'echine, franges sous le ventre,
aux coudes et aux cuisses ; balafres sur le museau. Robes tachetees a grandes rosettes.
Trois modeles (meme texture) : sauvage, selle, harnais de guerre (boucliers ronds sur les flancs,
chanfrein de crane a corne, collier a pointes, medaillons d'os, sacoches, totem).
Unites : pixels, sol a y = 0, l'avant vers -Z. Memes noms d'os que smilodon.py (memes animations).
"""
import math
import chemins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, fuseau, ovoide

SIEGE_Y = 34.0   # dessus de la selle (px)
SIEGE_Z = -1.0


def cote(s):
    return 'l' if s > 0 else 'r'


def meches(m, bone, centre, n, larg, haut, mat='c_mane_tuft', rot=(0, 0, 0), pas=(0, 0, 2.0), jitter=12):
    """Rangee de meches de fourrure herissees."""
    for i in range(n):
        p = [centre[k] + pas[k] * (i - (n - 1) / 2) for k in range(3)]
        j = ((i * 37) % 5 - 2) * jitter / 2
        lame(m, bone, p, larg, haut, 0.7, mat, rot=(rot[0] + j, rot[1], rot[2] - j * 0.5))


def bete(m):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 21, 0])
    c = 'corps'
    # ---------------------------------------------------------------- tronc : avant-train enorme et bossu, hanches basses
    ovoide(m, c, [0, 24.0, -17.0], [0, 19.0, 14.0], 8.8, 'f_fur', n=8, ep=1.05, oeuf=-0.55, bouts=0.55)
    ovoide(m, c, [0, 31.0, -15.0], [0, 29.4, -3.0], 6.4, 'f_fur', n=4, ep=0.8, bouts=0.6)        # bosse d'epaules
    ovoide(m, c, [0, 16.6, -14.0], [0, 15.6, 8.0], 6.2, 'f_fur_light', n=4, ep=0.7, oeuf=-0.3)    # ventre / poitrail clair
    m.segment(c, [0, 35.2, -14.0], [0, -0.3, 1], 24.0, 5.0, 1.2, 'f_fur_dark')                   # echine sombre
    # crete de poils herisses le long de l'echine (plus haute sur la bosse)
    for i in range(9):
        z = -15.0 + i * 3.2
        y = 36.4 - max(0, i - 2) * 1.1
        h_ = 4.2 - abs(i - 2) * 0.35
        lame(m, c, [0, y - 1.2, z], 3.4, max(1.6, h_), 0.8, 'c_mane_tuft', rot=(-40 + i * 3, 0, ((i % 3) - 1) * 14))
    # franges hirsutes sous le ventre et sur les flancs
    for i in range(7):
        z = -13.0 + i * 3.4
        for s in (1, -1):
            lame(m, c, P(s, 5.2 - i * 0.15, 12.8 + i * 0.2, z), 3.6, 4.0, 0.7, 'f_fur_light', rot=(180 + (i % 2) * 10, 0, s * 18))
            if i < 5:
                lame(m, c, P(s, 8.0, 22.0 - i * 0.3, z + 1.0), 3.0, 3.6, 0.6, 'f_fur', rot=(150, 0, s * -60))
    # vieilles balafres (griffures) sur le flanc
    for s in (1, -1):
        for k in range(3):
            box(m, c, s, 9.15 - k * 0.1, 22.0 + k * 1.2, -10.0 + k * 0.8, 0.1, 0.5, 6.0, 'f_mark', pivot=P(s, 9.2, 23.0, -7.0), rotation=[24, 0, 0])

    # ---------------------------------------------------------------- cou court et epais, criniere hirsute
    m.bone('cou', c, [0, 27.0, -17.0])
    ovoide(m, 'cou', [0, 26.0, -14.0], [0, 27.4, -23.0], 6.6, 'f_fur', n=3, ep=0.95, bouts=0.85)
    m.cube('cou', [-6.0, 19.6, -24.0], [12.0, 7.0, 8.0], 'c_mane')                                  # fanon de fourrure
    for i in range(11):
        a = -165 + i * 33
        x = -math.sin(math.radians(a)) * 7.0
        y = 26.6 + math.cos(math.radians(a)) * 6.4
        lame(m, 'cou', [x, y, -18.6], 4.4, 6.0, 0.9, 'c_mane_tuft', rot=(-74 + (i % 2) * 12, 0, a))
    # ---------------------------------------------------------------- tete large et lourde
    m.bone('tete', 'cou', [0, 28.0, -24.0], [8, 0, 0])
    h = 'tete'
    ovoide(m, h, [0, 30.4, -21.6], [0, 28.6, -32.0], 5.8, 'f_fur', n=4, ep=0.9, oeuf=-0.3, bouts=0.65)
    m.cube(h, [-4.6, 32.6, -30.2], [9.2, 1.8, 5.4], 'f_fur_dark')                                 # front plat et large
    m.cube(h, [-4.4, 31.4, -31.6], [8.8, 1.8, 1.6], 'f_fur_dark')                                 # arcades epaisses
    # museau carre, truffe large, babines retroussees (plis), dents du haut
    fuseau(m, h, [0, 29.4, -30.0], [0, 28.4, -37.0], 6.4, 5.0, 'f_fur_light', n=2, ep=0.72)
    m.cube(h, [-2.6, 30.0, -36.4], [5.2, 1.0, 5.0], 'f_fur', pivot=[0, 30.4, -34], rotation=[-8, 0, 0])   # chanfrein plisse
    for k in range(3):
        m.cube(h, [-2.0 + k * 0.1, 30.9, -35.8 + k * 1.4], [4.0 - k * 0.2, 0.4, 0.4], 'f_fur_dark')            # plis du nez
    m.cube(h, [-1.5, 28.8, -38.0], [3.0, 1.6, 1.2], 'f_nose')
    for s in (1, -1):
        # petits yeux enfonces sous l'arcade, lueur
        box(m, h, s, 1.9, 30.8, -31.75, 1.6, 0.8, 0.3, 'f_eye', pivot=P(s, 2.7, 31.2, -31.6), rotation=[0, s * -20, s * 12])
        m.segment(h, P(s, 2.0, 30.6, -31.9), [s * 0.2, -0.7, -0.5], 3.0, 0.5, 0.3, 'f_mark')
        # joues enormes et touffues (favoris en eventail)
        for k in range(3):
            lame(m, h, P(s, 5.0, 26.6 + k * 1.4, -27.0 + k * 1.2), 3.2, 4.6, 1.0, 'c_mane_tuft', rot=(30 - k * 20, 0, s * (-100 + k * 18)))
        # babine retroussee : gencive sombre et rangee de dents
        box(m, h, s, 2.0, 27.0, -36.2, 2.2, 0.9, 4.6, 'f_ear_in')
        for k in range(3):
            m.horn(h, P(s, 2.2 + k * 0.4, 27.0, -35.6 + k * 1.4), [0, -1, 0], 1.0, 0.5, 'k_tooth', parts=1)
        # les sabres : longs, epais, legerement recourbes
        m.horn(h, P(s, 2.0, 27.6, -35.0), [s * 0.05, -1, 0.18], 12.0, 2.2, 'k_tooth', bend=(0, 0, 0.12), parts=5)
        # moustaches
        for k in range(3):
            m.segment(h, P(s, 2.6, 28.4 - k * 0.4, -36.4 + k * 0.5), [s * 1, -0.1 - k * 0.12, 0.3], 5.0, 0.22, 0.22, 'c_whisker')
        # balafre en travers du museau (cote gauche seulement)
        if s > 0:
            m.cube(h, [0.4, 29.6, -35.2], [3.6, 0.3, 0.3], 'f_mark', pivot=[2.2, 29.8, -35.0], rotation=[0, 0, -28])
            m.cube(h, [0.6, 31.6, -33.0], [3.4, 0.3, 0.3], 'f_mark', pivot=[2.2, 31.8, -32.8], rotation=[0, 0, -28])
    # machoire : entrouverte au repos (on voit les crocs du bas), menton massif
    m.bone('machoire', h, [0, 27.0, -24.0], [-14, 0, 0])
    ovoide(m, 'machoire', [0, 26.2, -24.0], [0, 25.6, -35.0], 3.6, 'f_fur_light', n=3, ep=0.6, bouts=0.6, oeuf=-0.2)
    m.cube('machoire', [-2.8, 22.8, -35.6], [5.6, 3.0, 2.2], 'f_fur_light')                         # bride des sabres
    m.cube('machoire', [-2.6, 26.2, -35.0], [5.2, 0.6, 9.0], 'f_ear_in')                                # interieur de la gueule
    for s in (1, -1):
        m.horn('machoire', P(s, 2.0, 26.6, -34.6), [0, 1, 0.1], 1.8, 0.8, 'k_tooth', parts=1)
        for k in range(2):
            m.horn('machoire', P(s, 1.6, 26.6, -32.6 + k * 1.6), [0, 1, 0], 0.9, 0.5, 'k_tooth', parts=1)
    lame(m, 'machoire', [0, 22.8, -32.0], 5.0, 3.0, 0.8, 'c_mane_tuft', rot=(170, 0, 0))            # barbiche
    # petites oreilles rondes, rabattues vers l'arriere (colere), touffe
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        px, py, pz = P(s, 4.0, 33.6, -24.6)
        m.bone(o, h, [px, py, pz], [30, s * -30, s * -40])
        m.cube(o, [px - 1.6, py - 0.3, pz - 0.35], [3.2, 2.6, 0.7], 'c_ear')

    # ---------------------------------------------------------------- pattes avant gigantesques (comme un ours)
    for s in (1, -1):
        e, a, mn = 'epaule_' + cote(s), 'avpatte_' + cote(s), 'main_' + cote(s)
        m.bone(e, c, P(s, 7.0, 25.0, -12.0))
        ovoide(m, e, P(s, 7.4, 30.0, -13.0), P(s, 7.8, 12.0, -11.0), 5.2, 'f_fur', n=4, ep=1.05, oeuf=-0.45, bouts=0.7)
        m.bone(a, e, P(s, 7.8, 12.0, -11.0))
        ovoide(m, a, P(s, 7.8, 13.0, -11.0), P(s, 7.8, 3.0, -12.4), 4.2, 'f_fur', n=3, ep=1.05, oeuf=0.2, bouts=0.85)
        meches(m, a, P(s, 7.8, 11.6, -7.6), 3, 3.4, 5.0, 'f_fur', rot=(160, 0, 0), pas=(0, 0, 0.0), jitter=16)   # franges du coude
        meches(m, e, P(s, 11.0, 18.0, -12.0), 3, 3.2, 4.0, 'f_fur', rot=(170, 0, s * -30), pas=(0, -2.4, 0), jitter=10)
        m.bone(mn, a, P(s, 7.8, 3.0, -12.4))
        box(m, mn, s, 4.4, 0.0, -19.4, 7.0, 3.6, 8.6, 'f_fur_dark')                                    # patte enorme
        box(m, mn, s, 4.8, 3.4, -17.6, 6.2, 1.4, 6.0, 'f_fur')
        for dx in (-2.4, -0.8, 0.8, 2.4):
            m.horn(mn, P(s, 7.9 + dx, 1.4, -19.4), [0, -0.5, -1], 2.8, 1.0, 'f_claw', bend=(0, -0.25, 0), parts=2)   # griffes sorties
        m.horn(mn, P(s, 4.4, 2.2, -14.0), [s * 1, -0.2, -0.6], 1.8, 0.8, 'f_claw', parts=1)           # ergot
    # ---------------------------------------------------------------- pattes arriere puissantes, courtes
    for s in (1, -1):
        cu, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(cu, c, P(s, 6.2, 20.0, 9.0))
        ovoide(m, cu, P(s, 6.2, 24.0, 10.5), P(s, 6.8, 11.0, 6.0), 5.4, 'f_fur', n=4, ep=1.05, oeuf=-0.45, bouts=0.6)
        meches(m, cu, P(s, 9.6, 15.0, 9.0), 3, 3.2, 4.4, 'f_fur', rot=(170, 0, s * -20), pas=(0, 0, 2.2))
        m.bone(ti, cu, P(s, 6.8, 11.0, 6.0))
        ovoide(m, ti, P(s, 6.8, 11.4, 5.6), P(s, 6.8, 5.6, 11.6), 3.2, 'f_fur', n=2, ep=1.0, bouts=0.85)
        m.bone(pi, ti, P(s, 6.8, 5.6, 11.6))
        ovoide(m, pi, P(s, 6.8, 6.2, 11.8), P(s, 6.8, 1.6, 9.8), 2.6, 'f_fur_dark', n=2, ep=1.0, bouts=0.9)
        box(m, pi, s, 4.2, 0.0, 4.4, 5.2, 2.8, 6.6, 'f_fur_dark')
        for dx in (-1.6, 0.0, 1.6):
            m.horn(pi, P(s, 6.8 + dx, 1.0, 4.4), [0, -0.4, -1], 1.8, 0.8, 'f_claw', parts=1)
    # ---------------------------------------------------------------- queue epaisse, touffe au bout
    m.bone('queue1', c, [0, 23.0, 15.0])
    fuseau(m, 'queue1', [0, 23.0, 14.6], [0, 19.6, 21.0], 4.2, 3.4, 'f_fur', n=2, ep=1.0)
    m.bone('queue2', 'queue1', [0, 19.6, 21.0])
    fuseau(m, 'queue2', [0, 19.8, 20.8], [0, 18.6, 26.0], 3.4, 2.6, 'f_fur', n=2, ep=1.0)
    fuseau(m, 'queue2', [0, 18.6, 25.8], [0, 18.2, 29.0], 3.6, 1.2, 'f_tip', n=2, ep=1.0, gonfle=0.6)


def selle(m):
    m.bone('selle', 'corps', [0, SIEGE_Y, SIEGE_Z])
    s_ = 'selle'
    z0, y0 = SIEGE_Z, SIEGE_Y - 2.4
    m.cube(s_, [-8.0, y0 - 1.0, z0 - 6.6], [16.0, 1.4, 13.2], 'k_pelt_dark')                     # tapis de peau
    m.cube(s_, [-4.4, y0 + 0.4, z0 - 4.4], [8.8, 1.6, 8.8], 'f_leather')
    lame(m, s_, [0, y0 + 1.8, z0 + 4.0], 7.6, 3.0, 1.2, 'f_leather', rot=(-18, 0, 0))             # troussequin
    m.horn(s_, [0, y0 + 2.0, z0 - 4.0], [0, 1, -0.4], 4.0, 1.4, 'f_bone', bend=(0, -0.3, -0.3), parts=3)
    for s in (1, -1):
        box(m, s_, s, 8.6, 15.6, z0 - 0.9, 0.6, 15.6, 1.6, 'f_strap', pivot=P(s, 8.8, 31.0, z0), rotation=[0, 0, s * -6])
        box(m, s_, s, 9.6, 18.0, z0 - 1.6, 1.2, 0.6, 3.2, 'f_bone')                               # etrier d'os
        lame(m, s_, P(s, 8.2, y0 - 6.0, z0), 7.0, 5.6, 0.3, 'k_pelt_dark', rot=(0, 90, s * 6))
    # bride : muserolle, montants, rennes
    m.cube(s_, [-4.6, 31.4, -38.8], [9.2, 0.7, 0.8], 'f_strap')
    for s in (1, -1):
        box(m, s_, s, 4.4, 26.6, -36.6, 0.7, 5.4, 0.8, 'f_strap')
        box(m, s_, s, 4.2, 28.4, -37.0, 1.2, 1.2, 1.2, 'f_iron')
        m.segment(s_, P(s, 4.9, 28.8, -36.6), [s * 0.05, 0.16, 1], 33.0, 0.35, 0.35, 'f_strap')


def harnais(m):
    """Harnais de guerre (+ sacoches : le coffre du joueur)."""
    s_ = 'selle'
    z0 = SIEGE_Z
    for s in (1, -1):
        # grand bouclier rond sur chaque flanc : peau tendue, cerclage d'os, ombon de fer a pointe
        cx, cy, cz = 10.0, 24.0, -0.6
        box(m, s_, s, cx, cy - 4.0, cz - 4.0, 0.6, 8.0, 8.0, 'k_hide')
        box(m, s_, s, cx - 0.2, cy - 4.6, cz - 2.6, 0.9, 9.2, 5.2, 'f_bone')
        box(m, s_, s, cx - 0.2, cy - 2.6, cz - 4.6, 0.9, 5.2, 9.2, 'f_bone')
        box(m, s_, s, cx - 0.1, cy - 3.6, cz - 3.6, 0.75, 7.2, 7.2, 'k_hide')
        box(m, s_, s, cx + 0.6, cy - 1.0, cz - 1.0, 0.8, 2.0, 2.0, 'f_iron')
        m.horn(s_, P(s, cx + 1.3, cy, cz), [s * 1, 0, 0], 2.0, 0.9, 'f_iron', parts=2)
        # medaillons d'os pendus en guirlande
        for k in range(4):
            box(m, s_, s, 9.4, 17.4 - (k % 2) * 0.8, z0 + 1.0 + k * 2.2, 0.5, 1.6, 1.6, 'f_bone')
        # sacoches derriere la selle
        box(m, s_, s, 8.0, 21.4, z0 + 5.6, 3.0, 5.0, 5.4, 'f_leather')
        box(m, s_, s, 7.9, 25.8, z0 + 5.4, 3.2, 0.6, 5.8, 'f_strap')
    # totem dans le dos : perche, crane cornu, peau et cristal
    m.segment(s_, [3.6, 32.0, z0 + 6.8], [0.06, 1, 0.12], 18.0, 0.8, 0.8, 'f_wood')
    m.cube(s_, [2.4, 48.0, z0 + 7.8], [3.0, 2.6, 3.0], 'f_bone')
    for s in (1, -1):
        m.horn(s_, [3.9 + s * 1.2, 49.8, z0 + 8.8], [s * 0.6, 0.8, 0.4], 4.6, 0.9, 'k_horn', bend=(0, -0.3, 0.2), parts=3)
    lame(m, s_, [4.0, 39.0, z0 + 7.6], 0.4, 8.0, 4.4, 'k_pelt', rot=(0, 0, 0))
    m.cube(s_, [3.3, 46.0, z0 + 7.4], [1.2, 1.6, 1.2], 'k_ice_glow')
    # collier a pointes de fer autour du cou
    m.bone('armure_cou', 'cou', [0, 26.0, -20.0])
    m.cube('armure_cou', [-7.2, 21.6, -21.0], [14.4, 2.4, 1.4], 'f_iron', pivot=[0, 25, -21], rotation=[24, 0, 0])
    for i in range(7):
        a = -75 + i * 25
        x = math.sin(math.radians(a)) * 6.6
        m.horn('armure_cou', [x, 21.2, -21.6], [x * 0.18, -0.4, -1], 3.0, 1.0, 'f_iron', parts=2)
    # chanfrein : crane de bete sur le front, corne pointue sur le nez, deux cornes enroulees
    m.bone('armure_tete', 'tete', [0, 32.0, -28.0])
    a = 'armure_tete'
    m.cube(a, [-3.4, 33.6, -32.4], [6.8, 1.2, 8.4], 'f_bone')
    fuseau(m, a, [0, 33.4, -31.6], [0, 31.2, -36.0], 4.6, 2.4, 'f_bone', n=2, ep=0.5)
    m.horn(a, [0, 32.4, -34.0], [0, 1, -0.5], 5.0, 1.6, 'f_bone', bend=(0, 0, 0.2), parts=4)
    for s in (1, -1):
        box(m, a, s, 1.0, 33.0, -32.6, 1.6, 1.0, 0.3, 'f_mark')
        m.horn(a, P(s, 2.8, 34.2, -26.6), [s * 0.8, 0.5, 0.6], 6.0, 1.4, 'k_horn', bend=(0, -0.45, 0.2), parts=4)


def grossir_tete(m, e=1.28):
    """Agrandit la tete (et la machoire, les oreilles, le chanfrein) autour de l'attache du cou."""
    o = m.by_name['tete'].pivot
    noms = {'tete', 'machoire', 'oreille_l', 'oreille_r', 'armure_tete'}

    def sc(p):
        return [o[i] + (p[i] - o[i]) * e for i in range(3)]
    for b in m.bones:
        if b.name not in noms:
            continue
        if b.name != 'tete':
            b.pivot = sc(b.pivot)
        for c in b.cubes:
            c.origin = sc(c.origin)
            c.size = [x * e for x in c.size]
            if c.pivot:
                c.pivot = sc(c.pivot)


def build(niveau=0):
    m = Model('smilodon_feroce')
    bete(m)
    if niveau >= 1:
        selle(m)
    if niveau >= 2:
        harnais(m)
    grossir_tete(m)
    chanfrein(m, seuil=1.6, frac=0.22, maxi=1.2, sauf=('f_eye', 'f_nose', 'c_mane', 'c_mane_tuft', 'c_ear', 'k_ice_glow'))
    return m
