package net.mcreator.lemopemod.equilibre;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.minecraft.item.ItemStack;
import net.minecraft.util.text.StringTextComponent;

/** Sous le nom d'une armure : jusqu'ou elle tient, et si elle garde la vue. */
@Mod.EventBusSubscriber(value = Dist.CLIENT)
public final class PuissanceClient {
	private PuissanceClient() {
	}

	@SubscribeEvent
	public static void infobulle(ItemTooltipEvent event) {
		ItemStack pile = event.getItemStack();
		double n = Puissance.niveau(pile);
		if (n >= 2) {
			Etape e = Etape.values()[Math.min((int) n, Etape.values().length) - 1];
			event.getToolTip().add(new StringTextComponent("§7Puissance " + e.rang() + " : tient contre §f" + e.nom));
		}
		if (Clairvoyance.protege(pile))
			event.getToolTip().add(new StringTextComponent("§bClairvoyance : ni cécité, ni nausée"));
	}
}
