"""L'Hydre du Marais : boss du peuple des lezards.

Cinq cous, corps de saurien colossal, ruines d'un autel et mousse prises dans son dos, gorges pleines
d'acide qui luit.  La tete du milieu (la reine) porte cornes, crete et collier d'or ; les deux voisines ont
une crete membraneuse, les deux exterieures une gueule de caiman a piques.
Os : root, corps, cou{1..5}_{1..4}, tete{n}, machoire{n}, epaule/avpatte/main, cuisse/tibia/pied, queue1..6.
Le cou 3 est celui du milieu.  Unites : pixels, sol a y = 0, avant vers -Z.
"""
import math
import chemins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import lame
from homme_lezard import cote, eventail, poser_au_sol, biseau

#   base, point de controle 1, point de controle 2, bout, (tangage, lacet, roulis) de la tete, genre, taille, ouverture
COUS = {
    1: ((-13, 35, -24), (-36, 38, -34), (-50, 58, -26), (-47, 57, -50), (-14, -24, 6), 'caiman', 0.92, 20),
    2: ((-8, 41, -27), (-20, 60, -40), (-34, 92, -22), (-25, 86, -48), (-6, -12, 5), 'crete', 1.0, 30),
    3: ((0, 44, -26), (-9, 72, -48), (10, 124, -16), (3, 109, -50), (-4, 0, 0), 'reine', 1.3, 26),
    4: ((8, 41, -27), (24, 58, -40), (38, 82, -30), (29, 73, -58), (-16, 14, -6), 'crete', 1.0, 14),
    5: ((13, 35, -24), (34, 34, -34), (52, 44, -34), (50, 36, -60), (4, 20, -4), 'caiman', 0.92, 32),
}


def bez(p, t):
    a, b, c, d = (1 - t) ** 3, 3 * t * (1 - t) ** 2, 3 * t * t * (1 - t), t ** 3
    return [a * p[0][i] + b * p[1][i] + c * p[2][i] + d * p[3][i] for i in range(3)]


def norme(v):
    n = math.sqrt(sum(x * x for x in v)) or 1
    return [x / n for x in v]


