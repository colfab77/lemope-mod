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

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Habitant;
import net.mcreator.lemopemod.village.Chantier;
import net.mcreator.lemopemod.village.Bois;
import net.mcreator.lemopemod.village.BeteCaravane;
import net.mcreator.lemopemod.village.Batiment;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.guilde.Territoires;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.TreeMap;
import java.util.Map;
import java.util.List;

/** Essai visuel (sorts=caravane) : le Comptoir caravanier, sa fenetre, le depart, le retour du lendemain et le niveau 2. */
@OnlyIn(Dist.CLIENT)
public final class EssaiCaravane {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1;

	private EssaiCaravane() {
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

	private static void etat(int t, String quand) {
		cite(t, (w, c) -> {
			EssaiVisuel.log("== " + quand + ", jour " + (w.getDayTime() + 1000) / 24000 + " heure " + w.getDayTime() % 24000 + ", tresor " + c.registre.eco.tresor + ", betes "
					+ w.getEntitiesWithinAABB(BeteCaravane.class, new AxisAlignedBB(-60, 50, -60, 60, 90, 60)).size());
			for (Habitant h : c.habitants)
				EssaiVisuel.log("  " + h.nom + " [" + h.peuple + "] poste " + h.poste + " " + h.activite.titre + " : " + h.fait + ", porte " + h.sac + ", faim " + (int) h.faim + ", en " + h.pos + ", corps " + (w.getEntityByUuid(h.corps) != null));
			CompoundNBT n = new CompoundNBT();
			c.registre.ecrire(n);
			EssaiVisuel.log("  caravane " + n.getCompound("caravane"));
			for (Batiment b : new Batiment[]{Batiment.ENTREPOT, Batiment.COMPTOIR}) {
				Chantier e = trouver(c, b);
				StringBuilder l = new StringBuilder();
				for (TileEntity te : new java.util.ArrayList<>(w.loadedTileEntityList))
					if (te instanceof net.minecraft.inventory.IInventory && e != null && e.couvre(te.getPos().getX(), te.getPos().getZ()))
						for (int i = 0; i < ((net.minecraft.inventory.IInventory) te).getSizeInventory(); i++)
							if (!((net.minecraft.inventory.IInventory) te).getStackInSlot(i).isEmpty())
								l.append(((net.minecraft.inventory.IInventory) te).getStackInSlot(i)).append(", ");
				EssaiVisuel.log("  " + b.id + " : " + l);
			}
			EssaiVisuel.log("  soucis " + c.registre.soucis.keySet());
		});
	}

	private static void suivre(int t) {
		cite(t, (w, c) -> {
			for (Habitant h : c.habitants)
				for (Chantier x : c.chantiers)
					if (x.id == h.poste && x.bat == Batiment.COMPTOIR && w.getEntityByUuid(h.corps) != null) {
						EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "execute at " + h.corps + " run tp @a ~5 ~2.5 ~5 135 18");
						return;
					}
			EssaiVisuel.log("pas de Fennec visible");
		});
	}

