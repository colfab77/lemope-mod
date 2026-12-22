"""La Matriarche : araignee geante (idee 37). La vaincre donne un oeuf, pour elever la sienne.

Chitine noire vernie, plaques d'os sur le dos qui dessinent un crane, venin violet qui luit entre les plaques,
huit pattes en lames qui montent bien au-dessus du corps avant de piquer le sol.
"""
import math
from formes_bestiaire import Atelier, P, cote

NOIRE = {
    'chit': ('chitine', (50, 44, 62), {'ton2': (30, 26, 40)}),
    'chit_s': ('chitine', (32, 28, 42), {'ton2': (20, 17, 28)}),
    'joint': ('peau', (92, 48, 92), {'ton2': (70, 34, 74)}),
    'os': ('os', (216, 206, 184), {'ton2': (176, 160, 136)}),
    'soie': ('poil', (108, 96, 120), {'ton2': (86, 74, 100)}),
    'venin': ('lueur', (206, 92, 255)),
    'oeil': ('oeil', (232, 150, 255)),
    'croc': ('corne', (26, 20, 30)),
    'vide': ('uni', (14, 10, 20)),
    'fil': ('poil', (222, 220, 228), {'ton2': (196, 194, 206)}),
    'cuir': ('cuir', (92, 58, 40), {'ton2': (122, 84, 58)}),
    'or': ('metal', (196, 150, 70), {'ton2': (150, 104, 48)}),
    'tapis': ('tissu', (92, 34, 110), {'galon': (206, 160, 80)}),
}
FORET = dict(NOIRE)
FORET.update({
    'chit': ('chitine', (74, 62, 44), {'ton2': (46, 38, 28)}), 'chit_s': ('chitine', (48, 42, 32), {'ton2': (32, 27, 22)}),
    'joint': ('peau', (86, 104, 48), {'ton2': (66, 84, 38)}), 'soie': ('poil', (116, 122, 74), {'ton2': (92, 100, 58)}),
    'venin': ('lueur', (150, 255, 70)), 'oeil': ('oeil', (214, 255, 130)),
})
BLANCHE = dict(NOIRE)
BLANCHE.update({
    'chit': ('chitine', (206, 204, 214), {'ton2': (160, 158, 176)}), 'chit_s': ('chitine', (150, 148, 166), {'ton2': (112, 110, 130)}),
    'joint': ('peau', (150, 60, 74), {'ton2': (122, 44, 58)}), 'soie': ('poil', (238, 236, 242), {'ton2': (212, 208, 222)}),
    'os': ('os', (58, 48, 60), {'ton2': (40, 32, 44)}), 'croc': ('corne', (70, 26, 38)),
    'venin': ('lueur', (255, 60, 90)), 'oeil': ('oeil', (255, 120, 140)),
})


