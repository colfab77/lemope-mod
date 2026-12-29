"""Animations des Aubains : un jeu par corps (cornu, masque, fele), commun a toutes leurs tetes.

Chaque pose repart de la garde de aubains.pose (l'outil tenu devant) et y ajoute un mouvement ; seuls les os que tous les
modeles d'un corps possedent sont animes. Noms : repos, marche, course, dort, mange, parle, travaille."""
import math
import chemins_aubains  # noqa: F401
import aubains as A
from anims import anim, lisser

OS = ('bassin', 'torse', 'cou', 'tete', 'cuisse_l', 'cuisse_r', 'tibia_l', 'tibia_r', 'bras_l', 'bras_r', 'avbras_l', 'avbras_r', 'arme', 'manteau', 'pagne', 'robe', 'hotte', 'lanterne')
PORTES = {'cornu': ('arme',), 'masque': ('arme', 'hotte'), 'fele': ('arme',)}      # ce qu'on pose avant de dormir
ABSENTS = {'cornu': ('robe', 'hotte', 'lanterne'), 'masque': ('tibia_l', 'tibia_r', 'manteau', 'pagne'), 'fele': ('robe', 'hotte', 'lanterne')}


def s(p, d=0.0, n=1):
    """Onde : p de 0 a 1 dans la boucle, d le retard, n le nombre de tours."""
    return math.sin(2 * math.pi * (p * n - d))


def paliers(p, *k):
    """Valeur entre des paliers (p, v), adoucie."""
    for (a, x), (b, y) in zip(k, k[1:]):
        if a <= p <= b:
            f = (p - a) / (b - a)
            return x + (y - x) * f * f * (3 - 2 * f)
    return k[-1][1]


def repos(p, c):
    r = s(p, 0, 2)
    return {'torse': (r * 1.0, 0, 0), 'tete': (r * -.8 + paliers(p, (0, 0), (.3, 0), (.36, -4), (.6, -4), (.68, 0), (1, 0)), paliers(p, (0, 0), (.28, 0), (.36, 22), (.58, 22), (.68, -14), (.86, -14), (.96, 0), (1, 0)), 0),
            'bras_l': (r * 1.6, 0, s(p, .1, 2) * 1.4), 'bras_r': (r * .8, 0, 0), 'arme': (r * -.8, 0, 0), 'manteau': (s(p, .2, 2) * 1.6, 0, 0), 'pagne': (s(p, .1, 2) * 1.2, 0, 0), 'robe': (0, 0, s(p, .1, 2) * .8),
            'lanterne': (s(p, 0, 2) * 5, 0, s(p, .25, 2) * 4)}, (0, r * -.12, 0)


def pas(amp, penche, saut):
    def f(p, c):
        x = s(p)
        lev = lambda d: max(0, math.sin(2 * math.pi * (p - d) + math.pi / 2)) ** 1.4      # genou plie quand la jambe revient
        o = {'cuisse_l': (x * amp, 0, 0), 'cuisse_r': (-x * amp, 0, 0), 'tibia_l': (-lev(0) * amp * 1.1, 0, 0), 'tibia_r': (-lev(.5) * amp * 1.1, 0, 0),
             'bassin': (0, x * 4, 0), 'torse': (-penche + s(p, 0, 2) * 1.2, -x * 7, x * 1.4), 'tete': (penche * .8 - s(p, 0, 2) * 1.0, x * 3, 0),
             'bras_l': (-x * amp * .95, 0, 0), 'avbras_l': (amp * .5 + -x * 8, 0, 0), 'bras_r': (x * amp * .28, 0, 0), 'arme': (-x * amp * .28 + penche, 0, 0),
             'manteau': (-amp * .45 + s(p, .15, 2) * 5, 0, x * 3), 'pagne': (amp * .2 + abs(x) * amp * .45, 0, 0), 'robe': (0, x * 5, x * 3.4), 'lanterne': (s(p, 0, 2) * 14, 0, x * 10), 'hotte': (s(p, .1, 2) * 1.6, 0, 0)}
        return o, (0, -abs(x) * saut + saut * .4, 0)
    return f


