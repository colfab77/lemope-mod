"""Texture du Grimoire des Arcanes (écran) : un livre ouvert en cuir, deux pages de parchemin, coins dorés.
Image 1024x512, le livre occupe 720x460 en haut à gauche (dessiné à moitié taille à l'écran : 360x230)."""
import math, random
from PIL import Image, ImageDraw, ImageFilter

W, H = 720, 460
im = Image.new('RGBA', (1024, 512), (0, 0, 0, 0))
d = ImageDraw.Draw(im)
rnd = random.Random(7)

# couverture en cuir sombre
cuir = Image.new('RGBA', (W, H))
cp = cuir.load()
for y in range(H):
    for x in range(W):
        n = rnd.random() * 18
        cp[x, y] = (int(58 + n), int(26 + n * 0.5), int(30 + n * 0.5), 255)
cuir = cuir.filter(ImageFilter.GaussianBlur(0.8))
masque = Image.new('L', (W, H), 0)
ImageDraw.Draw(masque).rounded_rectangle([0, 0, W - 1, H - 1], 26, fill=255)
im.paste(cuir, (0, 0), masque)
d.rounded_rectangle([4, 4, W - 5, H - 5], 22, outline=(150, 110, 50, 255), width=3)
d.rounded_rectangle([10, 10, W - 11, H - 11], 18, outline=(90, 60, 30, 255), width=2)

# pages
def page(x0, x1, gauche):
    pg = Image.new('RGBA', (x1 - x0, H - 56))
    pp = pg.load()
    pw, ph = pg.size
    for y in range(ph):
        for x in range(pw):
            # bord plus foncé (vieilli), ombre vers la reliure
            bx = min(x, pw - 1 - x) / pw
            by = min(y, ph - 1 - y) / ph
            v = min(1, min(bx * 9, by * 7))
            pli = (x / pw) if gauche else (1 - x / pw)
            ombre = max(0, (pli - 0.86) / 0.14) ** 1.6 * 0.35
            n = rnd.random() * 10
            base = (236 - n, 222 - n, 186 - n)
            k = (0.82 + 0.18 * v) * (1 - ombre)
            pp[x, y] = (int(base[0] * k), int(base[1] * k), int(base[2] * k * 0.97), 255)
    return pg

g = page(26, 356, True)
dr = page(364, 694, False)
im.paste(g, (26, 28))
im.paste(dr, (364, 28))
# tranche des pages (lignes) en bas
for i in range(4):
    d.line([(30, H - 26 + i * 2), (356, H - 26 + i * 2)], fill=(200, 185, 150, 255))
    d.line([(364, H - 26 + i * 2), (690, H - 26 + i * 2)], fill=(200, 185, 150, 255))
# reliure
d.rectangle([354, 22, 366, H - 22], fill=(40, 18, 20, 255))
d.line([(360, 22), (360, H - 22)], fill=(120, 80, 40, 255), width=2)

# coins dorés
def coin(cx, cy, sx, sy):
    o = (205, 160, 70, 255)
    f = (130, 90, 35, 255)
    pts = [(cx, cy), (cx + sx * 46, cy), (cx + sx * 30, cy + sy * 8), (cx + sx * 8, cy + sy * 30), (cx, cy + sy * 46)]
    d.polygon(pts, fill=o, outline=f)
    d.ellipse([cx + sx * 12 - 5, cy + sy * 12 - 5, cx + sx * 12 + 5, cy + sy * 12 + 5], fill=(170, 40, 60, 255), outline=f)
for (cx, cy, sx, sy) in ((8, 8, 1, 1), (W - 9, 8, -1, 1), (8, H - 9, 1, -1), (W - 9, H - 9, -1, -1)):
    coin(cx, cy, sx, sy)

# enluminures légères sur les pages : un filet en bas (en haut il barrait le texte)
for (a, b) in ((50, 336), (384, 670)):
    for y in (H - 60,):
        d.line([(a, y), (b, y)], fill=(150, 110, 60, 150), width=1)
        m = (a + b) // 2
        d.polygon([(m - 6, y), (m, y - 4), (m + 6, y), (m, y + 4)], fill=(150, 110, 60, 200))

# marque-page (ruban) et cadre de case (sous le livre, réutilisables) : à partir de y=470
# case de sort ronde (32x32 en 1x -> 64x64 ici) à x=0..63, y=448? on garde la zone 730.. à droite
case = Image.new('RGBA', (64, 64))
cd = ImageDraw.Draw(case)
cd.ellipse([2, 2, 61, 61], fill=(60, 40, 30, 255), outline=(205, 160, 70, 255), width=4)
cd.ellipse([9, 9, 54, 54], fill=(25, 18, 22, 255), outline=(120, 85, 40, 255), width=2)
im.paste(case, (740, 0))
# ruban vertical 28x80
rub = Image.new('RGBA', (28, 80))
rd = ImageDraw.Draw(rub)
rd.polygon([(0, 0), (27, 0), (27, 79), (14, 66), (0, 79)], fill=(255, 255, 255, 255))
rd.line([(3, 0), (3, 72)], fill=(200, 200, 200, 255), width=2)
rd.line([(24, 0), (24, 72)], fill=(200, 200, 200, 255), width=2)
im.paste(rub, (820, 0))
im.save('src/main/resources/assets/lemopemodv2/textures/screens/magie/livre.png')
print('ok')
