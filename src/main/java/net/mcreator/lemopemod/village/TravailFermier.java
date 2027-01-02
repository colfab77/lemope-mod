package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Direction;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItem;
import net.minecraft.block.material.Material;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.outils.Cultures;
import net.mcreator.lemopemod.invocation.GoalFermier;
import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.deco.SolsBiomes;
import net.mcreator.lemopemod.agriculture.TuteurBlock;
import net.mcreator.lemopemod.agriculture.Recolte;
import net.mcreator.lemopemod.agriculture.PlanteBlock;
import net.mcreator.lemopemod.agriculture.GraineItem;
import net.mcreator.lemopemod.agriculture.Espece;

import java.util.List;

/** Cultive les champs traces par le joueur : recolter, becher, semer, arroser. Avec le ble, il fait du pain tant que la cite en manque. */
class TravailFermier extends Travail {
	private static final int RECOLTER = 0, BECHER = 1, SEMER = 2, ARROSER = 3;
	/** La terre visee, et ce qu'il va y faire. */
	private BlockPos sol;
	private int quoi, sansGraine;
	private Zone champ;

	TravailFermier(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
	}

	@Override
	int garder(ItemStack s) {
		return GoalFermier.estGraine(s) ? 24 : 0;
	}

	@Override
	void pas() {
		if (sol == null) {
			choisir();
			if (sol == null)
				return;
		}
		outil(quoi == BECHER ? niveau() >= 2 ? Items.IRON_HOE : Items.STONE_HOE : quoi == ARROSER ? Items.WATER_BUCKET : Items.AIR);
		if (quoi == SEMER && graine(champ).isEmpty()) {
			chercherGraines();
			return;
		}
		fait(quoi == RECOLTER ? "Récolte son champ" : quoi == BECHER ? "Bêche la terre" : quoi == SEMER ? "Sème" : "Arrose son champ");
		if (!aller(sol.up(), 2.4))
			return;
		regarder(sol.up());
		travailler();
		agir(quoi == ARROSER ? 15 : niveau() >= 2 ? 5 : quoi == BECHER ? 15 : 10);
		sol = null;
	}

	@Override
	void abandonner(BlockPos p) {
		c.registre.reserver(h, p, Metiers.tic(w));
		sol = null;
	}

	private void choisir() {
		sol = null;
		int mieux = Integer.MAX_VALUE, champs = 0, bons = 0;
		for (Zone z : c.registre.zones) {
			if (z.sorte != Zone.Sorte.CHAMP)
				continue;
			champs++;
			if (!w.isAreaLoaded(new BlockPos(z.x0, 64, z.z0), new BlockPos(z.x1, 64, z.z1)))
				continue;
			for (int x = z.x0; x <= z.x1; x++)
				for (int k = z.z0; k <= z.z1; k++) {
					int y = Terrain.sol(w, x, k);
					if (Math.abs(y - z.y) > 4)
						continue;
					BlockPos p = new BlockPos(x, y, k);
					int t = aFaire(z, p);
					bons += t >= 0 || plante(w.getBlockState(p.up())) ? 1 : 0;
					if (t < 0 || t == SEMER && e.ticksExisted < sansGraine)
						continue;
					// le plus utile d'abord, puis le plus pres
					int note = t * 4000 + (int) p.distanceSq(e.getPosition()) + (t == ARROSER ? r.nextInt(300) : 0);
					if (note < mieux && c.registre.libre(h, p, Metiers.tic(w))) {
						mieux = note;
						sol = p;
						quoi = t;
						champ = z;
					}
				}
		}
		if (champs == 0)
			souci("Je n'ai pas de champ : trace-m'en un depuis mon poste, dans la vue du dessus.");
		else if (sol == null && bons == 0 && !aRanger())
			souci("Rien ne pousse sur le sol de mon champ : efface-le et trace-le ailleurs.");
		else if (sol == null && !rangerDeja())
			repos = e.ticksExisted + 200;
		else if (sol != null)
			c.registre.reserver(h, sol, Metiers.tic(w));
	}

	static boolean plante(BlockState s) {
		return s.getBlock() instanceof CropsBlock || s.getBlock() instanceof PlanteBlock || s.getBlock() instanceof TuteurBlock || Cultures.estCulture(s);
	}

	static boolean mure(BlockState s) {
		Block b = s.getBlock();
		return b instanceof PlanteBlock ? s.get(PlanteBlock.STADE) >= 3 : b instanceof CropsBlock && ((CropsBlock) b).isMaxAge(s) || Cultures.recoltable(s);
	}

	private int aFaire(Zone z, BlockPos p) {
		BlockState t = w.getBlockState(p), s = w.getBlockState(p.up());
		Block b = t.getBlock();
		if (plante(s))
			return mure(s) ? RECOLTER : s.ticksRandomly() ? ARROSER : -1;
		Material m = s.getMaterial();
		boolean libre = s.getBlock() == Blocks.AIR || w.isAirBlock(p.up()) || m == Material.PLANTS || m == Material.TALL_PLANTS || s.getBlock() == Blocks.SNOW;
		if (!libre)
			return -1;
		if (b instanceof FarmlandBlock)
			return SEMER;
		// le sable, l'argile ou la neige tassee d'une cite au desert ou dans le Nord : il y met de la bonne terre
		Material g = t.getMaterial();
		return g == Material.EARTH || g == Material.ORGANIC || g == Material.SAND || g == Material.CLAY || b == Blocks.GRASS_PATH || SolsBiomes.naturel(t) ? BECHER : -1;
	}

