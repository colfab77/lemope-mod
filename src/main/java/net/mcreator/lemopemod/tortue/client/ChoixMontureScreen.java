package net.mcreator.lemopemod.tortue.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.ui.client.BoutonDecor;
import net.mcreator.lemopemod.tortue.SaufConduit;
import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.entity.MonturesquelettiquenonsquelettiqueEntity;
import net.mcreator.lemopemod.entity.DromaxeEntity;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Le sceau de la reine : quelle monture prend-on pour aller voir l'Empereur ? (voir {@link SaufConduit}) */
@OnlyIn(Dist.CLIENT)
public class ChoixMontureScreen extends Screen {
	private static final int W = 330, H = 222, COL = 148;
	private static final Theme T = Theme.TORTUES;
	private static final String[] NOMS = {"Le Dromaxe", "Le Belbe bleu"};
	private static final String[][] ATOUTS = {
			{"Le plus rapide.", "Il bondit par-dessus", "les ennemis."},
			{"Le plus solide.", "Il encaisse la moitié des coups", "et rien ne te bouscule."}};
	private final LivingEntity[] betes = new LivingEntity[2];
	private int x, y;

	private ChoixMontureScreen() {
		super(new StringTextComponent("Les écuries de la Reine"));
	}

	public static void ouvrir() {
		Minecraft.getInstance().displayGuiScreen(new ChoixMontureScreen());
	}

	private int colonne(int i) {
		return x + 12 + i * (COL + 10);
	}

	@Override
	protected void init() {
		x = (width - W) / 2;
		y = (height - H) / 2 + 3;
		if (betes[0] == null) {
			Entity d = DromaxeEntity.entity.create(minecraft.world), b = MonturesquelettiquenonsquelettiqueEntity.entity.create(minecraft.world);
			betes[0] = (LivingEntity) d;
			betes[1] = (LivingEntity) b;
			if (d instanceof MontureTribu)
				((MontureTribu) d).poserSelle(false);
		}
		for (int i = 0; i < 2; i++) {
			int choix = i;
			addButton(new BoutonDecor(BoutonDecor.Genre.PRINCIPAL, colonne(i) + 14, y + 168, COL - 28, 18, i == 0 ? Decor.Icone.BOTTE : Decor.Icone.BOUCLIER,
					"Le prendre", "", T.buttonBg, T, k -> {
						Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new SaufConduit.Choix(choix));
						closeScreen();
					}));
		}
		addButton(new BoutonDecor(BoutonDecor.Genre.ACTION, x + W - 25, y + 9, 15, 15, Decor.Icone.CROIX, "", "", T.accent, T, k -> closeScreen()));
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		Decor.cadre(ms, x, y, W, H, T);
		for (int i = 0; i < 2; i++) {
			int c = colonne(i), milieu = c + COL / 2;
			Decor.portrait(ms, betes[i], c, y + 28, COL, 88, 1.1F, T, mx, my);
			LemopeUI.textCentered(ms, font, NOMS[i], milieu, y + 121, T.accent);
			for (int l = 0; l < 3; l++)
				LemopeUI.textCentered(ms, font, ATOUTS[i][l], milieu, y + 134 + l * 10, T.text);
		}
		LemopeUI.textCentered(ms, font, "Prêté pour la mission. Ramène-le vivant : il sera à toi.", x + W / 2, y + 197, T.muted);
		super.render(ms, mx, my, pt);
		Decor.titre(ms, font, x + W / 2, y, title.getString(), T);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
