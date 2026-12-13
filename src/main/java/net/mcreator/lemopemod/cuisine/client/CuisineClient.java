package net.mcreator.lemopemod.cuisine.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.cuisine.Cuisine;
import net.mcreator.lemopemod.cuisine.Conservation;

/** Cote joueur de la cuisine : rendu du sechoir, fenetres, et fraicheur des aliments dans la bulle. */
public class CuisineClient {
	@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
	public static class Mod_ {
		@SubscribeEvent
		public static void setup(FMLClientSetupEvent event) {
			ClientRegistry.bindTileEntityRenderer(Cuisine.sechoirTE, d -> new SechoirRendu<>(d));
			ClientRegistry.bindTileEntityRenderer(Cuisine.etagereTE, d -> new SechoirRendu<>(d));
			event.enqueueWork(() -> {
				ScreenManager.registerFactory(Cuisine.fumoirMenu, FumoirScreen::new);
				ScreenManager.registerFactory(net.mcreator.lemopemod.cuisine.AtelierCuisine.menu, AtelierScreen::new);
			});
		}
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
	public static class Jeu {
		@SubscribeEvent
		public static void bulle(ItemTooltipEvent event) {
			ItemStack s = event.getItemStack();
			Minecraft mc = Minecraft.getInstance();
			if (mc.world == null || !Conservation.perissable(s))
				return;
			long age = Conservation.age(s, mc.world);
			if (age < 0)
				return;
			if (age >= Conservation.RASSIS_APRES)
				event.getToolTip().add(new StringTextComponent(TextFormatting.GOLD + "Rassis : nourrit moitié moins"));
			else
				event.getToolTip().add(new StringTextComponent(TextFormatting.DARK_GREEN + "Frais (encore " + (Conservation.RASSIS_APRES - age) + " j)"));
		}
	}
}
