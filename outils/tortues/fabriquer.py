"""Textures des tortues de metier (jardiniere, chamane, bergere) et de la fleur de lotus.
python3 outils/tortues/fabriquer.py   (depuis la racine) ; planche : python3 outils/tortues/voir.py sortie.png"""
import colorsys
import json
import os
import random
from PIL import Image
from modele import EXTRA, faces

A = 'src/main/resources/assets/lemopemodv2/'
T = A + 'textures/'


def hx(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def nuance(c, k):
    return tuple(max(0, min(255, int(x * k))) for x in c)


def famille(p):
    """tissu beige, carapace orange, ou autre (peau, yeux, bijoux)."""
    h, s, v = colorsys.rgb_to_hsv(*[x / 255 for x in p[:3]])
    if h < 0.08 and s > 0.8 and v > 0.65:
        return 'carapace'
    if 0.05 < h < 0.15 and 0.1 < s < 0.35 and v > 0.5:
        return 'tissu'
    if 0.05 < h < 0.15 and s > 0.6 and v < 0.5:
        return 'ceinture'
    return None


def teinter(img, couleurs):
    ref = {'tissu': 0.70, 'carapace': 0.88, 'ceinture': 0.24}
    px = img.load()
    for y in range(68):
        for x in range(img.width):
            p = px[x, y]
            f = p[3] and famille(p)
            if f in couleurs:
                v = max(p[:3]) / 255
                px[x, y] = nuance(hx(couleurs[f]), v / ref[f]) + (255,)


def peindre(img, boite, motif):
    """motif(face, x, y, l, h, alea) -> couleur (r, g, b) ou None (transparent)."""
    _, u, v, _, _, _, w, h, d = boite
    ombre = {'haut': 1.1, 'bas': 0.7, 'droite': 0.88, 'gauche': 0.88, 'avant': 1.0, 'arriere': 0.8}
    al = random.Random(str(boite))
    for nom, (fu, fv, fw, fh) in faces(u, v, w, h, d).items():
        for y in range(fh * 2):
            for x in range(fw * 2):
                c = motif(nom, x, y, fw * 2, fh * 2, al)
                img.putpixel((fu * 2 + x, fv * 2 + y), nuance(c, ombre[nom]) + (255,) if c else (0, 0, 0, 0))


def uni(c, grain=0.08):
    return lambda f, x, y, l, h, al: nuance(hx(c), 1 + al.uniform(-grain, grain))


def paille(f, x, y, l, h, al):
    return nuance(hx('E3BE5E' if (x + y) % 3 else 'C2943C'), 1 + al.uniform(-.05, .05))


def paille_ruban(f, x, y, l, h, al):
    return hx('D8366E') if f not in ('haut', 'bas') and y >= h - 2 else paille(f, x, y, l, h, al)


def osier(f, x, y, l, h, al):
    return nuance(hx('A8723A' if (x // 2 + y) % 2 else '7E5227'), 1 + al.uniform(-.05, .05))


def bouquet(f, x, y, l, h, al):
    c = al.choice(['E84C9A', 'F2D13C', '5A8CF0', 'F07A2C', 'FFFFFF', '2FA24A', '3DBB58'])
    if f not in ('haut', 'bas') and y < 2 and al.random() < 0.45:
        return None
    return hx(c)


def laine(f, x, y, l, h, al):
    if al.random() < 0.07:
        return hx(al.choice(['F27AB8', 'F6E05A', 'FFFFFF']))
    return nuance(hx('7CCB4E'), al.choice([0.82, 0.92, 1.0, 1.1]))


def bois(f, x, y, l, h, al):
    return nuance(hx('6E4A2A'), 0.85 if y % 5 == 0 else 1 + al.uniform(-.08, .08))


def plumes(f, x, y, l, h, al):
    if f not in ('avant', 'arriere'):
        return None
    k = x // 2 if f == 'avant' else (l - 1 - x) // 2          # 6 plumes, plus hautes au milieu
    haut = [5, 2, 0, 0, 2, 5][k]
    if y < haut or (y == haut and x % 2 == (k > 2)):
        return None
    c = hx(['E83F8E', '3FB7C9', 'F2B632', 'F2B632', '3FB7C9', 'E83F8E'][k])
    return nuance(c, 0.8 if x % 2 else 1.0) if y < h - 2 else hx('F4EDDA')


def coiffe(f, x, y, l, h, al):
    if f in ('haut', 'bas'):
        return nuance(hx('5B2C78'), 1 + al.uniform(-.06, .06))
    return hx('F2C84B') if (x + y) % 4 == 0 else hx('5B2C78')


def lotus_baton(f, x, y, l, h, al):
    if f == 'haut':
        return hx('FFD75E') if 1 < x < 4 and 1 < y < 4 else hx('FF7BE6')
    if f == 'bas':
        return hx('2E8B3A')
    dents = y < [2, 1, 0, 0, 1, 2][x % 6]
    return None if dents else hx(['FFB4F2', 'FF5CE6', 'EC2CC8', 'C61AA6', 'A01488', '2E8B3A'][min(5, y)])


def col_chamane(f, x, y, l, h, al):
    if f not in ('haut', 'bas') and y == h - 1 and x % 3 == 1:
        return None
    return hx('F2C84B') if f not in ('haut', 'bas') and y == h - 2 else nuance(hx('7B3FA0'), 1 + al.uniform(-.07, .07))


# la carapace orange est la couleur de l'espece : elle ne change jamais (choix du proprietaire)
TORTUES = {
    'tortue_jardiniere': ({'tissu': '8FC7E8', 'ceinture': '8A4B1E'}, [paille, paille_ruban, bouquet, osier, bouquet, None]),
    'tortue_chamane': ({'tissu': 'A678C9', 'ceinture': 'C7962E'}, [coiffe, plumes, bois, lotus_baton, col_chamane]),
    'tortue_bergere': ({'tissu': 'E9DFC0', 'ceinture': '3F7A33'}, [laine, uni('F27AB8'), laine, bois, bois, bois]),
}


def tortues():
    base = Image.open(T + 'entities/texture_tortue_pets_habiller.png').convert('RGBA')
    base.paste((0, 0, 0, 0), (0, 72, 128, 128))
    for nom, (couleurs, motifs) in TORTUES.items():
        img = base.copy()
        teinter(img, couleurs)
        for boite, motif in zip(EXTRA[nom], motifs):
            if motif is None:                       # l'anse du panier : un simple brin d'osier
                motif = osier
            peindre(img, boite, motif)
        img.save(T + 'entities/%s.png' % nom)


# ------------------------------------------------------------------ la fleur de lotus : memes roses qu'avant, en volume
PAL = {'a': 'A01488', 'b': 'C61AA6', 'c': 'E81CC4', 'd': 'FF38FF', 'e': 'FF7BF2', 'f': 'FFC4F6', 'r': 'FF28B0', 'j': 'FFD75E', 'o': 'E8A02A',
       'v': '1E6B2C', 'w': '2E8B3A', 'x': '46A84C', 'y': '74C760'}


def dessin(lignes):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, l in enumerate(lignes):
        for x, c in enumerate(l):
            if c in PAL:
                img.putpixel((x, y), hx(PAL[c]) + (255,))
    return img


PETALE = ['.......ff.......',
          '......feef......',
          '.....feddef.....',
          '.....eddcde.....',
          '....eddrcdde....',
          '....eddrrcde....',
          '...eddcrrcdde...',
          '...edccrrccde...',
          '...edcbrrbcde...',
          '...cdcbrrbcdc...',
          '....dcbrrbcd....',
          '....ccbrrbcc....',
          '.....cbbbbc.....',
          '.....bbaabb.....',
          '......baab......',
          '.......aa.......']

BOUTON = ['................',
          '.......ff.......',
          '..f....ee....f..',
          '..ef..eede..fe..',
          '..dde.edde.edd..',
          '..cdd.edce.ddc..',
          '..cddeddcdeddc..',
          '...cdeddcdedc...',
          '...cddrccrddc...',
          '...bcdrccrdcb...',
          '....cdrrrrdc....',
          '....bcrjjrcb....',
          '.....bjoojb.....',
          '.....abooba.....',
          '......vwwv......',
          '......vwwv......']

FEUILLE = ['................',
           '....xxxxx.......',
           '..xxwwwwyxx.....',
           '.xwwwwywwwwx....',
           '.xwwwwwywww..xx.',
           'xwyyyywwyw..xwwx',
           'xwwwwwyyy..xwywx',
           'xwwwwwwyyyyywwwx',
           'xwwwyyyywwwywwwx',
           'xwyywwwwywwwywwx',
           '.xwwwwwwwywwwyx.',
           '.xwwwwwwwwywwwx.',
           '..xvwwwwwwwywx..',
           '...xvvwwwwwxx...',
           '.....xxxxxx.....',
           '................']

ICONE = ['................',
         '.......f........',
         '......fef.......',
         '..f...ede...f...',
         '..ef.fddcf.fe...',
         '..ede.edce.edc..',
         'f.cddeddcdeddc.f',
         'efbcdeddcdedcbfe',
         'cdebdedrrdedbedc',
         '.cddecdrrdcedc..',
         '..bcddcrjrcddcb.',
         '...bccdjojdccb..',
         'xw..bbcrorcbb.wx',
         '.xwwvaabbbaavwx.',
         '..xyywwvvwwyyx..',
         '....xxxxxxxx....']


def plan(de, a, face_, texture, rotation=None):
    e = {'from': de, 'to': a, 'shade': False, 'faces': {f: {'texture': texture, 'uv': uv} for f, uv in face_.items()}}
    if rotation:
        e['rotation'] = {'origin': rotation[0], 'axis': rotation[1], 'angle': rotation[2]}
    return e


def modele_lotus():
    s = {'north': [0, 0, 16, 16], 'south': [0, 0, 16, 16]}
    t = {'east': [0, 0, 16, 16], 'west': [0, 0, 16, 16]}
    el = [plan([0, 0.4, 0], [16, 0.4, 16], {'up': [0, 0, 16, 16], 'down': [0, 16, 16, 0]}, '#feuille')]
    # 4 grands petales couches vers l'exterieur, 4 petales dresses a 45 degres, le bouton au centre
    el += [plan([3, 0.8, 7], [13, 10.8, 7], s, '#petale', ([8, 0.8, 7], 'x', -45)), plan([3, 0.8, 9], [13, 10.8, 9], s, '#petale', ([8, 0.8, 9], 'x', 45)),
           plan([7, 0.8, 3], [7, 10.8, 13], t, '#petale', ([7, 0.8, 8], 'z', 45)), plan([9, 0.8, 3], [9, 10.8, 13], t, '#petale', ([9, 0.8, 8], 'z', -45))]
    el += [plan([3.5, 1, 6.5], [12.5, 11.5, 6.5], s, '#petale', ([8, 1, 6.5], 'x', -22.5)), plan([3.5, 1, 9.5], [12.5, 11.5, 9.5], s, '#petale', ([8, 1, 9.5], 'x', 22.5)),
           plan([6.5, 1, 3.5], [6.5, 11.5, 12.5], t, '#petale', ([6.5, 1, 8], 'z', 22.5)), plan([9.5, 1, 3.5], [9.5, 11.5, 12.5], t, '#petale', ([9.5, 1, 8], 'z', -22.5))]
    y45 = lambda: ([8, 8, 8], 'y', 45)
    el += [plan([1, 0.5, 8], [15, 14.5, 8], s, '#bouton', y45()), plan([8, 0.5, 1], [8, 14.5, 15], t, '#bouton', y45())]
    return {'parent': 'block/block', 'ambientocclusion': False, 'textures': {'petale': 'lemopemodv2:blocks/lotus_petale',
            'bouton': 'lemopemodv2:blocks/lotus_bouton', 'feuille': 'lemopemodv2:blocks/lotus_feuille', 'particle': 'lemopemodv2:blocks/lotus_petale'}, 'elements': el}


def lotus():
    dessin(PETALE).save(T + 'blocks/lotus_petale.png')
    dessin(BOUTON).save(T + 'blocks/lotus_bouton.png')
    dessin(FEUILLE).save(T + 'blocks/lotus_feuille.png')
    dessin(ICONE).save(T + 'items/fleur_de_lotus.png')
    json.dump(modele_lotus(), open(A + 'models/block/fleuredelotus.json', 'w'), indent=1)
    json.dump({'parent': 'item/generated', 'textures': {'layer0': 'lemopemodv2:items/fleur_de_lotus'}},
              open(A + 'models/item/fleuredelotus.json', 'w'), indent=2)


if __name__ == '__main__':
    tortues()
    lotus()
    print('ok')
