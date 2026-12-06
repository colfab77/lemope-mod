"""Fabrique le peuple des Grues de lumiere : modeles, textures (4 plumages par rang), calques lumineux, animations.

    python3 outils/grues/fabriquer.py        (depuis la racine du depot)
"""
import os
from PIL import Image
import chemins
import matieres_grues as MG
import texture
import geo
import anims
import dense2
import grue
import anim_fennec
from anim_rat import a

dense2.FIN.update({'p_remige': 4, 'p_aigrette': 4, 'p_soie': 3, 'p_oeil': 4, 'p_couverte': 3, 'c_gem': 3})

ANIM_ATTAQUE = {'heron_lancier': 'attack_lance', 'cigogne_gardien': 'attack_lance', 'paladin': 'attack_epee'}


def animations():
    A = anim_fennec.build()
    # repos noble : respiration lente, le cou ondule, la tete se tourne par saccades d'oiseau, une aile se lisse
    A['idle'] = a(6.0, True, {
        'bassin': {'pos': {0: (0, 0, 0), 3.0: (0, -0.15, 0), 6.0: (0, 0, 0)}},
        'torse': {'rot': {0: (0, 0, 0), 3.0: (-2, 0, 0), 6.0: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 1.5: (4, 0, 0), 3.0: (0, 0, 0), 4.5: (-3, 0, 0), 6.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.9: (0, 0, 0), 1.0: (-4, 24, 0), 2.0: (-4, 24, 0), 2.1: (2, -20, 0), 3.3: (2, -20, 0),
                         3.4: (0, 0, 0), 6.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 4.6: (0, 0, 0), 4.7: (-8, 0, 0), 4.8: (0, 0, 0), 6.0: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 3.0: (6, 0, 4), 6.0: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 3.0: (2, 0, 2), 6.0: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 3.0: (3, 0, 0), 6.0: (0, 0, 0)}},
        'queue2': {'rot': {0: (0, 0, 0), 3.0: (4, 0, 0), 6.0: (0, 0, 0)}},
    })
    # marche d'echassier : grands pas leves, la tete avance et recule a chaque pas
    T = 1.2
    h = T / 2
    q = T / 4
    A['walk'] = a(T, True, {
        'bassin': {'pos': {0: (0, 0, 0), q: (0, 0.4, 0), h: (0, 0, 0), h + q: (0, 0.4, 0), T: (0, 0, 0)},
                   'rot': {0: (0, 3, 0), h: (0, -3, 0), T: (0, 3, 0)}},
        'cuisse': {'rot': {0: (-26, 0, 0), h: (16, 0, 0), T: (-26, 0, 0)}, 'rot_r': {0: (16, 0, 0), h: (-26, 0, 0), T: (16, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), h * 0.5: (0, 0, 0), h: (0, 0, 0), h * 1.5: (40, 0, 0), T: (0, 0, 0)},
                  'rot_r': {0: (0, 0, 0), h * 0.5: (40, 0, 0), h: (0, 0, 0), T: (0, 0, 0)}},
        'pied': {'rot': {0: (10, 0, 0), h: (-10, 0, 0), h * 1.5: (-50, 0, 0), T: (10, 0, 0)},
                 'rot_r': {0: (-10, 0, 0), h * 0.5: (-50, 0, 0), h: (10, 0, 0), T: (-10, 0, 0)}},
        'cou': {'rot': {0: (6, 0, 0), q: (-2, 0, 0), h: (6, 0, 0), h + q: (-2, 0, 0), T: (6, 0, 0)}},
        'tete': {'rot': {0: (-6, 0, 0), q: (2, 0, 0), h: (-6, 0, 0), h + q: (2, 0, 0), T: (-6, 0, 0)}},
        'bras': {'rot': {0: (6, 0, 0), h: (-6, 0, 0), T: (6, 0, 0)}, 'rot_r': {0: (-6, 0, 0), h: (6, 0, 0), T: (-6, 0, 0)}},
        'queue2': {'rot': {0: (0, 4, 0), h: (0, -4, 0), T: (0, 4, 0)}},
    })
    # course : buste penche, cou tendu en avant, ailes entrouvertes pour l'equilibre
    T = 0.6
    h = T / 2
    q = T / 4
    A['run'] = a(T, True, {
        'bassin': {'pos': {0: (0, -0.6, 0), q: (0, 0.6, 0), h: (0, -0.6, 0), h + q: (0, 0.6, 0), T: (0, -0.6, 0)},
                   'rot': {0: (-16, 0, 0)}},
        'torse': {'rot': {0: (-10, 0, 0)}},
        'cou': {'rot': {0: (-30, 0, 0)}},
        'tete': {'rot': {0: (34, 0, 0)}},
        'cuisse': {'rot': {0: (-40, 0, 0), h: (30, 0, 0), T: (-40, 0, 0)}, 'rot_r': {0: (30, 0, 0), h: (-40, 0, 0), T: (30, 0, 0)}},
        'tibia': {'rot': {0: (10, 0, 0), h: (10, 0, 0), h * 1.5: (60, 0, 0), T: (10, 0, 0)},
                  'rot_r': {0: (10, 0, 0), h * 0.5: (60, 0, 0), h: (10, 0, 0), T: (10, 0, 0)}},
        'pied': {'rot': {0: (0, 0, 0), h * 1.5: (-60, 0, 0), T: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), h * 0.5: (-60, 0, 0), T: (0, 0, 0)}},
        'bras': {'rot': {0: (-10, 0, 40), h: (-10, 0, 34), T: (-10, 0, 40)}},
        'avbras': {'rot': {0: (0, 0, -20)}},
        'queue1': {'rot': {0: (14, 0, 0)}},
        'queue2': {'rot': {0: (10, 0, 0)}},
    })
    # coup de lance du heron : le cou se detend comme pour pecher, la lance part droit devant
    A['attack_lance'] = a(0.7, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.25: (6, 20, 0), 0.4: (-18, -10, 0), 0.7: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.25: (14, 0, 0), 0.4: (-30, 0, 0), 0.7: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.25: (-10, 0, 0), 0.4: (24, 0, 0), 0.7: (0, 0, 0)}},
        'bras': {'rot_r': {0: (0, 0, 0), 0.25: (-20, 0, -10), 0.4: (50, 0, 0), 0.55: (50, 0, 0), 0.7: (0, 0, 0)},
                 'rot': {0: (0, 0, 0), 0.25: (10, 0, 10), 0.4: (30, 0, -5), 0.7: (0, 0, 0)}},
        'avbras': {'rot_r': {0: (0, 0, 0), 0.25: (-30, 0, 0), 0.4: (0, 0, 0), 0.7: (0, 0, 0)}, 'rot': {0: (0, 0, 0)}},
        'arme': {'rot': {0: (0, 0, 0), 0.12: (-40, 0, 0), 0.25: (-10, 0, 0), 0.4: (-105, 0, 0), 0.55: (-105, 0, 0), 0.7: (0, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 0.4: (-20, 0, 0), 0.7: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.4: (16, 0, 0), 0.7: (0, 0, 0)}},
    })
    # grande epee a deux mains : levee au-dessus de la tete, puis abattue devant (0,5 s : le coup porte)
    A['attack_epee'] = a(0.7, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.25: (10, 10, 0), 0.36: (-16, -6, 0), 0.5: (-14, -6, 0), 0.7: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.25: (10, 0, 0), 0.36: (-12, 0, 0), 0.7: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.25: (150, 0, -16), 0.36: (60, 0, -10), 0.5: (56, 0, -10), 0.7: (0, 0, 0)},
                 'rot_r': {0: (0, 0, 0), 0.25: (155, 0, 10), 0.36: (64, 0, 6), 0.5: (60, 0, 6), 0.7: (0, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0), 0.25: (-20, 0, 0), 0.36: (0, 0, 0), 0.7: (0, 0, 0)}},
        'arme': {'rot': {0: (0, 0, 0), 0.25: (30, 0, 0), 0.36: (-115, 0, 0), 0.5: (-115, 0, 0), 0.7: (0, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 0.36: (-22, 0, 0), 0.5: (-22, 0, 0), 0.7: (0, 0, 0)},
                   'rot_r': {0: (0, 0, 0), 0.36: (18, 0, 0), 0.5: (18, 0, 0), 0.7: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (-25, 0, 0), 0.5: (0, 0, 0)}},
    })
    # sort de lumiere : ailes ouvertes vers le ciel, le cou se dresse, puis tout se tend vers la cible (0,6 s : l'eclat part)
    A['sort'] = a(1.3, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.45: (10, 0, 0), 0.6: (-14, 0, 0), 0.9: (-10, 0, 0), 1.3: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.45: (16, 0, 0), 0.6: (-20, 0, 0), 0.9: (-16, 0, 0), 1.3: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.45: (-30, 0, 0), 0.6: (14, 0, 0), 1.3: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.4: (-20, 0, 0), 0.8: (-20, 0, 0), 1.1: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.45: (20, 0, 70), 0.6: (70, 0, 30), 0.9: (66, 0, 26), 1.3: (0, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0), 0.45: (0, 0, 30), 0.6: (-10, 0, 0), 1.3: (0, 0, 0)}},
        'arme': {'rot': {0: (0, 0, 0), 0.45: (10, 0, 0), 0.6: (-60, 0, 0), 0.9: (-60, 0, 0), 1.3: (0, 0, 0)}},
        'arme_g': {'rot': {0: (0, 0, 0), 0.45: (10, 0, 0), 0.6: (-60, 0, 0), 0.9: (-60, 0, 0), 1.3: (0, 0, 0)}},
        'queue2': {'rot': {0: (0, 0, 0), 0.45: (-20, 0, 0), 1.3: (0, 0, 0)}},
    })
    # cri d'appel (quand il prend une cible) : cou dresse, bec au ciel, ailes deployees
    A['cri'] = a(1.4, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.35: (12, 0, 0), 1.0: (12, 0, 0), 1.4: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.35: (20, 0, 0), 1.0: (18, 0, 0), 1.4: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.35: (-50, 0, 0), 1.0: (-48, 0, 0), 1.4: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.35: (-25, 0, 0), 0.6: (-10, 0, 0), 0.8: (-25, 0, 0), 1.0: (-10, 0, 0), 1.4: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.35: (-10, 0, 80), 1.0: (-10, 0, 76), 1.4: (0, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0), 0.35: (0, 0, 20), 1.0: (0, 0, 20), 1.4: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.35: (-20, 0, 0), 1.0: (-20, 0, 0), 1.4: (0, 0, 0)}},
    })
    return A


def main():
    A = chemins.ASSETS
    dt = os.path.join(A, 'textures/entities/grues')
    os.makedirs(dt, exist_ok=True)
    for rang in grue.CLASSES:
        m = grue.build(rang)
        nom = 'grue_' + rang
        W, H, pl = dense2.pack(m)
        glow = None
        for i, p in enumerate(MG.PLUMAGES):
            grue.palette(rang, p)
            img, gl = texture.paint(m, W, H, pl)
            Image.fromarray(img, 'RGBA').save(os.path.join(dt, '%s_%d.png' % (nom, i)), optimize=True)
            if glow is None:
                glow = gl
        Image.fromarray(glow, 'RGBA').save(os.path.join(dt, '%s_glow.png' % nom), optimize=True)
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=(5, 5))
        print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    anims.export(animations(), os.path.join(A, 'animations/grue_lumiere.animation.json'))


if __name__ == '__main__':
    main()
