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
 * en ecrasant le sol. Au sol, il charge cornes baissees (assomme s'il percute un mur), se cabre pour
 * fendre le sol jusqu'au joueur, et peut le happer pour l'emporter. En vol, il passe aussi en rase-mottes,
 * griffes en avant. A mi-vie, tout va plus vite et frappe plus fort.
 */
public class DragonBossIA {
	private enum Etat {
		SOL, DECOLLE, VOL, PIQUE_MONTE, PIQUE_DESCEND, NUAGES, ATTERRIT, SAISIE, CHARGE, ETOURDI, ECRASE, RASE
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
	/** Charge cornes en avant : direction fixee au depart. */
	private Vector3d chargeDir = Vector3d.ZERO;
	/** Fissure qui court dans le sol apres l'ecrasement. */
	private int fissureT;
	private Vector3d fissureOrig = Vector3d.ZERO, fissureDir = Vector3d.ZERO;
	private final java.util.Set<Integer> fissureTouches = new java.util.HashSet<>();
	/** Passage en rase-mottes : deja passe sur le joueur ? deja frappe ? */
	private boolean rasePasse, raseTouche;
	private Vector3d raseDir = Vector3d.ZERO;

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

	/** Assomme apres une charge contre un mur : il prend 50 % de degats en plus. */
	public float multiplicateurDegats() {
		return etat == Etat.ETOURDI ? 1.5F : 1.0F;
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

	/** Cloue au sol par les chaines de l'arc d'os : il lache tout et reste assomme, comme apres une charge contre un mur. */
	public void clouer() {
		lacher();
		d.setVol(false);
		d.setInvisible(false);
		d.setAction(CustomEntity.RIEN);
		actionT = souffleT = coupPrevu = 0;
		changer(Etat.ETOURDI);
		LemopeBossMMO.notifAutour(d, 48, TITRE, "§aLes chaînes d'os le clouent au sol ! Frappe-le !");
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
		if (fissureT > 0)
			fissure(sw);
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
			case CHARGE :
				charge(sw, c);
				break;
			case ETOURDI :
				etourdi(sw);
				break;
			case ECRASE :
				ecrase(sw, c);
				break;
			case RASE :
				rase(sw, c);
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
			int r = d.getRNG().nextInt(12);
			if (dist <= portee + 1 && !derriere && c instanceof PlayerEntity && r == 0) {
				// il happe le joueur dans ses griffes et l'emporte dans les airs
				attraper(sw, c);
				return;
			} else if (dist <= portee + 3 && !derriere && r < 3) {
				LemopeBossMMO.notifAutour(d, 40, TITRE, "§dIl se cabre... le sol va se fendre !");
				changer(Etat.ECRASE);
				return;
			} else if (dist <= portee + 1) {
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
			} else if (dist < 22) {
				if (r < 4) {
					lancerSouffle(sw, c, 40);
					recharge = phase2() ? 60 : 80;
				} else if (r < 7 && dist > portee + 3) {
					LemopeBossMMO.notifAutour(d, 40, TITRE, "§dIl baisse ses cornes et gratte le sol... ÉCARTE-TOI !");
					changer(Etat.CHARGE);
					return;
				} else if (r < 9 && dist < 16) {
					LemopeBossMMO.notifAutour(d, 40, TITRE, "§dIl se cabre... le sol va se fendre !");
					changer(Etat.ECRASE);
					return;
				} else {
					recharge = 20;
				}
			}
		}
		if ((t > (phase2() ? 280 : 380) || dist > 28 || c.getPosY() - d.getPosY() > 6 || bloque >= 2) && actionT <= 0 && souffleT <= 0) {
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
			if (r < 3) {
				lancerSouffle(sw, c, 45);
				recharge = phase2() ? 70 : 90;
			} else if (r < 6) {
				LemopeBossMMO.notifAutour(d, 48, TITRE, "§dIl fond sur toi en rase-mottes !");
				rasePasse = false;
				raseTouche = false;
				point = c.getPositionVec().add(0, 1.5, 0);
				Vector3d h = point.subtract(d.getPositionVec());
				raseDir = new Vector3d(h.x, 0, h.z).lengthSquared() < 0.01 ? devant() : new Vector3d(h.x, 0, h.z).normalize();
				action(CustomEntity.PIQUE, 200);
				sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_PHANTOM_SWOOP, SoundCategory.HOSTILE, 4F, 0.6F);
				changer(Etat.RASE);
			} else if (r < 9 || dejaCache) {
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
		if (volDuree > (phase2() ? 280 : 220) && souffleT <= 0) {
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
			attraper(sw, c);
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

	/** Il attrape le joueur dans ses griffes (en pique, en rase-mottes ou au sol) et l'emporte. */
	private void attraper(ServerWorld sw, LivingEntity c) {
		saisi = c;
		degatsSaisie = 0;
		action(CustomEntity.SAISIT, 200);
		LemopeBossMMO.notifAutour(d, 48, TITRE, "§cIl t'attrape dans ses griffes ! Frappe-le pour qu'il te lâche !");
		sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.HOSTILE, 4F, 1.2F);
		sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_ENDER_DRAGON_FLAP, SoundCategory.HOSTILE, 4F, 0.6F);
		changer(Etat.SAISIE);
	}

	// ------------------------------------------------------------------ charge cornes en avant
	private void charge(ServerWorld sw, LivingEntity c) {
		int prep = phase2() ? 16 : 22;
		d.getNavigator().clearPath();
		if (t <= prep) {
			// il gratte le sol et souffle des ames par les naseaux
			regarder(c);
			d.setMotion(0, d.getMotion().y, 0);
			if (t == 1) {
				action(CustomEntity.RUGIT, 20);
				sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 4F, 0.5F);
			}
			if (t % 5 == 0) {
				sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_RAVAGER_STEP, SoundCategory.HOSTILE, 3F, 0.5F);
				Vector3d b = bouche();
				sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, b.x, b.y - 1, b.z, 8, 0.4, 0.2, 0.4, 0.03);
				sw.spawnParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, d.getPosX(), d.getPosY() + 0.3, d.getPosZ(), 4, 3, 0.1, 3, 0.01);
			}
			if (t == prep) {
				Vector3d v = c.getPositionVec().subtract(d.getPositionVec());
				chargeDir = new Vector3d(v.x, 0, v.z).lengthSquared() < 0.01 ? devant() : new Vector3d(v.x, 0, v.z).normalize();
				action(CustomEntity.CORNES, 60);
				sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.HOSTILE, 4F, 0.8F);
			}
			return;
		}
		double v = phase2() ? 0.95 : 0.75;
		d.setMotion(chargeDir.x * v, d.getMotion().y, chargeDir.z * v);
		tourner(chargeDir);
		if (t % 4 == 0)
			sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_RAVAGER_STEP, SoundCategory.HOSTILE, 3F, 0.6F);
		sw.spawnParticle(ParticleTypes.CLOUD, d.getPosX(), d.getPosY() + 0.2, d.getPosZ(), 3, 3, 0.1, 3, 0.02);
		// les cornes : tout ce qui est devant est embroche et projete
		Vector3d cornes = d.getPositionVec().add(chargeDir.scale(d.getWidth() / 2 + 1.5)).add(0, 2, 0);
		boolean touche = false;
		for (LivingEntity e : autour(cornes, 3.5)) {
			if (e.attackEntityFrom(DamageSource.causeMobDamage(d), phase2() ? 24 : 18)) {
				e.setMotion(chargeDir.x * 2.2, 1.0, chargeDir.z * 2.2);
				e.velocityChanged = true;
				sw.spawnParticle(ParticleTypes.CRIT, e.getPosX(), e.getPosYHeight(0.6), e.getPosZ(), 25, 0.5, 0.5, 0.5, 0.3);
				touche = true;
			}
		}
		if (touche) {
			sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK, SoundCategory.HOSTILE, 4F, 0.5F);
			finCharge(sw);
		} else if (d.collidedHorizontally && t > prep + 3) {
			// il s'ecrase contre un mur : assomme, c'est le moment de frapper
			sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE, 3F, 0.7F);
			sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_RAVAGER_STUNNED, SoundCategory.HOSTILE, 4F, 0.5F);
			sw.spawnParticle(ParticleTypes.EXPLOSION, cornes.x, cornes.y, cornes.z, 3, 1, 1, 1, 0);
			LemopeBossMMO.notifAutour(d, 40, TITRE, "§aIl s'écrase contre la paroi ! Il est assommé, frappe-le !");
			d.setMotion(-chargeDir.x * 0.4, 0.2, -chargeDir.z * 0.4);
			d.setAction(CustomEntity.RIEN);
			actionT = 0;
			changer(Etat.ETOURDI);
		} else if (t > prep + 40) {
			finCharge(sw);
		}
	}

	private void finCharge(ServerWorld sw) {
		d.setMotion(d.getMotion().scale(0.2));
		action(CustomEntity.RUGIT, 32);
		recharge = phase2() ? 30 : 45;
		changer(Etat.SOL);
	}

	private void etourdi(ServerWorld sw) {
		d.getNavigator().clearPath();
		d.setMotion(d.getMotion().x * 0.5, d.getMotion().y, d.getMotion().z * 0.5);
		Vector3d tete = bouche();
		double a = t * 0.3;
		for (int i = 0; i < 3; i++) {
			double b = a + i * 2.094;
			sw.spawnParticle(ParticleTypes.ENCHANTED_HIT, tete.x + Math.cos(b) * 1.5, tete.y + 1, tete.z + Math.sin(b) * 1.5, 1, 0, 0, 0, 0);
		}
		if (t > (phase2() ? 40 : 60)) {
			action(CustomEntity.RUGIT, 32);
			sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.HOSTILE, 4F, 0.6F);
			recharge = 20;
			changer(Etat.SOL);
		}
	}

	// ------------------------------------------------------------------ ecrasement : le sol se fend jusqu'au joueur
	private void ecrase(ServerWorld sw, LivingEntity c) {
		d.getNavigator().clearPath();
		d.setMotion(0, d.getMotion().y, 0);
		if (t == 1) {
			action(CustomEntity.ECRASE, 32);
			sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.HOSTILE, 4F, 0.5F);
			sw.playSound(null, d.getPosX(), d.getPosY(), d.getPosZ(), SoundEvents.ENTITY_ENDER_DRAGON_FLAP, SoundCategory.HOSTILE, 3F, 0.7F);
		}
		if (t < 14)
			regarder(c);
		if (t == 16) {
			Vector3d pattes = d.getPositionVec().add(devant().scale(d.getWidth() / 2 + 1));
			impact(sw, pattes, phase2() ? 3 : 2, phase2() ? 16 : 12);
			Vector3d v = c.getPositionVec().subtract(pattes);
			fissureDir = new Vector3d(v.x, 0, v.z).lengthSquared() < 0.01 ? devant() : new Vector3d(v.x, 0, v.z).normalize();
			fissureOrig = pattes;
			fissureT = phase2() ? 20 : 16;
			fissureTouches.clear();
		}
		if (t > 32) {
			recharge = phase2() ? 30 : 45;
			changer(Etat.SOL);
		}
	}

	/** Chaque tick, la fissure avance d'un bloc : le sol eclate et projette ce qui se trouve dessus. */
	private void fissure(ServerWorld sw) {
		int total = phase2() ? 20 : 16;
		int i = total - fissureT + 2;
		fissureT--;
		Vector3d p = fissureOrig.add(fissureDir.scale(i * 1.2));
		BlockPos sol = solSous(sw, new BlockPos(p.x, fissureOrig.y - 0.5, p.z));
		if (sol == null) {
			fissureT = 0;
			return;
		}
		boolean casser = ForgeEventFactory.getMobGriefingEvent(sw, d);
		Vector3d cote = new Vector3d(-fissureDir.z, 0, fissureDir.x);
		for (int k = -1; k <= 1; k++) {
			BlockPos bp = new BlockPos(p.x + cote.x * k, sol.getY(), p.z + cote.z * k);
			BlockState bs = sw.getBlockState(bp);
			if (bs.isAir())
				continue;
			sw.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, bs), bp.getX() + 0.5, bp.getY() + 1.2, bp.getZ() + 0.5, 12, 0.3, 0.6, 0.3,
					0.5);
			if (casser && cassable(sw, bp, bs, 20))
				sw.removeBlock(bp, false);
		}
		sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, p.x, sol.getY() + 1.2, p.z, 6, 0.4, 0.4, 0.4, 0.05);
		if (i % 3 == 0)
			sw.playSound(null, p.x, sol.getY() + 1, p.z, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE, 1.5F, 0.6F);
		else
			sw.playSound(null, p.x, sol.getY() + 1, p.z, SoundEvents.BLOCK_STONE_BREAK, SoundCategory.HOSTILE, 2F, 0.5F);
		Vector3d centre = new Vector3d(p.x, sol.getY() + 1, p.z);
		for (LivingEntity e : autour(centre, 2.2)) {
			if (Math.abs(e.getPosY() - centre.y) > 2.5 || !fissureTouches.add(e.getEntityId()))
				continue;
			if (e.attackEntityFrom(DamageSource.causeMobDamage(d), phase2() ? 13 : 10)) {
				e.setMotion(e.getMotion().x, 1.0, e.getMotion().z);
				e.velocityChanged = true;
			}
		}
	}

	/** Le bloc de surface sous ce point (cherche un peu au-dessus et en dessous). */
	private BlockPos solSous(ServerWorld sw, BlockPos b) {
		for (int k = 0; k < 4 && sw.isAirBlock(b); k++)
			b = b.down();
		for (int k = 0; k < 4 && !sw.isAirBlock(b.up()); k++)
			b = b.up();
		return sw.isAirBlock(b) || !sw.isAirBlock(b.up()) ? null : b;
	}

	private static boolean cassable(ServerWorld sw, BlockPos bp, BlockState bs, float durMax) {
		if (bs.isAir() || !bs.getFluidState().isEmpty() || bs.hasTileEntity())
			return false;
		float dur = bs.getBlockHardness(sw, bp);
		return dur >= 0 && dur <= durMax;
	}

	// ------------------------------------------------------------------ passage en rase-mottes
	private void rase(ServerWorld sw, LivingEntity c) {
		if (!rasePasse) {
			// il plonge en biais vers le joueur, griffes en avant
			Vector3d vers = point.subtract(d.getPositionVec());
			d.setMotion(vers.normalize().scale(phase2() ? 1.7 : 1.4));
			tourner(vers);
			d.fallDistance = 0;
			sw.spawnParticle(ParticleTypes.LARGE_SMOKE, d.getPosX(), d.getPosY() + 2, d.getPosZ(), 2, 1, 1, 1, 0.01);
			Vector3d griffes = d.getPositionVec().add(0, 0.5, 0);
			if (!raseTouche) {
				for (LivingEntity e : autour(griffes, 5)) {
					if (e == c && c instanceof PlayerEntity && saisi == null && d.getRNG().nextInt(3) == 0) {
						attraper(sw, c);
						return;
					}
					if (e.attackEntityFrom(DamageSource.causeMobDamage(d), phase2() ? 18 : 14)) {
						raseTouche = true;
						e.setMotion(raseDir.x * 1.4, 0.6, raseDir.z * 1.4);
						e.velocityChanged = true;
						sw.spawnParticle(ParticleTypes.SWEEP_ATTACK, e.getPosX(), e.getPosYHeight(0.5), e.getPosZ(), 3, 0.4, 0.4, 0.4, 0);
						sw.playSound(null, e.getPosX(), e.getPosY(), e.getPosZ(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.HOSTILE, 3F,
								0.5F);
					}
				}
			}
			// arrive au point, sous le point, ou touche le sol : il remonte
			if (vers.lengthSquared() < 4 || vers.dotProduct(raseDir) < 0 || d.collidedVertically || d.collidedHorizontally || t > 60) {
				rasePasse = true;
				d.setAction(CustomEntity.RIEN);
				actionT = 0;
				t = 0;
			}
			return;
		}
		// il file droit devant en reprenant de la hauteur
		voler(point.add(raseDir.scale(24)).add(0, 12, 0), phase2() ? 1.4 : 1.2);
		if (t > 45) {
			recharge = phase2() ? 30 : 45;
			changer(Etat.VOL);
		}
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
					if (!cassable(sw, bp, bs, 20))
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
