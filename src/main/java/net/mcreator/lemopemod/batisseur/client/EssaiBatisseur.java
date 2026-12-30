package net.mcreator.lemopemod.batisseur.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Items;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.Minecraft;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.batisseur.Batisseur;
import net.mcreator.lemopemod.batisseur.Architecte;

import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

/** Essai des outils de construction (-Dlemope.essai.sorts=batisseur, sur GitHub). Chaque verification s'ecrit « BATISSEUR ... OK » ou « ECHEC ». */
@OnlyIn(Dist.CLIENT)
public final class EssaiBatisseur {
	private static final List<Runnable> FAIRE = new ArrayList<>();
	private static final List<Integer> QUAND = new ArrayList<>();
	private static int tic = -1, fin = 60;

	private EssaiBatisseur() {
	}

	private static void a(int attendre, Runnable fait) {
		QUAND.add(fin);
		FAIRE.add(fait);
		fin += attendre;
	}

	private static void cmds(int attendre, String... l) {
		a(attendre, () -> {
			for (String c : l)
				EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), c);
		});
	}

	private static void serveur(Consumer<ServerPlayerEntity> fait) {
		a(5, () -> {
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> fait.accept(s.getPlayerList().getPlayers().get(0)));
		});
	}

	private static void photo(String nom) {
		a(5, () -> {
			Minecraft.getInstance().getToastGui().clear();
			EssaiVisuel.capture(Minecraft.getInstance(), nom + "_a");
		});
	}

	private static void verdict(String quoi, boolean ok, Object detail) {
		EssaiVisuel.log("BATISSEUR " + quoi + (ok ? " OK " : " ECHEC ") + detail);
	}

	private static void demander(int attendre, int code, int x, int y, int z, int param) {
		a(attendre, () -> Batisseur.demander(code, new BlockPos(x, y, z), Direction.UP, param, "essai_plan"));
	}

	private static void clicDroit() {
		a(2, () -> KeyBinding.setKeyBindState(Minecraft.getInstance().gameSettings.keyBindUseItem.getKey(), true));
		a(10, () -> KeyBinding.setKeyBindState(Minecraft.getInstance().gameSettings.keyBindUseItem.getKey(), false));
	}

	private static void roue(int i, String photo) {
		RoueArchitecte[] r = new RoueArchitecte[1];
		a(2, () -> Minecraft.getInstance().displayGuiScreen(r[0] = new RoueArchitecte()));
		a(5, () -> RoueArchitecte.souris = r[0].place(i));
		photo(photo);
		a(10, () -> {
			r[0].mouseClicked(RoueArchitecte.souris[0], RoueArchitecte.souris[1], 0);
			RoueArchitecte.souris = null;
		});
	}

	private static int compte(ServerPlayerEntity p, Block b, int x1, int y1, int z1, int x2, int y2, int z2) {
		int n = 0;
		for (BlockPos q : BlockPos.getAllInBoxMutable(new BlockPos(x1, y1, z1), new BlockPos(x2, y2, z2)))
			if (p.world.getBlockState(q).getBlock() == b)
				n++;
		return n;
	}

	private static void compter(String quoi, Block b, int attendu, int x1, int y1, int z1, int x2, int y2, int z2) {
		serveur(p -> {
			int n = compte(p, b, x1, y1, z1, x2, y2, z2);
			verdict(quoi, n == attendu, n + " / " + attendu);
		});
	}

	private static void preparer() {
		cmds(20, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
				"gamerule doWeatherCycle false", "difficulty peaceful", "time set 6000", "weather clear", "gamemode survival @a",
				"fill -30 96 -30 30 99 30 minecraft:dirt", "fill -30 99 -30 30 99 30 minecraft:grass_block", "fill -30 100 -30 30 107 30 minecraft:air", "fill -30 108 -30 30 115 30 minecraft:air", "clear @a",
				"kill @e[type=!minecraft:player]", "fill -1 100 4 1 102 4 minecraft:stone_bricks", "tp @a 0.5 100 0.5 0 0",
				"replaceitem entity @a weapon.mainhand lemopemodv2:baguette_batisseur_cuivre", "give @a minecraft:stone_bricks 20");
		// --- la baguette : le mur de 9 blocs s'epaissit, le sac se vide d'autant
		photo("01_baguette");
		clicDroit();
		compter("la baguette pose 9 blocs", Blocks.STONE_BRICKS, 9, -1, 100, 3, 1, 102, 3);
		serveur(p -> verdict("9 blocs pris dans le sac", p.inventory.count(Items.STONE_BRICKS) == 11, p.inventory.count(Items.STONE_BRICKS)));
		photo("02_baguette_posee");
		a(10, () -> Batisseur.demander(Batisseur.ANNULER, 0));
		compter("annuler reprend la pose", Blocks.STONE_BRICKS, 0, -1, 100, 3, 1, 102, 3);
		serveur(p -> verdict("les blocs reviennent", p.inventory.count(Items.STONE_BRICKS) == 20, p.inventory.count(Items.STONE_BRICKS)));
		a(10, () -> Batisseur.demander(Batisseur.MOLETTE, 1));
		clicDroit();
		compter("une rangee seulement", Blocks.STONE_BRICKS, 3, -1, 100, 3, 1, 102, 3);
		// --- le baton refuse en survie
		cmds(10, "fill -1 100 3 1 102 4 minecraft:air", "replaceitem entity @a weapon.mainhand lemopemodv2:baton_architecte", "setblock 5 100 5 minecraft:oak_planks",
				"setblock 5 100 6 minecraft:oak_stairs[facing=east]");
		demander(5, Batisseur.PIOCHER, 5, 100, 5, 0);
		serveur(p -> verdict("refus en survie", Architecte.palette(p.getHeldItemMainhand()).isEmpty(), ""));
		// --- selection et formes
		cmds(20, "gamemode creative @a", "setblock 0 109 -17 minecraft:barrier", "tp @a 0.5 110 -16.5 0 25");
		demander(5, Batisseur.PIOCHER, 5, 100, 5, 0);
		demander(2, Batisseur.GAUCHE, -4, 100, 0, 0);
		demander(5, Batisseur.DROIT, 0, 103, 4, 0);
		photo("03_selection");
		demander(10, Batisseur.OPERATION, 0, 0, 0, Architecte.MURS);
		compter("les murs", Blocks.OAK_PLANKS, 64, -4, 100, 0, 0, 103, 4);
		cmds(5, "setblock -2 100 2 minecraft:chest", "replaceitem block -2 100 2 container.3 minecraft:diamond 5", "setblock -2 103 2 minecraft:oak_stairs[facing=east]");
		// --- copier, tourner, coller, avec le coffre
		demander(10, Batisseur.OPERATION, 0, 0, 0, Architecte.COPIER);
		demander(20, Batisseur.TOURNER, 0, 0, 0, 0);
		cmds(10, "tp @a 0.5 110 -16.5 -30 25");
		photo("04_fantome");
		demander(20, Batisseur.DROIT, 8, 99, 8, 0);
		serveur(p -> {
			TileEntity t = p.world.getTileEntity(new BlockPos(8, 100, 8));
			verdict("le coffre colle garde ses diamants", t instanceof IInventory && ((IInventory) t).getStackInSlot(3).getCount() == 5, t);
			String s = p.world.getBlockState(new BlockPos(8, 103, 8)).toString();
			verdict("l'escalier a tourne", s.contains("facing=south"), s);
		});
		photo("05_colle");
		cmds(5, "tp @a 0.5 110 -16.5 0 20");
		// --- fichier : enregistrer puis rouvrir
		demander(10, Batisseur.SAUVER, 0, 0, 0, 0);
		demander(20, Batisseur.OUVRIR, 0, 0, 0, 0);
		demander(20, Batisseur.DROIT, -12, 99, 8, 0);
		compter("le plan enregistre se rouvre", Blocks.OAK_PLANKS, 64, -14, 100, 6, -10, 103, 10);
		demander(20, Batisseur.ANNULER, 0, 0, 0, 0);
		compter("annuler un collage", Blocks.AIR, 100, -14, 100, 6, -10, 103, 10);
		demander(20, Batisseur.REFAIRE, 0, 0, 0, 0);
		compter("refaire un collage", Blocks.OAK_PLANKS, 64, -14, 100, 6, -10, 103, 10);
		serveur(p -> {
			TileEntity t = p.world.getTileEntity(new BlockPos(-12, 100, 8));
			verdict("le coffre refait garde ses diamants", t instanceof IInventory && ((IInventory) t).getStackInSlot(3).getCount() == 5, t);
			verdict("rien n'est tombe par terre", p.getServerWorld().getEntitiesWithinAABB(net.minecraft.entity.item.ItemEntity.class, p.getBoundingBox().grow(60)).isEmpty(), "");
		});
		// --- remplacer en gardant le sens
		cmds(5, "setblock 5 100 7 minecraft:stone_brick_stairs");
		demander(5, Batisseur.OUTIL, 0, 0, 0, Architecte.SELECTION);
		demander(2, Batisseur.PIOCHER, 5, 100, 7, 0);
		demander(2, Batisseur.PIOCHER, 5, 100, 6, 2);
		demander(2, Batisseur.GAUCHE, 5, 100, 5, 0);
		demander(2, Batisseur.DROIT, 5, 100, 6, 0);
		demander(10, Batisseur.OPERATION, 0, 0, 0, Architecte.REMPLACER);
		serveur(p -> {
			String s = p.world.getBlockState(new BlockPos(5, 100, 6)).toString();
			verdict("remplacer garde le sens", s.contains("stone_brick_stairs") && s.contains("facing=east"), s);
			verdict("remplacer ne touche que la cible", p.world.getBlockState(new BlockPos(5, 100, 5)).getBlock() == Blocks.OAK_PLANKS, "");
		});
		// --- tour et dome, avec un melange
		cmds(5, "fill -30 100 -30 30 107 30 minecraft:air", "fill -30 108 -30 30 115 30 minecraft:air", "setblock 0 109 -17 minecraft:barrier", "tp @a 0.5 110 -16.5 0 20", "setblock 5 100 5 minecraft:stone_bricks", "setblock 5 100 6 minecraft:mossy_stone_bricks");
		demander(2, Batisseur.PIOCHER, 5, 100, 5, 0);
		demander(2, Batisseur.PIOCHER, 5, 100, 5, 1);
		demander(5, Batisseur.PIOCHER, 5, 100, 6, 1);
		demander(2, Batisseur.GAUCHE, -14, 100, 4, 0);
		demander(2, Batisseur.DROIT, -6, 107, 12, 0);
		demander(10, Batisseur.OPERATION, 0, 0, 0, Architecte.TOUR);
		demander(2, Batisseur.GAUCHE, 6, 100, 4, 0);
		demander(2, Batisseur.DROIT, 16, 106, 14, 0);
		demander(20, Batisseur.OPERATION, 0, 0, 0, Architecte.DOME);
		photo("06_tour_dome");
		// --- pinceaux
		demander(2, Batisseur.OUTIL, 0, 0, 0, Architecte.ELEVER);
		for (int i = 0; i < 4; i++)
			demander(2, Batisseur.MOLETTE, 0, 0, 0, 1);
		for (int i = 0; i < 3; i++)
			demander(10, Batisseur.DROIT, 0, 99 + i * 3, 10, 0);
		serveur(p -> verdict("la colline monte", p.world.getBlockState(new BlockPos(0, 104, 10)).getMaterial().blocksMovement(), ""));
		photo("07_colline");
		demander(2, Batisseur.OUTIL, 0, 0, 0, Architecte.LISSER);
		demander(10, Batisseur.DROIT, 0, 104, 10, 0);
		demander(2, Batisseur.OUTIL, 0, 0, 0, Architecte.PEINDRE);
		demander(10, Batisseur.DROIT, 0, 104, 10, 0);
		photo("08_peinture");
		// --- le menu
		a(10, () -> Minecraft.getInstance().displayGuiScreen(new ArchitecteScreen()));
		photo("09_menu");
		a(5, () -> Minecraft.getInstance().player.closeScreen());
		// --- la roue rapide : un outil, puis une operation, a la souris
		roue(Architecte.BOULE, "11_roue_outil");
		serveur(p -> verdict("la roue change d'outil", Architecte.outil(p.getHeldItemMainhand()) == Architecte.BOULE, ""));
		demander(2, Batisseur.OUTIL, 0, 0, 0, Architecte.SELECTION);
		demander(2, Batisseur.GAUCHE, 20, 100, 0, 0);
		demander(5, Batisseur.DROIT, 22, 102, 2, 0);
		roue(Architecte.OUTILS.length + Architecte.REMPLIR, "12_roue_remplir");
		serveur(p -> verdict("la roue remplit la selection", compte(p, Blocks.AIR, 20, 100, 0, 22, 102, 2) == 0, ""));
		cmds(10, "clear @a", "give @a lemopemodv2:baguette_batisseur_bois", "give @a lemopemodv2:baguette_batisseur_cuivre", "give @a lemopemodv2:baguette_batisseur_givrelithe",
				"give @a lemopemodv2:baguette_batisseur_oricron", "give @a lemopemodv2:baton_architecte");
		photo("10_icones");
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			preparer();
		for (int i = 0; i < FAIRE.size(); i++)
			if (QUAND.get(i) == tic)
				FAIRE.get(i).run();
		if (tic == fin + 20) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
