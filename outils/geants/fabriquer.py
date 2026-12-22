"""Fabrique les geants et les trolls en jeu : modeles, textures (peau, pierre, lueur) et animations.

    python3 outils/geants/fabriquer.py [noms...]     (depuis la racine)
"""
import os
import sys
import numpy as np
from PIL import Image
import chemins_geants
import matieres_geants  # noqa: F401
import dense2
import texture
import geo
import anims
import anim_geants
import vikings
import trolls
from formes_epique import agrandir

A = chemins_geants.ASSETS
# nom en jeu : (nom court, fabrique, agrandissement, troll)
TOUS = {'geant_jarl': ('jarl', vikings.jarl, 1.5, False), 'geant_guerriere': ('guerriere', vikings.guerriere, 1.36, False), 'geant_berserker': ('berserker', vikings.berserker, 1.4, False),
        'troll_moussu': ('mousse', trolls.mousse, 1.15, True), 'troll_deux_tetes': ('deux', trolls.deux, 1.25, True), 'troll_passeur': ('marais', trolls.marais, 1.0, True)}


def ecrire(m, W, H, pl, nom):
    img, gl = texture.paint(m, W, H, pl)
    gl[gl[..., 3] == 0] = 0
    for t, s in ((img, ''), (gl, '_glow')):
        Image.fromarray(t.astype(np.uint8), 'RGBA').save(os.path.join(A, 'textures/entities/texture_%s%s.png' % (nom, s)), optimize=True)


def main(noms):
    for nom in noms or TOUS:
        court, f, e, troll = TOUS[nom]
        m = f()
        W, H, pl = dense2.pack(m, D=2)
        ecrire(m, W, H, pl, nom)
        if troll:                                                     # meme modele, memes UV : seule la matiere change
            matieres_geants.petrifie()
            ecrire(m, W, H, pl, nom + '_pierre')
        agrandir(m, e)
        haut = max(v[1] for q in geo.world_quads(m) for v in q[0]) / 16
        geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % nom), bounds=(int(haut) + 6, int(haut) + 3))
        anims.export(anim_geants.toutes(court, e, {b.name for b in m.bones}), os.path.join(A, 'animations/%s.animation.json' % nom))
        print('%-18s %3d os %4d cubes texture %dx%d, %.1f blocs' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H, haut))


if __name__ == '__main__':
    main(sys.argv[1:])
