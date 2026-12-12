package net.mcreator.lemopemod.cuivre;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.state.StateContainer;
import net.minecraft.state.BooleanProperty;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.loot.LootContext;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.AxeItem;
import net.minecraft.fluid.Fluids;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Random;
import java.util.List;
import java.util.Collections;

/**
 * Cuivre taille : 4 etapes (brillant, terni, oxyde, vert-de-gris). Il passe tout seul a l'etape suivante avec le temps
 * (environ une demi-heure par etape, deux fois plus vite sous la pluie ou contre de l'eau).
 * Cire d'abeille (ou rayon de miel) : il ne bouge plus. Hache : enleve la cire, sinon gratte une etape.
 */
public class CuivreTailleBlock extends Block {
	public static final BooleanProperty CIRE = BooleanProperty.create("cire");
	public final int stade;

	public CuivreTailleBlock(int stade, Block.Properties p) {
		super(stade < 3 ? p.tickRandomly() : p);
		this.stade = stade;
		setDefaultState(stateContainer.getBaseState().with(CIRE, false));
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(CIRE);
	}

	@Override
	public void randomTick(BlockState s, ServerWorld w, BlockPos pos, Random r) {
		if (stade >= 3 || s.get(CIRE))
			return;
		boolean mouille = w.isRainingAt(pos.up());
		for (Direction d : Direction.values())
			if (w.getFluidState(pos.offset(d)).getFluid().isEquivalentTo(Fluids.WATER))
				mouille = true;
		if (r.nextInt(mouille ? 12 : 25) == 0)
			w.setBlockState(pos, Cuivre.tailles[stade + 1].getDefaultState(), 3);
	}

	/** Gratte une etape (hache, foudre sur un paratonnerre voisin). Rend vrai si quelque chose a change. */
	public static boolean gratter(World w, BlockPos pos, BlockState s) {
		if (!(s.getBlock() instanceof CuivreTailleBlock))
			return false;
		CuivreTailleBlock b = (CuivreTailleBlock) s.getBlock();
		if (s.get(CIRE))
			w.setBlockState(pos, s.with(CIRE, false), 3);
		else if (b.stade > 0)
			w.setBlockState(pos, Cuivre.tailles[b.stade - 1].getDefaultState(), 3);
		else
			return false;
		return true;
	}

	@Override
	public ActionResultType onBlockActivated(BlockState s, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		ItemStack tenu = j.getHeldItem(main);
		boolean cire = tenu.getItem() == Items.HONEYCOMB || tenu.getItem() == Cuivre.item("cire_abeille") && tenu.getItem() != Items.AIR;
		if (cire && !s.get(CIRE)) {
			if (!w.isRemote) {
				w.setBlockState(pos, s.with(CIRE, true), 3);
				if (!j.abilities.isCreativeMode)
					tenu.shrink(1);
				w.playSound(null, pos, SoundEvents.BLOCK_HONEY_BLOCK_PLACE, SoundCategory.BLOCKS, 1f, 1.2f);
			} else
				particules(w, pos);
			return ActionResultType.SUCCESS;
		}
		if (tenu.getItem() instanceof AxeItem && (s.get(CIRE) || stade > 0)) {
			if (!w.isRemote) {
				gratter(w, pos, s);
				tenu.damageItem(1, j, p -> p.sendBreakAnimation(main));
				w.playSound(null, pos, SoundEvents.ITEM_AXE_STRIP, SoundCategory.BLOCKS, 1f, 1.3f);
			} else
				particules(w, pos);
			return ActionResultType.SUCCESS;
		}
		return ActionResultType.PASS;
	}

	private static void particules(World w, BlockPos pos) {
		for (int i = 0; i < 8; i++)
			w.addParticle(ParticleTypes.HAPPY_VILLAGER, pos.getX() + w.rand.nextDouble(), pos.getY() + 1.05, pos.getZ() + w.rand.nextDouble(), 0, 0, 0);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		return Collections.singletonList(new ItemStack(this));
	}
}
