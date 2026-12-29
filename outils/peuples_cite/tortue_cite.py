"""Tortue de la cite : l'Alchimiste du lotus (Laboratoire). Modele neuf, meme identite que les tortues du mod :
peau verte, carapace orange, lotus et cuivre."""
import math
import os
import sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'aubains'))
import chemins_aubains  # noqa: E402,F401
import matieres_aubains as MA  # noqa: E402
import matieres_epique as ME  # noqa: E402
import variantes  # noqa: E402,F401
import dense2  # noqa: E402
from variantes import lotus  # noqa: E402
from aubains import jupe  # noqa: E402
from formes_epique import P, cote, plume, chaine  # noqa: E402
from geo import Model  # noqa: E402

#   peau, peau claire, ecailles de carapace, bord de carapace, lueur des fioles
VARIANTES = [((104, 152, 74), (196, 200, 124), (206, 110, 40), (120, 56, 28), (120, 255, 160)), ((70, 130, 122), (190, 214, 190), (70, 104, 150), (36, 52, 86), (255, 190, 70)),
             ((150, 140, 86), (222, 210, 160), (150, 44, 40), (76, 24, 28), (120, 220, 255)), ((96, 104, 100), (186, 190, 176), (92, 122, 66), (44, 60, 38), (220, 120, 255))]
pack = dense2.pack
POSE = {'bras_r': (20, 0, -12, 0, 0, 0), 'avbras_r': (50, 0, 0, 0, 0, 0), 'arme': (-70, 0, 6, 0, 0, 0), 'bras_l': (30, 0, 12, 0, 0, 0), 'avbras_l': (60, 0, 0, 0, 0, 0), 'arme_g': (-90, 0, 0, 0, 0, 0)}


def fonce(c, k):
    return tuple(int(x * k) for x in c)


def fiole(m, b, x, y, z, e=1.0, mat='t_potion'):
    m.cube(b, [x - 1.3 * e, y, z - 1.3 * e], [2.6 * e, 2.4 * e, 2.6 * e], mat); m.cube(b, [x - .6 * e, y + 2.4 * e, z - .6 * e], [1.2 * e, 1.6 * e, 1.2 * e], 't_verre'); m.cube(b, [x - .8 * e, y + 3.9 * e, z - .8 * e], [1.6 * e, .8 * e, 1.6 * e], 'k_bois')


