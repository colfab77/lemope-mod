"""Animations des huit peuples de la cite : memes noms que les Aubains (repos, marche, course, dort, mange, parle, travaille).

Une pose = la garde de l'espece (l'outil tenu) + un mouvement commun + ce qui n'appartient qu'a elle (pattes, tentacules, queues...).
Seuls les os que le modele possede sont ecrits. Positif en x : le membre part vers l'avant."""
import math

ONDE = lambda p, d=0.0, n=1: math.sin(2 * math.pi * (p * n - d))
DUREES = {'repos': (6.0, 24), 'marche': (1.0, 16), 'course': (.62, 16), 'mange': (1.2, 18), 'parle': (2.6, 26), 'travaille': (1.5, 24), 'dort': (4.0, 12)}
#           pas (degres), rebond, buste penche en course
CORPS = {'arachne': (0, 0, 5), 'encrier': (0, 0, 6), 'veilleur': (0, 0, 12), 'lievre': (30, .9, 14), 'rat': (34, .5, 14), 'fennec': (32, .5, 12), 'porcin': (24, .5, 7), 'tortue': (34, .4, 6)}
CHARGE = ('veilleur', 'fennec', 'porcin')                                     # ils tiennent quelque chose dans la main gauche
ALLURE = {'encrier': 1.5, 'porcin': 1.25, 'tortue': .8, 'rat': .8}


def paliers(p, *k):
    for (a, x), (b, y) in zip(k, k[1:]):
        if a <= p <= b:
            f = (p - a) / (b - a)
            return x + (y - x) * f * f * (3 - 2 * f)
    return k[-1][1]


def commun(nom, p, e):
    amp, saut, penche = CORPS[e]
    r = ONDE(p, 0, 2)
    if nom == 'repos':
        reg = paliers(p, (0, 0), (.28, 0), (.36, 22), (.58, 22), (.68, -14), (.86, -14), (.96, 0), (1, 0))
        return {'torse': (r, 0, 0), 'tete': (-r * .8, reg, 0), 'bras_l': (r * 1.6, 0, ONDE(p, .1, 2) * 1.2), 'bras_r': (r * .8, 0, 0), 'arme': (-r * .8, 0, 0), 'manteau': (ONDE(p, .2, 2) * 1.6, 0, 0)}, 0
    if nom in ('marche', 'course'):
        x = ONDE(p); vite = nom == 'course'
        a = amp * (1.45 if vite else 1); q = penche * (1 if vite else .25)
        lev = lambda d: max(0, math.sin(2 * math.pi * (p - d) + math.pi / 2)) ** 1.4
        b = max(a, 14); g = .3 if e in CHARGE else 1                          # une main gauche chargee balance moins
        return {'cuisse_l': (x * a, 0, 0), 'cuisse_r': (-x * a, 0, 0), 'tibia_l': (-lev(0) * a * .9, 0, 0), 'tibia_r': (-lev(.5) * a * .9, 0, 0),
                'bassin': (0, x * 4, 0), 'torse': (-q + ONDE(p, 0, 2) * 1.2, -x * 6, x * 1.2), 'tete': (q * .8 - ONDE(p, 0, 2), x * 3, 0),
                'bras_l': (-x * b * .9 * g, 0, 0), 'avbras_l': ((b * .4 - x * 7) * g, 0, 0), 'bras_r': (x * b * .28, 0, 0), 'arme': (-x * b * .28 + q, 0, 0),
                'manteau': (-b * .45 + ONDE(p, .15, 2) * 5, 0, x * 3), 'hotte': (ONDE(p, .1, 2) * 1.8, 0, x * 1.2)}, -abs(x) * saut * (2 if vite else 1)
    if nom == 'mange':
        m = max(0, ONDE(p, 0, 3))
        return {'bras_r': (68 + m * 5, 0, 24), 'avbras_r': (58 + m * 8, 0, 14), 'tete': (-8 + ONDE(p, .1, 3) * 3, -5, 0), 'machoire': (-m * 12, 0, 0), 'torse': (-3, 0, 0)}, 0
    if nom == 'parle':
        g = (.45 if e in CHARGE else 1) * paliers(p, (0, 0), (.12, 1), (.42, 1), (.55, 0), (.62, .8), (.88, .8), (1, 0))
        return {'bras_l': (g * 38 + ONDE(p, 0, 4) * g * 9, 0, g * 14), 'avbras_l': (g * 40 + ONDE(p, .15, 4) * g * 12, 0, ONDE(p, 0, 4) * g * 12), 'tete': (ONDE(p, 0, 4) * 3.4, ONDE(p) * 9, ONDE(p, .2, 2) * 4),
                'machoire': (-max(0, ONDE(p, 0, 7)) * 14, 0, 0), 'torse': (r * 1.4, ONDE(p) * 4, 0)}, 0
    if nom == 'travaille':
        b = paliers(p, (0, 0), (.42, 1), (.50, 1), (.62, -.55), (.74, -.55), (1, 0))
        return {'bras_r': (b * 70, 0, 0), 'avbras_r': (-b * 12, 0, 0), 'arme': (-b * 8 if b > 0 else b * 60, 0, 0), 'bras_l': (b * 24 + 12, 0, 0), 'avbras_l': (24, 0, 0), 'torse': (b * 9, b * 9, 0), 'tete': (-b * 5, -b * 7, 0), 'manteau': (ONDE(p, .1) * 4, 0, 0)}, b * .4
    return {'torse': (ONDE(p) * 1.2, 0, 0), 'tete': (-ONDE(p) - 3, 8, 0)}, 0


