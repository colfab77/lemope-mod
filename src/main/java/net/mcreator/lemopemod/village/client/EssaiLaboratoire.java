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

/** Essai visuel (sorts=laboratoire) : le Laboratoire du lotus, ses commandes, l'engrais sur un champ, les bassins, et le niveau 2. */
@OnlyIn(Dist.CLIENT)
public final class EssaiLaboratoire {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1;

	private EssaiLaboratoire() {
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
				if (h.peuple.equals("tortue_verte"))
					EssaiVisuel.log("  " + h.nom + " poste " + h.poste + " " + h.activite.titre + " : " + h.fait + ", porte " + h.sac);
			CompoundNBT n = new CompoundNBT();
			c.registre.ecrire(n);
			EssaiVisuel.log("  labo " + n.getCompound("laboratoire"));
			for (Batiment b : new Batiment[]{Batiment.ENTREPOT, Batiment.LABORATOIRE})
				for (boolean x : new boolean[]{false, true}) {
					StringBuilder l = new StringBuilder();
					for (IInventory k : coffres(w, trouver(c, b), x))
						for (int i = 0; i < k.getSizeInventory(); i++)
							if (!k.getStackInSlot(i).isEmpty())
								l.append(k.getStackInSlot(i)).append(", ");
					if (l.length() > 0)
						EssaiVisuel.log("  " + b.id + (x ? " tonneaux : " : " coffres : ") + l);
				}
			EssaiVisuel.log("  soucis " + c.registre.soucis.keySet());
		});
	}

	private static void suivre(int t) {
		cite(t, (w, c) -> {
			for (Habitant h : c.habitants)
				if (h.peuple.equals("tortue_verte") && w.getEntityByUuid(h.corps) != null) {
					EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "execute at " + h.corps + " run tp @a ~-2.6 ~1.4 ~2.2 -130 22");
					return;
				}
			EssaiVisuel.log("pas de Tortue visible");
		});
	}

	private static void preparer() {
		cmds(5, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule doWeatherCycle false", "time set 1000",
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
		poser(142, Batiment.LABORATOIRE, 6, 26, 0);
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
			IInventory e = coffres(w, trouver(c, Batiment.ENTREPOT), false).get(0);
			ItemStack[] l = {new ItemStack(Items.GLASS_BOTTLE, 64), new ItemStack(Items.GLISTERING_MELON_SLICE, 8), new ItemStack(Items.GOLDEN_CARROT, 4), new ItemStack(Items.BONE_MEAL, 64), new ItemStack(Items.WHEAT_SEEDS, 64),
					new ItemStack(Items.BREAD, 64), new ItemStack(Items.WHEAT_SEEDS, 64),
					new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation("lemopemodv2", "compost_verdoyant")), 16)};
			for (int i = 0; i < l.length; i++)
				e.setInventorySlotContents(i, l[i]);
			// un champ de ble et d'avoine
			net.mcreator.lemopemod.village.Zone z = new net.mcreator.lemopemod.village.Zone();
			z.id = 1;
			z.x0 = 24;
			z.z0 = 24;
			z.x1 = 30;
			z.z1 = 30;
			z.y = 59;
			c.registre.zones.add(z);
			for (int x = 24; x <= 30; x++)
				for (int k = 24; k <= 30; k++) {
					w.setBlockState(new BlockPos(x, 59, k), net.minecraft.block.Blocks.FARMLAND.getDefaultState().with(net.minecraft.block.FarmlandBlock.MOISTURE, 7));
					w.setBlockState(new BlockPos(x, 60, k), x < 28 ? net.minecraft.block.Blocks.WHEAT.getDefaultState() : net.mcreator.lemopemod.agriculture.Espece.AVOINE.bloc().getDefaultState());
				}
		});
		vue(340, v -> v.choisir(Batiment.LABORATOIRE));
		photo(355, "a01_carte");
		vue(357, v -> v.choisir(null));
		a(360, () -> LaboratoireScreen.demander("ouvrir", 0));
		photo(375, "a02_fenetre");
		a(380, () -> LaboratoireScreen.demander("voulu", 0));
		a(382, () -> LaboratoireScreen.demander("voulu", 1));
		a(384, () -> LaboratoireScreen.demander("voulu", 6));
		a(386, () -> LaboratoireScreen.demander("voulu", 7));
		a(388, () -> LaboratoireScreen.demander("voulu", 7));
		a(390, () -> LaboratoireScreen.demander("epandre", 0));
		photo(405, "a03_commandes");
		a(410, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(450, "gamemode spectator @a", "tp @a 20 68 9 40 20");
		photo(480, "a04_laboratoire");
		cmds(485, "tp @a 6.5 62.6 23.5 0 25");
		photo(510, "a05_dedans");
		for (int i = 0; i < 6; i++) {
			suivre(560 + i * 250);
			photo(566 + i * 250, "a1" + i + "_tortue");
		}
		etat(2300, "les potions");
		// les bassins soignent un joueur blesse
		cmds(2310, "gamemode survival @a", "tp @a 6 60 17 0 20", "effect give @a minecraft:instant_damage 1 1");
		a(2330, () -> EssaiVisuel.log("blesse : " + Minecraft.getInstance().player.getHealth()));
		photo(2335, "a20_bassins");
		a(2600, () -> EssaiVisuel.log("aux bassins : " + Minecraft.getInstance().player.getHealth()));
		cmds(2610, "gamemode spectator @a", "tp @a 27 64 21 0 45");
		photo(2640, "a21_champ");
		for (int i = 0; i < 3; i++) {
			suivre(2700 + i * 500);
			photo(2706 + i * 500, "a3" + i + "_tortue");
		}
		etat(4300, "l'engrais et les graines");
		cmds(4305, "tp @a 27 64 21 0 45");
		photo(4335, "a34_champ");
		a(4340, () -> LaboratoireScreen.demander("ouvrir", 0));
		photo(4360, "a35_fenetre");
		a(4365, () -> Minecraft.getInstance().displayGuiScreen(null));
		// niveau 2
		cmds(4370, "gamemode spectator @a", "time set 25000");
		cite(4375, (w, c) -> {
			for (Chantier ch : c.chantiers)
				if (ch.bat == Batiment.LABORATOIRE)
					VillageReseau.demander(VillageReseau.AMELIORER, numero(ch.id));
		});
		a(4397, () -> VillageReseau.ouvrir(HOTEL));
		poser(4402, Batiment.MAISON_A, -20, -26, 1);
		cmds(4410, "execute as @a run guilde batir");
		vue(4420, v -> v.closeScreen());
		for (int i = 0; i < 4; i++)
			cite(4435 + i * 21, (w, c) -> c.prochain = 0);
		cmds(4525, "tp @a 26 75 6 42 20");
		photo(4555, "a40_niveau2");
		cmds(4560, "tp @a 6.5 68.5 23.5 0 25");
		photo(4585, "a41_etage");
		cmds(4590, "tp @a 6.5 62.4 23.5 0 20");
		photo(4615, "a42_dedans");
		a(4620, () -> LaboratoireScreen.demander("ouvrir", 0));
		a(4630, () -> LaboratoireScreen.demander("voulu", 5));
		photo(4645, "a43_fenetre");
		a(4650, () -> Minecraft.getInstance().displayGuiScreen(null));
		photo(5100, "a44_dedans");
		etat(6400, "niveau 2, a deux");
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
