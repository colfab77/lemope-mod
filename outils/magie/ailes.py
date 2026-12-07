"""Aile de plumes (aile.png, 128x128, base en bas à gauche) et cœur lumineux des projectiles (coeur.png)."""
import math
from PIL import Image, ImageDraw
D = 'src/main/resources/assets/lemopemodv2/textures/entities/magie/'
N = 128; S = 4; M = N * S
im = Image.new('RGBA', (M, M), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
def P(x, y): return (x * M, (1 - y) * M)
haut = [(0.03, 0.12), (0.08, 0.45), (0.18, 0.68), (0.35, 0.82), (0.55, 0.84), (0.75, 0.78), (0.98, 0.64)]
tips = [(0.98 - i / 9 * 0.9, 0.64 - i / 9 * 0.5 - 0.10 * math.sin(i / 9 * math.pi)) for i in range(10)]
poly = [P(*p) for p in haut]
for i in range(len(tips) - 1):
    a = tips[i]; b = tips[i + 1]; m = ((a[0] + b[0]) / 2 + 0.015, (a[1] + b[1]) / 2 + 0.035)
    poly += [P(*a), P(*m)]
poly.append(P(0.03, 0.12))
d.polygon(poly, fill=(255, 255, 255, 255))
d.polygon([P(0.05, 0.2), P(0.1, 0.5), P(0.2, 0.7), P(0.36, 0.8), P(0.55, 0.8), P(0.5, 0.68), P(0.35, 0.6), P(0.2, 0.45), P(0.1, 0.22)], fill=(235, 238, 248, 255))
for i, (x, y) in enumerate(tips[:-1]):
    d.line([P(0.36 - 0.22 * i / 9, 0.74 - 0.5 * i / 9), P(x, y)], fill=(170, 176, 200, 255), width=S)
for k in range(6):
    t = k / 5; a = (0.1 + 0.4 * t, 0.3 + 0.45 * t)
    d.line([P(*a), P(a[0] + 0.06, a[1] - 0.07)], fill=(195, 200, 220, 255), width=S)
d.line(poly[:len(haut)], fill=(160, 165, 190, 255), width=S * 2)
im.resize((N, N), Image.LANCZOS).save(D + 'aile.png')
n = 64; c = Image.new('RGBA', (n, n)); px = c.load()
for y in range(n):
    for x in range(n):
        r = math.hypot(x - n / 2 + .5, y - n / 2 + .5) / (n / 2)
        a = 1 if r < 0.55 else max(0, 1 - (r - 0.55) / 0.45) ** 1.5
        px[x, y] = (255, 255, 255, int(255 * a))
c.save(D + 'coeur.png')
