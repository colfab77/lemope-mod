package net.mcreator.lemopemod.legendes;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.World;
import net.minecraft.world.LightType;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.StateContainer;
import net.minecraft.state.IntegerProperty;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.EntityType;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.block.AbstractBlock;
import net.minecraft.tags.BlockTags;

import net.mcreator.lemopemod.itemgroup.DragonsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import javax.annotation.Nullable;

import java.util.function.Supplier;
import java.util.Random;
import java.util.List;

/**
 * Les vrais oeufs des dragons legendaires (pas les oeufs d'apparition du creatif).
 * On pose l'oeuf, on le couve dans les bonnes conditions (lave pour le feu, neige pour la glace...), il eclot :
 * bebe -> jeune (40 %, on peut le seller et le monter) -> adulte. Meme systeme de croissance que le dragon squelette royal.
 * Pour l'instant, un dragon sauvage adulte vaincu laisse son oeuf ; les nids viendront avec les biomes.
 * Textures et modeles : outils/oeufs_dragons/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class OeufsDragons extends Lemopemodv2ModElements.ModElement {
	/** 8 etapes de couvaison, puis l'eclosion (une etape par « tick aleatoire » reussi : environ 10 min en tout). */
	public static final IntegerProperty COUVEE = IntegerProperty.create("couvee", 0, 7);

	public enum Espece {
		FEU("feu", () -> DragonsLegendaires.dragon_feu, "près de la lave ou du feu"),
		GLACE("glace", () -> DragonsLegendaires.dragon_glace, "dans la neige ou contre de la glace"),
		ACIER("acier", () -> DragonsLegendaires.dragon_acier, "contre un bloc de fer ou une enclume"),
		JUNGLE("jungle", () -> DragonsLegendaires.dragon_jungle, "sous des feuilles d'acajou ou des lianes"),
		SABLE("sable", () -> DragonsLegendaires.dragon_sable, "posé sur du sable, en plein soleil"),
		EAU("eau", () -> DragonsLegendaires.dragon_eau, "au bord de l'eau (de l'eau qui le touche)"),
		VOUIVRE("vouivre", () -> DragonsLegendaires.dragon_vouivre, "dans le noir complet (lumière 4 ou moins)"),
		WYVERNE("wyverne", () -> DragonsLegendaires.dragon_wyverne, "très haut (au-dessus de la couche 120) ou sous l'orage"),
		DORE("dore", () -> DragonsLegendaires.dragon_dore, "contre un bloc d'or"),
		SIMOUN("simoun", () -> DragonsLegendaires.dragon_simoun, "dans un pays chaud et sec (désert, savane, badlands), à ciel ouvert");

		public final String nom;
		final Supplier<EntityType<? extends DragonLegendaire>> type;
		public final String condition;
		Block bloc;
		Item objet;

		Espece(String nom, Supplier<EntityType<? extends DragonLegendaire>> type, String condition) {
			this.nom = nom;
			this.type = type;
			this.condition = condition;
		}
	}

	public OeufsDragons(Lemopemodv2ModElements instance) {
		super(instance, 9501);
	}

	@Override
	public void initElements() {
		for (Espece e : Espece.values()) {
			elements.blocks.add(() -> e.bloc = new OeufBlock(e));
			elements.items.add(() -> e.objet = new OeufItem(e));
		}
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		for (Espece e : Espece.values())
			RenderTypeLookup.setRenderLayer(e.bloc, RenderType.getCutout());
	}

	/** L'oeuf que laisse ce dragon, ou null. */
	@Nullable
	public static Item oeufDe(EntityType<?> type) {
		for (Espece e : Espece.values())
			if (e.type.get() == type)
				return e.objet;
		return null;
	}

	/** Les bonnes conditions de couvaison sont-elles reunies autour de l'oeuf ? */
	static boolean bienCouve(Espece e, World w, BlockPos pos) {
		switch (e) {
			case FEU:
				return autour(w, pos, 2, s -> s.getBlock() == Blocks.LAVA || s.getBlock() == Blocks.MAGMA_BLOCK || s.isIn(BlockTags.FIRE)
						|| s.isIn(BlockTags.CAMPFIRES));
			case GLACE:
				return autour(w, pos, 1, s -> s.getBlock() == Blocks.SNOW || s.getBlock() == Blocks.SNOW_BLOCK || s.isIn(BlockTags.ICE));
			case ACIER:
				return autour(w, pos, 1, s -> s.getBlock() == Blocks.IRON_BLOCK || s.isIn(BlockTags.ANVIL));
			case JUNGLE:
				return autour(w, pos, 2, s -> s.getBlock() == Blocks.JUNGLE_LEAVES || s.getBlock() == Blocks.VINE);
			case SABLE:
				return w.getBlockState(pos.down()).isIn(BlockTags.SAND) && w.isDaytime() && w.canSeeSky(pos.up());
			case EAU:
				return autour(w, pos, 1, s -> s.getFluidState().isTagged(net.minecraft.tags.FluidTags.WATER));
			case VOUIVRE:
				return w.getLightFor(LightType.BLOCK, pos) <= 4 && (w.getLightFor(LightType.SKY, pos) <= 4 || !w.isDaytime());
			case WYVERNE:
				return pos.getY() >= 120 || (w.isThundering() && w.canSeeSky(pos.up()));
			case DORE:
				return autour(w, pos, 1, s -> s.getBlock() == Blocks.GOLD_BLOCK);
			case SIMOUN: {
				Biome b = w.getBiome(pos);
				return b.getTemperature(pos) >= 1.5F && b.getPrecipitation() == Biome.RainType.NONE && w.canSeeSky(pos.up());
			}
			default:
				return false;
		}
	}

	private static boolean autour(World w, BlockPos pos, int r, java.util.function.Predicate<BlockState> ok) {
		for (BlockPos p : BlockPos.getAllInBoxMutable(pos.add(-r, -1, -r), pos.add(r, 1, r)))
			if (!p.equals(pos) && ok.test(w.getBlockState(p)))
				return true;
		return false;
	}

	// ------------------------------------------------------------ le bloc (l'oeuf pose)
	public static class OeufBlock extends Block {
		private static final VoxelShape FORME = Block.makeCuboidShape(4, 0, 4, 12, 12, 12);
		final Espece espece;

		OeufBlock(Espece e) {
			super(AbstractBlock.Properties.create(Material.DRAGON_EGG).hardnessAndResistance(3.0F, 9.0F).sound(SoundType.STONE).notSolid()
					.tickRandomly().setLightLevel(s -> 1));
			this.espece = e;
			setRegistryName("oeuf_dragon_" + e.nom);
			this.setDefaultState(this.stateContainer.getBaseState().with(COUVEE, 0));
		}

		@Override
		protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
			b.add(COUVEE);
		}

		@Override
		public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
			return FORME;
		}

		@Override
		public void randomTick(BlockState s, ServerWorld w, BlockPos pos, Random r) {
			if (!bienCouve(espece, w, pos))
				return;
			int c = s.get(COUVEE);
			w.playSound(null, pos, SoundEvents.ENTITY_TURTLE_EGG_CRACK, SoundCategory.BLOCKS, 0.7F, 0.8F + r.nextFloat() * 0.3F);
			if (c < 7) {
				w.setBlockState(pos, s.with(COUVEE, c + 1), 2);
				w.spawnParticle(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0);
				return;
			}
			eclore(w, pos);
		}

		private void eclore(ServerWorld w, BlockPos pos) {
			w.removeBlock(pos, false);
			DragonLegendaire d = espece.type.get().create(w);
			if (d == null)
				return;
			d.setLocationAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, w.rand.nextFloat() * 360F, 0);
			d.onInitialSpawn(w, w.getDifficultyForLocation(pos), SpawnReason.BREEDING, null, null);
			d.setAge(0);
			d.setHealth(d.getMaxHealth());
			PlayerEntity p = w.getClosestPlayer(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 16, false);
			if (p != null && !p.isSpectator()) {
				d.setTamedBy(p);
				DragonLegendaire.dire(p, TextFormatting.GOLD + "Un bébé " + d.nomFamilier() + " est né ! " + TextFormatting.WHITE
						+ "Nourris-le pour qu'il grandisse (selle à partir de 40 %).");
			}
			w.addEntity(d);
			w.playSound(null, pos, SoundEvents.ENTITY_TURTLE_EGG_HATCH, SoundCategory.NEUTRAL, 1.0F, 0.7F);
			w.playSound(null, pos, SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.NEUTRAL, 0.3F, 2.0F);
			w.spawnParticle(ParticleTypes.POOF, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0.02);
		}

		@Override
		public ActionResultType onBlockActivated(BlockState s, World w, BlockPos pos, PlayerEntity joueur, Hand main, BlockRayTraceResult hit) {
			if (main != Hand.MAIN_HAND || !joueur.getHeldItem(main).isEmpty())
				return ActionResultType.PASS;
			if (!w.isRemote) {
				int pct = s.get(COUVEE) * 100 / 8;
				if (bienCouve(espece, w, pos))
					DragonLegendaire.dire(joueur, TextFormatting.GOLD + "L'œuf est bien couvé et bouge un peu (" + pct + " %).");
				else
					DragonLegendaire.dire(joueur, TextFormatting.GRAY + "L'œuf ne bouge pas (" + pct + " %). Il faut le couver " + espece.condition + ".");
			}
			return ActionResultType.SUCCESS;
		}
	}

	// ------------------------------------------------------------ l'objet (dans l'inventaire)
	public static class OeufItem extends BlockItem {
		final Espece espece;

		OeufItem(Espece e) {
			super(e.bloc, new Item.Properties().group(DragonsItemGroup.tab).maxStackSize(1).rarity(Rarity.EPIC));
			this.espece = e;
			setRegistryName("oeuf_dragon_" + e.nom);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
			tooltip.add(new StringTextComponent(TextFormatting.GOLD + "Pose-le et couve-le " + espece.condition + "."));
			tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Reste près de lui quand il éclot : le bébé sera à toi."));
		}
	}
}
