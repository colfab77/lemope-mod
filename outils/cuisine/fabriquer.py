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
from objets import graines, fiole, bol  # noqa: F401  # noqa: E402
import dessins as D  # noqa: E402
from plats import type_recette  # noqa: E402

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


LOT4 = {
    'lait_brebis': (lambda: D.o_seau('#f2ead0'), 'Seau de lait de brebis'), 'presure': (lambda: fiole('#a07a4a'), 'Présure'),
    'creme': (lambda: fiole('#f8f4e8', bulles=False), 'Crème'), 'caille': (lambda: D.o_grumeaux('#f4f2ea'), 'Caillé'),
    'caille_brebis': (lambda: D.o_grumeaux('#efe4c4'), 'Caillé de brebis'), 'moule_fromage': (D.o_moule, 'Moule à fromage'),
    'moisissure_blanche': (lambda: D.o_grumeaux('#e8ece8'), 'Moisissure blanche'),
    'fromage_frais': (lambda: D.o_disque('#f6f4ec'), 'Fromage frais'),
    'fromage_brebis_frais': (lambda: D.o_disque('#f0e6c8'), 'Fromage de brebis frais'),
    'camembert_jeune': (lambda: D.o_disque('#f2efe2', points=((6, 8), (9, 10), (10, 7)), pc=(255, 255, 255)), 'Camembert jeune'),
    'bleu_jeune': (lambda: D.o_disque('#f2efe2', points=((6, 8), (7, 9), (10, 10), (9, 7)), pc=(80, 110, 170)), 'Bleu jeune'),
    'meule_jeune': (lambda: D.o_roue('#f2ead0', '#e8dcb0', coin=False), 'Meule jeune'),
    'tomme': (lambda: D.o_part('#f2d888', '#8a8a80', points=((7, 9), (10, 11))), 'Tomme'),
    'bleu_cavernes': (lambda: D.o_part('#efeadc', '#c8c0a8', veines=((5, 8), (6, 9), (8, 10), (9, 11), (11, 11), (6, 11))), 'Bleu des cavernes'),
    'fromage_brebis': (lambda: D.o_part('#f4ecd0', '#c8a870'), 'Fromage de brebis'),
    'fromage_moisi': (lambda: D.o_part('#a8b878', '#6a7a4a', points=((5, 9), (8, 11), (10, 10))), 'Fromage moisi'),
    'fromage_fume': (lambda: D.o_part('#e0b060', '#7a4a20'), 'Fromage fumé'),
}


