"""2e partie de l'agriculture : potager, outils, ruche, terreau, chaudron, alambic.
Usage : python3 outils/agriculture/fabriquer2.py"""
import json
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
sys.path.insert(1, os.path.join(ICI, '..', 'cuisine'))
from plats import type_recette  # noqa: E402
from plantes2 import POTAGER  # noqa: E402
from hautes import HAUTES, couper  # noqa: E402
from objets2 import POTAGER_OBJETS, TEXTURES_BLOCS  # noqa: E402
from objets import fiole  # noqa: E402
import fabriquer as F  # noqa: E402

A = F.A
D = os.path.join(F.RACINE, 'src/main/resources/data/lemopemodv2/recipes')

F.MODELE.update({'fraise': 'crop', 'myrtille': 'crop', 'oignon': 'crop', 'ail': 'crop', 'chou': 'cross', 'mais': 'crop', 'haricot': 'crop',
                 'radis': 'crop', 'orge': 'crop', 'coton': 'crop', 'lin': 'crop', 'camomille': 'crop', 'the': 'cross', 'houblon': 'crop',
                 'raisin': 'crop'})

FACES = ('north', 'south', 'east', 'west', 'up', 'down')


def el(a, b, tex, faces=FACES):
    return {'from': list(a), 'to': list(b), 'faces': {f: {'texture': '#' + tex} for f in faces}}


def modeles_blocs():
    w = F.ecrire_json
    w(os.path.join(A, 'models/block/terreau.json'), {'parent': 'block/cube_all', 'textures': {'all': 'lemopemodv2:blocks/cultures/terreau'}})
    w(os.path.join(A, 'models/block/terreau_laboure.json'), {'parent': 'block/template_farmland', 'textures': {
        'dirt': 'lemopemodv2:blocks/cultures/terreau', 'top': 'lemopemodv2:blocks/cultures/terreau_laboure'}})
    w(os.path.join(A, 'blockstates/terreau.json'), {'variants': {'': {'model': 'lemopemodv2:block/terreau'}}})
    w(os.path.join(A, 'blockstates/terreau_laboure.json'), {'multipart': [{'apply': {'model': 'lemopemodv2:block/terreau_laboure'}}]})
    # ruche
    for nom, face in (('ruche_herboriste', 'ruche_face'), ('ruche_herboriste_pleine', 'ruche_face_pleine')):
        w(os.path.join(A, 'models/block', nom + '.json'), {'parent': 'block/orientable', 'textures': {
            'top': 'lemopemodv2:blocks/cultures/ruche_haut', 'front': 'lemopemodv2:blocks/cultures/' + face, 'side': 'lemopemodv2:blocks/cultures/ruche_cote'}})
    rot = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    v = {}
    for f, r in rot.items():
        for m in range(6):
            d = {'model': 'lemopemodv2:block/ruche_herboriste' + ('_pleine' if m == 5 else '')}
            if r:
                d['y'] = r
            v['facing=%s,miel=%d' % (f, m)] = d
    w(os.path.join(A, 'blockstates/ruche_herboriste.json'), {'variants': v})
    # chaudron
    tex = {'f': 'lemopemodv2:blocks/cultures/fonte', 'particle': 'lemopemodv2:blocks/cultures/fonte'}
    corps = [el((2, 0, 2), (4, 3, 4), 'f'), el((12, 0, 2), (14, 3, 4), 'f'), el((2, 0, 12), (4, 3, 14), 'f'), el((12, 0, 12), (14, 3, 14), 'f'),
             el((2, 3, 2), (14, 4, 14), 'f'), el((1, 3, 1), (15, 14, 3), 'f'), el((1, 3, 13), (15, 14, 15), 'f'), el((1, 3, 3), (3, 14, 13), 'f'),
             el((13, 3, 3), (15, 14, 13), 'f')]
    for i, liq in enumerate((None, 'eau_chaudron', 'potion_chaudron')):
        t = dict(tex)
        e = list(corps)
        if liq:
            t['l'] = 'lemopemodv2:blocks/cultures/' + liq
            e.append(el((3, 11, 3), (13, 12, 13), 'l', ('up',)))
        w(os.path.join(A, 'models/block/chaudron_herboriste_%d.json' % i), {'textures': t, 'elements': e})
    w(os.path.join(A, 'blockstates/chaudron_herboriste.json'), {'variants': {'contenu=%d' % i: {'model': 'lemopemodv2:block/chaudron_herboriste_%d' % i}
                                                                           for i in range(3)}})
    # alambic
    t = {'c': 'lemopemodv2:blocks/cultures/cuivre', 'f': 'lemopemodv2:blocks/cultures/fonte', 'v': 'minecraft:block/glass',
         'particle': 'lemopemodv2:blocks/cultures/cuivre'}
    e = [el((2, 0, 2), (14, 2, 14), 'f'), el((4, 2, 4), (12, 9, 12), 'c'), el((5, 9, 5), (11, 11, 11), 'c'), el((7, 11, 7), (9, 14, 9), 'c'),
         el((9, 12, 7.5), (15, 13, 8.5), 'c'), el((14, 6, 7.5), (15, 12, 8.5), 'c'), el((12.5, 2, 6.5), (15.5, 6, 9.5), 'v')]
    w(os.path.join(A, 'models/block/alambic_herboriste.json'), {'textures': t, 'elements': e})
    w(os.path.join(A, 'blockstates/alambic_herboriste.json'), {'variants': {
        'facing=%s' % f: ({'model': 'lemopemodv2:block/alambic_herboriste', 'y': r} if r else {'model': 'lemopemodv2:block/alambic_herboriste'})
        for f, r in rot.items()}})
    for b, m in (('terreau', 'terreau'), ('ruche_herboriste', 'ruche_herboriste')):
        w(os.path.join(A, 'models/item', b + '.json'), {'parent': 'lemopemodv2:block/' + m})
    # chaudron et alambic : icones a plat (outils/cuisine/icones_machines.py)
    sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'cuisine'))
    import icones_machines
    icones_machines.ecrire_tout(['chaudron_herboriste', 'alambic_herboriste'])


