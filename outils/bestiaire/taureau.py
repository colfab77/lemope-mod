"""Le Taureau celeste : taureau aile, boss (idee 38). Inspire du Taureau du Ciel et des gardiens ailes de Mesopotamie.

Masse noire bardee d'or et de lapis, barbe et criniere en boucles carrees, cornes immenses, trois etages de plumes.
"""
from formes_bestiaire import Atelier, P, cote

PAL = {
    'cuir_n': ('peau', (62, 54, 62), {'ton2': (48, 41, 50)}),
    'cuir_s': ('peau', (40, 35, 44), {'ton2': (30, 26, 34)}),
    'boucle': ('ecaille', (34, 38, 66), {'ton2': (46, 52, 92)}),
    'or': ('metal', (214, 162, 62), {'ton2': (166, 112, 44)}),
    'orn': ('metal', (214, 162, 62), {'ton2': (166, 112, 44), 'gemme': (52, 92, 214)}),
    'lapis': ('ecaille', (40, 70, 168), {'ton2': (58, 98, 208)}),
    'corne': ('corne', (222, 206, 172)),
    'corne_b': ('metal', (214, 162, 62), {'ton2': (166, 112, 44)}),
    'sabot': ('corne', (36, 30, 34)),
    'museau': ('peau', (92, 74, 80), {'ton2': (74, 58, 66)}),
    'vide': ('uni', (20, 14, 20)),
    'plume': ('plume', (234, 228, 212)),
    'plume_o': ('plume', (218, 168, 74)),
    'plume_b': ('plume', (52, 84, 176)),
    'oeil': ('oeil', (255, 238, 150)),
    'eclat': ('lueur', (255, 214, 96)),
    'toile': ('tissu', (116, 28, 40), {'galon': (222, 172, 70)}),
}


def patte(a, s, avant):
    if avant:
        h, g, p, x, z, y = 'epaule_', 'avpatte_', 'main_', 10, -15, 34
    else:
        h, g, p, x, z, y = 'cuisse_', 'tibia_', 'pied_', 9.4, 21, 34
    h, g, p = h + cote(s), g + cote(s), p + cote(s)
    a.os(h, 'corps', P(s, x, y, z))
    if avant:
        a.cote(h, s, (x + 0.6, 31, z), (12, 24, 16), 'cuir_n', (6, 0, -3))
        a.cote(h, s, (x + 6.6, 36, z - 0.6), (2.4, 15, 15), 'orn', (6, 0, -8))
        a.cote(h, s, (x + 7.4, 27, z - 0.4), (1.8, 6, 12), 'or', (6, 0, -4))
        a.os(g, h, P(s, x + 0.6, 19, z + 0.6))
        a.cote(g, s, (x + 0.6, 13, z), (7.6, 14, 8.4), 'cuir_s')
        a.cote(g, s, (x + 0.6, 18.4, z - 4.4), (6, 6, 2.4), 'or', (-10, 0, 0))
        a.os(p, g, P(s, x + 0.6, 7, z))
        zp = z
    else:
        a.cote(h, s, (x + 0.4, 31, z), (12, 24, 19), 'cuir_n', (-10, 0, -2))
        a.cote(h, s, (x + 6.4, 35, z + 1), (2, 14, 15), 'orn', (-10, 0, -6))
        a.os(g, h, P(s, x + 0.4, 20, z - 3))
        a.poutre(g, P(s, x + 0.4, 21, z - 3), P(s, x + 0.4, 12, z + 5), 7, 9, 'cuir_s', rab=1)
        a.poutre(g, P(s, x + 0.4, 13, z + 5), P(s, x + 0.4, 6, z + 3), 6.4, 6.6, 'cuir_s', rab=1)
        a.os(p, g, P(s, x + 0.4, 7, z + 3))
        zp = z + 3
    xp = x + (0.6 if avant else 0.4)
    a.cote(p, s, (xp, 7.4, zp), (9.4, 4, 9.8), 'or')                                 # bracelet d'or
    for k, dx in enumerate((-2.6, 2.6)):
        a.cote(p, s, (xp + dx, 2.4, zp - 1.4), (4.8, 4.8, 11), 'sabot', (0, -dx * 1.6, 0))
    for k in range(3):                                                                 # fanons
        a.meche(p, P(s, xp + (k - 1) * 3, 7, zp + 4.4), (s * (k - 1) * 0.2, -0.7, 0.8), 7, 4, 'boucle')


