"""Seves des arbres, collecteur de seve et autel des offrandes (13 decembre 2026).
Genere textures, modeles, etats de bloc et recettes. Lancer depuis la racine : python3 outils/elfes/seves.py"""
import json, os
from PIL import Image

R = 'src/main/resources/assets/lemopemodv2/'
D = 'src/main/resources/data/lemopemodv2/'

def ecrire(chemin, obj):
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)

def hexa(c):
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))

def nuance(c, k):
    return tuple(max(0, min(255, int(v * k))) for v in c) + (255,)

# fiole : verre (G), bouchon de liege (L), liquide (S) avec reflet (H) et ombre (O)
FIOLE = [
    "................",
    "......LLLL......",
    "......LLLL......",
    ".......GG.......",
    ".......GG.......",
    "......GSSG......",
    ".....GSSSSG.....",
    "....GSHSSSSG....",
    "...GSHSSSSSSG...",
    "...GSHSSSSSOG...",
    "...GSSSSSSSOG...",
    "...GSSSSSSOOG...",
    "....GSSSSOOG....",
    ".....GGGGGG.....",
    "................",
    "................"]

SEVES = {  # nom : couleur du liquide
    'seve_chene': 'C8902E', 'seve_bouleau': 'E8C878', 'resine_sapin': 'D49A1E', 'latex_acajou': 'EDE6D2',
    'gomme_acacia': 'E07A2A', 'seve_chene_noir': '5A3A26', 'seve_carmin': 'B0283C', 'seve_biscornue': '2AA898'}

for nom, c in SEVES.items():
    c = hexa(c)
    im = Image.new('RGBA', (16, 16))
    for y, ligne in enumerate(FIOLE):
        for x, ch in enumerate(ligne):
            p = {'L': (150, 108, 66, 255), 'G': (200, 225, 235, 200), 'S': nuance(c, 1.0), 'H': nuance(c, 1.35), 'O': nuance(c, 0.7)}.get(ch)
            if p:
                im.putpixel((x, y), p)
    im.save(R + 'textures/items/' + nom + '.png')
    ecrire(R + 'models/item/' + nom + '.json', {"parent": "item/generated", "textures": {"layer0": "lemopemodv2:items/" + nom}})

# texture du collecteur : douelles de bois cerclees de fer, seve doree dessus
im = Image.new('RGBA', (16, 16))
for y in range(16):
    for x in range(16):
        bois = (128 + (x % 4 == 0) * -24 + (y * 7 + x * 3) % 9, 88 + (x % 4 == 0) * -18, 50, 255)
        im.putpixel((x, y), bois)
for y in (3, 12):
    for x in range(16):
        im.putpixel((x, y), (120, 120, 128, 255))
im.save(R + 'textures/blocks/collecteur_seve.png')
im = Image.new('RGBA', (16, 16))
for y in range(16):
    for x in range(16):
        im.putpixel((x, y), (216 + (x * y) % 20, 150 + (x + y) % 14, 40, 255))
im.save(R + 'textures/blocks/collecteur_seve_seve.png')

# collecteur : facing nord = la buche est au sud. Seau + bec qui entre dans l'ecorce. Niveau = hauteur de seve.
def collecteur(niveau):
    els = [
        {"from": [5, 3, 10], "to": [11, 4, 15], "faces": {f: {"texture": "#bois"} for f in ("north", "south", "east", "west", "up", "down")}},
        {"from": [5, 4, 10], "to": [6, 9, 15], "faces": {f: {"texture": "#bois"} for f in ("north", "south", "east", "west", "up", "down")}},
        {"from": [10, 4, 10], "to": [11, 9, 15], "faces": {f: {"texture": "#bois"} for f in ("north", "south", "east", "west", "up", "down")}},
        {"from": [6, 4, 10], "to": [10, 9, 11], "faces": {f: {"texture": "#bois"} for f in ("north", "south", "east", "west", "up", "down")}},
        {"from": [6, 4, 14], "to": [10, 9, 15], "faces": {f: {"texture": "#bois"} for f in ("north", "south", "east", "west", "up", "down")}},
        {"from": [7.5, 9, 12], "to": [8.5, 10, 16], "faces": {f: {"texture": "#fer"} for f in ("north", "south", "east", "west", "up", "down")}},
    ]
    if niveau:
        h = 4 + niveau * 1.5
        els.append({"from": [6, 4, 11], "to": [10, h, 14], "faces": {"up": {"texture": "#seve"}}})
    return {"parent": "block/block", "textures": {"particle": "lemopemodv2:blocks/collecteur_seve", "bois": "lemopemodv2:blocks/collecteur_seve",
            "fer": "minecraft:block/iron_block", "seve": "lemopemodv2:blocks/collecteur_seve_seve"}, "elements": els}

