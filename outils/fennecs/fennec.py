"""Le clan des fennecs : nomades rusés du désert, entre les terres squelettes et les terres de feu.

Corps : bipede elance, digitigrade, legerement voute ; tete fine a museau pointu ; oreilles immenses
(deux lames inclinees qui forment un triangle) ; grands yeux ambres a pupille fendue ; queue touffue
qui s'affine vers un bout noir. Les memes noms d'os que les rats (bassin, torse, tete, bras, cuisse...)
pour partager la logique d'animation.
Unites : pixels (16 = un bloc). Sol a y = 0, l'avant vers -Z, cote +1 = os '_l'.
Classes : eclaireur, pisteur, trappeur, marchand, chef (chef de caravane).
"""
import math
import commun  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, fuseau, effile

OREILLE = ['pave']  # 'plans' (deux feuilles), 'rect' (pave seul), 'mixte' (pave + feuilles)
CLASSES = ['eclaireur', 'pisteur', 'trappeur', 'marchand', 'chef', 'pirate']


def cote(s):
    return 'l' if s > 0 else 'r'


def plan(m, bone, x, y, z, sx, sy, mat='f_cloth_torn', face='north', **kw):
    if face in ('north', 'south'):
        return m.cube(bone, [x, y, z], [sx, sy, 0], mat, faces=[face], **kw)
    return m.cube(bone, [x, y, z], [0, sy, sx], mat, faces=[face], **kw)