def fromages():
    ecrire(D.baratte_tex(), os.path.join(TEX_B, 'baratte.png'))
    t = {'b': 'lemopemodv2:blocks/cuisine/baratte', 'm': 'minecraft:block/stripped_oak_log', 'particle': 'lemopemodv2:blocks/cuisine/baratte'}
    e = [el((4, 0, 4), (12, 12, 12), 'b'), el((5, 12, 5), (11, 13, 11), 'm'), el((7.5, 13, 7.5), (8.5, 17, 8.5), 'm')]
    w(os.path.join(A, 'models/block/baratte.json'), {'textures': t, 'elements': e})
    w(os.path.join(A, 'blockstates/baratte.json'), {'variants': {'etape=%d' % i: {'model': 'lemopemodv2:block/baratte'} for i in range(8)}})
    w(os.path.join(A, 'models/item/baratte.json'), {'parent': 'lemopemodv2:block/baratte'})
    # chaudron a fromage (cuivre)
    liquides = {1: '#f6f4ec', 2: '#efe4c4', 3: '#f2f0e4', 4: '#e8dcb8'}
    for i, c in liquides.items():
        tt = D.uni(c, 20 + i)
        if i >= 3:
            for (x, y) in ((3, 4), (9, 6), (5, 11), (12, 10), (7, 8)):
                tt.put(x, y, (255, 255, 255)); tt.put(x + 1, y, (225, 220, 205))
        ecrire(tt, os.path.join(TEX_B, 'chaudron_fromage_%d.png' % i))
    corps = [el((2, 0, 2), (4, 2, 4), 'c'), el((12, 0, 2), (14, 2, 4), 'c'), el((2, 0, 12), (4, 2, 14), 'c'), el((12, 0, 12), (14, 2, 14), 'c'),
             el((2, 2, 2), (14, 3, 14), 'c'), el((1, 2, 1), (15, 12, 3), 'c'), el((1, 2, 13), (15, 12, 15), 'c'), el((1, 2, 3), (3, 12, 13), 'c'),
             el((13, 2, 3), (15, 12, 13), 'c')]
    v = {}
    for i in range(5):
        tx = {'c': 'lemopemodv2:blocks/cultures/cuivre', 'particle': 'lemopemodv2:blocks/cultures/cuivre'}
        e = list(corps)
        if i:
            tx['l'] = 'lemopemodv2:blocks/cuisine/chaudron_fromage_%d' % i
            e.append(el((3, 9, 3), (13, 10, 13), 'l', ('up',)))
        w(os.path.join(A, 'models/block/chaudron_fromage_%d.json' % i), {'textures': tx, 'elements': e})
        v['contenu=%d' % i] = {'model': 'lemopemodv2:block/chaudron_fromage_%d' % i}
    w(os.path.join(A, 'blockstates/chaudron_fromage.json'), {'variants': v})
    w(os.path.join(A, 'models/item/chaudron_fromage.json'), {'parent': 'lemopemodv2:block/chaudron_fromage_1'})
    # etagere d'affinage
    t = {'b': 'minecraft:block/spruce_planks', 'particle': 'minecraft:block/spruce_planks'}
    e = [el((0, 0, 0), (2, 12, 2), 'b'), el((14, 0, 0), (16, 12, 2), 'b'), el((0, 0, 14), (2, 12, 16), 'b'), el((14, 0, 14), (16, 12, 16), 'b'),
         el((0, 11, 0), (16, 12, 16), 'b'), el((0, 3, 0), (16, 4, 16), 'b')]
    w(os.path.join(A, 'models/block/etagere_affinage.json'), {'textures': t, 'elements': e})
    w(os.path.join(A, 'blockstates/etagere_affinage.json'), {'variants': {'': {'model': 'lemopemodv2:block/etagere_affinage'}}})
    w(os.path.join(A, 'models/item/etagere_affinage.json'), {'parent': 'lemopemodv2:block/etagere_affinage'})
    # meule des nains : 8 parts
    ecrire(D.uni('#e8b040', 31), os.path.join(TEX_B, 'meule_croute.png'))
    ecrire(D.uni('#f6dc8a', 32), os.path.join(TEX_B, 'meule_dedans.png'))
    t = {'k': 'lemopemodv2:blocks/cuisine/meule_croute', 'd': 'lemopemodv2:blocks/cuisine/meule_dedans', 'particle': 'lemopemodv2:blocks/cuisine/meule_croute'}
    rot = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    v = {}
    for k in range(8):
        x0 = 1 + 1.75 * k
        faces = {'north': 'k', 'south': 'k', 'east': 'k', 'up': 'k', 'down': 'k', 'west': 'd' if k else 'k'}
        w(os.path.join(A, 'models/block/meule_naine_%d.json' % k), {'textures': t, 'elements': [el((x0, 0, 1), (15, 9, 15), faces)]})
        for f, r in rot.items():
            d = {'model': 'lemopemodv2:block/meule_naine_%d' % k}
            if r:
                d['y'] = r
            v['facing=%s,parts_mangees=%d' % (f, k)] = d
    w(os.path.join(A, 'blockstates/meule_naine.json'), {'variants': v})
    ecrire(D.o_roue('#f6dc8a', '#e8b040'), os.path.join(TEX_I, 'meule_naine.png'))
    objet('meule_naine', 'meule_naine')


LOT5 = {
    'orge_grillee': (lambda: graines(ramp('#8a5a2a'), 'long', 5), 'Orge grillée'),
    'mout_racine': (lambda: fiole('#c8a060'), 'Moût de racine'),
    'biere_blonde': (lambda: D.chope('#f0b830'), 'Bière blonde'), 'biere_brune': (lambda: D.chope('#6a3a1a', '#e8d8b8'), 'Bière brune'),
    'biere_profondeurs': (lambda: D.chope('#30b8b0'), 'Bière des profondeurs'),
    'hydromel': (lambda: D.bouteille('#f0b840', '#c89a40'), 'Hydromel'),
    'hydromel_lavande': (lambda: D.bouteille('#b890e0', '#c89a40'), 'Hydromel de lavande'),
    'hydromel_arcanique': (lambda: D.bouteille('#d070e8', '#c89a40'), 'Hydromel arcanique'),
    'hydromel_givre': (lambda: D.bouteille('#a8e0f8', '#c89a40'), 'Hydromel de givre'),
    'hydromel_ambre': (lambda: D.bouteille('#e88a20', '#c89a40'), "Hydromel d'ambre"),
    'hydromel_braise': (lambda: D.bouteille('#e04020', '#c89a40'), 'Hydromel de braise'),
    'hydromel_sanctuaire': (lambda: D.bouteille('#90f0a0', '#e8c040', '#f8f0d0', '#e8c040'), 'Hydromel du sanctuaire'),
    'cidre': (lambda: D.bouteille('#f0c060', '#5a8a3a', '#e84040'), 'Cidre'),
    'cidre_maudit': (lambda: D.bouteille('#5a3a5a', '#2a2a2a', '#7a2a8a'), 'Cidre maudit'),
    'vin': (lambda: D.bouteille('#8a1a3a', '#2a4a2a', '#f0e8d0'), 'Vin'),
    'eau_de_vie': (lambda: D.bouteille('#f0f0f0', '#b8d8e8'), 'Eau-de-vie'),
    'alcool_racine': (lambda: D.bouteille('#c88a40', '#8a6a4a'), 'Alcool de racine'),
    'liqueur_morille': (lambda: D.bouteille('#7a5a3a', '#3a2a1a', '#a88a5a', '#e8c040'), 'Liqueur de morille'),
    'whisky_profondeurs': (lambda: D.bouteille('#c87a20', '#3a5a6a', '#30b8b0', '#e8c040'), 'Whisky des profondeurs'),
    'feu_dragon': (lambda: D.bouteille('#ff6020', '#5a1a1a', '#e8c040', '#3a1a1a'), 'Feu de dragon'),
}


