"""La cour d'Arkhangrad refaite sur l'atelier des seigneurs vampires : memes corps, memes etoffes (velours, brocart,
cape decoupee a galon, dentelle ajouree), meme taille qu'eux.

Arkhangrad, ce sont les nobles « ethiques » : la voix des vampires au village. A l'oppose des seigneurs (sang, crocs,
griffes, ruine), leur style est royal et ordonne : argent, blanc, violet profond et cramoisi, galons d'or, gants
(pas de griffes), port droit. Les blasons de la cour : le croissant d'argent et la rose.

    python3 outils/exsangues/voir.py DOSSIER arkhangrad
"""
import math
from formes_sang import Sang, P, cote, entre
import peintre_seigneurs  # noqa: F401
from seigneurs import pal, corps, tete, anneau, drape, cape, col, jabot, manchettes, boutons, basques, chauve_souris, BUSTE

D_ = 3


def noble(**k):
    """Palette commune de la cour : gants, argent clair, dentelle blanche ; k remplace."""
    p = pal(gant=('velours', (30, 26, 34)), argent=('metal', (204, 208, 222), {'ton2': (136, 140, 160)}),
            dentelle=('dentelle', (240, 236, 232)), linge=('velours', (238, 234, 230)), peau=('visage', (232, 220, 216)),
            ombre=('visage', (176, 146, 162)))
    p.update(k)
    return p


PALS = {
    'sanguina': noble(cheveux=('cheveux', (28, 22, 30), {'ton2': (60, 40, 70)}), veste=('velours', (54, 30, 74), {'fil': (196, 196, 210)}),
                      gilet=('brocart', (40, 22, 56), {'fil': (150, 120, 190)}), robe=('cape', (58, 32, 80), {'ton2': (26, 16, 36), 'plis': 1.1, 'fil': (200, 200, 214)}),
                      jupon=('cape', (150, 20, 32), {'ton2': (70, 8, 18)}), cape=('cape', (24, 20, 28), {'ton2': (160, 20, 32), 'fil': (200, 200, 214)}),
                      levre=('uni', (120, 14, 30))),
    'lilispera': noble(cheveux=('cheveux', (196, 194, 204), {'ton2': (150, 148, 162)}), veste=('velours', (30, 26, 32), {'fil': (206, 166, 82)}),
                       gilet=('brocart', (150, 20, 32), {'fil': (206, 166, 82)}), robe=('cape', (36, 28, 36), {'ton2': (20, 16, 22), 'plis': 1.2, 'fil': (206, 166, 82)}),
                       jupon=('cape', (176, 22, 36), {'ton2': (90, 10, 20), 'fil': (206, 166, 82)}), cape=('cape', (30, 26, 32), {'ton2': (150, 20, 30)}),
                       ombrelle=('cape', (26, 22, 28), {'ton2': (150, 20, 32), 'fil': (206, 166, 82)}), levre=('uni', (170, 20, 34))),
    'lyssandra': noble(cheveux=('cheveux', (24, 20, 28), {'ton2': (54, 40, 60)}), veste=('velours', (150, 24, 30), {'fil': (230, 186, 86)}),
                       gilet=('brocart', (110, 16, 28), {'fil': (230, 186, 86)}), robe=('cape', (156, 24, 32), {'ton2': (70, 12, 22), 'plis': 1.3, 'fil': (230, 186, 86)}),
                       jupon=('cape', (236, 226, 214), {'ton2': (170, 150, 140)}), cape=('cape', (130, 20, 30), {'ton2': (60, 10, 20), 'fil': (230, 186, 86)}),
                       oeil=('regard', (170, 240, 70)), levre=('uni', (110, 14, 28))),
    'vermilia': noble(cheveux=('cheveux', (226, 228, 236), {'ton2': (186, 188, 204)}), veste=('velours', (26, 24, 30), {'fil': (150, 106, 190)}),
                      gilet=('brocart', (80, 50, 110), {'fil': (170, 130, 210)}), robe=('cape', (28, 24, 32), {'ton2': (90, 56, 124), 'plis': 1.2, 'fil': (170, 130, 210)}),
                      jupon=('cape', (100, 62, 136), {'ton2': (50, 30, 70)}), cape=('cape', (24, 22, 28), {'ton2': (104, 62, 132), 'fil': (170, 130, 210)}),
                      oeil=('regard', (200, 210, 230)), rune=('lueur', (190, 120, 255)), page=('velours', (226, 214, 184)), cuir=('velours', (60, 30, 70))),
    'mordred': noble(cheveux=('cheveux', (28, 28, 38), {'ton2': (60, 60, 80)}), veste=('velours', (28, 26, 32), {'fil': (120, 78, 170)}),
                     gilet=('brocart', (90, 56, 130), {'fil': (196, 198, 210)}), pantalon=('velours', (30, 28, 34)),
                     cape=('cape', (28, 26, 32), {'ton2': (120, 78, 170), 'fil': (196, 198, 210)}), oeil=('regard', (70, 220, 200)),
                     verre=('metal', (200, 220, 230), {'ton2': (150, 170, 190)})),
    'ravena': noble(cheveux=('cheveux', (24, 22, 30), {'ton2': (60, 50, 80)}), veste=('velours', (30, 26, 40), {'fil': (186, 170, 210)}),
                    gilet=('brocart', (26, 22, 34), {'fil': (160, 24, 34)}), robe=('cape', (30, 26, 40), {'ton2': (20, 16, 26), 'plis': 1.2, 'fil': (186, 170, 210)}),
                    jupon=('cape', (160, 24, 34), {'ton2': (80, 10, 20)}), cape=('cape', (26, 24, 30), {'ton2': (160, 24, 34), 'fil': (186, 170, 210)}),
                    plume=('cheveux', (30, 28, 40), {'ton2': (70, 64, 96)}), oeil=('regard', (180, 130, 240)), levre=('uni', (100, 60, 110))),
    'maximilien': noble(cheveux=('cheveux', (24, 26, 38), {'ton2': (56, 60, 80)}), veste=('velours', (30, 30, 36), {'fil': (200, 202, 212)}),
                        gilet=('brocart', (22, 22, 28), {'fil': (200, 202, 212)}), pantalon=('velours', (28, 28, 32)),
                        cape=('cape', (30, 30, 36), {'ton2': (46, 46, 56), 'fil': (214, 176, 80)}), oeil=('regard', (90, 140, 255))),
    'vladislav': noble(cheveux=('cheveux', (18, 18, 22), {'ton2': (46, 46, 56)}), veste=('velours', (26, 26, 30), {'fil': (190, 194, 206)}),
                       gilet=('brocart', (34, 34, 40), {'fil': (150, 20, 30)}), pantalon=('velours', (22, 22, 26)), peau=('visage', (226, 224, 226)),
                       cape=('cape', (22, 22, 26), {'ton2': (40, 40, 48), 'fil': (190, 194, 206)}), parchemin=('velours', (222, 206, 170))),
    'varlock': noble(cheveux=('cheveux', (18, 18, 24), {'ton2': (46, 46, 60)}), laque=('laque', (46, 46, 56), {'fil': (190, 194, 210)}),
                     laque_s=('laque', (26, 26, 32), {'fil': (150, 20, 30)}), pantalon=('velours', (24, 24, 28)),
                     cape=('cape', (24, 22, 28), {'ton2': (130, 18, 30), 'fil': (190, 194, 210)}), rune=('lueur', (240, 40, 50)),
                     acier=('metal', (180, 184, 198), {'ton2': (120, 122, 140)})),
}


