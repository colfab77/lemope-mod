package net.mcreator.lemopemod.corbeau;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.entity.EntityType;

import net.mcreator.lemopemod.rat.MontureRendu;
import net.mcreator.lemopemod.lezard.LezardRendu;

/** Rendu des corbeaux pillards et du Fumecorbeau : les moteurs de rendu communs aux peuples, textures dans textures/entities/corbeaux. */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CorbeauRendu {
	private CorbeauRendu() {
	}

	private static <E extends PillardEntity> void pillard(EntityType<E> t, String nom, float ombre) {
		RenderingRegistry.registerEntityRenderingHandler(t, m -> LezardRendu.<E>dePeuple(m, "corbeaux", nom, ombre));
	}

	@SubscribeEvent
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static void rendus(final FMLClientSetupEvent event) {
		pillard(CorbeauxPeuple.rodeur, "pillard_rodeur", 0.5F);
		pillard(CorbeauxPeuple.harponneur, "pillard_harponneur", 0.6F);
		pillard(CorbeauxPeuple.enfumeuse, "pillard_enfumeuse", 0.5F);
		pillard(CorbeauxPeuple.roi, "pillard_roi", 0.8F);
		RenderingRegistry.registerEntityRenderingHandler((EntityType) CorbeauxPeuple.fumecorbeau, m -> new MontureRendu(m, "corbeaux", "fumecorbeau", 3, 1.4F, 2));
	}
}
