package net.mcreator.lemopemod.quete.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.audio.SimpleSound;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.quete.QuetesServeur;
import net.mcreator.lemopemod.quete.QuetesReseau;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * La boite de dialogue d'un PNJ, facon RPG : portrait du mob a gauche, texte qui s'ecrit,
 * puis le contrat de la quete (objectifs et recompenses) avec les boutons Accepter / Rendre.
 */
@OnlyIn(Dist.CLIENT)
public class DialogueScreen extends Screen {
	private static final int H = 112;
	private final CompoundNBT d;
	private final Theme t;
	private final int mode, entite;
	private final String queteId, nom;
	private final List<String> lignes = new ArrayList<>();
	private int ligne = 0;
	private long debutLigne;
	private int x, y, w;

	public DialogueScreen(CompoundNBT d) {
		super(new StringTextComponent("Dialogue"));
		this.d = d;
		this.t = QuetesClient.theme(d.getString("faction"));
		this.mode = d.getInt("mode");
		this.entite = d.getInt("entite");
		this.queteId = d.getString("id");
		ListNBT l = d.getList("lignes", 8);
		for (int i = 0; i < l.size(); i++)
			lignes.add(l.getString(i));
		if (lignes.isEmpty())
			lignes.add("...");
		String n = QuetesClient.nomPnj(d);
		Entity e = net.minecraft.client.Minecraft.getInstance().world == null ? null
				: net.minecraft.client.Minecraft.getInstance().world.getEntityByID(entite);
		if (n.isEmpty() && e != null)
			n = e.getDisplayName().getString();
		this.nom = n.isEmpty() ? "???" : n;
		this.debutLigne = System.currentTimeMillis();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private boolean derniere() {
		return ligne >= lignes.size() - 1;
	}

	private boolean contrat() {
		return derniere() && !queteId.isEmpty() && (mode == QuetesServeur.OFFRE || mode == QuetesServeur.RENDU);
	}

	@Override
	protected void init() {
		w = Math.min(340, width - 20);
		x = (width - w) / 2;
		y = height - H - 14;
		int by = y + H - 26;
		int bx = x + w - 12;
		guilde(by);
		if (!derniere()) {
			addButton(new LemopeButton(bx - 70, by, 70, 18, "Suite ▸", LemopeButton.Style.PRINCIPAL, t, b -> avancer()));
		} else if (mode == QuetesServeur.OFFRE && !queteId.isEmpty()) {
			addButton(new LemopeButton(bx - 80, by, 80, 18, "Accepter", LemopeButton.Style.OR, t, b -> envoyer(QuetesReseau.ACCEPTER)));
			addButton(new LemopeButton(bx - 150, by, 64, 18, "Plus tard", LemopeButton.Style.SECONDAIRE, t, b -> closeScreen()));
		} else if (mode == QuetesServeur.RENDU && !queteId.isEmpty()) {
			addButton(new LemopeButton(bx - 100, by, 100, 18, "Rendre la quête", LemopeButton.Style.OR, t, b -> envoyer(QuetesReseau.RENDRE)));
			addButton(new LemopeButton(bx - 170, by, 64, 18, "Plus tard", LemopeButton.Style.SECONDAIRE, t, b -> closeScreen()));
		} else {
			addButton(new LemopeButton(bx - 70, by, 70, 18, "Au revoir", LemopeButton.Style.SECONDAIRE, t, b -> closeScreen()));
		}
	}

	/** Chez l'hotesse : « Autre quete », et les missions quand c'est Veloria. */
	private void guilde(int by) {
		int gx = x + 90;
		if (!derniere() || !d.getBoolean("guilde") || mode == QuetesServeur.RENDU)
			return;
		addButton(new LemopeButton(gx, by, 60, 18, "Autre quête", LemopeButton.Style.SECONDAIRE, t, b -> envoyer(QuetesReseau.AUTRE)));
		Entity e = minecraft == null || minecraft.world == null ? null : minecraft.world.getEntityByID(entite);
		if (e instanceof net.mcreator.lemopemod.guilde.VeloriaEntity && mode != QuetesServeur.OFFRE)
			addButton(new LemopeButton(gx + 64, by, 60, 18, "Missions", LemopeButton.Style.PRINCIPAL, t, b -> envoyer(QuetesReseau.MISSIONS)));
	}

	private void envoyer(int action) {
		QuetesReseau.action(queteId, action, entite);
		if (minecraft != null)
			minecraft.getSoundHandler().play(SimpleSound.master(SoundEvents.UI_BUTTON_CLICK, 1f));
		closeScreen();
	}

	private int visibles() {
		return (int) ((System.currentTimeMillis() - debutLigne) / 16);
	}

	private void avancer() {
		String l = lignes.get(ligne);
		if (visibles() < l.length()) {
			debutLigne = 0; // tout afficher d'un coup
			return;
		}
		if (!derniere()) {
			ligne++;
			debutLigne = System.currentTimeMillis();
			init(minecraft, width, height);
		}
	}

	@Override
	public boolean keyPressed(int key, int scan, int mods) {
		if (key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
			if (!derniere() || visibles() < lignes.get(ligne).length()) {
				avancer();
				return true;
			}
		}
		return super.keyPressed(key, scan, mods);
	}

	@Override
	public boolean mouseClicked(double mx, double my, int button) {
		if (super.mouseClicked(mx, my, button))
			return true;
		if (mx >= x && my >= y && mx < x + w && my < y + H) {
			avancer();
			return true;
		}
		return false;
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		QueteRendu.survol = ItemStack.EMPTY;
		// voile sombre en bas de l'ecran, le monde reste visible
		LemopeUI.gradient(ms, 0, height / 3, width, height - height / 3, 0x00000000, 0xC0000000);
		float pulse = (float) (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 400.0));

		// ---- le contrat de quete, au-dessus de la boite
		if (contrat()) {
			int hObj = QueteRendu.hauteurObjectifs(d);
			boolean recomp = d.getList("recomp", 10).size() > 0 || d.getInt("xp") > 0 || d.getDouble("rep") > 0;
			int ch = 30 + hObj + (recomp ? 34 : 0);
			int cw = Math.min(260, w - 40);
			int cx = x + w - cw - 10, cy = y - ch - 6;
			LemopeUI.panel(ms, cx, cy, cw, ch, t);
			LemopeUI.outline(ms, cx + 6, cy + 6, cw - 12, ch - 12, LemopeUI.mix(Theme.OR_SOMBRE, Theme.OR_CLAIR, pulse) & 0x80FFFFFF);
			LemopeUI.textCentered(ms, font, d.getString("titre"), cx + cw / 2, cy + 9, t == Theme.TORTUES ? t.frameDark : Theme.OR_CLAIR);
			LemopeUI.small(ms, font, "OBJECTIFS", cx + 10, cy + 21, t.muted);
			QueteRendu.objectifs(ms, font, itemRenderer, d, cx + 10, cy + 30, cw - 20, t, mode == QuetesServeur.RENDU, mx, my);
			if (recomp) {
				LemopeUI.small(ms, font, "RÉCOMPENSES", cx + 10, cy + 32 + hObj, t.muted);
				QueteRendu.recompenses(ms, font, itemRenderer, d, cx + 10, cy + 40 + hObj, t, mx, my);
			}
		}

		// ---- la boite de dialogue
		LemopeUI.panel(ms, x, y, w, H, t);
		// portrait
		int px = x + 9, py = y + 9, pw = 66, ph = H - 18;
		LemopeUI.rect(ms, px - 1, py - 1, pw + 2, ph + 2, 0xFF000000);
		LemopeUI.gradient(ms, px, py, pw, ph, t.slotBg, LemopeUI.mix(t.slotBg, t.accent, 0.25f));
		int glow = (t.accent & 0x00FFFFFF) | ((int) (0x40 + 0x60 * pulse) << 24);
		LemopeUI.outline(ms, px - 2, py - 2, pw + 4, ph + 4, glow);
		LemopeUI.outline(ms, px, py, pw, ph, t == Theme.TORTUES ? Theme.OR : t.frame);
		Entity e = minecraft.world == null ? null : minecraft.world.getEntityByID(entite);
		if (e instanceof LivingEntity) {
			LivingEntity le = (LivingEntity) e;
			float taille = Math.max(le.getHeight(), le.getWidth() * 0.9F);
			int scale = (int) Math.max(6, Math.min(40, (ph - 14) / taille));
			int ex = px + pw / 2, ey = py + ph - 6;
			try {
				InventoryScreen.drawEntityOnScreen(ex, ey, scale, ex - mx, ey - ph / 2f - my, le);
			} catch (Throwable ignored) {
			}
		}
		// nom du PNJ, sur une plaque
		LemopeUI.titlePlate(ms, font, Math.max(px + pw / 2, x + 8 + (font.getStringWidth(nom) + 16) / 2), y - 6, nom, t);

		// texte
		int tx = px + pw + 10, tw = x + w - 12 - tx;
		if (!queteId.isEmpty())
			LemopeUI.small(ms, font, d.getString("titre").toUpperCase(), tx, y + 12, t.accent);
		String l = lignes.get(ligne);
		int vis = Math.min(l.length(), Math.max(0, visibles()));
		List<String> lignesTexte = LemopeUI.wrap(font, l, tw);
		int reste = vis, ty = y + 22;
		for (String s : lignesTexte) {
			if (reste <= 0)
				break;
			String part = s.length() <= reste ? s : s.substring(0, reste);
			font.drawString(ms, part, tx, ty, t.text);
			reste -= s.length() + 1;
			ty += 10;
			if (ty > y + H - 36)
				break;
		}
		// petit indicateur de page
		if (lignes.size() > 1)
			LemopeUI.small(ms, font, (ligne + 1) + "/" + lignes.size(), tx, y + H - 20, t.muted);
		if (mode == QuetesServeur.ATTENTE && derniere())
			LemopeUI.small(ms, font, "Journal de quêtes : touche J", tx + 26, y + H - 20, t.muted);

		super.render(ms, mx, my, pt);
		if (!QueteRendu.survol.isEmpty())
			renderTooltip(ms, QueteRendu.survol, mx, my);
	}
}
