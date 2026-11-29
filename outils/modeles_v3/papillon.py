"""Les papillons geants : 4 especes bien differentes (forme des ailes, corps, motifs, lueur) + la Reine des ailes (boss).

  bleu   : Morpho de givre    - grandes ailes rondes bleu electrique, givre qui scintille
  vert   : Luna des prairies  - ailes vert pale, ailes arriere a longues queues, ocelles dores
  violet : Paon arcanique     - ailes festonnees, grands yeux de paon qui brillent
  noir   : Sphinx de la nuit  - ailes etroites dechirees, bandes de braise, crane sur le dos, corps massif
  boss   : Reine des ailes    - monarque geant, runes d'or, couronne d'antennes

build(espece, selle=False) : la version « selle » ajoute selle, couverture, etriers et renes.
Unites : pixels Minecraft. Sol a y = 0, la tete vers -Z.
"""
import commun  # noqa: F401
import matieres  # noqa: F401
from geo import Model
from dragon import box, P

VARIANTES = ('bleu', 'vert', 'violet', 'noir', 'boss')

# envergure : (longueur aile avant, profondeur), (aile arriere), taille du corps, epaisseur abdomen
FORME = {
    'bleu': dict(av=(40, 26), ar=(31, 25), corps=1.0, abdo=1.0, z_ar=-1),
    'vert': dict(av=(34, 22), ar=(30, 42), corps=0.95, abdo=0.9, z_ar=-2),
    'violet': dict(av=(40, 28), ar=(34, 28), corps=1.0, abdo=1.0, z_ar=-1),
    'noir': dict(av=(44, 22), ar=(26, 20), corps=1.25, abdo=1.35, z_ar=0),
    'boss': dict(av=(58, 38), ar=(46, 42), corps=1.6, abdo=1.5, z_ar=-1),
}


def cote(s):
    return 'l' if s > 0 else 'r'


