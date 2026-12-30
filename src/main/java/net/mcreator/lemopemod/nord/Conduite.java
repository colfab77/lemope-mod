package net.mcreator.lemopemod.nord;

import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.dragon.DragonTouches;

import javax.annotation.Nullable;

/** Conduire a pied une bete apprivoisee : elle va ou regarde son maitre, court quand il sprinte, saute avec Espace. */
public final class Conduite {
	/** Un joueur assis a le bassin a cette hauteur au-dessus de son point d'attache (0,65 bloc, moins les 0,35 que le jeu retire). */
	public static final double ASSISE = 0.30;

	private Conduite() {
	}

	/** Le maitre assis sur sa bete, ou null. */
	@Nullable
	public static PlayerEntity cavalier(TameableEntity m) {
		Entity e = m.getPassengers().isEmpty() ? null : m.getPassengers().get(0);
		return e instanceof PlayerEntity && m.isOwner((PlayerEntity) e) ? (PlayerEntity) e : null;
	}

	/** Pose le passager sur le dos, un peu en arriere du centre. */
	public static void asseoir(Entity monture, float lacet, Entity passager, double recul) {
		float r = lacet * ((float) Math.PI / 180F);
		passager.setPosition(monture.getPosX() + MathHelper.sin(r) * recul, monture.getPosY() + monture.getMountedYOffset() + passager.getYOffset(),
				monture.getPosZ() - MathHelper.cos(r) * recul);
	}

	/** Tourne la bete comme son cavalier. */
	public static void tourner(LivingEntity m, LivingEntity c) {
		m.prevRotationYaw = m.rotationYaw = c.rotationYaw;
		m.rotationPitch = c.rotationPitch * 0.4F;
		m.renderYawOffset = m.rotationYaw;
		m.rotationYawHead = m.rotationYaw;
	}

	/** Prepare un pas : rend ce qu'il faut donner a super.travel, ou null si ce n'est pas a ce cote du jeu de la deplacer. */
	@Nullable
	public static Vector3d pas(LivingEntity m, LivingEntity c, Vector3d mouvement, double allure, double saut) {
		tourner(m, c);
		if (!m.canPassengerSteer()) {
			m.setMotion(Vector3d.ZERO);
			return null;
		}
		if (m.world.isRemote && DragonTouches.monter() && m.isOnGround()) {
			m.setMotion(m.getMotion().x, saut, m.getMotion().z);
			m.isAirBorne = true;
		}
		m.setAIMoveSpeed((float) (m.getAttributeValue(Attributes.MOVEMENT_SPEED) * allure * (c.isSprinting() ? 1.35 : 1)));
		return new Vector3d(c.moveStrafing * 0.5F, mouvement.y, c.moveForward < 0 ? c.moveForward * 0.4F : c.moveForward);
	}
}
