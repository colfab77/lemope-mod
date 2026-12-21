"""Fabrique les betes du Grand Nord (et l'hippo des sables) : modeles, textures, animations.

    python3 outils/grand_nord/fabriquer.py [--apercus DOSSIER]     (depuis la racine du depot)

Les fichiers gardent les noms des anciens mobs MCreator (le code Java les trouve sans changement),
sauf le Volf (texture a lui) et l'abominotouffe tondue (modele a lui).
Retours du 21 decembre : l'abominotouffe d'origine (MCreator) revient telle quelle (agrandie dans son rendu) ;
la version 3 devient le Yack (yack.py) ; hippo v2 anguleux et enorme ; loups plus gros avec 5 robes.
"""
import os
import sys
from PIL import Image
import nord
import matieres_nord as MN
import simple  # noqa: F401  (yeux ronds s_oeil)
import dense2
import texture
import geo
import anims
import pingouin3
import pingouin4
import loups
import yack
import mini_yeti3
import hippo
import anim_nord as N

A = nord.ASSETS
SUFFIXES = ['', '_1', '_2', '_3', '_rare']   # robes des loups : 4 courantes + 1 rare (voir nord/Robes.java)


def robe(r):
    return lambda: MN.variante(r)


def liste():
    """(fichier geo, modele, [(texture, teinte)], fichier animation, animations, bornes)"""
    q = N.quadrupede
    return [
        ('pinguin', pingouin4.build(), [('texture_pinguin', pingouin3.teinte('pingouin3'))], 'pinguin', N.pingouin(), (3, 3)),
        ('pinguin_bebe', pingouin3.build(True), [('texture_bebe_pinguin', pingouin3.teinte('pingouin3_bebe'))], 'pinguin_bebe',
         N.pingouin(True), (1, 1)),
        ('loup_licorn', loups.build(), [('texture_loup_licorn' + SUFFIXES[i], loups.teinte(r)) for i, r in enumerate(loups.ROBES_LOUP)],
         'loup_licorn', q(), (5, 4)),
        ('volf', loups.build(True), [('texture_volf' + SUFFIXES[i], loups.teinte(r)) for i, r in enumerate(loups.ROBES_VOLF)],
         'volf', N.volf(), (8, 5)),
        ('yack', yack.build('laine'), [('yack', yack.teinte('abomino3'))], 'yack', q(manger=True, lourd=True), (6, 5)),
        ('yack_tondu', yack.build('tondu'), [('yack_tondu', yack.teinte('abomino3_tondu'))], None, None, (6, 5)),
        ('mini_yeti', mini_yeti3.build(), [('texture_mini_yeti', mini_yeti3.teinte)], 'mini_yeti', N.mini_yeti(), (2, 2)),
        ('hippodesable', hippo.build(), [('texture_hippodesable', robe('hippo'))], 'hippodesable', q(dodo=True, lourd=True), (7, 5)),
    ]


def main():
    for nom, m, textures, nom_anim, an, bornes in liste():
        W, H, pl = dense2.pack(m, D=2)
        for tex, teinte in textures:
            teinte()
            img, gl = texture.paint(m, W, H, pl)
            Image.fromarray(img, 'RGBA').save(os.path.join(A, 'textures/entities/%s.png' % tex), optimize=True)
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=bornes)
        if nom_anim:
            anims.export(an, os.path.join(A, 'animations/%s.animation.json' % nom_anim))
        haut = max(max(c.origin[1] + c.size[1] for c in b.cubes) for b in m.bones if b.cubes)
        print('%-20s %3d os %4d cubes  texture %dx%d  hauteur %.1f px' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H, haut))
    if '--apercus' in sys.argv:
        apercus(sys.argv[sys.argv.index('--apercus') + 1])


def apercus(d):
    import voir
    from anims import pose
    os.makedirs(d, exist_ok=True)
    for nom, m, textures, nom_anim, an, bornes in liste():
        t = textures[0][1]
        E = [(nom, m, t, None, 35, -8), ('face', m, t, None, 0, -4), ('profil', m, t, None, 90, -3)]
        if an and 'attack' in an:
            E.append(('attaque', m, t, pose(an['attack'], an['attack']['animation_length'] * 0.45), 35, -8))
        voir.planche2(d, 'nord_' + nom, E, larg=420, haut=460)


if __name__ == '__main__':
    main()
