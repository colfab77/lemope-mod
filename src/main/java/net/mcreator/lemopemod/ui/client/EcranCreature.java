package net.mcreator.lemopemod.ui.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.gui.screen.Screen;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Le menu commun de toutes les creatures qui t'obeissent (dragons, betes, papillons, compagnons) :
 * a gauche le portrait en 3D et l'etat, a droite les ordres en cartes, en dessous l'explication de la carte survolee,
 * et en bas une vignette par creature pour passer de l'une a l'autre.
 */
@OnlyIn(Dist.CLIENT)
public abstract class EcranCreature extends Screen {
	protected static final int W = 392, H = 218;
	/** Colonne de gauche (portrait) et colonne de droite (ordres), par rapport au cadre. */
	protected static final int GX = 12, GW = 118, DX = 140, DW = 240;
	private static final int VIGNETTE = 22, VIGNETTES_Y = 189, VISIBLES = 13;
	protected final Theme t;
	protected int x, y;
	protected final List<BoutonDecor> cartes = new ArrayList<>();
	private int premier = -1;

	protected EcranCreature(String titre, Theme t) {
		super(new StringTextComponent(titre));
		this.t = t;
	}

	// ------------------------------------------------------------ a definir

	/** La creature montree (null si elle est trop loin). */
	protected abstract LivingEntity cible();

	/** Toutes les creatures du meme menu, dans un ordre stable. */
	protected abstract List<LivingEntity> toutes();

	protected abstract void ouvrirAutre(LivingEntity e);

	/** Ajouter les boutons (x et y sont prets). */
	protected abstract void boutons();

	/** Jauges et etat sous le portrait. */
	protected abstract void etat(MatrixStack ms, int gx, int gy, int gw);

	/** Rubriques et encarts de la colonne de droite. */
	protected abstract void ordres(MatrixStack ms, int mx, int my);

	/** Phrase montree en bas quand il n'y a qu'une creature. */
	protected abstract String conseil();

	/** Pour les modeles bien plus grands que leur boite de collision. */
	protected float zoom(LivingEntity e) {
		return 1f;
	}

	protected String nom() {
		LivingEntity e = cible();
		return e != null && e.hasCustomName() ? e.getCustomName().getString() : this.title.getString();
	}

	// ------------------------------------------------------------ outils

	protected BoutonDecor carte(int bx, int by, int bw, Decor.Icone ic, String mot, String aide, int couleur, Runnable action) {
		BoutonDecor b = new BoutonDecor(BoutonDecor.Genre.CARTE, x + bx, y + by, bw, 38, ic, mot, aide, couleur, t, k -> action.run());
		this.cartes.add(b);
		this.addButton(b);
		return b;
	}

	protected BoutonDecor action(int bx, int by, int bw, Decor.Icone ic, String mot, String aide, boolean principal, Runnable action) {
		BoutonDecor b = new BoutonDecor(principal ? BoutonDecor.Genre.PRINCIPAL : BoutonDecor.Genre.ACTION, x + bx, y + by, bw, 18, ic, mot, aide,
				t.buttonBg, t, k -> action.run());
		this.addButton(b);
		return b;
	}

	/** L'explication du bouton survole, sinon « repos » (une ou deux lignes). */
	protected void explication(MatrixStack ms, int by, String... repos) {
		String aide = null;
		for (Widget w : this.buttons)
			if (w instanceof BoutonDecor && w.isHovered() && !((BoutonDecor) w).aide.isEmpty())
				aide = ((BoutonDecor) w).aide;
		Decor.encart(ms, x + DX, y + by, DW, 26, t);
		List<String> lignes = new ArrayList<>();
		if (aide != null)
			lignes.addAll(LemopeUI.wrap(font, aide, DW - 14));
		else
			for (String s : repos)
				lignes.add(s);
		int ly = y + by + (lignes.size() > 1 ? 4 : 9);
		for (int i = 0; i < lignes.size() && i < 2; i++)
			font.drawStringWithShadow(ms, lignes.get(i), x + DX + 7, ly + i * 10, aide != null ? 0xFFFFFFFF : t.muted);
	}

	// ------------------------------------------------------------ commun

	@Override
	protected void init() {
		this.x = (this.width - W) / 2;
		this.y = (this.height - H) / 2 + 3;
		this.cartes.clear();
		this.addButton(new BoutonDecor(BoutonDecor.Genre.ACTION, x + W - 25, y + 9, 15, 15, Decor.Icone.CROIX, "", "Fermer (Échap)", t.accent, t,
				b -> this.closeScreen()));
		boutons();
	}

	private int vignetteX(int i) {
		return x + 14 + 16 + i * (VIGNETTE + 4);
	}

