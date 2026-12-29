package net.mcreator.lemopemod.village.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Terrain;
import net.mcreator.lemopemod.village.Modele;
import net.mcreator.lemopemod.village.Chantier;
import net.mcreator.lemopemod.village.Bois;
import net.mcreator.lemopemod.village.Batiment;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.GuildeReseau;

import org.lwjgl.opengl.GL11;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * La vue du dessus de la cite : en bas les batiments, a gauche les materiaux, a droite le batiment choisi.
 * Clic : poser. R : tourner. Molette : zoom. Clic droit maintenu : tourner la vue. Touches de marche : se deplacer.
 */
@OnlyIn(Dist.CLIENT)
public class VueScreen extends Screen {
	private static final Theme T = Theme.GUILDE;
	private static final String[] FAMILLES = {"Bois", "Pierre", "Verre", "Laine"};
	private static final ItemStack[] ICONES = {new ItemStack(Items.OAK_LOG), new ItemStack(Items.COBBLESTONE), new ItemStack(Items.GLASS),
			new ItemStack(Items.WHITE_WOOL)};
	/** Les derniers bois choisis servent aux batiments suivants. */
	private static Bois murs = Bois.CHENE, toits = Bois.EPICEA;

	private final Fantome fantome = new Fantome();
	private final List<Chantier> chantiers = new ArrayList<>();
	private BlockPos hotel = BlockPos.ZERO;
	private int rayon = 32, niveau = 1;
	private String nom = "", age = "";
	private int[] stock = new int[Modele.FAMILLES], besoins = new int[Modele.FAMILLES];

	/** Le batiment qu'on est en train de placer, et celui du plan sur lequel on a clique (0 = aucun). */
	private Batiment choix;
	private int choisi;
	private int tour = 2, dy;
	private Chantier essai;
	private String refus;
	private int ecart;
	private BlockPos vise;
	private BlockPos force; // essai visuel : place de la souris
	private String message = "";
	private long finMessage;
	private boolean aTourne;
	private int[][] frontiere;

	public VueScreen() {
		super(new StringTextComponent("Vue du dessus"));
	}

	public static void recevoir(int type, CompoundNBT t) {
		Minecraft mc = Minecraft.getInstance();
		VueScreen v = mc.currentScreen instanceof VueScreen ? (VueScreen) mc.currentScreen : null;
		if (type == GuildeReseau.VUE_MESSAGE) {
			if (v != null) {
				v.message = t.getString("message");
				v.finMessage = System.currentTimeMillis() + 5000;
			}
			return;
		}
		if (v == null) {
			if (!t.getBoolean("ouvre"))
				return;
			v = new VueScreen();
			v.lire(t);
			mc.displayGuiScreen(v);
			VueDuDessus.ouvrir(v.hotel, v.rayon);
		} else
			v.lire(t);
	}

	private void lire(CompoundNBT t) {
		hotel = BlockPos.fromLong(t.getLong("pos"));
		if (rayon != t.getInt("rayon"))
			frontiere = null;
		rayon = t.getInt("rayon");
		niveau = t.getInt("niveau");
		nom = t.getString("nom");
		age = t.getString("age");
		if (t.getIntArray("stock").length == Modele.FAMILLES)
			stock = t.getIntArray("stock");
		if (t.getIntArray("besoins").length == Modele.FAMILLES)
			besoins = t.getIntArray("besoins");
		int avant = chantiers.size();
		boolean finiAvant = choisi() != null && choisi().fini;
		chantiers.clear();
		ListNBT l = t.getList("chantiers", 10);
		for (int i = 0; i < l.size(); i++) {
			Chantier c = Chantier.lire(l.getCompound(i));
			if (c != null)
				chantiers.add(c);
		}
		vise = null; // recalculer la place
		if (minecraft != null && (avant != chantiers.size() || finiAvant != (choisi() != null && choisi().fini)))
			init(minecraft, width, height);
	}

	private Chantier choisi() {
		for (Chantier c : chantiers)
			if (c.id == choisi)
				return c;
		return null;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		VueDuDessus.fermer();
		fantome.vider();
		if (minecraft != null && minecraft.getConnection() != null)
			VillageReseau.demander(VillageReseau.FERMER, new CompoundNBT());
		super.onClose();
	}

	// ---------------------------------------------------------------- places

	private int carte() {
		return Math.min(48, (width - 10) / Batiment.values().length - 2);
	}

