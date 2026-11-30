"""Le Dragon de Feu : un geant des montagnes de braise.

Ailes immenses qui lui servent aussi de pattes avant (il marche sur les poignets, griffes au sol),
pattes arriere puissantes et griffues, cou aussi long que le corps, grande tete cornue a la machoire lourde,
longue queue terminee par un eventail de plumes de braise. Ecailles d'obsidienne rougie, fissures de lave
sur les flancs, plaques du ventre couleur ambre, membranes veinees de feu.

Unites : pixels Minecraft (16 = un bloc). Sol a y = 0, l'avant vers -Z.
On construit la bete ailes deployees (pose de vol) ; les animations au sol replient les ailes.
"""
import commun  # noqa: F401
import matieres
from geo import Model
from dragon import box, P, scale_bones
from formes import arrondir, troncon, cote, membrane, plume, scallop

NOM = 'dragon_feu'
# hauteur des epaules (os des ailes) et du dos
EPAULE = (16, 94, -30)
# doigts des ailes : (direction, longueur), cote gauche, du bord d'attaque vers l'arriere
DOIGTS = [([1, 0, -0.06], 104), ([0.82, 0, 0.5], 110), ([0.45, 0, 0.9], 98), ([0.1, 0, 1], 84)]


def corps(m):
    m.bone('corps', 'root', [0, 80, 0])
    c = 'corps'
    # ------------------------------------------------------------------ corps (poitrail massif, taille fine, hanches)
    m.cube(c, [-17, 62, -42], [34, 34, 32], 'ecaille_clair')
    m.cube(c, [-14, 96, -40], [28, 6, 28], 'ecaille')
    m.cube(c, [-15, 65, -12], [30, 30, 22], 'ecaille_clair')
    m.cube(c, [-12, 95, -12], [24, 4, 22], 'ecaille')
    m.cube(c, [-14, 67, 8], [28, 27, 26], 'ecaille_clair')
    m.cube(c, [-11, 94, 10], [22, 4, 22], 'ecaille')
    # poitrail bombe et plaques du ventre
    m.cube(c, [-11, 66, -45], [22, 24, 4], 'ventre')
    m.cube(c, [-12, 58.5, -42], [24, 4, 30], 'ventre')
    m.cube(c, [-11, 61.5, -12], [22, 4, 22], 'ventre')
    m.cube(c, [-10, 64.5, 8], [20, 3, 24], 'ventre')
    for s in (1, -1):
        m.mirror_group('epaule')
        # epaules et muscles des ailes
        box(m, c, s, 12, 78, -44, 9, 22, 20, 'ecaille')
        box(m, c, s, 14, 70, 6, 3, 22, 24, 'ecaille')
        m.mirror_group(None)
    # epines dorsales (on laisse la place de la selle)
    for k, z in enumerate(range(-6, 34, 6)):
        top = 99 if z < 10 else 98
        L = 15 - abs(z - 8) * 0.22
        m.horn(c, [0, top, z + 2], [0, 1, 0.55], L, 5, 'corne', bend=(0, -0.05, 0.08), parts=3)
        m.cube(c, [-2.5, top - 1, z], [5, 2, 5], 'ecaille_sombre')
    for z in (-40, -34, -28, -22, -16, -10):
        m.cube(c, [-2, 101.5, z], [4, 1.5, 4], 'ecaille_sombre')

    return c


