package net.mcreator.lemopemod.village;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.tags.ItemTags;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.block.material.Material;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.IGrowable;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.common.Tags;

import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.deco.SolsBiomes;
import net.mcreator.lemopemod.agriculture.FeuillesFruitierBlock;

import java.util.Set;
import java.util.List;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.ArrayDeque;

/** Abat les vrais arbres du territoire, un par un, et replante a la meme place. Sans arbre, il fait pousser les siens autour de son poste. */
class TravailBucheron extends Travail {
	private static final int TRONC_MAX = 160, PLANTS_MAX = 12;
	private static final Map<Item, ItemStack> PLANCHES = new HashMap<>();
	private final List<BlockPos> arbres = new ArrayList<>(), plants = new ArrayList<>();
	private final Set<BlockPos> ecartes = new HashSet<>();
	private int balayage, prochainTour;
	private BlockPos pied;
	private List<BlockPos> tronc;

	TravailBucheron(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
	}

	private int rayon() {
		return niveau() >= 2 ? 44 : 30;
	}

	@Override
	void pas() {
		outil(niveau() >= 2 ? Items.IRON_AXE : Items.STONE_AXE);
		if (tronc != null) {
			abattre();
			return;
		}
		if (pied == null && arbres.isEmpty() && e.ticksExisted >= prochainTour)
			chercherArbres();
		if (pied == null && !arbres.isEmpty()) {
			BlockPos mieux = null;
			for (BlockPos p : arbres)
				if (mieux == null || p.distanceSq(e.getPosition()) < mieux.distanceSq(e.getPosition()))
					mieux = p;
			arbres.remove(mieux);
			if (c.registre.reserver(h, mieux, Metiers.tic(w)) && lireTronc(mieux) != null)
				pied = mieux;
			return;
		}
		if (pied == null) {
			if (e.ticksExisted < prochainTour)
				soigner();
			return;
		}
		fait("Va couper un arbre");
		if (!aller(pied, 3.2))
			return;
		tronc = lireTronc(pied);
		if (tronc == null) {
			pied = null;
			return;
		}
		fait("Coupe un arbre");
		regarder(pied);
		agir(Math.min(400, tronc.size() * (niveau() >= 2 ? 9 : 16)));
	}

	@Override
	void abandonner(BlockPos p) {
		ecartes.add(p);
		if (p.equals(pied)) {
			pied = null;
			tronc = null;
		}
	}

	/** Passe toutes les colonnes du terrain en revue, un morceau a la fois. */
	private void chercherArbres() {
		int n = rayon() * 2 + 1;
		fait("Cherche un arbre");
		for (int i = 0; i < 500 && balayage < n * n; i++, balayage++) {
			BlockPos p = pied(ch.coin.getX() + ch.largeur() / 2 - rayon() + balayage % n, ch.coin.getZ() + ch.profondeur() / 2 - rayon() + balayage / n);
			if (p != null && !ecartes.contains(p))
				arbres.add(p);
		}
		if (balayage < n * n) {
			if (arbres.size() < 6)
				return; // continuer a la prochaine fois
		}
		if (balayage >= n * n) {
			balayage = 0;
			if (arbres.isEmpty())
				prochainTour = e.ticksExisted + 1200;
		}
	}

	private static boolean feuille(BlockState s) {
		return s.isIn(BlockTags.LEAVES) || s.getMaterial() == Material.LEAVES;
	}

	/** Le pied de l'arbre dans cette colonne, ou null. */
	private BlockPos pied(int x, int z) {
		if (!w.isBlockLoaded(new BlockPos(x, 64, z)) || !c.contient(c.dim, new BlockPos(x, 64, z), 8) || c.chantiers.stream().anyMatch(k -> k.couvre(x, z)))
			return null;
		BlockPos.Mutable p = new BlockPos.Mutable(x, 0, z);
		BlockPos bas = null;
		int haut = w.getHeight(Heightmap.Type.WORLD_SURFACE, x, z) - 1;
		for (int y = haut; y > Math.max(0, haut - 40); y--) {
			p.setY(y);
			BlockState s = w.getBlockState(p);
			if (s.isIn(BlockTags.LOGS))
				bas = p.toImmutable();
			else if (bas != null && bas.getY() == y + 1 && terre(s))
				return bas;
			else if (!feuille(s) && s.getMaterial().blocksMovement())
				return null;
		}
		return null;
	}

	private static boolean terre(BlockState s) {
		Material m = s.getMaterial();
		return m == Material.EARTH || m == Material.ORGANIC || m == Material.SAND || s.isIn(Tags.Blocks.DIRT);
	}

