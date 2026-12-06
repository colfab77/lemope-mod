package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.state.StateContainer;
import net.minecraft.state.IntegerProperty;
import net.minecraft.loot.LootParameters;
import net.minecraft.loot.LootContext;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;

/** Feuilles d'arbre fruitier : 0 feuillage, 1 en fleurs, 2 fruits verts, 3 fruits murs (clic droit pour cueillir). */
public class FeuillesFruitierBlock extends LeavesBlock {
	public static final IntegerProperty FRUIT = IntegerProperty.create("fruit", 0, 3);
	public final Arbre arbre;

	public FeuillesFruitierBlock(Arbre a) {
		super(Block.Properties.create(Material.LEAVES).hardnessAndResistance(0.2f).tickRandomly().sound(SoundType.PLANT).notSolid());
		this.arbre = a;
		this.setDefaultState(this.stateContainer.getBaseState().with(DISTANCE, 7).with(PERSISTENT, false).with(FRUIT, 0));
		setRegistryName("feuilles_" + a.id);
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> builder) {
		super.fillStateContainer(builder);
		builder.add(FRUIT);
	}

	@Override
	public boolean ticksRandomly(BlockState state) {
		return true;
	}

	/** Les feuilles se fanent loin du tronc (comme en vanilla) ; sinon elles fleurissent puis donnent des fruits. */
	@Override
	public void randomTick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
		if (!state.get(PERSISTENT) && state.get(DISTANCE) == 7) {
			super.randomTick(state, w, pos, r);
			return;
		}
		int f = state.get(FRUIT);
		if (f < 3 && w.getLight(pos.up()) >= 9 && r.nextInt(f == 0 ? 6 : 4) == 0)
			w.setBlockState(pos, state.with(FRUIT, f + 1), 2);
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity joueur, Hand main, BlockRayTraceResult hit) {
		if (state.get(FRUIT) < 3)
			return ActionResultType.PASS;
		if (!w.isRemote) {
			int n = arbre.fruitsMin + w.rand.nextInt(arbre.fruitsMax - arbre.fruitsMin + 1);
			if (arbre.fruit() != null)
				spawnAsEntity(w, pos, new ItemStack(arbre.fruit(), n));
			w.setBlockState(pos, state.with(FRUIT, 0), 2);
			w.playSound(null, pos, SoundEvents.ITEM_SWEET_BERRIES_PICK_FROM_BUSH, SoundCategory.BLOCKS, 1f, 0.9f + w.rand.nextFloat() * 0.2f);
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	/** Cisailles : le bloc lui-meme. Sinon parfois une pousse ou un baton, et les fruits s'ils sont murs. */
	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		List<ItemStack> l = new ArrayList<>();
		ItemStack outil = builder.get(LootParameters.TOOL);
		Random r = builder.getWorld().rand;
		if (outil != null && outil.getItem() == Items.SHEARS) {
			l.add(new ItemStack(this));
		} else {
			if (r.nextInt(20) == 0 && arbre.pousse() != null)
				l.add(new ItemStack(arbre.pousse()));
			if (r.nextInt(40) == 0)
				l.add(new ItemStack(Items.STICK, 1 + r.nextInt(2)));
		}
		if (state.get(FRUIT) == 3 && arbre.fruit() != null)
			l.add(new ItemStack(arbre.fruit(), arbre.fruitsMin));
		return l;
	}
}
