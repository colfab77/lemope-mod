package net.mcreator.lemopemod.village.client;

import net.minecraftforge.fml.client.gui.GuiUtils;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.HabitantEntity;
import net.mcreator.lemopemod.village.Habitant;
import net.mcreator.lemopemod.village.Garde;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.client.Decor;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Les gardes de la cite : leur niveau, leur tenue, et ce qu'on peut leur donner. Ouvrir : {@link #ouvrir}. */
@OnlyIn(Dist.CLIENT)
public class GardesScreen extends Screen {
	private static final int W = 340, H = 208, RANG = 22, VUS = 6, COLONNES = 17, LIGNES = 2, GRILLE = 163;
	private static final Theme T = Theme.GUILDE;
	private static boolean depuisVue;
	private final boolean retour;
	private final List<Habitant> gardes = new ArrayList<>();
	private final List<ItemStack> objets = new ArrayList<>(), choix = new ArrayList<>();
	private CompoundNBT d;
	private int x, y, tics, place, haut, page, finMessage;
	private String message = "";

	private GardesScreen(CompoundNBT t) {
		super(new StringTextComponent("Gardes"));
		retour = depuisVue;
		depuisVue = false;
		lire(t);
	}

	/** Ouvre la fenetre sur ce garde (son numero d'habitant ; 0 : le premier). */
	public static void ouvrir(int habitant) {
		depuisVue = Minecraft.getInstance().currentScreen instanceof VueScreen;
		envoyer("ouvrir", habitant, 0, ItemStack.EMPTY);
	}

	static void envoyer(String op, int n, int place, ItemStack objet) {
		CompoundNBT t = new CompoundNBT();
		t.putString("op", op);
		t.putInt("n", n);
		t.putInt("place", place);
		if (!objet.isEmpty())
			t.put("objet", objet.write(new CompoundNBT()));
		VillageReseau.demander(VillageReseau.GARDES, t);
	}

