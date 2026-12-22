"""Le peuple des lezards : guerriers-pretres du marais (look inca, maya, azteque).

Bipedes digitigrades muscles, longue queue de balancier, gueule de saurien entrouverte.  Cinq tetes :
cameleon, basilic, caiman, iguane, dragon (l'empereur).  Memes noms d'os que les rats, fennecs et kobolds
(bassin, torse, cou, tete, machoire, bras/avbras/main, cuisse/tibia/pied, queue1..4, arme, arme_g).
Unites : pixels (16 = un bloc). Sol a y = 0, avant vers -Z, cote +1 = os '_l'.
"""
import math
import chemins  # noqa: F401
from geo import Model, world_quads, FACES
from dragon import box, P
from formes import chanfrein, lame

#   echelle, largeur, voute, tete, robe, nom
RANGS = {
    'eclaireur': dict(ech=0.92, k=0.88, voute=-20, tete='cameleon', robe='emeraude', nom='Œil-de-Liane (éclaireur)'),
    'jaguar': dict(ech=1.06, k=1.08, voute=-14, tete='basilic', robe='ocre', nom='Guerrier-Jaguar'),
    'aigle': dict(ech=1.04, k=1.0, voute=-12, tete='basilic', robe='lagune', nom='Guerrier-Aigle'),
    'gardien': dict(ech=1.36, k=1.42, voute=-22, tete='caiman', robe='marecage', nom='Gardien du Temple (caïman)'),
    'pretre': dict(ech=1.06, k=0.96, voute=-10, tete='iguane', robe='corail', nom='Prêtre du Soleil'),
    'empereur': dict(ech=1.22, k=1.18, voute=-8, tete='dragon', robe='obsidienne', nom='Empereur-Serpent (chef)'),
}
CLASSES = list(RANGS)
CHAIR = ('l_ecaille', 'l_peau', 'l_ventre')


def cote(s):
    return 'l' if s > 0 else 'r'


def plume(m, bone, pied, larg, long_, mat, rot=(0, 0, 0)):
    return lame(m, bone, pied, larg, long_, 0, mat, rot=rot, faces=['north'])


def eventail(m, bone, centre, n, a0, a1, rayon, larg, long_, mats, tilt=0, bombe=0.0):
    """Plumes en eventail autour de centre (plan x-y) ; bombe : plumes du milieu plus longues."""
    x, y, z = centre
    for i in range(n):
        t = i / max(1, n - 1)
        a = a0 + (a1 - a0) * t
        r = math.radians(a)
        L = long_ * (1 + bombe * math.sin(math.pi * t))
        plume(m, bone, [x - math.sin(r) * rayon, y + math.cos(r) * rayon, z + (i % 2) * 0.12], larg, L, mats[i % len(mats)], rot=(tilt, 0, a))


def corps(m, k, voute):
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 13, 1])
    b, t = 'bassin', 'torse'
    m.cube(b, [-2.9 * k, 11.4, -1.6], [5.8 * k, 3.6, 4.6], 'l_ecaille')
    hx = 2.7 * k
    for s in (1, -1):
        c, ti, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, hx, 12.8, 0.4), [-34, s * -10, s * 3])
        m.bone(ti, c, P(s, hx, 7.0, 0.2), [66, 0, 0])
        m.bone(p, ti, P(s, hx, 1.9, 0.6), [-32, 0, s * -3])
        m.mirror_group('jambe')
        w = 3.3 * k
        box(m, c, s, hx - w / 2, 8.6, -1.9, w, 5.4, 4.6, 'l_ecaille')
        box(m, c, s, hx - w * 0.4, 6.2, -1.6, w * 0.8, 3.0, 3.4, 'l_ecaille')
        box(m, c, s, hx - w * 0.3, 6.4, -2.2, w * 0.6, 2.0, 0.8, 'l_plaque')                 # genou
        box(m, ti, s, hx - w * 0.36, 3.8, -0.9, w * 0.72, 3.6, 2.8, 'l_ecaille')
        box(m, ti, s, hx - w * 0.28, 1.4, -0.4, w * 0.56, 2.8, 1.9, 'l_ecaille')
        box(m, p, s, hx - w * 0.36, 0.0, -1.6, w * 0.72, 1.7, 3.6, 'l_ecaille')
        for i in (-1, 0, 1):                                                                 # trois longs doigts
            x, _, z = P(s, hx + i * w * 0.36, 0, -1.4)
            m.cube(p, [x - 0.55 * k, 0.05, z - 2.9], [1.1 * k, 1.1, 3.2], 'l_ecaille', pivot=[x, 0, z], rotation=[0, s * -i * 16, 0])
            d = s * i * 0.28
            m.horn(p, [x + d * 2.7, 0.6, z - 2.7], [d, -0.22, -1], 1.7, 0.75, 'l_griffe', parts=2)
        m.horn(p, P(s, hx, 0.8, 1.8), [0, -0.3, 1], 1.4, 0.7, 'l_griffe', parts=1)
        m.mirror_group(None)
    # torse en V : taille prise, large poitrail, epaules hautes
    m.bone(t, b, [0, 14.4, 0.8], [voute, 0, 0])
    m.cube(t, [-2.5 * k, 13.6, -1.5], [5.0 * k, 3.8, 4.0], 'l_ecaille')
    m.cube(t, [-3.3 * k, 17.0, -2.2], [6.6 * k, 5.2, 5.2], 'l_ecaille')
    m.cube(t, [-3.7 * k, 20.0, -1.7], [7.4 * k, 2.8, 4.4], 'l_ecaille')
    m.cube(t, [-1.9 * k, 13.8, -1.9], [3.8 * k, 4.0, 0.8], 'l_ventre')
    m.cube(t, [-2.7 * k, 17.6, -2.8], [5.4 * k, 4.2, 1.0], 'l_ventre')
    for i in range(4):                                                                       # plaques du dos
        lame(m, t, [0, 14.4 + i * 2.3, 2.4 + (i > 0) * 0.5], 2.6 * k, 2.6, 0.9, 'l_plaque', rot=(24, 0, 0))
    ax = 4.3 * k
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, ax, 21.4, 0.4), [6, 0, s * 22])
        m.bone(f, a, P(s, ax + 0.4, 16.6, 0.4), [50, 0, s * -10])
        m.bone(mn, f, P(s, ax + 0.4, 11.8, 0.4))
        m.mirror_group('bras')
        w = 2.5 * k
        box(m, a, s, ax - w / 2 + 0.3, 19.4, -1.3, w * 1.12, 3.4, 3.3, 'l_ecaille')
        box(m, a, s, ax - w / 2 + 0.5, 16.0, -0.8, w * 0.9, 4.0, 2.5, 'l_ecaille')
        box(m, f, s, ax - w / 2 + 0.4, 13.8, -0.8, w, 3.0, 2.5, 'l_ecaille')
        box(m, f, s, ax - w / 2 + 0.6, 11.6, -0.5, w * 0.8, 2.6, 1.9, 'l_ecaille')
        m.horn(f, P(s, ax + 0.5, 16.2, 1.4), [0, 0.5, 1], 1.8, 0.9, 'l_plaque', parts=2)      # ergot du coude
        box(m, mn, s, ax - w / 2 + 0.45, 9.8, -0.8, w * 0.86, 2.2, 2.4, 'l_ecaille')
        for z in (-0.9, 0.3, 1.4):
            box(m, mn, s, ax - 0.5, 8.6, z - 0.4, 1.3, 1.6, 0.85, 'l_ecaille')
            m.horn(mn, P(s, ax + 0.2, 8.7, z), [s * -0.25, -1, -0.3], 1.3, 0.6, 'l_griffe', parts=1)
        m.mirror_group(None)
    # arme verticale au repos : on annule l'inclinaison du bras
    for n, s in (('arme', -1), ('arme_g', 1)):
        m.bone(n, 'main_' + cote(s), P(s, ax + 0.2, 10.4, 0.2), [-voute - 56 - (8 if s < 0 else 0), 0, -12 if s > 0 else 20])
    # queue de balancier : quatre troncons qui s'affinent, plaques dressees
    y, z = 13.0, 2.4
    larg = [4.2, 3.3, 2.4, 1.6, 0.7]
    for i in range(4):
        n = 'queue%d' % (i + 1)
        m.bone(n, 'queue%d' % i if i else b, [0, y, z], [(-26, 12, 16, 12)[i], 0, 0])
        w0, w1 = larg[i] * k, larg[i + 1] * k
        L = 5.6
        for j in range(2):
            w = w0 + (w1 - w0) * (j * 0.5 + 0.1)
            m.cube(n, [-w / 2, y - w * 0.5, z - 0.4 + j * L / 2], [w, w, L / 2 + 0.6], 'l_ecaille')
            lame(m, n, [0, y + w * 0.4, z + 1.2 + j * L / 2], 1.0 * k, 2.4 - i * 0.4, 1.3, 'l_plaque', rot=(38, 0, 0))
        z += L
    return dict(k=k, ax=ax, hx=hx, y=y)


