"""Les Flakes (idee 39) : petit peuple craintif des Plaines des Pommiers.

On garde ce qui fait leur charme (peau vert sombre, chapeau de paille pointu, le chef porte sur sa natte par les siens)
en plus travaille : grands yeux d'ambre dans l'ombre du chapeau, longues oreilles, mains griffues de fouisseurs, manteau de
paille et tissus rapieces. Quand ils ont peur ils se roulent en boule : on ne voit plus qu'une meule de foin.
"""
import math
from formes_bestiaire import Atelier, P, cote

PAL = {
    'peau': ('peau', (58, 112, 104), {'ton2': (46, 92, 90)}),
    'peau_c': ('peau', (104, 154, 130), {'ton2': (84, 132, 116)}),
    'peau_s': ('peau', (36, 74, 74), {'ton2': (28, 60, 62)}),
    'griffe': ('corne', (44, 36, 40)),
    'oeil': ('oeil', (255, 190, 70), {'pupille': (30, 20, 16)}),
    'vide': ('uni', (18, 26, 30)),
    'paille': ('paille', (222, 182, 88), {}),
    'paille_s': ('paille', (184, 142, 62), {}),
    'frange': ('paille', (206, 164, 76), {'frange': True}),
    'ruban': ('tissu', (166, 52, 46)),
    'toile': ('tissu', (112, 84, 62), {'galon': (166, 124, 76)}),
    'piece': ('tissu', (74, 92, 116)),
    'corde': ('bois', (176, 142, 92)),
    'bois': ('bois', (104, 74, 50)),
    'osier': ('paille', (150, 108, 62), {}),
    'pomme': ('peau', (196, 44, 40), {'ton2': (224, 92, 52)}),
    'pomme_or': ('lueur', (255, 200, 70)),
    'feuille': ('peau', (92, 146, 58), {'ton2': (72, 122, 48)}),
    'fer': ('metal', (150, 154, 166), {'ton2': (120, 88, 66)}),
    'poil': ('poil', (214, 208, 190), {'ton2': (188, 182, 166)}),
    'os': ('os', (222, 210, 180), {'ton2': (184, 168, 136)}),
}
ROUX = dict(PAL)
ROUX.update({'peau': ('peau', (142, 112, 70), {'ton2': (122, 92, 58)}), 'peau_c': ('peau', (184, 154, 104), {'ton2': (164, 134, 90)}),
             'peau_s': ('peau', (96, 72, 50), {'ton2': (80, 60, 42)}), 'ruban': ('tissu', (58, 98, 128)), 'oeil': ('oeil', (150, 232, 160), {'pupille': (20, 30, 20)})})


def chapeau(a, o, c, r, h, tours, mat='paille', bord=1.0):
    """Cone de paille a huit pans, en rangs qui se recouvrent ; le dernier rang est effiloche."""
    x, y, z = c
    pente = math.degrees(math.atan2(h, r))
    for t in range(tours):
        r0, r1 = r * t / float(tours), r * (t + 1.12) / tours
        L = (r1 - r0) / math.cos(math.radians(pente))
        rm = (r0 + r1) / 2
        ym = y + h * (1 - rm / r)
        w = 2 * r1 * math.tan(math.radians(22.5)) * 0.97
        for k in range(8):
            g = 45.0 * k + (t % 2) * 5
            s_, c_ = math.sin(math.radians(g)), math.cos(math.radians(g))
            m = mat if (t + k) % 3 else 'paille_s'
            a.bloc(o, (x + s_ * rm, ym + (tours - t) * 0.12, z + c_ * rm), (w, 0.9, L), m, (pente, g, 0))
            if t == tours - 1:
                for j in (-0.3, 0.25):
                    a.m.segment(o, [x + s_ * r1 * 0.95 + c_ * w * j, y - 0.1, z + c_ * r1 * 0.95 - s_ * w * j],
                                (s_, -0.9 - (k % 2) * 0.3, c_), 1.5 + (k % 3) * 0.4, w * 0.3, 0.35, 'paille_s' if j > 0 else mat)
    # noeud du sommet : ruban et gerbe
    a.bloc(o, (x, y + h * 0.90, z), (r * 0.36, h * 0.16, r * 0.36), 'ruban', (0, 22, 0))
    for k in range(6):
        g = math.radians(60 * k)
        a.meche(o, [x, y + h * 0.95, z], (math.sin(g) * 0.42, 1, math.cos(g) * 0.42), h * 0.42, r * 0.16, mat, ep=r * 0.10)


