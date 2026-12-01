"""Le Dragon d'Acier : un rapace de guerre en fer noirci, fait pour la vitesse et le carnage.

Meme ossature que le Dragon de Feu (il marche sur les poignets de ses ailes), mais :
 - des ailes sans membrane, faites de lames d'acier qui se chevauchent comme les remiges d'un corbeau ;
 - une tete casquee, un long bec-poignard crochu, des yeux de forge dans une fente de visiere ;
 - un cou court et epais, cerclé d'anneaux d'armure et d'une fraise de lames ;
 - un corps blinde (plaques rivetees, brechet en eperon pour fendre l'air) ;
 - une queue tres courte terminee par un eventail de lames.
"""
import math
import commun  # noqa: F401
import matieres
from geo import Model
from dragon import box, P, scale_bones
from formes import arrondir, troncon, cote, plume
import feu

NOM = 'dragon_acier'
ECHELLE = 0.45


def lame(m, bone, base, yaw, pitch, L, W, roll=0):
    return plume(m, bone, base, yaw, pitch, L, W, roll=roll, mat='lame')


def corps(m):
    m.bone('corps', 'root', [0, 80, 0])
    c = 'corps'
    m.cube(c, [-16, 60, -44], [32, 36, 34], 'ecaille_clair')            # poitrail
    m.cube(c, [-14, 64, -12], [28, 30, 22], 'ecaille_clair')
    m.cube(c, [-13, 66, 8], [26, 28, 22], 'ecaille_clair')               # hanches
    # brechet en eperon : la proue du rapace
    m.cube(c, [-9, 55, -46], [18, 8, 34], 'acier')
    m.cube(c, [-6, 52, -40], [12, 4, 24], 'acier')
    m.cube(c, [-12, 66, -48], [24, 24, 5], 'acier')
    m.cube(c, [-10, 61, -12], [20, 4, 22], 'ventre')
    m.cube(c, [-9, 64, 8], [18, 3, 20], 'ventre')
    # dossiere : plaques qui se chevauchent d'avant en arriere
    for k, z in enumerate(range(-46, 30, 8)):
        y = 95.5 - max(0, z - 6) * 0.08
        w = 30 - max(0, z) * 0.18
        m.cube(c, [-w / 2, y, z], [w, 3.5, 9.5], 'acier')
    for s in (1, -1):
        m.mirror_group('flanc')
        # tassettes sur les flancs
        for k, z in enumerate(range(-42, -10, 10)):
            box(m, c, s, 14.5, 72 + k * 1.5, z, 2.5, 20 - k * 2, 11, 'acier')
        # epaulieres : grosses plaques bombees au-dessus des ailes
        box(m, c, s, 10, 92, -46, 12, 8, 22, 'acier')
        box(m, c, s, 12, 88, -44, 8, 6, 18, 'acier')
        m.horn(c, P(s, 18, 99, -40), [s * 0.4, 1, 0.5], 13, 4.5, 'corne', bend=(0, -0.05, 0.1), parts=3)
        m.mirror_group(None)
    # crete de lames derriere la selle
    for k, z in enumerate((-2, 6, 14, 22)):
        lame(m, c, [0, 99 - k * 0.6, z], 0, 30 - k * 3, 20 - k * 2, 9, roll=90)
    return c


