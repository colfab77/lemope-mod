"""Animations du peuple des feuilles, du clan des champignons et de leurs betes (conventions : outils/boss_squelettes/anims.py).

Les gestes de base (marche, taille, cri, mort...) viennent d'anim_gobelins ; ici, ceux qui sont propres a chaque rang.
Le modele est dessine dans sa pose de garde : toutes les valeurs s'ajoutent a cette pose."""
import chemins_feuilles  # noqa: F401
import anim_gobelins as G
from anim_gobelins import seq
from anim_epique import onde
from anims import anim
import feuillus
import champignons
import montures

COTES = G.COTES + ('aile', 'aile2', 'aile3', 'pliee', 'patte', 'filet', 'croc', 'antenne', 'palpe') + tuple(
    'patte%d%s' % (k, b) for k in range(1, 5) for b in ('', 'b')) + tuple('pattes%d' % k for k in range(1, 16))
BAISSE = -36                                                              # sarbacane baissee : les deux bras tournent ensemble


def a(L, boucle, os_):
    return anim(L, boucle, os_, COTES)


# ------------------------------------------------------------------ gestes a deux jambes
def estoc(L=0.8):
    """Le garde-lance recule l'arme, l'abaisse a l'horizontale et pique devant lui (touche a 0,5 L)."""
    t1, t2, t3 = 0.30 * L, 0.50 * L, 0.68 * L
    return a(L, False, {
        'bassin': {'pos': seq((0, 0, 0, 0), (t1, 0, -0.6, 1.6), (t2, 0, -1.8, -4.4), (t3, 0, -1.8, -4.4), (L, 0, 0, 0))},
        'torse': {'rot': seq((0, 0, 0, 0), (t1, 4, 32, 0), (t2, -14, -26, 0), (t3, -14, -26, 0), (L, 0, 0, 0))},
        'tete': {'rot': seq((0, 0, 0, 0), (t1, -2, -28, 0), (t2, 10, 24, 0), (t3, 10, 24, 0), (L, 0, 0, 0))},
        'bras': {'rot': seq((0, 0, 0, 0), (t1, 14, 0, -6), (t2, -16, 0, 14), (t3, -16, 0, 14), (L, 0, 0, 0)),
                 'rot_r': seq((0, 0, 0, 0), (t1, -34, 0, 8), (t2, 44, 0, 0), (t3, 44, 0, 0), (L, 0, 0, 0))},
        'avbras': {'rot': seq((0, 0, 0, 0)), 'rot_r': seq((0, 0, 0, 0), (t1, 24, 0, 0), (t2, -34, 0, 0), (t3, -34, 0, 0), (L, 0, 0, 0))},
        'arme': {'rot': seq((0, 0, 0, 0), (t1, -80, -30, 0), (t2, -82, 26, 0), (t3, -82, 26, 0), (L, 0, 0, 0))},
        'cuisse': {'rot': seq((0, 0, 0, 0), (t2, 34, 0, 0), (t3, 34, 0, 0), (L, 0, 0, 0)), 'rot_r': seq((0, 0, 0, 0), (t2, -28, 0, 0), (t3, -28, 0, 0), (L, 0, 0, 0))},
        'tibia': {'rot': seq((0, 0, 0, 0), (t2, -26, 0, 0), (t3, -26, 0, 0), (L, 0, 0, 0))},
    })


def fente():
    """Le duelliste bondit, la lame tendue, puis revient d'un revers (touche a 0,35 s et 0,6 s)."""
    L = 0.95
    return a(L, False, {
        'bassin': {'pos': seq((0, 0, 0, 0), (0.18, 0, -2.0, 2), (0.35, 0, -2.0, -5), (0.6, 0, -1.2, -5), (L, 0, 0, 0)),
                   'rot': seq((0, 0, 0, 0), (0.35, 0, 0, 0), (0.6, 0, -34, 0), (L, 0, 0, 0))},
        'torse': {'rot': seq((0, 0, 0, 0), (0.18, 6, 40, 0), (0.35, -16, -20, 0), (0.44, -12, -44, 0), (0.6, -6, 52, 0), (L, 0, 0, 0))},
        'tete': {'rot': seq((0, 0, 0, 0), (0.18, -4, -36, 0), (0.35, 12, 18, 0), (0.44, 8, 40, 0), (0.6, 4, -18, 0), (L, 0, 0, 0))},
        'bras': {'rot': seq((0, 0, 0, 0), (0.18, 10, 0, 20), (0.35, -50, 0, 40), (0.6, -20, 0, 50), (L, 0, 0, 0)),
                 'rot_r': seq((0, 0, 0, 0), (0.18, -20, 0, 10), (0.35, 40, 0, 0), (0.44, 34, 0, -34), (0.6, 40, 0, 50), (L, 0, 0, 0))},
        'arme': {'rot': seq((0, 0, 0, 0), (0.18, -30, 0, 0), (0.35, -66, 0, 0), (0.44, -70, 0, -40), (0.6, -80, 0, 50), (L, 0, 0, 0))},
        'cuisse': {'rot': seq((0, 0, 0, 0), (0.18, 20, 0, 0), (0.35, 46, 0, 0), (0.6, 40, 0, 0), (L, 0, 0, 0)),
                   'rot_r': seq((0, 0, 0, 0), (0.35, -40, 0, 0), (0.6, -30, 0, 0), (L, 0, 0, 0))},
        'tibia': {'rot': seq((0, 0, 0, 0), (0.35, -36, 0, 0), (0.6, -30, 0, 0), (L, 0, 0, 0))},
        'manteau': {'rot': seq((0, 0, 0, 0), (0.35, -34, 0, 0), (0.6, -26, 14, 0), (L, 0, 0, 0))},
    })


