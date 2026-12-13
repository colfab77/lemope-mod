package net.mcreator.lemopemod.elfe;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.state.StateContainer;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.DirectionProperty;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.loot.LootContext;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.BlockItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.minecraftforge.registries.ForgeRegistries;

import net.mcreator.lemopemod.itemgroup.ElfesSylveItemGroup;
import net.mcreator.lemopemod.agriculture.BoissonItem;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Random;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Seves et offrandes des elfes (13 decembre 2026).
 * Le collecteur de seve se pose sur le flanc d'une buche et se remplit tout seul ; chaque bois donne sa seve.
 * L'autel des offrandes « mange » seves, fleurs, fruits et recoltes : la faveur des elfes monte, et a 32 il rend un tresor.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class SeveElfes extends Lemopemodv2ModElements.ModElement {
	public static Block collecteur, autel;
	/** bois (morceau du nom de la buche) -> seve. L'ordre compte : « dark_oak » avant « oak ». */
	static final String[][] BOIS = {{"dark_oak", "seve_chene_noir"}, {"spruce", "resine_sapin"}, {"birch", "seve_bouleau"}, {"jungle", "latex_acajou"},
			{"acacia", "gomme_acacia"}, {"crimson", "seve_carmin"}, {"warped", "seve_biscornue"}};
	static final Map<String, Item> SEVES = new HashMap<>();

	public SeveElfes(Lemopemodv2ModElements instance) {
		super(instance, 9427);
	}

	private static Item.Properties p() {
		return new Item.Properties().group(ElfesSylveItemGroup.tab);
	}

	private static EffectInstance fx(net.minecraft.potion.Effect e, int secondes, int niveau) {
		return new EffectInstance(e, secondes * 20, niveau);
	}

	private void seve(String nom, String description, int faim, java.util.function.Supplier<EffectInstance> effet) {
		elements.items.add(() -> {
			Item i = new BoissonItem(nom, p(), description, effet).nourrit(faim);
			SEVES.put(nom, i);
			return i;
		});
	}

	@Override
	public void initElements() {
		seve("seve_chene", "Régénération (20 s)", 2, () -> fx(Effects.REGENERATION, 20, 0));
		seve("seve_bouleau", "Sirop sucré : nourrit, Célérité (2 min)", 6, () -> fx(Effects.HASTE, 120, 0));
		seve("resine_sapin", "Résistance (1 min)", 1, () -> fx(Effects.RESISTANCE, 60, 0));
		seve("latex_acajou", "Saut (2 min)", 1, () -> fx(Effects.JUMP_BOOST, 120, 1));
		seve("gomme_acacia", "Vitesse (2 min)", 2, () -> fx(Effects.SPEED, 120, 0));
		seve("seve_chene_noir", "Vision nocturne (3 min)", 1, () -> fx(Effects.NIGHT_VISION, 180, 0));
		seve("seve_carmin", "Résistance au feu (2 min)", 1, () -> fx(Effects.FIRE_RESISTANCE, 120, 0));
		seve("seve_biscornue", "Chute lente (1 min)", 1, () -> fx(Effects.SLOW_FALLING, 60, 0));
		elements.blocks.add(() -> collecteur = new Collecteur());
		elements.items.add(() -> new BlockItem(collecteur, p()).setRegistryName("collecteur_seve"));
		elements.blocks.add(() -> autel = new AutelOffrandes());
		elements.items.add(() -> new BlockItem(autel, p()).setRegistryName("autel_offrandes"));
	}

	/** La seve que donne la buche (chene par defaut, aussi pour les bois du mod). */
	static Item seveDe(BlockState buche) {
		String n = buche.getBlock().getRegistryName() == null ? "" : buche.getBlock().getRegistryName().getPath();
		for (String[] b : BOIS)
			if (n.contains(b[0]))
				return SEVES.get(b[1]);
		return SEVES.get("seve_chene");
	}

	private static void donner(PlayerEntity j, ItemStack s) {
		if (!j.inventory.addItemStackToInventory(s))
			j.dropItem(s, false);
	}

	/** Petit seau de bois accroche au flanc d'une buche. 0 = vide, 3 = plein. */
	public static class Collecteur extends Block {
		public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
		public static final IntegerProperty NIVEAU = IntegerProperty.create("niveau", 0, 3);
		// FACING = cote vers lequel il regarde ; la buche est derriere
		private static final VoxelShape NORD = Block.makeCuboidShape(5, 3, 10, 11, 10, 16);
		private static final VoxelShape SUD = Block.makeCuboidShape(5, 3, 0, 11, 10, 6);
		private static final VoxelShape OUEST = Block.makeCuboidShape(10, 3, 5, 16, 10, 11);
		private static final VoxelShape EST = Block.makeCuboidShape(0, 3, 5, 6, 10, 11);

		public Collecteur() {
			super(Block.Properties.create(Material.WOOD).hardnessAndResistance(0.8F).sound(SoundType.WOOD).notSolid().tickRandomly());
			setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH).with(NIVEAU, 0));
			setRegistryName("collecteur_seve");
		}

		@Override
		protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
			b.add(FACING, NIVEAU);
		}

		@Override
		public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
			switch (s.get(FACING)) {
				case SOUTH :
					return SUD;
				case WEST :
					return OUEST;
				case EAST :
					return EST;
				default :
					return NORD;
			}
		}

		private static BlockPos buche(BlockState s, BlockPos pos) {
			return pos.offset(s.get(FACING).getOpposite());
		}

		@Override
		public boolean isValidPosition(BlockState s, IWorldReader w, BlockPos pos) {
			return w.getBlockState(buche(s, pos)).isIn(BlockTags.LOGS);
		}

		@Override
		public BlockState getStateForPlacement(BlockItemUseContext ctx) {
			Direction face = ctx.getFace();
			if (!face.getAxis().isHorizontal())
				return null;
			BlockState s = getDefaultState().with(FACING, face);
			return isValidPosition(s, ctx.getWorld(), ctx.getPos()) ? s : null;
		}

		@Override
		public BlockState updatePostPlacement(BlockState s, Direction d, BlockState voisin, IWorld w, BlockPos pos, BlockPos pv) {
			return d == s.get(FACING).getOpposite() && !isValidPosition(s, w, pos)
					? net.minecraft.block.Blocks.AIR.getDefaultState()
					: super.updatePostPlacement(s, d, voisin, w, pos, pv);
		}

		/** Environ 7 minutes pour se remplir. */
		@Override
		public void randomTick(BlockState s, ServerWorld w, BlockPos pos, Random r) {
			int n = s.get(NIVEAU);
			if (n < 3 && r.nextInt(2) == 0 && isValidPosition(s, w, pos)) {
				w.setBlockState(pos, s.with(NIVEAU, n + 1), 2);
				w.playSound(null, pos, SoundEvents.BLOCK_BEEHIVE_DRIP, SoundCategory.BLOCKS, 0.4F, 1.2F);
			}
		}

		@Override
		public ActionResultType onBlockActivated(BlockState s, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
			ItemStack tenu = j.getHeldItem(main);
			if (s.get(NIVEAU) < 3) {
				if (!w.isRemote)
					j.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "La sève coule... (" + s.get(NIVEAU) + " / 3)"), true);
				return ActionResultType.func_233537_a_(w.isRemote);
			}
			if (tenu.getItem() != Items.GLASS_BOTTLE) {
				if (!w.isRemote)
					j.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Plein ! Prends une fiole vide pour recueillir la sève."), true);
				return ActionResultType.func_233537_a_(w.isRemote);
			}
			if (!w.isRemote) {
				Item seve = seveDe(w.getBlockState(buche(s, pos)));
				if (!j.abilities.isCreativeMode)
					tenu.shrink(1);
				donner(j, new ItemStack(seve));
				w.setBlockState(pos, s.with(NIVEAU, 0), 3);
				w.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 1F, 1F);
			}
			return ActionResultType.func_233537_a_(w.isRemote);
		}

		@Override
		public void animateTick(BlockState s, World w, BlockPos pos, Random r) {
			if (s.get(NIVEAU) == 3 && r.nextInt(4) == 0)
				w.addParticle(ParticleTypes.DRIPPING_HONEY, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 0, 0, 0);
		}

		@Override
		public List<ItemStack> getDrops(BlockState s, LootContext.Builder b) {
			List<ItemStack> l = new ArrayList<>();
			l.add(new ItemStack(this));
			return l;
		}
	}

	/** Le tresor des elfes : objet, quantite min, max, poids. */
	private static final Object[][] TRESOR = {{"minecraft:emerald", 2, 5, 20}, {"minecraft:diamond", 1, 2, 6}, {"minecraft:golden_apple", 1, 2, 8},
			{"minecraft:experience_bottle", 3, 8, 12}, {"minecraft:lapis_lazuli", 6, 12, 10}, {"minecraft:name_tag", 1, 1, 4},
			{"minecraft:enchanted_golden_apple", 1, 1, 1}, {"minecraft:totem_of_undying", 1, 1, 1}, {"lemopemodv2:glyphe_vierge", 1, 3, 14},
			{"lemopemodv2:glyphe_ronce", 1, 1, 3}, {"lemopemodv2:glyphe_racines", 1, 1, 3}, {"lemopemodv2:glyphe_floraison", 1, 1, 3},
			{"lemopemodv2:glyphe_eclat", 1, 1, 3}, {"lemopemodv2:glyphe_luciole", 1, 1, 3}, {"lemopemodv2:glyphe_bourrasque", 1, 1, 3},
			{"lemopemodv2:glyphe_seve", 1, 1, 3}, {"lemopemodv2:glyphe_spores", 1, 1, 3}, {"lemopemodv2:arc_sylve", 1, 1, 2}};
	public static final int SEUIL = 32;
	private static final String CLE = "lemope_faveur_elfes";

	/** Ce que vaut une offrande pour les elfes (0 = ils n'en veulent pas). */
	static int valeur(ItemStack s) {
		Item i = s.getItem();
		if (SEVES.containsValue(i))
			return 4;
		if (i == Items.GOLDEN_APPLE || i == Items.GLISTERING_MELON_SLICE || i == Items.GOLDEN_CARROT)
			return 6;
		if (i == Items.HONEY_BOTTLE || i == Items.HONEYCOMB || i == Items.CAKE)
			return 3;
		if (i.isIn(ItemTags.FLOWERS) || i.isIn(ItemTags.SAPLINGS))
			return 1;
		if (i == Items.WHEAT || i == Items.SUGAR_CANE || i == Items.PUMPKIN || i == Items.MELON || i == Items.COCOA_BEANS || i == Items.BAMBOO)
			return 1;
		if (i.isFood() && i.getFood() != null && !i.getFood().isMeat() && i != Items.ROTTEN_FLESH && i != Items.SPIDER_EYE
				&& i != Items.POISONOUS_POTATO)
			return 1;
		return 0;
	}

	private static ItemStack tirer(Random r) {
		int total = 0;
		for (Object[] t : TRESOR)
			total += (Integer) t[3];
		int x = r.nextInt(total);
		for (Object[] t : TRESOR) {
			x -= (Integer) t[3];
			if (x < 0) {
				Item i = ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation((String) t[0]));
				if (i == null || i == Items.AIR)
					return new ItemStack(Items.EMERALD, 3);
				int min = (Integer) t[1], max = (Integer) t[2];
				return new ItemStack(i, min + r.nextInt(max - min + 1));
			}
		}
		return new ItemStack(Items.EMERALD, 3);
	}

	/** Bassin de pierre moussue aux racines lumineuses. Clic droit avec une offrande ; Maj + clic = toute la pile. */
	public static class AutelOffrandes extends Block {
		private static final VoxelShape FORME = VoxelShapes.or(Block.makeCuboidShape(2, 0, 2, 14, 4, 14), Block.makeCuboidShape(4, 4, 4, 12, 9, 12),
				Block.makeCuboidShape(1, 9, 1, 15, 13, 15));

		public AutelOffrandes() {
			super(Block.Properties.create(Material.ROCK).hardnessAndResistance(3F, 8F).sound(SoundType.STONE).setLightLevel(s -> 9).notSolid()
					.setRequiresTool());
			setRegistryName("autel_offrandes");
		}

		@Override
		public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
			return FORME;
		}

		@Override
		public ActionResultType onBlockActivated(BlockState s, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
			ItemStack tenu = j.getHeldItem(main);
			int v = valeur(tenu);
			if (w.isRemote)
				return ActionResultType.SUCCESS;
			int faveur = j.getPersistentData().getInt(CLE);
			if (v == 0) {
				j.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "Faveur des elfes : " + faveur + " / " + SEUIL
						+ TextFormatting.GRAY + " (sèves, fleurs, fruits, récoltes)"), true);
				return ActionResultType.SUCCESS;
			}
			int n = j.isSneaking() ? tenu.getCount() : 1;
			faveur += v * n;
			if (!j.abilities.isCreativeMode)
				tenu.shrink(n);
			ServerWorld sw = (ServerWorld) w;
			sw.spawnParticle(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 6 + 2 * n, 0.3, 0.2, 0.3, 0);
			w.playSound(null, pos, SoundEvents.BLOCK_NOTE_BLOCK_CHIME, SoundCategory.BLOCKS, 1F, 1.2F);
			int tresors = 0;
			while (faveur >= SEUIL && tresors < 8) {
				faveur -= SEUIL;
				tresors++;
				ItemEntity e = new ItemEntity(w, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, tirer(w.rand));
				e.setMotion(0, 0.25, 0);
				w.addEntity(e);
			}
			if (tresors > 0) {
				sw.spawnParticle(ParticleTypes.TOTEM_OF_UNDYING, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 40, 0.4, 0.5, 0.4, 0.3);
				w.playSound(null, pos, SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.BLOCKS, 1F, 1.3F);
				j.sendStatusMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Les elfes te remercient : un trésor apparaît !"), true);
			} else
				j.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "Faveur des elfes : " + faveur + " / " + SEUIL), true);
			j.getPersistentData().putInt(CLE, faveur);
			return ActionResultType.SUCCESS;
		}

		@Override
		public void animateTick(BlockState s, World w, BlockPos pos, Random r) {
			if (r.nextInt(2) == 0)
				w.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.3 + r.nextDouble() * 0.4, pos.getY() + 0.9, pos.getZ() + 0.3 + r.nextDouble() * 0.4,
						0, 0.03, 0);
		}

		@Override
		public List<ItemStack> getDrops(BlockState s, LootContext.Builder b) {
			List<ItemStack> l = new ArrayList<>();
			l.add(new ItemStack(this));
			return l;
		}
	}
}
