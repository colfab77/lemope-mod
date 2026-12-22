"""Le Rampant : la goule des Exsangues.  Bete a quatre pattes, coudes et genoux plus hauts que le dos, crane sans yeux :
il chasse a la chaleur (fossettes rouges).  Sa machoire s'ouvre en deux sur les cotes.  Son ventre est une outre :
vide et noire quand il a faim (rapide, enrage), pleine et lumineuse quand il a bu (lent, il rapporte le sang au nid)."""
from formes_sang import Sang, P, cote, entre
from peintre_sang import PAL

AFFAME = dict(PAL)
AFFAME.update({'outre': ('livide', (84, 58, 66), {'ton2': (58, 34, 44), 'veine': (150, 40, 50)}),
               'peau': ('livide', (150, 142, 148), {'ton2': (120, 108, 120), 'veine': (90, 40, 66)}),
               'peau_s': ('livide', (92, 82, 94), {'ton2': (68, 58, 72), 'veine': (84, 22, 44)})})


def plusz(p, d):
    return [p[0], p[1], p[2] - d]


def patte_avant(a, s):
    b, v, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
    E, C, W = P(s, 5.4, 17, -7), P(s, 13, 24.6, -3), P(s, 14.4, 6.4, -11)
    a.os(b, 'torse', E)
    a.membre(b, [E, entre(E, C, 0.5), C], [(4.6, 5), (4, 4.4), (2.6, 2.8)], 'peau')
    a.os(v, b, C)
    a.corne(v, C, (s * 0.25, 0.7, 0.8), 6.4, 2.4, 'os', (0, -0.05, 0.05), n=4)             # eperon d'os au coude
    a.membre(v, [C, entre(C, W, 0.4), W], [(2.8, 3), (3.4, 3.8), (1.8, 2)], 'peau')
    a.toile(b, [E, C, entre(C, P(s, 6, 10, 5), 0.5), P(s, 4.4, 13, 5)], 'membrane_c', veines=C, libre=(2,))
    a.poutre(v, entre(C, W, 0.62), entre(C, W, 0.88), 3.4, 3.6, 'bande')                  # bandelettes de tombe, un bout qui pend
    a.toile(v, [entre(C, W, 0.7), entre(C, W, 0.86), P(s, 15.6, 5, -4), P(s, 15.2, 7, -3)], 'linceul', veines=P(s, 14, 40, -6), libre=(2,))
    for k in (0.12, 0.3):                                                             # tendons a nu sous le bras
        a.poutre(v, plusz(entre(C, W, k), 1.7), plusz(entre(C, W, k + 0.26), 1.9), 0.9, 0.9, 'chair', rab=0.2)
    a.os(mn, v, W)
    a.cote(mn, s, (14.5, 4.6, -11.8), (3.6, 3.8, 3.4), 'peau_s', (-20, 0, 0))
    for k in range(3):                                                                # trois crochets
        x = 14.5 + (k - 1) * 1.5
        g = P(s, x + (k - 1) * 1.6, 3.4, -16)
        a.poutre(mn, P(s, x, 4, -12.6), g, 1.4, 1.6, 'peau_s', rab=0.3)
        a.griffe(mn, g, (s * (k - 1) * 0.2, -0.1, -1), 6, 1.6, courbe=(0, -0.3, 0))
    a.griffe(mn, P(s, 12.8, 4.4, -11), (s * -0.8, -0.5, -0.4), 4, 1.3)


def patte_arriere(a, s):
    c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
    H, G, A = P(s, 3.8, 16.4, 12), P(s, 11.6, 23, 7), P(s, 11, 7, 17)
    a.os(c, 'bassin', H)
    a.membre(c, [H, entre(H, G, 0.5), G], [(5, 5.4), (4.8, 5.4), (2.8, 3)], 'peau')
    a.os(t, c, G)
    a.cote(t, s, (11.7, 23.6, 6.4), (3.4, 3, 3), 'peau_s', (20, 0, -20))
    a.membre(t, [G, entre(G, A, 0.45), A], [(2.8, 3), (3, 3.4), (1.6, 1.8)], 'peau')
    a.poutre(t, entre(G, A, 0.66), entre(G, A, 0.9), 2.7, 2.9, 'bande')
    a.os(p, t, A)
    a.poutre(p, A, P(s, 11.6, 1.6, 12), 2, 2.2, 'peau_s', rab=0.4)
    a.griffe(p, A, (0, 0.2, 1), 3.4, 1.3)
    for k in (-1, 0, 1):
        g = P(s, 11.6 + k * 1.9, 1.2, 7.6)
        a.poutre(p, P(s, 11.6 + k * 0.4, 1.4, 12), g, 1.3, 1.4, 'peau_s', rab=0.3)
        a.griffe(p, g, (s * k * 0.2, 0, -1), 3.6, 1.3, courbe=(0, -0.15, 0))