	private int carteX(int i) {
		int n = Batiment.values().length, pas = carte() + 2;
		return (width - n * pas + 2) / 2 + i * pas;
	}

	private int carteY() {
		return height - carte() - 6;
	}

	private Batiment carteSous(double mx, double my) {
		if (my < carteY() || my >= carteY() + carte())
			return null;
		for (Batiment b : Batiment.values()) {
			int x = carteX(b.ordinal());
			if (mx >= x && mx < x + carte())
				return b;
		}
		return null;
	}

	private static final int PG = 128, PD = 142, HG = 104;

	private int hauteurDroite() {
		return choix != null ? 122 : 104;
	}

	private boolean surInterface(double mx, double my) {
		return my >= carteY() - 4 || mx < 6 + PG && my < 6 + HG || (choix != null || choisi() != null) && mx >= width - PD - 6 && my < 26 + hauteurDroite()
				|| mx >= width - 70 && my < 24;
	}

	@Override
	protected void init() {
		addButton(new LemopeButton(width - 66, 6, 60, 16, "Quitter", LemopeButton.Style.SECONDAIRE, T, b -> closeScreen()));
		addButton(new LemopeButton(12, HG - 14, PG - 12, 16, "Déposer du sac", LemopeButton.Style.OR, T, b -> VillageReseau.demander(VillageReseau.DEPOSER, new CompoundNBT())));
		int x = width - PD - 6, y = 26;
		if (choix != null) {
			bois(x, y + 34, true);
			bois(x, y + 60, false);
			addButton(new LemopeButton(x + 8, y + 82, 20, 14, "−", LemopeButton.Style.SECONDAIRE, T, b -> hauteur(-1)));
			addButton(new LemopeButton(x + PD - 28, y + 82, 20, 14, "+", LemopeButton.Style.SECONDAIRE, T, b -> hauteur(1)));
			addButton(new LemopeButton(x + 8, y + 101, 60, 14, "Tourner (R)", LemopeButton.Style.SECONDAIRE, T, b -> pivoter()));
			addButton(new LemopeButton(x + PD - 68, y + 101, 60, 14, "Annuler", LemopeButton.Style.SECONDAIRE, T, b -> choisir(null)));
		} else if (choisi() != null) {
			Chantier c = choisi();
			LemopeButton r = new LemopeButton(x + 8, y + 64, PD - 16, 14, "Réparer", LemopeButton.Style.PRINCIPAL, T, b -> agir(VillageReseau.REPARER, c.id));
			r.active = c.fini;
			addButton(r);
			addButton(new LemopeButton(x + 8, y + 82, PD - 16, 14, "Retirer du plan", LemopeButton.Style.DANGER, T, b -> {
				agir(VillageReseau.RETIRER, c.id);
				choisi = 0;
			}));
		}
	}

	private void agir(String quoi, int id) {
		CompoundNBT t = new CompoundNBT();
		t.putInt("id", id);
		VillageReseau.demander(quoi, t);
	}

	private void bois(int x, int y, boolean m) {
		addButton(new LemopeButton(x + 8, y, 16, 14, "<", LemopeButton.Style.SECONDAIRE, T, b -> changerBois(m, -1)));
		addButton(new LemopeButton(x + PD - 24, y, 16, 14, ">", LemopeButton.Style.SECONDAIRE, T, b -> changerBois(m, 1)));
	}

	private void changerBois(boolean m, int pas) {
		Bois[] l = Bois.values();
		if (m)
			murs = l[(murs.ordinal() + pas + l.length) % l.length];
		else
			toits = l[(toits.ordinal() + pas + l.length) % l.length];
		vise = null;
	}

	private void hauteur(int pas) {
		dy = Math.max(-6, Math.min(6, dy + pas));
		vise = null;
	}

	private void pivoter() {
		tour = tour + 1 & 3;
		vise = null;
	}

	// ---------------------------------------------------------------- choisir et poser (publics : l'essai visuel s'en sert)

	public void choisir(Batiment b) {
		choix = b;
		choisi = 0;
		dy = 0;
		essai = null;
		vise = null;
		init(minecraft, width, height);
	}

	public void viser(BlockPos p, int t) {
		force = p;
		tour = t;
		vise = null;
	}

	public void bois(Bois m, Bois t) {
		murs = m;
		toits = t;
		vise = null;
	}

