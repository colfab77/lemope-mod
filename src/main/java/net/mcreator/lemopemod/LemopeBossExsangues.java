package net.mcreator.lemopemod;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.exsangue.PleureuseEntity;
import net.mcreator.lemopemod.exsangue.ExsangueEntity;

import static net.mcreator.lemopemod.LemopeBossBestiaire.*;

/**
 * Attaques annoncees des Exsangues (exsangue/) : le Veilleur au sol, la Pleureuse et le Premier-Ne. Le Rampant n'en a pas.
 * Les temps d'impact (en ticks) suivent outils/exsangues/anim_exsangues.py.
 */
public class LemopeBossExsangues {
	private static final String COUPS = "lemope_exsangue_coups", RAMPANT = "lemopemodv2:exsangue_rampant";
	private static final RedstoneParticleData SANG = new RedstoneParticleData(0.85F, 0.03F, 0.08F, 1.9F);
	private static final BlockParticleData GERBE = new BlockParticleData(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.getDefaultState());

	/** Lance une attaque et renvoie le delai (en ticks) avant la suivante. */
	public static int attaque(String nom, LivingEntity e, LivingEntity cible, ServerWorld sw, boolean phase2) {
		int nb = e.getPersistentData().getInt(COUPS) + 1;
		e.getPersistentData().putInt(COUPS, nb);
		double dist = e.getDistance(cible);
		int r = e.getRNG().nextInt(100);
		switch (nom) {
			case "exsangue_veilleur" :
				return veilleur(e, cible, sw, dist, r);
			case "exsangue_pleureuse" :
				return pleureuse(e, cible, sw, nb, dist, r);
			default :
				return premierNe(e, cible, sw, phase2, nb, dist, r);
		}
	}

	private static void saigner(LivingEntity e, PlayerEntity p, float soin) {
		if (e instanceof ExsangueEntity)
			((ExsangueEntity) e).boire(p, soin);
	}

	// ================================================================== le Veilleur : claquement d'ailes, cri
	private static int veilleur(LivingEntity e, LivingEntity c, ServerWorld sw, double dist, int r) {
		String t = "§4Le Veilleur pendu";
		if (dist > 9)
			return 30;
		if (r < 60)
			return balayage(e, c, sw, "sweep", t, "§fClaquement d'ailes : recule !", 60, 6, 22, 9, SANG, p -> repousser(e, p, 1.5, 0.45)) + 50;
		preparer(e, sw, "roar", 34, t, "§fSon cri aveugle : éloigne-toi !", "entity.phantom.death", 0.5F);
		double x = e.getPosX(), y = e.getPosY(), z = e.getPosZ();
		for (int k = 0; k < 13; k += 4)
			LemopeBossMMO.plus_tard(k, () -> LemopeBossMMO.cercle(sw, SANG, x, y, z, 7));
		LemopeBossMMO.plus_tard(14, () -> {
			if (!e.isAlive())
				return;
			LemopeBossMMO.son(sw, x, y, z, "entity.phantom.hurt", 3, 0.5F);
			for (int k = 1; k <= 3; k++)
				LemopeBossMMO.cercle(sw, ParticleTypes.CLOUD, x, y + 1.5, z, k * 2.3);
			for (PlayerEntity p : LemopeBossMMO.joueurs(e, 9))
				if (proche(p, x, z, 7)) {
					effet(p, Effects.BLINDNESS, 70, 0);
					effet(p, Effects.SLOWNESS, 70, 1);
					p.attackEntityFrom(DamageSource.causeMobDamage(e), 4);
				}
		});
		return 140;
	}

	// ================================================================== la Pleureuse : griffes, larmes, sanglot, rituel
	private static int pleureuse(LivingEntity e, LivingEntity c, ServerWorld sw, int nb, double dist, int r) {
		String t = "§4La Pleureuse";
		if (nb % 4 == 2 && e instanceof PleureuseEntity) {
			LemopeBossMMO.notifAutour(e, 32, t, "§cRituel de sang : frappe-la vite pour le briser !");
			((PleureuseEntity) e).commencerRite();
			return 190;
		}
		if (dist <= 5 && r < 60)
			return balayage(e, c, sw, "sweep", t, "§fSes grandes mains se referment : recule !", 65, 6, 22, 11, SANG, p -> saigner(e, p, 4)) + 20;
		if (dist > 5 && r < 45) { // le sanglot : elle attire a elle
			preparer(e, sw, "roar", 34, t, "§fElle sanglote : ne te laisse pas attirer !", "entity.ghast.scream", 0.5F);
			for (int k = 12; k < 30; k += 2)
				LemopeBossMMO.plus_tard(k, () -> {
					if (!e.isAlive())
						return;
					for (PlayerEntity p : LemopeBossMMO.joueurs(e, 16)) {
						Vector3d v = new Vector3d(e.getPosX() - p.getPosX(), 0, e.getPosZ() - p.getPosZ());
						if (v.lengthSquared() < 9 || !e.canEntityBeSeen(p))
							continue;
						v = v.normalize().scale(0.17);
						lancer(p, v.x, 0, v.z);
						sw.spawnParticle(ParticleTypes.SOUL, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 2, 0.3, 0.4, 0.3, 0.01);
					}
				});
			return 90;
		}
		preparer(e, sw, "cast", 30, t, "§fLarmes de sang : sors des cercles !", "entity.evoker.cast_spell", 0.5F);
		for (PlayerEntity p : LemopeBossMMO.joueurs(e, 22))
			for (int i = 0; i < 3; i++)
				larme(e, sw, p, i, 2.3, 24 + i * 7, 9);
		return 95;
	}

