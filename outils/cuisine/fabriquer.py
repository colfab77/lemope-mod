"""Cuisine, 1er lot : plantes-racines, champignons, buche de culture, sechoir, aliments seches et plats.
Ecrit textures, modeles, etats de blocs, recettes, etiquettes et noms (lang).
Usage : python3 outils/cuisine/fabriquer.py"""
import json
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
sys.path.insert(0, os.path.join(ICI, '..', 'agriculture'))
import fabriquer as F  # noqa: E402  (outils/agriculture/fabriquer.py)
from pixel import ramp, hx  # noqa: E402
from objets import graines, fiole, bol  # noqa: E402
import dessins as D  # noqa: E402

A = F.A
R = os.path.join(F.RACINE, 'src/main/resources/data/lemopemodv2')
TEX_B = os.path.join(A, 'textures/blocks/cuisine')
TEX_I = os.path.join(A, 'textures/items/cuisine')
w = F.ecrire_json

# id du champignon dans l'ordre de Champignon.java (type de la buche = numero + 1)
ORDRE = ['cepe', 'girolle', 'morille', 'pied_mouton', 'champignon_profondeurs', 'trompette_mort', 'faux_cepe']
NOMS_CHAMP = {'cepe': 'Cèpe', 'girolle': 'Girolle', 'morille': 'Morille', 'pied_mouton': 'Pied-de-mouton',
              'champignon_profondeurs': 'Champignon des profondeurs', 'trompette_mort': 'Trompette de la mort', 'faux_cepe': 'Cèpe'}
SECHES = {'cepe': 'Cèpes séchés', 'girolle': 'Girolles séchées', 'morille': 'Morilles séchées', 'pied_mouton': 'Pieds-de-mouton séchés',
          'champignon_profondeurs': 'Champignons des profondeurs séchés', 'trompette_mort': 'Trompettes séchées'}
RACINES = {  # espece -> (recolte, nom plante, nom recolte, graines)
    'panais': ('panais', 'Panais', 'Panais', ('#d8c890', 'plat')),
    'betterave_sucriere': ('betterave_sucriere', 'Betterave sucrière', 'Betterave sucrière', ('#a08a60', 'rond')),
    'navet': ('navet', 'Navet', 'Navet', ('#5a3a3a', 'rond')),
    'topinambour': ('topinambour', 'Topinambour', 'Topinambour', ('#b89a50', 'pointu')),
    'raifort': ('racine_raifort', 'Raifort', 'Racine de raifort', ('#7a6a4a', 'grain')),
}
OBJETS = {
    'raisins_secs': (D.o_raisins_secs, 'Raisins secs'), 'tomate_sechee': (D.o_tomate_sechee, 'Tomates séchées'),
    'viande_sechee': (D.o_viande_sechee, 'Viande séchée'), 'poisson_seche': (D.o_poisson_seche, 'Poisson séché'),
    'panais': (lambda: D.racine_longue('#e8dcae'), 'Panais'),
    'betterave_sucriere': (lambda: D.racine_longue('#efe6cc', '#3f8a34', 3.2), 'Betterave sucrière'),
    'navet': (D.o_navet, 'Navet'), 'topinambour': (D.o_topinambour, 'Topinambour'),
    'racine_raifort': (lambda: D.racine_longue('#d8c8a0', '#3f8f3a', 1.8), 'Racine de raifort'),
    'poelee_cepes': (lambda: bol('#8a5228', ((5, 7, hx('#efe2c0')), (9, 7, hx('#5a3418')), (11, 8, hx('#efe2c0')))), 'Poêlée de cèpes'),
    'omelette_champignons': (D.o_omelette, 'Omelette aux champignons'),
    'fricassee_girolles': (lambda: bol('#f0a830', ((5, 7, hx('#ffd070')), (8, 8, hx('#4a8a2a')), (11, 7, hx('#c07a20')))), 'Fricassée de girolles des elfes'),
    'soupe_pied_mouton': (lambda: bol('#d8b880', ((5, 7, hx('#f2e6cc')), (10, 8, hx('#e8dcae')))), 'Soupe des nains au pied-de-mouton'),
    'morilles_creme': (lambda: bol('#f2ead8', ((5, 7, hx('#7a5a3a')), (9, 7, hx('#a88a5a')), (11, 8, hx('#7a5a3a')))), 'Morilles à la crème'),
    'plat_noir': (lambda: bol('#2a2628', ((5, 7, hx('#4a4248')), (8, 8, hx('#6a3a8a')), (11, 7, hx('#4a4248')))), 'Plat noir du nécromancien'),
    'soupe_hiver': (lambda: bol('#e0c060', ((5, 7, hx('#f2ead0')), (9, 8, hx('#9a3a9a')), (11, 7, hx('#e8dcae')))), "Soupe d'hiver"),
    'puree_topinambour': (lambda: bol('#e8d8b0', ((7, 7, hx('#ffffff')), (9, 7, hx('#f2c020')))), 'Purée de topinambour'),
    'sauce_raifort': (lambda: fiole('#efe8d0', bulles=False), 'Sauce au raifort'),
}


