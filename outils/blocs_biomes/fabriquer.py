"""Blocs des biomes (27 decembre 2026) : 61 blocs dessines par code, avec leurs escaliers, dalles, murets, barrieres et vitres.

But : les Terres de Secheresse (rats), les Dunes Sans Fin (fennecs) et les biomes de neige n'ont presque plus de blocs de Minecraft,
et les autres biomes ont de quoi construire. Ce script ecrit tout : textures (dessins.py), modeles, etats de bloc, butins, recettes,
etiquettes, noms, structures (.nbt : les blocs de Minecraft y sont remplaces) et la liste Java `deco/ListeBlocsBiomes.java`,
lue par `deco/BlocsPeuples.java`. Les sols et decors des biomes sont dans `deco/SolsBiomes.java` et `deco/DecorsBiomes.java`.

    python3 outils/blocs_biomes/fabriquer.py   (depuis la racine)

Il reutilise les fonctions de outils/blocs_peuples/fabriquer.py.
"""
import glob
import gzip
import importlib.util
import os
import struct
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
from dessins import DESSINS  # noqa: E402

_s = importlib.util.spec_from_file_location('blocs_peuples', os.path.join(ICI, '..', 'blocs_peuples', 'fabriquer.py'))
F = importlib.util.module_from_spec(_s)
_s.loader.exec_module(F)

