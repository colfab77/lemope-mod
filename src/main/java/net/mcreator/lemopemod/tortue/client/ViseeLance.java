package net.mcreator.lemopemod.tortue.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.entity.LivingEntity;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.tortue.ArmesSanctuaire;

/** La lance-dard en main, l'ennemi que le prochain dard poursuivra brille, pour ce joueur seulement. */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public final class ViseeLance {
	private static LivingEntity vise;

	private ViseeLance() {
	}

	@SubscribeEvent
	public static void tic(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END)
			return;
		LivingEntity x = mc.player != null && mc.world != null && ArmesSanctuaire.tientLaLance(mc.player) ? ArmesSanctuaire.viser(mc.player) : null;
		if (x == vise)
			return;
		if (vise != null)
			vise.setGlowing(false);
		if (x != null)
			x.setGlowing(true);
		vise = x;
	}
}
