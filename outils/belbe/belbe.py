"""Le Belbe : grosse monture a quatre pattes, tete large a cornes de joue et crete, queue lourde.

Unites : pixels Minecraft (16 = un bloc). Sol a y = 0, l'avant vers -Z. Cote +1 = os '_l'.
Un Belbe est construit par belbe(m, parent, pref, ox, oz) : tous ses os portent le prefixe `pref`
(le char squelettique en attelle deux, le chevalier et la tortue lanciere en portent un).
"""
import math
import commun  # noqa: F401
from anims import anim
from formes_douces import troncon


def bx(m, bone, s, cx, x, y, z, sx, sy, sz, mat, **kw):
    """Cube pose sur le cote s (+1/-1) : x est donne pour le cote +1, le miroir est autour de cx."""
    ox = cx + x if s > 0 else cx - (x + sx)
    return m.cube(bone, [ox, y, z], [sx, sy, sz], mat, **kw)


def pt(s, cx, x, y, z):
    return [cx + s * x, y, z]


SIDED = ('epaule', 'avpatte', 'patte', 'cuisse', 'tibia', 'pied', 'corne')


def belbe(m, parent, pref='', ox=0.0, oz=0.0, selle=True, coffres=True):
    """Ajoute un Belbe au modele. Retourne la liste des noms d'os."""
    def n(s):
        return pref + s

    def B(bone, s, x, y, z, sx, sy, sz, mat, **kw):
        return bx(m, bone, s, ox, x, y, z + oz, sx, sy, sz, mat, **kw)

    def P(x, y, z):
        return [ox + x, y, oz + z]

    m.bone(n('corps'), parent, P(0, 14, 0))
    c = n('corps')
    # ---- torse
    m.cube(c, [ox - 6, 9, oz - 9], [12, 10, 19], 'b_hide')
    m.cube(c, [ox - 6.6, 10, oz + 3], [13.2, 9, 8], 'b_hide')                 # croupe
    m.cube(c, [ox - 5.5, 18.6, oz - 9], [11, 2.4, 8], 'b_hide')                # bosse des epaules
    m.cube(c, [ox - 5, 8.4, oz - 8.4], [10, 1, 17], 'b_belly')                 # ventre
    m.cube(c, [ox - 4.5, 10, oz - 9.5], [9, 8, 1], 'b_belly')                  # poitrail
    for z, h, w in ((-8, 4, 2.4), (-5.2, 3.4, 2.2), (6, 3.2, 2.2), (8.6, 2.6, 2)):  # plaques dorsales
        m.cube(c, [ox - w / 2, 20.4 if z < 0 else 19, oz + z], [w, h, 2.4], 'b_crest')
    # ---- selle (visible quand le Belbe est selle)
    if selle:
        if selle == 'fixe':  # selle toujours visible (cavaliers) : dans le corps
            s_ = c
        else:
            m.bone(n('selle'), c, P(0, 19, 0))
            s_ = n('selle')
        m.cube(s_, [ox - 5.8, 19.2, oz - 4.8], [11.6, 1.8, 10.4], 'b_leather')
        m.cube(s_, [ox - 4.4, 20.8, oz + 3.4], [8.8, 2.0, 1.6], 'b_leather')
        m.cube(s_, [ox - 1.3, 20.8, oz - 5.6], [2.6, 2.2, 1.8], 'b_leather')
        m.cube(s_, [ox - 0.6, 22.8, oz - 5.4], [1.2, 0.8, 1.2], 'b_iron')
        m.cube(s_, [ox - 6.3, 9.6, oz - 1.8], [12.6, 10, 2.2], 'b_strap')       # sangle
        for s in (1, -1):
            B(s_, s, 6.2, 13.5, -1.5, 0.5, 6.5, 1.4, 'b_strap')
            B(s_, s, 6.1, 11.6, -2.3, 0.9, 1.0, 3.0, 'b_iron')          # etrier
            B(s_, s, 5.8, 16, -4.6, 0.6, 3.4, 8.8, 'b_leather')          # rabat
    # ---- petits coffres de selle (visibles quand il en porte)
    if coffres:
        for s in (1, -1):
            nom = n('coffre') + ('_l' if s > 0 else '_r')
            m.bone(nom, c, P(s * 6, 13, 0))
            B(nom, s, 6.2, 9.4, -3.8, 4.6, 5.6, 7.6, 'b_plank')
            B(nom, s, 6.0, 15.0, -4.0, 5.0, 1.6, 8.0, 'b_plank_dark')
            B(nom, s, 10.7, 12.2, -0.9, 0.5, 2.4, 1.8, 'b_iron')
            B(nom, s, 6.0, 9.2, -4.0, 5.0, 0.9, 8.0, 'b_plank_dark')
            B(nom, s, 6.0, 9.4, -2.0, 5.0, 7.2, 0.8, 'b_strap')
            B(nom, s, 6.0, 9.4, 1.4, 5.0, 7.2, 0.8, 'b_strap')
    # ---- cou et tete
    m.bone(n('cou'), c, P(0, 17, -8))
    cou = n('cou')
    m.cube(cou, [ox - 3.8, 13.6, oz - 13], [7.6, 7.4, 5.4], 'b_hide')
    m.cube(cou, [ox - 3.4, 15.4, oz - 16.4], [6.8, 6.6, 4.4], 'b_hide')
    m.cube(cou, [ox - 2.8, 13.2, oz - 15.4], [5.6, 1.4, 5.6], 'b_belly')       # gorge
    m.bone(n('tete'), cou, P(0, 19.5, -16))
    t = n('tete')
    m.cube(t, [ox - 4.8, 17, oz - 24], [9.6, 7.6, 8.6], 'b_hide')              # crane
    m.cube(t, [ox - 3.2, 17, oz - 29.6], [6.4, 5, 5.8], 'b_hide')              # museau
    m.cube(t, [ox - 3.0, 22, oz - 29.0], [6, 0.8, 5], 'b_marks')
    m.cube(t, [ox - 1.3, 22.4, oz - 28.4], [2.6, 2.2, 3.4], 'b_crest')         # corne du nez
    m.cube(t, [ox - 0.9, 24.4, oz - 28.6], [1.8, 1.6, 2.4], 'b_crest')
    for x in (-1.9, 0.9):
        m.cube(t, [ox + x, 20.2, oz - 29.9], [1.0, 1.0, 0.4], 'b_claw')         # narines
    for s in (1, -1):
        B(t, s, 3.2, 20.6, -24.4, 1.6, 1.6, 0.5, 'b_eye')               # yeux
        B(t, s, 1.4, 23.4, -24.2, 3.6, 1.3, 3.2, 'b_marks')             # arcade
        B(t, s, 2.2, 15.4, -28.6, 0.9, 1.8, 0.9, 'b_tooth')             # crocs du haut
        B(t, s, 4.8, 18.2, -22.6, 1.2, 3.2, 3.6, 'b_crest')             # joues
    # crete derriere la tete
    m.cube(t, [ox - 4.4, 24.2, oz - 19.2], [8.8, 2, 4.4], 'b_crest')
    m.cube(t, [ox - 3.2, 26, oz - 18.6], [6.4, 2, 3.8], 'b_crest')
    m.cube(t, [ox - 1.9, 27.8, oz - 18], [3.8, 2, 3.2], 'b_crest')
    for s in (1, -1):
        m.horn(t, pt(s, ox, 4.4, 22.2, oz - 18.4), [s * 0.95, 0.35, 0.42], 11, 3.2, 'b_crest', bend=(0, -0.03, 0.06), parts=4)
    # machoire
    m.bone(n('machoire'), t, P(0, 18, -22))
    mc = n('machoire')
    m.cube(mc, [ox - 2.9, 15.2, oz - 28.4], [5.8, 2, 6.6], 'b_belly')
    m.cube(mc, [ox - 2.6, 17.2, oz - 28], [5.2, 0.8, 5.8], 'b_claw')
    for s in (1, -1):
        B(mc, s, 1.9, 17.2, -28, 0.9, 1.7, 0.9, 'b_tooth')
        B(mc, s, 2.0, 17.2, -25.4, 0.7, 1.0, 0.7, 'b_tooth')
    # ---- pattes avant
    for s in (1, -1):
        e, a, p = n('epaule') + ('_l' if s > 0 else '_r'), n('avpatte') + ('_l' if s > 0 else '_r'), n('patte') + ('_l' if s > 0 else '_r')
        m.bone(e, c, [ox + s * 5, 12.5, oz - 6])
        B(e, s, 3.4, 6.4, -7.8, 3.8, 7.8, 3.8, 'b_hide')
        B(e, s, 3.2, 11.6, -8.0, 4.2, 1.6, 4.2, 'b_marks')
        m.bone(a, e, [ox + s * 5.3, 6.6, oz - 6])
        B(a, s, 3.7, 1.8, -7.6, 3.2, 5.2, 3.2, 'b_hide')
        m.bone(p, a, [ox + s * 5.3, 2, oz - 6])
        B(p, s, 3.0, 0, -9.6, 4.6, 2.2, 5.6, 'b_hide')
        for k, dx in enumerate((3.2, 4.6, 6.0)):
            B(p, s, dx, 0, -11.2, 1.2, 1.2, 1.8, 'b_claw')
    # ---- pattes arriere
    for s in (1, -1):
        cu, ti, pi = n('cuisse') + ('_l' if s > 0 else '_r'), n('tibia') + ('_l' if s > 0 else '_r'), n('pied') + ('_l' if s > 0 else '_r')
        m.bone(cu, c, [ox + s * 5.8, 13, oz + 6.5])
        B(cu, s, 3.8, 6.2, 3.6, 5.4, 8.6, 6.0, 'b_hide')
        B(cu, s, 3.6, 12, 3.4, 5.8, 1.6, 6.4, 'b_marks')
        m.bone(ti, cu, [ox + s * 6.4, 6.8, oz + 8])
        B(ti, s, 4.8, 2.0, 6.8, 3.2, 5.2, 3.4, 'b_hide')
        m.bone(pi, ti, [ox + s * 6.4, 2, oz + 8.4])
        B(pi, s, 3.9, 0, 5.2, 4.6, 2.2, 6.0, 'b_hide')
        for k, dx in enumerate((4.2, 5.6, 7.0)):
            B(pi, s, dx, 0, 3.6, 1.2, 1.2, 1.8, 'b_claw')
    # ---- queue
    m.bone(n('queue1'), c, P(0, 15.5, 9))
    troncon(m, n('queue1'), ox, 15.5, oz + 8.6, oz + 15.0, 6.4, 6.2, 0.82, 'b_hide')
    m.cube(n('queue1'), [ox - 1, 18.4, oz + 9.6], [2, 2.4, 2.4], 'b_crest')
    m.bone(n('queue2'), n('queue1'), P(0, 15.5, 15))
    troncon(m, n('queue2'), ox, 15.5, oz + 14.6, oz + 21.0, 5.2, 5.0, 0.72, 'b_hide')
    m.cube(n('queue2'), [ox - 0.9, 17.6, oz + 15.4], [1.8, 2.2, 2.2], 'b_crest')
    m.bone(n('queue3'), n('queue2'), P(0, 15.5, 21))
    troncon(m, n('queue3'), ox, 15.4, oz + 20.6, oz + 26.0, 3.8, 3.8, 0.8, 'b_hide')
    m.cube(n('queue3'), [ox - 3, 12.4, oz + 25.6], [6, 4.4, 4.4], 'b_crest')   # massue de queue
    for s in (1, -1):
        B(n('queue3'), s, 2.6, 13.4, 26.4, 1.4, 1.4, 2.2, 'b_tooth')
    return [b.name for b in m.bones if b.name.startswith(pref)]


