"""Les elfes de la Sylve : grands, minces, oreilles longues et pointues, maitres de l'arc et de la magie de la plante.

Meme squelette que les fennecs, les rats et les cours felines (memes noms d'os : bassin, torse, cou, tete,
oreille_l/r, bras/avbras/main, cuisse/tibia/pied, arme, arme_g), sans queue : ils partagent leurs animations.
Les bras ont le meme repos que les felins (bras 14, avant-bras 34) pour que le tir a l'arc tombe juste.

Cinq rangs :
- Sentinelle des Sylves : archere, capuche et cape de feuilles, arc de bois vivant ;
- Gardien des Ronces : armure d'ecorce, grand ecu d'ecorce, lame-feuille ;
- Semeuse : druidesse, robe longue, couronne de fleurs, baton spirale a fleur de lumiere, sac de graines ;
- Chevalier-Cerf : armure d'argent a filets d'or, heaume a grands bois de cerf, lance-feuille a fanion ;
- la Dame de la Sylve : tres grande, couronne de bois fleuris, manteau de feuilles a traine, baton-arbre.

Unites : pixels (16 = un bloc). Sol a y = 0, avant vers -Z, cote +1 = os '_l'.
"""
import math
import chemins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame

#   nom, echelle, largeur, feminin, nom affiche
RANGS = {
    'sentinelle': (1.0, 0.94, True, 'Sentinelle des Sylves (archere)'),
    'gardien': (1.06, 1.12, False, 'Gardien des Ronces'),
    'semeuse': (1.0, 0.92, True, 'Semeuse (druidesse)'),
    'chevalier': (1.06, 1.06, False, 'Chevalier-Cerf'),
    'dame': (1.16, 0.94, True, 'La Dame de la Sylve'),
}
CLASSES = list(RANGS)
ARC_REDRESSE = 48


def cote(s):
    return 'l' if s > 0 else 'r'