	public void regarder(double x, double z, double distance, float angle, float pente) {
		VueDuDessus.fx = x;
		VueDuDessus.fz = z;
		VueDuDessus.distance = distance;
		VueDuDessus.angle = angle;
		VueDuDessus.pente = pente;
	}

	public boolean poser() {
		if (vise == null && force != null)
			suivre(0, 0); // essai visuel : pas d'image dessinee entre-temps
		if (choix == null || essai == null)
			return false;
		if (refus != null) {
			message = TextFormatting.RED + refus;
			finMessage = System.currentTimeMillis() + 4000;
			return false;
		}
		VillageReseau.demander(VillageReseau.POSER, essai.ecrire());
		if (!hasShiftDown())
			choisir(null);
		return true;
	}

	/** Replace le fantome sous la souris (seulement quand elle change de bloc). */
	private void suivre(int mx, int my) {
		BlockPos p = force != null ? force : surInterface(mx, my) ? null : VueDuDessus.sous(mx, my, width, height);
		if (choix == null) {
			vise = p;
			return;
		}
		if (choix == Batiment.HOTEL_DE_VILLE)
			p = hotel; // sa place est fixe, on choisit seulement son sens
		if (p == null || vise != null && vise.equals(p))
			return;
		vise = p;
		Chantier c = new Chantier(choix, BlockPos.ZERO, tour);
		c.murs = murs;
		c.toits = toits;
		if (choix == Batiment.HOTEL_DE_VILLE) {
			c.coin = Chantier.coinHotel(hotel, tour);
			ecart = Terrain.charge(minecraft.world, c) ? Terrain.niveau(minecraft.world, c)[1] : 0;
		} else {
			c.coin = new BlockPos(p.getX() - c.largeur() / 2, 64, p.getZ() - c.profondeur() / 2);
			if (Terrain.charge(minecraft.world, c)) {
				int[] n = Terrain.niveau(minecraft.world, c);
				c.coin = new BlockPos(c.coin.getX(), n[0] + dy, c.coin.getZ());
				ecart = n[1] + Math.abs(dy);
			}
		}
		essai = c;
		refus = Terrain.refus(minecraft.world, hotel, rayon, niveau, chantiers, c);
	}

	// ---------------------------------------------------------------- souris et clavier

	@Override
	public boolean mouseClicked(double mx, double my, int bouton) {
		aTourne = false;
		if (super.mouseClicked(mx, my, bouton))
			return true;
		if (bouton != 0)
			return true;
		Batiment b = carteSous(mx, my);
		if (b != null) {
			if (b.age > niveau) {
				message = TextFormatting.YELLOW + b.titre + " : se débloque à l'âge « " + Territoires.AGES[b.age - 1] + " ».";
				finMessage = System.currentTimeMillis() + 4000;
			} else
				choisir(b == choix ? null : b);
			return true;
		}
		if (surInterface(mx, my))
			return true;
		if (choix != null) {
			poser();
			return true;
		}
		BlockPos p = VueDuDessus.sous(mx, my, width, height);
		choisi = 0;
		if (p != null)
			for (Chantier c : chantiers)
				if (c.couvre(p.getX(), p.getZ()))
					choisi = c.id;
		init(minecraft, width, height);
		return true;
	}

	@Override
	public boolean mouseDragged(double mx, double my, int bouton, double dx, double dy) {
		if (bouton == 1 || bouton == 2) {
			aTourne = true;
			VueDuDessus.tourner(dx, dy);
			return true;
		}
		return super.mouseDragged(mx, my, bouton, dx, dy);
	}

	@Override
	public boolean mouseReleased(double mx, double my, int bouton) {
		if (bouton == 1 && !aTourne && choix != null) {
			choisir(null); // clic droit court : on repose le plan
			return true;
		}
		return super.mouseReleased(mx, my, bouton);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double pas) {
		if (hasControlDown() && choix != null)
			hauteur(pas > 0 ? 1 : -1);
		else
			VueDuDessus.zoomer(pas);
		return true;
	}

