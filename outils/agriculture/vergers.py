"""Les arbres fruitiers : feuilles (4 etats), pousses, fruits, plats, modeles, recettes.
Usage : python3 outils/agriculture/vergers.py"""
import os
import random
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
from pixel import Toile, ramp, ellipse  # noqa: E402
from plantes import tige, tampon  # noqa: E402
from objets import fini, fiole, bol  # noqa: E402
from objets2 import rond, tarte  # noqa: E402
import fabriquer as F  # noqa: E402
from fabriquer2 import sf, af  # noqa: E402

A = F.A

# id : (vert du feuillage, fleur, fruit vert, fruit mur, forme du fruit, bois de la pousse)
ARBRES = {
    'cerisier': ('#3f8a3a', '#f6b8d2', '#8ac040', '#c81830', 'cerise', '#5a3020'),
    'oranger': ('#2f7a32', '#f8f6ee', '#7ab040', '#f28a1a', 'rond', '#7a5a32'),
    'citronnier': ('#3a8a36', '#f8f6ee', '#9ac848', '#f2dc2a', 'ovale', '#c8b898'),
    'pecher': ('#4a9a3a', '#f0a0b8', '#a0c858', '#f29a6a', 'rond', '#6a4a2a'),
    'poirier': ('#3f8a3a', '#f8f6ee', '#a8c860', '#c8c848', 'poire', '#4a3a2a'),
}


def feuillage(vert, graine):
    """Feuillage touffu avec quelques trous (rendu « fancy » comme les feuilles vanilla)."""
    r = random.Random(graine)
    t = Toile()
    V = ramp(vert, ecart=0.22)
    for x in range(16):
        for y in range(16):
            if r.random() < 0.08:
                continue
            t.put(x, y, V[r.choice((0, 1, 1, 2, 2, 2, 3))])
    # petites touffes plus claires (feuilles eclairees)
    for _ in range(9):
        x, y = r.randrange(16), r.randrange(16)
        for (dx, dy) in ((0, 0), (1, 0), (0, 1)):
            t.put((x + dx) % 16, (y + dy) % 16, V[3] if (dx, dy) != (0, 0) else V[4])
    return t


POS_FRUITS = ((3, 3), (11, 2), (7, 7), (2, 11), (12, 10), (7, 13))


def fruit(t, x, y, rp, forme):
    if forme == 'cerise':
        t.forme([(x, y + 1), (x + 1, y + 1), (x, y + 2), (x + 1, y + 2)], rp)
        t.forme([(x + 3, y + 2), (x + 4, y + 2), (x + 3, y + 3), (x + 4, y + 3)], rp)
        t.put(x + 1, y, ramp('#4a7a2a')[2]); t.put(x + 2, y, ramp('#4a7a2a')[2]); t.put(x + 3, y + 1, ramp('#4a7a2a')[2])
        t.put(x, y + 1, rp[4]); t.put(x + 3, y + 2, rp[4])
    elif forme == 'ovale':
        t.forme([(x, y), (x + 1, y), (x + 2, y), (x - 1, y + 1), (x, y + 1), (x + 1, y + 1), (x + 2, y + 1), (x + 3, y + 1),
                 (x, y + 2), (x + 1, y + 2), (x + 2, y + 2)], rp)
        t.put(x, y, rp[4])
    elif forme == 'poire':
        t.forme([(x, y), (x, y + 1), (x - 1, y + 2), (x, y + 2), (x + 1, y + 2), (x - 1, y + 3), (x, y + 3), (x + 1, y + 3)], rp)
        t.put(x, y - 1, ramp('#6a4a2a')[2]); t.put(x - 1, y + 2, rp[4])
    else:
        t.forme([(x, y), (x + 1, y), (x - 1, y + 1), (x, y + 1), (x + 1, y + 1), (x + 2, y + 1), (x, y + 2), (x + 1, y + 2)], rp)
        t.put(x, y, rp[4])


def feuilles(arbre, etat):
    vert, fleur, fvert, fmur, forme, _ = ARBRES[arbre]
    t = feuillage(vert, sum(map(ord, arbre)))
    if etat == 1:
        F_ = ramp(fleur, ecart=0.1)
        for (x, y) in POS_FRUITS + ((14, 6), (5, 9), (9, 11)):
            t.forme([(x, y), (x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)], F_)
            t.put(x, y, ramp('#f2d23a')[3])
    elif etat >= 2:
        rp = ramp(fvert if etat == 2 else fmur, ecart=0.22)
        for (x, y) in POS_FRUITS:
            fruit(t, x, y, rp, forme)
    return t


