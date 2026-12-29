package net.mcreator.lemopemod.village.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.BlockPos;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Chantier;
import net.mcreator.lemopemod.village.Bois;
import net.mcreator.lemopemod.village.Batiment;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.guilde.Territoires;

import java.util.Map;
import java.util.TreeMap;

/** Essai visuel de la vue du dessus et des chantiers (sorts=village) : pose chaque batiment, le regarde monter, puis le visite. */
@OnlyIn(Dist.CLIENT)
public final class EssaiVillage {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1, fin, poses;

	private EssaiVillage() {
	}

	private static VueScreen vue() {
		net.minecraft.client.gui.screen.Screen s = Minecraft.getInstance().currentScreen;
		if (s instanceof VueScreen)
			return (VueScreen) s;
		EssaiVisuel.log("ERREUR : la vue du dessus n'est pas ouverte (" + s + ")");
		return null;
	}

	private static void cmds(int t, String... l) {
		PLAN.merge(t, () -> {
			for (String c : l)
				EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), c);
		}, EssaiVillage::puis);
	}

	private static Runnable puis(Runnable a, Runnable b) {
		return () -> {
			a.run();
			b.run();
		};
	}

	private static void vue(int t, java.util.function.Consumer<VueScreen> f) {
		PLAN.merge(t, () -> {
			VueScreen v = vue();
			if (v != null)
				f.accept(v);
		}, EssaiVillage::puis);
	}

	private static void photo(int t, String nom) {
		PLAN.merge(t, () -> EssaiVisuel.capture(Minecraft.getInstance(), nom + "_a"), EssaiVillage::puis);
	}

	private static void etat() {
		IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
		s.execute(() -> {
			for (Territoires.Cite c : Territoires.cites(s))
				for (Chantier ch : c.chantiers)
					EssaiVisuel.log("chantier " + ch.bat.id + " " + ch.coin + " tour " + ch.tour + " etape " + ch.etape + "/" + ch.total() + (ch.fini ? " FINI" : ""));
		});
	}

	private static void poser(int t, Batiment b, int x, int z, int tour) {
		vue(t, v -> {
			v.choisir(b);
			v.viser(new BlockPos(x, HOTEL.getY() - 1, z), tour);
		});
		vue(t + 5, v -> {
			if (v.poser())
				poses++;
			else
				EssaiVisuel.log("ERREUR : " + b.id + " refuse");
		});
	}

	private static void preparer() {
		cmds(5, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule doWeatherCycle false", "time set 5000",
				"weather clear", "gamemode creative @a", "tp @a 4 60 14 180 10");
		// une prairie bossue, un arbre et un etang
		cmds(30, "fill -36 50 -36 36 55 0 minecraft:dirt", "fill -36 50 1 36 55 36 minecraft:dirt", "fill -36 56 -36 36 58 0 minecraft:dirt", "fill -36 56 1 36 58 36 minecraft:dirt",
				"fill -36 59 -36 36 59 36 minecraft:grass_block", "fill -36 60 -36 36 70 0 minecraft:air", "fill -36 60 1 36 70 36 minecraft:air",
				"fill 20 60 -30 30 61 -22 minecraft:grass_block", "fill 22 62 -28 28 62 -24 minecraft:grass_block", "fill 14 56 18 34 59 34 minecraft:water",
				"fill -24 60 -24 -24 65 -24 minecraft:oak_log", "fill -26 64 -26 -22 66 -22 minecraft:oak_leaves keep", "setblock 0 60 0 lemopemodv2:hotel_de_ville");
		cmds(60, "tp @a 4 60 14 180 10", "execute as @a run guilde cite 0 60 0");
		photo(80, "v01_fenetre_cite");
		PLAN.put(85, () -> VillageReseau.ouvrir(HOTEL));
		photo(120, "v02_vue");
		vue(125, v -> {
			v.choisir(Batiment.MAISON_A);
			v.viser(new BlockPos(-20, 59, 8), 1);
		});
		photo(140, "v03_fantome_bon");
		vue(145, v -> v.viser(new BlockPos(25, 61, -26), 2));
		photo(160, "v04_fantome_bosse");
		vue(165, v -> v.viser(new BlockPos(-30, 59, 30), 2));
		photo(180, "v05_fantome_refuse");
		// l'age suivant, pour tout debloquer
		vue(185, v -> v.choisir(null));
		PLAN.put(187, () -> {
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> Territoires.cites(s).forEach(c -> c.niveau = 2));
		});
		poser(200, Batiment.BUILDER, -20, -8, 1);
		poser(210, Batiment.HOTEL_DE_VILLE, 0, 0, 2);
		photo(240, "v06_attend_materiaux");
		// en survie : le depot prend dans le sac, pas dans la barre rapide
		cmds(242, "gamemode survival @a", "clear @a", "replaceitem entity @a inventory.0 minecraft:oak_log 10", "replaceitem entity @a inventory.1 minecraft:cobblestone 64",
				"replaceitem entity @a inventory.2 minecraft:diamond 3", "replaceitem entity @a hotbar.0 minecraft:oak_log 20");
		PLAN.put(250, () -> VillageReseau.demander(VillageReseau.DEPOSER, new CompoundNBT()));
		photo(262, "v06b_depot_survie");
		PLAN.put(264, () -> {
			StringBuilder sb = new StringBuilder("sac apres depot :");
			for (net.minecraft.item.ItemStack i : Minecraft.getInstance().player.inventory.mainInventory)
				if (!i.isEmpty())
					sb.append(" ").append(i);
			EssaiVisuel.log(sb + " (attendu : 20 buches et 3 diamants)");
		});
		cmds(266, "gamemode creative @a");
		PLAN.put(275, () -> VillageReseau.demander(VillageReseau.DEPOSER, new CompoundNBT()));
		photo(300, "v07_terrain");
		photo(480, "v08_monte");
		photo(700, "v09_monte");
		poser(1200, Batiment.MAISON_A, -20, 8, 1);
		vue(1206, v -> v.bois(Bois.CERISIER, Bois.CHENE_NOIR));
		poser(1210, Batiment.MAISON_B, -20, 24, 1);
		vue(1216, v -> v.bois(Bois.ARGENTFEUILLE, Bois.PIN_DE_FER));
		poser(1220, Batiment.FERMIER, -20, -26, 1);
		vue(1226, v -> v.bois(Bois.CHENE, Bois.EPICEA));
		poser(1230, Batiment.ENTREPOT, 24, -8, 3);
		poser(1240, Batiment.BUCHERON, 0, -28, 2);
		poser(1250, Batiment.ELEVEUR, 25, -26, 2);
		poser(1260, Batiment.MINEUR, 0, 26, 0);
		poser(1270, Batiment.GARDE, 28, 5, 3);
		poser(1280, Batiment.PECHEUR, 23, 20, 0);
		PLAN.put(1300, () -> VillageReseau.demander(VillageReseau.DEPOSER, new CompoundNBT()));
		photo(1330, "v10_plan_complet");
		PLAN.put(1335, EssaiVillage::etat);
	}

	private static void visite(int t) {
		photo(t, "v11_fini");
		// un trou dans la maison du builder : « Reparer » doit le reboucher
		cmds(t + 1, "fill -24 61 -12 -18 63 -6 minecraft:air");
		PLAN.put(t + 6, () -> {
			CompoundNBT n = new CompoundNBT();
			n.putInt("id", 1);
			VillageReseau.demander(VillageReseau.REPARER, n);
		});
		PLAN.put(t + 9, () -> VillageReseau.demander(VillageReseau.DEPOSER, new CompoundNBT()));
		PLAN.put(t + 12, EssaiVillage::etat);
		vue(t + 5, v -> v.regarder(0, 0, 60, 215, 45));
		photo(t + 30, "v12_fini_cote");
		vue(t + 35, v -> v.regarder(-18, 12, 45, 90, 40));
		photo(t + 60, "v13_maisons");
		vue(t + 65, v -> v.regarder(23, 20, 40, 60, 40));
		photo(t + 90, "v14_pecheur");
		PLAN.put(t + 95, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(t + 100, "gamemode spectator @a", "tp @a 0.5 63 24 180 0");
		photo(t + 130, "v15_a_pied");
		cmds(t + 135, "tp @a 0.5 61 3 180 5");
		photo(t + 160, "v16_dans_la_mairie");
		cmds(t + 165, "tp @a -20 61 9.5 90 10");
		photo(t + 190, "v17_dans_la_maison");
		cmds(t + 195, "tp @a -4 68 14 -90 25");
		photo(t + 220, "v18_dehors");
		PLAN.put(t + 330, EssaiVillage::etat);
		plans(t + 340);
	}

	/** Copier la maison en cerisier, avec un bloc de diamant ajoute, puis la faire refaire ailleurs ; et les deux cartes. */
	private static void plans(int t) {
		cmds(t, "gamemode creative @a", "tp @a 0 60 -9 180 0", "setblock -25 60 19 minecraft:diamond_block", "setblock -25 61 19 minecraft:lantern");
		photo(t + 60, "w01_mini_carte");
		PLAN.put(t + 65, () -> Minecraft.getInstance().displayGuiScreen(new net.mcreator.lemopemod.carte.client.CarteScreen()));
		photo(t + 95, "w02_grande_carte");
		PLAN.put(t + 100, () -> VillageReseau.ouvrir(HOTEL));
		vue(t + 120, v -> {
			v.regarder(-20, 24, 40, 215, 45);
			v.commencerCopie();
			v.coin(new BlockPos(-25, 59, 19));
			v.coin(new BlockPos(-15, 59, 29));
			v.nommer("Chez moi");
		});
		photo(t + 140, "w03_copie");
		vue(t + 145, VueScreen::enregistrer);
		vue(t + 165, v -> {
			v.regarder(0, -15, 40, 180, 55);
			v.choisirPlan(0);
			v.viser(new BlockPos(0, 59, -15), 0);
		});
		photo(t + 185, "w04_plan_fantome");
		vue(t + 190, v -> {
			if (!v.poser())
				EssaiVisuel.log("ERREUR : plan du joueur refuse");
		});
		cmds(t + 192, "gamemode survival @a", "clear @a", "replaceitem entity @a inventory.0 minecraft:diamond_block 5");
		PLAN.put(t + 200, () -> VillageReseau.demander(VillageReseau.DEPOSER, new CompoundNBT()));
		photo(t + 215, "w05_materiaux_exacts");
		PLAN.put(t + 218, () -> EssaiVisuel.log("sac apres depot du plan : " + Minecraft.getInstance().player.inventory.getStackInSlot(9) + " (attendu : 4 blocs de diamant)"));
		cmds(t + 220, "gamemode creative @a");
		PLAN.put(t + 230, () -> VillageReseau.demander(VillageReseau.DEPOSER, new CompoundNBT()));
		photo(t + 420, "w06_plan_monte");
		photo(t + 1000, "w07_plan_fini");
		PLAN.put(t + 1005, EssaiVillage::etat);
		cmds(t + 1006, "gamemode survival @a", "clear @a");
		PLAN.put(t + 1010, () -> VillageReseau.demander(VillageReseau.REPRENDRE, new CompoundNBT()));
		PLAN.put(t + 1025, () -> {
			StringBuilder sb = new StringBuilder("repris :");
			for (net.minecraft.item.ItemStack i : Minecraft.getInstance().player.inventory.mainInventory)
				if (!i.isEmpty())
					sb.append(" ").append(i);
			EssaiVisuel.log(sb.toString());
		});
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		IntegratedServer s = mc.getIntegratedServer();
		if (mc.player == null || mc.world == null || s == null)
			return;
		if (++tic == 0)
			preparer();
		mc.gameSettings.hideGUI = false;
		Runnable r = PLAN.get(tic);
		if (r != null) {
			r.run();
		}
		if (fin == 0 && tic > 1340 && tic % 100 == 0) {
			if (tic % 2000 == 0)
				etat();
			boolean tout = true;
			for (Territoires.Cite c : Territoires.cites(s))
				for (Chantier ch : new java.util.ArrayList<>(c.chantiers))
					tout &= ch.fini;
			if (tout || tic > 9000) {
				EssaiVisuel.log(poses + " batiments poses, " + (tout ? "tous finis" : "ERREUR : pas tous finis") + " au tic " + tic);
				fin = tic + 20;
				visite(fin);
			}
		}
		if (fin > 0 && tic == fin + 1380) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