# ====================================================================== corps
def corps(m, k, fem):
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 15, 0])
    b = 'bassin'
    m.cube(b, [-2.6 * k, 13.4, -1.5], [5.2 * k, 2.8, 3.0], 'e_cloth2')

    # ------------------------------------------------------------------ jambes longues et fines, bottes souples
    hx = 1.35 * k
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, hx, 14.6, 0))
        m.bone(t, c, P(s, hx, 8.4, 0))
        m.bone(p, t, P(s, hx, 1.2, -0.2))
        m.mirror_group('jambe')
        box(m, c, s, hx - 1.2, 8.2, -1.25, 2.4, 6.8, 2.5, 'e_cloth2')
        box(m, t, s, hx - 1.1, 1.2, -1.15, 2.2, 7.4, 2.3, 'f_leather')
        box(m, t, s, hx - 1.25, 7.0, -1.3, 2.5, 1.2, 2.6, 'f_leather')          # revers de la botte
        box(m, p, s, hx - 1.1, 0, -3.0, 2.2, 1.4, 4.0, 'f_leather')
        m.horn(p, P(s, hx, 0.5, -2.9), [0, 0.25, -1], 1.4, 1.2, 'f_leather', parts=2)   # pointe de botte
        m.mirror_group(None)

    # ------------------------------------------------------------------ torse elance
    m.bone('torse', b, [0, 16, 0])
    t = 'torse'
    m.cube(t, [-2.2 * k, 15.8, -1.35], [4.4 * k, 3.6, 2.7], 'e_cloth')
    m.cube(t, [-2.9 * k, 19.2, -1.6], [5.8 * k, 4.4, 3.2], 'e_cloth')
    m.cube(t, [-3.1 * k, 23.0, -1.5], [6.2 * k, 1.4, 3.0], 'e_cloth')
    if fem:
        m.cube(t, [-2.2 * k, 20.2, -2.1], [4.4 * k, 2.2, 0.6], 'e_cloth')
    m.cube(t, [-2.3 * k, 17.6, -1.55], [4.6 * k, 0.7, 3.1], 'f_leather')       # ceinture
    m.cube(t, [-0.5, 17.4, -1.8], [1.0, 1.1, 0.4], 'c_trim')                   # boucle

    # ------------------------------------------------------------------ cou et tete
    m.bone('cou', t, [0, 24.4, -0.1])
    m.cube('cou', [-0.9, 24.0, -1.0], [1.8, 2.4, 1.8], 'e_skin')
    m.bone('tete', 'cou', [0, 26.0, -0.2])
    h = 'tete'
    m.cube(h, [-2.4, 26.6, -2.5], [4.8, 4.8, 4.6], 'e_skin')
    m.cube(h, [-1.7, 25.6, -2.4], [3.4, 1.2, 3.4], 'e_skin')                  # menton fin
    m.cube(h, [-0.35, 27.4, -2.95], [0.7, 1.5, 0.5], 'e_skin')                # nez droit
    for s in (1, -1):
        m.mirror_group('oeil')
        # yeux en amande, un peu brides vers les tempes
        box(m, h, s, 0.45, 28.45, -2.6, 1.4, 0.7, 0.2, 'e_eye', pivot=P(s, 1.1, 28.8, -2.6), rotation=[0, 0, s * 10])
        box(m, h, s, 0.4, 29.45, -2.62, 1.6, 0.3, 0.2, 'e_brow', pivot=P(s, 1.2, 29.6, -2.6), rotation=[0, 0, s * 4])
        box(m, h, s, 1.7, 26.8, -2.55, 0.7, 1.4, 0.2, 'e_skin')                 # pommettes
        m.mirror_group(None)
    m.bone('machoire', h, [0, 26.6, -1.6])
    m.cube('machoire', [-0.55, 26.75, -2.6], [1.1, 0.28, 0.2], 'e_lip')

    # longues oreilles pointues, vers l'arriere et le haut
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        px, py, pz = P(s, 2.3, 28.6, -0.4)
        m.bone(o, h, [px, py, pz])
        m.mirror_group('oreille')
        m.cube(o, [px - 0.3 if s > 0 else px - 0.3, py - 1.4, pz - 0.6], [0.6, 2.4, 1.6], 'e_skin')
        # oreille plate en trois troncons de plus en plus etroits, couchee vers l'arriere et le haut
        st, dr = [px + s * 0.1, py - 0.2, pz], [s * 0.42, 0.62, 0.72]
        for L, hh in ((1.8, 2.0), (1.6, 1.3), (1.5, 0.7)):
            _, st = m.segment(o, st, dr, L, 0.4, hh, 'e_skin')
            st = [st[i] - dr[i] * 0.25 for i in range(3)]
            dr = [dr[0], dr[1] + 0.12, dr[2]]
        m.mirror_group(None)

    # ------------------------------------------------------------------ cheveux (sur la tete : ils suivent le regard)
    long_ = 9.0 if fem else 6.0
    m.cube(h, [-2.6, 30.4, -2.7], [5.2, 1.4, 5.0], 'e_hair')
    m.cube(h, [-2.65, 26.0, 0.2], [5.3, 5.0, 2.2], 'e_hair')
    m.cube(h, [-2.4, 31.2 - long_ - 4.0, 1.2], [4.8, long_, 1.2], 'e_hair')
    for s in (1, -1):
        box(m, h, s, 2.2, 27.4, -2.6, 0.5, 3.6, 2.6, 'e_hair')                  # meches devant les oreilles
    m.cube(h, [-2.5, 30.0, -2.75], [3.2, 0.8, 0.4], 'e_hair')                  # frange de cote

    # ------------------------------------------------------------------ bras fins
    ax = 3.0 * k + 0.2
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, ax, 23.4, 0), [14, 0, s * -8])
        m.bone(f, a, P(s, ax + 0.3, 19.0, 0), [34, 0, s * 4])
        m.bone(mn, f, P(s, ax + 0.3, 14.6, 0))
        m.mirror_group('bras')
        box(m, a, s, ax - 0.75, 18.8, -0.9, 1.8, 5.0, 1.8, 'e_cloth')
        box(m, f, s, ax - 0.5, 14.6, -0.8, 1.6, 4.6, 1.6, 'e_cloth')
        box(m, mn, s, ax - 0.45, 12.8, -0.75, 1.5, 2.0, 1.5, 'e_skin')
        m.mirror_group(None)
    m.bone('arme', 'main_r', [-(ax + 0.3), 13.6, 0])
    m.bone('arme_g', 'main_l', [ax + 0.3, 13.6, 0])
    return dict(k=k, ax=ax, hx=hx)


