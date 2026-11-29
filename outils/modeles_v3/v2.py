"""Les V2 fideles : les modeles du joueur, gardes tels quels, avec texture affinee, petits details et
animations completees.

    python3 outils/modeles_v3/v2.py                 (tout)
    python3 outils/modeles_v3/v2.py empereur tortue (certains)
    python3 outils/modeles_v3/v2.py --apercus DOSSIER
"""
import sys
import commun  # noqa: F401
import fidele
from fidele import Fidele, teinte, rouge, violet, anim

OR = (214, 168, 52)
OR_SOMBRE = (150, 108, 30)
RUBIS = (200, 30, 40)


# ====================================================================== Empereur des squelettes
def empereur():
    f = Fidele('empereur_squelettes', 'empereur_des_squelettes', 'texture_empereur_des_squelettes.png')
    os_ = teinte(f, 'head', 0, 'north')
    # couronne : un anneau d'or autour du haut du crane, des pointes et trois rubis
    h = 'head'
    y = 54.6
    f.cube(h, [-4.3, y, -10.8], [8.6, 1.4, 0.4], OR, 'degrade')
    f.cube(h, [-4.3, y, -0.6], [8.6, 1.4, 0.4], OR, 'degrade')
    f.cube(h, [-4.3, y, -10.8], [0.4, 1.4, 10.6], OR, 'degrade')
    f.cube(h, [3.9, y, -10.8], [0.4, 1.4, 10.6], OR, 'degrade')
    for x, z, haut in ((-4.3, -10.8, 2.2), (3.4, -10.8, 2.2), (-0.6, -11.0, 3.2), (-4.3, -5.9, 1.8), (3.4, -5.9, 1.8),
                       (-4.3, -1.0, 2.0), (3.4, -1.0, 2.0)):
        f.cube(h, [x, y + 1.4, z], [0.9, haut, 0.9], OR, 'degrade')
    f.cube(h, [-0.6, y + 0.3, -11.2], [1.2, 1.0, 0.5], RUBIS, glow=True)
    f.cube(h, [-3.0, y + 0.4, -11.1], [0.8, 0.7, 0.4], RUBIS, glow=True)
    f.cube(h, [2.2, y + 0.4, -11.1], [0.8, 0.7, 0.4], RUBIS, glow=True)
    # cotes : quatre arceaux d'os devant la cage thoracique
    cage = f.m.by_name['1'].cubes[0]
    rot = dict(pivot=cage.pivot, rotation=cage.rotation) if cage.rotation else {}
    for k, yy in enumerate((36.0, 38.8, 41.6, 44.4)):
        f.cube('1', [-5.3, yy, 10.1], [10.6, 1.0, 0.6], os_, **rot)
    # phalanges : une articulation plus claire au bout de chaque doigt
    for main in ('rhand', 'lhand'):
        for c in list(f.m.by_name[main].cubes):
            if c.mat == 'old':
                x, yb, z = c.origin
                rot = dict(pivot=c.pivot, rotation=c.rotation) if c.rotation else {}
                f.cube(main, [x - 0.1, yb - 0.4, z - 0.1], [1.2, 0.6, 1.2], os_, **rot)
    # les yeux et les bagues brillent
    f.lueur(rouge)
    f.lueur(violet)
    f.fabriquer()
    return f


