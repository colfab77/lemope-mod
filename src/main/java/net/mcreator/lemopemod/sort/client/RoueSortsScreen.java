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

import net.mcreator.lemopemod.ui.client.RoueDecor;
import net.mcreator.lemopemod.ui.client.Livre;
import net.mcreator.lemopemod.sort.RoueSorts;

/**
 * La roue de sélection des sorts : 4 sorts en croix autour du curseur (haut, droite, bas, gauche).
 * On vise avec la souris ; relâcher R (ou cliquer) choisit le sort. Couleurs du nécromancien : noir, or, rouge sang.
 */
@OnlyIn(Dist.CLIENT)
public class RoueSortsScreen extends Screen {
	private static final int OR = 0xFFE8B23A, SANG = 0xFFC01A24;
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
		if (System.getProperty("lemope.essai.sorts") != null)
			return; // essai visuel : personne ne tient la touche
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
		int cx = width / 2, cy = height / 2 - 6, r = 62, t = 42;
		double dx = mx - cx, dy = my - cy;
		vise = -1;
		if (dx * dx + dy * dy > 15 * 15) {
			if (Math.abs(dx) > Math.abs(dy))
				vise = dx > 0 ? 1 : 3;
			else
				vise = dy > 0 ? 2 : 0;
		}
		fill(ms, 0, 0, width, height, 0x98000000);
		RoueDecor.fond(ms, cx, cy, 70, SANG);
		if (vise >= 0)
			RoueDecor.aiguille(ms, cx, cy, 14, r - 26, vise * Math.PI / 2, SANG);
		for (int i = 0; i < RoueSorts.TAILLE; i++) {
			int x = cx + DIR[i][0] * r, y = cy + DIR[i][1] * r;
			boolean sel = i == vise;
			int g = sel ? t + 6 : t, ic = g - 14;
			RoueDecor.emplacement(ms, x, y, g, sel, i == RoueSortsClient.actif, SANG);
			dessin(ms, i, x, y, ic);
			// le nom : au-dessus, en dessous, ou sur le côté de la case
			String nom = RoueSortsClient.nom(i);
			int couleur = sel ? OR : 0xFFB8A8A0, large = 110, l = Math.min(large, font.getStringWidth(nom));
			int nx = DIR[i][0] == 0 ? x : x + DIR[i][0] * (g / 2 + 6 + l / 2);
			int ny = DIR[i][1] == 0 ? y - 4 : DIR[i][1] < 0 ? y - g / 2 - 15 : y + g / 2 + 5;
			Livre.centre(ms, font, nom, nx, ny, 1F, large, couleur);
		}
		int c = vise >= 0 ? vise : RoueSortsClient.actif;
		RoueDecor.centre(ms, cx, cy, 34);
		dessin(ms, c, cx, cy, 16);
		drawCenteredString(ms, font, "§7Vise un sort et relâche R. Case vide : lie un livre à l'autel.", cx, height - 14, 0xFFFFFF);
		super.render(ms, mx, my, pt);
	}

	/** Le livre d'une case (rien si elle est vide), centré en x, y. */
	private void dessin(MatrixStack ms, int i, int x, int y, int taille) {
		int id = RoueSortsClient.roue[i];
		String tex = id >= RoueSorts.FORGE ? "livre_forge" : id > 0 && id < ICONES.length ? ICONES[id] : null;
		if (tex == null)
			return;
		RenderSystem.enableBlend();
		RenderSystem.color4f(1, 1, 1, 1);
		minecraft.getTextureManager().bindTexture(new ResourceLocation("lemopemodv2", "textures/screens/" + tex + ".png"));
		blit(ms, x - taille / 2, y - taille / 2, 0, 0, taille, taille, taille, taille);
		if (id >= RoueSorts.FORGE && RoueSortsClient.forges[i] != null && taille > 20)
			glyphe(ms, RoueSortsClient.forges[i], x + taille / 2 - 10, y + taille / 2 - 10);
	}

	/** Le premier effet d'un sort forgé, en petit sur son livre. */
	private void glyphe(MatrixStack ms, net.mcreator.lemopemod.sort.forge.Recette r, int x, int y) {
		minecraft.getTextureManager().bindTexture(new ResourceLocation("lemopemodv2", "textures/items/" + r.effet(0).objet() + ".png"));
		blit(ms, x, y, 0, 0, 12, 12, 12, 12);
	}
}
