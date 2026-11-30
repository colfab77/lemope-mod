"""La tribu des rats : un meme corps de rat bipede, voute, et un equipement par classe.

Unites : pixels Minecraft (16 = un bloc). Sol a y = 0, l'avant vers -Z.
Cote +1 = os '_l', cote -1 = os '_r' (la main droite tient l'arme principale).
Classes : soldat, assassin, chaman, chef, mousquetaire.
"""
import commun  # noqa: F401
from geo import Model
from dragon import box, P

CLASSES = ['soldat', 'assassin', 'chaman', 'chef', 'mousquetaire', 'general']


def cote(s):
    return 'l' if s > 0 else 'r'


def plan(m, bone, x, y, z, sx, sy, mat='cloth_torn', face='north', **kw):
    """Plan vertical (pagne, cape...) : une seule face."""
    if face in ('north', 'south'):
        return m.cube(bone, [x, y, z], [sx, sy, 0], mat, faces=[face], **kw)
    return m.cube(bone, [x, y, z], [0, sy, sx], mat, faces=[face], **kw)


def corps(m, classe):
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 10, 1])
    b = 'bassin'
    m.cube(b, [-3.5, 8, -2], [7, 5, 6], 'fur')
    m.cube(b, [-3, 7.4, -1.5], [6, 1, 5], 'fur_dark')
    # queue nue, longue, qui traine
    m.bone('queue1', b, [0, 9.5, 3.8], [34, 18, 0])
    m.cube('queue1', [-0.9, 8.6, 3.8], [1.8, 1.8, 6], 'tail')
    m.bone('queue2', 'queue1', [0, 9.5, 9.6], [-18, 22, 0])
    m.cube('queue2', [-0.65, 8.85, 9.4], [1.3, 1.3, 6], 'tail')
    m.bone('queue3', 'queue2', [0, 9.5, 15.2], [-12, 26, 0])
    m.cube('queue3', [-0.4, 9.1, 15], [0.8, 0.8, 6], 'tail')

    # ------------------------------------------------------------------ jambes de rongeur (digitigrades)
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, 2.6, 10, 0.5), [-28, 0, s * -4])
        m.bone(t, c, P(s, 2.9, 5.6, 0.6), [52, 0, 0])
        m.bone(p, t, P(s, 2.9, 1.6, 0.4), [-24, 0, s * 4])
        m.mirror_group('jambe')
        box(m, c, s, 1.2, 5, -2.2, 3.4, 6, 4.8, 'fur')          # cuisse epaisse
        box(m, t, s, 2, 1.4, -0.6, 1.8, 4.6, 2, 'fur')
        box(m, p, s, 1.8, 0, -4.4, 2.2, 1.4, 5.2, 'skin')        # long pied rose
        for k, dx in enumerate((-0.7, 0, 0.7)):
            m.horn(p, P(s, 2.9 + dx, 0.6, -4.4), [0, -0.2, -1], 1.4, 0.5, 'claw', parts=1)
        m.mirror_group(None)

    # ------------------------------------------------------------------ torse voute
    m.bone('torse', b, [0, 12, 1], [-30, 0, 0])
    t = 'torse'
    m.cube(t, [-3.6, 12, -2.2], [7.2, 7.5, 6], 'fur')
    m.cube(t, [-3.2, 12.5, -2.5], [6.4, 6, 0.4], 'fur_light')     # ventre
    m.cube(t, [-3, 15, 3.6], [6, 4.5, 1.2], 'fur')                # bosse du dos
    m.cube(t, [-2.6, 19.3, -1.6], [5.2, 1.6, 4.4], 'fur_dark')    # epaules

    # ------------------------------------------------------------------ cou et tete
    m.bone('cou', t, [0, 19.5, 0.4], [14, 0, 0])
    m.cube('cou', [-2, 19, -1.6], [4, 2.6, 3.4], 'fur')
    m.bone('tete', 'cou', [0, 21, -0.8], [16, 0, 0])
    h = 'tete'
    m.cube(h, [-2.4, 19.6, -5], [4.8, 4.2, 4.8], 'fur')            # crane
    m.cube(h, [-1.7, 19.8, -8.6], [3.4, 2.9, 3.8], 'fur')          # museau
    m.cube(h, [-1.15, 19.75, -10.4], [2.3, 2.1, 1.9], 'fur_light')    # bout du museau
    m.cube(h, [-0.7, 21.0, -10.9], [1.4, 1, 0.7], 'nose')
    m.cube(h, [-0.6, 18.9, -10.2], [1.2, 1.0, 0.4], 'teeth')          # incisives
    for s in (1, -1):
        m.mirror_group('yeux')
        box(m, h, s, 1.6, 21.9, -5.3, 1.1, 0.9, 1.3, 'eye_red')
        box(m, h, s, 1.3, 22.8, -5.6, 1.5, 0.6, 1.6, 'fur_dark')   # sourcil
        m.mirror_group('moustache')
        for k, (dy, dz) in enumerate(((0.3, 0), (-0.4, 0.4))):
            m.segment(h, P(s, 1.2, 20.6 + dy, -9.6 + dz), [s * 1, 0.05 - k * 0.15, 0.35], 3.2, 0.3, 0.3, 'whisker')
        m.mirror_group(None)
        o = 'oreille_' + cote(s)
        m.bone(o, h, P(s, 1.6, 23.4, -2.6), [-10, s * 20, s * -30])
        m.mirror_group('oreille')
        box(m, o, s, 0.6, 23.2, -3, 3.2, 3.4, 0.5, 'ear')
        m.mirror_group(None)
    m.bone('machoire', h, [0, 20, -4.6])
    m.cube('machoire', [-1.2, 18.9, -9.9], [2.4, 1.1, 5.2], 'fur_light')

    # ------------------------------------------------------------------ bras longs (il court a quatre pattes)
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, 3.8, 18.5, 0.6), [18, 0, s * -10])
        m.bone(f, a, P(s, 4.6, 13.6, 0.6), [42, 0, s * 6])
        m.bone(mn, f, P(s, 4.6, 9.4, 0.6), [0, 0, 0])
        m.mirror_group('bras')
        box(m, a, s, 3.5, 13.2, -0.6, 2.3, 6, 2.4, 'fur')
        box(m, f, s, 3.7, 9.4, -0.4, 2, 4.6, 2, 'fur')
        box(m, mn, s, 3.5, 7.6, -0.7, 2.2, 1.9, 2.6, 'skin')
        for dz in (-0.5, 0.3, 1.1):
            m.horn(mn, P(s, 4.6, 7.8, dz), [0, -1, -0.4], 1.1, 0.45, 'claw', parts=1)
        m.mirror_group(None)
    # bones vides pour les armes (dans les poings, l'arme part vers l'avant)
    m.bone('arme', 'main_r', [-4.6, 8.4, 0.6])
    m.bone('arme_g', 'main_l', [4.6, 8.4, 0.6])