# ====================================================================== pieces communes
def cape_feuilles(m, larg, long_, z=1.7, ecarte=8):
    """Cape de feuilles : un pan d'etoffe double de rangs de feuilles qui se chevauchent."""
    t = 'torse'
    m.cube(t, [-larg / 2, 23.8 - long_, z], [larg, long_, 0.4], 'e_cloth2', pivot=[0, 23.8, z], rotation=[ecarte, 0, 0])
    n = max(3, int(larg / 1.6))
    for r in range(int(long_ / 3.2)):
        y = 23.6 - r * 3.2
        for i in range(n):
            x = (-1 + 2 * i / (n - 1)) * (larg / 2 - 0.8) + (0.6 if r % 2 else 0)
            lame(m, t, [x, y, z + 0.45 + r * 0.45 * math.sin(math.radians(ecarte))], 1.8, 3.6, 0.3, 'e_leaf', rot=(180 - ecarte, 0, -x * 3))


def epauliere_feuilles(m, s, ax, n=3, taille=1.0, mat='e_leaf'):
    a = 'bras_' + cote(s)
    for i in range(n):
        lame(m, a, P(s, ax + 0.2 + i * 0.25, 23.8 - i * 0.6, -0.9 + i * 0.9), 2.2 * taille, 3.6 * taille, 0.3, mat,
             rot=(180 + (i - 1) * 12, 0, s * -(28 + i * 6)))


def jupe(m, haut, bas, larg, mat, z0=-1.7, z1=1.7, ep=0.35, cotes=True, devant=True):
    b = 'bassin'
    H = haut - bas
    if devant:
        m.cube(b, [-larg / 2, bas, z0 - ep], [larg, H, ep], mat)
    m.cube(b, [-larg / 2 - 0.1, bas, z1], [larg + 0.2, H, ep], mat)
    if cotes:
        for s in (1, -1):
            box(m, b, s, larg / 2, bas + 0.4, z0, ep, H - 0.4, z1 - z0, mat)


def robe(m, haut, larg, mat='e_cloth', z0=-1.8, z1=1.8):
    """Robe longue evasee en trois etages."""
    jupe(m, haut, 8.0, larg, mat, z0=z0, z1=z1)
    jupe(m, 8.4, 3.8, larg + 0.8, mat, z0=z0 - 0.4, z1=z1 + 0.4)
    jupe(m, 4.2, 0.0, larg + 1.7, mat, z0=z0 - 0.8, z1=z1 + 0.8)


def manches_longues(m, ax, mat='e_cloth'):
    for s in (1, -1):
        box(m, 'avbras_' + cote(s), s, ax - 0.9, 12.6, -1.2, 2.4, 3.4, 2.4, mat)


def diademe(m, gemme=True):
    h = 'tete'
    m.cube(h, [-2.6, 30.0, -2.8], [5.2, 0.5, 4.0], 'c_trim')
    if gemme:
        m.cube(h, [-0.4, 29.8, -3.0], [0.8, 0.9, 0.3], 'c_gem')


