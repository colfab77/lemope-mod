package net.mcreator.lemopemod.plante.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.audio.SimpleSound;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.LemopeUiNetwork;
import net.mcreator.lemopemod.plante.ClanPiquants;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Le troc du chamane : une ligne par echange (ce qu'il demande, puis ce qu'il donne) ; a droite, l'amitie avec le clan. */
@OnlyIn(Dist.CLIENT)
public class TrocPiquantsScreen extends LemopeScreen<ClanPiquants.Menu> {
	private static final int LX = 8, LY = 20, LW = 168, LH = 14;
	private static final int VERT = 0xFF7CDB6A;

	public TrocPiquantsScreen(ClanPiquants.Menu menu, PlayerInventory inv, ITextComponent title) {
		super(menu, inv, title, Theme.DESERT, "Troc du chamane", 256, 226);
	}

	private boolean ouverte(ClanPiquants.Offre o) {
		return container.amitie >= o.amitie;
	}

	private int manque(ClanPiquants.Offre o) {
		return Math.max(0, o.nombre - ClanPiquants.compter(playerInventory.player, o.donne));
	}

	private int ligneSous(int mx, int my) {
		for (int i = 0; i < ClanPiquants.OFFRES.size(); i++)
			if (isOver(mx, my, LX, LY + i * (LH + 1), LW, LH))
				return i;
		return -1;
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		int i = ligneSous((int) mouseX, (int) mouseY);
		if (button == 0 && i >= 0) {
			ClanPiquants.Offre o = ClanPiquants.OFFRES.get(i);
			if (ouverte(o) && manque(o) == 0) {
				LemopeUiNetwork.sendButton(container.windowId, i);
				minecraft.getSoundHandler().play(SimpleSound.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
			}
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		int sous = ligneSous(mouseX, mouseY);
		for (int i = 0; i < ClanPiquants.OFFRES.size(); i++) {
			ClanPiquants.Offre o = ClanPiquants.OFFRES.get(i);
			LemopeUI.carte(ms, LX, LY + i * (LH + 1), LW, LH, i == sous && ouverte(o) && manque(o) == 0 ? theme.accent : theme.slotEdge, theme);
		}
		LemopeUI.rect(ms, 182, 20, 68, 104, theme.slotEdge);
		LemopeUI.rect(ms, 183, 21, 66, 102, theme.bgBottom);
		LemopeUI.bar(ms, 187, 52, 58, 6, Math.max(0, container.amitie) / (double) ClanPiquants.MAX, 0xFFA8F090, 0xFF5CAC6A, 0xFF2C5C3E, 0xFF20160E);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(MatrixStack ms, float partialTicks, int mouseX, int mouseY) {
		super.drawGuiContainerBackgroundLayer(ms, partialTicks, mouseX, mouseY);
		for (int i = 0; i < ClanPiquants.OFFRES.size(); i++) {
			ClanPiquants.Offre o = ClanPiquants.OFFRES.get(i);
			int y = guiTop + LY + i * (LH + 1) - 1;
			itemRenderer.renderItemAndEffectIntoGUI(new ItemStack(o.donne), guiLeft + LX + 2, y);
			itemRenderer.renderItemAndEffectIntoGUI(container.recoit(o), guiLeft + LX + 52, y);
		}
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		for (int i = 0; i < ClanPiquants.OFFRES.size(); i++) {
			ClanPiquants.Offre o = ClanPiquants.OFFRES.get(i);
			int y = LY + i * (LH + 1);
			ItemStack r = container.recoit(o);
			LemopeUI.text(ms, font, "x" + o.nombre, LX + 19, y + 3, !ouverte(o) ? theme.muted : manque(o) == 0 ? VERT : Theme.DANGER);
			LemopeUI.text(ms, font, "→", LX + 41, y + 3, theme.muted);
			String nom = ouverte(o) ? (r.getCount() > 1 ? r.getCount() + " " : "") + r.getDisplayName().getString() : o.amitie >= ClanPiquants.FRERE ? "Réservé aux frères" : o.amitie >= ClanPiquants.AMI ? "Réservé aux amis" : "Pas encore assez ami";
			LemopeUI.small(ms, font, LemopeUI.couper(font, nom, 124), LX + 71, y + 4, ouverte(o) ? theme.text : theme.muted);
		}
		LemopeUI.textCentered(ms, font, "Amitié", 216, 26, theme.muted);
		LemopeUI.smallCentered(ms, font, ClanPiquants.titre(container.amitie), 216, 39, container.amitie >= ClanPiquants.AMI ? VERT : theme.text);
		LemopeUI.smallCentered(ms, font, container.amitie + " / " + ClanPiquants.MAX, 216, 62, theme.muted);
		String[] aide = {"Pour être", "leur ami :", "donne de l'eau", "et fais", "leurs quêtes."};
		for (int i = 0; i < aide.length; i++)
			LemopeUI.smallCentered(ms, font, aide[i], 216, 76 + i * 8, theme.text);
	}

	@Override
	protected void drawOverlay(MatrixStack ms, int mouseX, int mouseY) {
		int i = ligneSous(mouseX, mouseY);
		if (i < 0)
			return;
		ClanPiquants.Offre o = ClanPiquants.OFFRES.get(i);
		String objet = new ItemStack(o.donne).getDisplayName().getString();
		this.renderTooltip(ms, new StringTextComponent(!ouverte(o) ? "Il faut " + o.amitie + " d'amitié avec le clan"
				: manque(o) > 0 ? "Il te manque : " + manque(o) + " " + objet : "Clic : échanger " + o.nombre + " " + objet), mouseX, mouseY);
	}
}
