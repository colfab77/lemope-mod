package net.mcreator.lemopemod.deco;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.common.PlantType;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.DyeColor;
import net.minecraft.item.BlockItem;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.block.material.Material;
import net.minecraft.block.WallBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.GlassBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.CarpetBlock;
import net.minecraft.block.BushBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.itemgroup.TribuRatsItemGroup;
import net.mcreator.lemopemod.itemgroup.MajbiomeItemGroup;
import net.mcreator.lemopemod.itemgroup.ElfesSylveItemGroup;
import net.mcreator.lemopemod.itemgroup.DragonsItemGroup;
import net.mcreator.lemopemod.itemgroup.ClanNainsItemGroup;
import net.mcreator.lemopemod.itemgroup.ClanKoboldsItemGroup;
import net.mcreator.lemopemod.itemgroup.ClanFennecsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.ArrayList;

/**
 * Blocs des peuples (20 decembre 2026), dessines par le proprietaire : elfes d'Argentfeuille, nains, rats, nids de
 * dragons, Orient, Grand Nord, fennecs. Chaque bloc a ses variantes (escaliers, dalles, murets, barrieres, tapis...).
 * La liste vient de ListeBlocsPeuples, ecrite par outils/blocs_peuples/fabriquer.py avec les textures et les recettes.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class BlocsPeuples extends Lemopemodv2ModElements.ModElement {
	/** Tous les blocs, par id (dans l'ordre d'enregistrement). */
	public static final Map<String, Block> BLOCS = new LinkedHashMap<>();
	private static final List<String> DECOUPES = new ArrayList<>(), TRANSLUCIDES = new ArrayList<>();

	public BlocsPeuples(Lemopemodv2ModElements instance) {
		super(instance, 9770);
	}

	@Override
	public void initElements() {
		liste(ListeBlocsPeuples.BLOCS);
		liste(ListeBlocsBiomes.BLOCS);
	}

	private void liste(String[][] blocs) {
		for (String[] l : blocs) {
			final String id = l[0], forme = l[1], matiere = l[2], theme = l[3];
			final int lumiere = Integer.parseInt(l[4]);
			bloc(id, theme, () -> base(forme, matiere, lumiere));
			if ("verre".equals(forme))
				TRANSLUCIDES.add(id);
			else if ("feuilles".equals(forme) || "treillis".equals(forme) || "plante".equals(forme))
				DECOUPES.add(id);
			if (l[5].isEmpty())
				continue;
			for (String v : l[5].split(",")) {
				switch (v) {
					case "esc" :
						bloc(id + "_escalier", theme, () -> new StairsBlock(() -> BLOCS.get(id).getDefaultState(), props(matiere, lumiere)));
						break;
					case "dalle" :
						bloc(id + "_dalle", theme, () -> new SlabBlock(props(matiere, lumiere)));
						break;
					case "muret" :
						bloc(id + "_muret", theme, () -> new WallBlock(props(matiere, lumiere)));
						break;
					case "barriere" :
						bloc(id + "_barriere", theme, () -> new FenceBlock(props(matiere, lumiere)));
						break;
					case "portillon" :
						bloc(id + "_portillon", theme, () -> new FenceGateBlock(props(matiere, lumiere)));
						break;
					case "tapis" :
						bloc(id + "_tapis", theme, () -> new Tapis(props(matiere, 0).hardnessAndResistance(0.1F)));
						break;
					case "vitre" :
						("verre".equals(forme) ? TRANSLUCIDES : DECOUPES).add(id + "_vitre");
						bloc(id + "_vitre", theme, () -> new Panneau(props(matiere, lumiere).notSolid()));
						break;
					default :
						break;
				}
			}
		}
	}

	private void bloc(String id, String theme, java.util.function.Supplier<Block> fabrique) {
		elements.blocks.add(() -> {
			Block b = fabrique.get();
			b.setRegistryName(id);
			BLOCS.put(id, b);
			return b;
		});
		elements.items.add(() -> new BlockItem(BLOCS.get(id), new Item.Properties().group(onglet(theme))).setRegistryName(id));
	}

	private static Block base(String forme, String matiere, int lumiere) {
		switch (forme) {
			case "buche" :
				return new RotatedPillarBlock(props(matiere, lumiere));
			case "feuilles" :
				return new LeavesBlock(props(matiere, lumiere));
			case "paille" :
				return new Paille(props(matiere, lumiere));
			case "sable" :
				return new Sable(props(matiere, lumiere));
			case "neige_sol" :
				return new NeigeSol(props(matiere, lumiere));
			case "verre" :
				return new GlassBlock(props(matiere, lumiere).notSolid().setSuffocates((s, r, pos) -> false).setBlocksVision((s, r, pos) -> false));
			case "treillis" :
				return new Block(props(matiere, lumiere).notSolid().setSuffocates((s, r, pos) -> false).setBlocksVision((s, r, pos) -> false));
			case "plante" :
				return new Plante(props(matiere, lumiere).doesNotBlockMovement().notSolid());
			default :
				return new Block(props(matiere, lumiere));
		}
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		for (String id : DECOUPES) {
			Block b = BLOCS.get(id);
			if (b != null)
				RenderTypeLookup.setRenderLayer(b, id.startsWith("feuilles") ? RenderType.getCutoutMipped() : RenderType.getCutout());
		}
		for (String id : TRANSLUCIDES)
			RenderTypeLookup.setRenderLayer(BLOCS.get(id), RenderType.getTranslucent());
	}

	static ItemGroup onglet(String theme) {
		switch (theme) {
			case "elfes" :
				return ElfesSylveItemGroup.tab;
			case "nains" :
				return ClanNainsItemGroup.tab;
			case "rats" :
				return TribuRatsItemGroup.tab;
			case "dragons" :
				return DragonsItemGroup.tab;
			case "orient" :
				return MajbiomeItemGroup.tab;
			case "nord" :
				return ClanKoboldsItemGroup.tab;
			default :
				return ClanFennecsItemGroup.tab;
		}
	}

	static Block.Properties props(String matiere, int lumiere) {
		Block.Properties p;
		switch (matiere) {
			case "pierre" :
				p = Block.Properties.create(Material.ROCK).sound(SoundType.STONE).hardnessAndResistance(2F, 6F).harvestTool(ToolType.PICKAXE)
						.setRequiresTool();
				break;
			case "ecailles" :
				p = Block.Properties.create(Material.ROCK).sound(SoundType.NETHERITE).hardnessAndResistance(4F, 9F).harvestTool(ToolType.PICKAXE)
						.setRequiresTool();
				break;
			case "metal" :
				p = Block.Properties.create(Material.IRON).sound(SoundType.METAL).hardnessAndResistance(4F, 6F).harvestTool(ToolType.PICKAXE)
						.setRequiresTool();
				break;
			case "os" :
				p = Block.Properties.create(Material.ROCK).sound(SoundType.BONE).hardnessAndResistance(2F).harvestTool(ToolType.PICKAXE)
						.setRequiresTool();
				break;
			case "bois_dur" :
				p = Block.Properties.create(Material.WOOD).sound(SoundType.WOOD).hardnessAndResistance(3F, 6F).harvestTool(ToolType.AXE);
				break;
			case "bambou" :
				p = Block.Properties.create(Material.WOOD).sound(SoundType.BAMBOO).hardnessAndResistance(2F, 3F).harvestTool(ToolType.AXE);
				break;
			case "papier" :
				p = Block.Properties.create(Material.WOOD).sound(SoundType.SCAFFOLDING).hardnessAndResistance(1F).harvestTool(ToolType.AXE);
				break;
			case "terre" :
				p = Block.Properties.create(Material.EARTH).sound(SoundType.GROUND).hardnessAndResistance(0.6F).harvestTool(ToolType.SHOVEL);
				break;
			case "gravier" :
				p = Block.Properties.create(Material.SAND).sound(SoundType.GROUND).hardnessAndResistance(0.6F).harvestTool(ToolType.SHOVEL);
				break;
			case "laine" :
				p = Block.Properties.create(Material.WOOL).sound(SoundType.CLOTH).hardnessAndResistance(0.8F);
				break;
			case "neige" :
				p = Block.Properties.create(Material.SNOW_BLOCK).sound(SoundType.SNOW).hardnessAndResistance(0.8F).harvestTool(ToolType.SHOVEL);
				break;
			case "glace" :
				p = Block.Properties.create(Material.PACKED_ICE).sound(SoundType.GLASS).hardnessAndResistance(2.8F).slipperiness(0.98F)
						.harvestTool(ToolType.PICKAXE);
				break;
			case "sable" :
				p = Block.Properties.create(Material.SAND).sound(SoundType.SAND).hardnessAndResistance(0.5F).harvestTool(ToolType.SHOVEL);
				break;
			case "verre" :
				p = Block.Properties.create(Material.GLASS).sound(SoundType.GLASS).hardnessAndResistance(0.3F);
				break;
			case "cristal" :
				p = Block.Properties.create(Material.GLASS).sound(SoundType.GLASS).hardnessAndResistance(1.2F, 3F).harvestTool(ToolType.PICKAXE);
				break;
			case "glace_claire" :
				p = Block.Properties.create(Material.ICE).sound(SoundType.GLASS).hardnessAndResistance(0.5F).slipperiness(0.98F)
						.harvestTool(ToolType.PICKAXE);
				break;
			case "plante" :
				p = Block.Properties.create(Material.PLANTS).sound(SoundType.PLANT).zeroHardnessAndResistance();
				break;
			case "plante_cristal" :
				p = Block.Properties.create(Material.PLANTS).sound(SoundType.GLASS).hardnessAndResistance(0.2F);
				break;
			case "paille" :
				p = Block.Properties.create(Material.ORGANIC).sound(SoundType.PLANT).hardnessAndResistance(0.5F);
				break;
			case "feuilles" :
				p = Block.Properties.create(Material.LEAVES).sound(SoundType.PLANT).hardnessAndResistance(0.2F).tickRandomly().notSolid()
						.setAllowsSpawn((s, r, pos, t) -> false).setSuffocates((s, r, pos) -> false).setBlocksVision((s, r, pos) -> false);
				break;
			default : // bois
				p = Block.Properties.create(Material.WOOD).sound(SoundType.WOOD).hardnessAndResistance(2F, 3F).harvestTool(ToolType.AXE);
				break;
		}
		if (lumiere > 0)
			p = p.setLightLevel(s -> lumiere);
		return p;
	}

	/** Paille de nid : amortit les chutes comme une botte de foin. */
	public static class Paille extends Block {
		public Paille(Block.Properties p) {
			super(p);
		}

		@Override
		public void onFallenUpon(World w, BlockPos pos, Entity e, float distance) {
			e.onLivingFall(distance, 0.2F);
		}
	}

	/** Sable d'un desert de la dimension : il tombe, et les plantes du desert y poussent (cactus, canne a sucre au bord de l'eau). */
	public static class Sable extends FallingBlock {
		public Sable(Block.Properties p) {
			super(p);
		}

		@Override
		public boolean canSustainPlant(BlockState etat, IBlockReader w, BlockPos pos, Direction face, IPlantable plante) {
			PlantType t = plante.getPlantType(w, pos.offset(face));
			if (t == PlantType.DESERT)
				return true;
			if (t == PlantType.BEACH)
				for (Direction d : Direction.Plane.HORIZONTAL)
					if (w.getFluidState(pos.offset(d)).isTagged(FluidTags.WATER))
						return true;
			return super.canSustainPlant(etat, w, pos, face, plante);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public int getDustColor(BlockState etat, IBlockReader w, BlockPos pos) {
			return this == BLOCS.get("sable_rouille") ? 0xCD7443 : 0xE5C074;
		}
	}

	/**
	 * La neige du dessus. Elle s'arrete un cheveu sous le haut du bloc : la neige de Minecraft, qui veut un dessus plein, ne la recouvre
	 * donc jamais et on voit toujours celle de la dimension. Pour tout le reste (poser dessus, apparitions), c'est un bloc plein.
	 */
	public static class NeigeSol extends Block {
		private static final VoxelShape FORME = Block.makeCuboidShape(0, 0, 0, 16, 15.98, 16);

		public NeigeSol(Block.Properties p) {
			super(p);
		}

		@Override
		public VoxelShape getCollisionShape(BlockState etat, IBlockReader w, BlockPos pos, ISelectionContext c) {
			return FORME;
		}

		@Override
		public VoxelShape getCollisionShape(BlockState etat, IBlockReader w, BlockPos pos) {
			return VoxelShapes.fullCube();
		}
	}

	/** Herbes, fleurs, ronces et cristaux des deserts et des neiges : sur tout sol naturel. */
	public static class Plante extends BushBlock {
		private static final VoxelShape FORME = Block.makeCuboidShape(2, 0, 2, 14, 13, 14);

		public Plante(Block.Properties p) {
			super(p);
		}

		@Override
		protected boolean isValidGround(BlockState sol, IBlockReader w, BlockPos pos) {
			Material m = sol.getMaterial();
			return m == Material.SAND || m == Material.EARTH || m == Material.ORGANIC || m == Material.SNOW_BLOCK || m == Material.CLAY
					|| this == BLOCS.get("eclat_givre") && sol.isSolidSide(w, pos, Direction.UP);
		}

		/** Sans ceci, Forge ne demande qu'au sol, et la neige refuserait toutes les plantes. */
		@Override
		public boolean isValidPosition(BlockState etat, IWorldReader w, BlockPos pos) {
			return this.isValidGround(w.getBlockState(pos.down()), w, pos.down());
		}

		@Override
		public VoxelShape getShape(BlockState etat, IBlockReader w, BlockPos pos, ISelectionContext c) {
			return FORME;
		}
	}

	public static class Tapis extends CarpetBlock {
		public Tapis(Block.Properties p) {
			super(DyeColor.WHITE, p);
		}
	}

	public static class Panneau extends PaneBlock {
		public Panneau(Block.Properties p) {
			super(p);
		}
	}
}
