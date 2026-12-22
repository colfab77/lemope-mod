"""Nouvelle armure du guerrier necromancien : os ivoire et or (les couleurs d'origine), ames vertes.

Dessinee sur le corps du joueur (tete 8x8x8, corps 8x12x4, bras et jambes 4x12x4), avec les os attendus par
une armure GeckoLib : armorHead, armorBody, armorRightArm, armorLeftArm, armorRightLeg, armorLeftLeg,
armorRightBoot, armorLeftBoot. L'os 'mannequin_*' ne sert qu'aux apercus.
"""
import math
import chemins_chevaliers  # noqa: F401
import matieres_chevaliers  # noqa: F401
from geo import Model
from chevalier import bx, eclat


def cote(s):
    return 'Left' if s > 0 else 'Right'


def mannequin(m):
    m.bone('mannequin', None, [0, 0, 0])
    m.cube('mannequin', [-4, 24, -4], [8, 8, 8], 'p_peau')
    m.cube('mannequin', [-4, 12, -2], [8, 12, 4], 'p_tissu')
    for s in (1, -1):
        bx(m, 'mannequin', s, 4, 12, -2, 4, 12, 4, 'p_peau')
        bx(m, 'mannequin', s, 0, 0, -2, 4, 12, 4, 'p_tissu')


def tete(m):
    h = 'armorHead'
    m.bone(h, None, [0, 24, 0])
    m.cube(h, [-4.4, 24.4, -3.2], [8.8, 8.2, 7.7], 'n_cuir')
    m.cube(h, [-4.0, 24.6, -4.3], [8.0, 7.6, 1.4], 'n_vide')
    for s in (1, -1):
        # masque de crane : pommettes, arcades, machoire pendante, dents
        bx(m, h, s, 0.0, 29.6, -5.7, 4.9, 2.6, 1.3, 'n_os', rot=(8, -20, 9), piv=(0, 29.6, -5.7))
        bx(m, h, s, 1.0, 28.3, -5.0, 2.6, 1.3, 0.7, 'n_ame', rot=(0, -18, 10), piv=(1, 28.6, -5.0))
        bx(m, h, s, 1.4, 26.0, -5.4, 3.2, 2.3, 1.2, 'n_os', rot=(-6, -26, -8), piv=(1.4, 27, -5.4))
        bx(m, h, s, 3.9, 24.2, -4.4, 1.0, 5.4, 4.6, 'n_os', rot=(-8, 0, 3))
        for k in range(3):
            bx(m, h, s, 0.15 + k * 1.05, 25.0 + k * 0.1, -5.5 + k * 0.35, 0.8, 1.6 - k * 0.2, 0.6, 'n_vieil')
        bx(m, h, s, 0, 24.0, -5.4, 3.7, 1.2, 1.1, 'n_or', rot=(0, -20, 6), piv=(0, 24, -5.4))
        # cotes du casque : trois lames d'os superposees
        for k in range(3):
            bx(m, h, s, 4.3 + k * 0.15, 30.8 - k * 2.3, -2.4 + k * 0.7, 0.8, 2.7, 6.0 - k * 0.6, 'n_os' if k % 2 == 0 else 'n_vieil', rot=(-12, 0, 5))
        # cornes en croissant (la signature de l'ancien modele)
        m.horn(h, [s * 4.4, 30.6, 0.4], [s * 1, 0.05, 0.1], 9.5, 1.9, 'n_os', bend=(-s * 0.22, 0.42, -0.05), parts=7)
        m.cube(h, [s * 5.4 - 0.6, 29.5, -0.7], [1.2, 2.3, 2.3], 'n_or')
        m.horn(h, [s * 4.2, 26.6, 1.8], [s * 1, -0.1, 0.4], 5.0, 1.3, 'n_os', bend=(-s * 0.16, 0.45, 0.05), parts=5)
    # mitre d'os a arete d'or
    for k, (w, y, z0, prof) in enumerate(((7.4, 32.0, -4.4, 8.4), (5.6, 33.4, -3.8, 7.0), (3.8, 34.8, -3.0, 5.2), (2.2, 36.2, -2.2, 3.6))):
        m.cube(h, [-w / 2, y, z0], [w, 1.7, prof], 'n_os' if k % 2 == 0 else 'n_vieil')
    m.cube(h, [-0.6, 29.8, -6.2], [1.2, 7.6, 1.4], 'n_or', pivot=[0, 30, -6], rotation=[16, 0, 0])
    m.horn(h, [0, 36.8, -2.6], [0, 1, -0.05], 3.6, 1.3, 'n_or', bend=(0, 0, 0.12), parts=3)
    m.cube(h, [-0.9, 32.0, -6.2], [1.8, 1.8, 0.8], 'n_ame', pivot=[0, 32.9, -5.8], rotation=[14, 0, 45])
    m.cube(h, [-0.7, 27.0, -5.5], [1.4, 1.3, 0.6], 'n_vide')
    for k in range(4):                                         # vertebres sur la nuque
        m.cube(h, [-1.0, 31.4 - k * 2.0, 4.2], [2.0, 1.4, 1.5], 'n_vieil')
        m.segment(h, [0, 32.1 - k * 2.0, 5.4], [0, 0.5, 1], 2.2 - k * 0.2, 0.8, 0.8, 'n_os')


