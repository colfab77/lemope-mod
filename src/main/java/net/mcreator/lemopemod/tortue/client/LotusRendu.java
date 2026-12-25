package net.mcreator.lemopemod.tortue.client;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.tortue.Samourai;
import net.mcreator.lemopemod.tortue.LotusEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Le lotus geant (deux rangs de petales qui se referment) et son jardin (herbe et fleurs posees sur le relief). */
@OnlyIn(Dist.CLIENT)
public class LotusRendu extends EntityRenderer<LotusEntity> {
	private static final ResourceLocation PETALES = new ResourceLocation("lemopemodv2", "textures/entities/lotus_geant.png");
	/** Une bande de carres de 16 : l'herbe, cinq iris, le lotus, puis les six avalvivants. */
	private static final ResourceLocation PLANCHE = new ResourceLocation("lemopemodv2", "textures/entities/jardin_lotus.png");
	private static final int CASES = 13, PETALES_PAR_RANG = 8;
	/** Un petale est une bande courbe de 10 tranches sur 4. */
	private static final int TRANCHES = 10, LARGEURS = 4;

	public LotusRendu(EntityRendererManager m) {
		super(m);
		this.shadowSize = 0;
	}

	public static void enregistrer() {
		RenderingRegistry.registerEntityRenderingHandler(Samourai.LOTUS, LotusRendu::new);
	}

	@Override
	public ResourceLocation getEntityTexture(LotusEntity e) {
		return PETALES;
	}

	@Override
	public boolean shouldRender(LotusEntity e, net.minecraft.client.renderer.culling.ClippingHelper c, double x, double y, double z) {
		return true;
	}

	@Override
	public void render(LotusEntity e, float yaw, float pt, MatrixStack ms, IRenderTypeBuffer buf, int lumiere) {
		// une lueur douce, pour que le jardin se voie aussi dans la Valse Macabre
		int lum = LightTexture.packLight(Math.max(10, LightTexture.getLightBlock(lumiere)), LightTexture.getLightSky(lumiere));
		Entity p = e.porteur();
		ms.push();
		if (e.phase() == LotusEntity.ABRI && p != null) // colle au joueur, sans trembler
			ms.translate(MathHelper.lerp(pt, p.lastTickPosX, p.getPosX()) - MathHelper.lerp(pt, e.lastTickPosX, e.getPosX()),
					MathHelper.lerp(pt, p.lastTickPosY, p.getPosY()) - MathHelper.lerp(pt, e.lastTickPosY, e.getPosY()),
					MathHelper.lerp(pt, p.lastTickPosZ, p.getPosZ()) - MathHelper.lerp(pt, e.lastTickPosZ, e.getPosZ()));
		if (e.phase() == LotusEntity.JARDIN)
			jardin(e, pt, ms, buf, lum);
		// apres l'ouverture, les petales restent a plat un instant puis rentrent dans la terre
		float taille = e.phase() == LotusEntity.ABRI ? Math.min(1, (e.depuis() + pt) / 6F) : 1 - MathHelper.clamp((e.depuis() + pt - 25) / 20F, 0, 1);
		if (taille > 0.01F) {
			Minecraft mc = Minecraft.getInstance();
			boolean dedans = p != null && p == mc.getRenderViewEntity() && mc.gameSettings.getPointOfView().func_243192_a();
			IVertexBuilder b = buf.getBuffer(dedans ? RenderType.getEntityTranslucent(PETALES) : RenderType.getEntityCutoutNoCull(PETALES));
			float f = e.fermeture(pt);
			f = f * f * (3 - 2 * f);
			ms.scale(taille, taille, taille);
			Matrix4f m = ms.getLast().getMatrix();
			rang(b, m, lum, f, 0, 1, dedans ? 0.45F : 1);
			if (!dedans)
				rang(b, m, lum, f, 0.5F, 0.8F, 1);
		}
		ms.pop();
	}

	private static void rang(IVertexBuilder b, Matrix4f m, int lum, float f, float decalage, float taille, float alpha) {
		for (int k = 0; k < PETALES_PAR_RANG; k++) {
			float angle = (float) (2 * Math.PI * (k + decalage) / PETALES_PAR_RANG), ecart = 0.03F * (k % 2) + (taille < 1 ? 0.09F : 0);
			for (int i = 0; i < TRANCHES; i++)
				for (int j = 0; j < LARGEURS; j++) {
					coin(b, m, angle, ecart, i, j, f, taille, alpha, lum);
					coin(b, m, angle, ecart, i, j + 1, f, taille, alpha, lum);
					coin(b, m, angle, ecart, i + 1, j + 1, f, taille, alpha, lum);
					coin(b, m, angle, ecart, i + 1, j, f, taille, alpha, lum);
				}
		}
	}

