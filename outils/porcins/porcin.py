"""Le clan porcin : hommes-sangliers du grand froid.

Un meme squelette (memes noms d'os que les fennecs, les rats et les felins, pour partager les animations).
Silhouette : massive, voutee, epaules en bosse herissees d'une brosse de soies, gros ventre, jambes courtes
et epaisses sur des sabots fendus, tete basse et longue terminee par le disque du groin, defenses qui sortent
de la machoire, petits yeux de braise. Tout le monde est poilu et couvert de fourrures (ils vivent dans le froid).

Troupes (chacune a deux configurations, chacune 4 pelages) :
- fendeur : soldat a l'enorme hache de guerre a deux tetes ;
- harponneur : chasseur de mammouths, parka a col de fourrure, lunettes de neige en os, harpons et javelots ;
- chaman : sorcier du givre, masque de crane de mammouth, baton-totem a cristal de glace ;
- sonneur : porte le grand cor de guerre en defense de mammouth et la banniere de cranes (il galvanise les siens) ;
- general : armure a pointes, traine une masse cloutee et un boulet a chaine ;
- chef : le Grand Verrat, enorme, manteau d'ours blanc, couronne de defenses, tranchoir en machoire de mammouth.

Unites : pixels (16 = un bloc), dessine a l'echelle « fennec » puis agrandi. Sol a y = 0, avant vers -Z, cote +1 = os '_l'.
"""
import math
import outils_porcins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, fuseau, ovoide

#   echelle, largeur (k), voute, ventre, defenses, nom affiche
RANGS = {
    'fendeur': (1.52, 1.28, -16, 1.0, 1.0, 'Fendeur (hache de guerre)'),
    'harponneur': (1.44, 1.14, -12, 0.8, 0.8, 'Harponneur des glaces'),
    'chaman': (1.40, 1.10, -24, 1.1, 0.7, 'Groin-Sorcier du givre'),
    'sonneur': (1.48, 1.22, -14, 1.0, 0.9, 'Sonneur de cor'),
    'general': (1.74, 1.42, -14, 1.1, 1.3, 'General a pointes'),
    'chef': (1.86, 1.62, -10, 1.8, 1.5, 'Le Grand Verrat (chef)'),
}
CLASSES = list(RANGS)
# deux configurations par troupe ('' et '_b') : casque ou capuche, arme de rechange...
CONFIGS = {
    'fendeur': ('casque a cornes', 'capuche de loup'),
    'harponneur': ('harpon', 'javelots et bouclier'),
    'chaman': ('masque de crane', 'bois de cerf et tambour'),
    'sonneur': ('grand cor', 'tambour de guerre'),
    'general': ('masse et boulet', 'deux haches'),
    'chef': ('tranchoir', 'trone portatif'),
}


def cote(s):
    return 'l' if s > 0 else 'r'


