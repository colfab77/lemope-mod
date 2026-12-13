"""Aetheria, l'Automate Royale : premier compagnon du joueur (mise a jour de la guilde).

D'apres le dessin de reference (roman_brunelia/Aetheria.png) adapte au mod :
- silhouette feminine elancee, cheveux d'argent releves en deux chignons cercles de cuivre ;
- iris d'or qui s'allument, levres carmin, haut col de cuir cercle d'or (le collier Ligavox) ;
- blouse blanche a manches bouffantes, poignets de dentelle noire ;
- plastron d'engrenages de laiton et cuivre, coeur de mana bleu sous un ecrin de verre au milieu de la poitrine ;
- corset de cuir a sangles, tablier brun, longue jupe blanche bordee de dentelle noire, bottes a boucles ;
- mains de porcelaine a jointures de cuivre (on devine l'automate) ;
- deux rapieres : Grace de l'Aesthenar (lame blanche d'iridium, garde d'or) a droite,
  Fureur de l'Ilrhun (lame sombre, garde d'argent) a gauche ;
- un petit sac lévitant qui flotte derriere son epaule.

Les rapieres existent deux fois : au fourreau ('poignees', sur les hanches) et en main ('arme', 'arme_g').
Le jeu cache l'une ou l'autre selon qu'elle se bat ou non.

Meme squelette que les elfes (bassin, torse, cou, tete, machoire, bras/avbras/main, cuisse/tibia/pied, arme, arme_g)
pour partager leurs animations ; en plus : 'gaines', 'poignees', 'sac'.
Unites : pixels (16 = un bloc). Sol a y = 0, avant vers -Z, cote +1 = os '_l'.
"""
import math
import chemins_aetheria  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame

K = 0.94          # largeur des epaules/hanches
ECHELLE = 1.04    # un peu plus grande qu'un joueur
ARME_REPOS = -98  # lames tenues pointe en avant au repos (comme le Gardien des Ronces)

VIVES = ('a_eye', 'a_lip', 'a_brow', 'a_core', 'a_glass', 'a_rune', 'a_skin', 'a_hand', 'a_iridium', 'a_dark',
         'a_gold', 'a_lace')


def cote(s):
    return 'l' if s > 0 else 'r'