def corps(m):
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 11, 1])
    b = 'bassin'
    # bassin en coin : plus etroit en bas, fesses arrondies
    m.cube(b, [-2.9, 9.2, -1.4], [5.8, 4.2, 4.6], 'f_fur')
    m.cube(b, [-2.4, 8.4, -1.0], [4.8, 1.4, 3.8], 'f_fur_light')

    # ------------------------------------------------------------------ jambes de renard (digitigrades, fines)
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, 2.2, 10.4, 0.6), [-24, 0, s * -3])
        m.bone(t, c, P(s, 2.4, 5.8, 0.4), [50, 0, 0])
        m.bone(p, t, P(s, 2.4, 1.8, 0.6), [-26, 0, s * 3])
        m.mirror_group('jambe')
        # cuisse musclee qui s'affine vers le genou
        box(m, c, s, 0.9, 7.6, -1.8, 3.2, 3.6, 4.2, 'f_fur')
        box(m, c, s, 1.2, 5.4, -1.2, 2.6, 2.6, 3.0, 'f_fur')
        # tibia fin, jarret
        box(m, t, s, 1.5, 3.6, -0.6, 1.8, 2.6, 2.0, 'f_fur')
        box(m, t, s, 1.7, 1.6, -0.4, 1.4, 2.2, 1.6, 'f_fur_dark')
        # long pied a quatre doigts
        box(m, p, s, 1.5, 0, -2.8, 1.8, 1.1, 3.6, 'f_fur_dark')
        box(m, p, s, 1.6, 0, -3.6, 1.6, 0.9, 1.0, 'f_fur_dark')
        for dx in (-0.55, 0.15, 0.85):
            m.horn(p, P(s, 2.4 + dx - 0.15, 0.35, -3.7), [0, -0.3, -1], 1.0, 0.45, 'f_claw', parts=1)
        m.mirror_group(None)

    # ------------------------------------------------------------------ torse elance et voute
    m.bone('torse', b, [0, 12.6, 0.8], [-18, 0, 0])
    t = 'torse'
    m.cube(t, [-2.7, 12.0, -1.6], [5.4, 3.6, 4.0], 'f_fur')                  # taille fine
    m.cube(t, [-3.2, 15.0, -2.2], [6.4, 4.6, 5.0], 'f_fur')                  # poitrine
    m.cube(t, [-2.4, 15.2, -2.6], [4.8, 3.6, 0.8], 'f_fur_light')            # plastron clair
    m.cube(t, [-2.8, 19.0, -1.8], [5.6, 1.6, 4.0], 'f_fur')                  # epaules
    # collerette de poils autour du cou (meches inclinees)
    for k in range(5):
        a = -60 + k * 30
        x = math.sin(math.radians(a)) * 2.4
        lame(m, t, [x, 18.4, -2.4 + abs(x) * 0.3], 1.8, 2.6, 0.6, 'f_fur_light', rot=(-30, a * 0.3, -a * 0.4))

    # ------------------------------------------------------------------ cou et tete
    m.bone('cou', t, [0, 20.2, -0.2], [16, 0, 0])
    m.cube('cou', [-1.7, 19.6, -2.0], [3.4, 3.0, 3.2], 'f_fur')
    m.bone('tete', 'cou', [0, 22.2, -1.4], [6, 0, 0])
    h = 'tete'
    # crane rond (le chanfrein fait le reste), joues touffues
    m.cube(h, [-2.6, 20.6, -5.2], [5.2, 4.2, 4.6], 'f_fur')
    m.cube(h, [-2.2, 24.4, -4.6], [4.4, 0.8, 3.4], 'f_fur_dark')            # dessus du crane
    for s in (1, -1):
        m.mirror_group('joue')
        lame(m, h, P(s, 2.4, 21.0, -3.4), 1.6, 2.4, 1.2, 'f_fur_light', rot=(0, 0, s * -55))
        lame(m, h, P(s, 2.0, 20.6, -2.4), 1.4, 2.2, 1.0, 'f_fur_light', rot=(20, 0, s * -80))
        m.mirror_group(None)
    # museau pointu, en trois troncons qui s'affinent et descendent un peu
    fuseau(m, h, [0, 21.9, -4.8], [0, 21.1, -8.8], 3.6, 1.5, 'f_fur', n=3, ep=0.75)
    fuseau(m, h, [0, 21.0, -5.0], [0, 20.7, -8.4], 2.8, 1.3, 'f_fur_light', n=2, ep=0.6)
    m.cube(h, [-0.6, 20.8, -9.5], [1.2, 1.0, 0.9], 'f_nose')
    # yeux en amande et larmier sombre qui descend le long du museau
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 1.2, 22.4, -5.4, 1.5, 1.0, 0.3, 'f_eye', pivot=P(s, 1.9, 22.9, -5.3), rotation=[0, s * -20, s * 12])
        m.segment(h, P(s, 1.4, 22.2, -5.5), [s * 0.08, -0.25, -1], 3.4, 0.4, 0.3, 'f_mark')
        m.mirror_group('moustache')
        for k in range(2):
            m.segment(h, P(s, 0.7, 20.9 - k * 0.3, -7.9 + k * 0.5), [s * 1, -0.05 - k * 0.12, 0.3], 3.0, 0.2, 0.2, 'f_tip')
        m.mirror_group(None)
    m.bone('machoire', h, [0, 20.6, -4.8])
    fuseau(m, 'machoire', [0, 20.3, -4.8], [0, 20.1, -8.2], 2.2, 1.0, 'f_fur_light', n=2, ep=0.45)

    # ------------------------------------------------------------------ oreilles immenses : deux lames inclinees + un coeur
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        m.bone(o, h, P(s, 1.7, 24.0, -2.8), [-12, s * -10, s * -34])
        m.mirror_group('oreille')
        # une oreille = deux plans (devant : interieur rose borde de poils ; derriere : fourrure), decoupes en
        # triangle par la texture (bord net, pointe arrondie), + une nervure qui lui donne de l'epaisseur de profil
        H, Lb = 10.0, 7.2
        bx_, by_, bz_ = P(s, 1.7, 24.0, -2.8)
        mode = OREILLE[0]
        if mode == 'pave':
            # corps : un pave fin dont la texture decoupe la forme (comme les modeles de Hytale) ;
            # feuilles en plus pour le detail : touffe de poils blancs devant, meche a la pointe
            m.cube(o, [bx_ - Lb / 2, by_, bz_ - 0.3], [Lb, H, 0.6], 'f_ear_h')
            lame(m, o, [bx_, by_ - 0.3, bz_ - 0.45], Lb * 0.72, H * 0.55, 0, 'f_ear_touffe', rot=(-16, 0, 0), faces=['north'])
        if mode in ('rect', 'mixte'):
            # un vrai pave de 1 px d'epaisseur (volume visible de profil), devant rose, dos en fourrure
            rw, rh = (4.4, 8.6) if mode == 'rect' else (3.6, 7.0)
            m.cube(o, [bx_ - rw / 2, by_, bz_ - 0.5], [rw, rh, 1.0], 'f_ear_bloc')
        if mode in ('plans', 'mixte'):
            e = 0.15 if mode == 'plans' else 0.53
            m.cube(o, [bx_ - Lb / 2, by_, bz_ - e], [Lb, H, 0], 'f_ear_front', faces=['north'])
            m.cube(o, [bx_ - Lb / 2, by_, bz_ + e], [Lb, H, 0], 'f_ear_back', faces=['south'])
        if mode == 'plans':
            m.cube(o, [bx_ - 1.0, by_, bz_ + 0.15], [2.0, 3.2, 0.6], 'f_fur')                      # attache epaisse
        lame(m, o, [bx_, by_ - 0.2, bz_ - 0.6], 4.0, 1.8, 0.6, 'f_fur_light', rot=(-14, 0, 0))
        m.mirror_group(None)

    # ------------------------------------------------------------------ bras fins
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, 3.4, 19.0, 0.2), [14, 0, s * -8])
        m.bone(f, a, P(s, 4.0, 14.6, 0.2), [38, 0, s * 4])
        m.bone(mn, f, P(s, 4.0, 10.6, 0.2), [0, 0, 0])
        m.mirror_group('bras')
        box(m, a, s, 2.9, 15.6, -0.9, 2.2, 3.8, 2.3, 'f_fur')
        box(m, a, s, 3.1, 14.2, -0.7, 1.8, 1.8, 1.9, 'f_fur')
        box(m, f, s, 3.15, 12.4, -0.6, 1.7, 2.6, 1.7, 'f_fur')
        box(m, f, s, 3.3, 10.6, -0.5, 1.4, 2.0, 1.4, 'f_fur_dark')
        box(m, mn, s, 3.1, 8.9, -0.8, 1.8, 1.8, 2.0, 'f_fur_dark')
        for dz in (-0.6, 0.1, 0.8):
            m.horn(mn, P(s, 4.0, 9.0, dz), [0, -1, -0.5], 0.9, 0.4, 'f_claw', parts=1)
        m.mirror_group(None)
    m.bone('arme', 'main_r', [-4.0, 9.8, 0.2])
    m.bone('arme_g', 'main_l', [4.0, 9.8, 0.2])

    # ------------------------------------------------------------------ queue touffue, plus large au milieu, bout noir
    m.bone('queue1', b, [0, 10.4, 3.0], [24, 0, 0])
    fuseau(m, 'queue1', [0, 10.4, 2.6], [0, 10.4, 8.6], 2.6, 4.4, 'f_fur', n=2, ep=0.95)
    m.bone('queue2', 'queue1', [0, 10.4, 8.4], [-14, 0, 0])
    fuseau(m, 'queue2', [0, 10.4, 8.2], [0, 10.4, 14.0], 4.6, 3.8, 'f_fur', n=2, ep=0.95, gonfle=0.5)
    m.bone('queue3', 'queue2', [0, 10.4, 13.8], [-12, 0, 0])
    fuseau(m, 'queue3', [0, 10.4, 13.6], [0, 10.4, 17.2], 3.6, 2.6, 'f_fur', n=2, ep=0.9)
    fuseau(m, 'queue3', [0, 10.4, 17.0], [0, 10.4, 19.6], 2.6, 0.9, 'f_tip', n=2, ep=0.9)
    # meches qui depassent le long de la queue
    for k, z in enumerate((5.0, 7.4, 10.0, 12.4)):
        bone = 'queue1' if z < 8 else 'queue2'
        for s in (1, -1):
            lame(m, bone, [s * (1.6 + 0.3 * (k % 2)), 10.4, z], 1.2, 2.4, 0.5, 'f_fur', rot=(90, 0, s * -60))