def cou(m, n):
    pts = COUS[n][:4]
    k = COUS[n][6]
    N, parent = 12, 'corps'
    P_ = [bez(pts, i / N) for i in range(N + 1)]
    for i in range(N):
        if i % 3 == 0:
            os_ = 'cou%d_%d' % (n, i // 3 + 1)
            m.bone(os_, parent, P_[i])
            parent = os_
        p, q = P_[i], P_[i + 1]
        d = [q[j] - p[j] for j in range(3)]
        L = math.sqrt(sum(x * x for x in d))
        t = norme(d)
        r = (13.0 - 5.0 * (i / N) ** 0.7) * k
        # cote ventral : perpendiculaire au cou, vers l'avant et le bas
        g = [0, -0.7, -1]
        dot = sum(g[j] * t[j] for j in range(3))
        v = norme([g[j] - dot * t[j] for j in range(3)])
        st = [p[j] - t[j] * 0.6 for j in range(3)]
        m.segment(os_, st, d, L + 1.6, r, r, 'l_ecaille')
        m.segment(os_, [st[j] + v[j] * r * 0.42 for j in range(3)], d, L + 1.8, r * 0.66, r * 0.34, 'l_ventre')
        # epines dorsales couchees vers l'arriere
        b = [p[j] - v[j] * r * 0.45 for j in range(3)]
        m.horn(os_, b, [-v[j] * 1.0 - t[j] * 0.7 for j in range(3)], r * 0.62, r * 0.34, 'l_plaque', parts=2)
        if n == 3 and i in (3, 7):
            m.segment(os_, p, d, 3.4, r + 1.6, r + 1.6, 'l_or')
        if n in (1, 4) and i == 5:
            m.segment(os_, p, d, 2.4, r + 1.4, r + 1.4, 'l_orp')
    return parent, P_[-1]


def tete(m, n):
    parent, p = cou(m, n)
    rot, genre, k, ouv = COUS[n][4:]
    h, j = 'tete%d' % n, 'machoire%d' % n
    m.bone(h, parent, p, rot)
    X, Y, Z = p

    def c(o, x, y, z, sx, sy, sz, mat, **kw):
        if 'rotation' in kw:
            q = kw.pop('pv')
            kw['pivot'] = [X + q[0] * k, Y + q[1] * k, Z + q[2] * k]
        m.cube(o, [X + x * k, Y + y * k, Z + z * k], [sx * k, sy * k, sz * k], mat, **kw)

    def corne(o, x, y, z, d, L, b, mat, **kw):
        m.horn(o, [X + x * k, Y + y * k, Z + z * k], d, L * k, b * k, mat, **kw)

    long_ = 15.0 if genre == 'caiman' else 12.0
    c(h, -5.0, -2.6, -8.0, 10.0, 7.2, 10.0, 'l_ecaille')
    c(h, -3.6, 4.2, -7.0, 7.2, 1.4, 8.0, 'l_plaque')
    for i in range(3):
        w = 4.3 - i * (0.55 if genre == 'caiman' else 0.8)
        z = -8.0 - long_ * (i + 1) / 3
        ht = 5.2 - i * 0.8
        c(h, -w, -1.8, z, 2 * w, ht, long_ / 3 + 0.6, 'l_ecaille')
        c(h, -w * 0.5, ht - 2.1, z + 0.3, w, 1.1, long_ / 3 - 0.8, 'l_plaque')
        for s in (1, -1):
            for q in range(2):
                corne(h, s * (w - 0.5), -1.4, z + 1.0 + q * long_ / 6, [s * 0.15, -1, 0], 3.2 if (i + q) % 2 == 0 else 2.0, 1.1, 'l_dent', parts=2)
    bout = -8.0 - long_
    c(h, -3.0, -2.0, bout + 0.6, 6.0, 0.5, long_ + 4, 'l_gueule')
    corne(h, 0, 2.2, bout + 2.0, [0, 1, -0.3], 3.6, 2.0, 'l_corne', bend=(0, 0, 0.3), parts=3)
    for s in (1, -1):
        c(h, s * 1.4 - 0.5, 1.0, bout - 0.2, 1.0, 1.0, 0.5, 'l_noir')
        c(h, s * 4.3 - 1.0, 1.4, -8.4, 2.0, 1.9, 3.6, 'l_oeil', pv=(s * 4, 2, -7), rotation=[0, s * -14, s * 12])
        c(h, s * 3.7 - 2.2, 3.2, -9.8, 4.4, 1.5, 7.4, 'l_plaque', pv=(s * 4, 3.6, -7), rotation=[9, s * -14, s * 14])
        for i in range(3):                                                                     # joues a piques
            corne(h, s * 4.6, -1.4 + i * 1.9, 0.0, [s * 0.9, -0.2 + i * 0.35, 1], 6.0, 2.0, 'l_plaque', parts=3)
    m.bone(j, h, [X, Y - 1.8 * k, Z - 3.0 * k], [-ouv, 0, 0])
    c(j, -4.5, -5.0, -8.0, 9.0, 3.2, 8.0, 'l_ecaille')
    c(j, -3.7, -4.8, -8.0 - long_ * 0.5, 7.4, 2.8, long_ * 0.55, 'l_ecaille')
    c(j, -2.9, -4.6, bout + 0.6, 5.8, 2.5, long_ * 0.5, 'l_ecaille')
    c(j, -2.6, -5.5, bout + 1.4, 5.2, 1.2, long_ + 4, 'l_ventre')
    c(j, -3.2, -2.3, bout + 1.6, 6.4, 0.6, long_ + 4, 'l_gueule')
    c(j, -2.0, -2.0, -7.4, 4.0, 1.6, 5.0, 'l_poche')                                             # acide au fond de la gorge
    c(j, -1.0, -1.6, bout + 2.4, 2.0, 0.7, long_, 'l_langue')
    for s in (1, -1):
        corne(j, s * 2.3, -2.4, bout + 1.2, [s * 0.15, 1, 0], 4.6, 1.3, 'l_dent', parts=3)
        for i in range(4):
            corne(j, s * (2.7 + i * 0.3), -2.4, bout + 3.4 + i * 2.4, [s * 0.12, 1, 0], 2.0, 0.9, 'l_dent', parts=1)
        corne(j, s * 2.0, -5.0, bout + 3.0, [s * 0.3, -1, 0.5], 3.0, 1.4, 'l_corne', parts=2)
    if genre == 'reine':
        for s in (1, -1):
            corne(h, s * 3.4, 4.4, -1.0, [s * 0.5, 0.45, 1], 20.0, 3.6, 'l_corne', bend=(s * -0.02, 0.24, -0.12), parts=6)
            corne(h, s * 4.8, 1.6, 0.6, [s * 0.9, 0.0, 0.8], 11.0, 2.6, 'l_corne', bend=(s * -0.1, 0.24, 0), parts=4)
            corne(h, s * 2.2, 5.0, -5.0, [s * 0.35, 1, 0.4], 6.0, 2.0, 'l_corne', bend=(0, 0, 0.2), parts=3)
        c(h, -4.0, 4.6, -8.4, 8.0, 1.6, 4.0, 'l_or')
        c(h, -1.4, 5.0, -9.4, 2.8, 2.8, 1.6, 'l_lueur', pv=(0, 6.4, -8.6), rotation=[0, 0, 45])
        eventail(m, h, [X, Y + 4.0 * k, Z + 1.0 * k], 11, -72, 72, 3.0, 5.0, 24.0, ['l_voile'], tilt=30, bombe=0.3)
    elif genre == 'crete':
        eventail(m, h, [X, Y + 1.0 * k, Z + 1.0 * k], 9, -100, 100, 4.0, 5.6, 13.0, ['l_voile'], tilt=38, bombe=0.25)
        for s in (1, -1):
            corne(h, s * 2.6, 4.6, -2.0, [s * 0.3, 0.6, 1], 9.0, 2.0, 'l_corne', bend=(0, 0.1, 0), parts=4)
    else:
        for s in (1, -1):
            for i in range(4):
                corne(h, s * 2.6, 5.0, -6.0 + i * 2.2, [s * 0.5, 1, 0.5], 4.6, 2.0, 'l_corne', parts=2)


def patte(m, s, x, y, z, k, avant):
    noms = ('epaule_', 'avpatte_', 'main_') if avant else ('cuisse_', 'tibia_', 'pied_')
    a, b, c = (n + cote(s) for n in noms)
    m.mirror_group(noms[0])
    dz = 5 if avant else -8
    m.bone(a, 'corps', P(s, x, y, z))
    m.segment(a, P(s, x - 3, y + 6, z), [s * 0.5, -1, dz / 20], 19 * k, 15 * k, 17 * k, 'l_ecaille')
    m.segment(a, P(s, x + 4, y + 8, z), [s * 0.5, -1, dz / 20], 13 * k, 9 * k, 12 * k, 'l_glyphe')
    gx, gy, gz = x + 7, y - 9, z + dz
    m.bone(b, a, P(s, gx, gy, gz))
    m.segment(b, P(s, gx, gy + 3, gz), [s * 0.08, -1, -dz / 16], gy - 1, 10.5 * k, 11 * k, 'l_ecaille')
    for i in range(3):
        m.horn(b, P(s, gx + 4 * k, gy + 1 - i * 4, gz + 2), [s * 0.8, 0.5, 0.7], 6 * k, 3 * k, 'l_plaque', parts=2)
    m.segment(b, P(s, gx, gy * 0.42, gz - dz * 0.4), [0, -1, 0], 3.4, 12.6 * k, 12.6 * k, 'l_orp' if avant else 'l_corde')
    fx, fz = gx + 1, gz - dz * 0.8
    m.bone(c, b, P(s, fx, 4, fz))
    box(m, c, s, fx - 6.5 * k, 0, fz - 7 * k, 13 * k, 5.4, 15 * k, 'l_ecaille')
    for i in range(4):
        t = (i - 1.5) * 0.36
        _, fin = m.segment(c, P(s, fx + (i - 1.5) * 3.6 * k, 2.3, fz - 5 * k), [s * t, 0, -1], 9 * k, 3.6 * k, 4.2 * k, 'l_ecaille')
        m.horn(c, fin, [s * t, -0.18, -1], 6.0 * k, 3.0 * k, 'l_griffe', bend=(0, -0.12, 0), parts=3)
    m.mirror_group(None)


def corps(m):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 28, 0])
    c = 'corps'
    m.cube(c, [-17, 15, -28], [34, 28, 24], 'l_ecaille')                                     # poitrail
    m.cube(c, [-19, 13, -8], [38, 29, 26], 'l_ecaille')                                      # ventre
    m.cube(c, [-15, 15, 16], [30, 24, 18], 'l_ecaille')                                      # croupe
    m.cube(c, [-13, 37, -26], [26, 9, 20], 'l_ecaille')                                      # bosse des cous
    m.cube(c, [-13, 11.5, -29], [26, 6, 60], 'l_ventre')
    m.cube(c, [-12, 16, -30.5], [24, 22, 4], 'l_ventre')
    for s in (1, -1):
        m.mirror_group('flanc')
        for i in range(5):                                                                   # plaques des flancs
            box(m, c, s, 17.6 - (i == 4) * 3, 24 + (i % 2) * 5, -20 + i * 10, 3, 11, 9.4, 'l_glyphe', pivot=P(s, 18, 30, -15 + i * 10), rotation=[0, 0, s * -9])
        for i in range(5):                                                                   # grandes lames dorsales
            H = (10, 13, 14, 12, 9)[i]
            lame(m, c, P(s, 11.5 - abs(i - 2) * 0.6, 40 - (i == 4) * 3, -9 + i * 9.5), 3.0, H, 9.0, 'l_plaque', rot=(20, 0, s * -20))
            lame(m, c, P(s, 11.5 - abs(i - 2) * 0.6, 40 - (i == 4) * 3, -6.6 + i * 9.5), 2.6, H + 4, 4.0, 'l_plaque', rot=(20, 0, s * -20))
        for i in range(4):                                                                   # poches d'acide
            box(m, c, s, 18.4 - (i == 3) * 3, 18 + (i % 2) * 3, -13 + i * 9, 2, 4, 4, 'l_poche', pivot=P(s, 19, 20, -11 + i * 9), rotation=[45, 0, 0])
        m.mirror_group(None)
    # ruines d'un autel sur le dos
    m.cube(c, [-9, 40, -5], [18, 6, 20], 'l_pierre')
    m.cube(c, [-7, 46, -2], [14, 6, 14], 'l_pierre')
    m.cube(c, [-6, 52, 1], [4, 17, 4], 'l_pierre', pivot=[-4, 52, 3], rotation=[0, 12, 4])
    m.cube(c, [2, 52, 1], [4, 9, 4], 'l_pierre', pivot=[4, 52, 3], rotation=[0, -8, -6])
    m.cube(c, [-7.4, 68, 0], [7.4, 3, 6], 'l_or', pivot=[-4, 52, 3], rotation=[0, 12, 4])
    m.cube(c, [-2.5, 53, 6], [5, 5, 5], 'l_lueur', pivot=[0, 55.5, 8.5], rotation=[45, 45, 0])
    for x, z, w, L in ((-9.2, 15.1, 18.4, 9),):
        m.cube(c, [x, 40 - L + 3, z], [w, L, 0.6], 'l_mousse')
    for i in range(6):                                                                        # lianes de mousse sur les flancs
        s = 1 if i % 2 else -1
        box(m, c, s, 19.2, 27 - i, -5 + (i // 2) * 9 + (i % 2) * 3, 0.6, 14, 4, 'l_mousse')


def queue(m):
    y, z, parent = 28.0, 31.0, 'corps'
    angles = (14, 7, -4, -10, -12, -10)
    larg = [23, 19, 15, 11.5, 8.5, 6, 4]
    for i in range(6):
        n = 'queue%d' % (i + 1)
        m.bone(n, parent, [0, y, z], [angles[i], (0, 6, 9, 11, 12, 12)[i], 0])
        for j in range(2):
            w = larg[i] + (larg[i + 1] - larg[i]) * j / 2
            m.cube(n, [-w / 2, y - w * 0.46, z - 1 + j * 7.5], [w, w * 0.92, 8.8], 'l_ecaille')
            m.cube(n, [-w * 0.34, y - w * 0.5, z - 1 + j * 7.5], [w * 0.68, w * 0.2, 8.8], 'l_ventre')
            for s in (1, -1):
                lame(m, n, [s * w * 0.24, y + w * 0.4, z + 3 + j * 7.5], 1.8, 10 - i * 1.0, 4.4, 'l_plaque', rot=(38, 0, s * -18))
        z += 15
        parent = n
    m.bone('dard', parent, [0, y, z])
    m.cube('dard', [-4.5, y - 4, z - 2], [9, 8, 9], 'l_plaque')
    for s in (1, -1):                                                                         # masse a pointes
        for dy, dz in ((0.2, 0.5), (0.5, 1.1)):
            m.horn('dard', [s * 3.6, y + dy, z + 1 + dz * 4], [s, 0.35, dz], 12, 4, 'l_corne', bend=(0, 0.08, 0.1), parts=4)
    m.horn('dard', [0, y + 3, z + 2], [0, 1, 0.8], 12, 4, 'l_corne', bend=(0, 0, 0.12), parts=4)
    m.horn('dard', [0, y, z + 6], [0, 0.1, 1], 13, 4.4, 'l_corne', parts=4)


def build():
    m = Model('hydre_du_marais')
    corps(m)
    for s in (1, -1):
        patte(m, s, 15, 24, -18, 1.0, True)
        patte(m, s, 14, 25, 24, 1.12, False)
    queue(m)
    for n in COUS:
        tete(m, n)
    poser_au_sol(m, ['main_l', 'pied_l'])
    return biseau(m, frac=0.14, maxi=3.0)
