package net.mcreator.lemopemod.egypte;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.entity.EntityType;

import net.mcreator.lemopemod.nord.EpiqueRendu;

/** Rendu du peuple d'Egypte : celui des grandes betes epiques (texture, calque lumineux, tete qui suit le regard). */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class EgypteRendu {
	private EgypteRendu() {
	}

	@SubscribeEvent
	public static void rendus(final FMLClientSetupEvent event) {
		rendu(PeupleEgypte.garde, "egypte_garde", 0.9F, 0.7F);
		rendu(PeupleEgypte.pretresse, "egypte_pretresse", 0.9F, 0.7F);
		rendu(PeupleEgypte.soldat, "egypte_soldat", 0.5F, 0.8F);
		rendu(PeupleEgypte.gardien, "egypte_gardien", 1.1F, 0.5F);
		rendu(PeupleEgypte.hierophante, "egypte_hierophante", 0.7F, 0.6F);
		rendu(PeupleEgypte.sphinx, "sphinx_scorpion", 3.0F, 0.4F);
	}

	private static <T extends EgypteEntity> void rendu(EntityType<T> type, String nom, float ombre, float regard) {
		RenderingRegistry.registerEntityRenderingHandler(type, m -> new EpiqueRendu<T>(m, nom, ombre, regard, e -> ""));
	}
}
