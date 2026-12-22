"""Fenrir, le loup enchaine : boss legendaire (idee 33).

Pour qu'on ne le confonde jamais avec le Volf (loup sombre AILE) : pas d'ailes, deux fois plus grand, pelage noir a criniere
blanche herissee, runes d'or qui brulent dans la chair, entraves brisees et chaines de Gleipnir qui trainent,
masque d'os sur le crane, et l'epee de Tyr restee plantee dans l'epaule.
"""
import math
from formes_bestiaire import Atelier, P, cote

PAL = {
    'poil': ('poil', (66, 66, 80), {'ton2': (52, 51, 64)}),
    'poil_s': ('poil', (38, 37, 48), {'ton2': (29, 28, 38)}),
    'crin': ('poil', (188, 192, 204), {'ton2': (166, 171, 187)}),
    'crin_s': ('poil', (112, 116, 134), {'ton2': (98, 101, 119)}),
    'os': ('os', (214, 203, 176), {'ton2': (170, 152, 120)}),
    'dent': ('corne', (236, 228, 204)),
    'griffe': ('corne', (26, 23, 30)),
    'truffe': ('uni', (18, 16, 22)),
    'gueule': ('gueule', (122, 26, 34)),
    'fer': ('metal', (92, 94, 106), {'ton2': (112, 70, 46)}),
    'or': ('metal', (204, 152, 58), {'ton2': (140, 92, 40)}),
    'rune': ('lueur', (255, 170, 44)),
    'oeil': ('oeil', (255, 196, 60)),
    'lame': ('metal', (188, 200, 214), {'ton2': (140, 150, 168)}),
    'cuir': ('cuir', (74, 46, 34), {'ton2': (128, 92, 62)}),
}


def patte_avant(a, s):
    e, v, mn = 'epaule_' + cote(s), 'avpatte_' + cote(s), 'main_' + cote(s)
    a.os(e, 'corps', P(s, 10, 48, -20))
    a.cote(e, s, (12, 45, -19), (11, 25, 17), 'poil', (10, 0, -4))
    a.cote(e, s, (12.5, 33, -17), (9, 14, 12), 'poil', (-8, 0, 0))
    for k in range(3):
        a.meche(e, P(s, 14.5, 38 - k * 4, -11 + k), (s * 0.3, -0.7, 0.8), 9, 6, 'poil_s', roll=20)
    # rune gravee dans l'epaule
    for (dx, dy, dz, sy, sz, r) in ((0, 0, 0, 13, 1.8, 0), (0, 3.6, 3.0, 1.8, 7, 38), (0, -0.6, 3.0, 1.8, 7, 38)):
        a.cote(e, s, (17.5 - (dy - 2) * 0.03, 46 + dy, -21 + dz), (1.0, sy, sz), 'rune', (r + 10, 0, -4))
    a.os(v, e, P(s, 12.5, 28, -16))
    a.cote(v, s, (12.5, 19, -17), (7.5, 21, 8.5), 'poil_s', (4, 0, 0))
    a.meche(v, P(s, 13, 24, -13), (0, -0.6, 0.9), 8, 5, 'poil_s')
    # entrave brisee et bout de chaine
    a.cote(v, s, (12.5, 13, -17.4), (10.5, 5, 11.5), 'fer', (4, 0, 0))
    a.cote(v, s, (12.5, 13, -17.4), (11.1, 1.2, 12.1), 'rune', (4, 0, 0))
    a.cote(v, s, (18.6, 13, -17.4), (2.4, 4, 4), 'fer')
    a.chaine(v, P(s, 19.4, 12, -17.4), (s * 0.25, -1, 0.12), 3 if s > 0 else 5, 2.4 if s > 0 else 1.6, 'fer')
    a.os(mn, v, P(s, 12.5, 7, -18))
    a.cote(mn, s, (12.5, 3.6, -20), (11, 7.2, 13), 'poil')
    for k in range(3):
        x = 9 + k * 3.5
        a.cote(mn, s, (x, 2.4, -27), (3.3, 4.8, 4), 'poil_s')
        a.corne(mn, P(s, x, 2.6, -28.6), (0, -0.25, -1), 5.4, 2.4, 'griffe', (0, -0.16, 0), n=3)


