package net.mcreator.lemopemod.sort.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.sort.RoueSorts;

/** Touche R : sort suivant de la roue (maj + R : sort précédent). */
@OnlyIn(Dist.CLIENT)
public final class RoueSortsClient {
	public static KeyBinding touche;

	private RoueSortsClient() {
	}

	public static void init() {
		touche = new KeyBinding("key.lemopemodv2.roue_sorts", GLFW.GLFW_KEY_R, "key.categories.misc");
		ClientRegistry.registerKeyBinding(touche);
		MinecraftForge.EVENT_BUS.register(RoueSortsClient.class);
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END || touche == null)
			return;
		Minecraft mc = Minecraft.getInstance();
		while (touche.isPressed())
			if (mc.currentScreen == null && mc.player != null)
				RoueSorts.envoyer(mc.player.isSneaking() ? -1 : 1);
	}
}
