"""Peint les textures 16x16 des nouveaux modeles (alambic, autel, tablette tortue)."""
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

# ---------------------------------------------------------------- ALAMBIC
r = random.Random(1)
cu, cu_l, cu_d, cu_dd = hexc('b8743a'), hexc('e0a060'), hexc('7a4420'), hexc('4a2812')
img = new(cu); px = img.load()
for y in range(16):
    for x in range(16):
        # martelage : petites facettes
        if (x * 7 + y * 3) % 11 == 0: px[x, y] = shade(cu, 1.12)
        if (x * 3 + y * 5) % 13 == 0: px[x, y] = shade(cu, .88)
for x in range(16):  # bandes cerclees haut/bas avec rivets
    px[x, 0] = cu_dd; px[x, 1] = cu_d; px[x, 14] = cu_d; px[x, 15] = cu_dd
    if x % 4 == 1: px[x, 1] = cu_l; px[x, 14] = cu_l
for y in range(2, 14):  # reflet vertical
    px[3, y] = shade(cu_l, 1.05) if y % 3 else cu_l
    px[4, y] = shade(cu, 1.15)
noise(img, r, .03); save(img, 'alambic_cuivre')

img = new(cu_d); px = img.load()
for y in range(16):
    for x in range(16):
        px[x, y] = cu_d if (x + y) % 4 else cu
        if x % 8 == 0: px[x, y] = cu_dd
for x in range(16): px[x, 7] = cu_l if x % 2 else cu
noise(img, r, .05); save(img, 'alambic_tuyau')

glass, glass_l, liq, liq_l = hexc('3c2a1c'), hexc('8a6a48'), hexc('d9801e'), hexc('ffc35a')
img = new(glass); px = img.load()
for y in range(16):
    for x in range(16):
        if y >= 7: px[x, y] = liq if (x + y) % 5 else liq_l
        if y == 7: px[x, y] = liq_l
for y in range(1, 13): px[2, y] = glass_l if y < 7 else shade(liq_l, 1.1)
for x in range(16): px[x, 0] = hexc('2a1c10'); px[x, 15] = hexc('6a3a10')
noise(img, r, .05); save(img, 'alambic_verre')

