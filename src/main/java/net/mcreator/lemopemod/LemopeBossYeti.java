package net.mcreator.lemopemod;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;

import java.util.List;

/**
 * Le Grand Yeti (boss du Grand Froid). Chaque attaque est annoncee au sol et peut s'esquiver :
 * Martelement (cercle devant lui), Onde de givre (anneaux a sauter), Rocher de glace (cercle sous le joueur),
 * Souffle glacial (cone), Bond du Yeti (cercle la ou il va retomber), puis en phase 2 Pluie de stalactites,
 * Petits yetis (3 au maximum) et Tempete blanche (il faut s'abriter dans un des cercles bleus).
 * Les temps d'impact suivent les animations (outils/yeti/anim_yeti.py).
 */
public class LemopeBossYeti {
	static final RedstoneParticleData GIVRE = new RedstoneParticleData(0.6F, 0.9F, 1.0F, 1.8F);
	static final RedstoneParticleData BLEU = new RedstoneParticleData(0.15F, 0.45F, 1.0F, 2.0F);
	static final BlockParticleData GLACE = new BlockParticleData(ParticleTypes.BLOCK, Blocks.PACKED_ICE.getDefaultState());
	private static final String COUPS = "lemope_yeti_coups", TEMPETE = "lemope_yeti_tempete";
	private static final String TITRE = "§bGrand Yéti";

	private static void notif(LivingEntity e, String texte) {
		LemopeBossMMO.notifAutour(e, 32, TITRE, texte);
	}

	private static void ralentir(PlayerEntity p, int ticks, int niveau) {
		p.addPotionEffect(new EffectInstance(Effects.SLOWNESS, ticks, niveau));
	}

	/** Lance une attaque et renvoie le delai (en ticks) avant la suivante. */
	public static int attaque(LivingEntity e, LivingEntity cible, ServerWorld sw, boolean phase2) {
		double dist = e.getDistance(cible);
		int r = e.getRNG().nextInt(100);
		int nb = e.getPersistentData().getInt(COUPS) + 1;
		e.getPersistentData().putInt(COUPS, nb);
		if (phase2 && e.getHealth() < e.getMaxHealth() * 0.4F && (!e.getPersistentData().getBoolean(TEMPETE) || nb % 7 == 0)) {
			e.getPersistentData().putBoolean(TEMPETE, true);
			return tempete(e, sw);
		}
		if (phase2 && nb % 5 == 0)
			return petitsYetis(e, sw);
		if (dist <= 6) {
			if (r < 35)
				return martelement(e, cible, sw, phase2);
			if (r < 60)
				return onde(e, sw, phase2);
			if (r < 82)
				return souffle(e, cible, sw, phase2);
			return rocher(e, sw, phase2);
		}
		if (dist <= 14) {
			if (r < 35)
				return bond(e, cible, sw, phase2);
			if (r < 58 && dist <= 11)
				return souffle(e, cible, sw, phase2);
			if (r < 85 || !phase2)
				return rocher(e, sw, phase2);
			return stalactites(e, sw);
		}
		if (r < 55)
			return bond(e, cible, sw, phase2);
		return phase2 && r >= 85 ? stalactites(e, sw) : rocher(e, sw, phase2);
	}

