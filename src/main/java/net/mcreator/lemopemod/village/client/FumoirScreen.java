package net.mcreator.lemopemod.village.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Fumoir;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.client.Decor;

import com.mojang.blaze3d.matrix.MatrixStack;

/** La fenetre du Fumoir : quelle viande fumer, et avec quel bois. */
@OnlyIn(Dist.CLIENT)
public class FumoirScreen extends Screen {
	private static final int W = 340, H = 200, LIGNE = 17, HAUT = 58;
	private static final Theme T = Theme.GUILDE;
	/** Ouverte depuis la vue du dessus : on y retourne en fermant. */
	private static boolean depuisVue;
	private final boolean retour;
	private CompoundNBT d;
	private int x, y;

	private FumoirScreen(CompoundNBT d) {
		super(new StringTextComponent("Fumoir et halle de guerre"));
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
		VillageReseau.demander(VillageReseau.FUMOIR, t);
	}

	public static void recevoir(CompoundNBT t) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.currentScreen instanceof FumoirScreen) {
			((FumoirScreen) mc.currentScreen).d = t;
			((FumoirScreen) mc.currentScreen).init(mc, mc.currentScreen.width, mc.currentScreen.height);
		} else if (t.getBoolean("ouvre"))
			mc.displayGuiScreen(new FumoirScreen(t));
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

	private int lu(String cle, Fumoir.Viande p) {
		int[] l = d.getIntArray(cle);
		return p.ordinal() < l.length ? l[p.ordinal()] : 0;
	}

	@Override
	protected void init() {
		x = (width - W) / 2;
		y = (height - H - 20) / 2;
		for (Fumoir.Viande p : Fumoir.Viande.values()) {
			int v = lu("choix", p);
			addButton(new LemopeButton(x + W - 98, y + HAUT + p.ordinal() * LIGNE + 1, 86, 14, v == 0 ? "La laisse crue" : v == 1 ? "Garde 16 crues" : "Fume tout", v == 0 ? LemopeButton.Style.SECONDAIRE : LemopeButton.Style.PRINCIPAL, T,
					z -> demander("choix", p.ordinal())));
		}
		addButton(new LemopeButton(x + W / 2 - 124, y + H + 3, 150, 16, "Bois : " + Fumoir.BOIS[Math.floorMod(d.getInt("bois"), Fumoir.BOIS.length)] + " (" + d.getInt("buches") + ")", LemopeButton.Style.SECONDAIRE, T, b -> demander("bois", 0)));
		addButton(new LemopeButton(x + W / 2 + 34, y + H + 3, 90, 16, "Fermer", LemopeButton.Style.SECONDAIRE, T, b -> closeScreen()));
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		Decor.cadre(ms, x, y, W, H, T);
		Decor.titre(ms, font, x + W / 2, y, "Fumoir et halle de guerre", T);
		int x0 = x + 14, large = (W - 28) * 4 / 3;
		LemopeUI.small(ms, font, LemopeUI.couper(font, d.getString("etat"), large), x0, y + 15, Theme.OR_CLAIR);
		LemopeUI.small(ms, font, "Une bûche fume huit parts. Mets la viande et le bois à l'entrepôt.", x0, y + 26, T.muted);
		int n = d.getInt("total");
		LemopeUI.small(ms, font, "Pendant un raid, son cor donne de la force et sa viande soigne les défenseurs." + (n == 0 ? "" : "   Déjà fumé : " + n + "."), x0, y + 36, 0xFF70D080);
		LemopeUI.small(ms, font, "Viande", x0, y + HAUT - 9, T.muted);
		LemopeUI.small(ms, font, "Crue", x + W - 176, y + HAUT - 9, T.muted);
		LemopeUI.small(ms, font, "Fumée", x + W - 140, y + HAUT - 9, T.muted);
		for (Fumoir.Viande p : Fumoir.Viande.values()) {
			int yy = y + HAUT + p.ordinal() * LIGNE;
			if ((p.ordinal() & 1) == 0)
				LemopeUI.rect(ms, x + 10, yy - 1, W - 20, LIGNE, 0x18FFFFFF);
			ItemStack f = new ItemStack(p.fume());
			itemRenderer.renderItemAndEffectIntoGUI(f, x0, yy);
			font.drawString(ms, p.titre, x0 + 22, yy, T.text);
			LemopeUI.small(ms, font, "Donne : " + f.getDisplayName().getString(), x0 + 22, yy + 9, T.muted);
			font.drawString(ms, "" + lu("cru", p), x + W - 176, yy + 4, T.text);
			font.drawString(ms, "" + lu("fume", p), x + W - 140, yy + 4, T.text);
		}
		super.render(ms, mx, my, pt);
	}
}
