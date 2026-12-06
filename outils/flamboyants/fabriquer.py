"""Fabrique le peuple des Flamboyants : modeles, textures (4 plumages par caste), calques lumineux, animations.

    python3 outils/flamboyants/fabriquer.py        (depuis la racine du depot)

Animations : celles des fennecs (memes noms d'os), avec un repos cambre et ondulant, une danse
(flamenco : bras en couronne, hanches, talons), une marche chaloupee, et des attaques dansees :
- attack_tour : tour sur soi-meme, bras ouverts (eventails a lames, rubans de feu) ;
- attack_estoc : fente de duelliste, rapiere en avant ;
- attack : coup d'eventail de la Diva (repris du soldat rat).
"""
import os
from PIL import Image
import chemins
import matieres_flamboyants as MV
import texture
import geo
import anims
import dense2
import oiseau
import anim_fennec
from anim_rat import a


def animations():
    A = anim_fennec.build()
    # repos : cambree, poitrine en avant, les hanches ondulent, la tete se tourne fierement, la queue balaie
    A['idle'] = a(4.0, True, {
        'bassin': {'pos': {0: (0, 0, 0), 2.0: (0, -0.2, 0), 4.0: (0, 0, 0)},
                   'rot': {0: (0, 6, 3), 2.0: (0, -6, -3), 4.0: (0, 6, 3)}},
        'torse': {'rot': {0: (-3, -5, -2), 2.0: (-4, 5, 2), 4.0: (-3, -5, -2)}},
        'cou': {'rot': {0: (-4, 0, 0), 2.0: (-2, 0, 0), 4.0: (-4, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.6: (-6, 22, 4), 1.6: (-6, 22, 4), 2.2: (0, 0, 0), 3.0: (-4, -16, -3), 3.6: (-4, -16, -3), 4.0: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 0), 1.1: (-14, 0, 10), 1.3: (0, 0, 0), 4.0: (0, 0, 0)}},
        'bras': {'rot': {0: (6, 0, 10), 2.0: (2, 0, 14), 4.0: (6, 0, 10)}, 'rot_r': {0: (4, 0, 14), 2.0: (8, 0, 10), 4.0: (4, 0, 14)}},
        'avbras': {'rot': {0: (-20, 0, 0), 2.0: (-26, 0, 0), 4.0: (-20, 0, 0)}},
        'queue1': {'rot': {0: (-4, 12, 0), 2.0: (-6, -12, 0), 4.0: (-4, 12, 0)}},
        'queue2': {'rot': {0: (2, -8, 0), 2.0: (2, 10, 0), 4.0: (2, -8, 0)}},
        'queue3': {'rot': {0: (3, -10, 0), 2.0: (3, 12, 0), 4.0: (3, -10, 0)}},
    })
    # danse : bras leves en couronne, poignets qui tournent, hanches, coups de talon, demi-tours, queue qui fouette
    T = 4.0
    A['danse'] = a(T, True, {
        'bassin': {'pos': {0: (0, 0, 0), 0.5: (0, -0.5, 0), 1.0: (0, 0, 0), 1.5: (0, -0.5, 0), 2.0: (0, 0, 0), 2.5: (0, -0.5, 0), 3.0: (0, 0, 0),
                           3.5: (0, -0.5, 0), 4.0: (0, 0, 0)},
                   'rot': {0: (0, -30, 4), 1.0: (0, 30, -4), 2.0: (0, -30, 4), 2.6: (0, 150, 0), 3.2: (0, 330, 0), 4.0: (0, 330, 4)}},
        'torse': {'rot': {0: (-10, 10, 0), 1.0: (-10, -10, 0), 2.0: (-10, 10, 0), 3.0: (-12, 0, 0), 4.0: (-10, 10, 0)}},
        'tete': {'rot': {0: (-8, 25, 0), 1.0: (-8, -25, 0), 2.0: (-8, 25, 0), 2.6: (-8, -30, 0), 3.2: (-8, 30, 0), 4.0: (-8, 25, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 1.9: (0, 0, 0), 2.0: (-18, 0, 0), 2.3: (0, 0, 0)}},
        'oreille': {'rot': {0: (-10, 0, 10), 1.0: (-20, 0, 16), 2.0: (-10, 0, 10), 3.0: (-20, 0, 16), 4.0: (-10, 0, 10)}},
        'bras': {'rot': {0: (160, 0, 20), 1.0: (150, 0, 34), 2.0: (160, 0, 20), 3.0: (130, 0, 50), 4.0: (160, 0, 20)},
                 'rot_r': {0: (40, 0, 60), 1.0: (150, 0, 30), 2.0: (40, 0, 60), 3.0: (130, 0, 50), 4.0: (40, 0, 60)}},
        'avbras': {'rot': {0: (-50, 0, 0), 1.0: (-30, 0, 0), 2.0: (-50, 0, 0), 3.0: (-20, 0, 0), 4.0: (-50, 0, 0)},
                   'rot_r': {0: (-70, 0, 0), 1.0: (-40, 0, 0), 2.0: (-70, 0, 0), 3.0: (-20, 0, 0), 4.0: (-70, 0, 0)}},
        'main': {'rot': {0: (0, 0, 0), 0.5: (0, 90, 0), 1.0: (0, 0, 0), 1.5: (0, 90, 0), 2.0: (0, 0, 0), 3.0: (0, 180, 0), 4.0: (0, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 0.25: (-30, 0, 0), 0.5: (0, 0, 0), 1.25: (0, 0, 0), 1.5: (-30, 0, 0), 1.75: (0, 0, 0), 4.0: (0, 0, 0)},
                   'rot_r': {0: (0, 0, 0), 0.75: (-30, 0, 0), 1.0: (0, 0, 0), 1.75: (0, 0, 0), 2.0: (-30, 0, 0), 2.25: (0, 0, 0), 4.0: (0, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), 0.25: (30, 0, 0), 0.5: (0, 0, 0), 1.25: (0, 0, 0), 1.5: (30, 0, 0), 1.75: (0, 0, 0), 4.0: (0, 0, 0)},
                  'rot_r': {0: (0, 0, 0), 0.75: (30, 0, 0), 1.0: (0, 0, 0), 1.75: (0, 0, 0), 2.0: (30, 0, 0), 2.25: (0, 0, 0), 4.0: (0, 0, 0)}},
        'queue1': {'rot': {0: (-10, 24, 0), 1.0: (-10, -24, 0), 2.0: (-10, 24, 0), 3.0: (-20, -30, 0), 4.0: (-10, 24, 0)}},
        'queue2': {'rot': {0: (4, -14, 0), 1.0: (4, 14, 0), 2.0: (4, -14, 0), 3.0: (4, 20, 0), 4.0: (4, -14, 0)}},
        'queue3': {'rot': {0: (6, -18, 0), 1.0: (6, 18, 0), 2.0: (6, -18, 0), 3.0: (6, 24, 0), 4.0: (6, -18, 0)}},
    })
    # marche chaloupee : on garde les pas des fennecs, on ajoute le roulis des hanches et la queue qui ondule
    w = A['walk']['bones']
    w['bassin']['rotation'] = anims.track({0: (0, 8, 4), 0.5: (0, -8, -4), 1.0: (0, 8, 4)})
    w['torse']['rotation'] = anims.track({0: (-4, -6, -2), 0.5: (-4, 6, 2), 1.0: (-4, -6, -2)})
    w['queue1']['rotation'] = anims.track({0: (-6, 14, 0), 0.5: (-6, -14, 0), 1.0: (-6, 14, 0)})
    # tour : un tour complet sur soi-meme, bras grands ouverts (eventails a lames, rubans)
    A['attack_tour'] = a(0.8, False, {
        'bassin': {'rot': {0: (0, 0, 0), 0.15: (0, -30, 0), 0.4: (0, 150, 0), 0.6: (0, 330, 0), 0.8: (0, 360, 0)},
                   'pos': {0: (0, 0, 0), 0.4: (0, 1.0, 0), 0.8: (0, 0, 0)}},
        'torse': {'rot': {0: (0, 0, 0), 0.3: (-10, 0, 0), 0.8: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.15: (40, 0, 40), 0.3: (90, 0, 80), 0.6: (90, 0, 80), 0.8: (0, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0), 0.3: (-10, 0, 0), 0.8: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (-25, 0, 0), 0.6: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.4: (-30, -40, 0), 0.8: (0, 0, 0)}},
        'queue2': {'rot': {0: (0, 0, 0), 0.4: (0, -30, 0), 0.8: (0, 0, 0)}},
    })
    # estoc : fente du duelliste, bras droit tendu, rapiere a l'horizontale, bras gauche (cape) en arriere
    A['attack_estoc'] = a(0.7, False, {
        'bassin': {'pos': {0: (0, 0, 0), 0.2: (0, 0, 1.0), 0.35: (0, -2.0, -3.0), 0.5: (0, -2.0, -3.0), 0.7: (0, 0, 0)}},
        'torse': {'rot': {0: (0, 0, 0), 0.2: (0, 14, 0), 0.35: (6, -12, 0), 0.5: (6, -12, 0), 0.7: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.35: (-30, 0, 40), 0.5: (-30, 0, 40), 0.7: (0, 0, 0)},
                 'rot_r': {0: (0, 0, 0), 0.2: (40, 0, 10), 0.35: (86, 0, 0), 0.5: (86, 0, 0), 0.7: (0, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.2: (-50, 0, 0), 0.35: (-34, 0, 0), 0.5: (-34, 0, 0), 0.7: (0, 0, 0)}},
        'arme': {'rot': {0: (0, 0, 0), 0.35: (-80, 0, 0), 0.5: (-80, 0, 0), 0.7: (0, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 0.35: (30, 0, 0), 0.5: (30, 0, 0), 0.7: (0, 0, 0)},
                   'rot_r': {0: (0, 0, 0), 0.35: (-36, 0, 0), 0.5: (-36, 0, 0), 0.7: (0, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), 0.35: (-20, 0, 0), 0.5: (-20, 0, 0), 0.7: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.35: (-8, 26, 0), 0.5: (-8, 26, 0), 0.7: (0, 0, 0)}},
    })
    return A


def main():
    A = chemins.ASSETS
    dt = os.path.join(A, 'textures/entities/flamboyants')
    os.makedirs(dt, exist_ok=True)
    for caste in oiseau.CLASSES:
        m = oiseau.build(caste)
        nom = 'flamboyant_' + caste
        W, H, pl = dense2.pack(m)
        glow = None
        for i, p in enumerate(oiseau.PLUMAGES[caste]):
            MV.variante(p)
            img, gl = texture.paint(m, W, H, pl)
            Image.fromarray(img, 'RGBA').save(os.path.join(dt, '%s_%d.png' % (nom, i)), optimize=True)
            if i == 0:
                glow = gl
        Image.fromarray(glow, 'RGBA').save(os.path.join(dt, '%s_glow.png' % nom), optimize=True)
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=(7, 6))
        print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    anims.export(animations(), os.path.join(A, 'animations/flamboyant.animation.json'))


if __name__ == '__main__':
    main()