# ------------------------------------------------------------------ pieces communes
def jupe(a, haut='robe', dessous='jupon', larg=7.2, fente=24, traine=0.0, ourlet='dentelle'):
    """Robe longue : jupon visible dans la fente du devant, robe en cloche (plus longue derriere si traine)."""
    a.os('jupe', 'bassin', [0, 17, 0])
    ev = (lambda g: larg * (1 + traine * max(0, -math.cos(math.radians(g)))))
    drape(a, 'jupe', -fente - 6, fente + 6, 3, 2.5, 17.4, larg * 0.92, 0.3, dessous, 0.3)
    drape(a, 'jupe', fente, 360 - fente, 12, 2.8, 17.8, larg, 0.4, haut, 0.5, evase=ev)
    if ourlet:
        drape(a, 'jupe', fente, 360 - fente, 12, larg * 0.9, 2.2, larg * 1.04, 0.1, ourlet, 0, evase=lambda g: ev(g) * 1.04, z0=0.4)


def corsage(a, mat='gilet', decollete=True, lacet='argent'):
    t = 'torse'
    if decollete:
        a.bloc(t, (0, 26.2, -1.9), (4.6, 2.4, 0.9), 'peau')
    a.bloc(t, (0, 23.8, -1.9), (5.4, 2.4, 1.6), mat, (-6, 0, 0))
    a.bloc(t, (0, 20.0, -0.3), (5.2, 6.4, 3.9), mat)
    for k in range(4):
        a.poutre(t, [-0.8, 22.4 - k * 1.2, -2.4], [0.8, 21.8 - k * 1.2, -2.4], 0.25, 0.25, lacet)
        a.poutre(t, [0.8, 22.4 - k * 1.2, -2.4], [-0.8, 21.8 - k * 1.2, -2.4], 0.25, 0.25, lacet)