def mange(p, c):
    m = max(0, s(p, 0, 3))
    haut = 74 if c != 'masque' else 40
    return {'bras_r': (haut + m * 5, 0, 30), 'avbras_r': (62 + m * 8, 0, 16), 'tete': (-9 + s(p, .1, 3) * 3, -6, 0), 'torse': (-3, 0, 0)}, (0, 0, 0)


def parle(p, c):
    g = paliers(p, (0, 0), (.12, 1), (.42, 1), (.55, 0), (.62, .8), (.88, .8), (1, 0))
    return {'bras_l': (g * 40 + s(p, 0, 4) * g * 9, 0, g * 14), 'avbras_l': (g * 46 + s(p, .15, 4) * g * 12, 0, s(p, 0, 4) * g * 14), 'tete': (s(p, 0, 4) * 3.4, s(p, 0, 1) * 9, s(p, .2, 2) * 4), 'torse': (s(p, 0, 2) * 1.4, s(p) * 4, 0)}, (0, 0, 0)


def travaille(p, c):
    """L'outil se leve, frappe, puis revient."""
    b = paliers(p, (0, 0), (.42, 1), (.50, 1), (.62, -.55), (.74, -.55), (1, 0))
    return {'bras_r': (b * 74, 0, 0), 'avbras_r': (-b * 14, 0, 0), 'arme': (-b * 8 if b > 0 else b * 70, 0, 0), 'bras_l': (b * 26 + 14, 0, 0), 'avbras_l': (30, 0, 0), 'torse': (b * 9, b * 9, 0), 'tete': (-b * 5, -b * 7, 0), 'manteau': (s(p, .1) * 4, 0, 0)}, (0, b * .5, 0)


def dort(p, c):
    r = s(p)
    return {'torse': (r * 1.2, 0, 0), 'tete': (r * -1 - 4, 10, 0)}, (0, 0, 0)


GESTES = {'repos': (6.0, 24, repos), 'marche': (1.0, 16, pas(27, 3, .5)), 'course': (.62, 16, pas(42, 13, 1.1)), 'mange': (1.2, 18, mange), 'parle': (2.6, 26, parle), 'travaille': (1.5, 24, travaille), 'dort': (4.0, 12, dort)}


def garde(c, nom):
    b = {k: v[:3] for k, v in A.pose(c).items()}
    if nom in ('marche', 'course'):
        b.pop('cuisse_l', None); b.pop('cuisse_r', None)
        b['bras_l'], b['avbras_l'] = (0, 0, 8), (6, 0, 0)
    elif nom == 'mange':
        b.pop('bras_r'); b.pop('avbras_r')
    elif nom == 'dort':
        b = {'bras_l': (6, 0, 6), 'bras_r': (6, 0, -6), 'avbras_l': (8, 0, 0), 'avbras_r': (8, 0, 0)}
    return b


def jeu(c, e):
    """Toutes les animations d'un corps ; e : l'echelle du modele (les positions la suivent)."""
    out = {}
    for nom, (L, n, f) in GESTES.items():
        b, os_ = garde(c, nom), {}
        for i in range(n + 1):
            t = round(L * i / n, 3)
            d, pos = f(i / n, c)
            for o in OS:
                if o in ABSENTS[c] or o not in b and o not in d:
                    continue
                x, y = b.get(o, (0, 0, 0)), d.get(o, (0, 0, 0))
                os_.setdefault(o, {'rot': {}})['rot'][t] = tuple(u + w for u, w in zip(x, y))
            os_.setdefault('root', {'pos': {}})['pos'][t] = tuple(u * e for u in pos)
        a = anim(L, True, os_, ())
        if nom in ('dort', 'mange'):                                       # il mange de la main droite, l'outil pose
            for o in PORTES[c] if nom == 'dort' else ('arme',):
                a['bones'].setdefault(o, {})['scale'] = {'0.00': {'vector': [.001, .001, .001]}}
        out[nom] = a
    return lisser(out)
