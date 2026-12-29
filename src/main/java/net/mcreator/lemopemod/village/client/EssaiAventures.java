package net.mcreator.lemopemod.village.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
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
import net.mcreator.lemopemod.village.Mission;
import net.mcreator.lemopemod.village.Batiment;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.guilde.Territoires;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.TreeMap;
import java.util.Map;
import java.util.List;

/** Essai visuel (sorts=aventures) : la taverne, ses voyageurs, la maison de guilde et une mission. */
@OnlyIn(Dist.CLIENT)
public final class EssaiAventures {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1;

	private EssaiAventures() {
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

	private static void coffre(int t, Batiment b, ItemStack... l) {
		cite(t, (w, c) -> {
			Chantier e = trouver(c, b);
			for (TileEntity te : new java.util.ArrayList<>(w.loadedTileEntityList))
				if (e != null && te instanceof ChestTileEntity && e.couvre(te.getPos().getX(), te.getPos().getZ())) {
					for (int i = 0; i < l.length; i++)
						((ChestTileEntity) te).setInventorySlotContents(i, l[i].copy());
					return;
				}
			EssaiVisuel.log("ERREUR : pas de coffre dans " + b.id);
		});
	}

	private static void personne(ServerWorld w, Habitant h) {
		EssaiVisuel.log("  " + h.nom + " [" + h.peuple + "] poste " + h.poste + " maison " + h.maison + " " + h.activite.titre + " : " + h.fait + ", porte " + h.sac + ", moral " + (int) h.moral + ", faim " + (int) h.faim + ", soiree "
				+ h.soiree + ", en " + h.pos + ", corps " + (w.getEntityByUuid(h.corps) != null)
				+ (h.aventure == null ? "" : ", " + h.aventure.classe + " niv " + h.aventure.niveau + " xp " + h.aventure.xp + " mission " + h.aventure.mission + " arme " + h.aventure.arme + " armure " + h.aventure.armure));
	}

	private static void etat(int t, String quand) {
		cite(t, (w, c) -> {
			EssaiVisuel.log("== " + quand + ", jour " + (w.getDayTime() + 1000) / 24000 + " heure " + w.getDayTime() % 24000 + ", tresor " + c.registre.eco.tresor + ", reputation " + c.registre.aventures.reputation);
			for (Habitant h : c.habitants)
				personne(w, h);
			EssaiVisuel.log("  voyageurs :");
			for (Habitant h : c.registre.aventures.voyageurs)
				personne(w, h);
			for (Mission m : c.registre.aventures.offres)
				EssaiVisuel.log("  offre " + m.id + " " + m.rang() + " " + m.titre + " a " + m.lieu + ", chances " + m.chance(c.habitants.stream().filter(h -> h.aventure != null).collect(java.util.stream.Collectors.toList())));
			for (Batiment b : new Batiment[]{Batiment.TAVERNE, Batiment.GUILDE}) {
				Chantier e = trouver(c, b);
				StringBuilder l = new StringBuilder();
				for (TileEntity te : new java.util.ArrayList<>(w.loadedTileEntityList))
					if (te instanceof net.minecraft.inventory.IInventory && e != null && e.couvre(te.getPos().getX(), te.getPos().getZ()))
						for (int i = 0; i < ((net.minecraft.inventory.IInventory) te).getSizeInventory(); i++)
							if (!((net.minecraft.inventory.IInventory) te).getStackInSlot(i).isEmpty())
								l.append(((net.minecraft.inventory.IInventory) te).getStackInSlot(i)).append(", ");
				EssaiVisuel.log("  " + b.id + " : " + l);
			}
			EssaiVisuel.log("  soucis " + c.registre.soucis.keySet() + ", conseil : " + c.registre.conseil);
		});
	}

	private static void ecran(int t, Consumer<AventuresScreen> f) {
		a(t, () -> {
			if (Minecraft.getInstance().currentScreen instanceof AventuresScreen)
				f.accept((AventuresScreen) Minecraft.getInstance().currentScreen);
			else
				EssaiVisuel.log("ERREUR : pas de fenetre des aventures");
		});
	}

	/** Une vue de l'interieur : au milieu du batiment, tournee vers le fond. */
	private static void dedans(int t, Batiment b) {
		cite(t, (w, c) -> {
			Chantier e = trouver(c, b);
			if (e != null) {
				BlockPos p = e.devant();
				double mx = e.coin.getX() + e.largeur() / 2.0, mz = e.coin.getZ() + e.profondeur() / 2.0;
				double x = p.getX() + 0.5 + (mx - p.getX()) * 0.62, z = p.getZ() + 0.5 + (mz - p.getZ()) * 0.62;
				EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f facing %.1f %.1f %.1f", x, HOTEL.getY() + 1.2, z, mx + (mx - x), HOTEL.getY() + 1.0, mz + (mz - z)));
			}
		});
	}

	private static void preparer() {
		a(3, () -> EssaiVisuel.log("butin inconnu : " + Mission.Type.absents()));
		cmds(5, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doDaylightCycle true", "gamerule doMobSpawning false", "gamerule doWeatherCycle false", "time set 1000",
				"weather clear", "gamemode creative @a", "tp @a 4 60 14 180 10");
		cmds(30, "fill -46 55 -46 0 58 0 minecraft:dirt", "fill 1 55 -46 46 58 0 minecraft:dirt", "fill -46 55 1 0 58 46 minecraft:dirt", "fill 1 55 1 46 58 46 minecraft:dirt",
				"fill -46 59 -46 46 59 46 minecraft:grass_block", "fill -46 60 -46 0 70 0 minecraft:air", "fill 1 60 -46 46 70 0 minecraft:air", "fill -46 60 1 0 70 46 minecraft:air",
				"fill 1 60 1 46 70 46 minecraft:air", "setblock 0 60 0 lemopemodv2:hotel_de_ville");
		cmds(60, "tp @a 4 60 14 180 10", "execute as @a run guilde cite 0 60 0");
		a(85, () -> VillageReseau.ouvrir(HOTEL));
		cite(100, (w, c) -> c.niveau = 3);
		poser(120, Batiment.HOTEL_DE_VILLE, 0, 0, 2);
		vue(125, v -> v.bois(Bois.CHENE, Bois.EPICEA));
		poser(130, Batiment.MAISON_A, -20, 4, 1);
		poser(136, Batiment.TAVERNE, -18, 24, 0);
		poser(142, Batiment.GUILDE, 8, 26, 0);
		poser(148, Batiment.ENTREPOT, 27, 2, 3);
		cmds(215, "execute as @a run guilde batir");
		cite(230, (w, c) -> {
			for (Chantier ch : c.chantiers)
				if (!ch.fini)
					EssaiVisuel.log("ERREUR : pas fini " + ch.bat.id + " " + ch.etape + "/" + ch.total());
			c.registre.eco.tresor = 500;
		});
		for (int i = 0; i < 2; i++)
			cite(240 + i * 21, (w, c) -> c.prochain = 0);
		cite(290, (w, c) -> { // l'un tient la taverne, l'autre l'entrepot
			Habitant h = c.habitants.get(0);
			h.voulu = trouver(c, Batiment.TAVERNE).id;
		});
		cmds(299, "execute as @a run gamemode spectator @a");
		coffre(300, Batiment.ENTREPOT, new ItemStack(Items.BREAD, 40), new ItemStack(Items.BEEF, 32), new ItemStack(Items.POTATO, 32), new ItemStack(Items.APPLE, 20), new ItemStack(Items.IRON_INGOT, 12));
		coffre(301, Batiment.GUILDE, new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.STONE_SWORD));
		vue(330, v -> v.choisir(Batiment.TAVERNE));
		photo(345, "a01_carte");
		vue(350, v -> v.choisir(Batiment.GUILDE));
		photo(365, "a02_carte");
		vue(368, v -> v.choisir(null));
		a(370, () -> Minecraft.getInstance().displayGuiScreen(null));
		for (int i = 0; i < 3; i++)
			cite(400 + i * 30, (w, c) -> {
				if (c.registre.aventures.arriver(w, c, trouver(c, Batiment.TAVERNE)) == null)
					EssaiVisuel.log("ERREUR : pas de voyageur");
			});
		cmds(480, "gamemode spectator @a", "tp @a -4 68 6 40 25");
		photo(510, "a03_taverne");
		cmds(515, "tp @a 24 69 44 140 25");
		photo(540, "a04_guilde");
		dedans(545, Batiment.GUILDE);
		photo(575, "a05_guilde_dedans");
		a(600, () -> AventuresScreen.demander("ouvrir", 0, 0));
		photo(615, "a06_voyageurs");
		etat(620, "voyageurs");
		for (int i = 0; i < 2; i++)
			cite(630 + i * 20, (w, c) -> {
				int id = c.registre.aventures.voyageurs.get(0).id;
				Minecraft.getInstance().execute(() -> AventuresScreen.demander("engager", id, 0));
			});
		photo(685, "a07_engages");
		ecran(690, e -> e.essai(1, 0));
		photo(700, "a08_equipe");
		ecran(705, e -> e.essai(2, 2));
		photo(715, "a09_missions");
		a(720, () -> Minecraft.getInstance().displayGuiScreen(null));
		etat(1600, "a l'entrainement");
		for (int i = 0; i < 3; i++) {
			suivre(1605 + i * 200);
			photo(1625 + i * 200, "a1" + i + "_entrainement");
		}
		cmds(2300, "time set 9300");
		dedans(2900, Batiment.TAVERNE);
		photo(2930, "a20_soir");
		etat(2935, "soir");
		dedans(4100, Batiment.TAVERNE);
		photo(4130, "a21_soir");
		etat(4135, "apres le repas");
		cmds(4140, "time set 16000");
		dedans(5000, Batiment.GUILDE);
		photo(5030, "a22_nuit");
		etat(5035, "nuit");
		cmds(5040, "time set 24500");
		etat(5700, "matin");
		a(5705, () -> AventuresScreen.demander("ouvrir", 0, 2));
		ecran(5720, e -> e.essai(2, 2));
		photo(5730, "a30_choix");
		cite(5735, (w, c) -> {
			CompoundNBT t = new CompoundNBT();
			t.putString("op", "partir");
			t.putInt("n", c.registre.aventures.offres.get(0).id);
			t.putIntArray("equipe", c.habitants.stream().filter(h -> h.aventure != null).mapToInt(h -> h.id).toArray());
			Minecraft.getInstance().execute(() -> VillageReseau.demander(VillageReseau.AVENTURE, t));
		});
		photo(5760, "a31_parti");
		a(5765, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(5768, "tp @a 8 66 6 0 25");
		photo(5850, "a32_depart");
		etat(6900, "en mission");
		cite(6905, (w, c) -> {
			for (Mission m : c.registre.aventures.encours)
				m.fin = 0;
		});
		etat(6950, "retour");
		a(6955, () -> AventuresScreen.demander("ouvrir", 0, 3));
		photo(6975, "a40_rapport");
		cite(6980, (w, c) -> { // une mission dure, faite a deux
			for (Mission m : c.registre.aventures.offres)
				m.difficulte = 3;
			CompoundNBT t = new CompoundNBT();
			t.putString("op", "partir");
			t.putInt("n", c.registre.aventures.offres.get(0).id);
			for (Habitant h : c.habitants)
				if (h.aventure != null)
					h.aventure.repos = 0;
			t.putIntArray("equipe", c.habitants.stream().filter(h -> h.aventure != null).mapToInt(h -> h.id).toArray());
			Minecraft.getInstance().execute(() -> VillageReseau.demander(VillageReseau.AVENTURE, t));
		});
		cite(7060, (w, c) -> {
			for (Mission m : c.registre.aventures.encours)
				m.fin = 0;
		});
		photo(7130, "a41_rapports");
		ecran(7135, e -> e.essai(1, 0));
		photo(7145, "a42_equipe");
		etat(7150, "seconde mission");
		cite(7155, (w, c) -> { // la sauvegarde garde tout
			CompoundNBT n = new CompoundNBT(), m = new CompoundNBT();
			c.registre.ecrire(n);
			net.mcreator.lemopemod.village.Metiers.Registre r = new net.mcreator.lemopemod.village.Metiers.Registre();
			r.lire(n);
			r.ecrire(m);
			EssaiVisuel.log("sauvegarde identique : " + n.getCompound("aventures").equals(m.getCompound("aventures")));
		});
	}

	private static void suivre(int t) {
		cite(t, (w, c) -> {
			for (Habitant h : c.habitants)
				if (h.aventure != null && w.getEntityByUuid(h.corps) != null) {
					EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "execute at " + h.corps + " run tp @a ~2.5 ~1 ~2.5 135 18");
					return;
				}
			EssaiVisuel.log("pas d'aventurier visible");
		});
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
		if (tic == 7180) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
