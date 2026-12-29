"""Set 2 des Aubains : quatre variantes de clans deja en jeu (corbeau, sirene, tortue, arkhan) et quatre inedites,
chacune faite pour un metier de la cite (batisseur, fermier, mineur, eleveur).  Elles reprennent les trois corps de aubains.py."""
import math
import aubains as A
import matieres_aubains as MA
import matieres_epique as ME
from aubains import losange, jupe
from formes_epique import P, cote, plume, chaine
from pillard import lame_courbe, bourse, volute, cape

CORPS = {'corbeau': 'cornu', 'sirene': 'masque', 'tortue': 'fele', 'arkhan': 'cornu', 'batisseur': 'fele', 'fermier': 'cornu', 'mineur': 'masque', 'eleveur': 'cornu'}
A.METIER.update({'corbeau': 'perchoir', 'sirene': 'trident', 'tortue': 'theiere', 'arkhan': 'chandelier', 'batisseur': 'truelle', 'fermier': 'faux', 'mineur': 'pioche', 'eleveur': 'houlette'})
MA.NAISSANCES.update({
    'corbeau': (('kerat', (48, 48, 62), (150, 158, 186)), ('kerat', (30, 30, 42), (96, 102, 126)), ((18, 18, 32), (44, 48, 86), (104, 104, 186)), (255, 120, 24),
                ((18, 18, 32), (40, 42, 74), (92, 86, 160)), (112, 28, 34), (44, 46, 70), (206, 148, 44)),
    'sirene': (('ecaille', (76, 178, 176), (26, 92, 118)), ('ecaille', (40, 108, 136), (18, 50, 84)), ((130, 34, 62), (232, 92, 88), (255, 190, 150)), (110, 255, 216),
               ((20, 60, 80), (40, 130, 140), (150, 230, 210)), (26, 66, 92), (176, 88, 84), (232, 222, 200)),
    'tortue': (('ecaille', (112, 156, 92), (56, 92, 60)), ('carapace', (120, 92, 54), (56, 42, 30), (104, 150, 78)), ((170, 50, 100), (240, 130, 160), (255, 226, 226)), (150, 255, 180),
               ((40, 60, 36), (90, 120, 60), (170, 190, 100)), (52, 96, 86), (202, 186, 146), (196, 60, 48)),
    'arkhan': (('peau', (84, 22, 34), (44, 10, 20)), ('peau', (40, 32, 42), (20, 16, 24)), ((30, 10, 16), (120, 14, 30), (220, 40, 50)), (255, 34, 54),
               ((120, 120, 134), (186, 186, 200), (244, 244, 252)), (34, 28, 40), (134, 16, 32), (200, 204, 216)),
    'batisseur': (('metal', (188, 104, 62), (255, 190, 136)), ('metal', (66, 142, 124), (156, 224, 200)), ((66, 142, 124), (110, 180, 156), (190, 236, 214)), (255, 190, 70),
                  ((40, 30, 26), (80, 56, 40), (130, 90, 56)), (172, 112, 44), (84, 60, 48), (240, 212, 136)),
    'fermier': (('bois', (210, 172, 88), (152, 112, 52)), ('bois', (156, 114, 56), (100, 70, 36)), ((146, 104, 40), (222, 178, 76), (252, 230, 140)), (255, 160, 34),
                ((146, 104, 40), (222, 178, 76), (252, 230, 140)), (74, 62, 58), (122, 42, 36), (190, 150, 84)),
    'mineur': (('glace', (118, 58, 190), (232, 190, 255)), ('pierre', (82, 76, 92), (50, 46, 60)), ((70, 30, 120), (150, 90, 220), (236, 200, 255)), (206, 120, 255),
               ((40, 30, 50), (80, 60, 100), (150, 110, 190)), (60, 56, 68), (118, 80, 48), (214, 156, 66)),
    'eleveur': (('laine', (238, 230, 216), (180, 168, 158)), ('corne', (206, 172, 122), (112, 80, 54)), ((150, 130, 120), (216, 204, 190), (252, 248, 238)), (120, 214, 255),
                ((150, 134, 124), (220, 208, 194), (252, 248, 240)), (96, 60, 42), (60, 92, 84), (220, 184, 120)),
})
ME.MATIERES.update({
    'a_plat': ('peau', (176, 182, 196), (136, 142, 160)), 'a_nacre': ('peau', (236, 226, 220), (196, 190, 220)), 'a_corail': ('corne', (236, 96, 88), (255, 190, 160)), 'a_brique': ('pierre', (164, 80, 58), (106, 48, 40)),
    'a_aile': ('tissu', (70, 14, 26), (30, 8, 16), (70, 14, 26)), 'a_bambou': ('corne', (170, 186, 90), (110, 134, 60)), 'a_cire': ('peau', (236, 226, 200), (206, 190, 156)),
    'a_citrouille': ('peau', (220, 112, 30), (170, 74, 22)), 'a_paille': ('plume', (150, 108, 44), (220, 178, 80), (250, 228, 140)),
})


