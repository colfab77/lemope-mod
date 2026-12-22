package net.mcreator.lemopemod.agriculture.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.agriculture.Recettes;
import net.mcreator.lemopemod.agriculture.InsecteItem;
import net.mcreator.lemopemod.agriculture.Insecte;
import net.mcreator.lemopemod.agriculture.Herbier;
import net.mcreator.lemopemod.agriculture.Apiculture;

import java.util.Set;
import java.util.List;
import java.util.HashSet;
import java.util.ArrayList;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/** L'herbier illustre : une grille de vignettes (plantes ou insectes), la fiche de la decouverte choisie a droite. */
@OnlyIn(Dist.CLIENT)
public class HerbierScreen extends Screen {
	private static final int W = 316, H = 214, COLS = 7, CASE = 18;
	private static final Theme T = Theme.HERBIER;
	private static boolean ongletInsectes = false;
	private static String choix = "";
	private final Set<String> plantes, insectes;
	private int x, y;

	public HerbierScreen(List<String> plantes, List<String> insectes) {
		super(new StringTextComponent("Herbier"));
		this.plantes = new HashSet<>(plantes);
		this.insectes = new HashSet<>(insectes);
	}

	public static void ouvrir(List<String> plantes, List<String> insectes) {
		Minecraft.getInstance().displayGuiScreen(new HerbierScreen(plantes, insectes));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	/** Les entrees de l'onglet : cle, decouverte ? */
	private List<String> entrees() {
		List<String> l = new ArrayList<>();
		if (ongletInsectes)
			for (Insecte e : Insecte.values())
				l.add(e.id);
		else
			l.addAll(Herbier.PLANTES);
		return l;
	}

	private boolean connu(String cle) {
		return ongletInsectes ? insectes.contains(cle) : plantes.contains(cle);
	}

	private ItemStack icone(String cle) {
		if (ongletInsectes) {
			Insecte e = Insecte.parId(cle);
			return e == null ? ItemStack.EMPTY : InsecteItem.creer(Apiculture.reine, e);
		}
		String id = Herbier.ICONES.get(cle);
		Item it = id == null ? null : Recettes.item(id);
		return it == null ? ItemStack.EMPTY : new ItemStack(it);
	}

	private String nom(String cle) {
		if (ongletInsectes) {
			Insecte e = Insecte.parId(cle);
			return e == null ? cle : e.nom;
		}
		return cle;
	}

	@Override
	protected void init() {
		x = (width - W) / 2;
		y = (height - H) / 2;
		addButton(new LemopeButton(x + 12, y + 14, 74, 14, "Plantes " + plantes.size() + "/" + Herbier.PLANTES.size(),
				ongletInsectes ? LemopeButton.Style.ONGLET : LemopeButton.Style.ONGLET_ACTIF, T, b -> onglet(false)));
		addButton(new LemopeButton(x + 88, y + 14, 74, 14, "Insectes " + insectes.size() + "/" + Insecte.values().length,
				ongletInsectes ? LemopeButton.Style.ONGLET_ACTIF : LemopeButton.Style.ONGLET, T, b -> onglet(true)));
		if (!entrees().contains(choix) || !connu(choix)) {
			choix = "";
			for (String c : entrees())
				if (connu(c)) {
					choix = c;
					break;
				}
		}
	}

	private void onglet(boolean insectes) {
		ongletInsectes = insectes;
		choix = "";
		init(minecraft, width, height);
	}

	@Override
	public boolean mouseClicked(double mx, double my, int b) {
		if (super.mouseClicked(mx, my, b))
			return true;
		List<String> l = entrees();
		for (int i = 0; i < l.size(); i++) {
			int cx = x + 12 + (i % COLS) * CASE, cy = y + 34 + (i / COLS) * CASE;
			if (mx >= cx && mx < cx + CASE && my >= cy && my < cy + CASE && connu(l.get(i))) {
				choix = l.get(i);
				Minecraft.getInstance().getSoundHandler().play(net.minecraft.client.audio.SimpleSound.master(net.minecraft.util.SoundEvents.ITEM_BOOK_PAGE_TURN, 1f));
				return true;
			}
		}
		return false;
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		LemopeUI.panel(ms, x, y, W, H, T);
		// page de droite
		int px = x + 146, py = y + 34, pw = W - 146 - 12, ph = H - 34 - 26;
		LemopeUI.rect(ms, px, py, pw, ph, 0x33000000);
		LemopeUI.outline(ms, px, py, pw, ph, T.slotEdge);
		List<String> l = entrees();
		int nConnus = 0;
		String survol = null;
		for (int i = 0; i < l.size(); i++) {
			String cle = l.get(i);
			int cx = x + 12 + (i % COLS) * CASE, cy = y + 34 + (i / COLS) * CASE;
			boolean c = connu(cle);
			if (c)
				nConnus++;
			LemopeUI.slot(ms, cx, cy, T, cle.equals(choix));
			if (!c)
				LemopeUI.textCentered(ms, font, "?", cx + 9, cy + 5, T.slotEdge);
			if (mx >= cx && mx < cx + CASE && my >= cy && my < cy + CASE)
				survol = c ? nom(cle) : "??? (pas encore découverte)";
		}
		super.render(ms, mx, my, pt);
		for (int i = 0; i < l.size(); i++) {
			String cle = l.get(i);
			if (connu(cle))
				itemRenderer.renderItemAndEffectIntoGUI(icone(cle), x + 13 + (i % COLS) * CASE, y + 35 + (i / COLS) * CASE);
		}
		// barre de progression
		LemopeUI.small(ms, font, "Découvertes " + nConnus + "/" + l.size(), x + 12, y + H - 20, T.muted);
		LemopeUI.bar(ms, x + 88, y + H - 20, W - 100, 5, nConnus / (double) Math.max(1, l.size()), 0xFFFFE08A, T.accent, 0xFF9A7420, 0xFF1A140A);
		// fiche
		if (choix.isEmpty()) {
			int lignes = 0;
			for (String s : LemopeUI.wrap(font, ongletInsectes ? "Attrape des insectes au filet (fleurs, feuilles, abeilles) pour les noter ici."
					: "Ramasse des graines et des récoltes pour remplir l'herbier.", pw - 12))
				LemopeUI.text(ms, font, s, px + 6, py + 6 + 10 * lignes++, T.muted);
		} else {
			RenderSystem.pushMatrix();
			RenderSystem.translatef(px + 6, py + 6, 0);
			RenderSystem.scalef(2f, 2f, 1f);
			itemRenderer.renderItemAndEffectIntoGUI(icone(choix), 0, 0);
			RenderSystem.popMatrix();
			int ty = py + 8;
			for (String s : LemopeUI.wrap(font, nom(choix), pw - 48)) {
				LemopeUI.text(ms, font, s, px + 42, ty, T.accent);
				ty += 10;
			}
			ty = Math.max(ty + 2, py + 42);
			List<String> fiche = ongletInsectes ? Herbier.fiche(Insecte.parId(choix)) : Herbier.fiche(choix);
			for (String ligne : fiche) {
				String couleur = ligne.startsWith("§") ? ligne.substring(0, 2) : "";
				for (String s : LemopeUI.wrap(font, ligne.substring(couleur.length()), (int) ((pw - 12) / 0.75f))) {
					if (ty > py + ph - 8)
						break;
					LemopeUI.small(ms, font, couleur + s, px + 6, ty, T.text);
					ty += 8;
				}
				ty += 2;
			}
		}
		LemopeUI.titlePlate(ms, font, x + W / 2, y - 7, "Herbier", T);
		if (survol != null)
			renderTooltip(ms, new StringTextComponent(survol), mx, my);
	}
}
