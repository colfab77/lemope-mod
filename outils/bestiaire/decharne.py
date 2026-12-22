"""Le Decharne : le nouveau monstre des neiges (idee 32), tout l'inverse du yeti.

Le yeti est large, blanc, a quatre pattes ; lui est un spectre affame, haut et maigre, qui marche debout : crane de cerf,
bois de glace, cage thoracique ouverte sur un coeur gele, bras qui trainent presque au sol, peau de bete en lambeaux.
"""
from formes_bestiaire import Atelier, P, cote

PAL = {
    'peau': ('peau', (112, 118, 136), {'ton2': (84, 88, 108)}),
    'peau_s': ('peau', (66, 70, 90), {'ton2': (48, 50, 68)}),
    'os': ('os', (222, 216, 200), {'ton2': (182, 176, 162)}),
    'os_s': ('os', (160, 152, 140), {'ton2': (122, 116, 110)}),
    'poil': ('poil', (74, 58, 54), {'ton2': (58, 44, 42)}),
    'poil_g': ('poil', (206, 214, 228), {'ton2': (176, 188, 210)}),
    'bois': ('corne', (96, 78, 70)),
    'glace': ('glace', (140, 208, 240), {'ton2': (88, 158, 212)}),
    'coeur': ('lueur', (96, 224, 255)),
    'oeil': ('oeil', (150, 244, 255)),
    'vide': ('uni', (16, 16, 26)),
    'griffe': ('corne', (30, 28, 40)),
    'dent': ('corne', (232, 226, 206)),
    'cuir': ('cuir', (62, 44, 38), {'ton2': (84, 62, 50)}),
    'tissu': ('tissu', (72, 30, 38), {'dechire': True}),
}


def jambe(a, s):
    c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
    a.os(c, 'bassin', P(s, 5, 34, 1), (0, 0, 0))
    a.poutre(c, P(s, 5, 35, 1), P(s, 6.4, 22, -5), 6, 6.6, 'peau', rab=1)
    a.meche(c, P(s, 7.4, 35, 2), (s * 0.3, -1, 0.1), 13, 7, 'poil', ep=4)
    a.meche(c, P(s, 6, 34, 5), (s * 0.1, -1, 0.3), 12, 7, 'poil', ep=3)
    a.os(t, c, P(s, 6.4, 22, -5))
    a.cote(t, s, (6.4, 22.4, -6.4), (5.2, 5, 4), 'os_s', (-20, 0, 0))
    a.poutre(t, P(s, 6.4, 22, -5), P(s, 6.8, 12, 7), 3.8, 4.4, 'peau_s', rab=0.6)
    a.meche(t, P(s, 6.8, 13, 7), (0, 0.2, 1), 6, 3.6, 'poil')
    a.os(p, t, P(s, 6.8, 12, 7))
    a.poutre(p, P(s, 6.8, 13, 7), P(s, 6.8, 3, 3), 3.6, 3.6, 'os_s', rab=0.4)
    a.cote(p, s, (6.8, 2, 0.5), (6, 4, 7), 'griffe')                                 # sabot fendu
    for dx in (-1.7, 1.7):
        a.cote(p, s, (6.8 + dx, 1.4, -4), (2.6, 2.8, 4), 'griffe', (8, -dx * 5, 0))
    a.cote(p, s, (6.8, 4.6, 1.5), (6.6, 2.4, 7), 'poil_g')


