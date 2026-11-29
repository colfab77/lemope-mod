package net.mcreator.lemopemod.dragon;

import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

/** Touches du cavalier, lues seulement cote client (le jeu du joueur qui monte le dragon). */
public class DragonTouches {
	/** Espace : decoller / monter. */
	public static boolean monter() {
		return DistExecutor.unsafeCallWhenOn(Dist.CLIENT, () -> () -> Client.monter()) == Boolean.TRUE;
	}

	/** Ctrl (touche de sprint) : descendre / atterrir. */
	public static boolean descendre() {
		return DistExecutor.unsafeCallWhenOn(Dist.CLIENT, () -> () -> Client.descendre()) == Boolean.TRUE;
	}

	static class Client {
		static Boolean monter() {
			net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
			return mc.currentScreen == null && mc.gameSettings.keyBindJump.isKeyDown();
		}

		static Boolean descendre() {
			net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
			return mc.currentScreen == null && mc.gameSettings.keyBindSprint.isKeyDown();
		}
	}
}