def vetements_de_base(m, longs=False):
    b, t = 'bassin', 'torse'
    # ceinture de corde et pagne dechire
    m.cube(b, [-3.8, 11, -2.3], [7.6, 1.2, 6.6], 'rope')
    plan(m, b, -2.8, 6 if longs else 7.5, -2.35, 5.6, 4.6 if not longs else 6, 'cloth_torn', 'north')
    plan(m, b, -3, 6.5 if longs else 7.8, 4.35, 6, 4.2 if not longs else 5.6, 'cloth_torn', 'south')
    # petite bourse
    m.cube(b, [2.6, 9, -2.8], [1.6, 1.8, 1.4], 'leather')
    # bandages sur l'avant-bras gauche et la cheville droite
    m.cube('avbras_l', [3.6, 10.6, -0.5], [2.2, 2, 2.2], 'bandage')
    m.cube('tibia_r', [-3.9, 2.6, -0.7], [2, 1.4, 2.2], 'bandage')
    # haillon sur le torse
    m.cube(t, [-3.8, 14, -2.6], [7.6, 5.4, 0.6], 'cloth')
    plan(m, t, -3.8, 11.6, -2.65, 7.6, 2.6, 'cloth_torn', 'north')
    m.cube(t, [-3.8, 14, 3.8], [7.6, 5.6, 0.5], 'cloth')
    m.segment(t, [-3.4, 19.4, -2.7], [0.6, -1, 0], 7.5, 0.8, 0.5, 'leather')  # bandouliere


def kit_soldat(m):
    vetements_de_base(m)
    h = 'tete'
    # casque rouille enfonce entre les oreilles, protege-nez
    m.cube(h, [-2.7, 23, -5.3], [5.4, 1.6, 5.2], 'rust')
    m.cube(h, [-2.8, 22.2, -5.5], [5.6, 0.9, 5.6], 'iron_dark')
    m.cube(h, [-0.4, 20.6, -5.9], [0.8, 2.6, 0.6], 'rust')
    m.horn(h, [0, 24.5, -3], [0, 1, 0.3], 1.8, 0.9, 'rust', parts=1)
    # epauliere gauche
    m.cube('bras_l', [3, 17.2, -1.1], [3.2, 1.8, 3.4], 'rust')
    m.cube('bras_l', [3.2, 16.2, -1], [2.8, 1, 3.2], 'leather')
    # epee courte ebrechee
    a = 'arme'
    m.cube(a, [-5.1, 7.6, -1.6], [1, 1.6, 3.2], 'leather')           # poignee (dans le poing)
    m.cube(a, [-5.6, 7.4, -2.6], [2, 2, 0.6], 'iron_dark')            # garde
    m.cube(a, [-4.9, 7.8, -10.4], [0.6, 1.4, 7.8], 'blade_rust')       # lame
    m.cube(a, [-4.9, 8.0, -11.2], [0.6, 0.9, 0.8], 'blade_rust')
    # bouclier rond en planches, cercle de fer, bosse
    g = 'arme_g'
    m.cube(g, [6.1, 5.4, -3.4], [0.8, 6, 8], 'wood')
    m.cube(g, [6.1, 4.4, -2.4], [0.8, 8, 6], 'wood')
    m.cube(g, [6.0, 4.2, -1.6], [0.9, 0.6, 4.4], 'rust')
    m.cube(g, [6.0, 12.0, -1.6], [0.9, 0.6, 4.4], 'rust')
    m.cube(g, [6.0, 6.2, -3.6], [0.9, 4.4, 0.6], 'rust')
    m.cube(g, [6.0, 6.2, 4.2], [0.9, 4.4, 0.6], 'rust')
    for (y, z) in ((4.6, -3), (4.6, 3.6), (11.4, -3), (11.4, 3.6)):
        m.cube(g, [6.0, y, z], [0.9, 1.0, 0.6], 'rust', pivot=[6.4, y + 0.5, z + 0.3], rotation=[45, 0, 0])
    m.cube(g, [6.8, 7.4, -0.4], [0.9, 2, 2], 'iron_dark')
    m.cube(g, [6.8, 4.6, -0.2], [0.2, 2.4, 1.2], 'bone_old')           # trophee accroche
    m.cube(g, [5.3, 7.8, 0], [0.8, 1.2, 1.2], 'leather')


def kit_assassin(m):
    b, t, h = 'bassin', 'torse', 'tete'
    m.cube(b, [-3.8, 11, -2.3], [7.6, 1.2, 6.6], 'leather')
    plan(m, b, -2.4, 6.4, -2.35, 4.8, 5.2, 'cloth_torn', 'north')
    plan(m, b, -2.6, 6.8, 4.35, 5.2, 4.8, 'cloth_torn', 'south')
    for y in (10.4, 13.4):
        m.cube('avbras_l', [3.6, y - 1, -0.5], [2.2, 1.4, 2.2], 'cloth_dark')
        m.cube('avbras_r', [-5.8, y - 1, -0.5], [2.2, 1.4, 2.2], 'cloth_dark')
    m.cube('tibia_l', [1.9, 2.4, -0.7], [2, 2.6, 2.2], 'cloth_dark')
    m.cube('tibia_r', [-3.9, 2.4, -0.7], [2, 2.6, 2.2], 'cloth_dark')
    m.cube(t, [-3.8, 12.2, -2.6], [7.6, 7.2, 0.6], 'cloth_dark')
    m.cube(t, [-3.8, 12.2, 3.8], [7.6, 7.2, 0.5], 'cloth_dark')
    # sangles croisees et couteaux de lancer
    m.segment(t, [-3.4, 19.4, -2.8], [0.65, -1, 0], 8, 0.7, 0.4, 'leather')
    m.segment(t, [3.4, 19.4, -2.8], [-0.65, -1, 0], 8, 0.7, 0.4, 'leather')
    for k in range(3):
        m.cube(t, [-1.6 + k * 1.2, 15.6 + k * 0.2, -3.2], [0.5, 2, 0.4], 'blade_rust')
    # capuche qui laisse passer les oreilles, foulard sur le museau
    m.cube(h, [-2.8, 19.6, -5.6], [5.6, 4.6, 5.6], 'cloth')
    m.cube(h, [-2.4, 23.6, -4.8], [4.8, 1, 4.2], 'cloth')
    plan(m, 'cou', -2.6, 15, 2.4, 5.2, 5, 'cloth_torn', 'south', pivot=[0, 20, 2.4], rotation=[14, 0, 0])
    m.cube(h, [-1.8, 19.6, -8.6], [3.6, 2.2, 3.6], 'cloth_dark')
    plan(m, h, -1.6, 17.8, -8.65, 3.2, 2, 'cloth_torn', 'north')
    # deux dagues courbes (la gauche tenue a l'envers, lame vers l'arriere)
    a = 'arme'
    m.cube(a, [-5, 7.7, -1.2], [0.9, 1.4, 2.6], 'leather')
    m.cube(a, [-5.4, 7.6, -1.8], [1.6, 1.6, 0.5], 'brass')
    m.segment(a, [-4.55, 8.4, -1.8], [0, 0.12, -1], 4.5, 0.5, 1.2, 'blade_rust')
    m.segment(a, [-4.55, 8.95, -6.1], [0, 0.5, -1], 1.6, 0.5, 0.7, 'blade_rust')
    g = 'arme_g'
    m.cube(g, [4.1, 7.7, -1.2], [0.9, 1.4, 2.6], 'leather')
    m.cube(g, [3.8, 7.6, 1.2], [1.6, 1.6, 0.5], 'brass')
    m.segment(g, [4.55, 8.4, 1.7], [0, 0.1, 1], 4, 0.5, 1.2, 'blade_rust')