# ====================================================================== corps
def corps(m, k, voute, ventre, defenses):
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 10, 1])
    b = 'bassin'
    m.cube(b, [-3.6 * k, 8.0, -2.4], [7.2 * k, 4.6, 5.8], 'f_fur')
    m.cube(b, [-3.0 * k, 7.2, -1.8], [6.0 * k, 1.4, 4.6], 'f_fur_dark')

    # ------------------------------------------------------------------ jambes courtes et epaisses, sabots fendus
    hx = 2.4 * k
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, hx, 9.4, 0.6), [-16, 0, s * -2])
        m.bone(t, c, P(s, hx + 0.2, 5.4, 0.2), [34, 0, 0])
        m.bone(p, t, P(s, hx + 0.2, 1.8, 0.4), [-18, 0, s * 2])
        m.mirror_group('jambe')
        w1 = 4.4 * k
        box(m, c, s, hx - w1 / 2 + 0.2, 5.6, -2.4, w1, 4.8, 5.2, 'f_fur')
        box(m, t, s, hx - 1.4, 2.6, -1.3, 3.0, 3.4, 3.0, 'f_fur')
        # fanon de poils au-dessus du sabot
        box(m, t, s, hx - 1.7, 1.8, -1.6, 3.6, 1.6, 3.6, 'f_fur_dark')
        # sabot fendu : deux doigts
        for dx in (-0.85, 0.85):
            box(m, p, s, hx + 0.2 + dx - 0.75, 0, -3.0, 1.5, 1.8, 3.2, 'p_hoof')
        box(m, p, s, hx - 0.9, 0.6, 0.0, 2.2, 1.0, 1.0, 'p_hoof')                  # ergot
        m.mirror_group(None)

    # ------------------------------------------------------------------ torse massif, gros ventre, bosse d'epaules
    m.bone('torse', b, [0, 12.2, 0.8], [voute, 0, 0])
    t = 'torse'
    v = ventre
    m.cube(t, [-3.9 * k, 11.4, -2.4], [7.8 * k, 4.4, 5.6], 'f_fur')
    # ventre : un oeuf qui deborde devant
    ovoide(m, t, [0, 13.8, -2.0 - 1.8 * v], [0, 14.4, 2.4], 3.6 * k * (0.8 + 0.2 * v), 'f_fur_light', n=4, ep=1.25, bouts=0.55)
    m.cube(t, [-4.5 * k, 15.4, -2.6], [9.0 * k, 4.8, 6.0], 'f_fur')
    m.cube(t, [-3.9 * k, 19.6, -1.6], [7.8 * k, 2.2, 5.0], 'f_fur_dark')
    # bosse de garrot et brosse de soies le long de l'echine
    m.cube(t, [-2.6 * k, 20.6, -0.4], [5.2 * k, 2.0, 4.0], 'f_fur_dark')
    for i in range(6):
        z = -1.0 + i * 1.3
        y = 22.4 - i * 1.25
        lame(m, t, [0, y, z], 2.6 * k - i * 0.15, 3.0 - i * 0.25, 0.8, 'p_bristle', rot=(18 + i * 8, 0, 0))

    # ------------------------------------------------------------------ cou court, tete basse et longue
    m.bone('cou', t, [0, 20.8, -0.8], [14 - voute * 0.5, 0, 0])
    m.cube('cou', [-2.6 * k * 0.9, 19.4, -3.2], [5.2 * k * 0.9, 3.4, 4.2], 'f_fur')
    m.bone('tete', 'cou', [0, 21.4, -2.4], [6, 0, 0])
    h = 'tete'
    T = 1.0
    m.cube(h, [-2.9, 19.4, -6.6], [5.8, 4.6, 5.2], 'f_fur')
    m.cube(h, [-2.4, 23.6, -6.0], [4.8, 1.0, 4.4], 'f_fur_dark')
    m.cube(h, [-2.6, 22.6, -7.0], [5.2, 1.1, 0.8], 'f_fur_dark')                   # front bas et bombe
    # long museau qui s'affine, puis le disque du groin
    m.cube(h, [-2.2, 19.6, -9.4], [4.4, 3.2, 3.0], 'f_fur')
    m.cube(h, [-1.7, 19.9, -11.0], [3.4, 2.7, 1.8], 'f_fur')
    m.cube(h, [-1.6, 22.4, -9.8], [3.2, 0.6, 3.0], 'f_fur_dark')                   # arete du chanfrein
    m.cube(h, [-1.85, 19.8, -11.6], [3.7, 2.9, 0.7], 'p_snout')
    # petits yeux de braise, enfonces sous une arcade lourde
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 1.7, 21.8, -6.75, 0.9, 0.6, 0.3, 'f_eye')
        box(m, h, s, 1.4, 22.4, -6.95, 1.6, 0.6, 0.6, 'f_fur_dark')
        m.mirror_group(None)
    # joues et favoris de poils (barbe de givre)
    for s in (1, -1):
        m.mirror_group('joue')
        lame(m, h, P(s, 2.7, 19.8, -4.6), 2.4, 2.8, 0.9, 'p_bristle', rot=(20, 0, s * -120))
        m.mirror_group(None)
    m.bone('machoire', h, [0, 19.8, -6.4])
    m.cube('machoire', [-1.8, 18.6, -10.6], [3.6, 1.3, 4.6], 'f_fur_light')
    m.cube('machoire', [-2.0, 17.6, -8.0], [4.0, 1.4, 3.0], 'p_bristle')            # barbiche sous le menton
    # defenses : sortent de la machoire, montent et se recourbent vers l'arriere
    dl = 3.6 * defenses
    for s in (1, -1):
        m.mirror_group('defense')
        m.horn('machoire', P(s, 1.8, 19.2, -9.6), [s * 0.55, 1, 0.2], dl, 0.9 + 0.25 * defenses, 'p_tusk', bend=(s * 0.05, -0.1, 0.35), parts=3)
        m.mirror_group(None)
    # oreilles pointues, a moitie tombantes
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        px, py, pz = P(s, 2.3, 23.8, -3.2)
        m.bone(o, h, [px, py, pz], [-20, s * -20, s * -48])
        m.mirror_group('oreille')
        m.cube(o, [px - 1.4, py, pz - 0.35], [2.8, 1.6, 0.7], 'f_fur')
        m.cube(o, [px - 1.0, py + 1.6, pz - 0.3], [2.0, 1.4, 0.6], 'f_fur')
        m.cube(o, [px - 0.5, py + 3.0, pz - 0.25], [1.0, 1.0, 0.5], 'f_tip')
        m.cube(o, [px - 0.9, py + 0.3, pz - 0.45], [1.8, 2.4, 0.15], 'f_ear_in')
        m.mirror_group(None)

    # ------------------------------------------------------------------ bras epais, mains a trois gros doigts
    ax = 4.2 * k + 0.2
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, ax, 19.2, 0.2), [10, 0, s * -8])
        m.bone(f, a, P(s, ax + 0.4, 14.6, 0.2), [26, 0, s * 4])
        m.bone(mn, f, P(s, ax + 0.4, 10.6, 0.2), [0, 0, 0])
        m.mirror_group('bras')
        aw = 3.0 * min(1.4, k)
        box(m, a, s, ax - 1.2, 14.6, -1.5, aw, 5.2, 3.4, 'f_fur')
        box(m, f, s, ax - 0.9, 10.8, -1.2, aw * 0.86, 4.0, 2.9, 'f_fur')
        box(m, mn, s, ax - 0.8, 8.6, -1.4, 2.8, 2.2, 3.0, 'f_fur_dark')
        for dz in (-1.2, 0.0, 1.2):
            box(m, mn, s, ax - 0.4 + (0.6 if dz == 0 else 0), 7.8, dz - 0.45 - 0.1, 1.2, 1.0, 0.9, 'p_hoof')
        m.mirror_group(None)
    m.bone('arme', 'main_r', [-(ax + 0.4), 9.8, 0.2])
    m.bone('arme_g', 'main_l', [ax + 0.4, 9.8, 0.2])

    # ------------------------------------------------------------------ petite queue en tire-bouchon, touffe au bout
    m.bone('queue1', b, [0, 11.0, 3.4], [40, 0, 0])
    m.bone('queue2', 'queue1', [0, 11.0, 5.0], [0, 60, 0])
    m.bone('queue3', 'queue2', [0, 11.0, 6.4], [0, -70, 30])
    m.segment('queue1', [0, 11.0, 3.2], [0, 0, 1], 2.0, 0.9, 0.9, 'f_fur')
    m.segment('queue2', [0, 11.0, 4.8], [0, 0, 1], 1.8, 0.8, 0.8, 'f_fur')
    fuseau(m, 'queue3', [0, 11.0, 6.2], [0, 11.0, 8.6], 1.0, 1.6, 'p_bristle', n=1, ep=1.0)
    return dict(k=k, ax=ax, hx=hx)


