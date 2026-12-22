"""Le Premier-Ne : l'ancetre des Exsangues (boss).  Colosse aile courbe sur ses poings.  On a tout tente pour le tuer : un pieu est reste
dans son coeur, des epees et des lances dans son dos, et il traine encore le cercueil ou on l'avait enchaine.
Modele dessine a l'echelle 1/2 : ECHELLE = 2 en jeu (texture : un texel par pixel, comme les autres boss)."""
import math
from formes_sang import Sang, P, cote, entre
from peintre_sang import PAL as BASE

ECHELLE = 2.0
PAL = dict(BASE)
PAL.update({
    'peau': ('livide', (138, 124, 128), {'ton2': (110, 94, 104), 'veine': (120, 30, 44)}),
    'peau_s': ('livide', (84, 70, 82), {'ton2': (62, 48, 62), 'veine': (120, 24, 40)}),
    'membrane': ('aile', (74, 28, 40), {'ton2': (28, 11, 22), 'veine': (150, 52, 54), 'dechire': 3.4}),
    'crin': ('poil', (168, 158, 152), {'ton2': (134, 120, 120)}),
    'cercueil': ('bois', (58, 38, 36)),
    'or': ('metal', (150, 116, 60), {'ton2': (96, 66, 44)}),
    'lame': ('metal', (146, 146, 156), {'ton2': (112, 62, 46)}),
    'coeur': ('lueur', (255, 40, 30)),
})


def jambe(a, s):
    c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
    H, G, J, F = P(s, 5.4, 25, 5), P(s, 9.6, 16.4, -2.4), P(s, 9.4, 8, 8), P(s, 9.8, 1.6, 5)
    a.os(c, 'bassin', H)
    a.membre(c, [H, entre(H, G, 0.5), G], [(8, 9), (7, 8.6), (4.6, 5)], 'peau')
    a.meche(c, P(s, 9, 25, 6), (s * 0.3, -1, 0.3), 11, 5, 'crin', ep=2)
    a.os(t, c, G)
    a.cote(t, s, (9.7, 17, -3.8), (4.4, 4.4, 2.6), 'os_s', (-20, 0, 0))
    a.membre(t, [G, entre(G, J, 0.45), J], [(4.2, 4.6), (4.4, 5), (2.6, 2.8)], 'peau')
    a.os(p, t, J)
    a.poutre(p, J, F, 3, 3.2, 'peau_s', rab=0.6)
    a.griffe(p, J, (0, 0.1, 1), 4.6, 1.8)
    a.cote(p, s, (9.6, 4.8, 6.6), (4.4, 1.8, 4.6), 'fer', (20, 0, 0))                        # anneau d'entrave
    for k in (-1, 0, 1):
        g = P(s, 9.8 + k * 2.6, 1.7, -1.4)
        a.poutre(p, P(s, 9.8 + k * 0.8, 1.8, 5), g, 2.2, 2.4, 'peau_s', rab=0.3)
        a.griffe(p, g, (s * k * 0.2, 0.05, -1), 4.6, 2.0, courbe=(0, -0.18, 0))


