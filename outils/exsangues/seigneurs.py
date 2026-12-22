"""Les seigneurs vampires : l'imaginaire Dracula, gothique et victorien.  Meme squelette que la cour d'Arkhangrad
(bassin, torse, cou, tete, machoire, bras/avbras/main, cuisse/tibia/pied, arme, arme_g, cape) : ils partagent ses animations.

- maitre : vieux prince a la crinière d'argent, immense cape noire doublee de sang, canne a tete de loup, nuee de chauves-souris ;
- duc : chef de guerre en armure laquee, couronne de fer, lance d'empaleur ;
- comte : chauve, oreilles pointues, doigts interminables, longue redingote boutonnee, chandelier ;
- vicomte : dandy au haut-de-forme, lunettes rouges, canne-epee ;
- marquise : robe de deuil a tournure, col d'aile de chauve-souris, voile de dentelle, eventail."""
import math
from formes_sang import Sang, P, cote, entre, plus
import peintre_seigneurs  # noqa: F401
from peintre_sang import PAL as SANG

D_ = 3


def pal(**k):
    p = {n: SANG[n] for n in ('os', 'os_s', 'dent', 'vide', 'gueule', 'sang', 'fer', 'bois', 'bois_s', 'cire', 'flamme', 'griffe')}
    p.update({
        'peau': ('visage', (222, 210, 204)), 'ombre': ('visage', (150, 118, 132)), 'levre': ('uni', (120, 24, 36)),
        'oeil': ('regard', (255, 40, 30)), 'cheveux': ('cheveux', (196, 196, 206), {'ton2': (150, 150, 166)}),
        'veste': ('velours', (34, 30, 38)), 'gilet': ('brocart', (96, 18, 30), {'fil': (150, 40, 46)}),
        'pantalon': ('velours', (28, 26, 32)), 'botte': ('laque', (26, 22, 26), {'fil': (48, 42, 48)}),
        'cape': ('cape', (26, 22, 30), {'ton2': (150, 18, 30)}), 'dentelle': ('dentelle', (236, 230, 222)), 'linge': ('velours', (232, 226, 218)),
        'or': ('metal', (196, 154, 72), {'ton2': (140, 96, 44)}), 'argent': ('metal', (178, 180, 194), {'ton2': (120, 120, 138)}),
        'gemme': ('lueur', (240, 30, 44)), 'gant': ('velours', (24, 22, 26)), 'rose': ('velours', (160, 18, 34)), 'feuille': ('velours', (44, 70, 46)),
        'membrane': ('aile', (58, 24, 34), {'ton2': (24, 10, 18), 'veine': (120, 40, 48), 'dechire': 0.6, 'pas': 14}),
        'acier': ('metal', (150, 152, 166), {'ton2': (112, 108, 122)}),
        'fourrure': ('poil', (52, 42, 46), {'ton2': (74, 60, 62)})})
    p.update(k)
    return p


PALS = {
    'maitre': pal(gilet=('brocart', (92, 16, 28), {'fil': (176, 128, 62)}), cape=('cape', (28, 23, 31), {'ton2': (158, 18, 30), 'fil': (150, 108, 54)})),
    'duc': pal(cheveux=('cheveux', (40, 32, 36), {'ton2': (66, 52, 56)}), laque=('laque', (112, 16, 26), {'fil': (54, 10, 18)}),
               laque_s=('laque', (44, 38, 48), {'fil': (96, 84, 92)}), cape=('cape', (92, 16, 26), {'ton2': (40, 14, 22), 'use': 2.2}), peau=('visage', (206, 192, 190))),
    'comte': pal(peau=('visage', (206, 202, 190)), ombre=('visage', (122, 100, 116)), veste=('velours', (46, 42, 48), {'fil': (72, 66, 72)}), oeil=('regard', (255, 196, 70)),
                 cape=('cape', (40, 35, 42), {'ton2': (26, 22, 28), 'use': 0.8})),
    'vicomte': pal(cheveux=('cheveux', (206, 186, 146), {'ton2': (166, 142, 104)}), veste=('velours', (32, 38, 58)), gilet=('brocart', (58, 64, 92), {'fil': (178, 184, 208)}),
                   pantalon=('velours', (40, 40, 48)), cape=('cape', (30, 36, 56), {'ton2': (142, 20, 34), 'fil': (164, 170, 196)}), verre=('lueur', (230, 24, 34))),
    'marquise': pal(cheveux=('cheveux', (36, 26, 32), {'ton2': (190, 186, 194)}), veste=('velours', (34, 26, 34)), gilet=('brocart', (56, 38, 54), {'fil': (150, 30, 46)}),
                    robe=('cape', (62, 40, 60), {'ton2': (24, 16, 24), 'plis': 1.1, 'fil': (150, 34, 50)}), jupon=('cape', (122, 16, 30), {'ton2': (60, 8, 18)}),
                    dentelle=('dentelle', (44, 32, 44)), linge=('velours', (190, 180, 184)), oeil=('regard', (255, 60, 90)), levre=('uni', (150, 12, 30))),
}