def corps(a, chef=False):
    a.os('root', None, [0, 0, 0])
    a.os('bassin', 'root', [0, 4.6, 0])
    b = 'bassin'
    a.bloc(b, (0, 5, 0), (5.2, 2.2, 4), 'toile')
    for s in (1, -1):
        c, t = 'cuisse_' + cote(s), 'pied_' + cote(s)
        a.os(c, b, P(s, 1.5, 4.6, 0))
        a.cote(c, s, (1.6, 3.0, 0), (1.9, 3.6, 2.1), 'peau')
        a.cote(c, s, (1.6, 1.7, 0), (2.2, 1.0, 2.4), 'corde')
        a.os(t, c, P(s, 1.6, 1.2, 0))
        a.cote(t, s, (1.7, 0.6, -0.9), (2.5, 1.2, 3.8), 'peau_s', (0, -8, 0))
        for k in range(3):
            a.cote(t, s, (0.95 + k * 0.85, 0.4, -3.0), (0.55, 0.7, 0.9), 'griffe')
    a.os('torse', b, [0, 5.6, 0])
    t = 'torse'
    a.bloc(t, (0, 7.7, 0.1), (4.8, 4.8, 3.6), 'toile', (-4, 0, 0))
    a.bloc(t, (-1.1, 6.9, -1.9), (1.6, 1.7, 0.3), 'piece', (0, 0, 8))
    a.bloc(t, (0, 5.9, 0), (5.4, 0.9, 4.2), 'corde')
    a.bloc(t, (1.4, 5.0, -2.2), (0.8, 2.2, 0.4), 'corde', (0, 0, 10))
    # manteau de paille : deux rangs de franges sur les epaules et le dos
    for rang, (y, r, L) in enumerate(((9.6, 2.5, 4.6), (10.4, 1.9, 3.4))):
        for k in range(9):
            g = math.radians(-128 + k * 32)
            dx, dz = math.sin(g), math.cos(g)
            a.bloc(t, (dx * (r + L * 0.20), y - L * 0.42, dz * (r + L * 0.12)), (2.1, L, 0.5), 'frange' if k % 2 else 'paille_s',
                   (-24, math.degrees(g), 0))
    a.bloc(t, (0, 10.2, -1.6), (3.0, 1.0, 1.0), 'ruban')
    # bras longs, mains de fouisseur
    for s in (1, -1):
        n, v = 'bras_' + cote(s), 'avbras_' + cote(s)
        a.os(n, t, P(s, 2.7, 9.6, 0), (6, 0, s * 12))
        a.cote(n, s, (2.9, 8.0, 0), (1.5, 3.6, 1.6), 'peau')
        a.os(v, n, P(s, 2.9, 6.4, 0), (26, 0, 0))
        a.cote(v, s, (2.9, 5.0, 0), (1.6, 3.4, 1.7), 'peau')
        a.cote(v, s, (2.9, 4.6, 0), (1.9, 1.5, 2.0), 'corde')
        a.cote(v, s, (2.9, 3.2, -0.1), (2.0, 1.5, 2.1), 'peau_s')
        for k in range(3):
            a.cote(v, s, (2.9, 2.2, -0.9 + k * 0.75), (0.7, 1.1, 0.5), 'griffe')
    a.os('main', 'avbras_r', [-2.9, 3.2, -0.2])
    # ---------------------------------------------------------------- tete large, enfoncee dans les epaules
    a.os('tete', t, [0, 10.2, -0.4])
    h = 'tete'
    a.bloc(h, (0, 12.6, -0.6), (7.0, 4.8, 5.4), 'peau')
    a.bloc(h, (0, 11.0, -3.2), (4.6, 2.2, 1.4), 'peau_c')                               # museau court
    a.bloc(h, (0, 11.9, -3.95), (1.5, 0.8, 0.5), 'griffe')
    a.bloc(h, (0, 10.4, -3.95), (2.8, 0.35, 0.2), 'vide')
    a.bloc(h, (0, 14.2, -2.9), (6.4, 1.0, 1.2), 'peau_s', (10, 0, 0))                    # arcade
    for s in (1, -1):
        a.cote(h, s, (1.85, 12.75, -3.32), (2.5, 2.2, 0.3), 'vide')
        a.cote(h, s, (1.8, 12.75, -3.5), (1.9, 1.7, 0.3), 'oeil')
        a.corne(h, P(s, 1.1, 10.3, -4.0), (0, 1, 0), 0.8, 0.4, 'os', n=1)                # petites dents
        a.cote(h, s, (3.2, 11.0, -2.4), (1.2, 1.6, 1.6), 'peau_c')
        o = 'oreille_' + cote(s)
        a.os(o, h, P(s, 3.4, 12.6, 0))
        a.cote(o, s, (4.9, 12.0, 0.2), (3.6, 2.6, 0.8), 'peau', (0, -14, -24))
        a.cote(o, s, (4.9, 12.0, -0.25), (2.9, 1.5, 0.3), 'peau_c', (0, -14, -24))
        a.cote(o, s, (7.2, 10.8, 0.7), (2.6, 1.7, 0.6), 'peau', (0, -14, -34))
        a.cote(o, s, (6.0, 10.6, 0.3), (0.5, 1.0, 0.9), 'os')                            # anneau d'os
    a.os('chapeau', h, [0, 14.4, 0])


