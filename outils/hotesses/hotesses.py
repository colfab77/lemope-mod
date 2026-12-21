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

VIVES = ('a_eye', 'a_lip', 'a_brow', 'a_gem', 'a_gold', 'a_lace')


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
    m.cube(h, [-1.55, 25.7, -2.3], [3.1, 1.1, 3.2], 'a_skin')                    # menton fin
    m.cube(h, [-0.3, 27.4, -2.8], [0.6, 1.3, 0.45], 'a_skin')                    # nez
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 0.45, 28.4, -2.5, 1.35, 0.75, 0.2, 'a_eye', pivot=P(s, 1.1, 28.8, -2.5), rotation=[0, 0, s * 6])
        box(m, h, s, 0.35, 29.45, -2.52, 1.6, 0.3, 0.2, 'a_brow', pivot=P(s, 1.2, 29.6, -2.5), rotation=[0, 0, s * -7])
        m.mirror_group(None)
    m.bone('machoire', h, [0, 26.6, -1.6])
    m.cube('machoire', [-0.55, 26.75, -2.5], [1.1, 0.35, 0.2], 'a_lip')
    ax = 2.9 * k + 0.2
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, ax, 23.4, 0), [10, 0, s * -6])
        m.bone(f, a, P(s, ax + 0.3, 19.0, 0), [24, 0, s * 4])
        m.bone(mn, f, P(s, ax + 0.3, 14.6, 0))
    m.bone('arme', 'main_r', [-(ax + 0.3), 13.6, 0])
    m.bone('arme_g', 'main_l', [ax + 0.3, 13.6, 0])
    return dict(k=k, ax=ax, hx=hx)


def jupe_etages(m, etages, z_avant=None, mat='a_skirt'):
    """Jupe longue evasee : des boites de plus en plus larges vers le bas (haut, bas, demi-largeur, demi-profondeur)."""
    for (haut, bas, lx, lz) in etages:
        m.cube('bassin', [-lx, bas, -lz], [2 * lx, haut - bas, 2 * lz], mat)


