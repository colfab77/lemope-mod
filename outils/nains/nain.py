"""Le peuple des nains : le clan de Forge-Noire (dark fantasy riche), futurs maitres de la magie de terre.

Meme squelette que les fennecs, rats, felins et porcins (memes noms d'os, pour partager les animations),
mais une silhouette a part : petits (1,4 a 1,8 bloc), tres larges, torse en tonneau, bras epais aux gros poings,
jambes courtes dans de lourdes bottes, grosse tete au nez fort, sourcils broussailleux, et surtout la barbe
(os 'machoire' : elle suit la bouche quand ils crient).

Six rangs (4 pelages : roux, jais, acier, cendre) :
- mineur : Fouisseur des profondeurs, casque a lanterne, tablier de cuir, pioche de guerre, sac de minerai ;
- gardien : Gardien de pierre, armure de plaques runique, heaume a masque, grand bouclier rond, marteau ;
- arbaletrier : Arbaletrier des remparts, chapel de fer, lunettes de forge, arbalete lourde a cranequin ;
- runiste : Runiste de la terre (magie de terre), robe lourde, couronne d'eclats de pierre, tablettes gravees,
  baton au monolithe flottant ;
- brasseur : Brasseur de guerre, gros ventre, tonneau dans le dos, chope et maillet de tonnelier ;
- roi : le Thane de Forge-Noire, couronne d'or et de fer, manteau de fourrure, barbe a tresses d'or, grande hache runique.
Unites : pixels (16 = un bloc), dessine puis agrandi. Sol a y = 0, avant vers -Z, cote +1 = os '_l'.
"""
import math
import outils_nains  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, fuseau, ovoide
from porcin import agrandir, cote, tenir

#   echelle, largeur (k), longueur de barbe, ventre, nom affiche
RANGS = {
    'mineur': (1.0, 1.0, 6.0, 0.6, 'Fouisseur des profondeurs'),
    'gardien': (1.08, 1.1, 6.5, 0.5, 'Gardien de pierre'),
    'arbaletrier': (1.0, 1.0, 5.5, 0.5, 'Arbaletrier des remparts'),
    'runiste': (1.04, 0.96, 9.5, 0.5, 'Runiste de la terre'),
    'brasseur': (1.06, 1.12, 6.0, 1.6, 'Brasseur de guerre'),
    'roi': (1.22, 1.16, 10.5, 0.8, 'Thane de Forge-Noire'),
}
CLASSES = list(RANGS)


