"""Planche des animations : python3 outils/geants/voir_anims.py DOSSIER [noms...] [+animation...]   (une ligne par animation, 5 instants)"""
import sys
from multiprocessing import Pool
import chemins_geants  # noqa: F401
import anims
import anim_geants
from voir import TOUS, V

T = (300, 300)


def _ligne(job):
    nom, an = job
    f, e, _ = TOUS[nom]
    m = f()
    t = V.peint(m)
    A = anim_geants.toutes(nom, 1.0, m)[an]
    L = A['animation_length']
    return [('%s %.2f' % (an, u * L), V.vue(m, anims.pose(A, u * L), [], 48, -6, T, t)) for u in ((0.25, 0.4, 0.47, 0.6, 0.8) if A.get('loop') is not True else (0, 0.2, 0.4, 0.6, 0.8))]


def main(d, noms):
    seules = [x[1:] for x in noms if x[0] == '+']                      # +death : seulement cette animation
    noms = [x for x in noms if x[0] != '+']
    for nom in noms or TOUS:
        f, e, _ = TOUS[nom]
        noms_a = [x for x in anim_geants.toutes(nom, 1.0, f()) if not seules or x in seules]
        with Pool() as p:
            l = p.map(_ligne, [(nom, x) for x in noms_a], chunksize=1)
        V.planche('%s/anims_%s.png' % (d, nom), [c for x in l for c in x], 10)


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2:])
