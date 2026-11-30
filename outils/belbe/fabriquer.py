"""Fabrique le Belbe (oiseau coureur), ses cavaliers, et les Wylkroms (quadrupedes) avec leur chevalier, leur tortue et leur char.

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
import oiseau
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


ORDRE_B = ['ancien', 'vert', 'rouge', 'dore', 'nuit', 'blanc', 'os', 'bleu']      # Belbe : 0 = pelage d'origine (lavande et orange)
ORDRE_W = ['bleu', 'vert', 'rouge', 'dore', 'nuit', 'blanc', 'os', 'ancien']       # Wylkroms : 7 = pelage historique du Belbe
TEX_B, TEX_W = 'textures/entities/belbe', 'textures/entities/wylkroms'


def decaler_z(m, dz):
    """Avance tout le modele de dz pixels (la selle de l'oiseau est ainsi centree sur l'entite, la ou le cavalier est pose)."""
    for b in m.bones:
        b.pivot[2] += dz
        for c in b.cubes:
            c.origin[2] += dz
            if c.pivot is not None:
                c.pivot[2] += dz


def modele(nom, fabrique, dz=0.0):
    m = geo.Model(nom)
    m.bone('root', None, [0, 0, 0])
    fabrique(m)
    if dz:
        decaler_z(m, dz)
    return m


def oiseau_selle(m):
    oiseau.oiseau(m, 'root')


def oiseau_lancier(m):
    oiseau.oiseau(m, 'root', selle='fixe', coffres=False)
    cavaliers.tortue_guerriere(m)


def oiseau_chevalier(m):
    oiseau.oiseau(m, 'root', selle='fixe', coffres=False)
    cavaliers.chevalier(cavaliers.ModelDy(m, oiseau.SIEGE_Y - 21.0, oiseau.SIEGE_Z - 0.4), 'corps')
    cavaliers.barde_oiseau(m)


def wylkroms(m):
    belbe.belbe(m, 'root')


def wylkroms_lancier(m):
    belbe.belbe(m, 'root', selle='fixe', coffres=False)
    cavaliers.tortue(m, 'corps')


def wylkroms_chevalier(m):
    belbe.belbe(m, 'root', selle='fixe', coffres=False)
    cavaliers.chevalier(m, 'corps')
    cavaliers.barde_wylkroms(m)


def produire(nom, fabrique, pelages, dossier_tex, anims_, bornes, dossier_apercu, apercu, dz=0.0, taille=256):
    m = modele(nom, fabrique, dz)
    W, H, plist = texture.pack(m, taille)
    imgs = sortir(nom, m, W, H, plist, pelages, bornes, anims_, dossier_tex)
    if dossier_apercu:
        if apercu == 'belbe':
            apercus.belbe(m, imgs, anims_, dossier_apercu, prefixe=nom)
        else:
            apercus.cavalier(nom, m, imgs, anims_, dossier_apercu)


def main():
    global apercus
    dossier = sys.argv[sys.argv.index('--apercus') + 1] if '--apercus' in sys.argv else None
    if dossier:
        import apercus
    # ---- le Belbe bleu (oiseau) et ses variantes
    produire('belbe', oiseau_selle, ORDRE_B, TEX_B, oiseau.animations(), (4, 3), dossier, 'belbe', dz=-oiseau.SIEGE_Z)
    produire('belbe_tortue_lancier', oiseau_lancier, ORDRE_B, TEX_B,
             cavaliers.fusionner(oiseau.animations(), cavaliers.anim_tortue()), (4, 4), dossier, 'cav', dz=-oiseau.SIEGE_Z)
    produire('chevalier_squelettique', oiseau_chevalier, ['os'], TEX_B,
             cavaliers.fusionner(oiseau.animations(), cavaliers.anim_chevalier()), (4, 4), dossier, 'cav', dz=-oiseau.SIEGE_Z)
    # ---- le Wylkroms (reptile quadrupede) et ses variantes
    produire('wylkroms', wylkroms, ORDRE_W, TEX_W, belbe.animations(), (4, 3), dossier, 'belbe')
    produire('wylkroms_tortue_lancier', wylkroms_lancier, ORDRE_W, TEX_W,
             cavaliers.fusionner(belbe.animations(), cavaliers.anim_tortue()), (4, 4), dossier, 'cav')
    produire('chevalier_wylkroms', wylkroms_chevalier, ['os'], TEX_W,
             cavaliers.fusionner(belbe.animations(), cavaliers.anim_chevalier()), (4, 4), dossier, 'cav')
    # ---- le char de Wylkroms (le char squelettique d'origine reste intact)
    m = char.build()
    W, H, plist = texture.pack(m, 512)
    pb.set_pelage('os')
    img, glow = texture.paint(m, W, H, plist)
    a = commun.ASSETS
    Image.fromarray(img, 'RGBA').save(os.path.join(a, 'textures/entities/texture_char_wylkroms.png'))
    A = char.animations()
    geo.export_geo(m, W, H, os.path.join(a, 'geo/char_wylkroms.geo.json'), bounds=(10, 5))
    anims.export(A, os.path.join(a, 'animations/char_wylkroms.animation.json'))
    print('char_wylkroms : %d os, %d cubes, texture %dx%d' % (len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    if dossier:
        apercus.char(m, img, glow, A, dossier)


if __name__ == '__main__':
    main()
