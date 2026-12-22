"""La Pleureuse : la pretresse des Exsangues.  Elle flotte sans jambes (une echine nue pend sous le suaire), porte une aureole de
cotes et de cierges, pleure du sang et le recueille dans un calice.  Son visage est un masque de peau cousu : il s'ouvre en deux."""
import math
from formes_sang import Sang, P, cote, entre
from peintre_sang import PAL as BASE

PAL = dict(BASE)
PAL.update({
    'masque': ('livide', (214, 204, 194), {'ton2': (190, 174, 172), 'veine': (150, 110, 120)}),
    'voile': ('linceul', (186, 176, 160), {'ton2': (116, 34, 34), 'dechire': 1.5, 'tache': 8}),
    'robe': ('linceul', (158, 146, 130), {'ton2': (92, 22, 28), 'dechire': 2.6, 'tache': 13}),
    'robe_s': ('linceul', (104, 92, 92), {'ton2': (62, 16, 24), 'dechire': 2.4, 'tache': 12}),
    'bronze': ('metal', (122, 96, 58), {'ton2': (62, 92, 78)}),
    'fil': ('uni', (30, 18, 22)),
})


def tete(a):
    a.os('cou', 'torse', [0, 50, -2])
    a.membre('cou', [[0, 49, -1.6], [0, 53, -3.4], [0, 56, -4]], [(4, 4), (3, 3.2), (3, 3.2)], 'peau')
    a.os('tete', 'cou', [0, 55.6, -4])
    h = 'tete'
    a.bloc(h, (0, 60, -3.4), (6.4, 8, 6.6), 'gueule')                                   # sous le masque : la chair et la gueule
    a.bloc(h, (0, 63.4, -2.6), (7, 3, 7), 'peau_s')
    a.bloc(h, (0, 59.6, -7.0), (2.6, 6.6, 0.6), 'vide')
    for s in (1, -1):
        for k in range(5):                                                              # dents en travers de la fente
            a.corne(h, P(s, 2.6, 62.4 - k * 1.35, -7.2), (s * -1, 0, -0.25), 2.2, 0.9, 'dent', n=2)
    a.os('langue', h, [0, 58.8, -2])
    a.corne('langue', [0, 58.8, -1.6], (0, -0.1, -1), 5, 1.5, 'chair', (0, -0.06, 0), n=4)
    for s in (1, -1):                                                                  # les deux moities du masque
        f = 'visage_' + cote(s)
        a.os(f, h, P(s, 3.8, 60, -5))
        a.cote(f, s, (1.9, 60, -7.6), (3.8, 8.4, 1.4), 'masque')
        a.cote(f, s, (3.7, 60, -5.4), (1.0, 7.6, 4), 'masque')
        a.cote(f, s, (1.4, 55.6, -7.4), (2.4, 1.8, 1.4), 'masque')
        a.cote(f, s, (0.45, 60.2, -8.6), (0.9, 2.6, 0.9), 'masque')                    # nez
        a.cote(f, s, (2.0, 61.4, -8.35), (2.3, 1.7, 0.3), 'vide', (0, 0, -10))              # orbites vides
        a.cote(f, s, (2.0, 62.8, -8.5), (2.9, 0.8, 0.8), 'masque', (0, 0, -16))
        a.cote(f, s, (2.2, 59.2, -8.4), (0.8, 3.2, 0.3), 'sang')                          # larmes
        a.cote(f, s, (1.6, 57.8, -8.4), (0.5, 4.4, 0.3), 'sang')
        a.cote(f, s, (0.95, 57.2, -8.4), (1.9, 0.4, 0.3), 'fil')                        # bouche cousue
        for k in range(2):
            a.cote(f, s, (0.6 + k * 0.8, 57.2, -8.45), (0.3, 1.3, 0.3), 'fil', (0, 0, 14))
    # voile : pose sur le crane, il tombe jusqu'aux reins
    v = 'voile'
    a.os(v, h, [0, 64, -3])
    haut = [(4.3, 65.0, -7.4), (4.9, 65.2, -3), (3.4, 65.0, 1.4), (0, 65.0, 2.2)]
    bas = [(6.0, 51, -8.6), (9.2, 47, -4), (8.4, 38, 5), (0, 33, 9)]
    a.bloc(v, (0, 65.5, -2.8), (8.6, 1.0, 8.6), 'bande')
    a.bloc(v, (0, 66.4, -2.4), (6.2, 1.2, 6.2), 'bande')
    a.bloc(v, (0, 64.6, -7.6), (8.8, 1.3, 0.9), 'fer')
    for s in (1, -1):
        for k in range(3):
            a.toile(v, [P(s, *haut[k]), P(s, *bas[k]), P(s, *bas[k + 1]), P(s, *haut[k + 1])], 'voile', veines=[0, 90, -2], libre=(1,))
        a.toile(v, [P(s, 1.6, 65.4, -8.2), P(s, 5.6, 53, -9.6), P(s, 7, 52, -7.6), P(s, 4.4, 65.2, -7)], 'voile', veines=[0, 90, -6], libre=(1,))
    # aureole : cotes humaines dressees, un cierge sur trois
    u = 'aureole'
    a.os(u, h, [0, 61, 3])
    for k in range(13):
        g = math.radians(-108 + k * 18)
        dx, dy = math.sin(g), math.cos(g)
        p0 = [dx * 5.4, 61 + dy * 5.4, 3.4]
        L = 12.5 if k % 3 == 0 else 8.4
        if k % 3 == 0:
            q = a.corne(u, p0, (dx, dy, 0.12), L * 0.72, 1.9, 'os', (0, 0, -0.04), n=4, fin=0.6)
            a.bloc(u, (q[0], q[1] + 0.4, q[2]), (2.4, 0.8, 2.4), 'bronze')
            a.bloc(u, (q[0], q[1] + 2.2, q[2]), (1.4, 3.2, 1.4), 'cire')
            a.bloc(u, (q[0] + 0.5, q[1] + 0.2, q[2] - 0.7), (0.6, 2.2, 0.5), 'cire')
            a.bloc(u, (q[0], q[1] + 4.7, q[2]), (0.8, 1.7, 0.8), 'flamme', (0, 45, 0))
        else:
            a.corne(u, p0, (dx, dy, 0.12), L, 1.6, 'os' if k % 2 else 'os_s', (dy * 0.05, -dx * 0.05, 0), n=5)
    for k in range(12):
        g0, g1 = math.radians(-108 + k * 18), math.radians(-90 + k * 18)
        a.poutre(u, [math.sin(g0) * 6, 61 + math.cos(g0) * 6, 3.4], [math.sin(g1) * 6, 61 + math.cos(g1) * 6, 3.4], 1.1, 1.5, 'fer', rab=0.2)