def kit_chaman(m):
    b, t, h = 'bassin', 'torse', 'tete'
    vetements_de_base(m, longs=True)
    # robe en lambeaux qui traine
    for s in (1, -1):
        plan(m, b, s * 3.7, 3.4, -2, 6, 8, 'cloth_torn', 'east' if s > 0 else 'west')
    plan(m, b, -3.4, 3, 4.4, 6.8, 9, 'cloth_torn', 'south')
    # capuche ouverte, cornes de chevre attachees, os et grigris
    m.cube(h, [-2.7, 21.4, -4.6], [5.4, 3.2, 4.8], 'cloth')
    plan(m, 'cou', -3, 14.5, 2.6, 6, 6.5, 'cloth_torn', 'south', pivot=[0, 20, 2.6], rotation=[18, 0, 0])
    for s in (1, -1):
        m.horn(h, P(s, 1.6, 24, -3), [s * 0.5, 1, 0.6], 4.5, 1.1, 'bone_old', bend=(s * 0.25, -0.3, 0.2), parts=3)
    # collier de dents et pierre verte qui luit
    m.cube(t, [-3.2, 18.8, -2.9], [6.4, 0.6, 0.6], 'rope')
    for k in range(5):
        m.cube(t, [-2.6 + k * 1.15, 17.4, -3.1], [0.5, 1.4, 0.4], 'bone_old')
    m.cube(t, [-0.7, 15.8, -3.3], [1.4, 1.6, 0.6], 'crystal')
    # marques peintes qui luisent sur le front et les bras
    m.cube(h, [-0.3, 23.4, -5.1], [0.6, 0.5, 0.2], 'rune_green')
    m.cube('bras_l', [5.85, 15, 0], [0.2, 2.4, 0.6], 'rune_green')
    m.cube('bras_r', [-6.05, 15, 0], [0.2, 2.4, 0.6], 'rune_green')
    # baton tordu : crane de bete, cristal vert, plumes et osselets
    a = 'arme'
    pole = [-4.6, 0.5, 0.2]
    m.segment(a, pole, [0, 1, 0.04], 22, 1, 1, 'wood_pole')
    m.segment(a, [-4.6, 22, 1.2], [0.4, 1, -0.6], 3.4, 0.9, 0.9, 'wood_pole')
    m.segment(a, [-4.6, 22, 1.2], [-0.4, 1, 0.6], 3.4, 0.9, 0.9, 'wood_pole')
    m.cube(a, [-5.8, 21.6, -0.8], [2.4, 2.2, 3], 'bone_old')            # crane de rongeur
    m.cube(a, [-5.4, 21.6, -2.4], [1.6, 1.4, 1.8], 'bone_old')
    m.cube(a, [-5.65, 22.6, -0.9], [0.6, 0.6, 0.2], 'crystal')            # yeux du crane
    m.cube(a, [-4.15, 22.6, -0.9], [0.6, 0.6, 0.2], 'crystal')
    m.cube(a, [-5.5, 24.2, -0.1], [1.8, 2.6, 1.8], 'crystal', pivot=[-4.6, 25, 0.8], rotation=[0, 45, 0])
    m.cube(a, [-5.0, 19.6, -0.4], [0.8, 2.2, 0.4], 'rope')
    for k, (dx, dz) in enumerate(((-1.2, 0.2), (1.2, 0.6))):
        m.cube(a, [-4.6 + dx - 0.25, 17.4 - k, dz], [0.5, 2.4, 0.4], 'rope')
        m.cube(a, [-4.6 + dx - 0.4, 15.8 - k, dz - 0.1], [0.8, 1.4, 0.6], 'bone_old')
    plan(m, a, -4.6, 16.4, -0.2, 1.4, 3.2, 'feather', 'east', pivot=[-4.6, 19, 0.2], rotation=[0, 0, 18])
    # sac de grigris dans la main gauche
    m.cube('arme_g', [3.7, 5.8, -0.4], [1.8, 2.2, 1.8], 'leather')
    m.cube('arme_g', [4.2, 5.4, 0.1], [0.8, 0.5, 0.8], 'crystal')


