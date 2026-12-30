package net.mcreator.lemopemod.village.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.BarrelTileEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.client.Minecraft;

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
import java.util.List;

/** Essai visuel (sorts=fumoir) : le Fumoir et halle de guerre, la tournee du sanglier, le cor pendant un exercice et un raid, et le niveau 2. */
@OnlyIn(Dist.CLIENT)
public final class EssaiFumoir {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1;

	private EssaiFumoir() {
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

	/** Tous les coffres (ou les tonneaux) de ce batiment. */
	private static List<IInventory> coffres(ServerWorld w, Chantier e, boolean tonneaux) {
		List<IInventory> l = new java.util.ArrayList<>();
		for (TileEntity te : new java.util.ArrayList<>(w.loadedTileEntityList))
			if (te instanceof IInventory && e != null && te instanceof BarrelTileEntity == tonneaux && e.couvre(te.getPos().getX(), te.getPos().getZ()))
				l.add((IInventory) te);
		return l;
	}

	private static void etat(int t, String quand) {
		cite(t, (w, c) -> {
			EssaiVisuel.log("== " + quand + ", heure " + w.getDayTime() % 24000);
			for (Habitant h : c.habitants)
				if (h.peuple.equals("porcin"))
					EssaiVisuel.log("  " + h.nom + " poste " + h.poste + " " + h.activite.titre + " : " + h.fait + ", vie " + h.vie + ", porte " + h.sac);
			CompoundNBT n = new CompoundNBT();
			c.registre.ecrire(n);
			EssaiVisuel.log("  fumoir " + n.getCompound("fumoir") + ", raid " + c.registre.raids.bilan());
			for (Batiment b : new Batiment[]{Batiment.ENTREPOT, Batiment.FUMOIR, Batiment.BUCHERON})
				for (boolean x : new boolean[]{false, true}) {
					StringBuilder l = new StringBuilder();
					for (IInventory k : coffres(w, trouver(c, b), x))
						for (int i = 0; i < k.getSizeInventory(); i++)
							if (!k.getStackInSlot(i).isEmpty())
								l.append(k.getStackInSlot(i)).append(", ");
					if (l.length() > 0)
						EssaiVisuel.log("  " + b.id + (x ? " tonneaux : " : " coffres : ") + l);
				}
			for (net.mcreator.lemopemod.village.SanglierTrait b : w.getEntitiesWithinAABB(net.mcreator.lemopemod.village.SanglierTrait.class, new net.minecraft.util.math.AxisAlignedBB(-90, 40, -90, 90, 100, 90)))
				EssaiVisuel.log("  sanglier en " + b.getPosition());
			EssaiVisuel.log("  soucis " + c.registre.soucis.keySet());
		});
	}

	private static void suivre(int t) {
		cite(t, (w, c) -> {
			for (Habitant h : c.habitants)
				if (h.peuple.equals("porcin") && w.getEntityByUuid(h.corps) != null) {
					EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "execute at " + h.corps + " run tp @a ~-2.6 ~1.4 ~2.2 -130 22");
					return;
				}
			EssaiVisuel.log("pas de Porcin visible");
		});
	}

