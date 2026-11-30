package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.BeezdardarEntity;

/** Le Beezdardar : premiere version de Claude (v1). La version amelioree reste en stockage : fichiers beezdardar_v2. */
@OnlyIn(Dist.CLIENT)
public class BeezdardarRenderer extends LemopeBossRenderer<BeezdardarEntity.CustomEntity> {
	public BeezdardarRenderer(EntityRendererManager renderManager) {
		super(renderManager, "beezdardar_v1", "beezdardar_v1", 0.6F);
	}
}