def buste(m):
    b = 'armorBody'
    m.bone(b, None, [0, 24, 0])
    m.cube(b, [-4.3, 14.0, -2.4], [8.6, 10.2, 4.8], 'n_cuir')
    m.cube(b, [-2.2, 17.8, -3.2], [4.4, 4.4, 1.2], 'n_vide')
    m.cube(b, [-1.3, 18.8, -3.7], [2.6, 2.6, 1.2], 'n_ame', pivot=[0, 20.1, -3.2], rotation=[0, 0, 45])
    m.cube(b, [-0.6, 21.6, -4.3], [1.2, 2.6, 1.0], 'n_or')
    m.cube(b, [-0.6, 14.8, -4.2], [1.2, 3.4, 1.0], 'n_or')
    for s in (1, -1):
        # cage thoracique : quatre cotes qui se referment devant le coeur d'ames
        for k in range(4):
            y = 22.4 - k * 2.0
            r = 4.9 - k * 0.25
            pts = [[s * 0.6, y + 0.5, 3.0], [s * r, y + 0.4, 2.0], [s * (r + 0.4), y - 0.3, -1.8], [s * (r - 1.6), y - 0.9, -4.0],
                   [s * (0.5 if k in (0, 3) else 1.7), y - 1.1, -4.4]]
            m.polyline(b, pts, 1.1, 1.3, 'n_os' if k % 2 == 0 else 'n_vieil')
        # ventre : lames d'os en chevron
        for k in range(2):
            bx(m, b, s, 0, 13.4 + k * 1.6, -3.4, 4.3, 1.7, 1.0, 'n_os' if k else 'n_vieil', rot=(0, -10, 12), piv=(0, 14 + k * 1.6, -3.4))
        # gorgerin et col de cotes dressees
        bx(m, b, s, 0.3, 23.0, -3.6, 4.0, 1.6, 1.2, 'n_or', rot=(0, -12, 10), piv=(0.3, 23, -3.6))
        # grandes cotes-ailes dans le dos
        for k, (y, L, dy) in enumerate(((22.6, 10.5, 0.75), (19.8, 9.0, 0.35), (17.2, 7.0, 0.0))):
            q = m.horn(b, [s * 0.8, y, 3.2], [s * 1, dy, 0.75], L, 1.5 - k * 0.15, 'n_os', bend=(s * 0.02, 0.20, -0.22), parts=6)
            m.segment(b, q, [s * 0.3, 1, -0.4], 1.6, 0.6, 0.6, 'n_or')
    for k in range(6):                                         # colonne vertebrale
        m.cube(b, [-1.1, 22.0 - k * 1.8, 2.6], [2.2, 1.3, 1.7], 'n_os')
        m.segment(b, [0, 22.6 - k * 1.8, 4.0], [0, 0.4, 1], 1.8, 0.8, 0.8, 'n_or' if k % 2 == 0 else 'n_vieil')


