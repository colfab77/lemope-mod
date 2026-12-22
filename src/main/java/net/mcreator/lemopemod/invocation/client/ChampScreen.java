package net.mcreator.lemopemod.invocation.client;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.invocation.TotemEntity;
import net.mcreator.lemopemod.agriculture.GraineItem;
import net.mcreator.lemopemod.invocation.GoalFermier;
import net.mcreator.lemopemod.invocation.ChampReseau;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.Comparator;
import java.util.ArrayList;

/**
 * Le plan du champ du squelette fermier : une grille de 9 × 9 cases vue du dessus.
 * Chaque case montre ce qui y pousse (et si c'est mûr), et le plan choisi (graine voulue, ne pas toucher, laisser vide, croisement).
 * On sélectionne des cases (clic, glisser pour un rectangle, Ctrl ou clic droit pour ajouter/retirer, Maj pour étendre),
 * puis on clique sur une graine ou un ordre à droite : le fermier plante, arrache ou laisse selon ce plan.
 */
@OnlyIn(Dist.CLIENT)
public class ChampScreen extends Screen {
	private static final Theme T = Theme.NECROMANCIE;
	private static final int W = 372, H = 224, C = 18, N = TotemEntity.COTE, COLS = 8, LIGNES = 4;
	private static final int FOND_RIEN = 0xFF26221E, FOND_TERRE = 0xFF5A3A1E, FOND_HERBE = 0xFF3E6E2C, FOND_BLOQUE = 0xFF4A4A52;

	private ChampReseau.Champ champ;
	private final boolean[] choisies = new boolean[TotemEntity.CASES];
	private boolean[] base = new boolean[TotemEntity.CASES];
	private int ancre = -1, debutGlisse = -1, defile, tickRafraichir;
	private boolean glisse;
	private final List<Item> graines = new ArrayList<>();
	private int x0, y0;
	private LemopeButton invoquer, renvoyer;
	private int confirmerRenvoi;
	private String message = "";
	private int messageTemps;

	private ChampScreen(ChampReseau.Champ c) {
		super(new StringTextComponent("Plan du champ"));
		this.champ = c;
	}

