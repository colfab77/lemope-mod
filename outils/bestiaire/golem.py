"""Le Golem gardien (idee 36) : boss de zone de 7 blocs, qui dort sous la forme d'un rocher.

Deux familles : pierre moussue (coeur et fissures verts, minerais, petit sapin sur l'epaule) et sable (gres a strates,
coeur d'or, chapiteau antique). Un bras est une masse, l'autre une main a trois doigts pour attraper.
Entre les deux epaules, une dalle plate : c'est la place du cavalier quand on fait pousser le sien.
"""
from formes_bestiaire import Atelier, P, cote

PIERRE = {
    'roc': ('pierre', (122, 126, 130), {'dessus': (92, 128, 58), 'veine': (110, 255, 170)}),
    'roc_s': ('pierre', (84, 88, 96), {}),
    'roc_c': ('pierre', (150, 152, 150), {}),
    'taille': ('pierre', (134, 134, 132), {'strates': True}),
    'coeur': ('lueur', (110, 255, 170)),
    'oeil': ('oeil', (190, 255, 200)),
    'mineral': ('glace', (72, 200, 170), {'ton2': (40, 140, 140)}),
    'mineral2': ('glace', (214, 150, 60), {'ton2': (170, 100, 40)}),
    'mousse': ('poil', (86, 122, 52), {'ton2': (66, 98, 44)}),
    'liane': ('poil', (62, 92, 42), {'ton2': (46, 74, 36)}),
    'tronc': ('bois', (92, 66, 46)),
    'feuille': ('poil', (50, 84, 56), {'ton2': (38, 68, 48)}),
    'champi': ('peau', (206, 92, 52), {'ton2': (240, 200, 150)}),
    'pied': ('peau', (224, 212, 186)),
}
SABLE = dict(PIERRE)
SABLE.update({
    'roc': ('pierre', (206, 170, 112), {'dessus': (232, 208, 152), 'veine': (255, 196, 70), 'strates': True}),
    'roc_s': ('pierre', (158, 118, 74), {'strates': True}),
    'roc_c': ('pierre', (224, 194, 140), {}),
    'taille': ('pierre', (214, 184, 128), {'strates': True}),
    'coeur': ('lueur', (255, 196, 70)),
    'oeil': ('oeil', (255, 230, 150)),
    'mineral': ('metal', (216, 160, 60), {'ton2': (168, 112, 44)}),
    'mineral2': ('glace', (60, 170, 190), {'ton2': (36, 120, 150)}),
    'mousse': ('pierre', (232, 208, 152), {}),
    'liane': ('tissu', (140, 48, 42), {'dechire': True}),
})


def jambe(a, s):
    c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
    a.os(c, 'bassin', P(s, 12, 38, 0))
    a.cote(c, s, (13, 32, 0), (15, 18, 16), 'roc_s', (4, 0, -5))
    a.cote(c, s, (15.5, 34, -2), (12, 13, 16), 'roc', (-6, 6, -9))
    a.os(t, c, P(s, 13.6, 22, 0))
    a.cote(t, s, (13.8, 21, 0), (10, 8, 11), 'coeur' if s > 0 else 'roc_s')
    a.cote(t, s, (14, 14, 0), (19, 15, 20), 'roc', (0, s * 4, 0))
    a.cote(t, s, (14, 19, -9.6), (12, 11, 5), 'roc_c', (-14, 0, 0))
    a.os(p, t, P(s, 14, 7, 0))
    a.cote(p, s, (14.4, 4, -2), (23, 8, 25), 'roc_s')
    for k in range(3):
        a.cote(p, s, (7.6 + k * 6.8, 3, -15.4), (6, 6, 6), 'roc', (0, (k - 1) * -8, 0))
    a.cote(p, s, (24.6, 6, 3), (6, 8, 12), 'roc_c', (0, 8, -14))


