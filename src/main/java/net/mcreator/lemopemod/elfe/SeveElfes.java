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
import net.minecraft.state.BooleanProperty;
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
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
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
	/** Les blocs du cercle une fois eveille (retour du 16 decembre : « que les blocs changent pour devenir plus elfiques »). */
	public static Block pierreSylve, pierreSylveSculptee, boisSylve, portailSylve;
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
		// pas d'objet : ces blocs n'existent que dans un cercle eveille, et rendent le bloc d'origine quand on les casse
		elements.blocks.add(() -> pierreSylve = new BlocSylve("pierre_sylve", Material.ROCK, SoundType.STONE, 1.5F, null));
		elements.blocks.add(() -> pierreSylveSculptee = new BlocSylve("pierre_sylve_sculptee", Material.ROCK, SoundType.STONE, 1.5F, null));
		elements.blocks.add(() -> boisSylve = new BlocSylve("bois_sylve", Material.WOOD, SoundType.WOOD, 2F, BlockTags.LOGS));
		elements.blocks.add(() -> portailSylve = new PortailSylve());
	}

	/** La seve que donne la buche (chene par defaut, aussi pour les bois du mod). */
	public static Item seveDe(BlockState buche) {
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
			return estBuche(w.getBlockState(buche(s, pos)));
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
		return plante(i) ? 1 : 0;
	}

	/** Toutes les plantes et graines : celles du mod (lavande, sauge, ortie...) et celles de Minecraft (retour du 13 decembre). */
	static boolean plante(Item i) {
		if (net.mcreator.lemopemod.invocation.GoalFermier.estGraine(i))
			return true;
		for (net.mcreator.lemopemod.agriculture.Espece e : net.mcreator.lemopemod.agriculture.Espece.values())
			if (e.produit() == i || e.graine() == i)
				return true;
		net.minecraft.util.ResourceLocation id = i.getRegistryName();
		if (id == null)
			return false;
		for (String[] a : net.mcreator.lemopemod.agriculture.Croisements.ANCIENNES)
			if (id.getPath().equals(a[0]))
				return true;
		return i == Items.NETHER_WART || i == Items.KELP || i == Items.SEAGRASS || i == Items.VINE || i == Items.LILY_PAD || i == Items.CACTUS
				|| i.isIn(ItemTags.LEAVES);
	}

	/**
	 * Le cercle des offrandes (retour du 13 decembre au soir : « un portail type structure, comme celui de l'End,
	 * avec plusieurs blocs differents qui font un motif »). Vu de dessus, au niveau de l'autel :
	 *
	 * <pre>
	 *  B M C M B     B = buche (colonne de 2 de haut)
	 *  M f f f M     M = briques de pierre moussues
	 *  C f A f C     C = briques de pierre sculptees
	 *  M f f f M     f = fleur (sur herbe ou terre)
	 *  B M C M B     A = l'autel des offrandes
	 * </pre>
	 *
	 * Renvoie ce qui manque, ou null si tout y est.
	 */
	static String manque(IBlockReader w, BlockPos pos) {
		int buches = 0, moussues = 0, sculptees = 0, fleurs = 0;
		for (int dx = -2; dx <= 2; dx++)
			for (int dz = -2; dz <= 2; dz++) {
				if (dx == 0 && dz == 0)
					continue;
				BlockPos q = pos.add(dx, 0, dz);
				BlockState b = w.getBlockState(q);
				int ax = Math.abs(dx), az = Math.abs(dz);
				if (ax <= 1 && az <= 1) {
					if (b.isIn(BlockTags.FLOWERS) || b.getBlock() == portailSylve)
						fleurs++;
				} else if (ax == 2 && az == 2) {
					if (estBuche(b) && estBuche(w.getBlockState(q.up())))
						buches++;
				} else if (ax == 0 || az == 0) {
					if (b.getBlock() == Blocks.CHISELED_STONE_BRICKS || b.getBlock() == pierreSylveSculptee)
						sculptees++;
				} else if (b.getBlock() == Blocks.MOSSY_STONE_BRICKS || b.getBlock() == pierreSylve)
					moussues++;
			}
		StringBuilder m = new StringBuilder();
		ajouter(m, 8 - fleurs, "fleur(s) autour de l'autel");
		ajouter(m, 4 - sculptees, "brique(s) sculptée(s) au milieu des côtés");
		ajouter(m, 8 - moussues, "brique(s) moussue(s)");
		ajouter(m, 4 - buches, "colonne(s) de 2 bûches dans les coins");
		return m.length() == 0 ? null : m.toString();
	}

	private static boolean estBuche(BlockState b) {
		return b.isIn(BlockTags.LOGS) || b.getBlock() == boisSylve;
	}

	/**
	 * Le cercle entier s'eveille (retour du 16 decembre) : ses pierres et ses buches deviennent elfiques, les fleurs
	 * deviennent un portail de lumiere, et la vasque de l'autel prend la pierre de la Sylve. Des qu'il manque un bloc
	 * (ou si l'on casse l'autel), TOUT redevient comme avant : chaque bloc elfique garde en memoire le bloc qu'il
	 * remplace et ne rend que lui quand on le casse. On ne peut donc pas « farmer » les blocs eveilles.
	 */
	static void verifier(ServerWorld w, BlockPos pos, BlockState s) {
		boolean entier = manque(w, pos) == null;
		if (entier == s.get(AutelOffrandes.EVEILLE)) {
			if (entier)
				transformer(w, pos); // un bloc remplace pendant que le cercle restait entier
			return;
		}
		w.setBlockState(pos, s.with(AutelOffrandes.EVEILLE, entier), 3);
		if (!entier) {
			retablir(w, pos);
			w.playSound(null, pos, SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.BLOCKS, 0.8F, 1.4F);
			return;
		}
		transformer(w, pos);
		w.playSound(null, pos, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.BLOCKS, 1F, 1.3F);
		w.playSound(null, pos, SoundEvents.BLOCK_NOTE_BLOCK_CHIME, SoundCategory.BLOCKS, 1F, 0.8F);
		w.spawnParticle(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 40, 2.0, 0.6, 2.0, 0.05);
		for (PlayerEntity j : w.getPlayers())
			if (j.getDistanceSq(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5) < 32 * 32)
				j.sendStatusMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Le cercle des offrandes s'éveille : la Sylve l'a reconnu !"), true);
	}

	private static void transformer(ServerWorld w, BlockPos pos) {
		for (int dx = -2; dx <= 2; dx++)
			for (int dz = -2; dz <= 2; dz++) {
				if (dx == 0 && dz == 0)
					continue;
				int ax = Math.abs(dx), az = Math.abs(dz);
				BlockPos q = pos.add(dx, 0, dz);
				BlockState b = w.getBlockState(q);
				if (ax < 2 && az < 2) {
					if (b.isIn(BlockTags.FLOWERS))
						changer(w, q, portailSylve, b);
				} else if (ax == 2 && az == 2) {
					for (int h = 0; h < 2; h++)
						if (w.getBlockState(q.up(h)).isIn(BlockTags.LOGS))
							changer(w, q.up(h), boisSylve, w.getBlockState(q.up(h)));
				} else if (b.getBlock() == Blocks.CHISELED_STONE_BRICKS)
					changer(w, q, pierreSylveSculptee, b);
				else if (b.getBlock() == Blocks.MOSSY_STONE_BRICKS)
					changer(w, q, pierreSylve, b);
			}
	}

	/** Tout bloc elfique du cercle redevient le bloc qu'il remplacait. */
	static void retablir(ServerWorld w, BlockPos pos) {
		for (int dx = -2; dx <= 2; dx++)
			for (int dz = -2; dz <= 2; dz++)
				for (int h = 0; h < 2; h++) {
					BlockPos q = pos.add(dx, h, dz);
					BlockState b = w.getBlockState(q);
					if (b.getBlock() instanceof BlocSylve)
						remettre(w, q, ((BlocSylve) b.getBlock()).origine(b));
					else if (b.getBlock() instanceof PortailSylve)
						remettre(w, q, PortailSylve.origine(b));
				}
	}

	/** Remet le bloc exact d'origine (memoire du cercle), sinon celui que le bloc elfique a garde en numero. */
	private static void remettre(ServerWorld w, BlockPos q, BlockState secours) {
		BlockState o = MemoireCercle.lire(w, q);
		MemoireCercle.oublier(w, q);
		if (o == null)
			o = secours;
		if (o.getBlock() instanceof net.minecraft.block.DoublePlantBlock) {
			// une grande fleur : on repose ses deux moities si la place du haut est libre
			if (w.isAirBlock(q.up())) {
				((net.minecraft.block.DoublePlantBlock) o.getBlock()).placeAt(w, q, 3);
				return;
			}
			o = Blocks.POPPY.getDefaultState();
		}
		w.setBlockState(q, o, 3);
	}

	/** Ce qu'un bloc elfique du cercle rend quand on le casse : le bloc exact qu'il remplace. */
	static void rendreOrigine(World w, BlockPos pos, BlockState s, BlockState nouveau) {
		if (w.isRemote || !nouveau.isAir() || !(w instanceof ServerWorld))
			return;
		ServerWorld sw = (ServerWorld) w;
		BlockState o = MemoireCercle.lire(sw, pos);
		MemoireCercle.oublier(sw, pos);
		if (o == null)
			o = s.getBlock() instanceof BlocSylve ? ((BlocSylve) s.getBlock()).origine(s) : PortailSylve.origine(s);
		Block.spawnAsEntity(w, pos, new ItemStack(o.getBlock()));
	}

	private static void changer(ServerWorld w, BlockPos q, Block nouveau, BlockState ancien) {
		BlockState n = nouveau instanceof BlocSylve
				? ((BlocSylve) nouveau).avecOrigine(ancien)
				: PortailSylve.avecOrigine(nouveau.getDefaultState(), ancien);
		MemoireCercle.noter(w, q, ancien);
		w.setBlockState(q, n, 3);
		w.spawnParticle(ParticleTypes.END_ROD, q.getX() + 0.5, q.getY() + 1.0, q.getZ() + 0.5, 3, 0.3, 0.2, 0.3, 0.01);
	}

	/** Le n-ieme bloc (par nom) d'un tag : c'est ainsi qu'un bloc elfique se souvient du bois ou de la fleur d'origine. */
	static int indexDans(net.minecraft.tags.ITag<Block> tag, Block b) {
		List<Block> l = trier(tag);
		int i = l.indexOf(b);
		return i < 0 || i > 63 ? 0 : i;
	}

	static Block depuis(net.minecraft.tags.ITag<Block> tag, int i, Block defaut) {
		List<Block> l = trier(tag);
		return i < l.size() ? l.get(i) : defaut;
	}

	private static List<Block> trier(net.minecraft.tags.ITag<Block> tag) {
		List<Block> l = new ArrayList<>(tag.getAllElements());
		l.sort(java.util.Comparator.comparing(b -> String.valueOf(b.getRegistryName())));
		return l;
	}

	/** Pierre et bois du cercle eveille. Ils luisent doucement ; casses, ils rendent le bloc d'origine. */
	public static class BlocSylve extends Block {
		public static final IntegerProperty ORIGINE = IntegerProperty.create("origine", 0, 63);
		private final net.minecraft.tags.ITag<Block> tag;

		public BlocSylve(String nom, Material m, SoundType son, float durete, net.minecraft.tags.ITag<Block> tag) {
			super(Block.Properties.create(m).hardnessAndResistance(durete, 6F).sound(son).setLightLevel(s -> 4));
			this.tag = tag;
			setDefaultState(stateContainer.getBaseState().with(ORIGINE, 0));
			setRegistryName(nom);
		}

		@Override
		protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
			b.add(ORIGINE);
		}

		BlockState avecOrigine(BlockState ancien) {
			return tag == null ? getDefaultState() : getDefaultState().with(ORIGINE, indexDans(tag, ancien.getBlock()));
		}

		BlockState origine(BlockState s) {
			if (this == pierreSylve)
				return Blocks.MOSSY_STONE_BRICKS.getDefaultState();
			if (this == pierreSylveSculptee)
				return Blocks.CHISELED_STONE_BRICKS.getDefaultState();
			return depuis(tag, s.get(ORIGINE), Blocks.OAK_LOG).getDefaultState();
		}

		@Override
		public List<ItemStack> getDrops(BlockState s, LootContext.Builder b) {
			return new ArrayList<>(); // rendu dans onReplaced, avec le bloc exact garde en memoire
		}

		@Override
		public void onReplaced(BlockState s, World w, BlockPos pos, BlockState nouveau, boolean deplace) {
			rendreOrigine(w, pos, s, nouveau);
			super.onReplaced(s, w, pos, nouveau, deplace);
		}

		@Override
		public ItemStack getItem(IBlockReader w, BlockPos pos, BlockState s) {
			return new ItemStack(origine(s).getBlock());
		}
	}

	/** Le portail de lumiere qui remplace les 8 fleurs d'un cercle eveille. On le traverse ; casse, il rend la fleur. */
	public static class PortailSylve extends Block {
		private static final VoxelShape FORME = Block.makeCuboidShape(0, 0, 0, 16, 2, 16);

		public PortailSylve() {
			super(Block.Properties.create(Material.PLANTS).hardnessAndResistance(0.3F).sound(SoundType.GLASS).setLightLevel(s -> 10).notSolid()
					.doesNotBlockMovement());
			setDefaultState(stateContainer.getBaseState().with(BlocSylve.ORIGINE, 0));
			setRegistryName("portail_sylve");
		}

		@Override
		protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
			b.add(BlocSylve.ORIGINE);
		}

		static BlockState avecOrigine(BlockState s, BlockState fleur) {
			return s.with(BlocSylve.ORIGINE, indexDans(BlockTags.FLOWERS, fleur.getBlock()));
		}

		static BlockState origine(BlockState s) {
			Block f = depuis(BlockTags.FLOWERS, s.get(BlocSylve.ORIGINE), Blocks.POPPY);
			if (f instanceof net.minecraft.block.DoublePlantBlock)
				f = Blocks.POPPY; // une grande fleur ne se repose pas a moitie
			return f.getDefaultState();
		}

		@Override
		public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
			return FORME;
		}

		@Override
		public List<ItemStack> getDrops(BlockState s, LootContext.Builder b) {
			return new ArrayList<>(); // rendu dans onReplaced, avec le bloc exact garde en memoire
		}

		@Override
		public void onReplaced(BlockState s, World w, BlockPos pos, BlockState nouveau, boolean deplace) {
			rendreOrigine(w, pos, s, nouveau);
			super.onReplaced(s, w, pos, nouveau, deplace);
		}

		@Override
		public ItemStack getItem(IBlockReader w, BlockPos pos, BlockState s) {
			return new ItemStack(origine(s).getBlock());
		}

		/** Retour du 16 decembre : le portail recoit les offrandes comme l'autel (fleurs qui tombent, multi, redstone). */
		@Override
		public void onEntityCollision(BlockState s, World w, BlockPos pos, Entity e) {
			if (w.isRemote || !(e instanceof ItemEntity))
				return;
			for (int dx = -1; dx <= 1; dx++)
				for (int dz = -1; dz <= 1; dz++) {
					BlockPos a = pos.add(dx, 0, dz);
					BlockState b = w.getBlockState(a);
					if (b.getBlock() instanceof AutelOffrandes && b.get(AutelOffrandes.EVEILLE)) {
						recevoir((ServerWorld) w, a, (ItemEntity) e);
						return;
					}
				}
		}

		@Override
		public void animateTick(BlockState s, World w, BlockPos pos, Random r) {
			if (r.nextInt(3) == 0)
				w.addParticle(ParticleTypes.END_ROD, pos.getX() + r.nextDouble(), pos.getY() + 0.15, pos.getZ() + r.nextDouble(), 0, 0.03, 0);
		}
	}

	private static void ajouter(StringBuilder m, int n, String quoi) {
		if (n <= 0)
			return;
		if (m.length() > 0)
			m.append(", ");
		m.append(n).append(' ').append(quoi);
	}

	/**
	 * Un objet tombe dans la vasque ou sur le portail. La faveur va a celui qui l'a jete ; un objet sans lanceur
	 * (distributeur, trémie, fleur qui tombe toute seule) compte pour le joueur le plus proche, a 24 blocs au plus.
	 */
	static void recevoir(ServerWorld w, BlockPos autel, ItemEntity it) {
		if (!it.isAlive() || it.ticksExisted < 10 || it.getPersistentData().getBoolean("lemope_tresor"))
			return;
		ItemStack st = it.getItem();
		int v = valeur(st);
		if (v == 0)
			return;
		PlayerEntity j = it.getThrowerId() == null ? null : w.getPlayerByUuid(it.getThrowerId());
		if (j == null)
			j = w.getClosestPlayer(autel.getX() + 0.5, autel.getY(), autel.getZ() + 0.5, 24, false);
		if (j == null)
			return;
		int points = v * st.getCount();
		it.remove();
		offrir(w, autel, j, points);
	}

	/** Une offrande arrive (main ou jetee) : la faveur monte, et les tresors tombent. */
	static void offrir(ServerWorld sw, BlockPos pos, PlayerEntity j, int points) {
		int faveur = j.getPersistentData().getInt(CLE) + points;
		sw.spawnParticle(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 6 + Math.min(20, points), 0.4, 0.2, 0.4, 0);
		sw.playSound(null, pos, SoundEvents.BLOCK_NOTE_BLOCK_CHIME, SoundCategory.BLOCKS, 1F, 1.2F);
		int tresors = 0;
		while (faveur >= SEUIL && tresors < 8) {
			faveur -= SEUIL;
			tresors++;
			ItemEntity e = new ItemEntity(sw, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, tirer(sw.rand));
			e.setMotion(0, 0.35, 0);
			e.setPickupDelay(30);
			e.getPersistentData().putBoolean("lemope_tresor", true); // ne retombe pas dans l'autel
			sw.addEntity(e);
		}
		if (tresors > 0) {
			sw.spawnParticle(ParticleTypes.TOTEM_OF_UNDYING, pos.getX() + 0.5, pos.getY() + 1.3, pos.getZ() + 0.5, 40, 0.4, 0.5, 0.4, 0.3);
			sw.playSound(null, pos, SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.BLOCKS, 1F, 1.3F);
			j.sendStatusMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Les elfes te remercient : un trésor apparaît !"), true);
		} else
			j.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "Faveur des elfes : " + faveur + " / " + SEUIL), true);
		j.getPersistentData().putInt(CLE, faveur);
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

	/** Vasque de pierre moussue sur une colonne, au centre du cercle des offrandes. Clic droit avec une offrande ; Maj + clic = toute la pile. */
	public static class AutelOffrandes extends Block {
		/** Vrai quand le cercle est entier : la vasque prend la pierre de la Sylve. */
		public static final BooleanProperty EVEILLE = BooleanProperty.create("eveille");
		// un socle, une colonne et une vasque ou l'on jette les offrandes
		private static final VoxelShape FORME = VoxelShapes.or(Block.makeCuboidShape(1, 0, 1, 15, 2, 15), Block.makeCuboidShape(4, 2, 4, 12, 9, 12),
				Block.makeCuboidShape(1, 9, 1, 15, 14, 15));

		public AutelOffrandes() {
			super(Block.Properties.create(Material.ROCK).hardnessAndResistance(3F, 8F).sound(SoundType.STONE).setLightLevel(s -> 9).notSolid()
					.setRequiresTool().tickRandomly());
			setDefaultState(stateContainer.getBaseState().with(EVEILLE, false));
			setRegistryName("autel_offrandes");
		}

		@Override
		protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
			b.add(EVEILLE);
		}

		/** Le cercle est verifie chaque seconde (et au hasard pour les autels poses avant cette version). */
		@Override
		public void onBlockAdded(BlockState s, World w, BlockPos pos, BlockState ancien, boolean deplace) {
			if (!w.isRemote && ancien.getBlock() != this)
				w.getPendingBlockTicks().scheduleTick(pos, this, 20);
		}

		@Override
		public void onReplaced(BlockState s, World w, BlockPos pos, BlockState nouveau, boolean deplace) {
			if (!w.isRemote && nouveau.getBlock() != this)
				retablir((ServerWorld) w, pos);
			super.onReplaced(s, w, pos, nouveau, deplace);
		}

		@Override
		public void tick(BlockState s, ServerWorld w, BlockPos pos, Random r) {
			verifier(w, pos, s);
			w.getPendingBlockTicks().scheduleTick(pos, this, 20);
		}

		@Override
		public void randomTick(BlockState s, ServerWorld w, BlockPos pos, Random r) {
			if (!w.getPendingBlockTicks().isTickScheduled(pos, this))
				w.getPendingBlockTicks().scheduleTick(pos, this, 20);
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
			String manque = manque(w, pos);
			verifier((ServerWorld) w, pos, s);
			if (manque != null) {
				j.sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "Le cercle des offrandes n'est pas fini : il manque " + manque + "."),
						true);
				return ActionResultType.SUCCESS;
			}
			if (v == 0) {
				j.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "Faveur des elfes : " + j.getPersistentData().getInt(CLE) + " / "
						+ SEUIL + TextFormatting.GRAY + " (jette ou pose sèves, fleurs, plantes, fruits, récoltes)"), true);
				return ActionResultType.SUCCESS;
			}
			int n = j.isSneaking() ? tenu.getCount() : 1;
			if (!j.abilities.isCreativeMode)
				tenu.shrink(n);
			offrir((ServerWorld) w, pos, j, v * n);
			return ActionResultType.SUCCESS;
		}

		/** Les offrandes jetees (touche Q) dans la vasque : la faveur va a celui qui les a jetees. */
		@Override
		public void onEntityCollision(BlockState s, World w, BlockPos pos, Entity e) {
			if (w.isRemote || !(e instanceof ItemEntity) || manque(w, pos) != null)
				return;
			recevoir((ServerWorld) w, pos, (ItemEntity) e);
		}

		@Override
		public void animateTick(BlockState s, World w, BlockPos pos, Random r) {
			// le portail ne s'eveille que quand il est entier
			if (s.get(EVEILLE))
				for (int k = 0; k < 2; k++)
					w.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.15 + r.nextDouble() * 0.7, pos.getY() + 0.9, pos.getZ() + 0.15 + r.nextDouble() * 0.7,
							0, 0.04, 0);
			else if (r.nextInt(4) == 0)
				w.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.95, pos.getZ() + 0.5, 0, 0.02, 0);
		}

		@Override
		public List<ItemStack> getDrops(BlockState s, LootContext.Builder b) {
			List<ItemStack> l = new ArrayList<>();
			l.add(new ItemStack(this));
			return l;
		}
	}
}
