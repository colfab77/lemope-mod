"""Fabrique le clan porcin : modeles, textures, calques lumineux, animations.

    python3 outils/porcins/fabriquer.py        (depuis la racine du depot)
    python3 outils/porcins/fabriquer.py v2     (seulement la v2 : Hures, verrat monstre, mammouth de guerre)

Troupes : 6 rangs x 2 configurations ('' et '_b'), 4 pelages chacune (brun, gris, roux, suie).
Betes : sanglier de guerre, mastodonte, traineau de guerre ; 3 configurations chacune
(nom, nom_selle, nom_selle_coffre) sur une meme texture, 4 pelages / skins.
"""
import os
import copy
from PIL import Image
import outils_porcins
import matieres_porcins as MP
import texture
import geo
import anims
import dense2
import porcin
import sanglier
import mastodonte
import traineau
import anim_porcins
import hure
import verrat
import mammouth
import sys

A = outils_porcins.ASSETS
DT = os.path.join(A, 'textures/entities/porcins')


def _tailler(full, partiel):
    """Copie du modele complet ou chaque os garde seulement les cubes du modele partiel (meme texture)."""
    m = copy.deepcopy(full)
    noms = {b.name: b for b in partiel.bones}
    m.bones = [b for b in m.bones if b.name in noms]
    for b in m.bones:
        b.cubes = b.cubes[:len(noms[b.name].cubes)]
    m.by_name = {b.name: b for b in m.bones}
    return m


def troupes(module=porcin, prefixe='porcin_', pelages=MP.PORCINS, peindre=MP.variante):
    for rang in module.CLASSES:
        for conf in ('', '_b'):
            m = module.build(rang, conf)
            nom = prefixe + rang + conf
            W, H, pl = dense2.pack(m)
            glow = None
            for i, p in enumerate(pelages):
                peindre(p)
                img, gl = texture.paint(m, W, H, pl)
                Image.fromarray(img, 'RGBA').save(os.path.join(DT, '%s_%d.png' % (nom, i)), optimize=True)
                if glow is None:
                    glow = gl
            Image.fromarray(glow, 'RGBA').save(os.path.join(DT, '%s_glow.png' % nom), optimize=True)
            geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=(6, 6))
            print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    if module is porcin:
        anims.export(anim_porcins.troupes(), os.path.join(A, 'animations/porcin_clan.animation.json'))


def bete(nom, build, peintures, D=2, W=512, bornes=(10, 8)):
    full = build(2)
    W_, H, pl = dense2.pack(full, W=W, D=D)
    for i, peindre in enumerate(peintures):
        peindre()
        img, glow = texture.paint(full, W_, H, pl)
        Image.fromarray(img, 'RGBA').save(os.path.join(DT, '%s_%d.png' % (nom, i)), optimize=True)
        Image.fromarray(glow, 'RGBA').save(os.path.join(DT, '%s_%d_glow.png' % (nom, i)), optimize=True)
    for suffixe, n in (('', 0), ('_selle', 1), ('_selle_coffre', 2)):
        geo.export_geo(_tailler(full, build(n)), W_, H, os.path.join(A, 'geo/%s%s.geo.json' % (nom, suffixe)), bounds=bornes)
    print('%s : %d os, %d cubes, texture %dx%d' % (nom, len(full.bones), sum(len(b.cubes) for b in full.bones), W_, H))


def v2():
    """Les Hures (troupes monstrueuses), le verrat monstre, le mammouth de guerre a double defense."""
    troupes(hure, 'hure_', MP.LES_HURES, MP.hure)
    bete('verrat_monstre', verrat.build, [(lambda p: lambda: MP.hure(p))(p) for p in MP.LES_HURES], D=1, bornes=(10, 8))
    anims.export(anim_porcins.quadrupede(), os.path.join(A, 'animations/verrat_monstre.animation.json'))
    bete('mammouth_guerre', mammouth.build, [(lambda p: lambda: MP.laine_guerre(p))(p) for p in MP.LAINES], D=1, W=1024, bornes=(18, 16))
    anims.export(anim_porcins.quadrupede(lourd=True, trompe=True), os.path.join(A, 'animations/mammouth_guerre.animation.json'))


def main():
    os.makedirs(DT, exist_ok=True)
    if 'v2' in sys.argv[1:]:
        return v2()
    troupes()
    bete('sanglier_guerre', sanglier.build, [(lambda p: lambda: MP.variante(p))(p) for p in MP.PORCINS], D=1, bornes=(10, 8))
    anims.export(anim_porcins.quadrupede(), os.path.join(A, 'animations/sanglier_guerre.animation.json'))
    bete('mastodonte', mastodonte.build, [(lambda p: lambda: MP.laine(p))(p) for p in MP.LAINES], D=1, W=1024, bornes=(16, 14))
    anims.export(anim_porcins.quadrupede(lourd=True, trompe=True), os.path.join(A, 'animations/mastodonte.animation.json'))
    bete('traineau_guerre', traineau.build,
         [(lambda s, p: lambda: MP.traineau(s, p))(s, MP.PORCINS[i]) for i, s in enumerate(MP.SKINS_TRAINEAU)], D=1, W=1024, bornes=(16, 8))
    anims.export(anim_porcins.traineau(traineau.PREFIXES), os.path.join(A, 'animations/traineau_guerre.animation.json'))


if __name__ == '__main__':
    main()
