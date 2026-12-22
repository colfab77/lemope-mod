"""Les plantes carnivores, une facon de chasser chacune :
dionee (elle mord), nepenthes (il avale), rossolis (elle colle), rafflesia (elle attire puis se referme)."""
import math
import numpy as np
from geo import Model
from formes_plantes import seg, pic, tube, feuille, fleur, raquette, repere


def _az(a):
    return math.sin(math.radians(a)), -math.cos(math.radians(a))


def _racines(m, b, n, r, L, y=3.0, e=3.0, mat='p_racine', phase=0):
    for k in range(n):
        x, z = _az(k * 360 / n + phase)
        p = [x * r, y, z * r]
        q = [x * (r + L * 0.35), y + 1.2, z * (r + L * 0.35)]
        w = [x * (r + L * 0.7) - z * 1.5, 1.0, z * (r + L * 0.7) + x * 1.5]
        seg(m, b, p, q, e, e, mat, plus=1)
        seg(m, b, q, w, e * 0.75, e * 0.75, mat, plus=1)
        seg(m, b, w, [x * (r + L) - z * 4, 0.5, z * (r + L) + x * 4], e * 0.45, e * 0.45, mat, plus=0.6)


# ------------------------------------------------------------------ dionee
def _gueule(m, k, parent, p, e, tangage, lacet):
    """Une gueule de dionee : deux coques a pans, levres claires, longs cils qui s'entrecroisent."""
    p = np.array(p, float)
    t = 'tete%d' % k
    m.bone(t, parent, list(p), (tangage, lacet, 0))
    P = lambda x, y, z: p + np.array([x, y, z]) * e                      # noqa: E731
    pas = 30
    prof = ((1.5, 0.6), (5.0, 4.6), (10.5, 5.8), (14.2, 3.0))
    for sy, nom in ((1, 'machoire_h%d' % k), (-1, 'machoire_b%d' % k)):
        m.bone(nom, t, list(P(0, 0, 0)), (20 if sy > 0 else -22, 0, 0))
        f = 1.0 if sy > 0 else 0.86
        rim = []
        for j in range(7):
            a = (j - 3) * pas
            x, z = _az(a)
            pts = [P(x * r * f, sy * h * f, z * r * f * 1.18) for r, h in prof]
            for i in range(3):
                n = np.array([x * (-0.7 + i * 0.7), sy, z * (-0.7 + i * 0.7)])
                n = n / np.linalg.norm(n)
                w = 2 * prof[i + 1][0] * f * math.tan(math.radians(pas / 2)) * e * 1.12
                seg(m, nom, pts[i], pts[i + 1], w, 1.5 * e, 'p_dos_dionee', n=n, plus=0.5 * e, uvkey=('d%d' % sy, k > 0, i, j % 3))
                seg(m, nom, pts[i] - n * 1.1 * e, pts[i + 1] - n * 1.1 * e, w, 0.8 * e, 'p_gueule', n=-n, plus=0.3 * e, uvkey=('g%d' % sy, k > 0, i, j % 3))
            if j in (2, 3, 4):                                           # poils sensibles
                q = pts[2] - np.array([0, sy * 1.4 * e, 0])
                pic(m, nom, q, [x * 0.3, -sy, z * 0.2], 3.0 * e, 0.6 * e, 'p_seve')
        for j in range(-7, 8):
            a = j * 14.5
            x, z = _az(a)
            q = P(x * 14.4 * f, sy * 2.8 * f, z * 14.4 * f * 1.18)
            rim.append(q)
            if (j % 2 == 0) == (sy > 0):
                L = (8.5 if abs(j) < 4 else 6.5) * e
                pic(m, nom, q, [x * 0.55, -sy * 1.0, z * 0.55], L, 1.35 * e, 'e_os', parts=3, courbe=(-x * 0.16, 0, -z * 0.16))
        for q, r in zip(rim, rim[1:]):
            seg(m, nom, q, r, 1.7 * e, 2.0 * e, 'p_levre', n=(0, sy, 0), plus=0.5 * e, uvkey=('l', k > 0))
    for j in range(11):                                                  # criniere : eventail qui s'eclaire au bout
        a = math.radians(-20 + j * 22)
        d = [math.cos(a), math.sin(a), 0.62]
        feuille(m, t, P(d[0] * 2.4, d[1] * 2.4 + 0.6, 1.5), d, [-d[0] * 0.5, -d[1] * 0.5, -1], (13 - (j % 2) * 3) * e, 4.6 * e, 'p_f_criniere', parts=3, courbe=-9)
    seg(m, t, P(0, 0.4, 4), P(0, 0.4, -2), 5 * e, 3 * e, 'p_gueule')


