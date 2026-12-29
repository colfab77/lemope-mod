package net.mcreator.lemopemod.village;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.LivingEntity;

import net.mcreator.lemopemod.world.ZonesSansMonstres;
import net.mcreator.lemopemod.guilde.Territoires;

/**
 * Ce que la Tour-lanterne fait pour la cite tant qu'un Veilleur la garde : aucun monstre n'y apparait, et au niveau 2 ceux qui entrent
 * la nuit brillent et la cloche previent. Seuls les Veilleurs y travaillent : il en arrive un des qu'un lit est libre.
 */
final class TourLanterne {
	static final String PEUPLE = "veilleur";
	/** Entre deux alertes, en tics. */
	private static final int SILENCE = 1200;

	private TourLanterne() {
	}

	/** Celui qui garde cette tour, ou null. */
	private static Habitant gardien(Territoires.Cite c, Chantier tour) {
		for (Habitant h : c.habitants)
			if (h.poste == tour.id)
				return h;
		return null;
	}

	/** Le peuple du prochain arrivant, si la tour manque de Veilleurs ; sinon null. */
	static String attendu(Territoires.Cite c) {
		Chantier tour = Habitants.trouver(c, Batiment.TOUR_LANTERNE);
		if (tour == null)
			return null;
		int n = 0;
		for (Habitant h : c.habitants)
			if (h.peuple.equals(PEUPLE) && (h.voulu == 0 || h.voulu == tour.id))
				n++;
		return n < Metier.places(tour) ? PEUPLE : null;
	}

	/** Chaque seconde, pour chaque cite chargee. */
	static void seconde(ServerWorld w, Territoires.Cite c, int lits) {
		Chantier tour = Habitants.trouver(c, Batiment.TOUR_LANTERNE);
		Habitant h = tour == null ? null : gardien(c, tour);
		if (h == null)
			ZonesSansMonstres.retirer(w, c.pos);
		else // une boule qui couvre aussi les coins du territoire
			ZonesSansMonstres.declarer(w, c.pos, (int) Math.ceil(c.rayon() * 1.45));
		if (tour == null)
			return;
		if (h == null) {
			Metiers.souci(w, c, null, c.habitants.size() < lits ? "Un Veilleur est en route vers la Tour-lanterne." : "La Tour-lanterne attend un Veilleur : il lui faut un lit libre.", tour.devant());
			return;
		}
		long heure = w.getDayTime() % 24000;
		if (tour.niveauUtile() >= 2 && heure > 12500 && heure < 23500)
			alerter(w, c, tour, h);
	}

	private static void alerter(ServerWorld w, Territoires.Cite c, Chantier tour, Habitant h) {
		LivingEntity vu = null;
		int n = 0, r = c.rayon();
		for (LivingEntity m : w.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(c.pos).grow(r, 24, r), x -> x instanceof IMob && x.isAlive())) {
			if (!w.canSeeSky(m.getPosition())) // ceux des grottes ne derangent personne
				continue;
			if (!m.isPotionActive(Effects.GLOWING)) {
				n++;
				vu = m;
			}
			m.addPotionEffect(new EffectInstance(Effects.GLOWING, 100, 0, false, false));
		}
		if (vu == null || w.getGameTime() - tour.alerte < SILENCE && tour.alerte != 0)
			return;
		tour.alerte = w.getGameTime();
		BlockPos p = tour.devant();
		w.playSound(null, p.up(12), SoundEvents.BLOCK_BELL_USE, SoundCategory.BLOCKS, 4, 1);
		ServerPlayerEntity j = w.getServer().getPlayerList().getPlayerByUUID(c.proprietaire);
		if (j != null)
			j.sendMessage(new StringTextComponent(TextFormatting.GOLD + h.nom + ", à la Tour-lanterne : " + TextFormatting.WHITE
					+ (n > 1 ? n + " monstres sont entrés dans la cité" : "un monstre est entré dans la cité") + ", " + cote(c.pos, vu.getPosition()) + "."), j.getUniqueID());
	}

	private static String cote(BlockPos a, BlockPos b) {
		int x = b.getX() - a.getX(), z = b.getZ() - a.getZ();
		return Math.abs(x) > Math.abs(z) ? x > 0 ? "à l'est" : "à l'ouest" : z > 0 ? "au sud" : "au nord";
	}
}