# ====================================================================== corps
def corps(m, k, bl, ventre):
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 8.0, 0.5])
    b = 'bassin'
    m.cube(b, [-4.6 * k, 5.4, -2.8], [9.2 * k, 3.6, 6.0], 'c_cloth')                   # pans de tunique
    m.cube(b, [-4.8 * k, 8.4, -3.2], [9.6 * k, 1.6, 6.8], 'f_leather')                  # ceinturon
    m.cube(b, [-1.3, 8.0, -3.7], [2.6, 2.4, 0.6], 'n_gold')                             # boucle
    m.cube(b, [-0.6, 8.6, -3.85], [1.2, 1.2, 0.2], 'c_gem')

    # ------------------------------------------------------------------ jambes courtes dans de lourdes bottes
    hx = 2.3 * k
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, hx, 8.0, 0.4))
        m.bone(t, c, P(s, hx, 4.6, 0.4))
        m.bone(p, t, P(s, hx, 1.6, 0.4))
        m.mirror_group('jambe')
        box(m, c, s, hx - 1.8, 4.2, -1.8, 3.6, 4.4, 3.8, 'c_cloth2')
        box(m, t, s, hx - 1.9, 1.4, -1.9, 3.8, 3.4, 4.0, 'f_leather')
        box(m, t, s, hx - 2.1, 3.8, -2.1, 4.2, 1.0, 4.4, 'f_leather')                   # revers de botte
        box(m, p, s, hx - 1.9, 0.0, -3.4, 3.8, 1.6, 5.2, 'f_leather')
        box(m, p, s, hx - 1.7, 0.0, -3.7, 3.4, 1.3, 1.4, 'c_metal')                     # bout ferre
        box(m, p, s, hx - 2.0, 0.0, -3.5, 4.0, 0.4, 5.4, 'c_metal2')                    # semelle cloutee
        m.mirror_group(None)

    # ------------------------------------------------------------------ torse en tonneau
    m.bone('torse', b, [0, 10.0, 0.5])
    t = 'torse'
    m.cube(t, [-4.6 * k, 9.6, -3.0], [9.2 * k, 4.2, 6.2], 'c_cloth')
    ovoide(m, t, [0, 11.8, -3.0 - 1.2 * ventre], [0, 12.4, 1.6], 3.4 * k * (0.8 + 0.2 * ventre), 'c_cloth', n=3, ep=1.1, bouts=0.6)
    m.cube(t, [-5.4 * k, 13.4, -3.2], [10.8 * k, 4.2, 6.6], 'c_cloth')
    m.cube(t, [-4.4 * k, 17.2, -2.4], [8.8 * k, 1.2, 5.0], 'c_cloth')

    # ------------------------------------------------------------------ tete
    m.bone('cou', t, [0, 17.6, -0.4])
    m.cube('cou', [-2.0, 17.0, -2.4], [4.0, 1.6, 3.6], 'n_skin')
    m.bone('tete', 'cou', [0, 18.2, -0.6])
    h = 'tete'
    m.cube(h, [-3.0, 17.6, -3.6], [6.0, 5.6, 5.8], 'n_skin')
    m.cube(h, [-3.2, 22.4, -3.2], [6.4, 1.0, 5.6], 'n_hair')
    m.cube(h, [-3.2, 16.4, 1.6], [6.4, 6.6, 1.0], 'n_hair')                              # chevelure dans le dos
    for s in (1, -1):
        box(m, h, s, 2.8, 18.4, -1.0, 0.6, 1.8, 1.4, 'n_skin')                           # oreilles
        box(m, h, s, 2.7, 17.0, -0.2, 0.7, 5.4, 2.0, 'n_hair')                           # cheveux sur les tempes
        m.mirror_group('oeil')
        box(m, h, s, 0.5, 20.0, -3.65, 1.3, 0.6, 0.1, 'n_eye')
        m.mirror_group('sourcil')
        box(m, h, s, 0.2, 20.7, -4.1, 2.9, 0.9, 1.0, 'n_hair', pivot=P(s, 0.2, 21, -4), rotation=[0, 0, s * -8])
        m.mirror_group(None)
    m.cube(h, [-0.85, 18.6, -4.9], [1.7, 2.2, 1.4], 'n_skin_dark')                       # nez fort
    m.cube(h, [-1.05, 18.3, -5.2], [2.1, 1.1, 1.1], 'n_skin_dark')

    # ------------------------------------------------------------------ barbe (sur la machoire)
    m.bone('machoire', h, [0, 18.6, -2.6])
    j = 'machoire'
    m.cube(j, [-3.2, 16.4, -4.3], [6.4, 2.6, 2.4], 'n_beard')                           # joues et menton
    for s in (1, -1):
        box(m, j, s, 2.2, 16.6, -3.6, 1.1, 3.0, 3.2, 'n_beard')
        lame(m, j, P(s, 0.4, 18.4, -5.1), 2.6, 1.0, 0.9, 'n_beard', rot=(0, 0, s * -112))  # moustache tombante
    haut = bl * 0.55
    m.cube(j, [-2.9, 16.6 - haut, -4.9], [5.8, haut + 0.2, 1.8], 'n_beard')
    m.cube(j, [-2.1, 16.6 - bl, -4.7], [4.2, bl - haut + 0.3, 1.5], 'n_beard')
    d = dict(k=k, hx=hx, bl=bl, ax=5.6 * k, ventre=ventre)

    # ------------------------------------------------------------------ bras epais, gros poings
    ax = d['ax']
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, ax, 16.8, 0.2), [6, 0, s * -10])
        m.bone(f, a, P(s, ax + 0.2, 12.8, 0.2), [16, 0, s * 4])
        m.bone(mn, f, P(s, ax + 0.2, 9.0, 0.2))
        m.mirror_group('bras')
        box(m, a, s, ax - 2.0, 14.8, -2.1, 4.2, 2.8, 4.2, 'c_cloth')
        box(m, a, s, ax - 1.7, 12.4, -1.8, 3.6, 2.8, 3.6, 'c_cloth')
        box(m, f, s, ax - 1.5, 9.2, -1.6, 3.4, 3.8, 3.4, 'n_skin')
        box(m, f, s, ax - 1.8, 9.0, -1.9, 4.0, 2.2, 4.0, 'f_leather')                   # brassard
        box(m, mn, s, ax - 1.6, 6.6, -1.8, 3.4, 2.6, 3.6, 'n_skin')
        box(m, mn, s, ax - 1.4, 6.3, -2.0, 1.2, 1.0, 3.2, 'n_skin_dark')                # doigts replies
        m.mirror_group(None)
    m.bone('arme', 'main_r', [-(ax + 0.2), 7.8, 0.2])
    m.bone('arme_g', 'main_l', [ax + 0.2, 7.8, 0.2])
    return d


# ====================================================================== pieces communes
def tresse(m, bone, x, y, z, L, anneaux=2, mat='n_braid', ep=0.9):
    """Tresse qui pend, avec des anneaux d'or."""
    m.segment(bone, [x, y, z], [0, -1, -0.05], L, ep, ep, mat)
    for i in range(anneaux):
        yy = y - L * (0.45 + 0.4 * i / max(1, anneaux - 1)) if anneaux > 1 else y - L * 0.7
        m.cube(bone, [x - ep * 0.7, yy - 0.4, z - ep * 0.7 - 0.05 * (y - yy)], [ep * 1.4, 0.8, ep * 1.4], 'n_gold')