# ------------------------------------------------------------------ corps
def corps(a, l=1.0, robe=False, gant='peau', doigts=1.2):
    a.os('root', None, [0, 0, 0])
    a.os('bassin', 'root', [0, 16, 0])
    if not robe:
        a.bloc('bassin', (0, 16, 0), (6.6 * l, 3.4, 4), 'pantalon')
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        a.os(c, 'bassin', P(s, 1.8, 15.6, 0))
        a.os(t, c, P(s, 1.8, 8.6, 0))
        a.os(p, t, P(s, 1.8, 1.4, 0))
        a.cote(c, s, (1.8, 12, 0), (2.9, 7.6, 3.2), 'pantalon')
        a.cote(t, s, (1.8, 7.2, 0), (2.6, 3.4, 2.8), 'pantalon')
        a.cote(t, s, (1.8, 3.8, 0.1), (2.9, 5.6, 3.1), 'botte')
        a.cote(t, s, (1.8, 6.6, 0), (3.2, 0.8, 3.4), 'botte')
        a.cote(p, s, (1.8, 0.8, -0.9), (2.7, 1.6, 5.2), 'botte')
        a.cote(p, s, (1.8, 0.6, -3.8), (1.8, 1.1, 1.2), 'botte')
    a.os('torse', 'bassin', [0, 17, 0])
    t = 'torse'
    a.bloc(t, (0, 18.6, 0), (6.0 * l, 4, 3.6), 'veste')
    a.bloc(t, (0, 22.4, -0.1), (7.4 * l, 4.6, 4.2), 'veste')
    a.bloc(t, (0, 26.0, 0), (8.6 * l, 3.4, 4.2), 'veste')
    a.os('cou', t, [0, 27.6, 0])
    a.bloc('cou', (0, 28.8, -0.1), (2.6, 3, 2.6), 'peau')
    e = 4.3 * l + 0.9
    for s in (1, -1):
        b, v, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        a.os(b, t, P(s, e, 26.6, 0), (12, 0, s * -9))
        a.cote(b, s, (e, 24.2, 0), (2.6, 6.4, 2.8), 'veste')
        a.cote(b, s, (e - 0.1, 26.8, 0), (3.2, 1.8, 3.4), 'veste')
        a.os(v, b, P(s, e, 21.2, 0), (30, 0, s * 4))
        a.cote(v, s, (e, 18.6, 0), (2.3, 5.6, 2.5), 'veste')
        a.os(mn, v, P(s, e, 15.6, 0))
        a.cote(mn, s, (e, 14.7, 0), (1.5, 2.2, 2.3), gant)
        for k in range(4):                                                         # doigts longs, un peu crispes
            z = -0.95 + k * 0.62
            a.poutre(mn, P(s, e, 13.8, z), P(s, e - 0.1, 13.8 - doigts, z - 0.25), 0.55, 0.5, gant, rab=0.1)
            a.corne(mn, P(s, e - 0.1, 13.8 - doigts, z - 0.25), (s * -0.15, -1, -0.25), 0.9 * doigts, 0.45, 'griffe', n=2)
        a.poutre(mn, P(s, e - 0.4, 15, -1), P(s, e - 0.6, 13.4, -1.8), 0.6, 0.6, gant, rab=0.1)
    a.os('arme', 'main_r', [-e, 13.6, -0.2], (-42, 0, 0))
    a.os('arme_g', 'main_l', [e, 13.6, -0.2], (-42, 0, 0))
    return e


def tete(a, maigre=False, homme=True, oreille=2.2):
    """Visage taille : pommettes, arcades, nez aquilin, yeux enfonces, crocs."""
    a.os('tete', 'cou', [0, 29.8, 0])
    h = 'tete'
    w = 5.8 if homme else 5.4
    a.bloc(h, (0, 34.0, 0.1), (w, 5.2, 6), 'peau')
    a.bloc(h, (0, 31.4, -0.7), (w - 1.3, 2.4, 4.4), 'peau')
    a.bloc(h, (0, 30.4, -2.1), (2.2 if homme else 1.7, 1.2, 1.8), 'peau')                 # menton
    a.bloc(h, (0, 33.5, -3.2), (0.9, 2.4, 0.9), 'peau', (14 if homme else 6, 0, 0))           # nez
    a.bloc(h, (0, 32.7, -3.5), (1.1, 0.9, 1.0) if homme else (0.8, 0.6, 0.6), 'peau', (20, 0, 0))
    for s in (1, -1):
        a.cote(h, s, (1.5, 34.1, -2.95), (2.1, 1.5, 0.2), 'ombre', (0, 0, 6))
        a.cote(h, s, (1.5, 34.1, -3.06), (1.5, 0.8, 0.2), 'oeil', (0, 0, 8))
        a.cote(h, s, (1.6, 35.2, -3.05), (2.5, 0.6, 0.8), 'peau' if maigre else 'cheveux', (0, 0, 14 if homme else 10))   # arcade, sourcil
        a.cote(h, s, (2.2, 32.6, -2.5), (1.5, 1.0, 1.1), 'peau', (0, -10, 22))              # pommette
        if maigre:
            a.cote(h, s, (2.0, 31.5, -2.62), (0.9, 1.5, 0.3), 'ombre', (0, -14, 14))         # joue creuse
        a.corne(h, P(s, w / 2, 33.4, 0.2), (s * 0.55, 0.8, 0.45), oreille, 1.3, 'peau', n=3)        # oreille pointue
        a.cote(h, s, (w / 2 + 0.2, 33.2, 0.1), (0.7, 1.9, 1.4), 'peau')
    a.os('machoire', h, [0, 31.6, -0.8])
    a.bloc('machoire', (0, 31.55, -2.96), (1.9, 0.45, 0.25), 'levre')
    for s in (1, -1):
        a.corne('machoire', P(s, 0.62, 31.5, -3.05), (0, -1, 0), 0.9, 0.42, 'dent', n=2)


def anneau(g, r, y, z0=0.2, ez=0.85):
    """Point sur un cercle : g = 0 devant, 180 dans le dos."""
    t = math.radians(g)
    return [math.sin(t) * r, y, z0 - math.cos(t) * r * ez]


def drape(a, os_, g0, g1, n, r0, y0, r1, y1, mat, pointe=0.0, z0=0.2, ez=0.85, libre=(1, 2), evase=None):
    """Etoffe en n pans de l'angle g0 a g1 ; pointe : profondeur des dents de chauve-souris du bas ; evase(g) : rayon du bas."""
    pas = (g1 - g0) / float(n)
    for k in range(n):
        A, B = g0 + k * pas - pas * 0.05, g0 + (k + 1) * pas + pas * 0.05      # les pans se recouvrent un peu
        M = (A + B) / 2
        ra, rb, rm = (evase(x) if evase else r1 for x in (A, B, M))
        h0, h1 = anneau(A, r0, y0, z0, ez), anneau(B, r0, y0, z0, ez)
        b0, b1 = anneau(A, ra, y1, z0, ez), anneau(B, rb, y1, z0, ez)
        m = anneau(M, rm - pointe * 0.2, y1 + pointe, z0, ez)
        a.toile(os_, [h0, b0, m, b1, h1], mat, veines=[0, y0 + (y0 - y1) * 1.2, z0], libre=libre)