def anims_empereur():
    A = dict(fidele.anims_du_joueur('empereur_des_squelettes'))  # ses idle, walk, attack, invocation
    # Sentence : il se redresse, leve les deux bras au ciel puis les abat vers le sol
    A['cast'] = anim(1.6, False, {
        'all': {'rot': {0: (0, 0, 0), 0.6: (-12, 0, 0), 1.0: (-12, 0, 0), 1.3: (20, 0, 0), 1.6: (0, 0, 0)},
                'pos': {0: (0, 0, 0), 0.6: (0, 3, 0), 1.3: (0, 0, 0)}},
        'rarm': {'rot': {0: (0, 0, 0), 0.6: (-150, 0, 15), 1.0: (-150, 0, 15), 1.3: (-20, 0, 5), 1.6: (0, 0, 0)}},
        'larm': {'rot': {0: (0, 0, 0), 0.6: (-150, 0, -15), 1.0: (-150, 0, -15), 1.3: (-20, 0, -5), 1.6: (0, 0, 0)}},
        'head': {'rot': {0: (0, 0, 0), 0.6: (-20, 0, 0), 1.3: (10, 0, 0), 1.6: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.6: (25, 0, 0), 1.3: (0, 0, 0)}},
    })
    # Lances d'os : il tend les deux mains vers le joueur, doigts ecartes
    A['lances'] = anim(1.4, False, {
        'all': {'rot': {0: (0, 0, 0), 0.5: (-10, 0, 0), 0.8: (18, 0, 0), 1.4: (0, 0, 0)}},
        'rarm': {'rot': {0: (0, 0, 0), 0.5: (-60, 25, 0), 0.8: (-10, -10, 0), 1.1: (-10, -10, 0), 1.4: (0, 0, 0)}},
        'larm': {'rot': {0: (0, 0, 0), 0.5: (-60, -25, 0), 0.8: (-10, 10, 0), 1.1: (-10, 10, 0), 1.4: (0, 0, 0)}},
        'rarm1': {'rot': {0: (0, 0, 0), 0.5: (-30, 0, 0), 0.8: (10, 0, 0), 1.4: (0, 0, 0)}},
        'larm1': {'rot': {0: (0, 0, 0), 0.5: (-30, 0, 0), 0.8: (10, 0, 0), 1.4: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.8: (30, 0, 0), 1.2: (0, 0, 0)}},
    })
    # Garde royale : bras ouverts, la tete se baisse, la queue s'enroule
    A['summon'] = anim(1.6, False, {
        'rarm': {'rot': {0: (0, 0, 0), 0.6: (-40, 0, 60), 1.2: (-40, 0, 60), 1.6: (0, 0, 0)}},
        'larm': {'rot': {0: (0, 0, 0), 0.6: (-40, 0, -60), 1.2: (-40, 0, -60), 1.6: (0, 0, 0)}},
        'head': {'rot': {0: (0, 0, 0), 0.6: (20, 0, 0), 1.6: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.6: (20, 0, 0), 1.6: (0, 0, 0)}},
        '3': {'rot': {0: (0, 0, 0), 0.8: (30, 0, 0), 1.6: (0, 0, 0)}},
        '4': {'rot': {0: (0, 0, 0), 0.8: (-35, 0, 0), 1.6: (0, 0, 0)}},
    })
    # Royaume des morts : il s'eleve, bras en croix, en tournant lentement
    A['royaume'] = anim(3.0, False, {
        'all': {'pos': {0: (0, 0, 0), 1.0: (0, 10, 0), 2.6: (0, 10, 0), 3.0: (0, 0, 0)},
                'rot': {0: (0, 0, 0), 1.0: (-10, 90, 0), 2.6: (-10, 270, 0), 3.0: (0, 360, 0)}},
        'rarm': {'rot': {0: (0, 0, 0), 1.0: (-90, 0, 80), 2.6: (-90, 0, 80), 3.0: (0, 0, 0)}},
        'larm': {'rot': {0: (0, 0, 0), 1.0: (-90, 0, -80), 2.6: (-90, 0, -80), 3.0: (0, 0, 0)}},
        'head': {'rot': {0: (0, 0, 0), 1.0: (-25, 0, 0), 2.6: (-25, 0, 0), 3.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 1.0: (30, 0, 0), 2.6: (30, 0, 0), 3.0: (0, 0, 0)}},
    })
    # Mort : il s'affaisse, la tete tombe, puis il s'ecroule
    A['death'] = anim(3.0, 'hold', {
        'all': {'rot': {0: (0, 0, 0), 0.8: (-15, 0, 0), 2.2: (60, 0, 10), 3.0: (80, 0, 12)},
                'pos': {0: (0, 0, 0), 2.2: (0, -10, 0), 3.0: (0, -14, 0)}},
        'head': {'rot': {0: (0, 0, 0), 0.8: (-25, 0, 0), 2.0: (30, 0, 20), 3.0: (35, 0, 25)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.8: (35, 0, 0), 3.0: (25, 0, 0)}},
        'rarm': {'rot': {0: (0, 0, 0), 0.8: (-60, 0, 20), 2.2: (20, 0, 10), 3.0: (30, 0, 10)}},
        'larm': {'rot': {0: (0, 0, 0), 0.8: (-60, 0, -20), 2.2: (20, 0, -10), 3.0: (30, 0, -10)}},
    })
    return A