	/** Les données du champ arrivent du serveur : on met à jour la fenêtre ouverte, ou on l'ouvre. */
	public static void recevoir(ChampReseau.Champ c) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.currentScreen instanceof ChampScreen && ((ChampScreen) mc.currentScreen).champ.totem == c.totem) {
			((ChampScreen) mc.currentScreen).champ = c;
			((ChampScreen) mc.currentScreen).textes();
		} else if (c.ouvrir)
			mc.displayGuiScreen(new ChampScreen(c));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		x0 = (width - W) / 2;
		y0 = Math.max((height - H) / 2, Math.min(11, height - H - 3));
		// les graines connues : d'abord celles qu'on a en réserve, puis les autres par nom
		if (graines.isEmpty()) {
			for (Item it : ForgeRegistries.ITEMS.getValues())
				if (GoalFermier.estGraine(it))
					graines.add(it);
			graines.sort(Comparator.<Item>comparingInt(it -> -stock(it)).thenComparing(it -> new ItemStack(it).getDisplayName().getString()));
		}
		int gy = y0 + 28 + N * C + 4;
		addButton(new LemopeButton(x0 + 12, gy, 40, 14, "Tout", LemopeButton.Style.SECONDAIRE, T, b -> {
			java.util.Arrays.fill(choisies, true);
		}));
		addButton(new LemopeButton(x0 + 54, gy, 46, 14, "Aucune", LemopeButton.Style.SECONDAIRE, T, b -> java.util.Arrays.fill(choisies, false)));
		addButton(new LemopeButton(x0 + 102, gy, 90, 14, "Figer l'existant", LemopeButton.Style.SECONDAIRE, T, b -> figer()));
		int rx = x0 + 200;
		addButton(new LemopeButton(rx, y0 + 36, 78, 14, "Libre", LemopeButton.Style.SECONDAIRE, T, b -> appliquer(TotemEntity.LIBRE)));
		addButton(new LemopeButton(rx + 82, y0 + 36, 78, 14, "Ne pas toucher", LemopeButton.Style.SECONDAIRE, T,
				b -> appliquer(TotemEntity.NE_PAS_TOUCHER)));
		addButton(new LemopeButton(rx, y0 + 52, 78, 14, "Laisser vide", LemopeButton.Style.SECONDAIRE, T, b -> appliquer(TotemEntity.LAISSER_VIDE)));
		addButton(new LemopeButton(rx + 82, y0 + 52, 78, 14, "Croisement", LemopeButton.Style.SECONDAIRE, T, b -> appliquer(TotemEntity.CROISEMENT)));
		addButton(new LemopeButton(rx, y0 + 68, 78, 14, "Croisement auto", LemopeButton.Style.SECONDAIRE, T,
				b -> damier()));
		addButton(new LemopeButton(rx + 82, y0 + 68, 78, 14, "Sur tuteur", LemopeButton.Style.SECONDAIRE, T, b -> surTuteur()));
		invoquer = addButton(new LemopeButton(rx, y0 + 176, 78, 16, "Invoquer", LemopeButton.Style.PRINCIPAL, T,
				b -> ChampReseau.envoyerAction(champ.totem, ChampReseau.INVOQUER)));
		addButton(new LemopeButton(rx + 82, y0 + 176, 78, 16, "Réserve", LemopeButton.Style.OR, T,
				b -> ChampReseau.envoyerAction(champ.totem, ChampReseau.RESERVE)));
		renvoyer = addButton(new LemopeButton(rx, y0 + 194, 78, 16, "Renvoyer", LemopeButton.Style.DANGER, T, b -> {
			if (confirmerRenvoi > 0) {
				ChampReseau.envoyerAction(champ.totem, ChampReseau.RENVOYER);
				closeScreen();
			} else {
				confirmerRenvoi = 80;
				textes();
			}
		}));
		addButton(new LemopeButton(rx + 82, y0 + 194, 78, 16, "Fermer", LemopeButton.Style.SECONDAIRE, T, b -> closeScreen()));
		textes();
	}

	private void textes() {
		if (invoquer == null)
			return;
		invoquer.setMessage(new StringTextComponent(champ.statut == 0 ? "Rappeler" : "Invoquer"));
		renvoyer.setMessage(new StringTextComponent(confirmerRenvoi > 0 ? "Sûr ?" : "Renvoyer"));
	}

	@Override
	public void tick() {
		if (confirmerRenvoi > 0 && --confirmerRenvoi == 0)
			textes();
		if (messageTemps > 0)
			messageTemps--;
		// la grille se met à jour toute seule pendant qu'on la regarde
		if (++tickRafraichir >= 30) {
			tickRafraichir = 0;
			ChampReseau.envoyerAction(champ.totem, ChampReseau.RAFRAICHIR);
		}
	}

	private int stock(Item it) {
		ResourceLocation id = it.getRegistryName();
		Integer n = id == null || champ == null ? null : champ.stock.get(id.toString());
		return n == null ? 0 : n;
	}

	private int[] selection() {
		List<Integer> l = new ArrayList<>();
		for (int i = 0; i < choisies.length; i++)
			if (choisies[i])
				l.add(i);
		int[] t = new int[l.size()];
		for (int i = 0; i < t.length; i++)
			t[i] = l.get(i);
		return t;
	}

	private void dire(String s) {
		message = s;
		messageTemps = 80;
	}

	/** Le plan choisi va sur toutes les cases sélectionnées. */
	private void appliquer(String plan) {
		int[] s = selection();
		if (s.length == 0) {
			dire("§cSélectionne d'abord des cases dans la grille.");
			return;
		}
		for (int i : s)
			champ.plans[i] = plan;
		ChampReseau.envoyerPlan(champ.totem, s, plan);
		dire("§a" + s.length + (s.length > 1 ? " cases : " : " case : ") + nomPlan(plan));
	}

	/**
	 * Met (ou enlève) le tuteur simple sur les cases choisies qui ont une graine de plante nouvelle :
	 * le fermier pose un tuteur puis sème dessus.
	 */
	private void surTuteur() {
		int[] s = selection();
		List<Integer> ok = new ArrayList<>();
		boolean mettre = false;
		for (int i : s) {
			String p = champ.plans[i] == null ? "" : champ.plans[i];
			Item it = item(p);
			if (it instanceof GraineItem) {
				ok.add(i);
				if (!p.startsWith(TotemEntity.SUR_TUTEUR))
					mettre = true;
			}
		}
		if (ok.isEmpty()) {
			dire("§cChoisis d'abord une graine de plante nouvelle (tomate, lavande...) sur ces cases.");
			return;
		}
		Map<String, List<Integer>> parPlan = new HashMap<>();
		for (int i : ok) {
			String g = sansPrefixe(champ.plans[i]);
			String p = mettre ? TotemEntity.SUR_TUTEUR + g : g;
			champ.plans[i] = p;
			parPlan.computeIfAbsent(p, k -> new ArrayList<>()).add(i);
		}
		for (Map.Entry<String, List<Integer>> e : parPlan.entrySet())
			ChampReseau.envoyerPlan(champ.totem, e.getValue().stream().mapToInt(Integer::intValue).toArray(), e.getKey());
		dire(mettre ? "§a" + ok.size() + " case(s) : la plante poussera sur un tuteur." : "§a" + ok.size() + " case(s) : sans tuteur.");
	}

	/**
	 * Croisement auto en damier (retour du 13 decembre au soir) : sur les cases choisies qui ont une graine,
	 * une case sur deux devient un tuteur croise (O) et les autres des parents (X) :
	 * |O|X|O| / |X|O|X| / |O|X|O|. Les O donnent des pousses, les X sont remplaces par la meilleure graine obtenue.
	 * Un second clic remet la graine simple.
	 */
	private void damier() {
		int[] s = selection();
		if (s.length == 0) {
			dire("§cSélectionne d'abord des cases dans la grille.");
			return;
		}
		String graine = null;
		boolean deja = true;
		int minC = N, minL = N;
		for (int i : s) {
			String p = champ.plans[i] == null ? "" : champ.plans[i];
			if (graine == null && item(p) != null)
				graine = sansPrefixe(p);
			if (!p.startsWith(TotemEntity.DAMIER_O) && !p.startsWith(TotemEntity.DAMIER_X))
				deja = false;
			minC = Math.min(minC, i % N);
			minL = Math.min(minL, i / N);
		}
		if (graine == null) {
			dire("§cChoisis d'abord sur ces cases la graine à améliorer, puis clique sur Croisement auto.");
			return;
		}
		Map<String, List<Integer>> parPlan = new HashMap<>();
		for (int i : s) {
			String p = deja ? graine : ((i % N - minC) + (i / N - minL)) % 2 == 0 ? TotemEntity.DAMIER_O + graine : TotemEntity.DAMIER_X + graine;
			champ.plans[i] = p;
			parPlan.computeIfAbsent(p, k -> new ArrayList<>()).add(i);
		}
		for (Map.Entry<String, List<Integer>> e : parPlan.entrySet())
			ChampReseau.envoyerPlan(champ.totem, e.getValue().stream().mapToInt(Integer::intValue).toArray(), e.getKey());
		dire(deja ? "§aDamier retiré : les cases gardent la graine." : "§aDamier : tuteurs croisés (O) et parents (X) en alternance.");
	}

	/** La graine d'un plan, sans « t: », « xo: » ni « xp: ». */
	private static String sansPrefixe(String id) {
		if (id == null)
			return null;
		for (String pre : new String[]{TotemEntity.SUR_TUTEUR, TotemEntity.DAMIER_O, TotemEntity.DAMIER_X})
			if (id.startsWith(pre))
				return id.substring(pre.length());
		return id;
	}

	/** Le plan des cases sélectionnées devient ce qui y pousse déjà. */
	private void figer() {
		int[] s = selection();
		if (s.length == 0) {
			dire("§cSélectionne d'abord des cases dans la grille.");
			return;
		}
		Map<String, List<Integer>> parPlan = new HashMap<>();
		for (int i : s) {
			byte e = champ.etats[i];
			String p = e == ChampReseau.POUSSE || e == ChampReseau.MURE ? champ.objets[i]
					: e == ChampReseau.TUTEUR_CROISE ? TotemEntity.CROISEMENT : TotemEntity.LIBRE;
			parPlan.computeIfAbsent(p, k -> new ArrayList<>()).add(i);
			champ.plans[i] = p;
		}
		for (Map.Entry<String, List<Integer>> e : parPlan.entrySet())
			ChampReseau.envoyerPlan(champ.totem, e.getValue().stream().mapToInt(Integer::intValue).toArray(), e.getKey());
		dire("§aLe plan suit maintenant ce qui pousse sur ces cases.");
	}

	private static Item item(String id) {
		id = sansPrefixe(id);
		if (id == null || id.isEmpty() || id.indexOf(':') < 0)
			return null;
		Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		return it == null || it == Items.AIR ? null : it;
	}

	private static String nomPlan(String plan) {
		if (plan == null || plan.isEmpty())
			return "libre";
		switch (plan) {
			case TotemEntity.NE_PAS_TOUCHER :
				return "ne pas toucher";
			case TotemEntity.LAISSER_VIDE :
				return "laisser vide";
			case TotemEntity.CROISEMENT :
				return "tuteur croisé";
			case TotemEntity.CROISEMENT_AUTO :
				return "tuteur croisé";
		}
		Item it = item(plan);
		String nom = it == null ? plan : new ItemStack(it).getDisplayName().getString();
		if (plan.startsWith(TotemEntity.DAMIER_O))
			return "damier O : tuteur croisé pour améliorer " + nom;
		if (plan.startsWith(TotemEntity.DAMIER_X))
			return "damier X : " + nom + " (remplacé par la meilleure graine)";
		return plan.startsWith(TotemEntity.SUR_TUTEUR) ? nom + " (sur tuteur)" : nom;
	}

	// ---------- souris ----------
	private int caseSous(double mx, double my) {
		int gx = x0 + 12, gy = y0 + 28;
		if (mx < gx || my < gy || mx >= gx + N * C || my >= gy + N * C)
			return -1;
		return (int) ((mx - gx) / C) + (int) ((my - gy) / C) * N;
	}

	private int graineSous(double mx, double my) {
		int px = x0 + 200, py = y0 + 94;
		if (mx < px || my < py || mx >= px + COLS * 18 || my >= py + LIGNES * 18)
			return -1;
		int i = (defile + (int) ((my - py) / 18)) * COLS + (int) ((mx - px) / 18);
		return i < graines.size() ? i : -1;
	}

	private void rectangle(int a, int b, boolean[] dans) {
		int ax = a % N, az = a / N, bx = b % N, bz = b / N;
		for (int z = Math.min(az, bz); z <= Math.max(az, bz); z++)
			for (int x = Math.min(ax, bx); x <= Math.max(ax, bx); x++)
				dans[x + z * N] = true;
	}

	@Override
	public boolean mouseClicked(double mx, double my, int bouton) {
		int c = caseSous(mx, my);
		if (c >= 0 && (bouton == 0 || bouton == 1)) {
			if (bouton == 1 || hasControlDown()) { // ajouter / retirer une case
				choisies[c] = !choisies[c];
				base = choisies.clone();
				debutGlisse = choisies[c] ? c : -1;
			} else if (hasShiftDown() && ancre >= 0) { // étendre depuis la dernière case
				rectangle(ancre, c, choisies);
				base = choisies.clone();
				debutGlisse = -1;
			} else {
				java.util.Arrays.fill(choisies, false);
				choisies[c] = true;
				base = new boolean[TotemEntity.CASES];
				debutGlisse = c;
			}
			ancre = c;
			glisse = debutGlisse >= 0;
			return true;
		}
		int g = graineSous(mx, my);
		if (g >= 0 && bouton == 0) {
			ResourceLocation id = graines.get(g).getRegistryName();
			if (id != null)
				appliquer(id.toString());
			return true;
		}
		return super.mouseClicked(mx, my, bouton);
	}

	@Override
	public boolean mouseDragged(double mx, double my, int bouton, double dx, double dy) {
		if (glisse) {
			int c = caseSous(mx, my);
			if (c >= 0) {
				System.arraycopy(base, 0, choisies, 0, choisies.length);
				rectangle(debutGlisse, c, choisies);
				ancre = c;
			}
			return true;
		}
		return super.mouseDragged(mx, my, bouton, dx, dy);
	}

	@Override
	public boolean mouseReleased(double mx, double my, int bouton) {
		glisse = false;
		return super.mouseReleased(mx, my, bouton);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double delta) {
		int max = Math.max(0, (graines.size() + COLS - 1) / COLS - LIGNES);
		defile = Math.max(0, Math.min(max, defile - (int) Math.signum(delta)));
		return true;
	}

	@Override
	public boolean keyPressed(int key, int scan, int mods) {
		if (key == 65 && hasControlDown()) { // Ctrl + A : tout sélectionner
			java.util.Arrays.fill(choisies, true);
			return true;
		}
		return super.keyPressed(key, scan, mods);
	}

	// ---------- dessin ----------
	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		LemopeUI.panel(ms, x0, y0, W, H, T);
		LemopeUI.titlePlate(ms, font, x0 + W / 2, y0 - 7, "Plan du champ du squelette fermier", T);
		int gx = x0 + 12, gy = y0 + 28;
		LemopeUI.small(ms, font, "Nord en haut  •  le totem est au centre", gx, gy - 9, T.muted);
		LemopeUI.rect(ms, gx - 2, gy - 2, N * C + 4, N * C + 4, 0xFF000000);
		for (int i = 0; i < TotemEntity.CASES; i++)
			dessinerCase(ms, i, gx + (i % N) * C, gy + (i / N) * C);
		// colonne de droite
		int rx = x0 + 200;
		String statut = champ.statut > 0 ? "§bRetour du fermier dans " + champ.statut + " s" : champ.statut == 0 ? "§aLe fermier est au travail" : "§cPas de fermier : invoque-le";
		LemopeUI.text(ms, font, statut, rx, y0 + 22, T.text);
		LemopeUI.small(ms, font, "Graines (clic = sur les cases choisies)", rx, y0 + 86, T.muted);
		int px = rx, py = y0 + 94;
		LemopeUI.rect(ms, px - 1, py - 1, COLS * 18 + 2, LIGNES * 18 + 2, 0xFF000000);
		for (int l = 0; l < LIGNES; l++)
			for (int k = 0; k < COLS; k++) {
				int i = (defile + l) * COLS + k;
				int x = px + k * 18, y = py + l * 18;
				LemopeUI.rect(ms, x, y, 18, 18, T.slotEdge);
				LemopeUI.rect(ms, x + 1, y + 1, 16, 16, T.slotBg);
				if (i >= graines.size())
					continue;
				Item it = graines.get(i);
				int n = stock(it);
				itemRenderer.renderItemAndEffectIntoGUI(new ItemStack(it), x + 1, y + 1);
				if (n == 0)
					LemopeUI.rect(ms, x + 1, y + 1, 16, 16, 0x99000000); // pas en réserve : grisée
				else
					itemRenderer.renderItemOverlayIntoGUI(font, new ItemStack(it, Math.min(n, 999)), x + 1, y + 1, null);
			}
		int max = Math.max(0, (graines.size() + COLS - 1) / COLS - LIGNES);
		if (max > 0) {
			int h = LIGNES * 18;
			int bh = Math.max(10, h * LIGNES / (LIGNES + max));
			LemopeUI.rect(ms, px + COLS * 18 + 3, py, 3, h, T.slotBg);
			LemopeUI.rect(ms, px + COLS * 18 + 3, py + (h - bh) * defile / max, 3, bh, T.accent);
		}
		int tuteurs = 0;
		Integer nt = champ.stock.get("lemopemodv2:tuteur");
		if (nt != null)
			tuteurs = nt;
		LemopeUI.small(ms, font, "Tuteurs : " + tuteurs, rx + 100, y0 + 168, T.muted);
		int nb = selection().length;
		LemopeUI.small(ms, font, nb + (nb > 1 ? " cases choisies" : " case choisie"), rx, y0 + 168, T.accent);
		if (messageTemps > 0)
			LemopeUI.small(ms, font, message, x0 + 12, y0 + H - 12, 0xFFFFFFFF);
		else
			LemopeUI.small(ms, font, "Clic, glisser = rectangle • Ctrl / clic droit = ajouter • Maj = étendre • Ctrl+A = tout", x0 + 12, y0 + H - 12,
					T.muted);
		super.render(ms, mx, my, pt);
		// bulles d'aide
		int c = caseSous(mx, my);
		if (c >= 0)
			bulle(ms, aideCase(c), mx, my);
		if (mx >= x0 + 300 && mx < x0 + 360 && my >= y0 + 166 && my < y0 + 175)
			bulle(ms, java.util.Arrays.<ITextComponent>asList(new StringTextComponent("Tuteurs dans la réserve"),
					new StringTextComponent("§72 par croisement, 1 par case « sur tuteur »")), mx, my);
		int g = graineSous(mx, my);
		if (g >= 0) {
			List<ITextComponent> l = new ArrayList<>();
			l.add(new ItemStack(graines.get(g)).getDisplayName());
			int n = stock(graines.get(g));
			l.add(new StringTextComponent(n > 0 ? "§7En réserve : " + n : "§8Pas en réserve (mets-en dans le totem ou le coffre)"));
			bulle(ms, l, mx, my);
		}
	}

	/** Une bulle d'aide, dessinée par-dessus tout. */
	private void bulle(MatrixStack ms, List<ITextComponent> lignes, int mx, int my) {
		int w = 0;
		for (ITextComponent t : lignes)
			w = Math.max(w, font.getStringWidth(t.getString()));
		int h = lignes.size() * 10 + 4;
		int x = mx + 12, y = my - 12;
		if (x + w + 6 > width)
			x = mx - w - 16;
		if (y + h > height)
			y = height - h - 2;
		ms.push();
		ms.translate(0, 0, 400);
		LemopeUI.rect(ms, x - 3, y - 3, w + 6, h + 2, 0xF0100010);
		LemopeUI.outline(ms, x - 3, y - 3, w + 6, h + 2, 0xFF5000A0);
		for (int k = 0; k < lignes.size(); k++)
			font.drawString(ms, lignes.get(k).getString(), x, y + k * 10, 0xFFFFFFFF);
		ms.pop();
	}

	private List<ITextComponent> aideCase(int i) {
		List<ITextComponent> l = new ArrayList<>();
		int dx = i % N - GoalFermier.RAYON, dz = i / N - GoalFermier.RAYON;
		l.add(new StringTextComponent("§6Case " + (dx >= 0 ? "+" : "") + dx + ", " + (dz >= 0 ? "+" : "") + dz + (dx == 0 && dz == 0 ? " (sous le totem)" : "")));
		Item it = item(champ.objets[i]);
		String nom = it == null ? "" : new ItemStack(it).getDisplayName().getString();
		switch (champ.etats[i]) {
			case ChampReseau.POUSSE :
				l.add(new StringTextComponent("§aPousse : " + nom + " (" + champ.ages[i] + " %)"));
				break;
			case ChampReseau.MURE :
				l.add(new StringTextComponent("§ePrêt à récolter : " + nom));
				break;
			case ChampReseau.TUTEUR :
				l.add(new StringTextComponent("§7Tuteur simple"));
				break;
			case ChampReseau.TUTEUR_CROISE :
				l.add(new StringTextComponent("§dTuteur croisé (attend une pousse)"));
				break;
			case ChampReseau.TERRE :
				l.add(new StringTextComponent("§7Terre bêchée, vide"));
				break;
			case ChampReseau.HERBE :
				l.add(new StringTextComponent("§7Herbe ou terre (à bêcher)"));
				break;
			case ChampReseau.BLOQUE :
				l.add(new StringTextComponent("§8Pas cultivable (bloc, eau...)"));
				break;
			default :
				l.add(new StringTextComponent("§8Rien"));
		}
		l.add(new StringTextComponent("§bPlan : " + nomPlan(champ.plans[i])));
		return l;
	}

	private void dessinerCase(MatrixStack ms, int i, int x, int y) {
		byte e = champ.etats[i];
		int fond = e == ChampReseau.HERBE ? FOND_HERBE : e == ChampReseau.BLOQUE ? FOND_BLOQUE : e == ChampReseau.RIEN ? FOND_RIEN : FOND_TERRE;
		String plan = champ.plans[i] == null ? "" : champ.plans[i];
		// le bord dit le plan : bleu = graine choisie, violet = croisement, rouge = laisser vide, gris = ne pas toucher
		int bord = plan.isEmpty() ? 0xFF1A1410
				: plan.equals(TotemEntity.NE_PAS_TOUCHER) ? 0xFF8A8A8A
						: plan.equals(TotemEntity.LAISSER_VIDE) ? 0xFFE04848 : plan.equals(TotemEntity.CROISEMENT) ? 0xFFB060F0
								: plan.equals(TotemEntity.CROISEMENT_AUTO) || plan.startsWith(TotemEntity.DAMIER_O) ? 0xFFF060C0
										: plan.startsWith(TotemEntity.DAMIER_X) ? 0xFFF0A040 : plan.startsWith(TotemEntity.SUR_TUTEUR) ? 0xFF4AE0A0 : 0xFF4AA8FF;
		LemopeUI.rect(ms, x, y, C, C, bord);
		LemopeUI.rect(ms, x + 1, y + 1, C - 2, C - 2, fond);
		if (e == ChampReseau.TERRE || e == ChampReseau.POUSSE || e == ChampReseau.MURE) // sillons
			for (int k = 4; k < C - 2; k += 4)
				LemopeUI.rect(ms, x + 2, y + k, C - 4, 1, 0xFF472C15);
		Item it = item(champ.objets[i]);
		if (it != null)
			itemRenderer.renderItemAndEffectIntoGUI(new ItemStack(it), x + 1, y + 1);
		if (e == ChampReseau.POUSSE)
			LemopeUI.rect(ms, x + 2, y + C - 3, Math.max(1, (C - 4) * champ.ages[i] / 100), 1, 0xFF7CFC50);
		if (e == ChampReseau.MURE)
			LemopeUI.rect(ms, x + C - 5, y + 2, 3, 3, 0xFFFFD700);
		if (plan.equals(TotemEntity.NE_PAS_TOUCHER))
			LemopeUI.rect(ms, x + 1, y + 1, C - 2, C - 2, 0x88000000);
		else if (plan.equals(TotemEntity.LAISSER_VIDE))
			font.drawString(ms, "∅", x + C - 7, y + C - 9, 0xFFFF6060);
		// la graine voulue, en petit dans le coin (si ce n'est pas déjà elle qui pousse)
		Item voulue = item(plan);
		if ((plan.equals(TotemEntity.CROISEMENT) || plan.equals(TotemEntity.CROISEMENT_AUTO) || plan.startsWith(TotemEntity.DAMIER_O))
				&& e != ChampReseau.TUTEUR_CROISE)
			voulue = item("lemopemodv2:tuteur");
		if (voulue != null && voulue != it) {
			RenderSystem.pushMatrix();
			RenderSystem.translatef(x + C - 10, y + C - 10, 200);
			RenderSystem.scalef(0.5F, 0.5F, 1F);
			itemRenderer.renderItemAndEffectIntoGUI(new ItemStack(voulue), 0, 0);
			RenderSystem.popMatrix();
		}
		if (i == TotemEntity.index(0, 0))
			LemopeUI.rect(ms, x + 1, y + 1, 3, 3, 0xFF60FFE0); // le totem
		if (choisies[i]) {
			ms.push();
			ms.translate(0, 0, 300);
			LemopeUI.rect(ms, x + 1, y + 1, C - 2, C - 2, 0x40FFE060);
			LemopeUI.outline(ms, x + 1, y + 1, C - 2, C - 2, 0xFFFFE060);
			ms.pop();
		}
	}
}
