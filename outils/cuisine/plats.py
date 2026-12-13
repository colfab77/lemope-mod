"""Les plats qui se preparent a l'Atelier de cuisine (et plus a l'etabli).

Les generateurs de recettes (cuisine/fabriquer.py, agriculture/fabriquer.py, agriculture/fabriquer2.py) appellent
type_recette() : si le resultat est un plat, la recette prend le type de l'atelier.
"""

PLATS = {
    # cuisine (champignons, racines, ration)
    'fricassee_girolles', 'morilles_creme', 'omelette_champignons', 'plat_noir', 'poelee_cepes', 'puree_topinambour',
    'ration_voyage', 'sauce_raifort', 'soupe_hiver', 'soupe_pied_mouton',
    # agriculture
    'bouillie_avoine', 'cassoulet', 'chili_braise', 'compote_poire', 'confiture_fraise', 'coq_au_vin', 'galette_orge',
    'jus_orange', 'jus_raisin', 'limonade', 'pain_ail', 'pain_avoine', 'pain_mais', 'peches_miel', 'pizza', 'riz_saute',
    'salade_fruits', 'salade_radis', 'soupe_chou', 'soupe_courge', 'soupe_oignon', 'soupe_tomate', 'tarte_au_citron',
    'tarte_au_fraise', 'tarte_cerises', 'tarte_myrtille', 'tasse_the', 'tisane_camomille', 'tisane_lavande',
}

# anciennes recettes (MCreator, fichiers ecrits a la main) passees a l'atelier par atelier.py
ANCIENNES = [
    'brioche_recette', 'crepe_recette', 'croissant_plateau_recette', 'eclaire_au_choco_recette', 'item_croissant_recette', 'macaron_recette',
    'religieuse_recette', 'sushi_1recette', 'sushi_2recette', 'sushi_2recette_2', 'sushi_3gingembrerecette', 'tarte_au_choco_recette',
    'tarte_au_citron_recette', 'tarte_au_fraise_recette', 'pizza_recette', 'item_pain_au_choco_recette', 'pain_au_choco_plateau_recette',
    'donuts_recette', 'croque_monsieur_recette', 'sandwitch_recette', 'coupe_de_glace_recette', 'coq_au_vin_recette', 'bollederizrecette',
    'bolleortierecette', 'brochettedesaumonrecette', 'saladedeplantainrecette', 'saladepicenlierecette', 'saladesaladerecette',
    'soupedepicenlie_recette', 'tassecafe_recette',
]


def type_recette(res, forme):
    """Type de recette pour ce resultat : celui de l'atelier pour un plat, sinon l'etabli."""
    nom = res.split(':')[-1]
    if nom in PLATS:
        return 'lemopemodv2:cuisine_shaped' if forme else 'lemopemodv2:cuisine_shapeless'
    return 'minecraft:crafting_shaped' if forme else 'minecraft:crafting_shapeless'
