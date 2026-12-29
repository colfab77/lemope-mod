package net.mcreator.lemopemod.crafts.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.Slot;
import net.minecraft.client.util.InputMappings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.screen.inventory.CraftingScreen;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.utilitaires.client.UtilitairesClient;
import net.mcreator.lemopemod.nain.client.EnclumeScreen;
import net.mcreator.lemopemod.guide.GuideScreen;
import net.mcreator.lemopemod.gui.GuialambicGuiWindow;
import net.mcreator.lemopemod.cuisine.client.FumoirScreen;
import net.mcreator.lemopemod.cuisine.client.AtelierScreen;
import net.mcreator.lemopemod.crafts.Lieu;
import net.mcreator.lemopemod.crafts.Catalogue;
import net.mcreator.lemopemod.boissons.client.AlambicCuivreScreen;
import net.mcreator.lemopemod.agriculture.client.RucheScreen;
import net.mcreator.lemopemod.agriculture.client.AlambicScreen;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Les portes d'entrée du guide des crafts : la touche K en jeu, R et U sur un objet survolé dans un inventaire,
 * et un petit bouton dans l'inventaire, l'établi et les machines du mod.
 */
@OnlyIn(Dist.CLIENT)
public final class CraftsTouches {
	public static KeyBinding ouvrir, obtenir, utiliser;

	private CraftsTouches() {
	}