def cape(a, g0=62, n=10, r0=4.3, r1=10.5, y0=27.6, y1=0.4, mat='cape', pointe=2.6):
    a.os('cape', 'torse', [0, 27, 1.2])
    drape(a, 'cape', g0, 360 - g0, n, r0, y0, r1, y1, mat, pointe, evase=lambda g: r1 * (0.86 + 0.3 * math.sin(math.radians(min(180, max(0, g - 90) if g < 180 else 270 - g if g < 270 else 0)))))
    for s in (1, -1):
        a.cote('torse', s, (4.0, 27.8, 0.2), (3.6, 0.9, 4.8), 'veste', (0, 0, -16))


def col(a, y, larg, mat='cape'):
    """Haut col evase qui encadre la tete."""
    for s in (1, -1):
        a.toile('torse', [P(s, 2.6, 27.2, -2.4), P(s, larg, y - 1.6, -2.6), P(s, larg * 0.98, y, 0.6), P(s, 3.0, 27.2, 1.4)], mat, veines=P(s, 2.6, 20, 0), libre=(0, 1), envers=s > 0)
        a.toile('torse', [P(s, 3.0, 27.2, 1.4), P(s, larg * 0.98, y, 0.6), P(s, larg * 0.52, y + 0.4, 4.6), P(s, 1.4, 27.2, 2.6)], mat, veines=P(s, 2.4, 20, 2), libre=(1,), envers=s > 0)
        if s > 0:
            a.toile('torse', [[1.4, 27.2, 2.6], [larg * 0.52, y + 0.4, 4.6], [0, y - 1.2, 5], [-larg * 0.52, y + 0.4, 4.6], [-1.4, 27.2, 2.6]], mat, veines=[0, 18, 2], libre=(1, 2), envers=True)


def jabot(a, n=4, y=28.0, mat='dentelle'):
    for k in range(n):
        w = 1.7 - k * 0.12
        a.toile('torse', [[-0.8, y - k * 1.3, -2.4 - k * 0.05], [0.8, y - k * 1.3, -2.4 - k * 0.05], [w, y - 2.2 - k * 1.3, -3.2], [-w, y - 2.2 - k * 1.3, -3.2]], mat, veines=[0, y + 6, -2], libre=(2,))
    a.bloc('torse', (0, y - 0.4, -2.4), (2.4, 1.4, 1), 'linge')


def manchettes(a, e, mat='dentelle'):
    for s in (1, -1):
        for k in range(5):
            g0, g1 = math.radians(k * 72), math.radians(k * 72 + 72)
            q = lambda g, r, y: [s * e + math.sin(g) * r, y, -math.cos(g) * r]
            a.toile('avbras_' + cote(s), [q(g0, 1.5, 16.6), q(g0, 2.3, 14.6), q(g1, 2.3, 14.6), q(g1, 1.5, 16.6)], mat, veines=[s * e, 24, 0], libre=(1,))
        a.cote('avbras_' + cote(s), s, (e, 17, 0), (2.9, 1.7, 3.1), 'veste')


def boutons(a, x, y0, y1, n, mat='or', z=-2.4):
    for k in range(n):
        for s in ((1, -1) if x else (1,)):
            a.cote('torse' if y0 > 17 else 'bassin', s, (x, y0 + (y1 - y0) * k / (n - 1.0), z), (0.6, 0.6, 0.4), mat)


def basques(a, y1, n=6, g0=55, mat='cape', r0=3.7, r1=5.4, pointe=1.2):
    a.os('basques', 'bassin', [0, 18, 1])
    drape(a, 'basques', g0, 360 - g0, n, r0, 18.4, r1, y1, mat, pointe)


def chauve_souris(a, os_, c, e, tour):
    t = math.radians(tour)
    f = lambda x, y, z: [c[0] + (x * math.cos(t) + z * math.sin(t)) * e, c[1] + y * e, c[2] + (-x * math.sin(t) + z * math.cos(t)) * e]
    a.bloc(os_, c, (1.0 * e, 1.3 * e, 1.0 * e), 'veste', (0, tour, 0))
    for s in (1, -1):
        a.toile(os_, [f(s * 0.4, 0.4, 0), f(s * 2.4, 1.7, 0.3), f(s * 4.4, 0.7, 0.2), f(s * 3.0, 0.2, 0), f(s * 2.2, -0.8, 0), f(s * 1.3, -0.1, 0), f(s * 0.4, -0.6, 0)], 'membrane', veines=f(s * 2.4, 1.7, 0.3), libre=())
        a.corne(os_, f(s * 0.3, 0.6, 0), (s * 0.3, 1, 0), 0.8 * e, 0.4 * e, 'veste', n=2)
        a.bloc(os_, f(s * 0.24, 0.25, -0.5), (0.26 * e,) * 3, 'gemme')


def canne(a, e, L=14, pommeau='loup'):
    x = -e
    a.bloc('arme', (x, 13.6 - L / 2 + 1, -0.4), (0.8, L, 0.8), 'bois_s')
    a.bloc('arme', (x, 14.6 - L, -0.4), (1.0, 1.4, 1.0), 'argent')
    a.bloc('arme', (x, 14.8, -0.4), (1.1, 0.8, 1.1), 'or')
    if pommeau == 'loup':
        a.bloc('arme', (x, 15.9, -0.6), (1.5, 1.6, 1.7), 'argent')
        a.bloc('arme', (x, 15.6, -1.9), (0.9, 0.9, 1.4), 'argent')
        for s in (1, -1):
            a.corne('arme', [x + s * 0.5, 16.5, -0.3], (s * 0.2, 1, 0.3), 1.2, 0.6, 'argent', n=2)
            a.bloc('arme', (x + s * 0.5, 16.1, -1.5), (0.3, 0.3, 0.3), 'gemme')


