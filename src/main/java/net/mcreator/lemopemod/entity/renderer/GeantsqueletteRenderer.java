package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.GeantsqueletteEntity;

/** Le Geant d'Os (nouveau modele). L'ancien reste dans geo/geant_squelette.geo.json. */
@OnlyIn(Dist.CLIENT)
public class GeantsqueletteRenderer extends LemopeBossRenderer<GeantsqueletteEntity.CustomEntity> {
	public GeantsqueletteRenderer(EntityRendererManager renderManager) {
		super(renderManager, "geant_os", 1.6F);
	}
}
