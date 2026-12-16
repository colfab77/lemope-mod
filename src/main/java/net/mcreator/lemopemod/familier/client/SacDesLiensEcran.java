package net.mcreator.lemopemod.familier.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.familier.SacDesLiens;
import net.mcreator.lemopemod.familier.Familiers;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Fenetre du sac des liens : une rangee de 9 cases pour les orbes. */
@OnlyIn(Dist.CLIENT)
public class SacDesLiensEcran extends LemopeScreen<SacDesLiens.Menu> {
	public SacDesLiensEcran(SacDesLiens.Menu menu, PlayerInventory inv, ITextComponent titre) {
		super(menu, inv, titre, Theme.VIDE, "Sac des liens", 182, 157);
		for (int i = 0; i < SacDesLiens.PLACES; i++)
			hint(i, "Pose ici une orbe des liens");
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		LemopeUI.smallCentered(ms, font, "seules les orbes des liens tiennent ici", 91, 12, theme.muted);
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Enregistrement {
		@SubscribeEvent
		public static void client(FMLClientSetupEvent event) {
			event.enqueueWork(() -> ScreenManager.registerFactory(Familiers.menuSac, SacDesLiensEcran::new));
		}
	}
}
