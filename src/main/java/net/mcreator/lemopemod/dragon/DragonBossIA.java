package net.mcreator.lemopemod.dragon;

import net.minecraftforge.event.ForgeEventFactory;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.entity.DragonsqueletteEntity.CustomEntity;
import net.mcreator.lemopemod.LemopeBossMMO;

import java.util.EnumSet;

/**
 * Le combat du Dragon Squelette, facon boss de MMO.
 *
 * Au sol : il marche vers sa cible, mord, fouette de la queue (tout autour de lui) et crache son souffle.
 * Il decolle en rugissant, tourne en cercle au-dessus du joueur, crache son souffle d'en haut,
 * plonge en pique (le sol explose a l'impact), attrape parfois le joueur pour le lacher de haut,
 * se cache dans les nuages puis s'abat sans prevenir (une ombre d'ames marque l'endroit), et atterrit
 * en ecrasant le sol. A mi-vie, tout va plus vite et frappe plus fort.
 */
public class DragonBossIA {
	private enum Etat {
		SOL, DECOLLE, VOL, PIQUE_MONTE, PIQUE_DESCEND, NUAGES, ATTERRIT, SAISIE
	}

	private static final String TITRE = "§5Dragon Squelette";
	private final CustomEntity d;
	private Etat etat = Etat.SOL;
	private int t, recharge = 40, actionT, volDuree, bloque;
	private double angle, derniereDistance;
	private Vector3d point = Vector3d.ZERO;
	private int coupPrevu, coupType;
	private int souffleT;
	private Vector3d souffleDir = Vector3d.ZERO;
	private LivingEntity saisi;
	private float degatsSaisie;
	private boolean dejaCache;

	public DragonBossIA(CustomEntity d) {
		this.d = d;
	}

	/** But qui reserve le deplacement et le regard du dragon a cette IA. */
	public Goal but() {
		Goal g = new Goal() {
			@Override
			public boolean shouldExecute() {
				return d.isAlive();
			}
		};
		g.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
		return g;
	}

	private boolean phase2() {
		return d.getHealth() < d.getMaxHealth() * 0.5F;
	}

	private void action(byte a, int duree) {
		d.setAction(CustomEntity.RIEN);
		d.setAction(a);
		this.actionT = duree;
	}

	private void changer(Etat e) {
		this.etat = e;
		this.t = 0;
	}

	public void blesse(float degats) {
		if (saisi != null) {
			degatsSaisie += degats;
			if (degatsSaisie > 50) {
				LemopeBossMMO.notifAutour(d, 48, TITRE, "§dIl lâche prise !");
				lacher();
			}
		}
	}

	public void lacher() {
		if (saisi != null) {
			saisi.setMotion(d.getMotion().x, -0.2, d.getMotion().z);
			saisi.velocityChanged = true;
		}
		saisi = null;
		degatsSaisie = 0;
	}

