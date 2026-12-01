"""Le clan des kobolds : petits canins des terres gelees, eleveurs de tigres a dents de sabre.

Ils servent l'etre le plus fort de la region (le Grand Yeti) : celui qui le bat et rapporte son coeur
devient leur maitre.

Corps : petit bipede trapu, tres voute, digitigrade ; tete de chacal-loup au long museau, machoire forte,
oreilles pointues dressees ; epaisse collerette de fourrure (le froid) ; queue touffue relevee en crosse
comme celle des chiens de traineau. Memes noms d'os que les fennecs et les rats (animations partagees).
Unites : pixels (16 = un bloc), dessine a l'echelle « fennec » puis reduit (ECHELLE). Sol a y = 0, avant vers -Z.
"""
import math
import chemins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, fuseau

#   echelle, largeur du corps, voute (deg), nom affiche
RANGS = {
    'chasseur': (0.86, 1.0, -24, 'Chasseur des neiges'),
    'guerrier': (0.9, 1.12, -22, 'Croc-de-Givre (guerrier)'),
    'chaman': (0.86, 0.98, -30, 'Chaman du Givre'),
    'dresseur': (0.88, 1.05, -22, 'Maitre-Crocs (dresseur)'),
    'ecraseur': (1.04, 1.38, -20, 'Ecraseur (brute)'),
    'chef': (1.0, 1.22, -18, 'Chef de Meute'),
}
CLASSES = list(RANGS)


def cote(s):
    return 'l' if s > 0 else 'r'


def plan(m, bone, x, y, z, sx, sy, mat, face='north', **kw):
    if face in ('north', 'south'):
        return m.cube(bone, [x, y, z], [sx, sy, 0], mat, faces=[face], **kw)
    return m.cube(bone, [x, y, z], [0, sy, sx], mat, faces=[face], **kw)


