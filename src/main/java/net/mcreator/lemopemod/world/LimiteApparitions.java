package net.mcreator.lemopemod.world;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;

import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;

/**
 * Minecraft ne compte pas dans sa limite les creatures qui ne disparaissent jamais (dragons, reine tortue, T-Rex squelettique...) :
 * il en ajoutait donc sans fin autour du joueur. Ici, une nouvelle n'apparait seule que s'il n'y en a pas deja une de son espece
 * a 128 blocs.
 */
@Mod.EventBusSubscriber
public final class LimiteApparitions {
	private static final double RAYON = 128;

	private LimiteApparitions() {
	}

	/** Les betes apprivoisees ne comptent pas : on peut croiser un sauvage pres de chez soi. */
	private static boolean apprivoise(MobEntity x) {
		return x instanceof TameableEntity && ((TameableEntity) x).isTamed();
	}

	@SubscribeEvent
	public static void surApparition(LivingSpawnEvent.CheckSpawn e) {
		if (e.getSpawnReason() != SpawnReason.NATURAL || !(e.getEntityLiving() instanceof MobEntity))
			return;
		MobEntity m = (MobEntity) e.getEntityLiving();
		ResourceLocation id = m.getType().getRegistryName();
		if (id == null || !"lemopemodv2".equals(id.getNamespace()) || !m.isNoDespawnRequired())
			return;
		AxisAlignedBB autour = new AxisAlignedBB(e.getX(), e.getY(), e.getZ(), e.getX(), e.getY(), e.getZ()).grow(RAYON);
		if (!m.world.getEntitiesWithinAABB(m.getClass(), autour, x -> x != m && x.getType() == m.getType() && !apprivoise(x)).isEmpty())
			e.setResult(Event.Result.DENY);
	}
}