def souffle():
    """Le tireur porte la sarbacane a sa bouche, inspire, souffle (part a 0,75 s)."""
    L = 1.2
    b = seq((0, BAISSE, 0, 0), (0.3, 2, 0, 0), (0.62, 5, 0, 0), (0.76, -2, 0, 0), (0.95, 0, 0, 0), (L, BAISSE, 0, 0))
    return a(L, False, {
        'bassin': {'pos': seq((0, 0, 0, 0), (0.62, 0, 0.3, 1.0), (0.76, 0, -0.5, -0.8), (L, 0, 0, 0))},
        'torse': {'rot': seq((0, 0, 0, 0), (0.62, 10, 0, 0), (0.76, -8, 0, 0), (0.95, -4, 0, 0), (L, 0, 0, 0))},
        'tete': {'rot': seq((0, 0, 0, 0), (0.3, 0, 0, 0), (L, 0, 0, 0))},
        'bras': {'rot': b, 'rot_r': b},
        'cuisse': {'rot': seq((0, 0, 0, 0), (0.62, -4, 0, 0), (0.76, 10, 0, 0), (L, 0, 0, 0)), 'rot_r': seq((0, 0, 0, 0), (0.76, -10, 0, 0), (L, 0, 0, 0))},
    })


def pique(L=0.85):
    """Le piquier pivote : sa pique, tenue a deux mains en travers, se pointe droit devant (touche a 0,5 L)."""
    t1, t2, t3 = 0.28 * L, 0.50 * L, 0.70 * L
    return a(L, False, {
        'bassin': {'pos': seq((0, 0, 0, 0), (t1, 0, -0.6, 2.4), (t2, 0, -1.4, -4.4), (t3, 0, -1.4, -4.4), (L, 0, 0, 0)),
                   'rot': seq((0, 0, 0, 0), (t1, 0, 26, 0), (t2, 0, 22, 0), (t3, 0, 22, 0), (L, 0, 0, 0))},
        'torse': {'rot': seq((0, 0, 0, 0), (t1, 2, 34, 0), (t2, -10, 40, 0), (t3, -10, 40, 0), (L, 0, 0, 0))},
        'tete': {'rot': seq((0, 0, 0, 0), (t1, 0, -54, 0), (t2, 6, -58, 0), (t3, 6, -58, 0), (L, 0, 0, 0))},
        'machoire': {'rot': seq((0, 0, 0, 0), (t2, -26, 0, 0), (L, 0, 0, 0))},
        'cuisse': {'rot': seq((0, 0, 0, 0), (t2, 26, 0, 0), (t3, 26, 0, 0), (L, 0, 0, 0)), 'rot_r': seq((0, 0, 0, 0), (t2, -22, 0, 0), (t3, -22, 0, 0), (L, 0, 0, 0))},
    })


def gourdin():
    """La brute leve son tronc cloute et l'abat devant elle en pivotant (touche a 0,5 s)."""
    d, L = G.marteau(), 1.1
    d['bones'].update(a(L, False, {
        'bassin': {'pos': seq((0, 0, 0, 0), (0.33, 0, 0.6, 1.6), (0.5, 0, -3.0, -3), (0.75, 0, -3.0, -3), (L, 0, 0, 0)),
                   'rot': seq((0, 0, 0, 0), (0.33, 0, 10, 0), (0.5, 0, 24, 0), (0.75, 0, 24, 0), (L, 0, 0, 0))},
        'torse': {'rot': seq((0, 0, 0, 0), (0.33, 18, 6, 0), (0.5, -26, 48, 0), (0.75, -26, 48, 0), (L, 0, 0, 0))},
        'tete': {'rot': seq((0, 0, 0, 0), (0.33, -8, -14, 0), (0.5, 16, -58, 0), (0.75, 16, -58, 0), (L, 0, 0, 0))},
    })['bones'])
    return d


def lancer():
    """Le grenadier arme son bras, balance une vesse-de-loup (part a 0,6 s) et rentre la tete."""
    L = 1.2
    return a(L, False, {
        'bassin': {'pos': seq((0, 0, 0, 0), (0.35, 0, -0.4, 1.6), (0.6, 0, -0.8, -2), (L, 0, 0, 0))},
        'torse': {'rot': seq((0, 0, 0, 0), (0.35, 16, 28, 0), (0.6, -26, -24, 0), (0.8, -26, -24, 0), (L, 0, 0, 0))},
        'tete': {'rot': seq((0, 0, 0, 0), (0.35, -6, -20, 0), (0.6, 14, 18, 0), (0.85, -10, 0, 0), (L, 0, 0, 0))},
        'bras': {'rot': seq((0, 0, 0, 0), (0.35, 40, 0, 10), (0.6, -20, 0, 20), (L, 0, 0, 0)),
                 'rot_r': seq((0, 0, 0, 0), (0.35, 40, 0, 6), (0.6, -56, 0, 0), (0.8, -60, 0, 0), (L, 0, 0, 0))},
        'cuisse': {'rot': seq((0, 0, 0, 0), (0.6, 20, 0, 0), (L, 0, 0, 0)), 'rot_r': seq((0, 0, 0, 0), (0.6, -16, 0, 0), (L, 0, 0, 0))},
    })


