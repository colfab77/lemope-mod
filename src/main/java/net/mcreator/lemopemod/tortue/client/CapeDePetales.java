package net.mcreator.lemopemod.tortue.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.entity.player.ClientPlayerEntity;

import net.mcreator.lemopemod.tortue.Voyageur;

import java.util.WeakHashMap;
import java.util.Map;

/** La cape du voyageur au lotus : elle s'ouvre en corolle et porte le joueur qui garde Espace en tombant. */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(value = Dist.CLIENT)
public final class CapeDePetales {
	/** Descente (blocs par tic) et poussee vers l'avant : l'air en freine une partie, on fait environ 0,44 bloc par tic, soit quatre pour un perdu. */
	private static final double DESCENTE = -0.11, AVANCE = 0.68;
	private static final RedstoneParticleData ROSE = new RedstoneParticleData(1F, 0.45F, 0.85F, 0.9F);

	/** Pour chaque porteur : ouverture (0 a 1) et dernier tic compte. */
	private static final Map<LivingEntity, float[]> CAPES = new WeakHashMap<>();
	private static boolean plane;

	private CapeDePetales() {
	}

	/** 0 : la cape tombe. 1 : elle est grande ouverte. Se devine au mouvement, donc visible aussi chez les autres joueurs. */
	static float ouverture(LivingEntity e) {
		float[] c = CAPES.computeIfAbsent(e, x -> new float[]{0, e.ticksExisted});
		int tics = MathHelper.clamp(e.ticksExisted - (int) c[1], 0, 20);
		c[1] = e.ticksExisted;
		double dy = e.getPosY() - e.prevPosY;
		boolean ouverte = !e.isOnGround() && !e.isInWater() && !e.isPassenger() && dy < -0.05 && dy > -0.2;
		c[0] = MathHelper.clamp(c[0] + (ouverte ? 0.16F : -0.12F) * tics, 0, 1);
		return c[0];
	}

	@SubscribeEvent
	public static void planer(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.player instanceof ClientPlayerEntity))
			return;
		ClientPlayerEntity p = (ClientPlayerEntity) event.player;
		boolean avant = plane;
		plane = p.movementInput != null && p.movementInput.jump && (avant || p.fallDistance > 1.2F) && !p.isOnGround() && !p.isInWater() && !p.isInLava()
				&& !p.isOnLadder() && !p.isPassenger() && !p.abilities.isFlying && !p.isElytraFlying() && p.getMotion().y < 0
				&& Voyageur.porte(p, EquipmentSlotType.CHEST);
		if (!plane)
			return;
		if (!avant)
			p.playSound(SoundEvents.ITEM_ARMOR_EQUIP_ELYTRA, 0.7F, 1.4F);
		Vector3d m = p.getMotion();
		double x = m.x, z = m.z;
		if (p.movementInput.moveForward > 0) {
			float r = p.rotationYaw * ((float) Math.PI / 180F);
			x += (-MathHelper.sin(r) * AVANCE - x) * 0.14;
			z += (MathHelper.cos(r) * AVANCE - z) * 0.14;
		}
		// une grande chute se freine en douceur
		p.setMotion(x, m.y < -0.35 ? m.y * 0.6 : Math.max(m.y, DESCENTE), z);
		if (p.ticksExisted % 3 == 0)
			p.world.addParticle(ROSE, p.getPosXRandom(1), p.getPosY() + 1.2, p.getPosZRandom(1), 0, 0, 0);
	}
}
