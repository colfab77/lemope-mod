package net.mcreator.lemopemod.village.client;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.BarrelTileEntity;
import net.minecraft.inventory.container.ClickType;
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

/** Essai visuel (sorts=relais) : le Relais de poste, ses livraisons, le voyage de borne en borne, et le niveau 2. */
@OnlyIn(Dist.CLIENT)
public final class EssaiRelais {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1;

	private EssaiRelais() {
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
				if (h.peuple.equals("lievre"))
					EssaiVisuel.log("  " + h.nom + " poste " + h.poste + " " + h.activite.titre + " : " + h.fait + ", porte " + h.sac);
			CompoundNBT n = new CompoundNBT();
			c.registre.ecrire(n);
			EssaiVisuel.log("  relais " + n.getCompound("relais"));
			for (Batiment b : new Batiment[]{Batiment.ENTREPOT, Batiment.RELAIS})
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
				if (h.peuple.equals("lievre") && w.getEntityByUuid(h.corps) != null) {
					EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "execute at " + h.corps + " run tp @a ~-2.6 ~1.4 ~2.2 -130 22");
					return;
				}
			EssaiVisuel.log("pas de Lievre visible");
		});
	}

	private static ItemStack mod(String id, int n) {
		return new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", id)), n);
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
		poser(142, Batiment.RELAIS, 6, 26, 0);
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
			ItemStack[] l = {new ItemStack(Items.TORCH, 64), new ItemStack(Items.IRON_INGOT, 40), new ItemStack(Items.BREAD, 64), new ItemStack(Items.OAK_PLANKS, 64)};
			for (int i = 0; i < l.length; i++)
				e.setInventorySlotContents(i, l[i]);
		});
		vue(340, v -> v.choisir(Batiment.RELAIS));
		photo(355, "a01_carte");
		vue(357, v -> {
			v.choisir(null);
			v.closeScreen();
		});
		cmds(380, "gamemode survival @a", "setblock -8 60 18 lemopemodv2:boite_relais", "setblock 20 60 -20 lemopemodv2:boite_relais", "give @a minecraft:torch 32", "give @a minecraft:cobblestone 64",
				"give @a lemopemodv2:borne_relais 4", "give @a lemopemodv2:piece_cuivre 40", "tp @a -8 60 15 0 40");
		clic(395, new BlockPos(-8, 60, 18));
		// demander 32 torches, et poser 64 pierres a envoyer
		cases(410, 23 + 27, 0);
		cases(414, 0, 0);
		cases(418, 23 + 27, 0);
		cases(422, 23 + 28, 0, ClickType.QUICK_MOVE);
		cases(426, 23 + 27, 0, ClickType.QUICK_MOVE);
		photo(440, "a02_boite");
		boites(442, "apres le remplissage");
		a(445, () -> Minecraft.getInstance().player.closeScreen());
		cite(446, (w, c) -> {
			// l'autre boite demande du fer et du pain
			CompoundNBT n = w.getTileEntity(new BlockPos(20, 60, -20)).write(new CompoundNBT());
			net.minecraftforge.items.ItemStackHandler h = new net.minecraftforge.items.ItemStackHandler(23);
			h.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 20));
			h.setStackInSlot(1, new ItemStack(Items.BREAD, 16));
			h.setStackInSlot(9, mod("ferraille", 7));
			n.put("inv", h.serializeNBT());
			w.getTileEntity(new BlockPos(20, 60, -20)).read(w.getBlockState(new BlockPos(20, 60, -20)), n);
		});
		cmds(450, "gamemode spectator @a", "tp @a 20 68 9 40 20");
		photo(480, "a04_relais");
		cmds(485, "tp @a 6.5 62.4 23.5 0 12");
		photo(510, "a05_dedans");
		for (int i = 0; i < 8; i++) {
			suivre(560 + i * 90);
			photo(566 + i * 90, "a1" + i + "_lievre");
		}
		etat(1300, "apres les livraisons");
		boites(1301, "apres les livraisons");
		// une borne au loin, posee par le joueur
		cmds(1310, "tp @a 300 90 300 0 60", "fill 296 80 296 304 80 304 minecraft:grass_block", "fill 296 81 296 304 86 304 minecraft:air");
		cmds(1330, "gamemode survival @a", "tp @a 300 81 300 0 55");
		a(1340, () -> Minecraft.getInstance().player.inventory.currentItem = case_("borne_relais"));
		clic(1350, new BlockPos(300, 80, 302));
		photo(1356, "a20_borne");
		a(1360, () -> Minecraft.getInstance().player.inventory.currentItem = 8);
		clic(1365, new BlockPos(300, 81, 302));
		photo(1385, "a21_arrets");
		partir(1390, 0);
		ou(1420, "arrive au relais");
		photo(1430, "a22_arrive");
		a(1435, () -> borne(6, 26));
		photo(1455, "a23_retour");
		partir(1460, 1);
		ou(1490, "arrive a la borne");
		// la borne cassee disparait de la liste
		cmds(1495, "setblock 300 81 302 minecraft:air");
		etat(1500, "borne cassee");
		cmds(1505, "tp @a 6 61 14");
		// niveau 2
		cmds(1510, "gamemode spectator @a", "time set 25000");
		cite(1515, (w, c) -> {
			for (Chantier ch : c.chantiers)
				if (ch.bat == Batiment.RELAIS)
					VillageReseau.demander(VillageReseau.AMELIORER, numero(ch.id));
		});
		a(1537, () -> VillageReseau.ouvrir(HOTEL));
		poser(1542, Batiment.MAISON_A, -20, -26, 1);
		cmds(1550, "execute as @a run guilde batir");
		vue(1560, v -> v.closeScreen());
		for (int i = 0; i < 4; i++)
			cite(1575 + i * 21, (w, c) -> c.prochain = 0);
		cmds(1665, "tp @a 25 74 8 42 20");
		photo(1695, "a40_niveau2");
		cmds(1700, "tp @a 2.5 66.6 30 -130 14");
		photo(1725, "a41_etage");
		cmds(1730, "tp @a 6.5 62.4 23.5 0 12");
		photo(1755, "a42_dedans");
		cite(1760, (w, c) -> {
			for (int x : new int[]{-8, 20}) {
				BlockPos p = new BlockPos(x, 60, x < 0 ? 18 : -20);
				CompoundNBT n = w.getTileEntity(p).write(new CompoundNBT());
				net.minecraftforge.items.ItemStackHandler h = new net.minecraftforge.items.ItemStackHandler(23);
				h.setStackInSlot(0, new ItemStack(Items.OAK_PLANKS, 30));
				h.setStackInSlot(8, mod("ferraille", 9));
				n.put("inv", h.serializeNBT());
				w.getTileEntity(p).read(w.getBlockState(p), n);
			}
		});
		for (int i = 0; i < 4; i++) {
			suivre(1900 + i * 120);
			photo(1906 + i * 120, "a5" + i + "_lievre");
		}
		etat(2700, "niveau 2, a deux");
		boites(2701, "niveau 2");
	}

	private static void clic(int t, BlockPos p) {
		a(t, () -> {
			Minecraft mc = Minecraft.getInstance();
			mc.playerController.func_217292_a(mc.player, mc.world, Hand.MAIN_HAND, new BlockRayTraceResult(new Vector3d(p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5), Direction.UP, p, false));
		});
	}

	private static void cases(int t, int n, int bouton, ClickType... type) {
		a(t, () -> {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player.openContainer == mc.player.container)
				EssaiVisuel.log("ERREUR : boite fermee");
			else
				mc.playerController.windowClick(mc.player.openContainer.windowId, n, bouton, type.length > 0 ? type[0] : ClickType.PICKUP, mc.player);
		});
	}

	/** Clic sur la borne devant le relais. */
	private static void borne(int x, int z) {
		Minecraft mc = Minecraft.getInstance();
		for (BlockPos p : BlockPos.getAllInBoxMutable(new BlockPos(x - 12, 58, z - 12), new BlockPos(x + 12, 64, z + 12)))
			if (mc.world.getBlockState(p).getBlock() instanceof net.mcreator.lemopemod.village.BorneRelais) {
				mc.playerController.func_217292_a(mc.player, mc.world, Hand.MAIN_HAND, new BlockRayTraceResult(new Vector3d(p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5), Direction.UP, p.toImmutable(), false));
				return;
			}
		EssaiVisuel.log("ERREUR : pas de borne au relais");
	}

	private static void partir(int t, int i) {
		a(t, () -> {
			if (Minecraft.getInstance().currentScreen instanceof RelaisScreen)
				((RelaisScreen) Minecraft.getInstance().currentScreen).partir(i);
			else
				EssaiVisuel.log("ERREUR : pas de fenetre des arrets, " + Minecraft.getInstance().currentScreen);
		});
	}

	private static void ou(int t, String quand) {
		a(t, () -> EssaiVisuel.log(quand + " : " + Minecraft.getInstance().player.getPosition() + ", fenetre " + Minecraft.getInstance().currentScreen + ", bourse "
				+ Territoires.bourse(Minecraft.getInstance().player)));
	}

	private static void boites(int t, String quand) {
		cite(t, (w, c) -> {
			for (BlockPos p : new BlockPos[]{new BlockPos(-8, 60, 18), new BlockPos(20, 60, -20)}) {
				StringBuilder l = new StringBuilder();
				net.minecraftforge.items.ItemStackHandler h = new net.minecraftforge.items.ItemStackHandler(23);
				h.deserializeNBT(w.getTileEntity(p).write(new CompoundNBT()).getCompound("inv"));
				for (int i = 0; i < h.getSlots(); i++)
					if (!h.getStackInSlot(i).isEmpty())
						l.append(i < 5 ? "demande " : "").append(h.getStackInSlot(i)).append(", ");
				EssaiVisuel.log(quand + ", boite " + p.getX() + " : " + l);
			}
		});
	}

	private static int case_(String id) {
		for (int i = 0; i < 9; i++)
			if (Minecraft.getInstance().player.inventory.getStackInSlot(i).getItem() == mod(id, 1).getItem())
				return i;
		EssaiVisuel.log("ERREUR : pas de " + id);
		return 0;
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
		if (tic == 2750) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
