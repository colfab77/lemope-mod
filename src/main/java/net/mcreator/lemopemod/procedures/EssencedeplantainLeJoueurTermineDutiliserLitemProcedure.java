package net.mcreator.lemopemod.procedures;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.IWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.potion.EffectortiePotionEffect;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Random;
import java.util.Map;

public class EssencedeplantainLeJoueurTermineDutiliserLitemProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure EssencedeplantainLeJoueurTermineDutiliserLitem!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure EssencedeplantainLeJoueurTermineDutiliserLitem!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		for (int index0 = 0; index0 < (int) (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 5, 15)); index0++) {
			net.mcreator.lemopemod.outils.Differe.plusTard(world, (int) (3), () -> {
				if (entity instanceof LivingEntity) {
					((LivingEntity) entity).removePotionEffect(EffectortiePotionEffect.potion);
				}
			});
		}
	}
}
