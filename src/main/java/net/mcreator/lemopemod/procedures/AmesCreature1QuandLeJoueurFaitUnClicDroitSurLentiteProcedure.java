package net.mcreator.lemopemod.procedures;

import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.SangtereitemItem;
import net.mcreator.lemopemod.item.PotionAmesItem;
import net.mcreator.lemopemod.entity.AmesCreature5Entity;
import net.mcreator.lemopemod.entity.AmesCreature4Entity;
import net.mcreator.lemopemod.entity.AmesCreature3Entity;
import net.mcreator.lemopemod.entity.AmesCreature2Entity;
import net.mcreator.lemopemod.entity.AmesCreature1Entity;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class AmesCreature1QuandLeJoueurFaitUnClicDroitSurLentiteProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure AmesCreature1QuandLeJoueurFaitUnClicDroitSurLentite!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure AmesCreature1QuandLeJoueurFaitUnClicDroitSurLentite!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure AmesCreature1QuandLeJoueurFaitUnClicDroitSurLentite!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure AmesCreature1QuandLeJoueurFaitUnClicDroitSurLentite!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure AmesCreature1QuandLeJoueurFaitUnClicDroitSurLentite!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		Entity entity = (Entity) dependencies.get("entity");
		if (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHeldItemMainhand() : ItemStack.EMPTY).getItem() == Items.GLASS_BOTTLE) {
			if (entity instanceof AmesCreature1Entity.CustomEntity || entity instanceof AmesCreature2Entity.CustomEntity
					|| entity instanceof AmesCreature3Entity.CustomEntity || entity instanceof AmesCreature4Entity.CustomEntity
					|| entity instanceof AmesCreature5Entity.CustomEntity) {
				if (!entity.world.isRemote())
					entity.remove();
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(PotionAmesItem.block));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(SangtereitemItem.block));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
			}
		}
	}
}
