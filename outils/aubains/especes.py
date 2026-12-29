"""Quatre nouvelles especes pour la cite, trois variantes chacune (apercus) :
arachne (tisserande), encrier (poulpe savant), veilleur (lanterne vivante), lievre (coursier).
Meme repere que aubains.py : 50 de haut environ, sol a y = 0, avant vers -Z ; memes noms d'os pour les bras et l'arme."""
import math
import matieres_aubains as MA
import matieres_epique as ME
import aubains as A
from aubains import losange, jupe
from geo import Model
from formes_epique import P, cote, plume, chaine
from pillard import bourse, volute

ECHELLE = {'arachne': 0.62, 'encrier': 0.60, 'veilleur': 0.66, 'lievre': 0.62}
VARIANTES = {'arachne': ('veuve', 'argiope', 'fantome'), 'encrier': ('pourpre', 'nautile', 'abysse'), 'veilleur': ('ambre', 'follet', 'spectre'), 'lievre': ('garenne', 'boreal', 'cornu')}
N = MA.NAISSANCES
#    trait, trait sombre, feuille (3), lueur, cheveux (3), tissu, tissu 2, bande
N.update({
    'veuve': (('kerat', (34, 30, 40), (112, 100, 128)), ('kerat', (22, 18, 26), (80, 70, 92)), ((60, 10, 20), (150, 20, 36), (230, 50, 56)), (255, 36, 48), ((24, 20, 28), (56, 46, 62), (120, 100, 126)), (40, 32, 48), (140, 22, 38), (206, 180, 130)),
    'argiope': (('kerat', (206, 156, 36), (255, 226, 120)), ('kerat', (36, 30, 34), (104, 92, 96)), ((60, 40, 14), (206, 156, 36), (255, 230, 130)), (255, 206, 60), ((60, 40, 30), (130, 84, 40), (220, 170, 80)), (54, 74, 66), (214, 188, 128), (232, 196, 90)),
    'fantome': (('kerat', (196, 202, 220), (250, 252, 255)), ('kerat', (128, 136, 168), (204, 212, 236)), ((120, 130, 180), (190, 200, 234), (250, 250, 255)), (120, 210, 255), ((170, 176, 200), (216, 220, 236), (255, 255, 255)), (70, 84, 128), (206, 210, 226), (170, 220, 246)),
    'pourpre': (('peau', (138, 62, 126), (92, 36, 96)), ('peau', (222, 158, 190), (190, 116, 160)), ((60, 20, 60), (138, 62, 126), (230, 150, 200)), (255, 206, 90), ((60, 20, 60), (100, 40, 100), (170, 90, 160)), (38, 46, 76), (150, 110, 60), (222, 180, 84)),
    'nautile': (('peau', (226, 190, 160), (196, 140, 112)), ('peau', (244, 224, 204), (222, 186, 160)), ((150, 60, 40), (210, 110, 70), (250, 210, 170)), (90, 230, 220), ((150, 60, 40), (190, 90, 60), (240, 200, 170)), (30, 88, 92), (164, 70, 48), (240, 220, 180)),
    'abysse': (('peau', (34, 48, 78), (18, 26, 50)), ('peau', (70, 104, 140), (44, 70, 106)), ((14, 20, 44), (30, 70, 110), (90, 230, 240)), (90, 255, 240), ((14, 20, 44), (30, 60, 90), (90, 190, 210)), (22, 24, 34), (56, 44, 84), (120, 190, 200)),
    'ambre': (('metal', (62, 58, 62), (156, 146, 140)), ('metal', (42, 38, 44), (110, 102, 104)), ((90, 30, 10), (240, 120, 30), (255, 226, 120)), (255, 160, 40), ((90, 30, 10), (240, 120, 30), (255, 226, 120)), (52, 46, 56), (112, 58, 36), (214, 156, 66)),
    'follet': (('metal', (66, 78, 100), (166, 186, 214)), ('metal', (40, 48, 68), (108, 122, 150)), ((10, 40, 100), (40, 140, 240), (190, 240, 255)), (70, 180, 255), ((10, 40, 100), (40, 140, 240), (190, 240, 255)), (34, 46, 78), (86, 92, 116), (190, 206, 226)),
    'spectre': (('metal', (84, 96, 74), (178, 190, 140)), ('metal', (54, 60, 48), (120, 132, 96)), ((10, 70, 40), (60, 210, 110), (210, 255, 190)), (100, 255, 140), ((10, 70, 40), (60, 210, 110), (210, 255, 190)), (44, 58, 50), (118, 108, 78), (190, 196, 140)),
    'garenne': (('poil', (148, 110, 76), (100, 72, 50)), ('poil', (222, 204, 176), (190, 164, 132)), ((92, 66, 46), (148, 110, 76), (214, 184, 144)), (255, 176, 60), ((92, 66, 46), (148, 110, 76), (214, 184, 144)), (44, 82, 92), (170, 58, 40), (232, 192, 96)),
    'boreal': (('poil', (222, 228, 238), (178, 190, 212)), ('poil', (248, 250, 255), (216, 224, 238)), ((160, 174, 204), (222, 228, 240), (255, 255, 255)), (110, 220, 255), ((160, 174, 204), (222, 228, 240), (255, 255, 255)), (66, 58, 104), (60, 130, 160), (206, 216, 234)),
    'cornu': (('poil', (58, 52, 60), (32, 28, 36)), ('poil', (120, 104, 104), (86, 74, 78)), ((26, 22, 30), (58, 52, 60), (120, 100, 110)), (255, 60, 50), ((26, 22, 30), (58, 52, 60), (120, 100, 110)), (96, 30, 36), (52, 52, 60), (206, 160, 80)),
})
ME.MATIERES.update({'a_verre': ('glace', (96, 170, 176), (220, 255, 250)), 'a_encre': ('peau', (24, 22, 44), (12, 10, 26)), 'a_cire2': ('peau', (170, 36, 34), (120, 18, 22))})