def bras(m):
    for s in (1, -1):
        a = 'armor%sArm' % cote(s)
        m.bone(a, None, [s * 5, 22, 0])
        piv = (4.6, 24, 0)
        # epauliere : crane d'animal, lames d'or en etages
        bx(m, a, s, 3.6, 22.4, -3.3, 6.2, 2.6, 6.6, 'n_os', rot=(0, 0, -10), piv=piv)
        bx(m, a, s, 4.6, 20.8, -3.0, 5.2, 2.0, 6.0, 'n_vieil', rot=(0, 0, -16), piv=piv)
        bx(m, a, s, 5.2, 19.4, -2.8, 4.4, 1.8, 5.6, 'n_os', rot=(0, 0, -22), piv=piv)
        bx(m, a, s, 4.0, 24.8, -3.5, 5.4, 0.8, 7.0, 'n_or', rot=(0, 0, -10), piv=piv)
        for z in (-2.2, 0.2, 2.6):
            m.horn(a, [s * 8.4, 24.2, z], [s * 1, 0.55, z * 0.08], 4.6 - abs(z) * 0.4, 1.2, 'n_or' if z == 0.2 else 'n_os', bend=(-s * 0.05, 0.28, 0), parts=4)
        bx(m, a, s, 5.4, 22.8, -3.8, 2.2, 1.4, 0.7, 'n_vide', rot=(0, 0, -10), piv=piv)
        bx(m, a, s, 5.9, 22.95, -3.95, 1.0, 1.0, 0.5, 'n_ame', rot=(0, 0, -10), piv=piv)
        # avant-bras : deux os longs, manchette runique, griffe au coude
        bx(m, a, s, 3.7, 12.6, -2.4, 4.7, 5.0, 4.8, 'n_rune')
        bx(m, a, s, 3.5, 16.6, -2.6, 5.1, 1.2, 5.2, 'n_or')
        bx(m, a, s, 8.0, 12.2, -1.8, 1.1, 5.8, 1.3, 'n_os', rot=(0, 0, -4))
        bx(m, a, s, 8.0, 12.2, 0.6, 1.1, 5.8, 1.3, 'n_os', rot=(0, 0, -4))
        bx(m, a, s, 3.6, 11.9, -2.5, 4.9, 1.1, 5.0, 'n_vieil')
        m.horn(a, [s * 7.6, 17.0, 1.6], [s * 0.5, 0.5, 1], 3.4, 1.1, 'n_os', bend=(0, 0.2, 0), parts=3)


def jambes(m):
    for s in (1, -1):
        j = 'armor%sLeg' % cote(s)
        m.bone(j, None, [s * 2, 12, 0])
        bx(m, j, s, -0.2, 5.2, -2.4, 4.5, 7.0, 4.8, 'n_cuir')
        bx(m, j, s, 0.3, 6.6, -3.0, 3.4, 4.6, 1.0, 'n_os')
        bx(m, j, s, 3.9, 6.0, -2.0, 0.9, 6.4, 4.0, 'n_os', rot=(0, 0, 9), piv=(4.2, 12.4, 0))
        bx(m, j, s, 4.3, 5.0, -1.4, 0.8, 4.0, 2.8, 'n_vieil', rot=(0, 0, 14), piv=(4.2, 12.4, 0))
        # genou : petit crane
        bx(m, j, s, 0.5, 4.4, -3.7, 3.0, 2.6, 1.6, 'n_os')
        bx(m, j, s, 0.8, 5.3, -3.9, 0.9, 0.8, 0.4, 'n_ame')
        bx(m, j, s, 2.3, 5.3, -3.9, 0.9, 0.8, 0.4, 'n_ame')
        m.horn(j, [s * 2, 6.6, -3.2], [0, 1, -0.5], 2.4, 1.0, 'n_or', parts=3)
        # ceinture et pans d'etoffe
        bx(m, j, s, 0, 11.2, -2.9, 4.6, 1.5, 5.8, 'n_or')
        bx(m, j, s, 0.0, 2.6, -3.35, 1.7, 9.0, 0.3, 'n_tissu', rot=(3, 0, 0), piv=(0, 12, -3.2))
        bx(m, j, s, 0.0, 1.6, 3.0, 4.2, 10.0, 0.3, 'n_tissu', rot=(-6, 0, 3), piv=(0, 12, 3))


def bottes(m):
    for s in (1, -1):
        p = 'armor%sBoot' % cote(s)
        m.bone(p, None, [s * 2, 12, 0])
        bx(m, p, s, -0.1, 0, -2.4, 4.3, 5.4, 4.8, 'n_rune')
        bx(m, p, s, 0.4, 1.0, -3.0, 3.2, 4.0, 1.0, 'n_os')
        bx(m, p, s, -0.2, 4.4, -2.7, 4.5, 1.1, 5.4, 'n_or')
        bx(m, p, s, -0.1, 0, -4.2, 4.2, 1.6, 2.2, 'n_vieil')
        for k in range(3):
            m.horn(p, [s * (0.8 + k * 1.3), 0.7, -4.0], [0, 0.15, -1], 2.0, 0.9, 'n_os', bend=(0, -0.35, 0), parts=2)
        m.horn(p, [s * 4.0, 4.6, 0.6], [s * 0.8, 0.7, 0.5], 3.4, 1.0, 'n_os', bend=(0, 0.2, 0), parts=3)


def build(avec_corps=False):
    m = Model('armure_guerrier_necromancien')
    if avec_corps:
        mannequin(m)
    tete(m)
    buste(m)
    bras(m)
    jambes(m)
    bottes(m)
    return m
