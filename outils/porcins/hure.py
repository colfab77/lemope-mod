"""Les Hures : v2 du clan porcin, plus monstrueuse (orc / ogre / hobgobelin a tete de sanglier).

Meme squelette que la v1 (et que les fennecs, rats, felins) pour partager les animations, mais une autre bete :
- tres grands (3 a 3,6 blocs), voutes, la tete basse en avant du torse ;
- torse en tonneau, enorme bosse de trapezes, longs bras de gorille aux avant-bras enormes et gros poings ;
- jambes courtes et arquees sur des sabots fendus ;
- tete de verrat brutale : arcade lourde, petits yeux rouges, gueule a la machoire prognathe garnie de dents,
  grandes defenses du bas qui remontent, petites defenses du haut, anneau dans le groin, oreilles dechirees ;
- peau nue et marbree (cicatrices, griffes de peinture de guerre), creete de soies noires du crane au bas du dos.

Troupes (deux configurations chacune, 4 peaux : rose, cendre, brun, noir) :
- brute : hache a barbe enorme / deux tranchoirs ;
- traqueur : javelots / haches de jet ;
- sorcier : masque de crane et baton-brasero (feu) / capuche a cornes et cage a braises ;
- tambour : grand cor et banniere de cranes / tambour de guerre ;
- massacreur : armure de plaques a pointes, fleau a boulet / masse de guerre geante ;
- seigneur : couronne de cornes et crane de verrat, manteau d'ours, tranchoir geant / grande hache double.
Unites : pixels (16 = un bloc), dessine petit puis agrandi. Sol a y = 0, avant vers -Z, cote +1 = os '_l'.
"""
import math
import outils_porcins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, fuseau, ovoide
from porcin import agrandir, cote, tenir

#   echelle, largeur (k), voute, ventre, defenses, nom affiche
RANGS = {
    'brute': (1.62, 1.30, -26, 1.0, 1.0, 'Hure brute'),
    'traqueur': (1.52, 1.16, -22, 0.6, 0.8, 'Hure traqueur'),
    'sorcier': (1.48, 1.10, -32, 0.9, 0.8, 'Hure sorcier'),
    'tambour': (1.58, 1.26, -24, 1.2, 0.9, 'Hure tambour de guerre'),
    'massacreur': (1.82, 1.42, -24, 1.1, 1.2, 'Hure massacreur'),
    'seigneur': (2.0, 1.56, -18, 1.6, 1.4, 'Seigneur Hure'),
}
CLASSES = list(RANGS)
CONFIGS = {
    'brute': ('hache a barbe', 'deux tranchoirs'),
    'traqueur': ('javelots', 'haches de jet'),
    'sorcier': ('crane et brasero', 'cornes et cage a braises'),
    'tambour': ('cor et banniere', 'tambour de guerre'),
    'massacreur': ('fleau a boulet', 'masse geante'),
    'seigneur': ('tranchoir geant', 'hache double'),
}


