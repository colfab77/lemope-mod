package net.mcreator.lemopemod.chevalier;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.invocation.Invocations;
import net.mcreator.lemopemod.entity.SoldierknightswordEntity;
import net.mcreator.lemopemod.entity.SoldierknighthammerEntity;
import net.mcreator.lemopemod.entity.SoldierknightfauchardEntity;

import java.util.List;

/**
 * Les coups du Chevalier Maudit. Chacun est annonce par son animation, puis porte quelques instants apres : on peut l'esquiver.
 * - Ecrasement : Parjure s'abat devant lui, l'onde de choc court au sol (il faut sauter ou reculer) ;
 * - Coup de serre : le bras corrompu balaie devant lui, fletrit et rend de la vie au boss ;
 * - Rage (une fois, a mi-vie) : il hurle, repousse tout le monde et releve ses chevaliers tombes.
 * La charge reste dans LemopeBossAttaques.
 */
public final class CombatMaudit {
	private static final String COUP = "lemope_maudit_coup", QUAND = "lemope_maudit_quand", ENRAGE = "lemope_maudit_rage";
	private static final RedstoneParticleData VIOLET = new RedstoneParticleData(0.65F, 0.25F, 1.0F, 1.8F);

	private CombatMaudit() {
	}

	/** Prepare un coup et renvoie le delai avant le suivant, ou 0 s'il vaut mieux charger. */
	public static int attaque(LivingEntity e, LivingEntity cible, ServerWorld sw, boolean phase2) {
		if (phase2 && !e.getPersistentData().getBoolean(ENRAGE)) {
			e.getPersistentData().putBoolean(ENRAGE, true);
			preparer(e, sw, AnimChevalier.RAGE, 14, 34);
			son(e, "entity.ravager.roar", 3.0F, 0.5F);
			return 90;
		}
		double d = e.getDistance(cible);
		if (d > 7 || d > 4.5 && e.getRNG().nextBoolean())
			return 0;
		if (d < 4 && e.getRNG().nextBoolean()) {
			preparer(e, sw, AnimChevalier.GRIFFE, 9, 14);
			son(e, "entity.wither_skeleton.ambient", 2.0F, 0.5F);
			return 70;
		}
		preparer(e, sw, AnimChevalier.ECRASE, 19, 28);
		son(e, "entity.evoker.prepare_attack", 1.6F, 0.6F);
		return 100;
	}

	private static void preparer(LivingEntity e, ServerWorld sw, byte coup, int dans, int immobile) {
		CompoundNBT d = e.getPersistentData();
		d.putByte(COUP, coup);
		d.putLong(QUAND, sw.getGameTime() + dans);
		if (e instanceof MobEntity)
			((MobEntity) e).getNavigator().clearPath();
		e.addPotionEffect(new EffectInstance(Effects.SLOWNESS, immobile, 6, false, false));
		sw.setEntityState(e, coup);
	}

	/** A chaque tick du boss, cote serveur : porte le coup prepare quand son moment arrive. */
	public static void tick(LivingEntity e) {
		if (!(e.world instanceof ServerWorld) || !e.isAlive())
			return;
		CompoundNBT d = e.getPersistentData();
		long quand = d.getLong(QUAND);
		if (quand == 0)
			return;
		ServerWorld sw = (ServerWorld) e.world;
		byte coup = d.getByte(COUP);
		if (sw.getGameTime() < quand) {
			if (coup == AnimChevalier.ECRASE && e.ticksExisted % 3 == 0) {
				Vector3d c = devant(e, 3);
				cercle(sw, c, phase2(e) ? 7 : 5);                            // l'endroit dangereux est montre au sol
			}
			return;
		}
		d.putLong(QUAND, 0);
		if (coup == AnimChevalier.ECRASE)
			ecrase(e, sw);
		else if (coup == AnimChevalier.GRIFFE)
			griffe(e, sw);
		else if (coup == AnimChevalier.RAGE)
			rage(e, sw);
	}

	private static boolean phase2(LivingEntity e) {
		return e.getPersistentData().getBoolean("lemope_boss_phase2");
	}

	private static void ecrase(LivingEntity e, ServerWorld sw) {
		Vector3d c = devant(e, 3);
		double rayon = phase2(e) ? 7 : 5;
		son(e, "entity.generic.explode", 2.0F, 0.6F);
		son(e, "block.anvil.land", 1.5F, 0.5F);
		sw.spawnParticle(ParticleTypes.EXPLOSION, c.x, c.y + 0.5, c.z, 3, 0.8, 0.2, 0.8, 0);
		for (double r = 1; r <= rayon; r += 1)
			for (int i = 0; i < (int) (r * 6); i++) {
				double a = Math.PI * 2 * i / (int) (r * 6);
				sw.spawnParticle(i % 2 == 0 ? ParticleTypes.CLOUD : ParticleTypes.DRAGON_BREATH, c.x + Math.cos(a) * r, c.y + 0.15,
						c.z + Math.sin(a) * r, 1, 0, 0.05, 0, 0.02);
			}
		for (LivingEntity v : victimes(e, c, rayon)) {
			boolean coeur = v.getDistanceSq(c.x, c.y, c.z) < 2.2 * 2.2;
			if (!coeur && !v.isOnGround())
				continue;                                                     // un saut au bon moment evite l'onde
			v.attackEntityFrom(DamageSource.causeMobDamage(e), coeur ? 16 : 9);
			pousser(c, v, 0.9, 0.55);
		}
	}