def dionee():
    m = Model('dionee_trois_gueules')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 0, 0])
    tube(m, c, [[0, y, 0] for y in (0, 4, 9, 12)], [8, 9, 6.5, 3], 8, 'p_dos_dionee', cle='bd')
    _racines(m, c, 7, 6.5, 13)
    for k in range(9):                                                   # rosette au sol
        x, z = _az(k * 40 + 12)
        feuille(m, c, [x * 6, 4.5, z * 6], [x, 0.55, z], [-x * 0.5, 1, -z * 0.5], 24 - (k % 3) * 3, 9.5, 'p_f_dionee', parts=4, courbe=17)
    for k in range(6):
        x, z = _az(k * 60 - 14)
        feuille(m, c, [x * 5, 8, z * 5], [x, 1.3, z], [-x, 0.8, -z], 14, 6.5, 'p_f_ebene', parts=3, courbe=20)
    for k, (pts, e, tg, lc) in enumerate((
            ([[0, 9, 1], [0, 20, 7], [0, 32, 7], [0, 41, 0]], 1.0, -4, 0),
            ([[4, 8, 0], [13, 15, 3], [20, 24, 2], [22, 30, -4]], 0.72, -6, -24),
            ([[-4, 8, -1], [-12, 13, -1], [-18, 18, -3], [-20, 23, -8]], 0.62, 0, 26))):
        par = c
        for i in range(3):
            b = 'cou%d_%d' % (k, i)
            m.bone(b, par, pts[i])
            ep = (5.6 - i * 0.9) * (0.55 + 0.45 * e)
            tube(m, b, [pts[i], pts[i + 1]], [ep * 0.55, ep * 0.48], 6, 'p_liane', ep=1.0, cle='c%d' % k, plus=1.6)
            A, B = np.array(pts[i], float), np.array(pts[i + 1], float)
            for j in range(3):
                q = A + (B - A) * (j + 0.4) / 3
                pic(m, b, q + [0, 0, ep * 0.4], [0.5 * (-1) ** j, 0.35, 1], 3.4, 1.2, 'e_os', parts=2)
            x = 1 if (i + k) % 2 else -1
            feuille(m, b, (A + B) / 2, [x, 0.5, 0.3], [0, 1, -0.4], 9 * e, 4.4 * e, 'p_f_dionee', parts=2, courbe=22)
            par = b
        _gueule(m, k, par, pts[3], e, tg, lc)
    return m


