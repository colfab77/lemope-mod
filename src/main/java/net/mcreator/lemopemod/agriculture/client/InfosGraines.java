package net.mcreator.lemopemod.agriculture.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.item.ItemStack;

import net.mcreator.lemopemod.agriculture.Espece;
import net.mcreator.lemopemod.agriculture.GraineItem;
import net.mcreator.lemopemod.agriculture.Stats;

/** Bulle d'info des graines d'avant (ble, menthe...). Cote joueur seulement : un serveur ne demarre pas avec ItemTooltipEvent. */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public final class InfosGraines {
	private InfosGraines() {
	}

	/** Les qualites d'une ancienne graine, affichees comme sur les nouvelles. */
	@SubscribeEvent
	public static void infos(ItemTooltipEvent event) {
		ItemStack s = event.getItemStack();
		if (s.isEmpty() || s.getItem() instanceof GraineItem || Espece.parGraine(s.getItem()) == null)
			return;
		if (Stats.de(s).total() > 3)
			GraineItem.qualites(s, event.getToolTip());
		else
			event.getToolTip().add(new StringTextComponent(TextFormatting.DARK_GREEN + "Se sème aussi sur un tuteur."));
	}
}
