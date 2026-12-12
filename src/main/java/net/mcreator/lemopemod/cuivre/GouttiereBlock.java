package net.mcreator.lemopemod.cuivre;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.CauldronBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.boissons.CuveBlock;
import net.mcreator.lemopemod.agriculture.ChaudronBlock;

import java.util.Random;
import java.util.List;
import java.util.Collections;

/**
 * Gouttiere de cuivre : posee au-dessus d'un chaudron (normal ou d'herboriste) ou d'une cuve de brassage, elle les remplit d'eau
 * quand il pleut sur elle.
 */
public class GouttiereBlock extends Block {
	private static final VoxelShape FORME = VoxelShapes.or(Block.makeCuboidShape(0, 12, 0, 16, 16, 16), Block.makeCuboidShape(6.5, 6, 6.5, 9.5, 12, 9.5));

	public GouttiereBlock() {
		super(Block.Properties.create(Material.IRON).hardnessAndResistance(2f, 6f).sound(SoundType.METAL).notSolid().tickRandomly());
	}

	@Override
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos pos, ISelectionContext c) {
		return FORME;
	}

	@Override
	public void randomTick(BlockState s, ServerWorld w, BlockPos pos, Random r) {
		if (!w.isRainingAt(pos.up()))
			return;
		BlockPos bas = pos.down();
		BlockState d = w.getBlockState(bas);
		Block b = d.getBlock();
		boolean rempli = false;
		if (b instanceof CauldronBlock && d.get(CauldronBlock.LEVEL) < 3) {
			((CauldronBlock) b).setWaterLevel(w, bas, d, d.get(CauldronBlock.LEVEL) + 1);
			rempli = true;
		} else if (b instanceof CuveBlock && d.get(CuveBlock.ETAT) == 0) {
			w.setBlockState(bas, d.with(CuveBlock.ETAT, 1), 3);
			rempli = true;
		} else if (b instanceof ChaudronBlock && d.get(ChaudronBlock.CONTENU) == 0) {
			w.setBlockState(bas, d.with(ChaudronBlock.CONTENU, 1), 3);
			rempli = true;
		}
		if (rempli)
			w.playSound(null, bas, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 0.5f, 1.2f);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void animateTick(BlockState s, World w, BlockPos pos, Random r) {
		if (w.isRainingAt(pos.up()) && r.nextInt(3) == 0)
			w.addParticle(ParticleTypes.DRIPPING_WATER, pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5, 0, 0, 0);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		return Collections.singletonList(new ItemStack(this));
	}
}
