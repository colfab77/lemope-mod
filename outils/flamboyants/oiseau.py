"""Le peuple des Flamboyants : oiseaux de feu danseurs (cardinal rouge, coq-de-roche, oiseaux de paradis).

Une troupe de bal nomade, flamenco et carnaval italien : robes a volants et a traine, chales a franges,
mantilles de dentelle noire, boleros brodes d'or, masques venitiens. Grands, fins, cambres, la poitrine en avant ;
de tres longues rectrices qui trainent et ondulent derriere eux.

Un meme squelette (memes noms d'os que les fennecs, rats et felins, pour partager les animations) :
- 'oreille_l/r' : les plumes de huppe laterales (elles fremissent comme des oreilles) ;
- 'machoire' : la mandibule du bec ; 'queue1..3' : les rectrices.

Unites : pixels (16 = un bloc), dessine a l'echelle « fennec » puis agrandi (ECHELLE).
Sol a y = 0, avant vers -Z, cote +1 = os '_l'.
"""
import math
import chemins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, fuseau, ovoide
import matieres_flamboyants as MV

# ------------------------------------------------------------------ castes
#   espece, echelle, cambrure (deg, > 0 = poitrine en avant), bec (longueur, epaisseur), queue (longueur), nom
CASTES = {
    'danseuse': ('cardinal', 1.42, 6, (2.6, 2.4), 1.0, 'Danseuse de Braise (cardinal rouge)'),
    'duelliste': ('coq', 1.46, 4, (1.6, 1.6), 0.8, 'Duelliste Coq-de-Roche'),
    'musicien': ('parotia', 1.40, 2, (2.4, 1.2), 0.7, 'Ménestrel aux Six Brins (paradisier)'),
    'voltigeuse': ('astrapie', 1.40, 5, (2.6, 1.1), 2.6, 'Voltigeuse aux Rubans (astrapie)'),
    'charmeuse': ('superbe', 1.44, 3, (2.4, 1.2), 0.9, 'Charmeuse Masquée (paradisier superbe)'),
    'diva': ('paradisier', 1.62, 7, (2.6, 1.3), 1.5, 'La Diva Écarlate (paradisier rouge)'),
}
CLASSES = list(CASTES)