def bras(a, s):
    b, v, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
    a.os(b, 'torse', P(s, 11, 57, -7), (0, 0, 0))
    a.poutre(b, P(s, 11, 58, -7), P(s, 17, 40, -4), 5, 5.4, 'peau', rab=1)
    a.cote(b, s, (12, 59.4, -7), (8, 6, 9), 'peau_s', (0, 0, -20))
    for k in range(3):                                                               # epines de glace sur l'epaule
        a.corne(b, P(s, 11 + k * 2.4, 61.5 - k * 1.4, -9 + k * 3), (s * 0.5, 1, 0.35), 9 - k * 2, 3, 'glace', (0, -0.03, 0.05), n=3)
    a.os(v, b, P(s, 17, 40, -4))
    a.cote(v, s, (17, 40, -3), (5.6, 5.6, 5.6), 'os_s', (0, 0, -18))
    a.corne(v, P(s, 17.4, 40.6, -1), (s * 0.2, 0.3, 1), 8, 2.6, 'os_s', (0, 0.1, 0), n=3)
    a.poutre(v, P(s, 17, 40, -4), P(s, 17.6, 21, -11), 4.2, 4.8, 'peau', rab=0.5)
    a.cote(v, s, (17.5, 26, -9.2), (5.4, 7, 5.8), 'cuir', (-20, 0, 0))
    a.meche(v, P(s, 17.4, 34, -4), (s * 0.1, -0.9, 0.5), 9, 4.4, 'poil', ep=2.4)
    a.os(mn, v, P(s, 17.6, 21, -11))
    a.cote(mn, s, (17.6, 18, -12), (6.4, 6.4, 5), 'peau_s', (-16, 0, 0))
    # quatre doigts immenses, griffes de glace
    for k in range(4):
        x = 15 + k * 1.75
        b0 = P(s, x, 16, -13)
        b1 = P(s, x + (k - 1.5) * 0.9, 9.4 - (k in (1, 2)) * 1.2, -15.6)
        a.poutre(mn, b0, b1, 1.6, 1.8, 'peau', rab=0.3)
        a.corne(mn, b1, (s * (k - 1.5) * 0.12, -1, -0.15), 5.2, 1.7, 'glace', (0, 0, 0.16), n=3)
    b0, b1 = P(s, 14.4, 17.4, -11), P(s, 12, 12.4, -13)
    a.poutre(mn, b0, b1, 1.8, 1.8, 'peau', rab=0.3)
    a.corne(mn, b1, (s * -0.2, -1, -0.2), 5, 1.6, 'glace', n=3)


def bois(a, s):
    """Grands bois de cerf ; les andouillers finissent en glace et des glacons y pendent."""
    o = 'bois_' + cote(s)
    a.os(o, 'tete', P(s, 3.4, 73, -17))
    pts = [P(s, 3.4, 72.5, -17), P(s, 8, 77, -14.5), P(s, 14, 80, -12), P(s, 18.4, 85.4, -12), P(s, 18.6, 92, -13.6)]
    ep = [3.4, 3.1, 2.7, 2.2]
    for k in range(4):
        a.poutre(o, pts[k], pts[k + 1], ep[k], ep[k], 'bois', rab=0.5)
    a.corne(o, pts[4], (s * -0.1, 1, -0.3), 6, 1.8, 'glace', n=3)
    for i, (k, d, L) in enumerate(((1, (0.05, 1, -0.5), 11), (2, (0.02, 1, -0.2), 13), (3, (0.8, 0.8, 0.1), 9), (2, (0.7, 0.1, -0.6), 9),
                                   (1, (0.2, 0.2, -1), 8))):
        q = pts[k]
        a.corne(o, q, (s * d[0], d[1], d[2]), L, 2.3, 'bois', (s * -0.02, 0.1, -0.03), n=5, bout='glace')
    for k, L in ((1, 5), (2, 8), (3, 6)):                                             # glacons
        q = [pts[k][0] + s * 1.6, pts[k][1] - 0.6, pts[k][2]]
        a.corne(o, q, (0, -1, 0), L, 1.7, 'glace', n=3)


