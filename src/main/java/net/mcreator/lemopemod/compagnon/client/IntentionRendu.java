package net.mcreator.lemopemod.compagnon.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.compagnon.Ligavox;
import net.mcreator.lemopemod.compagnon.Compagnon;
import net.mcreator.lemopemod.compagnon.Cerveau;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * L'icone d'intention au-dessus de la tete d'un compagnon : ce qu'il fait en ce moment (epee : combat, pioche : mine...).
 * Seul son maitre la voit. Collier Ligavox en main : l'icone et le mot. Sinon : l'icone seule, et rien quand il suit
 * tranquillement. A appeler a la fin du render() de chaque moteur de rendu de compagnon.
 */
@OnlyIn(Dist.CLIENT)
public final class IntentionRendu {
	private IntentionRendu() {
	}

	public static void dessiner(Compagnon c, MatrixStack ms, IRenderTypeBuffer buffer, EntityRendererManager rm) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || c.inerte() || c.enVoyage() || !c.isOwner(mc.player) || mc.player.getDistanceSq(c) > 32 * 32)
			return;
		int i = c.intention();
		boolean collier = mc.player.getHeldItemMainhand().getItem() instanceof Ligavox || mc.player.getHeldItemOffhand().getItem() instanceof Ligavox;
		if (!collier && (i == Cerveau.I_REPOS || i == Cerveau.I_SUIT))
			return;
		String txt = Cerveau.ICONES[i] + (collier ? " " + Cerveau.NOMS_INTENTION[i] : "");
		ms.push();
		ms.translate(0, c.getHeight() + 0.4, 0);
		ms.rotate(rm.getCameraOrientation());
		ms.scale(-0.028F, -0.028F, 0.028F);
		Matrix4f m = ms.getLast().getMatrix();
		FontRenderer font = mc.fontRenderer;
		float x = -font.getStringWidth(txt) / 2F;
		font.renderString(txt, x + 1, 1, 0xFF202020, false, m, buffer, false, 0, 0xF000F0);
		font.renderString(txt, x, 0, 0xFF000000 | Cerveau.COULEURS[i], false, m, buffer, false, 0, 0xF000F0);
		ms.pop();
	}
}
