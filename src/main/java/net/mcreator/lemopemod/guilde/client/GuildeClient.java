package net.mcreator.lemopemod.guilde.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.quete.client.TableauScreen;
import net.mcreator.lemopemod.guilde.GuildeReseau;
import net.mcreator.lemopemod.guilde.GuildeModule;

/** Cote joueur : ouverture des fenetres de la guilde et rendu des deux hotesses. */
@OnlyIn(Dist.CLIENT)
public final class GuildeClient {
	private GuildeClient() {
	}

	public static void recevoir(int type, CompoundNBT data) {
		Minecraft mc = Minecraft.getInstance();
		if (type == GuildeReseau.CARTE)
			mc.displayGuiScreen(new CarteScreen(data));
		else if (type == GuildeReseau.CITE)
			mc.displayGuiScreen(new CiteScreen(data));
		else if (type == GuildeReseau.VUE || type == GuildeReseau.VUE_MESSAGE || type == GuildeReseau.VUE_PLAN) {
			net.mcreator.lemopemod.village.client.VueScreen.recevoir(type, data);
			if (type == GuildeReseau.VUE_MESSAGE)
				net.mcreator.lemopemod.village.client.BatimentScreen.message(data);
		} else if (type == GuildeReseau.BATIMENT)
			net.mcreator.lemopemod.village.client.BatimentScreen.recevoir(data);
		else if (type == GuildeReseau.CARTE_CITE)
			net.mcreator.lemopemod.carte.client.MiniCarte.recevoir(data);
		else if (type == GuildeReseau.AVENTURES)
			net.mcreator.lemopemod.village.client.AventuresScreen.recevoir(data);
		else if (type == GuildeReseau.CARAVANE)
			net.mcreator.lemopemod.village.client.CaravaneScreen.recevoir(data);
		else if (type == GuildeReseau.ATELIER)
			net.mcreator.lemopemod.village.client.AtelierTerrierScreen.recevoir(data);
		else if (type == GuildeReseau.BIBLIOTHEQUE)
			net.mcreator.lemopemod.village.client.BibliothequeScreen.recevoir(data);
		else if (type == GuildeReseau.FILATURE)
			net.mcreator.lemopemod.village.client.FilatureScreen.recevoir(data);
		else if (type == GuildeReseau.GARDES)
			net.mcreator.lemopemod.village.client.GardesScreen.recevoir(data);
		else if (type == GuildeReseau.FUMOIR)
			net.mcreator.lemopemod.village.client.FumoirScreen.recevoir(data);
		else if (type == GuildeReseau.LABORATOIRE)
			net.mcreator.lemopemod.village.client.LaboratoireScreen.recevoir(data);
		else if (type == GuildeReseau.RELAIS)
			net.mcreator.lemopemod.village.client.RelaisScreen.recevoir(data);
		else if (type == GuildeReseau.TABLEAU) {
			if (mc.currentScreen instanceof TableauScreen)
				((TableauScreen) mc.currentScreen).actualiser(data);
			else
				mc.displayGuiScreen(new TableauScreen(data));
		}
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Enregistrement {
		@SubscribeEvent
		public static void rendus(final FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(GuildeModule.maitresse, m -> new HotesseRendu<>(m, "maitresse_guilde"));
			RenderingRegistry.registerEntityRenderingHandler(GuildeModule.veloria, m -> new HotesseRendu<>(m, "veloria"));
			RenderTypeLookup.setRenderLayer(GuildeModule.tableau, RenderType.getCutout());
			RenderTypeLookup.setRenderLayer(GuildeModule.hotel, RenderType.getCutout());
		}
	}
}
