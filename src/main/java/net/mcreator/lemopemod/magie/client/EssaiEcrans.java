package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.NonNullList;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.client.gui.screen.inventory.CreativeScreen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.quete.client.JournalScreen;
import net.mcreator.lemopemod.invocation.client.ChampScreen;
import net.mcreator.lemopemod.itemgroup.Onglet;
import net.mcreator.lemopemod.invocation.TotemEntity;
import net.mcreator.lemopemod.invocation.ChampReseau;
import net.mcreator.lemopemod.magie.Sort;
import net.mcreator.lemopemod.magie.Element;
import net.mcreator.lemopemod.quete.QuetesServeur;
import net.mcreator.lemopemod.procedures.PreocedureouvertureGUItributtortueProcedure;
import net.mcreator.lemopemod.procedures.ProcedureaffichagerecompencetributdestortueProcedure;
import net.mcreator.lemopemod.procedures.EmpereurdessquelettespassifQuandLeJoueurFaitUnClicDroitSurLentiteProcedure;
import net.mcreator.lemopemod.musique.client.InstrumentScreen;
import net.mcreator.lemopemod.invocation.client.OrdresScreen;
import net.mcreator.lemopemod.invocation.client.GroupeScreen;
import net.mcreator.lemopemod.gui.TortueCommerce;
import net.mcreator.lemopemod.gui.PierreDuTempsGui;
import net.mcreator.lemopemod.fennec.MarchandCommerce;
import net.mcreator.lemopemod.fennec.FennecsClasses;
import net.mcreator.lemopemod.crafts.client.CraftsScreen;
import net.mcreator.lemopemod.crafts.Lieu;
import net.mcreator.lemopemod.agriculture.client.HerbierScreen;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.Collections;
import java.util.ArrayList;

