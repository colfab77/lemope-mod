package net.mcreator.lemopemod.plante;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.block.material.Material;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;
import net.minecraft.block.AirBlock;

import java.util.Random;

/** De l'air qui eclaire : le prince de lune le deplace avec lui. Sans prince a cote, il redevient de l'air ordinaire. */
public class LueurDeLune extends AirBlock {
	public LueurDeLune() {
		super(Block.Properties.create(Material.AIR).doesNotBlockMovement().setLightLevel(s -> 14));
		setRegistryName("lueur_de_lune");
	}

	/** On construit et on marche dedans comme dans l'air. */
	public boolean isAir(BlockState state, IBlockReader world, BlockPos pos) {
		return true;
	}

	@Override
	public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState ancien, boolean bouge) {
		world.getPendingBlockTicks().scheduleTick(pos, this, 40);
	}

	@Override
	public void tick(BlockState state, ServerWorld world, BlockPos pos, Random hasard) {
		if (world.getEntitiesWithinAABB(GardienPiquant.class, new AxisAlignedBB(pos).grow(3), GardienPiquant::eclaire).isEmpty())
			world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
		else
			world.getPendingBlockTicks().scheduleTick(pos, this, 40);
	}
}