def ailes(m, c):
    # ------------------------------------------------------------------ ailes (deployees) = pattes avant
    ex, ey, ez = EPAULE
    tips_all = {}
    for s in (1, -1):
        a1, a2, a3 = 'aile1_' + cote(s), 'aile2_' + cote(s), 'aile3_' + cote(s)
        m.bone(a1, c, P(s, ex, ey, ez), [0, 0, 0])
        m.bone(a2, a1, P(s, 64, ey, ez), [0, 0, 0])
        m.bone(a3, a2, P(s, 128, ey, ez), [0, 0, 0])
        m.mirror_group('aile')
        # bras : humerus massif + epaule cornue
        box(m, a1, s, 14, ey - 5, ez - 5, 52, 10, 10, 'ecaille')
        box(m, a1, s, 20, ey - 6, ez - 6, 22, 12, 12, 'ecaille_clair')
        m.horn(a1, P(s, 24, ey + 6, ez - 2), [s * 0.3, 1, 0.5], 12, 4, 'corne', parts=3)
        m.horn(a1, P(s, 62, ey + 3, ez + 2), [s * 0.6, 0.4, 1], 14, 4, 'corne', parts=3)        # coude
        # avant-bras
        box(m, a2, s, 63, ey - 4, ez - 4, 66, 8, 8, 'ecaille')
        box(m, a2, s, 63, ey - 4.5, ez - 4.5, 18, 9, 9, 'ecaille_clair')
        # poignet = « main » sur laquelle il marche : gros pouce griffu + deux griffes
        box(m, a2, s, 122, ey - 6, ez - 6, 12, 12, 12, 'ecaille_clair')
        m.horn(a2, P(s, 128, ey - 2, ez - 6), [s * 0.2, -0.35, -1], 20, 5, 'griffe', bend=(0, -0.12, 0.05), parts=4)
        m.horn(a2, P(s, 132, ey - 4, ez - 3), [s * 0.8, -0.5, -0.6], 13, 3.6, 'griffe', bend=(0, -0.1, 0), parts=3)
        m.horn(a2, P(s, 124, ey - 4, ez - 3), [s * -0.2, -0.6, -0.8], 11, 3.4, 'griffe', bend=(0, -0.1, 0), parts=3)
        m.horn(a2, P(s, 128, ey + 5, ez + 2), [s * 0.3, 1, 0.8], 10, 3.4, 'corne', parts=2)
        # doigts de l'aile : un os par doigt (ils se replient en eventail l'un sur l'autre)
        tips = []
        for k, (d, L) in enumerate(DOIGTS):
            dk = 'doigt%d_%s' % (k, cote(s))
            m.bone(dk, a3, P(s, 128, ey, ez), [0, 0, 0])
            n = (d[0] ** 2 + d[2] ** 2) ** 0.5
            dd = [s * d[0] / n, 0, d[2] / n]
            _, end = m.segment(dk, P(s, 128, ey, ez), dd, L, 4.6 - k * 0.5, 4.6 - k * 0.5, 'ecaille')
            m.horn(dk, end, dd, 10, 3, 'griffe', parts=2)
            tips.append((s * end[0], end[2]))
        m.mirror_group(None)
        tips_all[s] = tips
    # membranes : un pan entre chaque paire de doigts (porte par le doigt de derriere), puis le grand pan du flanc
    tips = tips_all[1]
    wrist = (128, ez)
    matieres.VEINES[:] = [(128, ez, t[0], t[1], 0.5) for t in tips]
    for a, b in zip(tips, tips[1:]):
        mx, mz = (a[0] + b[0]) / 2, (a[1] + b[1]) / 2
        matieres.VEINES.append((128 + (mx - 128) * 0.35, ez + (mz - ez) * 0.35, mx * 0.92 + 128 * 0.08, mz * 0.92 + ez * 0.08, 0.2))
    matieres.VEINES.append((60, ez, 40, 36, 0.3))
    matieres.VEINES.append((100, ez, 70, 34, 0.3))
    flanc = [(14, ez - 3), (64, ez - 4.5), wrist, tips[3], (74, 36), (44, 40), (16, 34)]
    for s in (1, -1):
        for k in (1, 2, 3):
            pan = [wrist, tips[k - 1], scallop(tips[k - 1], tips[k], wrist, 0.22), tips[k]]
            membrane(m, s, pan, [('doigt%d_%s' % (k, cote(s)), 128, 260)], ey - 0.5 - k * 0.05, groupe='pan%d' % k)
        membrane(m, s, flanc, [('aile1_' + cote(s), 14, 64), ('aile2_' + cote(s), 64, 128), ('doigt3_' + cote(s), 128, 260)], ey - 0.5)



