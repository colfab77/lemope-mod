#!/usr/bin/env python3
"""Talisman contre la fletrissure (l'arc du Geant, en volume, est dans outils/butins_sanctuaire/armes.py).
Usage, depuis la racine : python3 outils/offrandes/talisman.py [apercu.png]"""
import sys
from PIL import Image

R = 'src/main/resources/assets/lemopemodv2/textures/items/'
C = {'k': (34, 24, 34), 'I': (216, 200, 164), 'W': (250, 242, 220), 'n': (150, 128, 100), 'r': (150, 20, 40), 'R': (236, 70, 90),
     'c': (70, 190, 214), 'w': (214, 250, 250), 's': (92, 60, 40)}
T = '''
....ssssssss....
...s........s...
..s..........s..
..s..........s..
...s........s...
....s.kkkk.s....
....skWIIIks....
...kkWIIIInkk...
..kIIkkIIkknIk..
..kIIkckkcknIk..
..kIIkwkkwknIk..
...kIIIRRInnk...
....kIIRrInk....
....kIkIknIk....
.....kWkInk.....
......kkkk......'''
im = Image.new('RGBA', (16, 16))
for y, l in enumerate(T.strip('\n').split('\n')):
    assert len(l) == 16, (y, len(l))
    for x, k in enumerate(l):
        if k != '.':
            im.putpixel((x, y), C[k] + (255,))
im.save(R + 'talisman_fletrissure.png')
if len(sys.argv) > 1:
    im.resize((192, 192), Image.NEAREST).save(sys.argv[1])
