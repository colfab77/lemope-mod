package net.mcreator.lemopemod.guilde.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.client.gui.screen.Screen;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.GuildeReseau;

import com.mojang.blaze3d.matrix.MatrixStack;

/** La fenetre de l'hotel de ville : age de la cite, taille du territoire, agrandir, montrer les frontieres. */
@OnlyIn(Dist.CLIENT)
public class CiteScreen extends Screen {
	private static final int W = 270, H = 170;
	private final CompoundNBT d;
	private int x, y;

	public CiteScreen(CompoundNBT d) {
		super(new StringTextComponent("Hôtel de ville"));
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
		BlockPos pos = BlockPos.fromLong(d.getLong("pos"));
		Theme t = Theme.GUILDE;
		addButton(new LemopeButton(x + 12, y + H - 28, 120, 16, "Voir les frontières", LemopeButton.Style.SECONDAIRE, t, b -> {
			GuildeReseau.action(GuildeReseau.LIMITES, pos);
			closeScreen();
		}));
		if (d.getBoolean("moi"))
			addButton(new LemopeButton(x + W / 2 - 75, y + H + 4, 150, 18, "Bâtir ma cité (vue du dessus)", LemopeButton.Style.PRINCIPAL, t,
					b -> net.mcreator.lemopemod.village.VillageReseau.ouvrir(pos)));
		if (d.getBoolean("moi") && d.contains("cout")) {
			boolean assez = d.getInt("bourse") >= d.getInt("cout");
			LemopeButton a = new LemopeButton(x + W - 132, y + H - 28, 120, 16, "Âge suivant", assez ? LemopeButton.Style.OR
					: LemopeButton.Style.SECONDAIRE, t, b -> GuildeReseau.action(GuildeReseau.AGRANDIR, pos));
			a.active = assez;
			addButton(a);
		}
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		Theme t = Theme.GUILDE;
		Decor.cadre(ms, x, y, W, H, t);
		Decor.titre(ms, font, x + W / 2, y, d.getString("nom"), t);
		int ix = x + 14, iy = y + 18, iw = W - 28;
		int niveau = d.getInt("niveau"), max = Math.max(1, d.getInt("niveauMax"));
		font.drawStringWithShadow(ms, "Âge : " + d.getString("age"), ix, iy, Theme.OR_CLAIR);
		LemopeUI.textRight(ms, font, "niveau " + niveau + " / " + max, ix + iw, iy, t.muted);
		iy += 12;
		// les ages, comme une frise
		int seg = iw / max;
		for (int i = 0; i < max; i++) {
			int c = i < niveau ? Theme.OR : t.slotBg;
			LemopeUI.rect(ms, ix + i * seg, iy, seg - 2, 5, 0xFF000000);
			LemopeUI.rect(ms, ix + i * seg + 1, iy + 1, seg - 4, 3, c);
		}
		iy += 12;
		int r = d.getInt("rayon");
		font.drawString(ms, "Territoire : " + (2 * r + 1) + " × " + (2 * r + 1) + " blocs", ix, iy, t.text);
		iy += 11;
		LemopeUI.small(ms, font, "Personne d'autre ne peut y casser ni y poser de blocs.", ix, iy, t.muted);
		iy += 9;
		LemopeUI.small(ms, font, "Fondée par " + d.getString("proprio"), ix, iy, t.muted);
		iy += 14;
		LemopeUI.rect(ms, ix, iy, iw, 1, Theme.OR);
		iy += 6;
		if (d.contains("cout")) {
			int rs = d.getInt("rayonSuivant");
			font.drawString(ms, "Âge suivant : " + d.getString("ageSuivant"), ix, iy, t.text);
			iy += 11;
			font.drawString(ms, "Territoire : " + (2 * rs + 1) + " × " + (2 * rs + 1) + " blocs", ix, iy, t.text);
			iy += 11;
			boolean assez = d.getInt("bourse") >= d.getInt("cout");
			font.drawString(ms, "Coût : " + Territoires.montant(d.getInt("cout")), ix, iy, assez ? Theme.OR_CLAIR : Theme.DANGER);
			LemopeUI.textRight(ms, font, "Bourse : " + Territoires.montant(d.getInt("bourse")), ix + iw, iy, t.muted);
		} else {
			font.drawStringWithShadow(ms, "✦ Ta cité a atteint le dernier âge ✦", ix, iy, Theme.OR_CLAIR);
		}
		super.render(ms, mx, my, pt);
	}
}