def tresses_barbe(m, d, n=2, anneaux=2):
    bl = d['bl']
    xs = {1: [0.0], 2: [-1.2, 1.2], 3: [-1.6, 0.0, 1.6]}[n]
    for x in xs:
        tresse(m, 'machoire', x, 16.8 - bl + 1.2, -4.3, 2.8 + (0.8 if x == 0 else 0), anneaux=1, ep=1.0)
    for s in (1, -1):
        tresse(m, 'tete', s * 2.9, 17.6, -1.6, 4.0, anneaux=anneaux, ep=0.9)


def epauliere(m, s, ax, taille=1.0, mat='n_iron', couches=3, rune=False):
    a = 'bras_' + cote(s)
    for i in range(couches):
        box(m, a, s, ax - 2.2 - i * 0.1, 16.4 - i * 1.3, -2.6 - i * 0.15, 4.8 * taille + 0.2 * i, 1.8, 5.2 * taille + 0.3 * i, mat,
            pivot=P(s, ax, 17.0, 0), rotation=[0, 0, s * -(14 + i * 9)])
    if rune:
        box(m, a, s, ax + 2.0 * taille + 0.4, 15.4, -1.6, 0.1, 1.6, 3.2, 'n_rune', pivot=P(s, ax, 17.0, 0), rotation=[0, 0, s * -23])


def plastron(m, k, mat='n_iron', rune=True, dos=True):
    t = 'torse'
    m.cube(t, [-5.6 * k, 13.0, -3.6], [11.2 * k, 4.8, 0.7], mat)
    m.cube(t, [-4.8 * k, 10.2, -3.9], [9.6 * k, 3.0, 0.6], mat)
    if dos:
        m.cube(t, [-5.6 * k, 10.6, 3.2], [11.2 * k, 6.6, 0.7], mat)
    m.cube(t, [-5.2 * k, 17.0, -2.8], [10.4 * k, 1.4, 5.8], mat)                         # gorgerin
    if rune:
        m.cube(t, [-3.6 * k, 13.6, -3.65], [7.2 * k, 3.4, 0.05], 'n_rune', faces=['north'])


def bottes_fer(m, d):
    for s in (1, -1):
        box(m, 'tibia_' + cote(s), s, d['hx'] - 2.0, 1.6, -2.2, 4.0, 2.6, 0.6, 'n_iron')
        box(m, 'cuisse_' + cote(s), s, d['hx'] - 2.0, 5.0, -2.1, 4.0, 3.0, 0.5, 'n_iron')   # tassette


def brassards_fer(m, ax):
    for s in (1, -1):
        box(m, 'avbras_' + cote(s), s, ax - 1.9, 8.8, -2.0, 4.2, 3.6, 4.2, 'n_iron')
        box(m, 'main_' + cote(s), s, ax - 1.7, 7.6, -2.0, 3.8, 1.6, 4.0, 'n_iron')       # gantelet


def manches_fer(m, ax):
    for s in (1, -1):
        box(m, 'bras_' + cote(s), s, ax - 1.9, 12.2, -1.9, 4.0, 3.0, 3.8, 'c_chain')


# ====================================================================== rangs
def kit_mineur(m, d):
    """Fouisseur des profondeurs : calotte de fer a lanterne, tablier de cuir, pioche de guerre, sac de minerai luisant."""
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    tresses_barbe(m, d, n=1, anneaux=1)
    # tablier de cuir de la poitrine aux genoux, bretelles
    m.cube(t, [-3.6 * k, 9.8, -4.0], [7.2 * k, 6.6, 0.5], 'f_leather')
    m.cube(b, [-3.8 * k, 3.2, -3.4], [7.6 * k, 5.4, 0.5], 'f_leather')
    for s in (1, -1):
        box(m, t, s, 2.2, 15.8, -3.6, 1.0, 1.8, 7.0, 'f_strap')
        box(m, 'avbras_' + cote(s), s, ax - 1.7, 11.2, -1.8, 3.8, 1.6, 3.8, 'c_cloth')  # manches retroussees
    # calotte de fer rivee, rebord, lanterne de front dans une cage d'or
    m.cube(h, [-3.5, 21.6, -4.0], [7.0, 2.4, 6.6], 'c_metal')
    m.cube(h, [-2.8, 23.8, -3.3], [5.6, 1.0, 5.2], 'c_metal')
    m.cube(h, [-3.8, 21.2, -4.3], [7.6, 0.7, 7.2], 'c_metal2')
    m.cube(h, [-1.0, 21.8, -5.4], [2.0, 2.0, 1.4], 'n_ember')
    m.cube(h, [-1.2, 21.6, -5.6], [2.4, 0.5, 1.8], 'n_gold')
    m.cube(h, [-1.2, 23.6, -5.6], [2.4, 0.5, 1.8], 'n_gold')
    # sac de minerai sur le dos : cristaux de braise qui depassent
    m.cube(t, [-3.4, 9.0, 3.4], [6.8, 6.8, 3.6], 'f_cloth')
    m.cube(t, [-3.0, 15.6, 3.8], [6.0, 0.8, 2.8], 'f_rope')
    for x, a_ in ((-1.6, -20), (0.2, 6), (1.8, 24)):
        m.horn(t, [x, 15.4, 5.0], [math.sin(math.radians(a_)), 1, 0.2], 2.6, 1.2, 'c_gem', parts=2)
    # pioche de guerre : manche ferre, fer en bec de corbin, rune sur la douille
    a, x0 = 'arme', -(ax + 0.2)
    m.segment(a, [x0, 4.0, 0.2], [0, 1, 0], 15.0, 0.9, 0.9, 'f_wood')
    m.cube(a, [x0 - 0.6, 6.8, -0.4], [1.2, 2.0, 1.2], 'f_leather')
    m.cube(a, [x0 - 0.8, 16.8, -0.7], [1.6, 2.4, 1.8], 'n_iron')
    m.cube(a, [x0 - 0.85, 17.2, -0.75], [0.05, 1.6, 1.6], 'n_rune', faces=['west'])
    m.horn(a, [x0, 18.0, -0.6], [0, 0.15, -1], 6.0, 1.3, 'c_metal', bend=(0, -0.12, 0), parts=3)
    m.horn(a, [x0, 18.0, 1.0], [0, 0.1, 1], 3.6, 1.2, 'c_metal', bend=(0, -0.1, 0), parts=2)


