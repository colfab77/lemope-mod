package net.mcreator.lemopemod;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effect;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.entity.LouplicornEntity;
import net.mcreator.lemopemod.bestiaire.BeteBossEntity;

import java.util.function.Consumer;
import java.util.UUID;
import java.util.Set;
import java.util.List;
import java.util.HashSet;

/**
 * Attaques du bestiaire (bestiaire/BeteBossEntity) : Fenrir, le Decharne, le Taureau celeste, le Golem ancien, la Matriarche.
 * Chaque coup est annonce au sol et s'esquive. Les temps d'impact (en ticks) suivent outils/bestiaire/anim_bestiaire.py.
 */
public class LemopeBossBestiaire {
	private static final String COUPS = "lemope_bestiaire_coups";
	private static final RedstoneParticleData SANG = new RedstoneParticleData(0.9F, 0.08F, 0.12F, 1.8F);
	private static final RedstoneParticleData GIVRE = new RedstoneParticleData(0.55F, 0.9F, 1.0F, 1.8F);
	private static final RedstoneParticleData OR = new RedstoneParticleData(1.0F, 0.8F, 0.25F, 2.0F);
	private static final RedstoneParticleData VENIN = new RedstoneParticleData(0.72F, 0.25F, 1.0F, 1.9F);
	private static final RedstoneParticleData TERRE = new RedstoneParticleData(0.95F, 0.55F, 0.2F, 2.0F);
	private static final BlockParticleData NEIGE = new BlockParticleData(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.getDefaultState());
	private static final BlockParticleData TOILE = new BlockParticleData(ParticleTypes.BLOCK, Blocks.COBWEB.getDefaultState());

	/** Lance une attaque et renvoie le delai (en ticks) avant la suivante. */
	public static int attaque(String nom, LivingEntity e, LivingEntity cible, ServerWorld sw, boolean phase2) {
		int nb = e.getPersistentData().getInt(COUPS) + 1;
		e.getPersistentData().putInt(COUPS, nb);
		double dist = e.getDistance(cible);
		int r = e.getRNG().nextInt(100);
		switch (nom) {
			case "fenrir" :
				return fenrir(e, cible, sw, phase2, nb, dist, r);
			case "decharne" :
				return decharne(e, cible, sw, dist, r);
			case "taureau_celeste" :
				return taureau(e, cible, sw, phase2, nb, dist, r);
			case "golem_ancien" :
				return golem(e, cible, sw, phase2, nb, dist, r);
			default :
				return matriarche(e, cible, sw, phase2, nb, dist, r);
		}
	}

	// ================================================================== Fenrir : crocs, griffes, souffle, bond, ruee, hurlement
	private static int fenrir(LivingEntity e, LivingEntity c, ServerWorld sw, boolean p2, int nb, double dist, int r) {
		String t = "§8Fenrir";
		if (nb % (p2 ? 5 : 8) == 0) {
			preparer(e, sw, "roar", 34, t, "§fIl hurle : la meute répond !", "entity.wolf.howl", 0.5F);
			LemopeBossMMO.plus_tard(14, () -> {
				if (!e.isAlive())
					return;
				for (int k = 1; k <= 5; k++)
					LemopeBossMMO.cercle(sw, GIVRE, e.getPosX(), e.getPosY(), e.getPosZ(), k * 2.5);
				for (PlayerEntity p : LemopeBossMMO.joueurs(e, 14))
					effet(p, Effects.WEAKNESS, 120, 0);
			});
			renforts(e, c, sw, "lemopemodv2:louplicorn", p2 ? 2 : 1, 3);
			// les loups sauvages des environs accourent aussi
			for (LouplicornEntity.CustomEntity l : sw.getEntitiesWithinAABB(LouplicornEntity.CustomEntity.class, e.getBoundingBox().grow(32, 12, 32),
					x -> x.isAlive() && !x.isTamed() && !x.isBeingRidden()))
				l.setAttackTarget(c);
			return 100;
		}
		if (dist <= 7) {
			if (r < 35)
				return balayage(e, c, sw, "bite", t, "§fCrocs : recule !", 45, 6.5, 11, p2 ? 18 : 14, SANG, p -> effet(p, Effects.WITHER, 60, 0));
			if (r < 70)
				return balayage(e, c, sw, "sweep", t, "§fGriffes : passe dans son dos !", 95, 7.5, 22, p2 ? 17 : 13, SANG, p -> repousser(e, p, 1.4, 0.4));
			return souffle(e, c, sw, t, "§fSouffle du Fimbulvetr : sors du cône !", 14, GIVRE, ParticleTypes.CLOUD, ParticleTypes.ITEM_SNOWBALL, p2 ? 4 : 3,
					p -> effet(p, Effects.SLOWNESS, 60, 2));
		}
		if (r < 45)
			return bond(e, c, sw, t, "§fBond : quitte le cercle !", 6, 12, 25, 4.5, p2 ? 20 : 15, SANG, NEIGE, null);
		if (r < 80)
			return ruee(e, c, sw, t, "§fRuée : sors de la ligne !", p2 ? 17 : 13, SANG, false);
		return souffle(e, c, sw, t, "§fSouffle du Fimbulvetr : sors du cône !", 14, GIVRE, ParticleTypes.CLOUD, ParticleTypes.ITEM_SNOWBALL, p2 ? 4 : 3,
				p -> effet(p, Effects.SLOWNESS, 60, 2));
	}

