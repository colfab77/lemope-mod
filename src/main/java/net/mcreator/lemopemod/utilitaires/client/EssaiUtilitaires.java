package net.mcreator.lemopemod.utilitaires.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.container.Slot;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.inventory.IInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.EntityType;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.utilitaires.EtabliMenu;
import net.mcreator.lemopemod.utilitaires.Etabli;
import net.mcreator.lemopemod.utilitaires.CoffreTri;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.crafts.client.CraftsScreen;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

import io.netty.buffer.Unpooled;

/**
 * Essai des utilitaires (-Dlemope.essai.sorts=utilitaires, sur GitHub). On compte les objets avant et apres chaque geste : rien ne doit se
 * perdre ni se dupliquer, meme a deux fenetres sur le meme etabli. Chaque verification s'ecrit « UTILITAIRES ... OK » ou « ECHEC ».
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiUtilitaires {
	private EssaiUtilitaires() {
	}

	private static class Action {
		private final int quand;
		private final Runnable fait;

		Action(int quand, Runnable fait) {
			this.quand = quand;
			this.fait = fait;
		}
	}

	private static final List<Action> ACTIONS = new ArrayList<>();
	private static final BlockPos TRI = new BlockPos(0, 100, 3), ETABLI = new BlockPos(0, 100, 3), LOIN = new BlockPos(600, 100, 600);
	private static int tic = -1, fin = 60;

	private static void a(int attendre, Runnable fait) {
		ACTIONS.add(new Action(fin, fait));
		fin += attendre;
	}

	private static void cmds(int attendre, String... l) {
		a(attendre, () -> {
			for (String c : l)
				EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), c);
		});
	}

	private static void serveur(int attendre, Consumer<ServerPlayerEntity> fait) {
		a(attendre, () -> {
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> {
				try {
					fait.accept(s.getPlayerList().getPlayers().get(0));
				} catch (RuntimeException e) {
					verdict("exception", false, e + " " + e.getStackTrace()[0]);
				}
			});
		});
	}

	private static void photo(String nom) {
		a(5, () -> {
			Minecraft.getInstance().getToastGui().clear();
			EssaiVisuel.capture(Minecraft.getInstance(), nom + "_a");
		});
	}

	private static void verdict(String quoi, boolean ok, Object detail) {
		EssaiVisuel.log("UTILITAIRES " + quoi + (ok ? " OK " : " ECHEC ") + detail);
	}

	private static void clic(int attendre, BlockPos p) {
		a(attendre, () -> {
			Minecraft mc = Minecraft.getInstance();
			mc.playerController.func_217292_a(mc.player, mc.world, Hand.MAIN_HAND, new BlockRayTraceResult(Vector3d.copyCentered(p), Direction.UP, p, false));
		});
	}

	/** Un vrai clic dans la fenetre ouverte, du joueur au serveur. */
	private static void clicCase(int attendre, int place, int bouton, ClickType type) {
		a(attendre, () -> {
			Minecraft mc = Minecraft.getInstance();
			mc.playerController.windowClick(mc.player.openContainer.windowId, place, bouton, type, mc.player);
		});
	}

	private static void fermer(int attendre) {
		a(attendre, () -> Minecraft.getInstance().player.closeScreen());
	}

	/** Tous les objets de cette sorte : sac, souris, blocs autour, sol. */
	private static int compte(ServerPlayerEntity p, Item i) {
		int n = p.inventory.getItemStack().getItem() == i ? p.inventory.getItemStack().getCount() : 0;
		n += p.inventory.count(i);
		for (BlockPos q : BlockPos.getAllInBoxMutable(new BlockPos(-9, 100, -9), new BlockPos(9, 104, 12)))
			n += dans(p, q.toImmutable(), i);
		for (ItemEntity e : p.world.getEntitiesWithinAABB(ItemEntity.class, p.getBoundingBox().grow(20)))
			if (e.isAlive() && e.getItem().getItem() == i)
				n += e.getItem().getCount();
		return n;
	}

	private static int dans(ServerPlayerEntity p, BlockPos q, Item i) {
		TileEntity t = p.world.getTileEntity(q);
		int n = 0;
		if (t instanceof Etabli.TE) {
			for (int c = 0; c < 9; c++)
				if (((Etabli.TE) t).cases.getStackInSlot(c).getItem() == i)
					n += ((Etabli.TE) t).cases.getStackInSlot(c).getCount();
		} else if (t instanceof net.mcreator.lemopemod.stockage.TiroirTE) {
			net.mcreator.lemopemod.stockage.TiroirTE d = (net.mcreator.lemopemod.stockage.TiroirTE) t;
			for (int c = 0; c < d.cases; c++)
				if (d.type[c].getItem() == i)
					n += d.nombre[c];
		} else if (t instanceof IInventory)
			n = ((IInventory) t).count(i);
		else if (t != null)
			n = t.getCapability(net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY).map(h -> {
				int k = 0;
				for (int c = 0; c < h.getSlots(); c++)
					if (h.getStackInSlot(c).getItem() == i)
						k += h.getStackInSlot(c).getCount();
				return k;
			}).orElse(0);
		return n;
	}

	private static boolean refuse(ServerPlayerEntity p, double x) {
		ZombieEntity z = new ZombieEntity(EntityType.ZOMBIE, p.world);
		z.setPosition(x, 100, 3.5);
		LivingSpawnEvent.CheckSpawn e = new LivingSpawnEvent.CheckSpawn(z, p.world, x, 100, 3.5, null, SpawnReason.NATURAL);
		MinecraftForge.EVENT_BUS.post(e);
		return e.getResult() == Event.Result.DENY;
	}

	private static EtabliMenu fenetre(ServerPlayerEntity p, int id) {
		return new EtabliMenu(id, p.inventory, new PacketBuffer(Unpooled.buffer()).writeBlockPos(ETABLI));
	}

	private static void preparer() {
		cmds(20, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
				"gamerule doWeatherCycle false", "difficulty peaceful", "time set 6000", "weather clear", "gamemode survival @a",
				"fill -30 99 -30 30 99 30 minecraft:grass_block", "fill -30 100 -30 30 112 30 minecraft:air", "tp @a 0.5 100 0.5 0 25", "clear @a");
		// --- les cinq blocs
		cmds(20, "setblock -3 100 4 lemopemodv2:lanterne_veille", "setblock -2 102 4 minecraft:stone", "setblock -2 101 4 lemopemodv2:lanterne_veille[hanging=true]",
				"setblock -1 100 4 lemopemodv2:ancre_zone[taille=0]", "setblock 0 100 4 lemopemodv2:ancre_zone[taille=2]", "setblock 1 100 4 lemopemodv2:coffre_tri",
				"setblock 2 100 4 lemopemodv2:etabli_artisan", "setblock 3 100 4 lemopemodv2:etabli_relie", "tp @a 0.5 101 0.5 0 30");
		photo("01_les_blocs");
		// --- lanterne
		cmds(10, "fill -9 100 -9 9 104 12 minecraft:air", "setblock 0 100 3 lemopemodv2:lanterne_veille", "tp @a 0.5 100 0.5 0 5", "time set 14000");
		serveur(5, p -> verdict("lanterne", refuse(p, 47) && refuse(p, -40) && !refuse(p, 55), refuse(p, 47) + " " + refuse(p, 55)));
		clic(8, new BlockPos(0, 100, 3));
		photo("02_lanterne");
		cmds(10, "setblock 0 100 3 minecraft:air", "time set 6000");
		serveur(5, p -> verdict("lanterne retiree", !refuse(p, 10), ""));
		// --- ancre : un four doit cuire a 800 blocs du joueur ; un autre, 6 troncons plus loin, s'arrete
		cmds(80, "gamemode creative @a", "tp @a 600.5 110 596.5 0 20");
		cmds(10, "fill 590 99 590 610 99 610 minecraft:stone", "setblock 600 100 600 lemopemodv2:ancre_zone[taille=3]",
				"setblock 602 100 600 minecraft:furnace{BurnTime:30000,CookTimeTotal:200,Items:[{Slot:0b,id:\"minecraft:sand\",Count:64b}]}",
				"setblock 702 100 600 minecraft:furnace{BurnTime:30000,CookTimeTotal:200,Items:[{Slot:0b,id:\"minecraft:sand\",Count:64b}]}");
		cmds(20, "tp @a 600.5 100 597.5 0 20"); // le joueur est tombe avant que le sol soit pose
		clic(10, LOIN);
		serveur(5, p -> verdict("ancre eteinte au 4e clic", !tenu(p), p.world.getBlockState(LOIN)));
		clic(10, LOIN);
		clic(10, LOIN);
		clic(10, LOIN);
		serveur(5, p -> verdict("ancre allumee", tenu(p), p.world.getBlockState(LOIN)));
		photo("03_ancre");
		cmds(700, "gamemode survival @a", "tp @a 0.5 100 0.5 0 25");
		serveur(5, p -> {
			boolean pres = p.world.isBlockLoaded(new BlockPos(602, 100, 600)), loin = p.world.isBlockLoaded(new BlockPos(702, 100, 600));
			int n = pres ? ((IInventory) p.world.getTileEntity(new BlockPos(602, 100, 600))).getStackInSlot(2).getCount() : -1;
			verdict("l'ancre garde la zone en marche", n >= 3 && !loin, "verre " + n + ", four hors zone charge : " + loin);
		});
		cmds(10, "setblock 600 100 600 minecraft:air");
		serveur(5, p -> verdict("ancre cassee", !tenu(p), ""));
		// --- coffre de tri
		cmds(10, "setblock 0 100 3 lemopemodv2:coffre_tri[facing=north]", "setblock -2 100 4 minecraft:chest[facing=north,type=right]",
				"setblock -3 100 4 minecraft:chest[facing=north,type=left]", "setblock 2 100 4 minecraft:barrel", "setblock 4 100 4 lemopemodv2:coffre_cuivre",
				"setblock 3 101 4 lemopemodv2:tiroir_double", "setblock 5 100 4 minecraft:furnace", "replaceitem block -3 100 4 container.0 minecraft:cobblestone 1",
				"replaceitem block 2 100 4 container.0 minecraft:oak_log 1", "replaceitem block 5 100 4 container.0 minecraft:oak_log 1");
		serveur(5, p -> {
			((net.mcreator.lemopemod.stockage.TiroirTE) p.world.getTileEntity(new BlockPos(3, 101, 4))).inserer(0, new ItemStack(Items.IRON_INGOT), false);
			p.world.getTileEntity(new BlockPos(4, 100, 4)).getCapability(net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
					.ifPresent(h -> h.insertItem(0, new ItemStack(Items.WHEAT), false));
			p.inventory.setInventorySlotContents(0, new ItemStack(Items.COBBLESTONE, 5));
			for (int i = 9; i < 36; i++)
				p.inventory.setInventorySlotContents(i, new ItemStack(i < 30 ? Items.COBBLESTONE : i < 32 ? Items.OAK_LOG : i < 34 ? Items.IRON_INGOT : i < 35 ? Items.WHEAT
						: Items.DIAMOND, i < 35 ? 64 : 3));
		});
		clic(10, TRI);
		photo("04_coffre_de_tri");
		a(10, () -> net.mcreator.lemopemod.ui.LemopeUiNetwork.sendButton(Minecraft.getInstance().player.openContainer.windowId, CoffreTri.VIDER_LE_SAC));
		serveur(5, p -> verdict("vider mon sac",
				compte(p, Items.COBBLESTONE) == 21 * 64 + 6 && p.inventory.count(Items.COBBLESTONE) == 5 && compte(p, Items.OAK_LOG) == 130
						&& dans(p, new BlockPos(2, 100, 4), Items.OAK_LOG) == 129 && dans(p, new BlockPos(3, 101, 4), Items.IRON_INGOT) == 129
						&& dans(p, new BlockPos(4, 100, 4), Items.WHEAT) == 65 && p.inventory.count(Items.DIAMOND) == 3,
				compte(p, Items.COBBLESTONE) + " pierres, " + compte(p, Items.OAK_LOG) + " buches, " + compte(p, Items.IRON_INGOT) + " fers, "
						+ p.inventory.count(Items.DIAMOND) + " diamants"));
		photo("05_sac_vide");
		// tout seul, une fois la fenetre fermee ; le diamant n'a pas de coffre, il reste
		clicCase(5, 27 + 26, 0, ClickType.QUICK_MOVE);
		clicCase(5, 27 + 27, 0, ClickType.QUICK_MOVE);
		fermer(60);
		serveur(5, p -> verdict("range tout seul", dans(p, TRI, Items.COBBLESTONE) == 0 && dans(p, TRI, Items.DIAMOND) == 3 && compte(p, Items.COBBLESTONE) == 21 * 64 + 6
				&& compte(p, Items.DIAMOND) == 3, dans(p, TRI, Items.DIAMOND) + " diamants dans le coffre de tri"));
		cmds(5, "setblock 0 100 3 minecraft:air");
		serveur(5, p -> verdict("coffre de tri casse", compte(p, Items.DIAMOND) == 3, compte(p, Items.DIAMOND)));
		// --- etabli d'artisan
		cmds(10, "kill @e[type=item]", "clear @a", "fill -9 100 -9 9 104 12 minecraft:air", "setblock 0 100 3 lemopemodv2:etabli_artisan[facing=north]",
				"replaceitem entity @a hotbar.0 minecraft:oak_planks 64", "replaceitem entity @a hotbar.1 minecraft:stick 10");
		clic(10, ETABLI);
		// une pioche en bois : trois planches et deux batons, au clic droit
		clicCase(3, 37, 0, ClickType.PICKUP);
		for (int i = 0; i < 3; i++)
			clicCase(3, i, 1, ClickType.PICKUP);
		clicCase(3, 37, 0, ClickType.PICKUP);
		clicCase(3, 38, 0, ClickType.PICKUP);
		clicCase(3, 4, 1, ClickType.PICKUP);
		clicCase(3, 7, 1, ClickType.PICKUP);
		clicCase(5, 38, 0, ClickType.PICKUP);
		a(5, () -> verdict("le joueur voit le resultat", Minecraft.getInstance().player.openContainer.getSlot(EtabliMenu.RESULTAT).getStack().getItem() == Items.WOODEN_PICKAXE, ""));
		photo("06_etabli_artisan");
		fermer(10);
		serveur(5, p -> verdict("la grille garde ses objets", dans(p, ETABLI, Items.OAK_PLANKS) == 3 && dans(p, ETABLI, Items.STICK) == 2
				&& p.inventory.count(Items.OAK_PLANKS) == 61 && p.inventory.count(Items.STICK) == 8, compte(p, Items.OAK_PLANKS) + " " + compte(p, Items.STICK)));
		cmds(10, "tp @a 0.5 100 2.2 0 32");
		photo("07_sur_le_plateau");
		// deux fenetres sur le meme etabli, dans le meme instant : une seule pioche
		serveur(5, p -> {
			EtabliMenu un = fenetre(p, 101), deux = fenetre(p, 102);
			boolean vu = !deux.getSlot(EtabliMenu.RESULTAT).getStack().isEmpty();
			un.slotClick(EtabliMenu.RESULTAT, 0, ClickType.QUICK_MOVE, p);
			deux.slotClick(EtabliMenu.RESULTAT, 0, ClickType.QUICK_MOVE, p);
			deux.slotClick(EtabliMenu.RESULTAT, 0, ClickType.PICKUP, p);
			verdict("deux joueurs, une seule pioche", vu && compte(p, Items.WOODEN_PICKAXE) == 1 && compte(p, Items.OAK_PLANKS) == 61 && compte(p, Items.STICK) == 8,
					compte(p, Items.WOODEN_PICKAXE) + " pioche, " + compte(p, Items.OAK_PLANKS) + " planches");
		});
		// casse pendant qu'une fenetre est ouverte
		serveur(5, p -> {
			((Etabli.TE) p.world.getTileEntity(ETABLI)).cases.setStackInSlot(0, new ItemStack(Items.DIAMOND_BLOCK, 5));
			EtabliMenu m = fenetre(p, 103);
			p.world.setBlockState(ETABLI, net.minecraft.block.Blocks.AIR.getDefaultState());
			m.slotClick(0, 0, ClickType.QUICK_MOVE, p);
			m.slotClick(EtabliMenu.RESULTAT, 0, ClickType.QUICK_MOVE, p);
			verdict("casse avec une fenetre ouverte", compte(p, Items.DIAMOND_BLOCK) == 5 && compte(p, Items.DIAMOND) == 0, compte(p, Items.DIAMOND_BLOCK) + " blocs");
		});
		// --- etabli relie : la recette vient des coffres
		cmds(20, "kill @e[type=item]", "clear @a", "tp @a 0.5 100 0.5 0 25", "setblock 0 100 3 lemopemodv2:etabli_relie[facing=north]",
				"setblock -2 100 4 minecraft:chest[facing=north]", "setblock 2 100 4 minecraft:barrel",
				"setblock 4 100 4 lemopemodv2:coffre_guilde", "setblock 5 100 4 lemopemodv2:coffre_guilde", "replaceitem block -2 100 4 container.3 minecraft:iron_ingot 20",
				"replaceitem block 2 100 4 container.5 minecraft:stick 64");
		clic(10, ETABLI);
		a(5, () -> verdict("le joueur voit ses coffres", liste(Items.IRON_INGOT) >= 0 && liste(Items.STICK) >= 0, ""));
		photo("08_etabli_relie");
		// prendre une pile de fers a la souris, la reposer ; un baton au clic droit ; puis des batons dans le sac
		clicListe(8, Items.IRON_INGOT, false, false);
		serveur(5, p -> verdict("prendre dans la liste", p.inventory.getItemStack().getItem() == Items.IRON_INGOT && p.inventory.getItemStack().getCount() == 20
				&& compte(p, Items.IRON_INGOT) == 20, p.inventory.getItemStack()));
		a(5, () -> verdict("la souris du joueur tient les fers", Minecraft.getInstance().player.inventory.getItemStack().getCount() == 20, ""));
		clicListe(8, Items.IRON_INGOT, false, false);
		serveur(5, p -> verdict("aucun coffre ne garde deja cet objet", p.inventory.getItemStack().getCount() == 20 && compte(p, Items.IRON_INGOT) == 20, ""));
		clicCase(5, 37, 1, ClickType.PICKUP);
		cmds(5, "replaceitem block -2 100 4 container.8 minecraft:iron_ingot 1");
		clicListe(8, Items.IRON_INGOT, false, false);
		serveur(5, p -> verdict("reposer dans la liste", p.inventory.getItemStack().isEmpty() && dans(p, new BlockPos(-2, 100, 4), Items.IRON_INGOT) == 20
				&& compte(p, Items.IRON_INGOT) == 21, compte(p, Items.IRON_INGOT)));
		clicListe(8, Items.STICK, true, true);
		serveur(5, p -> verdict("un seul, dans le sac", p.inventory.count(Items.STICK) == 1 && compte(p, Items.STICK) == 64, compte(p, Items.STICK)));
		cmds(25, "clear @a", "replaceitem block -2 100 4 container.8 minecraft:air", "replaceitem block -2 100 4 container.3 minecraft:iron_ingot 20",
				"replaceitem block 2 100 4 container.5 minecraft:stick 64");
		a(10, () -> Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new EtabliMenu.Placer(Minecraft.getInstance().player.openContainer.windowId,
				new ResourceLocation("minecraft", "iron_pickaxe"), false)));
		serveur(5, p -> verdict("recette placee depuis les coffres", dans(p, ETABLI, Items.IRON_INGOT) == 3 && dans(p, ETABLI, Items.STICK) == 2
				&& compte(p, Items.IRON_INGOT) == 20 && compte(p, Items.STICK) == 64, dans(p, ETABLI, Items.IRON_INGOT) + " fers dans la grille"));
		photo("09_recette_placee");
		clicCase(10, EtabliMenu.RESULTAT, 0, ClickType.QUICK_MOVE);
		serveur(5, p -> verdict("la grille se remplit", compte(p, Items.IRON_PICKAXE) == 1 && dans(p, ETABLI, Items.IRON_INGOT) == 3 && compte(p, Items.IRON_INGOT) == 17
				&& compte(p, Items.STICK) == 62, compte(p, Items.IRON_PICKAXE) + " pioche, " + compte(p, Items.IRON_INGOT) + " fers"));
		a(5, () -> verdict("le joueur voit la meme chose", coteJoueur(Items.IRON_INGOT) == 3 && !Minecraft.getInstance().player.openContainer
				.getSlot(EtabliMenu.RESULTAT).getStack().isEmpty(), coteJoueur(Items.IRON_INGOT)));
		// jusqu'au bout : 20 fers donnent 6 pioches et il reste 2 fers
		for (int i = 0; i < 9; i++)
			clicCase(4, EtabliMenu.RESULTAT, 0, ClickType.QUICK_MOVE);
		serveur(5, p -> verdict("jusqu'au dernier fer", compte(p, Items.IRON_PICKAXE) == 6 && compte(p, Items.IRON_INGOT) == 2 && compte(p, Items.STICK) == 52,
				compte(p, Items.IRON_PICKAXE) + " pioches, " + compte(p, Items.IRON_INGOT) + " fers, " + compte(p, Items.STICK) + " batons"));
		// les batons, par pile : 4 a la fois, une pile par clic
		cmds(5, "replaceitem block -2 100 4 container.0 minecraft:oak_planks 64");
		a(10, () -> Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new EtabliMenu.Placer(Minecraft.getInstance().player.openContainer.windowId,
				new ResourceLocation("minecraft", "stick"), true)));
		clicCase(10, EtabliMenu.RESULTAT, 0, ClickType.QUICK_MOVE);
		serveur(5, p -> verdict("une pile de batons", compte(p, Items.STICK) == 52 + 64 && compte(p, Items.OAK_PLANKS) == 32,
				compte(p, Items.STICK) + " batons, " + compte(p, Items.OAK_PLANKS) + " planches"));
		a(5, () -> org.lwjgl.glfw.GLFW.glfwSetCursorPos(Minecraft.getInstance().getMainWindow().getHandle(), 5, 5));
		a(15, () -> CraftsScreen.ouvrir(Minecraft.getInstance().currentScreen, Items.CHEST, false));
		photo("10_guide_depuis_etabli");
		a(5, () -> Minecraft.getInstance().currentScreen.closeScreen());
		a(15, () -> CraftsScreen.ouvrirFaisable(Minecraft.getInstance().currentScreen));
		photo("11_que_fabriquer");
		a(5, () -> Minecraft.getInstance().displayGuiScreen(null));
	}

	private static int liste(Item i) {
		List<ItemStack> l = ((EtabliMenu) Minecraft.getInstance().player.openContainer).proches;
		for (int k = 0; k < l.size(); k++)
			if (l.get(k).getItem() == i)
				return k;
		return -1;
	}

	private static void clicListe(int attendre, Item i, boolean unSeul, boolean sac) {
		a(attendre, () -> Lemopemodv2Mod.PACKET_HANDLER.sendToServer(
				new EtabliMenu.ClicListe(Minecraft.getInstance().player.openContainer.windowId, liste(i), new ItemStack(i), unSeul, sac)));
	}

	private static int coteJoueur(Item i) {
		int n = 0;
		for (Slot s : Minecraft.getInstance().player.openContainer.inventorySlots.subList(0, 9))
			if (s.getStack().getItem() == i)
				n += s.getStack().getCount();
		return n;
	}

	private static boolean tenu(ServerPlayerEntity p) {
		return net.minecraftforge.common.world.ForgeChunkManager.hasForcedChunks((ServerWorld) p.world);
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			preparer();
		for (Action x : ACTIONS)
			if (x.quand == tic)
				x.fait.run();
		if (tic == fin + 20) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
