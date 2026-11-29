package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.EmpereurdessquelettesEntity;

/** L'Empereur des Squelettes (nouveau modele). L'ancien reste dans geo/empereur_des_squelettes.geo.json. */
@OnlyIn(Dist.CLIENT)
public class EmpereurdessquelettesRenderer extends LemopeBossRenderer<EmpereurdessquelettesEntity.CustomEntity> {
	public EmpereurdessquelettesRenderer(EntityRendererManager renderManager) {
		super(renderManager, "empereur_squelettes", 0.8F);
	}
}
