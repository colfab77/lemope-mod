package net.mcreator.lemopemod.sort.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.util.InputMappings;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.sort.RoueSorts;

/**
 * La roue de sélection des sorts : 4 sorts en croix autour du curseur (haut, droite, bas, gauche).
 * On vise avec la souris ; relâcher R (ou cliquer) choisit le sort. Couleurs du nécromancien : noir, or, rouge sang.
 */
@OnlyIn(Dist.CLIENT)
public class RoueSortsScreen extends Screen {
	private static final int OR = 0xFFE8B23A, SANG = 0xFF7A0A12, NOIR = 0xE0100608, BORD = 0xFF3A0A0E;
	private static final String[] ICONES = {null, "livre_squelette_t1", "livre_squelette_t2", "livre_squelette_t3", "livre_dragon_squelettique",
			"livre_monture_squelettique", "livre_char_squelettique", "livre_loup_squelettique", "livre_fermier_squelettique",
			"livre_chest_squelettique", "livre_sort_malediction_squelettique", "livre_sort_emprisonement_squelettique",
			"livre_sort_generateur_de_squelette_ultra_agressif", "livre_sort_drenage_de_vie_necromancien", "livre_sort_zone_de_degat_necromancien",
			"livre_eppee_squelettique", "livre_armure_squelettique", "sort_de_transmutation"};
	private static final int[][] DIR = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
	private int vise = -1;

	public RoueSortsScreen() {
		super(new StringTextComponent("Roue des sorts"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void tick() {
		Minecraft mc = Minecraft.getInstance();
		if (RoueSortsClient.touche == null || !InputMappings.isKeyDown(mc.getMainWindow().getHandle(),
				RoueSortsClient.touche.getKey().getKeyCode()))
			choisir();
	}

	@Override
	public boolean mouseClicked(double mx, double my, int bouton) {
		choisir();
		return true;
	}

	private void choisir() {
		if (vise >= 0)
			RoueSorts.envoyer(RoueSorts.CHOIX + vise);
		closeScreen();
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		int cx = width / 2, cy = height / 2, r = 58, t = 22;
		double dx = mx - cx, dy = my - cy;
		vise = -1;
		if (dx * dx + dy * dy > 15 * 15) {
			if (Math.abs(dx) > Math.abs(dy))
				vise = dx > 0 ? 1 : 3;
			else
				vise = dy > 0 ? 2 : 0;
		}
		// voile sombre et cercle central
		fill(ms, 0, 0, width, height, 0x60000000);
		cadre(ms, cx - 16, cy - 16, 32, 32, false);
		for (int i = 0; i < RoueSorts.TAILLE; i++) {
			int x = cx + DIR[i][0] * r, y = cy + DIR[i][1] * r;
			boolean sel = i == vise, act = i == RoueSortsClient.actif;
			cadre(ms, x - t, y - t, t * 2, t * 2, sel);
			if (act)
				fill(ms, x - t + 3, y + t - 5, x + t - 3, y + t - 3, OR);
			int id = RoueSortsClient.roue[i];
			String tex = id >= RoueSorts.FORGE ? "livre_forge" : id > 0 && id < ICONES.length ? ICONES[id] : null;
			if (tex != null) {
				RenderSystem.color4f(1, 1, 1, 1);
				minecraft.getTextureManager().bindTexture(new ResourceLocation("lemopemodv2", "textures/screens/" + tex + ".png"));
				blit(ms, x - 12, y - 14, 0, 0, 24, 24, 24, 24);
				if (id >= RoueSorts.FORGE && RoueSortsClient.forges[i] != null)
					glyphe(ms, RoueSortsClient.forges[i], x + 2, y);
			}
			String nom = RoueSortsClient.nom(i);
			int ny = DIR[i][1] > 0 ? y + t + 4 : DIR[i][1] < 0 ? y - t - 12 : y + t + 4;
			drawCenteredString(ms, font, (sel ? "§6§l" : "§7") + nom, x, ny, 0xFFFFFF);
		}
		String centre = vise >= 0 ? RoueSortsClient.nom(vise) : "Sort " + (RoueSortsClient.actif + 1);
		drawCenteredString(ms, font, "§4§l✦", cx, cy - 4, 0xFFFFFF);
		drawCenteredString(ms, font, "§6" + centre, cx, cy + r + t + 18, 0xFFFFFF);
		drawCenteredString(ms, font, "§8Vise un sort et relâche R. Emplacement vide : lie un livre à l'autel.", cx, height - 30, 0xFFFFFF);
		super.render(ms, mx, my, pt);
	}

	/** Le premier effet d'un sort forgé, en petit sur son livre. */
	private void glyphe(MatrixStack ms, net.mcreator.lemopemod.sort.forge.Recette r, int x, int y) {
		minecraft.getTextureManager().bindTexture(new ResourceLocation("lemopemodv2", "textures/items/" + r.effet(0).objet() + ".png"));
		blit(ms, x, y, 0, 0, 12, 12, 12, 12);
	}

	private void cadre(MatrixStack ms, int x, int y, int w, int h, boolean sel) {
		fill(ms, x - 1, y - 1, x + w + 1, y + h + 1, sel ? OR : BORD);
		fill(ms, x, y, x + w, y + h, sel ? SANG : NOIR);
		fill(ms, x + 1, y + 1, x + w - 1, y + 2, sel ? OR : SANG);
	}
}
