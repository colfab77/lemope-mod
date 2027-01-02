package net.mcreator.lemopemod.village.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.client.Minecraft;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Zone;
import net.mcreator.lemopemod.village.Habitants;
import net.mcreator.lemopemod.village.Habitant;
import net.mcreator.lemopemod.village.Chantier;
import net.mcreator.lemopemod.village.Bois;
import net.mcreator.lemopemod.village.Batiment;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.guilde.Territoires;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.TreeMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/** Essai visuel (sorts=royaume) : le menu du royaume page par page, le carnet, la bande dans la rue, les enseignes et les fleches de la vue du dessus. */
@OnlyIn(Dist.CLIENT)
public final class EssaiRoyaume {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1;

	private EssaiRoyaume() {
	}

	private static void a(int t, Runnable r) {
		PLAN.merge(t, r, (x, y) -> () -> {
			x.run();
			y.run();
		});
	}

	private static void cmds(int t, String... l) {
		a(t, () -> {
			for (String c : l)
				EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), c);
		});
	}

	private static void photo(int t, String nom) {
		a(t, () -> EssaiVisuel.capture(Minecraft.getInstance(), nom + "_a"));
	}

	private static void vue(int t, Consumer<VueScreen> f) {
		a(t, () -> {
			if (Minecraft.getInstance().currentScreen instanceof VueScreen)
				f.accept((VueScreen) Minecraft.getInstance().currentScreen);
			else
				EssaiVisuel.log("ERREUR : pas de vue du dessus");
		});
	}

	private static void cite(int t, BiConsumer<ServerWorld, Territoires.Cite> f) {
		a(t, () -> {
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> Territoires.cites(s).forEach(c -> f.accept(s.func_241755_D_(), c)));
		});
	}

	private static void poser(int t, Batiment b, int x, int z, int tour) {
		vue(t, v -> {
			v.choisir(b);
			v.viser(new BlockPos(x, HOTEL.getY() - 1, z), tour);
		});
		vue(t + 3, v -> {
			if (!v.poser())
				EssaiVisuel.log("ERREUR : " + b.id + " refuse");
		});
	}

	private static Chantier trouver(Territoires.Cite c, Batiment b) {
		for (Chantier ch : c.chantiers)
			if (ch.bat == b)
				return ch;
		return null;
	}

	/** Un vrai clic droit du joueur sur ce que rend la fonction. */
	private static void clic(int t, java.util.function.BiFunction<ServerWorld, Territoires.Cite, BlockPos> f) {
		cite(t, (w, c) -> {
			BlockPos p = f.apply(w, c);
			Minecraft mc = Minecraft.getInstance();
			mc.execute(() -> {
				if (p == null)
					EssaiVisuel.log("ERREUR : rien a cliquer");
				else
					mc.playerController.func_217292_a(mc.player, mc.world, net.minecraft.util.Hand.MAIN_HAND,
							new net.minecraft.util.math.BlockRayTraceResult(net.minecraft.util.math.vector.Vector3d.copyCentered(p), net.minecraft.util.Direction.UP, p, false));
			});
		});
	}

	private static void fermer(int t) {
		a(t, () -> Minecraft.getInstance().displayGuiScreen(null));
	}

	private static List<TileEntity> meubles(ServerWorld w, Chantier ch) {
		List<TileEntity> l = new ArrayList<>();
		for (TileEntity te : new ArrayList<>(w.loadedTileEntityList))
			if (!te.isRemoved() && ch.couvre(te.getPos().getX(), te.getPos().getZ()))
				l.add(te);
		return l;
	}

	private static void etat(int t, String quand) {
		cite(t, (w, c) -> {
			EssaiVisuel.log("== " + quand + ", heure " + w.getDayTime() % 24000 + ", " + c.habitants.size() + " habitants, " + Habitants.lits(w, c).size() + " lits");
			for (Habitant h : c.habitants)
				EssaiVisuel.log("  " + h.nom + " poste " + h.poste + " " + h.activite.titre + " : " + h.fait + ", sac " + h.sac + ", en " + h.pos);
			for (Zone z : c.registre.zones) {
				Map<String, Integer> n = new TreeMap<>();
				for (int x = z.x0; x <= z.x1; x++)
					for (int k = z.z0; k <= z.z1; k++)
						for (int y = z.y; y <= z.y + 1; y++)
							n.merge(w.getBlockState(new BlockPos(x, y, k)).getBlock().getRegistryName().getPath(), 1, Integer::sum);
				EssaiVisuel.log("  " + z.sorte + " " + n);
			}
			EssaiVisuel.log("  produit " + c.registre.jour + " ; soucis " + c.registre.soucis.keySet());
		});
	}

	private static void menu(int t, Consumer<RoyaumeScreen> f) {
		a(t, () -> {
			if (Minecraft.getInstance().currentScreen instanceof RoyaumeScreen)
				f.accept((RoyaumeScreen) Minecraft.getInstance().currentScreen);
			else
				EssaiVisuel.log("ERREUR : pas de menu du royaume, mais " + Minecraft.getInstance().currentScreen);
		});
	}

	/** Clique sur une place du menu ; si elle manque, dit lesquelles il y avait. */
	private static void appuyer(int t, String nom) {
		menu(t, m -> EssaiVisuel.log(m.appuyer(nom) ? "clic " + nom : "ERREUR : pas de " + nom + " dans " + m.noms()));
	}

	private static void page(int t, RoyaumeScreen.Page p) {
		menu(t, m -> m.voir(p));
	}

	private static void echelle(int t, int n) {
		a(t, () -> {
			Minecraft.getInstance().gameSettings.guiScale = n;
			Minecraft.getInstance().updateWindowSize();
		});
	}

	private static void preparer() {
		cmds(5, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule doWeatherCycle false", "time set 3000", "weather clear",
				"gamemode creative @a", "tp @a 4 60 14 180 10");
		for (int x = -64; x < 64; x += 32)
			for (int z = -64; z < 64; z += 32)
				cmds(20 + (x + 64) / 16, "fill " + x + " 56 " + z + " " + (x + 31) + " 58 " + (z + 31) + " minecraft:dirt", "fill " + x + " 59 " + z + " " + (x + 31) + " 59 " + (z + 31) + " minecraft:grass_block",
						"fill " + x + " 60 " + z + " " + (x + 31) + " 74 " + (z + 31) + " minecraft:air");
		cmds(55, "setblock 0 60 0 lemopemodv2:hotel_de_ville");
		cmds(60, "tp @a 4 60 14 180 10", "execute as @a run guilde cite 0 60 0");
		photo(85, "r00_cite_vide");
		a(90, () -> VillageReseau.ouvrir(HOTEL));
		cite(100, (w, c) -> c.niveau = 3);
		poser(120, Batiment.HOTEL_DE_VILLE, 0, 0, 2);
		vue(125, v -> v.bois(Bois.CHENE, Bois.EPICEA));
		poser(130, Batiment.MAISON_A, -20, 4, 1);
		poser(136, Batiment.MAISON_B, -20, 18, 1);
		poser(142, Batiment.FERMIER, -20, -14, 1);
		poser(148, Batiment.ENTREPOT, 24, -6, 3);
		poser(154, Batiment.BUCHERON, 23, 14, 3);
		poser(160, Batiment.MINEUR, -20, -32, 1);
		poser(166, Batiment.GARDE, 8, 24, 0);
		poser(172, Batiment.COMPTOIR, 24, -26, 3);
		poser(178, Batiment.ATELIER, -4, 38, 0);
		cmds(200, "execute as @a run guilde batir");
		for (int i = 0; i < 9; i++)
			cite(230 + i * 21, (w, c) -> c.prochain = 0);
		vue(235, v -> v.regarder(0, 0, 70, 180, 60));
		photo(440, "r01_vue_fleches");
		vue(445, v -> {
			v.choisir(Batiment.BIBLIOTHEQUE);
			v.viser(new BlockPos(-38, 59, 0), 1);
		});
		photo(460, "r02_vue_poser");
		cite(465, (w, c) -> {
			ItemStack[] l = {new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.BREAD, 22), new ItemStack(Items.WHEAT_SEEDS, 40), new ItemStack(Items.DIRT, 64), new ItemStack(Items.OAK_LOG, 64),
					new ItemStack(Items.IRON_INGOT, 20), new ItemStack(Items.IRON_HOE), new ItemStack(Items.APPLE, 12), new ItemStack(Items.GLASS, 30), new ItemStack(Items.GOLDEN_CARROT, 5), new ItemStack(Items.TORCH, 48), new ItemStack(Items.WHITE_WOOL, 9)};
			for (TileEntity te : meubles(w, trouver(c, Batiment.ENTREPOT)))
				if (te instanceof net.minecraft.tileentity.ChestTileEntity) {
					for (int i = 0; i < l.length; i++)
						((net.minecraft.tileentity.ChestTileEntity) te).setInventorySlotContents(i, l[i]);
					return;
				}
			EssaiVisuel.log("ERREUR : pas de coffre");
		});
		// deux jours passent : la production entre dans la semaine
		fermer(470);
		for (int i = 0; i < 2; i++) {
			cmds(500 + i * 120, "time set 23900", "gamerule doDaylightCycle true");
			cmds(590 + i * 120, "time set 3000", "gamerule doDaylightCycle false");
		}
		etat(760, "avant le menu");
		cmds(765, "tp @a 4 60 26 180 5");
		photo(850, "r03_bande");
		a(855, () -> RoyaumeScreen.demander());
		photo(880, "r10_apercu");
		page(885, RoyaumeScreen.Page.HABITANTS);
		cite(886, (w, c) -> {
			for (Habitant h : c.habitants)
				if (h.poste != 0) {
					Minecraft.getInstance().execute(() -> menu(900, m -> m.appuyer(h.nom)));
					return;
				}
		});
		photo(910, "r11_habitants");
		appuyer(915, "Changer de métier");
		photo(925, "r12_choix_metier");
		menu(930, m -> m.choisirLigne(-1));
		photo(960, "r13_libere");
		page(965, RoyaumeScreen.Page.BATIMENTS);
		menu(970, m -> m.voirFiche(Batiment.BUCHERON));
		appuyer(973, "x");
		photo(980, "r14_batiments");
		appuyer(985, "+");
		photo(995, "r15_embaucher");
		menu(1000, m -> m.choisirLigne(0));
		photo(1030, "r16_embauche");
		appuyer(1035, "À améliorer");
		photo(1045, "r17_a_ameliorer");
		menu(1050, m -> m.appuyer("Améliorer"));
		photo(1080, "r18_travaux");
		page(1085, RoyaumeScreen.Page.RESERVES);
		appuyer(1090, "Oak Log");
		photo(1100, "r19_reserves");
		menu(1105, m -> m.chercher("òak"));
		photo(1115, "r20_recherche");
		menu(1118, m -> m.chercher(""));
		page(1180, RoyaumeScreen.Page.CARNET);
		photo(1190, "r21_carnet");
		page(1195, RoyaumeScreen.Page.DEFENSE);
		photo(1205, "r22_defense");
		page(1210, RoyaumeScreen.Page.LOIS);
		photo(1220, "r23_lois");
		// la meme chose sur un grand ecran
		echelle(1225, 1);
		int t = 1230;
		for (RoyaumeScreen.Page p : RoyaumeScreen.Page.values()) {
			page(t, p);
			photo(t + 10, "r3" + p.ordinal() + "_grand");
			t += 15;
		}
		echelle(1345, 2);
		// la fenetre d'un batiment, et retour au menu
		page(1350, RoyaumeScreen.Page.BATIMENTS);
		menu(1355, m -> m.voirFiche(Batiment.COMPTOIR));
		appuyer(1360, "Choisir ce qu'on vend");
		a(1385, () -> EssaiVisuel.log("fenetre : " + Minecraft.getInstance().currentScreen));
		fermer(1390);
		menu(1420, m -> EssaiVisuel.log("retour au menu"));
		appuyer(1425, "Bâtir");
		vue(1450, v -> EssaiVisuel.log("vue du dessus ouverte"));
		fermer(1455);
		// les enseignes dans la rue
		t = 1460;
		for (Batiment b : new Batiment[]{Batiment.FERMIER, Batiment.MAISON_A, Batiment.ENTREPOT, Batiment.GARDE, Batiment.ATELIER}) {
			cite(t, (w, c) -> {
				for (TileEntity te : new ArrayList<>(w.loadedTileEntityList))
					if (te instanceof net.mcreator.lemopemod.village.Pancarte.TE && ((net.mcreator.lemopemod.village.Pancarte.TE) te).bat == b) {
						net.minecraft.util.Direction f = te.getBlockState().get(net.mcreator.lemopemod.village.Pancarte.FACING);
						BlockPos p = te.getPos();
						EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f facing %.1f %.1f %.1f", p.getX() + 0.5 + f.getXOffset() * 4 + f.getZOffset(), p.getY(),
								p.getZ() + 0.5 + f.getZOffset() * 4 + f.getXOffset(), p.getX() + 0.5, p.getY() - 0.2, p.getZ() + 0.5));
						return;
					}
				EssaiVisuel.log("ERREUR : pas de pancarte " + b.id);
			});
			photo(t + 30, "r4_enseigne_" + b.id);
			t += 35;
		}
		etat(t, "fin");
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			preparer();
		mc.gameSettings.hideGUI = false;
		Runnable r = PLAN.get(tic);
		if (r != null)
			r.run();
		if (tic == 1660) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
