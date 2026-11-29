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
import net.mcreator.lemopemod.item.Batonnecromancien1Item;

/** Maintenir R (bâton en main) : la roue des sorts s'ouvre ; on vise un sort à la souris et on relâche. */
@OnlyIn(Dist.CLIENT)
public final class RoueSortsClient {
	public static KeyBinding touche;
	public static int[] roue = new int[RoueSorts.TAILLE];
	public static int actif = 0;

	private RoueSortsClient() {
	}

	public static void init() {
		touche = new KeyBinding("key.lemopemodv2.roue_sorts", GLFW.GLFW_KEY_R, "key.categories.misc");
		ClientRegistry.registerKeyBinding(touche);
		MinecraftForge.EVENT_BUS.register(RoueSortsClient.class);
	}

	public static void recevoir(int[] r, int a) {
		if (r.length == RoueSorts.TAILLE)
			roue = r;
		actif = a;
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END || touche == null)
			return;
		Minecraft mc = Minecraft.getInstance();
		while (touche.isPressed()) {
			if (mc.currentScreen == null && mc.player != null && (mc.player.getHeldItemMainhand().getItem() == Batonnecromancien1Item.block
					|| mc.player.getHeldItemOffhand().getItem() == Batonnecromancien1Item.block)) {
				RoueSorts.envoyer(RoueSorts.DEMANDE);
				mc.displayGuiScreen(new RoueSortsScreen());
			}
		}
	}
}
