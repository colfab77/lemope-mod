package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.IgrogneEntity;

/** L'Igrogne, tigre sauvage (nouveau modele). L'ancien reste dans geo/igrogne.geo.json. */
@OnlyIn(Dist.CLIENT)
public class IgrogneRenderer extends LemopeBossRenderer<IgrogneEntity.CustomEntity> {
	public IgrogneRenderer(EntityRendererManager renderManager) {
		super(renderManager, "igrogne_v2", "igrogne_v2", 0.7F);
	}
}
