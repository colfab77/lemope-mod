package net.mcreator.lemopemod.invocation.client;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.model.GenericHeadModel;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.invocation.TotemEntity;
import net.mcreator.lemopemod.invocation.ChampReseau;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Le totem du fermier dessiné comme un hologramme d'âme : un crâne de squelette translucide bleu-vert qui flotte,
 * tourne doucement et grésille, un halo lumineux autour, un cercle runique qui tourne au sol au centre du champ
 * et un fin rayon qui relie le crâne au sol. Pendant le retour du fermier, tout clignote plus fort.
 */
@OnlyIn(Dist.CLIENT)
public class TotemRendu extends EntityRenderer<TotemEntity> {
	private static final ResourceLocation CRANE = new ResourceLocation("textures/entity/skeleton/skeleton.png");
	private static final ResourceLocation LUEUR = new ResourceLocation("lemopemodv2", "textures/entities/magie/lueur.png");
	private static final ResourceLocation CERCLE = new ResourceLocation("lemopemodv2", "textures/entities/magie/cercle_obscur.png");
	private static final ResourceLocation BLANC = new ResourceLocation("lemopemodv2", "textures/entities/magie/blanc.png");
	private static final int PLEIN = 0xF000F0;
	private final GenericHeadModel tete = new GenericHeadModel(0, 0, 64, 32);

	public TotemRendu(EntityRendererManager m) {
		super(m);
		this.shadowSize = 0;
	}

	public static void enregistrer() {
		RenderingRegistry.registerEntityRenderingHandler(ChampReseau.totemType, TotemRendu::new);
	}

	@Override
	public ResourceLocation getEntityTexture(TotemEntity e) {
		return CRANE;
	}

	@Override
	public void render(TotemEntity e, float yaw, float pt, MatrixStack ms, IRenderTypeBuffer buf, int lumiere) {
		float t = e.ticksExisted + pt;
		boolean retour = e.retour() > 0;
		// le grésillement d'un hologramme : de temps en temps l'image faiblit
		float gresille = (MathHelper.sin(t * 0.9F) > 0.96F || retour && MathHelper.sin(t * 1.7F) > 0.3F) ? 0.45F : 1F;
		float a = (0.55F + 0.1F * MathHelper.sin(t / 7F)) * gresille;
		float r = 0.45F, g = 1F, b = 0.9F;
		if (retour) {
			r = 0.7F;
			g = 0.95F;
			b = 1F;
		}

		ms.push();
		// le cercle runique au sol du champ, et le rayon d'âme jusqu'au crâne
		ms.push();
		ms.translate(0, -TotemEntity.HAUTEUR + 0.04, 0);
		sol(ms, buf.getBuffer(RenderType.getEntityTranslucent(CERCLE)), 1.4F, t * 0.8F, r, g, b, 0.55F * gresille);
		sol(ms, buf.getBuffer(RenderType.getEyes(CERCLE)), 0.8F, -t * 1.5F, r * 0.5F, g * 0.5F, b * 0.5F, 1F);
		rayon(ms, buf.getBuffer(RenderType.getEntityTranslucent(BLANC)), (float) TotemEntity.HAUTEUR - 0.2F, 0.035F, r, g, b, 0.35F * gresille);
		ms.pop();

		// le crâne flotte, monte et descend, tourne doucement
		ms.translate(0, 0.35 + 0.08 * MathHelper.sin(t / 12F), 0);
		ms.push();
		ms.rotate(Vector3f.YP.rotationDegrees(t * 1.5F));
		ms.rotate(Vector3f.XP.rotationDegrees(180F)); // le modèle de tête se dessine à l'envers
		float k = 1.1F;
		ms.scale(k, k, k);
		ms.translate(0, 0.25, 0); // (à l'envers) : le crâne est centré sur le totem
		tete.render(ms, buf.getBuffer(RenderType.getEntityTranslucent(CRANE)), PLEIN, OverlayTexture.NO_OVERLAY, r, g, b, a);
		// une deuxième image un peu plus grande et lumineuse : la lueur d'âme
		ms.scale(1.08F, 1.08F, 1.08F);
		ms.translate(0, 0.01, 0);
		tete.render(ms, buf.getBuffer(RenderType.getEyes(CRANE)), PLEIN, OverlayTexture.NO_OVERLAY, r * 0.35F * gresille, g * 0.35F * gresille,
				b * 0.35F * gresille, 1F);
		ms.pop();

		// le halo autour du crâne
		face(ms, buf.getBuffer(RenderType.getEyes(LUEUR)), retour ? 0.9F : 0.65F, t * 2F, r * 0.5F, g * 0.5F, b * 0.5F);
		ms.pop();
		super.render(e, yaw, pt, ms, buf, lumiere);
	}

