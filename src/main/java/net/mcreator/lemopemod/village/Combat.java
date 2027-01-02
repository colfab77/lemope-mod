package net.mcreator.lemopemod.village;

import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.LivingEntity;

/** Le combat d'un habitant pendant un raid : garde au corps a corps, archer et mage a distance, et le soin des allies. */
final class Combat {
	enum Art {
		LAME, ARC, MAGIE, SOIN
	}

	private final Travail t;
	private LivingEntity ennemi;
	private int pret, voir;
	private boolean repli;
	/** Ses coups touchent aussi les ennemis colles a sa cible. */
	boolean balaye;

	Combat(Travail t) {
		this.t = t;
	}

	static Art art(Aventurier a) {
		switch (a.classe) {
			case ARCHER :
				return Art.ARC;
			case MAGE :
				return Art.MAGIE;
			case SOIGNEUR :
				return Art.SOIN;
			default :
				return Art.LAME;
		}
	}

	/** A plusieurs sur la meme cible, chaque coup compte (sauf contre un boss). */
	private void frapper(LivingEntity m, float degats) {
		if (m.isNonBoss() && !net.mcreator.lemopemod.LemopeBossIA.estBoss(m))
			m.hurtResistantTime = 0;
		m.attackEntityFrom(DamageSource.causeMobDamage(t.e), degats);
	}