# ------------------------------------------------------------------------------------------------ petits compagnons et morceaux
def corbillat(m, b, x, y, z, e=1.0, s=-1):
    """Un corbeau pose, regard vers l'avant."""
    m.segment(b, [x, y + 2.4 * e, z + 2.4 * e], [0, .45, -1], 5.4 * e, 3.2 * e, 3.4 * e, 'k_corps')
    m.cube(b, [x - 1.5 * e, y + 4.4 * e, z - 4.4 * e], [3 * e, 2.9 * e, 3 * e], 'k_tete')
    m.segment(b, [x, y + 5.7 * e, z - 4.2 * e], [0, -.25, -1], 3.4 * e, 1.2 * e, 1.3 * e, 'k_bec')
    for i in (1, -1):
        m.cube(b, [x + i * 1.55 * e - .15, y + 5.6 * e, z - 3.9 * e], [.3, 1.0 * e, 1.0 * e], 'k_oeil')
        for k in range(2):
            plume(m, b, [x + i * 1.8 * e, y + (4.2 - k) * e, z - 1.4 * e], [i * .12, -.35, 1], (7.5 - k) * e, 2.8 * e, 'k_pl' if k else 'k_pl2', droit=True)
        m.cube(b, [x + i * .8 * e - .3, y, z - .4], [.6, 1.8 * e, .6], 'k_patte')
    for i in (-1, 0, 1):
        plume(m, b, [x, y + 2.4 * e, z + 2 * e], [i * .25, -.25, 1], 6 * e, 2 * e, 'k_plb')


def corail(m, b, p, d, L, w, n=3):
    _, f = m.segment(b, p, d, L, w, w, 'a_corail')
    if n:
        a, c = n * 1.9, .75
        for i in (1, -1):
            corail(m, b, list(f), [d[0] + i * c * math.cos(a), d[1] + .25, d[2] + i * c * math.sin(a)], L * .72, w * .74, n - 1)
    else:
        m.cube(b, [f[0] - w * .6, f[1] - w * .4, f[2] - w * .6], [w * 1.2, w * 1.0, w * 1.2], 'a_lueur')


def lotus(m, b, p, e=1.0):
    for r, (n, ev, L) in enumerate(((6, 1.5, 5.4), (5, .7, 5.0), (4, .25, 4.0))):
        for k in range(n):
            a = k * 2 * math.pi / n + r * .5
            plume(m, b, p, [math.sin(a) * ev, 1, math.cos(a) * ev], L * e, 3.6 * e, 'a_feuille')
    m.cube(b, [p[0] - .9 * e, p[1] + .4, p[2] - .9 * e], [1.8 * e, 2.4 * e, 1.8 * e], 'a_lueur')


def vide(m, *os_):
    for o in os_:
        m.by_name[o].cubes[:] = []


def unit(d):
    n = math.sqrt(sum(x * x for x in d))
    return [x / n for x in d]


A.POUSSES.update({
    'corbeau': lambda m, b, o, q, L, e, i: plume(m, b, o, q, L * 1.5, 3.4 * e, 'k_plb2' if i % 2 else 'k_plb', roll=i * 50),
    'sirene': lambda m, b, o, q, L, e, i: corail(m, b, o, q, L * .5, 1.5 * e, 1),
    'tortue': lambda m, b, o, q, L, e, i: lotus(m, b, [o[0] + q[0] * 3 * e, o[1] + q[1] * 1.5 * e, o[2] + q[2] * 3 * e], .8 * e) if i % 2 == 0 else m.segment(b, o, q, L * 1.3, 1.5 * e, 1.5 * e, 'a_bambou'),
    'arkhan': lambda m, b, o, q, L, e, i: m.horn(b, o, q, L, 1.8 * e, 'k_fer2', parts=3),
    'batisseur': lambda m, b, o, q, L, e, i: (m.segment(b, o, q, L * (.8 + i % 3 * .2), 2.2 * e, 2.2 * e, 'a_trait2' if i % 2 else 'a_trait'),
                                            m.segment(b, [o[k] + unit(q)[k] * L * (.75 + i % 3 * .2) for k in range(3)], q, 1.4 * e, 3.2 * e, 3.2 * e, 'k_or2')),
    'fermier': lambda m, b, o, q, L, e, i: plume(m, b, o, q, L * 1.3, 2.2 * e, 'a_paille', roll=i * 40),
    'mineur': lambda m, b, o, q, L, e, i: m.horn(b, o, q, L * 1.4, 3.0 * e, 'a_trait', parts=3),
    'eleveur': lambda m, b, o, q, L, e, i: m.segment(b, o, q, L * .5, 3.4 * e, 3.4 * e, 'a_trait'),
})


# ------------------------------------------------------------------------------------------------ outils
def perchoir(m, a, x):
    m.segment(a, [x, 45, -1], [0, .5, -1], 6, 1.4, 1.4, 'k_bois'); m.segment(a, [x, 45, -1], [0, .5, 1], 5, 1.2, 1.2, 'k_bois')
    m.cube(a, [x - .8, 47.2, -8], [1.6, 1.4, 4.5], 'k_or2'); corbillat(m, a, x, 48.6, -5.4, 1.05)
    for k in range(3):
        plume(m, a, [x, 44, -1 + (k - 1)], [.25, -1, (k - 1) * .3], 9 - k % 2 * 2, 2.6, 'k_plb2', droit=True)


def trident(m, a, x):
    m.cube(a, [x - 1.3, 43, -5.6], [2.6, 2.2, 9.2], 'k_or2')
    for z, L in ((-4.8, 9), (-1, 13), (2.8, 9)):
        m.segment(a, [x, 45, z], [0, 1, 0], L, 1.0, 1.6, 'k_lame')
        lame_courbe(m, a, [x, 44.6 + L, z], [0, -.7, 1 if z > -1 else -1], (0, -.3, 0), 3.4, 1.4, 2)
    for k in range(3):                                                   # poissons pendus
        y = 41 - k * 5.5
        m.segment(a, [x, y, -2], [0, -.2, -1], 2.4, .4, .4, 'k_corde')
        m.cube(a, [x - .8, y - 5.4, -5.6], [1.6, 4.4, 2.6], 'a_trait' if k % 2 else 'a_nacre'); plume(m, a, [x, y - 5, -4.3], [0, -1, 0], 2.8, 3, 'a_feuille', droit=True)
        m.cube(a, [x - .95, y - 2.4, -5.2], [1.9, .8, .8], 'a_ombre')


