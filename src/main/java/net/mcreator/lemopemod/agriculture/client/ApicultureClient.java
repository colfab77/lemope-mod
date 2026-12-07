package net.mcreator.lemopemod.agriculture.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.agriculture.InsecteItem;
import net.mcreator.lemopemod.agriculture.Insecte;
import net.mcreator.lemopemod.agriculture.Apiculture;

/** Cote joueur : fenetres de la ruche et de l'alambic, couleur des insectes selon l'espece. */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ApicultureClient {
	@SubscribeEvent
	public static void setup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ScreenManager.registerFactory(Apiculture.rucheMenu, RucheScreen::new);
			ScreenManager.registerFactory(Apiculture.alambicMenu, AlambicScreen::new);
		});
	}

	@SubscribeEvent
	public static void couleurs(ColorHandlerEvent.Item event) {
		event.getItemColors().register((stack, calque) -> {
			if (calque != 0)
				return -1;
			Insecte e = InsecteItem.espece(stack);
			return e == null ? 0xE8B830 : e.couleur;
		}, Apiculture.reine, Apiculture.male);
	}
}
