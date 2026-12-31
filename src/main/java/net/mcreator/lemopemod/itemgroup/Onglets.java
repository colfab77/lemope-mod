package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.NonNullList;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Le rangement du menu creatif. TOUT SE DECIDE ICI : l'onglet d'un objet et sa place dans l'onglet, par son identifiant.
 * <p>
 * Un « * » remplace n'importe quoi ; le nom exact passe avant un motif, et le motif le plus long gagne. Un objet qui n'est ecrit
 * nulle part reste dans l'onglet de son .group(...), a la fin. Un objet sans .group(...) reste cache.
 * <p>
 * Regle : ce qui vient d'un biome ou de son peuple (creatures, blocs, plantes, equipement) va dans l'onglet de ce biome. Les onglets
 * communs ne gardent que ce qui n'est d'aucun biome. Quand un peuple recoit son biome, il quitte PEUPLES.
 * <p>
 * Il y a 20 onglets, soit deux pages pleines apres celle de Minecraft. Un 21e ouvrirait une page presque vide. Verifier avec :
 * python3 outils/verifier_onglets.py
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Onglets extends Lemopemodv2ModElements.ModElement {
	// ----- page 1 : les biomes et leurs peuples, dans l'ordre du voyage
	/** Le Sanctuaire Verdoyant : tortues, papillons et leurs plantes. */
	public static final Onglet TORTUES = new Onglet("lemope_tortues", "lantern", //
			// creatures
			"tortuereine_spawn_egg tortue*_spawn_egg tribulon_spawn_egg monturesquelettiquenonsquelettique_spawn_egg papillongeant*", //
			"papilloni_spawn_egg itemoeufpapillon mouton_verdoyant_spawn_egg igrogne_spawn_egg apz_spawn_egg apz_royal_spawn_egg oeufapz", //
			"champi_spawn_egg chompchomp_spawn_egg verdore_spawn_egg beezdardar_spawn_egg arachnobulbe_spawn_egg toucan_spawn_egg", //
			// blocs et decoration
			"cocotier_log cocotier_wood cocotier_planks cocotier_stairs cocotier_slab cocotier_fence cocotier_fence_gate cocotier_*", //
			"poussepalmier sabledecorail cobblestonecircle cobblestoneflowers cobblestonetree blocdefibredenoixdecoco blockortie", //
			"laineverdoyante lit_verdoyant pave_petales*", //
			"lantern lanternbois vasepetitsanstortue vasetortuepetit poterietributtortuereine statuewarriortortue_* tambourtortue", //
			"tabletteanciennedestortues supportatabletteancienne tabletteanciennetortueavecsupport rochemedical* alambic", //
			// fleurs
			"iris* hibiscus* plumbago* avalvivant* fleurerose_* fleuredelotus fleurdeloublie dentecielrouge nenuphare", //
			// graines et recoltes
			"bonemealcustomplante ortieseed feuilleortie fibreortie plantainseed feuilleplantain menthegraine menthefeuille", //
			"chevrefeilleseed feuille_chevrefeille fleure_chevrefeille mandragoreseed mandragoreitem grainepicenlie picenliphase_0", //
			"piceliphase_* latexpicenlie", //
			"fleuredeluneseed fleuredelunefruit grainefleureetoile fruitfleureetoile grainedefleurededragon gemdelafleurededragon", //
			"tigedorfruit racinedetigedor gogifruit gingembre saladeseed salade noixdecocobloc noixdecocoouverte fibredecoco", //
			// plats et remedes
			"brochettedesaumon soupeortie soupedepicenlie saladesalade saladedeplantain saladepicenlie caffetdepicenlie noixdecocoboisson", //
			"medicamentalamenthe essencedeplantain potiondefleurdelune potiondefleursdeloublie", //
			// equipement et monnaie
			"sauf_conduit lettre_empereur daguetortue ecaille_cuivre coeur_lotus samourai_tortue_* voyageur_tortue_* griffes_igrogne aiguillon_beezdardar lance_beezdardar dard_beezdardar croc_igrogne aile_reine_papillon batonpapillon batonpapillonnier armurepapillon_* sacochepapillon chapeau*_helmet casque_laine_verdoyante_helmet tenue_laine_*", //
			"piecetortue piecedelareinetortue");
	/** La Valse Macabre : squelettes, sangtere, Sombreos et necromancie. */
	public static final Onglet VALSE = new Onglet("lemope_valse", "tetededragonsquelettique", //
			"arc_os talisman_fletrissure offrande_geant offrande_reine offrande_dragon", //
			// creatures
			"empereurdessquelettespassif_spawn_egg reinedessquelettes_spawn_egg geantsquelette_spawn_egg trexsquelettique_spawn_egg", //
			"dragonsquelette_spawn_egg minisquelette* squelette* magesqueletique_spawn_egg vagabonsquelette_spawn_egg", //
			"loupssquelettique_spawn_egg raptorsquelettique_spawn_egg", //
			"monturesquelletique_spawn_egg charsquelettique_spawn_egg chevaliersquelettique_spawn_egg coffreentitesquelettique_spawn_egg", //
			"dragonsquelettiqueinvocation_spawn_egg wylkroms_squelettique_spawn_egg chevalier_wylkroms_spawn_egg char_wylkroms_spawn_egg", //
			"dromaxe_squelettique_spawn_egg chevalier_dromaxe_spawn_egg oeufdragonroyal friandise_*", //
			// necromancie
			"autelnecromancien livrenecromancievierge grimoire_forge glyphe_necro_* livreminionsquelette_t_1 livreminionsquelette_t_2", //
			"livreminionsquelette_t_3 livrenecromancienfermiersquelettique livrenecromancienepeesquelettique", //
			"livrenecromancienloupssquelettique", //
			"livrenecromanciemonturesquelettique livrenecromanciecharsquelettique livrenecromancieinvocationchestsqueletique", //
			"livrenecromanciedragonsquelettique livresort* bouteildemananecromancien amulettemananecromancien batonnecromancien_1", //
			// armes et armures
			"epeesqueletique epeequeletique_2 epeesquelettique_4 epeesqueletiquelegendaire hachesquelettique lancesquelettique", //
			"lamedoublefauxnecromancie bombes_1 bonearrow", //
			"armuresquelettiquedebase_* armuresquelette_* armureguerriernecomancien_* robenecromancien_* armureroidessquelette_*", //
			"tetedragonsquellettecasque_helmet", //
			// objets
			"pieceempereurdessquelettes pieceempereurdessquelettes_2 sangtereore sangtereitem ossanctifier cendreossanctifeir roue", //
			"cabinecharsquelettique pomme_macabre elexirederesurection disque_*", //
			// blocs et decoration
			"blackstone blackcobblestone blackcobbleddeepslate black_stones_slab black_stones_stairs blackstonebricks", //
			"blackcrackedstonebricks blackstonebrickshaut black_stones_bricks_slab black_stones_bricks_stairs blackchiseledquartzblock", //
			"blackquartzpillar blackstonehead blackboneblock blackironbars", //
			"blackdeathlog blackdeathwood_wood blackdeathwood_planks blackdeathwood_stairs blackdeathwood_slab blackdeathwood_fence", //
			"blackdeathwood_fence_gate blackdeathwood_* fleursdelamort pierretombale_* cranedesquelletteempiller", //
			"cranedecrystalnecromancien squeletteblockentier tetededragonsquelettique");
	/** Les Dunes Sans Fin et le Desert de Braises Blanches. */
	public static final Onglet DESERT = new Onglet("lemope_desert", "icone_fennecs", //
			// fennecs
			"fennec_* gerboise_course_spawn_egg scarabee_bat_spawn_egg scorpion_fennec_spawn_egg oeuf_scorpion_* ver_des_sables_spawn_egg", //
			"char_a_voile cage_de_capture cage_de_capture_pleine sacoche_contrebandier", //
			// Egypte et betes du desert
			"egypte_* sphinx_scorpion_spawn_egg taureau_celeste_spawn_egg hippodesable_spawn_egg vautour_spawn_egg nid_vautour_vide", //
			"nid_vautour_plein", //
			// clan des piquants
			"piquant_* colosse_saguaro_spawn_egg fleur_de_saguaro lance_de_piquant bouture_de_piquant gardien_piquant_spawn_egg", //
			// blocs
			"sable_dunes gres_dunes gres_dunes_escalier gres_dunes_dalle gres_dunes_muret gres_dunes_poli* briques_dunes* gres_dunes_taille*", //
			"gres_dunes_soleil colonne_dunes roche_ambree* torchis_dunes* mosaique_oasis* mosaique_crepuscule* moucharabieh*", //
			"verre_dunes* lampe_dunes toile_tente_fennec* tapis_fennec* herbe_dunes fleur_dunes", //
			"sableblanc gresblanc briques_gres_blanc* gres_blanc_hieroglyphes");
	/** Les biomes de neige. */
	public static final Onglet GRAND_NORD = new Onglet("lemope_grand_nord", "icone_kobolds", //
			// kobolds, yetis, geants
			"kobold_* smilodon_* yack_spawn_egg grandyeti_spawn_egg miniyeti_spawn_egg yeti_corne_spawn_egg coeur_yeti geant_* troll_*", //
			// clan de Noel
			"noel_* grelot_traineau cadeau_noel grand_cadeau_noel", //
			// betes
			"fenrir_spawn_egg volf_spawn_egg louplicorn_spawn_egg abominotouffe* pinguin_spawn_egg bebepinguin_spawn_egg oeufpinguin beau_galet bouteille_mer", //
			"escargotpolaire_spawn_egg polarpuffle_spawn_egg villageoisflake_spawn_egg roiflake_spawn_egg glacies_spawn_egg", //
			"decharne_spawn_egg", //
			// givrelithe
			"givrelithe givrelitheitem givrelithethinks_sword givrelithethinks_pickaxe givrelithethinks_axe givrelithethinks_shovel", //
			"givrelithethinks_hoe givrelithearmure_armor_* pic_de_glace_lancer_distance_1", //
			// blocs
			"snowstairs snowslab brique_de_neige* neigepoudreuse neigegele icebrick icestairs iceslab packedicestairs packediceslab", //
			"neige_scintillante neige_tassee* granit_givre granit_givre_escalier granit_givre_dalle granit_givre_muret granit_givre_poli*", //
			"briques_givre briques_givre_* granit_givre_grave colonne_givre glace_ancienne* glace_cristal carreaux_glace*", //
			"glace_prismatique* cristal_des_neiges* eclat_givre picdeglace lampe_givre", //
			"buche_sapin_neige bois_sapin_neige planches_sapin_neige* feuilles_sapin_neige", //
			"buche_bouleau_hiver bois_bouleau_hiver planches_bouleau_hiver* feuilles_bouleau_hiver", //
			"fourrure_yeti* laineabominotouffe lit_abominotouffe herbe_gelee fleuredegivre");
	/** Les Terres de Secheresse. */
	public static final Onglet RATS = new Onglet("lemope_rats", "icone_rats", //
			"rat_* raton_de_monte vautour_guerre_spawn_egg oeuf_vautour_guerre grand_vautour_spawn_egg oeuf_grand_vautour guano_rat mousquet_rat cartouche_rat bombe_rat", //
			// blocs
			"sable_rouille gres_rouille gres_rouille_escalier gres_rouille_dalle gres_rouille_muret gres_rouille_poli* briques_rouille*", //
			"gres_rouille_grave colonne_rouille roche_mesa* argile_ocre* argile_creme* terre_craquelee_rouge*", //
			"buche_baobab_mort bois_baobab_mort planches_baobab_mort* planches_recup planches_recup* tole_rouillee* ferraille", //
			"engrenages_rouilles* caisse_poudre lampe_ferraille herbe_rouille ronce_rouille");
	/** Le Lac de la Desolation, le Lagon des sirenes et la Fosse du kraken. */
	public static final Onglet MARAIS = new Onglet("lemope_marais", "icone_hommes_grenouilles", //
			"grenouille_* libellule_des_brumes_spawn_egg lezard_* crapaud_tonnerre_spawn_egg hydre_du_marais_spawn_egg", //
			// plantes carnivores
			"dionee_spawn_egg nepenthes_spawn_egg rossolis_spawn_egg rafflesia_spawn_egg", //
			// ocean
			"sirene_* hippocampe_spawn_egg kraken_spawn_egg", //
			// blocs
			"briques_marais* briques_nacre*");
	/** Le Jardin des Geants et la Foret des Spores. */
	public static final Onglet JARDIN = new Onglet("lemope_jardin", "icone_feuilles", //
			// feuilles
			"feuille_reine_spawn_egg feuille_*_spawn_egg feuillage_* seve_de_vie petale_royal plume_colibri", //
			// champignons
			"champignon_chef_spawn_egg champignon_*_spawn_egg chapeau_moisi", //
			// gobelins
			"gobelin_* oreille_gobelin");
	/** La future Foret d'Argentfeuille. */
	public static final Onglet ELFES = new Onglet("lemope_elfes", "icone_elfes", //
			"elfe_* biche_sylve_spawn_egg arc_sylve autel_sylve glyphe_vierge glyphe_*", //
			// seves
			"collecteur_seve autel_offrandes seve_chene seve_bouleau seve_chene_noir seve_carmin seve_biscornue resine_sapin latex_acajou", //
			"gomme_acacia", //
			// blocs
			"buche_argentfeuille bois_argentfeuille planches_argentfeuille* feuilles_argentfeuille");
	/** La future montagne des nains. */
	public static final Onglet NAINS = new Onglet("lemope_nains", "icone_nains", //
			"nain_* enclume_runique eclat_runique rune_* pierre_rune_*", //
			// blocs
			"brique_forteresse_naine* pierre_runique_gravee dalle_de_forge* grille_rivets* buche_pin_de_fer bois_pin_de_fer", //
			"planches_pin_de_fer*");
	/** La Foret des Petales, la foret de bambou et le Royaume du Dieu-Dragon. */
	public static final Onglet ORIENT = new Onglet("lemope_orient", "cerisier_leaves", //
			"panda_* tigre_blanc_spawn_egg tigre_feu_spawn_egg", //
			// blocs
			"cerisier_log cerisier_wood cerisier_planks cerisier_stairs cerisier_slab cerisier_fence cerisier_fence_gate porte_cerisier", //
			"cerisier_* cerisier_leaves poussecerisier particuledecerisier bambou_geant planches_bambou* papier_shoji* tuile_toit*", //
			"gravier_ratisse* laque_rouge*", //
			// meubles et repas
			"petitetablejaponnaise* zabuton* rizseed riz rizbolle riz_saute sushi_* sake");

	// ----- page 2 : ce qui n'a pas (ou pas encore) de biome, puis les onglets communs
	/** Les peuples qui n'ont pas encore leur biome. */
	public static final Onglet PEUPLES = new Onglet("lemope_peuples", "icone_felines", //
			// felins
			"felin_albatre_* felin_onyx_*", //
			// grues
			"grue_* cigogne_phenix_spawn_egg", //
			// flamboyants
			"flamboyant_*", //
			// porcins
			"porcin_* sanglier_guerre_spawn_egg mastodonte_spawn_egg traineau_guerre_spawn_egg hure_* verrat_monstre_spawn_egg", //
			"mammouth_guerre_spawn_egg", //
			// corbeaux
			"pillard_* fumecorbeau_spawn_egg plume_augure");
	/** Arkhangrad et les Exsangues. */
	public static final Onglet VAMPIRES = new Onglet("lemope_vampires", "medaillon_du_maitre", //
			"arkhangrad_* seigneur_* exsangue_* medaillon_du_maitre canne_epee pieu_premier_ne");
	/** Les dragons, leurs oeufs et leurs blocs. */
	public static final Onglet DRAGONS = new Onglet("lemope_dragons", "icone_dragons", //
			"batondragon dragon_*_spawn_egg tarasque_spawn_egg cocatrix_spawn_egg phenix_spawn_egg dragonnet_spawn_egg", //
			"chuchoteur_ombres_spawn_egg serpent_* basilic_spawn_egg wylkroms_spawn_egg dromaxe_spawn_egg oeuf_dragon_*", //
			// blocs
			"ecailles_dragon* roche_de_nid* os_geant paille_de_nid basalte_braise briques_basalte*");
	/** Les creatures de plusieurs biomes et les chevaliers corrompus. */
	public static final Onglet CREATURES = new Onglet("lemope_creatures", "griffon_spawn_egg", //
			"griffon_spawn_egg minotaure_spawn_egg loup_garou_spawn_egg bucheron_spawn_egg mimique_spawn_egg golem_ancien_spawn_egg", //
			"coeur_golem coeur_golem_sable matriarche_spawn_egg oeuf_matriarche cadopet_spawn_egg elementaire* elemetaire*", //
			// chevaliers corrompus
			"chevalierboss_spawn_egg soldierknight* spawnchevalierboss boussole_arenes parjure ecu_serment ecu_serment_garde", //
			"knightsworddroned knighthammerdroned fauchard armure_maudit_* armure_porte_serment_* armure_briseur_* armure_faucheur_*");
	/** Une copie des oeufs de tous les boss, dans l'ordre du voyage : chaque oeuf reste aussi dans l'onglet de son peuple. */
	public static final Onglet BOSS = new Onglet("lemope_boss", "cranedecrystalnecromancien", //
			// la Valse Macabre
			"chevalierboss_spawn_egg geantsquelette_spawn_egg trexsquelettique_spawn_egg dragonsquelette_spawn_egg reinedessquelettes_spawn_egg", //
			"exsangue_premier_ne_spawn_egg seigneur_maitre_spawn_egg matriarche_spawn_egg papillongeantboss_spawn_egg gobelin_roi_spawn_egg champignon_chef_spawn_egg", //
			"feuille_reine_spawn_egg pillard_roi_spawn_egg noel_pere_spawn_egg noel_fouettard_spawn_egg serpent_plumes_spawn_egg", //
			// les neiges
			"grandyeti_spawn_egg fenrir_spawn_egg geant_jarl_spawn_egg volf_spawn_egg serpent_glace_spawn_egg serpent_collerette_spawn_egg", //
			// les deserts
			"taureau_celeste_spawn_egg golem_ancien_spawn_egg sphinx_scorpion_spawn_egg egypte_hierophante_spawn_egg hydre_du_marais_spawn_egg", //
			"ver_des_sables_spawn_egg serpent_sonnette_spawn_egg basilic_spawn_egg minotaure_spawn_egg", //
			// les legendes
			"kraken_spawn_egg") {
		@OnlyIn(Dist.CLIENT)
		@Override
		public void fill(NonNullList<ItemStack> liste) {
			for (String id : motifs) {
				Item i = objet(id);
				if (i != Items.AIR)
					liste.add(new ItemStack(i));
			}
		}
	};
	public static final Onglet AVENTURE = new Onglet("lemope_aventure", "guide_lemope", //
			"cle_arcanum corde_remontee poseur_torches lanterne_veille reverbere boite_relais borne_relais tenture_veuve tenture_argiope tenture_fantome ancre_zone coffre_tri etabli_artisan etabli_relie", //
			"baguette_batisseur_bois baguette_batisseur_cuivre baguette_batisseur_givrelithe baguette_batisseur_oricron baton_architecte", //
			"guide_lemope livre_bestiaire livre_cuisine livre_guilde herbier masque_clairvoyance carte_aventurier tableau_quetes hotel_de_ville", //
			"maitresse_guilde_spawn_egg veloria_spawn_egg habitant_spawn_egg piece_cuivre piece_argent piece_or piece_mithril orbe_des_liens", //
			"orbe_des_liens_pleine sac_des_liens", //
			// rangement
			"tiroir_simple tiroir_double tiroir_quadruple controleur_tiroirs amelioration_* coffre_cuivre coffre_fer coffre_or", //
			"coffre_mithril coffre_guilde kit_coffre_* pancarte*", //
			// armes sans biome et outils d'essai
			"epeeargenteternel sombredestinee adminweapon dimention_spawn_point");
	public static final Onglet AGRICULTURE = new Onglet("lemope_agriculture", "tomate", //
			// outils et terre
			"loupe_herboriste faucille arrosoir sac_graines tuteur terreau buche_culture fumier compost_verdoyant cendre_dragon", //
			// graines
			"graine_*", //
			// recoltes
			"tomate avoine orge epi_mais chou oignon gousse_ail radis navet panais topinambour betterave_sucriere racine_raifort haricots courge_lanterne piment_braise", //
			"fraise myrtille grappe_raisin cone_houblon feuille_the coton fibre_lin toile_lin", //
			"brin_lavande feuille_sauge fleur_camomille baie_belladone petale_givre pollen_arcanique petale_ecarlate", //
			// arbres
			"pousse_* feuilles_* cerises orange citron peche poire", //
			// champignons
			"cepe girolle morille pied_mouton trompette_mort faux_cepe champignon_profondeurs", //
			// abeilles et papillons
			"ruche_herboriste insectarium filet_insectes insecte_reine insecte_male cadre_* rayon_* cire_abeille gelee_royale ecaille_papillon cocon_soie poussiere_luciole pollen_ruche");
	public static final Onglet CUISINE = new Onglet("lemope_cuisine", "pain_ail", //
			// machines
			"atelier_cuisine fumoir sechoir baratte chaudron_fromage moule_fromage etagere_affinage garde_manger alambic_herboriste chaudron_herboriste cuve_brassage tonneau_garde alambic_cuivre", //
			// ingredients
			"lait_brebis presure creme beurre caille caille_brebis moisissure_blanche orge_grillee mout_racine viande_dragon", //
			"raisins_secs tomate_sechee viande_sechee poisson_seche *_seche", //
			// pains, plats, soupes
			"pain pain_* bouillie_avoine galette_orge pizza sandwitch croque_monsieur", //
			"poulet coq_au_vin cassoulet chili_braise omelette_champignons poelee_cepes fricassee_girolles morilles_creme puree_topinambour ration_voyage plat_noir", //
			"soupe_* salade_* sauce_raifort", //
			// fume et fromages
			"jambon_fume boeuf_fume poulet_fume saucisse_fumee saumon_fume poisson_fume champignons_fumes viande_dragon_fumee", //
			"fromage_* camembert_jeune camenbert bleu_jeune bleu_cavernes tomme meule_jeune meule_naine", //
			// desserts
			"croissant item_croissant pain_au_choco item_pain_au_choco brioche crepe donuts macaron religieuse eclaire_au_choco coupe_de_glace tarte_* confiture_fraise compote_poire peches_miel pop_corn miel_*", //
			// boissons
			"tassecafe tasse_the tisane_* jus_* limonade", //
			"bierre biere_* cidre cidre_maudit vin hydromel hydromel_* eau_de_vie alcool_racine liqueur_morille whisky_profondeurs feu_dragon", //
			// remedes
			"elixir_* gouttes_belladone philtre_vie");
	public static final Onglet MINERAIS = new Onglet("lemope_minerais", "lingot_mithril", //
			"cuivreblock minerai_* *_brut saphir sombrelite soufre pyrocharbon ambrefeu aetherium", //
			"coopperingot lingot_bronze pepite_bronze lingot_* bloc_etain bloc_argent bloc_platine bloc_mithril bloc_orichalque bloc_oricron bloc_* blockdecuivre", //
			"epee_bronze pioche_bronze hache_bronze pelle_bronze houe_bronze casque_bronze plastron_bronze jambieres_bronze bottes_bronze", //
			"cuivre_taille* gouttiere_cuivre lanterne_cuivre veilleuse_cuivre cloche_cuivre paratonnerre", //
			// oricron : le materiau legendaire de la fin du jeu, il n'appartient a aucun biome
			"lame_oricron lame_oricron_ancien lanceoricron lanceoricron_ancien armure_oricron_helmet armure_oricron_chestplate", //
			"armure_oricron_leggings armure_oricron_boots armure_oricron_2_*");
	public static final Onglet MAGIE = new Onglet("lemope_magie", "grimoire_arcanes", //
			"grimoire_arcanes grimoire_feu grimoire_eau grimoire_terre grimoire_air grimoire_glace grimoire_foudre grimoire_plante grimoire_lumiere grimoire_obscur", //
			"parchemin_ancien_* parchemin_* page_legendaire cristal_* essence_*", //
			"pierre_* pierredepassage house_stone protect_stone god_stone curse_stone_of_god midas_stone necro_stone voidestone voidestonet_2", //
			"aetheria_spawn_egg ligavox noyau_aptitude armure_dame_cuivre");

	/** Les onglets qui rangent les objets (BOSS ne fait que des copies). */
	private static final Onglet[] RANGEMENT = {TORTUES, VALSE, DESERT, GRAND_NORD, RATS, MARAIS, JARDIN, ELFES, NAINS, ORIENT,
			PEUPLES, VAMPIRES, DRAGONS, CREATURES, AVENTURE, AGRICULTURE, CUISINE, MINERAIS, MAGIE};

	public Onglets(Lemopemodv2ModElements instance) {
		super(instance, 1);
	}

	/** Met chaque objet du mod dans l'onglet ou il est ecrit ci-dessus. */
	@Override
	public void init(FMLCommonSetupEvent event) {
		for (Item i : ForgeRegistries.ITEMS) {
			if (!"lemopemodv2".equals(i.getRegistryName().getNamespace()) || i.getGroup() == null)
				continue;
			Onglet o = pour(i.getRegistryName().getPath());
			if (o != null && o != i.getGroup())
				ObfuscationReflectionHelper.setPrivateValue(Item.class, i, o, "field_77701_a"); // Item.group
		}
	}

	private static Onglet pour(String id) {
		Onglet meilleur = null;
		int precision = 0;
		for (Onglet o : RANGEMENT) {
			int p = o.precision(id);
			if (p > precision) {
				meilleur = o;
				precision = p;
			}
		}
		return meilleur;
	}
}