# ====================================================================== corps
def corps(m, k, voute):
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 11, 1])
    b = 'bassin'
    m.cube(b, [-3.0 * k, 9.0, -1.6], [6.0 * k, 4.4, 4.8], 'f_fur')
    m.cube(b, [-2.5 * k, 8.3, -1.1], [5.0 * k, 1.4, 3.9], 'f_fur_light')

    # ------------------------------------------------------------------ jambes de chien (digitigrades, jarret marque)
    hx = 2.2 * k
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, hx, 10.4, 0.6), [-26, 0, s * -4])
        m.bone(t, c, P(s, hx + 0.2, 5.8, 0.4), [52, 0, 0])
        m.bone(p, t, P(s, hx + 0.2, 1.8, 0.6), [-26, 0, s * 3])
        m.mirror_group('jambe')
        w1 = 3.6 * k
        box(m, c, s, hx - w1 / 2 + 0.1, 7.4, -2.0, w1, 3.8, 4.6, 'f_fur')
        box(m, c, s, hx - w1 * 0.36, 5.4, -1.4, w1 * 0.72, 2.4, 3.4, 'f_fur')
        box(m, t, s, hx - 0.95, 3.6, -0.7, 2.0, 2.6, 2.2, 'f_fur')
        box(m, t, s, hx - 0.75, 1.6, -0.5, 1.6, 2.4, 1.8, 'f_fur_dark')
        # patte large (la neige) : coussinets, griffes noires
        box(m, p, s, hx - 1.2, 0, -3.2, 2.6, 1.3, 3.9, 'f_fur_dark')
        for dx in (-0.8, 0.0, 0.8):
            m.horn(p, P(s, hx + 0.1 + dx, 0.4, -3.3), [0, -0.3, -1], 1.1, 0.5, 'f_claw', parts=1)
        # touffes de poils aux chevilles
        lame(m, t, P(s, hx + 0.2, 2.6, 1.0), 2.0, 1.8, 0.5, 'f_fur_light', rot=(120, 0, 0))
        m.mirror_group(None)

    # ------------------------------------------------------------------ torse trapu et voute
    m.bone('torse', b, [0, 12.6, 0.8], [voute, 0, 0])
    t = 'torse'
    m.cube(t, [-2.8 * k, 12.0, -1.7], [5.6 * k, 3.6, 4.2], 'f_fur')
    m.cube(t, [-3.4 * k, 15.0, -2.3], [6.8 * k, 4.6, 5.2], 'f_fur')
    m.cube(t, [-2.4 * k, 15.0, -2.7], [4.8 * k, 3.8, 0.8], 'f_fur_light')
    m.cube(t, [-3.0 * k, 19.0, -1.9], [6.0 * k, 1.6, 4.2], 'f_fur')

    # ------------------------------------------------------------------ cou, collerette epaisse, tete de loup
    m.bone('cou', t, [0, 20.2, -0.2], [18 - voute * 0.5, 0, 0])
    m.cube('cou', [-1.9 * k, 19.4, -2.2], [3.8 * k, 3.2, 3.6], 'f_fur')
    # collerette : un col plein + des meches tout autour (le froid)
    m.cube('cou', [-2.9 * k, 18.6, -2.8], [5.8 * k, 2.4, 5.0], 'c_mane')
    for i in range(7):
        a = -150 + i * 50
        x = -math.sin(math.radians(a)) * 2.8 * k
        z = -0.3 + math.cos(math.radians(a)) * -2.4
        lame(m, 'cou', [x, 18.4, z], 2.4, 2.6, 0.6, 'c_mane_tuft', rot=(math.cos(math.radians(a)) * 40, 0, a * 0.5))

    m.bone('tete', 'cou', [0, 22.2, -1.4], [-6 - voute * 0.3, 0, 0])
    h = 'tete'
    m.cube(h, [-2.5, 20.6, -5.0], [5.0, 4.0, 4.4], 'f_fur')
    m.cube(h, [-2.1, 24.2, -4.4], [4.2, 0.8, 3.2], 'f_fur_dark')
    m.cube(h, [-2.3, 23.0, -5.4], [4.6, 1.0, 0.6], 'f_fur_dark')          # arcades
    for s in (1, -1):
        m.mirror_group('joue')
        lame(m, h, P(s, 2.3, 20.8, -3.0), 1.8, 2.6, 1.2, 'f_fur_light', rot=(10, 0, s * -62))
        lame(m, h, P(s, 2.0, 20.5, -1.8), 1.6, 2.4, 1.0, 'f_fur_light', rot=(30, 0, s * -96))
        m.mirror_group(None)
    # long museau de loup, droit, qui s'affine ; truffe noire
    fuseau(m, h, [0, 22.2, -4.6], [0, 21.5, -10.2], 3.2, 1.7, 'f_fur', n=3, ep=0.82)
    fuseau(m, h, [0, 21.1, -4.8], [0, 20.9, -9.8], 2.8, 1.5, 'f_fur_light', n=2, ep=0.55)
    m.cube(h, [-0.7, 21.3, -11.0], [1.4, 1.0, 0.9], 'f_nose')
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 1.1, 22.5, -5.3, 1.3, 0.8, 0.3, 'f_eye', pivot=P(s, 1.7, 22.9, -5.2), rotation=[0, s * -22, s * 14])
        m.segment(h, P(s, 1.3, 22.3, -5.45), [s * 0.1, -0.2, -1], 2.6, 0.35, 0.3, 'f_mark')
        m.mirror_group(None)
    # machoire forte, crocs qui depassent
    m.bone('machoire', h, [0, 20.6, -4.6])
    fuseau(m, 'machoire', [0, 20.3, -4.6], [0, 20.1, -9.4], 2.4, 1.2, 'f_fur_light', n=2, ep=0.5)
    for s in (1, -1):
        m.horn(h, P(s, 0.75, 21.0, -9.0), [0, -1, 0.05], 1.3, 0.45, 'k_tooth', parts=1)
        m.horn('machoire', P(s, 0.6, 20.6, -8.4), [0, 1, 0.1], 1.0, 0.4, 'k_tooth', parts=1)

    # ------------------------------------------------------------------ oreilles pointues dressees (triangles, comme les fennecs mais petites)
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        bx_, by_, bz_ = P(s, 1.6, 24.2, -2.6)
        m.bone(o, h, [bx_, by_, bz_], [-6, s * -8, s * -16])
        m.mirror_group('oreille')
        H, Lb = 4.2, 3.4
        m.cube(o, [bx_ - Lb / 2, by_, bz_ - 0.3], [Lb, H, 0.6], 'f_ear_h')
        lame(m, o, [bx_, by_ - 0.3, bz_ - 0.45], Lb * 0.7, H * 0.5, 0, 'f_ear_touffe', rot=(-14, 0, 0), faces=['north'])
        m.cube(o, [bx_ - 1.0, by_ - 0.2, bz_ + 0.1], [2.0, 2.0, 0.6], 'f_fur')
        m.mirror_group(None)

    # ------------------------------------------------------------------ bras courts et forts
    ax = 3.3 * k + 0.2
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, ax, 19.0, 0.2), [14, 0, s * -8])
        m.bone(f, a, P(s, ax + 0.6, 14.6, 0.2), [36, 0, s * 4])
        m.bone(mn, f, P(s, ax + 0.6, 10.6, 0.2), [0, 0, 0])
        m.mirror_group('bras')
        aw = 2.3 * min(1.3, k)
        box(m, a, s, ax - 0.8, 15.4, -1.0, aw, 4.0, 2.5, 'f_fur')
        box(m, a, s, ax - 0.5, 14.0, -0.8, aw * 0.84, 1.8, 2.1, 'f_fur')
        box(m, f, s, ax - 0.45, 12.2, -0.7, aw * 0.8, 2.8, 1.9, 'f_fur')
        box(m, f, s, ax - 0.3, 10.6, -0.6, aw * 0.7, 2.0, 1.7, 'f_fur_dark')
        box(m, mn, s, ax - 0.5, 8.8, -0.9, 2.1, 1.9, 2.2, 'f_fur_dark')
        for dz in (-0.6, 0.1, 0.8):
            m.horn(mn, P(s, ax + 0.6, 9.0, dz), [0, -1, -0.5], 0.9, 0.4, 'f_claw', parts=1)
        m.mirror_group(None)
    m.bone('arme', 'main_r', [-(ax + 0.6), 9.8, 0.2])
    m.bone('arme_g', 'main_l', [ax + 0.6, 9.8, 0.2])

    # ------------------------------------------------------------------ queue touffue relevee en crosse
    m.bone('queue1', b, [0, 10.8, 3.0], [-8, 0, 0])
    fuseau(m, 'queue1', [0, 10.8, 2.6], [0, 10.8, 7.6], 2.6, 3.6, 'f_fur', n=2, ep=0.95)
    m.bone('queue2', 'queue1', [0, 10.8, 7.4], [-16, 0, 0])
    fuseau(m, 'queue2', [0, 10.8, 7.2], [0, 10.8, 12.0], 3.8, 3.4, 'f_fur', n=2, ep=0.95, gonfle=0.4)
    m.bone('queue3', 'queue2', [0, 10.8, 11.8], [-14, 0, 0])
    fuseau(m, 'queue3', [0, 10.8, 11.6], [0, 10.8, 14.8], 3.2, 2.2, 'f_fur', n=2, ep=0.9)
    fuseau(m, 'queue3', [0, 10.8, 14.6], [0, 10.8, 16.6], 2.2, 0.8, 'f_fur_dark', n=1, ep=0.9)
    for z in (5.0, 9.0):
        bone = 'queue1' if z < 7 else 'queue2'
        for s in (1, -1):
            lame(m, bone, [s * 1.6, 10.8, z], 1.2, 2.2, 0.5, 'f_fur_light', rot=(90, 0, s * -60))
    return dict(k=k, ax=ax)


