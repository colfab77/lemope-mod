package net.mcreator.lemopemod.village.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.client.Minecraft;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.village.Zone;
import net.mcreator.lemopemod.village.VillageReseau;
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

/** Essai visuel (sorts=metiers) : une cite finie d'un coup, dix habitants au travail, un champ, un enclos, une mine, une nuit de garde. */
@OnlyIn(Dist.CLIENT)
public final class EssaiMetiers {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1, fin = 6310;
	/** Essai « economie » : la meme cite, avec des routes, des jours qui passent, des besoins et une fete. */
	public static boolean economie;

	private EssaiMetiers() {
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

	/** Ou en est le travail : chacun, les coffres de chaque poste, les terrains, la mine. */
	private static void travail(int t, String quand) {
		cite(t, (w, c) -> {
			EssaiVisuel.log("== " + quand + ", heure " + w.getDayTime() % 24000 + ", conseil : " + c.registre.conseil);
			for (Habitant h : c.habitants) {
				Chantier ch = null;
				for (Chantier x : c.chantiers)
					if (x.id == h.poste)
						ch = x;
				net.minecraft.entity.Entity e = w.getEntityByUuid(h.corps);
				EssaiVisuel.log("  " + h.nom + " [" + (ch == null ? "-" : ch.bat.id) + "] " + h.activite.titre + " : " + h.fait + ", porte " + h.sac + ", en " + h.pos.getX() + " " + h.pos.getY() + " " + h.pos.getZ()
						+ (e == null ? " SANS CORPS" : ""));
			}
			for (Chantier ch : c.chantiers) {
				Map<String, Integer> n = new TreeMap<>();
				for (int cx = ch.coin.getX() >> 4; cx <= ch.coin.getX() + ch.largeur() >> 4; cx++)
					for (int cz = ch.coin.getZ() >> 4; cz <= ch.coin.getZ() + ch.profondeur() >> 4; cz++)
						for (TileEntity te : w.getChunk(cx, cz).getTileEntityMap().values())
							if (ch.couvre(te.getPos().getX(), te.getPos().getZ()))
								te.getCapability(net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY).ifPresent(k -> {
									for (int i = 0; i < k.getSlots(); i++)
										if (!k.getStackInSlot(i).isEmpty())
											n.merge(String.valueOf(k.getStackInSlot(i).getItem()), k.getStackInSlot(i).getCount(), Integer::sum);
								});
				if (!n.isEmpty() || ch.mine > 0)
					EssaiVisuel.log("  coffres " + ch.bat.id + " " + n + (ch.mine > 0 ? " mine " + ch.mine : ""));
			}
			for (Zone z : c.registre.zones) {
				Map<String, Integer> n = new TreeMap<>();
				for (int x = z.x0; x <= z.x1; x++)
					for (int k = z.z0; k <= z.z1; k++)
						for (int y = z.y; y <= z.y + 1; y++)
							n.merge(String.valueOf(w.getBlockState(new BlockPos(x, y, k)).getBlock().getRegistryName().getPath()), 1, Integer::sum);
				EssaiVisuel.log("  " + z.sorte + " " + z.choix + " " + n + ", betes "
						+ w.getEntitiesWithinAABB(net.minecraft.entity.passive.AnimalEntity.class, new AxisAlignedBB(z.x0, z.y, z.z0, z.x1 + 1, z.y + 4, z.z1 + 1)).size());
			}
			EssaiVisuel.log("  produit " + c.registre.jour + " ; soucis " + c.registre.soucis.keySet());
		});
	}

	private static void suivre(int t, Batiment b) {
		// la camera se place a cote de celui qui travaille la
		cite(t, (w, c) -> {
			for (Habitant h : c.habitants)
				for (Chantier x : c.chantiers)
					if (x.id == h.poste && x.bat == b) {
						EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "execute at " + h.corps + " run tp @a ~2.4 ~0.6 ~2.4 135 8");
						return;
					}
		});
	}

