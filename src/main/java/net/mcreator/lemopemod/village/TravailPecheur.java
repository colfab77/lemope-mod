package net.mcreator.lemopemod.village;

import net.minecraft.loot.LootTables;
import net.minecraft.loot.LootParameters;
import net.minecraft.loot.LootParameterSets;
import net.minecraft.loot.LootContext;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.fluid.Fluids;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.List;
import java.util.ArrayList;

/** Peche depuis le ponton de son poste. Niveau 2 : le poisson est fume avant d'etre range. */
class TravailPecheur extends Travail {
	/** { ou se tenir, ou lancer la ligne }. */
	private final List<BlockPos[]> places = new ArrayList<>();
	private BlockPos[] ici;
	private int prises;
	private boolean lance;

	TravailPecheur(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
	}

	@Override
	int charge() {
		return 6 + 6 * niveau();
	}

	@Override
	void pas() {
		outil(Items.FISHING_ROD);
		if (places.isEmpty())
			chercherPlaces(true);
		if (places.isEmpty())
			chercherPlaces(false); // une mare peu profonde vaut mieux que rien
		if (places.isEmpty()) {
			souci("Il n'y a pas d'eau au bout du ponton : je ne peux pas pêcher.");
			return;
		}
		if (ici == null || prises <= 0) {
			ici = places.get(r.nextInt(places.size()));
			if (!c.registre.reserver(h, ici[0], Metiers.tic(w))) {
				ici = null;
				return;
			}
			prises = 5 + r.nextInt(6);
			lance = false;
		}
		fait("Pêche");
		if (!aller(ici[0], 1.3))
			return;
		regarder(ici[1]);
		if (!lance) {
			lance = true;
			w.playSound(null, e.getPosition(), SoundEvents.ENTITY_FISHING_BOBBER_THROW, SoundCategory.NEUTRAL, 0.6F, 0.6F);
			w.spawnParticle(ParticleTypes.FISHING, ici[1].getX() + 0.5, ici[1].getY() + 1, ici[1].getZ() + 0.5, 10, 0.2, 0, 0.2, 0.05);
			attendre(200 - 20 * niveau() + r.nextInt(140));
			return;
		}
		lance = false;
		prises--;
		w.spawnParticle(ParticleTypes.SPLASH, ici[1].getX() + 0.5, ici[1].getY() + 1, ici[1].getZ() + 0.5, 25, 0.2, 0.1, 0.2, 0.1);
		w.playSound(null, ici[1], SoundEvents.ENTITY_FISHING_BOBBER_SPLASH, SoundCategory.NEUTRAL, 0.4F, 1);
		LootContext k = new LootContext.Builder(w).withRandom(r).withParameter(LootParameters.field_237457_g_, Vector3d.copyCentered(ici[1])).withParameter(LootParameters.TOOL, new ItemStack(Items.FISHING_ROD))
				.build(LootParameterSets.FISHING);
		ajouter(w.getServer().getLootTableManager().getLootTableFromLocation(r.nextInt(15) == 0 ? LootTables.GAMEPLAY_FISHING : LootTables.GAMEPLAY_FISHING_FISH).generate(k));
		agir(20);
	}

	@Override
	void abandonner(BlockPos p) {
		places.removeIf(x -> x[0].equals(p));
		ici = null;
	}

	private void chercherPlaces(boolean profond) {
		for (int x = ch.coin.getX(); x < ch.coin.getX() + ch.largeur(); x++)
			for (int z = ch.coin.getZ(); z < ch.coin.getZ() + ch.profondeur(); z++) {
				BlockPos p = new BlockPos(x, ch.coin.getY() + 1, z);
				if (!w.isBlockLoaded(p) || !w.isAirBlock(p) || !w.isAirBlock(p.up()) || !w.canSeeSky(p) || !w.getBlockState(p.down()).isSolidSide(w, p.down(), net.minecraft.util.Direction.UP))
					continue;
				for (int i = 0; i < 8; i++) {
					int dx = Math.round((float) Math.cos(i * Math.PI / 4) * 4), dz = Math.round((float) Math.sin(i * Math.PI / 4) * 4);
					BlockPos q = p.add(dx, -1, dz);
					while (q.getY() > ch.coin.getY() - 6 && w.isAirBlock(q))
						q = q.down();
					if (w.getFluidState(q).getFluid() == Fluids.WATER && (!profond || w.getFluidState(q.down()).getFluid() == Fluids.WATER) && w.isAirBlock(q.up())) {
						places.add(new BlockPos[]{p, q});
						break;
					}
				}
			}
	}

	@Override
	void preparer() {
		if (niveau() < 2)
			return;
		for (int i = 0; i < h.sac.size(); i++) {
			ItemStack s = h.sac.get(i);
			if (s.getItem() == Items.COD || s.getItem() == Items.SALMON)
				h.sac.set(i, new ItemStack(s.getItem() == Items.COD ? Items.COOKED_COD : Items.COOKED_SALMON, s.getCount()));
		}
	}
}
