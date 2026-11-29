package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.BeezdardarEntity;

/** Le Beezdardar : V2 fidele au modele du joueur (geo/beezdardar.geo.json), texture affinee, dard et collerette. */
@OnlyIn(Dist.CLIENT)
public class BeezdardarRenderer extends LemopeBossRenderer<BeezdardarEntity.CustomEntity> {
	public BeezdardarRenderer(EntityRendererManager renderManager) {
		super(renderManager, "beezdardar_v2", "beezdardar_v2", 0.6F);
	}
}
