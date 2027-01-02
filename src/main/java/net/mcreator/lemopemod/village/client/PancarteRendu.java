package net.mcreator.lemopemod.village.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.village.Pancarte;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.List;

/** Le texte de la pancarte, des deux cotes, et l'enseigne du batiment au-dessus. La planche va de 7 a 21 pixels de haut (voir outils/village/pancarte.py). */
@OnlyIn(Dist.CLIENT)
public class PancarteRendu extends TileEntityRenderer<Pancarte.TE> {
	private static final ResourceLocation ENSEIGNE = new ResourceLocation("lemopemodv2:textures/entities/enseigne.png");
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
			if (te.bat != null)
				enseigne(ms, buf, te.bat.icone(), lumiere, overlay);
			ms.pop();
		}
	}

	/** Le medaillon au-dessus de la planche : on reconnait le batiment de loin, sans lire. */
	private static void enseigne(MatrixStack ms, IRenderTypeBuffer buf, ItemStack icone, int lumiere, int overlay) {
		ms.push();
		ms.translate(0, 21 / 16.0 + 0.4, -0.05);
		MatrixStack.Entry e = ms.getLast();
		IVertexBuilder v = buf.getBuffer(RenderType.getEntityCutout(ENSEIGNE));
		float r = 0.45F;
		sommet(v, e, -r, -r, 0, 1, lumiere);
		sommet(v, e, r, -r, 1, 1, lumiere);
		sommet(v, e, r, r, 1, 0, lumiere);
		sommet(v, e, -r, r, 0, 0, lumiere);
		// l'objet est aplati sans toucher aux normales, pour garder son eclairage d'inventaire
		ms.translate(0, 0, 0.02);
		ms.getLast().getMatrix().mul(Matrix4f.makeScale(0.5F, 0.5F, 0.01F));
		Minecraft.getInstance().getItemRenderer().renderItem(icone, ItemCameraTransforms.TransformType.GUI, lumiere, OverlayTexture.NO_OVERLAY, ms, buf);
		ms.pop();
	}

	private static void sommet(IVertexBuilder v, MatrixStack.Entry e, float x, float y, float u, float w, int lumiere) {
		v.pos(e.getMatrix(), x, y, 0).color(255, 255, 255, 255).tex(u, w).overlay(OverlayTexture.NO_OVERLAY).lightmap(lumiere).normal(e.getNormal(), 0, 0, 1).endVertex();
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
