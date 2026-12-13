"""Fabrique toutes les ressources de l'agriculture : textures, modeles, etats de blocs, apercus.
Usage : python3 outils/agriculture/fabriquer.py [dossier_apercus]"""
import json
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
sys.path.insert(1, os.path.join(ICI, '..', 'cuisine'))
from plats import type_recette  # noqa: E402
from pixel import Toile, ramp  # noqa: E402
from plantes import NOUVELLES, ANCIENNES  # noqa: E402
from objets import NOUVEAUX_OBJETS, ANCIENS_OBJETS  # noqa: E402

RACINE = os.path.abspath(os.path.join(ICI, '..', '..'))
A = os.path.join(RACINE, 'src/main/resources/assets/lemopemodv2')
TEX_B = os.path.join(A, 'textures/blocks/cultures')
TEX_I = os.path.join(A, 'textures/items/cultures')

# modele « crop » (4 plans en #, pour les cultures feuillues) ou « cross » (2 plans en X, pour les fleurs)
MODELE = {'avoine': 'crop', 'tomate': 'crop', 'lavande': 'crop', 'piment': 'crop', 'courge': 'crop', 'sauge': 'crop', 'belladone': 'crop',
          'lys_givre': 'cross', 'orchidee': 'cross', 'rose_dragon': 'cross',
          'ortie': 'crop', 'mandragore': 'crop', 'chevrefeuille': 'crop', 'fleur_lune': 'cross', 'fleur_etoile': 'cross', 'gingembre': 'crop',
          'menthe': 'crop', 'picenli': 'cross', 'plante_dragon': 'cross', 'riz': 'crop', 'tige_or': 'cross', 'salade': 'cross', 'plantain': 'cross'}

# blocs deja presents -> (plante, stade)
ANCIENS_BLOCS = {
    'ortiephase_0': ('ortie', 0), 'ortiephase_1': ('ortie', 1), 'ortiephase_2': ('ortie', 2), 'ortienaturel': ('ortie', 2),
    'mandragorephase_0': ('mandragore', 0), 'mandragorephase_1': ('mandragore', 1), 'mandragorephase_2': ('mandragore', 2),
    'chevrefeillephase_0': ('chevrefeuille', 0), 'chevrefeillephase_1': ('chevrefeuille', 1), 'chevrefeillephase_2': ('chevrefeuille', 2),
    'fleuredelunephase_0': ('fleur_lune', 0), 'fleuredelunephase_1': ('fleur_lune', 1), 'fleuredelunephase_2': ('fleur_lune', 2),
    'fleureetoilephase_0': ('fleur_etoile', 0), 'fleureetoilephase_1': ('fleur_etoile', 1), 'fleureetoilephase_2': ('fleur_etoile', 2),
    'gingembrephase_0': ('gingembre', 0), 'gingembrephase_1': ('gingembre', 1), 'gingembrephase_2': ('gingembre', 2),
    'menthephase_0': ('menthe', 0), 'menthephase_1': ('menthe', 1),
    'picenliphase_0': ('picenli', 0), 'piceliphase_1': ('picenli', 1), 'piceliphase_2': ('picenli', 2),
    'platedudragonphase_0': ('plante_dragon', 0), 'platedudragonphase_1': ('plante_dragon', 1),
    'rizphase_0': ('riz', 0), 'rizphase_1': ('riz', 1), 'rizphase_2': ('riz', 2), 'rizphase_3': ('riz', 3),
    'tigedorphase_0': ('tige_or', 0), 'tigedorphase_1': ('tige_or', 1),
    'saladestage_0': ('salade', 0), 'saladestage_1': ('salade', 1), 'saladestage_2': ('salade', 2),
    'plantain': ('plantain', 0),
}


def ecrire_json(chemin, d):
    os.makedirs(os.path.dirname(chemin), exist_ok=True)
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')


def modele_plante(nom_modele, plante, tex):
    m = MODELE[plante]
    ecrire_json(os.path.join(A, 'models/block', nom_modele + '.json'),
                {'parent': 'block/' + m, 'textures': {m: 'lemopemodv2:blocks/cultures/' + tex, 'particle': 'lemopemodv2:blocks/cultures/' + tex}})


def texture_tuteur():
    t = Toile()
    B = ramp('#a07848')
    for x in range(16):
        for y in range(16):
            c = B[2] if x % 4 in (1, 2) else (B[1] if x % 4 == 3 else B[3])
            if (y * 7 + x * 3) % 11 == 0:
                c = B[1]
            t.put(x, y, c)
    return t


def baton(x, z, y0=-1, y1=13):
    return {'from': [x, y0, z], 'to': [x + 1, y1, z + 1], 'shade': True,
            'faces': {f: {'uv': [0, 0, 1, 14], 'texture': '#t'} for f in ('north', 'south', 'east', 'west')}
            | {'up': {'uv': [0, 0, 1, 1], 'texture': '#t'}}}