# ====================================================================== tetes
def tete(m, genre, k, voute):
    m.bone('cou', 'torse', [0, 21.8, 0.0], [-20 - voute * 0.3, 0, 0])
    g = {'caiman': 1.3, 'dragon': 1.12, 'cameleon': 0.94}.get(genre, 1.0)
    m.cube('cou', [-1.9 * g, 20.8, -1.7], [3.8 * g, 5.0, 3.8], 'l_ecaille')
    m.cube('cou', [-1.3 * g, 20.6, -2.1], [2.6 * g, 5.0, 0.7], 'l_ventre')
    for i in range(2):
        lame(m, 'cou', [0, 21.8 + i * 1.9, 1.8], 1.8 * g, 2.4, 0.9, 'l_plaque', rot=(30, 0, 0))
    m.bone('tete', 'cou', [0, 25.4, 0.0], [20 - voute * 0.7 + 4, 0, 0])
    h = 'tete'
    long_ = {'caiman': 9.0, 'dragon': 7.0, 'cameleon': 4.6, 'iguane': 5.0}.get(genre, 6.4)    # museau
    L0 = 2.7 * g
    m.cube(h, [-L0, 25.0, -4.6], [2 * L0, 3.6, 5.4], 'l_ecaille')
    m.cube(h, [-L0 * 0.8, 28.2, -4.2], [L0 * 1.6, 0.8, 4.6], 'l_plaque')
    # museau : trois troncons anguleux, dessus de plaques, narines
    pente = {'iguane': 0.9, 'cameleon': 1.2}.get(genre, 0.5)
    for i in range(3):
        w = L0 * (0.86 - i * (0.10 if genre == 'caiman' else 0.17))
        z = -4.4 - long_ * (i + 1) / 3
        ht = 2.7 - i * pente * 0.7
        m.cube(h, [-w, 25.2, z], [2 * w, ht, long_ / 3 + 0.3], 'l_ecaille')
        m.cube(h, [-w * 0.5, 25.2 + ht - 0.2, z + 0.1], [w, 0.55, long_ / 3 - 0.3], 'l_plaque')
        for s in (1, -1):                                                                     # crocs du haut
            for j in range(2):
                m.horn(h, P(s, w - 0.25, 25.4, z + 0.5 + j * long_ / 6), [s * 0.12, -1, -0.05], 1.3 if (i + j) % 2 else 0.9, 0.5, 'l_dent', parts=1)
    bout = -4.4 - long_
    w = L0 * 0.5
    for s in (1, -1):
        box(m, h, s, w * 0.35, 26.1, bout - 0.1, 0.55, 0.5, 0.3, 'l_noir')
    # machoire entrouverte, menton, crocs du bas, langue
    m.bone('machoire', h, [0, 25.2, -2.2], [-13, 0, 0])
    j_ = 'machoire'
    m.cube(j_, [-L0 * 0.92, 23.5, -4.6], [L0 * 1.84, 1.5, 4.4], 'l_ecaille')
    m.cube(j_, [-L0 * 0.7, 23.7, -4.4 - long_ * 0.55], [L0 * 1.4, 1.2, long_ * 0.6], 'l_ventre')
    m.cube(j_, [-L0 * 0.5, 23.8, bout + 0.3], [L0, 1.1, long_ * 0.5], 'l_ventre')
    m.cube(j_, [-L0 * 0.45, 24.7, bout + 1.2], [L0 * 0.9, 0.4, long_ + 1], 'l_gueule')
    m.cube(j_, [-0.5, 25.0, bout + 0.6], [1.0, 0.3, long_ - 0.6], 'l_langue')
    for s in (1, -1):
        for i in range(3):
            m.horn(j_, P(s, L0 * (0.44 + i * 0.1), 24.7, bout + 0.7 + i * long_ * 0.25), [s * 0.1, 1, 0], 1.2, 0.45, 'l_dent', parts=1)
    # yeux enfonces sous une arcade saillante
    for s in (1, -1):
        m.mirror_group('oeil')
        if genre == 'cameleon':                                                              # tourelles
            box(m, h, s, L0 - 0.7, 25.8, -4.4, 1.9, 2.8, 2.8, 'l_plaque', pivot=P(s, L0, 27, -3), rotation=[0, s * -18, 0])
            box(m, h, s, L0 + 0.7, 26.3, -3.9, 0.9, 1.8, 1.8, 'l_ecaille', pivot=P(s, L0, 27, -3), rotation=[0, s * -18, 0])
            box(m, h, s, L0 + 1.4, 26.7, -3.5, 0.4, 1.0, 1.0, 'l_oeil', pivot=P(s, L0, 27, -3), rotation=[0, s * -18, 0])
        else:
            box(m, h, s, L0 * 0.62, 26.9, -4.95, L0 * 0.46, 1.0, 1.7, 'l_oeil', pivot=P(s, L0 * 0.8, 27, -4), rotation=[0, s * -14, s * 10])
            box(m, h, s, L0 * 0.36, 27.8, -5.6, L0 * 0.8, 0.8, 3.6, 'l_plaque', pivot=P(s, L0 * 0.8, 28, -4), rotation=[8, s * -14, s * 12])
        m.mirror_group(None)
    # traits propres a chaque tete
    if genre == 'cameleon':
        for i, (H, z) in enumerate(((3.0, -2.6), (4.6, -0.9), (6.0, 0.8))):                    # casque
            lame(m, h, [0, 27.6, z], 3.6 - i * 0.7, H, 1.9, 'l_plaque', rot=(24, 0, 0))
        for i in range(4):
            m.horn(j_, [0, 23.8, -6.2 + i * 1.4], [0, -1, 0.1], 1.4, 0.6, 'l_ventre', parts=1)
    elif genre in ('basilic', 'iguane'):
        n = 5 if genre == 'basilic' else 7
        for i in range(n):
            a = -10 + i * 14
            m.horn(h, [0, 28.2 - max(0, i - 3) * 0.6, -3.4 + i * 1.0], [0, 1, 0.5 + i * 0.18], 3.0 + 1.6 * math.sin(math.pi * (i + 1) / (n + 1)), 1.0, 'l_voile', parts=2)
        for s in (1, -1):                                                                     # joues en epines
            for i in range(3):
                m.horn(h, P(s, L0 - 0.2, 25.4 + i * 1.0, -0.4), [s * 0.8, 0.1 + i * 0.25, 0.9], 2.4, 0.9, 'l_plaque', parts=2)
        if genre == 'iguane':
            m.cube(j_, [-0.35, 18.6, -5.4], [0.7, 5.2, 4.6], 'l_ventre', pivot=[0, 23.5, -3], rotation=[-14, 0, 0])   # fanon
    elif genre == 'caiman':
        for s in (1, -1):
            for i in range(4):
                m.horn(h, P(s, L0 * 0.7, 28.6 - i * 0.1, -3.2 + i * 1.3), [s * 0.5, 1, 0.5], 1.9, 1.2, 'l_plaque', parts=2)
            for i in range(4):                                                                # grands crocs qui debordent
                m.horn(j_, P(s, L0 * 0.74 - i * 0.12, 24.3, -5.4 - i * 1.9), [s * 0.22, 1, 0], 2.3 - (i % 2) * 0.7, 0.8, 'l_dent', parts=2)
            box(m, h, s, 0.4, 26.4, bout + 0.2, 1.3, 1.0, 1.4, 'l_plaque')
    elif genre == 'dragon':
        for s in (1, -1):
            m.horn(h, P(s, 1.9, 28.0, -0.6), [s * 0.45, 0.35, 1], 8.0, 1.7, 'l_corne', bend=(s * -0.05, 0.28, -0.1), parts=5)
            m.horn(h, P(s, 2.6, 26.4, -0.2), [s * 0.8, 0.0, 1], 4.6, 1.2, 'l_corne', bend=(0, 0.2, 0), parts=3)
            m.horn(j_, P(s, 2.0, 24.0, -2.0), [s * 0.5, -0.6, 0.6], 2.6, 0.9, 'l_corne', parts=2)
        m.horn(h, [0, 27.0, bout + 1.4], [0, 1, 0.1], 2.6, 1.1, 'l_corne', bend=(0, 0, 0.2), parts=3)
    return dict(g=g, L0=L0, bout=bout, long=long_)


