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
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Modele;
import net.mcreator.lemopemod.village.Metier;
import net.mcreator.lemopemod.village.Habitants;
import net.mcreator.lemopemod.village.Habitant;
import net.mcreator.lemopemod.village.Chantiers;
import net.mcreator.lemopemod.village.Chantier;
import net.mcreator.lemopemod.village.Bois;
import net.mcreator.lemopemod.village.Batiment;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.guilde.Territoires;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.TreeMap;
import java.util.Map;

/** Essai visuel (sorts=habitants) : une cite finie d'un coup, une journee de ses habitants, puis tous les batiments passent au niveau 2. */
@OnlyIn(Dist.CLIENT)
public final class EssaiHabitants {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	/** Essai « niveaux » : la meme cite, puis tous les batiments passent aux niveaux 3, 4 et 5. */
	public static boolean niveaux;
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1;

	private EssaiHabitants() {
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

	private static void gens(int t, String quand) {
		cite(t, (w, c) -> {
			EssaiVisuel.log(quand + " : " + c.habitants.size() + " habitants, " + Habitants.lits(w, c).size() + " lits, heure " + w.getDayTime() % 24000);
			for (Habitant h : c.habitants)
				EssaiVisuel.log("  " + h.nom + " (" + h.caractere.titre + ") " + h.activite.titre + ", ventre " + (int) h.faim + ", moral " + (int) h.moral + ", lit " + h.maison + "/" + h.lit
						+ ", en " + h.pos + (w.getEntityByUuid(h.corps) == null ? " SANS CORPS" : ""));
		});
	}

	private static Chantier trouver(Territoires.Cite c, Batiment b) {
		for (Chantier ch : c.chantiers)
			if (ch.bat == b)
				return ch;
		return null;
	}

	/** Tout ce que contiennent les coffres et le sol de l'entrepot. */
	private static String compter(ServerWorld w, Chantier ch) {
		int pain = 0, diamant = 0, terre = 0, parTerre = 0;
		for (int cx = ch.coin.getX() - 1 >> 4; cx <= ch.coin.getX() + ch.largeur() >> 4; cx++)
			for (int cz = ch.coin.getZ() - 1 >> 4; cz <= ch.coin.getZ() + ch.profondeur() >> 4; cz++)
				for (TileEntity te : w.getChunk(cx, cz).getTileEntityMap().values())
					if (te instanceof net.minecraft.inventory.IInventory && ch.couvre(te.getPos().getX(), te.getPos().getZ()))
						for (int i = 0; i < ((net.minecraft.inventory.IInventory) te).getSizeInventory(); i++) {
							ItemStack s = ((net.minecraft.inventory.IInventory) te).getStackInSlot(i);
							pain += s.getItem() == Items.BREAD ? s.getCount() : 0;
							diamant += s.getItem() == Items.DIAMOND ? s.getCount() : 0;
							terre += s.getItem() == Items.BREAD || s.getItem() == Items.DIAMOND ? 0 : s.getCount();
						}
		for (ItemEntity e : w.getEntitiesWithinAABB(ItemEntity.class, new AxisAlignedBB(ch.coin).grow(30)))
			parTerre += e.getItem().getCount();
		return pain + " pains, " + diamant + " diamants, " + terre + " autres dans les coffres, " + parTerre + " objets par terre";
	}

	private static void preparer() {
		cmds(5, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule doWeatherCycle false", "time set 1000",
				"weather clear", "gamemode creative @a", "tp @a 4 60 14 180 10");
		cmds(30, "fill -46 55 -46 0 58 0 minecraft:dirt", "fill 1 55 -46 46 58 0 minecraft:dirt", "fill -46 55 1 0 58 46 minecraft:dirt", "fill 1 55 1 46 58 46 minecraft:dirt",
				"fill -46 59 -46 46 59 46 minecraft:grass_block", "fill -46 60 -46 0 70 0 minecraft:air", "fill 1 60 -46 46 70 0 minecraft:air", "fill -46 60 1 0 70 46 minecraft:air",
				"fill 1 60 1 46 70 46 minecraft:air", "fill 14 56 18 34 59 34 minecraft:water", "setblock 0 60 0 lemopemodv2:hotel_de_ville");
		cmds(60, "tp @a 4 60 14 180 10", "execute as @a run guilde cite 0 60 0");
		a(85, () -> VillageReseau.ouvrir(HOTEL));
		cite(100, (w, c) -> c.niveau = 2);
		poser(120, Batiment.HOTEL_DE_VILLE, 0, 0, 2);
		vue(125, v -> v.bois(Bois.CHENE, Bois.EPICEA));
		poser(130, Batiment.MAISON_A, -20, 8, 1);
		poser(136, Batiment.MAISON_B, -20, 24, 1);
		poser(142, Batiment.BUILDER, -20, -8, 1);
		poser(148, Batiment.FERMIER, -20, -26, 1);
		poser(154, Batiment.ENTREPOT, 24, -8, 3);
		poser(160, Batiment.BUCHERON, 0, -28, 2);
		poser(166, Batiment.ELEVEUR, 25, -26, 2);
		poser(172, Batiment.MINEUR, 0, 26, 0);
		poser(178, Batiment.GARDE, 28, 5, 3);
		poser(184, Batiment.PECHEUR, 23, 20, 0);
		cmds(200, "execute as @a run guilde batir");
		cite(215, (w, c) -> {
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
							((ChestTileEntity) te).setInventorySlotContents(5, new ItemStack(Items.DIAMOND, 7));
							n++;
						}
			EssaiVisuel.log(n + " coffres remplis ; " + compter(w, e));
		});
		vue(230, v -> v.voirHabitants(true));
		photo(250, "h01_personne");
		// les arrivees, l'une apres l'autre
		for (int i = 0; i < 4; i++)
			cite(260 + i * 60, (w, c) -> c.prochain = 0);
		photo(330, "h02_arrivent");
		gens(520, "arrivees");
		vue(525, v -> v.regarder(0, 0, 34, 200, 50));
		photo(700, "h03_vue");
		gens(705, "un peu plus tard");
		a(710, () -> Minecraft.getInstance().displayGuiScreen(null));
		// le premier de pres, puis un repas
		cmds(712, "gamemode spectator @a", "execute at @e[type=lemopemodv2:habitant,limit=1] run tp @a ~2.5 ~1 ~2.5 135 15");
		photo(740, "h04_portrait");
		cite(745, (w, c) -> c.habitants.forEach(h -> h.faim = 35));
		cmds(746, "tp @a 14 63 -8 -90 20");
		photo(900, "h05_repas");
		photo(1050, "h06_repas");
		gens(1300, "apres le repas");
		cite(1305, (w, c) -> EssaiVisuel.log("entrepot : " + compter(w, trouver(c, Batiment.ENTREPOT))));
		// un zombie : ils fuient, puis la nuit
		cmds(1310, "execute at @e[type=lemopemodv2:habitant,limit=1] run summon minecraft:zombie ~4 ~ ~ {NoAI:1b,PersistenceRequired:1b,ArmorItems:[{},{},{},{id:\"minecraft:leather_helmet\",Count:1b}]}");
		gens(1360, "zombie");
		cmds(1370, "kill @e[type=minecraft:zombie]", "time set 13900", "tp @a -9 62 8 90 15");
		photo(1400, "h07_soir");
		gens(2300, "nuit");
		cmds(2305, "effect give @a minecraft:night_vision 999 0 true", "execute at @e[type=lemopemodv2:habitant,limit=1] run tp @a ~2 ~0.5 ~ 90 25");
		photo(2340, "h08_dort");
		cmds(2350, "time set 24500", "effect clear @a");
		gens(2500, "matin");
		// le niveau 2
		a(2505, () -> VillageReseau.ouvrir(HOTEL));
		vue(2530, v -> {
			v.regarder(-20, 8, 30, 215, 45);
			v.toucher(Batiment.MAISON_A);
		});
		photo(2560, "h09_ameliorer");
		vue(2562, v -> v.toucher(Batiment.HOTEL_DE_VILLE));
		photo(2590, "h10_ameliorer_hotel");
		cite(2595, (w, c) -> {
			// un bloc pose par le joueur dans la maison, que le niveau 2 recouvre peut-etre
			for (Chantier ch : c.chantiers) {
				BlockPos m = ch.coin.add(ch.largeur() / 2, 4, ch.profondeur() / 2);
				if (ch.bat == Batiment.MAISON_A && w.isAirBlock(m))
					w.setBlockState(m, Blocks.DIAMOND_BLOCK.getDefaultState());
			}
		});
		cmds(2596, "gamemode creative @a");
		a(2600, () -> Territoires.cites(Minecraft.getInstance().getIntegratedServer()).forEach(c -> c.chantiers.forEach(ch -> {
			if (ch.bat.niveaux() < n)
				return;
			CompoundNBT n = new CompoundNBT();
			n.putInt("id", ch.id);
			VillageReseau.demander(VillageReseau.AMELIORER, n);
		})));
		photo(2620, "h11_materiaux");
		a(2622, () -> VillageReseau.demander(VillageReseau.DEPOSER, new CompoundNBT()));
		vue(2624, v -> {
			v.choisir(null);
			v.regarder(0, 0, 45, 200, 45);
		});
		photo(2750, "h12_travaux");
		photo(3000, "h13_travaux");
		gens(3005, "pendant les travaux");
		cmds(3010, "execute as @a run guilde batir");
		cite(3050, (w, c) -> {
			for (Chantier ch : c.chantiers) {
				EssaiVisuel.log("niveau " + ch.niveau + " " + ch.bat.id + (ch.fini ? " fini" : " ERREUR : " + ch.etape + "/" + ch.total()) + ", differences avec le plan : " + Chantiers.differences(w, ch));
			}
			EssaiVisuel.log("entrepot niveau 2 : " + compter(w, trouver(c, Batiment.ENTREPOT)));
		});
		photo(3070, "h14_niveau2");
		vue(3075, v -> v.regarder(0, 0, 75, 200, 50));
		photo(3100, "h15_niveau2_loin");
		if (niveaux) {
			for (int n = 3; n <= Batiment.NIVEAUX; n++)
				niveau(n, 3110 + (n - 3) * 400);
			return;
		}
		a(3105, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(3107, "tp @a 0 64 16 180 5");
		photo(3140, "h16_hotel");
		cmds(3145, "tp @a -8 63 16 90 10");
		photo(3175, "h17_maisons");
		cmds(3180, "tp @a 10 64 -8 -90 10");
		photo(3210, "h18_entrepot");
		cmds(3215, "tp @a 8 66 10 -45 15");
		photo(3245, "h19_pecheur");
		cmds(3250, "tp @a 0 64 12 0 5");
		photo(3280, "h20_mineur");
		cmds(3285, "tp @a -4 66 -14 150 10");
		photo(3315, "h21_nord");
		gens(3320, "a la fin");
	}

	private static void niveau(int n, int t) {
		cite(t, (w, c) -> c.niveau = n);
		a(t + 5, () -> Territoires.cites(Minecraft.getInstance().getIntegratedServer()).forEach(c -> c.chantiers.forEach(ch -> {
			if (ch.bat.niveaux() < n)
				return;
			CompoundNBT x = new CompoundNBT();
			x.putInt("id", ch.id);
			VillageReseau.demander(VillageReseau.AMELIORER, x);
			int[] prix = Modele.agrandir(ch.bat, n).restes[0];
			EssaiVisuel.log("prix du niveau " + n + " " + ch.bat.id + " : bois " + prix[0] / 8 + " buches, pierre " + prix[1] / 2 + ", verre " + prix[2] / 2 + ", laine " + prix[3] / 2 + ", autres "
					+ Modele.agrandir(ch.bat, n).speciaux(0));
		})));
		cmds(t + 30, "execute as @a run guilde batir");
		cite(t + 100, (w, c) -> {
			for (Chantier ch : c.chantiers)
				EssaiVisuel.log("niveau " + ch.niveau + " " + ch.bat.id + (ch.fini && ch.niveau == n ? " fini" : " ERREUR : " + ch.etape + "/" + ch.total()) + ", differences avec le plan : " + Chantiers.differences(w, ch)
						+ ", postes " + Metier.places(ch));
			EssaiVisuel.log("entrepot niveau " + n + " : " + compter(w, trouver(c, Batiment.ENTREPOT)) + " ; " + Habitants.lits(w, c).size() + " lits");
		});
		vue(t + 105, v -> v.regarder(0, 0, 60, 200, 42));
		photo(t + 140, "n" + n + "a_cite");
		vue(t + 142, v -> {
			v.regarder(-20, 8, 34, 215, 40);
			v.toucher(Batiment.MAISON_A);
		});
		photo(t + 175, "n" + n + "b_panneau");
		a(t + 178, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(t + 180, "gamemode spectator @a", "tp @a 0 66 -22 0 -5");
		photo(t + 215, "n" + n + "c_hotel");
		cmds(t + 217, "tp @a 0 62 6 180 5");
		photo(t + 250, "n" + n + "d_salle");
		cmds(t + 252, "tp @a -36 80 -34 -45 20");
		photo(t + 290, "n" + n + "e_ville");
		gens(t + 292, "niveau " + n);
		cmds(t + 294, "gamemode creative @a", "tp @a 4 60 14 180 10");
		a(t + 330, () -> VillageReseau.ouvrir(HOTEL));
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
		if (tic == (niveaux ? 4320 : 3340)) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
