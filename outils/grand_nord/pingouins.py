"""Pingouin du Grand Nord : predateur des mers, noir et blanc, bec jaune qui s'ouvre en QUATRE
(dents en rangs, gueule rouge sang), plastron tache de sang, yeux rouges ; passif envers le joueur.
Bebe pingouin : petite boule de duvet gris, grosse tete, bec qui s'ouvre en deux, tout maladroit."""
import nord  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, fuseau, ovoide
from base import cote


def bec_quatre(m, h, y, z, L, r):
    """Quatre petales de bec (haut, bas, gauche, droite) qui se rejoignent en pointe ; chaque petale est un os."""
    pointe = [0, y - 0.4, z - L]
    for nom, (dx, dy) in (('bec_haut', (0, 1)), ('bec_bas', (0, -1)), ('bec_cote_l', (1, 0)), ('bec_cote_r', (-1, 0))):
        base = [dx * r * 0.62, y + dy * r * 0.62, z]
        m.bone(nom, h, base)
        d = [pointe[i] - base[i] for i in range(3)]
        m.horn(nom, base, d, L * 0.98, r * 1.05, 'g_bec', parts=3)
        # dents sur la face interieure du petale
        for k in range(3):
            t = 0.18 + k * 0.24
            p = [base[i] + d[i] * t for i in range(3)]
            m.horn(nom, p, [-dx * 0.9, -dy * 0.9, -0.3], 1.3 - k * 0.25, 0.45, 'k_tooth', parts=1)
    # gueule rouge au fond (visible quand le bec s'ouvre)
    m.cube(h, [-r * 0.8, y - r * 0.8, z + 0.1], [r * 1.6, r * 1.6, 1.2], 'g_gueule')


def adulte(m):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 5, 0])
    c = 'corps'
    ovoide(m, c, [0, 3.6, 0.6], [0, 19.0, -0.6], 6.2, 'f_fur', n=6, ep=1.0, oeuf=-0.35, bouts=0.5)          # dos noir
    ovoide(m, c, [0, 4.4, -1.6], [0, 17.0, -2.0], 5.0, 'f_fur_light', n=5, ep=1.0, oeuf=-0.3, bouts=0.5)    # plastron blanc
    for (x, y, sx, sy) in ((-2.4, 9.0, 3.0, 2.2), (0.6, 12.6, 2.4, 3.4), (-0.8, 6.4, 3.6, 1.6), (1.8, 15.0, 1.6, 1.6)):
        m.cube(c, [x, y, -7.1], [sx, sy, 0.6], 'g_sang')                                                    # sang de la chasse
    m.bone('tete', c, [0, 17.0, -1.0])
    h = 'tete'
    ovoide(m, h, [0, 16.6, 0.2], [0, 24.6, -1.2], 4.6, 'f_fur', n=4, ep=1.0, oeuf=-0.2, bouts=0.55)
    for s in (1, -1):
        box(m, h, s, 2.6, 19.6, -4.6, 1.8, 2.6, 1.4, 'g_gueule')                                              # joues rouges
        box(m, h, s, 2.2, 21.4, -4.9, 1.4, 1.0, 0.4, 'f_eye')
        box(m, h, s, 1.8, 22.6, -4.9, 2.2, 0.6, 0.6, 'f_fur_dark')                                            # sourcil mechant
    bec_quatre(m, h, 20.4, -4.4, 8.4, 2.0)
    # nageoires (ailes) : longues lames tranchantes
    for s in (1, -1):
        a = 'aile_' + cote(s)
        m.bone(a, c, P(s, 5.4, 16.4, -0.4), [0, 0, s * -10])
        lame(m, a, P(s, 5.8, 16.6, -0.4), 3.2, 11.0, 1.0, 'f_fur', rot=(180, 0, s * -8))
        lame(m, a, P(s, 5.9, 6.2, -0.4), 1.6, 2.0, 0.8, 'g_sang', rot=(180, 0, s * -8))
    # pattes courtes, grands pieds palmes
    for s in (1, -1):
        p = 'patte_' + cote(s)
        m.bone(p, 'root', P(s, 2.6, 4.0, 0.0))
        box(m, p, s, 1.6, 1.0, -1.0, 2.0, 3.4, 2.0, 'f_fur_dark')
        box(m, p, s, 0.8, 0.0, -4.2, 3.6, 1.0, 4.6, 'f_claw')
        for k in range(3):
            m.horn(p, P(s, 1.2 + k * 1.4, 0.4, -4.2), [0, -0.2, -1], 1.2, 0.5, 'f_nose', parts=1)
    m.bone('queue', c, [0, 4.6, 5.6])
    lame(m, 'queue', [0, 4.6, 5.4], 3.6, 4.0, 0.8, 'f_fur', rot=(-120, 0, 0))