def bras(a, s):
    b, v, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
    E, C, W = P(s, 11, 42, -5), P(s, 18.6, 28, -1), P(s, 18.4, 11, -12)
    a.os(b, 'torse', E)
    a.membre(b, [E, entre(E, C, 0.5), C], [(7, 8), (6.4, 7.4), (4.4, 5)], 'peau')
    a.cote(b, s, (12.4, 43, -5), (8, 7, 9), 'peau', (0, 0, -26))
    for k in range(3):                                                                # epaule herissee d'os
        a.corne(b, P(s, 11 + k * 2.6, 46.4 - k * 1.6, -7.6 + k * 2.4), (s * (0.35 + k * 0.2), 1, 0.25), 7.4 - k * 1.4, 2.4, 'os' if k % 2 == 0 else 'os_s', (s * -0.04, 0, 0.08), n=4)
    a.os(v, b, C)
    a.corne(v, C, (s * 0.2, 0.3, 1), 7, 3, 'os', (0, 0.12, 0), n=4)
    a.membre(v, [C, entre(C, W, 0.4), W], [(4.4, 5), (5.6, 6.2), (3.4, 3.8)], 'peau')
    q = entre(C, W, 0.76)
    a.poutre(v, q, entre(C, W, 0.95), 5.2, 5.6, 'fer')                                   # menotte et chaine rompue
    ch = 'chaine_' + cote(s)
    a.os(ch, v, q)
    a.chaine(ch, [q[0] + s * 3, q[1] - 1, q[2] + 2.4], (0.05 * s, -1, 0.12), 6, 1.5, 'fer')
    a.toile(v, [P(s, 18.6, 27, 1.4), P(s, 18.6, 17, -6.4), P(s, 19.4, 9, 0), P(s, 19, 14, 7)], 'linceul_s', veines=P(s, 18.6, 50, 4), libre=(1, 2))
    a.os(mn, v, W)
    a.cote(mn, s, (18.4, 8.6, -13), (6.4, 5.4, 5), 'peau_s', (-24, 0, 0))
    for k in range(4):
        x = 16.1 + k * 1.75
        m = P(s, x + (k - 1.5) * 1.1, 6.6 + (k in (1, 2)) * 0.8, -18.4)
        f = P(s, x + (k - 1.5) * 1.7, 2.6, -21)
        a.membre(mn, [P(s, x, 8.4, -14.4), m, f], [(2, 2.2), (1.9, 2.1), (1.4, 1.5)], 'peau_s', rab=0.3)
        a.griffe(mn, f, (s * (k - 1.5) * 0.12, -0.35, -1), 6.6, 1.7, courbe=(0, -0.16, 0))
    m = P(s, 13.4, 5.4, -14.4)
    a.membre(mn, [P(s, 15.6, 8, -12.4), m], [(2.2, 2.2), (1.6, 1.6)], 'peau_s')
    a.griffe(mn, m, (s * -0.4, -0.5, -0.8), 5, 1.6)


