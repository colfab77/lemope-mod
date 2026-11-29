"""Fabrique les nouveaux modeles (Empereur, T-Rex, papillons geants, Reine tortue) : geo, textures, animations, apercus.

    python3 outils/modeles_v3/fabriquer.py                      (depuis la racine du depot)
    python3 outils/modeles_v3/fabriquer.py --apercus DOSSIER
    python3 outils/modeles_v3/fabriquer.py empereur              (un seul)
"""
import os
import sys
import commun
import matieres  # noqa: F401
from PIL import Image
import texture
import geo
import anims

A = commun.ASSETS


def ecrire(nom, m, bornes):
    W, H, plist = texture.pack(m)
    img, glow = texture.paint(m, W, H, plist)
    Image.fromarray(img, 'RGBA').save(os.path.join(A, 'textures/entities/%s.png' % nom))
    Image.fromarray(glow, 'RGBA').save(os.path.join(A, 'textures/entities/%s_glow.png' % nom))
    geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=bornes)
    print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    return img, glow


def ecrire_anims(nom, An):
    anims.export(An, os.path.join(A, 'animations/%s.animation.json' % nom))


def empereur(dossier):
    import empereur as mod
    import anim_empereur
    m = mod.build()
    img, glow = ecrire('empereur_squelettes', m, (4, 5))
    An = anim_empereur.build()
    ecrire_anims('empereur_squelettes', An)
    if dossier:
        import apercus
        apercus.comparaison('empereur', m, img, glow, 'empereur_des_squelettes', 'texture_empereur_des_squelettes.png',
                            ("Ancien Empereur", "Nouveau : l'Empereur des Squelettes"), dossier)
        apercus.planche('empereur', m, img, glow, An, [
            ('cast', 0.7, "Sentence de l'Empereur"), ('lances', 0.9, "Lances d'os"), ('summon', 0.8, 'Garde royale'),
            ('royaume', 1.5, 'Royaume des morts'), ('attack', 0.35, 'Coup de sceptre'), ('death', 3.0, 'Mort')], dossier)
        apercus.grand('empereur', m, img, glow, dossier)


def trex(dossier):
    import trex as mod
    import anim_trex
    m = mod.build()
    img, glow = ecrire('trex_squelettes', m, (8, 6))
    An = anim_trex.build()
    ecrire_anims('trex_squelettes', An)
    if dossier:
        import apercus
        apercus.comparaison('trex', m, img, glow, 'trex_squelettique', 'texturetrex_squelletique.png',
                            ('Ancien T-Rex', 'Nouveau : le T-Rex Squelettique'), dossier,
                            vues=(('face', 20, 8), ('trois_quarts', 55, 14), ('profil', 90, 5)))
        apercus.planche('trex', m, img, glow, An, [
            ('roar', 1.0, 'Rugissement'), ('charge', 0.3, 'Charge'), ('attack', 0.35, 'Morsure (ouverte)'),
            ('walk', 0.35, 'Marche'), ('idle', 0, 'Repos'), ('death', 3.0, 'Mort')], dossier, yaw=60)
        apercus.grand('trex', m, img, glow, dossier, yaw=50)


QUOI = {'empereur': empereur, 'trex': trex}


def main():
    dossier = sys.argv[sys.argv.index('--apercus') + 1] if '--apercus' in sys.argv else None
    noms = [a for a in sys.argv[1:] if a in QUOI] or list(QUOI)
    for n in noms:
        QUOI[n](dossier)


if __name__ == '__main__':
    main()