# ------------------------------------------------------------------ les cinq
def maitre():
    a = Sang('maitre')
    e = corps(a, doigts=1.5)
    tete(a)
    h, t = 'tete', 'torse'
    # crinière d'argent tiree en arriere, pointe de veuve
    a.bloc(h, (0, 36.8, 0.6), (6.2, 1.2, 5.6), 'cheveux')
    a.bloc(h, (0, 34.4, 3.0), (6.2, 5.6, 1.2), 'cheveux')
    a.corne(h, [0, 36.8, -2.4], (0, -0.75, -0.35), 1.5, 1.3, 'cheveux', n=2)
    for k in range(7):
        x = -2.7 + k * 0.9
        m = [x * 1.1, 37.9 - abs(x) * 0.22, 1.0]
        a.poutre(h, [x, 36.7, -2.6 + abs(x) * 0.12], m, 1.15, 0.9, 'cheveux', rab=0.2)
        a.poutre(h, m, [x * 1.25, 34.6, 4.3], 1.2, 1.0, 'cheveux', rab=0.2)
        a.meche(h, [x * 1.25, 34.8, 4.1], (x * 0.06, -1, 0.12), 8.5 - abs(x) * 0.6, 1.7, 'cheveux', ep=1.0)
    for s in (1, -1):
        a.meche(h, P(s, 3.1, 36.4, -0.8), (s * 0.12, -1, 0.35), 10, 1.5, 'cheveux', ep=1.1)
        a.meche(h, P(s, 3.0, 35.4, 1.4), (s * 0.2, -1, 0.2), 9, 1.6, 'cheveux', ep=1.1)
        a.meche(h, P(s, 0.25, 32.1, -3.35), (s * 1, -0.42, 0.1), 2.6, 0.7, 'cheveux', ep=0.5)     # moustache
    a.meche(h, [0, 30.6, -2.9], (0, -1, -0.1), 2.6, 1.3, 'cheveux', ep=0.7)                      # barbiche
    # gilet brode, jabot, grand medaillon, echarpe d'ordre
    a.bloc(t, (0, 21.6, -2.1), (3.8, 9, 0.8), 'gilet')
    boutons(a, 0.0, 18.2, 23.4, 5, z=-2.6)
    jabot(a)
    for s in (1, -1):
        a.poutre(t, P(s, 2.6, 27.4, -2.2), P(s, 1.9, 17.4, -2.5), 1.4, 0.6, 'veste')
        a.poutre(t, P(s, 3.4, 27.0, -2.5), P(s, 0.5, 22.6, -3.3), 0.4, 0.4, 'or')
    a.bloc(t, (0, 21.9, -3.3), (1.9, 1.9, 0.5), 'or', (0, 0, 45))
    a.bloc(t, (0, 21.9, -3.5), (1.9, 1.9, 0.4), 'or')
    a.bloc(t, (0, 21.9, -3.7), (0.9, 0.9, 0.4), 'gemme', (0, 0, 45))
    a.bloc('bassin', (0, 17.4, 0), (6.8, 1.2, 4.4), 'gilet')
    basques(a, 7.5, mat='cape', n=6)
    manchettes(a, e)
    cape(a, n=11, r1=11.6, g0=58)
    col(a, 36.6, 6.4)
    for s in (1, -1):                                                                     # fermoirs et chaine de cape
        a.cote(t, s, (3.4, 27.2, -2.4), (1.3, 1.3, 0.6), 'or', (0, 0, 45))
    canne(a, e)
    for k, (c, g, tour) in enumerate((((-10, 33, 3), 1.0, 30), ((9.6, 39, 5), 0.8, -20), ((12.5, 29.5, 0), 0.7, 10))):
        o = 'nuee%d' % (k + 1)
        a.os(o, 'root', list(c))
        chauve_souris(a, o, list(c), g, tour)
    return a.m