# ====================================================================== tenues
def tenue_base(m, longue=False):
    """Pagne et ceinture de nomade, bandes de tissu aux chevilles, foulard."""
    b, t = 'bassin', 'torse'
    m.cube(b, [-3.2, 11.8, -1.8], [6.4, 1.2, 5.2], 'f_leather')                # ceinture
    m.cube(b, [-0.8, 11.6, -2.0], [1.6, 1.6, 0.4], 'f_brass')                  # boucle
    plan(m, b, -2.6, 5.2 if longue else 7.0, -1.85, 5.2, 6.8 if longue else 5.0, 'f_cloth_torn', 'north')
    plan(m, b, -2.8, 5.6 if longue else 7.4, 3.25, 5.6, 6.2 if longue else 4.6, 'f_cloth_torn', 'south')
    for s in (1, -1):
        box(m, 'tibia_' + cote(s), s, 1.4, 1.4, -0.7, 2.0, 1.6, 2.2, 'f_wrap')
        box(m, 'avbras_' + cote(s), s, 3.0, 10.8, -0.7, 2.0, 1.6, 2.0, 'f_wrap')
    # foulard noue autour du cou, pan qui flotte derriere
    m.cube('cou', [-2.1, 19.4, -2.4], [4.2, 1.6, 3.8], 'f_cloth')
    lame(m, 'cou', [0.8, 19.6, 1.4], 1.6, 4.2, 0.3, 'f_cloth_torn', rot=(160, 20, 0))