# ====================================================================== maitresse de guilde
def maitresse():
    m = Model('maitresse_guilde')
    d = corps(m, 0.95)
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    # ---- jupe longue violette jusqu'au sol, tournure (bustle) a l'arriere
    jupe_etages(m, [(15.2, 12.0, 2.8, 1.95), (12.4, 9.0, 3.1, 2.25), (9.4, 6.0, 3.4, 2.5), (6.4, 3.0, 3.7, 2.75), (3.4, 0.2, 3.95, 2.95)])
    m.cube(b, [-4.05, 0.2, -3.05], [8.1, 0.6, 6.1], 'a_lace')                  # volant de dentelle au bas
    m.cube(b, [-2.6, 9.6, 1.6], [5.2, 4.8, 2.4], 'a_skirt')                    # tournure
    m.cube(b, [-2.1, 7.4, 3.6], [4.2, 4.4, 1.3], 'a_skirt')
    # sur-jupe drapee, ouverte devant (on voit la jupe de dessous, plus claire)
    for s in (1, -1):
        box(m, b, s, 1.1, 2.6, -3.15, 2.9, 12.4, 0.35, 'a_blouse', pivot=P(s, 1.1, 15.0, -3.0), rotation=[0, s * -8, 0])
        box(m, b, s, 3.95, 2.6, -2.9, 0.35, 12.4, 5.0, 'a_blouse')
        box(m, b, s, 1.0, 2.4, -3.3, 0.35, 12.6, 0.2, 'a_gold')                  # galon d'or le long de l'ouverture
    m.cube(b, [-1.1, 3.0, -3.25], [2.2, 11.6, 0.3], 'a_silver')                 # jupe de dessous (lilas)
    # ---- corset noir-violet a boutons d'or, haut col de dentelle, broche
    m.cube(t, [-2.25 * k, 15.5, -1.5], [4.5 * k, 4.6, 3.0], 'a_col')
    m.cube(b, [-2.6 * k, 14.6, -1.65], [5.2 * k, 1.0, 3.3], 'a_col')           # ceinture
    m.cube(t, [-0.5, 15.2, -1.75], [1.0, 1.0, 0.3], 'a_col', pivot=[0, 15.7, -1.6], rotation=[0, 0, 45])  # pointe
    for y in (16.4, 17.6, 18.8, 20.0, 21.2):
        m.cube(t, [-0.25, y, -2.2 if y > 19.5 else -1.75], [0.5, 0.5, 0.3], 'a_gold')
    m.cube(t, [-1.6, 22.0, -1.9], [3.2, 1.3, 0.4], 'a_lace')                   # jabot de dentelle
    m.cube('cou', [-1.15, 24.0, -1.25], [2.3, 2.1, 2.3], 'a_lace')              # haut col
    m.cube('cou', [-0.45, 24.5, -1.5], [0.9, 0.9, 0.35], 'a_gem')               # broche d'amethyste
    m.cube('cou', [-0.6, 24.35, -1.42], [1.2, 1.2, 0.2], 'a_gold')
    # chaine de montre a gousset
    m.polyline(b, [[-2.2, 14.9, -1.75], [-1.4, 14.1, -1.85], [-0.4, 14.5, -1.85]], 0.2, 0.2, 'a_gold')
    # ---- manches gigot (bouffantes en haut, serrees en bas), gants violets, poignets de dentelle
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.mirror_group('bras')
        box(m, a, s, ax - 0.75, 18.8, -0.85, 1.7, 5.0, 1.7, 'a_blouse')
        box(m, a, s, ax - 1.35, 20.4, -1.5, 3.0, 3.9, 3.0, 'a_blouse')          # gigot
        box(m, a, s, ax - 1.45, 22.4, -1.6, 3.2, 1.0, 3.2, 'a_blouse')
        box(m, f, s, ax - 0.5, 14.8, -0.75, 1.5, 4.5, 1.5, 'a_blouse')
        box(m, f, s, ax - 0.7, 14.5, -0.95, 1.9, 1.0, 1.9, 'a_lace')
        box(m, mn, s, ax - 0.45, 12.8, -0.7, 1.4, 1.9, 1.4, 'a_col')            # gant
        m.mirror_group(None)
    # ---- cheveux noirs releves, gros chignon bas, deux boucles sur les tempes
    m.cube(h, [-2.45, 30.6, -2.55], [4.9, 1.1, 4.7], 'a_hair')
    m.cube(h, [-2.5, 27.0, 0.3], [5.0, 4.4, 1.9], 'a_hair')
    m.cube(h, [-2.5, 30.0, -2.7], [5.0, 0.9, 0.5], 'a_hair', pivot=[0, 30.4, -2.5], rotation=[0, 0, 5])
    for s in (1, -1):
        box(m, h, s, 1.4, 29.4, -2.65, 1.2, 2.0, 0.45, 'a_hair')               # bandeaux sur les tempes
    for s in (1, -1):
        box(m, h, s, 2.1, 27.9, -2.55, 0.5, 3.2, 2.95, 'a_hair')
        m.segment(h, P(s, 2.3, 28.2, -2.3), [s * 0.1, -1, -0.15], 2.4, 0.55, 0.55, 'a_hair')
        box(m, h, s, 2.45, 26.3, -0.6, 0.3, 0.9, 0.3, 'a_gem')                   # pendants d'amethyste
    m.cube(h, [-1.9, 26.6, 1.9], [3.8, 3.2, 2.2], 'a_hair', pivot=[0, 28.2, 2.6], rotation=[12, 0, 0])  # chignon
    m.cube(h, [-1.4, 27.1, 3.6], [2.8, 2.2, 0.9], 'a_hair', pivot=[0, 28.2, 2.6], rotation=[12, 0, 0])
    m.cube(h, [-2.0, 28.4, 2.0], [4.0, 0.4, 2.0], 'a_gold', pivot=[0, 28.2, 2.6], rotation=[12, 0, 0])   # epingle
    # ---- petit haut-de-forme incline sur le cote droit, ruban, plume, voilette
    m.bone('chapeau', h, [-0.8, 31.6, -0.4], [0, -10, 14])
    c = 'chapeau'
    m.cube(c, [-2.9, 31.5, -2.3], [3.8, 0.35, 3.8], 'a_col')                    # bord
    m.cube(c, [-2.4, 31.8, -1.8], [2.8, 2.6, 2.8], 'a_col')                     # calotte
    m.cube(c, [-2.5, 31.85, -1.9], [3.0, 0.7, 3.0], 'a_blouse')                 # ruban violet
    m.cube(c, [-0.3, 32.0, -2.05], [0.6, 0.6, 0.3], 'a_gem')                    # agrafe
    m.horn(c, [-2.6, 32.3, 0.0], [-0.45, 1, 0.55], 4.6, 0.7, 'a_silver', parts=3)  # plume
    m.cube(c, [-3.0, 29.2, -2.45], [3.4, 2.3, 0.12], 'a_lace')                  # voilette
    # ---- registre de la guilde, tenu au bras gauche
    g = 'arme_g'
    x0 = ax + 0.3
    m.cube(g, [x0 - 0.6, 11.2, -1.0], [1.2, 3.6, 2.8], 'a_leather')
    m.cube(g, [x0 - 0.45, 11.35, -0.95], [0.9, 3.3, 2.7], 'a_page')
    m.cube(g, [x0 - 0.65, 12.6, -0.4], [1.3, 0.8, 0.8], 'a_gold')               # fermoir
    m.by_name['arme_g'].rotation = [0, 0, 0]
    return chanfrein(m, sauf=VIVES)


