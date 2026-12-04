"""Les deux cours felines rivales : la Cour d'Onyx (felins noirs) et la Cour d'Albatre (felins blancs).

Un meme squelette (memes noms d'os que les fennecs et les rats, pour partager les animations),
mais des silhouettes opposees :
- Onyx : massifs, voutes vers l'avant, epaules enormes, armures noircies a pointes, capes en lambeaux,
  fourrures de betes, couronne d'epines de fer. Rouge sang et bronze. Yeux de braise.
- Albatre : grands, minces, droits comme des cierges, long cou, tabards et robes qui tombent aux chevilles,
  casques hauts et pointus, aureoles d'argent. Blanc, bleu nuit et or pale. Yeux de givre.

Unites : pixels (16 = un bloc), modele dessine a l'echelle « fennec » puis agrandi (ECHELLE).
Sol a y = 0, avant vers -Z, cote +1 = os '_l'.
"""
import math
import chemins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, fuseau
import matieres_felins as MF

# ------------------------------------------------------------------ especes
#   larg : largeur du corps ; voute : buste penche (degres) ; cou : allonge du cou ; tete : taille de la tete
#   museau : longueur ; oreille : (largeur, hauteur, pinceau) ; queue : (longueur, epaisseur, touffe) ; motif
ESPECES = {
    'lion': dict(tete=1.12, museau=1.15, oreille=(2.8, 2.4, 0), queue=(1.0, 0.8, 'touffe'), motif=None, joues=0.6),
    'lionne': dict(tete=1.0, museau=1.1, oreille=(2.8, 2.6, 0), queue=(1.0, 0.75, 'touffe'), motif=None, joues=0.3),
    'tigresse': dict(tete=1.0, museau=0.95, oreille=(2.6, 2.6, 0), queue=(1.1, 0.9, None), motif='rayures', joues=1.0),
    'tigre': dict(tete=1.1, museau=1.05, oreille=(2.8, 2.6, 0), queue=(1.05, 1.0, None), motif='rayures', joues=1.3),
    'panthere': dict(tete=0.92, museau=0.9, oreille=(2.4, 2.2, 0), queue=(1.2, 0.95, None), motif='rosettes', joues=0.3),
    'once': dict(tete=0.9, museau=0.85, oreille=(2.2, 2.0, 0), queue=(1.25, 1.6, None), motif='rosettes', joues=0.8),
    'lynx': dict(tete=0.98, museau=0.85, oreille=(2.6, 3.8, 1), queue=(0.3, 1.1, 'bout'), motif='lynx', joues=1.6),
    'guepard': dict(tete=0.86, museau=0.9, oreille=(2.2, 2.0, 0), queue=(1.15, 0.7, 'anneaux'), motif='taches', joues=0.2),
}

# un modele par rang et par cour
#   cour, espece, echelle, largeur, voute (deg), criniere (0..1.6), nom affiche
RANGS = {
    # ---- Cour d'Onyx
    'onyx_garde': ('onyx', 'tigre', 1.42, 1.32, -22, 0, 'Garde de Suie (tigre noir)'),
    'onyx_rodeuse': ('onyx', 'panthere', 1.30, 0.98, -26, 0, 'Rodeuse d\'Onyx (panthere noire)'),
    'onyx_augure': ('onyx', 'lynx', 1.26, 1.05, -30, 0, 'Augure des Cendres (lynx noir)'),
    'onyx_chevalier': ('onyx', 'tigresse', 1.42, 1.12, -12, 0, 'Lame du Serment (tigresse noire, reine de guerre)'),
    'onyx_roi': ('onyx', 'lion', 1.62, 1.42, -20, 1.6, 'Le Roi-Sombre (vieux lion noir)'),
    # ---- Cour d'Albatre
    'albatre_hallebardier': ('albatre', 'tigre', 1.44, 0.98, -4, 0, 'Hallebardier d\'Albatre (tigre blanc)'),
    'albatre_archere': ('albatre', 'guepard', 1.40, 0.86, -6, 0, 'Archere de l\'Aube (guepard blanc)'),
    'albatre_oracle': ('albatre', 'once', 1.36, 0.92, -2, 0, 'Oracle de Givre (panthere des neiges)'),
    'albatre_paladin': ('albatre', 'lion', 1.48, 1.06, -4, 0.8, 'Paladin d\'Albatre (lion blanc)'),
    'albatre_reine': ('albatre', 'lionne', 1.58, 0.92, 0, 0, 'La Reine-Pale (lionne blanche)'),
}
CLASSES = list(RANGS)


def cote(s):
    return 'l' if s > 0 else 'r'


def plan(m, bone, x, y, z, sx, sy, mat, face='north', **kw):
    if face in ('north', 'south'):
        return m.cube(bone, [x, y, z], [sx, sy, 0], mat, faces=[face], **kw)
    return m.cube(bone, [x, y, z], [0, sy, sx], mat, faces=[face], **kw)


