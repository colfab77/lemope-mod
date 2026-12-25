"""Ecrit dans le mod les deux armures d'oricron : 1 (la croisee) et 2 (la garde), validees par le proprietaire.

Usage (depuis la racine) : python3 outils/oricron_armures/fabriquer.py
"""
import os
import sys

import numpy as np
from PIL import Image

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
sys.path.insert(0, os.path.join(ICI, '..', 'armes_armures'))
import armures as O  # noqa: E402
import apercus as A  # noqa: E402

MODELE_JAVA = open(os.path.join(ICI, 'Modele.java.modele'), encoding='utf-8').read()


def sans_fond(q, img, t=64, yaw=28, pit=14):
    """Icone d'inventaire : la vraie piece, vue de trois quarts, sans fond."""
    a, b = (np.array(A.render(q, [img], (t, t), yaw, pit, bg=np.full((t * 2, t * 2, 3), f))[0]).astype(float) for f in (0.0, 255.0))
    al = np.clip(255 - (b - a).mean(-1), 0, 255)
    c = np.clip(a / np.maximum(al[..., None] / 255, 1e-3), 0, 255)
    return Image.fromarray(np.dstack([c, np.where(al > 100, 255, 0)]).astype(np.uint8), 'RGBA')


# numero -> dessin, texture portee, icones (casque, plastron, jambieres, bottes), piece qui bouge et son reglage
ARMURES = {
    1: ('croisee', 'texture_armure_oricron', ['casque_armure_oricron', 'plastron_armure_oricron', 'jambiere_armure_oricron', 'botte_armure_oricron'],
        'plume0M', 'Le plumet se couche quand on court.', '0.35F', '0.04F'),
    2: ('garde', 'texture_armure_oricron_2', ['c_2_armure_oricron', 'pl_2_armure_oricron', 'pa_2_armure_oricron', 'bo_2_armure_oricron'],
        'capeM', 'La cape se souleve quand on court.', '0.6F', '0.02F'),
}


def armure(numero):
    dessin, texture, icones, mobile, phrase, course, souffle = ARMURES[numero]
    m, tout, pos, img = O.construire(dessin)
    Image.fromarray(img).save(os.path.join(A.ASSETS, 'textures/entities', texture + '.png'))
    for n, p in zip(icones, (m['tete'], m['corps'], m['ceinture'] + m['jambes'], m['bottes'])):
        sans_fond(O.F.quads(p, pos, 0), img).save(os.path.join(A.ASSETS, 'textures/items', n + '.png'))
    champs, corps = O.F.java_modele(tout, pos)
    noms = [p.nom for p in O.F.toutes(tout)]
    assert len(noms) == len(set(noms)), 'deux pieces portent le meme nom : %s' % sorted(n for n in noms if noms.count(n) > 1)
    piece = next(p for p in O.F.toutes(tout) if p.nom == mobile)
    src = open(os.path.join(ICI, 'ArmureOricron2Item.java.modele'), encoding='utf-8').read()
    src = src.replace('\t// MODELE\n', MODELE_JAVA % {'champs': '\n'.join(champs), 'corps': '\n'.join(corps), 'tw': O.F.TW, 'th': O.F.TH,
                                                      'mobile': mobile, 'phrase': phrase, 'angle': O.F.f(piece.rot[0]), 'course': course, 'souffle': souffle})
    if numero == 1:
        # le modele de fichier est celui de l'armure 2 : memes chiffres, autres noms ; ici c'est le casque qui bouge
        anime = '\t\t\t\tm.animer(living);\n'
        src = src.replace(anime, '').replace('\t\t\t\tarmorModel.bipedHead = m.armorHead;\n', anime + '\t\t\t\tarmorModel.bipedHead = m.armorHead;\n')
        src = src.replace('super(instance, 202)', 'super(instance, 200)').replace("d'oricron 2", "d'oricron 1")
        src = src.replace('oricron_2', 'oricron').replace('Oricron2', 'Oricron')
    with open(os.path.join(A.ITEMS_JAVA, 'ArmureOricron%sItem.java' % ('' if numero == 1 else numero)), 'w', encoding='utf-8') as f:
        f.write(src)


if __name__ == '__main__':
    for k in ARMURES:
        armure(k)
    print('ok')