EDM, ED = ['esc', 'dalle', 'muret'], ['esc', 'dalle']
# id, forme, matiere, theme, lumiere, variantes, textures, nom, complement (pour nommer les variantes)
# formes en plus : sable (tombe), neige_sol (la neige de Minecraft ne s'y pose pas), verre (translucide), treillis (ajoure), plante
BLOCS = [
    # --- Rats, Terres de Secheresse
    ('sable_rouille', 'sable', 'sable', 'rats', 0, [], 'sable_rouille', "Sable rouillé", None),
    ('gres_rouille', 'cube', 'pierre', 'rats', 0, EDM, ('gres_rouille', 'gres_rouille_dessus'), "Grès rouillé", "en grès rouillé"),
    ('gres_rouille_poli', 'cube', 'pierre', 'rats', 0, EDM, 'gres_rouille_poli', "Grès rouillé poli", "en grès rouillé poli"),
    ('briques_rouille', 'cube', 'pierre', 'rats', 0, EDM, 'briques_rouille', "Briques rouillées", "en briques rouillées"),
    ('gres_rouille_grave', 'cube', 'pierre', 'rats', 0, [], 'gres_rouille_grave', "Grès rouillé au rat", None),
    ('colonne_rouille', 'buche', 'pierre', 'rats', 0, [], ('colonne_rouille', 'colonne_rouille_dessus'), "Colonne de grès rouillé", None),
    ('roche_mesa', 'cube', 'pierre', 'rats', 0, EDM, 'roche_mesa', "Roche des mesas", "en roche des mesas"),
    ('argile_ocre', 'cube', 'pierre', 'rats', 0, EDM, 'argile_ocre', "Argile ocre", "en argile ocre"),
    ('argile_creme', 'cube', 'pierre', 'rats', 0, EDM, 'argile_creme', "Argile crème", "en argile crème"),
    ('ferraille', 'cube', 'metal', 'rats', 0, [], 'ferraille', "Tas de ferraille", None),
    ('engrenages_rouilles', 'cube', 'metal', 'rats', 0, ['dalle'], 'engrenages_rouilles', "Engrenages rouillés", "d'engrenages"),
    ('lampe_ferraille', 'cube', 'metal', 'rats', 15, [], 'lampe_ferraille', "Lampe de ferraille", None),
    ('buche_baobab_mort', 'buche', 'bois', 'rats', 0, [], ('buche_baobab_mort', 'buche_baobab_mort_dessus'), "Bûche de baobab mort", None),
    ('bois_baobab_mort', 'buche', 'bois', 'rats', 0, [], ('buche_baobab_mort', 'buche_baobab_mort'), "Bois de baobab mort", None),
    ('planches_baobab_mort', 'cube', 'bois', 'rats', 0, ['esc', 'dalle', 'barriere'], 'planches_baobab_mort', "Planches de baobab mort", "en baobab mort"),
    ('herbe_rouille', 'plante', 'plante', 'rats', 0, [], 'herbe_rouille', "Herbe rouille", None),
    ('ronce_rouille', 'plante', 'plante', 'rats', 0, [], 'ronce_rouille', "Ronce de rouille", None),
    # --- Fennecs, Dunes Sans Fin
    ('sable_dunes', 'sable', 'sable', 'fennecs', 0, [], 'sable_dunes', "Sable des dunes", None),
    ('gres_dunes', 'cube', 'pierre', 'fennecs', 0, EDM, ('gres_dunes', 'gres_dunes_dessus'), "Grès des dunes", "en grès des dunes brut"),
    ('gres_dunes_poli', 'cube', 'pierre', 'fennecs', 0, EDM, 'gres_dunes_poli', "Grès des dunes poli", "en grès des dunes poli"),
    ('briques_dunes', 'cube', 'pierre', 'fennecs', 0, EDM, 'briques_dunes', "Briques des dunes", "en briques des dunes"),
    ('gres_dunes_soleil', 'cube', 'pierre', 'fennecs', 0, [], 'gres_dunes_soleil', "Grès des dunes au fennec", None),
    ('colonne_dunes', 'buche', 'pierre', 'fennecs', 0, [], ('colonne_dunes', 'colonne_dunes_dessus'), "Colonne des dunes", None),
    ('roche_ambree', 'cube', 'pierre', 'fennecs', 0, EDM, 'roche_ambree', "Roche ambrée", "en roche ambrée"),
    ('torchis_dunes', 'cube', 'pierre', 'fennecs', 0, EDM, 'torchis_dunes', "Torchis des dunes", "en torchis"),
    ('mosaique_oasis', 'cube', 'pierre', 'fennecs', 0, ED, 'mosaique_oasis', "Mosaïque de l'oasis", "en mosaïque de l'oasis"),
    ('mosaique_crepuscule', 'cube', 'pierre', 'fennecs', 0, ED, 'mosaique_crepuscule', "Mosaïque du crépuscule", "en mosaïque du crépuscule"),
    ('moucharabieh', 'treillis', 'bois', 'fennecs', 0, ['vitre'], 'moucharabieh', "Moucharabieh", "de moucharabieh"),
    ('verre_dunes', 'verre', 'verre', 'fennecs', 0, ['vitre'], 'verre_dunes', "Verre des dunes", "de verre des dunes"),
    ('lampe_dunes', 'cube', 'metal', 'fennecs', 15, [], 'lampe_dunes', "Lampe des dunes", None),
    ('herbe_dunes', 'plante', 'plante', 'fennecs', 0, [], 'herbe_dunes', "Herbe des dunes", None),
    ('fleur_dunes', 'plante', 'plante', 'fennecs', 0, [], 'fleur_dunes', "Fleur du crépuscule", None),
    # --- Neiges
    ('neige_scintillante', 'neige_sol', 'neige', 'nord', 0, [], 'neige_scintillante', "Neige scintillante", None),
    ('neige_tassee', 'cube', 'neige', 'nord', 0, EDM, 'neige_tassee', "Neige tassée", "en neige tassée"),
    ('granit_givre', 'cube', 'pierre', 'nord', 0, EDM, 'granit_givre', "Granit de givre", "en granit de givre"),
    ('granit_givre_poli', 'cube', 'pierre', 'nord', 0, EDM, 'granit_givre_poli', "Granit de givre poli", "en granit de givre poli"),
    ('briques_givre', 'cube', 'pierre', 'nord', 0, EDM, 'briques_givre', "Briques de givre", "en briques de givre"),
    ('briques_givre_enneigees', 'cube', 'pierre', 'nord', 0, EDM, 'briques_givre_enneigees', "Briques de givre enneigées", "en briques enneigées"),
    ('granit_givre_grave', 'cube', 'pierre', 'nord', 0, [], 'granit_givre_grave', "Granit de givre au flocon", None),
    ('colonne_givre', 'buche', 'pierre', 'nord', 0, [], ('colonne_givre', 'colonne_givre_dessus'), "Colonne de givre", None),
    ('cristal_des_neiges', 'cube', 'cristal', 'nord', 7, EDM, 'cristal_des_neiges', "Cristal des neiges", "en cristal des neiges"),
    ('glace_cristal', 'verre', 'glace_claire', 'nord', 0, [], 'glace_cristal', "Glace de cristal", None),
    ('glace_prismatique', 'verre', 'verre', 'nord', 4, ['vitre'], 'glace_prismatique', "Glace prismatique", "de glace prismatique"),
    ('carreaux_glace', 'cube', 'cristal', 'nord', 0, ED, 'carreaux_glace', "Carreaux de glace", "en carreaux de glace"),
    ('planches_sapin_neige', 'cube', 'bois', 'nord', 0, ['esc', 'dalle', 'barriere'], 'planches_sapin_neige', "Planches de sapin enneigé", "en sapin enneigé"),
    ('feuilles_sapin_neige', 'feuilles', 'feuilles', 'nord', 0, [], 'feuilles_sapin_neige', "Feuilles de sapin enneigé", None),
    ('buche_bouleau_hiver', 'buche', 'bois', 'nord', 0, [], ('buche_bouleau_hiver', 'buche_bouleau_hiver_dessus'), "Bûche de bouleau d'hiver", None),
    ('bois_bouleau_hiver', 'buche', 'bois', 'nord', 0, [], ('buche_bouleau_hiver', 'buche_bouleau_hiver'), "Bois de bouleau d'hiver", None),
    ('planches_bouleau_hiver', 'cube', 'bois', 'nord', 0, ['esc', 'dalle', 'barriere'], 'planches_bouleau_hiver', "Planches de bouleau d'hiver", "en bouleau d'hiver"),
    ('feuilles_bouleau_hiver', 'feuilles', 'feuilles', 'nord', 0, [], 'feuilles_bouleau_hiver', "Feuilles de bouleau d'hiver", None),
    ('lampe_givre', 'cube', 'cristal', 'nord', 15, [], 'lampe_givre', "Lampe de givre", None),
    ('herbe_gelee', 'plante', 'plante', 'nord', 0, [], 'herbe_gelee', "Herbe gelée", None),
    ('eclat_givre', 'plante', 'plante_cristal', 'nord', 6, [], 'eclat_givre', "Bouquet de cristaux de givre", None),
    # --- les autres biomes : lacs volcaniques, Egypte, Orient, lagon, Sanctuaire, marais
    ('basalte_braise', 'cube', 'pierre', 'volcan', 6, [], 'basalte_braise', "Basalte de braise", None),
    ('briques_basalte', 'cube', 'pierre', 'volcan', 0, EDM, 'briques_basalte', "Briques de basalte", "en briques de basalte"),
    ('briques_gres_blanc', 'cube', 'pierre', 'fennecs', 0, EDM, 'briques_gres_blanc', "Briques de grès blanc", "en briques de grès blanc"),
    ('gres_blanc_hieroglyphes', 'cube', 'pierre', 'fennecs', 0, [], 'gres_blanc_hieroglyphes', "Grès blanc aux hiéroglyphes", None),
    ('laque_rouge', 'cube', 'bois', 'orient', 0, ['esc', 'dalle', 'barriere'], 'laque_rouge', "Bois laqué rouge", "en bois laqué"),
    ('briques_nacre', 'cube', 'pierre', 'lagon', 0, EDM, 'briques_nacre', "Briques de nacre", "en briques de nacre"),
    ('pave_petales', 'cube', 'pierre', 'tortues', 0, EDM, 'pave_petales', "Pavé aux pétales", "en pavé aux pétales"),
    ('briques_marais', 'cube', 'pierre', 'marais', 0, EDM, 'briques_marais', "Briques du marais", "en briques du marais"),
]
SOLS = ('sable_rouille', 'sable_dunes', 'neige_scintillante')
ROCHES = ('roche_mesa', 'argile_ocre', 'argile_creme', 'gres_rouille', 'gres_dunes', 'roche_ambree', 'granit_givre')
F.BLOCS, F.PREFIXE = BLOCS, 'biomes_'
F.TOURNES = {'sable_rouille', 'sable_dunes', 'neige_scintillante', 'roche_mesa', 'roche_ambree', 'granit_givre', 'torchis_dunes'}