# ====================================================================== corps
def corps(m, esp, k, voute, criniere):
    E = ESPECES[esp]
    T = E['tete']
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 11, 1])
    b = 'bassin'
    m.cube(b, [-3.0 * k, 9.0, -1.7], [6.0 * k, 4.4, 4.9], 'f_fur')
    m.cube(b, [-2.5 * k, 8.3, -1.2], [5.0 * k, 1.4, 4.0], 'f_fur_light')

    # ------------------------------------------------------------------ jambes de felin (digitigrades, cuisses puissantes)
    hx = 2.2 * k
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, hx, 10.4, 0.6), [-22, 0, s * -3])
        m.bone(t, c, P(s, hx + 0.2, 5.8, 0.4), [48, 0, 0])
        m.bone(p, t, P(s, hx + 0.2, 1.8, 0.6), [-26, 0, s * 3])
        m.mirror_group('jambe')
        w1 = 3.8 * k
        box(m, c, s, hx - w1 / 2 + 0.1, 7.2, -2.1, w1, 4.0, 4.8, 'f_fur')
        box(m, c, s, hx - w1 * 0.36, 5.2, -1.5, w1 * 0.76, 2.6, 3.6, 'f_fur')
        box(m, t, s, hx - 1.05, 3.4, -0.8, 2.3, 2.8, 2.4, 'f_fur')
        box(m, t, s, hx - 0.85, 1.4, -0.6, 1.9, 2.4, 2.0, 'f_fur')
        # grosse patte ronde, quatre coussinets
        box(m, p, s, hx - 1.3, 0, -3.0, 2.8, 1.4, 3.8, 'f_fur_dark')
        box(m, p, s, hx - 1.1, 0, -3.9, 2.4, 1.1, 1.0, 'f_fur_dark')
        m.mirror_group(None)

    # ------------------------------------------------------------------ torse
    m.bone('torse', b, [0, 12.6, 0.8], [voute, 0, 0])
    t = 'torse'
    m.cube(t, [-2.9 * k, 12.0, -1.8], [5.8 * k, 3.6, 4.4], 'f_fur')
    m.cube(t, [-3.6 * k, 15.0, -2.4], [7.2 * k, 4.8, 5.4], 'f_fur')
    m.cube(t, [-2.6 * k, 15.0, -2.8], [5.2 * k, 4.0, 0.8], 'f_fur_light')
    m.cube(t, [-3.3 * k, 19.0, -2.0], [6.6 * k, 1.8, 4.4], 'f_fur')
    if k > 1.15:
        # trapezes et bosse de garrot (grands fauves de guerre)
        m.cube(t, [-2.4 * k, 19.8, -0.6], [4.8 * k, 1.6, 3.2], 'f_fur_dark')

    # ------------------------------------------------------------------ cou et tete
    cou_r = 16 - voute * 0.6
    m.bone('cou', t, [0, 20.2, -0.2], [cou_r, 0, 0])
    m.cube('cou', [-1.9 * max(1, k * 0.9), 19.6, -2.2], [3.8 * max(1, k * 0.9), 3.2, 3.8], 'f_fur')
    m.bone('tete', 'cou', [0, 22.2, -1.4], [6 - cou_r * 0.5, 0, 0])
    h = 'tete'
    tw = 5.6 * T
    m.cube(h, [-tw / 2, 20.6, -5.4], [tw, 4.4, 5.0], 'f_fur')
    m.cube(h, [-tw / 2 + 0.6, 24.6, -4.8], [tw - 1.2, 0.8, 3.8], 'f_fur_dark')
    # front bombe, arcades sourcilieres
    m.cube(h, [-tw / 2 + 0.4, 23.2, -5.8], [tw - 0.8, 1.2, 0.6], 'f_fur')
    # museau court et large de felin
    mz = E['museau']
    m.cube(h, [-1.7 * T, 20.5, -5.6 - 2.0 * mz], [3.4 * T, 2.1, 2.2 * mz], 'f_fur_light')
    m.cube(h, [-1.0 * T, 22.0, -5.6 - 1.8 * mz], [2.0 * T, 1.1, 2.0 * mz], 'f_fur')
    m.cube(h, [-0.65, 22.2, -5.9 - 1.9 * mz], [1.3, 0.8, 0.5], 'f_nose')
    # joues / favoris
    jo = E['joues']
    for s in (1, -1):
        m.mirror_group('joue')
        lame(m, h, P(s, tw / 2 - 0.2, 21.0, -3.6), 1.8 + jo, 2.2 + jo * 0.8, 1.0, 'f_fur_light', rot=(10, 0, s * -70))
        if jo > 1.0:
            lame(m, h, P(s, tw / 2 - 0.4, 20.4, -2.6), 1.6 + jo * 0.6, 2.2 + jo, 0.8, 'f_fur_light', rot=(30, 0, s * -110))
        m.mirror_group(None)
    # yeux tournes vers l'avant, larmier (tres marque chez le guepard)
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 0.6 * T, 22.6, -5.55, 1.5, 0.9, 0.3, 'f_eye', pivot=P(s, 1.3 * T, 23.0, -5.5), rotation=[0, s * -10, s * 10])
        box(m, h, s, 0.5 * T, 23.5, -5.85, 1.9, 0.5, 0.5, 'f_fur_dark')
        larme = 0.55 if esp == 'guepard' else 0.3
        m.segment(h, P(s, 0.9 * T, 22.6, -5.62), [s * 0.12, -0.6, -0.55], 2.6 * mz, larme, 0.25, 'f_mark')
        m.mirror_group('moustache')
        for kk in range(2):
            m.segment(h, P(s, 1.0, 21.2 - kk * 0.4, -6.4 - mz + kk * 0.3), [s * 1, -0.08 - kk * 0.14, 0.35], 3.6, 0.18, 0.18, 'c_whisker')
        m.mirror_group(None)
    m.bone('machoire', h, [0, 20.6, -5.0])
    m.cube('machoire', [-1.3 * T, 19.7, -5.4 - 1.6 * mz], [2.6 * T, 1.0, 1.9 * mz], 'f_fur_light')

    # ------------------------------------------------------------------ oreilles
    ow, oh, pinceau = E['oreille']
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        px, py, pz = P(s, tw / 2 - 1.0, 24.8, -3.4)
        m.bone(o, h, [px, py, pz], [-8, s * -12, s * -18])
        m.mirror_group('oreille')
        m.cube(o, [px - ow / 2, py - 0.4, pz - 0.35], [ow, oh, 0.7], 'c_ear')
        if pinceau:
            # pinceau noir du lynx
            m.segment(o, [px, py + oh - 0.6, pz], [s * 0.1, 1, 0.1], 2.4, 0.5, 0.4, 'f_tip')
        m.mirror_group(None)

    # ------------------------------------------------------------------ criniere
    if criniere > 0:
        cr = criniere
        # un gros volume arrondi derriere et autour de la tete, un cadre epais autour du visage,
        # puis des touffes larges sur le pourtour (pas de « herisson »)
        R = 2.7 + 0.9 * cr
        cy, cz = 22.4, -1.2
        for i, (ry, rz) in enumerate(((1.0, 1.0), (0.78, 1.15), (1.12, 0.72))):
            m.cube(h, [-R * ry, cy - R * 0.85 * ry, cz - 1.6 * rz], [2 * R * ry, 1.85 * R * ry, (3.6 + 1.6 * cr) * rz], 'c_mane')
        # cadre du visage : haut, cotes, sous le menton
        m.cube(h, [-tw / 2 - 0.9, 24.4, -5.0], [tw + 1.8, 1.6 + 0.6 * cr, 2.0], 'c_mane')
        for s in (1, -1):
            box(m, h, s, tw / 2 - 0.2, 19.6 - cr * 0.6, -4.6, 1.0 + 0.4 * cr, 6.0 + cr * 0.6, 2.2, 'c_mane')
        m.cube(h, [-tw / 2 + 0.2, 18.4 - cr * 0.8, -5.2], [tw - 0.4, 1.8 + cr * 0.4, 2.6], 'c_mane')
        n = 9
        for i in range(n):
            a = -150 + i * 300 / (n - 1)
            fx = -math.sin(math.radians(a)) * (R - 0.8)
            fy = cy + math.cos(math.radians(a)) * (R - 0.8) * 0.92
            lame(m, h, [fx, fy, cz + 0.4], 3.4 + cr, 2.2 + 1.2 * cr, 0.8, 'c_mane_tuft', rot=(-8, 0, a))
        # bavette de criniere sur la poitrine
        m.cube('cou', [-1.8 - cr * 0.6, 17.0 - cr * 1.4, -3.0], [3.6 + 1.2 * cr, 4.4 + cr * 1.4, 2.2], 'c_mane')

    # ------------------------------------------------------------------ bras
    ax = 3.5 * k + 0.2
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, ax, 19.0, 0.2), [14, 0, s * -8])
        m.bone(f, a, P(s, ax + 0.6, 14.6, 0.2), [34, 0, s * 4])
        m.bone(mn, f, P(s, ax + 0.6, 10.6, 0.2), [0, 0, 0])
        m.mirror_group('bras')
        aw = 2.4 * min(1.4, k)
        box(m, a, s, ax - 0.8, 15.4, -1.1, aw, 4.0, 2.7, 'f_fur')
        box(m, a, s, ax - 0.5, 14.0, -0.9, aw * 0.84, 1.8, 2.3, 'f_fur')
        box(m, f, s, ax - 0.45, 12.2, -0.8, aw * 0.8, 2.8, 2.1, 'f_fur')
        box(m, f, s, ax - 0.3, 10.6, -0.7, aw * 0.7, 2.0, 1.8, 'f_fur')
        box(m, mn, s, ax - 0.5, 8.7, -1.0, 2.3, 2.0, 2.4, 'f_fur_dark')
        m.mirror_group(None)
    m.bone('arme', 'main_r', [-(ax + 0.6), 9.8, 0.2])
    m.bone('arme_g', 'main_l', [ax + 0.6, 9.8, 0.2])

    # ------------------------------------------------------------------ queue
    ql, qe, qbout = E['queue']
    m.bone('queue1', b, [0, 10.4, 3.0], [34, 0, 0])
    m.bone('queue2', 'queue1', [0, 10.4, 3.0 + 6.4 * ql], [-14, 0, 0])
    m.bone('queue3', 'queue2', [0, 10.4, 3.0 + 12.4 * ql], [-18, 0, 0])
    r1 = 1.6 * qe
    fuseau(m, 'queue1', [0, 10.4, 2.6], [0, 10.4, 3.2 + 6.4 * ql], r1 * 1.15, r1, 'f_fur', n=2, ep=1.0)
    if ql >= 0.5:
        fuseau(m, 'queue2', [0, 10.4, 2.8 + 6.4 * ql], [0, 10.4, 3.2 + 12.4 * ql], r1, r1 * 0.92, 'f_fur', n=2, ep=1.0)
        fuseau(m, 'queue3', [0, 10.4, 2.8 + 12.4 * ql], [0, 10.4, 3.0 + 18.0 * ql], r1 * 0.92, r1 * 0.8, 'f_fur', n=2, ep=1.0)
        z3 = 3.0 + 18.0 * ql
        if qbout == 'touffe':
            fuseau(m, 'queue3', [0, 10.4, z3 - 0.6], [0, 10.4, z3 + 2.4], 2.2, 1.0, 'f_tip', n=2, ep=1.0, gonfle=0.6)
        elif qbout == 'anneaux':
            for zz in (z3 - 4.6, z3 - 2.6, z3 - 0.6):
                fuseau(m, 'queue3', [0, 10.4, zz], [0, 10.4, zz + 1.0], r1 * 1.0, r1 * 1.0, 'f_tip', n=1, ep=1.0)
            fuseau(m, 'queue3', [0, 10.4, z3 - 0.2], [0, 10.4, z3 + 1.2], r1 * 0.9, 0.6, 'f_fur_light', n=1, ep=1.0)
        else:
            fuseau(m, 'queue3', [0, 10.4, z3 - 0.4], [0, 10.4, z3 + 1.4], r1 * 0.8, 0.8, 'f_tip' if MF.ETAT['cour'] == 'onyx' else 'f_fur', n=1, ep=1.0)
    else:
        z1 = 3.2 + 6.4 * ql
        fuseau(m, 'queue1', [0, 10.4, z1 - 0.4], [0, 10.4, z1 + 1.4], r1, 0.8, 'f_tip', n=1, ep=1.0)
    return dict(k=k, tw=tw, ax=ax, T=T, mz=mz)