# ====================================================================== Reine des tortues
def tortue(variante='reine'):
    src = 'TortuereineRenderer.java.txt' if variante == 'reine' else 'ReinetortueavecdressRenderer.java.txt'
    tex = 'texture_tortue_reine.png' if variante == 'reine' else 'texture_tortue_reine_with_dress.png'
    f = Fidele('reine_tortue' + ('' if variante == 'reine' else '_robe'), src, tex)
    fidele.ajouter_racine(f)
    ecaille = teinte(f, 'carapace', 0, 'south')
    peau = teinte(f, 'head', 0, 'east')
    clair = tuple(min(255, int(c * 1.15)) for c in ecaille)
    sombre = tuple(int(c * 0.75) for c in ecaille)
    # carapace bombee : deux couches d'ecailles posees sur le dos, une crete au milieu
    c = 'carapace'
    f.cube(c, [-2.5, 4.6, 4.0], [5, 7, 0.7], ecaille, 'plaques')
    f.cube(c, [-1.5, 5.6, 4.7], [3, 5, 0.6], clair, 'plaques')
    f.cube(c, [-0.5, 4.4, 5.3], [1, 7.2, 0.4], sombre)
    # bord de la carapace : petites ecailles qui depassent sur les cotes
    for yy in (4.0, 7.0, 10.0):
        f.cube(c, [-4.6, yy, 2.0], [0.6, 2, 1.2], sombre)
        f.cube(c, [4.0, yy, 2.0], [0.6, 2, 1.2], sombre)
    # petite queue sous la carapace
    f.cube('body', [-0.5, 3.4, 2.0], [1, 1, 1.6], peau)
    # sceptre : bague d'or et rubis sur le marteau
    f.cube('cube_r1_r1', [1.8, 4.87, -12.2], [3.4, 3.4, 0.4], OR, 'degrade')
    f.cube('cube_r1_r1', [3.0, 6.07, -13.25], [1, 1, 0.3], RUBIS, glow=True)
    f.cube('cube_r1_r1', [2.8, 5.87, -8.2], [1.4, 1.4, 0.6], OR)
    # couronne : les gemmes rouges brillent
    f.lueur(rouge)
    f.fabriquer()
    return f


