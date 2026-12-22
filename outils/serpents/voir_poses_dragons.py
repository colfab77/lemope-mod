"""Planche de poses d'un dragon a pattes : python3 outils/serpents/voir_poses_dragons.py terre sortie.png [selle]"""
import sys
import chemins_serpents  # noqa: F401
from PIL import Image
import anims
import geo
import anim_volants
from fabriquer_dragons import animations
from voir import modele, vue

POSES = (('idle', 0.0, 'repos'), ('walk', 0.25, 'marche'), ('run', 0.2, 'course 1'), ('run', 0.5, 'course 2'), ('sit', 0.0, 'couché'), ('attack', 0.42, 'morsure'),
         ('breath', 0.55, 'pouvoir : élan'), ('breath', 1.3, 'pouvoir'), ('buffet', 0.45, 'frappe : élan'), ('buffet', 0.7, 'frappe'), ('roar', 1.0, 'rugissement'), ('death', 1.8, 'mort'))
POSES_VOL = (('fly', 0.0, 'vol 1'), ('fly', 0.7, 'vol 2'), ('hover', 0.0, 'sur place 1'), ('hover', 1.0, 'sur place 2'), ('glide', 0.0, 'plané'), ('attack', 0.42, 'morsure'),
             ('breath', 0.55, 'pouvoir : élan'), ('breath', 1.3, 'pouvoir'), ('buffet', 0.45, 'frappe : élan'), ('buffet', 0.7, 'frappe'), ('roar', 1.0, 'cri'), ('death', 1.8, 'mort'))


def cacher(m, os):
    m.bones = [b for b in m.bones if b.name != os and b.parent != os]


if __name__ == '__main__':
    nom = sys.argv[1]
    m, img, glow, _ = modele(nom)
    cacher(m, 'sans_selle' if 'selle' in sys.argv[3:] else 'selle')
    A = animations(m, nom)
    poses = POSES_VOL if nom in anim_volants.ESPECES else POSES + ((('fly', 0.0, 'vol 1'), ('fly', 0.6, 'vol 2'), ('hover', 0.3, 'vol sur place'), ('glide', 0.0, 'plané')) if nom in ('lumiere', 'fleur', 'nocturne', 'epaule', 'cocatrix', 'sombrevol') else ()) + ((('perche', 0.0, 'perché'),) if nom == 'epaule' else ())
    if 'profil' in sys.argv[3:]:
        yaw, pitch = 90, 0
    else:
        yaw, pitch = 58, -10
    lignes = (len(poses) + 3) // 4
    o = Image.new('RGB', (4 * 480, lignes * 360), (58, 64, 74))
    for i, (a, t, titre) in enumerate(poses):
        bas = min(v[1] for q in geo.world_quads(m, anims.pose(A[a], t)) for v in q[0])
        titre += ' (bas %+.0f)' % bas
        o.paste(vue(m, img, glow, (480, 360), yaw, pitch, titre, anims.pose(A[a], t), 20), ((i % 4) * 480, i // 4 * 360))
    o.save(sys.argv[2])