# ====================================================================== corps
def corps(m):
    k = K
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 15, 0])
    b = 'bassin'
    m.cube(b, [-2.6 * k, 13.4, -1.5], [5.2 * k, 2.8, 3.0], 'a_skirt')

    # ------------------------------------------------------------------ jambes fines, hautes bottes a boucles
    hx = 1.3 * k
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, hx, 14.6, 0))
        m.bone(t, c, P(s, hx, 8.4, 0))
        m.bone(p, t, P(s, hx, 1.2, -0.2))
        m.mirror_group('jambe')
        box(m, c, s, hx - 1.15, 8.2, -1.2, 2.3, 6.8, 2.4, 'a_skirt')
        box(m, t, s, hx - 1.1, 1.2, -1.15, 2.2, 7.4, 2.3, 'a_leather')
        box(m, t, s, hx - 1.25, 7.0, -1.3, 2.5, 1.2, 2.6, 'a_leather')            # revers de la botte
        for y in (2.6, 5.0):
            box(m, t, s, hx - 1.2, y, -1.25, 2.4, 0.5, 2.4, 'a_col')               # sangles
            box(m, t, s, hx + 0.7, y - 0.15, -0.6, 0.5, 0.8, 1.0, 'a_gold')        # boucles
        box(m, p, s, hx - 1.1, 0, -3.0, 2.2, 1.4, 4.0, 'a_leather')
        box(m, p, s, hx - 0.9, 0, 0.6, 1.8, 1.0, 1.0, 'a_col')                     # petit talon
        m.mirror_group(None)

    # ------------------------------------------------------------------ torse elance (blouse blanche)
    m.bone('torse', b, [0, 16, 0])
    t = 'torse'
    m.cube(t, [-2.2 * k, 15.8, -1.35], [4.4 * k, 3.6, 2.7], 'a_blouse')
    m.cube(t, [-2.9 * k, 19.2, -1.6], [5.8 * k, 4.4, 3.2], 'a_blouse')
    m.cube(t, [-3.1 * k, 23.0, -1.5], [6.2 * k, 1.4, 3.0], 'a_blouse')
    m.cube(t, [-2.2 * k, 20.0, -2.1], [4.4 * k, 2.4, 0.6], 'a_blouse')            # poitrine

    # ------------------------------------------------------------------ cou et tete
    m.bone('cou', t, [0, 24.4, -0.1])
    m.cube('cou', [-0.85, 24.0, -0.95], [1.7, 2.4, 1.7], 'a_skin')
    # haut col de cuir cercle d'or : le collier Ligavox
    m.cube('cou', [-1.2, 24.0, -1.3], [2.4, 1.8, 2.4], 'a_col')
    m.cube('cou', [-1.25, 25.0, -1.35], [2.5, 0.35, 2.5], 'a_gold')
    m.cube('cou', [-0.3, 24.7, -1.55], [0.6, 0.6, 0.3], 'a_core')              # pierre du Ligavox
    m.bone('tete', 'cou', [0, 26.0, -0.2])
    h = 'tete'
    m.cube(h, [-2.3, 26.6, -2.45], [4.6, 4.8, 4.5], 'a_skin')
    m.cube(h, [-1.6, 25.7, -2.35], [3.2, 1.1, 3.3], 'a_skin')                  # menton fin
    m.cube(h, [-0.3, 27.4, -2.85], [0.6, 1.3, 0.45], 'a_skin')                 # nez fin
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 0.45, 28.4, -2.55, 1.35, 0.75, 0.2, 'a_eye', pivot=P(s, 1.1, 28.8, -2.55), rotation=[0, 0, s * 6])
        box(m, h, s, 0.35, 29.45, -2.57, 1.6, 0.3, 0.2, 'a_brow', pivot=P(s, 1.2, 29.6, -2.55), rotation=[0, 0, s * -4])
        m.mirror_group(None)
    m.bone('machoire', h, [0, 26.6, -1.6])
    m.cube('machoire', [-0.5, 26.75, -2.55], [1.0, 0.3, 0.2], 'a_lip')

    # ------------------------------------------------------------------ cheveux d'argent releves, deux chignons
    m.cube(h, [-2.5, 30.5, -2.65], [5.0, 1.3, 4.9], 'a_hair')                 # dessus
    m.cube(h, [-2.55, 26.6, 0.4], [5.1, 4.8, 1.9], 'a_hair')                  # arriere (releves : s'arretent a la nuque)
    m.cube(h, [-1.6, 27.6, 2.1], [3.2, 2.6, 0.8], 'a_hair')                   # petit noeud de nuque
    for s in (1, -1):
        box(m, h, s, 2.15, 27.6, -2.4, 0.5, 3.4, 2.9, 'a_hair')               # cotes (couvrent les oreilles)
        # meche bouclee qui encadre le visage
        m.segment(h, P(s, 2.3, 28.4, -2.5), [s * 0.15, -1, -0.1], 2.6, 0.6, 0.6, 'a_hair')
        # boucle d'oreille de cuivre (anneau)
        box(m, h, s, 2.55, 26.2, -0.7, 0.3, 1.1, 0.9, 'a_copper')
    # meche de cote balayee sur le front (comme le dessin)
    m.cube(h, [-2.45, 30.0, -2.8], [3.6, 0.9, 0.5], 'a_hair', pivot=[0, 30.4, -2.6], rotation=[0, 0, -8])
    m.cube(h, [0.6, 30.3, -2.75], [1.8, 0.6, 0.4], 'a_hair')
    # chignons : gros macarons ronds en haut des tempes, cercles de cuivre, petit rouage
    for s in (1, -1):
        cx, cy, cz = s * 2.3, 31.6, 0.2
        m.cube(h, [cx - 1.6, cy - 1.6, cz - 1.6], [3.2, 3.2, 3.2], 'a_hair', pivot=[cx, cy, cz], rotation=[0, s * 20, s * -14])
        m.cube(h, [cx - 1.25, cy - 1.95, cz - 1.25], [2.5, 3.9, 2.5], 'a_hair', pivot=[cx, cy, cz], rotation=[0, s * 20, s * -14])
        m.cube(h, [cx - 1.25, cy - 1.25, cz - 1.95], [2.5, 2.5, 3.9], 'a_hair', pivot=[cx, cy, cz], rotation=[0, s * 20, s * -14])
        # anneau de cuivre autour du chignon
        m.cube(h, [cx - 1.75, cy - 0.5, cz - 1.75], [3.5, 1.0, 3.5], 'a_copper', pivot=[cx, cy, cz], rotation=[0, s * 20, s * -14])
        # rouage de laiton sur le cote exterieur
        box(m, h, s, 3.9, cy - 0.9, cz - 0.9, 0.3, 1.8, 1.8, 'a_gear', pivot=[cx, cy, cz], rotation=[0, 0, s * -14])

    # ------------------------------------------------------------------ bras fins, manches bouffantes, poignets de dentelle
    ax = 3.0 * k + 0.2
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, ax, 23.4, 0), [14, 0, s * -8])
        m.bone(f, a, P(s, ax + 0.3, 19.0, 0), [34, 0, s * 4])
        m.bone(mn, f, P(s, ax + 0.3, 14.6, 0))
        m.mirror_group('bras')
        box(m, a, s, ax - 0.75, 18.8, -0.9, 1.8, 5.0, 1.8, 'a_blouse')
        box(m, a, s, ax - 1.3, 20.6, -1.45, 2.9, 3.6, 2.9, 'a_blouse')          # manche bouffante
        box(m, a, s, ax - 1.15, 20.3, -1.3, 2.6, 0.5, 2.6, 'a_blouse')
        box(m, f, s, ax - 0.5, 14.6, -0.8, 1.6, 4.6, 1.6, 'a_blouse')
        box(m, f, s, ax - 0.75, 14.4, -1.05, 2.1, 2.6, 2.1, 'a_lace')           # poignet de dentelle noire
        box(m, f, s, ax - 0.6, 18.4, -0.9, 1.8, 0.8, 1.8, 'a_copper')           # rotule du coude
        box(m, mn, s, ax - 0.45, 12.8, -0.75, 1.5, 2.0, 1.5, 'a_hand')
        m.mirror_group(None)
    m.bone('arme', 'main_r', [-(ax + 0.3), 13.6, 0])
    m.bone('arme_g', 'main_l', [ax + 0.3, 13.6, 0])
    return dict(k=k, ax=ax, hx=hx)