def bras_priant(a, s):
    b, v = 'bras_' + cote(s), 'avbras_' + cote(s)
    E, C, W = P(s, 5.6, 48, -1.6), P(s, 8.6, 39.4, -3.6), P(s, 2.6, 41, -12)
    a.os(b, 'torse', E)
    a.membre(b, [E, C], [(3, 3.2), (2.2, 2.4)], 'peau')
    a.toile(b, [P(s, 5.6, 50, -3.4), P(s, 9.6, 38, -5.4), P(s, 9.6, 37, -0.4), P(s, 6.4, 50, 1)], 'robe_s', veines=P(s, 6, 80, -1), libre=(1,))
    a.os(v, b, C)
    a.membre(v, [C, entre(C, W, 0.4), W], [(2.4, 2.4), (2.4, 2.6), (1.4, 1.5)], 'peau')
    a.toile(v, [P(s, 8.6, 41, -3.6), P(s, 4, 42.4, -10.4), P(s, 5.4, 31, -9), P(s, 9.4, 26, -4)], 'robe', veines=P(s, 7, 70, -6), libre=(2,))
    a.cote(v, s, (2.2, 41.6, -13), (1.4, 3, 2.4), 'peau', (-10, 20, 0))
    for k in range(4):
        g = P(s, 1.7 - k * 0.1, 40.4 + k * 1.0, -13.6)
        a.poutre(v, g, P(s, 0.3, 40.8 + k * 1.0, -15.8 + k * 0.2), 0.7, 0.8, 'peau', rab=0.2)
        a.corne(v, P(s, 0.3, 40.8 + k * 1.0, -15.8 + k * 0.2), (s * -0.9, 0.2, -0.4), 1.8, 0.6, 'griffe_r', n=2)