def kit_gardien(m, d):
    """Gardien de pierre : plaques de fer noirci a filets d'or et runes, heaume a masque barbu, bouclier rond runique, marteau."""
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    plastron(m, k)
    manches_fer(m, ax)
    brassards_fer(m, ax)
    bottes_fer(m, d)
    for s in (1, -1):
        epauliere(m, s, ax, 1.15, couches=3, rune=True)
    m.cube(b, [-4.4 * k, 4.4, -3.4], [8.8 * k, 4.0, 0.5], 'c_chain')
    m.cube(b, [-1.8, 3.2, -3.6], [3.6, 5.2, 0.4], 'c_cloth')                             # pan bordeaux
    # heaume ferme : calotte, crete d'or, masque a fente, couvre-joues ; la barbe sort dessous
    m.cube(h, [-3.6, 19.4, -4.2], [7.2, 4.8, 7.4], 'n_iron')
    m.cube(h, [-2.8, 23.8, -3.6], [5.6, 1.0, 5.6], 'n_iron')
    m.cube(h, [-0.5, 23.6, -4.6], [1.0, 2.2, 7.0], 'n_gold')                            # crete
    m.cube(h, [-3.4, 18.2, -4.6], [6.8, 1.6, 0.6], 'n_iron')                            # bas du masque
    m.cube(h, [-3.0, 19.8, -4.45], [6.0, 0.5, 0.1], 'n_eye', faces=['north'])           # fente des yeux
    m.cube(h, [-0.6, 18.4, -5.2], [1.2, 2.6, 0.8], 'n_iron')                             # nasal
    m.cube(h, [-3.0, 20.5, -4.55], [6.0, 0.9, 0.4], 'n_gold')                           # sourcils d'or
    for s in (1, -1):
        box(m, h, s, 3.0, 17.4, -3.8, 0.7, 3.2, 4.8, 'n_iron')
        m.horn(h, P(s, 3.4, 22.6, -1.0), [s * 1, 0.2, 0.3], 3.4, 1.4, 'c_metal2', bend=(0, -0.3, 0.1), parts=3)
    m.cube(j := 'machoire', [-1.6, 16.6 - d['bl'] * 0.55, -5.0], [3.2, 0.9, 2.0], 'n_gold')   # agrafe de barbe
    # marteau de guerre : tete massive a bandes d'or, runes sur les faces
    a, x0 = 'arme', -(ax + 0.2)
    m.segment(a, [x0, 3.0, 0.2], [0, 1, 0], 15.0, 1.0, 1.0, 'f_wood')
    m.cube(a, [x0 - 0.6, 6.6, -0.4], [1.2, 2.2, 1.2], 'f_leather')
    m.cube(a, [x0 - 1.7, 16.0, -3.2], [3.4, 3.6, 6.8], 'n_iron')
    for zz in (-3.4, 3.4):
        m.cube(a, [x0 - 1.9, 15.8, zz - 0.4], [3.8, 4.0, 0.8], 'n_gold')
    m.cube(a, [x0 - 1.75, 16.6, -2.4], [0.05, 2.4, 4.8], 'n_rune', faces=['west'])
    m.horn(a, [x0, 19.6, 0.2], [0, 1, 0], 2.4, 1.2, 'c_metal2', parts=2)
    # grand bouclier rond : disque de fer, anneau de runes, umbo de pierre
    g, x1 = 'arme_g', ax + 2.2
    R = 5.2
    yc, zc = 8.0, 0.2
    m.cube(g, [x1, yc - R, zc - R * 0.42], [0.8, 2 * R, 0.84 * R], 'n_iron')
    m.cube(g, [x1, yc - R * 0.42, zc - R], [0.8, 0.84 * R, 2 * R], 'n_iron')
    m.cube(g, [x1, yc - R * 0.72, zc - R * 0.72], [0.8, 1.44 * R, 1.44 * R], 'n_iron', pivot=[x1, yc, zc], rotation=[45, 0, 0])
    m.cube(g, [x1 + 0.85, yc - R * 0.6, zc - R * 0.6], [0.05, 1.2 * R, 1.2 * R], 'n_rune', faces=['east'])
    m.cube(g, [x1 + 0.8, yc - 1.6, zc - 1.6], [1.0, 3.2, 3.2], 'n_stone')
    m.cube(g, [x1 + 1.6, yc - 0.8, zc - 0.8], [0.5, 1.6, 1.6], 'n_gold')
    m.cube(g, [x1 - 0.6, yc - 0.6, zc - 2.0], [0.7, 1.2, 4.0], 'f_leather')             # poignee


