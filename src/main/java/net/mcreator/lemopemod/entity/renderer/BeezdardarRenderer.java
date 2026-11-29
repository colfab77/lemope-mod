package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.BeezdardarEntity;

/** Le Beezdardar, abeille geante (nouveau modele). L'ancien reste dans geo/beezdardar.geo.json. */
@OnlyIn(Dist.CLIENT)
public class BeezdardarRenderer extends LemopeBossRenderer<BeezdardarEntity.CustomEntity> {
	public BeezdardarRenderer(EntityRendererManager renderManager) {
		super(renderManager, "beezdardar_v2", "beezdardar_v2", 0.6F);
	}
}
