"""Seves des arbres, collecteur de seve et autel des offrandes (13 decembre 2026).
Genere textures, modeles, etats de bloc et recettes. Lancer depuis la racine : python3 outils/elfes/seves.py"""
import json, os, sys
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

# --- le cercle eveille (retour du 16 decembre). SeveElfes.verifier() remplace, quand le cercle est entier :
# briques moussues -> pierre de la Sylve, briques sculptees -> pierre sculptee (noeud celte), buches -> bois blanchi
# aux glyphes, fleurs -> portail de lumiere. Second retour du 16 : « trop flashy, plat, unicolore » -> couleurs douces,
# ombres, relief, plus de neon. (Plus tard : le vrai bois du biome elfe blanchi par un rituel, et une pierre elfe ou naine.)
import math
import random as _rnd


def _b(r, c, e):
    return tuple(max(0, min(255, int(v + r.randint(-e, e)))) for v in c) + (255,)


def _m(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


PIERRE = (176, 178, 164)    # pierre claire, un peu chaude
OMBRE = (118, 120, 108)
CLAIR = (204, 204, 190)
MOUSSE = (104, 128, 84)
MOUSSE2 = (132, 152, 98)
GRAVURE = (92, 100, 86)     # creux d'une gravure
ARGENT = (196, 206, 184)    # filet d'argent dans la gravure (doux, pas lumineux)
OR = (184, 162, 112)        # or vieilli
BOIS = (214, 208, 192)      # bois blanchi
BOIS_OMBRE = (168, 160, 142)


def pierre_sylve():
    """Briques claires a biseaux (arete haute eclairee, arete basse ombree), mousse par plaques, un noeud grave."""
    r = _rnd.Random(16)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            rang = y // 4
            dec = 0 if rang % 2 else 4
            joint = y % 4 == 3 or (x + dec) % 8 == 7
            if joint:
                c = _b(r, OMBRE, 4)
            elif y % 4 == 0 or (x + dec) % 8 == 0:
                c = _b(r, CLAIR, 4)
            elif y % 4 == 2 or (x + dec) % 8 == 6:
                c = _b(r, _m(PIERRE, OMBRE, 0.3), 4)
            else:
                c = _b(r, PIERRE, 5)
            # mousse : plaques douces qui coulent dans les joints du bas
            n = math.sin(x * 0.9 + y * 0.4) + math.cos(x * 0.3 - y * 0.8) + (y - 8) * 0.12
            if n > 1.25:
                c = _b(r, MOUSSE if joint else MOUSSE2, 6)
            im.putpixel((x, y), c)
    # un petit noeud celte grave sur une brique (une boucle et deux lacets)
    for x, y in ((10, 5), (11, 4), (12, 5), (11, 6), (10, 6), (12, 6), (9, 5), (13, 5)):
        im.putpixel((x, y), GRAVURE + (255,))
    for x, y in ((11, 5), (10, 4), (12, 4)):
        im.putpixel((x, y), ARGENT + (255,))
    return im


def _noeud(im, r, x0, y0, n, creux, filet):
    """Un noeud celte (deux boucles entrelacees) grave dans un carre de n pixels."""
    c = (n - 1) / 2.0
    for y in range(n):
        for x in range(n):
            u, v = (x - c) / c, (y - c) / c
            # trois anneaux entrelaces (triquetra) : un creux sombre bordé d'un filet clair en haut a gauche
            da = [abs(math.hypot(u - cx, v - cy) - 0.5) for cx, cy in ((0, -0.3), (-0.3, 0.25), (0.3, 0.25))]
            if min(da) < 0.13:
                im.putpixel((x0 + x, y0 + y), creux + (255,))
            elif min(da) < 0.26 and (u + v) < 0.3:
                im.putpixel((x0 + x, y0 + y), filet + (255,))


def pierre_sylve_sculptee():
    """Panneau de pierre claire sculpte en relief d'une fougere elfique (retour du 21 decembre : le noeud celte
    faisait une tache sombre). La gravure est en creux : fond sombre, bord eclaire en bas a droite, ombre en haut
    a gauche, comme une vraie sculpture eclairee d'en haut. Cadre a biseau, coins de mousse, pas de couleur vive."""
    r = _rnd.Random(17)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                c = _b(r, OMBRE, 4)
            elif x == 1 or y == 1:
                c = _b(r, CLAIR, 4)          # biseau eclaire en haut a gauche
            elif x == 14 or y == 14:
                c = _b(r, _m(PIERRE, OMBRE, 0.45), 4)
            else:
                c = _b(r, _m(PIERRE, CLAIR, 0.25 + 0.03 * (14 - y) / 2), 4)
            im.putpixel((x, y), c)
    # la fougere : une tige qui ondule et 4 paires de folioles qui s'affinent vers le haut
    creux = set()
    for y in range(3, 14):
        creux.add((7 + (1 if y in (5, 6) else 0), y))
    for k, (y, l) in enumerate(((11, 4), (9, 4), (7, 3), (5, 2))):
        tx = 7 + (1 if y in (5, 6) else 0)
        for i in range(1, l + 1):
            creux.add((tx - i, y - (i + 1) // 2))
            creux.add((tx + i, y - (i + 1) // 2))
    creux.add((7, 2))
    fond = _m(GRAVURE, PIERRE, 0.25)
    for (x, y) in creux:
        im.putpixel((x, y), _b(r, fond, 3))
    for (x, y) in creux:
        if (x + 1, y + 1) not in creux and 2 <= x + 1 <= 13 and 2 <= y + 1 <= 13:
            im.putpixel((x + 1, y + 1), _b(r, CLAIR, 3))          # lumiere sur la levre basse du creux
        if (x - 1, y - 1) not in creux and 2 <= x - 1 and 2 <= y - 1:
            im.putpixel((x - 1, y - 1), _b(r, _m(PIERRE, OMBRE, 0.35), 3))  # ombre portee en haut
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):              # quatre petits clous d'or vieilli
        im.putpixel((x, y), _b(r, OR, 4))
    for x, y in ((1, 13), (2, 14), (1, 14), (3, 14), (14, 2), (13, 1)):   # un peu de mousse aux coins
        im.putpixel((x, y), _b(r, MOUSSE, 6))
    return im


def bois_sylve():
    """Bois blanchi : fibres verticales ombrees, une bande de glyphes graves et deux cercles d'or vieilli."""
    r = _rnd.Random(18)
    cote = Image.new('RGBA', (16, 16))
    fibres = [r.uniform(-1, 1) for _ in range(16)]
    for y in range(16):
        for x in range(16):
            k = 0.5 + 0.5 * math.sin(x * 1.3 + fibres[x] * 2)
            c = _b(r, _m(BOIS, BOIS_OMBRE, 0.15 + 0.35 * k), 3)
            if r.random() < 0.05:
                c = _b(r, BOIS_OMBRE, 4)   # noeuds de l'ecorce
            cote.putpixel((x, y), c)
    for x in range(16):
        cote.putpixel((x, 2), _b(r, OR, 5))
        cote.putpixel((x, 3), _b(r, _m(OR, BOIS_OMBRE, 0.5), 4))
        cote.putpixel((x, 12), _b(r, _m(OR, BOIS, 0.3), 4))
        cote.putpixel((x, 13), _b(r, OR, 5))
    # glyphes : une frise d'entrelacs entre les deux cercles
    for x in range(16):
        for y in range(5, 11):
            t = (y - 5) / 5.0
            v1 = abs((x % 8) / 7.0 - t) < 0.16
            v2 = abs((x % 8) / 7.0 - (1 - t)) < 0.16
            if v1 or v2:
                dessus = v1 if (x // 8) % 2 == 0 else v2
                cote.putpixel((x, y), (ARGENT if dessus else GRAVURE) + (255,))
    dessus = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d > 6.9:
                c = _b(r, BOIS_OMBRE, 4)
            elif d > 6.0:
                c = _b(r, OR, 4)
            else:
                c = _b(r, _m(BOIS, (226, 220, 204), 0.5 + 0.5 * math.sin(d * 2.2)), 3)
            dessus.putpixel((x, y), c)
    _noeud(dessus, r, 4, 4, 8, BOIS_OMBRE, OR)
    return cote, dessus


def portail_sylve(images=16):
    """Bande d'images animees : une eau de lumiere vert d'eau qui tourne doucement, avec des points d'etoile."""
    r = _rnd.Random(19)
    bande = Image.new('RGBA', (16, 16 * images))
    etoiles = [(r.randint(0, 15), r.randint(0, 15), r.uniform(0, 6.28)) for _ in range(7)]
    for f in range(images):
        ph = f * 2 * math.pi / images
        for y in range(16):
            for x in range(16):
                # ondes qui se raccordent d'un bloc a l'autre (motif periodique sur 16 pixels)
                k = 2 * math.pi / 16
                t = 0.5 + 0.25 * math.sin(k * (x + y) - ph) + 0.25 * math.sin(k * (x - 2 * y) + ph * 2 + math.sin(k * x * 2))
                c = _m((44, 92, 88), (128, 196, 170), t * 0.8)
                bande.putpixel((x, f * 16 + y), _b(r, c, 3))
        for x, y, p in etoiles:
            if math.sin(ph * 2 + p) > 0.4:
                bande.putpixel((x, f * 16 + y), (222, 244, 226, 255))
    return bande


# Dessins du proprietaire (20 decembre) : pierre de sylve, bois blanchi au glyphe et surface du portail
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'blocs_peuples'))
from tuiles import tuile  # noqa: E402


def portail_anime(images=16):
    """Le portail dessine, anime : une vague de lumiere tourne doucement le long de sa spirale."""
    base = tuile('portail_autel')
    bande = Image.new('RGBA', (16, 16 * images))
    for f in range(images):
        ph = f * 2 * math.pi / images
        for y in range(16):
            for x in range(16):
                c = base.getpixel((x, y))
                l = (0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]) / 255.0
                k = 0.88 + 0.16 * math.sin(l * 9.0 - ph)
                bande.putpixel((x, f * 16 + y), tuple(max(0, min(255, int(v * k))) for v in c[:3]) + (255,))
    return bande


tuile('pierre_sylve').save(R + 'textures/blocks/pierre_sylve.png')
pierre_sylve_sculptee().save(R + 'textures/blocks/pierre_sylve_sculptee.png')
_c, _d = bois_sylve()
tuile('bois_blanchi_glyphe').save(R + 'textures/blocks/bois_sylve.png')
_d.save(R + 'textures/blocks/bois_sylve_dessus.png')
portail_anime().save(R + 'textures/blocks/portail_sylve.png')
with open(R + 'textures/blocks/portail_sylve.png.mcmeta', 'w') as f:
    json.dump({"animation": {"frametime": 3, "interpolate": True}}, f)
for nom in ('pierre_sylve', 'pierre_sylve_sculptee'):
    ecrire(R + 'models/block/%s.json' % nom, {"parent": "block/cube_all", "textures": {"all": "lemopemodv2:blocks/" + nom}})
ecrire(R + 'models/block/bois_sylve.json', {"parent": "block/cube_column", "textures": {"side": "lemopemodv2:blocks/bois_sylve",
       "end": "lemopemodv2:blocks/bois_sylve_dessus"}})
ecrire(R + 'models/block/portail_sylve.json', {"parent": "block/block", "textures": {"particle": "lemopemodv2:blocks/portail_sylve",
       "p": "lemopemodv2:blocks/portail_sylve"}, "elements": [{"from": [0, 0, 0], "to": [16, 2, 16], "faces": {
           "up": {"texture": "#p"}, "down": {"texture": "#p", "cullface": "down"},
           "north": {"texture": "#p", "uv": [0, 14, 16, 16]}, "south": {"texture": "#p", "uv": [0, 14, 16, 16]},
           "east": {"texture": "#p", "uv": [0, 14, 16, 16]}, "west": {"texture": "#p", "uv": [0, 14, 16, 16]}}}]})
for nom in ('pierre_sylve', 'pierre_sylve_sculptee', 'bois_sylve', 'portail_sylve'):
    ecrire(R + 'blockstates/%s.json' % nom, {"variants": {"": {"model": "lemopemodv2:block/" + nom}}})
    if os.path.exists(R + 'models/item/%s.json' % nom):
        os.remove(R + 'models/item/%s.json' % nom)   # plus d'objet : ces blocs n'existent que dans un cercle eveille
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