# ------------------------------------------------------------------ plumages : 4 par caste
ROUGE_NOIR = {'pois': (24, 18, 22), 'bord': (24, 18, 22), 'ocelle': (30, 18, 22)}
PLUMAGES = {
    'danseuse': [
        dict(ROUGE_NOIR, nom='écarlate', pois=(250, 236, 214), v_frange=(24, 18, 22), v_bec=(232, 84, 60)),
        dict(ROUGE_NOIR, nom='carmin', v_plume=(170, 16, 44), v_plume2=(110, 10, 34), v_plume3=(206, 50, 70), v_huppe=(184, 20, 50),
             v_remige=(120, 12, 36), v_rectrice=(140, 14, 40), v_volant=(150, 12, 50), v_tissu=(150, 12, 44)),
        dict(nom='grenat', pois=(250, 230, 210), bord=(250, 230, 210), ocelle=(250, 200, 120), v_plume=(130, 20, 28),
             v_plume2=(80, 12, 18), v_plume3=(170, 50, 46), v_huppe=(150, 24, 30), v_remige=(90, 14, 20), v_rectrice=(110, 16, 24),
             v_volant=(40, 20, 26), v_volant2=(130, 16, 26), v_tissu=(40, 20, 26), v_frange=(220, 40, 40)),
        dict(nom='corail', pois=(255, 236, 200), bord=(180, 20, 30), ocelle=(120, 20, 20), v_plume=(236, 84, 60),
             v_plume2=(190, 50, 40), v_plume3=(252, 140, 100), v_huppe=(240, 96, 64), v_remige=(200, 56, 40), v_rectrice=(220, 70, 48),
             v_volant=(240, 120, 60), v_tissu=(220, 60, 40), v_frange=(255, 236, 200), v_bec=(250, 140, 80)),
    ],
    'duelliste': [
        dict(nom='orange', pois=None, bord=(232, 182, 70), ocelle=(26, 20, 22), v_plume=(250, 118, 20), v_plume2=(210, 84, 10),
             v_plume3=(255, 160, 60), v_huppe=(255, 128, 24), v_remige=(26, 22, 24), v_rectrice=(30, 24, 26), v_rectrice2=(240, 236, 226),
             v_bec=(240, 200, 80), v_tissu=(200, 20, 60), v_tissu2=(26, 20, 24), v_satin=(232, 182, 70), v_volant=(200, 20, 60)),
        dict(nom='mandarine', pois=None, bord=(232, 182, 70), ocelle=(26, 20, 22), v_plume=(255, 92, 30), v_plume2=(214, 60, 18),
             v_plume3=(255, 140, 70), v_huppe=(255, 100, 36), v_remige=(26, 22, 24), v_rectrice=(30, 24, 26), v_rectrice2=(240, 236, 226),
             v_bec=(240, 200, 80), v_tissu=(30, 60, 120), v_tissu2=(26, 20, 24), v_satin=(232, 182, 70), v_volant=(30, 60, 120)),
        dict(nom='safran', pois=None, bord=(200, 30, 40), ocelle=(26, 20, 22), v_plume=(255, 170, 30), v_plume2=(230, 128, 16),
             v_plume3=(255, 206, 90), v_huppe=(255, 176, 36), v_remige=(26, 22, 24), v_rectrice=(30, 24, 26), v_rectrice2=(240, 236, 226),
             v_bec=(240, 220, 120), v_tissu=(160, 14, 30), v_tissu2=(26, 20, 24), v_satin=(232, 182, 70), v_volant=(160, 14, 30)),
        dict(nom='cuivre', pois=None, bord=(232, 182, 70), ocelle=(26, 20, 22), v_plume=(200, 90, 40), v_plume2=(150, 60, 26),
             v_plume3=(230, 130, 70), v_huppe=(214, 98, 44), v_remige=(26, 22, 24), v_rectrice=(30, 24, 26), v_rectrice2=(240, 236, 226),
             v_bec=(230, 190, 90), v_tissu=(20, 90, 70), v_tissu2=(26, 20, 24), v_satin=(232, 182, 70), v_volant=(20, 90, 70)),
    ],
    'musicien': [
        dict(nom='jais et or', pois=None, bord=(232, 182, 70), v_plume=(30, 26, 30), v_plume2=(16, 14, 18), v_plume3=(44, 38, 44),
             v_masque=(14, 12, 14), v_huppe=(250, 240, 230), v_remige=(22, 18, 22), v_rectrice=(26, 22, 26), v_bec=(34, 30, 34),
             v_bec2=(34, 30, 34), v_iris=(240, 200, 60), v_tissu=(200, 30, 30), v_volant=(24, 20, 24), v_disque=(60, 210, 190), v_oeil=(80, 200, 255)),
        dict(nom='jais et émeraude', pois=None, bord=(232, 182, 70), v_plume=(30, 26, 30), v_plume2=(16, 14, 18), v_plume3=(44, 38, 44),
             v_masque=(14, 12, 14), v_huppe=(250, 240, 230), v_remige=(22, 18, 22), v_rectrice=(26, 22, 26), v_bec=(34, 30, 34),
             v_bec2=(34, 30, 34), v_iris=(40, 220, 120), v_tissu=(170, 20, 40), v_volant=(24, 20, 24), v_disque=(80, 230, 110), v_oeil=(80, 200, 255)),
        dict(nom='jais et saphir', pois=None, bord=(232, 182, 70), v_plume=(30, 26, 30), v_plume2=(16, 14, 18), v_plume3=(44, 38, 44),
             v_masque=(14, 12, 14), v_huppe=(250, 240, 230), v_remige=(22, 18, 22), v_rectrice=(26, 22, 26), v_bec=(34, 30, 34),
             v_bec2=(34, 30, 34), v_iris=(40, 170, 250), v_tissu=(230, 120, 20), v_volant=(24, 20, 24), v_disque=(70, 170, 255), v_oeil=(80, 200, 255)),
        dict(nom='jais et rubis', pois=None, bord=(232, 182, 70), v_plume=(34, 24, 28), v_plume2=(18, 12, 16), v_plume3=(52, 34, 40),
             v_masque=(14, 12, 14), v_huppe=(250, 240, 230), v_remige=(24, 16, 20), v_rectrice=(28, 20, 24), v_bec=(34, 30, 34),
             v_bec2=(34, 30, 34), v_iris=(250, 80, 110), v_tissu=(232, 182, 70), v_volant=(24, 20, 24), v_disque=(250, 90, 110), v_oeil=(80, 200, 255)),
    ],
    'voltigeuse': [
        dict(nom='braise', pois=(255, 220, 140), bord=(255, 200, 90), ocelle=(30, 20, 24), v_plume=(36, 26, 30), v_plume2=(20, 14, 18),
             v_plume3=(200, 40, 30), v_masque=(14, 10, 12), v_huppe=(40, 220, 150), v_remige=(30, 22, 26), v_rectrice=(250, 244, 232),
             v_rectrice2=(255, 110, 30), v_iris=(40, 220, 150), v_bec=(34, 30, 34), v_bec2=(34, 30, 34), v_tissu=(220, 40, 30),
             v_volant=(240, 90, 30), v_satin=(255, 200, 80)),
        dict(nom='aurore', pois=(255, 240, 200), bord=(255, 230, 160), ocelle=(30, 20, 24), v_plume=(36, 26, 30), v_plume2=(20, 14, 18),
             v_plume3=(240, 120, 40), v_masque=(14, 10, 12), v_huppe=(60, 220, 210), v_remige=(30, 22, 26), v_rectrice=(250, 244, 232),
             v_rectrice2=(250, 180, 40), v_iris=(60, 220, 210), v_bec=(34, 30, 34), v_bec2=(34, 30, 34), v_tissu=(250, 150, 40),
             v_volant=(250, 120, 60), v_satin=(255, 220, 120)),
        dict(nom='sang', pois=None, bord=(24, 18, 22), ocelle=(30, 20, 24), v_plume=(36, 26, 30), v_plume2=(20, 14, 18),
             v_plume3=(150, 14, 24), v_masque=(14, 10, 12), v_huppe=(40, 200, 120), v_remige=(30, 22, 26), v_rectrice=(250, 244, 232),
             v_rectrice2=(180, 16, 30), v_iris=(40, 200, 120), v_bec=(34, 30, 34), v_bec2=(34, 30, 34), v_tissu=(150, 12, 28),
             v_volant=(170, 16, 30), v_satin=(232, 182, 70)),
        dict(nom='safran', pois=(160, 20, 30), bord=(160, 20, 30), ocelle=(30, 20, 24), v_plume=(36, 26, 30), v_plume2=(20, 14, 18),
             v_plume3=(250, 180, 40), v_masque=(14, 10, 12), v_huppe=(40, 220, 150), v_remige=(30, 22, 26), v_rectrice=(250, 244, 232),
             v_rectrice2=(200, 30, 30), v_iris=(40, 220, 150), v_bec=(34, 30, 34), v_bec2=(34, 30, 34), v_tissu=(250, 180, 40),
             v_volant=(250, 190, 50), v_satin=(200, 30, 30)),
    ],
    'charmeuse': [
        dict(nom='pourpre', pois=None, bord=(232, 182, 70), v_plume=(28, 22, 28), v_plume2=(14, 10, 14), v_plume3=(40, 30, 38),
             v_masque=(14, 10, 14), v_huppe=(28, 22, 28), v_remige=(22, 16, 22), v_rectrice=(26, 20, 26), v_iris=(60, 200, 240),
             v_bec=(30, 26, 30), v_bec2=(30, 26, 30), v_tissu=(170, 14, 40), v_tissu2=(22, 16, 22), v_volant=(150, 10, 36),
             v_satin=(200, 30, 60), v_gemme=(255, 80, 60), v_oeil=(255, 190, 80)),
        dict(nom='vin', pois=None, bord=(232, 182, 70), v_plume=(28, 22, 28), v_plume2=(14, 10, 14), v_plume3=(40, 30, 38),
             v_masque=(14, 10, 14), v_huppe=(28, 22, 28), v_remige=(22, 16, 22), v_rectrice=(26, 20, 26), v_iris=(60, 200, 240),
             v_bec=(30, 26, 30), v_bec2=(30, 26, 30), v_tissu=(100, 12, 34), v_tissu2=(22, 16, 22), v_volant=(90, 10, 30),
             v_satin=(150, 20, 50), v_gemme=(255, 60, 90), v_oeil=(255, 190, 80)),
        dict(nom='ambre', pois=None, bord=(232, 182, 70), v_plume=(28, 22, 28), v_plume2=(14, 10, 14), v_plume3=(40, 30, 38),
             v_masque=(14, 10, 14), v_huppe=(28, 22, 28), v_remige=(22, 16, 22), v_rectrice=(26, 20, 26), v_iris=(60, 200, 240),
             v_bec=(30, 26, 30), v_bec2=(30, 26, 30), v_tissu=(220, 120, 20), v_tissu2=(22, 16, 22), v_volant=(200, 100, 16),
             v_satin=(250, 170, 40), v_gemme=(255, 160, 40), v_oeil=(255, 190, 80)),
        dict(nom='flamme', pois=None, bord=(232, 182, 70), v_plume=(28, 22, 28), v_plume2=(14, 10, 14), v_plume3=(40, 30, 38),
             v_masque=(14, 10, 14), v_huppe=(28, 22, 28), v_remige=(22, 16, 22), v_rectrice=(26, 20, 26), v_iris=(60, 200, 240),
             v_bec=(30, 26, 30), v_bec2=(30, 26, 30), v_tissu=(230, 60, 20), v_tissu2=(22, 16, 22), v_volant=(220, 40, 20),
             v_satin=(255, 120, 30), v_gemme=(255, 110, 30), v_oeil=(255, 190, 80)),
    ],
    'diva': [
        dict(nom='rouge et or', pois=None, bord=(232, 182, 70), ocelle=(250, 220, 120), v_plume=(196, 20, 30), v_plume2=(140, 12, 22),
             v_plume3=(250, 210, 70), v_masque=(30, 120, 60), v_huppe=(250, 214, 70), v_remige=(160, 14, 26), v_rectrice=(206, 24, 34),
             v_rectrice2=(250, 140, 40), v_bec=(240, 230, 180), v_bec2=(220, 210, 160), v_tissu=(190, 16, 30), v_volant=(200, 20, 30),
             v_satin=(250, 200, 80), v_dentelle=(240, 200, 100), v_disque=(40, 200, 110), v_iris=(40, 210, 120)),
        dict(nom='sang', pois=None, bord=(24, 18, 22), ocelle=(30, 18, 22), v_plume=(150, 10, 24), v_plume2=(100, 6, 16),
             v_plume3=(240, 170, 60), v_masque=(20, 100, 50), v_huppe=(240, 180, 60), v_remige=(120, 8, 20), v_rectrice=(160, 12, 26),
             v_rectrice2=(40, 20, 24), v_bec=(240, 230, 180), v_bec2=(220, 210, 160), v_tissu=(30, 18, 22), v_volant=(140, 10, 24),
             v_satin=(150, 12, 26), v_dentelle=(26, 18, 22), v_disque=(40, 200, 110), v_iris=(40, 210, 120)),
        dict(nom='soleil', pois=None, bord=(200, 30, 30), ocelle=(200, 30, 30), v_plume=(250, 140, 20), v_plume2=(220, 90, 10),
             v_plume3=(255, 230, 100), v_masque=(30, 120, 60), v_huppe=(255, 230, 90), v_remige=(230, 100, 16), v_rectrice=(250, 160, 30),
             v_rectrice2=(220, 30, 30), v_bec=(240, 230, 180), v_bec2=(220, 210, 160), v_tissu=(220, 40, 30), v_volant=(250, 150, 30),
             v_satin=(255, 220, 110), v_dentelle=(250, 230, 160), v_disque=(40, 200, 110), v_iris=(40, 210, 120)),
        dict(nom='aurore', pois=None, bord=(232, 182, 70), ocelle=(250, 236, 200), v_plume=(240, 80, 90), v_plume2=(200, 50, 70),
             v_plume3=(255, 200, 150), v_masque=(30, 120, 60), v_huppe=(255, 214, 150), v_remige=(210, 60, 80), v_rectrice=(250, 100, 110),
             v_rectrice2=(255, 220, 160), v_bec=(240, 230, 180), v_bec2=(220, 210, 160), v_tissu=(220, 60, 90), v_volant=(250, 110, 120),
             v_satin=(255, 210, 160), v_dentelle=(255, 236, 210), v_disque=(40, 200, 110), v_iris=(40, 210, 120)),
    ],
}


