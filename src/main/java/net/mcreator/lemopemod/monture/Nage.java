package net.mcreator.lemopemod.monture;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.legendes.DragonEau;
import net.mcreator.lemopemod.bestiaire.HippocampeEntity;

/**
 * Toutes les montures du mod flottent et nagent avec leur cavalier, au lieu de couler. Sauf celles qui ont leur propre nage
 * (hippocampe, dragon des eaux) et celles qui sont en train de voler (sans pesanteur).
 */
@Mod.EventBusSubscriber(modid = "lemopemodv2")
public final class Nage {
	private Nage() {
	}

	@SubscribeEvent
	public static void flotter(LivingEvent.LivingUpdateEvent event) {
		LivingEntity m = event.getEntityLiving();
		if (m.getPassengers().isEmpty() || !(m.getPassengers().get(0) instanceof PlayerEntity) || !m.isAlive() || !m.isInWater()
				|| m.hasNoGravity() || m instanceof HippocampeEntity || m instanceof DragonEau)
			return;
		ResourceLocation id = m.getType().getRegistryName();
		if (id == null || !id.getNamespace().equals("lemopemodv2"))
			return;
		PlayerEntity c = (PlayerEntity) m.getPassengers().get(0);
		// qui deplace la bete : le jeu du cavalier si elle est pilotee, sinon le serveur
		boolean pilotee = m.getControllingPassenger() != null;
		if (pilotee ? !(m.world.isRemote && m.canPassengerSteer()) : m.world.isRemote)
			return;
		Vector3d v = m.getMotion();
		double vx = v.x, vy = v.y, vz = v.z;
		// elle s'enfonce de la moitie de sa taille, sans que la selle passe sous l'eau
		double enfonce = Math.max(0.4, Math.min(m.getHeight() * 0.5, m.getMountedYOffset() - 0.2));
		if (m.func_233571_b_(FluidTags.WATER) > enfonce)
			vy = Math.min(vy + 0.07, 0.12);
		// contre la berge : elle se hisse dehors
		if (m.collidedHorizontally && c.moveForward > 0)
			vy = 0.4;
		// la nage ordinaire est tres lente : un coup de patte de plus, la ou regarde le cavalier
		if (c.moveForward != 0) {
			float r = c.rotationYaw * ((float) Math.PI / 180F);
			double pas = c.moveForward > 0 ? 0.045 : -0.02;
			vx -= MathHelper.sin(r) * pas;
			vz += MathHelper.cos(r) * pas;
			m.prevRotationYaw = m.rotationYaw = m.renderYawOffset = m.rotationYawHead = c.rotationYaw;
		}
		m.fallDistance = 0;
		m.setMotion(vx, vy, vz);
	}
}