	private static void preparer() {
		cmds(5, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule doWeatherCycle false", "time set 7000",
				"weather clear", "gamemode creative @a", "tp @a 4 60 14 180 10");
		cmds(30, "fill -46 55 -46 0 58 0 minecraft:dirt", "fill 1 55 -46 46 58 0 minecraft:dirt", "fill -46 55 1 0 58 46 minecraft:dirt", "fill 1 55 1 46 58 46 minecraft:dirt",
				"fill -46 59 -46 46 59 46 minecraft:grass_block", "fill -46 60 -46 0 70 0 minecraft:air", "fill 1 60 -46 46 70 0 minecraft:air", "fill -46 60 1 0 70 46 minecraft:air",
				"fill 1 60 1 46 70 46 minecraft:air", "setblock 0 60 0 lemopemodv2:hotel_de_ville");
		cmds(60, "tp @a 4 60 14 180 10", "execute as @a run guilde cite 0 60 0");
		a(85, () -> VillageReseau.ouvrir(HOTEL));
		cite(100, (w, c) -> c.niveau = 2);
		poser(120, Batiment.HOTEL_DE_VILLE, 0, 0, 2);
		vue(125, v -> v.bois(Bois.CHENE, Bois.EPICEA));
		poser(130, Batiment.MAISON_A, -20, 8, 1);
		poser(136, Batiment.MAISON_B, -20, 24, 1);
		poser(142, Batiment.COMPTOIR, 6, 26, 0);
		poser(148, Batiment.ENTREPOT, 26, -8, 3);
		cmds(215, "execute as @a run guilde batir");
		cite(230, (w, c) -> {
			for (Chantier ch : c.chantiers)
				if (!ch.fini)
					EssaiVisuel.log("ERREUR : pas fini " + ch.bat.id + " " + ch.etape + "/" + ch.total());
		});
		for (int i = 0; i < 4; i++)
			cite(240 + i * 21, (w, c) -> c.prochain = 0);
		cite(335, (w, c) -> {
			Chantier e = trouver(c, Batiment.ENTREPOT);
			for (TileEntity te : new java.util.ArrayList<>(w.loadedTileEntityList))
				if (te instanceof ChestTileEntity && e.couvre(te.getPos().getX(), te.getPos().getZ())) {
					net.minecraft.item.Item[] l = {Items.OAK_LOG, Items.OAK_LOG, Items.OAK_LOG, Items.OAK_LOG, Items.BREAD, Items.BREAD, Items.CARROT, Items.COBBLESTONE, Items.COBBLESTONE, Items.IRON_INGOT, Items.COOKED_BEEF,
							Items.DIAMOND};
					for (int i = 0; i < l.length; i++)
						((ChestTileEntity) te).setInventorySlotContents(i, new ItemStack(l[i], 64));
					return;
				}
			EssaiVisuel.log("ERREUR : pas de coffre dans l'entrepot");
		});
		vue(340, v -> v.choisir(Batiment.COMPTOIR));
		photo(355, "c01_carte");
		vue(357, v -> v.choisir(null));
		a(360, () -> CaravaneScreen.demander("ouvrir", 0));
		photo(375, "c02_fenetre");
		a(380, () -> CaravaneScreen.demander("garde", 0));
		a(384, () -> CaravaneScreen.demander("garde", 6));
		a(388, () -> CaravaneScreen.demander("garde", 3));
		a(390, () -> CaravaneScreen.demander("garde", 7));
		cmds(391, "give @a lemopemodv2:piece_cuivre 64");
		a(394, () -> CaravaneScreen.demander("changer", 0));
		photo(410, "c03_reglee");
		a(415, () -> {
			if (Minecraft.getInstance().currentScreen != null)
				Minecraft.getInstance().currentScreen.closeScreen();
		});
		a(435, () -> EssaiVisuel.log("retour a la vue : " + Minecraft.getInstance().currentScreen));
		a(440, () -> Minecraft.getInstance().displayGuiScreen(null));
		etat(445, "reglages faits");
		cmds(450, "gamemode spectator @a", "tp @a 22 67 10 38 22");
		photo(480, "c04_comptoir");
		cmds(485, "tp @a 6.5 62.6 26.5 180 12");
		photo(510, "c05_dedans");
		cmds(515, "tp @a 13 63 14 -10 10");
		photo(540, "c06_cour");
		etat(900, "avant le matin");
		cmds(905, "time set 24500");
		for (int i = 0; i < 6; i++) {
			suivre(1100 + i * 180);
			photo(1112 + i * 180, "c1" + i + "_depart");
		}
		etat(1700, "depart");
		cmds(3300, "time set 36000");
		etat(3400, "midi, il est loin");
		cmds(3405, "time set 49500");
		for (int i = 0; i < 4; i++) {
			suivre(3460 + i * 120);
			photo(3472 + i * 120, "c2" + i + "_retour");
		}
		etat(4450, "retour livre");
		cite(4500, (w, c) -> {
			for (Chantier ch : c.chantiers)
				if (ch.bat == Batiment.COMPTOIR)
					VillageReseau.demander(VillageReseau.AMELIORER, numero(ch.id));
		});
		a(4522, () -> VillageReseau.ouvrir(HOTEL));
		poser(4527, Batiment.MAISON_A, -20, -26, 1);
		cmds(4535, "execute as @a run guilde batir");
		vue(4545, v -> v.closeScreen());
		for (int i = 0; i < 4; i++)
			cite(4560 + i * 21, (w, c) -> c.prochain = 0);
		cmds(4650, "time set 56000", "tp @a 24 69 8 38 20");
		photo(4680, "c30_niveau2");
		cmds(4685, "tp @a 3 66.6 33 -140 15");
		photo(4710, "c31_etage");
		a(4715, () -> CaravaneScreen.demander("ouvrir", 0));
		photo(4730, "c32_fenetre");
		a(4735, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(4740, "tp @a 6 63 14 0 10");
		etat(5400, "niveau 2, a deux");
		photo(5405, "c33_deux");
		cite(5410, (w, c) -> {
			Chantier e = trouver(c, Batiment.ENTREPOT);
			for (TileEntity te : new java.util.ArrayList<>(w.loadedTileEntityList))
				if (te instanceof ChestTileEntity && e.couvre(te.getPos().getX(), te.getPos().getZ())) {
					for (int i = 0; i < 12; i++)
						((ChestTileEntity) te).setInventorySlotContents(12 + i, new ItemStack(Items.OAK_LOG, 64));
					return;
				}
		});
		a(5415, () -> CaravaneScreen.demander("vers", 1));
		cmds(5420, "time set 72500");
		etat(6200, "a deux, chargement");
		etat(7600, "a deux, parti");
		cmds(7605, "tp @a 6 62.5 13 0 5");
		photo(7630, "c40_second");
		cmds(7635, "time set 97500");
		etat(7700, "a deux, revient");
		etat(8900, "a deux, livre");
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
		if (tic == 8950) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
