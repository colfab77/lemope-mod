"""Le Dragon Squelette Royal : construction du modele (os + cubes).

Unites : pixels Minecraft (16 = un bloc). Sol a y = 0, la tete vers -Z.
On construit la bete « droite » (cou, queue, ailes tendus dans l'axe), puis
les rotations de repos de chaque os lui donnent sa pose.
"""
import math
import random
from geo import Model

R = random.Random(7)


def box(m, bone, s, x, y, z, sx, sy, sz, mat, **kw):
    """Cube place sur le cote s (+1 ou -1) : x est donne pour le cote +1."""
    ox = x if s > 0 else -(x + sx)
    return m.cube(bone, [ox, y, z], [sx, sy, sz], mat, **kw)


def P(s, x, y, z):
    return [s * x, y, z]


def build():
    m = Model('dragon_squelette_royal')
    m.bone('root', None, [0, 0, 0])
    m.bone('body', 'root', [0, 50, 0])

    # ------------------------------------------------------------------ corps
    # bassin
    m.cube('body', [-12, 42, 12], [24, 14, 20], 'bone_dark')
    m.cube('body', [-9, 38, 16], [18, 5, 12], 'bone')
    # colonne vertebrale (vertebres de dos)
    for i, z in enumerate(range(-42, 34, 6)):
        w = 7 if z < 10 else 6
        m.cube('body', [-w / 2, 61, z], [w, 7, 5], 'bone')
        m.cube('body', [-2, 59, z + 1], [4, 2, 3], 'bone_dark')
    # sternum (dessous de la cage)
    m.cube('body', [-5, 31, -42], [10, 3, 44], 'bone_dark')
    m.cube('body', [-3, 30, -44], [6, 3, 8], 'bone')
    # coeur d'ames : la lueur dans la cage thoracique
    m.cube('body', [-7, 40, -33], [14, 15, 24], 'soul_core')
    m.cube('body', [-3.5, 44, -26], [7, 7, 10], 'soul_bright')
    # cotes
    for s in (1, -1):
        m.mirror_group('cotes')
        for k, z in enumerate(range(-40, 12, 7)):
            sc = 1.0 if z < -5 else 0.85
            pts = [P(s, 3, 63, z), P(s, 12 * sc + 1, 61, z), P(s, 17 * sc + 1, 53, z), P(s, 18 * sc + 1, 43, z),
                   P(s, 14 * sc, 36, z), P(s, 5, 32.5, z)]
            if z > 4:
                pts = pts[:4]
            m.polyline('body', pts, 3.2, 3.2, 'bone')
        # chair pourrie accrochee aux dernieres cotes
        box(m, 'body', s, 17.6, 36, -8, 0, 24, 32, 'flesh_torn', faces=['east'])
        box(m, 'body', s, 13.5, 40, 6, 3, 14, 12, 'flesh')
        # hanches
        box(m, 'body', s, 10, 46, 8, 6, 12, 8, 'bone')
        m.mirror_group(None)

    # armure rituelle sur le dos (barde noire liseree d'or)
    for i, z in enumerate(range(-44, 22, 11)):
        m.cube('body', [-14, 66, z], [28, 3, 12], 'armor', rotation=[-6, 0, 0], pivot=[0, 67, z + 6])
        m.cube('body', [-4, 69, z + 2], [8, 2, 8], 'gold')
        for s in (1, -1):
            m.mirror_group('barde%d' % i)
            box(m, 'body', s, 13.5, 55, z, 1.5, 12, 12, 'armor', rotation=[-6, 0, s * 8], pivot=P(s, 14, 67, z + 6))
            m.mirror_group(None)
    # piques dorsales qui sortent entre les plaques
    for i, z in enumerate(range(-38, 30, 11)):
        L = 15 - abs(z + 10) * 0.12
        m.horn('body', [0, 69, z], [0, 1, 0.55], L, 4.2, 'horn', bend=(0, -0.05, 0.25), parts=3)
    # etendards dechires de part et d'autre du poitrail
    for s in (1, -1):
        m.mirror_group('etendard')
        box(m, 'body', s, 15.8, 22, -40, 0, 34, 22, 'banner', faces=['east'])
        box(m, 'body', s, 15, 55, -41, 2, 2, 24, 'gold')
        # cranes trophees pendus a la barde
        for j, z in enumerate((-12, 2)):
            box(m, 'body', s, 15.6, 47, z, 4, 4, 4, 'skull')
            box(m, 'body', s, 16.6, 51, z + 1.5, 1, 4, 1, 'iron')
        m.mirror_group(None)

    # ------------------------------------------------------------------ cou
    necks = [('neck1', 'body', -42, -60, 30), ('neck2', 'neck1', -60, -77, 14), ('neck3', 'neck2', -77, -93, -10)]
    for name, parent, z0, z1, rx in necks:
        m.bone(name, parent, [0, 60, z0], [rx, 0, 0])
        L = z0 - z1
        n = 3
        for j in range(n):
            z = z0 - (j + 1) * L / n
            w = 11 - j * 0.4 - (0 if name == 'neck1' else 1.2 if name == 'neck2' else 2)
            m.cube(name, [-w / 2, 55.5, z + 0.6], [w, 9, L / n - 1.2], 'bone')
            m.cube(name, [-w / 2 - 0.5, 57.5, z + L / n - 1.6], [w + 1, 5, 1.6], 'bone_dark')
            m.horn(name, [0, 64, z + 2], [0, 1, 0.5], 7 - j, 2.6, 'horn', parts=2)
        m.cube(name, [-4, 50, z1], [8, 6, L], 'flesh')
        m.cube(name, [-5.5, 52, z1 + 1], [11, 8, L - 2], 'flesh_torn')
        m.cube(name, [-4.5, 44, z1 + 2], [9, 9, 0], 'flesh_torn', faces=['north'])
        m.cube(name, [-4.5, 46, z1 + L - 4], [9, 7, 0], 'flesh_torn', faces=['north'])

    # ------------------------------------------------------------------ tete
    m.bone('head', 'neck3', [0, 60, -93], [-34, 0, 0])
    h = 'head'
    m.cube(h, [-9, 56, -108], [18, 14, 16], 'bone')            # crane
    m.cube(h, [-8, 57, -95], [16, 12, 3], 'bone_dark')         # nuque
    m.cube(h, [-6, 56, -131], [12, 8, 24], 'bone')             # museau
    m.cube(h, [-3.5, 64, -129], [7, 2.5, 22], 'bone_dark')     # arete du nez
    m.cube(h, [-5, 55, -134], [10, 7, 4], 'bone')              # bout du museau
    m.cube(h, [-4, 60, -134.4], [3, 2, 1], 'socket')           # narines
    m.cube(h, [1, 60, -134.4], [3, 2, 1], 'socket')
    m.cube(h, [-2, 61, -110], [4, 3, 12], 'socket')            # creux du front
    for s in (1, -1):
        m.mirror_group('tete')
        box(m, h, s, 4, 66, -110, 7, 4, 12, 'bone_dark')        # arcade sourciliere
        box(m, h, s, 3.5, 61, -109.2, 6, 5, 2, 'socket')        # orbite
        box(m, h, s, 4.5, 62, -109.7, 4, 3, 1, 'eye')           # oeil d'ame
        box(m, h, s, 8.6, 58, -106, 1, 6, 10, 'socket')         # trou temporal
        # dents du haut
        for k, z in enumerate(range(-131, -107, 3)):
            ln = 3 if k else 6
            box(m, h, s, 4.7, 56 - ln, z, 1.2, ln, 1.2, 'teeth')
        # grandes cornes de la couronne, balayees vers l'arriere
        m.horn(h, P(s, 7, 67, -100), [s * 0.4, 0.55, 1], 44, 7, 'horn', bend=(s * 0.06, -0.3, 0.02), parts=6)
        m.horn(h, P(s, 9, 61, -98), [s * 0.8, 0.05, 1], 18, 3.6, 'horn', bend=(s * 0.0, 0.08, 0.1), parts=3)
        m.horn(h, P(s, 6, 57, -97), [s * 0.5, -0.4, 1], 12, 2.8, 'horn', parts=3)
        # petites cornes sur le museau
        for k, z in enumerate((-124, -118)):
            m.horn(h, P(s, 3, 64, z), [s * 0.3, 1, 0.6], 4 + k, 1.8, 'horn', parts=2)
        m.mirror_group(None)
    # couronne rituelle d'or
    m.cube(h, [-9.6, 68, -107.6], [19.2, 3, 15], 'gold')
    m.cube(h, [-1.6, 68.5, -108.2], [3.2, 3.2, 1], 'gem')
    for k, (x, z) in enumerate(((0, -106), (-5, -106), (5, -106), (-9, -102), (9, -102), (-9, -96), (9, -96))):
        L = 9 if k == 0 else 7 if k < 3 else 5
        m.segment(h, [x, 70.5, z], [x * 0.05, 1, 0.25], L, 2.2, 2.2, 'gold')
    m.cube(h, [-1, 78.5, -104.5], [2, 2, 2], 'gem')
    # gorge : lueur d'ame
    m.cube(h, [-4, 55, -104], [8, 3, 6], 'soul_bright')

    # machoire
    m.bone('jaw', h, [0, 57, -100], [-14, 0, 0])
    for s in (1, -1):
        m.mirror_group('machoire')
        box(m, 'jaw', s, 3.5, 51, -129, 3, 5, 30, 'bone')
        for k, z in enumerate(range(-127, -106, 3)):
            ln = 2.5 if k else 5
            box(m, 'jaw', s, 4.3, 56, z, 1.2, ln, 1.2, 'teeth')
        box(m, 'jaw', s, 5.5, 52, -108, 2, 7, 8, 'bone_dark')
        m.mirror_group(None)
    m.cube('jaw', [-6.5, 50, -132], [13, 5, 5], 'bone')
    m.cube('jaw', [-2.5, 52, -124], [5, 1, 22], 'flesh')
    m.cube('jaw', [-6, 40, -120], [12, 10, 0], 'flesh_torn', faces=['north'])
    m.cube('jaw', [-6, 46, -104], [12, 6, 0], 'flesh_torn', faces=['north'])

    scale_bones(m, ('head', 'jaw'), [0, 60, -93], 1.3)

    # ------------------------------------------------------------------ ailes
    for s in (1, -1):
        side = 'l' if s > 0 else 'r'
        w1, w2, w3 = 'wing1_' + side, 'wing2_' + side, 'wing3_' + side
        m.bone(w1, 'body', P(s, 12, 62, -30), [0, s * -8, s * 28])
        m.bone(w2, w1, P(s, 52, 62, -30), [0, s * 18, s * -18])
        m.bone(w3, w2, P(s, 102, 62, -30), [0, s * -14, s * 6])
        m.mirror_group('aile')
        # humerus + epauliere
        box(m, w1, s, 12, 59, -33, 40, 6, 6, 'bone')
        box(m, w1, s, 47, 57.5, -34.5, 8, 9, 9, 'bone_dark')
        box(m, w1, s, 8, 63, -39, 16, 6, 16, 'armor')
        box(m, w1, s, 10, 69, -37, 12, 2, 12, 'gold')
        m.horn(w1, P(s, 16, 70, -31), [s * 0.4, 1, 0.3], 12, 3.6, 'horn', bend=(s * 0.1, 0, 0.15), parts=3)
        m.horn(w1, P(s, 21, 69, -33), [s * 0.8, 0.6, 0.2], 8, 3, 'horn', parts=2)
        # avant-bras + poignet + griffe-pouce
        box(m, w2, s, 52, 59.5, -32.5, 50, 5, 5, 'bone')
        box(m, w2, s, 99, 58.5, -33.5, 7, 7, 7, 'bone_dark')
        m.horn(w2, P(s, 104, 62, -34), [s * 0.4, 0.3, -1], 12, 3, 'claw', bend=(0, -0.25, 0.1), parts=3)
        # doigts
        fingers = [([1, 0, -0.08], 92), ([0.85, 0, 0.45], 98), ([0.5, 0, 0.9], 88), ([0.12, 0, 1], 70)]
        tips = []
        for k, (d, L) in enumerate(fingers):
            dd = [s * d[0], d[1], d[2]]
            _, end = m.segment(w3, P(s, 102, 62, -30), dd, L, 3.4 - k * 0.3, 3.4 - k * 0.3, 'bone')
            m.horn(w3, end, dd, 7, 2.6, 'claw', parts=2)
            tips.append((s * end[0], end[2]))
        m.mirror_group(None)
        # membrane : bandes de 2 px, chacune decoupee selon le contour de l'aile
        wrist = (102, -30)
        poly = [(12, -29), wrist, tips[0]]
        for a, b in zip(tips, tips[1:]):
            mx_, mz_ = (a[0] + b[0]) / 2, (a[1] + b[1]) / 2
            cx, cz = (wrist[0] + mx_) / 2 + (mx_ - wrist[0]) * 0.45, (wrist[1] + mz_) / 2 + (mz_ - wrist[1]) * 0.45
            poly += [(cx, cz), b]
        poly += [(60, 30), (34, 26), (16, 20)]
        strips(m, s, poly, [(w1, 12, 52), (w2, 52, 102), (w3, 102, 200)], side)

    # ------------------------------------------------------------------ pattes avant
    for s in (1, -1):
        side = 'l' if s > 0 else 'r'
        a1, a2, a3 = 'arm1_' + side, 'arm2_' + side, 'hand_' + side
        m.bone(a1, 'body', P(s, 13, 46, -30), [12, 0, s * -4])
        m.bone(a2, a1, P(s, 14, 26, -30), [-26, 0, s * 4])
        m.bone(a3, a2, P(s, 14, 6, -30), [14, 0, 0])
        m.mirror_group('patte_av')
        box(m, a1, s, 9, 26, -34.5, 10, 22, 9, 'bone_dark')
        box(m, a1, s, 8.5, 30, -35, 11, 14, 10, 'flesh_torn')
        box(m, a1, s, 8, 40, -36, 12, 9, 12, 'armor')
        box(m, a1, s, 7.5, 47, -36.5, 13, 2, 13, 'gold')
        box(m, a1, s, 10.5, 22.5, -33.5, 7, 7, 7, 'bone')
        box(m, a2, s, 11, 6, -32.5, 6, 21, 6, 'bone')
        box(m, a2, s, 10.5, 12, -33, 7, 9, 7, 'armor')
        box(m, a2, s, 10, 20, -33.5, 8, 1.5, 8, 'gold')
        box(m, a3, s, 10, 0, -38, 9, 5, 12, 'bone_dark')
        for k, dx in enumerate((-3, 0, 3)):
            m.horn(a3, P(s, 14.5 + dx, 2.5, -38), [s * dx * 0.08, -0.25, -1], 9, 2.4, 'claw', parts=3)
        m.horn(a3, P(s, 14.5, 2.5, -27), [0, -0.3, 1], 6, 2.2, 'claw', parts=2)
        m.mirror_group(None)

    # ------------------------------------------------------------------ pattes arriere
    for s in (1, -1):
        side = 'l' if s > 0 else 'r'
        l1, l2, l3 = 'leg1_' + side, 'leg2_' + side, 'foot_' + side
        m.bone(l1, 'body', P(s, 15, 48, 22), [26, 0, s * -3])
        m.bone(l2, l1, P(s, 15, 28, 22), [-58, 0, 0])
        m.bone(l3, l2, P(s, 15, 10, 22), [34, 0, s * 3])
        m.mirror_group('patte_ar')
        box(m, l1, s, 8, 27, 15, 14, 24, 14, 'bone_dark')
        box(m, l1, s, 7.5, 31, 14.5, 15, 19, 15, 'flesh_torn')
        box(m, l1, s, 12, 24, 19, 6, 6, 6, 'bone')
        box(m, l2, s, 11.5, 9, 19, 7, 20, 6, 'bone')
        box(m, l2, s, 12.5, 25, 23.5, 5, 6, 4, 'horn')
        box(m, l3, s, 12, 0, 19.5, 6, 11, 5, 'bone')
        box(m, l3, s, 10, 0, 12, 10, 4, 10, 'bone_dark')
        for k, dx in enumerate((-3, 0, 3)):
            m.horn(l3, P(s, 15 + dx, 2, 12), [s * dx * 0.08, -0.25, -1], 9, 2.4, 'claw', parts=3)
        m.horn(l3, P(s, 15, 2, 23), [0, -0.2, 1], 6, 2.2, 'claw', parts=2)
        m.mirror_group(None)

    # ------------------------------------------------------------------ queue
    tails = [('tail1', 'body', 32, 64, 14, 0), ('tail2', 'tail1', 64, 94, 10, 12), ('tail3', 'tail2', 94, 122, -6, 16),
             ('tail4', 'tail3', 122, 148, -12, 12)]
    for t, (name, parent, z0, z1, rx, ry) in enumerate(tails):
        m.bone(name, parent, [0, 54, z0], [rx, ry, 0])
        L = z1 - z0
        n = 4
        sz = 10 - t * 1.9
        for j in range(n):
            z = z0 + j * L / n
            k = sz - j * 0.35
            m.cube(name, [-k / 2, 54 - k / 2, z + 0.5], [k, k, L / n - 1], 'bone')
            m.cube(name, [-k / 2 - 1.5, 54 - 1, z + 2], [k + 3, 2, 2], 'bone_dark')
            m.horn(name, [0, 54 + k / 2, z + 1], [0, 1, 0.8], 7 - t * 1.2, 2.6 - t * 0.3, 'horn', parts=2)
        if t < 2:
            m.cube(name, [-sz / 2 - 0.5, 49, z0 + 2], [sz + 1, 5, L * 0.6], 'flesh_torn')
    # lame au bout de la queue : massue d'os et de cornes
    m.cube('tail4', [-3, 51, 146], [6, 6, 8], 'bone_dark')
    m.cube('tail4', [-3.5, 50.5, 144], [7, 7, 2], 'gold')
    m.horn('tail4', [0, 54, 152], [0, 0, 1], 22, 5, 'horn', parts=4)
    for s in (1, -1):
        m.mirror_group('massue')
        m.horn('tail4', P(s, 3, 54, 150), [s * 1, 0.1, 0.6], 14, 3.6, 'horn', bend=(0, 0, 0.2), parts=3)
        m.horn('tail4', P(s, 1, 56, 148), [s * 0.4, 1, 0.3], 9, 3, 'horn', parts=3)
        m.mirror_group(None)
    return m