# ====================================================================== les rangs
def kit_sentinelle(m, d):
    """Sentinelle des Sylves : capuche et cape de feuilles, tunique courte, brassard, arc de bois vivant, carquois."""
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    # tunique courte fendue
    m.cube(b, [-1.5, 9.4, -2.0], [3.0, 4.6, 0.35], 'e_cloth')
    m.cube(b, [-1.7, 9.0, 1.6], [3.4, 5.0, 0.35], 'e_cloth')
    # capuche de feuilles rejetee en arriere, petit camail
    m.cube(h, [-2.9, 29.6, -2.0], [5.8, 2.2, 5.0], 'e_cloth2')
    m.cube(h, [-2.9, 25.6, 1.6], [5.8, 4.4, 1.2], 'e_cloth2')
    m.segment(h, [0, 30.6, 2.4], [0, -0.3, 1], 3.0, 3.0, 1.4, 'e_cloth2')
    for i in range(5):
        x = -2.4 + i * 1.2
        lame(m, h, [x, 31.2, -1.6 + abs(x) * 0.3], 1.4, 2.6, 0.3, 'e_leaf', rot=(-78, 0, -x * 6))
    m.cube(t, [-3.4 * k, 22.0, -1.9], [6.8 * k, 2.2, 3.8], 'e_leaf')          # camail de feuilles
    cape_feuilles(m, 5.8 * k, 12.0)
    for s in (1, -1):
        epauliere_feuilles(m, s, ax, n=2, taille=0.9)
        box(m, 'avbras_' + cote(s), s, ax - 0.65, 14.8, -0.95, 1.9, 2.8, 1.9, 'f_leather')       # brassards
    # carquois dans le dos, plumes-feuilles
    m.cube(t, [0.4, 15.6, 1.9], [1.8, 7.4, 1.8], 'f_leather', pivot=[1.3, 19, 2.8], rotation=[0, 0, -22])
    for kk in range(4):
        m.segment(t, [0.9 + kk * 0.45, 23.0, 2.6], [-0.4, 1, 0.05], 2.6, 0.9, 0.15, 'e_leaf2')
    # arc long de bois vivant : deux branches qui se courbent, feuilles aux extremites, fleur de lumiere a la poignee
    g = 'arme_g'
    x0 = ax + 0.3
    m.cube(g, [x0 - 0.5, 12.6, -0.5], [1.0, 2.2, 1.0], 'f_leather')
    m.cube(g, [x0 - 0.45, 14.6, -0.7], [0.9, 0.9, 0.5], 'e_bloom')
    hb = m.horn(g, [x0, 14.8, -0.2], [0, 1, -0.45], 10.0, 0.9, 'e_vwood', bend=(0, 0, 0.24), parts=5)
    bb = m.horn(g, [x0, 12.6, -0.2], [0, -1, -0.45], 10.0, 0.9, 'e_vwood', bend=(0, 0, 0.24), parts=5)
    for (px, py, pz), sg in ((hb, 1), (bb, -1)):
        lame(m, g, [px, py, pz], 1.0, 2.0, 0.25, 'e_leaf', rot=(sg * 40, 0, 30))
        lame(m, g, [px, py, pz], 1.0, 1.8, 0.25, 'e_leaf2', rot=(sg * 60, 0, -30))
    m.segment(g, [x0, hb[1], hb[2]], [0, -1, 0], hb[1] - bb[1], 0.12, 0.12, 'f_rope')
    m.by_name[g].rotation[0] -= ARC_REDRESSE


