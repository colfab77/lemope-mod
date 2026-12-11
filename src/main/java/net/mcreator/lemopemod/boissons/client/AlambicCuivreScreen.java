package net.mcreator.lemopemod.boissons.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.boissons.Boissons;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Fenetre de l'alambic de cuivre. */
@OnlyIn(Dist.CLIENT)
public class AlambicCuivreScreen extends LemopeScreen<Boissons.AlambicMenu> {
	public AlambicCuivreScreen(Boissons.AlambicMenu menu, PlayerInventory inv, ITextComponent title) {
		super(menu, inv, title, Theme.ALCHIMIE, "Alambic de cuivre", 176, 186);
		hint(0, "Vin, cidre, moût de racine, bière des profondeurs, eau-de-vie");
		hint(1, "Additif (cendre de dragon...)");
		highlight(0);
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		double p = container.data.get(1) > 0 ? container.data.get(0) / (double) container.data.get(1) : 0;
		LemopeUI.bar(ms, 68, 44, 40, 4, p, 0xFFFFE08A, theme.accent, 0xFF6E4220, 0xFF1C140E);
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		boolean chaud = container.data.get(2) == 1;
		LemopeUI.smallCentered(ms, font, chaud ? "Chauffé" : "Il faut un feu dessous", 88, 76, chaud ? 0xFFFFB84D : 0xFFFF5A5A);
	}

	@Override
	protected void drawOverlay(MatrixStack ms, int mouseX, int mouseY) {
		if (isOver(mouseX, mouseY, 64, 36, 48, 20)) {
			List<ITextComponent> l = new ArrayList<>();
			l.add(new StringTextComponent("§6Recettes"));
			l.add(new StringTextComponent("§7Vin ou cidre → eau-de-vie"));
			l.add(new StringTextComponent("§7Moût de racine → alcool de racine"));
			l.add(new StringTextComponent("§7Bière des profondeurs → whisky des profondeurs"));
			l.add(new StringTextComponent("§7Eau-de-vie + cendre de dragon → feu de dragon"));
			net.minecraftforge.fml.client.gui.GuiUtils.drawHoveringText(ms, l, mouseX, mouseY, width, height, 240, font);
		}
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
	public static class Enregistrement {
		@SubscribeEvent
		public static void setup(FMLClientSetupEvent event) {
			event.enqueueWork(() -> ScreenManager.registerFactory(Boissons.alambicMenu, AlambicCuivreScreen::new));
		}
	}
}
