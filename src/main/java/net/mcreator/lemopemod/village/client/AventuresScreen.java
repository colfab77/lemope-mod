package net.mcreator.lemopemod.village.client;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.client.gui.GuiUtils;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Mission;
import net.mcreator.lemopemod.village.Habitant;
import net.mcreator.lemopemod.village.Aventurier;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.guilde.Territoires;

import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.List;
import java.util.ArrayList;

/** La fenetre de la taverne et de la maison de guilde : les voyageurs, les aventuriers, les missions et leurs rapports. */
@OnlyIn(Dist.CLIENT)
public class AventuresScreen extends Screen {
	private static final int W = 356, H = 192, HAUT = 36, VERT = 0xFF70D080, ORANGE = 0xFFFFB050;
	private static final String[] ONGLETS = {"Taverne", "Aventuriers", "Missions", "Rapports"};
	private static final Theme T = Theme.GUILDE;
	private static boolean depuisVue;
	private static int page;
	private final boolean retour;
	private final List<Habitant> voyageurs = new ArrayList<>(), equipe = new ArrayList<>();
	private final List<Mission> offres = new ArrayList<>(), encours = new ArrayList<>();
	private final List<Integer> choisis = new ArrayList<>();
	private CompoundNBT d;
	private int x, y, mission = -1, defile, tics, renvoi = -1;
	private long recu;
	private String message = "";
	private int finMessage;
	private List<ITextComponent> bulle;

	private AventuresScreen(CompoundNBT d) {
		super(new StringTextComponent("Taverne et guilde"));
		retour = depuisVue;
		depuisVue = false;
		lire(d);
	}

	public static void demander(String op, int n, int ouvrirPage) {
		if (op.equals("ouvrir")) {
			depuisVue = Minecraft.getInstance().currentScreen instanceof VueScreen;
			page = ouvrirPage;
		}
		envoyer(op, n, new int[0]);
	}

	private static void envoyer(String op, int n, int[] equipe) {
		CompoundNBT t = new CompoundNBT();
		t.putString("op", op);
		t.putInt("n", n);
		t.putIntArray("equipe", equipe);
		VillageReseau.demander(VillageReseau.AVENTURE, t);
	}