def kit_gardien(m, d):
    """Gardien des Ronces : armure d'ecorce, epaulieres d'ou poussent des feuilles, heaume d'ecorce a crete de feuilles,
    grand ecu d'ecorce a fleur de lumiere, lame-feuille d'argent."""
    k, ax, hx = d['k'], d['ax'], d['hx']
    t, b, h = 'torse', 'bassin', 'tete'
    # cuirasse d'ecorce en plaques
    m.cube(t, [-3.1 * k, 19.0, -1.95], [6.2 * k, 4.6, 0.6], 'e_bark')
    m.cube(t, [-2.5 * k, 16.0, -1.8], [5.0 * k, 3.0, 0.5], 'e_bark')
    m.cube(t, [-3.1 * k, 16.4, 1.55], [6.2 * k, 7.0, 0.5], 'e_bark')
    m.cube(t, [-0.6, 21.0, -2.2], [1.2, 1.2, 0.3], 'e_bloom')                  # seve lumineuse au coeur
    jupe(m, 14.6, 8.6, 5.6 * k, 'e_bark', cotes=True)
    for s in (1, -1):
        # epaulieres d'ecorce en deux etages, feuilles qui en sortent
        a = 'bras_' + cote(s)
        for i in range(2):
            box(m, a, s, ax - 1.3 - i * 0.1, 22.0 - i * 1.4, -1.6 - i * 0.15, 3.0 + 0.3 * i, 1.8, 3.2 + 0.3 * i, 'e_bark',
                pivot=P(s, ax, 23.0, 0), rotation=[0, 0, s * -(18 + i * 10)])
        epauliere_feuilles(m, s, ax + 0.6, n=3, taille=1.0)
        box(m, 'avbras_' + cote(s), s, ax - 0.7, 14.6, -1.0, 2.0, 3.6, 2.0, 'e_bark')
        box(m, 'tibia_' + cote(s), s, hx - 1.3, 2.4, -1.4, 2.6, 4.6, 0.5, 'e_bark')
        # ronces enroulees sur les cuisses
        m.segment('cuisse_' + cote(s), P(s, hx + 1.2, 13.0, -1.0), [s * -0.2, -1, -0.15], 4.0, 0.4, 0.4, 'e_moss')
    # heaume d'ecorce ouvert, couvre-joues, crete de feuilles qui retombe derriere
    m.cube(h, [-2.8, 29.8, -2.9], [5.6, 2.2, 5.4], 'e_bark')
    for s in (1, -1):
        box(m, h, s, 2.3, 26.2, -2.7, 0.6, 3.8, 3.4, 'e_bark')
    m.cube(h, [-0.35, 28.0, -3.1], [0.7, 2.4, 0.4], 'e_bark')                 # nasal
    for i in range(6):
        lame(m, h, [0, 32.0 - i * 0.2, -2.4 + i * 1.1], 0.4, 2.6 + (3 - abs(i - 2)) * 0.5, 1.6, 'e_leaf', rot=(-20 - i * 18, 0, 0))
    # cape courte de feuilles
    cape_feuilles(m, 6.0 * k, 9.6)
    # grand ecu d'ecorce en amande (bras gauche)
    g = 'arme_g'
    x1 = ax + 1.4
    m.cube(g, [x1, 7.6, -3.0], [0.6, 11.0, 6.0], 'e_bark')
    m.cube(g, [x1, 9.0, -3.7], [0.6, 8.2, 7.4], 'e_bark')
    m.cube(g, [x1, 5.8, -1.8], [0.6, 2.0, 3.6], 'e_bark')
    m.cube(g, [x1 + 0.4, 11.6, -1.0], [0.4, 2.0, 2.0], 'e_bloom')
    for i in range(6):
        a_ = i * 60
        lame(m, g, [x1 + 0.55, 12.6, 0.0], 0.3, 2.6, 1.3, 'e_leaf2', rot=(a_, 0, 0))
    m.by_name[g].rotation[0] -= 30
    # lame-feuille : large au milieu, pointue, nervure doree
    a = 'arme'
    x0 = -(ax + 0.3)
    m.cube(a, [x0 - 0.4, 12.0, -0.4], [0.8, 2.6, 0.8], 'f_leather')
    m.cube(a, [x0 - 0.5, 11.4, -0.5], [1.0, 0.7, 1.0], 'c_trim')
    m.cube(a, [x0 - 0.5, 14.6, -1.6], [1.0, 0.6, 3.2], 'e_vwood')
    for y, L in ((15.2, 1.4), (16.4, 2.2), (17.8, 2.6), (19.4, 2.4), (21.0, 1.8), (22.4, 1.0)):
        m.cube(a, [x0 - 0.15, y, -L / 2], [0.3, 1.6, L], 'c_metal')
    m.cube(a, [x0 - 0.2, 15.0, -0.15], [0.4, 8.0, 0.3], 'c_trim')
    m.horn(a, [x0, 23.4, 0], [0, 1, 0], 1.6, 0.6, 'c_metal', parts=2)


