"""Grand serpent des glaces a collerette : meme famille que le serpent des glaces, mais plus long, entierement couvert de plumes,
sans cornes, avec une immense collerette de plumes rouges ouverte comme celle d'un cobra."""
import math
import matieres_serpents as mat
from givre import PAL as GIVRE, ROUGE
from geo import Model
from dragon import box, P
import formes_serpents as F
from formes_quadrupedes import poutre_axe

NOM = 'serpent_collerette'
PAL = dict(GIVRE)
PAL.update({k: ROUGE[k] for k in ('p1', 'p1b', 'p2', 'p2b', 'oeil')})
PAL.update({
    'b1': ('plume', (240, 244, 250), (186, 202, 228), (255, 255, 255)),
    'b2': ('plume', (196, 216, 238), (138, 166, 204), (234, 246, 255)),
    'bout': ('plume', (112, 176, 228), (58, 108, 178), (200, 236, 255)),
    'p3': ('plume', (255, 196, 150), (226, 108, 80), (255, 238, 214)),
})


def rond(m, os, c, a, dehors, arriere, L, W, mats, bout=0.3, e=1.0):
    """Plume tangente au corps : a = angle autour du corps (0 = dos), elle part vers l'exterieur et l'arriere."""
    dx, dy = math.sin(a), math.cos(a)
    d = [dx * dehors, dy * dehors, arriere]
    p = [c[0], c[1], c[2]]
    for l, w, mt in ((1 - bout, 1.0, mats[0]), (bout * 0.62, 0.78, mats[1]), (bout * 0.38, 0.42, mats[1])):
        p = poutre_axe(m, os, p, d, L * l, W * w, e, mt, a)