def pousse(arbre, stade):
    vert, fleur, _, _, _, bois = ARBRES[arbre]
    t = Toile()
    Bo = ramp(bois)
    V = ramp(vert, ecart=0.2)
    h = 7 if stade == 0 else 11
    p = tige(t, 8, h, 0, Bo)
    for i, d in ((2, -1), (4, 1), (6, -1), (8, 1)):
        if i < h - 1:
            tampon(t, p[i][0] + d, p[i][1], 'moyenne' if stade else 'petite', d, V)
    x, y = p[-1]
    t.forme(ellipse(x, y - 1, 3 if stade else 2, 2 if stade else 1.5), V)
    if stade:
        t.put(x - 1, y - 2, ramp(fleur)[3]); t.put(x + 2, y, ramp(fleur)[3])
    return t


# --- objets -------------------------------------------------------------------
def o_cerises():
    t = Toile()
    R = ramp('#c81830', ecart=0.24)
    T = ramp('#4a7a2a')
    t.ligne([(5, 11), (8, 3), (11, 10)], T[2])
    t.forme([(5, 3), (6, 2), (7, 2), (6, 3)], ramp('#4f9a2c'))
    for (cx, cy) in ((5, 12), (11, 11)):
        t.forme(ellipse(cx, cy, 2.4, 2.2), R)
        t.put(cx - 1, cy - 1, R[4])
    return fini(t)


def o_orange():
    t = rond(ramp('#f28a1a', ecart=0.2), rx=5.5, ry=5.5)
    for (x, y) in ((6, 11), (10, 8), (9, 12), (11, 11)):
        t.put(x, y, ramp('#f28a1a')[1])
    t.forme([(8, 3), (9, 2), (10, 2)], ramp('#4f9a2c'))
    t.put(8, 4, ramp('#6a4a2a')[2])
    return fini(t)


def o_citron():
    t = Toile()
    J = ramp('#f2dc2a', ecart=0.2)
    t.forme(ellipse(8, 9, 6, 4), J)
    t.put(2, 9, J[1]); t.put(14, 9, J[2])
    t.put(5, 7, J[4]); t.put(6, 7, J[4])
    t.forme([(9, 4), (10, 4), (11, 3)], ramp('#4f9a2c'))
    return fini(t)


def o_peche():
    P = ramp('#f29a6a', ecart=0.2)
    t = rond(P, rx=5.2, ry=5)
    for (x, y) in ((10, 6), (11, 7), (11, 9), (10, 11)):
        t.put(x, y, ramp('#e0604a')[2])
    t.ligne([(8, 4), (8, 9)], P[1])
    t.forme([(9, 3), (10, 2), (11, 2), (10, 3)], ramp('#4f9a2c'))
    return fini(t)


def o_poire():
    t = Toile()
    P = ramp('#c8c848', ecart=0.2)
    pts = [(x, y) for y in range(4, 15) for x in range(16)
           if ((x - 8) / (2.2 if y < 9 else 4.6)) ** 2 + ((y - (6 if y < 9 else 11)) / (2.6 if y < 9 else 3.6)) ** 2 <= 1]
    t.forme(pts, P)
    t.put(6, 10, P[4]); t.put(6, 9, P[4])
    t.ligne([(8, 3), (9, 1)], ramp('#6a4a2a')[2])
    t.forme([(10, 2), (11, 2), (11, 1)], ramp('#4f9a2c'))
    return fini(t)


def o_pousse(arbre):
    def f():
        t = pousse(arbre, 1)
        return t
    return f


def o_salade_fruits():
    return bol('#f4e0a0', ((5, 6, (200, 24, 48)), (6, 6, (200, 24, 48)), (8, 5, (242, 138, 26)), (9, 5, (242, 138, 26)),
                           (10, 6, (242, 220, 42)), (11, 6, (242, 220, 42)), (7, 7, (200, 200, 72)), (9, 7, (242, 154, 106))))


def o_compote_poire():
    return bol('#e0d890', ((6, 6, (240, 236, 170)), (9, 6, (200, 190, 100)), (11, 6, (240, 236, 170))))


