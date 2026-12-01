"""Le sanglier de guerre du clan porcin : grand comme un gros rhinoceros, des defenses d'elephant.

Avant lourd : enorme bosse d'epaules herissee de soies, tete en coin tres basse, petit arriere-train,
pattes courtes et epaisses sur des sabots fendus. Les defenses sortent de la gueule, s'ecartent puis
remontent vers l'avant comme celles d'un mammouth.

Trois configurations (meme texture) :
- '' : sauvage ;
- '_selle' : sellee pour la guerre (tapis, selle de cuir et d'os, frontal de fer a pointes, plaques sur les flancs, renes) ;
- '_selle_coffre' : en plus, sacoches et coffres de selle, chaines aux defenses, collier a pointes, trophees.
Unites : pixels (16 = un bloc), sol a y = 0, l'avant vers -Z.
"""
import math
import outils_porcins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import chanfrein, lame, ovoide, fuseau

SIEGE_Y = 37.0
SIEGE_Z = 3.0


def cote(s):
    return 'l' if s > 0 else 'r'


def sanglier(m, niveau=0, e=1.0, racine='root', dx=0.0, dz=0.0, pre=''):
    """Construit le sanglier ; pre/dx/dz servent a en atteler deux au traineau."""
    def B(n):
        return pre + n

    def X(p):
        return [p[0] * e + dx, p[1] * e, p[2] * e + dz]

    def cube(bone, o, sz, mat, **kw):
        if 'pivot' in kw and kw['pivot'] is not None:
            kw['pivot'] = X(kw['pivot'])
        return m.cube(B(bone), X(o), [x * e for x in sz], mat, **kw)

    def bx(bone, s, x, y, z, sx, sy, sz, mat, **kw):
        ox = x if s > 0 else -(x + sx)
        return cube(bone, [ox, y, z], [sx, sy, sz], mat, **kw)

    def ov(bone, a, b, R, mat, **kw):
        return ovoide(m, B(bone), X(a), X(b), R * e, mat, **kw)

    def horn(bone, p, d, L, base, mat, **kw):
        return m.horn(B(bone), X(p), d, L * e, base * e, mat, **kw)

    def seg(bone, p, d, L, w, h, mat, **kw):
        return m.segment(B(bone), X(p), d, L * e, w * e, h * e, mat, **kw)

    def lm(bone, p, larg, long_, ep, mat, rot):
        return lame(m, B(bone), X(p), larg * e, long_ * e, ep * e, mat, rot=rot)

    def bone(n, parent, piv, rot=(0, 0, 0)):
        return m.bone(B(n), parent if parent == racine else B(parent), X(piv), rot)

    if racine == 'root' and not pre:
        m.bone('root', None, [0, 0, 0])
    bone('corps', racine, [0, 24, -4])
    c = 'corps'
    # ------------------------------------------------------------------ corps : gros avant, arriere plus etroit
    ov(c, [0, 25, -24], [0, 24, 20], 12.5, 'f_fur', n=6, ep=1.05, oeuf=-0.35, bouts=0.5)
    ov(c, [0, 31, -22], [0, 29, 2], 10.5, 'f_fur_dark', n=4, ep=0.9, bouts=0.55)            # bosse d'epaules
    ov(c, [0, 18.5, -18], [0, 18.5, 14], 8.0, 'f_fur_light', n=4, ep=0.5, bouts=0.5)        # ventre
    # brosse de soies : tres haute sur le garrot, puis le long de l'echine
    for i in range(7):
        z = -26 + i * 3.4
        hh = 9.0 - abs(i - 2) * 0.8
        y = 37.5 - max(0, i - 2) * 0.9
        lm(c, [0, y - 2.0, z], 8.0 - i * 0.35, max(2.5, hh), 1.4, 'p_bristle', (24, 0, 0))
    # ------------------------------------------------------------------ pattes courtes et epaisses
    for i, (z, y0) in enumerate(((-15.0, 22.0), (12.0, 21.0))):
        for s in (1, -1):
            haut, bas = ('epaule_', 'avpatte_') if i == 0 else ('cuisse_', 'tibia_')
            hb, bb = B(haut + cote(s)), B(bas + cote(s))
            hx = 8.0 if i == 0 else 7.0
            m.bone(hb, B(c), X(P(s, hx, y0, z)))
            m.bone(bb, hb, X(P(s, hx, 11.0, z)))
            m.mirror_group(pre + 'patte%d' % i)
            w1 = 8.4 if i == 0 else 8.0
            bx(haut + cote(s), s, hx - w1 / 2, 10.0, z - 4.4, w1, y0 - 8.0, 8.8, 'f_fur')
            bx(bas + cote(s), s, hx - 2.6, 3.0, z - 2.6, 5.2, 8.4, 5.2, 'f_fur')
            bx(bas + cote(s), s, hx - 3.0, 2.4, z - 3.0, 6.0, 2.6, 6.0, 'f_fur_dark')         # fanon
            for ddx in (-1.4, 1.4):
                bx(bas + cote(s), s, hx + ddx - 1.3, 0.0, z - 4.0, 2.6, 2.8, 4.8, 'p_hoof')
            m.mirror_group(None)
    # ------------------------------------------------------------------ tete en coin, tres basse
    bone('cou', c, [0, 26, -26])
    ov('cou', [0, 27, -22], [0, 24, -32], 10.0, 'f_fur', n=3, ep=1.0, bouts=0.8)
    bone('tete', 'cou', [0, 24, -32], (10, 0, 0))
    h = 'tete'
    cube(h, [-7.0, 17.0, -42.0], [14.0, 13.0, 11.0], 'f_fur')
    cube(h, [-6.0, 29.0, -41.0], [12.0, 2.0, 9.0], 'f_fur_dark')
    cube(h, [-5.2, 16.6, -50.0], [10.4, 10.0, 8.4], 'f_fur')
    cube(h, [-4.2, 17.0, -55.0], [8.4, 8.0, 5.4], 'f_fur')
    cube(h, [-4.0, 24.6, -54.0], [8.0, 1.4, 12.0], 'f_fur_dark')                            # chanfrein
    cube(h, [-3.9, 17.4, -56.2], [7.8, 6.8, 1.4], 'p_snout')
    for s in (1, -1):
        m.mirror_group(pre + 'oeil')
        bx(h, s, 5.2, 25.0, -42.3, 1.8, 1.2, 0.6, 'f_eye')
        bx(h, s, 4.6, 26.4, -42.8, 3.0, 1.2, 1.4, 'f_fur_dark')
        m.mirror_group(None)
        # favoris de soies sur les joues
        lm(h, P(s, 6.8, 18.0, -36.0), 6.0, 7.0, 1.2, 'p_bristle', (16, 0, s * -112))
    bone('machoire', h, [0, 18.0, -40.0])
    cube('machoire', [-4.4, 14.4, -54.0], [8.8, 3.0, 14.0], 'f_fur_light')
    # defenses d'elephant : sortent de la levre, s'ecartent, puis remontent vers l'avant
    for s in (1, -1):
        m.mirror_group(pre + 'defense')
        horn(h, P(s, 4.8, 18.0, -50.0), [s * 0.55, -0.35, -1], 30.0, 4.2, 'p_tusk', bend=(s * -0.12, 0.42, 0.12), parts=6)
        horn('machoire', P(s, 3.8, 16.4, -51.0), [s * 0.6, 0.7, 0.4], 5.0, 1.8, 'p_tusk', bend=(0, -0.1, 0.3), parts=2)
        m.mirror_group(None)
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        px, py, pz = P(s, 5.6, 30.0, -36.0)
        bone(o, h, [px, py, pz], (-30, s * -20, s * -50))
        m.mirror_group(pre + 'oreille')
        cube(o, [px - 2.6, py, pz - 0.7], [5.2, 3.0, 1.4], 'f_fur')
        cube(o, [px - 1.8, py + 3.0, pz - 0.6], [3.6, 2.6, 1.2], 'f_fur')
        cube(o, [px - 0.9, py + 5.6, pz - 0.5], [1.8, 2.0, 1.0], 'f_tip')
        m.mirror_group(None)
    # queue courte, touffue
    bone('queue1', c, [0, 28, 20], (40, 0, 0))
    seg('queue1', [0, 28, 19], [0, 0, 1], 5.0, 1.8, 1.8, 'f_fur')
    bone('queue2', 'queue1', [0, 28, 24])
    fuseau(m, B('queue2'), X([0, 28, 23.5]), X([0, 28, 29]), 2.0 * e, 3.4 * e, 'p_bristle', n=1, ep=1.0)
    if niveau >= 1:
        selle(m, niveau, cube, bx, horn, seg, bone, B)
    return m


