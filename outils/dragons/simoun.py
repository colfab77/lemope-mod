"""Le Simoun : dragon-rapace des deserts, couvert de plumes.

Cuir brun du desert, grandes ailes de plumes orange a pointe blanche bordees d'un bord d'attaque d'or herisse
d'epines, crete de plumes sur le dos et la queue, tete de rapace casquee d'or au bec crochu, deux cornes d'or
annelees qui filent vers l'arriere, criniere de plumes sur les joues, puissantes pattes aux griffes d'or.
"""
import math
import commun  # noqa: F401
import matieres
from geo import Model
from dragon import box, P, scale_bones
from formes import arrondir, troncon, cote, plume
import feu

NOM = 'dragon_simoun'
ECHELLE = 0.66


def yaw_de(dx, dz):
    return math.degrees(math.atan2(dx, dz))


def ailes(m, c):
    ex, ey, ez = feu.EPAULE
    for s in (1, -1):
        a1, a2, a3 = 'aile1_' + cote(s), 'aile2_' + cote(s), 'aile3_' + cote(s)
        m.bone(a1, c, P(s, ex, ey, ez), [0, 0, 0])
        m.bone(a2, a1, P(s, 64, ey, ez), [0, 0, 0])
        m.bone(a3, a2, P(s, 128, ey, ez), [0, 0, 0])
        m.mirror_group('aile')
        # bras et avant-bras : cuir brun, bord d'attaque d'or herisse d'epines
        box(m, a1, s, 14, ey - 4.5, ez - 4.5, 52, 9, 9, 'ecaille_clair')
        box(m, a1, s, 16, ey + 3.5, ez - 6, 48, 3, 5, 'masque')
        box(m, a2, s, 63, ey - 3.5, ez - 3.5, 66, 7, 7, 'ecaille_clair')
        box(m, a2, s, 64, ey + 2.5, ez - 5, 64, 2.5, 4.5, 'masque')
        for k, x in enumerate((30, 50, 78, 100, 120)):
            bone = a1 if x < 64 else a2
            m.horn(bone, P(s, x, ey + 5, ez - 3), [s * 0.4, 0.6, -0.5], 12 - k, 3.4, 'corne', bend=(0, -0.05, 0.08), parts=3)
        # poignet griffu (il marche dessus au sol)
        box(m, a2, s, 122, ey - 5, ez - 5, 11, 10, 10, 'masque')
        m.horn(a2, P(s, 128, ey - 2, ez - 6), [s * 0.2, -0.35, -1], 16, 4.4, 'griffe', bend=(0, -0.12, 0.05), parts=4)
        m.horn(a2, P(s, 132, ey - 4, ez - 3), [s * 0.8, -0.5, -0.6], 11, 3.2, 'griffe', bend=(0, -0.1, 0), parts=3)
        # main : les doigts portent les grandes plumes (remiges primaires)
        for k, (d, L) in enumerate(feu.DOIGTS):
            dk = 'doigt%d_%s' % (k, cote(s))
            m.bone(dk, a3, P(s, 128, ey, ez), [0, 0, 0])
            n = (d[0] ** 2 + d[2] ** 2) ** 0.5
            dd = [d[0] / n, 0, d[2] / n]
            Lf = L * 0.55
            _, end = m.segment(dk, P(s, 128, ey, ez), [s * dd[0], 0, dd[2]], Lf, 3.6 - k * 0.4, 3.6 - k * 0.4, 'masque' if k == 0 else 'ecaille')
            yaw = yaw_de(dd[0], dd[2])
            for j in range(4):
                t = 0.2 + j * 0.25
                bx, bz = 128 + dd[0] * Lf * t, ez + dd[2] * Lf * t
                y = yaw + 10 + j * 4
                plume(m, dk, P(s, bx, ey - 0.6 - j * 0.1 - k * 0.05, bz), s * y, 0, L * (0.55 + 0.1 * j), 20, mat='plume')
        # remiges secondaires (avant-bras) et tertiaires (bras), vers l'arriere
        for k, x in enumerate(range(70, 128, 9)):
            plume(m, a2, P(s, x, ey - 0.8 - k * 0.02, ez + 2), s * (8 + k * 3), 0, 58 + k * 3, 17, mat='plume')
        for k, x in enumerate(range(18, 64, 9)):
            plume(m, a1, P(s, x, ey - 0.9 - k * 0.02, ez + 2), s * (2 + k * 2), 0, 36 + k * 4, 17, mat='plume')
        # couvertures : petites plumes sur le dessus de l'aile
        for k, x in enumerate(range(20, 126, 10)):
            bone = a1 if x < 64 else a2
            plume(m, bone, P(s, x, ey + 1.2, ez + 1), s * 6, 0, 22, 11, mat='plume')
        m.mirror_group(None)
    matieres.VEINES[:] = []


