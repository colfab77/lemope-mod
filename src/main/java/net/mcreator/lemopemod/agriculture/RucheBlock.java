package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tags.BlockTags;
import net.minecraft.state.StateContainer;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.DirectionProperty;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.loot.LootContext;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.IGrowable;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Random;
import java.util.List;
import java.util.Collections;

/**
 * Ruche d'herboriste : les abeilles butinent les fleurs et les plantes cultivees autour (4 blocs).
 * Elle se remplit de miel (le parfum depend des plantes autour) et aide les cultures voisines a pousser (pollinisation).
 */
public class RucheBlock extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	public static final IntegerProperty MIEL = IntegerProperty.create("miel", 0, 5);

	public RucheBlock() {
		super(Block.Properties.create(Material.WOOD).hardnessAndResistance(0.6f).sound(SoundType.WOOD).tickRandomly());
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH).with(MIEL, 0));
		setRegistryName("ruche_herboriste");
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING, MIEL);
	}

	@Override
	public BlockState getStateForPlacement(BlockItemUseContext ctx) {
		return getDefaultState().with(FACING, ctx.getPlacementHorizontalFacing().getOpposite());
	}

	/** Les fleurs autour : [total, lavande, plantes arcaniques]. */
	static int[] fleurs(World w, BlockPos centre) {
		int[] n = new int[3];
		for (BlockPos p : BlockPos.getAllInBoxMutable(centre.add(-4, -2, -4), centre.add(4, 2, 4))) {
			BlockState s = w.getBlockState(p);
			Block b = s.getBlock();
			ResourceLocation id = b.getRegistryName();
			if (id == null)
				continue;
			String nom = id.getPath();
			boolean fleur = s.isIn(BlockTags.FLOWERS) || b instanceof PlanteBlock && s.get(PlanteBlock.AGE) >= 2
					|| "lemopemodv2".equals(id.getNamespace()) && nom.contains("phase");
			if (!fleur)
				continue;
			n[0]++;
			if (nom.equals("culture_lavande"))
				n[1]++;
			if (nom.equals("culture_orchidee") || nom.equals("culture_lys_givre") || nom.startsWith("fleuredelune") || nom.startsWith("fleureetoile"))
				n[2]++;
		}
		return n;
	}

	@Override
	public void randomTick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
		int[] n = fleurs(w, pos);
		if (n[0] < 3)
			return;
		if (state.get(MIEL) < 5 && r.nextFloat() < 0.5f)
			w.setBlockState(pos, state.with(MIEL, state.get(MIEL) + 1), 2);
		// pollinisation : une culture voisine pousse d'un cran
		BlockPos p = pos.add(r.nextInt(9) - 4, r.nextInt(3) - 1, r.nextInt(9) - 4);
		BlockState s = w.getBlockState(p);
		if (r.nextFloat() < 0.4f && s.getBlock() instanceof IGrowable && !(s.getBlock() instanceof RucheBlock)) {
			IGrowable g = (IGrowable) s.getBlock();
			if (s.getBlock() instanceof net.minecraft.block.CropsBlock && g.canGrow(w, p, s, false)) {
				g.grow(w, r, p, s);
				w.spawnParticle(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0);
			}
		}
		w.spawnParticle(ParticleTypes.FALLING_HONEY, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 2, 0.3, 0, 0.3, 0);
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		ItemStack tenu = j.getHeldItem(main);
		if (tenu.getItem() != Items.GLASS_BOTTLE) {
			if (!w.isRemote && tenu.isEmpty()) {
				int[] n = fleurs(w, pos);
				j.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Ruche : miel " + state.get(MIEL) + "/5" + TextFormatting.GRAY
						+ (n[0] < 3 ? " - il faut au moins 3 fleurs ou plantes autour" : " - " + n[0] + " fleurs butinées")), true);
			}
			return tenu.isEmpty() ? ActionResultType.func_233537_a_(w.isRemote) : ActionResultType.PASS;
		}
		if (state.get(MIEL) < 5)
			return ActionResultType.PASS;
		if (!w.isRemote) {
			int[] n = fleurs(w, pos);
			String miel = n[2] >= 2 ? "miel_arcanique" : n[1] >= 3 ? "miel_lavande" : "miel_fleurs";
			Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", miel));
			if (!j.abilities.isCreativeMode)
				tenu.shrink(1);
			ItemStack pot = new ItemStack(it);
			if (!j.inventory.addItemStackToInventory(pot))
				j.dropItem(pot, false);
			w.setBlockState(pos, state.with(MIEL, 0), 3);
			w.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 1f, 1f);
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		return Collections.singletonList(new ItemStack(this));
	}
}