	// ================================================================== Le Decharne : griffes, cri, bond, et il disparait dans la neige
	private static int decharne(LivingEntity e, LivingEntity c, ServerWorld sw, double dist, int r) {
		String t = "§bLe Décharné";
		if (dist > 7 && r < 60 || r < 20) {
			preparer(e, sw, "cast", 28, t, "§fIl a disparu… derrière toi !", "block.snow.break", 0.5F);
			LemopeBossMMO.plus_tard(4, () -> sw.spawnParticle(NEIGE, e.getPosX(), e.getPosY() + 0.4, e.getPosZ(), 60, 1, 0.3, 1, 0.15));
			LemopeBossMMO.plus_tard(18, () -> {
				if (!e.isAlive() || !c.isAlive() || c.world != e.world)
					return;
				Vector3d dos = c.getLookVec();
				double n = Math.max(0.01, Math.sqrt(dos.x * dos.x + dos.z * dos.z));
				double x = c.getPosX() - dos.x / n * 3, z = c.getPosZ() - dos.z / n * 3;
				if (libre(sw, x, c.getPosY(), z, 4))
					e.setPositionAndUpdate(x, c.getPosY(), z);
				if (e instanceof MobEntity)
					((MobEntity) e).faceEntity(c, 360, 360);
				sw.spawnParticle(NEIGE, e.getPosX(), e.getPosY() + 0.4, e.getPosZ(), 60, 1, 0.3, 1, 0.15);
				LemopeBossMMO.son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.ravager.roar", 1.5F, 1.5F);
			});
			return 60;
		}
		if (r < 40) {
			preparer(e, sw, "roar", 32, t, "§fSon cri te glace le sang…", "entity.ghast.scream", 0.5F);
			LemopeBossMMO.plus_tard(14, () -> {
				if (!e.isAlive())
					return;
				LemopeBossMMO.cercle(sw, GIVRE, e.getPosX(), e.getPosY(), e.getPosZ(), 5);
				LemopeBossMMO.cercle(sw, GIVRE, e.getPosX(), e.getPosY(), e.getPosZ(), 9);
				for (PlayerEntity p : LemopeBossMMO.joueurs(e, 10)) {
					effet(p, Effects.BLINDNESS, 60, 0);
					effet(p, Effects.SLOWNESS, 80, 1);
				}
			});
			return 90;
		}
		if (dist > 6)
			return bond(e, c, sw, t, "§fIl bondit !", 5, 12, 25, 2.8, 11, GIVRE, NEIGE, p -> effet(p, Effects.SLOWNESS, 60, 1));
		return balayage(e, c, sw, "sweep", t, "§fGriffes : recule !", 70, 6, 22, 12, GIVRE, p -> effet(p, Effects.SLOWNESS, 60, 1));
	}

