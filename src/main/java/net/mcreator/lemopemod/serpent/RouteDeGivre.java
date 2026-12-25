package net.mcreator.lemopemod.serpent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.state.StateContainer;
import net.minecraft.state.IntegerProperty;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Random;

/** La glace que laissent les serpents des glaces montes : elle porte six secondes, puis rend l'air, l'eau ou la lave d'avant. */
@Lemopemodv2ModElements.ModElement.Tag
public class RouteDeGivre extends Lemopemodv2ModElements.ModElement {
	private static final int DUREE = 120;
	public static Block glace;

	public RouteDeGivre(Lemopemodv2ModElements instance) {
		super(instance, 9660);
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> glace = new Glace());
	}

	public static class Glace extends Block {
		/** Ce qui revient quand elle fond : 0 = rien, 1 = eau, 2 = lave. */
		public static final IntegerProperty FLUIDE = IntegerProperty.create("fluide", 0, 2);

		public Glace() {
			super(Block.Properties.create(Material.PACKED_ICE).hardnessAndResistance(0.3F).sound(SoundType.GLASS).noDrops().tickRandomly());
			setDefaultState(stateContainer.getBaseState().with(FLUIDE, 0));
			setRegistryName("route_de_givre");
		}

		@Override
		protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
			b.add(FLUIDE);
		}

		@Override
		public void onBlockAdded(BlockState s, World w, BlockPos pos, BlockState ancien, boolean deplace) {
			if (!w.isRemote)
				w.getPendingBlockTicks().scheduleTick(pos, this, DUREE + w.rand.nextInt(20));
		}

		@Override
		public void tick(BlockState s, ServerWorld w, BlockPos pos, Random r) {
			// tant qu'un serpent monte se tient dessus, elle tient
			if (!w.getEntitiesWithinAABB(GrandSerpentEntity.class, new AxisAlignedBB(pos).grow(4), x -> x.isBeingRidden()).isEmpty()) {
				w.getPendingBlockTicks().scheduleTick(pos, this, 30);
				return;
			}
			int f = s.get(FLUIDE);
			w.setBlockState(pos, (f == 1 ? Blocks.WATER : f == 2 ? Blocks.LAVA : Blocks.AIR).getDefaultState(), 3);
		}

		/** Securite : si le minuteur a ete perdu, on en remet un. */
		@Override
		public void randomTick(BlockState s, ServerWorld w, BlockPos pos, Random r) {
			if (!w.getPendingBlockTicks().isTickScheduled(pos, this))
				w.getPendingBlockTicks().scheduleTick(pos, this, 40);
		}
	}
}
