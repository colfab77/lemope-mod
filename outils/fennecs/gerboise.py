"""Gerboise de course : monture des eclaireurs et des messagers fennecs.

Rongeur sauteur geant : corps en oeuf, enormes pattes arriere aux longs pieds, petits bras,
grosse tete ronde aux grands yeux, oreilles hautes (pave fin decoupe par la texture, comme les fennecs),
tres longue queue terminee par un pinceau noir et blanc.
Trois modeles : nue (sauvage), selle (selle legere + bride), messager (selle + etuis a messages,
sacoches et fanion). Fourrure : matieres des fennecs (meme peinture, 4 pelages).
Unites : pixels, sol a y = 0, l'avant vers -Z.
"""
import commun  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, fuseau, ovoide

SIEGE_Y = 22.0
SIEGE_Z = 1.0
PELAGES = ['sable', 'cendre', 'rouille', 'albinos']


def cote(s):
    return 'l' if s > 0 else 'r'


def gerboise(m, niveau=0):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 16, 4])
    c = 'corps'
    # ---------------------------------------------------------------- corps en oeuf (plus gros a l'arriere)
    ovoide(m, c, [0, 19.0, -11.0], [0, 15.4, 13.0], 5.6, 'f_fur', n=7, ep=1.0, oeuf=0.5)
    ovoide(m, c, [0, 15.6, -8.0], [0, 12.4, 9.0], 4.0, 'f_fur_light', n=4, ep=0.9, oeuf=0.4)     # ventre clair
    m.segment(c, [0, 21.8, -5.0], [0, -0.12, 1], 12.0, 4.0, 0.8, 'f_fur_dark')                  # dos plus sombre
    # ---------------------------------------------------------------- tete ronde, museau court
    m.bone('tete', c, [0, 20.0, -9.0])
    h = 'tete'
    ovoide(m, h, [0, 23.4, -7.6], [0, 21.8, -17.0], 4.2, 'f_fur', n=5, ep=0.95, oeuf=-0.5, bouts=0.45)
    ovoide(m, h, [0, 21.0, -11.0], [0, 20.6, -17.0], 2.6, 'f_fur_light', n=3, ep=0.7, oeuf=-0.3, bouts=0.5)
    m.cube(h, [-0.8, 21.2, -18.0], [1.6, 1.2, 1.0], 'f_nose')
    for s in (1, -1):
        box(m, h, s, 3.2, 22.4, -14.0, 1.0, 2.2, 2.6, 'f_eye', pivot=P(s, 3.6, 23.4, -12.8), rotation=[0, s * -24, 0])
        box(m, h, s, 3.1, 22.2, -14.2, 0.9, 2.6, 3.0, 'f_mark', pivot=P(s, 3.6, 23.4, -12.8), rotation=[0, s * -24, 0])
        for k in range(3):
            m.segment(h, P(s, 1.0, 20.9 - k * 0.3, -16.6 + k * 0.4), [s * 1, -0.05 - k * 0.1, 0.25], 5.0, 0.2, 0.2, 'f_tip')
        # oreilles hautes : pave fin (forme donnee par la texture) + touffe claire devant
        o = 'oreille_' + cote(s)
        bx_, by_, bz_ = P(s, 2.4, 25.4, -10.4)
        m.bone(o, h, [bx_, by_, bz_], [14, s * -14, s * -18])
        m.cube(o, [bx_ - 2.8, by_, bz_ - 0.3], [5.6, 11.0, 0.6], 'f_ear_h')
        lame(m, o, [bx_, by_ - 0.3, bz_ - 0.45], 4.0, 6.0, 0, 'f_ear_touffe', rot=(-14, 0, 0), faces=['north'])
        lame(m, o, [bx_, by_ - 0.2, bz_ - 0.6], 3.2, 1.6, 0.6, 'f_fur_light', rot=(-14, 0, 0))
    # ---------------------------------------------------------------- petits bras replies sous le poitrail
    for s in (1, -1):
        b = 'bras_' + cote(s)
        m.bone(b, c, P(s, 3.0, 13.6, -7.0))
        _, coude = m.segment(b, P(s, 3.0, 13.6, -7.0), [0, -0.6, -0.5], 3.6, 1.6, 1.6, 'f_fur')
        _, main = m.segment(b, coude, [0, -0.5, -0.8], 2.4, 1.2, 1.2, 'f_fur_light')
        m.horn(b, main, [0, -0.6, -1], 1.2, 0.6, 'f_claw', parts=1)
    # ---------------------------------------------------------------- enormes pattes arriere de sauteur
    for s in (1, -1):
        cu, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        hanche = P(s, 5.6, 15.0, 6.0)
        m.bone(cu, c, hanche)
        ovoide(m, cu, P(s, 5.6, 17.2, 7.4), P(s, 5.6, 9.6, 2.0), 3.8, 'f_fur', n=4, ep=1.05, oeuf=-0.4, bouts=0.45)   # cuisse musclee
        genou = P(s, 5.6, 9.6, 2.0)
        m.bone(ti, cu, genou)
        _, cheville = m.segment(ti, genou, [0, -0.62, 1], 9.0, 2.6, 2.4, 'f_fur')
        m.bone(pi, ti, cheville)
        _, orteils = m.segment(pi, cheville, [0, -0.32, -1], 11.0, 2.2, 1.6, 'f_fur_dark')          # long pied
        for dx in (-0.7, 0, 0.7):
            m.horn(pi, [orteils[0] + dx, orteils[1], orteils[2]], [0, -0.4, -1], 1.6, 0.6, 'f_claw', parts=1)
        box(m, pi, s, 4.6, 0.0, orteils[2] - 0.2, 2.0, 0.8, 5.0, 'f_fur_light')                     # coussinets
    # ---------------------------------------------------------------- tres longue queue et son pinceau
    m.bone('queue1', c, [0, 15.4, 11.6])
    _, p = m.segment('queue1', [0, 15.4, 11.6], [0, -0.08, 1], 11.0, 2.4, 2.4, 'f_fur')
    m.bone('queue2', 'queue1', p)
    _, p = m.segment('queue2', p, [0, 0.0, 1], 11.0, 1.7, 1.7, 'f_fur')
    m.bone('queue3', 'queue2', p)
    _, p2 = m.segment('queue3', p, [0, 0.14, 1], 7.0, 1.3, 1.3, 'f_fur')
    m.segment('queue3', p2, [0, 0.02, 1], 3.2, 3.0, 3.0, 'f_tip')                                 # pinceau noir...
    m.segment('queue3', [p2[0], p2[1], p2[2] + 3.0], [0, 0, 1], 2.6, 3.4, 3.4, 'f_fur_light')   # ...et blanc
    if niveau:
        harnais(m, niveau)
    return m


