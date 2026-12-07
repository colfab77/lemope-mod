"""Fabrique le clan des fennecs et leurs scorpions : modeles, textures (variantes), animations, icones.

    python3 outils/fennecs/fabriquer.py        (depuis la racine du depot)

Fennecs : un modele par metier, 12 textures (4 pelages x 3 tissus, indice = pelage * 3 + tissu, comme les rats)
et un calque lumineux. Animations : celles de la tribu des rats (memes noms d'os).
Scorpions : un modele nu (sauvage), un avec selle, un avec selle + sacoches et cage (GeckoLib ne cache pas
les os en jeu : le jeu choisit le fichier), 2 souches (0 = os, 1 = braise) + calques lumineux.
"""
import os
from PIL import Image
import commun
import matieres
import texture
import geo
import anims
import dense2
import fennec
import scorpion
import anim_scorpion
import anim_rat
import anim_fennec


def variantes():
    for p in matieres.ORDRE_PELAGES:
        for t in matieres.ORDRE_TISSUS:
            yield p, t


def main():
    A = commun.ASSETS
    dt = os.path.join(A, 'textures/entities/fennecs')
    os.makedirs(dt, exist_ok=True)
    for cl in fennec.CLASSES:
        m = fennec.build(cl)
        nom = 'fennec_' + cl
        W, H, pl = dense2.pack(m)
        matieres.carapace('braise' if cl == 'chef' else 'os')
        for i, (p, t) in enumerate(variantes()):
            matieres.variante(p, t)
            img, glow = texture.paint(m, W, H, pl)
            Image.fromarray(img, 'RGBA').save(os.path.join(dt, '%s_%d.png' % (nom, i)), optimize=True)
        Image.fromarray(glow, 'RGBA').save(os.path.join(dt, '%s_glow.png' % nom), optimize=True)
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=(4, 4))
        print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    anims.export(anim_fennec.build(), os.path.join(A, 'animations/fennec_tribu.animation.json'))
    ds = os.path.join(A, 'textures/entities/scorpion')
    os.makedirs(ds, exist_ok=True)
    full = scorpion.build(selle=2)
    W, H, pl = dense2.pack(full, D=2)
    for i, souche in enumerate(scorpion.SOUCHES):
        matieres.variante('sable', 'sang')
        matieres.carapace(souche)
        img, glow = texture.paint(full, W, H, pl)
        Image.fromarray(img, 'RGBA').save(os.path.join(ds, 'scorpion_fennec_%d.png' % i), optimize=True)
        Image.fromarray(glow, 'RGBA').save(os.path.join(ds, 'scorpion_fennec_%d_glow.png' % i), optimize=True)
    # les trois modeles partagent la texture : on enleve des os du modele complet
    import copy
    for suffixe, garde in (('', 0), ('_selle', 1), ('_selle_coffre', 2)):
        m = copy.deepcopy(full)
        if garde < 2:
            sel = m.by_name['selle']
            if garde == 0:
                m.bones = [b for b in m.bones if b.name != 'selle']
            else:
                sel.cubes = sel.cubes[:NB_SELLE[0]]
        geo.export_geo(m, W, H, os.path.join(A, 'geo/scorpion_fennec%s.geo.json' % suffixe), bounds=(6, 5))
    anims.export(anim_scorpion.build(), os.path.join(A, 'animations/scorpion_fennec.animation.json'))
    print('scorpion : %d os, %d cubes, texture %dx%d' % (len(full.bones), sum(len(b.cubes) for b in full.bones), W, H))
    import objets
    objets.faire(A)


NB_SELLE = [0]

if __name__ == '__main__':
    # nombre de cubes de la selle simple (avant les sacoches et la cage), mesure sur un modele a niveau 1
    s1 = scorpion.build(selle=1)
    NB_SELLE[0] = len(s1.by_name['selle'].cubes)
    main()


# ====================================================================== betes du desert (scarabee, gerboise, lezard, char, ver)
def _tailler(full, partiel):
    """Copie du modele complet ou chaque os garde seulement les cubes du modele partiel (meme texture pour toutes les configurations)."""
    import copy
    m = copy.deepcopy(full)
    noms = {b.name: b for b in partiel.bones}
    m.bones = [b for b in m.bones if b.name in noms]
    for b in m.bones:
        b.cubes = b.cubes[:len(noms[b.name].cubes)]
    m.by_name = {b.name: b for b in m.bones}
    return m


