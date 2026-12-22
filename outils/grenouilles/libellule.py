"""La Libellule des Brumes : monture volante des hommes-grenouilles.

Tete a deux enormes yeux composes et machoires crochues, thorax cuirasse, quatre ailes vitrees, long abdomen a anneaux
irises termine par des pinces et une lanterne, six pattes epineuses.
niveau 0 : sauvage ; 1 : selle de roseaux ; 2 : harnais de guerre (bronze, nacre, etendards, lucioles) ;
3 : tout a la fois (pour peindre une seule texture).
Os : root, corps, tete, mandibule_l/r, antenne_l/r, aile_av_l/r, aile_ar_l/r, abdo1..5, lanterne, patte1..3_l/r, griffe1..3_l/r, selle, paniers.
"""
import math
import chemins_grenouilles  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame
from homme_lezard import cote, echelle
from homme_grenouille import seg, corolle, feuille_ronde, luciole, fleur

K = 1.25
VOL = 20.0                         # hauteur du corps au-dessus du sol, pattes posees
SIEGE = ((VOL + 7.6) * K, 1.5 * K)   # hauteur et avance du bassin du cavalier


def corps(m):
    Y = VOL
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, Y, 0])
    c = 'corps'
    # thorax : bosse haute, plaques obliques
    m.cube(c, [-5.4, Y - 5.0, -7.6], [10.8, 10.6, 9.0], 'g_chitine')
    m.cube(c, [-4.8, Y - 4.2, 0.6], [9.6, 10.2, 7.4], 'g_chitine')
    m.cube(c, [-3.6, Y - 3.0, -11.0], [7.2, 7.0, 4.4], 'g_chitine')
    m.cube(c, [-3.8, Y - 6.0, -6.4], [7.6, 2.0, 12.6], 'g_chitine2')
    m.cube(c, [-3.0, Y + 5.0, -6.4], [6.0, 1.8, 12.4], 'g_chitine2')
    for s in (1, -1):
        m.mirror_group('th')
        for i, (z, h) in enumerate(((-6.6, 9.0), (-2.4, 9.6), (1.8, 9.0))):                       # bandes claires du flanc
            seg(m, c, P(s, 5.5, Y - 3.4, z + 0.4), P(s, 5.3, Y - 3.4 + h * 0.8, z + 3.4), 1.0, 1.9, 'g_anneau', 0)
        for i in range(3):
            m.horn(c, P(s, 3.6, Y + 5.0, -5.4 + i * 4.4), [s * 0.8, 0.8, 0.5], 3.4 - i * 0.5, 1.9, 'g_chitine2', parts=3)
        m.mirror_group(None)
    # tete : les yeux font presque tout
    h = 'tete'
    m.bone(h, c, [0, Y + 0.6, -10.6])
    m.cube(h, [-3.0, Y - 3.4, -17.0], [6.0, 7.0, 6.6], 'g_chitine')
    m.cube(h, [-2.4, Y - 3.0, -19.0], [4.8, 4.6, 2.6], 'g_anneau')
    m.cube(h, [-1.9, Y + 0.4, -19.6], [3.8, 2.0, 1.2], 'g_chitine2')
    for s in (1, -1):
        m.mirror_group('tl')
        o = P(s, 4.3, Y + 1.6, -14.4)
        kw = dict(pivot=o, rotation=[-10, s * -22, s * 16])
        box(m, h, s, 1.0, Y - 3.0, -18.4, 6.4, 8.8, 7.2, 'g_facette', **kw)
        box(m, h, s, 1.7, Y - 3.8, -17.6, 5.0, 10.4, 5.6, 'g_facette', **kw)
        box(m, h, s, 1.6, Y - 2.2, -19.2, 5.0, 7.2, 8.8, 'g_facette', **kw)
        box(m, h, s, 6.6, Y - 2.2, -17.4, 1.5, 7.0, 5.2, 'g_facette', **kw)
        n = 'antenne_' + cote(s)
        m.bone(n, h, P(s, 1.2, Y + 2.6, -18.6))
        m.horn(n, P(s, 1.2, Y + 2.4, -18.8), [s * 0.5, 0.7, -0.8], 8.0, 0.8, 'g_chitine2', bend=(0, 0.1, 0.12), parts=4)
        n = 'mandibule_' + cote(s)
        m.bone(n, h, P(s, 1.8, Y - 3.0, -17.6))
        m.horn(n, P(s, 1.9, Y - 3.0, -17.4), [s * 0.5, -0.5, -1], 6.0, 2.0, 'g_chitine2', bend=(-s * 0.42, -0.12, 0.1), parts=4)
        m.horn(n, P(s, 2.6, Y - 3.8, -19.0), [-s * 0.8, -0.2, -0.6], 1.8, 0.8, 'g_os', parts=2)
        m.mirror_group(None)
    # ailes : longeron en relief et membrane d'un seul tenant
    for nom, z, L, larg, rec, mont, av in (('aile_av', -3.6, 47, 12.5, -0.10, 0.17, 1), ('aile_ar', 3.4, 42, 15.5, 0.30, 0.07, 1)):
        for s in (1, -1):
            n = '%s_%s' % (nom, cote(s))
            p = P(s, 3.6, Y + 5.4, z)
            m.bone(n, c, p)
            d = [s, mont, rec]
            ln = math.sqrt(1 + mont * mont + rec * rec)
            f = [-s * rec / math.hypot(1, rec), 0, 1 / math.hypot(1, rec)]                         # vers l'arriere
            q = [p[i] + f[i] * larg * 0.34 for i in range(3)]
            mb, _ = m.segment(n, q, d, L, larg, 0, 'g_aile', faces=['up', 'down'], seed=7)
            mb.avant = -s if False else s
            a = p
            for j, (l, e) in enumerate(((L * 0.40, 1.7), (L * 0.30, 1.2), (L * 0.18, 0.8))):       # longeron
                b = [a[i] + d[i] / ln * l for i in range(3)]
                seg(m, n, a, b, e, e, 'g_chitine', 0.4)
                a = b
            m.cube(n, [p[0] - 1.6, p[1] - 1.2, p[2] - 1.6], [3.2, 2.4, 4.6], 'g_chitine2')
    # abdomen : cinq os, anneaux qui s'affinent, relevee puis tombante
    y, z, par, a = Y + 1.0, 7.4, c, 5
    w = 6.4
    for i in range(5):
        n = 'abdo%d' % (i + 1)
        m.bone(n, par, [0, y, z])
        for j in range(2):
            an = math.radians(a)
            d = [0, math.sin(an), math.cos(an)]
            L = 5.6
            m.segment(n, [0, y, z], d, L, w, w * 0.92, 'g_chitine' if (i + j) % 2 == 0 else 'g_chitine2')
            m.segment(n, [0, y + d[1] * (L - 1.3), z + d[2] * (L - 1.3)], d, 1.5, w + 0.8, w * 0.92 + 0.8, 'g_anneau')
            if j == 0:
                lame(m, n, [0, y + w * 0.4 + d[1] * 2, z + 1.4], 0.9, 3.2 - i * 0.3, 2.4, 'g_chitine2', rot=(40, 0, 0))
                for s in (1, -1):
                    m.cube(n, [s * w * 0.5 - 0.3, y - 0.7 + d[1] * 1.6, z + 1.4], [0.6, 1.5, 1.9], 'g_luciole')
            y, z = y + d[1] * L, z + d[2] * L
            w *= 0.925
            a -= 4.5
        par = n
    m.bone('lanterne', par, [0, y, z])
    b = 'lanterne'
    m.cube(b, [-2.5, y - 2.4, z - 0.4], [5.0, 4.8, 5.0], 'g_luciole')
    m.cube(b, [-1.7, y - 1.6, z + 4.2], [3.4, 3.2, 2.0], 'g_luciole')
    for s in (1, -1):
        m.horn(b, P(s, 2.0, y + 0.4, z), [s * 0.7, 0.25, 1], 11.0, 1.7, 'g_chitine2', bend=(-s * 0.32, 0, 0), parts=5)
        m.horn(b, P(s, 0.9, y + 2.2, z), [s * 0.2, 0.7, 1], 6.4, 1.3, 'g_chitine2', bend=(0, -0.12, 0), parts=3)
    # pattes epineuses
    for i, (z, dz) in enumerate(((-7.4, -7.5), (-2.6, -0.5), (2.4, 7.0))):
        for s in (1, -1):
            m.mirror_group('pt%d' % i)
            n, g = 'patte%d_%s' % (i + 1, cote(s)), 'griffe%d_%s' % (i + 1, cote(s))
            h_, k_, t_ = P(s, 3.6, Y - 4.4, z), P(s, 11.0, Y - 3.6, z + dz * 0.62), P(s, 12.8, 1.4, z + dz * 1.2)
            m.bone(n, c, h_)
            seg(m, n, h_, k_, 2.2, 2.4, 'g_chitine', 1.2)
            m.bone(g, n, k_)
            seg(m, g, k_, t_, 1.4, 1.5, 'g_chitine2', 1.0)
            for j in range(3):
                q = [k_[a_] + (t_[a_] - k_[a_]) * (0.2 + j * 0.24) for a_ in range(3)]
                m.horn(g, q, [-s * 0.8, -0.5, 0.5], 2.2, 0.8, 'g_chitine2', parts=2)
            m.horn(g, t_, [s * 0.5, -0.5, -0.7], 2.6, 1.1, 'g_chitine2', parts=2)
            m.horn(g, t_, [s * 0.5, -0.5, 0.7], 2.2, 1.0, 'g_chitine2', parts=2)
            m.mirror_group(None)