QUEUE = [40, -18, -18]


def cote(s):
    return 'l' if s > 0 else 'r'


# ====================================================================== corps d'oiseau
def corps(m, esp, cambre, bec, qlong):
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 11, 1])
    b = 'bassin'
    # ventre en oeuf, plumes du croupion
    ovoide(m, b, [0, 8.6, -1.2], [0, 8.6, 3.6], 2.7, 'v_plume', n=4, ep=1.1)
    m.cube(b, [-2.2, 9.0, -1.6], [4.4, 3.8, 4.6], 'v_plume3')

    # ------------------------------------------------------------------ pattes d'echassier : cuisse en culotte de plumes,
    # tarse fin et ecailleux, trois doigts devant, un derriere
    hx = 1.6
    for s in (1, -1):
        c, t, p = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(c, b, P(s, hx, 10.4, 0.6), [-22, 0, s * -3])
        m.bone(t, c, P(s, hx + 0.1, 6.0, 0.4), [48, 0, 0])
        m.bone(p, t, P(s, hx + 0.1, 1.8, 0.6), [-26, 0, s * 3])
        m.mirror_group('jambe')
        box(m, c, s, hx - 1.3, 6.4, -1.4, 2.6, 4.4, 3.2, 'v_plume2')
        box(m, t, s, hx - 0.45, 1.6, 0.0, 0.9, 4.8, 0.9, 'v_patte')
        box(m, t, s, hx - 0.7, 5.0, -0.3, 1.4, 1.2, 1.4, 'v_plume2')
        for dx, ang in ((-0.6, -18), (0.0, 0), (0.6, 18)):
            m.segment(p, P(s, hx + 0.1 + dx * 0.5, 0.35, 0.8), [s * math.sin(math.radians(ang)), -0.05, -1], 2.4, 0.5, 0.5, 'v_patte')
        m.segment(p, P(s, hx + 0.1, 0.35, 0.8), [0, 0, 1], 1.4, 0.5, 0.5, 'v_patte')
        m.mirror_group(None)

    # ------------------------------------------------------------------ torse : poitrine bombee, taille fine
    m.bone('torse', b, [0, 12.6, 0.8], [-cambre, 0, 0])
    t = 'torse'
    m.cube(t, [-1.9, 12.0, -1.4], [3.8, 3.0, 3.6], 'v_plume')
    ovoide(m, t, [0, 14.0, 0.6], [0, 19.6, 0.6], 2.9, 'v_plume', n=4, ep=1.0)
    ovoide(m, t, [0, 14.4, -0.6], [0, 19.0, -0.6], 2.3, 'v_plume3', n=3, ep=1.0)
    m.cube(t, [-2.8, 18.0, -1.6], [5.6, 1.8, 3.8], 'v_plume')                       # epaules

    # ------------------------------------------------------------------ long cou et tete ronde
    m.bone('cou', t, [0, 19.4, -0.2], [12, 0, 0])
    fuseau(m, 'cou', [0, 18.6, -0.4], [0, 23.0, -1.0], 3.0, 2.6, 'v_plume', n=3, ep=1.0)
    m.bone('tete', 'cou', [0, 23.4, -1.2], [-12, 0, 0])
    h = 'tete'
    ovoide(m, h, [0, 24.6, 1.2], [0, 24.6, -3.8], 2.45, 'v_plume', n=4, ep=1.05)
    m.cube(h, [-1.8, 22.4, -3.2], [3.6, 1.6, 3.2], 'v_plume3')                       # gorge
    # yeux sur les cotes, sourcil
    for s in (1, -1):
        m.mirror_group('oeil')
        box(m, h, s, 2.05, 24.6, -2.6, 0.35, 0.6, 0.6, 'v_oeil')
        box(m, h, s, 1.95, 25.2, -3.0, 0.45, 0.35, 1.4, 'v_plume2')
        m.mirror_group(None)
    # bec : mandibule superieure conique, mandibule inferieure sur l'os 'machoire'
    L, E = bec
    m.horn(h, [0, 24.3, -3.6], [0, -0.32, -1], L, E, 'v_bec', bend=(0, -0.12, 0), parts=3)
    m.bone('machoire', h, [0, 23.9, -3.2])
    m.horn('machoire', [0, 23.7, -3.4], [0, -0.1, -1], L * 0.8, E * 0.75, 'v_bec2', parts=2)
    # os des plumes de huppe laterales (remplis par les kits)
    for s in (1, -1):
        m.bone('oreille_' + cote(s), h, P(s, 1.1, 25.8, -1.0), [0, 0, 0])

    # ------------------------------------------------------------------ bras fins, manches de remiges
    ax = 2.9
    for s in (1, -1):
        a, f, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(a, t, P(s, ax, 18.6, 0.2), [14, 0, s * -8])
        m.bone(f, a, P(s, ax + 0.4, 14.6, 0.2), [34, 0, s * 4])
        m.bone(mn, f, P(s, ax + 0.4, 10.8, 0.2), [0, 0, 0])
        m.mirror_group('bras')
        box(m, a, s, ax - 0.75, 14.4, -0.85, 1.7, 4.6, 1.8, 'v_plume')
        box(m, f, s, ax - 0.25, 10.8, -0.7, 1.4, 4.0, 1.5, 'v_plume')
        box(m, mn, s, ax - 0.25, 9.0, -0.75, 1.5, 1.9, 1.5, 'v_plume2')
        for i, dz in enumerate((-0.5, 0.0, 0.5)):
            m.segment(mn, P(s, ax + 0.5 + dz * 0.4, 9.2, dz - 0.1), [s * 0.1, -1, -0.1], 1.6 - abs(dz), 0.4, 0.4, 'v_plume2')
        # remiges : longues plumes qui pendent derriere le bras comme une manche ailee
        manche(m, s, f, ax + 0.45, 14.4, 0.6, 4, 4.4, 1.0)
        manche(m, s, a, ax + 0.1, 18.2, 0.8, 3, 3.6, 0.6)
        m.mirror_group(None)
    m.bone('arme', 'main_r', [-(ax + 0.4), 9.8, 0.2])
    m.bone('arme_g', 'main_l', [ax + 0.4, 9.8, 0.2])

    # ------------------------------------------------------------------ queue : trois os ; les rectrices sont posees par rectrices()
    m.bone('queue1', b, [0, 10.0, 3.4], [QUEUE[0], 0, 0])
    m.bone('queue2', 'queue1', [0, 10.0, 3.4 + 7.0 * qlong], [QUEUE[1], 0, 0])
    m.bone('queue3', 'queue2', [0, 10.0, 3.4 + 14.0 * qlong], [QUEUE[2], 0, 0])
    m.cube('queue1', [-2.0, 9.0, 2.4], [4.0, 2.2, 3.0], 'v_plume2')                   # croupion
    return dict(ax=ax, h=h, ql=qlong)