def tete(a):
    a.os('cou', 'torse', [0, 42, -9])
    a.membre('cou', [[0, 42, -7], [0, 44, -13], [0, 43, -17]], [(10, 10), (7.6, 8), (7, 7)], 'peau')
    a.os('tete', 'cou', [0, 43.6, -16.6])
    h = 'tete'
    a.bloc(h, (0, 46, -19.4), (9.6, 8, 9), 'peau')
    a.bloc(h, (0, 50.2, -18.4), (7.4, 1.8, 7.4), 'peau_s')
    a.membre(h, [[0, 45.6, -22], [0, 43.8, -28.4], [0, 43, -31]], [(7.4, 5), (5.8, 4), (4.6, 3.4)], 'peau')                                   # long mufle
    a.bloc(h, (0, 48.0, -26.4), (2.4, 1.2, 8), 'os_s', (15, 0, 0))                         # arete du crane a nu
    a.bloc(h, (0, 45.6, -31.4), (4, 2.6, 1.6), 'chair', (-18, 0, 0))                       # feuille nasale dechiree
    a.bloc(h, (-0.7, 48.2, -30.4), (1.8, 3.6, 1.2), 'chair', (-26, 0, 8))
    a.bloc(h, (1.3, 47.6, -30.6), (1.2, 2.4, 1.1), 'chair', (-26, 0, -12))
    a.bloc(h, (0, 42.4, -25.6), (5, 0.8, 9), 'gueule', (10, 0, 0))
    for s in (1, -1):
        a.cote(h, s, (1.0, 44.4, -32.0), (1.1, 1.5, 0.7), 'vide')
        a.cote(h, s, (3.6, 47.0, -23.4), (3.4, 3.2, 1.6), 'vide', (0, -34, -12))
        a.cote(h, s, (3.9, 49.2, -23.2), (4.8, 1.7, 3.4), 'peau_s', (6, -30, 20))
        a.cote(h, s, (4.6, 44.6, -21), (1.8, 4.6, 6), 'peau_s', (0, 6, 0))
        for k, L in enumerate((7.4, 2.4, 3.0, 2.4, 2.0)):
            a.corne(h, P(s, 1.9 + k * 0.38, 42.0 + k * 0.14, -30.6 + k * 1.9), (0, -1, 0.02), L, 1.7 - k * 0.12, 'dent', (0, 0, 0.05), n=3)
        o = 'oreille_' + cote(s)
        a.os(o, h, P(s, 4, 48, -17.6))
        q = [P(s, 3.4, 50, -20), P(s, 9.4, 58.6, -14), P(s, 14, 55.6, -10.6), P(s, 13.4, 49, -10.4), P(s, 4.6, 43.6, -15.4)]
        a.toile(o, q, 'membrane_c', veines=P(s, 3.6, 47, -18.6), libre=(1, 2, 3))
        a.membre(o, [q[0], q[1], entre(q[1], q[2], 0.6)], [(1.9, 1.9), (1.2, 1.2), (0.7, 0.7)], 'peau_s')
        a.membre(o, [q[4], q[3]], [(1.6, 1.6), (0.7, 0.7)], 'peau_s')
        a.cote(o, s, (9.6, 51.6, -14.6), (1.8, 1.8, 0.8), 'or', (0, 40, 45))               # anneau d'or, dernier reste de sa royaute
        for k in range(4):                                                               # longue barbe et criniere d'ancien
            a.meche(h, P(s, 3.6 - k * 0.4, 43 - k * 0.3, -18.6 - k * 1.6), (s * 0.1, -1, 0.12), (8, 7, 5.4, 4)[k], 2.6, 'crin', ep=1.2)
    a.bloc(h, (3.65, 47.0, -23.9), (1.7, 1.5, 0.9), 'oeil_r', (0, -34, -12))                 # un seul oeil ; l'autre est creve par un clou
    a.poutre(h, [-3.4, 47, -22.6], [-6.4, 48.6, -29], 1.1, 1.1, 'fer')
    a.bloc(h, (-6.5, 48.6, -29.2), (2.2, 2.2, 0.9), 'fer', (0, 24, 45))
    a.bloc(h, (-4.0, 44.4, -23.8), (0.8, 3.6, 0.5), 'sang', (0, 34, 0))
    # couronne : lames et os cloues a meme le crane
    k_ = 9
    for k in range(k_):
        g = math.radians(-128 + k * 256.0 / (k_ - 1) + 180)
        dx, dz = math.sin(g), math.cos(g)
        p = [dx * 4.6, 50.4, -18.4 + dz * 4.4]
        L = 7.4 + 4.6 * math.cos(math.radians(-128 + k * 32)) + (k % 2) * 1.6
        if k % 2:
            a.m.segment(h, p, (dx * 0.34, 1, dz * 0.34), L, 1.7, 0.6, 'lame')
            q = [p[i] + (dx * 0.34, 1, dz * 0.34)[i] / 1.056 * (L - 0.4) for i in range(3)]
            a.corne(h, q, (dx * 0.34, 1, dz * 0.34), 1.8, 0.9, 'lame', n=2)
        else:
            a.corne(h, p, (dx * 0.4, 1, dz * 0.4), L, 2.0, 'os', (dx * -0.05, 0, dz * -0.05), n=5)
    for k in range(8):
        g = math.radians(k * 45 + 22.5)
        a.bloc(h, (math.sin(g) * 4.7, 50.8, -18.4 + math.cos(g) * 4.5), (3.9, 1.7, 1.0), 'or', (0, math.degrees(g), 0))
    a.os('machoire', h, [0, 42.6, -19.4], (-12, 0, 0))
    j = 'machoire'
    a.bloc(j, (0, 40.8, -23.4), (6.6, 2.2, 8.4), 'peau_s')
    a.bloc(j, (0, 40.6, -28.6), (4.8, 2.0, 3.4), 'peau_s')
    a.bloc(j, (0, 42.0, -24.6), (4.4, 0.5, 9), 'gueule')
    a.membre(j, [[0, 42.4, -21], [0, 42.7, -27], [0, 42.3, -30]], [(2.6, 0.8), (2.2, 0.8), (1.2, 0.6)], 'chair')
    for s in (1, -1):
        for k, L in enumerate((4.6, 1.8, 2.2, 1.8, 1.6)):
            a.corne(j, P(s, 1.9 + k * 0.28, 41.4, -29.4 + k * 1.8), (0, 1, 0), L, 1.4 - k * 0.1, 'dent', n=2)
        a.meche(j, P(s, 1.2, 40, -27.6), (s * 0.05, -1, 0.1), 7, 2.6, 'crin', ep=1.4, bout='chair')
    a.meche(j, [0, 40, -29], (0, -1, 0), 8.4, 2.6, 'crin', ep=1.4, bout='chair')


