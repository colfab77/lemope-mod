"""Le Veilleur pendu : grand vampire aile a tete de chauve-souris.  Le jour il dort tete en bas, enroule dans ses ailes comme un
cadavre dans son drap ; la nuit il tombe du plafond.  Deux jeux d'ailes : 'cape_l/r' (repliees) et 'aile_l/r' (ouvertes)."""
import math
from formes_sang import Sang, P, cote, entre
from peintre_sang import PAL  # noqa: F401


def jambe(a, s):
    c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
    a.os(c, 'bassin', P(s, 3.4, 27, 1))
    a.membre(c, [P(s, 3.2, 28, 1), P(s, 4.6, 22, -2.4), P(s, 5, 17, -5)], [(5, 6), (5, 6), (3.2, 3.6)], 'peau')
    a.os(t, c, P(s, 5, 17, -5))
    a.cote(t, s, (5, 17.2, -6), (3.6, 3.4, 2.6), 'peau_s', (-25, 0, 0))
    a.membre(t, [P(s, 5, 17, -5), P(s, 5.1, 12, 0), P(s, 5.2, 8, 4)], [(3, 3.4), (3.4, 4), (2, 2.2)], 'peau')
    a.os(p, t, P(s, 5.2, 8, 4))
    a.membre(p, [P(s, 5.2, 8.6, 4.4), P(s, 5.2, 2, 1)], [(2.2, 2.4), (2.6, 2.4)], 'peau_s')
    a.griffe(p, P(s, 5.2, 7.4, 4.6), (0, -0.2, 1), 3.6, 1.3)
    for k in (-1, 0, 1):                                                              # orteils prenants
        a.poutre(p, P(s, 5.2 + k * 0.6, 1.8, 0.6), P(s, 5.2 + k * 2.3, 1.3, -4.4), 1.5, 1.6, 'peau_s', rab=0.2)
        a.griffe(p, P(s, 5.2 + k * 2.3, 1.5, -4.4), (s * k * 0.25, 0, -1), 3.4, 1.4)
    a.griffe(p, P(s, 5.2, 1.6, 1.6), (0, -0.1, 1), 3.2, 1.4)


def tete(a):
    a.os('cou', 'torse', [0, 44, -5])
    a.membre('cou', [[0, 43, -4], [0, 48, -7.4], [0, 51, -8]], [(6.4, 7), (4.6, 5), (4.6, 5)], 'peau')
    a.os('tete', 'cou', [0, 50.5, -8])
    h = 'tete'
    a.bloc(h, (0, 53.6, -9.4), (7.4, 7, 7.6), 'peau')
    a.bloc(h, (0, 57.0, -8.4), (5.6, 1.6, 6.4), 'peau')
    a.bloc(h, (0, 52.4, -14.2), (5.4, 3.6, 4.4), 'peau', (10, 0, 0))                     # mufle court
    # feuille nasale : trefle de chair dresse
    a.bloc(h, (0, 54.4, -16.2), (3.8, 1.8, 1.2), 'chair', (-16, 0, 0))
    a.bloc(h, (0, 56.8, -15.6), (2.4, 4.4, 1.0), 'chair', (-24, 0, 0))
    a.bloc(h, (0, 59.2, -14.4), (1.2, 2.6, 0.8), 'chair', (-30, 0, 0))
    for s in (1, -1):
        a.cote(h, s, (1.0, 53.4, -16.7), (0.8, 1.2, 0.6), 'vide')
        a.cote(h, s, (2.5, 55.0, -13.6), (2.8, 2.6, 1.0), 'vide', (0, -28, -14))
        a.cote(h, s, (2.55, 55.0, -14.1), (1.5, 1.3, 0.7), 'oeil', (0, -28, -14))
        a.cote(h, s, (2.7, 56.9, -13.4), (3.6, 1.2, 2.2), 'peau_s', (0, -24, 22))            # arcade froncee
        a.cote(h, s, (3.4, 52.4, -11.6), (1.4, 2.6, 5.0), 'peau_s', (0, 8, 0))
        for k, L in enumerate((4.6, 1.8, 1.5)):                                          # crocs du haut
            a.corne(h, P(s, 1.4 + k * 0.55, 51.2, -15.8 + k * 1.7), (0, -1, -0.05), L, 1.1 - k * 0.15, 'dent', n=3)
        # grandes oreilles : toiles nervurees tendues sur un cartilage
        o = 'oreille_' + cote(s)
        a.os(o, h, P(s, 3, 56.4, -8.4))
        b0, b1, pt = P(s, 1.4, 57, -10), P(s, 4.4, 52.4, -7.6), P(s, 7.4, 70, -7)
        milieu, haut = P(s, 10.8, 58, -4.6), P(s, 11, 64.6, -5.4)
        a.toile(o, [b0, P(s, 3.4, 64, -9), pt, haut, milieu, b1], 'membrane_c', veines=entre(b0, b1, 0.5), libre=(3,))
        a.membre(o, [b0, P(s, 3.4, 64, -9), pt], [(1.8, 1.8), (1.3, 1.3), (0.7, 0.7)], 'peau_s')
        a.membre(o, [b1, milieu], [(1.6, 1.6), (0.8, 0.8)], 'peau_s')
        a.corne(o, P(s, 2.8, 57, -10.4), (s * 0.35, 1, -0.1), 5, 1.2, 'chair', n=3)
        for k in range(3):                                                               # houppe de crins
            a.meche(h, P(s, 1.2 + k, 57 - k * 1.8, -5.4), (s * 0.3, 0.3 - k * 0.35, 1), 7 - k, 3, 'poil', ep=1.4)
    a.os('machoire', h, [0, 51.4, -10.4], (-14, 0, 0))
    j = 'machoire'
    a.bloc(j, (0, 49.9, -13), (4.4, 1.6, 6.4), 'peau_s')
    a.bloc(j, (0, 50.8, -13), (3.0, 0.5, 5.4), 'gueule')
    for s in (1, -1):
        for k, L in enumerate((2.6, 1.4, 1.2)):
            a.corne(j, P(s, 1.6, 50.6, -15.7 + k * 1.6), (0, 1, -0.05), L, 0.9, 'dent', n=2)
    a.bloc(j, (0, 49.8, -16.3), (3.2, 1.5, 0.3), 'chair')
    a.corne(j, [0, 49.4, -15.8], (0, -1, -0.3), 3.2, 1.6, 'peau_s', n=3)


