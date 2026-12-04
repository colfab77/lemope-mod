"""Fabrique les deux cours felines : modeles, textures (4 pelages par rang), calques lumineux, animations.

    python3 outils/felins/fabriquer.py        (depuis la racine du depot)

Cour d'Onyx : pelages jais, fume, charbon, mordore. Cour d'Albatre : neige, ivoire, perle, givre.
Animations : celles des fennecs (memes noms d'os), avec un repos plus lent et plus noble.
"""
import os
from PIL import Image
import chemins
import matieres_felins as MF
import texture
import geo
import anims
import dense2
import felin
import anim_fennec
from anim_rat import a

dense2.FIN.update({'c_ear': 5, 'c_mane': 3, 'c_mane_tuft': 4, 'c_lace': 3, 'c_feather': 3})


ANIM_ATTAQUE = {'onyx_garde': 'attack_marteau', 'onyx_roi': 'attack_marteau', 'albatre_hallebardier': 'attack_naginata',
                'albatre_reine': 'attack_naginata', 'onyx_chevalier': 'attack_sabre', 'albatre_paladin': 'attack'}
# animations ou l'arme est tenue (pour ceux qui rengainent)
EN_MAIN = ('run', 'garde', 'death', 'cri')


def animations(rang=None):
    A = anim_fennec.build()
    # repos de cour : respiration lente, regard qui balaie, queue qui fouette doucement
    A['idle'] = a(5.0, True, {
        'bassin': {'pos': {0: (0, 0, 0), 2.5: (0, -0.2, 0), 5.0: (0, 0, 0)}},
        'torse': {'rot': {0: (2, 0, 0), 2.5: (-1, 0, 0), 5.0: (2, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.2: (-2, 12, 0), 2.2: (-2, 12, 0), 3.0: (0, -8, 0), 4.0: (0, -8, 0), 5.0: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 1.9: (0, 0, 0), 2.0: (-10, 0, 8), 2.2: (0, 0, 0), 5.0: (0, 0, 0)}},
        'bras': {'rot': {0: (2, 0, 2), 2.5: (0, 0, 3), 5.0: (2, 0, 2)}},
        'queue1': {'rot': {0: (-6, 8, 0), 2.5: (-8, -8, 0), 5.0: (-6, 8, 0)}},
        'queue2': {'rot': {0: (6, -8, 0), 2.5: (6, 10, 0), 5.0: (6, -8, 0)}},
        'queue3': {'rot': {0: (10, -12, 0), 2.5: (10, 14, 0), 5.0: (10, -12, 0)}},
    })
    # rugissement (quand il prend une cible) : tete en arriere, gueule grande ouverte, bras ecartes
    A['cri'] = a(1.4, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.35: (14, 0, 0), 1.0: (12, 0, 0), 1.4: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.35: (10, 0, 0), 1.0: (8, 0, 0), 1.4: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.35: (18, 0, 0), 0.7: (16, 6, 0), 1.0: (16, -6, 0), 1.4: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.35: (-40, 0, 0), 1.0: (-38, 0, 0), 1.4: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.35: (10, 0, 30), 1.0: (10, 0, 28), 1.4: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 0.35: (30, 0, -25), 1.0: (30, 0, -25), 1.4: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.35: (-30, 0, 0), 1.0: (-26, 0, 0), 1.4: (0, 0, 0)}},
    })
    # tir a l'arc (Archere de l'Aube) : bras gauche tendu vers la cible, arc vertical, la main droite tire la corde
    # jusqu'a la joue, lacher a 0,7 s (la fleche part a ce moment-la, voir FelinEntity.Tireur)
    BL, AL = (76, 0, 8), (-34, 0, 0)          # bras gauche horizontal et droit (repos : bras 14, avant-bras 34)
    ARC = (-90 + felin.ARC_REDRESSE, 0, 0)     # l'arc reste vertical quand le bras se leve
    BR, AR = (85, 45, 0), (95, 0, 0)
    A['tir_arc'] = a(1.3, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.3: (4, -30, 0), 0.7: (4, -30, 0), 0.75: (8, -30, 0), 1.3: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (-4, 30, 0), 0.7: (-4, 30, 0), 1.3: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.3: BL, 0.7: BL, 0.75: (BL[0] + 6, 0, BL[2]), 1.0: BL, 1.3: (0, 0, 0)},
                 'rot_r': {0: (0, 0, 0), 0.3: (60, -10, -20), 0.6: BR, 0.7: BR, 0.75: (BR[0] - 10, BR[1] - 20, BR[2] - 20), 1.3: (0, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0), 0.3: AL, 1.0: AL, 1.3: (0, 0, 0)},
                   'rot_r': {0: (0, 0, 0), 0.3: (20, 0, 0), 0.6: AR, 0.7: AR, 0.75: (10, 0, 0), 1.3: (0, 0, 0)}},
        'arme_g': {'rot': {0: (0, 0, 0), 0.3: ARC, 1.0: ARC, 1.3: (0, 0, 0)}},
    })
    # coup de sabre : degaine haut au-dessus de l'epaule, taille en diagonale, garde basse
    A['attack_sabre'] = a(0.8, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.25: (-8, 30, 0), 0.45: (14, -34, 0), 0.8: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.25: (30, 0, 20), 0.45: (20, 0, 30), 0.8: (0, 0, 0)},
                 'rot_r': {0: (0, 0, 0), 0.25: (160, 30, 30), 0.45: (60, -40, -10), 0.6: (50, -40, -10), 0.8: (0, 0, 0)}},
        'avbras': {'rot_r': {0: (0, 0, 0), 0.25: (-40, 0, 0), 0.45: (-6, 0, 0), 0.8: (0, 0, 0)}, 'rot': {0: (0, 0, 0)}},
        'arme': {'rot': {0: (0, 0, 0), 0.25: (40, 0, 0), 0.45: (-20, 0, 0), 0.8: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.25: (-6, -20, 0), 0.45: (6, 20, 0), 0.8: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (-30, 0, 0), 0.6: (0, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 0.45: (-24, 0, 0), 0.8: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.45: (20, 0, 0), 0.8: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.45: (-20, 30, 0), 0.8: (0, 0, 0)}},
    })
    if rang in felin.DEGAINE:
        # garde : le repos du combat, arme en main
        import copy
        A['garde'] = copy.deepcopy(A['idle'])
        for nom, an in A.items():
            tenue = nom in EN_MAIN or nom.startswith('attack')
            _echelle(an, 'arme', 1.0 if tenue else 0.001)
            _echelle(an, 'fourreau', 0.001 if tenue else 1.0)
    return A