def kit_semeuse(m, d):
    """Semeuse : druidesse de la magie de la plante. Robe longue a rinceaux, mantelet de mousse, couronne de fleurs,
    baton qui s'enroule en spirale autour d'une fleur de lumiere, sac de graines a la ceinture."""
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    robe(m, 15.0, 5.2 * k, mat='e_cloth')
    m.cube(t, [-3.4 * k, 21.4, -1.9], [6.8 * k, 2.6, 3.8], 'e_moss')          # mantelet de mousse
    m.cube(t, [-1.2, 17.0, -1.95], [2.4, 4.4, 0.3], 'e_cloth2')               # etole
    manches_longues(m, ax)
    for s in (1, -1):
        lame(m, 'bras_' + cote(s), P(s, ax + 0.6, 23.4, 0), 2.4, 3.0, 0.3, 'e_moss', rot=(180, 0, s * -30))
    # sac de graines (lien avec l'agriculture), petites gourdes
    m.cube(b, [2.0 * k, 9.6, -1.4], [1.6, 2.6, 2.4], 'f_leather')
    m.cube(b, [2.0 * k, 12.0, -1.2], [1.6, 0.6, 2.0], 'e_leaf2')
    m.cube(b, [-3.6 * k, 10.6, -0.6], [1.2, 1.8, 1.2], 'e_vwood')
    # couronne de fleurs et feuilles, petites fleurs de lumiere
    for i in range(9):
        a_ = -100 + i * 25
        x = math.sin(math.radians(a_)) * 2.75
        z = -math.cos(math.radians(a_)) * 2.6 + 0.0
        m.cube(h, [x - 0.6, 30.2, z - 0.6], [1.2, 1.0, 1.2], 'e_flower' if i % 2 else 'e_leaf')
        if i in (2, 4, 6):
            m.cube(h, [x - 0.35, 31.1, z - 0.35], [0.7, 0.7, 0.7], 'e_bloom')
    # cheveux tres longs tresses, une fleur dans la tresse
    m.cube(h, [-0.7, 13.6, 2.4], [1.4, 6.0, 1.2], 'e_hair')
    m.cube(h, [-0.6, 17.6, 3.4], [1.2, 1.2, 0.5], 'e_flower')
    # baton spirale (main droite)
    a = 'arme'
    x0 = -(ax + 0.3)
    m.segment(a, [x0, 0.0, 0.0], [0, 1, 0], 24.0, 0.8, 0.8, 'e_vwood')
    for i in range(5):
        y = 3.0 + i * 4.0
        m.segment(a, [x0 - 0.5, y, -0.5], [0.4, 1, 0.4], 3.0, 0.4, 0.4, 'e_moss')
    # spirale : petits troncons en cercle qui montent
    for i in range(10):
        an = i * 40
        r = 1.6
        px = x0 + math.cos(math.radians(an)) * r
        pz = math.sin(math.radians(an)) * r
        m.segment(a, [px, 24.0 + i * 0.35, pz], [-math.sin(math.radians(an)), 0.2, math.cos(math.radians(an))], 1.4, 0.6, 0.6, 'e_vwood')
    m.cube(a, [x0 - 0.8, 25.0, -0.8], [1.6, 1.6, 1.6], 'e_bloom', pivot=[x0, 25.8, 0], rotation=[45, 0, 45])
    for i in range(4):
        lame(m, a, [x0, 27.4, 0], 1.2, 2.6, 0.25, 'e_leaf', rot=(30, i * 90, 0))