# ====================================================================== corps
def corps(m, k, voute, ventre, defenses):
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 11, 1])
    b = 'bassin'
    m.cube(b, [-4.2 * k, 9.0, -2.6], [8.4 * k, 4.4, 6.0], 'h_skin')

    # ------------------------------------------------------------------ jambes courtes, arquees, sabots fendus
    hx = 3.0 * k
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, hx, 10.5, 0.6), [18, 0, s * -8])
        m.bone(t, c, P(s, hx + 0.4, 5.8, -0.2), [-32, 0, s * 4])
        m.bone(p, t, P(s, hx + 0.4, 1.8, 0.2), [14, 0, s * 2])
        m.mirror_group('jambe')
        box(m, c, s, hx - 2.9, 5.2, -2.9, 5.8, 6.2, 6.0, 'h_skin')
        box(m, t, s, hx - 1.9, 2.0, -1.9, 4.2, 4.2, 4.0, 'h_skin')
        box(m, t, s, hx - 1.6, 4.0, -2.3, 3.4, 1.8, 0.6, 'h_dark')                      # tibia saillant
        box(m, t, s, hx - 2.2, 1.4, -2.2, 4.8, 1.6, 4.6, 'f_fur')                       # fanon
        for dx in (-1.0, 1.0):
            box(m, p, s, hx + 0.4 + dx - 0.95, 0, -3.8, 1.9, 2.0, 4.0, 'p_hoof')
        box(m, p, s, hx - 0.8, 0.5, 0.2, 2.4, 1.1, 1.2, 'p_hoof')                      # ergot
        m.mirror_group(None)

    # ------------------------------------------------------------------ torse en tonneau, bosse de trapezes
    m.bone('torse', b, [0, 13.0, 0.8], [voute, 0, 0])
    t = 'torse'
    m.cube(t, [-4.4 * k, 12.2, -2.8], [8.8 * k, 4.4, 6.0], 'h_skin')
    ovoide(m, t, [0, 14.2, -2.6 - 1.6 * ventre], [0, 15.2, 2.0], 3.8 * k * (0.8 + 0.2 * ventre), 'h_belly', n=4, ep=1.2, bouts=0.55)
    m.cube(t, [-5.6 * k, 16.2, -3.4], [11.2 * k, 6.4, 7.2], 'h_skin')
    for s in (1, -1):
        box(m, t, s, 0.3, 18.2, -4.0, 4.6 * k, 3.6, 0.8, 'h_skin')                        # pectoraux
    m.cube(t, [-4.8 * k, 22.2, -2.4], [9.6 * k, 3.0, 6.2], 'h_dark')                      # trapezes
    m.cube(t, [-3.2 * k, 24.8, -1.2], [6.4 * k, 2.0, 4.6], 'h_dark')
    m.cube(t, [-3.6 * k, 16.0, 3.6], [7.2 * k, 6.0, 0.8], 'h_dark')                       # dos
    # creete de soies noires le long de l'echine
    for i in range(8):
        y = 27.0 - i * 1.6
        z = 1.2 + i * 0.55
        lame(m, t, [0, y, z], 1.1, 4.6 - i * 0.3, 2.6 - i * 0.15, 'p_bristle', rot=(40 + i * 6, 0, 0))

    # ------------------------------------------------------------------ tete basse en avant
    m.bone('cou', t, [0, 23.0, -2.4], [26, 0, 0])
    m.cube('cou', [-2.8 * k * 0.9, 20.8, -5.6], [5.6 * k * 0.9, 3.6, 4.6], 'h_skin')
    m.bone('tete', 'cou', [0, 22.4, -5.6], [6, 0, 0])
    h = 'tete'
    m.cube(h, [-3.1, 20.8, -9.6], [6.2, 4.6, 5.6], 'h_skin')                              # crane
    m.cube(h, [-2.5, 25.2, -9.0], [5.0, 0.8, 4.4], 'h_dark')
    m.cube(h, [-3.3, 24.0, -10.2], [6.6, 1.4, 1.4], 'h_dark')                             # arcade lourde
    # groin court et large, retrousse
    m.cube(h, [-2.4, 21.2, -12.6], [4.8, 3.4, 3.2], 'h_skin')
    m.cube(h, [-2.0, 21.4, -13.8], [4.0, 3.0, 1.4], 'h_skin')
    m.cube(h, [-1.7, 24.4, -13.2], [3.4, 0.6, 3.4], 'h_dark')                             # rides du groin
    m.cube(h, [-2.1, 21.3, -14.4], [4.2, 3.2, 0.7], 'p_snout')
    m.cube(h, [-0.9, 20.5, -14.6], [1.8, 0.8, 0.4], 'c_trim')                            # anneau
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 1.5, 23.0, -10.25, 1.2, 0.7, 0.3, 'p_eye')
        m.mirror_group(None)
        box(m, h, s, 2.6, 20.6, -9.6, 1.0, 2.6, 4.2, 'h_skin')                          # bajoues
        # petites defenses du haut, qui sortent du groin
        m.horn(h, P(s, 2.0, 21.6, -12.8), [s * 0.9, -0.3, 0.1], 2.2, 0.8, 'p_tusk', parts=1)
    # creete sur le crane
    for i in range(4):
        lame(m, h, [0, 25.6 - i * 0.2, -9.2 + i * 1.5], 1.0, 3.4 - i * 0.2, 1.8, 'p_bristle', rot=(24 + i * 12, 0, 0))
    # machoire prognathe, rangee de dents, grandes defenses du bas
    m.bone('machoire', h, [0, 21.0, -9.4])
    m.cube('machoire', [-2.9, 18.6, -14.2], [5.8, 2.4, 5.6], 'h_skin')
    m.cube('machoire', [-2.4, 18.0, -13.6], [4.8, 0.8, 3.6], 'h_dark')
    for x in (-1.4, -0.45, 0.45, 1.4):
        m.cube('machoire', [x - 0.3, 21.0, -14.1], [0.6, 0.8, 0.5], 'p_tusk')
    dl = 5.2 * defenses
    for s in (1, -1):
        m.mirror_group('defense')
        m.horn('machoire', P(s, 2.3, 20.4, -13.4), [s * 0.4, 1, -0.2], dl, 1.4 + 0.2 * defenses, 'p_tusk', bend=(s * 0.12, -0.1, 0.4), parts=4)
        m.mirror_group(None)
    # oreilles dechirees, tirees en arriere ; anneaux de fer
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        px, py, pz = P(s, 2.8, 24.4, -7.2)
        m.bone(o, h, [px, py, pz], [-6, s * -50, s * -66])
        m.cube(o, [px - 1.5, py, pz - 0.35], [3.0, 1.8, 0.7], 'h_skin')
        m.cube(o, [px - 1.1, py + 1.8, pz - 0.3], [2.2 if s > 0 else 1.4, 1.6, 0.6], 'h_skin')
        m.cube(o, [px - 0.5, py + 3.4, pz - 0.25], [1.0, 1.0, 0.5], 'h_dark')
        m.cube(o, [px - 1.0, py + 0.3, pz - 0.45], [2.0, 2.6, 0.15], 'f_ear_in')
        m.cube(o, [px - 1.6, py + 0.6, pz - 0.5], [0.4, 0.8, 0.8], 'c_metal')

    # ------------------------------------------------------------------ bras de gorille : avant-bras enormes, gros poings
    ax = 5.4 * k
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, ax, 22.0, 0.0), [30, 0, s * -10])
        m.bone(f, a, P(s, ax + 0.4, 15.6, 0.0), [18, 0, s * 6])
        m.bone(mn, f, P(s, ax + 0.4, 8.8, 0.0))
        m.mirror_group('bras')
        box(m, a, s, ax - 2.4, 19.0, -2.7, 5.2, 3.8, 5.4, 'h_skin')                   # deltoide
        box(m, a, s, ax - 2.0, 15.2, -2.2, 4.4, 4.2, 4.6, 'h_skin')
        box(m, f, s, ax - 2.0, 9.4, -2.5, 4.8, 6.4, 5.0, 'h_skin')
        box(m, f, s, ax - 1.7, 8.8, -2.2, 4.2, 1.2, 4.4, 'f_wrap')                    # poignet bande
        box(m, mn, s, ax - 1.8, 5.8, -2.4, 4.0, 3.2, 4.6, 'h_skin')
        for dz in (-1.8, -0.4, 1.0):
            box(m, mn, s, ax - 1.6, 5.0, dz - 0.5, 1.6, 1.0, 1.2, 'h_dark')            # phalanges
        box(m, mn, s, ax + 1.4, 6.6, -2.0, 0.8, 1.6, 1.4, 'h_dark')                   # pouce
        m.mirror_group(None)
    m.bone('arme', 'main_r', [-(ax + 0.4), 7.2, 0.0])
    m.bone('arme_g', 'main_l', [ax + 0.4, 7.2, 0.0])

    # ------------------------------------------------------------------ queue en tire-bouchon
    m.bone('queue1', b, [0, 11.6, 3.4], [40, 0, 0])
    m.bone('queue2', 'queue1', [0, 11.6, 5.0], [0, 60, 0])
    m.bone('queue3', 'queue2', [0, 11.6, 6.4], [0, -70, 30])
    m.segment('queue1', [0, 11.6, 3.2], [0, 0, 1], 2.0, 1.0, 1.0, 'h_skin')
    m.segment('queue2', [0, 11.6, 4.8], [0, 0, 1], 1.8, 0.9, 0.9, 'h_skin')
    fuseau(m, 'queue3', [0, 11.6, 6.2], [0, 11.6, 8.4], 1.0, 1.4, 'p_bristle', n=1, ep=1.0)
    return dict(k=k, ax=ax, hx=hx)