def _echelle(an, os_, v):
    an['bones'].setdefault(os_, {})['scale'] = {'0.00': {'vector': [v, v, v]}}


def main():
    A = chemins.ASSETS
    dt = os.path.join(A, 'textures/entities/felins')
    os.makedirs(dt, exist_ok=True)
    for rang in felin.CLASSES:
        cour = felin.RANGS[rang][0]
        m = felin.build(rang)
        MF.MOTIF['type'] = felin.motif_de(rang)
        nom = 'felin_' + rang
        W, H, pl = dense2.pack(m)
        glow = None
        for i, p in enumerate(MF.ONYX if cour == 'onyx' else MF.ALBATRE):
            MF.variante(cour, p)
            img, gl = texture.paint(m, W, H, pl)
            Image.fromarray(img, 'RGBA').save(os.path.join(dt, '%s_%d.png' % (nom, i)), optimize=True)
            if glow is None:
                glow = gl
        Image.fromarray(glow, 'RGBA').save(os.path.join(dt, '%s_glow.png' % nom), optimize=True)
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=(5, 5))
        print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    anims.export(animations(), os.path.join(A, 'animations/felin_cour.animation.json'))
    anims.export(animations('onyx_chevalier'), os.path.join(A, 'animations/felin_degaine.animation.json'))


if __name__ == '__main__':
    main()