def duc():
    a = Sang('duc')
    e = corps(a, l=1.18, gant='laque_s', doigts=1.2)
    tete(a)
    h, t, b = 'tete', 'torse', 'bassin'
    a.bloc(h, (0, 36.8, 0.4), (6.4, 1.1, 6.4), 'cheveux')
    a.bloc(h, (0, 34.0, 3.2), (6.4, 6, 1.4), 'cheveux')
    for k in range(6):
        x = -2.9 + k * 1.16
        a.meche(h, [x, 36, 3.6], (x * 0.09, -1, 0.22), 12 - abs(x), 2.0, 'cheveux', ep=1.2)
    for s in (1, -1):
        a.meche(h, P(s, 3.1, 36.6, -1.4), (s * 0.1, -1, 0.12), 10, 1.7, 'cheveux', ep=1.2)
        a.meche(h, P(s, 0.3, 32.1, -3.35), (s * 1, -0.75, 0), 3.4, 0.9, 'cheveux', ep=0.6)
        a.meche(h, P(s, 1.7, 31.2, -2.7), (s * 0.05, -1, -0.1), 3, 1.4, 'cheveux', ep=0.8)
        a.meche(h, P(s, 0.6, 30.4, -3.0), (0, -1, -0.15), 4, 1.4, 'cheveux', ep=0.9)
    # couronne de fer a pointes, rubis au front
    for k in range(10):
        g = k * 36
        p = anneau(g, 3.7, 36.4, 0.2, 1.0)
        a.bloc(h, p, (2.5, 1.3, 0.7), 'fer', (0, -g, 0))
        L = 4.6 if k == 0 else (3.4 if k % 2 == 0 else 2.0)
        a.corne(h, [p[0], 36.8, p[2]], (math.sin(math.radians(g)) * 0.28, 1, -math.cos(math.radians(g)) * 0.28), L, 1.1, 'fer', n=3)
    a.bloc(h, (0, 36.4, -3.9), (1.1, 1.1, 0.5), 'gemme', (0, 0, 45))
    # cuirasse laquee nervuree comme un ecorche
    a.bloc(t, (0, 25.4, -1.0), (8.8, 4.6, 4.2), 'laque', (4, 0, 0))
    for k in range(4):
        a.bloc(t, (0, 22.4 - k * 1.55, -0.5 + k * 0.05), (8.2 - k * 0.4, 1.5, 5.0 - k * 0.12), 'laque' if k % 2 == 0 else 'laque_s')
        for s in (1, -1):
            a.poutre(t, P(s, 0.3, 22.0 - k * 1.55, -3.2), P(s, 3.8 - k * 0.2, 22.9 - k * 1.55, -2.5), 0.55, 0.6, 'laque_s', rab=0.1)
    a.poutre(t, [0, 28, -2.9], [0, 17.4, -3.2], 0.9, 0.8, 'laque_s')
    # dragon de l'ordre, en medaillon
    a.bloc(t, (0, 25.4, -3.5), (2.4, 2.4, 0.6), 'or', (0, 0, 45))
    a.bloc(t, (0, 25.4, -3.8), (1.1, 1.1, 0.5), 'gemme', (0, 0, 45))
    for s in (1, -1):
        a.toile(t, [P(s, 1, 25.4, -3.6), P(s, 3.6, 27.4, -3.3), P(s, 3.4, 25.8, -3.3), P(s, 2.6, 24.6, -3.4)], 'membrane', veines=P(s, 1, 25, -3.6), libre=())
        a.cote(t, s, (2.3, 28.6, -0.4), (0.9, 2.6, 4.6), 'laque_s', (0, 0, -14))               # gorgerin
        # epaulieres a trois lames, pointes
        b_, v = 'bras_' + cote(s), 'avbras_' + cote(s)
        for k in range(3):
            a.cote(b_, s, (e + 0.5 + k * 0.3, 27.6 - k * 1.5, 0), (4.6 - k * 0.4, 1.7, 5.4 - k * 0.5), 'laque' if k != 1 else 'laque_s', (0, 0, -20 - k * 8))
        for k in range(3):
            a.corne(b_, P(s, e - 0.6 + k * 1.3, 28.6 - k * 0.6, -0.8 + k * 0.5), (s * (0.2 + k * 0.32), 1, 0.05), 4.6 - k * 0.9, 1.1, 'fer', (s * -0.05, 0, 0), n=3)
        a.cote(v, s, (e, 18.4, 0), (3.1, 4.6, 3.3), 'laque')
        a.cote(v, s, (e, 20.8, 0.4), (3.4, 1.8, 3.6), 'laque_s')
        a.corne(v, P(s, e, 20.8, 2), (s * 0.15, 0.4, 1), 2.8, 1.1, 'fer', n=3)
        # tassettes et jambieres
        for k in range(3):
            a.cote(b, s, (3.2 + k * 0.25, 16.6 - k * 1.9, -0.3), (3.6, 2.1, 5.2), 'laque' if k % 2 == 0 else 'laque_s', (0, 0, 10 + k * 3))
        a.cote('tibia_' + cote(s), s, (1.8, 8.8, -1.2), (3.2, 2.4, 2), 'laque_s')
        a.corne('tibia_' + cote(s), P(s, 1.8, 9.2, -2), (0, 0.5, -1), 1.8, 1, 'fer', n=2)
        a.cote('tibia_' + cote(s), s, (1.8, 5, -0.4), (3.2, 5, 3.0), 'laque')
        a.meche(t, P(s, 1.2, 28.6, 1.8), (s * 0.7, -0.25, 0.9), 5.4, 3, 'fourrure', ep=2)
        a.meche(t, P(s, 3.4, 28.4, 0.8), (s * 1.0, -0.3, 0.6), 5, 3, 'fourrure', ep=2)
        a.meche(t, P(s, 3.0, 28.4, -1.2), (s * 0.7, -0.6, -0.6), 4, 2.4, 'fourrure', ep=1.6)
        a.meche(t, P(s, 0.8, 28.8, 2), (s * 0.15, -0.5, 1), 5, 3, 'fourrure', ep=2)
    a.toile(b, [[-1.7, 16.8, -2.8], [1.7, 16.8, -2.8], [2.1, 4.6, -3.8], [-2.1, 4.6, -3.8]], 'cape', veines=[0, 30, -2], libre=(2,))
    a.bloc(b, (0, 17.2, 0), (8, 1.5, 5.2), 'fer')
    a.bloc(b, (0, 17.2, -2.8), (1.8, 1.8, 0.6), 'os')
    for s in (1, -1):
        a.bloc(b, (s * 0.4, 17.4, -3.2), (0.5, 0.5, 0.2), 'vide')
    cape(a, g0=95, n=7, r0=4.6, r1=9.5, y1=2.2, pointe=1.0)
    # lance d'empaleur : fer long et barbele, cranes, fanion dechire
    x = -e
    A = 'arme'
    a.bloc(A, (x, 17, -0.4), (0.95, 34, 0.95), 'bois_s')
    a.bloc(A, (x, 35, -0.4), (1.6, 2.4, 1.6), 'fer')
    a.corne(A, [x, 36, -0.4], (0, 1, 0), 11, 1.6, 'acier', n=5, fin=0.15)
    for s in (1, -1):
        a.corne(A, [x + s * 0.6, 36.4, -0.4], (s * 1, 0.5, 0), 3, 0.9, 'acier', (s * -0.25, 0.3, 0), n=3)
    for y, r in ((32.2, 12), (29.8, -18)):
        a.bloc(A, (x, y, -0.4), (2.1, 2, 2.2), 'os', (0, r, 4))
        for s in (1, -1):
            a.bloc(A, (x + s * 0.5, y + 0.1, -1.55), (0.6, 0.6, 0.2), 'vide', (0, r, 0))
    a.toile(A, [[x - 0.5, 28, -0.4], [x - 7, 27, 1.4], [x - 5.2, 25, 1], [x - 7.4, 22.6, 1.6], [x - 0.5, 22.8, -0.4]], 'cape', veines=[x + 12, 25, -3], libre=(1, 2))
    a.bloc(A, (x, 2, -0.4), (1.4, 1.6, 1.4), 'fer')
    return a.m