var = {}
for n in range(4):
    ecrire(R + 'models/block/collecteur_seve_%d.json' % n, collecteur(n))
    for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
        v = {"model": "lemopemodv2:block/collecteur_seve_%d" % n}
        if y:
            v["y"] = y
        var['facing=%s,niveau=%d' % (f, n)] = v
ecrire(R + 'blockstates/collecteur_seve.json', {"variants": var})
ecrire(R + 'models/item/collecteur_seve.json', {"parent": "lemopemodv2:block/collecteur_seve_3"})

# autel des offrandes (retour du 13 decembre au soir) : une vasque sur une colonne, au centre du « cercle des offrandes »,
# une structure a motif comme le portail de l'End (voir SeveElfes.manque()) :
#   B M C M B   B = colonne de 2 buches, M = briques moussues, C = briques sculptees, f = fleurs, A = autel
#   M f f f M
#   C f A f C
#   M f f f M
#   B M C M B
def boite(a, b, t):
    return {"from": a, "to": b, "faces": {f: {"texture": t} for f in ("north", "south", "east", "west", "up", "down")}}

autel = {"parent": "block/block", "textures": {"particle": "minecraft:block/mossy_stone_bricks", "pierre": "minecraft:block/mossy_stone_bricks",
         "sculpte": "minecraft:block/chiseled_stone_bricks", "racine": "lemopemodv2:blocks/autel_sylve_ecorce",
         "cristal": "lemopemodv2:blocks/autel_sylve_cristal", "eau": "lemopemodv2:blocks/autel_sylve_dessus"},
         "elements": [boite([1, 0, 1], [15, 2, 15], "#pierre"), boite([3, 2, 3], [13, 3, 13], "#pierre"),
                      boite([4, 3, 4], [12, 9, 12], "#sculpte"),
                      boite([2, 9, 2], [14, 10, 14], "#pierre"),
                      # la vasque : un fond et quatre rebords
                      boite([1, 10, 1], [15, 14, 3], "#pierre"), boite([1, 10, 13], [15, 14, 15], "#pierre"),
                      boite([1, 10, 3], [3, 14, 13], "#pierre"), boite([13, 10, 3], [15, 14, 13], "#pierre"),
                      {"from": [3, 12.5, 3], "to": [13, 12.5, 13], "faces": {"up": {"texture": "#eau"}}},
                      boite([3, 10, 3], [13, 12, 13], "#pierre"),
                      # racines de la Sylve qui s'enroulent sur la colonne et le rebord, un eclat de cristal au milieu
                      boite([3, 2, 5], [4, 10, 6], "#racine"), boite([12, 2, 10], [13, 10, 11], "#racine"),
                      boite([10, 2, 3], [11, 7, 4], "#racine"), boite([5, 5, 12], [6, 10, 13], "#racine"),
                      boite([0, 13, 2], [1, 14, 7], "#racine"), boite([15, 13, 9], [16, 14, 14], "#racine"),
                      boite([7, 12, 7], [9, 15, 9], "#cristal")]}
ecrire(R + 'models/block/autel_offrandes.json', autel)

# --- le cercle eveille (retour du 16 decembre : « une fois la structure posee a 100 %, que les blocs changent pour
# devenir plus elfiques ») : SeveElfes.verifier() remplace les briques moussues, les briques sculptees et les buches
# par ces trois blocs, et la vasque de l'autel prend la meme pierre.
import random as _rnd

PIERRE = (206, 210, 194)   # pierre claire de la Sylve, un peu verte
JOINT = (120, 132, 110)
MOUSSE = (96, 150, 70)
OR = (226, 196, 110)
LUEUR = (150, 250, 170)


def _b(r, c, e):
    return tuple(max(0, min(255, v + r.randint(-e, e))) for v in c) + (255,)


def pierre_sylve():
    r = _rnd.Random(16)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            rang = y // 4
            joint = y % 4 == 3 or (x + (0 if rang % 2 else 4)) % 8 == 7
            c = _b(r, JOINT if joint else PIERRE, 7)
            if not joint and y % 4 == 0:
                c = _b(r, (222, 226, 212), 5)   # arete eclairee
            if not joint and r.random() < 0.10 + 0.18 * (y > 10):
                c = _b(r, MOUSSE, 12)
            im.putpixel((x, y), c)
    # une liane lumineuse qui serpente dans les joints
    for x in range(16):
        y = 7 + int(round(2.4 * __import__('math').sin(x * 0.75)))
        im.putpixel((x, y), LUEUR + (255,))
        if x % 4 == 1:
            im.putpixel((x, max(0, y - 1)), (110, 200, 110, 255))  # petite feuille
    return im


