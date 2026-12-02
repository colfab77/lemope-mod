package net.mcreator.lemopemod.fennec.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.audio.SimpleSound;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.LemopeUiNetwork;
import net.mcreator.lemopemod.fennec.MarchandCommerce;
import net.mcreator.lemopemod.fennec.FennecsClan;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Fenetre du marchand fennec : a gauche ce qu'il vend (betes de son enclos, cages, oeufs) avec le prix du jour ;
 * a droite la case pour lui vendre une bete en cage, le cours du jour de chaque espece, ta reputation.
 */
@OnlyIn(Dist.CLIENT)
public class MarchandScreen extends LemopeScreen<MarchandCommerce.Menu> {
	private static final int LX = 8, LY = 30, LW = 168, LH = 14, MAX = 6;
	private static final String[][] ESPECES = {{"lezard_collerette", "Lézard"}, {"gerboise_course", "Gerboise"}, {"scarabee_bat", "Scarabée"},
			{"scorpion_fennec", "Scorpion"}};
	private LemopeButton vendre;

	public MarchandScreen(MarchandCommerce.Menu menu, PlayerInventory inv, ITextComponent title) {
		super(menu, inv, title, Theme.DESERT, "Marchand fennec", 256, 226);
	}

	private boolean ami() {
		return container.ami();
	}

	/** Les lignes de l'etal : betes de l'enclos, puis cage vide, puis oeuf de scorpion. */
	private int lignes() {
		return Math.min(MAX - 2, container.stock().size()) + 2;
	}

	private int bouton(int ligne) {
		int n = Math.min(MAX - 2, container.stock().size());
		return ligne < n ? MarchandCommerce.BETE + ligne : ligne == n ? MarchandCommerce.CAGE : MarchandCommerce.OEUF;
	}

	private int prix(int ligne) {
		int b = bouton(ligne);
		if (b == MarchandCommerce.CAGE)
			return MarchandCommerce.PRIX_CAGE;
		if (b == MarchandCommerce.OEUF)
			return MarchandCommerce.prixOeuf(container.cours(), ami());
		CompoundNBT e = container.stock().getCompound(b - MarchandCommerce.BETE);
		return MarchandCommerce.prixVente(container.cours(), MarchandCommerce.espece(e.getCompound("Entite").getString("id")), ami());
	}

	private String nom(int ligne) {
		int b = bouton(ligne);
		if (b == MarchandCommerce.CAGE)
			return "Cage de capture (vide)";
		if (b == MarchandCommerce.OEUF)
			return "Œuf de scorpion";
		return container.stock().getCompound(b - MarchandCommerce.BETE).getString("Nom") + " (vivant)";
	}

	private ItemStack icone(int ligne) {
		int b = bouton(ligne);
		if (b == MarchandCommerce.CAGE)
			return new ItemStack(FennecsClan.cage);
		if (b == MarchandCommerce.OEUF)
			return new ItemStack(FennecsClan.oeufOs);
		return new ItemStack(FennecsClan.cagePleine);
	}

	private int emeraudes() {
		return MarchandCommerce.EmeraudesDe(playerInventory.player);
	}

	private int ligneSous(int mx, int my) {
		for (int i = 0; i < lignes(); i++)
			if (isOver(mx, my, LX, LY + i * (LH + 1), LW, LH))
				return i;
		return -1;
	}

	@Override
	protected void addWidgets() {
		vendre = button(MarchandCommerce.VENDRE, 188, 92, 60, "Vendre", LemopeButton.Style.OR);
		vendre.tooltip = "Il te donne des émeraudes et te rend la cage vide.";
	}

