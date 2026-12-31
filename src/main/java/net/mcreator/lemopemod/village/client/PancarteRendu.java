package net.mcreator.lemopemod.village.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.village.Pancarte;

import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.List;

/** Le texte de la pancarte, des deux cotes. La planche va de 7 a 21 pixels de haut (voir outils/village/pancarte.py). */
@OnlyIn(Dist.CLIENT)
public class PancarteRendu extends TileEntityRenderer<Pancarte.TE> {
	private static final float LARGE = 17 / 16F;

	public PancarteRendu(TileEntityRendererDispatcher d) {
		super(d);
	}

	@Override
	public void render(Pancarte.TE te, float pt, MatrixStack ms, IRenderTypeBuffer buf, int lumiere, int overlay) {
		BlockState s = te.getBlockState();
		if (te.getWorld() == null || !(s.getBlock() instanceof Pancarte))
			return;
		FontRenderer f = Minecraft.getInstance().fontRenderer;
		// le titre tient sur une ligne, ou deux s'il est long
		List<String> titre = net.mcreator.lemopemod.ui.client.LemopeUI.wrap(f, te.titre, 100);
		for (int cote = 0; cote < 2; cote++) {
			ms.push();
			ms.translate(0.5, 0, 0.5);
			ms.rotate(Vector3f.YP.rotationDegrees(180 * cote - s.get(Pancarte.FACING).getHorizontalAngle()));
			ms.translate(0, 0, 1 / 16.0 + 0.004);
			int n = titre.size() + te.lignes.size();
			double pas = Math.min(0.145, 0.76 / Math.max(1, n)), haut = 14 / 16.0 + n * pas / 2;
			for (String x : titre) {
				ligne(ms, buf, f, lumiere, x, haut, (float) (pas / 11.5), 0xFFFFE9A8);
				haut -= pas;
			}
			for (String x : te.lignes) {
				ligne(ms, buf, f, lumiere, x, haut - pas * 0.08, (float) (pas / 13), 0xFFF4F0E4);
				haut -= pas;
			}
			ms.pop();
		}
	}

	private static void ligne(MatrixStack ms, IRenderTypeBuffer buf, FontRenderer f, int lumiere, String t, double haut, float taille, int couleur) {
		int l = Math.max(1, f.getStringWidth(t));
		float e = Math.min(taille, LARGE / l);
		ms.push();
		ms.translate(0, haut, 0);
		ms.scale(e, -e, e);
		f.renderString(t, -l / 2f, 0, couleur, false, ms.getLast().getMatrix(), buf, false, 0, lumiere);
		ms.pop();
	}
}