def kit_eclaireur(m):
    """Eclaireur : longue vue de laiton, arc court en corne, voile leger, plumes. Il voit tres loin."""
    tenue_base(m)
    t, h = 'torse', 'tete'
    m.cube(t, [-3.4, 15.0, -2.5], [6.8, 4.6, 0.5], 'f_cloth')
    m.cube(t, [-3.4, 15.0, 2.8], [6.8, 4.6, 0.5], 'f_cloth')
    m.segment(t, [-3.0, 19.6, -2.7], [0.6, -1, 0], 7.2, 0.7, 0.4, 'f_strap')    # baudrier
    # carquois dans le dos, fleches empennees
    m.cube(t, [0.6, 13.0, 2.9], [2.2, 6.4, 2.2], 'f_leather', pivot=[1.7, 16, 4], rotation=[0, 0, -18])
    for k in range(3):
        m.segment(t, [1.2 + k * 0.6, 19.0, 3.9], [-0.3, 1, 0.05], 3.2, 0.3, 0.3, 'f_wood')
        m.segment(t, [1.2 + k * 0.6 - 0.9, 21.9, 4.0], [-0.3, 1, 0.05], 1.6, 0.9, 0.1, 'f_feather')
    # voile de tete enroule (turban) qui laisse passer les oreilles + pan sur la nuque
    m.cube(h, [-2.8, 23.4, -5.0], [5.6, 1.4, 4.4], 'f_veil')
    plan(m, h, -2.6, 19.4, -0.55, 5.2, 4.4, 'f_veil', 'south')
    # longue vue en bandouliere (sur la hanche)
    m.segment('bassin', [-3.3, 10.6, -1.2], [0, -0.15, 1], 4.4, 1.2, 1.2, 'f_brass')
    m.segment('bassin', [-3.3, 10.0, 2.6], [0, -0.15, 1], 1.4, 1.5, 1.5, 'f_brass')
    m.cube('bassin', [-3.95, 10.3, -1.4], [1.3, 1.3, 0.2], 'f_glass')
    # arc court recurve en corne (main gauche)
    g = 'arme_g'
    m.cube(g, [3.5, 8.6, -0.4], [1.0, 2.4, 1.0], 'f_leather')
    m.horn(g, [4.0, 11.0, -0.1], [0, 1, -0.35], 6.0, 0.9, 'f_bone', bend=(0, 0, 0.28), parts=4)
    m.horn(g, [4.0, 8.6, -0.1], [0, -1, -0.35], 6.0, 0.9, 'f_bone', bend=(0, 0, 0.28), parts=4)
    m.segment(g, [4.0, 15.4, 2.2], [0, -1, 0], 11.6, 0.15, 0.15, 'f_rope')
    # poignard court (main droite) pour le corps a corps
    a = 'arme'
    m.cube(a, [-4.4, 9.1, -1.0], [0.8, 1.3, 2.0], 'f_leather')
    m.cube(a, [-4.6, 9.4, -1.4], [1.2, 0.7, 0.5], 'f_brass')
    m.segment(a, [-4.0, 9.8, -1.6], [0, 0.1, -1], 3.8, 0.3, 1.1, 'f_iron')


def kit_pisteur(m):
    """Pisteur : masque d'os de chacal sur le museau, javelots, bolas a la ceinture, peintures de chasse."""
    tenue_base(m)
    t, h = 'torse', 'tete'
    # gilet de cuir a franges
    m.cube(t, [-3.4, 14.6, -2.5], [6.8, 5.0, 0.5], 'f_leather')
    m.cube(t, [-3.4, 14.6, 2.8], [6.8, 5.0, 0.5], 'f_leather')
    plan(m, t, -3.4, 12.6, -2.55, 6.8, 2.2, 'f_cloth_torn', 'north')
    # masque d'os (crane de chacal) pose sur le haut du museau : orbites vides, dents
    fuseau(m, h, [0, 22.7, -4.4], [0, 21.8, -9.0], 3.8, 1.8, 'f_bone', n=3, ep=0.5)
    for s in (1, -1):
        box(m, h, s, 0.9, 22.8, -5.9, 1.4, 1.0, 0.4, 'f_mark')
        m.horn(h, P(s, 1.4, 23.6, -4.6), [s * 0.4, 1, 0.8], 3.6, 0.8, 'f_bone', bend=(0, -0.2, 0.2), parts=3)
    for k in range(3):
        m.cube(h, [-1.1 + k * 0.8, 20.8, -8.6 + k * 0.1], [0.4, 0.8, 0.4], 'f_bone')
    # peintures de chasse rouges (ocre) sur les bras
    for s in (1, -1):
        box(m, 'bras_' + cote(s), s, 5.05, 15.8, -0.2, 0.1, 2.6, 0.5, 'f_ember')
    # bolas a la ceinture
    for k in range(3):
        m.cube('bassin', [2.8 + k * 0.4, 9.0 - k * 0.6, -1.2 + k], [1.0, 1.0, 1.0], 'f_bone')
    # faisceau de javelots dans le dos et un en main
    for k in range(3):
        m.segment(t, [-1.6 + k * 0.9, 11.0, 3.6], [0.2 - k * 0.15, 1, 0.12], 14, 0.4, 0.4, 'f_wood')
        m.horn(t, [-1.6 + k * 0.9 + (0.2 - k * 0.15) * 13.8, 24.6, 3.6 + 1.7], [0, 1, 0.12], 2.2, 0.8, 'f_iron', parts=2)
    a = 'arme'
    m.segment(a, [-4.0, 9.8, 6.0], [0, 0.05, -1], 18, 0.5, 0.5, 'f_wood')
    m.horn(a, [-4.0, 10.7, -12.0], [0, 0.05, -1], 3.2, 1.0, 'f_iron', parts=2)
    m.cube(a, [-4.4, 10.0, -11.4], [0.8, 0.8, 1.2], 'f_feather')