# ====================================================================== pieces communes
def pagne(m, k, mat='c_cloth', long_=5.0, cuir=True):
    """Ceinture de cuir a boucle de crane, pans de tissu dechire devant et derriere."""
    b = 'bassin'
    m.cube(b, [-4.5 * k, 11.6, -3.0], [9.0 * k, 1.8, 6.8], 'f_leather')
    m.cube(b, [-1.2, 11.0, -3.6], [2.4, 2.6, 0.8], 'f_bone')                              # boucle-crane
    m.cube(b, [-0.8, 11.6, -3.8], [0.6, 0.6, 0.2], 'p_eye' if False else 'f_tip')
    m.cube(b, [-2.4 * k, 11.6 - long_, -3.2], [4.8 * k, long_, 0.5], mat)
    m.cube(b, [-2.8 * k, 11.6 - long_ - 0.6, 3.9], [5.6 * k, long_ + 0.6, 0.5], mat)
    if cuir:
        for s in (1, -1):
            box(m, b, s, 3.2 * k, 7.4, -2.6, 0.5, 4.2, 5.0, 'f_leather', pivot=P(s, 3.4 * k, 11.6, 0), rotation=[0, 0, s * -10])


def epauliere(m, s, ax, taille=1.0, pointes=3, mat='c_metal'):
    """Grosse epauliere de fer battu, herissee de pointes."""
    a = 'bras_' + cote(s)
    box(m, a, s, ax - 2.8, 20.6, -3.2, 6.0 * taille, 2.6, 6.4 * taille, mat, pivot=P(s, ax, 22.0, 0), rotation=[0, 0, s * -18])
    box(m, a, s, ax - 2.6, 18.8, -3.0, 5.6 * taille, 2.2, 6.0 * taille, mat, pivot=P(s, ax, 22.0, 0), rotation=[0, 0, s * -30])
    for j in range(pointes):
        z = -2.0 + j * (4.0 / max(1, pointes - 1))
        m.horn(a, P(s, ax + 1.0, 23.0, z), [s * 0.5, 1, 0.1 * (j - 1)], 4.4 * taille - abs(j - 1) * 0.8, 1.3, 'c_metal2', parts=2)


def fourrure_epaules(m, k, mat='f_fur_dark'):
    t = 'torse'
    m.cube(t, [-5.8 * k, 21.4, -3.4], [11.6 * k, 2.6, 7.8], mat)
    m.cube(t, [-4.4 * k, 23.8, -2.2], [8.8 * k, 1.6, 5.6], mat)


def chaine(m, bone, a, b_, n, mat='c_chain', ep=0.7):
    """Chaine droite de a a b_ (maillons alternes)."""
    for i in range(n):
        u = (i + 0.5) / n
        p = [a[j] + (b_[j] - a[j]) * u for j in range(3)]
        L = math.dist(a, b_) / n * 1.1
        d = [(b_[j] - a[j]) for j in range(3)]
        m.segment(bone, [p[j] - d[j] / n * 0.55 for j in range(3)], d, L, ep * (1.4 if i % 2 else 0.6), ep * (0.6 if i % 2 else 1.4), mat)


def brassards(m, ax, mat='f_leather', pointes=False):
    for s in (1, -1):
        box(m, 'avbras_' + cote(s), s, ax - 2.2, 10.2, -2.7, 5.2, 4.2, 5.4, mat)
        if pointes:
            m.horn('avbras_' + cote(s), P(s, ax + 2.8, 12.6, 0.0), [s, 0.3, 0], 2.2, 1.0, 'c_metal2', parts=1)


def bandes_jambes(m, k, mat='f_wrap'):
    for s in (1, -1):
        box(m, 'tibia_' + cote(s), s, 3.0 * k - 2.15, 2.6, -2.15, 4.7, 2.8, 4.5, mat)


