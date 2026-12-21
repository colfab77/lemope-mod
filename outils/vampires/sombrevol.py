"""Sombrevol : la grande chauve-souris de monte des vampires (d'apres roman_brunelia/Sombrevol.png).

Fourrure noire, immenses ailes de cuir noir a cinq doigts, grandes oreilles roses dedans, yeux rouges, gueule
ouverte sur des crocs, selle de cuir brun a etriers. Le modele est pose ailes grandes ouvertes ; les animations
les replient au sol (la bete marche sur ses poignets, comme une vraie chauve-souris).

Os (memes noms que les dragons pour le moteur Java) : root, corps, tete, machoire, oreille_l/r, bras_l/r,
avbras_l/r, doigt1..4_l/r, patte_l/r, queue, selle.
"""
import chemins_vampires  # noqa: F401
from geo import Model
from dragon import box, P, inside, scale_bones
from formes import chanfrein
import matieres_vampires as MV

NOM = 'dragon_sombrevol'
ECHELLE = 1.35
Y = 22.0          # hauteur des epaules et de l'aile (modele non mis a l'echelle)


def cote(s):
    return 'l' if s > 0 else 'r'


def panneau(m, s, poly, bone, y, pas=2.0):
    """Toile d'aile : bandes de 2 px (une seule face) qui remplissent le contour poly (points (x, z) cote gauche)."""
    xs = [p[0] for p in poly]
    zs = [p[1] for p in poly]
    x = min(xs)
    while x < max(xs) - 0.2:
        xc = x + pas / 2
        z = min(zs) - 1
        dedans = []
        while z < max(zs) + 1:
            if inside(poly, xc, z):
                dedans.append(z)
            z += 0.5
        if dedans:
            debut = prec = dedans[0]
            morceaux = []
            for zz in dedans[1:]:
                if zz - prec > 0.6:
                    morceaux.append((debut, prec))
                    debut = zz
                prec = zz
            morceaux.append((debut, prec))
            for a, b in morceaux:
                if b - a >= 0.8:
                    box(m, bone, s, x, y, a, pas, 0, b - a + 0.5, 'v_membrane', faces=['up'])
        x += pas


def feston(a, b, centre, k=0.28):
    """Point entre deux bouts de doigts, tire vers le poignet : bord de l'aile en festons."""
    mx, mz = (a[0] + b[0]) / 2, (a[1] + b[1]) / 2
    return (mx + (centre[0] - mx) * k, mz + (centre[1] - mz) * k)