def kit_arbaletrier(m, d):
    """Arbaletrier des remparts : chapel de fer a large bord, lunettes de forge, brigandine, arbalete lourde a cranequin."""
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    # barbe fourchue : deux pointes tressees
    for s in (1, -1):
        tresse(m, 'machoire', s * 1.2, 16.8 - d['bl'] + 1.0, -4.3, 3.4, anneaux=1, ep=1.1)
    # brigandine : cuir rive sur le torse, mailles aux bras
    m.cube(t, [-5.6 * k, 10.0, -3.6], [11.2 * k, 7.0, 0.6], 'f_leather')
    m.cube(t, [-5.6 * k, 10.0, 3.2], [11.2 * k, 7.0, 0.6], 'f_leather')
    for i in range(4):
        for jx in range(5):
            m.cube(t, [(-4.0 + jx * 2.0) * k - 0.25, 10.8 + i * 1.6, -3.75], [0.5, 0.5, 0.2], 'n_gold')
    manches_fer(m, ax)
    for s in (1, -1):
        epauliere(m, s, ax, 0.95, mat='c_metal', couches=2)
    # chapel de fer : calotte et large bord ; lunettes relevees sur le bord
    m.cube(h, [-3.3, 21.4, -3.8], [6.6, 2.6, 6.4], 'n_iron')
    m.cube(h, [-2.6, 23.8, -3.1], [5.2, 0.8, 5.0], 'n_iron')
    m.cube(h, [-4.8, 21.0, -5.4], [9.6, 0.6, 9.6], 'n_iron')
    for s in (1, -1):
        box(m, h, s, 0.3, 21.5, -4.6, 2.0, 1.6, 0.6, 'n_gold')
        box(m, h, s, 0.6, 21.8, -4.75, 1.4, 1.0, 0.2, 'n_lens')
    # carquois de carreaux a la hanche
    m.cube(b, [3.8 * k, 3.6, -1.0], [1.8, 5.6, 2.2], 'f_leather', pivot=[4.6 * k, 9, 0], rotation=[-10, 0, 8])
    for kk in range(3):
        m.segment(b, [4.3 * k + kk * 0.4, 9.0, -0.5 + kk * 0.6], [0.1, 1, 0], 1.4, 0.3, 0.3, 'c_metal')
    # arbalete lourde : fut, arc d'acier, cranequin d'or
    a, x0 = 'arme', -(ax + 0.2)
    m.cube(a, [x0 - 0.7, 7.2, -9.0], [1.4, 1.4, 11.0], 'f_wood')
    m.cube(a, [x0 - 7.0, 7.6, -8.6], [14.0, 0.8, 1.0], 'n_iron')
    m.cube(a, [x0 - 6.4, 7.8, -7.6], [12.8, 0.2, 0.2], 'f_rope')
    m.cube(a, [x0 - 0.3, 8.6, -9.6], [0.6, 0.5, 7.0], 'c_metal')
    m.cube(a, [x0 - 1.2, 7.0, 1.0], [2.4, 2.0, 1.6], 'n_gold')
    m.cube(a, [x0 - 0.75, 7.4, -6.0], [0.05, 1.0, 4.0], 'n_rune', faces=['west'])


