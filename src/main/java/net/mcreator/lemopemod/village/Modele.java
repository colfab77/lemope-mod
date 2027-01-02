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
import java.util.HashMap;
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
		/** Agrandissement : le bloc de l'ancien niveau a cette place (null : rien). */
		Block ancien;

		Bloc(BlockPos p, BlockState etat, boolean perso) {
			this.p = p;
			this.etat = etat;
			int[] c = perso ? coutPerso(etat) : precieux(etat) ? null : cout(etat);
			this.cout = c == null ? new int[FAMILLES] : c;
			this.special = c == null ? etat.getBlock().asItem() : null;
			this.nombre = c == null ? moitie(etat) ? 0 : etat.hasProperty(BlockStateProperties.SLAB_TYPE) && etat.get(BlockStateProperties.SLAB_TYPE) == SlabType.DOUBLE ? 2 : 1 : 0;
		}

		private Bloc(BlockPos p, BlockState etat, int[] cout, Item special, int nombre) {
			this.p = p;
			this.etat = etat;
			this.cout = cout;
			this.special = special;
			this.nombre = nombre;
		}
	}

	/** Par « identifiant_niveau » ; un « + » devant pour les agrandissements. */
	private static final Map<String, Modele> LUS = new HashMap<>();

	public final int sx, sy, sz, sol;
	public final List<Bloc> blocs = new ArrayList<>();
	/** restes[i][famille] : ce que coutent encore les blocs a partir du i-eme. */
	public final int[][] restes;

	/** Un plan du mod, au format des structures de Minecraft. */
	private static Modele lire(Batiment b, int niveau, CompoundNBT t) {
		ListNBT taille = t.getList("size", 3);
		List<BlockState> palette = new ArrayList<>();
		ListNBT pal = t.getList("palette", 10);
		for (int i = 0; i < pal.size(); i++)
			palette.add(litDuMod(NBTUtil.readBlockState(pal.getCompound(i))));
		// les deux batiments du debut coutent moitie prix : la moitie se compte sur le total, pas bloc par bloc
		boolean moitie = niveau == 1 && (b == Batiment.HOTEL_DE_VILLE || b == Batiment.BUILDER);
		int[] somme = new int[FAMILLES], paye = new int[FAMILLES];
		List<Bloc> tous = new ArrayList<>();
		ListNBT l = t.getList("blocks", 10);
		for (int i = 0; i < l.size(); i++) { // deja ranges du bas vers le haut
			CompoundNBT c = l.getCompound(i);
			ListNBT q = c.getList("pos", 3);
			tous.add(new Bloc(new BlockPos(q.getInt(0), q.getInt(1), q.getInt(2)), palette.get(c.getInt("state")), false));
			int[] cout = tous.get(i).cout;
			for (int f = 0; moitie && f < FAMILLES; f++) {
				somme[f] += cout[f];
				cout[f] = (somme[f] + 1) / 2 - paye[f];
				paye[f] += cout[f];
			}
		}
		return new Modele(taille.getInt(0), taille.getInt(1), taille.getInt(2), b.sol, tous);
	}

	/** Les lits ordinaires ne servent a rien en Arcanum Mortem : nos plans posent ceux en laine de la dimension. */
	private static BlockState litDuMod(BlockState s) {
		if (!(s.getBlock() instanceof BedBlock) || s.getBlock() instanceof net.mcreator.lemopemod.pratique.LitLaine)
			return s;
		String n = String.valueOf(s.getBlock().getRegistryName().getPath());
		Block b = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("lemopemodv2", n.startsWith("white") || n.contains("blue") || n.startsWith("cyan") || n.contains("gray") ? "lit_abominotouffe" : "lit_verdoyant"));
		return !(b instanceof BedBlock) ? s : b.getDefaultState().with(BedBlock.HORIZONTAL_FACING, s.get(BedBlock.HORIZONTAL_FACING)).with(BedBlock.PART, s.get(BedBlock.PART));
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
		restes = restes();
	}

	/** Un agrandissement : les blocs sont deja dans l'ordre du travail. */
	private Modele(int sx, int sy, int sz, int sol, List<Bloc> demolir, List<Bloc> monter) {
		this.sx = sx;
		this.sy = sy;
		this.sz = sz;
		this.sol = sol;
		blocs.addAll(demolir);
		blocs.addAll(monter);
		restes = restes();
	}

	private int[][] restes() {
		int[][] r = new int[blocs.size() + 1][FAMILLES];
		for (int i = blocs.size() - 1; i >= 0; i--)
			for (int f = 0; f < FAMILLES; f++)
				r[i][f] = r[i + 1][f] + blocs.get(i).cout[f];
		return r;
	}

	/** Un bloc de ce plan, a sa place sur le terrain du batiment (et non dans le plan, dont la taille change avec le niveau). */
	private BlockPos surTerrain(Batiment b, Bloc x) {
		return x.p.add((b.tx - sx) / 2, 0, (b.tz - sz) / 2);
	}

	/**
	 * Passer du niveau d'avant a celui-ci : d'abord enlever ce qui ne sert plus (du haut vers le bas), puis poser ce qui change.
	 * Ce qui est demonte ressert : on ne paie que la difference.
	 */
	public static synchronized Modele agrandir(Batiment b, int niveau) {
		Modele fait = LUS.get("+" + b.id + "_" + niveau), avant = de(b, niveau - 1), apres = de(b, niveau);
		if (fait != null || avant == null || apres == null)
			return fait;
		Map<BlockPos, Bloc> vieux = new HashMap<>();
		int[] neuf = new int[FAMILLES], ancien = new int[FAMILLES];
		for (Bloc x : avant.blocs)
			if (x.etat.getMaterial() != Material.AIR)
				vieux.put(avant.surTerrain(b, x), x);
		List<Bloc> monter = new ArrayList<>(), demolir = new ArrayList<>();
		for (Bloc x : apres.blocs) {
			BlockPos p = apres.surTerrain(b, x);
			Bloc o = vieux.remove(p);
			if (o != null && o.etat == x.etat)
				continue;
			// de(b, 1) peut etre a moitie prix : on compare toujours les prix entiers
			boolean pareil = o != null && o.etat.getBlock() == x.etat.getBlock();
			int[] cn = pareil || precieux(x.etat) ? new int[FAMILLES] : cout(x.etat), ca = pareil || o == null ? new int[FAMILLES] : cout(o.etat);
			Bloc n = new Bloc(p, x.etat, cn, pareil ? null : x.special, pareil ? 0 : x.nombre);
			n.ancien = o == null ? null : o.etat.getBlock();
			for (int f = 0; f < FAMILLES; f++) {
				neuf[f] += cn[f];
				ancien[f] += ca[f];
			}
			monter.add(n);
		}
		for (Map.Entry<BlockPos, Bloc> e : vieux.entrySet()) {
			int y = e.getKey().getY();
			// un ancien sol redevient de la terre et de l'herbe, jamais un trou
			Block reste = y > b.sol || b.pilotis() ? net.minecraft.block.Blocks.AIR : y == b.sol ? net.minecraft.block.Blocks.GRASS_BLOCK : net.minecraft.block.Blocks.DIRT;
			Bloc n = new Bloc(e.getKey(), reste.getDefaultState(), new int[FAMILLES], null, 0);
			n.ancien = e.getValue().etat.getBlock();
			int[] ca = cout(e.getValue().etat);
			for (int f = 0; f < FAMILLES; f++)
				ancien[f] += ca[f];
			demolir.add(n);
		}
		demolir.sort((u, v) -> u.p.getY() != v.p.getY() ? v.p.getY() - u.p.getY() : u.p.getX() != v.p.getX() ? u.p.getX() - v.p.getX() : u.p.getZ() - v.p.getZ());
		int[] somme = new int[FAMILLES], paye = new int[FAMILLES];
		for (Bloc x : monter)
			for (int f = 0; f < FAMILLES; f++)
				if (x.cout[f] > 0) {
					somme[f] += x.cout[f];
					int du = (int) Math.ceil(somme[f] * (double) Math.max(0, neuf[f] - ancien[f]) / neuf[f]);
					x.cout[f] = du - paye[f];
					paye[f] = du;
				}
		fait = new Modele(b.tx, apres.sy, b.tz, apres.sol, demolir, monter);
		LUS.put("+" + b.id + "_" + niveau, fait);
		return fait;
	}

	/** Le plan de ce batiment (relu une seule fois), ou null si le fichier manque. */
	public static Modele de(Batiment b) {
		return de(b, 1);
	}

	public static synchronized Modele de(Batiment b, int niveau) {
		String cle = b.id + "_" + niveau;
		Modele m = LUS.get(cle);
		if (m == null) {
			String chemin = "data/lemopemodv2/structures/village/" + cle + ".nbt";
			try (InputStream in = Modele.class.getClassLoader().getResourceAsStream(chemin)) {
				m = lire(b, niveau, CompressedStreamTools.readCompressed(in));
				LUS.put(cle, m);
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

	/** Trop precieux pour etre compte en pierre : il faut l'objet exact, meme dans nos plans. */
	private static boolean precieux(BlockState s) {
		return s.getBlock() == net.minecraft.block.Blocks.GOLD_BLOCK || s.getBlock() == net.minecraft.block.Blocks.ANVIL;
	}

	private static int[] cout(BlockState s) {
		int[] c = new int[FAMILLES];
		if (s.getMaterial() == Material.AIR || s.getBlock().getRegistryName() == null)
			return c;
		String n = s.getBlock().getRegistryName().getPath();
		if (n.endsWith("_leaves"))
			return c;
		boolean bois = n.startsWith("oak_") || n.startsWith("spruce_");
		if (n.endsWith("_log") || n.endsWith("_wood"))
			c[BOIS] = 8;
		else if (n.endsWith("_door") || s.getBlock() instanceof BedBlock) {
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
		else if (n.endsWith("furnace") || n.equals("smoker"))
			c[PIERRE] = 16;
		else if (n.equals("chest") || n.equals("barrel") || n.equals("lectern") || n.equals("bookshelf") || n.startsWith("tiroir") || n.equals("garde_manger")
				|| n.equals("controleur_tiroirs"))
			c[BOIS] = 16;
		else if (n.startsWith("coffre_")) { // les coffres ameliores de l'entrepot
			c[BOIS] = 16;
			c[PIERRE] = 16;
		} else if (n.endsWith("_table") || n.equals("loom") || n.equals("target") || n.equals("composter") || n.equals("campfire"))
			c[BOIS] = 8;
		else if (n.equals("ladder"))
			c[BOIS] = 1;
		else if (n.equals("stonecutter") || n.equals("grindstone") || n.equals("rail") || n.equals("cauldron") || n.equals("bell"))
			c[PIERRE] = 6;
		else if (n.equals("glowstone"))
			c[VERRE] = 2;
		else if (n.equals("reverbere"))
			c[PIERRE] = 8;
		else if (n.contains("torch") || n.equals("lantern") || n.equals("chain"))
			c[PIERRE] = 1;
		else if (n.contains("stone") || n.contains("andesite") || n.contains("brick") || n.contains("terracotta") || n.contains("concrete") || n.equals("mushroom_stem"))
			c[PIERRE] = 2; // les belles pierres et l'enduit des grands niveaux
		else if (n.startsWith("tole_rouillee") || n.equals("ferraille") || n.equals("engrenages_rouilles") || n.startsWith("gres_rouille"))
			c[PIERRE] = 2;
		else if (n.equals("brewing_stand"))
			c[PIERRE] = 8;
		else if (n.equals("enchanting_table"))
			c[PIERRE] = 48;
		else if (n.contains("quartz"))
			c[PIERRE] = 2;
		else if (n.contains("prismarine") || n.equals("bone_block"))
			c[PIERRE] = 2;
		else if (n.equals("borne_relais"))
			c[PIERRE] = 8;
		else if (n.equals("caisse_poudre"))
			c[BOIS] = 8;
		else if (n.endsWith("_banner"))
			c[LAINE] = 2;
		return c; // la terre, le foin : le builder s'en charge
	}
}
