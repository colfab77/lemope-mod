package net.mcreator.lemopemod.plante.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.plante.PlantesVivantes;
import net.mcreator.lemopemod.plante.GardienPiquant;
import net.mcreator.lemopemod.plante.Enfant;
import net.mcreator.lemopemod.plante.ChoixEnfant;

import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Trois cartes cote a cote : chaque enfant adulte en 3D, son metier, son pouvoir, et un bouton pour l'emmener. */
@OnlyIn(Dist.CLIENT)
public class ChoixEnfantScreen extends LemopeScreen<ChoixEnfant.Menu> {
	private static final int CX = 8, CY = 42, CW = 98, CH = 164, PAS = 101, NICHE = 78;
	private static final String[] PAROLES = {"« Porteur d'eau, tu es venu quand nos racines étaient sèches.", "Ici, mes enfants ne connaîtraient que la soif.",
			"Choisis celui que tu emmènes vers une vie meilleure. »"};
	private final GardienPiquant[] enfants = new GardienPiquant[Enfant.values().length];

	public ChoixEnfantScreen(ChoixEnfant.Menu menu, PlayerInventory inv, ITextComponent title) {
		super(menu, inv, title, Theme.DESERT, menu.chef ? "Le Vieux Géant" : "Le chamane, au nom du Vieux Géant", 316, 224);
		for (Enfant e : Enfant.values())
			enfants[e.ordinal()] = PlantesVivantes.gardien.create(inv.player.world).enVitrine(e);
	}

	@Override
	protected void addWidgets() {
		for (Enfant e : Enfant.values())
			button(e.ordinal(), CX + e.ordinal() * PAS + 10, CY + CH - 19, CW - 20, "Emmener", LemopeButton.Style.PRINCIPAL);
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		for (Enfant e : Enfant.values()) {
			int x = CX + e.ordinal() * PAS;
			boolean dessus = isOver(mouseX, mouseY, x, CY, CW, CH);
			LemopeUI.carte(ms, x, CY, CW, CH, dessus ? e.couleur : theme.slotEdge, theme);
			LemopeUI.gradient(ms, x + 3, CY + 3, CW - 6, NICHE, LemopeUI.mix(theme.slotBg, e.couleur, 0.12f), LemopeUI.mix(theme.slotBg, e.couleur, dessus ? 0.6f : 0.4f));
		}
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(MatrixStack ms, float partialTicks, int mouseX, int mouseY) {
		super.drawGuiContainerBackgroundLayer(ms, partialTicks, mouseX, mouseY);
		for (Enfant e : Enfant.values()) {
			GardienPiquant g = enfants[e.ordinal()];
			g.ticksExisted = playerInventory.player.ticksExisted + e.ordinal() * 13;
			Decor.creature(g, guiLeft + CX + e.ordinal() * PAS + 3, guiTop + CY + 3, CW - 6, NICHE, 0.85F, mouseX, mouseY);
		}
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		for (int i = 0; i < PAROLES.length; i++)
			LemopeUI.smallCentered(ms, font, PAROLES[i], xSize / 2, 12 + i * 9, theme.text);
		for (Enfant e : Enfant.values()) {
			int x = CX + e.ordinal() * PAS, y = CY + NICHE + 6;
			LemopeUI.textCentered(ms, font, e.nom().getString(), x + CW / 2, y, theme.text);
			LemopeUI.smallCentered(ms, font, e.role, x + CW / 2, y + 11, e.couleur);
			List<String> l = LemopeUI.wrap(font, e.pouvoir, (int) ((CW - 8) / 0.75F));
			for (int i = 0; i < l.size(); i++)
				LemopeUI.smallCentered(ms, font, l.get(i), x + CW / 2, y + 21 + i * 7, theme.muted);
		}
		LemopeUI.smallCentered(ms, font, "Les deux autres te rejoindront plus tard, par le troc du chamane.", xSize / 2, ySize - 12, theme.muted);
	}
}
