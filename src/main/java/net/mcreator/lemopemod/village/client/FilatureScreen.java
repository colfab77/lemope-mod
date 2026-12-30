package net.mcreator.lemopemod.village.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Filature;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.client.Decor;

import com.mojang.blaze3d.matrix.MatrixStack;

/** La fenetre du Filature : combien de chaque chose l'Arachne garde en reserve, la couleur et le motif de la cite. */
@OnlyIn(Dist.CLIENT)
public class FilatureScreen extends Screen {
	private static final int W = 340, H = 200, LIGNE = 17, HAUT = 58;
	private static final Theme T = Theme.GUILDE;
	/** Ouverte depuis la vue du dessus : on y retourne en fermant. */
	private static boolean depuisVue;
	private final boolean retour;
	private CompoundNBT d;
	private int x, y;

	private FilatureScreen(CompoundNBT d) {
		super(new StringTextComponent("Filature des Arachnes"));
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
		VillageReseau.demander(VillageReseau.FILATURE, t);
	}

	public static void recevoir(CompoundNBT t) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.currentScreen instanceof FilatureScreen) {
			((FilatureScreen) mc.currentScreen).d = t;
			((FilatureScreen) mc.currentScreen).init(mc, mc.currentScreen.width, mc.currentScreen.height);
		} else if (t.getBoolean("ouvre"))
			mc.displayGuiScreen(new FilatureScreen(t));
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

	private boolean ferme(Filature.Produit p) {
		return p.niveau > d.getInt("niveau");
	}

	private int lu(String cle, Filature.Produit p) {
		int[] l = d.getIntArray(cle);
		return p.ordinal() < l.length ? l[p.ordinal()] : 0;
	}

	@Override
	protected void init() {
		x = (width - W) / 2;
		y = (height - H - 20) / 2;
		for (Filature.Produit p : Filature.Produit.values()) {
			int v = lu("voulu", p);
			LemopeButton b = new LemopeButton(x + W - 84, y + HAUT + p.ordinal() * LIGNE + 1, 72, 14, ferme(p) ? "Niveau " + p.niveau : v == 0 ? "N'en fait pas" : "En garder " + v,
					v == 0 ? LemopeButton.Style.SECONDAIRE : LemopeButton.Style.PRINCIPAL, T, z -> demander("voulu", p.ordinal()));
			b.active = !ferme(p);
			addButton(b);
		}
		addButton(new LemopeButton(x + 14, y + H + 3, 112, 16, "Couleur : " + Filature.COULEURS[d.getInt("couleur")], LemopeButton.Style.PRINCIPAL, T, b -> demander("couleur", hasShiftDown() ? -1 : 1)));
		addButton(new LemopeButton(x + 130, y + H + 3, 112, 16, "Bannière : " + Filature.MOTIFS[d.getInt("motif")], LemopeButton.Style.PRINCIPAL, T, b -> demander("motif", 0)));
		addButton(new LemopeButton(x + W - 94, y + H + 3, 80, 16, "Fermer", LemopeButton.Style.SECONDAIRE, T, b -> closeScreen()));
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		Decor.cadre(ms, x, y, W, H, T);
		Decor.titre(ms, font, x + W / 2, y, "Filature des Arachnes", T);
		int x0 = x + 14, large = (W - 28) * 4 / 3;
		LemopeUI.small(ms, font, LemopeUI.couper(font, d.getString("etat"), large), x0, y + 15, Theme.OR_CLAIR);
		LemopeUI.small(ms, font, "Elle file 24 ficelles par jour et par niveau. Mets la laine et le reste à l'entrepôt.", x0, y + 26, T.muted);
		int l = d.getInt("lances"), n = d.getInt("filets");
		LemopeUI.small(ms, font, (n == 0 ? "Aucun filet n'est tendu." : n + " filets tendus " + (d.getBoolean("murs") ? "sur les murs" : "devant l'entrepôt") + " : ils tomberont sur les pillards.") + (l == 0 ? "" : "   Déjà tombés : " + l + "."), x0, y + 36, n == 0 ? T.muted : 0xFF70D080);
		// les commandes
		LemopeUI.small(ms, font, "Elle tisse", x0, y + HAUT - 9, T.muted);
		LemopeUI.small(ms, font, "En réserve", x + W - 128, y + HAUT - 9, T.muted);
		LemopeUI.small(ms, font, "Commande", x + W - 66, y + HAUT - 9, T.muted);
		for (Filature.Produit p : Filature.Produit.values()) {
			int yy = y + HAUT + p.ordinal() * LIGNE;
			if ((p.ordinal() & 1) == 0)
				LemopeUI.rect(ms, x + 10, yy - 1, W - 20, LIGNE, 0x18FFFFFF);
			itemRenderer.renderItemAndEffectIntoGUI(p.image(d.getInt("couleur"), d.getInt("motif")), x0, yy);
			font.drawString(ms, p.titre + (p.nombre > 1 ? " ×" + p.nombre : ""), x0 + 22, yy, ferme(p) ? T.muted : T.text);
			LemopeUI.small(ms, font, p.recette, x0 + 22, yy + 9, T.muted);
			int peut = lu("peut", p);
			LemopeUI.small(ms, font, "" + lu("stock", p), x + W - 128, yy + 2, T.text);
			if (!ferme(p))
				LemopeUI.small(ms, font, peut > 0 ? "peut +" + peut : "il manque", x + W - 128, yy + 9, peut > 0 ? 0xFF70D080 : 0xFFE08060);
		}
		super.render(ms, mx, my, pt);
	}
}