# ====================================================================== pieces communes
def epauliere(m, s, ax, taille, mat='c_metal', pointes=0, couches=2, fourrure=False):
    a = 'bras_' + cote(s)
    if fourrure:
        box(m, a, s, ax - 1.8, 17.6, -2.2, 3.8 * taille, 2.4, 4.4 * taille, 'c_fur_cape', pivot=P(s, ax, 18.0, 0), rotation=[0, 0, s * -14])
    for i in range(couches):
        box(m, a, s, ax - 1.6 - i * 0.2, 17.4 - i * 1.4 - taille * 0.3, -2.2 - i * 0.2, 3.6 * taille + 0.4 * i, 2.4, 4.4 * taille + 0.4 * i, mat,
            pivot=P(s, ax, 18.4, 0), rotation=[0, 0, s * -(16 + i * 8)])
    for j in range(pointes):
        z = -1.4 + j * (2.8 / max(1, pointes - 1))
        m.horn(a, P(s, ax + 1.0 * taille, 19.6, z), [s * 0.7, 1, 0.12 * (j - 1)], 3.4 * taille, 1.1, 'c_metal2', parts=2)


def pagne(m, haut, bas, larg, mat='p_wool', z0=-2.9, z1=3.7, cotes=True):
    """Jupe de fourrure longue (le froid) : devant, derriere, cotes."""
    b = 'bassin'
    H = haut - bas
    m.cube(b, [-larg / 2, bas, z0 - 0.5], [larg, H, 0.6], mat)
    m.cube(b, [-larg / 2 - 0.2, bas, z1], [larg + 0.4, H, 0.6], mat)
    if cotes:
        for s in (1, -1):
            box(m, b, s, larg / 2, bas + 0.4, z0, 0.6, H - 0.4, z1 - z0, mat)


def ceinture(m, k, mat='f_leather', boucle='c_trim'):
    m.cube('bassin', [-3.9 * k, 11.4, -2.9], [7.8 * k, 1.4, 6.8], mat)
    m.cube('bassin', [-1.1, 11.2, -3.3], [2.2, 1.8, 0.5], boucle)


def mantelet(m, k, mat='c_fur_cape', long_=4.0):
    """Col de fourrure epais sur les epaules (le froid)."""
    t = 'torse'
    m.cube(t, [-4.9 * k, 19.0, -3.0], [9.8 * k, 2.6, 7.0], mat)
    m.cube(t, [-4.6 * k, 19.0 - long_, 3.4], [9.2 * k, long_ + 0.4, 0.8], mat)
    m.cube(t, [-3.6 * k, 20.6, -2.2], [7.2 * k, 1.4, 5.4], mat)


def bottes(m, k, mat='f_wrap', cuir='f_leather'):
    for s in (1, -1):
        box(m, 'tibia_' + cote(s), s, 2.4 * k - 1.75, 1.6, -1.75, 3.8, 3.8, 3.8, mat)
        box(m, 'tibia_' + cote(s), s, 2.4 * k - 1.85, 4.6, -1.85, 4.0, 0.8, 4.0, cuir)


def brassards(m, ax, mat='f_leather'):
    for s in (1, -1):
        box(m, 'avbras_' + cote(s), s, ax - 1.1, 10.8, -1.45, 3.0, 3.0, 3.3, mat)


def plastron_cuir(m, k):
    t = 'torse'
    m.cube(t, [-4.1 * k, 15.6, -3.1], [8.2 * k, 4.2, 0.6], 'f_leather')
    m.cube(t, [-4.1 * k, 15.6, 3.3], [8.2 * k, 4.2, 0.6], 'f_leather')
    for x in (-2.2, 0, 2.2):
        m.cube(t, [x * k - 0.5, 17.2, -3.5], [1.0, 1.0, 0.5], 'c_metal')
    # baudrier en travers
    m.segment(t, [4.0 * k, 20.0, -3.2], [-0.75, -1, 0], 10.0, 1.0, 0.5, 'f_strap')


def bipenne(m, bone, x0, y0, L, R, mat='c_metal'):
    """Grande hache a deux tetes : manche vertical, deux lames en croissant (vers l'avant et l'arriere)."""
    m.segment(bone, [x0, y0, 0.2], [0, 1, 0], L, 1.0, 1.0, 'f_wood')
    yt = y0 + L - R * 0.6
    m.cube(bone, [x0 - 0.7, yt - R * 0.5, -0.6], [1.4, R * 1.0, 1.6], 'c_metal2')      # douille
    for d in (-1, 1):
        # lame : trois etages, plus large vers le tranchant
        for i, (zz, hh) in enumerate(((1.4, 0.7), (2.8, 1.0), (4.0, 1.3))):
            z0 = 0.2 + d * (0.8 + (zz - 1.4)) - (1.4 if d < 0 else 0)
            m.cube(bone, [x0 - 0.35 + i * 0.05, yt - R * hh / 2, z0], [0.7 - i * 0.1, R * hh, 1.4], mat)
        m.cube(bone, [x0 - 0.2, yt - R * 0.7, 0.2 + d * 4.6 - (0.5 if d < 0 else 0)], [0.4, R * 1.4, 0.5], 'c_trim')
    m.horn(bone, [x0, y0 + L, 0.2], [0, 1, 0], 2.4, 1.0, 'c_metal2', parts=2)
    m.cube(bone, [x0 - 0.6, y0 + 2.0, -0.4], [1.2, 3.0, 1.2], 'f_leather')