def manches_dame(a, e, mat='gilet', poignet='dentelle'):
    for s in (1, -1):
        b_, v = 'bras_' + cote(s), 'avbras_' + cote(s)
        a.cote(b_, s, (e + 0.3, 25.6, 0), (4.2, 3.6, 4.4), mat, (0, 0, -8))
        a.cote(b_, s, (e + 0.1, 23.0, 0), (3.0, 1.6, 3.2), mat)
        for k in range(6):
            g0, g1 = math.radians(k * 60), math.radians(k * 60 + 60)
            q = lambda g, r, y: [s * e + math.sin(g) * r, y, -math.cos(g) * r]
            a.toile(v, [q(g0, 1.5, 17.6), q(g0, 2.8, 14.2), q(g1, 2.8, 14.2), q(g1, 1.5, 17.6)], poignet, veines=[s * e, 27, 0], libre=(1,))


def croissant(a, os_, c, r, mat='argent', tour=0):
    """Croissant de lune d'argent, l'embleme d'Arkhangrad."""
    for k in range(7):
        g = math.radians(-120 + k * 40)
        a.bloc(os_, (c[0] + math.sin(g) * r, c[1] + math.cos(g) * r, c[2]), (r * 0.5, r * 0.5, 0.4), mat, (0, tour, -math.degrees(g)))


def couronne(a, y, r, n, mat='argent', gemme='gemme', haut=3.0):
    h = 'tete'
    for k in range(n):
        g = k * 360.0 / n
        p = anneau(g, r, y, 0.2, 1.0)
        a.bloc(h, p, (2 * math.pi * r / n + 0.3, 1.0, 0.6), mat, (0, -g, 0))
        L = haut * (1.5 if k == 0 else (1.0 if k % 2 == 0 else 0.6))
        a.corne(h, [p[0], y + 0.4, p[2]], (math.sin(math.radians(g)) * 0.18, 1, -math.cos(math.radians(g)) * 0.18), L, 0.9, mat, n=3)
    a.bloc(h, (0, y, -r - 0.3), (1.0, 1.0, 0.5), gemme, (0, 0, 45))


def cheveux_longs(a, mat='cheveux', long_=11, n=7, devant=True, frange=False):
    h = 'tete'
    a.bloc(h, (0, 36.8, 0.6), (6.0, 1.3, 5.8), mat)
    a.bloc(h, (0, 34.4, 3.1), (6.0, 5.4, 1.3), mat)
    for k in range(n):
        x = -2.7 + k * 5.4 / (n - 1)
        a.meche(h, [x, 35.6, 3.6], (x * 0.06, -1, 0.15), long_ - abs(x) * 0.5, 1.8, mat, ep=1.1)
    for s in (1, -1):
        a.cote(h, s, (2.9, 34.6, 0.2), (0.7, 4.2, 5.2), mat)
        if devant:
            a.meche(h, P(s, 3.0, 35.8, -1.6), (s * 0.1, -1, 0.1), long_ * 0.8, 1.5, mat, ep=1.0)
        a.meche(h, P(s, 1.4, 37.2, -2.9), (s * 0.9, -0.5, -0.1), 3.2, 1.3, mat, ep=0.8)
    if frange:
        for k in range(4):
            x = -2.1 + k * 1.4
            a.meche(h, [x, 37.2, -2.9], (x * 0.05, -1, -0.15), 2.4, 1.4, mat, ep=0.6)


def cheveux_courts(a, mat='cheveux', arriere=True):
    h = 'tete'
    a.bloc(h, (0, 36.8, 0.5), (6.2, 1.2, 5.8), mat)
    a.bloc(h, (0, 34.6, 3.0), (6.0, 4.4, 1.2), mat)
    for k in range(6):
        x = -2.6 + k * 1.04
        if arriere:
            a.poutre(h, [x, 37.0, -2.6], [x * 1.08, 37.8 - abs(x) * 0.15, 1.2], 1.2, 0.9, mat, rab=0.2)
    for s in (1, -1):
        a.cote(h, s, (2.95, 34.8, 0.4), (0.6, 3.6, 4.6), mat)
        a.meche(h, P(s, 1.0, 37.0, -2.9), (s * 0.5, -1, -0.2), 2.6, 1.2, mat, ep=0.7)


def epaulettes(a, e, mat='argent', franges=True):
    for s in (1, -1):
        b_ = 'bras_' + cote(s)
        a.cote(b_, s, (e + 0.4, 27.6, 0), (3.8, 0.9, 4.0), mat, (0, 0, -14))
        if franges:
            for k in range(5):
                a.cote(b_, s, (e + 1.6, 26.4, -1.6 + k * 0.8), (0.3, 1.8, 0.3), mat)