def theiere(m, a, x):
    m.segment(a, [x, 45, -1], [0, .25, -1], 8, 1.3, 1.3, 'a_bambou'); m.segment(a, [x, 45, -1], [0, .4, 1], 5, 1.2, 1.2, 'a_bambou')
    c = [x, 38, -8.2]
    m.segment(a, [x, 46.8, -8.2], [0, -1, 0], 4, .4, .4, 'k_corde')
    m.cube(a, [c[0] - 3, c[1] - 1, c[2] - 3], [6, 4, 6], 'a_marmite'); m.cube(a, [c[0] - 2.2, c[1] + 3, c[2] - 2.2], [4.4, 1, 4.4], 'k_or2'); m.cube(a, [c[0] - .7, c[1] + 4, c[2] - .7], [1.4, 1.2, 1.4], 'a_lueur')
    m.segment(a, [x, 38, -11], [0, .8, -1], 4, 1.3, 1.3, 'a_marmite'); volute(m, a, [x, 41, -14], [0, 1, -.2], 9, 4)
    m.cube(a, [x - 1.8, 38.6, 2.2], [3.6, 5.4, 3.6], 'a_papier'); m.cube(a, [x - 1.2, 38.0, 2.8], [2.4, .8, 2.4], 'a_lueur'); m.cube(a, [x - 2.2, 44, 1.8], [4.4, .9, 4.4], 'k_or2')


def chandelier(m, a, x):
    m.cube(a, [x - 1.5, 44, -2.5], [3, 2, 3], 'k_fer'); losange(m, a, x, 42.4, -2.6, 2.6, 'k_rubis')
    for z, y in ((-6, 48), (-1, 51), (4, 48)):
        if z != -1:
            m.segment(a, [x, 45, -1], [0, .5, (z + 1) / 5], 5.6, 1.0, 1.0, 'k_fer2')
        else:
            m.segment(a, [x, 45, -1], [0, 1, 0], 6, 1.2, 1.2, 'k_fer2')
        m.cube(a, [x - 1.7, y - .4, z - 1.7], [3.4, .9, 3.4], 'k_fer'); m.cube(a, [x - .9, y + .4, z - .9], [1.8, 4.2, 1.8], 'a_cire'); m.cube(a, [x - .5, y + 4.6, z - .5], [1.0, 2.2, 1.0], 'a_lueur')
        m.cube(a, [x - 1.1, y - 1.8, z + .3], [.7, 3, .7], 'a_cire')


def truelle(m, a, x):
    m.segment(a, [x, 45, -1], [0, 1, 0], 4, 1.8, 1.8, 'k_or2')
    for k, w in enumerate((5, 9, 11, 8.5, 5.5, 2.5)):
        m.cube(a, [x - .5, 48.4 + k * 2.5, -1 - w / 2], [1.0, 2.7, w], 'a_plat')
    m.cube(a, [x - .8, 48.4, -1.5], [1.6, 9, 1], 'k_fer2'); m.cube(a, [x + .4, 51, -4], [1.2, 4, 5.4], 'a_pierre')


def faux(m, a, x):
    m.cube(a, [x - 1.3, 44, -2.4], [2.6, 3.4, 2.8], 'k_fer2'); m.segment(a, [x, 27, -1], [0, .2, 1], 4.5, 1.2, 1.2, 'k_bois')
    lame_courbe(m, a, [x, 46, -1.6], [0, .34, -1], (0, -.26, .05), 25, 4.6, 8, ep=.8)
    for k in range(4):
        plume(m, a, [x, 43.6, -1], [.3 - k * .2, -1, .3 - k * .2], 7, 2, 'a_paille')


def pioche(m, a, x):
    m.cube(a, [x - 1.8, 41, -3], [3.6, 4.6, 4], 'k_fer2')
    for s in (1, -1):
        p, d = [x, 43.4, -1 + s * 1.6], [0, .22, s]
        for j in range(5):
            w = 3.4 - j * .55
            _, f = m.segment(a, p, d, 3.2, w * .7, w, 'k_fer' if j < 3 else 'a_trait')
            p = [p[k] + (f[k] - p[k]) * .88 for k in range(3)]
            d = [0, d[1] - .24, d[2]]


def houlette(m, a, x):
    p, d = [x, 45, -1], [0, 1, .1]
    for j in range(9):
        _, f = m.segment(a, p, d, 3.4, 1.5, 1.5, 'k_bois')
        p = [p[k] + (f[k] - p[k]) * .86 for k in range(3)]
        t = math.radians(84 + j * 33)
        d = [0, math.sin(t), math.cos(t)]
    m.segment(a, [x, 44, -2], [0, -.3, -1], 3, .5, .5, 'k_corde')
    m.cube(a, [x - 1.5, 38.6, -6.4], [3, 3.6, 3], 'k_or'); m.cube(a, [x - 1.9, 37.8, -6.8], [3.8, 1, 3.8], 'k_or2'); m.cube(a, [x - .5, 36.8, -5.4], [1, 1, 1], 'a_lueur')
    for k in range(3):
        m.segment(a, [x + .5, 43.6, -1.6 + k * .7], [.2, -1, k * .2 - .2], 8 - k, 1.8, .35, 'a_tissu2')