def arachne(nom, p, o):
    for i in range(4):
        for s, c in ((1, '_l'), (-1, '_r')):
            d = .5 * ((i + (s < 0)) % 2)
            if nom in ('marche', 'course'):                                 # quatre pattes posees, quatre levees
                k = 1.5 if nom == 'course' else 1
                o['patte%d%s' % (i, c)] = (0, ONDE(p, d) * 13 * k * -s, s * max(0, math.cos(2 * math.pi * (p - d))) * 13 * k)
            elif nom == 'dort':                                             # repliees contre le corps
                o['patte%d%s' % (i, c)] = (0, 0, -s * 22)
            else:
                t = max(0, ONDE(p, i * .23 + (s < 0) * .4)) ** 8            # une patte tapote de temps en temps
                o['patte%d%s' % (i, c)] = (0, 0, s * (t * 7 + ONDE(p, i * .1, 2) * .8))
    o['abdomen'] = (ONDE(p, .1, 2) * (3 if nom in ('marche', 'course') else 1.6), ONDE(p, .15) * 4 if nom in ('marche', 'course') else 0, 0)
    f = 14 if nom in ('travaille', 'mange') else 5
    o['petit_l'], o['petit_r'] = (ONDE(p, 0, 3) * f, 0, 0), (ONDE(p, .5, 3) * f, 0, 0)     # les petits bras filent


def encrier(nom, p, o):
    v = nom in ('marche', 'course')
    for k, (x, z) in enumerate(((2, 5), (4, 2), (2, -2), (-2, -2), (-4, 1), (-2, 5))):
        a = (13 if nom == 'course' else 10 if v else 3) * ONDE(p, k / 6, 1)
        n = math.hypot(x, z - 1.5)
        o['jambe%d' % k] = (a * (z - 1.5) / n + (ONDE(p, k / 6 + .25) * 9 if v else 0), 0, -a * x / n)
    for i, n in enumerate(('tent_l_h', 'tent_r_h', 'tent_l_b', 'tent_r_b')):
        f = 9 if nom in ('travaille', 'parle') else 5
        o[n] = (ONDE(p, i * .22, 1 if nom == 'repos' else 2) * f, ONDE(p, i * .3) * f * .8, 0)


def veilleur(nom, p, o):
    a = 14 if nom in ('marche', 'course') else 5
    n = 1 if nom in ('marche', 'course') else 2
    o['arme_g'] = (ONDE(p, .1, n) * a, 0, ONDE(p, .3, n) * a * .6)


