"""Fabrique le Belbe (7 pelages), le Belbe de la tortue lanciere, le chevalier et le char squelettiques.

    python3 outils/belbe/fabriquer.py                       (depuis la racine du depot)
    python3 outils/belbe/fabriquer.py --apercus DOSSIER
"""
import os
import sys
import commun
import peinture_belbe as pb
from PIL import Image
import texture
import geo
import anims
import belbe
import cavaliers
import char


def sortir(nom, m, W, H, plist, pelages, bornes, A, dossier_tex='textures/entities/belbe', suffixe=''):
    a = commun.ASSETS
    os.makedirs(os.path.join(a, dossier_tex), exist_ok=True)
    imgs = {}
    for k, pel in enumerate(pelages):
        pb.set_pelage(pel)
        img, glow = texture.paint(m, W, H, plist)
        imgs[pel] = (img, glow)
        Image.fromarray(img, 'RGBA').save(os.path.join(a, dossier_tex, '%s_%d.png' % (nom, k)))
        Image.fromarray(glow, 'RGBA').save(os.path.join(a, dossier_tex, '%s_%d_glow.png' % (nom, k)))
    geo.export_geo(m, W, H, os.path.join(a, 'geo/%s.geo.json' % nom), bounds=bornes)
    anims.export(A, os.path.join(a, 'animations/%s.animation.json' % nom))
    print('%s : %d os, %d cubes, texture %dx%d, %d pelages' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H, len(pelages)))
    return imgs


def modele_belbe():
    m = geo.Model('belbe')
    m.bone('root', None, [0, 0, 0])
    belbe.belbe(m, 'root')
    return m


def modele_lancier():
    m = geo.Model('belbe_tortue_lancier')
    m.bone('root', None, [0, 0, 0])
    belbe.belbe(m, 'root', selle='fixe', coffres=False)
    cavaliers.tortue(m, 'corps')
    return m


def modele_chevalier():
    m = geo.Model('chevalier_squelettique')
    m.bone('root', None, [0, 0, 0])
    belbe.belbe(m, 'root', selle='fixe', coffres=False)
    cavaliers.chevalier(m, 'corps')
    return m


def main():
    dossier = sys.argv[sys.argv.index('--apercus') + 1] if '--apercus' in sys.argv else None
    if dossier:
        import apercus
    m = modele_belbe()
    W, H, plist = texture.pack(m, 256)
    imgs = sortir('belbe', m, W, H, plist, pb.ORDRE, (4, 3), belbe.animations())
    if dossier:
        apercus.belbe(m, imgs, belbe.animations(), dossier)
    m = modele_lancier()
    W, H, plist = texture.pack(m, 256)
    A = cavaliers.fusionner(belbe.animations(), cavaliers.anim_tortue())
    imgs = sortir('belbe_tortue_lancier', m, W, H, plist, pb.ORDRE[:6], (4, 4), A)
    if dossier:
        apercus.cavalier('lancier', m, imgs, A, dossier)
    m = modele_chevalier()
    W, H, plist = texture.pack(m, 256)
    A = cavaliers.fusionner(belbe.animations(), cavaliers.anim_chevalier())
    imgs = sortir('chevalier_squelettique', m, W, H, plist, ['os'], (4, 4), A)
    if dossier:
        apercus.cavalier('chevalier', m, imgs, A, dossier)
    # le char squelettique remplace l'ancien modele (memes noms de fichiers)
    m = char.build()
    W, H, plist = texture.pack(m, 512)
    pb.set_pelage('os')
    img, glow = texture.paint(m, W, H, plist)
    a = commun.ASSETS
    Image.fromarray(img, 'RGBA').save(os.path.join(a, 'textures/entities/texture_char_squelettique.png'))
    A = char.animations()
    geo.export_geo(m, W, H, os.path.join(a, 'geo/char_squelettique.geo.json'), bounds=(10, 5))
    anims.export(A, os.path.join(a, 'animations/char_squelettique.animation.json'))
    print('char_squelettique : %d os, %d cubes, texture %dx%d' % (len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    if dossier:
        apercus.char(m, img, glow, A, dossier)


if __name__ == '__main__':
    main()
