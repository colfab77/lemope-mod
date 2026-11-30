package net.mcreator.lemopemod;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;

/**
 * Cerveau du T-Rex Squelettique : un vrai predateur.
 *  - il piste a l'odeur : meme sans te voir, il flaire et te suit ;
 *  - il rode autour de toi (il te contourne a distance, sans jamais s'arreter) ;
 *  - quand il sent qu'il a l'avantage, il prepare une CHARGE (rugissement, 1 seconde), puis fonce droit devant :
 *    esquive de cote pour qu'il rate (il se cogne alors au mur et reste assomme) ;
 *  - au corps a corps, il peut t'attraper et te lancer en l'air.
 */
@Mod.EventBusSubscriber
public class LemopeTrexIA {
	private static final String ETAT = "lemope_trex_etat", FIN = "lemope_trex_fin", SENS = "lemope_trex_sens", CHARGE_AU_PLUS_TOT = "lemope_trex_charge",
			GRAB_AU_PLUS_TOT = "lemope_trex_grab", DX = "lemope_trex_dx", DZ = "lemope_trex_dz", FLAIRE = "lemope_trex_flaire";
	private static final int RODE = 0, PREPARE = 1, CHARGE = 2, ASSOMME = 3;

	private static void son(MobEntity e, String id, float vol, float pitch) {
		SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(id));
		if (s != null)
			e.world.playSound(null, e.getPosX(), e.getPosY(), e.getPosZ(), s, SoundCategory.HOSTILE, vol, pitch);
	}

	@SubscribeEvent
	public static void tick(LivingEvent.LivingUpdateEvent event) {
		LivingEntity le = event.getEntityLiving();
		if (le.world.isRemote || !(le instanceof MobEntity) || !(le.world instanceof ServerWorld) || !le.isAlive())
			return;
		ResourceLocation id = le.getType().getRegistryName();
		if (id == null || !"lemopemodv2".equals(id.getNamespace()) || !"trexsquelettique".equals(id.getPath()))
			return;
		MobEntity e = (MobEntity) le;
		ServerWorld sw = (ServerWorld) e.world;
		CompoundNBT d = e.getPersistentData();
		long t = sw.getGameTime();
		LivingEntity c = e.getAttackTarget();
		if (c != null && (!c.isAlive() || c instanceof PlayerEntity && (((PlayerEntity) c).isCreative() || c.isSpectator()))) {
			e.setAttackTarget(null);
			c = null;
		}
		// ---- sans cible : il flaire et pister
		if (c == null) {
			d.putInt(ETAT, RODE);
			if (t % 20 != 0)
				return;
			PlayerEntity proie = null;
			double meilleur = 70 * 70;
			for (PlayerEntity p : sw.getPlayers()) {
				if (p.isCreative() || p.isSpectator() || !p.isAlive())
					continue;
				double dist = p.getDistanceSq(e);
				if (dist < meilleur) {
					meilleur = dist;
					proie = p;
				}
			}
			if (proie == null)
				return;
			if (t - d.getLong(FLAIRE) > 100) {
				d.putLong(FLAIRE, t);
				son(e, "entity.fox.sniff", 2.0F, 0.5F);
				sw.spawnParticle(ParticleTypes.SNEEZE, e.getPosX(), e.getPosYHeight(0.7), e.getPosZ(), 6, 0.6, 0.3, 0.6, 0.02);
			}
			if (meilleur < 30 * 30) {
				e.setAttackTarget(proie);
			} else {
				e.getNavigator().tryMoveToXYZ(proie.getPosX(), proie.getPosY(), proie.getPosZ(), 1.15);
			}
			return;
		}
		// ---- avec cible
		boolean phase2 = d.getBoolean("lemope_boss_phase2");
		double dist = e.getDistance(c);
		int etat = d.getInt(ETAT);
		switch (etat) {
			case PREPARE : {
				e.getNavigator().clearPath();
				e.getLookController().setLookPositionWithEntity(c, 60, 60);
				if (t % 4 == 0)
					sw.spawnParticle(ParticleTypes.CLOUD, e.getPosX(), e.getPosY() + 0.2, e.getPosZ(), 3, 0.8, 0.1, 0.8, 0.02);
				if (t >= d.getLong(FIN)) {
					Vector3d dir = new Vector3d(c.getPosX() - e.getPosX(), 0, c.getPosZ() - e.getPosZ()).normalize();
					d.putDouble(DX, dir.x);
					d.putDouble(DZ, dir.z);
					d.putInt(ETAT, CHARGE);
					d.putLong(FIN, t + 28);
					LemopeBossMMO.jouer(e, "charge");
					son(e, "entity.ravager.attack", 2.5F, 0.6F);
				}
				return;
			}
			case CHARGE : {
				double vitesse = phase2 ? 0.95 : 0.8;
				e.getNavigator().clearPath();
				e.setMotion(d.getDouble(DX) * vitesse, e.getMotion().y, d.getDouble(DZ) * vitesse);
				e.velocityChanged = true;
				if (t % 2 == 0)
					sw.spawnParticle(ParticleTypes.CLOUD, e.getPosX(), e.getPosY() + 0.1, e.getPosZ(), 2, 0.4, 0.05, 0.4, 0.01);
				boolean touche = false;
				for (PlayerEntity p : sw.getEntitiesWithinAABB(PlayerEntity.class, e.getBoundingBox().grow(1.2, 0.3, 1.2))) {
					if (p.isCreative() || p.isSpectator())
						continue;
					p.attackEntityFrom(DamageSource.causeMobDamage(e), phase2 ? 26 : 20);
					p.setMotion(d.getDouble(DX) * 1.5, 0.6, d.getDouble(DZ) * 1.5);
					p.velocityChanged = true;
					touche = true;
				}
				if (touche) {
					son(e, "entity.player.attack.knockback", 2.0F, 0.6F);
					d.putInt(ETAT, ASSOMME);
					d.putLong(FIN, t + 20);
					d.putLong(CHARGE_AU_PLUS_TOT, t + (phase2 ? 100 : 160));
				} else if (e.collidedHorizontally) {
					// il s'est cogne : il est etourdi, c'est le moment de le frapper
					son(e, "entity.ravager.stunned", 2.5F, 0.7F);
					sw.spawnParticle(ParticleTypes.CRIT, e.getPosX(), e.getPosYHeight(0.8), e.getPosZ(), 20, 0.8, 0.5, 0.8, 0.2);
					d.putInt(ETAT, ASSOMME);
					d.putLong(FIN, t + 60);
					d.putLong(CHARGE_AU_PLUS_TOT, t + 120);
				} else if (t >= d.getLong(FIN)) {
					d.putInt(ETAT, ASSOMME);
					d.putLong(FIN, t + 30);
					d.putLong(CHARGE_AU_PLUS_TOT, t + 140);
				}
				return;
			}
			case ASSOMME : {
				e.getNavigator().clearPath();
				e.setMotion(e.getMotion().x * 0.3, e.getMotion().y, e.getMotion().z * 0.3);
				if (t >= d.getLong(FIN))
					d.putInt(ETAT, RODE);
				return;
			}
			default :
				break;
		}
		// ---- il rode
		// 1. attraper et lancer en l'air, au corps a corps
		if (dist < 4.5 && t >= d.getLong(GRAB_AU_PLUS_TOT) && e.getRNG().nextInt(3) == 0) {
			d.putLong(GRAB_AU_PLUS_TOT, t + (phase2 ? 140 : 220));
			e.swingArm(Hand.MAIN_HAND);
			Vector3d dir = new Vector3d(c.getPosX() - e.getPosX(), 0, c.getPosZ() - e.getPosZ()).normalize();
			c.attackEntityFrom(DamageSource.causeMobDamage(e), phase2 ? 16 : 12);
			c.setMotion(dir.x * 0.4, 1.3, dir.z * 0.4);
			c.velocityChanged = true;
			son(e, "entity.ravager.attack", 2.5F, 0.5F);
			sw.spawnParticle(ParticleTypes.CRIT, c.getPosX(), c.getPosYHeight(0.5), c.getPosZ(), 20, 0.4, 0.5, 0.4, 0.3);
			return;
		}
		// 2. il sent l'avantage : il prepare une charge
		long peut = d.getLong(CHARGE_AU_PLUS_TOT);
		if (peut == 0) {
			d.putLong(CHARGE_AU_PLUS_TOT, t + 80);
		} else if (t >= peut && dist > 7 && dist < 26 && e.canEntityBeSeen(c)) {
			d.putInt(ETAT, PREPARE);
			d.putLong(FIN, t + 22);
			LemopeBossMMO.jouer(e, "roar");
			son(e, "entity.ravager.roar", 2.5F, 0.7F);
			return;
		}
		// 3. il te contourne : il tourne autour de toi a distance, puis se rapproche
		if (dist > 5 && t % 10 == 0) {
			if (d.getInt(SENS) == 0 || e.getRNG().nextInt(12) == 0)
				d.putInt(SENS, e.getRNG().nextBoolean() ? 1 : -1);
			double angle = Math.atan2(e.getPosZ() - c.getPosZ(), e.getPosX() - c.getPosX()) + d.getInt(SENS) * 0.6;
			double rayon = dist > 16 ? dist - 4 : Math.max(8, dist - 1.5);
			e.getNavigator().tryMoveToXYZ(c.getPosX() + Math.cos(angle) * rayon, c.getPosY(), c.getPosZ() + Math.sin(angle) * rayon, 1.2);
		}
	}
}