def build(selle_visible=True):
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, Y, 0])
    c = 'corps'
    # corps trapu et fourre : poitrail large, dos, ventre
    m.cube(c, [-8, Y - 7, -12], [16, 14, 24], 'v_fourrure')
    m.cube(c, [-9, Y - 5, -12], [18, 10, 12], 'v_fourrure')                  # epaules puissantes
    m.cube(c, [-6, Y - 8, -10], [12, 2, 18], 'v_fourrure')                   # ventre
    m.cube(c, [-6.5, Y - 4, -13.5], [13, 10, 2], 'v_duvet')                  # poitrail ebouriffe
    m.cube(c, [-5, Y - 6, 11], [10, 9, 4], 'v_fourrure')                     # croupe
    # collerette de poils autour du cou
    for k in range(5):
        x = -7 + k * 3.5
        m.horn(c, [x, Y + 5, -12], [0, 0.6, 1], 5, 3, 'v_fourrure', parts=2)

    # tete : museau court de renard volant, crocs, oreilles immenses
    m.bone('tete', c, [0, Y + 3, -13])
    h = 'tete'
    z0 = -13
    m.cube(h, [-6, Y - 3, z0 - 10], [12, 11, 10], 'v_fourrure')
    m.cube(h, [-4, Y - 3, z0 - 15], [8, 6, 6], 'v_fourrure')                 # museau
    m.cube(h, [-2.5, Y + 0.5, z0 - 16], [5, 2.5, 1.5], 'v_skin')               # truffe plissee
    m.cube(h, [-1.6, Y + 1.2, z0 - 16.6], [1.2, 1, 0.8], 'v_cape')
    m.cube(h, [0.4, Y + 1.2, z0 - 16.6], [1.2, 1, 0.8], 'v_cape')
    m.cube(h, [-3.8, Y - 3.2, z0 - 15], [7.6, 1, 5], 'v_lip')                  # palais
    for s in (1, -1):
        m.mirror_group('tete')
        box(m, h, s, 2.2, Y + 2.5, z0 - 10.2, 2.4, 1.6, 0.4, 'v_gem')            # yeux rouges
        box(m, h, s, 1.8, Y + 4.2, z0 - 10.3, 3.2, 0.8, 0.5, 'v_cape', pivot=P(s, 3.4, Y + 4.6, z0 - 10), rotation=[0, 0, s * -18])
        m.horn(h, P(s, 2.6, Y - 3, z0 - 14), [0, -1, 0], 3.2, 1.2, 'v_fang', parts=2)     # grands crocs du haut
        m.horn(h, P(s, 1.2, Y - 3, z0 - 14.6), [0, -1, 0], 1.6, 0.7, 'v_fang', parts=2)
        m.mirror_group(None)
    # oreilles : grandes conques roses dedans, bord noir
    for s in (1, -1):
        o = 'oreille_' + cote(s)
        m.bone(o, h, P(s, 4, Y + 8, z0 - 5), [-12, s * -20, s * -34])
        m.mirror_group('oreille')
        box(m, o, s, 2.4, Y + 7.5, z0 - 7, 6, 15, 1.6, 'v_fourrure')
        box(m, o, s, 3.0, Y + 8.5, z0 - 7.4, 4.8, 12.5, 0.6, 'v_lip')
        m.horn(o, P(s, 5.4, Y + 22, z0 - 6.4), [0, 1, 0.2], 4, 2.6, 'v_fourrure', parts=2)
        m.mirror_group(None)
    # machoire ouverte, langue, crocs du bas
    m.bone('machoire', h, [0, Y - 3, z0 - 3], [16, 0, 0])
    j = 'machoire'
    m.cube(j, [-3.6, Y - 6, z0 - 14], [7.2, 3, 11], 'v_fourrure')
    m.cube(j, [-3, Y - 3.4, z0 - 13.5], [6, 0.6, 10], 'v_lip')
    for s in (1, -1):
        m.mirror_group('machoire')
        m.horn(j, P(s, 2.4, Y - 3.2, z0 - 13.4), [0, 1, 0], 2.4, 1.0, 'v_fang', parts=2)
        m.mirror_group(None)

    # ailes : bras, avant-bras, pouce griffu, quatre longs doigts ; la toile est portee par l'os de derriere
    epaule = (7.0, -7.0)
    coude = (24.0, -3.0)
    poignet = (48.0, -10.0)
    bouts = [(80.0, -30.0), (90.0, -6.0), (84.0, 20.0), (62.0, 34.0)]
    flanc = (6.0, 12.0)
    for s in (1, -1):
        cs = cote(s)
        b, ab = 'bras_' + cs, 'avbras_' + cs
        m.bone(b, c, P(s, epaule[0], Y, epaule[1]))
        m.mirror_group('aile')
        m.segment(b, P(s, epaule[0], Y, epaule[1]), [s * (coude[0] - epaule[0]), 0, coude[1] - epaule[1]], 18, 4.5, 4.5, 'v_fourrure')
        m.mirror_group(None)
        m.bone(ab, b, P(s, coude[0], Y, coude[1]))
        m.mirror_group('aile')
        m.segment(ab, P(s, coude[0], Y, coude[1]), [s * (poignet[0] - coude[0]), 0, poignet[1] - coude[1]], 25.5, 2.6, 2.6, 'v_cape')
        box(m, ab, s, poignet[0] - 1.8, Y - 1.8, poignet[1] - 1.8, 3.6, 3.6, 3.6, 'v_cape')
        m.horn(ab, P(s, poignet[0], Y + 1, poignet[1] - 1.5), [s * 0.3, 0.4, -1], 7, 2, 'v_cape', parts=3)       # pouce
        m.horn(ab, P(s, poignet[0] + s * 0.0, Y + 1, poignet[1] - 7.4), [0, -1, -0.4], 3, 1.2, 'v_claw', parts=2)
        m.mirror_group(None)
        for k, bout in enumerate(bouts):
            d = 'doigt%d_%s' % (k + 1, cs)
            m.bone(d, ab, P(s, poignet[0], Y, poignet[1]))
            dx, dz = bout[0] - poignet[0], bout[1] - poignet[1]
            L = (dx * dx + dz * dz) ** 0.5
            m.mirror_group('doigt')
            m.segment(d, P(s, poignet[0], Y + 0.3, poignet[1]), [s * dx, 0, dz], L, 1.3, 1.3, 'v_cape')
            m.mirror_group(None)
        # toiles : entre les doigts (portees par le doigt de derriere), puis le grand pan du flanc
        y = Y
        panneau(m, s, [poignet, bouts[0], feston(bouts[0], bouts[1], poignet), bouts[1]], 'doigt2_' + cs, y)
        panneau(m, s, [poignet, bouts[1], feston(bouts[1], bouts[2], poignet), bouts[2]], 'doigt3_' + cs, y)
        panneau(m, s, [poignet, bouts[2], feston(bouts[2], bouts[3], poignet), bouts[3]], 'doigt4_' + cs, y)
        panneau(m, s, [coude, poignet, bouts[3], feston(bouts[3], flanc, coude, 0.2), flanc, (7.0, 2.0)], 'avbras_' + cs, y)
        # petite membrane avant entre le bras et l'epaule
        panneau(m, s, [epaule, (coude[0], coude[1] - 3), coude, (7.0, 2.0)], 'bras_' + cs, y)

    # pattes arriere griffues, retournees comme celles des chauves-souris
    for s in (1, -1):
        p = 'patte_' + cote(s)
        m.bone(p, c, P(s, 5, Y - 6, 10))
        m.mirror_group('patte')
        m.segment(p, P(s, 5, Y - 6, 10), [s * 0.2, -1, 0.3], 12, 3.6, 3.6, 'v_fourrure')
        box(m, p, s, 4.2, Y - 18.5, 12, 3.6, 1.6, 4, 'v_skin')
        for k in range(4):
            m.horn(p, P(s, 4.6 + k * 0.9, Y - 18.5, 15.6), [0, -0.5, 1], 2.6, 0.8, 'v_claw', parts=2)
        m.mirror_group(None)
    m.bone('queue', c, [0, Y - 2, 14])
    m.horn('queue', [0, Y - 2, 14], [0, -0.3, 1], 6, 2.4, 'v_skin', parts=2)

    if selle_visible:
        selle(m)
    m = chanfrein(m, seuil=2.4, sauf=MV.VIVES + ('v_membrane',))
    scale_bones(m, [b.name for b in m.bones], [0, 0, 0], ECHELLE)
    return m