def tete(a):
    a.os('cou', 'torse', [0, 15.6, -9])
    a.membre('cou', [[0, 16, -8], [0, 16.6, -12.4], [0, 14.8, -16]], [(6, 6.4), (4.4, 4.8), (4.4, 4.6)], 'peau')
    # carcan de fer rouille et bout de chaine brisee
    for g, (c, t) in enumerate((((0, 19.5, -12.2), (7, 1.4, 2.4)), ((0, 13.2, -12.4), (7, 1.4, 2.4)), ((3.2, 16.4, -12.3), (1.4, 6, 2.4)), ((-3.2, 16.4, -12.3), (1.4, 6, 2.4)))):
        a.bloc('cou', c, t, 'fer')
    a.os('chaine', 'cou', [0, 12.6, -12.4])
    a.chaine('chaine', [0, 12.4, -12.4], (0.05, -1, 0.1), 5, 1.2, 'fer')
    a.os('tete', 'cou', [0, 15, -15.6])
    h = 'tete'
    a.membre(h, [[0, 18.6, -9.4], [0, 18, -15], [0, 15.6, -20.4], [0, 13.6, -24]], [(4.4, 4), (6.8, 6.4), (6, 5), (3.6, 2.8)], 'peau')      # crane etire
    a.bloc(h, (0, 20.8, -14.6), (3.2, 1.4, 9), 'peau_s', (14, 0, 0))                     # crete sagittale
    a.bloc(h, (0, 15.0, -24.6), (2.2, 3.2, 1.0), 'chair', (-24, 0, 0))                    # feuille nasale
    a.bloc(h, (0, 17.0, -23.8), (1.1, 2.2, 0.8), 'chair', (-34, 0, 0))
    for s in (1, -1):
        a.cote(h, s, (0.9, 13.8, -25.4), (0.8, 1.2, 0.5), 'vide')
        # orbites refermees par la peau ; fossettes de chaleur
        a.cote(h, s, (3.2, 17.4, -18.6), (0.8, 2.4, 3.4), 'peau_s', (24, -10, 0))
        for k in range(3):
            a.cote(h, s, (2.95 - k * 0.42, 15.3 - k * 0.55, -20.0 - k * 1.55), (0.9, 1.0, 0.9), 'sang', (24, -14, 0))
        for k in range(4):                                                              # rangee de dents du haut
            a.corne(h, P(s, 2.3 - k * 0.45, 13.4 - k * 0.25, -19.4 - k * 1.5), (0, -1, 0), (1.6, 1.8, 2.2, 4)[k], 1.0, 'dent', n=2)
        # oreilles en lame, couchees vers l'arriere
        o = 'oreille_' + cote(s)
        a.os(o, h, P(s, 3.2, 18, -13))
        q = [P(s, 2.6, 20, -15.4), P(s, 9, 29, -9.6), P(s, 11.4, 22, -8), P(s, 3.6, 16, -13)]
        a.toile(o, q, 'membrane_c', veines=P(s, 3, 17, -15), libre=(2,))
        a.membre(o, [q[0], q[1]], [(1.5, 1.5), (0.6, 0.6)], 'peau_s')
        a.poutre(o, q[3], q[2], 0.9, 0.9, 'peau_s')
        # demi-machoire : s'ouvre sur le cote
        j = 'mand_' + cote(s)
        a.os(j, h, P(s, 2.6, 13.4, -16.4))
        a.poutre(j, P(s, 2.4, 13, -15.6), P(s, 0.95, 10.8, -23.6), 1.8, 2.2, 'peau_s', rab=0.3)
        a.poutre(j, P(s, 1.7, 13.2, -16), P(s, 0.6, 11.6, -23), 0.8, 1.2, 'gueule', rab=0.2)
        for k in range(4):
            u = 0.3 + k * 0.22
            a.corne(j, entre(P(s, 2.0, 13.6, -15.6), P(s, 0.8, 11.6, -23.6), u), (s * -0.25, 1, 0), 1.6 + (k == 3) * 1.4, 0.9, 'dent', n=2)
        a.griffe(j, P(s, 0.9, 10.8, -23.6), (s * -0.2, 0.5, -1), 2.8, 1.1, 'dent', courbe=(0, 0.3, 0))
        a.toile(j, [P(s, 2.6, 14, -14), P(s, 2.4, 13.6, -19.6), P(s, 1.6, 11.6, -20), P(s, 2.4, 12, -14)], 'membrane', veines=P(s, 2.6, 13, -14), libre=())
    a.os('langue', h, [0, 13, -16])
    a.membre('langue', [[0, 13, -16], [0, 12.6, -21], [0, 12.4, -24]], [(1.6, 1), (1.3, 0.9), (0.8, 0.7)], 'chair')
    a.corne('langue', [0, 12.4, -24], (0, -0.1, -1), 2.2, 0.8, 'dent', n=2)