def I(x):
    if x.startswith('#'):
        return {'tag': x[1:]}
    return {'item': x if ':' in x else 'lemopemodv2:' + x}


def sf(nom, ingr, res, n=1):
    F.ecrire_json(os.path.join(D, 'agri_' + nom + '.json'),
                  {'type': type_recette(res, False), 'ingredients': [I(i) for i in ingr], 'result': {'item': I(res)['item'], 'count': n}})


def af(nom, motif, cles, res, n=1):
    F.ecrire_json(os.path.join(D, 'agri_' + nom + '.json'),
                  {'type': type_recette(res, True), 'pattern': motif, 'key': {k: I(v) for k, v in cles.items()},
                   'result': {'item': I(res)['item'], 'count': n}})


def recettes():
    # les elixirs se font maintenant au chaudron d'herboriste
    for r in ('elixir_sauge', 'gouttes_belladone', 'elixir_givre', 'elixir_arcanique', 'elixir_dragon'):
        p = os.path.join(D, 'agri_' + r + '.json')
        if os.path.exists(p):
            os.remove(p)
    for esp, prod, n in (('fraise', 'fraise', 2), ('myrtille', 'myrtille', 2), ('oignon', 'oignon', 2), ('ail', 'gousse_ail', 2), ('chou', 'chou', 3),
                         ('mais', 'epi_mais', 3), ('haricot', 'haricots', 2), ('radis', 'radis', 2), ('orge', 'orge', 2), ('coton', 'coton', 2),
                         ('lin', 'fibre_lin', 2), ('camomille', 'fleur_camomille', 2)):
        sf('graine_' + esp, [prod], 'graine_' + esp, n)
    sf('confiture_fraise', ['fraise', 'fraise', 'fraise', 'minecraft:sugar', 'minecraft:glass_bottle'], 'confiture_fraise')
    sf('tarte_myrtille', ['myrtille', 'myrtille', 'minecraft:wheat', 'minecraft:wheat', 'minecraft:sugar', 'minecraft:egg'], 'tarte_myrtille')
    sf('soupe_oignon', ['oignon', 'oignon', 'minecraft:bread', 'minecraft:bowl'], 'soupe_oignon')
    sf('pain_ail', ['minecraft:bread', 'gousse_ail'], 'pain_ail')
    sf('soupe_chou', ['chou', 'minecraft:carrot', 'minecraft:bowl'], 'soupe_chou')
    af('pain_mais', ['MMM'], {'M': 'epi_mais'}, 'pain_mais')
    af('galette_orge', ['OOO'], {'O': 'orge'}, 'galette_orge')
    sf('cassoulet', ['haricots', 'haricots', 'oignon', 'minecraft:cooked_porkchop', 'minecraft:bowl'], 'cassoulet')
    sf('salade_radis', ['radis', 'radis', 'salade', 'minecraft:bowl'], 'salade_radis')
    sf('riz_saute', ['riz', 'oignon', 'gousse_ail', 'minecraft:bowl'], 'riz_saute')
    af('toile_lin', ['LL', 'LL'], {'L': 'fibre_lin'}, 'toile_lin')
    sf('ficelle_lin', ['fibre_lin', 'fibre_lin', 'fibre_lin'], 'minecraft:string', 2)
    sf('ficelle_coton', ['coton', 'coton'], 'minecraft:string', 2)
    af('laine_coton', ['CC', 'CC'], {'C': 'coton'}, 'minecraft:white_wool')
    sf('tisane_camomille', ['fleur_camomille', 'fleur_camomille', 'minecraft:glass_bottle'], 'tisane_camomille')
    sf('tasse_the', ['feuille_the', 'feuille_the', 'minecraft:glass_bottle'], 'tasse_the')
    sf('jus_raisin', ['grappe_raisin', 'grappe_raisin', 'grappe_raisin', 'minecraft:glass_bottle'], 'jus_raisin')
    sf('bierre_orge', ['orge', 'orge', 'cone_houblon', 'minecraft:glass_bottle'], 'bierre')
    sf('tarte_au_fraise_fraises', ['minecraft:wheat', 'minecraft:wheat', 'fraise', 'fraise', 'minecraft:sugar', 'minecraft:egg'], 'tarte_au_fraise')
    sf('coq_au_vin_raisin', ['minecraft:cooked_chicken', 'grappe_raisin', 'oignon', 'minecraft:bowl'], 'coq_au_vin')
    F.ecrire_json(os.path.join(D, 'agri_pop_corn.json'), {'type': 'minecraft:smelting', 'ingredient': I('epi_mais'), 'result': 'lemopemodv2:pop_corn',
                                                          'experience': 0.1, 'cookingtime': 160})
    af('faucille', ['II', ' I', 'S '], {'I': 'minecraft:iron_ingot', 'S': 'minecraft:stick'}, 'faucille')
    af('arrosoir', ['I  ', 'IBI', ' I '], {'I': 'minecraft:iron_ingot', 'B': 'minecraft:bucket'}, 'arrosoir')
    af('sac_graines', ['S', 'T'], {'S': 'minecraft:string', 'T': 'toile_lin'}, 'sac_graines')
    sf('herbier', ['minecraft:book', '#minecraft:small_flowers', '#minecraft:leaves'], 'herbier')
    af('ruche_herboriste', ['PPP', 'FFF', 'PPP'], {'P': '#minecraft:planks', 'F': '#minecraft:small_flowers'}, 'ruche_herboriste')
    af('terreau', ['DDD', 'DCD', 'DDD'], {'D': 'minecraft:dirt', 'C': 'compost_verdoyant'}, 'terreau', 8)
    sf('compost_verdoyant', ['#minecraft:leaves', '#minecraft:leaves', '#minecraft:leaves', 'minecraft:bone_meal'], 'compost_verdoyant', 2)
    sf('cendre_dragon', ['gemdelafleurededragon'], 'cendre_dragon', 4)
    sf('chaudron_herboriste', ['minecraft:cauldron', 'minecraft:gold_ingot'], 'chaudron_herboriste')
    af('alambic_herboriste', [' G ', 'GBG', 'III'], {'G': 'minecraft:glass', 'B': 'minecraft:glass_bottle', 'I': 'minecraft:iron_ingot'},
       'alambic_herboriste')