# ====================================================================== troupes
def kit_fendeur(m, d, conf):
    k, ax = d['k'], d['ax']
    t, h = 'torse', 'tete'
    plastron_cuir(m, k)
    ceinture(m, k)
    pagne(m, 11.6, 6.4, 7.4 * k)
    mantelet(m, k, 'c_fur_cape' if conf == '' else 'f_fur_dark')
    bottes(m, k)
    brassards(m, ax)
    for s in (1, -1):
        epauliere(m, s, ax, 1.05, pointes=0, couches=1, fourrure=True)
    if conf == '':
        # casque de fer rond, nasal sur le chanfrein, cornes de belier, bord de fourrure
        m.cube(h, [-3.2, 23.0, -6.9], [6.4, 2.4, 6.2], 'c_metal')
        m.cube(h, [-2.6, 25.2, -6.2], [5.2, 1.0, 4.8], 'c_metal')
        m.cube(h, [-3.4, 22.6, -7.1], [6.8, 0.8, 6.6], 'c_fur_cape')
        m.cube(h, [-0.5, 21.6, -9.2], [1.0, 1.8, 2.6], 'c_metal2')
        for s in (1, -1):
            m.horn(h, P(s, 3.0, 24.4, -3.6), [s * 0.8, 0.4, 1], 7.0, 1.6, 'f_bone', bend=(s * 0.1, -0.55, -0.4), parts=5)
    else:
        # capuche en peau de loup : la tete du loup sur le crane, la peau qui tombe dans le dos
        m.cube(h, [-3.3, 22.8, -7.0], [6.6, 2.8, 6.6], 'f_fur_dark')
        m.cube(h, [-2.0, 23.4, -10.0], [4.0, 1.8, 3.2], 'f_fur_dark')                 # museau du loup
        m.cube(h, [-1.4, 23.0, -10.6], [2.8, 0.8, 0.8], 'p_tusk')                     # crocs
        for s in (1, -1):
            box(m, h, s, 1.4, 25.4, -5.8, 1.2, 1.8, 0.6, 'f_fur_dark')
            box(m, h, s, 2.0, 24.2, -7.2, 0.6, 0.5, 0.3, 'p_ember')                   # yeux de verre rouge
        m.cube(t, [-3.4 * k, 10.0, 3.6], [6.8 * k, 12.0, 0.6], 'f_fur_dark', pivot=[0, 22, 3.6], rotation=[8, 0, 0])
    # la grande hache a deux tetes (main droite)
    bipenne(m, 'arme', -(ax + 0.4), 2.0, 24.0, 7.0)


def kit_harponneur(m, d, conf):
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    # parka de cuir longue, bordee de fourrure en bas
    m.cube(t, [-4.3 * k, 11.4, -3.0], [8.6 * k, 8.6, 0.5], 'f_leather')
    m.cube(t, [-4.3 * k, 11.4, 3.2], [8.6 * k, 8.6, 0.5], 'f_leather')
    pagne(m, 12.0, 5.0, 7.6 * k, mat='f_leather')
    pagne(m, 6.0, 4.0, 8.0 * k, mat='c_fur_cape', z0=-3.3, z1=4.1)
    ceinture(m, k, 'f_strap', 'f_bone')
    bottes(m, k, 'c_fur_cape')
    brassards(m, ax, 'f_wrap')
    # capuche relevee avec un large col de fourrure autour du visage
    m.cube(h, [-3.3, 22.4, -6.6], [6.6, 3.2, 6.4], 'f_leather')
    n = 9
    for i in range(n):
        a = -140 + i * 280 / (n - 1)
        fx = -math.sin(math.radians(a)) * 3.6
        fy = 21.8 + math.cos(math.radians(a)) * 3.4
        lame(m, h, [fx, fy, -6.4], 2.6, 2.4, 0.9, 'c_fur_cape', rot=(-10, 0, a))
    # lunettes de neige en os (fentes)
    m.cube(h, [-3.0, 21.6, -7.0], [6.0, 1.0, 0.5], 'f_bone')
    for s in (1, -1):
        box(m, h, s, 1.2, 21.95, -7.1, 1.4, 0.3, 0.2, 'f_tip')
    # rouleau de corde a la hanche
    for i in range(3):
        box(m, b, 1, 3.6 * k - 0.2, 7.4 + i * 0.6, -1.6, 1.0, 0.6, 3.4, 'f_rope')
    if conf == '':
        # harpon barbele (main droite) relie a la corde
        a = 'arme'
        x0 = -(ax + 0.4)
        m.segment(a, [x0, 2.0, 0.2], [0, 1, -0.02], 26, 0.8, 0.8, 'f_wood')
        m.horn(a, [x0, 27.6, 0.0], [0, 1, 0], 4.0, 1.4, 'f_bone', parts=2)
        for s in (1, -1):
            m.horn(a, [x0, 27.6, 0.0], [0, -1, s * 0.9], 1.8, 0.6, 'f_bone', parts=1)
        m.segment(a, [x0, 26.0, 0.2], [0, -1, 0.5], 8.0, 0.25, 0.25, 'f_rope')
        # carquois de javelots dans le dos
        m.cube(t, [-1.6, 12.4, 3.6], [3.2, 6.0, 2.2], 'f_leather', pivot=[0, 16, 4], rotation=[0, 0, -18])
        for i in range(4):
            m.segment(t, [-0.9 + i * 0.6, 14.0, 4.6], [-0.38, 1, 0.08], 12.0, 0.4, 0.4, 'f_wood')
            m.horn(t, [-0.9 + i * 0.6 - 0.38 * 11.0, 25.0, 5.4], [-0.38, 1, 0.08], 1.8, 0.7, 'c_metal', parts=1)
    else:
        # trois javelots en main et un bouclier rond en peau tendue
        a = 'arme'
        x0 = -(ax + 0.4)
        for i, dz in enumerate((-0.6, 0.2, 1.0)):
            m.segment(a, [x0 + (i - 1) * 0.3, 3.0, dz], [0, 1, -0.03], 18, 0.55, 0.55, 'f_wood')
            m.horn(a, [x0 + (i - 1) * 0.3, 21.0, dz - 0.5], [0, 1, 0], 2.0, 0.8, 'c_metal', parts=1)
        g = 'arme_g'
        x1 = ax + 1.8
        m.cube(g, [x1, 6.6, -4.0], [0.6, 8.0, 8.0], 'p_hide')
        m.cube(g, [x1, 7.8, -5.2], [0.6, 5.6, 10.4], 'p_hide')
        m.cube(g, [x1 - 0.2, 5.4, -2.6], [0.6, 10.4, 5.2], 'f_wood')
        m.cube(g, [x1 + 0.4, 9.6, -0.8], [0.6, 1.6, 1.6], 'c_metal')