def ecrire(t, chemin):
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    t.image().save(chemin)


def objet(nom, tex):
    w(os.path.join(A, 'models/item', nom + '.json'), {'parent': 'item/generated', 'textures': {'layer0': 'lemopemodv2:items/cuisine/' + tex}})


def el(a, b, tex, faces=('north', 'south', 'east', 'west', 'up', 'down'), uv=None):
    d = {'from': list(a), 'to': list(b), 'faces': {}}
    for f in faces:
        x = {'texture': '#' + (tex[f] if isinstance(tex, dict) else tex)}
        if uv:
            x['uv'] = uv
        d['faces'][f] = x
    return d


def racines():
    F.MODELE.update({k: 'crop' for k in RACINES})
    for esp, (recolte, nomp, nomr, (cg, fg)) in RACINES.items():
        parts = []
        for s in range(4):
            D.RACINES[esp](s).image().save(os.path.join(F.TEX_B, '%s_%d.png' % (esp, s)))
            F.modele_plante('culture_%s_%d' % (esp, s), esp, '%s_%d' % (esp, s))
            parts.append({'when': {'age': str(s)}, 'apply': {'model': 'lemopemodv2:block/culture_%s_%d' % (esp, s)}})
        parts.append({'when': {'tuteur': 'true'}, 'apply': {'model': 'lemopemodv2:block/tuteur'}})
        w(os.path.join(A, 'blockstates/culture_%s.json' % esp), {'multipart': parts})
        graines(ramp(cg), fg, 4).image().save(os.path.join(F.TEX_I, 'graine_%s.png' % esp))
        F.modele_objet('graine_' + esp, 'graine_' + esp)


def champignons():
    for c in ORDRE:
        ecrire(D.b_champignon(c), os.path.join(TEX_B, c + '.png'))
        w(os.path.join(A, 'models/block', c + '.json'), {'parent': 'block/cross', 'textures': {'cross': 'lemopemodv2:blocks/cuisine/' + c}})
        w(os.path.join(A, 'blockstates', c + '.json'), {'variants': {'': {'model': 'lemopemodv2:block/' + c}}})
        ecrire(D.o_champignon(c), os.path.join(TEX_I, c + '.png'))
        objet(c, c)
        if c != 'faux_cepe':
            ecrire(D.o_champignon(c, sec=True), os.path.join(TEX_I, c + '_seche.png'))
            objet(c + '_seche', c + '_seche')
        chap, pied, _ = D.CHAMPIGNONS[c]
        ecrire(D.uni(chap), os.path.join(TEX_B, 'chapeau_' + c + '.png'))
        ecrire(D.uni(pied, 5), os.path.join(TEX_B, 'pied_' + c + '.png'))


def buche():
    ecrire(D.bois('#6a4a2a', 7), os.path.join(TEX_B, 'buche_ecorce.png'))
    ecrire(D.bois('#b08850', 8, anneaux=True), os.path.join(TEX_B, 'buche_bout.png'))
    tex = {'e': 'lemopemodv2:blocks/cuisine/buche_ecorce', 'b': 'lemopemodv2:blocks/cuisine/buche_bout', 'particle': 'lemopemodv2:blocks/cuisine/buche_ecorce'}
    faces = {'north': 'e', 'south': 'e', 'up': 'e', 'down': 'e', 'east': 'b', 'west': 'b'}
    base = [el((0, 0, 2), (16, 12, 14), faces)]
    w(os.path.join(A, 'models/block/buche_culture.json'), {'textures': tex, 'elements': base})
    places = {1: ((4, 6, 3.0), (11, 9, 2.4)), 2: ((3, 5, 4.0), (8, 9, 3.4), (12, 5, 3.6), (6, 11, 2.6))}
    v = {}
    for i, c in enumerate(ORDRE[:6]):
        for age in (1, 2):
            t = dict(tex)
            t['c'] = 'lemopemodv2:blocks/cuisine/chapeau_' + c
            t['p'] = 'lemopemodv2:blocks/cuisine/pied_' + c
            e = list(base)
            for (x, z, taille) in places[age]:
                r = taille / 2
                hp = 1 + taille * 0.4
                e.append(el((x - 0.6, 12, z - 0.6), (x + 0.6, 12 + hp, z + 0.6), 'p'))
                e.append(el((x - r, 12 + hp, z - r), (x + r, 12 + hp + taille * 0.45, z + r), 'c'))
            w(os.path.join(A, 'models/block/buche_culture_%s_%d.json' % (c, age)), {'textures': t, 'elements': e})
    for typ in range(7):
        for age in range(3):
            m = 'buche_culture' if typ == 0 or age == 0 else 'buche_culture_%s_%d' % (ORDRE[typ - 1], age)
            v['age=%d,type=%d' % (age, typ)] = {'model': 'lemopemodv2:block/' + m}
    w(os.path.join(A, 'blockstates/buche_culture.json'), {'variants': v})
    w(os.path.join(A, 'models/item/buche_culture.json'), {'parent': 'lemopemodv2:block/buche_culture_cepe_2'})


