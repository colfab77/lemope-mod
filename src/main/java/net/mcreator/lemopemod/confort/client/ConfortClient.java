package net.mcreator.lemopemod.confort.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.inventory.container.Slot;
import net.minecraft.inventory.container.Container;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.confort.Tri;
import net.mcreator.lemopemod.confort.Tombe;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Cote joueur du confort : l'inscription des tombes et le bouton « Trier » des coffres de Minecraft. */
public final class ConfortClient {
	private ConfortClient() {
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
	public static class Demarrage {
		@SubscribeEvent
		public static void setup(FMLClientSetupEvent event) {
			ClientRegistry.bindTileEntityRenderer(Tombe.tombeTE, TombeRendu::new);
		}
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
	public static class Fenetres {
		/** Le bouton se met au-dessus de l'inventaire du joueur, a droite : la place y est libre dans tous les coffres. */
		@SubscribeEvent
		public static void ouverture(GuiScreenEvent.InitGuiEvent.Post e) {
			if (!(e.getGui() instanceof ContainerScreen))
				return;
			ContainerScreen<?> g = (ContainerScreen<?>) e.getGui();
			Container c = g.getContainer();
			if (!Tri.triable(c))
				return;
			int droite = 0, haut = Integer.MAX_VALUE;
			for (Slot s : c.inventorySlots)
				if (s.inventory instanceof PlayerInventory) {
					droite = Math.max(droite, s.xPos + 17);
					haut = Math.min(haut, s.yPos);
				}
			if (haut != Integer.MAX_VALUE)
				e.addWidget(new BoutonTri(g.getGuiLeft() + droite - 36, g.getGuiTop() + haut - 13, c));
		}
	}

	/** Un petit bouton gris, dans le style des coffres de Minecraft. */
	@OnlyIn(Dist.CLIENT)
	private static class BoutonTri extends Button {
		BoutonTri(int x, int y, Container c) {
			super(x, y, 36, 11, new StringTextComponent("Trier"), b -> Tri.demander(c));
		}

		@Override
		public void renderButton(MatrixStack ms, int sx, int sy, float pt) {
			FontRenderer f = Minecraft.getInstance().fontRenderer;
			boolean vise = isHovered();
			fill(ms, x, y, x + width, y + height, vise ? 0xFFFFFFFF : 0xFF555555);
			fill(ms, x + 1, y + 1, x + width - 1, y + height - 1, 0xFFDDDDDD);
			fill(ms, x + 2, y + 2, x + width - 1, y + height - 1, 0xFF8B8B8B);
			fill(ms, x + 2, y + 2, x + width - 2, y + height - 2, vise ? 0xFFB4BEDC : 0xFFB6B6B6);
			String t = getMessage().getString();
			f.drawString(ms, t, x + (width - f.getStringWidth(t)) / 2f, y + 2, 0xFF303030);
		}
	}
}
