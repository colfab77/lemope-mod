package net.mcreator.lemopemod;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.projectile.EvokerFangsEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;

import net.mcreator.lemopemod.exsangue.ExsangueEntity;

import static net.mcreator.lemopemod.LemopeBossExsangues.*;
import static net.mcreator.lemopemod.LemopeBossBestiaire.*;

/**
 * Attaques annoncees des seigneurs vampires (exsangue/SeigneurEntity).
 * Les temps d'impact (en ticks) suivent outils/exsangues/anim_seigneurs.py.
 */
public class LemopeBossSeigneurs {
	private static final String COUPS = "lemope_seigneur_coups", VEILLEUR = "lemopemodv2:exsangue_veilleur";
	private static final RedstoneParticleData PESTE = new RedstoneParticleData(0.45F, 0.6F, 0.12F, 1.8F), CHARME = new RedstoneParticleData(1F, 0.25F, 0.5F, 1.6F);

	/** Lance une attaque et renvoie le delai (en ticks) avant la suivante. */
	public static int attaque(String nom, LivingEntity e, LivingEntity cible, ServerWorld sw, boolean phase2) {
		int nb = e.getPersistentData().getInt(COUPS) + 1;
		e.getPersistentData().putInt(COUPS, nb);
		double dist = e.getDistance(cible);
		int r = e.getRNG().nextInt(100);
		switch (nom) {
			case "seigneur_vicomte" :
				return vicomte(e, cible, sw, dist, r);
			case "seigneur_comte" :
				return comte(e, cible, sw, nb, dist, r);
			case "seigneur_duc" :
				return duc(e, cible, sw, nb, dist, r);
			case "seigneur_marquise" :
				return marquise(e, cible, sw, dist, r);
			default :
				return maitre(e, cible, sw, phase2, nb, dist, r);
		}
	}

	/** Il disparait et ressort dans le dos de sa cible, puis frappe autour de lui apres un court delai. */
	private static void dansLeDos(LivingEntity e, LivingEntity c, ServerWorld sw, int quand, int frappe, float degats, boolean aveugle) {
		LemopeBossMMO.plus_tard(quand, () -> {
			if (!e.isAlive() || !c.isAlive() || c.world != sw || e.getDistance(c) > 32)
				return;
			fumee(e, sw);
			float lacet = c.rotationYaw * ((float) Math.PI / 180F);
			e.attemptTeleport(c.getPosX() + MathHelper.sin(lacet) * 2, c.getPosY(), c.getPosZ() - MathHelper.cos(lacet) * 2, false);
			fumee(e, sw);
			LemopeBossMMO.son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.bat.takeoff", 1.6F, 0.6F);
			if (aveugle)
				for (PlayerEntity p : LemopeBossMMO.joueurs(e, 5))
					effet(p, Effects.BLINDNESS, 50, 0);
			LemopeBossMMO.plus_tard(frappe, () -> {
				if (!e.isAlive())
					return;
				double x = e.getPosX(), z = e.getPosZ();
				LemopeBossMMO.cercle(sw, SANG, x, e.getPosY(), z, 3.2);
				LemopeBossMMO.son(sw, x, e.getPosY(), z, "entity.player.attack.sweep", 2, 0.6F);
				for (PlayerEntity p : LemopeBossMMO.joueurs(e, 5))
					if (proche(p, x, z, 3.2)) {
						p.attackEntityFrom(DamageSource.causeMobDamage(e), degats);
						saigner(e, p, 4);
					}
			});
		});
	}

	private static void fumee(LivingEntity e, ServerWorld sw) {
		sw.spawnParticle(ParticleTypes.LARGE_SMOKE, e.getPosX(), e.getPosYHeight(0.5), e.getPosZ(), 30, 0.4, 0.8, 0.4, 0.02);
		sw.spawnParticle(SANG, e.getPosX(), e.getPosYHeight(0.5), e.getPosZ(), 14, 0.4, 0.8, 0.4, 0);
	}