def kit_chef(m):
    b, t, h = 'bassin', 'torse', 'tete'
    vetements_de_base(m)
    # armure de plaques recuperees, sangles de cuir
    m.cube(t, [-4, 13.4, -3.0], [8, 6.4, 1], 'rust')
    m.cube(t, [-3.6, 14.4, -3.2], [7.2, 0.8, 0.3], 'iron_dark')
    m.cube(t, [-3.8, 13.2, 3.9], [7.6, 6.6, 0.8], 'rust')
    m.cube(t, [-0.6, 16, -3.6], [1.2, 2.4, 0.6], 'bone_old')                 # crane-trophee
    for s in (1, -1):
        bb = 'bras_' + cote(s)
        m.mirror_group('epauliere')
        box(m, bb, s, 2.8, 16.8, -1.5, 3.6, 2.4, 4.2, 'rust')
        box(m, bb, s, 3, 15.8, -1.3, 3.2, 1.2, 3.8, 'iron_dark')
        m.horn(bb, P(s, 4.8, 19, 0.6), [s * 0.3, 1, 0], 3, 1.1, 'bone_old', parts=2)
        m.horn(bb, P(s, 6.2, 18, 0.6), [s * 1, 0.6, 0], 2.4, 0.9, 'bone_old', parts=2)
        m.mirror_group(None)
        box(m, 'cuisse_' + cote(s), s, 1, 7.4, -2.5, 3.8, 3, 0.6, 'rust')
    # casque a cornes, crete de crins
    m.cube(h, [-2.8, 22.6, -5.5], [5.6, 2.2, 5.6], 'rust')
    m.cube(h, [-2.9, 22.1, -5.7], [5.8, 0.8, 5.9], 'iron_dark')
    m.cube(h, [-2.9, 20.4, -5.8], [1, 2, 3.6], 'rust')
    m.cube(h, [1.9, 20.4, -5.8], [1, 2, 3.6], 'rust')
    for s in (1, -1):
        m.horn(h, P(s, 2.6, 23.6, -3), [s * 1, 0.7, 0.4], 6, 1.5, 'bone_old', bend=(s * -0.15, -0.35, 0.1), parts=4)
    for k, z in enumerate((-4.4, -3, -1.6)):
        m.cube(h, [-0.4, 24.6, z], [0.8, 1.8 - k * 0.3, 1.2], 'cloth_dark')
    plan(m, h, 0, 21.4, -0.6, 4, 3.4, 'cloth_torn', 'east', pivot=[0, 25, -0.6], rotation=[30, 0, 0])
    # cape dechiree
    plan(m, t, -3.6, 6.2, 4.75, 7.2, 13.2, 'cloth_torn', 'south', pivot=[0, 19.5, 4.75], rotation=[8, 0, 0])
    m.cube(t, [-3.8, 18.8, 4.2], [7.6, 1, 1], 'cloth_dark')
    # naginata : longue hampe, lame courbe a dos epais, pompons
    a = 'arme'
    m.segment(a, [-4.6, 8.4, 9], [0, 0.03, -1], 25, 1, 1, 'wood_pole')
    for z in (-2, 3, 6.5):
        m.cube(a, [-5.2, 7.8, z], [1.2, 1.2, 0.8], 'leather')
    m.cube(a, [-5.3, 7.7, -16.6], [1.4, 1.4, 1.2], 'brass')                 # virole
    m.cube(a, [-5.6, 7.4, -17.2], [2, 2, 0.6], 'iron_dark')                 # garde
    m.segment(a, [-4.6, 8.4, -17], [0, 0.1, -1], 4, 0.6, 2.2, 'blade_rust')
    m.segment(a, [-4.6, 8.8, -20.6], [0, 0.32, -1], 3.4, 0.6, 2.0, 'blade_rust')
    m.segment(a, [-4.6, 9.9, -23.8], [0, 0.7, -1], 2.4, 0.6, 1.4, 'blade_rust')
    m.cube(a, [-4.85, 9.4, -19], [0.5, 1.4, 1.2], 'cloth_dark')             # chiffon noue
    plan(m, a, -4.6, 5.4, -19.4, 1.4, 3, 'cloth_torn', 'east')
    m.cube(a, [-5.1, 8, 9.6], [1, 1, 1.2], 'iron_dark')                     # talon
    # une main libre griffue, un bracelet de dents
    m.cube('avbras_l', [3.5, 9.8, -0.6], [2.4, 1, 2.4], 'rope')
    for dz in (-0.4, 0.8):
        m.cube('avbras_l', [5.8, 9.4, dz], [0.4, 1.2, 0.5], 'bone_old')


