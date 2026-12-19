"""Fabrique les betes du Grand Nord (et l'hippo des sables) : modeles, textures, animations.

    python3 outils/grand_nord/fabriquer.py [--apercus DOSSIER]     (depuis la racine du depot)

Les fichiers gardent les noms des anciens mobs MCreator (le code Java les trouve sans changement),
sauf le Volf (texture a lui) et l'abominotouffe tondu (modele a lui).
"""
import os
import sys
from PIL import Image
import nord
import matieres_nord as MN
import dense2
import texture
import geo
import anims
import pingouins
import loups
import abominotouffe
import hippo
import anim_nord as N

A = nord.ASSETS
#  (fichier geo, modele, [(texture, robe)], fichier animation, animations, bornes)
def liste():
    q = N.quadrupede
    return [
        ('pinguin', pingouins.build(), [('texture_pinguin', 'pingouin')], 'pinguin', N.pingouin(), (2, 2)),
        ('pinguin_bebe', pingouins.build(True), [('texture_bebe_pinguin', 'pingouin_bebe')], 'pinguin_bebe', N.pingouin(True), (1, 1)),
        ('loup_licorn', loups.build(), [('texture_loup_licorn', 'loup_licorne')], 'loup_licorn', q(), (4, 3)),
        ('volf', loups.build(True), [('texture_volf', 'volf')], 'volf', N.volf(), (6, 4)),
        ('abominotouffe', abominotouffe.build('laine'), [('texture_abominotouffea', 'abominotouffe')], 'abominotouffe', q(manger=True, lourd=True), (4, 3)),
        ('abominotouffe_tondu', abominotouffe.build('tondu'), [('texture_abominotouffeb', 'abominotouffe_tondu')], None, None, (4, 3)),
        ('abominotouffepet', abominotouffe.build('petit'), [('texture_abominotouffepet', 'abominotouffe')], 'abominotouffepet', q(manger=True), (2, 2)),
        ('hippodesable', hippo.build(), [('texture_hippodesable', 'hippo')], 'hippodesable', q(dodo=True, lourd=True), (4, 3)),
    ]


def main():
    for nom, m, textures, nom_anim, an, bornes in liste():
        W, H, pl = dense2.pack(m, D=2)
        for tex, robe in textures:
            MN.variante(robe)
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
    P, B = N.pingouin(), N.pingouin(True)
    m, b = pingouins.build(), pingouins.build(True)
    voir.planche(d, 'nord_pingouins', [
        ('Pingouin', m, 'pingouin', None, 30, -5), ('profil', m, 'pingouin', None, 90, -3),
        ('bec ouvert en 4', m, 'pingouin', pose(P['attack'], 0.3), 20, -5), ('toboggan', m, 'pingouin', pose(P['sprint'], 0), 60, -15),
        ('Bebe', b, 'pingouin_bebe', None, 30, -8), ('bebe maladroit', b, 'pingouin_bebe', pose(B['idle'], 2.9), 30, -5)], larg=380, haut=440)
    l, v = loups.build(), loups.build(True)
    voir.planche(d, 'nord_loups', [
        ('Loup licorne', l, 'loup_licorne', None, 35, -8), ('profil', l, 'loup_licorne', None, 90, -3),
        ('Volf (vole)', v, 'volf', pose(N.volf()['walk'], 0.3), 35, -20), ('Volf face', v, 'volf', None, 0, -10)], larg=520, haut=480)
    voir.planche(d, 'nord_abominotouffe', [
        ('Abominotouffe', abominotouffe.build('laine'), 'abominotouffe', None, 35, -8),
        ('tondue', abominotouffe.build('tondu'), 'abominotouffe_tondu', None, 35, -8),
        ('petit', abominotouffe.build('petit'), 'abominotouffe', None, 35, -8)], larg=520, haut=460)
    h = hippo.build()
    voir.planche(d, 'nord_hippo', [
        ('Hippo des sables', h, 'hippo', None, 35, -10), ('face', h, 'hippo', None, 0, -5),
        ('gueule ouverte', h, 'hippo', pose(N.quadrupede()['attack'], 0.3), 35, -10)], larg=520, haut=460)


if __name__ == '__main__':
    main()