def manche(m, s, os_, x, haut, z, n, L, dL, mat='v_remige', ecart=7):
    """Remiges : plumes plates (dans le plan YZ) qui pendent derriere le bras comme une manche ailee."""
    for i in range(n):
        Li = L + i * dL
        pz = z + i * 0.9
        box(m, os_, s, x - 0.12, haut - Li - i * 0.4, pz, 0.25, Li, 1.5, mat, pivot=P(s, x, haut - i * 0.4, pz), rotation=[-(6 + i * ecart), 0, 0])


def rectrices(m, d, eventail, larg, mat='v_rectrice', bout='v_rectrice2', ouvre=1.0, tourne=False):
    """Eventail de rectrices plates : `eventail` = [(angle en degres, longueur relative), ...].
    Chaque rectrice est coupee en trois troncons (un par os) pour onduler."""
    ql = d['ql']
    seg = 7.0 * ql
    for ang, rel in eventail:
        dx = math.sin(math.radians(ang)) * ouvre
        total = 3 * seg * rel
        for k, os_ in enumerate(('queue1', 'queue2', 'queue3')):
            z0 = 3.4 + seg * k
            L = min(seg, total - seg * k)
            if L < 0.3:
                break
            x0 = dx * seg * k
            dernier = total - seg * (k + 1) < 0.3
            debout = tourne and k == 2
            m.segment(os_, [x0, 10.4 - k * 0.05, z0 - 0.2], [dx, 0, 1], L + 0.4, 0.25 if debout else larg, larg if debout else 0.25,
                      mat if (not dernier or bout is None) else bout)


# ====================================================================== pieces de costume
COIN = 45
TUTU = (-62, 62)


def volant(m, bone, y, H, lx, lz, zc, evase, mat, ep=0.3, coins=True):
    """Un volant de robe : quatre pans qui s'evasent vers le bas (et quatre coins), accroches en y."""
    a = evase
    m.cube(bone, [-lx, y - H, zc - lz - ep], [2 * lx, H, ep], mat, pivot=[0, y, zc - lz], rotation=[a, 0, 0])
    m.cube(bone, [-lx, y - H, zc + lz], [2 * lx, H, ep], mat, pivot=[0, y, zc + lz], rotation=[-a, 0, 0])
    for s in (1, -1):
        box(m, bone, s, lx, y - H, zc - lz, ep, H, 2 * lz, mat, pivot=P(s, lx, y, zc), rotation=[0, 0, s * a])
    if coins:
        c = min(lx, lz) * 1.3
        for sx in (1, -1):
            for sz in (1, -1):
                px, pz = sx * lx * 0.78, zc + sz * lz * 0.78
                m.cube(bone, [px - ep / 2, y - H, pz - c / 2], [ep, H, c], mat, pivot=[px, y, pz], rotation=[0, COIN * sx * sz, sx * a])


def robe_volants(m, y_taille, etages, lx, lz, zc=0.6, mat='v_volant', mat2=None, traine=0.0):
    """Jupe de bal : corsage en haut, puis des etages de volants de plus en plus larges.
    etages = nombre de volants ; traine > 0 : le dos s'allonge en traine (bata de cola)."""
    b = 'bassin'
    y = y_taille
    H = y_taille / etages + 0.8
    for i in range(etages):
        k = i / max(1, etages - 1)
        mm = mat if (mat2 is None or i % 2 == 0) else mat2
        volant(m, b, y, H, lx + i * 0.55, lz + i * 0.5, zc, 10 + 8 * k, mm)
        y -= H - 0.9
    if traine > 0:
        for i in range(3):
            L = traine * (1 - i * 0.2)
            m.cube(b, [-lx - 0.6 + i * 0.6, 0.15 + i * 0.25, zc + lz + 1.2 + i * 0.4], [2 * lx + 1.2 - i * 1.2, 0.3, L],
                   mat if i % 2 == 0 else (mat2 or mat))
            # festons sur le bord de la traine
            m.cube(b, [-lx - 0.6 + i * 0.6, 0.2 + i * 0.25, zc + lz + 1.2 + i * 0.4], [0.3, 1.4, L], mat2 or mat)
            m.cube(b, [lx + 0.3 - i * 0.6, 0.2 + i * 0.25, zc + lz + 1.2 + i * 0.4], [0.3, 1.4, L], mat2 or mat)


