package net.mcreator.lemopemod.panda;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.entity.EntityType;

import net.mcreator.lemopemod.rat.MontureRendu;
import net.mcreator.lemopemod.lezard.LezardRendu;

/** Rendu des pandas et de leurs tigres : les moteurs de rendu communs aux peuples, textures dans textures/entities/pandas. */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PandaRendu {
	private PandaRendu() {
	}

	private static <E extends PandaEntity> void panda(EntityType<E> t, String nom, float ombre) {
		RenderingRegistry.registerEntityRenderingHandler(t, m -> LezardRendu.<E>dePeuple(m, "pandas", nom, ombre));
	}

	@SubscribeEvent
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static void rendus(final FMLClientSetupEvent event) {
		panda(PandasPeuple.sentinelle, "panda_sentinelle", 0.65F);
		panda(PandasPeuple.lutteur, "panda_lutteur", 0.85F);
		panda(PandasPeuple.maitreThe, "panda_maitre_the", 0.65F);
		panda(PandasPeuple.eclaireuse, "panda_eclaireuse", 0.5F);
		panda(PandasPeuple.general, "panda_general", 0.85F);
		RenderingRegistry.registerEntityRenderingHandler((EntityType) PandasPeuple.tigreBlanc, m -> new MontureRendu(m, "pandas", "tigre_blanc", 1, 1.3F, 2));
		RenderingRegistry.registerEntityRenderingHandler((EntityType) PandasPeuple.tigreFeu, m -> new MontureRendu(m, "pandas", "tigre_feu", 1, 1.3F, 2));
	}
}
