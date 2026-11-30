package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.GrandyetiEntity;

/** Le Grand Yeti, boss du Grand Froid (modele fait par outils/yeti/fabriquer.py). */
@OnlyIn(Dist.CLIENT)
public class GrandyetiRenderer extends LemopeBossRenderer<GrandyetiEntity.CustomEntity> {
	public GrandyetiRenderer(EntityRendererManager renderManager) {
		super(renderManager, "grand_yeti", 1.8F);
	}
}