	private static void griffe(LivingEntity e, ServerWorld sw) {
		son(e, "entity.player.attack.sweep", 2.0F, 0.5F);
		float cap = e.renderYawOffset * ((float) Math.PI / 180F);
		for (int i = -6; i <= 6; i++) {
			double a = cap + i * 0.15;
			sw.spawnParticle(VIOLET, e.getPosX() - Math.sin(a) * 3.2, e.getPosY() + 1.6, e.getPosZ() + Math.cos(a) * 3.2, 3, 0.1, 0.25, 0.1, 0);
		}
		for (LivingEntity v : victimes(e, e.getPositionVec(), 4.8)) {
			double angle = MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(v.getPosZ() - e.getPosZ(), v.getPosX() - e.getPosX())) - 90 - e.renderYawOffset);
			if (Math.abs(angle) > 65)
				continue;
			if (v.attackEntityFrom(DamageSource.causeMobDamage(e), 8)) {
				v.addPotionEffect(new EffectInstance(Effects.WITHER, 80, 1));
				e.heal(6);
			}
		}
	}

	private static void rage(LivingEntity e, ServerWorld sw) {
		son(e, "entity.wither.spawn", 1.5F, 0.7F);
		for (int i = 0; i < 60; i++) {
			double a = Math.PI * 2 * i / 60;
			sw.spawnParticle(ParticleTypes.DRAGON_BREATH, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 0, Math.cos(a), 0.1, Math.sin(a), 0.5);
		}
		sw.spawnParticle(VIOLET, e.getPosX(), e.getPosYHeight(0.6), e.getPosZ(), 80, 1.2, 1.4, 1.2, 0);
		for (LivingEntity v : victimes(e, e.getPositionVec(), 8)) {
			v.attackEntityFrom(DamageSource.causeMobDamage(e), 4);
			pousser(e.getPositionVec(), v, 1.6, 0.5);
		}
		relever(e, sw, SoldierknightfauchardEntity.entity, 0);
		relever(e, sw, SoldierknighthammerEntity.entity, 1);
		relever(e, sw, SoldierknightswordEntity.entity, 2);
	}

	/** Releve ce suivant s'il n'est plus la. */
	private static void relever(LivingEntity e, ServerWorld sw, EntityType<?> type, int rang) {
		if (!sw.getEntitiesWithinAABB(LivingEntity.class, e.getBoundingBox().grow(24), v -> v.getType() == type && v.isAlive()).isEmpty())
			return;
		Entity m = type.create(sw);
		if (m == null)
			return;
		double a = rang * Math.PI * 2 / 3;
		m.setLocationAndAngles(e.getPosX() + Math.cos(a) * 3, e.getPosY(), e.getPosZ() + Math.sin(a) * 3, e.rotationYaw, 0);
		if (m instanceof MobEntity)
			((MobEntity) m).onInitialSpawn(sw, sw.getDifficultyForLocation(m.getPosition()), SpawnReason.MOB_SUMMONED, null, null);
		sw.addEntity(m);
		sw.spawnParticle(ParticleTypes.SOUL, m.getPosX(), m.getPosY() + 0.8, m.getPosZ(), 25, 0.4, 0.8, 0.4, 0.03);
	}

	// ---- outils ----
	/** Joueurs, et creatures qui se battent pour eux. */
	private static List<LivingEntity> victimes(LivingEntity e, Vector3d c, double rayon) {
		return e.world.getEntitiesWithinAABB(LivingEntity.class, e.getBoundingBox().grow(rayon + 4), v -> v != e && v.isAlive()
				&& v.getDistanceSq(c.x, c.y, c.z) <= rayon * rayon
				&& (v instanceof PlayerEntity ? !v.isSpectator() && !((PlayerEntity) v).isCreative()
						: Invocations.estAmi(v) || v instanceof TameableEntity && ((TameableEntity) v).isTamed()
								|| e instanceof MobEntity && v == ((MobEntity) e).getAttackTarget()));
	}

	private static Vector3d devant(LivingEntity e, double d) {
		float cap = e.renderYawOffset * ((float) Math.PI / 180F);
		return new Vector3d(e.getPosX() - MathHelper.sin(cap) * d, e.getPosY(), e.getPosZ() + MathHelper.cos(cap) * d);
	}

	private static void cercle(ServerWorld sw, Vector3d c, double r) {
		for (int i = 0; i < 24; i++) {
			double a = Math.PI * 2 * i / 24;
			sw.spawnParticle(VIOLET, c.x + Math.cos(a) * r, c.y + 0.15, c.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
		}
	}

	private static void pousser(Vector3d depuis, LivingEntity v, double force, double haut) {
		Vector3d dir = new Vector3d(v.getPosX() - depuis.x, 0, v.getPosZ() - depuis.z);
		dir = dir.lengthSquared() < 0.01 ? new Vector3d(1, 0, 0) : dir.normalize();
		v.addVelocity(dir.x * force, haut, dir.z * force);
		v.velocityChanged = true;
	}

	private static void son(LivingEntity e, String nom, float volume, float hauteur) {
		SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(nom));
		e.world.playSound(null, e.getPosX(), e.getPosY(), e.getPosZ(), s == null ? SoundEvents.ENTITY_WITHER_HURT : s, SoundCategory.HOSTILE, volume,
				hauteur);
	}
}