def main():
    for nom, f in POTAGER.items():
        parts = []
        haute = nom in HAUTES
        for s in range(4):
            if haute and s >= 2:
                bas, haut = couper(HAUTES[nom](s))
                bas.image().save(os.path.join(F.TEX_B, '%s_%d.png' % (nom, s)))
                haut.image().save(os.path.join(F.TEX_B, '%s_%d_haut.png' % (nom, s)))
                F.modele_plante('culture_%s_%d_haut' % (nom, s), nom, '%s_%d_haut' % (nom, s))
            else:
                f(s).image().save(os.path.join(F.TEX_B, '%s_%d.png' % (nom, s)))
            F.modele_plante('culture_%s_%d' % (nom, s), nom, '%s_%d' % (nom, s))
            quand = {'age': str(s), 'half': 'lower'} if haute else {'age': str(s)}
            parts.append({'when': quand, 'apply': {'model': 'lemopemodv2:block/culture_%s_%d' % (nom, s)}})
            if haute:
                parts.append({'when': {'age': str(s), 'half': 'upper'}, 'apply': {'model': 'lemopemodv2:block/culture_%s_%d_haut' % (nom, max(2, s))}})
        parts.append({'when': {'tuteur': 'true', 'half': 'lower'} if haute else {'tuteur': 'true'}, 'apply': {'model': 'lemopemodv2:block/tuteur'}})
        F.ecrire_json(os.path.join(A, 'blockstates/culture_%s.json' % nom), {'multipart': parts})
    objs = dict(POTAGER_OBJETS)
    objs['philtre_vie'] = lambda: fiole('#ff6a8a', bouchon='#f2a820', etoiles=((3, 3), (13, 5)))
    for nom, f in objs.items():
        f().image().save(os.path.join(F.TEX_I, nom + '.png'))
        F.modele_objet(nom, nom)
    for nom, f in TEXTURES_BLOCS.items():
        f().image().save(os.path.join(F.TEX_B, nom + '.png'))
    modeles_blocs()
    recettes()
    print('potager ecrit')


if __name__ == '__main__':
    main()