# ---------------------------------------------------------------------------------- animations
def _jambes(pref, duree, amp, flex, n=8, decal=0.0):
    """Marche en diagonale : epaule_l avec cuisse_r, epaule_r avec cuisse_l."""
    out = {}
    for suf, ph in (('_l', 0.0), ('_r', 0.5)):
        sh, av, pa, cu, ti, pi = ({} for _ in range(6))
        for k in range(n + 1):
            t = k / n
            a = 2 * math.pi * (t + ph + decal)
            lift = max(0.0, -math.sin(a))                   # phase de balancement
            sh[round(duree * t, 3)] = (amp * math.cos(a), 0, 0)
            av[round(duree * t, 3)] = (-flex * lift, 0, 0)
            pa[round(duree * t, 3)] = (flex * 0.5 * lift - amp * 0.3 * math.cos(a), 0, 0)
            b = 2 * math.pi * (t + ph + decal + 0.5)
            liftb = max(0.0, -math.sin(b))
            cu[round(duree * t, 3)] = (amp * 0.9 * math.cos(b), 0, 0)
            ti[round(duree * t, 3)] = (-flex * 1.1 * liftb, 0, 0)
            pi[round(duree * t, 3)] = (flex * 0.7 * liftb, 0, 0)
        out[(pref + 'epaule' + suf)] = sh
        out[(pref + 'avpatte' + suf)] = av
        out[(pref + 'patte' + suf)] = pa
        out[(pref + 'cuisse' + suf)] = cu
        out[(pref + 'tibia' + suf)] = ti
        out[(pref + 'pied' + suf)] = pi
    return out


