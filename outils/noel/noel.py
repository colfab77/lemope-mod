"""Le clan de Noel, version sombre et epique : Pere Noel, Mere Noel, Pere Fouettard, lutins, traineau, cadeaux.

Memes os que les elfes et Aetheria (bassin, torse, cou, tete, machoire, bras/avbras/main, cuisse/tibia/pied, arme, arme_g).
Unites : pixels (16 = un bloc). Sol a y = 0, avant vers -Z, cote +1 = os '_l'.
"""
import math
import chemins_noel  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame
from formes_noel import anneau, fourrure, ramure, etoile, cadeau
import matieres_noel as MN

ARME_REPOS = -98


def cote(s):
    return 'l' if s > 0 else 'r'


def echelle(m, k):
    for b in m.bones:
        b.pivot = [x * k for x in b.pivot]
        for c in b.cubes:
            c.origin, c.size = [x * k for x in c.origin], [x * k for x in c.size]
            if c.pivot:
                c.pivot = [x * k for x in c.pivot]
    return m


def squelette(m, hx, ax, y_ep=23.4, arme_x=0.3):
    """Os humains a leurs places de repos (bras un peu ouverts, coudes plies)."""
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 15, 0])
    for s in (1, -1):
        c = cote(s)
        m.bone('cuisse_' + c, 'bassin', P(s, hx, 14.6, 0))
        m.bone('tibia_' + c, 'cuisse_' + c, P(s, hx, 8.4, 0))
        m.bone('pied_' + c, 'tibia_' + c, P(s, hx, 1.2, -0.2))
    m.bone('torse', 'bassin', [0, 16, 0])
    m.bone('cou', 'torse', [0, 24.4, -0.1])
    m.bone('tete', 'cou', [0, 26.0, -0.2])
    m.bone('machoire', 'tete', [0, 26.6, -1.6])
    for s in (1, -1):
        c = cote(s)
        m.bone('bras_' + c, 'torse', P(s, ax, y_ep, 0), [14, 0, s * -8])
        m.bone('avbras_' + c, 'bras_' + c, P(s, ax + 0.3, 19.0, 0), [34, 0, s * 4])
        m.bone('main_' + c, 'avbras_' + c, P(s, ax + 0.3, 14.6, 0))
    m.bone('arme', 'main_r', [-(ax + arme_x), 13.6, 0], [ARME_REPOS, 0, 0])
    m.bone('arme_g', 'main_l', [ax + arme_x, 13.6, 0], [ARME_REPOS, 0, 0])