def kit_chaman(m, d, conf):
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    # robe de peaux cousues jusqu'au sol, cape de laine
    m.cube(t, [-4.2 * k, 11.4, -3.0], [8.4 * k, 8.6, 0.5], 'p_hide')
    m.cube(t, [-4.2 * k, 11.4, 3.2], [8.4 * k, 8.6, 0.5], 'p_hide')
    pagne(m, 12.0, 0.4, 7.4 * k, mat='p_hide', z0=-3.0, z1=3.8)
    m.cube(t, [-5.0 * k, 4.0, 3.9], [10.0 * k, 16.4, 0.7], 'p_wool', pivot=[0, 20.4, 3.9], rotation=[8, 0, 0])
    mantelet(m, k, 'p_wool', long_=2.0)
    # givre sur les epaules et la cape
    for s in (1, -1):
        box(m, t, s, 2.0 * k, 21.2, -2.6, 3.0 * k, 0.6, 5.6, 'p_frost')
    # collier de defenses et de petits cranes
    for i in range(7):
        x = -3.0 + i * 1.0
        y = 18.4 - abs(x) * -0.3 - 1.6
        m.horn(t, [x * k, y, -3.4], [0, -1, -0.2], 1.6, 0.6, 'p_tusk', parts=1)
    for x in (-2.0, 0.0, 2.0):
        m.cube(t, [x * k - 0.6, 15.4, -3.6], [1.2, 1.2, 0.9], 'f_bone')
    if conf == '':
        # masque fait d'un crane de jeune mammouth, petites defenses, orbites qui brillent de givre
        m.cube(h, [-3.4, 21.2, -7.6], [6.8, 4.6, 5.2], 'f_bone')
        m.cube(h, [-2.0, 19.6, -9.4], [4.0, 2.8, 2.0], 'f_bone')
        for s in (1, -1):
            box(m, h, s, 1.0, 22.6, -7.75, 1.4, 1.0, 0.2, 'c_gem')
            m.horn(h, P(s, 1.8, 20.2, -9.0), [s * 0.4, -0.5, -1], 5.0, 1.0, 'p_tusk', bend=(0, 0.35, 0.05), parts=3)
        m.segment(h, [0, 19.8, -9.6], [0, -1, -0.3], 6.0, 1.4, 1.2, 'p_skin')         # trompe pendante
    else:
        # bois de cerf, bandeau de laine, tambour de chamane (main gauche)
        m.cube(h, [-3.1, 22.8, -6.9], [6.2, 1.2, 5.8], 'c_cloth2')
        for s in (1, -1):
            p0 = m.horn(h, P(s, 2.0, 24.0, -4.0), [s * 0.6, 1, 0.2], 5.0, 1.0, 'f_bone', bend=(s * 0.1, 0, 0.1), parts=2)
            m.horn(h, p0, [s * 0.2, 1, 0.6], 3.0, 0.6, 'f_bone', parts=2)
            m.horn(h, P(s, 2.0 + 1.3, 26.4, -3.6), [s * 0.2, 1, -0.6], 2.6, 0.6, 'f_bone', parts=1)
        g = 'arme_g'
        x1 = ax + 1.6
        m.cube(g, [x1, 6.4, -3.2], [1.6, 6.4, 6.4], 'f_wood')
        m.cube(g, [x1 + 1.5, 6.8, -2.8], [0.3, 5.6, 5.6], 'p_hide')
        m.cube(g, [x1 + 1.7, 8.8, -0.8], [0.2, 1.6, 1.6], 'p_paint')
    # baton-totem : un crane de sanglier et un cristal de glace qui luit, des os qui pendent
    a = 'arme'
    x0 = -(ax + 0.4)
    m.segment(a, [x0, 0.6, 0.2], [0, 1, -0.04], 26, 0.9, 0.9, 'f_wood')
    m.cube(a, [x0 - 1.4, 25.4, -2.2], [2.8, 2.6, 3.6], 'f_bone')
    m.cube(a, [x0 - 0.9, 25.6, -3.4], [1.8, 1.8, 1.4], 'f_bone')
    for s in (1, -1):
        m.horn(a, [x0 + s * 1.0, 25.8, -3.2], [s * 0.4, 1, -0.3], 2.4, 0.6, 'p_tusk', parts=2)
    m.cube(a, [x0 - 0.8, 28.0, -1.0], [1.6, 3.2, 1.6], 'c_gem', pivot=[x0, 29.6, -0.2], rotation=[0, 45, 0])
    m.horn(a, [x0, 31.0, -0.2], [0, 1, 0], 1.8, 1.2, 'c_gem', parts=1)
    for dz in (-1.4, 1.4):
        m.segment(a, [x0, 24.8, dz], [0, -1, 0], 3.0, 0.2, 0.2, 'f_rope')
        m.cube(a, [x0 - 0.4, 21.2, dz - 0.4], [0.8, 0.8, 0.8], 'f_bone')