def recettes():
    f, t, h, sf = F.forme, F.tailleur, F.huit_autour, F.sans_forme

    def carre(depuis, vers, n=4):
        f(vers, ["BB", "BB"], {"B": depuis}, vers, n)

    # chaque desert et la neige : roche -> polie -> briques, bloc grave, colonne
    for brut, poli, brique, grave, colonne in (('gres_rouille', 'gres_rouille_poli', 'briques_rouille', 'gres_rouille_grave', 'colonne_rouille'),
                                              ('gres_dunes', 'gres_dunes_poli', 'briques_dunes', 'gres_dunes_soleil', 'colonne_dunes'),
                                              ('granit_givre', 'granit_givre_poli', 'briques_givre', 'granit_givre_grave', 'colonne_givre')):
        carre(brut, poli)
        carre(poli, brique)
        f(grave, ["B", "B"], {"B": poli + '_dalle'}, grave)
        f(colonne, ["B", "B"], {"B": poli}, colonne, 2)
        for x in (poli, brique, grave, colonne):
            t(x + '_tailleur', brut, x)
        for x in (brique, grave, colonne):
            t(x + '_tailleur_poli', poli, x)
    carre('sable_rouille', 'gres_rouille', 1)
    carre('sable_dunes', 'gres_dunes', 1)
    # rats
    h('argile_ocre', 'gres_rouille', 'minecraft:yellow_dye')
    h('argile_creme', 'gres_rouille', 'minecraft:white_dye')
    h('roche_mesa', 'gres_rouille', 'minecraft:red_dye')
    f('ferraille', ["TI", "IT"], {"T": 'tole_rouillee', "I": 'minecraft:iron_nugget'}, 'ferraille', 2)
    f('engrenages_rouilles', [" T ", "TIT", " T "], {"T": 'tole_rouillee', "I": 'minecraft:iron_ingot'}, 'engrenages_rouilles', 4)
    f('lampe_ferraille', [" T ", "TLT", " T "], {"T": 'tole_rouillee', "L": 'minecraft:torch'}, 'lampe_ferraille', 2)
    # fennecs
    f('torchis_dunes', ["SB", "BS"], {"S": 'sable_dunes', "B": 'minecraft:wheat'}, 'torchis_dunes', 4)
    f('mosaique_oasis', ["PCP", "CPC", "PCP"], {"P": 'gres_dunes_poli', "C": 'minecraft:cyan_dye'}, 'mosaique_oasis', 5)
    f('mosaique_crepuscule', ["PCP", "CPC", "PCP"], {"P": 'gres_dunes_poli', "C": 'minecraft:red_dye'}, 'mosaique_crepuscule', 5)
    f('moucharabieh', ["S S", " S ", "S S"], {"S": 'minecraft:stick'}, 'moucharabieh', 2)
    h('verre_dunes', 'minecraft:glass', 'sable_dunes')
    f('lampe_dunes', [" G ", "GLG", " G "], {"G": 'minecraft:gold_nugget', "L": 'minecraft:torch'}, 'lampe_dunes', 2)
    # neiges
    carre('neige_scintillante', 'neige_tassee')
    carre('neige_tassee', 'brique_de_neige')
    sf('briques_givre_enneigees', ['briques_givre', 'minecraft:snowball'], 'briques_givre_enneigees')
    carre('eclat_givre', 'cristal_des_neiges', 1)
    sf('eclat_givre', ['cristal_des_neiges'], 'eclat_givre', 4)
    carre('glace_cristal', 'carreaux_glace')
    h('glace_prismatique', 'glace_cristal', 'cristal_des_neiges')
    f('lampe_givre', [" G ", "GLG", " G "], {"G": 'eclat_givre', "L": 'minecraft:torch'}, 'lampe_givre', 2)
    # autres biomes
    carre('minecraft:polished_basalt', 'briques_basalte')   # 4 basaltes bruts donnent deja le basalte poli de Minecraft
    h('basalte_braise', 'minecraft:basalt', 'minecraft:magma_block')
    carre('gresblanc', 'briques_gres_blanc')
    f('gres_blanc_hieroglyphes', ["B", "B"], {"B": 'briques_gres_blanc_dalle'}, 'gres_blanc_hieroglyphes')
    h('laque_rouge', 'cerisier_planks', 'minecraft:red_dye')
    h('briques_nacre', 'minecraft:stone_bricks', 'minecraft:nautilus_shell')
    h('pave_petales', 'minecraft:polished_diorite', 'minecraft:pink_dye')
    h('briques_marais', 'minecraft:mossy_stone_bricks', 'minecraft:clay_ball')
    # bois
    for bois in ('baobab_mort', 'bouleau_hiver'):
        sf('planches_' + bois, ['buche_' + bois], 'planches_' + bois, 4)
        sf('planches_%s_bois' % bois, ['bois_' + bois], 'planches_' + bois, 4)
        f('bois_' + bois, ["BB", "BB"], {"B": 'buche_' + bois}, 'bois_' + bois, 3)
    F.recettes_variantes()


