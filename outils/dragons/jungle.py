"""Le Dragon de la Jungle : predateur des canopees, a mi-chemin entre le dragon, le cameleon et la mante.

Quadrupede de taille moyenne, bas sur pattes et tres souple : longues griffes en crochets pour grimper,
casque de cameleon, deux cornes jaunes balayees vers l'arriere, yeux de reptile en tourelles,
collerette et crete de nageoires veinees de jaune, longue queue prehensile bordee de nageoires.
Ecailles en taches de camouflage (mousse, sous-bois, brun).
"""
import commun  # noqa: F401
import matieres
from geo import Model
from dragon import box, P, scale_bones
from formes import arrondir, troncon, cote, plume, membrane, scallop
import math

NOM = 'dragon_jungle'

# membranes de flanc pour planer (comme le lezard volant Draco) : cotes allongees en eventail entre les pattes,
# repliees le long du corps au repos, deployees en vol plane. Angle des cotes (+ vers l'arriere), longueur.
COTES = [-52, -26, 0, 26, 52]
LONG_COTE = 46
PIVOT_COTES = (9.5, 26, -7)
REPLI_COTES = 82   # au repos les cotes pointent vers l'arriere


def cote_os(j, s):
    return 'flanc%d_%s' % (j, cote(s))


def nageoire(m, bone, base, yaw, pitch, L, W, roll=0):
    return plume(m, bone, base, yaw, pitch, L, W, roll=roll, mat='nageoire')