# ====================================================================== PERE NOEL
def pere_noel():
    m = Model('noel_pere')
    hx, ax = 2.2, 5.1
    squelette(m, hx, ax)
    b, t, h = 'bassin', 'torse', 'tete'
    # --- jambes : braies sombres, lourdes bottes ferrees a revers de fourrure
    for s in (1, -1):
        c = cote(s)
        m.mirror_group('jambe')
        box(m, 'cuisse_' + c, s, hx - 1.7, 8.0, -1.8, 3.4, 7.0, 3.6, 'n_sombre')
        box(m, 'tibia_' + c, s, hx - 1.6, 1.0, -1.7, 3.2, 6.4, 3.4, 'n_cuir_n')
        box(m, 'tibia_' + c, s, hx - 1.2, 1.8, -2.3, 2.4, 5.2, 0.8, 'n_fer')
        lame(m, 'tibia_' + c, P(s, hx, 6.4, -2.0), 2.4, 2.4, 0.8, 'n_fer', rot=(12, 0, 0))
        box(m, 'pied_' + c, s, hx - 1.7, 0, -4.2, 3.4, 1.9, 6.0, 'n_cuir_n')
        box(m, 'pied_' + c, s, hx - 1.8, 0.4, -4.7, 3.6, 1.2, 1.8, 'n_fer')
        m.mirror_group(None)
        for i in range(8):
            a = math.radians(i * 45 + 22)
            x, z = s * hx + math.sin(a) * 1.9, -math.cos(a) * 2.0
            m.cube('tibia_' + c, [x - 0.9, 5.9, z - 0.5], [1.8, 1.9 + (i % 3) * 0.4, 1.0], 'n_fourrure', pivot=[x, 7.6, z], rotation=[18, -math.degrees(a), 0])
    # --- buste massif en V renverse : ventre large, torse encore plus large
    m.cube(b, [-4.0, 13.2, -2.8], [8.0, 3.2, 5.6], 'n_rouge')
    m.cube(t, [-4.3, 15.6, -3.4], [8.6, 4.4, 6.4], 'n_rouge')
    m.cube(t, [-3.4, 16.0, -3.9], [6.8, 3.6, 1.0], 'n_rouge')
    m.cube(t, [-4.8, 19.4, -3.0], [9.6, 4.8, 6.0], 'n_rouge')
    # plastron de fer noir borde d'or, rune de braise
    for s in (1, -1):
        m.cube(t, [0.0 if s > 0 else -3.8, 19.0, -3.75], [3.8, 4.4, 0.7], 'n_fer', pivot=[0, 21, -3.4], rotation=[0, s * -9, 0])
        box(m, t, s, 0.25, 16.0, -4.15, 0.5, 3.4, 0.4, 'n_fourrure')
    for y in (16.4, 17.8):
        m.cube(t, [-1.2, y, -4.35], [2.4, 0.4, 0.4], 'n_or')
    # --- ceinturon enorme et boucle runique
    m.cube(b, [-4.6, 14.0, -3.6], [9.2, 2.0, 7.0], 'n_cuir_n')
    m.cube(b, [-1.7, 13.6, -4.3], [3.4, 2.8, 0.8], 'n_or')
    m.cube(b, [-1.0, 14.2, -4.45], [2.0, 1.6, 0.6], 'n_fer')
    m.cube(b, [-0.4, 14.5, -4.65], [0.8, 1.0, 0.5], 'n_braise')
    for s in (1, -1):
        box(m, b, s, 2.7, 13.8, -4.0, 0.9, 2.4, 0.7, 'n_or')
        # chaine, clefs et grelots pendus
        for i in range(3):
            box(m, b, s, 4.3, 12.4 - i * 1.0, -2.2 + (i % 2) * 0.4, 0.5, 0.8, 0.5, 'n_fer')
        box(m, b, s, 4.0, 9.4, -2.5, 1.1, 1.2, 1.1, 'n_or')
    # --- manteau long : pans brodes, ourlet de fourrure, ouvert devant
    anneau(m, b, 14.6, 4.3, 3.3, 10.6, 0.7, 'n_brode', n=12, evase=13, arc=(30, 330))
    fourrure(m, b, 5.6, 7.1, 6.1, 2.2, n=12, arc=(30, 330), evase=16)
    for s in (1, -1):       # tassettes de fer sur les hanches
        for i in range(3):
            box(m, b, s, 3.6 + i * 0.35, 11.4 - i * 1.9, -3.0, 0.9, 2.4, 4.6 - i * 0.5, 'n_fer', pivot=P(s, 4.4, 14, 0), rotation=[0, 0, s * 14])
        # bord de fourrure le long de l'ouverture
        for i in range(5):
            y = 12.2 - i * 1.9
            box(m, b, s, 1.7 + i * 0.2, y - 0.9, -4.3 - i * 0.42, 1.5, 2.4, 1.0, 'n_fourrure', pivot=P(s, 2.4, y, -4.3), rotation=[8, 0, s * (6 if i % 2 else -6)])
    # --- bras : manches, brassards de fer, gants
    for s in (1, -1):
        c = cote(s)
        m.mirror_group('bras')
        box(m, 'bras_' + c, s, ax - 1.6, 18.4, -1.7, 3.6, 5.6, 3.4, 'n_rouge')
        box(m, 'avbras_' + c, s, ax - 1.3, 14.6, -1.5, 3.2, 4.8, 3.0, 'n_rouge')
        box(m, 'avbras_' + c, s, ax - 1.5, 15.6, -1.9, 3.6, 2.8, 3.6, 'n_fer')
        box(m, 'avbras_' + c, s, ax - 1.6, 17.9, -2.0, 3.8, 0.6, 3.8, 'n_or')
        box(m, 'main_' + c, s, ax - 0.9, 12.2, -1.3, 2.4, 2.6, 2.6, 'n_cuir_n')
        box(m, 'main_' + c, s, ax - 1.1, 13.2, -1.7, 2.8, 1.1, 0.7, 'n_fer')
        m.mirror_group(None)
        for i in range(6):
            a = math.radians(i * 60)
            x, z = s * (ax + 0.3) + math.sin(a) * 1.7, -math.cos(a) * 1.7
            m.cube('avbras_' + c, [x - 1.0, 13.7, z - 0.45], [2.0, 1.7, 0.9], 'n_fourrure', pivot=[x, 15.2, z], rotation=[16, -math.degrees(a), 0])
        # spalieres : deux lames de fer noir bordees d'or et une pointe de bois de renne
        k = dict(pivot=P(s, ax, 23.4, 0), rotation=[0, 0, s * -16])
        box(m, 'bras_' + c, s, ax - 2.2, 22.8, -2.8, 5.2, 1.6, 5.6, 'n_fer', **k)
        box(m, 'bras_' + c, s, ax - 1.4, 21.0, -2.5, 4.4, 1.9, 5.0, 'n_fer', **k)
        box(m, 'bras_' + c, s, ax - 2.3, 22.6, -2.9, 5.4, 0.5, 5.8, 'n_or', **k)
        for z in (-1.7, 0.2, 2.0):
            m.horn('bras_' + c, P(s, ax + 1.2, 24.4, z), [s * 0.8, 1, 0.1], 2.6, 0.9, 'n_ramure', parts=2)
    # --- grande peau de loup blanc sur les epaules
    fourrure(m, t, 25.0, 4.6, 3.3, 3.2, n=12, ep=1.4, evase=34, arc=(20, 340), graine=8)
    # cape sombre dans le dos
    m.bone('cape', t, [0, 23.4, 3.0])
    anneau(m, 'cape', 23.6, 4.6, 3.6, 19.0, 0.5, 'n_brode', n=12, evase=9, arc=(105, 255), z0=0.3)
    fourrure(m, 'cape', 5.6, 7.4, 6.6, 2.0, n=12, arc=(105, 255), evase=12, z0=0.3, graine=5)
    # --- hotte : sac de toile runique sanglé, paquets qui depassent
    m.bone('hotte', t, [0, 21, 4.4], [-6, 0, 0])
    m.cube('hotte', [-3.8, 14.6, 4.4], [7.6, 7.4, 6.0], 'n_toile')
    m.cube('hotte', [-3.1, 13.6, 5.0], [6.2, 9.4, 5.0], 'n_toile')
    m.cube('hotte', [-4.0, 17.4, 4.2], [8.0, 0.9, 6.5], 'n_cuir_n')
    m.cube('hotte', [-3.4, 21.6, 4.9], [6.8, 1.2, 5.2], 'n_or')
    m.cube('hotte', [-1.0, 16.8, 10.5], [2.0, 2.0, 0.6], 'n_etoile', pivot=[0, 17.8, 10.6], rotation=[0, 0, 45])
    cadeau(m, 'hotte', [-1.7, 22.2, 6.4], 3.0, 'n_papier2', rot=(8, 20, 10))
    cadeau(m, 'hotte', [1.7, 22.0, 8.0], 3.4, 'n_papier', rot=(-6, -16, -12))
    cadeau(m, 'hotte', [1.5, 22.6, 5.8], 2.0, 'n_papier3', rot=(12, 40, -8))
    # --- tete : visage dur, balafre, yeux de glace
    m.cube('cou', [-1.6, 23.6, -1.4], [3.2, 2.8, 2.8], 'n_peau')
    m.cube(h, [-2.5, 26.0, -2.6], [5.0, 5.4, 5.0], 'n_peau')
    m.cube(h, [-0.55, 27.7, -3.5], [1.1, 1.5, 1.1], 'n_nez')
    m.cube(h, [-0.4, 28.8, -3.05], [0.8, 1.2, 0.6], 'n_peau')
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 0.55, 28.9, -2.7, 1.45, 0.75, 0.2, 'n_oeil_b')
        m.mirror_group(None)
        box(m, h, s, 1.0, 27.6, -2.9, 1.3, 0.9, 0.5, 'n_nez')                                   # pommettes rougies par le froid
        lame(m, h, P(s, 0.4, 29.8, -2.9), 0.7, 2.3, 0.7, 'n_barbe', rot=(0, 0, s * -72))          # sourcils broussailleux
    m.cube(h, [1.35, 27.2, -2.72], [0.25, 3.4, 0.15], 'n_levre', pivot=[1.4, 29, -2.7], rotation=[0, 0, -10])   # balafre
    # barbe : meches en eventail, deux nattes cerclees d'or
    for s in (1, -1):
        m.segment(h, P(s, 0.3, 27.6, -3.2), [s * 1, -0.42, -0.05], 2.9, 0.9, 0.8, 'n_barbe')         # moustache
        m.segment(h, P(s, 2.7, 26.6, -3.3), [s * 0.6, -1, -0.1], 1.6, 0.6, 0.6, 'n_barbe')
        box(m, h, s, 2.1, 25.2, -2.7, 0.8, 5.0, 2.6, 'n_barbe')                                      # favoris
    j = 'machoire'
    m.cube(j, [-0.8, 26.85, -2.75], [1.6, 0.35, 0.3], 'n_levre')
    m.cube(j, [-2.6, 24.4, -3.2], [5.2, 2.3, 2.4], 'n_barbe')
    for i, (x, L, w) in enumerate(((-2.1, 4.4, 1.5), (-1.0, 6.2, 1.5), (0.0, 7.6, 1.7), (1.0, 6.6, 1.5), (2.1, 4.2, 1.5))):
        _, fin = m.segment(j, [x, 25.6, -3.2 - (2 - abs(i - 2)) * 0.22], [x * 0.13, -1, -0.24], L * 0.62, w, 1.2, 'n_barbe')
        m.horn(j, fin, [x * 0.08, -1, -0.1], L * 0.42, w * 0.8, 'n_barbe', parts=2)
    for s in (1, -1):
        p = P(s, 1.7, 24.6, -3.9)
        for i in range(4):
            q = [p[0] + s * 0.12, p[1] - 1.25, p[2] - 0.12]
            m.cube(j, [p[0] - 0.55, q[1], p[2] - 0.5], [1.1, 1.2, 1.0], 'n_barbe', pivot=p, rotation=[0, 45 * (i % 2), s * 6])
            p = q
        m.cube(j, [p[0] - 0.6, p[1] - 0.5, p[2] - 0.6], [1.2, 0.8, 1.2], 'n_or')
        m.horn(j, [p[0], p[1] - 0.4, p[2]], [0, -1, 0], 1.3, 0.8, 'n_barbe', parts=2)
    # capuche rouge a bord de fourrure, pointe cassee dans le dos
    m.cube(h, [-3.0, 30.6, -2.6], [6.0, 1.9, 5.8], 'n_rouge')
    m.cube(h, [-2.9, 25.6, 0.6], [5.8, 5.6, 2.6], 'n_rouge')
    m.cube(h, [-2.2, 32.2, -1.6], [4.4, 1.5, 4.8], 'n_rouge')
    m.segment(h, [0, 32.6, 1.2], [0, 0.25, 1], 3.6, 2.8, 2.2, 'n_rouge')
    m.segment(h, [0, 33.2, 4.4], [0.1, -0.8, 0.6], 3.6, 1.7, 1.6, 'n_rouge')
    m.cube(h, [-0.5, 28.8, 5.8], [2.0, 2.0, 2.0], 'n_or', pivot=[0.5, 30, 6.8], rotation=[0, 30, 0])
    for i in range(7):
        x = -2.7 + i * 0.9
        lame(m, h, [x, 30.3, -3.0], 1.3, 1.9 + (i % 2) * 0.5, 1.2, 'n_fourrure', rot=(-10, 0, -x * 5))
    for s in (1, -1):
        for i in range(4):
            box(m, h, s, 2.6, 29.4 - i * 1.4, -2.2 + (i % 2) * 0.3, 1.0, 1.8, 1.5, 'n_fourrure', pivot=P(s, 3, 30 - i * 1.4, -1.6), rotation=[0, 0, s * (14 if i % 2 else 4)])
    # couronne de fer aux bois de renne, joyau de glace
    m.cube(h, [-3.3, 31.7, -3.2], [6.6, 0.9, 6.4], 'n_or')
    m.cube(h, [-0.6, 31.7, -3.7], [1.2, 1.6, 0.7], 'n_glace', pivot=[0, 32.4, -3.4], rotation=[0, 0, 45])
    for s in (1, -1):
        ramure(m, h, s, [s * 2.6, 32.2, -0.6], 6.4, ep=1.0, large=1.1)
    # --- arme : le Carillon, marteau-cloche a deux mains
    x0 = -(ax + 0.3)
    a = 'arme'
    m.cube(a, [x0 - 0.45, 5.6, -0.45], [0.9, 21.0, 0.9], 'n_bois')
    for y in (6.2, 9.6, 16.4, 20.6):
        m.cube(a, [x0 - 0.65, y, -0.65], [1.3, 0.7, 1.3], 'n_or')
    m.horn(a, [x0, 5.8, 0], [0, -1, 0], 2.0, 1.1, 'n_fer', parts=2)
    m.cube(a, [x0 - 2.1, 24.0, -3.4], [4.2, 4.2, 6.8], 'n_fer')
    m.cube(a, [x0 - 1.4, 24.7, -4.4], [2.8, 2.8, 8.8], 'n_fer')
    for z in (-5.2, 4.2):                                                                         # deux faces en cloche d'or
        m.cube(a, [x0 - 2.7, 23.4, z], [5.4, 5.4, 1.0], 'n_or')
        m.cube(a, [x0 - 1.0, 25.1, z - 0.15], [2.0, 2.0, 1.3], 'n_braise')
    for s in (1, -1):
        etoile(m, a, [x0 + s * 2.2, 26.1, 0], 0.1, 'n_braise')
        m.cube(a, [x0 + s * 2.2 - 0.2, 25.2, -0.9], [0.4, 1.8, 1.8], 'n_braise', pivot=[x0 + s * 2.2, 26.1, 0], rotation=[45, 0, 0])
    m.horn(a, [x0, 28.0, 0], [0, 1, 0], 3.0, 1.5, 'n_fer', parts=3)
    chanfrein(m, seuil=3.0, frac=0.14, maxi=0.6, sauf=MN.VIVES + ('n_fer', 'n_fourrure', 'n_barbe'))
    return echelle(m, 1.3)


