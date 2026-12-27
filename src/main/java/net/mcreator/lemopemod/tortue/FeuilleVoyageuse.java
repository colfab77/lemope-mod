package net.mcreator.lemopemod.tortue;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.fluid.Fluids;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Random;

/** La feuille qui pousse sur l'eau sous les bottes du voyageur au lotus. Elle fane toute seule des qu'il est parti. */
public class FeuilleVoyageuse extends Block {
	private static final VoxelShape FORME = Block.makeCuboidShape(0, 0, 0, 16, 1, 16);
	/** Combien de tics entre deux regards : quelqu'un marche-t-il encore dessus ? */
	private static final int VIE = 40;

	FeuilleVoyageuse() {
		super(Block.Properties.create(Material.PLANTS).zeroHardnessAndResistance().sound(SoundType.WET_GRASS).notSolid().noDrops());
	}

	/** Une feuille peut-elle pousser ici ? De l'air, juste au-dessus d'une eau calme. */
	static boolean possible(World w, BlockPos p) {
		return w.isAirBlock(p) && w.getFluidState(p.down()).getFluid() == Fluids.WATER && w.getBlockState(p.down()).getCollisionShape(w, p.down()).isEmpty();
	}

	static void pousser(ServerWorld w, BlockPos p) {
		w.setBlockState(p, Voyageur.feuille.getDefaultState(), 2);
		w.getPendingBlockTicks().scheduleTick(p, Voyageur.feuille, VIE + w.rand.nextInt(20));
	}

	@Override
	public VoxelShape getShape(BlockState etat, IBlockReader w, BlockPos p, ISelectionContext c) {
		return FORME;
	}

	@Override
	public boolean isValidPosition(BlockState etat, IWorldReader w, BlockPos p) {
		return w.getFluidState(p.down()).getFluid() == Fluids.WATER;
	}

	@Override
	public void tick(BlockState etat, ServerWorld w, BlockPos p, Random r) {
		PlayerEntity j = w.getClosestPlayer(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 3, e -> Voyageur.porte((PlayerEntity) e, EquipmentSlotType.FEET));
		if (j != null && isValidPosition(etat, w, p)) {
			w.getPendingBlockTicks().scheduleTick(p, this, 20 + r.nextInt(10));
			return;
		}
		w.setBlockState(p, net.minecraft.block.Blocks.AIR.getDefaultState(), 2);
		w.spawnParticle(ParticleTypes.SPLASH, p.getX() + 0.5, p.getY() + 0.1, p.getZ() + 0.5, 4, 0.3, 0, 0.3, 0);
	}

	/** Comme un nenuphar : un bateau passe a travers. */
	@Override
	public void onEntityCollision(BlockState etat, World w, BlockPos p, Entity e) {
		if (w instanceof ServerWorld && e instanceof BoatEntity)
			w.destroyBlock(p, false, e);
	}
}
