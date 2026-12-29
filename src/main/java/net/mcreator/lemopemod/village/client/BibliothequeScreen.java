package net.mcreator.lemopemod.village.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Bibliotheque;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.client.Decor;

import com.mojang.blaze3d.matrix.MatrixStack;

/** La fenetre de la Bibliotheque : ou en est la copie, et quelle recherche l'Encrier poursuit. */
@OnlyIn(Dist.CLIENT)
public class BibliothequeScreen extends Screen {
	private static final int W = 340, H = 214, LIGNE = 24, HAUT = 62, TEXTE = 212;
	private static final Theme T = Theme.GUILDE;
	private static final int VERT = 0xFF70D080, ROUGE = 0xFFE08060;
	private static boolean depuisVue;
	private final boolean retour;
	private CompoundNBT d;
	private int x, y;

	private BibliothequeScreen(CompoundNBT d) {
		super(new StringTextComponent("Bibliothèque"));
		this.d = d;
		this.retour = depuisVue;
		depuisVue = false;
	}

	public static void demander(String op, int n) {
		if (op.equals("ouvrir"))
			depuisVue = Minecraft.getInstance().currentScreen instanceof VueScreen;
		CompoundNBT t = new CompoundNBT();
		t.putString("op", op);
		t.putInt("n", n);
		VillageReseau.demander(VillageReseau.BIBLIOTHEQUE, t);
	}

	public static void recevoir(CompoundNBT t) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.currentScreen instanceof BibliothequeScreen) {
			((BibliothequeScreen) mc.currentScreen).d = t;
			mc.currentScreen.init(mc, mc.currentScreen.width, mc.currentScreen.height);
		} else if (t.getBoolean("ouvre"))
			mc.displayGuiScreen(new BibliothequeScreen(t));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void closeScreen() {
		super.closeScreen();
		if (retour)
			VillageReseau.ouvrir(BlockPos.fromLong(d.getLong("hotel")));
	}

	private int lu(String cle, int i) {
		int[] l = d.getIntArray(cle);
		return i < l.length ? l[i] : 0;
	}

	@Override
	protected void init() {
		x = (width - W) / 2;
		y = (height - H - 20) / 2;
		for (Bibliotheque.Recherche r : Bibliotheque.Recherche.values()) {
			int i = r.ordinal(), etat = lu("etats", i);
			boolean voulue = d.getInt("voulue") == i;
			LemopeButton b = new LemopeButton(x + W - 92, y + HAUT + i * LIGNE + 4, 78, 15, etat == 3 ? "Terminée" : etat == 4 ? "Niveau 2" : voulue ? "En cours" : "Étudier",
					voulue ? LemopeButton.Style.PRINCIPAL : LemopeButton.Style.SECONDAIRE, T, z -> demander("etudier", i));
			b.active = etat < 3;
			addButton(b);
		}
		addButton(new LemopeButton(x + W / 2 - 60, y + H + 3, 120, 16, "Fermer", LemopeButton.Style.SECONDAIRE, T, b -> closeScreen()));
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		Decor.cadre(ms, x, y, W, H, T);
		Decor.titre(ms, font, x + W / 2, y, "Bibliothèque", T);
		int x0 = x + 14;
		LemopeUI.small(ms, font, LemopeUI.couper(font, d.getString("etat"), (W - 28) * 4 / 3), x0, y + 15, Theme.OR_CLAIR);
		// la copie
		LemopeUI.rect(ms, x + 10, y + 25, W - 20, 27, 0x18FFFFFF);
		itemRenderer.renderItemAndEffectIntoGUI(new ItemStack(Items.BARREL), x0, y + 30);
		String copie = d.getString("copie"), souci = d.getString("souci");
		int n = d.getInt("attend");
		font.drawString(ms, LemopeUI.couper(font, !copie.isEmpty() ? "Copie : " + copie + ", " + d.getInt("copieAvance") + " %" : n == 0 ? "Rien à copier" : n + " à copier", W - 60), x0 + 22, y + 28, T.text);
		LemopeUI.small(ms, font, LemopeUI.couper(font, !souci.isEmpty() ? souci : "Mets un livre enchanté, un livre écrit ou un parchemin dans ses tonneaux : tu en auras deux.", (W - 50) * 4 / 3), x0 + 22, y + 40,
				!souci.isEmpty() ? ROUGE : T.muted);
		LemopeUI.small(ms, font, "Recherches pour toute la cité", x0, y + HAUT - 8, T.muted);
		for (Bibliotheque.Recherche r : Bibliotheque.Recherche.values()) {
			int i = r.ordinal(), yy = y + HAUT + i * LIGNE, rang = lu("rangs", i), etat = lu("etats", i);
			if ((i & 1) == 0)
				LemopeUI.rect(ms, x + 10, yy, W - 20, LIGNE, 0x18FFFFFF);
			font.drawString(ms, r.titre, x0, yy + 1, T.text);
			for (int k = 0; k < Bibliotheque.RANGS; k++)
				Decor.icone(ms, Decor.Icone.ETOILE, x0 + 124 + k * 10, yy, 9, k < rang ? Theme.OR_CLAIR : 0xFF45506A);
			int suivant = Math.min(Bibliotheque.RANGS, rang + 1);
			LemopeUI.small(ms, font, LemopeUI.couper(font, r.effet(suivant) + ".", TEXTE * 4 / 3), x0, yy + 10, T.muted);
			String prix = etat == 3 ? "" : etat == 2 ? "Étude à " + lu("avance", i) + " %" : etat == 4 ? "Le dernier rang demande la bibliothèque de niveau 2" : r.prix(suivant);
			LemopeUI.small(ms, font, prix, x0, yy + 17, etat == 0 ? ROUGE : etat == 4 ? T.muted : VERT);
		}
		super.render(ms, mx, my, pt);
	}
}
