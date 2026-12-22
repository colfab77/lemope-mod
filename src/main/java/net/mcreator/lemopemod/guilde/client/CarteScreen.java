package net.mcreator.lemopemod.guilde.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.client.gui.screen.Screen;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.Guilde;

import com.mojang.blaze3d.matrix.MatrixStack;

/** La carte d'aventurier : grand sceau du rang, nom, points de guilde, quetes accomplies, bourse et cite. */
@OnlyIn(Dist.CLIENT)
public class CarteScreen extends Screen {
	private static final int W = 236, H = 132;
	private final CompoundNBT d;
	private int x, y;

	public CarteScreen(CompoundNBT d) {
		super(new StringTextComponent("Carte d'aventurier"));
		this.d = d;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		x = (width - W) / 2;
		y = (height - H) / 2;
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		Theme t = Theme.GUILDE;
		Decor.cadre(ms, x, y, W, H, t);
		Decor.titre(ms, font, x + W / 2, y, "Carte d'aventurier", t);
		int niveau = Math.max(0, Math.min(Guilde.RANGS.length - 1, d.getInt("niveau")));
		int couleur = Guilde.COULEURS[niveau];
		// ---- sceau du rang
		int sx = x + 14, sy = y + 18, sw = 62, sh = 74;
		LemopeUI.rect(ms, sx - 1, sy - 1, sw + 2, sh + 2, 0xFF000000);
		LemopeUI.gradient(ms, sx, sy, sw, sh, LemopeUI.mix(couleur, 0xFF000000, 0.35f), LemopeUI.mix(couleur, 0xFF000000, 0.75f));
		LemopeUI.outline(ms, sx + 2, sy + 2, sw - 4, sh - 4, Theme.OR);
		LemopeUI.textCentered(ms, font, "RANG", sx + sw / 2, sy + 7, Theme.OR_CLAIR);
		String r = Guilde.RANGS[niveau];
		ms.push();
		float e = r.length() > 1 ? 2.4f : 3.6f;
		ms.translate(sx + sw / 2f, sy + 24, 0);
		ms.scale(e, e, 1);
		font.drawStringWithShadow(ms, r, -font.getStringWidth(r) / 2f, 0, 0xFFFFFFFF);
		ms.pop();
		LemopeUI.smallCentered(ms, font, "Grande Guilde", sx + sw / 2, sy + sh - 12, Theme.OR_CLAIR);
		// ---- informations
		int ix = sx + sw + 12, iy = y + 18, iw = x + W - 14 - ix;
		font.drawStringWithShadow(ms, d.getString("nom"), ix, iy, Theme.OR_CLAIR);
		iy += 12;
		LemopeUI.rect(ms, ix, iy, iw, 1, Theme.OR);
		iy += 5;
		int pts = d.getInt("points"), seuil = d.getInt("seuil"), base = d.getInt("seuilActuel");
		font.drawString(ms, "Points de guilde : " + pts, ix, iy, t.text);
		iy += 11;
		if (seuil > 0) {
			LemopeUI.bar(ms, ix, iy, iw, 5, Math.max(0, Math.min(1, (pts - base) / (double) Math.max(1, seuil - base))), Theme.OR_CLAIR, Theme.OR,
					Theme.OR_SOMBRE, t.slotBg);
			iy += 8;
			LemopeUI.small(ms, font, "Rang " + Guilde.RANGS[niveau + 1] + " à " + seuil + " points", ix, iy, t.muted);
		} else {
			LemopeUI.small(ms, font, "Rangs suivants : plus tard (donjon, butin)", ix, iy, t.muted);
		}
		iy += 12;
		font.drawString(ms, "Quêtes de guilde : " + d.getInt("quetes"), ix, iy, t.text);
		iy += 11;
		font.drawString(ms, "Bourse : " + Territoires.montant(d.getInt("bourse")), ix, iy, t.text);
		iy += 11;
		if (d.contains("cite"))
			font.drawString(ms, d.getString("cite") + " (" + d.getString("age") + ")", ix, iy, Theme.OR_CLAIR);
		else
			LemopeUI.small(ms, font, "Pas encore de cité", ix, iy, t.muted);
		LemopeUI.small(ms, font, "Accroupi + clic droit : aller à la guilde, revenir", x + 12, y + H - 16, t.muted);
		super.render(ms, mx, my, pt);
	}
}
