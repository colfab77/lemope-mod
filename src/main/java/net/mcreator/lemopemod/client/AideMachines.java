package net.mcreator.lemopemod.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.gui.screen.Screen;

/**
 * Bulle d'aide des machines (retour du 12 decembre : « je ne sais pas a quoi servent les chaudrons et les alambics »).
 * Pour un objet du mod qui a des cles « aide.lemopemodv2.<nom>.1 », « .2 »... dans la langue :
 * Maj affiche ce qu'il faut faire, sinon une ligne rappelle d'appuyer sur Maj.
 */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public class AideMachines {
	@SubscribeEvent
	public static void bulle(ItemTooltipEvent e) {
		ResourceLocation id = e.getItemStack().getItem().getRegistryName();
		if (id == null || !"lemopemodv2".equals(id.getNamespace()))
			return;
		String cle = "aide.lemopemodv2." + id.getPath() + ".";
		if (!I18n.hasKey(cle + "1"))
			return;
		if (!Screen.hasShiftDown()) {
			e.getToolTip().add(new TranslationTextComponent("aide.lemopemodv2.maj").mergeStyle(TextFormatting.DARK_GRAY));
			return;
		}
		for (int i = 1; i <= 8 && I18n.hasKey(cle + i); i++)
			e.getToolTip().add(new TranslationTextComponent(cle + i).mergeStyle(TextFormatting.GRAY));
	}
}
