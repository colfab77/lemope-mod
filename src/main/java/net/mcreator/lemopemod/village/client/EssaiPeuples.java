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
import net.mcreator.lemopemod.village.Route;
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

/** Essai visuel (sorts=peuples) : une cite pleine, sans lit libre : les peuples reserves a un batiment doivent venir quand meme, et y travailler. */
@OnlyIn(Dist.CLIENT)
public final class EssaiPeuples {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1;

	private EssaiPeuples() {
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
				EssaiVisuel.log("  " + h.nom + " [" + h.peuple + "] poste " + h.poste + ", maison " + h.maison + ", " + h.activite.titre + " : " + h.fait + ", faim " + h.faim);
		});
	}

	private static void suivre(int t) {
		cite(t, (w, c) -> {
			for (Habitant h : c.habitants)
				if (h.peuple.equals("arachne") && w.getEntityByUuid(h.corps) != null) {
					EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "execute at " + h.corps + " run tp @a ~-2.6 ~1.4 ~2.2 -130 22");
					return;
				}
			EssaiVisuel.log("pas d'Arachne visible");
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
		for (int i = 0; i < 3; i++) // un serveur lent rate parfois la premiere demande
			a(99 + i * 9, () -> {
				if (!(Minecraft.getInstance().currentScreen instanceof VueScreen))
					VillageReseau.ouvrir(HOTEL);
			});
		cite(100, (w, c) -> c.niveau = 2);
		poser(120, Batiment.HOTEL_DE_VILLE, 0, 0, 2);
		vue(125, v -> v.bois(Bois.CHENE, Bois.EPICEA));
		poser(130, Batiment.MAISON_A, -20, 8, 1);
		cmds(215, "execute as @a run guilde batir");
		for (int i = 0; i < 12; i++) // tous les lits se remplissent
			cite(240 + i * 21, (w, c) -> c.prochain = Math.min(c.prochain, 0));
		etat(500, "maison pleine");
		poser(505, Batiment.RELAIS, 6, 26, 0);
		poser(511, Batiment.BIBLIOTHEQUE, 26, -8, 0);
		poser(517, Batiment.LABORATOIRE, 27, 26, 0);
		poser(523, Batiment.FUMOIR, -20, -14, 0);
		poser(529, Batiment.FILATURE, 0, -28, 0);
		cmds(540, "execute as @a run guilde batir");
		vue(550, v -> v.closeScreen());
		for (int i = 0; i < 16; i++) // seulement plus vite : la regle, elle, reste la meme
			cite(560 + i * 60, (w, c) -> c.prochain = Math.min(c.prochain, 100));
		cmds(570, "gamemode spectator @a", "tp @a 4 85 34 180 60");
		etat(1550, "les batiments sont finis");
		photo(1560, "q01_cite");
		a(1570, () -> VillageReseau.ouvrir(HOTEL));
		photo(1600, "q02_vue");
		vue(1605, v -> v.closeScreen());
		for (int i = 0; i < 4; i++) { // quatre nuits sans lit : personne ne doit partir
			cmds(1700 + i * 300, "time set " + (i + 1) * 24000);
			cmds(1850 + i * 300, "time set " + ((i + 1) * 24000 + 15000));
			etat(1900 + i * 300, "nuit " + (i + 1));
		}
		cmds(2950, "time set 121000");
		etat(3150, "le matin du cinquieme jour");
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
		if (tic == 3200) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
