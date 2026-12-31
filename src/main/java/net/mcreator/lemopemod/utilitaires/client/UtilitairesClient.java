package net.mcreator.lemopemod.utilitaires.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.Direction;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.gui.widget.TextFieldWidget;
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
import net.mcreator.lemopemod.crafts.client.CraftsScreen;
import net.mcreator.lemopemod.confort.client.ConfortClient;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.systems.RenderSystem;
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
		ClientRegistry.bindTileEntityRenderer(net.mcreator.lemopemod.village.VillageModule.pancarteTE, net.mcreator.lemopemod.village.client.PancarteRendu::new);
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
		menu.proches.addAll(m.stock);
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

	/** La fenetre des etablis ; pour l'etabli relie, le contenu des coffres est a droite, et on s'y sert. */
	public static class FenetreEtabli extends LemopeScreen<EtabliMenu> {
		private static final int X = 177, Y = 32, COLONNES = 5, LIGNES = 7;
		private TextFieldWidget champ;
		private int haut;

		public FenetreEtabli(EtabliMenu menu, PlayerInventory inv, ITextComponent titre) {
			super(menu, inv, titre, Theme.FORGE, menu.relie ? "Établi relié" : "Établi d'artisan", menu.relie ? 276 : 176, 178);
		}

		@Override
		protected void addWidgets() {
			LemopeButton b = new LemopeButton(guiLeft + 97, guiTop + 59, 70, 14, "Que fabriquer ?", LemopeButton.Style.PRINCIPAL, theme, x -> {
				if (minecraft.player.inventory.getItemStack().isEmpty()) // un objet tenu par la souris tomberait
					CraftsScreen.ouvrirFaisable(this);
			});
			b.tooltip = container.relie ? "Ce que tu peux faire avec ton sac et tes coffres" : "Ce que tu peux faire avec ton sac";
			addButton(b);
			if (!container.relie)
				return;
			String ecrit = champ == null ? "" : champ.getText();
			champ = new TextFieldWidget(font, guiLeft + X, guiTop + 19, COLONNES * 18, 11, new StringTextComponent("Chercher")) {
				@Override
				public void renderButton(MatrixStack ms, int mx, int my, float pt) {
					super.renderButton(ms, mx, my, pt);
					if (getText().isEmpty() && !isFocused())
						font.drawString(ms, "Chercher", x + 4, y + 2, 0xFF8A8A8A);
				}
			};
			champ.setMaxStringLength(30);
			champ.setText(ecrit);
			champ.setResponder(t -> haut = 0);
			addButton(champ);
		}

		/** Les lignes de la liste qui correspondent a la recherche. */
		private List<Integer> lignes() {
			String mots = champ == null ? "" : ConfortClient.simple(champ.getText().trim());
			List<Integer> l = new ArrayList<>();
			for (int i = 0; i < container.proches.size(); i++)
				if (mots.isEmpty() || ConfortClient.correspond(container.proches.get(i), mots))
					l.add(i);
			haut = Math.max(0, Math.min(haut, (l.size() + COLONNES - 1) / COLONNES - LIGNES));
			return l;
		}

		/** La ligne de la liste sous la souris, -1 sur une case vide, -2 hors de la liste. */
		private int vise(double mx, double my) {
			double x = mx - guiLeft - X, y = my - guiTop - Y;
			if (!container.relie || x < 0 || y < 0 || x >= COLONNES * 18 || y >= LIGNES * 18)
				return -2;
			List<Integer> l = lignes();
			int k = (haut + (int) y / 18) * COLONNES + (int) x / 18;
			return k < l.size() ? l.get(k) : -1;
		}

		@Override
		public boolean mouseClicked(double mx, double my, int bouton) {
			if (champ != null && champ.isFocused() && !champ.isMouseOver(mx, my))
				champ.setFocused2(false);
			int n = vise(mx, my);
			if (n == -2 || bouton > 1)
				return super.mouseClicked(mx, my, bouton);
			if (n >= 0 || !minecraft.player.inventory.getItemStack().isEmpty())
				Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new EtabliMenu.ClicListe(container.windowId, n, n < 0 ? ItemStack.EMPTY : container.proches.get(n),
						bouton == 1, hasShiftDown()));
			return true;
		}

		@Override
		public boolean mouseScrolled(double mx, double my, double d) {
			if (vise(mx, my) == -2)
				return super.mouseScrolled(mx, my, d);
			haut -= (int) Math.signum(d);
			lignes();
			return true;
		}

		/** Pendant qu'on ecrit, E ne ferme pas la fenetre. */
		@Override
		public boolean keyPressed(int touche, int scan, int mods) {
			if (champ != null && champ.isFocused() && touche != 256) {
				champ.keyPressed(touche, scan, mods);
				return true;
			}
			return super.keyPressed(touche, scan, mods);
		}

		@Override
		protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
			Decor.icone(ms, Decor.Icone.DROITE, 95, 36, 16, theme.accent);
			if (!container.relie)
				return;
			for (int i = 0; i < COLONNES * LIGNES; i++)
				LemopeUI.slot(ms, X + i % COLONNES * 18, Y + i / COLONNES * 18, theme, false);
		}

		@Override
		protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
			if (!container.relie)
				return;
			int c = X + COLONNES * 9, n = container.coffresRelies;
			LemopeUI.smallCentered(ms, font, n == 0 ? "Aucun coffre à 8 blocs" : n == 1 ? "Dans 1 coffre relié" : "Dans " + n + " coffres reliés", c, 11,
					n == 0 ? theme.muted : theme.accent);
			LemopeUI.smallCentered(ms, font, "Clic : prendre une pile", c, 161, theme.muted);
			LemopeUI.smallCentered(ms, font, "Maj + clic : dans le sac", c, 169, theme.muted);
			List<Integer> l = lignes();
			RenderSystem.enableDepthTest();
			for (int i = 0; i < COLONNES * LIGNES && i + haut * COLONNES < l.size(); i++) {
				ItemStack s = container.proches.get(l.get(i + haut * COLONNES));
				int x = X + 1 + i % COLONNES * 18, y = Y + 1 + i / COLONNES * 18, k = s.getCount();
				itemRenderer.renderItemAndEffectIntoGUI(s, x, y);
				itemRenderer.renderItemOverlayIntoGUI(font, s, x, y, k >= 1000 ? k / 1000 + "k" : k > 1 ? String.valueOf(k) : "");
			}
			RenderSystem.disableDepthTest();
			int lignes = (l.size() + COLONNES - 1) / COLONNES;
			if (lignes > LIGNES) { // ou l'on en est dans la liste
				int h = LIGNES * 18, t = Math.max(8, h * LIGNES / lignes);
				LemopeUI.rect(ms, X + COLONNES * 18 + 1, Y, 2, h, theme.slotBg);
				LemopeUI.rect(ms, X + COLONNES * 18 + 1, Y + (h - t) * haut / (lignes - LIGNES), 2, t, theme.accent);
			}
		}

		@Override
		protected void drawOverlay(MatrixStack ms, int mouseX, int mouseY) {
			int n = vise(mouseX, mouseY);
			if (n >= 0 && minecraft.player.inventory.getItemStack().isEmpty())
				renderTooltip(ms, container.proches.get(n), mouseX, mouseY);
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