def kit_trappeur(m):
    """Trappeur : filet leste, cage d'os sur le dos (une petite bete dedans), lasso, couteau a depecer."""
    tenue_base(m, longue=True)
    t, h = 'torse', 'tete'
    m.cube(t, [-3.4, 13.0, -2.5], [6.8, 6.6, 0.5], 'f_cloth')
    m.cube(t, [-3.4, 13.0, 2.8], [6.8, 6.6, 0.5], 'f_cloth')
    for s in (1, -1):
        box(m, 'bras_' + cote(s), s, 2.7, 17.2, -1.2, 2.6, 2.0, 2.8, 'f_leather')    # epaulieres de cuir
    # capuche rabattue, cache-museau
    m.cube(h, [-2.9, 22.4, -4.9], [5.8, 2.4, 4.6], 'f_cloth_dark')
    fuseau(m, h, [0, 21.4, -5.0], [0, 20.9, -7.6], 3.8, 3.0, 'f_cloth_dark', n=2, ep=0.7)
    # cage d'os sur le dos : cadre, barreaux, et une bestiole prisonniere (lueur)
    t0 = [0, 13.6, 3.4]
    m.cube(t, [-3.2, 12.6, 3.0], [6.4, 0.8, 4.6], 'f_wood')
    m.cube(t, [-3.2, 20.6, 3.0], [6.4, 0.8, 4.6], 'f_wood')
    for x in (-3.0, -1.5, 0, 1.5, 3.0):
        m.cube(t, [x - 0.25, 13.4, 7.2], [0.5, 7.2, 0.5], 'f_bone')
    for x in (-3.0, 3.0):
        for z in (3.4, 5.3):
            m.cube(t, [x - 0.25, 13.4, z], [0.5, 7.2, 0.5], 'f_bone')
    m.cube(t, [-1.2, 13.4, 4.2], [2.4, 2.0, 2.4], 'f_cloth_dark')
    m.cube(t, [-0.8, 14.8, 4.4], [0.4, 0.4, 0.2], 'f_ember')
    m.cube(t, [0.4, 14.8, 4.4], [0.4, 0.4, 0.2], 'f_ember')
    # lasso enroule a la hanche
    for k in range(3):
        m.cube('bassin', [2.9, 8.6 + k * 0.3, -1.4], [0.6, 2.6 - k * 0.5, 3.4 - k * 0.6], 'f_rope')
    # filet leste dans la main gauche (pend, avec des poids de pierre)
    g = 'arme_g'
    plan(m, g, 4.0, 1.6, -2.6, 5.2, 7.4, 'f_net', 'east')
    for z in (-2.4, 0.2, 2.4):
        m.cube(g, [3.6, 1.0, z - 0.4], [0.8, 0.8, 0.8], 'f_iron')
    # couteau a depecer courbe
    a = 'arme'
    m.cube(a, [-4.45, 9.0, -1.2], [0.9, 1.4, 2.4], 'f_bone')
    m.segment(a, [-4.0, 9.7, -1.4], [0, 0.25, -1], 4.6, 0.35, 1.3, 'f_iron')


