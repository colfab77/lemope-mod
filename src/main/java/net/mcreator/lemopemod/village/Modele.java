package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.state.properties.SlabType;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.properties.BedPart;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.Item;
import net.minecraft.block.material.Material;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.CarpetBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.BellBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.EnumMap;
import java.util.ArrayList;
import java.util.Map;
import java.io.InputStream;

/** Le plan d'un batiment, lu dans le mod (cote joueur comme cote serveur) : ses blocs dans l'ordre ou on les pose, et ce qu'ils coutent. */
public final class Modele {
	/** Les familles de materiaux que demande un chantier. Les comptes sont en demi-unites : une dalle vaut 1, une planche 2, une buche 8. */
	public static final int BOIS = 0, PIERRE = 1, VERRE = 2, LAINE = 3, FAMILLES = 4;

	public static final class Bloc {
		/** Position dans le plan. */
		public final BlockPos p;
		public final BlockState etat;
		public final int[] cout;
		/** Pour les plans du joueur : l'objet exact a fournir, quand le bloc n'est ni en bois, ni en pierre, ni en verre, ni en laine. */
		public final Item special;
		public final int nombre;

		Bloc(BlockPos p, BlockState etat, boolean perso) {
			this.p = p;
			this.etat = etat;
			int[] c = perso ? coutPerso(etat) : cout(etat);
			this.cout = c == null ? new int[FAMILLES] : c;
			this.special = c == null ? etat.getBlock().asItem() : null;
			this.nombre = c == null ? moitie(etat) ? 0 : etat.hasProperty(BlockStateProperties.SLAB_TYPE) && etat.get(BlockStateProperties.SLAB_TYPE) == SlabType.DOUBLE ? 2 : 1 : 0;
		}
	}

	private static final Map<Batiment, Modele> LUS = new EnumMap<>(Batiment.class);

	public final int sx, sy, sz, sol;
	public final List<Bloc> blocs = new ArrayList<>();
	/** restes[i][famille] : ce que coutent encore les blocs a partir du i-eme. */
	public final int[][] restes;

	/** Un plan du mod, au format des structures de Minecraft. */
	private static Modele lire(Batiment b, CompoundNBT t) {
		ListNBT taille = t.getList("size", 3);
		List<BlockState> palette = new ArrayList<>();
		ListNBT pal = t.getList("palette", 10);
		for (int i = 0; i < pal.size(); i++)
			palette.add(NBTUtil.readBlockState(pal.getCompound(i)));
		List<Bloc> tous = new ArrayList<>();
		ListNBT l = t.getList("blocks", 10);
		for (int i = 0; i < l.size(); i++) { // deja ranges du bas vers le haut
			CompoundNBT c = l.getCompound(i);
			ListNBT q = c.getList("pos", 3);
			tous.add(new Bloc(new BlockPos(q.getInt(0), q.getInt(1), q.getInt(2)), palette.get(c.getInt("state")), false));
		}
		return new Modele(taille.getInt(0), taille.getInt(1), taille.getInt(2), b.sol, tous);
	}

	/** tous : les blocs ranges du bas vers le haut. */
	Modele(int sx, int sy, int sz, int sol, List<Bloc> tous) {
		this.sx = sx;
		this.sy = sy;
		this.sz = sz;
		this.sol = sol;
		List<Bloc> trous = new ArrayList<>(), murs = new ArrayList<>(), fragiles = new ArrayList<>();
		for (Bloc bl : tous) {
			if (bl.etat.getMaterial() == Material.AIR) {
				if (bl.p.getY() <= sol)
					trous.add(0, bl); // un puits : on creuse du haut vers le bas
			} else
				(fragile(bl.etat) ? fragiles : murs).add(bl);
		}
		blocs.addAll(trous);
		blocs.addAll(murs);
		blocs.addAll(fragiles);
		restes = new int[blocs.size() + 1][FAMILLES];
		for (int i = blocs.size() - 1; i >= 0; i--)
			for (int f = 0; f < FAMILLES; f++)
				restes[i][f] = restes[i + 1][f] + blocs.get(i).cout[f];
	}