	// ================================================================== Taureau celeste : charge (contre un mur, il est sonne), foudre, ailes, pique
	private static int taureau(LivingEntity e, LivingEntity c, ServerWorld sw, boolean p2, int nb, double dist, int r) {
		String t = "§6Taureau céleste";
		if (nb % (p2 ? 3 : 5) == 0) {
			preparer(e, sw, "cast", 32, t, "§fIl appelle la foudre : sors des cercles !", "entity.lightning_bolt.thunder", 1.4F);
			for (PlayerEntity p : LemopeBossMMO.joueurs(e, 24))
				for (int i = 0; i < (p2 ? 4 : 2); i++) {
					double x = p.getPosX() + ecart(e, i, 8), z = p.getPosZ() + ecart(e, i, 8), y = p.getPosY();
					LemopeBossMMO.zoneAnnoncee(sw, x, y, z, 2.4, 28 + i * 7, OR, () -> {
						if (!e.isAlive())
							return;
						LightningBoltEntity eclair = EntityType.LIGHTNING_BOLT.create(sw);
						if (eclair != null) {
							eclair.setPosition(x, y, z);
							eclair.setEffectOnly(true); // pas de feu dans le decor : les degats sont ceux du cercle
							sw.addEntity(eclair);
						}
						LemopeBossMMO.blesser(e, x, y, z, 2.4, p2 ? 15 : 11, false);
					});
				}
			return 100;
		}
		if (dist <= 8) {
			if (r < 40)
				return onde(e, sw, "stomp", t, "§fIl se cabre : saute quand l'onde arrive !", 20, 7, p2 ? 13 : 10, OR, ParticleTypes.CLOUD);
			if (r < 70) {
				preparer(e, sw, "sweep", 30, t, "§fBourrasque !", "entity.ender_dragon.flap", 0.6F);
				double a = angle(e, c);
				for (int coup : new int[]{10, 21})
					LemopeBossMMO.plus_tard(coup, () -> {
						if (!e.isAlive())
							return;
						LemopeBossMMO.son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.ender_dragon.flap", 2.5F, 0.7F);
						for (double d = 2; d <= 12; d += 2)
							sw.spawnParticle(ParticleTypes.CLOUD, e.getPosX() + Math.cos(a) * d, e.getPosY() + 1, e.getPosZ() + Math.sin(a) * d, 5, d * 0.3, 0.5, d * 0.3, 0.05);
						for (PlayerEntity p : LemopeBossMMO.joueurs(e, 13))
							if (LemopeBossMMO.dansCone(p, e, a, 60, 12)) {
								p.attackEntityFrom(DamageSource.causeMobDamage(e), 4);
								repousser(e, p, 1.7, 0.45);
							}
					});
				return 70;
			}
			return balayage(e, c, sw, "bite", t, "§fCoup de cornes !", 45, 6.5, 10, p2 ? 18 : 14, OR, p -> repousser(e, p, 0.8, 0.9));
		}
		if (r < 60)
			return ruee(e, c, sw, t, "§fCharge ! Attire-le contre un mur.", p2 ? 20 : 16, OR, true);
		return bond(e, c, sw, t, "§fIl s'envole… et pique !", 11, 12, 32, 5, p2 ? 20 : 16, OR, ParticleTypes.CLOUD, null);
	}

