package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.magie.Sort;
import net.mcreator.lemopemod.magie.MagieReseau;
import net.mcreator.lemopemod.magie.MagieJoueur;
import net.mcreator.lemopemod.magie.Element;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * La roue de la magie élémentaire : 8 sorts en cercle. Maintenir Z, viser un sort à la souris, relâcher (ou cliquer).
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

	static void icone(MatrixStack ms, Minecraft mc, Element e, int x, int y, int taille) {
		RenderSystem.enableBlend();
		RenderSystem.color4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(new ResourceLocation("lemopemodv2", "textures/screens/magie/" + e.id + ".png"));
		blit(ms, x, y, 0, 0, taille, taille, taille, taille);
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		int cx = width / 2, cy = height / 2, r = 82, t = 18;
		double dx = mx - cx, dy = my - cy;
		vise = -1;
		if (dx * dx + dy * dy > 20 * 20) {
			double a = Math.atan2(dx, -dy);
			vise = Math.floorMod((int) Math.round(a / (Math.PI * 2 / MagieJoueur.ROUE)), MagieJoueur.ROUE);
		}
		fill(ms, 0, 0, width, height, 0x70000008);
		for (int i = 0; i < MagieJoueur.ROUE; i++) {
			double a = i * Math.PI * 2 / MagieJoueur.ROUE;
			int x = cx + (int) Math.round(Math.sin(a) * r), y = cy - (int) Math.round(Math.cos(a) * r);
			Sort s = Sort.de(MagieClient.etat.roue[i]);
			boolean sel = i == vise, act = i == MagieClient.etat.actif;
			int bord = sel ? 0xFFFFE9A8 : s != null ? couleur(s.element, 0xFF) : 0xFF404050;
			fill(ms, x - t - 1, y - t - 1, x + t + 1, y + t + 1, bord);
			fill(ms, x - t, y - t, x + t, y + t, sel ? 0xF0302838 : 0xE0141018);
			if (s != null) {
				icone(ms, minecraft, s.element, x - 12, y - 14, 24);
				int rc = MagieClient.etat.recharges[s.ordinal()];
				if (rc > 0) {
					int h = Math.min(t * 2, (int) Math.ceil(rc / (float) Math.max(1, s.recharge) * t * 2));
					fill(ms, x - t, y + t - h, x + t, y + t, 0x90000000);
				}
				String num = "" + (s.numero() + 1);
				font.drawStringWithShadow(ms, num, x + t - 2 - font.getStringWidth(num), y + t - 9, 0xFFFFFF);
			}
			if (act)
				fill(ms, x - t + 3, y + t - 3, x + t - 3, y + t - 1, 0xFFFFD040);
		}
		// le centre : le sort visé
		Sort s = vise >= 0 ? Sort.de(MagieClient.etat.roue[vise]) : MagieClient.actif();
		if (s != null) {
			drawCenteredString(ms, font, MagieJoueur.couleur(s.element) + "§l" + s.nom, cx, cy - 10, 0xFFFFFF);
			drawCenteredString(ms, font, "§7" + Sort.RANGS[s.rang()] + " · " + MagieClient.cout(s) + " mana", cx, cy + 2, 0xFFFFFF);
			int y = cy + r + t + 10;
			for (String l : Texte.couper(font, s.description, 260)) {
				drawCenteredString(ms, font, "§f" + l, cx, y, 0xFFFFFF);
				y += 10;
			}
		} else
			drawCenteredString(ms, font, "§8case vide", cx, cy - 4, 0xFFFFFF);
		String mana = (int) MagieClient.etat.mana + " / " + (int) MagieClient.etat.max + " mana";
		drawCenteredString(ms, font, "§b" + mana, cx, cy - r - t - 16, 0xFFFFFF);
		drawCenteredString(ms, font, "§8Vise un sort et relâche Z · C pour lancer · clic droit : grimoire", cx, height - 22, 0xFFFFFF);
		super.render(ms, mx, my, pt);
	}
}