	private static void arbre(ServerWorld w, int x, int z, Block pousse) {
		BlockPos p = new BlockPos(x, 60, z);
		w.setBlockState(p, pousse.getDefaultState());
		for (int i = 0; i < 20 && w.getBlockState(p).getBlock() == pousse; i++)
			((net.minecraft.block.SaplingBlock) pousse).grow(w, w.rand, p, w.getBlockState(p));
	}

	private static void preparer() {
		cmds(5, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule doWeatherCycle false", "time set 1000",
				"weather clear", "gamemode creative @a", "tp @a 4 60 14 180 10");
		cmds(30, "fill -46 55 -46 0 58 0 minecraft:dirt", "fill 1 55 -46 46 58 0 minecraft:dirt", "fill -46 55 1 0 58 46 minecraft:dirt", "fill 1 55 1 46 58 46 minecraft:dirt",
				"fill -46 59 -46 46 59 46 minecraft:grass_block", "fill -46 60 -46 0 70 0 minecraft:air", "fill 1 60 -46 46 70 0 minecraft:air", "fill -46 60 1 0 70 46 minecraft:air",
				"fill 1 60 1 46 70 46 minecraft:air", "fill 14 56 18 34 59 34 minecraft:water", "setblock 0 60 0 lemopemodv2:hotel_de_ville");
		for (int y = 6; y < 55; y += 14)
			cmds(40 + y, "fill -46 " + y + " -46 0 " + Math.min(54, y + 13) + " 0 minecraft:stone", "fill 1 " + y + " -46 46 " + Math.min(54, y + 13) + " 0 minecraft:stone",
					"fill -46 " + y + " 1 0 " + Math.min(54, y + 13) + " 46 minecraft:stone", "fill 1 " + y + " 1 46 " + Math.min(54, y + 13) + " 46 minecraft:stone");
		cmds(98, "fill -3 40 20 -3 45 30 minecraft:iron_ore", "fill 6 42 24 9 44 28 minecraft:water", "fill -14 42 22 -10 45 28 minecraft:cave_air");
		cmds(60, "tp @a 4 60 14 180 10", "execute as @a run guilde cite 0 60 0");
		a(85, () -> VillageReseau.ouvrir(HOTEL));
		cite(100, (w, c) -> c.niveau = 2);
		poser(120, Batiment.HOTEL_DE_VILLE, 0, 0, 2);
		vue(125, v -> v.bois(Bois.CHENE, Bois.EPICEA));
		poser(130, Batiment.MAISON_A, -20, 8, 1);
		poser(136, Batiment.MAISON_B, -20, 24, 1);
		poser(190, Batiment.MAISON_A, -36, 8, 1);
		poser(196, Batiment.MAISON_B, -36, 24, 1);
		poser(202, Batiment.MAISON_A, -36, -8, 1);
		poser(142, Batiment.BUILDER, -20, -8, 1);
		poser(148, Batiment.FERMIER, -20, -26, 1);
		poser(154, Batiment.ENTREPOT, 24, -8, 3);
		poser(160, Batiment.BUCHERON, 0, -28, 2);
		poser(166, Batiment.ELEVEUR, 25, -26, 2);
		poser(172, Batiment.MINEUR, 0, 26, 0);
		poser(178, Batiment.GARDE, 28, 5, 3);
		poser(184, Batiment.PECHEUR, 23, 20, 0);
		cmds(215, "execute as @a run guilde batir");
		cite(230, (w, c) -> {
			for (Chantier ch : c.chantiers)
				if (!ch.fini)
					EssaiVisuel.log("ERREUR : pas fini " + ch.bat.id + " " + ch.etape + "/" + ch.total());
			Chantier e = trouver(c, Batiment.ENTREPOT);
			int n = 0;
			for (int cx = e.coin.getX() >> 4; cx <= e.coin.getX() + e.largeur() >> 4; cx++)
				for (int cz = e.coin.getZ() >> 4; cz <= e.coin.getZ() + e.profondeur() >> 4; cz++)
					for (TileEntity te : w.getChunk(cx, cz).getTileEntityMap().values())
						if (te instanceof ChestTileEntity && e.couvre(te.getPos().getX(), te.getPos().getZ())) {
							((ChestTileEntity) te).setInventorySlotContents(0, new ItemStack(Items.BREAD, 20));
							((ChestTileEntity) te).setInventorySlotContents(5, new ItemStack(Items.WHEAT, 40));
							n++;
						}
			EssaiVisuel.log(n + " coffres remplis");
		});
		cite(240, (w, c) -> {
			for (int i = 0; i < 5; i++)
				arbre(w, -10 + i * 6, -42, i % 2 == 0 ? Blocks.OAK_SAPLING : Blocks.BIRCH_SAPLING);
			for (int i = 0; i < 12; i++)
				c.prochain = 0;
		});
		cmds(245, "summon minecraft:sheep 30 60 -12", "summon minecraft:sheep 12 60 -20");
		for (int i = 0; i < 12; i++)
			cite(250 + i * 21, (w, c) -> c.prochain = 0);
		if (economie) {
			economie();
			return;
		}
		vue(262, v -> v.toucher(Batiment.FERMIER));
		photo(290, "m01_poste");
		vue(300, v -> {
			v.regarder(-28, -26, 40, 200, 60);
			v.tracer(Zone.Sorte.CHAMP);
			v.coin(new BlockPos(-41, 59, -31));
			v.viser(new BlockPos(-33, 59, -23), 0);
		});
		photo(325, "m02_trace_champ");
		vue(330, v -> v.coin(new BlockPos(-33, 59, -23)));
		vue(340, v -> v.tracer(Zone.Sorte.ENCLOS));
		vue(342, v -> v.coin(new BlockPos(35, 59, -30)));
		vue(344, v -> v.coin(new BlockPos(43, 59, -22)));
		vue(360, v -> v.toucherZone(Zone.Sorte.CHAMP));
		photo(385, "m03_champ");
		vue(520, v -> v.toucherGens(0));
		photo(545, "m04_metier");
		vue(565, v -> {
			v.voirRegistre(true);
			v.regarder(0, 0, 60, 200, 50);
		});
		photo(900, "m05_registre");
		a(910, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(912, "gamemode spectator @a");
		suivre(915, Batiment.FERMIER);
		photo(935, "m06_fermier");
		suivre(945, Batiment.BUCHERON);
		photo(965, "m07_bucheron");
		suivre(975, Batiment.ELEVEUR);
		photo(995, "m08_eleveur");
		suivre(1005, Batiment.PECHEUR);
		photo(1025, "m09_pecheur");
		suivre(1035, Batiment.GARDE);
		photo(1055, "m10_garde");
		// un nouveau chantier, pour le builder
		a(1505, () -> VillageReseau.ouvrir(HOTEL));
		vue(1520, v -> v.bois(Bois.CHENE, Bois.EPICEA));
		cite(1521, (w, c) -> {
			Chantier e = trouver(c, Batiment.ENTREPOT);
			ItemStack[] l = {new ItemStack(Items.OAK_LOG, 64), new ItemStack(Items.OAK_LOG, 64), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.GLASS, 10), new ItemStack(Items.WHITE_WOOL, 10)};
			for (int cx = e.coin.getX() >> 4; cx <= e.coin.getX() + e.largeur() >> 4; cx++)
				for (int cz = e.coin.getZ() >> 4; cz <= e.coin.getZ() + e.profondeur() >> 4; cz++)
					for (TileEntity te : w.getChunk(cx, cz).getTileEntityMap().values())
						if (l != null && te instanceof ChestTileEntity && e.couvre(te.getPos().getX(), te.getPos().getZ())) {
							for (int i = 0; i < l.length; i++)
								((ChestTileEntity) te).setInventorySlotContents(10 + i, l[i]);
							l = null;
						}
		});
		a(1524, () -> Territoires.cites(Minecraft.getInstance().getIntegratedServer()).forEach(c -> c.chantiers.forEach(ch -> {
			CompoundNBT n = new CompoundNBT();
			n.putInt("id", ch.id);
			if (ch.bat == Batiment.MAISON_B && ch.coin.getX() > -30)
				VillageReseau.demander(VillageReseau.AMELIORER, n);
		})));
		a(1530, () -> Minecraft.getInstance().displayGuiScreen(null));
		for (int i = 0; i < 6; i++) {
			suivre(1560 + i * 60, Batiment.BUILDER);
			photo(1580 + i * 60, "m1" + (1 + i) + "_builder");
		}
		cmds(1955, "effect give @a minecraft:night_vision 999 0 true");
		travail(2600, "2600");
		cite(2700, (w, c) -> {
			for (Zone z : c.registre.zones) // les cultures murissent d'un coup, pour voir une recolte
				for (int x = z.x0; x <= z.x1; x++)
					for (int k = z.z0; k <= z.z1; k++) {
						net.minecraft.block.BlockState s = w.getBlockState(new BlockPos(x, z.y + 1, k));
						if (s.getBlock() instanceof net.minecraft.block.CropsBlock)
							w.setBlockState(new BlockPos(x, z.y + 1, k), ((net.minecraft.block.CropsBlock) s.getBlock()).withAge(((net.minecraft.block.CropsBlock) s.getBlock()).getMaxAge()));
					}
		});
		travail(4290, "4290");
		suivre(3005, Batiment.MINEUR);
		photo(3025, "m20_mineur");
		suivre(3400, Batiment.MINEUR);
		photo(3420, "m21_mineur");
		cmds(3425, "tp @a -30 66 -16 160 35");
		photo(3450, "m22_champ");
		cmds(3455, "tp @a 32 66 -16 -145 30");
		photo(3480, "m23_enclos");
		travail(4500, "4500");
		suivre(4505, Batiment.ENTREPOT);
		photo(4525, "m24_magasinier");
		suivre(4530, Batiment.MINEUR);
		photo(4550, "m25_mineur");
		a(4555, () -> VillageReseau.ouvrir(HOTEL));
		vue(4570, v -> v.voirRegistre(true));
		photo(4595, "m26_registre");
		a(4600, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(4605, "time set 10600"); // le soir : chacun range ce qu'il porte
		travail(4880, "soir");
		cmds(4885, "time set 14500");
		cmds(4900, "summon minecraft:zombie 6 60 10 {PersistenceRequired:1b}", "summon minecraft:creeper -6 60 12 {PersistenceRequired:1b}");
		photo(4960, "m27_nuit");
		suivre(5005, Batiment.GARDE);
		photo(5015, "m28_garde");
		cite(5500, (w, c) -> EssaiVisuel.log("monstres restants : " + w.getEntitiesWithinAABB(net.minecraft.entity.monster.MonsterEntity.class, new AxisAlignedBB(-46, 58, -46, 46, 80, 46)).size()));
		travail(5505, "fin de nuit");
		cite(4300, (w, c) -> c.registre.vu -= 48000); // comme si le joueur revenait apres deux jours
		cmds(5560, "time set 23500");
		travail(6200, "lendemain");
		cmds(6205, "tp @a -30 66 -16 160 35");
		photo(6230, "m29_champ");
		cmds(6235, "tp @a 32 66 -16 -145 30");
		photo(6260, "m30_enclos");
		cmds(6265, "tp @a 14 75 -20 180 30");
		photo(6290, "m31_foret");
	}

	/** Le bilan d'un matin : rangs, besoins, moral, tresor. */
	private static void bilan(int t, String quand) {
		cite(t, (w, c) -> {
			EssaiVisuel.log("== " + quand + ", temps " + w.getDayTime() + ", tresor " + c.registre.eco.tresor + ", recette " + c.registre.eco.recette + ", lois " + c.registre.eco.decrets + ", conseil : " + c.registre.conseil);
			StringBuilder s = new StringBuilder();
			for (Habitant h : c.habitants)
				s.append(h.nom).append(" r").append(h.rang).append(" m").append(h.manques).append(" j").append(h.jours).append(" moral ").append(Math.round(h.moral)).append(" ventre ").append(Math.round(h.faim)).append(h.poste == 0 ? " SANS METIER" : "").append(" ; ");
			EssaiVisuel.log("  " + s);
		});
	}

	/** Qui marche sur une route, et a quelle vitesse. */
	private static void marcheurs(int t) {
		cite(t, (w, c) -> {
			int sur = 0;
			StringBuilder s = new StringBuilder();
			for (Habitant h : c.habitants) {
				net.minecraft.entity.Entity e = w.getEntityByUuid(h.corps);
				if (!(e instanceof net.minecraft.entity.LivingEntity))
					continue;
				net.minecraft.block.Block b = w.getBlockState(new BlockPos(e.getPosX(), e.getPosY() - 0.3, e.getPosZ())).getBlock();
				double v = ((net.minecraft.entity.LivingEntity) e).getAttribute(net.minecraft.entity.ai.attributes.Attributes.MOVEMENT_SPEED).getValue();
				if (b != Blocks.GRASS_BLOCK)
					s.append(h.nom).append(" sur ").append(b.getRegistryName().getPath()).append(" ").append(String.format("%.3f", v)).append(" ; ");
				sur += v > 0.26 ? 1 : 0;
			}
			for (net.mcreator.lemopemod.village.Route r : c.registre.routes)
				s.append(" ROUTE ").append(r.id).append(" ").append(r.etape).append("/").append(r.cases().size());
			EssaiVisuel.log("  " + sur + " vont plus vite : " + s + " ; pierre " + c.stock[1]);
		});
	}

	private static void economie() {
		cite(300, (w, c) -> {
			c.stock[1] = 560;
			Chantier e = trouver(c, Batiment.ENTREPOT);
			ItemStack[] l = {new ItemStack(Items.COOKED_BEEF, 64)};
			for (int cx = e.coin.getX() >> 4; cx <= e.coin.getX() + e.largeur() >> 4; cx++)
				for (int cz = e.coin.getZ() >> 4; cz <= e.coin.getZ() + e.profondeur() >> 4; cz++)
					for (TileEntity te : w.getChunk(cx, cz).getTileEntityMap().values())
						if (l != null && te instanceof ChestTileEntity && e.couvre(te.getPos().getX(), te.getPos().getZ())) {
							((ChestTileEntity) te).setInventorySlotContents(10, l[0]);
							l = null;
						}
		});
		vue(520, v -> {
			v.regarder(0, 0, 62, 200, 62);
			v.voirRoutes(true);
			v.coin(new BlockPos(-10, 59, -34));
			v.viser(new BlockPos(-10, 59, 34), 0);
		});
		photo(545, "e01_apercu");
		vue(550, v -> v.voirRoutes(true));
		vue(552, v -> v.route(-10, -34, -10, 34));
		vue(554, v -> v.revetement(1));
		vue(560, v -> v.route(-10, -17, 15, -17));
		vue(564, v -> v.revetement(1));
		vue(570, v -> v.route(15, -30, 15, 28));
		vue(575, v -> v.route(-10, 16, 34, 33));
		photo(640, "e02_travaux");
		marcheurs(700);
		for (int i = 0; i < 8; i++)
			marcheurs(1500 + i * 60);
		vue(2000, v -> v.voirRoutes(false));
		photo(2030, "e03_routes");
		a(2035, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(2037, "gamemode spectator @a", "tp @a -10 64 -36 0 25");
		photo(2060, "e04_rue");
		cmds(4915, "tp @a 15 66 8 0 28");
		photo(4990, "e05_pont");
		// les jours passent : d'abord sans musique ni livres
		for (int j = 0; j < 9; j++) {
			int t = 2100 + j * 200;
			cmds(t, "time set " + (24000 * (j + 1) - 900));
			cmds(t + 80, "time set " + (24000 * (j + 1) + 1000));
			bilan(t + 100, "matin " + (j + 1));
		}
		cite(2110, (w, c) -> c.registre.eco.impot = net.mcreator.lemopemod.village.Economie.Impot.NORMAL);
		cmds(3090, "setblock -4 60 15 minecraft:jukebox[has_record=true]{RecordItem:{id:\"minecraft:music_disc_cat\",Count:1b}}");
		cite(3095, (w, c) -> {
			Chantier e = trouver(c, Batiment.ENTREPOT);
			boolean mis = false;
			for (int cx = e.coin.getX() >> 4; cx <= e.coin.getX() + e.largeur() >> 4; cx++)
				for (int cz = e.coin.getZ() >> 4; cz <= e.coin.getZ() + e.profondeur() >> 4; cz++)
					for (TileEntity te : w.getChunk(cx, cz).getTileEntityMap().values())
						if (!mis && te instanceof ChestTileEntity && e.couvre(te.getPos().getX(), te.getPos().getZ())) {
							((ChestTileEntity) te).setInventorySlotContents(11, new ItemStack(Items.BOOK, 16));
							((ChestTileEntity) te).setInventorySlotContents(12, new ItemStack(Items.COOKED_COD, 40));
							((ChestTileEntity) te).setInventorySlotContents(13, new ItemStack(Items.CARROT, 40));
							mis = true;
						}
		});
		a(3000, () -> VillageReseau.ouvrir(HOTEL));
		vue(3020, v -> v.voirCite(true));
		photo(3045, "e06_cite");
		a(3050, () -> Minecraft.getInstance().displayGuiScreen(null));
		a(3950, () -> VillageReseau.ouvrir(HOTEL));
		vue(3970, v -> v.voirCite(true));
		vue(3975, v -> v.decret(net.mcreator.lemopemod.village.Economie.Decret.RATION));
		vue(3978, v -> v.decret(net.mcreator.lemopemod.village.Economie.Decret.NUIT)); // refuse : une seule loi
		vue(3985, v -> v.decret(net.mcreator.lemopemod.village.Economie.Decret.FETE));
		vue(3990, v -> v.montre = 2);
		photo(4020, "e07_decrets");
		vue(4030, v -> v.toucherGens(0));
		photo(4055, "e08_habitants");
		bilan(4060, "avant la fete");
		a(4065, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(4070, "time set " + (24000 * 9 + 8000), "tp @a 8 70 -26 35 30");
		photo(4700, "e09_fete");
		cmds(4705, "time set " + (24000 * 9 + 13000));
		photo(4840, "e10_feu");
		photo(4900, "e11_feu");
		travail(4910, "fete du soir");
		cmds(4915, "time set " + (24000 * 10 - 900));
		bilan(4990, "lendemain de fete");
		cmds(4995, "time set " + (24000 * 10 + 1000));
		a(5000, () -> VillageReseau.ouvrir(HOTEL));
		vue(5020, v -> v.voirCite(true));
		photo(5040, "e12_lendemain");
		cite(5045, (w, c) -> {
			// effacer une route : le terrain revient
			int id = c.registre.routes.get(0).id;
			CompoundNBT n = new CompoundNBT();
			n.putInt("id", id);
			Minecraft.getInstance().execute(() -> VillageReseau.demander(VillageReseau.EFFACER_ROUTE, n));
		});
		vue(5060, v -> v.regarder(0, 0, 62, 200, 62));
		photo(5085, "e13_effacee");
		marcheurs(5090);
		fin = 5110;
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
		if (tic == fin) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