def epaule(s):
    return P(s, 7.4, 42, -2)


def aile_ouverte(a, s):
    a.aile(s, 'torse', epaule(s), P(s, 20, 49, 5), P(s, 34, 57, -3), P(s, 4.6, 24, 6), P(s, 24, 25, 12),
           [P(s, 52, 77, -1), P(s, 66, 60, 6), P(s, 60, 38, 11), P(s, 45, 24, 13)])


def cape(a, s, cocon=False):
    """Aile repliee : elle tombe des epaules et enveloppe le corps comme un linceul de peau.  cocon : fermee devant, pour dormir."""
    o = ('cocon_' if cocon else 'cape_') + cote(s)
    E = epaule(s)
    a.os(o, 'torse', E)
    K = P(s, 11.4, 45.6, 0.5)                                                       # poignet, au-dessus de l'epaule
    a.membre(o, [E, P(s, 11.2, 32, 4.4)], [(4.4, 5), (3, 3.4)], 'peau')
    a.membre(o, [P(s, 11.2, 32, 4.4), K], [(2.8, 3), (2.4, 2.4)], 'peau')
    a.griffe(o, P(s, 11.2, 31.4, 4.8), (s * 0.2, -0.3, 1), 5, 1.8)
    a.griffe(o, K, (s * 0.15, 0.9, -0.7), 6.6, 2.2, courbe=(0, -0.42, -0.1))
    # doigts replies vers le bas, de l'avant vers le dos, avec leur pan de peau
    bas = [P(s, 2.6, 13, -9.6), P(s, 8.6, 8, -7.2), P(s, 13, 5.4, -1), P(s, 12.4, 5, 6), P(s, 6.4, 7.4, 11), P(s, 0.4, 13, 11.6)]
    haut = [P(s, 6.6, 42.6, -7), P(s, 10.4, 44.6, -4.4), K, P(s, 11, 44, 3), P(s, 6.8, 44.4, 6), P(s, 0.4, 44, 6.6)]
    if cocon:                                                                      # les deux ailes se croisent sur la poitrine
        bas[:3] = [P(s, -2.4, 9, -8.4 - s * 0.4), P(s, 5.6, 5.4, -8.6), P(s, 10, 4, -2)]
        bas[3:] = [P(s, 9.6, 4, 5), P(s, 5, 5, 9), P(s, 0.2, 8, 9.6)]
        haut[:2] = [P(s, -2.6, 45, -12.4 - s * 0.4), P(s, 7.6, 46.4, -8.6)]
    for k in range(5):
        cr = entre(entre(bas[k], bas[k + 1], 0.5), haut[k], 0.12)
        a.toile(o, [haut[k], bas[k], cr, bas[k + 1], haut[k + 1]], 'membrane', veines=haut[min(k + 1, 4)], libre=(1, 2))
        if k < 5:
            a.membre(o, [haut[k], entre(haut[k], bas[k], 0.5), bas[k]], [(1.8, 1.8), (1.5, 1.5), (0.8, 0.8)], 'peau_s', rab=0.2)
            a.griffe(o, bas[k], (0, -1, 0), 3, 0.9, courbe=(0, 0, -0.1))