# ====================================================================== tenue
def jupe(m, haut, bas, larg, mat, z0, z1, ep=0.35):
    b = 'bassin'
    H = haut - bas
    m.cube(b, [-larg / 2, bas, z0 - ep], [larg, H, ep], mat)
    m.cube(b, [-larg / 2 - 0.1, bas, z1], [larg + 0.2, H, ep], mat)
    for s in (1, -1):
        box(m, b, s, larg / 2, bas + 0.2, z0, ep, H - 0.2, z1 - z0, mat)
    # dentelle noire le long de l'ouverture avant et sur les cotes (comme le dessin)
    for s in (1, -1):
        box(m, b, s, larg / 2 - 1.3, bas, z0 - ep - 0.12, 1.3, H, 0.12, 'a_lace')
        box(m, b, s, larg / 2 + ep, bas + 0.2, z0 + 0.2, 0.12, H - 0.2, 1.6, 'a_lace')


def tenue(m, d):
    k, ax = d['k'], d['ax']
    t, b = 'torse', 'bassin'
    # longue jupe blanche evasee en trois etages
    larg = 5.2 * k
    jupe(m, 15.0, 8.0, larg, 'a_skirt', -1.8, 1.8)
    jupe(m, 8.4, 3.8, larg + 0.8, 'a_skirt', -2.2, 2.2)
    jupe(m, 4.2, 0.3, larg + 1.7, 'a_skirt', -2.6, 2.6)
    # tablier brun : large en haut, arrondi en bas
    m.cube(b, [-1.9, 7.2, -2.45], [3.8, 7.6, 0.3], 'a_apron')
    m.cube(b, [-1.4, 6.4, -2.48], [2.8, 1.0, 0.3], 'a_apron')
    # corset de cuir sous la poitrine, sangles, boucles d'or
    m.cube(t, [-2.45 * k, 15.6, -1.6], [4.9 * k, 3.9, 3.2], 'a_leather')
    m.cube(b, [-2.75 * k, 14.6, -1.75], [5.5 * k, 1.1, 3.5], 'a_leather')      # ceinture
    for y in (16.4, 18.0):
        m.cube(t, [-2.55 * k, y, -1.7], [5.1 * k, 0.4, 3.4], 'a_col')
        for s in (1, -1):
            box(m, t, s, 1.2, y - 0.15, -1.85, 0.6, 0.7, 0.2, 'a_gold')
    # bretelles de cuir par-dessus les epaules
    for s in (1, -1):
        box(m, t, s, 1.3, 19.2, -2.25, 0.7, 4.5, 0.3, 'a_leather')
        box(m, t, s, 1.3, 19.2, 1.6, 0.7, 4.5, 0.3, 'a_leather')
        box(m, t, s, 1.3, 23.6, -1.9, 0.7, 0.3, 3.8, 'a_leather')
    # plastron d'engrenages et coeur de mana sous verre
    m.cube(t, [-2.0 * k, 18.6, -2.55], [4.0 * k, 4.8, 0.5], 'a_gear')
    m.cube(t, [-1.4 * k, 17.6, -2.4], [2.8 * k, 1.2, 0.4], 'a_gear')           # pointe vers la taille
    m.cube(t, [-0.95, 20.15, -2.85], [1.9, 1.9, 0.4], 'a_glass')              # ecrin de verre
    m.cube(t, [-0.55, 20.55, -3.1], [1.1, 1.1, 0.4], 'a_core')                # coeur de mana
    for s in (1, -1):
        box(m, t, s, 1.05, 19.0, -2.8, 0.35, 0.35, 0.3, 'a_rune')               # petites gemmes allumees
    # epaulettes de cuivre discretes sur les manches
    for s in (1, -1):
        box(m, 'bras_' + cote(s), s, ax - 1.0, 23.2, -1.2, 2.3, 0.5, 2.4, 'a_copper')