def anims_tortue():
    """Bras : leftarm porte le sceptre. Les jambes partent de y=4, la tete de y=11."""
    A = {}
    A['idle'] = anim(3.0, True, {
        'head': {'rot': {0: (0, 0, 0), 1.0: (-4, 10, 0), 2.0: (-4, -10, 0), 3.0: (0, 0, 0)}},
        'body': {'pos': {0: (0, 0, 0), 1.5: (0, -0.3, 0), 3.0: (0, 0, 0)}},
        'leftarm': {'rot': {0: (0, 0, 0), 1.5: (-6, 0, 0), 3.0: (0, 0, 0)}},
        'rightarm': {'rot': {0: (0, 0, 0), 1.5: (4, 0, 3), 3.0: (0, 0, 0)}},
        'carapace': {'rot': {0: (0, 0, 0), 1.5: (-2, 0, 0), 3.0: (0, 0, 0)}},
    })
    A['walk'] = anim(1.0, True, {
        'leftlegs': {'rot': {0: (-25, 0, 0), 0.5: (25, 0, 0), 1.0: (-25, 0, 0)}},
        'rightlegs': {'rot': {0: (25, 0, 0), 0.5: (-25, 0, 0), 1.0: (25, 0, 0)}},
        'rightarm': {'rot': {0: (-20, 0, 0), 0.5: (20, 0, 0), 1.0: (-20, 0, 0)}},
        'leftarm': {'rot': {0: (6, 0, 0), 0.5: (-6, 0, 0), 1.0: (6, 0, 0)}},
        'head': {'rot': {0: (0, 4, 0), 0.5: (0, -4, 0), 1.0: (0, 4, 0)}},
        'carapace': {'rot': {0: (0, 0, 2), 0.5: (0, 0, -2), 1.0: (0, 0, 2)}},
    })
    A['sprint'] = anim(0.6, True, {
        'leftlegs': {'rot': {0: (-40, 0, 0), 0.3: (40, 0, 0), 0.6: (-40, 0, 0)}},
        'rightlegs': {'rot': {0: (40, 0, 0), 0.3: (-40, 0, 0), 0.6: (40, 0, 0)}},
        'rightarm': {'rot': {0: (-35, 0, 0), 0.3: (35, 0, 0), 0.6: (-35, 0, 0)}},
        'leftarm': {'rot': {0: (15, 0, 0), 0.3: (-10, 0, 0), 0.6: (15, 0, 0)}},
        'head': {'rot': {0: (8, 0, 0)}},
    })
    # coup de sceptre : elle leve le marteau puis frappe
    A['attack'] = anim(0.8, False, {
        'leftarm': {'rot': {0: (0, 0, 0), 0.3: (-50, 0, 0), 0.5: (60, 0, 0), 0.8: (0, 0, 0)}},
        'rightarm': {'rot': {0: (0, 0, 0), 0.3: (-15, 0, -10), 0.8: (0, 0, 0)}},
        'head': {'rot': {0: (0, 0, 0), 0.3: (-10, 0, 0), 0.5: (10, 0, 0), 0.8: (0, 0, 0)}},
    })
    # cachee : elle rentre la tete et s'accroupit derriere sa carapace
    A['sneak'] = anim(1.0, True, {
        'head': {'pos': {0: (0, -3, 0.5)}, 'rot': {0: (10, 0, 0)}},
        'body': {'pos': {0: (0, -1, 0)}},
        'carapace': {'pos': {0: (0, -1, 0)}},
        'leftarm': {'pos': {0: (0, -1, 0)}, 'rot': {0: (20, 0, 0)}},
        'rightarm': {'pos': {0: (0, -1, 0)}, 'rot': {0: (20, 0, 0)}},
    })
    A['swim'] = anim(1.2, True, {
        'leftlegs': {'rot': {0: (-30, 0, 0), 0.6: (30, 0, 0), 1.2: (-30, 0, 0)}},
        'rightlegs': {'rot': {0: (30, 0, 0), 0.6: (-30, 0, 0), 1.2: (30, 0, 0)}},
        'rightarm': {'rot': {0: (-60, 0, -30), 0.6: (-20, 0, -50), 1.2: (-60, 0, -30)}},
        'leftarm': {'rot': {0: (-20, 0, 20), 0.6: (-10, 0, 30), 1.2: (-20, 0, 20)}},
    })
    # mort : elle chancelle et tombe en arriere sur sa carapace
    A['death'] = anim(2.0, 'hold', {
        'racine': {'rot': {0: (0, 0, 0), 0.6: (-10, 0, 8), 1.4: (-90, 0, 5), 2.0: (-90, 0, 5)},
                   'pos': {0: (0, 0, 0), 1.4: (0, 1, 0), 2.0: (0, 1, 0)}},
        'head': {'rot': {0: (0, 0, 0), 0.6: (15, 0, 0), 1.6: (-20, 0, 0)}},
        'leftarm': {'rot': {0: (0, 0, 0), 1.4: (-40, 0, -30)}},
        'rightarm': {'rot': {0: (0, 0, 0), 1.4: (-40, 0, 30)}},
    })
    return A