def build():
    a = Sang('veilleur')
    a.os('root', None, [0, 0, 0])
    a.os('bassin', 'root', [0, 27, 1])
    b = 'bassin'
    a.bloc(b, (0, 27.4, 1), (8.6, 5, 6), 'peau_s')
    # lambeau de linceul et ceinture d'os
    a.toile(b, [[-3.4, 28.4, -2.6], [3.4, 28.4, -2.6], [2.6, 10, -5], [-2.6, 9, -5]], 'linceul_s', veines=[0, 60, 0], libre=(2,))
    a.toile(b, [[-3.8, 28.4, 4.4], [3.8, 28.4, 4.4], [3, 12, 8], [-3, 11, 8]], 'linceul_s', veines=[0, 60, 4], libre=(2,))
    a.bloc(b, (0, 29, 1), (9.2, 1.6, 6.8), 'bande', (0, 0, 3))
    for s in (1, -1):
        a.cote(b, s, (3.2, 28, -3), (1.6, 2.2, 1.6), 'os')
    a.os('torse', b, [0, 30, 1])
    t = 'torse'
    a.membre(t, [[0, 29, 1.4], [0, 35, 0.6], [0, 40, -1.6]], [(6, 5), (6.4, 6.4), (9, 8.6)], 'peau')
    a.bloc(t, (0, 40.4, -2), (12, 7.6, 8.4), 'peau', (14, 0, 0))
    a.bloc(t, (0, 41.2, -6.2), (1.6, 6.4, 1.6), 'os_s', (14, 0, 0))                    # brechet
    for s in (1, -1):
        a.cote(t, s, (2.9, 41.0, -5.9), (4.4, 4.6, 1.6), 'peau', (14, -8, s * 0 + 4))
        for k in range(4):                                                             # cotes saillantes
            a.poutre(t, P(s, 1.0, 37.2 - k * 1.7, -4.2 + k * 0.7), P(s, 4.4 - k * 0.3, 36.2 - k * 1.7, -1.6 + k * 0.4), 0.9, 0.9, 'os_s', rab=0.2)
        for k in range(5):                                                              # col de crins
            g = -0.5 + k * 0.62
            a.meche(t, P(s, 1.2 + k * 1.2, 45.4 - k * 0.5, 0.6 - (k > 2) * 2 * (k - 2)), (s * (0.15 + k * 0.17), -0.25 - 0.1 * k, 1.1 - g * 0.55), 10 - k * 0.6, 3.6, 'poil', ep=2)
        aile_ouverte(a, s)
        cape(a, s)
        cape(a, s, True)
        jambe(a, s)
    for k in range(5):
        a.corne(t, [0, 31 + k * 2.8, 3.6 + (k > 2) * 0.6], (0, 0.4, 1), 3 + k * 0.4, 1.6, 'os_s', n=3)
    tete(a)
    return a.echelle(1.0)


def deux(p, nom, v):
    p[nom + '_l'] = v
    p[nom + '_r'] = (v[0], -v[1], -v[2], -v[3], v[4], v[5])
    return p


CRI = {'machoire': (-26, 0, 0, 0, 0, 0), 'tete': (6, 0, 0, 0, 0, 0), 'torse': (-8, 0, 0, 0, 0, 0)}
deux(CRI, 'cuisse', (8, 0, 0, 0, 0, 0))
VOL = {'root': (-52, 0, 0, 0, 0, 0), 'cou': (30, 0, 0, 0, 0, 0), 'tete': (18, 0, 0, 0, 0, 0), 'machoire': (-22, 0, 0, 0, 0, 0)}
deux(VOL, 'cuisse', (-30, 0, 0, 0, 0, 0)); deux(VOL, 'pied', (-50, 0, 0, 0, 0, 0)); deux(VOL, 'aile', (0, 0, 6, 0, 0, 0))
PENDU = {'root': (0, 0, 180, 0, 80, 0), 'cou': (-8, 0, 0, 0, 0, 0), 'tete': (-26, 0, 0, 0, 0, 0)}
deux(PENDU, 'cuisse', (-34, 0, 0, 0, 0, 0)); deux(PENDU, 'tibia', (58, 0, 0, 0, 0, 0)); deux(PENDU, 'pied', (-60, 0, 0, 0, 0, 0))
OUV, FER, DODO = ('cape', 'cocon'), ('aile', 'cocon'), ('aile', 'cape')


def poutre():
    a = Sang('poutre')
    a.os('root', None, [0, 0, 0])
    a.bloc('root', (0, 81, 3), (40, 3.4, 4), 'bois_s')
    a.bloc('root', (0, 87, 3), (44, 9, 13), 'pierre')
    return a.m


def vues():
    m = build()
    return ([('Le Veilleur pendu', m, PAL, 2, None, FER, 34, -6), ('face', m, PAL, 2, None, FER, 0, -4), ('profil', m, PAL, 2, None, FER, 90, -3),
             ('réveil : ailes ouvertes, cri', m, PAL, 2, CRI, OUV, 24, -4), ('en vol', m, PAL, 2, VOL, OUV, 38, -28), ('il dort pendu', m, PAL, 2, PENDU, DODO, 28, 4, (poutre(), PAL))],
            (680, 640), 3)
