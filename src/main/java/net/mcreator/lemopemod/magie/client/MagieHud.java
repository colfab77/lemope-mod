package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.HudPlace;
import net.mcreator.lemopemod.magie.Sort;
import net.mcreator.lemopemod.magie.MagieJoueur;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Le petit cadre de la magie élémentaire, à gauche de la barre d'objets par défaut (déplaçable, voir HudPlace) :
 * le sort choisi, son coût, sa recharge, et le mana du grimoire.
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public final class MagieHud {
	private static final int W = 92, H = 30;

	private MagieHud() {
	}

	@SubscribeEvent
	public static void onOverlay(RenderGameOverlayEvent.Post e) {
		if (e.getType() != RenderGameOverlayEvent.ElementType.HOTBAR)
			return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.player.isSpectator() || MagieClient.etat.ecoles == 0 || !MagieClient.etat.grimoire)
			return;
		MatrixStack ms = e.getMatrixStack();
		FontRenderer f = mc.fontRenderer;
		if (!HudPlace.debut(ms, HudPlace.MAGIE, e.getWindow().getScaledWidth(), e.getWindow().getScaledHeight()))
			return;
		final int x = 0, y = 0;
		RenderSystem.enableBlend();
		Sort s = MagieClient.actif();
		int bord = s != null ? RoueMagieScreen.couleur(s.element, 0xFF) : 0xFF404050;
		AbstractGui.fill(ms, x - 1, y - 1, x + W + 1, y + H + 1, bord);
		AbstractGui.fill(ms, x, y, x + W, y + H, 0xD0100C14);
		if (s != null) {
			RoueMagieScreen.icone(ms, mc, s.element, x + 2, y + 2, 16);
			int rc = MagieClient.etat.recharges[s.ordinal()];
			if (rc > 0) {
				int hh = Math.min(16, (int) Math.ceil(rc / (float) Math.max(1, s.recharge) * 16));
				AbstractGui.fill(ms, x + 2, y + 18 - hh, x + 18, y + 18, 0xA0000000);
			}
			String nom = s.nom;
			while (f.getStringWidth(nom) > W - 24 && nom.length() > 3)
				nom = nom.substring(0, nom.length() - 2) + ".";
			f.drawStringWithShadow(ms, MagieJoueur.couleur(s.element) + nom, x + 21, y + 2, 0xFFFFFF);
			int cout = MagieClient.cout(s);
			String info = (MagieClient.etat.mana >= cout ? "§b" : "§c") + cout + " mana" + (rc > 0 ? " §7" + (rc + 19) / 20 + "s" : "");
			f.drawStringWithShadow(ms, info, x + 21, y + 11, 0xFFFFFF);
		} else
			f.drawStringWithShadow(ms, "§8Z : roue", x + 21, y + 6, 0xFFFFFF);
		// barre de mana
		float k = MagieClient.etat.max > 0 ? Math.min(1F, MagieClient.etat.mana / MagieClient.etat.max) : 0;
		AbstractGui.fill(ms, x + 2, y + 22, x + W - 2, y + 27, 0xFF0A1830);
		AbstractGui.fill(ms, x + 2, y + 22, x + 2 + (int) ((W - 4) * k), y + 27, 0xFF3AA0FF);
		AbstractGui.fill(ms, x + 2, y + 22, x + 2 + (int) ((W - 4) * k), y + 23, 0xFF9AD8FF);
		// les 8 cases de la roue en petit
		for (int i = 0; i < MagieJoueur.ROUE; i++) {
			Sort r = Sort.de(MagieClient.etat.roue[i]);
			int px = x + W - 4 - (MagieJoueur.ROUE - i) * 5;
			AbstractGui.fill(ms, px, y + 19, px + 4, y + 20, i == MagieClient.etat.actif ? 0xFFFFD040 : r != null ? RoueMagieScreen.couleur(r.element, 0xC0) : 0x60FFFFFF);
		}
		HudPlace.fin(ms);
	}
}