def debut(nom, variante):
    MA.naissance(variante)
    fl = N[variante][2]
    ME.MATIERES['a_feu'] = ('plume',) + fl + ('lueur',)
    ME.MATIERES['a_flamme2'] = ('fumee', fl[1], fl[2], N[variante][3])
    m = Model(nom + '_' + variante)
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 23, 1.5])
    m.bone('torse', 'bassin', [0, 25, 1.5])
    m.bone('cou', 'torse', [0, 38, 0])
    m.bone('tete', 'cou', [0, 42.6, -.6])
    return m


def bras(m, AX, e1, e2, mh, mf, mm, doigts=3, suf='', y=36, serre=False):
    """Bras au meme endroit que le cornu : l'outil et la pose sont partages."""
    for s in (1, -1):
        a, f, mn = 'bras%s_' % suf + cote(s), 'avbras%s_' % suf + cote(s), 'main%s_' % suf + cote(s)
        m.mirror_group('br' + suf)
        m.bone(a, 'torse', P(s, AX, y, -.5)); m.segment(a, P(s, AX, y + 1.6, -.5), [0, -1, 0], 9.4, e1, e1 * 1.06, mh)
        m.bone(f, a, P(s, AX, y - 7.4, -.5)); m.segment(f, P(s, AX, y - 7, -.5), [0, -1, 0], 8.8, e2, e2 * 1.06, mf)
        m.bone(mn, f, P(s, AX, y - 15.6, -.5)); m.cube(mn, [s * AX - e2 * .5, y - 18.2, -.5 - e2 * .55], [e2, 2.8, e2 * 1.1], mm)
        for k in range(doigts):
            z = -.5 + (k - (doigts - 1) / 2) * e2 * .42
            if serre:
                m.horn(mn, P(s, AX + e2 * .2, y - 17.6, z), [-s * .15, -1, 0], 4, .9, mm, parts=3, bend=(-s * .2, 0, 0))
            else:
                m.segment(mn, P(s, AX + e2 * .2, y - 17.6, z), [-s * .2, -1, 0], 2.8, .8, .8, mm)
        m.mirror_group(None)
    if not suf:
        m.bone('arme', 'main_r', [-AX, 18, -1]); m.bone('arme_g', 'main_l', [AX, 18, -1])


def manche(m, x, haut, e=1.0, mat='k_bois', bas=-4):
    a = 'arme'
    m.segment(a, [x, bas, -1], [0, 1, 0], haut - bas, 1.4 * e, 1.4 * e, mat); m.cube(a, [x - 1, 15, -2], [2, 5.4, 2], 'k_cuir')