def etiquettes():
    F.etiquettes()
    e = F.etiquette
    mod = [F.MOD + x for x in SOLS[:2]]
    roches = [F.MOD + x for x in ROCHES] + [F.MOD + 'gresblanc']
    # les filons (Minecraft, nains, givrelithe...) remplacent les blocs de base_stone_overworld : sans cela, plus de minerais ici
    e(F.M + 'tags/blocks/base_stone_overworld.json', roches)
    forge = 'src/main/resources/data/forge/tags/'
    for genre in ('blocks', 'items'):
        e(F.M + 'tags/%s/sand.json' % genre, mod)
        e(forge + genre + '/sand.json', mod)
        e(forge + genre + '/stone.json', roches)
    for nom in ('stone_tool_materials', 'stone_crafting_materials'):   # outils de pierre et four avec les roches d'ici
        e(F.M + 'tags/items/%s.json' % nom, roches)
    e(F.M + 'tags/blocks/ice.json', [F.MOD + 'glace_cristal', F.MOD + 'glace_ancienne'])
    e(F.M + 'tags/blocks/impermeable.json', [F.MOD + x for x in ('verre_dunes', 'glace_prismatique', 'glace_cristal')])


# ----------------------------------------------------------------------------- structures deja faites (.nbt)
GLACE = {'blue_ice': 'cristal_des_neiges', 'packed_ice': 'glace_ancienne', 'ice': 'glace_prismatique', 'snow_block': 'neige_tassee', 'snow': None,
         'sea_lantern': 'lampe_givre'}