def robe_flamenca(m, y_taille, y_genou, n, lx, lz, zc=0.6, mat='v_volant', mat2=None, fourreau='v_volant', traine=0.0, evase=(22, 44)):
    """Robe de flamenca : fourreau moulant de la taille aux genoux, puis des volants qui s'evasent jusqu'au sol."""
    b = 'bassin'
    m.cube(b, [-lx, (y_taille + y_genou) / 2, zc - lz], [2 * lx, y_taille - (y_taille + y_genou) / 2, 2 * lz], fourreau)
    m.cube(b, [-lx * 0.9, y_genou - 0.4, zc - lz * 0.9], [2 * lx * 0.9, (y_taille - y_genou) / 2 + 0.6, 2 * lz * 0.9], fourreau)
    H = (y_genou + 0.6) / n + 1.0
    y = y_genou + 0.6
    for i in range(n):
        k = i / max(1, n - 1)
        mm = mat if (mat2 is None or i % 2 == 0) else mat2
        volant(m, b, y, H, lx * 0.85 + i * 0.7, lz * 0.85 + i * 0.6, zc, evase[0] + (evase[1] - evase[0]) * k, mm)
        y -= H - 1.0
    if traine > 0:
        for i in range(n):
            L = traine * (1 - i * 0.18)
            w = 2 * lx + 2.0 - i * 0.9
            m.cube(b, [-w / 2, 0.12 + i * 0.3, zc + lz + 1.0], [w, 0.3, L], mat if i % 2 == 0 else (mat2 or mat), pivot=[0, 0.3, zc + lz + 1.0],
                   rotation=[-4 - i * 2, 0, 0])


def corsage(m, mat, decollete=True):
    t = 'torse'
    m.cube(t, [-2.3, 12.0, -1.8], [4.6, 4.2, 4.0], mat)
    m.cube(t, [-2.7, 15.6, -2.4], [5.4, 2.6, 0.5], mat)
    m.cube(t, [-2.7, 15.6, 2.4], [5.4, 3.0, 0.5], mat)


def huppe_pointue(m, h, haut, mat='v_huppe', n=5):
    """Huppe de cardinal : un eventail de plumes dressees qui pointe vers l'arriere."""
    for i in range(n):
        k = i / max(1, n - 1)
        lame(m, h, [0, 25.6 + k * 0.3, -2.4 + k * 2.6], 1.6 - k * 0.4, haut * (0.75 + 0.5 * math.sin(k * math.pi)) , 0.5, mat,
             rot=(-18 - k * 34, 0, 0))
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        for i in range(2):
            lame(m, o, P(s, 1.1, 25.6, -0.6 + i * 1.2), 1.2, haut * 0.6, 0.35, mat, rot=(-40 - i * 15, 0, s * -18))


def remiges_supp(m, s, n, L, mat='v_remige'):
    """Manches tres amples : plus de remiges, plus longues (voltigeuse, diva)."""
    ax = 2.9
    f = 'avbras_' + cote(s)
    for i in range(n):
        box(m, f, s, ax + 0.6, 14.0 - i * 0.7 - L - i * 0.8, 1.2 + i * 0.8, 0.25, L + i * 0.8, 1.8, mat,
            pivot=P(s, ax + 0.6, 14.0 - i * 0.7, 1.2 + i * 0.8), rotation=[-(14 + i * 9), 0, s * 6])


def eventail(m, os_, x, y, z, R, mat='v_satin', baleines='v_or', ouvert=170, plan='x', n=9, lames=False):
    """Eventail ouvert : des lames en rayons autour d'un pivot (main)."""
    for i in range(n):
        a = -ouvert / 2 + i * ouvert / (n - 1)
        r = math.radians(a)
        if plan == 'x':
            d = [0, math.cos(r), -math.sin(r)]
        else:
            d = [math.sin(r), math.cos(r), 0]
        m.segment(os_, [x, y, z], d, R, 0.25 if plan == 'x' else 1.5, 1.5 if plan == 'x' else 0.25, mat)
        m.segment(os_, [x, y, z], d, R * 0.5, 0.35, 0.35, baleines)
        if lames:
            m.segment(os_, [x + d[0] * R, y + d[1] * R, z + d[2] * R], d, 0.9, 0.3, 0.9 if plan == 'x' else 0.3, 'v_acier')


# ====================================================================== castes
def kit_danseuse(m, d):
    """Danseuse de Braise (cardinal rouge) : masque noir autour du gros bec rouge, haute huppe pointue,
    robe flamenca a cinq volants a pois et traine courte, chale a franges noue sur les hanches,
    oeillet de braise et peigne d'or, deux eventails aux lames d'acier."""
    h, t, b = 'tete', 'torse', 'bassin'
    # masque noir du cardinal : autour du bec et sous la gorge
    m.cube(h, [-1.7, 23.0, -3.8], [3.4, 2.4, 1.0], 'v_masque')
    m.cube(h, [-1.3, 22.4, -3.4], [2.6, 0.9, 1.6], 'v_masque')
    huppe_pointue(m, h, 4.8)
    # peigne d'or (peineta) derriere la huppe et oeillet de braise
    for i in range(5):
        a_ = -50 + i * 25
        m.segment(h, [0, 25.6, 1.3], [math.sin(math.radians(a_)), math.cos(math.radians(a_)), 0.25], 2.6 - abs(i - 2) * 0.4, 0.5, 0.4, 'v_or')
    m.cube(h, [0.9, 24.4, -0.4], [1.4, 1.4, 1.4], 'v_gemme')
    # corsage ajuste, decollete, ceinture d'or
    corsage(m, 'v_tissu')
    m.cube(b, [-2.6, 11.4, -2.0], [5.2, 0.8, 5.2], 'v_or')
    robe_flamenca(m, 11.6, 4.6, 3, 2.3, 2.2, traine=7.0, mat='v_volant', fourreau='v_tissu')
    # chale a franges noue en biais sur la hanche gauche, la pointe et les franges retombent sur la cuisse
    m.cube(b, [-2.5, 9.8, -2.0], [5.0, 1.4, 5.2], 'v_volant2', pivot=[0, 10.4, 0.6], rotation=[0, 0, 10])
    m.cube(b, [0.6, 6.4, -2.1], [2.4, 3.6, 0.3], 'v_volant2', pivot=[1.8, 10.0, -2.0], rotation=[6, 0, 12])
    m.cube(b, [0.8, 3.6, -2.25], [2.0, 3.0, 0.3], 'v_frange', pivot=[1.8, 10.0, -2.0], rotation=[6, 0, 12])
    m.cube(b, [1.6, 10.0, -2.6], [1.4, 1.4, 1.0], 'v_volant2')                        # noeud
    # manches courtes en volant
    for s in (1, -1):
        box(m, 'bras_' + cote(s), s, 2.0, 15.6, -1.2, 2.4, 2.0, 2.6, 'v_volant')
    # rectrices : eventail rouge a bouts noirs
    rectrices(m, d, [(-14, 0.6), (-7, 0.9), (0, 1.0), (7, 0.9), (14, 0.6)], 1.6, bout='v_rectrice')
    # deux eventails a lames
    ax = d['ax']
    eventail(m, 'arme', -(ax + 0.4), 9.2, -0.6, 4.6, mat='v_dentelle', ouvert=150, lames=True)
    eventail(m, 'arme_g', ax + 0.4, 9.2, -0.6, 4.6, mat='v_dentelle', ouvert=150, lames=True)