# ------------------------------------------------------------------------------------------------ 1. arachne
def arachne(v='veuve'):
    """Tisserande : buste de dame sur un corps d'araignee, quatre bras, aiguille geante et bobines."""
    m = debut('arachne', v)
    b, t, h = 'bassin', 'torse', 'tete'
    m.segment(b, [0, 19.5, 8], [0, .06, -1], 13, 11, 7.6, 'a_trait2'); m.segment(b, [0, 23, 6], [0, .1, -1], 8, 7.6, 3, 'a_trait')
    m.bone('abdomen', b, [0, 20, 8])
    q = 'abdomen'
    chaine(m, q, [[0, 20, 8], [0, 23.5, 12], [0, 27, 18], [0, 26, 25], [0, 21.5, 30], [0, 17, 32]], [(6, 6), (14, 12), (18.5, 15.5), (15, 12.5), (8, 7)], ['a_trait2', 'a_trait', 'a_trait', 'a_trait', 'a_trait2'], chev=1.4)
    for k, (y, z, w) in enumerate(((32.2, 14.6, 5), (35.0, 19.6, 6.4), (32.4, 25.8, 4.6))):
        m.segment(q, [0, y - 1.6, z], [0, 1, .15 - .3 * (k == 2)], 2.4, w, w * .8, 'a_lueur', roll=45)
    for s in (1, -1):
        m.mirror_group('ab')
        for k in range(3):                                               # stries et piquants
            m.segment(q, P(s, 7.6 - k * .6, 30 - k * .4, 14 + k * 5), [s * .5, 1, .3], 5, 1.4, 1.4, 'a_trait2'); m.horn(q, P(s, 9, 26, 15 + k * 5), [s, .5, .5], 5, 1.5, 'a_trait2', parts=2)
        m.mirror_group(None)
    m.horn(q, [0, 17.4, 31.4], [0, -.7, 1], 4, 2, 'a_trait2', parts=2)
    m.segment(q, [0, 15.6, 34], [0, -1, .2], 15, .35, .35, 'a_nacre2')
    # huit pattes
    for s in (1, -1):
        for k, (z0, zg, zp, xp) in enumerate(((-3, -10, -18, 17), (0, -4, -7, 24), (4, 6, 9, 24), (7, 14, 24, 18))):
            n = 'patte%d_%s' % (k, cote(s))
            m.mirror_group('p%d' % k)
            m.bone(n, b, P(s, 4.6, 19.5, z0))
            g = P(s, xp * .62, 31 - k % 3, zg)
            j = P(s, xp * .94, 13, zp * .92)
            chaine(m, n, [P(s, 4.6, 19.5, z0), g, j], [(2.8, 3.2), (2.2, 2.4)], ['a_trait2', 'a_trait'], chev=1.2)
            m.horn(n, j, [s * xp * .1, -13, zp * .1], 13.4, 2.0, 'a_trait2', parts=3)
            m.cube(n, [g[0] - 1.8, g[1] - 1.6, g[2] - 1.8], [3.6, 3.2, 3.6], 'k_or2')
            m.mirror_group(None)
    # buste et robe
    chaine(m, t, [[0, 21, .4], [0, 28, -.4], [0, 34, -.6], [0, 38.4, -.4]], [(6.8, 5.2), (8.0, 5.6), (9.0, 5.4)], ['a_tissu2_net', 'a_tissu_net', 'a_tissu_net'])
    for k in range(4):
        m.cube(t, [-1.8, 26 + k * 2.4, -3.8], [3.6, .6, .6], 'k_or')
    jupe(m, b, 25.4, 4.0, 3.4, 13, [-140, -100, -60, 60, 100, 140, 180], 5.0, 'a_tissu', ev=.45, dent=2, z0=0)
    jupe(m, b, 25.8, 4.2, 3.6, 8, [-120, -80, 80, 120, 160, -160], 5.0, 'a_tissu2', ev=.6, dent=1.5, z0=0)
    m.cube(t, [-4.3, 24.6, -3.2], [8.6, 1.8, 6.8], 'k_cuir'); losange(m, t, 0, 25.4, -3.8, 3.0, 'k_or'); losange(m, t, 0, 25.4, -4.2, 1.6, 'a_lueur')
    for k in range(9):                                                   # collerette en toile
        a = math.radians(-120 + k * 30)
        m.segment(t, [math.sin(a) * 3.4, 37.6, .2 + math.cos(a) * 2.8], [math.sin(a), .95, math.cos(a)], 9.6 if k in (3, 4, 5) else 7, 3.6, .4, 'a_tissu2_net'); m.segment(t, [math.sin(a) * 3.6, 38, .4 + math.cos(a) * 3], [math.sin(a), 1.05, math.cos(a)], 10.6, .5, .5, 'k_or2')
    m.segment('cou', [0, 37, 0], [0, 1, -.1], 7, 3.0, 3.0, 'a_peau2')
    m.cube(h, [-3.4, 43.6, -4.4], [6.8, 7.4, 6.8], 'a_peau'); m.segment(h, [0, 45.4, -3.4], [0, -1, -.24], 4.6, 4.0, 2.2, 'a_peau')
    for s in (1, -1):
        m.mirror_group('tt')
        for x, y, e in ((1.7, 46.6, 1.7), (2.7, 48.8, 1.0), (1.1, 49.4, .8)):    # six yeux
            m.cube(h, [s * x - e / 2 - .2, y - .2, -4.7], [e + .4, e * .8 + .4, .4], 'a_ombre'); m.cube(h, [s * x - e / 2, y, -4.95], [e, e * .8, .4], 'a_lueur')
        m.horn(h, P(s, 2.3, 43.6, -4.2), [s * .35, -1, -.5], 4.6, 1.7, 'a_trait2', bend=(-s * .42, 0, .16), parts=3)
        for k in range(4):                                               # chignon et meches
            plume(m, h, P(s, 1 + k * .9, 51 - k * .8, -4 + k * .8), [s * (.4 + k * .2), .5 - k * .4, .9], 9 - k * .6, 3.4, 'a_cheveu' if k % 2 else 'a_cheveu2', roll=s * 20 * k)
        plume(m, h, P(s, 3.5, 50.4, -3.6), [s * .1, -1, -.05], 12, 2.2, 'a_cheveu')
        m.mirror_group(None)
    m.cube(h, [-3.7, 49.6, -3.6], [7.4, 2.2, 6.6], 'a_calotte'); m.cube(h, [-3.6, 44, .4], [7.2, 6.6, 2.4], 'a_calotte')
    m.segment(h, [0, 51, .6], [0, .8, .5], 5.4, 5.8, 5.4, 'a_calotte')
    for d in ([1, .7, .2], [-1, .8, .1], [.3, 1, .5]):
        m.segment(h, [-d[0] * 5, 53.4 - d[1] * 4, 2.6 - d[2] * 3], d, 13, .7, .7, 'k_or'); m.cube(h, [d[0] * 5.2 - .9, 53.4 + d[1] * 5, 2.6 + d[2] * 2.6], [1.8, 1.8, 1.8], 'a_lueur')
    bras(m, 5.6, 2.6, 2.2, 'a_tissu_net', 'a_peau', 'a_trait2')
    for s in (1, -1):
        m.segment('bras_' + cote(s), P(s, 4, 38, -.5), [s, -.2, 0], 5, 5, 3.4, 'a_tissu2_net')
        n = 'petit_' + cote(s)                                           # deuxieme paire, qui file la soie
        m.bone(n, t, P(s, 4.4, 30, -1))
        chaine(m, n, [P(s, 4.4, 30.6, -1), P(s, 8.4, 25, -4), P(s, 3.4, 27.4, -10)], [(2.2, 2.2), (1.8, 1.8)], ['a_tissu_net', 'a_peau']); m.cube(n, [s * 3.0 - .9, 26.6, -12], [1.8, 1.8, 2.4], 'a_trait2')
    m.segment(t, [-3, 27.6, -11.4], [1, 0, 0], 6, .4, .4, 'a_nacre2'); m.segment(t, [-3, 28.6, -10.8], [1, -.3, 0], 6.2, .4, .4, 'a_nacre2'); m.cube(t, [-1.4, 26.2, -12.2], [2.8, 3.4, 2.4], 'a_nacre2')
    x = -5.6                                                             # aiguille geante
    a = 'arme'
    m.segment(a, [x, 4, -1], [0, 1, 0], 42, 1.3, 1.3, 'k_lame'); m.horn(a, [x, 4.4, -1], [0, -1, 0], 9, 1.3, 'k_lame', parts=3)
    for z in (-2.4, .5):
        m.cube(a, [x - .6, 45.6, z - .3], [1.2, 8, 1.4], 'k_acier')
    m.cube(a, [x - .6, 53, -2.7], [1.2, 1.6, 3.9], 'k_acier'); m.cube(a, [x - .8, 17, -2], [1.6, 3, 2], 'k_cuir')
    for k in range(3):
        m.segment(a, [x, 49.6, -1], [.5 - k * .3, -1, .5 + k * .2], 14 - k * 2, .5, .5, 'a_bande')
    for k, (x, mt) in enumerate(((8, 'a_tissu2_net'), (-8, 'a_tissu_net'), (8, 'a_bande'), (-8, 'k_rouge2'))):            # bobines sur les flancs
        y, z = 25.6, 16 + k // 2 * 6
        m.segment(q, [x, y, z], [x / 8, -.25, 0], 6.4, 4.2, 4.2, mt)
        for o in (0, 5.8):
            m.segment(q, [x + x / 8 * o, y - .25 * o, z], [x / 8, -.25, 0], .9, 5.4, 5.4, 'k_bois')
    return m


