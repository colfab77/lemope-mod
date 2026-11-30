"""Le grand vautour de guerre : rapace du desert decharne (facon percnoptere), cornes larges, crete, criniere,
grandes serres. Sur son dos, une plateforme de bois portee par la tribu, en 4 versions (on cache les autres en jeu) :

    plat_tour  : tour d'observation              (pilote + guetteur en haut + tireur)
    plat_fort  : fortification et place du general (pilote + general + 2 tireurs)
    plat_logi  : logistique, tonneaux et grue    (pilote + 2 largueurs)
    plat_mili  : militaire, deux balistes        (pilote + 2 artilleurs + 2 tireurs) ; + armure_mili, casque_mili

Os a marques (comme le general) : oeil_l / orbite_l (oeil en moins), balafres, balafres_corps.
Unites : pixels (16 = un bloc), sol a y = 0, l'avant vers -Z.
"""
import commun  # noqa: F401
import texture
import matieres
from geo import Model
from dragon import box, P
from rat import plan, cote

# hauteur du plancher de la plateforme (dessus des planches)
PONT = 54
# combinaisons de nacelles (masque : tour 1, fort 2, logistique 4, militaire 8) ; les rats en ont 1 ou 2,
# la derniere (toutes reunies) est reservee au vautour du joueur. L'indice est celui du jeu (GrandVautour).
NACELLES = ['plat_tour', 'plat_fort', 'plat_logi', 'plat_mili']
COMBOS = [1, 2, 4, 8, 3, 5, 9, 6, 10, 12, 15]
PILOTE = (0, 43, -18)
# equipage de chaque combinaison (sans le pilote) : (classe, role, x, y des pieds, z) en pixels, l'avant vers -z.
# Roles : G guetteur, T tireur, E general, D largueur de barils, A artilleur de baliste.
# Les places sont choisies pour ne pas se chevaucher ni rentrer dans les nacelles.
H = PONT + 28
EQUIPAGES = {
    1: [('mousquetaire', 'G', 0, H, 8), ('mousquetaire', 'T', -11, PONT, 6)],
    2: [('general', 'E', 0, PONT + 2, 10), ('mousquetaire', 'T', -11, PONT, -6), ('mousquetaire', 'T', 11, PONT, -6)],
    4: [('soldat', 'D', -11, PONT, 8), ('soldat', 'D', 9, PONT, 4)],
    8: [('soldat', 'A', -10.5, PONT, 5), ('soldat', 'A', 10.5, PONT, 5), ('mousquetaire', 'T', -10, PONT, 20), ('mousquetaire', 'T', 10, PONT, 20)],
    3: [('mousquetaire', 'G', -3, H, 5), ('general', 'E', 3, H, 10), ('mousquetaire', 'T', -11, PONT, -6), ('mousquetaire', 'T', 11, PONT, -6)],
    5: [('mousquetaire', 'G', 0, H, 8), ('soldat', 'D', -12, PONT, 10), ('mousquetaire', 'T', -11, PONT, -4), ('soldat', 'D', 11, PONT, 4)],
    9: [('soldat', 'A', -10.5, PONT, 5), ('mousquetaire', 'G', 0, H, 8), ('soldat', 'A', 10.5, PONT, 5), ('mousquetaire', 'T', -6, PONT, 21)],
    6: [('general', 'E', 0, PONT + 2, 9), ('soldat', 'D', -11, PONT, 6), ('mousquetaire', 'T', -11, PONT, -7), ('soldat', 'D', 9, PONT, 2)],
    10: [('soldat', 'A', -10.5, PONT, 5), ('general', 'E', 0, PONT + 2, 12), ('soldat', 'A', 10.5, PONT, 5), ('mousquetaire', 'T', -10, PONT, 20)],
    12: [('soldat', 'A', -10.5, PONT, 5), ('soldat', 'D', 0, PONT, 1), ('soldat', 'A', 10.5, PONT, 5), ('soldat', 'D', 5, PONT, 10)],
    # toutes reunies (joueur) : places pour les amis
    15: [(None, 'T', 0, H, 8), (None, 'T', -12, PONT, -4), (None, 'T', 12, PONT, 6), (None, 'T', -6, PONT, 21)],
}


def nacelles(combo):
    return [n for k, n in enumerate(NACELLES) if COMBOS[combo] & (1 << k)]


