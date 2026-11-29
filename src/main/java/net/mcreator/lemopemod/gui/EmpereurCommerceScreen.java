package net.mcreator.lemopemod.gui;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.audio.SimpleSound;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.LemopeUiNetwork;
import net.mcreator.lemopemod.item.SangtereitemItem;
import net.mcreator.lemopemod.item.PieceempereurdessquelettesItem;
import net.mcreator.lemopemod.item.Pieceempereurdessquelettes2Item;

import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Ecran du commerce de l'Empereur : onglets, cartes d'offres cliquables, bourse du joueur. */
@OnlyIn(Dist.CLIENT)
public class EmpereurCommerceScreen<M extends EmpereurCommerce.Menu> extends LemopeScreen<M> {
	private static final int COLS = 3, CW = 78, CH = 22, GX = 7, GY = 34, PAS_X = 82, PAS_Y = 24;
	private int onglet;
	private final LemopeButton[] onglets = new LemopeButton[3];

	public EmpereurCommerceScreen(M container, PlayerInventory inventory, ITextComponent text) {
		super(container, inventory, text, Theme.NECROMANCIE, "L'Empereur des Squelettes", 256, 208);
		this.onglet = container.ongletDepart;
	}

	private List<EmpereurCommerce.Offre> offres() {
		return EmpereurCommerce.offres().get(onglet);
	}

	@Override
	protected void addWidgets() {
		int[] x = {7, 72, 129};
		int[] w = {62, 54, 120};
		for (int i = 0; i < 3; i++) {
			final int o = i;
			onglets[i] = new LemopeButton(guiLeft + x[i], guiTop + 12, w[i], 16, EmpereurCommerce.ONGLETS[i], LemopeButton.Style.ONGLET, theme, b -> {
				onglet = o;
				majOnglets();
			});
			this.addButton(onglets[i]);
		}
		majOnglets();
	}

	private void majOnglets() {
		for (int i = 0; i < 3; i++)
			onglets[i].style = i == onglet ? LemopeButton.Style.ONGLET_ACTIF : LemopeButton.Style.ONGLET;
	}

	private int carteSous(int mouseX, int mouseY) {
		for (int i = 0; i < offres().size(); i++) {
			int cx = GX + (i % COLS) * PAS_X, cy = GY + (i / COLS) * PAS_Y;
			if (isOver(mouseX, mouseY, cx, cy, CW, CH))
				return i;
		}
		return -1;
	}

	private boolean abordable(EmpereurCommerce.Offre o) {
		return EmpereurCommerce.compter(playerInventory.player, o.prix.asItem()) >= o.nbPrix;
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		int i = carteSous((int) mouseX, (int) mouseY);
		if (button == 0 && i >= 0) {
			if (abordable(offres().get(i))) {
				LemopeUiNetwork.sendButton(container.windowId, onglet * 100 + i);
				minecraft.getSoundHandler().play(SimpleSound.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
			}
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(MatrixStack ms, float partialTicks, int mouseX, int mouseY) {
		super.drawGuiContainerBackgroundLayer(ms, partialTicks, mouseX, mouseY);
		int hover = carteSous(mouseX, mouseY);
		List<EmpereurCommerce.Offre> list = offres();
		for (int i = 0; i < list.size(); i++) {
			EmpereurCommerce.Offre o = list.get(i);
			int cx = guiLeft + GX + (i % COLS) * PAS_X, cy = guiTop + GY + (i / COLS) * PAS_Y;
			boolean ok = abordable(o);
			LemopeUI.rect(ms, cx, cy, CW, CH, i == hover && ok ? theme.accent : theme.slotEdge);
			LemopeUI.rect(ms, cx + 1, cy + 1, CW - 2, CH - 2, theme.slotBg);
			// fleche
			int ac = ok ? theme.accent : 0xFF490000;
			LemopeUI.rect(ms, cx + 30, cy + 10, 15, 2, ac);
			LemopeUI.rect(ms, cx + 43, cy + 8, 2, 6, ac);
			LemopeUI.rect(ms, cx + 45, cy + 9, 1, 4, ac);
			ItemStack prix = o.prixStack(), objet = o.objetStack();
			itemRenderer.renderItemAndEffectIntoGUI(prix, cx + 4, cy + 3);
			itemRenderer.renderItemOverlayIntoGUI(font, prix, cx + 4, cy + 3, null);
			itemRenderer.renderItemAndEffectIntoGUI(objet, cx + 57, cy + 3);
			itemRenderer.renderItemOverlayIntoGUI(font, objet, cx + 57, cy + 3, null);
		}
		// bourse
		Item[] monnaies = {PieceempereurdessquelettesItem.block, Pieceempereurdessquelettes2Item.block, SangtereitemItem.block};
		int bx = guiLeft + 104;
		for (Item m : monnaies) {
			itemRenderer.renderItemAndEffectIntoGUI(new ItemStack(m), bx, guiTop + 182);
			String n = String.valueOf(EmpereurCommerce.compter(playerInventory.player, m));
			font.drawString(ms, n, bx + 18, guiTop + 186, theme.text);
			bx += 26 + font.getStringWidth(n);
		}
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		List<EmpereurCommerce.Offre> list = offres();
		com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
		for (int i = 0; i < list.size(); i++) {
			if (!abordable(list.get(i))) {
				int cx = GX + (i % COLS) * PAS_X, cy = GY + (i / COLS) * PAS_Y;
				LemopeUI.rect(ms, cx + 1, cy + 1, CW - 2, CH - 2, 0x990A0405);
			}
		}
		LemopeUI.text(ms, font, "Ta bourse :", 40, 186, theme.muted);
		LemopeUI.rect(ms, 7, 178, 242, 1, 0xFF490000);
	}

	@Override
	protected void drawOverlay(MatrixStack ms, int mouseX, int mouseY) {
		int i = carteSous(mouseX, mouseY);
		if (i < 0)
			return;
		EmpereurCommerce.Offre o = offres().get(i);
		int cx = GX + (i % COLS) * PAS_X;
		// survol de l'objet vendu : sa bulle normale ; sinon une ligne sur le prix
		if (mouseX - guiLeft >= cx + 50) {
			this.renderTooltip(ms, o.objetStack(), mouseX, mouseY);
		} else {
			int a = EmpereurCommerce.compter(playerInventory.player, o.prix.asItem());
			String t = "Prix : " + o.nbPrix + " × " + o.prixStack().getDisplayName().getString() + " (tu en as " + a + ")";
			this.renderTooltip(ms, new net.minecraft.util.text.StringTextComponent(t), mouseX, mouseY);
		}
	}
}