# ------------------------------------------------------------------------------------------------ 2. encrier
def tentacule(m, b, p, d, L, w, bend, n=6, mat='a_trait', dessous='a_trait2'):
    """Bras de poulpe anguleux, ventouses claires dessous."""
    p, d = list(p), list(d)
    for i in range(n):
        e = w * (1 - .7 * i / n)
        _, f = m.segment(b, p, d, L / n + .5, e, e, mat)
        k = (L / n) / (L / n + .5)
        u = math.sqrt(sum(x * x for x in d))
        if i < n - 1:
            m.segment(b, [p[0], p[1] - e * .34, p[2]], d, L / n * .8, e * .6, e * .5, dessous)
        p = [p[j] + (f[j] - p[j]) * k for j in range(3)]
        d = [d[j] / u + bend(i)[j] for j in range(3)]
    return p


def encrier(v='pourpre'):
    """Savant : un poulpe en grand manteau, qui ecrit, lit et range en meme temps."""
    m = debut('encrier', v)
    b, t, h = 'bassin', 'torse', 'tete'
    for k in range(6):                                                   # tentacules-jambes
        a = math.radians(30 + k * 60)
        s, c = math.sin(a), math.cos(a)
        n = 'jambe%d' % k
        m.bone(n, b, [s * 4, 14, 1.5 + c * 4])
        tentacule(m, n, [s * 3.4, 14.5, 1.5 + c * 3.4], [s * .55, -1, c * .55], 24, 5.6, lambda i, s=s, c=c: [s * (.22 if i < 3 else .1), -.1 if i < 2 else (.75 if i > 2 else .3), c * (.22 if i < 3 else .1)], 7)
    m.segment(b, [0, 11, 1.5], [0, 1, 0], 10, 9, 8, 'a_tissu2_net')
    chaine(m, t, [[0, 19, 1.5], [0, 27, 1], [0, 36.5, .2]], [(10, 8), (12, 9)], 'a_tissu_net')
    jupe(m, b, 21, 5.4, 4.6, 14, [-150, -112, -75, -38, 0, 38, 75, 112, 150], 6, 'a_tissu', ev=.30, dent=2)
    jupe(m, t, 37, 5.6, 4.4, 9, [-150, -112, -75, -38, 0, 38, 75, 112, 150], 6, 'a_tissu2', ev=.55, dent=1.4, z0=.4)
    m.cube(t, [-2, 20, -4.4], [4, 16, .8], 'a_tissu2_net')
    for k in range(4):
        m.cube(t, [-.8, 22 + k * 3.4, -4.9], [1.6, 1.6, .7], 'k_or')
    for k in range(12):                                                  # fraise blanche plissee
        a = math.radians(k * 30)
        m.segment(t, [math.sin(a) * 2, 37.6 + k % 2 * .6, math.cos(a) * 2], [math.sin(a), .12, math.cos(a)], 6, 3.2, 1.0, 'a_nacre2', roll=20 if k % 2 else -20)
    # tete : manteau haut rejete en arriere
    m.segment(h, [0, 41.5, -2.4], [0, 1, .06], 6.5, 9.4, 9, 'a_trait')
    if v == 'nautile':
        p, d = [0, 46.5, 2.5], [0, 1, -.35]                              # coquille en spirale
        for j in range(9):
            w = 13.6 * (1 - j * .085)
            _, f = m.segment(h, p, d, 7.2 * (1 - j * .07), w, w * .86, 'a_nacre' if j % 2 else 'a_brique')
            p = [p[i] + (f[i] - p[i]) * .72 for i in range(3)]
            an = math.radians(110 - (j + 1) * 38)
            d = [0, math.sin(an), math.cos(an)]
    else:
        chaine(m, h, [[0, 46.6, -1.8], [0, 52, .4], [0, 58, 4.6], [0, 62, 10], [0, 63, 14.4]], [(12, 11), (13.4, 12.4), (10.6, 10), (6, 6)], 'a_trait', chev=1.6)
        for s in (1, -1):
            for k in range(3):
                e = 2.8 - k * .6
                m.segment(h, P(s, 4.6 - k * .6, 53 + k * 3.4, -2.6 + k * 3.8), [s * .75, .5, -.5], 1.4, e, e, 'a_lueur' if v == 'abysse' else 'a_trait2', roll=20)
            m.segment(h, P(s, 5.2, 56, 6), [s, .1, .8], 6, .8, 6.4, 'a_trait2')
    for s in (1, -1):
        m.mirror_group('oe')
        m.segment(h, P(s, 3.4, 45.8, -4.4), [s * .55, .1, -1], 3.4, 4.6, 4.4, 'a_trait2'); m.segment(h, P(s, 5.0, 46.1, -7.2), [s * .55, .1, -1], .6, 3.6, 3.2, 'a_lueur'); m.segment(h, P(s, 5.3, 46.2, -7.7), [s * .55, .1, -1], .5, 3.4, .9, 'a_ombre')
        m.segment(h, P(s, 1.0, 48.6, -6.4), [s, .24, 0], 6, 2.4, 1.4, 'a_trait')
        for k in range(2):                                               # moustache de petits tentacules
            tentacule(m, h, P(s, .9 + k * 2.0, 42.6, -6), [s * (.25 + k * .4), -1, -.5], 10 - k * 2, 2.2, lambda i, s=s: [s * .16, .12 * i, -.02], 5)
        m.mirror_group(None)
    m.segment(h, [6.0, 46.2, -8.0], [.55, .1, -1], .8, 5.0, 4.8, 'k_or'); m.segment(h, [6.4, 46.2, -8.7], [.55, .1, -1], .4, 3.6, 3.4, 'a_verre'); m.segment(h, [8.8, 45, -7], [.2, -1, .4], 8, .35, .35, 'k_or2')     # monocle
    # bras principaux (tentacules en manches) et quatre bras de travail
    bras(m, 7.4, 4.0, 3.2, 'a_tissu_net', 'a_trait', 'a_trait', doigts=0)
    for s in (1, -1):
        m.segment('avbras_' + cote(s), P(s, 7.4, 29.4, -.5), [0, -1, 0], 4.6, 5.2, 5.4, 'a_tissu_net'); m.segment('avbras_' + cote(s), P(s, 7.4, 25.4, -.5), [0, -1, 0], 1.0, 5.8, 6, 'k_or')
        m.segment('avbras_' + cote(s), P(s, 7.4, 21, -.5), [-s * .3, -1, -.3], 5, 2.2, 2.2, 'a_trait')
    for s, y, tr in ((1, 33, 'livre'), (-1, 34, 'plume'), (1, 27, 'encre'), (-1, 26, 'rouleau')):
        n = 'tent_%s_%s' % (cote(s), 'h' if y > 30 else 'b')
        m.bone(n, t, P(s, 5, y, 2))
        up = .62 if y > 30 else -.1
        f = tentacule(m, n, P(s, 4.6, y, 2.4), [s, up * .4, .1], 21, 3.8, lambda i, s=s, up=up: [s * .03, up * .32 + (.05 if up < 0 else 0), -.26], 6)
        x, y1, z = f
        if tr == 'livre':
            for i in (-1, 1):
                m.segment(n, [x, y1 + .6, z - 1], [i, .35, 0], 6, 8.4, 1.5, 'a_papier'); m.segment(n, [x, y1 - .4, z - 1], [i, .35, 0], 6.6, 9.4, .7, 'a_tissu2_net')
        elif tr == 'plume':
            m.segment(n, [x, y1 - 5, z - 1], [.1, 1, .1], 9, .6, .6, 'k_or'); plume(m, n, [x + .8, y1 + 2, z - .2], [.25, 1, .35], 14, 4.6, 'a_feuille', roll=30)
        elif tr == 'encre':
            m.cube(n, [x - 2.4, y1 - 1, z - 3.6], [4.8, 4.2, 4.8], 'a_verre'); m.cube(n, [x - 2.6, y1 - 1.4, z - 3.8], [5.2, 2.6, 5.2], 'a_encre'); m.cube(n, [x - 1.2, y1 + 3.2, z - 2.4], [2.4, 1.6, 2.4], 'k_or2')
        else:
            m.segment(n, [x - 4, y1, z - 1], [1, .1, 0], 8, 2.6, 2.6, 'a_papier'); m.segment(n, [x, y1, z - 1.6], [.05, -1, -.1], 12, 6.4, .4, 'a_papier'); m.cube(n, [x - 1, y1 - 7, z - 2.6], [2, 2, .5], 'a_cire2')
    # baton-lutrin a sphere de savoir, livres dans le dos
    manche(m, -7.4, 44, 1, 'k_or2')
    a, x = 'arme', -7.4
    m.cube(a, [x - 2.4, 47, -3.4], [4.8, 4.8, 4.8], 'a_lueur', pivot=[x, 49.4, -1], rotation=[45, 0, 35])
    for k in range(3):
        an = k * 60
        for j in range(8):
            c, s = math.cos(math.radians(j * 45)), math.sin(math.radians(j * 45))
            r = math.radians(an)
            m.segment(a, [x + c * 5 * math.cos(r), 49.4 + s * 5, -1 + c * 5 * math.sin(r)], [-s * math.cos(r), c, -s * math.sin(r)], 3.6, .7, .7, 'k_or') if k < 2 else None
    for k in range(5):
        m.cube(t, [-6 + k % 2, 21 + k * 3, 5.2], [11 - k % 3, 2.8, 7], ('a_tissu2_net', 'k_cuir', 'k_rouge2', 'a_tissu_net', 'k_or2')[k]); m.cube(t, [-5.6 + k % 2, 21.4 + k * 3, 5.6], [10.8 - k % 3, 2.0, 6.9], 'a_papier')
    m.cube(t, [-1, 20, 4.6], [2, 17, 8.4], 'k_corde')
    return m