	/** Les buches de l'arbre, de haut en bas ; null si ce n'est pas un arbre sauvage (pas de feuilles naturelles, ou un fruitier). */
	private List<BlockPos> lireTronc(BlockPos bas) {
		if (!w.getBlockState(bas).isIn(BlockTags.LOGS))
			return null;
		List<BlockPos> l = new ArrayList<>();
		Set<BlockPos> vus = new HashSet<>();
		ArrayDeque<BlockPos> file = new ArrayDeque<>();
		file.add(bas);
		vus.add(bas);
		int feuilles = 0;
		while (!file.isEmpty()) {
			BlockPos p = file.poll();
			l.add(p);
			if (l.size() > TRONC_MAX)
				return null;
			for (BlockPos q : BlockPos.getAllInBoxMutable(p.add(-1, 0, -1), p.add(1, 1, 1))) {
				BlockState s = w.getBlockState(q);
				if (s.getBlock() instanceof FeuillesFruitierBlock)
					return null;
				if (feuille(s) && !(s.hasProperty(LeavesBlock.PERSISTENT) && s.get(LeavesBlock.PERSISTENT)))
					feuilles++;
				if (s.isIn(BlockTags.LOGS) && Math.abs(q.getX() - bas.getX()) <= 8 && Math.abs(q.getZ() - bas.getZ()) <= 8 && vus.add(q.toImmutable()))
					file.add(q.toImmutable());
			}
		}
		for (BlockPos p : l) // une construction du joueur touche ce bois : on n'y touche pas
			if (c.chantiers.stream().anyMatch(k -> k.couvre(p.getX(), p.getZ())) || w.getTileEntity(p) != null)
				return null;
		l.sort((a, b) -> b.getY() - a.getY());
		return feuilles < 4 ? null : l;
	}

	private void abattre() {
		List<BlockPos> l = lireTronc(pied);
		tronc = null;
		if (l == null) {
			pied = null;
			return;
		}
		Item plant = plant(l);
		List<BlockPos> bases = new ArrayList<>();
		int i = 0;
		for (BlockPos p : l) {
			BlockState s = w.getBlockState(p);
			ajouter(Block.getDrops(s, w, p, null, e, e.getHeldItemMainhand()));
			if (i++ < 12)
				w.playEvent(2001, p, Block.getStateId(s));
			w.setBlockState(p, Blocks.AIR.getDefaultState(), 3);
			if (p.getY() == pied.getY() && terre(w.getBlockState(p.down())))
				bases.add(p);
		}
		w.playSound(null, pied, SoundEvents.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, SoundCategory.BLOCKS, 0.5F, 0.7F);
		if (plant instanceof BlockItem) {
			if (bases.size() < 4 && !bases.isEmpty())
				bases = bases.subList(0, 1);
			for (BlockPos p : bases)
				planter(p, ((BlockItem) plant).getBlock());
		}
		pied = null;
		attendre(20);
	}

	private boolean planter(BlockPos p, Block b) {
		BlockState s = b.getDefaultState();
		if (!w.isAirBlock(p) || !s.isValidPosition(w, p))
			return false;
		w.setBlockState(p, s, 3);
		w.playSound(null, p, SoundEvents.BLOCK_GRASS_PLACE, SoundCategory.BLOCKS, 0.8F, 1);
		return true;
	}

