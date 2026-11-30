package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.entity.RaptorsquelettiqueEntity;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Le raptor squelette reprend le modele du T-Rex en petit. */
@OnlyIn(Dist.CLIENT)
public class RaptorsquelettiqueRenderer extends LemopeBossRenderer<RaptorsquelettiqueEntity.CustomEntity> {
	public RaptorsquelettiqueRenderer(EntityRendererManager renderManager) {
		super(renderManager, "trex_squelettes", 0.6F);
	}

	@Override
	public void render(RaptorsquelettiqueEntity.CustomEntity entity, float entityYaw, float partialTicks, MatrixStack stack,
			IRenderTypeBuffer bufferIn, int packedLightIn) {
		stack.push();
		stack.scale(0.38F, 0.38F, 0.38F);
		super.render(entity, entityYaw, partialTicks, stack, bufferIn, packedLightIn);
		stack.pop();
	}
}