def pattes(m, c):
    # ------------------------------------------------------------------ pattes arriere (puissantes, digitigrades)
    for s in (1, -1):
        cu, ti, pi, do = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s), 'orteils_' + cote(s)
        m.bone(cu, c, P(s, 16, 84, 22), [26, 0, s * -4])
        m.bone(ti, cu, P(s, 17, 50, 22), [-62, 0, 0])
        m.bone(pi, ti, P(s, 17, 20, 22), [46, 0, s * 4])
        m.bone(do, pi, P(s, 17, 3, 22), [-10, 0, 0])
        m.mirror_group('patte')
        box(m, cu, s, 8, 52, 10, 17, 34, 24, 'ecaille_clair')
        box(m, cu, s, 9, 74, 8, 15, 14, 27, 'ecaille')
        m.horn(cu, P(s, 24, 70, 18), [s * 1, 0.2, 0.5], 9, 3.4, 'corne', parts=2)
        box(m, ti, s, 11, 20, 15, 12, 32, 13, 'ecaille_clair')
        box(m, ti, s, 12, 22, 25, 10, 26, 4, 'ecaille')
        m.horn(ti, P(s, 17, 48, 27), [0, 0.6, 1], 9, 3.6, 'corne', parts=2)                  # eperon du genou
        box(m, pi, s, 12.5, 2, 17, 9, 19, 9, 'ecaille')
        m.horn(pi, P(s, 17, 6, 25), [0, -0.3, 1], 8, 3.2, 'griffe', parts=2)                 # ergot
        # orteils et grandes griffes
        box(m, do, s, 10, 0, 6, 14, 5, 15, 'ecaille_clair')
        for k, dx in enumerate((-4.2, 0, 4.2)):
            box(m, do, s, 17 + dx - 1.8, 0.5, 2, 3.6, 4, 6, 'ecaille')
            m.horn(do, P(s, 17 + dx, 2.4, 2), [s * dx * 0.05, -0.3, -1], 11 - abs(dx) * 0.4, 3.2, 'griffe', bend=(0, -0.15, 0), parts=3)
        m.mirror_group(None)



def selle(m, c):
    m.bone('selle', c, [0, 100, -28])
    b = 'selle'
    m.cube(b, [-13, 101.5, -42], [26, 1, 30], 'tissu_selle')
    m.cube(b, [-9, 102.5, -38], [18, 3, 20], 'cuir_selle')
    m.cube(b, [-8, 105.5, -21], [16, 6, 3], 'cuir_selle')
    m.cube(b, [-7, 111.5, -21], [14, 1.5, 3.4], 'or_selle')
    m.cube(b, [-2, 105.5, -39], [4, 6, 3], 'or_selle')
    m.cube(b, [-3, 111.5, -40], [6, 2, 4], 'or_selle')
    for s in (1, -1):
        m.mirror_group('selle')
        box(m, b, s, 13, 86, -40, 0.6, 16, 26, 'tissu_selle')
        box(m, b, s, 17.2, 60, -30, 0.6, 42, 4, 'cuir_selle')
        box(m, b, s, 16.8, 78, -31, 1.4, 4, 6, 'or_selle')
        # etriers
        box(m, b, s, 14, 82, -27, 1, 18, 1, 'cuir_selle')
        box(m, b, s, 12.5, 80, -29, 4, 2, 5, 'or_selle')
        m.mirror_group(None)
    m.cube(b, [-12, 58, -30], [24, 1, 4], 'cuir_selle')


