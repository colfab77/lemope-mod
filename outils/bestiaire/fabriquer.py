"""Fabrique le bestiaire : modeles, textures (et lueurs), animations, icones d'objets.

    python3 outils/bestiaire/fabriquer.py [nom...]     (depuis la racine du depot ; sans nom : tout)

Un fichier geo par silhouette ; les robes partagent le modele et changent de texture. Rendu en jeu : bestiaire/BestiaireRendu.java.
"""
import multiprocessing
import os
import sys
from PIL import Image
import chemins_bestiaire
import anims
import dense2
import geo
import peintre
import anim_bestiaire as AB
import fenrir
import decharne
import taureau
import golem
import araignee
import hippocampe
import flakes
import icones_bestiaire

A = chemins_bestiaire.ASSETS


def liste():
    """nom du modele -> (fonction du modele, densite, {texture: palette}, bornes)"""
    G = golem
    return {
        'fenrir': (fenrir.build, 1, {'fenrir': fenrir.PAL}, (9, 7)),
        'decharne': (decharne.build, 1, {'decharne': decharne.PAL}, (6, 8)),
        'taureau_celeste': (taureau.build, 1, {'taureau_celeste': taureau.PAL}, (12, 9)),
        'golem_ancien': (G.build, 1, {'golem_ancien': G.PIERRE, 'golem_ancien_dort': G.eteint(G.PIERRE)}, (8, 10)),
        'golem_ancien_sable': (lambda: G.build(True), 1, {'golem_ancien_sable': G.SABLE, 'golem_ancien_sable_dort': G.eteint(G.SABLE)}, (8, 10)),
        'matriarche': (lambda: araignee.build(True), 1, {'matriarche': araignee.NOIRE, 'matriarche_foret': araignee.FORET,
                                                         'matriarche_blanche': araignee.BLANCHE}, (9, 6)),
        'matriarche_oeuf': (araignee.oeuf, 2, {'matriarche_oeuf': araignee.NOIRE, 'matriarche_oeuf_foret': araignee.FORET,
                                               'matriarche_oeuf_blanche': araignee.BLANCHE}, (3, 3)),
        'hippocampe': (hippocampe.build, 2, {'hippocampe': hippocampe.BASE, 'hippocampe_abysse': hippocampe.ABYSSE,
                                             'hippocampe_nacre': hippocampe.NACRE}, (6, 7)),
        'flake_cueilleur': (flakes.cueilleur, 3, {'flake_cueilleur': flakes.PAL, 'flake_cueilleur_roux': flakes.ROUX}, (2, 2)),
        'flake_semeur': (flakes.semeur, 3, {'flake_semeur': flakes.PAL, 'flake_semeur_roux': flakes.ROUX}, (2, 2)),
        'flake_chef': (flakes.chef, 3, {'flake_chef': flakes.PAL}, (3, 3)),
    }


def animations():
    m = AB.araignee()
    m.update({'oeuf': AB.oeuf()['idle'], 'eclosion': AB.oeuf()['eclosion']})
    return {'fenrir': AB.fenrir(), 'decharne': AB.decharne(), 'taureau_celeste': AB.taureau(), 'golem_ancien': AB.golem(), 'matriarche': m,
            'hippocampe': AB.hippocampe(), 'flake': AB.flake(), 'flake_chef': AB.flake_chef()}


def un(nom):
    f, D, textures, bornes = liste()[nom]
    m = f()
    W, H, pl = dense2.pack(m, W=512 if D < 3 else 256, D=D)
    for tex, pal in textures.items():
        img, gl = peintre.peindre(m, W, H, pl, pal, D)
        for suf, im in (('', img), ('_glow', gl)):
            Image.fromarray(im, 'RGBA').save(os.path.join(A, 'textures/entities/texture_%s%s.png' % (tex, suf)), optimize=True)
    geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=bornes)
    return '%-20s %3d os %4d cubes  texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H)


def main():
    noms = sys.argv[1:] or list(liste())
    with multiprocessing.Pool(min(4, len(noms))) as pool:
        for ligne in pool.imap(un, noms, 1):
            print(ligne)
    for nom, an in animations().items():
        anims.export(an, os.path.join(A, 'animations/%s.animation.json' % nom))
    icones_bestiaire.fabriquer(A)


if __name__ == '__main__':
    main()
