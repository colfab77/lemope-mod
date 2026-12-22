"""Le Crapaud-Tonnerre : crapaud cornu geant, monture des hommes-lezards.

Masse anguleuse, gueule enorme, cornes au-dessus des yeux, pustules qui luisent sur le dos.
niveau 0 : sauvage ; 1 : selle tissee ; 2 : harnais de guerre (or, turquoise, plumes).
Os : root, corps, gorge, tete, machoire, langue1..3 (langue, langue2, langue3), epaule/avpatte/main_l/r, cuisse/tibia/pied_l/r, selle.
"""
import chemins  # noqa: F401
from geo import Model
from dragon import box, P
from formes import lame
from homme_lezard import cote, plume, eventail, echelle, poser_au_sol, biseau

K = 1.35
SIEGE = (19.0 * K, 4.0 * K)      # hauteur et avance du bassin du cavalier


def corps(m):
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 9, 4], [2, 0, 0])
    c = 'corps'
    m.cube(c, [-9.5, 4.5, -9.0], [19, 13.0, 11], 'l_peau')
    m.cube(c, [-8.8, 4.0, 1.0], [17.6, 12.4, 9], 'l_peau')
    m.cube(c, [-6.6, 4.0, 9.0], [13.2, 9.6, 5], 'l_peau')
    m.cube(c, [-7.8, 3.2, -9.6], [15.6, 3.0, 20], 'l_ventre')
    m.cube(c, [-7.4, 6.0, -10.0], [14.8, 7.0, 2.0], 'l_ventre')
    # arete dorsale en plaques, puis rangees de pustules lumineuses serties dans des bosses
    for i in range(4):
        lame(m, c, [0, 16.8 - i * 0.7, -6.5 + i * 4.2], 4.2 - i * 0.3, 4.0, 1.6, 'l_plaque', rot=(52, 0, 0))
    for s in (1, -1):
        m.mirror_group('dos')
        for i, (x, y, z, w) in enumerate(((4.8, 16.4, -4.5, 3.6), (7.4, 14.6, 0.2, 3.2), (4.6, 15.4, 3.6, 3.0), (7.2, 12.6, 6.4, 2.8), (4.0, 13.2, 9.6, 2.6), (8.8, 11.4, -4.0, 2.8))):
            pv = P(s, x, y, z)
            rot = [8, 20 * s, s * -(18 + x * 4)]
            box(m, c, s, x - w / 2, y - 1.2, z - w / 2, w, 2.4, w, 'l_plaque', pivot=pv, rotation=rot)
            box(m, c, s, x - w * 0.36, y + 0.6, z - w * 0.36, w * 0.72, 1.9, w * 0.72, 'l_poche', pivot=pv, rotation=rot)
        m.mirror_group(None)
        # colerette de voiles derriere la joue
        for i in range(5):
            lame(m, c, P(s, 9.2, 13.4 - abs(i - 2) * 1.2, -7.4 + i * 0.3), 3.6, 9.0 - abs(i - 2) * 1.1, 0, 'l_voile', rot=(24, s * -34, s * -(28 + i * 26)), faces=['north'])
    # tete : large coin aplati, soudee au corps
    m.bone('tete', c, [0, 12.0, -8.0], [-6, 0, 0])
    h = 'tete'
    m.cube(h, [-10.2, 11.4, -16.0], [20.4, 6.4, 8.6], 'l_peau')
    m.cube(h, [-8.8, 11.6, -19.6], [17.6, 4.8, 4.2], 'l_peau')
    m.cube(h, [-6.2, 11.8, -21.6], [12.4, 3.4, 2.4], 'l_peau')
    m.cube(h, [-3.6, 17.2, -14.8], [7.2, 1.2, 7.4], 'l_glyphe')
    m.cube(h, [-2.6, 15.8, -19.0], [5.2, 1.0, 4.6], 'l_plaque', pivot=[0, 16, -17], rotation=[-12, 0, 0])
    m.cube(h, [-8.6, 11.1, -19.0], [17.2, 0.5, 11], 'l_gueule')
    for s in (1, -1):
        m.mirror_group('tete')
        # orbites saillantes, oeil allume, corne en arcade
        pv = P(s, 7.0, 17.5, -13.5)
        box(m, h, s, 4.6, 16.0, -16.2, 5.0, 4.0, 5.4, 'l_peau', pivot=pv, rotation=[0, s * -12, s * -8])
        box(m, h, s, 5.4, 17.0, -16.6, 3.2, 2.1, 0.6, 'l_oeil', pivot=pv, rotation=[0, s * -12, s * -8])
        box(m, h, s, 9.4, 17.0, -15.6, 0.5, 2.1, 3.4, 'l_oeil', pivot=pv, rotation=[0, s * -12, s * -8])
        box(m, h, s, 4.0, 19.4, -17.0, 6.2, 1.3, 6.4, 'l_plaque', pivot=pv, rotation=[6, s * -12, s * 10])
        m.horn(h, P(s, 7.6, 20.0, -14.0), [s * 0.45, 1, 0.1], 7.0, 2.9, 'l_corne', bend=(s * -0.05, 0, 0.22), parts=4)
        m.horn(h, P(s, 9.6, 16.4, -10.6), [s * 1, 0.35, 0.5], 4.4, 2.2, 'l_corne', bend=(0, 0.1, 0.1), parts=3)
        box(m, h, s, 1.2, 15.0, -21.7, 1.2, 0.8, 0.4, 'l_noir')
        for i in range(5):                                                                    # crocs du haut
            m.horn(h, P(s, 1.4 + i * 1.55, 11.8, -21.2 + max(0, i - 2) * 1.0), [s * 0.08, -1, 0], 1.7 if i % 2 else 1.1, 0.8, 'l_dent', parts=1)
        m.mirror_group(None)
    m.bone('machoire', h, [0, 10.6, -8.4], [-7, 0, 0])
    j = 'machoire'
    m.cube(j, [-10.0, 6.6, -16.6], [20, 4.0, 8.8], 'l_peau')
    m.cube(j, [-8.6, 6.8, -20.4], [17.2, 3.6, 4.2], 'l_peau')
    m.cube(j, [-7.8, 5.6, -19.4], [15.6, 1.6, 11], 'l_ventre')
    m.cube(j, [-8.4, 10.3, -19.6], [16.8, 0.5, 11], 'l_gueule')
    for s in (1, -1):
        m.horn(j, P(s, 6.8, 10.0, -20.0), [s * 0.2, 1, -0.05], 4.6, 1.6, 'l_dent', parts=3)     # grands crocs
        for i in range(3):
            m.horn(j, P(s, 1.2 + i * 1.7, 10.2, -20.0), [0, 1, 0], 1.3, 0.7, 'l_dent', parts=1)
    m.bone('langue', j, [0, 10.8, -11.0])
    m.cube('langue', [-2.4, 10.7, -18.6], [4.8, 0.9, 8.6], 'l_langue')
    # deux rallonges cachees dans la premiere : elles coulissent quand la langue claque
    for i, (w, e) in enumerate(((2.1, 0.7), (1.8, 0.5)), 2):
        n = 'langue%d' % i
        m.bone(n, 'langue' if i == 2 else 'langue2', [0, 10.8, -11.0])
        m.cube(n, [-w, 11.15 - e / 2, -18.4 + (i - 2) * 0.2], [2 * w, e, 8.2], 'l_langue')
    # gorge qui gonfle (croassement-tonnerre)
    m.bone('gorge', c, [0, 6.6, -10.0])
    m.cube('gorge', [-6.6, 3.0, -14.6], [13.2, 5.6, 6.6], 'l_ventre')
    m.cube('gorge', [-4.4, 2.2, -15.6], [8.8, 4.6, 3.0], 'l_ventre')
    # pattes avant torses vers l'interieur
    for s in (1, -1):
        m.mirror_group('av')
        e, a, mn = 'epaule_' + cote(s), 'avpatte_' + cote(s), 'main_' + cote(s)
        m.bone(e, c, P(s, 8.6, 9.6, -5.0))
        m.segment(e, P(s, 7.6, 11.0, -5.0), [s * 0.75, -0.85, 0.1], 7.6, 5.6, 5.2, 'l_peau')
        m.bone(a, e, P(s, 12.4, 5.6, -4.4))
        m.segment(a, P(s, 12.6, 6.4, -4.2), [s * 0.02, -1, -0.45], 6.6, 4.2, 3.8, 'l_peau')
        m.horn(a, P(s, 13.6, 6.4, -3.2), [s * 0.8, 0.5, 0.7], 2.8, 1.5, 'l_plaque', parts=2)
        m.bone(mn, a, P(s, 12.6, 1.0, -6.8))
        doigts(m, mn, s, 12.6, 0.0, -6.8, -8, 4, 4.4, 1.5)
        # pattes arriere : cuisse enorme repliee
        m.mirror_group('ar')
        cu, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(cu, c, P(s, 7.0, 8.6, 10.0))
        m.segment(cu, P(s, 6.6, 7.4, 11.5), [s * 0.62, 0.62, -0.9], 13.5, 6.4, 8.4, 'l_peau')
        m.segment(cu, P(s, 8.6, 12.2, 11.4), [s * 0.62, 0.62, -0.9], 8.6, 5.2, 2.6, 'l_glyphe')
        m.bone(ti, cu, P(s, 13.0, 13.4, 2.4))
        m.segment(ti, P(s, 13.2, 14.6, 1.6), [s * 0.16, -1.1, 0.95], 15.4, 4.2, 4.8, 'l_peau')
        m.horn(ti, P(s, 13.8, 15.4, 1.4), [s * 0.5, 0.8, -0.8], 3.6, 2.0, 'l_plaque', parts=2)
        m.bone(pi, ti, P(s, 14.6, 2.2, 10.6))
        m.segment(pi, P(s, 14.6, 1.8, 12.0), [s * 0.12, -0.05, -1], 9.0, 3.8, 2.4, 'l_peau')
        doigts(m, pi, s, 15.4, 0.0, 3.6, 4, 4, 6.0, 1.5)
        m.mirror_group(None)


