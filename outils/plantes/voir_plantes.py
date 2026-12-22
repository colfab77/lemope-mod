"""Planches d'apercu : python3 outils/plantes/voir_plantes.py DOSSIER [noms...]   (depuis la racine)"""
import os
import sys
from multiprocessing import Pool
import matieres_plantes  # noqa: F401
import voir
import cactus
import carnivores

T = (640, 600)
G = 'machoire_h', 'machoire_b'


def gueules(o, f):
    v = {}
    for k in range(3):
        v['machoire_h%d' % k] = (o, 0, 0, 0, 0, 0)
        v['machoire_b%d' % k] = (-f, 0, 0, 0, 0, 0)
    return v


# nom : (constructeur, titre, echelle, joueur (x, z en pixels du jeu), pose d'action, titre de l'action, angle, plongee)
LISTE = {
    'colosse': (cactus.colosse, 'Colosse saguaro', 1.7, (46, -30), {'bras_l': (-52, 0, 0, 0, 0, 0), 'avant_bras_l': (-34, 0, 0, 0, 0, 0), 'bras_r': (0, 0, 14, 0, 0, 0), 'corps': (-8, -14, 0, 0, 0, 0)}, 'il abat son bras', 68, -8),
    'guerrier': (cactus.guerrier, 'Piquant guerrier', 1.0, (30, 4), {'bras_r': (-14, 0, 0, 0, 3, -5), 'lance': (-62, 0, 0, 0, 0, 0), 'bras_l': (0, -38, 0, 0, 0, 0), 'corps': (-8, 0, 0, 0, 0, 0), 'jambe_l': (24, 0, 0, 0, 0, 0), 'jambe_r': (-24, 0, 0, 0, 0, 0)}, 'il charge', 312, -8),
    'chamane': (cactus.chamane, 'Piquant chamane', 1.0, (32, 6), {'bras_r': (28, 0, -6, 0, 0, 0), 'bras_l': (60, 0, 16, 0, 0, 0), 'tete': (14, 0, 0, 0, 0, 0)}, 'il invoque', 36, -4),
    'dionee': (carnivores.dionee, 'Dionée à trois gueules', 1.35, (46, -18), gueules(26, 24), 'gueules ouvertes', 40, 2),
    'nepenthes': (carnivores.nepenthes, 'Népenthès-gouffre', 1.5, (40, -26), {'couvercle': (48, 0, 0, 0, 0, 0)}, 'dans le gouffre', 24, -48),
    'rossolis': (carnivores.rossolis, 'Rossolis perle-de-rosée', 1.4, (44, -26), carnivores.enroule(), 'elle se referme', 38, -14),
    'rafflesia': (carnivores.rafflesia, 'Rafflésia-leurre', 1.35, (44, -44), {'petale%d' % k: (68, 0, 0, 0, 0, 0) for k in range(5)}, 'le piège se ferme', 38, -14),
}


def vignette(a):
    nom, i = a
    f, titre, e, (x, z), pose, action, yaw, pitch = LISTE[nom]
    m = f()
    t = voir.peint(m)
    if i == 0:
        voir.mesure(m, None, ('rien',), e)
        print(nom, sum(len(b.cubes) for b in m.bones), 'cubes', t[0].shape)
    return [lambda: (titre, voir.vue(m, None, [], 36, -26 if nom == 'rafflesia' else -12, T, t, voir.joueur([x / e, 0, z / e], 1 / e))),
            lambda: ('profil', voir.vue(m, None, [], 90, -4, T, t)), lambda: ('face', voir.vue(m, None, [], 0, -5, T, t)),
            lambda: (action, voir.vue(m, pose, [], yaw, pitch, T, t))][i]()


def groupe(f):
    """Toutes les plantes a la meme echelle, avec un joueur."""
    q, T_, G_ = [], [], []
    place = (('colosse', 0), ('guerrier', 74), ('chamane', 118), ('dionee', 188), ('nepenthes', 288), ('rossolis', 380), ('rafflesia', 474), (None, 48))
    for i, (nom, x) in enumerate(place):
        m, e = (LISTE[nom][0](), LISTE[nom][2]) if nom else (voir.joueur([0, 0, 0]), 1)
        a, g = voir.peint(m)
        g = g.copy()
        g[..., :3] = (g[..., :3] * 0.4).astype(g.dtype)
        R = voir.geo.rot_matrix(0, 24, 0)
        for v, uv, _ in voir.geo.world_quads(m):
            q.append(([[c + o for c, o in zip(voir.geo.matvec(R, [k * e for k in p]), (x, 0, 0))] for p in v], uv, i))
        T_.append(a)
        G_.append(g)
    im = voir.render(q, T_, (2560, 620), 0, -10, glow_textures=G_, bg=voir.FOND)[0]
    voir.planche(f, [('Tous à la même échelle (le joueur est à côté du colosse)', im)], 1)


def main(d, noms):
    os.makedirs(d, exist_ok=True)
    groupes = {'cactus': ('colosse', 'guerrier', 'chamane'), 'plantes_carnivores': ('dionee', 'nepenthes', 'rossolis', 'rafflesia')}
    if not noms or 'groupe' in noms:
        groupe(d + '/groupe.png')
    for g, l in groupes.items():
        l = [n for n in l if not noms or n in noms]
        if l:
            with Pool(4) as p:
                voir.planche('%s/%s.png' % (d, g if not noms else '_'.join(l)), p.map(vignette, [(n, i) for n in l for i in range(4)], 1), 4)


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2:])