def build(selle_visible=True):
    matieres.palette('simoun')
    matieres.BRAISE[0] = 0.0
    matieres.PLAQUES_LUMINEUSES[0] = False
    matieres.LUEUR_PLUMES[0] = 0.0
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    c = feu.corps(m)
    ailes(m, c)
    feu.pattes(m, c)
    # crete de plumes sur le dos (derriere la selle)
    for k, z in enumerate(range(0, 34, 7)):
        plume(m, c, [0, 99, z], 0, 40 - k * 3, 26 - k * 2, 9, roll=90, mat='plume')

    # ------------------------------------------------------------------ cou court et emplume
    prev, pz = c, -40
    cous = [('cou1', 40, 20, 18), ('cou2', 10, 17, 15.5), ('cou3', -6, 15, 13.5)]
    for k, (n, rx, w, hh) in enumerate(cous):
        m.bone(n, prev, [0, 88, pz], [rx, 0, 0])
        L = 18
        troncon(m, n, 88, pz + 1, pz - L - 1, w, hh, 0.86, 'ecaille_clair')
        m.cube(n, [-w / 2 + 2.5, 88 - hh / 2 - 1, pz - L + 1], [w - 5, 2.5, L - 1], 'ventre')
        plume(m, n, [0, 88 + hh / 2 - 0.5, pz - 9], 0, 30, 18 - k * 2, 9, roll=90, mat='plume')
        for s in (1, -1):
            m.mirror_group('cou%d' % k)
            plume(m, n, P(s, w / 2 - 1, 90, pz - 8), s * 150, 10, 14, 8, roll=s * -60, mat='plume')
            m.mirror_group(None)
        prev, pz = n, pz - L

    # ------------------------------------------------------------------ tete de rapace casquee d'or
    m.bone('tete', 'cou3', [0, 88, pz], [-40, 0, 0])
    h = 'tete'
    z0 = pz
    m.cube(h, [-8.5, 80, z0 - 18], [17, 16, 20], 'ecaille_clair')
    m.cube(h, [-7, 81, z0 - 32], [14, 12, 15], 'ecaille_clair')
    # casque d'or : il couvre le crane et file en bec crochu
    m.cube(h, [-9, 92, z0 - 22], [18, 4, 22], 'masque')
    m.cube(h, [-7.5, 88, z0 - 38], [15, 7, 18], 'masque')
    m.horn(h, [0, 90, z0 - 38], [0, -0.35, -1], 14, 8, 'masque', bend=(0, -0.3, 0.12), parts=4)
    m.cube(h, [-6.5, 80.5, z0 - 38], [13, 1, 20], 'bouche')
    for s in (1, -1):
        m.mirror_group('tete')
        box(m, h, s, 7, 88, z0 - 26, 3, 4, 8, 'masque', pivot=P(s, 8, 90, z0 - 22), rotation=[-6, s * 10, s * -10])
        box(m, h, s, 8.3, 86, z0 - 25, 0.8, 3, 5, 'ecaille_sombre')
        box(m, h, s, 8.6, 86.6, z0 - 24.5, 0.6, 1.6, 3.6, 'oeil')
        # cornes d'or annelees qui filent vers l'arriere
        m.horn(h, P(s, 5, 95, z0 - 8), [s * 0.2, 0.3, 1], 52, 6.5, 'corne', bend=(0, 0.05, -0.02), parts=9)
        # criniere de plumes sur les joues et la nuque
        for j, (yaw, pitch, L) in enumerate(((150, 30, 22), (160, 10, 26), (170, -10, 22), (140, 45, 18))):
            plume(m, h, P(s, 7.5, 86 - j * 2, z0 - 8), s * yaw, pitch, L, 9, roll=s * -30, mat='plume')
        m.mirror_group(None)
    m.bone('machoire', h, [0, 82, z0 - 12], [0, 0, 0])
    j = 'machoire'
    m.cube(j, [-6.5, 74, z0 - 36], [13, 7, 26], 'ecaille_clair')
    m.cube(j, [-5.5, 73.5, z0 - 34], [11, 1.4, 22], 'ventre')
    m.cube(j, [-6, 80.6, z0 - 36], [12, 0.5, 24], 'bouche')
    m.cube(j, [-3, 80.8, z0 - 32], [6, 1.2, 16], 'langue')
    m.cube(j, [-5.5, 77, z0 - 40], [11, 4, 5], 'masque')
    scale_bones(m, ('tete', 'machoire'), [0, 88, z0], 1.25)

    # ------------------------------------------------------------------ queue emplumee
    prev, z0, y0 = c, 32, 86
    queues = [(30, 18, 16, 14), (29, 15, 13, 6), (28, 12, 10.5, -4), (27, 9, 8, -8), (26, 7, 6, -8)]
    for i, (L, w, hh, rx) in enumerate(queues):
        n = 'queue%d' % (i + 1)
        m.bone(n, prev, [0, y0, z0], [rx, 0, 0])
        troncon(m, n, y0, z0 - 1, z0 + L + 1, w, hh, 0.84, 'ecaille_clair')
        m.cube(n, [-w / 2 + 2, y0 - hh / 2 - 0.8, z0], [w - 4, 2, L * 0.9], 'ventre')
        for k in range(0, L - 4, 8):
            plume(m, n, [0, y0 + hh / 2 - 0.5, z0 + k + 2], 0, 30, 16 - i * 1.5, 7, roll=90, mat='plume')
            for s in (1, -1):
                m.mirror_group('qp%d' % i)
                plume(m, n, P(s, w / 2 - 1, y0, z0 + k + 2), s * 60, -10, 14 - i, 6, mat='plume')
                m.mirror_group(None)
        prev, z0 = n, z0 + L
    q = prev
    # eventail de plumes au bout de la queue
    for k in range(-3, 4):
        plume(m, q, [0, y0, z0 - 4], k * 14, 4, 40 - abs(k) * 4, 11, mat='plume')

    if selle_visible:
        feu.selle(m, c)
    scale_bones(m, [b.name for b in m.bones], [0, 0, 0], ECHELLE)
    matieres.HAUTEUR[:] = [0.0, 110.0 * ECHELLE]
    return arrondir(m)


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