	/** Le nom de la touche, comme le joueur l'a réglée. */
	public static String nom(KeyBinding k) {
		return k == null ? "?" : k.func_238171_j_().getString().toUpperCase(java.util.Locale.ROOT);
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static final class Enregistrement {
		@SubscribeEvent
		public static void client(FMLClientSetupEvent event) {
			ouvrir = new KeyBinding("key.lemopemodv2.guide_crafts", KeyConflictContext.IN_GAME, InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_K,
					"key.categories.lemope");
			obtenir = new KeyBinding("key.lemopemodv2.crafts_obtenir", KeyConflictContext.GUI, InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_R,
					"key.categories.lemope");
			utiliser = new KeyBinding("key.lemopemodv2.crafts_utiliser", KeyConflictContext.GUI, InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_U,
					"key.categories.lemope");
			ClientRegistry.registerKeyBinding(ouvrir);
			ClientRegistry.registerKeyBinding(obtenir);
			ClientRegistry.registerKeyBinding(utiliser);
		}
	}

	/** Le petit bouton : l'image d'un établi. Il suit la fenêtre quand le livre de recettes de Minecraft la décale. */
	private static final class Bouton extends LemopeButton {
		private final ContainerScreen<?> fenetre;
		private final int dx;
		private final ItemStack image = Lieu.ETABLI.icone();

		Bouton(ContainerScreen<?> fenetre, int x, int y, Lieu lieu, Screen ecran) {
			super(x, y, 20, 18, "", LemopeButton.Style.SECONDAIRE, Theme.ALCHIMIE, b -> {
				if (Minecraft.getInstance().player == null || !Minecraft.getInstance().player.inventory.getItemStack().isEmpty())
					return; // un objet tenu par la souris tomberait
				if (lieu == null)
					CraftsScreen.ouvrir(ecran);
				else
					CraftsScreen.ouvrir(ecran, lieu);
			});
			this.fenetre = fenetre;
			this.dx = fenetre == null ? 0 : x - fenetre.getGuiLeft();
			this.tooltip = lieu == null ? "Guide des crafts" : "Recettes et mode d'emploi";
		}

		@Override
		public void render(MatrixStack ms, int mx, int my, float pt) {
			if (fenetre != null)
				x = fenetre.getGuiLeft() + dx;
			super.render(ms, mx, my, pt);
		}

		@Override
		public void renderButton(MatrixStack ms, int mx, int my, float pt) {
			super.renderButton(ms, mx, my, pt);
			Minecraft.getInstance().getItemRenderer().renderItemAndEffectIntoGUI(image, x + 2, y + 1);
		}
	}

	private static Lieu machine(Screen s) {
		return s instanceof GuialambicGuiWindow ? Lieu.ALAMBIC
				: s instanceof AlambicScreen ? Lieu.ALAMBIC_HERBORISTE
						: s instanceof AlambicCuivreScreen ? Lieu.ALAMBIC_CUIVRE
								: s instanceof FumoirScreen ? Lieu.FUMOIR
										: s instanceof EnclumeScreen ? Lieu.ENCLUME : s instanceof RucheScreen ? "Insectarium".equals(s.getTitle().getString()) ? Lieu.INSECTARIUM : Lieu.RUCHE : s instanceof AtelierScreen ? Lieu.ATELIER : null;
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
	public static final class Evenements {
		@SubscribeEvent
		public static void recettes(RecipesUpdatedEvent e) {
			Catalogue.oublier();
		}

		@SubscribeEvent
		public static void etiquettes(TagsUpdatedEvent e) {
			Catalogue.oublier();
		}

		@SubscribeEvent
		public static void tick(TickEvent.ClientTickEvent e) {
			if (e.phase != TickEvent.Phase.END || ouvrir == null)
				return;
			Minecraft mc = Minecraft.getInstance();
			while (ouvrir.isPressed())
				if (mc.player != null && mc.currentScreen == null)
					CraftsScreen.ouvrir(null);
		}

		/** R et U sur l'objet survolé. Après l'écran lui-même : si on écrit dans une case de texte, la touche ne vient pas ici. */
		@SubscribeEvent
		public static void touche(GuiScreenEvent.KeyboardKeyPressedEvent.Post e) {
			Minecraft mc = Minecraft.getInstance();
			if (obtenir == null || mc.player == null || ModList.get().isLoaded("jei"))
				return;
			boolean o = obtenir.matchesKey(e.getKeyCode(), e.getScanCode()), u = utiliser.matchesKey(e.getKeyCode(), e.getScanCode());
			if (!o && !u)
				return;
			ItemStack s = ItemStack.EMPTY;
			if (e.getGui() instanceof ContainerScreen && mc.player.inventory.getItemStack().isEmpty()) {
				Slot c = ((ContainerScreen<?>) e.getGui()).getSlotUnderMouse();
				if (c != null)
					s = c.getStack();
			} else if (e.getGui() instanceof GuideScreen)
				s = ((GuideScreen) e.getGui()).objetSurvole();
			if (s.isEmpty())
				return;
			CraftsScreen.ouvrir(e.getGui(), s.getItem(), u);
			e.setCanceled(true);
		}

		@SubscribeEvent
		public static void boutons(GuiScreenEvent.InitGuiEvent.Post e) {
			Screen s = e.getGui();
			if (s instanceof InventoryScreen) {
				InventoryScreen i = (InventoryScreen) s;
				e.addWidget(new Bouton(i, i.getGuiLeft() + 126, s.height / 2 - 22, null, s));
			} else if (s instanceof CraftingScreen) {
				CraftingScreen i = (CraftingScreen) s;
				e.addWidget(new Bouton(i, i.getGuiLeft() + 5, s.height / 2 - 29, null, s));
			} else {
				Lieu l = machine(s);
				if (l == null && !(s instanceof UtilitairesClient.FenetreEtabli))
					return;
				boolean f = s instanceof ContainerScreen;
				int droite = f ? ((ContainerScreen<?>) s).getGuiLeft() + ((ContainerScreen<?>) s).getXSize() : s.width / 2 + 165;
				int haut = f ? ((ContainerScreen<?>) s).getGuiTop() : s.height / 2 - 107;
				e.addWidget(new Bouton(null, Math.min(droite + 8, s.width - 21), haut + 6, l, s));
			}
		}

		/** Les fenêtres de Minecraft ne montrent pas la bulle de nos boutons : on la dessine ici. */
		@SubscribeEvent
		public static void bulle(GuiScreenEvent.DrawScreenEvent.Post e) {
			if (!(e.getGui() instanceof InventoryScreen) && !(e.getGui() instanceof CraftingScreen) && !(e.getGui() instanceof AtelierScreen))
				return;
			for (Object b : e.getGui().getEventListeners())
				if (b instanceof Bouton && ((Bouton) b).isHovered())
					e.getGui().renderTooltip(e.getMatrixStack(), new net.minecraft.util.text.StringTextComponent(((Bouton) b).tooltip), e.getMouseX(),
							e.getMouseY());
		}
	}
}