def patte(a, s, i):
    """Patte i (0 avant .. 3 arriere) : hanche, cuisse qui monte, tibia qui redescend, pointe."""
    ang = (-56, -22, 10, 40)[i]
    hx, hz = 8, (-17, -11, -5, 1)[i]
    ga = math.radians(ang)
    dx, dz = math.cos(ga), math.sin(ga)
    r1, r2 = (21, 23, 23, 25)[i], (19, 21, 21, 23)[i]
    h1 = (44, 38, 38, 46)[i]
    n1, n2, n3 = ['%s%d_%s' % (n, i + 1, cote(s)) for n in ('hanche', 'jambe', 'pointe')]
    A = P(s, hx, 23, hz)
    B = P(s, hx + dx * r1, h1, hz + dz * r1)
    C = P(s, hx + dx * (r1 + r2), 19, hz + dz * (r1 + r2))
    D = P(s, hx + dx * (r1 + r2 + 7), 0.5, hz + dz * (r1 + r2 + 7))
    a.os(n1, 'corps', A)
    m = [A[j] + (B[j] - A[j]) * 0.3 for j in range(3)]
    a.poutre(n1, A, m, 7, 7, 'joint', rab=0.6)
    a.poutre(n1, m, B, 5.8, 7.6, 'chit', rab=0.6)
    e = [m[j] + (B[j] - m[j]) * 0.15 for j in range(3)]
    f = [m[j] + (B[j] - m[j]) * 0.85 for j in range(3)]
    a.poutre(n1, [e[0], e[1] + 3.4, e[2]], [f[0], f[1] + 3.4, f[2]], 3.6, 4.4, 'os')   # crete d'os
    a.corne(n1, [B[0], B[1], B[2]], (s * dx * 0.25, 1, dz * 0.25), 9, 4, 'os', (0, 0, 0), n=3)
    a.os(n2, n1, B)
    a.bloc(n2, B, (6, 6, 6), 'joint', (0, -ang, 0))
    a.poutre(n2, B, C, 4.2, 5.6, 'chit', rab=0.6)
    for k in range(3):                                                                 # soies raides
        q = [B[j] + (C[j] - B[j]) * (0.25 + k * 0.24) for j in range(3)]
        a.meche(n2, q, (s * dx, 0.25, dz), 8 - k, 3, 'soie', ep=1.4)
    a.os(n3, n2, C)
    a.bloc(n3, C, (5.6, 5.6, 5.6), 'joint', (0, -ang, 0))
    q = [C[j] + (D[j] - C[j]) * 0.45 for j in range(3)]
    a.poutre(n3, C, q, 3.8, 4.8, 'chit_s', rab=0.4)
    a.corne(n3, q, [D[j] - q[j] for j in range(3)], math.sqrt(sum((D[j] - q[j]) ** 2 for j in range(3))), 3.6, 'croc', n=3, fin=0.35)


