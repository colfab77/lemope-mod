"""Le Dragon de Glace : seigneur des cimes gelees, plus fin et plus noble que le Dragon de Feu, mais bien plus sinistre.

Meme carrure (ailes-pattes, pattes arriere digitigrades) que le Dragon de Feu, avec :
 - une tete plus fine, coiffee d'un masque d'os, un bec crochu et une seule grande corne au bout du museau ;
 - un cou plus court, une criniere et une collerette de plumes d'ardoise givrees ;
 - des plumes sur les bras des ailes, du duvet sur le poitrail ;
 - une queue encore plus longue, bordee de plumes et terminee par un immense eventail ;
 - des eclats de glace sur les epaules et les coudes, des runes de givre qui luisent entre les ecailles.
"""
import commun  # noqa: F401
import matieres
from geo import Model
from dragon import box, P, scale_bones
from formes import arrondir, troncon, cote, plume
import feu

NOM = 'dragon_glace'


def eclat(m, bone, base, d, L, w):
    """Eclat de glace : coeur lumineux et gangue plus large a la base."""
    m.horn(bone, base, d, L, w, 'cristal', parts=3)
    m.horn(bone, base, d, L * 0.4, w * 1.35, 'corne', parts=1)


def build(selle_visible=True):
    matieres.palette('glace')
    matieres.BRAISE[0] = 0.16
    matieres.PLAQUES_LUMINEUSES[0] = False
    matieres.LUEUR_PLUMES[0] = 0.4
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    c = feu.corps(m)
    # duvet du poitrail : rangees de petites plumes qui tombent
    for r, (y, z, n) in enumerate(((90, -47, 5), (82, -48, 6), (74, -48, 5), (66, -47, 4))):
        for k in range(n):
            x = (k - (n - 1) / 2) * 5.2
            plume(m, c, [x, y, z], x * 0.6, -62, 13 - r, 7, roll=0)
    # eclats de glace sur les epaules
    for s in (1, -1):
        m.mirror_group('eclats_ep')
        eclat(m, c, P(s, 14, 98, -38), [s * 0.5, 1, 0.4], 18, 4.5)
        eclat(m, c, P(s, 18, 96, -30), [s * 1, 0.7, 0.5], 12, 3.5)
        m.mirror_group(None)

    # ------------------------------------------------------------------ cou plus court, criniere de plumes
    prev, pz = c, -40
    cous = [('cou1', 40, 22, 19), ('cou2', 10, 19, 16.5), ('cou3', -4, 16.5, 14.5)]
    for k, (n, rx, w, hh) in enumerate(cous):
        m.bone(n, prev, [0, 88, pz], [rx, 0, 0])
        L = 18
        troncon(m, n, 88, pz + 1, pz - L - 1, w, hh, 0.86, 'ecaille_clair')
        m.cube(n, [-w / 2 + 2.5, 88 - hh / 2 - 1, pz - L + 1], [w - 5, 2.5, L - 1], 'ventre')
        m.cube(n, [-w / 2 + 2.5, 88 + hh / 2 - 1.2, pz - L + 1], [w - 5, 2, L - 1], 'ecaille')
        # criniere : plumes longues couchees vers l'arriere sur la nuque
        for j in range(2):
            z = pz - 5 - j * 9
            plume(m, n, [0, 88 + hh / 2 + 1, z], 0, 32, 26 - k * 3, 9, roll=90)
        for s in (1, -1):
            m.mirror_group('crin%d' % k)
            for j in range(2):
                z = pz - 4 - j * 9
                plume(m, n, P(s, w / 2 - 1, 90, z), s * 28, 18, 22 - k * 3, 8, roll=s * -40)
            m.mirror_group(None)
        prev, pz = n, pz - L

    # ------------------------------------------------------------------ tete fine, masque d'os, bec crochu, mono-corne
    m.bone('tete', 'cou3', [0, 88, pz], [-40, 0, 0])
    h = 'tete'
    z0 = pz
    m.cube(h, [-9, 80, z0 - 20], [18, 16, 22], 'ecaille_clair')          # crane
    m.cube(h, [-7.5, 95.5, z0 - 19], [15, 3, 17], 'masque')                # masque d'os du front
    m.cube(h, [-6.5, 81, z0 - 42], [13, 10, 24], 'ecaille_clair')         # museau fin
    m.cube(h, [-5.5, 90.5, z0 - 42], [11, 2.5, 23], 'masque')              # chanfrein d'os
    # bec : mandibule superieure qui s'avance et se recourbe
    m.cube(h, [-4.5, 82, z0 - 50], [9, 9, 9], 'masque')
    m.cube(h, [-3.5, 79, z0 - 54], [7, 9, 5], 'masque')
    m.horn(h, [0, 81, z0 - 54], [0, -1, -0.35], 9, 5, 'masque', parts=3)
    for s in (1, -1):
        m.mirror_group('visage')
        # orbites profondes sous l'arcade du masque, oeil de givre
        box(m, h, s, 5.5, 93, z0 - 30, 6, 4, 13, 'masque', pivot=P(s, 8, 94, z0 - 24), rotation=[-6, s * 12, s * -10])
        box(m, h, s, 8.6, 88.5, z0 - 28, 0.8, 4, 7, 'ecaille_sombre')
        box(m, h, s, 8.9, 89.5, z0 - 27.5, 0.6, 2, 5.5, 'oeil')
        # cicatrice de givre sous l'oeil
        box(m, h, s, 8.75, 84, z0 - 26, 0.5, 5, 1, 'magma')
        # plumes des joues et de l'arriere du crane
        plume(m, h, P(s, 8.5, 86, z0 - 10), s * 40, 2, 24, 9, roll=s * -60)
        plume(m, h, P(s, 8, 92, z0 - 6), s * 22, 22, 34, 10, roll=s * -30)
        plume(m, h, P(s, 6, 96, z0 - 4), s * 12, 32, 40, 10, roll=s * -15)
        # petites cornes d'os en couronne
        m.horn(h, P(s, 7, 97, z0 - 12), [s * 0.5, 0.6, 1], 14, 3.4, 'masque', parts=3)
        for j in range(6):
            z = z0 - 48 + j * 3.6
            box(m, h, s, 4.2, 81 - 3.2, z, 1.1, 3.2, 1.1, 'dent')
        m.mirror_group(None)
    plume(m, h, [0, 98, z0 - 8], 0, 38, 46, 12, roll=90)
    # la grande corne unique, au bout du museau, qui monte en se courbant vers l'avant puis vers le ciel
    m.horn(h, [0, 91, z0 - 48], [0, 0.3, -1], 46, 6.5, 'corne', bend=(0, 0.1, 0.06), parts=8)
    m.cube(h, [-4, 81, z0 - 24], [8, 2.5, 7], 'magma')
    m.cube(h, [-5, 80.5, z0 - 46], [10, 1, 24], 'bouche')
    m.bone('machoire', h, [0, 83, z0 - 12], [0, 0, 0])
    j = 'machoire'
    m.cube(j, [-6, 73, z0 - 44], [12, 8, 34], 'ecaille_clair')
    m.cube(j, [-4.5, 74, z0 - 52], [9, 6, 9], 'masque')                    # mandibule inferieure (bec)
    m.cube(j, [-5, 72, z0 - 42], [10, 2, 28], 'ventre')
    m.cube(j, [-4.5, 80.6, z0 - 44], [9, 0.6, 30], 'bouche')
    for s in (1, -1):
        m.mirror_group('machoire')
        for k in range(6):
            box(m, j, s, 3.8, 81, z0 - 43 + k * 3.6, 1.1, 2.8, 1.1, 'dent')
        # barbe de plumes givrees sous la gorge
        plume(m, j, P(s, 3, 72, z0 - 30), s * 15, -40, 18, 7, roll=0)
        m.mirror_group(None)
    plume(m, j, [0, 72, z0 - 38], 0, -50, 20, 8, roll=0)
    scale_bones(m, ('tete', 'machoire'), [0, 88, z0], 1.25)

    # ------------------------------------------------------------------ ailes : memes os que le Dragon de Feu, bras emplumes
    feu.ailes(m, c)
    ex, ey, ez = feu.EPAULE
    for s in (1, -1):
        m.mirror_group('plumes_bras')
        # remiges : plumes qui couvrent le bord arriere du bras et de l'avant-bras
        for k, x in enumerate(range(22, 64, 7)):
            plume(m, 'aile1_' + cote(s), P(s, x, ey + 0.6, ez + 3), s * (-6 + k), -3, 30 + k * 2, 9, roll=0)
        for k, x in enumerate(range(66, 126, 8)):
            plume(m, 'aile2_' + cote(s), P(s, x, ey + 0.6, ez + 3), s * (2 + k * 2), -3, 42 - k * 2, 10, roll=0)
        # eclats de glace au coude et au poignet
        eclat(m, 'aile1_' + cote(s), P(s, 60, ey + 4, ez + 1), [s * 0.6, 0.8, 0.6], 16, 4)
        eclat(m, 'aile2_' + cote(s), P(s, 128, ey + 5, ez + 1), [s * 0.4, 1, 0.5], 14, 3.6)
        m.mirror_group(None)
    feu.pattes(m, c)

    # ------------------------------------------------------------------ queue tres longue, bordee de plumes
    prev, z0, y0 = c, 32, 86
    queues = [(30, 17, 15, 12), (30, 14, 12.5, 6), (29, 11.5, 10, -2), (28, 9.5, 8, -6), (27, 8, 7, -6), (26, 6.5, 5.5, -6)]
    for i, (L, w, hh, rx) in enumerate(queues):
        n = 'queue%d' % (i + 1)
        m.bone(n, prev, [0, y0, z0], [rx, 0, 0])
        troncon(m, n, y0, z0 - 1, z0 + L + 1, w, hh, 0.84, 'ecaille_clair')
        m.cube(n, [-w / 2 + 2, y0 - hh / 2 - 0.8, z0], [w - 4, 2, L * 0.9], 'ventre')
        m.cube(n, [-w / 2 + 2, y0 + hh / 2 - 1, z0], [w - 4, 1.5, L * 0.9], 'ecaille')
        for k in range(0, L - 4, 8):
            if i < 3:
                eclat(m, n, [0, y0 + hh / 2 + 0.5, z0 + k + 3], [0, 1, 0.9], max(5, 11 - i * 2), max(2.4, 4.4 - i * 0.6))
        if i >= 2:
            for s in (1, -1):
                m.mirror_group('pq%d' % i)
                for k in range(0, L, 9):
                    plume(m, n, P(s, w / 2 - 1, y0, z0 + k + 2), s * (62 - i * 5), 4, 18 + i * 4, 8, roll=s * -20)
                m.mirror_group(None)
        prev, z0 = n, z0 + L
    q = prev
    for k, yaw in enumerate((-50, -36, -22, -8, 8, 22, 36, 50)):
        L = 80 - abs(yaw) * 0.5
        plume(m, q, [yaw * 0.05, y0 + 0.6 + (k % 2) * 0.5, z0 - 6], yaw, 10 - abs(yaw) * 0.12, L, 16, roll=yaw * 0.8)
    for k, (zz, L, p) in enumerate(((z0 - 20, 30, 46), (z0 - 10, 38, 38))):
        plume(m, q, [0, y0 + 3, zz], 0, p, L, 11, roll=90)

    if selle_visible:
        feu.selle(m, c)
    return arrondir(m)


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