	public static void recevoir(CompoundNBT t) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.currentScreen instanceof GardesScreen) {
			((GardesScreen) mc.currentScreen).lire(t);
			mc.currentScreen.init(mc, mc.currentScreen.width, mc.currentScreen.height);
		} else if (t.getBoolean("ouvre"))
			mc.displayGuiScreen(new GardesScreen(t));
	}

	private void lire(CompoundNBT t) {
		d = t;
		gardes.clear();
		ListNBT l = t.getList("gardes", 10), o = t.getList("objets", 10);
		for (int i = 0; i < l.size(); i++)
			gardes.add(Habitant.lire(l.getCompound(i)));
		objets.clear();
		for (int i = 0; i < o.size(); i++)
			objets.add(ItemStack.read(o.getCompound(i)));
		if (!t.getString("message").isEmpty()) {
			message = t.getString("message");
			finMessage = tics + 100;
		}
		trier();
	}

	/** Ce qu'on peut mettre a la place choisie, le meilleur d'abord, sans doublon. */
	private void trier() {
		choix.clear();
		for (ItemStack s : objets)
			if (Garde.place(s) == place && choix.stream().noneMatch(c -> ItemStack.areItemStacksEqual(c, s)))
				choix.add(s);
		choix.sort((a, b) -> Float.compare(Garde.note(b, place), Garde.note(a, place)));
		page = Math.max(0, Math.min(page, (choix.size() - 1) / (COLONNES * LIGNES)));
	}

	private int rang() {
		for (int i = 0; i < gardes.size(); i++)
			if (gardes.get(i).id == d.getInt("choisi"))
				return i;
		return -1;
	}

	private CompoundNBT infos(int i) {
		return d.getList("gardes", 10).getCompound(i);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void tick() {
		if (++tics % 20 == 0)
			envoyer("voir", d.getInt("choisi"), 0, ItemStack.EMPTY);
	}

	@Override
	public void closeScreen() {
		super.closeScreen();
		if (retour)
			VillageReseau.ouvrir(BlockPos.fromLong(d.getLong("hotel")));
	}

	/** Pour les essais. */
	void essai(int place) {
		this.place = place;
		trier();
		init(minecraft, width, height);
	}

	@Override
	protected void init() {
		buttons.clear();
		children.clear();
		x = (width - W) / 2;
		y = (height - H - 22) / 2;
		haut = Math.max(0, Math.min(haut, gardes.size() - VUS));
		int k = rang(), by = y + H + 4;
		if (k >= 0) {
			int id = gardes.get(k).id;
			addButton(new LemopeButton(x + 10, by, 130, 16, "Équiper au mieux", LemopeButton.Style.PRINCIPAL, T, b -> envoyer("mieux", id, 0, ItemStack.EMPTY)));
			LemopeButton r = new LemopeButton(x + 144, by, 92, 16, "Reprendre", LemopeButton.Style.SECONDAIRE, T, b -> envoyer("retirer", id, place, ItemStack.EMPTY));
			r.active = !gardes.get(k).garde.tenue[place].isEmpty();
			addButton(r);
		}
		addButton(new LemopeButton(x + W - 100, by, 90, 16, "Fermer", LemopeButton.Style.SECONDAIRE, T, b -> closeScreen()));
	}

	private static boolean dans(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && my >= y && mx < x + w && my < y + h;
	}

	/** L'objet de la grille sous la souris, ou -1. */
	private int sous(double mx, double my) {
		if (!dans(mx, my, x + 17, y + GRILLE, COLONNES * 18, LIGNES * 18))
			return -1;
		int i = page * COLONNES * LIGNES + (int) (mx - x - 17) / 18 + (int) (my - y - GRILLE) / 18 * COLONNES;
		return i < choix.size() ? i : -1;
	}

	@Override
	public boolean mouseClicked(double mx, double my, int b) {
		int k = rang();
		for (int i = haut; i < Math.min(gardes.size(), haut + VUS); i++)
			if (dans(mx, my, x + 9, y + 17 + (i - haut) * RANG, 98, RANG - 2)) {
				envoyer("voir", gardes.get(i).id, 0, ItemStack.EMPTY);
				return true;
			}
		for (int i = 0; k >= 0 && i < Garde.PLACES.length; i++)
			if (dans(mx, my, x + 206, y + 17 + i * 20, W - 216, 19)) {
				page = 0;
				essai(i);
				return true;
			}
		int s = sous(mx, my);
		if (k >= 0 && s >= 0) {
			envoyer("equiper", gardes.get(k).id, place, choix.get(s));
			return true;
		}
		return super.mouseClicked(mx, my, b);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double sens) {
		if (my > y + GRILLE - 12) {
			page -= (int) Math.signum(sens);
			trier();
		} else
			haut = Math.max(0, Math.min(Math.max(0, gardes.size() - VUS), haut - (int) Math.signum(sens)));
		return true;
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		Decor.cadre(ms, x, y, W, H, T);
		Decor.titre(ms, font, x + W / 2, y, "Les gardes", T);
		int k = rang();
		List<ITextComponent> bulle = null;
		if (k < 0) {
			int i = 0;
			for (String s : LemopeUI.wrap(font, "Personne ne monte la garde. Construis une tour de garde, et embauche quelqu'un.", W - 60))
				LemopeUI.textCentered(ms, font, s, x + W / 2, y + 80 + 11 * i++, T.muted);
			super.render(ms, mx, my, pt);
			return;
		}
		for (int i = haut; i < Math.min(gardes.size(), haut + VUS); i++) {
			Habitant h = gardes.get(i);
			int yy = y + 17 + (i - haut) * RANG;
			Decor.plaque(ms, x + 9, yy, 98, RANG - 2, i == k ? Theme.OR : T.slotEdge, T.slotBg, i == k || dans(mx, my, x + 9, yy, 98, RANG - 2) ? LemopeUI.mix(T.slotBg, T.accent, 0.35F) : T.slotBg);
			font.drawString(ms, LemopeUI.couper(font, h.nom, 62), x + 13, yy + 3, h.soins > 0 ? 0xFFFF9070 : T.text);
			LemopeUI.small(ms, font, "Niv. " + h.garde.niveau, x + 79, yy + 4, Theme.OR_CLAIR);
			LemopeUI.bar(ms, x + 13, yy + 13, 90, 4, h.vie / infos(i).getInt("vieMax"), 0xFFFF9A8A, 0xFFD0453A, 0xFF8A2A24, 0xFF15100F);
		}
		Habitant h = gardes.get(k);
		Garde g = h.garde;
		int tour = infos(k).getInt("tour");
		Entity e = minecraft.world.getEntityByID(infos(k).getInt("entite"));
		Decor.portrait(ms, e instanceof LivingEntity ? (LivingEntity) e : null, x + 112, y + 17, 90, 100, e instanceof HabitantEntity ? 0.95F * e.getHeight() / ((HabitantEntity) e).apparence().corps.haut : 1, T, mx, my);
		for (int i = 0; i < Garde.PLACES.length; i++) {
			int yy = y + 17 + i * 20;
			ItemStack s = g.porte(i, tour);
			boolean donne = !g.tenue[i].isEmpty();
			LemopeUI.slot(ms, x + 206, yy, T, i == place);
			itemRenderer.renderItemAndEffectIntoGUI(s, x + 207, yy + 1);
			LemopeUI.small(ms, font, LemopeUI.couper(font, s.getDisplayName().getString(), 138), x + 228, yy + 2, donne ? T.text : T.muted);
			LemopeUI.small(ms, font, (i == 0 ? "+" + un(Garde.note(s, i)) + " dégâts" : "+" + un(Garde.note(s, i)) + " protection") + (donne ? "" : " · prêté"), x + 228, yy + 11, donne ? Theme.OR_CLAIR : T.muted);
			if (dans(mx, my, x + 206, yy, 18, 18))
				bulle = getTooltipFromItem(s);
		}
		Decor.jauge(ms, font, x + 112, y + 120, 108, g.niveau >= Garde.NIVEAU_MAX ? 1 : (double) g.xp / g.seuil(), 0xFF5FA8D8, "Niveau " + g.niveau + (g.niveau >= Garde.NIVEAU_MAX ? " (max)" : "  " + g.xp + "/" + g.seuil()));
		Decor.jauge(ms, font, x + 223, y + 120, 107, h.vie / infos(k).getInt("vieMax"), 0xFFD0453A, "Vie " + Math.round(h.vie) + "/" + infos(k).getInt("vieMax"));
		LemopeUI.small(ms, font, "Frappe " + un(g.degats(tour)) + "   Armure " + g.armure(tour) + "   Victoires " + g.victoires + (g.niveau >= Garde.BALAYAGE ? "   Coup large" : "   Coup large : niv. " + Garde.BALAYAGE), x + 113, y + 134, T.text);
		LemopeUI.small(ms, font, LemopeUI.couper(font, infos(k).getString("etat") + (d.getBoolean("infirmerie") ? "" : "  ·  Sans infirmerie, il peut mourir."), 290), x + 113, y + 143, d.getBoolean("infirmerie") ? T.muted : 0xFFFFA050);
		LemopeUI.small(ms, font, choix.isEmpty() ? Garde.NOMS[place] + " : rien à donner. Mets-en dans ton sac, la tour ou l'entrepôt."
				: Garde.NOMS[place] + " : clique pour donner (ton sac, la tour, l'entrepôt)" + (choix.size() > COLONNES * LIGNES ? "  ·  molette : suite" : ""), x + 18, y + GRILLE - 9, Theme.OR_CLAIR);
		for (int i = 0; i < COLONNES * LIGNES; i++) {
			int px = x + 17 + i % COLONNES * 18, py = y + GRILLE + i / COLONNES * 18, n = page * COLONNES * LIGNES + i;
			LemopeUI.slot(ms, px, py, T, n < choix.size() && sous(mx, my) == n);
			if (n < choix.size())
				itemRenderer.renderItemAndEffectIntoGUI(choix.get(n), px + 1, py + 1);
		}
		if (sous(mx, my) >= 0) {
			ItemStack s = choix.get(sous(mx, my));
			float plus = Garde.note(s, place) - Garde.note(g.porte(place, tour), place);
			bulle = new ArrayList<>(getTooltipFromItem(s));
			bulle.add(new StringTextComponent((plus > 0.05F ? "§a+" + un(plus) : plus < -0.05F ? "§c" + un(plus) : "§7Pareil") + " pour " + h.nom));
		}
		if (tics < finMessage)
			LemopeUI.smallCentered(ms, font, message, x + W / 2, y + H + 23, T.text);
		super.render(ms, mx, my, pt);
		if (bulle != null)
			GuiUtils.drawHoveringText(ms, bulle, mx, my, width, height, 220, font);
	}

	/** Un nombre, sans virgule inutile. */
	private static String un(float n) {
		return Math.abs(n - Math.round(n)) < 0.05F ? "" + Math.round(n) : String.format(java.util.Locale.FRANCE, "%.1f", n);
	}
}
