"""Le T-Rex Squelettique : un predateur fossile que la necromancie a releve.

Os fossilises (veines vertes, mousse), coeur de necrose vert dans la cage thoracique,
crane enorme a double rangee de crocs, cornes au-dessus des yeux, epines d'os le long du dos,
lambeaux de chair, chaines rouillees brisees aux pattes et lances plantees dans les cotes.

Unites : pixels Minecraft (16 = un bloc). Sol a y = 0, la tete vers -Z.
"""
import math
import commun  # noqa: F401
import matieres  # noqa: F401
from geo import Model
from dragon import box, P


def cote(s):
    return 'l' if s > 0 else 'r'


def build():
    m = Model('trex_squelettes')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 52, 10])
    c = 'corps'
    # bassin
    m.cube(c, [-9, 46, 2], [18, 12, 18], 'os_fossile')
    m.cube(c, [-6, 42, 6], [12, 5, 10], 'bone_dark')
    # colonne : vertebres + epines dorsales
    for i, z in enumerate(range(-36, 22, 5)):
        hz = 66 - abs(z + 6) * 0.12
        m.cube(c, [-3, hz - 5, z], [6, 6, 4], 'os_fossile')
        L = 7 - abs(z + 8) * 0.09
        m.horn(c, [0, hz, z + 2], [0, 1, 0.45], max(3, L), 2.4, 'bone', parts=2)
    # cage thoracique et coeur de necrose
    m.cube(c, [-6, 38, -34], [12, 16, 26], 'necro')
    m.cube(c, [-3, 43, -26], [6, 7, 10], 'necro_vif')
    m.cube(c, [-3, 30, -36], [6, 3, 30], 'bone_dark')
    for s in (1, -1):
        m.mirror_group('cotes')
        for k, z in enumerate(range(-35, -4, 5)):
            sc = 1 - abs(k - 3) * 0.06
            top = 64 - k * 0.3
            pts = [P(s, 2, top, z), P(s, 10 * sc, top - 2, z), P(s, 14 * sc, top - 10, z + 1), P(s, 13 * sc, top - 22, z + 2),
                   P(s, 8 * sc, 33, z + 2), P(s, 2.5, 31, z + 2)]
            m.polyline(c, pts, 2.4, 2.4, 'os_fossile')
        # lambeaux de chair
        box(m, c, s, 13.2, 36, -26, 0, 20, 16, 'flesh_torn', faces=['east' if s > 0 else 'west'])
        box(m, c, s, 8.5, 44, 4, 2, 10, 14, 'flesh')
        m.mirror_group(None)
    # lances brisees plantees dans le flanc
    m.segment(c, [13, 50, -18], [-1, -0.2, 0.15], 18, 1.2, 1.2, 'wood')
    m.cube(c, [12.4, 49.4, -18.6], [2, 1.6, 1.6], 'iron_dark')
    m.segment(c, [-12, 56, -10], [0.9, -0.6, -0.3], 14, 1.2, 1.2, 'wood')

    # ------------------------------------------------------------------ queue (4 segments)
    prev, z0, y0 = c, 20, 56
    for i in range(4):
        n = 'queue%d' % (i + 1)
        m.bone(n, prev, [0, y0, z0], [4 if i == 0 else 3, 0, 0])
        L = 20 - i * 2
        w = 8 - i * 1.6
        for k in range(0, L, 4):
            m.cube(n, [-w / 2, y0 - w / 2 - k * 0.05, z0 + k], [w, w, 3.6], 'os_fossile')
            m.horn(n, [0, y0 + w / 2 - k * 0.05, z0 + k + 1.8], [0, 1, 0.6], max(2.2, 5 - i), 1.8, 'bone', parts=2)
            if i < 3:
                m.cube(n, [-w / 2 + 1, y0 - w / 2 - 3, z0 + k + 1], [w - 2, 3, 1.4], 'bone_dark')
        prev, z0, y0 = n, z0 + L, y0 - 1.5
    m.horn(prev, [0, y0 + 1.5, z0 - 1], [0, -0.1, 1], 9, 2.4, 'claw', parts=3)

    # ------------------------------------------------------------------ cou et tete
    m.bone('cou', c, [0, 62, -36], [-14, 0, 0])
    for j in range(4):
        m.cube('cou', [-3.5, 58 - j * 0.5, -40 - j * 5], [7, 7, 5], 'os_fossile')
        m.horn('cou', [0, 65 - j * 0.5, -38 - j * 5], [0, 1, 0.5], 4, 2, 'bone', parts=2)
    m.cube('cou', [-2.5, 55, -58], [5, 6, 20], 'necro')
    m.bone('tete', 'cou', [0, 61, -58], [14, 0, 0])
    h = 'tete'
    # crane : grand, haut a l'arriere et qui s'affine vers le museau
    m.cube(h, [-8.5, 55, -70], [17, 16, 13], 'os_fossile')
    m.cube(h, [-7, 56, -79], [14, 13, 10], 'os_fossile')
    m.cube(h, [-5.5, 56, -89], [11, 10, 11], 'os_fossile')
    m.cube(h, [-3, 65.5, -88], [6, 2.5, 20], 'bone_dark')
    m.cube(h, [-6.6, 54.6, -89.2], [13.2, 1.6, 0.6], 'teeth')
    for s in (1, -1):
        m.mirror_group('crane')
        # fenetres du crane (trous sombres), orbites qui brillent
        box(m, h, s, 5.2, 58, -86, 0.5, 5, 7, 'socket')
        box(m, h, s, 6.8, 60, -76, 0.5, 6, 5, 'socket')
        box(m, h, s, 8.2, 63, -68, 0.6, 5, 5, 'socket')
        box(m, h, s, 8.4, 64, -67, 0.6, 3, 3, 'necro_vif')
        box(m, h, s, 7.5, 70, -70, 2, 2, 7, 'bone_dark')
        m.horn(h, P(s, 6.5, 71, -68), [s * 0.4, 0.8, 0.5], 9, 3, 'horn', bend=(0, -0.2, 0.15), parts=3)
        m.horn(h, P(s, 4, 65, -86), [s * 0.4, 0.5, -0.3], 3, 1.5, 'horn', parts=2)
        # crocs du haut
        for k in range(7):
            x = 5 + min(k, 4) * 0.4
            m.segment(h, P(s, x, 56, -88 + k * 3.2), [s * 0.1, -1, -0.1], 4 - k * 0.25, 1, 1, 'teeth')
        m.mirror_group(None)
    m.cube(h, [-2, 57.5, -88.5], [4, 4, 0.6], 'socket')
    # machoire
    m.bone('machoire', h, [0, 58, -62], [-14, 0, 0])
    j = 'machoire'
    m.cube(j, [-7, 50, -86], [14, 5, 24], 'os_fossile')
    m.cube(j, [-6, 49, -84], [12, 2, 20], 'bone_dark')
    m.cube(j, [-6, 52, -86.2], [12, 3, 0.6], 'necro')
    for s in (1, -1):
        m.mirror_group('crocs_bas')
        for k in range(6):
            m.segment(j, P(s, 5.5, 54.5, -84 + k * 3), [0, 1, 0.1], 3 - k * 0.2, 1, 1, 'teeth')
        m.mirror_group(None)
    # langue pourrie
    m.cube(j, [-2.5, 54.5, -80], [5, 1, 14], 'flesh')

    # ------------------------------------------------------------------ petits bras griffus
    for s in (1, -1):
        b = 'bras_' + cote(s)
        m.bone(b, c, P(s, 9, 40, -28), [40, 0, s * -10])
        m.mirror_group('bras')
        box(m, b, s, 8, 32, -29.5, 2.5, 9, 2.5, 'os_fossile')
        box(m, b, s, 8, 30, -31, 2.5, 3, 4, 'bone_dark')
        for k in (-1, 1):
            m.horn(b, P(s, 9.2 + k * 0.8, 30.5, -31), [0, -0.6, -1], 5, 1.4, 'claw', bend=(0, -0.3, 0), parts=2)
        m.mirror_group(None)

    # ------------------------------------------------------------------ jambes puissantes
    for s in (1, -1):
        cu, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(cu, c, P(s, 11, 50, 10), [-20, 0, 0])
        m.bone(ti, cu, P(s, 11.5, 30, 10), [40, 0, 0])
        m.bone(pi, ti, P(s, 11.5, 3, 10), [-20, 0, 0])
        m.mirror_group('jambe')
        box(m, cu, s, 8, 29, 5, 7, 23, 10, 'os_fossile')
        box(m, cu, s, 7.5, 40, 3, 8, 13, 13, 'flesh')
        box(m, cu, s, 7.2, 30, 4, 8.6, 4, 12, 'bone_dark')
        box(m, ti, s, 9.5, 3, 7.5, 4, 27, 4, 'os_fossile')
        box(m, ti, s, 12.5, 5, 9, 2, 22, 2, 'bone_dark')
        # chaine brisee et anneau de fer
        box(m, ti, s, 8.8, 13, 6.8, 5.4, 2.5, 5.4, 'rust')
        m.segment(ti, P(s, 13, 13.5, 10), [s * 0.3, -1, 0.2], 9, 1, 1, 'chain')
        box(m, pi, s, 8.5, 0, 3, 6, 4, 9, 'os_fossile')
        for k, dx in enumerate((-2.6, 0, 2.6)):
            m.horn(pi, P(s, 11.5 + dx, 1.8, 3), [s * dx * 0.08, -0.15, -1], 9 - abs(dx), 2.4, 'claw', bend=(0, -0.08, 0), parts=3)
        m.horn(pi, P(s, 11.5, 2, 12), [0, -0.2, 1], 4, 1.6, 'claw', parts=2)
        m.mirror_group(None)
    return m


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