# ====================================================================== MERE NOEL
def mere_noel():
    m = Model('noel_mere')
    k, hx = 0.94, 1.22
    ax = 3.0 * k + 0.2
    squelette(m, hx, ax)
    b, t, h = 'bassin', 'torse', 'tete'
    for s in (1, -1):
        c = cote(s)
        m.mirror_group('jambe')
        box(m, 'cuisse_' + c, s, hx - 1.1, 8.2, -1.2, 2.2, 6.8, 2.4, 'n_noir')
        box(m, 'tibia_' + c, s, hx - 1.05, 1.0, -1.1, 2.1, 7.6, 2.2, 'n_cuir_n')
        box(m, 'pied_' + c, s, hx - 1.0, 0, -2.9, 2.0, 1.3, 3.8, 'n_cuir_n')
        m.mirror_group(None)
    # buste fin : corsage rouge, corset noir lace d'or
    m.cube(b, [-2.5, 13.2, -1.5], [5.0, 2.8, 3.0], 'n_rouge')
    m.cube(t, [-2.05, 15.6, -1.35], [4.1, 3.8, 2.7], 'n_cuir_n')
    m.cube(t, [-2.7, 19.0, -1.6], [5.4, 4.5, 3.2], 'n_rouge')
    m.cube(t, [-2.05, 19.8, -2.15], [4.1, 2.5, 0.8], 'n_rouge')
    lame(m, t, [0, 14.8, -1.7], 2.2, 4.4, 0.5, 'n_cuir_n', rot=(4, 0, 0))
    for i in range(4):
        m.cube(t, [-0.8, 15.9 + i * 0.95, -2.05], [1.6, 0.25, 0.25], 'n_or', pivot=[0, 16 + i * 0.95, -1.9], rotation=[0, 0, 18 if i % 2 else -18])
    for s in (1, -1):
        m.segment(t, P(s, 0.2, 19.3, -2.5), [s * 0.75, 1, 0.1], 4.2, 0.45, 0.35, 'n_or')
        box(m, t, s, 1.7, 15.4, -1.55, 0.35, 4.0, 3.1, 'n_or')
    m.cube(t, [-0.5, 18.9, -2.75], [1.0, 1.0, 0.5], 'n_glace', pivot=[0, 19.4, -2.5], rotation=[0, 0, 45])
    # ceinture d'or a pointe
    m.cube(b, [-2.6, 14.5, -1.8], [5.2, 0.8, 3.6], 'n_or')
    # robe : jupon noir, grands pans rouges brodes ouverts devant, ourlet d'hermine
    anneau(m, b, 14.6, 2.3, 1.7, 14.2, 0.35, 'n_blanc', n=12, evase=11, arc=(-45, 45))
    anneau(m, b, 14.8, 2.6, 2.0, 14.2, 0.45, 'n_brode', n=14, evase=16, arc=(25.7, 334.3))
    fourrure(m, b, 2.9, 6.6, 6.0, 2.1, n=14, ep=0.9, arc=(25.7, 334.3), evase=14)
    # surjupe courte en feuilles sombres sur les hanches
    anneau(m, b, 15.0, 2.9, 2.2, 5.0, 0.35, 'n_sombre', n=10, evase=26, arc=(36, 324), graine=2)
    # bras : manches serrees, evasement, mitaines de fourrure
    for s in (1, -1):
        c = cote(s)
        m.mirror_group('bras')
        box(m, 'bras_' + c, s, ax - 0.75, 18.8, -0.9, 1.8, 5.0, 1.8, 'n_rouge')
        box(m, 'avbras_' + c, s, ax - 0.55, 14.6, -0.85, 1.7, 4.6, 1.7, 'n_rouge')
        box(m, 'avbras_' + c, s, ax - 0.7, 15.4, -1.0, 2.0, 2.2, 2.0, 'n_or')
        box(m, 'main_' + c, s, ax - 0.4, 12.9, -0.65, 1.35, 1.9, 1.3, 'n_peau_f')
        m.mirror_group(None)
        for i in range(6):
            a = math.radians(i * 60)
            x, z = s * (ax + 0.3) + math.sin(a) * 1.1, -math.cos(a) * 1.1
            m.cube('avbras_' + c, [x - 0.7, 13.6, z - 0.3], [1.4, 1.6, 0.6], 'n_fourrure', pivot=[x, 15.0, z], rotation=[26, -math.degrees(a), 0])
        lame(m, 'bras_' + c, P(s, ax + 0.4, 21.4, 0), 0.6, 3.2, 3.2, 'n_sombre', rot=(0, 0, s * -20))
    # etole d'hermine qui decouvre les epaules, broche
    fourrure(m, t, 24.2, 3.3, 2.0, 2.2, n=12, ep=1.0, evase=36, graine=4)
    m.cube(t, [-0.7, 22.2, -3.0], [1.4, 1.4, 0.5], 'n_or', pivot=[0, 22.9, -2.8], rotation=[0, 0, 45])
    m.cube(t, [-0.4, 22.5, -3.3], [0.8, 0.8, 0.5], 'n_glace')
    # manteau de velours, doublure sombre
    m.bone('cape', t, [0, 23.4, 1.2])
    anneau(m, 'cape', 23.4, 3.1, 2.2, 22.0, 0.35, 'n_sombre', n=14, evase=14, arc=(103, 257), z0=0.4)
    anneau(m, 'cape', 23.5, 3.5, 2.6, 22.0, 0.35, 'n_brode', n=14, evase=14, arc=(103, 257), z0=0.4)
    fourrure(m, 'cape', 3.4, 8.4, 7.6, 2.0, n=14, ep=0.9, arc=(103, 257), evase=14, z0=0.4, graine=6)
    # --- tete : le visage d'Aetheria, yeux d'or
    m.cube('cou', [-0.85, 23.8, -0.95], [1.7, 2.6, 1.7], 'n_peau_f')
    m.cube('cou', [-1.0, 24.7, -1.1], [2.0, 0.5, 2.0], 'n_or')
    m.cube(h, [-2.3, 26.6, -2.45], [4.6, 4.8, 4.5], 'n_peau_f')
    m.cube(h, [-1.6, 25.7, -2.35], [3.2, 1.1, 3.3], 'n_peau_f')
    m.cube(h, [-0.3, 27.4, -2.85], [0.6, 1.3, 0.45], 'n_peau_f')
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 0.45, 28.4, -2.55, 1.35, 0.75, 0.2, 'n_oeil_o', pivot=P(s, 1.1, 28.8, -2.55), rotation=[0, 0, s * 6])
        box(m, h, s, 0.35, 29.45, -2.57, 1.6, 0.3, 0.2, 'n_sourcil', pivot=P(s, 1.2, 29.6, -2.55), rotation=[0, 0, s * -4])
        m.mirror_group(None)
    m.cube('machoire', [-0.5, 26.75, -2.55], [1.0, 0.3, 0.2], 'n_levre')
    # cheveux d'argent : raie, tresse en couronne, longue natte sur l'epaule
    m.cube(h, [-2.5, 30.6, -2.6], [5.0, 1.2, 4.9], 'n_cheveux')
    m.cube(h, [-2.55, 25.4, 0.4], [5.1, 6.0, 1.9], 'n_cheveux')
    for s in (1, -1):
        box(m, h, s, 2.15, 27.2, -2.2, 0.55, 3.8, 2.8, 'n_cheveux')
        m.segment(h, P(s, 0.1, 31.2, -2.75), [s * 1, -0.5, 0], 2.7, 0.7, 0.9, 'n_cheveux')
        m.segment(h, P(s, 2.45, 29.8, -2.4), [s * 0.12, -1, -0.05], 4.2, 0.6, 0.7, 'n_cheveux')
        box(m, h, s, 2.6, 26.4, -0.8, 0.3, 1.3, 0.5, 'n_or')
    # chignon natte a l'arriere, meches libres qui descendent en pointe
    for i in range(6):
        a = math.radians(i * 60)
        m.cube(h, [math.sin(a) * 1.2 - 0.8, 29.2 + math.cos(a) * 1.2 - 0.8, 2.0], [1.6, 1.6, 1.6], 'n_cheveux', pivot=[math.sin(a) * 1.2, 29.2 + math.cos(a) * 1.2, 2.8], rotation=[0, 0, 45 - i * 60])
    m.cube(h, [-0.7, 28.5, 3.2], [1.4, 1.4, 0.7], 'n_or', pivot=[0, 29.2, 3.5], rotation=[0, 0, 45])
    for i in range(5):
        x = -2.0 + i
        m.horn(h, [x, 26.4, 1.7 + (i % 2) * 0.4], [x * 0.08, -1, 0.14], 5.4 - abs(x) * 0.9, 1.3, 'n_cheveux', parts=3)
    for i in range(10):
        a = math.radians(i * 36)
        x, z = math.sin(a) * 2.4, -0.2 - math.cos(a) * 2.3
        m.cube(h, [x - 0.75, 31.3, z - 0.6], [1.5, 1.2, 1.2], 'n_cheveux', pivot=[x, 31.9, z], rotation=[0, -i * 36, 28 if i % 2 else -28])
    m.bone('cheveux', h, [1.8, 26.0, 1.2])
    p = [2.1, 26.4, 1.2]
    for i in range(8):
        q = [2.1 + min(i, 3) * 0.28, 26.4 - (i + 1) * 1.35, 1.2 - min(i + 1, 4) * 0.95]
        d = [q[j] - p[j] for j in range(3)]
        w = 1.35 - i * 0.07
        m.segment('cheveux', p, d, 1.9, w, w * 0.9, 'n_cheveux', roll=45 if i % 2 else 0)
        p = q
    m.cube('cheveux', [p[0] - 0.6, p[1] - 0.6, p[2] - 0.6], [1.2, 0.7, 1.2], 'n_or')
    m.horn('cheveux', [p[0], p[1] - 0.4, p[2]], [0, -1, 0], 1.6, 0.9, 'n_cheveux', parts=2)
    # diademe d'or : houx, baies, fins bois dores et etoile
    m.cube(h, [-2.7, 31.2, -2.95], [5.4, 0.5, 0.6], 'n_or')
    m.cube(h, [-0.5, 31.2, -3.3], [1.0, 1.0, 0.5], 'n_glace', pivot=[0, 31.7, -3.0], rotation=[0, 0, 45])
    for s in (1, -1):
        ramure(m, h, s, [s * 1.7, 32.0, -1.4], 4.2, mat='n_or', ep=0.55, large=0.9)
        for i, (x, r) in enumerate(((1.2, -30), (2.0, -62), (2.6, -88))):
            lame(m, h, P(s, x, 31.5, -2.9 + i * 0.5), 0.9, 1.8, 0.3, 'n_houx', rot=(-14, 0, s * r))
        box(m, h, s, 1.4, 31.5, -3.3, 0.6, 0.6, 0.5, 'n_baie')
    # --- sceptre du solstice : etoile de neige dans un croissant d'or, lanterne
    x0 = -(ax + 0.3)
    a = 'arme'
    m.cube(a, [x0 - 0.3, 3.0, -0.3], [0.6, 25.0, 0.6], 'n_bois')
    for y in (3.4, 10.6, 16.2, 22.6, 27.0):
        m.cube(a, [x0 - 0.5, y, -0.5], [1.0, 0.6, 1.0], 'n_or')
    for i in range(9):
        r = math.radians(-125 + i * 31.25)
        x, y = x0 + math.sin(r) * 3.3, 31.0 + math.cos(r) * 3.3
        if abs(i - 4) > 0:
            m.cube(a, [x - 1.0, y - 0.3, -0.35], [2.0, 0.6, 0.7], 'n_or', pivot=[x, y, 0], rotation=[0, 0, -math.degrees(r)])
    etoile(m, a, [x0, 31.0, 0], 2.9, 'n_givre', ep=0.45)
    m.cube(a, [x0 - 0.7, 30.3, -0.7], [1.4, 1.4, 1.4], 'n_glace', pivot=[x0, 31, 0], rotation=[0, 0, 45])
    chanfrein(m, seuil=2.4, frac=0.18, maxi=0.6, sauf=MN.VIVES + ('n_fourrure', 'n_cheveux', 'n_brode'))
    return echelle(m, 1.08)