	/** Le plan de ce batiment (relu une seule fois), ou null si le fichier manque. */
	public static synchronized Modele de(Batiment b) {
		Modele m = LUS.get(b);
		if (m == null) {
			String chemin = "data/lemopemodv2/structures/village/" + b.id + "_1.nbt";
			try (InputStream in = Modele.class.getClassLoader().getResourceAsStream(chemin)) {
				m = lire(b, CompressedStreamTools.readCompressed(in));
				LUS.put(b, m);
			} catch (Exception e) {
				org.apache.logging.log4j.LogManager.getLogger("lemope").error("Plan illisible : " + chemin, e);
			}
		}
		return m;
	}

	/** Les objets exacts a fournir a partir du bloc numero « depuis ». */
	public Map<Item, Integer> speciaux(int depuis) {
		Map<Item, Integer> r = new LinkedHashMap<>();
		for (int i = Math.max(0, depuis); i < blocs.size(); i++)
			if (blocs.get(i).nombre > 0)
				r.merge(blocs.get(i).special, blocs.get(i).nombre, Integer::sum);
		return r;
	}

	/** Le haut d'une porte ou d'une grande plante, la tete d'un lit : on ne paie que l'autre moitie. */
	private static boolean moitie(BlockState s) {
		return s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && s.get(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER
				|| s.hasProperty(BlockStateProperties.BED_PART) && s.get(BlockStateProperties.BED_PART) == BedPart.HEAD;
	}

	/** Un bloc d'un plan du joueur qu'on sait faire payer. */
	static boolean connu(BlockState s) {
		return coutPerso(s) != null || s.getBlock().asItem() != Items.AIR;
	}

	/** Le cout d'un bloc copie par le joueur, ou null s'il faut l'objet exact. Jamais moins cher que ce qu'on recupere en le cassant. */
	private static int[] coutPerso(BlockState s) {
		int[] c = new int[FAMILLES];
		Block b = s.getBlock();
		if (s.getMaterial() == Material.AIR || b.getRegistryName() == null)
			return c;
		String n = b.getRegistryName().getPath();
		boolean mc = b.getRegistryName().getNamespace().equals("minecraft"), haut = moitie(s);
		int dalle = s.hasProperty(BlockStateProperties.SLAB_TYPE) && s.get(BlockStateProperties.SLAB_TYPE) == SlabType.DOUBLE ? 2 : 1;
		String role = Bois.role(b); // les escaliers et dalles des bois du mod ne sont pas tous dans les etiquettes de Minecraft
		if (role != null)
			c[BOIS] = role.equals("log") || role.equals("wood") ? 8 : role.equals("slab") ? dalle : role.equals("fence_gate") ? 8 : 2;
		else if (s.isIn(BlockTags.LOGS))
			c[BOIS] = 8;
		else if (s.isIn(BlockTags.PLANKS) || s.isIn(BlockTags.WOODEN_STAIRS) || s.isIn(BlockTags.WOODEN_FENCES) || s.isIn(BlockTags.WOODEN_BUTTONS))
			c[BOIS] = 2;
		else if (s.isIn(BlockTags.WOODEN_SLABS))
			c[BOIS] = dalle;
		else if (s.isIn(BlockTags.WOODEN_DOORS) || s.isIn(BlockTags.WOODEN_TRAPDOORS) || s.isIn(BlockTags.WOODEN_PRESSURE_PLATES))
			c[BOIS] = haut ? 0 : 6;
		else if (s.isIn(BlockTags.WOOL))
			c[LAINE] = 2;
		else if (s.isIn(BlockTags.CARPETS))
			c[LAINE] = 2;
		else if (s.isIn(BlockTags.BEDS)) {
			c[BOIS] = haut ? 0 : 6;
			c[LAINE] = haut ? 0 : 6;
		} else if (s.isIn(BlockTags.LEAVES) || mc && (n.equals("dirt") || n.equals("coarse_dirt") || n.equals("grass_block") || n.equals("grass_path") || n.equals("farmland")))
			return c;
		else if (!mc)
			return null;
		else if (n.equals("glass") || n.endsWith("stained_glass"))
			c[VERRE] = 2;
		else if (n.endsWith("glass_pane"))
			c[VERRE] = 1;
		else if (n.equals("chest") || n.equals("barrel"))
			c[BOIS] = 16;
		else if (n.equals("crafting_table"))
			c[BOIS] = 8;
		else if (n.equals("ladder") || n.equals("torch") || n.equals("wall_torch"))
			c[BOIS] = 1;
		else if (n.equals("furnace"))
			c[PIERRE] = 16;
		else if (n.equals("cobblestone") || n.equals("stone") || n.equals("smooth_stone") || n.equals("stone_bricks") || n.equals("chiseled_stone_bricks")
				|| n.equals("cobblestone_stairs") || n.equals("stone_stairs") || n.equals("stone_brick_stairs") || n.equals("cobblestone_wall") || n.equals("stone_brick_wall"))
			c[PIERRE] = 2;
		else if (n.equals("cobblestone_slab") || n.equals("stone_slab") || n.equals("smooth_stone_slab") || n.equals("stone_brick_slab"))
			c[PIERRE] = dalle;
		else
			return null;
		return c;
	}

	/** Ce qui tient a un autre bloc se pose a la fin. */
	private static boolean fragile(BlockState s) {
		Block b = s.getBlock();
		return b instanceof TorchBlock || b instanceof LanternBlock || b instanceof LadderBlock || b instanceof DoorBlock || b instanceof CarpetBlock
				|| b instanceof BellBlock || b instanceof BedBlock || !s.getMaterial().isSolid();
	}

	private static int[] cout(BlockState s) {
		int[] c = new int[FAMILLES];
		if (s.getMaterial() == Material.AIR || s.getBlock().getRegistryName() == null)
			return c;
		String n = s.getBlock().getRegistryName().getPath();
		boolean bois = n.startsWith("oak_") || n.startsWith("spruce_");
		if (n.endsWith("_log") || n.endsWith("_wood"))
			c[BOIS] = 8;
		else if (n.endsWith("_door") || n.endsWith("_bed")) {
			// deux moities : on ne paie que celle du bas (ou le pied)
			boolean porte = n.endsWith("_door");
			boolean payee = porte ? s.get(DoorBlock.HALF) == net.minecraft.state.properties.DoubleBlockHalf.LOWER
					: s.get(BedBlock.PART) == net.minecraft.state.properties.BedPart.FOOT;
			if (payee) {
				c[BOIS] = porte ? 4 : 6;
				c[LAINE] = porte ? 0 : 6;
			}
		} else if (n.endsWith("_trapdoor"))
			c[BOIS] = 4;
		else if (n.endsWith("_slab"))
			c[bois ? BOIS : PIERRE] = 1;
		else if (bois)
			c[BOIS] = 2;
		else if (n.endsWith("glass_pane"))
			c[VERRE] = 1;
		else if (n.endsWith("glass"))
			c[VERRE] = 2;
		else if (n.endsWith("_wool"))
			c[LAINE] = 2;
		else if (n.endsWith("_carpet"))
			c[LAINE] = 1;
		else if (n.contains("cobblestone") || n.contains("stone_brick"))
			c[PIERRE] = 2;
		else if (n.endsWith("furnace"))
			c[PIERRE] = 16;
		else if (n.equals("chest") || n.equals("barrel") || n.equals("lectern") || n.equals("bookshelf") || n.startsWith("tiroir") || n.equals("garde_manger")
				|| n.equals("controleur_tiroirs"))
			c[BOIS] = 16;
		else if (n.endsWith("_table") || n.equals("loom") || n.equals("composter") || n.equals("campfire"))
			c[BOIS] = 8;
		else if (n.equals("ladder"))
			c[BOIS] = 1;
		else if (n.equals("stonecutter") || n.equals("cauldron") || n.equals("bell"))
			c[PIERRE] = 6;
		else if (n.contains("torch") || n.equals("lantern") || n.equals("chain"))
			c[PIERRE] = 1;
		return c; // la terre, le foin : le builder s'en charge
	}
}