def lame_gauche():
    """Le grenadier, accule, frappe du couperet qu'il tient de la main gauche (touche a 0,32 s)."""
    L = 0.7
    return a(L, False, {
        'torse': {'rot': seq((0, 0, 0, 0), (0.18, 6, -26, 0), (0.32, -16, 26, 0), (0.45, -16, 26, 0), (L, 0, 0, 0))},
        'tete': {'rot': seq((0, 0, 0, 0), (0.18, 0, 20, 0), (0.32, 8, -20, 0), (L, 0, 0, 0))},
        'bras': {'rot': seq((0, 0, 0, 0), (0.18, 90, 0, 14), (0.32, 16, 0, -10), (0.45, 16, 0, -10), (L, 0, 0, 0)), 'rot_r': seq((0, 0, 0, 0))},
        'cuisse': {'rot': seq((0, 0, 0, 0), (0.32, -14, 0, 0), (L, 0, 0, 0)), 'rot_r': seq((0, 0, 0, 0), (0.32, 18, 0, 0), (L, 0, 0, 0))},
    })


def benir(L=1.3):
    """Mage et reine : les deux bras s'ouvrent vers le ciel puis la magie part vers l'avant (0,7 s)."""
    return a(L, False, {
        'bassin': {'pos': seq((0, 0, 0, 0), (0.45, 0, 1.8, 0.4), (0.7, 0, 0.6, -1.2), (L, 0, 0, 0))},
        'torse': {'rot': seq((0, 0, 0, 0), (0.45, 12, 0, 0), (0.7, -10, -6, 0), (0.95, -10, -6, 0), (L, 0, 0, 0))},
        'tete': {'rot': seq((0, 0, 0, 0), (0.45, 14, 0, 0), (0.7, 0, 4, 0), (L, 0, 0, 0))},
        'bras': {'rot': seq((0, 0, 0, 0), (0.45, 66, 0, 26), (0.7, 40, 0, -4), (0.95, 40, 0, -4), (L, 0, 0, 0)),
                 'rot_r': seq((0, 0, 0, 0), (0.45, 52, 0, 16), (0.7, 34, 0, 0), (0.95, 34, 0, 0), (L, 0, 0, 0))},
        'arme': {'rot': seq((0, 0, 0, 0), (0.45, -48, 0, 0), (0.7, -58, 0, 0), (0.95, -58, 0, 0), (L, 0, 0, 0))},
        'follet': {'pos': seq((0, 0, 0, 0), (0.45, 0, 4, 0), (0.7, 0, 1, -7), (L, 0, 0, 0)), 'rot': seq((0, 0, 0, 0), (0.7, 0, 360, 0), (L, 0, 360, 0))},
        'corolle': {'rot': seq((0, 0, 0, 0), (0.45, 8, 0, 14), (0.7, -8, 0, -8), (L, 0, 0, 0))},
        'manteau': {'rot': seq((0, 0, 0, 0), (0.45, -10, 0, 0), (L, 0, 0, 0))},
    })


def tourbillon():
    """La reine tourne sur elle-meme : tempete de petales (de 0,4 a 1,3 s)."""
    L = 1.7
    b = seq((0, 0, 0, 0), (0.35, 30, 0, 60), (1.3, 30, 0, 60), (L, 0, 0, 0))
    return a(L, False, {
        'bassin': {'rot': seq((0, 0, 0, 0), (0.35, 0, -50, 0), (0.85, 0, 320, 0), (1.3, 0, 700, 0), (L, 0, 720, 0)),
                   'pos': seq((0, 0, 0, 0), (0.35, 0, -1, 0), (0.85, 0, 4, 0), (1.3, 0, 3, 0), (L, 0, 0, 0))},
        'torse': {'rot': seq((0, 0, 0, 0), (0.4, 8, 0, 0), (1.3, 8, 0, 0), (L, 0, 0, 0))},
        'tete': {'rot': seq((0, 0, 0, 0), (0.4, 12, 0, 0), (1.3, 12, 0, 0), (L, 0, 0, 0))},
        'bras': {'rot': b, 'rot_r': b},
        'manteau': {'rot': seq((0, 0, 0, 0), (0.6, 22, 0, 0), (1.3, 22, 0, 0), (L, 0, 0, 0))},
    })


def assis():
    """En selle : cuisses ecartees autour de la monture, buste qui suit le pas."""
    return a(1.2, True, {
        'bassin': {'pos': onde(1.2, (0, 0, 0), (0, 0.4, 0))},
        'torse': {'rot': onde(1.2, (-4, 0, 0), (2, 0, 0))},
        'tete': {'rot': onde(1.2, (4, 0, 0), (-2, 0, 0))},
        'cuisse': {'rot': (62, 0, 36)}, 'tibia': {'rot': (-66, 0, 0)}, 'pied': {'rot': (6, 0, 0)},
        'manteau': {'rot': onde(1.2, (-12, 0, 0), (4, 0, 0))},
    })