	// ------------------------------------------------------------------ Martelement : les deux poings tombent devant lui
	private static int martelement(LivingEntity e, LivingEntity cible, ServerWorld sw, boolean phase2) {
		LemopeBossMMO.jouer(e, "slam");
		LemopeBossMMO.immobiliser(e, 32);
		notif(e, "§fMartèlement : sors du cercle !");
		LemopeBossMMO.son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.polar_bear.warning", 2.5F, 0.5F);
		double ang = Math.atan2(cible.getPosZ() - e.getPosZ(), cible.getPosX() - e.getPosX());
		double x = e.getPosX() + Math.cos(ang) * 4, z = e.getPosZ() + Math.sin(ang) * 4, y = e.getPosY();
		LemopeBossMMO.zoneAnnoncee(sw, x, y, z, 3.2, 23, GIVRE, () -> {
			if (!e.isAlive())
				return;
			LemopeBossMMO.son(sw, x, y, z, "entity.generic.explode", 2, 0.6F);
			LemopeBossMMO.son(sw, x, y, z, "block.glass.break", 2, 0.5F);
			sw.spawnParticle(ParticleTypes.EXPLOSION, x, y + 0.3, z, 1, 0, 0, 0, 0);
			sw.spawnParticle(GLACE, x, y + 0.5, z, 40, 1.6, 0.4, 1.6, 0.2);
			for (PlayerEntity p : LemopeBossMMO.joueurs(e, 12)) {
				double dx = p.getPosX() - x, dz = p.getPosZ() - z;
				if (dx * dx + dz * dz <= 3.2 * 3.2) {
					p.attackEntityFrom(DamageSource.causeMobDamage(e), phase2 ? 20 : 15);
					ralentir(p, 60, 2);
					p.addVelocity(0, 0.7, 0);
					p.velocityChanged = true;
				}
			}
		});
		return 70;
	}

	// ------------------------------------------------------------------ Onde de givre : des anneaux de glace a sauter
	private static int onde(LivingEntity e, ServerWorld sw, boolean phase2) {
		LemopeBossMMO.jouer(e, "stomp");
		LemopeBossMMO.immobiliser(e, 32);
		notif(e, "§fOnde de givre : saute quand elle arrive !");
		double x = e.getPosX(), y = e.getPosY(), z = e.getPosZ();
		LemopeBossMMO.son(sw, x, y, z, "entity.polar_bear.warning", 2.5F, 0.4F);
		for (int t = 0; t < 19; t += 4)
			LemopeBossMMO.plus_tard(t, () -> LemopeBossMMO.cercle(sw, GIVRE, x, y, z, 2.5));
		for (int k = 1; k <= 6; k++) {
			final double rr = k * 2;
			LemopeBossMMO.plus_tard(19 + k * 4, () -> {
				if (!e.isAlive())
					return;
				LemopeBossMMO.cercle(sw, GLACE, x, y + 0.2, z, rr);
				LemopeBossMMO.cercle(sw, ParticleTypes.CLOUD, x, y, z, rr);
				LemopeBossMMO.son(sw, x + rr, y, z, "block.glass.break", 0.8F, 0.5F);
				for (PlayerEntity p : LemopeBossMMO.joueurs(e, 14)) {
					double dx = p.getPosX() - x, dz = p.getPosZ() - z;
					if (Math.abs(Math.sqrt(dx * dx + dz * dz) - rr) < 1.2 && p.isOnGround()) {
						p.attackEntityFrom(DamageSource.causeMobDamage(e), phase2 ? 11 : 8);
						ralentir(p, 40, 1);
						p.addVelocity(0, 0.6, 0);
						p.velocityChanged = true;
					}
				}
			});
		}
		return 90;
	}