# ====================================================================== pieces communes
def pagne(m, k, mat='k_pelt_dark', long_=5.0):
    """Ceinture de cuir et pagne de peau (devant, derriere)."""
    b = 'bassin'
    m.cube(b, [-3.2 * k, 11.8, -1.8], [6.4 * k, 1.2, 5.2], 'f_leather')
    m.cube(b, [-0.8, 11.6, -2.0], [1.6, 1.6, 0.4], 'f_bone')
    m.cube(b, [-2.6 * k, 12.0 - long_ - 0.2, -2.0], [5.2 * k, long_, 0.5], mat)
    m.cube(b, [-2.8 * k, 12.0 - long_, 3.2], [5.6 * k, long_ - 0.4, 0.5], mat)


def bandes(m, k):
    for s in (1, -1):
        box(m, 'tibia_' + cote(s), s, 2.2 * k - 1.15, 1.4, -0.8, 2.3, 1.8, 2.4, 'f_wrap')
        box(m, 'avbras_' + cote(s), s, 3.3 * k - 0.4, 10.8, -0.8, 2.2, 1.6, 2.1, 'f_wrap')


def pelisse(m, k, larg, long_, mat='k_pelt', z=3.0):
    """Peau de bete jetee sur les epaules : grand pan dans le dos, col de fourrure."""
    t = 'torse'
    m.cube(t, [-larg / 2, 20.4 - long_, z], [larg, long_, 0.6], mat, pivot=[0, 20.4, z], rotation=[10, 0, 0])
    m.cube(t, [-larg / 2 + 0.2, 18.6, -2.6], [larg - 0.4, 2.0, 5.8], mat)
    for s in (1, -1):
        box(m, t, s, larg / 2 - 1.2, 16.0, -2.4, 1.0, 4.0, 5.2, mat)


def collier_dents(m, k, n=5):
    for i in range(n):
        a = -60 + i * 120 / max(1, n - 1)
        x = math.sin(math.radians(a)) * 2.6 * k
        z = -2.9 + abs(x) * 0.25
        m.horn('torse', [x, 18.4, z], [0, -1, -0.2], 1.4, 0.5, 'k_tooth', parts=1)