def postes_char(A, nom, mod):
    """Siege du pilote a gauche (_g) ou a droite (_d) : memes cubes deplaces, donc meme texture que le char au centre."""
    import char as ch
    for lettre, x0 in (('_g', -ch.SIEGE_COTE), ('_d', ch.SIEGE_COTE)):
        full = mod.build(2, x0)
        W, H, pl = dense2.pack(full, D=2)
        for suffixe, niv in (('', 1), ('_selle', 1), ('_selle_coffre', 2)):
            geo.export_geo(_tailler(full, mod.build(niv, x0)), W, H, os.path.join(A, 'geo/%s%s%s.geo.json' % (nom, suffixe, lettre)), bounds=(8, 8))


def desert():
    import desert as dz
    import anim_desert
    import scarabee, gerboise, lezard, char, ver
    A = commun.ASSETS
    dd = os.path.join(A, 'textures/entities/desert')
    os.makedirs(dd, exist_ok=True)

    def ecrire(nom, full, configs, skins, peindre, D=2, dossier=dd, bornes=(8, 8)):
        W, H, pl = dense2.pack(full, D=D)
        for i, s in enumerate(skins):
            peindre(s)
            img, glow = texture.paint(full, W, H, pl)
            Image.fromarray(img, 'RGBA').save(os.path.join(dossier, '%s_%d.png' % (nom, i)), optimize=True)
            Image.fromarray(glow, 'RGBA').save(os.path.join(dossier, '%s_%d_glow.png' % (nom, i)), optimize=True)
        for suffixe, partiel in configs:
            geo.export_geo(_tailler(full, partiel), W, H, os.path.join(A, 'geo/%s%s.geo.json' % (nom, suffixe)), bounds=bornes)
        print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(full.bones), sum(len(b.cubes) for b in full.bones), W, H))

    ecrire('scarabee_bat', scarabee.build(4), [('', scarabee.build(0)), ('_selle', scarabee.build(1)), ('_selle_coffre', scarabee.build(2)),
                                              ('_marchand', scarabee.build(3))],
           scarabee.SKINS, lambda s: dz.skin('scarabee', s))
    anims.export(anim_desert.scarabee(), os.path.join(A, 'animations/scarabee_bat.animation.json'))

    def pel(s):
        matieres.variante(s, 'sang')
        dz.skin('char', 'garance')
    ecrire('gerboise_course', gerboise.build(2), [('', gerboise.build(0)), ('_selle', gerboise.build(1)), ('_selle_coffre', gerboise.build(2))],
           gerboise.PELAGES, pel)
    anims.export(anim_desert.gerboise(), os.path.join(A, 'animations/gerboise_course.animation.json'))

    ecrire('lezard_collerette', lezard.build(1), [('', lezard.build(0)), ('_selle', lezard.build(1))], lezard.SKINS, lambda s: dz.skin('lezard', s))
    anims.export(anim_desert.lezard(), os.path.join(A, 'animations/lezard_collerette.animation.json'))

    ecrire('char_a_voile', char.build(2), [('', char.build(1)), ('_selle', char.build(1)), ('_selle_coffre', char.build(2))], char.SKINS,
           lambda s: dz.skin('char', s))
    anims.export(anim_desert.char(), os.path.join(A, 'animations/char_a_voile.animation.json'))
    import char_pirate
    ecrire('char_pirate', char_pirate.build(2), [('', char_pirate.build(1)), ('_selle', char_pirate.build(1)), ('_selle_coffre', char_pirate.build(2))],
           char_pirate.SKINS, lambda s: dz.skin('char_pirate', s))
    anims.export(anim_desert.char(), os.path.join(A, 'animations/char_pirate.animation.json'))
    postes_char(A, 'char_a_voile', char)
    postes_char(A, 'char_pirate', char_pirate)

    dv = os.path.join(A, 'textures/entities/ver')
    os.makedirs(dv, exist_ok=True)
    ecrire('ver_des_sables', ver.build(), [('', ver.build())], ver.SKINS, lambda s: dz.skin('ver', s), D=1, dossier=dv, bornes=(24, 20))
    anims.export(anim_desert.ver(), os.path.join(A, 'animations/ver_des_sables.animation.json'))


if __name__ == '__main__' and os.environ.get('DESERT', '1') == '1':
    desert()