# ====================================================================== pieces d'armure et de vetement
def epauliere(m, s, ax, taille, mat='c_metal', pointes=0, couches=2):
    a = 'bras_' + cote(s)
    for i in range(couches):
        box(m, a, s, ax - 1.3 - i * 0.2, 17.0 - i * 1.4 - taille * 0.3, -1.8 - i * 0.2, 3.2 * taille + 0.4 * i, 2.4, 3.8 * taille + 0.4 * i, mat,
            pivot=P(s, ax, 18.0, 0), rotation=[0, 0, s * -(16 + i * 8)])
    for j in range(pointes):
        z = -1.0 + j * 1.6
        m.horn(a, P(s, ax + 0.9 * taille, 19.0, z), [s * 0.6, 1, 0.15 * (j - 1)], 2.8 * taille, 1.0, 'c_metal2', parts=2)


def jupe(m, haut, bas, larg, mat, devant=True, derriere=True, cotes=True, ep=0.4, z0=-2.0, z1=3.4):
    """Pans de tissu qui pendent du bassin (tabard, robe, faldes)."""
    b = 'bassin'
    H = haut - bas
    if devant:
        m.cube(b, [-larg / 2, bas, z0 - ep], [larg, H, ep], mat)
    if derriere:
        m.cube(b, [-larg / 2 - 0.2, bas, z1], [larg + 0.4, H, ep], mat)
    if cotes:
        for s in (1, -1):
            box(m, b, s, larg / 2, bas + 0.6, z0, ep, H - 0.6, z1 - z0, mat)


def robe(m, haut, larg, z0=-2.4, z1=3.6, mat='c_robe'):
    """Robe longue evasee : un etage droit puis un etage plus large en bas."""
    jupe(m, haut, 7.0, larg, 'c_cloth', z0=z0, z1=z1)
    jupe(m, 7.4, 3.4, larg + 0.9, 'c_cloth', z0=z0 - 0.45, z1=z1 + 0.45)
    jupe(m, 3.8, 0.0, larg + 1.8, mat, z0=z0 - 0.9, z1=z1 + 0.9)


def cape(m, larg, long_, mat='c_cape', col=True, z=3.2):
    """Cape accrochee aux epaules : un grand pan qui tombe derriere, un col."""
    t = 'torse'
    m.cube(t, [-larg / 2, 20.4 - long_, z], [larg, long_, 0.5], mat, pivot=[0, 20.4, z], rotation=[8, 0, 0])
    if col:
        m.cube(t, [-larg / 2 + 0.4, 19.4, -2.2], [larg - 0.8, 1.6, 5.4], mat)


# ====================================================================== Cour d'Onyx
def kit_onyx_garde(m, d):
    """Garde de Suie : tigre noir colossal, armure de plaques noircies, epaulieres a pointes, couperet de guerre."""
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    m.cube(t, [-3.8 * k, 14.6, -2.7], [7.6 * k, 5.4, 0.6], 'c_metal')             # plastron
    m.cube(t, [-3.0 * k, 12.2, -2.2], [6.0 * k, 2.6, 0.5], 'c_metal2')            # pansiere
    m.cube(t, [-3.8 * k, 14.6, 2.9], [7.6 * k, 5.4, 0.5], 'c_metal')              # dossiere
    m.cube(t, [-2.2 * k, 19.6, -2.6], [4.4 * k, 1.6, 5.6], 'c_metal2')            # gorgerin
    m.cube(t, [-3.4 * k, 12.0, -2.4], [6.8 * k, 0.8, 5.6], 'f_leather')
    for s in (1, -1):
        epauliere(m, s, ax, 1.25, pointes=3, couches=3)
        box(m, 'avbras_' + cote(s), s, ax - 0.6, 10.6, -1.0, 2.6, 3.0, 2.5, 'c_metal')   # canons d'avant-bras
        box(m, 'tibia_' + cote(s), s, 2.2 * k - 1.25, 1.6, -1.0, 2.7, 4.0, 2.6, 'c_metal')  # greves
        box(m, 'cuisse_' + cote(s), s, 2.2 * k - 2.0, 7.0, -2.5, 4.2 * k, 2.2, 0.5, 'c_metal2')
    jupe(m, 12.0, 6.0, 6.4 * k, 'c_chain')
    jupe(m, 12.2, 5.0, 3.6, 'c_tabard', derriere=False, cotes=False, z0=-2.6)
    # demi-heaume ouvert : calotte, nasal, couvre-joues ; les oreilles sortent par deux fentes
    tw = d['tw']
    m.cube(h, [-tw / 2 - 0.3, 23.4, -5.6], [tw + 0.6, 1.8, 5.6], 'c_metal')
    m.cube(h, [-0.4, 21.6, -6.2], [0.8, 3.0, 0.5], 'c_metal2')
    for s in (1, -1):
        box(m, h, s, tw / 2 - 0.3, 20.8, -5.0, 0.6, 3.0, 3.8, 'c_metal2')
    m.cube(h, [-0.5, 25.2, -5.4], [1.0, 1.4, 5.0], 'c_trim')                       # crete
    cape(m, 7.0 * k, 11.0, 'c_cape', col=False, z=3.5)
    # couperet de guerre a deux mains
    a = 'arme'
    x0 = -(ax + 0.6)
    m.segment(a, [x0, 6.0, 0.2], [0, 1, -0.05], 20, 0.8, 0.8, 'f_wood')
    m.cube(a, [x0 - 0.5, 9.0, -0.3], [1.0, 2.6, 1.0], 'f_leather')
    m.cube(a, [x0 - 0.3, 20.0, -5.6], [0.6, 6.4, 6.0], 'c_metal')
    m.cube(a, [x0 - 0.35, 19.4, -6.2], [0.7, 1.4, 6.6], 'c_metal2')
    m.horn(a, [x0, 26.0, 0.2], [0, 1, 0.1], 2.2, 0.9, 'c_metal2', parts=2)