def build(selle=False):
    a = Atelier('matriarche')
    a.os('root', None, [0, 0, 0])
    a.os('corps', 'root', [0, 24, -4])
    c = 'corps'
    # cephalothorax en plaques
    a.bloc(c, (0, 23, -8), (20, 11, 25), 'chit_s')
    a.bloc(c, (0, 29.4, -8), (17, 5, 22), 'chit', (-4, 0, 0))
    a.bloc(c, (0, 32.4, -5), (11, 4, 14), 'chit', (6, 0, 0))
    a.paire(c, (8.4, 29.6, -8), (5, 4, 19), 'os', (0, 0, -24))
    if not selle:
        for k in range(3):
            a.corne(c, [0, 33.6, -9 + k * 5], (0, 1, 0.7), 9 + k * 1.4, 3.6, 'os', (0, 0, 0.08), n=3)
    # tete : casque de chitine, huit yeux, crochets
    a.os('tete', c, [0, 25, -20])
    h = 'tete'
    a.bloc(h, (0, 25.4, -24), (15, 11, 11), 'chit')
    a.bloc(h, (0, 31.2, -24), (12, 3, 10), 'os', (8, 0, 0))
    a.bloc(h, (0, 28.4, -30), (4, 5.4, 2), 'os', (14, 0, 0))
    for s in (1, -1):
        a.cote(h, s, (4.2, 27.4, -29.8), (3.6, 3.6, 1.2), 'oeil', (0, 0, 10))
        a.cote(h, s, (2.2, 23.6, -29.8), (1.9, 1.9, 1), 'oeil')
        a.cote(h, s, (7.7, 28.6, -26.6), (1, 2.6, 2.6), 'oeil', (20, 0, 0))
        a.cote(h, s, (7.7, 25.2, -27.4), (1, 1.8, 1.8), 'oeil')
        a.corne(h, P(s, 6, 31, -24), (s * 0.5, 0.8, 0.8), 13, 3.8, 'os', (s * 0.05, 0.06, -0.12), n=4)
        k = 'croc_' + cote(s)
        a.os(k, h, P(s, 3.6, 21, -28))
        a.cote(k, s, (3.8, 19.6, -30.4), (5.6, 8.4, 6.4), 'chit', (-18, 0, 0))
        a.cote(k, s, (3.8, 21.6, -34), (4, 5, 1.6), 'os', (-18, 0, 0))
        q = a.corne(k, P(s, 4.2, 16, -32), (s * 0.12, -1, -0.35), 10, 4, 'croc', (s * -0.1, 0, 0.26), n=4, bout='venin')
        g = 'palpe_' + cote(s)
        a.os(g, h, P(s, 7.6, 22, -27))
        a.poutre(g, P(s, 7.6, 22, -27), P(s, 11, 25, -36), 3.2, 3.6, 'chit_s', rab=0.4)
        a.poutre(g, P(s, 11, 25, -36), P(s, 10, 14, -41), 2.8, 3, 'chit_s', rab=0.4)
        a.corne(g, P(s, 10, 14, -41), (s * -0.1, -1, -0.1), 5, 2.4, 'os', n=2)
    # abdomen : gros bouclier, crane d'os, venin entre les plaques
    a.os('abdomen', c, [0, 26, 5], (-20, 0, 0))
    b = 'abdomen'
    a.bloc(b, (0, 26, 6), (8, 7, 8), 'joint')
    a.bloc(b, (0, 28, 22), (27, 22, 27), 'chit_s')
    a.bloc(b, (0, 28, 22), (31, 14, 21), 'chit_s')
    a.bloc(b, (0, 28, 37), (17, 14, 7), 'chit_s')
    a.bloc(b, (0, 38.4, 21), (25.6, 1.6, 28), 'venin')
    for k in range(4):                                                                 # tuiles de chitine
        w = (22, 27, 25, 18)[k]
        a.bloc(b, (0, 40 - (k == 3) * 1.6, 11.4 + k * 7), (w, 4, 6.2), 'chit', (6 - k * 5, 0, 0))
        a.paire(b, (w / 2.0 + 1.4, 35.4, 11.8 + k * 6.8), (4, 8.4, 5.6), 'chit', (0, 0, -20))
    # le crane d'os sur le dos (front, orbites, dents)
    a.bloc(b, (0, 42.6, 17), (15, 2.4, 11), 'os', (4, 0, 0))
    a.bloc(b, (0, 42.0, 26), (9, 2.4, 8), 'os', (-4, 0, 0))
    a.paire(b, (3.8, 43.7, 18.6), (4, 0.8, 4.4), 'venin', (4, 12, 0))
    a.bloc(b, (0, 43.3, 23.6), (2, 0.8, 2.8), 'vide')
    for x in (-3.4, -1.15, 1.15, 3.4):
        a.bloc(b, (x, 41.6, 31), (1.7, 2.0, 3.6), 'os', (-6, 0, 0))
    for s in (1, -1):
        for k in range(4):
            a.corne(b, P(s, 13.6 - (k == 3) * 2.4, 36, 12.6 + k * 6.8), (s * 1, 0.55, 0.45), 11 - k, 4, 'os', (0, 0.1, 0.06), n=3)
        for k in range(3):
            a.cote(b, s, (15.7, 27, 14 + k * 6.6), (0.8, 7, 2.4), 'venin', (18, 0, 0))
        a.corne(b, P(s, 2.6, 25, 39), (s * 0.3, -0.3, 1), 6, 3, 'chit', n=2)             # filieres
        for k in range(4):
            a.meche(b, P(s, 6 + k * 2.4, 18.6, 12 + k * 6), (s * 0.3, -1, 0.5), 7, 5, 'soie', ep=2)
    a.corne(b, [0, 32, 38], (0, 0.4, 1), 9, 5, 'os', (0, 0.12, 0), n=3)
    for q in a.m.by_name[b].cubes:                                                  # abdomen agrandi autour de son attache
        o = (0, 26, 5)
        q.origin = [o[i] + (q.origin[i] - o[i]) * 1.25 for i in range(3)]
        q.size = [x * 1.25 for x in q.size]
        if q.pivot:
            q.pivot = [o[i] + (q.pivot[i] - o[i]) * 1.25 for i in range(3)]
    for s in (1, -1):
        for i in range(4):
            patte(a, s, i)
    if selle:
        a.os('selle', c, [0, 34, -4])
        a.bloc('selle', (0, 34.6, -5), (15, 1.6, 17), 'tapis', (4, 0, 0))
        a.bloc('selle', (0, 36.2, -4), (10, 2.8, 11), 'cuir')
        a.bloc('selle', (0, 39.4, 2.4), (10.6, 7, 2.6), 'cuir', (-14, 0, 0))
        a.bloc('selle', (0, 43, 3.4), (11.6, 1.6, 3), 'or', (-14, 0, 0))
        a.bloc('selle', (0, 39, -9.6), (3, 4, 3), 'or')
        a.paire('selle', (8.6, 30, -5), (1.4, 10, 11), 'tapis', (0, 0, 10))
    return a.echelle(1.12)