def grand_bras(a, s):
    """Seconde paire : bras demesures qui sortent du dos, doigts en aiguilles d'ou pendent des fils de sang."""
    b, v, mn = 'long_' + cote(s), 'avlong_' + cote(s), 'main_' + cote(s)
    E, C, W = P(s, 4.6, 47, 2.4), P(s, 17, 55.4, 6), P(s, 25, 41, -4)
    a.os(b, 'torse', E)
    a.membre(b, [E, entre(E, C, 0.5), C], [(3, 3.2), (2.6, 3), (2, 2.2)], 'peau_s')
    a.toile(b, [entre(E, C, 0.15), entre(E, C, 0.9), P(s, 16, 37, 8), P(s, 8, 33, 5.6)], 'robe_s', veines=P(s, 11, 90, 4), libre=(1, 2))
    a.os(v, b, C)
    a.corne(v, C, (s * 0.3, 1, 0.5), 4.6, 1.8, 'os_s', n=3)
    a.membre(v, [C, entre(C, W, 0.45), W], [(2.2, 2.4), (2.4, 2.6), (1.4, 1.6)], 'peau_s')
    a.bloc(v, entre(C, W, 0.8), (2.6, 2.6, 2.6), 'bande', (30, 20, s * 30))
    a.os(mn, v, W)
    a.cote(mn, s, (25.4, 39.8, -5), (3.4, 3, 2.6), 'peau_s', (-30, 0, 20))
    for k in range(4):
        x = 23.9 + k * 1.15
        m = P(s, x + (k - 1.5) * 0.9, 37.6 + (k in (1, 2)) * 0.6, -9.4)
        q = P(s, x + (k - 1.5) * 1.6, 31 - (k in (1, 2)) * 1.4, -12.4)
        a.membre(mn, [P(s, x, 39.4, -5.8), m, q], [(1.2, 1.2), (1, 1), (0.7, 0.7)], 'peau_s', rab=0.25)
        a.corne(mn, q, (s * (k - 1.5) * 0.08, -1, -0.1), 5.4, 0.8, 'griffe', n=3)
        L = (5, 9, 7, 3.6)[k]
        a.bloc(mn, (q[0] + s * (k - 1.5) * 0.4, q[1] - 5.2 - L / 2, q[2] - 0.5), (0.3, L, 0.3), 'sang')
        a.bloc(mn, (q[0] + s * (k - 1.5) * 0.4, q[1] - 5.4 - L, q[2] - 0.5), (0.9, 1.3, 0.9), 'sang', (0, 45, 0))
    a.membre(mn, [P(s, 24, 39.6, -5), P(s, 21.6, 36.6, -8)], [(1.2, 1.2), (0.8, 0.8)], 'peau_s')
    a.corne(mn, P(s, 21.6, 36.6, -8), (s * -0.2, -1, -0.3), 4, 0.8, 'griffe', n=3)


