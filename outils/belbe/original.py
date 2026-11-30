"""Le Belbe bleu d'origine (modele de l'auteur, Blockbench) converti en GeckoLib : meme geometrie, meme texture (violet et orange),
plus de quoi mettre la selle et les petits coffres, des animations, et des variantes de couleur tirees de sa texture.

    python3 outils/belbe/original.py       (depuis la racine du depot)
"""
import os
import json
import numpy as np
from PIL import Image
import commun
import geo
import anims
import ancien_java as aj  # noqa: E402 (outils/modeles_v3)

ICI = os.path.join(commun.ICI, 'ancien')
TEX_W, TEX_H = 64, 96          # unites du modele : la texture fait 128 x 192 pixels (deux pixels par unite)

# (corps, accent, plaque d'oeil)
VARIANTES = [None,
             ((96, 150, 98), (232, 184, 60), (255, 120, 60)),        # vert prairie, accent jaune
             ((128, 176, 104), (236, 120, 170), (255, 230, 120)),    # vert tendre, accent rose (fleurs)
             ((204, 160, 70), (124, 66, 38), (90, 220, 120)),        # dore
             ((226, 228, 238), (232, 122, 146), (230, 70, 80)),      # blanc et rose
             ((110, 150, 210), (250, 220, 80), (255, 120, 60))]      # bleu ciel, accent jaune
EXTRA = ((160, 170, 100), (230, 150, 60), (90, 200, 230))            # herbe seche (variante 7)
BALAIS = {'cuir': (110, 70, 40), 'planche': (150, 108, 64), 'sangle': (84, 54, 34), 'fer': (150, 150, 160)}
BU = {'cuir': (0, 64), 'planche': (4, 64), 'sangle': (8, 64), 'fer': (12, 64)}


def cube(m, bone, o, s, balai):
    c = geo.Cube(o, s, 'old')
    u, v = BU[balai]
    for f in geo.FACES:
        c.uv[f] = ((u, v), (4, 4))
    m.by_name[bone].cubes.append(c)


def modele():
    m = aj.charger(os.path.join(ICI, 'Belbe.java'), 'belbe')
    m.by_name['head'].name = 'tete'
    for b in m.bones:
        if b.parent == 'head':
            b.parent = 'tete'
    m.by_name['tete'] = m.by_name.pop('head')
    # selle : sur le dos, devant la croupe
    m.bone('selle', 'body', [0, 17, -6])
    cube(m, 'selle', [-4.8, 17, -10.2], [9.6, 1.4, 8.4], 'cuir')
    cube(m, 'selle', [-3.4, 18.4, -2.6], [6.8, 1.6, 1.4], 'cuir')
    cube(m, 'selle', [-1.0, 18.4, -11.0], [2.0, 1.8, 1.4], 'cuir')
    cube(m, 'selle', [-5.4, 9.8, -7.4], [10.8, 8.4, 1.6], 'sangle')
    for s in (1, -1):
        x = 4.6 if s > 0 else -5.2
        cube(m, 'selle', [x, 11.4, -9.6], [0.6, 5.2, 7.2], 'cuir')
        cube(m, 'selle', [x + (0.6 if s > 0 else -0.8), 9.4, -7.4], [0.8, 1.0, 2.8], 'fer')
    # petits coffres de selle
    for s, nom in ((1, 'coffre_l'), (-1, 'coffre_r')):
        m.bone(nom, 'body', [s * 5.4, 15, -6.5])
        x = 5.4 if s > 0 else -9.8
        cube(m, nom, [x, 13.6, -12.4], [4.4, 5.4, 7.4], 'planche')
        cube(m, nom, [x - 0.2, 18.6, -12.6], [4.8, 1.4, 7.8], 'sangle')
        cube(m, nom, [x + (4.2 if s > 0 else -0.4), 16.0, -9.6], [0.6, 2.2, 1.8], 'fer')
    return m