def kit_chevalier(m, d):
    """Chevalier-Cerf : armure d'argent a filets d'or et feuilles ciselees, heaume aux grands bois de cerf,
    longue cape de feuilles, lance-feuille a fanion."""
    k, ax, hx = d['k'], d['ax'], d['hx']
    t, b, h = 'torse', 'bassin', 'tete'
    m.cube(t, [-3.1 * k, 18.6, -2.0], [6.2 * k, 5.0, 0.6], 'c_metal')
    m.cube(t, [-2.5 * k, 15.9, -1.85], [5.0 * k, 2.8, 0.5], 'c_metal')
    m.cube(t, [-3.1 * k, 16.0, 1.55], [6.2 * k, 7.6, 0.5], 'c_metal')
    m.cube(t, [-2.2 * k, 23.0, -1.8], [4.4 * k, 1.6, 3.6], 'c_metal')         # gorgerin
    for s in (1, -1):
        lame(m, t, P(s, 1.4, 19.2, -2.4), 1.4, 3.6, 0.2, 'e_leaf2', rot=(0, 0, s * -20))   # feuilles ciselees sur le plastron
    jupe(m, 14.6, 8.0, 5.6 * k, 'e_cloth2', cotes=False)
    jupe(m, 14.8, 11.6, 5.8 * k, 'c_metal', cotes=True)
    for s in (1, -1):
        a = 'bras_' + cote(s)
        for i in range(3):
            box(m, a, s, ax - 1.25, 22.2 - i * 1.2, -1.6 - i * 0.1, 2.9 + 0.2 * i, 1.6, 3.2 + 0.2 * i, 'c_metal',
                pivot=P(s, ax, 23.0, 0), rotation=[0, 0, s * -(14 + i * 8)])
        lame(m, a, P(s, ax + 1.0, 23.6, 0), 1.6, 3.0, 0.25, 'e_leaf', rot=(180, 0, s * -50))
        box(m, 'avbras_' + cote(s), s, ax - 0.65, 14.6, -0.95, 1.9, 3.8, 1.9, 'c_metal')
        box(m, 'tibia_' + cote(s), s, hx - 1.25, 2.2, -1.35, 2.5, 5.0, 2.6, 'c_metal')
        box(m, 'cuisse_' + cote(s), s, hx - 1.3, 9.0, -1.45, 2.6, 2.4, 0.4, 'c_metal')
    # heaume : casque ferme a visiere en feuille, bois de cerf ramifies
    m.cube(h, [-2.75, 26.2, -2.9], [5.5, 5.6, 5.3], 'c_metal')
    m.cube(h, [-2.0, 28.2, -3.0], [4.0, 0.5, 0.3], 'f_iron')                  # fente de visiere
    m.cube(h, [-0.25, 26.4, -3.1], [0.5, 4.6, 0.3], 'c_trim')
    for s in (1, -1):
        base = P(s, 2.2, 31.2, -0.6)
        m.horn(h, base, [s * 0.7, 1, 0.4], 9.0, 1.0, 'e_antler', bend=(s * -0.08, 0, 0.05), parts=5)
        for j, (yy, L) in enumerate(((2.8, 3.4), (5.0, 3.0), (7.0, 2.4))):
            st = [base[0] + s * 0.7 * yy / 1.3, base[1] + yy, base[2] + 0.4 * yy / 1.3]
            m.horn(h, st, [s * 0.1, 0.8, -1.0 + j * 0.4], L, 0.6, 'e_antler', parts=2)
    m.cube(h, [-0.35, 31.6, -1.2], [0.7, 0.7, 0.7], 'c_gem')
    cape_feuilles(m, 7.0 * k, 17.0, ecarte=10)
    # lance-feuille a fanion (main droite)
    a = 'arme'
    x0 = -(ax + 0.3)
    m.segment(a, [x0, -4.0, 0.0], [0, 1, 0], 34.0, 0.7, 0.7, 'e_vwood')
    m.cube(a, [x0 - 0.5, 29.6, -0.5], [1.0, 0.8, 1.0], 'c_trim')
    for y, L in ((30.4, 1.6), (31.8, 2.4), (33.4, 2.2), (35.0, 1.4)):
        m.cube(a, [x0 - 0.15, y, -L / 2], [0.3, 1.6, L], 'c_metal')
    m.horn(a, [x0, 36.4, 0], [0, 1, 0], 1.4, 0.5, 'c_metal', parts=1)
    m.cube(a, [x0 - 0.1, 25.0, 0.4], [0.2, 4.0, 5.0], 'e_cloth2')
    m.cube(a, [x0 - 0.12, 25.6, 5.4], [0.24, 2.8, 1.6], 'e_cloth2')