def kit_marchand(m):
    """Marchand : grand ballot sur le dos (cages, jarres, tapis), lanterne a braise, bourse, voile richement brode."""
    tenue_base(m, longue=True)
    t, h = 'torse', 'tete'
    # robe longue a manches, ceinture large
    m.cube(t, [-3.5, 12.0, -2.6], [7.0, 7.6, 0.6], 'f_cloth')
    m.cube(t, [-3.5, 12.0, 2.8], [7.0, 7.6, 0.6], 'f_cloth')
    for s in (1, -1):
        plan(m, 'bassin', s * 3.0, 2.4, -1.6, 4.8, 9.6, 'f_cloth_torn', 'east' if s > 0 else 'west')
    plan(m, 'bassin', -3.0, 2.6, -1.9, 6.0, 9.6, 'f_cloth_torn', 'north')
    m.cube(t, [-3.6, 12.6, -2.9], [7.2, 1.6, 6.2], 'f_cloth_dark')
    for k in range(5):
        m.cube(t, [-2.6 + k * 1.2, 18.4, -2.9], [0.6, 0.6, 0.4], 'f_bead')          # collier de perles
    # chapeau large de voyageur (bord incline) avec voile
    m.cube(h, [-2.6, 24.2, -5.0], [5.2, 1.4, 4.4], 'f_cloth_dark')
    lame(m, h, [0, 24.0, -6.8], 8.6, 0.5, 2.6, 'f_leather', rot=(-14, 0, 0))
    lame(m, h, [0, 24.0, -2.8], 8.6, 0.5, 5.6, 'f_leather', rot=(4, 0, 0))
    plan(m, h, -3.3, 19.6, -0.4, 6.6, 4.6, 'f_veil', 'south')
    # ballot : armature de bois, tapis roule, jarre, petite cage
    m.cube(t, [-3.8, 12.4, 3.2], [7.6, 9.0, 3.6], 'f_leather')
    m.segment(t, [-4.6, 22.0, 5.0], [1, 0, 0], 9.2, 2.2, 2.2, 'f_cloth')           # tapis roule
    m.cube(t, [-3.6, 13.0, 6.6], [3.0, 4.0, 3.0], 'f_bone')                         # jarre
    m.cube(t, [-3.1, 17.0, 7.1], [2.0, 0.8, 2.0], 'f_bone')
    for x in (0.4, 1.4, 2.4, 3.4):
        m.cube(t, [x, 12.8, 9.4], [0.4, 4.8, 0.4], 'f_iron')                        # cage
    m.cube(t, [0.2, 17.4, 6.8], [3.6, 0.6, 3.0], 'f_iron')
    m.cube(t, [0.2, 12.4, 6.8], [3.6, 0.6, 3.0], 'f_iron')
    m.cube(t, [1.4, 13.2, 7.6], [1.4, 1.4, 1.4], 'f_ember')
    # lanterne a braise au bout d'un baton (main gauche)
    g = 'arme_g'
    m.segment(g, [4.0, 3.0, 0.2], [0, 1, -0.15], 14, 0.7, 0.7, 'f_wood')
    m.segment(g, [4.0, 16.8, -1.9], [0, 0.2, -1], 3.2, 0.5, 0.5, 'f_wood')
    m.cube(g, [3.0, 12.4, -6.2], [2.0, 3.0, 2.0], 'f_brass')
    m.cube(g, [3.3, 12.8, -5.9], [1.4, 2.2, 1.4], 'f_ember')
    m.segment(g, [4.0, 15.4, -5.2], [0, 1, 0.2], 1.6, 0.2, 0.2, 'f_iron')
    # khanjar courbe a garde de laiton (main droite)
    a = 'arme'
    m.cube(a, [-4.45, 9.1, -1.0], [0.9, 1.4, 2.0], 'f_bone')
    m.cube(a, [-4.7, 9.4, -1.5], [1.4, 0.8, 0.6], 'f_brass')
    m.segment(a, [-4.0, 9.8, -1.8], [0, 0.12, -1], 3.2, 0.3, 1.3, 'f_iron')
    m.segment(a, [-4.0, 10.2, -4.9], [0, 0.7, -1], 2.4, 0.3, 1.0, 'f_iron')
    # bourse lourde
    m.cube('bassin', [-3.8, 8.2, -1.2], [1.8, 2.4, 1.8], 'f_leather')
    m.cube('bassin', [-3.4, 10.6, -0.8], [1.0, 0.6, 1.0], 'f_brass')