def sechoir():
    ecrire(D.sechoir_grille(), os.path.join(TEX_B, 'sechoir_grille.png'))
    t = {'b': 'minecraft:block/spruce_planks', 'g': 'lemopemodv2:blocks/cuisine/sechoir_grille', 'particle': 'minecraft:block/spruce_planks'}
    e = [el((1, 0, 1), (3, 7, 3), 'b'), el((13, 0, 1), (15, 7, 3), 'b'), el((1, 0, 13), (3, 7, 13 + 2), 'b'), el((13, 0, 13), (15, 7, 15), 'b'),
         el((0, 6, 0), (16, 7, 1), 'b'), el((0, 6, 15), (16, 7, 16), 'b'), el((0, 6, 1), (1, 7, 15), 'b'), el((15, 6, 1), (16, 7, 15), 'b'),
         el((1, 6.5, 1), (15, 6.6, 15), 'g', ('up', 'down'), uv=[1, 1, 15, 15])]
    w(os.path.join(A, 'models/block/sechoir.json'), {'textures': t, 'elements': e})
    w(os.path.join(A, 'blockstates/sechoir.json'), {'variants': {'': {'model': 'lemopemodv2:block/sechoir'}}})
    w(os.path.join(A, 'models/item/sechoir.json'), {'parent': 'lemopemodv2:block/sechoir'})


LOT2 = {
    'jambon_fume': (D.o_jambon, 'Jambon fumé'), 'saumon_fume': (D.o_saumon, 'Saumon fumé'), 'poisson_fume': (D.o_poisson_fume, 'Poisson fumé'),
    'saucisse_fumee': (D.o_saucisse, 'Saucisse fumée'), 'poulet_fume': (D.o_poulet, 'Poulet fumé'), 'boeuf_fume': (D.o_boeuf, 'Bœuf fumé'),
    'champignons_fumes': (D.o_champignons_fumes, 'Champignons fumés'), 'viande_dragon': (D.o_viande_dragon, 'Viande de dragon'),
    'viande_dragon_fumee': (lambda: D.o_viande_dragon(True), 'Viande de dragon fumée'), 'ration_voyage': (D.o_ration, 'Ration de voyage'),
}


def fumoir():
    for a in (False, True):
        ecrire(D.fumoir_face(a), os.path.join(TEX_B, 'fumoir_face%s.png' % ('_allume' if a else '')))
        w(os.path.join(A, 'models/block/fumoir%s.json' % ('_allume' if a else '')), {'parent': 'block/orientable', 'textures': {
            'top': 'minecraft:block/bricks', 'side': 'minecraft:block/bricks',
            'front': 'lemopemodv2:blocks/cuisine/fumoir_face' + ('_allume' if a else '')}})
    rot = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    v = {}
    for f, r in rot.items():
        for a in ('false', 'true'):
            d = {'model': 'lemopemodv2:block/fumoir' + ('_allume' if a == 'true' else '')}
            if r:
                d['y'] = r
            v['facing=%s,lit=%s' % (f, a)] = d
    w(os.path.join(A, 'blockstates/fumoir.json'), {'variants': v})
    w(os.path.join(A, 'models/item/fumoir.json'), {'parent': 'lemopemodv2:block/fumoir'})


def autres():
    OBJETS.update(LOT2)
    for nom, (f, _) in OBJETS.items():
        ecrire(f(), os.path.join(TEX_I, nom + '.png'))
        objet(nom, nom)


# ----------------------------------------------------------------------------- recettes et etiquettes
def I(x):
    if x.startswith('#'):
        return {'tag': x[1:] if ':' in x else 'lemopemodv2:' + x[1:]}
    return {'item': x if ':' in x else 'lemopemodv2:' + x}


def sf(nom, ingr, res, n=1):
    w(os.path.join(R, 'recipes/cuisine_' + nom + '.json'),
      {'type': 'minecraft:crafting_shapeless', 'ingredients': [I(i) for i in ingr], 'result': {'item': I(res)['item'], 'count': n}})