def kit_general(m):
    """General : armure lourde et propre, epaulieres a serres de rapace, casque a cornes, marteau de guerre."""
    b, t, h = 'bassin', 'torse', 'tete'
    # les oreilles passent sous le casque ; l'oeil gauche a son propre os (il peut manquer)
    for s in (1, -1):
        m.by_name['oreille_' + cote(s)].cubes = []
    yeux = [c for c in m.by_name[h].cubes if c.mat == 'eye_red' and c.origin[0] > 0]
    m.bone('oeil_l', h, [2.1, 22.3, -4.7])
    for c in yeux:
        m.by_name[h].cubes.remove(c)
        m.by_name['oeil_l'].cubes.append(c)
    m.bone('orbite_l', h, [2.1, 22.3, -4.7])
    m.cube('orbite_l', [1.55, 21.8, -5.42], [1.25, 1.1, 1.5], 'orbite')
    m.cube('orbite_l', [2.0, 20.6, -5.5], [0.9, 3.4, 0.3], 'balafre')
    # balafres (os qu'on montre ou cache selon le rat)
    m.bone('balafres', h, [0, 21, -6])
    m.cube('balafres', [1.75, 20.0, -8.4], [0.05, 2.4, 3.2], 'balafre', faces=['east'])
    m.cube('balafres', [-1.8, 20.0, -8.0], [0.05, 2.4, 2.6], 'balafre', faces=['west'])
    m.bone('balafres_bras', 'bras_r', [-4.6, 15, 0.6])
    m.cube('balafres_bras', [-5.85, 13.4, -0.8], [0.05, 3.2, 2.6], 'balafre', faces=['west'])

    # ceinture de cuir a boucle doree, tabard propre, cape lourde a col de fourrure
    m.cube(b, [-3.9, 11, -2.4], [7.8, 1.2, 6.8], 'leather')
    m.cube(b, [-0.8, 10.9, -2.7], [1.6, 1.4, 0.4], 'gold')
    plan(m, b, -2.1, 4.6, -2.75, 4.2, 6.6, 'cloth', 'north')
    plan(m, b, -2.3, 5.2, 4.45, 4.6, 6, 'cloth', 'south')
    # tassettes
    for s in (1, -1):
        box(m, b, s, 0.4, 8.0, -2.65, 3.6, 3.0, 0.5, 'acier')
        box(m, b, s, 3.6, 8.0, -2.2, 0.5, 3.2, 5.4, 'acier_sombre')
    # cuirasse, dossiere, gorgerin
    m.cube(t, [-4.1, 12.8, -3.1], [8.2, 6.8, 1.0], 'acier')
    m.cube(t, [-0.4, 13.0, -3.45], [0.8, 6.4, 0.4], 'gold')
    m.cube(t, [-3.9, 11.6, -2.9], [7.8, 1.3, 0.8], 'acier_sombre')
    m.cube(t, [-3.9, 13.0, 3.6], [7.8, 6.5, 1.0], 'acier')
    m.cube(t, [-4.2, 18.4, 3.0], [8.4, 1.9, 2.6], 'fur_dark')                   # col de fourrure
    plan(m, t, -3.9, 5.0, 4.75, 7.8, 14, 'cloth', 'south', pivot=[0, 19.5, 4.75], rotation=[6, 0, 0])
    m.cube('cou', [-2.4, 18.6, -2.0], [4.8, 1.9, 4.0], 'acier_sombre')
    # epaulieres en trois lames, serrees par des serres de rapace
    for s in (1, -1):
        bb = 'bras_' + cote(s)
        m.mirror_group('epauliere_g')
        box(m, bb, s, 2.6, 17.1, -1.8, 4.0, 2.1, 4.8, 'acier')
        box(m, bb, s, 2.9, 15.9, -1.6, 3.7, 1.3, 4.4, 'acier_sombre')
        box(m, bb, s, 3.2, 14.9, -1.4, 3.4, 1.1, 4.0, 'acier')
        box(m, bb, s, 3.4, 18.9, -1.0, 2.0, 0.8, 3.0, 'gold')                   # le « poing » de la serre
        for dz in (-1.0, 0.5, 2.0):
            m.horn(bb, P(s, 4.4, 19.4, dz - 0.4), [s * 1, -0.25, 0], 2.8, 0.75, 'claw', bend=(0, -0.5, 0), parts=3)
        m.horn(bb, P(s, 3.6, 19.4, 2.6), [-s * 0.6, -0.3, 1], 2.2, 0.7, 'claw', bend=(0, -0.5, 0), parts=2)
        m.horn(bb, P(s, 5.0, 19.0, 0.4), [s * 0.25, 1, 0.3], 2.8, 1.0, 'horn', parts=2)
        m.mirror_group(None)
        f, mn = 'avbras_' + cote(s), 'main_' + cote(s)
        m.mirror_group('canon_g')
        box(m, f, s, 3.45, 9.6, -0.65, 2.3, 3.8, 2.3, 'acier')
        box(m, f, s, 3.35, 12.8, -0.75, 2.5, 0.6, 2.5, 'gold')
        box(m, mn, s, 3.35, 8.4, -0.85, 2.4, 1.2, 2.8, 'acier_sombre')
        box(m, 'cuisse_' + cote(s), s, 1.0, 7.0, -2.65, 3.8, 3.4, 0.6, 'acier')
        box(m, 'tibia_' + cote(s), s, 1.85, 1.6, -0.95, 2.1, 3.2, 0.5, 'acier')
        box(m, 'tibia_' + cote(s), s, 1.75, 4.5, -1.1, 2.3, 1.3, 0.6, 'gold')
        m.mirror_group(None)
    # casque : calotte, longue crete balayee vers l'arriere (facon elite), couvre-museau en bec, joues, cornes
    m.cube(h, [-2.8, 22.9, -5.7], [5.6, 1.7, 6.3], 'acier')
    m.cube(h, [-2.9, 22.7, -5.8], [5.8, 0.45, 6.5], 'gold')
    m.segment(h, [0, 24.2, -5.4], [0, 0.22, 1], 8.5, 1.0, 2.0, 'acier_sombre')
    m.segment(h, [0, 23.6, -0.6], [0, -0.2, 1], 4.4, 4.6, 1.6, 'acier')         # nuque
    m.cube(h, [-2.9, 19.6, -0.9], [5.8, 3.6, 1.0], 'acier')
    for s in (1, -1):
        box(m, h, s, 1.95, 19.5, -5.6, 1.0, 2.2, 4.4, 'acier')                  # joues (fente des yeux au-dessus)
        box(m, h, s, 2.2, 21.2, -6.4, 0.6, 0.9, 1.2, 'gold')
        m.horn(h, P(s, 2.7, 24.0, -3.2), [s * 1, 0.25, -0.55], 7.5, 1.7, 'horn', bend=(s * -0.3, 0.38, -0.05), parts=4)
    m.segment(h, [0, 22.85, -5.2], [0, -0.12, -1], 4.6, 3.6, 0.6, 'acier')      # couvre-museau
    m.segment(h, [0, 23.25, -5.2], [0, -0.12, -1], 4.4, 0.6, 0.5, 'gold')
    # marteau de guerre a deux mains : hampe cerclee, masse en bas, bec en haut, pointe devant
    a = 'arme'
    m.segment(a, [-4.6, 8.4, 8.5], [0, 0.02, -1], 24, 1.1, 1.1, 'wood_pole')
    for z in (-3, 4, 8.6):
        m.cube(a, [-5.25, 7.75, z], [1.3, 1.3, 0.8], 'acier_sombre')
    m.cube(a, [-5.3, 7.7, -0.4], [1.4, 1.4, 2.4], 'leather')
    m.cube(a, [-6.0, 7.0, -17.0], [2.8, 2.8, 3.4], 'acier')
    m.cube(a, [-6.25, 3.0, -17.3], [3.3, 4.0, 4.0], 'acier_sombre')            # la masse
    m.cube(a, [-6.35, 2.7, -17.4], [3.5, 0.6, 4.2], 'acier')
    m.cube(a, [-6.1, 6.6, -16.6], [3.0, 0.5, 2.6], 'gold')
    m.horn(a, [-4.6, 9.7, -15.3], [0, 1, 0.3], 5.5, 1.7, 'acier', bend=(0, -0.05, 0.3), parts=3)
    m.horn(a, [-4.6, 8.4, -17.0], [0, 0.05, -1], 2.6, 1.1, 'acier', parts=2)
    m.cube(a, [-5.1, 7.9, 8.6], [1.0, 1.0, 1.2], 'gold')                       # pommeau


