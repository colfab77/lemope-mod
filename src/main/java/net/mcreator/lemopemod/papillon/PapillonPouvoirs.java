package net.mcreator.lemopemod.papillon;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.IParticleData;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BoneMealItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import java.util.List;

/**
 * Les 4 especes de papillons geants ont chacune leur caractere (avant, ce n'etaient que des couleurs).
 *
 * Morpho de givre (bleu)    : le plus rapide. Monte : aura de givre qui ralentit les monstres proches, pas de degats de chute.
 *                             Frappe : l'attaquant est gele. R : Rafale de givre (cone devant).
 * Luna des prairies (vert)  : la soigneuse. Monte : regeneration pour le cavalier et le papillon, fait fleurir le sol.
 *                             Frappe : elle se soigne. R : Pollen de vie (soigne tout le monde autour, fait pousser).
 * Paon arcanique (violet)   : l'eclaireur. Monte : vision nocturne, chute lente, les monstres proches brillent a travers les murs.
 *                             Frappe : il peut se teleporter. R : Ruee arcanique (bond en avant, aveugle les ennemis).
 * Sphinx de la nuit (noir)  : le guerrier. Plus de vie, armure et degats. Monte : force et resistance au cavalier.
 *                             Frappe : l'attaquant est empoisonne. R : Nuee de cendres (aveugle, empoisonne, fletrit).
 */
@Mod.EventBusSubscriber
public class PapillonPouvoirs {
	public static final byte ANIM_POUVOIR = 95;
	private static final String RECHARGE = "lemope_papillon_recharge", MONTE = "lemope_papillon_monte";
	private static final int RECHARGE_TICKS = 300; // 15 secondes

	/** "bleu", "vert", "violet", "noir" ou null si ce n'est pas un papillon geant. */
	public static String espece(Entity e) {
		ResourceLocation id = e.getType().getRegistryName();
		if (id == null || !"lemopemodv2".equals(id.getNamespace()) || !id.getPath().startsWith("papillongeant"))
			return null;
		String p = id.getPath();
		if (p.contains("bleu"))
			return "bleu";
		if (p.contains("vert"))
			return "vert";
		if (p.contains("violet"))
			return "violet";
		if (p.contains("noir"))
			return "noir";
		return null;
	}

	private static String nomEspece(String esp) {
		switch (esp) {
			case "bleu" :
				return "§bMorpho de givre§r : aura de givre. §eR§r : Rafale de givre";
			case "vert" :
				return "§aLuna des prairies§r : régénération. §eR§r : Pollen de vie";
			case "violet" :
				return "§dPaon arcanique§r : vision de nuit, chute lente. §eR§r : Ruée arcanique";
			default :
				return "§6Sphinx de la nuit§r : force et résistance. §eR§r : Nuée de cendres";
		}
	}

	private static PlayerEntity cavalier(LivingEntity e) {
		Entity p = e.getControllingPassenger();
		return p instanceof PlayerEntity ? (PlayerEntity) p : null;
	}

	/** Les ennemis autour (monstres, et tout ce qui vise le cavalier), jamais le cavalier ni les animaux apprivoises. */
	private static List<LivingEntity> ennemis(LivingEntity e, double r, PlayerEntity cav) {
		return e.world.getEntitiesWithinAABB(LivingEntity.class, e.getBoundingBox().grow(r),
				x -> x != e && x != cav && x.isAlive() && !(x instanceof PlayerEntity)
						&& !(x instanceof TameableEntity && ((TameableEntity) x).isTamed())
						&& (x instanceof IMob || (cav != null && x.getRevengeTarget() == cav)));
	}

	private static void particules(ServerWorld sw, IParticleData p, Entity e, int n, double r) {
		sw.spawnParticle(p, e.getPosX(), e.getPosY() + 0.6, e.getPosZ(), n, r, 0.4, r, 0.02);
	}