# ------------------------------------------------------------------------------------------------ 3. veilleur
def veilleur(v='ambre'):
    """Allumeur de reverberes : un manteau vide qui flotte, une cage de fer pour tete et une flamme dedans."""
    m = debut('veilleur', v)
    b, t, h = 'bassin', 'torse', 'tete'
    # manteau creux : dehors tissu, dedans la nuit et des flammes
    tour = [-160, -128, -96, -64, -32, 0, 32, 64, 96, 128, 160]
    jupe(m, b, 26, 5.6, 4.6, 21, tour, 5.8, 'a_tissu', ev=.28, dent=5)
    jupe(m, b, 26, 4.4, 3.6, 15, [-150, -90, -30, 30, 90, 150], 6, 'a_ombre', ev=.16)
    jupe(m, b, 27, 6.2, 5.2, 11, [a + 16 for a in tour[:-1]], 6, 'a_tissu2', ev=.40, dent=3)
    for k in range(5):
        a = k * 1.26
        volute(m, b, [math.sin(a) * 3, 15, 1.5 + math.cos(a) * 3], [math.sin(a) * .25, -1, math.cos(a) * .25 + .15], 15 - k % 2 * 4, 6, mat='a_flamme2', n=2, base=k * 30)
    chaine(m, t, [[0, 25, 1.4], [0, 31, .6], [0, 38.6, 0]], [(9, 7), (12, 8)], 'a_tissu_net')
    for r in range(4):                                                   # cage thoracique de fer ouverte sur la braise
        w = 8.6 - r * .7
        m.cube(t, [-w / 2, 27 + r * 2.8, -4.7], [w, 1.1, 1.2], 'a_trait')
    m.cube(t, [-3.4, 27.4, -4.1], [6.8, 9.4, .5], 'a_lueur'); m.cube(t, [-.7, 26.4, -5.0], [1.4, 11.4, 1.3], 'a_trait2')
    m.cube(b, [-5.6, 23.6, -3.8], [11.2, 2.4, 9.8], 'k_cuir'); losange(m, b, 0, 24.8, -4.6, 3.6, 'k_or')
    for k in range(4):                                                   # bougies et trousseau a la ceinture
        m.cube(b, [3 + k * 1.4 - (k > 1) * 10, 19.4 - k % 2, -4.6], [1.2, 4.6, 1.2], 'a_cire'); m.cube(b, [3.3 + k * 1.4 - (k > 1) * 10, 24 - k % 2, -4.3], [.6, 1, .6], 'a_lueur')
    # tete-lanterne
    m.segment('cou', [0, 37, 0], [0, 1, 0], 5, 2.6, 2.6, 'a_trait2')
    m.cube(h, [-5, 41.4, -5.6], [10, 1.8, 10], 'a_trait'); m.cube(h, [-4, 40.2, -4.6], [8, 1.4, 8], 'a_trait2')
    for i in (-1, 1):
        for j in (-1, 1):
            m.cube(h, [i * 4.2 - .6, 43, -.6 + j * 4.2 - .6], [1.2, 9.4, 1.2], 'a_trait')
    for i in (-1, 1):
        m.cube(h, [i * 4.3 - .3, 43, -1], [.6, 9.4, .8], 'a_trait2')
    m.cube(h, [-5, 52, -5.6], [10, 1.6, 10], 'a_trait')
    H = {'ambre': ((8, 2.4), (5.4, 2.4), (2.6, 3)), 'follet': ((9, 1.6), (4, 5), (1.8, 6)), 'spectre': ((11.4, 1.4), (7.4, 1.8), (3, 1.4))}[v]
    y = 53.4
    for w, hh in H:
        m.cube(h, [-w / 2, y, -.6 - w / 2], [w, hh, w], 'a_trait2'); y += hh
    for k in range(6):                                                   # anneau du haut
        a, c = math.radians(k * 60), math.cos(math.radians(k * 60))
        m.segment(h, [math.sin(a) * 2.2, y + 2 - c * 2.2, -.6], [c, math.sin(a), 0], 2.5, .8, .8, 'k_or2')
    for i in (-1, 1):                                                    # pointes ou cornes selon la variante
        for j in (-1, 1):
            m.horn(h, [i * 4.8, 52.8, -.6 + j * 4.8], [i * .6, 1 if v != 'spectre' else -.5, j * .6], 5 if v == 'follet' else 3.6, 1.4, 'a_trait', parts=2)
    # la flamme, qui est son visage
    m.cube(h, [-2.4, 43.2, -3], [4.8, 5.4, 4.8], 'a_lueur'); m.cube(h, [-1.6, 48.4, -2.2], [3.2, 2.6, 3.2], 'a_lueur')
    for k in range(4):
        plume(m, h, [0, 43.4, -.6], [math.cos(k * 1.57) * .28, 1, math.sin(k * 1.57) * .28], 9, 5.6, 'a_feu', roll=k * 90)
    for s in (1, -1):
        m.segment(h, P(s, .5, 46.2, -3.2), [s, .5, 0], 2.0, .5, 1.3, 'a_ombre')
        m.segment(h, P(s, 0, 44.2, -3.2), [s, .28, 0], 1.9, .5, .7, 'a_ombre')
    # capuche tombee en grand col, epaulieres de fer, chaines
    for a, L in ((-140, 9), (-100, 9), (-62, 11), (-22, 12), (22, 12), (62, 11), (100, 9), (140, 9)):
        r = math.radians(a)
        m.segment(t, [math.sin(r) * 5, 37, .2 + math.cos(r) * 4], [math.sin(r) * .7, .8, math.cos(r) * .7], L * .75, 5.4, .8, 'a_tissu_net')
    bras(m, 8.6, 3.6, 1.8, 'a_ombre', 'a_trait2', 'a_trait', serre=True)
    for s in (1, -1):
        a = 'bras_' + cote(s)
        m.mirror_group('ep')
        for k in range(3):
            m.segment(a, P(s, 5.8 + k * 1.1, 40 - k * 1.8, -.5), [s, -.3 - k * .2, 0], 6.4, 8 - k, 1.3, 'a_trait' if k % 2 == 0 else 'a_trait2')
        m.horn(a, P(s, 10, 40, -.5), [s * .5, 1, 0], 5, 1.6, 'a_trait', parts=3)
        for z in (-1, 0, 1):
            m.segment(a, P(s, 9.6 - abs(z) * .8, 35.6, -.5 + z * 2.4), [s * .18, -1, z * .3], 12 - abs(z) * 2, .5 if z == 0 else 4.4, 4.2 if z == 0 else .5, 'a_tissu')
        m.mirror_group(None)
        for k in range(5):
            m.cube(t, [s * (2 + k * 1.4) - .8, 37.4 - (k * (4 - k)) * .7, -6], [1.6, 1, .6], 'k_fer', pivot=[s * (2 + k * 1.4), 37.8 - (k * (4 - k)) * .7, -5.7], rotation=[0, 0, s * (-40 + k * 20)])
    # perche d'allumeur
    x, a = -8.6, 'arme'
    manche(m, x, 52)
    m.segment(a, [x, 51, -1], [0, .5, -1], 7, 1.2, 1.2, 'a_trait2'); m.segment(a, [x, 54, -6.8], [0, -.4, -1], 4, 1.1, 1.1, 'a_trait2'); m.segment(a, [x, 52.4, -10], [0, -1, 0], 3, .5, .5, 'k_fer')
    m.cube(a, [x - 2.2, 48.4, -12.2], [4.4, 1.2, 4.4], 'a_trait'); m.cube(a, [x - 1.5, 43.6, -11.5], [3, 4.8, 3], 'a_lueur'); m.cube(a, [x - 2.2, 42.6, -12.2], [4.4, 1.1, 4.4], 'a_trait')
    m.horn(a, [x, 51.6, -1], [0, 1, .3], 6, 1.4, 'a_trait', parts=3)
    g = 'arme_g'                                                         # petite flamme au creux de la main gauche
    m.cube(g, [7.5, 11.6, -2.1], [2.2, 3, 2.2], 'a_lueur')
    m.cube(g, [7.9, 9.2, -1.7], [1.4, 2.4, 1.4], 'a_lueur')
    plume(m, g, [8.6, 15.4, -1], [.05, -1, .05], 9.5, 5, 'a_feu', roll=0)
    return m


