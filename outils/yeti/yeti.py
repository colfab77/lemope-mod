"""Le Grand Yeti : colosse des neiges a quatre pattes avant, fourrure blanche, cornes de glace,
cristaux lumineux qui lui poussent sur le dos et brassards de glace aux poignets.

Unites : pixels Minecraft (16 = un bloc). Sol a y = 0, l'avant vers -Z.
Cote +1 = os '_l', cote -1 = os '_r'.
"""
import commun  # noqa: F401  (chemins)
from geo import Model
from dragon import box, P


def cote(s):
    return 'l' if s > 0 else 'r'


def touffe(m, bone, start, d, L, base, mat='fur', parts=2, bend=(0, 0, 0)):
    """Meche de poils : petite corne de fourrure."""
    return m.horn(bone, start, d, L, base, mat, bend=bend, parts=parts)


def frange(m, bone, x, y, z, sx, sy, face, mat='fur_torn'):
    """Rideau de poils (plan dechire en bas) : silhouette hirsute."""
    if face in ('north', 'south'):
        return m.cube(bone, [x, y, z], [sx, sy, 0], mat, faces=[face])
    return m.cube(bone, [x, y, z], [0, sy, sx], mat, faces=[face])


def build(jeune=False):
    """jeune=True : le mini yeti (sans trophees ni brassards, petites cornes, gros cristaux en moins)."""
    m = Model('mini_yeti' if jeune else 'grand_yeti')
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 32, 2])
    b = 'bassin'
    # ------------------------------------------------------------------ bassin
    m.cube(b, [-13, 26, -8], [26, 12, 18], 'fur')
    m.cube(b, [-12, 24, -7], [24, 3, 16], 'fur_dark')
    frange(m, b, -12, 16, -8.2, 24, 11, 'north')
    frange(m, b, -12, 15, 10.2, 24, 12, 'south')
    # ceinture de cuir et crocs de trophee
    if not jeune:
        m.cube(b, [-13.5, 33, -8.5], [27, 3, 19], 'leather')
        for k, x in enumerate((-7, -3, 1, 5)):
            m.horn(b, [x + 1, 33, -9], [0, -1, -0.15], 5, 1.8, 'tusk', parts=2)
    # queue courte et touffue
    touffe(m, b, [0, 30, 10], [0, -0.3, 1], 7, 6, 'fur', parts=3)

    # ------------------------------------------------------------------ jambes (courtes et epaisses)
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, 8, 30, 1), [-8, 0, s * -4])
        m.bone(t, c, P(s, 9, 16, 1), [14, 0, 0])
        m.bone(p, t, P(s, 9, 5, 1), [-6, 0, s * 4])
        m.mirror_group('jambe')
        box(m, c, s, 3, 15, -5, 12, 17, 12, 'fur')
        frange(m, c, s * 15.2 if s > 0 else -15.2, 14, -5, 12, 9, 'east' if s > 0 else 'west')
        touffe(m, c, P(s, 15, 22, 0), [s * 1, -0.3, 0], 5, 4)
        box(m, t, s, 4, 5, -4, 10, 12, 10, 'fur')
        box(m, t, s, 3, 4, -5, 12, 4, 12, 'fur_dark')
        touffe(m, t, P(s, 9, 9, -5), [0, -0.4, -1], 4, 4)
        touffe(m, t, P(s, 14, 8, 0), [s, -0.5, 0], 4, 4)
        # pied large de bete des neiges
        box(m, p, s, 3, 0, -10, 12, 5, 15, 'skin')
        box(m, p, s, 3.5, 4, -5, 11, 2, 9, 'fur_dark')
        for dx in (-3.6, 0, 3.6):
            m.horn(p, P(s, 9 + dx, 1.5, -10), [s * dx * 0.05, -0.15, -1], 5, 2.6, 'claw', parts=2)
        m.mirror_group(None)

    # ------------------------------------------------------------------ torse massif penche en avant
    m.bone('torse', b, [0, 36, 2], [-28, 0, 0])
    t = 'torse'
    m.cube(t, [-17, 36, -11], [34, 24, 24], 'fur')
    m.cube(t, [-15, 59, -9], [30, 8, 22], 'fur')
    # poitrail de peau nue, marque d'une rune de glace
    for s in (1, -1):
        m.mirror_group('pec')
        box(m, t, s, 0.5, 44, -12.5, 11, 12, 2, 'fur_dark')
        m.mirror_group(None)
    # flocon de givre grave sur le poitrail (lueur)
    for a in (0, 60, 120):
        m.cube(t, [-0.5, 44.5, -12.9], [1, 9, 0.4], 'rune_ice', pivot=[0, 49, -12.7], rotation=[0, 0, a])
    # bosse du dos et crete de poils bleutes
    m.cube(t, [-16, 50, 4], [32, 14, 12], 'fur')
    for k, y in enumerate(range(40, 66, 5)):
        touffe(m, t, [0, y, 13 + (k % 2)], [0, 0.5, 1], 6, 5, 'fur_blue', parts=2)
    # franges sous le ventre et sur les flancs
    frange(m, t, -16, 28, -11.2, 32, 10, 'north')
    for s in (1, -1):
        m.mirror_group('flanc')
        frange(m, t, s * 17.2 if s > 0 else -17.2, 30, -10, 22, 14, 'east' if s > 0 else 'west')
        for k, y in enumerate((40, 48, 56)):
            touffe(m, t, P(s, 17, y, -2 + k * 4), [s, -0.35, 0.2], 6, 5)
        m.mirror_group(None)
    # cristaux de glace qui lui poussent sur le dos (lueur)
    cristaux = [((0, 64, 6), (0, 1, 0.5), 22, 7), ((7, 62, 8), (0.5, 1, 0.6), 16, 5.5), ((-7, 62, 8), (-0.5, 1, 0.6), 16, 5.5),
                ((12, 56, 10), (0.9, 0.8, 0.6), 12, 4.5), ((-12, 56, 10), (-0.9, 0.8, 0.6), 12, 4.5),
                ((4, 52, 15), (0.3, 0.6, 1), 10, 4), ((-4, 52, 15), (-0.3, 0.6, 1), 10, 4)]
    if jeune:
        cristaux = cristaux[:3]
    for (x, y, z), d, L, base in cristaux:
        m.horn(t, [x, y, z], list(d), L, base, 'ice_glow', parts=3)
        m.horn(t, [x, y - 1, z], list(d), L * 0.45, base * 1.3, 'ice', parts=1)
    # collier d'os et de crocs
    if not jeune:
        m.cube(t, [-13, 58, -12], [26, 2.5, 3], 'leather')
        for k, x in enumerate((-10, -6, -2, 2, 6, 10)):
            m.horn(t, [x, 58.5, -12.5], [0, -1, -0.25], 6 if k in (2, 3) else 4.5, 2.2, 'tusk', parts=2)

    # ------------------------------------------------------------------ cou et tete
    m.bone('cou', t, [0, 62, -6], [16, 0, 0])
    m.cube('cou', [-9, 58, -14], [18, 10, 12], 'fur')
    m.bone('tete', 'cou', [0, 64, -12], [14, 0, 0])
    h = 'tete'
    m.cube(h, [-10, 57, -27], [20, 17, 16], 'fur')
    m.cube(h, [-7, 58, -28.5], [14, 10, 2.5], 'skin')
    m.cube(h, [-9, 66, -30], [18, 3.5, 4.5], 'fur_dark')           # arcade sourciliere
    m.cube(h, [-3.5, 61, -31], [7, 4.5, 3], 'skin_dark')       # museau
    m.cube(h, [-2.5, 64, -31.5], [5, 1.5, 1], 'skin')
    for s in (1, -1):
        m.mirror_group('visage')
        box(m, h, s, 2.2, 63.6, -29.2, 5, 2.6, 1, 'skin_dark')
        box(m, h, s, 2.8, 64, -29.6, 3.6, 1.8, 1, 'eye_ice')
        # favoris hirsutes
        touffe(m, h, P(s, 10, 61, -23), [s, -0.6, -0.3], 8, 6)
        touffe(m, h, P(s, 9, 67, -18), [s, 0.1, 0.2], 6, 4.5)
        # cornes de glace recourbees vers l'avant
        if jeune:   # petites cornes qui commencent a pousser
            m.horn(h, P(s, 8, 71, -17), [s * 1, 0.9, 0.2], 11, 6.5, 'ice', bend=(s * -0.3, -0.3, -0.3), parts=3)
        else:
            m.horn(h, P(s, 8, 71, -17), [s * 1, 0.9, 0.6], 30, 6.5, 'ice', bend=(s * -0.3, -0.42, -0.36), parts=7)
        m.horn(h, P(s, 8, 71, -17), [s * 1, 0.9, 0.6], 7, 7.2, 'ice_dark', parts=1)
        m.mirror_group(None)
    # crete de poils sur le crane
    for k, z in enumerate((-22, -17, -12)):
        touffe(m, h, [0, 74, z], [0, 1, 0.6], 7 - k, 5.5, 'fur_blue')
    # machoire et defenses
    m.bone('machoire', h, [0, 60, -14], [0, 0, 0])
    j = 'machoire'
    m.cube(j, [-7, 55.5, -28.5], [14, 3.5, 13], 'skin')
    m.cube(j, [-8.5, 50.5, -28], [17, 5.5, 14], 'fur')
    m.cube(j, [-7, 58.6, -28.6], [14, 1.4, 1.2], 'tusk')
    m.cube(j, [-6.5, 58.4, -27.4], [13, 0.6, 9], 'skin_dark')
    touffe(m, j, [0, 53, -23], [0, -1, -0.4], 7, 6)
    for s in (1, -1):
        m.mirror_group('defenses')
        m.horn(j, P(s, 6, 58, -27.5), [s * 0.5, 0.8, -0.8], 5, 3, 'tusk', bend=(s * 0.1, 0, -0.2), parts=3)
        m.mirror_group(None)
    m.cube(h, [-6.5, 56.5, -29], [13, 1.4, 1], 'tusk')
    for s in (1, -1):
        m.horn(h, P(s, 3.5, 57.5, -28.6), [0, -1, -0.1], 4, 1.8, 'tusk', parts=2)       # dents du haut

    # ------------------------------------------------------------------ bras (tres longs, il marche sur les poings)
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, 19, 56, -1), [22, 0, s * -14])
        m.bone(f, a, P(s, 21, 35, -1), [8, 0, s * 4])
        m.bone(mn, f, P(s, 21, 14, -1), [-10, 0, s * 6])
        m.mirror_group('bras')
        box(m, a, s, 15, 34, -7, 12, 24, 13, 'fur')
        box(m, a, s, 14, 52, -8, 14, 9, 15, 'fur')                 # epaule
        touffe(m, a, P(s, 27, 56, -1), [s, 0.6, 0], 7, 6, 'fur_blue')
        touffe(m, a, P(s, 21, 34, 6), [0, -0.6, 1], 7, 5)
        frange(m, a, 15 if s > 0 else -27, 28, 6.2, 12, 10, 'south')
        box(m, f, s, 15.5, 14, -6, 11, 22, 11, 'fur')
        frange(m, f, s * 26.7 if s > 0 else -26.7, 12, -6, 11, 12, 'east' if s > 0 else 'west')
        touffe(m, f, P(s, 21, 24, 5), [0, -0.5, 1], 6, 5)
        # brassard de glace a runes
        if not jeune:
            box(m, f, s, 15, 16, -6.5, 12, 6, 12, 'ice')
            box(m, f, s, 14.6, 18, -6.9, 12.8, 1.2, 12.8, 'rune_ice')
            m.horn(f, P(s, 27, 19, -1), [s, 0.3, 0], 6, 3, 'ice_glow', parts=2)
        # poing enorme
        box(m, mn, s, 14.5, 2, -8, 13, 12, 14, 'skin')
        box(m, mn, s, 14, 9, -8.5, 14, 6, 15, 'fur_dark')
        for k, x in enumerate((15.5, 18.6, 21.7, 24.8)):
            box(m, mn, s, x, 1.5, -9.5, 2.6, 4, 3, 'skin_dark')
            m.horn(mn, P(s, x + 1.3, 3, -9.5), [0, -0.5, -1], 4, 2.2, 'claw', parts=2)
        m.mirror_group(None)
    return m


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