def build(selle_visible=True):
    matieres.palette('jungle')
    matieres.CAMO[0] = True
    matieres.BRAISE[0] = 0.05
    matieres.PLAQUES_LUMINEUSES[0] = False
    matieres.LUEUR_PLUMES[0] = 0.0
    matieres.VEINES[:] = []
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])

    # ------------------------------------------------------------------ corps (long, bas, souple)
    m.bone('corps', 'root', [0, 26, 0])
    c = 'corps'
    m.cube(c, [-9, 17, -25], [18, 17, 19], 'ecaille_clair')       # poitrail
    m.cube(c, [-8, 18, -7], [16, 15, 15], 'ecaille_clair')
    m.cube(c, [-8.5, 18, 7], [17, 15, 16], 'ecaille_clair')       # hanches
    m.cube(c, [-7, 33.5, -24], [14, 2, 46], 'ecaille')
    m.cube(c, [-6.5, 16.2, -23], [13, 2, 44], 'ventre')
    m.cube(c, [-5, 35.5, -22], [10, 1.5, 40], 'ecaille_sombre')
    for s in (1, -1):
        m.mirror_group('epaules')
        box(m, c, s, 7, 19, -25, 4, 14, 13, 'ecaille')
        box(m, c, s, 7.5, 19, 8, 3.5, 13, 14, 'ecaille')
        # rangee d'ecailles en bosses sur les flancs
        for k, z in enumerate(range(-20, 20, 7)):
            box(m, c, s, 8.6 + (k % 2) * 0.3, 27 - (k % 2) * 2, z, 1.4, 3, 4, 'ecaille_sombre')
        m.mirror_group(None)
    # crete dorsale : nageoires dressees, rayons jaunes (on laisse la place de la selle)
    for k, z in enumerate((-4, 3, 10, 17)):
        nageoire(m, c, [0, 35.5, z], 0, 40 - k * 3, 11 + (k % 2) * 3, 8, roll=90)

    # ------------------------------------------------------------------ pattes avant (griffes en crochets)
    for s in (1, -1):
        br, av, ma = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(br, c, P(s, 9, 26, -17), [0, 0, 0])
        m.bone(av, br, P(s, 12, 14, -16), [0, 0, 0])
        m.bone(ma, av, P(s, 12, 4, -17), [0, 0, 0])
        m.mirror_group('avant')
        box(m, br, s, 8, 12, -21, 7, 16, 9, 'ecaille_clair')
        box(m, br, s, 8.5, 20, -22, 6, 8, 10, 'ecaille')
        box(m, av, s, 9.5, 3, -19, 5, 12, 6, 'ecaille_clair')
        nageoire(m, av, P(s, 13, 12, -14), s * 30, -40, 7, 6, roll=s * -70)          # petite nageoire du coude
        box(m, ma, s, 9, 0, -22, 6.5, 4, 8, 'ecaille')
        for k, dx in enumerate((-2.2, 0, 2.2)):
            m.horn(ma, P(s, 12.2 + dx, 2, -22), [s * dx * 0.08, -0.15, -1], 10 - abs(dx) * 0.5, 2.2, 'griffe', bend=(0, -0.2, 0.02), parts=4)
        m.horn(ma, P(s, 9.5, 2, -19), [s * -0.6, -0.1, -0.6], 6, 1.8, 'griffe', bend=(0, -0.2, 0), parts=3)   # pouce
        m.mirror_group(None)

    # ------------------------------------------------------------------ pattes arriere (cuisses puissantes : il bondit)
    for s in (1, -1):
        cu, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(cu, c, P(s, 9, 27, 14), [0, 0, 0])
        m.bone(ti, cu, P(s, 12, 14, 18), [0, 0, 0])
        m.bone(pi, ti, P(s, 12, 4, 15), [0, 0, 0])
        m.mirror_group('arriere')
        box(m, cu, s, 7, 12, 7, 8, 18, 15, 'ecaille_clair')
        box(m, cu, s, 7.5, 24, 6, 7, 6, 16, 'ecaille')
        box(m, ti, s, 9.5, 3, 14, 5, 12, 6, 'ecaille_clair')
        box(m, pi, s, 9, 0, 9, 6.5, 4, 9, 'ecaille')
        for k, dx in enumerate((-2.2, 0, 2.2)):
            m.horn(pi, P(s, 12.2 + dx, 2, 9), [s * dx * 0.08, -0.15, -1], 9 - abs(dx) * 0.5, 2.2, 'griffe', bend=(0, -0.2, 0.02), parts=4)
        m.horn(pi, P(s, 12, 3, 17), [0, -0.2, 1], 5, 1.8, 'griffe', parts=2)          # ergot
        m.mirror_group(None)

    # ------------------------------------------------------------------ membranes de flanc (vol plane)
    px, py, pz = PIVOT_COTES
    for s in (1, -1):
        m.mirror_group('flancs_cotes')
        for j, deg in enumerate(COTES):
            n = cote_os(j, s)
            m.bone(n, c, P(s, px, py, pz), [0, s * -(REPLI_COTES - deg), 0])
            ang = math.radians(deg)
            d = [math.cos(ang), 0, math.sin(ang)]
            L = LONG_COTE * (1 - 0.12 * abs(j - 2))
            _, mid = m.segment(n, P(s, px, py, pz), [s * d[0], 0, d[2]], L * 0.55, 2.4, 2.4, 'ecaille')
            _, end = m.segment(n, mid, [s * d[0], 0, d[2]], L * 0.45, 1.7, 1.7, 'ecaille')
            m.horn(n, end, [s * d[0], 0, d[2]], 4, 1.6, 'griffe', parts=2)
        m.mirror_group(None)
    tips = []
    for j, deg in enumerate(COTES):
        ang = math.radians(deg)
        L = LONG_COTE * (1 - 0.12 * abs(j - 2)) + 2
        tips.append((px + math.cos(ang) * L, pz + math.sin(ang) * L))
        matieres.VEINES.append((px, pz, tips[-1][0], tips[-1][1], 0.35))
    for j in range(1, len(tips)):
        pan = [(px, pz), tips[j - 1], scallop(tips[j - 1], tips[j], (px, pz), 0.18), tips[j]]
        for s in (1, -1):
            membrane(m, s, pan, [(cote_os(j, s), px - 2, px + 60)], py - 0.3 - j * 0.03, step=2.0, groupe='mbflanc%d' % j)
    # petite toile entre la premiere cote et le bras, et entre la derniere et la cuisse
    for j, poly in ((0, [(px, pz), (px - 1, pz - 14), tips[0]]), (len(tips) - 1, [(px, pz), tips[-1], (px - 1, pz + 16)])):
        for s in (1, -1):
            membrane(m, s, poly, [(cote_os(j, s), px - 3, px + 60)], py - 0.5, step=2.0, groupe='mbflanc_bout%d' % j)

    # ------------------------------------------------------------------ cou
    m.bone('cou1', c, [0, 28, -24], [28, 0, 0])
    m.cube('cou1', [-6, 22, -36], [12, 12, 13], 'ecaille_clair')
    m.cube('cou1', [-4, 21.2, -35], [8, 2, 11], 'ventre')
    m.bone('cou2', 'cou1', [0, 28, -35], [10, 0, 0])
    m.cube('cou2', [-5, 23, -46], [10, 10, 12], 'ecaille_clair')
    m.cube('cou2', [-3.5, 22.2, -45], [7, 2, 10], 'ventre')
    for n, z in (('cou1', -26), ('cou1', -32), ('cou2', -38), ('cou2', -44)):
        nageoire(m, n, [0, 33.5 if n == 'cou1' else 32.5, z], 0, 30, 9, 7, roll=90)

    # ------------------------------------------------------------------ tete : casque de cameleon, cornes jaunes, yeux en tourelles
    m.bone('tete', 'cou2', [0, 28, -46], [-38, 0, 0])
    h = 'tete'
    m.cube(h, [-6.5, 22, -57], [13, 11, 12], 'ecaille_clair')        # crane
    m.cube(h, [-5, 22, -68], [10, 8, 12], 'ecaille_clair')           # museau
    m.cube(h, [-4, 22.5, -71], [8, 6.5, 3], 'ecaille')
    m.cube(h, [-4, 29.5, -67], [8, 2, 10], 'ecaille')                # chanfrein
    # casque : lame d'os qui monte vers l'arriere
    m.cube(h, [-2.5, 32.5, -57], [5, 4, 12], 'ecaille')
    m.cube(h, [-1.5, 35.5, -52], [3, 4, 9], 'ecaille', pivot=[0, 35.5, -52], rotation=[-20, 0, 0])
    m.horn(h, [0, 37, -45], [0, 0.35, 1], 8, 3, 'corne', parts=3)
    m.cube(h, [-4.5, 21.5, -68], [9, 1, 12], 'bouche')
    for s in (1, -1):
        m.mirror_group('tete')
        # yeux en tourelle, pupille fendue ambre
        box(m, h, s, 5.5, 26, -60, 3, 5, 5, 'ecaille')
        box(m, h, s, 8.4, 27.5, -58.5, 0.6, 2, 2, 'oeil')
        box(m, h, s, 8.8, 28, -58.2, 0.3, 1.0, 1.4, 'ecaille_sombre')
        box(m, h, s, 5, 30.5, -61, 4, 2, 7, 'ecaille_sombre')         # arcade
        # cornes jaunes, balayees vers l'arriere et legerement vers le haut
        m.horn(h, P(s, 4.5, 32, -50), [s * 0.28, 0.42, 1], 20, 3.6, 'corne', bend=(s * 0.01, 0.06, -0.02), parts=6)
        m.horn(h, P(s, 6, 29, -48), [s * 0.8, 0.05, 1], 11, 2.6, 'corne', parts=4)
        m.horn(h, P(s, 6, 24.5, -52), [s * 0.7, -0.3, 1], 7, 2.2, 'corne', parts=3)
        # collerette de nageoires sur les cotes du crane
        for k, (pitch, yaw, L) in enumerate(((30, 40, 14), (6, 58, 13), (-18, 50, 11))):
            nageoire(m, h, P(s, 6, 28 - k * 2.5, -48), s * yaw, pitch, L, 7, roll=s * -60)
        # dents
        for j in range(5):
            box(m, h, s, 3.6, 20.5, -69 + j * 2.6, 0.9, 1.6 + (j == 1) * 1.2, 0.9, 'dent')
        m.mirror_group(None)
    m.horn(h, [0, 29, -66], [0, 1, -0.2], 5, 2.6, 'corne', parts=2)     # petite corne du nez

    m.bone('machoire', h, [0, 23, -56], [0, 0, 0])
    j = 'machoire'
    m.cube(j, [-4.5, 18.5, -69], [9, 4, 14], 'ecaille_clair')
    m.cube(j, [-3.5, 17.8, -67], [7, 1, 11], 'ventre')
    m.cube(j, [-3.5, 22.3, -68], [7, 0.4, 12], 'bouche')
    m.cube(j, [-1.5, 22.5, -66], [3, 0.8, 9], 'langue')
    for s in (1, -1):
        m.mirror_group('machoire')
        for k in range(5):
            box(m, j, s, 3, 22.5, -68.5 + k * 2.6, 0.9, 1.3, 0.9, 'dent')
        nageoire(m, j, P(s, 2.5, 18.6, -60), s * 20, -50, 8, 6, roll=0)          # barbillons
        m.mirror_group(None)
    scale_bones(m, ('tete', 'machoire'), [0, 28, -46], 1.1)

    # ------------------------------------------------------------------ queue prehensile bordee de nageoires
    prev, z0, y0 = c, 22, 27
    queues = [(16, 11, 11, 6), (15, 9, 9, 4), (14, 7.5, 7.5, 2), (13, 6, 6, 0), (12, 4.6, 4.6, -2), (12, 3.4, 3.4, -4)]
    for i, (L, w, hh, rx) in enumerate(queues):
        n = 'queue%d' % (i + 1)
        m.bone(n, prev, [0, y0, z0], [rx, 0, 0])
        troncon(m, n, y0, z0 - 1, z0 + L + 1, w, hh, 0.84, 'ecaille_clair')
        m.cube(n, [-w / 2 + 1.2, y0 - hh / 2 - 0.4, z0], [w - 2.4, 1, L * 0.9], 'ventre')
        # nageoire dorsale continue, puis nageoires laterales a partir du milieu
        for k in range(0, L, 6):
            nageoire(m, n, [0, y0 + hh / 2, z0 + k], 0, 26 - i * 2, 9 + i * 1.2, 7, roll=90)
        if i >= 2:
            for s in (1, -1):
                m.mirror_group('qn%d' % i)
                for k in range(0, L, 6):
                    nageoire(m, n, P(s, w / 2 - 0.5, y0, z0 + k + 1), s * (60 - i * 4), 4, 8 + i * 1.6, 7, roll=s * -15)
                m.mirror_group(None)
        prev, z0 = n, z0 + L
    q = prev
    # feuille de nageoires au bout (comme une feuille de jungle)
    for k, yaw in enumerate((-34, -17, 0, 17, 34)):
        nageoire(m, q, [0, y0, z0 - 4], yaw, 4, 22 - abs(yaw) * 0.18, 10, roll=yaw * 0.6)
    nageoire(m, q, [0, y0 + 1.5, z0 - 6], 0, 30, 16, 9, roll=90)

    if selle_visible:
        m.bone('selle', c, [0, 36, -10])
        b = 'selle'
        m.cube(b, [-8, 35.6, -18], [16, 0.8, 16], 'tissu_selle')
        m.cube(b, [-6, 36.4, -16], [12, 2.5, 12], 'cuir_selle')
        m.cube(b, [-5, 38.9, -6], [10, 3.5, 2], 'cuir_selle')
        m.cube(b, [-1.5, 38.9, -17], [3, 3, 2], 'or_selle')
        for s in (1, -1):
            m.mirror_group('selle')
            box(m, b, s, 8.6, 24, -15, 0.6, 12, 3, 'cuir_selle')
            box(m, b, s, 8.2, 22, -16, 1.6, 2, 5, 'or_selle')
            m.mirror_group(None)
    return arrondir(m)


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