def kit_onyx_rodeuse(m, d):
    """Rodeuse d'Onyx : panthere noire, chaperon de cuir, mantelet dechire, arbalete lourde, dagues."""
    k, ax, tw = d['k'], d['ax'], d['tw']
    t, b, h = 'torse', 'bassin', 'tete'
    m.cube(t, [-3.7 * k, 13.0, -2.6], [7.4 * k, 6.6, 0.5], 'f_leather')
    m.cube(t, [-3.7 * k, 13.0, 2.9], [7.4 * k, 6.6, 0.5], 'f_leather')
    m.segment(t, [3.4 * k, 19.6, -2.8], [-0.7, -1, 0], 8.0, 0.8, 0.4, 'f_strap')
    for kk in range(3):
        m.cube(t, [-1.2 + kk * 1.0, 15.0 - kk * 1.1, -3.1], [0.6, 1.8, 0.4], 'c_metal')   # couteaux de lancer
    jupe(m, 12.2, 7.0, 6.2 * k, 'c_cape', cotes=False)
    # chaperon a longue pointe qui retombe dans le dos, ouverture pour les oreilles
    m.cube(h, [-tw / 2 - 0.4, 23.0, -5.2], [tw + 0.8, 2.2, 5.2], 'c_cloth2')
    for s in (1, -1):
        box(m, h, s, tw / 2 - 0.1, 20.6, -4.6, 0.5, 3.0, 4.4, 'c_cloth2')
    m.segment(h, [0, 24.4, -0.4], [0, -0.5, 1], 5.0, 2.4, 1.2, 'c_cloth2')
    m.segment(h, [0, 22.2, 4.0], [0, -1, 0.3], 4.0, 1.2, 0.8, 'c_cloth2')
    # mantelet court en lambeaux sur les epaules
    m.cube(t, [-4.2 * k, 16.4, -2.8], [8.4 * k, 3.6, 6.4], 'c_cape', pivot=[0, 19, 0], rotation=[0, 0, 0])
    for s in (1, -1):
        box(m, 'avbras_' + cote(s), s, ax - 0.5, 10.8, -0.9, 2.3, 2.6, 2.2, 'f_wrap')
        box(m, 'tibia_' + cote(s), s, 2.2 * k - 1.2, 1.4, -0.9, 2.5, 2.6, 2.3, 'f_wrap')
        box(m, 'cuisse_' + cote(s), s, 2.2 * k - 1.9, 6.6, -2.4, 0.6, 2.6, 1.6, 'c_metal')  # dague a la cuisse
    # arbalete lourde (main droite)
    a = 'arme'
    x0 = -(ax + 0.6)
    m.cube(a, [x0 - 0.6, 9.0, -9.0], [1.2, 1.2, 11.0], 'f_wood')
    m.cube(a, [x0 - 6.0, 9.4, -8.4], [12.0, 0.7, 0.9], 'c_metal2', pivot=[x0, 9.8, -8.0], rotation=[0, 0, 0])
    m.cube(a, [x0 - 5.5, 9.5, -7.6], [11.0, 0.2, 0.2], 'f_rope')
    m.cube(a, [x0 - 0.3, 10.2, -9.4], [0.6, 0.5, 6.0], 'c_metal')
    m.cube(a, [x0 - 0.5, 7.4, 0.0], [1.0, 2.0, 1.4], 'f_wood')
    # carquois de carreaux sur la hanche
    m.cube(b, [-4.0 * k, 7.4, -0.6], [1.6, 4.6, 1.8], 'f_leather')
    for kk in range(3):
        m.segment(b, [-3.6 * k + kk * 0.4, 11.8, -0.3 + kk * 0.5], [0, 1, 0], 1.6, 0.3, 0.3, 'c_feather')


def kit_onyx_augure(m, d):
    """Augure des Cendres : lynx noir, manteau de plumes de corbeau, masque de bronze, baton d'os et encensoir de braises."""
    k, ax, tw = d['k'], d['ax'], d['tw']
    t, b, h = 'torse', 'bassin', 'tete'
    robe(m, 12.6, 6.6 * k, z0=-2.2, z1=3.6)
    m.cube(t, [-3.8 * k, 12.4, -2.6], [7.6 * k, 7.4, 0.5], 'c_cloth2')
    m.cube(t, [-3.8 * k, 12.4, 2.9], [7.6 * k, 7.4, 0.5], 'c_cloth2')
    # manteau de plumes : rangees de plumes qui se chevauchent sur les epaules et le dos
    for rang in range(3):
        y = 20.2 - rang * 2.2
        n = 7
        for i in range(n):
            x = (-1 + 2 * i / (n - 1)) * (4.0 + rang * 0.4) * k
            lame(m, t, [x, y, 3.4 + rang * 0.2], 1.8, 3.6, 0.4, 'c_feather', rot=(168, 0, -x * 4))
    for s in (1, -1):
        for i in range(3):
            lame(m, 'bras_' + cote(s), P(s, ax + 0.6, 19.0 - i * 1.2, -1.2 + i * 1.2), 1.8, 3.4, 0.4, 'c_feather', rot=(180, 0, s * -20))
    # chapelet de cranes d'oiseaux
    for i in range(5):
        x = -2.4 + i * 1.2
        m.cube(t, [x - 0.4, 17.2 - abs(x) * -0.4 - 1.2, -3.1], [0.8, 0.8, 0.6], 'f_bone')
    # demi-masque de bronze sur les yeux (fentes lumineuses)
    m.cube(h, [-tw / 2 + 0.1, 22.2, -5.9], [tw - 0.2, 1.8, 0.5], 'c_trim')
    for s in (1, -1):
        box(m, h, s, 0.8, 22.8, -6.0, 1.2, 0.4, 0.2, 'c_gem')
    m.horn(h, [0, 23.8, -6.0], [0, 1, 0.2], 3.4, 0.8, 'c_trim', parts=2)
    # baton d'os torsade et encensoir de braises suspendu (main gauche)
    g = 'arme_g'
    x0 = ax + 0.6
    m.segment(g, [x0, 0.6, 0.2], [0, 1, -0.04], 24, 0.8, 0.8, 'f_bone')
    m.horn(g, [x0, 24.4, -0.6], [0.3, 0.5, -1], 4.0, 0.8, 'f_bone', bend=(0, -0.4, 0.3), parts=3)
    m.segment(g, [x0 + 0.6, 24.4, -3.2], [0, -1, 0], 4.0, 0.15, 0.15, 'c_chain')
    m.cube(g, [x0 - 0.4, 19.0, -4.0], [2.0, 1.8, 1.8], 'c_trim')
    m.cube(g, [x0 - 0.1, 19.4, -3.7], [1.4, 1.0, 1.2], 'c_gem')


