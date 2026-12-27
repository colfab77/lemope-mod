package net.mcreator.lemopemod.tortue.client;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.tortue.DardEntity;
import net.mcreator.lemopemod.tortue.ButinsSanctuaire;
import net.mcreator.lemopemod.chevalier.client.Pieces;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Le dard en volume, la pointe dans le sens du vol. Modele : outils/butins_sanctuaire/armes.py. */
@OnlyIn(Dist.CLIENT)
public class DardRendu extends EntityRenderer<DardEntity> {
	private static final float TAILLE = 1 / 14F;

	public DardRendu(EntityRendererManager m) {
		super(m);
	}

	public static void enregistrer() {
		RenderingRegistry.registerEntityRenderingHandler(ButinsSanctuaire.DARD, DardRendu::new);
	}

	@Override
	public ResourceLocation getEntityTexture(DardEntity e) {
		return Pieces.get("dard_lance").texture;
	}

	@Override
	public void render(DardEntity e, float yaw, float pt, MatrixStack ms, IRenderTypeBuffer buf, int lumiere) {
		Pieces p = Pieces.get("dard_lance");
		ms.push();
		ms.rotate(Vector3f.YP.rotationDegrees(MathHelper.lerp(pt, e.prevRotationYaw, e.rotationYaw) - 90));
		ms.rotate(Vector3f.ZP.rotationDegrees(MathHelper.lerp(pt, e.prevRotationPitch, e.rotationPitch) - 90));
		ms.scale(TAILLE, TAILLE, TAILLE);
		p.dessiner("arme", ms, buf.getBuffer(RenderType.getEntityCutoutNoCull(p.texture)), lumiere, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F, null);
		ms.pop();
		super.render(e, yaw, pt, ms, buf, lumiere);
	}
}
