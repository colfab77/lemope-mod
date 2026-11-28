package net.mcreator.lemopemod.ui.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Bouton dessine dans le style de l'univers de la fenetre. */
@OnlyIn(Dist.CLIENT)
public class LemopeButton extends Button {
	public enum Style {
		/** Action principale de la fenetre. */
		PRINCIPAL,
		/** Action secondaire : contour seulement. */
		SECONDAIRE,
		/** Action en or (offrandes, recompenses). */
		OR,
		/** Action qui detruit ou fait perdre quelque chose. */
		DANGER,
		/** Onglet selectionne / non selectionne. */
		ONGLET, ONGLET_ACTIF
	}

	private final Theme theme;
	public Style style;
	public String tooltip;

	public LemopeButton(int x, int y, int w, int h, String label, Style style, Theme theme, IPressable onPress) {
		super(x, y, w, h, new StringTextComponent(label), onPress);
		this.style = style;
		this.theme = theme;
	}

	@Override
	public void renderButton(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
		FontRenderer font = Minecraft.getInstance().fontRenderer;
		boolean hover = this.isHovered() && this.active;
		int bg, shade, txt, edge;
		switch (style) {
			case SECONDAIRE :
			case ONGLET :
				bg = hover ? LemopeUI.mix(theme.bgTop, theme.accent, 0.15f) : theme.bgTop;
				shade = theme.bgBottom;
				txt = hover ? theme.text : theme.muted;
				edge = hover ? theme.accent : theme.slotEdge;
				break;
			case OR :
				bg = hover ? Theme.OR_CLAIR : Theme.OR;
				shade = Theme.OR_SOMBRE;
				txt = 0xFF2B2418;
				edge = 0xFF000000;
				break;
			case DANGER :
				bg = hover ? 0xFF5A1622 : Theme.DANGER_FOND;
				shade = 0xFF1C060A;
				txt = 0xFFFFD4D4;
				edge = Theme.DANGER;
				break;
			default : // PRINCIPAL et ONGLET_ACTIF
				bg = hover ? LemopeUI.mix(theme.buttonBg, 0xFFFFFFFF, 0.15f) : theme.buttonBg;
				shade = theme.buttonShade;
				txt = theme.buttonText;
				edge = hover ? theme.accent : theme.buttonEdge;
		}
		if (!this.active) {
			bg = LemopeUI.mix(bg, 0xFF555555, 0.6f);
			txt = 0xFF8A8A8A;
			edge = 0xFF333333;
		}
		LemopeUI.rect(ms, x, y, width, height, edge);
		LemopeUI.rect(ms, x + 1, y + 1, width - 2, height - 2, bg);
		if (style != Style.SECONDAIRE && style != Style.ONGLET)
			LemopeUI.rect(ms, x + 1, y + height - 3, width - 2, 2, shade);
		String label = getMessage().getString();
		int ty = y + (height - 8) / 2 + (style == Style.SECONDAIRE || style == Style.ONGLET ? 0 : -1) + (this.active && hover ? 0 : 0);
		font.drawString(ms, label, x + (width - font.getStringWidth(label)) / 2f, ty, txt);
	}
}