# ------------------------------------------------------------------------------------------------ 4. lievre
def lievre(v='garenne'):
    """Coursier : grand lievre maigre, lunettes de course, echarpe au vent et sacoches pleines de lettres."""
    m = debut('lievre', v)
    b, t, h = 'bassin', 'torse', 'tete'
    m.segment(b, [0, 19.6, 2.4], [0, 1, -.14], 7, 8.6, 7.4, 'a_trait')
    for s in (1, -1):
        c, ti, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.mirror_group('jb')
        m.bone(c, b, P(s, 3.4, 22, 2.4)); chaine(m, c, [P(s, 3.4, 23.6, 3.4), P(s, 4.2, 18, .4), P(s, 4.6, 13.4, -4)], [(5.6, 8.6), (4.4, 6.0)], ['a_tissu2_net', 'a_tissu2_net'])
        m.bone(ti, c, P(s, 4.6, 13.4, -3.6)); m.segment(ti, P(s, 4.6, 14.4, -4.2), [0, -.86, 1], 13, 3.0, 3.4, 'a_trait'); m.segment(ti, P(s, 4.6, 13.4, -4.6), [0, -.86, 1], 4, 3.8, 4.4, 'k_cuir')
        m.bone(p, ti, P(s, 4.6, 5.6, 5.2)); m.segment(p, P(s, 4.6, 6.4, 5.4), [0, -.62, -1], 8, 2.6, 2.6, 'a_trait'); m.segment(p, P(s, 4.6, 1.2, 1), [0, 0, -1], 9.4, 3.4, 2.4, 'a_trait2')
        for k in range(3):
            m.cube(p, [s * 4.6 - 1.7, .1, -1 - k * 2.4], [3.4, 2.7, 1.1], 'k_sac')
        for k in (-1, 0, 1):
            m.horn(p, P(s, 4.6 + k * 1.1, .8, -8), [0, -.1, -1], 2, .9, 'k_serre', parts=2)
        m.mirror_group(None)
    for k in range(5):                                                   # queue courte
        plume(m, b, [0, 21.6, 5.6], [math.cos(k * 1.26) * .5, .7 + math.sin(k * 1.26) * .5, 1], 6, 3.6, 'a_cheveu')
    chaine(m, t, [[0, 24.6, 1.6], [0, 31, 0], [0, 38.4, -2.2]], [(7.4, 5.8), (10, 7)], 'a_tissu_net')
    m.cube(t, [-1.6, 26, -5.0], [3.2, 11, 1.8], 'a_tissu2_net')
    m.cube(t, [-4.6, 23.8, -2.8], [9.2, 2.4, 8], 'k_cuir'); losange(m, t, 0, 25, -3.4, 3, 'k_or'); losange(m, t, 0, 25, -3.8, 1.5, 'a_lueur')
    m.bone('manteau', b, [0, 25, 3])                                     # basques fendues, soulevees par la course
    jupe(m, 'manteau', 25, 4.2, 3.6, 17, [-62, -22, 22, 62], 5.4, 'a_tissu', ev=.62, dent=3)
    jupe(m, 'manteau', 25, 4.6, 3.6, 8, [-105, -135, 105, 135], 5.0, 'a_tissu', ev=.3, dent=1)
    # sacoches et lettres
    m.segment(t, [4.8, 38.4, -4.8], [-1, -1.35, .1], 17, 1.6, .7, 'k_cuir')
    for s, y in ((-1, 17), (1, 16)):
        x = s * 7.2
        m.cube(b, [x - 2.6, y, -2.6], [5.2, 6.6, 8.4], 'k_cuir'); m.cube(b, [x - 2.9, y + 4, -2.9], [5.8, 3, 9], 'k_cuir2'); m.cube(b, [x + s * 2.7 - .4, y + 3.2, .6], [.8, 2, 2], 'k_or')
        for k in range(4):
            m.segment(b, [x - 1.4 + k % 2 * 2, y + 6, -1 + k * 1.6], [(k % 3 - 1) * .2, 1, (k % 2 - .5) * .4], 5 + k % 2, 3.8, .4, 'a_papier', roll=90 * (k % 2)); m.cube(b, [x - 1.6 + k % 2 * 2, y + 8.6, -1.4 + k * 1.6], [.9, .9, .5], 'a_cire2')
    m.segment(t, [-6, 33.6, 6.4], [1, .12, 0], 12, 3.6, 3.6, 'a_papier')                                   # grand rouleau dans le dos
    for x in (-6.4, 5.2):
        m.segment(t, [x, 33.6 + (x + 6) * .12, 6.4], [1, .12, 0], 1.4, 4.4, 4.4, 'k_or2')
    # tete longue de lievre
    m.segment('cou', [0, 37, -1.6], [0, 1, -.35], 7, 4.4, 4.8, 'a_trait')
    m.cube(h, [-3.3, 43.4, -7], [6.6, 6.6, 7.4], 'a_trait'); m.segment(h, [0, 45.6, -6.4], [0, -.32, -1], 5.4, 4.6, 4.0, 'a_trait'); m.segment(h, [0, 43.2, -9.6], [0, -.2, -1], 2.4, 3.4, 2.6, 'a_trait2')
    m.cube(h, [-.9, 44.2, -12.3], [1.8, 1.2, .8], 'k_gueule'); m.cube(h, [-.8, 40.6, -11.6], [1.6, 1.9, .6], 'k_os')
    for s in (1, -1):
        m.mirror_group('lv')
        m.cube(h, [s * 3.35 - .3, 46, -6.2], [.6, 2.4, 2.8], 'a_ombre'); m.cube(h, [s * 3.6 - .3, 46.3, -5.8], [.6, 1.8, 1.8], 'a_lueur')
        m.segment(h, P(s, 3.0, 48.8, -7.6), [s * .1, .06, 1], 5, 1.2, 1.0, 'a_trait2')
        for k in range(3):
            m.segment(h, P(s, 1.5, 43.4 - k * .4, -10.8), [s, .1 - k * .16, .3], 6, .25, .25, 'k_os')
            plume(m, h, P(s, 3, 44.6 - k, -3), [s * .5, -.35 - k * .1, .8], 5.4, 2.4, 'a_cheveu', roll=s * 40)
        # lunettes relevees sur le front
        m.segment(h, P(s, 1.9, 49.8, -6.4), [0, .45, -1], 2, 3.2, 3.0, 'k_or2'); m.segment(h, P(s, 1.9, 50.7, -8.2), [0, .45, -1], .5, 2.2, 2.0, 'a_verre')
        # tres longues oreilles anguleuses, rejetees en arriere
        o = 'oreille_' + cote(s)
        m.bone(o, h, P(s, 1.9, 49.6, -1.6))
        q, d = P(s, 1.9, 49.4, -1.6), [s * .22, 1, .30]
        for j, (w, L) in enumerate(((3.0, 4), (4.4, 6), (4.0, 6), (2.6, 5), (1.2, 3))):
            if s < 0 and j == 4:
                break                                                    # oreille entaillee
            _, f = m.segment(o, q, d, L + .5, w, 1.2, 'a_trait' if j < 3 else 'a_trait2'); m.segment(o, [q[0], q[1] - .2, q[2] - .75], d, L, w * .55, .4, 'a_peau_rose')
            q = [q[i] + (f[i] - q[i]) * .92 for i in range(3)]; d = [d[0] + s * .10, d[1], d[2] + .20]
        m.cube(o, [s * 3.6 - 1.2, 57, .6], [2.4, .9, 2.0], 'k_or', pivot=[s * 3.6, 57, 1], rotation=[-20, 0, -s * 12])
        m.mirror_group(None)
    m.cube(h, [-3.6, 48.8, -7.2], [7.2, 1.1, 7.8], 'k_cuir')
    if v == 'cornu':
        A.cornes(m, h, 'foret', 50, -4.6, 2.0, .85)
        for c in m.by_name[h].cubes:
            if c.mat in ('a_feuille',):
                c.mat = 'a_vide_'
        m.by_name[h].cubes[:] = [c for c in m.by_name[h].cubes if c.mat != 'a_vide_']
        for c in m.by_name[h].cubes:
            if c.uvkey and c.uvkey[0] == 'cn':
                c.mat = 'k_os'
    if v == 'boreal':                                                    # col de fourrure du nord
        for k in range(12):
            a = math.radians(k * 30)
            plume(m, t, [math.sin(a) * 3.6, 38.6, -1.8 + math.cos(a) * 3.2], [math.sin(a), -.35, math.cos(a)], 6.6, 3.8, 'a_cheveu')
    m.cube('cou', [-4, 37.6, -5.4], [8, 3.4, 7.6], 'a_bande')            # echarpe au vent
    m.bone('echarpe', 'cou', [2.4, 39.6, 2])
    for x, dy, L, r in ((1.6, .16, 21, 12), (3.0, -.06, 16, -16)):
        m.segment('echarpe', [x, 39.6, 1.6], [.18, dy, 1], L * .5, 3.4, .45, 'a_bande', roll=r); m.segment('echarpe', [x + .09 * L, 39.6 + dy * L * .5, 1.6 + L * .49], [.3, dy + .22, 1], L * .5, 3.8, .45, 'a_bande', roll=r + 20)
    bras(m, 6.4, 3.4, 2.8, 'a_tissu_net', 'a_trait', 'a_trait2')
    for s in (1, -1):
        m.segment('avbras_' + cote(s), P(s, 6.4, 28.2, -.5), [0, -1, 0], 5, 3.8, 4, 'k_cuir'); m.cube('avbras_' + cote(s), [s * 6.4 - 2.1, 25, -2.7], [4.2, .9, 4.4], 'k_or2')
        m.segment('bras_' + cote(s), P(s, 4, 38, -.5), [s, -.35, 0], 6, 5.4, 1.4, 'k_cuir')
    x, a = -6.4, 'arme'                                                  # baton de route : cor postal et fanion
    manche(m, x, 48)
    m.segment(a, [x, 47.4, -1], [0, 1, 0], 3, 2, 2, 'k_or'); m.segment(a, [x, 46.4, -.4], [.1, .1, 1], 12, 7, .5, 'a_tissu2', roll=90)
    q, d = [x, 39.6, -2.6], [0, .2, -1]
    for j in range(9):                                                   # cor enroule
        w = 1.1 + j * .16 + (j > 6) * (j - 6) * 1.1
        _, f = m.segment(a, q, d, 2.7, w, w, 'k_or'); q = [q[i] + (f[i] - q[i]) * .85 for i in range(3)]
        an = math.radians(170 - (j + 1) * 42)
        d = [.12, math.sin(an), math.cos(an)]
    return m


