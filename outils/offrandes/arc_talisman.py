#!/usr/bin/env python3
"""Arc d'os (la forme de l'arc de la Sylve, en os et sangtere) et talisman contre la fletrissure.
Usage, depuis la racine : python3 outils/offrandes/arc_talisman.py [planche.png]"""
import sys
from PIL import Image

R = 'src/main/resources/assets/lemopemodv2/textures/items/'
OS = [(38, 28, 34), (96, 78, 70), (156, 134, 108), (208, 190, 154), (246, 236, 212)]
ims = []
for s in ('', '_pulling_0', '_pulling_1', '_pulling_2'):
    im = Image.open(R + 'arc_sylve%s.png' % s).convert('RGBA')
    lum = sorted({(r * 3 + g * 6 + b) // 10 for r, g, b, a in im.getdata() if a})
    bas, haut = lum[0], lum[-1]
    for y in range(16):
        for x in range(16):
            r, g, b, a = im.getpixel((x, y))
            if not a:
                continue
            l = (r * 3 + g * 6 + b) // 10
            im.putpixel((x, y), ((190, 34, 62) if (x + y * 3) % 17 == 0 and l > (bas + haut) / 3 else OS[min(4, (l - bas) * 5 // max(1, haut - bas))]) + (a,))
    im.save(R + 'arc_os%s.png' % s)
    ims.append(im)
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
ims.append(im)
if len(sys.argv) > 1:
    p = Image.new('RGBA', (len(ims) * 208 + 16, 224), (58, 60, 66, 255))
    for i, im in enumerate(ims):
        g = im.resize((192, 192), Image.NEAREST)
        p.paste(g, (16 + i * 208, 16), g)
    p.save(sys.argv[1])