def af(nom, motif, cles, res, n=1):
    w(os.path.join(R, 'recipes/cuisine_' + nom + '.json'),
      {'type': 'minecraft:crafting_shaped', 'pattern': motif, 'key': {k: I(v) for k, v in cles.items()}, 'result': {'item': I(res)['item'], 'count': n}})


def etiquette(nom, valeurs):
    w(os.path.join(R, 'tags/items', nom + '.json'), {'replace': False, 'values': ['lemopemodv2:' + v for v in valeurs]})


def recettes():
    for esp, (recolte, *_r) in RACINES.items():
        sf('graine_' + esp, [recolte], 'graine_' + esp, 2 if esp != 'raifort' else 1)
    sf('sucre_betterave', ['betterave_sucriere'], 'minecraft:sugar', 2)
    sf('buche_culture', ['#minecraft:logs', 'fumier'], 'buche_culture')
    af('sechoir', ['SSS', 'P P'], {'S': 'minecraft:stick', 'P': '#minecraft:planks'}, 'sechoir')
    for c in ORDRE[:6]:
        etiquette(c.replace('champignon_', '') + '_tous', [c, c + '_seche'])
    etiquette('champignons_comestibles', [c for c in ORDRE[:6]] + [c + '_seche' for c in ORDRE[:6]])
    sf('poelee_cepes', ['#cepe_tous', '#cepe_tous', 'oignon', 'minecraft:bowl'], 'poelee_cepes')
    sf('omelette_champignons', ['minecraft:egg', 'minecraft:egg', '#champignons_comestibles'], 'omelette_champignons')
    sf('fricassee_girolles', ['#girolle_tous', '#girolle_tous', 'gousse_ail', 'minecraft:bowl'], 'fricassee_girolles')
    sf('soupe_pied_mouton', ['#pied_mouton_tous', '#pied_mouton_tous', 'panais', 'minecraft:bowl'], 'soupe_pied_mouton')
    sf('morilles_creme', ['#morille_tous', '#morille_tous', 'minecraft:milk_bucket', 'minecraft:bowl'], 'morilles_creme')
    sf('plat_noir', ['#trompette_mort_tous', '#trompette_mort_tous', 'minecraft:bone_meal', 'minecraft:bowl'], 'plat_noir')
    sf('soupe_hiver', ['panais', 'panais', 'navet', 'oignon', 'minecraft:bowl'], 'soupe_hiver')
    sf('puree_topinambour', ['topinambour', 'topinambour', 'topinambour', 'minecraft:bowl'], 'puree_topinambour')
    sf('sauce_raifort', ['racine_raifort', 'minecraft:glass_bottle'], 'sauce_raifort')
    # lot 2 : fumoir et ration
    af('fumoir', ['BBB', 'BCB', 'LLL'], {'B': 'minecraft:brick', 'C': 'minecraft:campfire', 'L': '#minecraft:logs'}, 'fumoir')
    etiquette('fumes', ['jambon_fume', 'saumon_fume', 'poisson_fume', 'saucisse_fumee', 'poulet_fume', 'boeuf_fume', 'champignons_fumes',
                        'viande_dragon_fumee'])
    etiquette('fromages', ['camenbert'])
    sf('ration_voyage', ['#fumes', 'minecraft:bread', '#fromages'], 'ration_voyage', 2)
    sf('ration_voyage_sans_fromage', ['#fumes', '#fumes', 'minecraft:bread'], 'ration_voyage')


# ----------------------------------------------------------------------------- noms
def langue():
    p = os.path.join(A, 'lang/en_us.json')
    with open(p, encoding='utf-8') as f:
        d = json.load(f)
    n = {}
    for esp, (recolte, nomp, nomr, _) in RACINES.items():
        n['block.lemopemodv2.culture_' + esp] = nomp
        n['item.lemopemodv2.graine_' + esp] = 'Graine de ' + nomp.lower() if esp != 'raifort' else 'Graine de raifort'
    for c in ORDRE:
        n['block.lemopemodv2.' + c] = NOMS_CHAMP[c]
        n['item.lemopemodv2.' + c] = NOMS_CHAMP[c]
        if c in SECHES:
            n['item.lemopemodv2.' + c + '_seche'] = SECHES[c]
    for nom, (_, titre) in OBJETS.items():
        n['item.lemopemodv2.' + nom] = titre
    n['block.lemopemodv2.buche_culture'] = 'Bûche de culture'
    n['block.lemopemodv2.sechoir'] = 'Séchoir'
    n['block.lemopemodv2.fumoir'] = 'Fumoir'
    for k, v in n.items():
        d[k] = v
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')


def main():
    racines()
    champignons()
    buche()
    sechoir()
    fumoir()
    autres()
    recettes()
    langue()
    print('cuisine (lot 1) ecrite')


if __name__ == '__main__':
    main()
