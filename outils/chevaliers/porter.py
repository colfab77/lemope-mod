"""Les armures des chevaliers, retaillees pour le corps du joueur.

On part des memes cubes que les chevaliers (chevalier.py, avant mise a l'echelle), on les range par morceau
d'armure (casque, plastron, bras, jambieres, bottes) et on les elargit autour de l'axe de chaque membre :
les chevaliers ont des membres plus fins que le joueur.
"""
import math
import numpy as np
import chemins_chevaliers  # noqa: F401
from geo import Model, rot_matrix
import chevalier
import necromancien

NOMS = {'fauchard': 'faucheur', 'marteau': 'briseur', 'epee': 'porte_serment', 'boss': 'maudit'}
PIVOTS = {'armorHead': (0, 24, 0), 'armorBody': (0, 24, 0), 'armorBelt': (0, 24, 0), 'cape': (0, 23.8, 2.8), 'tabardAv': (0, 15, -2.4),
          'tabardAr': (0, 15, 2.2), 'armorRightArm': (-5, 22, 0), 'armorLeftArm': (5, 22, 0), 'armorRightLeg': (-2, 12, 0),
          'armorLeftLeg': (2, 12, 0), 'armorRightBoot': (-2, 12, 0), 'armorLeftBoot': (2, 12, 0)}
PARENTS = {'cape': 'armorBody', 'tabardAv': 'armorBelt', 'tabardAr': 'armorBelt'}


def _os(nom):
    c = 'Left' if nom.endswith('_l') else 'Right'
    for debut, piece in (('tete', 'armorHead'), ('cou', None), ('torse', 'armorBody'), ('cape', 'cape'), ('bassin', 'armorBelt'),
                         ('tabard_av', 'tabardAv'), ('tabard_ar', 'tabardAr'), ('cuisse', 'armor%sLeg'), ('tibia', 'armor%sBoot'),
                         ('pied', 'armor%sBoot'), ('bras', 'armor%sArm'), ('avbras', 'armor%sArm'), ('main', 'armor%sArm')):
        if nom == debut or nom.startswith(debut + '_l') or nom.startswith(debut + '_r'):
            return piece % c if piece and '%' in piece else piece
    return None


def _transfo(qui, d, os_, piece):
    """(echelle xyz, point de depart, point d'arrivee) : p' = arrivee + (p - depart) * echelle"""
    s = 1 if piece.endswith(('LeftArm', 'LeftLeg', 'LeftBoot')) else -1
    g, ax = d['g'], d['ax']
    if piece == 'armorHead':
        return (1.56, 1.2, 1.5), (0, 25.4, -0.6), (0, 23.8, -0.5)
    if piece in ('armorBody', 'cape'):
        e = 4.5 / d['lt']
        return (e, 1.0, 1.18), (0, 24.0, 0), (0, 24.2, 0)
    if piece in ('armorBelt', 'tabardAv', 'tabardAr'):
        e = 4.45 / d['lb']
        return (e, 1.0, 1.18), (0, 15, 0), (0, 12.6, -1.5 if piece == 'tabardAv' else 0)
    if piece.endswith('Arm'):
        e = 4.7 / (2.5 * g)
        return (e, 1.06, e if e < 1.75 else 1.75), (s * (ax + 0.4), 23.4, 0), (s * 6, 23.9, 0)
    e = 4.45 / (2.9 * g)
    if piece.endswith('Leg'):
        return (e, 0.86, e), (s * 2.0 * g, 14.6, 0), (s * 2, 11.8, 0)
    return (e, 0.88, 1.12), (s * 2.0 * g, 0, 0), (s * 2, -0.1, 0)


def build(qui, avec_corps=False):
    src = Model('chevalier')
    d = chevalier.corps(src, qui)
    chevalier.KITS[qui](src, d)
    m = Model('armure_' + NOMS[qui])
    if avec_corps:
        necromancien.mannequin(m)
    for n, p in PIVOTS.items():
        m.bone(n, PARENTS.get(n), list(p), [4, 0, 0] if n == 'tabardAv' else [-5, 0, 0] if n == 'tabardAr' else [-7, 0, 0] if n == 'cape' else [0, 0, 0])
    # sous l'armure : une cotte de mailles qui couvre tout le corps
    m.cube('armorBody', [-4.25, 12.4, -2.25], [8.5, 11.8, 4.5], 'k_maille')
    m.cube('armorHead', [-4.55, 23.9, -4.55], [9.1, 8.7, 9.1], 'k_acier')
    m.cube('armorHead', [-4.1, 24.3, -4.75], [8.2, 7.9, 0.3], 'k_vide')
    m.cube('armorBelt', [-4.3, 9.4, -2.3], [8.6, 3.6, 4.6], 'k_maille')
    for s, c in ((1, 'Left'), (-1, 'Right')):
        chevalier.bx(m, 'armor%sArm' % c, s, 3.8, 12.0, -2.2, 4.4, 12.1, 4.4, 'k_maille')
        chevalier.bx(m, 'armor%sLeg' % c, s, -0.18, 5.4, -2.2, 4.36, 6.8, 4.4, 'k_maille')
        chevalier.bx(m, 'armor%sBoot' % c, s, -0.2, 0.0, -2.3, 4.4, 5.8, 4.6, 'k_sombre')
    for b in src.bones:
        piece = _os(b.name)
        if not piece:
            continue
        e, dep, arr = _transfo(qui, d, b.name, piece)
        E = np.array(e, float)
        f = lambda p: list(np.array(arr) + (np.array(p, float) - np.array(dep)) * E)
        for c in b.cubes:
            if piece == 'armorHead' and c.rotation and 15 <= abs(c.rotation[1]) <= 50 and c.origin[2] < -3:
                # le visage du joueur est plus large : les pans du heaume s'ouvrent davantage
                c.rotation = [c.rotation[0], c.rotation[1] * 0.45, c.rotation[2]]
                c.pivot = [c.pivot[0], c.pivot[1], c.pivot[2]]
            R = np.array(rot_matrix(*c.rotation), float) if c.rotation else np.eye(3)
            centre = np.array(c.origin, float) + np.array(c.size, float) / 2
            if c.rotation:
                pv = np.array(c.pivot, float)
                centre = pv + R @ (centre - pv)
            t = [c.size[i] * float(np.linalg.norm(R[:, i] * E)) for i in range(3)]
            q = np.array(f(centre))
            k = m.cube(piece, list(q - np.array(t) / 2), t, c.mat, **(dict(pivot=list(q), rotation=list(c.rotation)) if c.rotation else {}))
            for att in ('fil', 'rune', 'faces'):
                if hasattr(c, att):
                    setattr(k, att, getattr(c, att))
    return m


if __name__ == '__main__':
    import sys
    from PIL import Image
    import voir
    from rendu import render
    o = Image.new('RGB', (4 * 460, 4 * 760), voir.FOND)
    for j, q in enumerate(chevalier.QUI):
        m = build(q, True)
        img, gl = voir.peint(m, 2)
        for i, y in enumerate((0, 35, 90, 205)):
            Q = voir.quads(m)
            o.paste(render(Q, [img], (460, 760), y, -4, glow_textures=[gl], bg=voir.FOND, ss=1)[0], (460 * i, 760 * j))
        print(q, sum(len(b.cubes) for b in m.bones), img.shape)
    o.save(sys.argv[1])