def rapiere(m, bone, x0, lame_mat, garde_mat):
    """Rapiere tenue en main : poignee de fil d'or, garde a coquille et branches, lame tres fine (vers +Y)."""
    m.cube(bone, [x0 - 0.3, 12.4, -0.3], [0.6, 2.4, 0.6], garde_mat)                  # fusee
    m.cube(bone, [x0 - 0.45, 11.7, -0.45], [0.9, 0.8, 0.9], garde_mat)                # pommeau
    m.cube(bone, [x0 - 0.9, 14.8, -0.9], [1.8, 0.45, 1.8], garde_mat)                 # coquille
    m.cube(bone, [x0 - 1.8, 14.9, -0.2], [3.6, 0.35, 0.4], garde_mat)                 # quillons
    m.polyline(bone, [[x0, 14.9, -0.9], [x0, 13.8, -1.4], [x0, 12.2, -1.0], [x0, 11.9, -0.4]], 0.25, 0.25, garde_mat)
    m.cube(bone, [x0 - 0.2, 15.2, -0.32], [0.4, 15.0, 0.64], lame_mat)                # lame
    m.horn(bone, [x0, 30.0, 0], [0, 1, 0], 1.4, 0.4, lame_mat, parts=2)                # pointe


def poignee_fourreau(m, s, x, lame_garde):
    """Poignee qui depasse du fourreau, sur la hanche (os 'poignees')."""
    g = 'poignees'
    base = P(s, x, 15.4, -1.2)
    m.segment(g, base, [s * 0.15, 0.9, -0.38], 2.6, 0.55, 0.55, lame_garde)
    m.cube(g, [base[0] - 0.85, base[1] - 0.25, base[2] - 0.85], [1.7, 0.4, 1.7], lame_garde)