ME.MATIERES.update({'a_nacre2': ('peau', (240, 236, 232), (210, 206, 220)), 'a_peau_rose': ('peau', (214, 150, 140), (180, 112, 108))})
TOUTES = {'arachne': arachne, 'encrier': encrier, 'veilleur': veilleur, 'lievre': lievre}


def pose(esp):
    p = {'bras_r': (14, 0, -14, 0, 0, 0), 'avbras_r': (56, 0, 6, 0, 0, 0), 'arme': (-70, 0, 8, 0, 0, 0), 'bras_l': (-6, 0, 14, 0, 0, 0), 'avbras_l': (30, 0, 0, 0, 0, 0)}
    if esp == 'veilleur':
        p.update({'bras_l': (36, 0, 16, 0, 0, 0), 'avbras_l': (74, 0, 0, 0, 0, 0), 'arme_g': (70, 0, 0, 0, 0, 0), 'root': (0, 0, 0, 0, 3, 0)})
    if esp == 'lievre':
        p.update({'cuisse_l': (16, 0, 0, 0, 0, 0), 'cuisse_r': (-10, 0, 0, 0, 0, 0), 'torse': (-8, 0, 0, 0, 0, 0), 'cou': (8, 0, 0, 0, 0, 0), 'bras_r': (22, 0, -14, 0, 0, 0)})
    return p