def selle(m, niveau, cube, bx, horn, seg, bone, B):
    bone('selle', 'corps', [0, SIEGE_Y, SIEGE_Z])
    s_ = 'selle'
    y0, z0 = 33.0, SIEGE_Z
    # tapis de laine teinte qui tombe sur les flancs, selle de cuir a pommeau en defense
    cube(s_, [-12.0, y0 - 1.0, z0 - 9.0], [24.0, 2.6, 18.0], 'c_cloth')
    for s in (1, -1):
        bx(s_, s, 11.0, y0 - 13.0, z0 - 9.0, 1.2, 12.6, 18.0, 'c_cloth', pivot=P(s, 11.6, y0, z0), rotation=[0, 0, s * -12])
    cube(s_, [-6.0, y0 + 1.6, z0 - 6.0], [12.0, 2.8, 12.0], 's_leather')
    cube(s_, [-6.0, y0 + 4.0, z0 + 4.0], [12.0, 5.0, 2.0], 's_leather')                      # troussequin
    horn(s_, [0, y0 + 4.0, z0 - 5.6], [0, 1, -0.4], 6.0, 2.0, 'p_tusk', bend=(0, -0.2, -0.3), parts=3)
    for s in (1, -1):
        bx(s_, s, 10.6, 16.0, z0 - 1.2, 1.0, 18.0, 2.4, 's_strap', pivot=P(s, 11.0, y0, z0), rotation=[0, 0, s * -14])
        bx(s_, s, 12.6, 18.0, z0 - 2.4, 1.6, 1.0, 4.8, 's_iron')                             # etrier
        # plaques de fer sur les flancs (barde)
        bx(s_, s, 12.2, 18.0, z0 - 22.0, 1.4, 10.0, 12.0, 'c_metal', pivot=P(s, 12.4, 28.0, z0 - 16.0), rotation=[0, 0, s * -8])
        horn(s_, P(s, 13.6, 23.0, z0 - 16.0), [s * 1, 0.2, 0], 4.0, 1.6, 'c_metal2', parts=2)
    # frontal de fer a pointes, attache a la tete
    bone('casque', 'tete', [0, 26, -44])
    cube('casque', [-6.2, 24.4, -50.4], [12.4, 2.4, 14.0], 'c_metal')
    cube('casque', [-5.0, 26.6, -47.0], [10.0, 2.0, 8.0], 'c_metal')
    for i, z in enumerate((-48.0, -44.0, -40.0)):
        horn('casque', [0, 28.4, z], [0, 1, 0.3], 5.0 - i, 2.0, 'c_metal2', parts=2)
    # renes
    for s in (1, -1):
        seg('selle', P(s, 6.2, 22.0, -52.0), [s * 0.0, 0.55, 1], 42.0, 0.6, 0.6, 's_strap')
    if niveau >= 2:
        # sacoches de cuir, petits coffres, collier a pointes, chaines aux defenses, trophees de cranes
        for s in (1, -1):
            bx(s_, s, 12.6, 21.0, z0 + 4.0, 5.0, 8.0, 9.0, 's_wood')
            bx(s_, s, 12.8, 21.4, z0 + 4.4, 4.8, 1.2, 8.2, 's_iron')
            bx(s_, s, 12.8, 26.2, z0 + 4.4, 4.8, 1.2, 8.2, 's_iron')
            bx(s_, s, 12.0, 20.0, z0 + 13.6, 4.0, 7.0, 6.0, 's_leather')
            bx(s_, s, 10.0, 31.0, z0 + 10.0, 3.0, 3.0, 3.0, 'f_bone')                         # crane
        bone('collier', 'cou', [0, 26, -28])
        for i in range(8):
            a = math.radians(-160 + i * 320 / 7)
            px, py = math.sin(a) * 11.0, 26.0 + math.cos(a) * 10.0
            cube('collier', [px - 1.6, py - 1.6, -30.0], [3.2, 3.2, 3.2], 'c_metal')
            horn('collier', [px, py, -28.4], [math.sin(a), math.cos(a), 0], 4.0, 1.8, 'c_metal2', parts=2)


VIVES = ('f_eye', 'p_bristle', 'p_ember', 'c_gem')


def build(niveau=0):
    m = Model('sanglier_guerre')
    sanglier(m, niveau)
    return chanfrein(m, seuil=1.6, frac=0.22, maxi=1.6, sauf=VIVES)