def harnais(m, niveau):
    m.bone('selle', 'corps', [0, SIEGE_Y, SIEGE_Z])
    s_ = 'selle'
    z0, y0 = SIEGE_Z, 20.4
    m.cube(s_, [-4.4, y0, z0 - 3.6], [8.8, 1.0, 7.4], 's_cloth')
    m.cube(s_, [-3.4, y0 + 1.0, z0 - 3.0], [6.8, 1.2, 6.0], 's_leather')
    lame(m, s_, [0, y0 + 2.0, z0 + 2.8], 5.6, 2.2, 1.0, 's_leather', rot=(-16, 0, 0))
    m.horn(s_, [0, y0 + 2.2, z0 - 2.8], [0, 1, -0.3], 2.4, 1.2, 's_bone', bend=(0, -0.2, -0.3), parts=2)
    for s in (1, -1):
        box(m, s_, s, 4.6, 12.4, z0 - 0.6, 0.5, 8.4, 1.2, 's_strap', pivot=P(s, 4.8, 20.0, z0), rotation=[0, 0, s * -10])
        box(m, s_, s, 5.4, 13.4, z0 - 1.2, 0.9, 0.5, 2.6, 's_iron')
        lame(m, s_, P(s, 4.4, y0 - 3.0, z0), 4.0, 3.4, 0.3, 's_cloth', rot=(0, 90, s * 16))
    # bride : licol autour du museau et rennes
    m.cube(s_, [-2.9, 20.0, -16.0], [5.8, 0.5, 0.6], 's_strap')
    m.cube(s_, [-2.9, 20.0, -16.0], [0.5, 3.4, 0.6], 's_strap')
    m.cube(s_, [2.4, 20.0, -16.0], [0.5, 3.4, 0.6], 's_strap')
    for s in (1, -1):
        m.segment(s_, P(s, 2.8, 21.0, -15.6), [s * 0.1, 0.12, 1], 13.0, 0.3, 0.3, 's_strap')
    if niveau < 2:
        return
    # messager : etuis a rouleaux, sacoches, fanion
    for s in (1, -1):
        m.segment(s_, P(s, 5.8, 17.4, z0 + 3.0), [0, 0.1, 1], 7.0, 1.6, 1.6, 's_brass')
        m.segment(s_, P(s, 5.8, 17.4, z0 + 2.4), [0, 0.1, 1], 0.8, 2.0, 2.0, 's_leather')
        box(m, s_, s, 5.0, 14.4, z0 + 2.6, 2.4, 3.6, 4.0, 's_leather')
        box(m, s_, s, 4.9, 17.4, z0 + 2.4, 2.6, 0.6, 4.4, 's_strap')
    m.segment(s_, [-3.0, y0 + 1.0, z0 + 4.4], [0.05, 1, 0.12], 14.0, 0.6, 0.6, 's_wood')
    lame(m, s_, [-3.0, y0 + 10.0, z0 + 5.4], 0.3, 4.6, 6.0, 'c_sail', rot=(0, 0, 0))
    m.cube(s_, [-3.3, y0 + 15.0, z0 + 5.6], [0.8, 0.8, 0.8], 's_brass')


def build(niveau=0):
    m = Model('gerboise_course')
    gerboise(m, niveau)
    chanfrein(m, seuil=1.6, frac=0.22, maxi=1.2)
    return m
