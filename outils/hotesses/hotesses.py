"""Les deux hotesses : la maitresse de la Grande Guilde et Veloria, l'hotesse du village du joueur.

Maitresse de guilde (demande de colfab77) : une bourgeoise en tenue d'hotesse victorienne violette, petit chapeau.
  Grande, droite, cheveux noirs releves en chignon, haut col de dentelle, broche d'amethyste, manches gigot,
  corset a boutons d'or, jupe longue a tournure, sur-jupe drapee ouverte devant, gants, registre de la guilde au bras,
  petit haut-de-forme incline avec voilette et plume.
Veloria (d'apres roman_brunelia/Veloria.png) : plus modeste. Longs cheveux auburn ondules jusqu'a la taille,
  yeux verts, robe bordeaux simple a decollete en V, epaules bouffantes, taille en pointe, longue jupe evasee,
  escarpins noirs ; un trousseau de cles a la ceinture (l'intendante du village).

Meme squelette qu'Aetheria et les elfes (bassin, torse, cou, tete, machoire, bras/avbras/main, cuisse/tibia/pied,
arme, arme_g) pour partager leurs animations. Unites : pixels (16 = un bloc). Sol a y = 0, avant vers -Z, cote +1 = '_l'.
"""
import chemins_hotesses  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein

VIVES = ('a_eye', 'a_lip', 'a_brow', 'a_gem', 'a_gold', 'a_lace', 'a_skin', 'a_hand', 'a_page')
ECHELLE = 1.04   # comme Aetheria : un peu plus grandes qu'un joueur


def cote(s):
    return 'l' if s > 0 else 'r'


def corps(m, k, poitrine=True):
    """Corps feminin elance (jambes sous la jupe), torse, cou, tete, bras. Renvoie les mesures utiles."""
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 15, 0])
    b = 'bassin'
    hx = 1.3 * k
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, hx, 14.6, 0))
        m.bone(t, c, P(s, hx, 8.4, 0))
        m.bone(p, t, P(s, hx, 1.2, -0.2))
        m.mirror_group('jambe')
        box(m, t, s, hx - 0.8, 1.2, -0.85, 1.6, 2.4, 1.7, 'h_bas')                # chevilles (bas sombres)
        # escarpin a talon
        box(m, p, s, hx - 1.0, 0.4, -3.0, 2.0, 1.1, 3.6, 'a_leather')
        box(m, p, s, hx - 0.5, 0, 0.0, 1.0, 1.2, 0.9, 'a_leather')                 # talon
        box(m, p, s, hx - 1.05, 1.3, -1.8, 2.1, 0.3, 0.4, 'a_leather')            # bride
        m.mirror_group(None)
    m.bone('torse', b, [0, 16, 0])
    t = 'torse'
    m.cube(t, [-2.0 * k, 15.8, -1.3], [4.0 * k, 3.6, 2.6], 'a_blouse')           # taille fine
    m.cube(t, [-2.8 * k, 19.2, -1.55], [5.6 * k, 4.4, 3.1], 'a_blouse')
    m.cube(t, [-3.0 * k, 23.0, -1.45], [6.0 * k, 1.4, 2.9], 'a_blouse')
    if poitrine:
        m.cube(t, [-2.1 * k, 20.0, -2.05], [4.2 * k, 2.4, 0.6], 'a_blouse')
    m.bone('cou', t, [0, 24.4, -0.1])
    m.cube('cou', [-0.8, 24.0, -0.9], [1.6, 2.4, 1.6], 'a_skin')
    m.bone('tete', 'cou', [0, 26.0, -0.2])
    h = 'tete'
    m.cube(h, [-2.25, 26.6, -2.4], [4.5, 4.8, 4.4], 'a_skin')
    m.cube(h, [-1.15, 25.95, -2.15], [2.3, 0.8, 2.9], 'a_skin')                   # menton fin
    m.cube(h, [-0.3, 27.4, -2.8], [0.6, 1.3, 0.45], 'a_skin')                    # nez
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 0.45, 28.4, -2.5, 1.35, 0.75, 0.2, 'a_eye', pivot=P(s, 1.1, 28.8, -2.5), rotation=[0, 0, s * 6])
        box(m, h, s, 0.4, 29.5, -2.52, 1.5, 0.25, 0.2, 'a_brow', pivot=P(s, 1.2, 29.6, -2.5), rotation=[0, 0, s * 4])
        m.mirror_group(None)
    m.bone('machoire', h, [0, 26.6, -1.6])
    m.cube('machoire', [-0.45, 27.0, -2.5], [0.9, 0.3, 0.2], 'a_lip')
    ax = 2.9 * k + 0.2
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, ax, 23.4, 0), [10, 0, s * -6])
        m.bone(f, a, P(s, ax + 0.3, 19.0, 0), [24, 0, s * 4])
        m.bone(mn, f, P(s, ax + 0.3, 14.6, 0))
    m.bone('arme', 'main_r', [-(ax + 0.3), 13.6, 0])
    m.bone('arme_g', 'main_l', [ax + 0.3, 13.6, 0])
    return dict(k=k, ax=ax, hx=hx)


