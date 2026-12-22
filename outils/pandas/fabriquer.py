"""Fabrique les pandas et le grand tigre blanc en jeu : modeles, textures, lueurs, animations, icone de l'onglet.

    python3 outils/pandas/fabriquer.py        (depuis la racine du depot)

Un modele, une texture et un fichier d'animations par rang (chacun a sa pose de garde).
Tigres (blanc, et aux ailes de feu) : modele nu, « _selle » et « _selle_coffre » (harnais de guerre), meme texture.
"""
import importlib.util
import os
from concurrent.futures import ProcessPoolExecutor
from PIL import Image
import chemins
import matieres_pandas
import anim_pandas
import anims
import dense2
import geo
import panda
import texture
import tigre
from formes_epique import agrandir
_s = importlib.util.spec_from_file_location('fabriquer_epique', os.path.join(chemins.ICI, '..', 'epique', 'fabriquer.py'))
FE = importlib.util.module_from_spec(_s)
_s.loader.exec_module(FE)

A = chemins.ASSETS
SORTIE = os.path.join(A, 'textures/entities/pandas')
ECHELLE_TIGRE = 1.35
ICONE = ("................", ".NN..........NN.", "NNNN.BBBBBB.NNNN", "NNNBBBBBBBBBBNNN", ".NBBBBBBBBBBBBN.", ".BBBBBBBBBBBBBB.", ".BBNNBBBBBBNNBB.", "BBNNNNBBBBNNNNBB",
         "BNNJNNBBBBNNJNNB", "BNNNNBBBBBBNNNNB", "BBNNBBBNNBBBNNBB", ".BBBBBBNNBBBBBB.", ".GBBBBNBBNBBBBG.", "..GGBBBBBBBBGG..", "..RRRRRRRRRRRR..", "....RR....RR....")
COULEURS = {'.': (0, 0, 0, 0), 'N': (34, 32, 42, 255), 'B': (240, 238, 230, 255), 'G': (196, 192, 188, 255), 'J': (84, 240, 178, 255), 'R': (196, 44, 40, 255)}


def ecrire(m, nom, e, animations, bornes, variantes=(('', ()),)):
    W, H, pl = dense2.pack(m, D=2)
    img, gl = texture.paint(m, W, H, pl)
    gl[gl[..., 3] == 0] = 0
    for suffixe, im in (('', img), ('_glow', gl)):
        Image.fromarray(im, 'RGBA').save(os.path.join(SORTIE, '%s_0%s.png' % (nom, suffixe)), optimize=True)
    agrandir(m, e)
    for suffixe, caches in variantes:
        tous = FE.sans(m, caches) if caches else m.bones
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s%s.geo.json' % (nom, suffixe)), bounds=bornes)
        m.bones = tous
    anims.export(animations, os.path.join(A, 'animations/%s.animation.json' % nom))
    return '%-18s %3d os %4d cubes texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H)


def un(qui):
    if qui in ('tigre', 'feu'):
        feu = qui == 'feu'
        matieres_pandas.robe('braise' if feu else 'neige')
        return ecrire(tigre.build(feu), 'tigre_feu' if feu else 'tigre_blanc', ECHELLE_TIGRE, (anim_pandas.tigre_feu if feu else anim_pandas.tigre)(ECHELLE_TIGRE),
                      (14, 10) if feu else (9, 6),
                      (('', ('harnais',)), ('_selle', ('harnais_',)), ('_selle_coffre', ())))
    return ecrire(panda.build(qui), 'panda_' + qui, panda.RANGS[qui][2], anim_pandas.pandas(qui), (5, 5))


def main():
    os.makedirs(SORTIE, exist_ok=True)
    im = Image.new('RGBA', (16, 16))
    im.putdata([COULEURS[c] for ligne in ICONE for c in ligne])
    im.save(os.path.join(A, 'textures/items/icone_pandas.png'))
    with ProcessPoolExecutor(4) as ex:
        for r in ex.map(un, ['tigre', 'feu'] + list(panda.RANGS)):
            print(r)


if __name__ == '__main__':
    main()
