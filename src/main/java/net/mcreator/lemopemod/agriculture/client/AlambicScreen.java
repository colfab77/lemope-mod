package net.mcreator.lemopemod.agriculture.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.agriculture.Recettes;
import net.mcreator.lemopemod.agriculture.AlambicHerboristeBlock;
import net.mcreator.lemopemod.agriculture.Apiculture;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.matrix.MatrixStack;

/** La fenetre de l'alambic : plantes -> cuve d'essence -> fioles. Indique s'il y a assez de chaleur dessous. */
@OnlyIn(Dist.CLIENT)
public class AlambicScreen extends LemopeScreen<Apiculture.AlambicMenu> {
	private static final int CUVE_X = 82, CUVE_Y = 14, CUVE_W = 18, CUVE_H = 58;

	public AlambicScreen(Apiculture.AlambicMenu menu, PlayerInventory inv, ITextComponent title) {
		super(menu, inv, title, Theme.ALCHIMIE, "Alambic d'herboriste", 176, 186);
		hint(AlambicHerboristeBlock.TE.PLANTE, "Plantes et fleurs à distiller");
		hint(AlambicHerboristeBlock.TE.FIOLE, "Fioles vides");
		highlight(AlambicHerboristeBlock.TE.PLANTE);
	}

	private int d(int i) {
		return container.data.get(i);
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		LemopeUI.small(ms, font, "Plantes", 27, 16, theme.muted);
		// flamme : allumee s'il y a de la chaleur dessous
		boolean chaud = d(2) == 1;
		int fx = 32, fy = 48;
		int[] l = {2, 4, 6, 8, 10, 10, 8};
		for (int i = 0; i < l.length; i++) {
			int c = !chaud ? 0xFF4A3E32 : i < 2 ? 0xFFFFE08A : i < 4 ? 0xFFFFB84D : 0xFFE0602A;
			LemopeUI.rect(ms, fx + 7 - l[i] / 2, fy + i * 2, l[i], 2, c);
		}
		// fleche de distillation
		double p = d(1) > 0 ? d(0) / (double) d(1) : 0;
		LemopeUI.bar(ms, 52, 32, 24, 4, p, 0xFFFFE08A, theme.accent, 0xFF6E4220, 0xFF1C140E);
		// cuve
		LemopeUI.rect(ms, CUVE_X - 1, CUVE_Y - 1, CUVE_W + 2, CUVE_H + 2, 0xFF000000);
		LemopeUI.rect(ms, CUVE_X, CUVE_Y, CUVE_W, CUVE_H, 0xFF1C140E);
		int doses = d(3), idx = d(4);
		if (doses > 0 && idx >= 0 && idx < Recettes.COULEURS_ESSENCES.length) {
			int h = CUVE_H * doses / AlambicHerboristeBlock.MAX;
			int c = Recettes.COULEURS_ESSENCES[idx];
			LemopeUI.rect(ms, CUVE_X, CUVE_Y + CUVE_H - h, CUVE_W, h, c);
			LemopeUI.rect(ms, CUVE_X, CUVE_Y + CUVE_H - h, CUVE_W, 1, LemopeUI.mix(c, 0xFFFFFFFF, 0.5f));
		}
		for (int i = 1; i < 4; i++)
			LemopeUI.rect(ms, CUVE_X + CUVE_W - 5, CUVE_Y + i * CUVE_H / 4, 5, 1, 0x88FFFFFF);
		// tuyau vers les fioles
		LemopeUI.rect(ms, CUVE_X + CUVE_W + 1, 58, 10, 2, theme.frame);
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		int doses = d(3), idx = d(4);
		String nom = doses > 0 && idx >= 0 && idx < Recettes.NOMS_ESSENCES.length ? Recettes.NOMS_ESSENCES[idx] : null;
		LemopeUI.small(ms, font, nom == null ? "Cuve vide" : "Essence de", 134, 22, theme.muted);
		if (nom != null)
			LemopeUI.small(ms, font, nom.toLowerCase(), 134, 30, Recettes.COULEURS_ESSENCES[idx]);
		LemopeUI.small(ms, font, doses + "/" + AlambicHerboristeBlock.MAX + " doses", 134, 40, theme.text);
		boolean chaud = d(2) == 1;
		LemopeUI.smallCentered(ms, font, chaud ? "Chauffé" : "Pas de feu", 39, 66, chaud ? 0xFFFFB84D : 0xFFFF5A5A);
		if (!chaud)
			LemopeUI.smallCentered(ms, font, "Il faut du feu dessous (survole la flamme)", 88, 76, 0xFFFF8A6A);
	}

	@Override
	protected void drawOverlay(MatrixStack ms, int mouseX, int mouseY) {
		if (isOver(mouseX, mouseY, CUVE_X, CUVE_Y, CUVE_W, CUVE_H) || isOver(mouseX, mouseY, 24, 44, 30, 28)) {
			List<ITextComponent> l = new ArrayList<>();
			l.add(new StringTextComponent("§6Comment ça marche"));
			l.add(new StringTextComponent("§71. Pose l'alambic sur une source de chaleur."));
			l.add(new StringTextComponent("§72. Mets des plantes : elles remplissent la cuve."));
			l.add(new StringTextComponent("§73. Mets des fioles vides : elles se remplissent."));
			l.add(new StringTextComponent("§aVie : §7sauge, lavande, camomille, thé, fleurs..."));
			l.add(new StringTextComponent("§cFeu : §7piment, pétale écarlate, gingembre..."));
			l.add(new StringTextComponent("§bGivre : §7pétale de givre, fleur de givre..."));
			l.add(new StringTextComponent("§dArcane : §7pollen, fleur de lune, écaille de papillon..."));
			l.add(new StringTextComponent("§5Ombre : §7belladone, mandragore, verrue du Nether..."));
			l.add(new StringTextComponent("§8Une seule essence à la fois dans la cuve."));
			net.minecraftforge.fml.client.gui.GuiUtils.drawHoveringText(ms, l, mouseX, mouseY, width, height, 240, font);
		}
	}
}