def kit_chef(m):
    """Chef de caravane : manteau a epaulieres d'os, crane de scorpion en casque, glaive courbe a braise."""
    tenue_base(m, longue=True)
    t, h = 'torse', 'tete'
    m.cube(t, [-3.6, 12.6, -2.7], [7.2, 7.2, 0.7], 'f_cloth')
    m.cube(t, [-3.6, 12.6, 2.8], [7.2, 7.2, 0.7], 'f_cloth')
    # plastron de plaques de carapace (lamelles inclinees)
    for k in range(4):
        lame(m, t, [0, 13.0 + k * 1.6, -2.9], 6.4 - k * 0.4, 2.0, 0.6, 's_shell', rot=(14, 0, 0))
    # epaulieres : plaques d'os en eventail + pointes
    for s in (1, -1):
        bb = 'bras_' + cote(s)
        m.mirror_group('epauliere')
        for k in range(3):
            lame(m, bb, P(s, 3.8 + k * 0.4, 19.2 - k * 1.3, 0.2), 3.4, 1.0, 3.6 - k * 0.4, 'f_bone', rot=(0, 0, s * (-30 - k * 8)))
        m.horn(bb, P(s, 4.4, 19.6, 0.2), [s * 0.6, 1, 0.2], 3.4, 1.0, 'f_bone', bend=(s * 0.1, -0.2, 0.15), parts=3)
        m.mirror_group(None)
    # cape longue en lambeaux
    plan(m, t, -3.6, 3.0, 3.55, 7.2, 16.4, 'f_cloth_torn', 'south', pivot=[0, 19.4, 3.55], rotation=[10, 0, 0])
    # heaume : la tete d'un scorpion d'os, les pinces en cimier
    m.cube(h, [-2.9, 23.2, -5.4], [5.8, 1.6, 5.0], 's_shell')
    lame(m, h, [0, 24.2, -5.6], 4.6, 0.6, 2.0, 's_shell', rot=(-30, 0, 0))
    for s in (1, -1):
        m.horn(h, P(s, 2.2, 24.4, -4.6), [s * 0.5, 0.7, -0.4], 4.8, 1.2, 's_shell', bend=(s * -0.18, -0.25, 0.3), parts=4)
    # dard du scorpion en panache
    m.horn(h, [0, 24.8, -1.4], [0, 0.6, 1], 6.0, 1.2, 's_shell', bend=(0, 0.35, -0.2), parts=4)
    m.cube(h, [-0.6, 28.0, 2.0], [1.2, 1.2, 1.2], 'f_ember')
    # glaive courbe : manche, lame qui s'incurve, braise dans le fil
    a = 'arme'
    m.segment(a, [-4.0, 9.8, 7.0], [0, 0.02, -1], 15.6, 0.6, 0.6, 'f_wood')
    m.cube(a, [-4.5, 9.3, -8.8], [1.0, 1.0, 1.0], 'f_brass')
    m.segment(a, [-4.0, 9.6, -8.6], [0, 0.18, -1], 3.6, 0.35, 1.8, 'f_iron')
    m.segment(a, [-4.0, 10.2, -12.0], [0, 0.55, -1], 3.0, 0.35, 1.6, 'f_iron')
    m.segment(a, [-4.0, 11.8, -14.6], [0, 1.2, -1], 2.2, 0.35, 1.2, 'f_iron')
    m.segment(a, [-3.8, 9.0, -8.6], [0, 0.18, -1], 3.4, 0.1, 0.4, 'f_ember')


