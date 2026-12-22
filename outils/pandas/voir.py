"""Planches d'apercu du peuple panda : python3 outils/pandas/voir.py DOSSIER [RANG...|tigre|cavalier|peuple|anim:RANG/geste|anim:tigre/geste]   (depuis la racine)"""
import os
import sys
import numpy as np
from multiprocessing import Pool
import chemins  # noqa: F401
import matieres_pandas as MP

import geo
import panda
import tigre
import anim_pandas
from rendu import render, view_matrix
import importlib.util
_s = importlib.util.spec_from_file_location('voir_epique', os.path.join(chemins.ICI, '..', 'epique', 'voir.py'))
VE = importlib.util.module_from_spec(_s)
_s.loader.exec_module(VE)
peint, planche, joueur, FOND = VE.peint, VE.planche, VE.joueur, VE.FOND


def doux(g):
    g = g.copy()
    g[..., :3] = (g[..., :3] * 0.4).astype(g.dtype)
    return g


def scene(elements, yaw, pitch, taille, fit=None, ss=2):
    """elements : [(modele, texture, pose, echelle, position, os caches)]"""
    q, T, G = [], [], []
    for i, (m, tex, pose, e, pos, caches) in enumerate(elements):
        def visible(b):
            while b:
                if caches and b.name.startswith(tuple(caches)):
                    return False
                b = m.by_name[b.parent] if b.parent else None
            return True
        garde = {id(c) for b in m.bones if visible(b) for c in b.cubes}
        for v, uv, c in geo.world_quads(m, pose):
            if id(c) in garde:
                q.append(([[x * e + p for x, p in zip(pt, pos)] for pt in v], uv, i))
        T.append(tex[0])
        G.append(doux(tex[1]))
    return render(q, T, taille, yaw, pitch, glow_textures=G, bg=FOND, fit=fit, ss=ss)[0]


def cree(rang):
    m = panda.build(rang)
    return m, peint(m)


def J(x, z=0):
    j = joueur([0, 0, 0])
    return (j, peint(j), None, 1.0, [x, 0, z], ())


def rang(a):
    d, r = a
    m, t = cree(r)
    e, nom, p = panda.RANGS[r][2], panda.RANGS[r][3], panda.pose(r)
    E = [(m, t, p, e, [0, 0, 0], ())]
    T = (620, 780)
    planche('%s/panda_%s.png' % (d, r), [(nom, scene(E + [J(34)], 30, -8, T)), ('face', scene(E, 0, -4, T)), ('profil', scene(E, 90, -4, T)), ('dos', scene(E, 212, -10, T))], 4)
    print(r, sum(len(b.cubes) for b in m.bones), t[0].shape)


EC = 1.35                                                             # echelle du tigre en jeu


def tigre_peint(feu):
    MP.robe('braise' if feu else 'neige')
    m = tigre.build(feu)
    return m, peint(m)


def pose_tigre(vol=False):
    R = {'epaule_l': (18, 0, 0), 'avpatte_l': (-14, 0, 0), 'epaule_r': (-14, 0, 0), 'cuisse_l': (-12, 0, 0), 'cuisse_r': (12, 0, 0), 'tete': (4, 0, 0),
         'main_l': (-4, 0, 0), 'main_r': (14, 0, 0), 'pied_l': (12, 0, 0), 'pied_r': (-12, 0, 0),
         'aile_l': (48, 0, 42), 'aile_r': (48, 0, -42), 'aile2_l': (0, 0, -4), 'aile2_r': (0, 0, 4), 'aile3_l': (0, 0, -8), 'aile3_r': (0, 0, 8)}
    return {k: tuple(v) + (0, 0, 0) for k, v in R.items()}


def pl_tigre(d):
    m, t = tigre_peint(False)
    nu = ('harnais',)
    T = (760, 640)
    rug = {'machoire': (-26, 0, 0, 0, 0, 0), 'tete': (10, 0, 0, 0, 0, 0), 'cou': (-6, 0, 0, 0, 0, 0)}
    un = lambda y, p, c, ps=None, plus=(): scene([(m, t, ps, EC, [0, 0, 0], c)] + list(plus), y, p, T)
    planche(d + '/tigre_blanc.png', [('Grand tigre blanc (sauvage)', un(38, -10, nu, plus=[J(36, 4)])), ('profil', un(90, -4, nu)), ('face', un(0, -5, nu)),
                                     ('harnaché', un(38, -10, ())), ('harnaché, profil', un(90, -4, ())), ('rugissement', un(52, -6, nu, rug))], 3)
    print('tigre', sum(len(b.cubes) for b in m.bones), t[0].shape)