def aile(a, s):
    a1, a2, a3 = 'aile1_' + cote(s), 'aile2_' + cote(s), 'aile3_' + cote(s)
    a.os(a1, 'corps', P(s, 9, 50, -8), (0, s * -6, s * 34))
    a.os(a2, a1, P(s, 27, 50, -8), (0, s * 8, s * 24))
    a.os(a3, a2, P(s, 45, 50, -6), (0, s * -6, s * -26))
    a.poutre(a1, P(s, 8, 50, -8), P(s, 27, 50, -8), 7, 6, 'cuir_n', rab=1)
    a.cote(a1, s, (17, 52, -9), (18, 4, 8.6), 'or')
    a.poutre(a2, P(s, 27, 50, -8), P(s, 45, 50, -6), 5.6, 5, 'cuir_n', rab=1)
    a.cote(a2, s, (36, 51.6, -7.6), (17, 3, 7), 'or', (0, -6, 0))
    a.cote(a2, s, (27, 50.4, -8.4), (7, 7.4, 9), 'orn', (0, 0, 0))
    a.poutre(a3, P(s, 45, 50, -6), P(s, 58, 50, -3), 4, 4, 'cuir_n', rab=1)
    a.corne(a3, P(s, 46, 50, -8), (s * 0.6, 0.1, -1), 7, 2.6, 'corne_b', (s * 0.12, 0, 0), n=3)
    # trois etages : remiges blanches a pointe de lapis, moyennes d'or, petites blanches
    for k in range(6):
        x = 11 + k * 3.2
        a.plume(a1, P(s, x, 49.4, -5), (s * (0.05 + k * 0.03), -0.02, 1), 27 + k * 1.2, 4.4, 'plume', 'plume_b')
        a.plume(a1, P(s, x, 50.4, -6), (s * 0.05, 0.02, 1), 16, 4.0, 'plume_o')
        a.plume(a1, P(s, x, 51.4, -6), (s * 0.05, 0.05, 1), 9, 3.8, 'plume')
    for k in range(6):
        x = 29 + k * 3.0
        a.plume(a2, P(s, x, 49.4, -4.6), (s * (0.16 + k * 0.06), -0.02, 1), 35 + k * 1.4, 4.4, 'plume', 'plume_b')
        a.plume(a2, P(s, x, 50.4, -5), (s * (0.12 + k * 0.05), 0.02, 1), 20, 4.0, 'plume_o')
        a.plume(a2, P(s, x, 51.4, -5), (s * 0.12, 0.05, 1), 10, 3.8, 'plume')
    for k in range(7):
        t = k / 6.0
        x = 46 + k * 2.0
        a.plume(a3, P(s, x, 49.6 - (k % 2) * 0.5, -4 + k * 0.3), (s * (0.5 + t * 1.6), 0, 1.0 - t * 0.7), 40 - k * 1.5, 4.6, 'plume', 'plume_b')
        if k < 6:
            a.plume(a3, P(s, x, 50.6, -4.4 + k * 0.3), (s * (0.4 + t * 1.2), 0.02, 1.0 - t * 0.5), 20 - k, 4.0, 'plume_o')