def tete(a):
    a.os('cou', 'torse', [0, 60, -10])
    a.poutre('cou', [0, 59, -8], [0, 67, -15], 6, 6.6, 'peau_s', rab=1)
    for k in range(3):
        a.bloc('cou', (0, 61.5 + k * 2.6, -7.6 - k * 2.4), (3, 2.2, 3.4), 'os_s', (-40, 0, 0))
    a.os('tete', 'cou', [0, 67, -15])
    h = 'tete'
    # crane de cervide : boite, museau etroit et long, orbites creuses
    a.bloc(h, (0, 69.6, -18), (10, 8.4, 10), 'os')
    a.bloc(h, (0, 67.0, -27), (6.6, 6, 11), 'os', (12, 0, 0))
    a.bloc(h, (0, 65.4, -33.6), (5, 4.6, 5), 'os', (16, 0, 0))
    a.bloc(h, (0, 69.7, -28), (2.6, 1.4, 11), 'os_s', (13, 0, 0))
    a.bloc(h, (0, 73.8, -18), (4, 1.6, 9), 'os_s')
    a.bloc(h, (0, 65.4, -36.0), (3.2, 2.2, 0.8), 'vide', (16, 0, 0))
    for s in (1, -1):
        a.cote(h, s, (3.9, 70.0, -22.9), (3.6, 3.8, 1.0), 'vide', (0, -18, 0))
        a.cote(h, s, (3.8, 70.0, -23.4), (1.7, 1.7, 0.8), 'oeil', (0, -18, 0))
        a.cote(h, s, (4.2, 72.6, -22.0), (4.8, 1.8, 3.6), 'os', (0, -16, -14))
        a.cote(h, s, (3.3, 67.2, -28), (0.6, 2, 5), 'vide', (12, -2, 0))
        a.cote(h, s, (5, 66.6, -18.6), (1.6, 4.4, 8), 'os_s')
        for k in range(5):
            a.corne(h, P(s, 2.3, 64.4 - k * 0.3, -26 - k * 2.1), (0, -1, 0), 2.6 + (k == 4) * 2.6, 1.3, 'dent', n=2)
        a.meche(h, P(s, 5, 70, -14), (s * 0.9, 0.1, 0.5), 9, 3.8, 'poil', ep=1.6)     # oreilles pendantes
        bois(a, s)
    a.os('machoire', h, [0, 65, -17], (-24, 0, 0))
    j = 'machoire'
    a.bloc(j, (0, 62.4, -25), (5.4, 2.0, 15), 'os_s')
    for s in (1, -1):
        a.cote(j, s, (2.7, 64, -19), (1.4, 4.4, 5), 'os_s')
        for k in range(5):
            a.corne(j, P(s, 2.0, 63.2, -23 - k * 2.1), (0, 1, 0), 2.4 + (k == 4) * 1.6, 1.2, 'dent', n=2)
    a.meche(j, [0, 61.6, -26], (0, -1, 0.3), 9, 4.4, 'poil_g')