def pl_feu(d):
    m, t = tigre_peint(True)
    T = (960, 700)
    un = lambda y, p, c, ps, plus=(): scene([(m, t, ps, EC, [0, 0, 0], c)] + list(plus), y, p, T)
    planche(d + '/tigre_ailes_de_feu.png', [('Tigre blanc aux ailes de feu', un(36, -16, ('harnais',), pose_tigre(), [J(40, -14)])), ('face', un(0, -8, ('harnais',), pose_tigre())),
        ('dos', un(208, -24, ('harnais',), pose_tigre())), ('harnaché', un(-36, -12, (), pose_tigre()))], 2)
    print('feu', sum(len(b.cubes) for b in m.bones), t[0].shape)


def pose_cavalier():
    R = panda.pose('general')
    for s, c in ((1, 'l'), (-1, 'r')):
        R['cuisse_' + c] = (62, 0, s * 50, 0, 0, 0)
        R['tibia_' + c] = (-62, 0, 0, 0, 0, 0)
    return R


def cavalier(d):
    m, t = tigre_peint(False)
    g, tg = cree('general')
    e = panda.RANGS['general'][2]
    E = [(m, t, pose_tigre(), EC, [0, 0, 0], ()), (g, tg, pose_cavalier(), e, [0, 34.8 * EC - 9.6 * e, 3.4 * EC], ())]
    T = (960, 960)
    planche(d + '/general_sur_tigre.png', [('Le Général sur son tigre', scene(E + [J(42, -10)], 36, -10, T)), ('profil', scene(E, 90, -4, T))], 2)


def peuple(d):
    E, x = [], 0
    for r in panda.RANGS:
        m, t = cree(r)
        E.append((m, t, panda.pose(r), panda.RANGS[r][2], [x, 0, 0], ()))
        x += 44
    planche(d + '/peuple_panda.png', [('Le peuple panda, à la même échelle (à droite : un joueur)', scene(E + [J(x - 6)], 14, -7, (2000, 720)))], 1)


def film(d, spec, n=6):
    """anim:RANG/nom ou anim:tigre/nom : n images, trois quarts et profil."""
    import anims
    qui, nom = spec.split('/')
    if qui == 'tigre':
        (m, t), e, A = tigre_peint(False), EC, anim_pandas.tigre(EC)
    elif qui == 'feu':
        (m, t), e, A = tigre_peint(True), EC, anim_pandas.tigre_feu(EC)
    else:
        (m, t), e, A = cree(qui), panda.RANGS[qui][2], anim_pandas.pandas(qui)
    L, cases = A[nom]['animation_length'], []
    P = [anims.pose(A[nom], L * i / (n - 1)) for i in range(n)]
    P = [{k: v[:3] + tuple(x / e for x in v[3:]) for k, v in p.items()} for p in P]         # les positions du fichier sont a l'echelle du jeu
    cach = ('harnais',) if qui == 'tigre' else ('harnais_',) if qui == 'feu' else ()
    jo = joueur([0, 0, 0])
    cav = [(jo, peint(jo), {'corps': (0,) * 6}, 1.0, [0, 34.8 * EC - 12, 3.4 * EC], ())] if qui == 'feu' else []   # un joueur pose sur la selle
    pts = np.array([[x * e for x in v] for p in P for q in geo.world_quads(m, p) for v in q[0]])
    for yaw, pitch in ((35, -8), (90, -3)):
        c = pts @ view_matrix(yaw, pitch).T
        cases += [('%s %.2f' % (nom, L * i / (n - 1)), scene([(m, t, p, e, [0, 0, 0], cach)] + cav, yaw, pitch, (330, 400), (c.min(0), c.max(0)), 1)) for i, p in enumerate(P)]
    planche('%s/anim_%s_%s.png' % (d, qui, nom), cases, n)


def tache(a):
    d, q = a
    if q.startswith('anim:'):
        return film(d, q[5:])
    {'tigre': pl_tigre, 'feu': pl_feu, 'cavalier': cavalier, 'peuple': peuple}[q](d) if q not in panda.RANGS else rang(a)


if __name__ == '__main__':
    d, quoi = sys.argv[1], sys.argv[2:]
    os.makedirs(d, exist_ok=True)
    L = [(d, r) for r in ('peuple', 'tigre', 'cavalier', 'feu') + tuple(panda.RANGS) if r in quoi or not quoi] + [(d, q) for q in quoi if q.startswith('anim:')]
    with Pool(4) as p:
        p.map(tache, L, 1)
