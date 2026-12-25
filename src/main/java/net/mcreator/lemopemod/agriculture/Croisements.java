package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;

/**
 * Le croisement façon Agricraft : un tuteur croise pose entre deux plantes mures finit par donner une nouvelle pousse.
 * Si les deux parents forment une recette, une nouvelle espece peut apparaitre ; sinon la pousse est la copie d'un parent
 * (et ses qualites peuvent s'ameliorer).
 */
public final class Croisements {
	private Croisements() {
	}

	/** Plantes « anciennes » (blocs a phases du mod, et cultures de Minecraft) : id -> {bloc mur, premier bloc, nom}. */
	public static final String[][] ANCIENNES = {{"ortie", "lemopemodv2:ortiephase_2", "lemopemodv2:ortiephase_0", "Ortie"},
			{"mandragore", "lemopemodv2:mandragorephase_2", "lemopemodv2:mandragorephase_0", "Mandragore"},
			{"menthe", "lemopemodv2:menthephase_1", "lemopemodv2:menthephase_0", "Menthe"},
			{"fleur_lune", "lemopemodv2:fleuredelunephase_2", "lemopemodv2:fleuredelunephase_0", "Fleur de lune"},
			{"fleur_etoile", "lemopemodv2:fleureetoilephase_2", "lemopemodv2:fleureetoilephase_0", "Fleur d'étoile"},
			{"plante_dragon", "lemopemodv2:platedudragonphase_1", "lemopemodv2:platedudragonphase_0", "Plante du dragon"},
			{"gingembre", "lemopemodv2:gingembrephase_2", "lemopemodv2:gingembrephase_0", "Gingembre"},
			{"riz", "lemopemodv2:rizphase_3", "lemopemodv2:rizphase_0", "Riz"},
			{"chevrefeuille", "lemopemodv2:chevrefeillephase_2", "lemopemodv2:chevrefeillephase_0", "Chèvrefeuille"},
			{"picenli", "lemopemodv2:piceliphase_2", "lemopemodv2:picenliphase_0", "Pissenlit"},
			{"salade", "lemopemodv2:saladestage_2", "lemopemodv2:saladestage_0", "Salade"},
			{"tige_or", "lemopemodv2:tigedorphase_1", "lemopemodv2:tigedorphase_0", "Tige d'or"},
			{"ble", "minecraft:wheat", "minecraft:wheat", "Blé"}, {"carotte", "minecraft:carrots", "minecraft:carrots", "Carotte"},
			{"patate", "minecraft:potatoes", "minecraft:potatoes", "Pomme de terre"},
			{"betterave", "minecraft:beetroots", "minecraft:beetroots", "Betterave"}};

	/** Les recettes : parent A + parent B -> enfant, chance par essai. */
	public static final Object[][] RECETTES = {{"ble", "riz", "avoine", 0.30f}, {"carotte", "betterave", "tomate", 0.30f},
			{"menthe", "picenli", "lavande", 0.30f}, {"gingembre", "tomate", "piment", 0.25f}, {"tomate", "fleur_lune", "courge", 0.20f},
			{"lavande", "menthe", "sauge", 0.25f}, {"ortie", "mandragore", "belladone", 0.20f}, {"fleur_etoile", "lavande", "lys_givre", 0.20f},
			{"lys_givre", "sauge", "orchidee", 0.10f}, {"piment", "plante_dragon", "rose_dragon", 0.10f},
			{"camomille", "menthe", "the", 0.25f}, {"orge", "chevrefeuille", "houblon", 0.25f}, {"myrtille", "fraise", "raisin", 0.25f},
			{"radis", "ail", "raifort", 0.25f}};

	public static class Parent {
		public final String id;
		public final Stats stats;

		Parent(String id, Stats stats) {
			this.id = id;
			this.stats = stats;
		}
	}

	public static String nom(String id) {
		Espece e = Espece.parId(id);
		if (e != null)
			return e.nom;
		for (String[] a : ANCIENNES)
			if (a[0].equals(id))
				return a[3];
		return id;
	}

	/** La plante mure a cette place, ou null. */
	public static Parent parent(IWorld w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		Block b = s.getBlock();
		if (b instanceof PlanteBlock)
			return s.get(PlanteBlock.STADE) >= 3 ? new Parent(((PlanteBlock) b).espece.id, PlanteBlock.stats(w, p)) : null;
		ResourceLocation id = b.getRegistryName();
		if (id == null)
			return null;
		for (String[] a : ANCIENNES)
			if (a[1].equals(id.toString())) {
				if (b instanceof CropsBlock && !((CropsBlock) b).isMaxAge(s))
					return null;
				return new Parent(a[0], Stats.SAUVAGE);
			}
		return null;
	}

	public static List<Parent> parentsAutour(IWorld w, BlockPos p) {
		List<Parent> l = new ArrayList<>();
		for (Direction d : Direction.Plane.HORIZONTAL) {
			Parent x = parent(w, p.offset(d));
			if (x != null)
				l.add(x);
		}
		return l;
	}

	/** La recette pour ces deux parents (dans un sens ou dans l'autre), ou null. */
	public static Object[] recette(String a, String b) {
		for (Object[] r : RECETTES)
			if (r[0].equals(a) && r[1].equals(b) || r[0].equals(b) && r[1].equals(a))
				return r;
		return null;
	}

	/** Un essai de croisement sur le tuteur croise en p. Vrai si une pousse est apparue. */
	public static boolean essayer(World w, BlockPos p, Random r) {
		List<Parent> parents = parentsAutour(w, p);
		if (parents.size() < 2)
			return false;
		java.util.Collections.shuffle(parents, r);
		Parent a = parents.get(0), b = parents.get(1);
		Object[] rec = recette(a.id, b.id);
		float bonus = 1f + (a.stats.resistance + b.stats.resistance) * 0.025f;
		String enfant = null;
		if (rec != null && r.nextFloat() < (Float) rec[3] * bonus)
			enfant = (String) rec[2];
		else if (a.id.equals(b.id) ? r.nextFloat() < 0.6f : r.nextFloat() < 0.3f)
			enfant = r.nextBoolean() ? a.id : b.id;
		if (enfant == null)
			return false;
		return planter(w, p, enfant, Stats.croiser(a.stats, b.stats, r));
	}

	/** Remplace le tuteur croise par une pousse de l'espece donnee. */
	public static boolean planter(World w, BlockPos p, String id, Stats st) {
		Espece e = Espece.parId(id);
		if (e != null && e.bloc() != null) {
			w.setBlockState(p, e.bloc().getDefaultState().with(PlanteBlock.TUTEUR, true), 3);
			TileEntity te = w.getTileEntity(p);
			if (te instanceof PlanteTE) {
				((PlanteTE) te).stats = st;
				te.markDirty();
			}
			return true;
		}
		for (String[] a : ANCIENNES)
			if (a[0].equals(id)) {
				Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(a[2]));
				if (b == null || b == Blocks.AIR)
					return false;
				w.setBlockState(p, b.getDefaultState(), 3);
				return true;
			}
		return false;
	}
}