def bebe(m):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 2, 0])
    c = 'corps'
    ovoide(m, c, [0, 1.4, 0.4], [0, 7.6, -0.2], 3.6, 'f_fur', n=4, ep=1.0, bouts=0.55)
    ovoide(m, c, [0, 2.0, -1.0], [0, 6.6, -1.2], 2.6, 'f_fur_light', n=3, ep=1.0, bouts=0.5)
    for k in range(5):                                                                                       # duvet qui depasse
        lame(m, c, [(k - 2) * 1.4, 7.0 - (k % 2), 1.0], 1.6, 1.6, 0.4, 'c_mane_tuft', rot=(-30, 0, (k - 2) * 25))
    m.bone('tete', c, [0, 7.4, -0.4])
    h = 'tete'
    ovoide(m, h, [0, 7.0, 0.2], [0, 13.6, -0.8], 3.8, 'f_fur', n=4, ep=1.0, bouts=0.6)
    lame(m, h, [0, 13.2, -0.6], 1.4, 2.2, 0.4, 'c_mane_tuft', rot=(10, 0, 20))                               # epi sur la tete
    for s in (1, -1):
        box(m, h, s, 1.0, 10.4, -4.2, 1.6, 1.8, 0.6, 'f_fur_light')                                           # masque clair
        box(m, h, s, 1.2, 10.8, -4.5, 1.0, 1.0, 0.4, 'f_eye')                                                 # gros yeux
    # bec en deux : haut et bas
    m.bone('bec_haut', h, [0, 9.8, -3.6])
    m.horn('bec_haut', [0, 9.8, -3.6], [0, -0.3, -1], 2.8, 1.6, 'g_bec', parts=2)
    m.bone('bec_bas', h, [0, 8.8, -3.4])
    m.horn('bec_bas', [0, 8.8, -3.4], [0, 0.2, -1], 2.4, 1.3, 'g_bec', parts=2)
    m.cube(h, [-0.9, 8.6, -3.8], [1.8, 1.4, 0.6], 'g_gueule')
    for s in (1, -1):
        a = 'aile_' + cote(s)
        m.bone(a, c, P(s, 3.2, 6.6, -0.2), [0, 0, s * -20])
        lame(m, a, P(s, 3.4, 6.8, -0.2), 1.8, 4.2, 0.6, 'f_fur', rot=(180, 0, s * -10))
        p = 'patte_' + cote(s)
        m.bone(p, 'root', P(s, 1.4, 1.6, 0.0))
        box(m, p, s, 0.4, 0.0, -2.6, 2.2, 0.8, 3.0, 'f_claw')
        box(m, p, s, 0.9, 0.6, -0.8, 1.2, 1.4, 1.2, 'f_fur_dark')


def build(petit=False):
    m = Model('pinguin_bebe' if petit else 'pinguin')
    (bebe if petit else adulte)(m)
    chanfrein(m, seuil=1.6, frac=0.22, maxi=1.0, sauf=('f_eye', 'f_nose', 'g_sang', 'g_gueule', 'g_bec', 'k_tooth', 'c_mane_tuft'))
    return m