def kit_runiste(m, d):
    """Runiste de la terre : robe lourde brodee, couronne d'eclats de pierre, tablettes gravees, baton au monolithe flottant."""
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    tresses_barbe(m, d, n=3, anneaux=2)
    # robe longue jusqu'au sol (ardoise), etole bordeaux
    m.cube(t, [-5.6 * k, 9.6, -3.5], [11.2 * k, 7.8, 0.5], 'c_cloth2')
    m.cube(t, [-5.6 * k, 9.6, 3.0], [11.2 * k, 7.8, 0.5], 'c_cloth2')
    for y0, y1, ex in ((5.4, 9.0, 0.0), (2.6, 5.6, 0.6), (0.0, 2.8, 1.2)):
        m.cube(b, [-5.0 * k - ex, y0, -3.4 - ex], [10.0 * k + 2 * ex, y1 - y0, 0.5], 'c_cloth2')
        m.cube(b, [-5.0 * k - ex, y0, 3.4 + ex], [10.0 * k + 2 * ex, y1 - y0, 0.5], 'c_cloth2')
        for s in (1, -1):
            box(m, b, s, 5.0 * k + ex - 0.5, y0, -3.4 - ex, 0.5, y1 - y0, 7.3 + 2 * ex, 'c_cloth2')
    m.cube(b, [-4.4 * k - 1.2, 0.0, -4.62], [8.8 * k + 2.4, 0.9, 0.05], 'n_rune', faces=['north'])   # ourlet de runes
    m.cube(t, [-1.3, 9.6, -3.9], [2.6, 7.6, 0.4], 'c_cloth')
    m.cube(b, [-1.3, 0.6, -4.7], [2.6, 8.4, 0.4], 'c_cloth')
    for s in (1, -1):
        box(m, 'bras_' + cote(s), s, ax - 2.2, 11.6, -2.3, 4.6, 5.4, 4.6, 'c_cloth2')
        box(m, 'avbras_' + cote(s), s, ax - 2.3, 8.4, -2.4, 4.8, 4.6, 4.8, 'c_cloth2')    # manches larges
        box(m, 'avbras_' + cote(s), s, ax - 2.35, 8.4, -2.45, 0.05, 1.0, 4.9, 'n_rune', faces=['west'] if s < 0 else ['east'])
    # col de fourrure et tablettes de pierre gravees pendues a une chaine
    m.cube(t, [-5.4 * k, 16.4, -3.4], [10.8 * k, 1.8, 7.0], 'c_fur_cape')
    for x, y in ((-2.6, 13.6), (0.0, 12.6), (2.6, 13.6)):
        m.cube(t, [x - 0.9, y, -4.6], [1.8, 2.4, 0.6], 'n_stone')
        m.cube(t, [x - 0.6, y + 0.3, -4.65], [1.2, 1.8, 0.05], 'n_rune', faces=['north'])
        m.segment(t, [x, y + 2.4, -4.3], [-x * 0.1, 1, 0.4], 2.4, 0.2, 0.2, 'c_chain')
    # couronne d'eclats de pierre et capuchon
    m.cube(h, [-3.4, 21.4, -3.9], [6.8, 1.4, 6.4], 'c_cloth2')
    m.cube(h, [-3.6, 21.2, -4.1], [7.2, 0.8, 6.8], 'n_gold')
    for i, a_ in enumerate((-70, -38, -12, 12, 38, 70)):
        r = math.radians(a_)
        L = 3.6 if abs(a_) < 20 else 2.8 if abs(a_) < 50 else 2.0
        m.horn(h, [3.2 * math.sin(r), 21.8, -0.5 - 3.4 * math.cos(r)], [math.sin(r) * 0.3, 1, -0.2], L, 1.2, 'n_stone', parts=2)
    m.cube(h, [-0.5, 21.6, -4.25], [1.0, 1.0, 0.3], 'c_gem')
    # baton : hampe de fer, griffes d'or, monolithe de pierre qui flotte au-dessus, entoure de runes et d'eclats
    a, x0 = 'arme', -(ax + 0.2)
    m.segment(a, [x0, -0.2, 0.2], [0, 1, 0], 22.0, 0.8, 0.8, 'c_metal2')
    for y in (6.4, 12.0, 17.6):
        m.cube(a, [x0 - 0.6, y, -0.4], [1.2, 0.6, 1.2], 'n_gold')
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        m.horn(a, [x0 + dx * 0.3, 21.0, 0.2 + dz * 0.3], [dx * 0.8, 1, dz * 0.8], 2.6, 0.6, 'n_gold', bend=(-dx * 0.4, 0, -dz * 0.4), parts=2)
    m.cube(a, [x0 - 1.3, 23.6, -1.1], [2.6, 4.4, 2.6], 'n_stone', pivot=[x0, 25.8, 0.2], rotation=[0, 20, 0])
    m.cube(a, [x0 - 1.35, 24.0, -1.15], [2.7, 3.6, 2.7], 'n_rune', pivot=[x0, 25.8, 0.2], rotation=[0, 20, 0])
    for i in range(3):
        an = math.radians(i * 120 + 30)
        m.cube(a, [x0 + 2.6 * math.cos(an) - 0.4, 24.4 + i * 1.0, 0.2 + 2.6 * math.sin(an) - 0.4], [0.8, 0.8, 0.8], 'n_stone',
               pivot=[x0 + 2.6 * math.cos(an), 24.8 + i, 0.2 + 2.6 * math.sin(an)], rotation=[30, 40, 20])