def kit_sonneur(m, d, conf):
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    plastron_cuir(m, k)
    ceinture(m, k)
    pagne(m, 11.6, 6.0, 7.4 * k)
    mantelet(m, k, 'c_fur_cape')
    bottes(m, k)
    brassards(m, ax)
    # bonnet de fourrure a rabats, plumes de corbeau
    m.cube(h, [-3.2, 22.8, -6.8], [6.4, 2.8, 6.2], 'c_fur_cape')
    for s in (1, -1):
        box(m, h, s, 2.6, 19.8, -5.6, 0.8, 3.4, 3.4, 'c_fur_cape')
    for i in range(3):
        lame(m, h, [0.6 * (i - 1), 25.4, -1.4], 0.9, 4.0, 0.3, 'c_feather', rot=(-30, 0, (i - 1) * 18))
    # banniere de cranes dans le dos : une hampe, une traverse, une peau peinte, des cranes
    m.segment(t, [1.2, 10.0, 4.0], [0, 1, 0.05], 30, 0.8, 0.8, 'f_wood')
    m.segment(t, [-3.6, 37.0, 5.4], [1, 0, 0], 9.6, 0.6, 0.6, 'f_wood')
    m.cube(t, [-3.4, 26.6, 5.2], [9.2, 10.0, 0.4], 'p_hide')
    m.cube(t, [0.0, 38.6, 4.2], [2.4, 2.2, 2.6], 'f_bone')
    for x in (-3.6, 6.0):
        m.horn(t, [x, 37.0, 5.4], [0, -1, 0], 3.0, 0.8, 'p_tusk', parts=2)
    if conf == '':
        # grand cor de guerre : une defense de mammouth creusee, cerclee de bronze (main gauche)
        g = 'arme_g'
        x1 = ax + 1.2
        p0 = [x1, 9.4, -3.0]
        m.horn(g, p0, [0, 0.2, -1], 12.0, 2.8, 'p_tusk', bend=(0, 0.3, 0.2), parts=5)
        m.horn(g, p0, [0, -0.1, 1], 3.0, 2.6, 'p_tusk', parts=1)
        for i, zz in enumerate((-3.0, -6.0)):
            m.cube(g, [x1 - 1.4 + i * 0.2, 8.0 + i * 0.6, zz - 0.4], [2.8 - i * 0.4, 2.8 - i * 0.4, 0.8], 'c_trim')
        # masse a pointes (main droite)
        a = 'arme'
        x0 = -(ax + 0.4)
        m.segment(a, [x0, 3.0, 0.2], [0, 1, -0.05], 13, 0.9, 0.9, 'f_wood')
        m.cube(a, [x0 - 1.4, 14.6, -1.6], [2.8, 3.2, 2.8], 'c_metal')
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            m.horn(a, [x0 + dx * 1.3, 16.2, -0.2 + dz * 1.3], [dx, 0.2, dz], 1.8, 0.8, 'c_metal2', parts=1)
    else:
        # gros tambour de guerre sur le ventre, deux mailloches d'os
        m.cube(t, [-3.6, 11.8, -7.6], [7.2, 6.4, 4.2], 'p_hide')
        m.cube(t, [-3.8, 12.2, -7.8], [7.6, 5.6, 0.4], 'f_wood')
        m.cube(t, [-3.8, 12.2, -3.6], [7.6, 5.6, 0.4], 'f_wood')
        for s in (1, -1):
            box(m, t, s, 3.6, 12.0, -7.4, 0.4, 6.0, 3.8, 'f_rope')
        for bone, x0 in (('arme', -(ax + 0.4)), ('arme_g', ax + 0.4)):
            m.segment(bone, [x0, 8.0, 0.2], [0, 1, -0.6], 6.0, 0.6, 0.6, 'f_bone')
            m.cube(bone, [x0 - 0.8, 12.4, -3.6], [1.6, 1.6, 1.6], 'f_bone')


