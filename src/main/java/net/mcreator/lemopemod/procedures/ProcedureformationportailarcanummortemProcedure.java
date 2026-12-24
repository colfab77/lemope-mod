package net.mcreator.lemopemod.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import net.minecraft.world.IWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.DirectionProperty;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.item.CoopperingotItem;
import net.mcreator.lemopemod.block.BlocportailarcanummortemBlock;
import net.mcreator.lemopemod.block.BlockortieBlock;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;
import java.util.HashMap;

public class ProcedureformationportailarcanummortemProcedure {
	@Mod.EventBusSubscriber
	private static class GlobalTrigger {
		@SubscribeEvent
		public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
			PlayerEntity entity = event.getPlayer();
			if (event.getHand() != entity.getActiveHand() || event.getWorld().isRemote()) {
				return;
			}
			double i = event.getPos().getX();
			double j = event.getPos().getY();
			double k = event.getPos().getZ();
			IWorld world = event.getWorld();
			BlockState state = world.getBlockState(event.getPos());
			Map<String, Object> dependencies = new HashMap<>();
			dependencies.put("x", i);
			dependencies.put("y", j);
			dependencies.put("z", k);
			dependencies.put("world", world);
			dependencies.put("entity", entity);
			dependencies.put("direction", event.getFace());
			dependencies.put("blockstate", state);
			dependencies.put("event", event);
			executeProcedure(dependencies);
		}
	}

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Procedureformationportailarcanummortem!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure Procedureformationportailarcanummortem!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure Procedureformationportailarcanummortem!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure Procedureformationportailarcanummortem!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Procedureformationportailarcanummortem!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		Entity entity = (Entity) dependencies.get("entity");
		if (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHeldItemMainhand() : ItemStack.EMPTY).getItem() == CoopperingotItem.block
				&& (world.getBlockState(new BlockPos(x, y, z))).getBlock() == BlockortieBlock.block
				&& (world.getBlockState(new BlockPos(x + 1, y + 1, z))).getBlock() == BlockortieBlock.block
				&& (world.getBlockState(new BlockPos(x - 1, y + 1, z))).getBlock() == BlockortieBlock.block
				&& (world.getBlockState(new BlockPos(x + 1, y + 2, z))).getBlock() == BlockortieBlock.block
				&& (world.getBlockState(new BlockPos(x - 1, y + 2, z))).getBlock() == BlockortieBlock.block
				&& (world.getBlockState(new BlockPos(x, y + 3, z))).getBlock() == BlockortieBlock.block) {
			world.setBlockState(new BlockPos(x, y + 1, z), BlocportailarcanummortemBlock.block.getDefaultState(), 3);
			world.setBlockState(new BlockPos(x, y + 2, z), BlocportailarcanummortemBlock.block.getDefaultState(), 3);
		}
		if (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHeldItemMainhand() : ItemStack.EMPTY).getItem() == CoopperingotItem.block
				&& (world.getBlockState(new BlockPos(x, y, z))).getBlock() == BlockortieBlock.block
				&& (world.getBlockState(new BlockPos(x, y + 1, z + 1))).getBlock() == BlockortieBlock.block
				&& (world.getBlockState(new BlockPos(x, y + 1, z - 1))).getBlock() == BlockortieBlock.block
				&& (world.getBlockState(new BlockPos(x, y + 2, z + 1))).getBlock() == BlockortieBlock.block
				&& (world.getBlockState(new BlockPos(x, y + 2, z - 1))).getBlock() == BlockortieBlock.block
				&& (world.getBlockState(new BlockPos(x, y + 3, z))).getBlock() == BlockortieBlock.block) {
			world.setBlockState(new BlockPos(x, y + 1, z), BlocportailarcanummortemBlock.block.getDefaultState(), 3);
			try {
				BlockState _bs = world.getBlockState(new BlockPos(x, y + 1, z));
				DirectionProperty _property = (DirectionProperty) _bs.getBlock().getStateContainer().getProperty("facing");
				if (_property != null) {
					world.setBlockState(new BlockPos(x, y + 1, z), _bs.with(_property, Direction.EAST), 3);
				} else {
					world.setBlockState(new BlockPos(x, y + 1, z),
							_bs.with((EnumProperty<Direction.Axis>) _bs.getBlock().getStateContainer().getProperty("axis"), Direction.EAST.getAxis()),
							3);
				}
			} catch (Exception e) {
			}
			world.setBlockState(new BlockPos(x, y + 2, z), BlocportailarcanummortemBlock.block.getDefaultState(), 3);
			try {
				BlockState _bs = world.getBlockState(new BlockPos(x, y + 2, z));
				DirectionProperty _property = (DirectionProperty) _bs.getBlock().getStateContainer().getProperty("facing");
				if (_property != null) {
					world.setBlockState(new BlockPos(x, y + 2, z), _bs.with(_property, Direction.EAST), 3);
				} else {
					world.setBlockState(new BlockPos(x, y + 2, z),
							_bs.with((EnumProperty<Direction.Axis>) _bs.getBlock().getStateContainer().getProperty("axis"), Direction.EAST.getAxis()),
							3);
				}
			} catch (Exception e) {
			}
		}
	}
}