def kit_mousquetaire(m):
    b, t, h = 'bassin', 'torse', 'tete'
    vetements_de_base(m)
    # chapeau a large bord cabosse, plume cassee
    m.cube(h, [-2.6, 23.1, -5.1], [5.2, 2.2, 5], 'cloth_dark')
    m.cube(h, [-4.6, 22.6, -7.4], [9.2, 0.5, 9.6], 'leather', pivot=[0, 22.8, -2.6], rotation=[-6, 0, 4])
    m.cube(h, [-2.7, 23.1, -5.2], [5.4, 0.6, 5.2], 'cloth')
    plan(m, h, 2.6, 23.6, -1.6, 3.4, 5, 'feather', 'east', pivot=[2.6, 24, 0], rotation=[0, 0, -28])
    # lunettes de tir en laiton relevees sur le chapeau
    for s in (1, -1):
        box(m, h, s, 0.4, 23.4, -5.4, 1.4, 1.2, 0.6, 'brass')
    # bandouliere de charges de poudre, corne a poudre
    m.segment(t, [3.4, 19.4, -2.8], [-0.6, -1, 0], 8, 0.8, 0.5, 'leather')
    for k in range(4):
        m.cube(t, [1.8 - k * 1.2, 17.9 - k * 1.6, -3.4], [0.8, 1.2, 0.7], 'wood')
    m.horn(b, [3.6, 10.8, 1.4], [0.15, -0.6, 1], 4, 1.6, 'bone_old', bend=(0, 0.2, 0), parts=3)
    m.cube(b, [-4.4, 9.6, -1], [1.2, 1.4, 2], 'leather')                     # sac de balles
    # mousquet a poudre noire : crosse, canon long, platine a silex
    a = 'arme'
    m.cube(a, [-5.3, 6.6, -1], [1.4, 2.6, 5], 'wood')                        # crosse
    m.cube(a, [-5.2, 7.2, 4], [1.2, 1.6, 2.4], 'wood')
    m.cube(a, [-5.15, 7.9, -11.5], [1.1, 1.2, 10.6], 'wood_pole')            # fut
    m.cube(a, [-4.95, 8.9, -18.5], [0.7, 0.8, 17], 'iron_dark')               # canon
    m.cube(a, [-5.05, 8.8, -18.8], [0.9, 1.0, 0.8], 'brass')                  # bouche
    for z in (-7, -13):
        m.cube(a, [-5.25, 7.8, z], [1.3, 2, 0.6], 'brass')                   # bagues
    m.cube(a, [-5.9, 8.4, -2.4], [0.7, 1.2, 2.2], 'iron_dark')               # platine
    m.cube(a, [-6.1, 9.4, -1.6], [0.5, 1.3, 0.5], 'iron_dark')               # chien
    m.cube(a, [-6.15, 10.4, -1.7], [0.6, 0.4, 0.7], 'bone_old')              # silex
    m.cube(a, [-4.7, 6.2, -2.2], [0.3, 1, 1.2], 'brass')                     # pontet
    m.cube(a, [-4.75, 7.6, -18], [0.3, 0.5, 0.4], 'brass')                   # guidon


def scale_model(m, k, center=(0, 0, 0)):
    def sp(p):
        return [center[i] + (p[i] - center[i]) * k for i in range(3)]
    for bo in m.bones:
        bo.pivot = sp(bo.pivot)
        for c in bo.cubes:
            c.origin = sp(c.origin)
            c.size = [x * k for x in c.size]
            if c.pivot:
                c.pivot = sp(c.pivot)


def build(classe):
    m = Model('rat_' + classe)
    corps(m, classe)
    {'soldat': kit_soldat, 'assassin': kit_assassin, 'chaman': kit_chaman,
     'chef': kit_chef, 'mousquetaire': kit_mousquetaire, 'general': kit_general}[classe](m)
    if classe == 'chaman':
        m.by_name['arme'].rotation = [-30, 0, 0]   # le baton reste droit
    scale_model(m, TAILLE[classe])
    return m


# 1 bloc = 16 px : les rats font de 1,2 a 1,5 bloc, le chef un peu plus
TAILLE = {'soldat': 0.88, 'assassin': 0.84, 'chaman': 0.86, 'chef': 1.04, 'mousquetaire': 0.88, 'general': 1.12}


