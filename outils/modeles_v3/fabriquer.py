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


ANCIENS_PAPILLONS = {'bleu': 'texture_papillon_geant_bleu', 'vert': 'texture_papillon_geant_vert', 'violet': 'texture_papillon_geant_violet',
                     'noir': 'texture_papillon_geant_noir', 'boss': 'texture_papillon_geant_boss'}
NOMS_PAPILLONS = {'bleu': 'le Morpho de givre', 'vert': 'la Luna des prairies', 'violet': 'le Paon arcanique', 'noir': 'le Sphinx de la nuit',
                  'boss': 'la Reine des ailes'}


def papillons(dossier):
    import papillon as mod
    import anim_papillon
    An = anim_papillon.build()
    ecrire_anims('papillon_geant_v2', An)
    for e in mod.VARIANTES:
        for selle in ((False, True) if e != 'boss' else (False,)):
            nom = 'papillon_%s%s' % (e, '_selle' if selle else '')
            m = mod.build(e, selle)
            img, glow = ecrire(nom, m, (6, 3))
            if dossier and not selle:
                import apercus
                apercus.comparaison(nom, m, img, glow, 'papillon_geant', ANCIENS_PAPILLONS[e] + '.png',
                                    ('Ancien papillon ' + e, 'Nouveau : ' + NOMS_PAPILLONS[e]), dossier,
                                    vues=(('dessus', 25, 55), ('trois_quarts', 40, 25)))
                apercus.planche(nom, m, img, glow, An, [
                    ('idle', 0.0, 'Ailes levees'), ('idle', 0.6, 'Ailes baissees'), ('walk', 0.15, 'Vol'),
                    ('attack', 0.3, 'Attaque'), ('pouvoir', 0.5, 'Pouvoir (touche R)'), ('death', 2.0, 'Mort')], dossier,
                    yaw=35, pitch=30, suffixe='poses')
                apercus.grand(nom, m, img, glow, dossier, yaw=30, pitch=35, taille=(1400, 1000))
            if dossier and selle:
                import apercus
                apercus.grand(nom, m, img, glow, dossier, yaw=150, pitch=35, taille=(1400, 1000))


def tortues(dossier):
    import tortue as mod
    import anim_tortue
    An = anim_tortue.build()
    ecrire_anims('reine_tortue', An)
    for v, ancien, titre in (('reine', 'texture_tortue_reine.png', 'Ancienne Reine tortue'),
                             ('robe', 'texture_tortue_reine_with_dress.png', 'Ancienne Reine tortue (robe)')):
        nom = 'reine_tortue' + ('_robe' if v == 'robe' else '')
        m = mod.build(v)
        img, glow = ecrire(nom, m, (3, 3))
        if dossier:
            import apercus
            import ancien_java
            vieux = ancien_java.ecrire_geo(v)
            apercus.comparaison(nom, m, img, glow, vieux, ancien, (titre, 'Nouvelle : la Reine des Tortues'), dossier)
            apercus.planche(nom, m, img, glow, An, [('idle', 0, 'Repos'), ('walk', 0.3, 'Marche'), ('attack', 0.35, 'Coup de sceptre'),
                                                    ('sneak', 0, 'Cachee dans sa carapace'), ('death', 2.0, 'Mort')], dossier, suffixe='poses')
            apercus.grand(nom, m, img, glow, dossier)


def bonus(dossier):
    import bonus as mod
    import anim_bonus
    for nom, geo_nom, anims_nom, An, ancien in (
            ('igrogne', 'igrogne_v2', 'igrogne_v2', anim_bonus.igrogne(), ('igrogne', 'texture_igrogne.png')),
            ('beezdardar', 'beezdardar_v2', 'beezdardar_v2', anim_bonus.beezdardar(), ('beezdardar', 'texture_beezdardar.png')),
            ('mouton', 'mouton_verdoyant_v2', 'mouton_verdoyant_v2', anim_bonus.mouton(), ('MoutonVerdoyantRenderer.java', 'texture_mouton_verdoyant.png')),
            ('mouton_tondu', 'mouton_verdoyant_v2_tondu', 'mouton_verdoyant_v2', None, ('MoutonverdoyantTonduRenderer.java', 'texture_mouton_verdoyant_tondu.png'))):
        m = mod.build(nom)
        img, glow = ecrire(geo_nom, m, (3, 3))
        if An is not None:
            ecrire_anims(anims_nom, An)
        if dossier:
            import apercus
            vieux = ancien[0]
            if vieux.endswith('.java'):
                import ancien_java
                vieux = ancien_java.charger(os.path.join(commun.RACINE, 'src/main/java/net/mcreator/lemopemod/entity/renderer', vieux))
            apercus.comparaison(nom, m, img, glow, vieux, ancien[1], ('Ancien : ' + nom, 'Nouveau : ' + nom), dossier,
                                vues=(('trois_quarts', 35, 15),))
            apercus.grand(nom, m, img, glow, dossier, yaw=35, pitch=15, taille=(1000, 1000))


# L'Empereur, la Reine tortue, l'Igrogne, le Beezdardar et le Mouton sont maintenant des V2 fideles
# aux modeles du joueur : voir v2.py. Leurs anciennes versions « nouveau design » restent ici pour memoire
# (python3 fabriquer.py empereur --ancien-design) mais ne sont plus fabriquees par defaut.
QUOI = {'trex': trex, 'papillons': papillons}
ANCIEN_DESIGN = {'empereur': empereur, 'tortues': tortues, 'bonus': bonus}


def main():
    dossier = sys.argv[sys.argv.index('--apercus') + 1] if '--apercus' in sys.argv else None
    if '--ancien-design' in sys.argv:
        for n in [a for a in sys.argv[1:] if a in ANCIEN_DESIGN]:
            ANCIEN_DESIGN[n](dossier)
        return
    noms = [a for a in sys.argv[1:] if a in QUOI] or list(QUOI)
    for n in noms:
        QUOI[n](dossier)


if __name__ == '__main__':
    main()
