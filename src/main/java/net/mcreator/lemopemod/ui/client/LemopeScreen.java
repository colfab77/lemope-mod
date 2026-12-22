package net.mcreator.lemopemod.ui.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.inventory.container.Slot;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;

import net.mcreator.lemopemod.ui.LemopeUiNetwork;
import net.mcreator.lemopemod.ui.LemopeMenu;

import java.util.Set;
import java.util.Map;
import java.util.HashSet;
import java.util.HashMap;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Ecran commun a toutes les fenetres du mod :
 * cadre de l'univers, plaque de titre, cases dessinees, bloc "Inventaire" du joueur,
 * bulles d'aide sur les cases vides et sur les boutons, boutons qui ne parlent qu'au serveur.
 */
@OnlyIn(Dist.CLIENT)
public abstract class LemopeScreen<M extends LemopeMenu> extends ContainerScreen<M> {
	protected final Theme theme;
	protected String heading;
	private final Map<Integer, String> hints = new HashMap<>();
	private final Set<Integer> highlighted = new HashSet<>();
	private final Set<Integer> dimmed = new HashSet<>();

	protected LemopeScreen(M menu, PlayerInventory inv, ITextComponent title, Theme theme, String heading, int width, int height) {
		super(menu, inv, title);
		this.theme = theme;
		this.heading = heading;
		this.xSize = width;
		this.ySize = height;
	}

	// ------------------------------------------------------------ a definir par chaque ecran

	/** Ajouter les boutons ici (appele a chaque ouverture et redimensionnement). */
	protected void addWidgets() {
	}

	/** Dessin supplementaire sous les objets, en coordonnees relatives a la fenetre. */
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
	}

	/** Dessin supplementaire au-dessus des objets, en coordonnees relatives a la fenetre. */
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
	}

	// ------------------------------------------------------------ outils pour les ecrans

	protected LemopeButton button(int id, int x, int y, int w, String label, LemopeButton.Style style) {
		return button(id, x, y, w, 16, label, style);
	}

	protected LemopeButton button(int id, int x, int y, int w, int h, String label, LemopeButton.Style style) {
		LemopeButton b = new LemopeButton(guiLeft + x, guiTop + y, w, h, label, style, theme,
				btn -> LemopeUiNetwork.sendButton(container.windowId, id));
		this.addButton(b);
		return b;
	}

	/** Bulle d'aide affichee quand la souris passe sur une case vide de la machine. */
	protected void hint(int slotIndex, String text) {
		hints.put(slotIndex, text);
	}

	/** Case entouree de la couleur d'accent (case importante). */
	protected void highlight(int... slotIndexes) {
		for (int i : slotIndexes)
			highlighted.add(i);
	}

	/** Case assombrie (modele qu'on ne peut pas prendre). */
	protected void dim(int... slotIndexes) {
		for (int i : slotIndexes)
			dimmed.add(i);
	}

	protected boolean isOver(int mouseX, int mouseY, int x, int y, int w, int h) {
		int mx = mouseX - guiLeft, my = mouseY - guiTop;
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	// ------------------------------------------------------------ rendu commun

	@Override
	protected void init() {
		super.init();
		// une grande fenetre descend un peu pour que sa plaque de titre reste a l'ecran
		guiTop = Math.max(guiTop, Math.min(11, height - ySize - 3));
		addWidgets();
	}

	@Override
	public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
		this.renderBackground(ms);
		super.render(ms, mouseX, mouseY, partialTicks);
		this.renderHoveredTooltip(ms, mouseX, mouseY);
		if (this.hoveredSlot != null && !this.hoveredSlot.getHasStack() && container.isCustomSlot(this.hoveredSlot)) {
			String h = hints.get(this.hoveredSlot.getSlotIndex());
			if (h != null)
				this.renderTooltip(ms, new StringTextComponent(h), mouseX, mouseY);
		}
		for (Widget w : this.buttons) {
			if (w instanceof LemopeButton && w.isHovered() && ((LemopeButton) w).tooltip != null)
				this.renderTooltip(ms, new StringTextComponent(((LemopeButton) w).tooltip), mouseX, mouseY);
		}
		drawOverlay(ms, mouseX, mouseY);
	}

	/** Bulles d'aide supplementaires, en coordonnees de l'ecran. */
	protected void drawOverlay(MatrixStack ms, int mouseX, int mouseY) {
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(MatrixStack ms, float partialTicks, int mouseX, int mouseY) {
		RenderSystem.color4f(1, 1, 1, 1);
		LemopeUI.panel(ms, guiLeft, guiTop, xSize, ySize, theme);
		if (container.inventorySlots.size() > container.customSlotCount()) {
			int ix = guiLeft + container.playerInvX - 5, iy = guiTop + container.playerInvY - 14;
			LemopeUI.invBlock(ms, ix, iy, 9 * 18 + 8, 18 * 4 + 4 + 14 + 4, theme);
		}
		for (Slot s : container.inventorySlots) {
			if (container.isCustomSlot(s))
				LemopeUI.slot(ms, guiLeft + s.xPos - 1, guiTop + s.yPos - 1, theme, highlighted.contains(s.getSlotIndex()));
			else
				LemopeUI.invSlot(ms, guiLeft + s.xPos - 1, guiTop + s.yPos - 1, theme);
		}
		ms.push();
		ms.translate(guiLeft, guiTop, 0);
		drawBackground(ms, mouseX, mouseY);
		ms.pop();
	}

	@Override
	protected void drawGuiContainerForegroundLayer(MatrixStack ms, int mouseX, int mouseY) {
		RenderSystem.disableDepthTest();
		for (Slot s : container.inventorySlots) {
			if (container.isCustomSlot(s) && dimmed.contains(s.getSlotIndex()))
				LemopeUI.rect(ms, s.xPos, s.yPos, 16, 16, 0x88000000 | (theme.slotBg & 0x00FFFFFF));
		}
		LemopeUI.titlePlate(ms, font, xSize / 2, -7, heading, theme);
		if (container.inventorySlots.size() > container.customSlotCount())
			LemopeUI.text(ms, font, "Inventaire", container.playerInvX - 1, container.playerInvY - 11, theme.muted);
		drawForeground(ms, mouseX, mouseY);
		RenderSystem.enableDepthTest();
	}
}