def pierre_sylve_sculptee():
    r = _rnd.Random(17)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            bord = x in (0, 15) or y in (0, 15)
            cadre = x in (1, 14) or y in (1, 14)
            c = _b(r, JOINT, 5) if bord else _b(r, OR, 8) if cadre else _b(r, PIERRE, 6)
            im.putpixel((x, y), c)
    # une feuille de la Sylve gravee au centre, nervure lumineuse
    for y in range(3, 13):
        t = (y - 3) / 9.0
        demi = int(round(3.6 * __import__('math').sin(3.1416 * t)))
        for x in range(8 - demi, 8 + demi):
            im.putpixel((x, y), _b(r, (88, 160, 92), 8))
        im.putpixel((7, y), LUEUR + (255,))
        im.putpixel((8, y), LUEUR + (255,))
    for y in (6, 9):  # nervures secondaires
        for k in (1, 2):
            im.putpixel((7 - k, y + k - 1), (190, 255, 200, 255))
            im.putpixel((8 + k, y + k - 1), (190, 255, 200, 255))
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
        im.putpixel((x, y), LUEUR + (255,))
    return im


def bois_sylve():
    """Bois d'argent (comme un bouleau des elfes) entoure d'une liane lumineuse et de cercles d'or."""
    r = _rnd.Random(18)
    cote = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            c = _b(r, (214, 216, 204), 6)
            if (x * 5 + y * 2) % 11 == 0 or r.random() < 0.06:
                c = _b(r, (150, 150, 140), 8)  # stries de l'ecorce
            cote.putpixel((x, y), c)
    for x in range(16):
        cote.putpixel((x, 1), _b(r, OR, 6))
        cote.putpixel((x, 14), _b(r, OR, 6))
    for y in range(2, 14):  # liane en spirale
        x = (y * 2 + 3) % 16
        cote.putpixel((x, y), LUEUR + (255,))
        cote.putpixel(((x + 1) % 16, y), (80, 160, 80, 255))
    dessus = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d > 6.8:
                c = _b(r, (214, 216, 204), 6)
            elif d < 1.6:
                c = LUEUR + (255,)
            elif int(d) % 2 == 0:
                c = _b(r, (232, 222, 190), 5)
            else:
                c = _b(r, OR, 6)
            dessus.putpixel((x, y), c)
    return cote, dessus


pierre_sylve().save(R + 'textures/blocks/pierre_sylve.png')
pierre_sylve_sculptee().save(R + 'textures/blocks/pierre_sylve_sculptee.png')
_c, _d = bois_sylve()
_c.save(R + 'textures/blocks/bois_sylve.png')
_d.save(R + 'textures/blocks/bois_sylve_dessus.png')
for nom in ('pierre_sylve', 'pierre_sylve_sculptee'):
    ecrire(R + 'models/block/%s.json' % nom, {"parent": "block/cube_all", "textures": {"all": "lemopemodv2:blocks/" + nom}})
ecrire(R + 'models/block/bois_sylve.json', {"parent": "block/cube_column", "textures": {"side": "lemopemodv2:blocks/bois_sylve",
       "end": "lemopemodv2:blocks/bois_sylve_dessus"}})
for nom in ('pierre_sylve', 'pierre_sylve_sculptee', 'bois_sylve'):
    ecrire(R + 'blockstates/%s.json' % nom, {"variants": {"": {"model": "lemopemodv2:block/" + nom}}})
    ecrire(R + 'models/item/%s.json' % nom, {"parent": "lemopemodv2:block/" + nom})

eveille = json.loads(json.dumps(autel))
eveille["textures"].update({"particle": "lemopemodv2:blocks/pierre_sylve", "pierre": "lemopemodv2:blocks/pierre_sylve",
                            "sculpte": "lemopemodv2:blocks/pierre_sylve_sculptee"})
ecrire(R + 'models/block/autel_offrandes_eveille.json', eveille)
ecrire(R + 'blockstates/autel_offrandes.json', {"variants": {"eveille=false": {"model": "lemopemodv2:block/autel_offrandes"},
                                                             "eveille=true": {"model": "lemopemodv2:block/autel_offrandes_eveille"}}})
ecrire(R + 'models/item/autel_offrandes.json', {"parent": "lemopemodv2:block/autel_offrandes"})

# recettes
ecrire(D + 'recipes/elfe_collecteur_seve.json', {"type": "minecraft:crafting_shaped", "pattern": ["N", "P", "B"],
       "key": {"N": {"item": "minecraft:iron_nugget"}, "P": {"tag": "minecraft:planks"}, "B": {"item": "minecraft:bowl"}},
       "result": {"item": "lemopemodv2:collecteur_seve"}})
ecrire(D + 'recipes/elfe_autel_offrandes.json', {"type": "minecraft:crafting_shaped", "pattern": ["FEF", "MSM", "MMM"],
       "key": {"F": {"tag": "minecraft:small_flowers"}, "E": {"item": "minecraft:emerald"}, "S": {"item": "lemopemodv2:seve_chene"},
               "M": {"item": "minecraft:mossy_stone_bricks"}},
       "result": {"item": "lemopemodv2:autel_offrandes"}})
print('ok')
