package net.mcreator.lemopemod.confort.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.gui.screen.Screen;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * « Boutons des coffres » : un coffre ou un inventaire d'exemple, dont on deplace les petits boutons a la souris.
 * Glisser = deplacer, clic droit = cacher ou montrer, Suppr = remettre a sa place. Un cadre rouge gene une case ou un autre bouton.
 */
@OnlyIn(Dist.CLIENT)
public class EcranBoutons extends Screen {
	private static final ResourceLocation IMAGE_COFFRE = new ResourceLocation("textures/gui/container/generic_54.png");
	private static final ResourceLocation IMAGE_INVENTAIRE = new ResourceLocation("textures/gui/container/inventory.png");
	private static final int L = 176;
	private final Screen parent;
	private boolean coffre = true;
	private PlaceBoutons tenu;
	private int prisX, prisY;

	public EcranBoutons(Screen parent) {
		super(new StringTextComponent("Boutons des coffres"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int cx = width / 2;
		addButton(new LemopeButton(cx - 153, 30, 100, 16, coffre ? "Voir l'inventaire" : "Voir le coffre", LemopeButton.Style.SECONDAIRE, Theme.ALCHIMIE, b -> {
			coffre = !coffre;
			tenu = null;
			init(minecraft, width, height);
		}));
		addButton(new LemopeButton(cx - 50, 30, 100, 16, "Tout remettre", LemopeButton.Style.DANGER, Theme.ALCHIMIE, b -> {
			for (PlaceBoutons p : PlaceBoutons.values())
				p.remettre();
			PlaceBoutons.sauver();
		}));
		addButton(new LemopeButton(cx + 53, 30, 100, 16, "Terminé", LemopeButton.Style.PRINCIPAL, Theme.ALCHIMIE, b -> closeScreen()));
	}

	@Override
	public void closeScreen() {
		PlaceBoutons.sauver();
		minecraft.displayGuiScreen(parent);
	}

	private int gauche() {
		return (width - L) / 2;
	}

	private int haut() {
		return Math.max(50, (height + 50 - hauteur()) / 2);
	}

	private int hauteur() {
		return coffre ? 167 : 166;
	}

	private int[] origine(PlaceBoutons b) {
		return b.origine(169, 18, 169, coffre ? 85 : 84);
	}

	private int[] place(PlaceBoutons b) {
		return b.place(origine(b), L, hauteur());
	}

	/** Les cases et les boutons deja presents dans la fenetre d'exemple : x, y, largeur, hauteur. */
	private List<int[]> occupes() {
		List<int[]> l = new ArrayList<>();
		int y = coffre ? 85 : 84;
		l.add(new int[]{7, y - 1, 162, 54});
		l.add(new int[]{7, y + 57, 162, 18});
		if (coffre)
			l.add(new int[]{7, 17, 162, 54});
		else {
			l.add(new int[]{7, 7, 69, 72}); // armure et personnage
			l.add(new int[]{76, 61, 18, 18}); // main gauche
			l.add(new int[]{97, 17, 36, 36}); // petite grille
			l.add(new int[]{153, 27, 18, 18}); // resultat
			l.add(new int[]{104, 61, 20, 18}); // livre de recettes
			l.add(new int[]{126, 61, 20, 18}); // guide des crafts
		}
		return l;
	}

	private static boolean touche(int[] p, PlaceBoutons b, int x, int y, int w, int h) {
		return p[0] < x + w && x < p[0] + b.w && p[1] < y + h && y < p[1] + b.h;
	}

	private boolean gene(PlaceBoutons b) {
		int[] p = place(b);
		for (int[] o : occupes())
			if (touche(p, b, o[0], o[1], o[2], o[3]))
				return true;
		for (PlaceBoutons a : PlaceBoutons.values())
			if (a != b && a.dansCoffre == coffre && a.visible()) {
				int[] q = place(a);
				if (touche(p, b, q[0], q[1], a.w, a.h))
					return true;
			}
		return false;
	}

	private PlaceBoutons sous(double mx, double my) {
		for (PlaceBoutons b : PlaceBoutons.values()) {
			int[] p = place(b);
			double x = mx - gauche() - p[0], y = my - haut() - p[1];
			if (b.dansCoffre == coffre && x >= -1 && x < b.w + 1 && y >= -1 && y < b.h + 1)
				return b;
		}
		return null;
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		drawCenteredString(ms, font, "§6§lBoutons des coffres et de l'inventaire", width / 2, 5, 0xFFFFFF);
		drawCenteredString(ms, font, "§7Glisser : déplacer · Clic droit : cacher · Suppr : remettre", width / 2, 17, 0xFFFFFF);
		int gx = gauche(), gy = haut();
		RenderSystem.color4f(1, 1, 1, 1);
		minecraft.getTextureManager().bindTexture(coffre ? IMAGE_COFFRE : IMAGE_INVENTAIRE);
		if (coffre) {
			blit(ms, gx, gy, 0, 0, L, 71);
			blit(ms, gx, gy + 71, 0, 126, L, 96);
			font.drawString(ms, "Coffre", gx + 8, gy + 6, 0xFF404040);
			font.drawString(ms, "Inventaire", gx + 8, gy + 74, 0xFF404040);
		} else {
			blit(ms, gx, gy, 0, 0, L, 166);
			fill(ms, gx + 104, gy + 61, gx + 124, gy + 79, 0xFF9A9A9A); // la place des deux boutons de recettes
			fill(ms, gx + 126, gy + 61, gx + 146, gy + 79, 0xFF9A9A9A);
		}
		PlaceBoutons survol = tenu != null ? tenu : sous(mx, my);
		for (PlaceBoutons b : PlaceBoutons.values()) {
			if (b.dansCoffre != coffre)
				continue;
			int[] p = place(b);
			int x = gx + p[0], y = gy + p[1];
			if (b == PlaceBoutons.CHERCHER) {
				fill(ms, x, y, x + b.w, y + b.h, 0xFF000000);
				font.drawString(ms, "Chercher", x + 4, y + 2, 0xFF8A8A8A);
			} else
				ConfortClient.icone(ms, x, y, false, false);
			if (!b.visible())
				fill(ms, x, y, x + b.w, y + b.h, 0xB0C6C6C6);
			int bord = b == survol ? Theme.OR_CLAIR : !b.visible() ? 0xFF606060 : gene(b) ? Theme.DANGER : 0xFF3A8FD0;
			LemopeUI.outline(ms, x - 1, y - 1, b.w + 2, b.h + 2, bord);
		}
		super.render(ms, mx, my, pt);
		if (survol != null && tenu == null)
			renderTooltip(ms, new StringTextComponent(survol.nom + (survol.visible() ? "" : " (caché)")), mx, my);
	}

	@Override
	public boolean mouseClicked(double mx, double my, int bouton) {
		if (super.mouseClicked(mx, my, bouton))
			return true;
		PlaceBoutons b = sous(mx, my);
		if (b == null || bouton > 1)
			return false;
		if (bouton == 1) {
			b.cache = !b.cache;
			PlaceBoutons.sauver();
		} else {
			int[] p = place(b);
			tenu = b;
			prisX = (int) mx - p[0];
			prisY = (int) my - p[1];
		}
		return true;
	}

	@Override
	public boolean mouseDragged(double mx, double my, int bouton, double dx, double dy) {
		if (tenu == null || bouton != 0)
			return super.mouseDragged(mx, my, bouton, dx, dy);
		int[] o = origine(tenu);
		tenu.dx = Math.max(0, Math.min(L - tenu.w, (int) mx - prisX)) - o[0];
		tenu.dy = Math.max(0, Math.min(hauteur() - tenu.h, (int) my - prisY)) - o[1];
		return true;
	}

	@Override
	public boolean mouseReleased(double mx, double my, int bouton) {
		if (tenu != null && bouton == 0) {
			tenu = null;
			PlaceBoutons.sauver();
			return true;
		}
		return super.mouseReleased(mx, my, bouton);
	}

	@Override
	public boolean keyPressed(int key, int scan, int mods) {
		if (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) {
			PlaceBoutons b = sous(minecraft.mouseHelper.getMouseX() * width / minecraft.getMainWindow().getWidth(),
					minecraft.mouseHelper.getMouseY() * height / minecraft.getMainWindow().getHeight());
			if (b != null) {
				b.remettre();
				PlaceBoutons.sauver();
				return true;
			}
		}
		return super.keyPressed(key, scan, mods);
	}
}