def cranes_ceinture(m, k, n=3):
    for i in range(n):
        x = -3.4 * k + i * 1.8
        m.cube('bassin', [x - 0.9 + 2.0 * k, 8.0 - (i % 2) * 0.6, -3.8 + i * 0.2], [1.8, 1.8, 1.8], 'f_bone')
        m.cube('bassin', [x - 0.5 + 2.0 * k, 8.4 - (i % 2) * 0.6, -3.9 + i * 0.2], [0.4, 0.4, 0.2], 'f_tip')


# ====================================================================== armes
def hache_barbe(m, bone, x0, y0, L, R):
    """Hache a barbe : long manche, lame en croissant qui descend en barbe, pointe a l'arriere."""
    m.segment(bone, [x0, y0, 0.0], [0, 1, 0], L, 1.1, 1.1, 'f_wood')
    yt = y0 + L - 1.0
    m.cube(bone, [x0 - 0.8, yt - 2.4, -1.2], [1.6, 3.2, 2.4], 'c_metal2')                 # douille
    for i, (zz, y1, y2) in enumerate(((-1.2, -2.0, 1.0), (-2.8, -3.2, 1.6), (-4.4, -4.6, 2.0), (-6.0, -5.8, 2.2), (-7.2, -6.6, 1.6))):
        m.cube(bone, [x0 - 0.45 + i * 0.03, yt + y1, zz - 1.6], [0.9 - i * 0.06, y2 - y1, 1.6], 'c_metal')
    m.cube(bone, [x0 - 0.25, yt - 6.8, -8.6], [0.5, 8.8, 1.0], 'c_trim')                  # tranchant
    m.horn(bone, [x0, yt - 0.6, 1.2], [0, 0.1, 1], 4.0, 1.4, 'c_metal2', parts=2)
    m.horn(bone, [x0, y0 + L, 0.0], [0, 1, 0], 2.4, 1.0, 'c_metal2', parts=2)
    m.cube(bone, [x0 - 0.7, y0 + 1.2, -0.7], [1.4, 3.6, 1.4], 'f_leather')


def tranchoir(m, bone, x0, y0, L, larg, mat='c_metal'):
    """Tranchoir de boucher : lame rectangulaire, dos epais, trou au coin, manche court."""
    m.segment(bone, [x0, y0, 0.0], [0, 1, 0], 4.4, 1.2, 1.2, 'f_leather')
    m.cube(bone, [x0 - 0.4, y0 + 4.0, -larg + 0.6], [0.8, L, larg], mat)
    m.cube(bone, [x0 - 0.55, y0 + 4.0, 0.0], [1.1, L, 1.0], 'c_metal2')                    # dos
    m.cube(bone, [x0 - 0.2, y0 + 4.0, -larg + 0.1], [0.4, L, 0.8], 'c_trim')              # fil
    m.cube(bone, [x0 - 0.5, y0 + 4.0 + L - 2.4, -larg + 1.4], [1.0, 1.4, 1.4], 'f_tip')   # trou


def massue(m, bone, x0, y0, L, R, pointes=True):
    """Masse de guerre : gros fut de bois cercle de fer, clous."""
    m.segment(bone, [x0, y0, 0.0], [0, 1, 0], L * 0.5, 1.2, 1.2, 'f_wood')
    fuseau(m, bone, [x0, y0 + L * 0.45, 0.0], [x0, y0 + L, 0.0], R * 0.55, R, 'f_wood', n=3, ep=1.0)
    for i in range(2):
        yy = y0 + L * (0.65 + i * 0.25)
        m.cube(bone, [x0 - R * 0.9, yy, -R * 0.9], [R * 1.8, 1.2, R * 1.8], 'c_metal')
    if pointes:
        for i in range(3):
            yy = y0 + L * (0.6 + i * 0.15)
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                m.horn(bone, [x0 + dx * R * (0.7 + i * 0.1), yy, dz * R * (0.7 + i * 0.1)], [dx, 0.15, dz + 0.01], 1.8, 0.8, 'c_metal2', parts=1)
    m.cube(bone, [x0 - 0.8, y0 + 0.6, -0.8], [1.6, 3.0, 1.6], 'f_leather')


# ====================================================================== troupes
def kit_brute(m, d, conf):
    k, ax = d['k'], d['ax']
    t, h = 'torse', 'tete'
    pagne(m, k)
    bandes_jambes(m, k)
    brassards(m, ax)
    cranes_ceinture(m, k, 2)
    # baudrier de chaine en travers du torse
    chaine(m, t, [-5.0 * k, 23.0, -3.6], [4.6 * k, 13.0, -3.6], 7)
    if conf == '':
        epauliere(m, -1, ax, 1.0, pointes=3)
        box(m, 'bras_l', 1, ax - 2.6, 19.6, -2.9, 5.6, 2.4, 5.8, 'f_fur_dark')            # peau de bete a gauche
        hache_barbe(m, 'arme', -(ax + 0.4), 1.0, 26.0, 7.0)
    else:
        fourrure_epaules(m, k)
        # calotte de fer a cornes
        m.cube(h, [-3.4, 24.2, -10.0], [6.8, 1.8, 6.0], 'c_metal')
        m.cube(h, [-2.6, 25.8, -9.2], [5.2, 0.8, 4.4], 'c_metal')
        for s in (1, -1):
            m.horn(h, P(s, 3.2, 25.0, -7.4), [s * 1, 0.3, 0.2], 6.0, 1.6, 'f_bone', bend=(0, 0.5, -0.2), parts=4)
        tranchoir(m, 'arme', -(ax + 0.4), 3.6, 11.0, 6.0)
        tranchoir(m, 'arme_g', ax + 0.4, 3.6, 10.0, 5.4, 'c_metal2')


