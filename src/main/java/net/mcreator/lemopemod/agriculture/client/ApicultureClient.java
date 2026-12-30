package net.mcreator.lemopemod.agriculture.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.item.Item;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.agriculture.InsecteItem;
import net.mcreator.lemopemod.agriculture.Insecte;
import net.mcreator.lemopemod.agriculture.Apiculture;
import net.mcreator.lemopemod.Lemopemodv2Mod;

/** Cote joueur : fenetres de la ruche et de l'alambic, couleur des insectes selon l'espece. */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ApicultureClient {
	@SubscribeEvent
	public static void setup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ScreenManager.registerFactory(Apiculture.rucheMenu, RucheScreen::new);
			ScreenManager.registerFactory(Apiculture.alambicMenu, AlambicScreen::new);
			famille(Apiculture.reine);
			famille(Apiculture.male);
		});
	}

	/** L'image de l'objet selon la famille : 0 abeille, 1 bourdon, 2 papillon, 3 ver a soie, 4 luciole (outils/agriculture/apiculture.py). */
	private static void famille(Item insecte) {
		IItemPropertyGetter quelle = (stack, monde, porteur) -> {
			Insecte e = InsecteItem.espece(stack);
			return e == null ? 0 : e.type.ordinal();
		};
		try {
			// registerProperty n'est pas public avec ces noms (voir ArcsSylve)
			ObfuscationReflectionHelper.findMethod(ItemModelsProperties.class, "func_239418_a_", Item.class, ResourceLocation.class, IItemPropertyGetter.class)
					.invoke(null, insecte, new ResourceLocation("lemopemodv2", "famille"), quelle);
		} catch (Exception ex) {
			Lemopemodv2Mod.LOGGER.warn("Insectes : images par famille non enregistrees", ex);
		}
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