def ailes(m, c):
    """Memes os que les ailes du Dragon de Feu, mais habilles de lames au lieu d'une membrane."""
    ex, ey, ez = feu.EPAULE
    for s in (1, -1):
        a1, a2, a3 = 'aile1_' + cote(s), 'aile2_' + cote(s), 'aile3_' + cote(s)
        m.bone(a1, c, P(s, ex, ey, ez), [0, 0, 0])
        m.bone(a2, a1, P(s, 64, ey, ez), [0, 0, 0])
        m.bone(a3, a2, P(s, 128, ey, ez), [0, 0, 0])
        m.mirror_group('aile')
        box(m, a1, s, 14, ey - 5, ez - 5, 52, 10, 10, 'ecaille')
        box(m, a1, s, 18, ey - 6, ez - 6.5, 26, 12, 12, 'acier')
        box(m, a1, s, 44, ey - 5.5, ez - 6, 16, 11, 11, 'acier')
        m.horn(a1, P(s, 60, ey + 3, ez + 2), [s * 0.6, 0.4, 1], 16, 4.5, 'corne', parts=3)      # coude
        box(m, a2, s, 63, ey - 4, ez - 4, 66, 8, 8, 'ecaille')
        for k in range(4):
            box(m, a2, s, 66 + k * 14, ey - 4.5 + k * 0.2, ez - 5, 13, 9 - k * 0.4, 9, 'acier')     # brassards
        # poignet griffu (il marche dessus)
        box(m, a2, s, 122, ey - 6, ez - 6, 12, 12, 12, 'acier')
        m.horn(a2, P(s, 128, ey - 2, ez - 6), [s * 0.2, -0.35, -1], 22, 5, 'griffe', bend=(0, -0.12, 0.05), parts=4)
        m.horn(a2, P(s, 132, ey - 4, ez - 3), [s * 0.8, -0.5, -0.6], 14, 3.6, 'griffe', bend=(0, -0.1, 0), parts=3)
        m.horn(a2, P(s, 124, ey - 4, ez - 3), [s * -0.2, -0.6, -0.8], 12, 3.4, 'griffe', bend=(0, -0.1, 0), parts=3)
        m.horn(a2, P(s, 128, ey + 5, ez + 2), [s * 0.3, 1, 0.8], 12, 3.6, 'corne', parts=2)
        # rémiges secondaires (bras) : lames tournees vers l'arriere, puis rang de couvertures par-dessus
        for k, x in enumerate(range(20, 62, 7)):
            lame(m, a1, P(s, x, ey + 0.3, ez + 3), s * (-4 + k * 1.5), -2, 40 + k * 1.5, 11)
        for k, x in enumerate(range(66, 124, 7)):
            lame(m, a2, P(s, x, ey + 0.3, ez + 3), s * (4 + k * 2.6), -2, 50 - k * 0.6, 12)
        for k, x in enumerate(range(22, 124, 9)):
            lame(m, a1 if x < 64 else a2, P(s, x, ey + 1.1, ez + 2), s * (k * 2.2), -3, 22, 10)
        m.mirror_group(None)
        # doigts : os fins, chacun porte ses grandes lames (rémiges primaires)
        m.mirror_group('doigts')
        for k, (d, L) in enumerate(feu.DOIGTS):
            dk = 'doigt%d_%s' % (k, cote(s))
            m.bone(dk, a3, P(s, 128, ey, ez), [0, 0, 0])
            n = (d[0] ** 2 + d[2] ** 2) ** 0.5
            dd = [s * d[0] / n, 0, d[2] / n]
            L2 = L * 0.62
            _, end = m.segment(dk, P(s, 128, ey, ez), dd, L2, 4.2 - k * 0.5, 4.2 - k * 0.5, 'acier')
            yaw = math.degrees(math.atan2(d[0] / n, d[2] / n))
            for j, f in enumerate((0.2, 0.5, 0.8, 1.0)):
                bx, bz = 128 + d[0] / n * L2 * f, ez + d[2] / n * L2 * f
                ya = yaw - 16 + j * 4 if k else yaw - 6 + j * 2
                lame(m, dk, P(s, bx, ey + 0.4 + k * 0.12 + j * 0.05, bz), s * ya, -1, 46 + j * 10 - k * 3, 17 - k)
        m.mirror_group(None)