	private void cadrer(List<LivingEntity> l) {
		int max = Math.max(0, l.size() - VISIBLES);
		if (premier < 0)
			premier = Math.max(0, l.indexOf(cible()) - VISIBLES / 2);
		premier = Math.max(0, Math.min(max, premier));
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		this.renderBackground(ms);
		Decor.cadre(ms, x, y, W, H, t);
		LivingEntity e = cible();
		Decor.portrait(ms, e, x + GX, y + 18, GW, 104, e == null ? 1f : zoom(e), t, mx, my);
		if (e == null)
			LemopeUI.textCentered(ms, font, "Trop loin", x + GX + GW / 2, y + 66, t.muted);
		etat(ms, x + GX, y + 126, GW);
		ordres(ms, mx, my);
		String survol = vignettes(ms, mx, my);
		super.render(ms, mx, my, pt);
		Decor.titre(ms, font, x + W / 2, y, nom(), t);
		if (survol != null)
			this.renderTooltip(ms, new StringTextComponent(survol), mx, my);
	}

	/** La rangee du bas ; renvoie le nom de la vignette survolee. */
	private String vignettes(MatrixStack ms, int mx, int my) {
		List<LivingEntity> l = toutes();
		int vy = y + VIGNETTES_Y;
		LemopeUI.rect(ms, x + 14, vy - 5, W - 28, 1, (t.frame & 0x00FFFFFF) | 0x70000000);
		if (l.size() < 2) {
			LemopeUI.textCentered(ms, font, conseil(), x + W / 2, vy + 6, t.muted);
			return null;
		}
		cadrer(l);
		String survol = null;
		if (premier > 0)
			Decor.iconeOmbre(ms, Decor.Icone.GAUCHE, x + 14, vy + 5, 12, t.accent);
		if (premier + VISIBLES < l.size())
			Decor.iconeOmbre(ms, Decor.Icone.DROITE, vignetteX(VISIBLES), vy + 5, 12, t.accent);
		for (int i = 0; i < VISIBLES && premier + i < l.size(); i++) {
			LivingEntity e = l.get(premier + i);
			int vx = vignetteX(i);
			boolean ici = e == cible(), dessus = mx >= vx && mx < vx + VIGNETTE && my >= vy && my < vy + VIGNETTE;
			if (ici)
				LemopeUI.outline(ms, vx - 1, vy - 1, VIGNETTE + 2, VIGNETTE + 2, (t.accent & 0x00FFFFFF) | 0x80000000);
			Decor.plaque(ms, vx, vy, VIGNETTE, VIGNETTE, ici ? t.accent : dessus ? t.frame : t.slotEdge, t.slotBg,
					LemopeUI.mix(t.slotBg, t.accent, ici ? 0.6f : dessus ? 0.5f : 0.35f));
			Decor.creature(e, vx + 2, vy + 2, VIGNETTE - 4, VIGNETTE - 4, zoom(e) * 1.35f, vx + 40, vy + 8);
			if (dessus)
				survol = e.getDisplayName().getString() + "  " + (int) e.getHealth() + " / " + (int) e.getMaxHealth() + " PV";
		}
		return survol;
	}

	@Override
	public boolean mouseClicked(double mx, double my, int button) {
		if (super.mouseClicked(mx, my, button))
			return true;
		List<LivingEntity> l = toutes();
		int vy = y + VIGNETTES_Y;
		if (l.size() < 2 || my < vy || my >= vy + VIGNETTE)
			return false;
		cadrer(l);
		if (mx >= x + 12 && mx < x + 28)
			premier = Math.max(0, premier - VISIBLES);
		else if (mx >= vignetteX(VISIBLES) - 2 && mx < vignetteX(VISIBLES) + 14)
			premier += VISIBLES;
		for (int i = 0; i < VISIBLES && premier + i < l.size(); i++)
			if (mx >= vignetteX(i) && mx < vignetteX(i) + VIGNETTE && l.get(premier + i) != cible()) {
				ouvrirAutre(l.get(premier + i));
				return true;
			}
		return true;
	}

	/** Molette ou fleches gauche / droite : creature precedente / suivante. */
	private boolean voisine(int sens) {
		List<LivingEntity> l = toutes();
		if (l.size() < 2)
			return false;
		ouvrirAutre(l.get(Math.floorMod(l.indexOf(cible()) + sens, l.size())));
		return true;
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double delta) {
		return voisine(delta > 0 ? -1 : 1);
	}

	@Override
	public boolean keyPressed(int touche, int scan, int mod) {
		if (touche == 263 || touche == 262)
			return voisine(touche == 263 ? -1 : 1);
		return super.keyPressed(touche, scan, mod);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
