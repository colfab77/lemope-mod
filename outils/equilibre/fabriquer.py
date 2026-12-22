#!/usr/bin/env python3
"""Masque de clairvoyance : icone et texture portee. Usage, depuis la racine : python3 outils/equilibre/fabriquer.py"""
from PIL import Image

R = 'src/main/resources/assets/lemopemodv2/textures/'
C = {'o': (74, 48, 22), 'd': (150, 98, 30), 'g': (214, 158, 52), 'G': (250, 214, 110), 'c': (30, 96, 128), 'b': (70, 190, 214),
     'B': (190, 246, 250), 'l': (92, 60, 40), 'L': (124, 84, 56)}


def dessiner(im, x0, y0, lignes):
    for y, ligne in enumerate(lignes):
        for x, k in enumerate(ligne):
            if k in C:
                im.putpixel((x0 + x, y0 + y), C[k] + (255,))


icone = Image.new('RGBA', (16, 16))
dessiner(icone, 0, 3, [
    '......oGGo......',
    '.....ogGgdo.....',
    '..oooogGgdoooo..',
    '.oGGGGggggGGGdo.',
    'oGgoooggggooogdo',
    'oGoBbcoggoBbcodo',
    'LgobbbcooobbbcdL',
    'lgocbbcooocbbcdl',
    '.ogoccogdoccodo.',
    '.ogdoogggdoogdo.',
    '..oddddoodddoo..',
    '...oooo..oooo...'])
icone.save(R + 'items/masque_clairvoyance.png')

tete = Image.new('RGBA', (64, 32))
dessiner(tete, 8, 8, ['...GG...', '..oGGo..', 'gGGGGGGg', 'googGoog', 'oBboobBo', 'obcoobco', 'dooggood', '.dd..dd.'])   # devant
dessiner(tete, 0, 8, ['........', '........', '......gG', 'LLLLLLgg', 'llllllgd', 'LLLLLLgd', '......dd', '........'])   # cote droit
dessiner(tete, 16, 8, ['........', '........', 'Gg......', 'ggLLLLLL', 'dgllllll', 'dgLLLLLL', 'dd......', '........'])  # cote gauche
dessiner(tete, 24, 8, ['........', '........', '........', 'LLLggLLL', 'lllgdlll', 'LLLddLLL', '........', '........'])  # derriere
tete.save(R + 'models/armor/clairvoyance_layer_1.png')