def boucle(m, bone, c, r, mat, rot=(0, 0, 0), allonge=1.0):
    """Volume arrondi (boucle, chignon, noeud) : trois boites croisees, comme les chignons d'Aetheria."""
    cx, cy, cz = c
    rot = list(rot)
    m.cube(bone, [cx - r, cy - r * allonge, cz - r], [2 * r, 2 * r * allonge, 2 * r], mat, pivot=[cx, cy, cz], rotation=rot)
    q = r * 0.78
    m.cube(bone, [cx - q, cy - r * 1.22 * allonge, cz - q], [2 * q, 2 * r * 1.22 * allonge, 2 * q], mat, pivot=[cx, cy, cz], rotation=rot)
    m.cube(bone, [cx - r * 1.22, cy - q * allonge, cz - q], [2 * r * 1.22, 2 * q * allonge, 2 * q], mat, pivot=[cx, cy, cz], rotation=rot)


def jupe(m, haut, bas, larg, prof, mat, ep=0.35, ouverte=0.0, galon=None, ourlet=None, dessous=None):
    """Un etage de jupe en coque (comme Aetheria) : panneaux avant / arriere / cotes.
    ouverte : largeur de l'ouverture devant (on y voit la jupe de dessous `dessous`), bordee de `galon`.
    ourlet : bande au bas de l'etage (dentelle, galon...)."""
    b = 'bassin'
    H = haut - bas
    z0, z1 = -prof, prof
    if ouverte > 0:
        for s in (1, -1):
            box(m, b, s, ouverte / 2, bas, z0 - ep, larg / 2 - ouverte / 2, H, ep, mat)
        if dessous:
            m.cube(b, [-ouverte / 2 - 0.1, bas, z0 - 0.15], [ouverte + 0.2, H, 0.3], dessous)
        if galon:
            for s in (1, -1):
                box(m, b, s, ouverte / 2, bas, z0 - ep - 0.14, 0.45, H, 0.14, galon)
    else:
        m.cube(b, [-larg / 2, bas, z0 - ep], [larg, H, ep], mat)
    m.cube(b, [-larg / 2 - 0.1, bas, z1], [larg + 0.2, H, ep], mat)
    for s in (1, -1):
        box(m, b, s, larg / 2, bas, z0, ep, H, z1 - z0, mat)
    if ourlet:
        hb = 0.7
        if ouverte > 0:
            for s in (1, -1):
                box(m, b, s, ouverte / 2, bas, z0 - ep - 0.12, larg / 2 - ouverte / 2 + 0.05, hb, 0.12, ourlet)
        else:
            m.cube(b, [-larg / 2 - 0.05, bas, z0 - ep - 0.12], [larg + 0.1, hb, 0.12], ourlet)
        m.cube(b, [-larg / 2 - 0.15, bas, z1 + ep], [larg + 0.3, hb, 0.12], ourlet)
        for s in (1, -1):
            box(m, b, s, larg / 2 + ep, bas, z0 - ep, 0.12, hb, z1 - z0 + 2 * ep, ourlet)