def monture():
    """Le rat geant que monte le chef : a quatre pattes, selle et harnais aux couleurs de la tribu."""
    m = Model('rat_monture')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 14, 0])
    c = 'corps'
    m.cube(c, [-6, 9, -10], [12, 10, 13], 'fur')              # poitrail et epaules
    m.cube(c, [-6.5, 9.5, 2], [13, 10.5, 11], 'fur')          # arriere-train rond
    m.cube(c, [-5, 8.4, -9], [10, 1, 20], 'fur_light')        # ventre
    m.cube(c, [-4.5, 19, -8], [9, 1.6, 19], 'fur_dark')       # echine
    for k, z in enumerate(range(-6, 12, 4)):
        m.cube(c, [-0.6, 20.4, z], [1.2, 1.2, 2.4], 'fur_dark')  # poils herisses
    # selle de cuir sur couverture dechiree, sangles, cranes accroches
    m.cube(c, [-5, 20, -4], [10, 1.6, 9], 'leather')
    m.cube(c, [-3, 21.4, -4.4], [6, 2.4, 1.6], 'leather')     # pommeau
    m.cube(c, [-4, 21.4, 3.6], [8, 2.8, 1.6], 'leather')      # troussequin
    m.cube(c, [-6.6, 18.6, -5], [13.2, 1.6, 11], 'cloth')
    for s in (1, -1):
        plan(m, c, s * 6.65, 12.5, -5, 11, 7, 'cloth_torn', 'east' if s > 0 else 'west')
        m.cube(c, [s * 6.2 - (0.6 if s > 0 else 0), 8.6, -1], [0.6, 11, 1.4], 'leather')   # sangle
        m.cube(c, [s * 6.7 - (0.5 if s > 0 else 0), 13, 0.4], [0.5, 2, 2], 'bone_old')    # crane-trophee
        m.cube(c, [s * 6.9 - (0.6 if s > 0 else 0), 7.6, -2.6], [0.6, 3.2, 1.2], 'iron_dark')  # etrier
    m.cube(c, [-6.2, 8.4, -1], [12.4, 0.6, 1.4], 'leather')
    plan(m, c, -5, 13, 13.1, 10, 7, 'cloth_torn', 'south')
    # cou, tete
    m.bone('cou', c, [0, 17, -9], [-10, 0, 0])
    m.cube('cou', [-4.5, 11.5, -15], [9, 8, 7], 'fur')
    m.cube('cou', [-4.6, 15.5, -14], [9.2, 1.2, 6], 'leather')  # collier
    for x in (-3, 0, 3):
        m.horn('cou', [x, 16, -14.6], [0, -0.3, -1], 2, 0.9, 'iron_dark', parts=1)
    m.bone('tete', 'cou', [0, 16, -14], [8, 0, 0])
    h = 'tete'
    m.cube(h, [-4, 11.5, -21], [8, 7, 7], 'fur')
    m.cube(h, [-2.8, 12, -26.5], [5.6, 4.6, 5.6], 'fur')
    m.cube(h, [-2, 12.2, -29], [4, 3.6, 2.6], 'fur_light')
    m.cube(h, [-1.1, 14.8, -29.8], [2.2, 1.4, 1], 'nose')
    m.cube(h, [-1, 11, -29], [2, 1.4, 0.6], 'teeth')
    m.cube(h, [-3, 15.4, -24], [6, 1, 3], 'leather')          # licou
    for s in (1, -1):
        m.mirror_group('yeux_m')
        box(m, h, s, 3.4, 15.8, -21.5, 1, 1.4, 1.6, 'eye_red')
        box(m, h, s, 3.1, 17.2, -21.9, 1.2, 0.8, 2.2, 'fur_dark')
        m.mirror_group('moustache_m')
        for k, dy in enumerate((0.4, -0.6)):
            m.segment(h, P(s, 2, 14 + dy, -27), [s, 0.05 - k * 0.15, 0.35], 5, 0.35, 0.35, 'whisker')
        m.mirror_group(None)
        m.segment(h, P(s, 3, 14, -26), [0, 0.6 - 0.1, 1], 9, 0.4, 0.4, 'leather')     # renes
        o = 'oreille_' + cote(s)
        m.bone(o, h, P(s, 3, 18.4, -17.5), [-10, s * 20, s * -30])
        m.mirror_group('oreille_m')
        box(m, o, s, 2, 18, -18, 5, 5.2, 0.7, 'ear')
        m.mirror_group(None)
    m.bone('machoire', h, [0, 12.5, -20])
    m.cube('machoire', [-2.2, 10.4, -28.4], [4.4, 1.6, 8], 'fur_light')
    m.cube('machoire', [-0.8, 11.9, -28.5], [1.6, 1, 0.5], 'teeth')
    # pattes : avant (epaule, avant-bras, main), arriere (cuisse, tibia, pied)
    for s in (1, -1):
        e, a, mn = 'epaule_' + cote(s), 'avpatte_' + cote(s), 'patte_' + cote(s)
        m.bone(e, c, P(s, 4.5, 14, -6))
        m.bone(a, e, P(s, 5, 7, -6), [-10, 0, 0])
        m.bone(mn, a, P(s, 5, 1.6, -6))
        m.mirror_group('avant')
        box(m, e, s, 2.8, 6.5, -9, 4.4, 9, 6, 'fur')
        box(m, a, s, 3.6, 1.4, -7.4, 3, 6, 3, 'fur')
        box(m, mn, s, 3.2, 0, -9.4, 3.6, 1.6, 4.6, 'skin')
        for dx in (-1, 0, 1):
            m.horn(mn, P(s, 5 + dx, 0.6, -9.4), [0, -0.2, -1], 1.8, 0.7, 'claw', parts=1)
        m.mirror_group(None)
        ci, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(ci, c, P(s, 5, 15, 8))
        m.bone(ti, ci, P(s, 5.8, 7, 10), [20, 0, 0])
        m.bone(pi, ti, P(s, 5.8, 1.6, 12), [-20, 0, 0])
        m.mirror_group('arriere')
        box(m, ci, s, 3, 6, 2.5, 5.6, 10, 9.5, 'fur')
        box(m, ti, s, 4.5, 1.4, 8.6, 2.6, 6, 3, 'fur')
        box(m, pi, s, 4, 0, 6.6, 3.6, 1.6, 7, 'skin')
        for dx in (-1, 0, 1):
            m.horn(pi, P(s, 5.8 + dx, 0.6, 6.6), [0, -0.2, -1], 1.6, 0.7, 'claw', parts=1)
        m.mirror_group(None)
    # longue queue
    m.bone('queue1', c, [0, 15, 13], [-6, 0, 0])
    m.cube('queue1', [-1.4, 13.6, 13], [2.8, 2.8, 9], 'tail')
    m.bone('queue2', 'queue1', [0, 15, 21.6], [20, 12, 0])
    m.cube('queue2', [-1, 14, 21.4], [2, 2, 9], 'tail')
    m.bone('queue3', 'queue2', [0, 15, 30.2], [14, 16, 0])
    m.cube('queue3', [-0.6, 14.4, 30], [1.2, 1.2, 9], 'tail')
    m.bone('selle', c, [0, 22, 0])     # le chef s'assoit ici
    return m