def anim(m):
    S = lambda p, a, ph=0.0: {round(p * i / 4, 3): (a * np.sin(2 * np.pi * (i / 4 + ph)), 0, 0) for i in range(5)}
    sw = lambda p, a, ph=0.0: {round(p * i / 4, 3): (0, a * np.sin(2 * np.pi * (i / 4 + ph)), 0) for i in range(5)}

    def jambes(d, amp, flex, n=8):
        out = {}
        for (hip, low), ph in ((('rlegs1', 'rlegs'), 0.0), (('llegs1', 'llegs'), 0.5)):
            h, lo = {}, {}
            for k in range(n + 1):
                a = 2 * np.pi * (k / n + ph)
                t = round(d * k / n, 3)
                h[t] = (amp * np.sin(a), 0, 0)
                lo[t] = (-flex * max(0.0, np.sin(a)) + amp * 0.2 * np.sin(a), 0, 0)
            out[hip] = {'rot': h}
            out[low] = {'rot': lo}
        return out
    A = {}
    A['idle'] = anims.anim(3.2, True, {
        'body': {'pos': {0: (0, 0, 0), 1.6: (0, 0.3, 0), 3.2: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.8: (3, 8, 0), 1.6: (-2, 8, 0), 2.4: (2, -9, 0), 3.2: (0, 0, 0)}},
        'cube_r11': {'rot': sw(3.2, 8)}}, ())
    A['monte'] = A['idle']
    b = jambes(0.8, 24, 40)
    b['body'] = {'pos': {0: (0, 0.5, 0), 0.2: (0, -0.4, 0), 0.4: (0, 0.5, 0), 0.6: (0, -0.4, 0), 0.8: (0, 0.5, 0)}}
    b['tete'] = {'rot': {0: (0, -5, 0), 0.2: (-3, -2, 0), 0.4: (0, 5, 0), 0.6: (-3, 2, 0), 0.8: (0, -5, 0)}}
    b['cube_r11'] = {'rot': sw(0.8, 10)}
    A['walk'] = anims.anim(0.8, True, b, ())
    b = jambes(0.46, 44, 66)
    b['all'] = {'rot': {0: (6, 0, 0), 0.23: (6, 0, 0), 0.46: (6, 0, 0)}}
    b['body'] = {'pos': {0: (0, 1.4, 0), 0.115: (0, -0.2, 0), 0.23: (0, 1.4, 0), 0.345: (0, -0.2, 0), 0.46: (0, 1.4, 0)}}
    b['tete'] = {'rot': {0: (-8, 0, 0), 0.23: (-4, 0, 0), 0.46: (-8, 0, 0)}}
    b['cube_r11'] = {'rot': {0: (-8, 0, 0), 0.46: (-8, 0, 0)}}
    A['run'] = anims.anim(0.46, True, b, ())
    A['attack'] = anims.anim(0.8, False, {
        'all': {'rot': {0: (0, 0, 0), 0.2: (-8, 0, 0), 0.4: (9, 0, 0), 0.8: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.2: (16, 0, 0), 0.4: (-22, 0, 0), 0.8: (0, 0, 0)}},
        'llegs1': {'rot': {0: (0, 0, 0), 0.2: (-14, 0, 0), 0.4: (50, 0, 0), 0.8: (0, 0, 0)}},
        'llegs': {'rot': {0: (0, 0, 0), 0.2: (-26, 0, 0), 0.4: (-10, 0, 0), 0.8: (0, 0, 0)}},
        'cube_r11': {'rot': {0: (0, 0, 0), 0.2: (10, 0, 0), 0.4: (-8, 0, 0), 0.8: (0, 0, 0)}}}, ())
    A['cri'] = anims.anim(1.4, False, {
        'all': {'rot': {0: (0, 0, 0), 0.4: (-9, 0, 0), 1.0: (-9, 0, 0), 1.4: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.4: (20, 0, 0), 0.7: (16, 8, 0), 1.0: (20, -8, 0), 1.4: (0, 0, 0)}},
        'cube_r11': {'rot': {0: (0, 0, 0), 0.5: (-14, 0, 0), 1.0: (-14, 0, 0), 1.4: (0, 0, 0)}}}, ())
    A['death'] = anims.anim(1.3, 'hold', {
        'all': {'rot': {0: (0, 0, 0), 0.5: (0, 0, 50), 1.3: (0, 0, 90)}, 'pos': {0: (0, 0, 0), 1.3: (-6, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.3: (-6, 18, 0)}},
        'rlegs1': {'rot': {0: (0, 0, 0), 1.3: (-30, 0, 0)}}, 'llegs1': {'rot': {0: (0, 0, 0), 1.3: (40, 0, 0)}}}, ())
    return A


def lum(a):
    return a[..., 0] * 0.3 + a[..., 1] * 0.59 + a[..., 2] * 0.11


def recolorier(img, cible):
    """Rejoue la texture d'origine avec d'autres couleurs : corps, accent (orange) et plaque d'oeil."""
    a = np.array(img.convert('RGBA'), float)
    rgb = a[..., :3]
    r, g, b = rgb[..., 0], rgb[..., 1], rgb[..., 2]
    orange = (r > 140) & (r - b > 70)
    oeil = (b - r > 70) & (b > 150)
    corps = ~orange & ~oeil & (a[..., 3] > 0)
    out = rgb.copy()
    for masque, couleur in ((corps, cible[0]), (orange, cible[1]), (oeil, cible[2])):
        if masque.any():
            ref = np.median(lum(rgb[masque]))
            ratio = (lum(rgb[masque]) / max(ref, 1))[:, None]
            out[masque] = np.clip(np.array(couleur, float)[None, :] * ratio, 0, 255)
    a[..., :3] = out
    return Image.fromarray(a.astype('uint8'), 'RGBA')


def planche_pinceaux():
    rng = np.random.RandomState(3)
    im = np.zeros((64, 128, 4), 'uint8')           # zone libre sous la texture d'origine : 128 x 64 pixels
    for nom, (u, v) in BU.items():
        col = np.array(BALAIS[nom], float)
        bloc = np.clip(col[None, None, :] * (1 + (rng.rand(8, 8, 1) - 0.5) * 0.22), 0, 255)
        im[0:8, u * 2:u * 2 + 8, :3] = bloc
        im[0:8, u * 2:u * 2 + 8, 3] = 255
    return im


def main():
    a = commun.ASSETS
    m = modele()
    geo.export_geo(m, TEX_W, TEX_H, os.path.join(a, 'geo/belbe.geo.json'), bounds=(4, 3))
    anims.export(anim(m), os.path.join(a, 'animations/belbe.animation.json'))
    dest = os.path.join(a, 'textures/entities/belbe')
    os.makedirs(dest, exist_ok=True)
    bas = planche_pinceaux()
    vide = Image.new('RGBA', (128, 192), (0, 0, 0, 0))
    sources = [Image.open(os.path.join(ICI, 'belbe_violet.png')).convert('RGBA')]
    sources += [recolorier(sources[0], c) for c in VARIANTES[1:]]
    sources.append(Image.open(os.path.join(ICI, 'belbe_os.png')).convert('RGBA'))
    sources.append(recolorier(sources[0], EXTRA))
    for k, img in enumerate(sources):
        t = Image.new('RGBA', (128, 192), (0, 0, 0, 0))
        t.paste(img, (0, 0))
        t.paste(Image.fromarray(bas, 'RGBA'), (0, 128))
        t.save(os.path.join(dest, 'belbe_%d.png' % k))
        vide.save(os.path.join(dest, 'belbe_%d_glow.png' % k))
    print('belbe (modele d\'origine) : %d os, %d pelages' % (len(m.bones), len(sources)))
    return m, sources


if __name__ == '__main__':
    main()
