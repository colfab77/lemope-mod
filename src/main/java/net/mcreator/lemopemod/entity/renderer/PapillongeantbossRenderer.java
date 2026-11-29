package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.PapillongeantbossEntity;

/** La Reine des ailes, boss papillon (nouveau modele). L'ancien reste dans geo/papillon_geant.geo.json. */
@OnlyIn(Dist.CLIENT)
public class PapillongeantbossRenderer extends LemopeBossRenderer<PapillongeantbossEntity.CustomEntity> {
	public PapillongeantbossRenderer(EntityRendererManager renderManager) {
		super(renderManager, "papillon_boss", "papillon_geant_v2", 1.0F);
	}
}