def armes(m, d):
    ax = d['ax']
    # fourreaux de cuir a bouts d'or, inclines vers l'arriere, sur les deux hanches
    m.bone('gaines', 'bassin', [0, 15, 0])
    m.bone('poignees', 'bassin', [0, 15, 0])
    for s, gm in ((1, 'a_silver'), (-1, 'a_gold')):
        x = 3.3
        st = P(s, x, 15.0, -0.6)
        _, fin = m.segment('gaines', st, [s * 0.08, -1, 0.42], 11.5, 0.7, 1.0, 'a_col')
        m.cube('gaines', [fin[0] - 0.4, fin[1] - 0.4, fin[2] - 0.4], [0.8, 0.8, 0.8], gm)
        m.cube('gaines', [st[0] - 0.5, st[1] - 0.6, st[2] - 0.6], [1.0, 1.0, 1.2], gm)
        poignee_fourreau(m, s, x, gm)
    # rapieres en main
    rapiere(m, 'arme', -(ax + 0.3), 'a_iridium', 'a_gold')
    rapiere(m, 'arme_g', ax + 0.3, 'a_dark', 'a_silver')
    m.by_name['arme'].rotation = [ARME_REPOS, 0, 0]
    m.by_name['arme_g'].rotation = [ARME_REPOS, 0, 0]


def sac(m):
    """Sac magique lévitant : flotte derriere l'epaule droite, fermoirs de cuivre, rune d'or allumee."""
    m.bone('sac', 'torse', [-5.2, 25.0, 3.0], [8, -20, 6])
    x, y, z = -5.2, 25.0, 3.0
    m.cube('sac', [x - 1.6, y - 1.3, z - 0.9], [3.2, 2.6, 1.8], 'a_leather')
    m.cube('sac', [x - 1.7, y + 0.5, z - 1.0], [3.4, 1.0, 2.0], 'a_col')            # rabat
    m.cube('sac', [x - 0.5, y - 0.2, z - 1.1], [1.0, 1.0, 0.3], 'a_rune')           # fermoir a rune
    m.cube('sac', [x - 1.75, y - 0.9, z - 0.3], [0.3, 1.6, 0.6], 'a_copper')
    m.cube('sac', [x + 1.45, y - 0.9, z - 0.3], [0.3, 1.6, 0.6], 'a_copper')
    m.cube('sac', [x - 0.3, y - 2.0, z - 0.3], [0.6, 0.5, 0.6], 'a_glass')          # petite pierre de levitation
    # loupe d'examen accrochee au cote
    m.segment('sac', [x + 1.7, y, z], [0.3, -1, 0], 1.0, 0.2, 0.2, 'a_gold')
    m.cube('sac', [x + 1.6, y - 1.9, z - 0.55], [0.3, 1.1, 1.1], 'a_glass')