/**
 * Essai visuel de toutes les autres fenetres (-Dlemope.essai.sorts=ecrans, sur GitHub) : boutiques, machines, coffres, dialogues,
 * journal, invocations. Une fenetre toutes les 30 images de jeu, une capture chacune.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiEcrans {
	private EssaiEcrans() {
	}

	private interface Action {
		void faire(ServerPlayerEntity p, ServerWorld w);
	}

	private static final class Etape {
		final String nom;
		final Action serveur;
		final Runnable client;

		Etape(String nom, Action serveur, Runnable client) {
			this.nom = nom;
			this.serveur = serveur;
			this.client = client;
		}
	}

	private static final int PAS = 30;
	private static final List<Etape> ETAPES = new ArrayList<>();
	private static int tic = -1;

	private static void serveur(String nom, Action a) {
		ETAPES.add(new Etape(nom, a, null));
	}

	private static void client(String nom, Runnable r) {
		ETAPES.add(new Etape(nom, null, r));
	}

	private static int blocs;

	/** Pose un bloc autour du joueur (chacun sa place, des le debut : le client doit le connaitre avant d'ouvrir), puis clique dessus. */
	private static void bloc(String id) {
		BlockPos pos = new BlockPos(blocs % 9 - 4, 100, -2 - blocs / 9);
		blocs++;
		EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "setblock " + pos.getX() + " 100 " + pos.getZ() + " lemopemodv2:" + id);
		serveur(id, (p, w) -> w.getBlockState(pos).onBlockActivated(w, p, Hand.MAIN_HAND,
				new BlockRayTraceResult(Vector3d.copyCentered(pos), Direction.UP, pos, false)));
	}

	/** Met un objet en main, puis fait clic droit a l'etape suivante (le client doit deja le voir en main). */
	private static void objet(String id) {
		serveur(null, (p, w) -> p.setHeldItem(Hand.MAIN_HAND, new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", id)))));
		serveur(id, (p, w) -> p.getHeldItemMainhand().useItemRightClick(w, p, Hand.MAIN_HAND));
	}

	private static Entity creature(ServerPlayerEntity p, ServerWorld w, String id, double x, double z) {
		EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation("lemopemodv2", id));
		Entity e = type.create(w);
		e.setLocationAndAngles(x, 100, z, 180, 0);
		if (e instanceof MobEntity)
			((MobEntity) e).setNoAI(true);
		if (e instanceof TameableEntity)
			((TameableEntity) e).setTamedBy(p);
		w.addEntity(e);
		return e;
	}

	private static Map<String, Object> deps(ServerPlayerEntity p, ServerWorld w, Entity e) {
		Map<String, Object> d = new HashMap<>();
		d.put("entity", e);
		d.put("sourceentity", p);
		d.put("x", p.getPosX());
		d.put("y", p.getPosY());
		d.put("z", p.getPosZ());
		d.put("world", w);
		return d;
	}

	/** -Dlemope.essai.sorts=livres : le grimoire, le guide et le livre de cuisine. */
	private static void livres() {
		Minecraft mc = Minecraft.getInstance();
		for (String c : new String[]{"magie element feu", "magie element glace", "magie element lumiere"})
			EssaiVisuel.cmd(mc.getIntegratedServer(), "execute as @a run " + c);
		client("grimoire_accueil", () -> mc.displayGuiScreen(new GrimoireScreen(-2)));
		client("grimoire_feu", () -> mc.displayGuiScreen(new GrimoireScreen(Element.FEU.ordinal())));
		client("grimoire_meteore", () -> mc.displayGuiScreen(new GrimoireScreen(Element.FEU.ordinal(), Sort.METEORE.ordinal())));
		client("grimoire_glace", () -> mc.displayGuiScreen(new GrimoireScreen(Element.GLACE.ordinal(), Sort.de(Element.GLACE, 1).ordinal())));
		client("grimoire_ferme", () -> mc.displayGuiScreen(new GrimoireScreen(Element.PLANTE.ordinal(), Sort.EVEIL_FORET.ordinal())));
		client("roue", () -> {
			mc.displayGuiScreen(new RoueMagieScreen());
			org.lwjgl.glfw.GLFW.glfwSetCursorPos(mc.getMainWindow().getHandle(), 860, 260);
		});
		client("roue_necro", () -> {
			int[] r = net.mcreator.lemopemod.sort.client.RoueSortsClient.roue;
			r[0] = 4;
			r[1] = 13;
			r[2] = 10;
			mc.displayGuiScreen(new net.mcreator.lemopemod.sort.client.RoueSortsScreen());
			org.lwjgl.glfw.GLFW.glfwSetCursorPos(mc.getMainWindow().getHandle(), 860, 350);
		});
		for (String v : new String[]{"accueil_livre", "peuples", "debut", "livres", "livres:2", "accueil:2", "tortues", "necromancie:6", "peuples:2", "?tort"})
			livre("livre", "Guide de Lemope", v);
		for (String v : new String[]{"accueil_livre", "guilde_livre/quetes"})
			livre("livre_guilde", "Livre de la guilde", v);
		// le bestiaire : vide, apres une rencontre et une victoire, puis rempli
		EssaiVisuel.cmd(mc.getIntegratedServer(), "execute as @a run bestiaire vider");
		for (String v : new String[]{"accueil_livre", "bestiaire/rats", "bestiaire/rats:2"})
			livre("bestiaire", "Bestiaire", v);
		// les regarder suffit : l'annonce, puis la fiche
		ETAPES.add(new Etape("decouverte", (p, w) -> {
			for (String id : new String[]{"rat_soldat", "arkhangrad_sanguina", "golem_ancien"})
				creature(p, w, id, id.charAt(0) == 'r' ? 1 : id.charAt(0) == 'g' ? 4 : -1, id.charAt(0) == 'g' ? 9 : 5);
		}, () -> mc.displayGuiScreen(new net.minecraft.client.gui.screen.ChatScreen(""))));
		// points faibles et butin : caches, puis devoiles par la victoire
		for (String v : new String[]{"bestiaire/rats", "bestiaire/fabuleux:4", "bestiaire/fabuleux:6"})
			livre("bestiaire", "Bestiaire", v);
		ETAPES.add(new Etape("victoire", (p, w) -> w.getEntitiesWithinAABB(net.minecraft.entity.LivingEntity.class, p.getBoundingBox().grow(16), e -> e != p)
				.forEach(e -> e.attackEntityFrom(net.minecraft.util.DamageSource.causePlayerDamage(p).setDamageBypassesArmor(), 5000F)),
				() -> mc.displayGuiScreen(new net.minecraft.client.gui.screen.ChatScreen(""))));
		for (String v : new String[]{"bestiaire/rats", "bestiaire/fabuleux:4", "bestiaire/fabuleux:6", "bestiaire/vampires", "peuples"})
			livre("bestiaire", "Bestiaire", v);
		serveur(null, (p, w) -> EssaiVisuel.cmd(mc.getIntegratedServer(), "execute as @a run bestiaire tout"));
		for (String v : new String[]{"accueil_livre", "bestiaire/porcins", "bestiaire/dragons:4", "bestiaire/boss_morts:2", "bestiaire/boss_morts:10", "bestiaire/exsangues", "bestiaire/chevaliers:2", "bestiaire/sanctuaire:10", "?dragon"})
			livre("bestiaire", "Bestiaire", v);
		for (String v : new String[]{"accueil_livre", "cuisine_livre/machines", "cuisine_livre/plats", "cuisine_livre/plats:4", "?pain"})
			livre("livre_cuisine", "Livre de cuisine", v);
	}

	private static void livre(String livre, String titre, String vue) {
		String[] v = vue.split(":");
		client(livre + "_" + vue.replaceAll("[^a-z0-9]", "_"), () -> {
			net.mcreator.lemopemod.guide.GuideScreen.ouvrir(livre, titre);
			((net.mcreator.lemopemod.guide.GuideScreen) Minecraft.getInstance().currentScreen).allerA(v[0], v.length > 1 ? Integer.parseInt(v[1]) : 0);
		});
	}

	/** -Dlemope.essai.sorts=creatif : les onglets du mod dans le menu creatif, et la liste des objets que personne n'a ranges. */
	private static void creatif() {
		Minecraft mc = Minecraft.getInstance();
		EssaiVisuel.cmd(mc.getIntegratedServer(), "gamemode creative @a");
		for (ItemGroup g : ItemGroup.GROUPS) {
			if (!(g instanceof Onglet))
				continue;
			NonNullList<ItemStack> objets = NonNullList.create();
			g.fill(objets);
			EssaiVisuel.log("onglet " + g.getIndex() + " " + g.getPath() + " : " + objets.size() + " objets, non ranges : " + ((Onglet) g).nonRanges(objets));
			client("creatif_" + g.getPath(), () -> {
				// l'onglet et la page que le menu ouvre en premier
				ObfuscationReflectionHelper.setPrivateValue(CreativeScreen.class, null, g.getIndex(), "field_147058_w");
				ObfuscationReflectionHelper.setPrivateValue(CreativeScreen.class, null, g.getTabPage(), "tabPage");
				mc.displayGuiScreen(new CreativeScreen(mc.player));
			});
		}
	}

	/** -Dlemope.essai.sorts=crafts : le guide des crafts, et les objets qu'on ne sait pas obtenir. */
	private static void crafts() {
		Minecraft mc = Minecraft.getInstance();
		serveur(null, (p, w) -> {
			for (String id : new String[]{"minecraft:oak_planks", "minecraft:stick", "minecraft:iron_ingot", "minecraft:string", "lemopemodv2:coopperingot"})
				p.inventory.addItemStackToInventory(new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(id)), 32));
		});
		client("inventaire", () -> mc.displayGuiScreen(new net.minecraft.client.gui.screen.inventory.InventoryScreen(mc.player)));
		client("accueil", () -> {
			CraftsScreen.ouvrir(null);
			List<String> perdus = CraftsScreen.sansSource();
			EssaiVisuel.log("objets sans source : " + perdus.size() + " " + perdus);
		});
		for (int i = 0; i < 2; i++) {
			final int n = i;
			client("tuto_" + i, () -> {
				CraftsScreen.preparer("", n);
				CraftsScreen.ouvrir(null);
			});
		}
		client("recherche", () -> {
			CraftsScreen.preparer("epee", -1);
			CraftsScreen.ouvrir(null);
			CraftsScreen.preparer("", -1);
		});
		for (String id : new String[]{"paratonnerre", "fromage_frais", "essence_vie", "lingot_bronze", "tasse_the", "graine_sauge", "coeur_golem", "sake", "vin"})
			client("obtenir_" + id, () -> CraftsScreen.ouvrir(null, Lieu.item(id), false));
		for (String id : new String[]{"coopperingot", "feuille_sauge", "minecraft:milk_bucket"})
			client("utiliser_" + id.replace("minecraft:", ""), () -> CraftsScreen.ouvrir(null, Lieu.item(id), true));
		for (Lieu l : new Lieu[]{Lieu.CUVE, Lieu.ALAMBIC, Lieu.CROISEMENT, Lieu.EMPEREUR})
			client("lieu_" + l.id(), () -> CraftsScreen.ouvrir(null, l));
		client("depuis_inventaire",
				() -> CraftsScreen.ouvrir(new net.minecraft.client.gui.screen.inventory.InventoryScreen(mc.player), Lieu.item("minecraft:crafting_table"), false));
		bloc("alambic_cuivre");
		bloc("atelier_cuisine");
	}

	private static void preparer() {
		if ("crafts".equals(System.getProperty("lemope.essai.sorts"))) {
			crafts();
			return;
		}
		if ("creatif".equals(System.getProperty("lemope.essai.sorts"))) {
			creatif();
			return;
		}
		if ("livres".equals(System.getProperty("lemope.essai.sorts"))) {
			livres();
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		serveur(null, (p, w) -> {
			for (String id : new String[]{"minisquelettephase_1", "minisquelettephase_2", "minisquelettephase_3", "loupssquelettique"})
				creature(p, w, id, id.charAt(id.length() - 1) % 4 - 2, 6);
		});
		client("invocation", () -> {
			for (Entity e : mc.world.getAllEntities())
				if (e.getType().getRegistryName().getPath().equals("minisquelettephase_2"))
					OrdresScreen.ouvrir(e);
		});
		client("invocations_groupe", () -> mc.displayGuiScreen(new GroupeScreen()));
		serveur("dialogue", (p, w) -> QuetesServeur.parler(p, creature(p, w, "empereurdessquelettespassif", 0, 4)));
		serveur("empereur", (p, w) -> EmpereurdessquelettespassifQuandLeJoueurFaitUnClicDroitSurLentiteProcedure
				.executeProcedure(deps(p, w, p)));
		serveur("tortue_marchand", (p, w) -> TortueCommerce.ouvrir(p, (MobEntity) creature(p, w, "fennec_marchand", 3, 4), TortueCommerce.MARCHAND));
		serveur("tortue_reine", (p, w) -> TortueCommerce.ouvrir(p, (MobEntity) creature(p, w, "fennec_marchand", 3, 4), TortueCommerce.REINE));
		serveur("tortue_jardiniere", (p, w) -> TortueCommerce.ouvrir(p, (MobEntity) creature(p, w, "tortue_jardiniere", 3, 4), TortueCommerce.JARDINIERE));
		serveur("tortue_chamane", (p, w) -> TortueCommerce.ouvrir(p, (MobEntity) creature(p, w, "tortue_chamane", 3, 4), TortueCommerce.CHAMANE));
		serveur("tortue_bergere", (p, w) -> TortueCommerce.ouvrir(p, (MobEntity) creature(p, w, "tortue_bergere", 3, 4), TortueCommerce.BERGERE));
		serveur("dialogue_chamane", (p, w) -> QuetesServeur.parler(p, creature(p, w, "tortue_chamane", 0, 4)));
		serveur("fennec_marchand", (p, w) -> MarchandCommerce.ouvrir(p, (FennecsClasses.Marchand) creature(p, w, "fennec_marchand", 1, 4)));
		serveur("troc_piquants", (p, w) -> {
			net.mcreator.lemopemod.plante.ClanPiquants.amitie(p, 12);
			p.inventory.addItemStackToInventory(new ItemStack(net.minecraft.item.Items.HONEY_BOTTLE, 2));
			net.mcreator.lemopemod.plante.ClanPiquants.ouvrir(p, (net.mcreator.lemopemod.plante.CactusEntity) creature(p, w, "piquant_chamane", 1, 4));
		});
		serveur("dialogue_piquants", (p, w) -> QuetesServeur.parler(p, creature(p, w, "piquant_guerrier", 0, 4)));
		serveur("tablette", (p, w) -> PreocedureouvertureGUItributtortueProcedure.executeProcedure(deps(p, w, p)));
		serveur("recompenses", (p, w) -> ProcedureaffichagerecompencetributdestortueProcedure.executeProcedure(deps(p, w, p)));
		bloc("alambic");
		bloc("alambic_cuivre");
		bloc("alambic_herboriste");
		bloc("ruche_herboriste");
		bloc("insectarium");
		bloc("fumoir");
		bloc("atelier_cuisine");
		bloc("enclume_runique");
		bloc("autel_sylve");
		bloc("autelnecromancien");
		bloc("coffre_fer");
		bloc("coffre_or");
		bloc("coffre_mithril");
		bloc("coffre_guilde");
		serveur("ossuaire", (p, w) -> ((MobEntity) creature(p, w, "coffreentitesquelettique", -3, 4)).processInitialInteract(p, Hand.MAIN_HAND));
		client("champ", () -> {
			ChampReseau.Champ c = new ChampReseau.Champ();
			c.ouvrir = true;
			for (int i = 0; i < c.etats.length; i++) {
				c.etats[i] = i % 9 < 2 ? ChampReseau.HERBE : i % 3 == 0 ? ChampReseau.MURE : i % 3 == 1 ? ChampReseau.POUSSE : ChampReseau.TERRE;
				c.ages[i] = (byte) (i % 3 == 0 ? 100 : 50);
				c.plans[i] = i % 9 == 8 ? TotemEntity.LAISSER_VIDE : "minecraft:wheat_seeds";
				c.objets[i] = i % 9 < 2 || i % 3 == 2 ? "" : "minecraft:wheat_seeds";
			}
			c.stock.put("minecraft:wheat_seeds", 42);
			ChampScreen.recevoir(c);
		});
		objet("voidestone");
		objet("voidestonet_2");
		objet("sac_des_liens");
		serveur("pierre_du_temps", (p, w) -> PierreDuTempsGui.ouvrir(p));
		client("herbier", () -> HerbierScreen.ouvrir(Collections.emptyList(), Collections.emptyList()));
		client("journal", () -> mc.displayGuiScreen(new JournalScreen()));
		client("tambour", () -> InstrumentScreen.ouvrir(0, new BlockPos(5, 100, 0)));
		EssaiVisuel.cmd(mc.getIntegratedServer(), "setblock 5 100 0 lemopemodv2:tambourtortue");
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent ev) {
		if (ev.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		IntegratedServer s = mc.getIntegratedServer();
		if (mc.player == null || mc.world == null || s == null)
			return;
		tic++;
		if (tic == 20) {
			for (String c : new String[]{"gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false",
					"time set 6000", "gamemode survival @a", "effect give @a minecraft:resistance 9999 10 true", "fill -24 99 -24 24 99 24 minecraft:grass_block",
					"tp @a 0 100 0 0 15", "execute as @a run quetes commencer tortues_1_etranger", "execute as @a run quetes commencer guilde_orties"})
				EssaiVisuel.cmd(s, c);
			preparer();
		}
		int k = (tic - 60) / PAS, r = (tic - 60) % PAS;
		if (tic < 60)
			return;
		if (k >= ETAPES.size()) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
			return;
		}
		Etape e = ETAPES.get(k);
		if (r == 0) {
			if (mc.currentScreen != null)
				mc.player.closeScreen();
			mc.getToastGui().clear();
		} else if (r == 3) {
			try {
				if (e.client != null)
					e.client.run();
			} catch (Exception x) {
				EssaiVisuel.log("ecran " + e.nom + " : " + x);
			}
			if (e.serveur != null)
				s.execute(() -> {
					try {
						ServerPlayerEntity p = s.getPlayerList().getPlayers().get(0);
						e.serveur.faire(p, (ServerWorld) p.world);
					} catch (Exception x) {
						EssaiVisuel.log("ecran " + e.nom + " : " + x);
					}
				});
		} else if (r == PAS - 2 && e.nom != null) {
			if (mc.currentScreen == null)
				EssaiVisuel.log("ecran " + e.nom + " : rien ne s'est ouvert");
			else
				EssaiVisuel.capture(mc, String.format("e%02d_%s_a", k, e.nom));
		}
	}
}
