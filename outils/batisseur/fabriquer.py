"""Les outils de construction : images, modeles et recettes des baguettes de batisseur et du baton d'architecte.

    python3 outils/batisseur/fabriquer.py        (depuis la racine du depot)

Le code Java est dans src/main/java/net/mcreator/lemopemod/batisseur/.
"""
import json

from PIL import Image

RES = 'src/main/resources'
A = RES + '/assets/lemopemodv2'
M = 'lemopemodv2:'

# un petit bloc vu de trois quarts, tenu par quatre griffes au bout d'un manche
DESSIN = """
.........kk.....
.......kkTTkk...
......kTTTTTTk..
.....gkLTTTTRkg.
.....GkLLTTRRkG.
.....gkLLLRRRkg.
......kLLLRRRk..
.....gGkLLRRkGg.
....kmgGkkkkGg..
...kMmkggGGg....
..kMmkk.ggg.....
.gMmk...........
.GgMk...........
kMGgk...........
kmMk............
.kk.............
"""
BOIS = {'k': (46, 28, 16), 'M': (176, 130, 80), 'm': (122, 84, 48)}
SOMBRE = {'k': (24, 22, 38), 'M': (112, 100, 150), 'm': (66, 58, 98)}
# dessus, gauche et droite du bloc, puis les griffes claires et sombres
TONS = {
    'baguette_batisseur_bois': (BOIS, (206, 166, 108), (164, 122, 74), (126, 90, 52), (150, 142, 110), (104, 98, 74)),
    'baguette_batisseur_cuivre': (BOIS, (252, 196, 146), (214, 128, 78), (164, 84, 48), (232, 160, 106), (170, 88, 50)),
    'baguette_batisseur_givrelithe': (SOMBRE, (226, 250, 255), (132, 208, 240), (76, 146, 206), (190, 232, 250), (104, 160, 206)),
    'baguette_batisseur_oricron': (SOMBRE, (255, 190, 84), (232, 98, 34), (158, 40, 24), (214, 180, 120), (138, 100, 62)),
    'baton_architecte': (SOMBRE, (190, 255, 236), (70, 208, 190), (38, 132, 146), (255, 216, 110), (196, 138, 44)),
}
RECETTES = {
    'baguette_batisseur_bois': (['.PP', '.BP', 'B.F'], {'P': '#minecraft:planks', 'B': 'minecraft:stick', 'F': M + 'fibreortie'}),
    'baguette_batisseur_cuivre': (['.CC', '.AC', 'C..'], {'C': M + 'coopperingot', 'A': M + 'baguette_batisseur_bois'}),
    'baguette_batisseur_givrelithe': (['.GG', '.AG', 'G..'], {'G': M + 'givrelitheitem', 'A': M + 'baguette_batisseur_cuivre'}),
    'baguette_batisseur_oricron': (['.OO', '.AO', 'O..'], {'O': M + 'lingot_oricron', 'A': M + 'baguette_batisseur_givrelithe'}),
}


def ecrire(chemin, d):
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)


for nom, (manche, haut, gauche, droite, clair, sombre) in TONS.items():
    pal = dict(manche, T=haut, L=gauche, R=droite, g=sombre, G=clair)
    im = Image.new('RGBA', (16, 16))
    for y, l in enumerate(DESSIN.strip('\n').split('\n')):
        assert len(l) == 16, (y, l)
        for x, c in enumerate(l):
            if c != '.':
                im.putpixel((x, y), pal[c] + (255,))
    # un reflet sur le dessus du bloc
    for x, y in ((9, 1), (8, 2), (9, 2)):
        im.putpixel((x, y), tuple(min(255, v + 40) for v in haut) + (255,))
    im.save(A + '/textures/items/' + nom + '.png')
    ecrire(A + '/models/item/' + nom + '.json', {'parent': 'item/handheld', 'textures': {'layer0': M + 'items/' + nom}})

for nom, (motif, cles) in RECETTES.items():
    ecrire(RES + '/data/lemopemodv2/recipes/' + nom + '.json', {
        'type': 'minecraft:crafting_shaped', 'pattern': [l.replace('.', ' ') for l in motif],
        'key': {k: ({'tag': v[1:]} if v[0] == '#' else {'item': v}) for k, v in cles.items()}, 'result': {'item': M + nom, 'count': 1}})
