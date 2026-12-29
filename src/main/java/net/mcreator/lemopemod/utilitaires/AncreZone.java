package net.mcreator.lemopemod.utilitaires;

import net.minecraftforge.common.world.ForgeChunkManager;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.state.StateContainer;
import net.minecraft.state.IntegerProperty;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.PushReaction;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Random;

/**
 * Ancre de zone : garde le terrain autour d'elle en marche (cultures, fours, machines, betes) meme quand tout le monde est loin.
 * Un clic change la taille : eteinte, 1, 9 ou 25 troncons. Forge retient les troncons avec le monde, au nom de ce bloc.
 */
public class AncreZone extends Block {
	/** 0 : eteinte ; 1, 2, 3 : 1x1, 3x3 ou 5x5 troncons. */
	public static final IntegerProperty TAILLE = IntegerProperty.create("taille", 0, 3);
	private static final VoxelShape FORME = Block.makeCuboidShape(2, 0, 2, 14, 16, 14);

	public AncreZone() {
		super(Block.Properties.create(Material.ROCK).hardnessAndResistance(5f, 1200f).sound(SoundType.STONE).setLightLevel(s -> s.get(TAILLE) > 0 ? 10 : 0)
				.notSolid());
		setDefaultState(stateContainer.getBaseState().with(TAILLE, 2));
		setRegistryName("ancre_zone");
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(TAILLE);
	}

	@Override
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext c) {
		return FORME;
	}

	@Override
	public PushReaction getPushReaction(BlockState s) {
		return PushReaction.BLOCK;
	}

	/** Relache tout ce que cette ancre tenait, puis tient sa nouvelle zone. */
	private static void tenir(ServerWorld w, BlockPos pos, int taille) {
		int cx = pos.getX() >> 4, cz = pos.getZ() >> 4;
		BlockPos p = pos.toImmutable();
		for (int x = -2; x <= 2; x++)
			for (int z = -2; z <= 2; z++)
				ForgeChunkManager.forceChunk(w, "lemopemodv2", p, cx + x, cz + z, Math.max(Math.abs(x), Math.abs(z)) < taille, true);
	}

	@Override
	public void onBlockAdded(BlockState s, World w, BlockPos pos, BlockState ancien, boolean moving) {
		super.onBlockAdded(s, w, pos, ancien, moving);
		if (w instanceof ServerWorld && s != ancien)
			tenir((ServerWorld) w, pos, s.get(TAILLE));
	}

	@Override
	public void onReplaced(BlockState s, World w, BlockPos pos, BlockState nouveau, boolean moving) {
		if (w instanceof ServerWorld && s.getBlock() != nouveau.getBlock())
			tenir((ServerWorld) w, pos, 0);
		super.onReplaced(s, w, pos, nouveau, moving);
	}

	@Override
	public ActionResultType onBlockActivated(BlockState s, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult r) {
		if (j instanceof ServerPlayerEntity) {
			int t = (s.get(TAILLE) + 1) % 4;
			w.setBlockState(pos, s.with(TAILLE, t), 3); // onBlockAdded tient la nouvelle zone
			w.playSound(null, pos, t == 0 ? SoundEvents.BLOCK_BEACON_DEACTIVATE : SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.BLOCKS, 0.6f, 1f + t * 0.15f);
			if (t == 0)
				Utilitaires.dire(j, TextFormatting.GRAY, "Ancre éteinte : cette zone s'endort quand tu t'éloignes.");
			else {
				int cote = (2 * t - 1) * 16, x0 = (pos.getX() >> 4) - t + 1 << 4, z0 = (pos.getZ() >> 4) - t + 1 << 4;
				for (int i = 0; i <= cote; i += 2) {
					Utilitaires.etincelle((ServerPlayerEntity) j, pos, x0 + i, z0);
					Utilitaires.etincelle((ServerPlayerEntity) j, pos, x0 + i, z0 + cote);
					Utilitaires.etincelle((ServerPlayerEntity) j, pos, x0, z0 + i);
					Utilitaires.etincelle((ServerPlayerEntity) j, pos, x0 + cote, z0 + i);
				}
				Utilitaires.dire(j, TextFormatting.AQUA, "Zone de " + cote + " × " + cote + " blocs toujours en marche. Les étincelles montrent le bord.");
			}
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	@Override
	public void animateTick(BlockState s, World w, BlockPos p, Random r) {
		if (s.get(TAILLE) > 0 && r.nextInt(3) == 0)
			w.addParticle(ParticleTypes.PORTAL, p.getX() + 0.5, p.getY() + 0.8, p.getZ() + 0.5, r.nextDouble() - 0.5, r.nextDouble() - 0.3, r.nextDouble() - 0.5);
	}
}
