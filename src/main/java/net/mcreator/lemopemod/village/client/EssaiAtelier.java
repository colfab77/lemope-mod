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

/** Essai visuel (sorts=atelier) : l'Atelier-terrier, la casse, les commandes, le mousquet et la bombe, et le niveau 2. */
@OnlyIn(Dist.CLIENT)
public final class EssaiAtelier {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1;

	private EssaiAtelier() {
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
				if (h.peuple.equals("rat"))
					EssaiVisuel.log("  " + h.nom + " poste " + h.poste + " " + h.activite.titre + " : " + h.fait + ", porte " + h.sac);
			CompoundNBT n = new CompoundNBT();
			c.registre.ecrire(n);
			EssaiVisuel.log("  atelier " + n.getCompound("atelier"));
			for (Batiment b : new Batiment[]{Batiment.ENTREPOT, Batiment.ATELIER})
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
				if (h.peuple.equals("rat") && w.getEntityByUuid(h.corps) != null) {
					EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "execute at " + h.corps + " run tp @a ~-2.6 ~1.4 ~2.2 -130 22");
					return;
				}
			EssaiVisuel.log("pas de Rat visible");
		});
	}

	private static ItemStack use(net.minecraft.item.Item i, float reste) {
		ItemStack s = new ItemStack(i);
		s.setDamage((int) (s.getMaxDamage() * (1 - reste)));
		return s;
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
		poser(142, Batiment.ATELIER, 6, 26, 0);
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
			IInventory e = coffres(w, trouver(c, Batiment.ENTREPOT), false).get(0), t = coffres(w, trouver(c, Batiment.ATELIER), true).get(0), k = coffres(w, trouver(c, Batiment.ATELIER), false).get(0);
			ItemStack[] l = {mod("soufre", 32), new ItemStack(Items.COAL, 64), new ItemStack(Items.SAND, 64), new ItemStack(Items.IRON_INGOT, 64), new ItemStack(Items.OAK_PLANKS, 64), new ItemStack(Items.BREAD, 64),
					mod("ferraille", 8)};
			for (int i = 0; i < l.length; i++)
				e.setInventorySlotContents(i, l[i]);
			ItemStack magie = use(Items.DIAMOND_PICKAXE, 0.5F), nom = use(Items.IRON_SWORD, 0.5F);
			magie.addEnchantment(net.minecraft.enchantment.Enchantments.EFFICIENCY, 3);
			nom.setDisplayName(new net.minecraft.util.text.StringTextComponent("Souvenir"));
			ItemStack[] u = {use(Items.IRON_CHESTPLATE, 1), use(Items.IRON_PICKAXE, 0.1F), magie, nom, use(Items.CHAINMAIL_HELMET, 0.8F), use(Items.NETHERITE_SWORD, 1), use(Items.ELYTRA, 0.5F)};
			for (int i = 0; i < u.length; i++)
				t.setInventorySlotContents(i, u[i]);
			k.setInventorySlotContents(0, use(Items.IRON_AXE, 0.5F)); // dans un coffre : il n'y touche pas
		});
		vue(340, v -> v.choisir(Batiment.ATELIER));
		photo(355, "a01_carte");
		vue(357, v -> v.choisir(null));
		a(360, () -> AtelierTerrierScreen.demander("ouvrir", 0));
		photo(375, "a02_fenetre");
		for (int i = 0; i < 4; i++) {
			int n = i;
			a(380 + i * 3, () -> AtelierTerrierScreen.demander("voulu", n));
		}
		a(395, () -> AtelierTerrierScreen.demander("voulu", 4));
		photo(410, "a03_commandes");
		a(415, () -> {
			if (Minecraft.getInstance().currentScreen != null)
				Minecraft.getInstance().currentScreen.closeScreen();
		});
		a(435, () -> EssaiVisuel.log("retour a la vue : " + Minecraft.getInstance().currentScreen));
		a(440, () -> Minecraft.getInstance().displayGuiScreen(null));
		etat(445, "commandes passees");
		cmds(450, "gamemode spectator @a", "tp @a 20 66 11 40 20");
		photo(480, "a04_atelier");
		cmds(485, "tp @a 6.5 62.4 23.5 0 12");
		photo(510, "a05_dedans");
		for (int i = 0; i < 6; i++) {
			suivre(600 + i * 200);
			photo(608 + i * 200, "a1" + i + "_rat");
		}
		etat(1900, "apres la casse");
		etat(4500, "apres la fabrication");
		a(4510, () -> AtelierTerrierScreen.demander("ouvrir", 0));
		photo(4530, "a20_fenetre");
		a(4535, () -> Minecraft.getInstance().displayGuiScreen(null));
		// le joueur essaie les armes
		cmds(4540, "gamemode survival @a", "effect give @a minecraft:resistance 600 4", "tp @a 24 60 16 0 0", "give @a lemopemodv2:mousquet_rat", "give @a lemopemodv2:cartouche_rat 16",
				"give @a lemopemodv2:bombe_rat 8", "summon minecraft:husk 24 60 25 {NoAI:1b,PersistenceRequired:1b}", "summon minecraft:husk 25 60 32 {NoAI:1b,PersistenceRequired:1b}",
				"summon minecraft:husk 27 60 32 {NoAI:1b,PersistenceRequired:1b}");
		a(4560, () -> Minecraft.getInstance().player.inventory.currentItem = case_("mousquet_rat"));
		photo(4570, "a30_mousquet");
		a(4575, () -> Minecraft.getInstance().gameSettings.keyBindUseItem.setPressed(true));
		photo(4592, "a31_vise");
		a(4597, () -> Minecraft.getInstance().gameSettings.keyBindUseItem.setPressed(false));
		photo(4600, "a32_tir");
		zombies(4610, "apres un tir");
		a(4650, () -> Minecraft.getInstance().gameSettings.setPointOfView(net.minecraft.client.settings.PointOfView.THIRD_PERSON_FRONT));
		photo(4660, "a33_porte");
		a(4665, () -> Minecraft.getInstance().gameSettings.keyBindUseItem.setPressed(true));
		photo(4685, "a34_joue");
		a(4690, () -> Minecraft.getInstance().gameSettings.keyBindUseItem.setPressed(false));
		a(4700, () -> Minecraft.getInstance().gameSettings.setPointOfView(net.minecraft.client.settings.PointOfView.FIRST_PERSON));
		a(4705, () -> Minecraft.getInstance().displayGuiScreen(new net.minecraft.client.gui.screen.inventory.InventoryScreen(Minecraft.getInstance().player)));
		photo(4720, "a35_inventaire");
		a(4725, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(4730, "tp @a 26 60 22 0 14");
		a(4745, () -> Minecraft.getInstance().player.inventory.currentItem = case_("bombe_rat"));
		a(4755, () -> Minecraft.getInstance().gameSettings.keyBindUseItem.setPressed(true));
		a(4757, () -> Minecraft.getInstance().gameSettings.keyBindUseItem.setPressed(false));
		photo(4762, "a36_bombe");
		photo(4768, "a37_bombe");
		photo(4774, "a38_bombe");
		photo(4781, "a39_bombe");
		zombies(4803, "apres une bombe");
		// niveau 2 : deux rats et des mousquets
		cmds(4805, "kill @e[type=minecraft:husk]", "gamemode spectator @a", "time set 25000");
		cite(4810, (w, c) -> {
			for (Chantier ch : c.chantiers)
				if (ch.bat == Batiment.ATELIER)
					VillageReseau.demander(VillageReseau.AMELIORER, numero(ch.id));
		});
		a(4832, () -> VillageReseau.ouvrir(HOTEL));
		poser(4837, Batiment.MAISON_A, -20, -26, 1);
		cmds(4845, "execute as @a run guilde batir");
		vue(4855, v -> v.closeScreen());
		for (int i = 0; i < 4; i++)
			cite(4870 + i * 21, (w, c) -> c.prochain = 0);
		cmds(4960, "tp @a 24 70 9 42 24");
		photo(4990, "a40_niveau2");
		cmds(4995, "tp @a 2.5 66.6 30 -130 14");
		photo(5020, "a41_etage");
		a(5025, () -> AtelierTerrierScreen.demander("ouvrir", 0));
		a(5040, () -> AtelierTerrierScreen.demander("voulu", 4));
		photo(5055, "a42_fenetre");
		a(5060, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(5065, "tp @a 6.5 62.4 23.5 0 12");
		photo(5400, "a43_dedans");
		photo(5700, "a44_dedans");
		etat(7400, "niveau 2, a deux");
	}

	private static void zombies(int t, String quand) {
		cite(t, (w, c) -> {
			StringBuilder l = new StringBuilder();
			w.getEntities().filter(x -> x instanceof net.minecraft.entity.monster.HuskEntity).forEach(x -> l.append(((net.minecraft.entity.LivingEntity) x).getHealth()).append(" a ").append(x.getPosition()).append(", "));
			EssaiVisuel.log(quand + " : " + l);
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
		if (tic == 7450) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