# ====================================================================== PERE FOUETTARD
def fouettard():
    m = Model('noel_fouettard')
    hx, ax = 1.7, 4.0
    squelette(m, hx, ax)
    b, t, h = 'bassin', 'torse', 'tete'
    m.by_name['torse'].rotation = [-14, 0, 0]
    m.by_name['cou'].rotation = [10, 0, 0]
    # pattes de bouc a longs poils et sabots
    for s in (1, -1):
        c = cote(s)
        m.mirror_group('jambe')
        box(m, 'cuisse_' + c, s, hx - 1.4, 8.0, -1.7, 2.9, 7.0, 3.4, 'n_poil_noir')
        box(m, 'tibia_' + c, s, hx - 1.0, 1.6, -0.9, 2.0, 7.0, 2.0, 'n_poil_noir')
        box(m, 'tibia_' + c, s, hx - 1.3, 2.8, -1.3, 2.6, 0.9, 2.7, 'n_rouille')                 # fer de prisonnier
        for i in range(3):
            lame(m, 'tibia_' + c, P(s, hx - 0.8 + i * 0.8, 5.2, 1.0), 1.0, 3.0, 0.7, 'n_poil_noir', rot=(205, 0, (i - 1) * 12))
            lame(m, 'cuisse_' + c, P(s, hx - 0.8 + i * 0.8, 10.2, -1.6), 1.0, 3.0, 0.7, 'n_poil_noir', rot=(168, 0, (i - 1) * 12))
        box(m, 'pied_' + c, s, hx - 1.1, 0, -2.6, 1.0, 1.8, 3.6, 'n_sabot')
        box(m, 'pied_' + c, s, hx + 0.1, 0, -2.6, 1.0, 1.8, 3.6, 'n_sabot')
        m.mirror_group(None)
    # torse maigre et large d'epaules
    m.cube(b, [-2.6, 13.2, -1.7], [5.2, 3.0, 3.4], 'n_poil_noir')
    m.cube(t, [-2.4, 15.4, -1.6], [4.8, 4.0, 3.2], 'n_noir')
    m.cube(t, [-3.6, 19.0, -2.0], [7.2, 5.0, 4.0], 'n_noir')
    for i in range(3):
        for s in (1, -1):                                                                       # cotes de cuir cloute
            m.cube(t, [0.2 if s > 0 else -3.2, 19.2 + i * 1.3, -2.35], [3.0, 0.7, 0.5], 'n_cuir', pivot=[0, 19.5 + i * 1.3, -2.1], rotation=[0, s * -6, s * 14])
    # manteau en haillons, longues lanieres
    anneau(m, b, 15.6, 3.0, 2.3, 11.6, 0.4, 'n_haillon', n=12, evase=9, arc=(30, 330), irreg=0.22, graine=9)
    anneau(m, b, 16.0, 3.3, 2.6, 6.4, 0.4, 'n_haillon', n=10, evase=16, arc=(36, 324), irreg=0.3, graine=12)
    # doublure rouge sang en lambeaux, echarpe dechiree
    anneau(m, b, 15.4, 2.6, 1.9, 9.4, 0.35, 'n_doublure', n=8, evase=8, arc=(45, 315), irreg=0.2, graine=15)
    lame(m, b, [-1.6, 14.6, -2.8], 2.2, 9.6, 0.4, 'n_doublure', rot=(172, 0, 4))
    m.cube(b, [-3.2, 14.4, -2.4], [6.4, 1.2, 4.8], 'n_cuir')
    m.cube(b, [-0.9, 14.0, -2.8], [1.8, 2.0, 0.6], 'n_rouille')
    # chaines croisees sur le torse, cadenas de braise
    for s in (1, -1):
        for i in range(8):
            u = i / 7.0
            x, y = s * (-3.0 + 6.0 * u), 23.4 - 7.0 * u
            m.cube(t, [x - 0.55, y - 0.35, -2.95 + (0.12 if i % 2 else 0)], [1.1, 0.7, 0.45], 'n_fer', pivot=[x, y, -2.7], rotation=[0, 0, s * -50 + (40 if i % 2 else 0)])
    m.cube(t, [-0.9, 18.8, -3.4], [1.8, 1.9, 0.8], 'n_rouille')
    m.cube(t, [-0.35, 19.3, -3.6], [0.7, 0.9, 0.4], 'n_braise')
    # col de fourrure noire
    fourrure(m, t, 25.0, 3.9, 2.7, 3.0, mat='n_poil_noir', n=11, ep=1.2, evase=36, graine=21)
    # bras longs, griffes, bracelets de fer et bouts de chaine
    for s in (1, -1):
        c = cote(s)
        m.mirror_group('bras')
        box(m, 'bras_' + c, s, ax - 1.0, 18.6, -1.2, 2.4, 5.4, 2.4, 'n_noir')
        box(m, 'avbras_' + c, s, ax - 0.7, 14.2, -1.0, 2.0, 5.2, 2.0, 'n_poil_noir')
        box(m, 'avbras_' + c, s, ax - 0.95, 14.6, -1.3, 2.5, 1.4, 2.6, 'n_rouille')
        box(m, 'main_' + c, s, ax - 0.6, 12.4, -0.9, 1.8, 2.0, 1.8, 'n_poil_noir')
        m.mirror_group(None)
        for i in range(3):
            m.horn('main_' + c, P(s, ax - 0.3 + i * 0.6, 12.6, -0.7), [0, -1, -0.25], 1.5, 0.45, 'n_corne', parts=2)
        for i in range(3):
            box(m, 'avbras_' + c, s, ax + 1.3, 13.6 - i * 0.9, -0.3 + (i % 2) * 0.2, 0.4, 0.9, 0.5, 'n_fer')
        k = dict(pivot=P(s, ax, 23.4, 0), rotation=[0, 0, s * -20])
        box(m, 'bras_' + c, s, ax - 1.6, 22.4, -1.9, 3.8, 1.4, 3.8, 'n_rouille', **k)
        for z in (-1.0, 1.0):
            m.horn('bras_' + c, P(s, ax + 0.8, 23.6, z), [s * 0.5, 1, 0], 2.2, 0.7, 'n_fer', parts=2)
    # hotte d'osier a verges, cage de fer
    m.bone('hotte', t, [0, 21, 2.6], [-8, 0, 0])
    m.cube('hotte', [-2.8, 14.4, 2.6], [5.6, 8.4, 4.4], 'n_verge')
    for y in (15.0, 18.2, 21.6):
        m.cube('hotte', [-3.0, y, 2.5], [6.0, 0.8, 4.7], 'n_cuir')
    for i in range(9):
        x, z = -2.2 + (i % 5) * 1.1, 3.6 + (i // 5) * 1.8
        m.segment('hotte', [x, 21.6, z], [x * 0.14, 1, 0.1 + (i % 3) * 0.12], 5.6 + (i * 7 % 4), 0.45, 0.45, 'n_verge')
    for s in (1, -1):
        m.cube('hotte', [s * 2.9 - 0.5, 16.0, 3.8], [1.0, 1.6, 1.4], 'n_braise')                    # lanternes
        m.cube('hotte', [s * 2.9 - 0.7, 17.5, 3.6], [1.4, 0.5, 1.8], 'n_fer')
    # tete : cagoule, masque de fer aux yeux de braise, longue langue, cornes de bouc
    m.cube('cou', [-1.2, 23.8, -1.2], [2.4, 2.8, 2.4], 'n_noir')
    m.cube(h, [-2.6, 25.8, -2.2], [5.2, 6.0, 5.2], 'n_cagoule')
    m.cube(h, [-2.0, 31.2, -1.6], [4.0, 1.2, 4.4], 'n_cagoule')
    m.segment(h, [0, 31.0, 2.0], [0, -0.35, 1], 2.6, 3.0, 2.8, 'n_cagoule')
    for s in (1, -1):
        m.cube(h, [0 if s > 0 else -2.5, 27.2, -3.0], [2.5, 4.0, 0.9], 'n_rouille', pivot=[0, 29, -2.9], rotation=[0, s * -16, 0])      # masque en carene
        box(m, h, s, 0.55, 29.3, -3.35, 1.4, 0.55, 0.5, 'n_oeil_r', pivot=P(s, 1.2, 29.6, -3.2), rotation=[0, s * -16, s * 16])
        lame(m, h, P(s, 0.2, 29.9, -3.4), 0.7, 2.5, 0.6, 'n_fer', rot=(0, 0, s * -68))
        for i in range(3):
            box(m, h, s, 0.35 + i * 0.6, 27.5, -3.4 + i * 0.16, 0.3, 1.2, 0.3, 'n_oeil_noir')
        # cornes : partent vers le haut, s'enroulent en arriere
        p, d = P(s, 1.8, 31.0, -1.2), [s * 0.55, 1, -0.25]
        for i in range(8):
            e_ = 2.1 - i * 0.22
            _, f = m.segment(h, p, d, 2.0, e_, e_, 'n_corne', roll=s * 14 * i)
            p = [p[j] + (f[j] - p[j]) * 0.82 for j in range(3)]
            d = [d[0] + s * 0.02, d[1] - 0.2, d[2] + 0.42]
        box(m, h, s, 1.75, 30.6, -2.1, 1.3, 0.7, 1.8, 'n_rouille')
    m.cube(h, [-0.35, 27.4, -3.75], [0.7, 4.2, 0.6], 'n_fer')
    m.cube('machoire', [-1.7, 25.4, -2.8], [3.4, 1.8, 1.4], 'n_rouille')
    for i in range(5):
        m.cube('machoire', [-1.45 + i * 0.65, 26.9, -2.95], [0.4, 0.9, 0.4], 'n_dent')
    for i in range(5):                                                                            # barbiche noire
        x = -1.4 + i * 0.7
        m.horn('machoire', [x, 25.8, -2.4], [x * 0.1, -1, -0.15], 3.4 - abs(x), 0.8, 'n_poil_noir', parts=2)
    # --- fouet de chaine : cinq os pour onduler, crochets
    x0 = -(ax + 0.3)
    m.cube('arme', [x0 - 0.45, 11.4, -0.45], [0.9, 4.6, 0.9], 'n_cuir')
    m.cube('arme', [x0 - 0.7, 15.8, -0.7], [1.4, 0.8, 1.4], 'n_rouille')
    par, y = 'arme', 16.6
    for i in range(6):
        n = 'fouet%d' % (i + 1)
        m.bone(n, par, [x0, y, 0], [(-24, -34, -30, 10, 30, 34)[i], 0, 0])
        for j in range(4):
            e_ = 0.95 - i * 0.07
            m.cube(n, [x0 - e_ / 2, y + j * 1.05, -0.22], [e_, 1.25, 0.44], 'n_fer', pivot=[x0, y + j * 1.05, 0], rotation=[0, 90 * (j % 2), 0])
        par, y = n, y + 4.2
    for k_ in range(3):
        a = math.radians(k_ * 120)
        m.horn('fouet6', [x0, y - 0.3, 0], [math.sin(a), 0.7, math.cos(a)], 1.8, 0.6, 'n_rouille', bend=(0, -0.7, 0), parts=3)
    # verges liees dans la main gauche
    for i in range(6):
        a = math.radians(i * 60)
        m.segment('arme_g', [ax + 0.3, 11.6, 0], [math.sin(a) * 0.13, 1, math.cos(a) * 0.13], 9.5 + i % 3, 0.4, 0.4, 'n_verge')
    m.cube('arme_g', [ax - 0.35, 13.0, -0.65], [1.3, 2.0, 1.3], 'n_tunique2')
    chanfrein(m, seuil=3.0, frac=0.14, maxi=0.5, sauf=MN.VIVES + ('n_poil_noir', 'n_rouille', 'n_haillon'))
    return echelle(m, 1.24)


# ====================================================================== LUTINS
def lutin(classe):
    """Petits, secs, sournois : grandes oreilles, nez en lame, yeux qui luisent. garde / artificier / archer."""
    m = Model('noel_lutin_' + classe)
    hx, ax = 1.5, 3.6
    squelette(m, hx, ax)
    b, t, h = 'bassin', 'torse', 'tete'
    for s in (1, -1):
        c = cote(s)
        m.mirror_group('jambe')
        box(m, 'cuisse_' + c, s, hx - 1.2, 8.0, -1.2, 2.4, 7.0, 2.4, 'n_tunique2')
        box(m, 'tibia_' + c, s, hx - 1.1, 1.0, -1.1, 2.2, 7.6, 2.2, 'n_cuir')
        box(m, 'tibia_' + c, s, hx - 1.4, 6.0, -1.5, 2.8, 1.5, 3.0, 'n_fourrure')
        box(m, 'pied_' + c, s, hx - 1.2, 0, -3.4, 2.4, 1.5, 5.0, 'n_cuir')
        m.mirror_group(None)
        m.horn('pied_' + c, P(s, hx, 0.9, -3.2), [0, 0.25, -1], 2.6, 1.5, 'n_cuir', bend=(0, 0.7, 0.3), parts=3)     # poulaine
        box(m, 'pied_' + c, s, hx - 0.45, 2.3, -4.9, 0.9, 0.9, 0.9, 'n_or')
    m.cube(b, [-2.7, 13.0, -1.7], [5.4, 3.0, 3.4], 'n_tunique')
    m.cube(t, [-2.6, 15.6, -1.7], [5.2, 4.0, 3.4], 'n_tunique')
    m.cube(t, [-3.2, 19.2, -2.0], [6.4, 4.8, 4.0], 'n_tunique')
    # basques pointues
    anneau(m, b, 15.0, 2.9, 2.1, 5.2, 0.5, 'n_tunique', n=10, evase=20, irreg=0.12)
    anneau(m, b, 15.3, 3.1, 2.3, 3.0, 0.5, 'n_tunique2', n=10, evase=26, irreg=0.12, graine=5)
    m.cube(b, [-3.0, 14.4, -2.2], [6.0, 1.3, 4.4], 'n_cuir')
    m.cube(b, [-0.9, 14.2, -2.6], [1.8, 1.7, 0.6], 'n_or')
    fourrure(m, t, 24.4, 3.4, 2.3, 2.2, n=10, ep=1.0, evase=34, graine=2)
    for s in (1, -1):
        c = cote(s)
        m.mirror_group('bras')
        box(m, 'bras_' + c, s, ax - 1.0, 18.6, -1.1, 2.2, 5.4, 2.2, 'n_tunique2')
        box(m, 'avbras_' + c, s, ax - 0.7, 14.4, -0.9, 1.9, 5.0, 1.9, 'n_tunique')
        box(m, 'avbras_' + c, s, ax - 0.95, 14.6, -1.2, 2.4, 2.2, 2.4, 'n_cuir')
        box(m, 'main_' + c, s, ax - 0.6, 12.3, -0.9, 1.8, 2.2, 1.8, 'n_peau_l')
        m.mirror_group(None)
        if classe == 'garde':
            k = dict(pivot=P(s, ax, 23.4, 0), rotation=[0, 0, s * -18])
            box(m, 'bras_' + c, s, ax - 1.6, 22.4, -1.9, 3.8, 1.5, 3.8, 'n_acier', **k)
            box(m, 'bras_' + c, s, ax - 1.0, 21.0, -1.7, 3.2, 1.5, 3.4, 'n_acier', **k)
    # tete large et anguleuse
    m.cube('cou', [-1.0, 23.6, -1.0], [2.0, 2.8, 2.0], 'n_peau_l')
    m.cube(h, [-3.0, 26.6, -2.9], [6.0, 5.2, 5.6], 'n_peau_l')
    m.cube(h, [-2.1, 25.6, -2.9], [4.2, 1.3, 3.8], 'n_peau_l')
    m.horn(h, [0, 28.7, -2.8], [0, -0.28, -1], 3.2, 1.3, 'n_peau_l', bend=(0, -0.2, 0), parts=3)
    m.cube('machoire', [-1.5, 26.4, -3.1], [3.0, 0.7, 0.5], 'n_gueule')
    for i in range(4):
        m.cube('machoire', [-1.3 + i * 0.75, 26.7, -3.2], [0.4, 0.5, 0.3], 'n_dent')
    m.horn('machoire', [0, 26.0, -2.6], [0, -1, -0.5], 1.6, 1.3, 'n_peau_l', parts=2)
    for s in (1, -1):
        box(m, h, s, 0.8, 28.9, -3.05, 1.7, 1.0, 0.3, 'n_oeil_o', pivot=P(s, 1.6, 29.3, -3), rotation=[0, 0, s * 12])
        lame(m, h, P(s, 0.5, 29.9, -3.1), 0.6, 2.5, 0.6, 'n_cuir_n', rot=(0, 0, s * -66))
        o = 'oreille_' + cote(s)
        m.bone(o, h, P(s, 2.8, 28.8, 0))
        lame(m, o, P(s, 2.6, 28.6, 0), 2.4, 3.2, 0.7, 'n_peau_l', rot=(-14, 0, s * -68))
        m.horn(o, P(s, 5.2, 29.6, 0.6), [s * 1, 0.55, 0.3], 3.2, 1.5, 'n_peau_l', bend=(0, 0.2, 0.1), parts=3)
        box(m, o, s, 5.4, 27.9, 0.4, 0.4, 1.4, 0.4, 'n_or')
    # bonnet pointu casse, bord de fourrure, grelot
    m.bone('bonnet', h, [0, 31, 0])
    m.cube('bonnet', [-3.2, 31.0, -3.0], [6.4, 1.8, 6.0], 'n_tunique2')
    m.cube('bonnet', [-2.5, 32.6, -2.0], [5.0, 1.8, 4.8], 'n_tunique2')
    m.segment('bonnet', [0, 33.6, 0.6], [0, 0.8, 1], 3.6, 3.4, 3.0, 'n_tunique2')
    m.segment('bonnet', [0, 36.0, 3.2], [0.15, -0.1, 1], 3.2, 2.2, 2.0, 'n_tunique2')
    m.segment('bonnet', [0.4, 35.8, 6.0], [0.2, -1, 0.5], 3.0, 1.3, 1.2, 'n_tunique2')
    m.cube('bonnet', [0.2, 31.4, 6.6], [1.6, 1.6, 1.6], 'n_or', pivot=[1.0, 32.2, 7.4], rotation=[0, 35, 0])
    fourrure(m, 'bonnet', 31.7, 3.4, 3.2, 1.6, n=11, ep=1.0, evase=10, graine=13)
    x0, x1 = -(ax + 0.3), ax + 0.3
    if classe == 'garde':
        m.cube(t, [-2.6, 18.6, -2.5], [5.2, 4.2, 0.7], 'n_acier')
        m.cube(t, [-0.6, 20.0, -2.9], [1.2, 1.2, 0.5], 'n_or', pivot=[0, 20.6, -2.6], rotation=[0, 0, 45])
        # hallebarde en sucre d'orge : crosse et fer
        m.cube('arme', [x0 - 0.55, 1.0, -0.55], [1.1, 27.0, 1.1], 'n_sucre')
        pts = [[x0, 27.6, 0], [x0, 30.4, -0.8], [x0, 31.8, -3.0], [x0, 30.8, -5.4], [x0, 28.4, -6.0]]
        m.polyline('arme', pts, 1.1, 1.1, 'n_sucre')
        m.horn('arme', pts[-1], [0, -1, 0.15], 2.6, 1.1, 'n_acier', parts=3)
        m.cube('arme', [x0 - 0.75, 25.0, -0.75], [1.5, 1.2, 1.5], 'n_or')
        m.horn('arme', [x0, 26.0, 0.4], [0, 0.4, 1], 4.6, 1.4, 'n_acier', parts=3)
        m.horn('arme', [x0, 31.0, -1.6], [0, 1, 0], 4.2, 1.2, 'n_acier', parts=3)
        # rondache de bois ferre a etoile
        for i in range(4):
            m.cube('arme_g', [x1 + 0.9 - i * 0.02, 13.6 - 1.75, -4.1], [0.8, 3.5, 8.2], 'n_bois_r', pivot=[x1 + 1, 13.6, 0], rotation=[i * 45, 0, 0])
        m.cube('arme_g', [x1 + 1.5, 12.2, -1.4], [0.9, 2.8, 2.8], 'n_or', pivot=[x1 + 1, 13.6, 0], rotation=[45, 0, 0])
        for i in range(8):
            a = math.radians(i * 45)
            m.cube('arme_g', [x1 + 0.8, 13.6 + 4.1, -1.8], [1.1, 0.7, 3.6], 'n_acier', pivot=[x1 + 1, 13.6, 0], rotation=[i * 45, 0, 0])
    elif classe == 'artificier':
        # lunettes, bandouliere de petards, sac de cadeaux qui fument
        for s in (1, -1):
            box(m, 'bonnet', s, 0.5, 31.6, -4.3, 2.2, 1.9, 0.8, 'n_or')
            box(m, 'bonnet', s, 0.9, 32.0, -4.5, 1.4, 1.1, 0.4, 'n_braise')
        for i in range(6):
            x, y = -2.6 + i * 1.0, 23.0 - i * 1.15
            m.cube(t, [x - 0.45, y - 0.9, -2.95], [0.9, 1.8, 0.9], 'n_sucre' if i % 2 else 'n_papier', pivot=[x, y, -2.5], rotation=[0, 0, -24])
        m.bone('hotte', t, [0, 20, 2])
        m.cube('hotte', [-3.0, 14.6, 2.0], [6.0, 7.0, 5.0], 'n_toile')
        m.cube('hotte', [-3.2, 20.6, 1.8], [6.4, 1.0, 5.4], 'n_cuir')
        cadeau(m, 'hotte', [-1.4, 21.4, 4.0], 3.0, 'n_papier', rot=(0, 24, 10))
        cadeau(m, 'hotte', [1.6, 21.4, 5.0], 3.2, 'n_papier3', rot=(0, -14, -10))
        cadeau(m, 'arme', [x0, 13.0, 0], 4.2, 'n_papier2')                                       # le paquet qu'il lance
        m.segment('arme', [x0, 17.4, 0], [0.2, 1, 0], 1.8, 0.35, 0.35, 'n_verge')
        m.cube('arme', [x0 - 0.1, 19.0, -0.4], [0.9, 0.9, 0.9], 'n_braise')
        m.by_name['arme'].rotation = [-48, 0, 0]
    else:
        # arc de bois rouge a cornes, corde claire ; carquois de fleches de glace
        x = x1
        pts = [[x, 5.0, 2.4], [x, 7.6, 0.2], [x, 11.0, -1.1], [x, 13.6, -0.8], [x, 16.2, -1.1], [x, 19.6, 0.2], [x, 22.2, 2.4]]
        m.polyline('arme_g', pts, 0.8, 0.8, 'n_bois_r')
        for y, d in ((22.2, 1), (5.0, -1)):
            m.horn('arme_g', [x, y, 2.4], [0, d, -0.5], 2.0, 0.9, 'n_or', parts=2)
        m.cube('arme_g', [x - 0.1, 5.0, 2.4], [0.2, 17.2, 0.2], 'n_dent')
        m.by_name['arme_g'].rotation = [-34, 0, 0]
        m.bone('hotte', t, [0, 20, 2], [0, 0, 24])
        m.cube('hotte', [-1.6, 14.6, 2.2], [3.2, 8.6, 2.6], 'n_cuir')
        m.cube('hotte', [-1.8, 21.8, 2.0], [3.6, 0.9, 3.0], 'n_or')
        for i in range(4):
            m.cube('hotte', [-1.3 + i * 0.75, 22.6, 2.6 + (i % 2) * 1.0], [0.35, 3.0, 0.35], 'n_verge')
            m.cube('hotte', [-1.55 + i * 0.75, 24.4, 2.4 + (i % 2) * 1.0], [0.85, 1.6, 0.75], 'n_glace')
        m.segment(t, [-3.0, 23.6, -2.3], [1, -1.25, 0], 8.6, 0.9, 0.4, 'n_cuir')
    chanfrein(m, seuil=3.0, frac=0.12, maxi=0.5, sauf=MN.VIVES + ('n_fourrure', 'n_acier'))
    return echelle(m, 0.62)


# ====================================================================== CADEAU PIEGE
def cadeau_piege():
    """Un paquet a pattes griffues : le couvercle est une gueule, la meche brule."""
    m = Model('noel_cadeau')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 5, 0])
    c = 'corps'
    m.cube(c, [-5, 4, -5], [10, 7, 10], 'n_papier')
    m.cube(c, [-1, 3.9, -5.3], [2, 7, 10.6], 'n_ruban')
    m.cube(c, [-5.3, 3.9, -1], [10.6, 7, 2], 'n_ruban')
    m.cube(c, [-4.4, 11.0, -4.4], [8.8, 0.5, 8.8], 'n_gueule')
    # os caches quand il fait semblant d'etre un vrai cadeau : face, crocs, meche, pattes
    m.bone('face', c, [0, 8, -5])
    f = 'face'
    m.cube(f, [-2.6, 11.2, -2.4], [5.2, 0.6, 5.2], 'n_braise')
    for i in range(6):                                                                            # crocs du bas
        x = -4.2 + i * 1.68
        m.horn(f, [x, 10.8, -4.7], [0, 1, -0.1], 1.9 + (i % 2) * 0.7, 1.0, 'n_dent', parts=2)
    for s in (1, -1):
        for i in range(3):
            m.horn(f, P(s, 4.7, 10.8, -2.6 + i * 2.4), [s * 0.1, 1, 0], 1.7, 0.9, 'n_dent', parts=2)
        box(m, f, s, 1.7, 7.4, -5.25, 2.3, 1.3, 0.5, 'n_oeil_r', pivot=P(s, 2.8, 8, -5), rotation=[0, 0, s * 16])
        lame(m, f, P(s, 1.2, 8.7, -5.3), 0.7, 3.4, 0.6, 'n_cuir_n', rot=(0, 0, s * -68))
    m.bone('couvercle', c, [0, 11.4, 4.6], [16, 0, 0])
    k = 'couvercle'
    m.bone('crocs', k, [0, 11.4, -5])
    m.bone('meche', k, [0, 14, 0])
    m.cube(k, [-5.5, 11.4, -5.5], [11, 2.8, 11], 'n_papier')
    m.cube(k, [-1.1, 11.3, -5.8], [2.2, 3.1, 11.6], 'n_ruban')
    m.cube(k, [-5.8, 11.3, -1.1], [11.6, 3.1, 2.2], 'n_ruban')
    for i in range(6):
        m.horn('crocs', [-4.4 + i * 1.76, 11.6, -5.0], [0, -1, 0], 1.6 + (i % 2) * 0.7, 1.0, 'n_dent', parts=2)
    for s in (1, -1):                                                                             # noeud en cornes
        m.segment(k, [0, 14.2, 0], [s * 1, 0.7, 0], 4.0, 1.0, 2.2, 'n_ruban')
        m.segment(k, P(s, 3.0, 16.4, 0), [s * 0.5, -1, 0], 2.6, 1.0, 2.0, 'n_ruban')
    m.polyline('meche', [[0, 14.0, 0], [0.3, 16.6, 0.4], [-0.3, 18.4, 0.2]], 0.6, 0.6, 'n_verge')
    m.cube('meche', [-0.9, 18.4, -0.4], [1.3, 1.3, 1.3], 'n_braise')
    for s in (1, -1):
        for z, n in ((-3.0, 'av'), (3.0, 'ar')):
            o = 'patte_%s_%s' % (n, cote(s))
            m.bone(o, c, P(s, 3.6, 4.6, z))
            g = -1 if z < 0 else 1
            m.segment(o, P(s, 3.4, 4.4, z), [s * 1, 0.35, g * 0.5], 3.0, 1.3, 1.3, 'n_noir')
            m.segment(o, P(s, 5.9, 5.3, z + g * 1.2), [s * 0.35, -1, g * 0.2], 5.2, 1.1, 1.1, 'n_noir')
            for d in (-0.6, 0.0, 0.6):
                m.horn(o, P(s, 7.4, 0.5, z + g * 2.0), [s * 0.8, -0.1, d - 0.5], 1.9, 0.7, 'n_corne', parts=2)
    return m