def comte():
    a = Sang('comte')
    e = corps(a, l=0.9, doigts=3.2)
    tete(a, maigre=True, oreille=4.2)
    h, t = 'tete', 'torse'
    a.bloc(h, (0, 37.0, 0.6), (5.0, 1.4, 5), 'peau')                                   # crane chauve et haut
    a.bloc(h, (0, 35.2, 3.2), (4.8, 4, 1.2), 'peau')
    a.bloc(h, (0, 33.2, -3.8), (0.9, 1.6, 1), 'peau', (24, 0, 0))                          # nez crochu
    for s in (1, -1):
        a.cote(h, s, (1.6, 35.5, -3.2), (2.8, 0.9, 1.1), 'peau', (0, 0, 18))
        a.cote(h, s, (1.5, 33.2, -2.95), (1.9, 0.7, 0.3), 'ombre', (0, 0, -10))              # poches sous les yeux
        a.meche(h, P(s, 1.7, 35.7, -3.7), (s * 1, 0.5, -0.1), 1.6, 0.6, 'fourrure', ep=0.4)
        a.corne('machoire', P(s, 0.28, 31.5, -3.15), (0, -1, 0), 1.7, 0.5, 'dent', n=2)        # incisives de rat
        a.cote(h, s, (3.4, 34.6, 0.4), (0.6, 2.6, 1.8), 'peau', (0, 20, -24))
    # longue redingote stricte, double rangee de boutons, col raide
    a.bloc(t, (0, 22.8, -0.3), (7.0, 10, 4.4), 'veste')
    boutons(a, 1.5, 18.0, 26.4, 7, 'argent', z=-2.7)
    a.bloc(t, (0, 28.2, -0.2), (4.2, 1.8, 4.2), 'veste')
    a.bloc(t, (0, 28.5, -0.3), (3.4, 1.9, 3.6), 'linge')
    for s in (1, -1):
        a.meche(t, P(s, 2.0, 28.6, 1.6), (s * 0.6, 0.0, 0.8), 3.6, 2.6, 'fourrure', ep=2)       # col de fourrure mitee
        a.meche(t, P(s, 2.8, 28.2, -0.4), (s * 1, -0.2, 0.1), 3.4, 2.6, 'fourrure', ep=2)
        a.meche(t, P(s, 2.0, 27.8, -2.2), (s * 0.5, -1, -0.2), 5, 2.4, 'fourrure', ep=1.4)
        a.cote('bras_' + cote(s), s, (e, 27.4, 0), (3.2, 1.6, 3.4), 'veste', (0, 0, 14))
        a.cote('avbras_' + cote(s), s, (e, 16.8, 0), (3.0, 2.2, 3.2), 'veste')
    basques(a, 1.6, n=10, g0=10, r0=3.5, r1=5.6, pointe=0.5)
    a.bloc('bassin', (0, 17.6, 0), (6.8, 1, 4.8), 'botte')
    a.chaine('bassin', [2.6, 17, -2.8], (0.1, -1, -0.1), 3, 0.7, 'fer')                       # trousseau de cles du chateau
    for k in range(3):
        a.poutre('bassin', [2.8, 13.8, -3.2], [2.1 + k * 0.9, 11.4, -3.5], 0.35, 0.35, 'or')
        a.bloc('bassin', (2.1 + k * 0.9, 11.2, -3.6), (0.8, 0.6, 0.3), 'or')
    # chandelier a trois branches dans la main gauche
    x, G = e, 'arme_g'
    a.bloc(G, (x, 14.4, -0.6), (0.8, 6.4, 0.8), 'or')
    a.bloc(G, (x, 11.0, -0.6), (2.4, 0.7, 2.4), 'or')
    for k, (dx, y) in enumerate(((0, 19), (2.6, 18), (-2.6, 18))):
        if dx:
            a.poutre(G, [x, 16.4, -0.6], [x + dx, 16.2, -0.6], 0.6, 0.6, 'or', rab=0.2)
            a.poutre(G, [x + dx, 16, -0.6], [x + dx, 17.6, -0.6], 0.6, 0.6, 'or')
        a.bloc(G, (x + dx, y - 0.8, -0.6), (1.6, 0.5, 1.6), 'or')
        a.bloc(G, (x + dx, y + 0.8, -0.6), (0.9, 2.8, 0.9), 'cire')
        a.bloc(G, (x + dx + 0.4, y - 0.3, -1), (0.4, 1.6, 0.4), 'cire')
        a.bloc(G, (x + dx, y + 2.9, -0.6), (0.6, 1.4, 0.6), 'flamme', (0, 45, 0))
    return a.m


