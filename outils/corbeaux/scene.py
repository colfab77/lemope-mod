"""Mise en scene des apercus : plusieurs modeles poses, a l'echelle, dans la meme image."""
import math
import matieres_corbeaux  # noqa: F401
import voir as VE
import geo
from geo import rot_matrix, matvec
from rendu import render

FOND = VE.FOND
planche, joueur, peint = VE.planche, VE.joueur, VE.peint


def miroir(p, nom, vec):
    p[nom + '_l'] = tuple(vec)
    p[nom + '_r'] = (vec[0], -vec[1], -vec[2], -vec[3], vec[4], vec[5])


def acteur(m, tex, pose=None, caches=(), e=1.0, pos=(0, 0, 0), rot=(0, 0, 0)):
    return dict(m=m, tex=tex, pose=pose, caches=tuple(caches), e=e, pos=pos, rot=rot)


def quads(a):
    m = a['m']

    def visible(b):
        while b:
            if a['caches'] and b.name.startswith(a['caches']):
                return False
            b = m.by_name[b.parent] if b.parent else None
        return True
    garde = {id(c) for b in m.bones if visible(b) for c in b.cubes}
    R = rot_matrix(*a['rot'])
    for v, uv, c in geo.world_quads(m, a['pose']):
        if id(c) in garde:
            yield [[x * a['e'] + d for x, d in zip(matvec(R, p), a['pos'])] for p in v], uv


def scene(acteurs, yaw, pitch, taille, fit=None):
    q, T, G, vus = [], [], [], {}
    for a in acteurs:
        k = id(a['tex'][0])
        if k not in vus:
            vus[k] = len(T)
            g = a['tex'][1].copy()
            g[..., :3] = (g[..., :3] * 0.4).astype(g.dtype)
            T.append(a['tex'][0])
            G.append(g)
        q += [(v, uv, vus[k]) for v, uv in quads(a)]
    return render(q, T, taille, yaw, pitch, glow_textures=G, bg=FOND, fit=fit)[0]


def point(m, pose, os_, p, e=1.0, pos=(0, 0, 0), rot=(0, 0, 0)):
    """Position dans la scene d'un point lie a un os (pour asseoir un cavalier)."""
    w = geo.bone_transforms(m, pose)[os_](p)
    return [x * e + d for x, d in zip(matvec(rot_matrix(*rot), w), pos)]
