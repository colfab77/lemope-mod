package net.mcreator.lemopemod.ui.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.client.gui.screen.Screen;

import net.mcreator.lemopemod.confort.client.EcranBoutons;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * « Disposition du HUD » : chaque HUD du mod apparaît en cadre qu'on attrape à la souris.
 * Glisser = déplacer (il s'aimante aux bords et au milieu, Maj pour l'en empêcher), molette = taille,
 * clic droit = cacher / montrer, Suppr = remettre à sa place d'origine. Un cadre rouge en chevauche un autre.
 */
@OnlyIn(Dist.CLIENT)
public class EcranHud extends Screen {
	private static final int AIMANT = 4;
	private final Screen parent;
	private HudPlace.Element tenu;
	private int prisX, prisY;

	public EcranHud(Screen parent) {
		super(new StringTextComponent("Disposition du HUD"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		HudPlace.charger();
		int cx = width / 2;
		addButton(new LemopeButton(cx - 50, 34, 100, 16, "Tout remettre", LemopeButton.Style.DANGER, Theme.ALCHIMIE, b -> {
			for (HudPlace.Element e : HudPlace.TOUS)
				e.reinitialiser();
			HudPlace.sauver();
		}));
		addButton(new LemopeButton(cx - 153, 34, 100, 16, "Boutons des coffres", LemopeButton.Style.SECONDAIRE, Theme.ALCHIMIE, b -> {
			HudPlace.sauver();
			minecraft.displayGuiScreen(new EcranBoutons(this));
		}));
		addButton(new LemopeButton(cx + 53, 34, 100, 16, "Terminé", LemopeButton.Style.PRINCIPAL, Theme.ALCHIMIE, b -> closeScreen()));
	}

	@Override
	public void closeScreen() {
		HudPlace.sauver();
		minecraft.displayGuiScreen(parent);
	}

	private HudPlace.Element sous(double mx, double my) {
		for (int i = HudPlace.TOUS.size() - 1; i >= 0; i--) {
			HudPlace.Element e = HudPlace.TOUS.get(i);
			int[] p = e.place(width, height);
			if (mx >= p[0] - 1 && mx < p[0] + e.largeur() + 1 && my >= p[1] - 1 && my < p[1] + e.hauteur() + 1)
				return e;
		}
		return null;
	}

	private boolean chevauche(HudPlace.Element e) {
		if (e.cache)
			return false;
		int[] a = e.place(width, height);
		for (HudPlace.Element o : HudPlace.TOUS) {
			if (o == e || o.cache)
				continue;
			int[] b = o.place(width, height);
			if (a[0] < b[0] + o.largeur() && b[0] < a[0] + e.largeur() && a[1] < b[1] + o.hauteur() && b[1] < a[1] + e.hauteur())
				return true;
		}
		return false;
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		fill(ms, 0, 0, width, height, 0x50000000);
		// repères : la barre d'objets et le viseur, en pointillé
		pointilles(ms, width / 2 - 91, height - 22, 182, 22, 0x90FFFFFF);
		fill(ms, width / 2 - 4, height / 2, width / 2 + 5, height / 2 + 1, 0x90FFFFFF);
		fill(ms, width / 2, height / 2 - 4, width / 2 + 1, height / 2 + 5, 0x90FFFFFF);
		drawCenteredString(ms, font, "§6§lDisposition du HUD", width / 2, 6, 0xFFFFFF);
		drawCenteredString(ms, font, "§7Glisser : déplacer · Molette : taille · Clic droit : cacher · Suppr : remettre", width / 2, 18, 0xFFFFFF);
		HudPlace.Element survol = tenu != null ? tenu : sous(mx, my);
		for (HudPlace.Element e : HudPlace.TOUS) {
			int[] p = e.place(width, height);
			int w = e.largeur(), h = e.hauteur();
			boolean rouge = chevauche(e);
			int bord = e == survol ? Theme.OR_CLAIR : rouge ? Theme.DANGER : e.cache ? 0xFF606060 : 0xFF6FC0FF;
			int fond = e.cache ? 0x60202020 : rouge ? 0x803A0F18 : 0x80102030;
			fill(ms, p[0], p[1], p[0] + w, p[1] + h, fond);
			LemopeUI.outline(ms, p[0] - 1, p[1] - 1, w + 2, h + 2, bord);
			String nom = e.cache ? e.nom + " (caché)" : e.nom;
			int tw = font.getStringWidth(nom);
			int couleur = e.cache ? 0xFF909090 : 0xFFFFFFFF;
			if (tw + 4 <= w && h >= 10)
				font.drawStringWithShadow(ms, nom, p[0] + (w - tw) / 2f, p[1] + (h - 8) / 2f, couleur);
			else if (e == survol) {
				// petit cadre : le nom s'affiche à côté, du côté où il y a de la place
				int lx = p[0] + w + 4 + tw > width ? p[0] - tw - 4 : p[0] + w + 4;
				int ly = Math.max(0, Math.min(height - 9, p[1] + (h - 8) / 2));
				fill(ms, lx - 2, ly - 2, lx + tw + 2, ly + 10, 0xC0000000);
				font.drawStringWithShadow(ms, nom, lx, ly, couleur);
			}
		}
		if (survol != null && tenu == null) {
			String info = survol.nom + " · taille " + Math.round(survol.taille * 100) + " %" + (survol.deplace() ? "" : " · place d'origine");
			drawCenteredString(ms, font, "§e" + info, width / 2, 54, 0xFFFFFF);
		}
		super.render(ms, mx, my, pt);
	}

	private static void pointilles(MatrixStack ms, int x, int y, int w, int h, int c) {
		for (int i = 0; i < w; i += 4) {
			fill(ms, x + i, y, x + Math.min(w, i + 2), y + 1, c);
			fill(ms, x + i, y + h - 1, x + Math.min(w, i + 2), y + h, c);
		}
		for (int j = 0; j < h; j += 4) {
			fill(ms, x, y + j, x + 1, y + Math.min(h, j + 2), c);
			fill(ms, x + w - 1, y + j, x + w, y + Math.min(h, j + 2), c);
		}
	}

	@Override
	public boolean mouseClicked(double mx, double my, int bouton) {
		if (super.mouseClicked(mx, my, bouton))
			return true;
		HudPlace.Element e = sous(mx, my);
		if (e == null)
			return false;
		if (bouton == 0) {
			int[] p = e.place(width, height);
			tenu = e;
			prisX = (int) mx - p[0];
			prisY = (int) my - p[1];
			return true;
		}
		if (bouton == 1) {
			e.cache = !e.cache;
			HudPlace.sauver();
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseDragged(double mx, double my, int bouton, double dx, double dy) {
		if (tenu == null || bouton != 0)
			return super.mouseDragged(mx, my, bouton, dx, dy);
		int w = tenu.largeur(), h = tenu.hauteur();
		int x = (int) mx - prisX, y = (int) my - prisY;
		if (!hasShiftDown()) {
			x = aimanter(x, w, width);
			y = aimanter(y, h, height);
		}
		x = Math.max(0, Math.min(width - w, x));
		y = Math.max(0, Math.min(height - h, y));
		tenu.placer(x, y, width, height);
		return true;
	}

	/** Colle aux bords (avec 2 pixels de marge) et au milieu de l'écran quand on en est tout près. */
	private static int aimanter(int v, int taille, int ecran) {
		int[] cibles = {2, ecran - taille - 2, (ecran - taille) / 2};
		for (int c : cibles)
			if (Math.abs(v - c) <= AIMANT)
				return c;
		return v;
	}

	@Override
	public boolean mouseReleased(double mx, double my, int bouton) {
		if (tenu != null && bouton == 0) {
			tenu = null;
			HudPlace.sauver();
			return true;
		}
		return super.mouseReleased(mx, my, bouton);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double delta) {
		HudPlace.Element e = sous(mx, my);
		if (e == null)
			return false;
		int[] p = e.place(width, height);
		float t = Math.round((e.taille + (delta > 0 ? 0.1F : -0.1F)) * 10) / 10F;
		e.taille = Math.max(0.5F, Math.min(2F, t));
		// garder le coin haut-gauche où il était (en restant dans l'écran)
		e.placer(Math.min(p[0], width - e.largeur()), Math.min(p[1], height - e.hauteur()), width, height);
		HudPlace.sauver();
		return true;
	}

	@Override
	public boolean keyPressed(int key, int scan, int mods) {
		if (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) {
			double mx = minecraft.mouseHelper.getMouseX() * width / minecraft.getMainWindow().getWidth();
			double my = minecraft.mouseHelper.getMouseY() * height / minecraft.getMainWindow().getHeight();
			HudPlace.Element e = sous(mx, my);
			if (e != null) {
				e.reinitialiser();
				HudPlace.sauver();
				return true;
			}
		}
		if (HudPlace.touche != null && HudPlace.touche.matchesKey(key, scan)) {
			closeScreen();
			return true;
		}
		return super.keyPressed(key, scan, mods);
	}
}
