package net.mcreator.lemopemod.invocation.client;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.invocation.ChainesOs;
import net.mcreator.lemopemod.invocation.ArmesDesMorts;
import net.mcreator.lemopemod.chevalier.client.Pieces;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Des griffes d'os sortent de terre autour de la proie, chacune reliee a elle par une chaine de petits os. */
@OnlyIn(Dist.CLIENT)
public class ChainesOsRendu extends EntityRenderer<ChainesOs> {
	private static final int CHAINES = 6, MAILLONS_MAX = 60;
	/** Longueur d'un maillon, et taille des pieces. */
	private static final float MAILLON = 0.42F, PIXEL = 1 / 16F;

	public ChainesOsRendu(EntityRendererManager m) {
		super(m);
	}

	public static void enregistrer() {
		RenderingRegistry.registerEntityRenderingHandler(ArmesDesMorts.CHAINES, ChainesOsRendu::new);
	}

	@Override
	public ResourceLocation getEntityTexture(ChainesOs e) {
		return Pieces.get("chaine_os").texture;
	}

	@Override
	public boolean shouldRender(ChainesOs e, net.minecraft.client.renderer.culling.ClippingHelper c, double x, double y, double z) {
		return true;
	}

	@Override
	public void render(ChainesOs e, float yaw, float pt, MatrixStack ms, IRenderTypeBuffer buf, int lumiere) {
		Entity p = e.proie();
		if (p == null)
			return;
		float px = (float) (MathHelper.lerp(pt, p.lastTickPosX, p.getPosX()) - e.getPosX()), py = (float) (MathHelper.lerp(pt, p.lastTickPosY, p.getPosY()) - e.getPosY()),
				pz = (float) (MathHelper.lerp(pt, p.lastTickPosZ, p.getPosZ()) - e.getPosZ());
		float sortie = Math.min(1, (e.ticksExisted + pt) / 5F), large = p.getWidth() / 2, rayon = large + 1.1F + (large > 1.2F ? 1.1F * large : 0.15F * large); // les grandes betes ont des ailes qui depassent
		float taille = 1 + Math.min(2F, large * 0.7F);
		for (int k = 0; k < CHAINES; k++) {
			float a = (float) (2 * Math.PI * (k + 0.25F) / CHAINES), cos = MathHelper.cos(a), sin = MathHelper.sin(a);
			// la griffe, courbee vers la proie
			Pieces pieu = Pieces.get("pieu_os");
			ms.push();
			ms.translate(cos * rayon, (sortie - 1) * taille, sin * rayon);
			ms.rotate(Vector3f.YP.rotation((float) Math.PI - a));
			ms.scale(PIXEL * taille, PIXEL * taille, PIXEL * taille);
			pieu.dessiner("arme", ms, buf.getBuffer(RenderType.getEntityCutoutNoCull(pieu.texture)), lumiere, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F, null);
			ms.pop();
			// la chaine : du haut de la griffe au flanc de la proie, l'une plus haut, l'autre plus bas
			float haut = p.getHeight() * (k % 2 == 0 ? 0.75F : 0.45F);
			float x0 = cos * (rayon - 0.3F * taille), y0 = 0.6F * taille, z0 = sin * (rayon - 0.3F * taille);
			chaine(ms, buf, lumiere, x0, y0, z0, px + cos * large * 0.75F - x0, py + haut - y0, pz + sin * large * 0.75F - z0, sortie, taille, e.ticksExisted + pt + k * 7);
		}
	}

	private static void chaine(MatrixStack ms, IRenderTypeBuffer buf, int lumiere, float x, float y, float z, float dx, float dy, float dz, float sortie, float taille,
			float temps) {
		float longueur = MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
		int n = MathHelper.clamp(Math.round(longueur / (MAILLON * taille)), 1, MAILLONS_MAX);
		float plat = MathHelper.sqrt(dx * dx + dz * dz), pas = longueur / n;
		Pieces os = Pieces.get("chaine_os");
		ms.push();
		ms.translate(x, y, z);
		// l'axe des maillons (y) vers la proie
		ms.rotate(Vector3f.YP.rotation((float) MathHelper.atan2(dx, dz)));
		ms.rotate(Vector3f.XP.rotation((float) MathHelper.atan2(plat, dy)));
		for (int i = 0; i < n * sortie; i++) {
			float vibre = 0.03F * MathHelper.sin(temps * 1.7F + i) * MathHelper.sin((float) Math.PI * (i + 0.5F) / n);
			ms.push();
			ms.translate(vibre, (i + 0.5F) * pas, 0);
			ms.rotate(Vector3f.YP.rotationDegrees(i % 2 * 90));
			ms.scale(PIXEL * taille, pas / 5.6F, PIXEL * taille);
			os.dessiner("arme", ms, buf.getBuffer(RenderType.getEntityCutoutNoCull(os.texture)), lumiere, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F, null);
			ms.pop();
		}
		ms.pop();
	}
}