def kit_general(m, d, conf):
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    # armure de plaques herissee de pointes
    m.cube(t, [-4.6 * k, 15.2, -3.2], [9.2 * k, 5.2, 0.7], 'c_metal')
    m.cube(t, [-4.0 * k, 11.8, -3.0], [8.0 * k, 3.4, 0.6], 'c_metal2')
    m.cube(t, [-4.6 * k, 15.2, 3.2], [9.2 * k, 5.2, 0.6], 'c_metal')
    for x in (-2.6, 0.0, 2.6):
        m.horn(t, [x * k, 17.6, -3.4], [0, 0.1, -1], 2.4, 1.0, 'c_metal2', parts=2)
    for x in (-2.4, 0.0, 2.4):
        m.horn(t, [x * k, 18.6, 3.8], [0, 0.4, 1], 2.2, 0.9, 'c_metal2', parts=2)
    m.cube(t, [-3.2 * k, 19.6, -3.0], [6.4 * k, 1.8, 6.2], 'c_metal2')              # gorgerin
    for s in (1, -1):
        epauliere(m, s, ax, 1.3, pointes=3, couches=3)
        box(m, 'avbras_' + cote(s), s, ax - 1.1, 10.6, -1.5, 3.1, 3.4, 3.4, 'c_metal')
        m.horn('avbras_' + cote(s), P(s, ax + 1.9, 12.4, 0.2), [s * 1, 0, 0], 1.8, 0.8, 'c_metal2', parts=1)
        box(m, 'cuisse_' + cote(s), s, 2.4 * k - 2.4, 6.0, -2.9, 4.6 * k, 3.8, 0.6, 'c_metal')
        m.horn('cuisse_' + cote(s), P(s, 2.4 * k, 6.4, -3.0), [0, 0.3, -1], 2.0, 1.0, 'c_metal2', parts=1)   # genouillere a pointe
        box(m, 'tibia_' + cote(s), s, 2.4 * k - 1.75, 1.6, -1.75, 3.8, 3.6, 3.8, 'c_metal')
    pagne(m, 11.6, 6.0, 8.0 * k, mat='c_chain')
    ceinture(m, k, 'f_leather', 'f_bone')
    # cape de fourrure d'ours en lambeaux
    m.cube(t, [-4.4 * k, 4.0, 3.9], [8.8 * k, 16.8, 0.7], 'p_wool', pivot=[0, 20.6, 3.9], rotation=[12, 0, 0])
    # heaume : cloche de fer fermee devant le chanfrein, couronne de pointes, deux defenses forgees
    m.cube(h, [-3.3, 21.0, -7.2], [6.6, 4.6, 6.6], 'c_metal')
    m.cube(h, [-2.4, 19.8, -11.4], [4.8, 3.4, 4.4], 'c_metal')
    m.cube(h, [-1.9, 19.9, -12.7], [3.8, 2.8, 1.4], 'c_metal2')
    for s in (1, -1):
        box(m, h, s, 1.2, 22.6, -7.35, 1.4, 0.4, 0.2, 'f_eye')                       # fentes ou luisent les yeux
    for i, a in enumerate((-50, -25, 0, 25, 50)):
        m.horn(h, [-math.sin(math.radians(a)) * 2.6, 25.4, -4.0 + abs(a) * 0.02], [-math.sin(math.radians(a)), 1, 0.15], 3.6 - abs(a) * 0.02, 1.2, 'c_metal2', parts=2)
    for s in (1, -1):
        m.horn(h, P(s, 2.6, 21.0, -9.0), [s * 0.6, 1, 0.4], 5.0, 1.3, 'c_metal2', bend=(0, -0.1, 0.3), parts=3)
    if conf == '':
        # traine une enorme masse cloutee (main droite) : la tete touche le sol, derriere lui
        a = 'arme'
        x0 = -(ax + 0.4)
        m.segment(a, [x0, 10.0, 0.2], [0, -1, 0.7], 11.0, 1.4, 1.4, 'f_wood')
        cz = 0.2 + 0.57 * 11.0 + 2.0
        m.cube(a, [x0 - 2.4, -1.4, cz - 2.6], [4.8, 4.6, 5.6], 'c_metal', pivot=[x0, 1.0, cz], rotation=[-35, 0, 0])
        for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, 0, 1), (0.7, 0.7, 0), (-0.7, 0.7, 0)):
            m.horn(a, [x0 + dx * 2.2, 1.0 + dy * 2.2, cz + dz * 2.6], [dx, dy, dz + 0.01], 2.2, 1.0, 'c_metal2', parts=2)
        # boulet a chaine (main gauche), qui roule au sol
        g = 'arme_g'
        x1 = ax + 0.4
        m.cube(g, [x1 - 0.8, 7.0, -0.8], [1.6, 3.0, 1.6], 'f_wood')
        for i in range(5):
            m.cube(g, [x1 - 0.4 + (i % 2) * 0.1, 6.4 - i * 1.3, 0.2 + i * 0.9], [0.8, 1.4, 0.8], 'c_chain', pivot=[x1, 6.4 - i * 1.3, 0.2 + i * 0.9], rotation=[40, 0, 0])
        m.cube(g, [x1 - 2.0, -0.2, 3.6], [4.0, 4.0, 4.0], 'c_metal')
        for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, 0, 1), (0, 0, -1)):
            m.horn(g, [x1 + dx * 1.9, 1.8 + dy * 1.9, 5.6 + dz * 1.9], [dx, dy, dz + 0.01], 1.6, 0.9, 'c_metal2', parts=1)
        # tranchoir en travers du dos
        m.cube(t, [-1.0, 10.0, 4.8], [7.0, 14.0, 0.6], 'c_metal', pivot=[0, 17, 5], rotation=[0, 0, 28])
        m.cube(t, [-0.6, 24.0, 4.9], [1.2, 5.0, 0.8], 'f_wood', pivot=[0, 17, 5], rotation=[0, 0, 28])
    else:
        # deux grandes haches de guerre trainees (une dans chaque main)
        for bone, x0 in (('arme', -(ax + 0.4)), ('arme_g', ax + 0.4)):
            m.segment(bone, [x0, 10.0, 0.2], [0, -1, 0.6], 13.0, 1.1, 1.1, 'f_wood')
            cz = 0.2 + 0.51 * 13.0
            m.cube(bone, [x0 - 0.4, -0.4, cz - 1.0], [0.8, 6.4, 5.4], 'c_metal', pivot=[x0, 2.0, cz], rotation=[-30, 0, 0])
            m.cube(bone, [x0 - 0.25, -0.8, cz + 3.8], [0.5, 7.4, 1.0], 'c_trim', pivot=[x0, 2.0, cz], rotation=[-30, 0, 0])
            m.horn(bone, [x0, 1.2, cz - 1.2], [0, 0.2, -1], 2.0, 0.9, 'c_metal2', parts=1)