# ------------------------------------------------------------------ nepenthes
def nepenthes():
    m = Model('nepenthes_gouffre')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 8, 0])
    _racines(m, c, 8, 5, 19, y=7, e=3.6, phase=22)
    # l'urne ; le col penche : l'arriere monte vers le couvercle
    N = 12
    prof = [(3.5, 5, 0), (8.4, 8.5, 0), (11.4, 14, 0), (11.8, 20, 0), (10.0, 28, 0), (8.4, 35, 0.8), (8.8, 40, 2.2), (10.6, 43, 3.4)]
    mats = ['p_urne_bas', 'p_urne_bas', 'p_urne_bas', 'p_urne_mi', 'p_urne', 'p_urne', 'p_urne_col']

    def pt(r, y, inc, a):
        x, z = _az(a)
        return np.array([x * r, y + inc * z, z * r])
    for i, (p, q) in enumerate(zip(prof, prof[1:])):
        for k in range(N):
            a = k * 360 / N
            P0, P1 = pt(*p, a), pt(*q, a)
            x, z = _az(a)
            L = P1 - P0
            n = np.cross(np.cross(L, [x, 0, z]), L)
            n /= np.linalg.norm(n)
            w = 2 * max(p[0], q[0]) * math.tan(math.pi / N) + 0.2
            seg(m, c, P0 - n * 0.6, P1 - n * 0.6, w, 1.2, mats[i], n=n, plus=0.6, uvkey=('u', i, k) if p[2] or q[2] else ('u', i, k % 4))
            if i >= 4:
                seg(m, c, P0 - n * 1.5, P1 - n * 1.5, w, 0.5, 'p_gouffre', n=-n, plus=0.4)
    for r in (0, 30, 60):                                                # le suc, et ce qu'il reste du dernier repas
        m.cube(c, [-8.2, 31.0, -4.4], [16.4, 1.0, 8.8], 'p_nectar', pivot=[0, 31, 0], rotation=[0, r, 0], uvkey=('suc',))
    m.bone('restes', c, [0, 32, 0])
    m.cube('restes', [-3.4, 31.2, -4.6], [4.4, 4.0, 4.4], 'e_os', pivot=[-1, 32, -2], rotation=[-34, 24, 14])
    for x in (-2.7, -0.7):
        m.cube('restes', [x, 32.8, -4.9], [1.2, 1.2, 0.6], 'e_vide', pivot=[-1, 32, -2], rotation=[-34, 24, 14])
    seg(m, 'restes', [2.2, 31.4, 2.6], [4.4, 37.0, 0.6], 1.2, 1.2, 'e_os')
    seg(m, 'restes', [-4, 32.2, 3], [2.6, 32.6, 4.4], 1.1, 1.1, 'e_os')
    # peristome : levre roulee et laquee, crocs vers le fond
    R = 26
    for k in range(R):
        a = k * 360 / R
        x, z = _az(a)
        mat = 'p_levre_rouge' if k % 2 else 'p_levre_sombre'
        A, B, C, D = pt(8.2, 41.6, 3.0, a), pt(10.0, 45.2, 3.8, a), pt(12.8, 44.8, 4.4, a), pt(13.8, 41.8, 4.6, a)
        for i, (p, q, w) in enumerate(((A, B, 2.5), (B, C, 3.1), (C, D, 3.3))):
            seg(m, c, p, q, w, 1.3, mat, n=[x * (i - 0.6), 1, z * (i - 0.6)], plus=0.7, uvkey=('lv', i, k % 2))
        if k % 2:
            pic(m, c, A, [-x * 0.35, -1, -z * 0.35], 6.4 if k % 4 == 1 else 4.4, 1.2, 'e_os', parts=3, courbe=(-x * 0.1, 0, -z * 0.1))
    # couvercle : une feuille epaisse, dessous luisant de nectar
    v = 'couvercle'
    m.bone(v, c, [0, 46, 11])
    pts = [[0, 44, 12.5], [0, 52, 13.5], [0, 58, 8], [0, 61, 0], [0, 61, -8], [0, 58.6, -14]]
    for i, w in enumerate((4.5, 15, 21, 20, 13)):
        p, q = np.array(pts[i], float), np.array(pts[i + 1], float)
        n = np.array([0, (p - q)[2], (q - p)[1]])
        n /= np.linalg.norm(n)
        seg(m, v, p, q, w, 1.6, 'p_urne' if i % 2 else 'p_urne_col', n=n, plus=1)
        seg(m, v, p - n, q - n, w * 0.86, 0.5, 'p_gouffre', n=-n, plus=0.6)
        if i:
            for s in (1, -1):                                            # bord en feuilles
                feuille(m, v, (p + q) / 2 + [s * w * 0.45, 0, 0], [s, -0.35, -0.5], n, 8, 6, 'p_f_aile', parts=2, courbe=14)
        if 0 < i < 4:
            for x in (-0.28, 0.0, 0.28):
                o = p - n * 1.4 + [x * w, 0, 0]
                seg(m, v, o, o - [0, 2.2 + 1.4 * (x == 0), 0], 1.1, 1.1, 'p_nectar')
    seg(m, v, [0, 58, 11], [0, 62, 16], 2, 2, 'p_liane_rouge')
    pic(m, v, [0, 61.4, 15.4], [0, 1, 0.9], 8, 2, 'p_liane_rouge', parts=4, courbe=(0, -0.1, 0.25))
    for k in range(5):                                                   # crete
        feuille(m, v, [(k - 2) * 1.6, 57 + (2 - abs(k - 2)) * 0.6, 10.5], [(k - 2) * 0.32, 1, 0.75], [0, 0.6, -1], 14 - abs(k - 2) * 2, 5, 'p_f_aile', parts=3, courbe=12)
    # deux ailes frangees sur le devant
    for s in (1, -1):
        for i in range(5):
            y = 11 + i * 5.6
            r = (10.8, 12.0, 11.4, 10.0, 8.8)[i]
            x, z = _az(s * 27)
            feuille(m, c, [x * (r - 0.6), y, z * (r - 0.6)], [x + s * 0.35, 0.75, z], [s * -z, 0, s * x], 8.5, 6.5, 'p_f_aile', parts=2, courbe=8 * s)
    # vrilles et petites urnes-lanternes
    for k, (a, h, L) in enumerate(((62, 27, 17), (128, 34, 19), (232, 29, 18), (298, 36, 20))):
        x, z = _az(a)
        b = 'vrille%d' % k
        m.bone(b, c, [x * 6, 8, z * 6])
        q = [[x * 6, 8, z * 6], [x * (L * 0.8), h * 0.45, z * (L * 0.8)], [x * L * 1.02, h * 0.8, z * L * 1.02], [x * L * 1.2, h, z * L * 1.2], [x * L * 1.5, h - 0.5, z * L * 1.5], [x * L * 1.58, h - 6, z * L * 1.58]]
        for i in range(5):
            seg(m, b, q[i], q[i + 1], 2.4 - i * 0.35, 2.4 - i * 0.35, 'p_liane_rouge', plus=0.8)
        feuille(m, b, q[2], [x, 0.7, z], [-x, 1, -z], 13, 6.5, 'p_f_urne', parts=3, courbe=20)
        feuille(m, b, q[1], [x - z * 0.8, 0.5, z + x * 0.8], [0, 1, 0], 11, 6, 'p_f_urne', parts=3, courbe=18)
        l_ = 'lanterne%d' % k
        X, Y, Z = q[5]
        m.bone(l_, b, q[5])
        tube(m, l_, [[X, Y, Z], [X, Y - 2, Z], [X, Y - 5.5, Z], [X, Y - 8, Z]], [1.8, 2.6, 2.9, 1.0], 6, ['p_urne_col', 'p_urne_bas', 'p_urne_bas'], ep=0.8, cle='lt')
        m.cube(l_, [X - 1.5, Y - 0.8, Z - 1.5], [3, 1, 3], 'p_nectar')
        feuille(m, l_, [X, Y + 0.6, Z], [x, 0.6, z], [-x, 1, -z], 5, 4, 'p_f_aile')
    return m