	// ================================================================== Golem ancien : masse, balayage, rochers, seisme, pointes de pierre
	private static int golem(LivingEntity e, LivingEntity c, ServerWorld sw, boolean p2, int nb, double dist, int r) {
		String t = "§7Golem ancien";
		boolean sable = e instanceof BeteBossEntity && ((BeteBossEntity) e).getVariante() == 1;
		BlockParticleData roche = new BlockParticleData(ParticleTypes.BLOCK, (sable ? Blocks.SANDSTONE : Blocks.STONE).getDefaultState());
		if (p2 && nb % 4 == 0) {
			preparer(e, sw, "cast", 32, t, "§fDes pointes jaillissent du sol !", "block.ancient_debris.break", 0.5F);
			double a = angle(e, c), x0 = e.getPosX(), y0 = e.getPosY(), z0 = e.getPosZ();
			for (int l = -1; l <= 1; l++)
				for (int k = 0; k < 6; k++) {
					double b = a + l * 0.5, d = 4 + k * 2.2, x = x0 + Math.cos(b) * d, z = z0 + Math.sin(b) * d;
					LemopeBossMMO.zoneAnnoncee(sw, x, y0, z, 1.3, 16 + k * 4, TERRE, () -> {
						if (!e.isAlive())
							return;
						for (int h = 0; h < 4; h++)
							sw.spawnParticle(roche, x, y0 + h * 0.7, z, 8, 0.35 - h * 0.07, 0.3, 0.35 - h * 0.07, 0.05);
						LemopeBossMMO.son(sw, x, y0, z, "block.stone.break", 1.5F, 0.5F);
						for (PlayerEntity p : LemopeBossMMO.joueurs(e, 20))
							if (proche(p, x, z, 1.4) && Math.abs(p.getPosY() - y0) < 3) {
								p.attackEntityFrom(DamageSource.causeMobDamage(e), 14);
								lancer(p, 0, 0.8, 0);
							}
					});
				}
			return 90;
		}
		if (dist <= 9) {
			if (r < 40) {
				preparer(e, sw, "slam", 34, t, "§fLa masse : sors du cercle !", "entity.iron_golem.attack", 0.4F);
				double a = angle(e, c), x = e.getPosX() + Math.cos(a) * 4.5, z = e.getPosZ() + Math.sin(a) * 4.5, y = e.getPosY();
				LemopeBossMMO.zoneAnnoncee(sw, x, y, z, 3.8, 23, TERRE, () -> {
					if (!e.isAlive())
						return;
					fracas(sw, x, y, z, roche);
					for (PlayerEntity p : LemopeBossMMO.joueurs(e, 14))
						if (proche(p, x, z, 3.8) && Math.abs(p.getPosY() - y) < 3) {
							p.attackEntityFrom(DamageSource.causeMobDamage(e), p2 ? 26 : 20);
							lancer(p, 0, 0.7, 0);
						}
				});
				return 80;
			}
			if (r < 70)
				return balayage(e, c, sw, "sweep", t, "§fBalayage : recule !", 95, 8, 22, p2 ? 18 : 14, TERRE, p -> repousser(e, p, 2, 0.5));
			return onde(e, sw, "stomp", t, "§fSéisme : saute quand l'onde arrive !", 19, 7, p2 ? 14 : 10, TERRE, roche);
		}
		preparer(e, sw, "throw", 26, t, "§fRochers !", "block.stone.break", 0.4F);
		double x0 = e.getPosX(), y0 = e.getPosY() + 6, z0 = e.getPosZ();
		List<PlayerEntity> cibles = LemopeBossMMO.joueurs(e, 26);
		for (int n = 0; n < Math.min(3, cibles.size()); n++) {
			PlayerEntity p = cibles.get(n);
			for (int i = 0; i < (p2 ? 3 : 2); i++) {
				double x = p.getPosX() + ecart(e, i, 8), z = p.getPosZ() + ecart(e, i, 8), y = p.getPosY();
				int vol = 16 + i * 4;
				for (int k = 0; k < vol; k += 2) {
					double f = k / (double) vol;
					LemopeBossMMO.plus_tard(17 + k, () -> sw.spawnParticle(roche, x0 + (x - x0) * f, y0 + (y - y0) * f + 14 * f * (1 - f), z0 + (z - z0) * f, 14, 0.5, 0.5, 0.5, 0.02));
				}
				LemopeBossMMO.zoneAnnoncee(sw, x, y, z, 2.8, 17 + vol, TERRE, () -> {
					if (!e.isAlive())
						return;
					fracas(sw, x, y, z, roche);
					LemopeBossMMO.blesser(e, x, y, z, 2.8, p2 ? 16 : 12, false);
				});
			}
		}
		return 85;
	}

