"""Abominotouffe : la silhouette d'origine du mod (gros cube de laine, cornes rouges en spirale carree, yeux noirs,
bouche beante, petites pattes), en version epique : laine en couches, cornes laquees, grelots d'or, givre sur le dos.
Memes os que l'original : all, legs1, llegs2, rlegs1, rlegs2, body, tail."""
import math
from geo import Model
from formes_epique import P, plume, chaine


def corne(m, b, s, K=0.76):
    """Spirale carree dans le plan du flanc ; section qui diminue vers le coeur."""
    pts = [(-1, 19), (-1, 38), (-22, 38), (-22, 16.5), (-6.8, 16.5), (-6.8, 32), (-16, 32), (-16, 23), (-11.4, 23)]
    ep = [7.4, 7.2, 6.8, 6.2, 5.6, 5.0, 4.4, 3.8]
    pts = [(-9 + (z + 11.5) * K, 27.5 + (y - 27) * K) for z, y in pts]
    ep = [e * (K + 0.02) for e in ep]
    x = 18.8
    m.segment(b, P(s, 12, 27.5 + 4.6 * K, -9 + 10.5 * K), [s, 0, 0], 6, 9 * K, 9 * K, 'e_laque_sombre')
    for k, ((z0, y0), (z1, y1)) in enumerate(zip(pts, pts[1:])):
        e = ep[k]
        dz, dy = z1 - z0, y1 - y0
        L = abs(dz) + abs(dy)
        u = (dz / L, dy / L)
        larg = 6.2 - k * 0.4                                             # epaisseur en x
        m.segment(b, [s * x, y0 - u[1] * e / 2, z0 - u[0] * e / 2], [0, u[1], u[0]], L + e, larg, e, 'e_laque')
        m.segment(b, [s * x, y0 - u[1] * e / 4, z0 - u[0] * e / 4], [0, u[1], u[0]], L + e / 2, larg + 0.7, e * 0.36, 'e_laque_sombre')   # gorge gravee
        if k in (0, 2):                                                         # bagues d'or
            m.segment(b, [s * x, y0 + dy * 0.5, z0 + dz * 0.5], [0, u[1], u[0]], 1.6, larg + 1.2, e + 1.0, 'e_or')
    m.cube(b, [s * x - 2.4, 23.4, -10.6], [4.8, 3.2, 3.2], 'e_lueur')


