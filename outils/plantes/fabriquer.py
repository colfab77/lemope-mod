"""Fabrique les cactus et les plantes carnivores en jeu : modeles, textures, lueurs, animations.

    python3 outils/plantes/fabriquer.py [noms...]       (depuis la racine du depot)
"""
import os
import sys
from concurrent.futures import ProcessPoolExecutor
from PIL import Image
import matieres_plantes  # noqa: F401
import chemins_epique
import anim_plantes
import anims
import cactus
import carnivores
import dense2
import geo
import heritiers
import texture
from formes_epique import agrandir

A = chemins_epique.ASSETS
# nom en jeu : (modele, animations, echelle, bornes d'affichage)
LISTE = {
    'colosse_saguaro': (cactus.colosse, anim_plantes.colosse, 1.7, (9, 8)),
    'piquant_guerrier': (cactus.guerrier, anim_plantes.guerrier, 1.0, (4, 4)),
    'piquant_chamane': (cactus.chamane, anim_plantes.chamane, 1.0, (4, 4)),
    'dionee': (carnivores.dionee, anim_plantes.dionee, 1.35, (9, 7)),
    'nepenthes': (carnivores.nepenthes, anim_plantes.nepenthes, 1.5, (9, 8)),
    'rossolis': (carnivores.rossolis, anim_plantes.rossolis, 1.4, (7, 6)),
    'rafflesia': (carnivores.rafflesia, anim_plantes.rafflesia, 1.35, (9, 6)),
}
# les trois enfants du chef, un modele par age ; une seule animation pour les douze
ENFANTS = {'heritier_%s%d' % (n, g): (f, g) for n, f in (('laine', heritiers.laine), ('lune', heritiers.lune), ('corail', heritiers.corail)) for g in range(4)}
OS_ENFANTS = {'tete': 'corps', 'cape': 'corps', 'oreille_l': 'corps', 'oreille_r': 'corps', 'sceptre': 'bras_r', 'ombrelle': 'bras_r', 'lance': 'bras_r'}


def enfant(nom):
    f, g = ENFANTS[nom]
    m = f(g)
    for o, parent in OS_ENFANTS.items():                                 # tous ont les memes os (vides au besoin) : l'animation est commune
        if o not in m.by_name:
            m.bone(o, parent, list(m.by_name[parent].pivot))
    return m


def un(nom):
    f, an, e, bornes = LISTE[nom] if nom in LISTE else (lambda: enfant(nom), anim_plantes.heritier, 1.0, (4, 4))
    m = f()
    W, H, pl = dense2.pack(m, D=2)
    img, gl = texture.paint(m, W, H, pl)
    gl[gl[..., 3] == 0] = 0
    for suffixe, im in (('', img), ('_glow', gl)):
        Image.fromarray(im, 'RGBA').save(os.path.join(A, 'textures/entities/texture_%s%s.png' % (nom, suffixe)), optimize=True)
    agrandir(m, e)
    geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=bornes)
    animations = an(e)
    for k, v in animations.items():                                      # un os mal nomme ferait planter GeckoLib
        inconnus = set(v['bones']) - set(m.by_name)
        assert not inconnus, (nom, k, inconnus)
    if nom in LISTE or nom == 'heritier_laine0':
        anims.export(animations, os.path.join(A, 'animations/%s.animation.json' % (nom if nom in LISTE else 'heritier')))
    return '%-18s %3d os %4d cubes texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H)


if __name__ == '__main__':
    with ProcessPoolExecutor(4) as ex:
        for r in ex.map(un, sys.argv[1:] or list(LISTE) + list(ENFANTS)):
            print(r)