def build():
    a = Atelier('decharne')
    a.os('root', None, [0, 0, 0])
    a.os('bassin', 'root', [0, 34, 2])
    b = 'bassin'
    a.bloc(b, (0, 35, 2), (12, 6, 8), 'os_s')
    a.bloc(b, (0, 37.6, 2), (13, 3, 9), 'cuir')
    # pagne de peau et tissu dechire
    a.bloc(b, (0, 28, -3), (7, 17, 0.8), 'tissu', (4, 0, 0))
    a.bloc(b, (0, 28, 7), (9, 17, 0.8), 'tissu', (-6, 0, 0))
    for s in (1, -1):
        a.meche(b, P(s, 5.6, 37, -2), (s * 0.4, -1, -0.15), 13, 7, 'poil', ep=3)
        a.meche(b, P(s, 4, 37, 6), (s * 0.3, -1, 0.3), 14, 8, 'poil', ep=3)
    a.corne(b, [3.6, 35.6, -3.4], (0.1, -1, -0.2), 6, 2.2, 'os', n=3)
    # ---------------------------------------------------------------- torse voute, cage thoracique ouverte
    a.os('torse', b, [0, 38, 3])
    t = 'torse'
    col = [[0, 37, 4], [0, 43, 4.4], [0, 50, 2.6], [0, 56, -1], [0, 60, -6]]
    for k in range(4):
        a.poutre(t, col[k], col[k + 1], 5, 5, 'os_s', rab=0.6)
    for k in range(7):                                                                 # epines dorsales de glace
        i = min(3, k // 2)
        f = (k % 2) * 0.5
        q = [col[i][j] + (col[i + 1][j] - col[i][j]) * f for j in range(3)]
        a.corne(t, [0, q[1] + 1.6, q[2] + 2], (0, 0.55, 1), 6 + k * 1.1, 3.2, 'glace' if k > 2 else 'os', (0, 0.06, 0), n=4)
    a.bloc(t, (0, 57, -6), (18, 8, 12), 'peau', (24, 0, 0))                          # haut du torse
    a.bloc(t, (0, 51, -11.6), (3.4, 13, 2), 'os', (-8, 0, 0))                          # sternum
    for k in range(4):                                                                 # cotes
        y, w = 53.4 - k * 3.4, 9.0 - k * 0.7
        for s in (1, -1):
            a.poutre(t, P(s, 1.6, y + 1.4, 2.6 + k * 0.3), P(s, w, y, -2), 1.8, 1.8, 'os', rab=0.4)
            a.poutre(t, P(s, w, y, -2), P(s, w - 1, y - 1.4, -8.4), 1.8, 1.8, 'os', rab=0.4)
            if k < 3:
                a.poutre(t, P(s, w - 1, y - 1.4, -8.4), P(s, 1.4, y - 1.6, -11.8), 1.8, 1.8, 'os', rab=0.4)
    a.bloc(t, (0, 48.6, -4), (7, 8, 7), 'coeur', (20, 40, 12))                          # coeur gele
    a.bloc(t, (0, 48.6, -4), (4.6, 12, 4.6), 'glace', (-14, 20, 30))
    a.bloc(t, (0, 42, 1), (7, 7, 6), 'peau_s', (-6, 0, 0))                          # ventre creuse
    # cape de peau de bete raidie par le givre
    for k in range(7):
        x = -12 + k * 4
        a.meche(t, [x, 62.5 - abs(x) * 0.18, -5], (x * 0.03, -0.72, 0.8), 19 + (k % 3) * 5, 8, 'poil', ep=3)
        a.meche(t, [x, 63.4 - abs(x) * 0.18, -8], (x * 0.045, 0.1, 1), 9 + (k % 2) * 3, 6.6, 'poil_g', ep=3)
    for s in (1, -1):
        a.meche(t, P(s, 10, 62, -11), (s * 0.4, -0.75, -0.5), 11, 7, 'poil_g', ep=3.4)
        a.meche(t, P(s, 6, 61.4, -12.4), (s * 0.1, -0.9, -0.35), 10, 6, 'poil', ep=3)
    tete(a)
    for s in (1, -1):
        jambe(a, s)
        bras(a, s)
    return a.echelle(1.0)


GUETTE = {'torse': (-10, 0, 0, 0, 0, 0), 'cou': (12, 20, 0, 0, 0, 0), 'tete': (8, 14, 14, 0, 0, 0)}
GRIFFE = {'torse': (-14, -16, 0, 0, 0, 0), 'bras_l': (10, 0, 118, 0, 0, 0), 'avbras_l': (40, 0, 30, 0, 0, 0), 'main_l': (24, 0, 0, 0, 0, 0),
          'bras_r': (30, 0, -34, 0, 0, 0), 'avbras_r': (30, 0, 0, 0, 0, 0), 'machoire': (-22, 0, 0, 0, 0, 0), 'cuisse_l': (24, 0, 0, 0, 0, 0),
          'cuisse_r': (-18, 0, 0, 0, 0, 0), 'tete': (10, 0, 0, 0, 0, 0)}
CRI = {'torse': (14, 0, 0, 0, 0, 0), 'cou': (14, 0, 0, 0, 0, 0), 'tete': (18, 0, 0, 0, 0, 0), 'machoire': (-26, 0, 0, 0, 0, 0),
       'bras_l': (30, 0, 46, 0, 0, 0), 'bras_r': (30, 0, -46, 0, 0, 0), 'avbras_l': (36, 0, 10, 0, 0, 0), 'avbras_r': (36, 0, -10, 0, 0, 0)}


def vues():
    m = build()
    return ([('Le Décharné', m, PAL, 1, GUETTE, 34, -8), ('face', m, PAL, 1, None, 0, -4), ('profil', m, PAL, 1, None, 90, -4),
             ('dos', m, PAL, 1, None, 150, -14), ('coup de griffes', m, PAL, 1, GRIFFE, 40, -6), ('cri', m, PAL, 1, CRI, 28, 0)], (680, 760), 3)