# ------------------------------------------------------------------ les neuf
def sanguina():
    """La Reine : tres grande, couronne de pointes d'argent a rubis, haut col en ailes de chauve-souris, sceptre au croissant,
    robe violette a longue traine, cape doublee de sang."""
    a = Sang('sanguina')
    e = corps(a, l=0.86, robe=True, gant='gant', doigts=1.4)
    tete(a, homme=False, oreille=1.4)
    cheveux_longs(a, long_=14, n=8)
    couronne(a, 37.2, 3.5, 10, haut=3.4)
    corsage(a)
    a.bloc('cou', (0, 29.2, -0.1), (3, 0.9, 3), 'argent')
    a.bloc('cou', (0, 28.7, -1.8), (0.9, 1.2, 0.4), 'gemme', (0, 0, 45))
    manches_dame(a, e, 'veste')
    # epaulieres d'argent a pointes : la reine guerriere
    for s in (1, -1):
        b_ = 'bras_' + cote(s)
        for k in range(2):
            a.cote(b_, s, (e + 0.6 + k * 0.3, 27.8 - k * 1.4, 0), (4.4 - k * 0.5, 1.4, 4.8 - k * 0.5), 'argent', (0, 0, -18 - k * 8))
        for k in range(3):
            a.corne(b_, P(s, e - 0.2 + k * 1.2, 28.8 - k * 0.5, -0.4 + k * 0.4), (s * (0.15 + k * 0.3), 1, 0.05), 3.4 - k * 0.7, 0.9, 'argent', n=3)
    jupe(a, larg=7.6, fente=26, traine=0.7)
    cape(a, n=12, r1=12.4, g0=60, y1=0.2, pointe=1.6)
    col(a, 38.6, 6.8)
    croissant(a, 'torse', (0, 24.4, -2.9), 1.2)
    # sceptre : hampe d'argent, croissant et rubis
    x, A = -e, 'arme'
    a.bloc(A, (x, 15.8, -0.4), (0.8, 18, 0.8), 'argent')
    a.bloc(A, (x, 25.0, -0.4), (1.4, 1.2, 1.4), 'or')
    croissant(a, A, (x, 27.6, -0.4), 1.8, 'argent', tour=90)
    a.bloc(A, (x, 27.4, -0.4), (1.2, 1.2, 1.2), 'gemme', (45, 0, 45))
    a.bloc(A, (x, 6.6, -0.4), (1.1, 1.0, 1.1), 'or')
    return a.m


def lilispera():
    """La diplomate : chignon d'argent pique d'une rose, robe noire a jupon cramoisi brode d'or, ombrelle de dentelle noire."""
    a = Sang('lilispera')
    e = corps(a, l=0.8, robe=True, gant='gant', doigts=1.2)
    tete(a, homme=False, oreille=1.2)
    h = 'tete'
    a.bloc(h, (0, 36.7, 0.8), (6, 1.4, 5.8), 'cheveux')
    a.bloc(h, (0, 34.4, 3.1), (5.8, 5, 1.4), 'cheveux')
    a.bloc(h, (0, 36.2, 4.4), (3.6, 3.6, 2.6), 'cheveux', (20, 0, 0))                     # chignon bas
    a.bloc(h, (0, 36.2, 5.0), (3.9, 0.7, 2.0), 'or', (20, 0, 0))
    for s in (1, -1):
        for j in range(4):                                                                 # anglaises
            a.bloc(h, (s * (2.9 + 0.2 * (j % 2)), 35.2 - j * 1.2, -1.0), (1.1, 1.1, 1.1), 'cheveux', (0, 45 * (j % 2), 0))
        a.bloc(h, (s * 3.1, 31.4, -0.6), (0.4, 1.4, 0.4), 'gemme')
        a.meche(h, P(s, 0.6, 37.0, -2.7), (s * 1, -0.5, 0.1), 3.2, 1.3, 'cheveux', ep=0.8)
    a.bloc(h, (2.6, 37.4, 0.6), (1.9, 1.9, 1.7), 'rose', (20, 20, 10))
    a.bloc(h, (3.5, 36.8, -0.2), (1.3, 0.5, 1.1), 'feuille', (0, 0, -30))
    corsage(a, 'gilet', lacet='or')
    a.bloc('cou', (0, 29.2, -0.1), (3, 0.8, 3), 'veste')
    a.bloc('cou', (0, 28.8, -1.75), (0.8, 0.9, 0.4), 'gemme', (0, 0, 45))
    manches_dame(a, e, 'veste')
    jupe(a, larg=7.4, fente=34, traine=0.3)
    for s in (1, -1):                                                                     # roses sur la robe
        for k in range(3):
            p = anneau(s * (34 + k * 4), 3.4 + k * 1.4, 13.4 - k * 4.4)
            a.bloc('jupe', p, (1.3, 1.3, 1), 'rose', (0, s * -20, 45 * (k % 2)))
    # petite pelerine
    a.os('cape', 'torse', [0, 27, 1.2])
    drape(a, 'cape', 40, 320, 10, 4.0, 28, 7.0, 19.5, 'cape', 1.2)
    # ombrelle ouverte, posee sur l'epaule
    x, A = -e, 'arme'
    a.bloc(A, (x, 25.0, -0.4), (0.6, 28, 0.6), 'bois_s')
    a.bloc(A, (x, 11.4, -0.4), (0.9, 1.2, 0.9), 'or')
    o = [x, 42.0, -0.4]
    pts = [[x + math.sin(math.radians(g)) * 10.0, 38.4, -0.4 + math.cos(math.radians(g)) * 10.0] for g in range(0, 360, 30)]
    for q, z in zip(pts, pts[1:] + pts[:1]):
        a.toile(A, [o, q, entre(entre(q, z, 0.5), o, 0.08), z], 'ombrelle', veines=o, libre=(1, 2))
        a.membre(A, [o, q], [(0.25, 0.25), (0.2, 0.2)], 'or')
    a.bloc(A, (x, 42.6, -0.4), (0.7, 1.4, 0.7), 'or')
    return a.m


