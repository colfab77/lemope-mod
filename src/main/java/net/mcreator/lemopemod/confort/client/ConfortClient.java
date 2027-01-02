package net.mcreator.lemopemod.confort.client;

import net.minecraft.item.ItemGroup;
import net.minecraft.client.gui.screen.inventory.CreativeScreen;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.GuiContainerEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.Slot;
import net.minecraft.inventory.container.Container;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.client.HudPlace;
import net.mcreator.lemopemod.ui.client.BoussoleHud;
import net.mcreator.lemopemod.confort.Tri;
import net.mcreator.lemopemod.confort.Tombe;

import java.util.Locale;

import java.text.Normalizer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Cote joueur du confort : l'inscription et la boussole des tombes, les boutons « Trier » et la recherche des coffres. */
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

	/** La boussole vers la tombe la plus recente, tant qu'elle n'est pas videe. */
	@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
	public static class Boussole {
		@SubscribeEvent
		public static void hud(RenderGameOverlayEvent.Post e) {
			Minecraft mc = Minecraft.getInstance();
			BlockPos but = Tombe.Boussole.pos;
			if (e.getType() != RenderGameOverlayEvent.ElementType.ALL || but == null || mc.player == null || mc.world == null || mc.currentScreen != null
					|| mc.gameSettings.hideGUI)
				return;
			String t;
			if (Tombe.Boussole.monde.equals(mc.world.getDimensionKey().getLocation().toString())) {
				int dy = but.getY() - mc.player.getPosition().getY();
				t = BoussoleHud.fleche(but) + "  Ta tombe  " + (int) BoussoleHud.distance(but) + " m"
						+ (Math.abs(dy) < 5 ? "" : dy > 0 ? ", " + dy + " plus haut" : ", " + -dy + " plus bas");
			} else
				t = "Ta tombe : " + Tombe.nomDuMonde(Tombe.Boussole.monde);
			BoussoleHud.bandeau(e.getMatrixStack(), HudPlace.TOMBE, e.getWindow(), t, 0xFF5CC8D8, 0xFFC8F0F6);
		}
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
	public static class Fenetres {
		private static Recherche recherche;
		/** Fin a droite et haut des trois lignes du joueur, dans l'onglet inventaire du mode creatif. */
		private static final int SAC_CREATIF_DROITE = 170, SAC_CREATIF_HAUT = 54;

		@SubscribeEvent
		public static void ouverture(GuiScreenEvent.InitGuiEvent.Post e) {
			if (!(e.getGui() instanceof ContainerScreen))
				return;
			ContainerScreen<?> g = (ContainerScreen<?>) e.getGui();
			Container c = g.getContainer();
			if (g instanceof CreativeScreen) {
				// l'inventaire en creatif : le bouton n'apparait que sur son onglet (voir Bouton.render)
				if (PlaceBoutons.INVENTAIRE.visible()) {
					int[] p = PlaceBoutons.INVENTAIRE.place(PlaceBoutons.INVENTAIRE.origine(0, 0, SAC_CREATIF_DROITE, SAC_CREATIF_HAUT), g.getXSize(), g.getYSize());
					e.addWidget(new Bouton(g, p[0], p[1], PlaceBoutons.INVENTAIRE.nom, true));
				}
				return;
			}
			boolean coffre = Tri.triable(c);
			if (!coffre && !(g instanceof InventoryScreen))
				return;
			int[] r = reperes(c);
			if (r == null)
				return;
			if (!coffre) {
				bouton(e, g, PlaceBoutons.INVENTAIRE, r, true);
				return;
			}
			bouton(e, g, PlaceBoutons.COFFRE, r, false);
			bouton(e, g, PlaceBoutons.SAC, r, true);
			String ecrit = recherche != null && recherche.fenetre == g ? recherche.getText() : ""; // la fenetre du jeu a change de taille
			recherche = null;
			if (!PlaceBoutons.CHERCHER.visible())
				return;
			int[] p = PlaceBoutons.CHERCHER.place(PlaceBoutons.CHERCHER.origine(r[0], r[1], r[2], r[3]), g.getXSize(), g.getYSize());
			recherche = new Recherche(g, p[0], p[1]);
			recherche.setText(ecrit);
			e.addWidget(recherche);
		}

		private static void bouton(GuiScreenEvent.InitGuiEvent.Post e, ContainerScreen<?> g, PlaceBoutons b, int[] r, boolean joueur) {
			if (b.visible()) {
				int[] p = b.place(b.origine(r[0], r[1], r[2], r[3]), g.getXSize(), g.getYSize());
				e.addWidget(new Bouton(g, p[0], p[1], b.nom, joueur));
			}
		}

		/** Fin a droite et haut des cases du coffre, puis de l'inventaire du joueur ; null si l'un des deux manque. */
		private static int[] reperes(Container c) {
			int[] r = {0, Integer.MAX_VALUE, 0, Integer.MAX_VALUE};
			for (Slot s : c.inventorySlots) {
				if (s.inventory instanceof PlayerInventory && s.getSlotIndex() >= 36)
					continue; // armure et main gauche
				int i = s.inventory instanceof PlayerInventory ? 2 : 0;
				r[i] = Math.max(r[i], s.xPos + 17);
				r[i + 1] = Math.min(r[i + 1], s.yPos);
			}
			return r[1] == Integer.MAX_VALUE || r[3] == Integer.MAX_VALUE ? null : r;
		}

		/** Clic molette : trie le coffre ou l'inventaire, selon l'endroit vise. En creatif, sur un objet, Minecraft garde sa copie. */
		@SubscribeEvent
		public static void molette(GuiScreenEvent.MouseClickedEvent.Pre e) {
			Minecraft mc = Minecraft.getInstance();
			if (e.getButton() != 2 || !(e.getGui() instanceof ContainerScreen) || mc.player == null || !mc.player.inventory.getItemStack().isEmpty())
				return;
			ContainerScreen<?> g = (ContainerScreen<?>) e.getGui();
			Container c = g.getContainer();
			boolean coffre = Tri.triable(c);
			double x = e.getMouseX() - g.getGuiLeft(), y = e.getMouseY() - g.getGuiTop();
			boolean creatif = g instanceof CreativeScreen && ongletInventaire((CreativeScreen) g);
			if (!coffre && !creatif && !(g instanceof InventoryScreen) || x < 0 || y < 0 || x >= g.getXSize() || y >= g.getYSize())
				return;
			if (mc.player.abilities.isCreativeMode)
				for (Slot s : c.inventorySlots)
					if (s.getHasStack() && x >= s.xPos - 1 && x < s.xPos + 17 && y >= s.yPos - 1 && y < s.yPos + 17)
						return;
			int[] r = creatif ? null : reperes(c);
			Tri.demander(c, !coffre || r != null && y >= r[3] - 13);
			mc.getSoundHandler().play(SimpleSound.master(SoundEvents.UI_BUTTON_CLICK, 1));
			e.setCanceled(true);
		}

		/** Pendant qu'on ecrit, les lettres vont a la recherche : E ne ferme pas le coffre, les chiffres ne deplacent rien. */
		@SubscribeEvent
		public static void touche(GuiScreenEvent.KeyboardKeyPressedEvent.Pre e) {
			if (recherche == null || recherche.fenetre != e.getGui() || !recherche.isFocused() || e.getKeyCode() == 256)
				return;
			recherche.keyPressed(e.getKeyCode(), e.getScanCode(), e.getModifiers());
			e.setCanceled(true);
		}

		/** Les cases qui ne correspondent pas a la recherche s'assombrissent. */
		@SubscribeEvent
		public static void cases(GuiContainerEvent.DrawForeground e) {
			if (recherche == null || recherche.fenetre != e.getGuiContainer())
				return;
			String mots = simple(recherche.getText().trim());
			if (mots.isEmpty())
				return;
			int voile = e.getGuiContainer() instanceof LemopeScreen ? 0xC8100A06 : 0xC88B8B8B;
			RenderSystem.disableDepthTest();
			for (Slot s : e.getGuiContainer().getContainer().inventorySlots)
				if (!correspond(s.getStack(), mots))
					Screen.fill(e.getMatrixStack(), s.xPos, s.yPos, s.xPos + 16, s.yPos + 16, voile);
			RenderSystem.enableDepthTest();
		}

		/** Les fenetres de Minecraft ne montrent pas la bulle de nos boutons : on la dessine ici. */
		@SubscribeEvent
		public static void bulle(GuiScreenEvent.DrawScreenEvent.Post e) {
			if (!(e.getGui() instanceof ContainerScreen))
				return;
			for (Object b : e.getGui().getEventListeners())
				if (b instanceof Bouton && ((Bouton) b).isHovered())
					e.getGui().renderTooltip(e.getMatrixStack(), new StringTextComponent(((Bouton) b).aide), e.getMouseX(), e.getMouseY());
		}
	}

	private static boolean ongletInventaire(CreativeScreen g) {
		return g.getSelectedTabIndex() == ItemGroup.INVENTORY.getIndex();
	}

	/** Sans accents ni majuscules. */
	public static String simple(String s) {
		return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").replace("œ", "oe").replace("Œ", "oe").toLowerCase(Locale.ROOT);
	}

	/** Le nom de cet objet contient-il tous ces mots ? */
	public static boolean correspond(ItemStack s, String mots) {
		if (s.isEmpty())
			return false;
		String nom = simple(s.getDisplayName().getString());
		for (String m : mots.split(" +"))
			if (!nom.contains(m))
				return false;
		return true;
	}

	/** Le champ « Chercher » d'un coffre. */
	@OnlyIn(Dist.CLIENT)
	private static class Recherche extends TextFieldWidget {
		private final ContainerScreen<?> fenetre;

		Recherche(ContainerScreen<?> g, int dx, int dy) {
			super(Minecraft.getInstance().fontRenderer, g.getGuiLeft() + dx, g.getGuiTop() + dy + 1, 67, 10, new StringTextComponent("Chercher"));
			this.fenetre = g;
			setMaxStringLength(30);
		}

		@Override
		public void renderButton(MatrixStack ms, int sx, int sy, float pt) {
			super.renderButton(ms, sx, sy, pt);
			if (getText().isEmpty() && !isFocused())
				Minecraft.getInstance().fontRenderer.drawString(ms, "Chercher", x + 4, y + 1, 0xFF8A8A8A);
		}
	}

	/** Le dessin du bouton de tri : trois traits de plus en plus courts, sans cadre tant qu'on ne le vise pas. */
	static void icone(MatrixStack ms, int x, int y, boolean sombre, boolean vise) {
		if (vise)
			Screen.fill(ms, x, y, x + 9, y + 9, sombre ? 0xFF5A3E26 : 0xFFF0F0F0);
		int c = vise ? sombre ? 0xFFFFE0A0 : 0xFF303030 : sombre ? 0xFF9A7A50 : 0xFF707070;
		for (int i = 0; i < 3; i++)
			Screen.fill(ms, x + 1, y + 1 + i * 3, x + 8 - i * 2, y + 2 + i * 3, c);
	}

	/** Le petit bouton de tri. */
	@OnlyIn(Dist.CLIENT)
	private static class Bouton extends Button {
		private final ContainerScreen<?> fenetre;
		private final int dx;
		private final String aide;

		Bouton(ContainerScreen<?> g, int dx, int dy, String nom, boolean joueur) {
			super(g.getGuiLeft() + dx, g.getGuiTop() + dy, 9, 9, new StringTextComponent(nom), b -> Tri.demander(g.getContainer(), joueur));
			this.fenetre = g;
			this.dx = dx;
			this.aide = nom + " (ou clic molette)";
		}

		@Override
		public void render(MatrixStack ms, int sx, int sy, float pt) {
			x = fenetre.getGuiLeft() + dx; // le livre de recettes de Minecraft decale la fenetre
			if (fenetre instanceof CreativeScreen)
				visible = ongletInventaire((CreativeScreen) fenetre);
			super.render(ms, sx, sy, pt);
		}

		@Override
		public void renderButton(MatrixStack ms, int sx, int sy, float pt) {
			icone(ms, x, y, fenetre instanceof LemopeScreen, isHovered());
		}
	}
}
