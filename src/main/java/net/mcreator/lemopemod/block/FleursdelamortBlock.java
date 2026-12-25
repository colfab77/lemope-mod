
package net.mcreator.lemopemod.block;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.client.util.ITooltipFlag;
import javax.annotation.Nullable;

import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.sort.forge.Transmutation;
import net.mcreator.lemopemod.item.SangtereitemItem;
import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Random;
import java.util.List;
import java.util.Collections;

@Lemopemodv2ModElements.ModElement.Tag
public class FleursdelamortBlock extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:fleursdelamort")
	public static final Block block = null;

	public FleursdelamortBlock(Lemopemodv2ModElements instance) {
		super(instance, 337);
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> new CustomBlock());
		elements.items
				.add(() -> new BlockItem(block, new Item.Properties().group(SquelettetabsItemGroup.tab)).setRegistryName(block.getRegistryName()));
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		RenderTypeLookup.setRenderLayer(block, RenderType.getCutout());
	}

	/**
	 * Façon Botania : la fleur noircit les 8 blocs posés autour d'elle, à sa hauteur, un toutes les 2 secondes.
	 * La liste est celle de la transmutation. Une mort à 4 blocs d'elle noircit tout d'un coup, et laisse parfois
	 * (1 fois sur 6) du sang de terre.
	 */
	@Mod.EventBusSubscriber
	public static class CustomBlock extends Block {
		private static final int PAS = 40, REPOS = 100;
		private static final VoxelShape FORME = Block.makeCuboidShape(3, 0, 3, 13, 15, 13);

		public CustomBlock() {
			super(Block.Properties.create(Material.PLANTS).sound(SoundType.PLANT).hardnessAndResistance(1f, 10f).setLightLevel(s -> 5).tickRandomly()
					.doesNotBlockMovement().notSolid().setOpaque((bs, br, bp) -> false));
			setRegistryName("fleursdelamort");
		}

		@Override
		public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
			return FORME;
		}

		@Override
		public boolean propagatesSkylightDown(BlockState state, IBlockReader reader, BlockPos pos) {
			return true;
		}

		@Override
		public int getOpacity(BlockState state, IBlockReader worldIn, BlockPos pos) {
			return 0;
		}

		@Override
		public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
			List<ItemStack> dropsOriginal = super.getDrops(state, builder);
			if (!dropsOriginal.isEmpty())
				return dropsOriginal;
			return Collections.singletonList(new ItemStack(this, 1));
		}

		@Override
		public void onBlockAdded(BlockState state, World w, BlockPos pos, BlockState ancien, boolean bouge) {
			super.onBlockAdded(state, w, pos, ancien, bouge);
			w.getPendingBlockTicks().scheduleTick(pos, this, PAS);
		}

		/** Les fleurs posées avant cette version se réveillent toutes seules. */
		@Override
		public void randomTick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
			if (!w.getPendingBlockTicks().isTickScheduled(pos, this))
				w.getPendingBlockTicks().scheduleTick(pos, this, PAS);
		}

		@Override
		public void tick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
			boolean fait = false;
			int debut = r.nextInt(9);
			for (int i = 0; i < 9 && !fait; i++) {
				int k = (debut + i) % 9;
				fait = k != 4 && Transmutation.transmuter(w, pos.add(k % 3 - 1, 0, k / 3 - 1));
			}
			if (fait)
				w.playSound(null, pos, SoundEvents.PARTICLE_SOUL_ESCAPE, SoundCategory.BLOCKS, 1F, 0.7F);
			w.getPendingBlockTicks().scheduleTick(pos, this, fait ? PAS : REPOS);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void animateTick(BlockState state, World w, BlockPos pos, Random r) {
			if (r.nextInt(3) == 0)
				w.addParticle(r.nextInt(4) == 0 ? ParticleTypes.SOUL : ParticleTypes.WITCH, pos.getX() + 0.2 + r.nextDouble() * 0.6,
						pos.getY() + 0.5 + r.nextDouble() * 0.5, pos.getZ() + 0.2 + r.nextDouble() * 0.6, 0, 0.02, 0);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable IBlockReader monde, List<ITextComponent> lignes, ITooltipFlag f) {
			super.addInformation(pile, monde, lignes, f);
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Pose-la, puis entoure-la de blocs : elle les noircit."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Une mort près d'elle laisse parfois du sang de terre."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "La liste est dans le guide des crafts (touche K)."));
		}

		@SubscribeEvent
		public static void mort(LivingDeathEvent event) {
			LivingEntity e = event.getEntityLiving();
			if (!(e.world instanceof ServerWorld) || e instanceof ArmorStandEntity)
				return;
			ServerWorld w = (ServerWorld) e.world;
			BlockPos ici = e.getPosition();
			for (BlockPos q : BlockPos.getAllInBoxMutable(ici.add(-4, -3, -4), ici.add(4, 3, 4))) {
				if (w.getBlockState(q).getBlock() != block)
					continue;
				BlockPos fleur = q.toImmutable();
				for (int k = 0; k < 9; k++)
					if (k != 4)
						Transmutation.transmuter(w, fleur.add(k % 3 - 1, 0, k / 3 - 1));
				w.spawnParticle(ParticleTypes.SOUL, fleur.getX() + 0.5, fleur.getY() + 0.7, fleur.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.03);
				if (w.rand.nextInt(6) == 0)
					Block.spawnAsEntity(w, ici, new ItemStack(SangtereitemItem.block));
				return;
			}
		}
	}
}
