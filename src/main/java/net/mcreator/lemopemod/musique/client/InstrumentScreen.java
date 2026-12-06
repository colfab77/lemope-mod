package net.mcreator.lemopemod.musique.client;

import org.lwjgl.opengl.GL11;
import org.lwjgl.glfw.GLFW;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Util;
import net.minecraft.util.SoundCategory;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.musique.Musique;
import net.mcreator.lemopemod.musique.Instruments;
import net.mcreator.lemopemod.musique.Instrument;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.HashSet;
import java.util.HashMap;
import java.util.ArrayList;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * L'interface pour jouer d'un instrument : une carapace de tortue vue de dessus.
 * Chaque écaille est une note (clic ou touche). À droite, le carnet des chants :
 * les notes déjà jouées d'un chant s'allument au fur et à mesure.
 */
@OnlyIn(Dist.CLIENT)
public class InstrumentScreen extends Screen {
	private static final Theme T = Theme.TORTUES;
	/** Fin de repos de chaque chant (en ms), gardée quand on ferme l'interface. */
	private static final Map<String, Long> REPOS = new HashMap<>();

	private final Instrument in;
	private final BlockPos pos;

	// mise en page (calculée dans init)
	private int cx, cy, panelX, panelY, panelW, panelH;
	private float r, ecart, carapace;
	private final float[][] centres;

	// animation
	private final long[] frappe;
	private final List<long[]> ondes = new ArrayList<>(); // {note, début}
	private final Set<Integer> tenues = new HashSet<>();
	private final List<long[]> partition = new ArrayList<>(); // {note, aigu, moment}
	private String banniere;
	private int banniereCouleur;
	private long banniereDebut;

	// suite en cours (même règle que le serveur)
	private final int[] hist = new int[16];
	private int n;
	private long derniere;

	public InstrumentScreen(Instrument in, BlockPos pos) {
		super(new StringTextComponent(in.nom));
		this.in = in;
		this.pos = pos;
		this.centres = new float[in.notes.size()][2];
		this.frappe = new long[in.notes.size()];
	}

	public static void ouvrir(int id, BlockPos pos) {
		Instrument in = Instruments.get(id);
		if (in != null)
			Minecraft.getInstance().displayGuiScreen(new InstrumentScreen(in, pos));
	}

