package net.mcreator.lemopemod.cuisine.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ICraftingRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.cuisine.AtelierReseau;
import net.mcreator.lemopemod.cuisine.AtelierCuisine;

import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.List;
import java.util.Comparator;
import java.util.ArrayList;

/**
 * L'atelier de cuisine (retour du 13 decembre, d'apres la capture envoyee) : a gauche tous les plats, ceux qu'on peut
 * faire d'abord ; a droite le plat choisi, ses ingredients (« en stock / il faut ») et les boutons Cuisiner, x10, Tout.
 * Les ingredients comptent l'inventaire et les coffres, tonneaux et tiroirs a 5 blocs.
 */
@OnlyIn(Dist.CLIENT)
public class AtelierScreen extends Screen {
	private static final Theme T = Theme.ALCHIMIE;
	private static final int W = 330, H = 214, COLS = 7, LIGNES = 8, C = 20;
	private AtelierReseau.Stock stock;
	private final List<ICraftingRecipe> plats = new ArrayList<>();
	private ICraftingRecipe choisi;
	private int x0, y0, defile;
	private LemopeButton un, dix, tout;

	/** Un ingredient du plat choisi : ce qu'il faut et combien on en a. */
	private static class Besoin {
		final Ingredient ing;
		int faut, a;

		Besoin(Ingredient ing) {
			this.ing = ing;
		}
	}

	private final List<Besoin> besoins = new ArrayList<>();

	private AtelierScreen(AtelierReseau.Stock s) {
		super(new StringTextComponent("Atelier de cuisine"));
		this.stock = s;
	}