	private static void v(IVertexBuilder vb, Matrix4f m, float x, float y, float z, float u, float vv, float r, float g, float b, float a) {
		vb.pos(m, x, y, z).color(r, g, b, a).tex(u, vv).overlay(OverlayTexture.NO_OVERLAY).lightmap(PLEIN).normal(0, 1, 0).endVertex();
	}

	/** Un carré face à la caméra. */
	private void face(MatrixStack ms, IVertexBuilder vb, float s, float angle, float r, float g, float b) {
		ms.push();
		ms.rotate(renderManager.getCameraOrientation());
		ms.rotate(Vector3f.ZP.rotationDegrees(angle));
		Matrix4f m = ms.getLast().getMatrix();
		v(vb, m, -s, -s, 0, 0, 1, r, g, b, 1F);
		v(vb, m, s, -s, 0, 1, 1, r, g, b, 1F);
		v(vb, m, s, s, 0, 1, 0, r, g, b, 1F);
		v(vb, m, -s, s, 0, 0, 0, r, g, b, 1F);
		ms.pop();
	}

	/** Un disque à plat. */
	private static void sol(MatrixStack ms, IVertexBuilder vb, float s, float angle, float r, float g, float b, float a) {
		ms.push();
		ms.rotate(Vector3f.YP.rotationDegrees(angle));
		Matrix4f m = ms.getLast().getMatrix();
		v(vb, m, -s, 0, -s, 0, 0, r, g, b, a);
		v(vb, m, -s, 0, s, 0, 1, r, g, b, a);
		v(vb, m, s, 0, s, 1, 1, r, g, b, a);
		v(vb, m, s, 0, -s, 1, 0, r, g, b, a);
		// l'autre face, pour le voir aussi d'en dessous
		v(vb, m, s, 0, -s, 1, 0, r, g, b, a);
		v(vb, m, s, 0, s, 1, 1, r, g, b, a);
		v(vb, m, -s, 0, s, 0, 1, r, g, b, a);
		v(vb, m, -s, 0, -s, 0, 0, r, g, b, a);
		ms.pop();
	}

	/** Un fin rayon vertical (deux plans en croix). */
	private static void rayon(MatrixStack ms, IVertexBuilder vb, float h, float l, float r, float g, float b, float a) {
		Matrix4f m = ms.getLast().getMatrix();
		for (int i = 0; i < 2; i++) {
			float x = i == 0 ? l : 0, z = i == 0 ? 0 : l;
			v(vb, m, -x, 0, -z, 0, 1, r, g, b, a);
			v(vb, m, x, 0, z, 1, 1, r, g, b, a);
			v(vb, m, x, h, z, 1, 0, r, g, b, 0);
			v(vb, m, -x, h, -z, 0, 0, r, g, b, 0);
			v(vb, m, -x, h, -z, 0, 0, r, g, b, 0);
			v(vb, m, x, h, z, 1, 0, r, g, b, 0);
			v(vb, m, x, 0, z, 1, 1, r, g, b, a);
			v(vb, m, -x, 0, -z, 0, 1, r, g, b, a);
		}
	}
}