	/** Une colonne de sang jaillit d'un cercle annonce. */
	private static void larme(LivingEntity e, ServerWorld sw, PlayerEntity cible, int i, double rayon, int quand, float degats) {
		double x = cible.getPosX() + ecart(e, i, 7), z = cible.getPosZ() + ecart(e, i, 7), y = cible.getPosY();
		LemopeBossMMO.zoneAnnoncee(sw, x, y, z, rayon, quand, SANG, () -> {
			if (!e.isAlive())
				return;
			for (int h = 0; h < 7; h++)
				sw.spawnParticle(GERBE, x, y + h * 0.6, z, 9, rayon * 0.3, 0.2, rayon * 0.3, 0.05);
			LemopeBossMMO.son(sw, x, y, z, "item.trident.riptide_1", 1.6F, 0.6F);
			for (PlayerEntity p : LemopeBossMMO.joueurs(e, 32))
				if (proche(p, x, z, rayon) && Math.abs(p.getPosY() - y) < 4) {
					p.attackEntityFrom(DamageSource.causeMobDamage(e), degats);
					effet(p, Effects.WITHER, 60, 0);
				}
		});
	}

	/** Le rituel est alle au bout : tous les Exsangues proches sont soignes, et deux Rampants arrivent. */
	public static void finDuRite(PleureuseEntity e, ServerWorld sw) {
		LemopeBossMMO.notifAutour(e, 32, "§4La Pleureuse", "§cLe rituel est accompli : les siens répondent");
		LemopeBossMMO.son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.wither.ambient", 2, 0.6F);
		for (ExsangueEntity x : sw.getEntitiesWithinAABB(ExsangueEntity.class, e.getBoundingBox().grow(14))) {
			x.heal(x.getMaxHealth() * (x.isNonBoss() ? 0.35F : 0.05F));
			sw.spawnParticle(ParticleTypes.HEART, x.getPosX(), x.getPosYHeight(1), x.getPosZ(), 6, 0.6, 0.4, 0.6, 0);
		}
		LivingEntity c = e.getAttackTarget();
		if (c != null)
			renforts(e, c, sw, RAMPANT, 2, 4);
	}

	// ================================================================== le Premier-Ne
	private static int premierNe(LivingEntity e, LivingEntity c, ServerWorld sw, boolean p2, int nb, double dist, int r) {
		String t = "§4Le Premier-Né";
		if (nb % (p2 ? 6 : 8) == 0) {
			preparer(e, sw, "summon", 32, t, "§fIl frappe son cercueil : les siens répondent !", "block.bell.use", 0.4F);
			renforts(e, c, sw, RAMPANT, p2 ? 3 : 2, 5);
			return 100;
		}
		if (nb % 4 == 0) {
			preparer(e, sw, "cast", 32, t, "§fSon sang jaillit du sol : sors des cercles !", "entity.evoker.cast_spell", 0.4F);
			for (PlayerEntity p : LemopeBossMMO.joueurs(e, 26))
				for (int i = 0; i < (p2 ? 6 : 4); i++)
					larme(e, sw, p, i, 2.6, 24 + i * 5, p2 ? 14 : 11);
			return 100;
		}
		if (dist <= 8) {
			if (r < 40)
				return balayage(e, c, sw, "sweep", t, "§fGriffes : passe dans son dos !", 85, 8.5, 22, p2 ? 19 : 15, SANG, p -> {
					saigner(e, p, p2 ? 12 : 6);
					repousser(e, p, 1.3, 0.4);
				});
			if (r < 70)
				return onde(e, sw, "slam", t, "§fIl écrase le sol : saute les anneaux !", 23, p2 ? 6 : 4, p2 ? 14 : 11, SANG, GERBE);
			return flot(e, c, sw, t, p2);
		}
		if (r < 40)
			return bond(e, c, sw, t, p2 ? "§fIl fond du ciel : quitte le cercle !" : "§fBond : quitte le cercle !", p2 ? 10 : 6, 12, 25, 5, p2 ? 21 : 16, SANG, GERBE, null);
		if (r < 70)
			return ruee(e, c, sw, t, "§fRuée : mets un mur entre vous !", p2 ? 18 : 14, SANG, true);
		return flot(e, c, sw, t, p2);
	}

	private static int flot(LivingEntity e, LivingEntity c, ServerWorld sw, String t, boolean p2) {
		return souffle(e, c, sw, t, "§fFlot de sang : sors du cône !", 13, SANG, SANG, GERBE, p2 ? 5 : 4, p -> {
			saigner(e, p, p2 ? 4 : 2);
			effet(p, Effects.WEAKNESS, 80, 0);
		});
	}
}