A.OUTILS.update({f.__name__: f for f in (perchoir, trident, theiere, chandelier, truelle, faux, pioche, houlette)})


# ------------------------------------------------------------------------------------------------ clans
def corbeau():
    """Clan des corbeaux pillards, eclaireur : demi-masque a bec, cape de plumes qui fume, corbeau sur son perchoir."""
    m = A.cornu('corbeau')
    h, t = 'tete', 'torse'
    cape(m, 14, 38, 27)
    m.cube(h, [-2.9, 45.6, -5.6], [5.8, 1.2, 1.4], 'k_bec2')
    chaine(m, h, [[0, 46.0, -4.8], [0, 45.8, -8.6], [0, 44.6, -12], [0, 42.4, -14.2]], [(4.4, 3.4), (3.2, 2.8), (2.0, 1.9)], 'k_bec')
    for s in (1, -1):
        m.mirror_group('cb')
        m.segment(h, P(s, 1.2, 46.2, -5.4), [s, .1, .75], 5.4, 1.0, 1.0, 'k_or2')
        for k in range(5):                                               # couronne de plumes en guise de cornes
            plume(m, h, P(s, 2.6 + k * .25, 51.6 - k * 1.5, -2.6 + k * .5), [s * (.35 + k * .2), 1 - k * .22, .55 + k * .1], 14 - k * 1.2, 3.8, 'k_plb2' if k % 2 else 'k_plb', roll=s * 20 * k)
        m.horn(h, P(s, 2.4, 51.4, -3.2), [s * .3, .9, -.1], 7, 2.0, 'k_os', bend=(-s * .02, 0, -.18), parts=4)
        for k in range(4):
            plume(m, t, P(s, 3.6 + k * 1.6, 39.6 - k * .8, 1.4), [s * .6, .55 - k * .2, .5], 9, 4.0, 'k_pl' if k % 2 else 'k_pl2', roll=s * 30)
            plume(m, 'bras_' + cote(s), P(s, 7.6, 37.4, -3 + k * 1.8), [s * .4, -1, 0], 10, 3.0, 'k_plb' if k % 2 else 'k_pl', droit=True)
        m.mirror_group(None)
    for k in range(4):                                                   # couteaux de jet et breloques volees
        m.segment(t, [3.2 - k * 2.0, 36.0 - k * 2.2, -4.6], [-.3, -1, 0], 3.6, .9, .5, 'k_lame')
    m.cube('bassin', [-6.4, 18.6, -2.4], [2.8, 2.8, 2.8], 'k_os2')
    return m


def sirene():
    """Clan des sirenes, pecheur : capuche en gueule de baudroie, leurre lumineux, corail et nageoires."""
    m = A.masque('sirene')
    h, g = 'tete', 'hotte'
    m.cube(h, [-3.9, 29.6, -11.2], [7.8, 9.2, 1.8], 'a_nacre'); m.segment(h, [0, 37.6, -11.2], [0, -1, -.16], 6, 1.4, 1.4, 'a_nacre')
    for s in (1, -1):
        m.mirror_group('sr')
        m.cube(h, [s * 2.2 - 1.3, 33.4, -11.9], [2.6, 2.6, .9], 'a_ombre'); m.cube(h, [s * 2.2 - .85, 33.8, -12.2], [1.7, 1.7, .6], 'a_lueur')
        for k in range(3):
            m.cube(h, [s * 3.3 - .3, 30.2 + k * 1.0, -11.5], [.6, .45, .5], 'a_trait2')
        # gueule : machoire en avant et longues dents
        m.segment(h, P(s, 5.0, 28.4, -4.6), [-s * .10, -.05, -1], 11.4, 2.0, 2.6, 'a_trait2')
        for k in range(4):
            m.horn(h, P(s, 4.8 - k * .15, 29.0, -8 - k * 2.4), [s * .1, 1, -.05], 2.8 + k % 2 * 1.4, 1.0, 'k_os', parts=3)
            if k in (1, 3):
                m.horn(h, P(s, .6 + k * 1.2, 40.6 - k * .7, -11.8), [0, -1, -.12], 3.0, .9, 'k_os', parts=2)
        for k in range(5):                                               # nageoires en eventail
            plume(m, h, P(s, 5.8, 38 - k * 1.5, -5), [s * 1, .7 - k * .38, .55], 11 - abs(k - 1.5), 3.6, 'a_feuille', roll=s * 50)
        corail(m, h, P(s, 3.8, 40.6, -3), [s * .5, 1, .3], 5.2, 1.9, 2)
        m.mirror_group(None)
    m.segment(h, [0, 28.2, -14.6], [0, 0, -1], 2, 10, 2.6, 'a_trait2')
    for k in range(4):
        m.horn(h, [-4.2 + k * 2.8, 29.0, -15.6], [0, 1, -.1], 2.0 + (k % 3 == 0) * 3, 1.1, 'k_os', parts=3)
    p, d = [0, 42, -8], [0, 1, -.3]                                      # leurre
    for j in range(6):
        _, f = m.segment(h, p, d, 3.4, .9, .9, 'a_trait2')
        p = [p[k] + (f[k] - p[k]) * .9 for k in range(3)]
        d = [0, d[1] - .32, d[2] - .14]
    m.cube(h, [p[0] - 1.4, p[1] - 2.6, p[2] - 1.4], [2.8, 2.8, 2.8], 'a_lueur', pivot=[p[0], p[1] - 1.2, p[2]], rotation=[0, 45, 0])
    for k in range(4):                                                   # filet et poissons sur la hotte
        m.segment(g, [-6.8, 32 - k * 4, 6], [0, -.1, 1], 9, .5, .5, 'k_corde'); m.segment(g, [-6.8, 33, 6.4 + k * 2.7], [0, -1, 0], 16, .5, .5, 'k_corde')
        z = 7 + k * 2.4
        m.cube(g, [6.6, 22 - k % 2, z], [1.6, 7, 2.2], 'a_trait' if k % 2 else 'a_nacre'); plume(m, g, [7.4, 22.4 - k % 2, z + 1.1], [0, -1, 0], 3.4, 3, 'a_feuille', droit=True)
    return m


