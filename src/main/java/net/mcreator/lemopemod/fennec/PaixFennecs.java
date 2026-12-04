package net.mcreator.lemopemod.fennec;

import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.RegistryEvent;

import net.minecraft.potion.EffectType;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effect;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Effet « Paix des fennecs » : il ne fait rien, il montre seulement dans l'inventaire et en haut de l'ecran
 * le temps de tranquillite qui reste apres avoir paye la rancon (la vraie paix est gardee dans les donnees du joueur).
 */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class PaixFennecs {
	@ObjectHolder("lemopemodv2:paix_fennecs")
	public static final Effect effet = null;

	@SubscribeEvent
	public static void enregistrer(RegistryEvent.Register<Effect> event) {
		event.getRegistry().register(new Paix());
	}

	/** Donne (ou remet a jour) l'effet pour la duree de paix restante. */
	public static void montrer(PlayerEntity p, long ticks) {
		if (effet == null || ticks <= 0)
			return;
		p.removePotionEffect(effet);
		p.addPotionEffect(new EffectInstance(effet, (int) Math.min(Integer.MAX_VALUE, ticks), 0, false, false, true));
	}

	static class Paix extends Effect {
		Paix() {
			super(EffectType.BENEFICIAL, 0xE8C070);
			setRegistryName("paix_fennecs");
		}

		@Override
		public boolean isReady(int duration, int amplifier) {
			return false;
		}
	}
}