def bras_masse(a, s):
    """Bras gauche : enorme masse de roche herissee de minerai."""
    b, v, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
    a.os(b, 'torse', P(s, 28, 86, -2))
    a.cote(b, s, (32, 88, -2), (24, 22, 27), 'roc', (0, 0, -10))
    a.cote(b, s, (34, 99, -2), (18, 7, 20), 'roc_c', (0, 10, -14))
    a.cote(b, s, (41, 84, 2), (10, 16, 18), 'roc_s', (6, 0, -18))
    a.cote(b, s, (33, 70, -1), (14, 18, 15), 'roc_s', (0, 0, -4))
    a.os(v, b, P(s, 34, 60, -1))
    a.cote(v, s, (34, 60, -1), (11, 9, 11), 'coeur')
    a.cote(v, s, (35, 46, -3), (21, 25, 22), 'roc', (4, 0, -3))
    a.cote(v, s, (44.6, 47, -3), (6, 18, 15), 'roc_s', (4, 0, -9))
    a.os(mn, v, P(s, 35, 33, -4))
    a.cote(mn, s, (35, 23, -5), (28, 23, 28), 'roc', (0, 7, 0))
    a.cote(mn, s, (35, 22, -19), (22, 17, 6), 'roc_s', (0, 7, 0))
    a.cote(mn, s, (48, 24, -4), (6, 15, 20), 'roc_c', (0, 7, -5))
    for i, (x, y, z, d, L, e, mt) in enumerate(((47, 30, -10, (0.9, 0.7, -0.3), 13, 6, 'mineral'), (49, 24, -1, (1, 0.25, 0.2), 11, 5, 'mineral'),
                                                (44, 32, 2, (0.6, 1, 0.3), 9, 4.4, 'mineral2'), (30, 26, -19, (-0.2, 0.3, -1), 9, 5, 'mineral'),
                                                (40, 18, -20, (0.4, -0.1, -1), 8, 5, 'mineral2'), (47, 16, -8, (1, -0.4, -0.2), 8, 4.4, 'mineral'))):
        a.corne(mn, P(s, x, y, z), (s * d[0], d[1], d[2]), L, e, mt, n=2, fin=0.55)
    for k in range(4):                                                                 # lianes
        a.meche(v, P(s, 26 + k * 5.6, 40 - (k % 2) * 3, -14.6), (0.02 * (k - 1), -1, -0.05), 14 + (k % 3) * 4, 4.6, 'liane', ep=1.4)


def bras_main(a, s):
    """Bras droit : plus fin, main a trois doigts et un pouce."""
    b, v, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
    a.os(b, 'torse', P(s, 26, 86, -2))
    a.cote(b, s, (29, 87, -2), (18, 20, 21), 'roc', (0, 0, -8))
    a.cote(b, s, (30, 98, -2), (15, 5, 17), 'taille', (0, 0, -10))
    a.cote(b, s, (31, 71, -1), (12, 16, 13), 'roc_s', (0, 0, -4))
    a.os(v, b, P(s, 32, 62, -1))
    a.cote(v, s, (32, 62, -1), (9, 8, 9), 'coeur')
    a.cote(v, s, (33, 49, -3), (16, 23, 17), 'roc', (5, 0, -3))
    a.cote(v, s, (33, 41, -4), (18.4, 5, 19), 'taille', (5, 0, -3))
    a.os(mn, v, P(s, 33.6, 37, -5))
    a.cote(mn, s, (33.8, 31, -6), (15, 12, 17), 'roc_s')
    for k in range(3):
        z = -12.4 + k * 6.2
        a.cote(mn, s, (39, 23, z), (6.4, 10, 5.6), 'roc', (0, 0, 6))
        a.cote(mn, s, (37.6, 14.6, z), (5.8, 9.4, 5.2), 'roc_c', (0, 0, -14))
    a.cote(mn, s, (27, 23, -12), (5.4, 10, 6), 'roc', (14, 0, 12))
    a.cote(mn, s, (28.6, 16, -13.6), (4.8, 7, 5), 'roc_c', (8, 0, 26))


