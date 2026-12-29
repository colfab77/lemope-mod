package net.mcreator.lemopemod.utilitaires;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.world.ZonesSansMonstres;

import java.util.Random;

/** Lanterne de veille : la grande soeur de la veilleuse de cuivre. Aucun monstre n'apparait a 48 blocs, et elle eclaire fort. */
public class LanterneVeille extends LanternBlock {
	public static final int RAYON = 48;
	private static final VoxelShape POSEE = VoxelShapes.or(Block.makeCuboidShape(3, 0, 3, 13, 12, 13), Block.makeCuboidShape(6, 12, 6, 10, 15, 10));
	private static final VoxelShape PENDUE = VoxelShapes.or(Block.makeCuboidShape(3, 1, 3, 13, 13, 13), Block.makeCuboidShape(6, 13, 6, 10, 16, 10));

	public LanterneVeille() {
		super(Block.Properties.create(Material.IRON).hardnessAndResistance(3.5f, 12f).sound(SoundType.LANTERN).setLightLevel(s -> 15).notSolid());
		setRegistryName("lanterne_veille");
	}

	@Override
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext c) {
		return s.get(HANGING) ? PENDUE : POSEE;
	}

	@Override
	public void onBlockAdded(BlockState state, World w, BlockPos pos, BlockState ancien, boolean moving) {
		super.onBlockAdded(state, w, pos, ancien, moving);
		if (!w.isRemote)
			w.getPendingBlockTicks().scheduleTick(pos, this, 1);
	}

	@Override
	public void tick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
		ZonesSansMonstres.declarer(w, pos, RAYON);
		w.getPendingBlockTicks().scheduleTick(pos, this, 40);
	}

	@Override
	public void onReplaced(BlockState state, World w, BlockPos pos, BlockState nouveau, boolean moving) {
		if (state.getBlock() != nouveau.getBlock() && !w.isRemote)
			ZonesSansMonstres.retirer(w, pos);
		super.onReplaced(state, w, pos, nouveau, moving);
	}

	/** Un clic montre le bord de la zone, pour savoir ou poser la suivante. */
	@Override
	public ActionResultType onBlockActivated(BlockState s, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult r) {
		if (j instanceof ServerPlayerEntity) {
			for (int i = 0; i < 180; i++) {
				double a = Math.PI * i / 90;
				Utilitaires.etincelle((ServerPlayerEntity) j, pos, pos.getX() + 0.5 + Math.cos(a) * RAYON, pos.getZ() + 0.5 + Math.sin(a) * RAYON);
			}
			Utilitaires.dire(j, TextFormatting.GOLD, "Aucun monstre n'apparaît à " + RAYON + " blocs. Les étincelles montrent le bord.");
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}
}