def lyssandra():
    """Rituels et Sacrifices : robe de pretresse cramoisie brodee d'or, aureole de lames d'or dans le dos, dague rituelle."""
    a = Sang('lyssandra')
    e = corps(a, l=0.8, robe=True, gant='gant', doigts=1.3)
    tete(a, homme=False, oreille=1.2)
    cheveux_longs(a, long_=15, n=8, frange=True)
    h = 'tete'
    a.bloc(h, (0, 36.6, -2.6), (6.2, 0.6, 0.5), 'or')                                     # diademe
    a.bloc(h, (0, 36.0, -3.0), (0.9, 0.9, 0.4), 'gemme', (0, 0, 45))
    corsage(a, 'gilet', decollete=False, lacet='or')
    manches_dame(a, e, 'veste', 'dentelle')
    jupe(a, larg=7.0, fente=22, traine=0.2, ourlet=None)
    a.os('cape', 'torse', [0, 27, 1.2])
    drape(a, 'cape', 70, 290, 9, 4.2, 28.2, 9.8, 0.6, 'cape', 0.6)
    # aureole de lames d'or en eventail derriere la tete
    a.os('aureole', 'torse', [0, 33, 3.6])
    for k in range(11):
        g = math.radians(-100 + k * 20)
        a.corne('aureole', [math.sin(g) * 3.4, 33 + math.cos(g) * 3.4, 3.8], (math.sin(g), math.cos(g), 0.05), 4.6 if k % 2 == 0 else 3.0, 0.9, 'or', n=3)
    a.bloc('aureole', (0, 33, 3.9), (1.4, 1.4, 0.4), 'gemme', (0, 0, 45))
    # dague rituelle a lame ondulee
    x, A = -e, 'arme'
    a.bloc(A, (x, 13.0, -0.4), (0.7, 2.0, 0.7), 'or')
    a.bloc(A, (x, 11.9, -0.4), (2.4, 0.5, 0.9), 'or')
    a.corne(A, [x, 11.8, -0.4], (0, -1, 0), 5.5, 0.8, 'acier', (0.15, 0, 0), n=4, fin=0.25)
    a.bloc(A, (x, 14.2, -0.4), (0.8, 0.8, 0.8), 'gemme', (45, 0, 45))
    return a.m


def vermilia():
    """Arts obscurs : cheveux blancs, robe noire et violette, capuche rabattue, grimoire ouvert qui flotte a cote d'elle."""
    a = Sang('vermilia')
    e = corps(a, l=0.82, robe=True, gant='gant', doigts=1.6)
    tete(a, homme=False, oreille=1.2)
    cheveux_longs(a, long_=13, n=7)
    corsage(a, 'gilet', decollete=False)
    manches_dame(a, e, 'veste', 'dentelle')
    jupe(a, larg=7.0, fente=20, traine=0.3)
    cape(a, n=10, r1=10.8, g0=64, y1=0.4, pointe=1.4)
    # capuche rabattue dans le dos
    for k in range(4):
        g = 120 + k * 30
        a.toile('torse', [anneau(g, 3.4, 29.0, 0.4), anneau(g, 4.4, 24.6, 0.8), anneau(g + 30, 4.4, 24.6, 0.8), anneau(g + 30, 3.4, 29.0, 0.4)], 'cape', veines=[0, 34, 2], libre=(1,))
    croissant(a, 'torse', (0, 25.0, -2.6), 1.0)
    # grimoire ouvert, en levitation pres de la main gauche
    a.os('grimoire', 'root', [9.0, 22, -3])
    G = 'grimoire'
    a.bloc(G, (9.0, 22, -3), (5.2, 0.6, 3.8), 'cuir', (-24, -20, 0))
    for s in (1, -1):
        a.bloc(G, (9.0 + s * 1.25, 22.5, -3.1), (2.4, 0.4, 3.4), 'page', (-24, -20, s * -8))
    for k, (dx, dy) in enumerate(((-1.2, 1.6), (0.8, 2.4), (2.0, 1.2), (-0.2, 3.4))):
        a.bloc(G, (9.0 + dx, 22 + dy, -3.4), (0.5, 0.5, 0.5), 'rune', (45, 45, 0))
    return a.m