	// ------------------------------------------------------------------ Rocher de glace : jete sur les joueurs, cercle sous leurs pieds
	private static int rocher(LivingEntity e, ServerWorld sw, boolean phase2) {
		LemopeBossMMO.jouer(e, "throw");
		LemopeBossMMO.immobiliser(e, 24);
		notif(e, "§fRocher de glace !");
		double x = e.getPosX(), y = e.getPosY(), z = e.getPosZ();
		LemopeBossMMO.son(sw, x, y, z, "block.glass.break", 2, 0.4F);
		sw.spawnParticle(GLACE, x, y + 0.3, z, 20, 1, 0.2, 1, 0.1);
		List<PlayerEntity> cibles = LemopeBossMMO.joueurs(e, 24);
		for (int n = 0; n < Math.min(3, cibles.size()); n++) {
			PlayerEntity p = cibles.get(n);
			for (int i = 0; i < (phase2 ? 3 : 1); i++) {
				double bx = p.getPosX() + (i == 0 ? 0 : (e.getRNG().nextDouble() - 0.5) * 8);
				double bz = p.getPosZ() + (i == 0 ? 0 : (e.getRNG().nextDouble() - 0.5) * 8);
				double by = p.getPosY();
				int vol = 16 + i * 4;
				// le rocher vole en cloche de la main du yeti jusqu'au point d'impact
				for (int t = 0; t < vol; t += 2) {
					final double f = t / (double) vol;
					LemopeBossMMO.plus_tard(16 + t, () -> {
						if (!e.isAlive())
							return;
						double px = x + (bx - x) * f, pz = z + (bz - z) * f;
						double py = y + 5 + (by - y - 5) * f + 7 * f * (1 - f) * 2;
						sw.spawnParticle(GLACE, px, py, pz, 6, 0.35, 0.35, 0.35, 0.02);
						sw.spawnParticle(ParticleTypes.ITEM_SNOWBALL, px, py, pz, 2, 0.2, 0.2, 0.2, 0.01);
					});
				}
				LemopeBossMMO.zoneAnnoncee(sw, bx, by, bz, 2.5, 16 + vol, BLEU, () -> {
					if (!e.isAlive())
						return;
					LemopeBossMMO.son(sw, bx, by, bz, "block.glass.break", 2, 0.6F);
					LemopeBossMMO.son(sw, bx, by, bz, "entity.generic.explode", 1, 1.2F);
					sw.spawnParticle(GLACE, bx, by + 0.5, bz, 30, 1, 0.5, 1, 0.15);
					sw.spawnParticle(ParticleTypes.POOF, bx, by + 0.3, bz, 8, 0.6, 0.2, 0.6, 0.02);
					for (PlayerEntity q : sw.getEntitiesWithinAABB(PlayerEntity.class, new AxisAlignedBB(bx - 2.5, by - 2, bz - 2.5, bx + 2.5, by + 3, bz + 2.5),
							q -> q.isAlive() && !q.isCreative() && !q.isSpectator())) {
						double dx = q.getPosX() - bx, dz = q.getPosZ() - bz;
						if (dx * dx + dz * dz <= 2.5 * 2.5) {
							q.attackEntityFrom(DamageSource.causeMobDamage(e), phase2 ? 13 : 10);
							ralentir(q, 40, 1);
						}
					}
				});
			}
		}
		return 80;
	}

	// ------------------------------------------------------------------ Souffle glacial : cone devant lui
	private static int souffle(LivingEntity e, LivingEntity cible, ServerWorld sw, boolean phase2) {
		LemopeBossMMO.jouer(e, "breath");
		LemopeBossMMO.immobiliser(e, 50);
		notif(e, "§fSouffle glacial : sors du cône !");
		double x = e.getPosX(), y = e.getPosY(), z = e.getPosZ();
		double ang = Math.atan2(cible.getPosZ() - z, cible.getPosX() - x);
		final double demi = Math.toRadians(25), portee = 12;
		LemopeBossMMO.son(sw, x, y, z, "entity.polar_bear.warning", 2.5F, 0.6F);
		for (int t = 0; t < 24; t += 4)
			LemopeBossMMO.plus_tard(t, () -> {
				for (double d = 2; d <= portee; d += 1.5)
					for (int s = -1; s <= 1; s += 2)
						sw.spawnParticle(GIVRE, x + Math.cos(ang + s * demi) * d, y + 0.1, z + Math.sin(ang + s * demi) * d, 1, 0, 0, 0, 0);
				for (double a = -demi; a <= demi; a += demi / 4)
					sw.spawnParticle(GIVRE, x + Math.cos(ang + a) * portee, y + 0.1, z + Math.sin(ang + a) * portee, 1, 0, 0, 0, 0);
			});
		for (int k = 0; k < 6; k++)
			LemopeBossMMO.plus_tard(25 + k * 4, () -> {
				if (!e.isAlive())
					return;
				LemopeBossMMO.son(sw, x, y, z, "entity.ender_dragon.shoot", 1.5F, 1.6F);
				for (double d = 2; d <= portee; d += 2) {
					double h = 2.6 - d * 0.18;
					sw.spawnParticle(ParticleTypes.CLOUD, x + Math.cos(ang) * d, y + h, z + Math.sin(ang) * d, 2, d * 0.16, 0.25, d * 0.16, 0.01);
					sw.spawnParticle(ParticleTypes.ITEM_SNOWBALL, x + Math.cos(ang) * d, y + h, z + Math.sin(ang) * d, 2, d * 0.16, 0.2, d * 0.16, 0.02);
				}
				for (PlayerEntity p : LemopeBossMMO.joueurs(e, portee + 1))
					if (LemopeBossMMO.dansCone(p, e, ang, 25, portee)) {
						p.attackEntityFrom(DamageSource.causeMobDamage(e), phase2 ? 4 : 3);
						ralentir(p, 60, 2);
					}
			});
		return 100;
	}

