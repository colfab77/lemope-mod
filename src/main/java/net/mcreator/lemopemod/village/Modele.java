package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.CompoundNBT;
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

		Bloc(BlockPos p, BlockState etat) {
			this.p = p;
			this.etat = etat;
			this.cout = cout(etat);
		}
	}

	private static final Map<Batiment, Modele> LUS = new EnumMap<>(Batiment.class);

	public final int sx, sy, sz;
	public final List<Bloc> blocs = new ArrayList<>();
	/** restes[i][famille] : ce que coutent encore les blocs a partir du i-eme. */
	public final int[][] restes;

	private Modele(Batiment b, CompoundNBT t) {
		ListNBT taille = t.getList("size", 3);
		sx = taille.getInt(0);
		sy = taille.getInt(1);
		sz = taille.getInt(2);
		List<BlockState> palette = new ArrayList<>();
		ListNBT pal = t.getList("palette", 10);
		for (int i = 0; i < pal.size(); i++)
			palette.add(NBTUtil.readBlockState(pal.getCompound(i)));
		List<Bloc> trous = new ArrayList<>(), murs = new ArrayList<>(), fragiles = new ArrayList<>();
		ListNBT l = t.getList("blocks", 10);
		for (int i = 0; i < l.size(); i++) { // deja ranges du bas vers le haut
			CompoundNBT c = l.getCompound(i);
			ListNBT q = c.getList("pos", 3);
			Bloc bl = new Bloc(new BlockPos(q.getInt(0), q.getInt(1), q.getInt(2)), palette.get(c.getInt("state")));
			if (bl.etat.getMaterial() == Material.AIR) {
				if (bl.p.getY() <= b.sol)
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
				m = new Modele(b, CompressedStreamTools.readCompressed(in));
				LUS.put(b, m);
			} catch (Exception e) {
				org.apache.logging.log4j.LogManager.getLogger("lemope").error("Plan illisible : " + chemin, e);
			}
		}
		return m;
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