def oeuf():
    """L'oeuf laisse par la Matriarche : coquille noire dans un nid de soie, venin qui pulse dans les fentes."""
    a = Atelier('oeuf_matriarche')
    a.os('root', None, [0, 0, 0])
    r = 'root'
    for y, e, h in ((2, 6.4, 3), (5, 8.6, 4), (8.6, 8.8, 4), (12, 7.0, 3.4), (14.6, 4.6, 2.4)):
        a.bloc(r, (0, y, 0), (e, h, e), 'chit')
        a.bloc(r, (0, y, 0), (e * 0.94, h - 0.2, e * 0.94), 'chit_s', (0, 45, 0))
    a.bloc(r, (0, 16.2, 0), (2.4, 1.4, 2.4), 'chit_s')
    for k in range(4):
        g = math.radians(90 * k)
        dx, dz = math.sin(g), math.cos(g)
        t = [(dx * 4.6 + dz * u, y, dz * 4.6 - dx * u) for u, y in ((-1.6, 4), (0.8, 7), (-0.8, 10), (1.0, 12.6))]
        for p, q in zip(t, t[1:]):                                                     # fentes de venin en eclair
            a.poutre(r, p, q, 0.9, 0.9, 'venin', rab=0.2)
        g += math.radians(45)
        dx, dz = math.sin(g), math.cos(g)
        a.poutre(r, [dx * 4.6, 2, dz * 4.6], [dx * 5.4, 7.6, dz * 5.4], 2, 1.2, 'os')  # griffes d'os qui tiennent l'oeuf
        a.corne(r, [dx * 5.4, 7.4, dz * 5.4], (-dx * 0.25, 1, -dz * 0.25), 5, 1.7, 'os', (-dx * 0.16, 0, -dz * 0.16), n=3)
    for k in range(9):                                                                 # nid de soie
        g = math.radians(40 * k + 10)
        a.meche(r, [math.sin(g) * 3, 1.2, math.cos(g) * 3], (math.sin(g), -0.06, math.cos(g)), 7 + (k % 3) * 2, 3.6, 'fil', ep=1.2)
    for y, inc in ((4.4, 12), (9.6, -16)):
        for k in range(8):
            u, w = math.radians(45 * k), math.radians(45 * k + 45)
            f = lambda q: [math.sin(q) * 5.0, y + math.sin(q + inc) * 1.2, math.cos(q) * 5.0]
            a.poutre(r, f(u), f(w), 0.5, 0.8, 'fil', rab=0.1)
    return a.m


CABRE = {'corps': (22, 0, 0, 0, 5, 0), 'abdomen': (4, 0, 0, 0, 0, 0), 'hanche1_l': (30, 0, 26, 0, 0, 0), 'hanche1_r': (30, 0, -26, 0, 0, 0),
         'jambe1_l': (30, 0, 26, 0, 0, 0), 'jambe1_r': (30, 0, -26, 0, 0, 0), 'hanche4_l': (-14, 0, 8, 0, 0, 0), 'hanche4_r': (-14, 0, -8, 0, 0, 0),
         'hanche2_l': (0, 0, 10, 0, 0, 0), 'hanche2_r': (0, 0, -10, 0, 0, 0), 'croc_l': (30, 0, 14, 0, 0, 0), 'croc_r': (30, 0, -14, 0, 0, 0)}


def vues():
    m = build()
    return ([('La Matriarche', m, NOIRE, 1, None, 34, -14), ('profil', m, NOIRE, 1, None, 90, -6), ('dos', m, NOIRE, 1, None, 150, -34),
             ('se cabre', m, NOIRE, 1, CABRE, 30, -4), ('variante des forêts', m, FORET, 1, None, -34, -14), ('variante blanche', m, BLANCHE, 1, None, -34, -14),
             ('la vôtre, avec selle', build(True), NOIRE, 1, None, 40, -18), ("l'œuf", oeuf(), NOIRE, 2, None, 30, -20)], (620, 540), 4)