def selle(m, guerre, paniers):
    Y = VOL
    b, c, h = 'selle', 'corps', 'tete'
    m.bone(b, c, [0, Y + 6, 0])
    if paniers:                                                       # un os a part : le harnais de guerre les remplace
        m.bone('paniers', b, [0, Y + 6, 0])
        luciole(m, 'paniers', [0, Y + 12.0, 9.8], 1.2, 1.6)
    m.cube(b, [-4.4, Y + 5.6, -4.0], [8.8, 1.4, 11.4], 'g_jonc')
    m.cube(b, [-3.4, Y + 6.8, -2.6], [6.8, 1.6, 8.6], 'g_cuir')
    lame(m, b, [0, Y + 7.0, 6.0], 7.0, 6.2, 1.3, 'g_jonc', rot=(18, 0, 0))
    lame(m, b, [0, Y + 12.4, 7.8], 7.8, 1.6, 1.8, 'g_bronze', rot=(18, 0, 0))
    m.cube(b, [-1.0, Y + 6.8, -5.2], [2.0, 4.0, 1.8], 'g_bronze')
    m.cube(b, [-1.3, Y + 10.0, -5.6], [2.6, 2.6, 2.6], 'g_nacre', pivot=[0, Y + 11.3, -4.3], rotation=[0, 45, 0])
    for s in (1, -1):
        lame(m, b, P(s, 4.8, Y + 6.0, 1.0), 8.6, 10.6, 0.5, 'g_tissu', rot=(180, 90, s * -10))
        m.polyline(h, [P(s, 3.0, Y - 1.6, -18.6), P(s, 8.4, Y + 1.0, -14.0), P(s, 5.0, Y + 8.6, -8.0)], 0.6, 0.6, 'g_cuir')
        if paniers:
            box(m, 'paniers', s, 5.4, Y - 2.0, 4.0, 3.0, 5.0, 5.0, 'g_jonc')
            box(m, 'paniers', s, 5.2, Y + 2.8, 3.8, 3.4, 0.9, 5.4, 'g_corde')
    m.cube(c, [-5.8, Y - 6.3, -0.6], [11.6, 12.6, 1.6], 'g_cuir')
    if not guerre:
        return
    # chanfrein de bronze et croissant, colliers, plaques de thorax
    m.cube(h, [-1.6, Y + 2.0, -19.6], [3.2, 5.6, 1.4], 'g_bronze', pivot=[0, Y + 2, -19], rotation=[-18, 0, 0])
    m.cube(h, [-1.3, Y + 6.0, -18.6], [2.6, 1.6, 9.0], 'g_bronze')
    m.cube(h, [-4.0, Y + 6.8, -18.2], [8.0, 8.0, 0], 'g_croissant', faces=['north'])
    m.cube(h, [-1.0, Y + 8.8, -18.8], [2.0, 2.0, 1.0], 'g_luciole', pivot=[0, Y + 9.8, -18.2], rotation=[0, 0, 45])
    corolle(m, c, [0, Y + 1.0, -9.0], 11, -118, 118, 4.0, 4.0, 8.6, ['g_petale3', 'g_petale2'], tilt=34, bombe=0.25)
    for s in (1, -1):
        m.mirror_group('hg')
        for i in range(3):
            m.cube(c, [s * 6.2 - 1.6, Y + 3.4 - i * 2.8, -7.4 + i * 0.4], [3.2, 2.6, 6.6 - i * 0.6], 'g_bronze', pivot=P(s, 6, Y + 3, -4), rotation=[0, 0, s * (24 - i * 10)])
        m.horn(c, P(s, 6.8, Y + 4.2, -5.0), [s * 1, 0.5, -0.7], 6.4, 1.8, 'g_lame', bend=(0, 0.1, -0.1), parts=3)
        m.mirror_group(None)
        # etendards
        x = s * 3.4
        m.segment(b, [x, Y + 8, 7.6], [s * 0.22, 1, 0.34], 21.0, 0.9, 0.9, 'g_bois')
        q = [x + s * 4.0, Y + 27.2, 14.2]
        lame(m, b, [q[0] + s * 2.4, q[1], q[2]], 6.0, 12.4, 0.4, 'g_tissu', rot=(180 - 8, 0, 0))
        m.cube(b, [min(q[0] - s * 0.8, q[0] + s * 5.6), q[1] - 0.3, q[2] - 0.5], [6.4, 1.0, 1.0], 'g_bronze')
        m.cube(b, [q[0] - 1.9 + s * 0.4, q[1] + 1.0, q[2]], [3.8, 3.8, 0], 'g_croissant', faces=['north'])
        luciole(m, b, [q[0] + s * 5.4, q[1] - 0.2, q[2]], 1.1, 1.4)
    for i in range(1, 6):                                                                          # plaques de l'abdomen
        o = m.by_name['abdo%d' % i].pivot
        w = 6.4 * 0.925 ** (2 * (i - 1))
        lame(m, 'abdo%d' % i, [0, o[1] + w * 0.36, o[2] + 1.0], w + 0.6, 6.0, 1.0, 'g_bronze', rot=(76, 0, 0))
        m.horn('abdo%d' % i, [0, o[1] + w * 0.5, o[2] + 5.0], [0, 1, 0.8], 4.0 - i * 0.3, 1.4, 'g_lame', parts=3)


def build(niveau=0):
    m = Model('libellule_brumes')
    corps(m)
    if niveau:
        selle(m, niveau >= 2, niveau != 2)
    echelle(m, K)
    durs = {c.mat for b in m.bones for c in b.cubes} - {'g_chitine', 'g_facette', 'g_luciole'}
    return chanfrein(m, seuil=3.0, frac=0.2, maxi=1.6, sauf=durs)