# ====================================================================== Veloria
def veloria():
    m = Model('veloria')
    d = corps(m, 0.93)
    k, ax = d['k'], d['ax']
    t, b, h = 'torse', 'bassin', 'tete'
    # ---- robe bordeaux : longue jupe evasee jusqu'aux chevilles (on voit les escarpins)
    jupe_etages(m, [(15.2, 12.2, 2.6, 1.85), (12.6, 9.4, 2.9, 2.1), (9.8, 6.6, 3.2, 2.35), (7.0, 3.8, 3.5, 2.6), (4.2, 1.6, 3.8, 2.85)])
    m.cube(b, [-3.85, 1.5, -2.9], [7.7, 0.4, 5.8], 'a_col')                    # ourlet un peu plus sombre
    # taille en pointe (corsage) et decollete en V
    m.cube(b, [-0.55, 14.2, -1.6], [1.1, 1.1, 0.3], 'a_blouse', pivot=[0, 14.8, -1.45], rotation=[0, 0, 45])
    m.cube(t, [-2.15 * k, 15.6, -1.45], [4.3 * k, 0.35, 2.9], 'a_col')         # couture de taille
    for s in (1, -1):
        box(m, t, s, 0.0, 21.0, -2.12, 0.9, 3.0, 0.15, 'a_skin', pivot=P(s, 0, 21.0, -2.1), rotation=[0, 0, s * -22])
    m.cube(t, [-0.5, 21.0, -2.14], [1.0, 2.6, 0.15], 'a_skin')
    m.cube(t, [-1.2, 22.8, -1.75], [2.4, 1.4, 0.2], 'a_skin')
    # ---- manches : epaule bouffante, manche longue ajustee
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.mirror_group('bras')
        box(m, a, s, ax - 0.7, 18.8, -0.8, 1.6, 5.0, 1.6, 'a_blouse')
        box(m, a, s, ax - 1.2, 21.0, -1.35, 2.7, 3.0, 2.7, 'a_blouse')          # epaule bouffante
        box(m, f, s, ax - 0.5, 14.6, -0.72, 1.45, 4.6, 1.45, 'a_blouse')
        box(m, f, s, ax - 0.55, 14.6, -0.78, 1.55, 0.5, 1.55, 'a_col')         # poignet
        box(m, mn, s, ax - 0.4, 12.9, -0.62, 1.3, 1.8, 1.3, 'a_skin')
        m.mirror_group(None)
    # ---- longs cheveux auburn ondules : raie sur le cote, cascade dans le dos jusqu'a la taille
    m.cube(h, [-2.45, 30.6, -2.6], [4.9, 1.1, 4.8], 'a_hair')
    m.cube(h, [-2.5, 26.4, 0.4], [5.0, 4.8, 1.9], 'a_hair')
    m.cube(h, [-2.5, 29.9, -2.75], [3.3, 1.0, 0.5], 'a_hair', pivot=[-0.8, 30.4, -2.5], rotation=[0, 0, -10])
    m.cube(h, [0.4, 30.2, -2.7], [2.1, 0.7, 0.45], 'a_hair')
    for s in (1, -1):
        box(m, h, s, 2.1, 26.4, -2.3, 0.55, 5.0, 2.8, 'a_hair')
    # cascade : grandes meches ondulees dans le dos (sur le torse, pour suivre le buste)
    for i, x in enumerate((-2.4, -0.8, 0.8)):
        m.cube(t, [x, 15.6 + (i % 2) * 0.8, 1.35], [1.6, 10.6 - (i % 2) * 0.8, 0.8], 'a_hair',
               pivot=[x + 0.8, 26.0, 1.6], rotation=[6, 0, (i - 1) * 3])
    m.cube(t, [-2.6, 17.0, 1.9], [5.2, 8.8, 0.6], 'a_hair', pivot=[0, 26.0, 2.0], rotation=[8, 0, 0])
    # meches de devant qui tombent sur les epaules et la poitrine (comme le portrait)
    for s in (1, -1):
        box(m, t, s, 1.7, 22.0, -1.95, 1.3, 4.2, 1.2, 'a_hair')
        box(m, t, s, 1.9, 19.6, -2.2, 1.2, 2.8, 1.0, 'a_hair', pivot=P(s, 2.5, 22.0, -1.7), rotation=[-6, 0, s * 8])
        box(m, t, s, 2.2, 18.0, -2.0, 0.9, 1.9, 0.8, 'a_hair', pivot=P(s, 2.6, 19.6, -1.6), rotation=[0, 0, s * -10])
    # ---- trousseau de cles a la ceinture (l'intendante du village), anneau de cuivre
    m.cube(b, [-2.35 * k, 14.7, -1.55], [4.7 * k, 0.5, 3.1], 'a_leather')     # fine ceinture
    m.cube(b, [-2.9, 13.2, -1.7], [0.3, 1.4, 1.4], 'a_gold')
    for i, dz in enumerate((-1.3, -0.6, 0.1)):
        m.segment(b, [-3.0, 13.3, dz], [0, -1, 0.1 * i], 1.8, 0.25, 0.4, 'a_silver')
    return chanfrein(m, sauf=VIVES)
