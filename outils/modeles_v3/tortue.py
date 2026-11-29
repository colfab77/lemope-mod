"""La Reine des Tortues : souveraine de la Tribu des Tortues (sable, jade et or).

Tortue debout, grande carapace bombee a ecailles de jade cerclees d'or, plastron de sable,
bec et yeux sages, couronne d'or a perles et jade, collier de coquillages, sceptre a orbe de jade.
VARIANTES : 'reine' (pagne et ceinture) et 'robe' (longue robe de ceremonie jade et or + traine).

Unites : pixels Minecraft. Sol a y = 0, l'avant vers -Z.
"""
import commun  # noqa: F401
import matieres  # noqa: F401
from geo import Model
from dragon import box, P

VARIANTES = ('reine', 'robe')


def cote(s):
    return 'l' if s > 0 else 'r'


def build(variante='reine', _selle=False):
    robe = variante == 'robe'
    m = Model('reine_tortue' + ('_robe' if robe else ''))
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 12, 0])
    b = 'bassin'
    m.cube(b, [-4.5, 10, -3], [9, 4, 6], 'peau_tortue')
    if not robe:
        m.cube(b, [-5, 12, -3.5], [10, 2, 7], 'or_tortue')
        m.cube(b, [-3, 4, -3.6], [6, 8, 0], 'robe_jade', faces=['north'])
        m.cube(b, [-1, 11.5, -4.2], [2, 2, 0.8], 'jade')
    # jambes trapues
    for s in (1, -1):
        j = 'jambe_' + cote(s)
        m.bone(j, b, P(s, 2.6, 11, 0))
        m.mirror_group('jambe')
        box(m, j, s, 1, 3, -2, 3.4, 8.5, 3.6, 'peau_tortue')
        box(m, j, s, 0.6, 0, -2.8, 4.2, 3.2, 4.6, 'peau_tortue')
        for k, dx in enumerate((0.4, 1.8, 3.2)):
            box(m, j, s, 0.6 + dx, 0, -3.4, 0.9, 1, 0.8, 'claw')
        box(m, j, s, 0.8, 6, -2.2, 3.8, 1, 4, 'or_tortue')  # bracelet de cheville
        m.mirror_group(None)
    if robe:
        m.bone('robe', b, [0, 13, 0])
        m.cube('robe', [-5.5, 6, -4], [11, 8, 8], 'robe_jade')
        m.cube('robe', [-6.5, -0.5, -4.8], [13, 7, 9.6], 'robe_jade')
        m.cube('robe', [-2, -0.5, -5], [4, 14, 0], 'robe_sable', faces=['north'])
        m.cube('robe', [-6, 12, -4.4], [12, 2, 8.8], 'or_tortue')
        m.cube('robe', [-1, 12.2, -5], [2, 1.8, 0.8], 'jade')
        # traine
        m.cube('robe', [-6, -0.4, 4.6], [12, 0, 10], 'robe_jade', faces=['up'])
        for k in range(3):
            m.cube('robe', [-0.6, 9 - k * 3.5, -4.6], [1.2, 1.2, 0.6], 'perle')

    # ------------------------------------------------------------------ torse et carapace
    m.bone('torse', b, [0, 14, 0], [-4, 0, 0])
    t = 'torse'
    m.cube(t, [-4.5, 14, -3], [9, 10, 6], 'peau_tortue')
    # plastron de sable a plaques
    m.cube(t, [-4, 14.5, -3.6], [8, 9, 1], 'peau_tortue_ventre')
    for y in (16.5, 19.5):
        m.cube(t, [-4.1, y, -3.8], [8.2, 0.5, 0.4], 'sable')
    m.cube(t, [-0.25, 14.5, -3.8], [0.5, 9, 0.4], 'sable')
    # grande carapace bombee
    m.bone('carapace', t, [0, 19, 3])
    c = 'carapace'
    # dome en couches de plus en plus petites
    m.cube(c, [-7, 10.5, 3], [14, 17, 3.5], 'ecaille')
    m.cube(c, [-6.2, 11.5, 6.5], [12.4, 15, 2.5], 'ecaille')
    m.cube(c, [-5, 13, 9], [10, 12, 1.8], 'ecaille')
    m.cube(c, [-3.2, 15, 10.8], [6.4, 8, 1], 'ecaille')
    # ecailles du bord (marginales) en sable, cerclees d'or
    for k in range(6):
        x = -6.6 + k * 2.64
        m.cube(c, [x, 9.6, 2.8], [2.4, 1.4, 3.2], 'sable')
    for s in (1, -1):
        m.mirror_group('bord')
        for k in range(6):
            box(m, c, s, 6.6, 11 + k * 2.8, 2.8, 1, 2.5, 3.2, 'sable')
        m.mirror_group(None)
    m.cube(c, [-7.3, 10.9, 2.6], [14.6, 0.5, 0.5], 'or_tortue')
    # crete de jade au centre, sertie d'or
    for k in range(3):
        m.cube(c, [-1.3, 15.5 + k * 2.6, 11.6], [2.6, 2, 0.8], 'jade')
        m.cube(c, [-1.6, 15.2 + k * 2.6, 11.5], [3.2, 0.4, 0.6], 'or_tortue')
    # collier de coquillages et perles
    m.cube(t, [-4, 23, -3.8], [8, 1.2, 1.2], 'or_tortue')
    for k, x in enumerate((-3, -1.5, 0, 1.5, 3)):
        mat = 'perle' if k != 2 else 'jade'
        m.cube(t, [x - 0.6, 21.6 - (2 - abs(k - 2)) * 0.6, -4.2], [1.2, 1.4, 0.8], mat)
    # epaulettes (petites carapaces d'or)
    for s in (1, -1):
        m.mirror_group('epaule')
        box(m, t, s, 4, 21.5, -3, 3, 2.5, 6, 'or_tortue')
        box(m, t, s, 4.5, 23.8, -2.5, 2, 0.8, 5, 'jade')
        m.mirror_group(None)
    if robe:
        m.cube(t, [-5, 14, -3.4], [10, 5, 6.8], 'robe_jade')
        m.cube(t, [-5.2, 18.5, -3.6], [10.4, 1, 7.2], 'or_tortue')
        # cape de ceremonie sous la carapace
        m.cube(t, [-6, 2, 3.4], [12, 21, 0], 'robe_sable', faces=['south'])

    # ------------------------------------------------------------------ tete
    m.bone('cou', t, [0, 24, -0.5])
    m.cube('cou', [-2, 23.5, -2.5], [4, 3, 4], 'peau_tortue')
    m.bone('tete', 'cou', [0, 26, -1])
    h = 'tete'
    m.cube(h, [-3, 26, -5], [6, 5, 6], 'peau_tortue')
    m.cube(h, [-2.2, 25.6, -6.6], [4.4, 3, 2], 'peau_tortue')
    # bec
    m.cube(h, [-1.6, 26, -7.2], [3.2, 2, 1], 'or_sombre')
    m.cube(h, [-1, 25.4, -7.4], [2, 0.8, 0.8], 'or_sombre')
    for s in (1, -1):
        m.mirror_group('yeux')
        box(m, h, s, 1.2, 28.5, -5.2, 1.6, 1.2, 0.4, 'perle')
        box(m, h, s, 1.7, 28.5, -5.4, 0.8, 1, 0.4, 'oeil_tortue')
        box(m, h, s, 1, 29.8, -5.3, 2.2, 0.5, 0.5, 'peau_tortue_ventre')  # sourcil
        m.mirror_group(None)
    # couronne
    m.cube(h, [-3.4, 31, -4.4], [6.8, 1.6, 6.8], 'or_tortue')
    for x, z, L in ((0, -4.5, 4.5), (-2.6, -4.3, 3), (2.6, -4.3, 3), (-3.3, -1, 3), (3.3, -1, 3), (-2.4, 2.1, 2.6), (2.4, 2.1, 2.6)):
        m.horn(h, [x, 32.4, z], [x * 0.05, 1, z * 0.03], L, 1.2, 'or_tortue', parts=2)
    m.cube(h, [-0.7, 31.2, -4.9], [1.4, 1.4, 0.6], 'jade')
    m.cube(h, [-0.6, 36.4, -4.9], [1.2, 1.2, 1.2], 'perle')
    for x in (-2.6, 2.6):
        m.cube(h, [x - 0.5, 35, -4.7], [1, 1, 1], 'perle')

    # ------------------------------------------------------------------ bras
    for s in (1, -1):
        a, f = 'bras_' + cote(s), 'avbras_' + cote(s)
        m.bone(a, t, P(s, 5.5, 22.5, 0), [0, 0, s * -8])
        m.bone(f, a, P(s, 6, 17, 0), [-30 if s < 0 else -10, 0, 0])
        m.mirror_group('bras')
        box(m, a, s, 4.6, 16.5, -1.6, 3, 6.5, 3.2, 'peau_tortue')
        box(m, f, s, 4.8, 11, -1.5, 2.8, 6.5, 3, 'peau_tortue')
        box(m, f, s, 4.5, 14, -1.8, 3.4, 1.4, 3.6, 'or_tortue')
        for dz in (-1.2, 0, 1.2):
            box(m, f, s, 5.6, 10, dz - 0.4, 1, 1.2, 0.8, 'claw')
        if robe:
            box(m, a, s, 4.2, 17, -2, 3.8, 5.5, 4, 'robe_jade')
        m.mirror_group(None)
    # sceptre (main droite) : baton de bois flotte, orbe de jade dans une coquille d'or
    m.bone('sceptre', 'avbras_r', [-6.2, 11, 0], [30, 0, 0])
    g = 'sceptre'
    m.cube(g, [-6.8, -1, -0.6], [1.2, 26, 1.2], 'wood')
    for y in (4, 14):
        m.cube(g, [-7.1, y, -0.9], [1.8, 1.2, 1.8], 'or_tortue')
    m.cube(g, [-7.6, 24.5, -1.4], [2.8, 1.2, 2.8], 'or_tortue')
    for dx, dz in ((-1, 0), (1, 0), (0, -1), (0, 1)):
        m.horn(g, [-6.2 + dx * 1.2, 25.5, dz * 1.2], [dx * 0.4, 1, dz * 0.4], 3.5, 0.9, 'or_tortue', bend=(-dx * 0.3, 0, -dz * 0.3), parts=2)
    m.cube(g, [-7.7, 26, -1.5], [3, 3, 3], 'jade')
    m.cube(g, [-7, 26.7, -2], [1.6, 1.6, 0.6], 'perle')
    return m


if __name__ == '__main__':
    for v in VARIANTES:
        mod = build(v)
        print(v, len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
