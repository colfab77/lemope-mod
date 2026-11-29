package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.PapillongeantvioletselleEntity;

/** Papillon geant (nouveau modele, une forme par espece). L'ancien reste dans geo/papillon_geant.geo.json. */
@OnlyIn(Dist.CLIENT)
public class PapillongeantvioletselleRenderer extends LemopeBossRenderer<PapillongeantvioletselleEntity.CustomEntity> {
	public PapillongeantvioletselleRenderer(EntityRendererManager renderManager) {
		super(renderManager, "papillon_violet_selle", "papillon_geant_v2", 0.5F);
	}
}
