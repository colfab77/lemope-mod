package net.mcreator.lemopemod.village.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.client.Minecraft;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.BedBlock;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Zone;
import net.mcreator.lemopemod.village.Habitants;
import net.mcreator.lemopemod.village.Chantiers;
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

/** Essai visuel (sorts=retours_cite) : une cite dans le desert. Blocs parasites avant une amelioration, entrepot, champ et peche sur le sable, portes mal posees, lits de la mairie. */
@OnlyIn(Dist.CLIENT)
public final class EssaiRetoursCite {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1;

	private EssaiRetoursCite() {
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

	/** Ce qu'il y a dans les rangements, par sorte de meuble. */
	private static void contenu(int t, Batiment b) {
		cite(t, (w, c) -> {
			Map<String, Map<String, Integer>> n = new TreeMap<>();
			Map<String, Integer> nombre = new TreeMap<>();
			for (TileEntity te : meubles(w, trouver(c, b)))
				te.getCapability(net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY).ifPresent(k -> {
					String bloc = w.getBlockState(te.getPos()).getBlock().getRegistryName().getPath();
					nombre.merge(bloc, 1, Integer::sum);
					for (int i = 0; i < k.getSlots() && !bloc.startsWith("controleur"); i++)
						if (!k.getStackInSlot(i).isEmpty())
							n.computeIfAbsent(bloc, x -> new TreeMap<>()).merge(String.valueOf(k.getStackInSlot(i).getItem()), k.getStackInSlot(i).getCount(), Integer::sum);
				});
			EssaiVisuel.log("contenu " + b.id + " " + nombre + " : " + n);
			int sol = w.getEntitiesWithinAABB(net.minecraft.entity.item.ItemEntity.class, new net.minecraft.util.math.AxisAlignedBB(trouver(c, b).coin).grow(30)).size();
			if (sol > 0)
				EssaiVisuel.log("  objets par terre : " + sol);
		});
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

	/** Des blocs d'or un peu partout dans l'air des batiments : rien ne doit rester apres l'amelioration. */
	private static void parasites(int t) {
		cite(t, (w, c) -> {
			for (Chantier ch : c.chantiers) {
				int i = 0, n = 0;
				for (BlockPos q : BlockPos.getAllInBoxMutable(ch.coin.up(), ch.coin.add(ch.largeur() - 1, 8, ch.profondeur() - 1)))
					if (w.isAirBlock(q) && ++i % 13 == 0) {
						w.setBlockState(q, Blocks.GOLD_BLOCK.getDefaultState(), 2 | 16);
						n++;
					}
				EssaiVisuel.log("parasites " + ch.bat.id + " : " + n);
			}
		});
	}

	private static void ameliorer(int t, String op) {
		cite(t, (w, c) -> {
			for (Chantier ch : c.chantiers) {
				CompoundNBT n = new CompoundNBT();
				n.putInt("id", ch.id);
				Minecraft.getInstance().execute(() -> VillageReseau.demander(op, n));
			}
		});
	}

	private static void verifier(int t) {
		cite(t, (w, c) -> {
			for (Chantier ch : c.chantiers) {
				int n = 0;
				for (BlockPos q : BlockPos.getAllInBoxMutable(ch.coin.up(), ch.coin.add(ch.largeur() - 1, 30, ch.profondeur() - 1)))
					if (w.getBlockState(q).getBlock() == Blocks.GOLD_BLOCK)
						n++;
				EssaiVisuel.log((n > 0 || !ch.fini ? "ERREUR : " : "") + ch.bat.id + " niveau " + ch.niveau + (ch.fini ? " fini" : " en chantier") + ", parasites restants " + n + ", differences " + Chantiers.differences(w, ch));
			}
		});
	}

	private static void preparer() {
		cmds(5, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule doWeatherCycle false", "time set 1000", "weather clear",
				"gamemode creative @a", "tp @a 4 60 14 180 10");
		for (int x = -48; x < 48; x += 32)
			for (int z = -48; z < 48; z += 32)
				cmds(20 + (x + 48) / 16, "fill " + x + " 53 " + z + " " + (x + 31) + " 55 " + (z + 31) + " minecraft:sandstone", "fill " + x + " 56 " + z + " " + (x + 31) + " 59 " + (z + 31) + " minecraft:sand",
						"fill " + x + " 60 " + z + " " + (x + 31) + " 74 " + (z + 31) + " minecraft:air");
		cmds(50, "fill 16 57 20 30 59 32 minecraft:water");
		cmds(55, "setblock 0 60 0 lemopemodv2:hotel_de_ville");
		cmds(60, "tp @a 4 60 14 180 10", "execute as @a run guilde cite 0 60 0");
		a(90, () -> VillageReseau.ouvrir(HOTEL));
		cite(100, (w, c) -> c.niveau = 3);
		poser(120, Batiment.HOTEL_DE_VILLE, 0, 0, 2);
		vue(125, v -> v.bois(Bois.CHENE, Bois.EPICEA));
		poser(130, Batiment.MAISON_A, -20, 4, 1);
		poser(136, Batiment.MAISON_B, -20, 18, 1);
		poser(142, Batiment.FERMIER, -20, -14, 1);
		poser(148, Batiment.ENTREPOT, 24, -6, 3);
		poser(154, Batiment.PECHEUR, 23, 14, 0);
		cmds(200, "execute as @a run guilde batir");
		for (int i = 0; i < 6; i++)
			cite(230 + i * 21, (w, c) -> c.prochain = 0);
		vue(235, v -> {
			v.regarder(-28, -30, 40, 200, 60);
			v.tracer(Zone.Sorte.CHAMP);
			v.coin(new BlockPos(-41, 59, -38));
		});
		vue(245, v -> v.coin(new BlockPos(-33, 59, -30)));
		fermer(380);
		// de tout, en vrac, dans les coffres de l'entrepot
		cite(385, (w, c) -> {
			ItemStack[] l = {new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.BREAD, 64), new ItemStack(Items.WHEAT_SEEDS, 40), new ItemStack(Items.DIRT, 64),
					new ItemStack(Items.OAK_LOG, 64), new ItemStack(Items.OAK_LOG, 64), new ItemStack(Items.IRON_INGOT, 20), new ItemStack(Items.IRON_HOE), new ItemStack(Items.FISHING_ROD)};
			for (TileEntity te : meubles(w, trouver(c, Batiment.ENTREPOT)))
				if (te instanceof net.minecraft.tileentity.ChestTileEntity) {
					for (int i = 0; i < l.length; i++)
						((net.minecraft.tileentity.ChestTileEntity) te).setInventorySlotContents(i, l[i]);
					return;
				}
			EssaiVisuel.log("ERREUR : pas de coffre");
		});
		int i = 0;
		for (Batiment b : new Batiment[]{Batiment.FERMIER, Batiment.PECHEUR, Batiment.ENTREPOT}) {
			int k = i++;
			cite(390, (w, c) -> {
				if (k < c.habitants.size())
					c.habitants.get(k).voulu = trouver(c, b).id;
			});
		}
		contenu(395, Batiment.ENTREPOT);
		cmds(400, "gamemode spectator @a", "tp @a -37 66 -24 180 35");
		for (int k = 0; k < 5; k++) {
			etat(1000 + k * 700, "travail " + k);
			contenu(1005 + k * 700, Batiment.ENTREPOT);
		}
		photo(3830, "t01_champ");
		cmds(3835, "tp @a 23 64 34 180 25");
		photo(3870, "t02_peche");
		// niveau 2, puis niveau 3, avec des blocs en trop
		for (int n = 2; n <= 3; n++) {
			int t = 3900 + (n - 2) * 300;
			parasites(t);
			ameliorer(t + 5, VillageReseau.AMELIORER);
			cmds(t + 40, "execute as @a run guilde batir");
			verifier(t + 200);
			contenu(t + 205, Batiment.ENTREPOT);
		}
		parasites(4510);
		ameliorer(4515, VillageReseau.REPARER);
		cmds(4550, "execute as @a run guilde batir");
		verifier(4700);
		contenu(4705, Batiment.ENTREPOT);
		cite(4710, (w, c) -> {
			BlockPos p = trouver(c, Batiment.ENTREPOT).coin;
			EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "effect give @a minecraft:night_vision 999 0 true");
			EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "tp @a " + (p.getX() + 8) + " " + (p.getY() + 3) + " " + (p.getZ() + 8) + " 45 15");
		});
		photo(4740, "t03_entrepot");
		cmds(4742, "execute as @a at @s run tp @s ~ ~ ~ 225 15");
		photo(4765, "t04_entrepot");
		cite(4770, (w, c) -> {
			for (Habitants.Lit l : Habitants.lits(w, c))
				EssaiVisuel.log("lit " + l.maison.bat.id + " " + l.numero);
			for (TileEntity te : meubles(w, trouver(c, Batiment.HOTEL_DE_VILLE)))
				if (te.getBlockState().getBlock() instanceof BedBlock)
					EssaiVisuel.log("lit de la mairie en " + te.getPos());
			EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "tp @a -60 84 50 225 35");
		});
		photo(4800, "t05_cite");
		// deux portes posees avec les gonds du meme cote : un clic ouvre les deux
		cite(4805, (w, c) -> {
			for (int x = 0; x < 2; x++) {
				w.setBlockState(new BlockPos(40 + x, 60, 40), Blocks.OAK_DOOR.getDefaultState(), 2 | 16);
				w.setBlockState(new BlockPos(40 + x, 61, 40), Blocks.OAK_DOOR.getDefaultState().with(net.minecraft.block.DoorBlock.HALF, net.minecraft.state.properties.DoubleBlockHalf.UPPER), 2 | 16);
			}
		});
		cmds(4806, "gamemode creative @a", "tp @a 41 60 43 180 15");
		for (int k = 0; k < 2; k++) {
			clic(4830 + k * 30, (w, c) -> new BlockPos(40, 60, 40));
			cite(4845 + k * 30, (w, c) -> EssaiVisuel.log("portes : " + w.getBlockState(new BlockPos(40, 60, 40)) + " " + w.getBlockState(new BlockPos(41, 61, 40))));
			photo(4847 + k * 30, "t06_portes_" + k);
		}
		cmds(4900, "gamemode spectator @a", "time set 14500");
		etat(5700, "la nuit");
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
		if (tic == 5720) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
