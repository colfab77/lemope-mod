package net.mcreator.lemopemod;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import java.util.UUID;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Comportement des boss (en plus de leurs attaques spéciales, voir LemopeBossAttaques) :
 *  - Menace : le boss frappe celui qui lui fait le plus mal (une invocation peut "tanker" pour le joueur).
 *  - Territoire : sans ennemi, il rentre chez lui et se soigne (on ne peut plus l'attirer loin pour tricher).
 *  - Anti-perchoir : s'il ne peut pas atteindre sa cible (joueur perché, piégé...), il bondit jusqu'à elle.
 *  - Fureur : à 25 % de vie, il entre en furie une seule fois.
 */
@Mod.EventBusSubscriber
public class LemopeBossIA {
	private static final Set<String> BOSS = new HashSet<>(Arrays.asList("magesqueletique", "chevalierboss", "geantsquelette", "trexsquelettique",
			"dragonsquelette", "reinedessquelettes", "empereurdessquelettes", "papillongeantboss", "grandyeti", "fenrir", "taureau_celeste", "golem_ancien", "matriarche", "exsangue_premier_ne", "seigneur_maitre"));
	private static final Set<String> VOLANTS = new HashSet<>(Arrays.asList("dragonsquelette", "papillongeantboss", "empereurdessquelettes")); // empereur : combat a distance (LemopeBossMMO)
	private static final String MAISON = "lemope_ia_maison", MENACE = "lemope_ia_menace", FUREUR = "lemope_ia_fureur";
	private static final String DERNIER_X = "lemope_ia_x", DERNIER_Z = "lemope_ia_z", COINCE = "lemope_ia_coince";

	/** Ce monstre est-il un boss du mod ? */
	public static boolean estBoss(Entity e) {
		return BOSS.contains(nom(e));
	}

	private static String nom(Entity e) {
		ResourceLocation id = e.getType().getRegistryName();
		if (id == null || !"lemopemodv2".equals(id.getNamespace()))
			return "";
		// le Dragon Squelette Royal (nouveau modele) se bat comme le Dragon Squelette
		return "dragonsqueletteroyal".equals(id.getPath()) ? "dragonsquelette" : id.getPath();
	}

	/** Un serviteur du boss (creature du mod, ni joueur ni invocation du joueur). */
	private static boolean serviteur(Entity e) {
		if (!(e instanceof MobEntity) || nom(e).isEmpty() || BOSS.contains(nom(e)))
			return false;
		// la cour d'Arkhangrad ne sert personne : elle se bat contre le Maitre
		if (e instanceof net.mcreator.lemopemod.vampire.VampireNoble)
			return false;
		// un compagnon apprivoise (Aetheria...) est du cote du joueur
		if (e instanceof net.minecraft.entity.passive.TameableEntity && ((net.minecraft.entity.passive.TameableEntity) e).isTamed())
			return false;
		return !net.mcreator.lemopemod.invocation.Invocations.estAmi(e);
	}

	/** Les attaques de zone d'un boss ne blessent pas ses propres serviteurs (sinon ils se retournent contre lui). */
	@SubscribeEvent
	public static void pasDeTirFratricide(net.minecraftforge.event.entity.living.LivingAttackEvent event) {
		Entity attaquant = event.getSource().getTrueSource();
		if (attaquant != null && BOSS.contains(nom(attaquant)) && serviteur(event.getEntityLiving()))
			event.setCanceled(true);
	}

	/** Un serviteur ne vise jamais un boss. */
	@SubscribeEvent
	public static void pasContreLeBoss(net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent event) {
		LivingEntity cible = event.getTarget();
		if (cible != null && BOSS.contains(nom(cible)) && serviteur(event.getEntityLiving()))
			((MobEntity) event.getEntityLiving()).setAttackTarget(null);
	}

	@SubscribeEvent
	public static void blesse(LivingHurtEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote || !BOSS.contains(nom(e)))
			return;
		Entity attaquant = event.getSource().getTrueSource();
		if (attaquant instanceof LivingEntity && attaquant != e) {
			CompoundNBT menace = e.getPersistentData().getCompound(MENACE);
			String cle = attaquant.getUniqueID().toString();
			menace.putFloat(cle, menace.getFloat(cle) + event.getAmount());
			e.getPersistentData().put(MENACE, menace);
		}
		// Fureur à 25 % de vie
		if (!e.getPersistentData().getBoolean(FUREUR) && e.getHealth() - event.getAmount() < e.getMaxHealth() * 0.25F
				&& e.getHealth() - event.getAmount() > 0) {
			e.getPersistentData().putBoolean(FUREUR, true);
			e.addPotionEffect(new net.minecraft.potion.EffectInstance(net.minecraft.potion.Effects.SPEED, 999999, 1, false, false));
			e.addPotionEffect(new net.minecraft.potion.EffectInstance(net.minecraft.potion.Effects.REGENERATION, 100, 1, false, false));
			e.world.playSound(null, e.getPosition(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 3F, 0.6F);
			if (e.world instanceof ServerWorld)
				((ServerWorld) e.world).spawnParticle(ParticleTypes.ANGRY_VILLAGER, e.getPosX(), e.getPosY() + e.getHeight(), e.getPosZ(), 20,
						e.getWidth(), 0.5, e.getWidth(), 0);
			for (PlayerEntity p : e.world.getPlayers())
				if (p.getDistanceSq(e) < 48 * 48)
					p.sendStatusMessage(new net.minecraft.util.text.StringTextComponent("§4§l" + e.getDisplayName().getString() + " entre en furie !"),
							true);
		}
	}

	@SubscribeEvent
	public static void reflechir(LivingEvent.LivingUpdateEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote || !(e instanceof MobEntity) || !(e.world instanceof ServerWorld) || e.ticksExisted % 40 != 0 || !e.isAlive())
			return;
		String nom = nom(e);
		if (!BOSS.contains(nom))
			return;
		MobEntity boss = (MobEntity) e;
		ServerWorld sw = (ServerWorld) e.world;
		CompoundNBT d = e.getPersistentData();
		if (!d.contains(MAISON))
			d.putLong(MAISON, e.getPosition().toLong());
		BlockPos maison = BlockPos.fromLong(d.getLong(MAISON));

		// 1. Choisir la cible la plus menaçante encore proche
		CompoundNBT menace = d.getCompound(MENACE);
		LivingEntity meilleur = null;
		float max = 0;
		for (String cle : menace.keySet()) {
			Entity c;
			try {
				c = sw.getEntityByUuid(UUID.fromString(cle));
			} catch (IllegalArgumentException ex) {
				continue;
			}
			if (!(c instanceof LivingEntity) || !c.isAlive() || c.getDistanceSq(e) > 32 * 32
					|| c instanceof PlayerEntity && (((PlayerEntity) c).isCreative() || c.isSpectator())) {
				menace.remove(cle);
				break; // on modifie la liste : on reprendra au prochain passage
			}
			float v = menace.getFloat(cle);
			menace.putFloat(cle, v * 0.9F); // la menace s'oublie peu à peu
			if (v > max) {
				max = v;
				meilleur = (LivingEntity) c;
			}
		}
		if (meilleur != null && boss.getAttackTarget() != meilleur)
			boss.setAttackTarget(meilleur);

		LivingEntity cible = boss.getAttackTarget();
		// 2. Territoire : sans combat, rentrer et se soigner (sauf un T-Rex qui piste une trace d'odeur)
		if ((cible == null || !cible.isAlive()) && d.getLong("lemope_trex_piste") > sw.getGameTime())
			return;
		if (cible == null || !cible.isAlive()) {
			if (e.getPosition().distanceSq(maison) > 24 * 24) {
				boss.getNavigator().tryMoveToXYZ(maison.getX() + 0.5, maison.getY(), maison.getZ() + 0.5, 1.0);
				// trop loin pour marcher : il se téléporte, mais jamais sous les yeux d'un joueur (on croyait qu'il disparaissait)
				if (e.getPosition().distanceSq(maison) > 64 * 64 && sw.getClosestPlayer(e, 64) == null)
					e.setPositionAndUpdate(maison.getX() + 0.5, maison.getY(), maison.getZ() + 0.5);
			}
			if (e.getHealth() < e.getMaxHealth())
				e.heal(e.getMaxHealth() * 0.03F);
			if (e.getHealth() >= e.getMaxHealth()) {
				d.remove(MENACE);
				d.remove(FUREUR);
			}
			return;
		}
		// 3. Anti-perchoir : immobile depuis 6 s alors que la cible est loin
		if (!VOLANTS.contains(nom)) {
			double bouge = Math.abs(e.getPosX() - d.getDouble(DERNIER_X)) + Math.abs(e.getPosZ() - d.getDouble(DERNIER_Z));
			d.putDouble(DERNIER_X, e.getPosX());
			d.putDouble(DERNIER_Z, e.getPosZ());
			boolean bloque = bouge < 1.0 && e.getDistance(cible) > 5 && e.getDistance(cible) < 32;
			int coince = bloque ? d.getInt(COINCE) + 1 : 0;
			d.putInt(COINCE, coince);
			if (coince >= 3) {
				d.putInt(COINCE, 0);
				sw.spawnParticle(ParticleTypes.LARGE_SMOKE, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 30, 0.6, 0.8, 0.6, 0.02);
				double dx = e.getPosX() - cible.getPosX(), dz = e.getPosZ() - cible.getPosZ();
				double n = Math.max(0.01, Math.sqrt(dx * dx + dz * dz));
				e.setPositionAndUpdate(cible.getPosX() + dx / n * 2, cible.getPosY(), cible.getPosZ() + dz / n * 2);
				e.world.playSound(null, e.getPosition(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.HOSTILE, 2F, 0.5F);
				sw.spawnParticle(ParticleTypes.SOUL, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 30, 0.6, 0.8, 0.6, 0.05);
			}
		}
	}
}
