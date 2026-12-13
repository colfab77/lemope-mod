"""Stockage : tiroirs (couleur du bois par teinte), controleur, coffres, ameliorations et kits.
Ecrit textures, modeles, etats de blocs, recettes et noms (lang).
Usage : python3 outils/stockage/fabriquer.py"""
import json
import os
import random
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'agriculture'))
import fabriquer as F  # noqa: E402
from pixel import Toile, ramp, hx, mix  # noqa: E402
from objets import fini  # noqa: E402

A = F.A
R = os.path.join(F.RACINE, 'src/main/resources/data/lemopemodv2')
TB = os.path.join(A, 'textures/blocks/stockage')
TI = os.path.join(A, 'textures/items/stockage')
w = F.ecrire_json
ROT = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
METAUX = {'cuivre': '#c87533', 'fer': '#b8b8be', 'or': '#e8c040', 'mithril': '#8fd8e8'}


def ecrire(t, chemin):
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    t.image().save(chemin)


def gris_bois(graine=1):
    """Planches en gris clair : le jeu les teinte avec la couleur du bois."""
    r = random.Random(graine)
    t = Toile()
    for y in range(16):
        for x in range(16):
            v = 200 + r.randint(-10, 10) + (8 if (x + y * 3) % 7 == 0 else 0)
            if y % 4 == 3:
                v = 140
            if (x + (y // 4) * 5) % 16 == 0:
                v = 150
            t.put(x, y, (v, v, v))
    return t


def face_tiroir(cases):
    t = gris_bois(cases + 10)
    panneaux = {1: [(1, 1, 14, 14)], 2: [(1, 1, 14, 6), (1, 9, 14, 6)],
                4: [(1, 1, 6, 6), (9, 1, 6, 6), (1, 9, 6, 6), (9, 9, 6, 6)]}[cases]
    for x in range(16):
        for y in range(16):
            t.put(x, y, (225, 225, 225))
    for (x0, y0, lw, lh) in panneaux:
        for x in range(x0, x0 + lw):
            for y in range(y0, y0 + lh):
                bord = x in (x0, x0 + lw - 1) or y in (y0, y0 + lh - 1)
                v = 120 if bord else 175 + ((x * 5 + y * 3) % 4) * 4
                t.put(x, y, (v, v, v))
    return t, panneaux


def poignees(panneaux):
    t = Toile()
    M = ramp('#c8c8d0')
    for (x0, y0, lw, lh) in panneaux:
        cx = x0 + lw // 2
        y = y0 + 1
        for x in range(cx - 1, cx + 1):
            t.put(x, y, M[3])
        t.put(cx - 2, y, M[1]); t.put(cx + 1, y, M[1])
    return t


def tiroirs():
    ecrire(gris_bois(), os.path.join(TB, 'tiroir_bois.png'))
    for n, nom in ((1, 'tiroir_simple'), (2, 'tiroir_double'), (4, 'tiroir_quadruple')):
        f, pan = face_tiroir(n)
        ecrire(f, os.path.join(TB, 'tiroir_face_%d.png' % n))
        ecrire(poignees(pan), os.path.join(TB, 'tiroir_poignees_%d.png' % n))
        tex = {'b': 'lemopemodv2:blocks/stockage/tiroir_bois', 'f': 'lemopemodv2:blocks/stockage/tiroir_face_%d' % n,
               'h': 'lemopemodv2:blocks/stockage/tiroir_poignees_%d' % n, 'particle': 'lemopemodv2:blocks/stockage/tiroir_bois'}
        faces = {d: {'texture': '#b', 'tintindex': 0} for d in ('south', 'east', 'west', 'up', 'down')}
        faces['north'] = {'texture': '#f', 'tintindex': 0}
        e = [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': faces},
             {'from': [0, 0, -0.02], 'to': [16, 16, -0.01], 'faces': {'north': {'texture': '#h'}}}]
        w(os.path.join(A, 'models/block', nom + '.json'), {'parent': 'block/block', 'textures': tex, 'elements': e})
        w(os.path.join(A, 'blockstates', nom + '.json'), {'variants': {'facing=' + f: ({'model': 'lemopemodv2:block/' + nom, 'y': r} if r else
                                                                                        {'model': 'lemopemodv2:block/' + nom}) for f, r in ROT.items()}})
        w(os.path.join(A, 'models/item', nom + '.json'), {'parent': 'lemopemodv2:block/' + nom})


def bruit(base, graine, var=0.12):
    r = random.Random(graine)
    t = Toile()
    C = ramp(base, ecart=var)
    for x in range(16):
        for y in range(16):
            t.put(x, y, C[r.choice((1, 2, 2, 3))])
    return t


def cadre(t, couleur, ep=1):
    M = ramp(couleur, ecart=0.2)
    for x in range(16):
        for y in range(16):
            if x < ep or y < ep or x > 15 - ep or y > 15 - ep:
                t.put(x, y, M[3] if (x + y) % 2 else M[2])
    return t


def coffre(nom, corps, metal, emblème=None, front_extra=None):
    cote = cadre(bruit(corps, 3), metal)
    haut = cadre(bruit(corps, 4), metal)
    face = cadre(bruit(corps, 5), metal)
    M = ramp(metal, ecart=0.2)
    for x in range(6, 10):
        for y in range(5, 10):
            face.put(x, y, M[2] if (x in (6, 9) or y in (5, 9)) else M[3])
    face.put(7, 7, (30, 30, 30)); face.put(8, 7, (30, 30, 30)); face.put(7, 8, (30, 30, 30))
    if front_extra:
        front_extra(face)
    for t, s in ((cote, 'cote'), (haut, 'haut'), (face, 'face')):
        ecrire(t, os.path.join(TB, '%s_%s.png' % (nom, s)))
    w(os.path.join(A, 'models/block', nom + '.json'), {'parent': 'block/orientable', 'textures': {
        'top': 'lemopemodv2:blocks/stockage/%s_haut' % nom, 'side': 'lemopemodv2:blocks/stockage/%s_cote' % nom,
        'front': 'lemopemodv2:blocks/stockage/%s_face' % nom}})
    w(os.path.join(A, 'blockstates', nom + '.json'), {'variants': {'facing=' + f: ({'model': 'lemopemodv2:block/' + nom, 'y': r} if r else
                                                                                   {'model': 'lemopemodv2:block/' + nom}) for f, r in ROT.items()}})
    w(os.path.join(A, 'models/item', nom + '.json'), {'parent': 'lemopemodv2:block/' + nom})


def glace(face):
    for x in range(2, 14):
        face.put(x, 12, (170, 220, 240)); face.put(x, 13, (200, 235, 250))


def coffres():
    for m, c in METAUX.items():
        coffre('coffre_' + m, '#%02x%02x%02x' % mix(c, (40, 40, 45), 0.45) if m != 'fer' else '#6a6a70', c)
    coffre('coffre_guilde', '#7a4a2a', '#e8c040')
    coffre('garde_manger', '#9a7a4a', '#7a9ab0', front_extra=glace)
    t = cadre(bruit('#6a6a6a', 7), '#3a3a3a', 2)
    for x in range(5, 11):
        for y in range(5, 11):
            t.put(x, y, ramp('#40c8a0')[3 if (x + y) % 3 else 4])
    ecrire(t, os.path.join(TB, 'controleur_tiroirs.png'))
    w(os.path.join(A, 'models/block/controleur_tiroirs.json'), {'parent': 'block/cube_all', 'textures': {'all': 'lemopemodv2:blocks/stockage/controleur_tiroirs'}})
    w(os.path.join(A, 'blockstates/controleur_tiroirs.json'), {'variants': {'': {'model': 'lemopemodv2:block/controleur_tiroirs'}}})
    w(os.path.join(A, 'models/item/controleur_tiroirs.json'), {'parent': 'lemopemodv2:block/controleur_tiroirs'})


def plaque(couleur, texte=None):
    t = Toile()
    M = ramp(couleur, ecart=0.22)
    t.forme([(x, y) for x in range(3, 13) for y in range(4, 12)], M)
    for x in range(3, 13):
        t.put(x, 4, M[4])
    for (x, y) in ((4, 5), (11, 5), (4, 10), (11, 10)):
        t.put(x, y, M[0])
    if texte:
        for (x, y) in texte:
            t.put(x, y, (40, 30, 20))
    return fini(t)


X = [(6, 7), (8, 9), (6, 9), (8, 7), (7, 8)]


def objet(nom, t):
    ecrire(t, os.path.join(TI, nom + '.png'))
    w(os.path.join(A, 'models/item', nom + '.json'), {'parent': 'item/generated', 'textures': {'layer0': 'lemopemodv2:items/stockage/' + nom}})


def verrou():
    t = Toile()
    M = ramp('#e8c040', ecart=0.2)
    for x in range(5, 11):
        t.put(x, 4, (150, 150, 160))
    for y in range(4, 8):
        t.put(5, y, (150, 150, 160)); t.put(10, y, (150, 150, 160))
    t.forme([(x, y) for x in range(4, 12) for y in range(8, 14)], M)
    t.put(7, 10, (40, 30, 20)); t.put(8, 10, (40, 30, 20)); t.put(7, 11, (40, 30, 20))
    return fini(t)


def vide_tout():
    t = Toile()
    for x in range(16):
        for y in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d < 6:
                v = int(20 + 40 * (d / 6))
                t.put(x, y, (v + 20, v // 2, v + 50) if int(d * 2 + x * 0.3) % 2 else (v, v // 3, v + 30))
    return fini(t)


def fermier():
    """Amelioration « Acces du fermier » : plaque d'os avec un epi de ble."""
    t = Toile()
    O = ramp('#e8e0c8', ecart=0.18)
    t.forme([(x, y) for x in range(3, 13) for y in range(3, 13)], O)
    for (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):
        t.efface(x, y)
    V = ramp('#5a9a3a')
    t.ligne([(8, 12), (8, 6)], V[2])
    B = ramp('#e0b040')
    for y in (5, 7, 9):
        t.put(7, y, B[3]); t.put(9, y, B[2]); t.put(8, y - 1, B[3])
    t.put(8, 4, B[4])
    return fini(t)


def kit(couleur):
    t = Toile()
    M = ramp(couleur, ecart=0.22)
    for i, y in enumerate((5, 8, 11)):
        for x in range(3, 13):
            t.put(x, y, M[3]); t.put(x, y + 1, M[1])
    t.put(4, 4, M[4])
    return fini(t)


def objets():
    for m, c in METAUX.items():
        nombre = {'fer': '2', 'or': '4', 'mithril': '16'}.get(m)
        objet('kit_coffre_' + m, kit(c))
    for nom, c in (('amelioration_fer', '#b8b8be'), ('amelioration_or', '#e8c040'), ('amelioration_diamant', '#5ae8e0'), ('amelioration_mithril', '#8fd8e8')):
        objet(nom, plaque(c, X))
    objet('amelioration_verrou', verrou())
    objet('amelioration_vide_tout', vide_tout())
    objet('amelioration_fermier', fermier())


def I(x):
    if x.startswith('#'):
        return {'tag': x[1:]}
    return {'item': x if ':' in x else 'lemopemodv2:' + x}


def af(nom, motif, cles, res, n=1):
    w(os.path.join(R, 'recipes/stockage_' + nom + '.json'),
      {'type': 'minecraft:crafting_shaped', 'pattern': motif, 'key': {k: I(v) for k, v in cles.items()}, 'result': {'item': I(res)['item'], 'count': n}})


def sf(nom, ingr, res, n=1):
    w(os.path.join(R, 'recipes/stockage_' + nom + '.json'),
      {'type': 'minecraft:crafting_shapeless', 'ingredients': [I(i) for i in ingr], 'result': {'item': I(res)['item'], 'count': n}})


def recettes():
    P, C = '#minecraft:planks', 'minecraft:chest'
    af('tiroir_simple', ['PPP', 'PCP', 'PPP'], {'P': P, 'C': C}, 'tiroir_simple')
    af('tiroir_double', ['PCP', 'PPP', 'PCP'], {'P': P, 'C': C}, 'tiroir_double', 2)
    af('tiroir_quadruple', ['CPC', 'PPP', 'CPC'], {'P': P, 'C': C}, 'tiroir_quadruple', 4)
    af('controleur_tiroirs', ['SSS', 'RTR', 'SDS'], {'S': 'minecraft:stone', 'R': 'minecraft:redstone', 'T': 'tiroir_simple', 'D': 'minecraft:diamond'},
       'controleur_tiroirs')
    for nom, m in (('amelioration_fer', 'minecraft:iron_ingot'), ('amelioration_or', 'minecraft:gold_ingot'), ('amelioration_diamant', 'minecraft:diamond'),
                   ('amelioration_mithril', 'lingot_mithril')):
        af(nom, ['SMS', 'MPM', 'SMS'], {'S': 'minecraft:stick', 'M': m, 'P': P}, nom)
    sf('amelioration_verrou', ['minecraft:iron_ingot', 'minecraft:tripwire_hook', 'minecraft:stick'], 'amelioration_verrou')
    sf('amelioration_vide_tout', ['minecraft:obsidian', 'minecraft:stick', 'minecraft:stick'], 'amelioration_vide_tout')
    sf('amelioration_fermier', ['minecraft:bone', 'minecraft:wheat_seeds', 'minecraft:hopper'], 'amelioration_fermier')
    metaux = {'cuivre': 'coopperingot', 'fer': 'minecraft:iron_ingot', 'or': 'minecraft:gold_ingot', 'mithril': 'lingot_mithril'}
    avant = {'cuivre': C, 'fer': 'coffre_cuivre', 'or': 'coffre_fer', 'mithril': 'coffre_or'}
    for m, lingot in metaux.items():
        af('coffre_' + m, ['MMM', 'MCM', 'MMM'], {'M': lingot, 'C': avant[m]}, 'coffre_' + m)
        af('kit_coffre_' + m, ['MMM', 'MPM', 'MMM'], {'M': lingot, 'P': P}, 'kit_coffre_' + m)
    af('coffre_guilde', ['PEP', 'ECE', 'PEP'], {'P': P, 'E': 'minecraft:emerald', 'C': C}, 'coffre_guilde')
    af('garde_manger', ['PIP', 'ICI', 'PIP'], {'P': P, 'I': 'minecraft:ice', 'C': C}, 'garde_manger')


def langue():
    p = os.path.join(A, 'lang/en_us.json')
    with open(p, encoding='utf-8') as f:
        d = json.load(f)
    n = {'itemGroup.tabstockage': 'Stockage', 'block.lemopemodv2.tiroir_simple': 'Tiroir simple', 'block.lemopemodv2.tiroir_double': 'Tiroir double',
         'block.lemopemodv2.tiroir_quadruple': 'Tiroir quadruple', 'block.lemopemodv2.controleur_tiroirs': 'Contrôleur de tiroirs',
         'item.lemopemodv2.amelioration_fer': 'Amélioration de fer (×2)', 'item.lemopemodv2.amelioration_or': "Amélioration d'or (×4)",
         'item.lemopemodv2.amelioration_diamant': 'Amélioration de diamant (×8)', 'item.lemopemodv2.amelioration_mithril': 'Amélioration de mithril (×16)',
         'item.lemopemodv2.amelioration_verrou': 'Amélioration : verrou', 'item.lemopemodv2.amelioration_vide_tout': 'Amélioration : vide-tout',
         'item.lemopemodv2.amelioration_fermier': 'Amélioration : accès du fermier',
         'block.lemopemodv2.coffre_cuivre': 'Coffre de cuivre', 'block.lemopemodv2.coffre_fer': 'Coffre de fer', 'block.lemopemodv2.coffre_or': "Coffre d'or",
         'block.lemopemodv2.coffre_mithril': 'Coffre de mithril', 'block.lemopemodv2.coffre_guilde': 'Coffre de guilde',
         'block.lemopemodv2.garde_manger': 'Garde-manger', 'item.lemopemodv2.kit_coffre_cuivre': 'Kit coffre de cuivre',
         'item.lemopemodv2.kit_coffre_fer': 'Kit coffre de fer', 'item.lemopemodv2.kit_coffre_or': "Kit coffre d'or",
         'item.lemopemodv2.kit_coffre_mithril': 'Kit coffre de mithril'}
    d.update(n)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')


if __name__ == '__main__':
    tiroirs()
    coffres()
    objets()
    recettes()
    langue()
    print('stockage ecrit')