def kit_onyx_chevalier(m, d):
    """Lame du Serment : tigresse noire, reine de guerre. Couronne de lames, panache rouge, une seule grande epauliere,
    demi-cape, cuirasse a lamelles de bronze, anneaux de bronze a la queue, sabre de guerre qu'elle degaine pour se battre."""
    k, ax, tw = d['k'], d['ax'], d['tw']
    t, b, h = 'torse', 'bassin', 'tete'
    # cuirasse a lamelles : bandes de metal noirci separees par des filets de bronze
    for i in range(4):
        y = 12.2 + i * 1.9
        m.cube(t, [-3.6 * k + i * 0.05, y, -2.65], [7.2 * k - i * 0.1, 1.6, 0.6], 'c_metal')
        m.cube(t, [-3.6 * k, y + 1.55, -2.75], [7.2 * k, 0.35, 0.5], 'c_trim')
    m.cube(t, [-3.6 * k, 14.4, 2.9], [7.2 * k, 5.6, 0.5], 'c_metal')
    m.cube(t, [-2.4 * k, 19.4, -2.5], [4.8 * k, 1.8, 5.2], 'c_trim')                     # haut gorgerin de bronze
    # une seule epauliere enorme a gauche (cote bouclier), le bras droit libre pour le sabre
    epauliere(m, 1, ax, 1.35, pointes=3, couches=3)
    box(m, 'bras_r', -1, ax - 0.7, 15.2, -1.2, 2.6, 2.4, 2.9, 'c_cloth')                  # bras droit : brassard de tissu
    for s in (1, -1):
        box(m, 'avbras_' + cote(s), s, ax - 0.6, 10.4, -1.0, 2.6, 3.2, 2.5, 'c_metal')
        box(m, 'tibia_' + cote(s), s, 2.2 * k - 1.25, 1.4, -1.0, 2.7, 4.4, 2.6, 'c_metal')
        box(m, 'cuisse_' + cote(s), s, 2.2 * k - 1.9, 6.6, -2.4, 0.5, 3.6, 4.6, 'c_metal2')   # tassettes de cote
    # jupe fendue : deux longs pans rouges devant et derriere
    m.cube(b, [-1.7, 2.6, -2.5], [3.4, 9.6, 0.4], 'c_tabard')
    m.cube(b, [-2.0, 2.0, 3.4], [4.0, 10.2, 0.4], 'c_tabard')
    m.cube(b, [-3.2 * k, 11.6, -2.2], [6.4 * k, 1.0, 5.8], 'c_trim')                     # ceinture de bronze
    # demi-cape rouge sur l'epaule gauche
    m.cube(t, [0.4, 4.0, 3.4], [3.6 * k, 16.4, 0.5], 'c_cape', pivot=[2.0, 20.4, 3.4], rotation=[8, 0, -6])
    # couronne de guerre : cercle de bronze, lames qui se recourbent vers l'avant, gemme de braise
    m.cube(h, [-tw / 2 - 0.2, 23.6, -5.6], [tw + 0.4, 1.0, 5.2], 'c_trim')
    m.cube(h, [-0.5, 23.7, -6.0], [1.0, 0.9, 0.5], 'c_gem')
    for x, L, a in ((-2.2, 3.0, -18), (-1.1, 4.2, -8), (0.0, 5.0, 0), (1.1, 4.2, 8), (2.2, 3.0, 18)):
        m.horn(h, [x * tw / 5.6, 24.4, -5.4], [math.sin(math.radians(a)), 1, -0.35], L, 1.1, 'c_trim', bend=(0, 0, -0.25), parts=3)
    # panache de crins rouges qui jaillit de l'arriere du cercle et retombe dans le dos
    m.segment(h, [0, 25.0, -1.4], [0, 0.6, 1], 3.0, 1.4, 1.0, 'c_trim')
    m.horn(h, [0, 26.6, 0.8], [0, 0.2, 1], 9.0, 1.6, 'c_mane_tuft', bend=(0, -0.35, 0), parts=4)
    m.horn(h, [0, 26.4, 0.6], [0.2, 0.1, 1], 8.0, 1.2, 'c_cloth', bend=(0, -0.4, 0), parts=4)
    # anneaux de bronze sur la queue
    for bone, z in (('queue1', 5.4), ('queue2', 12.0)):
        m.cube(bone, [-1.2, 9.2, z], [2.4, 2.4, 0.8], 'c_trim')
    # fourreau sur la hanche gauche, et l'epee qui y dort (os a part : visible au repos, cachee quand elle degaine)
    fx = 3.6 * k
    m.cube(b, [fx - 0.4, 2.4, 0.4], [1.0, 9.0, 2.0], 'f_leather', pivot=[fx, 11, 1.4], rotation=[-28, 0, 0])
    m.cube(b, [fx - 0.5, 10.0, 0.3], [1.2, 1.4, 2.2], 'c_trim', pivot=[fx, 11, 1.4], rotation=[-28, 0, 0])
    m.bone('fourreau', b, [fx, 11.0, 1.4], [-28, 0, 0])
    m.cube('fourreau', [fx - 0.45, 11.4, 0.6], [0.9, 3.0, 0.9], 'f_leather')
    m.cube('fourreau', [fx - 0.6, 11.2, -0.6], [1.2, 0.6, 3.4], 'c_trim')
    m.cube('fourreau', [fx - 0.55, 14.3, 0.5], [1.1, 1.0, 1.1], 'c_trim')
    # le sabre de guerre en main (cache au repos) : long, legerement courbe, contre-tranchant
    a = 'arme'
    x0 = -(ax + 0.6)
    m.cube(a, [x0 - 0.45, 7.4, -0.45], [0.9, 3.4, 0.9], 'f_leather')
    m.cube(a, [x0 - 0.55, 6.8, -0.55], [1.1, 0.8, 1.1], 'c_trim')
    m.cube(a, [x0 - 0.6, 10.8, -1.8], [1.2, 0.7, 3.6], 'c_trim')
    m.cube(a, [x0 - 0.2, 11.5, -1.1], [0.4, 7.0, 2.2], 'c_metal')
    m.horn(a, [x0, 18.2, 0.0], [0, 1, -0.12], 9.0, 2.0, 'c_metal', bend=(0, 0, -0.16), parts=4)