def patte_arriere(a, s):
    c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
    a.os(c, 'corps', P(s, 9, 44, 24))
    a.cote(c, s, (11, 38, 24), (10, 24, 19), 'poil', (-14, 0, -3))
    a.cote(c, s, (11.4, 29, 19), (8.6, 14, 12), 'poil', (-24, 0, 0))
    a.meche(c, P(s, 14, 34, 32), (s * 0.2, -0.8, 0.7), 10, 7, 'poil_s')
    a.meche(c, P(s, 13, 28, 27), (s * 0.2, -0.8, 0.8), 9, 6, 'poil_s')
    for (dy, dz, sy, sz, r) in ((0, 0, 11, 1.8, -14), (2.6, 3, 1.8, 6, -40), (-2.6, -3, 1.8, 6, -40)):
        a.cote(c, s, (16.5, 40 + dy, 25 + dz), (0.9, sy, sz), 'rune', (r, 0, -3))
    a.os(t, c, P(s, 11.4, 23, 17))
    a.cote(t, s, (11.4, 19, 23), (6.6, 8, 19), 'poil_s', (30, 0, 0))
    a.meche(t, P(s, 11.4, 17, 31), (0, 0.1, 1), 6, 4.5, 'poil_s')
    a.os(p, t, P(s, 11.4, 15, 30))
    a.cote(p, s, (11.4, 9.5, 28.6), (6, 15, 6.4), 'poil_s', (10, 0, 0))
    a.cote(p, s, (11.4, 3, 24), (9.4, 6, 12), 'poil')
    for k in range(3):
        x = 8.4 + k * 3
        a.cote(p, s, (x, 2, 17.6), (2.8, 4, 3.4), 'poil_s')
        a.corne(p, P(s, x, 2.2, 16.4), (0, -0.25, -1), 4.4, 2.1, 'griffe', (0, -0.16, 0), n=3)