def _bras(d):
    """Passe d'un dict nom_complet -> touches vers le format {os: {'rot': touches}} pour anim() sans sides."""
    return {k: {'rot': v} for k, v in d.items()}


def animations(pref='', ph=0.0):
    """Animations d'un Belbe : dict nom -> animation. `ph` decale le pas (pour atteler deux Belbes)."""
    A = {}

    def a(length, loop, bones):
        # on donne les os cotes explicitement (suffixes _l/_r deja dans les noms) : pas de miroir automatique
        return anim(length, loop, bones, ())

    def sw(period, amp, axis=1, phase=0.0, base=(0, 0, 0)):
        keys = {}
        for i in range(5):
            t = period * i / 4
            v = list(base)
            v[axis] += amp * math.sin(2 * math.pi * (i / 4 + phase))
            keys[round(t, 3)] = tuple(v)
        return keys

    p = pref
    A['idle'] = a(3.2, True, {
        p + 'corps': {'pos': {0: (0, 0, 0), 1.6: (0, 0.45, 0), 3.2: (0, 0, 0)}, 'rot': {0: (0, 0, 0), 1.6: (1.2, 0, 0), 3.2: (0, 0, 0)}},
        p + 'cou': {'rot': {0: (0, 0, 0), 1.2: (-3, 6, 0), 2.4: (-2, -6, 0), 3.2: (0, 0, 0)}},
        p + 'tete': {'rot': {0: (0, 0, 0), 0.8: (4, 0, 0), 1.2: (-4, 10, 0), 2.4: (-4, -10, 0), 3.2: (0, 0, 0)}},
        p + 'machoire': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 0), 1.5: (-6, 0, 0), 2.0: (0, 0, 0), 3.2: (0, 0, 0)}},
        p + 'queue1': {'rot': sw(3.2, 8, 1, 0.0)},
        p + 'queue2': {'rot': sw(3.2, 12, 1, 0.12)},
        p + 'queue3': {'rot': sw(3.2, 16, 1, 0.25)},
        p + 'epaule_l': {'rot': {0: (0, 0, 0)}}, p + 'epaule_r': {'rot': {0: (0, 0, 0)}},
    })
    A['monte'] = A['idle']
    d = 0.9
    marche = _jambes(p, d, 24, 40, decal=ph)
    b = _bras(marche)
    b[p + 'corps'] = {'pos': {0: (0, 0.5, 0), 0.225: (0, -0.3, 0), 0.45: (0, 0.5, 0), 0.675: (0, -0.3, 0), 0.9: (0, 0.5, 0)},
                      'rot': {0: (0, 0, 2), 0.45: (0, 0, -2), 0.9: (0, 0, 2)}}
    b[p + 'cou'] = {'rot': {0: (2, 4, 0), 0.45: (2, -4, 0), 0.9: (2, 4, 0)}}
    b[p + 'tete'] = {'rot': {0: (-2, -4, 0), 0.45: (-2, 4, 0), 0.9: (-2, -4, 0)}}
    b[p + 'queue1'] = {'rot': sw(d, 10, 1, 0.0)}
    b[p + 'queue2'] = {'rot': sw(d, 14, 1, 0.12)}
    b[p + 'queue3'] = {'rot': sw(d, 18, 1, 0.25)}
    A['walk'] = a(d, True, b)
    d = 0.52
    course = _jambes(p, d, 38, 62, n=8, decal=ph)
    b = _bras(course)
    b[p + 'corps'] = {'pos': {0: (0, 1.4, 0), 0.13: (0, -0.4, 0), 0.26: (0, 1.4, 0), 0.39: (0, -0.4, 0), 0.52: (0, 1.4, 0)},
                      'rot': {0: (-5, 0, 3), 0.26: (5, 0, -3), 0.52: (-5, 0, 3)}}
    b[p + 'cou'] = {'rot': {0: (-12, 3, 0), 0.26: (-8, -3, 0), 0.52: (-12, 3, 0)}}
    b[p + 'tete'] = {'rot': {0: (10, 0, 0), 0.26: (6, 0, 0), 0.52: (10, 0, 0)}}
    b[p + 'machoire'] = {'rot': {0: (-8, 0, 0), 0.26: (-3, 0, 0), 0.52: (-8, 0, 0)}}
    b[p + 'queue1'] = {'rot': sw(d, 6, 1, 0.0, (-6, 0, 0))}
    b[p + 'queue2'] = {'rot': sw(d, 8, 1, 0.12, (-4, 0, 0))}
    b[p + 'queue3'] = {'rot': sw(d, 10, 1, 0.25, (-2, 0, 0))}
    A['run'] = a(d, True, b)
    # morsure : recule la tete, se cabre un peu, claque des machoires, griffe de la patte avant
    A['attack'] = a(0.8, False, {
        p + 'corps': {'rot': {0: (0, 0, 0), 0.2: (-6, 0, 0), 0.4: (7, 0, 0), 0.8: (0, 0, 0)},
                      'pos': {0: (0, 0, 0), 0.2: (0, 0.6, 1.2), 0.4: (0, -0.4, -2.6), 0.8: (0, 0, 0)}},
        p + 'cou': {'rot': {0: (0, 0, 0), 0.2: (16, 0, 0), 0.4: (-26, 0, 0), 0.8: (0, 0, 0)}},
        p + 'tete': {'rot': {0: (0, 0, 0), 0.2: (14, 0, 0), 0.4: (-14, 0, 0), 0.8: (0, 0, 0)}},
        p + 'machoire': {'rot': {0: (0, 0, 0), 0.2: (-34, 0, 0), 0.4: (-38, 0, 0), 0.5: (0, 0, 0), 0.8: (0, 0, 0)}},
        p + 'epaule_l': {'rot': {0: (0, 0, 0), 0.2: (-30, 0, 0), 0.4: (40, 0, 0), 0.8: (0, 0, 0)}},
        p + 'avpatte_l': {'rot': {0: (0, 0, 0), 0.2: (-20, 0, 0), 0.4: (-10, 0, 0), 0.8: (0, 0, 0)}},
        p + 'epaule_r': {'rot': {0: (0, 0, 0), 0.2: (-10, 0, 0), 0.4: (28, 0, 0), 0.8: (0, 0, 0)}},
        p + 'queue1': {'rot': {0: (0, 0, 0), 0.2: (8, 0, 0), 0.4: (-6, 0, 0), 0.8: (0, 0, 0)}},
        p + 'queue2': {'rot': {0: (0, 0, 0), 0.4: (-8, 0, 0), 0.8: (0, 0, 0)}},
    })
    # rugissement (cri de joie quand il est monte, d'alerte sinon) : tete haute, bouche grande ouverte
    A['cri'] = a(1.4, False, {
        p + 'corps': {'rot': {0: (0, 0, 0), 0.4: (-8, 0, 0), 1.0: (-8, 0, 0), 1.4: (0, 0, 0)}},
        p + 'cou': {'rot': {0: (0, 0, 0), 0.4: (24, 0, 0), 1.0: (24, 0, 0), 1.4: (0, 0, 0)}},
        p + 'tete': {'rot': {0: (0, 0, 0), 0.4: (18, 0, 0), 0.7: (14, 6, 0), 1.0: (18, -6, 0), 1.4: (0, 0, 0)}},
        p + 'machoire': {'rot': {0: (0, 0, 0), 0.4: (-40, 0, 0), 0.6: (-30, 0, 0), 0.8: (-40, 0, 0), 1.0: (-36, 0, 0), 1.4: (0, 0, 0)}},
        p + 'queue1': {'rot': {0: (0, 0, 0), 0.5: (14, 0, 0), 1.0: (14, 0, 0), 1.4: (0, 0, 0)}},
    })
    # mort : bascule sur le flanc, pattes ecartees
    A['death'] = a(1.3, 'hold', {
        p + 'corps': {'rot': {0: (0, 0, 0), 0.5: (0, 0, 55), 1.3: (0, 0, 90)}, 'pos': {0: (0, 0, 0), 0.5: (0, -3, 0), 1.3: (0, -7.2, 0)}},
        p + 'cou': {'rot': {0: (0, 0, 0), 1.3: (8, 20, 0)}},
        p + 'tete': {'rot': {0: (0, 0, 0), 1.3: (-8, 18, 0)}},
        p + 'machoire': {'rot': {0: (0, 0, 0), 0.6: (-26, 0, 0), 1.3: (-18, 0, 0)}},
        p + 'epaule_l': {'rot': {0: (0, 0, 0), 1.3: (34, 0, 24)}}, p + 'epaule_r': {'rot': {0: (0, 0, 0), 1.3: (-20, 0, 24)}},
        p + 'cuisse_l': {'rot': {0: (0, 0, 0), 1.3: (30, 0, 20)}}, p + 'cuisse_r': {'rot': {0: (0, 0, 0), 1.3: (-24, 0, 20)}},
        p + 'queue1': {'rot': {0: (0, 0, 0), 1.3: (0, 26, 0)}},
        p + 'queue2': {'rot': {0: (0, 0, 0), 1.3: (0, 30, 0)}},
    })
    return A