	// ------------------------------------------------------------------ Bond du Yeti : il retombe dans le cercle marque
	private static int bond(LivingEntity e, LivingEntity cible, ServerWorld sw, boolean phase2) {
		LemopeBossMMO.jouer(e, "leap");
		LemopeBossMMO.immobiliser(e, 40);
		notif(e, "§fBond du Yéti : quitte le cercle !");
		double x0 = e.getPosX(), y0 = e.getPosY(), z0 = e.getPosZ();
		double dx = cible.getPosX() - x0, dz = cible.getPosZ() - z0;
		double L = Math.sqrt(dx * dx + dz * dz);
		double k = L > 16 ? 16 / L : 1;
		double tx = x0 + dx * k, tz = z0 + dz * k, ty = cible.getPosY();
		BlockPos bp = new BlockPos(tx, ty, tz);
		if (!sw.isAirBlock(bp.up()) || !sw.isAirBlock(bp.up(2))) {
			tx = cible.getPosX();
			tz = cible.getPosZ();
		}
		final double fx = tx, fz = tz, fy = ty;
		LemopeBossMMO.son(sw, x0, y0, z0, "entity.ravager.roar", 2.5F, 0.8F);
		LemopeBossMMO.zoneAnnoncee(sw, fx, fy, fz, 4, 26, BLEU, () -> {
			if (!e.isAlive())
				return;
			e.setNoGravity(false);
			e.fallDistance = 0;
			e.setPositionAndUpdate(fx, fy, fz);
			LemopeBossMMO.son(sw, fx, fy, fz, "entity.generic.explode", 2.5F, 0.5F);
			LemopeBossMMO.son(sw, fx, fy, fz, "block.glass.break", 2, 0.5F);
			sw.spawnParticle(ParticleTypes.EXPLOSION, fx, fy + 0.5, fz, 2, 1, 0.2, 1, 0);
			sw.spawnParticle(GLACE, fx, fy + 0.5, fz, 50, 2.5, 0.4, 2.5, 0.2);
			LemopeBossMMO.cercle(sw, ParticleTypes.CLOUD, fx, fy, fz, 4);
			LemopeBossMMO.cercle(sw, ParticleTypes.CLOUD, fx, fy, fz, 7);
			for (PlayerEntity p : LemopeBossMMO.joueurs(e, 9)) {
				double ddx = p.getPosX() - fx, ddz = p.getPosZ() - fz;
				double d = Math.sqrt(ddx * ddx + ddz * ddz);
				Vector3d dir = new Vector3d(ddx, 0, ddz).normalize();
				if (d <= 4) {
					p.attackEntityFrom(DamageSource.causeMobDamage(e), phase2 ? 18 : 14);
					p.addVelocity(dir.x * 1.4, 0.6, dir.z * 1.4);
					p.velocityChanged = true;
				} else if (d <= 7 && p.isOnGround()) {
					p.attackEntityFrom(DamageSource.causeMobDamage(e), 5);
					p.addVelocity(dir.x * 0.6, 0.3, dir.z * 0.6);
					p.velocityChanged = true;
				}
			}
		});
		// le saut lui-meme : une cloche de 14 ticks entre le decollage et l'atterrissage
		for (int t = 12; t < 26; t++) {
			final double f = (t - 12) / 14.0;
			LemopeBossMMO.plus_tard(t, () -> {
				if (!e.isAlive())
					return;
				e.setNoGravity(true);
				double h = 7 * 4 * f * (1 - f);
				e.setPositionAndUpdate(x0 + (fx - x0) * f, y0 + (fy - y0) * f + h, z0 + (fz - z0) * f);
				if (f < 0.1)
					sw.spawnParticle(ParticleTypes.CLOUD, x0, y0 + 0.2, z0, 10, 1.2, 0.1, 1.2, 0.02);
			});
		}
		return 80;
	}

