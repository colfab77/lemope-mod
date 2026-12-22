package net.mcreator.lemopemod.nord;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.state.StateContainer;
import net.minecraft.state.IntegerProperty;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Random;

/** La trace de l'escargot polaire : la glace couverte de bave ne glisse plus, puis redevient la glace d'origine (une minute). */
@Lemopemodv2ModElements.ModElement.Tag
public class BaveEscargot extends Lemopemodv2ModElements.ModElement {
	private static final int DUREE = 1200;
	public static Block glaceBaveuse;

	public BaveEscargot(Lemopemodv2ModElements instance) {
		super(instance, 9454);
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> glaceBaveuse = new GlaceBaveuse());
	}

	/** Couvre de bave les blocs de glace d'un carre de 3 x 3 sous la bete. */
	public static void tracer(World w, BlockPos centre) {
		for (int dx = -1; dx <= 1; dx++)
			for (int dz = -1; dz <= 1; dz++) {
				BlockPos p = centre.add(dx, 0, dz);
				Block b = w.getBlockState(p).getBlock();
				int o = b == Blocks.ICE ? 0 : b == Blocks.PACKED_ICE ? 1 : b == Blocks.BLUE_ICE ? 2 : -1;
				if (o >= 0)
					w.setBlockState(p, glaceBaveuse.getDefaultState().with(GlaceBaveuse.ORIGINE, o), 3);
			}
	}

	public static class GlaceBaveuse extends Block {
		/** 0 = glace, 1 = glace compactee, 2 = glace bleue. */
		public static final IntegerProperty ORIGINE = IntegerProperty.create("origine", 0, 2);

		public GlaceBaveuse() {
			super(Block.Properties.create(Material.PACKED_ICE).hardnessAndResistance(0.5F).sound(SoundType.SLIME).noDrops().tickRandomly());
			setDefaultState(stateContainer.getBaseState().with(ORIGINE, 0));
			setRegistryName("glace_baveuse");
		}

		@Override
		protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
			b.add(ORIGINE);
		}

		@Override
		public void onBlockAdded(BlockState s, World w, BlockPos pos, BlockState ancien, boolean deplace) {
			if (!w.isRemote)
				w.getPendingBlockTicks().scheduleTick(pos, this, DUREE);
		}

		@Override
		public void tick(BlockState s, ServerWorld w, BlockPos pos, Random r) {
			int o = s.get(ORIGINE);
			w.setBlockState(pos, (o == 0 ? Blocks.ICE : o == 1 ? Blocks.PACKED_ICE : Blocks.BLUE_ICE).getDefaultState(), 3);
		}

		/** Securite : si le minuteur a ete perdu, on en remet un. */
		@Override
		public void randomTick(BlockState s, ServerWorld w, BlockPos pos, Random r) {
			if (!w.getPendingBlockTicks().isTickScheduled(pos, this))
				w.getPendingBlockTicks().scheduleTick(pos, this, 100);
		}
	}
}
