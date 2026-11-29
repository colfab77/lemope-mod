package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.ReinedessquelettesEntity;

/** La Reine des Squelettes (nouveau modele). L'ancien reste dans geo/reine_des_squelettes.geo.json. */
@OnlyIn(Dist.CLIENT)
public class ReinedessquelettesRenderer extends LemopeBossRenderer<ReinedessquelettesEntity.CustomEntity> {
	public ReinedessquelettesRenderer(EntityRendererManager renderManager) {
		super(renderManager, "reine_squelettes", 0.9F);
	}
}