	public static void recevoir(AtelierReseau.Stock s) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.currentScreen instanceof AtelierScreen && ((AtelierScreen) mc.currentScreen).stock.pos.equals(s.pos)) {
			AtelierScreen e = (AtelierScreen) mc.currentScreen;
			e.stock = s;
			e.trier();
			e.calculer();
		} else if (s.ouvrir)
			mc.displayGuiScreen(new AtelierScreen(s));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		x0 = (width - W) / 2;
		y0 = (height - H) / 2;
		if (plats.isEmpty() && minecraft.world != null) {
			plats.addAll(minecraft.world.getRecipeManager().getRecipesForType(AtelierCuisine.TYPE));
			trier();
		}
		int bx = x0 + 168, by = y0 + H - 30;
		un = addButton(new LemopeButton(bx, by, 64, 18, "Cuisiner", LemopeButton.Style.PRINCIPAL, T, b -> cuisiner(1)));
		dix = addButton(new LemopeButton(bx + 68, by, 40, 18, "x10", LemopeButton.Style.SECONDAIRE, T, b -> cuisiner(10)));
		tout = addButton(new LemopeButton(bx + 112, by, 40, 18, "Tout", LemopeButton.Style.SECONDAIRE, T, b -> cuisiner(0)));
		if (choisi == null && !plats.isEmpty())
			choisi = plats.get(0);
		calculer();
	}

	/** Combien de fois chaque plat (calcule quand le stock change, pas a chaque image). */
	private final java.util.Map<ICraftingRecipe, Integer> nb = new java.util.HashMap<>();

	private int possibles(ICraftingRecipe r) {
		Integer n = nb.get(r);
		if (n == null) {
			n = compter(r);
			nb.put(r, n);
		}
		return n;
	}

	private int compter(ICraftingRecipe r) {
		List<Besoin> l = besoinsDe(r);
		if (l.isEmpty())
			return 0;
		int n = Integer.MAX_VALUE;
		for (Besoin b : l)
			n = Math.min(n, b.a / b.faut);
		return n;
	}

	/** Les plats qu'on peut faire d'abord, puis par nom. */
	private void trier() {
		nb.clear();
		plats.sort(Comparator.<ICraftingRecipe>comparingInt(r -> possibles(r) > 0 ? 0 : 1)
				.thenComparing(r -> r.getRecipeOutput().getDisplayName().getString()));
	}

	private List<Besoin> besoinsDe(ICraftingRecipe r) {
		List<Besoin> l = new ArrayList<>();
		for (Ingredient i : r.getIngredients()) {
			if (i.hasNoMatchingItems())
				continue;
			Besoin meme = null;
			for (Besoin b : l)
				if (memes(b.ing, i))
					meme = b;
			if (meme == null) {
				meme = new Besoin(i);
				meme.a = stock.pour(i);
				l.add(meme);
			}
			meme.faut++;
		}
		return l;
	}

	private static boolean memes(Ingredient a, Ingredient b) {
		ItemStack[] x = a.getMatchingStacks(), y = b.getMatchingStacks();
		if (x.length != y.length)
			return false;
		for (int k = 0; k < x.length; k++)
			if (x[k].getItem() != y[k].getItem())
				return false;
		return true;
	}

	private void calculer() {
		besoins.clear();
		if (choisi != null)
			besoins.addAll(besoinsDe(choisi));
		int n = choisi == null ? 0 : possibles(choisi);
		if (un != null) {
			un.active = n >= 1;
			dix.active = n >= 2;
			tout.active = n >= 1;
		}
	}

	private void cuisiner(int fois) {
		if (choisi != null)
			AtelierReseau.demander(stock.pos, choisi.getId().toString(), fois);
	}

	// ---------- souris ----------
	private int platSous(double mx, double my) {
		int gx = x0 + 12, gy = y0 + 26;
		if (mx < gx || my < gy || mx >= gx + COLS * C || my >= gy + LIGNES * C)
			return -1;
		int i = (defile + (int) ((my - gy) / C)) * COLS + (int) ((mx - gx) / C);
		return i < plats.size() ? i : -1;
	}

	@Override
	public boolean mouseClicked(double mx, double my, int bouton) {
		int i = platSous(mx, my);
		if (i >= 0) {
			choisi = plats.get(i);
			calculer();
			return true;
		}
		return super.mouseClicked(mx, my, bouton);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double d) {
		int max = Math.max(0, (plats.size() + COLS - 1) / COLS - LIGNES);
		defile = Math.max(0, Math.min(max, defile - (int) Math.signum(d)));
		return true;
	}

	// ---------- dessin ----------
	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		LemopeUI.panel(ms, x0, y0, W, H, T);
		LemopeUI.titlePlate(ms, font, x0 + W / 2, y0 - 2, "Atelier de cuisine", T);
		// la liste des plats
		int gx = x0 + 12, gy = y0 + 26;
		LemopeUI.rect(ms, gx - 1, gy - 1, COLS * C + 2, LIGNES * C + 2, 0xFF000000);
		for (int l = 0; l < LIGNES; l++)
			for (int k = 0; k < COLS; k++) {
				int i = (defile + l) * COLS + k;
				int x = gx + k * C, y = gy + l * C;
				ICraftingRecipe r = i < plats.size() ? plats.get(i) : null;
				LemopeUI.rect(ms, x, y, C, C, r != null && r == choisi ? T.accent : T.slotEdge);
				LemopeUI.rect(ms, x + 1, y + 1, C - 2, C - 2, T.slotBg);
				if (r == null)
					continue;
				itemRenderer.renderItemAndEffectIntoGUI(r.getRecipeOutput(), x + 2, y + 2);
				if (possibles(r) <= 0)
					LemopeUI.rect(ms, x + 1, y + 1, C - 2, C - 2, 0x88000000); // pas assez d'ingredients : grise
			}
		int max = Math.max(0, (plats.size() + COLS - 1) / COLS - LIGNES);
		if (max > 0) {
			int h = LIGNES * C, bh = Math.max(10, h * LIGNES / (LIGNES + max));
			LemopeUI.rect(ms, gx + COLS * C + 3, gy, 3, h, T.slotBg);
			LemopeUI.rect(ms, gx + COLS * C + 3, gy + (h - bh) * defile / max, 3, bh, T.accent);
		}
		LemopeUI.small(ms, font, "Inventaire + coffres et tiroirs à " + AtelierReseau.PORTEE + " blocs", x0 + 12, y0 + H - 16, T.muted);
		// le plat choisi
		int rx = x0 + 168, ry = y0 + 22;
		if (choisi != null) {
			ItemStack out = choisi.getRecipeOutput();
			LemopeUI.rect(ms, rx, ry, 22, 22, T.slotEdge);
			LemopeUI.rect(ms, rx + 1, ry + 1, 20, 20, T.slotBg);
			itemRenderer.renderItemAndEffectIntoGUI(out, rx + 3, ry + 3);
			itemRenderer.renderItemOverlayIntoGUI(font, out, rx + 3, ry + 3, null);
			LemopeUI.text(ms, font, couper(out.getDisplayName().getString(), W - 200), rx + 28, ry + 2, T.text);
			int n = possibles(choisi);
			LemopeUI.small(ms, font, n > 0 ? "Tu peux en faire " + n : "Il manque des ingrédients", rx + 28, ry + 13, n > 0 ? 0xFF7CE060 : 0xFFE07060);
			int y = ry + 30;
			for (Besoin b : besoins) {
				if (y > y0 + H - 50)
					break;
				ItemStack[] m = b.ing.getMatchingStacks();
				ItemStack ic = m.length == 0 ? ItemStack.EMPTY : m[(int) (minecraft.world.getGameTime() / 20 % m.length)];
				boolean ok = b.a >= b.faut;
				LemopeUI.rect(ms, rx, y, 18, 18, ok ? 0xFF2E5A2A : 0xFF5A2A2A);
				itemRenderer.renderItemAndEffectIntoGUI(ic, rx + 1, y + 1);
				LemopeUI.text(ms, font, couper(ic.getDisplayName().getString(), 100), rx + 22, y + 1, T.text);
				LemopeUI.small(ms, font, b.a + " / " + b.faut, rx + 22, y + 10, ok ? 0xFF7CE060 : 0xFFE07060);
				y += 20;
			}
		}
		super.render(ms, mx, my, pt);
		int i = platSous(mx, my);
		if (i >= 0)
			renderTooltip(ms, plats.get(i).getRecipeOutput(), mx, my);
	}

	private String couper(String t, int largeur) {
		if (font.getStringWidth(t) <= largeur)
			return t;
		while (t.length() > 1 && font.getStringWidth(t + "…") > largeur)
			t = t.substring(0, t.length() - 1);
		return t + "…";
	}

	@Override
	public void tick() {
		// les coffres autour peuvent changer : on redemande le stock de temps en temps
		if (minecraft.world != null && minecraft.world.getGameTime() % 40 == 0)
			AtelierReseau.demander(stock.pos, "", -1);
	}

}