def tortue():
    """Clan des tortues, soigneur et maitre du the : carapace sur le dos, lotus, bambou."""
    m = A.fele('tortue')
    t, h, b = 'torse', 'tete', 'carapace'
    m.bone(b, t, [0, 32, 6])
    for w, hh, z, mt in ((20, 24, 5.2, 'a_bambou'), (18, 22, 6.2, 'a_trait2'), (14, 17, 9.0, 'a_trait2'), (9, 11, 11.4, 'a_trait2')):
        m.cube(b, [-w / 2, 31 - hh / 2, z], [w, hh, 2.9 if mt != 'a_bambou' else 1.6], mt)
        m.cube(b, [-w / 2 + 2, 31 - hh / 2 - 1.2, z], [w - 4, hh + 2.4, 2.4 if mt != 'a_bambou' else 1.4], mt)
    for x, y, z in ((0, 31, 14.6), (-6, 38, 11), (6, 38, 11), (-6, 24, 11), (6, 24, 11)):
        m.horn(b, [x, y, z - .6], [x * .05, (y - 31) * .05, 1], 4.4, 3.4, 'k_or2' if x == 0 else 'a_trait2', parts=2)
    lotus(m, b, [-5, 43, 9], 1.2); lotus(m, b, [4, 43.4, 9.6], .9)
    m.segment(h, [0, 45.4, -7.6], [0, -.38, -1], 3.4, 4.6, 2.8, 'k_os2'); m.segment(h, [0, 43.9, -10.4], [0, -1, -.2], 2.4, 2.6, 1.3, 'k_os')     # bec de tortue
    for s in (1, -1):
        m.segment(h, P(s, 1.6, 43.4, -9.4), [s * .25, -1, .05], 10, .9, .9, 'a_papier')                                                  # longues moustaches de sage
        m.segment(h, P(s, .6, 48.4, -9.2), [s, .35, .1], 5.4, 1.4, 1.2, 'a_papier')
    for k in range(6):                                                   # collier de grosses perles
        q = k - 2.5
        m.cube(t, [q * 2.4 - 1, 36.4 - (6.3 - q * q) * .7, -7.2], [2, 2, 2], 'k_rouge2' if k % 2 else 'k_or')
    m.segment('bassin', [6.2, 21, -1], [0, -1, 0], 8, 2.6, 2.6, 'a_bambou'); m.cube('bassin', [5.2, 21, -2], [2, 1.2, 2], 'k_corde')
    return m


def arkhan():
    """Cour d'Arkhangrad, intendant de la cite : ailes repliees en cape, grand registre, chandelier."""
    m = A.cornu('arkhan')
    h, t = 'tete', 'torse'
    m.cube(h, [-3.9, 50.0, -5.0], [7.8, 1.2, 8.4], 'k_fer'); losange(m, h, 0, 50.9, -5.4, 2.6, 'k_rubis')
    m.bone('ailes', t, [0, 37, 4])
    for s in (1, -1):
        m.mirror_group('ak')
        m.horn(h, P(s, 3.0, 50.8, -2.6), [s * .7, .6, .3], 13, 3.0, 'a_trait2', bend=(-s * .16, .14, -.12), parts=5)
        m.cube(h, [s * .8 - .25, 41.8, -6.4], [.5, 1.3, .5], 'k_os')
        # aile : bras vers le haut, doigts vers le bas, membrane
        c = P(s, 11.0, 50.0, 7.4)
        m.segment('ailes', P(s, 3, 37, 4.4), [s * .8, 1.3, .3], 16, 1.9, 1.9, 'a_trait2'); m.horn('ailes', c, P(s, .1, 1, -.2), 6.5, 1.6, 'k_os', parts=3)
        for k in range(4):
            d = [s * (.26 - k * .17), -1, .10 + k * .03]
            L = 38 - k * 3.6
            m.segment('ailes', c, d, L, .9, .9, 'a_trait2')
            m.segment('ailes', [c[0] - s * .2, c[1] - 1, c[2] + .1], [s * (.18 - k * .17), -1, .11 + k * .03], L - 3, 7.4, .35, 'a_aile')
        for k in range(3):                                               # col plus haut
            a = math.radians(40 + k * 34)
            m.segment(t, [s * math.sin(a) * 4.8, 38, .6 + math.cos(a) * 4.2], [s * math.sin(a) * .5, 1, math.cos(a) * .5], 12.5 - k * 1.5, 5.4, .6, 'a_tissu2_net')
        m.mirror_group(None)
    vide(m, 'cou')                                                       # cravate noire et col, pas de barbe
    m.segment('cou', [0, 36.6, .2], [0, 1, -.16], 7, 3.6, 3.6, 'a_peau2'); m.cube('cou', [-3.6, 38, -3.8], [7.2, 3, 7], 'a_trait2')
    losange(m, t, 0, 38, -5.8, 2.2, 'k_rubis')
    b = 'bassin'                                                         # registre et trousseau
    m.cube(b, [4.6, 15.4, -3.4], [2.8, 8, 6.4], 'a_tissu2_net'); m.cube(b, [4.9, 15.8, -3.7], [2.2, 7.2, 6.4], 'a_papier'); m.cube(b, [7.2, 18.4, -1.4], [.6, 2.2, 2.2], 'k_or')
    m.segment(b, [6, 23, -2], [.1, 1, .2], 7, 1.6, .3, 'a_cire')
    return m


