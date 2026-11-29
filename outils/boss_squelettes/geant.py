"""Le Geant d'Os : colosse squelette bossu, massue d'os, tonneaux de poudre sur le dos.

Unites : pixels Minecraft (16 = un bloc). Sol a y = 0, l'avant vers -Z.
Cote +1 = os '_l', cote -1 = os '_r' (la main droite tient la massue).
"""
import commun  # noqa: F401  (chemins)
from geo import Model
from dragon import box, P


def cote(s):
    return 'l' if s > 0 else 'r'


def build():
    m = Model('geant_os')
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 40, 0])
    b = 'bassin'
    # ------------------------------------------------------------------ bassin et pagne
    m.cube(b, [-11, 35, -5], [22, 9, 11], 'bone_dark')
    m.cube(b, [-5, 40, 4], [10, 8, 4], 'bone')
    m.cube(b, [-12.5, 40, -6.5], [25, 4, 14], 'rust')
    m.cube(b, [-3, 38.5, -8], [6, 6, 2], 'skull')
    m.cube(b, [-7, 18, -7], [14, 22, 0], 'leather_torn', faces=['north'])
    m.cube(b, [-8, 16, 7.6], [16, 24, 0], 'leather_torn', faces=['south'])
    for s in (1, -1):
        m.mirror_group('ceinture')
        box(m, b, s, 9, 34, -4, 4, 5, 4, 'powder')
        box(m, b, s, 10.5, 39, -2.5, 1, 1.5, 1, 'ember_bright')
        box(m, b, s, 11.5, 22, -6, 0, 18, 12, 'leather_torn', faces=['east' if s > 0 else 'west'])
        m.mirror_group(None)

    # ------------------------------------------------------------------ jambes
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, 8, 38, 0), [-6, 0, s * -3])
        m.bone(t, c, P(s, 8, 20, 0), [10, 0, 0])
        m.bone(p, t, P(s, 8, 4, 0), [-4, 0, s * 3])
        m.mirror_group('jambe')
        box(m, c, s, 5.5, 20, -2.5, 5, 18, 5, 'bone')
        box(m, c, s, 4.5, 33, -3.5, 7, 5, 7, 'bone_dark')
        box(m, c, s, 4.5, 17, -4, 7, 5, 6, 'bone_dark')
        box(m, c, s, 4, 16.5, -5, 8, 6, 2, 'rust')
        m.horn(c, P(s, 8, 19.5, -5), [0, 0.2, -1], 6, 2.6, 'horn', parts=2)
        box(m, t, s, 6, 3, -2, 4, 16, 4, 'bone')
        box(m, t, s, 10.2, 4, -0.5, 2, 14, 2, 'bone_dark')
        box(m, t, s, 5, 5, -3.5, 6, 10, 2, 'rust')
        box(m, t, s, 4.5, 13, -3.8, 7, 2, 2.5, 'iron_dark')
        box(m, p, s, 3.5, 0, -6, 9, 4, 10, 'bone_dark')
        box(m, p, s, 3, 3, -5, 10, 2, 8, 'rust')
        for k, dx in enumerate((-3.2, 0, 3.2)):
            m.horn(p, P(s, 8 + dx, 1.5, -6), [s * dx * 0.06, -0.12, -1], 7, 2.8, 'claw', parts=3)
        m.mirror_group(None)

    # ------------------------------------------------------------------ torse (penche en avant)
    m.bone('torse', b, [0, 44, 2], [-18, 0, 0])
    t = 'torse'
    for y in range(44, 76, 4):
        m.cube(t, [-2.5, y, 2.5], [5, 3, 5], 'bone')
        m.cube(t, [-1.5, y + 3, 3], [3, 1, 4], 'bone_dark')
        m.horn(t, [0, y + 1.5, 7.5], [0, -0.3, 1], 4, 2.2, 'bone', parts=2)
    m.cube(t, [-2, 49, -11.5], [4, 23, 3], 'bone')
    m.cube(t, [-7.5, 52, -6], [15, 16, 10], 'ember')
    m.cube(t, [-3.5, 56, -3], [7, 8, 5], 'ember_bright')
    for s in (1, -1):
        m.mirror_group('cotes')
        for k, y in enumerate(range(52, 74, 4)):
            sc = 0.82 + 0.18 * k / 5
            pts = [P(s, 2.5, y, 4), P(s, 10 * sc, y, 5), P(s, 15.5 * sc, y - 2, 0), P(s, 14.5 * sc, y - 4, -7),
                   P(s, 7 * sc, y - 5, -10.5), P(s, 1.8, y - 5, -10.5)]
            if k == 0:
                pts = pts[:4]
            m.polyline(t, pts, 3, 3, 'bone')
        # clavicule et omoplate
        m.segment(t, P(s, 1, 73, -9), [s * 1, 0.15, 0.5], 15, 3, 3, 'bone_dark')
        box(m, t, s, 6, 60, 6, 10, 13, 3, 'bone_dark', rotation=[0, s * -14, 0], pivot=P(s, 6, 66, 7))
        m.mirror_group(None)
    # col de fer rouille
    m.cube(t, [-14, 71, -11], [28, 4, 20], 'rust')
    m.cube(t, [-11, 75, -9], [22, 2, 16], 'iron_dark')
    # bandouliere de bombes
    m.segment(t, P(1, 13, 73, -10.5), [-1, -0.85, 0], 32, 3, 1.5, 'leather')
    for k in range(4):
        x = 10 - k * 6.2
        y = 70 - k * 5.3
        m.cube(t, [x - 2, y - 5, -14], [4, 4, 4], 'powder')
        m.cube(t, [x - 0.5, y - 1, -12.5], [1, 1.5, 1], 'ember_bright')

    # ------------------------------------------------------------------ tonneaux de poudre sur le dos
    m.bone('barils', t, [0, 60, 10])
    k = 'barils'
    for s in (1, -1):
        m.mirror_group('cadre')
        box(m, k, s, 9, 46, 8, 2, 34, 2, 'rust')
        box(m, k, s, 9, 46, 20, 2, 32, 2, 'rust')
        m.mirror_group(None)
    m.cube(k, [-11, 46, 7.5], [22, 2, 15], 'iron_dark')
    m.cube(k, [-11, 76, 7.5], [22, 2, 15], 'rust')
    m.cube(k, [-6.5, 48, 9], [13, 17, 12], 'wood')
    m.cube(k, [-7, 52, 8.5], [14, 2, 13], 'iron_dark')
    m.cube(k, [-7, 60, 8.5], [14, 2, 13], 'iron_dark')
    m.cube(k, [-5, 65, 10], [10, 11, 10], 'wood')
    m.cube(k, [-5.5, 69, 9.5], [11, 2, 11], 'iron_dark')
    m.cube(k, [-1, 76, 14.5], [2, 3, 1], 'ember')
    m.cube(k, [-0.5, 79, 14.5], [1, 2, 1], 'ember_bright')
    for s in (1, -1):
        m.mirror_group('petit_baril')
        box(m, k, s, 11, 58, 10, 9, 9, 10, 'wood')
        box(m, k, s, 13.5, 57.5, 9.5, 2, 10, 11, 'iron_dark')
        box(m, k, s, 15, 67, 14.5, 1, 2, 1, 'ember_bright')
        box(m, k, s, 11, 47, 21.5, 1.5, 12, 1.5, 'chain')
        m.mirror_group(None)
    # crane trophee accroche au cadre
    m.cube(k, [-3, 38, 21], [6, 6, 5], 'skull')
    m.cube(k, [-0.5, 44, 22.5], [1, 4, 1], 'chain')

    # ------------------------------------------------------------------ cou et tete
    m.bone('cou', t, [0, 74, -3], [34, 0, 0])
    for j in range(3):
        m.cube('cou', [-3, 74.5 + j * 3.6, -6], [6, 3.2, 6], 'bone')
    m.bone('tete', 'cou', [0, 85, -3], [-20, 0, 0])
    h = 'tete'
    m.cube(h, [-8, 84, -17], [16, 14, 15], 'bone')
    m.cube(h, [-8.5, 92, -18], [17, 4, 4], 'bone_dark')
    m.cube(h, [-6.5, 84, -19.5], [13, 6, 4], 'bone')
    m.cube(h, [-1.5, 87, -20], [3, 3, 1], 'socket')
    m.cube(h, [-6.5, 82.5, -19.5], [13, 2, 1.5], 'teeth')
    for s in (1, -1):
        m.mirror_group('visage')
        box(m, h, s, 1.8, 88.5, -18.4, 5, 4, 1, 'socket')
        box(m, h, s, 2.8, 89.3, -18.8, 2.4, 2.2, 1, 'ember_bright')
        box(m, h, s, 7, 84, -15, 2.5, 5, 9, 'bone_dark')
        # casque brise et cornes de taureau
        m.horn(h, P(s, 8, 96, -9), [s * 1, 0.15, -0.1], 24, 5.5, 'horn', bend=(s * -0.18, 0.32, -0.18), parts=5)
        m.mirror_group(None)
    m.cube(h, [-9, 96, -16], [18, 4, 15], 'rust')
    m.cube(h, [-9.5, 94, -17], [7, 3, 15], 'iron_dark')
    m.cube(h, [-2, 99.5, -14], [4, 3, 11], 'rust')
    m.cube(h, [2, 94, -17.5], [7, 2, 9], 'rust')
    # machoire
    m.bone('machoire', h, [0, 84, -5], [6, 0, 0])
    j = 'machoire'
    m.cube(j, [-7, 77.5, -19], [14, 5, 14], 'bone')
    m.cube(j, [-6.5, 82.5, -19.2], [13, 1.5, 1.5], 'teeth')
    for s in (1, -1):
        m.mirror_group('defenses')
        m.horn(j, P(s, 5, 82, -18.5), [s * 0.25, 1, -0.3], 8, 2.6, 'teeth', parts=3)
        m.mirror_group(None)

    # ------------------------------------------------------------------ bras (tres longs)
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, 17, 69, -2), [22, 0, s * -10])
        m.bone(f, a, P(s, 17.5, 47, -1.5), [18, 0, s * 4])
        m.bone(mn, f, P(s, 17.5, 25, -1.5), [-8, 0, 0])
        m.mirror_group('bras')
        box(m, a, s, 14.5, 47, -4.5, 6, 22, 6, 'bone')
        box(m, a, s, 14, 44, -5, 7, 5, 7, 'bone_dark')
        # epauliere a pointes
        box(m, a, s, 10.5, 66, -10, 14, 8, 16, 'rust')
        box(m, a, s, 12, 62, -9.5, 12, 4, 15, 'iron_dark')
        box(m, a, s, 12, 74, -7, 10, 2, 10, 'iron_dark')
        m.horn(a, P(s, 18, 75, -2), [s * 0.3, 1, 0.1], 11, 3.6, 'horn', parts=3)
        m.horn(a, P(s, 21, 72, -6), [s * 1, 0.5, -0.1], 8, 3, 'horn', parts=3)
        m.horn(a, P(s, 21, 72, 3), [s * 1, 0.5, 0.2], 7, 2.6, 'horn', parts=2)
        box(m, f, s, 14.5, 26, -4, 3, 21, 3, 'bone')
        box(m, f, s, 18.5, 26, -1, 3, 21, 3, 'bone')
        box(m, f, s, 13.5, 27, -5, 9, 9, 8, 'rust')
        box(m, f, s, 13, 30, -5.5, 10, 2, 9, 'iron_dark')
        box(m, f, s, 21.5, 17, -2.5, 1.5, 11, 1.5, 'chain')
        box(m, mn, s, 13.5, 17, -5.5, 9, 9, 8, 'bone_dark')
        for k, dz in enumerate((-4.5, -1.5, 1.5)):
            m.horn(mn, P(s, 14.5 + k * 2.6, 18, dz), [0, -1, -0.25], 11, 2.8, 'bone', bend=(0, 0, -0.12), parts=3)
        m.horn(mn, P(s, 14, 20, -5), [s * -0.6, -0.6, -1], 8, 2.6, 'bone', parts=2)
        m.mirror_group(None)
    # massue : un enorme femur cercle de fer, tenu dans la main droite
    m.bone('massue', 'main_r', P(-1, 17.5, 15, -2), [0, 0, 0])
    q = 'massue'
    d = [0, -0.62, -1]
    _, fin = m.segment(q, P(-1, 17.5, 23, 5), d, 40, 6, 6, 'bone')
    for k in (12, 24):
        m.segment(q, [-17.5, 23 + d[1] * k / 1.31, 5 + d[2] * k / 1.31], d, 3, 7.4, 7.4, 'iron_dark')
    m.segment(q, fin, d, 15, 16, 13, 'bone_dark')
    m.segment(q, [fin[0], fin[1] + 0.6, fin[2] - 0.7], d, 9, 19, 9, 'bone')
    m.segment(q, [fin[0], fin[1] - 2, fin[2] - 2.4], d, 2.5, 17, 14.5, 'rust')
    c = [fin[0], fin[1] - 4.5, fin[2] - 5.3]
    for dd in ((0, 0.75, -0.65), (-1, 0, 0), (1, 0, 0), (0, -0.65, -0.75), (0, 0.65, 0.75)):
        st = [c[0] + dd[0] * 8, c[1] + dd[1] * 6, c[2] + dd[2] * 6]
        m.horn(q, st, list(dd), 7, 2.8, 'horn', parts=2)
    m.cube(q, [-18.5, 16, 4], [2, 12, 2], 'chain')
    echelle(m, 0.86)
    return m


def echelle(m, k):
    from dragon import scale_bones
    scale_bones(m, [b.name for b in m.bones], [0, 0, 0], k)


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
