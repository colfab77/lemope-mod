"""La Reine des Squelettes : reine morte-vivante, robe noire et pourpre, grande collerette
d'or en eventail, couronne a rubis, glaive a lame courbe et flamme d'ame rouge.

Unites : pixels Minecraft (16 = un bloc). Sol a y = 0, l'avant vers -Z.
Cote +1 = os '_l', cote -1 = os '_r' (la main droite tient le glaive).
"""
import math
import commun  # noqa: F401
from geo import Model
from dragon import box, P


def cote(s):
    return 'l' if s > 0 else 'r'


BRAS = {1: (8, -30, 10), -1: (-14, 72, 0)}  # (epaule rx, coude rx, ry du coude)


def build():
    m = Model('reine_squelettes')
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 22, 0])
    # ------------------------------------------------------------------ robe
    m.bone('jupe', 'bassin', [0, 22, 0])
    m.cube('jupe', [-6, 13, -4.5], [12, 10, 9], 'cloth_black')
    m.cube('jupe', [-2.5, 12, -4.8], [5, 11, 0], 'velvet', faces=['north'])
    m.cube('jupe', [-6.5, 20, -5], [13, 3, 10], 'gold')
    m.bone('jupe_bas', 'jupe', [0, 13, 0])
    m.cube('jupe_bas', [-8, 6, -6], [16, 8, 12], 'cloth_black')
    m.cube('jupe_bas', [-10, 0, -7.5], [20, 7, 15], 'cloth_black')
    m.cube('jupe_bas', [-3.5, 0, -7.8], [7, 14, 0], 'velvet', faces=['north'])
    m.cube('jupe_bas', [-11, -0.5, 7.6], [22, 9, 0], 'velvet_torn', faces=['south'])
    for s in (1, -1):
        m.mirror_group('pans')
        box(m, 'jupe_bas', s, 10.2, 0, -6, 0, 9, 13, 'velvet_torn', faces=['east' if s > 0 else 'west'])
        box(m, 'jupe_bas', s, 3.5, 13.5, -6.3, 1, 1, 1, 'ruby')
        m.mirror_group(None)
    for k in range(3):
        m.cube('jupe_bas', [-0.5, 10 - k * 4, -7.9], [1, 1, 0.5], 'gold')

    # ------------------------------------------------------------------ torse : corset et cage
    m.bone('torse', 'bassin', [0, 24, 0], [-4, 0, 0])
    t = 'torse'
    m.cube(t, [-5, 22, -3.5], [10, 7, 7], 'armor_queen')
    m.cube(t, [-5.5, 28, -4], [11, 1.5, 8], 'gold')
    for y in range(29, 39, 2):
        m.cube(t, [-1, y, 1.5], [2, 1.6, 2], 'bone')
    m.cube(t, [-0.8, 29.5, -3.8], [1.6, 7.5, 1.2], 'bone')
    m.cube(t, [-3, 30, -2], [6, 6, 4], 'soul_red')
    for s in (1, -1):
        m.mirror_group('cotes')
        for k, y in enumerate(range(30, 38, 2)):
            pts = [P(s, 0.8, y, 2.5), P(s, 4.5, y, 2), P(s, 5.5, y - 0.6, -1), P(s, 4, y - 1.2, -3.2), P(s, 1, y - 1.4, -3.6)]
            m.polyline(t, pts, 1.2, 1.2, 'bone')
        m.segment(t, P(s, 0.5, 38.5, -2.5), [s * 1, 0.1, 0.3], 7, 1.4, 1.4, 'bone')
        # epaulieres noires et or
        box(m, t, s, 4.5, 36.5, -3.5, 5, 3, 7, 'armor')
        box(m, t, s, 5, 39.2, -3, 4, 1, 6, 'gold')
        m.horn(t, P(s, 8, 39, 0), [s * 0.8, 1, 0.1], 5, 1.8, 'gold', parts=2)
        m.mirror_group(None)
    m.cube(t, [-3, 38, -1.5], [6, 2, 4], 'velvet')

    # collerette en eventail (or et velours)
    m.bone('collerette', t, [0, 38, 3.5], [-12, 0, 0])
    n = 13
    for i in range(n):
        a = math.radians(-78 + 156 * i / (n - 1))
        d = [math.sin(a), math.cos(a), 0.18]
        L = 17 - abs(i - (n - 1) / 2) * 0.9
        if i % 2 == 0:
            _, fin = m.segment('collerette', [0, 38, 4], d, L, 1.3, 1.3, 'gold')
            m.cube('collerette', [fin[0] - 0.8, fin[1] - 0.8, fin[2] - 0.8], [1.6, 1.6, 1.6], 'ruby')
        else:
            m.segment('collerette', [0, 38, 4.4], d, L - 2, 3.4, 0.4, 'velvet', roll=0)
    m.cube('collerette', [-5, 37, 3], [10, 3, 2], 'gold')

    # cape dechiree
    m.bone('cape', t, [0, 38, 4.5], [6, 0, 0])
    m.cube('cape', [-7, 2, 4.6], [14, 36, 0], 'velvet_torn', faces=['south'])
    m.cube('cape', [-7, 2, 4.5], [14, 36, 0], 'cloth_black', faces=['north'])

    # ------------------------------------------------------------------ tete et couronne
    m.bone('cou', t, [0, 39, 0])
    m.cube('cou', [-1, 39, -1], [2, 3, 2], 'bone')
    m.bone('tete', 'cou', [0, 41.5, 0])
    h = 'tete'
    m.cube(h, [-3.5, 43, -4], [7, 7, 7.5], 'bone')
    m.cube(h, [-3, 41, -3.8], [6, 2.5, 5], 'bone')
    m.cube(h, [-2.5, 42.2, -4.1], [5, 0.8, 0.5], 'teeth')
    m.cube(h, [-0.6, 44.5, -4.3], [1.2, 1.2, 0.5], 'socket')
    for s in (1, -1):
        m.mirror_group('yeux')
        box(m, h, s, 0.8, 46, -4.2, 2.2, 1.8, 0.5, 'socket')
        box(m, h, s, 1.3, 46.4, -4.4, 1.2, 1, 0.5, 'eye_red')
        box(m, h, s, 3.3, 43.5, -3, 0.5, 2.5, 4, 'bone_dark')
        m.mirror_group(None)
    # voile de velours derriere la tete
    m.cube(h, [-4, 36, 3.6], [8, 13, 0], 'velvet_torn', faces=['south'])
    m.cube(h, [-4, 49.5, -4.5], [8, 1.5, 8.5], 'gold')
    for k, (x, z) in enumerate(((0, -4.4), (-3, -4.4), (3, -4.4), (-4, -1), (4, -1), (-3, 3.5), (3, 3.5), (0, 3.6))):
        L = 6.5 if k == 0 else 4.5 if k < 3 else 3.5
        m.segment(h, [x, 50.5, z], [x * 0.06, 1, z * 0.03], L, 1.2, 1.2, 'gold')
    m.cube(h, [-0.9, 50.3, -4.9], [1.8, 1.8, 0.6], 'ruby')
    m.cube(h, [-0.7, 56.8, -4.8], [1.4, 1.4, 1.4], 'ruby')

    # ------------------------------------------------------------------ bras
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        ra, rf, ry = BRAS[s]
        m.bone(a, t, P(s, 7, 37, 0), [ra, 0, s * -8])
        m.bone(f, a, P(s, 7.5, 27, 0), [rf, s * ry, 0])
        m.bone(mn, f, P(s, 7.5, 18, 0))
        m.mirror_group('bras')
        box(m, a, s, 6.2, 27, -0.8, 1.6, 10, 1.6, 'bone')
        box(m, a, s, 5.8, 26, -1.2, 2.4, 2, 2.4, 'bone_dark')
        box(m, f, s, 6.2, 18, -1.2, 1, 9, 1, 'bone')
        box(m, f, s, 7.8, 18, 0.2, 1, 9, 1, 'bone')
        box(m, f, s, 5.8, 19, -1.5, 3.4, 3.5, 3, 'gold')
        box(m, f, s, 5.6, 20, -1.7, 3.8, 1, 3.4, 'armor')
        box(m, mn, s, 6, 15.5, -1.5, 3, 3, 3, 'bone_dark')
        for k, dz in enumerate((-1.2, 0, 1.2)):
            m.segment(mn, P(s, 7.5, 15.8, dz), [0, -1, -0.15], 4.5, 0.8, 0.8, 'bone')
        m.mirror_group(None)
    # flamme d'ame dans la main gauche
    m.cube('main_l', [6.3, 10, -3.2], [2.8, 3.6, 2.8], 'soul_red')
    m.cube('main_l', [7, 13, -2.6], [1.4, 2.4, 1.4], 'eye_red')
    # glaive : tenu droit devant elle dans la main droite
    ra, rf, ry = BRAS[-1]
    m.bone('glaive', 'main_r', [-7.5, 16, 0], [-(ra + rf), 0, 0])
    g = 'glaive'
    m.cube(g, [-8.2, -4, -0.7], [1.4, 58, 1.4], 'armor')
    for y in (-4, 14, 30, 52):
        m.cube(g, [-8.6, y, -1.1], [2.2, 2, 2.2], 'gold')
    m.cube(g, [-8.8, 54, -1.4], [2.6, 3, 2.8], 'gold')
    m.cube(g, [-8.2, 55, -1.9], [1.4, 1.4, 0.6], 'ruby')
    # lame courbe en croissant vers l'avant
    pts = [(57, -1), (62, -3), (66, -6), (68, -10), (68, -14), (66, -17.5)]
    for i, ((y0, z0), (y1, z1)) in enumerate(zip(pts, pts[1:])):
        w = 5.5 - i * 0.8
        m.segment(g, [-7.5, y0, z0], [0, y1 - y0, z1 - z0], math.hypot(y1 - y0, z1 - z0) + 1.6, 1, w, 'blade', roll=0)
    m.segment(g, [-7.5, 57, 0.5], [0, 1, 0.5], 9, 1, 2, 'blade')
    m.cube(g, [-8, -6, -1], [1, 2.5, 2], 'gold')
    return m


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
