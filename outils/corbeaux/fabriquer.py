"""Fabrique les corbeaux pillards en jeu : modeles, textures, lueurs, animations, icone de l'onglet.

    python3 outils/corbeaux/fabriquer.py        (depuis la racine du depot)

Fumecorbeau : modele nu, « _selle » et « _selle_coffre » (harnais des pillards), trois plumages.
"""
import importlib.util
import os
from concurrent.futures import ProcessPoolExecutor
from PIL import Image
import chemins_corbeaux as chemins
import matieres_corbeaux as MC
import anim_corbeaux
import anims
import corbeau_geant
import dense2
import geo
import pillard
import texture
from formes_epique import agrandir
_s = importlib.util.spec_from_file_location('fabriquer_epique', os.path.join(chemins.ICI, '..', 'epique', 'fabriquer.py'))
FE = importlib.util.module_from_spec(_s)
_s.loader.exec_module(FE)

A = chemins.ASSETS
SORTIE = os.path.join(A, 'textures/entities/corbeaux')
ECHELLE_CORBEAU = 1.4
PLUMAGES = ('braise', 'mantele', 'spectre')                            # variantes 0, 1, 2 (voir Fumecorbeau.java)
ICONE = ("................", ".....NNNN.......", "...NNNNNNN......", "..NNNNNNNNN.....", "..NNGNNNNNNN....", ".KKNRRNNNNNN....", "KKKKRONNNNNNN...", "KkKKKNNNNNNNN...",
         "Kk.KKNNNNNGNNN..", "k....NNNNGNGNN..", ".....NNNGNNNNNN.", "....NNNNNGNNNNF.", "....NNGNNNNNNFf.", "...NNNNNGNNNFf..", "...NN.NNNNNFf...", "...N...NN.F.f...")
PLUME = ("............FF..", "..........FOGNF.", ".........NGNNNF.", "........NGNNNO..", ".......NGNNNF...", "......NGNNNNO...", ".....NGNNNNF....", ".....NGNNNF.....", "....NGNNNNO.....", "....NGNNNF......",
         "...NGNNNO.......", "...NGNNF........", "...KNNO.........", "..K.............", ".K..............", "K...............")
COULEURS = {'.': (0, 0, 0, 0), 'N': (32, 30, 42, 255), 'G': (74, 70, 96, 255), 'K': (92, 86, 88, 255), 'k': (54, 50, 54, 255), 'R': (255, 120, 30, 255), 'O': (255, 214, 90, 255),
            'F': (120, 112, 132, 220), 'f': (160, 152, 170, 130)}


def ecrire(m, nom, e, animations, bornes, variantes=(('', ()),), plumages=(None,)):
    W, H, pl = dense2.pack(m, D=2)
    for i, plumage in enumerate(plumages):
        if plumage:
            MC.plumage(plumage)
        img, gl = texture.paint(m, W, H, pl)
        gl[gl[..., 3] == 0] = 0
        for suffixe, im in (('', img), ('_glow', gl)):
            Image.fromarray(im, 'RGBA').save(os.path.join(SORTIE, '%s_%d%s.png' % (nom, i, suffixe)), optimize=True)
    agrandir(m, e)
    for suffixe, caches in variantes:
        tous = FE.sans(m, caches) if caches else m.bones
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s%s.geo.json' % (nom, suffixe)), bounds=bornes)
        m.bones = tous
    anims.export(animations, os.path.join(A, 'animations/%s.animation.json' % nom))
    return '%-20s %3d os %4d cubes texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H)


def un(qui):
    if qui == 'fumecorbeau':
        return ecrire(corbeau_geant.build(), qui, ECHELLE_CORBEAU, anim_corbeaux.fumecorbeau(ECHELLE_CORBEAU), (18, 9),
                      (('', ('harnais_',)), ('_selle', ('harnais_tete',)), ('_selle_coffre', ())), PLUMAGES)
    return ecrire(pillard.RANGS[qui](), 'pillard_' + qui, pillard.ECHELLE[qui], anim_corbeaux.pillards(qui), (6, 5))


def main():
    os.makedirs(SORTIE, exist_ok=True)
    for nom, dessin in (('icone_corbeaux', ICONE), ('plume_augure', PLUME)):
        im = Image.new('RGBA', (16, 16))
        im.putdata([COULEURS[c] for ligne in dessin for c in ligne])
        im.save(os.path.join(A, 'textures/items/%s.png' % nom))
    with ProcessPoolExecutor(4) as ex:
        for r in ex.map(un, ['fumecorbeau'] + list(pillard.RANGS)):
            print(r)


if __name__ == '__main__':
    main()