def bras_tendu(a):
    """Bras droit tendu devant, pour qu'un long manche passe devant le bord du chapeau."""
    a.m.by_name['bras_r'].rotation = [62, 0, -14]
    a.m.by_name['avbras_r'].rotation = [22, 0, 0]
    a.m.by_name['main'].rotation = [-88, 0, 10]


def pomme(a, o, c, k=1.0, mat='pomme'):
    a.bloc(o, c, (2.0 * k, 1.8 * k, 2.0 * k), mat, (0, 20, 0))
    a.bloc(o, (c[0], c[1] + 1.1 * k, c[2]), (0.35, 0.7 * k, 0.35), 'bois')
    a.bloc(o, (c[0] + 0.5 * k, c[1] + 1.2 * k, c[2]), (0.9 * k, 0.25, 0.5 * k), 'feuille', (0, 20, 20))


def cueilleur():
    """Hotte d'osier pleine de pommes, serpe."""
    a = Atelier('flake_cueilleur')
    corps(a)
    chapeau(a, 'chapeau', (0, 15.0, 0.5), 8.0, 6.6, 3)
    a.os('hotte', 'torse', [0, 9, 3])
    o = 'hotte'
    a.bloc(o, (0, 7.4, 4.8), (5.2, 5.6, 3.6), 'osier', (-6, 0, 0))
    a.bloc(o, (0, 10.0, 5.1), (6.0, 0.9, 4.4), 'corde', (-6, 0, 0))
    a.bloc(o, (0, 5.4, 4.7), (5.6, 0.7, 4.0), 'corde', (-6, 0, 0))
    for x, y, z in ((-1.5, 10.9, 4.4), (1.3, 10.8, 5.4), (0.2, 11.5, 4.6)):
        pomme(a, o, (x, y, z), 0.95)
    m = 'main'
    a.poutre(m, [-2.9, 3.2, 1.4], [-2.9, 3.2, -3.6], 0.7, 0.7, 'bois')
    q, d = [-2.9, 3.2, -3.4], [0, 0.35, -1]
    for k in range(5):                                                                 # lame de serpe
        n = math.sqrt(sum(x * x for x in d))
        d = [x / n for x in d]
        a.m.segment(m, q, d, 1.6, 0.35, 1.1 - k * 0.17, 'fer')
        q = [q[i] + d[i] * 1.4 for i in range(3)]
        d = [0, d[1] + 0.55 * (-d[2] if k < 3 else 0.6), d[2] + 0.5 * abs(d[1])]
    return a.m