	// ================================================================== le Vicomte : fente, moulinet, coup de chapeau
	private static int vicomte(LivingEntity e, LivingEntity c, ServerWorld sw, double dist, int r) {
		String t = "§4Le Vicomte";
		if (r < 40) {
			preparer(e, sw, "roar", 14, t, "§fCoup de chapeau : retourne-toi !", "entity.illusioner.prepare_mirror", 1.2F);
			dansLeDos(e, c, sw, 16, 12, 9, false);
			return 80;
		}
		if (dist > 5)
			return ruee(e, c, sw, t, "§fEn garde ! Écarte-toi de sa lame !", 10, SANG, true) - 10;
		return balayage(e, c, sw, "sweep", t, "§fMoulinet : recule !", 75, 4.8, 22, 9, SANG, p -> saigner(e, p, 3));
	}

	// ================================================================== le Comte : l'ombre, les griffes, la peste
	private static int comte(LivingEntity e, LivingEntity c, ServerWorld sw, int nb, double dist, int r) {
		String t = "§4Le Comte";
		if (nb % 3 == 0) {
			preparer(e, sw, "summon", 30, t, "§fLa peste : sors des cercles verts !", "entity.silverfish.ambient", 0.5F);
			for (PlayerEntity p : LemopeBossMMO.joueurs(e, 20))
				for (int i = 0; i < 3; i++)
					peste(e, sw, p.getPosX() + ecart(e, i, 7), p.getPosY(), p.getPosZ() + ecart(e, i, 7), 24 + i * 5);
			return 100;
		}
		if (dist > 5 || r < 35) {
			preparer(e, sw, "cast", 18, t, "§fIl s'enfonce dans son ombre... il sera derrière toi !", "entity.enderman.stare", 0.6F);
			dansLeDos(e, c, sw, 17, 14, 11, true);
			return 90;
		}
		return balayage(e, c, sw, "sweep", t, "§fSes longues griffes : passe dans son dos !", 80, 5, 22, 11, SANG, p -> saigner(e, p, 5));
	}

	/** Un nuage de peste, qui reste trois secondes. */
	private static void peste(LivingEntity e, ServerWorld sw, double x, double y, double z, int quand) {
		LemopeBossMMO.zoneAnnoncee(sw, x, y, z, 2.6, quand, PESTE, () -> {
			for (int k = 0; k < 60; k += 10)
				LemopeBossMMO.plus_tard(k, () -> {
					sw.spawnParticle(PESTE, x, y + 0.6, z, 24, 1.3, 0.4, 1.3, 0);
					if (!e.isAlive())
						return;
					for (PlayerEntity p : LemopeBossMMO.joueurs(e, 36))
						if (proche(p, x, z, 2.6) && Math.abs(p.getPosY() - y) < 3) {
							p.attackEntityFrom(DamageSource.causeIndirectMagicDamage(e, e), 3);
							effet(p, Effects.POISON, 80, 1);
							effet(p, Effects.HUNGER, 200, 1);
						}
				});
		});
	}

	// ================================================================== le Duc : les pals, la lance, l'ordre
	private static int duc(LivingEntity e, LivingEntity c, ServerWorld sw, int nb, double dist, int r) {
		String t = "§4Le Duc";
		if (nb % 5 == 0) {
			preparer(e, sw, "summon", 32, t, "§cIl appelle ses bêtes au combat !", "event.raid.horn", 0.7F);
			for (ExsangueEntity b : sw.getEntitiesWithinAABB(ExsangueEntity.class, e.getBoundingBox().grow(20))) {
				b.addPotionEffect(new EffectInstance(Effects.STRENGTH, 200, 0));
				b.addPotionEffect(new EffectInstance(Effects.SPEED, 200, 0));
			}
			renforts(e, c, sw, RAMPANT, 2, 4);
			return 90;
		}
		if (r < 40) {
			preparer(e, sw, "slam", 34, t, "§fLes pals jaillissent : quitte la ligne !", "entity.evoker.prepare_attack", 0.5F);
			pals(e, sw, angle(e, c), 13);
			return 90;
		}
		if (dist > 6)
			return ruee(e, c, sw, t, "§fIl charge, lance baissée : mets un mur entre vous !", 14, SANG, true);
		return balayage(e, c, sw, "sweep", t, "§fGrand coup de lance : recule !", 100, 6.2, 22, 13, SANG, p -> repousser(e, p, 1.3, 0.4));
	}

