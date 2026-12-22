"""L'Hippocampe royal : monture des mers (idee 35), harnache d'orichalque par les Atlantes.

Vrai hippocampe (corps dresse en S, queue enroulee) mais en monture de guerre : anneaux de cuirasse osseuse,
couronne d'epines de corail, nageoires-ailes qui brillent dans le noir des profondeurs.
"""
import math
from formes_bestiaire import Atelier, P, cote

BASE = {
    'ec': ('ecaille', (30, 118, 134), {'ton2': (22, 92, 114)}),
    'ec_s': ('ecaille', (18, 66, 92), {'ton2': (14, 50, 74)}),
    'ventre': ('chitine', (222, 200, 150), {'ton2': (176, 146, 98)}),
    'corail': ('corne', (232, 98, 66)),
    'nag': ('membrane', (246, 132, 72), {'ton2': (190, 52, 84)}),
    'ray': ('corne', (250, 190, 120)),
    'lum': ('lueur', (110, 255, 236)),
    'oeil': ('oeil', (236, 190, 70), {'pupille': (24, 20, 40)}),
    'ori': ('metal', (222, 146, 74), {'ton2': (80, 160, 140)}),
    'orig': ('metal', (222, 146, 74), {'ton2': (176, 104, 56), 'gemme': (90, 240, 226)}),
    'cuir': ('cuir', (70, 46, 58), {'ton2': (112, 78, 84)}),
    'tapis': ('tissu', (28, 48, 104), {'galon': (232, 168, 84)}),
    'corde': ('bois', (186, 156, 110)),
}
ABYSSE = dict(BASE)
ABYSSE.update({
    'ec': ('ecaille', (54, 44, 92), {'ton2': (42, 32, 74)}), 'ec_s': ('ecaille', (30, 24, 58), {'ton2': (22, 16, 44)}),
    'ventre': ('chitine', (150, 140, 180), {'ton2': (104, 92, 140)}), 'corail': ('corne', (70, 220, 220)),
    'nag': ('membrane', (80, 160, 240), {'ton2': (120, 50, 190)}), 'ray': ('corne', (160, 230, 255)),
})
NACRE = dict(BASE)
NACRE.update({
    'ec': ('ecaille', (226, 214, 222), {'ton2': (206, 188, 212)}), 'ec_s': ('ecaille', (178, 158, 190), {'ton2': (154, 134, 172)}),
    'ventre': ('chitine', (250, 238, 214), {'ton2': (220, 190, 150)}), 'corail': ('corne', (236, 172, 84)),
    'nag': ('membrane', (250, 176, 190), {'ton2': (170, 120, 220)}), 'ray': ('corne', (255, 226, 200)),
})


def anneau(a, o, p, d, L, l, h, ep=True, k=0):
    """Un anneau de cuirasse : bloc du dos, plaque du ventre, arete laterale epineuse. d = direction vers la queue."""
    n = math.sqrt(sum(x * x for x in d))
    d = [x / n for x in d]
    av = [0, d[2], -d[1]]                                   # vers le ventre (perpendiculaire, dans le plan YZ)
    if av[2] > 0 and abs(d[1]) > 0.3:
        av = [0, -av[1], -av[2]]
    c = [p[i] + d[i] * L / 2 for i in range(3)]
    rx = -math.degrees(math.asin(max(-1, min(1, d[1]))))
    if d[2] < 0:
        rx = 180 - rx
    a.bloc(o, c, (l, h, L * 0.96), 'ec', (rx, 0, 0))
    a.bloc(o, c, (l + 1.6, h * 0.62, L * 0.5), 'ec_s', (rx, 0, 0))
    v = [c[i] + av[i] * h * 0.42 for i in range(3)]
    a.bloc(o, v, (l * 0.74, h * 0.34, L * 0.88), 'ventre', (rx, 0, 0))
    if ep:
        for s in (1, -1):
            a.corne(o, P(s, l / 2 + 0.4, c[1], c[2]), (s * 1, 0.25, 0.25), 1.6 + l * 0.2, 1.3 + l * 0.08, 'corail', n=2)


