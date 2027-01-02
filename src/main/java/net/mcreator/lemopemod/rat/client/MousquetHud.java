package net.mcreator.lemopemod.rat.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.HudPlace;
import net.mcreator.lemopemod.rat.ArmesRats;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Le chargement du mousquet, sous le viseur : un petit canon de laiton qui se remplit (trois crans : poudre, balle, baguette), puis
 * une balle doree tant que l'arme est chargee.
 */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public final class MousquetHud {
	private static final int CONTOUR = 0xB0100A06, FOND = 0x70000000, LAITON = 0xFFC8913A, REFLET = 0xFFF2CE78, CRAN = 0x80FFE9B0, PRET = 0xFFFFE08A;

	private MousquetHud() {
	}

	@SubscribeEvent
	public static void dessiner(RenderGameOverlayEvent.Post e) {
		Minecraft mc = Minecraft.getInstance();
		PlayerEntity p = mc.player;
		if (e.getType() != RenderGameOverlayEvent.ElementType.ALL || p == null || mc.currentScreen != null || mc.gameSettings.hideGUI)
			return;
		ItemStack s = p.getHeldItemMainhand().getItem() == ArmesRats.mousquet ? p.getHeldItem(Hand.MAIN_HAND) : p.getHeldItem(Hand.OFF_HAND);
		if (s.getItem() != ArmesRats.mousquet)
			return;
		boolean charge = ArmesRats.Mousquet.charge(s), enCours = p.isHandActive() && p.getActiveItemStack().getItem() == ArmesRats.mousquet && !charge;
		if (!charge && !enCours)
			return;
		MatrixStack ms = e.getMatrixStack();
		if (!HudPlace.debut(ms, HudPlace.MOUSQUET, e.getWindow().getScaledWidth(), e.getWindow().getScaledHeight()))
			return;
		float part = charge ? 1 : Math.min(1, (p.getItemInUseMaxCount() + e.getPartialTicks()) / ArmesRats.Mousquet.CHARGER);
		if (enCours && part < 1) {
			AbstractGui.fill(ms, 1, 1, 23, 6, CONTOUR);
			AbstractGui.fill(ms, 2, 2, 22, 5, FOND);
			int l = (int) (20 * part);
			AbstractGui.fill(ms, 2, 2, 2 + l, 5, LAITON);
			AbstractGui.fill(ms, 2, 2, 2 + l, 3, REFLET);
			AbstractGui.fill(ms, 8, 2, 9, 5, CRAN);
			AbstractGui.fill(ms, 15, 2, 16, 5, CRAN);
		} else {
			// la balle : un petit rond dore, qui palpite tant qu'on garde encore le clic
			int c = enCours && p.ticksExisted % 8 < 4 ? REFLET : PRET;
			AbstractGui.fill(ms, 10, 0, 14, 7, CONTOUR);
			AbstractGui.fill(ms, 9, 1, 15, 6, CONTOUR);
			AbstractGui.fill(ms, 11, 1, 13, 6, c);
			AbstractGui.fill(ms, 10, 2, 14, 5, c);
			AbstractGui.fill(ms, 11, 2, 12, 3, 0xFFFFFFFF);
		}
		HudPlace.fin(ms);
	}
}