# ------------------------------------------------------------------------------------------------ inedits, par metier
def batisseur():
    """Batisseur, ne sur un chantier : bras de cuivre rivete, grue sur le dos avec sa charge de briques, plans roules."""
    m = A.fele('batisseur')
    t, h, g = 'torse', 'tete', 'grue'
    m.bone(g, t, [0, 36, 8])
    m.cube(g, [-6, 26, 5.4], [12, 13, 3], 'k_bois'); m.cube(g, [-7, 29, 5.0], [14, 1.6, 4], 'k_fer2'); m.cube(g, [-7, 35, 5.0], [14, 1.6, 4], 'k_fer2')
    for x in (2.2, 6.4):
        m.segment(g, [x, 26, 9.4], [0, 1, 0], 38, 1.5, 1.5, 'k_bois')
    for k in range(6):
        m.segment(g, [2.2 if k % 2 else 6.4, 37 + k * 4.4, 9.4], [1 if k % 2 else -1, 1, 0], 6, .9, .9, 'k_bois')
    m.segment(g, [4.3, 63, 17], [.62, .14, -.8], 36, 2.2, 2.2, 'k_bois'); m.cube(g, [1.9, 61, 15], [4.8, 4.8, 5.4], 'a_pierre2')
    n = math.sqrt(.62 ** 2 + .14 ** 2 + .8 ** 2) / 34
    e = [4.3 + .62 / n, 63 + .14 / n, 17 - .8 / n]
    m.segment(g, [4.3, 73, 9.4], [.62, -.10, -.62], 26, .5, .5, 'k_corde'); m.segment(g, [4.3, 63, 9.4], [0, 1, 0], 10, 1.4, 1.4, 'k_bois')
    m.bone('charge', g, e)
    m.cube('charge', [e[0] - 1.6, e[1] - 2.6, e[2] - 1.6], [3.2, 3.2, 3.2], 'a_trait'); m.segment('charge', [e[0], e[1] - 2, e[2]], [0, -1, 0], 11, .5, .5, 'k_corde')
    for i in range(3):
        for j in range(2):
            m.cube('charge', [e[0] - 4.6 + i * 3.1 + j * .6, e[1] - 18.6 + j * 2.6, e[2] - 2.8], [2.9, 2.5, 5.6], 'a_brique')
    m.cube('charge', [e[0] - 5.2, e[1] - 19.6, e[2] - 3.2], [10.4, 1.0, 6.4], 'k_bois')
    for i in (-1, 1):
        m.segment('charge', [e[0], e[1] - 12.6, e[2]], [i * .72, -1, 0], 8, .5, .5, 'k_corde')
    for k in range(3):                                                   # plans roules
        m.segment(g, [-5 + k * 2.6, 33, 10], [-.12 + k * .06, 1, .12], 13 + k % 2 * 3, 2.2, 2.2, 'a_papier')
    m.cube(g, [-6.4, 28, 8.6], [8, 7, 3.4], 'k_cuir')
    m.cube(h, [-4.8, 50.4, -8.6], [9.8, 1.4, 9.4], 'a_trait'); m.cube(h, [-3.6, 51.6, -7.4], [7.8, 2.6, 7.4], 'a_trait'); m.cube(h, [-4.9, 49.6, -10.4], [10, 1.2, 2.4], 'a_trait')    # casque
    m.cube(h, [-1, 54, -7.8], [2.4, 1.2, 8], 'a_trait2')
    b = 'bassin'
    m.segment(b, [6.4, 21, -2.4], [.05, -1, 0], 8, 1.2, 1.2, 'k_bois'); m.cube(b, [5.0, 11.4, -4.8], [3.4, 3, 5], 'k_fer')
    for k in range(4):
        m.cube('avbras_r', [-15.6 + .2, 18.4 + k * 2.0, -4.8 + k % 2 * 6.4], [1.2, 1.2, 1.2], 'k_or')
    return m


