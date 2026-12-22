"""Reprend l'atelier de vues d'outils/epique/voir.py, avec un gros plan possible (seulement certains os)."""
import importlib.util
import os
import formes_fab
import geo
from rendu import render

_s = importlib.util.spec_from_file_location('voir_epique_base', os.path.join(formes_fab.ICI, '..', 'epique', 'voir.py'))
V = importlib.util.module_from_spec(_s)
_s.loader.exec_module(V)
peint, planche, joueur, sexe, mesure = V.peint, V.planche, V.joueur, V.sexe, V.mesure


def vue(m, pose, caches, yaw, pitch, taille, tex, compagnon=None, seulement=None):
    if not seulement:
        return V.vue(m, pose, caches, yaw, pitch, taille, tex, compagnon)

    def dans(b):
        while b:
            if b.name.startswith(tuple(seulement)):
                return True
            b = m.by_name[b.parent] if b.parent else None
        return False
    if 'corps' in seulement:                                         # gros plan sur le tronc : sans les membres
        garde = {id(c) for b in m.bones if b.name.startswith(tuple(seulement)) for c in b.cubes}
    else:
        garde = {id(c) for b in m.bones if dans(b) for c in b.cubes}
    q = [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose) if id(c) in garde]
    g = tex[1].copy()
    g[..., :3] = (g[..., :3] * 0.4).astype(g.dtype)
    return render(q, [tex[0]], taille, yaw, pitch, glow_textures=[g], bg=V.FOND)[0]
