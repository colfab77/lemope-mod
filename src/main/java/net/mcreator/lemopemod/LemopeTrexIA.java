package net.mcreator.lemopemod;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Cerveau du T-Rex Squelettique : un vrai predateur.
 *  - PISTAGE : chaque joueur laisse une trace d'odeur (ses positions des 60 dernieres secondes). Sans te voir,
 *    le T-Rex flaire la trace la plus proche et la suit dans le sens de ta fuite, jusqu'a te retrouver ;
 *  - MEUTE : des T-Rex a moins de 40 blocs s'avertissent, se placent de part et d'autre de leur proie
 *    et chargent ensemble (tenaille) ;
 *  - il rode autour de toi, puis prepare une CHARGE (rugissement, 1 s) et fonce tout droit (esquive de cote :
 *    il se cogne et reste assomme) ;
 *  - au corps a corps : morsure, coup de queue, pietinement et, plus rarement, il t'attrape et te lance en l'air.
 */
@Mod.EventBusSubscriber
public class LemopeTrexIA {
	private static final String ETAT = "lemope_trex_etat", FIN = "lemope_trex_fin", SENS = "lemope_trex_sens", CHARGE_AU_PLUS_TOT = "lemope_trex_charge",
			GRAB_AU_PLUS_TOT = "lemope_trex_grab", SPE_AU_PLUS_TOT = "lemope_trex_spe", DX = "lemope_trex_dx", DZ = "lemope_trex_dz",
			FLAIRE = "lemope_trex_flaire", ALERTE = "lemope_trex_alerte", PISTE = "lemope_trex_piste";
	private static final int RODE = 0, PREPARE = 1, CHARGE = 2, ASSOMME = 3;
	private static final int TRACE_MAX = 120; // 120 points toutes les 10 ticks = 60 secondes

	/** Une position du joueur et le moment ou il y est passe. */
	private static class Point {
		final double x, y, z;
		final long t;

