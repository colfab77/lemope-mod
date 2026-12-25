package net.mcreator.lemopemod.gui;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.audio.SimpleSound;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.LemopeUiNetwork;
import net.mcreator.lemopemod.tortue.ReputationTortue;
import net.mcreator.lemopemod.tortue.ComportementTortue;
import net.mcreator.lemopemod.item.PiecetortueItem;
import net.mcreator.lemopemod.item.PiecedelareinetortueItem;

import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Ecran du commerce des tortues : onglets, cartes d'offres cliquables, bourse et surtaxe. */
@OnlyIn(Dist.CLIENT)
public class TortueCommerceScreen extends LemopeScreen<TortueCommerceGui.GuiContainerMod> {
	private static final int COLS = 3, CW = 78, CH = 21, GX = 7, GY = 32, PAS_X = 82, PAS_Y = 22;
	private static final String[] INFOS = {"Pièces tortue : le marché. Pièces de la Reine : ses trésors.",
			"Pièces tortue : le marché. Pièces de la Reine : ses trésors.", "Elle plante aussi des fleurs autour d'elle, toute seule.",
			"Reste près d'elle : elle te soigne doucement, sans payer.", "Près d'elle, les agneaux grandissent deux fois plus vite."};
	private int onglet = 0;
	private LemopeButton[] onglets;

	public TortueCommerceScreen(TortueCommerceGui.GuiContainerMod container, PlayerInventory inventory, ITextComponent text) {
		super(container, inventory, text, Theme.TORTUES, TortueCommerce.TITRES[container.boutique], 256, 226);
		onglet = TortueCommerce.premierOnglet(container.boutique);
	}

	private int nbOnglets() {
		return container.boutique == TortueCommerce.REINE ? 3 : 1;
	}

	private List<TortueCommerce.Offre> offres() {
		return TortueCommerce.offres().get(onglet);
	}

	@Override
	protected void addWidgets() {
		int n = nbOnglets();
		onglets = new LemopeButton[n];
		int[] x = {7, 62, 177};
		int[] w = {52, 112, 72};
		for (int i = 0; i < n; i++) {
			final int o = TortueCommerce.premierOnglet(container.boutique) + i;
			onglets[i] = new LemopeButton(guiLeft + x[i], guiTop + 12, w[i], 16, TortueCommerce.ONGLETS[o], LemopeButton.Style.ONGLET, theme, b -> {
				onglet = o;
				majOnglets();
			});
			this.addButton(onglets[i]);
		}
		majOnglets();
	}

	private void majOnglets() {
		for (int i = 0; i < onglets.length; i++)
			onglets[i].style = TortueCommerce.premierOnglet(container.boutique) + i == onglet ? LemopeButton.Style.ONGLET_ACTIF : LemopeButton.Style.ONGLET;
	}

	private int carteSous(int mouseX, int mouseY) {
		for (int i = 0; i < offres().size(); i++) {
			int cx = GX + (i % COLS) * PAS_X, cy = GY + (i / COLS) * PAS_Y;
			if (isOver(mouseX, mouseY, cx, cy, CW, CH))
				return i;
		}
		return -1;
	}

	private boolean permis() {
		return TortueCommerce.ongletPermis(playerInventory.player, onglet);
	}

	private boolean abordable(TortueCommerce.Offre o) {
		return TortueCommerce.offrePermise(playerInventory.player, onglet, o) && TortueCommerce.compter(playerInventory.player, o.prix.asItem()) >= o.nbPrix + container.surtaxe;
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
		List<TortueCommerce.Offre> list = offres();
		for (int i = 0; i < list.size(); i++) {
			TortueCommerce.Offre o = list.get(i);
			int cx = guiLeft + GX + (i % COLS) * PAS_X, cy = guiTop + GY + (i / COLS) * PAS_Y;
			boolean ok = abordable(o);
			LemopeUI.carte(ms, cx, cy, CW, CH, i == hover && ok ? theme.accent : theme.slotEdge, theme);
			int ac = ok ? theme.accent : theme.muted;
			LemopeUI.rect(ms, cx + 30, cy + 10, 15, 2, ac);
			LemopeUI.rect(ms, cx + 43, cy + 8, 2, 6, ac);
			LemopeUI.rect(ms, cx + 45, cy + 9, 1, 4, ac);
			ItemStack prix = new ItemStack(o.prix, o.nbPrix + container.surtaxe), objet = o.objetStack();
			itemRenderer.renderItemAndEffectIntoGUI(prix, cx + 4, cy + 3);
			itemRenderer.renderItemOverlayIntoGUI(font, prix, cx + 4, cy + 3, null);
			itemRenderer.renderItemAndEffectIntoGUI(objet, cx + 57, cy + 3);
			itemRenderer.renderItemOverlayIntoGUI(font, objet, cx + 57, cy + 3, null);
		}
		Item[] monnaies = {PiecetortueItem.block, PiecedelareinetortueItem.block, Items.EMERALD};
		int bx = guiLeft + 70;
		for (Item m : monnaies) {
			itemRenderer.renderItemAndEffectIntoGUI(new ItemStack(m), bx, guiTop + 204);
			String n = String.valueOf(TortueCommerce.compter(playerInventory.player, m));
			font.drawString(ms, n, bx + 18, guiTop + 208, theme.text);
			bx += 26 + font.getStringWidth(n);
		}
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		List<TortueCommerce.Offre> list = offres();
		com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
		for (int i = 0; i < list.size(); i++) {
			if (!abordable(list.get(i))) {
				int cx = GX + (i % COLS) * PAS_X, cy = GY + (i / COLS) * PAS_Y;
				LemopeUI.rect(ms, cx + 1, cy + 1, CW - 2, CH - 2, 0x60E8DCB6);
			}
		}
		int sur = container.surtaxe;
		String info;
		if (!permis())
			info = "Rang « " + ReputationTortue.RANGS[TortueCommerce.RANG_MIN[onglet]] + " » requis pour ces trésors.";
		else if (sur > 0)
			info = "La tribu se méfie de toi : +" + sur + " pièce(s) sur chaque prix.";
		else
			info = INFOS[container.boutique];
		LemopeUI.small(ms, font, info, 8, 189, sur > 0 || !permis() ? theme.accent : theme.muted);
		LemopeUI.text(ms, font, "Ta bourse :", 8, 208, theme.muted);
		LemopeUI.rect(ms, 7, 199, 242, 1, theme.slotEdge);
	}

	@Override
	protected void drawOverlay(MatrixStack ms, int mouseX, int mouseY) {
		int i = carteSous(mouseX, mouseY);
		if (i < 0)
			return;
		TortueCommerce.Offre o = offres().get(i);
		int cx = GX + (i % COLS) * PAS_X;
		if (mouseX - guiLeft >= cx + 50) {
			String rang = o.rang >= 0 ? " (rang « " + ReputationTortue.RANGS[o.rang] + " »)" : "";
			if (o.service != null || !rang.isEmpty())
				this.renderTooltip(ms, new StringTextComponent((o.service != null ? o.service : o.objetStack().getDisplayName().getString()) + rang), mouseX, mouseY);
			else
				this.renderTooltip(ms, o.objetStack(), mouseX, mouseY);
		} else {
			int a = TortueCommerce.compter(playerInventory.player, o.prix.asItem());
			String t = "Prix : " + (o.nbPrix + container.surtaxe) + " × " + new ItemStack(o.prix).getDisplayName().getString()
					+ " (tu en as " + a + ")";
			this.renderTooltip(ms, new StringTextComponent(t), mouseX, mouseY);
		}
	}
}
