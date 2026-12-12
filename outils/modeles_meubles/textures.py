"""Peint les textures 16x16 des nouveaux modeles (tablette tortue)."""
import random, sys, os
from PIL import Image

OUT = sys.argv[1]
os.makedirs(OUT, exist_ok=True)

def hexc(h, a=255):
    h = h.lstrip('#'); return (int(h[0:2],16), int(h[2:4],16), int(h[4:6],16), a)

def shade(c, f):
    return tuple(max(0, min(255, int(v*f))) for v in c[:3]) + (c[3],)

def new(fill):
    return Image.new('RGBA', (16, 16), fill)

def noise(img, rnd, amp=0.08, mask=None):
    px = img.load()
    for y in range(16):
        for x in range(16):
            if mask and not mask(x, y): continue
            c = px[x, y]
            if c[3] == 0: continue
            px[x, y] = shade(c, 1 + rnd.uniform(-amp, amp))
    return img

def save(img, name):
    img.save(os.path.join(OUT, name + '.png'))

# L'alambic est maintenant fabrique par outils/cuivre/fabriquer.py (decembre 2026).
r = random.Random(1)

# ---------------------------------------------------------------- TABLETTE DES TORTUES
r = random.Random(3)
sand, sand_l, sand_d, sand_dd = hexc('d8c48e'), hexc('eadcae'), hexc('b8a26a'), hexc('8a7848')
img = new(sand); px = img.load()
for y in range(16):
    for x in range(16):
        if y % 6 == 5: px[x, y] = sand_d
        elif r.random() < .18: px[x, y] = sand_l if r.random() < .5 else sand_d
noise(img, r, .04); save(img, 'tablette_gres')

jade, jade_l, jade_d, gold = hexc('2e6b58'), hexc('4f9a80'), hexc('1b4538'), hexc('d9a93a')
img = new(jade); px = img.load()
for y in range(16):
    for x in range(16):
        if (x // 2 + y // 2) % 2 == 0: px[x, y] = shade(jade, 1.08)
        if x in (0, 15): px[x, y] = jade_d
        if y in (0, 15): px[x, y] = gold
for y in range(2, 14):
    px[3, y] = jade_l; px[12, y] = jade_d
noise(img, r, .05); save(img, 'tablette_jade')

stone, stone_l, stone_d = hexc('9e9a86'), hexc('bdb9a4'), hexc('6e6a5a')
img = new(stone); px = img.load()
for y in range(16):
    for x in range(16):
        if r.random() < .15: px[x, y] = stone_l if r.random() < .5 else stone_d
for x in range(16): px[x, 0] = px[x, 15] = jade_d
for y in range(16): px[0, y] = px[15, y] = jade_d
glyph = [
    "................",
    "................",
    "......####......",
    ".....#GGGG#.....",
    "..##.#G##G#.##..",
    "..##########.#..",
    "....#G#GG#G#....",
    "....#GG##GG#....",
    "....#G#GG#G#....",
    "..##.######.##..",
    "..##..#..#..##..",
    "................",
    "..#.#.##.#.#.#..",
    "..##.#..##.#.#..",
    "................",
    "................"]
for y, row in enumerate(glyph):
    for x, ch in enumerate(row):
        if ch == '#': px[x, y] = jade_d
        if ch == 'G': px[x, y] = gold if (x + y) % 3 else hexc('ffe08a')
noise(img, r, .03, mask=lambda x, y: glyph[y][x] == '.')
for x in range(16): px[x, 0] = px[x, 15] = jade_d
save(img, 'tablette_face')

img = new(stone); px = img.load()
for y in range(16):
    for x in range(16):
        if r.random() < .2: px[x, y] = stone_d
        if x in (0, 15) or y in (0, 15): px[x, y] = jade_d
save(img, 'tablette_dos')
print('ok')
