package net.mcreator.lemopemod.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.HudPlace;
import net.mcreator.lemopemod.elfe.ArcsSylve;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Jauge de seve de l'Arc de la Sylve, en petit anneau (retour du 13 decembre au soir : « un rond, beaucoup plus petit,
 * a un endroit plus discret »). Elle se place a droite de la barre d'objets, loin du viseur, seulement quand on tient l'arc.
 * L'anneau se remplit dans le sens des aiguilles d'une montre depuis le haut, palit quand l'arc est plein
 * et devient rouge quand il ne reste plus de quoi tirer.
 */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public final class JaugeSeve {
	private static final float R_EXT = 4.6f, R_INT = 2.6f;
	private static final int D = 11;

	private JaugeSeve() {
	}

	@SubscribeEvent
	public static void dessiner(RenderGameOverlayEvent.Post e) {
		if (e.getType() != RenderGameOverlayEvent.ElementType.ALL)
			return;
		Minecraft mc = Minecraft.getInstance();
		PlayerEntity p = mc.player;
		if (p == null || p.isSpectator() || ArcsSylve.arc == null || mc.gameSettings.hideGUI)
			return;
		ItemStack arc = p.getHeldItemMainhand().getItem() == ArcsSylve.arc ? p.getHeldItemMainhand()
				: p.getHeldItemOffhand().getItem() == ArcsSylve.arc ? p.getHeldItemOffhand() : ItemStack.EMPTY;
		if (arc.isEmpty())
			return;
		int seve = ArcsSylve.ArcSylveItem.seve(arc), max = ArcsSylve.ArcSylveItem.SEVE_MAX, cout = ArcsSylve.ArcSylveItem.cout(arc);
		MatrixStack ms = e.getMatrixStack();
		// a droite de la barre d'objets par defaut, apres la place de l'indicateur d'attaque (deplacable : HudPlace)
		if (!HudPlace.debut(ms, HudPlace.SEVE, e.getWindow().getScaledWidth(), e.getWindow().getScaledHeight()))
			return;
		final int x0 = 0, y0 = 0;
		boolean plein = seve >= max, vide = seve < cout;
		int a = plein ? 0x50 : 0xB0;
		int couleur = vide ? 0xD04A3A : 0x6FE04A;
		float part = seve / (float) max;
		float c = (D - 1) / 2f;
		for (int i = 0; i < D; i++)
			for (int j = 0; j < D; j++) {
				float dx = i - c, dy = j - c;
				float r = (float) Math.sqrt(dx * dx + dy * dy);
				if (r > R_EXT || r < R_INT)
					continue;
				// angle depuis le haut, dans le sens des aiguilles d'une montre, de 0 a 1
				double ang = Math.atan2(dx, -dy) / (2 * Math.PI);
				if (ang < 0)
					ang += 1;
				int col = ang < part ? couleur : 0x1A261A;
				AbstractGui.fill(ms, x0 + i, y0 + j, x0 + i + 1, y0 + j + 1, (a << 24) | col);
			}
		HudPlace.fin(ms);
	}
}