	private static void preparer() {
		cmds(5, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule doWeatherCycle false", "time set 1000",
				"weather clear", "gamemode creative @a", "tp @a 4 60 14 180 10");
		for (int x = -80; x < 80; x += 32)
			for (int z = -80; z < 80; z += 32)
				cmds(20 + (x + 80) / 16, "fill " + x + " 56 " + z + " " + (x + 31) + " 58 " + (z + 31) + " minecraft:dirt", "fill " + x + " 59 " + z + " " + (x + 31) + " 59 " + (z + 31) + " minecraft:grass_block",
						"fill " + x + " 60 " + z + " " + (x + 31) + " 74 " + (z + 31) + " minecraft:air");
		cmds(55, "setblock 0 60 0 lemopemodv2:hotel_de_ville");
		cmds(60, "tp @a 4 60 14 180 10", "execute as @a run guilde cite 0 60 0");
		a(85, () -> VillageReseau.ouvrir(HOTEL));
		cite(100, (w, c) -> c.niveau = 2);
		poser(120, Batiment.HOTEL_DE_VILLE, 0, 0, 2);
		vue(125, v -> v.bois(Bois.CHENE, Bois.EPICEA));
		poser(130, Batiment.MAISON_A, -20, 8, 1);
		poser(136, Batiment.MAISON_B, -20, 24, 1);
		poser(142, Batiment.FUMOIR, 6, 26, 0);
		poser(148, Batiment.ENTREPOT, 26, -8, 3);
		poser(154, Batiment.BUCHERON, 27, 26, 3);
		poser(160, Batiment.GARDE, 0, -28, 0);
		poser(166, Batiment.MAISON_B, -20, -12, 1);
		cmds(215, "execute as @a run guilde batir");
		cite(230, (w, c) -> {
			for (Chantier ch : c.chantiers)
				if (!ch.fini)
					EssaiVisuel.log("ERREUR : pas fini " + ch.bat.id + " " + ch.etape + "/" + ch.total());
		});
		for (int i = 0; i < 4; i++)
			cite(240 + i * 21, (w, c) -> c.prochain = 0);
		for (int i = 4; i < 6; i++)
			cite(240 + i * 21, (w, c) -> c.prochain = 0);
		cite(375, (w, c) -> {
			for (Habitant h : c.habitants) // un autre que le Porcin garde la tour
				if (h.poste == trouver(c, Batiment.ENTREPOT).id)
					EssaiVisuel.log("magasinier : " + h.nom);
			for (Habitant h : c.habitants)
				if (!h.peuple.equals("porcin") && h.poste != trouver(c, Batiment.ENTREPOT).id) {
					h.voulu = trouver(c, Batiment.GARDE).id;
					break;
				}
			IInventory e = coffres(w, trouver(c, Batiment.ENTREPOT), false).get(0);
			ItemStack[] l = {new ItemStack(Items.PORKCHOP, 17), new ItemStack(Items.OAK_LOG, 32), new ItemStack(Items.CHICKEN, 20), new ItemStack(Items.BREAD, 64)};
			for (int i = 0; i < l.length; i++)
				e.setInventorySlotContents(i, l[i]);
			List<IInventory> p = coffres(w, trouver(c, Batiment.BUCHERON), false);
			if (p.isEmpty())
				EssaiVisuel.log("ERREUR : pas de coffre chez le bucheron");
			else {
				p.get(0).setInventorySlotContents(0, new ItemStack(Items.COD, 40));
				p.get(0).setInventorySlotContents(1, new ItemStack(Items.SALMON, 30));
			}
		});
		vue(380, v -> v.choisir(Batiment.FUMOIR));
		photo(395, "f01_carte");
		vue(397, v -> v.choisir(null));
		a(400, () -> FumoirScreen.demander("ouvrir", 0));
		photo(415, "f02_fenetre");
		a(420, () -> FumoirScreen.demander("choix", 0));
		a(425, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(430, "gamemode spectator @a", "tp @a 24 69 10 45 22");
		photo(480, "f04_fumoir");
		cmds(485, "tp @a 5.5 62.6 24.5 0 25");
		photo(510, "f05_dedans");
		for (int i = 0; i < 18; i++) {
			suivre(500 + i * 100);
			photo(506 + i * 100, String.format("f%02d_porcin", 10 + i));
		}
		etat(2350, "la viande");
		a(2355, () -> FumoirScreen.demander("ouvrir", 0));
		photo(2370, "f28_fenetre");
		a(2375, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(2376, "tp @a 17 63 24 60 25");
		photo(2379, "f29_enclos");
		// un exercice, puis un vrai raid
		a(2380, () -> raid("exercice"));
		for (int i = 0; i < 4; i++) {
			suivre(2400 + i * 200);
			photo(2406 + i * 200, "f3" + i + "_exercice");
			etat(2410 + i * 200, "exercice");
		}
		cite(3300, (w, c) -> c.registre.raids.pourCeSoir(w));
		cmds(3305, "time set 11200", "tp @a 3 63 -3 0 5");
		cite(3416, (w, c) -> { // des blesses, et du jambon pour les remettre sur pied
			coffres(w, trouver(c, Batiment.ENTREPOT), false).get(0).setInventorySlotContents(10, new ItemStack(net.mcreator.lemopemod.village.Fumoir.Viande.PORC.fume(), 8));
			for (net.mcreator.lemopemod.village.HabitantEntity h : w.getEntitiesWithinAABB(net.mcreator.lemopemod.village.HabitantEntity.class, new net.minecraft.util.math.AxisAlignedBB(-90, 40, -90, 90, 100, 90)))
				h.setHealth(8);
		});
		cmds(3420, "time set 12700");
		for (int i = 0; i < 6; i++) {
			suivre(3440 + i * 200);
			photo(3446 + i * 200, "f4" + i + "_raid");
			etat(3450 + i * 200, "raid");
		}
		etat(4900, "apres le raid");
		// niveau 2
		cmds(4905, "gamemode spectator @a", "time set 25000");
		cite(4910, (w, c) -> {
			c.niveau = 3;
			for (Chantier ch : c.chantiers)
				if (ch.bat == Batiment.FUMOIR)
					VillageReseau.demander(VillageReseau.AMELIORER, numero(ch.id));
		});
		a(4930, () -> VillageReseau.ouvrir(HOTEL));
		poser(4935, Batiment.MAISON_A, -20, -30, 1);
		cmds(4945, "execute as @a run guilde batir");
		vue(4955, v -> v.closeScreen());
		for (int i = 0; i < 4; i++)
			cite(4970 + i * 21, (w, c) -> c.prochain = 0);
		cmds(5060, "tp @a 25 75 9 45 22");
		photo(5100, "f50_niveau2");
		cmds(5105, "tp @a 5.5 67.8 24.5 0 15");
		photo(5135, "f51_etage");
		cmds(5140, "tp @a 5.5 62.4 24.5 0 20");
		photo(5170, "f52_dedans");
		a(5175, () -> FumoirScreen.demander("ouvrir", 0));
		photo(5190, "f53_fenetre");
		a(5195, () -> Minecraft.getInstance().displayGuiScreen(null));
		suivre(5700);
		photo(5706, "f54_porcin");
		etat(6400, "niveau 2, a deux");
	}

	private static void raid(String op) {
		CompoundNBT n = new CompoundNBT();
		n.putString("op", op);
		VillageReseau.demander(VillageReseau.RAID, n);
	}

	private static CompoundNBT numero(int id) {
		CompoundNBT n = new CompoundNBT();
		n.putInt("id", id);
		return n;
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
		if (tic == 6450) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
