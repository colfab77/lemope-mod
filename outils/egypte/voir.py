"""Planches d'apercu du peuple d'Egypte : python3 outils/egypte/voir.py DOSSIER [noms|groupe]   (depuis la racine)"""
import os
import sys
import numpy as np
from PIL import ImageDraw, ImageFont
import formes_egypte  # noqa: F401
from voir_commun import peint, vue, joueur, planche, sexe, FOND, POLICE
import geo
from rendu import render
import hommes_serpents
import momies
import liche
import sphinx_scorpion

T = (640, 620)


def R(x, y=0, z=0, p=(0, 0, 0)):
    return (x, y, z) + tuple(p)


def pose_sphinx():
    v = {'machoire': R(-24), 'tete': R(6), 'dard': R(16), 'corps': R(4)}
    for k, a in enumerate((-16, -14, -6, 2, 6)):
        v['queue%d' % (k + 1)] = R(a)
    sexe(v, 'pince1', R(-2, -30, 6))
    sexe(v, 'pince2', R(6, -4))
    sexe(v, 'pince3', R(-4, 6))
    sexe(v, 'doigt', R(0, 24))
    v['epaule_l'], v['avpatte_l'] = R(46), R(-34)
    return v


FRAPPE = {'bras_r': R(66, 0, -14), 'avbras_r': R(38), 'arme': R(-26), 'buste': R(-4, -14), 'tete': R(4, 10)}
# nom : (fabrique, echelle, titre, place du joueur, pose, titre de la pose, os caches pour le gros plan, vues du gros plan)
QUOI = {
    'garde': (hommes_serpents.garde, 1.0, 'Garde naja', [-30, 0, 8], dict(FRAPPE, machoire=R(-34), langue=R(-8), bras_l=R(14, 22)), 'attaque',
              ('queue', 'corps', 'pagne', 'bouclier', 'arme', 'sonnette'), (28, -4)),
    'pretresse': (hommes_serpents.pretresse, 1.0, 'Prêtresse du soleil', [-32, 0, 10],
                  {'bras_l': R(52, 0, 10), 'avbras_l': R(20), 'machoire': R(-30), 'buste': R(4), 'tete': R(6), 'bras_r': R(12, 0, -12)}, 'incantation',
                  ('queue', 'pagne', 'sonnette', 'braise', 'arme', 'corps', 'bras'), (28, -4)),
    'soldat': (momies.soldat, 0.82, 'Soldat momie', [-24, 0, 12], dict(FRAPPE, machoire=R(-30), cuisse_l=R(26), tibia_l=R(-22), cuisse_r=R(-20)), 'attaque',
               ('cuisse', 'tibia', 'corps', 'pagne', 'bouclier', 'arme', 'avbras'), (28, -4)),
    'gardien': (momies.gardien, 1.0, 'Gardien du tombeau', [-38, 0, 10], dict(FRAPPE, cuisse_l=R(22), tibia_l=R(-20), cuisse_r=R(-14)), 'attaque',
                ('cuisse', 'tibia', 'corps', 'pagne', 'bouclier', 'arme', 'avbras'), (28, -4)),
    'liche': (liche.build, 1.0, 'Hiérophante des âmes', [-34, 0, 10],
              {'bras_l': R(40, 0, 14), 'avbras_l': R(14), 'bras_r': R(24, 0, -16), 'machoire': R(-26), 'tete': R(10), 'ailes_l': R(0, 14, 8), 'ailes_r': R(0, -14, -8),
               'vases': R(0, 40, 0, (0, 8, 0))}, 'invocation', ('corps', 'robe', 'vase', 'arme', 'avbras', 'sort', 'ailes'), (28, -4)),
    'sphinx': (sphinx_scorpion.build, 1.6, 'Sphinx-scorpion', [-44, 0, -20], pose_sphinx(), 'attaque', ('queue', 'patte', 'pince', 'dard', 'epaule', 'doigt', 'griffe', 'avpatte', 'corps'), (28, -4)),
}


def fiche(d, n):
    f, e, titre, ou, pose, tp, caches, gros = QUOI[n]
    m = f()
    t = peint(m)
    pts = np.array([v for q in geo.world_quads(m) for v in q[0]])
    h = pts[:, 1].max() * e / 16
    dos = (205, -46) if n == 'sphinx' else (212, -12)
    planche(os.path.join(d, n + '.png'), [
        ('%s (%.1f blocs)' % (titre, h), vue(m, None, [], 34, -8, T, t, joueur(ou, 1 / e))),
        (tp, vue(m, pose, [], 40, -10, T, t)), ('gros plan', buste(m, caches, gros, t)),
        ('face', vue(m, None, [], 0, -4, T, t)), ('profil', vue(m, None, [], 90, -3, T, t)), ('dos', vue(m, None, [], *dos, T, t))], 3)
    print(n, '%.1f blocs' % h, len(m.bones), 'os', sum(len(b.cubes) for b in m.bones), 'cubes', t[0].shape)


def buste(m, caches, v, t):
    """Gros plan : on cache des os (sans cacher leurs enfants, sauf ceux de la liste)."""
    vus = {id(c) for b in m.bones if not b.name.startswith(caches) for c in b.cubes}
    G = t[1].copy()
    G[..., :3] = (G[..., :3] * 0.4).astype(G.dtype)
    return render([(p, uv, 0) for p, uv, c in geo.world_quads(m) if id(c) in vus], [t[0]], T, *v, glow_textures=[G], bg=FOND)[0]


def groupe(d):
    """Tout le peuple a la meme echelle, avec un joueur."""
    place = {'sphinx': (0, 80), 'garde': (-94, -10), 'pretresse': (-158, 0), 'gardien': (98, -10), 'liche': (166, 0), 'soldat': (34, -60)}
    quads, tex, lum = [], [], []
    for n, (x, z) in place.items():
        f, e = QUOI[n][:2]
        m = f()
        i, g = peint(m)
        g = g.copy()
        g[..., :3] = (g[..., :3] * 0.4).astype(g.dtype)
        for p, uv, _ in geo.world_quads(m):
            quads.append(([(a[0] * e + x, a[1] * e, a[2] * e + z) for a in p], uv, len(tex)))
        tex.append(i)
        lum.append(g)
    m = joueur([-26, 0, -60])
    i, g = peint(m)
    quads += [(p, uv, len(tex)) for p, uv, _ in geo.world_quads(m)]
    im = render(quads, tex + [i], (1920, 960), 8, -10, glow_textures=lum + [g], bg=FOND)[0]
    ImageDraw.Draw(im).text((24, 18), "Le peuple d'Égypte, à la même échelle (le joueur est au centre)", fill=(226, 234, 246), font=ImageFont.truetype(POLICE, 26))
    im.save(os.path.join(d, 'groupe.png'))


if __name__ == '__main__':
    os.makedirs(sys.argv[1], exist_ok=True)
    for nom in sys.argv[2:] or list(QUOI) + ['groupe']:
        groupe(sys.argv[1]) if nom == 'groupe' else fiche(sys.argv[1], nom)