def semeur():
    """Grande houe, sacoche de graines."""
    a = Atelier('flake_semeur')
    corps(a)
    chapeau(a, 'chapeau', (0, 15.0, 0.5), 7.4, 7.6, 3)
    a.bloc('torse', (2.6, 5.2, -0.6), (1.6, 2.6, 2.8), 'piece', (0, 0, 8))
    a.bloc('torse', (2.7, 6.4, -0.6), (1.9, 0.8, 3.1), 'corde', (0, 0, 8))
    a.bloc('torse', (0, 8.2, -2.0), (0.8, 6.4, 0.4), 'corde', (0, 0, -36))
    bras_tendu(a)
    m = 'main'
    b0, b1 = [-2.9, -4.6, 0.6], [-2.9, 15.4, -2.6]
    a.poutre(m, b0, b1, 0.8, 0.8, 'bois')
    a.bloc(m, (-2.9, 15.2, -2.6), (1.5, 1.5, 1.5), 'corde', (-10, 0, 0))
    a.bloc(m, (-2.9, 14.6, -5.0), (2.8, 0.5, 4.4), 'fer', (-20, 0, 0))
    a.bloc(m, (-2.9, 15.6, -1.2), (0.8, 0.8, 1.8), 'fer', (-12, 0, 0))
    return a.m


def petit(a, o, x, z, i):
    """Un porteur sous la natte : on ne voit que ses yeux, ses oreilles et ses pieds."""
    n = 'porteur%d' % i
    a.os(n, o, [x, 0, z])
    a.bloc(n, (x, 3.6, z), (3.8, 3.6, 3.6), 'peau')
    a.bloc(n, (x, 3.0, z - 2.0), (2.4, 1.2, 0.6), 'peau_c')
    a.bloc(n, (x, 1.6, z), (3.2, 1.2, 3.0), 'toile')
    for s in (1, -1):
        a.bloc(n, (x + s * 1.0, 4.4, z - 1.9), (1.3, 1.3, 0.3), 'oeil')
        a.bloc(n, (x + s * 2.6, 3.8, z), (2.2, 1.3, 0.6), 'peau', (0, 0, s * -24))
        a.bloc(n, (x + s * 0.9, 0.5, z - 0.4), (1.3, 1.0, 2.0), 'peau_s')
        a.bloc(n, (x + s * 1.9, 5.4, z), (0.9, 2.6, 0.9), 'peau')                         # bras leves


