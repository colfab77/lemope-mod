package net.mcreator.lemopemod.batisseur.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.Util;
import net.minecraft.item.ItemStack;
import net.minecraft.client.util.InputMappings;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.RoueDecor;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.batisseur.Batisseur;
import net.mcreator.lemopemod.batisseur.Architecte;

import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * La roue rapide du baton d'architecte : on maintient la touche, on pointe, on relache. Les outils sont au milieu, les operations sur la
 * selection autour. La molette change ou les blocs se posent. Une pression breve revient a l'outil d'avant.
 */
@OnlyIn(Dist.CLIENT)
public class RoueArchitecte extends Screen {
	private static final Theme T = Theme.GUILDE;
	/** Demi-axes des deux anneaux : plus larges que hauts, pour que les mots tiennent. */
	private static final int LX = 84, LY = 48, GX = 150, GY = 92;
	private static final int BREF = 250;
	private static final int OUTILS = Architecte.OUTILS.length, AUTOUR = Architecte.OPERATIONS.length + 1;
	private static int precedent = Architecte.SELECTION;
	/** Essai visuel : une souris imaginaire. */
	static int[] souris;
	private final long ouverte = Util.milliTime();
	/** 0 a 8 : un outil ; ensuite les operations, et le miroir en dernier ; -1 : rien. */
	private int vise = -1;

	public RoueArchitecte() {
		super(new StringTextComponent("Roue de l'architecte"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private static boolean tenue() {
		InputMappings.Input k = BatisseurClient.roue.getKey();
		long f = Minecraft.getInstance().getMainWindow().getHandle();
		return k.getType() == InputMappings.Type.MOUSE ? GLFW.glfwGetMouseButton(f, k.getKeyCode()) == GLFW.GLFW_PRESS : InputMappings.isKeyDown(f, k.getKeyCode());
	}

	@Override
	public void tick() {
		if (!(BatisseurClient.tenu().getItem() instanceof Architecte))
			closeScreen();
		else if (System.getProperty("lemope.essai.sorts") == null && !tenue()) {
			if (vise < 0 && Util.milliTime() - ouverte < BREF)
				outil(precedent);
			choisir();
		}
	}

	private static void outil(int o) {
		int avant = Architecte.outil(BatisseurClient.tenu());
		if (o != avant)
			precedent = avant;
		Batisseur.demander(Batisseur.OUTIL, o);
	}

	private void choisir() {
		if (vise >= 0 && vise < OUTILS)
			outil(vise);
		else if (vise == OUTILS + AUTOUR - 1)
			Batisseur.demander(Batisseur.MIROIR, 0);
		else if (vise >= 0)
			Batisseur.demander(Batisseur.OPERATION, vise - OUTILS);
		closeScreen();
	}

	@Override
	public boolean mouseClicked(double mx, double my, int bouton) {
		if (bouton == 1) {
			minecraft.displayGuiScreen(new ArchitecteScreen());
			return true;
		}
		vise = viser(mx, my);
		choisir();
		return true;
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double sens) {
		int n = Architecte.FILTRES.length;
		Batisseur.demander(Batisseur.FILTRE, Math.floorMod(Architecte.filtre(BatisseurClient.tenu()) + (sens > 0 ? -1 : 1), n));
		return true;
	}

	/** La case dans la direction de la souris : le petit anneau d'abord, le grand si on va plus loin. */
	private int viser(double mx, double my) {
		double x = mx - width / 2, y = my - height / 2;
		if (Math.hypot(x / LX, y / LY) < 0.42)
			return -1;
		boolean loin = Math.hypot(x / ((LX + GX) / 2.0), y / ((LY + GY) / 2.0)) > 1;
		int n = loin ? AUTOUR : OUTILS;
		double a = loin ? Math.atan2(x / GX, -y / GY) : Math.atan2(x / LX, -y / LY);
		return (loin ? OUTILS : 0) + Math.floorMod((int) Math.round(a / (Math.PI * 2 / n)), n);
	}

	/** Le milieu d'une case, a l'ecran. */
	int[] place(int i) {
		boolean loin = i >= OUTILS;
		double a = (loin ? i - OUTILS : i) * Math.PI * 2 / (loin ? AUTOUR : OUTILS);
		return new int[]{width / 2 + (int) Math.round(Math.sin(a) * (loin ? GX : LX)), height / 2 - (int) Math.round(Math.cos(a) * (loin ? GY : LY))};
	}

	private static String nom(int i) {
		return i < OUTILS ? Architecte.OUTILS[i] : i == OUTILS + AUTOUR - 1 ? "Miroir" : Architecte.OPERATIONS[i - OUTILS];
	}

	private static String aide(int i) {
		return i < OUTILS ? Architecte.AIDES[i] : i == OUTILS + AUTOUR - 1 ? "Retourne la copie comme dans un miroir." : Architecte.AIDES_OPERATIONS[i - OUTILS];
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		ItemStack s = BatisseurClient.tenu();
		vise = souris == null ? viser(mx, my) : viser(souris[0], souris[1]);
		int cx = width / 2, cy = height / 2, actif = Architecte.outil(s);
		// un voile leger : on doit continuer a voir ce qu'on construit
		RoueDecor.disque(ms, cx, cy, 215, 0xC0080512, 0x00080512);
		for (int i = 0; i < OUTILS + AUTOUR; i++) {
			int[] p = place(i);
			boolean v = i == vise;
			String mot = nom(i);
			int l = Math.max(44, font.getStringWidth(mot) + 10), h = v ? 17 : 15;
			if (v)
				l += 6;
			int bord = v ? 0xFFFFFFFF : i == actif ? T.accent : i < OUTILS ? T.frame : T.slotEdge;
			int haut = LemopeUI.mix(T.bgTop, T.accent, v ? 0.6F : i == actif ? 0.4F : 0.05F);
			Decor.plaque(ms, p[0] - l / 2, p[1] - h / 2, l, h, bord, haut, LemopeUI.mix(T.bgBottom, T.accent, v ? 0.3F : 0));
			font.drawStringWithShadow(ms, mot, p[0] - font.getStringWidth(mot) / 2F, p[1] - 4, v || i == actif ? 0xFFFFFFFF : T.text);
		}
		// au milieu : la palette et l'endroit ou les blocs se posent
		List<BlockState> palette = Architecte.palette(s);
		int px = cx - palette.size() * 8;
		for (BlockState b : palette) {
			itemRenderer.renderItemAndEffectIntoGUI(new ItemStack(b.getBlock()), px, cy - 17);
			px += 16;
		}
		drawCenteredString(ms, font, Architecte.FILTRES[Architecte.filtre(s)], cx, cy + 3, T.accent);
		drawCenteredString(ms, font, "molette", cx, cy + 13, T.muted);
		String bas = vise < 0 ? "Pointe puis relâche. Clic droit : le menu complet." : aide(vise);
		List<String> lignes = LemopeUI.wrap(font, bas, Math.min(width - 20, 380));
		int y = Math.min(height - 10 * lignes.size() - 1, cy + GY + 14);
		for (String l : lignes) {
			drawCenteredString(ms, font, l, cx, y, 0xFFF0EAFB);
			y += 10;
		}
		super.render(ms, mx, my, pt);
	}
}