def o_peches_miel():
    t = Toile()
    Pl = ramp('#e8e8ec', ecart=0.1)
    t.forme(ellipse(8, 11, 7, 3), Pl)
    P = ramp('#f29a6a', ecart=0.2)
    for (cx, cy) in ((5, 8), (10, 8), (8, 6)):
        t.forme(ellipse(cx, cy, 2.4, 2), P)
        t.put(cx - 1, cy - 1, P[4])
    for (x, y) in ((4, 10), (7, 9), (11, 10), (9, 8)):
        t.put(x, y, ramp('#f2b830')[3])
    return fini(t)


OBJETS = {
    'cerises': o_cerises, 'orange': o_orange, 'citron': o_citron, 'peche': o_peche, 'poire': o_poire,
    'jus_orange': lambda: fiole('#f8a030', bouchon='#c88a3a'),
    'limonade': lambda: fiole('#f4ec90', bouchon='#e8d030'),
    'tarte_cerises': lambda: tarte('#c81830', ((6, 7), (9, 8), (11, 9), (5, 9), (8, 10))),
    'compote_poire': o_compote_poire, 'salade_fruits': o_salade_fruits, 'peches_miel': o_peches_miel,
}


def main():
    w = F.ecrire_json
    for a in ARBRES:
        variantes = {}
        for e in range(4):
            feuilles(a, e).image().save(os.path.join(F.TEX_B, 'feuilles_%s_%d.png' % (a, e)))
            w(os.path.join(A, 'models/block/feuilles_%s_%d.json' % (a, e)),
              {'parent': 'block/cube_all', 'textures': {'all': 'lemopemodv2:blocks/cultures/feuilles_%s_%d' % (a, e)}})
            for d in range(1, 8):
                for p in ('true', 'false'):
                    variantes['distance=%d,fruit=%d,persistent=%s' % (d, e, p)] = {'model': 'lemopemodv2:block/feuilles_%s_%d' % (a, e)}
        w(os.path.join(A, 'blockstates/feuilles_%s.json' % a), {'variants': variantes})
        w(os.path.join(A, 'models/item/feuilles_%s.json' % a), {'parent': 'lemopemodv2:block/feuilles_%s_0' % a})
        for s in range(2):
            pousse(a, s).image().save(os.path.join(F.TEX_B, 'pousse_%s_%d.png' % (a, s)))
            w(os.path.join(A, 'models/block/pousse_%s_%d.json' % (a, s)),
              {'parent': 'block/cross', 'textures': {'cross': 'lemopemodv2:blocks/cultures/pousse_%s_%d' % (a, s)}})
        w(os.path.join(A, 'blockstates/pousse_%s.json' % a),
          {'variants': {'stage=%d' % s: {'model': 'lemopemodv2:block/pousse_%s_%d' % (a, s)} for s in range(2)}})
        w(os.path.join(A, 'models/item/pousse_%s.json' % a),
          {'parent': 'item/generated', 'textures': {'layer0': 'lemopemodv2:blocks/cultures/pousse_%s_1' % a}})
    for nom, f in OBJETS.items():
        f().image().save(os.path.join(F.TEX_I, nom + '.png'))
        F.modele_objet(nom, nom)
    # tags : nos feuilles sont des feuilles (decomposition, compost verdoyant...)
    for genre in ('blocks', 'items'):
        w(os.path.join(F.RACINE, 'src/main/resources/data/minecraft/tags/%s/leaves.json' % genre),
          {'replace': False, 'values': ['lemopemodv2:feuilles_%s' % a for a in ARBRES]})
    # recettes
    sf('jus_orange', ['orange', 'orange', 'minecraft:glass_bottle'], 'jus_orange')
    sf('limonade', ['citron', 'minecraft:sugar', 'minecraft:glass_bottle'], 'limonade')
    sf('tarte_cerises', ['cerises', 'cerises', 'minecraft:wheat', 'minecraft:wheat', 'minecraft:sugar', 'minecraft:egg'], 'tarte_cerises')
    sf('compote_poire', ['poire', 'poire', 'minecraft:sugar', 'minecraft:bowl'], 'compote_poire')
    sf('salade_fruits', ['cerises', 'orange', 'peche', 'poire', 'minecraft:bowl'], 'salade_fruits')
    sf('peches_miel', ['peche', 'peche', 'miel_fleurs'], 'peches_miel')
    sf('tarte_au_citron', ['citron', 'minecraft:wheat', 'minecraft:wheat', 'minecraft:sugar', 'minecraft:sugar', 'minecraft:egg'], 'tarte_au_citron')
    print('vergers ecrits')


if __name__ == '__main__':
    main()
