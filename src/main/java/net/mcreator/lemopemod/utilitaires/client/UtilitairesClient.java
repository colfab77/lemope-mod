package net.mcreator.lemopemod.utilitaires.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.Direction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.Minecraft;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.utilitaires.Utilitaires;
import net.mcreator.lemopemod.utilitaires.EtabliMenu;
import net.mcreator.lemopemod.utilitaires.Etabli;
import net.mcreator.lemopemod.utilitaires.CoffreTri;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.client.Decor;

import java.util.Map;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Cote joueur des utilitaires : les deux fenetres, et les objets couches sur le plateau des etablis. */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class UtilitairesClient {
	@SubscribeEvent
	public static void setup(FMLClientSetupEvent event) {
		RenderTypeLookup.setRenderLayer(Utilitaires.lanterne, RenderType.getCutout());
		RenderTypeLookup.setRenderLayer(Utilitaires.ancre, RenderType.getCutout());
		RenderTypeLookup.setRenderLayer(net.mcreator.lemopemod.village.VillageModule.reverbere, RenderType.getCutout());
		ClientRegistry.bindTileEntityRenderer(Utilitaires.etabliTE, Plateau::new);
		event.enqueueWork(() -> {
			ScreenManager.registerFactory(net.mcreator.lemopemod.village.VillageModule.boiteMenu, net.mcreator.lemopemod.village.client.RelaisScreen.Boite::new);
			ScreenManager.registerFactory(Utilitaires.coffreTriMenu, FenetreTri::new);
			ScreenManager.registerFactory(Utilitaires.etabliMenu, FenetreEtabli::new);
		});
	}

	/** Le contenu des coffres relies vient d'arriver. */
	public static void recevoir(EtabliMenu.Stock m) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || !(mc.player.openContainer instanceof EtabliMenu) || mc.player.openContainer.windowId != m.fenetre)
			return;
		EtabliMenu menu = (EtabliMenu) mc.player.openContainer;
		menu.coffresRelies = m.coffres;
		menu.proches.clear();
		for (Map.Entry<Integer, Integer> e : m.stock.entrySet())
			menu.proches.add(new ItemStack(Item.getItemById(e.getKey()), e.getValue()));
	}

	public static class FenetreTri extends LemopeScreen<CoffreTri.Menu> {
		public FenetreTri(CoffreTri.Menu menu, PlayerInventory inv, ITextComponent titre) {
			super(menu, inv, titre, Theme.HERBIER, "Coffre de tri", 176, 196);
		}

		@Override
		protected void addWidgets() {
			button(CoffreTri.RANGER, 7, 76, 79, "Ranger", LemopeButton.Style.PRINCIPAL).tooltip = "Envoie ce qui est ici dans les coffres voisins";
			button(CoffreTri.VIDER_LE_SAC, 90, 76, 79, "Vider mon sac", LemopeButton.Style.PRINCIPAL).tooltip = "Range ton sac, sauf la barre rapide";
		}
	}

	public static class FenetreEtabli extends LemopeScreen<EtabliMenu> {
		public FenetreEtabli(EtabliMenu menu, PlayerInventory inv, ITextComponent titre) {
			super(menu, inv, titre, Theme.FORGE, menu.relie ? "Établi relié" : "Établi d'artisan", 176, 178);
		}

		@Override
		protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
			Decor.icone(ms, Decor.Icone.DROITE, 95, 36, 16, theme.accent);
			if (container.relie) {
				int n = container.coffresRelies;
				LemopeUI.smallCentered(ms, font, n == 0 ? "Aucun coffre à 8 blocs" : n == 1 ? "1 coffre relié" : n + " coffres reliés", 131, 62,
						n == 0 ? theme.muted : theme.accent);
			}
		}
	}

	/** Les neuf objets de la grille, couches a leur place. */
	private static class Plateau extends TileEntityRenderer<Etabli.TE> {
		Plateau(TileEntityRendererDispatcher d) {
			super(d);
		}

		@Override
		public void render(Etabli.TE te, float pt, MatrixStack ms, IRenderTypeBuffer buf, int lumiere, int overlay) {
			BlockState s = te.getBlockState();
			if (te.getWorld() == null || !(s.getBlock() instanceof Etabli))
				return;
			Direction f = s.get(Etabli.FACING);
			int lum = WorldRenderer.getCombinedLight(te.getWorld(), te.getPos().up());
			ms.push();
			ms.translate(0.5, 1.012, 0.5);
			// le joueur qui l'a pose est devant : pour lui, la grille est a l'endroit
			ms.rotate(Vector3f.YP.rotationDegrees(-f.getHorizontalAngle()));
			for (int i = 0; i < 9; i++) {
				ItemStack o = te.cases.getStackInSlot(i);
				if (o.isEmpty())
					continue;
				ms.push();
				ms.translate((i % 3 - 1) * 0.1875, 0, (i / 3 - 1) * 0.1875);
				ms.rotate(Vector3f.XP.rotationDegrees(-90));
				ms.scale(0.17f, 0.17f, 0.17f);
				Minecraft.getInstance().getItemRenderer().renderItem(o, ItemCameraTransforms.TransformType.FIXED, lum, overlay, ms, buf);
				ms.pop();
			}
			ms.pop();
		}
	}
}