def kit_onyx_roi(m, d):
    """Le Roi-Sombre : vieux lion noir a criniere grise. Grande couronne d'or noirci a fleurons et epines, haut col de cour,
    manteau royal de velours rouge a traine, col de fourrure tachetee, chaine d'office, sceptre a orbe de braise."""
    k, ax, tw = d['k'], d['ax'], d['tw']
    t, b, h = 'torse', 'bassin', 'tete'
    # cuirasse d'apparat sous le manteau
    m.cube(t, [-3.9 * k, 14.2, -2.8], [7.8 * k, 5.8, 0.6], 'c_metal')
    m.cube(t, [-3.2 * k, 12.0, -2.4], [6.4 * k, 2.6, 0.5], 'c_metal2')
    robe(m, 12.2, 7.2 * k, z0=-2.4, z1=3.8)
    # chaine d'office : maillons d'or en arc sur la poitrine, grand medaillon a gemme
    for i in range(9):
        u = -1 + 2 * i / 8
        x = u * 3.4 * k
        y = 19.0 - (1 - u * u) * 3.2
        m.cube(t, [x - 0.45, y - 0.45, -3.25], [0.9, 0.9, 0.5], 'c_trim')
    m.cube(t, [-1.3, 14.0, -3.4], [2.6, 2.6, 0.6], 'c_trim')
    m.cube(t, [-0.7, 14.6, -3.7], [1.4, 1.4, 0.4], 'c_gem')
    # manteau royal : velours rouge brode, tres large, jusqu'au sol et avec une traine
    m.cube(t, [-5.8 * k, 1.0, 3.8], [11.6 * k, 19.6, 0.8], 'c_robe', pivot=[0, 20.4, 3.8], rotation=[7, 0, 0])
    m.cube(b, [-4.8 * k, 0.0, 4.6], [9.6 * k, 0.8, 9.0], 'c_robe')
    for s in (1, -1):
        box(m, t, s, 3.4 * k, 3.0, -2.6, 0.8, 17.4, 6.6, 'c_robe', pivot=P(s, 4, 20, 0), rotation=[0, 0, s * 5])
        epauliere(m, s, ax, 1.15, mat='c_trim', pointes=0, couches=1)
        box(m, 'avbras_' + cote(s), s, ax - 0.7, 10.0, -1.1, 2.8, 3.6, 2.7, 'c_robe')
    # col de fourrure tachetee (hermine de la cour noire) et haut col de cour en eventail derriere la tete
    m.cube(t, [-5.0 * k, 18.4, -3.0], [10.0 * k, 2.8, 7.4], 'c_hermine')
    for s in (1, -1):
        box(m, t, s, 0.6, 20.0, 2.4, 4.6 * k, 7.0, 0.6, 'c_robe', pivot=P(s, 0.6, 20.0, 2.6), rotation=[-16, s * -24, 0])
        box(m, t, s, 0.6, 26.8, 2.2, 4.6 * k, 0.5, 0.8, 'c_trim', pivot=P(s, 0.6, 20.0, 2.6), rotation=[-16, s * -24, 0])
    # grande couronne : bandeau d'or noirci serti de gemmes, bonnet de velours, fleurons hauts et epines de fer entre eux
    R = tw / 2 + 0.5
    m.cube(h, [-R, 24.0, -5.9], [2 * R, 1.8, 6.2], 'c_trim')
    m.cube(h, [-R + 0.6, 25.6, -5.2], [2 * R - 1.2, 2.2, 4.8], 'c_cloth')
    for x in (-1.8, 0.0, 1.8):
        m.cube(h, [x - 0.4, 24.4, -6.2], [0.8, 0.9, 0.4], 'c_gem')
    for x, z, L in ((0.0, -5.6, 6.0), (-2.6, -5.0, 4.6), (2.6, -5.0, 4.6), (-3.2, -2.4, 4.0), (3.2, -2.4, 4.0), (0.0, 0.0, 4.6)):
        m.cube(h, [x - 0.5, 25.6, z - 0.3], [1.0, L, 0.6], 'c_trim')
        m.cube(h, [x - 0.9, 25.6 + L - 1.8, z - 0.35], [1.8, 1.0, 0.7], 'c_trim')                 # fleur-de-lis : les bras
        m.cube(h, [x - 0.4, 25.6 + L, z - 0.4], [0.8, 0.8, 0.8], 'c_gem')
    for x, z in ((-1.3, -5.4), (1.3, -5.4), (-3.0, -3.8), (3.0, -3.8)):
        m.horn(h, [x, 25.6, z], [x * 0.08, 1, -0.1], 3.2, 0.7, 'c_metal2', parts=2)
    # sceptre royal : hampe d'or, bagues, orbe de braise dans une cage de griffes
    a = 'arme'
    x0 = -(ax + 0.6)
    m.segment(a, [x0, 5.0, 0.2], [0, 1, 0], 17.0, 0.8, 0.8, 'c_trim')
    for y in (8.6, 12.0, 17.0):
        m.cube(a, [x0 - 0.6, y, -0.4], [1.2, 0.6, 1.2], 'c_metal2')
    m.cube(a, [x0 - 0.9, 21.6, -0.7], [1.8, 1.8, 1.8], 'c_gem')
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        m.horn(a, [x0 + dx * 0.4, 21.0, 0.2 + dz * 0.4], [dx * 0.8, 1, dz * 0.8], 3.4, 0.6, 'c_trim', bend=(-dx * 0.35, 0, -dz * 0.35), parts=3)
    m.horn(a, [x0, 23.4, 0.2], [0, 1, 0], 2.4, 0.7, 'c_trim', parts=2)


# ====================================================================== Cour d'Albatre
def kit_albatre_hallebardier(m, d):
    """Hallebardier d'Albatre : tigre blanc elance, cotte d'ecailles d'argent, long tabard, casque pointu, hallebarde, ecu en amande."""
    k, ax, tw = d['k'], d['ax'], d['tw']
    t, b, h = 'torse', 'bassin', 'tete'
    m.cube(t, [-3.7 * k, 12.4, -2.6], [7.4 * k, 7.4, 5.8], 'c_chain')
    # long tabard blanc jusqu'aux chevilles, ceinture d'or
    m.cube(t, [-3.0 * k, 12.4, -2.9], [6.0 * k, 7.2, 0.4], 'c_tabard')
    m.cube(t, [-3.0 * k, 12.4, 3.4], [6.0 * k, 7.2, 0.4], 'c_tabard')
    jupe(m, 12.4, 1.2, 5.6 * k, 'c_tabard', cotes=False, z0=-2.5, z1=3.6)
    m.cube(b, [-3.2 * k, 11.8, -2.2], [6.4 * k, 0.9, 5.8], 'c_trim')
    for s in (1, -1):
        epauliere(m, s, ax, 0.9, couches=2)
        box(m, 'avbras_' + cote(s), s, ax - 0.5, 10.4, -0.9, 2.3, 3.4, 2.2, 'c_metal')
        box(m, 'tibia_' + cote(s), s, 2.2 * k - 1.15, 1.4, -0.9, 2.5, 4.4, 2.4, 'c_metal')
    # casque haut et pointu (spangenhelm), nasal, camail de mailles sur la nuque, plumet bleu
    m.cube(h, [-tw / 2 - 0.3, 23.2, -5.6], [tw + 0.6, 2.0, 5.6], 'c_metal')
    m.cube(h, [-tw / 2 + 0.4, 25.0, -4.8], [tw - 0.8, 1.6, 4.0], 'c_metal')
    m.horn(h, [0, 26.4, -2.8], [0, 1, 0.12], 5.4, 2.6, 'c_metal', parts=3)
    m.cube(h, [-0.4, 21.4, -6.2], [0.8, 3.2, 0.5], 'c_trim')
    m.cube(h, [-tw / 2 - 0.2, 19.0, -1.0], [tw + 0.4, 4.4, 1.4], 'c_chain')
    m.segment(h, [0, 31.2, -2.2], [0, 0.4, 1], 5.0, 0.6, 1.4, 'c_cloth2')
    # hallebarde tres longue (main droite)
    a = 'arme'
    x0 = -(ax + 0.6)
    m.segment(a, [x0, 0.0, 0.2], [0, 1, -0.03], 34, 0.7, 0.7, 'f_wood')
    m.cube(a, [x0 - 0.25, 26.0, -3.8], [0.5, 4.2, 4.0], 'c_metal')
    m.cube(a, [x0 - 0.25, 27.0, 0.8], [0.5, 1.4, 2.4], 'c_metal')
    m.horn(a, [x0, 33.6, -0.8], [0, 1, 0], 4.4, 1.2, 'c_metal', parts=2)
    m.cube(a, [x0 - 0.5, 25.4, -0.4], [1.0, 1.0, 1.2], 'c_trim')
    # ecu en amande au bras gauche, soleil d'or
    g = 'arme_g'
    x1 = ax + 1.8
    m.cube(g, [x1, 7.0, -3.4], [0.6, 10.0, 7.0], 'c_cloth2')
    m.cube(g, [x1 + 0.1, 4.6, -2.0], [0.5, 2.6, 4.2], 'c_cloth2')
    m.cube(g, [x1 + 0.4, 10.4, -1.2], [0.4, 2.6, 2.6], 'c_trim')