		Point(double x, double y, double z, long t) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.t = t;
		}
	}

	private static final Map<UUID, ArrayDeque<Point>> TRACES = new HashMap<>();

	private static void son(MobEntity e, String id, float vol, float pitch) {
		SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(id));
		if (s != null)
			e.world.playSound(null, e.getPosX(), e.getPosY(), e.getPosZ(), s, SoundCategory.HOSTILE, vol, pitch);
	}

	private static boolean estTrex(LivingEntity le) {
		ResourceLocation id = le.getType().getRegistryName();
		return id != null && "lemopemodv2".equals(id.getNamespace()) && "trexsquelettique".equals(id.getPath());
	}

	/** Le T-Rex regarde (et se tourne vraiment) vers cette direction : sinon il charge de dos ou de travers. */
	private static void faireFace(MobEntity e, double dx, double dz) {
		float yaw = (float) (MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
		e.rotationYaw = yaw;
		e.renderYawOffset = yaw;
		e.rotationYawHead = yaw;
	}

	// ------------------------------------------------------------------ la trace d'odeur des joueurs
	@SubscribeEvent
	public static void laisserUneTrace(TickEvent.PlayerTickEvent event) {
		PlayerEntity p = event.player;
		if (event.phase != TickEvent.Phase.END || p.world.isRemote || p.ticksExisted % 10 != 0)
			return;
		ArrayDeque<Point> trace = TRACES.computeIfAbsent(p.getUniqueID(), k -> new ArrayDeque<>());
		Point dernier = trace.peekLast();
		if (dernier != null && Math.abs(dernier.x - p.getPosX()) + Math.abs(dernier.z - p.getPosZ()) < 1.5)
			return;
		trace.addLast(new Point(p.getPosX(), p.getPosY(), p.getPosZ(), p.world.getGameTime()));
		while (trace.size() > TRACE_MAX)
			trace.removeFirst();
	}

	@SubscribeEvent
	public static void oublierLaTrace(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
		TRACES.remove(event.getPlayer().getUniqueID());
	}

	/** Suit la trace la plus proche : renvoie true si le T-Rex a une piste a suivre. */
	private static boolean pister(MobEntity e, ServerWorld sw, long t) {
		Point meilleur = null;
		List<Point> sa = null;
		double dmin = 55 * 55;
		for (ArrayDeque<Point> trace : TRACES.values()) {
			List<Point> l = new ArrayList<>(trace);
			if (l.isEmpty() || t - l.get(l.size() - 1).t > 20 * 90)
				continue; // trace trop vieille
			for (Point p : l) {
				double d = e.getDistanceSq(p.x, p.y, p.z);
				if (d < dmin) {
					dmin = d;
					meilleur = p;
					sa = l;
				}
			}
		}
		if (meilleur == null)
			return false;
		// on avance vers un point un peu plus loin sur la trace, dans le sens de la fuite
		int i = sa.indexOf(meilleur);
		Point cap = sa.get(Math.min(sa.size() - 1, i + 3));
		if (dmin < 3 * 3)
			cap = sa.get(Math.min(sa.size() - 1, i + 5));
		e.getNavigator().tryMoveToXYZ(cap.x, cap.y, cap.z, 1.3);
		e.getPersistentData().putLong(PISTE, t + 60);
		if (t - e.getPersistentData().getLong(FLAIRE) > 60) {
			e.getPersistentData().putLong(FLAIRE, t);
			son(e, "entity.fox.sniff", 2.0F, 0.5F);
			sw.spawnParticle(ParticleTypes.SNEEZE, e.getPosX(), e.getPosYHeight(0.7), e.getPosZ(), 6, 0.6, 0.3, 0.6, 0.02);
			sw.spawnParticle(ParticleTypes.SOUL, meilleur.x, meilleur.y + 0.3, meilleur.z, 5, 0.3, 0.2, 0.3, 0.01);
		}
		return true;
	}

	private static List<MobEntity> partenaires(MobEntity e, ServerWorld sw) {
		List<MobEntity> l = new ArrayList<>();
		for (MobEntity m : sw.getEntitiesWithinAABB(MobEntity.class, e.getBoundingBox().grow(40, 20, 40)))
			if (m != e && m.isAlive() && estTrex(m))
				l.add(m);
		return l;
	}

	private static void frapper(MobEntity e, ServerWorld sw, double rayon, float degats, double poussee, double saut, boolean auSolSeulement) {
		for (PlayerEntity p : sw.getEntitiesWithinAABB(PlayerEntity.class, e.getBoundingBox().grow(rayon, 2, rayon))) {
			if (p.isCreative() || p.isSpectator() || e.getDistance(p) > rayon)
				continue;
			if (auSolSeulement && !p.isOnGround())
				continue;
			Vector3d dir = new Vector3d(p.getPosX() - e.getPosX(), 0, p.getPosZ() - e.getPosZ()).normalize();
			p.attackEntityFrom(DamageSource.causeMobDamage(e), degats);
			p.setMotion(dir.x * poussee, saut, dir.z * poussee);
			p.velocityChanged = true;
		}
	}

	/**
	 * Les raptors sont les yeux du T-Rex : un raptor qui colle un joueur lui crie sa position (toutes les secondes).
	 * Le T-Rex de la bande (jusqu'a 64 blocs) reprend la cible s'il l'avait perdue, et fonce vers elle s'il traine.
	 */
	@SubscribeEvent
	public static void raptorSignale(LivingEvent.LivingUpdateEvent event) {
		LivingEntity le = event.getEntityLiving();
		if (le.world.isRemote || !(le instanceof net.mcreator.lemopemod.entity.RaptorsquelettiqueEntity.CustomEntity) || !le.isAlive()
				|| le.ticksExisted % 20 != 0 || !(le.world instanceof ServerWorld))
			return;
		MobEntity r = (MobEntity) le;
		LivingEntity c = r.getAttackTarget();
		if (!(c instanceof PlayerEntity) || !c.isAlive() || ((PlayerEntity) c).isCreative() || c.isSpectator() || r.getDistance(c) > 24)
			return;
		ServerWorld sw = (ServerWorld) r.world;
		long t = sw.getGameTime();
		for (MobEntity m : sw.getEntitiesWithinAABB(MobEntity.class, r.getBoundingBox().grow(64, 24, 64))) {
			if (!m.isAlive() || !estTrex(m))
				continue;
			CompoundNBT d = m.getPersistentData();
			LivingEntity actuelle = m.getAttackTarget();
			boolean appel = false;
			if (actuelle == null || !actuelle.isAlive()) {
				m.setAttackTarget(c);
				appel = true;
			}
			// il a la bonne cible mais il est loin et ne charge pas : il fonce vers le raptor qui crie
			if (m.getAttackTarget() == c && d.getInt(ETAT) == RODE && m.getDistance(c) > 14) {
				m.getNavigator().tryMoveToEntityLiving(c, 1.35);
				appel = true;
			}
			if (appel && t - d.getLong("lemope_trex_appel") > 100) {
				d.putLong("lemope_trex_appel", t);
				son(r, "entity.fox.screech", 2.2F, 0.6F);
				son(m, "entity.ravager.roar", 2.4F, 0.7F);
			}
		}
	}

	@SubscribeEvent
	public static void tick(LivingEvent.LivingUpdateEvent event) {
		LivingEntity le = event.getEntityLiving();
		if (le.world.isRemote || !(le instanceof MobEntity) || !(le.world instanceof ServerWorld) || !le.isAlive() || !estTrex(le))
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
		// ---- sans cible : il flaire la trace et la suit
		if (c == null) {
			if (d.getInt(ETAT) != RODE && d.getInt(ETAT) != ASSOMME)
				d.putInt(ETAT, RODE);
			if (t % 20 != 0 || d.getInt(ETAT) == ASSOMME)
				return;
			PlayerEntity proie = null;
			double meilleur = 28 * 28;
			for (PlayerEntity p : sw.getPlayers()) {
				if (p.isCreative() || p.isSpectator() || !p.isAlive())
					continue;
				double dist = p.getDistanceSq(e);
				if (dist < meilleur) {
					meilleur = dist;
					proie = p;
				}
			}
			if (proie != null) {
				e.setAttackTarget(proie); // il te voit ou te sent tout pres
				return;
			}
			pister(e, sw, t);
			return;
		}
		// ---- avec cible : la meute est prevenue
		boolean phase2 = d.getBoolean("lemope_boss_phase2");
		List<MobEntity> meute = partenaires(e, sw);
		if (t - d.getLong(ALERTE) > 40) {
			d.putLong(ALERTE, t);
			for (MobEntity m : meute)
				if (m.getAttackTarget() == null) {
					m.setAttackTarget(c);
					son(m, "entity.ravager.roar", 2.0F, 0.8F);
				}
		}
		// les raptors : 3 au debut du combat, puis il en rappelle si la bande est decimee
		if (t - d.getLong("lemope_trex_raptors") > 600) {
			d.putLong("lemope_trex_raptors", t);
			int vivants = sw.getEntitiesWithinAABB(net.mcreator.lemopemod.entity.RaptorsquelettiqueEntity.CustomEntity.class,
					e.getBoundingBox().grow(40)).size();
			if (vivants < 2)
				net.mcreator.lemopemod.entity.RaptorsquelettiqueEntity.appeler(e, c, 3 - vivants);
		}
		double dist = e.getDistance(c);
		int etat = d.getInt(ETAT);
		switch (etat) {
			case PREPARE : {
				e.getNavigator().clearPath();
				faireFace(e, c.getPosX() - e.getPosX(), c.getPosZ() - e.getPosZ());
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
				faireFace(e, d.getDouble(DX), d.getDouble(DZ));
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
		// 1. au corps a corps : morsure, coup de queue, pietinement, projection
		if (dist < 5.5 && t >= d.getLong(SPE_AU_PLUS_TOT)) {
			faireFace(e, c.getPosX() - e.getPosX(), c.getPosZ() - e.getPosZ());
			d.putLong(SPE_AU_PLUS_TOT, t + (phase2 ? 30 : 45));
			int choix = e.getRNG().nextInt(6);
			if (choix == 5 && t < d.getLong(GRAB_AU_PLUS_TOT))
				choix = 0;
			if (choix <= 1) { // morsure
				LemopeBossMMO.jouer(e, "bite");
				LemopeBossMMO.plus_tard(8, () -> {
					if (e.isAlive())
						frapper(e, sw, 5.0, phase2 ? 24 : 18, 0.6, 0.25, false);
				});
			} else if (choix <= 3) { // coup de queue : tout autour
				e.swingArm(Hand.MAIN_HAND);
				son(e, "entity.player.attack.sweep", 2.5F, 0.5F);
				LemopeBossMMO.plus_tard(10, () -> {
					if (!e.isAlive())
						return;
					sw.spawnParticle(ParticleTypes.SWEEP_ATTACK, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 12, 4, 0.3, 4, 0);
					frapper(e, sw, 6.0, phase2 ? 17 : 13, 1.5, 0.4, false);
				});
			} else if (choix == 4) { // pietinement : onde de choc, on l'evite en sautant
				son(e, "entity.generic.explode", 2.0F, 0.5F);
				LemopeBossMMO.plus_tard(14, () -> {
					if (!e.isAlive())
						return;
					for (double r = 1; r <= 7; r += 1.5)
						sw.spawnParticle(ParticleTypes.CLOUD, e.getPosX(), e.getPosY() + 0.2, e.getPosZ(), (int) (r * 4), r, 0.1, r, 0.02);
					frapper(e, sw, 7.0, phase2 ? 15 : 11, 0.9, 0.5, true);
				});
			} else { // il t'attrape et te lance en l'air
				d.putLong(GRAB_AU_PLUS_TOT, t + (phase2 ? 200 : 300));
				e.swingArm(Hand.MAIN_HAND);
				Vector3d dir = new Vector3d(c.getPosX() - e.getPosX(), 0, c.getPosZ() - e.getPosZ()).normalize();
				c.attackEntityFrom(DamageSource.causeMobDamage(e), phase2 ? 16 : 12);
				c.setMotion(dir.x * 0.4, 1.3, dir.z * 0.4);
				c.velocityChanged = true;
				son(e, "entity.ravager.attack", 2.5F, 0.5F);
				sw.spawnParticle(ParticleTypes.CRIT, c.getPosX(), c.getPosYHeight(0.5), c.getPosZ(), 20, 0.4, 0.5, 0.4, 0.3);
			}
			return;
		}
		// 2. il sent l'avantage : il prepare une charge (et sa meute avec lui, en tenaille)
		long peut = d.getLong(CHARGE_AU_PLUS_TOT);
		if (peut == 0) {
			d.putLong(CHARGE_AU_PLUS_TOT, t + 80);
		} else if (t >= peut && dist > 7 && dist < 26 && e.canEntityBeSeen(c)) {
			d.putInt(ETAT, PREPARE);
			d.putLong(FIN, t + 22);
			LemopeBossMMO.jouer(e, "roar");
			son(e, "entity.ravager.roar", 2.5F, 0.7F);
			for (MobEntity m : meute)
				if (m.getAttackTarget() == c && m.getPersistentData().getInt(ETAT) == RODE && m.getDistance(c) < 30) {
					m.getPersistentData().putInt(ETAT, PREPARE);
					m.getPersistentData().putLong(FIN, t + 32); // le second charge juste apres
				}
			return;
		}
		// 3. il te contourne : seul il tourne autour de toi ; en meute, chacun se place de son cote
		if (dist > 5 && t % 10 == 0) {
			double angle;
			if (!meute.isEmpty()) {
				MobEntity autre = meute.get(0);
				angle = Math.atan2(autre.getPosZ() - c.getPosZ(), autre.getPosX() - c.getPosX()) + Math.PI; // du cote oppose
			} else {
				if (d.getInt(SENS) == 0 || e.getRNG().nextInt(12) == 0)
					d.putInt(SENS, e.getRNG().nextBoolean() ? 1 : -1);
				angle = Math.atan2(e.getPosZ() - c.getPosZ(), e.getPosX() - c.getPosX()) + d.getInt(SENS) * 0.6;
			}
			double rayon = dist > 16 ? dist - 4 : Math.max(8, dist - 1.5);
			e.getNavigator().tryMoveToXYZ(c.getPosX() + Math.cos(angle) * rayon, c.getPosY(), c.getPosZ() + Math.sin(angle) * rayon, 1.2);
		}
	}
}