def build(selle_visible=True):
    matieres.palette('acier')
    matieres.BRAISE[0] = 0.10
    matieres.PLAQUES_LUMINEUSES[0] = False
    matieres.LUEUR_PLUMES[0] = 0.0
    matieres.VEINES[:] = []
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    c = corps(m)

    # ------------------------------------------------------------------ cou court et epais, anneaux d'armure, fraise de lames
    prev, pz = c, -42
    cous = [('cou1', 34, 24, 21), ('cou2', 8, 21, 18.5), ('cou3', -6, 18.5, 16.5)]
    for k, (n, rx, w, hh) in enumerate(cous):
        m.bone(n, prev, [0, 88, pz], [rx, 0, 0])
        L = 16
        troncon(m, n, 88, pz + 1, pz - L - 1, w, hh, 0.86, 'ecaille_clair')
        m.cube(n, [-w / 2 + 2.5, 88 - hh / 2 - 1, pz - L + 1], [w - 5, 2.5, L - 1], 'ventre')
        # anneau d'armure (gorgerin) : plaque dessus et sur les cotes
        m.cube(n, [-w / 2 - 1, 88 + hh / 2 - 3, pz - L + 2], [w + 2, 4.5, L - 1], 'acier')
        for s in (1, -1):
            m.mirror_group('cou%d' % k)
            box(m, n, s, w / 2 - 1.5, 84, pz - L + 3, 2.5, 10, L - 3, 'acier')
            # fraise : lames couchees vers l'arriere, ecartees
            for j in range(2):
                lame(m, n, P(s, w / 2 - 1, 92, pz - 4 - j * 7), s * (34 + j * 6), 16, 26 - k * 3, 8, roll=s * -35)
            m.mirror_group(None)
        lame(m, n, [0, 88 + hh / 2 + 1.5, pz - 6], 0, 26, 28 - k * 4, 9, roll=90)
        prev, pz = n, pz - L

    # ------------------------------------------------------------------ tete casquee, bec-poignard
    m.bone('tete', 'cou3', [0, 88, pz], [-38, 0, 0])
    h = 'tete'
    z0 = pz
    m.cube(h, [-10, 79, z0 - 22], [20, 17, 24], 'ecaille_clair')             # crane
    m.cube(h, [-10, 91, z0 - 28], [20, 7, 28], 'masque')                      # heaume
    m.cube(h, [-7.5, 97.5, z0 - 24], [15, 2.5, 22], 'masque')
    m.cube(h, [-1.5, 99.5, z0 - 28], [3, 3, 28], 'acier')                     # arete du heaume
    # bec : il s'affine et plonge vers l'avant, chanfrein d'acier qui descend du heaume
    piv = [0, 88, z0 - 22]
    m.cube(h, [-7, 80, z0 - 40], [14, 12, 20], 'masque', pivot=piv, rotation=[-6, 0, 0])
    m.cube(h, [-6, 89, z0 - 44], [12, 4, 24], 'masque', pivot=[0, 93, z0 - 22], rotation=[-15, 0, 0])
    m.cube(h, [-1.2, 92.5, z0 - 44], [2.4, 2, 24], 'acier', pivot=[0, 93, z0 - 22], rotation=[-15, 0, 0])
    m.cube(h, [-5, 80.5, z0 - 52], [10, 9, 14], 'masque', pivot=piv, rotation=[-9, 0, 0])
    m.cube(h, [-3.5, 79.5, z0 - 60], [7, 8, 10], 'masque', pivot=piv, rotation=[-13, 0, 0])
    m.horn(h, [0, 80.5, z0 - 61], [0, -0.55, -1], 12, 6, 'masque', bend=(0, -0.2, 0.05), parts=4)
    m.cube(h, [-6, 79.5, z0 - 52], [12, 1, 32], 'bouche')
    m.cube(h, [-5, 80.5, z0 - 26], [10, 3, 8], 'magma')                       # gorge de forge
    for s in (1, -1):
        m.mirror_group('visage')
        # visiere : arcade d'acier tres basse, fente rouge dessous
        box(m, h, s, 7, 89.5, z0 - 34, 4, 4, 18, 'masque', pivot=P(s, 9, 91, z0 - 24), rotation=[-6, s * 10, s * -10])
        box(m, h, s, 10.2, 86.5, z0 - 30, 0.8, 3.2, 10, 'ecaille_sombre')
        box(m, h, s, 10.5, 87.4, z0 - 29, 0.6, 1.4, 8, 'oeil')
        # couvre-joues
        box(m, h, s, 9, 79, z0 - 22, 3, 10, 14, 'acier')
        # events de la forge sur le bec
        box(m, h, s, 4.6, 86, z0 - 47, 1.2, 1.4, 4, 'ecaille_sombre')
        # cornes-lames du heaume, balayees vers l'arriere
        m.horn(h, P(s, 9, 96, z0 - 10), [s * 0.28, 0.22, 1], 54, 7.5, 'corne', bend=(s * 0.01, 0.07, -0.02), parts=8)
        m.horn(h, P(s, 10.5, 88, z0 - 6), [s * 0.7, -0.15, 1], 26, 4.5, 'corne', bend=(0, 0.05, 0.03), parts=4)
        # lames de crete sur les cotes du crane
        lame(m, h, P(s, 9, 94, z0 - 4), s * 26, 18, 36, 10, roll=s * -40)
        lame(m, h, P(s, 9.5, 86, z0 - 6), s * 36, 2, 28, 9, roll=s * -55)
        # dents en scie sous le bec
        for j in range(9):
            z = z0 - 50 + j * 3.3
            L = 4.5 if j in (1, 2) else 3
            box(m, h, s, 4.4 + j * 0.15, 80.5 - L + (8 - j) * 0.35, z, 1.2, L, 1.2, 'dent')
        m.mirror_group(None)
    for k, (p, L) in enumerate(((46, 46), (34, 40), (22, 32))):
        lame(m, h, [0, 100 - k, z0 - 10 + k * 3], 0, p, L, 11 - k, roll=90)

    m.bone('machoire', h, [0, 82, z0 - 14], [0, 0, 0])
    j = 'machoire'
    m.cube(j, [-7, 71, z0 - 46], [14, 9, 36], 'ecaille_clair')
    m.cube(j, [-4.5, 72, z0 - 56], [9, 7, 11], 'masque')
    m.horn(j, [0, 75, z0 - 56], [0, 0.1, -1], 6, 5, 'masque', parts=3)
    m.cube(j, [-6, 69.5, z0 - 44], [12, 2, 32], 'acier')
    m.cube(j, [-5, 79.6, z0 - 50], [10, 0.6, 36], 'bouche')
    m.cube(j, [-2.5, 80.2, z0 - 44], [5, 1.2, 24], 'langue')
    for s in (1, -1):
        m.mirror_group('machoire')
        for k in range(9):
            z = z0 - 52 + k * 3.3
            box(m, j, s, 4.4, 80, z, 1.2, 3, 1.2, 'dent')
        box(m, j, s, 5.5, 71, z0 - 22, 3, 10, 10, 'acier')
        m.mirror_group(None)
    scale_bones(m, ('tete', 'machoire'), [0, 88, z0], 1.2)

    ailes(m, c)
    feu.pattes(m, c)
    # greves et cuissots d'acier
    for s in (1, -1):
        m.mirror_group('greves')
        cu, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        box(m, cu, s, 7.5, 62, 9, 18, 20, 26, 'acier')
        box(m, ti, s, 10.5, 24, 13.5, 13, 22, 4, 'acier')
        box(m, ti, s, 10.5, 30, 14, 1.5, 16, 12, 'acier')
        box(m, pi, s, 12, 8, 16, 10, 10, 3, 'acier')
        m.mirror_group(None)

    # ------------------------------------------------------------------ queue tres courte + eventail de lames
    prev, z0, y0 = c, 30, 86
    for i, (L, w, hh, rx) in enumerate(((18, 16, 14, 14), (14, 12, 10, 4))):
        n = 'queue%d' % (i + 1)
        m.bone(n, prev, [0, y0, z0], [rx, 0, 0])
        troncon(m, n, y0, z0 - 1, z0 + L + 1, w, hh, 0.84, 'ecaille_clair')
        m.cube(n, [-w / 2 - 0.5, y0 + hh / 2 - 2.5, z0], [w + 1, 3.5, L], 'acier')
        m.cube(n, [-w / 2 + 2, y0 - hh / 2 - 0.8, z0], [w - 4, 2, L * 0.9], 'ventre')
        prev, z0 = n, z0 + L
    q = prev
    for k, yaw in enumerate((-48, -32, -16, 0, 16, 32, 48)):
        L = 42 - abs(yaw) * 0.18
        lame(m, q, [yaw * 0.06, y0 + 0.4 + (k % 2) * 0.4, z0 - 6], yaw, 6 - abs(yaw) * 0.06, L, 14, roll=yaw * 0.5)
    lame(m, q, [0, y0 + 3, z0 - 12], 0, 34, 30, 10, roll=90)

    if selle_visible:
        feu.selle(m, c)
    # deux fois plus petit que le Dragon de Feu (a peu pres la taille de la Wyverne)
    scale_bones(m, [b.name for b in m.bones], [0, 0, 0], ECHELLE)
    matieres.VEINES[:] = [(a * ECHELLE, b * ECHELLE, c_ * ECHELLE, d * ECHELLE, e * ECHELLE) for a, b, c_, d, e in matieres.VEINES]
    matieres.HAUTEUR[:] = [x * ECHELLE for x in matieres.HAUTEUR]
    return arrondir(m)


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