def peinture(m, k):
    """Griffures de guerre bleues sur les bras et le museau."""
    for s in (1, -1):
        box(m, 'bras_' + cote(s), s, 3.3 * k - 0.85 + 2.3 * min(1.3, k) + 0.02, 15.8, -0.3, 0.1, 2.4, 0.5, 'k_paint')
        box(m, 'tete', s, 1.6, 21.6, -8.2, 0.1, 0.4, 2.4, 'k_paint')


# ====================================================================== kits
def kit_chasseur(m, d):
    """Chasseur des neiges : capuche en tete de loup (machoire superieure sur le front), pelisse grise,
    faisceau de javelots d'os dans le dos, javelot en main, peinture de guerre."""
    k, ax = d['k'], d['ax']
    t, h = 'torse', 'tete'
    pagne(m, k)
    bandes(m, k)
    peinture(m, k)
    pelisse(m, k, 7.0 * k, 9.0, 'k_pelt_dark')
    # capuche : la tete du loup posee sur le crane, son museau au-dessus du sien, ses crocs sur le front
    m.cube(h, [-2.9, 23.6, -5.0], [5.8, 1.8, 5.2], 'k_pelt_dark')
    fuseau(m, h, [0, 24.4, -4.8], [0, 23.6, -8.6], 3.0, 1.8, 'k_pelt_dark', n=2, ep=0.6)
    m.cube(h, [-0.6, 23.4, -8.9], [1.2, 0.8, 0.6], 'f_nose')
    for s in (1, -1):
        m.horn(h, P(s, 0.8, 23.4, -8.0), [0, -1, -0.1], 1.4, 0.45, 'k_tooth', parts=1)
        box(m, h, s, 2.4, 19.2, -4.2, 0.6, 4.4, 4.0, 'k_pelt_dark')
    m.cube(h, [-2.6, 18.4, -0.8], [5.2, 5.0, 0.6], 'k_pelt_dark')
    # faisceau de javelots d'os dans le dos
    for i in range(3):
        m.segment(t, [-1.4 + i * 0.9, 11.0, 3.8], [0.18 - i * 0.14, 1, 0.12], 13, 0.4, 0.4, 'f_wood')
        m.horn(t, [-1.4 + i * 0.9 + (0.18 - i * 0.14) * 12.8, 23.8, 3.8 + 1.6], [0, 1, 0.12], 2.4, 0.8, 'f_bone', parts=2)
    # javelot en main : pointe de silex d'os, plumes de chouette
    a = 'arme'
    x0 = -(ax + 0.6)
    m.segment(a, [x0, 9.8, 6.0], [0, 0.05, -1], 18, 0.5, 0.5, 'f_wood')
    m.horn(a, [x0, 10.7, -12.0], [0, 0.05, -1], 3.4, 1.1, 'f_bone', parts=2)
    m.cube(a, [x0 - 0.5, 9.9, 4.6], [1.0, 0.2, 1.6], 'f_feather')
    m.cube(a, [x0 - 0.1, 9.5, 4.6], [0.2, 1.0, 1.6], 'f_feather')
    # cor de chasse en corne a la hanche
    m.horn('bassin', [3.2 * k, 11.0, -0.6], [0.2, -0.4, 1], 4.0, 1.4, 'k_horn', bend=(0, 0.3, 0), parts=3)