	/** Un point d'un petale : entre le bouton (il epouse un ventre rond qui finit en pointe) et la fleur ouverte (il est couche au sol). */
	private static void coin(IVertexBuilder b, Matrix4f m, float angle, float ecart, int i, int j, float f, float taille, float alpha, int lum) {
		float s = i / (float) TRANCHES, u = 2F * j / LARGEURS - 1;
		float ventre = 0.42F + 0.72F * MathHelper.sin((float) Math.PI * (float) Math.pow(s, 0.75)) - 0.36F * s;
		float a = angle + u * (taille < 1 ? 0.45F : 0.56F), r = Math.max(0.03F, ventre) + ecart;
		float fx = MathHelper.sin(a) * r, fy = 2.75F * s * taille, fz = MathHelper.cos(a) * r;
		float loin = 0.3F + 2.6F * s * taille, cote = u * 0.62F * taille, sin = MathHelper.sin(angle), cos = MathHelper.cos(angle);
		float ox = sin * loin + cos * cote, oz = cos * loin - sin * cote, oy = 0.06F + ecart + 0.75F * s * s + 0.12F * u * u;
		float ombre = 1 - 0.2F * u * u - 0.12F * (1 - s);
		b.pos(m, MathHelper.lerp(f, ox, fx), MathHelper.lerp(f, oy, fy), MathHelper.lerp(f, oz, fz)).color(ombre, ombre, ombre, alpha).tex((u + 1) / 2, 1 - s)
				.overlay(OverlayTexture.NO_OVERLAY).lightmap(lum).normal(0, 1, 0).endVertex();
	}

	private static void jardin(LotusEntity e, float pt, MatrixStack ms, IRenderTypeBuffer buf, int lum) {
		float r = e.rayon(pt), t = e.ticksExisted + pt;
		IVertexBuilder b = buf.getBuffer(RenderType.getEntityTranslucent(PLANCHE));
		Matrix4f m = ms.getLast().getMatrix();
		for (LotusEntity.Touffe h : e.touffes()) {
			float y = h.y + 0.015F;
			herbe(b, m, h.x, y, h.z, 0, 0, r, lum);
			herbe(b, m, h.x, y, h.z + 1, 0, 1, r, lum);
			herbe(b, m, h.x + 1, y, h.z + 1, 1, 1, r, lum);
			herbe(b, m, h.x + 1, y, h.z, 1, 0, r, lum);
		}
		b = buf.getBuffer(RenderType.getEntityCutoutNoCull(PLANCHE));
		for (LotusEntity.Touffe h : e.touffes()) {
			float s = MathHelper.clamp((r - h.distance) * 1.4F, 0, 1) * h.taille;
			if (h.fleur < 0 || s < 0.05F)
				continue;
			ms.push();
			ms.translate(h.x + h.dx, h.y, h.z + h.dz);
			ms.rotate(Vector3f.YP.rotationDegrees(h.angle));
			ms.rotate(Vector3f.ZP.rotationDegrees(4 * MathHelper.sin(t * 0.09F + h.angle)));
			Matrix4f q = ms.getLast().getMatrix();
			float u = (h.fleur + 1F) / CASES, l = s / 2, v = 1F / CASES;
			for (int i = 0; i < 2; i++) {
				float x = i == 0 ? l : 0, z = i == 0 ? 0 : l;
				point(b, q, -x, 0, -z, u, 1, 1, lum);
				point(b, q, x, 0, z, u + v, 1, 1, lum);
				point(b, q, x, s, z, u + v, 0, 1, lum);
				point(b, q, -x, s, -z, u, 0, 1, lum);
			}
			ms.pop();
		}
	}

	/** Un coin d'herbe : le bord du jardin se fond dans le sol. */
	private static void herbe(IVertexBuilder b, Matrix4f m, float x, float y, float z, float u, float v, float rayon, int lum) {
		float a = MathHelper.clamp((rayon - MathHelper.sqrt(x * x + z * z)) / 1.3F, 0, 1);
		point(b, m, x, y, z, u / CASES, v, a, lum);
	}

	private static void point(IVertexBuilder b, Matrix4f m, float x, float y, float z, float u, float v, float a, int lum) {
		b.pos(m, x, y, z).color(1F, 1F, 1F, a).tex(u, v).overlay(OverlayTexture.NO_OVERLAY).lightmap(lum).normal(0, 1, 0).endVertex();
	}
}