	// ================================================================== la Matriarche : morsure, venin, toiles, bond, couvee
	private static int matriarche(LivingEntity e, LivingEntity c, ServerWorld sw, boolean p2, int nb, double dist, int r) {
		String t = "§5La Matriarche";
		if (nb % (p2 ? 5 : 7) == 0) {
			preparer(e, sw, "summon", 32, t, "§fLa couvée éclot !", "entity.turtle.egg_hatch", 0.5F);
			sw.spawnParticle(TOILE, e.getPosX(), e.getPosY() + 0.6, e.getPosZ(), 40, 1.6, 0.4, 1.6, 0.05);
			renforts(e, c, sw, "minecraft:cave_spider", p2 ? 3 : 2, 5);
			return 90;
		}
		if (r < 25) { // toiles : elles ne blessent presque pas, mais elles clouent sur place
			preparer(e, sw, "cast", 30, t, "§fToiles : sors des cercles !", "entity.spider.ambient", 0.5F);
			for (PlayerEntity p : LemopeBossMMO.joueurs(e, 22))
				for (int i = 0; i < (p2 ? 3 : 2); i++) {
					double x = p.getPosX() + ecart(e, i, 6), z = p.getPosZ() + ecart(e, i, 6), y = p.getPosY();
					LemopeBossMMO.zoneAnnoncee(sw, x, y, z, 2.6, 26 + i * 5, ParticleTypes.ITEM_SNOWBALL, () -> {
						if (!e.isAlive())
							return;
						sw.spawnParticle(TOILE, x, y + 0.4, z, 50, 1.3, 0.3, 1.3, 0.02);
						LemopeBossMMO.son(sw, x, y, z, "block.wool.place", 2, 0.5F);
						for (PlayerEntity q : LemopeBossMMO.joueurs(e, 28))
							if (proche(q, x, z, 2.6) && Math.abs(q.getPosY() - y) < 3) {
								q.attackEntityFrom(DamageSource.causeMobDamage(e), 4);
								effet(q, Effects.SLOWNESS, 70, 5);
								effet(q, Effects.MINING_FATIGUE, 70, 1);
							}
					});
				}
			return 70;
		}
		if (dist <= 7) {
			if (r < 65)
				return balayage(e, c, sw, "bite", t, "§fMorsure : recule !", 45, 7, 12, p2 ? 17 : 13, VENIN, p -> effet(p, Effects.POISON, 120, 1));
			return souffle(e, c, sw, t, "§fJet de venin : sors du cône !", 11, VENIN, ParticleTypes.WITCH, ParticleTypes.ITEM_SLIME, p2 ? 4 : 3,
					p -> effet(p, Effects.POISON, 100, 1));
		}
		if (r < 75)
			return bond(e, c, sw, t, "§fElle bondit : quitte le cercle !", 7, 12, 25, 4.2, p2 ? 18 : 14, VENIN, TOILE, p -> effet(p, Effects.POISON, 80, 1));
		return souffle(e, c, sw, t, "§fJet de venin : sors du cône !", 11, VENIN, ParticleTypes.WITCH, ParticleTypes.ITEM_SLIME, p2 ? 4 : 3,
				p -> effet(p, Effects.POISON, 100, 1));
	}