def kit_traqueur(m, d, conf):
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    pagne(m, k, 'f_leather', long_=6.0, cuir=False)
    bandes_jambes(m, k, 'f_fur')
    brassards(m, ax, 'f_wrap')
    # peau de loup sur la tete et le dos, collier de dents
    m.cube(h, [-3.4, 24.6, -10.0], [6.8, 1.6, 6.4], 'f_fur_dark')
    m.cube(h, [-1.8, 24.8, -12.6], [3.6, 1.8, 2.8], 'f_fur_dark')
    m.cube(h, [-1.2, 24.4, -13.0], [2.4, 0.6, 0.6], 'p_tusk')
    for s in (1, -1):
        box(m, h, s, 1.4, 26.2, -9.4, 1.0, 1.6, 0.6, 'f_fur_dark')
    m.cube(t, [-4.4 * k, 9.0, 4.6], [8.8 * k, 16.0, 0.6], 'f_fur_dark', pivot=[0, 25, 4.6], rotation=[6, 0, 0])
    for i in range(7):
        x = -3.0 + i
        m.horn(t, [x * k, 21.6 - abs(x) * 0.5, -4.2 + abs(x) * 0.2], [0, -1, -0.2], 1.4, 0.5, 'p_tusk', parts=1)
    if conf == '':
        # faisceau de javelots dans le dos, un en main
        m.cube(t, [-1.8, 13.0, 5.0], [3.6, 7.0, 2.4], 'f_leather', pivot=[0, 17, 5], rotation=[0, 0, -16])
        for i in range(5):
            m.segment(t, [-1.2 + i * 0.6, 14.0, 6.2], [-0.32, 1, 0.1], 15.0, 0.5, 0.5, 'f_wood')
            m.horn(t, [-1.2 + i * 0.6 - 0.32 * 14.0, 28.0, 7.6], [-0.32, 1, 0.1], 2.2, 0.8, 'c_metal', parts=1)
        x0 = -(ax + 0.4)
        m.segment('arme', [x0, 0.0, 0.0], [0, 1, -0.03], 24, 0.8, 0.8, 'f_wood')
        m.horn('arme', [x0, 24.0, -0.7], [0, 1, 0], 3.6, 1.4, 'c_metal', parts=2)
        for s in (1, -1):
            m.horn('arme', [x0, 24.4, -0.7], [0, -1, s * 0.8], 1.6, 0.6, 'c_metal', parts=1)
    else:
        # haches de jet a la ceinture et dans chaque main
        for s in (1, -1):
            box(m, b, s, 4.0 * k, 6.0, -1.0, 0.6, 6.0, 0.8, 'f_wood')
            box(m, b, s, 4.0 * k - 0.1, 9.4, -3.2, 0.8, 2.6, 2.4, 'c_metal')
        for bone, x0 in (('arme', -(ax + 0.4)), ('arme_g', ax + 0.4)):
            m.segment(bone, [x0, 4.0, 0.0], [0, 1, 0], 11.0, 0.8, 0.8, 'f_wood')
            m.cube(bone, [x0 - 0.4, 12.0, -4.2], [0.8, 3.4, 3.6], 'c_metal')
            m.cube(bone, [x0 - 0.25, 11.4, -4.6], [0.5, 4.6, 0.8], 'c_trim')


