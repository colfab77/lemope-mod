package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.entity.Entity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Cercle runique lumineux posé au sol, qui remplace l'ancien modèle des sorts de zone.
 * Deux couches qui tournent en sens contraire, qui grandissent à l'apparition et respirent doucement.
 * Une seule image dessinée : aucun lag, contrairement aux particules.
 */
@OnlyIn(Dist.CLIENT)
public class CercleRuniqueRenderer<T extends Entity> extends EntityRenderer<T> {
	private final ResourceLocation texture;
	private final float rayon;

	public CercleRuniqueRenderer(EntityRendererManager manager, String texture, float rayon) {
		super(manager);
		this.texture = new ResourceLocation("lemopemodv2", "textures/entities/" + texture + ".png");
		this.rayon = rayon;
		this.shadowSize = 0;
	}

	@Override
	public void render(T e, float yaw, float pt, MatrixStack ms, IRenderTypeBuffer buffers, int light) {
		float t = e.ticksExisted + pt;
		float ouverture = Math.min(1F, t / 10F); // le cercle s'ouvre en une demi-seconde
		float souffle = 1F + 0.03F * (float) Math.sin(t / 6F);
		IVertexBuilder vb = buffers.getBuffer(RenderType.getEntityTranslucent(texture));
		ms.push();
		ms.translate(0, 0.03, 0);
		couche(ms, vb, rayon * ouverture * souffle, t * 1.2F, 0.95F);
		ms.translate(0, 0.01, 0);
		couche(ms, vb, rayon * 0.62F * ouverture, -t * 2.0F, 0.75F);
		ms.pop();
		super.render(e, yaw, pt, ms, buffers, light);
	}

	private void couche(MatrixStack ms, IVertexBuilder vb, float r, float angle, float alpha) {
		ms.push();
		ms.rotate(Vector3f.YP.rotationDegrees(angle));
		Matrix4f m = ms.getLast().getMatrix();
		int lum = 0xF000F0; // pleine lumière : le cercle brille même la nuit
		// dessus
		point(vb, m, -r, -r, 0, 0, alpha, lum);
		point(vb, m, -r, r, 0, 1, alpha, lum);
		point(vb, m, r, r, 1, 1, alpha, lum);
		point(vb, m, r, -r, 1, 0, alpha, lum);
		ms.pop();
	}

	private static void point(IVertexBuilder vb, Matrix4f m, float x, float z, float u, float v, float a, int lum) {
		vb.pos(m, x, 0, z).color(1F, 1F, 1F, a).tex(u, v).overlay(OverlayTexture.NO_OVERLAY).lightmap(lum).normal(0, 1, 0).endVertex();
	}

	@Override
	public ResourceLocation getEntityTexture(T e) {
		return texture;
	}
}