	@Override
	public boolean keyPressed(int touche, int scan, int mod) {
		if (touche == GLFW.GLFW_KEY_ESCAPE && choix != null) {
			choisir(null);
			return true;
		}
		if (touche == GLFW.GLFW_KEY_R && choix != null) {
			pivoter();
			return true;
		}
		if (touche == GLFW.GLFW_KEY_PAGE_UP || touche == GLFW.GLFW_KEY_PAGE_DOWN) {
			hauteur(touche == GLFW.GLFW_KEY_PAGE_UP ? 1 : -1);
			return true;
		}
		if (touche == GLFW.GLFW_KEY_ESCAPE)
			return super.keyPressed(touche, scan, mod);
		return true; // les fleches et Tab ne se promenent pas dans les boutons
	}

	// ---------------------------------------------------------------- dans le monde

	void dessinerMonde(MatrixStack ms, Vector3d cam) {
		if (minecraft == null || minecraft.world == null)
			return;
		if (frontiere == null || minecraft.world.getGameTime() % 100 == 0)
			frontiere = lireFrontiere();
		ms.push();
		ms.translate(-cam.x, -cam.y, -cam.z);
		Matrix4f m = ms.getLast().getMatrix();
		RenderSystem.disableTexture();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableCull();
		RenderSystem.disableAlphaTest();
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.disableFog();
		BufferBuilder b = Tessellator.getInstance().getBuffer();
		b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
		// la frontiere : un ruban dore qui suit le relief
		for (int[] f : frontiere)
			ruban(b, m, f[0], f[1], f[2], f[3], f[4]);
		Tessellator.getInstance().draw();
		// un terrain deja plat : son cadre passe derriere les batiments ; sinon il se voit a travers les bosses
		b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
		cadres(b, m, true);
		Tessellator.getInstance().draw();
		RenderSystem.disableDepthTest();
		b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
		cadres(b, m, false);
		if (choix != null && essai != null) {
			int col = refus != null ? 0xFF4040 : ecart > Terrain.DIFFICILE ? 0xFFA030 : 0x50E070;
			cadre(b, m, essai, col, 255, 50);
			fleche(b, m, essai, col);
		}
		Tessellator.getInstance().draw();
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(true);
		RenderSystem.enableAlphaTest();
		RenderSystem.enableCull();
		RenderSystem.disableBlend();
		RenderSystem.enableTexture();
		ms.pop();
		if (choix != null && essai != null)
			fantome.dessiner(ms, cam, essai, refus == null); // apres son cadre, pour rester devant
	}

	private void cadres(BufferBuilder b, Matrix4f m, boolean plats) {
		for (Chantier c : chantiers) {
			if (plats != (c.fini || c.etape >= c.colonnes()))
				continue;
			boolean vu = c.id == choisi || choix == null && vise != null && c.couvre(vise.getX(), vise.getZ());
			int col = c.fini ? 0x58B4E8 : 0xE8B43C;
			cadre(b, m, c, col, vu ? 230 : 110, choix != null ? 70 : vu ? 40 : 0);
		}
	}

	private int[][] lireFrontiere() {
		List<int[]> l = new ArrayList<>();
		int x0 = hotel.getX() - rayon, x1 = hotel.getX() + rayon + 1, z0 = hotel.getZ() - rayon, z1 = hotel.getZ() + rayon + 1;
		for (int i = 0; i <= 2 * rayon; i++) {
			bout(l, x0 + i, z0, x0 + i + 1, z0);
			bout(l, x0 + i, z1, x0 + i + 1, z1);
			bout(l, x0, z0 + i, x0, z0 + i + 1);
			bout(l, x1, z0 + i, x1, z0 + i + 1);
		}
		return l.toArray(new int[0][]);
	}

	private void bout(List<int[]> l, int xa, int za, int xb, int zb) {
		if (minecraft.world.isBlockLoaded(new BlockPos(xa, 64, za)))
			l.add(new int[]{xa, za, xb, zb, Terrain.sol(minecraft.world, xa, za) + 1});
	}

	private static void ruban(BufferBuilder b, Matrix4f m, int xa, int za, int xb, int zb, int y) {
		point(b, m, xa, y, za, 0xFFD040, 210);
		point(b, m, xb, y, zb, 0xFFD040, 210);
		point(b, m, xb, y + 1.4, zb, 0xFFD040, 40);
		point(b, m, xa, y + 1.4, za, 0xFFD040, 40);
	}

	private static void point(BufferBuilder b, Matrix4f m, double x, double y, double z, int c, int a) {
		b.pos(m, (float) x, (float) y, (float) z).color(c >> 16 & 255, c >> 8 & 255, c & 255, a).endVertex();
	}