def kit_sorcier(m, d, conf):
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    # robe de peaux cousues, fetiches, os, dents
    m.cube(b, [-4.6 * k, 1.0, -3.2], [9.2 * k, 11.0, 0.6], 'p_hide')
    m.cube(b, [-4.8 * k, 0.6, 3.8], [9.6 * k, 11.4, 0.6], 'p_hide')
    for s in (1, -1):
        box(m, b, s, 4.4 * k, 1.0, -3.0, 0.6, 10.6, 7.0, 'p_hide')
    m.cube(b, [-4.7 * k, 11.0, -3.4], [9.4 * k, 1.6, 7.6], 'f_rope')
    fourrure_epaules(m, k, 'f_fur')
    for i in range(5):
        x = -2.4 + i * 1.2
        m.cube(t, [x * k - 0.5, 15.6 + abs(x) * 0.6, -4.4], [1.0, 1.0, 0.8], 'f_bone')
    m.segment(b, [3.6 * k, 11.0, -3.0], [0, -1, -0.1], 4.0, 0.3, 0.3, 'f_rope')
    m.cube(b, [3.6 * k - 0.8, 5.6, -3.8], [1.6, 1.6, 1.6], 'f_bone')
    if conf == '':
        # masque fait d'un crane de verrat, defenses, orbites de braise
        m.cube(h, [-3.6, 21.6, -11.2], [7.2, 4.4, 4.8], 'f_bone')
        m.cube(h, [-2.6, 20.8, -14.6], [5.2, 3.4, 3.6], 'f_bone')
        m.cube(h, [-2.2, 21.0, -15.2], [4.4, 2.6, 0.6], 'f_tip')
        for s in (1, -1):
            box(m, h, s, 1.0, 23.4, -11.35, 1.4, 1.0, 0.2, 'p_ember')
            m.horn(h, P(s, 2.4, 21.4, -13.6), [s * 0.6, 1, -0.2], 4.6, 1.2, 'f_bone', bend=(s * 0.1, 0, 0.3), parts=3)
            m.horn(h, P(s, 3.0, 25.4, -8.6), [s * 1, 0.6, 0.6], 5.0, 1.2, 'p_tusk', bend=(0, 0.4, 0), parts=3)
        # baton-brasero : un crane cornu en haut, une coupe de fer pleine de braises
        a, x0 = 'arme', -(ax + 0.4)
        m.segment(a, [x0, -1.0, 0.0], [0, 1, -0.04], 30, 1.0, 1.0, 'f_wood')
        m.cube(a, [x0 - 1.8, 28.6, -1.8], [3.6, 1.0, 3.6], 'c_metal')
        for s in (1, -1):
            m.horn(a, [x0 + s * 1.6, 29.4, -0.2], [s * 0.3, 1, 0], 3.4, 0.6, 'c_metal2', parts=1)
        m.cube(a, [x0 - 1.4, 29.6, -1.4], [2.8, 1.6, 2.8], 'p_ember')
        m.cube(a, [x0 - 1.2, 24.4, -2.2], [2.4, 2.4, 2.8], 'f_bone')
        for s in (1, -1):
            m.horn(a, [x0 + s * 1.0, 25.6, -2.0], [s * 1, 0.4, -0.3], 3.0, 0.8, 'p_tusk', parts=2)
    else:
        # capuche a cornes de belier, peinture blanche, cage a braises (main gauche)
        m.cube(h, [-3.6, 23.8, -10.4], [7.2, 2.6, 7.2], 'p_hide')
        m.cube(t, [-3.6 * k, 20.0, 3.6], [7.2 * k, 6.0, 1.0], 'p_hide')
        for s in (1, -1):
            m.horn(h, P(s, 3.0, 25.4, -7.0), [s * 0.6, 0.6, 1], 8.0, 1.8, 'f_bone', bend=(s * 0.2, -0.55, -0.5), parts=6)
        g, x1 = 'arme_g', ax + 0.4
        m.segment(g, [x1, 7.6, 0.0], [0, -1, 0], 2.4, 0.3, 0.3, 'c_chain')
        for dx in (-1.4, 1.2):
            for dz in (-1.4, 1.2):
                m.cube(g, [x1 + dx, 0.4, dz], [0.3, 4.8, 0.3], 'c_metal')
        m.cube(g, [x1 - 1.6, 0.0, -1.6], [3.4, 0.6, 3.4], 'c_metal')
        m.cube(g, [x1 - 1.6, 5.2, -1.6], [3.4, 0.6, 3.4], 'c_metal')
        m.cube(g, [x1 - 1.0, 0.6, -1.0], [2.0, 2.4, 2.0], 'p_ember')
        # baton noueux couvert de cranes
        a, x0 = 'arme', -(ax + 0.4)
        m.segment(a, [x0, -1.0, 0.0], [0, 1, -0.04], 28, 1.1, 1.1, 'f_wood')
        for i, yy in enumerate((26.0, 22.8)):
            m.cube(a, [x0 - 1.3 + i * 0.2, yy, -2.2], [2.6 - i * 0.4, 2.4 - i * 0.4, 2.8], 'f_bone')
            m.cube(a, [x0 - 0.8, yy + 0.8, -2.4], [0.5, 0.5, 0.2], 'p_ember')
            m.cube(a, [x0 + 0.3, yy + 0.8, -2.4], [0.5, 0.5, 0.2], 'p_ember')
        m.horn(a, [x0, 28.0, -0.5], [0, 1, 0.2], 4.0, 1.4, 'f_bone', bend=(0.3, 0, 0), parts=3)


def kit_tambour(m, d, conf):
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    pagne(m, k)
    bandes_jambes(m, k)
    brassards(m, ax)
    fourrure_epaules(m, k)
    # banniere de cranes dans le dos
    m.segment(t, [1.6, 10.0, 5.0], [0, 1, 0.06], 34, 0.9, 0.9, 'f_wood')
    m.segment(t, [-4.0, 41.0, 7.0], [1, 0, 0], 11.0, 0.7, 0.7, 'f_wood')
    m.cube(t, [-3.6, 29.0, 6.6], [10.4, 11.4, 0.5], 'c_cloth')
    m.cube(t, [-2.0, 31.0, 6.4], [7.2, 6.6, 0.3], 'p_paint')
    m.cube(t, [0.2, 42.4, 5.8], [2.8, 2.6, 3.0], 'f_bone')
    for x in (-4.0, 7.0):
        m.cube(t, [x - 0.9, 37.0, 6.2], [1.8, 1.8, 1.8], 'f_bone')
        m.horn(t, [x, 41.6, 7.0], [0, 1, 0], 3.0, 0.8, 'p_tusk', parts=2)
    if conf == '':
        # grand cor de guerre en corne (main gauche), masse cloutee (main droite)
        g, x1 = 'arme_g', ax + 1.4
        p0 = [x1, 7.4, -3.4]
        m.horn(g, p0, [0, 0.3, -1], 14.0, 3.4, 'p_tusk', bend=(0, 0.4, 0.25), parts=6)
        m.horn(g, p0, [0, -0.1, 1], 3.2, 3.0, 'p_tusk', parts=1)
        for i, zz in enumerate((-3.4, -7.0)):
            m.cube(g, [x1 - 1.8 + i * 0.3, 5.6 + i * 0.8, zz - 0.4], [3.6 - i * 0.6, 3.6 - i * 0.6, 0.8], 'c_metal')
        massue(m, 'arme', -(ax + 0.4), 2.0, 14.0, 2.4)
    else:
        # gros tambour de guerre en peau, deux mailloches d'os
        m.cube(t, [-4.6 * k, 11.4, -9.4], [9.2 * k, 7.6, 5.2], 'p_hide')
        m.cube(t, [-4.8 * k, 11.8, -9.6], [9.6 * k, 6.8, 0.4], 'f_wood')
        m.cube(t, [-4.8 * k, 11.8, -4.4], [9.6 * k, 6.8, 0.4], 'f_wood')
        for s in (1, -1):
            box(m, t, s, 4.5 * k, 11.6, -9.2, 0.4, 7.2, 4.8, 'f_rope')
        m.cube(t, [-2.0, 14.0, -9.8], [4.0, 3.0, 0.2], 'p_paint')
        for bone, x0 in (('arme', -(ax + 0.4)), ('arme_g', ax + 0.4)):
            m.segment(bone, [x0, 5.4, 0.0], [0, 1, -0.6], 8.0, 0.8, 0.8, 'f_bone')
            m.cube(bone, [x0 - 1.0, 10.8, -5.4], [2.0, 2.0, 2.0], 'f_bone')