def boissons():
    ecrire(D.tonneau_face(), os.path.join(TEX_B, 'tonneau_garde_face.png'))
    w(os.path.join(A, 'models/block/tonneau_garde.json'), {'parent': 'block/orientable', 'textures': {
        'top': 'minecraft:block/barrel_bottom', 'side': 'minecraft:block/barrel_side', 'front': 'lemopemodv2:blocks/cuisine/tonneau_garde_face'}})
    rot = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    w(os.path.join(A, 'blockstates/tonneau_garde.json'), {'variants': {'facing=' + f: ({'model': 'lemopemodv2:block/tonneau_garde', 'y': r} if r else
                                                                                        {'model': 'lemopemodv2:block/tonneau_garde'}) for f, r in rot.items()}})
    w(os.path.join(A, 'models/item/tonneau_garde.json'), {'parent': 'lemopemodv2:block/tonneau_garde'})
    # cuve de brassage
    ecrire(D.cuve_cote(), os.path.join(TEX_B, 'cuve_cote.png'))
    for i, c in ((1, '#4060c0'), (2, '#b08a40'), (3, '#e0a030')):
        ecrire(D.uni(c, 40 + i), os.path.join(TEX_B, 'cuve_liquide_%d.png' % i))
    corps = [el((1, 0, 1), (15, 1, 15), 'b'), el((1, 1, 1), (15, 14, 2), 'b'), el((1, 1, 14), (15, 14, 15), 'b'), el((1, 1, 2), (2, 14, 14), 'b'),
             el((14, 1, 2), (15, 14, 14), 'b')]
    v = {}
    for i in range(4):
        tx = {'b': 'lemopemodv2:blocks/cuisine/cuve_cote', 'particle': 'lemopemodv2:blocks/cuisine/cuve_cote'}
        e = list(corps)
        if i:
            tx['l'] = 'lemopemodv2:blocks/cuisine/cuve_liquide_%d' % i
            e.append(el((2, 11, 2), (14, 12, 14), 'l', ('up',)))
        w(os.path.join(A, 'models/block/cuve_brassage_%d.json' % i), {'textures': tx, 'elements': e})
        v['etat=%d' % i] = {'model': 'lemopemodv2:block/cuve_brassage_%d' % i}
    w(os.path.join(A, 'blockstates/cuve_brassage.json'), {'variants': v})
    w(os.path.join(A, 'models/item/cuve_brassage.json'), {'parent': 'lemopemodv2:block/cuve_brassage_1'})
    # alambic de cuivre : grand (2 blocs de haut)
    t = {'c': 'lemopemodv2:blocks/cultures/cuivre', 'f': 'lemopemodv2:blocks/cultures/fonte', 'particle': 'lemopemodv2:blocks/cultures/cuivre'}
    e = [el((1, 0, 1), (15, 2, 15), 'f'), el((2, 2, 2), (14, 12, 14), 'c'), el((4, 12, 4), (12, 16, 12), 'c'), el((6, 16, 6), (10, 22, 10), 'c'),
         el((7, 22, 7), (9, 27, 9), 'c'), el((9, 25, 7.5), (16, 26, 8.5), 'c'), el((15, 10, 7.5), (16, 25, 8.5), 'c'),
         el((13, 2, 12), (16, 10, 15), 'c')]
    w(os.path.join(A, 'models/block/alambic_cuivre.json'), {'textures': t, 'elements': e})
    w(os.path.join(A, 'blockstates/alambic_cuivre.json'), {'variants': {'facing=' + f: ({'model': 'lemopemodv2:block/alambic_cuivre', 'y': r} if r else
                                                                                         {'model': 'lemopemodv2:block/alambic_cuivre'}) for f, r in rot.items()}})
    w(os.path.join(A, 'models/item/alambic_cuivre.json'), {'parent': 'lemopemodv2:block/alambic_cuivre',
                                                           'display': {'gui': {'rotation': [30, 225, 0], 'scale': [0.4, 0.4, 0.4], 'translation': [0, -2, 0]}}})