def mise_a_echelle(m):
    for bn in m.bones:
        bn.pivot = [x * ECHELLE for x in bn.pivot]
        for c in bn.cubes:
            c.origin = [x * ECHELLE for x in c.origin]
            c.size = [x * ECHELLE for x in c.size]
            if c.pivot:
                c.pivot = [x * ECHELLE for x in c.pivot]
    return chanfrein(m, sauf=VIVES)


# ====================================================================== maitresse de guilde
def maitresse():
    m = Model('maitresse_guilde')
    d = corps(m, 0.95)
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'

    # ---- longue jupe en trois etages, ouverte devant sur une jupe de dessous lilas a volants de dentelle,
    #      bordee d'or ; chaque etage finit par une bande de dentelle creme
    m.cube(b, [-2.6 * k, 13.4, -1.55], [5.2 * k, 2.6, 3.1], 'a_skirt')
    jupe(m, 15.0, 9.0, 5.4, 2.0, 'a_skirt', ouverte=1.6, galon='a_gold', ourlet='a_lace', dessous='a_silver')
    jupe(m, 9.4, 4.4, 6.5, 2.5, 'a_skirt', ouverte=2.2, galon='a_gold', ourlet='a_lace', dessous='a_silver')
    jupe(m, 4.8, 0.2, 7.7, 3.0, 'a_skirt', ouverte=2.8, galon='a_gold', ourlet='a_lace', dessous='a_silver')
    for y in (3.0, 7.2, 11.8):                                                  # volants de la jupe de dessous
        w = 1.4 + (11.8 - y) * 0.12
        m.cube(b, [-w / 2, y, -3.25 + (11.8 - y) * 0.1], [w, 0.5, 0.2], 'a_lace')
    # tournure a l'arriere et grand noeud de velours noir-violet
    boucle(m, b, (0, 11.2, 2.6), 2.2, 'a_skirt', allonge=1.15)
    for s in (1, -1):
        box(m, b, s, 0.4, 13.3, 2.9, 2.2, 1.3, 1.0, 'a_col', pivot=P(s, 0.4, 13.9, 3.4), rotation=[0, 0, s * 14])
        m.segment(b, P(s, 0.4, 13.4, 3.6), [s * 0.25, -1, 0.35], 5.5, 0.9, 0.25, 'a_col')
    m.cube(b, [-0.55, 13.2, 3.2], [1.1, 1.4, 1.0], 'a_gold')

    # ---- corset noir-violet a baleines d'or, pointe sous la taille
    m.cube(t, [-2.3 * k, 15.5, -1.55], [4.6 * k, 4.8, 3.1], 'a_col')
    m.cube(b, [-2.65 * k, 14.5, -1.7], [5.3 * k, 1.0, 3.4], 'a_col')
    m.cube(t, [-0.7, 14.6, -1.85], [1.4, 1.4, 0.3], 'a_col', pivot=[0, 15.3, -1.7], rotation=[0, 0, 45])
    for x in (-1.55, -0.85, 0.85, 1.55):
        m.cube(t, [x - 0.08, 15.6, -1.72], [0.16, 4.5, 0.2], 'a_gold')
    for y in (16.0, 17.0, 18.0, 19.0):                                          # laçage
        m.cube(t, [-0.45, y, -1.74], [0.9, 0.22, 0.22], 'a_lace', pivot=[0, y + 0.1, -1.7], rotation=[0, 0, 18])
        m.cube(t, [-0.45, y + 0.45, -1.74], [0.9, 0.22, 0.22], 'a_lace', pivot=[0, y + 0.55, -1.7], rotation=[0, 0, -18])
    m.cube(t, [-2.95 * k, 20.1, -1.62], [5.9 * k, 0.3, 3.24], 'a_gold')        # galon sous la poitrine
    # jabot de dentelle en cascade, grande broche d'amethyste sertie d'or (le point de mire, comme le coeur d'Aetheria)
    for i, (y, w, z) in enumerate(((22.8, 2.6, -2.25), (21.6, 2.0, -2.4), (20.5, 1.4, -2.5))):
        m.cube(t, [-w / 2, y, z], [w, 1.3, 0.35], 'a_lace')
    m.cube(t, [-0.85, 21.4, -2.85], [1.7, 1.7, 0.3], 'a_gold')
    m.cube(t, [-0.55, 21.7, -3.05], [1.1, 1.1, 0.3], 'a_gem')
    m.cube(t, [-0.2, 20.6, -2.95], [0.4, 0.9, 0.2], 'a_gem')                    # goutte
    m.cube('cou', [-1.2, 24.0, -1.3], [2.4, 2.0, 2.4], 'a_lace')                # haut col
    m.cube('cou', [-1.25, 25.8, -1.35], [2.5, 0.3, 2.5], 'a_gold')
    m.cube('cou', [-0.35, 24.6, -1.5], [0.7, 0.7, 0.3], 'a_gem')
    # chatelaine : chaine d'or, montre a gousset, cle et sceau
    m.polyline(b, [[1.6, 14.6, -1.8], [1.9, 13.2, -2.15], [1.7, 11.8, -2.35]], 0.2, 0.2, 'a_gold')
    m.cube(b, [1.15, 10.6, -2.55], [1.1, 1.1, 0.3], 'a_gold')
    m.cube(b, [1.3, 10.75, -2.62], [0.8, 0.8, 0.1], 'a_page')
    m.segment(b, [2.0, 12.6, -2.2], [0.1, -1, -0.15], 2.2, 0.25, 0.25, 'a_gold')
    m.cube(b, [1.8, 10.0, -2.55], [0.6, 0.5, 0.3], 'a_gold')

    # ---- manches gigot, volant de dentelle aux epaules, galon d'or, poignets de dentelle, gants
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.mirror_group('bras')
        box(m, a, s, ax - 0.75, 18.8, -0.85, 1.7, 5.0, 1.7, 'a_blouse')
        box(m, a, s, ax - 1.4, 20.4, -1.55, 3.1, 3.7, 3.1, 'a_blouse')          # gigot
        box(m, a, s, ax - 1.5, 20.2, -1.6, 3.2, 0.35, 3.2, 'a_gold')
        box(m, a, s, ax - 1.65, 22.9, -1.75, 3.5, 0.7, 3.5, 'a_lace')           # volant d'epaule
        box(m, f, s, ax - 0.5, 14.8, -0.75, 1.5, 4.5, 1.5, 'a_blouse')
        box(m, f, s, ax - 0.75, 14.3, -1.0, 2.0, 1.4, 2.0, 'a_lace')
        box(m, mn, s, ax - 0.45, 12.8, -0.7, 1.4, 1.9, 1.4, 'a_col')            # gant
        box(m, mn, s, ax - 0.5, 13.3, -0.75, 1.5, 0.25, 1.5, 'a_gold')          # bague
        m.mirror_group(None)

    # ---- cheveux noirs : rouleaux sur les tempes, haut chignon a peigne d'or, anglaises jusqu'aux epaules
    m.cube(h, [-2.5, 30.5, -2.65], [5.0, 1.3, 4.9], 'a_hair')
    m.cube(h, [-2.32, 26.7, -1.0], [4.64, 4.75, 3.05], 'a_hair')                # sous-couche : pas de peau entre les meches
    m.cube(h, [-2.55, 26.5, 0.4], [5.1, 4.9, 2.25], 'a_hair')
    for s in (1, -1):
        box(m, h, s, 2.1, 27.9, -2.55, 0.5, 3.2, 2.95, 'a_hair')
        box(m, h, s, 1.3, 29.6, -2.75, 1.3, 1.5, 0.45, 'a_hair')               # bandeaux (raie au milieu)
        boucle(m, h, P(s, 1.7, 31.3, -1.3), 0.95, 'a_hair', rot=(0, 0, s * -20))  # rouleaux
        m.segment(h, P(s, 2.3, 28.2, -0.2), [s * 0.12, -1, 0.15], 3.6, 0.75, 0.75, 'a_hair')  # anglaise
        boucle(m, h, P(s, 2.75, 24.6, 0.35), 0.5, 'a_hair', allonge=1.4)
        box(m, h, s, 2.45, 26.1, -0.7, 0.3, 1.0, 0.3, 'a_gem')                  # pendants d'amethyste
        box(m, h, s, 2.4, 26.9, -0.75, 0.4, 0.3, 0.4, 'a_gold')
    boucle(m, h, (0, 30.6, 2.5), 1.7, 'a_hair', rot=(20, 0, 0))                 # chignon
    m.cube(h, [-1.8, 31.6, 2.6], [3.6, 0.6, 0.5], 'a_gold', pivot=[0, 30.6, 2.5], rotation=[20, 0, 0])  # peigne
    for x in (-1.2, 0.0, 1.2):
        m.cube(h, [x - 0.15, 32.1, 2.7], [0.3, 0.5, 0.3], 'a_gem', pivot=[0, 30.6, 2.5], rotation=[20, 0, 0])

    # ---- petit haut-de-forme incline, ruban violet, agrafe d'amethyste, deux plumes
    m.bone('chapeau', h, [-0.8, 31.6, -0.4], [0, -10, 14])
    c = 'chapeau'
    m.cube(c, [-3.0, 31.5, -2.4], [4.0, 0.35, 4.0], 'a_col')
    m.cube(c, [-2.5, 31.8, -1.9], [3.0, 2.7, 3.0], 'a_col')
    m.cube(c, [-2.6, 31.85, -2.0], [3.2, 0.7, 3.2], 'a_blouse')
    m.cube(c, [-2.65, 31.85, -2.05], [3.3, 0.18, 3.3], 'a_gold')
    m.cube(c, [-0.4, 32.0, -2.2], [0.8, 0.8, 0.3], 'a_gold')
    m.cube(c, [-0.25, 32.15, -2.35], [0.5, 0.5, 0.2], 'a_gem')
    m.horn(c, [-2.6, 32.3, 0.0], [-0.45, 1, 0.55], 5.0, 0.75, 'a_silver', parts=3)
    m.horn(c, [-2.6, 32.2, 0.6], [-0.7, 0.8, 0.9], 3.6, 0.55, 'a_skirt', parts=3)

    # ---- registre de la guilde au bras gauche : cuir, coins d'or, signet violet
    g = 'arme_g'
    x0 = ax + 0.3
    m.cube(g, [x0 - 0.7, 10.9, -1.2], [1.4, 4.2, 3.2], 'a_leather')
    m.cube(g, [x0 - 0.5, 11.05, -1.15], [1.0, 3.9, 3.1], 'a_page')
    for y in (10.8, 14.6):
        for z in (-1.3, 1.6):
            m.cube(g, [x0 - 0.75, y, z], [1.5, 0.5, 0.4], 'a_gold')
    m.cube(g, [x0 - 0.75, 12.5, -0.5], [1.5, 1.0, 1.0], 'a_gem')               # sceau
    m.cube(g, [x0 - 0.15, 9.6, 0.4], [0.3, 1.4, 0.4], 'a_blouse')              # signet
    m.by_name['arme_g'].rotation = [0, 0, 0]
    return mise_a_echelle(m)


