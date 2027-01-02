package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ScreenShotHelper;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.magie.Sort;

import java.util.List;
import java.util.ArrayList;

/**
 * Essai visuel automatique (seulement si le jeu est lancé avec -Dlemope.essai=1, sur GitHub) :
 * ouvre le monde « essai », lance chaque sort devant quelques créatures et prend des captures d'écran.
 * Sert à vérifier les effets des sorts sans joueur. Ne fait rien en jeu normal.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiVisuel {
	private EssaiVisuel() {
	}

	private static boolean lance, pret, guilde; // guilde : un autre essai remplace celui des sorts
	private static int attente, etape, tic;
	private static final List<Sort> SORTS = new ArrayList<>();
	private static final int DUREE = 66;

	public static void init() {
		if (!"1".equals(System.getProperty("lemope.essai")))
			return;
		String liste = System.getProperty("lemope.essai.sorts", "");
		if ("menus".equals(liste) || "ecrans".equals(liste) || "livres".equals(liste) || "creatif".equals(liste) || "crafts".equals(liste)) {
			// essai des grands menus (dresseur, compagnon, guilde), ou de toutes les autres fenetres, au lieu des sorts
			MinecraftForge.EVENT_BUS.register("menus".equals(liste) ? EssaiMenus.class : EssaiEcrans.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des menus");
			return;
		}
		if ("guilde".equals(liste)) {
			// essai de la Grande Guilde (salle, tableau, carte, cite) au lieu des sorts
			MinecraftForge.EVENT_BUS.register(EssaiGuilde.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel de la guilde");
			return;
		}
		if ("aubains".equals(liste)) {
			// les visages et les gestes des habitants
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiAubains.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des Aubains");
			return;
		}
		if ("habitants".equals(liste) || "niveaux".equals(liste)) {
			net.mcreator.lemopemod.village.client.EssaiHabitants.niveaux = "niveaux".equals(liste);
			// une journee des habitants de la cite au lieu des sorts
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiHabitants.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des habitants");
			return;
		}
		if ("atelier".equals(liste)) {
			// l'Atelier-terrier : casse, poudre, bombes et mousquet
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiAtelier.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel de l'Atelier-terrier");
			return;
		}
		if ("peuples".equals(liste)) {
			// une cite sans lit libre : les peuples reserves a un batiment viennent quand meme
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiPeuples.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai des peuples de la cite");
			return;
		}
		if ("plantage".equals(liste)) {
			// des habitants de tous les peuples qui changent de geste et de corps sans arret
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiPlantage.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai du plantage des habitants");
			return;
		}
		if ("filature".equals(liste)) {
			// la Filature des Arachnes : tissage, tentures et bannieres, filets pendant un exercice et un raid
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiFilature.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel de la Filature");
			return;
		}
		if ("fumoir".equals(liste)) {
			// le Fumoir et halle de guerre : viande fumee, tournee du sanglier, cor pendant un exercice et un raid
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiFumoir.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel du Fumoir");
			return;
		}
		if ("laboratoire".equals(liste)) {
			// le Laboratoire du lotus : potions, engrais, graines rares
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiLaboratoire.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel du Laboratoire");
			return;
		}
		if ("bibliotheque".equals(liste)) {
			// la Bibliotheque : recherches et copies
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiBibliotheque.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel de la Bibliotheque");
			return;
		}
		if ("relais".equals(liste)) {
			// le Relais de poste : livraisons dans la cite et bornes de voyage
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiRelais.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel du Relais de poste");
			return;
		}
		if ("caravane".equals(liste)) {
			// le Comptoir caravanier : ventes au loin et retour
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiCaravane.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel de la caravane");
			return;
		}
		if ("corrections".equals(liste)) {
			// le cortege, les lits, les pancartes, les reglages sur place, Veloria
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiCorrections.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des corrections de la cite");
			return;
		}
		if ("royaume".equals(liste)) {
			// le menu du royaume, le carnet, les enseignes
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiRoyaume.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel du menu du royaume");
			return;
		}
		if ("retours_cite".equals(liste)) {
			// une cite dans le desert : ameliorations, entrepot, champ, peche
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiRetoursCite.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des retours de la cite");
			return;
		}
		if ("gardes".equals(liste)) {
			// les gardes : armures, fenetre, infirmerie, deux attaques
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiGardes.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des gardes");
			return;
		}
		if ("raids".equals(liste)) {
			// les murs et les raids des gobelins
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiRaids.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des raids");
			return;
		}
		if ("aventures".equals(liste)) {
			// la taverne et la maison de guilde
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiAventures.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des aventures");
			return;
		}
		if ("tour".equals(liste)) {
			// la Tour-lanterne et ses reverberes
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiTour.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel de la Tour-lanterne");
			return;
		}
		if ("metiers".equals(liste) || "economie".equals(liste)) {
			net.mcreator.lemopemod.village.client.EssaiMetiers.economie = "economie".equals(liste);
			// les habitants au travail
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiMetiers.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des metiers");
			return;
		}
		if ("village".equals(liste)) {
			// essai de la vue du dessus et des chantiers du village au lieu des sorts
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.village.client.EssaiVillage.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel du village");
			return;
		}
		if ("dragons".equals(liste)) {
			// essai des dragons a pattes et des grands serpents (poses, pouvoirs, monture) au lieu des sorts
			MinecraftForge.EVENT_BUS.register(EssaiDragons.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des dragons");
			return;
		}
		if ("serpents".equals(liste)) {
			// les grands serpents montes : selle, place du cavalier, pouvoirs et capacites
			MinecraftForge.EVENT_BUS.register(EssaiSerpents.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des serpents montes");
			return;
		}
		if ("attaques".equals(liste)) {
			// un mob de chaque famille frappe : l'animation d'attaque se voit-elle ?
			MinecraftForge.EVENT_BUS.register(EssaiAttaques.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des attaques");
			return;
		}
		if ("lezards".equals(liste) || "grenouilles".equals(liste)) {
			if ("grenouilles".equals(liste))
				net.mcreator.lemopemod.grenouille.EssaiGrenouilles.preparer();
			// les peuples du marais : lezards, montures et hydre, ou grenouilles et libellule
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.lezard.EssaiLezards.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des " + liste);
			return;
		}
		if ("egypte".equals(liste)) {
			// le peuple d'Egypte et le sphinx-scorpion
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.egypte.EssaiEgypte.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel d'egypte");
			return;
		}
		if ("pandas".equals(liste)) {
			// le peuple des pandas et le tigre blanc
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.panda.EssaiPandas.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des pandas");
			return;
		}
		if ("geants".equals(liste)) {
			// les geants vikings et les trolls
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.geants.EssaiGeants.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des geants");
			return;
		}
		if ("cultures".equals(liste)) {
			// l'agriculture : semis, croisements, animaux, cocotiers, mandragore
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.agriculture.client.EssaiCultures.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai des cultures");
			return;
		}
		if ("plantes".equals(liste)) {
			// les cactus vivants et les plantes carnivores
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.plante.EssaiPlantes.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des plantes");
			return;
		}
		if ("gobelins".equals(liste)) {
			// le clan de la Main Rouge, son roi, ses camps et la Foret des Spores
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.gobelin.EssaiGobelins.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des gobelins");
			return;
		}
		if ("corbeaux".equals(liste)) {
			// les corbeaux pillards et leur Fumecorbeau
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.corbeau.EssaiCorbeaux.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des corbeaux pillards");
			return;
		}
		if ("feuilles".equals(liste)) {
			// le peuple des feuilles, le clan des champignons, leurs montures, le Jardin des Geants, une cite et un bastion
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.feuille.EssaiFeuilles.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des feuilles");
			return;
		}
		if ("noel".equals(liste)) {
			// essai du clan de Noel (personnages, combat, cadeaux, traineau) au lieu des sorts
			MinecraftForge.EVENT_BUS.register(EssaiNoel.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel de noel");
			return;
		}
		if ("betes".equals(liste)) {
			// essai des grandes betes epiques au lieu des sorts
			MinecraftForge.EVENT_BUS.register(EssaiBetes.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des betes");
			return;
		}
		if ("fabuleux".equals(liste)) {
			// griffon, loup-garou, minotaure et mimique au lieu des sorts
			MinecraftForge.EVENT_BUS.register(EssaiFabuleux.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des creatures de legende");
			return;
		}
		if ("exsangues".equals(liste) || "seigneurs".equals(liste)) {
			// les vampires Exsangues ou leurs seigneurs : repos, gestes et combats
			EssaiExsangues.seigneurs = "seigneurs".equals(liste);
			MinecraftForge.EVENT_BUS.register(EssaiExsangues.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des exsangues");
			return;
		}
		if ("bestiaire".equals(liste)) {
			// essai des creatures du bestiaire (repos, combat, montures) au lieu des sorts
			MinecraftForge.EVENT_BUS.register(EssaiBestiaire.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel du bestiaire");
			return;
		}
		if ("lag".equals(liste)) {
			// temps de calcul et creatures par biome
			MinecraftForge.EVENT_BUS.register(EssaiLag.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des lags");
			return;
		}
		if ("ocean".equals(liste)) {
			// le lagon, les sirenes et le kraken
			MinecraftForge.EVENT_BUS.register(EssaiOcean.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel de l'ocean");
			return;
		}
		if ("blocs".equals(liste)) {
			// les blocs des biomes en exposition, puis les deserts et les neiges
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.deco.client.EssaiBlocs.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des blocs");
			return;
		}
		if ("confort".equals(liste)) {
			// pierre tombale, tri des coffres et portes doubles
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.confort.client.EssaiConfort.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel du confort");
			return;
		}
		if ("decouverte".equals(liste)) {
			// la premiere entree dans la dimension et les noms de biomes
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.decouverte.client.EssaiDecouverte.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel de la decouverte des lieux");
			return;
		}
		if ("pratique".equals(liste) || "tenue".equals(liste)) {
			// la cle du portail, l'alambic, la corde, les torches, les lits et le casque de laine
			net.mcreator.lemopemod.pratique.client.EssaiPratique.tenue = "tenue".equals(liste);
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.pratique.client.EssaiPratique.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des objets pratiques");
			return;
		}
		if ("batisseur".equals(liste)) {
			// les baguettes de batisseur et le baton d'architecte
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.batisseur.client.EssaiBatisseur.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des outils de construction");
			return;
		}
		if ("missions".equals(liste) || "missions2".equals(liste)) {
			// les missions d'Aetheria sur huit terrains
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.compagnon.client.EssaiMissions.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai des missions");
			return;
		}
		if ("utilitaires".equals(liste)) {
			// lanterne de veille, ancre de zone, coffre de tri et etablis
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.utilitaires.client.EssaiUtilitaires.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des utilitaires");
			return;
		}
		if ("apparitions".equals(liste)) {
			// a quelle distance du joueur les monstres apparaissent
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.world.client.EssaiApparitions.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("mesure des apparitions");
			return;
		}
		if ("retours".equals(liste)) {
			// mousquet, oricron, montures et pingouin
			MinecraftForge.EVENT_BUS.register(EssaiRetours.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des armes et montures");
			return;
		}
		if ("sanctuaire".equals(liste)) {
			// les Griffes d'Igrogne et l'Aiguillon de Beezdardar
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.tortue.client.EssaiSanctuaire.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des armes du sanctuaire");
			return;
		}
		if ("saufconduit".equals(liste)) {
			// la mission de la reine des tortues : sceau, monture pretee, Empereur, char et retour
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.tortue.client.EssaiSaufConduit.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel du sauf-conduit");
			return;
		}
		if ("voyageur".equals(liste)) {
			// la tenue du voyageur au lotus : modele, cape, bottes, jambieres, chapeau
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.tortue.client.EssaiVoyageur.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel du voyageur au lotus");
			return;
		}
		if ("armures".equals(liste)) {
			// l'armure de bronze, et les coeurs et la garde de chaque tenue
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.equilibre.client.EssaiArmures.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des armures");
			return;
		}
		if ("samourai".equals(liste)) {
			// la tenue du samourai des tortues : modele, abri du lotus et jardins
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.tortue.client.EssaiSamourai.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel du samourai des tortues");
			return;
		}
		if ("necro".equals(liste)) {
			// la forge de nécromancie : ses formes, ses effets et son écran
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.sort.forge.client.EssaiNecro.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel de la necromancie");
			return;
		}
		if ("givrelithe".equals(liste)) {
			// l'epee, les outils et le minerai de givrelithe
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.chevalier.client.EssaiGivrelithe.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel de la givrelithe");
			return;
		}
		if ("chevaliers".equals(liste)) {
			// les chevaliers corrompus : mobs, armures et armes
			MinecraftForge.EVENT_BUS.register(net.mcreator.lemopemod.chevalier.client.EssaiChevaliers.class);
			MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
			guilde = true;
			log("essai visuel des chevaliers");
			return;
		}
		for (Sort s : Sort.TOUS)
			if (liste.isEmpty() || (("," + liste + ",").contains("," + s.name().toLowerCase() + ",")))
				SORTS.add(s);
		MinecraftForge.EVENT_BUS.register(EssaiVisuel.class);
		log("essai visuel actif : " + SORTS.size() + " sorts");
	}

	public static void log(String m) {
		org.apache.logging.log4j.LogManager.getLogger("lemope-essai").info("ESSAI " + m);
	}

	/** Les écrans d'avertissement (réglages expérimentaux) : on continue sans sauvegarde. */
	@SubscribeEvent
	public static void onEcran(GuiScreenEvent.InitGuiEvent.Post e) {
		if (pret || guilde && Minecraft.getInstance().world != null)
			return;
		StringBuilder sb = new StringBuilder();
		Button choisi = null;
		for (Widget w : e.getWidgetList()) {
			if (!(w instanceof Button))
				continue;
			String t = w.getMessage().getString();
			sb.append(" [").append(t).append("]");
			String l = t.toLowerCase();
			if (choisi == null && (l.contains("know") || l.contains("proceed") || l.equals("load") || l.contains("only load") || l.contains("just load")))
				choisi = (Button) w;
		}
		log("ecran " + e.getGui().getClass().getSimpleName() + sb);
		if (lance && choisi != null) {
			log("clic sur " + choisi.getMessage().getString());
			final Button b = choisi;
			Minecraft.getInstance().enqueue(b::onPress);
		}
	}

	public static void cmd(IntegratedServer s, String c) {
		s.execute(() -> s.getCommandManager().handleCommand(s.getCommandSource(), c));
	}

	public static void capture(Minecraft mc, String nom) {
		ScreenShotHelper.saveScreenshot(mc.gameDir, nom + ".png", mc.getMainWindow().getFramebufferWidth(), mc.getMainWindow().getFramebufferHeight(),
				mc.getFramebuffer(), m -> {
				});
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		if (!lance) {
			if (mc.currentScreen instanceof MainMenuScreen && ++attente > 40) {
				lance = true;
				log("ouverture du monde essai");
				mc.loadWorld("essai");
			}
			return;
		}
		if (guilde)
			return;
		IntegratedServer s = mc.getIntegratedServer();
		if (mc.player == null || mc.world == null || s == null)
			return;
		if (!pret) {
			pret = true;
			attente = 0;
			log("monde ouvert");
			return;
		}
		attente++;
		if (attente == 20) {
			for (String c : new String[]{"gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule doMobSpawning false",
					"gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "time set 6000", "weather clear", "gamemode creative @a",
					"fill -24 99 -24 24 99 24 minecraft:grass_block", "fill -24 100 -24 24 107 24 minecraft:air", "fill -24 108 -24 24 116 24 minecraft:air", "fill 8 99 -6 12 99 -2 minecraft:water",
					"fill -12 99 -6 -8 99 -2 minecraft:sand", "setblock 3 100 4 minecraft:oak_sapling", "setblock -3 100 4 minecraft:wheat",
					"setblock 4 100 3 minecraft:lever[face=floor]", "execute as @a run magie tout", "tp @a 0 100 0 0 15"})
				cmd(s, c);
			return;
		}
		if (attente < 140)
			return;
		if (etape >= SORTS.size()) {
			// pour finir : le grimoire ouvert, sans puis avec un sort choisi
			if (tic == 0) {
				mc.gameSettings.hideGUI = false;
				mc.getToastGui().clear();
				mc.displayGuiScreen(new GrimoireScreen(3));
			}
			if (tic == 15)
				capture(mc, "98_grimoire_a");
			if (tic == 20)
				mc.displayGuiScreen(new GrimoireScreen(3, Sort.METEORE.ordinal()));
			if (tic == 35)
				capture(mc, "98_grimoire_b");
			if (tic == 40)
				mc.displayGuiScreen(new GrimoireScreen(6, Sort.EVEIL_FORET.ordinal()));
			if (tic == 55)
				capture(mc, "98_grimoire_c");
			if (tic++ == 80) {
				log("FIN");
				mc.shutdown();
			}
			return;
		}
		Sort sort = SORTS.get(etape);
		String nom = sort.name().toLowerCase();
		if (tic == 0) {
			mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
			mc.gameSettings.hideGUI = true; // pas de main ni de barre : on voit tout le sort
			String casque = "ArmorItems:[{},{},{},{id:\"minecraft:iron_helmet\",Count:1b}]";
			for (String c : new String[]{"kill @e[type=lemopemodv2:sort_elementaire]", "kill @e[type=!minecraft:player]", "magie recharge", "effect clear @a",
					"time set 6000", "weather clear", "fill -24 99 -24 24 99 24 minecraft:grass_block", "fill -24 100 -24 24 107 24 minecraft:air", "fill -24 108 -24 24 116 24 minecraft:air",
					"fill 8 99 -6 12 99 -2 minecraft:water", "fill -12 99 -6 -8 99 -2 minecraft:sand", "tp @a 0 100 0 0 5",
					"summon minecraft:zombie 0 100 7 {NoAI:1b,PersistenceRequired:1b," + casque + "}",
					"summon minecraft:cow 2.5 100 6 {NoAI:1b,PersistenceRequired:1b}",
					"summon minecraft:skeleton -2.5 100 6 {NoAI:1b,PersistenceRequired:1b," + casque + "}",
					"setblock 2 100 3 minecraft:oak_sapling", "setblock -2 100 3 minecraft:wheat[age=1]", "setblock 1 100 2 minecraft:lever[face=floor]"})
				cmd(s, c.startsWith("magie") ? "execute as @a run " + c : c);
			mc.player.rotationYaw = 0;
			mc.player.rotationPitch = 5;
		}
		if (tic == 8) {
			cmd(s, "execute as @a at @a run magie lancer " + nom);
			log("lance " + nom);
		}
		if (tic == 8 + 34)
			mc.gameSettings.setPointOfView(PointOfView.THIRD_PERSON_BACK);
		if (tic == 8 + 12 || tic == 8 + 30 || tic == 8 + 44) {
			String f = String.format("%02d_%s_%s", etape, nom, tic == 20 ? "a" : tic == 38 ? "b" : "c");
			capture(mc, f);
		}
		if (++tic >= DUREE) {
			tic = 0;
			etape++;
		}
	}
}
