package net.mcreator.lemopemod.gui;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.LemopeUiNetwork;
import net.mcreator.lemopemod.tortue.ReputationTortue;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Table diplomatique d'un membre : rang, barre vers le rang suivant, offrande, recompenses. */
@OnlyIn(Dist.CLIENT)
public class TableDiplomatiqueScreen<M extends TableDiplomatique.MenuMembre> extends LemopeScreen<M> {
	private LemopeButton offrir, quitter;
	private int confirmation = 0;

	public TableDiplomatiqueScreen(M container, PlayerInventory inventory, ITextComponent text) {
		super(container, inventory, text, Theme.TORTUES, "Table diplomatique", 196, 205);
		hint(0, "Offrande : fleurs, pièces tortue... (toute la pile est offerte)");
		highlight(0);
	}

	@Override
	protected void addWidgets() {
		offrir = button(TableDiplomatique.OFFRIR, 58, 63, 50, "Offrir", LemopeButton.Style.OR);
		button(TableDiplomatique.RECOMPENSES, 112, 63, 72, "Récompenses", LemopeButton.Style.PRINCIPAL).tooltip = "Voir les récompenses de chaque rang";
		quitter = new LemopeButton(guiLeft + 118, guiTop + 88, 66, 12, "quitter la tribu", LemopeButton.Style.SECONDAIRE, theme, b -> {
			if (confirmation > 0) {
				LemopeUiNetwork.sendButton(container.windowId, TableDiplomatique.QUITTER);
				confirmation = 0;
			} else {
				confirmation = 60; // 3 secondes pour confirmer
			}
		});
		this.addButton(quitter);
	}

	@Override
	public void tick() {
		super.tick();
		ItemStack s = container.stackIn(0);
		double v = ReputationTortue.valeurOffrande(s);
		offrir.active = v > 0;
		offrir.tooltip = s.isEmpty() ? "Pose d'abord une offrande dans la case" : v > 0 ? null : "Les tortues n'acceptent pas cet objet";
		if (confirmation > 0)
			confirmation--;
		quitter.style = confirmation > 0 ? LemopeButton.Style.DANGER : LemopeButton.Style.SECONDAIRE;
		quitter.setMessage(new net.minecraft.util.text.StringTextComponent(confirmation > 0 ? "confirmer ?" : "quitter la tribu"));
		quitter.tooltip = confirmation > 0 ? "Clique encore pour quitter : tes points de réputation seront perdus" : null;
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		double pts = Lemopemodv2ModVariables.pv(playerInventory.player).nv_tortue;
		int r = ReputationTortue.rang(pts);
		LemopeUI.small(ms, font, "Ton rang", 12, 14, theme.muted);
		LemopeUI.text(ms, font, ReputationTortue.nomRang(pts), 12, 22, 0xFF1B4538);
		LemopeUI.textRight(ms, font, ReputationTortue.format(pts) + " pts", 184, 22, theme.text);
		LemopeUI.bar(ms, 12, 35, 172, 6, ReputationTortue.progression(pts), Theme.OR_CLAIR, Theme.OR, Theme.OR_SOMBRE, 0xFF5D4F2F);
		String suite = r >= ReputationTortue.SEUILS.length - 1 ? "Rang maximum atteint, gloire à toi !"
				: "prochain : " + ReputationTortue.RANGS[r + 1] + " à " + ReputationTortue.format(ReputationTortue.SEUILS[r + 1]) + " pts (encore "
						+ ReputationTortue.format(ReputationTortue.SEUILS[r + 1] - pts) + ")";
		LemopeUI.small(ms, font, suite, 12, 45, theme.muted);
		ItemStack s = container.stackIn(0);
		double v = ReputationTortue.valeurOffrande(s);
		if (!s.isEmpty())
			LemopeUI.smallCentered(ms, font, v > 0 ? "+" + ReputationTortue.format(v * s.getCount()) + " pts" : "refusé", 39, 83,
					v > 0 ? 0xFF1B4538 : theme.accent);
		else
			LemopeUI.smallCentered(ms, font, "offrande", 39, 83, theme.muted);
	}
}