def faire(v):
    MA.naissance('tortue')
    peau, clair, ec, bord, lueur = VARIANTES[v]
    M = ME.MATIERES
    M['t_peau'] = ('ecaille', fonce(peau, .92), tuple(min(255, int(x * 1.12)) for x in peau))
    M['t_clair'] = ('peau', clair, fonce(clair, .8))
    M['t_carap'] = ('kerat', fonce(ec, .72), tuple(min(255, int(x * 1.25)) for x in ec))
    M['t_bord'] = ('kerat', bord, tuple(min(255, int(x * 1.5)) for x in bord))
    M['t_potion'] = ('lueur',) + tuple(M['a_lueur'][1:]) if 'a_lueur' in M else ('lueur', lueur, lueur)
    M['t_verre'] = ('glace', (120, 176, 170), (226, 255, 246))
    M['t_cuivre'] = ('metal', (132, 66, 40), (244, 160, 104))
    m = Model('tortue_cite')
    b, t, h = 'bassin', 'torse', 'tete'
    m.bone('root', None, [0, 0, 0]); m.bone(b, 'root', [0, 14, 1]); m.bone(t, b, [0, 16, 1]); m.bone('cou', t, [0, 33, -5]); m.bone(h, 'cou', [0, 37, -9])
    for s in (1, -1):
        c, p = 'cuisse_' + cote(s), 'pied_' + cote(s)
        m.mirror_group('jb')
        m.bone(c, b, P(s, 5.4, 14, 1)); m.segment(c, P(s, 5, 15.6, 1), [s * .14, -1, -.1], 10, 8.4, 9, 't_peau')
        m.bone(p, c, P(s, 6.4, 6, 0)); m.segment(p, P(s, 6.4, 7.6, .2), [0, -1, 0], 7, 7.4, 7.6, 't_peau'); m.cube(p, [s * 6.4 - 4.1, 0, -6], [8.2, 3.4, 10.6], 't_peau')
        for k in (-1, 0, 1):
            m.horn(p, P(s, 6.4 + k * 2.5, 1.4, -5.6), [0, -.12, -1], 3, 2.1, 't_clair', parts=2)
        m.mirror_group(None)
    m.horn(b, [0, 11, 8], [0, -.45, 1], 12, 5, 't_peau', bend=(0, .2, 0), parts=4)
    # corps trapu : plastron clair en plaques, grande carapace en dome a piquants
    chaine(m, t, [[0, 11.6, 0], [0, 20, -.8], [0, 28, -1.6], [0, 34, -2.4]], [(18, 13), (21, 14.6), (18, 12)], 't_peau', chev=1.5)
    for k in range(4):
        w = 13.4 - abs(k - 1.4) * 1.9
        for s in (1, -1):
            m.cube(t, [min(s * .2, s * w / 2), 13 + k * 4.7, -9.0 - (.5 if k in (1, 2) else 0)], [w / 2 - .2, 4.4, 2.2], 't_clair')
    chaine(m, t, [[0, 9.5, 6], [0, 16, 9.4], [0, 25, 10.8], [0, 33.4, 8.4], [0, 38.6, 3.6]], [(20, 9), (26, 12), (26, 13), (20, 11)], 't_carap', chev=2)
    for k in range(14):                                                                # bord en plaques
        a = math.radians(k * 360 / 14 + 13)
        m.segment(t, [math.sin(a) * 11.4, 23.6 + math.cos(a) * 13.4, 5.4 - math.cos(a) * 1.2], [math.sin(a), math.cos(a), .12], 4.6, 6.4, 3.4, 't_bord', roll=0)
    for x, y, z, e in ((0, 32, 15.4, 5.6), (0, 24.2, 17.6, 6.4), (0, 16, 15.4, 5.2), (7.6, 28.4, 14.4, 4.8), (-7.6, 28.4, 14.4, 4.8), (7.6, 19.4, 14.8, 4.8), (-7.6, 19.4, 14.8, 4.8)):
        m.segment(t, [x, y, z - 1], [x * .05, .12, 1], 2.6, e, e, 't_bord', roll=45); m.horn(t, [x, y, z + 1.2], [x * .06, .4, 1], 4.4 * e / 5, e * .5, 't_carap', parts=2)
    # tete au bout d'un cou ride, bec, sourcils broussailleux, besicles de cuivre
    chaine(m, 'cou', [[0, 30.6, -3], [0, 35.4, -7.4], [0, 40, -9.6]], [(9.4, 9), (8, 8)], 't_peau', chev=1.5)
    m.cube(h, [-5, 38.4, -16.6], [10, 8.4, 10.4], 't_peau'); m.cube(h, [-4.2, 46.2, -15.6], [8.4, 1.6, 8.4], 't_peau'); m.segment(h, [0, 42.6, -15.8], [0, -.2, -1], 4.6, 7.4, 5.4, 't_peau')
    m.segment(h, [0, 41.6, -19.4], [0, -.6, -1], 3, 5, 3.4, 't_clair'); m.cube(h, [-4.2, 37.0, -19], [8.4, 2.2, 10], 't_clair')
    for s in (1, -1):
        m.mirror_group('bz')
        m.cube(h, [s * 3.1 - 1.5, 43, -17.1], [3, 2.6, .8], 'a_ombre'); m.cube(h, [s * 3.1 - 1.0, 43.4, -17.4], [2, 1.7, .5], 'a_lueur')
        for i, j, w, l in ((-2, -.5, 4, .7), (-2, 3.0, 4, .7), (-2, 0, .7, 3.4), (1.4, 0, .7, 3.4)):
            m.cube(h, [s * 3.1 + i, 42.6 + j, -18.1], [w, l, .9], 't_cuivre')
        plume(m, h, P(s, 1.8, 47.2, -16.8), [s, .45, -.2], 7.6, 2.8, 'a_nacre'); plume(m, h, P(s, 3.8, 39.6, -17), [s * .4, -1, -.1], 9, 3, 'a_nacre')
        m.segment(h, P(s, 5.1, 44, -17.4), [0, 0, 1], 8, .6, .6, 't_cuivre')
        m.mirror_group(None)
    plume(m, h, [0, 37.6, -18], [0, -1, .1], 11, 5, 'a_nacre'); m.cube(h, [-.6, 43, -18.1], [1.2, .7, .8], 't_cuivre')
    # chapeau de jonc pointu, lotus dessus
    for k in range(12):
        a = math.radians(k * 30)
        m.segment(h, [math.sin(a) * 1, 55.6, -11.4 + math.cos(a) * 1], [math.sin(a), -.52, math.cos(a)], 11.6, 6.0, .8, 'a_chapeau', roll=0)
    lotus(m, h, [0, 55.2, -11.4], 1.0)
    for s in (1, -1):
        m.segment(h, P(s, 9, 50.6, -11.4), [0, -1, 0], 8, .3, .3, 'k_corde'); m.cube(h, [s * 9 - .7, 41, -12.1], [1.4, 1.6, 1.4], 'k_emeraude')
    # echarpe et tablier d'alchimiste, ceinture de fioles
    m.cube(t, [-10.8, 31.6, -8.6], [21.6, 3.2, 13], 'a_tissu2'); jupe(m, b, 17, 9.4, 7.8, 11, [-34, 0, 34], 7, 'a_tissu', ev=.10, dent=2, z0=0)
    m.cube(b, [-10.6, 14.6, -9.4], [21.2, 2.6, 14], 'k_cuir')
    for k, x in enumerate((-8.4, -5, 5, 8.4)):
        fiole(m, b, x, 9.8, -10 + abs(x) * .16, .95, ('t_potion', 'k_emeraude', 't_potion', 'k_rouge2')[k])
    m.cube(b, [-1.8, 13.8, -10.2], [3.6, 3.8, 1.0], 't_cuivre')
    # alambic de cuivre monte sur la carapace : chaudiere, col de cygne, serpentin, ballon qui bout
    q = 'hotte'
    m.bone(q, t, [0, 36, 8])
    for w, hh, y in ((9, 7, 36), (11, 4, 37.6), (6, 2.6, 43)):
        m.cube(q, [5 - w / 2, y, 8 - w / 2], [w, hh, w], 't_cuivre')
    m.cube(q, [2.6, 37.4, 1.9], [4.8, 3, .8], 'a_lueur'); m.segment(q, [5, 45, 8], [0, 1, 0], 5, 2.6, 2.6, 't_cuivre')
    pr = [5, 49.4, 8]
    for d_, L in (([-.7, .7, 0], 3), ([-1, .05, 0], 6), ([-.75, -.7, 0], 4), ([0, -1, 0], 3)):
        _, pr = m.segment(q, pr, d_, L, 2.0, 2.0, 't_cuivre')
    m.cube(q, [pr[0] - 3.6, pr[1] - 7, 4.4], [7.2, 6.6, 7.2], 't_verre'); m.cube(q, [pr[0] - 3.8, pr[1] - 7.4, 4.2], [7.6, 4, 7.6], 't_potion'); m.cube(q, [pr[0] - 1.6, pr[1] - .6, 6.4], [3.2, 1.6, 3.2], 't_cuivre')
    for s in (1, -1):
        m.cube(q, [pr[0] + s * 4.1 - .5, pr[1] - 10, 4], [1, 10, 1], 'k_bois')
    m.cube(q, [pr[0] - 4.6, pr[1] - 9.8, 3.6], [9.2, 2.4, 8.8], 'k_bois')
    for k, (x, y, z) in enumerate(((0, 1.5, 0), (2, 4, 1), (-1.4, 6.4, 2), (1, 9.4, 1.4))):    # bulles qui s'echappent
        w = 2.2 - k * .4
        m.cube(q, [pr[0] + x - 2, pr[1] + y, 8 + z], [w, w, w], 't_potion')
    lotus(m, t, [-11, 34, 5], .9); lotus(m, t, [11.4, 32.6, 6.6], .7)
    # bras courts et forts : pilon-louche et fiole tenue haut
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.mirror_group('br')
        m.bone(a, t, P(s, 11.4, 30, -2)); m.segment(a, P(s, 10.6, 31.4, -2), [s * .1, -1, 0], 9.6, 6.6, 7, 't_peau'); m.segment(a, P(s, 9.6, 33.4, -2), [s, -.5, 0], 6, 9, 2.2, 'a_tissu2')
        m.bone(f, a, P(s, 11.6, 22.6, -2)); m.segment(f, P(s, 11.6, 23.4, -2), [0, -1, 0], 8.6, 5.6, 6, 't_peau'); m.cube(f, [s * 11.6 - 3.3, 16.4, -5.4], [6.6, 2.6, 6.8], 'k_cuir')
        m.bone(mn, f, P(s, 11.6, 15, -2)); m.cube(mn, [s * 11.6 - 2.7, 11.4, -4.8], [5.4, 3.8, 5.6], 't_peau')
        for k in (-1, 0, 1):
            m.segment(mn, P(s, 11.6, 12, -2 + k * 1.8), [-s * .3, -1, 0], 2.8, 1.5, 1.5, 't_clair')
        m.mirror_group(None)
    m.bone('arme', 'main_r', [-11.6, 12.4, -2]); m.bone('arme_g', 'main_l', [11.6, 12.4, -2])
    x, a = -11.6, 'arme'
    m.segment(a, [x, -8, -2], [0, 1, 0], 48, 1.7, 1.7, 'a_bambou'); m.cube(a, [x - 1.4, 10, -3.4], [2.8, 5, 2.8], 'k_corde')
    m.cube(a, [x - 2.4, 39, -4.4], [4.8, 1.6, 4.8], 't_cuivre'); lotus(m, a, [x, 40.6, -2], 1.25)
    for s in (1, -1):
        m.segment(a, [x, 38, -2], [0, .1, s], 5, .9, .9, 'k_bois'); fiole(m, a, x, 29.6, -2 + s * 5, .85, 't_potion' if s > 0 else 'k_rouge2'); m.segment(a, [x, 38.4, -2 + s * 5], [0, -1, 0], 5, .3, .3, 'k_corde')
    fiole(m, 'arme_g', 11.6, 10.4, -2, 2.0)
    for bo in m.bones:                                                                 # mise a l'echelle (30 % plus petite que l'Aubain)
        bo.pivot = [q_ * .5 for q_ in bo.pivot]
        for c in bo.cubes:
            c.origin = [q_ * .5 for q_ in c.origin]; c.size = [q_ * .5 for q_ in c.size]
            if c.pivot:
                c.pivot = [q_ * .5 for q_ in c.pivot]
    return m