if __name__ == '__main__':
    for c in CLASSES:
        mod = build(c)
        print(c, len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
    mod = monture()
    print('monture', len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')


AILE2, AILE3 = (90, 165), (0, -160)


def vautour():
    """Le vautour de guerre : rapace geant au cou nu, ailes immenses, harnache par la tribu (selle, armure, banniere)."""
    m = Model('vautour_guerre')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 22, 0], [-14, 0, 0])
    c = 'corps'
    m.cube(c, [-7, 15, -9], [14, 13, 20], 'plume')                 # tronc
    m.cube(c, [-6, 13.5, -7], [12, 2, 15], 'plume_light')          # ventre
    m.cube(c, [-6, 27.5, -7], [12, 2, 16], 'plume_dark')           # dos
    m.cube(c, [-5.5, 17, -11], [11, 10, 2.5], 'plume_light')       # jabot
    # plaque de poitrail rouillee et sangles
    m.cube(c, [-5, 16.5, -11.8], [10, 7, 1], 'rust')
    m.cube(c, [-0.6, 17.5, -12.3], [1.2, 3, 0.6], 'bone_old')
    for s in (1, -1):
        box(m, c, s, 6.9, 14.5, -2, 0.6, 14, 1.6, 'leather')       # sangle de ventre
    m.cube(c, [-7.1, 14.2, -2], [14.2, 0.6, 1.6], 'leather')
    # selle, couverture dechiree, sacoches et trophees
    m.cube(c, [-5, 29, -5], [10, 1.6, 10], 'leather')
    m.cube(c, [-3, 30.4, -5.6], [6, 2.4, 1.6], 'leather')
    m.cube(c, [-4, 30.4, 4], [8, 2.8, 1.6], 'leather')
    m.cube(c, [-7.2, 28, -6], [14.4, 1.4, 12], 'cloth')
    for s in (1, -1):
        plan(m, c, s * 7.25, 21, -6, 12, 7, 'cloth_torn', 'east' if s > 0 else 'west')
        box(m, c, s, 7.3, 22, 2, 2, 4, 4, 'leather')                # sacoche
        box(m, c, s, 7.5, 21, -4, 0.6, 2, 2, 'bone_old')            # crane-trophee
    # banniere de la tribu plantee derriere la selle
    m.segment(c, [3.5, 29, 6], [0, 1, 0.2], 18, 0.8, 0.8, 'wood_pole')
    m.cube(c, [3.4, 44, 8.4], [0.4, 1, 6], 'wood_pole')
    plan(m, c, 3.6, 36, 8.6, 6, 8, 'cloth_torn', 'east')
    m.horn(c, [3.5, 46.5, 9.3], [0, 1, 0], 2, 0.8, 'rust', parts=1)
    m.bone('selle', c, [0, 31, 0])

    # ------------------------------------------------------------------ cou nu, collerette, tete
    m.bone('cou', c, [0, 25, -9], [55, 0, 0])
    m.cube('cou', [-6, 22, -12], [12, 7, 6], 'plume_light')         # collerette de plumes
    m.cube('cou', [-6.5, 23, -11], [13, 4, 4], 'plume_light')
    m.cube('cou', [-2.2, 25, -16], [4.4, 4, 7], 'peau_vautour')
    m.cube('cou', [-3, 24, -13.6], [6, 1.6, 3], 'iron_dark')        # collier a pointes
    for x in (-2, 0, 2):
        m.horn('cou', [x, 25.6, -12.6], [0, 1, -0.2], 1.6, 0.8, 'rust', parts=1)
    m.bone('cou2', 'cou', [0, 27, -15.5], [-15, 0, 0])
    m.cube('cou2', [-2, 25.2, -22], [4, 3.6, 7], 'peau_vautour')
    m.bone('tete', 'cou2', [0, 27, -21.5], [-45, 0, 0])
    h = 'tete'
    m.cube(h, [-2.8, 24.5, -27], [5.6, 5.2, 6], 'peau_vautour')
    m.cube(h, [-3, 28.8, -27.2], [6, 1.4, 6.4], 'rust')            # casque de fer
    m.cube(h, [-0.5, 29.9, -27.6], [1, 1.5, 6], 'rust')
    m.cube(h, [-1.6, 25.5, -31], [3.2, 3.4, 4.2], 'bec')
    m.horn(h, [0, 27.5, -31], [0, -0.6, -1], 4, 2.6, 'bec_dark', bend=(0, -0.5, 0.2), parts=3)
    m.cube(h, [-2, 24, -26], [4, 1.4, 3], 'peau_vautour')           # caroncule
    for s in (1, -1):
        m.mirror_group('yeux_v')
        box(m, h, s, 2.7, 27, -25.6, 0.3, 1.2, 1.4, 'eye_red')
        box(m, h, s, 2.6, 28.1, -26, 0.4, 0.7, 2, 'peau_vautour')
        m.mirror_group(None)
    m.bone('bec_bas', h, [0, 25.4, -27])
    m.cube('bec_bas', [-1.4, 24.4, -31.5], [2.8, 1.2, 4.8], 'bec')

    # ------------------------------------------------------------------ ailes (repliees au repos, deployees en vol)
    for s in (1, -1):
        a1, a2, a3 = 'aile1_' + cote(s), 'aile2_' + cote(s), 'aile3_' + cote(s)
        m.bone(a1, c, P(s, 6.5, 27, -6), [0, s * -84, s * 10])
        m.bone(a2, a1, P(s, 18, 27, -6), [AILE2[0], s * AILE2[1], 0])
        m.bone(a3, a2, P(s, 31, 27, -6), [AILE3[0], s * AILE3[1], 0])
        m.mirror_group('aile')
        box(m, a1, s, 6, 25, -8, 12.5, 3, 5, 'plume')
        box(m, a1, s, 6, 24.9, -3, 12.5, 0.01, 12, 'plume_torn', faces=['up'])
        box(m, a1, s, 6, 25.6, -3, 12, 0.01, 6, 'plume_dark', faces=['up'])
        box(m, a2, s, 18, 25.4, -7.5, 13.5, 2.2, 4, 'plume')
        box(m, a2, s, 18, 25.3, -3.5, 13.5, 0.01, 14, 'plume_torn', faces=['up'])
        box(m, a2, s, 18, 26, -3.5, 13.5, 0.01, 6, 'plume_dark', faces=['up'])
        box(m, a3, s, 31, 25.6, -7, 8, 1.6, 3, 'plume_dark')
        # remiges ecartees comme des doigts
        for k in range(5):
            ang = s * (-8 + k * 14)
            box(m, a3, s, 34, 25.9 + k * 0.05, -6.8, 18 - k * 1.6, 0.01, 3.2, 'plume_torn', faces=['up'],
                pivot=P(s, 34, 26, -5.2), rotation=[0, ang + s * -8, 0])
        m.mirror_group(None)
    # queue en eventail
    m.bone('queue', c, [0, 21, 11], [-10, 0, 0])
    for k in range(5):
        m.cube('queue', [-2, 20.5 + k * 0.05, 10], [4, 0.01, 13], 'plume_torn', faces=['up'], pivot=[0, 20.5, 11], rotation=[0, -28 + k * 14, 0])
    m.cube('queue', [-4, 20, 9], [8, 2, 4], 'plume_dark')

    # ------------------------------------------------------------------ pattes
    for s in (1, -1):
        ci, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(ci, c, P(s, 4, 17, 2), [14, 0, 0])
        m.bone(ti, ci, P(s, 4.5, 10, 2), [-10, 0, 0])
        m.bone(pi, ti, P(s, 4.5, 2, 2))
        m.mirror_group('patte_v')
        box(m, ci, s, 2, 9, -1, 5, 9, 6, 'plume')                   # culotte de plumes
        box(m, ti, s, 3.5, 1.5, 1, 2, 9, 2, 'bec_dark')
        box(m, pi, s, 3, 0, -1, 3, 1.5, 3, 'bec_dark')
        for dx in (-1.2, 0, 1.2):
            m.horn(pi, P(s, 4.5 + dx, 0.8, -1), [0, -0.3, -1], 4.5, 1, 'bec_dark', bend=(0, -0.3, 0), parts=2)
            m.horn(pi, P(s, 4.5 + dx, 0.6, -5.2), [0, -1, -0.3], 1.6, 0.7, 'claw', parts=1)
        m.horn(pi, P(s, 4.5, 0.8, 2), [0, -0.2, 1], 3, 1, 'bec_dark', parts=2)
        m.mirror_group(None)
    return m