def noble(T=4.4):
    """Repos du peuple des feuilles : droit et calme, le feuillage fremit."""
    h = T / 2
    return a(T, True, {
        'bassin': {'pos': seq((0, 0, 0, 0), (h, 0, -0.25, 0), (T, 0, 0, 0))},
        'torse': {'rot': seq((0, 0, 0, 0), (h, -1.6, 0, 0), (T, 0, 0, 0))},
        'tete': {'rot': seq((0, 0, 0, 0), (1.1, 1, 14, 2), (2.0, 1, 14, 2), (3.0, -1, -14, -2), (3.8, -1, -14, -2), (T, 0, 0, 0))},
        'bras': {'rot': seq((0, 0, 0, 0), (h, 2, 0, 1.6), (T, 0, 0, 0))},
        'cuisse': {'rot': seq((0, 0, 0, 0), (h, 1.4, 0, 0), (T, 0, 0, 0))},
        'tibia': {'rot': seq((0, 0, 0, 0), (h, -2.2, 0, 0), (T, 0, 0, 0))},
        'manteau': {'rot': onde(T, (-1, 0, 0), (2.4, 2, 0))},
        'corolle': {'rot': onde(T, (0, 0, 0), (2, 0, 3))},
        'follet': {'rot': seq((0, 0, 0, 0), (h, 0, 180, 0), (T, 0, 360, 0)), 'pos': onde(T, (0, 0.4, 0), (0, 0.7, 0))},
        'carquois': {'rot': onde(T, (0, 0, 0), (0, 0, 2))},
    })


def glisse(T, penche):
    """Marche en robe (mage, reine) : le corps glisse, la robe balance."""
    return a(T, True, {
        'bassin': {'rot': onde(T, (-penche * 0.4, 0, 0), (0, 5, 3)), 'pos': onde(T, (0, 0.2, 0), (0, 0.6, 0), cycles=2, n=12)},
        'torse': {'rot': onde(T, (-penche * 0.6, 0, 0), (0, -5, -3))},
        'tete': {'rot': onde(T, (penche, 0, 0), (1, 0, 0), cycles=2, n=12)},
        'bras': {'rot': onde(T, (0, 0, 3), (-10, 0, 0)), 'rot_r': onde(T, (0, 0, 0), (6, 0, 0))},
        'arme': {'rot': onde(T, (0, 0, 0), (-6, 0, 0))},
        'manteau': {'rot': onde(T, (-penche * 0.5, 0, 0), (3, 7, 0), 0.2)},
        'corolle': {'rot': onde(T, (-penche * 0.6, 0, 0), (3, 0, 2), 0.2, cycles=2, n=12)},
        'follet': {'rot': seq((0, 0, 0, 0), (T / 2, 0, 180, 0), (T, 0, 360, 0))},
    })


ALIAS = {'manteau': ('cape', 'traine'), 'follet': ('sort', 'pousse')}


def finir(A, m, e):
    """Seulement les os du modele ; deplacements a son echelle."""
    noms = {b.name for b in m.bones}
    for an in A.values():
        os_ = {}
        for k, v in an['bones'].items():
            for n in ALIAS.get(k, (k,)):                                # un os nomme directement l'emporte sur son alias
                if n != k and n in an['bones']:
                    continue
                if n in noms:
                    os_[n] = {c: {t: dict(x, vector=list(x['vector'])) for t, x in p.items()} for c, p in v.items()}
        for b in os_.values():
            for k in b.get('position', {}).values():
                k['vector'] = [round(x * e, 2) for x in k['vector']]
        an['bones'] = os_
    return A


def baisser(an):
    """La sarbacane reste baissee : la meme valeur s'ajoute aux deux bras."""
    an['bones'].update(a(an['animation_length'], an.get('loop', False), {'bras': {'rot': (BAISSE, 0, 0)}})['bones'])
    for n in ('avbras_l', 'avbras_r', 'arme', 'arme_g'):
        an['bones'].pop(n, None)
    return an


def tomber(an, y):
    for k in an['bones']['bassin']['position'].values():
        if k['vector'][1] < -4:
            k['vector'][1] = y
    return an


def feuille(r):
    robe = r in ('mage', 'reine')
    A = {'idle': noble(), 'cri': G.cri(False), 'death': tomber(G.mort(False), -16 if not robe else -15), 'bloque': G.bloque(), 'monte': assis()}
    if robe:
        A.update(walk=glisse(1.4, 4), run=glisse(0.8, 14), attack=benir(1.1), sort=benir())
    else:
        A.update(walk=G.pas(1.0, 26, 28, 0.4, 2, 12, 1.5), run=G.pas(0.56, 46, 50, 1.0, 14, 24, 2))
    if r == 'lancier':
        A['attack'] = estoc()
    elif r == 'duelliste':
        A['attack'] = G.taille(0.6, 90, 24, -62, 34)
        A['tir'] = fente()
    elif r == 'tireur':
        A = {k: baisser(v) for k, v in A.items()}
        A['tir_arc'] = souffle()
        A['attack'] = G.taille(0.6)
        A['attack'] = baisser(A['attack'])
    elif r == 'reine':
        A['tir'] = tourbillon()
        A['death']['bones'].update(a(1.3, 'hold', {'traine': {'rot': seq((0, 0, 0, 0), (0.75, 70, 0, 0), (1.3, 70, 0, 0))}})['bones'])
    return finir(A, feuillus.build(r), feuillus.RANGS[r]['e'])


