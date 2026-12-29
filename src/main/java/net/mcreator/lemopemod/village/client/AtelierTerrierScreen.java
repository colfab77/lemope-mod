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
import net.mcreator.lemopemod.village.Atelier;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.client.Decor;

import com.mojang.blaze3d.matrix.MatrixStack;

/** La fenetre de l'Atelier-terrier : comment faire casser, et combien de chaque chose le Rat doit garder en reserve. */
@OnlyIn(Dist.CLIENT)
public class AtelierTerrierScreen extends Screen {
	private static final int W = 330, H = 182, LIGNE = 18, HAUT = 78;
	private static final Theme T = Theme.GUILDE;
	/** Ouverte depuis la vue du dessus : on y retourne en fermant. */
	private static boolean depuisVue;
	private final boolean retour;
	private CompoundNBT d;
	private int x, y;

	private AtelierTerrierScreen(CompoundNBT d) {
		super(new StringTextComponent("Atelier-terrier"));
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
		VillageReseau.demander(VillageReseau.ATELIER, t);
	}

	public static void recevoir(CompoundNBT t) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.currentScreen instanceof AtelierTerrierScreen) {
			((AtelierTerrierScreen) mc.currentScreen).d = t;
			((AtelierTerrierScreen) mc.currentScreen).init(mc, mc.currentScreen.width, mc.currentScreen.height);
		} else if (t.getBoolean("ouvre"))
			mc.displayGuiScreen(new AtelierTerrierScreen(t));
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

	private boolean ferme(Atelier.Produit p) {
		return p.niveau > d.getInt("niveau");
	}

	private int lu(String cle, Atelier.Produit p) {
		int[] l = d.getIntArray(cle);
		return p.ordinal() < l.length ? l[p.ordinal()] : 0;
	}

	@Override
	protected void init() {
		x = (width - W) / 2;
		y = (height - H - 20) / 2;
		for (Atelier.Produit p : Atelier.Produit.values()) {
			int v = lu("voulu", p);
			LemopeButton b = new LemopeButton(x + W - 84, y + HAUT + p.ordinal() * LIGNE + 1, 72, 14, ferme(p) ? "Niveau " + p.niveau : v == 0 ? "N'en fait pas" : "En garder " + v,
					v == 0 ? LemopeButton.Style.SECONDAIRE : LemopeButton.Style.PRINCIPAL, T, z -> demander("voulu", p.ordinal()));
			b.active = !ferme(p);
			addButton(b);
		}
		addButton(new LemopeButton(x + W / 2 - 60, y + H + 3, 120, 16, "Fermer", LemopeButton.Style.SECONDAIRE, T, b -> closeScreen()));
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		Decor.cadre(ms, x, y, W, H, T);
		Decor.titre(ms, font, x + W / 2, y, "Atelier-terrier", T);
		int x0 = x + 14, large = (W - 28) * 4 / 3;
		LemopeUI.small(ms, font, LemopeUI.couper(font, d.getString("etat"), large), x0, y + 15, Theme.OR_CLAIR);
		// la casse
		LemopeUI.rect(ms, x + 10, y + 25, W - 20, 36, 0x18FFFFFF);
		itemRenderer.renderItemAndEffectIntoGUI(new ItemStack(Items.BARREL), x0, y + 34);
		int n = d.getInt("attend");
		font.drawString(ms, n == 0 ? "Rien à casser" : n + (n > 1 ? " objets à casser" : " objet à casser"), x0 + 22, y + 28, T.text);
		LemopeUI.small(ms, font, "Mets tes outils et armures dans les tonneaux de l'atelier : il rend " + d.getInt("part") + " %", x0 + 22, y + 39, T.muted);
		LemopeUI.small(ms, font, "de la matière, moins s'ils sont usés. Un objet renommé n'est jamais cassé.", x0 + 22, y + 46, T.muted);
		String dernier = d.getString("dernier");
		if (!dernier.isEmpty())
			LemopeUI.small(ms, font, LemopeUI.couper(font, dernier, (W - 50) * 4 / 3), x0 + 22, y + 53, 0xFF70D080);
		// les commandes
		LemopeUI.small(ms, font, "Il fabrique", x0, y + HAUT - 9, T.muted);
		LemopeUI.small(ms, font, "En réserve", x + W - 128, y + HAUT - 9, T.muted);
		LemopeUI.small(ms, font, "Commande", x + W - 66, y + HAUT - 9, T.muted);
		for (Atelier.Produit p : Atelier.Produit.values()) {
			int yy = y + HAUT + p.ordinal() * LIGNE;
			if ((p.ordinal() & 1) == 0)
				LemopeUI.rect(ms, x + 10, yy - 1, W - 20, LIGNE, 0x18FFFFFF);
			itemRenderer.renderItemAndEffectIntoGUI(new ItemStack(p.objet()), x0, yy);
			font.drawString(ms, p.titre + (p.nombre > 1 ? " ×" + p.nombre : ""), x0 + 22, yy + 1, ferme(p) ? T.muted : T.text);
			LemopeUI.small(ms, font, p.recette, x0 + 22, yy + 10, T.muted);
			int peut = lu("peut", p);
			LemopeUI.small(ms, font, "" + lu("stock", p), x + W - 128, yy + 2, T.text);
			if (!ferme(p))
				LemopeUI.small(ms, font, peut > 0 ? "peut +" + peut : "il manque", x + W - 128, yy + 9, peut > 0 ? 0xFF70D080 : 0xFFE08060);
		}
		super.render(ms, mx, my, pt);
	}
}