	@Override
	public void tick() {
		super.tick();
		if (vendre != null)
			vendre.active = !container.stackIn(0).isEmpty();
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		int i = ligneSous((int) mouseX, (int) mouseY);
		if (button == 0 && i >= 0) {
			if (emeraudes() >= prix(i)) {
				LemopeUiNetwork.sendButton(container.windowId, bouton(i));
				minecraft.getSoundHandler().play(SimpleSound.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
			}
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		int hover = ligneSous(mouseX, mouseY);
		int em = emeraudes();
		for (int i = 0; i < lignes(); i++) {
			int y = LY + i * (LH + 1);
			boolean ok = em >= prix(i);
			LemopeUI.rect(ms, LX, y, LW, LH, i == hover && ok ? theme.accent : theme.slotEdge);
			LemopeUI.rect(ms, LX + 1, y + 1, LW - 2, LH - 2, theme.slotBg);
		}
		// case de vente
		LemopeUI.rect(ms, 186, 26, 64, 86, theme.slotEdge);
		LemopeUI.rect(ms, 187, 27, 62, 84, theme.bgBottom);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(MatrixStack ms, float partialTicks, int mouseX, int mouseY) {
		super.drawGuiContainerBackgroundLayer(ms, partialTicks, mouseX, mouseY);
		for (int i = 0; i < lignes(); i++) {
			int y = guiTop + LY + i * (LH + 1);
			itemRenderer.renderItemAndEffectIntoGUI(icone(i), guiLeft + LX + 1, y - 1);
			itemRenderer.renderItemAndEffectIntoGUI(new ItemStack(Items.EMERALD), guiLeft + LX + LW - 18, y - 1);
		}
		itemRenderer.renderItemAndEffectIntoGUI(new ItemStack(Items.EMERALD), guiLeft + 182, guiTop + 196);
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		int em = emeraudes();
		LemopeUI.text(ms, font, "Son étal", LX, 19, theme.muted);
		for (int i = 0; i < lignes(); i++) {
			int y = LY + i * (LH + 1);
			boolean ok = em >= prix(i);
			LemopeUI.small(ms, font, nom(i), LX + 19, y + 4, ok ? theme.text : theme.muted);
			LemopeUI.textRight(ms, font, String.valueOf(prix(i)), LX + LW - 20, y + 4, ok ? Theme.OR_CLAIR : Theme.DANGER);
		}
		if (container.stock().isEmpty())
			LemopeUI.small(ms, font, "Enclos vide : ses trappeurs sont en chasse.", LX, LY + lignes() * (LH + 1) + 2, theme.muted);
		// vente
		LemopeUI.textCentered(ms, font, "Lui vendre", 218, 30, theme.text);
		LemopeUI.smallCentered(ms, font, "une bête en cage", 218, 40, theme.muted);
		ItemStack s = container.stackIn(0);
		if (!s.isEmpty()) {
			int p = MarchandCommerce.prixAchat(container.cours(), MarchandCommerce.especeEnCage(s), ami());
			LemopeUI.textCentered(ms, font, p + " émeraudes", 218, 74, Theme.OR_CLAIR);
		}
		// cours du jour
		LemopeUI.text(ms, font, "Cours du jour", 186, 116, theme.muted);
		CompoundNBT c = container.cours();
		int y = 126;
		for (String[] e : ESPECES) {
			float v = MarchandCommerce.cours(c, e[0]);
			String fl = v > 1.04F ? "▲" : v < 0.96F ? "▼" : "=";
			int col = v > 1.04F ? 0xFF7CDB6A : v < 0.96F ? Theme.DANGER : theme.muted;
			LemopeUI.small(ms, font, e[1], 186, y, theme.text);
			LemopeUI.small(ms, font, fl + Math.round(v * 100) + "%", 225, y, col);
			y += 8;
		}
		// bourse et reputation
		LemopeUI.text(ms, font, String.valueOf(em), 200, 200, Theme.OR_CLAIR);
		LemopeUI.small(ms, font, "Réputation :", 186, 166, theme.muted);
		LemopeUI.small(ms, font, container.donnees.getString("Titre"), 186, 174, ami() ? 0xFF7CDB6A : theme.text);
		if (ami())
			LemopeUI.small(ms, font, "prix d'ami", 186, 182, 0xFF7CDB6A);
	}

	@Override
	protected void drawOverlay(MatrixStack ms, int mouseX, int mouseY) {
		int i = ligneSous(mouseX, mouseY);
		if (i < 0)
			return;
		String t = emeraudes() >= prix(i) ? "Clic : acheter pour " + prix(i) + " émeraudes" : "Il te manque " + (prix(i) - emeraudes()) + " émeraudes";
		this.renderTooltip(ms, new StringTextComponent(t), mouseX, mouseY);
	}
}
