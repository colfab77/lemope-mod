package net.mcreator.lemopemod;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.projectile.EvokerFangsEntity;
import net.minecraft.entity.projectile.DragonFireballEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;

import java.util.List;

import net.mcreator.lemopemod.exsangue.SeigneurEntity;
import net.mcreator.lemopemod.exsangue.ExsangueEntity;
import net.mcreator.lemopemod.bestiaire.BeteBossEntity;

/**
 * Attaques speciales des gros boss : chaque boss a ses propres coups, avec visuels et sons.
 * Les attaques reviennent plus vite en deuxieme phase (mi-vie).
 */
@Mod.EventBusSubscriber
public class LemopeBossAttaques {
	private static final String PROCHAINE = "lemope_attaque_suivante";
	private static final String CHARGE = "lemope_charge_fin";

	@SubscribeEvent
	public static void onTick(LivingEvent.LivingUpdateEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote || !(e instanceof MobEntity) || !(e.world instanceof ServerWorld))
			return;
		ResourceLocation id = e.getType().getRegistryName();
		if (id == null || !"lemopemodv2".equals(id.getNamespace()))
			return;
		String nom = id.getPath();
		// le dragon a son propre combat : dragon/DragonBossIA
		if (!estBoss(nom) || !e.isAlive())
			return;
		// le golem ancien encore endormi en rocher ne vise personne
		if (e instanceof BeteBossEntity && !((BeteBossEntity) e).pretAuCombat())
			return;
		// un veilleur endormi ou en vol, une pleureuse en plein rituel
		if (e instanceof ExsangueEntity && !((ExsangueEntity) e).pretAuCombat())
			return;
		LivingEntity cible = ((MobEntity) e).getAttackTarget();
		ServerWorld sw = (ServerWorld) e.world;
		if (cible == null && e.ticksExisted % 20 == 0 && !(e instanceof SeigneurEntity)) {
			// certains anciens boss ne prennent jamais de cible : on leur donne le joueur le plus proche
			PlayerEntity proche = sw.getClosestPlayer(e, 16);
			if (proche != null && !proche.isCreative() && !proche.isSpectator()) {
				((MobEntity) e).setAttackTarget(proche);
				cible = ((MobEntity) e).getAttackTarget(); // une bete retenue par son seigneur n'en prend pas
			}
		}
		long t = sw.getGameTime();
		// fin d'une charge en cours (Chevalier, T-Rex)
		if (e.getPersistentData().getLong(CHARGE) > t && cible != null && e.getDistance(cible) < 3.0F) {
			e.getPersistentData().putLong(CHARGE, 0);
			cible.attackEntityFrom(DamageSource.causeMobDamage(e), nom.equals("trexsquelettique") ? 14 : 10);
			pousser(e, cible, 1.6, 0.5);
			son(e, "entity.player.attack.knockback", 2.0F, 0.6F);
			sw.spawnParticle(ParticleTypes.SWEEP_ATTACK, cible.getPosX(), cible.getPosY() + 1, cible.getPosZ(), 3, 0.3, 0.3, 0.3, 0);
		}
		if (cible == null || !cible.isAlive() || e.getDistance(cible) > 24)
			return;
		long prochaine = e.getPersistentData().getLong(PROCHAINE);
		if (prochaine == 0) {
			e.getPersistentData().putLong(PROCHAINE, t + 60);
			return;
		}
		if (t < prochaine)
			return;
		boolean phase2 = e.getPersistentData().getBoolean("lemope_boss_phase2");
		int delai = attaque(nom, e, cible, sw, phase2);
		e.getPersistentData().putLong(PROCHAINE, t + (phase2 ? delai * 3 / 5 : delai));
	}

	private static boolean estBoss(String nom) {
		switch (nom) {
			case "magesqueletique" :
			case "chevalierboss" :
			case "geantsquelette" :
			case "trexsquelettique" :
			case "reinedessquelettes" :
			case "empereurdessquelettes" :
			case "grandyeti" :
			case "fenrir" :
			case "decharne" :
			case "taureau_celeste" :
			case "golem_ancien" :
			case "matriarche" :
			case "exsangue_veilleur" :
			case "exsangue_pleureuse" :
			case "seigneur_maitre" :
			case "seigneur_duc" :
			case "seigneur_comte" :
			case "seigneur_vicomte" :
			case "seigneur_marquise" :
			case "exsangue_premier_ne" :
				return true;
			default :
				return false;
		}
	}

	/** Lance l'attaque du boss et renvoie le delai (en ticks) avant la suivante. */
	private static int attaque(String nom, LivingEntity e, LivingEntity cible, ServerWorld sw, boolean phase2) {
		int choix = e.getRNG().nextInt(2);
		switch (nom) {
			case "magesqueletique" :
				if (choix == 0) {
					teleportDerriere(e, cible, sw);
				} else {
					crane(e, cible, sw, 0);
					if (phase2) {
						crane(e, cible, sw, 0.3);
						crane(e, cible, sw, -0.3);
					}
				}
				return 80;
			case "chevalierboss" :
				int coup = net.mcreator.lemopemod.chevalier.CombatMaudit.attaque(e, cible, sw, phase2);
				if (coup > 0)
					return coup;
				sw.setEntityState(e, net.mcreator.lemopemod.chevalier.AnimChevalier.CHARGE);
				charge(e, cible, sw, 1.4, "entity.wither_skeleton.ambient");
				return 100;
			case "geantsquelette" :
				return LemopeBossMMO.geant(e, cible, sw, phase2);
			case "trexsquelettique" :
				// la charge, le contournement et le flair sont geres par LemopeTrexIA ; ici, seulement le rugissement
				LemopeBossMMO.jouer(e, "roar");
				rugissement(e, sw, 12);
				return 240;
			case "dragonsquelette" :
				if (e.getRNG().nextInt(4) == 0) {
					souffle(e, cible, sw);
					return 80;
				}
				return LemopeBossMMO.dragon(e, cible, sw, phase2);
			case "reinedessquelettes" :
				return LemopeBossMMO.reine(e, cible, sw, phase2);
			case "grandyeti" :
				return LemopeBossYeti.attaque(e, cible, sw, phase2);
			case "fenrir" :
			case "decharne" :
			case "taureau_celeste" :
			case "golem_ancien" :
			case "matriarche" :
				return LemopeBossBestiaire.attaque(nom, e, cible, sw, phase2);
			case "exsangue_veilleur" :
			case "exsangue_pleureuse" :
			case "exsangue_premier_ne" :
				return LemopeBossExsangues.attaque(nom, e, cible, sw, phase2);
			case "seigneur_maitre" :
			case "seigneur_duc" :
			case "seigneur_comte" :
			case "seigneur_vicomte" :
			case "seigneur_marquise" :
				return LemopeBossSeigneurs.attaque(nom, e, cible, sw, phase2);
			case "empereurdessquelettes" :
				if (phase2 && e.getRNG().nextInt(5) == 0) {
					pluieDeCranes(e, cible, sw, 4);
					return 100;
				}
				return LemopeBossMMO.empereur(e, cible, sw, phase2);
			default :
				return 200;
		}
	}

	// ---- les attaques ----

	/** Mage : disparait dans un nuage violet et reapparait dans le dos du joueur. */
	private static void teleportDerriere(LivingEntity e, LivingEntity cible, ServerWorld sw) {
		nuage(sw, ParticleTypes.PORTAL, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 60, 0.5);
		son(e, "entity.enderman.teleport", 1.5F, 0.7F);
		Vector3d dos = cible.getLookVec().scale(-3);
		double x = cible.getPosX() + dos.x, z = cible.getPosZ() + dos.z;
		e.setPositionAndUpdate(x, cible.getPosY(), z);
		nuage(sw, ParticleTypes.WITCH, x, cible.getPosY() + 1, z, 40, 0.5);
		son(e, "entity.illusioner.cast_spell", 1.5F, 0.8F);
	}

	/** Mage et Empereur : crane de wither tire vers le joueur. */
	private static void crane(LivingEntity e, LivingEntity cible, ServerWorld sw, double decalage) {
		double dx = cible.getPosX() - e.getPosX() + decalage * 4, dy = cible.getPosYHeight(0.5) - e.getPosYHeight(0.8),
				dz = cible.getPosZ() - e.getPosZ() - decalage * 4;
		WitherSkullEntity crane = new WitherSkullEntity(sw, e, dx, dy, dz);
		crane.setPosition(e.getPosX(), e.getPosYHeight(0.8), e.getPosZ());
		sw.addEntity(crane);
		son(e, "entity.wither.shoot", 1.2F, 1.2F);
		nuage(sw, ParticleTypes.SOUL_FIRE_FLAME, e.getPosX(), e.getPosYHeight(0.8), e.getPosZ(), 15, 0.3);
	}

	/** Chevalier et T-Rex : charge en ligne droite, gros coup si le joueur est touche. */
	private static void charge(LivingEntity e, LivingEntity cible, ServerWorld sw, double force, String cri) {
		Vector3d dir = new Vector3d(cible.getPosX() - e.getPosX(), 0, cible.getPosZ() - e.getPosZ()).normalize();
		e.setMotion(dir.x * force, 0.25, dir.z * force);
		e.velocityChanged = true;
		e.getPersistentData().putLong(CHARGE, sw.getGameTime() + 20);
		son(e, cri, 2.5F, 0.7F);
		nuage(sw, ParticleTypes.CLOUD, e.getPosX(), e.getPosY() + 0.2, e.getPosZ(), 25, 0.6);
	}

	/** Geant d'Os : frappe le sol, anneau de poussiere qui projette les joueurs en l'air. */
	private static void ondeDeChoc(LivingEntity e, ServerWorld sw, double rayon, float degats) {
		son(e, "entity.generic.explode", 2.5F, 0.5F);
		son(e, "entity.ravager.stunned", 2.0F, 0.6F);
		for (double r = 1; r <= rayon; r += 1.5)
			anneau(sw, ParticleTypes.CLOUD, e.getPosX(), e.getPosY() + 0.2, e.getPosZ(), r, (int) (r * 4));
		anneau(sw, ParticleTypes.EXPLOSION, e.getPosX(), e.getPosY() + 0.3, e.getPosZ(), 2, 8);
		for (PlayerEntity p : joueurs(e, rayon)) {
			if (!p.isOnGround())
				continue; // on peut esquiver en sautant
			p.attackEntityFrom(DamageSource.causeMobDamage(e), degats);
			pousser(e, p, 1.2, 0.9);
		}
	}

	/** T-Rex : rugissement qui ralentit et affaiblit les joueurs proches. */
	private static void rugissement(LivingEntity e, ServerWorld sw, double rayon) {
		son(e, "entity.ravager.roar", 3.0F, 0.6F);
		for (double r = 1; r <= rayon; r += 2)
			anneau(sw, ParticleTypes.SNEEZE, e.getPosX(), e.getPosYHeight(0.7), e.getPosZ(), r, (int) (r * 3));
		for (PlayerEntity p : joueurs(e, rayon)) {
			p.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 2));
			p.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 100, 0));
			pousser(e, p, 0.8, 0.2);
		}
	}

	/** Dragon : boule de souffle du dragon qui laisse un nuage toxique. */
	private static void souffle(LivingEntity e, LivingEntity cible, ServerWorld sw) {
		double dx = cible.getPosX() - e.getPosX(), dy = cible.getPosY() - e.getPosYHeight(0.7), dz = cible.getPosZ() - e.getPosZ();
		DragonFireballEntity boule = new DragonFireballEntity(sw, e, dx, dy, dz);
		boule.setPosition(e.getPosX(), e.getPosYHeight(0.7), e.getPosZ());
		sw.addEntity(boule);
		son(e, "entity.ender_dragon.shoot", 3.0F, 0.8F);
		nuage(sw, ParticleTypes.DRAGON_BREATH, e.getPosX(), e.getPosYHeight(0.7), e.getPosZ(), 40, 0.8);
	}

	/** Reine : ligne de crocs qui jaillissent du sol jusqu'au joueur. */
	private static void crocsEnLigne(LivingEntity e, LivingEntity cible, ServerWorld sw) {
		son(e, "entity.evoker.prepare_attack", 2.0F, 0.8F);
		double dx = cible.getPosX() - e.getPosX(), dz = cible.getPosZ() - e.getPosZ();
		float angle = (float) MathHelper.atan2(dz, dx);
		for (int i = 1; i <= 14; i++) {
			double x = e.getPosX() + MathHelper.cos(angle) * i * 1.2, z = e.getPosZ() + MathHelper.sin(angle) * i * 1.2;
			sw.addEntity(new EvokerFangsEntity(sw, x, cible.getPosY(), z, angle, i, e));
		}
	}

	/** Reine : double cercle de crocs autour d'elle. */
	private static void cercleDeCrocs(LivingEntity e, ServerWorld sw) {
		son(e, "entity.evoker.cast_spell", 2.0F, 0.7F);
		for (int i = 0; i < 8; i++) {
			float a = (float) (i * Math.PI / 4);
			sw.addEntity(new EvokerFangsEntity(sw, e.getPosX() + MathHelper.cos(a) * 2, e.getPosY(), e.getPosZ() + MathHelper.sin(a) * 2, a, 0, e));
		}
		for (int i = 0; i < 12; i++) {
			float a = (float) (i * Math.PI / 6 + 0.3);
			sw.addEntity(new EvokerFangsEntity(sw, e.getPosX() + MathHelper.cos(a) * 4, e.getPosY(), e.getPosZ() + MathHelper.sin(a) * 4, a, 6, e));
		}
		anneau(sw, ParticleTypes.SOUL, e.getPosX(), e.getPosY() + 0.3, e.getPosZ(), 3, 30);
	}

	/** Empereur : pluie de cranes qui tombent du ciel autour du joueur. */
	private static void pluieDeCranes(LivingEntity e, LivingEntity cible, ServerWorld sw, int nombre) {
		son(e, "entity.wither.ambient", 3.0F, 0.5F);
		for (int i = 0; i < nombre; i++) {
			double x = cible.getPosX() + (e.getRNG().nextDouble() - 0.5) * 8;
			double z = cible.getPosZ() + (e.getRNG().nextDouble() - 0.5) * 8;
			double y = cible.getPosY() + 12 + e.getRNG().nextInt(4);
			WitherSkullEntity crane = new WitherSkullEntity(sw, e, 0, -1, 0);
			crane.setPosition(x, y, z);
			sw.addEntity(crane);
			nuage(sw, ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 10, 0.3);
		}
	}

	/** Empereur : jugement des ames sous les pieds du joueur (plus d'eclair : trop de lag). */
	private static void jugement(LivingEntity e, LivingEntity cible, ServerWorld sw, boolean phase2) {
		son(e, "item.trident.thunder", 3.0F, 0.8F);
		nuage(sw, ParticleTypes.ENCHANTED_HIT, cible.getPosX(), cible.getPosY() + 1, cible.getPosZ(), 40, 0.6);
		sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, cible.getPosX(), cible.getPosY() + 0.1, cible.getPosZ(), 20, 0.8, 0.05, 0.8, 0.02);
		cible.attackEntityFrom(DamageSource.causeMobDamage(e), phase2 ? 12 : 8);
		cible.addPotionEffect(new EffectInstance(Effects.WITHER, 80, 1));
	}

	// ---- outils ----

	private static List<PlayerEntity> joueurs(LivingEntity e, double rayon) {
		return e.world.getEntitiesWithinAABB(PlayerEntity.class, e.getBoundingBox().grow(rayon),
				p -> !p.isSpectator() && !p.isCreative() && p.getDistance(e) <= rayon);
	}

	private static void pousser(LivingEntity source, LivingEntity cible, double force, double haut) {
		Vector3d dir = new Vector3d(cible.getPosX() - source.getPosX(), 0, cible.getPosZ() - source.getPosZ());
		if (dir.lengthSquared() < 0.01)
			dir = new Vector3d(1, 0, 0);
		dir = dir.normalize();
		cible.addVelocity(dir.x * force, haut, dir.z * force);
		cible.velocityChanged = true;
	}

	private static void son(LivingEntity e, String nom, float volume, float hauteur) {
		SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(nom));
		if (s != null)
			e.world.playSound(null, e.getPosX(), e.getPosY(), e.getPosZ(), s, SoundCategory.HOSTILE, volume, hauteur);
	}

	private static void nuage(ServerWorld sw, IParticleData p, double x, double y, double z, int nombre, double taille) {
		sw.spawnParticle(p, x, y, z, nombre, taille, taille, taille, 0.02);
	}

	private static void anneau(ServerWorld sw, IParticleData p, double x, double y, double z, double r, int nombre) {
		for (int i = 0; i < nombre; i++) {
			double a = 2 * Math.PI * i / nombre;
			sw.spawnParticle(p, x + Math.cos(a) * r, y, z + Math.sin(a) * r, 1, 0, 0.05, 0, 0.01);
		}
	}
}