# ====================================================================== pieces communes
def ceinture(m, d, long_=7.0, mat='l_tissu', larg=3.6):
    """Maxtlatl : ceinture d'or a glyphe, longs pans tisses devant et derriere."""
    k, b = d['k'], 'bassin'
    m.cube(b, [-3.1 * k, 13.4, -1.9], [6.2 * k, 1.6, 5.2], 'l_cuir')
    m.cube(b, [-1.6, 13.0, -2.5], [3.2, 2.4, 0.8], 'l_or')
    m.cube(b, [-0.6, 13.6, -2.8], [1.2, 1.2, 0.5], 'l_jade', pivot=[0, 14.2, -2.6], rotation=[0, 0, 45])
    lame(m, b, [0, 13.6, -2.2], larg * k, long_, 0.4, mat, rot=(180 + 5, 0, 0))
    lame(m, b, [0, 13.4, 3.4], larg * k, long_ * 0.7, 0.4, mat, rot=(180 - 24, 0, 0))
    for s in (1, -1):
        lame(m, b, P(s, 3.0 * k, 13.8, 0.6), 3.4, 3.6, 0.6, 'l_cuir', rot=(180, 90, s * -12))


def bracelets(m, d, mat='l_or', jambe=True):
    k, ax, hx = d['k'], d['ax'], d['hx']
    for s in (1, -1):
        w = 2.5 * k
        box(m, 'avbras_' + cote(s), s, ax - w / 2 + 0.2, 12.2, -1.0, w + 0.4, 2.6, 2.9, mat)
        if jambe:
            w = 3.3 * k
            box(m, 'tibia_' + cote(s), s, hx - w * 0.38, 1.9, -0.8, w * 0.76, 2.0, 2.7, mat)