def fil(m, os_, depart, direction, L, mat='v_fil', disque=None, bend=(0, 0, 0), parts=4, ep=0.3, R=1.6):
    """Fil de paradisier : une plume nue tres fine qui se courbe, terminee par un petit disque (ou rien)."""
    p = list(depart)
    d = list(direction)
    for i in range(parts):
        _, end = m.segment(os_, p, d, L / parts + 0.2, ep, ep, mat)
        p = [p[k] + (end[k] - p[k]) * (L / parts) / (L / parts + 0.2) for k in range(3)]
        d = [d[k] + bend[k] for k in range(3)]
    if disque:
        m.cube(os_, [p[0] - 0.15, p[1] - R / 2, p[2] - R / 2], [0.3, R, R], disque)
    return p


def kit_duelliste(m, d):
    """Duelliste Coq-de-Roche : grand disque de plumes orange qui couvre le bec, bolero court brode d'or
    et epaulettes a pampilles (habit de lumiere), ceinture de soie, culotte moulante a galon,
    grande cape de soie sur le bras gauche, rapiere a coquille."""
    h, t, b = 'tete', 'torse', 'bassin'
    # disque de plumes : demi-roue dressee du front jusqu'au bout du bec (dans le plan x = 0)
    n = 11
    for i in range(n):
        a_ = -100 + i * 190 / (n - 1)
        r = math.radians(a_)
        L = 3.4 + 0.9 * math.sin(math.radians((i / (n - 1)) * 180))
        m.segment(h, [0, 24.6, -1.2], [0, math.cos(r), -math.sin(r)], L, 1.0, 1.0, 'v_huppe')
        m.segment(h, [0, 24.6, -1.2], [0, math.cos(r), -math.sin(r)], L + 0.5, 0.5, 0.7, 'v_plume2')
    # habit de lumiere : bolero court qui s'arrete sous la poitrine, plastron de chemise claire
    m.cube(t, [-2.9, 15.2, -2.2], [5.8, 4.0, 4.8], 'v_tissu')
    m.cube(t, [-1.0, 14.6, -2.5], [2.0, 4.6, 0.4], 'v_plume3')
    m.cube(t, [-0.35, 15.0, -2.75], [0.7, 3.8, 0.3], 'v_tissu2')                     # cravate fine
    for s in (1, -1):
        box(m, t, s, 1.0, 15.2, -2.6, 1.9, 4.0, 0.4, 'v_satin')                       # revers brodes d'or
        box(m, 'bras_' + cote(s), s, 2.0, 16.6, -1.4, 2.8, 2.4, 3.0, 'v_satin')       # epaulettes
        for k in range(4):
            box(m, 'bras_' + cote(s), s, 2.3 + k * 0.6, 14.8, -1.2 + k * 0.6, 0.35, 1.8, 0.35, 'v_or')   # pampilles
        box(m, 'avbras_' + cote(s), s, 2.55, 10.8, -0.85, 1.7, 1.2, 1.8, 'v_satin')   # poignets brodes
        box(m, 'cuisse_' + cote(s), s, 0.2, 6.2, -1.6, 2.9, 4.6, 3.4, 'v_tissu')      # culotte moulante
        box(m, 'cuisse_' + cote(s), s, 2.95, 6.2, -0.6, 0.35, 4.6, 1.2, 'v_or')       # galon
        box(m, 'cuisse_' + cote(s), s, 0.4, 6.0, -1.5, 2.6, 0.8, 3.2, 'v_satin')      # jarretiere
    # ceinture de soie (faja) et petit pan qui pend sur la hanche
    m.cube(b, [-2.7, 10.4, -1.9], [5.4, 2.0, 5.2], 'v_volant')
    m.cube(b, [1.8, 7.2, -2.1], [1.0, 3.4, 0.3], 'v_volant')
    # cape de soie (capote) : grand pan replie sur le bras gauche
    g = 'arme_g'
    ax = d['ax']
    m.cube(g, [ax + 0.6, 2.4, -2.6], [0.3, 7.6, 5.6], 'v_volant', pivot=[ax + 0.6, 9.6, 0], rotation=[0, 0, 4])
    m.cube(g, [ax + 0.9, 3.4, -2.0], [0.3, 6.6, 4.4], 'v_satin', pivot=[ax + 0.9, 9.6, 0], rotation=[0, 0, 4])
    # rapiere : lame tres fine, coquille et quillons d'or
    a = 'arme'
    x0 = -(ax + 0.4)
    m.cube(a, [x0 - 0.35, 8.0, -0.35], [0.7, 2.4, 0.7], 'v_cuir')
    m.cube(a, [x0 - 0.5, 7.4, -0.5], [1.0, 0.7, 1.0], 'v_or')
    m.cube(a, [x0 - 1.1, 10.3, -1.1], [2.2, 0.6, 2.2], 'v_or')
    m.cube(a, [x0 - 0.25, 10.6, -2.6], [0.5, 0.4, 5.2], 'v_or')
    m.cube(a, [x0 - 0.15, 10.9, -0.3], [0.3, 13.0, 0.6], 'v_acier')
    # rectrices : noires a pointe blanche, en V
    rectrices(m, d, [(-16, 0.7), (-8, 0.9), (0, 1.0), (8, 0.9), (16, 0.7)], 1.5)