def champignon(r):
    gros = r in ('brute', 'chef')
    deux = r in ('brute', 'piquier')
    A = {'idle': G.repos(not gros, gros), 'cri': G.cri(not gros, deux), 'death': tomber(G.mort(not gros), -2.6 if r == 'grenadier' else -6.0 if not gros else -7.4), 'bloque': G.bloque()}
    if gros:
        A.update(walk=G.pas(1.4, 20, 20, 0.7, 3, 10, 6, deux), run=G.pas(0.8, 34, 34, 1.2, 12, 16, 7, deux))
    else:                                                                  # petites jambes : ils se dandinent
        A.update(walk=G.pas(0.8, 28, 24, 0.5, 2, 14, 8, deux), run=G.pas(0.46, 46, 44, 1.0, 12, 24, 9, deux))
    A['attack'] = {'piquier': pique, 'brute': gourdin, 'grenadier': lame_gauche, 'chef': lambda: G.taille(1.0, 92, 34, -78, 26)}.get(r, G.taille)()
    if r == 'grenadier':
        A['tir'] = lancer()
    if r == 'chamane':
        A['sort'] = G.sort()
    if r == 'chef':
        A['tir'] = G.balayage()
        A['sort'] = G.seisme()
    m = champignons.build(r)
    e = champignons.RANGS[r]['e']
    A = finir(A, m, e)
    if r == 'grenadier':                                                   # les spores s'echappent de la vesse
        for n in ('idle', 'walk', 'run'):
            L = A[n]['animation_length']
            for k in range(1, 6):
                A[n]['bones'].update(a(L, True, {'spore%d' % k: {'pos': onde(L, (0, 0.5, 0), (0.8, 1.2, 0.5), k * 0.21)}})['bones'])
    return A


# ------------------------------------------------------------------ betes
def echelles(an, d):
    for nom, s in d.items():
        for c in ('_l', '_r'):
            an['bones'].setdefault(nom + c, {})['scale'] = {'0.00': {'vector': [s, s, s]}}
    return an


SOL, VOL = {'aile': 0.001, 'pliee': 1.0}, {'aile': 1.0, 'pliee': 0.001}