# ------------------------------------------------------------------ rossolis
NF = 7


def enroule():
    v = {}
    for k in range(NF):
        v['fronde%d' % k] = (20, 0, 0, 0, 0, 0)
        v['fronde%d_2' % k] = (38, 0, 0, 0, 0, 0)
        v['fronde%d_3' % k] = (62, 0, 0, 0, 0, 0)
    return v


def rossolis():
    m = Model('rossolis')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 0, 0])
    tube(m, c, [[0, y, 0] for y in (0, 3, 8, 11.5)], [6.5, 7.6, 5.6, 2.6], 8, 'p_liane_rouge', cle='rb')
    _racines(m, c, 7, 5.5, 10, e=2.4, phase=20)
    for k in range(10):
        x, z = _az(k * 36 + 8)
        feuille(m, c, [x * 5.5, 3.6, z * 5.5], [x, 0.5, z], [-x * 0.5, 1, -z * 0.5], 17 - (k % 2) * 4, 7, 'p_f_rossolis', parts=3, courbe=20)
    # la fleur-oeil, au centre
    m.bone('tige', c, [0, 11, 0])
    P = [[0, 10, 0], [0, 19, 2.5], [0, 27, 2], [0, 32, -1.5]]
    for i in range(3):
        seg(m, 'tige', P[i], P[i + 1], 2.8 - i * 0.4, 2.8 - i * 0.4, 'p_liane_rouge', plus=0.8)
    m.bone('fleur', 'tige', P[3])
    tube(m, 'fleur', [[0, 32, 0.5], [0, 32.6, -3.5]], [2.0, 4.0], 8, 'p_liane', cle='cal')
    fleur(m, 'fleur', [0, 32.6, -3.4], [0, 0.14, -1], 11.5, 'p_p_rosee', coeur='p_rosee', n=8, rangs=2, ouverture=0.45)
    for k in range(6):
        x, y = math.cos(k * math.pi / 3), math.sin(k * math.pi / 3)
        seg(m, 'fleur', [x * 2, 32.8 + y * 2, -4.5], [x * 4.4, 33.4 + y * 4.4, -8.4], 0.6, 0.6, 'p_poil')
        m.cube('fleur', [x * 4.4 - 0.9, 33.4 + y * 4.4 - 0.9, -9.6], [1.8, 1.8, 1.8], 'p_rosee')
    # frondes en crosse, couvertes de poils a gouttes
    for k in range(NF):
        b = 'fronde%d' % k
        m.bone(b, c, [0, 7, 0], (0, -(k + 0.5) * 360 / NF, 0))
        p = np.array([0, 7.0, -4.5])
        ang, par = 24 + (k % 2) * 13, b
        n = 14
        e = (1.0, 0.86, 1.08)[k % 3]
        for i in range(n):
            if i in (4, 8):
                par2 = b + '_%d' % (2 if i == 4 else 3)
                m.bone(par2, par, list(p))
                par = par2
            a = math.radians(ang)
            d = np.array([0, math.sin(a), -math.cos(a)])
            haut = np.array([0, math.cos(a), math.sin(a)])               # cote interieur de la crosse
            L = 5.0 * e * 0.915 ** i
            q = p + d * L
            w = 2.6 * (1 - i * 0.035)
            seg(m, par, p, q, w * 1.25, w * 0.8, 'p_liane' if i < 5 else 'p_liane_rouge', n=haut, plus=0.7, uvkey=('fr', k % 3, i))
            if i >= 2:
                lp = (4.6 - i * 0.2) * e
                for s in (-1, 0, 1) if i % 2 else (-1, 1):
                    o = haut * (0.55 if s else 1) + np.array([s * 1.0, 0, 0]) if i % 2 else haut * -0.35 + np.array([s * 1.0, 0, 0])
                    o = o / np.linalg.norm(o)
                    r = p + d * L * 0.5 + o * w * 0.4
                    lq = lp * (1.0 if s else 0.75) * (0.75 if i > 9 else 1)
                    f = r + o * lq
                    seg(m, par, r, f, 0.5, 0.5, 'p_poil', uvkey=('pl', round(lq, 2)))
                    g = 1.5 - 0.045 * i
                    seg(m, par, f - o * 0.3, f + o * g, g, g, 'p_rosee', uvkey=('gt', i))
            p = q
            ang += (3, 4, 5, 7, 10, 14, 19, 25, 32, 38, 43, 47, 50, 50)[i]
    return m