def cercueil(a):
    """Le cercueil enchaine a son dos, couvercle fendu ; des cierges de sang brulent dessus."""
    c = 'cercueil'
    a.os(c, 'torse', [0, 40, 6])
    r = (-24, 0, 0)

    def f(x, y, z):                                                                   # repere du cercueil : y le long, z vers l'exterieur
        t = math.radians(-24)
        return (x, 42 + y * math.cos(t) - z * math.sin(t), 11 + y * math.sin(t) + z * math.cos(t))
    a.bloc(c, f(0, 9, 0), (13, 9, 7), 'cercueil', r)
    a.bloc(c, f(0, 0, 0), (15, 10, 7), 'cercueil', r)
    a.bloc(c, f(0, -10, 0), (12.4, 11, 7), 'cercueil', r)
    a.bloc(c, f(0, -18, 0), (9.6, 6, 7), 'cercueil', r)
    for y, w in ((13.4, 13.6), (4.6, 15.6), (-5.2, 15.6), (-20.6, 10.2)):                    # ferrures
        a.bloc(c, f(0, y, 0), (w, 1.3, 7.8), 'fer', r)
    a.bloc(c, f(0, 2, 3.8), (2, 17, 0.9), 'or', r)                                         # croix du couvercle
    a.bloc(c, f(0, 5.4, 3.9), (8.4, 2, 0.9), 'or', r)
    a.bloc(c, f(2.6, -10.5, 3.7), (1.2, 9, 0.4), 'sang', (-24, 0, 14))                       # fente qui luit
    a.bloc(c, f(1.2, -15.6, 3.7), (0.9, 4, 0.4), 'sang', (-24, 0, -20))
    for x, L in ((-4.4, 4.2), (-1.4, 2.6), (2.4, 3.4), (4.8, 1.8)):                          # cierges
        q = f(x, 13.6, 0.4)
        a.bloc(c, (q[0], q[1] + L / 2, q[2]), (1.8, L, 1.8), 'cire')
        a.bloc(c, (q[0], q[1] + L + 0.9, q[2]), (0.9, 1.9, 0.9), 'flamme', (0, 45, 0))
        a.bloc(c, (q[0] + 0.5, q[1] - 0.8, q[2] - 0.6), (0.8, 2.4, 0.8), 'cire')


def arme(a, p, d, L, genre):
    """Arme plantee dans la chair : p = entree, d = vers le pommeau."""
    n = math.sqrt(sum(x * x for x in d))
    d = [x / n for x in d]
    q = lambda k: [p[i] + d[i] * k for i in range(3)]
    if genre == 'epee':
        a.m.segment('armes', q(-1), d, L * 0.62 + 1, 1.7, 0.6, 'lame')
        a.m.segment('armes', q(L * 0.60), d, 0.9, 5.6, 1.2, 'or')
        a.m.segment('armes', q(L * 0.64), d, L * 0.26, 0.9, 0.9, 'bois_s')
        a.m.segment('armes', q(L * 0.9), d, 1.4, 1.5, 1.5, 'or')
    elif genre == 'pieu':
        a.m.segment('armes', q(-1), d, L, 2, 2, 'bois')
        a.m.segment('armes', q(-0.5), d, L * 0.24, 2.2, 2.2, 'chair')
    else:
        a.m.segment('armes', q(-1), d, L, 1, 1, 'bois_s')
        a.m.segment('armes', q(-0.6), d, 2.4, 1.6, 0.7, 'lame')