def mordred():
    """Finances sombres : le comte en redingote noire et gilet de brocart violet, chaine de montre, bourse, monocle,
    canne a pommeau d'or droite dans la main."""
    a = Sang('mordred')
    e = corps(a, l=0.98, gant='gant', doigts=1.2)
    tete(a, oreille=1.4)
    cheveux_courts(a)
    h, t = 'tete', 'torse'
    a.cote(h, 1, (1.5, 34.1, -3.25), (1.9, 1.9, 0.2), 'or')                               # monocle
    a.cote(h, 1, (1.5, 34.1, -3.3), (1.3, 1.3, 0.2), 'verre')
    a.chaine(h, [2.4, 33.2, -3.2], (0.2, -1, 0.1), 3, 0.4, 'or')
    a.bloc(t, (0, 21.6, -2.0), (4.4, 8.6, 0.9), 'gilet')
    boutons(a, 0.9, 18.4, 23.4, 5, 'argent', z=-2.6)
    jabot(a, n=3)
    a.chaine(t, [0.8, 20.4, -2.6], (1, -0.3, 0), 3, 0.5, 'or')
    a.bloc(t, (2.6, 19.6, -2.7), (1.0, 1.0, 0.4), 'or')
    for s in (1, -1):
        a.poutre(t, P(s, 2.9, 27.2, -2.3), P(s, 2.2, 18, -2.5), 1.7, 0.6, 'veste')
        a.cote(t, s, (2.4, 25.2, -2.8), (1.9, 3.2, 0.4), 'gilet', (0, 0, 24))
    manchettes(a, e)
    basques(a, 4.0, n=8, g0=40, mat='cape', pointe=0.6)
    a.bloc('bassin', (0, 17.4, 0), (6.8, 1.0, 4.6), 'botte')
    a.bloc('bassin', (-3.2, 15.4, -1.4), (1.8, 2.2, 1.4), 'cuir_b')                          # bourse
    a.bloc('bassin', (-3.2, 16.6, -1.4), (1.2, 0.5, 1.0), 'or')
    col(a, 33.0, 4.6)
    # canne : verticale dans la main (corrige au lot 2), pommeau d'or a croissant
    x, A = -e, 'arme'
    a.os('canne', A, [x, 13.6, -0.2])
    a.bloc('canne', (x, 7.4, -0.4), (0.7, 13, 0.7), 'bois_s')
    a.bloc('canne', (x, 14.4, -0.4), (1.3, 1.3, 1.3), 'or', (45, 0, 45))
    a.bloc('canne', (x, 1.2, -0.4), (0.9, 0.8, 0.9), 'argent')
    return a.m


def ravena():
    """La comtesse de Mortefaille : robe noire et cramoisie, col de plumes de corbeau, cape brodee de chauves-souris,
    une nuee qui tourne autour d'elle."""
    a = Sang('ravena')
    e = corps(a, l=0.8, robe=True, gant='gant', doigts=1.5)
    tete(a, homme=False, oreille=1.3)
    cheveux_longs(a, long_=16, n=8)
    corsage(a, 'gilet')
    manches_dame(a, e, 'veste')
    jupe(a, larg=7.0, fente=24, traine=0.4)
    cape(a, n=11, r1=11.0, g0=64, y1=0.4, pointe=2.4)
    for k in range(8):                                                                     # col de plumes (cotes et dos)
        g = 62 + k * 34
        p = anneau(g, 3.6, 28.6, 0.4)
        a.plume('torse', p, (math.sin(math.radians(g)) * 0.6, 0.8, -math.cos(math.radians(g)) * 0.4), 4.0, 1.6, 'plume', ep=0.4)
    a.bloc('cou', (0, 29.2, -0.1), (3, 0.8, 3), 'veste')
    a.bloc('cou', (0, 28.7, -1.75), (0.9, 1.1, 0.4), 'gemme', (0, 0, 45))
    for k, (c, g, tour) in enumerate((((-9, 33, 3), 0.8, 30), ((9.0, 36, 4), 0.7, -20))):
        o = 'nuee%d' % (k + 1)
        a.os(o, 'root', list(c))
        chauve_souris(a, o, list(c), g, tour)
    return a.m