# plumages : (plume, ombre/remiges, clair/criniere, face nue)
GV = {
    'noir': ((46, 40, 40), (22, 20, 20), (150, 138, 124), (176, 66, 52)),
    'gris': ((150, 146, 140), (56, 52, 50), (204, 200, 192), (222, 194, 112)),
    'brun': ((152, 112, 78), (52, 40, 30), (206, 176, 136), (222, 142, 62)),
    'blanc': ((226, 214, 190), (40, 34, 30), (242, 236, 222), (238, 192, 62)),
}


def variante(fourrure, tissu):
    matieres.variante(fourrure, tissu)
    p, d, l, face = GV[fourrure]
    P_ = texture.PAL
    P_['plume'], P_['plume_dark'], P_['plume_light'], P_['plume_torn'] = p, d, l, d
    P_['peau_vautour'] = face
    P_['criniere'] = l
    P_['peau_cou'] = tuple(int(x * 0.85 + 30) for x in (face[0], face[1] * 0.8, face[2] * 0.9))
    P_['bec'] = (206, 194, 162)
    P_['bec_dark'] = (64, 58, 54)


def ailes(m, s, epaule):
    """Grandes ailes repliees au repos (meme montage que le vautour messager, agrandi), remiges dechirees."""
    K = 1.75
    ox, oy, oz = 6.5, 27, -6

    def q(x, y, z):
        return [epaule[0] + (x - ox) * K, epaule[1] + (y - oy) * K, epaule[2] + (z - oz) * K]

    def bx(bone, x, y, z, sx, sy, sz, mat, **kw):
        o = q(x, y, z)
        return box(m, bone, s, o[0], o[1], o[2], sx * K, max(sy * K, 0.01) if sy > 0.02 else 0.01, sz * K, mat, **kw)

    a1, a2, a3 = 'aile1_' + cote(s), 'aile2_' + cote(s), 'aile3_' + cote(s)
    m.bone(a1, 'corps', P(s, *q(6.5, 27, -6)), [0, s * -84, s * 10])
    m.bone(a2, a1, P(s, *q(18, 27, -6)), [90, s * 165, 0])
    m.bone(a3, a2, P(s, *q(31, 27, -6)), [0, s * -160, 0])
    m.mirror_group('gaile')
    bx(a1, 6, 25, -8, 12.5, 3, 5, 'plume')
    bx(a1, 6.5, 25.3, -8.4, 11.5, 1.2, 1.2, 'peau_cou')                 # bras d'aile decharne
    bx(a1, 6, 24.9, -3, 12.5, 0.01, 12, 'plume_torn', faces=['up'])
    bx(a1, 6, 25.6, -3, 12, 0.01, 6, 'plume', faces=['up'])
    bx(a2, 18, 25.4, -7.5, 13.5, 2.2, 4, 'plume')
    bx(a2, 18, 25.3, -3.5, 13.5, 0.01, 15, 'plume_torn', faces=['up'])
    bx(a2, 18, 26, -3.5, 13.5, 0.01, 6, 'plume', faces=['up'])
    bx(a3, 31, 25.6, -7, 8, 1.6, 3, 'plume_dark')
    for k in range(6):
        ang = s * (-10 + k * 12)
        o = q(34, 25.9 + k * 0.05, -6.8)
        box(m, a3, s, o[0], o[1], o[2], (19 - k * 1.5) * K, 0.01, 3.0 * K, 'plume_torn', faces=['up'],
            pivot=P(s, *q(34, 26, -5.2)), rotation=[0, ang + s * -8, 0])
    m.mirror_group(None)


def tonneau(m, bone, x, y, z, couche=False):
    """Petit tonneau (6 x 8) cercle de fer ; couche = allonge le long de x."""
    if couche:
        m.cube(bone, [x, y, z], [8, 6, 6], 'wood')
        for dx in (1, 6):
            m.cube(bone, [x + dx, y - 0.2, z - 0.2], [0.8, 6.4, 6.4], 'iron_dark')
        m.cube(bone, [x - 0.1, y + 2, z + 2], [0.2, 2, 2], 'leather')
    else:
        m.cube(bone, [x, y, z], [6, 8, 6], 'wood')
        for dy in (1, 6):
            m.cube(bone, [x - 0.2, y + dy, z - 0.2], [6.4, 0.8, 6.4], 'iron_dark')
        m.cube(bone, [x + 1, y + 8, z + 1], [4, 0.2, 4], 'cloth_dark')