def build():
    a = Sang('ancetre')
    a.os('root', None, [0, 0, 0])
    a.os('bassin', 'root', [0, 26, 4])
    b = 'bassin'
    a.bloc(b, (0, 26, 4), (13, 7, 9), 'peau')
    a.bloc(b, (0, 28.6, 4), (14, 2.4, 10), 'fer', (4, 0, 0))
    a.bloc(b, (0, 28.4, -1.4), (4.6, 4.6, 1.4), 'or', (0, 0, 45))
    a.bloc(b, (0, 28.4, -2.2), (1.8, 1.8, 0.8), 'coeur', (0, 0, 45))
    for x0, x1, L, k in ((-6.4, -2.2, 17, 1), (-3, 3, 23, 0), (2.2, 6.4, 15, 1)):
        a.toile(b, [[x0, 28, -1.4 - (1 - k)], [x1, 28, -1.4 - (1 - k)], [x1 * 1.06, 28 - L * 0.94, -4.4], [x0 * 1.06, 28 - L, -4.4]], 'linceul_s' if k else 'linceul', veines=[0, 80, 0], libre=(2,))
    for x0, x1, L in ((-6.6, -0.6, 21), (0.6, 6.6, 18)):
        a.toile(b, [[x0, 28, 9], [x1, 28, 9], [x1 * 1.2, 28 - L * 0.9, 13], [x0 * 1.2, 28 - L, 13]], 'linceul_s', veines=[0, 80, 8], libre=(2,))
    for k, x in enumerate((-4.8, 4.6)):                                                  # cranes a la ceinture
        a.bloc(b, (x, 24.6 - k, -2.8), (3.2, 3, 3), 'os', (0, x * 4, x))
        a.bloc(b, (x, 22.8 - k, -3.0), (2.2, 1.2, 2.2), 'os_s', (0, x * 4, x))
        for s in (1, -1):
            a.bloc(b, (x + s * 0.8, 24.6 - k, -4.4), (0.9, 0.9, 0.4), 'vide', (0, x * 4, 0))
    # torse : bosse enorme, poitrail fendu sur le coeur
    a.os('torse', b, [0, 29, 4])
    t = 'torse'
    a.membre(t, [[0, 28, 4], [0, 35, 3.4], [0, 40, 0]], [(9.6, 7.6), (11, 9), (15, 13)], 'peau')
    a.bloc(t, (0, 42, -3), (20, 11, 13), 'peau', (24, 0, 0))
    a.bloc(t, (0, 46.6, 0.6), (15, 6, 11), 'peau_s', (30, 0, 0))
    a.bloc(t, (0, 38.4, -9.0), (7, 8.4, 3), 'vide', (24, 0, 0))
    a.bloc(t, (0, 38.6, -10.6), (4.8, 5, 3), 'coeur', (24, 0, 40))
    for s in (1, -1):
        a.cote(t, s, (6.4, 41.4, -8.6), (6.4, 7.4, 3), 'peau', (24, -10, 6))
        for k in range(4):                                                              # cotes ouvertes comme des crocs
            a.membre(t, [P(s, 6.6 - k * 0.5, 41.4 - k * 2.2, -7.6 + k * 1.1), P(s, 4.6 - k * 0.3, 41.2 - k * 2.2, -11.4 + k * 1.3), P(s, 1.7, 40.4 - k * 2.2, -12.4 + k * 1.3)], [(1.6, 1.8), (1.4, 1.6), (0.7, 0.8)], 'os')
    # le pieu dans le coeur
    a.os('pieu', t, [0, 38.6, -10])
    a.m.segment('pieu', [0.6, 38.2, -9], (0.16, 0.10, -1), 10, 2.4, 2.4, 'bois')
    a.m.segment('pieu', [0.6, 38.2, -9], (0.16, 0.10, -1), 4.4, 2.7, 2.7, 'chair')
    a.m.segment('pieu', [2.0, 39.1, -17.6], (0.16, 0.10, -1), 1.6, 3.2, 3.2, 'fer')
    # chaines croisees du cercueil
    for s in (1, -1):
        a.chaine(t, P(s, 9.4, 48.4, -3), (s * -0.72, -0.52, -0.62), 3, 1.7, 'fer')
        a.chaine(t, P(s, 9, 34, -2.4), (s * -0.5, -0.2, -0.6), 2, 1.6, 'fer')
        a.poutre(t, P(s, 9.6, 48.6, -3.4), P(s, 7.6, 46, 9), 1.6, 1.6, 'fer')
    # criniere grise qui coule sur la bosse
    for r in range(3):
        for k in range(6 + r % 2):
            x = (k - (5 + r % 2) / 2.0) * 3.0
            a.meche(t, [x, 50.4 - r * 1.2 - abs(x) * 0.2, -8.4 + r * 3.4], (x * 0.055, -0.1 - r * 0.12, 1), 10 + ((k + r) % 3) * 2, 3.8, 'crin' if (k + r) % 4 else 'poil_g', ep=1.6)
    for s in (1, -1):
        for k in range(4):
            a.meche(t, P(s, 4.4 + k * 1.7, 48.6 - k * 0.8, -10 + k * 0.6), (s * (0.15 + k * 0.1), -1, -0.32), 10 - k * 1.2, 3.8, 'crin' if k % 2 else 'poil_g', ep=1.6)
    a.os('armes', t, [0, 44, 2])
    arme(a, [8.4, 47, 0], (0.55, 1, 0.5), 15, 'epee')
    arme(a, [-7.4, 48, 1], (-0.35, 1, 0.7), 17, 'epee')
    arme(a, [-10, 44, 2], (-0.9, 0.7, 0.55), 21, 'lance')
    arme(a, [9.8, 41, 4], (0.9, 0.25, 0.9), 12, 'pieu')
    cercueil(a)
    for s in (1, -1):
        jambe(a, s)
        bras(a, s)
        # ailes ouvertes (combat) et ailes repliees, dressees de chaque cote du cercueil
        a.aile(s, 'torse', P(s, 8, 45, 5), P(s, 25, 57, 13), P(s, 43, 71, 3), P(s, 6, 27, 9), P(s, 27, 29, 18),
               [P(s, 62, 95, 5), P(s, 82, 78, 11), P(s, 79, 52, 16), P(s, 66, 32, 19), P(s, 48, 22, 20)], k_=1.35)
        a.aile(s, 'torse', P(s, 8, 45, 5), P(s, 17.4, 40, 17), P(s, 17, 62, 11), P(s, 6, 27, 9), P(s, 14, 18, 20),
               [P(s, 24, 30, 27), P(s, 21.4, 20, 29), P(s, 17.4, 14, 28), P(s, 12.6, 13, 25)], k_=1.25, nom='p')
    tete(a)
    return a.m