def collier(m, d, mats=('l_turq', 'l_or'), griffes=True):
    """Large pectoral en etages (mosaique et or)."""
    k = d['k']
    m.cube('torse', [-2.9 * k, 21.0, -3.1], [5.8 * k, 1.9, 5.6], mats[0])
    m.cube('torse', [-2.3 * k, 19.4, -3.3], [4.6 * k, 1.9, 1.0], mats[1])
    m.cube('torse', [-1.0, 17.8, -3.5], [2.0, 2.0, 0.9], mats[0], pivot=[0, 18.8, -3], rotation=[0, 0, 45])
    if griffes:
        for i in range(-2, 3):
            m.horn('torse', [i * 1.0 * k, 19.5 - (2 - abs(i)) * 0.3, -3.3], [0, -1, -0.15], 1.7, 0.65, 'l_dent', parts=2)


def epauliere(m, d, mat, plumes=None, bords='l_orp'):
    k, ax = d['k'], d['ax']
    for s in (1, -1):
        a = 'bras_' + cote(s)
        pv = P(s, ax, 21.6, 0.4)
        m.mirror_group('epaul')
        box(m, a, s, ax - 1.8 * k, 21.4, -2.0, 4.2 * k, 1.8, 4.8, mat, pivot=pv, rotation=[0, 0, s * -14])
        box(m, a, s, ax - 1.2 * k, 19.8, -1.8, 3.8 * k, 1.8, 4.4, mat, pivot=pv, rotation=[0, 0, s * -22])
        box(m, a, s, ax - 1.9 * k, 21.1, -2.2, 4.4 * k, 0.6, 5.2, bords, pivot=pv, rotation=[0, 0, s * -14])
        if plumes:
            for i in range(4):
                plume(m, a, P(s, ax + 1.9 * k, 20.8, -1.4 + i * 1.2), 1.8, 5.0, plumes[i % len(plumes)], rot=(0, 90, s * (-152 + i * 3)))
        m.mirror_group(None)


