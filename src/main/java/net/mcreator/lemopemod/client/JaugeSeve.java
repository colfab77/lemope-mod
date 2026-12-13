package net.mcreator.lemopemod.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.elfe.ArcsSylve;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Jauge de seve de l'Arc de la Sylve (retour du 13 decembre : « un HUD discret et propre » a la place du gros message).
 * Une fine barre verte sous le viseur, seulement quand on tient l'arc : la seve restante, un trait par tir possible.
 * Elle palit quand l'arc est plein et devient rouge quand il ne reste plus de quoi tirer.
 */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public final class JaugeSeve {
	private static final int L = 41, H = 3;

	private JaugeSeve() {
	}

	@SubscribeEvent
	public static void dessiner(RenderGameOverlayEvent.Post e) {
		if (e.getType() != RenderGameOverlayEvent.ElementType.CROSSHAIRS)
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
		int x = e.getWindow().getScaledWidth() / 2 - L / 2, y = e.getWindow().getScaledHeight() / 2 + 10;
		boolean plein = seve >= max, vide = seve < cout;
		int a = plein ? 0x60 : 0xC0; // pale quand l'arc est plein
		AbstractGui.fill(ms, x - 1, y - 1, x + L + 1, y + H + 1, (a << 24) | 0x101810);
		int rempli = Math.round(L * seve / (float) max);
		int couleur = vide ? 0xD04A3A : 0x6FE04A;
		AbstractGui.fill(ms, x, y, x + rempli, y + H, (a << 24) | couleur);
		AbstractGui.fill(ms, x, y, x + rempli, y + 1, (a << 24) | (vide ? 0xF08070 : 0xB8F8A0)); // reflet
		// un petit trait sombre a chaque tir possible
		for (int s = cout; s < seve && cout > 0; s += cout) {
			int tx = x + Math.round(L * s / (float) max);
			AbstractGui.fill(ms, tx, y, tx + 1, y + H, (a << 24) | 0x2A5A20);
		}
	}
}