IVOIRE = (236, 226, 198)


def _rot(c):
    return dict(pivot=c.pivot, rotation=c.rotation) if c.rotation else {}


# ====================================================================== Igrogne
def igrogne():
    f = Fidele('igrogne_v2', 'igrogne', 'texture_igrogne.png')
    # griffes d'ivoire au bout de chaque doigt
    for patte in ('larm4', 'rarm4', 'llegs4', 'rlegs4'):
        for c in list(f.m.by_name[patte].cubes):
            if c.mat == 'old' and c.size[0] <= 1.01:
                x, y, z = c.origin
                f.cube(patte, [x + 0.2, y, z - 0.9], [0.6, 0.6, 0.9], IVOIRE, **_rot(c))
    # crocs sous la machoire du haut
    for x in (-2.2, 1.5):
        f.cube('head', [x, 2.9, -25.6], [0.7, 1.3, 0.7], IVOIRE, 'degrade')
    # moustaches
    for s in (1, -1):
        for k in range(2):
            f.cube('head', [3.0 if s > 0 else -6.0, 5.2 + k * 0.8, -24.5], [3.0, 0.2, 0.2], (40, 30, 20))
    f.lueur(lambda rgb, a: (rgb[..., 0] > 200) & (rgb[..., 1] > 190) & (rgb[..., 2] < 60))
    f.fabriquer()
    return f


def _plus_vite(a, facteur):
    import copy
    b = copy.deepcopy(a)
    b['animation_length'] = round(float(b['animation_length']) * facteur, 3)
    for ch in b['bones'].values():
        for k in ('rotation', 'position', 'scale'):
            if isinstance(ch.get(k), dict) and 'vector' not in ch[k]:
                ch[k] = {'%.3f' % (float(t) * facteur): v for t, v in ch[k].items()}
    return b


def anims_igrogne():
    A = dict(fidele.anims_du_joueur('igrogne'))
    A['sprint'] = _plus_vite(A['walk'], 0.6)
    # mort : il s'effondre sur le flanc, la queue retombe
    A['death'] = anim(1.6, 'hold', {
        'all': {'rot': {0: (0, 0, 0), 0.4: (-8, 0, 10), 1.2: (0, 0, 90), 1.6: (0, 0, 88)},
                'pos': {0: (0, 0, 0), 1.2: (0, -1, 0)}},
        'head': {'rot': {0: (0, 0, 0), 0.4: (-25, 0, 0), 1.2: (15, 0, 10)}},
        'machoir': {'rot': {0: (0, 0, 0), 0.4: (30, 0, 0), 1.6: (15, 0, 0)}},
        'tail': {'rot': {0: (0, 0, 0), 1.2: (20, 0, 0)}},
        'tail2': {'rot': {0: (0, 0, 0), 1.2: (15, 0, 0)}},
    })
    return A


# ====================================================================== Beezdardar
def beezdardar():
    f = Fidele('beezdardar_v2', 'beezdardar', 'texture_beezdardar.png')
    # dard plus pointu
    f.cube('abdomen', [-0.5, 9.5, -46.5], [1, 1, 3.5], (30, 24, 18), 'degrade')
    # collerette de poils jaunes entre la tete et le corps
    jaune = teinte(f, 'abdomen', 0, 'up')
    f.cube('body', [-5.6, 6.4, 11.0], [11.2, 10.2, 1.6], jaune, 'raye')
    # petites griffes au bout des pattes
    for p in ('llegs1', 'llegs2', 'llegs3', 'rlegs1', 'rlegs2', 'rlegs3'):
        c = f.m.by_name[p].cubes[0] if f.m.by_name[p].cubes[0].size[1] > 6 else f.m.by_name[p].cubes[1]
        x, y, z = c.origin
        f.cube(p, [x + 0.5, y - 1.0, z + 0.5], [1, 1, 1], (25, 20, 15), **_rot(c))
    f.lueur(rouge)
    f.fabriquer()
    return f