def scale_bones(m, names, center, k):
    """Agrandit des os entiers (cubes, pivots) autour d'un point."""
    def sp(p):
        return [center[i] + (p[i] - center[i]) * k for i in range(3)]
    for n in names:
        b = m.by_name[n]
        if n != names[0]:
            b.pivot = sp(b.pivot)
        for c in b.cubes:
            c.origin = sp(c.origin)
            c.size = [x * k for x in c.size]
            if c.pivot:
                c.pivot = sp(c.pivot)


def inside(poly, x, z):
    c = False
    n = len(poly)
    for i in range(n):
        x1, z1 = poly[i]
        x2, z2 = poly[(i + 1) % n]
        if (z1 > z) != (z2 > z):
            xi = x1 + (z - z1) * (x2 - x1) / (z2 - z1)
            if x < xi:
                c = not c
    return c


def strips(m, s, poly, ranges, side, step=2.0):
    """Membrane faite de bandes de 2 px de large ; chaque bande couvre la partie
    de l'aile qui est a l'interieur du contour. Ca marche quel que soit le sens
    dans lequel GeckoLib pose la texture, et ca donne un bord en dents de scie."""
    for bone, x0, x1 in ranges:
        m.mirror_group('membrane_' + bone[:-2])
        x = x0
        while x < x1 - 0.01:
            xc = x + step / 2
            zs = [z / 2 for z in range(-120, 140)]
            ins = [z for z in zs if inside(poly, xc, z)]
            if ins:
                # on decoupe en morceaux continus
                runs = []
                start = prev = ins[0]
                for z in ins[1:]:
                    if z - prev > 0.6:
                        runs.append((start, prev))
                        start = z
                    prev = z
                runs.append((start, prev))
                for a, b in runs:
                    if xc > 24:
                        b -= R.random() * 6
                    if b - a < 1:
                        continue
                    box(m, bone, s, x, 62, a, step, 0, b - a + 0.5, 'membrane', faces=['up'])
            x += step
        m.mirror_group(None)


if __name__ == '__main__':
    mod = build()
    n = sum(len(b.cubes) for b in mod.bones)
    print(len(mod.bones), 'os', n, 'cubes')