def fermier():
    """Fermier, ne dans un champ : un epouvantail reveille.  Tete de sac cousue, grand chapeau, paille partout, faux et corbeau."""
    m = A.cornu('fermier')
    h, t = 'tete', 'torse'
    vide(m, h)
    m.cube(h, [-3.9, 43.4, -4.8], [7.8, 8.4, 7.8], 'k_sac'); m.cube(h, [-3.2, 42.2, -4.2], [6.4, 1.6, 6.4], 'k_sac'); m.cube(h, [-3.6, 41.6, -4.5], [7.2, .9, 7.2], 'k_corde')
    m.cube(h, [1.0, 49.0, -5.0], [2.4, 2.4, .4], 'a_tissu2_net')
    for s in (1, -1):                                                    # yeux decoupes, bouche cousue
        m.segment(h, P(s, .8, 47.0, -5.0), [s, .42, 0], 2.9, .7, 1.9, 'a_ombre'); m.segment(h, P(s, 1.1, 47.1, -5.2), [s, .42, 0], 2.1, .6, 1.0, 'a_lueur')
        m.segment(h, P(s, 0, 44.2, -5.0), [s, .30, 0], 3.6, .5, .8, 'a_ombre')
        for k in range(3):
            m.cube(h, [s * (.6 + k * 1.1) - .15, 43.6 + k * .33, -5.4], [.35, 1.6, .5], 'k_corde')
    for w, y, hh in ((19, 50.6, 1.1), (15.5, 51.4, 1.2), (9.6, 52.4, 3.6), (7.4, 55.8, 3.4), (4.6, 59, 3.4)):    # chapeau casse
        k = (y - 50) * .16
        m.cube(h, [-w / 2, y, -1 - w / 2 + k], [w, hh, w], 'a_trait', pivot=[0, 50, -1], rotation=[-7 - k * 5, 0, 4 + k * 6])
    m.cube(h, [-5.1, 52.2, -5.9], [10.2, 1.6, 10.2], 'a_tissu2_net', pivot=[0, 50, -1], rotation=[-8, 0, 5])
    for k in range(14):                                                  # paille : cheveux, col, manches, bas du manteau
        a = k * 2 * math.pi / 14
        s, c = math.sin(a), math.cos(a)
        if c > -.6:
            plume(m, h, [s * 3.9, 50.6, -.9 + c * 3.9], [s * .5, -1, c * .5], 9 + k % 3 * 2, 2.6, 'a_paille')
        plume(m, 'cou', [s * 3, 41.6, c * 3 - .4], [s * 1.1, -.45, c * 1.1], 6.5 + k % 2 * 2, 2.6, 'a_paille')
        plume(m, 'manteau', [s * 5.6, 15, 1.5 + c * 5], [s * .32, -1, c * .32], 11 + k % 3 * 2, 2.6, 'a_paille')
    for s in (1, -1):
        for k in range(6):
            a = k * 1.05
            plume(m, 'avbras_' + cote(s), P(s, 6.6 + math.cos(a), 23.4, -.5 + math.sin(a)), [math.cos(a) * .45, -1, math.sin(a) * .45], 6.5, 2.0, 'a_paille')
    for o in ('avbras_l', 'main_l'):
        for c in m.by_name[o].cubes:
            c.mat = 'a_trait' if c.mat == 'a_peau' else c.mat
    corbillat(m, 'bras_l', 9.6, 38.6, -.4, .95)
    b = 'bassin'                                                         # lanterne citrouille
    m.segment(b, [-5.4, 23, -1.8], [-.1, -1, 0], 3.4, .5, .5, 'k_corde'); m.cube(b, [-8.6, 14.4, -5], [5.8, 4.8, 5.8], 'a_citrouille'); m.cube(b, [-8.0, 14.0, -4.4], [4.6, 5.6, 4.6], 'a_citrouille')
    for x in (-7.7, -5.1):
        m.cube(b, [x, 17, -5.3], [1.2, 1.1, .5], 'a_lueur')
    m.cube(b, [-7.6, 15.2, -5.3], [3.6, .9, .5], 'a_lueur')
    return m


def mineur():
    """Mineur, ne sous la terre : griffes de fouisseur, casque a lampe, dos couvert de cristaux, panier de minerai."""
    m = A.masque('mineur')
    h, g = 'tete', 'hotte'
    vide(m, g, 'lanterne')
    m.cube(h, [-4.2, 29.0, -11.2], [8.4, 9, 1.8], 'a_trait2'); m.segment(h, [0, 33.6, -11], [0, -.22, -1], 5, 5.0, 4.0, 'k_cuir'); m.segment(h, [0, 32.4, -15.6], [0, -.1, -1], 1.8, 3.6, 3.0, 'k_fer2')     # groin filtrant
    for s in (1, -1):
        m.mirror_group('mi')
        m.cube(h, [s * 2.4 - 1.3, 35.4, -11.9], [2.6, 1.7, .9], 'a_ombre'); m.cube(h, [s * 2.4 - .9, 35.7, -12.2], [1.8, 1.0, .6], 'a_lueur')
        m.segment(h, P(s, 2.4, 32.4, -13.6), [s, -.1, .3], 3.6, 2.6, 2.6, 'k_fer')
        for k in range(3):                                               # griffes de fouisseur
            lame_courbe(m, 'main_' + cote(s), P(s, 8.4, 12.2, -2.6 + k * 1.6), [0, -1, -.15], (-s * .10, 0, -.12), 8.5, 1.7, 3, ep=1.0)
        m.cube('main_' + cote(s), [s * 7.6 - 2.1, 11.6, -3.4], [4.2, 3.2, 5], 'k_fer2')
        m.segment('bras_' + cote(s), P(s, 5.4, 31.4, -1), [s, -.3, 0], 6.4, 8, 2.0, 'k_fer2')
        A.pousse(m, 'bras_' + cote(s), P(s, 9.4, 31.2, -1), [s * .5, 1, .1], 'mineur', .7, 4)
        m.mirror_group(None)
    for w, y, hh in ((12.6, 39.2, 1.4), (10.8, 40.4, 3.0), (7.4, 43.2, 1.8)):  # casque
        m.cube(h, [-w / 2, y, -5 - w / 2], [w, hh, w], 'k_fer')
    m.cube(h, [-1.3, 40, -11.8], [2.6, 5.6, 13], 'k_or2'); m.cube(h, [-2.3, 40.4, -13], [4.6, 4.6, 2.4], 'k_or2'); m.cube(h, [-1.6, 41.1, -13.6], [3.2, 3.2, 1.0], 'k_braise')
    # panier renforce, plein a craquer
    m.cube(g, [-7.6, 14, 6], [15.2, 14, 11], 'k_bois')
    for y in (15.4, 20.6, 25.8):
        m.cube(g, [-8, y, 5.6], [16, 1.4, 11.8], 'k_fer2')
    for i, (x, z, e) in enumerate(((-4, 9, 1.4), (3.6, 9.4, 1.7), (0, 13, 1.5), (-5, 14, 1.0), (5, 14.4, 1.1))):
        A.pousse(m, g, [x, 27, z], [x * .06, 1, (z - 10) * .06], 'mineur', e, 3)
        m.cube(g, [x - 2, 26, z - 2.6], [4, 4.4, 4], ('k_or', 'a_trait2', 'k_emeraude', 'a_trait2', 'k_rubis')[i], pivot=[x, 28, z], rotation=[20 * i, 30 * i, 14])
    for s in (1, -1):
        m.segment(g, P(s, 4, 31, -2), [0, -.1, 1], 9, 1.6, 1.0, 'k_cuir')
    m.segment(g, [-8.6, 30, 12], [0, -1, .1], 17, 1.2, 1.2, 'k_bois'); m.cube(g, [-9.4, 11, 11.8], [1.4, 5, 4.4], 'k_fer')     # pelle
    return m


