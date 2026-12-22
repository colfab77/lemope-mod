"""Fabrique le kraken et les sirenes en jeu : modeles, textures (et calque lumineux), animations.

    python3 outils/ocean/fabriquer.py     (depuis la racine)     Rendu en jeu : ocean/Ocean.java et nord/EpiqueRendu.java.
"""
import os
import numpy as np
from PIL import Image
import matieres_ocean as MO
import dense2
import texture
import geo
import anims
import kraken
import sirene
import anim_ocean as AO
from formes_epique import agrandir

A = MO.chemins_ocean.ASSETS


def exporter(m, nom, e, animations, bornes, robe, robes):
    W, H, pl = dense2.pack(m, D=2)
    for suffixe, couleur in robes:
        robe(couleur)
        MO.maj()
        img, gl = texture.paint(m, W, H, pl)
        gl[gl[..., 3] == 0] = 0
        for s, im in (('', img), ('_glow', gl)):
            Image.fromarray(np.asarray(im), 'RGBA').save(os.path.join(A, 'textures/entities/texture_%s%s%s.png' % (nom, suffixe, s)), optimize=True)
    agrandir(m, e)
    geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=bornes)
    noms = {b.name for b in m.bones}
    for a in animations.values():                                    # un os absent (l'arme de la chanteuse...) ne sert a rien
        a['bones'] = {k: v for k, v in a['bones'].items() if k in noms}
    anims.export(animations, os.path.join(A, 'animations/%s.animation.json' % nom))
    print('%-18s %3d os %4d cubes texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))


def main():
    exporter(kraken.build(), 'kraken', kraken.ECHELLE, AO.kraken_anims(kraken.ECHELLE), (30, 26), MO.kraken, (('', 'abysse'), ('_corail', 'corail'), ('_spectral', 'spectral')))
    for g, nom in ((False, 'sirene_chanteuse'), (True, 'sirene_gardienne')):
        exporter(sirene.build(g), nom, sirene.ECHELLE, AO.sirenes_anims(sirene.ECHELLE, g), (5, 5), MO.sirene, (('', 'lagon'), ('_abysses', 'abysses'), ('_nacre', 'nacre')))


if __name__ == '__main__':
    main()