def barre(x0, z0, x1, z1, y):
    return {'from': [x0, y, z0], 'to': [x1, y + 1, z1], 'shade': True,
            'faces': {f: {'uv': [0, 0, 12, 1], 'texture': '#t'} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}


def modeles_tuteur():
    poteaux = [baton(3, 3), baton(12, 3), baton(3, 12), baton(12, 12)]
    tex = {'t': 'lemopemodv2:blocks/cultures/tuteur', 'particle': 'lemopemodv2:blocks/cultures/tuteur'}
    ecrire_json(os.path.join(A, 'models/block/tuteur.json'), {'textures': tex, 'elements': poteaux})
    croise = poteaux + [barre(2, 3, 14, 4, 10), barre(2, 12, 14, 13, 10), barre(3, 2, 4, 14, 8), barre(12, 2, 13, 14, 8)]
    ecrire_json(os.path.join(A, 'models/block/tuteur_croise.json'), {'textures': tex, 'elements': croise})
    ecrire_json(os.path.join(A, 'blockstates/tuteur.json'), {'variants': {'croise=false': {'model': 'lemopemodv2:block/tuteur'},
                                                                         'croise=true': {'model': 'lemopemodv2:block/tuteur_croise'}}})


def modele_objet(nom, tex):
    ecrire_json(os.path.join(A, 'models/item', nom + '.json'), {'parent': 'item/generated', 'textures': {'layer0': 'lemopemodv2:items/cultures/' + tex}})


def main():
    os.makedirs(TEX_B, exist_ok=True)
    os.makedirs(TEX_I, exist_ok=True)
    # --- nouvelles plantes : 4 stades, etat de bloc multipart (stade + tuteur)
    for nom, f in NOUVELLES.items():
        parts = []
        for s in range(4):
            f(s).image().save(os.path.join(TEX_B, '%s_%d.png' % (nom, s)))
            modele_plante('culture_%s_%d' % (nom, s), nom, '%s_%d' % (nom, s))
            parts.append({'when': {'age': str(s)}, 'apply': {'model': 'lemopemodv2:block/culture_%s_%d' % (nom, s)}})
        parts.append({'when': {'tuteur': 'true'}, 'apply': {'model': 'lemopemodv2:block/tuteur'}})
        ecrire_json(os.path.join(A, 'blockstates/culture_%s.json' % nom), {'multipart': parts})
    # --- plantes deja presentes : nouvelles textures, memes blocs
    for nom, (f, n) in ANCIENNES.items():
        for s in range(n):
            f(s).image().save(os.path.join(TEX_B, '%s_%d.png' % (nom, s)))
    for bloc, (plante, s) in ANCIENS_BLOCS.items():
        modele_plante(bloc, plante, '%s_%d' % (plante, s))
    # --- tuteur
    texture_tuteur().image().save(os.path.join(TEX_B, 'tuteur.png'))
    modeles_tuteur()
    # --- objets
    for nom, f in list(NOUVEAUX_OBJETS.items()) + list(ANCIENS_OBJETS.items()):
        f().image().save(os.path.join(TEX_I, nom + '.png'))
        modele_objet(nom, nom)
    print('ressources ecrites')


if __name__ == '__main__':
    main()


# --- recettes (appelees par main_recettes) -------------------------------------
def I(x):
    return {'item': x if ':' in x else 'lemopemodv2:' + x}


def sans_forme(nom, ingr, res, n=1):
    ecrire_json(os.path.join(RACINE, 'src/main/resources/data/lemopemodv2/recipes', 'agri_' + nom + '.json'),
                {'type': type_recette(res, False), 'ingredients': [I(i) for i in ingr], 'result': {'item': 'lemopemodv2:' + res, 'count': n}})


def avec_forme(nom, motif, cles, res, n=1):
    ecrire_json(os.path.join(RACINE, 'src/main/resources/data/lemopemodv2/recipes', 'agri_' + nom + '.json'),
                {'type': type_recette(res, True), 'pattern': motif, 'key': {k: I(v) for k, v in cles.items()},
                 'result': {'item': 'lemopemodv2:' + res, 'count': n}})


def recettes():
    avec_forme('tuteur', ['S', 'S'], {'S': 'minecraft:stick'}, 'tuteur', 2)
    avec_forme('loupe', [' G', 'S '], {'G': 'minecraft:glass_pane', 'S': 'minecraft:stick'}, 'loupe_herboriste')
    avec_forme('pain_avoine', ['AAA'], {'A': 'avoine'}, 'pain_avoine')
    sans_forme('bouillie_avoine', ['avoine', 'avoine', 'minecraft:milk_bucket', 'minecraft:bowl'], 'bouillie_avoine')
    sans_forme('soupe_tomate', ['tomate', 'tomate', 'minecraft:bowl'], 'soupe_tomate')
    sans_forme('chili_braise', ['piment_braise', 'piment_braise', 'tomate', 'minecraft:bowl'], 'chili_braise')
    sans_forme('soupe_courge', ['courge_lanterne', 'minecraft:bowl'], 'soupe_courge')
    sans_forme('tisane_lavande', ['brin_lavande', 'brin_lavande', 'minecraft:glass_bottle'], 'tisane_lavande')
    sans_forme('elixir_sauge', ['feuille_sauge', 'feuille_sauge', 'feuille_sauge', 'minecraft:glass_bottle'], 'elixir_sauge')
    sans_forme('gouttes_belladone', ['baie_belladone', 'baie_belladone', 'minecraft:glass_bottle'], 'gouttes_belladone')
    sans_forme('elixir_givre', ['petale_givre', 'petale_givre', 'minecraft:snowball', 'minecraft:glass_bottle'], 'elixir_givre')
    sans_forme('elixir_arcanique', ['pollen_arcanique', 'pollen_arcanique', 'minecraft:lapis_lazuli', 'minecraft:glass_bottle'], 'elixir_arcanique')
    sans_forme('elixir_dragon', ['petale_ecarlate', 'petale_ecarlate', 'minecraft:blaze_powder', 'minecraft:glass_bottle'], 'elixir_dragon')
    # on peut toujours retirer des graines d'une recolte (pour replanter)
    for esp, prod in (('avoine', 'avoine'), ('tomate', 'tomate'), ('lavande', 'brin_lavande'), ('piment', 'piment_braise'), ('courge', 'courge_lanterne')):
        sans_forme('graine_' + esp, [prod], 'graine_' + esp, 2 if esp != 'courge' else 3)
    print('recettes ecrites')


if __name__ == '__main__':
    recettes()