	// ------------------------------------------------------------------ Pluie de stalactites (phase 2)
	private static int stalactites(LivingEntity e, ServerWorld sw) {
		LemopeBossMMO.jouer(e, "roar");
		LemopeBossMMO.immobiliser(e, 30);
		notif(e, "§fPluie de stalactites !");
		LemopeBossMMO.son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.ravager.roar", 2.5F, 0.7F);
		List<PlayerEntity> cibles = LemopeBossMMO.joueurs(e, 24);
		for (int n = 0; n < Math.min(3, cibles.size()); n++) {
			PlayerEntity p = cibles.get(n);
			for (int i = 0; i < 5; i++) {
				double bx = p.getPosX() + (i == 0 ? 0 : (e.getRNG().nextDouble() - 0.5) * 10);
				double bz = p.getPosZ() + (i == 0 ? 0 : (e.getRNG().nextDouble() - 0.5) * 10);
				double by = p.getPosY();
				int duree = 30 + i * 6;
				for (int t = 0; t < 8; t++) {
					final double h = 8 - t;
					LemopeBossMMO.plus_tard(duree - 8 + t, () -> sw.spawnParticle(GLACE, bx, by + h, bz, 3, 0.15, 0.3, 0.15, 0));
				}
				LemopeBossMMO.zoneAnnoncee(sw, bx, by, bz, 1.6, duree, BLEU, () -> {
					if (!e.isAlive())
						return;
					LemopeBossMMO.son(sw, bx, by, bz, "block.glass.break", 1.5F, 0.8F);
					sw.spawnParticle(GLACE, bx, by + 0.3, bz, 15, 0.6, 0.3, 0.6, 0.1);
					LemopeBossMMO.blesser(e, bx, by, bz, 1.6, 10, false);
				});
			}
		}
		return 90;
	}