def kit_pirate(m):
    """Pirate des sables : foulard noue (pans qui flottent), bandeau sur l'oeil, anneau d'or a l'oreille, gilet de cuir
    clouté d'os, large ceinture de tissu, sabre courbe et harpon de chasse dans le dos (il chasse depuis son char)."""
    tenue_base(m)
    t, h = 'torse', 'tete'
    # gilet de cuir ouvert, cloute de petits os
    for z in (-2.6, 2.8):
        m.cube(t, [-3.5, 13.4, z], [7.0, 6.2, 0.6], 'f_leather')
    for k in range(4):
        m.cube(t, [-3.0 + k * 1.9, 18.2, -2.9], [0.6, 0.6, 0.4], 'f_bone')
    # large ceinture de tissu nouee sur le cote, pans qui pendent
    m.cube('bassin', [-3.3, 10.4, -2.0], [6.6, 2.0, 5.6], 'f_cloth')
    plan(m, 'bassin', 3.35, 5.6, -0.6, 2.0, 5.0, 'f_cloth_torn', 'east')
    # foulard noue sur la tete (entre les oreilles), deux pans qui flottent derriere
    m.cube(h, [-2.9, 23.2, -5.2], [5.8, 1.6, 4.8], 'f_cloth_dark')
    m.cube(h, [-0.8, 23.0, -0.6], [1.6, 1.6, 1.0], 'f_cloth_dark')
    lame(m, h, [0.6, 23.4, 0.6], 1.4, 5.0, 0.3, 'f_cloth_torn', rot=(150, 14, 0))
    lame(m, h, [-0.6, 23.0, 0.6], 1.2, 4.0, 0.3, 'f_cloth_torn', rot=(140, -18, 0))
    # bandeau de cuir sur l'oeil gauche et sa lanière
    m.cube(h, [0.9, 22.1, -5.8], [2.1, 1.6, 0.5], 'f_strap', pivot=[1.9, 22.9, -5.5], rotation=[0, -20, 12])
    m.segment(h, [2.6, 23.5, -5.0], [0.15, -0.2, 1], 4.6, 0.3, 0.3, 'f_strap')
    m.segment(h, [-2.6, 23.4, -5.0], [-0.15, -0.1, 1], 4.6, 0.3, 0.3, 'f_strap')
    # anneau d'or a la base de l'oreille droite
    m.cube(h, [-3.2, 23.6, -2.6], [0.4, 1.2, 1.2], 'f_brass')
    # harpon de chasse en bandouliere (pointe barbelee d'os, corde enroulee)
    m.segment(t, [-3.4, 11.0, 3.6], [0.55, 1, 0.08], 17, 0.5, 0.5, 'f_wood')
    m.horn(t, [-3.4 + 0.55 * 14.5, 11.0 + 14.5, 3.6 + 1.2], [0.5, 1, 0.08], 3.2, 1.2, 'f_bone', parts=2)
    m.horn(t, [-3.4 + 0.55 * 13.8, 11.0 + 13.8, 3.6 + 1.1], [0.9, -0.4, 0.05], 1.6, 0.6, 'f_bone', parts=1)
    for k in range(3):
        m.cube(t, [-2.2 + k * 0.3, 13.2 + k * 0.5, 3.3], [2.0, 0.6, 0.6], 'f_rope')
    # sabre courbe (main droite) : garde de laiton, lame qui s'elargit puis s'incurve
    a = 'arme'
    m.cube(a, [-4.45, 9.2, -1.0], [0.9, 1.4, 2.0], 'f_leather')
    m.cube(a, [-4.6, 9.6, -1.6], [1.2, 0.8, 0.6], 'f_brass')
    m.segment(a, [-4.0, 9.9, -2.0], [0, 0.08, -1], 4.6, 0.3, 1.4, 'f_iron')
    m.segment(a, [-4.0, 10.3, -6.4], [0, 0.35, -1], 3.6, 0.3, 1.7, 'f_iron')
    m.segment(a, [-4.0, 11.5, -9.7], [0, 0.9, -1], 2.2, 0.3, 1.2, 'f_iron')
    # la folie du desert : lunettes de laiton relevees (un verre fele), collier de dents et de vertebres,
    # epauliere de carapace herissee, couteaux plantes partout dans la ceinture, gourde de tord-boyaux
    m.cube(h, [-2.7, 24.6, -5.4], [5.4, 0.6, 0.8], 'f_strap')
    for s in (1, -1):
        box(m, h, s, 0.6, 24.2, -6.2, 1.8, 1.6, 1.2, 'f_brass')
        box(m, h, s, 0.9, 24.5, -6.3, 1.2, 1.0, 0.2, 'f_glass' if s > 0 else 'f_ember')
    for k in range(6):
        m.cube(t, [-2.6 + k * 1.0, 17.6 - abs(k - 2.5) * 0.4, -3.1], [0.6, 1.0 if k % 2 else 0.6, 0.4], 'f_bone')
    m.cube('bras_l', [3.2, 17.4, -1.6], [3.0, 1.2, 3.6], 's_shell')
    for k in range(3):
        m.horn('bras_l', [4.4 + k * 0.5, 18.6, -0.8 + k * 0.9], [0.5, 1, 0.1], 2.6 - k * 0.4, 0.9, 's_shell', parts=2)
    for k in range(3):
        m.segment('bassin', [-1.6 + k * 1.4, 12.6, -2.2], [0.1 * (k - 1), 1, -0.2], 2.6, 0.3, 0.7, 'f_iron')
        m.cube('bassin', [-1.85 + k * 1.4, 10.8, -2.3], [0.5, 1.8, 0.5], 'f_wood')
    m.cube('bassin', [2.8, 7.4, 0.6], [2.0, 2.8, 2.0], 'f_leather')
    m.cube('bassin', [3.3, 10.2, 1.1], [1.0, 0.8, 1.0], 'f_wood')
    # petit crane de gerboise pendu a la ceinture (trophee)
    m.cube('bassin', [-3.9, 7.6, -0.8], [1.4, 1.4, 1.6], 'f_bone')
    m.cube('bassin', [-3.95, 8.0, -0.9], [0.2, 0.4, 0.4], 'f_mark')


KITS = {'eclaireur': kit_eclaireur, 'pisteur': kit_pisteur, 'trappeur': kit_trappeur, 'marchand': kit_marchand, 'chef': kit_chef, 'pirate': kit_pirate}


def build(classe):
    m = Model('fennec_' + classe)
    corps(m)
    KITS[classe](m)
    return chanfrein(m)


def nu():
    m = Model('fennec')
    corps(m)
    return chanfrein(m)
