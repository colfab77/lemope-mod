"""Fabrique le clan des kobolds et leurs smilodons : modeles, textures (4 pelages), calques lumineux, animations.

    python3 outils/kobolds/fabriquer.py        (depuis la racine du depot)

Kobolds : un modele par rang, 4 pelages (loup, neige, roux, suie) + un calque lumineux.
Smilodon : trois modeles qui partagent la texture (sauvage, selle, harnais de guerre + sacoches),
4 robes (fauve, givre, blanc, suie) + leurs calques lumineux.
"""
import os
import copy
from PIL import Image
import chemins
import matieres_kobolds as MK
import texture
import geo
import anims
import dense2
import kobold
import smilodon
import smilodon_feroce
import anim_kobold
import anim_smilodon

dense2.FIN.update({'c_mane': 3, 'c_mane_tuft': 4, 'f_ear_h': 5, 'c_ear': 5})


def tailler(full, partiel):
    """Copie du modele complet ou chaque os garde seulement les cubes du modele partiel (meme texture)."""
    m = copy.deepcopy(full)
    noms = {b.name: b for b in partiel.bones}
    m.bones = [b for b in m.bones if b.name in noms]
    for b in m.bones:
        b.cubes = b.cubes[:len(noms[b.name].cubes)]
    m.by_name = {b.name: b for b in m.bones}
    return m


def main():
    A = chemins.ASSETS
    dt = os.path.join(A, 'textures/entities/kobolds')
    os.makedirs(dt, exist_ok=True)
    for rang in kobold.CLASSES:
        m = kobold.build(rang)
        nom = 'kobold_' + rang
        W, H, pl = dense2.pack(m)
        glow = None
        for i, p in enumerate(MK.ORDRE):
            MK.variante(p)
            img, gl = texture.paint(m, W, H, pl)
            Image.fromarray(img, 'RGBA').save(os.path.join(dt, '%s_%d.png' % (nom, i)), optimize=True)
            glow = glow if glow is not None else gl
        Image.fromarray(glow, 'RGBA').save(os.path.join(dt, '%s_glow.png' % nom), optimize=True)
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=(4, 4))
        print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    anims.export(anim_kobold.build(), os.path.join(A, 'animations/kobold_clan.animation.json'))

    full = smilodon.build(2)
    W, H, pl = dense2.pack(full, D=2)
    for i, r in enumerate(MK.ORDRE_SMILODON):
        MK.variante_smilodon(r)
        img, gl = texture.paint(full, W, H, pl)
        Image.fromarray(img, 'RGBA').save(os.path.join(dt, 'smilodon_kobold_%d.png' % i), optimize=True)
        Image.fromarray(gl, 'RGBA').save(os.path.join(dt, 'smilodon_kobold_%d_glow.png' % i), optimize=True)
    for suffixe, niv in (('', 0), ('_selle', 1), ('_selle_coffre', 2)):
        geo.export_geo(tailler(full, smilodon.build(niv)), W, H, os.path.join(A, 'geo/smilodon_kobold%s.geo.json' % suffixe), bounds=(6, 5))
    anims.export(anim_smilodon.build(), os.path.join(A, 'animations/smilodon_kobold.animation.json'))
    # smilodon feroce (deuxieme version, plus bestiale : les deux restent en jeu)
    full = smilodon_feroce.build(2)
    W, H, pl = dense2.pack(full, D=2)
    for i, r in enumerate(MK.ORDRE_FEROCE):
        MK.variante_smilodon(r, feroce=True)
        img, gl = texture.paint(full, W, H, pl)
        Image.fromarray(img, 'RGBA').save(os.path.join(dt, 'smilodon_feroce_%d.png' % i), optimize=True)
        Image.fromarray(gl, 'RGBA').save(os.path.join(dt, 'smilodon_feroce_%d_glow.png' % i), optimize=True)
    for suffixe, niv in (('', 0), ('_selle', 1), ('_selle_coffre', 2)):
        geo.export_geo(tailler(full, smilodon_feroce.build(niv)), W, H, os.path.join(A, 'geo/smilodon_feroce%s.geo.json' % suffixe), bounds=(6, 5))
    anims.export(anim_smilodon.build_feroce(), os.path.join(A, 'animations/smilodon_feroce.animation.json'))
    print('smilodon feroce : %d os, %d cubes, texture %dx%d' % (len(full.bones), sum(len(b.cubes) for b in full.bones), W, H))
    print('smilodon : %d os, %d cubes, texture %dx%d' % (len(full.bones), sum(len(b.cubes) for b in full.bones), W, H))


if __name__ == '__main__':
    main()