def moineau():
    A = {}
    A['idle'] = echelles(a(3.4, True, {                                   # coups de tete secs, la queue tressaute
        'corps': {'rot': onde(3.4, (0, 0, 0), (1.2, 0, 0))},
        'tete': {'rot': seq((0, 0, 0, 0), (0.6, 0, 0, 0), (0.68, -4, 34, 10), (1.3, -4, 34, 10), (1.38, 6, -30, -8), (2.2, 6, -30, -8), (2.28, 0, 0, 0), (3.4, 0, 0, 0))},
        'machoire': {'rot': seq((0, 0, 0, 0), (2.4, 0, 0, 0), (2.46, -22, 0, 0), (2.54, 0, 0, 0), (2.62, -22, 0, 0), (2.7, 0, 0, 0), (3.4, 0, 0, 0))},
        'queue': {'rot': seq((0, 0, 0, 0), (0.7, 0, 0, 0), (0.76, 14, 0, 0), (0.88, -4, 0, 0), (0.96, 10, 0, 0), (1.1, 0, 0, 0), (3.4, 0, 0, 0))},
        'pliee': {'rot': seq((0, 0, 0, 0), (2.8, 0, 0, 0), (2.9, 0, 0, 9), (3.0, 0, 0, 0), (3.1, 0, 0, 7), (3.2, 0, 0, 0), (3.4, 0, 0, 0))},
    }), SOL)

    def bonds(L, h, penche):                                             # un moineau ne marche pas : il sautille
        return echelles(a(L, True, {
            'root': {'pos': seq((0, 0, 0, 0), (L * 0.2, 0, 0, 0), (L * 0.55, 0, h, 0), (L * 0.9, 0, 0, 0), (L, 0, 0, 0))},
            'corps': {'rot': seq((0, -penche, 0, 0), (L * 0.15, -penche - 5, 0, 0), (L * 0.5, -penche + 6, 0, 0), (L * 0.9, -penche - 4, 0, 0), (L, -penche, 0, 0)),
                      'pos': seq((0, 0, -0.6, 0), (L * 0.15, 0, -1.6, 0), (L * 0.5, 0, 0.4, 0), (L * 0.95, 0, -1.4, 0), (L, 0, -0.6, 0))},
            'tete': {'rot': seq((0, penche, 0, 0), (L * 0.5, penche - 6, 0, 0), (L * 0.95, penche + 5, 0, 0), (L, penche, 0, 0))},
            'patte': {'rot': seq((0, 10, 0, 0), (L * 0.2, 0, 0, 0), (L * 0.4, -38, 0, 0), (L * 0.75, 26, 0, 0), (L, 10, 0, 0))},
            'queue': {'rot': seq((0, 0, 0, 0), (L * 0.5, 12, 0, 0), (L, 0, 0, 0))},
        }), SOL)
    A['walk'], A['run'], A['sprint'] = bonds(0.62, 4, 2), bonds(0.44, 7, 8), bonds(0.34, 8, 12)

    def vol(L, amp):
        return echelles(a(L, True, {
            'corps': {'rot': onde(L, (-10, 0, 0), (2, 0, 0)), 'pos': onde(L, (0, 0, 0), (0, -1.4, 0))},
            'tete': {'rot': onde(L, (10, 0, 0), (-2, 0, 0))},
            'aile': {'rot': onde(L, (0, 0, 4), (8, 0, amp))}, 'aile2': {'rot': onde(L, (0, 0, 0), (0, 0, amp * 0.6), 0.13)},
            'aile3': {'rot': onde(L, (0, 0, -4), (0, 0, amp * 0.6), 0.22)},
            'patte': {'rot': (-70, 0, 0), 'pos': (0, 3, 2)}, 'queue': {'rot': onde(L, (4, 0, 0), (5, 0, 0), 0.3)},
        }), VOL)
    A['vol'] = vol(0.6, 42)
    A['saut'] = A['vol']
    A['attack'] = a(0.6, False, {                                        # coup de bec
        'cou': {'rot': seq((0, 0, 0, 0), (0.16, 20, 0, 0), (0.3, -40, 0, 0), (0.6, 0, 0, 0))},
        'tete': {'rot': seq((0, 0, 0, 0), (0.16, 10, 0, 0), (0.3, -14, 0, 0), (0.6, 0, 0, 0))},
        'machoire': {'rot': seq((0, 0, 0, 0), (0.18, -26, 0, 0), (0.32, 0, 0, 0), (0.6, 0, 0, 0))},
        'corps': {'pos': seq((0, 0, 0, 0), (0.16, 0, 0, 1), (0.3, 0, -1, -3), (0.6, 0, 0, 0))},
    })
    A['cri'] = a(1.4, False, {                                           # pepiement
        'tete': {'rot': seq((0, 0, 0, 0), (0.2, 24, 0, 0), (1.1, 24, 0, 0), (1.4, 0, 0, 0))},
        'machoire': {'rot': {round(0.2 + 0.1 * i, 2): ((-30, 0, 0) if i % 2 else (-4, 0, 0)) for i in range(10)}},
        'queue': {'rot': seq((0, 0, 0, 0), (0.3, 16, 0, 0), (0.6, 4, 0, 0), (0.9, 16, 0, 0), (1.4, 0, 0, 0))},
    })
    A['death'] = echelles(a(1.4, 'hold', {
        'corps': {'rot': seq((0, 0, 0, 0), (0.3, 10, 0, 10), (0.9, 0, 0, 96), (1.4, 0, 0, 96)), 'pos': seq((0, 0, 0, 0), (0.9, 0, -5, 0), (1.4, 0, -5, 0))},
        'tete': {'rot': seq((0, 0, 0, 0), (1.4, -20, 0, 12))}, 'machoire': {'rot': seq((0, 0, 0, 0), (1.4, -18, 0, 0))},
        'patte': {'rot': seq((0, 0, 0, 0), (0.9, 0, 0, 60), (1.4, 0, 0, 60)), 'rot_r': seq((0, 0, 0, 0), (0.9, 0, 0, -100), (1.4, 0, 0, -100))},
    }), SOL)
    return A