# ------------------------------------------------------------------ rafflesia
def rafflesia():
    m = Model('rafflesia_leurre')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 0, 0])
    tube(m, c, [[0, y, 0] for y in (0, 3, 7, 10.5)], [9, 11, 11.6, 10.4], 12, 'p_raffle', cle='rf', ep=1.6)
    tube(m, c, [[0, y, 0] for y in (1.5, 5, 10)], [4, 8.4, 9.4], 12, 'p_gosier', cle='rg', ep=0.8)
    for r in (0, 30, 60):
        m.cube(c, [-6.5, 1.4, -3.6], [13, 0.8, 7.2], 'p_gosier', pivot=[0, 1, 0], rotation=[0, r, 0])
    for k in range(20):                                                  # levre bourrelet et deux rangs de crocs
        a = k * 18
        x, z = _az(a)
        seg(m, c, [x * 8.2, 10.4, z * 8.2], [x * 11.8, 9.6, z * 11.8], 3.7, 2.2, 'p_levre_rouge' if k % 2 else 'p_levre_sombre', n=(0, 1, 0), uvkey=('rl', k % 2))
        pic(m, c, [x * 9, 10.8, z * 9], [-x * 0.12, 1, -z * 0.12], 6.0, 1.7, 'e_os', parts=3, courbe=(-x * 0.25, -0.1, -z * 0.25))
        if k % 2:
            pic(m, c, [x * 8, 7, z * 8], [-x, 0.2, -z], 3.8, 1.2, 'e_os', parts=2)
    for k in range(5):
        b = 'petale%d' % k
        rot = -(k * 72 + 36)
        x, z = _az(k * 72 + 36)
        H = [x * 9.5, 6, z * 9.5]                                      # charniere au bord de la cuve
        m.bone(b, c, H, (0, rot, 0))
        b2 = b
        pts = [(9.5, 6.0, 11), (12.5, 7.8, 13), (16, 9.2, 17.5), (20, 9.9, 20.6), (24, 9.6, 21.8), (27.6, 8.5, 21), (30.8, 6.8, 18.6), (33.4, 4.6, 14.6), (35.2, 2.4, 9)]
        for i in range(8):
            y0, y1 = pts[i][1], pts[i + 1][1]
            p, q = np.array([H[0], y0, H[2] + 9.5 - pts[i][0]]), np.array([H[0], y1, H[2] + 9.5 - pts[i + 1][0]])
            w = pts[i + 1][2]
            n = np.array([0, pts[i + 1][0] - pts[i][0], (y1 - y0)])
            n = n / np.linalg.norm(n)
            seg(m, b2, p, q, w, 2.2, 'p_raffle', n=n, plus=0.8, uvkey=('pt', k % 2, i))
            seg(m, b2, p - n * 1.2, q - n * 1.2, w * 0.92, 0.6, 'p_raffle_dessous', n=-n, plus=0.4, uvkey=('pd', i))
            g = np.random.RandomState(k * 10 + i)
            for j in range(1 + i % 2 + (2 <= i <= 5)):                   # pustules claires, en relief
                e = g.uniform(1.5, 3.6)
                o = p + (q - p) * g.uniform(0.2, 0.8) + [((j + g.uniform(0.2, 0.8)) / (1 + i % 2 + (2 <= i <= 5)) - 0.5) * w * 0.8, 0, 0]
                seg(m, b2, o + n * 0.6 - (q - p) * 0.12 * e, o + n * 0.6 + (q - p) * 0.12 * e, e, 1.8, 'p_verrue', n=n)
            for s in (1, -1):                                            # bord releve, plus clair
                seg(m, b2, p + [s * w * 0.47, 0.8, 0], q + [s * w * 0.47, 0.8, 0], 1.5, 1.7, 'p_levre_rouge', n=n, plus=0.8, uvkey=('pb', i))
            if i in (2, 4, 6):                                            # crocs du bord : la cage quand il se ferme
                for s in (1, -1):
                    pic(m, b2, (p + q) / 2 + np.array([s * w * 0.5, 1, 0]), [s * 0.5, 1, -0.2], 4.6, 1.3, 'e_os', parts=2)
        pic(m, b2, [H[0], 3.0, H[2] + 9.5 - 34.8], [0, 0.5, -1], 5.5, 2.4, 'e_os', parts=3, courbe=(0, 0.35, 0))
    for k in range(10):                                                  # feuilles sombres dessous
        x, z = _az(k * 36 + 18)
        feuille(m, c, [x * 9, 3, z * 9], [x, 0.22, z], [0, 1, 0], 27 - (k % 2) * 4, 11, 'p_f_raffle', parts=4, courbe=8)
    _racines(m, c, 5, 9, 22, y=2.4, e=2.6, phase=0)
    # le leurre : une hampe qui se penche au-dessus de la gueule, une grappe de fruits qui brillent
    b, par = 'leurre', c
    P = [[0, 6, 7.5], [0, 17, 11], [0, 28, 9.5], [0, 35, 3], [0, 35.5, -4], [0, 32, -8]]
    for i in range(5):
        nom = 'leurre%d' % i
        m.bone(nom, par, P[i])
        tube(m, nom, [P[i], P[i + 1]], [1.9 - i * 0.24, 1.7 - i * 0.24], 6, 'p_liane_rouge', ep=0.8, cle='lr%d' % i, plus=1.0)
        if i < 4:
            for s in (1, -1):
                feuille(m, nom, P[i + 1], [s, 0.45, 0.35], [0, 1, 0], 9 - i, 4.6, 'p_f_ebene', parts=2, courbe=20)
        par = nom
    g = 'grappe'
    m.bone(g, par, P[5])
    fleur(m, g, [0, 32.4, -8], [0, -1, -0.2], 7, 'p_p_rosee', coeur='p_rosee', n=7, ouverture=0.3)
    for x, y, z, e in ((0, 24.4, -8.4, 4.6), (2.6, 27.6, -6.6, 3.0), (-2.6, 27.2, -7, 3.2), (0.6, 27.6, -10.8, 2.8), (-0.4, 22.0, -8, 2.4)):
        m.cube(g, [x - e / 2, y - e / 2, z - e / 2], [e, e, e], 'p_rosee', pivot=[x, y, z], rotation=[0, 24, 0])
    return m
