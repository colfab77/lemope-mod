package net.mcreator.lemopemod.procedures;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.feature.template.Template;
import net.minecraft.world.gen.feature.template.PlacementSettings;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Rotation;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Mirror;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class ArcanumMortemQuandLeJoueurEntreDansLaDimensionProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure ArcanumMortemQuandLeJoueurEntreDansLaDimension!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure ArcanumMortemQuandLeJoueurEntreDansLaDimension!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		if (Lemopemodv2ModVariables.MapVariables.get(world).arcanium_mortem_portail_generation == false) {
			if (world instanceof ServerWorld) {
				Template template = ((ServerWorld) world).getStructureTemplateManager()
						.getTemplateDefaulted(new ResourceLocation("lemopemodv2", "portail_arcanum_mortem"));
				if (template != null) {
					template.func_237144_a_((ServerWorld) world, new BlockPos(entity.getPosX() - 3, entity.getPosY() - 1, entity.getPosZ() - 3),
							new PlacementSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE).setChunk(null).setIgnoreEntities(false),
							((World) world).rand);
				}
			}
			Lemopemodv2ModVariables.MapVariables.get(world).arcanium_mortem_portail_generation = (true);
			Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
		}
		Lemopemodv2ModVariables.MapVariables.get(world).timer_arcanium_mortem_portail = 0;
		Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
	}
}