def scolopendre():
    n = 15

    def ondule(L, corps, pattes, cycles=1):
        d = {}
        for k in range(1, n + 1):
            if k > 1:
                d['anneau%d' % k] = {'rot': onde(L, (0, 0, 0), (0, corps, 0), k * 0.13, n=12)}
            if k < n:
                f = k * 0.17
                d['pattes%d' % k] = {'rot': onde(L, (0, 0, 0), (0, pattes, pattes * 0.35), f, n=12 * cycles, cycles=cycles),
                                     'rot_r': onde(L, (0, 0, 0), (0, pattes, pattes * 0.35), f + 0.5, n=12 * cycles, cycles=cycles)}
        d['antenne'] = {'rot': onde(L, (0, 0, 0), (7, 9, 0), cycles=cycles, n=12), 'rot_r': onde(L, (0, 0, 0), (7, 9, 0), 0.3, cycles=cycles, n=12)}
        return d
    A = {'idle': a(3.6, True, dict(ondule(3.6, 1.3, 3), tete={'rot': onde(3.6, (0, 0, 0), (2, 8, 0))}, croc={'rot': onde(3.6, (0, 0, 0), (0, 6, 0), cycles=2, n=16)}))}
    A['walk'] = a(1.0, True, ondule(1.0, 3.4, 22))
    A['run'] = a(0.56, True, ondule(0.56, 4.6, 30))
    A['sprint'] = a(0.4, True, ondule(0.4, 5.0, 34))
    A['saut'] = A['run']
    A['attack'] = a(0.7, False, {                                        # la tete se cabre, les forcipules se referment
        'tete': {'rot': seq((0, 0, 0, 0), (0.2, 34, 0, 0), (0.36, -26, 0, 0), (0.7, 0, 0, 0)), 'pos': seq((0, 0, 0, 0), (0.2, 0, 3, 2), (0.36, 0, -1, -5), (0.7, 0, 0, 0))},
        'croc': {'rot': seq((0, 0, 0, 0), (0.2, 0, -44, 0), (0.36, 0, 16, 0), (0.7, 0, 0, 0))},
        'antenne': {'rot': seq((0, 0, 0, 0), (0.2, 26, 0, 0), (0.7, 0, 0, 0))},
    })
    A['cri'] = a(1.4, False, {
        'tete': {'rot': seq((0, 0, 0, 0), (0.3, 30, 0, 0), (0.6, 30, 12, 0), (0.9, 30, -12, 0), (1.4, 0, 0, 0))},
        'croc': {'rot': {0: (0, 0, 0), 0.3: (0, -40, 0), 0.5: (0, 6, 0), 0.7: (0, -40, 0), 0.9: (0, 6, 0), 1.1: (0, -30, 0), 1.4: (0, 0, 0)}},
        'antenne': {'rot': seq((0, 0, 0, 0), (0.4, 24, 20, 0), (0.8, 24, -10, 0), (1.4, 0, 0, 0))},
    })
    mort = {'root': {'rot': seq((0, 0, 0, 0), (0.8, 0, 0, 180), (1.4, 0, 0, 180)), 'pos': seq((0, 0, 0, 0), (0.4, 0, 20, 0), (0.8, 0, 21, 0), (1.4, 0, 21, 0))}}
    for k in range(2, n + 1):
        mort['anneau%d' % k] = {'rot': seq((0, 0, 0, 0), (1.4, 0, 10 if k % 8 < 4 else -10, 0))}
    for k in range(1, n):
        mort['pattes%d' % k] = {'rot': seq((0, 0, 0, 0), (0.9, 0, 0, 0), (1.4, 0, 0, -40))}
    A['death'] = a(1.4, 'hold', mort)
    return A


def araignee():
    def pas(L, amp, leve):
        d = {'corps': {'pos': onde(L, (0, 0, 0), (0, 0.5, 0), cycles=2, n=12), 'rot': onde(L, (0, 0, 0), (0, 2, 1.5))},
             'abdomen': {'rot': onde(L, (0, 0, 0), (2, 3, 0), 0.2)}, 'palpe': {'rot': onde(L, (0, 0, 0), (12, 0, 0), cycles=2, n=12), 'rot_r': onde(L, (0, 0, 0), (-12, 0, 0), cycles=2, n=12)}}
        for k in range(1, 5):                                             # deux groupes de quatre pattes, en alternance
            for g, c in ((0.5 * (k % 2), 'rot'), (0.5 * ((k + 1) % 2), 'rot_r')):
                d.setdefault('patte%d' % k, {})[c] = {round(L * i / 12, 3): (0, amp * _dent(i / 12 + g), leve * max(0.0, _pic(i / 12 + g))) for i in range(13)}
        return d
    A = {'idle': a(4.0, True, {
        'corps': {'pos': onde(4, (0, 0, 0), (0, -0.7, 0))}, 'abdomen': {'rot': onde(4, (0, 0, 0), (2.4, 0, 0))},
        'palpe': {'rot': onde(4, (0, 0, 0), (12, 0, 0), cycles=3, n=24), 'rot_r': onde(4, (0, 0, 0), (12, 0, 0), 0.4, cycles=3, n=24)},
        'croc': {'rot': onde(4, (0, 0, 0), (5, 0, 0), cycles=2, n=16)},
        'patte1': {'rot': seq((0, 0, 0, 0), (2.4, 0, 0, 0), (2.7, 0, 6, 14), (3.0, 0, 0, 0), (4, 0, 0, 0)), 'rot_r': seq((0, 0, 0, 0), (4, 0, 0, 0))},
    })}
    A['walk'], A['run'], A['sprint'] = a(0.9, True, pas(0.9, 13, 12)), a(0.5, True, pas(0.5, 19, 16)), a(0.36, True, pas(0.36, 21, 17))
    A['saut'] = a(0.8, True, dict({'corps': {'rot': (8, 0, 0)}}, **{'patte%d' % k: {'rot': onde(0.8, (0, (1.5 - k) * -9, 14), (0, 0, 4))} for k in range(1, 5)}))
    A['attack'] = a(0.7, False, {                                        # elle se cabre et mord
        'corps': {'rot': seq((0, 0, 0, 0), (0.22, 22, 0, 0), (0.36, -10, 0, 0), (0.7, 0, 0, 0)), 'pos': seq((0, 0, 0, 0), (0.22, 0, 3, 2), (0.36, 0, -1, -6), (0.7, 0, 0, 0))},
        'patte1': {'rot': seq((0, 0, 0, 0), (0.22, 0, 14, 44), (0.36, 0, 16, 4), (0.7, 0, 0, 0))},
        'patte2': {'rot': seq((0, 0, 0, 0), (0.22, 0, 8, 22), (0.36, 0, 8, 0), (0.7, 0, 0, 0))},
        'croc': {'rot': seq((0, 0, 0, 0), (0.22, 44, 0, 8), (0.36, -14, 0, 0), (0.7, 0, 0, 0))},
    })
    A['cri'] = a(1.4, False, {
        'corps': {'rot': seq((0, 0, 0, 0), (0.35, 24, 0, 0), (1.0, 24, 0, 0), (1.4, 0, 0, 0)), 'pos': seq((0, 0, 0, 0), (0.35, 0, 3, 2), (1.0, 0, 3, 2), (1.4, 0, 0, 0))},
        'patte1': {'rot': {0: (0, 0, 0), 0.35: (0, 10, 50), 0.55: (0, 10, 38), 0.75: (0, 10, 50), 0.95: (0, 10, 38), 1.4: (0, 0, 0)}},
        'croc': {'rot': seq((0, 0, 0, 0), (0.35, 40, 0, 10), (1.0, 40, 0, 10), (1.4, 0, 0, 0))},
    })
    mort = {'corps': {'rot': seq((0, 0, 0, 0), (0.5, 0, 0, 90), (0.9, 0, 0, 180), (1.5, 0, 0, 180)), 'pos': seq((0, 0, 0, 0), (0.4, 0, 6, 0), (0.9, 0, 5, 0), (1.5, 0, 5, 0))}}
    for k in range(1, 5):                                                # les pattes se recroquevillent
        mort['patte%d' % k] = {'rot': seq((0, 0, 0, 0), (0.9, 0, 0, 0), (1.5, 0, 0, 24))}
        mort['patte%db' % k] = {'rot': seq((0, 0, 0, 0), (0.9, 0, 0, 0), (1.5, 0, 0, -64))}
    A['death'] = a(1.5, 'hold', mort)
    return A


