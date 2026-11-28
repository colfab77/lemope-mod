package net.mcreator.lemopemod.procedures;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.IWorld;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.SortgenerateurdesqueletteultraagressifnecromancienEntity;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class SortgenerateurdesqueletteultraagressifnecromancienLorsDeLapparitionInitialeDeLentiteProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency world for procedure SortgenerateurdesqueletteultraagressifnecromancienLorsDeLapparitionInitialeDeLentite!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency entity for procedure SortgenerateurdesqueletteultraagressifnecromancienLorsDeLapparitionInitialeDeLentite!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		if (entity instanceof SortgenerateurdesqueletteultraagressifnecromancienEntity.CustomEntity) {
			((SortgenerateurdesqueletteultraagressifnecromancienEntity.CustomEntity) entity).animationprocedure = "tick";
		}
		new Object() {
			private int ticks = 0;
			private float waitTicks;
			private IWorld world;

			public void start(IWorld world, int waitTicks) {
				this.waitTicks = waitTicks;
				MinecraftForge.EVENT_BUS.register(this);
				this.world = world;
			}

			@SubscribeEvent
			public void tick(TickEvent.ServerTickEvent event) {
				if (event.phase == TickEvent.Phase.END) {
					this.ticks += 1;
					if (this.ticks >= this.waitTicks)
						run();
				}
			}

			private void run() {
				if (!entity.world.isRemote())
					entity.remove();
				MinecraftForge.EVENT_BUS.unregister(this);
			}
		}.start(world, (int) 100);
	}
}
