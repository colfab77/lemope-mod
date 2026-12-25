package net.mcreator.lemopemod.confort.client;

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
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.Slot;
import net.minecraft.inventory.container.Container;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.FontRenderer;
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

		@SubscribeEvent
		public static void ouverture(GuiScreenEvent.InitGuiEvent.Post e) {
			if (!(e.getGui() instanceof ContainerScreen))
				return;
			ContainerScreen<?> g = (ContainerScreen<?>) e.getGui();
			Container c = g.getContainer();
			if (g instanceof InventoryScreen) {
				// sous la case de resultat de la petite grille, la seule place libre
				e.addWidget(new Bouton(g, 133, 47, 36, "Trier", "Trier ton inventaire (pas la barre rapide)", c, true));
				return;
			}
			if (!Tri.triable(c))
				return;
			int droite = 0, haut = Integer.MAX_VALUE, bord = 0, premier = Integer.MAX_VALUE;
			for (Slot s : c.inventorySlots)
				if (s.inventory instanceof PlayerInventory) {
					droite = Math.max(droite, s.xPos + 17);
					haut = Math.min(haut, s.yPos);
				} else {
					bord = Math.max(bord, s.xPos + 17);
					premier = Math.min(premier, s.yPos);
				}
			if (haut == Integer.MAX_VALUE || premier == Integer.MAX_VALUE)
				return;
			// au-dessus de l'inventaire du joueur, a droite : un bouton pour ce qui est au-dessus, un pour ce qui est en dessous
			e.addWidget(new Bouton(g, droite - 83, haut - 13, 41, "Trier ↑", "Trier le coffre", c, false));
			e.addWidget(new Bouton(g, droite - 41, haut - 13, 41, "Trier ↓", "Trier ton inventaire (pas la barre rapide)", c, true));
			String ecrit = recherche != null && recherche.fenetre == g ? recherche.getText() : ""; // la fenetre du jeu a change de taille
			recherche = new Recherche(g, bord - 68, premier - 13);
			recherche.setText(ecrit);
			e.addWidget(recherche);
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

	/** Sans accents ni majuscules. */
	private static String simple(String s) {
		return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").replace("œ", "oe").replace("Œ", "oe").toLowerCase(Locale.ROOT);
	}

	private static boolean correspond(ItemStack s, String mots) {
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

	/** Un petit bouton gris, dans le style des coffres de Minecraft, ou sombre dans les fenetres du mod. */
	@OnlyIn(Dist.CLIENT)
	private static class Bouton extends Button {
		private final ContainerScreen<?> fenetre;
		private final int dx;
		private final String aide;

		Bouton(ContainerScreen<?> g, int dx, int dy, int w, String nom, String aide, Container c, boolean joueur) {
			super(g.getGuiLeft() + dx, g.getGuiTop() + dy, w, 11, new StringTextComponent(nom), b -> Tri.demander(c, joueur));
			this.fenetre = g;
			this.dx = dx;
			this.aide = aide;
		}

		@Override
		public void render(MatrixStack ms, int sx, int sy, float pt) {
			x = fenetre.getGuiLeft() + dx; // le livre de recettes de Minecraft decale la fenetre
			super.render(ms, sx, sy, pt);
		}

		@Override
		public void renderButton(MatrixStack ms, int sx, int sy, float pt) {
			FontRenderer f = Minecraft.getInstance().fontRenderer;
			boolean vise = isHovered(), sombre = fenetre instanceof LemopeScreen;
			fill(ms, x, y, x + width, y + height, vise ? 0xFFFFFFFF : sombre ? 0xFF7A5230 : 0xFF555555);
			if (sombre)
				fill(ms, x + 1, y + 1, x + width - 1, y + height - 1, vise ? 0xFF4A3220 : 0xFF2A1C12);
			else {
				fill(ms, x + 1, y + 1, x + width - 1, y + height - 1, 0xFFDDDDDD);
				fill(ms, x + 2, y + 2, x + width - 1, y + height - 1, 0xFF8B8B8B);
				fill(ms, x + 2, y + 2, x + width - 2, y + height - 2, vise ? 0xFFB4BEDC : 0xFFB6B6B6);
			}
			String t = getMessage().getString();
			f.drawString(ms, t, x + (width - f.getStringWidth(t)) / 2f, y + 2, sombre ? 0xFFD8C4A0 : 0xFF303030);
		}
	}
}