def kit_chef(m, d, conf):
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    # un ventre enorme (deja dans le corps), une ceinture qui craque, des chaines de trophees
    m.cube(b, [-4.4 * k, 10.6, -3.6], [8.8 * k, 1.8, 7.6], 'f_leather')
    m.cube(b, [-1.8, 10.2, -4.4], [3.6, 2.8, 0.7], 'c_trim')
    m.cube(b, [-1.0, 10.8, -4.5], [2.0, 1.6, 0.4], 'p_tusk')
    pagne(m, 11.0, 5.0, 8.6 * k, mat='p_wool', z0=-3.6, z1=4.4)
    bottes(m, k, 'c_fur_cape')
    # manteau d'ours blanc : la tete de l'ours sur l'epaule gauche, la peau jusqu'au sol
    m.cube(t, [-4.8 * k, 1.6, 4.4], [9.6 * k, 19.8, 0.9], 'c_fur_cape', pivot=[0, 21.4, 4.4], rotation=[9, 0, 0])
    m.cube(t, [-5.6 * k, 19.0, -3.4], [11.2 * k, 3.0, 8.4], 'c_fur_cape')
    ox = 3.4 * k
    m.cube(t, [ox - 1.0, 21.2, -3.4], [4.6, 3.8, 4.6], 'c_fur_cape')
    m.cube(t, [ox - 0.2, 21.4, -6.0], [3.0, 2.4, 2.8], 'c_fur_cape')
    m.cube(t, [ox + 0.6, 21.2, -6.6], [1.4, 0.9, 0.7], 'f_tip')
    for dx in (-0.6, 3.0):
        m.cube(t, [ox + dx, 24.8, -2.2], [1.2, 1.2, 0.6], 'c_fur_cape')
    # chaines de trophees : defenses, griffes, petits cranes
    for i in range(9):
        x = -4.0 + i * 1.0
        m.horn(t, [x * k, 17.8 + abs(x) * 0.4, -3.6 - (4 - abs(x)) * 0.2], [0, -1, -0.2], 1.8, 0.7, 'p_tusk' if i % 2 else 'f_bone', parts=1)
    # bagues de bronze sur les defenses, couronne de defenses et de fer
    m.cube(h, [-3.4, 23.4, -7.0], [6.8, 1.2, 6.6], 'c_trim')
    m.cube(h, [-0.6, 23.5, -7.3], [1.2, 1.0, 0.4], 'c_gem')
    for i, a in enumerate((-60, -30, 0, 30, 60)):
        m.horn(h, [-math.sin(math.radians(a)) * 3.0, 24.4, -6.4 + abs(a) * 0.04], [-math.sin(math.radians(a)) * 0.6, 1, 0.2], 3.4 if i % 2 else 4.6, 1.0, 'p_tusk', bend=(0, 0, 0.15), parts=2)
    # double menton et favoris de vieux verrat
    m.cube(h, [-2.6, 17.4, -8.6], [5.2, 2.4, 4.2], 'p_bristle')
    for s in (1, -1):
        box(m, 'machoire', s, 1.2, 18.8, -9.0, 1.4, 0.9, 1.0, 'c_trim')            # anneaux sur les defenses
    if conf == '':
        # tranchoir taille dans une machoire de mammouth (main droite), corne a boire (main gauche)
        a = 'arme'
        x0 = -(ax + 0.4)
        m.segment(a, [x0, 6.0, 0.2], [0, 1, -0.05], 10, 1.2, 1.2, 'f_leather')
        m.cube(a, [x0 - 0.6, 15.6, -7.6], [1.2, 9.6, 9.4], 'f_bone')
        m.cube(a, [x0 - 0.4, 15.0, -8.6], [0.8, 10.6, 1.4], 'c_metal')
        for i in range(4):
            m.cube(a, [x0 - 0.7, 24.6, -6.6 + i * 2.2], [1.4, 1.4, 1.4], 'p_tusk')
        g = 'arme_g'
        x1 = ax + 1.0
        m.horn(g, [x1, 9.8, -1.0], [0.2, 0.6, -1], 7.0, 2.0, 'p_tusk', bend=(0, -0.3, 0.2), parts=4)
        m.cube(g, [x1 - 1.2, 9.0, -2.2], [2.4, 2.4, 0.6], 'c_trim')
    else:
        # porte son trone : un siege d'os et de defenses accroche dans le dos, et brandit une enorme masse d'os
        m.cube(t, [-4.0 * k, 9.0, 5.6], [8.0 * k, 8.0, 3.6], 'f_bone')
        m.cube(t, [-3.4 * k, 17.0, 8.4], [6.8 * k, 9.0, 1.4], 'f_bone')
        for s in (1, -1):
            m.horn(t, P(s, 3.4 * k, 25.0, 9.0), [s * 0.5, 1, 0.3], 5.0, 1.6, 'p_tusk', bend=(s * -0.15, 0, -0.1), parts=3)
        m.cube(t, [-2.6 * k, 18.0, 9.8], [5.2 * k, 6.0, 0.4], 'c_cloth')
        a = 'arme'
        x0 = -(ax + 0.4)
        m.segment(a, [x0, 4.0, 0.2], [0, 1, -0.05], 14, 1.4, 1.4, 'f_bone')
        m.cube(a, [x0 - 2.0, 17.4, -2.2], [4.0, 5.0, 4.4], 'f_bone')
        for s in (1, -1):
            m.horn(a, [x0 + s * 1.8, 21.0, -1.6], [s * 1, 0.4, -0.4], 3.4, 1.2, 'p_tusk', parts=2)


KITS = {'fendeur': kit_fendeur, 'harponneur': kit_harponneur, 'chaman': kit_chaman, 'sonneur': kit_sonneur,
        'general': kit_general, 'chef': kit_chef}

VIVES = ('f_eye', 'f_nose', 'c_gem', 'p_ember', 'p_bristle', 'c_feather', 'f_ear_in', 'p_frost')


def agrandir(m, e):
    for b in m.bones:
        b.pivot = [x * e for x in b.pivot]
        for c in b.cubes:
            c.origin = [x * e for x in c.origin]
            c.size = [x * e for x in c.size]
            if c.pivot:
                c.pivot = [x * e for x in c.pivot]
    return m


# Prise en main : l'arme part en avant du poing (manche perpendiculaire a l'avant-bras, comme une vraie prise),
# pour qu'a l'attaque ce soit la lame / la tete qui frappe et pas le poing. (main droite, main gauche) en degres.
PRISES = {
    'fendeur': ((80, 0), (80, 0)), 'harponneur': ((0, 0), (0, 0)), 'chaman': ((0, 0), (0, 0)),
    'sonneur': ((80, 0), (50, 50)), 'general': ((0, 0), (0, 0)), 'chef': ((80, 0), (80, 0)),
}


def tenir(m, prise):
    """Oriente les os 'arme' et 'arme_g' (les animations s'ajoutent a cette pose de repos)."""
    for nom, r in zip(('arme', 'arme_g'), prise):
        if r:
            m.by_name[nom].rotation[0] -= r  # vers l'avant (la bete regarde vers -Z)


def build(rang, conf=''):
    ech, k, voute, ventre, defenses, _ = RANGS[rang]
    m = Model('porcin_' + rang + conf)
    d = corps(m, k, voute, ventre, defenses)
    KITS[rang](m, d, conf)
    tenir(m, PRISES[rang][0 if conf == '' else 1])
    agrandir(m, ech)
    return chanfrein(m, sauf=VIVES)