def lievre(nom, p, o):
    o['oreille_l'], o['oreille_r'] = (ONDE(p, .1, 2) * 4 + 9 * max(0, ONDE(p, .2)) ** 10, 0, 0), (ONDE(p, .2, 2) * 4, 0, 0)
    o['echarpe'] = (ONDE(p, .2, 2) * 5, ONDE(p, .1) * 6, 0)
    if nom == 'course':                                                     # il bondit, les deux pattes ensemble
        x, l = ONDE(p), max(0, math.cos(2 * math.pi * p))
        o.update({'cuisse_l': (x * 44, 0, 0), 'cuisse_r': (x * 44 - 6, 0, 0), 'tibia_l': (-l * 30, 0, 0), 'tibia_r': (-l * 30, 0, 0), 'pied_l': (l * 24, 0, 0), 'pied_r': (l * 24, 0, 0), 'bassin': (-x * 6, 0, 0)})
        o['oreille_l'] = o['oreille_r'] = (-34 + ONDE(p, .15) * 12, 0, 0)


def queues(nom, p, o):
    v = nom in ('marche', 'course')
    for i in (1, 2, 3):
        o['queue%d' % i] = (ONDE(p, .1 * i, 2) * 2, ONDE(p, .13 * i, 1 if v else 2) * (9 if v else 5), 0)
    t = max(0, ONDE(p, .1)) ** 12
    o['oreille_l'], o['oreille_r'] = (0, 0, t * 14 + ONDE(p, 0, 2) * 2), (0, 0, -max(0, ONDE(p, .6)) ** 12 * 14 - ONDE(p, 0, 2) * 2)


PROPRE = {'arachne': arachne, 'encrier': encrier, 'veilleur': veilleur, 'lievre': lievre, 'rat': queues, 'fennec': queues, 'porcin': queues, 'tortue': lambda *a: None}
VOL = 3                                                                     # le Veilleur flotte (unites avant mise a l'echelle)


def garde(e, nom, pose):
    b = {k: tuple(v[:3]) for k, v in pose.items() if k != 'root'}
    if nom in ('marche', 'course'):
        for k in ('cuisse_l', 'cuisse_r'):
            b.pop(k, None)
        if e not in CHARGE:
            b['bras_l'], b['avbras_l'] = (0, 0, b.get('bras_l', (0, 0, 0))[2]), (6, 0, 0)
    elif nom == 'mange':
        b.pop('bras_r', None); b.pop('avbras_r', None)
    elif nom == 'dort':
        b = {'bras_l': (6, 0, 6), 'bras_r': (6, 0, -6), 'avbras_l': (8, 0, 0), 'avbras_r': (8, 0, 0)}
    return b


CACHES = {'mange': ('arme',), 'dort': ('arme', 'arme_g', 'hotte')}          # ce qu'il pose pour manger, pour dormir


def jeu(e, m, pose, ech, anims):
    out = {}
    for nom, (L, n) in DUREES.items():
        if nom in ('marche', 'course'):
            L = round(L * ALLURE.get(e, 1), 2)
        b, os_ = garde(e, nom, pose), {}
        for i in range(n + 1):
            p, t = i / n, round(L * i / n, 3)
            o, y = commun(nom, p, e)
            o = dict(o); PROPRE[e](nom, p, o)
            if e == 'veilleur' and nom != 'dort':
                y = VOL + ONDE(p, 0, 1 if nom in ('marche', 'course') else 2) * .9
            if e == 'lievre' and nom == 'course':
                y = max(0, math.cos(2 * math.pi * p)) * 5
            for k in set(o) | set(b):
                if k in m.by_name:
                    os_.setdefault(k, {'rot': {}})['rot'][t] = tuple(u + w for u, w in zip(b.get(k, (0, 0, 0)), o.get(k, (0, 0, 0))))
            os_.setdefault('root', {'pos': {}})['pos'][t] = (0, y * ech, 0)
        a = anims.anim(L, True, os_, ())
        for k in CACHES.get(nom, ()):
            if k in m.by_name:
                a['bones'].setdefault(k, {})['scale'] = {'0.00': {'vector': [.001, .001, .001]}}
        out[nom] = a
    return anims.lisser(out)