	/** Réponse du serveur après un chant complet. */
	public static void retour(int id, int chant, int resteTicks) {
		Instrument in = Instruments.get(id);
		if (in == null || chant < 0 || chant >= in.chants.size())
			return;
		Instrument.Chant c = in.chants.get(chant);
		long now = Util.milliTime();
		boolean reussi = resteTicks == 0;
		REPOS.put(id + ":" + chant, now + (reussi ? c.recharge : resteTicks) * 50L);
		if (Minecraft.getInstance().currentScreen instanceof InstrumentScreen) {
			InstrumentScreen s = (InstrumentScreen) Minecraft.getInstance().currentScreen;
			if (s.in.id == id) {
				s.banniere = reussi ? "✦ " + c.nom + " ✦" : c.nom + " se repose encore (" + (resteTicks + 19) / 20 + " s)";
				s.banniereCouleur = reussi ? Theme.OR_CLAIR : 0xFFB0B0B0;
				s.banniereDebut = now;
				if (reussi)
					for (int i = 0; i < s.frappe.length; i++)
						s.frappe[i] = now + i * 40L;
			}
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		r = Math.max(15, Math.min(26, height / 11f));
		ecart = (float) (Math.sqrt(3) * r + 3);
		carapace = ecart + r * 1.25f + 10;
		panelW = 176;
		panelH = 26 + in.chants.size() * 28;
		int total = (int) (carapace * 2) + 18 + panelW;
		cx = Math.max((int) carapace + 4, (width - total) / 2 + (int) carapace);
		cy = height / 2 + 6;
		panelX = (int) (cx + carapace + 18);
		panelY = Math.max(18, cy - panelH / 2);
		// note 0 au centre, les autres en couronne (gauche, haut-gauche, haut-droite, droite, bas-droite, bas-gauche)
		centres[0][0] = cx;
		centres[0][1] = cy;
		for (int i = 1; i < centres.length; i++) {
			double a = Math.toRadians(180 + 60 * (i - 1));
			centres[i][0] = (float) (cx + Math.cos(a) * ecart);
			centres[i][1] = (float) (cy + Math.sin(a) * ecart);
		}
	}

	@Override
	public void tick() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.world == null || mc.player.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 8 * 8
				|| !in.bloc.test(mc.world.getBlockState(pos)))
			closeScreen();
	}

	// ---------------------------------------------------------------- jeu

	private void jouer(int note, boolean aigu) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.world == null)
			return;
		long now = Util.milliTime();
		Instrument.Note n0 = in.notes.get(note);
		float hauteur = aigu ? Math.min(2f, n0.hauteur * 1.5f) : n0.hauteur;
		mc.world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, n0.son, SoundCategory.RECORDS, 1f, hauteur, false);
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Musique.Jouer(in.id, note, aigu, pos));

		frappe[note] = now;
		ondes.add(new long[]{note, now});
		partition.add(new long[]{note, aigu ? 1 : 0, now});
		if (partition.size() > 14)
			partition.remove(0);

		if (now - derniere > Musique.PAUSE_MAX * 50L)
			n = 0;
		derniere = now;
		if (n == hist.length) {
			System.arraycopy(hist, 1, hist, 0, hist.length - 1);
			n--;
		}
		hist[n++] = note;
		for (Instrument.Chant c : in.chants)
			if (c.progression(hist, n) == c.suite.length) {
				n = 0;
				break;
			}
	}

	private int noteDeTouche(int code) {
		for (int i = 0; i < in.notes.size(); i++)
			if (in.notes.get(i).codeTouche == code || code == GLFW.GLFW_KEY_1 + i)
				return i;
		return code == GLFW.GLFW_KEY_SPACE ? 0 : -1;
	}

	@Override
	public boolean keyPressed(int code, int scan, int mods) {
		int note = noteDeTouche(code);
		if (note >= 0) {
			if (tenues.add(code)) // pas de répétition quand on garde la touche enfoncée
				jouer(note, hasShiftDown());
			return true;
		}
		return super.keyPressed(code, scan, mods);
	}

	@Override
	public boolean keyReleased(int code, int scan, int mods) {
		tenues.remove(code);
		return super.keyReleased(code, scan, mods);
	}

	@Override
	public boolean mouseClicked(double mx, double my, int bouton) {
		for (int i = 0; i < centres.length; i++) {
			double dx = mx - centres[i][0], dy = my - centres[i][1];
			if (dx * dx + dy * dy <= r * r * 0.9) {
				jouer(i, bouton == 1 || hasShiftDown());
				return true;
			}
		}
		return super.mouseClicked(mx, my, bouton);
	}

	// ---------------------------------------------------------------- dessin

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		long now = Util.milliTime();
		fillGradient(ms, 0, 0, width, height, 0x90000000, 0xB0000000);

		RenderSystem.disableTexture();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableCull();
		Matrix4f m = ms.getLast().getMatrix();

		// la carapace : grand hexagone à plat, bord bronze, fond de jade
		hex(m, cx, cy + 3, carapace + 3, 0, 0x70000000);
		hex(m, cx, cy, carapace + 2, 0, 0xFF000000);
		hex(m, cx, cy, carapace, 0, 0xFF8A6A3A);
		hex(m, cx, cy, carapace - 3, 0, 0xFF5A4422);
		hex(m, cx, cy, carapace - 6, 0, T.frameDark);
		hex(m, cx, cy, carapace - 12, 0, 0xFF153A2E);
		// sillons entre les écailles
		for (int i = 1; i < centres.length; i++)
			ligne(m, cx, cy, centres[i][0], centres[i][1], 3, 0xFF0C2219);

		// ondes de frappe
		ondes.removeIf(o -> now - o[1] > 550);
		for (long[] o : ondes) {
			float f = (now - o[1]) / 550f;
			int note = (int) o[0];
			float rr = r * (1 + f * 1.4f);
			anneau(m, centres[note][0], centres[note][1], rr, rr + 2.5f, alpha(in.notes.get(note).couleur, (int) (200 * (1 - f))));
		}

		// les écailles
		for (int i = 0; i < centres.length; i++) {
			Instrument.Note n0 = in.notes.get(i);
			float f = Math.max(0, 1 - (now - frappe[i]) / 260f);
			if (now < frappe[i])
				f = 0;
			boolean enfoncee = tenues.contains(n0.codeTouche) || tenues.contains(GLFW.GLFW_KEY_1 + i)
					|| (i == 0 && tenues.contains(GLFW.GLFW_KEY_SPACE));
			float x = centres[i][0], y = centres[i][1] + (enfoncee ? 1 : 0);
			float rr = r * (1 + 0.08f * f) * (i == 0 ? 1.08f : 1f);
			hex(m, x, y, rr + 1.5f, 30, 0xFF000000);
			hex(m, x, y, rr, 30, mix(fonce(n0.couleur, 0.45f), 0xFFFFFFFF, f * 0.3f));
			hex(m, x, y - 1, rr - 3, 30, mix(fonce(n0.couleur, enfoncee ? 0.7f : 0.85f), 0xFFFFFFFF, f * 0.55f));
			hex(m, x, y - 2, rr - 8, 30, mix(n0.couleur, 0xFFFFFFFF, 0.12f + f * 0.6f));
		}

		// partition (dernières notes) au-dessus de la carapace
		int py = (int) (cy - carapace - 20);
		int nb = partition.size();
		for (int k = 0; k < nb; k++) {
			long[] p = partition.get(k);
			float age = (now - p[2]) / 4000f;
			int a = (int) (255 * Math.max(0.15f, 1 - age));
			float x = cx + (k - (nb - 1) / 2f) * 17;
			hex(m, x, py, 7.5f, 30, alpha(0xFF000000, a));
			hex(m, x, py, 6.5f, 30, alpha(in.notes.get((int) p[0]).couleur, a));
		}

		// carnet des chants
		RenderSystem.enableTexture();
		LemopeUI.panel(ms, panelX, panelY, panelW, panelH, T);
		LemopeUI.titlePlate(ms, font, panelX + panelW / 2, panelY - 6, "Carnet des chants", T);
		RenderSystem.disableTexture();
		RenderSystem.enableBlend();
		int survol = -1;
		for (int c = 0; c < in.chants.size(); c++) {
			Instrument.Chant ch = in.chants.get(c);
			int ry = panelY + 14 + c * 28;
			if (mx >= panelX + 6 && mx < panelX + panelW - 6 && my >= ry && my < ry + 26)
				survol = c;
			int prog = ch.progression(hist, now - derniere > Musique.PAUSE_MAX * 50L ? 0 : n);
			for (int k = 0; k < ch.suite.length; k++) {
				int col = in.notes.get(ch.suite[k]).couleur;
				float gx = panelX + 14 + k * 15, gy = ry + 17;
				hex(m, gx, gy, 6.5f, 30, k < prog ? Theme.OR_CLAIR : 0xFF000000);
				hex(m, gx, gy, 5.5f, 30, k < prog ? col : alpha(fonce(col, 0.8f), 0x90));
			}
		}
		RenderSystem.enableCull();
		RenderSystem.enableTexture();

		// textes des écailles
		for (int i = 0; i < centres.length; i++) {
			Instrument.Note n0 = in.notes.get(i);
			float x = centres[i][0], y = centres[i][1];
			String t = "§l" + n0.touche;
			font.drawStringWithShadow(ms, t, x - font.getStringWidth(t) / 2f, y - 8, 0xFFFFFFFF);
			LemopeUI.smallCentered(ms, font, n0.nom, (int) x, (int) y + 3, 0xFFF5ECD2);
		}
		// lettres de la partition
		for (int k = 0; k < nb; k++) {
			long[] p = partition.get(k);
			float age = (now - p[2]) / 4000f;
			if (age < 0.85f) {
				String t = in.notes.get((int) p[0]).touche + (p[1] == 1 ? "'" : "");
				LemopeUI.smallCentered(ms, font, t, (int) (cx + (k - (nb - 1) / 2f) * 17), py - 3, 0xFFFFFFFF);
			}
		}
		LemopeUI.textCentered(ms, font, "§l" + in.nom, cx, (int) (cy - carapace - 40), Theme.OR_CLAIR);

		// noms et repos des chants
		for (int c = 0; c < in.chants.size(); c++) {
			Instrument.Chant ch = in.chants.get(c);
			int ry = panelY + 14 + c * 28;
			int prog = ch.progression(hist, now - derniere > Musique.PAUSE_MAX * 50L ? 0 : n);
			font.drawString(ms, ch.nom, panelX + 9, ry + 2, prog > 0 ? 0xFFC4553A : T.text);
			for (int k = 0; k < ch.suite.length; k++)
				LemopeUI.smallCentered(ms, font, in.notes.get(ch.suite[k]).touche, panelX + 14 + k * 15, ry + 14, k < prog ? 0xFFFFFFFF : 0xFFE0D6B8);
			Long fin = REPOS.get(in.id + ":" + c);
			if (fin != null && fin > now)
				LemopeUI.textRight(ms, font, "⌛" + (fin - now + 999) / 1000 + "s", panelX + panelW - 9, ry + 13, T.muted);
		}

		// bannière d'un chant réussi
		if (banniere != null) {
			float age = (now - banniereDebut) / 2600f;
			if (age < 1) {
				int a = (int) (255 * Math.min(1, (1 - age) * 3));
				ms.push();
				ms.translate(cx, cy + carapace + 10, 0);
				ms.scale(1.4f, 1.4f, 1);
				font.drawStringWithShadow(ms, banniere, -font.getStringWidth(banniere) / 2f, 0, alpha(banniereCouleur, Math.max(8, a)));
				ms.pop();
			}
		}

		String aide = "Clique sur les écailles ou tape les lettres (ou 1 à 7)  ·  Maj ou clic droit : note aiguë  ·  Échap : ranger";
		if (font.getStringWidth(aide) * 0.75f > width - 8)
			aide = "Lettres ou 1-7 · Maj : aigu · Échap";
		LemopeUI.smallCentered(ms, font, aide, width / 2, height - 11, 0xFFBFB59A);

		if (survol >= 0)
			renderTooltip(ms, new StringTextComponent(in.chants.get(survol).effet), mx, my);
		super.render(ms, mx, my, pt);
	}

	// ---------------------------------------------------------------- formes

	/** Hexagone plein ; rot = 0 : pointes à gauche et à droite, rot = 30 : pointes en haut et en bas. */
	private static void hex(Matrix4f m, float x, float y, float r, float rot, int col) {
		BufferBuilder b = Tessellator.getInstance().getBuffer();
		b.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
		int a = col >>> 24, rr = col >> 16 & 255, g = col >> 8 & 255, bb = col & 255;
		for (int k = 0; k < 6; k++) {
			double a0 = Math.toRadians(rot + 60 * k), a1 = Math.toRadians(rot + 60 * (k + 1));
			b.pos(m, x, y, 0).color(rr, g, bb, a).endVertex();
			b.pos(m, x + (float) Math.cos(a0) * r, y + (float) Math.sin(a0) * r, 0).color(rr, g, bb, a).endVertex();
			b.pos(m, x + (float) Math.cos(a1) * r, y + (float) Math.sin(a1) * r, 0).color(rr, g, bb, a).endVertex();
		}
		Tessellator.getInstance().draw();
	}

	/** Contour d'hexagone (pointes en haut) entre deux rayons. */
	private static void anneau(Matrix4f m, float x, float y, float r0, float r1, int col) {
		BufferBuilder b = Tessellator.getInstance().getBuffer();
		b.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
		int a = col >>> 24, rr = col >> 16 & 255, g = col >> 8 & 255, bb = col & 255;
		for (int k = 0; k < 6; k++) {
			double a0 = Math.toRadians(30 + 60 * k), a1 = Math.toRadians(30 + 60 * (k + 1));
			float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
			b.pos(m, x + c0 * r0, y + s0 * r0, 0).color(rr, g, bb, a).endVertex();
			b.pos(m, x + c0 * r1, y + s0 * r1, 0).color(rr, g, bb, a).endVertex();
			b.pos(m, x + c1 * r1, y + s1 * r1, 0).color(rr, g, bb, a).endVertex();
			b.pos(m, x + c0 * r0, y + s0 * r0, 0).color(rr, g, bb, a).endVertex();
			b.pos(m, x + c1 * r1, y + s1 * r1, 0).color(rr, g, bb, a).endVertex();
			b.pos(m, x + c1 * r0, y + s1 * r0, 0).color(rr, g, bb, a).endVertex();
		}
		Tessellator.getInstance().draw();
	}

	private static void ligne(Matrix4f m, float x0, float y0, float x1, float y1, float e, int col) {
		float dx = x1 - x0, dy = y1 - y0, l = (float) Math.sqrt(dx * dx + dy * dy);
		float nx = -dy / l * e / 2, ny = dx / l * e / 2;
		BufferBuilder b = Tessellator.getInstance().getBuffer();
		b.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
		int a = col >>> 24, rr = col >> 16 & 255, g = col >> 8 & 255, bb = col & 255;
		b.pos(m, x0 + nx, y0 + ny, 0).color(rr, g, bb, a).endVertex();
		b.pos(m, x1 + nx, y1 + ny, 0).color(rr, g, bb, a).endVertex();
		b.pos(m, x1 - nx, y1 - ny, 0).color(rr, g, bb, a).endVertex();
		b.pos(m, x0 + nx, y0 + ny, 0).color(rr, g, bb, a).endVertex();
		b.pos(m, x1 - nx, y1 - ny, 0).color(rr, g, bb, a).endVertex();
		b.pos(m, x0 - nx, y0 - ny, 0).color(rr, g, bb, a).endVertex();
		Tessellator.getInstance().draw();
	}

	private static int alpha(int col, int a) {
		return (Math.max(0, Math.min(255, a)) << 24) | (col & 0xFFFFFF);
	}

	private static int fonce(int col, float f) {
		int r = (int) ((col >> 16 & 255) * f), g = (int) ((col >> 8 & 255) * f), b = (int) ((col & 255) * f);
		return (col & 0xFF000000) | r << 16 | g << 8 | b;
	}

	private static int mix(int c0, int c1, float t) {
		t = Math.max(0, Math.min(1, t));
		int r = (int) ((c0 >> 16 & 255) * (1 - t) + (c1 >> 16 & 255) * t);
		int g = (int) ((c0 >> 8 & 255) * (1 - t) + (c1 >> 8 & 255) * t);
		int b = (int) ((c0 & 255) * (1 - t) + (c1 & 255) * t);
		return (c0 & 0xFF000000) | r << 16 | g << 8 | b;
	}
}
