package net.mcreator.lemopemod.ui.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Bouton des grands menus : une carte (icone au-dessus du mot) ou une barre (icone puis mot). */
@OnlyIn(Dist.CLIENT)
public class BoutonDecor extends Button {
	public enum Genre {
		/** Un choix parmi plusieurs : grande icone, un mot. */
		CARTE,
		/** Une action. */
		ACTION,
		/** L'action la plus utile du menu, en couleur. */
		PRINCIPAL
	}

	private final Theme theme;
	private final Genre genre;
	public final Decor.Icone icone;
	/** Couleur quand la carte est choisie. */
	private final int couleur;
	/** La phrase d'explication (affichee par l'ecran). */
	public final String aide;
	public boolean choisie;

	public BoutonDecor(Genre genre, int x, int y, int w, int h, Decor.Icone icone, String mot, String aide, int couleur, Theme theme, IPressable action) {
		super(x, y, w, h, new StringTextComponent(mot), action);
		this.genre = genre;
		this.icone = icone;
		this.aide = aide;
		this.couleur = couleur;
		this.theme = theme;
	}

	@Override
	public void renderButton(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
		FontRenderer font = Minecraft.getInstance().fontRenderer;
		Theme t = this.theme;
		boolean survol = this.isHovered() && this.active;
		String mot = getMessage().getString();
		int haut, bas, bord, texte, dessin;
		if (!this.active) {
			haut = bas = LemopeUI.mix(t.bgBottom, 0xFF303030, 0.35f);
			bord = LemopeUI.mix(t.slotEdge, 0xFF202020, 0.6f);
			texte = dessin = LemopeUI.mix(t.muted, t.bgBottom, 0.5f);
		} else if (this.genre == Genre.PRINCIPAL) {
			haut = LemopeUI.mix(this.couleur, 0xFFFFFFFF, survol ? 0.35f : 0.12f);
			bas = LemopeUI.mix(this.couleur, 0xFF000000, survol ? 0.25f : 0.45f);
			bord = survol ? 0xFFFFFFFF : LemopeUI.mix(this.couleur, 0xFFFFFFFF, 0.4f);
			texte = dessin = 0xFFFFFFFF;
		} else if (this.choisie) {
			haut = LemopeUI.mix(t.bgTop, this.couleur, 0.5f);
			bas = LemopeUI.mix(t.bgBottom, this.couleur, 0.18f);
			bord = this.couleur;
			texte = 0xFFFFFFFF;
			dessin = LemopeUI.mix(this.couleur, 0xFFFFFFFF, 0.55f);
		} else {
			haut = LemopeUI.mix(t.bgTop, 0xFFFFFFFF, survol ? 0.2f : 0.07f);
			bas = t.bgBottom;
			bord = survol ? t.frame : t.slotEdge;
			texte = survol ? 0xFFFFFFFF : t.text;
			dessin = survol ? 0xFFFFFFFF : LemopeUI.mix(t.muted, t.frame, 0.5f);
		}
		if (this.choisie && this.active)
			Decor.plaque(ms, x - 1, y - 1, width + 2, height + 2, (this.couleur & 0x00FFFFFF) | 0x80000000, bas, bas);
		Decor.plaque(ms, x, y, width, height, bord, haut, bas);
		if (this.genre == Genre.CARTE) {
			int cx = x + width / 2;
			if (this.choisie)
				Decor.halo(ms, cx, y + 13, 17, (this.couleur & 0x00FFFFFF) | 0xA0000000);
			Decor.iconeOmbre(ms, this.icone, cx - 8, y + 5, 16, dessin);
			font.drawStringWithShadow(ms, mot, cx - font.getStringWidth(mot) / 2f, y + height - 12, texte);
		} else if (mot.isEmpty()) {
			int n = Math.min(12, Math.min(width, height) - 4);
			Decor.iconeOmbre(ms, this.icone, x + (width - n) / 2, y + (height - n) / 2, n, dessin);
		} else {
			int lw = font.getStringWidth(mot) + (this.icone == null ? 0 : 15);
			int lx = x + (width - lw) / 2;
			if (this.icone != null) {
				Decor.iconeOmbre(ms, this.icone, lx, y + (height - 12) / 2, 12, dessin);
				lx += 15;
			}
			font.drawStringWithShadow(ms, mot, lx, y + (height - 8) / 2f, texte);
		}
	}
}