def anims_beezdardar():
    A = dict(fidele.anims_du_joueur('beezdardar'))
    A['sprint'] = _plus_vite(A['walk'], 0.7)
    # mort : il bascule sur le dos, les pattes repliees, les ailes s'arretent
    A['death'] = anim(1.4, 'hold', {
        'all': {'rot': {0: (0, 0, 0), 0.4: (0, 0, 30), 1.0: (0, 0, 180), 1.4: (0, 0, 180)},
                'pos': {0: (0, 0, 0), 0.4: (0, 2, 0), 1.0: (0, 8, 0), 1.4: (0, 8, 0)}},
        'rwing': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 20)}},
        'lwing': {'rot': {0: (0, 0, 0), 1.0: (0, 0, -20)}},
        'abdomen': {'rot': {0: (0, 0, 0), 1.0: (15, 0, 0)}},
        **{p: {'rot': {0: (0, 0, 0), 1.0: (0, 0, 40 if p[0] == 'l' else -40)}}
           for p in ('llegs1', 'llegs2', 'llegs3', 'rlegs1', 'rlegs2', 'rlegs3')},
    })
    return A


# ====================================================================== Mouton verdoyant
def mouton(tondu=False):
    src = 'MoutonverdoyantTonduRenderer.java.txt' if tondu else 'MoutonVerdoyantRenderer.java.txt'
    tex = 'texture_mouton_verdoyant_tondu.png' if tondu else 'texture_mouton_verdoyant.png'
    f = Fidele('mouton_verdoyant_v2' + ('_tondu' if tondu else ''), src, tex)
    corne = teinte(f, 'cube_r1', 0, 'east')
    if not tondu:
        laine = teinte(f, 'body', 0, 'up')
        # touffes de laine sur le dos et sur la tete
        for x, z, w, d in ((-4.5, -9, 5, 5), (0.5, -4, 5, 6), (-4, 2, 6, 5), (1, 6, 4, 4)):
            f.cube('body', [x, 17, z], [w, 1.6, d], laine)
        f.cube('head', [-2, 18, -14.5], [4, 1.2, 3.5], laine)
    # anneau sur chaque corne
    for x in (-6.3, 2.7):
        f.cube('cube_r1', [x, 15.6, -16.3], [3.6, 0.8, 0.6], tuple(int(c * 0.7) for c in corne))
    f.fabriquer(grain=0.012, contours=None)
    return f


def anims_mouton():
    A = {}
    tripode_a = ('llegs', 'rlegs1', 'llegs2')
    tripode_b = ('rlegs', 'llegs1', 'rlegs2')

    def pas(amp, T):
        d = {}
        for n in tripode_a:
            d[n] = {'rot': {0: (amp, 0, 0), T / 2: (-amp, 0, 0), T: (amp, 0, 0)}}
        for n in tripode_b:
            d[n] = {'rot': {0: (-amp, 0, 0), T / 2: (amp, 0, 0), T: (-amp, 0, 0)}}
        return d
    A['idle'] = anim(6.0, True, {
        'head': {'rot': {0: (0, 0, 0), 2.0: (0, 0, 0), 2.6: (35, 0, 0), 4.0: (35, 0, 0), 4.6: (0, 0, 0), 6.0: (0, 0, 0)}},
        'body': {'pos': {0: (0, 0, 0), 3.0: (0, 0.3, 0), 6.0: (0, 0, 0)}},
    })
    A['walk'] = anim(1.0, True, dict(pas(25, 1.0), head={'rot': {0: (0, 3, 0), 0.5: (0, -3, 0), 1.0: (0, 3, 0)}},
                                     body={'rot': {0: (0, 0, 1.5), 0.5: (0, 0, -1.5), 1.0: (0, 0, 1.5)}}))
    A['sprint'] = anim(0.5, True, dict(pas(40, 0.5), body={'pos': {0: (0, 0, 0), 0.25: (0, 1, 0), 0.5: (0, 0, 0)}},
                                       head={'rot': {0: (10, 0, 0)}}))
    # coup de tete avec les cornes
    A['attack'] = anim(0.8, False, {
        'head': {'rot': {0: (0, 0, 0), 0.3: (-25, 0, 0), 0.5: (35, 0, 0), 0.8: (0, 0, 0)}},
        'all': {'pos': {0: (0, 0, 0), 0.3: (0, 0, 2), 0.5: (0, 0, -2), 0.8: (0, 0, 0)}},
    })
    A['sneak'] = anim(1.0, True, {'all': {'pos': {0: (0, -2, 0)}}, 'head': {'rot': {0: (20, 0, 0)}}})
    A['swim'] = anim(1.2, True, dict(pas(20, 1.2), all={'pos': {0: (0, -3, 0)}}))
    A['death'] = anim(1.4, 'hold', {
        'all': {'rot': {0: (0, 0, 0), 0.4: (0, 0, -10), 1.0: (0, 0, 90), 1.4: (0, 0, 90)},
                'pos': {0: (0, 0, 0), 1.0: (0, 1, 0)}},
        'head': {'rot': {0: (0, 0, 0), 1.0: (20, 0, 0)}},
        **{n: {'rot': {0: (0, 0, 0), 1.0: (20, 0, 0)}} for n in tripode_a + tripode_b},
    })
    return A