def deux(p, nom, v):
    p[nom + '_l'] = v
    p[nom + '_r'] = (v[0], -v[1], -v[2], -v[3], v[4], v[5])
    return p


OUV, FER = ('ailep',), ('aile_',)
RUGIT = {'torse': (16, 0, 0, 0, 0, 0), 'cou': (2, 0, 0, 0, 0, 0), 'tete': (4, 0, 0, 0, 0, 0), 'machoire': (-26, 0, 0, 0, 0, 0)}
deux(RUGIT, 'bras', (-26, 0, 34, 0, 0, 0)); deux(RUGIT, 'avbras', (18, 0, 22, 0, 0, 0)); deux(RUGIT, 'main', (30, 0, 0, 0, 0, 0))
COUP = {'torse': (6, 18, 0, 0, 0, 0), 'tete': (0, -14, 0, 0, 0, 0), 'machoire': (-20, 0, 0, 0, 0, 0),
        'bras_r': (30, 0, -70, 0, 0, 0), 'avbras_r': (60, 0, -10, 0, 0, 0), 'main_r': (20, 0, 0, 0, 0, 0)}


def vues():
    m = build()
    return ([('Le Premier-Né', m, PAL, 2, None, FER, 34, -8), ('face', m, PAL, 2, None, FER, 0, -4), ('profil', m, PAL, 2, None, FER, 90, -4),
             ('rugissement, ailes ouvertes', m, PAL, 2, RUGIT, OUV, 22, -4), ('dos : le cercueil enchaîné', m, PAL, 2, None, FER, 152, -12), ('coup de griffes', m, PAL, 2, COUP, FER, 30, -6)],
            (760, 700), 3)
