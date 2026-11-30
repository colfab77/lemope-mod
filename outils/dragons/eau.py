"""Le Dragon d'Eau : leviathan des abysses, entre la baleine et le mosasaure.

Corps de cetace massif, ventre plisse couleur d'os, quatre nageoires : les deux de devant, immenses et bordees
de tubercules comme celles d'une baleine a bosse, lui servent d'ailes pour voler au ras des vagues.
Tete de crocodile geant : machoire tres longue et tres large, herissee de dents qui depassent.
Queue puissante de mosasaure terminee par une large nageoire caudale en croissant.
Bleu abyssal presque noir, bernacles, taches bioluminescentes.
"""
import random
import commun  # noqa: F401
import matieres
from geo import Model
from dragon import box, P, scale_bones
from formes import arrondir, troncon, cote

NOM = 'dragon_eau'
# encore plus long, plus grand et plus massif : queue allongee, puis toute la bete agrandie
ALLONGE = 1.4
ECHELLE = 1.45
R = random.Random(11)


def palme(m, bone, s, x0, x1, y, z0, c0, c1, ep0, ep1, recul, n, tubercules=True):
    """Nageoire de baleine : une suite de plaques qui s'affinent et reculent vers le bout."""
    dx = (x1 - x0) / n
    for i in range(n):
        t = i / n
        x = x0 + dx * i
        corde = c0 + (c1 - c0) * t
        ep = ep0 + (ep1 - ep0) * t
        zf = z0 + recul * t * t
        box(m, bone, s, x, y - ep / 2, zf, dx + 0.6, ep, corde, 'ecaille_clair')
        box(m, bone, s, x + 0.3, y - ep / 2 - 0.4, zf + corde * 0.35, dx, 0.5, corde * 0.6, 'ventre')
        if tubercules and i % 2 == 0:
            box(m, bone, s, x + dx * 0.3, y - ep * 0.35, zf - 1.2, dx * 0.5, ep * 0.7, 1.6, 'masque')


def bernacles(m, bone, zone, n):
    """Grappes de bernacles (petites coupes d'os) dans une zone ((x0,x1),(y),(z0,z1))."""
    (x0, x1), y, (z0, z1) = zone
    for _ in range(n):
        x, z = R.uniform(x0, x1), R.uniform(z0, z1)
        t = R.uniform(1.2, 2.4)
        m.cube(bone, [x - t / 2, y, z - t / 2], [t, 1.2, t], 'masque')