	private static void plat(BufferBuilder b, Matrix4f m, double x0, double z0, double x1, double z1, double y, int c, int a) {
		point(b, m, x0, y, z0, c, a);
		point(b, m, x0, y, z1, c, a);
		point(b, m, x1, y, z1, c, a);
		point(b, m, x1, y, z0, c, a);
	}

	private static void cadre(BufferBuilder b, Matrix4f m, Chantier c, int col, int bord, int fond) {
		double x0 = c.coin.getX(), z0 = c.coin.getZ(), x1 = x0 + c.largeur(), z1 = z0 + c.profondeur(), y = c.coin.getY() + 1.05, e = 0.22;
		plat(b, m, x0, z0, x1, z0 + e, y, col, bord);
		plat(b, m, x0, z1 - e, x1, z1, y, col, bord);
		plat(b, m, x0, z0 + e, x0 + e, z1 - e, y, col, bord);
		plat(b, m, x1 - e, z0 + e, x1, z1 - e, y, col, bord);
		if (fond > 0)
			plat(b, m, x0 + e, z0 + e, x1 - e, z1 - e, y, col, fond);
	}

	/** Une fleche au sol, du cote de la porte. */
	private static void fleche(BufferBuilder b, Matrix4f m, Chantier c, int col) {
		BlockPos d = c.devant();
		double cx = c.coin.getX() + c.largeur() / 2.0, cz = c.coin.getZ() + c.profondeur() / 2.0, y = c.coin.getY() + 1.06;
		int vx = c.tour == 1 ? 1 : c.tour == 3 ? -1 : 0, vz = c.tour == 0 ? -1 : c.tour == 2 ? 1 : 0;
		double bx = vx != 0 ? d.getX() + 0.5 : cx, bz = vz != 0 ? d.getZ() + 0.5 : cz;
		point(b, m, bx - vz * 1.6, y, bz + vx * 1.6, col, 255);
		point(b, m, bx + vz * 1.6, y, bz - vx * 1.6, col, 255);
		point(b, m, bx + vx * 2.2, y, bz + vz * 2.2, col, 255);
		point(b, m, bx + vx * 2.2, y, bz + vz * 2.2, col, 255);
	}