def tete(a):
    a.os('cou', 'corps', [0, 46, -22])
    c = 'cou'
    a.bloc(c, (0, 46, -27), (20, 24, 18), 'cuir_n', (18, 0, 0))
    a.bloc(c, (0, 58, -21), (12, 6, 16), 'cuir_s', (24, 0, 0))
    # criniere en boucles carrees (sculptures mesopotamiennes)
    for r in range(3):
        for k in range(5):
            a.bloc(c, ((k - 2) * 4.4, 57 - r * 5.4 - abs(k - 2) * 1.2, -34.6 - r * 0.6), (4, 5, 4), 'boucle', (14, 0, 0))
        for s in (1, -1):
            for k in range(3):
                a.cote(c, s, (10.6, 56 - r * 6 - k * 0.6, -31 + k * 5), (3, 5.4, 4.4), 'boucle', (14, 0, 0))
    # collier d'or a plaque de lapis
    a.bloc(c, (0, 42, -34), (17, 6, 5), 'or', (24, 0, 0))
    a.bloc(c, (0, 37.6, -35.6), (10, 10, 3), 'orn', (14, 0, 45))
    a.os('tete', c, [0, 50, -34])
    h = 'tete'
    a.bloc(h, (0, 51, -40), (16, 15, 14), 'cuir_n', (10, 0, 0))
    a.bloc(h, (0, 45.6, -49), (12, 11, 11), 'cuir_n', (20, 0, 0))
    a.bloc(h, (0, 43, -54.6), (13, 9, 6), 'museau', (16, 0, 0))
    a.bloc(h, (0, 47.6, -53.4), (7.4, 2.4, 8), 'cuir_s', (24, 0, 0))
    # tiare frontale et rayon
    a.bloc(h, (0, 58.6, -43), (13, 5, 8), 'orn', (14, 0, 0))
    a.bloc(h, (0, 53, -48.4), (5.6, 10, 2.6), 'or', (24, 0, 0))
    a.bloc(h, (0, 53.6, -50.2), (2.6, 5, 1.2), 'eclat', (24, 0, 0))
    a.corne(h, [0, 60, -45], (0, 1, -0.3), 8, 3, 'or', (0, 0, 0.12), n=3)
    # anneau nasal
    for (x, y, sx, sy) in ((-2.6, 38.6, 1.4, 5), (2.6, 38.6, 1.4, 5), (0, 36.6, 6.6, 1.4)):
        a.bloc(h, (x, y, -58.4), (sx, sy, 1.4), 'or', (8, 0, 0))
    for s in (1, -1):
        a.cote(h, s, (4.0, 43.6, -57.8), (2.8, 2.4, 1), 'vide', (16, -10, 10))
        a.cote(h, s, (7.4, 51.6, -46.4), (2.4, 2.8, 4), 'oeil', (0, 18, 12))
        a.cote(h, s, (7.2, 54.0, -46.6), (4.4, 2.8, 6.4), 'cuir_s', (14, 16, -16))
        a.cote(h, s, (6.9, 46, -47.6), (2, 6, 9), 'or', (20, 0, 0))                    # joue bardee
        o = 'oreille_' + cote(s)
        a.os(o, h, P(s, 8, 53, -37))
        a.meche(o, P(s, 8, 52, -36.6), (s * 1, -0.3, 0.2), 10, 5, 'cuir_s', ep=2)
        # cornes : partent de cote, plongent vers l'avant puis remontent ; anneaux et pointes d'or
        a.cote(h, s, (9.4, 57, -40), (5, 7.4, 7.4), 'or')
        q, d = P(s, 10, 57, -40), [s * 1, 0.02, -0.2]
        n, L = 8, 38.0
        for k in range(n):
            e = 6.6 * (1 - 0.72 * k / (n - 1))
            _, f = a.m.segment(h, q, d, L / n + 0.7, e, e, 'corne_b' if k in (2, 7) else 'corne')
            g = sum(v * v for v in d) ** 0.5
            q = [q[i] + d[i] / g * L / n for i in range(3)]
            d = [d[0] / g - s * 0.14, d[1] / g + 0.23, d[2] / g - 0.13]
    a.os('machoire', h, [0, 43, -42], (-8, 0, 0))
    j = 'machoire'
    a.bloc(j, (0, 39.4, -48), (10, 4.4, 15), 'cuir_s', (18, 0, 0))
    for r in range(3):                                                                 # barbe tressee en boucles
        for k in range(3 - (r == 2)):
            a.bloc(j, ((k - (1 if r < 2 else 0.5)) * 3.8, 37.0 - r * 4.0, -50 + r * 1.0), (3.6, 4.4, 4.4), 'boucle')
    a.bloc(j, (0, 25.8, -47), (5, 2, 4.6), 'or')
    a.bloc(j, (0, 23.4, -47), (3.4, 3.4, 3.4), 'boucle')


