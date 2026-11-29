"""L'Empereur des Squelettes : roi-mage d'Arcanum Mortem.

Grand squelette couronne qui flotte au-dessus du sol : robe noire et pourpre qui finit en
lambeaux, haut col de cape, epaulieres a cranes, couronne a pointes et gemmes violettes,
sceptre surmonte d'un crane et d'un orbe arcanique, grimoire enchaine a la ceinture.
Lueur violette (la Reine est rouge, le Dragon turquoise).

Unites : pixels Minecraft (16 = un bloc). Sol a y = 0, l'avant vers -Z.
"""
import math
import commun  # noqa: F401
import matieres  # noqa: F401
from geo import Model
from dragon import box, P


def cote(s):
    return 'l' if s > 0 else 'r'


def build():
    m = Model('empereur_squelettes')
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 24, 0])
    # ------------------------------------------------------------------ robe flottante
    m.bone('robe', 'bassin', [0, 24, 0])
    r = 'robe'
    m.cube(r, [-6, 15, -4.5], [12, 10, 9], 'robe_noire')
    m.cube(r, [-6.6, 22, -5.1], [13.2, 3, 10.2], 'or_sombre')
    m.cube(r, [-2.5, 14, -4.9], [5, 9, 0], 'pourpre', faces=['north'])
    # boucle de ceinture : crane d'or
    m.cube(r, [-1.8, 21.5, -5.8], [3.6, 3.6, 1], 'gold')
    m.cube(r, [-1.1, 22.6, -6.0], [0.9, 0.9, 0.4], 'arcane')
    m.cube(r, [0.2, 22.6, -6.0], [0.9, 0.9, 0.4], 'arcane')
    m.bone('robe_bas', r, [0, 15, 0])
    rb = 'robe_bas'
    m.cube(rb, [-7.5, 6, -5.5], [15, 9.5, 11], 'robe_noire')
    m.cube(rb, [-9, -2, -6.5], [18, 8.5, 13], 'robe_noire')
    m.cube(rb, [-3, -2, -6.8], [6, 17, 0], 'pourpre_dechire', faces=['north'])
    m.cube(rb, [-9.5, -4, 6.8], [19, 12, 0], 'pourpre_dechire', faces=['south'])
    for s in (1, -1):
        m.mirror_group('pans')
        box(m, rb, s, 9.2, -4, -5, 0, 12, 11, 'pourpre_dechire', faces=['east' if s > 0 else 'west'])
        m.mirror_group(None)
    # fumee d'ame sous la robe (il ne touche pas le sol)
    m.cube(rb, [-5, -3.5, -4], [10, 2, 8], 'arcane')
    # grimoire enchaine a la hanche gauche
    m.cube(r, [6.2, 13, -3], [2.2, 6, 5], 'pourpre')
    m.cube(r, [6.0, 13.3, -2.6], [0.4, 5.4, 4.2], 'gold')
    m.cube(r, [8.2, 15, -1.2], [0.5, 1.8, 1.8], 'arcane')
    m.segment(r, [6.5, 23, -1], [0.1, -1, 0], 4.5, 0.7, 0.7, 'chain')

    # ------------------------------------------------------------------ torse
    m.bone('torse', 'bassin', [0, 25, 0], [-3, 0, 0])
    t = 'torse'
    m.cube(t, [-5, 24, -3.5], [10, 6, 7], 'robe_noire')
    for y in range(26, 40, 2):
        m.cube(t, [-1, y, 1.5], [2, 1.6, 2], 'bone')
    m.cube(t, [-0.8, 30.5, -3.8], [1.6, 8, 1.2], 'bone')
    m.cube(t, [-3, 30, -2], [6, 7, 4], 'arcane')
    m.cube(t, [-1.5, 32, -1], [3, 3, 2], 'arcane_vif')
    for s in (1, -1):
        m.mirror_group('cotes')
        for k, y in enumerate(range(31, 39, 2)):
            pts = [P(s, 0.8, y, 2.5), P(s, 4.6, y, 2), P(s, 5.6, y - 0.6, -1), P(s, 4.1, y - 1.2, -3.2), P(s, 1, y - 1.4, -3.6)]
            m.polyline(t, pts, 1.2, 1.2, 'bone')
        m.segment(t, P(s, 0.5, 39.5, -2.5), [s * 1, 0.1, 0.3], 7, 1.4, 1.4, 'bone')
        # epaulieres : plaques d'or noirci et crane
        box(m, t, s, 4.5, 37, -4, 6, 3.5, 8, 'armor')
        box(m, t, s, 5, 40.2, -3.5, 5, 1.2, 7, 'or_sombre')
        box(m, t, s, 6, 36, -4.6, 3.5, 3.5, 1, 'skull')
        box(m, t, s, 6.8, 37.4, -4.9, 0.8, 0.8, 0.4, 'arcane')
        box(m, t, s, 8.0, 37.4, -4.9, 0.8, 0.8, 0.4, 'arcane')
        for k in range(3):
            m.horn(t, P(s, 6 + k * 1.6, 41, -2 + k * 2), [s * 0.5, 1, 0.1 * k], 4 - k * 0.6, 1.4, 'horn', parts=2)
        m.mirror_group(None)
    m.cube(t, [-3, 39, -1.5], [6, 2, 4], 'pourpre')
    # medaillon
    m.segment(t, P(1, 3, 40, -3), [-1, -1.6, -0.2], 5, 0.6, 0.6, 'gold')
    m.segment(t, P(-1, 3, 40, -3), [1, -1.6, -0.2], 5, 0.6, 0.6, 'gold')
    m.cube(t, [-1.3, 34.2, -5], [2.6, 2.6, 1], 'gold')
    m.cube(t, [-0.7, 34.8, -5.3], [1.4, 1.4, 0.4], 'arcane_vif')

    # haut col de la cape (en eventail derriere la tete)
    m.bone('col', t, [0, 40, 3], [-10, 0, 0])
    for i in range(9):
        a = math.radians(-70 + 140 * i / 8)
        d = [math.sin(a), math.cos(a), 0.12]
        L = 13 - abs(i - 4) * 0.8
        mat = 'pourpre' if i % 2 else 'robe_noire'
        m.segment('col', [0, 39.5, 3.5], d, L, 4.2, 0.5, mat)
        if i % 2 == 0:
            _, fin = m.segment('col', [0, 39.5, 3.2], d, L + 1, 0.9, 0.9, 'gold')
    m.cube('col', [-6, 38.5, 2.5], [12, 2.5, 2], 'gold')
    # cape dechiree
    m.bone('cape', t, [0, 39, 4.5], [5, 0, 0])
    m.cube('cape', [-8, 0, 4.6], [16, 39, 0], 'pourpre_dechire', faces=['south'])
    m.cube('cape', [-8, 0, 4.5], [16, 39, 0], 'robe_noire', faces=['north'])

    # ------------------------------------------------------------------ tete et couronne
    m.bone('cou', t, [0, 40, 0])
    m.cube('cou', [-1, 40, -1], [2, 3, 2], 'bone')
    m.bone('tete', 'cou', [0, 42.5, 0])
    h = 'tete'
    m.cube(h, [-3.6, 44, -4], [7.2, 7.2, 7.5], 'bone')
    m.cube(h, [-3, 41.6, -3.8], [6, 2.6, 5], 'bone')
    m.cube(h, [-2.6, 43, -4.1], [5.2, 0.8, 0.5], 'teeth')
    m.cube(h, [-0.6, 45.4, -4.3], [1.2, 1.2, 0.5], 'socket')
    m.bone('machoire', h, [0, 43, 0])
    m.cube('machoire', [-2.8, 40.6, -3.9], [5.6, 1.6, 4.6], 'bone_dark')
    m.cube('machoire', [-2.4, 41.8, -4.1], [4.8, 0.7, 0.5], 'teeth')
    for s in (1, -1):
        m.mirror_group('yeux')
        box(m, h, s, 0.8, 47, -4.2, 2.3, 1.9, 0.5, 'socket')
        box(m, h, s, 1.3, 47.4, -4.4, 1.3, 1.1, 0.5, 'arcane_vif')
        box(m, h, s, 3.4, 44.4, -3, 0.5, 2.6, 4, 'bone_dark')
        m.mirror_group(None)
    # couronne a pointes : anneau d'or noirci, pointes hautes, gemmes violettes
    m.cube(h, [-4.2, 50.6, -4.6], [8.4, 2, 8.6], 'or_sombre')
    m.cube(h, [-4.4, 50.3, -4.8], [8.8, 0.8, 0.2], 'gold')
    pointes = [(0, -4.6, 10), (-2.6, -4.4, 7), (2.6, -4.4, 7), (-4.2, -1.5, 8), (4.2, -1.5, 8), (-4.2, 2.2, 6.5), (4.2, 2.2, 6.5),
               (-2, 3.9, 7.5), (2, 3.9, 7.5)]
    for x, z, L in pointes:
        m.horn(h, [x, 52.4, z], [x * 0.07, 1, z * 0.04], L, 1.6, 'or_sombre', parts=3)
    m.cube(h, [-1, 51, -5.2], [2, 2, 0.8], 'arcane')
    for x in (-2.6, 2.6):
        m.cube(h, [x - 0.6, 51.2, -5.0], [1.2, 1.2, 0.6], 'arcane')
    m.cube(h, [-0.7, 61.5, -5.2], [1.4, 1.4, 1.4], 'arcane_vif')

    # ------------------------------------------------------------------ bras
    BRAS = {1: (-10, -40, 0), -1: (6, -36, 0)}
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        ra, rf, ry = BRAS[s]
        m.bone(a, t, P(s, 7.5, 38, 0), [ra, 0, s * -10])
        m.bone(f, a, P(s, 7.8, 28, 0), [rf, s * ry, 0])
        m.bone(mn, f, P(s, 7.8, 19, 0))
        m.mirror_group('bras')
        box(m, a, s, 6.9, 28, -0.8, 1.6, 10, 1.6, 'bone')
        # manche large de la robe
        box(m, a, s, 5.6, 27, -2.3, 4.4, 9, 4.6, 'robe_noire')
        box(m, f, s, 6.6, 19, -1.0, 1, 9, 1, 'bone')
        box(m, f, s, 8.2, 19, 0.2, 1, 9, 1, 'bone')
        box(m, f, s, 5.2, 21, -2.8, 5.2, 6.5, 5.4, 'pourpre_dechire')
        box(m, f, s, 5.0, 26, -3, 5.6, 1.4, 5.8, 'or_sombre')
        box(m, mn, s, 6.4, 16.5, -1.5, 3, 3, 3, 'bone_dark')
        for k, dz in enumerate((-1.2, 0, 1.2)):
            m.segment(mn, P(s, 7.9, 16.8, dz), [0, -1, -0.2], 4.5, 0.8, 0.8, 'bone')
        box(m, mn, s, 8.9, 17, -1.8, 0.8, 1.2, 1.2, 'gold')  # bague
        m.mirror_group(None)
    # flamme d'ame violette dans la main gauche
    m.cube('main_l', [6.4, 10.5, -3.5], [3, 3.8, 3], 'arcane')
    m.cube('main_l', [7.1, 13.6, -2.8], [1.6, 2.6, 1.6], 'arcane_vif')
    # sceptre a crane dans la main droite
    ra, rf, ry = BRAS[-1]
    m.bone('sceptre', 'main_r', [-7.8, 17, 0], [-(ra + rf), 0, 0])
    g = 'sceptre'
    m.cube(g, [-8.5, -2, -0.7], [1.4, 50, 1.4], 'armor')
    for y in (-2, 12, 26):
        m.cube(g, [-8.9, y, -1.1], [2.2, 1.6, 2.2], 'or_sombre')
    m.segment(g, [-7.8, 30, 0], [0.15, 1, 0.1], 16, 0.5, 0.5, 'chain')
    # tete du sceptre : crane couronne tenu par 4 griffes, orbe arcanique au-dessus
    m.cube(g, [-9.6, 46, -1.8], [3.6, 3, 3.6], 'or_sombre')
    m.cube(g, [-10, 49, -2.4], [4.4, 4, 4.6], 'skull')
    m.cube(g, [-9.4, 50.6, -2.6], [1.2, 1, 0.4], 'arcane_vif')
    m.cube(g, [-7.6, 50.6, -2.6], [1.2, 1, 0.4], 'arcane_vif')
    for dx, dz in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
        m.horn(g, [-7.8 + dx * 1.8, 53, dz * 1.8], [dx * 0.5, 1, dz * 0.5], 6, 1.2, 'or_sombre', bend=(-dx * 0.35, 0, -dz * 0.35), parts=3)
    m.cube(g, [-10.3, 54.5, -2.5], [5, 5, 5], 'arcane')
    m.cube(g, [-9.3, 55.5, -1.5], [3, 3, 3], 'arcane_vif')
    m.horn(g, [-7.8, -2, 0], [0, -1, 0], 5, 1.4, 'or_sombre', parts=2)
    return m


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