# ====================================================================== TRAINEAU
def renne(m, p, x, z, nez):
    """Un renne de guerre : poitrail puissant, criniere, ramure immense, barde de fer. p = prefixe des os."""
    c = p + 'corps'
    m.bone(c, 'attelage', [x, 14, z])
    def cu(b, o, s_, mat, **k):
        if 'pivot' in k:
            k['pivot'] = [k['pivot'][0] + x, k['pivot'][1], k['pivot'][2] + z]
        m.cube(b, [o[0] + x, o[1], o[2] + z], s_, mat, **k)
    cu(c, [-3.4, 12.4, -7.5], [6.8, 7.8, 8.0], 'n_renne')
    cu(c, [-2.9, 13.0, 0.0], [5.8, 6.4, 5.0], 'n_renne')
    cu(c, [-3.2, 12.6, 4.4], [6.4, 7.0, 4.6], 'n_renne')
    cu(c, [-2.4, 11.8, -6.8], [4.8, 1.4, 12.0], 'n_renne_c')
    # criniere claire sous le cou et sur le poitrail
    for i in range(4):
        for s in (1, -1):
            lame(m, c, [x + s * (0.9 + (i % 2) * 0.8), 19.0 - i * 1.4, z - 7.6 - (3 - i) * 0.3], 2.0, 4.4, 1.0, 'n_renne_c', rot=(166, 0, s * 8))
    for i in range(5):                                                                            # garrot en brosse, croupe
        lame(m, c, [x, 19.6, z - 6.4 + i * 1.5], 2.6, 2.6 - i * 0.3, 1.2, 'n_renne_n', rot=(38, 0, 0))
    for s in (1, -1):
        for i in range(3):
            lame(m, c, [x + s * 3.0, 14.4, z - 5.6 + i * 1.7], 1.0, 3.2, 2.0, 'n_renne_c', rot=(180, 0, s * 8))
    q = p + 'cou'
    m.bone(q, c, [x, 18.4, z - 6.4])
    m.segment(q, [x, 17.0, z - 5.4], [0, 0.95, -0.85], 8.6, 3.8, 5.0, 'n_renne')
    for i in range(4):
        lame(m, q, [x, 22.6 - i * 1.5, z - 11.2 + i * 1.0], 2.6 - i * 0.2, 4.6, 1.0, 'n_renne_c', rot=(164, 0, 0))
    t = p + 'tete'
    m.bone(t, q, [x, 23.6, z - 10.8])
    cu(t, [-1.9, 21.6, -14.4], [3.8, 3.8, 4.6], 'n_renne')
    cu(t, [-1.4, 21.2, -18.4], [2.8, 2.8, 4.4], 'n_renne_n', pivot=[0, 23, -14], rotation=[-10, 0, 0])
    cu(t, [-1.55, 20.4, -19.2], [3.1, 2.4, 1.4], 'n_renne_n', pivot=[0, 23, -14], rotation=[-10, 0, 0])
    cu(t, [-0.9, 21.6, -19.7], [1.8, 1.2, 0.8], 'n_nez_r' if nez else 'n_sabot', pivot=[0, 23, -14], rotation=[-10, 0, 0])
    cu(t, [-1.5, 24.6, -17.4], [3.0, 0.7, 5.6], 'n_fer', pivot=[0, 23, -14], rotation=[-12, 0, 0])               # chanfrein de fer
    cu(t, [-0.5, 25.2, -15.4], [1.0, 1.0, 0.6], 'n_glace', pivot=[0, 25.6, -15], rotation=[0, 0, 45])
    for s in (1, -1):
        cu(t, [1.75 if s > 0 else -2.05, 23.2, -14.0], [0.3, 0.9, 1.3], 'n_glace')
        m.segment(t, [x + s * 1.7, 24.8, z - 10.8], [s * 1, 0.2, 0.3], 2.6, 1.4, 0.7, 'n_renne')
        ramure(m, t, s, [x + s * 1.1, 25.0, z - 11.4], 8.6, ep=1.15, large=0.72)
    # pattes
    for s in (1, -1):
        for zz, n in ((-5.2, 'av'), (6.4, 'ar')):
            h1, h2 = p + n + '_h_' + cote(s), p + n + '_b_' + cote(s)
            m.bone(h1, c, [x + s * 2.4, 14.6, z + zz])
            m.bone(h2, h1, [x + s * 2.5, 7.6, z + zz + (0.4 if n == 'av' else 1.4)])
            L = 1 if n == 'av' else 1.25
            m.segment(h1, [x + s * 2.4, 16.0, z + zz], [0, -1, 0.05 if n == 'av' else 0.18], 8.6, 2.4, 3.2 * L, 'n_renne')
            zb = zz + (0.4 if n == 'av' else 1.5)
            m.segment(h2, [x + s * 2.5, 7.8, z + zb], [0, -1, 0 if n == 'av' else -0.12], 6.4, 1.4, 1.6, 'n_renne_n')
            zc = zb - (0 if n == 'av' else 0.8)
            m.cube(h2, [x + s * 2.5 - 1.0, 0, z + zc - 1.5], [2.0, 1.7, 2.6], 'n_sabot')
            m.cube(h2, [x + s * 2.5 - 1.1, 1.7, z + zc - 1.1], [2.2, 1.6, 2.2], 'n_renne_c')
    m.horn(c, [x, 19.0, z + 8.8], [0, 0.4, 1], 2.6, 2.0, 'n_renne_c', parts=2)
    # harnais et barde
    cu(c, [-3.8, 18.6, -5.4], [7.6, 2.0, 5.6], 'n_brode')
    for s in (1, -1):
        cu(c, [3.3 if s > 0 else -3.9, 13.4, -5.4], [0.6, 5.6, 5.6], 'n_brode')
        cu(c, [3.5 if s > 0 else -4.1, 14.6, -7.8], [0.6, 1.2, 16.4], 'n_cuir_n')
        cu(c, [3.7 if s > 0 else -4.5, 16.4, -3.4], [0.8, 1.6, 1.6], 'n_or', pivot=[s * 4, 17.2, -2.6], rotation=[45, 0, 0])
        lame(m, c, [x + s * 2.2, 20.0, z - 7.6], 2.6, 3.0, 0.7, 'n_fer', rot=(20, 0, s * -30))
    cu(c, [-3.6, 14.4, -8.6], [7.2, 1.4, 1.2], 'n_cuir_n')
    for i in range(3):
        cu(c, [-2.6 + i * 2.1, 13.0, -9.2], [1.1, 1.3, 1.1], 'n_or')