def build():
    a = Atelier('taureau_celeste')
    a.os('root', None, [0, 0, 0])
    a.os('corps', 'root', [0, 38, 0])
    c = 'corps'
    a.bloc(c, (0, 42, -13), (26, 29, 24), 'cuir_n', (6, 0, 0))
    a.bloc(c, (0, 55.4, -13), (17, 9, 20), 'cuir_n', (-6, 0, 0))                    # bosse du garrot
    a.bloc(c, (0, 40, 7), (22, 23, 22), 'cuir_n', (3, 0, 0))
    a.bloc(c, (0, 40, 22), (20, 21, 14), 'cuir_n', (-6, 0, 0))
    a.bloc(c, (0, 28, -10), (17, 6, 26), 'cuir_s', (4, 0, 0))
    # caparacon : sangle d'or, tapis pourpre a galon, plaques dorsales de lapis
    a.bloc(c, (0, 41, 5), (25, 26, 4), 'or', (3, 0, 0))
    for s in (1, -1):
        a.cote(c, s, (12, 42, 14), (1.4, 18, 14), 'toile', (0, 0, 7))
        a.cote(c, s, (12.8, 36, 5), (2, 9, 9), 'orn', (45, 0, 0))
    a.bloc(c, (0, 52.4, 13), (18, 2.4, 14), 'toile', (-3, 0, 0))
    for k in range(6):
        a.bloc(c, (0, 60.6 - k * 1.9 - (k > 2) * 1.0, -19 + k * 7.6), (8, 3.4, 7), 'or' if k % 2 else 'lapis', (-22, 0, 0))
    a.bloc(c, (0, 34, -26.6), (16, 14, 4), 'orn', (10, 0, 0))                          # poitrail
    a.bloc(c, (0, 25.6, -24.6), (9, 6, 3), 'or', (24, 0, 0))
    for s in (1, -1):
        patte(a, s, True)
        patte(a, s, False)
        aile(a, s)
    tete(a)
    a.os('queue1', c, [0, 48, 28], (0, 0, 0))
    a.poutre('queue1', [0, 48, 28], [0, 44, 35], 4, 4, 'cuir_s', rab=0.6)
    a.poutre('queue1', [0, 44, 35], [0, 32, 38], 3, 3, 'cuir_s', rab=0.6)
    a.os('queue2', 'queue1', [0, 32, 38])
    a.poutre('queue2', [0, 32, 38], [0, 24, 38.6], 2.6, 2.6, 'cuir_s', rab=0.5)
    a.bloc('queue2', (0, 24, 38.6), (4.6, 3, 4.6), 'or')
    for k in range(4):
        a.meche('queue2', [(k - 1.5) * 1.2, 23, 38.6 + (k % 2)], ((k - 1.5) * 0.12, -1, 0.1), 13, 4.6, 'boucle')
    return a.echelle(1.15)


VOL = {'aile1_l': (0, 0, -34, 0, 0, 0), 'aile1_r': (0, 0, 34, 0, 0, 0), 'aile2_l': (0, 0, -26, 0, 0, 0), 'aile2_r': (0, 0, 26, 0, 0, 0),
       'aile3_l': (0, 0, 18, 0, 0, 0), 'aile3_r': (0, 0, -18, 0, 0, 0), 'epaule_l': (62, 0, 0, 0, 0, 0), 'epaule_r': (34, 0, 0, 0, 0, 0),
       'avpatte_l': (-80, 0, 0, 0, 0, 0), 'avpatte_r': (-60, 0, 0, 0, 0, 0), 'corps': (12, 0, 0, 0, 0, 0), 'cuisse_l': (-34, 0, 0, 0, 0, 0), 'cuisse_r': (-26, 0, 0, 0, 0, 0)}
CHARGE = {'corps': (-6, 0, 0, 0, 0, 0), 'cou': (-20, 0, 0, 0, 0, 0), 'tete': (-22, 0, 0, 0, 0, 0), 'epaule_l': (46, 0, 0, 0, 0, 0),
          'avpatte_l': (-40, 0, 0, 0, 0, 0), 'epaule_r': (-22, 0, 0, 0, 0, 0), 'cuisse_l': (-24, 0, 0, 0, 0, 0), 'cuisse_r': (22, 0, 0, 0, 0, 0)}


def vues():
    m = build()
    return ([('Taureau céleste', m, PAL, 1, None, 32, -8), ('face', m, PAL, 1, None, 0, -4), ('profil', m, PAL, 1, None, 90, -4),
             ('dos', m, PAL, 1, None, 150, -18), ('charge', m, PAL, 1, CHARGE, 48, -6), ('en vol', m, PAL, 1, VOL, 30, 6)], (760, 700), 3)
