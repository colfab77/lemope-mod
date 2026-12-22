"""Pingouin, version 4 (retour du 20 decembre : plus haut, moins rond, plus de plumes et plus longues, plus « wow ») :
corps elance, cou plus long, grande crete de plumes rouges qui retombe dans le dos, longues aigrettes dorees
au-dessus des yeux, collerette doree, cape de plumes bleues et turquoise sur les epaules, longue traine de
plumes jusqu'au sol, nageoires frangees.  Le bec en 4 petales reste celui de la version 3."""
import math
import nord  # noqa: F401
import matieres_nord as MN  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, ovoide
import pingouin3 as V3

teinte = V3.teinte


def plume(m, b, depart, d, L, larg, mat, pointe='g_crete2', plat=True):
    """Longue plume : tige coloree puis bout d'une autre couleur, dans la direction d.
    plat=True : large vue de dessus/dos ; False : large vue de profil (crete)."""
    w, h = (larg, 0.55) if plat else (0.55, larg)
    _, fin = m.segment(b, depart, d, L * 0.72, w, h, mat)
    m.segment(b, fin, d, L * 0.32, w * 0.8, h * 0.8 if not plat else h, pointe)


def adulte(m):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 4, 0])
    c = 'corps'
    # corps anguleux (retour du 21 decembre : moins arrondi) : trois blocs qui s'affinent vers le haut
    m.cube(c, [-5.6, 2.6, -4.2], [11.2, 8.4, 9.4], 'f_fur')
    m.cube(c, [-5.0, 11.0, -3.8], [10.0, 7.0, 8.4], 'f_fur')
    m.cube(c, [-4.2, 18.0, -3.2], [8.4, 4.6, 7.0], 'f_fur')
    m.cube(c, [-4.4, 3.4, -4.8], [8.8, 7.4, 0.8], 's_blanc')                          # plastron en plaques
    m.cube(c, [-3.9, 10.6, -4.4], [7.8, 6.6, 0.8], 's_blanc')
    m.cube(c, [-3.2, 17.0, -3.8], [6.4, 3.4, 0.8], 's_blanc')
    for s in (1, -1):                                                                 # aretes du dos
        box(m, c, s, 4.2, 4.0, 3.6, 1.2, 15.0, 1.4, 'f_fur_dark', pivot=P(s, 4.8, 11.5, 4.3), rotation=[4, 0, s * 4])
    for s in (1, -1):
        for k in range(5):
            lame(m, c, P(s, 4.6 - abs(k - 2) * 0.3, 4.0 + k * 3.4, -3.0), 1.1, 3.8, 0.5, 'g_turq', rot=(0, s * 60, 0))
    # collerette de plumes dorees autour du cou
    for k in range(9):
        a = math.radians(-120 + k * 30)
        x, z = math.sin(a) * 4.4, -math.cos(a) * 4.0
        plume(m, c, [x, 22.0, z - 0.6], [math.sin(a) * 0.8, -1.0, -math.cos(a) * 0.8], 5.0, 2.4,
              'g_or' if k % 2 else 'g_crete2', pointe='g_crete')
    # cape de plumes bleues sur les epaules et le dos (trois rangs)
    for r in range(3):
        for k in range(5):
            x = (k - 2) * 2.4
            plume(m, c, [x, 21.4 - r * 3.6, 3.0 + r * 0.9], [x * 0.06, -1.0, 0.32], 7.0 + r * 1.6, 2.8,
                  'g_bleu' if (k + r) % 2 else 'g_turq', pointe='g_or')
    # tete sur un cou plus long
    m.bone('tete', c, [0, 21.6, -1.0])
    h = 'tete'
    m.cube(h, [-3.9, 21.4, -4.0], [7.8, 6.6, 7.4], 'f_fur')
    m.cube(h, [-3.2, 28.0, -3.4], [6.4, 1.2, 6.0], 'f_fur')
    m.cube(h, [-4.3, 25.6, -4.4], [8.6, 1.2, 2.0], 'f_fur_dark')                       # arcade sourciliere
    for s in (1, -1):
        lame(m, h, P(s, 3.6, 22.4, -1.0), 2.4, 3.4, 0.6, 'g_or', rot=(10, s * 80, s * -10))
        box(m, h, s, 2.4, 24.6, -3.6, 2.8, 2.8, 0.5, 's_oeil', pivot=P(s, 3.8, 26.0, -3.3), rotation=[0, s * -40, 0])
        box(m, h, s, 2.0, 27.2, -3.3, 3.4, 0.9, 0.6, 'g_turq', pivot=P(s, 3.8, 27.6, -3.1), rotation=[0, s * -40, 0])
        # longues aigrettes dorees au-dessus des yeux, qui partent vers l'arriere
        for k in range(3):
            plume(m, h, P(s, 3.4, 27.4 - k * 0.7, -2.4 + k * 0.6), [s * 0.45, 0.35 - k * 0.25, 1.0], 11.0 - k * 1.6, 1.4, 'g_or',
                  pointe='g_crete2', plat=False)
    # grande crete rouge : en eventail, les dernieres plumes retombent dans le dos
    for k in range(9):
        t = math.radians(8 + k * 15)
        L = 9.0 + min(k, 5) * 1.4
        plume(m, h, [0, 28.4, -2.4 + k * 0.6], [0, math.cos(t), math.sin(t)], L, 2.8 - k * 0.1, 'g_crete', plat=False)
    for s in (1, -1):
        for k in range(4):
            t = math.radians(20 + k * 22)
            plume(m, h, P(s, 1.0, 28.0, -1.6 + k * 1.0), [s * 0.6, math.cos(t), math.sin(t)], 7.5 - k * 0.6, 2.0, 'g_crete', plat=False)
    V3.bec4(m, h, 24.0, -4.0, 9.0, 2.6)
    # nageoires longues frangees de plumes
    for s in (1, -1):
        a = 'aile_' + ('l' if s > 0 else 'r')
        m.bone(a, c, P(s, 5.2, 19.6, -0.6), [0, 0, s * -8])
        lame(m, a, P(s, 5.5, 19.6, -0.6), 3.6, 14.0, 1.0, 'f_fur', rot=(180, 0, s * -6))
        for k in range(5):
            plume(m, a, P(s, 6.2, 17.0 - k * 2.6, 0.6), [s * 0.2, -0.6, 1.0], 4.0, 1.6, 'g_turq' if k % 2 else 'g_bleu', pointe='g_or')
        p = 'patte_' + ('l' if s > 0 else 'r')
        m.bone(p, 'root', P(s, 2.4, 3.4, 0.0))
        box(m, p, s, 1.4, 1.0, -1.0, 2.0, 3.0, 2.0, 'f_fur_dark')
        box(m, p, s, 0.4, 0.0, -4.4, 4.0, 1.0, 5.0, 'g_or')
        for k in range(3):
            m.horn(p, P(s, 1.0 + k * 1.4, 0.4, -4.4), [0, -0.2, -1], 1.0, 0.5, 'f_claw', parts=1)
    # longue traine de plumes jusqu'au sol
    m.bone('queue', c, [0, 5.0, 5.0])
    for k in range(7):
        x = (k - 3) * 1.4
        mat = ('g_bleu', 'g_turq', 'g_crete')[k % 3]
        plume(m, 'queue', [x, 5.6, 4.6], [(k - 3) * 0.16, -0.3, 1.0], 15.0 - abs(k - 3) * 1.4, 2.4, mat, pointe='g_or')


def build(petit=False):
    if petit:
        return V3.build(True)
    m = Model('pinguin')
    adulte(m)
    chanfrein(m, seuil=2.4, frac=0.08, maxi=0.5, sauf=('f_eye', 's_oeil', 'g_gueule', 'g_or', 'g_bleu', 'g_crete', 'g_crete2',
                                                         'g_turq', 'k_tooth'))
    return m