def _dent(x):
    """Avance rapide (patte levee) puis recul lent au sol."""
    x %= 1
    return -1 + 2 * x / 0.4 if x < 0.4 else 1 - 2 * (x - 0.4) / 0.6


def _pic(x):
    x %= 1
    return 1 - abs(x - 0.2) / 0.2 if x < 0.4 else 0


def colibri():
    H = montures.HOVER

    def vol(L, corps, cou, tete, amp=46):
        return a(L, True, {
            'corps': {'rot': onde(L, (corps, 0, 0), (1.5, 0, 0), n=12), 'pos': onde(L, (0, 6, 0), (0, -1.2, 0), n=12)},
            'cou': {'rot': (cou, 0, 0)}, 'tete': {'rot': (tete, 0, 0)},
            'aile': {'rot': onde(L, (0, 0, H['aile_l'][2]), (0, 20, amp), cycles=6, n=48)},
            'aile2': {'rot': onde(L, (0, 0, 0), (0, 0, amp * 0.45), 0.12, cycles=6, n=48)},
            'aile3': {'rot': onde(L, (0, 0, 10), (0, 0, amp * 0.45), 0.22, cycles=6, n=48)},
            'queue': {'rot': onde(L, (-10, 0, 0), (6, 3, 0), n=12)}, 'filet': {'rot': onde(L, (0, 0, 0), (5, 7, 0), 0.25, n=12)},
        })
    A = {'vol': vol(1.2, 42, -22, -20)}
    A['porte'] = vol(1.2, 8, -4, -4)  # monte : le dos presque a plat, le cavalier assis entre les ailes (feuille/Colibri.java)
    A['idle'] = A['walk'] = A['run'] = A['vol']
    A['attack'] = a(0.6, False, {
        'corps': {'rot': seq((0, 42, 0, 0), (0.15, 54, 0, 0), (0.3, 10, 0, 0), (0.6, 42, 0, 0)), 'pos': seq((0, 0, 6, 0), (0.15, 0, 6, 4), (0.3, 0, 6, -10), (0.6, 0, 6, 0))},
        'tete': {'rot': seq((0, -20, 0, 0), (0.3, 0, 0, 0), (0.6, -20, 0, 0))}, 'cou': {'rot': seq((0, -22, 0, 0), (0.3, -8, 0, 0), (0.6, -22, 0, 0))}})
    A['cri'] = a(1.2, False, {
        'tete': {'rot': seq((0, -20, 0, 0), (0.3, 4, 0, 0), (0.6, 4, 14, 0), (0.9, 4, -14, 0), (1.2, -20, 0, 0))},
        'machoire': {'rot': {round(0.2 + 0.1 * i, 2): ((-16, 0, 0) if i % 2 else (0, 0, 0)) for i in range(9)}}})
    A['death'] = a(1.4, 'hold', {
        'corps': {'rot': seq((0, 42, 0, 0), (0.7, -20, 0, 60), (1.4, 0, 0, 150)), 'pos': seq((0, 0, 6, 0), (0.7, 0, 0, 0), (1.4, 0, -8, 0))},
        'aile': {'rot': seq((0, 0, 0, 24), (0.7, 0, 0, 60), (1.4, 0, 0, 10))}, 'tete': {'rot': seq((0, -20, 0, 0), (1.4, -40, 0, 0))}})
    return A


def bete(n):
    return finir(globals()[n](), montures.build(n), montures.RANGS[n]['e'])


def animations(n):
    return feuille(n) if n in feuillus.RANGS else champignon(n) if n in champignons.RANGS else bete(n)