def build(selle_visible=True):
    matieres.palette('feu')
    matieres.BRAISE[0] = 0.0
    matieres.PLAQUES_LUMINEUSES[0] = True
    matieres.LUEUR_PLUMES[0] = 0.8
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    c = corps(m)
    # ------------------------------------------------------------------ cou (aussi long que le corps)
    prev, pz = c, -40
    cous = [('cou1', 36, 23, 20), ('cou2', 10, 20, 17.5), ('cou3', -4, 17.5, 15.5)]
    for k, (n, rx, w, hh) in enumerate(cous):
        m.bone(n, prev, [0, 88, pz], [rx, 0, 0])
        L = 26
        troncon(m, n, 88, pz + 1, pz - L - 1, w, hh, 0.86, 'ecaille_clair')
        m.cube(n, [-w / 2 + 2.5, 88 - hh / 2 - 1, pz - L + 1], [w - 5, 2.5, L - 1], 'ventre')
        m.cube(n, [-w / 2 + 2.5, 88 + hh / 2 - 1.2, pz - L + 1], [w - 5, 2, L - 1], 'ecaille')
        for j in range(3):
            z = pz - 6 - j * 8
            m.horn(n, [0, 88 + hh / 2 + 1, z], [0, 1, 0.6], 10 - k * 1.5 - j * 0.6, 4 - k * 0.4, 'corne', bend=(0, -0.05, 0.08), parts=3)
        for s in (1, -1):
            m.mirror_group('cou%d' % k)
            # petites epines laterales (collerette)
            for j in range(2):
                z = pz - 9 - j * 12
                m.horn(n, P(s, w / 2 - 1, 90, z), [s * 1, 0.25, 0.6], 6 - k, 2.4, 'corne', parts=2)
            m.mirror_group(None)
        prev, pz = n, pz - L

    # ------------------------------------------------------------------ tete
    m.bone('tete', 'cou3', [0, 88, pz], [-36, 0, 0])
    h = 'tete'
    z0 = pz  # -118
    m.cube(h, [-11, 79, z0 - 22], [22, 19, 24], 'ecaille_clair')          # crane
    m.cube(h, [-9, 97, z0 - 20], [18, 3, 18], 'ecaille')
    m.cube(h, [-8.5, 80, z0 - 34], [17, 12.5, 14], 'ecaille_clair')       # museau, qui s'affine vers l'avant
    m.cube(h, [-7.5, 80, z0 - 48], [15, 11, 15], 'ecaille_clair')
    m.cube(h, [-6, 91, z0 - 46], [12, 3, 24], 'ecaille', pivot=[0, 93, z0 - 22], rotation=[-4, 0, 0])
    m.cube(h, [-6.5, 80.5, z0 - 52], [13, 9.5, 5], 'ecaille')             # bout du museau
    m.cube(h, [-4, 86, z0 - 53], [8, 4, 1.5], 'ecaille_sombre')
    for s in (1, -1):
        m.mirror_group('visage')
        # arcade sourciliere lourde, oeil de braise enfonce
        box(m, h, s, 6, 94, z0 - 30, 7, 5, 14, 'ecaille', pivot=P(s, 9, 96, z0 - 23), rotation=[-8, s * 10, s * -6])
        box(m, h, s, 10.6, 88.5, z0 - 29, 0.8, 4, 7, 'ecaille_sombre')
        box(m, h, s, 10.9, 89.5, z0 - 28.5, 0.6, 2.2, 5.5, 'oeil')
        # narines qui fument
        box(m, h, s, 4, 88, z0 - 52.6, 2.4, 1.8, 1.2, 'magma')
        # cornes principales : balayees vers l'arriere, pointes qui remontent
        m.horn(h, P(s, 8, 96, z0 - 6), [s * 0.32, 0.38, 1], 60, 8.5, 'corne', bend=(s * 0.02, 0.09, -0.03), parts=8)
        # secondes cornes, plus basses et plus ecartees
        m.horn(h, P(s, 10, 90, z0 - 8), [s * 0.75, 0.0, 1], 32, 5.5, 'corne', bend=(s * -0.05, 0.05, 0.05), parts=5)
        # epines des joues (vers l'arriere)
        for j, (y, L) in enumerate(((84, 22), (80, 16))):
            m.horn(h, P(s, 10.5, y, z0 - 14 - j * 6), [s * 0.55, -0.2, 1], L, 3.6, 'corne', parts=3)
        # petites cornes au-dessus des yeux
        m.horn(h, P(s, 8, 97, z0 - 28), [s * 0.35, 0.8, 0.6], 9, 3, 'corne', parts=2)
        # dents du haut
        for j in range(8):
            z = z0 - 50 + j * 3.4
            L = 5.5 if j in (1, 2) else 3.6
            box(m, h, s, 6.2, 80 - L, z, 1.3, L, 1.3, 'dent')
        m.mirror_group(None)
    # corne du nez et crete
    m.horn(h, [0, 92, z0 - 42], [0, 1, 0.45], 9, 4.5, 'corne', bend=(0, -0.1, 0.1), parts=3)
    m.horn(h, [0, 93, z0 - 33], [0, 1, 0.6], 6, 3.5, 'corne', parts=2)
    for j, z in enumerate((-18, -12, -6)):
        m.horn(h, [0, 99, z0 + z], [0, 0.8, 1], 10 - j * 1.5, 3.6, 'corne', parts=2)
    # gorge brulante (visible gueule ouverte)
    m.cube(h, [-5, 80.5, z0 - 26], [10, 3, 8], 'magma')
    m.cube(h, [-6, 79.5, z0 - 48], [12, 1, 24], 'bouche')

    # machoire : lourde, menton garni d'epines
    m.bone('machoire', h, [0, 82, z0 - 14], [0, 0, 0])
    j = 'machoire'
    m.cube(j, [-8, 70, z0 - 50], [16, 9, 40], 'ecaille_clair')
    m.cube(j, [-6.5, 69, z0 - 48], [13, 2, 34], 'ventre')
    m.cube(j, [-6, 78.6, z0 - 49], [12, 0.6, 34], 'bouche')
    m.cube(j, [-3, 79.2, z0 - 44], [6, 1.2, 24], 'langue')
    for s in (1, -1):
        m.mirror_group('machoire')
        box(m, j, s, 6, 72, z0 - 22, 4, 12, 12, 'ecaille')
        for k in range(8):
            z = z0 - 48.5 + k * 3.4
            L = 4.5 if k in (1, 6) else 3
            box(m, j, s, 5.4, 79, z, 1.2, L, 1.2, 'dent')
        # barbe d'epines sous le menton
        for k in range(3):
            m.horn(j, P(s, 4, 70, z0 - 46 + k * 7), [s * 0.25, -1, 0.7], 9 - k, 2.8, 'corne', parts=2)
        m.mirror_group(None)
    m.horn(j, [0, 70, z0 - 49], [0, -1, 0.4], 10, 3.4, 'corne', parts=3)
    scale_bones(m, ('tete', 'machoire'), [0, 88, z0], 1.25)

    ailes(m, c)
    pattes(m, c)
    # ------------------------------------------------------------------ queue (longue, eventail de plumes au bout)
    prev, z0, y0 = c, 32, 86
    queues = [(30, 17, 15, 12), (28, 14, 12.5, 6), (27, 11.5, 10, -4), (25, 9, 8, -8), (24, 7, 6.5, -8)]
    for i, (L, w, hh, rx) in enumerate(queues):
        n = 'queue%d' % (i + 1)
        m.bone(n, prev, [0, y0, z0], [rx, 0, 0])
        troncon(m, n, y0, z0 - 1, z0 + L + 1, w, hh, 0.84, 'ecaille_clair')
        m.cube(n, [-w / 2 + 2, y0 - hh / 2 - 0.8, z0], [w - 4, 2, L * 0.9], 'ventre')
        m.cube(n, [-w / 2 + 2, y0 + hh / 2 - 1, z0], [w - 4, 1.5, L * 0.9], 'ecaille')
        for k in range(0, L - 4, 7):
            m.horn(n, [0, y0 + hh / 2 + 0.5, z0 + k + 3], [0, 1, 0.8], max(4, 10 - i * 1.6), max(2, 4.2 - i * 0.5), 'corne', parts=2)
        prev, z0 = n, z0 + L
    q4, q5 = 'queue4', 'queue5'
    # plumes le long des deux derniers segments, puis grand eventail
    for s in (1, -1):
        m.mirror_group('plumes_cote')
        for k, (bone, zz, L, yaw) in enumerate(((q4, 118, 26, 50), (q4, 128, 32, 44), (q5, 138, 38, 38), (q5, 148, 44, 30))):
            plume(m, bone, P(s, 3, y0 + 0.5, zz), s * yaw, 10, L, 10, roll=s * -30)
        m.mirror_group(None)
    for k, yaw in enumerate((-40, -27, -14, 0, 14, 27, 40)):
        L = 66 - abs(yaw) * 0.4
        plume(m, q5, [yaw * 0.05, y0 + 0.6 + (k % 2) * 0.5, z0 - 6], yaw, 12 - abs(yaw) * 0.15, L, 15, roll=yaw * 0.9)
    # plumes dressees au-dessus (crete de braise)
    for k, (zz, L, p) in enumerate(((140, 24, 50), (148, 30, 44), (156, 34, 36))):
        plume(m, q5 if zz > 140 else q4, [0, y0 + 3, zz], 0, p, L, 10, roll=90)
    if selle_visible:
        selle(m, c)
    return arrondir(m)


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