	/** Une ligne de crocs sort du sol, de lui vers sa cible. */
	private static void pals(LivingEntity e, ServerWorld sw, double a, float degats) {
		double x = e.getPosX(), y = e.getPosY(), z = e.getPosZ();
		for (int k = 0; k < 22; k += 4)
			LemopeBossMMO.plus_tard(k, () -> {
				for (double d = 1.5; d < 17; d += 0.8)
					sw.spawnParticle(SANG, x + Math.cos(a) * d, y + 0.15, z + Math.sin(a) * d, 1, 0.2, 0, 0.2, 0);
			});
		for (int i = 0; i < 12; i++) {
			double px = x + Math.cos(a) * (1.8 + i * 1.3), pz = z + Math.sin(a) * (1.8 + i * 1.3);
			LemopeBossMMO.plus_tard(23 + i, () -> {
				if (!e.isAlive())
					return;
				for (int s = -1; s <= 1; s += 2)
					sw.addEntity(new EvokerFangsEntity(sw, px - Math.sin(a) * 0.5 * s, y, pz + Math.cos(a) * 0.5 * s, (float) a, 0, e));
				sw.spawnParticle(GERBE, px, y + 0.5, pz, 8, 0.4, 0.5, 0.4, 0.05);
				for (PlayerEntity p : LemopeBossMMO.joueurs(e, 24))
					if (proche(p, px, pz, 1.3) && Math.abs(p.getPosY() - y) < 2 && p.hurtResistantTime <= 10) {
						p.attackEntityFrom(DamageSource.causeMobDamage(e), degats);
						lancer(p, 0, 0.75, 0);
					}
			});
		}
	}

	// ================================================================== la Marquise : le baiser, la valse, le charme
	private static int marquise(LivingEntity e, LivingEntity c, ServerWorld sw, double dist, int r) {
		String t = "§4La Marquise";
		if (dist <= 5 && r < 50) {
			preparer(e, sw, "spin", 46, t, "§fLa valse funèbre : éloigne-toi !", "block.note_block.harp", 0.5F);
			for (int k = 8; k <= 42; k += 7)
				LemopeBossMMO.plus_tard(k, () -> {
					if (!e.isAlive())
						return;
					double x = e.getPosX(), z = e.getPosZ();
					LemopeBossMMO.cercle(sw, SANG, x, e.getPosY() + 0.8, z, 4.2);
					LemopeBossMMO.son(sw, x, e.getPosY(), z, "entity.player.attack.sweep", 1.4F, 1.3F);
					for (PlayerEntity p : LemopeBossMMO.joueurs(e, 6))
						if (proche(p, x, z, 4.2)) {
							p.attackEntityFrom(DamageSource.causeMobDamage(e), 6);
							repousser(e, p, 0.7, 0.25);
						}
				});
			return 100;
		}
		if (r < 75) {
			preparer(e, sw, "breath", 46, t, "§fSon baiser boit ton sang : fuis à plus de 9 blocs, ou cache-toi !", "entity.witch.celebrate", 0.7F);
			for (int k = 14; k <= 42; k += 4)
				LemopeBossMMO.plus_tard(k, () -> {
					if (!e.isAlive())
						return;
					for (PlayerEntity p : LemopeBossMMO.joueurs(e, 11))
						if (proche(p, e.getPosX(), e.getPosZ(), 9) && e.canEntityBeSeen(p)) {
							p.hurtResistantTime = 0;
							p.attackEntityFrom(DamageSource.causeIndirectMagicDamage(e, e), 2);
							saigner(e, p, 4);
						}
				});
			return 105;
		}
		preparer(e, sw, "cast", 28, t, "§fUn charme : sors du cercle rose !", "entity.illusioner.cast_spell", 1.3F);
		for (PlayerEntity p : LemopeBossMMO.joueurs(e, 18)) {
			double x = p.getPosX(), y = p.getPosY(), z = p.getPosZ();
			LemopeBossMMO.zoneAnnoncee(sw, x, y, z, 2.6, 22, CHARME, () -> {
				if (!e.isAlive() || !proche(p, x, z, 2.6))
					return;
				effet(p, Effects.NAUSEA, 140, 0);
				effet(p, Effects.WEAKNESS, 120, 0);
				effet(p, Effects.SLOWNESS, 60, 1);
				Vector3d v = new Vector3d(e.getPosX() - x, 0, e.getPosZ() - z);
				if (v.lengthSquared() > 4)
					lancer(p, v.normalize().x * Math.min(1.8, v.length() * 0.2), 0.35, v.normalize().z * Math.min(1.8, v.length() * 0.2));
				sw.spawnParticle(ParticleTypes.HEART, p.getPosX(), p.getPosYHeight(1), p.getPosZ(), 6, 0.4, 0.3, 0.4, 0);
			});
		}
		return 80;
	}