STRUCTURES = {'ice_peak?': GLACE, 'zone_neige?': GLACE, 'antre_grand_yeti': GLACE}
# copies : le meme nid, sur le sable des rats (world/structure/Nidvautour1Structure et 3)
COPIES = {'nid_vautour1': ('nid_vautour1_rouille', {'sand': 'sable_rouille'}), 'nid_vautour3': ('nid_vautour3_rouille', {'sand': 'sable_rouille'})}


def remplacer_noms(brut, noms):
    """Change les noms de blocs dans un fichier NBT decompresse : chaque texte y est precede de sa longueur sur deux octets."""
    for avant, apres in noms.items():
        a = ('minecraft:' + avant).encode()
        b = (F.MOD + apres if apres else 'minecraft:air').encode()
        debut = b'\x08\x00\x04Name'
        brut = brut.replace(debut + struct.pack('>H', len(a)) + a, debut + struct.pack('>H', len(b)) + b)
    return brut


def structures():
    for nom, (copie, noms) in COPIES.items():
        with open(F.D + 'structures/' + nom + '.nbt', 'rb') as f:
            apres = remplacer_noms(gzip.decompress(f.read()), noms)
        with open(F.D + 'structures/' + copie + '.nbt', 'wb') as f:
            f.write(gzip.compress(apres, mtime=0))
    for motif, noms in STRUCTURES.items():
        for chemin in glob.glob(F.D + 'structures/' + motif + '.nbt'):
            with open(chemin, 'rb') as f:
                avant = gzip.decompress(f.read())
            apres = remplacer_noms(avant, noms)
            if apres != avant:
                with open(chemin, 'wb') as f:
                    f.write(gzip.compress(apres, mtime=0))


if __name__ == '__main__':
    for nom, dessin in DESSINS.items():
        dessin().save(F.A + 'textures/blocks/' + nom + '.png')
    F.modeles()
    F.butins()
    recettes()
    etiquettes()
    F.langue()
    F.java('ListeBlocsBiomes', 'outils/blocs_biomes/fabriquer.py')
    structures()
    n = sum(1 + len(F.variantes(b)) for b in BLOCS)
    print('%d blocs (%d de base, %d variantes)' % (n, len(BLOCS), n - len(BLOCS)))