def tete(a):
    a.os('cou', 'corps', [0, 54, -26], (0, 0, 0))
    c = 'cou'
    a.bloc(c, (0, 56, -31), (18, 22, 20), 'poil', (24, 0, 0))
    a.bloc(c, (0, 46, -33), (13, 14, 14), 'crin_s', (24, 0, 0))
    # collier brise de Gleipnir
    a.bloc(c, (0, 58, -36), (21, 24, 4.5), 'fer', (24, 0, 0))
    a.bloc(c, (0, 58, -36.2), (21.8, 24.8, 1.3), 'rune', (24, 0, 0))
    a.bloc(c, (0, 45.6, -42), (6, 5, 4), 'fer', (24, 0, 0))
    a.chaine(c, [0, 43, -42], (0.05, -1, 0.1), 7, 2.4, 'fer')
    # criniere blanche herissee : trois couronnes de grandes meches couchees vers l'arriere
    for rang, (z, y, L, l, inc) in enumerate(((-33, 56, 17, 8.5, 0.75), (-25, 55, 20, 9.5, 0.62), (-17, 53, 19, 9.0, 0.5))):
        for k, ang in enumerate((0, 32, 62, 94, 124)):
            g = math.radians(ang)
            for s in ((1,) if ang == 0 else (1, -1)):
                rx, ry = 9.5 * math.sin(g), 11 * math.cos(g)
                d = (s * math.sin(g) * inc, math.cos(g) * inc + 0.05, 0.9)
                LL = L * (1.15 if ang < 40 else 0.9)
                a.meche(c, [s * rx, y + ry * 0.92, z - 2], d, LL, l, 'crin' if (k + rang) % 3 else 'crin_s', ep=3.4,
                        roll=-s * ang)
    # ---------------------------------------------------------------- tete en coin
    a.os('tete', c, [0, 62, -40])
    h = 'tete'
    a.bloc(h, (0, 64, -46), (17, 14, 15), 'poil')
    a.bloc(h, (0, 62, -58), (11, 8.4, 16), 'poil', (6, 0, 0))
    a.bloc(h, (0, 66.0, -57), (6, 2.4, 17), 'poil_s', (13, 0, 0))
    a.bloc(h, (0, 63.2, -66.4), (6.4, 4.4, 3), 'truffe')
    # masque d'os : arcades en V, arete du front, cornes courtes
    a.bloc(h, (0, 71.6, -47), (6.4, 2.4, 16), 'os', (10, 0, 0))
    a.bloc(h, (0, 69.6, -55.5), (4.4, 2.0, 9), 'os', (22, 0, 0))
    a.bloc(h, (0, 71.4, -51.4), (1.6, 2.0, 6.5), 'rune', (14, 0, 0))
    for s in (1, -1):
        a.cote(h, s, (5.6, 69.4, -51.6), (9.6, 3.0, 6.4), 'os', (12, 14, 22))
        a.cote(h, s, (5.6, 66.4, -53.6), (4.8, 2.4, 1.6), 'oeil', (0, -10, 16))
        a.cote(h, s, (5.8, 64.4, -53.4), (5.6, 2.0, 1.6), 'poil_s', (0, -10, 12))
        a.cote(h, s, (8.9, 62, -47), (2.4, 8, 10), 'os', (0, 0, -6))
        a.corne(h, P(s, 7.4, 70.6, -46), (s * 0.55, 0.75, 0.75), 13, 4.2, 'os', (s * 0.02, -0.1, 0.12), n=4)
        for k in range(3):
            a.meche(h, P(s, 8.6, 62 - k * 3.6, -42), (s * 0.55, -0.35 - k * 0.12, 0.8), 12, 6, 'crin' if k % 2 else 'crin_s',
                    roll=s * -70)
        o = 'oreille_' + cote(s)
        a.os(o, h, P(s, 6.6, 70, -41))
        a.meche(o, P(s, 6.8, 69, -41), (s * 0.42, 1, 0.2), 15, 6.4, 'poil', ep=2.6, bout='poil_s')
        a.meche(o, P(s, 6.9, 70, -42.2), (s * 0.42, 1, 0.2), 10.5, 3.6, 'crin_s', ep=1.0)
        # crocs du haut
        a.corne(h, P(s, 4.4, 59.2, -64), (0, -1, 0.06), 8.2, 2.6, 'dent', (0, 0, 0.08), n=3)
        for k in range(5):
            a.corne(h, P(s, 5.0, 58.6, -60.6 + k * 2.6), (0, -1, 0), 3.2 + (k % 2), 1.6, 'dent', n=2)
    a.bloc(h, (0, 58.2, -57), (9, 0.8, 14), 'gueule', (4, 0, 0))
    # machoire entrouverte
    a.os('machoire', h, [0, 58, -44], (-20, 0, 0))
    j = 'machoire'
    a.bloc(j, (0, 55.4, -53), (9.4, 4.6, 21), 'poil')
    a.bloc(j, (0, 57.8, -53), (7.6, 0.8, 19), 'gueule')
    a.bloc(j, (0, 58.6, -55), (4.2, 1.2, 14), 'gueule', (-4, 0, 0))
    a.meche(j, [0, 53.6, -58], (0, -1, 0.5), 8, 6, 'crin_s')
    a.meche(j, [0, 53.6, -50], (0, -1, 0.6), 10, 8, 'crin')
    for s in (1, -1):
        a.corne(j, P(s, 3.7, 57.4, -61.4), (0, 1, 0), 6.6, 2.2, 'dent', (0, 0, 0.06), n=3)
        for k in range(4):
            a.corne(j, P(s, 4.0, 57.4, -58 + k * 2.8), (0, 1, 0), 2.8, 1.5, 'dent', n=2)


