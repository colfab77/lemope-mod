"""La Wyverne d'orage : plus petite et bien plus vive que le Dragon de Feu, elle se tient debout sur ses deux pattes
comme un rapace, ailes repliees haut sur le dos (ses ailes sont ses bras).

Tete longue et etroite coiffee d'une crete de lames de corne, cou fin, poitrail de rapace, longue queue
terminee par un dard barbele en fer de fleche (la wyverne des blasons). Ardoise et fer noirci, membranes
gris d'orage veinees d'eclairs bleu-blanc.
"""
import commun  # noqa: F401
import matieres
from geo import Model
from dragon import box, P, scale_bones
from formes import arrondir, troncon, cote, plume
import feu

NOM = 'dragon_wyverne'
ECHELLE = 0.62


def build(selle_visible=True, palette='orage', nom=None, echelle=None):
    nom = nom or NOM
    ECHELLE = echelle or globals()['ECHELLE']
    matieres.palette(palette)
    matieres.BRAISE[0] = 0.07
    matieres.PLAQUES_LUMINEUSES[0] = False
    matieres.LUEUR_PLUMES[0] = 0.0
    m = Model(nom)
    m.bone('root', None, [0, 0, 0])
    c = feu.corps(m)
    feu.ailes(m, c)
    feu.pattes(m, c)

    # ------------------------------------------------------------------ cou fin
    prev, pz = c, -40
    cous = [('cou1', 40, 19, 17), ('cou2', 10, 16, 14.5), ('cou3', -6, 14, 12.5)]
    for k, (n, rx, w, hh) in enumerate(cous):
        m.bone(n, prev, [0, 88, pz], [rx, 0, 0])
        L = 22
        troncon(m, n, 88, pz + 1, pz - L - 1, w, hh, 0.86, 'ecaille_clair')
        m.cube(n, [-w / 2 + 2.5, 88 - hh / 2 - 1, pz - L + 1], [w - 5, 2.5, L - 1], 'ventre')
        for j in range(2):
            plume(m, n, [0, 88 + hh / 2 - 0.5, pz - 6 - j * 10], 0, 34, 12 - k * 2, 6, roll=90, mat='lame')
        prev, pz = n, pz - L

    # ------------------------------------------------------------------ tete longue, crete de lames
    m.bone('tete', 'cou3', [0, 88, pz], [-40, 0, 0])
    h = 'tete'
    z0 = pz
    m.cube(h, [-8, 81, z0 - 18], [16, 15, 20], 'ecaille_clair')
    m.cube(h, [-6, 82, z0 - 36], [12, 10, 20], 'ecaille_clair')
    m.cube(h, [-4.5, 82, z0 - 50], [9, 8, 16], 'ecaille_clair')
    m.cube(h, [-4, 89.5, z0 - 48], [8, 2, 30], 'ecaille')
    m.cube(h, [-4.5, 81.5, z0 - 50], [9, 1, 34], 'bouche')
    m.cube(h, [-3.5, 82, z0 - 24], [7, 2, 6], 'magma')
    for s in (1, -1):
        m.mirror_group('tete')
        box(m, h, s, 5, 92, z0 - 30, 4.5, 4, 14, 'ecaille', pivot=P(s, 7, 94, z0 - 24), rotation=[-8, s * 12, s * -10])
        box(m, h, s, 7.6, 89, z0 - 28, 0.8, 3, 7, 'ecaille_sombre')
        box(m, h, s, 7.9, 89.8, z0 - 27.4, 0.6, 1.4, 5.6, 'oeil')
        # cornes-lames balayees vers l'arriere, puis crete de lames
        m.horn(h, P(s, 5, 95, z0 - 6), [s * 0.22, 0.25, 1], 48, 6, 'corne', bend=(0, 0.06, -0.02), parts=8)
        m.horn(h, P(s, 7.5, 88, z0 - 6), [s * 0.6, -0.1, 1], 26, 4, 'corne', bend=(0, 0.04, 0.02), parts=5)
        plume(m, h, P(s, 6, 92, z0 - 10), s * 30, 10, 26, 9, roll=s * -40, mat='lame')
        plume(m, h, P(s, 7, 86, z0 - 12), s * 40, -6, 20, 8, roll=s * -50, mat='lame')
        for j in range(8):
            box(m, h, s, 3.4, 81.5 - (3 if j in (1, 2) else 2), z0 - 49 + j * 3.6, 1, 3 if j in (1, 2) else 2, 1, 'dent')
        m.mirror_group(None)
    for k, (p, L) in enumerate(((40, 34), (30, 28), (20, 22))):
        plume(m, h, [0, 96 - k, z0 - 12 + k * 4], 0, p, L, 10 - k, roll=90, mat='lame')
    m.horn(h, [0, 90, z0 - 46], [0, 1, 0.3], 7, 3, 'corne', parts=2)
    m.bone('machoire', h, [0, 83, z0 - 12], [0, 0, 0])
    j = 'machoire'
    m.cube(j, [-5.5, 75, z0 - 50], [11, 7, 38], 'ecaille_clair')
    m.cube(j, [-4.5, 74.5, z0 - 48], [9, 1.4, 34], 'ventre')
    m.cube(j, [-4.5, 81.6, z0 - 49], [9, 0.5, 36], 'bouche')
    for s in (1, -1):
        m.mirror_group('machoire')
        for k in range(8):
            box(m, j, s, 3.2, 82, z0 - 49 + k * 3.6, 1, 2, 1, 'dent')
        m.horn(j, P(s, 4, 76, z0 - 22), [s * 0.4, -0.7, 0.8], 10, 2.6, 'corne', parts=3)
        m.mirror_group(None)
    scale_bones(m, ('tete', 'machoire'), [0, 88, z0], 1.2)

    # ------------------------------------------------------------------ queue longue au dard barbele
    prev, z0, y0 = c, 32, 86
    queues = [(30, 16, 14, 12), (29, 13, 11.5, 6), (28, 10.5, 9, -4), (27, 8, 7, -8), (26, 6, 5, -8)]
    for i, (L, w, hh, rx) in enumerate(queues):
        n = 'queue%d' % (i + 1)
        m.bone(n, prev, [0, y0, z0], [rx, 0, 0])
        troncon(m, n, y0, z0 - 1, z0 + L + 1, w, hh, 0.84, 'ecaille_clair')
        m.cube(n, [-w / 2 + 2, y0 - hh / 2 - 0.8, z0], [w - 4, 2, L * 0.9], 'ventre')
        for k in range(0, L - 4, 9):
            m.horn(n, [0, y0 + hh / 2 - 0.5, z0 + k + 3], [0, 1, 0.8], max(3, 8 - i * 1.2), max(1.8, 3.6 - i * 0.4), 'corne', parts=2)
        prev, z0 = n, z0 + L
    q = prev
    # dard en fer de fleche, barbillons recourbes
    m.cube(q, [-3, y0 - 1.5, z0 - 2], [6, 3, 6], 'ecaille')
    m.horn(q, [0, y0, z0 + 2], [0, 0, 1], 22, 7, 'corne', parts=6)
    for s in (1, -1):
        m.mirror_group('dard')
        m.horn(q, P(s, 2.5, y0, z0 + 6), [s * 1, 0, -0.55], 12, 4, 'corne', bend=(0, 0, 0.12), parts=4)
        m.horn(q, P(s, 1.5, y0, z0 + 14), [s * 1, 0, -0.6], 8, 3, 'corne', bend=(0, 0, 0.12), parts=3)
        m.mirror_group(None)
    m.cube(q, [-0.8, y0 + 3, z0 + 3], [1.6, 1, 14], 'magma')

    if selle_visible:
        feu.selle(m, c)
    # plus petite que le Dragon de Feu
    scale_bones(m, [b.name for b in m.bones], [0, 0, 0], ECHELLE)
    matieres.VEINES[:] = [(a * ECHELLE, b * ECHELLE, c_ * ECHELLE, d * ECHELLE, e * ECHELLE) for a, b, c_, d, e in matieres.VEINES]
    matieres.HAUTEUR[:] = [0.0, 110.0 * ECHELLE]
    return arrondir(m)


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
