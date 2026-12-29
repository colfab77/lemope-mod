package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.GameType;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.block.Blocks;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.guilde.GuildeModule;

/**
 * Essai visuel de la Grande Guilde (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=guilde, sur GitHub) :
 * voyage vers la guilde, captures de la salle, du tableau des quetes, de la carte, puis de la cite et de ses frontieres.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiGuilde {
	private EssaiGuilde() {
	}

	private static int tic = -1;

	/** Chaque etape : au tic donne, des commandes, puis une capture (ou rien). */
	private static final Object[][] ETAPES = {
			{20, new String[]{"gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamemode survival @a", "effect give @a minecraft:resistance 9999 10 true",
					"execute as @a run guilde aller"}, null},
			{120, new String[]{"execute as @a at @s run tp @s 0.5 65 8.5 180 8"}, "g01_salle_entree"},
			{160, new String[]{"execute as @a at @s run tp @s 0.5 65 -2.5 180 8"}, "g02_comptoir"},
			{180, new String[]{"execute as @a at @s run tp @s 0.5 65.3 -4.3 180 8"}, "g02b_maitresse"},
			{200, new String[]{"execute as @a at @s run tp @s -6.5 65.5 0.5 90 5"}, "g03_tableau_mur"},
			{240, new String[]{"execute as @a at @s run tp @s 7.5 66.5 8.5 135 10"}, "g04_tables"},
			{280, new String[]{"gamemode spectator @a", "execute as @a at @s run tp @s 0.5 82 40.5 180 18"}, "g05_exterieur"},
			{320, new String[]{"gamemode survival @a", "execute as @a at @s run tp @s -8.5 65 0.5 90 0", "execute as @a run guilde tableau"}, "g06_tableau_ecran"},
			{360, new String[]{"execute as @a run guilde carte"}, "g07_carte"},
			{400, new String[]{"execute as @a run guilde aller", "execute as @a run guilde points 70"}, null},
			{460, new String[]{"execute as @a run guilde carte"}, "g08_carte_rang_e"},
			{500, new String[]{"gamemode creative @a", "fill -3 99 -3 3 99 3 minecraft:grass_block", "setblock 0 100 0 lemopemodv2:hotel_de_ville",
					"execute as @a at @s run tp @s 0.5 100 3.5 180 20", "give @a lemopemodv2:piece_or 3", "execute as @a run guilde cite 0 100 0"}, "g09_cite_ecran"},
			{560, new String[]{"execute as @a at @s run tp @s 0.5 100 3.5 180 25"}, "g10_hotel_de_ville"},
			{580, new String[]{"execute as @a at @s run tp @s 0.5 101 5.5 180 20"}, "g10b_veloria"},
			{600, new String[]{"gamemode spectator @a", "execute as @a at @s run tp @s 26.5 101 26.5 -45 10", "execute as @a run guilde frontieres"}, "g11_frontieres"},
			// le panneau de guilde dans ses quatre directions, de pres, de dos, et en main
			{660, new String[]{"gamemode creative @a", "time set day", "fill 90 99 -10 110 99 10 minecraft:grass_block", "clear @a",
					"give @a lemopemodv2:tableau_quetes", "execute as @a at @s run tp @s 100.5 100 4.5 180 0"}, null},
			{700, new String[]{}, "g12_panneau_face"},
			{740, new String[]{"execute as @a at @s run tp @s 98 100 2.6 -145 0"}, "g13_panneau_cote"},
			{780, new String[]{"execute as @a at @s run tp @s 103.5 101 -3.5 45 10"}, "g14_panneau_dos"},
			{820, new String[]{"execute as @a at @s run tp @s 100.5 104 9.5 180 25"}, "g15_quatre_directions"},
	};

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		IntegratedServer s = mc.getIntegratedServer();
		if (mc.player == null || mc.world == null || s == null)
			return;
		tic++;
		mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
		for (Object[] et : ETAPES) {
			int t = (Integer) et[0];
			if (tic == t) {
				if (mc.currentScreen != null && !(mc.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen))
					mc.displayGuiScreen(null);
				for (String c : (String[]) et[1])
					EssaiVisuel.cmd(s, c);
				EssaiVisuel.log("guilde etape " + t);
			}
			if (et[2] != null && tic == t + 30) {
				mc.gameSettings.hideGUI = false;
				EssaiVisuel.capture(mc, et[2] + "_a");
			}
		}
		if (tic == 685)
			s.execute(() -> essaiPanneau(s.getPlayerList().getPlayers().get(0)));
		if (tic == 870) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}

	/** Pose et casse le panneau comme un joueur : quatre morceaux, un seul objet rendu, rien en creatif. */
	private static void essaiPanneau(ServerPlayerEntity p) {
		ServerWorld w = p.getServerWorld();
		for (Direction d : Direction.Plane.HORIZONTAL)
			for (int m = 0; m < 5; m++) {
				boolean creatif = m == 4;
				BlockPos b = new BlockPos(100, 100, 0);
				GuildeModule.tableau.poser(w, b, d, 3);
				int poses = morceaux(w, b);
				BlockPos casse = null;
				int k = 0;
				for (BlockPos q : BlockPos.getAllInBoxMutable(b.add(-1, 0, -1), b.add(1, 1, 1)))
					if (w.getBlockState(q).getBlock() == GuildeModule.tableau && k++ == (creatif ? 3 : m))
						casse = q.toImmutable();
				p.setGameType(creatif ? GameType.CREATIVE : GameType.SURVIVAL);
				if (casse != null)
					p.interactionManager.tryHarvestBlock(casse);
				int objets = 0;
				for (ItemEntity i : w.getEntitiesWithinAABB(ItemEntity.class, new AxisAlignedBB(b).grow(4), ItemEntity::isAlive)) {
					objets += i.getItem().getCount();
					i.remove();
				}
				verdict("casser " + d + " " + m, poses == 4 && morceaux(w, b) == 0 && objets == (creatif ? 0 : 1),
						poses + " poses, " + morceaux(w, b) + " restes, " + objets + " objets");
			}
		p.setGameType(GameType.CREATIVE);
		// avec l'objet : contre un mur a droite, il s'etend a gauche ; dans un trou d'un bloc, il ne se pose pas
		p.rotationYaw = 180;
		BlockPos sol = new BlockPos(100, 99, 0);
		w.setBlockState(sol.add(1, 1, 0), Blocks.STONE.getDefaultState());
		verdict("poser contre un mur", clic(p, sol) && morceaux(w, sol.up()) == 4, morceaux(w, sol.up()));
		w.destroyBlock(sol.up(), false);
		w.setBlockState(sol.add(-1, 1, 0), Blocks.STONE.getDefaultState());
		verdict("poser sans place", !clic(p, sol) && morceaux(w, sol.up()) == 0, morceaux(w, sol.up()));
		w.setBlockState(sol.add(1, 1, 0), Blocks.AIR.getDefaultState());
		w.setBlockState(sol.add(-1, 1, 0), Blocks.AIR.getDefaultState());
		verdict("poser au sol", clic(p, sol) && morceaux(w, sol.up()) == 4, morceaux(w, sol.up()));
		// les autres directions, pour la derniere capture
		GuildeModule.tableau.poser(w, new BlockPos(96, 100, -1), Direction.EAST, 3);
		GuildeModule.tableau.poser(w, new BlockPos(105, 100, -2), Direction.WEST, 3);
		GuildeModule.tableau.poser(w, new BlockPos(108, 100, 0), Direction.NORTH, 3);
	}

	private static boolean clic(ServerPlayerEntity p, BlockPos sol) {
		ItemStack s = new ItemStack(GuildeModule.tableau);
		return s.onItemUse(new ItemUseContext(p, Hand.MAIN_HAND, new BlockRayTraceResult(Vector3d.copyCentered(sol).add(0, 0.5, 0), Direction.UP, sol, false)))
				.isSuccessOrConsume();
	}

	private static int morceaux(ServerWorld w, BlockPos b) {
		int n = 0;
		for (BlockPos q : BlockPos.getAllInBoxMutable(b.add(-2, -1, -2), b.add(2, 3, 2)))
			if (w.getBlockState(q).getBlock() == GuildeModule.tableau)
				n++;
		return n;
	}

	private static void verdict(String quoi, boolean ok, Object detail) {
		EssaiVisuel.log("PANNEAU " + quoi + (ok ? " OK " : " ECHEC ") + detail);
	}
}
