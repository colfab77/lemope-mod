package net.mcreator.lemopemod.stockage.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.stockage.TiroirTE;
import net.mcreator.lemopemod.stockage.Stockage;
import net.mcreator.lemopemod.stockage.Bois;

/** Cote joueur du stockage : couleur du bois des tiroirs, face avant, fenetre des coffres. */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class StockageClient {
	@SubscribeEvent
	public static void setup(FMLClientSetupEvent event) {
		ClientRegistry.bindTileEntityRenderer(Stockage.tiroirTE, TiroirRendu::new);
		for (Block b : Stockage.tiroirsBlocs)
			RenderTypeLookup.setRenderLayer(b, RenderType.getCutout());
		event.enqueueWork(() -> ScreenManager.registerFactory(Stockage.coffreMenu, CoffreScreen::new));
	}

	@SubscribeEvent
	public static void couleursBlocs(ColorHandlerEvent.Block event) {
		event.getBlockColors().register((state, monde, pos, calque) -> {
			if (calque != 0 || monde == null || pos == null)
				return -1;
			TileEntity t = monde.getTileEntity(pos);
			return t instanceof TiroirTE ? Bois.couleur(((TiroirTE) t).bois) : Bois.couleur(null);
		}, Stockage.tiroirsBlocs.toArray(new Block[0]));
	}

	@SubscribeEvent
	public static void couleursObjets(ColorHandlerEvent.Item event) {
		event.getItemColors().register((stack, calque) -> calque == 0 ? Bois.couleur(Bois.de(stack)) : -1,
				Stockage.tiroirsBlocs.toArray(new Block[0]));
	}
}