def maximilien():
    """Le chambellan : grand, raide, habit noir a galons d'argent, epaulettes, grande chaine d'office d'or et medaillon,
    jabot blanc, rapiere au cote."""
    a = Sang('maximilien')
    e = corps(a, l=1.02, gant='linge', doigts=1.1)
    tete(a, oreille=1.2)
    cheveux_courts(a)
    t = 'torse'
    a.bloc(t, (0, 21.6, -2.0), (4.2, 9, 0.9), 'gilet')
    boutons(a, 1.2, 18.2, 25.6, 6, 'argent', z=-2.6)
    jabot(a, n=4)
    epaulettes(a, e)
    for k in range(9):                                                                     # chaine d'office
        g = math.radians(-80 + k * 20)
        a.bloc(t, (math.sin(g) * 3.0, 27.4 - math.cos(g) * 4.6 + 0.2, -2.6 - math.cos(g) * 0.4), (0.9, 0.9, 0.4), 'or', (0, 0, 45))
    a.bloc(t, (0, 22.0, -3.1), (2.2, 2.2, 0.5), 'or', (0, 0, 45))
    croissant(a, t, (0, 22.0, -3.5), 0.9, 'argent')
    manchettes(a, e)
    basques(a, 6.0, n=8, g0=40, mat='cape', pointe=0.4)
    a.bloc('bassin', (0, 17.4, 0), (6.8, 1.0, 4.6), 'argent')
    # rapiere au fourreau sur la hanche gauche
    a.poutre('bassin', [3.6, 16.6, -1.0], [4.4, 4.0, 3.6], 0.8, 0.8, 'botte')
    a.bloc('bassin', (3.5, 17.6, -1.4), (1.8, 0.5, 1.8), 'argent')
    a.corne('bassin', [3.5, 17.8, -1.4], (0, 1, -0.1), 2.0, 0.6, 'argent', n=2)
    return a.m


def vladislav():
    """Ombres et Espions : longs cheveux noirs, longue redingote noire boutonnee jusqu'au col, col haut, gants,
    parchemin scelle a la main, dagues cachees aux poignets."""
    a = Sang('vladislav')
    e = corps(a, l=0.94, gant='gant', doigts=1.6)
    tete(a, oreille=1.6)
    cheveux_longs(a, long_=15, n=8)
    t = 'torse'
    a.bloc(t, (0, 22.8, -0.3), (7.0, 10, 4.4), 'veste')
    boutons(a, 0.0, 17.6, 26.6, 9, 'argent', z=-2.6)
    a.bloc(t, (0, 28.2, -0.2), (4.4, 2.2, 4.4), 'veste')
    for s in (1, -1):
        a.cote('avbras_' + cote(s), s, (e, 17.2, 0), (3.0, 2.0, 3.2), 'veste')
        a.corne('avbras_' + cote(s), P(s, e + 0.6, 16, -0.8), (0, -1, -0.1), 3.4, 0.6, 'acier', n=3)   # lames de poignet
    basques(a, 1.6, n=10, g0=12, r0=3.5, r1=5.8, pointe=0.5)
    a.bloc('bassin', (0, 17.4, 0), (6.8, 1.0, 4.8), 'botte')
    a.bloc('bassin', (0, 17.4, -2.5), (1.4, 1.4, 0.4), 'argent', (0, 0, 45))
    col(a, 34.0, 5.0)
    a.os('cape', 'torse', [0, 27, 1.2])
    drape(a, 'cape', 60, 300, 10, 4.2, 28, 8.6, 10.5, 'cape', 1.6)
    # parchemin scelle de cire rouge
    x, G = e, 'arme_g'
    a.bloc(G, (x, 13.2, -1.6), (1.2, 1.2, 4.6), 'parchemin', (0, 0, 0))
    a.bloc(G, (x, 13.2, -4.1), (1.5, 1.5, 0.6), 'parchemin')
    a.bloc(G, (x, 13.2, 0.9), (1.5, 1.5, 0.6), 'parchemin')
    a.bloc(G, (x - 0.7, 13.2, -1.6), (0.4, 1.0, 1.0), 'gemme')
    return a.m


