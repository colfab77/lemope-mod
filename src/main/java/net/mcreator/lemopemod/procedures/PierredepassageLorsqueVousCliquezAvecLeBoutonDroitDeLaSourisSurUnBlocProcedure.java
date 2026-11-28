package net.mcreator.lemopemod.procedures;

import net.minecraft.world.IWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.state.Property;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.block.BlocpierredepassageBlock;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class PierredepassageLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBlocProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency world for procedure PierredepassageLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency x for procedure PierredepassageLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency y for procedure PierredepassageLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency z for procedure PierredepassageLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency entity for procedure PierredepassageLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		Entity entity = (Entity) dependencies.get("entity");
		boolean found = false;
		double sx = 0;
		double sy = 0;
		double sz = 0;
		sx = 0;
		found = (false);
		for (int index0 = 0; index0 < (int) (9); index0++) {
			sy = 0;
			for (int index1 = 0; index1 < (int) (9); index1++) {
				sz = 0;
				for (int index2 = 0; index2 < (int) (9); index2++) {
					if (true) {
						if (entity.rotationPitch < -40) {
							if (!((world.getBlockState(new BlockPos(x + sx, y + sy, z + sz)))
									.getMaterial() == net.minecraft.block.material.Material.AIR
									&& (world.getBlockState(new BlockPos(x + sx, y + sy, z + sz))).getBlock() == Blocks.BEDROCK)) {
								{
									BlockPos _bp = new BlockPos(x, y + sx, z);
									BlockState _bs = BlocpierredepassageBlock.block.getDefaultState();
									BlockState _bso = world.getBlockState(_bp);
									for (Map.Entry<Property<?>, Comparable<?>> entry : _bso.getValues().entrySet()) {
										Property _property = _bs.getBlock().getStateContainer().getProperty(entry.getKey().getName());
										if (_property != null && _bs.get(_property) != null)
											try {
												_bs = _bs.with(_property, (Comparable) entry.getValue());
											} catch (Exception e) {
											}
									}
									world.setBlockState(_bp, _bs, 3);
								}
							}
						} else if (entity.rotationPitch > 40) {
							if (!((world.getBlockState(new BlockPos(x + sx, y - sy, z + sz)))
									.getMaterial() == net.minecraft.block.material.Material.AIR
									&& (world.getBlockState(new BlockPos(x + sx, y + sy, z + sz))).getBlock() == Blocks.BEDROCK)) {
								{
									BlockPos _bp = new BlockPos(x, y - sx, z);
									BlockState _bs = BlocpierredepassageBlock.block.getDefaultState();
									BlockState _bso = world.getBlockState(_bp);
									for (Map.Entry<Property<?>, Comparable<?>> entry : _bso.getValues().entrySet()) {
										Property _property = _bs.getBlock().getStateContainer().getProperty(entry.getKey().getName());
										if (_property != null && _bs.get(_property) != null)
											try {
												_bs = _bs.with(_property, (Comparable) entry.getValue());
											} catch (Exception e) {
											}
									}
									world.setBlockState(_bp, _bs, 3);
								}
							}
						} else if ((entity.getHorizontalFacing()) == Direction.SOUTH) {
							if (!((world.getBlockState(new BlockPos(x + sx, y + sy, z + sz)))
									.getMaterial() == net.minecraft.block.material.Material.AIR
									&& (world.getBlockState(new BlockPos(x + sx, y + sy, z + sz))).getBlock() == Blocks.BEDROCK)) {
								{
									BlockPos _bp = new BlockPos(x, y - 1, z + sx);
									BlockState _bs = BlocpierredepassageBlock.block.getDefaultState();
									BlockState _bso = world.getBlockState(_bp);
									for (Map.Entry<Property<?>, Comparable<?>> entry : _bso.getValues().entrySet()) {
										Property _property = _bs.getBlock().getStateContainer().getProperty(entry.getKey().getName());
										if (_property != null && _bs.get(_property) != null)
											try {
												_bs = _bs.with(_property, (Comparable) entry.getValue());
											} catch (Exception e) {
											}
									}
									world.setBlockState(_bp, _bs, 3);
								}
							}
							if (!((world.getBlockState(new BlockPos(x + sx, y + sy, z + sz)))
									.getMaterial() == net.minecraft.block.material.Material.AIR
									&& (world.getBlockState(new BlockPos(x + sx, y + sy, z + sz))).getBlock() == Blocks.BEDROCK)) {
								{
									BlockPos _bp = new BlockPos(x, y, z + sx);
									BlockState _bs = BlocpierredepassageBlock.block.getDefaultState();
									BlockState _bso = world.getBlockState(_bp);
									for (Map.Entry<Property<?>, Comparable<?>> entry : _bso.getValues().entrySet()) {
										Property _property = _bs.getBlock().getStateContainer().getProperty(entry.getKey().getName());
										if (_property != null && _bs.get(_property) != null)
											try {
												_bs = _bs.with(_property, (Comparable) entry.getValue());
											} catch (Exception e) {
											}
									}
									world.setBlockState(_bp, _bs, 3);
								}
							}
						} else if ((entity.getHorizontalFacing()) == Direction.NORTH) {
							if (!((world.getBlockState(new BlockPos(x + sx, y + sy, z - sz)))
									.getMaterial() == net.minecraft.block.material.Material.AIR
									&& (world.getBlockState(new BlockPos(x + sx, y + sy, z + sz))).getBlock() == Blocks.BEDROCK)) {
								{
									BlockPos _bp = new BlockPos(x, y - 1, z - sx);
									BlockState _bs = BlocpierredepassageBlock.block.getDefaultState();
									BlockState _bso = world.getBlockState(_bp);
									for (Map.Entry<Property<?>, Comparable<?>> entry : _bso.getValues().entrySet()) {
										Property _property = _bs.getBlock().getStateContainer().getProperty(entry.getKey().getName());
										if (_property != null && _bs.get(_property) != null)
											try {
												_bs = _bs.with(_property, (Comparable) entry.getValue());
											} catch (Exception e) {
											}
									}
									world.setBlockState(_bp, _bs, 3);
								}
							}
							if (!((world.getBlockState(new BlockPos(x + sx, y + sy, z - sz)))
									.getMaterial() == net.minecraft.block.material.Material.AIR
									&& (world.getBlockState(new BlockPos(x + sx, y + sy, z + sz))).getBlock() == Blocks.BEDROCK)) {
								{
									BlockPos _bp = new BlockPos(x, y, z - sx);
									BlockState _bs = BlocpierredepassageBlock.block.getDefaultState();
									BlockState _bso = world.getBlockState(_bp);
									for (Map.Entry<Property<?>, Comparable<?>> entry : _bso.getValues().entrySet()) {
										Property _property = _bs.getBlock().getStateContainer().getProperty(entry.getKey().getName());
										if (_property != null && _bs.get(_property) != null)
											try {
												_bs = _bs.with(_property, (Comparable) entry.getValue());
											} catch (Exception e) {
											}
									}
									world.setBlockState(_bp, _bs, 3);
								}
							}
						} else if ((entity.getHorizontalFacing()) == Direction.WEST) {
							if (!((world.getBlockState(new BlockPos(x - sx, y + sy, z + sz)))
									.getMaterial() == net.minecraft.block.material.Material.AIR
									&& (world.getBlockState(new BlockPos(x + sx, y + sy, z + sz))).getBlock() == Blocks.BEDROCK)) {
								{
									BlockPos _bp = new BlockPos(x - sz, y, z);
									BlockState _bs = BlocpierredepassageBlock.block.getDefaultState();
									BlockState _bso = world.getBlockState(_bp);
									for (Map.Entry<Property<?>, Comparable<?>> entry : _bso.getValues().entrySet()) {
										Property _property = _bs.getBlock().getStateContainer().getProperty(entry.getKey().getName());
										if (_property != null && _bs.get(_property) != null)
											try {
												_bs = _bs.with(_property, (Comparable) entry.getValue());
											} catch (Exception e) {
											}
									}
									world.setBlockState(_bp, _bs, 3);
								}
							}
							if (!((world.getBlockState(new BlockPos(x - sx, y + sy, z + sz)))
									.getMaterial() == net.minecraft.block.material.Material.AIR
									&& (world.getBlockState(new BlockPos(x + sx, y + sy, z + sz))).getBlock() == Blocks.BEDROCK)) {
								{
									BlockPos _bp = new BlockPos(x - sz, y - 1, z);
									BlockState _bs = BlocpierredepassageBlock.block.getDefaultState();
									BlockState _bso = world.getBlockState(_bp);
									for (Map.Entry<Property<?>, Comparable<?>> entry : _bso.getValues().entrySet()) {
										Property _property = _bs.getBlock().getStateContainer().getProperty(entry.getKey().getName());
										if (_property != null && _bs.get(_property) != null)
											try {
												_bs = _bs.with(_property, (Comparable) entry.getValue());
											} catch (Exception e) {
											}
									}
									world.setBlockState(_bp, _bs, 3);
								}
							}
						} else if ((entity.getHorizontalFacing()) == Direction.EAST) {
							if (!((world.getBlockState(new BlockPos(x + sx, y + sy, z + sz)))
									.getMaterial() == net.minecraft.block.material.Material.AIR
									&& (world.getBlockState(new BlockPos(x + sx, y + sy, z + sz))).getBlock() == Blocks.BEDROCK)) {
								{
									BlockPos _bp = new BlockPos(x + sz, y, z);
									BlockState _bs = BlocpierredepassageBlock.block.getDefaultState();
									BlockState _bso = world.getBlockState(_bp);
									for (Map.Entry<Property<?>, Comparable<?>> entry : _bso.getValues().entrySet()) {
										Property _property = _bs.getBlock().getStateContainer().getProperty(entry.getKey().getName());
										if (_property != null && _bs.get(_property) != null)
											try {
												_bs = _bs.with(_property, (Comparable) entry.getValue());
											} catch (Exception e) {
											}
									}
									world.setBlockState(_bp, _bs, 3);
								}
							}
							if (!((world.getBlockState(new BlockPos(x + sx, y + sy, z + sz)))
									.getMaterial() == net.minecraft.block.material.Material.AIR
									&& (world.getBlockState(new BlockPos(x + sx, y + sy, z + sz))).getBlock() == Blocks.BEDROCK)) {
								{
									BlockPos _bp = new BlockPos(x + sz, y - 1, z);
									BlockState _bs = BlocpierredepassageBlock.block.getDefaultState();
									BlockState _bso = world.getBlockState(_bp);
									for (Map.Entry<Property<?>, Comparable<?>> entry : _bso.getValues().entrySet()) {
										Property _property = _bs.getBlock().getStateContainer().getProperty(entry.getKey().getName());
										if (_property != null && _bs.get(_property) != null)
											try {
												_bs = _bs.with(_property, (Comparable) entry.getValue());
											} catch (Exception e) {
											}
									}
									world.setBlockState(_bp, _bs, 3);
								}
							}
						}
					}
					found = (true);
					sz = (sz + 1);
				}
				sy = (sy + 1);
			}
			sx = (sx + 1);
		}
	}
}