	// ------------------------------------------------------------------ boucle principale
	public void tick() {
		if (!d.isAlive())
			return;
		ServerWorld sw = (ServerWorld) d.world;
		if (actionT > 0 && --actionT == 0)
			d.setAction(CustomEntity.RIEN);
		if (recharge > 0)
			recharge--;
		LivingEntity c = d.getAttackTarget();
		if (c != null && (!c.isAlive() || d.getDistance(c) > 80 || (c instanceof PlayerEntity && (((PlayerEntity) c).isCreative() || c.isSpectator())))) {
			d.setAttackTarget(null);
			c = null;
		}
		if (souffleT > 0)
			souffle(sw, c);
		if (coupPrevu > 0 && --coupPrevu == 0)
			coup(sw);
		t++;
		if (c == null) {
			lacher();
			d.setInvisible(false);
			if (d.enVol()) {
				// plus de cible : il redescend se poser
				voler(new Vector3d(d.getPosX(), d.getPosY() - 3, d.getPosZ()), 0.5);
				if (d.isOnGround() || d.collidedVertically)
					atterrir(sw, false);
			}
			etat = d.enVol() ? Etat.ATTERRIT : Etat.SOL;
			return;
		}
		switch (etat) {
			case SOL :
				sol(sw, c);
				break;
			case DECOLLE :
				if (t == 1) {
					action(CustomEntity.RUGIT, 32);
					sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.HOSTILE, 4F, 0.6F);
					LemopeBossMMO.notifAutour(d, 48, TITRE, "§dIl déploie ses ailes et s'envole !");
				}
				regarder(c);
				if (t == 12) {
					d.setVol(true);
					sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_ENDER_DRAGON_FLAP, SoundCategory.HOSTILE, 4F, 0.6F);
					sw.spawnParticle(ParticleTypes.CLOUD, d.getPosX(), d.getPosY() + 0.5, d.getPosZ(), 30, 4, 0.3, 4, 0.1);
				}
				if (t > 12)
					d.setMotion(d.getMotion().x * 0.8, 0.45, d.getMotion().z * 0.8);
				if (t > 36) {
					volDuree = 0;
					recharge = 40;
					changer(Etat.VOL);
				}
				break;
			case VOL :
				vol(sw, c);
				break;
			case PIQUE_MONTE : {
				Vector3d haut = c.getPositionVec().add(0, 18, 0);
				voler(haut, phase2() ? 1.4 : 1.1);
				if (d.getPositionVec().distanceTo(haut) < 5 || t > 100) {
					point = c.getPositionVec();
					action(CustomEntity.PIQUE, 200);
					sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_PHANTOM_SWOOP, SoundCategory.HOSTILE, 4F, 0.5F);
					changer(Etat.PIQUE_DESCEND);
				}
				break;
			}
			case NUAGES :
				nuages(sw, c);
				break;
			case PIQUE_DESCEND :
				pique(sw, c);
				break;
			case ATTERRIT : {
				Vector3d sol = new Vector3d(c.getPosX() + Math.cos(angle) * 9, c.getPosY(), c.getPosZ() + Math.sin(angle) * 9);
				voler(sol, 1.0);
				regarder(c);
				if (d.isOnGround() || d.collidedVertically || d.getPosY() <= c.getPosY() + 0.5 || t > 120)
					atterrir(sw, true);
				break;
			}
			case SAISIE :
				saisie(sw, c);
				break;
		}
	}

	// ------------------------------------------------------------------ au sol
	private void sol(ServerWorld sw, LivingEntity c) {
		if (d.enVol())
			d.setVol(false);
		double dist = d.getDistance(c);
		double portee = d.getWidth() / 2 + c.getWidth() / 2 + 4.5;
		regarder(c);
		if (souffleT <= 0 && actionT <= 0 && dist > portee - 1)
			d.getMoveHelper().setMoveTo(c.getPosX(), c.getPosY(), c.getPosZ(), phase2() ? 1.5 : 1.25);
		// coince ? il s'envole
		if (t % 40 == 0) {
			bloque = Math.abs(dist - derniereDistance) < 1 && dist > portee ? bloque + 1 : 0;
			derniereDistance = dist;
		}
		if (recharge <= 0 && actionT <= 0) {
			boolean derriere = angleVers(c) > 100;
			if (dist <= portee + 1) {
				if (derriere || d.getRNG().nextInt(3) == 0) {
					action(CustomEntity.QUEUE, 20);
					coupPrevu = 9;
					coupType = 2;
					sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.HOSTILE, 3F, 0.5F);
				} else {
					action(CustomEntity.MORSURE, 24);
					coupPrevu = 10;
					coupType = 1;
				}
				recharge = phase2() ? 22 : 32;
			} else if (dist < 22 && d.getRNG().nextInt(3) == 0) {
				lancerSouffle(sw, c, 40);
				recharge = phase2() ? 60 : 80;
			}
		}
		if ((t > (phase2() ? 180 : 260) || dist > 28 || c.getPosY() - d.getPosY() > 6 || bloque >= 2) && actionT <= 0 && souffleT <= 0) {
			bloque = 0;
			changer(Etat.DECOLLE);
		}
	}

	private void coup(ServerWorld sw) {
		boolean p2 = phase2();
		if (coupType == 1) { // morsure : devant
			Vector3d avant = devant();
			Vector3d bouche = d.getPositionVec().add(avant.scale(d.getWidth() / 2 + 2)).add(0, 1, 0);
			sw.playSound(null, bouche.x, bouche.y, bouche.z, SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, SoundCategory.HOSTILE, 3F, 0.5F);
			for (LivingEntity e : autour(bouche, 4.5)) {
				if (e.attackEntityFrom(DamageSource.causeMobDamage(d), p2 ? 26 : 20)) {
					e.applyKnockback(1.5F, -avant.x, -avant.z);
					sw.spawnParticle(ParticleTypes.CRIT, e.getPosX(), e.getPosYHeight(0.6), e.getPosZ(), 15, 0.4, 0.4, 0.4, 0.2);
				}
			}
		} else if (coupType == 2) { // coup de queue : tout autour
			sw.spawnParticle(ParticleTypes.SWEEP_ATTACK, d.getPosX(), d.getPosY() + 1, d.getPosZ(), 12, 5, 0.3, 5, 0);
			for (LivingEntity e : autour(d.getPositionVec(), d.getWidth() / 2 + 6)) {
				if (e.attackEntityFrom(DamageSource.causeMobDamage(d), p2 ? 18 : 14)) {
					Vector3d dir = e.getPositionVec().subtract(d.getPositionVec()).normalize();
					e.applyKnockback(2.5F, -dir.x, -dir.z);
					e.setMotion(e.getMotion().add(0, 0.5, 0));
				}
			}
		}
	}

	// ------------------------------------------------------------------ en vol
	private void vol(ServerWorld sw, LivingEntity c) {
		volDuree++;
		double vitesse = phase2() ? 0.035 : 0.025;
		angle += vitesse;
		Vector3d cercle = c.getPositionVec().add(Math.cos(angle) * 17, 13 + Math.sin(angle * 2) * 2, Math.sin(angle) * 17);
		if (souffleT > 0) {
			voler(cercle, 0.25);
			regarder(c);
		} else {
			voler(cercle, 0.9);
		}
		if (recharge <= 0 && souffleT <= 0) {
			int r = d.getRNG().nextInt(10);
			if (r < 4) {
				lancerSouffle(sw, c, 45);
				recharge = phase2() ? 70 : 90;
			} else if (r < 8 || dejaCache) {
				LemopeBossMMO.notifAutour(d, 48, TITRE, "§dIl prend de la hauteur pour plonger...");
				changer(Etat.PIQUE_MONTE);
			} else {
				dejaCache = true;
				LemopeBossMMO.notifAutour(d, 64, TITRE, "§dIl disparaît dans les nuages...");
				changer(Etat.NUAGES);
			}
			if (recharge <= 0)
				recharge = phase2() ? 50 : 70;
		}
		if (volDuree > (phase2() ? 420 : 320) && souffleT <= 0) {
			dejaCache = false;
			LemopeBossMMO.notifAutour(d, 48, TITRE, "§dIl fond vers le sol !");
			changer(Etat.ATTERRIT);
		}
	}

	private void nuages(ServerWorld sw, LivingEntity c) {
		Vector3d haut = new Vector3d(c.getPosX() + Math.cos(angle) * 30, c.getPosY() + 42, c.getPosZ() + Math.sin(angle) * 30);
		if (t < 80) {
			voler(haut, 1.4);
			if (t == 50) {
				d.setInvisible(true);
				sw.playSound(null, c.getPosX(), c.getPosY(), c.getPosZ(), SoundEvents.AMBIENT_CAVE, SoundCategory.HOSTILE, 3F, 0.5F);
			}
			return;
		}
		voler(haut, 0.3);
		// l'ombre d'ames annonce ou il va frapper
		if (t == 120)
			point = c.getPositionVec();
		if (t >= 120) {
			for (int i = 0; i < 12; i++) {
				double a = i * Math.PI / 6 + t * 0.1;
				sw.spawnParticle(ParticleTypes.SOUL, point.x + Math.cos(a) * 4, point.y + 0.2, point.z + Math.sin(a) * 4, 1, 0, 0.05, 0, 0);
			}
		}
		if (t == 120)
			LemopeBossMMO.notifAutour(c, 32, TITRE, "§cUne ombre passe au-dessus de toi... BOUGE !");
		if (t >= 145) {
			d.setInvisible(false);
			d.setPosition(point.x, Math.max(d.getPosY(), point.y + 30), point.z);
			action(CustomEntity.PIQUE, 200);
			sw.playSound(null, point.x, point.y, point.z, SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.HOSTILE, 5F, 0.5F);
			changer(Etat.PIQUE_DESCEND);
		}
	}

	private void pique(ServerWorld sw, LivingEntity c) {
		Vector3d dir = point.subtract(d.getPositionVec());
		double vitesse = phase2() ? 2.2 : 1.8;
		if (dir.lengthSquared() > 0.01)
			d.setMotion(dir.normalize().scale(vitesse));
		tourner(dir);
		sw.spawnParticle(ParticleTypes.LARGE_SMOKE, d.getPosX(), d.getPosY() + 2, d.getPosZ(), 2, 1, 1, 1, 0.01);
		// il attrape le joueur au passage
		if (c instanceof PlayerEntity && saisi == null && d.getDistance(c) < d.getWidth() / 2 + 2.5 && d.getRNG().nextInt(3) == 0) {
			saisi = c;
			degatsSaisie = 0;
			action(CustomEntity.SAISIT, 200);
			LemopeBossMMO.notifAutour(d, 48, TITRE, "§cIl t'attrape dans ses griffes ! Frappe-le pour qu'il te lâche !");
			sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.HOSTILE, 4F, 1.2F);
			changer(Etat.SAISIE);
			return;
		}
		if (d.isOnGround() || d.collidedVertically || d.collidedHorizontally || d.getPosY() <= point.y + 0.5 || t > 80) {
			impact(sw, new Vector3d(d.getPosX(), Math.min(d.getPosY(), point.y), d.getPosZ()), phase2() ? 5 : 4, phase2() ? 24 : 18);
			d.setAction(CustomEntity.RIEN);
			actionT = 0;
			if (d.getRNG().nextInt(2) == 0) {
				d.setVol(false);
				action(CustomEntity.RUGIT, 32);
				changer(Etat.SOL);
			} else {
				d.setMotion(0, 0.8, 0);
				recharge = 40;
				changer(Etat.VOL);
			}
		}
	}

	private void saisie(ServerWorld sw, LivingEntity c) {
		if (saisi == null || !saisi.isAlive()) {
			lacher();
			changer(Etat.VOL);
			return;
		}
		voler(new Vector3d(d.getPosX() + devant().x * 3, Math.min(d.getPosY() + 3, c.getPosY() + 40), d.getPosZ() + devant().z * 3), 0.7);
		saisi.setPositionAndUpdate(d.getPosX(), d.getPosY() - 1.8, d.getPosZ());
		saisi.setMotion(Vector3d.ZERO);
		saisi.fallDistance = 0;
		if (t % 20 == 0)
			saisi.attackEntityFrom(DamageSource.causeMobDamage(d), phase2() ? 4 : 3);
		if (t > 70) {
			LemopeBossMMO.notifAutour(d, 48, TITRE, "§cIl te lâche dans le vide !");
			lacher();
			recharge = 60;
			changer(Etat.VOL);
		}
	}

	private void atterrir(ServerWorld sw, boolean fort) {
		d.setVol(false);
		d.setInvisible(false);
		if (fort) {
			impact(sw, d.getPositionVec(), phase2() ? 4 : 3, phase2() ? 16 : 12);
			action(CustomEntity.RUGIT, 32);
		}
		recharge = 30;
		changer(Etat.SOL);
	}

	// ------------------------------------------------------------------ souffle
	private void lancerSouffle(ServerWorld sw, LivingEntity c, int duree) {
		action(CustomEntity.SOUFFLE, duree);
		souffleT = duree;
		souffleDir = c.getPositionVec().add(0, c.getHeight() / 2, 0).subtract(bouche()).normalize();
		LemopeBossMMO.notifAutour(d, 40, TITRE, "§dIl prend une grande inspiration...");
		sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.HOSTILE, 3F, 0.7F);
	}

	private void souffle(ServerWorld sw, LivingEntity c) {
		souffleT--;
		int duree = 45;
		if (souffleT > duree - 12)
			return; // il inspire
		Vector3d b = bouche();
		if (c != null) {
			Vector3d vise = c.getPositionVec().add(0, c.getHeight() / 2, 0).subtract(b).normalize();
			souffleDir = souffleDir.scale(0.85).add(vise.scale(0.15)).normalize();
		}
		for (int i = 0; i < 10; i++) {
			double k = 1 + d.getRNG().nextDouble() * 20;
			Vector3d p = b.add(souffleDir.scale(k));
			double r = 0.2 + k * 0.12;
			sw.spawnParticle(i % 3 == 0 ? ParticleTypes.SOUL : ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 1, r, r, r, 0.01);
		}
		if (souffleT % 10 == 0)
			sw.playSound(null, b.x, b.y, b.z, SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.HOSTILE, 2.5F, 0.5F);
		if (souffleT % 8 == 0) {
			for (LivingEntity e : autour(b, 22)) {
				Vector3d vers = e.getPositionVec().add(0, e.getHeight() / 2, 0).subtract(b);
				if (vers.length() > 22 || vers.normalize().dotProduct(souffleDir) < 0.9)
					continue;
				if (e.attackEntityFrom(DamageSource.causeMobDamage(d).setFireDamage(), phase2() ? 9 : 7)) {
					e.setFire(3);
					e.addPotionEffect(new EffectInstance(Effects.WITHER, 50, 0));
				}
			}
		}
	}

	// ------------------------------------------------------------------ destruction du sol
	private void impact(ServerWorld sw, Vector3d p, int rayon, float degats) {
		sw.playSound(null, p.x, p.y, p.z, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE, 5F, 0.5F);
		sw.spawnParticle(ParticleTypes.EXPLOSION_EMITTER, p.x, p.y + 0.5, p.z, 1, 0, 0, 0, 0);
		sw.spawnParticle(ParticleTypes.LARGE_SMOKE, p.x, p.y + 0.5, p.z, 30, rayon, 0.5, rayon, 0.05);
		sw.spawnParticle(ParticleTypes.SOUL, p.x, p.y + 0.5, p.z, 25, rayon, 0.5, rayon, 0.08);
		for (LivingEntity e : autour(p, rayon + 4)) {
			double dist = e.getPositionVec().distanceTo(p);
			float f = (float) Math.max(0.35, 1 - dist / (rayon + 4));
			if (e.attackEntityFrom(DamageSource.causeMobDamage(d), degats * f)) {
				Vector3d dir = e.getPositionVec().subtract(p).normalize();
				e.setMotion(e.getMotion().add(dir.x * 1.2 * f, 0.7 * f + 0.2, dir.z * 1.2 * f));
				e.velocityChanged = true;
			}
		}
		if (!ForgeEventFactory.getMobGriefingEvent(sw, d))
			return;
		// cratere : le sol vole en eclats (sans faire apparaitre de blocs qui tombent, pour ne pas ralentir le jeu)
		BlockPos centre = new BlockPos(p.x, p.y - 0.5, p.z);
		int casses = 0;
		for (int dx = -rayon; dx <= rayon && casses < 70; dx++) {
			for (int dz = -rayon; dz <= rayon && casses < 70; dz++) {
				double dd = Math.sqrt(dx * dx + dz * dz);
				if (dd > rayon + 0.3)
					continue;
				int profondeur = dd < rayon * 0.5 ? 2 : dd < rayon * 0.85 ? 1 : 0;
				if (profondeur == 0 && d.getRNG().nextInt(2) == 0)
					continue;
				for (int dy = 1; dy >= -profondeur && casses < 70; dy--) {
					BlockPos bp = centre.add(dx, dy, dz);
					BlockState bs = sw.getBlockState(bp);
					if (bs.isAir() || !bs.getFluidState().isEmpty() || bs.hasTileEntity())
						continue;
					float dur = bs.getBlockHardness(sw, bp);
					if (dur < 0 || dur > 20)
						continue;
					if (d.getRNG().nextInt(4) == 0)
						sw.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, bs), bp.getX() + 0.5, bp.getY() + 0.8, bp.getZ() + 0.5, 6, 0.3, 0.6,
								0.3, 0.6);
					sw.removeBlock(bp, false);
					casses++;
				}
			}
		}
	}

	// ------------------------------------------------------------------ outils
	private Iterable<LivingEntity> autour(Vector3d p, double r) {
		return sw().getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(p, p).grow(r),
				e -> e != d && e.isAlive() && !(e instanceof CustomEntity) && !(e instanceof PlayerEntity && (((PlayerEntity) e).isCreative() || e.isSpectator())));
	}

	private ServerWorld sw() {
		return (ServerWorld) d.world;
	}

	private Vector3d devant() {
		float a = d.renderYawOffset * ((float) Math.PI / 180F);
		return new Vector3d(-MathHelper.sin(a), 0, MathHelper.cos(a));
	}

	private Vector3d bouche() {
		return d.getPositionVec().add(devant().scale(7.5)).add(0, d.enVol() ? 3.5 : 5.0, 0);
	}

	private double angleVers(Entity c) {
		Vector3d v = c.getPositionVec().subtract(d.getPositionVec());
		double a = Math.toDegrees(Math.atan2(v.z, v.x)) - 90;
		return Math.abs(MathHelper.wrapDegrees(a - d.renderYawOffset));
	}

	private void regarder(Entity c) {
		tourner(c.getPositionVec().subtract(d.getPositionVec()));
	}

	private void tourner(Vector3d dir) {
		if (dir.x * dir.x + dir.z * dir.z < 0.01)
			return;
		float voulu = (float) (MathHelper.atan2(dir.z, dir.x) * (180F / Math.PI)) - 90F;
		float yaw = d.rotationYaw + MathHelper.clamp(MathHelper.wrapDegrees(voulu - d.rotationYaw), -12F, 12F);
		d.rotationYaw = yaw;
		d.renderYawOffset = yaw;
		d.rotationYawHead = yaw;
	}

	/** Vol vers un point, avec un peu d'inertie. */
	private void voler(Vector3d but, double vitesse) {
		if (!d.enVol())
			d.setVol(true);
		Vector3d dir = but.subtract(d.getPositionVec());
		double l = dir.length();
		Vector3d voulu = l < 0.5 ? Vector3d.ZERO : dir.scale(Math.min(vitesse, l * 0.3) / l);
		d.setMotion(d.getMotion().scale(0.85).add(voulu.scale(0.15)).add(voulu.scale(0.0)));
		if (l > 0.5)
			tourner(dir);
		d.fallDistance = 0;
	}
}