def kit_albatre_archere(m, d):
    """Archere de l'Aube : guepard blanc, tres svelte, capuche haute, tunique fendue, cape courte, grand arc."""
    k, ax, tw = d['k'], d['ax'], d['tw']
    t, b, h = 'torse', 'bassin', 'tete'
    m.cube(t, [-3.4 * k, 12.4, -2.6], [6.8 * k, 7.4, 0.5], 'c_robe')
    m.cube(t, [-3.4 * k, 12.4, 2.9], [6.8 * k, 7.4, 0.5], 'c_robe')
    m.cube(b, [-3.1 * k, 11.8, -2.0], [6.2 * k, 0.8, 5.4], 'c_trim')
    # tunique fendue : deux longs pans devant/derriere, les jambes libres
    m.cube(b, [-1.6, 3.6, -2.4], [3.2, 8.4, 0.4], 'c_robe')
    m.cube(b, [-1.8, 3.0, 3.4], [3.6, 9.0, 0.4], 'c_robe')
    # brassard de tir, cnemides de cuir blanc
    for s in (1, -1):
        box(m, 'avbras_' + cote(s), s, ax - 0.5, 10.6, -0.9, 2.2, 3.0, 2.1, 'c_cloth2')
        box(m, 'tibia_' + cote(s), s, 2.2 * k - 1.1, 1.6, -0.8, 2.3, 3.6, 2.2, 'c_cloth2')
    # cape courte bleu nuit et capuche haute en pointe, rejetee en arriere
    cape(m, 6.6 * k, 9.0, 'c_cloth2', col=True, z=3.4)
    m.segment(h, [0, 23.0, 0.2], [0, 0.6, 1], 4.0, 4.6, 2.0, 'c_cloth2')
    m.segment(h, [0, 24.6, 3.4], [0, 1, 0.8], 4.0, 1.6, 1.0, 'c_cloth2')
    # diademe fin
    m.cube(h, [-tw / 2 - 0.05, 23.8, -5.5], [tw + 0.1, 0.5, 3.0], 'c_trim')
    m.cube(h, [-0.4, 23.6, -5.75], [0.8, 0.8, 0.3], 'c_gem')
    # grand arc (main gauche), carquois dans le dos
    g = 'arme_g'
    x0 = ax + 0.6
    m.cube(g, [x0 - 0.5, 8.6, -0.5], [1.0, 2.4, 1.0], 'c_trim')
    m.horn(g, [x0, 11.0, -0.2], [0, 1, -0.5], 10.0, 0.9, 'f_wood', bend=(0, 0, 0.22), parts=5)
    m.horn(g, [x0, 8.6, -0.2], [0, -1, -0.5], 10.0, 0.9, 'f_wood', bend=(0, 0, 0.22), parts=5)
    m.segment(g, [x0, 20.0, 3.4], [0, -1, 0], 20.0, 0.15, 0.15, 'f_rope')
    m.cube(t, [0.2, 12.4, 3.1], [2.2, 7.6, 2.2], 'f_leather', pivot=[1.3, 16, 4], rotation=[0, 0, -20])
    for kk in range(4):
        m.segment(t, [0.6 + kk * 0.5, 19.6, 4.0], [-0.35, 1, 0.05], 2.4, 1.0, 0.15, 'c_feather')
    # l'avant-bras est plie vers l'avant au repos (bras 14 + avant-bras 34) : on redresse l'arc pour qu'il reste vertical
    m.by_name[g].rotation[0] -= ARC_REDRESSE


ARC_REDRESSE = 48


def kit_albatre_oracle(m, d):
    """Oracle de Givre : panthere des neiges, robe a traine, voile de dentelle, haut cerclage, encensoir de givre."""
    k, ax, tw = d['k'], d['ax'], d['tw']
    t, b, h = 'torse', 'bassin', 'tete'
    robe(m, 12.6, 6.4 * k, z0=-2.4, z1=3.6)
    m.cube(b, [-2.6 * k, 0.0, 3.6], [5.2 * k, 3.0, 5.0], 'c_robe', pivot=[0, 3, 3.6], rotation=[-70, 0, 0])   # traine
    m.cube(t, [-3.5 * k, 12.4, -2.6], [7.0 * k, 7.4, 0.5], 'c_robe')
    m.cube(t, [-3.5 * k, 12.4, 2.9], [7.0 * k, 7.4, 0.5], 'c_robe')
    m.cube(t, [-1.2, 12.4, -2.9], [2.4, 7.2, 0.4], 'c_cloth2')                     # etole bleue
    m.cube(b, [-1.2, 2.0, -2.9], [2.4, 10.2, 0.4], 'c_cloth2')
    # haut col en eventail
    m.cube(t, [-3.4 * k, 19.4, 1.6], [6.8 * k, 5.2, 0.5], 'c_robe', pivot=[0, 19.4, 1.8], rotation=[-14, 0, 0])
    for s in (1, -1):
        box(m, 'bras_' + cote(s), s, ax - 1.0, 13.6, -1.4, 3.0, 6.2, 3.2, 'c_robe')
        box(m, 'avbras_' + cote(s), s, ax - 1.1, 8.6, -1.5, 3.2, 5.0, 3.4, 'c_robe')      # manches evasees
    # cerclage d'argent haut et voile de dentelle qui tombe dans le dos
    m.cube(h, [-tw / 2 - 0.1, 23.8, -5.5], [tw + 0.2, 0.6, 5.2], 'c_trim')
    for x, L in ((-1.4, 3.0), (0, 4.4), (1.4, 3.0)):
        m.segment(h, [x, 24.2, -5.3], [x * 0.12, 1, 0.1], L, 0.4, 0.3, 'c_trim')
        m.cube(h, [x - 0.4, 24.0 + L, -5.4 + L * 0.1], [0.8, 0.8, 0.6], 'c_gem')
    m.cube(h, [-tw / 2 - 0.3, 14.0, 0.0], [tw + 0.6, 10.8, 0.3], 'c_lace', pivot=[0, 24.8, 0], rotation=[10, 0, 0])
    # encensoir de givre au bout d'une chaine (main gauche), baton fin d'argent (main droite)
    g = 'arme_g'
    x0 = ax + 0.6
    m.segment(g, [x0, 9.4, -0.4], [0, -1, -0.2], 4.4, 0.15, 0.15, 'c_chain')
    m.cube(g, [x0 - 1.0, 3.0, -2.4], [2.0, 2.4, 2.0], 'c_metal')
    m.cube(g, [x0 - 0.7, 3.3, -2.1], [1.4, 1.8, 1.4], 'c_gem')
    m.horn(g, [x0, 5.4, -1.4], [0, 1, 0], 1.6, 1.0, 'c_trim', parts=2)
    a = 'arme'
    x1 = -(ax + 0.6)
    m.segment(a, [x1, 0.0, 0.2], [0, 1, -0.03], 30, 0.5, 0.5, 'c_metal')
    m.cube(a, [x1 - 1.0, 29.6, -0.8], [2.0, 2.0, 2.0], 'c_gem', pivot=[x1, 30.6, 0.2], rotation=[45, 0, 45])