def kit_guerrier(m, d):
    """Croc-de-Givre : crane de bouquetin en casque (cornes enroulees), plastron de plaques d'os lacees,
    epaulieres de fourrure, hache d'os, bouclier rond de peau tendue peint d'une griffe."""
    k, ax = d['k'], d['ax']
    t, h, b = 'torse', 'tete', 'bassin'
    pagne(m, k, long_=5.6)
    bandes(m, k)
    # plastron : plaques d'os (cotes de bete) lacees sur cuir
    m.cube(t, [-3.6 * k, 14.4, -2.7], [7.2 * k, 5.6, 0.5], 'f_leather')
    for i in range(4):
        m.cube(t, [-3.0 * k, 14.8 + i * 1.3, -3.0], [6.0 * k, 0.8, 0.5], 'f_bone')
    m.cube(t, [-3.6 * k, 14.4, 2.9], [7.2 * k, 5.6, 0.5], 'f_leather')
    for s in (1, -1):
        box(m, 'bras_' + cote(s), s, ax - 1.3, 16.8, -1.8, 3.0, 2.4, 3.6, 'k_pelt_dark', pivot=P(s, ax, 18.0, 0), rotation=[0, 0, s * -18])
        m.horn('bras_' + cote(s), P(s, ax + 0.6, 18.4, 0), [s * 0.5, 1, 0], 2.2, 0.9, 'f_bone', parts=2)
        box(m, 'avbras_' + cote(s), s, ax - 0.55, 10.8, -0.9, 2.4, 2.6, 2.3, 'f_leather')
    # casque : crane de bouquetin, orbites vides sur le front, cornes enroulees en arriere
    m.cube(h, [-2.8, 23.4, -5.4], [5.6, 1.8, 5.4], 'f_bone')
    fuseau(m, h, [0, 24.0, -5.0], [0, 23.2, -7.6], 3.0, 1.8, 'f_bone', n=2, ep=0.6)
    for s in (1, -1):
        box(m, h, s, 0.7, 23.9, -5.62, 1.2, 0.8, 0.3, 'f_mark')
        m.horn(h, P(s, 1.8, 24.8, -3.4), [s * 0.4, 0.9, 0.7], 6.0, 1.4, 'k_horn', bend=(0, -0.55, 0.15), parts=5)
    # hache d'os : manche de bois, lame faite d'une omoplate, liens de cuir
    a = 'arme'
    x0 = -(ax + 0.6)
    m.segment(a, [x0, 6.4, 0.2], [0, 1, -0.06], 14, 0.7, 0.7, 'f_wood')
    m.cube(a, [x0 - 0.5, 9.0, -0.3], [1.0, 2.2, 1.0], 'f_strap')
    m.cube(a, [x0 - 0.25, 15.6, -4.6], [0.5, 4.6, 4.2], 'f_bone')
    m.cube(a, [x0 - 0.3, 15.0, -5.2], [0.6, 5.8, 1.0], 'f_bone')
    m.cube(a, [x0 - 0.45, 17.2, -0.6], [0.9, 1.2, 1.2], 'f_strap')
    # bouclier rond de peau tendue sur un cadre d'os (main gauche)
    g = 'arme_g'
    gx = ax + 1.4
    m.cube(g, [gx, 6.0, -4.4], [0.5, 8.0, 8.0], 'k_hide')
    m.cube(g, [gx - 0.1, 7.0, -5.0], [0.7, 6.0, 0.6], 'f_bone')
    m.cube(g, [gx - 0.1, 7.0, 3.6], [0.7, 6.0, 0.6], 'f_bone')
    m.cube(g, [gx - 0.1, 5.4, -3.4], [0.7, 0.6, 6.0], 'f_bone')
    m.cube(g, [gx - 0.1, 14.0, -3.4], [0.7, 0.6, 6.0], 'f_bone')
    m.cube(g, [gx + 0.5, 9.0, -1.0], [0.8, 2.0, 2.0], 'f_iron')