def chef():
    """Le vieux chef, debout sur sa natte portee par six Flakes ; crosse a pomme d'or."""
    a = Atelier('flake_chef')
    corps(a, True)
    # tout le chef monte sur la natte
    a.m.by_name['root'].pivot = [0, 0, 0]
    chapeau(a, 'chapeau', (0, 15.0, 0.5), 8.8, 9.4, 4)
    for k in range(8):                                                                 # talismans qui pendent du bord
        g = math.radians(45 * k + 22.5)
        x, z = math.sin(g) * 8.2, math.cos(g) * 8.2 + 0.5
        a.bloc('chapeau', (x, 13.4, z), (0.3, 2.4, 0.3), 'corde')
        a.bloc('chapeau', (x, 11.6, z), (1.5, 2.2, 0.3), 'ruban' if k % 2 else 'os', (0, math.degrees(g), 0))
    h = 'tete'
    for s in (1, -1):                                                                   # moustache et sourcils blancs
        a.meche(h, P(s, 0.7, 11.2, -4.2), (s * 0.7, -1, -0.1), 6, 1.6, 'poil', ep=0.7)
        a.meche(h, P(s, 1.0, 14.0, -3.8), (s * 1, -0.25, -0.2), 4, 1.1, 'poil', ep=0.6)
    a.meche(h, [0, 10.2, -3.6], (0, -1, -0.12), 7.4, 2.6, 'poil', ep=1.1)
    a.bloc('torse', (0, 7.4, -2.15), (2.2, 5.6, 0.4), 'ruban', (-4, 0, 0))
    for k in range(5):
        a.bloc('torse', (-1.8 + k * 0.9, 9.2 - (2 - abs(k - 2)) * 0.5, -2.5), (0.8, 0.8, 0.6), 'os' if k != 2 else 'pomme_or')
    # crosse
    m = 'main'
    bras_tendu(a)
    a.poutre(m, [-2.9, -4.4, 0.6], [-2.9, 13.6, -2.2], 0.9, 0.9, 'bois')
    q, d = [-2.9, 13.4, -2.2], [0, 0.98, -0.2]
    for k in range(7):
        n = math.sqrt(sum(x * x for x in d))
        d = [x / n for x in d]
        a.m.segment(m, q, d, 1.7, 0.9 - k * 0.04, 0.9 - k * 0.04, 'bois')
        q = [q[i] + d[i] * 1.5 for i in range(3)]
        g = math.radians(-34)
        d = [0, d[1] * math.cos(g) + d[2] * math.sin(-g) * -1, d[2] * math.cos(g) + d[1] * math.sin(g)]
    pomme(a, m, (-2.9, q[1] + 0.2, q[2] - 0.2), 0.9, 'pomme_or')
    # on souleve le chef, puis on glisse la natte et ses porteurs dessous
    for b in a.m.bones:
        if b.name != 'root':
            b.pivot[1] += 7.6
        for c in b.cubes:
            c.origin[1] += 7.6
            if c.pivot:
                c.pivot = [c.pivot[0], c.pivot[1] + 7.6, c.pivot[2]]
    a.os('natte', 'root', [0, 6.6, 0])
    o = 'natte'
    for k in range(5):
        a.bloc(o, (-8 + k * 4, 6.9, 0), (3.9, 0.9, 15), 'paille' if k % 2 else 'paille_s')
    for z in (-6.6, 0, 6.6):
        a.bloc(o, (0, 6.4, z), (22, 0.7, 0.9), 'bois')
    for z in (-7.6, 7.6):
        a.bloc(o, (0, 6.0, z), (19, 2.4, 0.4), 'frange')
    for s in (1, -1):
        for dx, dz in ((8.0, 5.4), (6.0, 6.0)):
            pomme(a, o, (s * dx, 8.3, dz), 0.9)
    for i, (x, z) in enumerate(((-6.6, -4.6), (0, -5.2), (6.6, -4.6), (-6.6, 4.4), (0, 4.8), (6.6, 4.4))):
        petit(a, 'root', x, z, i + 1)
    return a.m


# enfoui jusqu'aux yeux : le corps descend dans la terre, le chapeau se pose au sol comme une meule
CACHE = {'bassin': (0, 0, 0, 0, -11.8, 0), 'chapeau': (3, 0, 0, 0, -2.7, 0), 'bras_l': (20, 0, -10, 0, 0, 0), 'bras_r': (20, 0, 10, 0, 0, 0),
         'oreille_l': (0, 0, -40, -2, 0, 0), 'oreille_r': (0, 0, 40, 2, 0, 0)}
PEUR = {'torse': (-12, 0, 0, 0, 0, 0), 'tete': (4, 24, 0, 0, 0, 0), 'chapeau': (-6, 0, 0, 0, -0.6, 0), 'bras_l': (96, 0, -26, 0, 0, 0), 'avbras_l': (50, 0, 0, 0, 0, 0),
        'bras_r': (60, 0, 20, 0, 0, 0), 'cuisse_l': (10, 0, 0, 0, 0, 0), 'cuisse_r': (-16, 0, 0, 0, 0, 0), 'oreille_l': (0, 0, -22, 0, 0, 0), 'oreille_r': (0, 0, 22, 0, 0, 0)}


def vues():
    c, s, k = cueilleur(), semeur(), chef()
    cache = cueilleur()                                                                # motte d'herbe pour l'apercu seulement
    at = Atelier('x')
    at.m = cache
    at.bloc('root', (0, -6, 0), (22, 12, 22), 'terre')
    pal = dict(PAL, terre=('pierre', (122, 88, 58), {'dessus': (124, 160, 70)}))
    return ([('Flake cueilleur', c, PAL, 3, None, 34, -4), ('face', c, PAL, 3, None, 0, 4), ('dos', c, PAL, 3, None, 145, -10),
             ('apeuré', c, PAL, 3, PEUR, 30, 2), ('caché : une meule de foin', cache, pal, 2, CACHE, 34, -16), ('Flake semeur', s, ROUX, 3, None, -34, -2),
             ('le chef et ses porteurs', k, PAL, 3, None, 32, -6), ('le chef, face', k, PAL, 3, None, 0, 0)], (540, 560), 4)