def kit_brasseur(m, d):
    """Brasseur de guerre : gros ventre, tablier, bras nus, tonneau sur le dos (robinet d'or), chope et maillet de tonnelier."""
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    tresses_barbe(m, d, n=2, anneaux=1)
    m.cube(t, [-3.8 * k, 9.6, -3.0 - 1.2 * d['ventre'] - 1.0], [7.6 * k, 6.0, 0.5], 'f_leather')    # tablier sur le ventre
    m.cube(b, [-3.8 * k, 3.6, -3.7], [7.6 * k, 5.0, 0.5], 'f_leather')
    for s in (1, -1):
        box(m, 'bras_' + cote(s), s, ax - 2.05, 12.3, -2.15, 4.3, 5.4, 4.3, 'n_skin')    # bras nus
        box(m, t, s, 3.0, 9.0, 3.2, 1.2, 8.6, 0.8, 'f_strap', pivot=P(s, 3.6, 17, 3.4), rotation=[0, 0, s * 8])
    # bonnet de laine retombant
    m.cube(h, [-3.3, 21.8, -3.7], [6.6, 2.0, 6.2], 'c_cloth')
    m.segment(h, [0, 23.4, -0.2], [0.2, -0.5, 1], 4.0, 3.0, 1.8, 'c_cloth')
    m.cube(h, [-3.5, 21.4, -3.9], [7.0, 0.8, 6.6], 'c_fur_cape')
    # tonneau sur le dos : douelles, cercles de fer, robinet d'or, braises dans le foyer du bas (biere de feu)
    zc, yc = 7.4, 13.6
    for i in range(8):
        an = i * math.pi / 4
        m.cube(t, [-3.0, yc - 0.0 + 2.6 * math.cos(an) - 1.3, zc + 2.6 * math.sin(an) - 0.5], [6.0, 2.6, 1.0], 'f_wood',
               pivot=[0, yc + 2.6 * math.cos(an), zc + 2.6 * math.sin(an)], rotation=[math.degrees(an), 0, 0])
    m.cube(t, [-3.0, yc - 2.4, zc - 2.4], [6.0, 4.8, 4.8], 'f_wood')
    for x in (-2.6, 1.8):
        m.cube(t, [x, yc - 3.0, zc - 3.0], [0.8, 6.0, 6.0], 'c_metal')
    m.cube(t, [3.0, yc - 0.6, zc - 0.6], [1.4, 1.2, 1.2], 'n_gold')
    m.cube(t, [-3.4, yc - 0.6, zc - 0.6], [0.4, 1.2, 1.2], 'n_ember')
    # chope (main gauche) et maillet de tonnelier (main droite)
    g, x1 = 'arme_g', ax + 0.2
    m.cube(g, [x1 - 1.4, 7.6, -3.6], [2.8, 3.2, 2.8], 'f_wood')
    m.cube(g, [x1 - 1.5, 7.8, -3.7], [3.0, 0.5, 3.0], 'c_metal')
    m.cube(g, [x1 - 1.5, 10.0, -3.7], [3.0, 0.5, 3.0], 'c_metal')
    m.cube(g, [x1 - 1.2, 10.6, -3.4], [2.4, 0.8, 2.4], 'c_fur_cape')                   # mousse
    a, x0 = 'arme', -(ax + 0.2)
    m.segment(a, [x0, 4.0, 0.2], [0, 1, 0], 12.0, 1.0, 1.0, 'f_wood')
    m.cube(a, [x0 - 2.0, 14.6, -2.8], [4.0, 4.0, 6.0], 'f_wood')
    for zz in (-2.6, 2.4):
        m.cube(a, [x0 - 2.2, 14.4, zz - 0.2], [4.4, 4.4, 0.6], 'c_metal')