def kit_musicien(m, d):
    """Menestrel aux Six Brins (paradisier a six brins) : velours noir, plastron chatoyant, six fils a medaillons
    sur la tete, touffe d'argent sur le front, jupe-tutu de plumes noires pour sa danse en ballerine,
    gilet brode, mandoline."""
    h, t, b = 'tete', 'torse', 'bassin'
    # touffe d'argent au-dessus du bec
    for i in range(3):
        lame(m, h, [(i - 1) * 0.6, 25.4, -3.4], 0.8, 1.8, 0.4, 'v_huppe', rot=(-30, 0, (i - 1) * -20))
    # six brins : trois de chaque cote, depuis l'arriere de l'oeil, vers l'arriere et le haut
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        for k, (ang, L) in enumerate(((10, 6.4), (35, 7.0), (60, 6.0))):
            r = math.radians(ang)
            fil(m, o, P(s, 1.4, 25.6, -1.4 + k * 0.4), [s * 0.45, math.cos(r) * 0.8, math.sin(r) + 0.2], L, disque='v_disque',
                bend=(0, -0.12, 0.05), R=1.4)
    # plastron chatoyant
    m.cube(t, [-2.0, 15.4, -2.9], [4.0, 3.6, 0.6], 'v_iris', pivot=[0, 17, -2.6], rotation=[-12, 0, 0])
    # gilet court brode, boutons d'or
    for s in (1, -1):
        box(m, t, s, 1.6, 12.2, -2.4, 1.5, 5.6, 5.0, 'v_tissu')
        box(m, t, s, 1.7, 13.0, -2.65, 0.4, 0.4, 0.3, 'v_or')
        box(m, t, s, 1.7, 14.4, -2.65, 0.4, 0.4, 0.3, 'v_or')
    m.cube(b, [-2.6, 11.2, -1.9], [5.2, 1.0, 5.2], 'v_or')
    # tutu : plumes noires de flanc qui se dressent a l'horizontale en corolle
    n = 14
    for i in range(n):
        a_ = i * 360 / n
        r = math.radians(a_)
        px, pz = math.sin(r) * 2.0, 0.6 - math.cos(r) * 2.0
        m.segment(b, [px, 10.6, pz], [math.sin(r), -0.3, -math.cos(r)], 4.6, 2.2, 0.25, 'v_remige')
    # mandoline tenue en travers du ventre
    m.bone('instrument', t, [0, 13.0, -3.0], [0, 0, -38])
    ins = 'instrument'
    ovoide(m, ins, [-4.4, 13.0, -3.8], [-0.2, 13.0, -3.8], 2.5, 'v_bois', n=4, ep=0.8)
    m.cube(ins, [-2.4, 12.4, -4.9], [1.2, 1.2, 0.3], 'v_tissu2')                     # rose
    m.cube(ins, [-0.6, 12.6, -4.2], [6.2, 0.8, 0.6], 'v_bois')                       # manche
    m.cube(ins, [5.4, 12.4, -4.3], [1.6, 1.2, 0.8], 'v_bois')                        # tete
    m.cube(ins, [-3.4, 12.9, -4.7], [9.0, 0.1, 0.1], 'v_or')                          # cordes
    rectrices(m, d, [(-10, 0.6), (0, 0.8), (10, 0.6)], 1.4)
    # deux fils sous la queue
    for s in (1, -1):
        fil(m, 'queue1', [s * 0.4, 10.2, 5.0], [s * 0.3, 0.1, 1], 10, bend=(0, 0.06, 0))


def kit_voltigeuse(m, d):
    """Voltigeuse aux Rubans (astrapie a rubans) : tete de velours noir, gorge chatoyante, deux immenses rectrices
    blanches a bout de flamme qui trainent sur des blocs, robe courte a volants qui tourbillonne,
    manches ailees tres amples, deux batons a rubans de feu."""
    h, t, b = 'tete', 'torse', 'bassin'
    m.cube(h, [-1.9, 22.6, -3.4], [3.8, 2.2, 1.6], 'v_iris')                          # gorge chatoyante
    for i in range(4):
        lame(m, h, [0, 25.8, -2.4 + i * 0.9], 1.2, 1.6 + i * 0.4, 0.4, 'v_huppe', rot=(-50 - i * 10, 0, 0))
    corsage(m, 'v_tissu')
    m.cube(t, [-2.4, 16.8, -2.6], [4.8, 0.8, 0.4], 'v_or')
    # robe courte : deux volants qui s'arretent a mi-cuisse, plus courts devant
    m.cube(b, [-2.5, 9.6, -1.9], [5.0, 2.6, 5.0], 'v_tissu')
    volant(m, b, 10.2, 3.0, 2.3, 2.2, 0.6, 30, 'v_volant')
    volant(m, b, 8.4, 3.0, 2.8, 2.7, 0.6, 44, 'v_volant')
    # rubans de ceinture qui flottent derriere
    for s in (1, -1):
        m.segment(b, P(s, 1.0, 10.6, 3.0), [s * 0.2, -0.5, 1], 6.0, 0.9, 0.2, 'v_satin')
        box(m, 'tibia_' + cote(s), s, 1.0, 3.6, -0.3, 1.4, 0.6, 1.4, 'v_satin')         # rubans aux chevilles
    for s in (1, -1):
        remiges_supp(m, s, 4, 5.0)
    # rectrices : un eventail noir court, et les deux grands rubans blancs
    rectrices(m, d, [(-14, 0.12), (0, 0.14), (14, 0.12)], 1.4, mat='v_remige', bout=None)
    for s in (1, -1):
        rectrices(m, d, [(s * 2.5, 1.0)], 2.0, tourne=True)
    # batons a rubans : une baguette d'or et un long ruban qui ondule
    ax = d['ax']
    for os_, x0 in (('arme', -(ax + 0.4)), ('arme_g', ax + 0.4)):
        m.segment(os_, [x0, 7.6, 0.2], [0, 1, -0.4], 5.0, 0.4, 0.4, 'v_or')
        m.cube(os_, [x0 - 0.4, 12.0, -1.9], [0.8, 0.8, 0.8], 'v_gemme')
        p = [x0, 12.4, -1.6]
        dd = [0, 0.6, 1]
        for k in range(7):
            sg = 1 if k % 2 == 0 else -1
            _, end = m.segment(os_, p, [dd[0] + sg * 0.5, dd[1] - k * 0.25, dd[2]], 2.6, 1.0, 0.2, 'v_volant' if k < 6 else 'v_rectrice2')
            p = end


def kit_charmeuse(m, d):
    """Charmeuse Masquee (paradisier superbe) : grande cape de velours noir dressee en eventail derriere la tete,
    sourire bleu chatoyant sur la poitrine, loup venitien d'or a plumes, longue robe fourreau fendue,
    chaines d'or, une rose de braise et un eventail de dentelle."""
    h, t, b = 'tete', 'torse', 'bassin'
    # cape en eventail : demi-cercle de plumes noires qui se dresse depuis la nuque
    n = 13
    for i in range(n):
        a_ = -80 + i * 160 / (n - 1)
        r = math.radians(a_)
        L = 7.0 + 1.5 * math.cos(r)
        lame(m, t, [math.sin(r) * 1.2, 19.4, 2.0], 2.2, L, 0.3, 'v_plume2', rot=(-14, 0, -a_))
    # sourire chatoyant : deux plaques en chevron sur la poitrine
    for s in (1, -1):
        box(m, t, s, -0.2, 16.0, -2.9, 2.8, 1.2, 0.5, 'v_iris', pivot=P(s, 0, 16.6, -2.7), rotation=[0, 0, s * 16])
    # loup venitien d'or, plumes sur le cote
    m.cube(h, [-2.3, 24.2, -3.7], [4.6, 1.4, 2.4], 'v_or')
    for s in (1, -1):
        box(m, h, s, 2.2, 24.4, -2.9, 0.3, 0.8, 0.8, 'v_gemme')
    for i in range(3):
        lame(m, h, [1.8, 25.2, -1.6 + i * 0.5], 0.9, 4.0 - i * 0.6, 0.3, 'v_huppe', rot=(-20 - i * 12, 0, -30))
    m.cube(h, [1.4, 24.8, -1.8], [1.0, 1.0, 1.0], 'v_gemme')
    # robe fourreau jusqu'au sol, un seul grand volant, fente haute sur la jambe gauche
    corsage(m, 'v_satin')
    m.cube(b, [-2.4, 7.0, -1.9], [4.8, 5.0, 5.0], 'v_tissu')
    m.cube(b, [-2.2, 3.0, -1.7], [2.6, 4.4, 4.6], 'v_tissu')
    m.cube(b, [0.4, 3.0, -0.6], [1.8, 4.4, 3.5], 'v_tissu')
    volant(m, b, 3.8, 4.0, 2.4, 2.4, 0.6, 30, 'v_volant')
    m.cube(b, [-3.0, 0.15, 3.2], [6.0, 0.3, 5.0], 'v_volant', pivot=[0, 0.3, 3.2], rotation=[-4, 0, 0])
    # chaines d'or en guirlande sur les hanches
    for k in range(7):
        x = -2.4 + k * 0.8
        m.cube(b, [x - 0.25, 9.4 - (1 - ((k - 3) / 3) ** 2) * 1.4, -2.15], [0.5, 0.5, 0.3], 'v_or')
    m.cube(b, [-2.6, 11.2, -2.0], [5.2, 0.7, 5.2], 'v_or')
    # bras : longs gants de satin
    for s in (1, -1):
        box(m, 'avbras_' + cote(s), s, 2.55, 10.8, -0.85, 1.7, 3.6, 1.8, 'v_satin')
    # rose de braise (main gauche) et eventail de dentelle (main droite)
    ax = d['ax']
    g = 'arme_g'
    m.segment(g, [ax + 0.4, 8.6, 0.2], [0, 1, -0.6], 3.4, 0.3, 0.3, 'v_fil')
    for k in range(5):
        a_ = k * 72
        r = math.radians(a_)
        lame(m, g, [ax + 0.4, 11.0, -1.6], 1.0, 1.4, 0.3, 'v_gemme', rot=(math.cos(r) * 40, 0, math.sin(r) * 40))
    eventail(m, 'arme', -(ax + 0.4), 9.2, -0.6, 4.0, mat='v_dentelle', ouvert=160)
    rectrices(m, d, [(-10, 0.8), (0, 1.0), (10, 0.8)], 1.6, bout=None)