def vicomte():
    a = Sang('vicomte')
    e = corps(a, l=0.96, gant='linge', doigts=1.2)
    tete(a)
    h, t = 'tete', 'torse'
    a.bloc(h, (0, 36.4, 0.6), (6.2, 1.2, 6), 'cheveux')
    a.bloc(h, (0, 34.0, 3.0), (6.0, 5.4, 1.2), 'cheveux')
    for s in (1, -1):
        a.meche(h, P(s, 2.6, 36.2, -2.8), (s * 0.5, -1, 0.1), 4.4, 1.3, 'cheveux', ep=0.8)
        a.meche(h, P(s, 3.1, 36, -0.8), (s * 0.12, -1, 0.1), 6, 1.6, 'cheveux', ep=1)
        a.cote(h, s, (1.5, 34.1, -3.7), (1.9, 1.7, 0.25), 'or')                            # lunettes rondes rouges
        a.cote(h, s, (1.5, 34.1, -3.8), (1.4, 1.2, 0.25), 'verre')
        a.poutre(h, P(s, 2.5, 34.3, -3.7), P(s, 3.1, 34.3, 0), 0.25, 0.3, 'or')
    a.bloc(h, (0, 34.3, -3.7), (1.2, 0.3, 0.25), 'or')
    a.meche(h, [0, 33, 3.4], (0, -1, 0.35), 9, 1.8, 'cheveux', ep=1.4)                         # catogan
    a.bloc(h, (0, 32.2, 3.9), (2.8, 0.9, 1), 'rose')
    # haut-de-forme penche, ruban rouge, rose et plume
    a.os('chapeau', h, [0, 37, 0], (-4, 0, -7))
    c = 'chapeau'
    a.bloc(c, (0, 37.2, 0), (9.4, 0.7, 9.8), 'veste')
    for s in (1, -1):
        a.cote(c, s, (4.7, 37.6, 0), (0.8, 0.9, 8.6), 'veste', (0, 0, 20))
    a.bloc(c, (0, 38.2, 0), (6.3, 1.6, 6.5), 'rose')
    a.bloc(c, (0, 41.0, 0), (6.0, 6, 6.2), 'veste')
    a.bloc(c, (0, 44.2, 0), (6.7, 1.2, 6.9), 'veste')
    a.bloc(c, (3.2, 38.8, -1.8), (1.8, 1.8, 1.8), 'rose', (20, 30, 20))
    a.bloc(c, (3.4, 38.0, -0.4), (1.2, 0.5, 1.6), 'feuille', (0, 20, 20))
    a.plume(c, [3.4, 38.8, 0], (0.35, 1, 0.75), 8, 1.7, 'cheveux', bout='rose', ep=0.4)
    # gilet brode, cravate, montre, frac a longues queues, pelerine
    a.bloc(t, (0, 21.6, -2.0), (4.4, 8.6, 0.9), 'gilet')
    boutons(a, 0.9, 18.4, 22.8, 4, 'argent', z=-2.6)
    jabot(a, n=2)
    a.bloc(t, (0, 27.0, -3.1), (0.9, 0.9, 0.5), 'gemme', (0, 0, 45))
    a.chaine(t, [0.6, 19.6, -2.6], (1, -0.25, 0), 2, 0.5, 'or')
    for s in (1, -1):
        a.poutre(t, P(s, 2.9, 27.2, -2.3), P(s, 2.2, 18, -2.5), 1.7, 0.6, 'veste')
        a.cote(t, s, (2.4, 25.2, -2.8), (1.9, 3.2, 0.4), 'gilet', (0, 0, 24))                  # revers
        for g0, g1 in ((112, 146), (146, 180)):                                             # queues du frac
            q = [anneau(g if s > 0 else 360 - g, r, y) for g, r, y in ((g0, 3.6, 18.6), (g0, 4.8, 8 - (g0 - 112) * 0.12), (g1, 5.4, 4.2 - (g1 - 146) * 0.04), (g1, 3.6, 18.6))]
            o = 'queue_frac'
            if o not in a.m.by_name:
                a.os(o, 'bassin', [0, 18.4, 2])
            a.toile(o, q if s > 0 else q[::-1], 'cape', veines=[0, 34, 0], libre=(1,))
    manchettes(a, e)
    a.os('cape', t, [0, 27, 1.2])
    drape(a, 'cape', 48, 312, 9, 4.0, 28, 7.6, 14.5, 'cape', 1.6)
    drape(a, 'cape', 42, 318, 9, 3.8, 28.3, 6.6, 21.5, 'cape', 1.0)
    col(a, 32.2, 4.4)
    # canne-epee degainee
    x, A = -e, 'arme'
    a.bloc(A, (x, 14.2, -0.4), (0.9, 3.4, 0.9), 'bois_s')
    a.bloc(A, (x, 16.2, -0.4), (1.4, 1.2, 1.4), 'argent', (0, 45, 0))
    a.bloc(A, (x, 12.2, -0.4), (2.6, 0.5, 1.4), 'argent')
    a.corne(A, [x, 12, -0.4], (0, -1, -0.02), 15, 0.75, 'acier', n=4, fin=0.3)
    return a.m


