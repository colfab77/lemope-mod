package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.item.Items;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.LivingEntity;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.List;
import java.util.ArrayList;

/** Fait le tour de la cite et chasse les monstres. Veille toute la nuit et dort le matin. */
class TravailGarde extends Travail {
	private static final int VIE = 40;
	private LivingEntity ennemi;
	private BlockPos ronde;
	private int coup;
	private final Combat combat = new Combat(this);

	TravailGarde(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
		if (e.getAttribute(Attributes.MAX_HEALTH) != null)
			e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(VIE);
	}

	/** Les heures ou un garde dort : deux gardes ne dorment pas en meme temps. */
	static boolean dort(Habitant h, long heure) {
		return h.id % 2 == 0 ? heure >= 500 && heure < 5500 : heure >= 5500 && heure < 10500;
	}

	@Override
	boolean auTravail(long heure, boolean nuit) {
		return !nuit;
	}

	@Override
	void tic() {
		// il ne porte rien, et ne s'arrete pas le soir
		if (agit() || coup > 0)
			coup -= 5;
		pas();
	}

	/** Un monstre qu'il ose attaquer : ni boss, ni geant. */
	static boolean proie(LivingEntity m) {
		return m instanceof IMob && m.isAlive() && m.getMaxHealth() <= 60 && m.isNonBoss();
	}

	@Override
	void pas() {
		outil(niveau() >= 4 ? Items.DIAMOND_SWORD : niveau() >= 2 ? Items.IRON_SWORD : Items.STONE_SWORD);
		if (e.ticksExisted % 100 < 5)
			e.heal(2);
		if (c.registre.raids.combat()) {
			ennemi = null;
			combat.tic(Combat.Art.LAME, 3 + 3 * niveau());
			return;
		}
		if (ennemi != null && (!ennemi.isAlive() || !c.contient(c.dim, ennemi.getPosition(), 10) || e.getDistanceSq(ennemi) > 40 * 40))
			ennemi = null;
		if (ennemi == null && e.ticksExisted % 20 < 5) {
			double loin = 10 + 10 * niveau();
			for (LivingEntity m : w.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(e.getPosition()).grow(loin, 6, loin), TravailGarde::proie))
				if (c.contient(c.dim, m.getPosition(), 4) && (ennemi == null || e.getDistanceSq(m) < e.getDistanceSq(ennemi)) && e.canEntityBeSeen(m))
					ennemi = m;
			if (ennemi != null)
				e.dire("À l'attaque !", 40);
		}
		if (ennemi != null) {
			fait("Chasse un monstre");
			e.getLookController().setLookPositionWithEntity(ennemi, 60, 60);
			if (e.getDistanceSq(ennemi) > 6.5) {
				if (e.ticksExisted % 10 < 5)
					e.getNavigator().tryMoveToEntityLiving(ennemi, 0.75);
				if (e.getNavigator().noPath() && r.nextInt(30) == 0)
					ennemi = null;
				return;
			}
			if (coup > 0)
				return;
			coup = 20;
			e.swingArm(Hand.MAIN_HAND);
			e.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 0.8F, 1);
			// un creeper ne doit pas avoir le temps d'exploser dans la ville
			ennemi.attackEntityFrom(DamageSource.causeMobDamage(e), ennemi instanceof CreeperEntity ? 40 : 3 + 3 * niveau());
			return;
		}
		fait("Fait sa ronde");
		if (ronde == null) {
			List<BlockPos> l = new ArrayList<>();
			for (Chantier x : c.chantiers)
				l.add(x.devant());
			for (Zone z : c.registre.zones)
				l.add(new BlockPos(z.x0 - 1, z.y + 1, z.z0 - 1));
			ronde = l.get(r.nextInt(l.size()));
			ronde = new BlockPos(ronde.getX(), Terrain.sol(w, ronde.getX(), ronde.getZ()) + 1, ronde.getZ());
			if (!w.isBlockLoaded(ronde))
				ronde = null;
			return;
		}
		if (e.ticksExisted < repos)
			return;
		if (aller(ronde, 2.5, 0.42)) {
			ronde = null;
			repos = e.ticksExisted + 60 + r.nextInt(100);
		}
	}

	@Override
	void abandonner(BlockPos p) {
		ronde = null;
	}

	@Override
	void quitter() {
		ennemi = null;
	}
}