def traineau():
    m = Model('noel_traineau')
    m.bone('root', None, [0, 0, 0])
    m.bone('caisse', 'root', [0, 6, 10])
    c = 'caisse'
    # patins de fer noir, grande crosse avant finie en tete de lance d'or
    for s in (1, -1):
        X = s * 7.6
        pts = [[X, 1.0, 31], [X, 0.8, -4], [X, 2.0, -9], [X, 5.4, -12.4], [X, 10.0, -13.0], [X, 13.0, -10.4], [X, 12.6, -7.4]]
        m.polyline(c, pts, 1.3, 1.6, 'n_fer')
        m.horn(c, [X, 1.0, 30.6], [0, 0.5, 1], 5.0, 1.6, 'n_or', bend=(0, 0.6, 0), parts=3)
        m.cube(c, [X - 0.9, 11.4, -8.4], [1.8, 1.8, 1.8], 'n_or', pivot=[X, 12.3, -7.5], rotation=[45, 0, 0])
        for z in (-2, 9, 20, 27):
            m.segment(c, [X, 1.4, z], [-s * 0.35, 1, 0], 5.8, 1.0, 1.4, 'n_fer')
    # coque : trois planches de bois rouge laquees qui s'evasent, liserés d'or
    m.cube(c, [-6.4, 5.6, -4], [12.8, 1.6, 32], 'n_bois')
    for s in (1, -1):
        for i in range(3):
            y, z0, z1 = 6.6 + i * 3.0, -5 + i * 2.4, 27 + i * 1.6
            box(m, c, s, 6.0 + i * 0.75, y, z0, 1.0, 3.3, z1 - z0, 'n_bois_r', pivot=P(s, 6 + i * 0.75, y, 0), rotation=[0, 0, s * -13])
        box(m, c, s, 6.3, 6.4, -5.2, 1.4, 0.7, 32.4, 'n_or')
        box(m, c, s, 8.6, 15.4, 0.2, 1.6, 0.9, 30.4, 'n_or')
        for z in (2, 10, 18, 26):                                                                 # membrures de fer
            box(m, c, s, 6.9, 6.4, z, 0.8, 9.6, 1.2, 'n_fer', pivot=P(s, 6.9, 6.4, z), rotation=[0, 0, s * -13])
        # rampe avant en volute, lanterne
        m.polyline(c, [P(s, 8.6, 15.6, 1), P(s, 8.4, 17.6, -3), P(s, 7.8, 17.0, -6.4), P(s, 7.4, 14.2, -7.0)], 1.1, 1.1, 'n_or')
        m.segment(c, P(s, 9.0, 16.0, 2.0), [s * 0.8, 1, 0], 4.4, 0.7, 0.7, 'n_fer')
        lx = s * 11.6
        m.cube(c, [lx - 1.0, 15.6, 1.0], [2.0, 2.6, 2.0], 'n_etoile')
        m.cube(c, [lx - 1.4, 18.1, 0.6], [2.8, 0.7, 2.8], 'n_fer')
        m.cube(c, [lx - 1.3, 15.0, 0.7], [2.6, 0.7, 2.6], 'n_fer')
        m.horn(c, [lx, 18.8, 2.0], [0, 1, 0], 1.6, 1.0, 'n_or', parts=2)
    # proue : bouclier de fer, crane de renne dore
    lame(m, c, [0, 6.0, -4.6], 12.6, 10.6, 1.1, 'n_bois_r', rot=(-16, 0, 0))
    lame(m, c, [0, 7.4, -5.6], 7.0, 8.0, 0.9, 'n_fer', rot=(-16, 0, 0))
    m.cube(c, [-1.5, 10.6, -9.4], [3.0, 3.6, 2.6], 'n_or')
    m.cube(c, [-1.0, 8.4, -9.8], [2.0, 2.8, 2.0], 'n_or')
    for s in (1, -1):
        box(m, c, s, 0.5, 12.0, -9.6, 0.8, 0.8, 0.4, 'n_braise')
        ramure(m, c, s, [s * 1.2, 14.0, -8.0], 6.0, mat='n_or', ep=1.0, large=1.3)
    # siege : dossier haut a fourrure, accoudoirs
    m.cube(c, [-6.0, 7.0, 5.6], [12.0, 3.4, 6.6], 'n_cuir_n')
    m.cube(c, [-5.6, 10.2, 5.2], [11.2, 0.9, 7.0], 'n_fourrure')
    lame(m, c, [0, 8.6, 12.6], 13.0, 13.0, 1.4, 'n_bois_r', rot=(10, 0, 0))
    lame(m, c, [0, 10.2, 11.7], 10.6, 9.6, 0.8, 'n_brode', rot=(10, 0, 0))
    for i in range(9):
        lame(m, c, [-6.0 + i * 1.5, 20.4, 14.6], 1.9, 2.4 + (i % 2) * 0.8, 2.0, 'n_fourrure', rot=(14, 0, (4 - i) * 3))
    for s in (1, -1):
        m.horn(c, P(s, 6.4, 20.6, 14.8), [s * 0.5, 1, 0.2], 5.4, 1.5, 'n_or', bend=(-s * 0.1, 0, -0.25), parts=4)
    # butin : hotte eventree et paquets
    m.cube(c, [-5.6, 7.0, 15.4], [11.2, 9.0, 11.0], 'n_toile')
    m.cube(c, [-4.8, 15.6, 16.2], [9.6, 2.0, 9.4], 'n_toile')
    for x, y, z, tt, mat, r in ((-3.2, 17.2, 18.6, 5.0, 'n_papier', (4, 18, 8)), (2.8, 17.0, 18.4, 5.6, 'n_papier2', (-4, -14, -6)), (0.2, 17.0, 23.0, 5.2, 'n_papier3', (8, 30, 4)),
                                 (-0.4, 21.8, 19.6, 3.8, 'n_papier', (6, 44, -10)), (4.4, 16.2, 24.2, 3.4, 'n_papier', (0, 20, -14)), (-4.4, 16.4, 24.0, 3.6, 'n_papier2', (0, 10, 14))):
        cadeau(m, c, [x, y, z], tt, mat, rot=r)
    # attelage : timon, deux rennes de front, renes
    m.bone('attelage', 'root', [0, 8, -8])
    m.segment('attelage', [0, 6.6, -5.0], [0, 0.18, -1], 33.0, 1.3, 1.3, 'n_bois')
    m.cube('attelage', [-9.0, 7.4, -11.4], [18.0, 1.3, 1.3], 'n_bois')
    for s in (1, -1):
        m.cube('attelage', [s * 9.0 - 0.8, 7.0, -11.8], [1.6, 2.1, 2.1], 'n_or')
        for d in (3.9, -3.9):
            m.segment('attelage', [s * 6.2 + d * 0.8, 8.2, -11.0], [d * 0.02, 1, -1], 8.6, 0.5, 0.5, 'n_cuir')
        m.segment('attelage', [s * 2.0, 15.4, 2.0], [s * 0.2, 0.18, -1], 28.0, 0.4, 0.4, 'n_cuir')
    renne(m, 'ra_', 7.0, -21, True)
    renne(m, 'rb_', -7.0, -21, False)
    return echelle(m, 1.1)


MODELES = {'pere': pere_noel, 'mere': mere_noel, 'fouettard': fouettard, 'garde': lambda: lutin('garde'),
           'artificier': lambda: lutin('artificier'), 'archer': lambda: lutin('archer'), 'cadeau': cadeau_piege, 'traineau': traineau}
