"""Fabrique textures, modeles 3D et etats des plats poses (pain, tartes, pizza...).

Chaque plat a 4 modeles : entier, puis 1, 2, 3 parts mangees.
Relancer depuis la racine du depot :
    python3 outils/aliments/fabriquer.py src/main/resources/assets/lemopemodv2
"""
import json, os, random, sys
from PIL import Image

A = sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources/assets/lemopemodv2'
DT = os.path.join(A, 'textures', 'blocks', 'aliments')
os.makedirs(DT, exist_ok=True)


# ---------------------------------------------------------------- textures
def cl(c):
    return tuple(max(0, min(255, int(v))) for v in c)


def mix(a, b, t):
    return cl([a[i] + (b[i] - a[i]) * t for i in range(3)])


def bruit(base, var, graine, motif=None):
    r = random.Random(graine)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            d = r.uniform(-var, var)
            c = cl([base[0] + d, base[1] + d * 0.9, base[2] + d * 0.8])
            if motif:
                c = motif(x, y, c, r) or c
            im.putpixel((x, y), c + (255,) if len(c) == 3 else c)
    return im


TEX = {}


def tex(nom, im):
    TEX[nom] = im
    im.save(os.path.join(DT, nom + '.png'))


def fab_textures():
    # bois de planche a decouper / plateau
    def grain(x, y, c, r):
        if y % 4 == 0:
            return mix(c, (90, 55, 25), 0.45)
        if r.random() < 0.08:
            return mix(c, (120, 75, 35), 0.4)
    tex('planche', bruit((178, 128, 72), 10, 1, grain))
    tex('plateau_osier', bruit((196, 150, 85), 8, 2, lambda x, y, c, r: mix(c, (120, 80, 35), 0.5) if (x + (y // 2) * 2) % 4 == 0 else None))
    # croute de pain et mie
    tex('croute', bruit((184, 116, 48), 14, 3, lambda x, y, c, r: mix(c, (120, 66, 22), 0.5) if r.random() < 0.12 else None))

    def croute_dessus(x, y, c, r):
        if (x + y) % 6 == 0 and 2 < y < 14:
            return mix(c, (238, 205, 140), 0.7)   # entailles
        if r.random() < 0.06:
            return (245, 238, 225)                # farine
    tex('croute_dessus', bruit((176, 106, 42), 12, 4, croute_dessus))
    tex('mie', bruit((242, 226, 180), 8, 5, lambda x, y, c, r: mix(c, (205, 180, 125), 0.6) if r.random() < 0.15 else None))
    # brioche doree et brillante
    tex('brioche', bruit((212, 136, 46), 10, 6, lambda x, y, c, r: mix(c, (250, 200, 110), 0.6) if r.random() < 0.08 else None))
    tex('brioche_cote', bruit((206, 128, 44), 8, 7, lambda x, y, c, r: mix(c, (150, 85, 25), 0.45) if x % 3 == 0 else None))
    tex('mie_brioche', bruit((250, 224, 150), 7, 8, lambda x, y, c, r: mix(c, (225, 190, 110), 0.6) if r.random() < 0.12 else None))

    # assiette en faience blanche a liseré bleu
    def assiette(x, y, c, r):
        if x in (0, 15) or y in (0, 15):
            return (70, 100, 170)
        if x in (1, 14) or y in (1, 14):
            return (235, 238, 240)
    tex('assiette', bruit((240, 240, 235), 3, 9, assiette))
    tex('assiette_cote', bruit((70, 100, 170), 4, 10))
    # croissant : couches feuilletees en biais
    tex('croissant', bruit((214, 146, 58), 8, 11, lambda x, y, c, r: mix(c, (160, 92, 28), 0.55) if (x + y) % 3 == 0 else None))
    tex('feuillete', bruit((226, 166, 74), 7, 12, lambda x, y, c, r: mix(c, (168, 100, 32), 0.5) if y % 2 == 0 else None))
    tex('chocolat', bruit((78, 42, 22), 8, 13, lambda x, y, c, r: (120, 72, 44) if r.random() < 0.05 else None))
    tex('choux', bruit((204, 144, 72), 10, 14, lambda x, y, c, r: mix(c, (150, 95, 40), 0.4) if r.random() < 0.15 else None))
    tex('glacage', bruit((70, 38, 20), 5, 15, lambda x, y, c, r: (130, 85, 55) if y == 7 and x % 3 else None))
    # pizza
    def pizza(x, y, c, r):
        for (px, py) in ((3, 3), (10, 4), (6, 9), (12, 11), (3, 13)):
            if (x - px) ** 2 + (y - py) ** 2 <= 2:
                return (150, 36, 28) if (x - px) ** 2 + (y - py) ** 2 < 2 else (120, 26, 20)
        if r.random() < 0.05:
            return (60, 130, 40)    # basilic
        if r.random() < 0.18:
            return (200, 60, 35)    # tomate
    tex('pizza', bruit((244, 204, 100), 12, 16, pizza))
    tex('pizza_bord', bruit((206, 140, 66), 10, 17, lambda x, y, c, r: mix(c, (130, 70, 25), 0.6) if r.random() < 0.12 else None))

    def coupe(couches, graine, var=6):
        # couches : liste (y_bas, y_haut, couleur) en hauteur du bloc (0 = sol)
        def m(x, y, c, r):
            h = 15 - y
            for a, b, col in couches:
                if a <= h < b:
                    d = r.uniform(-var, var)
                    return cl([col[0] + d, col[1] + d, col[2] + d])
        return bruit((240, 240, 240), 0, graine, m)
    tex('pizza_coupe', coupe([(0, 2, (226, 180, 104)), (2, 3, (205, 70, 40)), (3, 16, (244, 204, 100))], 18))
    # tartes
    tex('pate', bruit((222, 170, 92), 8, 19, lambda x, y, c, r: mix(c, (170, 112, 50), 0.4) if r.random() < 0.1 else None))
    tex('pate_cote', bruit((214, 160, 84), 6, 20, lambda x, y, c, r: mix(c, (160, 100, 45), 0.5) if x % 2 == 0 else None))
    tex('tarte_choco', bruit((70, 36, 18), 6, 21, lambda x, y, c, r: (125, 80, 50) if (x == y + 2 or x == y + 3) and 3 < x < 12 else None))
    tex('tarte_citron', bruit((246, 222, 92), 7, 22, lambda x, y, c, r: (225, 180, 90) if r.random() < 0.05 else None))

    def fraise(x, y, c, r):
        if (x // 4 + y // 4) % 2 == 0 and 0 < x % 4 < 4 and 0 < y % 4 < 4:
            return (210, 30, 40) if r.random() > 0.15 else (250, 230, 120)
        return mix(c, (250, 240, 225), 0.2)
    tex('tarte_fraise', bruit((236, 210, 175), 6, 23, fraise))
    tex('fraise', bruit((210, 30, 40), 10, 24, lambda x, y, c, r: (250, 230, 120) if r.random() < 0.12 else None))
    tex('coupe_choco', coupe([(0, 2, (210, 158, 84)), (2, 16, (75, 40, 20))], 25))
    tex('coupe_citron', coupe([(0, 2, (210, 158, 84)), (2, 16, (246, 222, 92))], 26))
    tex('coupe_fraise', coupe([(0, 2, (210, 158, 84)), (2, 3, (248, 236, 205)), (3, 16, (210, 30, 40))], 27))
    # poulet roti
    tex('poulet', bruit((196, 112, 42), 14, 28, lambda x, y, c, r: (236, 170, 90) if r.random() < 0.1 else (mix(c, (120, 60, 20), 0.5) if r.random() < 0.08 else None)))
    tex('chair', bruit((238, 214, 180), 8, 29, lambda x, y, c, r: mix(c, (210, 170, 130), 0.5) if y % 3 == 0 else None))
    tex('os', bruit((240, 234, 214), 6, 30))
    tex('patate', bruit((222, 170, 74), 12, 31, lambda x, y, c, r: (170, 110, 40) if r.random() < 0.15 else None))
    tex('carotte', bruit((232, 120, 32), 10, 32))
    tex('herbe', bruit((70, 140, 50), 18, 33))
    # coq au vin en cocotte
    tex('fonte', bruit((58, 58, 64), 8, 34, lambda x, y, c, r: (85, 85, 92) if r.random() < 0.06 else None))
    tex('sauce_vin', bruit((96, 26, 30), 8, 36, lambda x, y, c, r: (160, 70, 60) if r.random() < 0.06 else None))
    tex('champignon', bruit((206, 180, 150), 8, 37))
    tex('meringue', bruit((248, 244, 232), 6, 40, lambda x, y, c, r: (226, 178, 110) if y < 5 and r.random() < 0.3 else None))
    tex('lame', bruit((200, 205, 210), 6, 38))
    tex('manche', bruit((70, 44, 26), 6, 39))


def fab_textures2():
    tex('verre', bruit((205, 232, 240), 6, 50, lambda x, y, c, r: (245, 252, 255) if x in (2, 3) else None))
    for n, c, g in (('glace_vanille', (250, 238, 200), 51), ('glace_choco', (110, 66, 40), 52), ('glace_fraise', (244, 150, 170), 53),
                    ('glace_pistache', (178, 214, 130), 54)):
        tex(n, bruit(c, 8, g, lambda x, y, c, r: mix(c, (255, 255, 255), 0.3) if r.random() < 0.08 else None))
    tex('gaufrette', bruit((224, 176, 100), 6, 55, lambda x, y, c, r: mix(c, (170, 120, 60), 0.6) if x % 3 == 0 or y % 3 == 0 else None))
    tex('donut', bruit((214, 150, 76), 8, 56))
    tex('glacage_rose', bruit((246, 140, 180), 6, 57, lambda x, y, c, r: [(255, 255, 255), (90, 200, 230), (250, 220, 70)][r.randrange(3)] if r.random() < 0.1 else None))
    tex('glacage_blanc', bruit((246, 240, 230), 4, 58, lambda x, y, c, r: (120, 70, 40) if (x + 2 * y) % 7 == 0 else None))
    tex('crepe', bruit((236, 196, 120), 8, 59, lambda x, y, c, r: mix(c, (190, 130, 60), 0.6) if r.random() < 0.15 else None))
    tex('crepe_dessus', bruit((236, 196, 120), 8, 60, lambda x, y, c, r: (90, 48, 24) if (x + y) % 5 == 0 or (x - y) % 7 == 0 else None))
    tex('crepe_cote', bruit((238, 210, 150), 6, 61, lambda x, y, c, r: mix(c, (190, 135, 65), 0.5) if y % 2 == 0 else None))
    tex('camembert', bruit((246, 244, 236), 6, 62, lambda x, y, c, r: (225, 210, 180) if r.random() < 0.1 else None))
    tex('camembert_coeur', bruit((250, 228, 150), 6, 63, lambda x, y, c, r: (246, 244, 236) if y < 2 or y > 13 else None))
    tex('boite_bois', bruit((228, 200, 150), 6, 64, lambda x, y, c, r: mix(c, (190, 150, 100), 0.5) if x % 5 == 0 else None))
    tex('pain_mie', bruit((236, 200, 140), 8, 65, lambda x, y, c, r: (176, 116, 56) if x in (0, 15) or y in (0, 15) else None))
    tex('gratin', bruit((240, 196, 90), 12, 66, lambda x, y, c, r: (176, 110, 40) if r.random() < 0.18 else None))
    tex('jambon', bruit((236, 150, 150), 8, 67, lambda x, y, c, r: (250, 220, 215) if r.random() < 0.08 else None))
    tex('fromage', bruit((250, 214, 90), 8, 68))
    tex('salade', bruit((110, 186, 70), 16, 69))
    tex('baguette', bruit((200, 130, 56), 12, 70, lambda x, y, c, r: mix(c, (240, 200, 140), 0.6) if (x + y) % 6 == 0 else None))
    for n, c, g in (('macaron_rose', (244, 156, 186), 71), ('macaron_vert', (170, 210, 120), 72), ('macaron_violet', (170, 130, 200), 73),
                    ('macaron_jaune', (250, 220, 110), 74), ('macaron_marron', (150, 96, 62), 75)):
        tex(n, bruit(c, 6, g))
    tex('ganache', bruit((246, 236, 222), 5, 76))
    tex('boite_noire', bruit((30, 30, 34), 4, 77, lambda x, y, c, r: (200, 160, 60) if x in (0, 15) or y in (0, 15) else None))
    tex('glacage_cafe', bruit((156, 110, 70), 6, 78))
    tex('creme', bruit((252, 248, 238), 4, 79))


# ---------------------------------------------------------------- modeles
class B:
    """Pave : coordonnees 0..16, textures par face, regles de disparition."""

    def __init__(self, x1, y1, z1, x2, y2, z2, t, cote=None, dessus=None, dessous=None, coupe=None, tranche=False,
                 mange_a=None, rot=None):
        self.c = [x1, y1, z1, x2, y2, z2]
        self.t, self.cote, self.dessus, self.dessous = t, cote or t, dessus or t, dessous or t
        self.coupe, self.tranche, self.mange_a, self.rot = coupe, tranche, mange_a, rot


def element(b, k, z_coupe):
    x1, y1, z1, x2, y2, z2 = b.c
    if b.mange_a is not None and k >= b.mange_a:
        return None
    coupe = False
    if b.tranche and z_coupe is not None:
        if z2 <= z_coupe + 0.01:
            return None
        if z1 < z_coupe:
            z1, coupe = z_coupe, True
    elif b.tranche is False and z_coupe is not None and b.mange_a is None and getattr(b, 'suit', False):
        if (z1 + z2) / 2 < z_coupe:
            return None
    f = {}
    for nom in ('north', 'south', 'east', 'west', 'up', 'down'):
        t = {'up': b.dessus, 'down': b.dessous}.get(nom, b.cote)
        if nom == 'north' and coupe:
            t = b.coupe or 'mie'
        f[nom] = {'texture': '#' + t}
    e = {'from': [x1, y1, z1], 'to': [x2, y2, z2], 'faces': f}
    if b.rot:
        e['rotation'] = b.rot
    return e


def deco(b):
    b.suit = True
    return b


def plat(nom, paves, zone=None, particule=None):
    """zone = (z_debut, z_fin) de la partie tranchee : coupe depuis l'avant (nord)."""
    for k in range(4):
        zc = None
        if zone:
            zc = zone[0] + (zone[1] - zone[0]) * k / 4 if k else None
        els = [e for e in (element(b, k, zc) for b in paves) if e]
        texs = sorted({f['texture'][1:] for e in els for f in e['faces'].values()})
        m = {'textures': {t: 'lemopemodv2:blocks/aliments/' + t for t in texs}, 'elements': els}
        m['textures']['particle'] = 'lemopemodv2:blocks/aliments/' + (particule or paves[-1].t)
        suf = '' if k == 0 else '_part%d' % k
        json.dump(m, open(os.path.join(A, 'models', 'block', nom + suf + '.json'), 'w'), indent=1)
    v = {}
    for k in range(4):
        for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
            d = {'model': 'lemopemodv2:block/' + nom + ('' if k == 0 else '_part%d' % k)}
            if y:
                d['y'] = y
            v['facing=%s,parts_mangees=%d' % (f, k)] = d
    json.dump({'variants': v}, open(os.path.join(A, 'blockstates', nom + '.json'), 'w'), indent=1)
    item = {'parent': 'lemopemodv2:block/' + nom,
            'display': {'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.375, 0.375, 0.375]},
                        'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 3, 0], 'scale': [0.5, 0.5, 0.5]},
                        'gui': {'rotation': [30, 225, 0], 'translation': [0, 2, 0], 'scale': [0.9, 0.9, 0.9]},
                        'ground': {'translation': [0, 3, 0], 'scale': [0.4, 0.4, 0.4]},
                        'fixed': {'scale': [0.6, 0.6, 0.6]}}}
    json.dump(item, open(os.path.join(A, 'models', 'item', nom + '.json'), 'w'), indent=1)


def assiette(x1, z1, x2, z2, h=0.5):
    return B(x1, 0, z1, x2, h, z2, 'assiette', cote='assiette_cote')


def fab_modeles():
    # Pain de campagne sur sa planche, avec un couteau a pain
    plat('pain', [
        B(3, 0, 1, 13, 1, 15, 'planche'),
        B(11.5, 1, 3, 12.5, 1.5, 11, 'lame'), B(11.5, 1, 11, 12.5, 2, 14, 'manche'),
        B(4.5, 1, 2.5, 10.5, 5, 13.5, 'croute', dessus='croute_dessus', tranche=True, coupe='mie'),
        B(5.5, 5, 3.5, 9.5, 6.5, 12.5, 'croute', dessus='croute_dessus', tranche=True, coupe='mie'),
    ], zone=(2.5, 13.5), particule='croute')
    # Brioche a tete sur assiette
    plat('brioche', [
        assiette(2, 2, 14, 14),
        B(4, 0.5, 4, 12, 5, 12, 'brioche_cote', dessus='brioche', tranche=True, coupe='mie_brioche'),
        B(5, 5, 5, 11, 7, 11, 'brioche', tranche=True, coupe='mie_brioche'),
        B(6.5, 7, 6.5, 9.5, 9.5, 9.5, 'brioche', tranche=True, coupe='mie_brioche'),
    ], zone=(4, 12), particule='brioche')
    # Plateau de 4 croissants
    pav = [B(1, 0, 1, 15, 1, 15, 'plateau_osier'), B(1, 1, 1, 15, 1.5, 2, 'plateau_osier'), B(1, 1, 14, 15, 1.5, 15, 'plateau_osier')]
    for i, (cx, cz) in enumerate(((4.5, 4.5), (11.5, 4.5), (4.5, 11.5), (11.5, 11.5))):
        pav += [B(cx - 1.5, 1, cz - 1.5, cx + 1.5, 3.2, cz + 1.5, 'croissant', mange_a=i + 1),
                B(cx - 3, 1, cz - 1, cx - 1.5, 2.4, cz + 0.6, 'croissant', mange_a=i + 1,
                  rot={'angle': -22.5, 'axis': 'y', 'origin': [cx - 1.5, 1, cz]}),
                B(cx + 1.5, 1, cz - 1, cx + 3, 2.4, cz + 0.6, 'croissant', mange_a=i + 1,
                  rot={'angle': 22.5, 'axis': 'y', 'origin': [cx + 1.5, 1, cz]})]
    plat('croissant', pav, particule='croissant')
    # Plateau de 4 pains au chocolat
    pav = [B(1, 0, 1, 15, 1, 15, 'plateau_osier'), B(1, 1, 1, 15, 1.5, 2, 'plateau_osier'), B(1, 1, 14, 15, 1.5, 15, 'plateau_osier')]
    for i, (cx, cz) in enumerate(((4.5, 5), (11.5, 5), (4.5, 11), (11.5, 11))):
        pav.append(B(cx - 2.5, 1, cz - 1.8, cx + 2.5, 3, cz + 1.8, 'feuillete', dessus='croissant', mange_a=i + 1))
        pav.append(B(cx - 2.6, 1.6, cz - 0.6, cx + 2.6, 2.4, cz + 0.6, 'chocolat', mange_a=i + 1))
    plat('pain_au_choco', pav, particule='feuillete')
    # 4 eclairs au chocolat sur une assiette
    pav = [assiette(1, 1.5, 15, 14.5)]
    for i in range(4):
        x = 2.5 + i * 3
        pav.append(B(x, 0.5, 3, x + 2.2, 2.3, 13, 'choux', mange_a=4 - i))
        pav.append(B(x + 0.2, 2.3, 3.2, x + 2, 2.9, 12.8, 'glacage', mange_a=4 - i))
    plat('eclaire_au_choco', pav, particule='choux')
    # Pizza sur sa pelle en bois
    plat('pizza', [
        B(0.5, 0, 0.5, 15.5, 1, 15.5, 'planche'),
        B(1.5, 1, 1.5, 14.5, 2, 14.5, 'pizza_bord', dessus='pizza', tranche=True, coupe='pizza_coupe'),
        B(1.5, 2, 1.5, 14.5, 2.8, 2.5, 'pizza_bord', tranche=True, coupe='pizza_bord'),
        B(1.5, 2, 13.5, 14.5, 2.8, 14.5, 'pizza_bord', tranche=True, coupe='pizza_bord'),
        B(1.5, 2, 2.5, 2.5, 2.8, 13.5, 'pizza_bord', tranche=True, coupe='pizza_bord'),
        B(13.5, 2, 2.5, 14.5, 2.8, 13.5, 'pizza_bord', tranche=True, coupe='pizza_bord'),
    ], zone=(1.5, 14.5), particule='pizza')

    def tarte(nom, garniture, coupe, extra=()):
        p = [assiette(1, 1, 15, 15),
             B(2.5, 0.5, 2.5, 13.5, 3, 13.5, 'pate_cote', dessus=garniture, dessous='pate', tranche=True, coupe=coupe),
             B(2.5, 3, 2.5, 13.5, 3.6, 3.5, 'pate', cote='pate_cote', tranche=True, coupe='pate'),
             B(2.5, 3, 12.5, 13.5, 3.6, 13.5, 'pate', cote='pate_cote', tranche=True, coupe='pate'),
             B(2.5, 3, 3.5, 3.5, 3.6, 12.5, 'pate', cote='pate_cote', tranche=True, coupe='pate'),
             B(12.5, 3, 3.5, 13.5, 3.6, 12.5, 'pate', cote='pate_cote', tranche=True, coupe='pate')]
        plat(nom, p + list(extra), zone=(2.5, 13.5), particule=garniture)
    tarte('tarte_au_choco', 'tarte_choco', 'coupe_choco')
    tarte('tarte_au_citron', 'tarte_citron', 'coupe_citron',
          [deco(B(x, 3, z, x + 1.5, 4, z + 1.5, 'meringue')) for x, z in ((5, 5), (9.5, 5), (7.2, 7.4), (5, 9.5), (9.5, 9.5))])
    tarte('tarte_au_fraise', 'tarte_fraise', 'coupe_fraise',
          [deco(B(x, 3, z, x + 1.6, 4.2, z + 1.6, 'fraise')) for x, z in ((4.5, 4.5), (7.2, 4.5), (9.9, 4.5), (4.5, 7.2), (7.2, 7.2), (9.9, 7.2), (4.5, 9.9), (7.2, 9.9), (9.9, 9.9))])
    # Poulet roti avec pommes de terre et carottes
    plat('poulet', [
        B(1, 0, 2, 15, 0.6, 14, 'assiette', cote='assiette_cote'),
        B(4.5, 0.6, 3.5, 11.5, 5.5, 11, 'poulet', tranche=True, coupe='chair'),
        B(5.5, 5.5, 4.5, 10.5, 6.8, 10, 'poulet', tranche=True, coupe='chair'),
        # cuisses
        B(3, 1, 8, 5, 4.5, 12, 'poulet', mange_a=1), B(3.5, 2.2, 12, 4.5, 3.2, 14, 'os', mange_a=1),
        B(11, 1, 8, 13, 4.5, 12, 'poulet', mange_a=2), B(11.5, 2.2, 12, 12.5, 3.2, 14, 'os', mange_a=2),
        # ailes
        B(3.5, 2.5, 4, 4.5, 4.5, 7, 'poulet', mange_a=3), B(11.5, 2.5, 4, 12.5, 4.5, 7, 'poulet', mange_a=3),
        # garniture
        B(2, 0.6, 3, 4, 2, 5, 'patate', mange_a=2), B(12, 0.6, 12.5, 14, 2, 13.8, 'patate', mange_a=3),
        B(1.8, 0.6, 12.6, 3.4, 1.6, 13.8, 'carotte', mange_a=1), B(12.2, 0.6, 3, 14, 1.6, 4.2, 'carotte', mange_a=2),
        B(6.5, 0.6, 12, 9.5, 1.4, 13.6, 'herbe'),
    ], zone=(3.5, 11), particule='poulet')
    # Coq au vin dans sa cocotte en fonte
    pav = [B(3, 0, 3, 13, 1, 13, 'fonte'),
           B(2.5, 1, 2.5, 13.5, 7, 3.5, 'fonte'), B(2.5, 1, 12.5, 13.5, 7, 13.5, 'fonte'),
           B(2.5, 1, 3.5, 3.5, 7, 12.5, 'fonte'), B(12.5, 1, 3.5, 13.5, 7, 12.5, 'fonte'),
           B(1.2, 5.5, 6.5, 2.5, 6.5, 9.5, 'fonte'), B(13.5, 5.5, 6.5, 14.8, 6.5, 9.5, 'fonte')]
    for k, h in enumerate((6.2, 5, 3.8, 2.6)):
        b = B(3.5, 1, 3.5, 12.5, h, 12.5, 'sauce_vin', mange_a=k + 1)
        b.mange_avant = k   # visible seulement a l'etape k
        pav.append(b)
    pav += [B(5, 4, 5, 8, 6.9, 8, 'poulet', mange_a=1), B(8.5, 3.5, 7.5, 11, 6.6, 10.5, 'poulet', mange_a=2),
            B(5, 2.5, 9, 7.5, 5.4, 11.5, 'poulet', mange_a=3), B(9, 2, 4.5, 11, 4.2, 6.5, 'poulet', mange_a=4),
            B(9.5, 5.8, 4.5, 11, 6.5, 6, 'champignon', mange_a=1), B(4.5, 5.8, 9.5, 5.7, 6.4, 10.7, 'champignon', mange_a=1),
            B(7.6, 4.4, 9.2, 8.6, 5.2, 10.2, 'carotte', mange_a=2), B(6, 3.2, 6, 7, 4, 7, 'champignon', mange_a=3)]
    plat('coq_au_vin', pav, particule='sauce_vin')


def fab_modeles2():
    # Coupe de glace : 4 boules qui disparaissent une a une
    plat('coupe_de_glace', [
        B(6, 0, 6, 10, 0.6, 10, 'verre'), B(7.3, 0.6, 7.3, 8.7, 3, 8.7, 'verre'),
        B(4.5, 3, 4.5, 11.5, 4, 11.5, 'verre'),
        B(4.5, 4, 4.5, 11.5, 6.5, 5.3, 'verre'), B(4.5, 4, 10.7, 11.5, 6.5, 11.5, 'verre'),
        B(4.5, 4, 5.3, 5.3, 6.5, 10.7, 'verre'), B(10.7, 4, 5.3, 11.5, 6.5, 10.7, 'verre'),
        B(5.3, 4, 5.3, 10.7, 5.8, 10.7, 'glace_vanille', mange_a=4),
        B(5.4, 5.8, 5.4, 8, 8.2, 8, 'glace_choco', mange_a=3), B(8, 5.8, 5.4, 10.6, 8.2, 8, 'glace_fraise', mange_a=2),
        B(6.6, 5.8, 8, 9.4, 8.4, 10.6, 'glace_pistache', mange_a=1), B(6.8, 8.2, 6.6, 8.2, 10.4, 7, 'gaufrette', mange_a=1),
        B(7.6, 8.4, 9, 8.4, 9, 9.8, 'fraise', mange_a=1),
    ], particule='glace_vanille')
    # Assiette de 4 donuts
    pav = [assiette(1.5, 1.5, 14.5, 14.5)]
    glac = ['glacage_rose', 'glacage', 'glacage_blanc', 'glacage_rose']
    for i, (cx, cz) in enumerate(((5, 5), (11, 5), (5, 11), (11, 11))):
        g = glac[i]
        for (a, b, c, d) in ((-2.5, -2.5, 2.5, -1), (-2.5, 1, 2.5, 2.5), (-2.5, -1, -1, 1), (1, -1, 2.5, 1)):
            pav.append(B(cx + a, 0.5, cz + b, cx + c, 2.3, cz + d, 'donut', dessus=g, mange_a=4 - i))
    plat('donuts', pav, particule='glacage_rose')
    # Pile de crepes au chocolat (se tranche)
    plat('crepe', [assiette(2, 2, 14, 14)] + [
        B(3.5 - (i % 2) * 0.3, 0.5 + i * 0.7, 3.5 - (i % 2) * 0.3, 12.5 + (i % 2) * 0.3, 1.2 + i * 0.7, 12.5 + (i % 2) * 0.3,
          'crepe_cote', dessus='crepe_dessus' if i == 6 else 'crepe', tranche=True, coupe='crepe_cote') for i in range(7)
    ] + [deco(B(7, 5.4, 7, 9, 6, 9, 'creme'))], zone=(3.2, 12.8), particule='crepe')
    # Camembert dans sa boite en bois
    plat('camenbert', [
        B(3, 0, 3, 13, 1, 13, 'boite_bois'),
        B(3, 1, 3, 13, 2, 3.5, 'boite_bois'), B(3, 1, 12.5, 13, 2, 13, 'boite_bois'),
        B(3, 1, 3.5, 3.5, 2, 12.5, 'boite_bois'), B(12.5, 1, 3.5, 13, 2, 12.5, 'boite_bois'),
        B(3.6, 1, 3.6, 12.4, 3.5, 12.4, 'camembert', tranche=True, coupe='camembert_coeur'),
    ], zone=(3.6, 12.4), particule='camembert')
    # 2 croque-monsieur coupes en deux
    pav = [assiette(1.5, 1.5, 14.5, 14.5)]
    for i, (x, z) in enumerate(((3, 3), (3, 8.5), (8.5, 3), (8.5, 8.5))):
        m = 4 - i
        pav += [B(x, 0.5, z, x + 4.5, 1.5, z + 4.5, 'pain_mie', mange_a=m), B(x + 0.2, 1.5, z + 0.2, x + 4.3, 2.1, z + 4.3, 'jambon', mange_a=m),
                B(x, 2.1, z, x + 4.5, 3.1, z + 4.5, 'pain_mie', mange_a=m), B(x - 0.1, 3.1, z - 0.1, x + 4.6, 3.6, z + 4.6, 'gratin', mange_a=m)]
    plat('croque_monsieur', pav, particule='gratin')
    # Boite de 12 macarons, 4 rangees de 3
    pav = [B(2, 0, 1, 14, 1, 15, 'boite_noire'), B(2, 1, 1, 14, 2, 1.6, 'boite_noire'), B(2, 1, 14.4, 14, 2, 15, 'boite_noire'),
           B(2, 1, 1.6, 2.6, 2, 14.4, 'boite_noire'), B(13.4, 1, 1.6, 14, 2, 14.4, 'boite_noire')]
    coul = ['macaron_rose', 'macaron_vert', 'macaron_violet', 'macaron_jaune', 'macaron_marron', 'macaron_rose']
    for r_ in range(4):
        for c_ in range(3):
            x, z = 3 + c_ * 3.5, 2.2 + r_ * 3.2
            t = coul[(r_ * 3 + c_) % 6]
            m = r_ + 1
            pav += [B(x, 1, z, x + 2.8, 1.9, z + 2.8, t, mange_a=m), B(x + 0.2, 1.9, z + 0.2, x + 2.6, 2.4, z + 2.6, 'ganache', mange_a=m),
                    B(x, 2.4, z, x + 2.8, 3.3, z + 2.8, t, mange_a=m)]
    plat('macaron', pav, particule='macaron_rose')
    # 2 religieuses (chocolat et cafe)
    pav = [assiette(2, 2, 14, 14)]
    for j, (cx, cz, g) in enumerate(((5.5, 8, 'glacage'), (10.5, 8, 'glacage_cafe'))):
        haut, bas = (1, 2) if j == 0 else (3, 4)
        pav += [B(cx - 2.2, 0.5, cz - 2.2, cx + 2.2, 3.5, cz + 2.2, 'choux', dessus=g, mange_a=bas),
                B(cx - 2.4, 3.1, cz - 2.4, cx + 2.4, 3.6, cz + 2.4, g, mange_a=bas),
                B(cx - 1.4, 3.6, cz - 1.4, cx + 1.4, 4.4, cz + 1.4, 'creme', mange_a=haut),
                B(cx - 1.3, 4.4, cz - 1.3, cx + 1.3, 6.4, cz + 1.3, 'choux', dessus=g, mange_a=haut),
                B(cx - 0.4, 6.4, cz - 0.4, cx + 0.4, 7, cz + 0.4, 'creme', mange_a=haut)]
    plat('religieuse', pav, particule='choux')
    # Planche avec 2 sandwichs baguette coupes en deux
    pav = [B(1.5, 0, 2, 14.5, 1, 14, 'planche')]
    for i, (x, z1, z2) in enumerate(((3, 3, 8), (3, 8.4, 13.4), (9, 3, 8), (9, 8.4, 13.4))):
        m = 4 - i
        pav += [B(x, 1, z1, x + 4, 2.2, z2, 'baguette', mange_a=m), B(x - 0.3, 2.2, z1 + 0.2, x + 4.3, 2.6, z2 - 0.2, 'salade', mange_a=m),
                B(x + 0.1, 2.6, z1 + 0.2, x + 3.9, 3.1, z2 - 0.2, 'jambon', mange_a=m),
                B(x + 0.2, 3.1, z1 + 0.2, x + 3.8, 3.4, z2 - 0.2, 'fromage', mange_a=m), B(x, 3.4, z1, x + 4, 4.8, z2, 'baguette', mange_a=m)]
    plat('sandwitch', pav, particule='baguette')


_element_orig = element


def element(b, k, zc):  # noqa: F811  sauce : une seule hauteur par etape
    if hasattr(b, 'mange_avant') and k != b.mange_avant:
        return None
    return _element_orig(b, k, zc)


if __name__ == '__main__':
    fab_textures()
    fab_textures2()
    fab_modeles()
    fab_modeles2()
    print('ok :', len(TEX), 'textures')
