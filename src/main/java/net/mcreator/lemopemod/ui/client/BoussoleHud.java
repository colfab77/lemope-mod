package net.mcreator.lemopemod.ui.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.MainWindow;
import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Le dessin commun des boussoles (quete, tombe) : une fleche vers un endroit, un nom et la distance, dans un petit bandeau. */
@OnlyIn(Dist.CLIENT)
public final class BoussoleHud {
	private static final String[] FLECHES = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};

	private BoussoleHud() {
	}

	/** Distance a plat, en blocs. */
	public static double distance(BlockPos but) {
		Minecraft mc = Minecraft.getInstance();
		double dx = but.getX() + 0.5 - mc.player.getPosX(), dz = but.getZ() + 0.5 - mc.player.getPosZ();
		return Math.sqrt(dx * dx + dz * dz);
	}

	/** La fleche a suivre, selon ou regarde le joueur. */
	public static String fleche(BlockPos but) {
		Minecraft mc = Minecraft.getInstance();
		double dx = but.getX() + 0.5 - mc.player.getPosX(), dz = but.getZ() + 0.5 - mc.player.getPosZ();
		if (dx * dx + dz * dz < 16)
			return "✦";
		float rel = MathHelper.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - mc.player.rotationYaw);
		return FLECHES[Math.floorMod(Math.round(rel / 45f), 8)];
	}

	/** Le bandeau, centre dans la place du HUD. */
	public static void bandeau(MatrixStack ms, HudPlace.Element place, MainWindow ecran, String texte, int trait, int couleur) {
		if (!HudPlace.debut(ms, place, ecran.getScaledWidth(), ecran.getScaledHeight()))
			return;
		FontRenderer font = Minecraft.getInstance().fontRenderer;
		int w = font.getStringWidth(texte) + 12, x = (place.w - w) / 2;
		AbstractGui.fill(ms, x, 0, x + w, 13, 0x90000000);
		AbstractGui.fill(ms, x, 12, x + w, 13, trait);
		font.drawStringWithShadow(ms, texte, x + 6, 3, couleur);
		HudPlace.fin(ms);
	}
}
