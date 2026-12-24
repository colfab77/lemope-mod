package net.mcreator.lemopemod.gui;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.client.LemopeButton;

import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class GuialambicGuiWindow extends LemopeScreen<GuialambicGui.GuiContainerMod> {
	private LemopeButton distiller;

	public GuialambicGuiWindow(GuialambicGui.GuiContainerMod container, PlayerInventory inventory, ITextComponent text) {
		super(container, inventory, text, Theme.ALCHIMIE, "Alambic", 182, 197);
		hint(0, "Ingrédient (plante, fruit, grain...)");
		hint(1, "Contenant (fiole, bouteille, bol...)");
		hint(2, "Résultat");
		hint(3, "Sous-produit");
		highlight(2);
	}

	@Override
	protected void addWidgets() {
		distiller = button(GuialambicGui.BOUTON_DISTILLER, 96, 64, 52, "Distiller", LemopeButton.Style.PRINCIPAL);
	}

	@Override
	public void tick() {
		super.tick();
		boolean feu = container.hasFire();
		distiller.active = feu;
		distiller.tooltip = feu ? null : "Il faut de la chaleur sous l'alambic : feu, feu de camp, lave, magma ou four allumé";
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		// alambic stylise : ballon + col + braises
		boolean feu = container.hasFire();
		int c = theme.frame, d = theme.frameDark;
		LemopeUI.rect(ms, 55, 30, 14, 12, d);
		LemopeUI.rect(ms, 56, 31, 12, 10, c);
		LemopeUI.rect(ms, 60, 22, 4, 9, c);
		LemopeUI.rect(ms, 64, 22, 14, 2, c);
		LemopeUI.rect(ms, 58, 33, 8, 3, feu ? theme.accent : d);
		// fleches ingredients -> ballon -> resultats
		LemopeUI.rect(ms, 44, 26, 9, 1, d);
		LemopeUI.rect(ms, 44, 59, 9, 1, d);
		LemopeUI.rect(ms, 52, 26, 1, 34, d);
		LemopeUI.rect(ms, 80, 43, 14, 2, theme.accent);
		LemopeUI.rect(ms, 92, 41, 2, 6, theme.accent);
		// flammes
		int t = (int) (container.world.getGameTime() % 20);
		for (int i = 0; i < 3; i++) {
			int h = feu ? 3 + ((t / 3 + i * 2) % 4) : 1;
			LemopeUI.rect(ms, 56 + i * 5, 46 + (6 - h), 3, h, feu ? (i == 1 ? 0xFFFFE08A : theme.accent) : 0xFF4A3A2A);
		}
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		LemopeUI.smallCentered(ms, font, "ingrédients", 33, 72, theme.muted);
		LemopeUI.smallCentered(ms, font, "résultats", 122, 55, theme.muted);
		LemopeUI.smallCentered(ms, font, container.hasFire() ? "allumé" : "sans feu", 68, 54, container.hasFire() ? theme.accent : theme.muted);
		// audit du 13 decembre : les recettes (JSON) se lisent maintenant dans l'alambic
		LemopeUI.smallCentered(ms, font, recetteVisible(), 91, 85, theme.muted);
	}

	/** Ce que donne l'ingredient pose (avec quel contenant), ou ce qu'on peut y mettre. */
	private String recetteVisible() {
		net.minecraft.item.ItemStack ing = container.getSlot(0).getStack();
		if (ing.isEmpty())
			return "Pose un ingrédient pour voir ce qu'il donne";
		StringBuilder sb = new StringBuilder();
		for (net.mcreator.lemopemod.procedures.ProcedurealambicProcedure.Recette r : net.mcreator.lemopemod.procedures.ProcedurealambicProcedure
				.recettes()) {
			if (!r.ingredients.contains(ing.getItem()))
				continue;
			if (sb.length() > 0)
				sb.append(" · ");
			sb.append(r.contenant == null ? "seul" : new net.minecraft.item.ItemStack(r.contenant).getDisplayName().getString()).append(" → ")
					.append(new net.minecraft.item.ItemStack(r.resultat).getDisplayName().getString());
		}
		String t = sb.length() == 0 ? "Rien ne se distille avec ça" : sb.toString();
		return t.length() > 60 ? t.substring(0, 59) + "…" : t;
	}
}