# ====================================================================== Veloria
def veloria():
    m = Model('veloria')
    d = corps(m, 0.93)
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'

    # ---- robe bordeaux : longue jupe evasee jusqu'aux chevilles, plis, ourlet plus sombre
    m.cube(b, [-2.5 * k, 13.4, -1.5], [5.0 * k, 2.6, 3.0], 'a_skirt')
    jupe(m, 15.0, 9.6, 5.1, 1.9, 'a_skirt')
    jupe(m, 10.0, 5.2, 6.0, 2.35, 'a_skirt')
    jupe(m, 5.6, 1.5, 6.9, 2.8, 'a_skirt', ourlet='a_col')
    for x in (-2.3, -0.9, 0.9, 2.3):                                            # plis
        m.cube(b, [x - 0.3, 2.2, -3.35], [0.6, 3.4, 0.25], 'a_skirt')
        m.cube(b, [x * 0.85 - 0.3, 5.9, -2.9], [0.6, 4.1, 0.25], 'a_skirt')
    # corsage a taille en pointe, coutures princesse
    m.cube(t, [-2.2 * k, 15.5, -1.5], [4.4 * k, 4.6, 3.0], 'a_blouse')
    m.cube(b, [-0.75, 14.0, -1.7], [1.5, 1.5, 0.3], 'a_blouse', pivot=[0, 14.75, -1.55], rotation=[0, 0, 45])
    for x in (-1.1, 1.1):
        m.cube(t, [x - 0.08, 15.6, -1.62], [0.16, 6.0, 0.15], 'a_col')
    # decollete en V bordee d'un liseré creme, fine chaine d'or et pendentif d'emeraude
    for s in (1, -1):
        box(m, t, s, 0.0, 21.0, -2.12, 0.9, 3.0, 0.15, 'a_skin', pivot=P(s, 0, 21.0, -2.1), rotation=[0, 0, s * -22])
        box(m, t, s, 0.85, 21.0, -2.2, 0.2, 3.1, 0.12, 'a_lace', pivot=P(s, 0, 21.0, -2.1), rotation=[0, 0, s * -22])
    m.cube(t, [-0.5, 21.0, -2.14], [1.0, 2.6, 0.15], 'a_skin')
    m.cube(t, [-1.2, 22.8, -1.75], [2.4, 1.4, 0.2], 'a_skin')
    m.polyline(t, [[-1.0, 23.6, -2.0], [-0.4, 22.4, -2.25], [0.0, 22.0, -2.27], [0.4, 22.4, -2.25], [1.0, 23.6, -2.0]],
               0.12, 0.12, 'a_gold')
    m.cube(t, [-0.3, 21.3, -2.35], [0.6, 0.7, 0.2], 'a_gem')
    # ---- manches : epaule bouffante cerclee de sombre, manche longue ajustee, poignet
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.mirror_group('bras')
        box(m, a, s, ax - 0.7, 18.8, -0.8, 1.6, 5.0, 1.6, 'a_blouse')
        box(m, a, s, ax - 1.25, 20.8, -1.4, 2.8, 3.2, 2.8, 'a_blouse')          # epaule bouffante
        box(m, a, s, ax - 0.95, 20.4, -1.1, 2.2, 0.5, 2.2, 'a_col')
        box(m, f, s, ax - 0.5, 14.6, -0.72, 1.45, 4.6, 1.45, 'a_blouse')
        box(m, f, s, ax - 0.6, 14.5, -0.82, 1.65, 0.6, 1.65, 'a_col')
        box(m, f, s, ax - 0.7, 14.0, -0.92, 1.85, 0.5, 1.85, 'a_lace')
        box(m, mn, s, ax - 0.4, 12.9, -0.62, 1.3, 1.8, 1.3, 'a_skin')
        m.mirror_group(None)

    # ---- longs cheveux auburn ondules : raie sur le cote, vagues sur les epaules, cascade jusqu'a la taille
    m.cube(h, [-2.5, 30.5, -2.65], [5.0, 1.3, 4.9], 'a_hair')
    m.cube(h, [-2.32, 26.7, -1.0], [4.64, 4.75, 3.05], 'a_hair')                # sous-couche : pas de peau entre les meches
    m.cube(h, [-2.55, 26.4, 0.4], [5.1, 5.0, 2.25], 'a_hair')
    m.cube(h, [-2.5, 30.25, -2.75], [3.3, 0.75, 0.45], 'a_hair', pivot=[-0.8, 30.6, -2.5], rotation=[0, 0, -5])
    m.cube(h, [0.4, 30.4, -2.7], [2.1, 0.6, 0.45], 'a_hair')
    boucle(m, h, (-1.6, 31.2, -1.4), 0.95, 'a_hair', rot=(0, 0, 25))           # volume de la raie
    for s in (1, -1):
        box(m, h, s, 2.1, 26.0, -2.4, 0.6, 5.0, 2.9, 'a_hair')
        boucle(m, h, P(s, 2.6, 27.0, -0.6), 0.9, 'a_hair', allonge=1.3)         # volume sur les oreilles
    # vagues de devant, sur les epaules et la poitrine (sur le torse, pour suivre le buste)
    for s in (1, -1):
        box(m, t, s, 1.7, 22.2, -1.95, 1.3, 3.8, 1.2, 'a_hair')
        boucle(m, t, P(s, 2.55, 21.4, -1.5), 0.7, 'a_hair', allonge=1.2)
        box(m, t, s, 2.0, 18.4, -1.9, 1.0, 2.6, 0.9, 'a_hair', pivot=P(s, 2.5, 21.0, -1.5), rotation=[-6, 0, s * 8])
        boucle(m, t, P(s, 2.4, 18.2, -1.5), 0.55, 'a_hair', allonge=1.3)
    # cascade dans le dos : meches decalees qui finissent en boucles a la taille
    for i, x in enumerate((-2.2, -0.75, 0.75, 2.2)):
        bas = 16.2 + (i % 2) * 1.0
        m.cube(t, [x - 0.8, bas, 1.4 + (i % 2) * 0.3], [1.6, 25.6 - bas, 0.9], 'a_hair',
               pivot=[x, 25.6, 1.8], rotation=[6, 0, (i - 1.5) * 2])
        boucle(m, t, (x * 1.05, bas - 0.2, 2.2 + (i % 2) * 0.3), 0.7, 'a_hair', allonge=1.2)
    m.cube(t, [-2.7, 17.4, 2.1], [5.4, 8.2, 0.6], 'a_hair', pivot=[0, 26.0, 2.0], rotation=[8, 0, 0])

    # ---- ceinture fine a boucle de laiton, trousseau de cles et petite bourse (l'intendante du village)
    m.cube(b, [-2.4 * k, 14.6, -1.6], [4.8 * k, 0.5, 3.2], 'a_leather')
    m.cube(b, [-0.35, 14.5, -1.75], [0.7, 0.7, 0.2], 'a_gold')
    m.cube(b, [-3.0, 13.2, -0.7], [0.3, 1.4, 1.4], 'a_gold')
    for i, dz in enumerate((-0.6, 0.0, 0.6)):
        m.segment(b, [-3.1, 13.3, dz], [0, -1, 0.1 * (i - 1)], 2.0, 0.25, 0.45, 'a_silver')
    m.cube(b, [2.2, 11.6, -1.0], [1.2, 2.2, 1.6], 'a_apron')                # bourse
    m.cube(b, [2.15, 13.2, -1.05], [1.3, 0.5, 1.7], 'a_apron')
    m.cube(b, [3.3, 12.6, -0.4], [0.2, 0.6, 0.5], 'a_gold')
    return mise_a_echelle(m)