def autres():
    OBJETS.update(LOT5)
    OBJETS.update(LOT2)
    OBJETS.update(LOT4)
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
      {'type': type_recette(res, False), 'ingredients': [I(i) for i in ingr], 'result': {'item': I(res)['item'], 'count': n}})


def af(nom, motif, cles, res, n=1):
    w(os.path.join(R, 'recipes/cuisine_' + nom + '.json'),
      {'type': type_recette(res, True), 'pattern': motif, 'key': {k: I(v) for k, v in cles.items()}, 'result': {'item': I(res)['item'], 'count': n}})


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
    etiquette('fromages', ['camenbert', 'fromage_frais', 'tomme', 'bleu_cavernes', 'fromage_brebis', 'fromage_fume'])
    # lot 4 : fromages
    af('baratte', [' S ', 'P P', 'PPP'], {'S': 'minecraft:stick', 'P': '#minecraft:planks'}, 'baratte')
    af('chaudron_fromage', ['C C', 'CBC', 'CCC'], {'C': 'coopperingot', 'B': 'minecraft:bucket'}, 'chaudron_fromage')
    af('etagere_affinage', ['PPP', 'S S', 'PPP'], {'P': '#minecraft:wooden_slabs', 'S': 'minecraft:stick'}, 'etagere_affinage')
    af('moule_fromage', ['S S', 'SPS'], {'S': 'minecraft:stick', 'P': '#minecraft:planks'}, 'moule_fromage')
    sf('presure', ['feuilleortie', 'feuilleortie', 'minecraft:glass_bottle'], 'presure')
    sf('moisissure_blanche', ['pied_mouton', 'minecraft:bread'], 'moisissure_blanche', 2)
    sf('fromage_frais', ['caille', 'moule_fromage'], 'fromage_frais')
    sf('fromage_brebis_frais', ['caille_brebis', 'moule_fromage'], 'fromage_brebis_frais')
    sf('camembert_jeune', ['fromage_frais', 'moisissure_blanche'], 'camembert_jeune')
    sf('bleu_jeune', ['fromage_frais', 'champignon_profondeurs'], 'bleu_jeune')
    sf('meule_jeune', ['fromage_frais', 'fromage_frais', 'fromage_frais', 'fromage_frais', 'cire_abeille'], 'meule_jeune')
    # lot 5 : boissons
    af('cuve_brassage', ['P P', 'I I', 'PPP'], {'P': '#minecraft:planks', 'I': 'minecraft:iron_ingot'}, 'cuve_brassage')
    af('tonneau_garde', ['PIP', 'P P', 'PIP'], {'P': '#minecraft:planks', 'I': 'minecraft:iron_ingot'}, 'tonneau_garde')
    af('alambic_cuivre', [' C ', 'CBC', 'CCC'], {'C': 'coopperingot', 'B': 'minecraft:glass_bottle'}, 'alambic_cuivre')
    w(os.path.join(R, 'recipes/cuisine_orge_grillee.json'), {'type': 'minecraft:smelting', 'ingredient': I('orge'), 'result': 'lemopemodv2:orge_grillee',
                                                            'experience': 0.1, 'cookingtime': 160})
    sf('compost_fromage_moisi', ['fromage_moisi'], 'minecraft:bone_meal', 2)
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
    n['block.lemopemodv2.baratte'] = 'Baratte'
    n['block.lemopemodv2.chaudron_fromage'] = 'Chaudron à fromage'
    n['block.lemopemodv2.etagere_affinage'] = "Étagère d'affinage"
    n['block.lemopemodv2.meule_naine'] = 'Meule des nains'
    n['block.lemopemodv2.cuve_brassage'] = 'Cuve de brassage'
    n['block.lemopemodv2.tonneau_garde'] = 'Tonneau de garde'
    n['block.lemopemodv2.alambic_cuivre'] = 'Alambic de cuivre'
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
    fromages()
    boissons()
    autres()
    recettes()
    langue()
    import icones_machines  # icones a plat de l'inventaire (remplacent les modeles d'objet ecrits plus haut)
    icones_machines.ecrire_tout()
    print('cuisine (lot 1) ecrite')


if __name__ == '__main__':
    main()