def eleveur():
    """Eleveur, ne dans une bergerie : enormes cornes de belier, toison sur les epaules, houlette a cloche et agneau dans le dos."""
    m = A.cornu('eleveur')
    h, t, g = 'tete', 'torse', 'agneau'
    for s in (1, -1):
        m.mirror_group('el')
        p = P(s, 2.6, 50.4, -1.4)                                        # spirale anguleuse : le cercle tourne sur le cote de la tete
        for j in range(12):
            d = [s * (.75 if j < 3 else .22)]
            d = [d[0], math.sin(math.radians(80 - j * 34)), math.cos(math.radians(80 - j * 34))]
            w = 4.2 * (1 - j * .066)
            _, f = m.segment(h, p, d, 3.5 * (1 - j * .045), w, w, 'k_or' if j in (4, 8) else 'a_trait2')
            p = [p[k] + (f[k] - p[k]) * .84 for k in range(3)]
        for r in range(3):                                               # toison
            for k in range(4):
                m.segment(t, P(s, 2.0 + r * 2.0, 39.6 - r * 1.3, -3.8 + k * 2.5), [s * .8, .1 - r * .35, (k - 1.5) * .3], 4.6, 4.2, 4.2, 'a_trait', roll=k * 25)
        for k in range(5):
            plume(m, 'bras_' + cote(s), P(s, 7.4, 37.4, -3.6 + k * 1.6), [s * .3, -1, (k - 2) * .1], 9 + k % 2 * 2, 3.4, 'a_cheveu', droit=True)
        for k in range(4):
            plume(m, 'tibia_' + cote(s), P(s, 3.4 + (k - 1.5) * .9, 11.4, -2.6 + k * .8), [(k - 1.5) * .15, -1, .45], 8, 3, 'a_cheveu')
        m.mirror_group(None)
    for r in range(3):                                                   # pelisse dans le dos
        for k in range(7):
            q = (k - 3) / 3
            plume(m, t, [q * 7, 37 - r * 6, 4.6 - q * q * 2 + (2 - r) * .3], [q * .25, -1, .2], 11, 5, 'a_cheveu' if (r + k) % 2 else 'a_cheveu2', roll=-q * 25)
    m.bone(g, t, [0, 34, 8])                                             # agneau dans sa hotte
    m.cube(g, [-4.6, 22, 5.6], [9.2, 11, 7.4], 'k_sac'); m.cube(g, [-5, 31.6, 5.2], [10, 1.6, 8.2], 'k_cuir'); m.cube(g, [-5, 25, 5.2], [10, 1.2, 8.2], 'k_cuir')
    n0 = len(m.by_name[g].cubes)
    m.cube(g, [-3.6, 32, 6.6], [7.2, 4.4, 5.6], 'a_trait'); m.cube(g, [.8, 35, 7.4], [6, 5.4, 4.6], 'a_trait'); m.cube(g, [4.6, 35, 7.8], [4.2, 4.0, 3.6], 'a_poil')
    m.cube(g, [6.4, 37.2, 7.5], [1.2, 1.1, .5], 'a_lueur'); m.cube(g, [2, 39.8, 8], [4, 1.6, 3.4], 'a_trait'); m.segment(g, [4, 38.6, 7.4], [.3, -.4, -1], 3.4, 1.8, .8, 'a_poil'); m.segment(g, [4, 38.6, 11.6], [.3, -.4, 1], 3.4, 1.8, .8, 'a_poil')
    for c in m.by_name[g].cubes[n0:]:
        c.origin = [c.origin[0] + 3, c.origin[1] + 5, c.origin[2] + 1.5]
        if c.pivot:
            c.pivot = [c.pivot[0] + 3, c.pivot[1] + 5, c.pivot[2] + 1.5]
    m.segment('bassin', [-5, 24, -2], [-.1, -1, 0], 3, .5, .5, 'k_corde'); m.cube('bassin', [-6.8, 17.6, -3.6], [3, 3.4, 3], 'k_or')
    return m


TOUTES = {f.__name__: f for f in (corbeau, sirene, tortue, arkhan, batisseur, fermier, mineur, eleveur)}
