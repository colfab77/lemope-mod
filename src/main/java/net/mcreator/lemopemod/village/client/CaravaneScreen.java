package net.mcreator.lemopemod.village.client;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Caravane;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.guilde.Territoires;

import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.List;

/** La fenetre du Comptoir caravanier : ce que le joueur accepte de vendre, ou va la caravane, et la monnaie. */
@OnlyIn(Dist.CLIENT)
public class CaravaneScreen extends Screen {
	private static final int W = 330, H = 194, LIGNE = 14, HAUT = 36, VERS = HAUT + 8 * LIGNE + 4;
	private static final Theme T = Theme.GUILDE;
	/** Ouverte depuis la vue du dessus : on y retourne en fermant. */
	private static boolean depuisVue;
	private final boolean retour;
	private CompoundNBT d;
	private int x, y;

	private CaravaneScreen(CompoundNBT d) {
		super(new StringTextComponent("Comptoir caravanier"));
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
		VillageReseau.demander(VillageReseau.CARAVANE, t);
	}

	public static void recevoir(CompoundNBT t) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.currentScreen instanceof CaravaneScreen) {
			((CaravaneScreen) mc.currentScreen).d = t;
			((CaravaneScreen) mc.currentScreen).init(mc, mc.currentScreen.width, mc.currentScreen.height);
		} else if (t.getBoolean("ouvre"))
			mc.displayGuiScreen(new CaravaneScreen(t));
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

	private Caravane.Destination vers() {
		return Caravane.Destination.values()[Math.floorMod(d.getInt("vers"), Caravane.Destination.values().length)];
	}

	private static String reglage(int garde) {
		return garde < 0 ? "Ne vend pas" : "Garde " + garde;
	}

	@Override
	protected void init() {
		x = (width - W) / 2;
		y = (height - H - 12) / 2;
		int[] garde = d.getIntArray("garde");
		for (Caravane.Famille f : Caravane.Famille.values()) {
			int n = f.ordinal(), g = n < garde.length ? garde[n] : -1;
			addButton(new LemopeButton(x + W - 78, y + HAUT + n * LIGNE, 66, 13, reglage(g), g < 0 ? LemopeButton.Style.SECONDAIRE : LemopeButton.Style.PRINCIPAL, T, b -> demander("garde", n)));
		}
		int l = (W - 24) / 3;
		for (Caravane.Destination k : Caravane.Destination.values())
			addButton(new LemopeButton(x + 12 + k.ordinal() * l, y + VERS, l - 3, 14, k.titre, k == vers() ? LemopeButton.Style.OR : LemopeButton.Style.SECONDAIRE, T, b -> demander("vers", k.ordinal())));
		LemopeButton c = new LemopeButton(x + W / 2 - 122, y + H + 3, 120, 16, "Changer mes pièces", LemopeButton.Style.SECONDAIRE, T, b -> demander("changer", 0));
		c.active = d.getInt("bourse") > 0;
		addButton(c);
		addButton(new LemopeButton(x + W / 2 + 2, y + H + 3, 120, 16, "Fermer", LemopeButton.Style.SECONDAIRE, T, b -> closeScreen()));
	}

	private static ItemStack objet(String id) {
		return new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(id)));
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		Decor.cadre(ms, x, y, W, H, T);
		Decor.titre(ms, font, x + W / 2, y, "Comptoir caravanier", T);
		int x0 = x + 14;
		LemopeUI.small(ms, font, LemopeUI.couper(font, d.getString("etat"), (W - 28) * 4 / 3), x0, y + 15, Theme.OR_CLAIR);
		LemopeUI.small(ms, font, "Entrepôt", x + 126, y + HAUT - 11, T.muted);
		LemopeUI.small(ms, font, "Prix pour 64", x + 194, y + HAUT - 11, T.muted);
		LemopeUI.small(ms, font, "Réserve", x + W - 59, y + HAUT - 11, T.muted);
		int[] stock = d.getIntArray("stock"), trop = d.getIntArray("trop"), prix = d.getIntArray("prix"), garde = d.getIntArray("garde");
		Caravane.Famille[] l = Caravane.Famille.values();
		int part = 0;
		for (Caravane.Famille f : l) {
			int n = f.ordinal(), yy = y + HAUT + n * LIGNE, p = prix[vers().ordinal() * l.length + n];
			part += trop[n];
			if ((n & 1) == 0)
				LemopeUI.rect(ms, x + 10, yy - 1, W - 20, LIGNE, 0x18FFFFFF);
			ms.push();
			itemRenderer.renderItemAndEffectIntoGUI(objet(f.icone), x0, yy - 2);
			ms.pop();
			font.drawString(ms, f.titre, x0 + 20, yy + 2, garde[n] < 0 ? T.muted : T.text);
			LemopeUI.small(ms, font, "" + stock[n] + (trop[n] > 0 ? " (part " + trop[n] + ")" : ""), x + 126, yy + 3, trop[n] > 0 ? 0xFF70D080 : T.muted);
			LemopeUI.small(ms, font, (p % 10 == 0 ? "" + p / 10 : p / 10 + "," + p % 10) + " cuivre" + (vers().aime(f) ? " ▲" : ""), x + 196, yy + 3, vers().aime(f) ? Theme.OR_CLAIR : T.text);
		}
		int yb = y + VERS + 17;
		String m = d.getString("message");
		if (m.isEmpty())
			m = !d.getBoolean("entrepot") ? "Il faut un entrepôt : c'est là que le Fennec prend ce qu'il vend."
					: part == 0 && java.util.Arrays.stream(garde).anyMatch(g -> g >= 0) ? "Rien en trop pour l'instant : elle attend d'avoir de quoi partir."
					: part == 0 ? "Clique sur une réserve : ce qui dépasse part au matin, " + d.getInt("charge") + " piles au plus." : "Elle emporte " + d.getInt("charge") + " piles au plus, et part le matin. Vendre beaucoup fait baisser le prix.";
		LemopeUI.small(ms, font, m, x0, yb, T.text);
		String dernier = d.getString("dernier");
		LemopeUI.small(ms, font, LemopeUI.couper(font, dernier.isEmpty() ? "Trésor : " + Territoires.montant(d.getInt("tresor")) : "Dernier voyage, " + dernier, (W - 28) * 4 / 3), x0, yb + 8, T.muted);
		super.render(ms, mx, my, pt);
		// au survol d'une destination : ce qu'elle aime et ce qu'on en rapporte
		int large = (W - 24) / 3;
		for (Caravane.Destination k : Caravane.Destination.values())
			if (my >= y + VERS && my < y + VERS + 14 && mx >= x + 12 + k.ordinal() * large && mx < x + 9 + (k.ordinal() + 1) * large)
				bulle(ms, k, mx, my);
		for (Caravane.Famille f : l)
			if (f.ordinal() >= Caravane.Famille.CULTURES.ordinal() && mx >= x + W - 78 && mx < x + W - 12
					&& my >= y + HAUT + f.ordinal() * LIGNE && my < y + HAUT + f.ordinal() * LIGNE + 13)
				renderTooltip(ms, new StringTextComponent("La réserve vaut pour chaque sorte de nourriture."), mx, my);
	}

	private void bulle(MatrixStack ms, Caravane.Destination k, int mx, int my) {
		List<net.minecraft.util.text.ITextComponent> t = new java.util.ArrayList<>();
		t.add(new StringTextComponent("§6" + k.titre));
		t.add(new StringTextComponent("§fPaie mieux : " + k.aime1.titre.toLowerCase(java.util.Locale.ROOT) + ", " + k.aime2.titre.toLowerCase(java.util.Locale.ROOT)));
		t.add(new StringTextComponent("§7On en rapporte, au hasard :"));
		for (ItemStack s : k.lots())
			t.add(new StringTextComponent("§7 " + s.getCount() + " ").append(s.getDisplayName()));
		net.minecraftforge.fml.client.gui.GuiUtils.drawHoveringText(ms, t, mx, my, width, height, 220, font);
	}
}