def kit_roi(m, d):
    """Le Thane de Forge-Noire : armure d'apparat noire et or, couronne d'or et de pointes de fer, manteau de fourrure,
    cape bordeaux jusqu'au sol, barbe immense a tresses d'or, grande hache runique a deux mains."""
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    tresses_barbe(m, d, n=3, anneaux=3)
    plastron(m, k)
    manches_fer(m, ax)
    brassards_fer(m, ax)
    bottes_fer(m, d)
    m.cube(t, [-1.6, 14.4, -3.75], [3.2, 2.4, 0.3], 'n_gold')
    m.cube(t, [-0.8, 14.9, -3.95], [1.6, 1.4, 0.3], 'c_gem')
    for s in (1, -1):
        epauliere(m, s, ax, 1.3, couches=3, rune=True)
        box(m, 'bras_' + cote(s), s, ax - 1.0, 17.0, -1.2, 2.4, 1.2, 2.4, 'n_gold', pivot=P(s, ax, 17.0, 0), rotation=[0, 0, s * -14])
    m.cube(b, [-4.6 * k, 2.4, -3.5], [9.2 * k, 6.0, 0.5], 'c_chain')
    m.cube(b, [-2.0, 0.8, -3.8], [4.0, 7.6, 0.4], 'c_cloth')
    # manteau : fourrure sur les epaules, cape bordeaux jusqu'au sol
    m.cube(t, [-6.2 * k, 16.2, -3.8], [12.4 * k, 2.6, 8.0], 'c_fur_cape')
    m.cube(t, [-5.8 * k, 0.4, 4.0], [11.6 * k, 16.8, 0.8], 'c_cape', pivot=[0, 17, 4.0], rotation=[5, 0, 0])
    # couronne : bandeau d'or a gemmes, pointes de fer noirci alternees avec des fleurons d'or
    m.cube(h, [-3.5, 21.6, -4.0], [7.0, 1.6, 6.6], 'n_gold')
    m.cube(h, [-3.0, 22.6, -3.4], [6.0, 1.2, 5.4], 'c_cloth')
    for x in (-1.8, 0.0, 1.8):
        m.cube(h, [x - 0.3, 22.1, -4.2], [0.6, 0.6, 0.3], 'c_gem')
    for i, a_ in enumerate(range(-150, 180, 30)):
        r = math.radians(a_)
        px, pz = 3.4 * math.sin(r), -0.7 - 3.2 * math.cos(r)
        if i % 2:
            m.horn(h, [px, 23.0, pz], [math.sin(r) * 0.15, 1, -math.cos(r) * 0.15], 3.0, 0.9, 'c_metal2', parts=2)
        else:
            m.horn(h, [px, 23.0, pz], [math.sin(r) * 0.1, 1, -math.cos(r) * 0.1], 2.0 if abs(a_) > 60 else 3.6, 1.1, 'n_gold', parts=2)
    m.cube('machoire', [-1.8, 16.6 - d['bl'] * 0.55, -5.0], [3.6, 1.0, 2.1], 'n_gold')   # agrafes de barbe
    m.cube('machoire', [-1.4, 16.6 - d['bl'] * 0.85, -4.9], [2.8, 0.9, 1.8], 'n_gold')
    # grande hache runique : longue hampe, double fer en croissant, tranchant d'or, pique au sommet
    a, x0 = 'arme', -(ax + 0.2)
    m.segment(a, [x0, -1.0, 0.2], [0, 1, 0], 24.0, 1.1, 1.1, 'f_wood')
    for y in (5.8, 9.0, 13.6):
        m.cube(a, [x0 - 0.7, y, -0.5], [1.4, 0.7, 1.4], 'n_gold')
    yt = 19.6
    m.cube(a, [x0 - 1.0, yt - 1.6, -1.2], [2.0, 4.0, 2.8], 'n_iron')
    for dz in (-1, 1):
        for i, (zz, hh) in enumerate(((1.0, 4.0), (2.6, 6.2), (4.2, 8.2), (5.6, 9.4))):
            z0 = dz * zz - (1.8 if dz < 0 else 0)
            m.cube(a, [x0 - 0.45, yt + 0.4 - hh / 2, z0], [0.9, hh, 1.8], 'c_metal')
        m.cube(a, [x0 - 0.3, yt + 0.4 - 4.9, dz * 7.4 - (0.6 if dz < 0 else 0)], [0.6, 9.8, 0.6], 'n_gold')
        m.cube(a, [x0 - 0.5, yt - 1.6, dz * 3.4 - (2.4 if dz < 0 else 0)], [0.05, 4.0, 2.4], 'n_rune', faces=['west'])
        m.cube(a, [x0 + 0.45, yt - 1.6, dz * 3.4 - (2.4 if dz < 0 else 0)], [0.05, 4.0, 2.4], 'n_rune', faces=['east'])
    m.horn(a, [x0, yt + 2.4, 0.2], [0, 1, 0], 4.0, 1.2, 'c_metal2', parts=3)


KITS = {'mineur': kit_mineur, 'gardien': kit_gardien, 'arbaletrier': kit_arbaletrier, 'runiste': kit_runiste,
        'brasseur': kit_brasseur, 'roi': kit_roi}

VIVES = ('n_eye', 'n_rune', 'n_ember', 'n_lens', 'c_gem', 'n_gold', 'f_rope', 'c_chain')

# prise en main : (droite, gauche) ; l'arme penche vers l'avant de tant de degres au repos
PRISES = {'mineur': (60, 0), 'gardien': (60, 0), 'arbaletrier': (0, 0), 'runiste': (0, 0), 'brasseur': (60, 0), 'roi': (20, 0)}


def build(rang):
    ech, k, bl, ventre, _ = RANGS[rang]
    m = Model('nain_' + rang)
    d = corps(m, k, bl, ventre)
    KITS[rang](m, d)
    tenir(m, PRISES[rang])
    agrandir(m, ech)
    return chanfrein(m, sauf=VIVES)
