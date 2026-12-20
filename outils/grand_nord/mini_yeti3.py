"""Mini yeti, version 3 (description du proprietaire, 20 decembre) : une autre espece de yeti.
Petit cyclope, grande gueule presque toujours ouverte, tres grandes oreilles de lapin, pas de bras,
toutes petites jambes, piquants de herisson sur le dos, longue queue qui lui sert de main et d'arme
(trois griffes au bout).  Pas mignon du tout : aussi feroce que le Grand Yeti."""
import nord  # noqa: F401
import matieres_nord as MN
import simple
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, fuseau, ovoide

#  fourrure, ombre, clair, bout, interieur d'oreille, yeux, nez, griffes, motif, laine
MN.ROBES['mini_yeti3'] = ((190, 216, 232), (120, 150, 186), (226, 240, 248), (40, 50, 80), (170, 110, 140), (230, 50, 40),
                          (40, 50, 80), (30, 34, 50), (90, 110, 150), (220, 236, 246))


def teinte():
    MN.variante('mini_yeti3')
    simple.teinte(oeil=(236, 60, 36), blanc=(246, 236, 200), peau=(190, 216, 232))


def build():
    m = Model('mini_yeti')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 4, 0])
    c = 'corps'
    ovoide(m, c, [0, 2.4, 1.0], [0, 14.0, -0.4], 5.8, 'f_fur', n=5, ep=1.0, oeuf=-0.25, bouts=0.55)
    ovoide(m, c, [0, 3.0, 4.2], [0, 12.0, 4.6], 3.6, 'f_fur_dark', n=3, ep=0.8, bouts=0.6)          # dos plus sombre
    # un seul gros oeil, sourcil epais en V (air mauvais)
    m.cube(c, [-2.2, 9.4, -5.9], [4.4, 4.4, 0.5], 's_oeil')
    m.cube(c, [-2.8, 9.0, -5.7], [5.6, 5.2, 0.4], 'f_fur_dark')
    for s in (1, -1):
        box(m, c, s, 0.0, 13.6, -6.0, 3.4, 1.2, 1.2, 'f_fur_dark', pivot=P(s, 0.0, 14.0, -5.4), rotation=[0, 0, s * -22])
    # grande gueule ouverte : fond rouge, crocs en haut ; la machoire du bas pend
    m.cube(c, [-4.2, 3.6, -5.7], [8.4, 4.8, 1.4], 'g_gueule')
    for k in range(6):
        x = -3.6 + k * 1.44
        m.horn(c, [x, 8.2, -5.8], [0, -1, -0.15], 1.8 if k in (0, 5) else 1.2, 0.7, 'k_tooth', parts=1)
    m.bone('machoire', c, [0, 4.4, -3.0])
    j = 'machoire'
    m.cube(j, [-4.6, 1.6, -6.6], [9.2, 2.0, 4.2], 'f_fur')
    m.cube(j, [-4.0, 3.4, -6.4], [8.0, 0.4, 3.4], 'g_gueule')
    for k in range(5):
        m.horn(j, [-3.2 + k * 1.6, 3.6, -6.2], [0, 1, -0.1], 1.4 if k in (0, 4) else 1.0, 0.6, 'k_tooth', parts=1)
    # tres grandes oreilles de lapin
    for s in (1, -1):
        o, o2 = 'oreille_' + ('l' if s > 0 else 'r'), 'oreille2_' + ('l' if s > 0 else 'r')
        m.bone(o, c, P(s, 2.8, 15.0, 0.0), [-12, 0, s * -18])
        box(m, o, s, 1.6, 14.4, -0.8, 2.8, 8.0, 1.4, 'f_fur')
        box(m, o, s, 1.9, 15.4, -1.0, 2.2, 6.6, 0.4, 'f_ear_in')
        m.bone(o2, o, P(s, 3.0, 22.2, 0.0), [-20, 0, s * -10])
        box(m, o2, s, 1.7, 22.0, -0.7, 2.6, 6.0, 1.2, 'f_fur')
        box(m, o2, s, 2.0, 22.4, -0.9, 2.0, 4.0, 0.4, 'f_ear_in')
        box(m, o2, s, 1.8, 27.6, -0.6, 2.4, 1.4, 1.0, 'f_tip')
    # piquants de herisson sur le dos et le haut du crane
    for r in range(4):
        for k in range(5):
            x = (k - 2) * 2.0
            y = 6.0 + r * 2.4
            z = 4.6 - r * 0.9
            m.horn(c, [x, y, z], [x * 0.12, 0.35 + r * 0.25, 1.0], 3.6 + (r % 2) * 1.0, 1.2, 'g_epine', parts=2)
    for k in range(3):
        m.horn(c, [(k - 1) * 2.0, 14.0, -1.6], [(k - 1) * 0.2, 1.0, 0.6], 3.0, 1.0, 'g_epine', parts=2)
    # toutes petites jambes
    for s in (1, -1):
        p = 'patte_' + ('l' if s > 0 else 'r')
        m.bone(p, 'root', P(s, 2.6, 3.0, 0.0))
        box(m, p, s, 1.6, 0.8, -1.2, 2.2, 2.4, 2.2, 'f_fur_dark')
        box(m, p, s, 1.4, 0.0, -2.6, 2.6, 0.9, 3.2, 'f_tip')
        for k in range(3):
            m.horn(p, P(s, 1.8 + k * 0.9, 0.4, -2.6), [0, -0.2, -1], 1.0, 0.45, 'f_claw', parts=1)
    # longue queue-main : quatre troncons qui remontent dans le dos, trois griffes au bout
    m.bone('queue1', c, [0, 4.0, 5.0])
    fuseau(m, 'queue1', [0, 4.0, 4.6], [0, 4.6, 10.0], 2.6, 2.2, 'f_fur_dark', n=2)
    m.bone('queue2', 'queue1', [0, 4.6, 10.0])
    fuseau(m, 'queue2', [0, 4.6, 10.0], [0, 9.0, 13.0], 2.2, 1.9, 'f_fur_dark', n=2)
    m.bone('queue3', 'queue2', [0, 9.0, 13.0])
    fuseau(m, 'queue3', [0, 9.0, 13.0], [0, 14.0, 12.6], 1.9, 1.7, 'f_fur_dark', n=2)
    m.bone('queue4', 'queue3', [0, 14.0, 12.6])
    m.cube('queue4', [-1.6, 14.0, 10.8], [3.2, 3.0, 3.4], 'f_tip')                             # « paume »
    for k in range(3):
        a = (k - 1) * 0.6
        m.horn('queue4', [(k - 1) * 1.1, 16.4, 11.0], [a, 0.5, -1.0], 3.6, 0.9, 'f_claw', bend=(0, -0.25, 0), parts=3)
    chanfrein(m, seuil=1.6, frac=0.22, maxi=1.0, sauf=('s_oeil', 'g_gueule', 'k_tooth', 'g_epine', 'f_ear_in', 'f_claw'))
    return m