def kit_chaman(m, d):
    """Chaman du Givre : masque de crane de cerf a grands bois, longue robe de peau blanche, colliers de dents
    et de perles, baton noueux couronne d'un cristal de glace qui luit, os et plumes pendus, tambour."""
    k, ax = d['k'], d['ax']
    t, h, b = 'torse', 'tete', 'bassin'
    m.cube(b, [-3.2 * k, 11.8, -1.8], [6.4 * k, 1.2, 5.2], 'f_leather')
    # robe longue en peau blanche, en deux etages
    m.cube(b, [-3.3 * k, 5.4, -2.4], [6.6 * k, 6.6, 6.0], 'k_pelt')
    m.cube(b, [-3.9 * k, 0.2, -2.9], [7.8 * k, 5.6, 7.0], 'k_pelt')
    m.cube(t, [-3.6 * k, 12.4, -2.6], [7.2 * k, 7.0, 5.8], 'k_pelt')
    collier_dents(m, k, 7)
    for i in range(5):
        m.cube(t, [-2.2 + i * 1.1, 16.6 - abs(i - 2) * 0.4, -3.1], [0.7, 0.7, 0.5], 'f_bead')
    # masque de crane de cerf : le crane sur la tete, le museau d'os par-dessus le sien, bois immenses
    fuseau(m, h, [0, 23.0, -4.6], [0, 22.0, -10.0], 3.6, 2.0, 'f_bone', n=3, ep=0.55)
    m.cube(h, [-2.7, 23.4, -5.2], [5.4, 1.6, 4.6], 'f_bone')
    for s in (1, -1):
        box(m, h, s, 0.6, 23.0, -5.6, 1.4, 0.9, 0.3, 'f_mark')
        base = P(s, 1.6, 24.8, -3.2)
        m.horn(h, base, [s * 0.7, 1, 0.3], 7.0, 0.9, 'k_horn', bend=(s * 0.1, 0, 0.3), parts=4)
        for j, (dy, dd) in enumerate(((2.4, (s * 0.2, 1, -0.6)), (4.4, (s * 1, 0.6, -0.2)), (5.8, (s * 0.3, 1, 0.4)))):
            p = [base[0] + s * 0.7 * dy * 0.6, base[1] + dy, base[2] + 0.3 * dy * 0.6]
            m.horn(h, p, list(dd), 3.0 - j * 0.4, 0.6, 'k_horn', parts=2)
    # bandeau de perles et deux plumes
    m.cube(h, [-2.7, 22.6, -1.0], [5.4, 0.8, 0.6], 'f_bead')
    # baton noueux (main droite) couronne d'un cristal de glace, os pendus
    a = 'arme'
    x0 = -(ax + 0.6)
    m.segment(a, [x0, 0.0, 0.2], [0.02, 1, -0.04], 26, 0.8, 0.8, 'f_wood')
    for y in (8.0, 14.0, 20.0):
        m.cube(a, [x0 - 0.6, y, -0.4], [1.2, 1.0, 1.2], 'f_wood')
    for i, (dx, dz) in enumerate(((-0.8, 0), (0.8, 0), (0, -0.8), (0, 0.8))):
        m.horn(a, [x0 + dx * 0.4, 25.0, 0.2 + dz * 0.4], [dx, 1, dz], 2.6, 0.6, 'f_wood', parts=2)
    m.cube(a, [x0 - 0.9, 26.0, -0.6], [1.8, 3.6, 1.6], 'k_ice_glow', pivot=[x0, 27.0, 0.2], rotation=[0, 45, 0])
    m.horn(a, [x0, 29.4, 0.2], [0, 1, 0], 1.8, 1.2, 'k_ice_glow', parts=2)
    for dx in (-1.0, 1.0):
        m.segment(a, [x0 + dx, 25.6, 0.2], [0, -1, 0], 3.2, 0.15, 0.15, 'f_rope')
        m.cube(a, [x0 + dx - 0.3, 21.6, -0.1], [0.6, 1.0, 0.6], 'f_bone')
    # petit tambour de peau a la hanche
    m.segment(b, [3.6 * k + 0.4, 9.6, -1.6], [0, 0, 1], 1.2, 3.6, 3.6, 'f_wood')
    m.cube(b, [3.6 * k + 0.3, 7.9, -1.5], [1.4, 3.4, 0.1], 'k_hide')


def kit_dresseur(m, d):
    """Maitre-Crocs : harnais de cuir croise, gantelet epais, lunettes de neige en os a fentes,
    fouet tresse, chaine et collier a pointes a la ceinture, sifflet d'os. Il monte un smilodon."""
    k, ax = d['k'], d['ax']
    t, h, b = 'torse', 'tete', 'bassin'
    pagne(m, k, mat='f_leather', long_=4.6)
    bandes(m, k)
    m.cube(t, [-3.5 * k, 13.0, -2.6], [7.0 * k, 6.4, 0.5], 'k_pelt_dark')
    m.cube(t, [-3.5 * k, 13.0, 2.8], [7.0 * k, 6.4, 0.5], 'k_pelt_dark')
    for s in (1, -1):
        m.segment(t, P(s, 3.2 * k, 19.8, -2.9), [-s * 0.75, -1, 0], 8.6, 0.8, 0.4, 'f_strap')
        m.segment(t, P(s, 3.2 * k, 19.8, 3.3), [-s * 0.75, -1, 0], 8.6, 0.8, 0.4, 'f_strap')
    m.cube(t, [-0.8, 15.4, -3.3], [1.6, 1.6, 0.5], 'f_iron')
    # gros gantelet de cuir cloute (bras gauche : celui qui tient la chaine)
    box(m, 'avbras_l', 1, ax - 0.7, 10.4, -1.1, 2.8, 3.2, 2.7, 'f_leather')
    for y in (11.0, 12.4):
        box(m, 'avbras_l', 1, ax + 2.1, y, -0.3, 0.4, 0.6, 0.6, 'f_iron')
    # bonnet de cuir et lunettes de neige en os (deux fentes sombres)
    m.cube(h, [-2.8, 23.2, -5.0], [5.6, 1.8, 5.0], 'f_leather')
    m.cube(h, [-2.7, 22.2, -5.65], [5.4, 1.2, 0.5], 'f_bone')
    for s in (1, -1):
        box(m, h, s, 0.6, 22.6, -5.72, 1.4, 0.3, 0.2, 'f_tip')
        box(m, h, s, 2.6, 22.3, -5.2, 0.4, 0.8, 4.2, 'f_strap')
    # fouet tresse (main droite) qui pend en boucles
    a = 'arme'
    x0 = -(ax + 0.6)
    m.segment(a, [x0, 8.4, 0.2], [0, 1, -0.2], 4.0, 0.8, 0.8, 'f_leather')
    p = [x0, 12.2, -0.6]
    for i, dd in enumerate(((0, 0.4, -1), (0, -1, -0.3), (0, -1, 0.6), (0.1, -0.6, 1))):
        _, p = m.segment(a, p, list(dd), 4.0 - i * 0.4, 0.45 - i * 0.05, 0.45 - i * 0.05, 'f_strap')
    # chaine et collier a pointes accroches a la ceinture
    for i in range(4):
        m.cube(b, [3.4 * k, 10.4 - i * 1.1, -0.6 + (i % 2) * 0.3], [0.5, 1.2, 0.9], 'f_iron')
    m.segment(b, [3.6 * k, 6.0, -1.6], [0, 0, 1], 0.6, 3.0, 3.0, 'f_leather')
    m.horn('bassin', [3.6 * k + 1.2, 6.0, -0.2], [1, 0, 0], 1.0, 0.5, 'f_iron', parts=1)
    # sifflet d'os au cou
    m.segment(t, [0, 18.6, -3.0], [0, -1, -0.1], 2.4, 0.5, 0.5, 'f_bone')