def build():
    a = Sang('rampant')
    a.os('root', None, [0, 0, 0])
    a.os('bassin', 'root', [0, 16.4, 11])
    b = 'bassin'
    a.bloc(b, (0, 16.4, 11.6), (8, 6, 6), 'peau', (-14, 0, 0))
    for s in (1, -1):
        a.corne(b, P(s, 2.6, 18.6, 10), (s * 0.4, 1, 0.3), 3, 1.8, 'os_s', n=3)
    a.os('queue', b, [0, 16, 14])
    a.corne('queue', [0, 16.4, 13.6], (0, 0.1, 1), 11, 2.8, 'peau_s', (0, -0.13, 0), n=6, fin=0.35)
    a.toile('queue', [[0, 14.6, 14.4], [4.4, 13.4, 16], [1.4, 12, 22], [0, 14.4, 23]], 'membrane', veines=[0, 15, 13], libre=(1,))
    a.toile('queue', [[0, 14.6, 14.4], [-4.4, 13.4, 16], [-1.4, 12, 22], [0, 14.4, 23]], 'membrane', veines=[0, 15, 13], libre=(1,))
    # torse maigre, echine en arc herissee
    a.os('torse', b, [0, 18, 8])
    t = 'torse'
    dos = [[0, 18.4, 12], [0, 21, 6], [0, 21, -1], [0, 18, -8]]
    a.membre(t, dos, [(5.4, 4.6), (6, 4.6), (8.4, 6), (9.6, 7.6)], 'peau')
    a.bloc(t, (0, 15.6, -7.4), (9.6, 7, 6.4), 'peau', (12, 0, 0))
    for k in range(9):
        q = entre(dos[min(2, k // 3)], dos[min(2, k // 3) + 1], (k % 3) / 3.0)
        a.corne(t, [0, q[1] + 2.0, q[2]], (0, 1, 0.55), 3.4 + (3 - abs(k - 5) * 0.8), 1.9, 'os' if k % 2 else 'os_s', (0, 0, 0.12), n=4)
    for k in range(5):                                                                # cotes qui serrent l'outre
        z = -4.6 + k * 2.9
        for s in (1, -1):
            a.membre(t, [P(s, 2.4, 19.6, z), P(s, 6.2, 15.4, z - 0.4), P(s, 5.4, 10.6, z - 1), P(s, 2.6, 8.4, z - 1.6)], [(1.5, 1.7), (1.3, 1.5), (1.1, 1.2), (0.6, 0.7)], 'os_s' if k % 2 else 'os')
    a.os('outre', t, [0, 16, 3])
    o = 'outre'
    for (y, z, tx, ty, tz) in ((13.6, 1.6, 9.6, 8.6, 12), (12.2, 2, 7.4, 10.4, 9), (13.6, 2, 10.6, 5.6, 8), (13.8, 8.6, 6.4, 6, 4.6), (8.2, 3, 4.6, 3.2, 5.4)):
        a.bloc(o, (0, y, z), (tx, ty, tz), 'outre')
    for s in (1, -1):                                                                 # lambeaux de linceul
        a.toile(t, [P(s, 1, 22.6, 8), P(s, 1, 23.4, 0), P(s, 7, 14, 1.4), P(s, 6.6, 11.6, 9)], 'linceul_s', veines=P(s, 0, 40, 4), libre=(2,))
        patte_avant(a, s)
        patte_arriere(a, s)
        a.meche(t, P(s, 2, 21.4, -7), (s * 0.5, 0.35, 0.8), 6, 2.6, 'poil_g', ep=1.2)
    tete(a)
    return a.echelle(1.0)


def deux(p, nom, v):
    p[nom + '_l'] = v
    p[nom + '_r'] = (v[0], -v[1], -v[2], -v[3], v[4], v[5])
    return p


MORD = {'cou': (14, 0, 0, 0, 0, 0), 'tete': (18, 0, 0, 0, 0, 0), 'langue': (0, 0, 0, 0, 0, -5)}
deux(MORD, 'mand', (-24, 40, 0, 0, 0, 0))
BOND = {'root': (24, 0, 0, 0, 10, 0), 'cou': (-8, 0, 0, 0, 0, 0), 'tete': (0, 0, 0, 0, 0, 0), 'langue': (0, 0, 0, 0, 0, -5)}
deux(BOND, 'mand', (-24, 40, 0, 0, 0, 0)); deux(BOND, 'bras', (4, 0, 0, 0, 0, 0)); deux(BOND, 'avbras', (34, 0, 0, 0, 0, 0)); deux(BOND, 'main', (-26, 0, 0, 0, 0, 0)); deux(BOND, 'cuisse', (-40, 0, 0, 0, 0, 0)); deux(BOND, 'tibia', (-50, 0, 0, 0, 0, 0))
NON = ()


def vues():
    m = build()
    return ([('Le Rampant, repu', m, PAL, 2, None, NON, 38, -14), ('face', m, PAL, 2, None, NON, 0, -6), ('profil', m, PAL, 2, None, NON, 90, -4),
             ('affamé : outre vide', m, AFFAME, 2, None, NON, 38, -14), ('la mâchoire s\'ouvre en deux', m, PAL, 2, MORD, ('bassin_',), 22, -4), ('bond', m, AFFAME, 2, BOND, NON, 62, -8)],
            (680, 540), 3)