def build(sable=False):
    a = Atelier('golem_sable' if sable else 'golem_pierre')
    a.os('root', None, [0, 0, 0])
    a.os('bassin', 'root', [0, 40, 0])
    b = 'bassin'
    a.bloc(b, (0, 40, 0), (30, 12, 20), 'roc_s')
    a.bloc(b, (0, 37, -8), (13, 14, 8), 'taille', (8, 0, 0))
    a.paire(b, (15, 43, 1), (12, 9, 19), 'roc', (0, 0, -12))
    a.os('torse', b, [0, 46, 0])
    t = 'torse'
    a.bloc(t, (0, 51, 0), (22, 12, 17), 'roc_s')
    # cage de roche autour du coeur
    a.bloc(t, (0, 74, 3), (50, 38, 24), 'roc', (4, 0, 0))
    a.bloc(t, (0, 62, 2), (38, 14, 26), 'roc_s', (0, 0, 0))
    for s in (1, -1):
        a.cote(t, s, (17.4, 79, -9), (19, 24, 12), 'roc', (4, -10, 5))
        a.cote(t, s, (14.4, 62.6, -9.4), (14, 11, 10), 'roc_c', (0, -12, -10))
        a.cote(t, s, (22, 95, 3), (16, 8, 22), 'roc', (0, 0, -12))
    a.bloc(t, (0, 90, -9), (20, 7, 13), 'taille', (12, 0, 0))                          # linteau au-dessus du coeur
    a.bloc(t, (0, 59.6, -10), (13, 6, 8), 'taille', (-10, 0, 0))
    a.bloc(t, (0, 75, -8), (11.5, 11.5, 11.5), 'coeur', (45, 0, 45))
    a.bloc(t, (0, 75, -8), (10, 19, 6), 'mineral', (0, 0, 0))
    # bosse et dalle du cavalier
    a.bloc(t, (0, 90, 12), (34, 16, 18), 'roc', (-10, 0, 0))
    a.bloc(t, (0, 98.6, 9), (22, 3, 18), 'taille')
    for (x, y, z, d, L, e, mt) in ((-14, 92, 20, (-0.4, 1, 0.7), 20, 8, 'mineral'), (-4, 90, 22, (0, 0.8, 1), 17, 7, 'mineral'), (-20, 82, 18, (-0.8, 0.5, 0.9), 14, 6, 'mineral'),
                                    (8, 84, 21, (0.3, 0.6, 1), 13, 6, 'mineral2'), (16, 78, 17, (0.7, 0.3, 1), 11, 5, 'mineral2')):
        a.corne(t, [x, y, z], d, L, e, mt, n=2, fin=0.6)
    # tete : bloc enfonce entre les epaules, visiere de pierre, deux yeux
    a.os('tete', t, [0, 95, -10])
    h = 'tete'
    a.bloc(h, (0, 100, -14), (17, 15, 15), 'roc')
    a.bloc(h, (0, 105.6, -17), (20, 5.6, 15), 'roc_c' if not sable else 'taille', (7, 0, 0))
    a.bloc(h, (0, 100.6, -21.2), (13, 4, 1.4), 'roc_s')
    a.paire(h, (4.0, 100.8, -21.9), (4.2, 2.6, 1.2), 'oeil')
    a.bloc(h, (0, 100, -22.6), (2.8, 10, 3), 'roc_c')
    a.paire(h, (9.4, 98, -15), (4, 14, 11), 'roc_s', (0, 0, -5))
    a.os('machoire', h, [0, 95, -10])
    a.bloc('machoire', (0, 92.6, -16), (18, 6, 15), 'roc', (4, 0, 0))
    a.paire('machoire', (6.6, 96.4, -22), (3, 5, 3), 'roc_c')
    if sable:
        # coiffe et cartouche antiques
        a.bloc(h, (0, 111, -13), (13, 7, 11), 'mineral')
        a.corne(h, [0, 108, -24.4], (0, 1, -0.2), 8, 3.4, 'mineral', (0, 0, -0.3), n=3)
        a.paire(h, (11.6, 95, -9), (3, 18, 10), 'mineral', (0, 0, 6))
        for s in (1, -1):
            a.cote(t, s, (17, 71, -16.2), (9, 5, 1.6), 'mineral', (4, -10, 5))
        a.bloc(b, (0, 26, -11.6), (11, 22, 1.2), 'liane', (4, 0, 0))
        # tambour de colonne casse sur l'epaule droite
        a.os('decor', 'torse', [-30, 100, 2])
        a.bloc('decor', (-29, 104, 2), (11, 13, 11), 'taille', (8, 20, 12))
        a.bloc('decor', (-31, 111, 3), (15, 4, 15), 'roc_c', (8, 20, 12))
    else:
        for s in (1, -1):
            for k in range(3):                                                        # barbe de mousse
                a.meche('machoire', P(s, 1.6 + k * 2.8, 91, -21), (s * 0.05, -1, -0.1), 13 - k * 3, 4.4, 'mousse', ep=2)
        for k in range(5):
            a.meche(t, [-18 + k * 9, 60 - (k % 2) * 4, -14 + abs(k - 2)], (0, -1, 0.05), 15 - (k % 3) * 3, 5, 'liane', ep=1.4)
            a.meche(b, [-10 + k * 5, 36, -11.8], (0, -1, 0), 10 + (k % 2) * 5, 5, 'mousse', ep=1.4)
        # petit sapin et champignons sur les epaules
        a.os('decor', 'torse', [-30, 100, 2])
        a.poutre('decor', [-29, 98, 2], [-31, 112, 4], 3.4, 3.4, 'tronc')
        for k in range(4):
            e = 15 - k * 3.6
            a.bloc('decor', (-30.2 - k * 0.5, 107 + k * 5, 3 + k * 0.6), (e, 4.4, e), 'feuille', (3, k * 30, 6))
        a.corne('decor', [-32, 124, 5], (-0.1, 1, 0.1), 6, 3, 'feuille', n=2)
        for x, y, z, k in ((20, 99, -6, 1.0), (25, 98, -9, 0.7), (15, 99, -3, 0.6)):
            a.bloc(t, (x, y + 2.4 * k, z), (2.6 * k, 6 * k, 2.6 * k), 'pied')
            a.bloc(t, (x, y + 6 * k, z), (8 * k, 3 * k, 8 * k), 'champi')
    jambe(a, 1)
    jambe(a, -1)
    bras_masse(a, 1)
    bras_main(a, -1)
    return a.m