def kit_ecraseur(m, d):
    """Ecraseur : grand kobold massif, pelisse de yeti, armure de plaques de fer rouille et d'os,
    casque ferme a cornes, massue faite d'une defense de mammouth cerclee de fer."""
    k, ax = d['k'], d['ax']
    t, h, b = 'torse', 'tete', 'bassin'
    pagne(m, k, long_=6.0)
    m.cube(t, [-3.8 * k, 14.2, -2.8], [7.6 * k, 5.8, 0.6], 'c_metal')
    m.cube(t, [-3.2 * k, 12.2, -2.4], [6.4 * k, 2.4, 0.5], 'c_metal2')
    m.cube(t, [-3.8 * k, 14.2, 2.9], [7.6 * k, 5.8, 0.5], 'c_metal')
    pelisse(m, k, 8.4 * k, 12.0, 'k_pelt')
    for s in (1, -1):
        box(m, 'bras_' + cote(s), s, ax - 1.5, 16.4, -2.0, 3.6, 2.6, 4.0, 'c_metal', pivot=P(s, ax, 18.0, 0), rotation=[0, 0, s * -20])
        for j in range(3):
            m.horn('bras_' + cote(s), P(s, ax + 1.1, 18.6, -1.2 + j * 1.2), [s * 0.6, 1, 0], 2.6, 0.9, 'f_bone', parts=2)
        box(m, 'avbras_' + cote(s), s, ax - 0.7, 10.6, -1.1, 2.8, 3.0, 2.6, 'c_metal')
        box(m, 'tibia_' + cote(s), s, 2.2 * k - 1.2, 1.6, -1.0, 2.6, 3.6, 2.6, 'c_metal2')
    # heaume ferme : visiere a fentes sur le museau, deux cornes en avant
    m.cube(h, [-3.0, 22.6, -5.6], [6.0, 2.8, 5.8], 'c_metal')
    fuseau(m, h, [0, 22.6, -5.4], [0, 21.6, -9.6], 3.6, 2.4, 'c_metal2', n=2, ep=0.85)
    for s in (1, -1):
        box(m, h, s, 0.5, 23.0, -5.75, 1.6, 0.3, 0.2, 'f_tip')
        m.horn(h, P(s, 2.6, 24.4, -3.0), [s * 1, 0.3, -0.5], 5.0, 1.4, 'k_horn', bend=(0, 0.4, -0.2), parts=4)
    # massue : defense de mammouth, cerclee de fer, cloutee
    a = 'arme'
    x0 = -(ax + 0.6)
    m.horn(a, [x0, 7.0, 0.4], [0, 1, -0.25], 20.0, 2.6, 'k_tooth', bend=(0, 0, -0.3), parts=6)
    for y in (9.0, 14.0):
        m.segment(a, [x0, y, 0.4 - (y - 7) * 0.3], [0, 1, -0.25], 1.0, 2.8, 2.8, 'f_iron')
    m.cube(a, [x0 - 0.8, 7.2, -0.3], [1.6, 2.4, 1.6], 'f_strap')


