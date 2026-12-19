"""Abominotouffe : grosse vache des neiges, enorme toison de laine qui pend jusqu'au sol, cornes
recourbees, petit museau qui sort de la laine.  Version tondue (meme bete, laine coupee ras : on voit
le corps) et petit (veau tout rond)."""
import nord  # noqa: F401
from geo import Model
from dragon import box, P, scale_bones
from formes import chanfrein, lame, fuseau, ovoide
from base import cote, pattes_avant, pattes_arriere


def bete(m, laine=True):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 14, 0])
    c = 'corps'
    ovoide(m, c, [0, 16.0, -14.0], [0, 15.0, 13.0], 8.4, 'f_fur', n=6, ep=1.05, oeuf=-0.25, bouts=0.6)
    ovoide(m, c, [0, 23.0, -11.0], [0, 21.6, 0.0], 4.6, 'f_fur', n=3, ep=0.9, bouts=0.7)        # bosse du garrot
    if laine:
        # toison : grosse masse bouclee + rideaux qui pendent jusqu'aux genoux
        ovoide(m, c, [0, 17.0, -16.0], [0, 16.0, 15.0], 11.0, 'g_laine', n=6, ep=1.0, oeuf=-0.2, bouts=0.6)
        ovoide(m, c, [0, 25.4, -12.0], [0, 23.0, 4.0], 6.0, 'g_laine', n=3, ep=0.9, bouts=0.7)
        for s in (1, -1):
            for k in range(6):
                z = -14.0 + k * 5.0
                m.cube(c, [s * 10.2 - (0.8 if s > 0 else -0.0), 5.0, z], [0.8, 10.0, 5.4], 'g_laine')
        for k in range(4):
            m.cube(c, [-9.0 + k * 4.6, 5.0, 16.6], [4.8, 11.0, 0.8], 'g_laine')
            m.cube(c, [-9.0 + k * 4.6, 6.0, -17.6], [4.8, 9.0, 0.8], 'g_laine')
    else:
        # tondue : touffes ras et marques de ciseaux
        for k in range(5):
            m.cube(c, [-4.0 + (k % 2) * 2, 23.6, -10.0 + k * 4.4], [6.0, 1.0, 3.0], 'g_laine')
    # cou court et tete basse
    m.bone('cou', c, [0, 18.0, -16.0])
    ovoide(m, 'cou', [0, 18.0, -14.0], [0, 15.0, -21.0], 5.6, 'f_fur', n=2, ep=1.0, bouts=0.8)
    m.bone('tete', 'cou', [0, 15.6, -21.0])
    h = 'tete'
    ovoide(m, h, [0, 16.6, -19.6], [0, 13.6, -26.0], 4.8, 'f_fur', n=3, ep=1.0, bouts=0.7)
    fuseau(m, h, [0, 13.6, -25.0], [0, 11.6, -30.0], 5.0, 4.0, 'f_fur_light', n=2, ep=0.8)       # mufle
    m.cube(h, [-2.2, 11.4, -30.6], [4.4, 2.4, 0.8], 'f_nose')
    for s in (1, -1):
        box(m, h, s, 1.0, 12.4, -30.8, 0.8, 0.8, 0.3, 'f_fur_dark')                                # naseaux
        box(m, h, s, 3.6, 16.2, -25.4, 1.4, 1.0, 0.4, 'f_eye')
        # cornes : partent sur les cotes, descendent puis remontent vers l'avant
        m.horn(h, P(s, 3.8, 18.6, -22.0), [s * 1, -0.2, -0.1], 10.0, 2.6, 'k_horn', bend=(s * -0.18, 0.34, -0.2), parts=5)
        o = 'oreille_' + cote(s)
        px, py, pz = P(s, 5.0, 16.6, -21.0)
        m.bone(o, h, [px, py, pz], [0, 0, s * -50])
        m.cube(o, [px - 1.2, py - 0.4, pz - 0.4], [2.4, 3.6, 0.8], 'c_ear')
    if laine:
        ovoide(m, h, [0, 19.2, -20.0], [0, 18.0, -25.6], 4.4, 'g_laine', n=2, ep=0.8, bouts=0.8)   # frange sur les yeux
        lame(m, h, [0, 12.6, -24.0], 5.0, 5.0, 1.0, 'g_laine', rot=(160, 0, 0))                     # barbe
    m.bone('machoire', h, [0, 11.6, -24.0])
    m.cube('machoire', [-2.4, 9.8, -29.6], [4.8, 1.6, 5.6], 'f_fur_light')
    pattes_avant(m, 5.6, 14.0, -10.0, 3.0, sabot='f_claw')
    pattes_arriere(m, 5.4, 14.0, 9.0, 3.0, sabot='f_claw')
    m.bone('queue1', c, [0, 18.0, 14.0])
    fuseau(m, 'queue1', [0, 18.0, 14.0], [0, 12.0, 16.0], 1.6, 1.2, 'f_fur', n=2)
    m.bone('queue2', 'queue1', [0, 12.0, 16.0])
    fuseau(m, 'queue2', [0, 12.0, 16.0], [0, 8.0, 16.6], 2.6, 3.0, 'g_laine', n=1)


def build(variante='laine'):
    """variante : 'laine', 'tondu' ou 'petit'."""
    m = Model('abominotouffe' + ('' if variante == 'laine' else '_' + variante))
    bete(m, laine=variante != 'tondu')
    if variante == 'petit':
        # veau : on retrecit tout, grosse tete, cornes en bourgeons
        h = m.by_name['tete']
        h.cubes = [c for c in h.cubes if c.mat != 'k_horn']
        for s in (1, -1):
            m.horn('tete', P(s, 3.4, 18.4, -22.0), [s * 1, 0.4, 0], 2.0, 2.0, 'k_horn', parts=1)
        scale_bones(m, ['tete', 'machoire', 'oreille_l', 'oreille_r'], m.by_name['tete'].pivot, 1.35)
        scale_bones(m, [b.name for b in m.bones], [0, 0, 0], 0.42)
        m.by_name['root'].pivot = [0, 0, 0]
    chanfrein(m, seuil=1.6, frac=0.2, maxi=1.2, sauf=('f_eye', 'f_nose', 'c_ear'))
    return m