def kit_dame(m, d):
    """La Dame de la Sylve : robe a traine, manteau de feuilles jusqu'au sol, couronne de bois de cerf fleuris,
    cheveux jusqu'aux genoux, baton-arbre couronne d'un petit feuillage et de fruits de lumiere."""
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    robe(m, 15.0, 5.4 * k, mat='e_cloth')
    m.cube(b, [-2.8 * k, 0.0, 2.6], [5.6 * k, 2.4, 8.0], 'e_cloth', pivot=[0, 2.4, 2.6], rotation=[-80, 0, 0])   # traine
    m.cube(t, [-2.0 * k, 19.6, -2.0], [4.0 * k, 3.0, 0.4], 'c_trim')          # pectoral d'or
    m.cube(t, [-0.5, 20.4, -2.3], [1.0, 1.0, 0.4], 'c_gem')
    manches_longues(m, ax)
    # manteau de feuilles jusqu'au sol, col haut en eventail de feuilles
    cape_feuilles(m, 7.4 * k, 23.0, ecarte=7)
    for i in range(9):
        a_ = -80 + i * 20
        lame(m, t, [math.sin(math.radians(a_)) * 2.8, 23.6, 1.2], 1.6, 4.0, 0.3, 'e_leaf' if i % 2 else 'e_leaf2', rot=(-14, 0, a_ * 0.9))
    for s in (1, -1):
        epauliere_feuilles(m, s, ax, n=3, taille=1.1, mat='e_leaf2')
    # cheveux tres longs
    m.cube(h, [-2.4, 13.0, 1.4], [4.8, 6.0, 1.0], 'e_hair')
    # couronne : cercle d'or, bois de cerf ramifies portant des fleurs, fleurs de lumiere
    m.cube(h, [-2.7, 30.4, -2.8], [5.4, 0.7, 5.2], 'c_trim')
    m.cube(h, [-0.4, 30.2, -3.0], [0.8, 1.0, 0.3], 'c_gem')
    for s in (1, -1):
        base = P(s, 1.8, 31.0, -1.0)
        m.horn(h, base, [s * 0.55, 1, 0.25], 8.0, 0.8, 'e_antler', bend=(s * 0.05, 0, 0.04), parts=4)
        for j, (yy, L) in enumerate(((2.2, 2.6), (4.2, 2.8), (6.2, 2.0))):
            st = [base[0] + s * 0.55 * yy, base[1] + yy, base[2] + 0.25 * yy]
            m.horn(h, st, [s * 0.4, 0.8, -0.6 + j * 0.5], L, 0.5, 'e_antler', parts=2)
            m.cube(h, [st[0] + s * 0.6 - 0.5, st[1] + 1.4, st[2] - 1.1 + j * 0.4], [1.0, 1.0, 1.0], 'e_flower')
        m.cube(h, [base[0] + s * 4.4 - 0.4, base[1] + 7.6, base[2] + 1.6], [0.8, 0.8, 0.8], 'e_bloom')
    # baton-arbre (main droite) : tronc tors, petit feuillage rond, fruits de lumiere
    a = 'arme'
    x0 = -(ax + 0.3)
    m.segment(a, [x0, 0.0, 0.0], [0, 1, 0], 26.0, 1.0, 1.0, 'e_vwood')
    for i in range(3):
        m.segment(a, [x0, 22.0 + i * 1.6, 0.0], [(-1) ** i * 0.6, 1, 0.4 * (i - 1)], 3.0, 0.5, 0.5, 'e_vwood')
    for (dx, dy, dz, r) in ((0, 29.0, 0, 1.5), (-1.4, 27.8, 0.4, 1.0), (1.3, 28.0, -0.6, 1.0), (0.2, 27.6, 1.4, 1.0), (0, 27.4, -1.4, 0.9)):
        m.cube(a, [x0 + dx - r, dy - r * 0.8, dz - r], [2 * r, 1.6 * r, 2 * r], 'e_leaf2' if r < 1.2 else 'e_leaf')
    for (dx, dy, dz) in ((-1.6, 26.8, -1.0), (1.6, 27.0, 0.8), (0.4, 26.6, 1.8), (-0.4, 30.6, -0.6)):
        m.cube(a, [x0 + dx - 0.4, dy - 0.4, dz - 0.4], [0.8, 0.8, 0.8], 'e_bloom')


KITS = {'sentinelle': kit_sentinelle, 'gardien': kit_gardien, 'semeuse': kit_semeuse, 'chevalier': kit_chevalier, 'dame': kit_dame}

# rangs dont l'arme est tenue lame en avant au repos (degres, < 0 = vers l'avant)
ARME_REPOS = {'gardien': -98, 'semeuse': -ARC_REDRESSE, 'chevalier': -ARC_REDRESSE, 'dame': -ARC_REDRESSE}

VIVES = ('f_eye', 'e_eye', 'e_brow', 'e_lip', 'c_gem', 'e_bloom', 'e_leaf', 'e_leaf2', 'e_flower', 'e_skin')


def agrandir(m, e):
    for b in m.bones:
        b.pivot = [x * e for x in b.pivot]
        for c in b.cubes:
            c.origin = [x * e for x in c.origin]
            c.size = [x * e for x in c.size]
            if c.pivot:
                c.pivot = [x * e for x in c.pivot]
    return m


def build(rang):
    ech, larg, fem, _ = RANGS[rang]
    m = Model('elfe_' + rang)
    d = corps(m, larg, fem)
    KITS[rang](m, d)
    if rang in ARME_REPOS:
        m.by_name['arme'].rotation = [ARME_REPOS[rang], 0, 0]
    agrandir(m, ech)
    return chanfrein(m, sauf=VIVES)
