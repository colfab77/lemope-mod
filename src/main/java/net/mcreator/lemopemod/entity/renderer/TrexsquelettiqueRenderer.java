package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.TrexsquelettiqueEntity;

/** Le T-Rex Squelettique (nouveau modele). L'ancien reste dans geo/trex_squelettique.geo.json. */
@OnlyIn(Dist.CLIENT)
public class TrexsquelettiqueRenderer extends LemopeBossRenderer<TrexsquelettiqueEntity.CustomEntity> {
	public TrexsquelettiqueRenderer(EntityRendererManager renderManager) {
		super(renderManager, "trex_squelettes", 1.6F);
	}
}