	// ------------------------------------------------------------------ Petits yetis : 2 par appel, 3 au maximum
	private static int petitsYetis(LivingEntity e, ServerWorld sw) {
		LemopeBossMMO.jouer(e, "roar");
		LemopeBossMMO.immobiliser(e, 30);
		notif(e, "§fLes petits yétis accourent !");
		LemopeBossMMO.son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.ravager.roar", 2.5F, 1.1F);
		EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation("lemopemodv2:miniyeti"));
		if (type == null)
			return 60;
		int place = 3 - LemopeBossMMO.compter(e, type, 32);
		for (int i = 0; i < Math.min(2, place); i++) {
			double a = e.getRNG().nextDouble() * Math.PI * 2;
			double x = e.getPosX() + Math.cos(a) * 4, z = e.getPosZ() + Math.sin(a) * 4, y = e.getPosY();
			LemopeBossMMO.cercle(sw, GIVRE, x, y, z, 1);
			LemopeBossMMO.plus_tard(20, () -> {
				if (!e.isAlive())
					return;
				Entity m = type.create(sw);
				if (m == null)
					return;
				m.setLocationAndAngles(x, y, z, e.rotationYaw, 0);
				sw.addEntity(m);
				sw.spawnParticle(ParticleTypes.CLOUD, x, y + 0.5, z, 12, 0.4, 0.5, 0.4, 0.02);
				if (m instanceof MobEntity) {
					PlayerEntity p = sw.getClosestPlayer(m, 24);
					if (p != null && !p.isCreative() && !p.isSpectator())
						((MobEntity) m).setAttackTarget(p);
				}
			});
		}
		return 100;
	}

	// ------------------------------------------------------------------ Tempete blanche : seuls les cercles bleus protegent
	private static int tempete(LivingEntity e, ServerWorld sw) {
		LemopeBossMMO.jouer(e, "blizzard");
		LemopeBossMMO.immobiliser(e, 60);
		LemopeBossMMO.notifAutour(e, 32, "§b§lTempête blanche", "§fAbrite-toi dans un cercle bleu !");
		double x = e.getPosX(), y = e.getPosY(), z = e.getPosZ();
		LemopeBossMMO.son(sw, x, y, z, "entity.wither.spawn", 2, 1.4F);
		final double[][] abris = new double[3][3];
		double a0 = e.getRNG().nextDouble() * Math.PI * 2;
		for (int i = 0; i < 3; i++) {
			double a = a0 + i * Math.PI * 2 / 3, d = 6 + e.getRNG().nextDouble() * 4;
			double ax = x + Math.cos(a) * d, az = z + Math.sin(a) * d;
			double ay = sw.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(ax), (int) Math.floor(az));
			if (Math.abs(ay - y) > 4)
				ay = y;
			abris[i] = new double[]{ax, ay, az};
		}
		for (int t = 0; t < 80; t += 5) {
			final int tt = t;
			LemopeBossMMO.plus_tard(t, () -> {
				for (double[] ab : abris) {
					LemopeBossMMO.cercle(sw, BLEU, ab[0], ab[1], ab[2], 2.2);
					sw.spawnParticle(ParticleTypes.END_ROD, ab[0], ab[1] + 0.5 + (tt % 20) / 10.0, ab[2], 2, 0.1, 0.3, 0.1, 0);
				}
				if (tt % 10 == 0)
					for (PlayerEntity p : LemopeBossMMO.joueurs(e, 24))
						sw.spawnParticle(ParticleTypes.ITEM_SNOWBALL, p.getPosX(), p.getPosY() + 1.5, p.getPosZ(), 12, 3, 1.5, 3, 0.1);
			});
		}
		LemopeBossMMO.plus_tard(80, () -> {
			if (!e.isAlive())
				return;
			LemopeBossMMO.son(sw, x, y, z, "block.glass.break", 3, 0.5F);
			LemopeBossMMO.son(sw, x, y, z, "entity.polar_bear.warning", 3, 0.4F);
			for (PlayerEntity p : LemopeBossMMO.joueurs(e, 24)) {
				boolean abrite = false;
				for (double[] ab : abris) {
					double dx = p.getPosX() - ab[0], dz = p.getPosZ() - ab[2];
					if (dx * dx + dz * dz <= 2.4 * 2.4)
						abrite = true;
				}
				if (abrite)
					continue;
				p.attackEntityFrom(DamageSource.causeIndirectMagicDamage(e, e), 14);
				ralentir(p, 100, 3);
				p.addPotionEffect(new EffectInstance(Effects.MINING_FATIGUE, 100, 1));
				sw.spawnParticle(GLACE, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 20, 0.4, 0.6, 0.4, 0.1);
			}
		});
		return 150;
	}
}