def kit_massacreur(m, d, conf):
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    # plaques de fer brut rivetees, herissees de pointes
    m.cube(t, [-5.8 * k, 16.0, -4.2], [11.6 * k, 6.6, 0.9], 'c_metal')
    m.cube(t, [-4.8 * k, 12.4, -3.6], [9.6 * k, 3.8, 0.8], 'c_metal2')
    m.cube(t, [-5.0 * k, 15.4, 4.4], [10.0 * k, 8.4, 0.9], 'c_metal')
    for x in (-3.2, 0.0, 3.2):
        m.horn(t, [x * k, 19.0, -4.6], [0, 0.15, -1], 3.0, 1.3, 'c_metal2', parts=2)
    for x in (-2.8, 0.0, 2.8):
        m.horn(t, [x * k, 21.0, 5.2], [0, 0.5, 1], 3.2, 1.2, 'c_metal2', parts=2)
    m.cube(t, [-4.2 * k, 22.4, -3.0], [8.4 * k, 2.2, 6.6], 'c_metal2')                    # gorgerin
    for s in (1, -1):
        epauliere(m, s, ax, 1.2, pointes=3)
        brassards(m, ax, 'c_metal', pointes=True) if s > 0 else None
        box(m, 'cuisse_' + cote(s), s, 3.0 * k - 3.0, 6.0, -3.3, 6.2, 4.6, 0.7, 'c_metal')
        m.horn('cuisse_' + cote(s), P(s, 3.0 * k, 7.0, -3.4), [0, 0.3, -1], 2.4, 1.2, 'c_metal2', parts=1)
        box(m, 'tibia_' + cote(s), s, 3.0 * k - 2.2, 2.4, -2.4, 4.8, 3.2, 5.0, 'c_metal')
    pagne(m, k, 'c_chain', long_=5.4)
    # heaume-masque de fer : trou pour le groin et les defenses, fentes rouges, pointes
    m.cube(h, [-3.5, 21.2, -10.6], [7.0, 4.8, 6.4], 'c_metal')
    m.cube(h, [-2.7, 21.6, -12.4], [5.4, 3.6, 1.8], 'c_metal')
    for s in (1, -1):
        box(m, h, s, 1.0, 23.2, -10.75, 1.6, 0.5, 0.2, 'p_eye')
    for i, a in enumerate((-50, -25, 0, 25, 50)):
        m.horn(h, [-math.sin(math.radians(a)) * 2.8, 25.8, -8.0 + abs(a) * 0.02], [-math.sin(math.radians(a)), 1, 0.2], 3.8 - abs(a) * 0.02, 1.2, 'c_metal2', parts=2)
    # cape de peau d'ours en lambeaux
    m.cube(t, [-4.6 * k, 6.0, 5.4], [9.2 * k, 17.0, 0.7], 'f_fur_dark', pivot=[0, 23, 5.4], rotation=[10, 0, 0])
    if conf == '':
        # fleau : manche, chaine, boulet a pointes qui pend
        a, x0 = 'arme', -(ax + 0.4)
        m.segment(a, [x0, 3.0, 0.0], [0, 1, -0.3], 9.0, 1.2, 1.2, 'f_wood')
        m.cube(a, [x0 - 0.9, 11.2, -3.6], [1.8, 1.4, 1.8], 'c_metal')
        chaine(m, a, [x0, 11.4, -2.8], [x0, 4.0, -8.0], 5, ep=0.8)
        cx, cy, cz = x0, 2.0, -9.4
        m.cube(a, [cx - 2.4, cy - 2.4, cz - 2.4], [4.8, 4.8, 4.8], 'c_metal')
        for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1), (0.7, 0.7, 0), (-0.7, -0.7, 0)):
            m.horn(a, [cx + dx * 2.2, cy + dy * 2.2, cz + dz * 2.2], [dx, dy, dz + 0.01], 2.0, 1.0, 'c_metal2', parts=1)
        # bouclier de fer cloute (main gauche)
        g, x1 = 'arme_g', ax + 2.4
        m.cube(g, [x1, 2.0, -5.0], [0.9, 12.0, 10.0], 'c_metal')
        m.cube(g, [x1 + 0.6, 2.4, -4.6], [0.6, 11.2, 9.2], 'f_wood')
        m.horn(g, [x1 + 0.9, 8.0, 0.0], [1, 0, 0], 3.2, 2.0, 'c_metal2', parts=2)
    else:
        # masse de guerre geante, a deux mains, posee sur l'epaule
        a, x0 = 'arme', -(ax + 0.4)
        massue(m, a, x0, -2.0, 30.0, 4.0)


