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
 * Il y a 20 onglets, soit deux pages pleines apres celle de Minecraft : les objets, puis les peuples et les creatures. Un 21e onglet
 * ouvrirait une page presque vide. Verifier avec : python3 outils/verifier_onglets.py
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Onglets extends Lemopemodv2ModElements.ModElement {
	// ----- page 1 : les objets
	public static final Onglet AVENTURE = new Onglet("lemope_aventure", "guide_lemope", //
			"guide_lemope livre_cuisine herbier boussole_arenes masque_clairvoyance", //
			"carte_aventurier tableau_quetes hotel_de_ville maitresse_guilde_spawn_egg veloria_spawn_egg", //
			"piece_cuivre piece_argent piece_or piece_mithril piecetortue piecedelareinetortue pieceempereurdessquelettes pieceempereurdessquelettes_2", //
			"orbe_des_liens orbe_des_liens_pleine sac_des_liens cage_de_capture cage_de_capture_pleine sacoche_contrebandier", //
			"char_a_voile grelot_traineau cadeau_noel grand_cadeau_noel tabletteanciennedestortues tambourtortue disque_*", //
			// outils d'essai
			"adminweapon pic_de_glace_lancer_distance_1 dimention_spawn_point spawnchevalierboss");
	public static final Onglet CONSTRUCTION = new Onglet("lemope_construction", "blackstonebricks", //
			// bois
			"cerisier_log cerisier_wood cerisier_planks cerisier_stairs cerisier_slab cerisier_fence cerisier_fence_gate porte_cerisier cerisier_* particuledecerisier", //
			"cocotier_log cocotier_wood cocotier_planks cocotier_stairs cocotier_slab cocotier_fence cocotier_fence_gate cocotier_*", //
			"blackdeathlog blackdeathwood_wood blackdeathwood_planks blackdeathwood_stairs blackdeathwood_slab blackdeathwood_fence blackdeathwood_fence_gate blackdeathwood_*", //
			"buche_argentfeuille bois_argentfeuille planches_argentfeuille* feuilles_argentfeuille", //
			"buche_pin_de_fer bois_pin_de_fer planches_pin_de_fer* buche_sapin_neige bois_sapin_neige", //
			"bambou_geant planches_bambou* papier_shoji* planches_recup*", //
			// pierre de Sombreos
			"blackstone blackcobblestone blackcobbleddeepslate black_stones_slab black_stones_stairs", //
			"blackstonebricks blackcrackedstonebricks blackstonebrickshaut black_stones_bricks_slab black_stones_bricks_stairs", //
			"blackchiseledquartzblock blackquartzpillar blackstonehead blackboneblock blackironbars", //
			// pierres des peuples
			"brique_forteresse_naine* pierre_runique_gravee dalle_de_forge* grille_rivets*", //
			"gres_dunes_taille* gresblanc sableblanc sabledecorail toile_tente_fennec* tapis_fennec*", //
			"tuile_toit* gravier_ratisse* terre_craquelee_rouge* tole_rouillee* caisse_poudre", //
			"ecailles_dragon* roche_de_nid* os_geant paille_de_nid", //
			"cobblestonecircle cobblestoneflowers cobblestonetree blocdefibredenoixdecoco blockortie laineverdoyante", //
			// metal
			"cuivre_taille* blockdecuivre bloc_bronze gouttiere_cuivre");
	public static final Onglet DECORATION = new Onglet("lemope_decoration", "lantern", //
			"tiroir_simple tiroir_double tiroir_quadruple controleur_tiroirs amelioration_*", //
			"coffre_cuivre coffre_fer coffre_or coffre_mithril coffre_guilde kit_coffre_*", //
			"petitetablejaponnaise* zabuton*", //
			"lantern lanternbois lanterne_cuivre cloche_cuivre paratonnerre", //
			"vasepetitsanstortue vasetortuepetit poterietributtortuereine statuewarriortortue_* supportatabletteancienne tabletteanciennetortueavecsupport rochemedical*", //
			"pancarte*", //
			"pierretombale_* cranedesquelletteempiller cranedecrystalnecromancien squeletteblockentier tetededragonsquelettique", //
			"nid_vautour_vide nid_vautour_plein");
	public static final Onglet AGRICULTURE = new Onglet("lemope_agriculture", "tomate", //
			// outils et terre
			"loupe_herboriste faucille arrosoir sac_graines tuteur terreau buche_culture bonemealcustomplante fumier compost_verdoyant guano_rat cendre_dragon", //
			// graines
			"graine_* saladeseed rizseed ortieseed plantainseed menthegraine chevrefeilleseed mandragoreseed grainepicenlie fleuredeluneseed grainefleureetoile grainedefleurededragon", //
			// recoltes
			"tomate avoine orge epi_mais riz salade chou oignon gousse_ail radis navet panais topinambour betterave_sucriere racine_raifort haricots courge_lanterne piment_braise", //
			"fraise myrtille grappe_raisin gogifruit gingembre cone_houblon feuille_the coton fibre_lin", //
			"brin_lavande feuille_sauge fleur_camomille baie_belladone petale_givre pollen_arcanique petale_ecarlate", //
			"feuilleortie feuilleplantain menthefeuille feuille_chevrefeille fleure_chevrefeille mandragoreitem fleuredelunefruit fruitfleureetoile tigedorfruit racinedetigedor gemdelafleurededragon latexpicenlie", //
			// arbres
			"pousse_* poussecerisier poussepalmier feuilles_* cerisier_leaves cocotier_leaves cerises orange citron peche poire noixdecocobloc noixdecocoouverte", //
			// champignons
			"cepe girolle morille pied_mouton trompette_mort faux_cepe champignon_profondeurs", //
			// abeilles et papillons
			"ruche_herboriste filet_insectes insecte_reine insecte_male cadre_* rayon_* cire_abeille gelee_royale ecaille_papillon cocon_soie poussiere_luciole", //
			// fleurs
			"iris* hibiscus* plumbago* avalvivant* fleurerose_* fleuredelotus fleuredegivre fleurdeloublie dentecielrouge fleursdelamort nenuphare picenliphase_0 piceliphase_*");
	public static final Onglet CUISINE = new Onglet("lemope_cuisine", "pain_ail", //
			// machines
			"atelier_cuisine fumoir sechoir baratte chaudron_fromage moule_fromage etagere_affinage garde_manger alambic alambic_herboriste chaudron_herboriste cuve_brassage tonneau_garde alambic_cuivre", //
			// ingredients
			"lait_brebis presure creme beurre caille caille_brebis moisissure_blanche orge_grillee mout_racine viande_dragon", //
			"raisins_secs tomate_sechee viande_sechee poisson_seche *_seche", //
			// pains, plats, soupes
			"pain pain_* bouillie_avoine galette_orge pizza sandwitch croque_monsieur", //
			"poulet coq_au_vin cassoulet brochettedesaumon sushi_* rizbolle riz_saute chili_braise omelette_champignons poelee_cepes fricassee_girolles morilles_creme puree_topinambour ration_voyage plat_noir pomme_macabre", //
			"soupe_* soupeortie soupedepicenlie salade_* saladesalade saladedeplantain saladepicenlie sauce_raifort", //
			// fume et fromages
			"jambon_fume boeuf_fume poulet_fume saucisse_fumee saumon_fume poisson_fume champignons_fumes viande_dragon_fumee", //
			"fromage_* camembert_jeune camenbert bleu_jeune bleu_cavernes tomme meule_jeune meule_naine", //
			// desserts
			"croissant item_croissant pain_au_choco item_pain_au_choco brioche crepe donuts macaron religieuse eclaire_au_choco coupe_de_glace tarte_* confiture_fraise compote_poire peches_miel pop_corn miel_*", //
			// boissons
			"tassecafe caffetdepicenlie tasse_the tisane_* jus_* limonade noixdecocoboisson", //
			"bierre biere_* cidre cidre_maudit vin sake hydromel hydromel_* eau_de_vie alcool_racine liqueur_morille whisky_profondeurs feu_dragon", //
			// remedes
			"medicamentalamenthe essencedeplantain potiondefleurdelune potiondefleursdeloublie elixir_* gouttes_belladone philtre_vie elexirederesurection");
	public static final Onglet MATERIAUX = new Onglet("lemope_materiaux", "lingot_mithril", //
			"cuivreblock minerai_* givrelithe sangtereore", //
			"*_brut saphir sombrelite soufre pyrocharbon ambrefeu aetherium eclat_runique givrelitheitem sangtereitem", //
			"coopperingot lingot_bronze lingot_*", //
			"bloc_etain bloc_argent bloc_platine bloc_mithril bloc_orichalque bloc_oricron bloc_*", //
			"fibreortie fibredecoco toile_lin", //
			"seve_chene seve_bouleau seve_chene_noir seve_carmin seve_biscornue resine_sapin latex_acajou gomme_acacia", //
			"roue");
	public static final Onglet EQUIPEMENT = new Onglet("lemope_equipement", "givrelithethinks_sword", //
			// outils et armes
			"epee_bronze pioche_bronze hache_bronze pelle_bronze houe_bronze", //
			"givrelithethinks_sword givrelithethinks_pickaxe givrelithethinks_axe givrelithethinks_shovel givrelithethinks_hoe", //
			"lame_oricron lame_oricron_ancien lanceoricron lanceoricron_ancien epeeargenteternel sombredestinee", //
			"knightsworddroned knighthammerdroned fauchard parjure ecu_serment ecu_serment_garde", //
			"epeesqueletique epeequeletique_2 epeesquelettique_4 epeesqueletiquelegendaire hachesquelettique lancesquelettique lamedoublefauxnecromancie bombes_1 bonearrow", //
			"daguetortue lance_de_piquant canne_epee pieu_premier_ne arc_sylve", //
			"batonpapillon batonpapillonnier batonnecromancien_1", //
			// armures
			"casque_bronze plastron_bronze jambieres_bronze bottes_bronze", //
			"givrelithearmure_armor_* armure_oricron_helmet armure_oricron_chestplate armure_oricron_leggings armure_oricron_boots armure_oricron_2_*", //
			"armure_maudit_* armure_porte_serment_* armure_briseur_* armure_faucheur_*", //
			"armuresquelettiquedebase_* armuresquelette_* armureguerriernecomancien_* robenecromancien_* armureroidessquelette_* tetedragonsquellettecasque_helmet", //
			"armurepapillon_* sacochepapillon", //
			"chapeau*_helmet casque_laine_verdoyante_helmet");
	public static final Onglet MAGIE = new Onglet("lemope_magie", "grimoire_arcanes", //
			"grimoire_arcanes grimoire_feu grimoire_eau grimoire_terre grimoire_air grimoire_glace grimoire_foudre grimoire_plante grimoire_lumiere grimoire_obscur", //
			"parchemin_ancien_* parchemin_* page_legendaire", //
			"cristal_*", //
			"essence_*", //
			// arcs et autels des elfes
			"autel_sylve autel_offrandes collecteur_seve glyphe_vierge glyphe_*", //
			// runes des nains
			"enclume_runique rune_* pierre_rune_*");
	public static final Onglet NECROMANCIE = new Onglet("lemope_necromancie", "livreminionsquelette_t_1", //
			"autelnecromancien livrenecromancievierge grimoire_forge glyphe_necro_*", //
			"livreminionsquelette_t_1 livreminionsquelette_t_2 livreminionsquelette_t_3 livrenecromancienfermiersquelettique livrenecromancienepeesquelettique livrenecromancienloupssquelettique", //
			"livrenecromanciemonturesquelettique livrenecromanciecharsquelettique livrenecromancieinvocationchestsqueletique livrenecromanciedragonsquelettique", //
			"livresort*", //
			"bouteildemananecromancien amulettemananecromancien ossanctifier cendreossanctifeir cabinecharsquelettique", //
			"oeufdragonroyal friandise_*");
	public static final Onglet COMPAGNONS = new Onglet("lemope_compagnons", "pierre_de_teleportation", //
			"pierre_* pierredepassage house_stone protect_stone god_stone curse_stone_of_god midas_stone necro_stone voidestone voidestonet_2", //
			"aetheria_spawn_egg ligavox noyau_aptitude armure_dame_cuivre");

	// ----- page 2 : les peuples et les creatures
	public static final Onglet FORET = new Onglet("lemope_foret", "icone_elfes", //
			"elfe_* biche_sylve_spawn_egg", //
			"feuille_reine_spawn_egg feuille_*_spawn_egg feuillage_* seve_de_vie petale_royal plume_colibri", //
			"champignon_chef_spawn_egg champignon_*_spawn_egg chapeau_moisi", //
			"gobelin_* oreille_gobelin");
	public static final Onglet EAUX = new Onglet("lemope_eaux", "icone_hommes_grenouilles", //
			"tortuereine_spawn_egg tortue* tribulon_spawn_egg", //
			"grenouille_* libellule_des_brumes_spawn_egg", //
			"lezard_* crapaud_tonnerre_spawn_egg hydre_du_marais_spawn_egg", //
			"sirene_* hippocampe_spawn_egg kraken_spawn_egg");
	public static final Onglet DESERT = new Onglet("lemope_desert", "icone_fennecs", //
			"fennec_* gerboise_course_spawn_egg scarabee_bat_spawn_egg scorpion_fennec_spawn_egg oeuf_scorpion_* ver_des_sables_spawn_egg", //
			"egypte_* sphinx_scorpion_spawn_egg", //
			"piquant_* colosse_saguaro_spawn_egg fleur_de_saguaro", //
			"rat_* raton_de_monte vautour_guerre_spawn_egg oeuf_vautour_guerre grand_vautour_spawn_egg oeuf_grand_vautour", //
			"hippodesable_spawn_egg");
	public static final Onglet GRAND_NORD = new Onglet("lemope_grand_nord", "icone_kobolds", //
			"kobold_* smilodon_* yack_spawn_egg", //
			"grandyeti_spawn_egg miniyeti_spawn_egg yeti_corne_spawn_egg coeur_yeti", //
			"geant_* troll_*", //
			"noel_*", //
			"fenrir_spawn_egg volf_spawn_egg louplicorn_spawn_egg abominotouffe* pinguin_spawn_egg bebepinguin_spawn_egg oeufpinguin escargotpolaire_spawn_egg polarpuffle_spawn_egg villageoisflake_spawn_egg roiflake_spawn_egg glacies_spawn_egg", //
			// blocs de neige et de glace
			"snowstairs snowslab brique_de_neige* neigepoudreuse neigegele icebrick icestairs iceslab packedicestairs packediceslab glace_ancienne* picdeglace fourrure_yeti* laineabominotouffe");
	public static final Onglet ROYAUMES = new Onglet("lemope_royaumes", "icone_felines", //
			"nain_*", //
			"felin_albatre_* felin_onyx_*", //
			"grue_* cigogne_phenix_spawn_egg", //
			"flamboyant_*", //
			"panda_* tigre_blanc_spawn_egg tigre_feu_spawn_egg", //
			"porcin_* sanglier_guerre_spawn_egg mastodonte_spawn_egg traineau_guerre_spawn_egg hure_* verrat_monstre_spawn_egg mammouth_guerre_spawn_egg", //
			"pillard_* fumecorbeau_spawn_egg plume_augure");
	public static final Onglet VAMPIRES = new Onglet("lemope_vampires", "medaillon_du_maitre", //
			"vampire_*", //
			"arkhangrad_*", //
			"seigneur_* exsangue_* medaillon_du_maitre");
	public static final Onglet SQUELETTES = new Onglet("lemope_squelettes", "tetededragonsquelettique", //
			"empereurdessquelettespassif_spawn_egg reinedessquelettes_spawn_egg geantsquelette_spawn_egg trexsquelettique_spawn_egg dragonsquelette_spawn_egg", //
			"minisquelette* squelette* magesqueletique_spawn_egg vagabonsquelette_spawn_egg loupssquelettique_spawn_egg raptorsquelettique_spawn_egg", //
			"monturesquelletique_spawn_egg charsquelettique_spawn_egg chevaliersquelettique_spawn_egg coffreentitesquelettique_spawn_egg dragonsquelettiqueinvocation_spawn_egg", //
			"wylkroms_squelettique_spawn_egg chevalier_wylkroms_spawn_egg char_wylkroms_spawn_egg dromaxe_squelettique_spawn_egg chevalier_dromaxe_spawn_egg", //
			"chevalierboss_spawn_egg soldierknight*");
	public static final Onglet DRAGONS = new Onglet("lemope_dragons", "icone_dragons", //
			"batondragon dragon_*_spawn_egg tarasque_spawn_egg cocatrix_spawn_egg phenix_spawn_egg dragonnet_spawn_egg chuchoteur_ombres_spawn_egg", //
			"serpent_* basilic_spawn_egg", //
			"wylkroms_spawn_egg dromaxe_spawn_egg monturesquelettiquenonsquelettique_spawn_egg", //
			"oeuf_dragon_*");
	public static final Onglet CREATURES = new Onglet("lemope_creatures", "griffon_spawn_egg", //
			"griffon_spawn_egg minotaure_spawn_egg loup_garou_spawn_egg bucheron_spawn_egg mimique_spawn_egg", //
			"taureau_celeste_spawn_egg golem_ancien_spawn_egg coeur_golem coeur_golem_sable matriarche_spawn_egg oeuf_matriarche decharne_spawn_egg", //
			"dionee_spawn_egg nepenthes_spawn_egg rossolis_spawn_egg rafflesia_spawn_egg", //
			"papillongeant* papilloni_spawn_egg itemoeufpapillon", //
			"mouton_verdoyant_spawn_egg toucan_spawn_egg vautour_spawn_egg apz_spawn_egg apz_royal_spawn_egg oeufapz champi_spawn_egg chompchomp_spawn_egg igrogne_spawn_egg verdore_spawn_egg beezdardar_spawn_egg arachnobulbe_spawn_egg cadopet_spawn_egg", //
			"elementaire* elemetaire*");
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

	/** Les onglets qui rangent les objets (BOSS ne fait que des copies). */
	private static final Onglet[] RANGEMENT = {AVENTURE, CONSTRUCTION, DECORATION, AGRICULTURE, CUISINE, MATERIAUX, EQUIPEMENT, MAGIE, NECROMANCIE,
			COMPAGNONS, FORET, EAUX, DESERT, GRAND_NORD, ROYAUMES, VAMPIRES, SQUELETTES, DRAGONS, CREATURES};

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