def kit_diva(m, d):
    """La Diva Ecarlate (paradisier rouge) : tete d'or, gorge emeraude, diademe et haut peigne d'or,
    mantille de dentelle jusqu'aux reins, cascade de plumes rouges des flancs qui retombe en traine,
    deux longs fils en spirale, robe de bal a traine (bata de cola) a quatre volants, grand eventail d'or."""
    h, t, b = 'tete', 'torse', 'bassin'
    # tete d'or et gorge emeraude
    ovoide(m, h, [0, 25.0, 1.4], [0, 25.0, -3.6], 2.0, 'v_huppe', n=3, ep=1.0)
    m.cube(h, [-1.9, 22.2, -3.4], [3.8, 1.8, 3.0], 'v_masque')
    m.cube('cou', [-1.6, 19.4, -2.0], [3.2, 3.4, 1.0], 'v_masque')
    # diademe : bandeau, fleurons et gemmes ; haut peigne d'or en eventail derriere
    m.cube(h, [-2.4, 25.6, -3.0], [4.8, 0.8, 3.6], 'v_or')
    for x, L in ((-1.6, 1.4), (-0.8, 2.0), (0, 2.8), (0.8, 2.0), (1.6, 1.4)):
        m.cube(h, [x - 0.3, 26.2, -3.0], [0.6, L, 0.5], 'v_or')
        m.cube(h, [x - 0.35, 26.2 + L, -3.05], [0.7, 0.7, 0.6], 'v_gemme')
    for i in range(7):
        a_ = -66 + i * 22
        r = math.radians(a_)
        m.segment(h, [0, 26.0, 1.4], [math.sin(r), math.cos(r), 0.2], 4.4 - abs(i - 3) * 0.5, 0.6, 0.5, 'v_or')
    # mantille : grand voile de dentelle qui tombe du peigne jusqu'aux reins
    for s in (1, -1):
        box(m, h, s, 2.1, 19.6, -0.6, 0.3, 7.4, 2.6, 'v_dentelle', pivot=P(s, 2.1, 27.0, 0.6), rotation=[-10, 0, s * 8])
    # corsage, robe a traine
    corsage(m, 'v_tissu')
    m.cube(t, [-2.2, 16.0, -2.7], [4.4, 1.6, 0.4], 'v_or')
    m.cube(t, [-0.5, 15.6, -3.0], [1.0, 1.0, 0.4], 'v_gemme')
    robe_flamenca(m, 11.6, 5.4, 4, 2.4, 2.3, traine=13.0, mat='v_volant', mat2='v_satin', fourreau='v_tissu', evase=(20, 46))
    # cascade des flancs : longues plumes souples rouges, frangees, qui partent des hanches vers l'arriere et le bas
    for s in (1, -1):
        for k in range(6):
            m.segment(b, P(s, 1.8, 11.2 - k * 0.2, 2.0 + k * 0.3), [s * (0.12 + k * 0.05), -1.1 + k * 0.12, 0.8], 9.0 + k * 1.2, 1.8 if k % 2 else 0.3, 0.3 if k % 2 else 1.8,
                      'v_rectrice')
    # deux longs fils en spirale (paradisier rouge)
    for s in (1, -1):
        fil(m, 'queue1', [s * 0.6, 10.8, 5.0], [s * 0.12, 0.3, 1], 26, bend=(s * 0.04, -0.07, 0), parts=6, ep=0.4, disque='v_disque', R=1.2)
    rectrices(m, d, [(-8, 0.8), (0, 1.0), (8, 0.8)], 1.6)
    for s in (1, -1):
        remiges_supp(m, s, 3, 4.0)
    # grand eventail d'or (main droite)
    ax = d['ax']
    eventail(m, 'arme', -(ax + 0.4), 9.2, -0.6, 5.6, mat='v_satin', ouvert=170, n=11)


KITS = {'danseuse': kit_danseuse, 'duelliste': kit_duelliste, 'musicien': kit_musicien, 'voltigeuse': kit_voltigeuse,
        'charmeuse': kit_charmeuse, 'diva': kit_diva}

ARME_REPOS = {'duelliste': -96}
VIVES = ('v_oeil', 'v_gemme', 'v_huppe', 'v_remige', 'v_rectrice', 'v_rectrice2', 'v_frange', 'v_dentelle', 'v_volant', 'v_volant2', 'v_fil',
         'v_disque')


def agrandir(m, e):
    for b in m.bones:
        b.pivot = [x * e for x in b.pivot]
        for c in b.cubes:
            c.origin = [x * e for x in c.origin]
            c.size = [x * e for x in c.size]
            if c.pivot:
                c.pivot = [x * e for x in c.pivot]
    return m


def build(caste):
    esp, ech, cambre, bec, ql, _ = CASTES[caste]
    m = Model('flamboyant_' + caste)
    d = corps(m, esp, cambre, bec, ql)
    KITS[caste](m, d)
    if caste in ARME_REPOS:
        m.by_name['arme'].rotation = [ARME_REPOS[caste], 0, 0]
    agrandir(m, ech)
    return chanfrein(m, sauf=VIVES)