	// ================================================================== briques communes
	static void preparer(LivingEntity e, ServerWorld sw, String anim, int arret, String titre, String texte, String son, float ton) {
		LemopeBossMMO.jouer(e, anim);
		LemopeBossMMO.immobiliser(e, arret);
		LemopeBossMMO.notifAutour(e, 32, titre, texte);
		LemopeBossMMO.son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), son, 2.5F, ton);
	}

	static double angle(LivingEntity e, LivingEntity c) {
		return Math.atan2(c.getPosZ() - e.getPosZ(), c.getPosX() - e.getPosX());
	}

	/** Premiere zone sur le joueur, les suivantes autour de lui. */
	static double ecart(LivingEntity e, int i, double largeur) {
		return i == 0 ? 0 : (e.getRNG().nextDouble() - 0.5) * largeur;
	}

	static void effet(PlayerEntity p, Effect effet, int ticks, int niveau) {
		p.addPotionEffect(new EffectInstance(effet, ticks, niveau));
	}

	static boolean proche(PlayerEntity p, double x, double z, double rayon) {
		double dx = p.getPosX() - x, dz = p.getPosZ() - z;
		return dx * dx + dz * dz <= rayon * rayon;
	}

	static void lancer(PlayerEntity p, double x, double y, double z) {
		p.addVelocity(x, y, z);
		p.velocityChanged = true;
	}

	static void repousser(LivingEntity e, PlayerEntity p, double force, double haut) {
		Vector3d d = new Vector3d(p.getPosX() - e.getPosX(), 0, p.getPosZ() - e.getPosZ()).normalize();
		lancer(p, d.x * force, haut, d.z * force);
	}

	static void fracas(ServerWorld sw, double x, double y, double z, IParticleData eclats) {
		LemopeBossMMO.son(sw, x, y, z, "entity.generic.explode", 2, 0.6F);
		sw.spawnParticle(ParticleTypes.EXPLOSION, x, y + 0.5, z, 2, 0.8, 0.2, 0.8, 0);
		sw.spawnParticle(eclats, x, y + 0.4, z, 45, 1.6, 0.4, 1.6, 0.2);
	}

	static boolean libre(ServerWorld sw, double x, double y, double z, int hauteur) {
		BlockPos p = new BlockPos(x, y, z);
		for (int h = 0; h < hauteur; h++)
			if (sw.getBlockState(p.up(h)).getMaterial().blocksMovement())
				return false;
		return true;
	}

	/** Eventail devant la bete, annonce puis frappe d'un coup. */
	static int balayage(LivingEntity e, LivingEntity c, ServerWorld sw, String anim, String titre, String texte, double demi, double portee, int impact,
			float degats, IParticleData marque, Consumer<PlayerEntity> plus) {
		preparer(e, sw, anim, impact + 6, titre, texte, "entity.ravager.attack", 0.5F);
		double a = angle(e, c), x = e.getPosX(), y = e.getPosY(), z = e.getPosZ(), rad = Math.toRadians(demi);
		for (int t = 0; t < impact; t += 4)
			LemopeBossMMO.plus_tard(t, () -> eventail(sw, marque, x, y, z, a, rad, portee));
		LemopeBossMMO.plus_tard(impact, () -> {
			if (!e.isAlive())
				return;
			LemopeBossMMO.son(sw, x, y, z, "entity.player.attack.sweep", 2.5F, 0.5F);
			for (int k = -2; k <= 2; k++)
				sw.spawnParticle(ParticleTypes.SWEEP_ATTACK, x + Math.cos(a + k * rad / 3) * portee * 0.6, y + 1.4, z + Math.sin(a + k * rad / 3) * portee * 0.6, 1, 0, 0, 0, 0);
			for (PlayerEntity p : LemopeBossMMO.joueurs(e, portee + 3))
				if (LemopeBossMMO.dansCone(p, e, a, demi, portee)) {
					p.attackEntityFrom(DamageSource.causeMobDamage(e), degats);
					plus.accept(p);
				}
		});
		return 65;
	}

	static void eventail(ServerWorld sw, IParticleData marque, double x, double y, double z, double a, double rad, double portee) {
		for (int s = -1; s <= 1; s += 2)
			for (double d = 2; d < portee; d += 1.5)
				sw.spawnParticle(marque, x + Math.cos(a + s * rad) * d, y + 0.1, z + Math.sin(a + s * rad) * d, 1, 0, 0, 0, 0);
		for (int k = -5; k <= 5; k++)
			sw.spawnParticle(marque, x + Math.cos(a + rad * k / 5) * portee, y + 0.1, z + Math.sin(a + rad * k / 5) * portee, 1, 0, 0, 0, 0);
	}

	/** Souffle continu dans un cone : l'annonce, puis six passages. */
	static int souffle(LivingEntity e, LivingEntity c, ServerWorld sw, String titre, String texte, double portee, IParticleData marque, IParticleData jet,
			IParticleData eclats, float degats, Consumer<PlayerEntity> plus) {
		preparer(e, sw, "breath", 46, titre, texte, "entity.ravager.roar", 0.7F);
		double a = angle(e, c), x = e.getPosX(), y = e.getPosY(), z = e.getPosZ(), haut = e.getHeight() * 0.7;
		for (int t = 0; t < 16; t += 4)
			LemopeBossMMO.plus_tard(t, () -> eventail(sw, marque, x, y, z, a, Math.toRadians(28), portee));
		for (int k = 0; k < 6; k++)
			LemopeBossMMO.plus_tard(17 + k * 4, () -> {
				if (!e.isAlive())
					return;
				LemopeBossMMO.son(sw, x, y, z, "entity.ender_dragon.shoot", 1.2F, 1.4F);
				for (double d = 3; d <= portee; d += 1.5) {
					double h = haut * (1 - d / portee) + 0.5;
					sw.spawnParticle(jet, x + Math.cos(a) * d, y + h, z + Math.sin(a) * d, 4, d * 0.18, 0.3, d * 0.18, 0.01);
					sw.spawnParticle(eclats, x + Math.cos(a) * d, y + h, z + Math.sin(a) * d, 3, d * 0.18, 0.25, d * 0.18, 0.02);
				}
				for (PlayerEntity p : LemopeBossMMO.joueurs(e, portee + 2))
					if (LemopeBossMMO.dansCone(p, e, a, 28, portee)) {
						p.attackEntityFrom(DamageSource.causeMobDamage(e), degats);
						plus.accept(p);
					}
			});
		return 95;
	}

	/** Anneaux a sauter. */
	static int onde(LivingEntity e, ServerWorld sw, String anim, String titre, String texte, int debut, int anneaux, float degats, IParticleData marque,
			IParticleData eclats) {
		preparer(e, sw, anim, 32, titre, texte, "entity.ravager.roar", 0.5F);
		double x = e.getPosX(), y = e.getPosY(), z = e.getPosZ();
		for (int t = 0; t < debut; t += 4)
			LemopeBossMMO.plus_tard(t, () -> LemopeBossMMO.cercle(sw, marque, x, y, z, 3));
		for (int k = 1; k <= anneaux; k++) {
			double rr = 1 + k * 2;
			LemopeBossMMO.plus_tard(debut + (k - 1) * 4, () -> {
				if (!e.isAlive())
					return;
				LemopeBossMMO.cercle(sw, eclats, x, y + 0.2, z, rr);
				LemopeBossMMO.cercle(sw, marque, x, y, z, rr);
				LemopeBossMMO.son(sw, x, y, z, "entity.generic.explode", 0.8F, 0.4F);
				for (PlayerEntity p : LemopeBossMMO.joueurs(e, rr + 4)) {
					double dx = p.getPosX() - x, dz = p.getPosZ() - z;
					if (p.isOnGround() && Math.abs(Math.sqrt(dx * dx + dz * dz) - rr) < 1.2) {
						p.attackEntityFrom(DamageSource.causeMobDamage(e), degats);
						lancer(p, 0, 0.7, 0);
					}
				}
			});
		}
		return 90;
	}

	/** Saut en cloche jusqu'au cercle annonce (16 blocs au plus). */
	static int bond(LivingEntity e, LivingEntity c, ServerWorld sw, String titre, String texte, double hauteur, int depart, int arrivee, double rayon,
			float degats, IParticleData marque, IParticleData eclats, Consumer<PlayerEntity> plus) {
		preparer(e, sw, "leap", 38, titre, texte, "entity.ravager.roar", 0.8F);
		double x0 = e.getPosX(), y0 = e.getPosY(), z0 = e.getPosZ(), dx = c.getPosX() - x0, dz = c.getPosZ() - z0;
		double k = Math.min(1, 16 / Math.max(0.01, Math.sqrt(dx * dx + dz * dz)));
		boolean vise = libre(sw, x0 + dx * k, c.getPosY(), z0 + dz * k, 3);
		double x = vise ? x0 + dx * k : c.getPosX(), z = vise ? z0 + dz * k : c.getPosZ(), y = c.getPosY();
		for (int t = depart; t < arrivee; t++) {
			double f = (t - depart) / (double) (arrivee - depart);
			LemopeBossMMO.plus_tard(t, () -> {
				if (!e.isAlive())
					return;
				e.setNoGravity(true);
				e.fallDistance = 0;
				e.setPositionAndUpdate(x0 + (x - x0) * f, y0 + (y - y0) * f + hauteur * 4 * f * (1 - f), z0 + (z - z0) * f);
			});
		}
		LemopeBossMMO.zoneAnnoncee(sw, x, y, z, rayon, arrivee, marque, () -> {
			e.setNoGravity(false); // meme s'il est mort en l'air : le corps retombe
			if (!e.isAlive())
				return;
			e.setPositionAndUpdate(x, y, z);
			fracas(sw, x, y, z, eclats);
			LemopeBossMMO.cercle(sw, ParticleTypes.CLOUD, x, y, z, rayon);
			for (PlayerEntity p : LemopeBossMMO.joueurs(e, rayon + 4))
				if (proche(p, x, z, rayon)) {
					p.attackEntityFrom(DamageSource.causeMobDamage(e), degats);
					repousser(e, p, 1.2, 0.6);
					if (plus != null)
						plus.accept(p);
				}
		});
		return 85;
	}

	/** Ruee en ligne droite : la ligne est annoncee pendant une seconde. mur : s'il percute un mur, il est sonne trois secondes. */
	static int ruee(LivingEntity e, LivingEntity c, ServerWorld sw, String titre, String texte, float degats, IParticleData marque, boolean mur) {
		preparer(e, sw, "charge", 20, titre, texte, "entity.ravager.roar", 1.0F);
		double a = angle(e, c), vx = Math.cos(a), vz = Math.sin(a), x = e.getPosX(), y = e.getPosY(), z = e.getPosZ();
		double demi = e.getWidth() / 2 + 0.6;
		float lacet = (float) MathHelper.wrapDegrees(Math.toDegrees(a) - 90);
		for (int t = 0; t < 20; t += 4)
			LemopeBossMMO.plus_tard(t, () -> {
				for (double d = 2; d <= 18; d += 1.2)
					for (int s = -1; s <= 1; s += 2)
						sw.spawnParticle(marque, x + vx * d - vz * s * demi, y + 0.1, z + vz * d + vx * s * demi, 1, 0, 0, 0, 0);
			});
		Set<UUID> touches = new HashSet<>();
		boolean[] fini = {false};
		for (int t = 20; t < 36; t++)
			LemopeBossMMO.plus_tard(t, () -> {
				if (fini[0] || !e.isAlive())
					return;
				e.rotationYaw = e.renderYawOffset = e.rotationYawHead = lacet;
				Vector3d avant = e.getPositionVec();
				e.move(MoverType.SELF, new Vector3d(vx * 1.15, -0.3, vz * 1.15));
				sw.spawnParticle(ParticleTypes.CLOUD, e.getPosX(), e.getPosY() + 0.2, e.getPosZ(), 3, 0.8, 0.1, 0.8, 0.02);
				for (PlayerEntity p : LemopeBossMMO.joueurs(e, demi + 2))
					if (p.getBoundingBox().intersects(e.getBoundingBox().grow(0.7)) && touches.add(p.getUniqueID())) {
						p.attackEntityFrom(DamageSource.causeMobDamage(e), degats);
						lancer(p, vx * 1.6, 0.7, vz * 1.6);
					}
				if (e.getPositionVec().squareDistanceTo(avant) < 0.2) { // un mur
					fini[0] = true;
					fracas(sw, e.getPosX() + vx * demi, e.getPosY() + 1, e.getPosZ() + vz * demi, ParticleTypes.POOF);
					if (mur) {
						LemopeBossMMO.immobiliser(e, 60);
						e.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 60, 3, false, false));
						LemopeBossMMO.notifAutour(e, 32, titre, "§aIl est sonné : frappe !");
						sw.spawnParticle(ParticleTypes.CRIT, e.getPosX(), e.getPosY() + e.getHeight() + 0.4, e.getPosZ(), 30, 0.8, 0.2, 0.8, 0.1);
					}
				}
			});
		return mur ? 105 : 85;
	}

	/** Des renforts surgissent autour, et visent aussitot la meme cible (max en vie autour du boss). */
	static void renforts(LivingEntity e, LivingEntity c, ServerWorld sw, String id, int nombre, int max) {
		EntityType<?> type = EntityType.byKey(id).orElse(null);
		if (type == null)
			return;
		int place = max - LemopeBossMMO.compter(e, type, 32);
		for (int i = 0; i < Math.min(nombre, place); i++) {
			double b = e.getRNG().nextDouble() * Math.PI * 2, x = e.getPosX() + Math.cos(b) * 4, z = e.getPosZ() + Math.sin(b) * 4, y = e.getPosY();
			LemopeBossMMO.cercle(sw, ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 1);
			LemopeBossMMO.plus_tard(20, () -> {
				Entity m = e.isAlive() ? type.create(sw) : null;
				if (m == null)
					return;
				m.setLocationAndAngles(x, y, z, e.rotationYaw, 0);
				if (m instanceof LouplicornEntity.CustomEntity)
					m.getPersistentData().putBoolean(LouplicornEntity.CustomEntity.DE_FENRIR, true);
				sw.addEntity(m);
				sw.spawnParticle(ParticleTypes.CLOUD, x, y + 0.5, z, 12, 0.4, 0.5, 0.4, 0.02);
				if (m instanceof MobEntity && c.isAlive())
					((MobEntity) m).setAttackTarget(c);
			});
		}
	}
}