	/** La pousse de cet arbre : celle que donnent ses feuilles. */
	private Item plant(List<BlockPos> l) {
		for (BlockPos p : l)
			for (BlockPos q : BlockPos.getAllInBoxMutable(p.add(-1, 0, -1), p.add(1, 1, 1))) {
				BlockState s = w.getBlockState(q);
				if (!feuille(s))
					continue;
				ResourceLocation id = s.getBlock().getRegistryName();
				if (id != null && id.getPath().endsWith("_leaves")) {
					Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id.getNamespace(), id.getPath().replace("_leaves", "_sapling")));
					if (i instanceof BlockItem)
						return i;
				}
				for (int k = 0; k < 120; k++)
					for (ItemStack d : Block.getDrops(s, w, q, null))
						if (d.getItem() instanceof BlockItem && (((BlockItem) d.getItem()).getBlock() instanceof SaplingBlock || d.getItem().isIn(ItemTags.SAPLINGS)))
							return d.getItem();
				return null;
			}
		return null;
	}

	/** Plus d'arbre : il plante autour de son poste, et prend soin des pousses. */
	private void soigner() {
		if (rangerDeja())
			return;
		plants.removeIf(p -> !(w.getBlockState(p).getBlock() instanceof SaplingBlock));
		if (plants.size() < PLANTS_MAX && r.nextInt(3) == 0) {
			BlockPos p = placeLibre(w);
			if (p == null) {
				if (plants.isEmpty())
					souci("Il n'y a pas d'arbre à couper, ni de place pour en planter.");
				return;
			}
			plants.add(p);
			if (SolsBiomes.naturel(w.getBlockState(p.down()))) // desert ou neige : un trou de bonne terre
				w.setBlockState(p.down(), Blocks.DIRT.getDefaultState(), 3);
			if (!w.isAirBlock(p))
				w.destroyBlock(p, false);
			Block b = ch.murs.bloc("sapling");
			w.setBlockState(p, (b instanceof SaplingBlock ? b : Blocks.OAK_SAPLING).getDefaultState(), 3);
			if (!w.getBlockState(p).isValidPosition(w, p))
				w.setBlockState(p, Blocks.AIR.getDefaultState(), 3);
		}
		if (plants.isEmpty())
			return;
		BlockPos p = plants.get(0);
		fait("Soigne ses jeunes arbres");
		if (!aller(p, 2.6))
			return;
		regarder(p);
		agir(80);
		plants.add(plants.remove(0));
		BlockState s = w.getBlockState(p);
		if (r.nextInt(4) == 0 && s.getBlock() instanceof IGrowable) {
			((IGrowable) s.getBlock()).grow(w, r, p, s);
			w.playEvent(2005, p, 0);
		}
		if (w.getBlockState(p).isIn(BlockTags.LOGS)) {
			prochainTour = 0;
			ecartes.clear();
		}
	}

	private BlockPos placeLibre(World monde) {
		for (int i = 0; i < 30; i++) {
			int x = ch.coin.getX() + ch.largeur() / 2 + (r.nextInt(9) - 4) * 5, z = ch.coin.getZ() + ch.profondeur() / 2 + (r.nextInt(9) - 4) * 5;
			BlockPos p = new BlockPos(x, 64, z);
			if (!monde.isBlockLoaded(p) || !c.contient(c.dim, p, -2) || Math.abs(x - c.pos.getX()) < 6 && Math.abs(z - c.pos.getZ()) < 6
					|| c.chantiers.stream().anyMatch(k -> x >= k.coin.getX() - 3 && z >= k.coin.getZ() - 3 && x <= k.coin.getX() + k.largeur() + 2 && z <= k.coin.getZ() + k.profondeur() + 2)
					|| c.registre.zones.stream().anyMatch(k -> k.touche(x - 2, z - 2, x + 2, z + 2)))
				continue;
			p = new BlockPos(x, Terrain.sol(monde, x, z) + 1, z);
			Block sol = monde.getBlockState(p.down()).getBlock();
			boolean libre = sol == Blocks.GRASS_BLOCK || sol == Blocks.DIRT || sol == Blocks.PODZOL || sol.isIn(Tags.Blocks.DIRT) || SolsBiomes.naturel(monde.getBlockState(p.down()));
			for (int y = 0; y < 8 && libre; y++)
				libre = monde.isAirBlock(p.up(y)) || y == 0 && monde.getBlockState(p).getMaterial().isReplaceable() && monde.getFluidState(p).isEmpty();
			if (libre)
				return p;
		}
		return null;
	}

	/** Niveau 2, la scierie : une buche sur deux devient des planches. */
	@Override
	void preparer() {
		if (niveau() < 2)
			return;
		List<ItemStack> faites = new ArrayList<>();
		for (ItemStack s : h.sac) {
			ItemStack p = s.getItem().isIn(ItemTags.LOGS) ? planches(s.getItem()) : ItemStack.EMPTY;
			int n = s.getCount() / 2;
			if (p.isEmpty() || n == 0)
				continue;
			s.shrink(n);
			for (int k = n * p.getCount(); k > 0; k -= 64)
				faites.add(new ItemStack(p.getItem(), Math.min(64, k)));
		}
		ajouter(faites);
	}

	private ItemStack planches(Item buche) {
		return PLANCHES.computeIfAbsent(buche, b -> {
			for (IRecipe<?> x : w.getServer().getRecipeManager().getRecipes())
				if (x.getType() == IRecipeType.CRAFTING && x.getRecipeOutput().getItem().isIn(ItemTags.PLANKS)) {
					int n = 0;
					boolean oui = true;
					for (Ingredient i : x.getIngredients())
						if (!i.hasNoMatchingItems()) {
							n++;
							oui &= i.test(new ItemStack(b));
						}
					if (n == 1 && oui)
						return x.getRecipeOutput().copy();
				}
			return ItemStack.EMPTY;
		});
	}
}