	// ---------------------------------------------------------------- l'interface

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		suivre(mx, my);
		etiquettes(ms);
		panneauGauche(ms);
		if (choix != null)
			panneauChoix(ms);
		else if (choisi() != null)
			panneauBatiment(ms, choisi());
		cartes(ms, mx, my);
		String aide = choix != null ? "Clic : poser   Maj+clic : en poser plusieurs   R : tourner   Ctrl+molette : hauteur   Clic droit : annuler"
				: "Clique sur un bâtiment pour le choisir   Molette : zoom   Clic droit maintenu : tourner la vue";
		LemopeUI.smallCentered(ms, font, aide, width / 2, carteY() - 12, 0xFFFFFFFF);
		if (System.currentTimeMillis() < finMessage) {
			int l = font.getStringWidth(message) / 2 + 8;
			LemopeUI.rect(ms, width / 2 - l, carteY() - 34, l * 2, 16, 0xC0101820);
			font.drawStringWithShadow(ms, message, width / 2F - l + 8, carteY() - 30, 0xFFFFFFFF);
		} else if (choix != null && refus != null) {
			int l = font.getStringWidth(refus) / 2 + 8;
			LemopeUI.rect(ms, width / 2 - l, carteY() - 34, l * 2, 16, 0xC0101820);
			font.drawStringWithShadow(ms, refus, width / 2F - l + 8, carteY() - 30, Theme.DANGER);
		}
		super.render(ms, mx, my, pt);
		Batiment b = carteSous(mx, my);
		if (b != null)
			infobulle(ms, b);
	}

	/** Le nom et l'avancement au-dessus de chaque batiment. */
	private void etiquettes(MatrixStack ms) {
		for (Chantier c : chantiers) {
			Modele m = Modele.de(c.bat);
			double[] e = VueDuDessus.ecran(c.coin.getX() + c.largeur() / 2.0, c.coin.getY() + (c.fini && m != null ? m.sy + 1 : 3), c.coin.getZ() + c.profondeur() / 2.0,
					width, height);
			if (e == null || e[0] < -40 || e[0] > width + 40 || e[1] < 0 || e[1] > carteY() - 24 || surInterface(e[0] - 20, e[1] - 10))
				continue;
			int x = (int) e[0], y = (int) e[1], l = Math.max(34, font.getStringWidth(c.bat.titre) * 3 / 4 + 6);
			LemopeUI.rect(ms, x - l / 2 - 1, y - 9, l + 2, c.fini ? 8 : 13, 0xB0101820);
			LemopeUI.smallCentered(ms, font, c.bat.titre, x, y - 7, c.fini ? 0xFFBFE4FF : Theme.OR_CLAIR);
			if (!c.fini) {
				double part = c.etape / (double) Math.max(1, c.total());
				LemopeUI.rect(ms, x - l / 2 + 1, y, l - 2, 2, 0xFF2A3038);
				LemopeUI.rect(ms, x - l / 2 + 1, y, (int) ((l - 2) * part), 2, Theme.OR);
			}
		}
	}

	private void panneau(MatrixStack ms, int x, int y, int l, int h) {
		LemopeUI.rect(ms, x, y, l, h, 0xF0101A26);
		LemopeUI.outline(ms, x, y, l, h, T.frame);
	}

	/** Un compte en demi-unites, ecrit en objets : des buches pour le bois, des blocs pour le reste. */
	private static String compte(int famille, int demi) {
		int n = famille == Modele.BOIS ? MathHelper.ceil(demi / 8F) : MathHelper.ceil(demi / 2F);
		return n + (famille == Modele.BOIS ? n > 1 ? " bûches" : " bûche" : "");
	}

	private void panneauGauche(MatrixStack ms) {
		panneau(ms, 6, 6, PG, HG);
		font.drawStringWithShadow(ms, LemopeUI.couper(font, nom, PG - 12), 12, 11, Theme.OR_CLAIR);
		LemopeUI.small(ms, font, "Âge : " + age + "   (" + (2 * rayon + 1) + " × " + (2 * rayon + 1) + ")", 12, 22, T.muted);
		boolean travail = false;
		for (Chantier c : chantiers)
			travail |= !c.fini;
		for (int f = 0; f < Modele.FAMILLES; f++) {
			int y = 30 + f * 14;
			minecraft.getItemRenderer().renderItemAndEffectIntoGUI(ICONES[f], 10, y);
			LemopeUI.small(ms, font, FAMILLES[f] + " : " + compte(f, stock[f]), 29, y + 2, T.text);
			if (besoins[f] > 0)
				LemopeUI.small(ms, font, "manque " + compte(f, besoins[f]), 29, y + 9, 0xFFFFA050);
			else if (travail)
				LemopeUI.small(ms, font, "assez", 29, y + 9, 0xFF70D080);
		}
	}

	private void panneauChoix(MatrixStack ms) {
		int x = width - PD - 6, y = 26;
		panneau(ms, x, y, PD, hauteurDroite());
		font.drawStringWithShadow(ms, choix.titre, x + 8, y + 6, Theme.OR_CLAIR);
		boolean dur = ecart > Terrain.DIFFICILE;
		String etat = refus != null ? "Impossible ici" : dur ? "Terrain difficile (" + ecart + " blocs)" : "Bonne place";
		LemopeUI.small(ms, font, etat, x + 8, y + 17, refus != null ? Theme.DANGER : dur ? 0xFFFFA050 : 0xFF70D080);
		LemopeUI.smallCentered(ms, font, "Bois des murs", x + PD / 2, y + 27, T.muted);
		LemopeUI.textCentered(ms, font, murs.nom, x + PD / 2, y + 37, T.text);
		LemopeUI.smallCentered(ms, font, "Bois du toit", x + PD / 2, y + 53, T.muted);
		LemopeUI.textCentered(ms, font, toits.nom, x + PD / 2, y + 63, T.text);
		LemopeUI.textCentered(ms, font, choix == Batiment.HOTEL_DE_VILLE ? "Hauteur fixe" : "Hauteur " + (dy > 0 ? "+" : "") + dy, x + PD / 2, y + 85, T.text);
	}

	private void panneauBatiment(MatrixStack ms, Chantier c) {
		int x = width - PD - 6, y = 26;
		panneau(ms, x, y, PD, hauteurDroite());
		font.drawStringWithShadow(ms, c.bat.titre, x + 8, y + 6, Theme.OR_CLAIR);
		if (c.fini) {
			LemopeUI.small(ms, font, "Terminé, niveau 1", x + 8, y + 18, 0xFF70D080);
			int ty = y + 28;
			for (String s : LemopeUI.wrap(font, c.bat.description, (PD - 16) * 2 - 20)) {
				LemopeUI.small(ms, font, s, x + 8, ty, T.muted);
				ty += 7;
			}
		} else {
			LemopeUI.small(ms, font, c.etape == 0 ? "En attente" : c.etape < c.colonnes() ? "Le terrain est aplani..." : "En construction : " + 100 * c.etape / c.total() + " %", x + 8,
					y + 18, T.text);
			LemopeUI.small(ms, font, "Reste à fournir pour ce bâtiment :", x + 8, y + 27, T.muted);
			LemopeUI.small(ms, font, liste(c.reste(), 0), x + 8, y + 36, T.text);
			LemopeUI.small(ms, font, liste(c.reste(), 2), x + 8, y + 45, T.text);
		}
	}

	private static String liste(int[] n, int debut) {
		StringBuilder s = new StringBuilder();
		for (int f = debut; f < debut + 2; f++)
			s.append(s.length() > 0 ? "   " : "").append(FAMILLES[f]).append(" : ").append(compte(f, n[f]));
		return s.toString();
	}

	private void cartes(MatrixStack ms, int mx, int my) {
		int c = carte(), y = carteY();
		LemopeUI.rect(ms, carteX(0) - 4, y - 4, carteX(Batiment.values().length - 1) + c + 8 - carteX(0), c + 8, 0xC0101A26);
		for (Batiment b : Batiment.values()) {
			int x = carteX(b.ordinal());
			boolean ferme = b.age > niveau, fait = false;
			for (Chantier ch : chantiers)
				fait |= b.max == 1 && ch.bat == b;
			boolean vise = b == carteSous(mx, my);
			LemopeUI.rect(ms, x, y, c, c, b == choix ? 0xFF3A4A2A : vise ? 0xFF2A3A4E : T.slotBg);
			LemopeUI.outline(ms, x, y, c, c, b == choix ? Theme.OR : vise ? T.accent : T.slotEdge);
			minecraft.getTextureManager().bindTexture(new ResourceLocation("lemopemodv2", "textures/screens/village/" + b.id + ".png"));
			RenderSystem.enableBlend();
			RenderSystem.defaultBlendFunc();
			float l = ferme || fait ? 0.35F : 1F;
			RenderSystem.color4f(l, l, l, 1F);
			blit(ms, x + 2, y + 2, c - 4, c - 4, 0F, 0F, 96, 96, 96, 96);
			RenderSystem.color4f(1F, 1F, 1F, 1F);
			if (ferme)
				LemopeUI.smallCentered(ms, font, Territoires.AGES[b.age - 1], x + c / 2, y + c - 8, 0xFFFFA050);
			else if (fait)
				LemopeUI.smallCentered(ms, font, "posé", x + c / 2, y + c - 8, 0xFFBFE4FF);
		}
	}

	private void infobulle(MatrixStack ms, Batiment b) {
		List<String> l = LemopeUI.wrap(font, b.description, 300);
		int w = 166, h = 46 + l.size() * 8, x = MathHelper.clamp(carteX(b.ordinal()) + carte() / 2 - w / 2, 4, width - w - 4), y = carteY() - h - 6;
		ms.push();
		ms.translate(0, 0, 300);
		LemopeUI.rect(ms, x, y, w, h, 0xF0101A26);
		LemopeUI.outline(ms, x, y, w, h, T.frame);
		font.drawStringWithShadow(ms, b.titre, x + 7, y + 6, Theme.OR_CLAIR);
		int ty = y + 18;
		for (String s : l) {
			LemopeUI.small(ms, font, s, x + 7, ty, T.text);
			ty += 8;
		}
		LemopeUI.small(ms, font, "Terrain : " + b.tx + " × " + b.tz + (b.max == 1 ? "   Un seul par cité" : "") + (b.age > niveau ? "   Âge : " + Territoires.AGES[b.age - 1] : ""),
				x + 7, ty, T.muted);
		Modele m = Modele.de(b);
		if (m != null) {
			LemopeUI.small(ms, font, liste(m.restes[0], 0), x + 7, ty + 9, T.muted);
			LemopeUI.small(ms, font, liste(m.restes[0], 2), x + 7, ty + 17, T.muted);
		}
		ms.pop();
	}
}
