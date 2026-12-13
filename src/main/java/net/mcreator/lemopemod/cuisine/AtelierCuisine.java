package net.mcreator.lemopemod.cuisine;

import net.minecraftforge.registries.ForgeRegistryEntry;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.event.RegistryEvent;

import net.minecraft.world.World;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.network.PacketBuffer;
import net.minecraft.loot.LootContext;
import net.minecraft.item.crafting.ShapelessRecipe;
import net.minecraft.item.crafting.ShapedRecipe;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.ICraftingRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.state.StateContainer;
import net.minecraft.item.BlockItemUseContext;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.agriculture.Agriculture;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.List;
import java.util.ArrayList;

import com.google.gson.JsonObject;

/**
 * Atelier de cuisine (retour du 12 decembre) : une table dediee pour preparer les plats du mod.
 * Les recettes de plats sont d'un type a part (« lemopemodv2:cuisine_shaped » / « cuisine_shapeless ») :
 * elles ne se font plus a l'etabli, seulement ici. Meme grille 3 x 3 que l'etabli.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class AtelierCuisine extends Lemopemodv2ModElements.ModElement {
	public static final IRecipeType<ICraftingRecipe> TYPE = IRecipeType.register("lemopemodv2:cuisine");
	public static final Serie<Forme> SHAPED = new Serie<>(true);
	public static final Serie<SansForme> SHAPELESS = new Serie<>(false);
	public static Block atelier;
	public static ContainerType<AtelierMenu> menu;

	public AtelierCuisine(Lemopemodv2ModElements instance) {
		super(instance, 9628);
		menu = LemopeMenu.register("atelier_cuisine_menu", AtelierMenu::new);
		SHAPED.setRegistryName("lemopemodv2", "cuisine_shaped");
		SHAPELESS.setRegistryName("lemopemodv2", "cuisine_shapeless");
		FMLJavaModLoadingContext.get().getModEventBus().addGenericListener(IRecipeSerializer.class,
				(RegistryEvent.Register<IRecipeSerializer<?>> e) -> e.getRegistry().registerAll(SHAPED, SHAPELESS));
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> atelier = new AtelierBlock());
		elements.items.add(() -> new BlockItem(atelier, new Item.Properties().group(Agriculture.tab)).setRegistryName("atelier_cuisine"));
	}

	public static class AtelierBlock extends HorizontalBlock {
		AtelierBlock() {
			super(Block.Properties.create(Material.WOOD).hardnessAndResistance(2.5F).sound(SoundType.WOOD));
			setRegistryName("atelier_cuisine");
			setDefaultState(stateContainer.getBaseState().with(HORIZONTAL_FACING, net.minecraft.util.Direction.NORTH));
		}

		@Override
		protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
			b.add(HORIZONTAL_FACING);
		}

		@Override
		public BlockState getStateForPlacement(BlockItemUseContext ctx) {
			return getDefaultState().with(HORIZONTAL_FACING, ctx.getPlacementHorizontalFacing().getOpposite());
		}

		@Override
		public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
			if (!w.isRemote && j instanceof ServerPlayerEntity)
				LemopeMenu.open((ServerPlayerEntity) j, new StringTextComponent("Atelier de cuisine"), pos, AtelierMenu::new);
			return ActionResultType.func_233537_a_(w.isRemote);
		}

		@Override
		public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
			List<ItemStack> l = new ArrayList<>();
			l.add(new ItemStack(this));
			return l;
		}
	}

	// ------------------------------------------------------------------ recettes de l'atelier

	/** Recette avec forme : comme celle de l'etabli, mais du type « cuisine ». */
	public static class Forme extends ShapedRecipe {
		Forme(ShapedRecipe r) {
			super(r.getId(), r.getGroup(), r.getRecipeWidth(), r.getRecipeHeight(), r.getIngredients(), r.getRecipeOutput());
		}

		@Override
		public IRecipeType<?> getType() {
			return TYPE;
		}

		@Override
		public IRecipeSerializer<?> getSerializer() {
			return SHAPED;
		}

		@Override
		public boolean isDynamic() {
			return true; // pas dans le livre de recettes de l'etabli
		}
	}

	/** Recette sans forme, du type « cuisine ». */
	public static class SansForme extends ShapelessRecipe {
		SansForme(ShapelessRecipe r) {
			super(r.getId(), r.getGroup(), r.getRecipeOutput(), r.getIngredients());
		}

		@Override
		public IRecipeType<?> getType() {
			return TYPE;
		}

		@Override
		public IRecipeSerializer<?> getSerializer() {
			return SHAPELESS;
		}

		@Override
		public boolean isDynamic() {
			return true;
		}
	}

	/** Lit et ecrit les recettes de l'atelier avec le lecteur de Minecraft, puis change leur type. */
	public static class Serie<T extends ICraftingRecipe> extends ForgeRegistryEntry<IRecipeSerializer<?>> implements IRecipeSerializer<T> {
		private final boolean forme;

		Serie(boolean forme) {
			this.forme = forme;
		}

		@SuppressWarnings("unchecked")
		@Override
		public T read(ResourceLocation id, JsonObject json) {
			return (T) (forme ? new Forme(IRecipeSerializer.CRAFTING_SHAPED.read(id, json)) : new SansForme(IRecipeSerializer.CRAFTING_SHAPELESS.read(id, json)));
		}

		@SuppressWarnings("unchecked")
		@Override
		public T read(ResourceLocation id, PacketBuffer buf) {
			return (T) (forme ? new Forme(IRecipeSerializer.CRAFTING_SHAPED.read(id, buf)) : new SansForme(IRecipeSerializer.CRAFTING_SHAPELESS.read(id, buf)));
		}

		@Override
		public void write(PacketBuffer buf, T r) {
			if (forme)
				IRecipeSerializer.CRAFTING_SHAPED.write(buf, (ShapedRecipe) r);
			else
				IRecipeSerializer.CRAFTING_SHAPELESS.write(buf, (ShapelessRecipe) r);
		}
	}
}