def build(selle_visible=True):
    matieres.palette('eau')
    matieres.BRAISE[0] = 0.05
    matieres.PLAQUES_LUMINEUSES[0] = False
    matieres.LUEUR_PLUMES[0] = 0.0
    matieres.VEINES[:] = []
    matieres.HAUTEUR[:] = [0.0, 50.0]
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])

    # ------------------------------------------------------------------ corps de cetace
    m.bone('corps', 'root', [0, 22, 0])
    c = 'corps'
    troncon(m, c, 22, -34, 0, 42, 36, 0.92, 'ecaille_clair', n=3)
    troncon(m, c, 22, 0, 46, 38, 33, 0.72, 'ecaille_clair', n=4)
    m.cube(c, [-14, 3.6, -32], [28, 2, 66], 'ventre')                 # ventre plisse
    m.cube(c, [-10, 3.4, 30], [20, 2, 14], 'ventre')
    m.cube(c, [-12, 39.6, -30], [24, 1.6, 60], 'ecaille')
    for s in (1, -1):
        m.mirror_group('flanc')
        # rangee de taches bioluminescentes le long des flancs
        for k, z in enumerate(range(-28, 40, 8)):
            box(m, c, s, 20.6 - max(0, z) * 0.1, 16 + (k % 2) * 3, z, 0.6, 1.4, 1.4, 'magma')
        m.mirror_group(None)
    # ecailles osseuses (scutes) sur le dos, derriere la selle
    for k, z in enumerate(range(0, 44, 6)):
        for s in (1, -1):
            box(m, c, s, 3, 40 - k * 0.5, z, 3, 2.5, 4, 'ecaille_sombre')
        m.horn(c, [0, 40.5 - k * 0.5, z + 2], [0, 1, 0.8], 6 - k * 0.4, 3, 'corne', parts=2)
    bernacles(m, c, ((-14, 14), 40.2, (8, 40)), 14)

    # ------------------------------------------------------------------ nageoires de devant (ses ailes)
    for s in (1, -1):
        n1, n2 = 'nageA1_' + cote(s), 'nageA2_' + cote(s)
        m.bone(n1, c, P(s, 18, 18, -20), [0, 0, 0])
        m.bone(n2, n1, P(s, 40, 18, -20), [0, 0, 0])
        m.mirror_group('nageA')
        box(m, n1, s, 16, 13, -28, 25, 10, 18, 'ecaille_clair')
        box(m, n1, s, 18, 12.4, -24, 22, 1, 12, 'ventre')
        palme(m, n2, s, 40, 112, 18, -26, 30, 10, 6, 2, 22, 9)
        m.mirror_group(None)
    # nageoires de derriere
    for s in (1, -1):
        n1 = 'nageB1_' + cote(s)
        m.bone(n1, c, P(s, 15, 12, 30), [0, 0, 0])
        m.mirror_group('nageB')
        box(m, n1, s, 13, 8, 24, 8, 8, 12, 'ecaille_clair')
        palme(m, n1, s, 20, 54, 12, 24, 16, 7, 4, 1.6, 12, 5)
        m.mirror_group(None)

    # ------------------------------------------------------------------ cou court et epais
    m.bone('cou1', c, [0, 24, -32], [6, 0, 0])
    troncon(m, 'cou1', 24, -30, -46, 34, 28, 0.9, 'ecaille_clair', n=2)
    m.cube('cou1', [-11, 9.6, -46], [22, 2, 16], 'ventre')

    # ------------------------------------------------------------------ tete de crocodile geant
    m.bone('tete', 'cou1', [0, 24, -44], [-6, 0, 0])
    h = 'tete'
    m.cube(h, [-14, 16, -66], [28, 18, 24], 'ecaille_clair')           # crane
    m.cube(h, [-11, 33.5, -64], [22, 2, 20], 'ecaille')
    troncon(m, h, 19.5, -64, -110, 26, 11, 0.78, 'ecaille_clair', n=4)  # museau long et large
    m.cube(h, [-10, 14, -122], [20, 9, 14], 'ecaille_clair')            # bout du museau, elargi
    m.cube(h, [-9, 13.6, -120], [18, 1, 56], 'bouche')
    m.cube(h, [-6, 14.5, -70], [12, 2, 8], 'magma')                      # gorge lumineuse
    # osteodermes : rangees de bosses sur le crane et le museau
    for k, z in enumerate(range(-112, -66, 6)):
        for s in (1, -1):
            box(m, h, s, 2.5 + (k % 2), 24.5 - max(0, (-z - 70)) * 0.03, z, 2.6, 1.6, 3, 'ecaille_sombre')
    bernacles(m, h, ((-10, 10), 34.6, (-62, -48)), 6)
    for s in (1, -1):
        m.mirror_group('tete')
        # orbites hautes, arcade lourde, oeil lumineux
        box(m, h, s, 9, 30, -64, 6, 6, 12, 'ecaille', pivot=P(s, 12, 32, -58), rotation=[-6, s * 8, s * -10])
        box(m, h, s, 13.6, 27, -62, 0.8, 4, 6, 'ecaille_sombre')
        box(m, h, s, 13.9, 28, -61.4, 0.6, 2, 4, 'oeil')
        box(m, h, s, 4, 23, -121, 2.4, 1.6, 2.4, 'ecaille_sombre')       # narines
        # cornes osseuses courtes derriere le crane, epines de la machoire
        m.horn(h, P(s, 11, 30, -44), [s * 0.5, 0.4, 1], 18, 5, 'corne', bend=(s * 0.02, 0.04, 0), parts=4)
        m.horn(h, P(s, 13, 22, -46), [s * 0.9, -0.1, 0.8], 12, 3.6, 'corne', parts=3)
        # dents du haut : longues, elles depassent par-dessus la machoire
        for j in range(13):
            z = -121 + j * 4.2
            L = 6 if j in (0, 3, 7) else 4.2
            x = 9.6 if z < -108 else 9.6 + (z + 108) * 0.06
            box(m, h, s, x - 1.6, 14 - L, z, 1.6, L, 1.6, 'dent')
        m.mirror_group(None)

    m.bone('machoire', h, [0, 16, -60], [0, 0, 0])
    j = 'machoire'
    troncon(m, j, 10, -62, -112, 27, 10, 0.8, 'ecaille_clair', n=4)
    m.cube(j, [-10.5, 5, -124], [21, 9, 14], 'ecaille_clair')
    m.cube(j, [-11, 4.6, -112], [22, 1.2, 50], 'ventre')
    m.cube(j, [-9, 14.4, -122], [18, 0.6, 58], 'bouche')
    m.cube(j, [-4, 14.8, -100], [8, 1, 30], 'langue')
    for s in (1, -1):
        m.mirror_group('machoire')
        for k in range(13):
            z = -122 + k * 4.2
            L = 5.5 if k in (1, 5, 9) else 4
            x = 9.2 if z < -108 else 9.2 + (z + 108) * 0.07
            box(m, j, s, x - 1.5, 14.6, z, 1.5, L, 1.5, 'dent')
        m.mirror_group(None)
    scale_bones(m, ('tete', 'machoire'), [0, 24, -44], 1.05)

    # ------------------------------------------------------------------ queue de mosasaure et nageoire caudale
    prev, z0, y0 = c, 44, 24
    queues = [(18, 28, 24, 6), (18, 24, 20, 4), (18, 20, 17, 2), (17, 16, 14, 0), (16, 13, 11, -2), (15, 10, 8, -4), (14, 7, 6, -4)]
    for i, (L, w, hh, rx) in enumerate(queues):
        L = round(L * ALLONGE)
        n = 'queue%d' % (i + 1)
        m.bone(n, prev, [0, y0, z0], [rx, 0, 0])
        troncon(m, n, y0, z0 - 1, z0 + L + 1, w, hh, 0.86, 'ecaille_clair')
        m.cube(n, [-w / 2 + 2.5, y0 - hh / 2 - 0.6, z0], [w - 5, 1.5, L * 0.9], 'ventre')
        for s in (1, -1):
            box(m, n, s, 1.5, y0 + hh / 2 - 0.8, z0 + 2, 2.4, 2, L * 0.5, 'ecaille_sombre')
        if i < 4:
            bernacles(m, n, ((-w / 3, w / 3), y0 + hh / 2 - 0.3, (z0 + 2, z0 + L - 2)), 2)
        prev, z0 = n, z0 + L
    q = prev
    # caudale en croissant : deux lobes qui s'ecartent et reculent
    for s in (1, -1):
        m.mirror_group('caudale')
        dx = 4.2
        for i in range(9):
            t = i / 9
            x = 2 + dx * i
            corde = 16 - 11 * t
            zf = z0 - 10 + 18 * t * t
            box(m, q, s, x, y0 - 1.5 + t, zf, dx + 0.6, 3 - 1.6 * t, corde, 'ecaille_clair')
        m.mirror_group(None)
    m.cube(q, [-3, y0 - 2, z0 - 12], [6, 4, 14], 'ecaille_clair')

    if selle_visible:
        m.bone('selle', c, [0, 41, -14])
        b = 'selle'
        m.cube(b, [-11, 40.6, -24], [22, 0.8, 22], 'tissu_selle')
        m.cube(b, [-8, 41.4, -22], [16, 2.5, 16], 'cuir_selle')
        m.cube(b, [-7, 43.9, -7], [14, 4.5, 2], 'cuir_selle')
        m.cube(b, [-7, 48.4, -7], [14, 1, 2.4], 'or_selle')
        m.cube(b, [-1.5, 43.9, -23], [3, 4, 2], 'or_selle')
        for s in (1, -1):
            m.mirror_group('selle')
            box(m, b, s, 20.5, 20, -16, 0.6, 20, 3, 'cuir_selle')
            box(m, b, s, 20.1, 18, -17, 1.6, 2, 5, 'or_selle')
            m.mirror_group(None)
    scale_bones(m, [b.name for b in m.bones], [0, 0, 0], ECHELLE)
    matieres.HAUTEUR[:] = [x * ECHELLE for x in matieres.HAUTEUR]
    return arrondir(m)


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