def build():
    a = Sang('pleureuse')
    a.os('root', None, [0, 0, 0])
    a.os('bassin', 'root', [0, 32, 0])
    b = 'bassin'
    a.bloc(b, (0, 32.4, 0), (6.6, 4, 4.4), 'peau')
    # echine nue qui pend, avec racines de sang
    ech = [[0, 31, 1], [0, 24, 2.4], [0, 17, 1.6], [0, 11, -1], [0, 6, -2]]
    a.os('echine', b, [0, 30, 1])
    a.os('echine2', 'echine', [0, 17, 1.6])
    for k in range(12):
        i, u = min(3, k // 3), (k % 3) / 3.0
        q = entre(ech[i], ech[i + 1], u)
        o = 'echine' if k < 6 else 'echine2'
        e = 3.4 - k * 0.19
        a.bloc(o, q, (e, 1.6, e), 'os' if k % 2 else 'os_s', (-10 + k * 2, 0, 0))
        a.corne(o, [0, q[1], q[2] + 1], (0, -0.35, 1), 2.6 - k * 0.1, 1.1, 'os_s', n=2)
        if k in (1, 3, 5):
            for s in (1, -1):
                a.membre(o, [P(s, 1.2, q[1], q[2]), P(s, 4.2 - k * 0.4, q[1] - 1.6, q[2] - 1.6), P(s, 3.2 - k * 0.4, q[1] - 3.4, q[2] - 3.6)], [(1.1, 1.1), (0.9, 0.9), (0.5, 0.5)], 'os_s')
    for k, (x, z, L) in enumerate(((1.4, 0, 13), (-1.6, 1, 16), (0.6, 2.4, 10), (-0.6, -1.4, 18))):
        a.corne('echine', [x, 27, z], (x * 0.06, -1, 0), L, 0.9, 'chair', ((-1) ** k * 0.05, 0, 0.04), n=5, bout='sang')
    a.corne('echine2', [0, 6, -2], (0, -1, -0.2), 4.6, 1.6, 'os', (0, 0, -0.1), n=4)
    # suaire : deux epaisseurs de lambeaux inegaux
    for rang, (r0, r1, y0, ls, mat) in enumerate(((3.0, 9.0, 33.4, (25, 21, 27, 19, 24, 28, 20, 26), 'robe_s'), (3.9, 12.4, 34.6, (15, 21, 12, 17, 22, 13, 19, 16), 'robe'))):
        n = 8
        for k in range(n):
            g0, g1 = math.radians(k * 45 + rang * 22), math.radians(k * 45 + 49 + rang * 22)
            if rang and abs((k * 45 + 46 + 180) % 360 - 180) > 150:                    # le devant reste entrouvert sur l'echine
                continue
            L = ls[k]
            c = lambda g, r, y: [math.sin(g) * r, y, math.cos(g) * r * 0.86]
            nom = 'pan%d%d' % (rang, k)
            gm = (g0 + g1) / 2
            a.os(nom, b, c(gm, r0, y0))
            a.toile(nom, [c(g0, r0, y0), c(g0, r1 * 0.94, y0 - L * 0.92), c(gm, r1 * 1.05, y0 - L * 1.1), c(g1, r1 * 0.94, y0 - L * 0.9), c(g1, r0, y0)], mat, veines=[0, 70, 0], libre=(1, 2))
    a.bloc(b, (0, 34.4, 0), (7.6, 1.8, 5.6), 'bande', (0, 0, -3))
    a.chaine(b, [2.4, 34, -3.2], (0.12, -1, -0.12), 7, 0.9, 'fer')                          # chapelet : maillons et petit crane
    a.bloc(b, (3.7, 23.2, -4.6), (2.4, 2.4, 2.4), 'os', (0, 16, 0))
    a.bloc(b, (3.6, 23.2, -5.8), (1.6, 0.8, 0.4), 'vide', (0, 16, 0))
    # torse decharne, bandeau de linceul, cage thoracique visible
    a.os('torse', b, [0, 34, 0])
    t = 'torse'
    a.membre(t, [[0, 33, 0.4], [0, 39, 0.6], [0, 44, -0.4]], [(5, 3.6), (4.4, 3.4), (6.4, 4.6)], 'peau')
    a.bloc(t, (0, 46.4, -1), (9.4, 6.4, 5.4), 'peau', (8, 0, 0))
    a.bloc(t, (0, 44.4, -1.3), (9.0, 2.6, 6.0), 'bande', (8, 0, 4))
    a.bloc(t, (0, 42.2, -0.6), (7.6, 1.6, 5.4), 'bande', (4, 0, -5))
    for s in (1, -1):
        a.poutre(t, P(s, 0.8, 49.2, -4), P(s, 5.8, 50, -2), 1.1, 1.1, 'os_s', rab=0.2)
        for k in range(3):
            a.poutre(t, P(s, 0.6, 40.4 - k * 1.7, -2.0), P(s, 2.6, 39.8 - k * 1.7, -0.4), 0.8, 0.9, 'os_s', rab=0.2)
        a.cote(t, s, (6.0, 49.6, -1), (4.0, 2.6, 4.6), 'bande', (0, 0, -24))
        bras_priant(a, s)
        grand_bras(a, s)
    # calice
    a.os('calice', t, [0, 42, -16])
    c = 'calice'
    a.bloc(c, (0, 38.4, -16), (3.4, 0.9, 3.4), 'bronze', (0, 45, 0))
    a.bloc(c, (0, 40.4, -16), (1.1, 3.4, 1.1), 'bronze')
    a.bloc(c, (0, 43.4, -16), (3.6, 2.8, 3.6), 'bronze')
    a.bloc(c, (0, 45.2, -16), (4.6, 1.2, 4.6), 'bronze')
    a.bloc(c, (0, 45.7, -16), (3.6, 0.8, 3.6), 'sang')
    a.bloc(c, (1.4, 43.6, -18), (0.5, 3.4, 0.3), 'sang')
    tete(a)
    return a.echelle(1.0)


def deux(p, nom, v):
    p[nom + '_l'] = v
    p[nom + '_r'] = (v[0], -v[1], -v[2], -v[3], v[4], v[5])
    return p


PRIE = {'cou': (-8, 0, 0, 0, 0, 0), 'tete': (-6, 0, 5, 0, 0, 0)}
RITE = {'langue': (0, 0, 0, 0, 0, -6), 'torse': (8, 0, 0, 0, 0, 0), 'tete': (6, 0, 0, 0, 0, 0)}
deux(RITE, 'visage', (0, -66, 0, 0.6, 0, -0.6)); deux(RITE, 'long', (0, 0, 24, 0, 0, 0)); deux(RITE, 'avlong', (54, 0, 20, 0, 0, 0)); deux(RITE, 'main', (30, 0, 0, 0, 0, 0))
FRAPPE = {'langue': (0, 0, 0, 0, 0, -6), 'root': (-14, 0, 0, 0, 0, 0), 'torse': (-10, -14, 0, 0, 0, 0), 'tete': (14, 10, 0, 0, 0, 0), 'long_l': (30, 0, 34, 0, 0, 0), 'avlong_l': (70, 0, 0, 0, 0, 0),
          'long_r': (-20, 20, 0, 0, 0, 0), 'avlong_r': (50, 0, 0, 0, 0, 0), 'echine': (-14, 0, 0, 0, 0, 0), 'echine2': (-20, 0, 0, 0, 0, 0)}
deux(FRAPPE, 'visage', (0, -52, 0, 0.6, 0, -0.6))


def vues():
    m = build()
    N = ()
    return ([('La Pleureuse', m, PAL, 2, PRIE, N, 30, -6), ('face', m, PAL, 2, None, N, 0, -2), ('dos', m, PAL, 2, None, N, 150, -8),
             ('le masque s\'ouvre : rituel de sang', m, PAL, 2, RITE, N, 20, -2), ('coup de griffes', m, PAL, 2, FRAPPE, N, 46, -6),
             ('le visage de près', m, PAL, 2, PRIE, ('echine', 'pan', 'long', 'bassin_', 'aureole'), 24, -2)], (680, 760), 3)