def varlock():
    """Le maitre vampire : armure d'acier noirci a filigrane d'argent, epaulieres en etages, cape doublee de rouge,
    epee runique qui luit."""
    a = Sang('varlock')
    e = corps(a, l=1.12, gant='laque_s', doigts=1.1)
    tete(a, oreille=1.4)
    cheveux_courts(a)
    h, t, b = 'tete', 'torse', 'bassin'
    for s in (1, -1):
        for j in range(3):
            a.meche(h, P(s, 0.4 + j * 0.9, 37.2, -1.0 + j * 0.8), (s * 0.2, 0.3, 1), 4.2, 1.2, 'cheveux', ep=0.8)
    a.bloc(t, (0, 25.2, -1.0), (8.8, 4.6, 4.4), 'laque', (4, 0, 0))
    for k in range(4):
        a.bloc(t, (0, 22.2 - k * 1.5, -0.5), (8.0 - k * 0.4, 1.5, 5.0 - k * 0.12), 'laque' if k % 2 == 0 else 'laque_s')
    a.bloc(t, (0, 25.2, -3.4), (2.0, 2.0, 0.5), 'laque_s', (0, 0, 45))
    a.bloc(t, (0, 25.2, -3.7), (0.9, 0.9, 0.4), 'rune', (0, 0, 45))
    a.bloc('cou', (0, 28.6, -0.1), (3.6, 1.8, 3.6), 'laque_s')
    for s in (1, -1):
        b_, v = 'bras_' + cote(s), 'avbras_' + cote(s)
        for k in range(3):
            a.cote(b_, s, (e + 0.5 + k * 0.3, 27.6 - k * 1.5, 0), (4.6 - k * 0.4, 1.6, 5.4 - k * 0.5), 'laque' if k != 1 else 'laque_s', (0, 0, -20 - k * 8))
        a.cote(b_, s, (e + 1.8, 27.4, 0), (0.6, 0.6, 0.6), 'rune')
        a.cote(v, s, (e, 18.4, 0), (3.1, 4.6, 3.3), 'laque')
        a.cote(v, s, (e, 20.8, 0.2), (3.4, 1.6, 3.6), 'laque_s')
        for k in range(3):
            a.cote(b, s, (3.2 + k * 0.25, 16.4 - k * 1.9, -0.3), (3.6, 2.0, 5.0), 'laque' if k % 2 == 0 else 'laque_s', (0, 0, 10 + k * 3))
        a.cote('tibia_' + cote(s), s, (1.8, 5, -0.4), (3.2, 5, 3.0), 'laque')
        a.cote('tibia_' + cote(s), s, (1.8, 8.6, -1.4), (3.0, 2.0, 1.4), 'laque_s')
    a.bloc(b, (0, 17.2, 0), (8, 1.5, 5.2), 'laque_s')
    a.toile(b, [[-1.6, 16.6, -2.8], [1.6, 16.6, -2.8], [2.0, 5.6, -3.6], [-2.0, 5.6, -3.6]], 'cape', veines=[0, 30, -2], libre=(2,))
    cape(a, g0=80, n=9, r0=4.6, r1=10.4, y1=0.8, pointe=1.4)
    # epee runique : lame large, gouttiere rouge qui luit, garde en croissant
    x, A = -e, 'arme'
    a.bloc(A, (x, 14.8, -0.4), (0.9, 3.0, 0.9), 'laque_s')
    a.bloc(A, (x, 16.6, -0.4), (1.3, 1.3, 1.3), 'argent', (45, 0, 45))
    croissant(a, A, (x, 12.4, -0.4), 1.6, 'argent', tour=90)
    a.bloc(A, (x, 3.4, -0.4), (0.5, 16, 1.9), 'acier')
    a.bloc(A, (x, 3.4, -0.4), (0.6, 14, 0.4), 'rune')
    a.corne(A, [x, -4.6, -0.4], (0, -1, 0), 2.2, 1.4, 'acier', n=2)
    return a.m


for _p in PALS.values():
    _p.setdefault('verre', ('lueur', (230, 24, 34)))
    _p.setdefault('cuir_b', ('velours', (70, 40, 30)))
    _p.setdefault('rune', ('lueur', (240, 40, 50)))
    _p.setdefault('jupon', ('cape', (120, 16, 30), {'ton2': (60, 8, 18)}))
    _p.setdefault('robe', ('cape', (40, 30, 44), {'ton2': (20, 16, 24), 'plis': 1.1}))
    _p.setdefault('laque', ('laque', (46, 46, 56), {'fil': (190, 194, 210)}))
    _p.setdefault('laque_s', ('laque', (26, 26, 32), {'fil': (150, 20, 30)}))

TOUS = [('sanguina', 'Sanguina, la Reine', sanguina), ('maximilien', 'Maximilien', maximilien), ('vermilia', 'Vermilia', vermilia),
        ('lyssandra', 'Lyssandra', lyssandra), ('mordred', 'Mordred', mordred), ('ravena', 'Ravena', ravena),
        ('lilispera', 'Lilispera', lilispera), ('vladislav', 'Vladislav', vladislav), ('varlock', 'Varlock', varlock)]


def vues():
    """Trois quarts de tous, puis le visage de pres."""
    o = []
    M = [(n, t, f()) for n, t, f in TOUS]
    for n, t, m in M:
        o.append((t, m, PALS[n], D_, None, (), 28, -6))
    for n, t, m in M:
        o.append(('', m, PALS[n], D_, None, BUSTE + ('aureole', 'grimoire'), 20, -3))
    return o, (440, 640), 9


# taille en jeu (le modele brut fait 2,35 blocs, comme les seigneurs)
ECHELLES = {'sanguina': 1.10, 'vladislav': 1.10, 'varlock': 1.08, 'maximilien': 1.06}
FEMMES = ('sanguina', 'lilispera', 'lyssandra', 'vermilia', 'ravena')