def build():
    mat.palette(PAL)
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    n = 17
    larg = [21, 22, 22.5, 22.5, 22, 21.4, 20.6, 19.6, 18.4, 17, 15.6, 14, 12.4, 10.8, 9.4, 8, 6.8, 6]
    ep = [w * 0.94 for w in larg]
    r0 = ep[0] * 0.53
    m.bone('corps', 'root', [0, r0, 0])
    lac = [12, 42, 70, 76, 54, 14, -30, -66, -82, -70, -36, 8, 46, 66, 52, 22, 0]
    segs = F.au_sol([e * 0.53 for e in ep], [15] * 11 + [13] * 6, lac, r0)
    for i, up in ((14, 16), (15, 36), (16, 54)):
        segs[i] = (segs[i][0], segs[i][1], up)
    q, fin = F.chaine(m, 'corps', F.ID, 'queue', r0, 0, 1, segs, (0, r0, 0))

    def plumage(os, z0, L, w, h, k0):
        """Deux rangs de plumes en tuiles tout autour du corps, sauf le ventre, et une crete rouge."""
        for r in range(2):
            z = z0 + 1 + r * L / 2
            for j in range(-3, 4):
                a = math.radians(j * 34 + (17 if r else 0) - (0 if r == 0 else 17))
                a += math.radians(8 * (r * 2 - 1))
                coul = ('b2', 'bout') if (j + r + k0) % 3 == 0 else ('b1', 'b2') if (j + k0) % 2 else ('b1', 'bout')
                rond(m, os, (math.sin(a) * w * 0.43, r0 + math.cos(a) * h * 0.41, z), a, 0.34, 1, L * 0.98, w * 0.31, coul, e=1.1)
            F.penne(m, os, [0, r0 + h * 0.42, z + 1], [0, 0.8, 1], 17 * w / 20, 4 * w / 20 + 1, *(('p1', 'p1b') if r else ('p2', 'p1')), roulis=90)
    for i, (os, za, zb, _, _) in enumerate(q):
        w, h = larg[i + 1], ep[i + 1]
        F.anneau(m, os, r0, za, zb, w * 0.94, h * 0.94, dos='dos', cote='dos', tuiles=1)
        plumage(os, za, zb - za, w, h, i)
        if i in (2, 7, 11):
            g = w / 21
            for s in (1, -1):
                m.mirror_group('nageoire%d' % i)
                for k in range(6):
                    a = math.radians(20 + k * 17)
                    F.penne(m, os, P(s, w * 0.44, r0 + 3 - k * 0.6, za + 11 - k * 1.5), [s * math.sin(a), 0.5 - 0.09 * k, math.cos(a)], (36 - abs(k - 2) * 3) * g, 6.6 * g,
                            *(('p1', 'p1b') if k % 2 == 0 else ('p2', 'p2b')), roulis=s * 18)
                m.mirror_group(None)
    # traine de longues plumes rouges
    b, _, z, _ = fin
    m.bone('panache', b, [0, r0, z])
    m.cube('panache', [-4, r0 - 4, z - 2], [8, 8, 4], 'argent')
    for s in (1, -1):
        m.mirror_group('panache')
        for k, (a, up, L) in enumerate(((0.08, 0.16, 66), (0.26, 0.1, 56), (0.48, 0.18, 46), (0.78, 0.04, 36), (1.1, 0.12, 25))):
            F.penne(m, 'panache', P(s, 1.4 + k * 0.6, r0 + 0.6 - k * 0.5, z), [s * a, up, 1], L, 6.6, *(('p1', 'p1b') if k % 2 == 0 else ('p2', 'p3')), roulis=s * 12, bout=0.25)
        m.mirror_group(None)

    cs = [(13, 0, 14), (13, 8, 40), (13, 8, 64), (13, 2, 80), (13, 0, 86), (13, -2, 78), (12, -2, 60), (10, 0, 32)]
    cl = [22, 21.5, 20.5, 19.5, 18.5, 17.5, 16.8, 16]
    c, fin = F.chaine(m, 'corps', F.ID, 'cou', r0, 0, -1, cs, (0, r0, 0))
    for i, (os, za, zb, _, _) in enumerate(c):
        w, h = cl[i], cl[i] * 0.94
        F.anneau(m, os, r0, za, zb, w * 0.94, h * 0.94, dos='dos', cote='dos', tuiles=1)
        plumage(os, zb, za - zb, w, h, i)
    # collerette de cobra : eventail de tres longues plumes de chaque cote du cou, en trois rangs (du dos vers la gorge).
    # Chaque cote est porte par un os par anneau : elle pourra se fermer et s'ouvrir.
    #   os du cou : (nombre de plumes, angle bas, angle haut, longueur) ; angle 0 = droit sur le cote, + = vers la tete
    evt = {3: (3, -58, -30, 44), 4: (4, -28, 4, 56), 5: (4, 8, 34, 62), 6: (4, 38, 66, 58)}
    for i, (nb, a0, a1, L) in evt.items():
        os, za, zb, _, _ = c[i]
        for s in (1, -1):
            o = 'coll%d_%s' % (i, 'l' if s > 0 else 'r')
            base = P(s, 6, r0 + 1, (za + zb) / 2)
            m.bone(o, os, base)
            m.mirror_group('coll%d' % i)
            for rang, (kL, W, dy, cs1) in enumerate(((1.0, 8.6, 1.6, (('p1', 'p1b'), ('p2b', 'p1b'))), (0.68, 7.6, -0.2, (('p2', 'p1'), ('p1', 'p2'))), (0.4, 6.6, -2.0, (('b1', 'p3'), ('b1', 'p2'))))):
                for k in range(nb):
                    a = math.radians(a0 + (a1 - a0) * (k + (0.5 if rang == 1 else 0)) / max(1, nb - 1))
                    z0 = za + (zb - za) * (k + 0.5) / nb
                    F.penne(m, o, [s * 6, r0 + dy - (k % 2) * 0.35, z0], [s * math.cos(a), 0.10 - 0.06 * rang, -math.sin(a)], L * kL * (1 - 0.05 * (k % 2)), W, *cs1[(k + i) % 2], roulis=0, bout=0.24, e=1.2)
            m.mirror_group(None)
    # joyau de glace a la gorge
    m.cube('cou4', [-5, r0 - 12, -49], [10, 3, 8], 'argent')
    m.cube('cou4', [-2.8, r0 - 13.2, -47.4], [5.6, 3, 5], 'glace')

    b, _, z, _ = fin
    y = r0 + 1
    t, g = F.tete(m, b, y, z + 2, 23, 18, 35, gueule=22, incl=-42, crocs=10, joue=11, nez=0.48)
    # pas de cornes : une crete de plumes couchees, des plumes de joue et des sourcils de plumes
    for k in range(5):
        F.penne(m, t, [0, y + 8.4 - k * 0.3, z - 20 + k * 5], [0, 0.55 + 0.1 * k, 1], 20 + k * 6, 6, *(('p1', 'p1b') if k % 2 else ('p2', 'p1')), roulis=0, bout=0.28)
    for s in (1, -1):
        m.mirror_group('coiffe')
        for k in range(4):
            F.penne(m, t, P(s, 5, y + 8, z - 17 + k * 5), [s * (0.35 + 0.1 * k), 0.5 + 0.06 * k, 1], 19 + k * 5, 5.4, *(('b1', 'p2') if k % 2 else ('p1', 'p1b')), roulis=s * -20)
        for k in range(5):
            F.penne(m, t, P(s, 10, y + 5 - k * 2.4, z - 8 + (k % 2)), [s * (0.75 + 0.05 * k), 0.5 - 0.34 * k, 1], 27 - k * 3, 5.6, *(('p1', 'p1b') if k % 2 == 0 else ('b1', 'p2')), roulis=s * (30 + 14 * k))
        F.penne(m, g, P(s, 4, y - 7.4, z - 15), [s * 0.35, -0.8, 0.9], 14, 4.6, 'b1', 'p2')
        m.mirror_group(None)
    m.cube(t, [-2.2, y + 7.8, z - 21], [4.4, 3, 4.4], 'glace', pivot=[0, y + 8, z - 19], rotation=[-9, 45, 0])
    return m