def descendre(m, dy):
    """Descend le corps et tout ce qu'il porte ; les pattes raccourcissent d'autant (le pied reste au sol)."""
    pattes = ('tibia_', 'pied_')
    for b in m.bones:
        if b.name == 'root' or b.name.startswith(pattes):
            continue
        b.pivot[1] += dy
        for c in b.cubes:
            c.origin[1] += dy
            if c.pivot:
                c.pivot[1] += dy
    # le tibia (enfant de la cuisse) garde son pied au sol : on raccourcit le tarse
    for b in m.bones:
        if b.name.startswith('tibia_'):
            b.pivot[1] += dy
            for c in b.cubes:
                c.size[1] += dy


def build():
    m = Model('grand_vautour')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 50, 0], [-6, 0, 0])
    c = 'corps'
    # tronc maigre : on devine les cotes et l'echine
    m.cube(c, [-10, 39, -18], [20, 19, 40], 'plume')
    m.cube(c, [-8, 38.5, -13], [16, 3, 24], 'peau_cou')                  # ventre deplume
    m.cube(c, [-1.6, 37.2, -13], [3.2, 2, 18], 'bone_old')               # brechet saillant
    for s in (1, -1):
        for k, z in enumerate((-10, -5.5, -1, 3.5)):
            box(m, c, s, 8.6, 38.8 + k * 0.2, z, 0.8, 6 - k * 0.4, 1.4, 'bone_old')   # cotes
        box(m, c, s, 7.5, 54, -12, 2.5, 3, 7, 'bone_old')                 # omoplate
        box(m, c, s, 7, 50, 13, 3, 3, 5, 'bone_old')                      # hanche
        for k in range(4):
            plan(m, c, s * (4 + k * 1.2) - 1.5, 33 + k % 2, -9 + k * 6, 3.2, 6, 'plume_torn', 'north')
    for k, z in enumerate(range(-12, 20, 5)):
        m.cube(c, [-1.2, 57.6, z], [2.4, 1.6, 2.4], 'bone_old')             # vertebres
    # selle du pilote a la base du cou, harnais vers la plateforme
    m.cube(c, [-5.5, 56, -21], [11, 2.4, 9], 'leather')
    m.cube(c, [-3.5, 58.2, -21.8], [7, 3, 1.8], 'leather')
    m.cube(c, [-4.5, 58.2, -13.8], [9, 3.4, 1.8], 'leather')
    m.cube(c, [-7, 55, -21.5], [14, 1.2, 10], 'cloth')
    for s in (1, -1):
        plan(m, c, s * 7.05, 48, -21, 9, 8, 'cloth_torn', 'east' if s > 0 else 'west')
        box(m, c, s, 9.05, 40, -15, 0.6, 18, 2, 'leather')                # sangle de poitrail
        box(m, c, s, 9.05, 40, 12, 0.6, 18, 2, 'leather')                 # sangle de ventre
        box(m, c, s, 9.25, 38, -15.6, 0.7, 3.4, 1.4, 'iron_dark')          # etrier
    m.cube(c, [-9.1, 38.6, -15], [18.2, 0.6, 2], 'leather')
    m.cube(c, [-9.1, 38.6, 12], [18.2, 0.6, 2], 'leather')
    m.bone('balafres_corps', c, [0, 50, 0])
    for s in (1, -1):
        box(m, 'balafres_corps', s, 9.03, 44, -6, 0.05, 10, 12, 'balafre', faces=['east' if s > 0 else 'west'])
    m.bone('armure_mili', c, [0, 50, -16])
    m.cube('armure_mili', [-8, 40, -17.2], [16, 13, 1.2], 'rust')
    m.cube('armure_mili', [-6, 42, -17.8], [12, 1, 0.6], 'iron_dark')
    m.cube('armure_mili', [-6, 47, -17.8], [12, 1, 0.6], 'iron_dark')
    for x in (-5, 0, 5):
        m.horn('armure_mili', [x, 45, -17.2], [0, 0, -1], 3, 1.2, 'iron_dark', parts=2)
    for s in (1, -1):
        box(m, 'armure_mili', s, 9.1, 44, -14, 0.8, 12, 14, 'rust')

    # ------------------------------------------------------------------ cou long et nu, criniere
    m.bone('cou', c, [0, 54, -15], [48, 0, 0])
    m.cube('cou', [-3.6, 50.4, -31], [7.2, 7.2, 17], 'plume_light')
    m.cube('cou', [-9, 46, -22], [18, 15, 9], 'plume_light')             # collerette (base de la criniere)
    m.cube('cou', [-10, 48, -19], [20, 10, 5], 'plume_light')
    for s in (1, -1):
        for k in range(3):
            plan(m, 'cou', s * (9 + k * 0.4), 40 + k, -22 + k * 3, 6, 10, 'criniere', 'east' if s > 0 else 'west',
                 pivot=P(s, 9, 50, -20 + k * 3), rotation=[0, 0, s * (14 + k * 6)])
    for k in range(5):
        plan(m, 'cou', 0, 56.5 - k * 0.3, -31 + k * 3.5, 5, 7 - k * 0.6, 'plume_torn', 'east',
             pivot=[0, 57, -29 + k * 3.5], rotation=[-60, 0, 0])               # criniere le long du cou
    m.bone('cou2', 'cou', [0, 54, -30], [-22, 0, 0])
    m.cube('cou2', [-3.1, 50.9, -43], [6.2, 6.2, 14], 'plume_light')
    for k in range(4):
        plan(m, 'cou2', 0, 56.1, -43 + k * 3.4, 4.5, 5.5 - k * 0.5, 'plume_torn', 'east',
             pivot=[0, 56.5, -41 + k * 3.4], rotation=[-60, 0, 0])

    # ------------------------------------------------------------------ tete : face nue jaune, bec fin et crochu, cornes, crete
    m.bone('tete', 'cou2', [0, 54, -42], [-34, 0, 0])
    h = 'tete'
    m.cube(h, [-4.6, 50.4, -51], [9.2, 8.4, 10], 'plume_light')           # crane emplume (nuque hirsute)
    m.cube(h, [-4.2, 50.8, -53.4], [8.4, 6.4, 3.2], 'peau_vautour')       # face nue
    m.segment(h, [0, 54.2, -53], [0, -0.12, -1], 9, 3.2, 3.6, 'bec')
    m.horn(h, [0, 53.6, -61.6], [0, -1, -0.5], 4.2, 2.8, 'bec_dark', bend=(0, -0.2, 0.5), parts=3)
    m.cube(h, [-1.2, 55.4, -58], [2.4, 0.8, 2], 'bec_dark')               # narines
    for k in range(4):
        plan(m, h, -4 + k * 2.6, 50.5 + (k % 2), -40.6, 2.6, 7, 'criniere', 'south',
             pivot=[0, 57, -40.6], rotation=[-35, 0, 0])                   # plumes hirsutes de la nuque
    for s in (1, -1):
        box(m, h, s, 4.15, 54.2, -52.6, 0.4, 1.4, 2.4, 'peau_vautour')     # pli de peau sous l'oeil
        m.horn(h, P(s, 3.6, 57.6, -46), [s * 0.75, 0.55, 0.85], 24, 3.8, 'corne_gv', bend=(s * 0.08, -0.42, -0.32), parts=6)
    # oeil droit fixe ; l'oeil gauche peut manquer
    box(m, h, -1, 4.2, 55.4, -50.8, 0.6, 1.6, 2.0, 'eye_red')
    m.bone('oeil_l', h, [4.4, 56, -50])
    m.cube('oeil_l', [4.2, 55.4, -50.8], [0.6, 1.6, 2.0], 'eye_red')
    m.bone('orbite_l', h, [4.4, 56, -50])
    m.cube('orbite_l', [4.25, 55.1, -51.1], [0.6, 2.2, 2.6], 'orbite')
    m.cube('orbite_l', [4.9, 52.4, -51.6], [0.05, 7, 3.4], 'balafre', faces=['east'])
    m.bone('balafres', h, [0, 54, -48])
    m.cube('balafres', [-4.75, 51, -50], [0.05, 6, 7], 'balafre', faces=['west'])
    m.cube('balafres', [-1.62, 54, -60], [0.05, 3, 6], 'balafre', faces=['west'])
    # crete osseuse
    for k, z in enumerate((-50, -47, -44, -41.5)):
        m.horn(h, [0, 58.6, z], [0, 1, 0.55], 6 - k * 1.1, 2.0 - k * 0.25, 'bone_old', bend=(0, -0.1, 0.25), parts=2)
    m.bone('bec_bas', h, [0, 51.4, -51])
    m.cube('bec_bas', [-1.5, 50.0, -59.5], [3, 1.6, 8.5], 'bec')
    m.bone('casque_mili', h, [0, 58, -48])
    m.cube('casque_mili', [-5, 58.4, -52], [10, 1.6, 11], 'rust')
    m.cube('casque_mili', [-0.6, 59.8, -53], [1.2, 2, 10], 'iron_dark')
    for s in (1, -1):
        box(m, 'casque_mili', s, 4.8, 54, -52, 0.8, 5, 6, 'rust')

    # ------------------------------------------------------------------ ailes, queue
    for s in (1, -1):
        ailes(m, s, P(s, 8.5, 56, -10))
    m.bone('queue', c, [0, 46, 19], [-12, 0, 0])
    for k in range(7):
        m.cube('queue', [-3.5, 45.5 + k * 0.05, 18], [7, 0.01, 22], 'plume_torn', faces=['up'],
               pivot=[0, 45.5, 19], rotation=[0, -33 + k * 11, 0])
    m.cube('queue', [-7, 44, 16], [14, 4, 7], 'plume')

    # ------------------------------------------------------------------ pattes : tarses ecailleux, grandes serres crochues
    for s in (1, -1):
        ci, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(ci, c, P(s, 7, 42, 4), [14, 0, 0])
        m.bone(ti, ci, P(s, 7.5, 29, 4), [-10, 0, 0])
        m.bone(pi, ti, P(s, 7.5, 3, 4))
        m.mirror_group('gpatte')
        box(m, ci, s, 3.5, 28, 0, 8.5, 15, 10, 'plume')                     # culotte de plumes
        plan(m, ci, s * 12.05, 23, 0, 10, 6, 'criniere', 'east' if s > 0 else 'west')
        box(m, ti, s, 6, 2, 2.6, 3.2, 27, 3.2, 'bec_dark')
        box(m, pi, s, 4.5, 0, 0, 6, 3, 6, 'bec_dark')
        for dx, L in ((-2.6, 8), (0, 9.5), (2.6, 8)):
            end = m.horn(pi, P(s, 7.5 + dx, 1.4, 1), [s * dx * 0.08, -0.05, -1], L, 2.2, 'bec_dark', parts=3)
            m.horn(pi, end, [0, -0.6, -1], 4.5, 1.6, 'claw', bend=(0, -0.9, 0.5), parts=3)
        end = m.horn(pi, P(s, 7.5, 1.4, 5), [0, -0.05, 1], 5, 2, 'bec_dark', parts=2)
        m.horn(pi, end, [0, -0.6, 1], 3.6, 1.5, 'claw', bend=(0, -0.9, -0.5), parts=2)
        m.mirror_group(None)
    descendre(m, -10)
    m.bone('serres', 'root', [0, 0, 0])   # la proie est tenue ici en vol

    plateforme(m)
    return m