def kit_albatre_paladin(m, d):
    """Paladin d'Albatre : lion blanc, armure d'argent a filets d'or, criniere tressee, grand ecu rond, epee longue, longue cape."""
    k, ax, tw = d['k'], d['ax'], d['tw']
    t, b, h = 'torse', 'bassin', 'tete'
    m.cube(t, [-3.7 * k, 14.2, -2.7], [7.4 * k, 5.8, 0.6], 'c_metal')
    m.cube(t, [-3.0 * k, 12.0, -2.3], [6.0 * k, 2.6, 0.5], 'c_metal')
    m.cube(t, [-3.7 * k, 14.2, 2.9], [7.4 * k, 5.8, 0.5], 'c_metal')
    # haut col d'armure (gorgerin montant)
    m.cube(t, [-2.6 * k, 19.4, -2.4], [5.2 * k, 2.4, 5.0], 'c_metal')
    for s in (1, -1):
        epauliere(m, s, ax, 1.0, couches=3)
        box(m, 'avbras_' + cote(s), s, ax - 0.55, 10.4, -1.0, 2.5, 3.4, 2.4, 'c_metal')
        box(m, 'tibia_' + cote(s), s, 2.2 * k - 1.2, 1.4, -1.0, 2.6, 4.4, 2.5, 'c_metal')
        box(m, 'cuisse_' + cote(s), s, 2.2 * k - 1.9, 6.2, -2.4, 3.8 * k, 4.0, 0.5, 'c_metal')
    jupe(m, 12.2, 2.0, 5.6 * k, 'c_tabard', cotes=False, z0=-2.6, z1=3.5)
    cape(m, 8.4 * k, 19.0, 'c_cape', col=False, z=3.6)
    # tresses de criniere qui tombent sur les epaules, perles d'or
    for s in (1, -1):
        m.segment('cou', P(s, 2.6, 21.0, -1.6), [s * 0.2, -1, 0.1], 5.0, 0.9, 0.9, 'c_mane')
        box(m, 'cou', s, 2.2, 15.6, -2.0, 0.8, 0.8, 0.8, 'c_trim')
    m.cube(h, [-tw / 2 - 0.05, 23.9, -5.5], [tw + 0.1, 0.6, 4.0], 'c_trim')
    # epee longue droite, levee devant (main droite)
    a = 'arme'
    x0 = -(ax + 0.6)
    m.cube(a, [x0 - 0.45, 8.4, -0.45], [0.9, 3.0, 0.9], 'f_leather')
    m.cube(a, [x0 - 0.6, 7.6, -0.6], [1.2, 0.9, 1.2], 'c_trim')
    m.cube(a, [x0 - 0.5, 11.2, -2.4], [1.0, 0.7, 5.2], 'c_trim')
    m.cube(a, [x0 - 0.2, 11.9, -0.8], [0.4, 14.0, 2.0], 'c_metal')
    m.horn(a, [x0, 25.8, 0.2], [0, 1, 0], 2.0, 1.4, 'c_metal', parts=2)
    # grand ecu rond (octogone) au bras gauche, soleil d'or
    g = 'arme_g'
    x1 = ax + 1.9
    m.cube(g, [x1, 6.0, -4.0], [0.6, 9.0, 8.0], 'c_metal')
    m.cube(g, [x1, 7.4, -5.4], [0.6, 6.2, 10.8], 'c_metal')
    m.cube(g, [x1 + 0.3, 8.6, -2.0], [0.5, 3.8, 4.0], 'c_trim')
    m.cube(g, [x1 + 0.5, 9.8, -0.8], [0.4, 1.4, 1.6], 'c_gem')


def kit_albatre_reine(m, d):
    """La Reine-Pale : lionne blanche tres grande et mince, aureole d'argent rayonnante, robe a longue traine, sceptre-lance."""
    k, ax, tw = d['k'], d['ax'], d['tw']
    t, b, h = 'torse', 'bassin', 'tete'
    robe(m, 12.6, 6.8 * k, z0=-2.6, z1=3.8)
    m.cube(b, [-3.2 * k, 0.0, 3.8], [6.4 * k, 3.0, 9.0], 'c_robe', pivot=[0, 3, 3.8], rotation=[-80, 0, 0])   # traine
    m.cube(t, [-3.6 * k, 12.4, -2.6], [7.2 * k, 7.4, 0.5], 'c_robe')
    m.cube(t, [-3.6 * k, 12.4, 2.9], [7.2 * k, 7.4, 0.5], 'c_robe')
    m.cube(t, [-2.6 * k, 15.6, -2.9], [5.2 * k, 3.6, 0.4], 'c_trim')                # pectoral d'or
    m.cube(t, [-0.6, 15.4, -3.2], [1.2, 1.2, 0.4], 'c_gem')
    # manteau de cour bleu nuit double d'hermine blanche
    cape(m, 9.0 * k, 20.2, 'c_cloth2', col=False, z=3.8)
    m.cube(t, [-4.2 * k, 18.8, -2.6], [8.4 * k, 1.8, 6.6], 'c_fur_cape')
    for s in (1, -1):
        box(m, 'bras_' + cote(s), s, ax - 1.0, 13.6, -1.4, 3.0, 6.2, 3.2, 'c_robe')
        box(m, 'avbras_' + cote(s), s, ax - 1.1, 8.8, -1.5, 3.2, 5.0, 3.4, 'c_robe')
    # aureole : bandeau d'argent et rayons de longueurs alternees derriere la tete
    m.cube(h, [-tw / 2 - 0.2, 23.8, -5.6], [tw + 0.4, 1.0, 5.4], 'c_trim')
    m.cube(h, [-0.6, 24.0, -6.0], [1.2, 1.2, 0.5], 'c_gem')
    n = 11
    for i in range(n):
        a = -75 + i * 150 / (n - 1)
        L = 7.0 if i % 2 == 0 else 4.6
        if i == n // 2:
            L = 9.0
        m.segment(h, [0, 24.4, -1.2], [-math.sin(math.radians(a)), math.cos(math.radians(a)), 0.15], L, 0.6, 0.4, 'c_trim')
        if i % 2 == 0:
            ex = -math.sin(math.radians(a)) * (L + 0.2)
            ey = 24.4 + math.cos(math.radians(a)) * (L + 0.2)
            m.cube(h, [ex - 0.4, ey - 0.4, -1.2 + L * 0.15 - 0.4], [0.8, 0.8, 0.8], 'c_gem')
    # sceptre-lance d'argent (main droite)
    a = 'arme'
    x0 = -(ax + 0.6)
    m.segment(a, [x0, 0.0, 0.2], [0, 1, -0.03], 32, 0.6, 0.6, 'c_trim')
    m.horn(a, [x0, 31.8, -0.8], [0, 1, 0], 5.0, 1.4, 'c_metal', parts=3)
    for s in (1, -1):
        m.horn(a, [x0, 31.0, -0.8], [s * 1, 0.6, 0], 2.4, 0.7, 'c_trim', bend=(0, 0.4, 0), parts=2)
    m.cube(a, [x0 - 0.6, 30.2, -1.4], [1.2, 1.2, 1.2], 'c_gem')


KITS = {
    'onyx_garde': kit_onyx_garde, 'onyx_rodeuse': kit_onyx_rodeuse, 'onyx_augure': kit_onyx_augure,
    'onyx_chevalier': kit_onyx_chevalier, 'onyx_roi': kit_onyx_roi,
    'albatre_hallebardier': kit_albatre_hallebardier, 'albatre_archere': kit_albatre_archere, 'albatre_oracle': kit_albatre_oracle,
    'albatre_paladin': kit_albatre_paladin, 'albatre_reine': kit_albatre_reine,
}

# inclinaison de repos de l'os 'arme' (degres, < 0 = la lame part vers l'avant) : l'arme est tenue en main,
# lame devant, au lieu de longer l'avant-bras ; elle suit ainsi le bras pendant l'attaque.
ARME_REPOS = {'onyx_garde': -92, 'onyx_chevalier': -100, 'albatre_paladin': -98, 'onyx_roi': -14}
# rangs qui rengainent : arme cachee au repos, epee au fourreau visible ; elle sort en combat
DEGAINE = ('onyx_chevalier',)

VIVES = ('f_eye', 'f_nose', 'c_gem', 'c_whisker', 'c_ear', 'c_mane_tuft', 'c_lace', 'c_feather')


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
    cour, esp, ech, larg, voute, cr, _ = RANGS[rang]
    MF.ETAT['cour'] = cour
    MF.MOTIF['type'] = ESPECES[esp]['motif']
    m = Model('felin_' + rang)
    d = corps(m, esp, larg, voute, cr)
    KITS[rang](m, d)
    if rang in ARME_REPOS:
        m.by_name['arme'].rotation = [ARME_REPOS[rang], 0, 0]
    MF.ETAT['vieux'] = rang == 'onyx_roi'
    agrandir(m, ech)
    return chanfrein(m, sauf=VIVES)


def motif_de(rang):
    return ESPECES[RANGS[rang][1]]['motif']