def marquise():
    a = Sang('marquise')
    e = corps(a, l=0.8, robe=True, gant='dentelle_g', doigts=1.6)
    tete(a, homme=False)
    h, t, b = 'tete', 'torse', 'bassin'
    # haute coiffure noire meche d'argent, voile de deuil
    a.bloc(h, (0, 36.7, 0.8), (6, 1.4, 5.8), 'cheveux')
    a.bloc(h, (0, 34.4, 3.1), (5.8, 5, 1.4), 'cheveux')
    for k, (x, y, z, w) in enumerate(((0, 38.6, 1.4, 5), (0.3, 40.2, 2.0, 4), (-0.2, 41.6, 2.4, 2.8))):
        a.bloc(h, (x, y, z), (w, 1.9, w), 'cheveux', (-8, 14 * (k - 1), 6 * (k - 1)))
    for s in (1, -1):
        a.meche(h, P(s, 0.4, 37.0, -2.6), (s * 1, -0.6, 0.25), 3.6, 1.2, 'cheveux', ep=0.8)
        for k in range(3):                                                                  # anglaises
            p = P(s, 2.9 - k * 0.2, 35 - k * 0.4, -1.2 + k * 1.9)
            for j in range(5):
                a.bloc(h, (p[0] + s * 0.25 * (j % 2), p[1] - j * 1.25, p[2]), (1.2, 1.2, 1.2), 'cheveux', (0, 45 * (j % 2), 0))
        a.bloc(h, (s * 3.2, 31.6, -0.6), (0.4, 1.3, 0.4), 'gemme')
    a.corne(h, [0, 42.2, 2.4], (0.2, 1, 0), 2.4, 0.6, 'argent', n=2)
    a.bloc(h, (2.2, 38.4, -1.4), (1.9, 1.9, 1.6), 'rose', (20, 20, 10))
    a.bloc(h, (0.9, 38.9, -1.6), (1.4, 1.4, 1.4), 'rose', (0, 40, 30))
    a.bloc(h, (3.3, 37.8, -0.8), (1.4, 0.5, 1.2), 'feuille', (0, 0, -30))
    a.os('voile', h, [0, 41, 2])
    drape(a, 'voile', 100, 260, 6, 2.4, 41, 5.6, 21, 'dentelle', 0, z0=1.6)
    # corset a baleines, decollete, ras-du-cou, col en aile de chauve-souris
    a.bloc(t, (0, 26.2, -1.9), (4.6, 2.4, 0.9), 'peau')
    a.bloc(t, (0, 23.8, -1.9), (5.4, 2.4, 1.6), 'gilet', (-6, 0, 0))
    a.bloc(t, (0, 20.0, -0.3), (5.2, 6.4, 3.9), 'gilet')
    for k in range(5):
        a.poutre(t, [-0.9, 22.6 - k * 1.1, -2.4], [0.9, 22.0 - k * 1.1, -2.4], 0.25, 0.25, 'argent')
        a.poutre(t, [0.9, 22.6 - k * 1.1, -2.4], [-0.9, 22.0 - k * 1.1, -2.4], 0.25, 0.25, 'argent')
    for s in (1, -1):
        for x in (1.4, 2.4):
            a.poutre(t, P(s, x + 0.2, 23.6, -2.5), P(s, x - 0.3, 16.6, -2.4), 0.35, 0.35, 'veste')
    a.bloc('cou', (0, 29.2, -0.1), (3, 0.9, 3), 'veste')
    a.bloc('cou', (0, 28.8, -1.8), (0.9, 1.2, 0.4), 'gemme', (0, 0, 45))
    for s in (1, -1):
        r = [P(s, 6.6, 34.6, 0.4), P(s, 5.6, 38.8, 3.2), P(s, 2.2, 40.6, 5.2)]
        o_ = P(s, 2.6, 27.2, 1.0)
        for k, q in enumerate(r):
            a.membre(t, [o_, q], [(0.7, 0.7), (0.35, 0.35)], 'veste')
            a.griffe(t, q, [q[i] - o_[i] for i in range(3)], 1.2, 0.5)
        suite = r + [[0, 38.6, 5.6]]
        for k in range(3):
            q, z = suite[k], suite[k + 1]
            a.toile(t, [o_, q, entre(entre(q, z, 0.5), o_, 0.16), z], 'membrane', veines=o_, libre=(1, 2))
        # manches gigot puis dentelle
        b_, v = 'bras_' + cote(s), 'avbras_' + cote(s)
        a.cote(b_, s, (e + 0.3, 25.6, 0), (4.4, 3.8, 4.6), 'gilet', (0, 0, -8))
        a.cote(b_, s, (e + 0.1, 23.0, 0), (3.2, 1.6, 3.4), 'gilet')
        for k in range(6):
            g0, g1 = math.radians(k * 60), math.radians(k * 60 + 60)
            q = lambda g, r, y: [s * e + math.sin(g) * r, y, -math.cos(g) * r]
            a.toile(v, [q(g0, 1.5, 18.4), q(g0, 3.2, 13.6), q(g1, 3.2, 13.6), q(g1, 1.5, 18.4)], 'dentelle', veines=[s * e, 27, 0], libre=(1,))
    # jupe : jupon de sang, robe noire relevee en tournure, volants de dentelle
    a.os('jupe', b, [0, 17, 0])
    tour = lambda k: (lambda g: k * (1 + 0.42 * max(0, -math.cos(math.radians(g)))))
    drape(a, 'jupe', -80, 80, 6, 2.5, 17.4, 6.6, 0.3, 'jupon', 0.3, evase=tour(6.6))
    drape(a, 'jupe', 24, 336, 13, 2.7, 17.8, 7.4, 0.5, 'robe', 0.4, evase=tour(7.4))
    drape(a, 'jupe', 24, 336, 13, 6.4, 3.6, 7.9, 0.1, 'dentelle', 0, evase=tour(7.9), z0=0.6)
    drape(a, 'jupe', 40, 320, 9, 2.8, 18, 5.6, 9.6, 'robe', 1.2, evase=tour(5.6))
    drape(a, 'jupe', -40, 40, 3, 2.7, 17.6, 4.9, 8.4, 'dentelle', 0)
    for k, (w, y, z) in enumerate(((5.6, 17, 3.6), (6.8, 14.8, 5.0), (6, 12.6, 5.6))):        # tournure
        a.bloc('jupe', (0, y, z), (w, 2.5, 3.2 + k * 0.4), 'gilet', (-24 + k * 10, 0, 0))
    a.bloc('jupe', (0, 17.6, 5.4), (2, 1.8, 1.2), 'rose')
    for s in (1, -1):
        a.toile('jupe', [P(s, 0.4, 18, 5.6), P(s, 4, 19.4, 5.8), P(s, 4.2, 16.2, 6.2)], 'jupon', veines=[0, 17.6, 5.4], libre=(1,))
        a.toile('jupe', [P(s, 0.3, 17.4, 5.8), P(s, 2.6, 5.4, 9.6), P(s, 0.8, 5, 9.8)], 'jupon', veines=[0, 24, 4], libre=(1,))
        for k, g in enumerate((26, 27, 28)):
            p = anneau(s * g, 3.6 + k * 1.35, 13.4 - k * 4.4)
            a.bloc('jupe', p, (1.4, 1.4, 1), 'rose', (0, s * -20, 45 * (k % 2)))
            a.bloc('jupe', (p[0] + s * 0.8, p[1] - 0.6, p[2]), (0.9, 0.4, 0.7), 'feuille')
    # eventail en aile de chauve-souris
    x, G = e, 'arme_g'
    O = [x, 13.4, -0.8]
    pts = []
    for k in range(6):
        g = math.radians(-65 + k * 26)
        q = [O[0] + math.sin(g) * 6.4 * 0.9, O[1] + math.cos(g) * 6.4 * 0.8, O[2] - 2.4 - 0.3 * k]
        pts.append(q)
        a.membre(G, [O, q], [(0.4, 0.4), (0.3, 0.3)], 'argent')
    for q, z in zip(pts, pts[1:]):
        a.toile(G, [O, q, entre(entre(q, z, 0.5), O, 0.14), z], 'membrane', veines=O, libre=(1, 2))
    return a.m


PALS['marquise']['dentelle_g'] = ('velours', (40, 28, 38))
TOUS = [('maitre', 'Le Maître', maitre), ('duc', 'Le Duc', duc), ('comte', 'Le Comte', comte), ('vicomte', 'Le Vicomte', vicomte), ('marquise', 'La Marquise', marquise)]


def deux(p, nom, v):
    p[nom + '_l'] = v
    p[nom + '_r'] = (v[0], -v[1], -v[2], -v[3], v[4], v[5])
    return p


BUSTE = ('cuisse', 'basques', 'jupe', 'cape', 'bras', 'queue_frac', 'nuee')


def vues():
    """Trois quarts, face et dos de chacun ; puis le visage de pres."""
    o = []
    M = [(n, t, f()) for n, t, f in TOUS]
    for j, (yaw, pitch) in enumerate(((28, -6), (0, -3), (205, -8))):
        for n, t, m in M:
            o.append((t if j == 0 else '', m, PALS[n], D_, None, (), yaw, pitch))
    for n, t, m in M:
        o.append(('', m, PALS[n], D_, None, BUSTE, 20, -3))
    return o, (480, 640), 5