def build(selle=True):
    a = Atelier('hippocampe')
    a.os('root', None, [0, 0, 0])
    a.os('corps', 'root', [0, 38, 0])
    c = 'corps'
    # buste : du garrot (haut) au bas du ventre, ligne en S
    ligne = [(0, 47, -2), (0, 41, -3), (0, 34.6, -2), (0, 28.6, 1), (0, 23.6, 5)]
    lar = [(12.4, 14), (14.6, 17), (14, 16), (11.6, 13)]
    for k in range(4):
        p, q = ligne[k], ligne[k + 1]
        d = [q[i] - p[i] for i in range(3)]
        anneau(a, c, p, d, math.sqrt(sum(x * x for x in d)), lar[k][0], lar[k][1], k=k)
        for s in (1, -1):
            a.cote(c, s, (lar[k][0] / 2 + 0.9, (p[1] + q[1]) / 2 - 2.0, (p[2] + q[2]) / 2 + 2.4), (0.8, 1.6, 3.4), 'lum')
    # cou cambre
    a.os('cou', c, [0, 47, -1])
    cou = [(0, 46, -2), (0, 51.6, 0.6), (0, 57, 0.8), (0, 61.6, -1.6)]
    for k in range(3):
        p, q = cou[k], cou[k + 1]
        d = [q[i] - p[i] for i in range(3)]
        L = math.sqrt(sum(x * x for x in d))
        a.poutre('cou', p, q, 10 - k * 0.9, 11.4 - k * 1.2, 'ec', rab=0.4)
        a.poutre('cou', [0, p[1], p[2] - 4.6 + k * 0.4], [0, q[1], q[2] - 4.2 + k * 0.4], 7 - k * 0.6, 3, 'ventre', rab=0.2)
        a.corne('cou', [0, (p[1] + q[1]) / 2, (p[2] + q[2]) / 2 + 5], (0, 0.5, 1), 6 + k, 2.8, 'corail', (0, 0.12, 0), n=3)
    # tete de destrier, museau en tube, joues cuirassees
    a.os('tete', 'cou', [0, 61, -1])
    h = 'tete'
    a.bloc(h, (0, 64, -4), (10, 10, 11.6), 'ec', (-10, 0, 0))
    a.bloc(h, (0, 61.6, -11.6), (6.6, 6.4, 7), 'ec', (12, 0, 0))
    a.bloc(h, (0, 59.6, -18.4), (4.6, 4.6, 9), 'ec_s', (14, 0, 0))
    a.bloc(h, (0, 58.2, -23.6), (6, 6, 2.8), 'ec', (14, 0, 0))
    a.bloc(h, (0, 58.0, -25.1), (3, 3, 0.6), 'ec_s', (14, 0, 0))
    a.bloc(h, (0, 63, -16.6), (2, 1.6, 9), 'corail', (14, 0, 0))
    for s in (1, -1):
        a.cote(h, s, (4.9, 64.6, -7.2), (1.4, 3.8, 3.8), 'oeil', (0, 8, 0))
        a.cote(h, s, (4.9, 67.4, -7.2), (2.8, 1.8, 6), 'ec_s', (10, 6, -14))
        a.cote(h, s, (5.2, 60.6, -3), (1.6, 5.4, 6.4), 'ori' if selle else 'ventre', (-10, 0, 0))      # joue
        # nageoires-oreilles
        o = 'oreille_' + cote(s)
        a.os(o, h, P(s, 5.4, 65, 1))
        for k in range(5):
            t = k / 4.0
            d = (s * 0.62, 0.95 - t * 1.5, 0.75)
            L = 10.5 - abs(k - 1.4) * 1.3
            b0 = P(s, 5, 65.6 - k * 0.7, 1)
            a.m.segment(o, b0, d, L, 0.8, 0.8, 'ray')
            if k < 4:
                d2 = (s * 0.62, 0.95 - (t + 0.125) * 1.5, 0.75)
                for u0, u1, w in ((0.1, 0.5, 1.8), (0.45, 0.92, 3.2)):
                    a.m.segment(o, [b0[i] + d2[i] * L * 0.86 * u0 for i in range(3)], d2, L * (u1 - u0), 0.5, w, 'nag')
    # couronne de corail ramifiee
    for k, (x, L) in enumerate(((0, 12), (2.8, 9.4), (-2.8, 9.4), (5, 6.4), (-5, 6.4))):
        q = a.corne(h, [x, 68, -3 + abs(x) * 0.3], (x * 0.11, 1, 0.25 + abs(x) * 0.03), L, 2.2, 'corail', (0, 0, 0.05), n=4)
        if L > 7:
            a.corne(h, [x + x * 0.05, 68 + L * 0.5, -1.6], (0.6 if x >= 0 else -0.6, 0.7, -0.4), 4, 1.4, 'corail', n=2)
            a.bloc(h, q, (1.4, 1.4, 1.4), 'lum', (45, 45, 0))
    a.os('machoire', h, [0, 58, -18])
    a.bloc('machoire', (0, 56.0, -21), (3.4, 1.6, 6.4), 'ventre', (14, 0, 0))
    # grande nageoire dorsale, plissee
    a.os('dorsale', c, [0, 32, 9])
    for k in range(6):
        y = 25 + k * 3.6
        L = (9, 13, 15, 14.4, 12, 8.4)[k]
        z = (12.4, 10.0, 7.6, 6.4, 6.0, 6.0)[k] - 1
        d = (0, -0.1 + k * 0.17, 1)
        a.poutre('dorsale', [0, y, z], [0, y + d[1] * L, z + L], 1.1, 1.1, 'ray')
        if k < 5:
            a.bloc('dorsale', (0, y + 2.4 + d[1] * L * 0.5, z + L * 0.46), (0.5, 5.2, L), 'nag', (-math.degrees(math.atan(d[1] + 0.08)), 0, 0))
    # nageoires-ailes (pectorales) : elles battent pour nager
    for s in (1, -1):
        g = 'nageoire_' + cote(s)
        a.os(g, c, P(s, 7, 40, -1), (0, 0, 0))
        for k in range(6):
            t = k / 5.0
            d = (s * (0.95 - t * 0.35), 0.62 - t * 1.15, 0.25 + t * 0.5)
            L = 24 - abs(k - 1.5) * 2.6
            e = [s * 7 + d[0] * L, 41 - k * 0.9 + d[1] * L, -2 + k * 0.7 + d[2] * L]
            b0 = [s * 7, 41 - k * 0.9, -2 + k * 0.7]
            a.poutre(g, b0, e, 1.5 if k == 0 else 1.0, 1.4 if k == 0 else 1.0, 'corail' if k == 0 else 'ray')
            if k < 5:
                t2 = (k + 0.5) / 5.0
                d2 = (s * (0.95 - t2 * 0.35), 0.62 - t2 * 1.15, 0.25 + t2 * 0.5)
                n = math.sqrt(sum(x * x for x in d2))
                L2 = L - 2.4
                # voile tendue entre deux rayons : deux panneaux de plus en plus larges
                for u0, u1, w in ((0.08, 0.36, 2.2), (0.34, 0.68, 4.0), (0.66, 0.98, 5.8)):
                    b1 = [s * 7 + d2[0] * L2 * u0, 40.5 - k * 0.9 + d2[1] * L2 * u0, -1.6 + k * 0.7 + d2[2] * L2 * u0]
                    a.m.segment(g, b1, d2, L2 * (u1 - u0) * n, 0.5, w, 'nag', roll=s * -14)
    # queue : anneaux qui s'affinent et s'enroulent vers l'avant
    ang, p, i = 62.0, [0, 24.6, 4.4], 0
    parent = c
    nb = 15
    for k in range(nb):
        if k % 5 == 0:
            i += 1
            o = 'queue%d' % i
            a.os(o, parent, p)
            parent = o
        t = k / float(nb - 1)
        L = 5.0 - t * 2.7
        l = 10.4 - t * 7.4
        g = math.radians(ang)
        d = (0, -math.sin(g), math.cos(g))
        rx = ang
        ce = [0, p[1] + d[1] * L / 2, p[2] + d[2] * L / 2]
        a.bloc(o, ce, (l, l * 1.05, L * 1.02), 'ec' if k % 2 else 'ec_s', (rx, 0, 0))
        a.bloc(o, ce, (l * 1.18, l * 0.5, L * 0.46), 'ec_s' if k % 2 else 'ec', (rx, 0, 0))
        ex = [0, -math.cos(g), -math.sin(g)]                                          # cote ventre (interieur de la boucle)
        a.bloc(o, [0, ce[1] + ex[1] * l * 0.44, ce[2] + ex[2] * l * 0.44], (l * 0.7, l * 0.3, L * 0.9), 'ventre', (rx, 0, 0))
        if k % 2 == 0 and k < 12:
            a.corne(o, [0, ce[1] - ex[1] * l * 0.5, ce[2] - ex[2] * l * 0.5], (0, -ex[1], -ex[2]), 4.6 - t * 2, 2.2 - t * 0.8, 'corail', n=2)
        p = [0, p[1] + d[1] * L, p[2] + d[2] * L]
        ang += 9 + k * 3.7
    if selle:
        a.os('selle', c, [0, 44, 5])
        o = 'selle'
        a.bloc(o, (0, 43, 7.4), (13, 1.8, 11), 'tapis', (14, 0, 0))
        a.bloc(o, (0, 44.8, 8), (9.4, 2.4, 9), 'cuir', (14, 0, 0))
        a.bloc(o, (0, 47.0, 13), (9.8, 6.4, 2.2), 'cuir', (-10, 0, 0))
        a.bloc(o, (0, 50.4, 12.6), (10.8, 1.6, 2.8), 'ori', (-10, 0, 0))
        a.bloc(o, (0, 49, 3.6), (2.6, 4.6, 2.6), 'ori')
        for s in (1, -1):
            a.cote(o, s, (7.7, 38, 4), (1.0, 12, 9), 'tapis', (8, 0, 4))
            a.cote(o, s, (8.6, 30.6, 3), (0.8, 5, 3.4), 'ori')                          # etrier
            a.cote(o, s, (8.3, 36, 3), (0.6, 8, 1.2), 'cuir')
        # poitrail et collier d'orichalque, renes
        a.bloc(c, (0, 41, -11.8), (10.4, 9, 2.4), 'orig', (-8, 0, 0))
        a.bloc('cou', (0, 48.6, -0.8), (12, 3, 13.4), 'ori', (-20, 0, 0))
        a.bloc(h, (0, 69, -5.6), (8.4, 1.6, 6), 'ori', (-10, 0, 0))
        a.bloc(h, (0, 60.6, -15.4), (5.8, 5.8, 1.4), 'ori', (14, 0, 0))
        for s in (1, -1):
            a.poutre(h, P(s, 3.2, 60, -15.6), P(s, 5.8, 55, -2), 0.7, 0.9, 'cuir')
            a.poutre('cou', P(s, 5.8, 55, -2), P(s, 3, 49.6, 4.4), 0.7, 0.9, 'cuir')
    for b in a.m.bones:                                                                # la queue repose juste sur le sol
        if b.name != 'root':
            b.pivot[1] += 7.6
        for q in b.cubes:
            q.origin[1] += 7.6
            if q.pivot:
                q.pivot = [q.pivot[0], q.pivot[1] + 7.6, q.pivot[2]]
    return a.echelle(1.05)


NAGE = {'corps': (-52, 0, 0, 0, 0, 0), 'cou': (20, 0, 0, 0, 0, 0), 'tete': (26, 0, 0, 0, 0, 0), 'queue1': (30, 0, 0, 0, 0, 0), 'queue2': (40, 0, 0, 0, 0, 0),
        'queue3': (40, 0, 0, 0, 0, 0), 'nageoire_l': (0, 0, -24, 0, 0, 0), 'nageoire_r': (0, 0, 24, 0, 0, 0)}


def vues():
    m, n = build(), build(False)
    return ([('Hippocampe royal', m, BASE, 2, None, 36, -8), ('face', m, BASE, 2, None, 0, -4), ('profil', m, BASE, 2, None, 90, -4),
             ('dos', m, BASE, 2, None, 150, -14), ('sauvage', n, BASE, 2, None, -36, -8), ('des abysses', m, ABYSSE, 2, None, 36, -8),
             ('nacré (rare)', m, NACRE, 2, None, 36, -8), ('nage', m, BASE, 2, NAGE, 60, -10)], (540, 680), 4)