	// ------------------------------------------------------------------ passifs (une fois par seconde)
	@SubscribeEvent
	public static void tick(LivingEvent.LivingUpdateEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote || e.ticksExisted % 20 != 0)
			return;
		String esp = espece(e);
		if (esp == null)
			return;
		ServerWorld sw = (ServerWorld) e.world;
		PlayerEntity cav = cavalier(e);
		boolean etaitMonte = e.getPersistentData().getBoolean(MONTE);
		e.getPersistentData().putBoolean(MONTE, cav != null);
		if (cav == null)
			return;
		if (!etaitMonte)
			cav.sendStatusMessage(new StringTextComponent(nomEspece(esp)), true);
		switch (esp) {
			case "bleu" : {
				cav.fallDistance = 0;
				for (LivingEntity x : ennemis(e, 5, cav)) {
					x.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 40, 1));
					sw.spawnParticle(ParticleTypes.ITEM_SNOWBALL, x.getPosX(), x.getPosY() + 1, x.getPosZ(), 4, 0.3, 0.4, 0.3, 0.02);
				}
				particules(sw, ParticleTypes.ITEM_SNOWBALL, e, 3, 1.2);
				break;
			}
			case "vert" : {
				cav.addPotionEffect(new EffectInstance(Effects.REGENERATION, 60, 0, true, false));
				e.addPotionEffect(new EffectInstance(Effects.REGENERATION, 60, 0, true, false));
				if (e.ticksExisted % 100 == 0)
					fleurir(sw, e, 1);
				particules(sw, ParticleTypes.HAPPY_VILLAGER, e, 2, 1.0);
				break;
			}
			case "violet" : {
				cav.addPotionEffect(new EffectInstance(Effects.NIGHT_VISION, 260, 0, true, false));
				cav.addPotionEffect(new EffectInstance(Effects.SLOW_FALLING, 60, 0, true, false));
				for (LivingEntity x : ennemis(e, 12, cav))
					if (net.mcreator.lemopemod.village.Alerte.menace(x))
						x.addPotionEffect(new EffectInstance(Effects.GLOWING, 40, 0, true, false));
				particules(sw, ParticleTypes.WITCH, e, 2, 1.0);
				break;
			}
			default : {
				cav.addPotionEffect(new EffectInstance(Effects.STRENGTH, 60, 0, true, false));
				cav.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 60, 0, true, false));
				particules(sw, ParticleTypes.SMOKE, e, 3, 0.8);
			}
		}
	}

	// ------------------------------------------------------------------ quand on frappe le papillon
	@SubscribeEvent
	public static void blesse(LivingHurtEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote)
			return;
		String esp = espece(e);
		if (esp == null)
			return;
		Entity src = event.getSource().getTrueSource();
		LivingEntity att = src instanceof LivingEntity && src != e && src != cavalier(e) ? (LivingEntity) src : null;
		ServerWorld sw = (ServerWorld) e.world;
		switch (esp) {
			case "bleu" :
				if (att != null) {
					att.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 2));
					sw.spawnParticle(ParticleTypes.ITEM_SNOWBALL, att.getPosX(), att.getPosY() + 1, att.getPosZ(), 12, 0.4, 0.6, 0.4, 0.05);
				}
				break;
			case "vert" :
				e.addPotionEffect(new EffectInstance(Effects.REGENERATION, 60, 1));
				break;
			case "violet" :
				if (cavalier(e) == null && e.getRNG().nextInt(3) == 0) {
					for (int i = 0; i < 8; i++) {
						double x = e.getPosX() + (e.getRNG().nextDouble() - 0.5) * 16, z = e.getPosZ() + (e.getRNG().nextDouble() - 0.5) * 16;
						double y = e.getPosY() + e.getRNG().nextInt(6) - 2;
						particules(sw, ParticleTypes.PORTAL, e, 30, 0.6);
						if (e.attemptTeleport(x, y, z, true)) {
							e.world.playSound(null, x, y, z, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.NEUTRAL, 1, 1.3F);
							break;
						}
					}
				}
				break;
			default :
				if (att != null)
					att.addPotionEffect(new EffectInstance(Effects.POISON, 80, 1));
		}
	}

	// ------------------------------------------------------------------ pouvoir actif : touche R sur la monture
	public static void pouvoir(PlayerEntity p, LivingEntity e) {
		String esp = espece(e);
		if (esp == null || !(e.world instanceof ServerWorld))
			return;
		if (e instanceof TameableEntity && ((TameableEntity) e).isTamed() && !((TameableEntity) e).isOwner(p))
			return;
		ServerWorld sw = (ServerWorld) e.world;
		long t = sw.getGameTime();
		long pret = e.getPersistentData().getLong(RECHARGE);
		if (t < pret) {
			p.sendStatusMessage(new StringTextComponent("§7Pouvoir prêt dans " + ((pret - t) / 20 + 1) + " s"), true);
			return;
		}
		e.getPersistentData().putLong(RECHARGE, t + RECHARGE_TICKS);
		sw.setEntityState(e, ANIM_POUVOIR);
		Vector3d regard = p.getLookVec();
		switch (esp) {
			case "bleu" : { // Rafale de givre : cone de 9 blocs devant
				sw.playSound(null, e.getPosition(), SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, 1.5F, 0.6F);
				for (int i = 1; i <= 9; i++) {
					Vector3d c = e.getPositionVec().add(0, 0.8, 0).add(regard.scale(i));
					sw.spawnParticle(ParticleTypes.ITEM_SNOWBALL, c.x, c.y, c.z, 6 + i, i * 0.12, i * 0.12, i * 0.12, 0.02);
					sw.spawnParticle(ParticleTypes.CLOUD, c.x, c.y, c.z, 2, i * 0.1, i * 0.1, i * 0.1, 0.01);
				}
				for (LivingEntity x : e.world.getEntitiesWithinAABB(LivingEntity.class, e.getBoundingBox().grow(9), x -> x != e && x != p)) {
					Vector3d d = x.getPositionVec().subtract(e.getPositionVec());
					if (d.length() < 9.5 && d.normalize().dotProduct(regard) > 0.6) {
						x.attackEntityFrom(DamageSource.causePlayerDamage(p), 6);
						x.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 2));
						x.extinguish();
					}
				}
				break;
			}
			case "vert" : { // Pollen de vie
				sw.playSound(null, e.getPosition(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.5F, 1.2F);
				p.heal(8);
				e.heal(8);
				for (PlayerEntity q : e.world.getEntitiesWithinAABB(PlayerEntity.class, e.getBoundingBox().grow(8)))
					q.heal(8);
				sw.spawnParticle(ParticleTypes.HAPPY_VILLAGER, e.getPosX(), e.getPosY() + 0.5, e.getPosZ(), 60, 4, 1.5, 4, 0.02);
				sw.spawnParticle(ParticleTypes.HEART, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 8, 2, 0.6, 2, 0.02);
				fleurir(sw, e, 6);
				break;
			}
			case "violet" : { // Ruee arcanique : grand bond dans la direction du regard
				for (LivingEntity x : ennemis(e, 6, p))
					x.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 80, 0));
				sw.spawnParticle(ParticleTypes.PORTAL, e.getPosX(), e.getPosY() + 0.6, e.getPosZ(), 80, 1, 0.8, 1, 0.4);
				sw.spawnParticle(ParticleTypes.WITCH, e.getPosX(), e.getPosY() + 0.6, e.getPosZ(), 30, 1, 0.8, 1, 0.05);
				sw.playSound(null, e.getPosition(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.5F, 1.4F);
				e.setMotion(regard.scale(2.6));
				e.velocityChanged = true;
				p.addPotionEffect(new EffectInstance(Effects.SLOW_FALLING, 100, 0, true, false));
				break;
			}
			default : { // Nuee de cendres
				sw.playSound(null, e.getPosition(), SoundEvents.ENTITY_PHANTOM_FLAP, SoundCategory.PLAYERS, 2F, 0.5F);
				sw.spawnParticle(ParticleTypes.LARGE_SMOKE, e.getPosX(), e.getPosY() + 0.5, e.getPosZ(), 80, 3.5, 1.2, 3.5, 0.02);
				sw.spawnParticle(ParticleTypes.FLAME, e.getPosX(), e.getPosY() + 0.5, e.getPosZ(), 30, 3.5, 1.2, 3.5, 0.01);
				for (LivingEntity x : ennemis(e, 7, p)) {
					x.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 80, 0));
					x.addPotionEffect(new EffectInstance(Effects.POISON, 100, 1));
					x.addPotionEffect(new EffectInstance(Effects.WITHER, 60, 0));
				}
			}
		}
	}

	/** Fait pousser l'herbe, les fleurs et les cultures sous le papillon. */
	private static void fleurir(ServerWorld sw, LivingEntity e, int essais) {
		BlockPos base = e.getPosition();
		for (int i = 0; i < essais; i++) {
			BlockPos p = base.add(e.getRNG().nextInt(7) - 3, 0, e.getRNG().nextInt(7) - 3);
			for (int dy = 0; dy < 6; dy++) {
				BlockPos q = p.down(dy);
				if (!sw.isAirBlock(q)) {
					if (BoneMealItem.applyBonemeal(new ItemStack(Items.BONE_MEAL), (World) sw, q))
						sw.playEvent(2005, q, 0);
					break;
				}
			}
		}
	}
}