def build(tondu=False, bebe=False):
    """bebe : le petit compagnon, yeux plus grands, petites cornes, ni defenses ni givre."""
    m = Model('abominotouffepet' if bebe else 'abominotouffe_tondu' if tondu else 'abominotouffe')
    m.bone('all', None, [0, 0, 0])
    b = 'body'
    m.bone(b, 'all', [0, 0, 0])
    peau = 'e_peau_rose' if tondu else 'e_laine'
    W, Y0, H, Z0, L = (13, 9, 21, -18, 33) if tondu else (15, 7.5, 26, -19.5, 37)
    m.cube(b, [-W, Y0, Z0], [2 * W, H, L], peau)
    m.cube(b, [-W + 2, Y0 + H - 0.6, Z0 + 2], [2 * W - 4, 2.2, L - 5], peau)
    F = Z0                                                                # plan de la face
    # visage d'origine : yeux noirs en T, grande bouche etonnee
    for s in (1, -1):
        m.cube(b, [s * 8 - 3.0, 26, F - 0.7], [6.0, 2.4, 1.2], 'e_vide')
        m.cube(b, [s * 8 - 1.2, 22.6, F - 0.7], [2.4, 3.6, 1.2], 'e_vide')
        m.cube(b, [s * 8 - 0.7, 26.4, F - 1.0], [1.4, 1.4, 0.6], 'e_lueur')
        if bebe:
            m.cube(b, [s * 8 - 3.6, 22.0, F - 0.8], [7.2, 6.8, 1.2], 'e_vide')
            m.cube(b, [s * 8 - 0.2, 25.4, F - 1.1], [2.4, 2.4, 0.6], 'e_lueur')
            continue
        m.horn(b, P(s, 4.0, 13.0, F - 1.0), [s * 0.12, 1, -0.2], 4.4, 1.9, 'e_ivoire_dent', parts=2)       # petites defenses
    m.cube(b, [-5.4, 12.6, F - 0.8], [10.8, 4.4, 1.4], 'e_vide')
    m.cube(b, [-3.6, 17.0, F - 0.8], [7.2, 1.8, 1.4], 'e_vide')
    m.cube(b, [-2.2, 12.2, F - 1.8], [4.4, 2.6, 2.0], 'e_langue')
    m.cube(b, [-2.6, 20.2, F - 1.4], [5.2, 1.8, 1.6], 'e_peau_rose')                           # truffe
    for s in (1, -1):
        m.mirror_group('co')
        corne(m, b, s, 0.5 if bebe else 0.76)
        # cordon rouge et grelot d'or pendus a la corne
        if not bebe:
            m.segment(b, P(s, 18.8, 17.4, -15), [0, -1, 0], 4, 0.8, 0.8, 'e_laque')
            m.cube(b, [s * 18.8 - 1.9, 10.2, -16.9], [3.8, 3.8, 3.8], 'e_or')
            m.cube(b, [s * 18.8 - 0.5, 9.8, -17.2], [1, 2, 4.4], 'e_vide')
        m.mirror_group(None)
    if not tondu:
        # toison en couches : trois rangs de meches sur les flancs, l'arriere et sous le menton
        for r in range(4):
            y = 31.5 - r * 6.2
            for s in (1, -1):
                m.mirror_group('la%d' % r)
                for k in range(7):
                    z = -14 + k * 5.0 + (r % 2) * 2.4
                    m.cube(b, [s * (W + 0.8 + r * 0.2) - 0.15, y - 9.5, z - 3.4], [0.3, 9.5, 6.8], 'e_frange', pivot=P(s, W + 0.8, y, z), rotation=[0, 0, s * 9],
                               faces=['east', 'west'])
                m.mirror_group(None)
            for k in range(5):
                x = (k - 2) * 6.0
                m.cube(b, [x - 3.4, y - 9.5, Z0 + L + 0.6 + r * 0.2], [6.8, 9.5, 0.3], 'e_frange', pivot=[x, y, Z0 + L + 0.6], rotation=[-9, 0, 0], faces=['north', 'south'])
        for k in range(6):                                                # frange du menton
            x = (k - 2.5) * 5.2
            m.cube(b, [x - 3, 2.6, F - 0.6 - (k % 2) * 0.4], [6, 9.0, 0.3], 'e_frange', pivot=[x, 11.6, F - 0.5], rotation=[7, 0, 0], faces=['north', 'south'])
        for k in range(5):                                                # frange du front
            x = (k - 2) * 5.4
            plume(m, b, [x, 34.4, F + 2], [x * 0.03, -0.42 - 0.1 * (k % 2), -1], 6.4, 6.4, 'e_meche_laine')
        for r in range(4):                                                # houppes du dos
            for k in range(4):
                x = (k - 1.5) * 6.6
                plume(m, b, [x, 35.0, -13 + r * 8 + (k % 2) * 3], [x * 0.03, 0.5, 1], 9.0, 7.4, 'e_meche_laine')
        for (x, y, z, d, l, e) in () if bebe else ((-4, 34, 2, (-.3, 1, .1), 11, 3.6), (0, 34, 5, (.2, 1, .3), 14, 4.2), (4.4, 34, 1, (.5, 1, -.1), 8, 3.0),
                                   (-1, 34, 11, (-.1, 1, .7), 9, 3.2), (7, 33, 9, (.8, 1, .5), 6.4, 2.6)):    # givre sur le dos
            m.horn(b, [x, y, z], d, l, e, 'e_glace', parts=3)
    else:
        for s in (1, -1):                                                 # tondu : motifs peints, restes de laine
            m.cube(b, [s * (W + 0.25) - 0.15, 12, -4], [0.3, 13, 13], 'e_tatouage', faces=['east', 'west'])
        m.cube(b, [-7, Y0 + H + 1.4, Z0 + 1], [14, 3.4, 8], 'e_laine')
        for k in range(3):
            plume(m, b, [(k - 1) * 4.6, 33.4, F + 2], [0, -0.3, -1], 6, 5.6, 'e_meche_laine')
    # petites pattes de l'original, avec poignets de laine
    for nom, s, z in (('legs1', 1, 11), ('llegs2', 1, -11), ('rlegs1', -1, 11), ('rlegs2', -1, -11)):
        m.bone(nom, 'all', [s * 8, 9, z])
        m.cube(nom, [s * 8 - 3.8, 1.5, z - 3.8], [7.6, 8.5, 7.6], peau)
        m.cube(nom, [s * 8 - 4.4, 0, z - 4.8], [8.8, 3.2, 9.2], 'e_griffe')
        m.cube(nom, [s * 8 - 4.4, 5.0, z - 4.4], [8.8, 1.4, 8.8], 'e_or')
    m.bone('tail', 'all', [0, 20, Z0 + L])
    chaine(m, 'tail', [[0, 20, Z0 + L - 1], [0, 18, Z0 + L + 7]], [(3.6, 3.6)], peau)
    for k in range(5):
        a = k * 72
        t = math.radians(a)
        plume(m, 'tail', [-math.sin(t) * 1.4, 18.4 + math.cos(t) * 1.4, Z0 + L + 5], [0, 0.3, 1], 9, 5, 'e_meche_laine', roll=a)
    return m
