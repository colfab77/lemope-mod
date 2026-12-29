package net.mcreator.lemopemod.village.client;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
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

/** Essai visuel (sorts=bibliotheque) : la Bibliotheque, ses recherches, ses copies, et le niveau 2. */
@OnlyIn(Dist.CLIENT)
public final class EssaiBibliotheque {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1;

	private EssaiBibliotheque() {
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
				if (h.peuple.equals("encrier"))
					EssaiVisuel.log("  " + h.nom + " poste " + h.poste + " " + h.activite.titre + " : " + h.fait + ", porte " + h.sac);
			CompoundNBT n = new CompoundNBT();
			c.registre.ecrire(n);
			EssaiVisuel.log("  biblio " + n.getCompound("bibliotheque"));
			for (Batiment b : new Batiment[]{Batiment.ENTREPOT, Batiment.BIBLIOTHEQUE})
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
				if (h.peuple.equals("encrier") && w.getEntityByUuid(h.corps) != null) {
					EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "execute at " + h.corps + " run tp @a ~-2.6 ~1.4 ~2.2 -130 22");
					return;
				}
			EssaiVisuel.log("pas d'Encrier visible");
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
		poser(142, Batiment.BIBLIOTHEQUE, 6, 26, 0);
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
			IInventory e = coffres(w, trouver(c, Batiment.ENTREPOT), false).get(0), t = coffres(w, trouver(c, Batiment.BIBLIOTHEQUE), true).get(0);
			ItemStack[] l = {new ItemStack(Items.PAPER, 64), new ItemStack(Items.BOOK, 16), new ItemStack(Items.LAPIS_LAZULI, 64), new ItemStack(Items.IRON_INGOT, 64), new ItemStack(Items.BREAD, 64),
					new ItemStack(Items.PAPER, 64), new ItemStack(Items.LEATHER, 10)};
			for (int i = 0; i < l.length; i++)
				e.setInventorySlotContents(i, l[i]);
			ItemStack[] u = {livre(net.minecraft.enchantment.Enchantments.SHARPNESS, 3), livre(net.minecraft.enchantment.Enchantments.MENDING, 1), mod("parchemin_feu", 2), mod("page_legendaire", 1)};
			for (int i = 0; i < u.length; i++)
				t.setInventorySlotContents(i, u[i]);
		});
		vue(340, v -> v.choisir(Batiment.BIBLIOTHEQUE));
		photo(355, "a01_carte");
		vue(357, v -> v.choisir(null));
		a(360, () -> BibliothequeScreen.demander("ouvrir", 0));
		photo(375, "a02_fenetre");
		a(380, () -> BibliothequeScreen.demander("etudier", 0));
		photo(395, "a03_choix");
		a(400, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(450, "gamemode spectator @a", "tp @a 20 68 9 40 20");
		photo(480, "a04_bibliotheque");
		cmds(485, "tp @a 6.5 62.6 22 0 25");
		photo(510, "a05_dedans");
		for (int i = 0; i < 5; i++) {
			suivre(600 + i * 120);
			photo(606 + i * 120, "a1" + i + "_encrier");
			vite(1210 + i * 350);
		}
		etat(1205, "pendant la premiere copie");
		etat(2900, "apres les copies");
		vite(2910);
		vite(3150);
		photo(3155, "a20_etude");
		a(3160, () -> BibliothequeScreen.demander("ouvrir", 0));
		photo(3180, "a21_fenetre");
		a(3185, () -> Minecraft.getInstance().displayGuiScreen(null));
		etat(3500, "apres l'etude");
		// niveau 2
		cmds(3510, "gamemode spectator @a", "time set 25000");
		cite(3515, (w, c) -> {
			for (Chantier ch : c.chantiers)
				if (ch.bat == Batiment.BIBLIOTHEQUE)
					VillageReseau.demander(VillageReseau.AMELIORER, numero(ch.id));
		});
		a(3537, () -> VillageReseau.ouvrir(HOTEL));
		poser(3542, Batiment.MAISON_A, -20, -26, 1);
		cmds(3550, "execute as @a run guilde batir");
		vue(3560, v -> v.closeScreen());
		for (int i = 0; i < 4; i++)
			cite(3575 + i * 21, (w, c) -> c.prochain = 0);
		cmds(3665, "tp @a 26 77 6 42 20");
		photo(3695, "a40_niveau2");
		cmds(3700, "tp @a 6.5 67 23.5 0 20");
		photo(3725, "a41_etage");
		cmds(3730, "tp @a 6.5 62.4 23.5 0 20");
		photo(3755, "a42_dedans");
		a(3760, () -> BibliothequeScreen.demander("ouvrir", 0));
		a(3770, () -> BibliothequeScreen.demander("etudier", 1));
		photo(3785, "a43_fenetre");
		a(3790, () -> Minecraft.getInstance().displayGuiScreen(null));
		photo(4100, "a44_dedans");
		vite(4110);
		photo(4400, "a45_dedans");
		vite(4600);
		etat(5000, "niveau 2, a deux");
	}

	private static ItemStack livre(net.minecraft.enchantment.Enchantment e, int n) {
		return net.minecraft.item.EnchantedBookItem.getEnchantedItemStack(new net.minecraft.enchantment.EnchantmentData(e, n));
	}

	/** Trois lignes avant la fin : on ne va pas attendre deux jours. */
	private static void vite(int t) {
		cite(t, (w, c) -> {
			CompoundNBT n = new CompoundNBT();
			c.registre.bibliotheque.ecrire(n);
			CompoundNBT b = n.getCompound("bibliotheque");
			b.putInt("reste", Math.min(b.getInt("reste"), 3));
			int v = b.getInt("voulue"), p = b.getInt("paye");
			if (v >= 0 && (p >> v & 1) != 0) {
				int[] pages = b.getIntArray("pages");
				pages[v] = new int[]{107, 217, 437}[Math.min(2, b.getIntArray("rangs")[v])];
				b.putIntArray("pages", pages);
			}
			c.registre.bibliotheque.lire(n);
		});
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
		if (tic == 5050) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