	public static void recevoir(CompoundNBT t) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.currentScreen instanceof AventuresScreen) {
			((AventuresScreen) mc.currentScreen).lire(t);
			mc.currentScreen.init(mc, mc.currentScreen.width, mc.currentScreen.height);
		} else if (t.getBoolean("ouvre")) {
			if (t.contains("page"))
				page = t.getInt("page");
			mc.displayGuiScreen(new AventuresScreen(t));
		}
	}

	private void lire(CompoundNBT t) {
		d = t;
		recu = Minecraft.getInstance().world == null ? 0 : Minecraft.getInstance().world.getGameTime();
		gens(t.getList("voyageurs", 10), voyageurs);
		gens(t.getList("equipe", 10), equipe);
		missions(t.getList("offres", 10), offres);
		missions(t.getList("encours", 10), encours);
		if (!t.getString("message").isEmpty()) {
			message = t.getString("message");
			finMessage = tics + 120;
		}
		choisis.removeIf(id -> equipe.stream().noneMatch(h -> h.id == id && pret(h)));
		if (offres.stream().noneMatch(m -> m.id == mission))
			mission = offres.isEmpty() ? -1 : offres.get(0).id;
	}

	private static void gens(ListNBT l, List<Habitant> ou) {
		ou.clear();
		for (int i = 0; i < l.size(); i++) {
			Habitant h = Habitant.lire(l.getCompound(i));
			if (h.aventure != null)
				ou.add(h);
		}
	}

	private static void missions(ListNBT l, List<Mission> ou) {
		ou.clear();
		for (int i = 0; i < l.size(); i++)
			ou.add(Mission.lire(l.getCompound(i)));
	}

	/** L'heure du monde, au serveur. */
	private long heure() {
		return d.getLong("heure") + (minecraft == null || minecraft.world == null ? 0 : Math.max(0, minecraft.world.getGameTime() - recu));
	}

	private boolean pret(Habitant h) {
		return h.aventure.mission == 0 && h.aventure.repos <= heure();
	}

	private static String duree(long tics) {
		long s = Math.max(0, tics) / 20;
		return s >= 60 ? s / 60 + " min" : s + " s";
	}

	private Mission offre() {
		for (Mission m : offres)
			if (m.id == mission)
				return m;
		return null;
	}

	private List<Habitant> groupe() {
		List<Habitant> l = new ArrayList<>();
		for (Habitant h : equipe)
			if (choisis.contains(h.id))
				l.add(h);
		return l;
	}

	/** Pour les essais : change d'onglet, et choisit les premiers qui sont prets. */
	void essai(int p, int combien) {
		page = p;
		choisis.clear();
		for (Habitant h : equipe)
			if (pret(h) && choisis.size() < combien)
				choisis.add(h.id);
		init(minecraft, width, height);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void tick() {
		if (++tics % 40 == 0)
			envoyer("voir", 0, new int[0]);
	}

	@Override
	public void closeScreen() {
		super.closeScreen();
		if (retour)
			VillageReseau.ouvrir(BlockPos.fromLong(d.getLong("hotel")));
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double sens) {
		defile = Math.max(0, Math.min(Math.max(0, d.getList("rapports", 10).size() - 1), defile - (int) Math.signum(sens)));
		return true;
	}

	private LemopeButton bouton(int bx, int by, int w, int h, String texte, LemopeButton.Style s, Runnable r) {
		return addButton(new LemopeButton(bx, by, w, h, texte, s, T, b -> r.run()));
	}

	@Override
	protected void init() {
		buttons.clear();
		children.clear();
		x = (width - W) / 2;
		y = (height - H) / 2 - 6;
		int l = (W - 20) / ONGLETS.length;
		for (int i = 0; i < ONGLETS.length; i++) {
			int n = i;
			bouton(x + 10 + i * l, y + 15, l - 3, 14, ONGLETS[i], i == page ? LemopeButton.Style.OR : LemopeButton.Style.SECONDAIRE, () -> {
				page = n;
				defile = 0;
				renvoi = -1;
				init(minecraft, width, height);
			});
		}
		if (page == 0)
			for (int i = 0; i < voyageurs.size(); i++) {
				Habitant h = voyageurs.get(i);
				int yy = y + HAUT + i * 28;
				bouton(x + W - 104, yy + 1, 92, 12, "Engager", LemopeButton.Style.PRINCIPAL, () -> envoyer("engager", h.id, new int[0])).active = equipe.size() < d.getInt("lits")
						&& d.getInt("tresor") + d.getInt("bourse") >= h.aventure.prix();
				bouton(x + W - 104, yy + 14, 92, 12, "Loger en ville", LemopeButton.Style.SECONDAIRE, () -> envoyer("installer", h.id, new int[0])).active = d.getBoolean("place");
			}
		else if (page == 1)
			for (int i = 0; i < equipe.size(); i++) {
				Habitant h = equipe.get(i);
				bouton(x + W - 62, y + HAUT + 10 + i * 14, 50, 12, renvoi == h.id ? "Sûr ?" : "Renvoyer", LemopeButton.Style.SECONDAIRE, () -> {
					if (renvoi == h.id)
						envoyer("renvoyer", h.id, new int[0]);
					renvoi = renvoi == h.id ? -1 : h.id;
					init(minecraft, width, height);
				}).active = h.aventure.mission == 0;
			}
		else if (page == 2) {
			for (int i = 0; i < offres.size(); i++) {
				Mission m = offres.get(i);
				bouton(x + 10, y + HAUT + i * 15, 142, 14, LemopeUI.couper(font, m.rang() + " · " + m.titre, 134), m.id == mission ? LemopeButton.Style.OR : LemopeButton.Style.SECONDAIRE, () -> {
					mission = m.id;
					init(minecraft, width, height);
				});
			}
			if (offre() != null) {
				for (int i = 0; i < equipe.size(); i++) {
					Habitant h = equipe.get(i);
					bouton(x + 160 + i % 2 * 93, y + HAUT + 66 + i / 2 * 13, 91, 12, LemopeUI.couper(font, h.nom + " " + h.aventure.niveau, 84), choisis.contains(h.id) ? LemopeButton.Style.OR : LemopeButton.Style.SECONDAIRE, () -> {
						if (!choisis.remove((Integer) h.id) && choisis.size() < Mission.EQUIPE)
							choisis.add(h.id);
						init(minecraft, width, height);
					}).active = pret(h);
				}
				bouton(x + 252, y + H - 21, 92, 14, "Partir", LemopeButton.Style.PRINCIPAL, () -> envoyer("partir", mission, choisis.stream().mapToInt(i -> i).toArray())).active = !choisis.isEmpty();
			}
		}
		bouton(x + W - 70, y + H + 4, 60, 16, "Fermer", LemopeButton.Style.SECONDAIRE, this::closeScreen);
	}

	private static String art(Habitant h) {
		return h.aventure.classe.titre + ", niveau " + h.aventure.niveau;
	}

	private String etat(Habitant h) {
		if (h.aventure.mission != 0)
			for (Mission m : encours)
				if (m.id == h.aventure.mission)
					return "En mission, " + duree(m.fin - heure());
		return h.aventure.repos > heure() ? "Se soigne, " + duree(h.aventure.repos - heure()) : "Au repos";
	}

	private List<ITextComponent> fiche(Habitant h) {
		List<ITextComponent> t = new ArrayList<>();
		t.add(new StringTextComponent("§6" + h.nom + " §7(" + art(h) + ")"));
		t.add(new StringTextComponent("§7" + h.caractere.titre + ", missions réussies : " + h.aventure.reussies));
		for (int i = 0; i < Aventurier.STATS.length; i++) {
			int plus = Math.round(h.aventure.stat(i) - h.aventure.stats[i]);
			t.add(new StringTextComponent("§f" + Aventurier.STATS[i] + " : " + h.aventure.stats[i] + (plus > 0 ? " §a+" + plus + " (équipement)" : "")));
		}
		for (ItemStack s : new ItemStack[]{h.aventure.arme, h.aventure.armure})
			if (!s.isEmpty())
				t.add(new StringTextComponent("§7Porte : ").append(s.getDisplayName()));
		return t;
	}

	private static boolean dans(int mx, int my, int x, int y, int w, int h) {
		return mx >= x && my >= y && mx < x + w && my < y + h;
	}

	private void petit(MatrixStack ms, String s, int px, int py, int c) {
		LemopeUI.small(ms, font, s, px, py, c);
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		Decor.cadre(ms, x, y, W, H, T);
		Decor.titre(ms, font, x + W / 2, y, page == 0 ? "Taverne" : "Maison de guilde", T);
		bulle = null;
		if (page == 0)
			taverne(ms, mx, my);
		else if (page == 1)
			aventuriers(ms, mx, my);
		else if (page == 2)
			missions(ms, mx, my);
		else
			rapports(ms, mx, my);
		if (tics < finMessage)
			font.drawStringWithShadow(ms, LemopeUI.couper(font, message, W - 86), x + 8, y + H + 8, T.text);
		super.render(ms, mx, my, pt);
		if (bulle != null)
			GuiUtils.drawHoveringText(ms, bulle, mx, my, width, height, 200, font);
	}

	private void vide(MatrixStack ms, String s) {
		int k = 0;
		for (String l : LemopeUI.wrap(font, s, W - 60))
			LemopeUI.textCentered(ms, font, l, x + W / 2, y + 84 + 11 * k++, T.muted);
	}

	private void taverne(MatrixStack ms, int mx, int my) {
		if (voyageurs.isEmpty())
			vide(ms, d.getInt("taverne") == 0 ? "Construis une taverne : des voyageurs s'y arrêteront."
					: !d.getBoolean("tenue") ? "La taverne attend quelqu'un pour la tenir : il faut un habitant sans travail." : "Aucun voyageur pour l'instant. Il en passe un chaque jour ou presque.");
		for (int i = 0; i < voyageurs.size(); i++) {
			Habitant h = voyageurs.get(i);
			int yy = y + HAUT + i * 28;
			LemopeUI.rect(ms, x + 10, yy, W - 118, 26, 0x18FFFFFF);
			font.drawString(ms, h.nom, x + 14, yy + 3, Theme.OR_CLAIR);
			petit(ms, art(h), x + 18 + font.getStringWidth(h.nom), yy + 4, T.text);
			String prix = Territoires.montant(h.aventure.prix());
			petit(ms, prix, x + W - 114 - font.getStringWidth(prix) * 3 / 4, yy + 4, Theme.OR_CLAIR);
			StringBuilder s = new StringBuilder();
			for (int k = 0; k < Aventurier.STATS.length; k++)
				s.append(k == 0 ? "" : "   ").append(Aventurier.STATS[k]).append(' ').append(h.aventure.stats[k]);
			petit(ms, s.toString(), x + 14, yy + 15, T.muted);
			if (dans(mx, my, x + 10, yy, W - 118, 26)) {
				bulle = fiche(h);
				bulle.add(new StringTextComponent("§7Reste encore " + h.aventure.jours + (h.aventure.jours > 1 ? " jours" : " jour")));
			}
		}
		petit(ms, "Trésor : " + Territoires.montant(d.getInt("tresor")) + "   ·   Lits de la guilde : " + equipe.size() + " sur " + d.getInt("lits") + (d.getInt("guilde") == 0 ? "   ·   Il faut une maison de guilde pour engager." : ""), x + 14, y + H - 14, T.muted);
	}

	private void aventuriers(MatrixStack ms, int mx, int my) {
		if (equipe.isEmpty())
			vide(ms, d.getInt("guilde") == 0 ? "Construis une maison de guilde pour loger des aventuriers." : "Personne pour l'instant : engage un voyageur à la taverne.");
		else {
			petit(ms, "Niveau", x + 152, y + HAUT, T.muted);
			petit(ms, "Équipé", x + 186, y + HAUT, T.muted);
		}
		for (int i = 0; i < equipe.size(); i++) {
			Habitant h = equipe.get(i);
			int yy = y + HAUT + 9 + i * 14;
			if ((i & 1) == 0)
				LemopeUI.rect(ms, x + 10, yy, W - 20, 14, 0x18FFFFFF);
			font.drawString(ms, h.nom, x + 14, yy + 3, Theme.OR_CLAIR);
			petit(ms, art(h), x + 82, yy + 4, T.text);
			LemopeUI.bar(ms, x + 152, yy + 5, 28, 4, h.aventure.niveau >= Aventurier.NIVEAU_MAX ? 1 : h.aventure.xp / (double) h.aventure.seuil(), 0xFF9AD0FF, 0xFF4A90D9, 0xFF2A5A90, 0xFF101820);
			ms.push();
			itemRenderer.renderItemAndEffectIntoGUI(h.aventure.arme, x + 186, yy - 1);
			itemRenderer.renderItemAndEffectIntoGUI(h.aventure.armure, x + 202, yy - 1);
			ms.pop();
			petit(ms, etat(h), x + 224, yy + 4, h.aventure.mission != 0 ? 0xFF9AD0FF : h.aventure.repos > heure() ? ORANGE : VERT);
			if (dans(mx, my, x + 10, yy, W - 74, 14))
				bulle = fiche(h);
		}
		petit(ms, "Range armes et plastrons dans les coffres de la guilde : chacun y prend le meilleur.", x + 14, y + H - 14, T.muted);
	}

	private void missions(MatrixStack ms, int mx, int my) {
		if (d.getInt("guilde") == 0) {
			vide(ms, "Construis une maison de guilde pour recevoir des missions.");
			return;
		}
		int bas = y + HAUT + offres.size() * 15 + 3;
		for (int i = 0; i < encours.size() && bas < y + H - 32; i++, bas += 10) {
			Mission m = encours.get(i);
			petit(ms, LemopeUI.couper(font, "▶ " + m.titre, 130), x + 12, bas + 1, 0xFF9AD0FF);
			petit(ms, duree(m.fin - heure()), x + 126, bas + 1, T.text);
			if (dans(mx, my, x + 10, bas, 142, 10)) {
				bulle = new ArrayList<>();
				bulle.add(new StringTextComponent("§6" + m.rang() + " · " + m.titre + ", " + m.lieu));
				bulle.add(new StringTextComponent("§7Chances : " + m.chance + " %"));
				for (Habitant h : equipe)
					for (int id : m.equipe)
						if (h.id == id)
							bulle.add(new StringTextComponent("§f" + h.nom + " §7(" + art(h) + ")"));
			}
		}
		petit(ms, "Réputation " + d.getInt("reputation") + (d.getInt("prochain") > 0 ? ", rang " + Mission.RANGS[Math.min(6, d.getInt("rang") + 1)] + " à " + d.getInt("prochain") : ""), x + 14, y + H - 22, Theme.OR_CLAIR);
		petit(ms, "Nouvelles missions chaque matin.", x + 14, y + H - 13, T.muted);
		Mission m = offre();
		if (m == null) {
			petit(ms, "Plus de mission aujourd'hui : reviens demain matin.", x + 162, y + HAUT + 4, T.muted);
			return;
		}
		int x0 = x + 162, yy = y + HAUT;
		LemopeUI.rect(ms, x + 157, yy - 2, 1, H - HAUT - 8, 0x40FFFFFF);
		font.drawString(ms, LemopeUI.couper(font, m.titre, 184), x0, yy, Theme.OR_CLAIR);
		petit(ms, "Rang " + m.rang() + "  ·  " + m.type.titre + "  ·  " + m.lieu, x0, yy + 11, T.text);
		petit(ms, "Demande : " + m.type.forces() + "  ·  Durée : " + m.duree() / 1200 + " min", x0, yy + 20, T.text);
		petit(ms, "Paie : " + Territoires.montant(m.paie()) + ", et du butin :", x0, yy + 29, T.text);
		int k = 0;
		for (ItemStack s : m.type.lots(m.difficulte)) {
			ms.push();
			itemRenderer.renderItemAndEffectIntoGUI(s, x0 + k * 18, yy + 36);
			ms.pop();
			if (dans(mx, my, x0 + k * 18, yy + 36, 16, 16)) {
				bulle = new ArrayList<>();
				bulle.add(s.getDisplayName());
			}
			k++;
		}
		petit(ms, equipe.isEmpty() ? "Il te faut des aventuriers : engage-les à la taverne." : "L'équipe (" + Mission.EQUIPE + " au plus) :", x0, yy + 57, T.muted);
		for (int i = 0; i < equipe.size(); i++)
			if (dans(mx, my, x + 160 + i % 2 * 93, yy + 66 + i / 2 * 13, 91, 12)) {
				bulle = fiche(equipe.get(i));
				bulle.add(new StringTextComponent("§e" + etat(equipe.get(i))));
			}
		int c = m.chance(groupe());
		font.drawString(ms, choisis.isEmpty() ? "" : "Chances : " + c + " %", x0, y + H - 22, c >= 70 ? VERT : c >= 45 ? ORANGE : Theme.DANGER);
		petit(ms, m.mortelle() ? "Un échec peut tuer." : "Au pire, des blessures.", x0, y + H - 12, m.mortelle() ? ORANGE : T.muted);
	}

	private void rapports(MatrixStack ms, int mx, int my) {
		ListNBT l = d.getList("rapports", 10);
		if (l.isEmpty())
			vide(ms, "Aucune mission terminée pour l'instant.");
		int yy = y + HAUT;
		for (int i = defile; i < l.size(); i++) {
			CompoundNBT r = l.getCompound(i);
			List<String> t = LemopeUI.wrap(font, r.getString("texte"), (W - 32) * 4 / 3);
			ListNBT b = r.getList("butin", 10);
			int h = 13 + t.size() * 8 + 17;
			if (yy + h > y + H - 18)
				break;
			int res = r.getByte("resultat"), c = res >= 2 ? VERT : res == 1 ? ORANGE : Theme.DANGER;
			LemopeUI.rect(ms, x + 10, yy, W - 20, h - 2, 0x18FFFFFF);
			LemopeUI.rect(ms, x + 10, yy, 2, h - 2, c);
			font.drawString(ms, LemopeUI.couper(font, r.getString("titre"), W - 40), x + 16, yy + 2, c);
			for (int k = 0; k < t.size(); k++)
				petit(ms, t.get(k), x + 16, yy + 13 + k * 8, T.text);
			int yb = yy + 13 + t.size() * 8, rep = r.getInt("reputation");
			petit(ms, "Trésor +" + Territoires.montant(r.getInt("argent")) + "   ·   Réputation " + (rep >= 0 ? "+" : "") + rep, x + 16, yb + 5, T.muted);
			for (int k = 0; k < b.size() && k < 7; k++) {
				ItemStack s = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(b.getCompound(k).getString("id"))), b.getCompound(k).getInt("n"));
				int bx = x + 214 + k * 18;
				ms.push();
				itemRenderer.renderItemAndEffectIntoGUI(s, bx, yb - 2);
				itemRenderer.renderItemOverlays(font, s, bx, yb - 2);
				ms.pop();
				if (dans(mx, my, bx, yb - 2, 16, 16)) {
					bulle = new ArrayList<>();
					bulle.add(s.getDisplayName());
				}
			}
			yy += h;
		}
		petit(ms, "Réputation " + d.getInt("reputation") + "   ·   " + "Réussies : " + d.getInt("reussies") + ", ratées : " + d.getInt("ratees") + (l.size() > 3 ? "   ·   Molette pour voir la suite" : ""), x + 14, y + H - 13, T.muted);
	}
}