def eteint(pal):
    """Endormi : plus aucune lumiere, seuls les cristaux du dos le trahissent."""
    p = dict(pal)
    p['coeur'] = p['oeil'] = pal['roc_s']
    p['roc'] = (pal['roc'][0], pal['roc'][1], {k: v for k, v in pal['roc'][2].items() if k != 'veine'})
    return p


# recroqueville : on ne voit qu'un tas de rochers
ROCHER = {'bassin': (0, 0, 0, 0, -18, 0), 'torse': (-34, 0, 0, 0, -8, 2), 'tete': (-30, 0, 0, 0, -9, 7), 'cuisse_l': (100, 0, 6, 0, 0, 0),
          'cuisse_r': (100, 0, -6, 0, 0, 0), 'tibia_l': (-100, 0, 0, 0, 0, 0), 'tibia_r': (-100, 0, 0, 0, 0, 0),
          'bras_l': (62, 0, -12, -6, 2, 2), 'bras_r': (62, 0, 12, 6, 2, 2), 'avbras_l': (14, 0, -30, -4, 12, 6), 'avbras_r': (12, 0, 26, 3, 8, 4),
          'main_l': (0, 0, 0, 0, 7, 6), 'main_r': (-20, 0, 0, 0, 3, 4)}
FRAPPE = {'torse': (10, -18, 0, 0, 0, 0), 'bras_l': (158, 0, 14, 0, 0, 0), 'avbras_l': (24, 0, 0, 0, 0, 0), 'bras_r': (20, 0, -26, 0, 0, 0),
          'avbras_r': (40, 0, 0, 0, 0, 0), 'cuisse_l': (20, 0, 0, 0, 0, 0), 'tibia_l': (-16, 0, 0, 0, 0, 0), 'cuisse_r': (-14, 0, 0, 0, 0, 0),
          'tete': (6, 12, 0, 0, 0, 0), 'machoire': (-14, 0, 0, 0, -2, 0)}


def vues():
    m, g = build(), build(True)
    return ([('Golem de pierre', m, PIERRE, 1, None, 34, -8), ('face', m, PIERRE, 1, None, 0, -4), ('dos', m, PIERRE, 1, None, 150, -14),
             ('endormi en rocher', m, eteint(PIERRE), 1, ROCHER, 34, -16),
             ('Golem de sable', g, SABLE, 1, None, -34, -8), ('frappe', g, SABLE, 1, FRAPPE, 30, -4), ('profil', g, SABLE, 1, None, 90, -4),
             ('endormi en rocher', g, eteint(SABLE), 1, ROCHER, -30, -16)], (600, 680), 4)