def build(espece='bleu', selle=False):
    F = FORME[espece]
    k = F['corps']
    m = Model('papillon_%s%s' % (espece, '_selle' if selle else ''))
    m.bone('root', None, [0, 0, 0])
    y0 = 16 * k
    m.bone('corps', 'root', [0, y0, 0])
    c = 'corps'
    four = 'fourrure_' + espece
    # thorax velu
    m.cube(c, [-4 * k, y0 - 3.5 * k, -5 * k], [8 * k, 7.5 * k, 10 * k], four)
    m.cube(c, [-3 * k, y0 + 3.6 * k, -4 * k], [6 * k, 1.2 * k, 8 * k], four)
    m.cube(c, [-4.5 * k, y0 - 1 * k, -6 * k], [9 * k, 4 * k, 2.5 * k], four)  # collerette de poils
    if espece == 'noir':
        # crane du sphinx sur le dos
        m.cube(c, [-2.2, y0 + 4.6 * k, -2], [4.4, 0.6, 4.4], 'bone')
        m.cube(c, [-1.5, y0 + 4.8 * k, -1.2], [1.2, 0.6, 1.2], 'socket')
        m.cube(c, [0.3, y0 + 4.8 * k, -1.2], [1.2, 0.6, 1.2], 'socket')
    if espece == 'boss':
        m.cube(c, [-4.6 * k, y0 + 1 * k, -4.6 * k], [9.2 * k, 3.4 * k, 9.2 * k], 'gold')
        m.cube(c, [-1, y0 + 4.5 * k, -1], [2, 1, 2], 'lueur_boss')

    # abdomen en 2 segments (il ondule)
    a = F['abdo']
    m.bone('abdomen', c, [0, y0 - 1 * k, 5 * k], [10, 0, 0])
    m.bone('abdomen2', 'abdomen', [0, y0 - 1.6 * k, 5 * k + 12 * a])
    for i in range(4):
        w = (6.5 - i * 0.6) * a
        z = 5 * k + i * 3 * a
        mat = 'bande_' + espece if i % 2 else 'chitine'
        m.cube('abdomen', [-w / 2, y0 - 1 * k - w / 2, z], [w, w, 3.2 * a], mat)
    for i in range(4):
        w = (4.2 - i * 0.8) * a
        z = 5 * k + 12 * a + i * 2.6 * a
        mat = 'bande_' + espece if i % 2 == 0 else 'chitine'
        m.cube('abdomen2', [-w / 2, y0 - 1.6 * k - w / 2, z], [w, w, 2.8 * a], mat)
    if espece == 'noir':
        m.horn('abdomen2', [0, y0 - 1.6 * k, 5 * k + 22 * a], [0, -0.1, 1], 4, 1.4, 'claw', parts=2)

    # tete, yeux composes, trompe, antennes
    m.bone('tete', c, [0, y0, -5 * k])
    h = 'tete'
    m.cube(h, [-2.6 * k, y0 - 2.4 * k, -9.5 * k], [5.2 * k, 5 * k, 4.6 * k], four)
    oeil = 'oeil_' + espece
    for s in (1, -1):
        m.mirror_group('yeux')
        box(m, h, s, 2.2 * k, y0 - 1.4 * k, -9.2 * k, 2 * k, 3.4 * k, 3.4 * k, 'oeil_insecte')
        box(m, h, s, 2.7 * k, y0 - 0.6 * k, -9.6 * k, 1.2 * k, 1.6 * k, 0.6, oeil)
        m.mirror_group(None)
    # trompe enroulee
    m.polyline(h, [[0, y0 - 2.4 * k, -9 * k], [0, y0 - 4.5 * k, -10 * k], [0, y0 - 5.5 * k, -8.5 * k], [0, y0 - 4.6 * k, -7.4 * k]],
               0.7, 0.7, 'antenne')
    for s in (1, -1):
        an = 'antenne_' + cote(s)
        m.bone(an, h, P(s, 1, y0 + 2.4 * k, -8.5 * k), [-30, 0, s * -20])
        m.mirror_group('antennes')
        L = 13 * k if espece != 'noir' else 9 * k
        pts = [P(s, 1, y0 + 2.4 * k, -8.5 * k), P(s, 1.6, y0 + 2.4 * k + L * 0.5, -8.5 * k - L * 0.15),
               P(s, 2.6, y0 + 2.4 * k + L * 0.9, -8.5 * k - L * 0.1)]
        m.polyline(an, pts, 0.6, 0.6, 'antenne')
        tip = pts[-1]
        if espece in ('violet', 'noir', 'vert'):
            # antennes plumeuses
            for j in range(4):
                t = 0.35 + j * 0.18
                q = [pts[1][i] + (tip[i] - pts[1][i]) * (t - 0.35) / 0.65 for i in range(3)]
                m.segment(an, q, [s * 1, 0.2, -0.3], 2.2 - j * 0.3, 0.4, 0.4, 'antenne')
        box(m, an, s, abs(tip[0]) - 0.8, tip[1] - 0.3, tip[2] - 0.8, 1.6, 1.6, 1.6, 'lueur_' + espece if espece != 'noir' else 'antenne')
        if espece == 'boss':
            m.horn(an, P(s, 1.5, y0 + 2.4 * k, -8 * k), [s * 0.3, 1, 0.2], 6, 1.4, 'gold', parts=2)
        m.mirror_group(None)
    if espece == 'boss':
        for x in (-2.5, 0, 2.5):
            m.horn(h, [x, y0 + 2.6 * k, -7.5 * k], [x * 0.1, 1, 0.1], 5 if x == 0 else 3.5, 1.4, 'gold', parts=2)
        m.cube(h, [-0.7, y0 + 2.8 * k, -8.2 * k], [1.4, 1.4, 0.6], 'lueur_boss')

    # ailes : plans peints d'un seul morceau
    for s in (1, -1):
        for partie, (L, D), z0, dy in (('avant', F['av'], -8 * k, 0.15), ('arriere', F['ar'], F['z_ar'] * k, 0)):
            b = 'aile_%s_%s' % ('av' if partie == 'avant' else 'ar', cote(s))
            m.bone(b, c, P(s, 3.5 * k, y0 + 2.5 * k, z0 + 3), [0, 0, s * 14])
            cu = box(m, b, s, 3.5 * k, y0 + 2.5 * k + dy, z0, L, 0, D, 'membrane', faces=['up'])
            cu.aile = (espece, partie, s)

    # pattes (3 paires)
    for i, z in enumerate((-3.5 * k, 0, 3.5 * k)):
        for s in (1, -1):
            b = 'patte%d_%s' % (i + 1, cote(s))
            m.bone(b, c, P(s, 3 * k, y0 - 3 * k, z), [0, 0, s * -10])
            m.mirror_group('patte%d' % i)
            dz = (-0.5, 0, 0.6)[i]
            pts = [P(s, 3 * k, y0 - 3 * k, z), P(s, 7 * k, y0 - 6 * k, z + dz * 3), P(s, 8 * k, y0 - 13 * k, z + dz * 6)]
            m.polyline(b, pts, 1 * k, 1 * k, 'chitine')
            m.mirror_group(None)

    if selle:
        # selle de cuir, couverture aux couleurs de l'espece, etriers et renes
        m.bone('selle', c, [0, y0 + 4 * k, 0])
        sy = y0 + 4.2 * k
        m.cube('selle', [-4.5 * k, sy, -4.5 * k], [9 * k, 0.8, 9 * k], 'tissu_selle')
        m.cube('selle', [-3.5 * k, sy + 0.8, -3.5 * k], [7 * k, 1.6, 7.5 * k], 'cuir_selle')
        m.cube('selle', [-3 * k, sy + 2.2, 2.5 * k], [6 * k, 2.4, 1.5], 'cuir_selle')
        m.cube('selle', [-1.2, sy + 2.2, -4 * k], [2.4, 2.6, 1.6], 'gold')
        for s in (1, -1):
            m.mirror_group('etrier')
            m.segment('selle', P(s, 4.3 * k, sy + 0.4, 0), [s * 0.2, -1, 0], 8 * k, 0.5, 0.5, 'chain')
            box(m, 'selle', s, 4.3 * k + 1, sy - 8 * k - 1, -1, 1.2, 1.2, 2.4, 'gold')
            m.segment('selle', P(s, 2.6 * k, sy + 1, -3.5 * k), [s * -0.05, -0.25, -1], 6 * k, 0.4, 0.4, 'cuir_selle')
            m.mirror_group(None)
    return m


if __name__ == '__main__':
    for e in VARIANTES:
        mod = build(e, True)
        print(e, len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