def doigts(m, bone, s, x, y, z, vers, n, long_, ep):
    m.cube(bone, [s * x - 2.4, y, z - 1.4], [4.8, 2.0, 3.6], 'l_peau')
    for i in range(n):
        a = (i - (n - 1) / 2) * 0.42 + vers * 0.02
        _, fin = m.segment(bone, [s * (x + (i - (n - 1) / 2) * 1.2), y + 0.8, z], [s * a, 0, -1], long_, ep, ep, 'l_peau')
        m.horn(bone, fin, [s * a, -0.25, -1], 1.6, 1.1, 'l_griffe', parts=2)


def selle(m, guerre):
    m.bone('selle', 'corps', [0, 16, 2])
    b = 'selle'
    # couverture tissee qui tombe sur les flancs, siege de cuir a dossier
    m.cube(b, [-6.4, 17.0, -4.0], [12.8, 1.2, 12.0], 'l_tissu')
    for s in (1, -1):
        lame(m, b, P(s, 6.2, 18.0, 2.0), 12.0, 11.0, 0.7, 'l_tissu', rot=(180, 90, s * 30))
        box(m, b, s, 9.2, 5.4, -3.2, 1.0, 5.0, 1.0, 'l_corde')
    m.cube(b, [-4.0, 18.0, -2.4], [8.0, 1.8, 8.4], 'l_cuir')
    lame(m, b, [0, 18.6, 6.0], 8.0, 6.4, 1.4, 'l_cuir', rot=(16, 0, 0))
    lame(m, b, [0, 23.6, 7.3], 8.8, 1.8, 1.8, 'l_orp', rot=(16, 0, 0))
    m.cube(b, [-3.0, 18.4, -4.4], [6.0, 3.2, 1.8], 'l_orp')
    m.cube(b, [-0.9, 21.2, -4.2], [1.8, 1.8, 1.4], 'l_turq', pivot=[0, 22, -3.5], rotation=[0, 0, 45])
    for s in (1, -1):                                                                         # renes
        m.polyline('tete', [P(s, 10.4, 12.0, -14.0), P(s, 11.0, 15.6, -10.0), P(s, 7.4, 19.4, -8.0)], 0.7, 0.7, 'l_cuir')
        box(m, 'tete', s, 9.9, 10.8, -15.4, 0.9, 2.6, 2.6, 'l_orp')
    if not guerre:
        for s in (1, -1):                                                                     # sacoches
            box(m, b, s, 8.6, 9.6, 4.6, 3.0, 5.0, 4.6, 'l_cuir', pivot=P(s, 9, 14, 6), rotation=[0, 0, s * 8])
            box(m, b, s, 8.4, 13.6, 4.4, 3.4, 1.4, 5.0, 'l_corde', pivot=P(s, 9, 14, 6), rotation=[0, 0, s * 8])
        return
    # chanfrein d'or, joyau, crinieres de plumes, plaques d'epaules
    h = 'tete'
    m.cube(h, [-3.4, 18.0, -15.8], [6.8, 1.4, 7.6], 'l_or')
    m.cube(h, [-2.4, 16.4, -20.6], [4.8, 1.2, 5.6], 'l_or', pivot=[0, 16.6, -17], rotation=[-12, 0, 0])
    m.cube(h, [-1.2, 18.6, -16.8], [2.4, 2.4, 1.2], 'l_lueur', pivot=[0, 19.8, -16.2], rotation=[0, 0, 45])
    eventail(m, h, [0, 18.6, -9.0], 9, -62, 62, 1.6, 2.6, 6.6, ['l_plumer', 'l_plumeo', 'l_plumev'], tilt=48, bombe=0.35)
    for s in (1, -1):
        for y in (2.2, 4.4):
            t = y / 7.0
            m.cube(h, [s * (7.6 + 0.45 * y * 0.9) - 1.7, 20.0 + y * 0.85, -15.4 + t * 0.6], [3.4, 1.0, 3.2], 'l_orp', pivot=P(s, 7.6 + 0.4 * y, 20 + y, -14), rotation=[0, 0, s * -22])
        e = 'epaule_' + cote(s)
        m.mirror_group('arm')
        box(m, e, s, 9.6, 8.0, -9.0, 4.0, 5.6, 8.0, 'l_or', pivot=P(s, 11, 10, -5), rotation=[0, 0, s * -38])
        box(m, e, s, 13.0, 8.8, -7.0, 1.2, 4.0, 4.0, 'l_turq', pivot=P(s, 11, 10, -5), rotation=[0, 0, s * -38])
        for i in range(5):
            plume(m, e, P(s, 13.6, 7.6, -8.4 + i * 1.6), 2.2, 6.0, ['l_plumer', 'l_plumeo'][i % 2], rot=(0, 90, s * (180 - 14)))
        m.mirror_group(None)
    for i in (-1, 1):                                                                          # etendards
        x = i * 3.6
        m.segment(b, [x, 19.0, 7.6], [i * 0.2, 1, 0.2], 18.0, 0.9, 0.9, 'l_bois')
        lame(m, b, [x + i * 3.6, 36.6, 11.2], 5.0, 11.0, 0.4, 'l_tissu', rot=(180, 0, 0))
        m.cube(b, [x + i * 3.6 - 3.2, 36.4, 10.8], [6.4, 1.0, 1.0], 'l_orp')
        eventail(m, b, [x + i * 3.6, 36.6, 11.2], 3, -26, 26, 0.6, 2.0, 5.4, ['l_plumev', 'l_plumer'], bombe=0.3)


def build(niveau=0):
    m = Model('crapaud_tonnerre')
    corps(m)
    if niveau:
        selle(m, niveau == 2)
    echelle(m, K)
    poser_au_sol(m, ['pied_l'])
    return biseau(m, frac=0.12, maxi=1.4)