def kit_seigneur(m, d, conf):
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    pagne(m, k, 'f_fur_dark', long_=6.0)
    cranes_ceinture(m, k, 4)
    bandes_jambes(m, k, 'f_fur_dark')
    brassards(m, ax, 'c_metal', pointes=True)
    epauliere(m, 1, ax, 1.3, pointes=3)
    epauliere(m, -1, ax, 1.3, pointes=3)
    # manteau d'ours noir : tete de l'ours sur l'epaule droite, la peau jusqu'au sol
    m.cube(t, [-5.4 * k, 2.0, 5.0], [10.8 * k, 22.0, 0.9], 'f_fur_dark', pivot=[0, 24, 5.0], rotation=[6, 0, 0])
    m.cube(t, [-6.0 * k, 21.4, -3.6], [12.0 * k, 3.0, 9.0], 'f_fur_dark')
    ox = -5.0 * k
    m.cube(t, [ox - 1.0, 23.4, -2.8], [5.0, 4.0, 5.0], 'f_fur_dark')
    m.cube(t, [ox, 23.6, -5.6], [3.0, 2.6, 2.8], 'f_fur_dark')
    m.cube(t, [ox + 0.6, 23.2, -6.0], [1.8, 0.8, 0.6], 'p_tusk')
    # chaines et cranes sur le torse
    chaine(m, t, [-5.0 * k, 22.0, -4.2], [5.0 * k, 22.0, -4.2], 8)
    for x in (-2.4, 0.0, 2.4):
        m.cube(t, [x * k - 1.0, 18.4 - abs(x) * 0.3, -5.0], [2.0, 2.0, 1.8], 'f_bone')
    # couronne : crane de verrat sur la tete, cornes et pointes de fer
    m.cube(h, [-3.4, 25.0, -10.2], [6.8, 1.2, 6.6], 'c_trim')
    m.cube(h, [-2.6, 26.0, -10.6], [5.2, 2.6, 4.4], 'f_bone')
    m.cube(h, [-1.8, 26.4, -12.8], [3.6, 1.8, 2.4], 'f_bone')
    for s in (1, -1):
        m.horn(h, P(s, 1.6, 26.6, -12.0), [s * 0.4, 1, -0.6], 3.0, 0.8, 'p_tusk', bend=(0, 0, 0.3), parts=2)
        m.horn(h, P(s, 3.0, 26.0, -7.4), [s * 1, 0.8, 0.3], 9.0, 2.0, 'f_bone', bend=(s * -0.2, 0.2, -0.3), parts=6)
    for i, a in enumerate((-60, -30, 0, 30, 60)):
        m.horn(h, [-math.sin(math.radians(a)) * 3.0, 26.0, -7.0 + abs(a) * 0.03], [-math.sin(math.radians(a)) * 0.5, 1, 0.3], 2.8 if i % 2 else 3.6, 1.0, 'c_metal2', parts=2)
    if conf == '':
        # tranchoir geant (main droite) ; la main gauche tient une chaine de trophees
        tranchoir(m, 'arme', -(ax + 0.4), 3.0, 18.0, 9.0)
        g, x1 = 'arme_g', ax + 0.4
        chaine(m, g, [x1, 6.0, 0.0], [x1, -0.8, -1.0], 4, ep=0.6)
        m.cube(g, [x1 - 1.2, -2.8, -2.4], [2.4, 2.4, 2.6], 'f_bone')
    else:
        # grande hache double a deux mains
        a, x0 = 'arme', -(ax + 0.4)
        m.segment(a, [x0, -2.0, 0.0], [0, 1, 0], 32, 1.3, 1.3, 'f_wood')
        yt = 26.0
        m.cube(a, [x0 - 0.9, yt - 1.6, -1.4], [1.8, 4.6, 2.8], 'c_metal2')
        for dz in (-1, 1):
            for i, (zz, hh) in enumerate(((2.0, 4.0), (4.0, 6.4), (6.0, 8.8), (7.6, 10.0))):
                z0 = dz * zz - (2.0 if dz < 0 else 0)
                m.cube(a, [x0 - 0.5 + i * 0.04, yt + 0.6 - hh / 2, z0], [1.0 - i * 0.08, hh, 2.0], 'c_metal')
            m.cube(a, [x0 - 0.25, yt + 0.6 - 5.4, dz * 9.6 - (0.6 if dz < 0 else 0)], [0.5, 10.8, 0.6], 'c_trim')
        m.horn(a, [x0, 30.0, 0.0], [0, 1, 0], 3.6, 1.4, 'c_metal2', parts=2)


KITS = {'brute': kit_brute, 'traqueur': kit_traqueur, 'sorcier': kit_sorcier, 'tambour': kit_tambour,
        'massacreur': kit_massacreur, 'seigneur': kit_seigneur}

VIVES = ('f_eye', 'p_eye', 'f_nose', 'c_gem', 'p_ember', 'p_bristle', 'c_feather', 'f_ear_in', 'p_frost', 'f_tip')


# prise en main (voir porcin.PRISES) : (droite, gauche) pour la config 1, puis la config 2
PRISES = {
    'brute': ((80, 0), (80, 80)), 'traqueur': ((0, 0), (70, 70)), 'sorcier': ((0, 0), (0, 0)),
    'tambour': ((80, 0), (50, 50)), 'massacreur': ((60, 0), (70, 0)), 'seigneur': ((80, 0), (70, 0)),
}


def build(rang, conf=''):
    ech, k, voute, ventre, defenses, _ = RANGS[rang]
    m = Model('hure_' + rang + conf)
    d = corps(m, k, voute, ventre, defenses)
    KITS[rang](m, d, conf)
    tenir(m, PRISES[rang][0 if conf == '' else 1])
    agrandir(m, ech)
    return chanfrein(m, sauf=VIVES)