def armure(m, d):
    """Tenue 'dame de cuivre' (dessin « Aetheria armure ») : armure de laiton ciselee par-dessus la tenue.
    Tout est sur des os 'armure_*' que le jeu cache pour les deux autres tenues."""
    k, ax, hx = d['k'], d['ax'], d['hx']
    m.bone('armure_torse', 'torse', [0, 16, 0])
    t = 'armure_torse'
    # cuirasse : plaques laterales de poitrine (le plastron d'engrenages et le coeur restent visibles au milieu)
    for s in (1, -1):
        box(m, t, s, 1.75, 18.2, -2.45, 1.2, 5.2, 0.5, 'a_plate')
        box(m, t, s, 2.6, 18.6, -1.9, 0.45, 4.6, 3.4, 'a_plate')
    m.cube(t, [-2.45 * k, 15.4, -2.25], [4.9 * k, 2.6, 0.5], 'a_plate')            # ventriere
    m.cube(t, [-0.5, 14.9, -2.35], [1.0, 0.9, 0.5], 'a_plate', pivot=[0, 15.3, -2.1], rotation=[0, 0, 45])
    m.cube(t, [-2.8 * k, 16.0, 1.45], [5.6 * k, 7.6, 0.5], 'a_plate')               # dossiere
    # gorgerin haut et tubes roses (comme le dessin)
    m.cube(t, [-1.9, 23.4, -1.95], [3.8, 1.3, 3.8], 'a_plate')
    for s in (1, -1):
        m.polyline(t, [P(s, 0.9, 23.9, -2.0), P(s, 1.5, 22.8, -2.6), P(s, 1.2, 21.6, -2.9), P(s, 0.6, 21.1, -2.9)], 0.35, 0.35, 'a_tube')
    # epaulieres en trois etages, deux pointes, medaillon rose
    for s in (1, -1):
        a = 'armure_bras_' + cote(s)
        m.bone(a, 'bras_' + cote(s), P(s, ax, 23.4, 0), [0, 0, 0])
        piv = P(s, ax, 23.4, 0)
        box(m, a, s, ax - 1.7, 22.6, -2.0, 3.6, 1.9, 4.0, 'a_plate', pivot=piv, rotation=[0, 0, s * -12])
        box(m, a, s, ax - 1.2, 21.1, -1.85, 3.4, 1.5, 3.7, 'a_plate', pivot=piv, rotation=[0, 0, s * -20])
        box(m, a, s, ax - 0.8, 19.8, -1.7, 3.0, 1.3, 3.4, 'a_plate', pivot=piv, rotation=[0, 0, s * -26])
        box(m, a, s, ax + 1.75, 22.1, -0.6, 0.35, 1.2, 1.2, 'a_gem', pivot=piv, rotation=[0, 0, s * -12])
        for z in (-1.0, 0.9):
            m.horn(a, P(s, ax + 0.2, 24.3, z), [s * 0.35, 1, 0.05], 1.8, 0.55, 'a_plate', parts=2)
        f = 'armure_avbras_' + cote(s)
        m.bone(f, 'avbras_' + cote(s), P(s, ax + 0.3, 19.0, 0))
        box(m, f, s, ax - 0.85, 14.7, -1.2, 2.3, 3.4, 2.4, 'a_plate')               # canon d'avant-bras
        box(m, f, s, ax - 0.75, 17.8, -1.25, 2.1, 1.5, 2.2, 'a_plate')              # coudiere
        box(m, f, s, ax + 1.4, 18.1, -0.5, 0.3, 0.9, 0.9, 'a_gem')
    # tassettes : trois lames de chaque cote, puis grands panneaux pres de l'ourlet
    m.bone('armure_bassin', 'bassin', [0, 15, 0])
    b = 'armure_bassin'
    for s in (1, -1):
        for i in range(3):
            y = 12.2 - i * 2.3
            x0 = 1.2 + i * 0.25
            larg = 2.3 + i * 0.35
            box(m, b, s, x0, y, -2.6 - i * 0.3, larg, 2.9, 0.45, 'a_plate')
            box(m, b, s, x0 + larg - 0.45, y, -2.6 - i * 0.3, 0.45, 2.9, 3.0 + i * 0.4, 'a_plate')
        box(m, b, s, 2.5, 0.5, -3.2, 1.7, 3.6, 0.45, 'a_plate')
        box(m, b, s, 3.95, 0.5, -3.2, 0.45, 3.6, 2.2, 'a_plate')
    # jambieres et solerets (sous la jupe, on voit surtout les pieds)
    for s in (1, -1):
        tb = 'armure_tibia_' + cote(s)
        m.bone(tb, 'tibia_' + cote(s), P(s, hx, 8.4, 0))
        box(m, tb, s, hx - 1.3, 2.2, -1.55, 2.6, 4.6, 0.5, 'a_plate')
        box(m, tb, s, hx - 1.0, 6.4, -1.7, 2.0, 1.6, 0.5, 'a_plate')
        pd = 'armure_pied_' + cote(s)
        m.bone(pd, 'pied_' + cote(s), P(s, hx, 1.2, -0.2))
        box(m, pd, s, hx - 1.05, 0.9, -3.05, 2.1, 0.8, 2.6, 'a_plate')
        box(m, pd, s, hx - 1.2, 1.3, -1.4, 2.4, 1.4, 2.6, 'a_plate')


def build():
    m = Model('aetheria')
    d = corps(m)
    tenue(m, d)
    armes(m, d)
    sac(m)
    armure(m, d)
    if ECHELLE != 1.0:
        for bn in m.bones:
            bn.pivot = [x * ECHELLE for x in bn.pivot]
            for c in bn.cubes:
                c.origin = [x * ECHELLE for x in c.origin]
                c.size = [x * ECHELLE for x in c.size]
                if c.pivot:
                    c.pivot = [x * ECHELLE for x in c.pivot]
    return chanfrein(m, sauf=VIVES)
