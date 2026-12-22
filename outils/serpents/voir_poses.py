"""Planche de poses : python3 outils/serpents/voir_poses.py basilic sortie.png"""
import sys
import chemins_serpents  # noqa: F401
from PIL import Image
import anims
from anim_serpents import animations
from fabriquer import SERPENTS
from voir import modele, vue

POSES = (('idle', 0.6, 'repos'), ('walk', 0.4, 'deplacement'), ('alert', 0.5, 'menace'), ('bite', 0.24, 'morsure : recul'), ('bite', 0.4, 'morsure : detente'),
         ('special', 1.0, 'pouvoir'), ('death', 1.6, 'mort'))

if __name__ == '__main__':
    nom = sys.argv[1]
    m, img, glow, _ = modele(nom)
    A = animations(m, SERPENTS[nom][0], SERPENTS[nom][1])
    o = Image.new('RGB', (4 * 480, 2 * 400), (58, 64, 74))
    for i, (a, t, titre) in enumerate(POSES):
        o.paste(vue(m, img, glow, (480, 400), 60, -10, titre, anims.pose(A[a], t), 20), ((i % 4) * 480, i // 4 * 400))
    o.save(sys.argv[2])
