"""Fabrique en jeu le griffon, le loup-garou (et le bucheron), le minotaure et la mimique : modeles, textures (et lueur), animations.

    python3 outils/fabuleux/fabriquer.py [griffon|garou|minotaure|mimique]     (depuis la racine ; tout si rien n'est precise)
"""
import importlib.util
import os
import sys
import formes_fab
import anims
import matieres_fab as MF
import anim_fab as AF
import griffon
import loup_garou
import bucheron
import minotaure
import mimique

_s = importlib.util.spec_from_file_location('fabriquer_epique', os.path.join(formes_fab.ICI, '..', 'epique', 'fabriquer.py'))
E = importlib.util.module_from_spec(_s)
_s.loader.exec_module(E)

SUFFIXES = ('', '_1', '_2', '_3')                                      # pelages : voir fabuleux/Fabuleux.java
SELLE = ('harnais', 'bride', 'plastron')


def main(quoi):
    f = lambda n: not quoi or n in quoi
    if f('griffon'):
        E.exporter(griffon.build(), 'griffon', 1.2, AF.griffon(AF.prete(griffon.build()), 1.2), (16, 8), (('', SELLE), ('_selle', ())),
                   tuple(zip(SUFFIXES, ('royal', 'orage', 'neige', 'braise'))), MF.griffon)
    if f('garou'):
        R = tuple(zip(SUFFIXES, ('ombre', 'brun', 'gris', 'blanc')))
        E.exporter(loup_garou.build(), 'loup_garou', 1.0, AF.garou(AF.prete(loup_garou.build())), (7, 6), robes=R, teindre=MF.garou)
        E.exporter(bucheron.build(), 'bucheron', 0.94, AF.bucheron(AF.prete(bucheron.build()), 0.94), (3, 3), robes=R, teindre=MF.homme)
    if f('minotaure'):
        E.exporter(minotaure.build(), 'minotaure', 1.0, AF.minotaure(AF.prete(minotaure.build())), (9, 8), robes=tuple(zip(SUFFIXES, ('brun', 'noir', 'roux', 'pale'))), teindre=MF.taureau)
    if f('mimique'):
        E.exporter(mimique.build(), 'mimique', 1.0, AF.mimique(AF.prete(mimique.build()), mimique.HAUT), (5, 4), robes=tuple(zip(SUFFIXES, ('chene', 'donjon', 'abysse', 'tresor'))), teindre=MF.coffre)


if __name__ == '__main__':
    main(sys.argv[1:])
