package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.TortuereineEntity;

/** La Reine des Tortues : V2 fidele au modele du joueur (voir outils/modeles_v3/v2.py). */
@OnlyIn(Dist.CLIENT)
public class TortuereineRendererV3 extends LemopeBossRenderer<TortuereineEntity.CustomEntity> {
	public TortuereineRendererV3(EntityRendererManager renderManager) {
		super(renderManager, "reine_tortue", "reine_tortue", 0.6F);
	}

}
