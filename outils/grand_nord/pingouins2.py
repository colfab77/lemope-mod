"""Pingouin, version 2 : on repart du modele d'origine du mod (noir et blanc, crete rouge, bec orange)
en le rendant plus vivant : long bec pointu qui s'ouvre en deux (rouge dedans, petites dents),
gros yeux ronds, crete de plumes rouges.  Bebe : boule de duvet gris, gros yeux, petite crete."""
import nord  # noqa: F401
import simple
from geo import Model
from dragon import box, P

COULEURS = dict(noir=(34, 36, 46), noir2=(24, 26, 34), blanc=(238, 238, 232), bec=(242, 168, 40), rouge=(196, 34, 40),
                gueule=(176, 40, 52), oeil=(246, 196, 50), peau=(34, 36, 46), duvet=(172, 174, 184), patte=(236, 150, 40))


def teinte():
    simple.teinte(**COULEURS)


def oeil(m, b, x, y, z, t):
    for s in (1, -1):
        box(m, b, s, x, y, z, t, t, 0.4, 's_oeil')


def adulte(m):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 4, 0])
    c = 'corps'
    m.cube(c, [-4, 3, -3.5], [8, 11, 7], 's_noir')
    m.cube(c, [-3.5, 14, -3], [7, 1, 6], 's_noir')
    m.cube(c, [-3, 3.5, -3.9], [6, 10, 0.5], 's_blanc')                 # plastron
    m.cube(c, [-3.5, 2, -3], [7, 1, 6], 's_noir2')                      # bas du ventre
    m.bone('tete', c, [0, 15, -0.5])
    h = 'tete'
    m.cube(h, [-3, 15, -3.5], [6, 6, 6], 's_noir')
    m.cube(h, [-3.1, 15.1, -3.7], [6.2, 2.4, 5.0], 's_blanc')            # joues et gorge blanches
    oeil(m, h, 0.6, 17.7, -3.85, 2.4)
    for s in (1, -1):
        box(m, h, s, 0.7, 20.0, -3.7, 2.4, 0.5, 0.3, 's_noir2')            # sourcil
    # crete rouge : trois plumes en eventail
    for k, (z, a, L) in enumerate(((-2.0, -10, 4.5), (-0.6, -35, 4.0), (0.8, -60, 3.2))):
        m.cube(h, [-0.8, 21, z], [1.6, L, 1.4], 's_rouge', pivot=[0, 21, z + 0.7], rotation=[a, 0, 0])
    for s in (1, -1):
        m.cube(h, [-0.5, 21, -1.4], [1.0, 3.2, 1.2], 's_rouge', pivot=[0, 21, -0.8], rotation=[-20, 0, s * 28])
    # long bec pointu en deux parties
    m.bone('bec_haut', h, [0, 17.3, -3.5])
    m.cube('bec_haut', [-1.3, 17.3, -8.5], [2.6, 1.5, 5.2], 's_bec')
    m.cube('bec_haut', [-0.8, 17.3, -10.7], [1.6, 1.1, 2.3], 's_bec')
    for k in range(3):
        m.cube('bec_haut', [-0.9 + k * 0.7, 16.9, -8.2 + k * 1.2], [0.4, 0.4, 0.4], 's_blanc')
    m.bone('bec_bas', h, [0, 17.1, -3.5])
    m.cube('bec_bas', [-1.1, 16.0, -8.2], [2.2, 1.1, 4.8], 's_bec')
    m.cube('bec_bas', [-0.7, 16.0, -9.8], [1.4, 0.8, 1.7], 's_bec')
    m.cube('bec_bas', [-0.9, 16.9, -7.9], [1.8, 0.3, 4.2], 's_gueule')
    for s in (1, -1):
        a = 'aile_' + ('l' if s > 0 else 'r')
        m.bone(a, c, P(s, 4, 13.5, 0))
        box(m, a, s, 4, 4.5, -1.5, 1, 9, 3, 's_noir')
        box(m, a, s, 4.05, 4.5, -1.6, 1, 1.2, 3.2, 's_blanc')            # bout des nageoires
        p = 'patte_' + ('l' if s > 0 else 'r')
        m.bone(p, 'root', P(s, 2, 3, 0))
        box(m, p, s, 1.2, 1, -1, 1.6, 2.2, 1.6, 's_patte')
        box(m, p, s, 0.6, 0, -3.6, 2.8, 1, 3.6, 's_patte')
    m.bone('queue', c, [0, 4, 3.5])
    m.cube('queue', [-1.5, 3, 3.3], [3, 1, 2.6], 's_noir2', pivot=[0, 3.5, 3.5], rotation=[20, 0, 0])


def bebe(m):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 1, 0])
    c = 'corps'
    m.cube(c, [-3, 1, -2.5], [6, 6, 5], 's_duvet')
    m.cube(c, [-2, 1.5, -2.8], [4, 4.5, 0.4], 's_blanc')
    m.bone('tete', c, [0, 7, -0.3])
    h = 'tete'
    m.cube(h, [-2.6, 7, -2.8], [5.2, 5, 5], 's_duvet')
    m.cube(h, [-2.7, 7.1, -3.0], [5.4, 2.6, 2.0], 's_blanc')
    oeil(m, h, 0.4, 9.2, -3.15, 1.8)
    m.cube(h, [-0.3, 12, -1.2], [0.6, 1.6, 1.4], 's_rouge', pivot=[0, 12, -0.5], rotation=[-25, 0, 0])
    m.bone('bec_haut', h, [0, 8.9, -2.8])
    m.cube('bec_haut', [-0.8, 8.5, -4.9], [1.6, 0.9, 2.2], 's_bec')
    m.bone('bec_bas', h, [0, 8.4, -2.8])
    m.cube('bec_bas', [-0.6, 7.8, -4.5], [1.2, 0.7, 1.8], 's_bec')
    for s in (1, -1):
        a = 'aile_' + ('l' if s > 0 else 'r')
        m.bone(a, c, P(s, 3, 6.5, -0.2))
        box(m, a, s, 3, 2.6, -1, 0.8, 4, 2, 's_duvet')
        p = 'patte_' + ('l' if s > 0 else 'r')
        m.bone(p, 'root', P(s, 1.4, 1, 0))
        box(m, p, s, 0.4, 0, -2.6, 2, 0.8, 2.8, 's_patte')


def build(petit=False):
    m = Model('pinguin_bebe' if petit else 'pinguin')
    (bebe if petit else adulte)(m)
    return m