def macuahuitl(m, x, y0=10.4, L=13.0, gros=1.0):
    """Epee-massue de bois sertie de lames d'obsidienne."""
    a, z = 'arme', 0.2
    m.cube(a, [x - 0.5, y0 - 3.4, z - 0.5], [1.0, 6.4, 1.0], 'l_corde')
    m.cube(a, [x - 0.8, y0 - 4.2, z - 0.8], [1.6, 1.1, 1.6], 'l_orp')
    m.cube(a, [x - 0.65 * gros, y0 + 2.6, z - 1.6 * gros], [1.3 * gros, L, 3.2 * gros], 'l_bois')
    m.cube(a, [x - 0.85 * gros, y0 + 2.6, z - 1.8 * gros], [1.7 * gros, 1.6, 3.6 * gros], 'l_orp')
    m.cube(a, [x - 0.8 * gros, y0 + 7.4, z - 0.9 * gros], [1.6 * gros, 1.8, 1.8 * gros], 'l_turq')
    n = int(L // 2.1)
    for i in range(n):
        for s in (1, -1):
            y = y0 + 4.4 + i * (L - 2.0) / n
            zc = z + s * 1.9 * gros
            m.cube(a, [x - 0.3, y, zc - 0.8 * gros], [0.6, 1.75, 1.6 * gros], 'l_obsi', pivot=[x, y + 0.9, zc], rotation=[s * 14, 0, 0])
    m.cube(a, [x - 0.3, y0 + 2.2 + L, z - 1.0 * gros], [0.6, 1.9, 2.0 * gros], 'l_obsi', pivot=[x, y0 + 3 + L, z], rotation=[45, 0, 0])


def chimalli(m, x, y=11.0, z=-2.0):
    """Bouclier rond de plumes et de mosaique, tenu devant l'avant-bras gauche."""
    g = 'arme_g'
    for w, h in ((9.8, 4.2), (8.4, 7.2), (7.2, 8.4), (4.2, 9.8)):
        m.cube(g, [x - w / 2, y - h / 2, z - (0.05 if w == 8.4 else 0) - (0.03 if w == 4.2 else 0)], [w, h, 0.9], 'l_bouclier', pivot=[x, y, z], rotation=[0, 0, 0])
    m.cube(g, [x - 0.8, y - 0.8, z - 0.9], [1.6, 1.6, 1.0], 'l_orp', pivot=[x, y, z], rotation=[0, 0, 45])
    eventail(m, g, [x, y, z + 0.7], 9, 116, 244, 4.2, 2.0, 5.4, ['l_plumer', 'l_plumev', 'l_plumeo'], bombe=0.25)


# ====================================================================== les classes
def kit_eclaireur(m, d, t):
    """Oeil-de-Liane : cameleon, sarbacane, cape de feuilles, flechettes empoisonnees ; il se fond dans le decor."""
    k, ax = d['k'], d['ax']
    ceinture(m, d, 5.6, larg=3.0)
    bracelets(m, d, 'l_corde')
    m.cube('torse', [-3.4 * k, 20.4, -2.6], [6.8 * k, 1.4, 5.8], 'l_cuir')
    for i in range(9):                                                                       # cape de feuilles
        x = (i - 4) * 0.95
        for r in range(3):
            plume(m, 'torse', [x + (r % 2) * 0.4, 21.6 - r * 2.8, 3.4 + r * 0.25], 2.4, 5.0, 'l_plumev', rot=(180 - 22, 0, x * 3 + (i % 3 - 1) * 5))
    m.segment('torse', [-3.0 * k, 21.6, -3.0], [0.75, -1, 0], 8.6, 0.9, 0.5, 'l_cuir')
    for i in range(4):
        m.segment('torse', [-1.9 + i * 1.0, 20.6 - i * 1.3, -3.5], [0.2, 1, 0], 1.6, 0.35, 0.35, 'l_bois')
        m.cube('torse', [-1.95 + i * 1.0, 22.0 - i * 1.3, -3.8], [0.6, 0.8, 0.6], 'l_plumer' if i % 2 else 'l_plumeo', faces=['north'])
    # gourde de poison
    m.cube('bassin', [2.9 * k, 10.6, -1.0], [2.0, 2.6, 2.0], 'l_corde')
    m.cube('bassin', [3.3 * k, 13.0, -0.6], [1.0, 1.0, 1.0], 'l_poche')
    # sarbacane tenue en travers
    x = -(ax + 0.2)
    m.by_name['arme'].rotation[0] += -34
    m.cube('arme', [x - 0.5, 1.4, -0.3], [1.0, 24.0, 1.0], 'l_bois')
    for y in (2.0, 8.0, 13.6, 19.4, 24.4):
        m.cube('arme', [x - 0.7, y, -0.5], [1.4, 0.9, 1.4], 'l_corde' if y != 24.4 else 'l_orp')
    for i in range(3):
        plume(m, 'arme', [x, 23.6, 0.4 + i * 0.2], 1.6, 4.4, ['l_plumer', 'l_plumeo', 'l_plumev'][i], rot=(170, 40 * (i - 1), 14 * (i - 1)))


def kit_jaguar(m, d, t):
    """Guerrier-Jaguar : tete de jaguar en casque, peau sur les epaules, macuahuitl, bouclier rond."""
    k, ax = d['k'], d['ax']
    h = 'tete'
    ceinture(m, d, 7.6)
    bracelets(m, d)
    collier(m, d)
    epauliere(m, d, 'l_jaguar')
    lame(m, 'torse', [0, 22.4, 3.0], 7.6 * k, 11.0, 0.6, 'l_jaguar', rot=(180 - 26, 0, 0))
    # casque : la gueule du jaguar encadre celle du lezard
    m.cube(h, [-3.3, 27.9, -5.4], [6.6, 3.0, 6.4], 'l_jaguar')
    m.cube(h, [-2.3, 28.0, -8.2], [4.6, 2.0, 3.2], 'l_jaguar')
    m.cube(h, [-0.9, 29.4, -8.5], [1.8, 0.8, 0.8], 'l_noir')
    m.cube(h, [-3.3, 24.0, -0.4], [6.6, 6.0, 1.8], 'l_jaguar')
    for s in (1, -1):
        m.mirror_group('jag')
        box(m, h, s, 2.7, 24.2, -3.2, 0.8, 5.0, 3.6, 'l_jaguar')
        m.horn(h, P(s, 1.8, 28.2, -7.8), [s * 0.05, -1, -0.1], 2.6, 0.8, 'l_dent', parts=2)
        m.horn(h, P(s, 0.8, 28.2, -8.0), [0, -1, 0], 1.1, 0.5, 'l_dent', parts=1)
        box(m, h, s, 1.2, 29.9, -5.75, 1.3, 0.8, 0.5, 'l_jade')
        box(m, h, s, 2.0, 30.5, -2.2, 1.8, 2.0, 0.9, 'l_jaguar', pivot=P(s, 2.8, 30.5, -2), rotation=[0, 0, s * -18])
        m.mirror_group(None)
    eventail(m, h, [0, 29.4, 0.8], 7, -54, 54, 1.0, 2.0, 7.6, ['l_plumer', 'l_plumeo'], tilt=26, bombe=0.35)
    macuahuitl(m, -(ax + 0.2))
    chimalli(m, ax + 1.2)


def kit_aigle(m, d, t):
    """Guerrier-Aigle : heaume a bec d'or, bras empennes comme des ailes, longue lance d'obsidienne."""
    k, ax = d['k'], d['ax']
    h = 'tete'
    ceinture(m, d, 7.0)
    bracelets(m, d)
    collier(m, d, ('l_or', 'l_turq'), griffes=False)
    epauliere(m, d, 'l_orp', ['l_plumen', 'l_plumec'])
    # heaume : crane de plumes, grand bec d'or crochu par-dessus le museau
    m.cube(h, [-3.1, 28.0, -5.0], [6.2, 2.4, 6.0], 'l_orp')
    m.cube(h, [-1.7, 28.2, -8.0], [3.4, 1.9, 3.2], 'l_or')
    m.cube(h, [-1.2, 27.8, -10.2], [2.4, 1.8, 2.6], 'l_orp', pivot=[0, 29, -8], rotation=[-12, 0, 0])
    m.horn(h, [0, 28.0, -10.2], [0, -0.9, -0.5], 2.8, 1.6, 'l_orp', bend=(0, -0.2, 0.3), parts=3)
    for s in (1, -1):
        box(m, h, s, 2.6, 28.9, -4.6, 0.7, 1.0, 1.5, 'l_jade')
        for i in range(4):
            plume(m, h, P(s, 3.0, 29.2 - i * 0.9, -2.6 + i * 0.8), 1.9, 5.6 - i * 0.4, 'l_plumec' if i % 2 else 'l_plumen', rot=(0, s * 72, s * (-64 - i * 16)))
        # ailes accrochees aux bras
        f, a = 'avbras_' + cote(s), 'bras_' + cote(s)
        for i in range(5):
            plume(m, f, P(s, ax + 0.9, 12.4 + i * 1.0, 1.6), 2.3, 8.6 - i * 0.7, 'l_plumen' if i % 2 else 'l_plumec', rot=(118 + i * 6, 0, s * -8))
        for i in range(3):
            plume(m, a, P(s, ax + 1.0, 17.0 + i * 1.3, 1.8), 2.3, 6.4 - i, 'l_plumen' if i % 2 else 'l_plumec', rot=(140 + i * 5, 0, s * -10))
    eventail(m, h, [0, 29.6, 0.2], 7, -38, 38, 0.6, 2.0, 8.0, ['l_plumec', 'l_plumeb', 'l_plumen'], tilt=34, bombe=0.35)
    for i in range(5):                                                                       # queue d'aigle dans le dos
        plume(m, 'torse', [(i - 2) * 1.2, 17.0, 3.6 + (i % 2) * 0.1], 2.4, 11.0 - abs(i - 2), 'l_plumen' if i % 2 else 'l_plumec', rot=(180 - 30, 0, (i - 2) * 7))
    # tepoztopilli
    x = -(ax + 0.2)
    m.cube('arme', [x - 0.45, 0.0, -0.25], [0.9, 24.0, 0.9], 'l_bois')
    m.cube('arme', [x - 0.8, 22.4, -0.6], [1.6, 1.6, 1.6], 'l_orp')
    m.cube('arme', [x - 0.5, 23.8, -1.7], [1.0, 7.0, 3.8], 'l_bois')
    for i in range(4):
        for s in (1, -1):
            m.cube('arme', [x - 0.3, 24.0 + i * 1.7, 0.2 + s * 2.1 - 0.8], [0.6, 1.7, 1.6], 'l_obsi', pivot=[x, 25 + i * 1.7, 0.2 + s * 2.1], rotation=[s * 16, 0, 0])
    m.cube('arme', [x - 0.3, 29.4, -1.3], [0.6, 3.0, 3.0], 'l_obsi', pivot=[x, 30.9, 0.2], rotation=[45, 0, 0])
    for i in range(4):
        plume(m, 'arme', [x, 22.4, 0.2], 1.9, 5.0, ['l_plumer', 'l_plumeo', 'l_plumeb', 'l_plumec'][i], rot=(166, i * 90, 0))


def kit_gardien(m, d, t):
    """Gardien du Temple : caiman colossal, epaules de pierre sculptee moussue, massue-stele."""
    k, ax = d['k'], d['ax']
    ceinture(m, d, 7.6, larg=3.2)
    bracelets(m, d)
    for s in (1, -1):
        a = 'bras_' + cote(s)
        pv = P(s, ax, 21.6, 0.4)
        m.mirror_group('ep')
        box(m, a, s, ax - 2.0 * k, 20.6, -2.6, 4.6 * k, 3.6, 6.0, 'l_pierre', pivot=pv, rotation=[0, 0, s * -12])
        box(m, a, s, ax - 1.4 * k, 23.8, -1.8, 3.2 * k, 1.5, 4.4, 'l_pierre', pivot=pv, rotation=[0, 0, s * -12])
        box(m, a, s, ax + 1.9 * k, 18.0, -2.0, 0.5, 3.4, 4.6, 'l_mousse', pivot=pv, rotation=[0, 0, s * -12])
        for i in range(2):
            m.horn(a, P(s, ax + 1.6 * k, 24.4, -0.6 + i * 2.0), [s * 0.5, 1, 0], 2.6, 1.3, 'l_corne', parts=2)
        box(m, 'avbras_' + cote(s), s, ax - 1.6 * k, 14.0, -1.4, 3.0 * k, 1.0, 3.6, 'l_corde')
        m.mirror_group(None)
    m.cube('torse', [-3.1 * k, 17.0, -3.5], [6.2 * k, 4.6, 1.1], 'l_pierre')                   # plastron-stele
    m.cube('torse', [-1.3, 18.0, -4.0], [2.6, 2.6, 0.8], 'l_or', pivot=[0, 19.3, -3.6], rotation=[0, 0, 45])
    m.cube('torse', [-0.6, 18.7, -4.4], [1.2, 1.2, 0.6], 'l_lueur')
    m.cube('torse', [-3.4 * k, 16.2, -3.0], [6.8 * k, 0.8, 6.6], 'l_corde')
    # anneau d'or dans le nez, bandeau
    m.cube('tete', [-t['L0'] - 0.3, 28.0, -2.2], [2 * t['L0'] + 0.6, 1.4, 1.2], 'l_or')
    eventail(m, 'tete', [0, 28.8, -0.8], 5, -40, 40, 0.6, 2.2, 6.4, ['l_plumer', 'l_plumeo'], tilt=30, bombe=0.3)
    # massue : fut de bois et stele gravee, sertie d'or, pointes d'obsidienne
    x, a = -(ax + 0.2), 'arme'
    m.cube(a, [x - 0.8, 2.4, -0.6], [1.6, 17.0, 1.6], 'l_bois')
    for y in (8.4, 10.4, 12.4):
        m.cube(a, [x - 0.95, y, -0.75], [1.9, 1.1, 1.9], 'l_corde')
    m.cube(a, [x - 2.2, 18.0, -2.4], [4.4, 7.4, 5.2], 'l_pierre')
    m.cube(a, [x - 2.5, 17.2, -2.7], [5.0, 1.4, 5.8], 'l_or')
    m.cube(a, [x - 2.5, 24.4, -2.7], [5.0, 1.4, 5.8], 'l_or')
    for i in range(2):
        for s in (1, -1):
            m.horn(a, [x, 20.0 + i * 3.0, 0.2 + s * 2.4], [0, 0.1, s], 2.8, 1.7, 'l_obsi', parts=2)
            m.horn(a, [x + s * 2.0, 20.0 + i * 3.0, 0.2], [s, 0.1, 0], 2.6, 1.7, 'l_obsi', parts=2)


def kit_pretre(m, d, t):
    """Pretre du Soleil : grand disque d'or a rayons dans le dos, couronne de plumes, baton-soleil, longue robe."""
    k, ax = d['k'], d['ax']
    h, tr, b = 'tete', 'torse', 'bassin'
    ceinture(m, d, 10.6, larg=4.2)
    for s in (1, -1):                                                                        # pans lateraux de la robe
        lame(m, b, P(s, 3.1 * k, 13.8, 0.8), 5.0, 9.0, 0.4, 'l_tissu', rot=(180, 90, s * -9))
    bracelets(m, d)
    collier(m, d, griffes=False)
    epauliere(m, d, 'l_or', ['l_plumer', 'l_plumeo'])
    # disque solaire
    y, z = 23.5, 4.6
    for w, hh in ((12.0, 5.0), (8.8, 8.8), (5.0, 12.0)):
        m.cube(tr, [-w / 2, y - hh / 2, z], [w, hh, 0.7], 'l_orp')
    m.cube(tr, [-4.4, y - 4.4, z - 0.2], [8.8, 8.8, 1.1], 'l_disque')
    for i in range(16):
        a = i * 22.5
        r = math.radians(a)
        if 150 < a < 210:
            continue
        L = 4.2 if i % 2 == 0 else 2.6
        m.cube(tr, [-0.7, y + 5.4, z + 0.05], [1.4, L, 0.5], 'l_orp', pivot=[0, y, z], rotation=[0, 0, a])
        if i % 2 == 0:
            m.cube(tr, [-0.45, y + 5.4 + L, z + 0.05], [0.9, 1.3, 0.5], 'l_orp', pivot=[0, y, z], rotation=[0, 0, a])
    eventail(m, tr, [0, y, z + 0.6], 13, -100, 100, 5.0, 2.4, 9.0, ['l_plumer', 'l_plumeo', 'l_plumer', 'l_plumev'], bombe=0.2)
    m.cube(tr, [-1.0, 14.6, 3.0], [2.0, 6.0, 2.0], 'l_cuir')
    # diademe
    m.cube(h, [-3.0, 27.8, -5.0], [6.0, 1.5, 5.6], 'l_or')
    m.cube(h, [-0.9, 28.0, -5.6], [1.8, 1.8, 0.8], 'l_lueur', pivot=[0, 28.9, -5.2], rotation=[0, 0, 45])
    for s in (1, -1):
        box(m, h, s, 2.9, 25.0, -1.4, 0.6, 2.4, 1.8, 'l_turq')
        plume(m, h, P(s, 3.2, 25.4, -0.6), 1.7, 5.0, 'l_plumeo', rot=(0, s * 60, s * -160))
    # baton couronne d'un petit soleil, coeur allume
    x, a = -(ax + 0.2), 'arme'
    m.cube(a, [x - 0.45, 0.4, -0.25], [0.9, 23.6, 0.9], 'l_bois')
    for yy in (3.0, 13.4, 21.4):
        m.cube(a, [x - 0.7, yy, -0.5], [1.4, 1.2, 1.4], 'l_turq')
    yc = 27.6
    for w, hh in ((6.0, 2.6), (4.6, 4.6), (2.6, 6.0)):
        m.cube(a, [x - w / 2, yc - hh / 2, -0.2], [w, hh, 0.8], 'l_orp')
    m.cube(a, [x - 1.2, yc - 1.2, -0.6], [2.4, 2.4, 1.6], 'l_lueur', pivot=[x, yc, 0.2], rotation=[0, 0, 45])
    for i in range(8):
        m.cube(a, [x - 0.45, yc + 3.0, -0.05], [0.9, 2.2 if i % 2 == 0 else 1.3, 0.5], 'l_orp', pivot=[x, yc, 0.2], rotation=[0, 0, i * 45])
    for i in (-1, 1):
        plume(m, a, [x + i * 0.7, 22.4, 0.4], 1.8, 6.0, 'l_plumer' if i > 0 else 'l_plumeo', rot=(180, 0, i * -16))


def kit_empereur(m, d, t):
    """Empereur-Serpent : immense couronne de plumes de quetzal, masque de turquoise, serpents d'or aux epaules,
    cape de plumes, hache de jade."""
    k, ax = d['k'], d['ax']
    h, tr = 'tete', 'torse'
    ceinture(m, d, 9.0, larg=4.0)
    bracelets(m, d)
    collier(m, d)
    # cuirasse d'or et de turquoise
    m.cube(tr, [-3.5 * k, 17.0, -3.0], [7.0 * k, 4.4, 1.0], 'l_or')
    m.cube(tr, [-2.8 * k, 14.6, -2.4], [5.6 * k, 2.6, 0.9], 'l_turq')
    # epaules : tetes de serpent a plumes en or, gueule ouverte
    for s in (1, -1):
        a = 'bras_' + cote(s)
        pv = P(s, ax, 21.6, 0.4)
        m.mirror_group('serp')
        kw = dict(pivot=pv, rotation=[0, s * -14, s * -10])
        box(m, a, s, ax - 1.6 * k, 20.8, -2.4, 4.0 * k, 3.4, 5.4, 'l_or', **kw)
        box(m, a, s, ax - 1.2 * k, 22.2, -6.2, 3.2 * k, 1.7, 4.0, 'l_orp', **kw)
        box(m, a, s, ax - 1.1 * k, 20.0, -5.2, 3.0 * k, 1.1, 3.2, 'l_orp', **kw)
        box(m, a, s, ax - 0.9 * k, 21.0, -4.6, 2.6 * k, 0.5, 2.6, 'l_gueule', **kw)
        box(m, a, s, ax + 1.75 * k, 23.0, -3.6, 0.5, 1.0, 1.4, 'l_lueur', **kw)
        for i in range(2):
            m.horn(a, P(s, ax - 0.6 + i * 2.2, 22.4, -5.6 + i * 0.4), [0, -1, -0.1], 1.7, 0.7, 'l_dent', parts=2)
        for i in range(4):
            plume(m, a, P(s, ax + 0.4 + i * 0.4, 22.6 - i * 0.5, 2.6), 2.2, 6.4, 'l_plumev' if i % 2 else 'l_plumeb', rot=(60 + i * 8, s * 20, s * (-30 - i * 12)))
        m.mirror_group(None)
    # cape de plumes en quatre rangs
    for r in range(4):
        for i in range(7):
            x = (i - 3) * (1.35 + r * 0.12) * k
            plume(m, tr, [x, 21.6 - r * 3.6, 3.6 + r * 0.45], 2.6, 6.2, ['l_plumev', 'l_plumeb', 'l_plumev', 'l_plumer'][r], rot=(180 - 24, 0, (i - 3) * 4))
    # masque de mosaique et couronne
    L0, bout, lg = t['L0'], t['bout'], t['long']
    m.cube(h, [-L0 - 0.2, 27.9, -5.4], [2 * L0 + 0.4, 1.7, 5.6], 'l_or')
    m.cube(h, [-L0 * 0.62, 27.4, -4.6 - lg * 0.55], [L0 * 1.24, 0.9, lg * 0.55], 'l_turq')
    m.cube(h, [-L0 * 0.7, 29.4, -5.0], [L0 * 1.4, 2.2, 1.4], 'l_turq')
    m.cube(h, [-0.9, 29.4, -5.6], [1.8, 1.8, 0.8], 'l_lueur', pivot=[0, 30.3, -5.2], rotation=[0, 0, 45])
    c = [0, 27.6, -2.2]
    eventail(m, h, c, 15, -84, 84, 3.0, 2.8, 15.0, ['l_plumev', 'l_plumev', 'l_plumeb'], tilt=10, bombe=0.32)
    eventail(m, h, [0, 27.6, -2.7], 13, -80, 80, 3.0, 2.2, 7.4, ['l_plumer', 'l_plumeo'], tilt=8, bombe=0.2)
    eventail(m, h, [0, 27.6, -3.1], 11, -76, 76, 2.8, 1.8, 3.4, ['l_plumec', 'l_plumeb'], tilt=6)
    # anneaux d'or sur la queue
    for n, w in (('queue1', 4.2), ('queue2', 3.4), ('queue3', 2.5)):
        p = m.by_name[n].pivot
        w = (w + 0.3) * k
        m.cube(n, [-w / 2, p[1] - w / 2, p[2] + 0.6], [w, w, 1.7], 'l_or')
    # hache de ceremonie : grande lame de jade, serpent d'or
    x, a = -(ax + 0.2), 'arme'
    m.cube(a, [x - 0.6, 2.0, -0.4], [1.2, 23.0, 1.2], 'l_obsi')
    for yy in (1.4, 7.4, 12.6, 24.6):
        m.cube(a, [x - 0.9, yy, -0.7], [1.8, 1.5, 1.8], 'l_orp')
    m.cube(a, [x - 0.4, 17.0, -5.6], [0.8, 6.6, 5.4], 'l_jade')
    m.cube(a, [x - 0.35, 15.8, -7.4], [0.7, 9.0, 2.2], 'l_jade')
    m.cube(a, [x - 0.75, 18.6, -3.4], [1.5, 3.4, 3.2], 'l_or')
    m.horn(a, [x, 20.4, 0.8], [0, 0.15, 1], 4.4, 1.7, 'l_obsi', bend=(0, -0.25, 0), parts=3)
    m.cube(a, [x - 0.9, 26.0, -0.7], [1.8, 1.8, 1.8], 'l_lueur', pivot=[x, 26.9, 0.2], rotation=[45, 45, 0])
    for i in range(3):
        plume(m, a, [x, 16.6, 0.4 + i * 0.2], 2.0, 6.0, ['l_plumev', 'l_plumeb', 'l_plumer'][i], rot=(168, (i - 1) * 50, 0))


KITS = dict(eclaireur=kit_eclaireur, jaguar=kit_jaguar, aigle=kit_aigle, gardien=kit_gardien, pretre=kit_pretre, empereur=kit_empereur)


def echelle(m, e):
    for bn in m.bones:
        bn.pivot = [x * e for x in bn.pivot]
        for c in bn.cubes:
            c.origin = [x * e for x in c.origin]
            c.size = [x * e for x in c.size]
            if c.pivot:
                c.pivot = [x * e for x in c.pivot]


def poser_au_sol(m, os_=None):
    """Descend ou remonte tout le modele pour que ses pieds touchent y = 0."""
    for b in m.bones:
        for c in b.cubes:
            c.uv = {f: ((0, 0), (1, 1)) for f in FACES}
    ids = None if os_ is None else {id(c) for n in os_ for c in m.by_name[n].cubes}
    bas = min(p[1] for v, _, c in world_quads(m) for p in v if ids is None or id(c) in ids)
    for b in m.bones:
        b.pivot[1] -= bas
        for c in b.cubes:
            c.uv = {}
            c.origin[1] -= bas
            if c.pivot:
                c.pivot = [c.pivot[0], c.pivot[1] - bas, c.pivot[2]]
    m.by_name['root'].pivot = [0, 0, 0]


def biseau(m, frac=0.16, maxi=0.8):
    durs = {c.mat for b in m.bones for c in b.cubes} - set(CHAIR)
    return chanfrein(m, seuil=2.0, frac=frac, maxi=maxi, sauf=durs)


def build(rang):
    r = RANGS[rang]
    m = Model('lezard_' + rang)
    d = corps(m, r['k'], r['voute'])
    t = tete(m, r['tete'], r['k'], r['voute'])
    KITS[rang](m, d, t)
    echelle(m, r['ech'])
    poser_au_sol(m, ['pied_l', 'pied_r'])
    return biseau(m)