def kit_chef(m, d):
    """Chef de Meute : crane de smilodon en casque (les deux sabres descendent le long du museau),
    manteau de fourrure de yeti a griffes, colliers de trophees, grande hache double d'os a lames de glace."""
    k, ax = d['k'], d['ax']
    t, h, b = 'torse', 'tete', 'bassin'
    pagne(m, k, mat='k_pelt', long_=6.6)
    bandes(m, k)
    peinture(m, k)
    m.cube(t, [-3.6 * k, 14.4, -2.7], [7.2 * k, 5.6, 0.5], 'c_metal')
    for i in range(3):
        m.cube(t, [-3.0 * k, 14.8 + i * 1.6, -3.0], [6.0 * k, 0.8, 0.5], 'f_bone')
    collier_dents(m, k, 9)
    m.cube(t, [-0.6, 15.4, -3.3], [1.2, 1.4, 0.5], 'k_ice_glow')
    # grand manteau de yeti : pan long, col enorme, griffes du yeti sur les epaules
    t_ = 'torse'
    m.cube(t_, [-4.6 * k, 4.0, 3.0], [9.2 * k, 16.4, 0.8], 'k_pelt', pivot=[0, 20.4, 3.0], rotation=[12, 0, 0])
    m.cube(t_, [-4.0 * k, 18.4, -3.0], [8.0 * k, 2.8, 6.6], 'k_pelt')
    for s in (1, -1):
        box(m, 'bras_' + cote(s), s, ax - 1.6, 16.2, -2.2, 3.8, 3.0, 4.4, 'k_pelt', pivot=P(s, ax, 18.0, 0), rotation=[0, 0, s * -14])
        for j in range(3):
            m.horn('bras_' + cote(s), P(s, ax + 1.0, 16.6, -1.4 + j * 1.2), [s * 0.4, -1, -0.3], 2.2, 0.6, 'f_claw', parts=2)
        box(m, 'avbras_' + cote(s), s, ax - 0.6, 10.6, -1.0, 2.6, 2.8, 2.4, 'f_leather')
    # casque : crane de smilodon pose sur la tete, sabres qui descendent de chaque cote du museau
    m.cube(h, [-3.0, 23.0, -6.0], [6.0, 2.4, 6.2], 'f_bone')
    fuseau(m, h, [0, 24.0, -5.8], [0, 23.0, -9.4], 4.2, 2.6, 'f_bone', n=2, ep=0.55)
    m.cube(h, [-2.0, 25.0, -4.0], [4.0, 1.0, 4.4], 'f_bone')                     # crete sagittale
    for s in (1, -1):
        box(m, h, s, 0.8, 23.4, -6.2, 1.6, 1.2, 0.3, 'f_mark')
        m.horn(h, P(s, 1.7, 23.2, -8.6), [s * 0.12, -1, -0.12], 5.6, 1.1, 'k_tooth', bend=(0, 0, 0.12), parts=4)
        m.horn(h, P(s, 2.6, 24.2, -3.0), [s * 0.4, 0.4, 0.9], 2.0, 0.8, 'f_bone', parts=2)
    # hache double : long manche, deux lames de glace bleue qui luisent, liens de cuir, pommeau d'os
    a = 'arme'
    x0 = -(ax + 0.6)
    m.segment(a, [x0, 2.0, 0.2], [0, 1, -0.04], 22, 0.9, 0.9, 'f_wood')
    m.cube(a, [x0 - 0.6, 8.4, -0.4], [1.2, 2.6, 1.2], 'f_strap')
    m.cube(a, [x0 - 0.7, 1.0, -0.5], [1.4, 1.4, 1.4], 'f_bone')
    m.cube(a, [x0 - 0.6, 19.6, -0.6], [1.2, 3.4, 1.4], 'f_bone')
    for dz in (-1, 1):
        z0 = 0.2 + dz * 0.6
        m.cube(a, [x0 - 0.25, 18.4, z0 if dz > 0 else z0 - 5.2], [0.5, 5.8, 5.2], 'k_ice')
        m.cube(a, [x0 - 0.3, 17.6, (z0 + 4.6) if dz > 0 else (z0 - 5.4)], [0.6, 7.4, 0.8], 'k_ice_glow')
    m.horn(a, [x0, 23.4, 0.2], [0, 1, 0], 3.0, 1.0, 'k_ice', parts=2)


KITS = {'chasseur': kit_chasseur, 'guerrier': kit_guerrier, 'chaman': kit_chaman, 'dresseur': kit_dresseur, 'ecraseur': kit_ecraseur,
        'chef': kit_chef}

VIVES = ('f_eye', 'f_nose', 'f_ember', 'f_glass', 'c_mane', 'c_mane_tuft', 'k_ice_glow', 'k_paint', 'f_ear_h')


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
    ech, k, voute, _ = RANGS[rang]
    m = Model('kobold_' + rang)
    d = corps(m, k, voute)
    KITS[rang](m, d)
    agrandir(m, ech)
    return chanfrein(m, sauf=VIVES)
