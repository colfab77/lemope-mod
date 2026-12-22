package net.mcreator.lemopemod.magie.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.RoueDecor;
import net.mcreator.lemopemod.ui.client.Livre;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.magie.Sort;
import net.mcreator.lemopemod.magie.MagieReseau;
import net.mcreator.lemopemod.magie.MagieJoueur;
import net.mcreator.lemopemod.magie.Element;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * La roue de la magie élémentaire : un cercle de sorts. Maintenir Z, viser un sort à la souris, relâcher (ou cliquer).
 * Clic droit : ouvre le grimoire pour ranger d'autres sorts dans la roue.
 */
@OnlyIn(Dist.CLIENT)
public class RoueMagieScreen extends Screen {
	private int vise = -1;

	public RoueMagieScreen() {
		super(new StringTextComponent("Roue de magie"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void tick() {
		Minecraft mc = Minecraft.getInstance();
		if (System.getProperty("lemope.essai.sorts") != null)
			return; // essai visuel : personne ne tient la touche
		if (MagieClient.toucheRoue == null || !net.minecraft.client.util.InputMappings.isKeyDown(mc.getMainWindow().getHandle(),
				MagieClient.toucheRoue.getKey().getKeyCode()))
			choisir();
	}

	@Override
	public boolean mouseClicked(double mx, double my, int bouton) {
		if (bouton == 1) {
			minecraft.displayGuiScreen(new GrimoireScreen(-1));
			return true;
		}
		choisir();
		return true;
	}

	private void choisir() {
		if (vise >= 0) {
			MagieReseau.envoyer(MagieReseau.Action.CHOISIR, vise, 0);
			MagieClient.etat.actif = vise;
		}
		closeScreen();
	}

	static int couleur(Element e, int alpha) {
		return (alpha << 24) | e.couleur;
	}

	/** Les touches 1 à 9 et 0 choisissent directement une case. */
	@Override
	public boolean keyPressed(int key, int scan, int mod) {
		if (key >= GLFW.GLFW_KEY_0 && key <= GLFW.GLFW_KEY_9) {
			vise = key == GLFW.GLFW_KEY_0 ? 9 : key - GLFW.GLFW_KEY_1;
			choisir();
			return true;
		}
		return super.keyPressed(key, scan, mod);
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		final int n = MagieJoueur.ROUE, r = 78, t = 34;
		int cx = width / 2, cy = height / 2 - 6;
		double dx = mx - cx, dy = my - cy;
		vise = -1;
		if (dx * dx + dy * dy > 20 * 20)
			vise = Math.floorMod((int) Math.round(Math.atan2(dx, -dy) / (Math.PI * 2 / n)), n);
		Sort s = vise >= 0 ? Sort.de(MagieClient.etat.roue[vise]) : MagieClient.actif();
		int teinte = s != null ? s.element.couleur : 0x8A7AB0;
		fill(ms, 0, 0, width, height, 0x98000008);
		RoueDecor.fond(ms, cx, cy, r, teinte);
		if (vise >= 0)
			RoueDecor.aiguille(ms, cx, cy, 24, r - 22, vise * Math.PI * 2 / n, teinte);
		for (int i = 0; i < n; i++) {
			double a = i * Math.PI * 2 / n;
			int x = cx + (int) Math.round(Math.sin(a) * r), y = cy - (int) Math.round(Math.cos(a) * r);
			Sort c = Sort.de(MagieClient.etat.roue[i]);
			int g = i == vise ? t + 6 : t, ic = g - 8;
			RoueDecor.emplacement(ms, x, y, g, i == vise, i == MagieClient.etat.actif, c != null ? c.element.couleur : 0x606070);
			if (c != null) {
				boolean assez = MagieClient.etat.mana >= MagieClient.cout(c);
				IconesMagie.sort(ms, c, x - ic / 2, y - ic / 2, ic, assez ? 0xFFFFFFFF : 0xFF707078);
				int rc = MagieClient.etat.recharges[c.ordinal()];
				if (rc > 0) {
					int h = Math.min(ic, (int) Math.ceil(rc / (float) Math.max(1, c.recharge) * ic));
					fill(ms, x - ic / 2, y + ic / 2 - h, x + ic / 2, y + ic / 2, 0x90000000);
				}
			}
			Livre.texte(ms, font, "§7" + (i + 1) % 10, x - g / 2 + 4, y - g / 2 + 4, 0.75F, 0xFFFFFFFF);
		}
		// le milieu : le sort visé, son nom, son rang et son prix
		if (s != null) {
			Livre.GRIMOIRE.medaillon(ms, cx, cy - 12, 44);
			IconesMagie.sort(ms, s, cx - 12, cy - 24, 24, 0xFFFFFFFF);
			Livre.centre(ms, font, "§l" + s.nom, cx, cy + 14, 1F, 104, 0xFF000000 | LemopeUI.mix(0xFF000000 | teinte, 0xFFFFFFFF, 0.45F));
			String prix = MagieClient.cout(s) + " mana";
			int l = font.getStringWidth(prix);
			Livre.GRIMOIRE.gemme(ms, s.rang(), cx - l / 2 - 7, cy + 25, 9);
			font.drawString(ms, prix, cx - l / 2 + 5, cy + 26, MagieClient.etat.mana >= MagieClient.cout(s) ? 0xFF8FC8FF : 0xFFFF9A86);
		} else
			Livre.centre(ms, font, "case vide", cx, cy - 4, 1F, 90, 0xFF9C93BE);
		// la réserve de mana, en haut
		float m = MagieClient.etat.max > 0 ? MathHelper.clamp(MagieClient.etat.mana / MagieClient.etat.max, 0, 1) : 0;
		int by = Math.max(3, cy - r - 34);
		LemopeUI.rect(ms, cx - 61, by - 1, 122, 9, 0xFFD9B45E);
		LemopeUI.rect(ms, cx - 60, by, 120, 7, 0xFF0C0A1E);
		LemopeUI.gradient(ms, cx - 60, by, (int) (120 * m), 7, 0xFF7CC4FF, 0xFF2A5CC8);
		Livre.centre(ms, font, (int) MagieClient.etat.mana + " / " + (int) MagieClient.etat.max, cx, by + 0.5F, 0.8F, 118, 0xFFFFFFFF);
		// ce que fait le sort, en bas
		int y = cy + r + 24;
		if (s != null)
			for (String l : Texte.couper(font, s.description, 330)) {
				font.drawStringWithShadow(ms, l, cx - font.getStringWidth(l) / 2F, y, 0xFFF0EAFB);
				y += 10;
			}
		else
			drawCenteredString(ms, font, "§7Clic droit : ouvrir le grimoire", cx, y, 0xFFFFFF);
		super.render(ms, mx, my, pt);
	}
}