	/** Un bout du combat (toutes les cinq images). */
	void tic(Art art, float degats) {
		HabitantEntity e = t.e;
		Raids raid = t.c.registre.raids;
		Alerte alerte = t.c.registre.alerte;
		boolean alarme = !raid.combat();
		degats *= t.c.registre.fumoir.elan(t.w);
		if (e.ticksExisted % 100 < 5)
			e.heal(1);
		if (art == Art.SOIN && e.ticksExisted >= pret) {
			LivingEntity blesse = null;
			for (HabitantEntity h : t.w.getEntitiesWithinAABB(HabitantEntity.class, e.getBoundingBox().grow(12, 5, 12), h -> h.isAlive() && h.getHealth() < h.getMaxHealth() * 0.7F))
				if (blesse == null || h.getHealth() < blesse.getHealth())
					blesse = h;
			if (blesse != null) {
				pret = e.ticksExisted + 50;
				blesse.heal(3 + degats / 2);
				t.w.spawnParticle(ParticleTypes.HEART, blesse.getPosX(), blesse.getPosY() + 1.6, blesse.getPosZ(), 5, 0.4, 0.4, 0.4, 0);
				e.swingArm(Hand.MAIN_HAND);
				e.playSound(SoundEvents.BLOCK_BEACON_POWER_SELECT, 0.5F, 1.6F);
				t.fait("Soigne les blessés");
				return;
			}
		}
		if (art == Art.SOIN && t.h.aventure == null) { // quelqu'un de l'infirmerie : il suit les blesses, il ne se bat pas
			LivingEntity loin = null;
			for (HabitantEntity h : t.w.getEntitiesWithinAABB(HabitantEntity.class, e.getBoundingBox().grow(40, 8, 40), h -> h != e && h.defend() && h.isAlive() && h.getHealth() < h.getMaxHealth() * 0.7F))
				if (loin == null || e.getDistanceSq(h) < e.getDistanceSq(loin))
					loin = h;
			t.fait(loin == null ? "Attend les blessés" : "Rejoint un blessé");
			if (loin == null)
				t.aller(t.ch.devant(), 4, 0.6);
			else if (e.getDistanceSq(loin) > 8 * 8 && e.ticksExisted % 10 < 5)
				e.getNavigator().tryMoveToEntityLiving(loin, 0.75);
			return;
		}
		if (alarme && !repli && e.getHealth() < e.getMaxHealth() * 0.3F && e.getDistanceSq(t.c.pos.getX() + 0.5, t.c.pos.getY(), t.c.pos.getZ() + 0.5) > 64) {
			repli = true; // blesse : il se soigne avant de revenir
			e.dire("Je suis blessé, couvrez-moi !", 60);
		}
		if (repli) {
			repli = alarme && e.getHealth() < e.getMaxHealth() * 0.7F;
			t.fait("Se soigne à l'hôtel de ville");
			if (t.aller(t.c.pos, 7, 0.8) && e.ticksExisted % 40 < 5)
				e.heal(2);
			return;
		}
		if (ennemi != null && !ennemi.isAlive())
			ennemi = null;
		if (e.ticksExisted >= voir) {
			voir = e.ticksExisted + 20;
			ennemi = null;
			boolean murs = !alarme && Murs.fermes(t.c);
			for (LivingEntity m : alarme ? alerte.ennemis() : raid.ennemis(t.w)) // derriere un mur, on ne court pas dehors
				if ((!murs || e.getDistanceSq(m) < 12 * 12 || e.canEntityBeSeen(m) && e.getDistanceSq(m) < 24 * 24 || raid.entre(t.c, m)) && m.isAlive() && e.getDistanceSq(m) < (alarme ? 160 * 160 : 64 * 64) && (ennemi == null || e.getDistanceSq(m) < e.getDistanceSq(ennemi)))
					ennemi = m;
		}
		boolean ensemble = alarme && ennemi != null && alerte.rassemble(t.w, e, ennemi);
		if (ennemi == null || ensemble) {
			t.fait(ensemble ? "Attend les autres pour attaquer" : "Attend l'ennemi");
			BlockPos p = alarme ? alerte.ralliement(t.w, t.c) : raid.ralliement(t.w, t.c);
			t.aller(p.add(t.h.id % 5 - 2, 0, t.h.id / 5 % 3 - 1), 3, 0.7);
			return;
		}
		t.fait("Défend la cité");
		e.getLookController().setLookPositionWithEntity(ennemi, 60, 60);
		boolean tire = art == Art.ARC || art == Art.MAGIE;
		double d = e.getDistanceSq(ennemi), portee = tire ? art == Art.ARC ? 18 * 18 : 12 * 12 : 6.5;
		if (d > portee || tire && !e.canEntityBeSeen(ennemi)) {
			if (d > 20 * 20)
				t.aller(ennemi.getPosition(), 3, 0.8);
			else if (e.ticksExisted % 10 < 5)
				e.getNavigator().tryMoveToEntityLiving(ennemi, 0.8);
			return;
		}
		if (tire)
			e.getNavigator().clearPath();
		if (e.ticksExisted < pret)
			return;
		pret = e.ticksExisted + (tire ? 35 : 20);
		e.swingArm(Hand.MAIN_HAND);
		if (art == Art.ARC)
			Raids.fleche(t.w, e, e.getPosX(), e.getPosYEye(), e.getPosZ(), ennemi, degats);
		else {
			if (art == Art.MAGIE) {
				Vector3d a = e.getEyePosition(1), b = ennemi.getPositionVec().add(0, ennemi.getHeight() / 2, 0).subtract(a);
				for (int i = 1; i <= 12; i++)
					t.w.spawnParticle(ParticleTypes.WITCH, a.x + b.x * i / 12, a.y + b.y * i / 12, a.z + b.z * i / 12, 1, 0, 0, 0, 0);
				e.playSound(SoundEvents.ENTITY_EVOKER_CAST_SPELL, 0.8F, 1.3F);
			} else
				e.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 0.8F, 1);
			frapper(ennemi, ennemi instanceof CreeperEntity ? 40 : degats);
			if (balaye && art == Art.LAME) {
				t.w.spawnParticle(ParticleTypes.SWEEP_ATTACK, ennemi.getPosX(), ennemi.getPosY() + 1, ennemi.getPosZ(), 1, 0, 0, 0, 0);
				for (LivingEntity m : alarme ? alerte.ennemis() : raid.ennemis(t.w))
					if (m != ennemi && m.isAlive() && m.getDistanceSq(ennemi) < 7)
						frapper(m, degats / 2);
			}
		}
	}
}
