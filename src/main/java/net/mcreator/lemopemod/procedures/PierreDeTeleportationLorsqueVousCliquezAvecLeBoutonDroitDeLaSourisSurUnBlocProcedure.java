package net.mcreator.lemopemod.procedures;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.IWorld;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;
import java.util.Collections;

public class PierreDeTeleportationLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBlocProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency world for procedure PierreDeTeleportationLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency x for procedure PierreDeTeleportationLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency y for procedure PierreDeTeleportationLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency z for procedure PierreDeTeleportationLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency entity for procedure PierreDeTeleportationLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("itemstack") == null) {
			if (!dependencies.containsKey("itemstack"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency itemstack for procedure PierreDeTeleportationLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		Entity entity = (Entity) dependencies.get("entity");
		ItemStack itemstack = (ItemStack) dependencies.get("itemstack");
		double PosX = 0;
		double PosY = 0;
		double PosZ = 0;
		if (entity.isSneaking() == true || entity.getPersistentData().getBoolean("StoneOk") == false) {
			entity.getPersistentData().putDouble("PosX", x);
			entity.getPersistentData().putDouble("PosY", (y + 1));
			entity.getPersistentData().putDouble("PosZ", z);
			PosX = (entity.getPosX());
			PosY = (entity.getPosY() + 1);
			PosZ = (entity.getPosZ());
			if (world instanceof ServerWorld) {
				((ServerWorld) world).spawnParticle(ParticleTypes.PORTAL, x, y, z, (int) 20, 3, 3, 3, 1);
			}
			entity.getPersistentData().putBoolean("StoneOk", (true));
		} else {
			{
				Entity _ent = entity;
				_ent.setPositionAndUpdate(PosX, PosY, PosZ);
				if (_ent instanceof ServerPlayerEntity) {
					((ServerPlayerEntity) _ent).connection.setPlayerLocation(PosX, PosY, PosZ, _ent.rotationYaw, _ent.rotationPitch,
							Collections.emptySet());
				}
			}
			{
				Entity _ent = entity;
				_ent.setPositionAndUpdate((entity.getPersistentData().getDouble("PosX")), (entity.getPersistentData().getDouble("PosY")),
						(entity.getPersistentData().getDouble("PosZ")));
				if (_ent instanceof ServerPlayerEntity) {
					((ServerPlayerEntity) _ent).connection.setPlayerLocation((entity.getPersistentData().getDouble("PosX")),
							(entity.getPersistentData().getDouble("PosY")), (entity.getPersistentData().getDouble("PosZ")), _ent.rotationYaw,
							_ent.rotationPitch, Collections.emptySet());
				}
			}
			if (entity instanceof PlayerEntity)
				((PlayerEntity) entity).getCooldownTracker().setCooldown(itemstack.getItem(), (int) 15);
		}
	}
}