wd, wd_l, wd_d = hexc('3a2a1e'), hexc('5a4230'), hexc('22170f')
img = new(wd); px = img.load()
for y in range(16):
    for x in range(16):
        if y % 4 == 0: px[x, y] = wd_d
        elif (x + (y // 4) * 5) % 9 == 0: px[x, y] = wd_l
        elif r.random() < .15: px[x, y] = shade(wd, .85)
for x in range(16):
    if x % 5 == 2: px[x, 1] = hexc('9a9a9a'); px[x, 13] = hexc('9a9a9a')
save(img, 'alambic_bois')

# facade du foyer : grille + braises
img = new(wd_d); px = img.load()
ember = [hexc('ff5a1a'), hexc('ffb84d'), hexc('ffe08a'), hexc('c0300a')]
for y in range(4, 13):
    for x in range(3, 13):
        px[x, y] = r.choice(ember) if y > 8 else (hexc('3a1206') if r.random() < .6 else ember[0])
for x in range(2, 14):
    px[x, 3] = hexc('6a6a6a'); px[x, 13] = hexc('6a6a6a')
for y in range(3, 14):
    px[2, y] = hexc('6a6a6a'); px[13, y] = hexc('6a6a6a')
    if y % 2: px[5, y] = px[8, y] = px[11, y] = hexc('4a4a4a')
for x in range(16): px[x, 0] = wd; px[x, 15] = wd
save(img, 'alambic_foyer')

# ---------------------------------------------------------------- AUTEL NECROMANCIEN
r = random.Random(2)
st, st_l, st_d, mortar = hexc('2c2236'), hexc('3e3150'), hexc('1c1524'), hexc('120d18')
img = new(st); px = img.load()
for y in range(16):
    for x in range(16):
        row = y // 4
        off = 4 if row % 2 else 0
        if y % 4 == 3 or (x + off) % 8 == 7: px[x, y] = mortar
        else:
            px[x, y] = st_l if (y % 4 == 0 or (x + off) % 8 == 0) else st
            if r.random() < .12: px[x, y] = st_d
save(img, 'autel_pierre')

rune = hexc('7df0b4')
img = new(st_d); px = img.load()
for y in range(16):
    for x in range(16):
        px[x, y] = st if (x + y) % 3 else st_d
for x in range(16):
    px[x, 0] = mortar; px[x, 15] = mortar
    px[x, 2] = st_l
# frise de runes vertes
pattern = ["..#..#.##..#.#..", ".###.#..#.###.#.", "..#..##.#..#..#.", ".#.#..#.##.#.##."]
for i, row in enumerate(pattern):
    for x, ch in enumerate(row):
        if ch == '#': px[x, 6 + i] = rune if r.random() < .8 else shade(rune, .7)
save(img, 'autel_runes')

bone, bone_l, bone_d, bone_dd = hexc('d9cfb6'), hexc('f0e8d4'), hexc('a89c80'), hexc('6e6450')
img = new(bone); px = img.load()
for y in range(16):
    for x in range(16):
        if y % 5 == 0: px[x, y] = bone_d  # vertebres
        elif y % 5 == 1: px[x, y] = bone_l
        if x in (0, 15): px[x, y] = bone_dd
        if x in (1, 14) and y % 5 not in (0,): px[x, y] = bone_d
noise(img, r, .05); save(img, 'autel_os')

# crane (face avant)
img = new(bone); px = img.load()
skull = [
    "................",
    "................",
    "....LLLLLLLL....",
    "...LBBBBBBBBL...",
    "...BBBBBBBBBB...",
    "...BBBBBBBBBB...",
    "...BEEBBBBEEB...",
    "...BEGBBBBGEB...",
    "...BEEBBBBEEB...",
    "...BBBBNNBBBB...",
    "....BBBBBBBB....",
    "....BTBTBTBT....",
    "....BDDDDDDB....",
    ".....BBBBBB.....",
    "................",
    "................"]
for y, row in enumerate(skull):
    for x, ch in enumerate(row):
        px[x, y] = {'.': bone, 'L': bone_l, 'B': bone, 'E': hexc('120d18'), 'G': rune, 'N': bone_dd, 'T': bone_l, 'D': bone_dd}[ch]
# le crane occupe tout l'element (4x3.5) : on garde un fond os
for y in range(16):
    for x in range(16):
        if skull[y][x] == '.': px[x, y] = bone_d if (x + y) % 2 else bone
img2 = Image.new('RGBA', (16, 16)); p2 = img2.load()
# version recadree : l'element fait 4 de large => on compresse le crane sur 4x4 colonnes 6..10 n'est pas lisible,
# donc l'element du crane utilise ses uv sur toute la texture (voir modele).
save(img, 'autel_crane')

img = new(bone); px = img.load()
for y in range(16):
    for x in range(16):
        px[x, y] = bone if (x * 2 + y) % 7 else bone_l
        if y > 11: px[x, y] = bone_d
noise(img, r, .05); save(img, 'autel_crane_cote')

wax, wax_d = hexc('3a3046'), hexc('241c2e')
img = new(wax); px = img.load()
for y in range(16):
    for x in range(16):
        px[x, y] = wax if x % 4 else wax_d
        if y < 2: px[x, y] = hexc('5a4a6e')
save(img, 'autel_bougie')

img = new(rune); px = img.load()
for y in range(16):
    for x in range(16):
        px[x, y] = hexc('d8ffe8') if (x + y) % 3 == 0 else rune
        if y > 10: px[x, y] = hexc('2f9e6e')
save(img, 'autel_flamme')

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
