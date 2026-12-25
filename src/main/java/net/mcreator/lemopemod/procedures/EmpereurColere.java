package net.mcreator.lemopemod.procedures;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.EmpereurdessquelettesEntity;

/**
 * L'Empereur des Squelettes commerce avec tous les joueurs... tant qu'ils ne l'attaquent pas.
 * Un joueur qui le frappe le transforme en boss, et l'Empereur refuse ensuite de commercer
 * avec lui pendant 3 jours de jeu.
 */
public final class EmpereurColere {
	private static final String TAG = "lemope_empereur_rancune";
	public static final long DUREE_RANCUNE = 3 * 24000L;

	private EmpereurColere() {
	}

	private static CompoundNBT persistant(PlayerEntity p) {
		CompoundNBT root = p.getPersistentData();
		if (!root.contains(PlayerEntity.PERSISTED_NBT_TAG))
			root.put(PlayerEntity.PERSISTED_NBT_TAG, new CompoundNBT());
		return root.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
	}

	/** true si l'Empereur garde rancune a ce joueur. */
	public static boolean rancune(PlayerEntity p) {
		return persistant(p).getLong(TAG) > p.world.getGameTime();
	}

	/** Le joueur a frappe l'Empereur marchand : il devient le boss et vise ce joueur. */
	public static void offenser(PlayerEntity p, Entity marchand) {
		if (!(marchand.world instanceof ServerWorld) || !marchand.isAlive())
			return;
		ServerWorld world = (ServerWorld) marchand.world;
		persistant(p).putLong(TAG, world.getGameTime() + DUREE_RANCUNE);
		p.sendStatusMessage(new StringTextComponent(TextFormatting.DARK_RED + "« Tu oses lever la main sur moi ? Alors meurs ! »"), false);
		world.playSound(null, marchand.getPosX(), marchand.getPosY(), marchand.getPosZ(), SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.HOSTILE, 1f,
				0.8f);
		world.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, marchand.getPosX(), marchand.getPosY() + 1.5, marchand.getPosZ(), 60, 0.8, 1.2, 0.8, 0.05);
		world.spawnParticle(ParticleTypes.LARGE_SMOKE, marchand.getPosX(), marchand.getPosY() + 1, marchand.getPosZ(), 40, 0.8, 1, 0.8, 0.02);
		marchand.remove();
		MobEntity boss = new EmpereurdessquelettesEntity.CustomEntity(EmpereurdessquelettesEntity.entity, world);
		boss.setLocationAndAngles(marchand.getPosX(), marchand.getPosY(), marchand.getPosZ(), marchand.rotationYaw, marchand.rotationPitch);
		boss.setRenderYawOffset(marchand.rotationYaw);
		boss.setRotationYawHead(marchand.rotationYaw);
		boss.onInitialSpawn(world, world.getDifficultyForLocation(boss.getPosition()), SpawnReason.MOB_SUMMONED, null, null);
		world.addEntity(boss);
		boss.setAttackTarget(p);
	}

	/** L'Empereur oublie sa colere contre ce joueur (le sceau de la reine des tortues). */
	public static void pardonner(PlayerEntity p) {
		persistant(p).remove(TAG);
	}

	/** Message quand l'Empereur refuse de commercer. */
	public static void refuser(PlayerEntity p) {
		long reste = (persistant(p).getLong(TAG) - p.world.getGameTime()) / 24000L + 1;
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "L'Empereur se détourne de toi. Il refuse de commercer avec un traître (encore "
				+ reste + " jour" + (reste > 1 ? "s" : "") + ")."), true);
	}
}