# ====================================================================== fabrication
def tout(qui, dossier=None):
    faits = {}
    if 'empereur' in qui:
        import v3_empereur
        f = v3_empereur.build()
        f.ecrire((5, 5))
        A = anims_empereur()
        fidele.ecrire_anims('empereur_squelettes', A)
        faits['empereur'] = (f, A, 'empereur_des_squelettes', 'texture_empereur_des_squelettes.png')
    if 'tortue' in qui:
        A = anims_tortue()
        fidele.ecrire_anims('reine_tortue', A)
        for v, src, tex in (('reine', 'TortuereineRenderer.java.txt', 'texture_tortue_reine.png'),
                            ('robe', 'ReinetortueavecdressRenderer.java.txt', 'texture_tortue_reine_with_dress.png')):
            import v3_tortue
            f = v3_tortue.build(v)
            f.ecrire((2, 2))
            faits['tortue_' + v] = (f, A, src, tex)
    if 'igrogne' in qui:
        import v3_bonus
        f = v3_bonus.igrogne()
        f.ecrire((9, 3))
        A = anims_igrogne()
        fidele.ecrire_anims('igrogne_v2', A)
        faits['igrogne'] = (f, A, 'igrogne', 'texture_igrogne.png')
    if 'beezdardar' in qui:
        import v3_bonus
        f = v3_bonus.beezdardar()
        f.ecrire((6, 3))
        A = anims_beezdardar()
        fidele.ecrire_anims('beezdardar_v2', A)
        faits['beezdardar'] = (f, A, 'beezdardar', 'texture_beezdardar.png')
    if 'mouton' in qui:
        A = anims_mouton()
        fidele.ecrire_anims('mouton_verdoyant_v2', A)
        for t in (False, True):
            import v3_bonus
            f = v3_bonus.mouton(t)
            f.ecrire((3, 2))
            faits['mouton' + ('_tondu' if t else '')] = (f, A, ('MoutonverdoyantTonduRenderer.java.txt' if t else 'MoutonVerdoyantRenderer.java.txt'),
                                                         ('texture_mouton_verdoyant_tondu.png' if t else 'texture_mouton_verdoyant.png'))
    return faits


if __name__ == '__main__':
    args = sys.argv[1:]
    dossier = None
    if '--apercus' in args:
        i = args.index('--apercus')
        dossier = args[i + 1]
        del args[i:i + 2]
    qui = args or ['empereur', 'tortue', 'igrogne', 'beezdardar', 'mouton']
    faits = tout(qui, dossier)
    if dossier:
        import apercus_v2
        apercus_v2.tout(faits, dossier)