	private void travailler() {
		BlockPos haut = sol.up();
		BlockState s = w.getBlockState(haut);
		if (aFaire(champ, sol) != quoi)
			return;
		switch (quoi) {
			case RECOLTER :
				String donnee = GoalFermier.graineDe(w, haut, s);
				List<ItemStack> l = Recolte.cueillir(w, haut);
				if (l == null) {
					l = Block.getDrops(s, w, haut, w.getTileEntity(haut));
					w.setBlockState(haut, Blocks.AIR.getDefaultState(), 3);
				}
				ajouter(l);
				if (!champ.choix.isEmpty() && !champ.choix.equals(donnee)) // le joueur veut autre chose ici
					w.setBlockState(haut, Blocks.AIR.getDefaultState(), 3);
				break;
			case BECHER :
				if (!w.isAirBlock(haut))
					w.destroyBlock(haut, false);
				if (SolsBiomes.naturel(w.getBlockState(sol.down())) || w.getBlockState(sol.down()).getMaterial() == Material.SAND)
					w.setBlockState(sol.down(), Blocks.DIRT.getDefaultState(), 2); // le sable ne coule plus dessous
				w.setBlockState(sol, Blocks.FARMLAND.getDefaultState().with(FarmlandBlock.MOISTURE, 7), 3);
				w.playSound(null, sol, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1, 1);
				break;
			case SEMER :
				semer(graine(champ));
				break;
			default :
				int n = niveau() >= 2 ? 2 : 1;
				w.setBlockState(sol, w.getBlockState(sol).getBlock() instanceof FarmlandBlock ? w.getBlockState(sol).with(FarmlandBlock.MOISTURE, 7) : w.getBlockState(sol), 2);
				for (int i = 0; i < n; i++)
					if (w.getBlockState(haut).ticksRandomly())
						w.getBlockState(haut).randomTick(w, haut, w.rand);
				w.spawnParticle(ParticleTypes.SPLASH, haut.getX() + 0.5, haut.getY() + 0.6, haut.getZ() + 0.5, 10, 0.3, 0.1, 0.3, 0.05);
				w.playSound(null, haut, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 0.25F, 1.6F);
		}
	}

	private void semer(ItemStack g) {
		if (g.isEmpty())
			return;
		if (!w.isAirBlock(sol.up()))
			w.destroyBlock(sol.up(), false);
		if (Espece.parGraine(g.getItem()) != null) {
			if (!GraineItem.planter(w, sol, Direction.UP, g))
				return;
		} else {
			Block b = Cultures.blocDeGraine(g.getItem());
			if (b == null && g.getItem() instanceof BlockItem)
				b = ((BlockItem) g.getItem()).getBlock();
			if (b == null)
				return;
			w.setBlockState(sol.up(), b.getDefaultState(), 3);
			w.playSound(null, sol, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 1, 1);
		}
		g.shrink(1);
		h.sac.removeIf(ItemStack::isEmpty);
	}

	private static boolean voulue(Zone z, ItemStack s) {
		return GoalFermier.estGraine(s) && (z.choix.isEmpty() || z.choix.equals(String.valueOf(s.getItem().getRegistryName())));
	}

	private ItemStack graine(Zone z) {
		return trouver(s -> voulue(z, s));
	}

	private void chercherGraines() {
		Zone z = champ;
		fait("Va chercher des graines");
		int t = chercher(s -> voulue(z, s), 32);
		if (t >= 0)
			return;
		if (z.choix.isEmpty() || z.choix.equals("minecraft:wheat_seeds")) {
			ajouter(new ItemStack(Items.WHEAT_SEEDS, 8)); // il en trouve toujours dans les herbes
			attendre(60);
			return;
		}
		Metiers.souci(w, c, h, "Un champ attend ses graines : mets-en dans l'entrepôt, ou change ce qu'on y sème.", z.milieu());
		e.dire("Il me manque des graines.", 80);
		sansGraine = e.ticksExisted + 600;
		sol = null;
	}

	/** Le four du poste : trois bles font un pain, tant que la cite n'a pas assez a manger. */
	@Override
	void preparer() {
		if (Metiers.repas(w, c) >= c.habitants.size() * 8)
			return;
		int ble = 0;
		for (ItemStack s : h.sac)
			ble += s.getItem() == Items.WHEAT ? s.getCount() : 0;
		int pains = ble / 3, reste = pains * 3;
		if (pains == 0)
			return;
		for (ItemStack s : h.sac)
			if (s.getItem() == Items.WHEAT && reste > 0) {
				int n = Math.min(reste, s.getCount());
				s.shrink(n);
				reste -= n;
			}
		h.sac.removeIf(ItemStack::isEmpty);
		for (; pains > 0; pains -= 64)
			ajouter(new ItemStack(Items.BREAD, Math.min(64, pains)));
	}
}