def selle(m):
    """Selle de cuir brun sur le garrot, sangle sous le ventre, etriers de metal."""
    m.bone('selle', 'corps', [0, Y + 7, -2])
    t = 'selle'
    m.cube(t, [-6.5, Y + 6.6, -9], [13, 1.6, 14], 'v_cuir')
    m.cube(t, [-5, Y + 8, -8], [10, 1.4, 12], 'v_cuir')
    m.cube(t, [-3, Y + 9, -10], [6, 3.5, 2.5], 'v_cuir')               # pommeau
    m.cube(t, [-5.5, Y + 9, 3], [11, 4, 2.2], 'v_cuir')                # troussequin
    m.cube(t, [-1, Y + 12, -10.4], [2, 1.2, 1.2], 'v_metal')
    for s in (1, -1):
        m.mirror_group('selle')
        box(m, t, s, 6.4, Y + 6.6, -8.5, 2.4, 1.2, 12, 'v_cuir')          # quartiers
        box(m, t, s, 8.4, Y - 8.4, -3.2, 0.6, 15.6, 2.4, 'v_cuir')        # sangle
        box(m, t, s, 9.0, Y - 2, -2.4, 0.4, 9, 0.8, 'v_cuir')             # etriviere
        box(m, t, s, 8.6, Y - 3.6, -3.2, 1.4, 0.6, 2.6, 'v_metal')        # etrier
        box(m, t, s, 8.6, Y - 3.6, -3.2, 1.4, 2.2, 0.5, 'v_metal')
        box(m, t, s, 8.6, Y - 3.6, -1.1, 1.4, 2.2, 0.5, 'v_metal')
        m.mirror_group(None)
    m.cube(t, [-8.4, Y - 8.4, -3.2], [16.8, 0.6, 2.4], 'v_cuir')


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