def plateforme(m):
    """Le plancher commun et les 4 amenagements."""
    Y = PONT
    m.bone('plateforme', 'root', [0, Y, 4])
    p = 'plateforme'
    m.cube(p, [-16, Y - 2, -10], [32, 2, 36], 'wood')
    for z in (-10.4, 7.6, 25.4):
        m.cube(p, [-17, Y - 3.4, z], [34, 1.6, 1.6], 'wood_pole')           # traverses
    for x in (-15.6, 13.6):
        m.cube(p, [x, Y - 3.6, -10.6], [2, 1.6, 37], 'wood_pole')
    for x in (-12, 12):
        m.cube(p, [x - 0.6, Y - 10, -2], [1.2, 8, 1.2], 'rope')            # cordes vers le harnais
        m.cube(p, [x - 0.6, Y - 10, 18], [1.2, 8, 1.2], 'rope')

    # 1. tour d'observation
    t = 'plat_tour'
    m.bone(t, 'root', [0, Y, 4])
    for x in (-5.5, 4.5):
        for z in (2.5, 12.5):
            m.cube(t, [x, Y, z], [1.4, 28, 1.4], 'wood_pole')
    for y in (Y + 8, Y + 18):
        for s in (1, -1):
            m.segment(t, [s * 5.2, y, 3], [0, 1, 1.1], 13, 0.8, 0.8, 'wood_pole')
            m.segment(t, [-5, y, s * 5 + 8], [1.1, 1, 0], 13, 0.8, 0.8, 'wood_pole')
    m.cube(t, [-7, Y + 26, 1], [14, 2, 14], 'wood')
    for x in range(-7, 7, 3):
        for z in (1, 14):
            m.cube(t, [x, Y + 28, z], [1.6, 4 + (x % 2), 1], 'wood')
    for z in range(1, 15, 3):
        for x in (-7, 6):
            m.cube(t, [x, Y + 28, z], [1, 4, 1.6], 'wood')
    for x in (-6, 6):
        m.horn(t, [x, Y + 32, 2], [0, 1, 0], 4, 1.2, 'bone_old', parts=2)
    m.segment(t, [6, Y + 28, 14], [0, 1, 0.05], 18, 0.8, 0.8, 'wood_pole')    # banniere
    plan(m, t, 6.2, Y + 36, 14.6, 7, 9, 'cloth_torn', 'east')
    for y in range(Y + 2, Y + 26, 3):
        m.cube(t, [-3, y, 14.2], [6, 0.8, 0.8], 'wood_pole')                 # echelle
    m.cube(t, [-3.5, Y, 14], [0.8, 26, 0.8], 'wood_pole')
    m.cube(t, [2.7, Y, 14], [0.8, 26, 0.8], 'wood_pole')
    m.horn(t, [7, Y + 30, 8], [1, 0.3, 0], 4, 1.4, 'bone_old', bend=(0, 0.3, 0), parts=3)   # cor d'alarme
    plan(m, t, -7.05, Y + 18, 1, 14, 8, 'cloth_torn', 'west')                   # toile pare-soleil

    # 2. fortification et place du general
    f = 'plat_fort'
    m.bone(f, 'root', [0, Y, 4])
    for s in (1, -1):
        m.cube(f, [s * 15.5 - 0.5, Y, -10], [1, 7, 36], 'wood')                # murs lateraux
        for z in range(-10, 26, 4):
            m.horn(f, [s * 15.5, Y + 7, z + 1], [0, 1, 0], 3, 1.6, 'wood_pole', parts=1)
        for z in (-6, 6, 18):
            box(m, f, s, 16, Y + 1, z, 0.6, 5, 6, 'rust')                   # plaques de fer
    m.cube(f, [-16, Y, -10.5], [32, 4.5, 1], 'wood')                         # parapet avant (bas, pour tirer)
    for x in range(-15, 16, 4):
        m.horn(f, [x + 1, Y + 4.5, -10], [0, 0.6, -1], 3, 1.2, 'iron_dark', parts=1)
    m.cube(f, [-16, Y, 25.5], [32, 9, 1], 'wood')
    for x in range(-15, 16, 4):
        m.horn(f, [x + 1, Y + 9, 26], [0, 1, 0], 3, 1.6, 'wood_pole', parts=1)
    m.cube(f, [-6, Y, 5], [12, 2, 11], 'wood_pole')                         # estrade
    m.cube(f, [-6.4, Y + 1.9, 4.6], [12.8, 0.3, 11.8], 'cloth')
    m.cube(f, [-5, Y + 2, 15], [10, 12, 2], 'wood')                         # dossier du siege de commandement
    m.cube(f, [-5.4, Y + 13, 14.6], [10.8, 1.2, 2.8], 'gold')
    for s in (1, -1):
        m.horn(f, P(s, 4.5, Y + 14, 16), [s * 0.6, 1, 0.2], 6, 1.8, 'bone_old', bend=(s * 0.2, -0.2, 0), parts=3)
        m.segment(f, P(s, 13, Y, 22), [0, 1, 0], 26, 1, 1, 'wood_pole')      # bannieres
        m.cube(f, [s * 13 - 0.4, Y + 25.5, 17.5], [0.8, 0.8, 5], 'wood_pole')
        plan(m, f, s * 13, Y + 13, 17.6, 4.8, 12, 'banner', 'east')

    # 3. logistique : tonneaux de poudre, caisses, grue
    lg = 'plat_logi'
    m.bone(lg, 'root', [0, Y, 4])
    for (x, z) in ((-15, 14), (-8.5, 14), (-15, 20), (-8.5, 20)):
        tonneau(m, lg, x, Y, z)
    tonneau(m, lg, -14, Y + 8, 16.5, couche=True)
    for (x, z, sz) in ((3, 18, 8), (11, 18, 5), (3, 11, 6)):
        m.cube(lg, [x, Y, z], [sz, sz, sz], 'wood')
        m.cube(lg, [x - 0.1, Y + sz / 2 - 0.4, z - 0.1], [sz + 0.2, 0.8, sz + 0.2], 'rope')
    m.cube(lg, [-16, Y, -9.5], [32, 2, 1], 'wood_pole')                     # garde-corps bas
    for s in (1, -1):
        m.cube(lg, [s * 15.5 - 0.5, Y, -10], [1, 2, 36], 'wood_pole')
    m.cube(lg, [10.5, Y, -6], [3, 26, 3], 'wood_pole')                       # mat de la grue
    m.segment(lg, [10, Y, 2], [0.1, 1, -0.4], 20, 1.2, 1.2, 'wood_pole')    # jambe de force
    m.segment(lg, [9, Y + 24, -4.5], [1, 0.22, 0], 26, 2, 2, 'wood_pole')   # fleche
    m.segment(lg, [12, Y + 26, -4.5], [1, -0.1, 0], 22, 0.5, 0.5, 'rope')
    m.cube(lg, [34, Y + 14, -5], [0.6, 15, 0.6], 'rope')                     # filin
    m.horn(lg, [34.3, Y + 14, -4.7], [0, -1, 0.4], 3, 1, 'iron_dark', bend=(0, 0.4, -0.6), parts=2)
    tonneau(m, lg, 31.3, Y + 5, -7.7)
    m.cube(lg, [8.5, Y + 3, -7.5], [4, 4, 0.8], 'wood')                      # treuil
    m.cube(lg, [9, Y + 4, -8.6], [3, 2, 1], 'rope')

    # 4. militaire : deux balistes, ratelier de carreaux, boucliers
    mi = 'plat_mili'
    m.bone(mi, 'root', [0, Y, 4])
    for s in (1, -1):
        x = s * 9
        m.cube(mi, [x - 1.5, Y, -6], [3, 7, 3], 'wood_pole')                  # pivot
        m.cube(mi, [x - 1.6, Y + 7, -14], [3.2, 2.4, 16], 'wood')              # fut
        m.cube(mi, [x - 0.4, Y + 9.4, -16], [0.8, 0.8, 17], 'wood_pole')       # carreau
        m.horn(mi, [x, Y + 9.8, -16], [0, 0, -1], 2.4, 1.6, 'iron_dark', parts=2)
        for t2 in (1, -1):
            end = m.horn(mi, [x + t2 * 1.4, Y + 8.2, -12.6], [t2, 0, 0.32], 9, 1.6, 'wood_pole', bend=(0, 0, 0.12), parts=3)
            m.polyline(mi, [end, [x, Y + 8.3, -3.2]], 0.3, 0.3, 'rope')
        m.cube(mi, [x - 2.2, Y + 7.4, -4], [4.4, 3, 3], 'iron_dark')             # treuil d'armement
        box(m, mi, 1, 15.6 if s > 0 else -16.2, Y, -10, 0.6, 6, 36, 'wood')    # bastingage
        for z in (-2, 8, 18):
            m.cube(mi, [s * 16.2 - 0.3, Y + 1, z], [0.6, 7, 7], 'wood')          # boucliers ronds
            m.cube(mi, [s * 16.5 - 0.3, Y + 3.5, z + 2.5], [0.6, 2, 2], 'iron_dark')
    m.cube(mi, [-4, Y, 12], [8, 3, 6], 'wood')                                # ratelier de carreaux
    for k in range(4):
        m.cube(mi, [-3.2 + k * 2, Y + 3, 10], [0.7, 0.7, 10], 'wood_pole')
    m.segment(mi, [0, Y, 24], [0, 1, 0], 24, 1, 1, 'wood_pole')
    plan(m, mi, 0, Y + 12, 24.4, 8, 11, 'banner', 'east')
    return m


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