	// ================================================================== le Maitre
	private static int maitre(LivingEntity e, LivingEntity c, ServerWorld sw, boolean p2, int nb, double dist, int r) {
		String t = "§4Le Maître";
		if (nb % (p2 ? 6 : 8) == 0) {
			preparer(e, sw, "summon", 32, t, "§cSes enfants de la nuit répondent !", "entity.wolf.howl", 0.5F);
			renforts(e, c, sw, RAMPANT, p2 ? 3 : 2, 5);
			if (p2)
				renforts(e, c, sw, VEILLEUR, 1, 1);
			return 100;
		}
		if (nb % 4 == 0)
			return regard(e, sw, t, p2);
		if (r < 30) {
			preparer(e, sw, "cast", 14, t, "§fIl se défait en chauves-souris... retourne-toi !", "entity.bat.takeoff", 0.5F);
			dansLeDos(e, c, sw, 16, 12, p2 ? 17 : 13, false);
			return 80;
		}
		if (dist <= 6 && r < 65)
			return balayage(e, c, sw, "sweep", t, "§fUn revers de canne : recule !", 90, 5.8, 22, p2 ? 18 : 14, SANG, p -> {
				saigner(e, p, p2 ? 10 : 6);
				repousser(e, p, 1.4, 0.4);
			});
		if (r < 80)
			return souffle(e, c, sw, t, "§fSa nuée jaillit de la cape : sors du cône !", 14, SANG, ParticleTypes.SQUID_INK, SANG, p2 ? 6 : 4, p -> {
				saigner(e, p, 3);
				effet(p, Effects.BLINDNESS, 40, 0);
			});
		preparer(e, sw, "cast", 32, t, "§fPiliers de sang : sors des cercles !", "entity.evoker.cast_spell", 0.5F);
		for (PlayerEntity p : LemopeBossMMO.joueurs(e, 26))
			for (int i = 0; i < (p2 ? 7 : 4); i++)
				larme(e, sw, p, i, 2.4, 22 + i * 5, p2 ? 14 : 11);
		return 100;
	}

	/** Le regard : seuls ceux qui le regardent au moment ou il ferme la main sont pris. */
	private static int regard(LivingEntity e, ServerWorld sw, String t, boolean p2) {
		preparer(e, sw, "roar", 34, t, "§cSon regard : DÉTOURNE LES YEUX !", "entity.elder_guardian.curse", 0.6F);
		for (int k = 4; k < 26; k += 4)
			LemopeBossMMO.plus_tard(k, () -> sw.spawnParticle(CHARME, e.getPosX(), e.getPosYEye(), e.getPosZ(), 8, 0.35, 0.15, 0.35, 0));
		LemopeBossMMO.plus_tard(28, () -> {
			if (!e.isAlive())
				return;
			LemopeBossMMO.son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.wither.shoot", 2, 0.5F);
			for (PlayerEntity p : LemopeBossMMO.joueurs(e, 22)) {
				Vector3d vers = new Vector3d(e.getPosX() - p.getPosX(), e.getPosYEye() - p.getPosYEye(), e.getPosZ() - p.getPosZ()).normalize();
				if (p.getLookVec().dotProduct(vers) < 0.5 || !e.canEntityBeSeen(p))
					continue;
				p.attackEntityFrom(DamageSource.causeIndirectMagicDamage(e, e), p2 ? 13 : 9);
				saigner(e, p, p2 ? 14 : 8);
				effet(p, Effects.BLINDNESS, 60, 0);
				effet(p, Effects.SLOWNESS, 60, 3);
			}
		});
		return 100;
	}
}