def build():
    a = Atelier('fenrir')
    a.os('root', None, [0, 0, 0])
    a.os('corps', 'root', [0, 46, 0])
    c = 'corps'
    # poitrail profond, taille rentree, croupe : trois volumes francs
    a.bloc(c, (0, 46, -16), (23, 27, 24), 'poil', (5, 0, 0))
    a.bloc(c, (0, 45, 5), (18, 20, 24), 'poil', (-3, 0, 0))
    a.bloc(c, (0, 45, 23), (18, 20, 18), 'poil', (-6, 0, 0))
    a.bloc(c, (0, 33.5, -15), (15, 6, 22), 'crin_s', (8, 0, 0))
    a.bloc(c, (0, 36, 5), (11, 5, 20), 'poil_s', (-8, 0, 0))
    for k in range(5):                                                     # poils du ventre
        for s in (1, -1):
            a.meche(c, P(s, 5.5, 33 + k * 0.7, -20 + k * 7), (s * 0.15, -1, 0.45), 8 - k * 0.6, 6, 'crin_s' if k % 2 else 'poil_s')
    # echine blanche herissee
    for k in range(9):
        t = k / 8.0
        for dx in ((-3, 3) if k % 2 else (0,)):
            a.meche(c, [dx, 58.5 - t * 5, -10 + t * 38], (dx * 0.06, 0.75 - t * 0.2, 0.8), 14 - t * 5, 7.5, 'crin' if k % 2 else 'crin_s',
                    ep=3)
    # cotes de runes : trois entailles d'or sur chaque flanc
    for s in (1, -1):
        for k in range(3):
            a.cote(c, s, (9.2, 47 - k * 0.6, -1 + k * 5.2), (0.9, 11 - k * 2, 1.7), 'rune', (-24, 0, 0))
        for k in range(4):
            a.meche(c, P(s, 9, 50 - (k % 2) * 6, -6 + k * 8), (s * 0.25, -0.5, 0.9), 11, 7, 'poil_s', roll=s * 80)
    # l'epee de Tyr plantee dans le garrot (cote droit)
    d = (-0.42, 1, 0.34)
    b = [-9, 52, -8]
    n = sum(x * x for x in d) ** 0.5
    pt = lambda t: [b[i] + d[i] / n * t for i in range(3)]
    a.poutre(c, pt(0), pt(24), 4.6, 1.5, 'lame')
    a.poutre(c, pt(4), pt(22), 1.4, 1.9, 'rune')
    g = pt(24)
    a.m.segment(c, [g[0] - 7.4, g[1] - 3.1, g[2]], (0.92, 0.39, 0), 16, 2.6, 3, 'or')
    a.poutre(c, pt(24), pt(33), 2.0, 2.0, 'cuir')
    a.poutre(c, pt(33), pt(36.4), 3.8, 3.8, 'or')
    for s in (1, -1):
        patte_avant(a, s)
        patte_arriere(a, s)
    tete(a)
    # queue lourde, en panache dechire
    a.os('queue1', c, [0, 50, 31], (-28, 0, 0))
    a.poutre('queue1', [0, 50, 29], [0, 50, 43], 8, 8, 'poil')
    for k in range(3):
        for s in (1, -1):
            a.meche('queue1', P(s, 3, 50, 32 + k * 4), (s * 0.45, -0.35, 1), 13, 7, 'poil_s', roll=s * 30)
        a.meche('queue1', [0, 53, 32 + k * 4], (0, 0.45, 1), 12, 7, 'crin' if k % 2 else 'crin_s')
    a.os('queue2', 'queue1', [0, 50, 42], (16, 0, 0))
    a.poutre('queue2', [0, 50, 41], [0, 50, 56], 9.4, 9.4, 'poil')
    for k in range(4):
        for s in (1, -1):
            a.meche('queue2', P(s, 3.4, 50, 44 + k * 4), (s * 0.4, -0.3 + (k % 2) * 0.5, 1), 15, 7.4, 'crin' if k % 2 else 'poil_s', roll=s * 30)
    a.meche('queue2', [0, 50, 54], (0, 0, 1), 16, 8, 'crin', ep=6)
    return a.echelle(1.12)


HURLE = {'cou': (38, 0, 0, 0, 0, 0), 'tete': (22, 0, 0, 0, 0, 0), 'machoire': (-18, 0, 0, 0, 0, 0), 'queue1': (16, 0, 0, 0, 0, 0)}
BONDIT = {'corps': (16, 0, 0, 0, 10, 0), 'epaule_l': (48, 0, 0, 0, 0, 0), 'epaule_r': (62, 0, 0, 0, 0, 0), 'avpatte_l': (-18, 0, 0, 0, 0, 0),
          'avpatte_r': (-30, 0, 0, 0, 0, 0), 'cuisse_l': (-34, 0, 0, 0, 0, 0), 'cuisse_r': (-26, 0, 0, 0, 0, 0), 'tete': (4, 0, 0, 0, 0, 0),
          'machoire': (-22, 0, 0, 0, 0, 0), 'cou': (-6, 0, 0, 0, 0, 0)}


def vues():
    m = build()
    return ([('Fenrir', m, PAL, 1, None, 38, -10), ('face', m, PAL, 1, None, 0, -4), ('profil', m, PAL, 1, None, 90, -4),
             ('dos', m, PAL, 1, None, 145, -22), ('hurle', m, PAL, 1, HURLE, 60, -4), ('bondit', m, PAL, 1, BONDIT, 48, -6)], (760, 640), 3)
